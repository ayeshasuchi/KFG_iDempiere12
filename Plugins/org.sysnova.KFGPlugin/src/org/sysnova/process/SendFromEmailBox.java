package org.sysnova.process;

import org.compiere.model.MClient;
import org.sysnova.model.MClientExt;
import org.sysnova.model.X_T_EmailBox;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;

import org.compiere.util.DB;
import org.compiere.util.Env;

import java.sql.Timestamp;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;

public class SendFromEmailBox  extends SvrProcess{
	
	String global_Info="";

	protected void prepare ()
	{

		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}

	}	

	/**
	 * 	Process
	 *	@return info
	 * @throws SQLException 
	 *	@throws Exception
	 */

	protected String doIt () throws SQLException {

		int count=0;
		int update_count=0;
		int toSent_count=0;
		boolean isSave=true;
		
		ArrayList mailList=getPendingEmailList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		MClientExt client = new MClientExt(Env.getCtx(), AD_Client_ID, get_TrxName());
		
		//MClient client = MClient.get(getCtx(),AD_Client_ID);
		
		for(int i=0;i<mailList.size();i++) {
			int T_EmailBox_ID=(Integer)mailList.get(i);
			
			X_T_EmailBox email= new X_T_EmailBox(Env.getCtx(),T_EmailBox_ID,get_TrxName());

			if(!email.processed_api()) {
				toSent_count=toSent_count+1;
				
				boolean isSendEmail=client.sendEMailWithHtml(email.getEMail(), email.getSubject(), email.getText(), null,email.IsHtml());
				Timestamp processed_date=Env.getContextAsDate(Env.getCtx(), "#Date");
				
				email.setprocessed_api(isSendEmail);
				email.setprocessedDate(processed_date);
				if(email.save()) {		
					update_count=update_count+1;
				}
				else {
					global_Info=global_Info+" Could not update in Emailbox . ID : "+T_EmailBox_ID;
				}
				
				if(isSendEmail)
					count=count+1;
			}
		}
		
		global_Info=global_Info
			+" Total To Be Sent Email : "+toSent_count+"."
			+" Total Sent Email : "+count+"."
			+" Total Updated Email in EmailBox : "+update_count+"."
			;
		return global_Info;
	}
	
	private ArrayList getPendingEmailList() {
		
		ArrayList mail_list= new ArrayList();
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "Select T_EmailBox_ID from T_EmailBox"
				+ " where processed_api='N' and Email is not null"
				+ " order by T_EmailBox_ID "
				;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next ())
			{
				mail_list.add(rs.getInt(1));
			}
		}
		catch (Exception e)	{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs= null;
			pstmt = null;
		}
		
		return mail_list;
	}
}
					

	 
