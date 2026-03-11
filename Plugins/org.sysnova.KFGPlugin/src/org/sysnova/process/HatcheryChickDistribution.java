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
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.logging.Level;

import org.compiere.model.MPInstance;
import org.compiere.model.MProcess;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.sysnova.model.X_T_HatcheryDistributionEntry;
import org.compiere.util.DB;
import org.compiere.util.Env;


/**
 * 
 * @author shyamal@sysnova.com on 10-09-2018
 * This process will get data from hatchery forecast table and calculate the quantity 
 * based on distribution rate.
 */


public class HatcheryChickDistribution extends SvrProcess
{
	private Timestamp date1;
	private Timestamp date2;
	ArrayList list=new ArrayList();
	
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
		int deletedata = DB.executeUpdate("delete from T_HatcheryDistributionEntry where date1 between '"+date1+"' and '"+date2+"'", get_TrxName());
		
		ArrayList list1=null;
		
		///String sqlRatio="Select AD_Org_ID,ratio from T_HatcheryDistributionRatio";
		String sqlRatio="Select salesoffice_ID,ratio from T_DOC_SORation";
		//2022-08-08
		///Stop synchronous HatcheryChickDistribution processing by Shanzida
    	MPInstance instance = new MPInstance(getCtx(), getAD_PInstance_ID(), null);
    	MProcess    p = new MProcess(getCtx(), instance.getAD_Process_ID(), null);
		if(p.getValue().equals("HatcheryChickDistribution")){
			String sql="select count(isprocessing) from AD_PInstance where AD_Process_ID="+p.getAD_Process_ID()+" and isprocessing='Y'";
			int isRunning=DB.getSQLValue(null,sql);
			if(isRunning>1){
				return "This process (HatcheryChickDistribution) is being running by other user. please wait to finish the running process...";
			}
		}
		////2022-08-08
		
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sqlRatio, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				list1=new ArrayList();
				int AD_Org_ID = rs.getInt(1);
				BigDecimal ration=rs.getBigDecimal(2);
				list1.add(AD_Org_ID);
				list1.add(ration);
				list.add(list1);
			}
			list.toArray();
			counter=distribution();
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sqlRatio, e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
			list1.clear();
		}
	
	return "Row Delete(Old): "+deletedata+" and Inserted(New): "+counter;
	}

	public int distribution() throws Exception 
	{
		int count=0;
		ArrayList dList=new ArrayList();
		ArrayList dList1=null;
		PreparedStatement pstmt1 = null;
		ResultSet	rs1 = null;
		
		String sqlforacast="select dateacct,m_product_id,sum(qty) as qty"
				+" from(select org.name as org,f.dateacct,p.m_product_id,"
				+" case when lower(org.name) like '%hatchery%' then (quantity1) else (quantity1*-1) end as qty"
				+" from T_HatcheryForecast f"
				+" join T_HatcheryForecastLine fl on(f.T_HatcheryForecast_id=fl.T_HatcheryForecast_id)"
				+" join m_product p on(fl.m_product_id=p.m_product_id)"
				+" join ad_org org on(fl.ad_org_id=org.ad_org_id)"
				+" where dateacct between '"+date1+"' and '"+date2+"'"
				+" ) as p group by dateacct,m_product_id";

			try
			{
				pstmt1 = DB.prepareStatement (sqlforacast, get_TrxName());
				rs1 = pstmt1.executeQuery ();
				
				while (rs1.next ())
				{
					dList1=new ArrayList();
					
					Timestamp dateacct = rs1.getTimestamp(1);
					int M_Product_ID=rs1.getInt(2);
					BigDecimal qty=rs1.getBigDecimal(3);
					
					dList1.add(dateacct);
					dList1.add(M_Product_ID);
					dList1.add(qty);
					
					dList.add(dList1);
				}
				
				for(int i=0;i<list.size();i++)
				{
					ArrayList list2=(ArrayList) list.get(i);
					int AD_Org_ID=(Integer) list2.get(0);
					BigDecimal ratio=(BigDecimal) list2.get(1);
					//2022-08-08
					//int deletedata = DB.executeUpdate("delete from T_HatcheryDistributionEntry where date1 between '"+date1+"' and '"+date2+"'", get_TrxName());
					int j=0;
					for(j=0;j<dList.size();j++)
					{
						ArrayList dlist2=(ArrayList) dList.get(j);
						Timestamp dateacct =(Timestamp)dlist2.get(0);
						int M_Product_ID=(Integer)dlist2.get(1);
						BigDecimal qty=(BigDecimal)dlist2.get(2);
						
						BigDecimal qtyDist=(qty.multiply(ratio)).divide(new BigDecimal(100),RoundingMode.HALF_UP);
						
						X_T_HatcheryDistributionEntry hde=new X_T_HatcheryDistributionEntry(Env.getCtx(), 0, get_TrxName());
						
						hde.setAD_Org_ID(AD_Org_ID);
						hde.setDate1(dateacct);
						hde.setM_Product_ID(M_Product_ID);
						hde.setQuantity1(qtyDist);
						hde.save();
						count++;
					}
				}
			}
			catch (Exception e)
			{
				log.log(Level.SEVERE, sqlforacast, e);
			}
			finally
			{
				DB.close(rs1, pstmt1);
				rs1 = null; pstmt1 = null;
				dList1.clear();
				dList.clear();
				list.clear();
			}
			return count;
	}
}