package org.sysnova.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.model.MClient;
import org.sysnova.model.MHRRecruitmentRequisition;
import org.sysnova.model.MLeaveApplication;
import org.compiere.model.MMailText;
import org.compiere.model.MOrg;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.model.MClientExt;
import org.sysnova.model.MHREmployee;

public class SendToRecommender extends SvrProcess {

	int T_HR_RecruitmentRequisition_ID =0;
	
	@Override
	protected void prepare() {
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
		T_HR_RecruitmentRequisition_ID = getRecord_ID();
	}

	@Override
	protected String doIt() throws Exception {
		
		if(T_HR_RecruitmentRequisition_ID <= 0) {
			throw new IllegalArgumentException("Record missing"); 
		}
		boolean isCommit= true;
		String info="";
		
		MHRRecruitmentRequisition req = new MHRRecruitmentRequisition(Env.getCtx(), T_HR_RecruitmentRequisition_ID, get_TrxName());
		
		if(req.getRecommender1_ID() <= 0) {
			throw new IllegalArgumentException("Recommender1  is mandatory");				
		}else {
			
			System.out.println("req stauts: "+req.getDocStatus());
			
			if(req.isSentToRecommender() && !req.getDocStatus().equals("NA")) {
				throw new IllegalArgumentException("Document Already sent for Recommendation");		
			}else {
				
				//=========================
				req.setIsSentToRecommender(true);
				req.setRequisitionReferenceNo(req.getDocumentNo());
				req.setSentToRecDate(new Timestamp(System.currentTimeMillis()));		
				
				if(req.getDocStatus().equals("NA")) {
					
					//req.setRecommender1_ID(0);
					req.setRecommender1_Date(null);
					req.setRecommender1Approved(false);
					req.setRecommender1_Msg("");

					req.setRecommender2_ID(0);
					req.setRecommender2_Date(null);
					req.setRecommender2Approved(false);
					req.setRecommender2_Msg("");
					
					req.setRecommender3_ID(0);
					req.setRecommender3_Date(null);
					req.setRecommender3Approved(false);
					req.setRecommender3_Msg("");
					
					req.setRecommender4_ID(0);
					req.setRecommender4_Date(null);
					req.setRecommender4Approved(false);
					req.setRecommender4_Msg("");
					
					req.setRecommender5_ID(0);
					req.setRecommender5_Date(null);
					req.setRecommender5Approved(false);
					req.setRecommender5_Msg("");
					
					req.setRecommender6_ID(0);
					req.setRecommender6_Date(null);
					req.setRecommender6Approved(false);
					req.setRecommender6_Msg("");
					
					req.setRecommender7_ID(0);
					req.setRecommender7_Date(null);
					req.setRecommender7Approved(false);
					req.setRecommender7_Msg("");
					
					req.setRecommender8_ID(0);
					req.setRecommender8_Date(null);
					req.setRecommender8Approved(false);
					req.setRecommender8_Msg("");
					
					req.setHR_Approver1_ID(0);
					req.setHR_Approver1Date(null);
					req.setHR_Approver1Approved(false);
					req.setHR_Approver1_Msg("");
					
					req.setHR_Approver2_ID(0);
					req.setHR_Approver2Date(null);
					req.setHR_Approver2Approved(false);
					req.setHR_Approver2_Msg("");
					
					req.setGMHRDate(null);
					req.setGMHR_ID(0);
					req.setGM_Msg("");
				}
				
				if(!req.save()) {
					throw new IllegalArgumentException("Document not sent");	
				}else {
					boolean isprocessed = req.processIt(req.DOCACTION_Prepare);

					if (isprocessed == false) {
						isCommit = false;
						info = info + "Document not completed; " + req.getProcessMsg() + "\n";

					} else {
						if (!req.save()) {
							isCommit = false;
							info = info + "Document not completed; " + req.getProcessMsg() + "\n";

						} else {
							// cnt++;
							info = info + "\nDocument: " + req.getDocumentNo();
						}
					}
				}				
				//===========================
			}
		}
		
		if(!isCommit)
			throw new IllegalArgumentException(info);
		else
			sentMail(req.getRecommender1_ID(),req);
				
		return "Sent to Recommender successfully";
	}

	private void sentMail(int recommender1_ID, MHRRecruitmentRequisition req) {
		
		if(recommender1_ID > 0) {
			MHREmployee emp = new MHREmployee(Env.getCtx(), req.getHR_Employee_ID(), null);	
			//MClient client = MClient.get(getCtx(), emp.getAD_Client_ID());
			MClientExt client = new MClientExt(Env.getCtx(), emp.getAD_Client_ID(), get_TrxName());

			int mailText_ID=getMailTemplate("ForwardToRR",emp.getAD_Client_ID());
			
			if(mailText_ID > 0) {
				MMailText mailtext = new MMailText(getCtx(),mailText_ID,null);
				mailtext.setPO(req);

				String subject = mailtext.getMailHeader();

				String message = mailtext.getMailText(true)
				+ "\n-----\n";
				
				if(req != null) {
					
					try {
						
						String orgname = "";
						
						if(emp.getAD_Org_ID() > 0)
						{
							MOrg org = new MOrg(Env.getCtx(), emp.getAD_Org_ID(), get_TrxName());
							orgname= org.getName();
						}
						String employeename = "";
						if(orgname != null && orgname.length() > 1) {
							employeename = emp.getValue()+"-"+emp.getName()
							+", "+emp.getHR_Job().getName()+", "+emp.getHR_Department().getName() +", "+orgname;
						}else {
							employeename = emp.getValue()+"-"+emp.getName()
							+", "+emp.getHR_Job().getName()+", "+emp.getHR_Department().getName();
						}
						
						Env.setContext(getCtx(), "#employee", employeename);
					} catch (Exception e) {							
					}
					message = Env.parseVariable(message, req, get_TrxName(), true);
					Env.setContext(getCtx(), "#employee", "");
				}
				MHREmployee empSup = new MHREmployee(Env.getCtx(), recommender1_ID, null);		
				String tomail = getEmailAddress(empSup.getC_BPartner_ID(),empSup.getHR_Job_ID());//to.getEMail();

				if(tomail != null && req != null ) {
					//tomail="ayesha.siddika@sysnova.com";
					boolean isSendEmail=client.sendEMailWithHtml(tomail, subject, message, null,true);
				}				
			}			
		}			
	}
	
	private int getPersonalUserID(int C_Bpartner_ID) {
		
		int  User_ID =0;
		String sql ="select usr.AD_User_ID from AD_User usr " + 
				"		join AD_User_Roles rusr on(usr.AD_User_ID = rusr.AD_User_ID) " + 
				"		join AD_Role role on(role.AD_Role_ID = rusr.AD_Role_ID) " + 
				"		where usr.C_Bpartner_ID = " + C_Bpartner_ID+
				"		and role.name like 'Payroll Personal Information%' "
				+ " and usr.isActive='Y'  and rusr.isActive ='Y' and role.isActive ='Y' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				User_ID =rs.getInt(1);
			}
			rs.close();
			pstmt.close();
			

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			
		}
		return User_ID;
	}
	
	private int getMailTemplate (String name, int client_ID)
	{
		int mailtext_id=0;
	
		String sql =   " Select R_MailText_ID "
				+ " from  R_MailText "
				+ " where 	AD_Client_ID="+client_ID
				+ " and lower(name) = '"+name.toLowerCase()+"'"
				+ " and isActive='Y' "
				;		

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql,null);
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
	//====End by Shusmita
//=============Added by ayesha

	private String getEmailAddress(int C_BPartner_ID , int HR_Job_ID) {
		
		String  email="";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//int jobcant = 0;
		int jobgroup_no = 0;
		String jobg="";
	
		String query = "Select l.value "
					+ " from HR_Job job "
					+ " left join hr_list l on(l.hr_list_ID = job.hr_list_ID)"
					+ " where job.HR_Job_ID = "+HR_Job_ID;
		//jobcant = DB.getSQLValue(get_TrxName(), query);
		
		try {
			PreparedStatement pstmt = DB.prepareStatement(query,null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				jobg=rs.getString(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, query, e);
		}
		jobgroup_no = Integer.valueOf(jobg).intValue();
		
		String sql = "";
		
		if(jobgroup_no == 11 || jobgroup_no == 12) { //if(jobcant == 11 || jobcant == 12) {  //if(jobcant >=11) {
			email = "hr@kazifarms.com";
		}else {
		
		
			sql = " Select Email "
				+ " from  HR_Employee "
				+ " where 	AD_Client_ID="+AD_Client_ID
				+ " and C_BPartner_ID = "+C_BPartner_ID
				+ " and isActive='Y' "
				;		

			try {
				PreparedStatement pstmt = DB.prepareStatement(sql,null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					email=rs.getString(1);
				}
	
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
			
		return email;
	}
	
	private String getEmailAddress(int C_BPartner_ID, MLeaveApplication lvapp, boolean isforwarded) {
		String  email="";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//int jobcant = 0;
		int jobgroup_no = 0;
		String jobg="";
		if(lvapp!=null) {
			String query = "Select l.value "
					+ " from HR_Job job "
					+ " left join hr_list l on(l.hr_list_ID = job.hr_list_ID)"
					+ " where job.HR_Job_ID = "+lvapp.getHR_Job_ID();
			//jobcant = DB.getSQLValue(get_TrxName(), query);
			
			try {
				PreparedStatement pstmt = DB.prepareStatement(query,null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					jobg=rs.getString(1);
				}
	
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, query, e);
			}
			jobgroup_no = Integer.valueOf(jobg).intValue();
		}
		
		if(isforwarded) {
			
			String sql ="Select Distinct job.name as desig,  dept.name as dept, job.jobcant  \r\n" + 
					 ", l.value " + 
					"				from 	hr_employee emp  \r\n" + 
					"				 join hr_job as job on (emp.hr_job_id = job.hr_job_id) \r\n" +
					" 				 join hr_list l on(l.hr_list_ID = job.hr_list_ID) "+
					"				 join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) 				 \r\n" + 
					"				 where emp.ad_client_id =  " + AD_Client_ID+
					"				 and emp.C_BPartner_ID= "+C_BPartner_ID; 
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					jobgroup_no = Integer.valueOf(rs.getString(4)).intValue();
				}
				rs.close();
				pstmt.close();				

			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
				
			}			
		}
		
		
		String sql = "";
		
		if(jobgroup_no == 11 || jobgroup_no == 12) { //if(jobcant == 11 || jobcant == 12) {  //if(jobcant >=11) {
			email = "hr@kazifarms.com";
		}else {
		
		
			sql = " Select Email "
				+ " from  HR_Employee "
				+ " where 	AD_Client_ID="+AD_Client_ID
				+ " and C_BPartner_ID = "+C_BPartner_ID
				+ " and isActive='Y' "
				;		

			try {
				PreparedStatement pstmt = DB.prepareStatement(sql,null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					email=rs.getString(1);
				}
	
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
			
		return email;
	}

}
