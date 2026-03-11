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
 *	Update MCost WithProduction Cost with in a Date Range
 *	
 *  @author Muntasim
 *  @date 12 Jan 11 11 :52 AM
 *  @version 1.0
 */
public class UpdateCostWithPCostProcess extends SvrProcess
{
	private int			m_AD_Org_ID= 0;
	private Timestamp	p_DateFrom = null;
	private Timestamp	p_DateTo = null;
	private Timestamp	p_CreatedDateFrom = null;
	private Timestamp	p_CreatedDateTo = null;
	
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
				qryExtn=qryExtn+" AND a.AD_Org_ID="+m_AD_Org_ID;
			}
			if(p_DateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(a.movementdate)>="+DB.TO_DATE(p_DateFrom);
			}
			if(p_DateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(a.movementdate)<="+DB.TO_DATE(p_DateTo);
			}
			if(p_CreatedDateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(a.Created)>="+DB.TO_DATE(p_CreatedDateFrom);
			}
			if(p_CreatedDateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(a.Created)<="+DB.TO_DATE(p_CreatedDateTo);
			}
			//Code to select the production orders  
			sql = "" +
			" update  m_cost mc set currentcostprice = " +
			" ( " +
			" select        main.unit_price " +
			" from " +
			" ( " +
			" select  (coalesce(sum(m_costdetail.amt),0)/coalesce(sum(c.movementqty),0)) as " +
			" unit_price " +
			" from         m_production a " + 
			"         join m_productionplan b on a.m_production_id=b.m_production_id " + 
			"         join m_productionline c on b.m_productionplan_id=c.m_productionplan_id " + 
			"         join m_costdetail on m_costdetail.m_productionline_id=c.m_productionline_id " +
			" where        c.movementqty > 0  " +
			"         and a.posted = 'Y' " +
			"          and a.processed = 'Y'  " +
			//"          and a.ad_org_id=1000028 " +
			//"          and a.created between '2010-02-01' and '2010-02-28'  " +
			" " +qryExtn +
			"          and b.m_product_id=mc.m_product_id " +
			" having sum(c.movementqty) <> 0 " +
			" ) as main " +
			" ) " +
			"  " +
			" where ad_org_id="+m_AD_Org_ID+" and m_costelement_id=1000001 " + 
			"  " +
			" and m_product_id in " +
			" ( " +
			" select  b.m_product_id " +
			" from         m_production a  " + 
			"         join m_productionplan b on a.m_production_id=b.m_production_id " + 
			"         join m_productionline c on b.m_productionplan_id=c.m_productionplan_id  " + 
			"         join m_costdetail on m_costdetail.m_productionline_id=c.m_productionline_id  " +
			" where        c.movementqty > 0  " +
			"         and a.posted = 'Y' " +
			"          and a.processed = 'Y' " +
			//"          and a.ad_org_id=1000028 " +
			//"          and a.created between '2010-02-01' and '2010-02-28' " +
			" " +qryExtn +
			" ) " +
			"  " +
			"";
			System.out.println("Update MCost With Production Cost Process Sql="+sql);
			n =DB.executeUpdate(sql, get_TrxName());
			if(n == 0)
			{
				log.warning("UpdateCostWithPCostProcess Not Updated. ");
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
		addLog("\n Updated:"+n+" Rows");
		Timestamp now22 = new Timestamp(System.currentTimeMillis());
		long now2=System.currentTimeMillis();
		System.out.println("DelProductionCostDetailProcess= ===now1:"+now1+"now2::"+now2);
		long diff = (now2 - now1)/1000;
		return "StratTime:"+now11+"EndTime:"+now22+ "\nDiff:"+diff +"Sec";
		
	}	//	doIt
}	//	