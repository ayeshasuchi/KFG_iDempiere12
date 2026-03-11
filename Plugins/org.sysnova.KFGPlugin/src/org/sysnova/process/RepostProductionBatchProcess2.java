/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.logging.Level;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Production;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MProduction;
import org.compiere.model.X_M_Production;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;

//##################### Start: T20 ##################
/*
 * unused packages
import org.apache.ecs.xhtml.pre;
import org.compiere.model.MPriceList;
import java.util.StringTokenizer;
import java.math.BigInteger;
 * */
//##################### End: T20 ####################

/**
 *	Process RepostProduction Batch with Pricelist	 
 *	
 *  @author Muntasim
 *  @date 30 May 11
 *  @version 1.1
 *  
 *  @updated by: Masud @ Sysnova
 *  @date 03 Jan 12
 */
public class RepostProductionBatchProcess2 extends SvrProcess 
{
	private int			m_AD_Org_ID;
	private Timestamp	p_DateFrom;
	private Timestamp	p_DateTo;
	private Timestamp	p_CreatedDateFrom;
	private Timestamp	p_CreatedDateTo;
	private int		p_M_Production_ID;
	private String	    productIdStr= "";
	private int			p_M_Locator_ID;
	private String m_trxName1;
	private Timestamp	p_Date;
	
	/**
	 *  Prepare - get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("AD_Org_ID"))
				m_AD_Org_ID = ((BigDecimal)para[i].getParameter()).intValue();
//			else if (name.equals("M_Product_ID"))
//				m_M_Product_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("DateFrom"))
				p_DateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("DateTo"))
				p_DateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("CreatedDateFrom"))
				p_CreatedDateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("CreatedDateTo"))
				p_CreatedDateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("M_Production_ID"))
				p_M_Production_ID =  ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("M_Product_ID"))
				productIdStr = (String)para[i].getParameter();
			else if (name.equals("M_Locator_ID"))
				p_M_Locator_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("Date"))
				p_Date = (Timestamp)para[i].getParameter();
		}
	}   //  prepare

	/**
	 * 	Process Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		
		System.out.println("doIt  get_TrxName()::"+get_TrxName());
		Timestamp now11 = new Timestamp(System.currentTimeMillis());
		long now1 = System.currentTimeMillis();

		ArrayList orderList=new ArrayList();
		ArrayList orderList_str=new ArrayList();
		String msg="";
		int M_Production_ID=0;
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;

		String year_str=""+(p_Date.getYear()+1900);
		
		Connection con = null;
       CallableStatement proc_stmt = null;
       
		try
		{
		
	 //comment by shyamal 		
			/*	String qryExtn="";
			if(m_AD_Org_ID>0)
			{
				qryExtn=" AND mp.AD_Org_ID="+m_AD_Org_ID;
			}
			if(p_M_Locator_ID>0)  
			{
				qryExtn=qryExtn+" AND pl.M_Locator_ID="+p_M_Locator_ID;
			}
				
			if(!productIdStr.equals(""))
			{
				qryExtn=qryExtn+" AND  pl.M_Product_ID in ("+productIdStr+")";
			}
			if(p_DateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(mp.MovementDate)>="+DB.TO_DATE(p_DateFrom);
			}
			if(p_DateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(mp.MovementDate)<="+DB.TO_DATE(p_DateTo);
			}
			if(p_CreatedDateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(mp.Created)>="+DB.TO_DATE(p_CreatedDateFrom);
			}
			if(p_CreatedDateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(mp.Created)<="+DB.TO_DATE(p_CreatedDateTo);
			}
			if(!p_M_Production_ID.equals(""))
			{
				qryExtn=qryExtn+" AND mp.m_production_id in ("+p_M_Production_ID+")";
			}  
			*/
			//Code to select the processed production orders which has this consumed product 
//			sql = "" +
//			" select " +  
//			" pp.m_production_id,mp.description ," +
//			" to_char(max(mp.MovementDate),'YYYY-MM-DD') as movDate" + 
//			" from   m_productionline pl,m_productionplan pp,m_production mp,m_attributesetinstance attibIns" + 
//			" where   " +
//			" pl.m_productionplan_id =  pp.m_productionplan_id" +  
//			" and mp.m_production_id =  pp.m_production_id  " +
//			" AND pl.AD_Client_ID=1000000   " +
//			" AND pl.m_attributesetinstance_id=attibIns.m_attributesetinstance_id" + 
//			" AND mp.processed='Y'" +
//			" " +qryExtn +
//			" group by pl.m_product_id ,mp.description,pp.m_production_id,mp.processedon" +
//			" order by mp.processedon" +
//			"";
		/*	sql = "" +
			" select distinct pp.m_production_id,mp.processedon,pl.m_locator_id " +  
			" from   m_productionline pl,m_productionplan pp,m_production mp,m_attributesetinstance attibIns" + 
			" where   " +
			" pl.m_productionplan_id =  pp.m_productionplan_id" +  
			" and mp.m_production_id =  pp.m_production_id  " +
			" AND pl.AD_Client_ID=1000000   " +
			" AND pl.m_attributesetinstance_id=attibIns.m_attributesetinstance_id" + 
			" AND mp.processed='Y'" +
			" " +qryExtn +
			" group by pl.m_product_id ,mp.description,pp.m_production_id,mp.processedon,pl.m_locator_id" +
			" order by pl.m_locator_id,mp.processedon " +
			"";  */
			
		// code add by shyamal 02-05-12
			
			con = DB.getConnectionRW(true);
			proc_stmt = con.prepareCall("{ call production_repost("+m_AD_Org_ID+","+p_M_Locator_ID+",'"+p_DateFrom+"','"+p_DateTo+"','"+p_M_Production_ID+"') }");	
			proc_stmt.execute();
			
			//String sql1 = " select * from production_repost("+m_AD_Org_ID+","+p_M_Locator_ID+",'"+p_DateFrom+"','"+p_DateTo+"') ";
		//	PreparedStatement pstmt1 = null; pstmt1 = DB.prepareStatement (sql1, get_TrxName());
			//pstmt1.executeQuery ();
			
			sql=" select m_production_id from t_productionrepost t where t.ad_org_id="+m_AD_Org_ID+" and ("+p_M_Locator_ID+"=0 or t.m_locator_id="+p_M_Locator_ID+") "+
					" and t.movementdate between '"+p_DateFrom+"' and '"+p_DateTo+"' and ('"+p_M_Production_ID+"'=0 or t.m_production_id='"+p_M_Production_ID+"') order by serial";
			
			
			System.out.println("Sql="+sql);  
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				M_Production_ID = rs.getInt(1);
				if(!orderList_str.contains(""+M_Production_ID))
				{	
					orderList.add(M_Production_ID);
					orderList_str.add(""+M_Production_ID); 
				}
			}
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		finally
		{
			if(rs !=null)
				rs.close ();
			if(pstmt !=null)
			pstmt.close ();
			pstmt = null;
			if(con!=null)
			con.close();
			con=null;
			if(proc_stmt!=null)
			proc_stmt.close();
			proc_stmt=null; 
		}
		
		this.commitEx(); 

		String first=""; 
		String last="";  
		int count=0;    		
		Trx trx9=null;
		try 
		{
			String trxName9="repostProduction#"+year_str+"#";
			trx9 = Trx.get(Trx.createTrxName(trxName9), true);
			//System.out.println("trx9.getTrxName()::"+trx9.getTrxName());
			//System.out.println("IsTransaction Active: "+trx9.isActive());
	      	trx9.start();
	      	if(trx9.isActive()) 
		    {  
		      	set_TrxName1(trx9.getTrxName());	
				for(int i=0;i<orderList.size();i++)
				{
					M_Production_ID=((Integer)orderList.get(i)).intValue();
					String retMsg=repostOrder(M_Production_ID);
					if(i==0)
						first="First:"+M_Production_ID;
					if(i==orderList.size()-1)
						last="Last :"+M_Production_ID;
					if(retMsg==null)
						count++;
				}
				trx9.commit(true);
		    }
		} catch (SQLException e) 
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
			trx9.rollback();
		}
		finally
		{
	        if(trx9 != null)
	        	trx9.close();
	        trx9 = null;
	        set_TrxName1(null);
		}		
		//repostOrder(1005557);
		
		Timestamp now22 = new Timestamp(System.currentTimeMillis());
		long now2=System.currentTimeMillis();
		//System.out.println("===now1:"+now1+"now2::"+now2);
		long diff = (now2 - now1)/1000;
		String req_time="StratTime:"+now11+"EndTime:"+now22+ "\nDiff:"+diff +"Sec";

		
		msg="\n"+req_time;
		addLog("Reposted:"+count);
		addLog(first+"\n"+last);
		return msg; 
	}	//	doIt
	
	
	private Doc_Production getProductionDoc(X_M_Production production)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_Production doc = (Doc_Production) Doc.get(ass, X_M_Production.Table_ID, production.getM_Production_ID(), false, production.get_TrxName());
		return doc;
	}

	
	/**
	 * 	repost Order
	 */
	private String repostOrder(int record_id)
	{
		String postStr="";
			if (record_id == 0)
					return null;
			MProduction mp=new MProduction(Env.getCtx(),record_id,get_TrxName1()); 
	      	Doc_Production doc = this.getProductionDoc(mp); // 30 May 11
			//System.out.println("doc.getTrxName()::"+doc.getTrxName());
			boolean force=true;
			boolean repost=true;
			postStr=doc.post(force, repost);
			mp = null;
		return postStr;
	}	//	repostOrder
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName1 (String trxName1)
	{
		m_trxName1 = trxName1;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName1()

	{
		return m_trxName1;
	}	//	getTrx
	
}	//	
