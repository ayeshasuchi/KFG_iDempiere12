package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;

import org.sysnova.model.X_T_OutstandingSMS;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;

public class SendCreditAgeLimitSMS extends SvrProcess {

    private int smsStartDay;
    private int barredDayStartsFrom;

    private Connection myRemote = null;

    private final String remoteURL = "jdbc:postgresql://172.16.253.1:5432/sms"; //live[have to be open]
	//private final String remoteURL = "jdbc:postgresql://172.16.253.22:5433/sms_15nov2022"; //test[have to be open]
    private String remoteUser = "adempiere";
    private String remotePassword = "adempiere";

    @Override
    protected void prepare() {
    }

    @Override
    protected String doIt() throws Exception {

        if (!loadCreditAgeLimit()) {
            return "Credit Age Limit configuration not found";
        }

        if (smsStartDay < 0) {
            return "Invalid SMS Start Day: " + smsStartDay;
        }

        if (barredDayStartsFrom <= smsStartDay) {
            return "Barred Day Starts From must be greater than SMS Start Day";
        }

        if (!connectToSMSServer()) {
            return "Unable to connect to SMS server";
        }

        String sql = " SELECT "
                + " bp.C_BPartner_ID, "
                + " bploc.Phone, "
                + " bpg.C_BP_Group_ID, "
                + " STRING_AGG('DocumentNo: ' || i.DocumentNo "
                + " || ' DateAcct: ' || TO_CHAR(i.DateAcct, 'DD-MM-YYYY') "
                + " || ' InvoiceAmt: ' || i.GrandTotal::TEXT "
                + " || ' PayAmt: ' || AllocatedAmt::TEXT "
                + " || ' UnpaidAmt: ' || UnpaidAmt::TEXT, CHR(10) "
                + " ORDER BY i.DateAcct) AS InvoiceDetails, "
                + " SUM(UnpaidAmt) AS TotalUnpaidAmt, "
                + " MIN(i.DateInvoiced) AS OldestInvoiceDate "
                + " FROM C_Invoice i "
                + " JOIN C_BPartner bp ON bp.C_BPartner_ID = i.C_BPartner_ID "
                + " JOIN C_BP_Group bpg ON bpg.C_BP_Group_ID = bp.C_BP_Group_ID "
                + " JOIN C_BPartner_Location bploc ON (bp.C_BPartner_ID = bploc.C_BPartner_ID AND bploc.IsActive = 'Y') "
                + " CROSS JOIN LATERAL ( "
                + "     SELECT COALESCE((SELECT SUM(al.Amount) "
                + "     FROM C_AllocationLine al "
                + "     JOIN C_AllocationHdr ah ON ah.C_AllocationHdr_ID = al.C_AllocationHdr_ID "
                + "     WHERE al.C_Invoice_ID = i.C_Invoice_ID "
                + "     AND ah.DocStatus = 'CO'), 0) AS AllocatedAmt "
                + " ) a "
                + " CROSS JOIN LATERAL ( "
                + "     SELECT i.GrandTotal - a.AllocatedAmt AS UnpaidAmt "
                + " ) u "
                + " WHERE i.IsSOTrx = 'Y' AND  i.C_Activity_ID IN (1000001,1000005,1000009)"//
                + " AND i.DocStatus = 'CO' "
                + " AND i.IsPaid = 'N' "
                + " AND bp.IsActive = 'Y' "
                + " AND bpg.IsActive = 'Y' "
                + " AND u.UnpaidAmt >= 1 "//egnore fraction
                + " AND EXISTS ( "
                + "     SELECT 1 FROM T_CreditCategory cc "
                + "     WHERE cc.C_BP_Group_ID = bp.C_BP_Group_ID "
                + "     AND cc.IsActive = 'Y' "
                + " ) "
                + " GROUP BY bp.C_BPartner_ID, bploc.Phone, bpg.C_BP_Group_ID "
                + " HAVING MIN(i.DateInvoiced) <= CURRENT_DATE - " + smsStartDay
                + " ORDER BY bp.C_BPartner_ID";

        int customerCount = 0;
        int smsRecordCount = 0;

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {

            pstmt = DB.prepareStatement(sql, get_TrxName());
            rs = pstmt.executeQuery();

            while (rs.next()) {

                customerCount++;

                int bpartnerId = rs.getInt("C_BPartner_ID");
                String mobileNumber = rs.getString("Phone");
                String invoiceDetails = rs.getString("InvoiceDetails");
                double totalUnpaidAmt = rs.getDouble("TotalUnpaidAmt");
                java.sql.Date oldestInvoiceDate = rs.getDate("OldestInvoiceDate");

                if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
                    continue;
                }

                if (oldestInvoiceDate == null) {
                    continue;
                }

                long creditAge = (System.currentTimeMillis() - oldestInvoiceDate.getTime()) / (1000 * 60 * 60 * 24);

                String smsText = null;

                if (creditAge > barredDayStartsFrom) {
                    smsText = "You have unpaid credit over 1 week old and will be barred from auctions until you pay in full.\nKazi Farms";
                } else if (creditAge >= smsStartDay) {
                    smsText = "You have unpaid credit against goods. Please pay immediately or you may be barred from auctions.\nKazi Farms";
                } else {
                    continue;
                }

                if (!insertOutstandingSMS(bpartnerId, mobileNumber, totalUnpaidAmt, invoiceDetails)) {
                    continue;
                }

                if (saveSMSToRemoteServer(mobileNumber, smsText)) {
                    smsRecordCount++;
                }
            }

        } catch (SQLException e) {
            log.log(Level.SEVERE, sql, e);
            return "Error: "+e;
        } finally {
            DB.close(rs, pstmt);
            rs = null;
            pstmt = null;
            closeSMSServer();
        }
        return "Customers checked: " + customerCount + ", SMS records created: " + smsRecordCount;
    }

    private boolean loadCreditAgeLimit() {

        String sql = " SELECT smsstartday ,barreddaystarts "
                + " FROM T_CreditAgeLimit "
                + " WHERE IsActive = 'Y' "
                + " ORDER BY T_CreditAgeLimit_ID ";

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {

            pstmt = DB.prepareStatement(sql, get_TrxName());
            rs = pstmt.executeQuery();

            if (rs.next()) {
                smsStartDay = rs.getInt("smsstartday");
                barredDayStartsFrom = rs.getInt("barreddaystarts");
                return true;
            }

        } catch (SQLException e) {

            log.log(Level.SEVERE, sql, e);

        } finally {

            DB.close(rs, pstmt);
            rs = null;
            pstmt = null;
        }

        return false;
    }

    private boolean insertOutstandingSMS(int bpartnerId, String mobileNumber, double totalUnpaidAmt, String invoiceDetails) {

        try {

            X_T_OutstandingSMS outstandingSMS = new X_T_OutstandingSMS(getCtx(), 0, get_TrxName());
            outstandingSMS.setAD_Org_ID(0);
            outstandingSMS.setC_BPartner_ID(bpartnerId);
            outstandingSMS.setPhone(mobileNumber);
            outstandingSMS.setAmount(BigDecimal.valueOf(totalUnpaidAmt));
            outstandingSMS.setDescription(invoiceDetails);
            outstandingSMS.saveEx();

            return true;

        } catch (Exception e) {

            log.log(Level.SEVERE, "Error creating T_OutstandingSMS for BP: " + bpartnerId, e);
            return false;
        }
    }

    private boolean connectToSMSServer() {

        try {
            myRemote = DriverManager.getConnection(remoteURL, remoteUser, remotePassword);
            myRemote.setAutoCommit(false);
            return true;
        } catch (Exception e) {
        	try {
                myRemote = DriverManager.getConnection(remoteURL, remoteUser, remotePassword);
                myRemote.setAutoCommit(false);

                return true;

            } catch (Exception e1) {

                log.log(Level.SEVERE, "Connection error to SMS server", e1);
                closeSMSServer();

                return false;
            }
        }
    }

    private boolean saveSMSToRemoteServer(String mobileNumber, String smsText) {

        if (myRemote == null) {
            return false;
        }

        String sequenceSQL = "SELECT nextval('outbox_id_seq')";
        String insertSQL = "INSERT INTO outbox (\"id\", \"number\", \"text\", \"insertdate\", \"type\", \"language\") VALUES (?, ?, ?, CURRENT_DATE, ?, ?)";

        Statement stmt = null;
        ResultSet rset = null;
        PreparedStatement pstmt = null;

        try {

            int id = 0;

            stmt = myRemote.createStatement();
            rset = stmt.executeQuery(sequenceSQL);

            if (rset.next()) {
                id = rset.getInt(1);
            }

            if (id <= 0) {
                return false;
            }

            pstmt = myRemote.prepareStatement(insertSQL);
            pstmt.setInt(1, id);
            pstmt.setString(2, mobileNumber);
            pstmt.setString(3, smsText);
            pstmt.setString(4, "2");
            pstmt.setString(5, "3");

            int result = pstmt.executeUpdate();

            if (result < 1) {
                myRemote.rollback();
                return false;
            }

            myRemote.commit();

            return true;

        } catch (Exception e) {

            log.log(Level.SEVERE, "Error saving SMS to remote server", e);

            try {
                myRemote.rollback();
            } catch (SQLException ex) {
                log.log(Level.SEVERE, "Error rolling back SMS transaction", ex);
            }

            return false;

        } finally {

            if (rset != null) {
                try {
                    rset.close();
                } catch (SQLException e) {
                    log.log(Level.SEVERE, "Error closing ResultSet", e);
                }
            }

            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    log.log(Level.SEVERE, "Error closing Statement", e);
                }
            }

            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    log.log(Level.SEVERE, "Error closing PreparedStatement", e);
                }
            }
        }
    }

    private void closeSMSServer() {

        if (myRemote != null) {

            try {
                myRemote.close();
            } catch (SQLException e) {
                log.log(Level.SEVERE, "Error closing SMS server connection", e);
            }

            myRemote = null;
        }
    }
}