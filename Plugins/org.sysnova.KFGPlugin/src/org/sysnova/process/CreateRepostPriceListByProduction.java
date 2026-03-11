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
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Production;
//import org.compiere.acct.Doc_Production;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProductPrice;
import org.compiere.model.MProduction;
import org.compiere.model.X_M_Production;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.sysnova.model.X_M_RepostProductPrice;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;


/**
 *	Process RepostProduction Batch with Pricelist	
 *	
 *  @author Muntasim
 *  @date 19 Jun 11
 *  @version 1.0
 *  @updated by Masud_@Sysnova
 *  @updated 05 Apr 12 
 *  @version 1.1 
 */
public class CreateRepostPriceListByProduction extends SvrProcess
{
	private int			m_AD_Org_ID= 0;
	private String m_trxName1 = null;
	private Timestamp	p_Date = null;
	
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
			else if (name.equals("Date"))
				p_Date = (Timestamp)para[i].getParameter();
		}
	}   //  prepare

	/**
	 * 	Process Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		
		//System.out.println("doIt  get_TrxName()::"+get_TrxName());
		Timestamp now11 = new Timestamp(System.currentTimeMillis());
		long now1 = System.currentTimeMillis();

		String msg="";
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;

		int org_id=0;

		int product_id=0;
		BigDecimal price=Env.ZERO;
		HashMap data=new HashMap();

		String year_str=""+(p_Date.getYear()+1900);
      	int year=Integer.parseInt(year_str);
      	String last_part1="-01-01 00:00:00";
      	String last_part2="-12-31 12:59:00";
      	//String first_date_of_year=year_str+last_part1;
      	//String first_date_of_year="2009"+last_part1;
      	String first_date_of_year=year_str+last_part1;
      	String last_date_of_year=year_str+last_part2;
      	
      	java.sql.Timestamp ts1 = java.sql.Timestamp.valueOf(first_date_of_year);
      	java.sql.Timestamp ts2 = java.sql.Timestamp.valueOf(last_date_of_year);

			
			String qryExtn="";
			if(m_AD_Org_ID>0)
			{
				qryExtn=" AND fa.AD_Org_ID="+m_AD_Org_ID;
			}
			try
			{ 
			//Code to select    
				sql = "" +				
				" Select ad_org_id,m_product_id,(amt/qty) as price FROM   " +
				" (select A.ad_org_id,A.m_product_id,coalesce(A.amt,0)+coalesce(B.Amt,0) as Amt,coalesce(A.qty,0)+coalesce(B.qty,0) as qty FROM  " +
				" (select fa.ad_org_id,fa.m_product_id,sum (fa.amtacctdr)/sum (qty),sum(fa.amtacctdr) as amt,sum(qty) as qty " +
				" from " +   
				" m_production pro " +   
				" join m_productionplan plan on (pro.m_production_id=plan.m_production_id) " +
				" join m_productionline proline on (plan.m_productionplan_id=proline.m_productionplan_id) " +
				" join fact_acct fa   on (fa.line_id=proline.m_productionline_id) " +
				" JOIN M_Product mp on(fa.M_Product_ID=mp.M_Product_ID)  " +   
				
				" WHERE  " +
				" pro.posted='Y' AND proline.m_productionline_id >0 " +    
				" and pro.m_production_id=fa.record_id " +
				" AND fa.AD_Client_ID=1000000 " +   
				" and fa.m_product_id > 0  " +
				" AND qty >0 and proline.movementqty >0 " + 
				" and fa.account_id =1000069 "+
				" and ad_table_id=325  "+				
				" AND movementdate between  '2009-02-01'  and "+DB.TO_DATE(ts2)+
				 qryExtn+
				" group by fa.ad_org_id,fa.m_product_id,mp.name      " +
				" order by fa.ad_org_id,fa.m_product_id " +
				" ) as A   "+
				" left join "+
				" (Select cd.ad_org_id,cd.m_product_id,sum(amt)/sum(qty),sum(amt) as amt,sum(qty) as qty "+
				" From "+
				" M_CostDetail cd "+
				" JOIN M_InventoryLine iline on (cd.M_InventoryLine_id = iline.M_InventoryLine_id) "+
				" JOIN M_Inventory iv on (iline.M_Inventory_id = iv.M_Inventory_id) "+
				" WHERE "+
				" cd.AD_Client_ID=1000000 and cd.m_product_id > 0 "+
				" AND qty>0 AND movementdate='2009-02-01' "+
				" AND iv.docstatus in ('CO','CL')  "+
				" AND cd.AD_Org_ID='"+m_AD_Org_ID+"' "+				
				" GROUP BY cd.ad_org_id, cd.m_product_id "+
				" )  as B "+
				" on (A.m_product_id = B.m_product_id) "+
				" ) as AB "+
				""			
				; 
	
			System.out.println("production detail product cost Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				ArrayList al=new ArrayList();
				org_id = rs.getInt(1);
				product_id = rs.getInt(2);
				price=rs.getBigDecimal(3);

				Vector v=new Vector();
				v.add(0, product_id);
				v.add(1, price);

				if(data.containsKey(org_id))
				{
					al=(ArrayList)data.get(org_id);
				}
				else
				{
					al=new ArrayList();
				}
				al.add(v);
				data.put(org_id, al);
			}
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
			System.out.println("fact_acct product cost exception "+e.getMessage());
		}
		finally
		{
			if(rs !=null)
				rs.close ();
			if(pstmt !=null)
			pstmt.close ();
			pstmt = null;
		}

		
		int insert_count=0; 
		product_id=0;
		price=Env.ZERO;
		Trx trx9=null;
		try 
		{
			String trxName9="createPL";
			trx9 = Trx.get(Trx.createTrxName(trxName9), true);
			//System.out.println("trx9.getTrxName()::"+trx9.getTrxName());
			//System.out.println("IsTransaction Active: "+trx9.isActive());
	      	trx9.start();
	      	if(trx9.isActive())
		    {  
		      	set_TrxName1(trx9.getTrxName());	
		      	
		      	System.out.println("data::"+data);
				if(data !=null && data.size()>0)
				{	
					Set entries = data.entrySet();
				    Iterator it = entries.iterator();
				    while (it.hasNext()) 
				    {
				      int M_PriceList_ID=0;
				      Map.Entry entry = (Map.Entry) it.next();
				      System.out.println(entry.getKey() + "-->" + entry.getValue());
				      org_id=((Integer)entry.getKey()).intValue();
				      //deleteAllRecords(org_id,year);
					  ArrayList list=(ArrayList)entry.getValue();
					  if(list !=null && list.size()>0)
					   {
						 for (int j = 0; j < list.size(); j++)
						 {
							Vector v=(Vector)list.get(j);
							product_id = ((Integer)v.get(0));
							price = ((BigDecimal)v.get(1));
							System.out.println("product_id::"+product_id+"price::"+price);
							//deleteRecordByProduct(org_id,year,product_id);
							//X_M_RepostProductPrice x_M_RepostProductPrice=new X_M_RepostProductPrice(Env.getCtx(),0,get_TrxName1());
							int m_repostproductprice_id=getRecordByProduct(org_id,year,product_id);// 13 Aug 11
							X_M_RepostProductPrice x_M_RepostProductPrice=new X_M_RepostProductPrice(Env.getCtx(),m_repostproductprice_id,get_TrxName1());
							if(m_repostproductprice_id == 0)
							{
								x_M_RepostProductPrice.setAD_Org_ID(org_id);
								x_M_RepostProductPrice.setCalendarYear(year);
								x_M_RepostProductPrice.setM_Product_ID(product_id);
							}
							x_M_RepostProductPrice.setPriceList(price);
							if(!x_M_RepostProductPrice.save())
								System.out.println("RepostProductPrice Not Saved for org_id:"+org_id);
							else
								insert_count++;
						 }
					   }
				    }
				}//if data !=null && data.size()>0
				
				trx9.commit(true);
		    }//if trx9.isActive() 
		} catch (Exception e) 
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
			trx9.rollback();
		}
		finally
		{
	        if(trx9 != null)
	        	trx9.close();
	        trx9 = null;
	        set_TrxName1(null);
		}		
		
		Timestamp now22 = new Timestamp(System.currentTimeMillis());
		long now2=System.currentTimeMillis();
		//System.out.println("===now1:"+now1+"now2::"+now2);
		long diff = (now2 - now1)/1000;
		String req_time="StartTime:"+now11+"EndTime:"+now22+ "\nDiff:"+diff +"Sec";

		msg="\n"+req_time;
		addLog("Total Org:"+data.size());
		addLog("\nInsertCount :"+insert_count);
		return msg; 
	}	//	doIt
	
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName1 (String trxName1)
	{
		m_trxName1 = trxName1;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName1()

	{
		return m_trxName1;
	}	//	getTrx
	
	
	private boolean deleteAllRecords(int org_id,int year) throws Exception 
	{
		boolean retVal=false;
			String sql="";
			sql = " DELETE  FROM M_RepostProductPrice "
				+ " WHERE " 
				+ " AD_Org_ID ="+org_id
				+ " AND calendaryear ="+year
				;
			int del=DB.executeUpdate(sql, get_TrxName1());
		return retVal;
	}
	
	private boolean deleteRecordByProduct(int org_id,int year,int m_prod_id) throws Exception 
	{
		boolean retVal=false;
			String sql="";
			sql = " DELETE  FROM M_RepostProductPrice "
				+ " WHERE " 
				+ " AD_Org_ID ="+org_id
				+ " AND calendaryear ="+year
				+ " AND M_Product_ID ="+m_prod_id
				;
			int del=DB.executeUpdate(sql, get_TrxName1());
		return retVal;
	}

	/*
	 * @date 13 Aug 11
	 */
	public int getRecordByProduct(int org_id,int year,int m_prod_id) throws Exception 
	{
		int m_repostproductprice_id=0;
		
			String sql="";
			PreparedStatement pstmt = null;
			ResultSet rs =null;
			try
			{ 
				sql = " SELECT  m_repostproductprice_id FROM M_RepostProductPrice "
					+ " WHERE " 
					+ " AD_Org_ID ="+org_id
					+ " AND calendaryear ="+year
					+ " AND M_Product_ID ="+m_prod_id
					;
				//System.out.println("getRecordByProduct sql :"+sql);
				pstmt = DB.prepareStatement (sql, get_TrxName1());
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					m_repostproductprice_id = rs.getInt(1);
				}
			}
			catch (Exception e)
			{
				log.log (Level.SEVERE, sql, e);
				System.out.println("getRecordByProduct exception "+e.getMessage());
			}
			finally
			{
				if(rs !=null)
					rs.close ();
				if(pstmt !=null)
				pstmt.close ();
				pstmt = null;
			}
		return m_repostproductprice_id;
	}
}	//	
