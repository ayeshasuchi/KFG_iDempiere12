package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MActivity;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MConversionRate;
import org.compiere.model.MConversionRateUtil;
import org.compiere.model.MOrder;
import org.compiere.model.MPayment;
import org.compiere.model.MPaymentAllocate;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MPaymentExt extends MPayment {

	public MPaymentExt(Properties ctx, int C_Payment_ID, String trxName) {
		super(ctx, C_Payment_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MPaymentExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {

		if (getC_Order_ID() != 0) {
			MOrder ord = new MOrder(getCtx(), getC_Order_ID(), get_TrxName());
			// Muntasim 10 Aug 11
			// If Payent Partner is bill partner for order bussiness parner then payment can
			// be done
			boolean hasPartnerRelation = false;
			System.out.println(
					"ord.getC_BPartner_ID()::" + ord.getC_BPartner_ID() + "getC_BPartner_ID()::" + getC_BPartner_ID());
			if (ord.getC_BPartner_ID() != getC_BPartner_ID()) {
				int C_BPartner_ID = getC_BPartner_ID();
				int Bill_BPartner_ID = ord.getBill_BPartner_ID();
				System.out.println("Bill_BPartner_ID::" + Bill_BPartner_ID);
				if (C_BPartner_ID == Bill_BPartner_ID) {
					hasPartnerRelation = true;
				}
			}
			if (!hasPartnerRelation && ord.getC_BPartner_ID() != getC_BPartner_ID()) {
				log.saveError("Error", Msg.parseTranslation(getCtx(), "BP different from BP Order"));
				return false;

			}
		}

		super.beforeSave(newRecord);
		// =================Added by Shusmita on 2022-09-15

		if ((getisAdvancePayment() != null && getisAdvancePayment().equals("Y")) && getadvCharge_ID() <= 0) {
			log.saveError("Error", Msg.parseTranslation(getCtx(), "Charge For Advance Payment is mandatory."));
			return false;
		}

		// ==================End by Shusmita on 2022-09-15

		return true;
	}

	@Override
	public String completeIt() {

		// Muntasim 25 March 10
		try {
			String accountName = getA_Name();
			String bpartner_group_name = getC_BPartner().getC_BP_Group().getName();
			// boolean isAgent=bpartner_group_name.contains("Agent");
			// 18 Sep 10
			boolean isAgent = false;
			if (bpartner_group_name != null) {
				isAgent = bpartner_group_name.contains("Agent");
			}
			// 01 June 10 Activity_ID>0
			if (isAgent) {
				if (accountName == null || accountName.equals("null") || (accountName.trim()).equals("")) {
					m_processMsg = "Please Enter Bank Payment Slip Number to Complete it.";
					return DocAction.STATUS_Invalid;
				}
				if (getC_Activity_ID() <= 0) {
					m_processMsg = "Please Set Activity to Complete it.";
					return DocAction.STATUS_Invalid;
				}
				if (getmrnumber() == null || getmrnumber().equals("null") || (getmrnumber().trim()).equals("")) {
					m_processMsg = "Please Enter MR Number to Complete it.";
					return DocAction.STATUS_Invalid;
				}
			}
		} catch (Exception e) {
			System.out.println("Mpayment.java--complete it exception " + e.getMessage());
			e.printStackTrace();
			m_processMsg = "Mpayment.java--complete it exception " + e.getMessage();
			return DocAction.STATUS_Invalid;
		}
		// end muntasim

		super.completeIt();
		//
		String sql = "select 1 from C_AllocationLine where C_Payment_ID = " + getC_Payment_ID() + " ";
		int rec = DB.getSQLValue(get_TrxName(), sql);

		BigDecimal payAmt = null;
		if (getC_BPartner_ID() != 0 && getC_Invoice_ID() == 0 && getC_Charge_ID() == 0
				&& MPaymentAllocate.get(this).length == 0 && rec <= 0) {
			int baseCurrencyId = Env.getContextAsInt(Env.getCtx(), Env.C_CURRENCY_ID);
			if (getC_Currency_ID() != baseCurrencyId && isOverrideCurrencyRate()) {
				payAmt = getConvertedAmt();
			} else {
				payAmt = MConversionRate.convertBase(Env.getCtx(), getPayAmt(), getC_Currency_ID(), getDateAcct(),
						getC_ConversionType_ID(), getAD_Client_ID(), getAD_Org_ID());
			}
			//
		}

		// blocked by ayesha @02jun2025@ for transfer change to new file for BP lock
		// issue @26Sep2023@
		if (getC_BPartner_ID() != 0 && getC_Invoice_ID() == 0 && getC_Charge_ID() == 0
				&& MPaymentAllocate.get(this).length == 0 && rec <= 0) {
			BPBalanceUpdate bpblnc = new BPBalanceUpdate();
			if (isReceipt())
				payAmt = payAmt.negate();

			boolean isBPBlncUpdated = bpblnc.updateBPBalance(get_TrxName(), payAmt, getC_BPartner_ID(),
					getC_Activity_ID());

			if (!isBPBlncUpdated) {
				m_processMsg = "Could not update Business Partner";
				return DocAction.STATUS_Invalid;
			}
		}
		// ===========end

		/**
		 * @author Rifat@ Sysnova
		 * @Date 19 Oct 2014
		 * @Cause: This code is writing for send sms to customer when payment is
		 *         completed. if customer's mobile number is found then only sent sms.
		 * @mail susbect: SMS of agent regarding credit feed delivery from
		 * 
		 */
		try {
			if (isReceipt()) {
				int insert = sendConfirmationSMS();
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		// rifat End

		return DocAction.STATUS_Completed;

	}

	/**
	 * @author Rifat@ Sysnova
	 * @Date 19 Oct 2014
	 * @Cause: This file is writing for send sms to customer when payment is
	 *         completed. if customer's mobile number is found then only sent sms.
	 * @mail susbect: SMS of agent regarding credit feed delivery from
	 * 
	 */

	// private final String URL = "jdbc:postgresql://192.168.152.56:5432/adempiere";
	// //Rifat Pc
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms"; // JEnoki Server

	public int sendConfirmationSMS() throws SQLException {

		String mobile_number = " ";
		String type = "PRE";// payment Receipt
		MActivity activity = new MActivity(getCtx(), getC_Activity_ID(), get_TrxName());
		BigDecimal getTotal = getPayAmt().setScale(2, BigDecimal.ROUND_CEILING);

		StringBuffer sql1 = new StringBuffer("");
		sql1 = new StringBuffer("");
		sql1.append("SELECT bpl.Phone " + " FROM " + " C_BPartner_Location bpl " + " WHERE bpl.C_BPartner_ID="
				+ getC_BPartner_ID()
				+ " AND bpl.IsActive='Y' AND bpl.Phone IS NOT NULL AND bpl.Phone LIKE '+8801%' AND char_length(bpl.Phone) = 14 "
				+ " AND bpl.AD_Client_ID = " + getAD_Client_ID() + " order by C_BPartner_Location_ID desc");

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				mobile_number = rs.getString(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql1.toString(), e);
		}
		if (mobile_number.length() != 14) {
			return 0;
		}

		MBankAccount ba = MBankAccount.get(getCtx(), getC_BankAccount_ID());
		String sms_text = "";
		if (getC_Activity_ID() > 1)
			sms_text = "Thank you for your payment(" + getDocumentNo() + ") of Tk. " + getTotal + " @Kazi Farms A/C "
					+ ba.getBank().getName() + " " + ba.getAccountNo() + " for " + activity.getName();
		else
			sms_text = "Thank you for your payment(" + getDocumentNo() + ") of Tk. " + getTotal + " @Kazi Farms A/C "
					+ ba.getBank().getName() + " " + ba.getAccountNo();
		java.sql.Connection myRemote = java.sql.DriverManager.getConnection(URL, "adempiere", "adempiere");
		int table_ID = -1;
		int totalInsertno = -1;
		java.sql.Connection conn = null;
		java.sql.Statement st = null;
		try {
			/*
			 * String sql = "SELECT nextval('outbox_id_seq')";
			 * 
			 * java.sql.Statement stmt = myRemote.createStatement(); java.sql.ResultSet rset
			 * = stmt.executeQuery(sql); while(rset.next()) { table_ID = rset.getInt(1); }
			 * stmt=null; rset=null;
			 */
			if (myRemote != null) {
				st = myRemote.createStatement();
				String sql = "INSERT INTO outbox (\"number\",\"text\",\"insertdate\",\"type\") " + "VALUES ('"
						+ mobile_number + "','" + sms_text + "',TO_DATE('" + getDateAcct() + "','YYYY-MM-DD'),'" + type
						+ "')";
				if (st != null)
					totalInsertno = st.executeUpdate(sql);
			}
		} catch (Exception e) {
			// TODO: handle exception
		}

		return totalInsertno;
	}
	// end Rifat
}
