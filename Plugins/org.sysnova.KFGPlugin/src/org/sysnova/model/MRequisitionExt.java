package org.sysnova.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MMailText;
import org.compiere.model.MRequisition;
import org.compiere.model.MUser;
import org.compiere.model.PO;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Job;

public class MRequisitionExt extends MRequisition {

	public MRequisitionExt(Properties ctx, int M_Requisition_ID, String trxName) {
		super(ctx, M_Requisition_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MRequisitionExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	public boolean processIt (String processAction)
	{
  		super.processIt (processAction);
  		 		
  		MDocType dt = new MDocType(Env.getCtx(), getC_DocType_ID(), get_TrxName());
		if (!dt.getName().equals("Purchase Requisition")
				&& dt.getName().contains("Purchase Requisition With Workflow")) {
			if(getDocStatus().equals("IP")) {
				SysnovaEmail sysEmail = new SysnovaEmail();
				sysEmail.sendMail(MRequisitionExt.Table_Name,MRequisitionExt.Table_ID, get_ID(),getAD_User_ID(),getSupervisor_ID(),"RequisitionForwardTo",  getAD_Client_ID(), get_TrxName(),"F",true);											
			}
		}	
		return true;
	}
	
	//
	@Override
	protected boolean beforeSave(boolean newRecord) {

		// ================Added by Shusmita on 09-12-2014 to make mandatory either
		// generalPurchase or feedMerchandising field ==================

		String generalPurchase = getgeneralPurchase();
		String feedMerchandising = getfeedMerchandising();

		if ((generalPurchase == null || generalPurchase == "")
				&& (feedMerchandising == null || feedMerchandising == "")) {
			log.saveError("Please select either General Purchase or Feed Merchandising option.", "");
			return false;
		}

		// ====End Shusmita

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

	//
	/** Column name generalPurchase */
	public static final String COLUMNNAME_generalPurchase = "generalPurchase";
	/** Column name feedMerchandising */
	public static final String COLUMNNAME_feedMerchandising = "feedMerchandising";
	// =============================== Added by Shusmita on 09-12-2014 for new
	// column =============================

	public void setgeneralPurchase(String generalPurchase) {
		if (generalPurchase.equals("Import") || generalPurchase.equals("Local Dhaka")
				|| generalPurchase.equals("Local Regional"))
			;
		else
			throw new IllegalArgumentException("generalPurchase Invalid value - " + generalPurchase
					+ " - Reference_ID=1000062 - Import - Local Dhaka - Local Regional");
		if (generalPurchase.length() > 100) {
			log.warning("Length > 100 - truncated");
			generalPurchase = generalPurchase.substring(0, 100);
		}
		set_Value(COLUMNNAME_generalPurchase, generalPurchase);
	}

	/**
	 * Get generalPurchase.
	 * 
	 * @return generalPurchase of a document
	 */
	public String getgeneralPurchase() {
		return (String) get_Value(COLUMNNAME_generalPurchase);
	}

	public void setfeedMerchandising(String feedMerchandising) {
		if (feedMerchandising.equals("Import") || feedMerchandising.equals("Local Dhaka")
				|| feedMerchandising.equals("Local Regional"))
			;
		else
			throw new IllegalArgumentException("generalPurchase Invalid value - " + feedMerchandising
					+ " - Reference_ID=1000062 - Import - Local Dhaka - Local Regional");
		if (feedMerchandising.length() > 100) {
			log.warning("Length > 100 - truncated");
			feedMerchandising = feedMerchandising.substring(0, 100);
		}
		set_Value(COLUMNNAME_feedMerchandising, feedMerchandising);

	}

	/**
	 * Get feedMerchandising.
	 * 
	 * @return feedMerchandising of a document
	 */
	public String getfeedMerchandising() {
		return (String) get_Value(COLUMNNAME_feedMerchandising);
	}

	public static final String COLUMNNAME_Supervisor_ID = "Supervisor_ID";

	public void setSupervisor_ID(int Supervisor_ID) {
		if (Supervisor_ID < 1)
			set_Value(COLUMNNAME_Supervisor_ID, null);
		else
			set_Value(COLUMNNAME_Supervisor_ID, Integer.valueOf(Supervisor_ID));
	}

	/**
	 * Get Supervisor.
	 * 
	 * @return Supervisor for this user/organization - used for escalation and
	 *         approval
	 */
	public int getSupervisor_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Supervisor_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public static final String COLUMNNAME_reqRecvDate = "reqRecvDate";

	public void setreqRecvDate(Timestamp reqRecvDate) {
		set_Value(COLUMNNAME_reqRecvDate, reqRecvDate);
	}

	public Timestamp getreqRecvDate() {
		return (Timestamp) get_Value(COLUMNNAME_reqRecvDate);
	}

	/** Column name IsVetted */
	public static final String COLUMNNAME_IsVetted = "IsVetted";

	/** Column name IsWaitingForVetting */
	public static final String COLUMNNAME_IsWaitingForVetting = "IsWaitingForVetting";

	/** Column name NotVettedReason */
	public static final String COLUMNNAME_NotVettedReason = "NotVettedReason";

	/** Column name Vettedby_ID */
	public static final String COLUMNNAME_Vettedby_ID = "Vettedby_ID";

	/** Column name DateResponse */
	public static final String COLUMNNAME_DateResponse = "DateResponse";

	/** Column name IsHold */
	public static final String COLUMNNAME_IsHold = "IsHold";

	/** Column name HoldMessage */
	public static final String COLUMNNAME_HoldMessage = "HoldMessage";

	/**
	 * Set IsVetted.
	 * 
	 * @param IsVetted IsVetted
	 */
	public void setIsVetted(boolean IsVetted) {
		set_Value(COLUMNNAME_IsVetted, Boolean.valueOf(IsVetted));
	}

	/**
	 * Get IsVetted.
	 * 
	 * @return IsVetted
	 */
	public boolean isVetted() {
		Object oo = get_Value(COLUMNNAME_IsVetted);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Waiting For Vetting.
	 * 
	 * @param IsWaitingForVetting Waiting For Vetting
	 */
	public void setIsWaitingForVetting(boolean IsWaitingForVetting) {
		set_Value(COLUMNNAME_IsWaitingForVetting, Boolean.valueOf(IsWaitingForVetting));
	}

	/**
	 * Get Waiting For Vetting.
	 * 
	 * @return Waiting For Vetting
	 */
	public boolean isWaitingForVetting() {
		Object oo = get_Value(COLUMNNAME_IsWaitingForVetting);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Reason for Not Vetted.
	 * 
	 * @param NotVettedReason Reason for Not Vetted
	 */
	public void setNotVettedReason(String NotVettedReason) {
		set_Value(COLUMNNAME_NotVettedReason, NotVettedReason);
	}

	/**
	 * Get Reason for Not Vetted.
	 * 
	 * @return Reason for Not Vetted
	 */
	public String getNotVettedReason() {
		return (String) get_Value(COLUMNNAME_NotVettedReason);
	}

	/**
	 * Set Vettedby_ID.
	 * 
	 * @param Vettedby_ID Vettedby_ID
	 */
	public void setVettedby_ID(int Vettedby_ID) {
		if (Vettedby_ID < 1)
			set_Value(COLUMNNAME_Vettedby_ID, null);
		else
			set_Value(COLUMNNAME_Vettedby_ID, Integer.valueOf(Vettedby_ID));
	}

	/**
	 * Get Vettedby_ID.
	 * 
	 * @return Vettedby_ID
	 */
	public int getVettedby_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Vettedby_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Response Date.
	 * 
	 * @param DateResponse Date of the Response
	 */
	public void setDateResponse(Timestamp DateResponse) {
		set_Value(COLUMNNAME_DateResponse, DateResponse);
	}

	/**
	 * Get Response Date.
	 * 
	 * @return Date of the Response
	 */
	public Timestamp getDateResponse() {
		return (Timestamp) get_Value(COLUMNNAME_DateResponse);
	}

	/**
	 * Set Waiting For Vetting.
	 * 
	 * @param IsHold Waiting For Vetting
	 */
	public void setIsHold(boolean IsHold) {
		set_Value(COLUMNNAME_IsHold, Boolean.valueOf(IsHold));
	}

	/**
	 * Get Waiting For Vetting.
	 * 
	 * @return Waiting For Vetting
	 */
	public boolean IsHold() {
		Object oo = get_Value(COLUMNNAME_IsHold);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Comment/HoldMessage.
	 * 
	 * @param HoldMessage Comment or Hint
	 */
	public void setHoldMessage(String HoldMessage) {
		set_Value(COLUMNNAME_HoldMessage, HoldMessage);
	}

	/**
	 * Get Comment/HoldMessage.
	 * 
	 * @return Comment or Hint
	 */
	public String getHoldMessage() {
		return (String) get_Value(COLUMNNAME_HoldMessage);
	}
}
