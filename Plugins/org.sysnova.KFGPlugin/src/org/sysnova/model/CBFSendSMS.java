package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.adempiere.exceptions.DBException;
import org.compiere.model.X_M_Batch;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

/*
 * by ayesha@04jul2024@
 */
public class CBFSendSMS {

	/** Logger */
	private CLogger log = CLogger.getCLogger(CBFSendSMS.class);


	  /* live */
      private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms";
	  private final String user = "adempiere"; 
      private final String password = "adempiere";


	/* test 
	* private final String URL = "jdbc:postgresql://172.16.253.22:5433/sms_15nov2022";
	* private final String user = "adempiere";
	* private final String password = "adempiere";
    */
	public boolean CBFSMS(String trxName, Timestamp DateTrx, int M_Batch_ID, String DocNo, BigDecimal IRDOCqty,
			BigDecimal Starterqty, BigDecimal Growerqty, BigDecimal Finisherqty, BigDecimal DisinfectantQty,
			BigDecimal GrowingChargePaymentAmt, HashMap productCodeList) throws Exception {

		boolean isCommit = true;
		String sms_text = "";
		String type = "CBF";
		java.sql.Statement st = null;

		String IRDOC = "";
		String Starter = "";
		String Grower = "";
		String Finisher = "";
		String Disinfectant = "";
		String GrowingChargePayment = "";
		String etext = "";

		SimpleDateFormat formatter11 = new SimpleDateFormat("dd.MM.yyyy");
		X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, trxName);
		String Batch_no = batch.getValue();
		String sDate = formatter11.format(DateTrx);
		String mobile_number = getmobile_number(batch.getC_BPartner_ID(), trxName);

		if (IRDOCqty.signum() != 0) {
			IRDOCqty = IRDOCqty.setScale(0, BigDecimal.ROUND_HALF_UP);
			if (IRDOCqty.compareTo(Env.ZERO) == 1) {
				IRDOC = "(+)" + IRDOCqty.abs();
			} else {
				IRDOC = "(-)" + IRDOCqty.abs();
			}
			etext = etext + ", DOC:" + IRDOC;
		}

		if (Starterqty.signum() != 0) {
			Starterqty = Starterqty.setScale(0, BigDecimal.ROUND_HALF_UP);
			if (Starterqty.compareTo(Env.ZERO) == 1) {
				Starter = "(+)" + Starterqty.abs();
			} else {
				Starter = "(-)" + Starterqty.abs();
			}
			etext = etext + ", Starter:" + Starter + "Kg";
		}

		if (Growerqty.signum() != 0) {
			Growerqty = Growerqty.setScale(0, BigDecimal.ROUND_HALF_UP);
			if (Growerqty.compareTo(Env.ZERO) == 1) {
				Grower = "(+)" + Growerqty.abs();
			} else {
				Grower = "(-)" + Growerqty.abs();
			}
			etext = etext + ", Grower:" + Grower + "Kg";
		}

		if (Finisherqty.signum() != 0) {
			Finisherqty = Finisherqty.setScale(0, BigDecimal.ROUND_HALF_UP);
			if (Finisherqty.compareTo(Env.ZERO) == 1) {
				Finisher = "(+)" + Finisherqty.abs();
			} else {
				Finisher = "(-)" + Finisherqty.abs();
			}
			etext = etext + ", Finisher:" + Finisher + "Kg";
		}

        /*
		if (DisinfectantQty.signum() != 0) {
			DisinfectantQty = DisinfectantQty.setScale(2, BigDecimal.ROUND_HALF_UP);
			if (DisinfectantQty.compareTo(Env.ZERO) == 1) {
				Disinfectant = "(+)" + DisinfectantQty.abs();
			} else {
				Disinfectant = "(-)" + DisinfectantQty.abs();
			}
			etext = etext + ", Disinfectant:" + Disinfectant + "L";
		}
        */

		// @21Sep2024@
		if(productCodeList != null) {
			String pcode = "";
			BigDecimal sQty = Env.ZERO;
			String unit = "";
			String pcodeText = "";
			Set entries = productCodeList.entrySet();
			Iterator it = entries.iterator();
			while (it.hasNext()) {
				Map.Entry entry = (Map.Entry) it.next();
				pcode = "" + entry.getKey();
				Vector v1 = (Vector) entry.getValue();
				sQty = (BigDecimal) v1.get(0);
				unit = "" + v1.get(1);
				sQty = sQty.setScale(2, BigDecimal.ROUND_HALF_UP);
				if (sQty.compareTo(Env.ZERO) == 1) {
					pcodeText = "(+)" + sQty.abs();
				} else {
					pcodeText = "(-)" + sQty.abs();
				}
				etext = etext + ", "+pcode+":" + pcodeText+unit;
			}
		}

		if (GrowingChargePaymentAmt.signum() != 0) {
			GrowingChargePaymentAmt = GrowingChargePaymentAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
			if (GrowingChargePaymentAmt.compareTo(Env.ZERO) == 1) {
				GrowingChargePayment = "(+)" + GrowingChargePaymentAmt.abs();
			} else {
				GrowingChargePayment = "(-)" + GrowingChargePaymentAmt.abs();
			}
			etext = etext + ", Growing Charge Payment:" + GrowingChargePayment + "TK";
		}

		// generate sms_text
		sms_text = "ফার্মের লেনদেন:" + "\n" + sDate + ", " + Batch_no + ",\nDoc:" + DocNo+ etext
				+ "\nলেনদেনের পার্থক্যে অফিসে যোগাযোগ করুন।\nKazi Farms";

		int ID = -1;
		java.sql.Connection myRemote = null;
		// java.sql.Connection myRemote = java.sql.DriverManager.getConnection(URL,
		// user, password);

		try {
			// Establish the connection.
			Class.forName("org.postgresql.Driver");
			System.out.println("Driver okay");
			myRemote = DriverManager.getConnection(URL, user, password);// user,password
			System.out.println("Connection Made");
		}
		// Handle any errors that may have occurred.
		catch (Exception e) {
			isCommit = false;
			e.printStackTrace();
		}

		if (isCommit) {
			try {
				String sql = "SELECT nextval('outbox_id_seq')";

				java.sql.Statement stmt = myRemote.createStatement();
				java.sql.ResultSet rset = stmt.executeQuery(sql);
				while (rset.next()) {
					ID = rset.getInt(1);
				}
				stmt = null;
				rset = null;

				int no = -1;

				if (myRemote != null)
					st = myRemote.createStatement();

				sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\",\"language\") " + "VALUES (" + ID
						+ ",'" + mobile_number + "','" + sms_text + "',TO_DATE('" + DateTrx + "','YYYY-MM-DD'),'" + type
						+ "','3')";

				if (st != null)
					no = st.executeUpdate(sql);

				if (no < 1) {
					isCommit = false;
				} else {

				}
			} // try
			catch (Exception ex) {
				log.warning(ex.getMessage());
				isCommit = false;
				System.out.println("insert outbox exception :" + ex.getMessage());
			}
		}
		return isCommit;
	}

	private String getmobile_number(int c_BPartner_ID, String trxName) {
		String ph_no = "";
		String sql = "SELECT phone" + " FROM c_bpartner_location bploc " + " WHERE " + " bploc.c_bpartner_id = "
				+ c_BPartner_ID + " and bploc.isactive='Y' " + "";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				ph_no = rs.getString(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return ph_no;
	}
}
