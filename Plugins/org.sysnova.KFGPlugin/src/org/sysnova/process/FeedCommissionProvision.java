/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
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
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.model.MBPartner;
import org.compiere.model.MProduct;
import org.sysnova.model.X_T_BP_Incentive;
import org.sysnova.model.X_T_FeedComProvision;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  Copy GL Batch Journal/Lines
 *
 *	@author Jorg Janke
 *	@version $Id: CopyFromJournal.java,v 1.2 2006/07/30 00:51:02 jjanke Exp $
 */
public class FeedCommissionProvision extends SvrProcess
{
	private int		p_T_SurveyTemplate_ID = 0;
	private int		p_C_Period_ID = 0;
	int Territory_ID = 0;
	int amt = 0;
	HashMap DeductionMap=new HashMap();
	BigDecimal Deductionamt = Env.ZERO;
	BigDecimal Incentiveamt = Env.ZERO;
	BigDecimal finalIncentive = Env.ZERO;
	
	String msg="";
	
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			
			else if (name.equals("C_Period_ID"))
				p_C_Period_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
	}	//	prepare

	/**
	 *  Perform process.
	 *  @return Message (clear text)
	 *  @throws Exception if not successful
	 */
	protected String doIt() throws Exception
	{	
		boolean isCommit=true;
		
		//=========Commission based on sales volume and sales growth
		ArrayList comList=getBP_AnnualCommission();
		if(comList != null && comList.size() > 0) {
			for(int i=0;i<comList.size();i++) {
				Vector cline=(Vector) comList.get(i);
				int bp_ID=(Integer)cline.get(0);
				BigDecimal salesVolume_comAmt=(BigDecimal)cline.get(1);
				BigDecimal yearlyGrowth_comAmt=(BigDecimal)cline.get(2);
				
				if(salesVolume_comAmt.compareTo(Env.ZERO) > 0) {
					isCommit=addCommission(bp_ID, "SalesVolume", "Adjustment", salesVolume_comAmt);
					if(!isCommit) {
						MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
						msg="@Error@ Could not save sales volume commission for BP :"+bp.getValue()+"-"+bp.getName();
					}
				}
				
				if(salesVolume_comAmt.compareTo(Env.ZERO) > 0) {
					isCommit=addCommission(bp_ID, "yearlyGrowth", "Adjustment", yearlyGrowth_comAmt);
					if(!isCommit) {
						MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
						msg="@Error@ Could not save yearly growth commission for BP :"+bp.getValue()+"-"+bp.getName();
					}
				}

			}
		}
		//====End 
		
		//=====Exclusive BP Commission
		ArrayList exclusive_comList=getExclusiveBP_AnnualCommission();
		if(exclusive_comList != null && exclusive_comList.size() > 0) {
			for(int i=0;i<exclusive_comList.size();i++) {
				Vector cline=(Vector) exclusive_comList.get(i);
				int bp_ID=(Integer)cline.get(0);
				BigDecimal exclusive_comAmt=(BigDecimal)cline.get(1);
				
				if(exclusive_comAmt.compareTo(Env.ZERO) > 0) {
					isCommit=addCommission(bp_ID, "ExclusiveBP", "Adjustment", exclusive_comAmt);
					if(!isCommit) {
						MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
						msg="@Error@ Could not save ExclusiveBP commission for BP :"+bp.getValue()+"-"+bp.getName();
					}
				}

			}
		}
		//====End
		
		//=====Cash BP Commission
		ArrayList cashBP_comList=getCashBP_AnnualCommission();
		if(cashBP_comList != null && cashBP_comList.size() > 0) {
			for(int i=0;i<cashBP_comList.size();i++) {
				Vector cline=(Vector) cashBP_comList.get(i);
				int bp_ID=(Integer)cline.get(0);
				BigDecimal cash_comAmt=(BigDecimal)cline.get(1);
				
				if(cash_comAmt.compareTo(Env.ZERO) > 0) {
					isCommit=addCommission(bp_ID, "CashBP", "Adjustment", cash_comAmt);
					if(!isCommit) {
						MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
						msg="@Error@ Could not save CashBP commission for BP :"+bp.getValue()+"-"+bp.getName();
					}
				}

			}
		}
		//====End
		
		
		//copyDetailsFrom ();
		
		if(msg.contains("@Error@")){
			//String msg1="@Error@";	
			addLog (msg);
			return "@Error@";
		}
		//
		return  "Incentive Calculated for the period; Kindly run the Report to get work sheet.." ;
	}	//	doIt
	
	private boolean addCommission(int bp_ID,String comType,String provType,BigDecimal comAmt) {
		boolean isCommit=true;
		
		X_T_FeedComProvision cm=new X_T_FeedComProvision(Env.getCtx(), 0, get_TrxName());
		
		cm.setC_BPartner_ID(bp_ID);
		cm.setcommisionType(comType);
		cm.setprovision_type(provType);
		cm.setCommissionAmt(comAmt);
		
		if(!cm.save()) {
			isCommit=false;
		}
		
		return isCommit;
	}
	
	private ArrayList getBP_AnnualCommission() {
		ArrayList comList = new ArrayList();
		
		String sql = "Select 	bpartner_id\n" + 
				" \n" + 
				"	,case 	when currentQty < 300 then (0.35* totalSales)/100 \n" + 
				"		when currentQty >= 300 and currentQty < 500 then (0.45* totalSales)/100 \n" + 
				"		when currentQty >= 500 and currentQty < 700 then (0.50* totalSales)/100  \n" + 
				"		when currentQty >= 700 and currentQty < 1000 then (0.60* totalSales)/100  \n" + 
				"		when currentQty >= 1000 and currentQty < 1500 then (0.65* totalSales)/100  \n" + 
				"		when currentQty >= 1500 then (0.70* totalSales)/100 end as com_salesVolume \n" + 
				" \n" + 
				"	,case 	when currentQty < 600 and (growth >=25 and growth < 50 )then (0.20 * totalSales)/100 \n" + 
				"		when currentQty < 600 and growth >=50 then (0.25 * totalSales)/100  \n" + 
				"		 \n" + 
				"		when currentQty >= 600 and currentQty < 1200 and (growth >=20 and growth < 30 )then (0.20 * totalSales)/100 \n" + 
				"		when currentQty >= 600 and currentQty < 1200 and growth >=30 then (0.25 * totalSales)/100 \n" + 
				"		 \n" + 
				"		when currentQty >= 1200 and currentQty < 1800 and (growth >=10 and growth < 20 )then (0.20 * totalSales)/100 \n" + 
				"		when currentQty >= 1200 and currentQty < 1800 and growth >=20 then (0.25 * totalSales)/100 \n" + 
				" \n" + 
				"		when currentQty >= 1800 then (0.20 * totalSales)/100 else 0 end as com_yearlyGrowth \n" + 
				" \n" + 
				"From \n" + 
				" \n" + 
				"( \n" + 
				" \n" + 
				"Select  bpartner_id,bp_id,bp,sum(hide) hide,sum(hideamt) hideamt,sum(oldQty)/1000 oldQty \n" + 
				"        ,sum(currentQty)/1000 currentQty,sum(linenetamt) linenetamt,sum(unhide) unhide,sum(gen) gen \n" + 
				" 		 ,sum(trade_disc) as trade_disc \n" + 
				"        ,sum(linenetamt)+sum(unhide)+sum(gen)-sum(hideamt)+ sum(trade_disc) as totalSales \n" + 
				"        ,case when (sum(oldQty)/1000) > 0 then (((sum(currentQty)/1000)-(sum(oldQty)/1000))/(sum(oldQty)/1000))*100 else 0 end as growth \n" + 
				"        ,EXTRACT(Year FROM date_trunc('year',(cast(now() as date)))::date)::Integer as curryear \n" + 
				"        ,EXTRACT(Year FROM date_trunc('year',(cast(date_trunc('year',(cast(now() as date))) as date)))- '1 year'::interval)::Integer as prevYear \n" + 
				"From \n" + 
				"( \n" + 
				" \n" + 
				"Select  bpartner_id,bp_id,bp,c_invoice_id,sum(hide) hide,sum(hide)*sum(currentQty) hideamt,sum(oldQty) oldQty \n" + 
				"        ,sum(currentQty) currentQty,sum(linenetamt) linenetamt,sum(unhide) unhide,sum(gen) gen \n" + 
				" ,sum(trade_disc) as trade_disc \n" + 
				"From \n" + 
				"( \n" + 
				"Select  c_invoice_id,bpartner_id,bp_id,bp,hide,sum(oldQty) as oldQty \n" + 
				"        ,sum(currentQty) currentQty,sum(linenetamt) linenetamt,sum(unhide) unhide,sum(gen) gen \n" + 
				"	,sum(trade_disc) as trade_disc \n" + 
				" \n" + 
				"From \n" + 
				"( \n" + 
				"select  i.c_invoice_id, \n" + 
				"	bp.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp \n" + 
				"        ,case when (dateinvoiced between (date_trunc('year',(cast(date_trunc('year',(cast(now() as date))) as date)- '1 year'::interval))::Timestamp) and (date_trunc('year',(cast(date_trunc('year',(cast(now() as date))) as date)))- '1 Day'::interval)) \n" + 
				"		and il.m_product_id >0 then qtyinvoiced else 0 end as oldQty \n" + 
				"        ,case when (dateinvoiced between date_trunc('year',(cast(now() as date))) and now() ) and il.m_product_id >0 then qtyinvoiced else 0 end as currentQty \n" + 
				"        ,case when (dateinvoiced between date_trunc('year',(cast(now() as date))) and now() ) and il.m_product_id >0 then linenetamt else 0 end as linenetamt \n" + 
				"        ,coalesce(case when (dateinvoiced between date_trunc('year',(cast(now() as date)))and now() ) and il.c_charge_id = 1000505 and linenetamt<>0 then linenetamt end,0) as unhide \n" + 
				"        ,coalesce(case when (dateinvoiced between date_trunc('year',(cast(now() as date)))and now() ) and il.c_charge_id = 1000504 then linenetamt end,0) as gen \n" + 
				"        ,case when (dateinvoiced between date_trunc('year',(cast(now() as date)))and now() ) and il.c_charge_id = 1000505 and linenetamt=0 then (Select  dis.flatdiscount_old from c_bp_flatdiscounts dis \n" + 
				"	  where   dis.c_bpartner_id = i.c_bpartner_id and dis.m_warehouse_id = o.m_warehouse_id and dis.isActive='Y' limit 1 \n" + 
				"	) else 0 end as hide \n" + 
				"	,coalesce(case when (dateinvoiced between date_trunc('year',(cast(now() as date))) and now() ) and il.c_charge_id = 1000066 then linenetamt end,0) as trade_disc \n" + 
				" \n" + 
				" \n" + 
				"from    c_invoice i \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id) \n" + 
				"        left join c_bpartner bp on(i.c_bpartner_id = bp.c_bpartner_id) \n" + 
				"        left join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id) \n" + 
				"        left join c_activity act on(act.c_activity_id = i.c_activity_id) \n" + 
				"        left join m_product prod on(il.m_product_id=prod.m_product_id) \n" + 
				"        left join ad_org org on(org.ad_org_id = i.ad_org_id) \n" + 
				"        left join c_order o on (o.c_order_id = i.c_order_id) \n" + 
				" \n" + 
				" \n" + 
				"where 	i.issotrx = 'Y' and i.docstatus in('CO','CL') \n" + 
				"	and i.C_Activity_ID in (1000004,1000010) \n" + 
				"        and (i.dateinvoiced  between  (date_trunc('year',(cast(now() as date)- '1 year'::interval))::Timestamp) and now()) \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text \n" + 
				" \n" + 
				"order by i.c_invoice_id \n" + 
				")a \n" + 
				" \n" + 
				"group by c_invoice_id,bpartner_id,bp_id,bp,hide \n" + 
				"order by bpartner_id \n" + 
				")b \n" + 
				"group by bpartner_id,bp_id,bp,c_invoice_id \n" + 
				"order by bpartner_id \n" + 
				")c \n" + 
				"group by bpartner_id,bp_id,bp \n" + 
				"order by bpartner_id \n" + 
				")main \n" + 
				"order by bp_id";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
 			///pstmt.setInt (1,p_C_Period_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				Vector line=new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				line.add(rs.getBigDecimal(3));

				comList.add(line);
			
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			try
			{
				if (pstmt != null) {
					pstmt.close ();
					pstmt = null;
				}
				if (rs != null) {
					rs.close ();
					rs = null;
				}
			}
			catch (Exception e)
			{
				pstmt = null;
				rs = null;
			} 
		} 
		
		return comList;
	}
	
	private ArrayList getExclusiveBP_AnnualCommission() {
		ArrayList comList = new ArrayList();
		
		String sql = "Select 	customer_id,sum(coalesce(currentQty,0)) currentQty,sum(coalesce(totalSales,0)) totalSales\n" + 
				"\n" + 
				"	,case 	when sum(coalesce(currentQty,0)) < 1200 then (0.35* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when sum(coalesce(currentQty,0)) >= 1200 and sum(coalesce(currentQty,0)) < 1800 then (0.40* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when sum(coalesce(currentQty,0)) >= 1800 then (0.45* sum(coalesce(totalSales,0)))/100 end as com_exclusive\n" + 
				"\n" + 
				"from\n" + 
				"\n" + 
				"(Select customer_id,startDate,(startdate+30) enddate,recordType\n" + 
				"from T_BPartner_termsLine \n" + 
				"where recordType='ET' and exclucivity='Y'\n" + 
				"order by customer_id\n" + 
				") excl\n" + 
				"left join\n" + 
				"(\n" + 
				"Select 	bpartner_id,dateinvoiced,currentQty,totalSales\n" + 
				" \n" + 
				"From \n" + 
				" \n" + 
				"( \n" + 
				" \n" + 
				"Select  bpartner_id,bp_id,dateinvoiced,bp,sum(hide) hide,sum(hideamt) hideamt\n" + 
				"        ,sum(currentQty)/1000 currentQty,sum(linenetamt) linenetamt,sum(unhide) unhide,sum(gen) gen \n" + 
				" 	,sum(trade_disc) as trade_disc \n" + 
				"        ,sum(linenetamt)+sum(unhide)+sum(gen)-sum(hideamt)+ sum(trade_disc) as totalSales \n" + 
				"\n" + 
				"From \n" + 
				"( \n" + 
				" \n" + 
				"Select  bpartner_id,bp_id,dateinvoiced,bp,c_invoice_id,sum(hide) hide,sum(hide)*sum(currentQty) hideamt\n" + 
				"        ,sum(currentQty) currentQty,sum(linenetamt) linenetamt,sum(unhide) unhide,sum(gen) gen \n" + 
				"	,sum(trade_disc) as trade_disc \n" + 
				"From \n" + 
				"( \n" + 
				"Select  c_invoice_id,dateinvoiced,bpartner_id,bp_id,bp,hide\n" + 
				"        ,sum(currentQty) currentQty,sum(linenetamt) linenetamt,sum(unhide) unhide,sum(gen) gen \n" + 
				"	,sum(trade_disc) as trade_disc \n" + 
				" \n" + 
				"From \n" + 
				"( \n" + 
				"select  i.c_invoice_id,dateinvoiced, \n" + 
				"	bp.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp \n" + 
				"        ,case when  il.m_product_id >0 then qtyinvoiced else 0 end as currentQty \n" + 
				"        ,case when il.m_product_id >0 then linenetamt else 0 end as linenetamt \n" + 
				"        ,coalesce(case when il.c_charge_id = 1000505 and linenetamt<>0 then linenetamt end,0) as unhide \n" + 
				"        ,coalesce(case when il.c_charge_id = 1000504 then linenetamt end,0) as gen \n" + 
				"        ,case when il.c_charge_id = 1000505 and linenetamt=0 then (Select  dis.flatdiscount_old from c_bp_flatdiscounts dis \n" + 
				"	  where   dis.c_bpartner_id = i.c_bpartner_id and dis.m_warehouse_id = o.m_warehouse_id and dis.isActive='Y' limit 1 \n" + 
				"	) else 0 end as hide \n" + 
				"	,coalesce(case when  il.c_charge_id = 1000066 then linenetamt end,0) as trade_disc \n" + 
				" \n" + 
				" \n" + 
				"from    c_invoice i \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id) \n" + 
				"        left join c_bpartner bp on(i.c_bpartner_id = bp.c_bpartner_id) \n" + 
				"        left join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id) \n" + 
				"        left join c_activity act on(act.c_activity_id = i.c_activity_id) \n" + 
				"        left join m_product prod on(il.m_product_id=prod.m_product_id) \n" + 
				"        left join ad_org org on(org.ad_org_id = i.ad_org_id) \n" + 
				"        left join c_order o on (o.c_order_id = i.c_order_id) \n" + 
				" \n" + 
				" \n" + 
				"where 	i.issotrx = 'Y' and i.docstatus in('CO','CL') \n" + 
				"	and i.C_Activity_ID in (1000004,1000010) \n" + 
				"        and (i.dateinvoiced  between  (date_trunc('year',(cast('2022-12-31' as date)))::Timestamp) and '2022-12-31') \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text \n" + 
				" \n" + 
				"order by i.c_invoice_id \n" + 
				")a \n" + 
				" \n" + 
				"group by c_invoice_id,bpartner_id,bp_id,bp,hide ,dateinvoiced\n" + 
				"order by bpartner_id \n" + 
				")b \n" + 
				"group by bpartner_id,bp_id,bp,c_invoice_id ,dateinvoiced\n" + 
				"order by bpartner_id \n" + 
				")c \n" + 
				"group by bpartner_id,bp_id,bp ,dateinvoiced\n" + 
				"order by bpartner_id \n" + 
				")main \n" + 
				"order by bp_id,dateinvoiced\n" + 
				"\n" + 
				")inv on (inv.bpartner_id = excl.customer_id and inv.dateinvoiced between excl.startdate and excl.enddate)\n" + 
				"\n" + 
				"group by customer_id ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
 			///pstmt.setInt (1,p_C_Period_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				Vector line=new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(4));
				//line.add(rs.getBigDecimal(3));

				comList.add(line);
			
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			try
			{
				if (pstmt != null) {
					pstmt.close ();
					pstmt = null;
				}
				if (rs != null) {
					rs.close ();
					rs = null;
				}
			}
			catch (Exception e)
			{
				pstmt = null;
				rs = null;
			} 
		} 
		
		return comList;
	}
	
	private ArrayList getCashBP_AnnualCommission() {
		ArrayList comList = new ArrayList();
		
		String sql = "Select 	customer_id,sum(coalesce(currentQty,0)) currentQty,sum(coalesce(totalSales,0)) totalSales\n" + 
				"\n" + 
				"	,case 	when sum(coalesce(currentQty,0)) < 300 then (0.80* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when sum(coalesce(currentQty,0)) >= 300 and sum(coalesce(currentQty,0)) < 600 then (1* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when sum(coalesce(currentQty,0)) >= 600 and sum(coalesce(currentQty,0)) < 1200 then (1.30* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when sum(coalesce(currentQty,0)) >= 1200 and sum(coalesce(currentQty,0)) < 1800 then (1.40* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when sum(coalesce(currentQty,0)) >= 1800 then (1.50* sum(coalesce(totalSales,0)))/100 end as com_cashBP\n" + 
				"\n" + 
				"from\n" + 
				"\n" + 
				"(Select customer_id,startDate,(startdate+30) enddate,recordType\n" + 
				"from T_BPartner_termsLine \n" + 
				"where recordType='TT' and treadterms='Cash'\n" + 
				"order by customer_id\n" + 
				") excl\n" + 
				"left join\n" + 
				"(\n" + 
				"Select 	bpartner_id,dateinvoiced,currentQty,totalSales\n" + 
				" \n" + 
				"From \n" + 
				" \n" + 
				"( \n" + 
				" \n" + 
				"Select  bpartner_id,bp_id,dateinvoiced,bp,sum(hide) hide,sum(hideamt) hideamt\n" + 
				"        ,sum(currentQty)/1000 currentQty,sum(linenetamt) linenetamt,sum(unhide) unhide,sum(gen) gen \n" + 
				" 	,sum(trade_disc) as trade_disc \n" + 
				"        ,sum(linenetamt)+sum(unhide)+sum(gen)-sum(hideamt)+ sum(trade_disc) as totalSales \n" + 
				"\n" + 
				"From \n" + 
				"( \n" + 
				" \n" + 
				"Select  bpartner_id,bp_id,dateinvoiced,bp,c_invoice_id,sum(hide) hide,sum(hide)*sum(currentQty) hideamt\n" + 
				"        ,sum(currentQty) currentQty,sum(linenetamt) linenetamt,sum(unhide) unhide,sum(gen) gen \n" + 
				"	,sum(trade_disc) as trade_disc \n" + 
				"From \n" + 
				"( \n" + 
				"Select  c_invoice_id,dateinvoiced,bpartner_id,bp_id,bp,hide\n" + 
				"        ,sum(currentQty) currentQty,sum(linenetamt) linenetamt,sum(unhide) unhide,sum(gen) gen \n" + 
				"	,sum(trade_disc) as trade_disc \n" + 
				" \n" + 
				"From \n" + 
				"( \n" + 
				"select  i.c_invoice_id,dateinvoiced, \n" + 
				"	bp.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp \n" + 
				"        ,case when  il.m_product_id >0 then qtyinvoiced else 0 end as currentQty \n" + 
				"        ,case when il.m_product_id >0 then linenetamt else 0 end as linenetamt \n" + 
				"        ,coalesce(case when il.c_charge_id = 1000505 and linenetamt<>0 then linenetamt end,0) as unhide \n" + 
				"        ,coalesce(case when il.c_charge_id = 1000504 then linenetamt end,0) as gen \n" + 
				"        ,case when il.c_charge_id = 1000505 and linenetamt=0 then (Select  dis.flatdiscount_old from c_bp_flatdiscounts dis \n" + 
				"	  where   dis.c_bpartner_id = i.c_bpartner_id and dis.m_warehouse_id = o.m_warehouse_id and dis.isActive='Y' limit 1 \n" + 
				"	) else 0 end as hide \n" + 
				"	,coalesce(case when  il.c_charge_id = 1000066 then linenetamt end,0) as trade_disc \n" + 
				" \n" + 
				" \n" + 
				"from    c_invoice i \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id) \n" + 
				"        left join c_bpartner bp on(i.c_bpartner_id = bp.c_bpartner_id) \n" + 
				"        left join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id) \n" + 
				"        left join c_activity act on(act.c_activity_id = i.c_activity_id) \n" + 
				"        left join m_product prod on(il.m_product_id=prod.m_product_id) \n" + 
				"        left join ad_org org on(org.ad_org_id = i.ad_org_id) \n" + 
				"        left join c_order o on (o.c_order_id = i.c_order_id) \n" + 
				" \n" + 
				" \n" + 
				"where 	i.issotrx = 'Y' and i.docstatus in('CO','CL') \n" + 
				"	and i.C_Activity_ID in (1000004,1000010) \n" + 
				"        and (i.dateinvoiced  between  (date_trunc('year',(cast('2022-12-31' as date)))::Timestamp) and '2022-12-31') \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text \n" + 
				" \n" + 
				"order by i.c_invoice_id \n" + 
				")a \n" + 
				" \n" + 
				"group by c_invoice_id,bpartner_id,bp_id,bp,hide ,dateinvoiced\n" + 
				"order by bpartner_id \n" + 
				")b \n" + 
				"group by bpartner_id,bp_id,bp,c_invoice_id ,dateinvoiced\n" + 
				"order by bpartner_id \n" + 
				")c \n" + 
				"group by bpartner_id,bp_id,bp ,dateinvoiced\n" + 
				"order by bpartner_id \n" + 
				")main \n" + 
				"order by bp_id,dateinvoiced\n" + 
				"\n" + 
				")inv on (inv.bpartner_id = excl.customer_id and inv.dateinvoiced between excl.startdate and excl.enddate)\n" + 
				"\n" + 
				"group by customer_id ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
 			///pstmt.setInt (1,p_C_Period_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				Vector line=new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(4));
				//line.add(rs.getBigDecimal(3));

				comList.add(line);
			
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			try
			{
				if (pstmt != null) {
					pstmt.close ();
					pstmt = null;
				}
				if (rs != null) {
					rs.close ();
					rs = null;
				}
			}
			catch (Exception e)
			{
				pstmt = null;
				rs = null;
			} 
		} 
		
		return comList;
	}
	
	/**
	 * 	Copy Journal/Lines from other Journal Batch
	 *	@param jb Journal Batch
	 *	@return number of journals + lines copied
	 */
	protected void copyDetailsFrom ()
	{
		msg="";
				
		ArrayList addlist=getsupervisorhierarchy();
		HashMap aginglist = getterritoryaginglist();

		HashMap TerrfinalMap=new HashMap();
		HashMap RSMfinalMap=new HashMap();
		HashMap SMfinalMap=new HashMap();
		HashMap LayerCSOfinalMap=new HashMap();
		HashMap FishCSOfinalMap=new HashMap();
		HashMap SMLayerCSOfinalMap=new HashMap();
		HashMap SMFishCSOfinalMap=new HashMap();
		HashMap GMfinalMap=new HashMap();
		HashMap GMLayerCSOfinalMap=new HashMap();
		HashMap GMFisCSOfinalMap=new HashMap();
		
		for (int i = 0; i < addlist.size(); i++)
		{	
			
			Vector line2 = (Vector)addlist.get(i);
			int terr_id=(Integer)line2.get(1);
			int terroff_id=(Integer)line2.get(2);

			int RSM_id=(Integer)line2.get(3);
			int layercso_id=(Integer)line2.get(4);
			int fishcso_id=(Integer)line2.get(5);
			int sm_id=(Integer)line2.get(6);
			int smlayercso_id=(Integer)line2.get(7);
			int smfishcso_id=(Integer)line2.get(8);
			int gm_id=(Integer)line2.get(9);
			int gmlayercso_id=(Integer)line2.get(10);
			int gmfishcso_id=(Integer)line2.get(11);
			BigDecimal Layertarget=(BigDecimal)line2.get(12);
 			BigDecimal broilertarget=(BigDecimal)line2.get(13);
			BigDecimal fishtarget=(BigDecimal)line2.get(14);
			BigDecimal cattletarget=(BigDecimal)line2.get(27);  //cattle target
			BigDecimal totaltarget=(BigDecimal)line2.get(15);
			BigDecimal Layerlift=(BigDecimal)line2.get(16);
			BigDecimal broilerlift=(BigDecimal)line2.get(17);
			BigDecimal fishlift=(BigDecimal)line2.get(18);
			BigDecimal cattlelift=(BigDecimal)line2.get(28);  //cattle lift
			BigDecimal totallift=(BigDecimal)line2.get(19);
			BigDecimal terrOff_gross=(BigDecimal)line2.get(20); 
			BigDecimal rsm_gross=(BigDecimal)line2.get(21);
			BigDecimal fishCSO_gross=(BigDecimal)line2.get(22);
			BigDecimal layerCSO_gross=(BigDecimal)line2.get(23);
			BigDecimal sm_gross=(BigDecimal)line2.get(24);
			BigDecimal smfishCSO_gross=(BigDecimal)line2.get(25);
			BigDecimal smlayerCSO_gross=(BigDecimal)line2.get(26);
			
			Vector line1 = new Vector();
			line1.add(Layertarget);
			line1.add(broilertarget);
			line1.add(fishtarget);
			
			line1.add(totaltarget);
			line1.add(Layerlift);
			line1.add(broilerlift);
			line1.add(fishlift);
			
			line1.add(totallift);
			line1.add(terrOff_gross);
						
			int agingamt1 = 0;
			int agingamt2 = 0;
			int agingamt3 = 0;
			BigDecimal totalagingamt1 = Env.ZERO;
			BigDecimal totalagingamt2 = Env.ZERO;
			BigDecimal totalagingamt3 = Env.ZERO;
			BigDecimal totalagingamt4 = Env.ZERO;
			BigDecimal pagingamt1 = Env.ZERO;
			BigDecimal pagingamt2 = Env.ZERO;
			BigDecimal pagingamt3 = Env.ZERO;
			BigDecimal pagingamt4 = Env.ZERO;
			BigDecimal fagingamt1 = Env.ZERO;
			BigDecimal fagingamt2 = Env.ZERO;
			BigDecimal fagingamt3 = Env.ZERO;
			BigDecimal fagingamt4 = Env.ZERO;
			BigDecimal cagingamt1 = Env.ZERO;
			BigDecimal cagingamt2 = Env.ZERO;
			BigDecimal cagingamt3 = Env.ZERO;
			BigDecimal cagingamt4 = Env.ZERO;
			
			if (aginglist.containsKey(terr_id)){
				Vector agline = (Vector)aginglist.get(terr_id);
					 agingamt1=(Integer)agline.get(0);
					 agingamt2=(Integer)agline.get(1);
					 agingamt3=(Integer)agline.get(2);
					 totalagingamt1=(BigDecimal)agline.get(3);
					 totalagingamt2=(BigDecimal)agline.get(4);
					 totalagingamt3=(BigDecimal)agline.get(5);
					 totalagingamt4=(BigDecimal)agline.get(6);
					 
					 pagingamt1=(BigDecimal)agline.get(7);
					 pagingamt2=(BigDecimal)agline.get(8);
					 pagingamt3=(BigDecimal)agline.get(9);
					 pagingamt4=(BigDecimal)agline.get(10);
					 
					 fagingamt1=(BigDecimal)agline.get(11);
					 fagingamt2=(BigDecimal)agline.get(12);
					 fagingamt3=(BigDecimal)agline.get(13);
					 fagingamt4=(BigDecimal)agline.get(14);
					 
//					 cagingamt1=(BigDecimal)agline.get(15);
//					 cagingamt2=(BigDecimal)agline.get(16);
//					 cagingamt3=(BigDecimal)agline.get(17);
//					 cagingamt4=(BigDecimal)agline.get(18);
					 
			}
			line1.add(agingamt1);
			line1.add(agingamt2);
			line1.add(agingamt3);
			line1.add(cattletarget);
			line1.add(cattlelift);
			line1.add(totalagingamt1);
			line1.add(totalagingamt2);
			line1.add(totalagingamt3);
			line1.add(totalagingamt4);
			line1.add(pagingamt1);
			line1.add(pagingamt2);
			line1.add(pagingamt3);
			line1.add(pagingamt4);
			line1.add(fagingamt1);
			line1.add(fagingamt2);
			line1.add(fagingamt3);
			line1.add(fagingamt4);
			
			if(terroff_id>0) {
			TerrfinalMap.put(terroff_id, line1);  
			System.out.print(terroff_id);
			}
			
			//RSM HashMap
			if (RSM_id>0) {
			if (!RSMfinalMap.containsKey(RSM_id)){

				Vector line22 = new Vector();
				line22.add(Layertarget);
				line22.add(broilertarget);
				line22.add(fishtarget);
				line22.add(totaltarget);
				line22.add(Layerlift);
				line22.add(broilerlift);
				line22.add(fishlift);
				line22.add(totallift);
				line22.add(rsm_gross);
										
				line22.add(agingamt1);
				line22.add(agingamt2);
				line22.add(agingamt3);
				line22.add(cattletarget);
				line22.add(cattlelift);
				line22.add(totalagingamt1);
				line22.add(totalagingamt2);
				line22.add(totalagingamt3);
				line22.add(totalagingamt4);
				
                RSMfinalMap.put(RSM_id, line22);
            }
            else {
                Vector rline = (Vector)RSMfinalMap.get(RSM_id);

                BigDecimal rsmLayertarget = Layertarget.add((BigDecimal)rline.get(0));
                rline.set(0, rsmLayertarget);
                BigDecimal rsmBroilertarget = broilertarget.add((BigDecimal)rline.get(1));
                rline.set(1, rsmBroilertarget);
                BigDecimal rsmfishtarget = fishtarget.add((BigDecimal)rline.get(2));
                rline.set(2, rsmfishtarget);
                BigDecimal rsmtotalLayertarget = totaltarget.add((BigDecimal)rline.get(3));
                rline.set(3, rsmtotalLayertarget);
                BigDecimal rsmLayerlift = Layerlift.add((BigDecimal)rline.get(4));
                rline.set(4, rsmLayerlift);
                BigDecimal rsmBroilerlift = broilerlift.add((BigDecimal)rline.get(5));
                rline.set(5, rsmBroilerlift);
                BigDecimal rsmFishlift = fishlift.add((BigDecimal)rline.get(6));
                rline.set(6, rsmFishlift);
                BigDecimal rsmtotallift = totallift.add((BigDecimal)rline.get(7));
                rline.set(7, rsmtotallift);
                BigDecimal rsmgross = (BigDecimal)rline.get(8);
                rline.set(8, rsmgross);
                int rsmagingamt1 = (Integer)rline.get(9);
                if (rsmagingamt1>agingamt1) {
                	rline.set(9, rsmagingamt1);
                } else {
                	rline.set(9, agingamt1);
                }
                int rsmagingamt2 = (Integer)rline.get(10);
                if (rsmagingamt2>agingamt2) {
                	rline.set(10, rsmagingamt2);
                    } else {
                    rline.set(10, agingamt2);
                    }
                int rsmagingamt3 = (Integer)rline.get(11);
                if (rsmagingamt3>agingamt3) {
                	rline.set(11, rsmagingamt3);
                    } else {
                    rline.set(11, agingamt3);
                    }
                BigDecimal rsmtotalcatletarget = cattletarget.add((BigDecimal)rline.get(12));
                rline.set(12, rsmtotalcatletarget);
                BigDecimal rsmCattlelift = cattlelift.add((BigDecimal)rline.get(13));
                rline.set(13, rsmCattlelift);
                BigDecimal totagingamt1 = totalagingamt1.add((BigDecimal)rline.get(14));
                rline.set(14, totagingamt1);
                BigDecimal totagingamt2 = totalagingamt2.add((BigDecimal)rline.get(15));
                rline.set(15, totagingamt2);
                BigDecimal totagingamt3 = totalagingamt3.add((BigDecimal)rline.get(16));
                rline.set(16, totagingamt3);
                BigDecimal totagingamt4 = totalagingamt4.add((BigDecimal)rline.get(17));
                rline.set(17, totagingamt4);
              //  String type = (String)rline.set(14, rline.get(14));
                
                RSMfinalMap.put(RSM_id,rline);
            } 
			}
			
			//LayerCso HashMap
			if (layercso_id>0) {
			if (!LayerCSOfinalMap.containsKey(layercso_id)){
				Vector line22 = new Vector();
				line22.add(Layertarget);
				line22.add(broilertarget);
				line22.add(fishtarget);
				line22.add(totaltarget);
				line22.add(Layerlift);
				line22.add(broilerlift);
				line22.add(fishlift);
				line22.add(totallift);
				line22.add(layerCSO_gross);
										
				line22.add(agingamt1);
				line22.add(agingamt2);
				line22.add(agingamt3);
				line22.add(cattletarget);
				line22.add(cattlelift);
				line22.add(pagingamt1);
				line22.add(pagingamt2);
				line22.add(pagingamt3);
				line22.add(pagingamt4);
				
			
				LayerCSOfinalMap.put(layercso_id, line22);
            }
            else {
                Vector lcsoline = (Vector)LayerCSOfinalMap.get(layercso_id);

                BigDecimal lcsoLayertarget = Layertarget.add((BigDecimal)lcsoline.get(0));
                lcsoline.set(0, lcsoLayertarget);
                BigDecimal lcsoBroilertarget = broilertarget.add((BigDecimal)lcsoline.get(1));
                lcsoline.set(1, lcsoBroilertarget);
                BigDecimal lcsofishtarget = fishtarget.add((BigDecimal)lcsoline.get(2));
                lcsoline.set(2, lcsofishtarget);
                BigDecimal lcsototalLayertarget = totaltarget.add((BigDecimal)lcsoline.get(3));
                lcsoline.set(3, lcsototalLayertarget);
                BigDecimal lcsoLayerlift = Layerlift.add((BigDecimal)lcsoline.get(4));
                lcsoline.set(4, lcsoLayerlift);
                BigDecimal lcsoBroilerlift = broilerlift.add((BigDecimal)lcsoline.get(5));
                lcsoline.set(5, lcsoBroilerlift);
                BigDecimal lcsoFishlift = fishlift.add((BigDecimal)lcsoline.get(6));
                lcsoline.set(6, lcsoFishlift);
                BigDecimal lcsototallift = totallift.add((BigDecimal)lcsoline.get(7));
                lcsoline.set(7, lcsototallift);
                BigDecimal lcsogross = (BigDecimal)lcsoline.get(8);
                lcsoline.set(8, lcsogross);
                int lcsoagingamt1 = (Integer)lcsoline.get(9);
                if (lcsoagingamt1>agingamt1) {
                	lcsoline.set(9, lcsoagingamt1);
                } else {
                	lcsoline.set(9, agingamt1);
                }
                int lcsoagingamt2 = (Integer)lcsoline.get(10);
                if (lcsoagingamt2>agingamt2) {
                	lcsoline.set(10, lcsoagingamt2);
                } else {
                    lcsoline.set(10, agingamt2);	
                    }
                int lcsoagingamt3 = (Integer)lcsoline.get(11);
                if (lcsoagingamt3>agingamt3) {
                	lcsoline.set(11, lcsoagingamt3);
                    } else {
                    	lcsoline.set(11, agingamt3);
                    }
                BigDecimal lcsototalcatletarget = cattletarget.add((BigDecimal)lcsoline.get(12));
                lcsoline.set(12, lcsototalcatletarget);
                BigDecimal lcsoCattlelift = cattlelift.add((BigDecimal)lcsoline.get(13));
                lcsoline.set(13, lcsoCattlelift);
                BigDecimal totagingamt1 = pagingamt1.add((BigDecimal)lcsoline.get(14));
                lcsoline.set(14, totagingamt1);
                BigDecimal totagingamt2 = pagingamt2.add((BigDecimal)lcsoline.get(15));
                lcsoline.set(15, totagingamt2);
                BigDecimal totagingamt3 = pagingamt3.add((BigDecimal)lcsoline.get(16));
                lcsoline.set(16, totagingamt3);
                BigDecimal totagingamt4 = pagingamt4.add((BigDecimal)lcsoline.get(17));
                lcsoline.set(17, totagingamt4);
              //  String type = (String)lcsoline.set(14, lcsoline.get(14));
                LayerCSOfinalMap.put(layercso_id,lcsoline);
            } 
			}
			//FishCSO HashMap
			if (fishcso_id>0) {
			if (!FishCSOfinalMap.containsKey(fishcso_id)){
				Vector line22 = new Vector();
				line22.add(Layertarget);
				line22.add(broilertarget);
				line22.add(fishtarget);
				line22.add(totaltarget);
				line22.add(Layerlift);
				line22.add(broilerlift);
				line22.add(fishlift);
				line22.add(totallift);
				line22.add(fishCSO_gross);
										
				line22.add(agingamt1);
				line22.add(agingamt2);
				line22.add(agingamt3);
				line22.add(cattletarget);
				line22.add(cattlelift);
				line22.add(fagingamt1);
				line22.add(fagingamt2);
				line22.add(fagingamt3);
				line22.add(fagingamt4);
				
				FishCSOfinalMap.put(fishcso_id, line22);
            }
            else {
                Vector fishcsoline = (Vector)FishCSOfinalMap.get(fishcso_id);

                BigDecimal fcsoLayertarget = Layertarget.add((BigDecimal)fishcsoline.get(0));
                fishcsoline.set(0, fcsoLayertarget);
                BigDecimal fcsoBroilertarget = broilertarget.add((BigDecimal)fishcsoline.get(1));
                fishcsoline.set(1, fcsoBroilertarget);
                BigDecimal fcsofishtarget = fishtarget.add((BigDecimal)fishcsoline.get(2));
                fishcsoline.set(2, fcsofishtarget);
                BigDecimal fcsototalLayertarget = totaltarget.add((BigDecimal)fishcsoline.get(3));
                fishcsoline.set(3, fcsototalLayertarget);
                BigDecimal fcsoLayerlift = Layerlift.add((BigDecimal)fishcsoline.get(4));
                fishcsoline.set(4, fcsoLayerlift);
                BigDecimal fcsoBroilerlift = broilerlift.add((BigDecimal)fishcsoline.get(5));
                fishcsoline.set(5, fcsoBroilerlift);
                BigDecimal fcsoFishlift = fishlift.add((BigDecimal)fishcsoline.get(6));
                fishcsoline.set(6, fcsoFishlift);
                BigDecimal fcsototallift = totallift.add((BigDecimal)fishcsoline.get(7));
                fishcsoline.set(7, fcsototallift);
                BigDecimal fcsogross = (BigDecimal)fishcsoline.get(8);
                fishcsoline.set(8, fcsogross);
                int fcsoagingamt1 = (Integer)fishcsoline.get(9);
                if (fcsoagingamt1>agingamt1) {
                	fishcsoline.set(9, fcsoagingamt1);
                } else {
                	fishcsoline.set(9, agingamt1);
                }
                int fcsoagingamt2 = (Integer)fishcsoline.get(10);
                if (fcsoagingamt2>agingamt2) {
                	fishcsoline.set(10, fcsoagingamt2);
                    } else {
                    fishcsoline.set(10, agingamt2);	
                    }
                int fcsoagingamt3 = (Integer)fishcsoline.get(11);
                if (fcsoagingamt3>agingamt3) {
                	fishcsoline.set(11, fcsoagingamt3);
                    } else {
                    	fishcsoline.set(11, agingamt3);
                    }
                BigDecimal fcsototalcatletarget = cattletarget.add((BigDecimal)fishcsoline.get(12));
                fishcsoline.set(12, fcsototalcatletarget);
                BigDecimal fcsoCattlelift = cattlelift.add((BigDecimal)fishcsoline.get(13));
                fishcsoline.set(13, fcsoCattlelift);
                BigDecimal totagingamt1 = fagingamt1.add((BigDecimal)fishcsoline.get(14));
                fishcsoline.set(14, totagingamt1);
                BigDecimal totagingamt2 = fagingamt2.add((BigDecimal)fishcsoline.get(15));
                fishcsoline.set(15, totagingamt2);
                BigDecimal totagingamt3 = fagingamt3.add((BigDecimal)fishcsoline.get(16));
                fishcsoline.set(16, totagingamt3);
                BigDecimal totagingamt4 = fagingamt4.add((BigDecimal)fishcsoline.get(17));
                fishcsoline.set(17, totagingamt4);
               // String type = (String)fishcsoline.set(14, fishcsoline.get(14));
                FishCSOfinalMap.put(fishcso_id,fishcsoline);
            } 
			}
			
			//SM HashMap
			if(sm_id>0) {
			if (!SMfinalMap.containsKey(sm_id)){
				Vector line22 = new Vector();
				line22.add(Layertarget);
				line22.add(broilertarget);
				line22.add(fishtarget);
				line22.add(totaltarget);
				line22.add(Layerlift);
				line22.add(broilerlift);
				line22.add(fishlift);
				line22.add(totallift);
				line22.add(sm_gross);
										
				line22.add(agingamt1);
				line22.add(agingamt2);
				line22.add(agingamt3);
				line22.add(cattletarget);
				line22.add(cattlelift);
				line22.add(totalagingamt1);
				line22.add(totalagingamt2);
				line22.add(totalagingamt3);
				line22.add(totalagingamt4);
				
				SMfinalMap.put(sm_id, line22);
            }
            else {
                Vector smline = (Vector)SMfinalMap.get(sm_id);

                BigDecimal smLayertarget = Layertarget.add((BigDecimal)smline.get(0));
                smline.set(0, smLayertarget);
                BigDecimal smBroilertarget = broilertarget.add((BigDecimal)smline.get(1));
                smline.set(1, smBroilertarget);
                BigDecimal smfishtarget = fishtarget.add((BigDecimal)smline.get(2));
                smline.set(2, smfishtarget);
                BigDecimal smtotalLayertarget = totaltarget.add((BigDecimal)smline.get(3));
                smline.set(3, smtotalLayertarget);
                BigDecimal smLayerlift = Layerlift.add((BigDecimal)smline.get(4));
                smline.set(4, smLayerlift);
                BigDecimal smBroilerlift = broilerlift.add((BigDecimal)smline.get(5));
                smline.set(5, smBroilerlift);
                BigDecimal smFishlift = fishlift.add((BigDecimal)smline.get(6));
                smline.set(6, smFishlift);
                BigDecimal smtotallift = totallift.add((BigDecimal)smline.get(7));
                smline.set(7, smtotallift);
                BigDecimal smgross = (BigDecimal)smline.get(8);
                smline.set(8, smgross);
                int smagingamt1 = (Integer)smline.get(9);
                if (smagingamt1>agingamt1) {
                	smline.set(9, smagingamt1);
                } else {
                	smline.set(9, agingamt1);
                }
                int smagingamt2 = (Integer)smline.get(10);
                if (smagingamt2>agingamt2) {
                	smline.set(10, smagingamt2);
                    } else {
                    	smline.set(10, agingamt2);	
                    }
                int smagingamt3 = (Integer)smline.get(11);
                if (smagingamt3>agingamt3) {
                	smline.set(11, smagingamt3);
                    } else {
                    	smline.set(11, agingamt3);
                    }
                BigDecimal smtotalcatletarget = cattletarget.add((BigDecimal)smline.get(12));
                smline.set(12, smtotalcatletarget);
                BigDecimal smCattlelift = cattlelift.add((BigDecimal)smline.get(13));
                smline.set(13, smCattlelift);
                BigDecimal totagingamt1 = totalagingamt1.add((BigDecimal)smline.get(14));
                smline.set(14, totagingamt1);
                BigDecimal totagingamt2 = totalagingamt2.add((BigDecimal)smline.get(15));
                smline.set(15, totagingamt2);
                BigDecimal totagingamt3 = totalagingamt3.add((BigDecimal)smline.get(16));
                smline.set(16, totagingamt3);
                BigDecimal totagingamt4 = totalagingamt4.add((BigDecimal)smline.get(17));
                smline.set(17, totagingamt4);
               // String type = (String)smline.set(14,smline.get(14));
                SMfinalMap.put(sm_id,smline);
            } 
			}
			//SMLayerCSO HashMap
			if(smlayercso_id>0) {
			if (!SMLayerCSOfinalMap.containsKey(smlayercso_id)){
				Vector line22 = new Vector();
				line22.add(Layertarget);
				line22.add(broilertarget);
				line22.add(fishtarget);
				line22.add(totaltarget);
				line22.add(Layerlift);
				line22.add(broilerlift);
				line22.add(fishlift);
				line22.add(totallift);
				line22.add(smlayerCSO_gross);
										
				line22.add(agingamt1);
				line22.add(agingamt2);
				line22.add(agingamt3);
				line22.add(cattletarget);
				line22.add(cattlelift);
				line22.add(pagingamt1);
				line22.add(pagingamt2);
				line22.add(pagingamt3);
				line22.add(pagingamt4);
				
				SMLayerCSOfinalMap.put(smlayercso_id, line22);
            }
            else {
                Vector smlcsoline = (Vector)SMLayerCSOfinalMap.get(smlayercso_id);

                BigDecimal smlsoLayertarget = Layertarget.add((BigDecimal)smlcsoline.get(0));
                smlcsoline.set(0, smlsoLayertarget);
                BigDecimal smlcsoBroilertarget = broilertarget.add((BigDecimal)smlcsoline.get(1));
                smlcsoline.set(1, smlcsoBroilertarget);
                BigDecimal smlcsofishtarget = fishtarget.add((BigDecimal)smlcsoline.get(2));
                smlcsoline.set(2, smlcsofishtarget);
                BigDecimal smlcsototalLayertarget = totaltarget.add((BigDecimal)smlcsoline.get(3));
                smlcsoline.set(3, smlcsototalLayertarget);
                BigDecimal smlcsoLayerlift = Layerlift.add((BigDecimal)smlcsoline.get(4));
                smlcsoline.set(4, smlcsoLayerlift);
                BigDecimal smlcsoBroilerlift = broilerlift.add((BigDecimal)smlcsoline.get(5));
                smlcsoline.set(5, smlcsoBroilerlift);
                BigDecimal smlcsoFishlift = fishlift.add((BigDecimal)smlcsoline.get(6));
                smlcsoline.set(6, smlcsoFishlift);
                BigDecimal smlcsototallift = totallift.add((BigDecimal)smlcsoline.get(7));
                smlcsoline.set(7, smlcsototallift);
                BigDecimal smlcso = (BigDecimal)smlcsoline.get(8);
                smlcsoline.set(8, smlcso);
                int smlcsoagingamt1 = (Integer)smlcsoline.get(9);
                if (smlcsoagingamt1>agingamt1) {
                	smlcsoline.set(9, smlcsoagingamt1);
                } else {
                	smlcsoline.set(9, agingamt1);
                }
                int smlcsoagingamt2 = (Integer)smlcsoline.get(10);
                if (smlcsoagingamt2>agingamt2) {
                	smlcsoline.set(10, smlcsoagingamt2);
                    } else {
                    	smlcsoline.set(10, agingamt2);	
                    }
                int smlcsoagingamt3 = (Integer)smlcsoline.get(11);
                if (smlcsoagingamt3>agingamt3) {
                	smlcsoline.set(11, smlcsoagingamt3);
                    } else {
                    	smlcsoline.set(11, agingamt3);
                    }
                BigDecimal smlcsototalcatletarget = cattletarget.add((BigDecimal)smlcsoline.get(12));
                smlcsoline.set(12, smlcsototalcatletarget);
                BigDecimal smlcsoCattlelift = cattlelift.add((BigDecimal)smlcsoline.get(13));
                smlcsoline.set(13, smlcsoCattlelift);
                BigDecimal totagingamt1 = pagingamt1.add((BigDecimal)smlcsoline.get(14));
                smlcsoline.set(14, totagingamt1);
                BigDecimal totagingamt2 = pagingamt2.add((BigDecimal)smlcsoline.get(15));
                smlcsoline.set(15, totagingamt2);
                BigDecimal totagingamt3 = pagingamt3.add((BigDecimal)smlcsoline.get(16));
                smlcsoline.set(16, totagingamt3);
                BigDecimal totagingamt4 = pagingamt4.add((BigDecimal)smlcsoline.get(17));
                smlcsoline.set(17, totagingamt4);
               // String type = (String)smlcsoline.set(14,smlcsoline.get(14));
                SMLayerCSOfinalMap.put(smlayercso_id,smlcsoline);
            }
			}
			//SMFishCSO HashMap
			if(smfishcso_id>0) {
			if (!SMFishCSOfinalMap.containsKey(smfishcso_id)){
				Vector line22 = new Vector();
				line22.add(Layertarget);
				line22.add(broilertarget);
				line22.add(fishtarget);
				line22.add(totaltarget);
				line22.add(Layerlift);
				line22.add(broilerlift);
				line22.add(fishlift);
				line22.add(totallift);
				line22.add(smfishCSO_gross);
										
				line22.add(agingamt1);
				line22.add(agingamt2);
				line22.add(agingamt3);
				line22.add(cattletarget);
				line22.add(cattlelift);
				line22.add(fagingamt1);
				line22.add(fagingamt2);
				line22.add(fagingamt3);
				line22.add(fagingamt4);
				
				SMFishCSOfinalMap.put(smfishcso_id, line22);
            }
            else {
                Vector smfcsoline = (Vector)SMFishCSOfinalMap.get(smfishcso_id);

                BigDecimal smfsoLayertarget = Layertarget.add((BigDecimal)smfcsoline.get(0));
                smfcsoline.set(0, smfsoLayertarget);
                BigDecimal smfcsoBroilertarget = broilertarget.add((BigDecimal)smfcsoline.get(1));
                smfcsoline.set(1, smfcsoBroilertarget);
                BigDecimal smfcsofishtarget = fishtarget.add((BigDecimal)smfcsoline.get(2));
                smfcsoline.set(2, smfcsofishtarget);
                BigDecimal smfcsototalLayertarget = totaltarget.add((BigDecimal)smfcsoline.get(3));
                smfcsoline.set(3, smfcsototalLayertarget);
                BigDecimal smfcsoLayerlift = Layerlift.add((BigDecimal)smfcsoline.get(4));
                smfcsoline.set(4, smfcsoLayerlift);
                BigDecimal smfcsoBroilerlift = broilerlift.add((BigDecimal)smfcsoline.get(5));
                smfcsoline.set(5, smfcsoBroilerlift);
                BigDecimal smfcsoFishlift = fishlift.add((BigDecimal)smfcsoline.get(6));
                smfcsoline.set(6, smfcsoFishlift);
                BigDecimal smfcsototallift = totallift.add((BigDecimal)smfcsoline.get(7));
                smfcsoline.set(7, smfcsototallift);
                BigDecimal smfcso = (BigDecimal)smfcsoline.get(8);
                smfcsoline.set(8, smfcso);
                int smfcsoagingamt1 = (Integer)smfcsoline.get(9);
                if (smfcsoagingamt1>agingamt1) {
                	smfcsoline.set(9, smfcsoagingamt1);
                } else {
                	smfcsoline.set(9, agingamt1);
                }
                int smfcsoagingamt2 = (Integer)smfcsoline.get(10);
                if (smfcsoagingamt2>agingamt2) {
                	smfcsoline.set(10, smfcsoagingamt2);
                    } else {
                    	smfcsoline.set(10, agingamt2);	
                    }
                int smfcsoagingamt3 = (Integer)smfcsoline.get(11);
                if (smfcsoagingamt3>agingamt3) {
                	smfcsoline.set(11, smfcsoagingamt3);
                    } else {
                    	smfcsoline.set(11, agingamt3);
                    }
                BigDecimal smfcsototalcatletarget = cattletarget.add((BigDecimal)smfcsoline.get(12));
                smfcsoline.set(12, smfcsototalcatletarget);
                BigDecimal smfcsoCattlelift = cattlelift.add((BigDecimal)smfcsoline.get(13));
                smfcsoline.set(13, smfcsoCattlelift);
                BigDecimal totagingamt1 = fagingamt1.add((BigDecimal)smfcsoline.get(14));
                smfcsoline.set(14, totagingamt1);
                BigDecimal totagingamt2 = fagingamt2.add((BigDecimal)smfcsoline.get(15));
                smfcsoline.set(15, totagingamt2);
                BigDecimal totagingamt3 = fagingamt3.add((BigDecimal)smfcsoline.get(16));
                smfcsoline.set(16, totagingamt3);
                BigDecimal totagingamt4 = fagingamt4.add((BigDecimal)smfcsoline.get(17));
                smfcsoline.set(17, totagingamt4);
             //   String type = (String)smfcsoline.set(14,smfcsoline.get(14));
                SMFishCSOfinalMap.put(smfishcso_id,smfcsoline);
            } 
			}
			//GM HashMap
			if(gm_id>0) {
			if (!GMfinalMap.containsKey(gm_id)){
				Vector line22 = new Vector();
				line22.add(Layertarget);
				line22.add(broilertarget);
				line22.add(fishtarget);
				line22.add(totaltarget);
				line22.add(Layerlift);
				line22.add(broilerlift);
				line22.add(fishlift);
				line22.add(totallift);
				line22.add(terrOff_gross);
										
				line22.add(agingamt1);
				line22.add(agingamt2);
				line22.add(agingamt3);
				line22.add(cattletarget);
				line22.add(cattlelift);
				line22.add(totalagingamt1);
				line22.add(totalagingamt2);
				line22.add(totalagingamt3);
				line22.add(totalagingamt4);
				GMfinalMap.put(gm_id, line22);
            }
            else {
                Vector gmline = (Vector)GMfinalMap.get(gm_id);

                BigDecimal gmLayertarget = Layertarget.add((BigDecimal)gmline.get(0));
                gmline.set(0, gmLayertarget);
                BigDecimal gmBroilertarget = broilertarget.add((BigDecimal)gmline.get(1));
                gmline.set(1, gmBroilertarget);
                BigDecimal gmfishtarget = fishtarget.add((BigDecimal)gmline.get(2));
                gmline.set(2, gmfishtarget);
                BigDecimal gmtotalLayertarget = totaltarget.add((BigDecimal)gmline.get(3));
                gmline.set(3, gmtotalLayertarget);
                BigDecimal gmLayerlift = Layerlift.add((BigDecimal)gmline.get(4));
                gmline.set(4, gmLayerlift);
                BigDecimal gmBroilerlift = broilerlift.add((BigDecimal)gmline.get(5));
                gmline.set(5, gmBroilerlift);
                BigDecimal gmFishlift = fishlift.add((BigDecimal)gmline.get(6));
                gmline.set(6, gmFishlift);
                BigDecimal gmtotallift = totallift.add((BigDecimal)gmline.get(7));
                gmline.set(7, gmtotallift);
                BigDecimal gmcso = (BigDecimal)gmline.get(8);
                gmline.set(8, gmcso);
                int gmagingamt1 = (Integer) gmline.get(9);
                if (gmagingamt1>agingamt1) {
                	gmline.set(9, gmagingamt1);
                } else {
                	gmline.set(9, agingamt1);
                }
                int gmagingamt2 = (int) gmline.get(10);
                if (gmagingamt2>agingamt2) {
                	gmline.set(10, gmagingamt2);
                    } else {
                    	gmline.set(10, agingamt2);	
                    }
                int gmagingamt3 = (Integer)gmline.get(11);
                if (gmagingamt3>agingamt3) {
                	gmline.set(11, gmagingamt3);
                    } else {
                    	gmline.set(11, agingamt3);
                    }
                BigDecimal gmtotalcatletarget = cattletarget.add((BigDecimal)gmline.get(12));
                gmline.set(12, gmtotalcatletarget);
                BigDecimal gmCattlelift = cattlelift.add((BigDecimal)gmline.get(13));
                gmline.set(13, gmCattlelift);
                BigDecimal totagingamt1 = totalagingamt1.add((BigDecimal)gmline.get(14));
                gmline.set(14, totagingamt1);
                BigDecimal totagingamt2 = totalagingamt2.add((BigDecimal)gmline.get(15));
                gmline.set(15, totagingamt2);
                BigDecimal totagingamt3 = totalagingamt3.add((BigDecimal)gmline.get(16));
                gmline.set(16, totagingamt3);
                BigDecimal totagingamt4 = totalagingamt4.add((BigDecimal)gmline.get(17));
                gmline.set(17, totagingamt4);
                GMfinalMap.put(gm_id,gmline);
            } 
			}
			//LayerGM HashMap
			if(gmlayercso_id>0) {
			if (!GMLayerCSOfinalMap.containsKey(gmlayercso_id)){
				Vector line22 = new Vector();
				line22.add(Layertarget);
				line22.add(broilertarget);
				line22.add(fishtarget);
				line22.add(totaltarget);
				line22.add(Layerlift);
				line22.add(broilerlift);
				line22.add(fishlift);
				line22.add(totallift);
				line22.add(terrOff_gross);
										
				line22.add(agingamt1);
				line22.add(agingamt2);
				line22.add(agingamt3);
				line22.add(cattletarget);
				line22.add(cattlelift);
				line22.add(pagingamt1);
				line22.add(pagingamt2);
				line22.add(pagingamt3);
				line22.add(pagingamt4);
				GMLayerCSOfinalMap.put(gmlayercso_id, line22);
            }
            else {
                Vector gmlayercsoline = (Vector)GMLayerCSOfinalMap.get(gmlayercso_id);

                BigDecimal gmLayertarget = Layertarget.add((BigDecimal)gmlayercsoline.get(0));
                gmlayercsoline.set(0, gmLayertarget);
                BigDecimal gmBroilertarget = broilertarget.add((BigDecimal)gmlayercsoline.get(1));
                gmlayercsoline.set(1, gmBroilertarget);
                BigDecimal gmfishtarget = fishtarget.add((BigDecimal)gmlayercsoline.get(2));
                gmlayercsoline.set(2, gmfishtarget);
                BigDecimal gmtotalLayertarget = totaltarget.add((BigDecimal)gmlayercsoline.get(3));
                gmlayercsoline.set(3, gmtotalLayertarget);
                BigDecimal gmLayerlift = Layerlift.add((BigDecimal)gmlayercsoline.get(4));
                gmlayercsoline.set(4, gmLayerlift);
                BigDecimal gmBroilerlift = broilerlift.add((BigDecimal)gmlayercsoline.get(5));
                gmlayercsoline.set(5, gmBroilerlift);
                BigDecimal gmFishlift = fishlift.add((BigDecimal)gmlayercsoline.get(6));
                gmlayercsoline.set(6, gmFishlift);
                BigDecimal gmtotallift = totallift.add((BigDecimal)gmlayercsoline.get(7));
                gmlayercsoline.set(7, gmtotallift);
                BigDecimal gmcso = (BigDecimal)gmlayercsoline.get(8);
                gmlayercsoline.set(8, gmcso);
                int gmlayeragingamt1 = (Integer)gmlayercsoline.get(9);
                if (gmlayeragingamt1>agingamt1) {
                	gmlayercsoline.set(9, gmlayeragingamt1);
                } else {
                	gmlayercsoline.set(9, agingamt1);
                }
                int gmlayeragingamt2 = (Integer)gmlayercsoline.get(10);
                if (gmlayeragingamt2>agingamt2) {
                	gmlayercsoline.set(10, gmlayeragingamt2);
                    } else {
                    	gmlayercsoline.set(10, agingamt2);	
                    }
                int gmlayeragingamt3 = (Integer)gmlayercsoline.get(11);
                if (gmlayeragingamt3>agingamt3) {
                	gmlayercsoline.set(11, gmlayeragingamt3);
                    } else {
                    	gmlayercsoline.set(11, agingamt3);
                    }
                BigDecimal gmtotalcatletarget = cattletarget.add((BigDecimal)gmlayercsoline.get(12));
                gmlayercsoline.set(12, gmtotalcatletarget);
                BigDecimal gmCattlelift = cattlelift.add((BigDecimal)gmlayercsoline.get(13));
                gmlayercsoline.set(13, gmCattlelift);
                GMLayerCSOfinalMap.put(gmlayercso_id,gmlayercsoline);
            } 
			//FishCsoGM HashMap
			if (!GMFisCSOfinalMap.containsKey(gmfishcso_id)){
				Vector line22 = new Vector();
				line22.add(Layertarget);
				line22.add(broilertarget);
				line22.add(fishtarget);
				line22.add(totaltarget);
				line22.add(Layerlift);
				line22.add(broilerlift);
				line22.add(fishlift);
				line22.add(totallift);
				line22.add(terrOff_gross);
										
				line22.add(agingamt1);
				line22.add(agingamt2);
				line22.add(agingamt3);
				line22.add(cattletarget);
				line22.add(cattlelift);
				line22.add(fagingamt1);
				line22.add(fagingamt2);
				line22.add(fagingamt3);
				line22.add(fagingamt4);
				GMFisCSOfinalMap.put(gmfishcso_id, line22);
            }
            else {
                Vector gmfishcsoline = (Vector)GMFisCSOfinalMap.get(gmfishcso_id);

                BigDecimal gmLayertarget = Layertarget.add((BigDecimal)gmfishcsoline.get(0));
                gmfishcsoline.set(0, gmLayertarget);
                BigDecimal gmBroilertarget = broilertarget.add((BigDecimal)gmfishcsoline.get(1));
                gmfishcsoline.set(1, gmBroilertarget);
                BigDecimal gmfishtarget = fishtarget.add((BigDecimal)gmfishcsoline.get(2));
                gmfishcsoline.set(2, gmfishtarget);
                BigDecimal gmtotalLayertarget = totaltarget.add((BigDecimal)gmfishcsoline.get(3));
                gmfishcsoline.set(3, gmtotalLayertarget);
                BigDecimal gmLayerlift = Layerlift.add((BigDecimal)gmfishcsoline.get(4));
                gmfishcsoline.set(4, gmLayerlift);
                BigDecimal gmBroilerlift = broilerlift.add((BigDecimal)gmfishcsoline.get(5));
                gmfishcsoline.set(5, gmBroilerlift);
                BigDecimal gmFishlift = fishlift.add((BigDecimal)gmfishcsoline.get(6));
                gmfishcsoline.set(6, gmFishlift);
                BigDecimal gmtotallift = totallift.add((BigDecimal)gmfishcsoline.get(7));
                gmfishcsoline.set(7, gmtotallift);
                
                int gmlayeragingamt1 = (Integer)gmfishcsoline.get(8);
                if (gmlayeragingamt1>agingamt1) {
                	gmfishcsoline.set(8, gmlayeragingamt1);
                } else {
                	gmfishcsoline.set(8, agingamt1);
                }
                int gmlayeragingamt2 = (Integer)gmfishcsoline.get(9);
                if (gmlayeragingamt2>agingamt2) {
                	gmfishcsoline.set(9, gmlayeragingamt2);
                    } else {
                    	gmfishcsoline.set(9, agingamt2);	
                    }
                int gmlayeragingamt3 = (Integer)gmfishcsoline.get(11);
                if (gmlayeragingamt3>agingamt3) {
                	gmfishcsoline.set(11, gmlayeragingamt3);
                    } else {
                    	gmfishcsoline.set(11, agingamt3);
                    }
                BigDecimal gmfishtotalcatletarget = cattletarget.add((BigDecimal)gmfishcsoline.get(12));
                gmfishcsoline.set(12, gmfishtotalcatletarget);
                BigDecimal gmfishCattlelift = cattlelift.add((BigDecimal)gmfishcsoline.get(13));
                gmfishcsoline.set(13, gmfishCattlelift);
                GMFisCSOfinalMap.put(gmfishcso_id,gmfishcsoline);
            }
			}
		}
		//TerrIncentive
		Set entrie = TerrfinalMap.entrySet();
        Iterator it1 = entrie.iterator();
        while (it1.hasNext()) {
            Map.Entry entry1 = (Map.Entry) it1.next();
            int terrofficer_id=(Integer) entry1.getKey();
            if (RSMfinalMap.containsKey(terrofficer_id)){
  				continue;
  			}
            
            Vector list =(Vector)entry1.getValue();
            BigDecimal Layertargetamt=(BigDecimal) list.get(0);
            BigDecimal BTarget=(BigDecimal) list.get(1);
            BigDecimal ftarget=(BigDecimal) list.get(2);
            BigDecimal totaltargetamt=(BigDecimal) list.get(3);
            BigDecimal layerlift=(BigDecimal) list.get(4);
            BigDecimal blift=(BigDecimal) list.get(5);
            BigDecimal flift=(BigDecimal) list.get(6);
            BigDecimal totalliftamt=(BigDecimal) list.get(7);
            BigDecimal gross=(BigDecimal) list.get(8);
            int aging1=(Integer)list.get(9);
            int aging2=(Integer)list.get(10);
            int aging3=(Integer)list.get(11);
            BigDecimal cattletargetamt=(BigDecimal) list.get(12);
            BigDecimal Cattlelift=(BigDecimal) list.get(13);
            BigDecimal agingamt1=(BigDecimal) list.get(14);
            BigDecimal agingamt2=(BigDecimal) list.get(15);
            BigDecimal agingamt3=(BigDecimal) list.get(16);
            BigDecimal agingamt4=(BigDecimal) list.get(17);
          //  String type = (String)list.get(14);
           
            Incentiveamt=Incentivecalc(terrofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt, totaltargetamt, layerlift, blift, flift, Cattlelift, totalliftamt, gross,"TerrOff");
            System.out.print(Incentiveamt);
            System.out.print(Deductionamt);
            Deductionamt = Env.ZERO;
            finalIncentive = Env.ZERO;
            if(aging1>0 || aging2>0 || aging3>0) {
            if(aging1>=aging2 && aging1>=aging3) {
            if(aging1==4) {
            	Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
            	finalIncentive = Incentiveamt.subtract(Deductionamt);
            }
            else if(aging1==3) {
            	Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
            	finalIncentive = Incentiveamt.subtract(Deductionamt);
            }
            else if(aging1==2) {
            	Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
            	 finalIncentive = Incentiveamt.subtract(Deductionamt);
            }
            else if(aging1==1) {
            	Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
            	 finalIncentive = Incentiveamt.subtract(Deductionamt);
            }
            }
            //Fish Feed
            else if (aging2>=aging1 && aging2>=aging3){
            if(aging2==4) {
            	Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
            	 finalIncentive = Incentiveamt.subtract(Deductionamt);
            	
            }
            else if(aging2==3) {
            	Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
            	 finalIncentive = Incentiveamt.subtract(Deductionamt);
            }
            else if(aging2==2) {
            	Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
            	 finalIncentive = Incentiveamt.subtract(Deductionamt);
            }
            else if(aging2==1) {
            	Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
            	 finalIncentive = Incentiveamt.subtract(Deductionamt);
            }
            }
            else if (aging3>=aging1 && aging3>=aging2){
                if(aging3==4) {
                	Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
                	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                	
                }
                else if(aging3==3) {
                	Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
                	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                }
                else if(aging3==2) {
                	Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
                	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                }
                else if(aging3==1) {
                	Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
                	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                }
            
            }
            }

            updateIncentive(terrofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt,totaltargetamt, layerlift, blift, flift,Cattlelift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive,"Territoryofficer",agingamt1,agingamt2,agingamt3,agingamt4);
        } 
        //RSMIncentive
      		Set entrie1 = RSMfinalMap.entrySet();
              Iterator it2 = entrie1.iterator();
              while (it2.hasNext()) {
                  Map.Entry entry1 = (Map.Entry) it2.next();
                  int RSMofficer_id=(Integer) entry1.getKey();
                  if (SMfinalMap.containsKey(RSMofficer_id)){
        				continue;
        		  }
                  Vector list =(Vector)entry1.getValue();
                  BigDecimal Layertargetamt=(BigDecimal) list.get(0);
                  BigDecimal BTarget=(BigDecimal) list.get(1);
                  BigDecimal ftarget=(BigDecimal) list.get(2);
                  BigDecimal totaltargetamt=(BigDecimal) list.get(3);
                  BigDecimal layerlift=(BigDecimal) list.get(4);
                  BigDecimal blift=(BigDecimal) list.get(5);
                  BigDecimal flift=(BigDecimal) list.get(6);
                  BigDecimal totalliftamt=(BigDecimal) list.get(7);
                  BigDecimal gross=(BigDecimal) list.get(8);
                  int aging1=(Integer)list.get(9);
                  int aging2=(Integer)list.get(10);
                  int aging3=(Integer)list.get(11);
                  BigDecimal cattletargetamt=(BigDecimal) list.get(12);
                  BigDecimal Cattlelift=(BigDecimal) list.get(13);
                  BigDecimal agingamt1=(BigDecimal) list.get(14);
                  BigDecimal agingamt2=(BigDecimal) list.get(15);
                  BigDecimal agingamt3=(BigDecimal) list.get(16);
                  BigDecimal agingamt4=(BigDecimal) list.get(17);
                  //String type = (String)list.get(14);
                   Incentiveamt=Incentivecalc(RSMofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt, totaltargetamt, layerlift, blift, flift, Cattlelift, totalliftamt, gross,"RSMOff");
                   Deductionamt = Env.ZERO;
                   finalIncentive = Env.ZERO;
                   if(aging1>0 || aging2>0) {
                   if(aging1>=aging2) {
                   if(aging1==4) {
                  	Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
                  	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                  }
                  else if(aging1==3) {
                  	 Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
                  	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                  }
                  else if(aging1==2) {
                  	 Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
                  	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                  }
                  else if(aging1==1) {
                  	 Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
                  	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                  }
                  }
                  //Fish Feed
                   else {
                   if(aging2==4) {
                   
                  	 Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
                  	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                  }
                  else if(aging2==3) {
                  	 Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
                  	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                  }
                  else if(aging2==2) {
                  	 Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
                  	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                  }
                  else if(aging2==1) {
                  	 Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
                  	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                  }
                  }
                  }
                  updateIncentive(RSMofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt,totaltargetamt, layerlift, blift, flift,Cattlelift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive,"RSMofficer",agingamt1,agingamt2,agingamt3,agingamt4);
              } 
            //LayerCsoIncentive
        		Set entrie3 = LayerCSOfinalMap.entrySet();
                Iterator it3 = entrie3.iterator();
                while (it3.hasNext()) {
                    Map.Entry entry1 = (Map.Entry) it3.next();
                    int LayerCsoofficer_id=(Integer) entry1.getKey();
                    if (SMLayerCSOfinalMap.containsKey(LayerCsoofficer_id)){
        				continue;
                    }
                    Vector list =(Vector)entry1.getValue();
                    BigDecimal Layertargetamt=(BigDecimal) list.get(0);
                    BigDecimal BTarget=Env.ZERO;
                    BigDecimal ftarget=Env.ZERO;
                    BigDecimal totaltargetamt=(BigDecimal) list.get(0); //layertarget as total target
                    BigDecimal layerlift=(BigDecimal) list.get(4);
                    BigDecimal blift=Env.ZERO;
                    BigDecimal flift=Env.ZERO;
                    BigDecimal totalliftamt=(BigDecimal) list.get(4); //layer lift as totallift
                    BigDecimal gross=(BigDecimal) list.get(8);
                    int aging1=(Integer)list.get(9);
                    int aging2=(Integer)list.get(10);
                    int aging3=(Integer)list.get(11);
                    BigDecimal cattletargetamt=Env.ZERO;
                    BigDecimal Cattlelift=Env.ZERO;
                    BigDecimal agingamt1=(BigDecimal) list.get(14);
                    BigDecimal agingamt2=(BigDecimal) list.get(15);
                    BigDecimal agingamt3=(BigDecimal) list.get(16);
                    BigDecimal agingamt4=(BigDecimal) list.get(17);
                   // String type = (String)list.get(14);
                     Incentiveamt=Incentivecalc(LayerCsoofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt, totaltargetamt, layerlift, blift, flift, Cattlelift, totalliftamt, gross,"LayerCSO");
                     Deductionamt = Env.ZERO;
                     finalIncentive = Env.ZERO;
                     if(aging1==4) {
                    	//Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging1==3) {
                    	//Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging1==2) {
                    	//Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging1==1) {
                    	//Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }

                    updateIncentive(LayerCsoofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt,totaltargetamt, layerlift, blift, flift,Cattlelift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive,"LayerCSOofficer",agingamt1,agingamt2,agingamt3,agingamt4);
                } 
              //FishCsoIncentive
        		Set entrie4 = FishCSOfinalMap.entrySet();
                Iterator it4 = entrie4.iterator();
                while (it4.hasNext()) {
                    Map.Entry entry1 = (Map.Entry) it4.next();
                    int FishCsoofficer_id=(Integer) entry1.getKey();
                    if (SMFishCSOfinalMap.containsKey(FishCsoofficer_id)){
        				continue;
                    }
                    Vector list =(Vector)entry1.getValue();
                    BigDecimal Layertargetamt=Env.ZERO;
                    BigDecimal BTarget=Env.ZERO;
                    BigDecimal ftarget=(BigDecimal) list.get(2);
                    BigDecimal totaltargetamt=(BigDecimal) list.get(2); //fishtarget as totaltarget
                    BigDecimal layerlift=Env.ZERO;
                    BigDecimal blift=Env.ZERO;
                    BigDecimal flift=(BigDecimal) list.get(6);
                    BigDecimal totalliftamt=(BigDecimal) list.get(6); //fishlist as totallift
                    BigDecimal gross=(BigDecimal) list.get(8);
                    int aging1=(Integer)list.get(9);
                    int aging2=(Integer)list.get(10);
                    int aging3=(Integer)list.get(11);
                    BigDecimal cattletargetamt=Env.ZERO;
                    BigDecimal Cattlelift=Env.ZERO;
                    BigDecimal agingamt1=(BigDecimal) list.get(14);
                    BigDecimal agingamt2=(BigDecimal) list.get(15);
                    BigDecimal agingamt3=(BigDecimal) list.get(16);
                    BigDecimal agingamt4=(BigDecimal) list.get(17);
                  //  String type = (String)list.get(14);
                    Incentiveamt=Incentivecalc(FishCsoofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt, totaltargetamt, layerlift, blift, flift, Cattlelift, totalliftamt, gross,"FishCSO");
                   //Fish Feed
                    Deductionamt = Env.ZERO;
                    finalIncentive = Env.ZERO;
                    if(aging2==4) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging2==3) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging2==2) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging2==1) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    updateIncentive(FishCsoofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt,totaltargetamt, layerlift, blift, flift,Cattlelift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive,"FishCSOofficer",agingamt1,agingamt2,agingamt3,agingamt4);
                }
              //SMIncentive
        		Set entrie5 = SMfinalMap.entrySet();
                Iterator it5 = entrie5.iterator();
                while (it5.hasNext()) {
                    Map.Entry entry1 = (Map.Entry) it5.next();
                    int SMofficer_id=(Integer) entry1.getKey();
                    Vector list =(Vector)entry1.getValue();
                    BigDecimal Layertargetamt=(BigDecimal) list.get(0);
                    BigDecimal BTarget=(BigDecimal) list.get(1);
                    BigDecimal ftarget=(BigDecimal) list.get(2);
                    BigDecimal totaltargetamt=(BigDecimal) list.get(3);
                    BigDecimal layerlift=(BigDecimal) list.get(4);
                    BigDecimal blift=(BigDecimal) list.get(5);
                    BigDecimal flift=(BigDecimal) list.get(6);
                    BigDecimal totalliftamt=(BigDecimal) list.get(7);
                    BigDecimal gross=(BigDecimal) list.get(8);
                    int aging1=(Integer)list.get(9);
                    int aging2=(Integer)list.get(10);
                    int aging3=(Integer)list.get(11);
                    BigDecimal cattletargetamt=(BigDecimal) list.get(12);
                    BigDecimal Cattlelift=(BigDecimal) list.get(13);
                    BigDecimal agingamt1=(BigDecimal) list.get(14);
                    BigDecimal agingamt2=(BigDecimal) list.get(15);
                    BigDecimal agingamt3=(BigDecimal) list.get(16);
                    BigDecimal agingamt4=(BigDecimal) list.get(17);
                   // String type = (String)list.get(14);
                    Incentiveamt=Incentivecalc(SMofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt, totaltargetamt, layerlift, blift, flift, Cattlelift, totalliftamt, gross,"SMOff");
                    Deductionamt = Env.ZERO;
                    finalIncentive = Env.ZERO;
                    if(aging1>=aging2) {
                    if(aging1==4) {
                    	 Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging1==3) {
                    	 Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging1==2) {
                    	 Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging1==1) {
                    	 Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    }
                    //Fish Feed
                    else{
                    if(aging2==4) {
                    
                    	 Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging2==3) {
                    	 Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging2==2) {
                    	 Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging2==1) {
                    	 Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    	 
                    }
                    }
                    updateIncentive(SMofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt,totaltargetamt, layerlift, blift, flift,Cattlelift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive,"SMofficer",agingamt1,agingamt2,agingamt3,agingamt4);
                } 
              //SMLayerCSOIncentive
        		Set entrie6 = SMLayerCSOfinalMap.entrySet();
                Iterator it6 = entrie6.iterator();
                while (it6.hasNext()) {
                    Map.Entry entry1 = (Map.Entry) it6.next();
                    int SMLayerCSOofficer_id=(Integer) entry1.getKey();
                    Vector list =(Vector)entry1.getValue();
                    BigDecimal Layertargetamt=(BigDecimal) list.get(0);
                    BigDecimal BTarget=Env.ZERO;
                    BigDecimal ftarget=Env.ZERO;
                    BigDecimal totaltargetamt=(BigDecimal) list.get(0);
                    BigDecimal layerlift=(BigDecimal) list.get(4);
                    BigDecimal blift=Env.ZERO;
                    BigDecimal flift=Env.ZERO;
                    BigDecimal totalliftamt=(BigDecimal) list.get(4);
                    BigDecimal gross=(BigDecimal) list.get(8);
                    int aging1=(Integer)list.get(9);
                    int aging2=(Integer)list.get(10);
                    int aging3=(Integer)list.get(11);
                    BigDecimal cattletargetamt=Env.ZERO;
                    BigDecimal Cattlelift=Env.ZERO;
                    BigDecimal agingamt1=(BigDecimal) list.get(14);
                    BigDecimal agingamt2=(BigDecimal) list.get(15);
                    BigDecimal agingamt3=(BigDecimal) list.get(16);
                    BigDecimal agingamt4=(BigDecimal) list.get(17);
                 //   String type = (String)list.get(14);
                    BigDecimal Incentiveamt=Incentivecalc(SMLayerCSOofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt, totaltargetamt, layerlift, blift, flift, Cattlelift, totalliftamt, gross,"SMLayerOff");
                    Deductionamt = Env.ZERO;
                    finalIncentive = Env.ZERO;
                    if(aging1==4) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    	 //updateIncentive(SMLayerCSOofficer_id, Layertargetamt, BTarget, ftarget,totaltargetamt, layerlift, blift, flift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive);
                    }
                    else if(aging1==3) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    	// updateIncentive(SMLayerCSOofficer_id, Layertargetamt, BTarget, ftarget,totaltargetamt, layerlift, blift, flift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive);
                    }
                    else if(aging1==2) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    	// updateIncentive(SMLayerCSOofficer_id, Layertargetamt, BTarget, ftarget,totaltargetamt, layerlift, blift, flift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive);
                    }
                    else if(aging1==1) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    	 
                    }
                    updateIncentive(SMLayerCSOofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt,totaltargetamt, layerlift, blift, flift,Cattlelift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive,"SMLayerCSOofficer",agingamt1,agingamt2,agingamt3,agingamt4);
                    
                }
                //SMFishCSOIncentive
        		Set entrie7 = SMFishCSOfinalMap.entrySet();
                Iterator it7 = entrie7.iterator();
                while (it7.hasNext()) {
                    Map.Entry entry1 = (Map.Entry) it7.next();
                    int SMFishCSOofficer_id=(Integer) entry1.getKey();
                    Vector list =(Vector)entry1.getValue();
                    BigDecimal Layertargetamt=Env.ZERO;
                    BigDecimal BTarget=Env.ZERO;
                    BigDecimal ftarget=(BigDecimal) list.get(2);
                    BigDecimal totaltargetamt=(BigDecimal) list.get(2);
                    BigDecimal layerlift=Env.ZERO;
                    BigDecimal blift=Env.ZERO;
                    BigDecimal flift=(BigDecimal) list.get(6);
                    BigDecimal totalliftamt=(BigDecimal) list.get(6);
                    BigDecimal gross=(BigDecimal) list.get(8);
                    int aging1=(Integer)list.get(9);
                    int aging2=(Integer)list.get(10);
                    int aging3=(Integer)list.get(11);
                    BigDecimal cattletargetamt=Env.ZERO;
                    BigDecimal Cattlelift=Env.ZERO;
                    BigDecimal agingamt1=(BigDecimal) list.get(14);
                    BigDecimal agingamt2=(BigDecimal) list.get(15);
                    BigDecimal agingamt3=(BigDecimal) list.get(16);
                    BigDecimal agingamt4=(BigDecimal) list.get(17);
                 //   String type = (String)list.get(14);
                    BigDecimal Incentiveamt=Incentivecalc(SMFishCSOofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt, totaltargetamt, layerlift, blift, flift, Cattlelift, totalliftamt, gross,"SMFishOff");
                    Deductionamt = Env.ZERO;
                    finalIncentive = Env.ZERO;
                    if(aging2==4) {
                    	//Deductionamt = Incentiveamt.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging2==3) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging2==2) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    }
                    else if(aging2==1) {
                    	 //Deductionamt = Incentiveamt.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
                    	 finalIncentive = Incentiveamt.subtract(Deductionamt);
                    	 
                    }
                    updateIncentive(SMFishCSOofficer_id, Layertargetamt, BTarget, ftarget,cattletargetamt,totaltargetamt, layerlift, blift, flift,Cattlelift,totalliftamt,Incentiveamt,Deductionamt,finalIncentive,"SMFishCSOofficer",agingamt1,agingamt2,agingamt3,agingamt4);
                }
              

	}	//	copyLinesFrom
	
	//save
	private void updateIncentive(int terroff_id,BigDecimal Layertarget,BigDecimal BTarget,BigDecimal ftarget,BigDecimal cattletarget,BigDecimal totaltarget,
			BigDecimal layerlift,BigDecimal blift,BigDecimal flift,BigDecimal cattlelift,BigDecimal totallift,
			BigDecimal Incentiveamt,BigDecimal Deductamt,BigDecimal finalincentiveamt,String Type,
			BigDecimal agingamt1,BigDecimal agingamt2,BigDecimal agingamt3,BigDecimal agingamt4) {
		
		//============Check the officer service days
		BigDecimal actual_incentive=Incentiveamt;
		if(getEmpServiceLength(terroff_id,p_C_Period_ID) < 3) {
			Incentiveamt=Env.ZERO;
		}		
		//=====End Check the officer service days
		
	    X_T_BP_Incentive inc=new X_T_BP_Incentive(getCtx(),0,get_TrxName());
	    inc.setC_BPartner_ID(terroff_id);
	    inc.setbtargetqty (BTarget);
	    inc.setlayertargetqty(Layertarget);
	    inc.setfishtargetqty(ftarget);
	    inc.setBAchqty(blift);
	    inc.setLAchqty(layerlift);
	    inc.setFAchqty(flift);
	    inc.setincentiveamt(Incentiveamt);
	    inc.setwithholdamt(Deductamt);
	    inc.setwithholdperc(finalincentiveamt);
	    inc.setcattlefeedtarget(cattletarget);
	    inc.setcattleLift(cattlelift);
	    inc.setagingamt1(agingamt1);
	    inc.setagingamt2(agingamt2);
	    inc.setagingamt3(agingamt3);
	    inc.setagingamt4(agingamt4);
	    inc.setC_Period_ID(p_C_Period_ID);
	    inc.setType(Type);
	    
	    if(!inc.save())  // if does not save then
		{
			log.warning("Error saving in the Incentive table");
		}
	    else {
	    	log.saveInfo(msg, "Process runned Successfully. kindly check the report");
	    }
	   }
	
	private int getEmpServiceLength(int C_BPartner_ID,int C_Period_ID) {
		int service_length=0;
		String sql="Select 	(extract (year from (age((select startdate from C_Period where C_Period_ID = "+C_Period_ID+"),emp.startdate)))*12) \n" + 
				"	+ extract (month from (age((select startdate from C_Period where C_Period_ID = "+C_Period_ID+"),emp.startdate))) servicedays\n" + 
				"    \n" + 
				" from 	 hr_employee emp\n" + 
				"\n" + 
				"where C_BPartner_ID = "+C_BPartner_ID;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			System.out.println(sql);
			rs = pstmt.executeQuery ();
			
			while (rs.next ()) {
				service_length=rs.getInt(1);
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
			rs=null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			try
			{
				if (pstmt != null) {
					pstmt.close ();
					pstmt = null;
				}
				if (rs != null) {
					rs.close ();
					rs = null;
				}
			}
			catch (Exception e)
			{
				pstmt = null;
				rs = null;
			}
		}
		
		return service_length;
	}
	
	private BigDecimal Incentivecalc (int terroff_id,BigDecimal Layertarget,BigDecimal BTarget,BigDecimal ftarget,BigDecimal CattleTarget,BigDecimal totaltarget,
		BigDecimal layerlift,BigDecimal blift,BigDecimal flift,BigDecimal Cattlelift,BigDecimal totallift,BigDecimal gross,String type) {
		BigDecimal bachv = Env.ZERO;
		BigDecimal lachv = Env.ZERO;
		BigDecimal fachv = Env.ZERO;
		BigDecimal tachv = Env.ZERO;
		BigDecimal cachv = Env.ZERO;
		BigDecimal incentive = Env.ZERO;
		if (BTarget.compareTo(Env.ZERO)==1 && blift.compareTo(Env.ZERO)==1) {
			 bachv = blift.divide(BTarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
		}
		else if(BTarget.compareTo(Env.ZERO)==0 && blift.compareTo(Env.ZERO)==1) {
			bachv = new BigDecimal(100);
		}
		if (Layertarget.compareTo(Env.ZERO)==1 && layerlift.compareTo(Env.ZERO)==1) {
			 lachv = layerlift.divide(Layertarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
		}
		else if(Layertarget.compareTo(Env.ZERO)==0 && layerlift.compareTo(Env.ZERO)==1) {
			 lachv = new BigDecimal(100);
		}
		if (ftarget.compareTo(Env.ZERO)==1 && flift.compareTo(Env.ZERO)==1) {
			 fachv = flift.divide(ftarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
		}
		if (ftarget.compareTo(Env.ZERO)==0 && flift.compareTo(Env.ZERO)==1) {
			 fachv = new BigDecimal(100);
		}
		if (CattleTarget.compareTo(Env.ZERO)==1 && Cattlelift.compareTo(Env.ZERO)==1) {
			 cachv = Cattlelift.divide(CattleTarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
		}
		if (totaltarget.compareTo(Env.ZERO)==1 && totallift.compareTo(Env.ZERO)==1) {
			 tachv = totallift.divide(totaltarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
		}
		
		//===Changed From 49 to 49.50 on 2022-03-01 by Shusmita
		if((type == "TerrOff" ||type == "RSMOff" ||type=="SMOff") && 
		   (BTarget.compareTo(Env.ZERO)==1 && bachv.compareTo(new BigDecimal(49.50))>=0) &&
		   (Layertarget.compareTo(Env.ZERO)==1 && lachv.compareTo(new BigDecimal(49.50))>=0) &&
		   (ftarget.compareTo(Env.ZERO)==1 && fachv.compareTo(new BigDecimal(49.50))>=0) 
		  // && (CattleTarget.compareTo(Env.ZERO)==1 && cachv.compareTo(new BigDecimal(49.50))>=0) //===Added on 2022-03-01 by Shusmita
		) 
		{
			if(tachv.compareTo(new BigDecimal(95))>=0) {
				if(tachv.compareTo(new BigDecimal(95))>=0 && tachv.compareTo(new BigDecimal(100))<0) {
					incentive = gross.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
				}
				else if(tachv.compareTo(new BigDecimal(100))>=0 && tachv.compareTo(new BigDecimal(105))<0) {
					incentive = gross.multiply(new BigDecimal(20)).divide(new BigDecimal(100));
				}
				else if(tachv.compareTo(new BigDecimal(105))>=0 && tachv.compareTo(new BigDecimal(111))<0) {
					incentive = gross.multiply(new BigDecimal(30)).divide(new BigDecimal(100));
				}
				else if(tachv.compareTo(new BigDecimal(111))>=0 && tachv.compareTo(new BigDecimal(115))<= 0) {
					incentive = gross.multiply(new BigDecimal(40)).divide(new BigDecimal(100)); //===25
				}
				else if(tachv.compareTo(new BigDecimal(115))>0) {
					incentive = gross.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
				}
			}
		}
		else if((type == "LayerCSO" ||type=="SMLayerOff") && 
				(Layertarget.compareTo(Env.ZERO)==1 && lachv.compareTo(new BigDecimal(50))==1)) {
				if(tachv.compareTo(new BigDecimal(95))>=0) {						
						if(tachv.compareTo(new BigDecimal(95))>=0 && tachv.compareTo(new BigDecimal(100))<0) {
							incentive = gross.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
						}
						else if(tachv.compareTo(new BigDecimal(100))>=0 && tachv.compareTo(new BigDecimal(105))<0) {
							incentive = gross.multiply(new BigDecimal(20)).divide(new BigDecimal(100));
						}
						else if(tachv.compareTo(new BigDecimal(105))>=0 && tachv.compareTo(new BigDecimal(111))<0) {
							incentive = gross.multiply(new BigDecimal(30)).divide(new BigDecimal(100));
						}
						else if(tachv.compareTo(new BigDecimal(111))>=0 && tachv.compareTo(new BigDecimal(115))<= 0) {
							incentive = gross.multiply(new BigDecimal(40)).divide(new BigDecimal(100)); 
						}	
						else if(tachv.compareTo(new BigDecimal(115))>0) {
							incentive = gross.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
						}
					}
				}
		else if((type == "FishCSO" ||type == "SMFishOff" ) && 
			(ftarget.compareTo(Env.ZERO)==1 && fachv.compareTo(new BigDecimal(50))==1)) {
				if(tachv.compareTo(new BigDecimal(95))>=0) {
					if(tachv.compareTo(new BigDecimal(95))>=0 && tachv.compareTo(new BigDecimal(100))<0) {
						incentive = gross.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(100))>=0 && tachv.compareTo(new BigDecimal(105))<0) {
						incentive = gross.multiply(new BigDecimal(20)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(105))>=0 && tachv.compareTo(new BigDecimal(111))<0) {
						incentive = gross.multiply(new BigDecimal(30)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(111))>=0 && tachv.compareTo(new BigDecimal(115))<= 0) {
						incentive = gross.multiply(new BigDecimal(40)).divide(new BigDecimal(100)); 
					}	
					else if(tachv.compareTo(new BigDecimal(115))>0) {
						incentive = gross.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
					}
				}
			}
		
		return incentive;	
	}
	

	/**
	 * 	Get Lines
	 *	@param reload reload
	 *	@return lines
	 */
	public ArrayList getsupervisorhierarchy()
	{

		String sql = "Select period,main.territory_ID,case when terrOffID is null then 0 else terrOffID end terrOffID,coalesce(rsmID,0) rsmID,coalesce(layerCSOID,0) layerCSOID,  " + 
				" coalesce(fishCSOID,0) fishCSOID,coalesce(smID,0) smID,coalesce(smlayerCSOID,0) smlayerCSOID, coalesce(smfishCSOID,0) smfishCSOID,coalesce(gmID,0) gmID,  " + 
				" coalesce(gmlayerCSOID) gmlayerCSOID,coalesce(gmfishCSOID) gmfishCSOID, coalesce(layertarget,0) layertarget,coalesce(broilertarget,0) broilertarget,  " + 
				" coalesce(fishtarget,0) fishtarget,coalesce(totalTarget,0) totalTarget, " + 
				" coalesce(layerLift,0) layerLift,coalesce(broilerLift,0) broilerLift,coalesce(fishLift,0) fishLift, " + 
				" coalesce(totalLift,0) totalLift, coalesce(terrOff_gross,0) as terrOff_gross,coalesce(rsm_gross,0) as rsm_gross,  " + 
				" coalesce(fishCSO_gross,0) as fishCSO_gross,coalesce(layerCSO_gross,0) as layerCSO_gross,  " + 
				" coalesce(sm_gross,0) as sm_gross,coalesce(smfishCSO_gross,0) as smfishCSO_gross,  " + 
				" coalesce(smlayerCSO_gross,0) as smlayerCSO_gross,  " + 
				" layerPercent,broilerPercent,fishPercent,totalPercent, " + 
				" coalesce(cattlefeedtarget,0) cattlefeedtarget,coalesce(cattleLift,0) cattleLift,cattlePercent " + 
				" from (Select  period,target.territory_ID,terrOffID ,rsmID,layerCSOID,fishCSOID,smID,smlayerCSOID,smfishCSOID,gmID,gmlayerCSOID,gmfishCSOID, " + 
				" sum(layertarget) layertarget,sum(broilertarget) broilertarget,sum(fishtarget) fishtarget,sum(coalesce(cattlefeedtarget,0)) cattlefeedtarget, " + 
				" sum(layertarget+broilertarget+fishtarget+coalesce(cattlefeedtarget,0)) as totalTarget,  " + 
				" sum(layerLift) layerLift,sum(broilerLift) broilerLift,sum(fishLift) fishLift,sum(coalesce(cattleLift,0)) cattleLift, " + 
				" sum(broilerLift+layerLift+fishLift+coalesce(cattleLift,0)) as totalLift,  " + 
				" coalesce(terrOff_gross,0) as terrOff_gross,coalesce(rsm_gross,0) as rsm_gross,  " + 
				" coalesce(fishCSO_gross,0) as fishCSO_gross,coalesce(layerCSO_gross,0) as layerCSO_gross,  " + 
				" coalesce(sm_gross,0) as sm_gross,coalesce(smfishCSO_gross,0) as smfishCSO_gross,  " + 
				" coalesce(smlayerCSO_gross,0) as smlayerCSO_gross  " + 
				" ,case when sum(layertarget) > 0 then (sum(layerLift)/sum(layertarget))*100 else 0 end as layerPercent  " + 
				" ,case when sum(broilertarget) > 0 then (sum(broilerLift)/sum(broilertarget))*100 else 0 end as broilerPercent  " + 
				" ,case when sum(fishtarget) > 0 then (sum(fishLift)/sum(fishtarget))*100 else 0 end as fishPercent  " + 
				" ,case when sum(cattlefeedtarget) > 0 then (sum(cattleLift)/sum(cattlefeedtarget))*100 else 0 end as cattlePercent  " + 
				" ,case when sum(layertarget+broilertarget+fishtarget+coalesce(cattlefeedtarget,0)) > 0 then  " + 
				" (sum(broilerLift+layerLift+fishLift+coalesce(cattleLift,0))/sum(layertarget+broilertarget+ " + 
				" fishtarget+coalesce(cattlefeedtarget,0)))*100 else 0 end as totalPercent  " + 
				" 		  " + 
				"	From (Select period.name as period,region.name as region,salesOffice.name as salesOffice,terr.name as territory  " + 
				" ,case when terrOff.value != rsm.value or  rsm.value is null then terrOff.C_BPartner_ID else 0 end as terrOffID  " + 
				" ,case when rsm.value != sm.value  or  sm.value is null then rsm.C_BPartner_ID else 0 end as rsmID  " + 
				" ,case when layerCSO.value != smlayerCSO.value or smlayerCSO.value is null then layerCSO.C_BPartner_ID else 0 end as layerCSOID  " + 
				" ,case when fishCSO.value != smfishCSO.value or smfishCSO.value is null then fishCSO.C_BPartner_ID else 0 end as fishCSOID  " + 
				" ,case when sm.value != gm.value  or  gm.value is null then sm.C_BPartner_ID else 0 end as smID  " + 
				" ,case when smlayerCSO.value != gmlayerCSO.value or gmlayerCSO.value is null then smlayerCSO.C_BPartner_ID else 0 end as smlayerCSOID  " + 
				" ,case when smfishCSO.value != gmfishCSO.value or gmfishCSO.value is null then smfishCSO.C_BPartner_ID else 0 end as smfishCSOID  " + 
				" ,gm.C_BPartner_ID as gmID ,gmlayerCSO.C_BPartner_ID as gmlayerCSOID ,gmfishCSO.C_BPartner_ID as gmfishCSOID			  " + 
				" ,st.layertarget,st.broilertarget,st.fishtarget,st.cattlefeedtarget   " + 
				" ,terrOff.C_BPartner_ID,terr.C_SalesRegion_ID as territory_ID  " + 
				" ,case when terrOff.value != rsm.value or  rsm.value is null then  " + 
				" (select coalesce((select presentsalary*2 from hr_history hh where hh.type = 'N'  " + 
				" and hh.hr_employee_id = emp1.hr_employee_id and hh.servicedate > (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") order by hh.servicedate FETCH NEXT 1 ROWS ONLY),  " + 
				" (select attr.amount*2 from hr_attribute attr where attr.hr_employee_id = emp1.hr_employee_id and attr.hr_concept_id = 1000000)))   " + 
				" else 0 end as terrOff_gross  " + 
				" ,case when rsm.value != sm.value  or  sm.value is null then  " + 
				" (select coalesce((select presentsalary*2 from hr_history hh where hh.type = 'N'  " + 
				" and hh.hr_employee_id = rsmemp.hr_employee_id and hh.servicedate > (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") order by hh.servicedate FETCH NEXT 1 ROWS ONLY),  " + 
				" (select attr.amount*2 from hr_attribute attr where attr.hr_employee_id = rsmemp.hr_employee_id and attr.hr_concept_id = 1000000)))  " + 
				" else 0 end as rsm_gross  " + 
				" ,case when fishCSO.value != smfishCSO.value or smfishCSO.value is null then  " + 
				" (select coalesce((select presentsalary*2 from hr_history hh where hh.type = 'N'  " + 
				" and hh.hr_employee_id = fishCSOemp.hr_employee_id and hh.servicedate > (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") order by hh.servicedate FETCH NEXT 1 ROWS ONLY),  " + 
				" (select attr.amount*2 from hr_attribute attr where attr.hr_employee_id = fishCSOemp.hr_employee_id and attr.hr_concept_id = 1000000)))  " + 
				" else 0 end as fishCSO_gross  " + 
				" ,case when layerCSO.value != smlayerCSO.value or smlayerCSO.value is null then  " + 
				" (select coalesce((select presentsalary*2 from hr_history hh where hh.type = 'N'  " + 
				"  and hh.hr_employee_id = layerCSOemp.hr_employee_id and hh.servicedate > (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") order by hh.servicedate FETCH NEXT 1 ROWS ONLY),  " + 
				" (select attr.amount*2 from hr_attribute attr where attr.hr_employee_id = layerCSOemp.hr_employee_id and attr.hr_concept_id = 1000000)))  " + 
				" else 0 end  as layerCSO_gross  " + 
				" ,case when sm.value != gm.value  or  gm.value is null then  " + 
				"  (select coalesce((select presentsalary*2 from hr_history hh where hh.type = 'N'  " + 
				"  and hh.hr_employee_id = smemp.hr_employee_id and hh.servicedate > (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") order by hh.servicedate FETCH NEXT 1 ROWS ONLY),  " + 
				"  (select attr.amount*2 from hr_attribute attr where attr.hr_employee_id = smemp.hr_employee_id and attr.hr_concept_id = 1000000)))  " + 
				"  else 0 end as sm_gross  " + 
				" ,case when smfishCSO.value != gmfishCSO.value or gmfishCSO.value is null  " + 
				" then (select coalesce((select presentsalary*2 from hr_history hh where hh.type = 'N'  " + 
				"  and hh.hr_employee_id = smfishCSOemp.hr_employee_id and hh.servicedate > (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") order by hh.servicedate FETCH NEXT 1 ROWS ONLY),  " + 
				"  (select attr.amount*2 from hr_attribute attr where attr.hr_employee_id = smfishCSOemp.hr_employee_id and attr.hr_concept_id = 1000000)))  " + 
				"  else 0 end as smfishCSO_gross  " + 
				"  ,case when smlayerCSO.value != gmlayerCSO.value or gmlayerCSO.value is null then  " + 
				" (select coalesce((select presentsalary*2 from hr_history hh where hh.type = 'N'  " + 
				"  and hh.hr_employee_id = smlayerCSOemp.hr_employee_id and hh.servicedate > (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") order by hh.servicedate FETCH NEXT 1 ROWS ONLY),  " + 
				"  (select attr.amount*2 from hr_attribute attr where attr.hr_employee_id = smlayerCSOemp.hr_employee_id and attr.hr_concept_id = 1000000)))   " + 
				"  else 0 end as smlayerCSO_gross  " + 
				"   " + 
				" from T_SalesTarget st  " + 
				//" join T_SupervisorAssignment sa on (sa.T_SupervisorAssignment_ID=st.T_SupervisorAssignment_ID)  " + 
				" join \n" + 
				"	(Select s.* from T_SupervisorAssignment s, C_Period p\n" + 
				"	where p.C_Period_ID=s.C_Period_ID \n "+
				//"--and territory_ID=st.c_salesRegion_ID \n" + 
				"	and startDate = (Select max(startDate) from T_SupervisorAssignment ssa,C_Period pr \n" + 
				"	where pr.C_Period_ID=ssa.C_Period_ID and ssa.territory_ID = s.territory_ID\n" + 
				"	and pr.startDate <= (Select startDate from C_Period where C_Period_ID="+p_C_Period_ID+"))\n" + 
				"	) sa  on (sa.territory_ID=st.c_salesRegion_ID )   "+
				" join C_Period period on (period.C_Period_ID=st.C_Period_ID)" + 
				" left join C_BPartner terrOff on (terrOff.C_BPartner_ID=sa.terrOfficer_ID)  " + 
				" left join hr_employee emp1 on (terrOff.C_BPartner_ID=emp1.C_BPartner_ID)  " + 
				" left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.rsm_ID)  " + 
				" left join hr_employee rsmemp on (rsm.C_BPartner_ID=rsmemp.C_BPartner_ID)  " + 
				" left join C_BPartner layerCSO on (layerCSO.C_BPartner_ID=sa.layerCSO_ID)  " + 
				" left join hr_employee layerCSOemp on (layerCSO.C_BPartner_ID=layerCSOemp.C_BPartner_ID)  " + 
				" left join C_BPartner fishCSO on (fishCSO.C_BPartner_ID=sa.fishCSO_ID)  " + 
				" left join hr_employee fishCSOemp on (fishCSO.C_BPartner_ID=fishCSOemp.C_BPartner_ID)  " + 
				" left join C_BPartner sm on (sm.C_BPartner_ID=sa.salesManager_ID)  " + 
				" left join hr_employee smemp on (sm.C_BPartner_ID=smemp.C_BPartner_ID)  " + 
				" left join C_BPartner smlayerCSO on (smlayerCSO.C_BPartner_ID=sa.smlayerCSO_ID)  " + 
				" left join hr_employee smlayerCSOemp on (smlayerCSO.C_BPartner_ID=smlayerCSOemp.C_BPartner_ID)  " + 
				" left join C_BPartner smfishCSO on (smfishCSO.C_BPartner_ID=sa.smfishCSO_ID)  " + 
				" left join hr_employee smfishCSOemp on (smfishCSO.C_BPartner_ID=smfishCSOemp.C_BPartner_ID)  " + 
				" left join C_BPartner gmlayerCSO on (gmlayerCSO.C_BPartner_ID=sa.gmlayerCSO_ID)  " + 
				" left join hr_employee gmlayerCSOemp on (gmlayerCSO.C_BPartner_ID=gmlayerCSOemp.C_BPartner_ID)  " + 
				" left join C_BPartner gmfishCSO on (gmfishCSO.C_BPartner_ID=sa.gmfishCSO_ID)  " + 
				" left join hr_employee gmfishCSOemp on (gmfishCSO.C_BPartner_ID=gmfishCSOemp.C_BPartner_ID)  " + 
				" left join C_SalesRegion terr on (terr.C_SalesRegion_ID=sa.territory_ID)  " + 
				" left join AD_Org salesOffice on (salesOffice.AD_Org_ID=sa.salesOffice_ID)  " + 
				" left join C_SalesRegion region on (region.C_SalesRegion_ID=sa.region_ID)  " + 
				" left join C_BPartner gm on (gm.C_BPartner_ID=sa.gm_ID)  " + 
				" where region.name not like 'FZ_%'  " + 
				" and (st.c_period_id = "+p_C_Period_ID+") and st.c_salesRegion_ID is not null  " + 
				" order by sm,rsm,layerCSO,fishCSO ) target  " + 
				" left join  " + 
				" ( Select agent.territory_ID,sum(broilerLift) broilerLift,sum(layerLift) layerLift, " + 
				" sum(fishLift) fishLift,sum(cattleLift) cattleLift  " + 
				" from ( select    distinct ca.c_bpartner_id,ca.territory_id as territory_ID  " + 
				" from t_customerassignment ca  " + 
				" left join t_salesofficeassign sa on (ca.territory_id = sa.territory_id)  " + 
				" join c_salesregion sr on (sr.c_salesregion_id = ca.territory_id)  " + 
				" join c_bpartner bp on (bp.c_bpartner_id = ca.c_bpartner_id)  " + 
				" join c_bp_group bpg on(bp.c_bp_group_id = bpg.c_bp_group_id)  " + 
				" where   bpg.name like '%Region Agent' and bpg.name not like 'Fertilizer%'  " + 
				" and ca.datestart=(Select max(cs.datestart)  " + 
				" from T_CustomerAssignment cs where cs.C_BPartner_ID=ca.C_BPartner_ID  " + 
				" and cs.datestart <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+"))  " + 
				" and ca.datestart <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") ) agent  " + 
				" join ( SELECT    (bp.value) AS Code, (bp.name) AS partner,BP.C_BPARTNER_ID  " + 
				" ,sum(coalesce(case when mpc.m_product_category_id=1000002 then il.movementqty else 0 end,0)/1000) AS broilerLift  " + 
				" ,sum(coalesce(case when mpc.m_product_category_id=1000099 then il.movementqty else 0 end,0)/1000) AS layerLift  " + 
				" ,sum(coalesce(case when mpc.m_product_category_id in (1000199,1000225,1001065) then il.movementqty else 0 end,0)/1000) AS fishLift  " + 
				" ,sum(coalesce(case when mpc.m_product_category_id=1000948 then il.movementqty else 0 end,0)/1000) AS cattleLift " + 
				" FROM    m_inout i  " + 
				" join m_inoutline il on(i.m_inout_id = il.m_inout_id)  " + 
				" join m_product p on(il.m_product_id = p.m_product_id)  " + 
				" join m_product_category mpc on (p.m_product_category_id=mpc.m_product_category_id)  " + 
				" join c_bpartner bp on(i.c_bpartner_id = bp.c_bpartner_id)  " + 

				" where    i.ad_client_id=1000000 and i.docstatus in('CO','CL') and i.issotrx = 'Y'  " + 
				" and (i.movementdate between (select startdate::date from c_period where c_period_id = "+p_C_Period_ID+" )  " + 
				" and (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+"))  " + 
				" and p.m_product_category_id IN (1000002, 1000099, 1000199,1000225,1000948,1001065)  " + 
				" and i.ad_org_id in (Select ad_org_id from ad_org where lower(name) like '%feed%')  " + 
				" group by bp.value,BP.C_BPARTNER_ID,partner )inv on (agent.C_BPartner_ID=inv.C_BPartner_ID)  " + 
				" group by agent.territory_ID order by agent.territory_ID )lift on (lift.territory_ID=target.territory_ID)  " + 
				" group by period,target.territory_ID,territory,terrOffID,terrOff_gross,rsm_gross  " + 
				" ,rsmID,layerCSOID,fishCSOID,smID,smlayerCSOID,smfishCSOID,gmID,gmlayerCSOID,gmfishCSOID,  " + 
				" fishCSO_gross,layerCSO_gross,sm_gross,smfishCSO_gross, smlayerCSO_gross  " + 
				" order by territory,terrOffID  " + 
				" ) as main order by terrOffID " + 
				"";
				
		ArrayList list = new ArrayList();
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			System.out.println(sql);
 			///pstmt.setInt (1,p_C_Period_ID);
			rs = pstmt.executeQuery ();
			
			while (rs.next ()) {
				Vector line = new Vector();
				line.add(rs.getString(1));
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
				line.add(rs.getInt(4));
				line.add(rs.getInt(5));
				line.add(rs.getInt(6));
				line.add(rs.getInt(7));
				line.add(rs.getInt(8));				
				line.add(rs.getInt(9));
				line.add(rs.getInt(10));
				line.add(rs.getInt(11));
				line.add(rs.getInt(12));
				line.add(rs.getBigDecimal(13));
				line.add(rs.getBigDecimal(14));
				line.add(rs.getBigDecimal(15));
				line.add(rs.getBigDecimal(16));
				line.add(rs.getBigDecimal(17));
				line.add(rs.getBigDecimal(18));
				line.add(rs.getBigDecimal(19));
				line.add(rs.getBigDecimal(20));
				line.add(rs.getBigDecimal(21));
				line.add(rs.getBigDecimal(22));
				line.add(rs.getBigDecimal(23));
				line.add(rs.getBigDecimal(24));
				line.add(rs.getBigDecimal(25));
				line.add(rs.getBigDecimal(26));
				line.add(rs.getBigDecimal(27));
				line.add(rs.getBigDecimal(32));
				line.add(rs.getBigDecimal(33));
				//line.add(rs.getBigDecimal(33));

				list.add(line);
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
			rs=null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			try
			{
				if (pstmt != null) {
					pstmt.close ();
					pstmt = null;
				}
				if (rs != null) {
					rs.close ();
					rs = null;
				}
			}
			catch (Exception e)
			{
				pstmt = null;
				rs = null;
			}
		}

		return list;
	}	//	getPromo
	
	public HashMap getterritoryaginglist()
	{
				String sql = "  select  territory_ID, sum(coalesce(p_currentCredit,0)) as p_currentCredit, sum(coalesce(p_overdue30_119,0)) as p_overdue30_119, sum(coalesce(p_overdue120_179,0)) as p_overdue120_179, sum(coalesce(p_overdue_over_1yr,0)) as p_overdue_over_1yr,     " + 
						" sum(coalesce(f_currentCredit,0)) as f_currentCredit, sum(coalesce(f_overdue30_119,0)) as f_overdue30_119, sum(coalesce(f_overdue120_179,0)) as f_overdue120_179, sum(coalesce(f_overdue_over_1yr,0)) as f_overdue_over_1yr, " + 
						" sum(coalesce(c_currentCredit,0)) as c_currentCredit, sum(coalesce(c_overdue30_119,0)) as c_overdue30_119, sum(coalesce(c_overdue120_179,0)) as c_overdue120_179, sum(coalesce(c_overdue_over_1yr,0)) as c_overdue_over_1yr, " +
					    " sum(coalesce(p_currentCredit,0))+sum(coalesce(f_currentCredit,0))+sum(coalesce(c_currentCredit,0)) as agingamt1," + 
						" sum(coalesce(p_overdue30_119,0))+sum(coalesce(f_overdue30_119,0))+sum(coalesce(c_overdue30_119,0)) agingamt2," + 
						" sum(coalesce(p_overdue120_179,0))+sum(coalesce(f_overdue120_179,0))+sum(coalesce(c_overdue120_179,0)) as agingamt3," + 
						" sum(coalesce(p_overdue_over_1yr,0))+sum(coalesce(f_overdue_over_1yr,0))+ sum(coalesce(c_overdue_over_1yr,0)) as agingamt4 " + 
						" from     " + 
						" (SELECT     " + 
						" (select ca.territory_ID from t_customerassignment ca where ca.C_BPartner_ID = (coalesce(poultry.c_bpartner_id, fish.c_bpartner_id)) and ca.datestart <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") order by ca.datestart desc FETCH FIRST 1 ROWS ONLY) as territory_ID,     " + 
						" coalesce(poultry.c_bpartner_id, fish.c_bpartner_id) as c_bpartner_id,     " + 
						" case when coalesce(poultry.currentCredit,0)<=10 then 0 else coalesce(poultry.currentCredit,0) end as p_currentCredit," + 
						" case when coalesce(poultry.overdue30_119,0)<=10 then 0 else coalesce(poultry.overdue30_119,0) end as p_overdue30_119," + 
						" case when coalesce(poultry.overdue120_179,0)<=10 then 0 else coalesce(poultry.overdue120_179,0) end as p_overdue120_179," + 
						" case when coalesce(poultry.overdue_over_1yr,0)<=10 then 0 else coalesce(poultry.overdue_over_1yr,0) end as p_overdue_over_1yr," + 
						" case when coalesce(fish.currentCredit,0)<=10 then 0 else coalesce(fish.currentCredit,0) end as f_currentCredit," + 
						" case when coalesce(fish.overdue30_119,0)<=10 then 0 else coalesce(fish.overdue30_119,0) end as f_overdue30_119," + 
						" case when coalesce(fish.overdue120_179,0)<=10 then 0 else coalesce(fish.overdue120_179,0) end as f_overdue120_179," + 
						" case when coalesce(fish.overdue_over_1yr,0)<=10 then 0 else coalesce(fish.overdue_over_1yr,0) end as f_overdue_over_1yr, " + 
						" case when coalesce(cattle.currentCredit,0)<=10 then 0 else coalesce(cattle.currentCredit,0) end as c_currentCredit," + 
						" case when coalesce(cattle.overdue30_119,0)<=10 then 0 else coalesce(cattle.overdue30_119,0) end as c_overdue30_119," + 
						" case when coalesce(cattle.overdue120_179,0)<=10 then 0 else coalesce(cattle.overdue120_179,0) end as c_overdue120_179," + 
						" case when coalesce(cattle.overdue_over_1yr,0)<=10 then 0 else coalesce(cattle.overdue_over_1yr,0) end as c_overdue_over_1yr   " + 						
						" FROM     " + 
						" (Select	region,salesoffice,terr,bpgroup,c_bpartner_id,bpcode,bpname     " + 
						" ,currentCredit,overdue30_119,overdue120_179,overdue_over_1yr     " + 
						"      " + 
						" From     " + 
						" (Select region,salesoffice,terr,bpgroup,jh.c_bpartner_id,bpcode,bpname     " + 
						" ,case 	when ((((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A))-sum(currentCredit)) < 0     " + 
						" 	then (case when (((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A)) < 0 then sum(currentCredit) else (sum(currentCredit)-(((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A))) end )     " + 
						" 	else 0 end as currentCredit     " + 
						" ,case 	when (((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A)) < 0     " + 
						" 	then (case when ((sum(coalesce(deposit,0))-sum(C))-sum(B)) < 0 then sum(A) else (sum(A)-((sum(coalesce(deposit,0))-sum(C))-sum(B))) end )     " + 
						" 	else 0 end as overdue30_119     " + 
						" ,case 	when ((sum(coalesce(deposit,0))-sum(C))-sum(B)) < 0     " + 
						" 	then (case when (sum(coalesce(deposit,0))-sum(C)) < 0 then sum(B) else (sum(B)-(sum(coalesce(deposit,0))-sum(C))) end)     " + 
						" 	else 0 end as overdue120_179     " + 
						" ,case 	when (sum(coalesce(deposit,0))-sum(C)) < 0 then (sum(C)-sum(coalesce(deposit,0))) else 0 end as overdue_over_1yr     " + 
						"      " + 
						" from     " + 
						" (Select region,salesoffice,terr,bp.c_bpartner_id,bpcode,bpname,bpgroup     " + 
						" ,sum(currentCredit) currentCredit,sum(A) A,sum(B) B,sum(C) C    " + 
						" From     " + 
						" (Select  distinct rg.name as region,so.name as salesOffice,terr.name as terr,terr.C_SalesRegion_ID as territory_ID,bp.C_BPartner_ID     " + 
						" from    t_customerassignment ca     " + 
						" join c_bpartner bp on (bp.c_bpartner_id = ca.c_bpartner_id)     " + 
						" join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)     " + 
						" join C_SalesRegion terr on (terr.C_SalesRegion_ID=ca.territory_id )     " + 
						" left Join T_SalesOfficeAssign soa on (ca.territory_id=soa.territory_ID)     " + 
						" left Join AD_Org so on (so.AD_Org_ID=soa.salesOffice_ID)     " + 
						" left Join C_SalesRegion rg on (rg.C_SalesRegion_ID=soa.C_SalesRegion_ID)     " + 
						" where 	bp.AD_Client_ID=1000000 " + 
						" and lower(bpg.name) like '%agent%' " + 
						" and bp.isActive='Y'  " + 
						" and ca.datestart=(Select max(cs.datestart) from T_CustomerAssignment cs where cs.C_BPartner_ID=ca.C_BPartner_ID   " + 
						" and cs.datestart <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+"))     " + 
						" and ca.datestart <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" order by terr.name     " + 
						" )bp     " + 
						" join     " + 
						" (select main.c_bpartner_id,bpcode,bpname,days,bpgroup     " + 
						" ,case when days >= 90  and days <= 179 then sum(invoice) else 0 end currentCredit     " + 
						" ,case when days > 179 and days <= 269 then sum(invoice) else 0 end A     " + 
						" ,case when days > 269 and days <= 364 then sum(invoice) else 0 end B      " + 
						" ,case when days > 364 then sum(invoice) else 0 end C     " + 
						" from     " + 
						" (     " + 
						" select 	bpcode,name as bpname,dat,c_bpartner_id,inv.a,coalesce(grandtotal,0) invoice     " + 
						" ,cast(extract(day from ((select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")- dat)) as numeric(10,0))  as days     " + 
						" ,bpgroup     " + 
						" from     " + 
						" (select bp.value as bpcode,bp.name as name,bp.c_bpartner_id ,i.c_invoice_id a     " + 
						" ,CASE when charat(dt.docbasetype::character varying, 3)::text = 'C'::text then i.grandtotal*-1 else i.grandtotal END as grandtotal     " + 
						" ,i.dateinvoiced::timestamp as dat,bpg.name as bpgroup     " + 
						"  from	c_invoice i     " + 
						"    	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)     " + 
						" join c_bpartner bp on(i.c_bpartner_id=bp.c_bpartner_id)     " + 
						" join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)     " + 
						" join c_activity act on (act.c_activity_id=i.c_activity_id)     " + 
						" where 	i.AD_Client_ID=1000000 and i.dateinvoiced  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" and act.c_activity_id in(1000004)     " + 
						" and i.isSotrx='Y' and i.docstatus in ('CO','CL')     " + 
						" and charat(dt.docbasetype::character varying, 3)::text != 'C'::text     " + 
						" and lower(bpg.name) like '%agent%'     " + 
						" and bp.isActive='Y'     " + 
						" ) as inv     " + 
						" where ((inv.dat)  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+"))     " + 
						" group by inv.a,inv.c_bpartner_id,inv.grandtotal ,bpname,inv.dat,bpgroup,bpcode     " + 
						" order by inv.a     " + 
						" )main     " + 
						" group by c_bpartner_id,main.bpname,days,bpgroup,bpcode     " + 
						" )h on (bp.c_bpartner_id=h.c_bpartner_id)     " + 
						" group by bp.c_bpartner_id,bpname,region,salesoffice,terr,bpgroup,bpcode     " + 
						" )jh     " + 
						" left join     " + 
						" (     " + 
						" Select sum(coalesce((coalesce(deposit,0)+coalesce(creditmemo,0)+coalesce(cashclosingpay,0)),0)) as deposit     " + 
						" ,case when p.c_bpartner_id is null then (case when c.c_bpartner_id is null then cl.c_bpartner_id else c.c_bpartner_id end) else p.c_bpartner_id end     " + 
						" bpartner_id     " + 
						" from     " + 
						" (select	sum(coalesce((case when pay.isreceipt = 'Y' then pay.payamt else pay.payamt*-1 end),0))  as deposit,p.c_bpartner_id     " + 
						"  from 	c_payment pay     " + 
						" join c_bpartner p on (p.c_bpartner_id=pay.c_bpartner_id)     " + 
						" join c_bp_group bpg on (p.c_bp_group_id=bpg.c_bp_group_id)     " + 
						"  where  pay.ad_client_id=1000000 and pay.dateacct::date <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" and pay.docstatus in ('CO','CL')     " + 
						" and c_activity_id in(1000004)     " + 
						" and lower(bpg.name) like '%agent%'     " + 
						" and p.isActive='Y'     " + 
						"  group by p.c_bpartner_id     " + 
						"  )p     " + 
						" full join     " + 
						" (     " + 
						" select 	c_bpartner_id,sum(coalesce(grandtotal,0)) as creditmemo     " + 
						" from     " + 
						" (select bp.value as bpcode,bp.name as name,bp.c_bpartner_id ,i.c_invoice_id a     " + 
						" ,i.grandtotal as grandtotal     " + 
						" ,i.dateinvoiced::timestamp as dat,bpg.name as bpgroup     " + 
						"  from	c_invoice i     " + 
						"    	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)     " + 
						" join c_bpartner bp on(i.c_bpartner_id=bp.c_bpartner_id)     " + 
						" join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)     " + 
						" join c_activity act on (act.c_activity_id=i.c_activity_id)     " + 
						"      " + 
						" where 	i.AD_Client_ID=1000000 and i.dateinvoiced  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" and act.c_activity_id in(1000004)     " + 
						" and i.isSotrx='Y' and i.docstatus in ('CO','CL')     " + 
						" and charat(dt.docbasetype::character varying, 3)::text = 'C'::text     " + 
						" and lower(bpg.name) like '%agent%'     " + 
						" and bp.isActive='Y'     " + 
						"  )inv     " + 
						" group by c_bpartner_id     " + 
						" )c on (c.c_bpartner_id=p.c_bpartner_id)     " + 
						" full join     " + 
						" (select inv.c_bpartner_id,bp.value     " + 
						"         ,coalesce(sum(cl.amount),0) as cashclosingpay     " + 
						" from     " + 
						" c_cash cs     " + 
						" join c_cashline cl on(cs.c_cash_id = cl.c_cash_id)     " + 
						" join c_invoice inv on(cl.c_invoice_id = inv.c_invoice_id)     " + 
						" join c_bpartner bp on (inv.c_bpartner_id=bp.c_bpartner_id)     " + 
						" join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)     " + 
						"      " + 
						" where	 cs.AD_Client_ID=1000000 and cs.docstatus in('CO','CL') and cl.c_invoice_id is not NULL     " + 
						" and cs.dateacct::date  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" and inv.c_activity_id in(1000004)     " + 
						" and inv.docstatus in ('CO','CL')     " + 
						" and lower(bpg.name) like '%agent%'     " + 
						" and bp.isActive='Y'     " + 
						" group by inv.c_bpartner_id,bp.value     " + 
						" )cl on (cl.c_bpartner_id=p.c_bpartner_id)     " + 
						" group by bpartner_id     " + 
						" ) pa on (pa.bpartner_id=jh.c_bpartner_id)     " + 
						" group by jh.c_bpartner_id,bpname,region,salesoffice,terr,bpgroup,bpcode     " + 
						" )s     " + 
						" order by region,salesOffice,bpgroup,bpcode,bpname)     " + 
						" as poultry     " + 
						" full outer join     " + 
						" (Select	region,salesoffice,terr,bpgroup,c_bpartner_id,bpcode,bpname     " + 
						" ,currentCredit,overdue30_119,overdue120_179,overdue_over_1yr     " + 
						" From     " + 
						" (Select region,salesoffice,terr,bpgroup,jh.c_bpartner_id,bpcode,bpname     " + 
						" ,case 	when ((((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A))-sum(currentCredit)) < 0     " + 
						" 	then (case when (((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A)) < 0 then sum(currentCredit)   " + 
						" 	else (sum(currentCredit)-(((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A))) end )     " + 
						" 	else 0 end as currentCredit     " + 
						" ,case 	when (((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A)) < 0     " + 
						" 	then (case when ((sum(coalesce(deposit,0))-sum(C))-sum(B)) < 0 then sum(A) else (sum(A)-((sum(coalesce(deposit,0))-sum(C))-sum(B))) end )     " + 
						" 	else 0 end as overdue30_119     " + 
						" ,case 	when ((sum(coalesce(deposit,0))-sum(C))-sum(B)) < 0     " + 
						" 	then (case when (sum(coalesce(deposit,0))-sum(C)) < 0 then sum(B) else (sum(B)-(sum(coalesce(deposit,0))-sum(C))) end)     " + 
						" 	else 0 end as overdue120_179     " + 
						" ,case 	when (sum(coalesce(deposit,0))-sum(C)) < 0 then (sum(C)-sum(coalesce(deposit,0))) else 0 end as overdue_over_1yr     " + 
						" from     " + 
						" (     " + 
						" Select region,salesoffice,terr,bp.c_bpartner_id,bpcode,bpname,bpgroup     " + 
						" ,sum(currentCredit) currentCredit,sum(A) A,sum(B) B,sum(C) C " + 
						" From     " + 
						" (     " + 
						" Select  distinct rg.name as region,so.name as salesOffice,terr.name as terr,terr.C_SalesRegion_ID as territory_ID,bp.C_BPartner_ID     " + 
						" from    t_customerassignment ca     " + 
						" join c_bpartner bp on (bp.c_bpartner_id = ca.c_bpartner_id)     " + 
						" join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)     " + 
						" join C_SalesRegion terr on (terr.C_SalesRegion_ID=ca.territory_id)     " + 
						" left Join T_SalesOfficeAssign soa on (ca.territory_id=soa.territory_ID)     " + 
						" left Join AD_Org so on (so.AD_Org_ID=soa.salesOffice_ID)     " + 
						" left Join C_SalesRegion rg on (rg.C_SalesRegion_ID=soa.C_SalesRegion_ID)     " + 
						" where 	bp.AD_Client_ID=1000000 " + 
						" and lower(bpg.name) like '%agent%'     " + 
						" and bp.isActive='Y'  " + 
						" and ca.datestart=(Select max(cs.datestart) from T_CustomerAssignment cs   " + 
						" where cs.C_BPartner_ID=ca.C_BPartner_ID and cs.datestart <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+"))     " + 
						" and ca.datestart <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" order by terr.name     " + 
						" )bp     " + 
						" join     " + 
						" (     " + 
						" select 	main.c_bpartner_id,bpcode,bpname,days,bpgroup     " + 
						" ,case when days >= 90  and days <= 179 then sum(invoice) else 0 end currentCredit     " + 
						" ,case when days > 179 and days <= 269 then sum(invoice) else 0 end A     " + 
						" ,case when days > 269 and days <= 364 then sum(invoice) else 0 end B      " + 
						" ,case when days > 364 then sum(invoice) else 0 end C     " + 
						" from     " + 
						" (     " + 
						" select 	bpcode,name as bpname,dat,c_bpartner_id,inv.a,coalesce(grandtotal,0) invoice     " + 
						" ,cast(extract(day from ((select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")- dat)) as numeric(10,0))  as days     " + 
						" ,bpgroup     " + 
						" from     " + 
						" (select bp.value as bpcode,bp.name as name,bp.c_bpartner_id ,i.c_invoice_id a     " + 
						" ,CASE when charat(dt.docbasetype::character varying, 3)::text = 'C'::text then i.grandtotal*-1 else i.grandtotal END as grandtotal     " + 
						" ,i.dateinvoiced::timestamp as dat,bpg.name as bpgroup     " + 
						"  from	c_invoice i     " + 
						"    	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)     " + 
						" join c_bpartner bp on(i.c_bpartner_id=bp.c_bpartner_id)     " + 
						" join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)     " + 
						" join c_activity act on (act.c_activity_id=i.c_activity_id)     " + 
						" where 	i.AD_Client_ID=1000000 and i.dateinvoiced  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" and act.c_activity_id in(1000010)     " + 
						" and i.isSotrx='Y' and i.docstatus in ('CO','CL')     " + 
						" and charat(dt.docbasetype::character varying, 3)::text != 'C'::text     " + 
						" and lower(bpg.name) like '%agent%'     " + 
						" and bp.isActive='Y'     " + 
						" ) as inv     " + 
						" where ((inv.dat)  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+"))     " + 
						" group by inv.a,inv.c_bpartner_id,inv.grandtotal ,bpname,inv.dat,bpgroup,bpcode     " + 
						" order by inv.a     " + 
						" )main     " + 
						" group by c_bpartner_id,main.bpname,days,bpgroup,bpcode     " + 
						" )h on (bp.c_bpartner_id=h.c_bpartner_id)     " + 
						" group by bp.c_bpartner_id,bpname,region,salesoffice,terr,bpgroup,bpcode     " + 
						" )jh     " + 
						" left join     " + 
						" (     " + 
						" Select sum(coalesce((coalesce(deposit,0)+coalesce(creditmemo,0)+coalesce(cashclosingpay,0)),0)) as deposit     " + 
						" ,case when p.c_bpartner_id is null then (case when c.c_bpartner_id is null then cl.c_bpartner_id else c.c_bpartner_id end) else p.c_bpartner_id end     " + 
						" bpartner_id     " + 
						" from     " + 
						" (select	sum(coalesce((case when pay.isreceipt = 'Y' then pay.payamt else pay.payamt*-1 end),0))  as deposit,p.c_bpartner_id     " + 
						"  from 	c_payment pay     " + 
						" join c_bpartner p on (p.c_bpartner_id=pay.c_bpartner_id)     " + 
						" join c_bp_group bpg on (p.c_bp_group_id=bpg.c_bp_group_id)     " + 
						"  where  pay.ad_client_id=1000000 and pay.dateacct::date <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" and pay.docstatus in ('CO','CL')     " + 
						" and c_activity_id in(1000010)     " + 
						" and lower(bpg.name) like '%agent%'     " + 
						" and p.isActive='Y'     " + 
						"  group by p.c_bpartner_id     " + 
						"  )p     " + 
						" full join     " + 
						" (     " + 
						" select c_bpartner_id,sum(coalesce(grandtotal,0)) as creditmemo     " + 
						" from     " + 
						" (select bp.value as bpcode,bp.name as name,bp.c_bpartner_id ,i.c_invoice_id a     " + 
						" ,i.grandtotal as grandtotal     " + 
						" ,i.dateinvoiced::timestamp as dat,bpg.name as bpgroup     " + 
						"  from	c_invoice i     " + 
						"    	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)     " + 
						" join c_bpartner bp on(i.c_bpartner_id=bp.c_bpartner_id)     " + 
						" join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)     " + 
						" join c_activity act on (act.c_activity_id=i.c_activity_id)     " + 
						" where 	i.AD_Client_ID=1000000 and i.dateinvoiced  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" and act.c_activity_id in(1000010)     " + 
						" and i.isSotrx='Y' and i.docstatus in ('CO','CL')     " + 
						" and charat(dt.docbasetype::character varying, 3)::text = 'C'::text     " + 
						" and lower(bpg.name) like '%agent%'     " + 
						" and bp.isActive='Y'     " + 
						"  )inv     " + 
						" group by c_bpartner_id     " + 
						" )c on (c.c_bpartner_id=p.c_bpartner_id)     " + 
						" full join     " + 
						" (select inv.c_bpartner_id,bp.value     " + 
						"         ,coalesce(sum(cl.amount),0) as cashclosingpay     " + 
						" from     " + 
						" c_cash cs     " + 
						" join c_cashline cl on(cs.c_cash_id = cl.c_cash_id)     " + 
						" join c_invoice inv on(cl.c_invoice_id = inv.c_invoice_id)     " + 
						" join c_bpartner bp on (inv.c_bpartner_id=bp.c_bpartner_id)     " + 
						" join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)     " + 
						"      " + 
						" where	 cs.AD_Client_ID=1000000 and cs.docstatus in('CO','CL') and cl.c_invoice_id is not NULL     " + 
						" and cs.dateacct::date  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")     " + 
						" and inv.c_activity_id in(1000010)     " + 
						" and inv.docstatus in ('CO','CL')     " + 
						" and lower(bpg.name) like '%agent%'     " + 
						" and bp.isActive='Y'     " + 
						" group by inv.c_bpartner_id,bp.value     " + 
						" )cl on (cl.c_bpartner_id=p.c_bpartner_id)     " + 
						" group by bpartner_id     " + 
						" ) pa on (pa.bpartner_id=jh.c_bpartner_id)     " + 
						" group by jh.c_bpartner_id,bpname,region,salesoffice,terr,bpgroup,bpcode     " + 
						" )s     " + 
						" order by region,salesOffice,bpgroup,bpcode,bpname)     " + 
						" as fish on(poultry.c_bpartner_id = fish.c_bpartner_id) " + 
						" full outer join  " + 
						" ( " + 
						" Select	region,salesoffice,terr,bpgroup,c_bpartner_id,bpcode,bpname " + 
						"	,currentCredit,overdue30_119,overdue120_179,overdue_over_1yr " + 
						" " + 
						"From " + 
						" " + 
						"(Select region,salesoffice,terr,bpgroup,jh.c_bpartner_id,bpcode,bpname " + 
						"	 ,case 	when ((((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A))-sum(currentCredit)) < 0      " + 
						"	 	then (case when (((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A)) < 0 then sum(currentCredit) else (sum(currentCredit)-(((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A))) end )      " + 
						"	 	else 0 end as currentCredit      " + 
						"	 ,case 	when (((sum(coalesce(deposit,0))-sum(C))-sum(B))-sum(A)) < 0      " + 
						"	 	then (case when ((sum(coalesce(deposit,0))-sum(C))-sum(B)) < 0 then sum(A) else (sum(A)-((sum(coalesce(deposit,0))-sum(C))-sum(B))) end )      " + 
						"	 	else 0 end as overdue30_119      " + 
						"	 ,case 	when ((sum(coalesce(deposit,0))-sum(C))-sum(B)) < 0      " + 
						"	 	then (case when (sum(coalesce(deposit,0))-sum(C)) < 0 then sum(B) else (sum(B)-(sum(coalesce(deposit,0))-sum(C))) end)      " + 
						"	 	else 0 end as overdue120_179      " + 
						"	 ,case 	when (sum(coalesce(deposit,0))-sum(C)) < 0 then (sum(C)-sum(coalesce(deposit,0))) else 0 end as overdue_over_1yr   " + 
						" " + 
						"from " + 
						"( " + 
						"Select region,salesoffice,terr,bp.c_bpartner_id,bpcode,bpname,bpgroup " + 
						"	,sum(currentCredit) currentCredit,sum(A) A,sum(B) B,sum(C) C " + 
						"From " + 
						"( " + 
						"Select  distinct rg.name as region,so.name as salesOffice,terr.name as terr,terr.C_SalesRegion_ID as territory_ID,bp.C_BPartner_ID " + 
						" " + 
						"from    t_customerassignment ca " + 
						"	join c_bpartner bp on (bp.c_bpartner_id = ca.c_bpartner_id) " + 
						"	join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id) " + 
						"	join C_SalesRegion terr on (terr.C_SalesRegion_ID=ca.territory_id) " + 
						"	left Join T_SalesOfficeAssign soa on (ca.territory_id=soa.territory_ID) " + 
						"	left Join AD_Org so on (so.AD_Org_ID=soa.salesOffice_ID) " + 
						"	left Join C_SalesRegion rg on (rg.C_SalesRegion_ID=soa.C_SalesRegion_ID) " + 
						" " + 
						" " + 
						"where 	bp.AD_Client_ID=1000000 " + 
						"	and lower(bpg.name) like '%agent%' " + 
						"	and bp.isActive='Y'  " + 
						"	and ca.datestart=(Select max(cs.datestart)  " + 
						"	from T_CustomerAssignment cs where cs.C_BPartner_ID=ca.C_BPartner_ID  " + 
						"	and cs.datestart <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")) " + 
						"	and ca.datestart <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") " + 
						" " + 
						"order by terr.name " + 
						")bp " + 
						"join " + 
						"( " + 
						"select 	main.c_bpartner_id,bpcode,bpname,days,bpgroup " + 
						"	 ,case when days >= 90  and days <= 179 then sum(invoice) else 0 end currentCredit      " + 
						"	 ,case when days > 179 and days <= 269 then sum(invoice) else 0 end A      " + 
						"	 ,case when days > 269 and days <= 364 then sum(invoice) else 0 end B       " + 
						"	 ,case when days > 364 then sum(invoice) else 0 end C    " + 
						" " + 
						"from " + 
						"( " + 
						"select 	bpcode,name as bpname,dat,c_bpartner_id,inv.a,coalesce(grandtotal,0) invoice " + 
						"	,cast(extract(day from ((select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")- dat)) as numeric(10,0))  as days " + 
						"	,bpgroup " + 
						"from " + 
						"(select bp.value as bpcode,bp.name as name,bp.c_bpartner_id ,i.c_invoice_id a " + 
						"	,CASE when charat(dt.docbasetype::character varying, 3)::text = 'C'::text then i.grandtotal*-1 else i.grandtotal END as grandtotal " + 
						"	,i.dateinvoiced::timestamp as dat,bpg.name as bpgroup " + 
						" " + 
						" from	c_invoice i " + 
						"   	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id) " + 
						"	join c_bpartner bp on(i.c_bpartner_id=bp.c_bpartner_id) " + 
						"	join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id) " + 
						"	join c_activity act on (act.c_activity_id=i.c_activity_id) " + 
						" " + 
						"where 	i.AD_Client_ID=1000000 and i.dateinvoiced  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") " + 
						"	and act.c_activity_id in(1000035) " + 
						"	and i.isSotrx='Y' and i.docstatus in ('CO','CL') " + 
						"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text " + 
						"	and lower(bpg.name) like '%agent%' " + 
						"	and bp.isActive='Y' " + 
						" " + 
						") as inv " + 
						" " + 
						"where ((inv.dat)  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+")) " + 
						"group by inv.a,inv.c_bpartner_id,inv.grandtotal ,bpname,inv.dat,bpgroup,bpcode " + 
						"order by inv.a " + 
						")main " + 
						"group by c_bpartner_id,main.bpname,days,bpgroup,bpcode " + 
						")h on (bp.c_bpartner_id=h.c_bpartner_id) " + 
						"group by bp.c_bpartner_id,bpname,region,salesoffice,terr,bpgroup,bpcode " + 
						" " + 
						")jh " + 
						"left join " + 
						"( " + 
						"Select sum(coalesce((coalesce(deposit,0)+coalesce(creditmemo,0)+coalesce(cashclosingpay,0)),0)) as deposit " + 
						"	,case when p.c_bpartner_id is null then (case when c.c_bpartner_id is null then cl.c_bpartner_id else c.c_bpartner_id end) else p.c_bpartner_id end " + 
						"	bpartner_id " + 
						"from " + 
						" " + 
						"(select	sum(coalesce((case when pay.isreceipt = 'Y' then pay.payamt else pay.payamt*-1 end),0))  as deposit,p.c_bpartner_id " + 
						" " + 
						" from 	c_payment pay " + 
						"	join c_bpartner p on (p.c_bpartner_id=pay.c_bpartner_id) " + 
						"	join c_bp_group bpg on (p.c_bp_group_id=bpg.c_bp_group_id) " + 
						" " + 
						" where  pay.ad_client_id=1000000 and pay.dateacct::date <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") " + 
						"	and pay.docstatus in ('CO','CL') " + 
						"	and c_activity_id in(1000035) " + 
						"	and lower(bpg.name) like '%agent%' " + 
						"	and p.isActive='Y' " + 
						" " + 
						" group by p.c_bpartner_id " + 
						" )p " + 
						"full join " + 
						"( " + 
						"select 	c_bpartner_id,sum(coalesce(grandtotal,0)) as creditmemo " + 
						"from " + 
						"(select bp.value as bpcode,bp.name as name,bp.c_bpartner_id ,i.c_invoice_id a " + 
						"	,i.grandtotal as grandtotal " + 
						"	,i.dateinvoiced::timestamp as dat,bpg.name as bpgroup " + 
						" from	c_invoice i " + 
						"   	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id) " + 
						"	join c_bpartner bp on(i.c_bpartner_id=bp.c_bpartner_id) " + 
						"	join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id) " + 
						"	join c_activity act on (act.c_activity_id=i.c_activity_id) " + 
						" " + 
						"where 	i.AD_Client_ID=1000000 and i.dateinvoiced  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") " + 
						"	and act.c_activity_id in(1000035) " + 
						"	and i.isSotrx='Y' and i.docstatus in ('CO','CL') " + 
						"	and charat(dt.docbasetype::character varying, 3)::text = 'C'::text " + 
						"	and lower(bpg.name) like '%agent%' " + 
						"	and bp.isActive='Y' " + 
						" )inv " + 
						"group by c_bpartner_id " + 
						")c on (c.c_bpartner_id=p.c_bpartner_id) " + 
						"full join " + 
						"(select inv.c_bpartner_id,bp.value " + 
						"        ,coalesce(sum(cl.amount),0) as cashclosingpay " + 
						"from " + 
						"	c_cash cs " + 
						"	join c_cashline cl on(cs.c_cash_id = cl.c_cash_id) " + 
						"	join c_invoice inv on(cl.c_invoice_id = inv.c_invoice_id) " + 
						"	join c_bpartner bp on (inv.c_bpartner_id=bp.c_bpartner_id) " + 
						"	join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id) " + 
						" " + 
						"where	 cs.AD_Client_ID=1000000 and cs.docstatus in('CO','CL') and cl.c_invoice_id is not NULL " + 
						"	and cs.dateacct::date  <= (select enddate::date from c_period where c_period_id = "+p_C_Period_ID+") " + 
						"	and inv.c_activity_id in(1000035) " + 
						"	and inv.docstatus in ('CO','CL') " + 
						"	and lower(bpg.name) like '%agent%' " + 
						"	and bp.isActive='Y' " + 
						" " + 
						"group by inv.c_bpartner_id,bp.value " + 
						")cl on (cl.c_bpartner_id=p.c_bpartner_id) " + 
						"group by bpartner_id " + 
						") pa on (pa.bpartner_id=jh.c_bpartner_id) " + 
						" " + 
						"group by jh.c_bpartner_id,bpname,region,salesoffice,terr,bpgroup,bpcode " + 
						")s " + 
						"order by region,salesOffice,bpgroup,bpcode,bpname " + 
						" ) as cattle on (cattle.c_bpartner_id = poultry.c_bpartner_id) " + 
						" ) as main  where coalesce(territory_ID,0)>0 " + 
						" group by territory_ID   ";
		
		PreparedStatement pstmt = null;
		ResultSet rs=null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			System.out.println(sql);
			rs = pstmt.executeQuery ();

 			while (rs.next ()) {
				Vector line = new Vector();
				Territory_ID =  rs.getInt(1);
				System.out.println(Territory_ID);
				BigDecimal poverdue90_179 = rs.getBigDecimal(2);
				BigDecimal poverdue180_269 = rs.getBigDecimal(3);
				BigDecimal poverdue270_364 = rs.getBigDecimal(4);
				BigDecimal poverdue365 = rs.getBigDecimal(5);
				BigDecimal foverdue90_179 = rs.getBigDecimal(6);
				BigDecimal foverdue180_269 = rs.getBigDecimal(7);
				BigDecimal foverdue270_364 = rs.getBigDecimal(8);
				BigDecimal foverdue365 = rs.getBigDecimal(9);
				BigDecimal coverdue90_179 = rs.getBigDecimal(10);
				BigDecimal coverdue180_269 = rs.getBigDecimal(11);
				BigDecimal coverdue270_364 = rs.getBigDecimal(12);
				BigDecimal coverdue365 = rs.getBigDecimal(13);
				BigDecimal totagingamt1 = rs.getBigDecimal(14);
				BigDecimal totagingamt2 = rs.getBigDecimal(15);
				BigDecimal totagingamt3 = rs.getBigDecimal(16);
				BigDecimal totagingamt4 = rs.getBigDecimal(17);
			    int a = 0;
			    int b = 0;
			    int c = 0;
			    if (poverdue365.compareTo(Env.ZERO)==1) {
			    	a=4;
			    }
			    else if (poverdue270_364.compareTo(Env.ZERO)==1){
			    	a =3;
			    }
			    else if (poverdue180_269.compareTo(Env.ZERO)==1) {
			    	a=2;
			    }
			    else if (poverdue90_179.compareTo(Env.ZERO)==1 ){
			    	a=1;
			    }
			    
			    if (foverdue365.compareTo(Env.ZERO)==1) {
			    	b=4;
			    }
			    else if (foverdue270_364.compareTo(Env.ZERO)==1){
			    	b =3;
			    }
			    else if (foverdue180_269.compareTo(Env.ZERO)==1) {
			    	b=2;
			    }
			    else if (foverdue90_179.compareTo(Env.ZERO)==1 ){
			    	b=1;
			    }
			    
			    if (coverdue365.compareTo(Env.ZERO)==1) {
			    	c=4;
			    }
			    else if (coverdue270_364.compareTo(Env.ZERO)==1){
			    	c =3;
			    }
			    else if (coverdue180_269.compareTo(Env.ZERO)==1) {
			    	c=2;
			    }
			    else if (coverdue90_179.compareTo(Env.ZERO)==1 ){
			    	c=1;
			    }

			    line.add(a);
			    line.add(b);
			    line.add(c);
			    line.add(totagingamt1);
			    line.add(totagingamt2);
			    line.add(totagingamt3);
			    line.add(totagingamt4);
			    line.add(poverdue90_179);
			    line.add(poverdue180_269);
			    line.add(poverdue270_364);
			    line.add(poverdue365);
			    line.add(foverdue90_179);
			    line.add(foverdue180_269);
			    line.add(foverdue270_364);
			    line.add(foverdue365);
//			    line.add(coverdue90_179);
//			    line.add(coverdue180_269);
//			    line.add(coverdue270_364);
//			    line.add(coverdue365);
			    
			    DeductionMap.put(Territory_ID,line);			    
			} 			
			rs.close ();
			pstmt.close ();
			pstmt = null;
			rs=null;
			
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			try
			{
				if (pstmt != null) {
					pstmt.close ();
					pstmt = null;
				}
				if (rs != null) {
					rs.close ();
					rs = null;
				}
			}
			catch (Exception e)
			{
				pstmt = null;
				rs = null;
			}
		}

		return DeductionMap;
	}	//	getPromo

	//==============Added by Shusmita For Keeping Incentive Calculation Policy Before 2022 just for back up
	
	private BigDecimal IncentivecalcBefore2022 (int terroff_id,BigDecimal Layertarget,BigDecimal BTarget,BigDecimal ftarget,BigDecimal CattleTarget,BigDecimal totaltarget,
			BigDecimal layerlift,BigDecimal blift,BigDecimal flift,BigDecimal Cattlelift,BigDecimal totallift,BigDecimal gross,String type) {
			BigDecimal bachv = Env.ZERO;
			BigDecimal lachv = Env.ZERO;
			BigDecimal fachv = Env.ZERO;
			BigDecimal tachv = Env.ZERO;
			BigDecimal cachv = Env.ZERO;
			BigDecimal incentive = Env.ZERO;
			if (BTarget.compareTo(Env.ZERO)==1 && blift.compareTo(Env.ZERO)==1) {
				 bachv = blift.divide(BTarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
			}
			else if(BTarget.compareTo(Env.ZERO)==0 && blift.compareTo(Env.ZERO)==1) {
				bachv = new BigDecimal(100);
			}
			if (Layertarget.compareTo(Env.ZERO)==1 && layerlift.compareTo(Env.ZERO)==1) {
				 lachv = layerlift.divide(Layertarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
			}
			else if(Layertarget.compareTo(Env.ZERO)==0 && layerlift.compareTo(Env.ZERO)==1) {
				 lachv = new BigDecimal(100);
			}
			if (ftarget.compareTo(Env.ZERO)==1 && flift.compareTo(Env.ZERO)==1) {
				 fachv = flift.divide(ftarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
			}
			if (ftarget.compareTo(Env.ZERO)==0 && flift.compareTo(Env.ZERO)==1) {
				 fachv = new BigDecimal(100);
			}
			if (CattleTarget.compareTo(Env.ZERO)==1 && Cattlelift.compareTo(Env.ZERO)==1) {
				 cachv = Cattlelift.divide(CattleTarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
			}
			if (totaltarget.compareTo(Env.ZERO)==1 && totallift.compareTo(Env.ZERO)==1) {
				 tachv = totallift.divide(totaltarget,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
			}
			
			//===Changed From 49 to 49.50 on 2022-03-01 by Shusmita
			if((type == "TerrOff" ||type == "RSMOff" ||type=="SMOff") && 
			   (BTarget.compareTo(Env.ZERO)==1 && bachv.compareTo(new BigDecimal(49.50))>=0) &&
			   (Layertarget.compareTo(Env.ZERO)==1 && lachv.compareTo(new BigDecimal(49.50))>=0) &&
			   (ftarget.compareTo(Env.ZERO)==1 && fachv.compareTo(new BigDecimal(49.50))>=0) 
			  // && (CattleTarget.compareTo(Env.ZERO)==1 && cachv.compareTo(new BigDecimal(49.50))>=0) //===Added on 2022-03-01 by Shusmita
			) 
			{
				if(tachv.compareTo(new BigDecimal(95))>=0) {
					if(tachv.compareTo(new BigDecimal(95))>=0 && tachv.compareTo(new BigDecimal(100))<1) {
						incentive = gross.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(100))>=0 && tachv.compareTo(new BigDecimal(105))<1) {
						incentive = gross.multiply(new BigDecimal(15)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(105))>=0 && tachv.compareTo(new BigDecimal(110))<1) {
						incentive = gross.multiply(new BigDecimal(20)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(110))>=0 && tachv.compareTo(new BigDecimal(115))<1) {
						incentive = gross.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(115))>=0 && tachv.compareTo(new BigDecimal(120))<1) {
						incentive = gross.multiply(new BigDecimal(30)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(120))>=0 && tachv.compareTo(new BigDecimal(125))<1) {
						incentive = gross.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(125))>=0 && tachv.compareTo(new BigDecimal(130))<1) {
						incentive = gross.multiply(new BigDecimal(40)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(130))>=0 && tachv.compareTo(new BigDecimal(135))<1) {
						incentive = gross.multiply(new BigDecimal(45)).divide(new BigDecimal(100));
					}
					else if(tachv.compareTo(new BigDecimal(135))>=0) {
						incentive = gross.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
					}
					
				}
			}
			else if((type == "LayerCSO" ||type=="SMLayerOff") && 
					(Layertarget.compareTo(Env.ZERO)==1 && lachv.compareTo(new BigDecimal(50))==1)) {
					if(tachv.compareTo(new BigDecimal(95))>=0) {
							if(tachv.compareTo(new BigDecimal(95))>=0 && tachv.compareTo(new BigDecimal(100))<1) {
								incentive = gross.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(100))>=0 && tachv.compareTo(new BigDecimal(105))<1) {
								incentive = gross.multiply(new BigDecimal(15)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(105))>=0 && tachv.compareTo(new BigDecimal(110))<1) {
								incentive = gross.multiply(new BigDecimal(20)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(110))>=0 && tachv.compareTo(new BigDecimal(115))<1) {
								incentive = gross.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(115))>=0 && tachv.compareTo(new BigDecimal(120))<1) {
								incentive = gross.multiply(new BigDecimal(30)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(120))>=0 && tachv.compareTo(new BigDecimal(125))<1) {
								incentive = gross.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(125))>=0 && tachv.compareTo(new BigDecimal(130))<1) {
								incentive = gross.multiply(new BigDecimal(40)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(130))>=0 && tachv.compareTo(new BigDecimal(135))<1) {
								incentive = gross.multiply(new BigDecimal(45)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(135))>=0) {
								incentive = gross.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
							}
							
						}
					}
			else if((type == "FishCSO" ||type == "SMFishOff" ) && 
					(ftarget.compareTo(Env.ZERO)==1 && fachv.compareTo(new BigDecimal(50))==1)) {
					if(tachv.compareTo(new BigDecimal(95))>=0) {
							if(tachv.compareTo(new BigDecimal(95))>=0 && tachv.compareTo(new BigDecimal(100))<1) {
								incentive = gross.multiply(new BigDecimal(10)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(100))>=0 && tachv.compareTo(new BigDecimal(105))<1) {
								incentive = gross.multiply(new BigDecimal(15)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(105))>=0 && tachv.compareTo(new BigDecimal(110))<1) {
								incentive = gross.multiply(new BigDecimal(20)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(110))>=0 && tachv.compareTo(new BigDecimal(115))<1) {
								incentive = gross.multiply(new BigDecimal(25)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(115))>=0 && tachv.compareTo(new BigDecimal(120))<1) {
								incentive = gross.multiply(new BigDecimal(30)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(120))>=0 && tachv.compareTo(new BigDecimal(125))<1) {
								incentive = gross.multiply(new BigDecimal(35)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(125))>=0 && tachv.compareTo(new BigDecimal(130))<1) {
								incentive = gross.multiply(new BigDecimal(40)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(130))>=0 && tachv.compareTo(new BigDecimal(135))<1) {
								incentive = gross.multiply(new BigDecimal(45)).divide(new BigDecimal(100));
							}
							else if(tachv.compareTo(new BigDecimal(135))>=0) {
								incentive = gross.multiply(new BigDecimal(50)).divide(new BigDecimal(100));
							}
							
						}
					}
			
			return incentive;	
		}
	
}
