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
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Spliterator;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
//import org.compiere.model.X_T_SendSmsToSalesOfficer;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 
 */
public class SendSMSToSalesOfficers extends SvrProcess
{
	private Timestamp	p_Date = null;
	
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("dd1"))
				p_Date = (Timestamp)para[i].getParameter();
		}
	}	//	prepare
	
	int Client_ID=Env.getAD_Client_ID(Env.getCtx());
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms"; //JEnoki Server
	protected String doIt() throws Exception
	{
		String sqlperiod="select name from c_period where '"+p_Date+"' between startdate and enddate and ad_client_id="+Client_ID+" and periodno<=12";
		String periodname=DB.getSQLValueString(get_TrxName(), sqlperiod);
		int sent=sendConfirmationSMS();
		 if(sent==0)
		 {
			return "Target may not assigned for the month of: "+periodname+" , please check";
		 }
		 else
		 {
			return "Send sms: "+sent;
		 }
	}	//	doIt
	
	public int sendConfirmationSMS() throws SQLException, ParseException
	{
		int cnt=0;
		String mobileno="";
		//type:SalesTargetSms(STS)
		String type="STS";
		///'+8801%'
		StringBuffer sql1 = new StringBuffer("");
		sql1 = new StringBuffer("");
		sql1.append("Select territory,period,mobileno,terrOffID,territoryOfficer,broilertarget,broilerLift,broiler_over_under,layertarget,layerLift,layer_over_under,\n" + 
				"fishtarget,fishLift,fish_over_under,cattletarget,cattleLift,cattle_over_under,\n" +
				"(broilertarget+layertarget+fishtarget+cattletarget) as totaltarget,(broilerLift+layerLift+fishLift+cattleLift) as totalsales,\n" + 
				"((broilerLift+layerLift+fishLift+cattleLift)-(broilertarget+layertarget+fishtarget+cattletarget)) totaldiff \n"+
				"from\n" + 
				"(\n" + 
				"Select period,territory,\n" + 
				//"(SELECT distinct max(bpl.Phone) FROM C_BPartner_Location bpl WHERE bpl.C_BPartner_ID= (select C_BPartner_ID from C_BPartner where value=terrOffID) AND bpl.IsActive='Y' AND bpl.Phone IS NOT NULL AND bpl.Phone LIKE '%01%' AND char_length(bpl.Phone)>=11 AND bpl.AD_Client_ID ="+Client_ID+" and officialmobilenumber1 is not null) as mobileno,\n" + 
				"terrOffID,territoryOfficer,broilerLift,broilertarget,(broilerLift-broilertarget) as broiler_over_under,\n" + 
				"layerLift,layertarget,(layerLift-layertarget) as layer_over_under,\n" + 
				"fishLift,fishtarget,(fishLift-fishtarget) as fish_over_under,\n" + 
				"cattleLift,cattletarget,(cattleLift-cattletarget) as cattle_over_under, phone as mobileno  \n" + 
				"\n" + 
				"from\n" + 
				"(Select  period,target.territory_ID\n" + 
				"	,territory,terrOffID,territoryOfficer,terrDesig,region\n" + 
				"	,sum(layertarget) layertarget,sum(broilertarget) broilertarget,sum(fishtarget) fishtarget\n" + 
				"	,sum(cattlefeedtarget) cattletarget \n" + 
				"	,sum(layertarget+broilertarget+fishtarget) as totalTarget\n" + 
				"	,sum(layerLift) layerLift,sum(broilerLift) broilerLift,sum(fishLift) fishLift,sum(cattleLift) cattleLift,\n" + 
				"	sum(broilerLift+layerLift+fishLift) as totalLift, phone \n" + 
				"\n" + 
				"From\n" + 
				"\n" + 
				"(Select	 period.name as period,region.name as region,salesOffice.name as salesOffice,terr.name as territory\n" + 
				"\n" + 
				"	,case when terrOff.value != rsm.value or  rsm.value is null then terrOff.value else '' end as terrOffID\n" + 
				"	,case when terrOff.value != rsm.value or  rsm.value is null then terrOff.name else '' end as territoryOfficer\n" + 
				"	,case when terrOff.value != rsm.value or  rsm.value is null then (Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=terrOff.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) else '' end as terrDesig\n" + 
				"\n" + 
				"	,case when rsm.value != sm.value  or  sm.value is null then rsm.value else '' end as rsmID\n" + 
				"	,case when rsm.value != sm.value  or  sm.value is null then rsm.name else '' end as rsm\n" + 
				"	,case when rsm.value != sm.value  or  sm.value is null then (Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=rsm.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) else '' end as rsmDesig\n" + 
				"\n" + 
				"	,case when layerCSO.value != smlayerCSO.value or smlayerCSO.value is null then layerCSO.value else '' end as layerCSOID\n" + 
				"	,case when layerCSO.value != smlayerCSO.value or smlayerCSO.value is null then layerCSO.name else '' end as layerCSO\n" + 
				"	,case when layerCSO.value != smlayerCSO.value or smlayerCSO.value is null then (Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=layerCSO.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) else '' end  as layerCSODesig\n" + 
				"\n" + 
				"	,case when fishCSO.value != smfishCSO.value or smfishCSO.value is null then fishCSO.value else '' end as fishCSOID\n" + 
				"	,case when fishCSO.value != smfishCSO.value or smfishCSO.value is null then fishCSO.name else '' end as fishCSO\n" + 
				"	,case when fishCSO.value != smfishCSO.value or smfishCSO.value is null then (Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=fishCSO.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) else '' end as fishCSODesig\n" + 
				"\n" + 
				"	,case when sm.value != gm.value  or  gm.value is null then sm.value else '' end as smID\n" + 
				"	,case when sm.value != gm.value  or  gm.value is null then sm.name else '' end as sm\n" + 
				"	,case when sm.value != gm.value  or  gm.value is null then (Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=sm.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) else '' end as smDesig\n" + 
				"\n" + 
				"	,case when smlayerCSO.value != gmlayerCSO.value or gmlayerCSO.value is null then smlayerCSO.value else '' end as smlayerCSOID\n" + 
				"	,case when smlayerCSO.value != gmlayerCSO.value or gmlayerCSO.value is null then smlayerCSO.name else '' end as smlayerCSO\n" + 
				"	,case when smlayerCSO.value != gmlayerCSO.value or gmlayerCSO.value is null then (Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=smlayerCSO.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) else '' end as smlayerCSODesig\n" + 
				"\n" + 
				"	,case when smfishCSO.value != gmfishCSO.value or gmfishCSO.value is null then smfishCSO.value else '' end as smfishCSOID\n" + 
				"	,case when smfishCSO.value != gmfishCSO.value or gmfishCSO.value is null then smfishCSO.name else '' end as smfishCSO\n" + 
				"	,case when smfishCSO.value != gmfishCSO.value or gmfishCSO.value is null then (Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=smfishCSO.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) else '' end as smfishCSODesig\n" + 
				"\n" + 
				"	,gm.value as gmID,gm.name as gm\n" + 
				"	,(Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=gm.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) as gmDesig\n" + 
				"\n" + 
				"	,gmlayerCSO.value as gmlayerCSOID,gmlayerCSO.name as gmlayerCSOname\n" + 
				"	,(Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=gmlayerCSO.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) as gmlayerCSODesig\n" + 
				"\n" + 
				"	,gmfishCSO.value as gmfishCSOID,gmfishCSO.name as gmfishCSOname\n" + 
				"	,(Select job.name from HR_Employee emp,HR_Job job where emp.C_BPartner_ID=gmfishCSO.C_BPartner_ID and emp.HR_Job_ID=job.HR_Job_ID) as gmfishCSODesig\n" + 
				"	,st.layertarget,st.broilertarget,st.fishtarget,st.cattlefeedtarget,terrOff.C_BPartner_ID,terr.C_SalesRegion_ID as territory_ID, terr.phone \n" + 
				"\n" + 
				"from    T_SalesTarget st\n" + 
				"	join T_SupervisorAssignment sa on (sa.T_SupervisorAssignment_ID=st.T_SupervisorAssignment_ID)\n" + 
				"	join C_Period period on (period.C_Period_ID=st.C_Period_ID)\n" + 
				"	left join C_BPartner terrOff on (terrOff.C_BPartner_ID=sa.terrOfficer_ID)\n" + 
				"	left join hr_employee emp1 on (terrOff.C_BPartner_ID=emp1.C_BPartner_ID)\n" + 
				"	left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.rsm_ID)\n" + 
				"	left join C_BPartner layerCSO on (layerCSO.C_BPartner_ID=sa.layerCSO_ID)\n" + 
				"	left join C_BPartner fishCSO on (fishCSO.C_BPartner_ID=sa.fishCSO_ID)\n" + 
				"	left join C_BPartner sm on (sm.C_BPartner_ID=sa.salesManager_ID)\n" + 
				"	left join C_BPartner smlayerCSO on (smlayerCSO.C_BPartner_ID=sa.smlayerCSO_ID)\n" + 
				"	left join C_BPartner smfishCSO on (smfishCSO.C_BPartner_ID=sa.smfishCSO_ID)\n" + 
				//"	--------------------------------------------------------------------------\n" + 
				"	left join C_BPartner gmlayerCSO on (gmlayerCSO.C_BPartner_ID=sa.gmlayerCSO_ID)\n" + 
				"	left join C_BPartner gmfishCSO on (gmfishCSO.C_BPartner_ID=sa.gmfishCSO_ID)\n" + 
				//"	--------------------------------------------------------------------------\n" + 
				"	left join C_SalesRegion terr on (terr.C_SalesRegion_ID=sa.territory_ID)\n" + 
				"	left join AD_Org salesOffice on (salesOffice.AD_Org_ID=sa.salesOffice_ID)\n" + 
				"	left join C_SalesRegion region on (region.C_SalesRegion_ID=sa.region_ID)\n" + 
				"\n" + 
				"	left join C_BPartner gm on (gm.C_BPartner_ID=sa.gm_ID)\n" + 
				"\n" + 
				"where 	period.C_Period_ID= any(select c_period_id from c_period where '"+p_Date+"'::date between startdate and enddate and ad_client_id="+Client_ID+" and periodno<=12)\n" + 
				"order by sm,rsm,layerCSO,fishCSO\n" + 
				") target\n" + 
				"left join\n" + 
				"(\n" + 
				"Select agent.territory_ID,sum(broilerLift) broilerLift,sum(layerLift)\n" + 
				"layerLift,sum(fishLift) fishLift,sum(cattleLift) cattleLift\n" + 
				"  from\n" + 
				"(\n" + 
				"select	distinct ca.c_bpartner_id,ca.territory_id as territory_ID\n" + 
				"\n" + 
				"from	t_customerassignment ca\n" + 
				"	left join t_salesofficeassign sa on (ca.territory_id = sa.territory_id)\n" + 
				"	join c_salesregion sr on (sr.c_salesregion_id = ca.territory_id)\n" + 
				"	join c_bpartner bp on (bp.c_bpartner_id = ca.c_bpartner_id)\n" + 
				"	join c_bp_group bpg on(bp.c_bp_group_id = bpg.c_bp_group_id)\n" + 
				"\n" + 
				"where   bpg.name like '%Region Agent'\n" + 
				"	and ca.datestart=(Select max(cs.datestart) from T_CustomerAssignment cs where cs.C_BPartner_ID=ca.C_BPartner_ID\n" + 
				"	and cs.datestart <= '"+p_Date+"'::date)\n" + 
				"	and ca.datestart <= '"+p_Date+"'::date\n" + 
				") agent\n" + 
				"join\n" + 
				"(\n" + 
				"SELECT	(bp.value) AS Code, (bp.name) AS partner,BP.C_BPARTNER_ID\n" + 
				"	,sum(coalesce(case when mpc.m_product_category_id=1000002 then ol.qtyinvoiced else 0 end,0)/1000) AS broilerLift\n" + 
				"	,sum(coalesce(case when mpc.m_product_category_id=1000099 then ol.qtyinvoiced else 0 end,0)/1000) AS layerLift\n" + 
				"	,sum(coalesce(case when mpc.m_product_category_id in (1000199,1000225) then ol.qtyinvoiced else 0 end,0)/1000) AS fishLift\n" + 
				"	,sum(coalesce(case when mpc.m_product_category_id in (1000948) then ol.qtyinvoiced else 0 end,0)/1000) AS cattleLift\n" + 
				"\n" + 
				"FROM	m_inout i\n" + 
				"	join m_inoutline il on(i.m_inout_id = il.m_inout_id)\n" + 
				"	join m_product p on(il.m_product_id = p.m_product_id)\n" + 
				"        join m_product_category mpc on (p.m_product_category_id=mpc.m_product_category_id)\n" + 
				"	join c_bpartner bp on(i.c_bpartner_id = bp.c_bpartner_id)\n" + 
				"        left outer join c_order o on(i.c_order_id = o.c_order_id)\n" + 
				"	left outer join c_orderline ol on(il.c_orderline_id = ol.c_orderline_id)\n" + 
				"\n" + 
				"where	i.ad_client_id="+Client_ID+" and i.docstatus in('CO','CL') and i.issotrx = 'Y'\n" + 
				"	and (i.movementdate between (select startdate from c_period where '"+p_Date+"'::date between startdate and enddate and ad_client_id="+Client_ID+" and periodno<=12) and '"+p_Date+"'::date)\n" + 
				"	and p.m_product_category_id IN (1000002, 1000099, 1000199,1000225,1000948)\n" + 
				//"	and i.ad_org_id in (Select ad_org_id from ad_org where name like '%Feed Sales%' )\n" + 
				"\n" + 
				"group by bp.value,BP.C_BPARTNER_ID,partner\n" + 
				")inv on (agent.C_BPartner_ID=inv.C_BPartner_ID)\n" + 
				"group by agent.territory_ID\n" + 
				"order by agent.territory_ID\n" + 
				")lift on (lift.territory_ID=target.territory_ID)\n" + 
				"\n" + 
				"group by period,target.territory_ID,territory,terrOffID,territoryOfficer,terrDesig,region,phone \n" + 
				"\n" + 
				"order by region,territory,terrOffID,territoryOfficer\n" + 
				") as main\n" + 
				"order by region,territory,terrOffID,territoryOfficer\n" + 
				") as f where mobileno is not null");
		
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next ())
				{
					
					mobileno = rs.getString("mobileno");
					String territory=rs.getString("territory");
					String terrOffID = rs.getString("terrOffID");
					String territoryOfficer = rs.getString("territoryOfficer");
					BigDecimal broilertarget = rs.getBigDecimal("broilertarget");
					BigDecimal broilerLift = rs.getBigDecimal("broilerLift");
					BigDecimal broiler_over_under = rs.getBigDecimal("broiler_over_under");
					BigDecimal layertarget = rs.getBigDecimal("layertarget");
					BigDecimal layerLift = rs.getBigDecimal("layerLift");
					BigDecimal layer_over_under = rs.getBigDecimal("layer_over_under");
					BigDecimal fishtarget = rs.getBigDecimal("fishtarget");
					BigDecimal fishLift = rs.getBigDecimal("fishLift");
					BigDecimal fish_over_under = rs.getBigDecimal("fish_over_under");
					BigDecimal cattletarget = rs.getBigDecimal("cattletarget");
					BigDecimal cattleLift = rs.getBigDecimal("cattleLift");
					BigDecimal cattle_over_under = rs.getBigDecimal("cattle_over_under");
					BigDecimal totaltarget = rs.getBigDecimal("totaltarget");
					BigDecimal totalsales = rs.getBigDecimal("totalsales");
					BigDecimal totaldiff = rs.getBigDecimal("totaldiff");
					String date=p_Date.toString();
					String date1=date.substring(0,10);
					String pattern = "dd-MM-yyyy";
					SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);
					String date2 = simpleDateFormat.format(p_Date);
					System.out.println(date2);
					
					String sms_text= "Dear Mr."+territoryOfficer+",Territory:"+territory+",Please note your Feed Sales(in MT) status till "+date2+", Broiler target:"+broilertarget+
							" sales:"+broilerLift.setScale(2, BigDecimal.ROUND_UP)+", diff:"+broiler_over_under.setScale(2, BigDecimal.ROUND_UP)+
							", Layer Target:"+layertarget+" sales:"+layerLift.setScale(2, BigDecimal.ROUND_UP)+", diff:"+layer_over_under.setScale(2, BigDecimal.ROUND_UP)+
							", Fish Target:"+fishtarget+" sales:"+fishLift.setScale(2, BigDecimal.ROUND_UP)+", diff:"+fish_over_under.setScale(2, BigDecimal.ROUND_UP)+
							", Cattle Target:"+cattletarget+" sales:"+cattleLift.setScale(2, BigDecimal.ROUND_UP)+", diff:"+cattle_over_under.setScale(2, BigDecimal.ROUND_UP)+
							", Total Target:"+totaltarget+" sales:"+totalsales.setScale(2, BigDecimal.ROUND_UP)+",diff:"+totaldiff.setScale(2, BigDecimal.ROUND_UP)+"";
					System.out.println(sms_text);
					cnt=cnt+1;
					
				/*	X_T_SendSmsToSalesOfficer s = new  X_T_SendSmsToSalesOfficer(getCtx(), 0, get_TrxName());
					s.setName(territoryOfficer);
					s.setPhone(mobileno);
					s.setHelp(sms_text);
					s.setDate1(p_Date);
					s.setValue(terrOffID);
					s.save();
				*/	
					java.sql.Connection myRemote = java.sql.DriverManager.getConnection(URL,"adempiere","adempiere");
					int table_ID=-1;
					int totalInsertno=-1;
					java.sql.Connection conn = null;
					java.sql.Statement st = null;
					try
					{
						String sql = "SELECT nextval('outbox_id_seq')";
						
						java.sql.Statement stmt = myRemote.createStatement();
						java.sql.ResultSet rset = stmt.executeQuery(sql);
						while(rset.next())
						{
							table_ID = rset.getInt(1);	
						}
						stmt=null;
						rset=null;
						if(myRemote != null) {
							st = myRemote.createStatement();
							sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\") " +
									"VALUES ("+table_ID+",'"+mobileno+"','"+sms_text+"',TO_DATE('"+p_Date+"','YYYY-MM-DD'),'"+type+"')";
							if(st != null)
								totalInsertno = st.executeUpdate(sql); 
						}
					}
					catch (Exception e) {
						// TODO: handle exception
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql1.toString(), e);
		}
	
		return cnt;
	}
}