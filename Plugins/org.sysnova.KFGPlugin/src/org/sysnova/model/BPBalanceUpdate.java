package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MBPartner;
import org.compiere.process.DocAction;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

/*
 * @Author Ayesha @21Sep2023@
 *  c_bpartner_activity blocked ; 
 */
public class BPBalanceUpdate {

	/** Logger */
	protected transient CLogger log = CLogger.getCLogger(BPBalanceUpdate.class);
	String m_processMsg = "";

	public boolean updateBPBalance(String trxName, BigDecimal amount, int C_BPartner_ID, int C_Activity_ID) {

		boolean isCommit = true;
		m_processMsg = "";

		MBPartner bp = new MBPartner(Env.getCtx(), C_BPartner_ID, trxName);

		
		String sql = "select coalesce(c_bpartner_activity_ID,0)  from c_bpartner_activity where c_bpartner_id="
				+ C_BPartner_ID + " and  c_activity_id = " + C_Activity_ID + "";

		int c_bpartner_activity_ID = DB.getSQLValue(trxName, sql);

		X_C_BPartner_Activity bpAct = null;
		if (C_Activity_ID > 0) {
			bpAct = new X_C_BPartner_Activity(Env.getCtx(), c_bpartner_activity_ID, trxName);
			bpAct.setC_BPartner_ID(C_BPartner_ID);
			bpAct.setC_Activity_ID(C_Activity_ID);
			bpAct.setAD_Org_ID(0);
			if (!bpAct.save(trxName)) {
				m_processMsg = "Could not update Activity Wise BP Balance";
				isCommit = false;
			}
		}
		
		
		BigDecimal newBalance = Env.ZERO;
		BigDecimal BPBalance = Env.ZERO;

		if (isCommit) {

			DB.getDatabase().forUpdate(bp, 0);
			if (C_Activity_ID > 0)
				DB.getDatabase().forUpdate(bpAct, 0);

			newBalance = bp.getTotalOpenBalance();
			if (C_Activity_ID > 0)
				BPBalance = bpAct.getBalance();

			if (newBalance == null)
				newBalance = Env.ZERO;

			if (BPBalance == null)
				BPBalance = Env.ZERO;

			newBalance = newBalance.add(amount);
			bp.setTotalOpenBalance(newBalance);
			if (!bp.save(trxName)) {
				m_processMsg = "Could not update Business Partner";
				isCommit = false;
			}

			
			if (isCommit && C_Activity_ID > 0  ) {
				BPBalance = BPBalance.add(amount);
				bpAct.setBalance(BPBalance);

				if (!bpAct.save(trxName)) {
					m_processMsg = "Could not update Activity Wise BP Balance ";
					isCommit = false;
				}
			}
			
		}
		return isCommit;
	}
}
