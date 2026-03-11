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
import java.util.logging.Level;

import org.sysnova.model.X_T_DOC_HSMovement;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
///import org.compiere.util.Env;

/**
 * 
 * @author shyamal@sysnova.com on 02-01-2019
 * This process will get data from setting Eggs.
 */

public class DOCActualDistribution extends SvrProcess
{
	private Timestamp date1;
	private Timestamp date2;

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
	
//@Override
	
	public String doIt() throws Exception 
	{
        if(date1==null)
		{
			return "Select From date";
		}
		if(date2==null)
		{
			return "Select To date";
		}
		if(date1.compareTo(date2)==1)
		{
			return "From date should be less than Todate";
		}

		int counter=0;
			
		String sqlActualDist="select t_doc_hsmovement_id,movementdate,hatcheryid,hatchery,m_product_id,fqty,dqty,"
				+" dpercent,aqty,round(((dpercent/100)*aqty)) as actualdqty"
				+" from"
				+" ("
				+" select t_doc_hsmovement_id,f.movementdate,hatcheryid,hatchery,f.m_product_id,fqty,dqty,"
				+" case when fqty!=0 then ((dqty/fqty)*100) else 0 end as dpercent,coalesce(aqty,0) as aqty"
				+" from"
				+" ("
				+" select t_doc_hsmovement_id,movementdate,hatcheryid,hatchery,m.m_product_id,quantity as dqty,coalesce(fqty,0) as fqty"
				+" from"
				+" ("
				+" select t_doc_hsmovement_id,org.ad_org_id as salesofficeid,org.name as salesoffice,movementdate,"
				+" orgf.ad_org_id as hatcheryid,orgf.name as hatchery,m_product_id,quantity"
				+" from t_doc_hsmovement m"
				+" join ad_org org on(m.ad_org_id=org.ad_org_id)"
				+" join ad_org orgf on(m.orgfrom_id=orgf.ad_org_id)"
				+" where (movementdate between '"+date1+"' and '"+date2+"')"
				+" order by  movementdate,org.name"
				+" ) as m"
				+" left join"
				+" ("
				+" select dateacct,ad_org_id,org,m_product_id,product,sum(qty) as fqty"
				+" from"
				+" ("
				+" select  dateacct,org.ad_org_id,org.name as org,"
				+" quantity1 as qty ,"
				+" pro.m_product_id,pro.name as product"
				+" from t_hatcheryforecast t"
				+" join t_hatcheryforecastline tl on (tl.t_hatcheryforecast_id = t.t_hatcheryforecast_id)"
				+" join m_product pro on (pro.m_product_id = tl.m_product_id)"
				+" join ad_org org on (org.ad_org_id = tl.ad_org_id)"
				+" where (t.dateacct between '"+date1+"' and '"+date2+"')"
				+" and lower(org.name) like '%hatchery%'"
				+" order by t.name,org,pro"
				+" ) as p group by ad_org_id,org,m_product_id,product,dateacct"
				+" ) as d on(m.hatcheryid=d.ad_org_id and m.movementdate=d.dateacct and m.m_product_id=d.m_product_id)"
				+" order by hatchery,movementdate"
				+" ) as f"
				+" left join"
				+" ("
				+" select movementdate,ad_org_id,org,m_product_id,product,sum(aqty) as aqty"
				+" from "
				+" ("
				+" ("
				+" (select distinct movementdate,ad_org_id,org,m_product_id,product,"
				//+" case when m_product_id in(1019055,1019057,1019059,1019061) then 0 else sum(qty) end as aqty"
				+" sum(qty) as aqty"
				+" from "
				+" ("
				+" select distinct p.m_production_id,pp.m_productionplan_id,p.movementdate, "
				+" org.ad_org_id,org.name as org, "
				+" prod.m_product_id,prod.name as product,pc.m_product_category_id,pp.productionqty as qty "
				+" from m_production p "
				+" join m_productionplan pp on(p.m_production_id=pp.m_production_id) "
				+" join ad_org org on(p.ad_org_id=org.ad_org_id) "
				+" join m_product prod on(pp.m_product_id=prod.m_product_id) "
				+" join m_product_category pc on(prod.m_product_category_id=pc.m_product_category_id) "
				+" where (p.movementdate between '"+date1+"' and '"+date2+"') "
				+" and p.ad_org_id in (select ad_org_id from ad_org where name like '%Hatchery%' and isactive='Y') "
				+" and pc.m_product_category_id in(1000061,1000067) "
				+" and (prod.name like '%A%' or prod.name like '%B Plus%') "
				+" and pp.processed='Y' "
				+" order by org "
				+" ) as p "
				+" group by ad_org_id,org,m_product_id,product,movementdate "
				+" order by org,product "
			    +" )"
				+" union all"
				+" ("
				+" select distinct trunc(movementdate) as movementdate,ad_org_id,org,m_product_id,product,"
				//+" case when m_product_id in(1019055,1019057,1019059,1019061) then 0 else sum(aqty) end as aqty "
				+" sum(aqty) as aqty "
				+" from(select distinct pp.datefinish as movementdate,org.ad_org_id,org.name as org,prod.m_product_id,"
				+" prod.name as product,costcollectortype," 
				//(pp.qtyordered) as aqty  
				+" case when costcollectortype='110' and (ppc.movementqty)<0 then abs(ppc.movementqty) "
			    +" when costcollectortype='100' then (ppc.movementqty)  end as aqty"
				+" from pp_order pp"
				+" join ad_org org on(pp.ad_org_id=org.ad_org_id) "
				+" join pp_cost_collector ppc on(pp.pp_order_id=ppc.pp_order_id)"
				+" join m_product prod on(ppc.m_product_id=prod.m_product_id) "
				+" join m_product_category pc on(prod.m_product_category_id=pc.m_product_category_id) "
				+" where pp.docstatus = 'CL' and costcollectortype in('100','110')"
				+" and pp.ad_org_id in (select ad_org_id from ad_org where name like '%Hatchery%' and isactive='Y')" 
				+" and pc.m_product_category_id in(1000061,1000067) "
				+" and (prod.name like '%A%' or prod.name like '%B Plus%')"
				+" and (pp.datefinish between '"+date1+"' and '"+date2+"')"
				+" ) as n group by ad_org_id,org,m_product_id,product,trunc(movementdate) "
				+" )"
				+" )"
				+" union all"
				+" ("
				+" SELECT dateordered as movementdate,1000048 as ad_org_id,(select name from ad_org where ad_org_id=1000048) as org,pid as m_product_id,product,sum(movementqty) as aqty"
				+"  FROM"
				+"  (SELECT org.name as org,org.ad_org_id as id,mout.documentno,"
				+"    mp.name as product,mp.m_product_id as pid,mline.movementqty,dateordered"
				+" FROM"
				+" 	M_InOut mout"
				+" 	join AD_Org org on(mout.ad_org_id = org.ad_org_id)"
				+" 	join AD_Orginfo info on((org.ad_org_id=info.ad_org_id) and (info.ad_orgtype_id=1000005))"
				+" 	join M_InOutLine mline on(mout.m_inout_id=mline.m_inout_id)"
				+" 	join M_Product mp on(mline.m_product_id=mp.m_product_id)"
				+" WHERE"
				+" 	mout.dateordered between '"+date1+"' and '"+date2+"'"
				+" 	and mout.issotrx='N'"
				+" 	and (mout.docstatus='CO' or mout.docstatus='CL')"
				+" 	and org.ad_client_id=1000000 and org.isactive='Y'"
				+" 	and org.ad_org_id=1000043"
				+" 	and mp.value in('275000A','275000BP','276000A','276000BP')"
				+"  ) as A group by org,id,product,pid,dateordered"
				+" )"
				+" ) as a"
				+" group by ad_org_id,org,m_product_id,product,movementdate"
				+" order by org,product"
				+" ) as a on(f.hatcheryid=a.ad_org_id and f.m_product_id=a.m_product_id and f.movementdate=a.movementdate)"
				+" where fqty>0"
				+" ) as f order by t_doc_hsmovement_id";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sqlActualDist, null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				int T_DOC_HSMovement_ID = rs.getInt("t_doc_hsmovement_id");
				BigDecimal ActualQty=rs.getBigDecimal("actualdqty");
				
				X_T_DOC_HSMovement hsm=new X_T_DOC_HSMovement(getCtx(), T_DOC_HSMovement_ID, get_TrxName());
				
				hsm.setActualQuantity(ActualQty);
				hsm.saveEx();

				counter++;
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sqlActualDist, e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
	return "Row Update: "+counter;
	}
}