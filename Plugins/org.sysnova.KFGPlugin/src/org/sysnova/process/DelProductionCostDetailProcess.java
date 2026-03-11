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
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;


/**
 *	Delete costdetail of production 
 *	
 *  @author Muntasim
 *  @date 09 Jan 11 05 :22 PM
 *  @version 1.0
 */
public class DelProductionCostDetailProcess extends SvrProcess 
{
	private int			m_AD_Org_ID= 0;
	private Timestamp	p_DateFrom = null;
	private Timestamp	p_DateTo = null;
	private Timestamp	p_CreatedDateFrom = null;
	private Timestamp	p_CreatedDateTo = null;
	private String		p_M_Production_ID= "";
	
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
			else if (name.equals("DateFrom"))
				p_DateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("DateTo"))
				p_DateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("CreatedDateFrom"))
				p_CreatedDateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("CreatedDateTo"))
				p_CreatedDateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("M_Production_ID"))
				p_M_Production_ID =  (String)para[i].getParameter(); 

		} 
	}   //  prepare

	/**
	 * 	Process Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		Timestamp now11 = new Timestamp(System.currentTimeMillis());
		long now1 = System.currentTimeMillis();
		
		String msg="";
		String sql="";
		String qryExtn="";
		
		int n =0;
		try
		{
			if(m_AD_Org_ID>0)
			{
				qryExtn=qryExtn+" AND mp.AD_Org_ID="+m_AD_Org_ID;
			}
			if(p_DateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(mp.movementdate)>="+DB.TO_DATE(p_DateFrom);
			}
			if(p_DateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(mp.movementdate)<="+DB.TO_DATE(p_DateTo);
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
			 
			
			//Code to select the production orders  
			sql = "" +
			//" select  " +
			//" m_costdetail_id,m_productionline_id,m_product_id,qty,amt,amt/qty,created" +
			" DELETE " +
			" from m_costdetail where m_productionline_id in " +
			" ( " +
			" SELECT m_productionline_id FROM m_productionline " +
			" WHERE " +
			" m_productionPLAN_id in " +
			"    ( " +
			"    select " +
			"    PP.M_productionplan_ID " +
			"    from   m_productionline pl,m_productionplan pp,m_production " +
			"   mp,m_attributesetinstance attibIns " +
			"    where " +
			"    pl.m_productionplan_id =  pp.m_productionplan_id " +
			"    and mp.m_production_id =  pp.m_production_id " +
			"    AND pl.AD_Client_ID=1000000 " +
			"    AND pl.m_attributesetinstance_id=attibIns.m_attributesetinstance_id " +
			"    AND mp.processed='Y' " +
			//"    AND TRUNC(mp.Created)>= '2010-01-01' " +
			//"    AND TRUNC(mp.Created)<= '2011-01-08' " +
			//"     and mp.ad_org_id = 1000028 " +
			" " +qryExtn +
			"     ) " +
			" ) " +
			"";
			System.out.println("Sql="+sql);
			n =DB.executeUpdate(sql, get_TrxName());
			if(n == 0)
			{
				log.warning("Cost detail Not Deleted. ");
			}
			else
			{
				
			}
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		finally
		{
		}
		addLog("\n Deleted:"+n);
		Timestamp now22 = new Timestamp(System.currentTimeMillis());
		long now2=System.currentTimeMillis();
		System.out.println("DelProductionCostDetailProcess= ===now1:"+now1+"now2::"+now2);
		long diff = (now2 - now1)/1000;
		return "StratTime:"+now11+"EndTime:"+now22+ "\nDiff:"+diff +"Sec";
		
	}	//	doIt
}	//	