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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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


/**
 *	Process RepostProduction Batch	
 *	
 *  @author Muntasim
 *  @date 05 Aug 10
 *  @version 1.0
 *  @version 1.1 @date :16 Jan 11
 */
public class RepostProductionBatchProcess extends SvrProcess
{
	private int			m_AD_Org_ID= 0;
	//private int			m_M_Product_ID= 0;
	private Timestamp	p_DateFrom = null;
	private Timestamp	p_DateTo = null;
	private Timestamp	p_CreatedDateFrom = null;
	private Timestamp	p_CreatedDateTo = null;
	private int			p_M_Production_ID= 0;
	private String	    productIdStr= "";
	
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
				p_M_Production_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("M_Product_ID"))
				productIdStr = (String)para[i].getParameter();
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
		ArrayList orderList=new ArrayList();
		String msg="";
		int M_Production_ID=0;
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		try
		{
			String qryExtn="";
			if(m_AD_Org_ID>0)
			{
				qryExtn=" AND mp.AD_Org_ID="+m_AD_Org_ID;
			}
//			if(m_M_Product_ID>0)
//			{
//				qryExtn=qryExtn+" AND pl.M_Product_ID="+m_M_Product_ID;
//			}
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
			if(p_M_Production_ID>0)
			{
				qryExtn=qryExtn+" AND mp.m_production_id="+p_M_Production_ID;
			}

			//Code to select the processed production orders which has this consumed product 
			sql = "" +
			" select " +  
			" pp.m_production_id,mp.description ," +
			" to_char(max(mp.MovementDate),'YYYY-MM-DD') as movDate" + 
			" from   m_productionline pl,m_productionplan pp,m_production mp,m_attributesetinstance attibIns" + 
			" where   " +
			" pl.m_productionplan_id =  pp.m_productionplan_id" +  
			" and mp.m_production_id =  pp.m_production_id  " +
			" AND pl.AD_Client_ID=1000000   " +
			" AND pl.m_attributesetinstance_id=attibIns.m_attributesetinstance_id" + 
			" AND mp.processed='Y'" +
			" " +qryExtn +
//			" group by pl.m_product_id ,mp.description,pp.m_production_id,mp.MovementDate" +
//			" order by mp.MovementDate" +
			" group by pl.m_product_id ,mp.description,pp.m_production_id,mp.processedon" +
			" order by mp.processedon" +
			"";
			System.out.println("Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				M_Production_ID = rs.getInt(1);
				orderList.add(M_Production_ID);			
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
		}

		String first="";
		String last="";
		int count=0;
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
		//repostOrder(1005557);
		msg="Reposted:"+count;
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
		if (record_id == 0)
				return null;
		//MProduction mp=new MProduction(Env.getCtx(),record_id,null);
		MProduction mp=new MProduction(Env.getCtx(),record_id,get_TrxName()); // 16 Jan 10
		Doc_Production doc = this.getProductionDoc(mp);
		System.out.println("doc.getTrxName()::"+doc.getTrxName());
		boolean force=true;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		mp = null;
		return postStr;
	}	//	repostOrder
}	//	