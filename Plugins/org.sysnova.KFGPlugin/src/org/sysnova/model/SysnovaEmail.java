package org.sysnova.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;

import org.compiere.model.MMailText;
import org.compiere.model.MOrg;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.PO;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class SysnovaEmail {

	private static CLogger log = CLogger.getCLogger(SysnovaEmail.class);
	//
	private PO m_po = null;
	String tomail = "";
	String subject = "";
	String message = "";
	//

	public void sendMail(String tableName, int Table_ID, int Record_ID, int req_user_ID, int supervisor_id,
			String templateName, int AD_Client_ID, String trxName, String type, boolean firstLevelForward) {
		//
		MClientExt client = new MClientExt(Env.getCtx(), AD_Client_ID, trxName);
		MUser from = new MUser(Env.getCtx(), req_user_ID, trxName);
		MUser to = new MUser(Env.getCtx(), supervisor_id, trxName);
		//
		tomail = "";
		subject = "";
		message = "";
		//
		MTable table = MTable.get(Env.getCtx(), Table_ID);
		m_po = table.getPO(Record_ID, trxName);
		//
		int mailText_ID = getMailTemplate(templateName, AD_Client_ID);
		if (mailText_ID > 0) {
			MMailText mailtext = new MMailText(Env.getCtx(), mailText_ID, null);
			mailtext.setPO(m_po);
			//
			subject = mailtext.getMailHeader();
			message = mailtext.getMailText(true) + "\n-----\n";
		}
		//
		// MLeaveApplication
		if (tableName.equals(MLeaveApplication.Table_Name)) {
			//
			MLeaveApplication lvapp = new MLeaveApplication(Env.getCtx(), Record_ID, trxName);

			if (lvapp != null) {
				if (type.equals("F")) {
					MHREmployee emp = new MHREmployee(Env.getCtx(), lvapp.getHR_Employee_ID(), trxName);
					getEmployeeInfo(emp, trxName);
				} else { // reject
					if (lvapp.getDescription() != null && !lvapp.getDescription().isEmpty()) {
						message = message + "\n<b>Message: </b>" + lvapp.getDescription() + "<br>";
					}
					message = message + "\n-----\n";
				}
				//
			}
			//
			if (type.equals("F")) {
				tomail = getEmailAddressForLeave(from.getC_BPartner_ID(), to.getC_BPartner_ID(), AD_Client_ID,
						firstLevelForward);
			} else {
				tomail = getEmailAddressFromEmp(to.getC_BPartner_ID(), AD_Client_ID);
			}
			//
		} else if (tableName.equals(MRequisitionExt.Table_Name)) {
			MRequisitionExt req = new MRequisitionExt(Env.getCtx(), Record_ID, trxName);
			if (req != null) {
				//
				if (type.equals("F")) {
					MUser usr = new MUser(Env.getCtx(), req.getCreatedBy(), trxName);
					String sqlcol = "select HR_Employee_ID from HR_Employee "
							+ " where isactive ='Y'  and C_BPartner_ID  = " + usr.getC_BPartner_ID();
					int empl_ID = DB.getSQLValue(trxName, sqlcol);

					MHREmployee emp = new MHREmployee(Env.getCtx(), empl_ID, trxName);
					getEmployeeInfo(emp, trxName);
				}
			}
			//
			tomail = getEmailAddressFromEmp(to.getC_BPartner_ID(), AD_Client_ID);
		}

		//
		if (tomail != null && !tomail.isEmpty()) {
			boolean isSendEmail = client.sendEMailWithHtml(tomail, subject, message, null, true);
		}
	}

	private void getEmployeeInfo(MHREmployee emp, String trxName) {
		try {
			String orgname = "";
			if (emp.getAD_Org_ID() > 0) {
				MOrg org = new MOrg(Env.getCtx(), emp.getAD_Org_ID(), trxName);
				orgname = org.getName();
			}
			String employeename = "";
			employeename = emp.getValue() + "-" + emp.getName() + ", " + emp.getHR_Job().getName() + ", "
					+ emp.getHR_Department().getName();
			if (orgname != null && orgname.length() > 1) {
				employeename = employeename + ", " + orgname;
			}
			Env.setContext(Env.getCtx(), "#employee", employeename);
		} catch (Exception e) {
		}
		message = Env.parseVariable(message, m_po, trxName, true);
		Env.setContext(Env.getCtx(), "#employee", "");
	}

	private String getEmailAddressForLeave(int from_C_BPartner_ID, int to_C_BPartner_ID, int AD_Client_ID,
			boolean firstLevelForward) {
		int jobgroup_no = 0;
		String email = "";
		//
		String sql = "";
		if (firstLevelForward) {
			sql = "Select l.value from 	hr_employee emp "
					+ "	join hr_job as job on (emp.hr_job_id = job.hr_job_id) \r\n"
					+ " join hr_list l on(l.hr_list_ID = job.hr_list_ID) " + "	where emp.ad_client_id =  "
					+ AD_Client_ID + " and emp.C_BPartner_ID= " + from_C_BPartner_ID;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					jobgroup_no = Integer.valueOf(rs.getString(1)).intValue();
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		//
		if (jobgroup_no == 11 || jobgroup_no == 12) {
			email = "hr@kazifarms.com";
		} else {
			email = getEmailAddressFromEmp(to_C_BPartner_ID, AD_Client_ID);
		}
		return email;
	}

	private String getEmailAddressFromEmp(int C_BPartner_ID, int AD_Client_ID) {
		String email = "";
		//
		String sql = " Select Email from  HR_Employee where AD_Client_ID=" + AD_Client_ID + " and C_BPartner_ID = "
				+ C_BPartner_ID + " and isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				email = rs.getString(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		return email;
	}

	//
	private int getMailTemplate(String name, int AD_Client_ID) {
		int mailtext_id = 0;

		String sql = " Select R_MailText_ID from  R_MailText where 	AD_Client_ID=" + AD_Client_ID
				+ " and lower(name) = '" + name.toLowerCase() + "' and isActive='Y' ";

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

}
