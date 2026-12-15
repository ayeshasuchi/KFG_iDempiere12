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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;
import org.compiere.model.MBPartner;
import org.compiere.model.MOrg;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.sysnova.model.X_T_FeedComProvProdOrg;
import org.sysnova.model.X_T_FeedComProvision;
import org.sysnova.model.X_T_FeedComProvisionLine;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  Calculate monthly feed commission for dealer
 *
 *	@author Shusmita Nahid
 *	
 */
public class MonthlyFeedCommission extends SvrProcess
{
	private int		p_C_Period_ID = 0;	
	private int 	p_C_BPartner_ID = 0;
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
			else if (name.equals("C_BPartner_ID"))
				p_C_BPartner_ID = ((BigDecimal)para[i].getParameter()).intValue();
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
		if(isExistData()) {
			return "@Error@ Data for selected parameters already exists. Please try another period";
		}
		//=========Commission based on sales volume and sales growth
		ArrayList comList=getBP_AnnualCommission();
		if(comList != null && comList.size() > 0) {
			for(int i=0;i<comList.size() && (!msg.contains("@Error@"));i++) {
				Vector cline=(Vector) comList.get(i);
				int bp_ID=(Integer)cline.get(0);
				BigDecimal currentQty=(BigDecimal)cline.get(1);
				BigDecimal totalSales=(BigDecimal)cline.get(2);
				BigDecimal com_percent=(BigDecimal)cline.get(3);
				BigDecimal salesVolume_comAmt=(BigDecimal)cline.get(4);

				if(salesVolume_comAmt.compareTo(Env.ZERO) > 0) {
					int feedCom_ID=addCommission(bp_ID, "MonthlySalesVolume", "MonthlyCommissionActual", salesVolume_comAmt,com_percent,currentQty,totalSales);

					if(feedCom_ID<=0) {
						MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
						msg="@Error@ Could not save sales volume commission for BP :"+bp.getValue()+"-"+bp.getName();
					}
					else {
						ArrayList orgActivityWiseSales_list = getOrgActivityWiseSales(bp_ID);
						
						if(orgActivityWiseSales_list != null && orgActivityWiseSales_list.size() > 0) {
							for(int j=0;j<orgActivityWiseSales_list.size() && (!msg.contains("@Error@"));j++) {
								Vector orgline=(Vector) orgActivityWiseSales_list.get(j);
								int org_ID=(Integer)orgline.get(0);
								int activity_ID=(Integer)orgline.get(1);
								BigDecimal qty=(BigDecimal)orgline.get(2);
								BigDecimal salesAmt=(BigDecimal)orgline.get(3);
								int notListedOrg_ID=(Integer)orgline.get(4);
								
								/*if(notListedOrg_ID > 0) {
									MOrg org = new MOrg(Env.getCtx(),notListedOrg_ID,get_TrxName());
									MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
									msg="@Error@ No parent org found for "+org.getName()+" of BP :"+bp.getValue()+"-"+bp.getName();
								}
								
								if(org_ID <= 0) {									
									MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
									msg="@Error@ No parent org found for BP :"+bp.getValue()+"-"+bp.getName();
								}*/
																
								//BigDecimal comAmt=(salesVolume_comAmt.multiply(qty)).divide(currentQty,2,BigDecimal.ROUND_HALF_UP);
								BigDecimal comAmt=(salesVolume_comAmt.multiply(salesAmt)).divide(totalSales,2,BigDecimal.ROUND_HALF_UP);

								X_T_FeedComProvisionLine cml=new X_T_FeedComProvisionLine(Env.getCtx(), 0, get_TrxName());
								
								cml.setT_FeedComProvision_ID(feedCom_ID);
								cml.setAD_OrgTrx_ID(org_ID);
								cml.setC_Activity_ID(activity_ID);
								cml.setCommissionAmt(comAmt);
								cml.setAmount(salesAmt);
								cml.setQty(qty);
								
								if(!cml.save()) {
									MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
									msg="@Error@ Could not save sales volume commission line for BP :"+bp.getValue()+"-"+bp.getName();
								}
								
								//======Added by Shusmita on 2023-06-12 for Feed Distribution
								
								MOrg org = new MOrg(Env.getCtx(),org_ID,get_TrxName());
								if(org.getName().contains("Feed Distribution")) { //==
									ArrayList porgActivityWiseSales_list = getProdOrgActivityWiseSales(bp_ID,org_ID,activity_ID);
									if(porgActivityWiseSales_list != null && porgActivityWiseSales_list.size() > 0) {
										for(int k=0;k<porgActivityWiseSales_list.size() && (!msg.contains("@Error@"));k++) {
											Vector porgline=(Vector) porgActivityWiseSales_list.get(k);
											int prodOrg_ID=(Integer)porgline.get(0);
											int pactivity_ID=(Integer)porgline.get(1);
											BigDecimal pqty=(BigDecimal)porgline.get(2);
											BigDecimal psalesAmt=(BigDecimal)porgline.get(3);
											//int prodOrg_ID=(Integer)porgline.get(4);
											MOrg porg = new MOrg(Env.getCtx(),prodOrg_ID,get_TrxName());
											BigDecimal pcomAmt=(comAmt.multiply(psalesAmt)).divide(salesAmt,2,BigDecimal.ROUND_HALF_UP);

											X_T_FeedComProvProdOrg pcml=new X_T_FeedComProvProdOrg(Env.getCtx(), 0, get_TrxName());
											
											pcml.setT_FeedComProvisionLine_ID(cml.getT_FeedComProvisionLine_ID());
											pcml.setAD_OrgTrx_ID(prodOrg_ID);
											pcml.setC_Activity_ID(pactivity_ID);
											pcml.setCommissionAmt(pcomAmt);
											pcml.setAmount(psalesAmt);
											pcml.setAD_Org_ID(org_ID);
											pcml.setQty(pqty);
											
											if(!pcml.save()) {
												MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
												msg="@Error@ Could not save commission line of prod org. "
														+ "</br> Org : "+org.getName()
														+ "</br> Prod Org : "+porg.getName()
														+ " </br> BP :"+bp.getValue()+"-"+bp.getName();
											}
										}
									}
								}																	
							}
						}
					}
					
				}

			}
		}
		else {
			return  "No Data Found To Calculate Monthly Feed Commission." ;
		}
		//====End 
		
		//copyDetailsFrom ();
		
		if(msg.contains("@Error@")){
			//String msg1="@Error@";	
			addLog (msg);
			return "@Error@";
		}
		//
		return  "Monthly Feed Commission is calculated." ;
	}	//	doIt
	
	private boolean isExistData() {
		
		boolean isExist=false;
		String extra_cond="";
		if(p_C_BPartner_ID > 0) {
			extra_cond =extra_cond+ " and c_bpartner_id="+p_C_BPartner_ID;
		}
		
		String sql = "select distinct C_Period_ID from T_FeedComProvision "
				+ " where provision_type='MonthlyCommissionActual' "
				+ " and C_Period_ID = "+p_C_Period_ID
				+extra_cond;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				isExist=true;			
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
		
		return isExist;
	}
	
	private int addCommission(int bp_ID,String comType,String provType,BigDecimal comAmt, BigDecimal comPercent,BigDecimal currentQty,BigDecimal salesVolume) {
		boolean isCommit=true;
		int id=0;
		
		X_T_FeedComProvision cm=new X_T_FeedComProvision(Env.getCtx(), 0, get_TrxName());
		
		cm.setC_BPartner_ID(bp_ID);
		cm.setcommisionType(comType);
		cm.setprovision_type(provType);
		cm.setCommissionAmt(comAmt);
		cm.setcomPercent(comPercent);
		cm.setSalesVolume(salesVolume);
		cm.setCurrentQty(currentQty);
		cm.setC_Period_ID(p_C_Period_ID);
		
		if(!cm.save()) {
			isCommit=false;
		}
		else {
			id=cm.getT_FeedComProvision_ID();
		}
		
		return id; //isCommit;
	}
	
	private ArrayList getBP_AnnualCommission() {
		ArrayList comList = new ArrayList();
		String extra_cond="";
		
		if(p_C_BPartner_ID > 0) {
			extra_cond =extra_cond+ " and bp.c_bpartner_id="+p_C_BPartner_ID;
		}
		
	
		String sql="Select 	bpartner_id,currentQty,totalSales\n" + 
		
				//=====Blocked By Shusmita on 2026-05-03 for new policy
				/*
				"	,case 	when round(currentQty,0) >= 0 and round(currentQty,0) < 10 then 1.25 \n" + 
				"		when round(currentQty,0) >= 10 and round(currentQty,0) < 20 then 1.35\n" + 
				"		when round(currentQty,0) >= 20 and round(currentQty,0) < 30 then 1.45\n" + 
				"		when round(currentQty,0) >= 30 and round(currentQty,0) < 40 then 1.55\n" + 
				"		when round(currentQty,0) >= 40 and round(currentQty,0) < 50 then 1.65\n" + 
				"		when round(currentQty,0) >= 50 and round(currentQty,0) < 60 then 1.75\n" + 
				"		when round(currentQty,0) >= 60 and round(currentQty,0) < 80 then 1.85\n" + 
				"		when round(currentQty,0) >= 80 and round(currentQty,0) < 100 then 1.95\n" + 
				"		when round(currentQty,0) >= 100 and round(currentQty,0) < 150 then 2.00   \n" + 
				"		when round(currentQty,0) >= 150 and round(currentQty,0) < 200 then 2.10 \n" + 
				"		when round(currentQty,0) >= 200 and round(currentQty,0) < 250 then 2.15 \n" + 
				"		when round(currentQty,0) >= 250 and round(currentQty,0) < 300 then 2.20\n" + 
				"		when round(currentQty,0) >= 300 and round(currentQty,0) < 400 then 2.25  \n" + 
				"		when round(currentQty,0) >= 400 and round(currentQty,0) < 500 then 2.35 \n" + 
				"		when round(currentQty,0) >= 500 then 2.20 end as com_percent \n" + 
				"				 \n" + 
				"	,case 	when round(currentQty,0) >= 0 and round(currentQty,0) < 10 then (1.25* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 10 and round(currentQty,0) < 20 then (1.35* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 20 and round(currentQty,0) < 30 then (1.45* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 30 and round(currentQty,0) < 40 then (1.55* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 40 and round(currentQty,0) < 50 then (1.65* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 50 and round(currentQty,0) < 60 then (1.75* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 60 and round(currentQty,0) < 80 then (1.85* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 80 and round(currentQty,0) < 100 then (1.95* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 100 and round(currentQty,0) < 150 then (2* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 150 and round(currentQty,0) < 200 then (2.10* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 200 and round(currentQty,0) < 250 then (2.15* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 250 and round(currentQty,0) < 300 then (2.20* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 300 and round(currentQty,0) < 400 then (2.25* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 400 and round(currentQty,0) < 500 then (2.30* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 500 then (2.35* totalSales)/100 end as com_salesVolume  \n" + */
				
				//=====Added by Shusmita on 2026-05-03 for 2026 new policy
				
				"	,case 	when round(currentQty,0) >= 1 and round(currentQty,0) < 10 then 1.30 \n" + 
				"		when round(currentQty,0) >= 10 and round(currentQty,0) < 20 then 1.40\n" + 
				"		when round(currentQty,0) >= 20 and round(currentQty,0) < 30 then 1.50\n" + 
				"		when round(currentQty,0) >= 30 and round(currentQty,0) < 40 then 1.60\n" + 
				"		when round(currentQty,0) >= 40 and round(currentQty,0) < 50 then 1.70\n" + 
				"		when round(currentQty,0) >= 50 and round(currentQty,0) < 60 then 1.80\n" + 
				"		when round(currentQty,0) >= 60 and round(currentQty,0) < 80 then 1.90\n" + 
				"		when round(currentQty,0) >= 80 and round(currentQty,0) < 100 then 2.05\n" + 
				"		when round(currentQty,0) >= 100 and round(currentQty,0) < 150 then 2.10   \n" + 
				"		when round(currentQty,0) >= 150 and round(currentQty,0) < 200 then 2.20 \n" + 
				"		when round(currentQty,0) >= 200 and round(currentQty,0) < 250 then 2.25 \n" + 
				"		when round(currentQty,0) >= 250 and round(currentQty,0) < 300 then 2.30\n" + 
				"		when round(currentQty,0) >= 300 and round(currentQty,0) < 400 then 2.35  \n" + 
				"		when round(currentQty,0) >= 400 and round(currentQty,0) < 500 then 2.40 \n" + 
				"		when round(currentQty,0) >= 500 and round(currentQty,0) < 600 then 2.45 \n" + 
				"		when round(currentQty,0) >= 600 then 2.50 else 0 end as com_percent \n" + 
				"		\n" + 
				"	,case 	when round(currentQty,0) >= 1 and round(currentQty,0) < 10 then (1.30* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 10 and round(currentQty,0) < 20 then (1.40* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 20 and round(currentQty,0) < 30 then (1.50* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 30 and round(currentQty,0) < 40 then (1.60* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 40 and round(currentQty,0) < 50 then (1.70* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 50 and round(currentQty,0) < 60 then (1.80* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 60 and round(currentQty,0) < 80 then (1.90* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 80 and round(currentQty,0) < 100 then (2.05* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 100 and round(currentQty,0) < 150 then (2.10* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 150 and round(currentQty,0) < 200 then (2.20* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 200 and round(currentQty,0) < 250 then (2.25* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 250 and round(currentQty,0) < 300 then (2.30* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 300 and round(currentQty,0) < 400 then (2.35* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 400 and round(currentQty,0) < 500 then (2.40* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 500 and round(currentQty,0) < 600 then (2.45* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 600 then (2.50* totalSales)/100 else 0 end as com_salesVolume  \n" + 
				
				"From  \n" + 
				" \n" + 
				"(  \n" + 
				" \n" + 
				"Select  bpartner_id,bp_id,bp\n" + 
				"	,sum(currentQty)/1000 currentQty,sum(linenetamt) linenetamt\n" + 
				"	,sum(trade_disc) as trade_disc  \n" + 
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales  \n" + 
				"\n" + 
				"From  \n" + 
				"\n" + 
				"(  \n" + 
				"select  i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp\n" + 
				"        ,sum(case when  il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty  \n" + 
				"        ,sum(case when il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt  \n" + 
				"	,sum(coalesce(case when  line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc  \n" + 
				"  \n" + 
				"from    c_invoice i  \n" + 
				"   join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)  \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)  \n" + 
				"  	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)  \n" + 
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)\n"+
				" 	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) "+
				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065) \n" + 
				"	and (i.dateinvoiced  between  (Select startdate from C_Period where C_Period_ID="+p_C_Period_ID+") and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text  \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id not in (1001863,1001864) else true end)\n" + 
				extra_cond+
				"\n" + 
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name\n" + 
				"order by i.c_invoice_id\n" + 
				")a  \n" + 
				"\n" + 
				"group by bpartner_id,bp_id,bp  \n" + 
				"order by bpartner_id  \n" + 
				")main  \n" + 
				"order by bp_id ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
 			///pstmt.setInt (1,p_C_Period_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				Vector line=new Vector();
				line.add(rs.getInt(1)); //bp
				line.add(rs.getBigDecimal(2)); //currentQty
				line.add(rs.getBigDecimal(3)); //totalSales
				line.add(rs.getBigDecimal(4)); //com_percent
				line.add(rs.getBigDecimal(5)); //com_salesVolume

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
	
	private ArrayList getOrgActivityWiseSales(int bpartner_ID) 
	{
		
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		/*String commissionInvOrg=" case 	when i.ad_org_id in (select parent_under_org(1000049))  then 1000049  \n" + //--gojaria 
				"		when i.ad_org_id in(select parent_under_org(1000393)) then 1000393 \n" + // --jayson
				" 		when i.ad_org_id in(select parent_under_org(1000364)) then 1000364  \n" + //--lion
				"		when i.ad_org_id in(select parent_under_org(1000134)) then 1000134 \n" + // --sagorikap
				"		when i.ad_org_id in(select parent_under_org(1000200)) then 1000200  \n" + //--sagorikaf
				"		when i.ad_org_id in(select parent_under_org(1000028)) then 1000028 \n" + // --thakurgaon
				"		when i.ad_org_id in(select parent_under_org(1000336)) then 1000336 \n" + // --sreemangal
				"	end as comInvOrg_ID\n" ;*/
		
		String commissionInvOrg=" case 	when i.ad_org_id in (select parent_under_org(1000049))  then 1000093  \n" + //--Gojaria Feed Sales 
				"		when i.ad_org_id in(select parent_under_org(1000393)) then 1000393 \n" + // --Jayson Feed Mills (Rental)
				" 		when i.ad_org_id in(select parent_under_org(1000364)) then 1000364  \n" + //--Lion Feed Mills (Rental)
				"		when i.ad_org_id in(select parent_under_org(1000134)) then 1000247 \n" + // --Sagorika Poultry Feed Sales
				"		when i.ad_org_id in(select parent_under_org(1000200)) then 1000252  \n" + //--Sagorika Fish Feed Sales
				"		when i.ad_org_id in(select parent_under_org(1000028)) then 1000221 \n" + // --Thakurgaon Feed Sales
				"		when i.ad_org_id in(select parent_under_org(1000336)) then 1000413 \n" + // --Sreemangal Feed Sales
				"	    else i.ad_org_id end as comInvOrg_ID\n" ;	
		
		String notListedOrg=
				"  case when (case 	when i.ad_org_id in (select parent_under_org(1000049))  then 1000093  \n" + 
				"		when i.ad_org_id in(select parent_under_org(1000393)) then 1000393 \n" + 
				" 		when i.ad_org_id in(select parent_under_org(1000364)) then 1000364  \n" + 
				"		when i.ad_org_id in(select parent_under_org(1000134)) then 1000247 \n" + 
				"		when i.ad_org_id in(select parent_under_org(1000200)) then 1000252  \n" + 
				"		when i.ad_org_id in(select parent_under_org(1000028)) then 1000221 \n" + 
				"		when i.ad_org_id in(select parent_under_org(1000336)) then 1000413 \n" + 
				"	 else 0 end) = 0 then i.ad_org_id else 0 end as notListedOrg_ID ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		

		sql = " Select comInvOrg_ID,c_activity_id\n" + 
				"	,sum(currentQty)/1000 currentQty"+
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales  \n" + 
				" ,notListedOrg_ID"+
				"\n" + 
				"From  \n" + 
				"\n" + 
				"(  \n" + 
				"select "+commissionInvOrg // i.ad_org_id"
				+ ","+notListedOrg
				+ " ,i.c_activity_id,i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp\n" + 
				"        ,sum(case when  il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty  \n" + 
				"        ,sum(case when il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt  \n" + 
				"	,sum(coalesce(case when  line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc  \n" + 
				"  \n" + 
				"from    c_invoice i  \n" + 
				"        join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)  \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)  \n" + 
				"  	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)  \n" + 
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)\n"+
				" 	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) "+
				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				" 	and i.c_bpartner_id="+bpartner_ID+"\n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065) \n" + 
				"	and (i.dateinvoiced  between  (Select startdate from C_Period where C_Period_ID="+p_C_Period_ID+") and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text  \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id not in (1001863,1001864) else true end)\n" + 
				"\n" + 
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name,comInvOrg_ID,i.c_activity_id\n" + 
				"order by i.c_invoice_id\n" + 
				")a  \n" + 
				"\n" + 
				"group by bpartner_id,bp_id,bp ,comInvOrg_ID,c_activity_id,notListedOrg_ID\n" + 
				"order by bpartner_id  " 
				;

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector line = new Vector();
				line.add(rs.getInt(1)); //org
				line.add(rs.getInt(2)); //activity
				line.add(rs.getBigDecimal(3)); //Current Qty
				line.add(rs.getBigDecimal(4)); //Total Sales
				line.add(rs.getInt(5)); //org

				confirmOrglist.add(line);
			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return confirmOrglist;
	} 
	
	private ArrayList getProdOrgActivityWiseSales(int bpartner_ID,int org_ID,int activity_ID) 
	{		
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		

		sql = " Select product_org_id,c_activity_id\n" + 
				"	,sum(currentQty)/1000 currentQty"+
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales  \n" + 
				"\n" + 
				"From  \n" + 
				"\n" + 
				"(  \n" + 
				"select product_org_id "
				+ " ,i.c_activity_id,i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp\n" + 
				"        ,sum(case when  il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty  \n" + 
				"        ,sum(case when il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt  \n" + 
				"	,sum(coalesce(case when  line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc  \n" + 
				"  \n" + 
				"from    c_invoice i  \n" + 
				"        join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)  \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)  \n" + 
				"  	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)  \n" + 
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)\n"+
				" 	join M_Product mp on(mp.M_Product_id = coalesce(il.m_product_Id, (case when il.description like 'Amount Discount For M_Product_ID%' then (to_number('0'||split_part(split_part((regexp_split_to_array(il.description, '\\n'))::text,'\",',1),'=',2), '99999999999999'))\n" + 
				"    else 0 end)) ) "+
				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				" 	and i.c_bpartner_id="+bpartner_ID+"\n" + 
				" 	and i.ad_org_id="+org_ID+"\n" + 
				" 	and i.C_Activity_ID="+activity_ID+"\n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065) \n" + 
				"	and (i.dateinvoiced  between  (Select startdate from C_Period where C_Period_ID="+p_C_Period_ID+") and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text  \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id not in (1001863,1001864) else true end)\n" + 
				"\n" + 
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name,product_org_id,i.c_activity_id\n" + 
				"order by i.c_invoice_id\n" + 
				")a  \n" + 
				"\n" + 
				"group by bpartner_id,bp_id,bp ,product_org_id,c_activity_id\n" + 
				"order by bpartner_id  " 
				;

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector line = new Vector();
				line.add(rs.getInt(1)); //org
				line.add(rs.getInt(2)); //activity
				line.add(rs.getBigDecimal(3)); //Current Qty
				line.add(rs.getBigDecimal(4)); //Total Sales

				confirmOrglist.add(line);
			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return confirmOrglist;
	} 
	
}