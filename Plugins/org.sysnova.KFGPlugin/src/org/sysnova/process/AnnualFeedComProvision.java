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
import org.compiere.model.MPInstance;
import org.compiere.model.MPeriod;
import org.compiere.model.MProcess;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.sysnova.model.X_T_FeedComProvProdOrg;
import org.sysnova.model.X_T_FeedComProvision;
import org.sysnova.model.X_T_FeedComProvisionLine;
import org.compiere.util.DB;
import org.compiere.util.Env;


/**
 *  Calculate annual feed commission for dealer
 *
 *	@author Shusmita Nahid
 *	
 */
public class AnnualFeedComProvision extends SvrProcess
{
	private int		p_C_Period_ID = 0;
	String msg="";
	String p_comType="";
	int p_C_BPartner_ID=0;
	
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
			else if (name.equals("comType"))
				p_comType = ((String)para[i].getParameter()).toString();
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
		boolean isDataFound=false;
		
		//Stop synchronous processing by Shusmita on 2024-01-16
    	MPInstance instance = new MPInstance(getCtx(), getAD_PInstance_ID(), null);
    	MProcess    p = new MProcess(getCtx(), instance.getAD_Process_ID(), null);
		if(p.getValue().equals("Annual Feed Commission Provision Process")){
			String sql="select count(isprocessing) from AD_PInstance where AD_Process_ID="+p.getAD_Process_ID()+" and isprocessing='Y'";
			int isRunning=DB.getSQLValue(null,sql);
			if(isRunning>1){
				//return "This process (Annual Feed Commission Provision Process) is being run by other user. please wait to finish the running process...";
			}
		}
		//==End by Shusmita
		
		if(p_C_Period_ID <= 0) {
			return "@Error@ Please select period";

		}
		
		MPeriod prd= new MPeriod(getCtx(), p_C_Period_ID, null);
		if(isExistNextPeriodData()) {
			//return "@Error@ Next period data already exists, You can not run process for selected period "+prd.getName()+". Please try another period";
		}
		if(isExistData()) {
			//return "@Error@ Data for this Period already exists. Please try another period";
		}
		
		if(isPrevDataProvisioned()) {
			//return "@Error@ Previous Period Data not provisioned yet.";
		}
		
		try
		{
			//=========Commission based on sales volume and sales growth
			if(p_comType.equals("") || p_comType.equals("1"))
			{
				ArrayList comList=getBP_AnnualCommission();
				if(comList != null && comList.size() > 0) {
					isDataFound=true;
					for(int i=0;i<comList.size();i++) {
						Vector cline=(Vector) comList.get(i);
						int bp_ID=(Integer)cline.get(0);
						BigDecimal currentQty=(BigDecimal)cline.get(1);
						BigDecimal currentQty_now=(BigDecimal)cline.get(2);
						BigDecimal totalSales=(BigDecimal)cline.get(3);
						int days=(Integer)cline.get(4);				
						int totalDays=(Integer)cline.get(5);
						BigDecimal com_percent_salesVolume=(BigDecimal)cline.get(6);				
						BigDecimal com_salesVolume=(BigDecimal)cline.get(7);
						BigDecimal com_percent_yearlyGrowth=(BigDecimal)cline.get(8);
						BigDecimal com_yearlyGrowth=(BigDecimal)cline.get(9);
						BigDecimal oldQty=(BigDecimal)cline.get(10);
	
						String desc=days+"|"+totalDays+"|"+currentQty_now;
						
						ArrayList orgActivityWiseSales_list = getOrgActivityWiseSales_Annual(bp_ID);;
											
						BigDecimal s_prevComAmt=getTotalCommissionAmt(bp_ID,"YearlySalesVolume",0,0,1);					
						BigDecimal s_eligibleComAmt = com_salesVolume.subtract(s_prevComAmt);
						
						if(com_salesVolume.compareTo(Env.ZERO) != 0 || s_eligibleComAmt.compareTo(Env.ZERO) != 0) { //com_salesVolume.compareTo(Env.ZERO) > 0
							
							int feedCom_ID=addCommission(bp_ID, "YearlySalesVolume", "AnnualCommissionProvision", com_salesVolume
									,com_percent_salesVolume,currentQty,totalSales,desc,oldQty,s_eligibleComAmt);
							if(!isCommit) {
								MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
								msg="@Error@ Could not save sales volume commission for BP :"+bp.getValue()+"-"+bp.getName();
							}
							else {
								//ArrayList orgActibityWiseSales_list = getOrgActivityWiseSales_Annual(bp_ID);
								
								if(orgActivityWiseSales_list != null && orgActivityWiseSales_list.size() > 0) {
									for(int j=0;j<orgActivityWiseSales_list.size();j++) {
										Vector orgline=(Vector) orgActivityWiseSales_list.get(j);
										int org_ID=(Integer)orgline.get(0);
										int activity_ID=(Integer)orgline.get(1);
										BigDecimal qty=(BigDecimal)orgline.get(2);
										BigDecimal salesAmt=(BigDecimal)orgline.get(3);
										BigDecimal qty_now=(BigDecimal)orgline.get(4);
										BigDecimal old_qty=(BigDecimal)orgline.get(5);
										int l_days=(Integer)orgline.get(6);				
										int l_totalDays=(Integer)orgline.get(7);
										
										String line_desc=l_days+"|"+l_totalDays+"|"+qty_now; 
										
										//BigDecimal comAmt=(com_salesVolume.multiply(qty)).divide(currentQty,2,BigDecimal.ROUND_HALF_UP);
										BigDecimal comAmt=(com_salesVolume.multiply(salesAmt)).divide(totalSales,2,BigDecimal.ROUND_HALF_UP);
	
										BigDecimal sl_prevComAmt=getTotalCommissionAmt(bp_ID,"YearlySalesVolume",org_ID,activity_ID,2);					
										BigDecimal sl_eligibleComAmt = comAmt.subtract(sl_prevComAmt);	
										
										if(comAmt.compareTo(Env.ZERO) != 0 ||  sl_eligibleComAmt.compareTo(Env.ZERO) != 0) { //comAmt.compareTo(Env.ZERO) > 0
											X_T_FeedComProvisionLine cml=new X_T_FeedComProvisionLine(Env.getCtx(), 0, get_TrxName());
											
											cml.setT_FeedComProvision_ID(feedCom_ID);
											cml.setAD_OrgTrx_ID(org_ID);
											cml.setC_Activity_ID(activity_ID);
											cml.setcalculatedComAmt(comAmt);
											cml.setCommissionAmt(sl_eligibleComAmt);										
											cml.setAmount(salesAmt);
											cml.setQty(qty);
											cml.setDescription(line_desc);
											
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
	
														BigDecimal sl_prevPComAmt=getTotalCommissionAmt(bp_ID,"YearlySalesVolume",prodOrg_ID,pactivity_ID,3);					
														BigDecimal sl_eligiblePComAmt = pcomAmt.subtract(sl_prevPComAmt);	
														
														X_T_FeedComProvProdOrg pcml=new X_T_FeedComProvProdOrg(Env.getCtx(), 0, get_TrxName());
														
														pcml.setT_FeedComProvisionLine_ID(cml.getT_FeedComProvisionLine_ID());
														pcml.setAD_OrgTrx_ID(prodOrg_ID);
														pcml.setC_Activity_ID(pactivity_ID);
														pcml.setCommissionAmt(sl_eligiblePComAmt);
														pcml.setAmount(psalesAmt);
														pcml.setAD_Org_ID(org_ID);
														pcml.setQty(pqty);
														
														if(!pcml.save()) {
															MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
															msg="@Error@ Could not save commission line of prod org for YearlySalesVolume. "
																	+ "</br> Org : "+org.getName()
																	+ "</br> Prod Org : "+porg.getName()
																	+ " </br> BP :"+bp.getValue()+"-"+bp.getName();
														}
													}
												}
											}
											
											//====+End by Shusmita
											
										}
									}
								}
							}
						}					
						//===============Yearly Growth
						
						BigDecimal y_prevComAmt=getTotalCommissionAmt(bp_ID,"YearlyGrowth",0,0,1);					
						BigDecimal y_eligibleComAmt = com_yearlyGrowth.subtract(y_prevComAmt);
						
						if(com_yearlyGrowth.compareTo(Env.ZERO) != 0 || y_eligibleComAmt.compareTo(Env.ZERO) != 0) { //com_yearlyGrowth.compareTo(Env.ZERO) > 0
							
							int feedCom_ID=addCommission(bp_ID, "YearlyGrowth", "AnnualCommissionProvision", com_yearlyGrowth
									,com_percent_yearlyGrowth,currentQty,totalSales,desc,oldQty,y_eligibleComAmt);
							if(!isCommit) {
								MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
								msg="@Error@ Could not save yearly growth commission for BP :"+bp.getValue()+"-"+bp.getName();
							}
							else {
								//ArrayList orgActibityWiseSales_list = getOrgActivityWiseSales_Annual(bp_ID);
								
								if(orgActivityWiseSales_list != null && orgActivityWiseSales_list.size() > 0) {
									for(int j=0;j<orgActivityWiseSales_list.size();j++) {
										Vector orgline=(Vector) orgActivityWiseSales_list.get(j);
										int org_ID=(Integer)orgline.get(0);
										int activity_ID=(Integer)orgline.get(1);
										BigDecimal qty=(BigDecimal)orgline.get(2);
										BigDecimal salesAmt=(BigDecimal)orgline.get(3);
										BigDecimal qty_now=(BigDecimal)orgline.get(4);
										BigDecimal old_qty=(BigDecimal)orgline.get(5);
										int l_days=(Integer)orgline.get(6);				
										int l_totalDays=(Integer)orgline.get(7);
										
										String line_desc=l_days+"|"+l_totalDays+"|"+qty_now+"|"+old_qty;
										
										//BigDecimal comAmt=(com_yearlyGrowth.multiply(qty)).divide(currentQty,2,BigDecimal.ROUND_HALF_UP);
										BigDecimal comAmt=(com_yearlyGrowth.multiply(salesAmt)).divide(totalSales,2,BigDecimal.ROUND_HALF_UP);
	
										BigDecimal yl_prevComAmt=getTotalCommissionAmt(bp_ID,"YearlyGrowth",org_ID,activity_ID,2);					
										BigDecimal yl_eligibleComAmt = comAmt.subtract(yl_prevComAmt);	
										
										if(comAmt.compareTo(Env.ZERO) != 0 ||  yl_eligibleComAmt.compareTo(Env.ZERO) != 0) { //comAmt.compareTo(Env.ZERO) > 0
	
											X_T_FeedComProvisionLine cml=new X_T_FeedComProvisionLine(Env.getCtx(), 0, get_TrxName());
											
											cml.setT_FeedComProvision_ID(feedCom_ID);
											cml.setAD_OrgTrx_ID(org_ID);
											cml.setC_Activity_ID(activity_ID);
											cml.setcalculatedComAmt(comAmt);
											cml.setCommissionAmt(yl_eligibleComAmt);										
											cml.setAmount(salesAmt);
											cml.setQty(qty);
											cml.setDescription(line_desc);
											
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
	
														BigDecimal sl_prevPComAmt=getTotalCommissionAmt(bp_ID,"YearlyGrowth",prodOrg_ID,pactivity_ID,3);					
														BigDecimal sl_eligiblePComAmt = pcomAmt.subtract(sl_prevPComAmt);	
														
														X_T_FeedComProvProdOrg pcml=new X_T_FeedComProvProdOrg(Env.getCtx(), 0, get_TrxName());
														
														pcml.setT_FeedComProvisionLine_ID(cml.getT_FeedComProvisionLine_ID());
														pcml.setAD_OrgTrx_ID(prodOrg_ID);
														pcml.setC_Activity_ID(pactivity_ID);
														pcml.setCommissionAmt(sl_eligiblePComAmt);
														pcml.setAmount(psalesAmt);
														pcml.setAD_Org_ID(org_ID);
														pcml.setQty(pqty);
														
														if(!pcml.save()) {
															MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
															msg="@Error@ Could not save commission line of prod org for YearlyGrowth. "
																	+ "</br> Org : "+org.getName()
																	+ "</br> Prod Org : "+porg.getName()
																	+ " </br> BP :"+bp.getValue()+"-"+bp.getName();
														}
													}
												}
											}
											
											//====+End by Shusmita
										}
									}
								}
							}
						}
		
					}
				}
			}
			//====End 
			
			//=====Exclusive BP Commission
			if(p_comType.equals("") || p_comType.equals("3"))
			{
				ArrayList exclusive_comList=getExclusiveBP_AnnualCommission();
				if(exclusive_comList != null && exclusive_comList.size() > 0) {
					isDataFound=true;
					for(int i=0;i<exclusive_comList.size();i++) {
						Vector cline=(Vector) exclusive_comList.get(i);
						int bp_ID=(Integer)cline.get(0);
						BigDecimal currentQty=(BigDecimal)cline.get(1);
						BigDecimal currentQty_now=(BigDecimal)cline.get(2);
						BigDecimal totalSales=(BigDecimal)cline.get(3);
						int days=(Integer)cline.get(4);				
						int totalDays=(Integer)cline.get(5);
						BigDecimal exclusive_comAmt_percent=(BigDecimal)cline.get(6);				
						BigDecimal exclusive_comAmt=(BigDecimal)cline.get(7);
						
						String desc=days+"|"+totalDays+"|"+currentQty_now;
						
						BigDecimal e_prevComAmt=getTotalCommissionAmt(bp_ID,"YearlyExclusiveBP",0,0,1);					
						BigDecimal e_eligibleComAmt = exclusive_comAmt.subtract(e_prevComAmt);
						
						if(exclusive_comAmt.compareTo(Env.ZERO) != 0 || e_eligibleComAmt.compareTo(Env.ZERO) != 0) { //==exclusive_comAmt.compareTo(Env.ZERO) > 0
							int feedCom_ID=addCommission(bp_ID, "YearlyExclusiveBP", "AnnualCommissionProvision", exclusive_comAmt
									,exclusive_comAmt_percent,currentQty,totalSales,desc,Env.ZERO,e_eligibleComAmt);
							if(!isCommit) {
								MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
								msg="@Error@ Could not save ExclusiveBP commission for BP :"+bp.getValue()+"-"+bp.getName();
							}
							else {
								
								ArrayList orgActibityWiseSales_list = getOrgActivityWiseSales_Exclusive(bp_ID);
								
								if(orgActibityWiseSales_list != null && orgActibityWiseSales_list.size() > 0) {
									for(int j=0;j<orgActibityWiseSales_list.size();j++) {
										Vector orgline=(Vector) orgActibityWiseSales_list.get(j);
										int org_ID=(Integer)orgline.get(0);
										int activity_ID=(Integer)orgline.get(1);
										BigDecimal qty=(BigDecimal)orgline.get(2);
										BigDecimal salesAmt=(BigDecimal)orgline.get(3);
										BigDecimal qty_now=(BigDecimal)orgline.get(4);
										int l_days=(Integer)orgline.get(5);				
										int l_totalDays=(Integer)orgline.get(6);
										
										String line_desc=l_days+"|"+l_totalDays+"|"+qty_now;
										
										//BigDecimal comAmt=(exclusive_comAmt.multiply(qty)).divide(currentQty,2,BigDecimal.ROUND_HALF_UP);
										//BigDecimal comAmt=(exclusive_comAmt.multiply(salesAmt)).divide(totalSales,2,BigDecimal.ROUND_HALF_UP);
										BigDecimal comAmt=Env.ZERO; 
										
										if (totalSales.compareTo(Env.ZERO) > 0)
											comAmt=(exclusive_comAmt.multiply(salesAmt)).divide(totalSales,2,BigDecimal.ROUND_HALF_UP);

										BigDecimal el_prevComAmt=getTotalCommissionAmt(bp_ID,"YearlyExclusiveBP",org_ID,activity_ID,2);					
										BigDecimal el_eligibleComAmt = comAmt.subtract(el_prevComAmt);	
	
										if(comAmt.compareTo(Env.ZERO) != 0 || el_eligibleComAmt.compareTo(Env.ZERO) != 0) { //comAmt.compareTo(Env.ZERO) > 0
	
											X_T_FeedComProvisionLine cml=new X_T_FeedComProvisionLine(Env.getCtx(), 0, get_TrxName());
											
											cml.setT_FeedComProvision_ID(feedCom_ID);
											cml.setAD_OrgTrx_ID(org_ID);
											cml.setC_Activity_ID(activity_ID);
											cml.setcalculatedComAmt(comAmt);
											cml.setCommissionAmt(el_eligibleComAmt);
											cml.setAmount(salesAmt);
											cml.setQty(qty);
											cml.setDescription(line_desc);
											
											if(!cml.save()) {
												MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
												msg="@Error@ Could not save sales volume commission line for BP :"+bp.getValue()+"-"+bp.getName();
											}
											
											//======Added by Shusmita on 2023-06-12 for Feed Distribution
											
											MOrg org = new MOrg(Env.getCtx(),org_ID,get_TrxName());
											if(org.getName().contains("Feed Distribution")) { //==
												ArrayList porgActivityWiseSales_list = getProdOrgActivityWiseSales_CashExcl(bp_ID,org_ID,activity_ID,"ExclusiveBP");;
												if(porgActivityWiseSales_list != null && porgActivityWiseSales_list.size() > 0) {
													for(int k=0;k<porgActivityWiseSales_list.size() && (!msg.contains("@Error@"));k++) {
														Vector porgline=(Vector) porgActivityWiseSales_list.get(k);
														int prodOrg_ID=(Integer)porgline.get(0);
														int pactivity_ID=(Integer)porgline.get(1);
														BigDecimal pqty=(BigDecimal)porgline.get(2);
														BigDecimal psalesAmt=(BigDecimal)porgline.get(3);
														//int prodOrg_ID=(Integer)porgline.get(4);
														MOrg porg = new MOrg(Env.getCtx(),prodOrg_ID,get_TrxName());
														BigDecimal pcomAmt=Env.ZERO; //(comAmt.multiply(psalesAmt)).divide(salesAmt,2,BigDecimal.ROUND_HALF_UP);
														if (salesAmt.compareTo(Env.ZERO) > 0)
															pcomAmt=(comAmt.multiply(psalesAmt)).divide(salesAmt,2,BigDecimal.ROUND_HALF_UP);

														BigDecimal sl_prevPComAmt=getTotalCommissionAmt(bp_ID,"YearlyExclusiveBP",prodOrg_ID,pactivity_ID,3);					
														BigDecimal sl_eligiblePComAmt = pcomAmt.subtract(sl_prevPComAmt);	
																											
														X_T_FeedComProvProdOrg pcml=new X_T_FeedComProvProdOrg(Env.getCtx(), 0, get_TrxName());
														
														pcml.setT_FeedComProvisionLine_ID(cml.getT_FeedComProvisionLine_ID());
														pcml.setAD_OrgTrx_ID(prodOrg_ID);
														pcml.setC_Activity_ID(pactivity_ID);
														pcml.setCommissionAmt(sl_eligiblePComAmt);
														pcml.setAmount(psalesAmt);
														pcml.setAD_Org_ID(org_ID);
														pcml.setQty(pqty);
														
														if(!pcml.save()) {
															MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
															msg="@Error@ Could not save commission line of prod org for YearlyExclusiveBP. "
																	+ "</br> Org : "+org.getName()
																	+ "</br> Prod Org : "+porg.getName()
																	+ " </br> BP :"+bp.getValue()+"-"+bp.getName();
														}
													}
												}
											}
											
											//====+End by Shusmita
										}
									}
								}
							}
						}
		
					}
				}
			}
			//====End
			
			//=====Cash BP Commission
			if(p_comType.equals("") || p_comType.equals("2"))
			{
				ArrayList cashBP_comList=getCashBP_AnnualCommission();
				if(cashBP_comList != null && cashBP_comList.size() > 0) {
					isDataFound=true;
					for(int i=0;i<cashBP_comList.size();i++) {
						Vector cline=(Vector) cashBP_comList.get(i);
						int bp_ID=(Integer)cline.get(0);
						BigDecimal currentQty=(BigDecimal)cline.get(1);
						BigDecimal currentQty_now=(BigDecimal)cline.get(2);
						BigDecimal totalSales=(BigDecimal)cline.get(3);
						int days=(Integer)cline.get(4);				
						int totalDays=(Integer)cline.get(5);
						BigDecimal cash_comAmt_percent=(BigDecimal)cline.get(6);				
						BigDecimal cash_comAmt=(BigDecimal)cline.get(7);
						
						//=====Added on 2024-01-06 by Shusmita to subtract already paid cash commission
						BigDecimal paidCashCommissionAmt=getPaidCashCommissionAmt(bp_ID,0,0) ;
						
						String desc=days+"|"+totalDays+"|"+currentQty_now+"|"+paidCashCommissionAmt;
	
						BigDecimal c_prevComAmt=getTotalCommissionAmt(bp_ID,"YearlyCashBP",0,0,1);					
						BigDecimal c_eligibleComAmt = cash_comAmt.subtract(c_prevComAmt).subtract(paidCashCommissionAmt);					
		
						if(cash_comAmt.compareTo(Env.ZERO) != 0 || c_eligibleComAmt.compareTo(Env.ZERO) != 0) { //cash_comAmt.compareTo(Env.ZERO) > 0
							int feedCom_ID=addCommission(bp_ID, "YearlyCashBP", "AnnualCommissionProvision", cash_comAmt.subtract(paidCashCommissionAmt)
									,cash_comAmt_percent,currentQty,totalSales,desc,Env.ZERO,c_eligibleComAmt);
							if(!isCommit) {
								MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
								msg="@Error@ Could not save CashBP commission for BP :"+bp.getValue()+"-"+bp.getName();
							}
							else {
								
								ArrayList orgActibityWiseSales_list = getOrgActivityWiseSales_Cash(bp_ID);
								
								if(orgActibityWiseSales_list != null && orgActibityWiseSales_list.size() > 0) {
									for(int j=0;j<orgActibityWiseSales_list.size();j++) {
										Vector orgline=(Vector) orgActibityWiseSales_list.get(j);
										int org_ID=(Integer)orgline.get(0);
										int activity_ID=(Integer)orgline.get(1);
										BigDecimal qty=(BigDecimal)orgline.get(2);
										BigDecimal salesAmt=(BigDecimal)orgline.get(3);
										BigDecimal qty_now=(BigDecimal)orgline.get(4);
										int l_days=(Integer)orgline.get(5);				
										int l_totalDays=(Integer)orgline.get(6);
										
										//=====Added on 2024-01-06 by Shusmita to subtract already paid cash commission
										BigDecimal cl_paidCashCommissionAmt=getPaidCashCommissionAmt(bp_ID,org_ID,activity_ID) ;
																			
										String line_desc=l_days+"|"+l_totalDays+"|"+qty_now+"|"+cl_paidCashCommissionAmt;
										
										//BigDecimal comAmt=(cash_comAmt.multiply(qty)).divide(currentQty,2,BigDecimal.ROUND_HALF_UP);
										BigDecimal comAmt=Env.ZERO; //(cash_comAmt.multiply(salesAmt)).divide(totalSales,2,BigDecimal.ROUND_HALF_UP);
										
										if (totalSales.compareTo(Env.ZERO) > 0)
											comAmt=(cash_comAmt.multiply(salesAmt)).divide(totalSales,2,BigDecimal.ROUND_HALF_UP);
										
										BigDecimal cl_prevComAmt=getTotalCommissionAmt(bp_ID,"YearlyCashBP",org_ID,activity_ID,2);					
										BigDecimal cl_eligibleComAmt = comAmt.subtract(cl_prevComAmt).subtract(cl_paidCashCommissionAmt);					
						
										if(comAmt.compareTo(Env.ZERO) != 0 || cl_eligibleComAmt.compareTo(Env.ZERO) != 0) { //comAmt.compareTo(Env.ZERO) > 0
	
											X_T_FeedComProvisionLine cml=new X_T_FeedComProvisionLine(Env.getCtx(), 0, get_TrxName());
											
											cml.setT_FeedComProvision_ID(feedCom_ID);
											cml.setAD_OrgTrx_ID(org_ID);
											cml.setC_Activity_ID(activity_ID);
											cml.setCommissionAmt(cl_eligibleComAmt);
											cml.setcalculatedComAmt(comAmt.subtract(cl_paidCashCommissionAmt));
											cml.setAmount(salesAmt);
											cml.setQty(qty);
											cml.setDescription(line_desc);
											
											if(!cml.save()) {
												MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
												msg="@Error@ Could not save sales volume commission line for BP :"+bp.getValue()+"-"+bp.getName();
											}
											
	
											//======Added by Shusmita on 2023-06-12 for Feed Distribution
											
											MOrg org = new MOrg(Env.getCtx(),org_ID,get_TrxName());
											if(org.getName().contains("Feed Distribution")) { //==
												ArrayList porgActivityWiseSales_list = getProdOrgActivityWiseSales_CashExcl(bp_ID,org_ID,activity_ID,"CashBP");
												if(porgActivityWiseSales_list != null && porgActivityWiseSales_list.size() > 0) {
													for(int k=0;k<porgActivityWiseSales_list.size() && (!msg.contains("@Error@"));k++) {
														Vector porgline=(Vector) porgActivityWiseSales_list.get(k);
														int prodOrg_ID=(Integer)porgline.get(0);
														int pactivity_ID=(Integer)porgline.get(1);
														BigDecimal pqty=(BigDecimal)porgline.get(2);
														BigDecimal psalesAmt=(BigDecimal)porgline.get(3);
														//int prodOrg_ID=(Integer)porgline.get(4);
														MOrg porg = new MOrg(Env.getCtx(),prodOrg_ID,get_TrxName());
														BigDecimal pcomAmt=Env.ZERO; //(comAmt.multiply(psalesAmt)).divide(salesAmt,2,BigDecimal.ROUND_HALF_UP);
														if (salesAmt.compareTo(Env.ZERO) > 0)
															pcomAmt=(comAmt.multiply(psalesAmt)).divide(salesAmt,2,BigDecimal.ROUND_HALF_UP);

														//=====Added on 2024-01-06 by Shusmita to subtract already paid cash commission
														BigDecimal p_paidCashCommissionAmt=getPaidCashCommissionAmt(bp_ID,prodOrg_ID,pactivity_ID) ;
														BigDecimal sl_paidCashCommissionAmt=(p_paidCashCommissionAmt.multiply(psalesAmt)).divide(salesAmt,2,BigDecimal.ROUND_HALF_UP);
	
														BigDecimal sl_prevPComAmt=getTotalCommissionAmt(bp_ID,"YearlyCashBP",prodOrg_ID,pactivity_ID,3);					
														BigDecimal sl_eligiblePComAmt = pcomAmt.subtract(sl_prevPComAmt).subtract(sl_paidCashCommissionAmt);	
														
														X_T_FeedComProvProdOrg pcml=new X_T_FeedComProvProdOrg(Env.getCtx(), 0, get_TrxName());
														
														pcml.setT_FeedComProvisionLine_ID(cml.getT_FeedComProvisionLine_ID());
														pcml.setAD_OrgTrx_ID(prodOrg_ID);
														pcml.setC_Activity_ID(pactivity_ID);
														pcml.setCommissionAmt(sl_eligiblePComAmt);
														pcml.setAmount(psalesAmt);
														pcml.setAD_Org_ID(org_ID);
														pcml.setQty(pqty);
														
														if(!pcml.save()) {
															MBPartner bp = new MBPartner(Env.getCtx(),bp_ID,get_TrxName());
															msg="@Error@ Could not save commission line of prod org for YearlyCashBP. "
																	+ "</br> Org : "+org.getName()
																	+ "</br> Prod Org : "+porg.getName()
																	+ " </br> BP :"+bp.getValue()+"-"+bp.getName();
														}
													}
												}
											}
											
											//====End by Shusmita
										}
									}
								}
							}
						}	
					}
				}
			}
			//====End
		}
		catch(Exception e) {
			e.printStackTrace();
			return "@Error@";
		}
		
		if(isDataFound==false)
			return  "No Data Found To Calculate Annual Feed Commission." ;
		
		//copyDetailsFrom ();
		
		if(msg.contains("@Error@")){
			//String msg1="@Error@";	
			addLog (msg);
			return "@Error@";
		}
		//
		return  "Annual Feed Commission Provision is calculated." ;
	}	//	doIt
	
	
	private boolean isExistData() {
		
		boolean isExist=false;
		
		String sql = "select distinct C_Period_ID from T_FeedComProvision where provision_type='AnnualCommissionProvision' and C_Period_ID = "+p_C_Period_ID;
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
	
	private boolean isExistNextPeriodData() {
		
		boolean isExist=false;
		
		String sql = "select distinct 1 \n" + 
				"\n" + 
				"from 	T_FeedComProvision f \n" + 
				"	Join C_Period p on (f.C_Period_ID = p.C_Period_ID)\n" + 
				"	\n" + 
				"where 	provision_type='AnnualCommissionProvision' \n" + 
				"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID="+p_C_Period_ID+")\n" + 
				"	and p.startDate < (Select startDate from C_Period where C_Period_ID="+p_C_Period_ID+")"
				;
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
	
	private boolean isPrevDataProvisioned() {
		
		boolean isPrevDataNotProvisioned=false;
		
		/*String sql = "select max(T_FeedComProvision_ID) from T_FeedComProvision "
				+ " where coalesce(isProvisioned,'N')='N' and provision_type='AnnualCommissionProvision' "
				+ " and C_Period_ID != "+p_C_Period_ID;*/
		
		String sql="Select 	count(T_FeedComProvision_ID)\n" + 
				"\n" + 
				"from 	T_FeedComProvision fd\n" + 
				"	Join C_Period p on (p.C_Period_ID = fd.C_Period_ID) \n" + 
				"\n" + 
				"where 	provision_type='AnnualCommissionProvision' \n" + 
				"	and coalesce(isProvisioned,'N')='N'  and fd.C_Period_ID != "+p_C_Period_ID+"\n" + 
				"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")"
				;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				int cnt= rs.getInt(1);
				if(cnt > 0)
					isPrevDataNotProvisioned=true;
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
		
		return isPrevDataNotProvisioned;
	}
	
	private int addCommission(int bp_ID,String comType,String provType,BigDecimal comAmt,BigDecimal comPercent
			,BigDecimal currentQty,BigDecimal salesVolume,String desc,BigDecimal oldQty,BigDecimal actualComAmt)
	{
		boolean isCommit=true;
		int feedCom_ID=0;
		
		X_T_FeedComProvision cm=new X_T_FeedComProvision(Env.getCtx(), 0, get_TrxName());
		
		cm.setC_BPartner_ID(bp_ID);
		cm.setcommisionType(comType);
		cm.setprovision_type(provType);
		cm.setCommissionAmt(actualComAmt);
		cm.setcalculatedComAmt(comAmt);
		cm.setcomPercent(comPercent);
		cm.setSalesVolume(salesVolume);
		cm.setCurrentQty(currentQty);
		cm.setC_Period_ID(p_C_Period_ID);
		cm.setDescription(desc);
		if(comType.equals("YearlyGrowth"))
			cm.setOldQty(oldQty);
		
		if(!cm.save()) {
			isCommit=false;
		}
		else {
			feedCom_ID=cm.getT_FeedComProvision_ID();
		}
		
		//return isCommit;
		return feedCom_ID;
	}
	
	private ArrayList getOrgActivityWiseSales_Annual(int bpartner_ID) 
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
				"	else i.ad_org_id end as comInvOrg_ID\n" ;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		

		sql = 	"Select coalesce(p.comInvOrg_ID,s.ad_orgTrx_ID) comInvOrg_ID , coalesce(p.c_activity_id,s.c_activity_id) as c_activity_id\n" + 
				"	,coalesce(currentQty,0) currentQty\n" + 
				"	,coalesce(totalSales,0)  totalSales   \n" + 
				"	,coalesce(currentQty_now,0) currentQty_now\n" + 
				"	,coalesce(oldQty ,0)   oldQty\n" + 
				"	,coalesce(days,0) days\n" + 
				"	,coalesce(total_days,0)  total_days \n"+
				" From "
				+ " ( Select  comInvOrg_ID,c_activity_id \n" + 
				"	,((sum(currentQty)/1000)*(Extract (day from total_days)))/(Extract (day from days)) currentQty\n" + 
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales    \n" + 
				"	,sum(currentQty)/1000 currentQty_now\n" + 
				"	,sum(oldQty)/1000 as oldQty   \n" + 
				"	,(Extract (day from days)) days,(Extract (day from total_days)) total_days\n" + 
				" \n" + 
				"  \n" + 
				"From    \n" + 
				"  \n" + 
				"(    \n" + 
				"select  "+commissionInvOrg  //i.ad_org_id"
				+ " ,i.c_activity_id,i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp  \n" + 
				"	,sum(case when (dateinvoiced between date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") ) and il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty    \n" + 
				"	,sum(case when (dateinvoiced between date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") ) and il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt    \n" + 
				"	,sum(coalesce(case when (dateinvoiced between date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") ) and line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc    \n" + 
				"	,sum(case when (dateinvoiced between (date_trunc('year',(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date)- '1 year'::interval))::Timestamp)  \n" + 
				"	and (date_trunc('year',(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date)))- '1 Day'::interval))   \n" + 
				"	and il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end ) as oldQty   \n" + 
				"	,(((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date)))+interval '1 day' days \n" + 
				"	,((date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")+ '1 year'::interval))::date)-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date))) total_days \n" + 
				" \n" + 
				"   \n" + 
				"  \n" + 
				"from    c_invoice i    \n" + 
				"	join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)    \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)    \n" + 
				"	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)    \n" + 
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id) \n"+
				" 	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) "+

				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				" 	and i.C_BPartner_ID="+bpartner_ID+" \n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065)   \n" + 
				"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")- '1 year'::interval))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text    \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end)  \n" + 
				"  \n" + 
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name,comInvOrg_ID,i.c_activity_id  \n" + 
				"order by i.c_invoice_id  \n" + 
				")a    \n" + 
				"  \n" + 
				"group by bpartner_id,bp_id,bp,days,total_days ,comInvOrg_ID,c_activity_id\n" + 
				"    \n" + 
				"order by bpartner_id) p   \n" + 
				" Full Join "
				+ " ("
				+ "Select 	ad_orgTrx_id,c_activity_id \n" + 
						"\n" + 
						"from 	T_FeedComProvision fd\n" + 
						"	Join T_FeedComProvisionLine fdl on (fd.T_FeedComProvision_ID = fdl.T_FeedComProvision_ID)\n" + 
						"	Join C_Period p on (p.C_Period_ID = fd.C_Period_ID)\n" + 
						"\n" + 
						"where C_BPartner_ID="+bpartner_ID+" and provision_type='AnnualCommissionProvision' \n"+
						"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")\n" + 
						" and (commisiontype='YearlySalesVolume' or commisiontype='YearlyGrowth') \n"+
						" group by ad_orgTrx_id,c_activity_id \n"
				+ ") s on (s.ad_orgTrx_id = p.comInvOrg_ID and s.c_activity_id=p.c_activity_id) " 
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
				line.add(rs.getBigDecimal(5)); //currentQty_now
				line.add(rs.getBigDecimal(6)); //oldQty
				line.add(rs.getInt(7)); //days
				line.add(rs.getInt(8)); //total_days

				confirmOrglist.add(line);
			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
			msg="@Error@ "+e.getMessage();

		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return confirmOrglist;
	} 
	
	private ArrayList getOrgActivityWiseSales_Exclusive(int bpartner_ID) 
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
				"	else i.ad_org_id end as comInvOrg_ID\n" ;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		

		sql = "Select coalesce(p.comInvOrg_ID,s.ad_orgTrx_ID) comInvOrg_ID , coalesce(p.c_activity_id,s.c_activity_id) as c_activity_id\n" + 
				"	,coalesce(currentQty,0) currentQty\n" + 
				"	,coalesce(totalSales,0)  totalSales   \n" + 
				"	,coalesce(currentQty_now,0) currentQty_now\n" + 
				"	,coalesce(days,0) days\n" + 
				"	,coalesce(total_days,0)  total_days \n"+
				" From "
				+ " ( Select 	comInvOrg_ID,c_activity_id,sum(coalesce(currentQty,0)) currentQty\n" + 
				"	,sum(coalesce(totalSales,0)) totalSales,sum(currentQty_now) currentQty_now ,days,total_days  \n" + 
				" \n" + 
				"from  \n" + 
				" \n" + 
				/*"(Select customer_id,startDate,recordType,c_activity_id  \n" + 
				" ,case when enddate is null then (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") else enddate end as enddate \n"+

				"from 	T_BPartner_termsLine   \n" + 
				"where 	recordType='ET' and exclucivity='Y'  and customer_id="+bpartner_ID+" \n" + 
				" 	and (case when enddate is null then (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") else enddate end) >= (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp)\n" + 

				"order by customer_id  \n" + 
				") excl  \n" + 
				"join  \n" + */
				"(      \n" + 
				"Select  comInvOrg_ID,c_activity_id,c_invoice_id,dateinvoiced,bpartner_id,bp_id,bp	 \n" + 
				"	,sum(currentQty)/1000 currentQty_now \n" + 
				"	,((sum(currentQty)/1000)*(Extract (day from total_days)))/(Extract (day from days)) currentQty\n" + 
				"	,sum(linenetamt) linenetamt  \n" + 
				"	,sum(trade_disc) as trade_disc    \n" + 
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales    \n" + 
				"	,Extract (day from days) days,Extract (day from total_days) total_days \n" + 
				"   \n" + 
				"From   \n" + 
				"(    \n" + 
				"select  "+commissionInvOrg //i.ad_org_id"
				+ " ,i.c_activity_id,i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp  \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty    \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt    \n" + 
				"	,sum(coalesce(case when line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc     \n" + 
				"	,(((Select enddate from C_Period where C_Period_ID=1000354))-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID=1000354))) as date)))+interval '1 day' days \n" + 
				"	,((date_trunc('year',((Select enddate from C_Period where C_Period_ID=1000354)+ '1 year'::interval))::date)-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID=1000354))) as date))) total_days \n" + 
				" \n" + 
				"   \n" + 
				" \n" + 
				"from    c_invoice i    \n" + 
				"	join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)    \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)    \n" + 
				"	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)    \n" + 
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)\n"+
				" 	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) "+
				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				" 	and i.C_BPartner_ID="+bpartner_ID+"   \n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065)   \n" + 
				"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))   \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text    \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end)  \n" + 
				" \n" + 
				"  and exists \n" + 
				"	(Select distinct 1 \n" + 
				"	\n" + 
				"	from 	T_BPartner_terms t \n" + 
				"	Join T_BPartner_termsLine tl on (t.T_BPartner_terms_ID = tl.T_BPartner_terms_ID)\n" + 
				"\n" + 
				"	where 	t.recordType='ET' and exclucivity='Y' \n" + 
				"		and i.dateinvoiced between startdate and coalesce(enddate,(Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))\n" + 
				"		and t.docstatus='CO'\n" + 
				"		and c_bpartner_id=i.c_bpartner_id\n" + 
				"		and tl.C_Activity_ID = i.C_Activity_ID\n" + 
				"		\n" + 
				"	)\n"+
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name ,comInvOrg_ID,i.c_activity_id \n" + 
				"order by i.c_invoice_id  \n" + 
				" \n" + 
				")a   \n" + 
				"   \n" + 
				"group by c_invoice_id,bpartner_id,bp_id,bp,dateinvoiced,days,total_days,comInvOrg_ID,c_activity_id\n" + 
				"order by bpartner_id   \n" + 
				")inv "+
				//+ " on (inv.bpartner_id = excl.customer_id and (inv.dateinvoiced between excl.startdate and excl.enddate)"
				//+ "and inv.c_activity_id = excl.c_activity_id )  \n" + 
				" \n" + 
				"group by days,total_days,comInvOrg_ID,c_activity_id ) p" + 
				" Full Join "
				+ " ("
				+ "Select 	ad_orgTrx_id,c_activity_id \n" + 
						"\n" + 
						"from 	T_FeedComProvision fd\n" + 
						"	Join T_FeedComProvisionLine fdl on (fd.T_FeedComProvision_ID = fdl.T_FeedComProvision_ID)\n" + 
						"	Join C_Period p on (p.C_Period_ID = fd.C_Period_ID)\n" + 
						"\n" + 
						"where C_BPartner_ID="+bpartner_ID+" and provision_type='AnnualCommissionProvision' \n"+
						"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")\n" + 
						" and (commisiontype='YearlyExclusiveBP') \n"+
						" group by ad_orgTrx_id,c_activity_id \n"
				+ ") s on (s.ad_orgTrx_id = p.comInvOrg_ID and s.c_activity_id=p.c_activity_id) " 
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
				line.add(rs.getBigDecimal(5)); //currentQty_now
				line.add(rs.getInt(6)); //days
				line.add(rs.getInt(7)); //total_days

				confirmOrglist.add(line);
			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
			msg="@Error@ "+e.getMessage();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return confirmOrglist;
	}
	
	private ArrayList getOrgActivityWiseSales_Cash(int bpartner_ID) 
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
				"	else i.ad_org_id end as comInvOrg_ID\n" ;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		

		sql = "Select coalesce(p.comInvOrg_ID,s.ad_orgTrx_ID) comInvOrg_ID , coalesce(p.c_activity_id,s.c_activity_id) as c_activity_id\n" + 
				"	,coalesce(currentQty,0) currentQty\n" + 
				"	,coalesce(totalSales,0)  totalSales   \n" + 
				"	,coalesce(currentQty_now,0) currentQty_now\n" + 
				"	,coalesce(days,0) days\n" + 
				"	,coalesce(total_days,0)  total_days \n"+
				" From "+
				" ( Select 	comInvOrg_ID,c_activity_id,sum(coalesce(currentQty,0)) currentQty\n" + 
				"	,sum(coalesce(totalSales,0)) totalSales,sum(currentQty_now) currentQty_now ,days,total_days  \n" + 
				" \n" + 
				"from  \n" + 
				" \n" + 
				/*"(Select customer_id,startDate,recordType,c_activity_id  \n" + 
				" ,case when enddate is null then (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") else enddate end as enddate \n"+

				"from 	T_BPartner_termsLine   \n" + 
				"where 	recordType='TT' and treadterms='Cash'  and customer_id="+bpartner_ID+" \n" + 
				" 	and (case when enddate is null then (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") else enddate end) >= (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp)\n" + 

				"order by customer_id  \n" + 
				") excl  \n" + 
				" join  \n" + */
				"(      \n" + 
				"Select  comInvOrg_ID,c_activity_id,c_invoice_id,dateinvoiced,bpartner_id,bp_id,bp	 \n" + 
				"	,sum(currentQty)/1000 currentQty_now \n" + 
				"	,((sum(currentQty)/1000)*(Extract (day from total_days)))/(Extract (day from days)) currentQty\n" + 
				"	,sum(linenetamt) linenetamt  \n" + 
				"	,sum(trade_disc) as trade_disc    \n" + 
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales    \n" + 
				"	,Extract (day from days) days,Extract (day from total_days) total_days \n" + 
				"   \n" + 
				"From   \n" + 
				"(    \n" + 
				"select  "+commissionInvOrg //i.ad_org_id"
				+ " ,i.c_activity_id,i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp  \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty    \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt    \n" + 
				"	,sum(coalesce(case when line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc     \n" + 
				"	,(((Select enddate from C_Period where C_Period_ID=1000354))-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID=1000354))) as date)))+interval '1 day' days \n" + 
				"	,((date_trunc('year',((Select enddate from C_Period where C_Period_ID=1000354)+ '1 year'::interval))::date)-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID=1000354))) as date))) total_days \n" + 
				" \n" + 
				"   \n" + 
				" \n" + 
				"from    c_invoice i    \n" + 
				"	join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)    \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)    \n" + 
				"   join c_bpartner bp on (bp.c_bpartner_id=i.c_bpartner_id)\n"+
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)\n"+
				" 	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) "+

				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				" and i.C_BPartner_ID="+bpartner_ID+"   \n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065)   \n" + 
				"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))   \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text    \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end)  \n" + 
				" \n" + 
				"  and not exists \n" + 
				"	(Select distinct 'Credit' \n" + 
				"	\n" + 
				"	from 	T_BPartner_terms t \n" + 
				"	Join T_BPartner_termsLine tl on (t.T_BPartner_terms_ID = tl.T_BPartner_terms_ID)\n" + 
				"\n" + 
				"	where 	t.recordType='TT' and treadterms='Credit'\n" + 
				"		and i.dateinvoiced between startdate and coalesce(enddate,(Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))\n" + 
				"		and t.docstatus='CO'\n" + 
				"		and c_bpartner_id=i.c_bpartner_id\n" + 
				"		and tl.C_Activity_ID = i.C_Activity_ID\n" + 
				"		\n" + 
				"	)"+"\n" + 
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name ,comInvOrg_ID,i.c_activity_id \n" + 
				"order by i.c_invoice_id  \n" + 
				" \n" + 
				")a   \n" + 
				"   \n" + 
				"group by c_invoice_id,bpartner_id,bp_id,bp,dateinvoiced,days,total_days,comInvOrg_ID,c_activity_id\n" + 
				"order by bpartner_id   \n" + 
				")inv "+
				//+ " on (inv.bpartner_id = excl.customer_id and (inv.dateinvoiced between excl.startdate and excl.enddate)"
				//+ " and inv.c_activity_id = excl.c_activity_id)  \n" + 
				" \n" + 
				"group by days,total_days,comInvOrg_ID,c_activity_id) p" + 
				" Full Join "
				+ " ("
				+ "Select 	ad_orgTrx_id,c_activity_id \n" + 
						"\n" + 
						"from 	T_FeedComProvision fd\n" + 
						"	Join T_FeedComProvisionLine fdl on (fd.T_FeedComProvision_ID = fdl.T_FeedComProvision_ID)\n" + 
						"	Join C_Period p on (p.C_Period_ID = fd.C_Period_ID)\n" + 
						"\n" + 
						"where C_BPartner_ID="+bpartner_ID+" and provision_type='AnnualCommissionProvision' \n"+
						"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")\n" + 
						" and (commisiontype='YearlyCashBP') \n"+
						" group by ad_orgTrx_id,c_activity_id \n"
				+ ") s on (s.ad_orgTrx_id = p.comInvOrg_ID and s.c_activity_id=p.c_activity_id) " 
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
				line.add(rs.getBigDecimal(5)); //currentQty_now
				line.add(rs.getInt(6)); //days
				line.add(rs.getInt(7)); //total_days

				confirmOrglist.add(line);
			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
			msg="@Error@ "+e.getMessage();
			
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return confirmOrglist;
	}
	
	private BigDecimal getTotalCommissionAmt(int bpartner_ID,String commissionType,int org_id,int activity_id,int type) 
	{
		
		BigDecimal amt=Env.ZERO; 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		

		if(type == 1) {
			sql = " Select 	coalesce(sum(commissionAmt),0) as total_commissionAmt\n" + 
					"\n" + 
					"from 	T_FeedComProvision fd\n" + 
					"	Join C_Period p on (p.C_Period_ID = fd.C_Period_ID)\n" + 
					"\n" + 
					"where C_BPartner_ID="+bpartner_ID+" and provision_type='AnnualCommissionProvision'"
					+ " and commisionType = '"+commissionType+"'\n" + 
					"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")" + 
					"" 
				;
		}
		else if(type == 2) {
			sql = "Select 	coalesce(sum(fdl.commissionAmt),0) as total_commissionAmt\n" + 
					"\n" + 
					"from 	T_FeedComProvision fd\n" + 
					"	Join T_FeedComProvisionLine fdl on (fd.T_FeedComProvision_ID = fdl.T_FeedComProvision_ID)\n" + 
					"	Join C_Period p on (p.C_Period_ID = fd.C_Period_ID)\n" + 
					"\n" + 
					"where C_BPartner_ID="+bpartner_ID+" and provision_type='AnnualCommissionProvision' "
					+ " and commisionType = '"+commissionType+"'\n" + 
					"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")\n" + 
					"	and ad_orgTrx_id = "+org_id+" and c_activity_id = "+activity_id 
					;
		}
		else if(type == 3) {
			sql = "Select 	coalesce(sum(fdp.commissionAmt),0) as total_commissionAmt\n" + 
					"\n" + 
					"from 	T_FeedComProvision fd\n" + 
					"	Join T_FeedComProvisionLine fdl on (fd.T_FeedComProvision_ID = fdl.T_FeedComProvision_ID)\n" +
					" 	Join T_FeedComProvProdOrg fdp on (fdp.T_FeedComProvisionLine_ID = fdl.T_FeedComProvisionLine_ID)\n" + 
					"	Join C_Period p on (p.C_Period_ID = fd.C_Period_ID)\n" + 
					"\n" + 
					"where fd.C_BPartner_ID="+bpartner_ID+" and provision_type='AnnualCommissionProvision' "
					+ " and commisionType = '"+commissionType+"'\n" + 
					"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")\n" + 
					"	and fdp.ad_orgTrx_id = "+org_id+" and fdp.c_activity_id = "+activity_id 
					;
		}
				

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				amt=rs.getBigDecimal(1);
			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
			msg="@Error@ "+e.getMessage();
			
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return amt;
	}
	
	private ArrayList getBP_AnnualCommission() {
		ArrayList comList = new ArrayList();
		
		String ext_cond="";
		if(p_C_BPartner_ID >0)
			ext_cond=" and i.C_BPartner_ID = "+p_C_BPartner_ID;
		
		String sql =   " Select 	bpartner_id,currentQty,currentQty_now,totalSales,days,total_days\n" + 
				"	  \n" + 
				"\n" + 
				/*"	,case 	when round(currentQty,0) < 300 then 0.35  \n" + 
				"		when round(currentQty,0) >= 300 and round(currentQty,0) < 500 then 0.45\n" + 
				"		when round(currentQty,0) >= 500 and round(currentQty,0) < 700 then 0.50\n" + 
				"		when round(currentQty,0) >= 700 and round(currentQty,0) < 1000 then 0.60\n" + 
				"		when round(currentQty,0) >= 1000 and round(currentQty,0) < 1500 then 0.65\n" + 
				"		when round(currentQty,0) >= 1500 then 0.70 end as com_percent_salesVolume  \n" + 
				"	,case 	when round(currentQty,0) < 300 then (0.35* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 300 and round(currentQty,0) < 500 then (0.45* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 500 and round(currentQty,0) < 700 then (0.50* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 700 and round(currentQty,0) < 1000 then (0.60* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 1000 and round(currentQty,0) < 1500 then (0.65* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 1500 then (0.70* totalSales)/100 end as com_salesVolume  \n" + */
				//=====Blocked By Shusmita on 2026-05-03 for new policy
				/*
				"	,case 	when round(currentQty,0) >= 50 and round(currentQty,0) < 301 then 0.40  \n" + 
				"		when round(currentQty,0) >= 301 and round(currentQty,0) < 500 then 0.50\n" + 
				"		when round(currentQty,0) >= 500 and round(currentQty,0) < 700 then 0.55\n" + 
				"		when round(currentQty,0) >= 700 and round(currentQty,0) < 1000 then 0.65\n" + 
				"		when round(currentQty,0) >= 1000 and round(currentQty,0) < 1500 then 0.70\n" + 
				"		when round(currentQty,0) >= 1500 and round(currentQty,0) < 2000 then 0.75\n" + 
				"		when round(currentQty,0) >= 2000 then 0.80 else 0 end as com_percent_salesVolume  \n" + 
				"	,case 	when round(currentQty,0) >= 50 and round(currentQty,0) < 301 then (0.40* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 301 and round(currentQty,0) < 500 then (0.50* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 500 and round(currentQty,0) < 700 then (0.55* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 700 and round(currentQty,0) < 1000 then (0.65* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 1000 and round(currentQty,0) < 1500 then (0.70* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 1500 and round(currentQty,0) < 2000 then (0.75 * totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 2000 then (0.80* totalSales)/100 else 0 end as com_salesVolume  \n" + 
				"  \n" + */
				
				//====Added by Shusmita on 2026-05-03 for 2026 new policy

				"	,case 	when round(currentQty,0) >= 100 and round(currentQty,0) < 301 then 0.45  \n" + 
				"		when round(currentQty,0) >= 301 and round(currentQty,0) < 500 then 0.55\n" + 
				"		when round(currentQty,0) >= 500 and round(currentQty,0) < 700 then 0.60\n" + 
				"		when round(currentQty,0) >= 700 and round(currentQty,0) < 1000 then 0.70\n" + 
				"		when round(currentQty,0) >= 1000 and round(currentQty,0) < 1500 then 0.75\n" + 
				"		when round(currentQty,0) >= 1500 and round(currentQty,0) < 2000 then 0.80\n" + 
				"		when round(currentQty,0) >= 2000 and round(currentQty,0) < 2500 then 0.85\n" + 
				"		when round(currentQty,0) >= 2500 then 0.90 else 0 end as com_percent_salesVolume  \n" + 
				
				"	,case 	when round(currentQty,0) >= 100 and round(currentQty,0) < 301 then (0.45* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 301 and round(currentQty,0) < 500 then (0.55* totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 500 and round(currentQty,0) < 700 then (0.60* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 700 and round(currentQty,0) < 1000 then (0.70* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 1000 and round(currentQty,0) < 1500 then (0.75* totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 1500 and round(currentQty,0) < 2000 then (0.80 * totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 2000 and round(currentQty,0) < 2500 then (0.85 * totalSales)/100   \n" + 
				"		when round(currentQty,0) >= 2500 then (0.90* totalSales)/100 else 0 end as com_salesVolume  \n" + 
				
				//====End by Shusmita on 2026-05-03
				
				"  \n" + 
				"	,case 	when round(currentQty,0) < 600 and (growth >=25 and growth < 50 )then 0.20\n" + 
				"		when round(currentQty,0) < 600 and growth >=50 then 0.25 		  \n" + 
				"		when round(currentQty,0) >= 600 and round(currentQty,0) < 1200 and (growth >=20 and growth < 30 )then 0.20\n" + 
				"		when round(currentQty,0) >= 600 and round(currentQty,0) < 1200 and growth >=30 then 0.25		  \n" + 
				"		when round(currentQty,0) >= 1200 and round(currentQty,0) < 1800 and (growth >=10 and growth < 20 )then 0.20\n" + 
				"		when round(currentQty,0) >= 1200 and round(currentQty,0) < 1800 and growth >=20 then 0.25\n" + 
				"		when round(currentQty,0) >= 1800 then 0.20 else 0 end as com_percent_yearlyGrowth  \n" + 
				"  \n" + 
				"	,case 	when round(currentQty,0) < 600 and (growth >=25 and growth < 50 )then (0.20 * totalSales)/100  \n" + 
				"		when round(currentQty,0) < 600 and growth >=50 then (0.25 * totalSales)/100   		  \n" + 
				"		when round(currentQty,0) >= 600 and round(currentQty,0) < 1200 and (growth >=20 and growth < 30 )then (0.20 * totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 600 and round(currentQty,0) < 1200 and growth >=30 then (0.25 * totalSales)/100  		  \n" + 
				"		when round(currentQty,0) >= 1200 and round(currentQty,0) < 1800 and (growth >=10 and growth < 20 )then (0.20 * totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 1200 and round(currentQty,0) < 1800 and growth >=20 then (0.25 * totalSales)/100  \n" + 
				"		when round(currentQty,0) >= 1800 then (0.20 * totalSales)/100 else 0 end as com_yearlyGrowth  \n" +
				
				
				" ,oldQty \n"+
				"From   \n" + 
				"  \n" + 
				"(   \n" + 
				"  \n" + 
				"Select  bpartner_id,bp_id,bp ,sum(currentQty)/1000 currentQty_now\n" + 
				"	,(((sum(currentQty)/1000)*(Extract (day from total_days)))/(Extract (day from days)))::numeric currentQty,sum(linenetamt) linenetamt \n" + 
				"	,sum(trade_disc) as trade_disc   \n" + 
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales   \n" + 
				"	,sum(oldQty)/1000 as oldQty  \n" + 
				"	,case when (sum(oldQty)/1000) > 0 then (((sum(currentQty)/1000)-(sum(oldQty)/1000))/(sum(oldQty)/1000))*100 else 0 end as growth  \n" + 
				"	,Extract (day from days) days,Extract (day from total_days) total_days\n" + 
				"\n" + 
				" \n" + 
				"From   \n" + 
				" \n" + 
				"(   \n" + 
				"select  i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp \n" + 
				"	,sum(case when (dateinvoiced between date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") ) and il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty   \n" + 
				"	,sum(case when (dateinvoiced between date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") ) and il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt   \n" + 
				"	,sum(coalesce(case when (dateinvoiced between date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") ) and line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc   \n" + 
				"	,sum(case when (dateinvoiced between (date_trunc('year',(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date)- '1 year'::interval))::Timestamp) \n" + 
				"	and (date_trunc('year',(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date)))- '1 Day'::interval))  \n" + 
				"	and il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end ) as oldQty  \n" + 
				"	,(((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date)))+interval '1 day' days\n" + 
				"	,((date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")+ '1 year'::interval))::date)-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date))) total_days\n" + 
				"\n" + 
				"  \n" + 
				" \n" + 
				"from    c_invoice i   \n" + 
				"	join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)   \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)   \n" + 
				"	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)   \n" + 
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)\n"+
				" 	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) "+

				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065)  \n" + 
				"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")- '1 year'::interval))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")) \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text   \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end) \n" + 
				//"   and i.C_BPartner_ID=1000080 "+ //====need to delete
				" and not exists \n" + 
				"	(Select 1 from T_FeedComProvision f\n" + 
				"	 where 	provision_type = 'AnnualCommissionProvision' \n" + 
				"		and f.C_Period_ID="+p_C_Period_ID+"\n" + 
				"		and C_BPartner_ID=i.c_bpartner_id\n" + 
				"		and (commisiontype='YearlySalesVolume' or commisiontype='YearlyGrowth'))"+
				" \n" + 
				ext_cond+"\n "+
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name \n" + 
				"order by i.c_invoice_id \n" + 
				")a   \n" + 
				
				" \n" + 
				"group by bpartner_id,bp_id,bp,days,total_days\n" + 
				"   \n" + 
				"order by bpartner_id   \n" + 
				")main   "
				+ " where round(currentQty,0) >= 50 or (round(currentQty,0) < 600 and growth >=25)\n"  
				+ " or " + 
				"	exists \n" + 
				"	( Select distinct 1	\n" + 
				"	from 	T_FeedComProvision f\n" + 
				"		Join T_FeedComProvisionLine fl on (f.T_FeedComProvision_ID = fl.T_FeedComProvision_ID)\n" + 
				"		Join C_Period p on (p.C_Period_ID = f.C_Period_ID)\n" + 
				"		\n" + 
				"	where	provision_type = 'AnnualCommissionProvision' "
				+ " and f.C_BPartner_ID=main.bpartner_id\n" +
				" and (commisiontype='YearlySalesVolume' or commisiontype='YearlyGrowth') \n"+
				"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")" + 
				"	) \n"+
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
				line.add(rs.getInt(1)); //bpartner_id
				line.add(rs.getBigDecimal(2)); //currentQty
				line.add(rs.getBigDecimal(3)); //currentQty_now
				line.add(rs.getBigDecimal(4)); //totalSales
				line.add(rs.getInt(5)); //days
				line.add(rs.getInt(6)); //totalDays
				line.add(rs.getBigDecimal(7)); //com_percent_salesVolume
				line.add(rs.getBigDecimal(8)); //com_salesVolume
				line.add(rs.getBigDecimal(9)); //com_percent_yearlyGrowth
				line.add(rs.getBigDecimal(10)); //com_yearlyGrowth
				line.add(rs.getBigDecimal(11)); //oldQty

				comList.add(line);
			
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
			msg="@Error@ "+e.getMessage();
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
		
		/*String sql ="Select 	customer_id,sum(coalesce(currentQty,0)) currentQty,sum(currentQty_now) currentQty_now\n" + 
				"	,sum(coalesce(totalSales,0)) totalSales,days,total_days \n" + 
				/*"	,case 	when round(sum(coalesce(currentQty,0)),0) < 1200 then 0.35\n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then 0.40\n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then 0.45 end as com_exclusive_percent\n" + 
				"		 			 \n" + 
				"	,case 	when round(sum(coalesce(currentQty,0)),0) < 1200 then (0.35* sum(coalesce(totalSales,0)))/100  \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then (0.40* sum(coalesce(totalSales,0)))/100  \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then (0.45* sum(coalesce(totalSales,0)))/100 end as com_exclusive \n" + 
				*/
		/*
				"	,case 	when round(sum(coalesce(currentQty,0)),0) < 1200 then 0.35\n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then 0.40\n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then 0.45 end as com_exclusive_percent\n" + 
				"		 			 \n" + 
				"	,case 	when round(sum(coalesce(currentQty,0)),0) < 1200 then (0.35* sum(coalesce(totalSales,0)))/100  \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then (0.40* sum(coalesce(totalSales,0)))/100  \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then (0.45* sum(coalesce(totalSales,0)))/100 end as com_exclusive \n" + 
				" \n" + 
				"from \n" + 
				" \n" + 
				"(Select customer_id,startDate,recordType,c_activity_id \n" + 
				" ,case when enddate is null then (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") else enddate end as enddate \n"+
				"from 	T_BPartner_termsLine  \n" + 
				"where 	recordType='ET' and exclucivity='Y' \n" + 
				" 	and (case when enddate is null then (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") else enddate end) >= (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp)\n" + 
				"order by customer_id \n" + 
				") excl \n" + 
				" join \n" + 
				"(     \n" + 
				"Select  c_invoice_id,dateinvoiced,bpartner_id,bp_id,bp,c_activity_id	\n" + 
				"	,sum(currentQty)/1000 currentQty_now\n" + 
				"	,(((sum(currentQty)/1000)*(Extract (day from total_days)))/(Extract (day from days)))::numeric currentQty"
				+ " ,sum(linenetamt) linenetamt \n" + 
				"	,sum(trade_disc) as trade_disc   \n" + 
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales   \n" + 
				"	,Extract (day from days) days,Extract (day from total_days) total_days\n" + 
				"  \n" + 
				"From  \n" + 
				"(  \n" + 
				"\n" + 
				"select  i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp,i.c_activity_id \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty   \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt   \n" + 
				"	,sum(coalesce(case when line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc    \n" + 
				"	,(((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date)))+interval '1 day' days\n" + 
				"	,((date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")+ '1 year'::interval))::date)-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date))) total_days\n" + 
				"\n" + 
				"  \n" + 
				" \n" + 
				"from    c_invoice i   \n" + 
				"	join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)   \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)   \n" + 
				"	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)   \n" + 
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)\n"+
				" 	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) "+

				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065)  \n" + 
				"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text   \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end) \n" + 
				//" and i.C_BPartner_ID=1000080 "+ //===need to Delete
				" \n" + 
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name,i.c_activity_id \n" + 
				"order by i.c_invoice_id \n" + 
				" \n" + 
				")a  \n" + 
				"  \n" + 
				"group by c_invoice_id,bpartner_id,bp_id,bp,dateinvoiced,days,total_days,c_activity_id\n" + 
				"order by bpartner_id  \n" + 
				")inv on (inv.bpartner_id = excl.customer_id and (inv.dateinvoiced between excl.startdate and excl.enddate)"
				+ "	and inv.c_activity_id = excl.c_activity_id) \n" + 
				" \n" + 
				"group by customer_id,days,total_days ";*/
		
		String ext_cond="";
		if(p_C_BPartner_ID >0)
			ext_cond=" and i.C_BPartner_ID = "+p_C_BPartner_ID;
		String p_ext_cond="";
		if(p_C_BPartner_ID >0)
			p_ext_cond=" and fd.C_BPartner_ID = "+p_C_BPartner_ID;
		
		String sql = " Select 	coalesce(bpartner_id,c.C_BPartner_ID) bpartner_id,coalesce(currentQty,0) currentQty\n" + 
				"	,coalesce(currentQty_now,0) currentQty_now\n" + 
				"	,coalesce(totalSales,0) totalSales,coalesce(days,0) days,coalesce(total_days,0) total_days\n" + 
				"	,coalesce(com_exclusive_percent,0) com_exclusive_percent\n" + 
				"	,coalesce(com_exclusive,0) com_exclusive\n" + 
				" From \n "
				+ " ("
				+ "Select 	bpartner_id,sum(coalesce(currentQty,0)) currentQty,sum(currentQty_now) currentQty_now\n" + 
				"	,sum(coalesce(totalSales,0)) totalSales,days,total_days \n" + 
				"\n" + 
				//===Added the condition  round(sum(coalesce(currentQty,0)),0) >= 240 and by shusmita on 13-01-2026 as suggested by Shohorab bhaia
				//===blocked by Shusmita on 2026-05-03
				
				/*"	,case 	when round(sum(coalesce(currentQty,0)),0) >= 240 and round(sum(coalesce(currentQty,0)),0) < 1200 then 0.40\n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then 0.45\n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then 0.50 end as com_exclusive_percent\n" + 
				"		 			 \n" + 
				"	,case 	when round(sum(coalesce(currentQty,0)),0) >= 240 and round(sum(coalesce(currentQty,0)),0) < 1200 then (0.40* sum(coalesce(totalSales,0)))/100  \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then (0.45* sum(coalesce(totalSales,0)))/100  \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then (0.50* sum(coalesce(totalSales,0)))/100 end as com_exclusive \n" + 
				" \n" + */
				
				//===Added by Shusmita on 2026-05-03 for new policy 2026

				"	,case 	when round(sum(coalesce(currentQty,0)),0) >= 100 and round(sum(coalesce(currentQty,0)),0) < 1200 then 0.40\n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then 0.45\n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then 0.50 end as com_exclusive_percent\n" + 
				"		 			 \n" + 
				"	,case 	when round(sum(coalesce(currentQty,0)),0) >= 100 and round(sum(coalesce(currentQty,0)),0) < 1200 then (0.40* sum(coalesce(totalSales,0)))/100  \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then (0.45* sum(coalesce(totalSales,0)))/100  \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then (0.50* sum(coalesce(totalSales,0)))/100 end as com_exclusive \n" + 
				" \n" + 
				
				"from \n" + 
				" \n" + 				
				"(     \n" + 
				"Select  c_invoice_id,dateinvoiced,bpartner_id,bp_id,bp,c_activity_id	\n" + 
				"	,sum(currentQty)/1000 currentQty_now\n" + 
				"	,(((sum(currentQty)/1000)*(Extract (day from total_days)))/(Extract (day from days)))::numeric currentQty"
				+ " ,sum(linenetamt) linenetamt \n" + 
				"	,sum(trade_disc) as trade_disc   \n" + 
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales   \n" + 
				"	,Extract (day from days) days,Extract (day from total_days) total_days\n" + 
				"  \n" + 
				"From  \n" + 
				"(  \n" + 
				"\n" + 
				"select  i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp,i.c_activity_id \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty   \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt   \n" + 
				"	,sum(coalesce(case when line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc    \n" + 
				"	,(((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date)))+interval '1 day' days\n" + 
				"	,((date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")+ '1 year'::interval))::date)-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date))) total_days\n" + 
				"\n" + 
				"  \n" + 
				" \n" + 
				"from    c_invoice i   \n" + 
				"	join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)   \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)   \n" + 
				"	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)   \n" + 
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)"+
				" 	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) "+

				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065)  \n" + 
				"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text   \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end) \n" + 
				" and not exists \n" + 
				"	(Select 1 from T_FeedComProvision f\n" + 
				"	 where 	provision_type = 'AnnualCommissionProvision' \n" + 
				"		and f.C_Period_ID="+p_C_Period_ID+"\n" + 
				"		and C_BPartner_ID=i.c_bpartner_id\n" + 
				"		and commisiontype='YearlyExclusiveBP')"+
				"  and exists \n" + 
				"	(Select distinct 1 \n" + 
				"	\n" + 
				"	from 	T_BPartner_terms t \n" + 
				"	Join T_BPartner_termsLine tl on (t.T_BPartner_terms_ID = tl.T_BPartner_terms_ID)\n" + 
				"\n" + 
				"	where 	t.recordType='ET' and exclucivity='Y' \n" + 
				"		and i.dateinvoiced between startdate and coalesce(enddate,(Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))\n" + 
				"		and t.docstatus='CO'\n" + 
				"		and c_bpartner_id=i.c_bpartner_id\n" + 
				"		and tl.C_Activity_ID = i.C_Activity_ID\n" + 
				"		\n" + 
				"	)"+
				ext_cond+
				" \n" + 
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name,i.c_activity_id \n" + 
				"order by i.c_invoice_id \n" + 
				" \n" + 
				")a  \n" + 
				"  \n" + 
				"group by c_invoice_id,bpartner_id,bp_id,bp,dateinvoiced,days,total_days,c_activity_id\n" + 
				"order by bpartner_id  \n" + 
				")inv "+
				" \n" + 
				"group by bpartner_id,days,total_days ) p"
				+ " \n "
				+" Full Join " + 
				"\n" + 
				"(\n" + 
				"Select 	C_BPartner_ID,sum(fdl.commissionAmt) commissionAmt\n" + 
				"from 	T_FeedComProvision fd\n" + 
				"	Join T_FeedComProvisionLine fdl on (fd.T_FeedComProvision_ID = fdl.T_FeedComProvision_ID) \n" + 
				"	Join C_Period p on (p.C_Period_ID = fd.C_Period_ID)\n" + 
				" where 	provision_type = 'AnnualCommissionProvision' \n" + 
				"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")\n" + 
				"	and commisiontype='YearlyExclusiveBP'\n" + 
				//"	and fd.C_BPartner_ID = 1023782\n" + 
				p_ext_cond+"\n"+
				"	and not exists \n" + 
				"	(Select 1 from T_FeedComProvision f\n" + 
				"	 where 	provision_type = 'AnnualCommissionProvision' \n" + 
				"		and f.C_Period_ID="+p_C_Period_ID+"\n" + 
				"		and C_BPartner_ID=fd.c_bpartner_id\n" + 
				"		and commisiontype='YearlyExclusiveBP')  \n" + 
				"group by C_BPartner_ID\n" + 
				") c on (c.C_BPartner_ID = p.bpartner_id)  ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
 			///pstmt.setInt (1,p_C_Period_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				Vector line=new Vector();
				line.add(rs.getInt(1)); //bpartner_id
				line.add(rs.getBigDecimal(2)); //currentQty
				line.add(rs.getBigDecimal(3)); //currentQty_now
				line.add(rs.getBigDecimal(4)); //totalSales
				line.add(rs.getInt(5)); //days
				line.add(rs.getInt(6)); //totalDays
				line.add(rs.getBigDecimal(7)); //com_exclusive_percent
				line.add(rs.getBigDecimal(8)); //com_exclusive

				comList.add(line);
			
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
			msg="@Error@ "+e.getMessage();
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
		
		String ext_cond="";
		if(p_C_BPartner_ID >0)
			ext_cond=" and i.C_BPartner_ID = "+p_C_BPartner_ID;
		
		String p_ext_cond="";
		if(p_C_BPartner_ID >0)
			p_ext_cond=" and fd.C_BPartner_ID = "+p_C_BPartner_ID;
		
		String sql =" Select 	coalesce(bpartner_id,c.C_BPartner_ID) bpartner_id,coalesce(currentQty,0) currentQty\n" + 
				"	,coalesce(currentQty_now,0) currentQty_now\n" + 
				"	,coalesce(totalSales,0) totalSales,coalesce(days,0) days,coalesce(total_days,0) total_days\n" + 
				"	,coalesce(com_cashBP_percent,0) com_cashBP_percent\n" + 
				"	,coalesce(com_cashBP,0) com_cashBP\n" + 
				"\n" + 
				"from \n "
				+ " ("
				+ "Select 	bpartner_id,sum(coalesce(currentQty,0)) currentQty,sum(currentQty_now) currentQty_now\n" + 
				"	,sum(coalesce(totalSales,0)) totalSales,days,total_days \n" + 
				"\n" + 
				/*"	,case 	when round(sum(coalesce(currentQty,0)),0) < 300 then 0.80 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 300 and round(sum(coalesce(currentQty,0)),0) < 600 then 1 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 600 and round(sum(coalesce(currentQty,0)),0) < 1200 then 1.30 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then 1.40 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then 1.50 end as com_cashBP_percent\n" + 

				"\n" + 
				"	,case 	when round(sum(coalesce(currentQty,0)),0) < 300 then (0.80* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 300 and round(sum(coalesce(currentQty,0)),0) < 600 then (1* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 600 and round(sum(coalesce(currentQty,0)),0) < 1200 then (1.30* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1800 then (1.40* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 then (1.50* sum(coalesce(totalSales,0)))/100 end as com_cashBP\n" + */
				
				//====Blocked by Shusmita on 2026-05-03 for new policy
				
				/*"	,case 	when round(sum(coalesce(currentQty,0)),0) < 300 then 1.00 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 300 and round(sum(coalesce(currentQty,0)),0) < 600 then 1.15 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 600 and round(sum(coalesce(currentQty,0)),0) < 800 then 1.35 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 800 and round(sum(coalesce(currentQty,0)),0) < 1200 then 1.40 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1600 then 1.45 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1600 and round(sum(coalesce(currentQty,0)),0) < 1800 then 1.50 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 and round(sum(coalesce(currentQty,0)),0) < 2000 then 1.55 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 2000 and round(sum(coalesce(currentQty,0)),0) < 2500 then 1.60 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 2500 then 1.65 end as com_cashBP_percent\n" + 

				"\n" + 
				"	,case 	when round(sum(coalesce(currentQty,0)),0) < 300 then (1.00*sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 300 and round(sum(coalesce(currentQty,0)),0) < 600 then (1.15* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 600 and round(sum(coalesce(currentQty,0)),0) < 800 then (1.35* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 800 and round(sum(coalesce(currentQty,0)),0) < 1200 then (1.40* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1600 then (1.45* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1600 and round(sum(coalesce(currentQty,0)),0) < 1800 then (1.50* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 and round(sum(coalesce(currentQty,0)),0) < 2000 then (1.55* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 2000 and round(sum(coalesce(currentQty,0)),0) < 2500 then (1.60* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 2500 then (1.65* sum(coalesce(totalSales,0)))/100 end as com_cashBP\n" + 				
				" \n" + */
				
				//====Added by Shusmita on 2026-05-03 for new policy
				
				"	,case 	when round(sum(coalesce(currentQty,0)),0) < 300 then 1.15 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 300 and round(sum(coalesce(currentQty,0)),0) < 600 then 1.30 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 600 and round(sum(coalesce(currentQty,0)),0) < 800 then 1.50 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 800 and round(sum(coalesce(currentQty,0)),0) < 1200 then 1.55 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1600 then 1.60 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1600 and round(sum(coalesce(currentQty,0)),0) < 1800 then 1.65 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 and round(sum(coalesce(currentQty,0)),0) < 2000 then 1.70 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 2000 and round(sum(coalesce(currentQty,0)),0) < 2500 then 1.75 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 2500 then 1.80 end as com_cashBP_percent\n" + 
				
				"\n" + 
				"	,case 	when round(sum(coalesce(currentQty,0)),0) < 300 then (1.15*sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 300 and round(sum(coalesce(currentQty,0)),0) < 600 then (1.30* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 600 and round(sum(coalesce(currentQty,0)),0) < 800 then (1.50* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 800 and round(sum(coalesce(currentQty,0)),0) < 1200 then (1.55* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1200 and round(sum(coalesce(currentQty,0)),0) < 1600 then (1.60* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1600 and round(sum(coalesce(currentQty,0)),0) < 1800 then (1.65* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 1800 and round(sum(coalesce(currentQty,0)),0) < 2000 then (1.70* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 2000 and round(sum(coalesce(currentQty,0)),0) < 2500 then (1.75* sum(coalesce(totalSales,0)))/100 \n" + 
				"		when round(sum(coalesce(currentQty,0)),0) >= 2500 then (1.80* sum(coalesce(totalSales,0)))/100 end as com_cashBP\n" + 				
				" \n" + 
				
				"from \n" + 
				" \n" + 
				/*"(Select customer_id,startDate,recordType,c_activity_id \n" + 
				" ,case when enddate is null then (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") else enddate end as enddate \n"+
				"from 	T_BPartner_termsLine  \n" + 
				"where 	recordType='TT' and treadterms='Cash' \n" + 
				" 	and (case when enddate is null then (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+") else enddate end) >= (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp)\n" + 
				"\n"+
				"order by customer_id \n" + 
				") excl \n" + 
				" join \n" + */
				"(     \n" + 
				"Select  c_invoice_id,dateinvoiced,bpartner_id,bp_id,bp,c_activity_id	\n" + 
				"	,sum(currentQty)/1000 currentQty_now\n" + 
				"	,(((sum(currentQty)/1000)*(Extract (day from total_days)))/(Extract (day from days)))::numeric currentQty"
				+ " ,sum(linenetamt) linenetamt \n" + 
				"	,sum(trade_disc) as trade_disc   \n" + 
				"	,sum(linenetamt)+ sum(trade_disc) as totalSales   \n" + 
				"	,Extract (day from days) days,Extract (day from total_days) total_days\n" + 
				"  \n" + 
				"From  \n" + 
				"(  \n" + 
				"\n" + 
				"select  i.c_invoice_id,dateinvoiced,i.c_bpartner_id as bpartner_id,bp.value as bp_id,bp.name as bp,i.c_activity_id \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then qtyinvoiced else 0 end) as currentQty   \n" + 
				"	,sum(case when il.m_product_id >0 and mp.productType='I' then linenetamt else 0 end) as linenetamt   \n" + 
				"	,sum(coalesce(case when line>=900000 and il.c_charge_id > 0 then linenetamt end,0)) as trade_disc    \n" + 
				"	,(((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date)))+interval '1 day' days\n" + 
				"	,((date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")+ '1 year'::interval))::date)-(cast(date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))) as date))) total_days\n" + 
				"\n" + 
				"  \n" + 
				" \n" + 
				"from    c_invoice i   \n" + 
				"	join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)   \n" + 
				"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)   \n" + 
				"	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)   \n" + 
				"   join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)"+
				" 	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) "+

				" \n" + 
				"where 	i.ad_client_id = 1000000 and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n"
				+ " and lower(bpg.name) like '%agent%' and bp.isActive='Y'  \n" + 
				"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065)  \n" + 
				"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text   \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end) \n" + 
				//" and i.C_BPartner_ID=1000080 "+ //===need to Delete
				" and not exists \n" + 
				"	(Select 1 from T_FeedComProvision f\n" + 
				"	 where 	provision_type = 'AnnualCommissionProvision' \n" + 
				"		and f.C_Period_ID="+p_C_Period_ID+"\n" + 
				"		and C_BPartner_ID=i.c_bpartner_id\n" + 
				"		and commisiontype='YearlyCashBP')"+
				"  and not exists \n" + 
				"	(Select distinct 'Credit' \n" + 
				"	\n" + 
				"	from 	T_BPartner_terms t \n" + 
				"	Join T_BPartner_termsLine tl on (t.T_BPartner_terms_ID = tl.T_BPartner_terms_ID)\n" + 
				"\n" + 
				"	where 	t.recordType='TT' and treadterms='Credit'\n" + 
				"		and i.dateinvoiced between startdate and coalesce(enddate,(Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))\n" + 
				"		and t.docstatus='CO'\n" + 
				"		and c_bpartner_id=i.c_bpartner_id\n" + 
				"		and tl.C_Activity_ID = i.C_Activity_ID\n" + 
				"		\n" + 
				"	)"+"\n" + 
				ext_cond+

				" \n" + 
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name,i.c_activity_id \n" + 
				"order by i.c_invoice_id \n" + 
				" \n" + 
				")a  \n" + 
				"  \n" + 
				"group by c_invoice_id,bpartner_id,bp_id,bp,dateinvoiced,days,total_days,c_activity_id\n" + 
				"order by bpartner_id  \n" + 
				")inv "+
			//	+ " on (inv.bpartner_id = excl.customer_id and (inv.dateinvoiced between excl.startdate and excl.enddate)"
			//	+ "	and inv.c_activity_id = excl.c_activity_id) \n" + 
				" \n" + 
				"group by bpartner_id,days,total_days) p"
				+ " \n" + 
				"Full Join\n" + 
				"\n" + 
				"(\n" + 
				"Select 	C_BPartner_ID,sum(fdl.commissionAmt) commissionAmt\n" + 
				"from 	T_FeedComProvision fd\n" + 
				"	Join T_FeedComProvisionLine fdl on (fd.T_FeedComProvision_ID = fdl.T_FeedComProvision_ID) \n" + 
				"	Join C_Period p on (p.C_Period_ID = fd.C_Period_ID)\n" + 
				" where 	provision_type = 'AnnualCommissionProvision' \n" + 
				"	and p.C_Year_ID = (Select C_Year_ID from C_Period where C_Period_ID = "+p_C_Period_ID+")\n" + 
				"	and commisiontype='YearlyCashBP'\n" + 
				//"	and fd.C_BPartner_ID = 1023782\n" + 
				p_ext_cond+"\n"+
				"	and not exists \n" + 
				"	(Select 1 from T_FeedComProvision f\n" + 
				"	 where 	provision_type = 'AnnualCommissionProvision' \n" + 
				"		and f.C_Period_ID="+p_C_Period_ID+"\n" + 
				"		and C_BPartner_ID=fd.c_bpartner_id\n" + 
				"		and commisiontype='YearlyCashBP')  \n" + 
				"group by C_BPartner_ID\n" + 
				") c on (c.C_BPartner_ID = p.bpartner_id)  "; //";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
 			///pstmt.setInt (1,p_C_Period_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ()) {
				Vector line=new Vector();
				line.add(rs.getInt(1)); //bpartner_id
				line.add(rs.getBigDecimal(2)); //currentQty
				line.add(rs.getBigDecimal(3)); //currentQty_now
				line.add(rs.getBigDecimal(4)); //totalSales
				line.add(rs.getInt(5)); //days
				line.add(rs.getInt(6)); //totalDays
				line.add(rs.getBigDecimal(7)); //com_cashBP_percent
				line.add(rs.getBigDecimal(8)); //com_cashBP

				comList.add(line);
			
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
			msg="@Error@ "+e.getMessage();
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
				//"	and (i.dateinvoiced  between  (Select startdate from C_Period where C_Period_ID="+p_C_Period_ID+") and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text  \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end)\n" + // not in (1001863,1001864) 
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
	
	private BigDecimal getPaidCashCommissionAmt(int bpartner_ID,int org_id,int activity_id) 
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		BigDecimal amt=Env.ZERO; 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;	
		
		String extraCond="";
		
		if(activity_id > 0) {
			extraCond=" and i.C_Activity_ID = "+activity_id;
		}
		else {
			extraCond=" and i.C_Activity_ID in (1000004,1000010,1000035,1000065)";
		}
		
		if(org_id > 0) {
			//extraCond=extraCond+" and i.AD_Org_ID = "+org_id;
			extraCond=extraCond+" and (case 	when "+org_id+"=1000093 then i.ad_org_id in (select parent_under_org(1000049))   \n" + //--Gojaria Feed Sales 
					"		when "+org_id+"=1000393 then i.ad_org_id in(select parent_under_org(1000393)) \n" + // --Jayson Feed Mills (Rental)
					" 		when "+org_id+"=1000364 then i.ad_org_id in(select parent_under_org(1000364))  \n" + //--Lion Feed Mills (Rental)
					"		when "+org_id+"=1000247 then i.ad_org_id in(select parent_under_org(1000134)) \n" + // --Sagorika Poultry Feed Sales
					"		when "+org_id+"=1000252 then i.ad_org_id in(select parent_under_org(1000200))  \n" + //--Sagorika Fish Feed Sales
					"		when "+org_id+"=1000221 then i.ad_org_id in(select parent_under_org(1000028)) \n" + // --Thakurgaon Feed Sales
					"		when "+org_id+"=1000413 then i.ad_org_id in(select parent_under_org(1000336)) \n" + // --Sreemangal Feed Sales
					"	else i.AD_Org_ID = "+org_id+" end)\n" ;
		}
		
		/*String commissionInvOrg=" case 	when "+org_id+"=1000093 then i.ad_org_id in (select parent_under_org(1000049))   \n" + //--Gojaria Feed Sales 
				"		when "+org_id+"=1000393 then i.ad_org_id in(select parent_under_org(1000393)) \n" + // --Jayson Feed Mills (Rental)
				" 		when "+org_id+"=1000364 then i.ad_org_id in(select parent_under_org(1000364))  \n" + //--Lion Feed Mills (Rental)
				"		when "+org_id+"=1000247 then i.ad_org_id in(select parent_under_org(1000134)) \n" + // --Sagorika Poultry Feed Sales
				"		when "+org_id+"=1000252 then i.ad_org_id in(select parent_under_org(1000200))  \n" + //--Sagorika Fish Feed Sales
				"		when "+org_id+"=1000221 then i.ad_org_id in(select parent_under_org(1000028)) \n" + // --Thakurgaon Feed Sales
				"		when "+org_id+"=1000413 then i.ad_org_id in(select parent_under_org(1000336)) \n" + // --Sreemangal Feed Sales
				"	else i.AD_Org_ID = "+org_id+" end as comInvOrg_ID\n" ;*/

		sql = " Select  coalesce(sum(coalesce(linenetamt*(-1),0)),0) as trade_disc     \n" + 
					"	\n" + 
					"from    c_invoice i    \n" + 
					"	join c_invoiceline il on(i.c_invoice_id = il.c_invoice_id)    \n" + 
					"	join c_doctype dt on (i.c_doctype_id = dt.c_doctype_id)    \n" + 
					"	join c_bpartner bp on (i.c_bpartner_id = bp.c_bpartner_id)    \n" + 
					"	join c_bp_group bpg on (bp.c_bp_group_id=bpg.c_bp_group_id)\n" + 
					"	Left join M_Product mp on(mp.M_Product_id = il.M_Product_id) \n" + 
					"\n" + 
					"where 	i.ad_client_id = "+AD_Client_ID
					+ " and i.issotrx = 'Y' and i.docstatus in('CO','CL') \n" + 
					"	and line>=900000 and i.C_BPartner_ID="+bpartner_ID+"\n" + 
					"	and lower(bpg.name) like '%agent%' and bp.isActive='Y'   \n" + 
					//"	and i.C_Activity_ID in (1000004,1000010,1000035,1000065)   \n" + 
					extraCond+"\n"+
					"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp) \n" + 
					"		and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))   \n" + 
					"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text    \n" + 
					"	and  il.c_charge_id = 1000937 \n" 
					/*+"  and not exists \n" + 
					"	(Select distinct 'Credit' \n" + 
					"	\n" + 
					"	from 	T_BPartner_terms t \n" + 
					"	Join T_BPartner_termsLine tl on (t.T_BPartner_terms_ID = tl.T_BPartner_terms_ID)\n" + 
					"\n" + 
					"	where 	t.recordType='TT' and treadterms='Credit'\n" + 
					"		and i.dateinvoiced between startdate and coalesce(enddate,(Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))\n" + 
					"		and t.docstatus='CO'\n" + 
					"		and c_bpartner_id=i.c_bpartner_id\n" + 
					"		and tl.C_Activity_ID = i.C_Activity_ID\n" + 
					"		\n" + 
					"	)"+"\n" */
				;

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				amt=rs.getBigDecimal(1);
			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
			msg="@Error@ "+e.getMessage();
			
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return amt;
	}
	
	private ArrayList getProdOrgActivityWiseSales_CashExcl(int bpartner_ID,int org_ID,int activity_ID,String type) 
	{		
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		

		if(type.equals("CashBP"))
		{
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
				//"	and (i.dateinvoiced  between  (Select startdate from C_Period where C_Period_ID="+p_C_Period_ID+") and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text  \n" + 
				"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end)\n" + // not in (1001863,1001864) 
				"   and not exists \n" + 
				"	(Select distinct 'Credit'\n" + 
				"	\n" + 
				"	from 	T_BPartner_terms t \n" + 
				"	Join T_BPartner_termsLine tl on (t.T_BPartner_terms_ID = tl.T_BPartner_terms_ID)\n" + 
				"\n" + 
				"	where 	t.recordType='TT' and treadterms='Credit'\n" + 
				"		and i.dateinvoiced between startdate and coalesce(enddate,(Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))\n" + 
				"		and t.docstatus='CO'\n" + 
				"		and c_bpartner_id=i.c_bpartner_id\n" + 
				"		and tl.C_Activity_ID = i.C_Activity_ID\n" + 
				"		\n" + 
				"	)"+
				
				"\n" + 
				"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name,product_org_id,i.c_activity_id\n" + 
				"order by i.c_invoice_id\n" + 
				")a  \n" + 
				"\n" + 
				"group by bpartner_id,bp_id,bp ,product_org_id,c_activity_id\n" + 
				"order by bpartner_id  " 
				;
		}
		else if(type.equals("ExclusiveBP")) {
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
					//"	and (i.dateinvoiced  between  (Select startdate from C_Period where C_Period_ID="+p_C_Period_ID+") and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
					"	and (i.dateinvoiced  between  (date_trunc('year',((Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+")))::Timestamp) and (Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))  \n" + 
					"	and charat(dt.docbasetype::character varying, 3)::text != 'C'::text  \n" + 
					"	and (case when il.c_charge_id > 0 then il.c_charge_id in (1001862,1000505,1001861,1000504) else true end)\n" + // not in (1001863,1001864) 
					"   and  exists \n" + 
					"	(Select distinct 1 \n" + 
					"	\n" + 
					"	from 	T_BPartner_terms t \n" + 
					"	Join T_BPartner_termsLine tl on (t.T_BPartner_terms_ID = tl.T_BPartner_terms_ID)\n" + 
					"\n" + 
					"	where 	t.recordType='ET' and exclucivity='Y' \n" + 
					"		and i.dateinvoiced between startdate and coalesce(enddate,(Select enddate from C_Period where C_Period_ID="+p_C_Period_ID+"))\n" + 
					"		and t.docstatus='CO'\n" + 
					"		and c_bpartner_id=i.c_bpartner_id\n" + 
					"		and tl.C_Activity_ID = i.C_Activity_ID\n" + 
					"		\n" + 
					"	)"+
					
					"\n" + 
					"group by i.c_invoice_id,dateinvoiced,i.c_bpartner_id,bp.value,bp.name,product_org_id,i.c_activity_id\n" + 
					"order by i.c_invoice_id\n" + 
					")a  \n" + 
					"\n" + 
					"group by bpartner_id,bp_id,bp ,product_org_id,c_activity_id\n" + 
					"order by bpartner_id  " 
					;
		}
		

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