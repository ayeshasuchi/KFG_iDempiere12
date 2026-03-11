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
import java.util.Date;
import java.util.logging.Level;
import org.sysnova.model.X_T_HatcheryForecast;
import org.sysnova.model.X_T_HatcheryForecastLine;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;

/**
 * 
 * @author shyamal@sysnova.com on 02-01-2019
 * This process will get data from setting Eggs.
 */

public class DOCHatcheryForecast extends SvrProcess
{
	private Timestamp date1;
	private Timestamp date2;
	
	@Override
	protected void prepare() 
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("dd1")) 
				date1 = (Timestamp)para[i].getParameter();
			else if (name.equals("dd2")) 
				date2 = (Timestamp)para[i].getParameter();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}
	
@Override
	
	protected String doIt() throws Exception 
	{
		int counter=0;
		
		int deleteFl = DB.executeUpdate("delete from T_HatcheryForecastLine where T_HatcheryForecast_ID in(select T_HatcheryForecast_ID from T_HatcheryForecast where dateacct between '"+date1+"' and '"+date2+"')", get_TrxName());

		int deleteF = DB.executeUpdate("delete from T_HatcheryForecast where dateacct between '"+date1+"' and '"+date2+"'", get_TrxName());

		
		String sqlRatio="SELECT ad_org_id,product_id,hatchdate::date as hatchdate,sum(expected) as expected"
			+" FROM(SELECT org_name1,product_name1, ad_org_id,"
			       +" (case when (m_product_id=1001517 and grade='A') then 1000044"
			       +" when (m_product_id=1001517 and grade='B') then 1000046"
			       +" when (m_product_id=1008098 and grade='A') then 1008024" 
			       +" when (m_product_id=1008098 and grade='B') then 1008025" 
				   +" when (m_product_id=1019063 and grade='A') then 1018285"
				   +" when (m_product_id=1019063 and grade='B') then 1018287"
				   +" when (m_product_id=1037593 and grade='A') then 1037592" 
				   +" when (m_product_id=1037593 and grade='B') then 1037595 else m_product_id end) as product_id,"
				   +" (floor(ApproxChicks)) as expected,hatchdate,SetterDate"
			       +" FROM"
			+" (select org.name as org_name1,org.ad_org_id,mv.movementdate AS SetterDate,mp.name as product_name1,"
			       +" (mvl.movementqty*CAST(split_part(ins.description,'_',9) AS numeric(10)))/100 as ApproxChicks,"
			       +" (split_part(ins.description,'_',3)::varchar) as  grade,(mv.movementdate + interval '21 day') as hatchdate,plan.m_product_id"
			  +" FROM"
			       +" M_Movement mv"
			       +" join AD_Org org on(mv.ad_org_id=org.ad_org_id)"
			       +" join ad_orginfo info on (org.ad_org_id=info.ad_org_id)"
			       +" join ad_orgtype type on (info.ad_orgtype_id=type.ad_orgtype_id)"
			       +" join M_Movementline mvl on((mv.m_movement_id=mvl.m_movement_id))"
			       +" join M_Attributesetinstance ins on(mvl.m_attributesetinstance_id=ins.m_attributesetinstance_id)"
			       +" Left join M_attributeinstance aka on((ins.m_attributesetinstance_id=aka.m_attributesetinstance_id) and"
			       +" (aka.m_attribute_id=1000030))"
			       +" join m_locator ml on((mvl.m_locatorto_id=ml.m_locator_id) and (org.ad_org_id=ml.ad_org_id))"
			       +" join M_Product mp on(mvl.m_product_id=mp.m_product_id)"
			       +" join m_movementline mvll on((ins.m_attributesetinstance_id=mvll.m_attributesetinstanceto_id) and"
			       +" (ins.m_attributesetinstance_id<>mvll.m_attributesetinstance_id))"
			       +" join M_Attributesetinstance inss on(mvll.m_attributesetinstance_id=inss.m_attributesetinstance_id)"
			       +" join m_productionline mpl on(mvll.m_attributesetinstance_id=mpl.m_attributesetinstance_id)"
			       +" join m_productionplan plan on(mpl.m_productionplan_id=plan.m_productionplan_id)"
			       +" join m_production tion on(plan.m_production_id=tion.m_production_id)"
			       +" join ad_org oo on(tion.ad_org_id=oo.ad_org_id)"
			       +" left JOIN m_product_standard std on (std.m_product_id=mp.m_product_id)"
			  +" WHERE mv.ad_client_id=1000000 and org.isactive='Y' and type.ad_orgtype_id=1000001" 
			       +" and mp.m_product_category_id in(1000064,1000068) "
			       +" and ((split_part(ins.description,'_',3)::varchar) like '%A%' or (split_part(ins.description,'_',3)::varchar) like '%B%')"
			       +" and (mv.movementdate::date between ('"+date1+"'::timestamp- interval '21 day') and ('"+date2+"'::timestamp-interval '21 day'))"
			       +" and (mv.docstatus='CO' or mv.docstatus='CL') and (lower(ml.value) like '%setter%')" 
			       +" order by SetterDate"
			 +" ) as M"
			 +" ) as p"
			+" group by ad_org_id,product_id,hatchdate"
			+ " \n union (\r\n" + 
			"\r\n" + 
			" SELECT ad_org_id,(case when (product_id=1001517) then 1000044 \n" + 
			"			     when (product_id=1043815) then 1000046 \n" + 
			"			     when (product_id=1008098) then 1008024  \n" + 
			"			     when (product_id=1043820) then 1008025  \n" + 
			"				 when (product_id=1019063) then 1018285 \n" + 
			"				 when (product_id=1043828) then 1018287 \n" + 
			"				 when (product_id=1037593) then 1037592  \n" + 
			"				 when (product_id=1043827) then 1037595 "
			//by ayesha @ 02nov22
			+ "				when (product_id=1001518) then 1000048 \n" + 
			"				when (product_id=1043823) then 1000050 "+	
			//end
			//by ayesha @ 11dec22
			 "				when (product_id=1044715) then 1044718 \n" + 
			"				when (product_id=1044716) then 1045170 "+	
			//end
			//by ayesha @ 21May2023
			 "				when (product_id= 1047477 ) then 1047641  \n" + 
			"				when (product_id= 1047318 ) then 1047642  "+	
			//end
			 " else product_id end) as product_id,"+
			" hatchdate::date as hatchdate,sum(expected) as expected \r\n" + 
			"FROM\r\n" + 
			"\r\n" + 
			"(SELECT org_name1,product_name1, ad_org_id,\r\n" + 
			"m_product_id as product_id ,\r\n" + 
			"(floor(ApproxChicks)) as expected,hatchdate,SetterDate \r\n" + 
			"\r\n" + 
			"FROM \r\n" + 
			"	(select org.name as org_name1,org.ad_org_id,tdata.t_date AS SetterDate,mp.name as product_name1, \r\n" + 
			"	(tdata.movementqty* tdata.appexp   )/100 as ApproxChicks, \r\n" + 
			"	(substring( mp.value, 7,7) ) as  grade,(tdata.t_date + interval '21 day') as hatchdate,tdata.m_product_id\r\n" + 
			"	 FROM \r\n"
			+ " t_productiondata tdata " + 
			"	 join AD_Org org on(tdata.ad_org_id=org.ad_org_id) \r\n" + 
			"	 join ad_orginfo info on (org.ad_org_id=info.ad_org_id) \r\n" + 
			"	 join ad_orgtype type on (info.ad_orgtype_id=type.ad_orgtype_id) \r\n" + 
			"	 join M_Product mp on(tdata.m_product_id=mp.m_product_id) \r\n" + 
			"	join ad_org oo on(tdata.ad_org_id=oo.ad_org_id) \r\n" + 
			"	 left JOIN m_product_standard std on (std.m_product_id=mp.m_product_id) \r\n" + 
			"	 WHERE tdata.ad_client_id=1000000 and org.isactive='Y' and type.ad_orgtype_id=1000001 \r\n" + 
			"	 and mp.m_product_category_id in(1000064,1000068)  \r\n" + 
			"	 and ( substring( mp.value, 7,7) like '%A%' or substring( mp.value, 7,7) like '%B%') \r\n" + 
			" and (tdata.t_date::date between ('"+date1+"'::timestamp- interval '21 day') and ('"+date2+"'::timestamp-interval '21 day'))"+
		    "and tdata.description like 'SetterMovement%' and tdata.isprocessed='Y' "+
			"  order by SetterDate \r\n" + 
			" ) as M \r\n" + 
			" ) as p \r\n" + 
			" group by ad_org_id,product_id,hatchdate \r\n" + 
			"" + 
			")"
			+ "order by hatchdate,ad_org_id,product_id \r\n"
			+ "";
		
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sqlRatio, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				
				int AD_Org_ID = rs.getInt("ad_org_id");
				int m_product_id = rs.getInt("product_id");
				Timestamp forecastDate = rs.getTimestamp("hatchdate");
				BigDecimal forecastQty=rs.getBigDecimal("expected");
				
				///Date fName=rs.getDate("hatchdate");
				
				String sqlForecastDate="select T_HatcheryForecast_ID from T_HatcheryForecast where dateacct='"+forecastDate+"'";
				int T_HatcheryForecast_ID=DB.getSQLValue(get_TrxName(), sqlForecastDate);
				if(T_HatcheryForecast_ID<0) T_HatcheryForecast_ID=0; 
				
					X_T_HatcheryForecast fh=new X_T_HatcheryForecast(getCtx(), T_HatcheryForecast_ID, get_TrxName());
				
					fh.setAD_Org_ID(0);
					fh.setDateAcct(forecastDate);
					fh.setName("Forecast For: "+forecastDate);
					fh.saveEx();
					
					X_T_HatcheryForecastLine fhl=new X_T_HatcheryForecastLine(getCtx(), 0, get_TrxName());
					fhl.setT_HatcheryForecast_ID(fh.get_ID());
					fhl.setAD_Org_ID(AD_Org_ID);
					fhl.setDate1(forecastDate);
					fhl.setM_Product_ID(m_product_id);
					fhl.setQuantity1(forecastQty);
					fhl.saveEx();
			
					counter++;
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sqlRatio, e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
	
	return "Row Inserted: "+counter;
	}


}
