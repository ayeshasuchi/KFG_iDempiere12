package org.eevolution.process;
//org.eevolution.process.SendMessage

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.*;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.eevolution.model.X_KFG_Sms;




public class SendMessage extends SvrProcess
{
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	private boolean isSentAll = false;
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (name.equals("Send All"))
			{
				isSentAll = "Y".equals(para[i].getParameter());
			}
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
			//send all message
		}
	}	//	prepare

	/**
	 *  Perform process.
	 *  @return Message (translated text)
	 *  @throws Exception if not successful
	 */
	protected String doIt () throws Exception
	{
		java.sql.Connection conn = null;
		java.sql.Statement st = null;
		int inserted = 0;
		int no = 0;
		/**
		 * Update the old message that are sent from gnokii table
		 */
		String sqlUpdate = "UPDATE KFG_SMS ks SET IsSent = 'Y' " +
				"WHERE ks.IsSent = 'N' AND ks.Processed = 'Y' AND ks.IsActive = 'Y'" +
				" AND ks.SMS_ID = (SELECT o.id FROM outbox o WHERE o.id = ks.SMS_ID AND o.processed = 't')";
		int updated = DB.executeUpdate(sqlUpdate,get_TrxName());
		if(isSentAll)
		{
			String sql = "SELECT KFG_SMS_ID FROM KFG_SMS " +
					"WHERE IsSent = 'N' AND Processed = 'N' AND IsActive = 'Y' AND SMS_ID = 0";
			PreparedStatement pstmt = null;
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery ();
				
				//Open the connection to update
				conn = DB.getConnectionRW(true);
				if(conn != null)
					st = conn.createStatement();
				
				while (rs.next ())
				{
					X_KFG_Sms sms = new X_KFG_Sms(getCtx(),rs.getInt("KFG_SMS_ID"),get_TrxName());
					
					String number = "'"+sms.getPhoneNumber()+"'";
					String text = "'"+sms.getTextMsg()+"'";
					String not_before = "";
					String not_after = "";
			
					if(sms.getNot_Before().length() == 8)
					{
						not_before = "'"+sms.getNot_Before()+"'";
					}
					else
						not_before = "'00:00:00'";
					
					if(sms.getNot_After().length() == 8)
					{
						not_after = "'"+sms.getNot_After()+"'";
					}
					else
						not_after = "'23:59:59'";
					
					sql = "select nextval('outbox_id_seq')";
					int id = DB.getSQLValue(get_TrxName(), sql);
					
					sql = "insert into outbox (\"id\",\"number\",\"text\",\"not_before\",\"not_after\") " +
							"values("+id+","+number+","+text+","+not_before+","+not_after+")";
					
					if(st != null)
						no = st.executeUpdate(sql);
					if(no > 0)
					{
						sms.setProcessed(true);
						sms.setSMS_ID(id);
						sms.save();
						inserted += 1;
					}
			
					
				}
				rs.close ();
				pstmt.close ();
				pstmt = null;
				
			}
			catch (Exception e)
			{
				log.log (Level.SEVERE, sql, e);
			}
			finally
			{
				
			}
			
		}
		else
		{
			X_KFG_Sms sms = new X_KFG_Sms(getCtx(),getRecord_ID(),get_TrxName());
			
			String number = "'"+sms.getPhoneNumber()+"'";
			String text = "'"+sms.getTextMsg()+"'";
			String not_before = "";
			String not_after = "";
	
			if(sms.getNot_Before().length() == 8)
			{
				not_before = "'"+sms.getNot_Before()+"'";
			}
			else
				not_before = "'00:00:00'";
			
			if(sms.getNot_After().length() == 8)
			{
				not_after = "'"+sms.getNot_After()+"'";
			}
			else
				not_after = "'23:59:59'";
			
			String sql = "select nextval('outbox_id_seq')";
			int id = DB.getSQLValue(get_TrxName(), sql);
			
			sql = "insert into outbox (\"id\",\"number\",\"text\",\"not_before\",\"not_after\") " +
					"values("+id+","+number+","+text+","+not_before+","+not_after+")";
			
			
			try
			{
				conn = DB.getConnectionRW(true);
				
				if(conn != null)
					st = conn.createStatement();
				if(st != null)
					no = st.executeUpdate(sql);
				if(no > 0)
				{
					sms.setProcessed(true);
					sms.setSMS_ID(id);
					sms.save();
					inserted += 1;
				}
			}
			catch (Exception e) 
			{
				
			}
			finally
			{
				if(st != null)
					st.close();
				if(conn != null)
					conn.close();
			}
		}
		
		return ""+inserted+" Message queued for sending, "+updated+ " Record(s) updated";
	}	
		
}
