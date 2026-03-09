package org.sysnova.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MMailText;
import org.compiere.model.MRequisition;
import org.compiere.model.MUser;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MRequisitionExt extends MRequisition {

	public MRequisitionExt(Properties ctx, int M_Requisition_ID, String trxName) {
		super(ctx, M_Requisition_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MRequisitionExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//
	@Override
	protected boolean beforeSave(boolean newRecord) {
		
		//================Added by Shusmita on 09-12-2014 to make mandatory either generalPurchase or feedMerchandising field ==================
		
		String generalPurchase= getgeneralPurchase();
		String feedMerchandising= getfeedMerchandising();
		
		if((generalPurchase == null || generalPurchase == "")  && (feedMerchandising == null || feedMerchandising == "")) {
			log.saveError("Please select either General Purchase or Feed Merchandising option.", "");
			return false;
		}
		
		//====End Shusmita
		
		super.beforeSave(newRecord);		 

		// by ayesha @Requisition Approval @ 20 jul 2023
		MDocType dt = new MDocType(Env.getCtx(), getC_DocType_ID(), get_TrxName());
		if (!dt.getName().equals("Purchase Requisition")
				&& dt.getName().contains("Purchase Requisition With Workflow")) {

			String comment = getHelp();

			if (comment == null) {
				log.saveError("Please enter comment (reason)", "");
				return false;
			}

			if (comment.equals("null")) {
				log.saveError("Please enter comment (reason)", "");
				return false;
			}

			if (comment.isEmpty()) {
				log.saveError("Please enter comment (reason)", "");
				return false;
			}

			if (getSupervisor_ID() <= 0) {
				log.saveError("Please select Supervisor", "");
				return false;
			}

		}
		// end @Requisition Approval @ 20 jul 2023

		return true;

	}

	@Override
	public String completeIt() {
		super.completeIt();

		/// shyamal on 07-03-21 testcode:: 20-05-21 livecode, send mail after final
		/// approval except Purchase Requisition doctype
		if (getC_DocType_ID() != 1000018) {
			// by ayesha @Requisition Approval @ 20 jul 2023
			MDocType dt = new MDocType(Env.getCtx(), getC_DocType_ID(), get_TrxName());
			if (dt.getName().contains("Purchase Requisition With Workflow")) {
			} else {
				// end
				sendMailFromFinalApproval();
			}
		}

		/// shyamal end
		//
		return DocAction.STATUS_Completed;
	}

	//
	/// added by shyamal on 07-03-21: after final approval send mail to assigned
	// user
	public void sendMailFromFinalApproval() {
		int user_id = 0;
		int mailText_ID = 0;
		PO m_po = null;
		String sql = "select ad_user_id from T_RequisitionNoticeUser where C_Doctype_ID=" + getC_DocType_ID() + "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				user_id = rs.getInt(1);

				MUser to = new MUser(getCtx(), user_id, get_TrxName());
				String Subject = " Waiting For Approval " + ": " + getDocumentNo();
				if (to.isNotificationEMail()) {
					MClient client = MClient.get(getCtx(), getAD_Client_ID());
					if (mailText_ID == 0)
						mailText_ID = getMailTemplate("RequisitionApproval", client.getAD_Client_ID());

					if (mailText_ID > 0) {
						MMailText mailtext = new MMailText(getCtx(), mailText_ID, null);
						mailtext.setPO(m_po);
						String subject = mailtext.getMailHeader();
						String message = mailtext.getMailText(true);
						Env.setContext(getCtx(), "#Name", to.getName());
						message = Env.parseVariable(message, m_po, to.get_TrxName(), true);
						Env.setContext(getCtx(), "#Name", "");

						MUser user = new MUser(getCtx(), getUpdatedBy(), get_TrxName());
						String empsql = "select * from HR_Employee where isactive='Y' and C_BPartner_id="
								+ user.getC_BPartner_ID() + "";
						int employee_id = DB.getSQLValue(get_TableName(), empsql);
						if (employee_id > 0) {
							MHREmployee emp = new MHREmployee(getCtx(), employee_id, get_TrxName());
							X_HR_Job job = new X_HR_Job(getCtx(), emp.getHR_Job_ID(), get_TrxName());

							message = message + "\n-----\n" + ("Aproved Requisition Document No: " + getDocumentNo()
									+ "  Approved by:" + emp.getName() + " , " + job.getName());

							String tomail = to.getEMail();

							boolean isSendEmail = client.sendEMail(tomail, subject, message, null);
						}
					} else {
						boolean isSendEmail = client.sendEMail(user_id, Subject,
								(getSummary() != null ? getSummary() + "\n" : "")
										+ (getProcessMsg() != null ? getProcessMsg() + "\n" : "")
										+ (getDocumentNo() != null ? getDocumentNo() : ""),
								null);
					}
				}
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

	}

	public int getMailTemplate(String name, int client_ID) {
		int mailtext_id = 0;

		String sql = " Select R_MailText_ID " + " from  R_MailText " + " where 	AD_Client_ID=" + client_ID
				+ " and lower(name) = '" + name.toLowerCase() + "'" + " and isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				mailtext_id = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}

		return mailtext_id;
	}
	// end shyamal

}
