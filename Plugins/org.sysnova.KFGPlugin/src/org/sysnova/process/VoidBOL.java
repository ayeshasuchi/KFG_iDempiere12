package org.sysnova.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MJournal;
import org.compiere.model.X_T_Inv;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/*
 * @Author@ ayesha siddika suchi @23Sep2024@
 */
public class VoidBOL extends SvrProcess {

	private int T_Inv_ID = 0;
	private String errMsg = "";

	@Override
	protected void prepare() {

		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
		T_Inv_ID = getRecord_ID();
	}

	@Override
	protected String doIt() throws Exception {
		boolean IsCommit = true;
		if (T_Inv_ID <= 0) {
			throw new IllegalArgumentException("Bill Of Lading settlement not found.");
		}

		X_T_Inv tinv = new X_T_Inv(Env.getCtx(), T_Inv_ID, get_TrxName());
		// Issettlement checking for T_Inv_ID
		if (!tinv.Issettlement()) {
			IsCommit = false;
			throw new IllegalArgumentException("Bill Of Lading is not settled yet.");
		}
		// MR checking for T_Inv_ID
		String sql = "select coalesce (mi.m_inout_id,0) from m_inout mi where  T_Inv_ID=" + T_Inv_ID
				+ " and docstatus  != 'RE' fetch first row only ";
		int existing_MR_ID = DB.getSQLValue(get_TrxName(), sql);
		if (existing_MR_ID > 0) {
			IsCommit = false;
			throw new IllegalArgumentException("Material Receipt Exists for Selected Bill Of Lading.");
		}
		// T_Lcsettlement delete if no other T_Inv_ID is settled
		sql = "select coalesce (ti.T_Inv_ID,0) from T_Inv ti where  T_Inv_ID != " + T_Inv_ID
				+ " and Issettlement  = 'Y' fetch first row only ";
		int existing_otherT_inv_ID = DB.getSQLValue(get_TrxName(), sql);

		int no = 0;
		if (existing_otherT_inv_ID <= 0) {
			try {
				sql = "DELETE FROM T_Lcsettlement WHERE t_lc_id  = " + tinv.getT_Lc_ID();
				no = DB.executeUpdateEx(sql, get_TrxName());
			} catch (Exception e) {
				IsCommit = false;
				throw new IllegalArgumentException("T_Lcsettlement not deleted. " + e.getMessage());
			}
		}
		
		// reverse GL journal
		if (IsCommit) {
			boolean isReversed = reverseGL(tinv);
			
			if(!isReversed) {
				IsCommit = false;
				throw new IllegalArgumentException(errMsg);
			}
		}

		// delete from T_LcProvision,T_BOLsettlement & update T_Inv
		if (IsCommit) {
			try {
				sql = "delete from T_LcProvision where T_Inv_ID= " + T_Inv_ID;
				no = DB.executeUpdateEx(sql, get_TrxName());
			} catch (Exception e) {
				IsCommit = false;
				throw new IllegalArgumentException("T_LcProvision not deleted");
			}

			try {
				sql = "delete from T_BOLsettlement where T_Inv_ID= " + T_Inv_ID;
				no = DB.executeUpdateEx(sql, get_TrxName());
			} catch (Exception e) {
				IsCommit = false;
				throw new IllegalArgumentException("T_BOLsettlement not deleted");
			}

			try {
				sql = "update T_Inv set issettlement='N'  where T_Inv_ID= " + T_Inv_ID;
				no = DB.executeUpdateEx(sql, get_TrxName());
			} catch (Exception e) {
				IsCommit = false;
				throw new IllegalArgumentException("T_Inv not updated");
			}
		}
		return "Bill Of Lading is voided";
	}

	private boolean reverseGL(X_T_Inv tinv) {
		boolean isReversed = true;
		ArrayList gl_list = new ArrayList();
		
		String sql = "select gj.gl_journal_id from gl_journal gj where gj.c_order_id = (select tl.c_order_id from t_lc tl where tl.t_lc_ID = "+tinv.getT_Lc_ID()+") "
				+ "    and gj.description like '%BOL No: "+tinv.getDocumentNo()+"%' and docstatus in ('CO','CL') ";
		
		PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	gl_list.add(rs.getInt(1));
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		
		for (int i=0; i<gl_list.size(); i++) {
			int journal_ID = (Integer) gl_list.get(i);
			MJournal journal = new MJournal(Env.getCtx(), journal_ID, get_TrxName());
			
			boolean isProcessed=journal.processIt(journal.DOCACTION_Reverse_Accrual);
			if(!journal.save())
			{	
				isReversed = false;
				errMsg="Error. Can not completed .Document No : "+journal.getDocumentNo();
			}
		}
		
		return isReversed;
		
	}
}
