package org.compiere.process;


import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.model.MAcctProcessor;
import org.compiere.model.MProcess;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;

/**
 *	UpdateMatchingProcessedOn in Scheduler
 *	
 *  @author Muntasim 
 *  @version 1.1 
 *  @date 08 June 10 10.21AM
 */
// shyamal: client will be the scheduler client

public class UpdateMatchingProcessedOn extends SvrProcess
{
		/**
		 *  Prepare - e.g., get Parameters.
		 */
	protected void prepare()
	{
	}	//	prepare

	/**
	 *  Perform process.
	 *  @return Message (translated text)
	 *  @throws Exception if not successful
	 */
	protected String doIt () throws Exception
	{
		Timestamp now11 = new Timestamp(System.currentTimeMillis());
		long now1 = System.currentTimeMillis();
		String sql ="";
		
		int clientID=getAD_Client_ID();  //add by shyamal

		//Code to update the MatchPO
		//if mpo.created > il.Created 
		//   then mpo.created
		//else  il.Created+20 second
			   
		int M_MatchPOUpdated = 0; 
		sql = "" +
		" SELECT " +
		" M_MatchPO_ID," +
        	" CASE" +
		" WHEN mpo.created > il.Created THEN mpo.created" +
		" ELSE il.Created+ interval '20 second'" +
		" END   " +
		" ,mpo.created as mpoCreated,il.Created as ilCreated" +
		" FROM " +
		" M_MatchPO mpo" +
		" join c_invoiceline il on (il.c_invoiceline_id = mpo.c_invoiceline_id )" +
		" join c_invoice cinv on (cinv.c_invoice_id = il.c_invoice_id )" +
		" WHERE " +
		" mpo.AD_Client_ID = "+clientID+" AND " +
		" mpo.processedOn IS NULL AND " +
		" mpo.isActive = 'Y' AND " +
		" cinv.posted ='Y' " +
		//" AND M_MatchPO_ID in (1118243,1118244,1118245,1118246)" +
		//" AND M_MatchPO_ID in (1196047,1196048)" +
        "";
		
		log.fine("Sql="+sql);
		System.out.println("Sql="+sql);
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		try
		{
			int count=0;
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int M_MatchPO_ID = rs.getInt("M_MatchPO_ID");
				Timestamp ts = rs.getTimestamp(2);//2
				long mili = ts.getTime();
				int nano = ts.getNanos();
				double value = Double.parseDouble(Long.toString(mili) + "." + Integer.toString(nano));
				BigDecimal value2 = new BigDecimal(value);
				String sqlUpdate = "UPDATE M_MatchPO SET processedOn = "+value2+" WHERE M_MatchPO_ID = "+M_MatchPO_ID +" AND AD_Client_ID = "+clientID+"";
				System.out.println("sqlUpdate"+sqlUpdate);
				int n = DB.executeUpdate(sqlUpdate, get_TrxName());
				if(n != 1)
				{
					log.warning("M_MatchPO was not updated correctly");
				}
				else
				{
					M_MatchPOUpdated =M_MatchPOUpdated+ 1;
					//System.out.println("M_MatchPOUpdated::"+M_MatchPOUpdated);
				}
			}
			System.out.println("M_MatchPOcount::"+count);	
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		finally
		{
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
				
		//Code to update the MatchInv
		int M_MatchInvUpdated = 0; 
		sql = "" +
				" SELECT " +
				" M_MatchInv_ID," +
		        " CASE" +
				" WHEN minv.created > il.Created THEN minv.created" +
				" ELSE il.Created+ interval '20 second'" +
				" END   " +
				" ,minv.created as minvCreated,il.Created as ilCreated" +
				" FROM " +
				" M_MatchInv minv" +
				" join c_invoiceline il on (il.c_invoiceline_id = minv.c_invoiceline_id )" +
				" join c_invoice cinv on (cinv.c_invoice_id = il.c_invoice_id )" +
				" WHERE " +
				" minv.AD_Client_ID = "+clientID+" AND " +
				" minv.processedOn IS NULL AND " +
				" minv.isActive = 'Y' AND " +
				" cinv.posted ='Y'  " +
				//" AND M_MatchInv_ID in (1118243,1118244,1118245,1118246)" +
				//" AND M_MatchInv_ID in (1118243,1118244,1118245,1118246)" +
				//" AND M_MatchInv_ID in (1210017,1210018,1210019,1210020)" +
				"";

		log.fine("Sql="+sql);
		System.out.println("Sql="+sql);
		pstmt = null;
		rs =null;
		try
		{
			int count=0;
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int M_MatchInv_ID = rs.getInt("M_MatchInv_ID");
				Timestamp ts = rs.getTimestamp(2);//2
				long mili = ts.getTime();
				int nano = ts.getNanos();
				double value = Double.parseDouble(Long.toString(mili) + "." + Integer.toString(nano));
				BigDecimal value2 = new BigDecimal(value);
				String sqlUpdate = "UPDATE M_MatchInv SET processedOn = "+value2+" WHERE M_MatchInv_ID = "+M_MatchInv_ID +" AND AD_Client_ID = "+clientID+"";
				System.out.println("sqlUpdate"+sqlUpdate);
				int n = DB.executeUpdate(sqlUpdate, get_TrxName());
				if(n != 1)
				{
					log.warning("M_MatchInv was not updated correctly");
				}
				else
				{
					M_MatchInvUpdated =M_MatchInvUpdated+ 1;
					//System.out.println("M_MatchInvUpdated::"+M_MatchInvUpdated);
				}
			}
			System.out.println("M_MatchInvcount::"+count);
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		finally
		{
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}

		Timestamp now22 = new Timestamp(System.currentTimeMillis());
		long now2=System.currentTimeMillis();
		System.out.println("UpdateMatchingProcessedOn==================================================================================================================Start time::"+now11);		
		System.out.println("UpdateMatchingProcessedOn==================================================================================================================End time::"+now22);
		System.out.println("UpdateMatchingProcessedOn= ===now1:"+now1+"now2::"+now2);
		long diff = (now2 - now1)/1000;
		return "StratTime:"+now11+"EndTime:"+now22+ "\nDiff:"+diff +"\n" +M_MatchPOUpdated+" MatchPO updated, "+M_MatchInvUpdated +" MatchInvoice updated ";
	}	
}
