package org.sysnova.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.acct.DocManager;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MFactAcct;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
/**
 * Repost Accounting for selected Table and Record.
 * Author: Rifat
 * Version: 1.0
 * Since: 2025-09-03
 */
public class RepostDocument extends SvrProcess {

	private int p_AD_Table_ID = 0;
	private int p_Record_ID = 0;
	private boolean p_DeleteExisting = true;
	private String m_ProcessMsg = null;

	@Override
	protected void prepare() {
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();

			if ("AD_Table_ID".equals(name)) {
				p_AD_Table_ID = para[i].getParameterAsInt();
			} else if ("Record_ID".equals(name)) {
				p_Record_ID = para[i].getParameterAsInt();
			} else
				log.info("Parameter not found " + para[i].getParameterName());
		}
	}

	@Override
	protected String doIt() throws Exception {
		if (p_AD_Table_ID == 0) {
			throw new AdempiereException("Table ID is required");
		}

		if (p_Record_ID == 0) {
			throw new AdempiereException("Record ID is required");
		}

		// Validate table exists
		MTable table = MTable.get(Env.getCtx(), p_AD_Table_ID);
		if (table == null) {
			throw new AdempiereException("Table with ID " + p_AD_Table_ID + " not found");
		}

		// Get the document
		PO document = table.getPO(p_Record_ID, get_TrxName());
		if (document == null) {
			throw new AdempiereException(
					"Document not found with ID: " + p_Record_ID + " in table: " + table.getTableName());
		}

		log.info("Reposting document: " + table.getTableName() + " ID: " + p_Record_ID);

		// Delete existing accounting facts if requested
//		if (p_DeleteExisting) {
//			deleteExistingAccounting(document);
//		}

		// Repost the document
		String error = repostDocument(document, table);
		Boolean success = (error == null);
		if (success) {
			m_ProcessMsg = Msg.getMsg(getCtx(), "RepostSuccessful") + " - " + table.getTableName() + " ID: "
					+ p_Record_ID;
			return m_ProcessMsg;
		} else {
			return error+" . Repost failed for " + table.getTableName() + " ID: " + p_Record_ID ;
		}
	}

	/**
	 * Delete existing accounting facts for the document
	 */
	private void deleteExistingAccounting(PO document) {
		String sql = "DELETE FROM Fact_Acct WHERE AD_Table_ID = ? AND Record_ID = ?";
		int deleted = DB.executeUpdateEx(sql, new Object[] { document.get_Table_ID(), document.get_ID() },
				get_TrxName());

		log.info("Deleted " + deleted + " existing accounting facts for table " + document.get_Table_ID() + ", record "
				+ document.get_ID());
	}

	/**
	 * Repost the document using iDempiere's accounting engine
	 */
	private String repostDocument(PO document, MTable table) {
		try {
			// Get accounting schema
			String error="";
			MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(Env.getCtx(), Env.getAD_Client_ID(Env.getCtx()));
			if (ass == null || ass.length == 0) {
				throw new AdempiereException("No accounting schema found");
			}

			StringBuilder sql = new StringBuilder("SELECT * FROM ").append(table.getTableName()).append(" WHERE ")
					.append(table.getTableName()).append("_ID=? AND Processed='Y' AND Posted='Y' ");
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				pstmt.setInt(1, document.get_ID());
				rs = pstmt.executeQuery();
				if (rs.next()) {
					return DocManager.postDocument(ass, table.get_ID(), rs, false, true, get_TrxName());
				} else {
					log.log(Level.SEVERE, getName() + ": " + table.getTableName());
					error= " Document May be not Processed OR alreay Posted='N'";
				}
			} catch (Exception e) {
				error=e.getMessage();
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			log.info("Repost Not completed");
			return error+" .Repost Not completed";

		} catch (Exception e) {
			log.log(Level.SEVERE, "Repost failed: " + e.getMessage(), e);
			return e.getMessage()+" Repost Not completed";
		}
	}
}