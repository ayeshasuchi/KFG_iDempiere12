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
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;
import org.sysnova.model.X_M_RepostProductPrice;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;  
import org.compiere.util.Env;
import org.compiere.util.Trx;

/**
 *	Process CreateRepostPriceList From PurchaseInvoice and InventoryMovement   	
 *	last update 30-04-13 on line 119-121 only for run till the date ,previously was for whole year 
 *  @author Muntasim_@Sysnova
 *  @date 30 May 11
 *  @updated by Masud_@Sysnova
 *  @updated 07 Feb 12 
 *  @updated by shyamal@Sysnova
 *  @updated 03 july 12
 *  @updated 11 july 13
 *  
 *  @version 1.1 
 *     
 */
 
public class CreateRepostPriceListFrom11 extends SvrProcess
{
	private int			m_AD_Org_ID= 0;
	private String m_trxName1 = null;
	private Timestamp	p_Date1 = null;
	private Timestamp	p_Date2 = null;
	private Timestamp	StartDate = null;
	private Timestamp	EndDate = null;
	String qryExtn="";
	java.sql.Timestamp ts1;
	java.sql.Timestamp ts2;
	java.sql.Timestamp ts3;
	java.sql.Timestamp ts4;
	int count=0;
	String sql1=null;
	int execution=0;
	int year=0;
	
	int org_id=0;

	int product_id=0;
	BigDecimal price=Env.ZERO;
	HashMap data=new HashMap();
	PreparedStatement pstmt = null;
	ResultSet rs =null;
	int insert_count=0; 
	HashMap data1=new HashMap();
	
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
			else if (name.equals("Date1"))
				p_Date1 = (Timestamp)para[i].getParameter();
			else if (name.equals("Date2"))
				p_Date2 = (Timestamp)para[i].getParameter();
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
        HashMap data=new HashMap();
    	String year_str=""+(p_Date2.getYear()+1900);
      	year=Integer.parseInt(year_str);
      	int prevyesr=year-1; 
      	String prevyesr1=Integer.toString(prevyesr);
      	String last_part1="-01-01 00:00:00";
      	String last_part2="-12-31 12:59:00";
      	
   ///  	String first_date_of_year=year_str+last_part1;
    ////	String last_date_of_year=year_str+last_part2;
      	String prev_date_year1=prevyesr1+last_part1; 
      ///	String prev_date_year2=prevyesr1+last_part2; 
      	
      ///	ts1 = java.sql.Timestamp.valueOf(first_date_of_year);
      	//ts2 = java.sql.Timestamp.valueOf(last_date_of_year);
     // ts2 will take the parameter date and run the process till this date	
      	ts1=p_Date1;
     	ts2 = p_Date2;
      	ts3 = java.sql.Timestamp.valueOf(prev_date_year1);
      	///ts4 = java.sql.Timestamp.valueOf(prev_date_year2);
      	long P1dayLess =(p_Date1.getTime()- 86400000) ;
    	ts4=new Timestamp(P1dayLess);
     	if(m_AD_Org_ID>0)
			{
				qryExtn=" AND cd.AD_Org_ID="+m_AD_Org_ID;
			}
			try
			{ 
				  sql1=qryPrev_CurrentYear();
				  if(sql1!=null){
				  data1=storeList(sql1);
				  mainProcess(data1);
				  data1.clear();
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
	 * Return the data from Previousyear to 'processYear-12-31'
	 * shyamal@sysnova
	 * Last Update on 11-07-13: opening is from 01-01-Previousyear to parameter Date1-1 and current data is from date1 to date2
	 * Average will be the price
	 * Last Update on 17-07-13: Landed Cost also included with invoice and make average price 
	 * but when Landed Cost then only amount will consider and quantity as 0(zero).
	 */
	private String qryPrev_CurrentYear(){
		
		// Purchase Invoice   || Inventory Move
			String sql = "" + 				
			
						" Select ad_org_id,m_product_id,(case when qty=0 then 0 else amt/qty end) as price ,amt,qty "+   
					    " From "+
					    " (Select ad_org_id,m_product_id,sum(amt) as amt,sum(qty) as qty "+     
					    " From "+
					    " (( "+
					    " Select ad_org_id,m_product_id,sum(amt) as amt,sum(qty) as qty "+     
					    " From "+
					    " (( "+
					    " Select cd.ad_org_id,cd.m_product_id,sum(amt) as amt,sum(case when m_costelement_id=1000005 then 0 else qty end) as qty "+     
					    " From  M_CostDetail cd "+
					          " JOIN C_InvoiceLine iline on (cd.c_invoiceline_id = iline.c_invoiceline_id) "+    
					          " JOIN C_Invoice iv on (iline.c_invoice_id = iv.c_invoice_id) "+
					          " left join m_inoutline iol on(iline.m_inoutline_id=iol.m_inoutline_id) "+    
					          " left join m_inout io on (iol.m_inout_id=io.m_inout_id) "+
					    " WHERE cd.AD_Client_ID=1000000 and cd.m_product_id > 0 "+
					          " AND qty>=0 AND  coalesce(TRUNC(io.dateacct), TRUNC(iv.dateacct)) between "+DB.TO_DATE(ts1)+" and "+DB.TO_DATE(ts2)+
					          " AND iv.docstatus in ('CO','CL') AND iv.issotrx = 'N' AND cd.isactive = 'Y' AND cd.AD_Org_ID="+m_AD_Org_ID+" "+
					    " GROUP BY cd.ad_org_id, cd.m_product_id "+
					    " ) "+
					 " union all "+ 	
					   " ( Select cd.ad_org_id,cd.m_product_id,sum(amt) as amt,sum(qty) as qty "+ 	
					   " From M_CostDetail cd "+
					        " JOIN M_MovementLine iline on (cd.m_movementline_id = iline.m_movementline_id) "+ 	
					        " JOIN M_Movement iv on (iline.m_movement_id = iv.m_movement_id) "+
					        " join m_locator lt on(iline.m_locatorto_id=lt.m_locator_id) "+
					   " WHERE  cd.AD_Client_ID=1000000 and cd.m_product_id > 0 "+
					        " AND qty>0 AND  TRUNC(movementdate) between "+DB.TO_DATE(ts1)+" and "+DB.TO_DATE(ts2)+	
					        " AND iv.docstatus in ('CO','CL') AND cd.isactive = 'Y' AND cd.AD_Org_ID="+m_AD_Org_ID+" and cd.ad_org_id=lt.ad_org_id "+ 
					   " GROUP BY cd.ad_org_id, cd.m_product_id	"+
					   " ))as cur "+
					   " group by ad_org_id,m_product_id "+
					   " ) "+
					" union all "+
					   " (select ad_org_id,m_product_id,(rate*qty)as amt,qty "+
					   " from "+
					   " (select n.ad_org_id,n.m_product_id,rate,m.qty "+
					   " from "+
					   " (select ad_org_id,m_product_id,qty "+ 
					   " from "+
				       " ( "+
					   " select ad_org_id,m_product_id,sum(movementqty) as qty "+ 
					   " from m_transaction "+
					   " where ad_org_id="+m_AD_Org_ID+" and movementdate between "+DB.TO_DATE(ts3)+" and "+DB.TO_DATE(ts4)+ 
					   " and m_locator_id in(select m_locator_id from m_locator where m_warehouse_id in (select m_warehouse_id from m_warehouse where ad_org_id="+m_AD_Org_ID+")) "+
					   " group by ad_org_id,m_product_id "+
					   " ) as p "+
					   " where qty>0 "+
					" order by ad_org_id,m_product_id "+
					 " ) as m "+
					" join "+
					" (select ad_org_id,m_product_id,(case when sum(qty)=0 then sum(amt) else sum(amt)/sum(qty) end) as rate,sum(amt) as amt,sum(qty) as qty "+ 
					  " FROM  "+
					  " ((Select cd.ad_org_id,cd.m_product_id,(case when sum(case when m_costelement_id=1000005 then 0 else qty end)=0 then sum(amt) else sum(amt)/sum(case when m_costelement_id=1000005 then 0 else qty end) end) as rate,sum(amt) as amt,sum(case when m_costelement_id=1000005 then 0 else qty end) as qty "+     
					    " From  M_CostDetail cd  "+
					          " JOIN C_InvoiceLine iline on (cd.c_invoiceline_id = iline.c_invoiceline_id) "+    
					          " JOIN C_Invoice iv on (iline.c_invoice_id = iv.c_invoice_id) "+
					          " left join m_inoutline iol on(iline.m_inoutline_id=iol.m_inoutline_id) "+    
					          " left join m_inout io on (iol.m_inout_id=io.m_inout_id) "+
					    " WHERE cd.AD_Client_ID=1000000 and cd.m_product_id > 0 "+
					             " AND qty>=0 AND  coalesce(TRUNC(io.dateacct), TRUNC(iv.dateacct)) between "+DB.TO_DATE(ts3)+" and "+DB.TO_DATE(ts4)+
					             " AND iv.docstatus in ('CO','CL') AND iv.issotrx = 'N' AND cd.isactive = 'Y' AND cd.AD_Org_ID="+m_AD_Org_ID+" "+
					    " GROUP BY cd.ad_org_id, cd.m_product_id  "+
					     " ) "+
					 " union all "+ 	
			
					 " ( Select cd.ad_org_id,cd.m_product_id,sum(amt)/sum(qty) as rate,sum(amt) as amt,sum(qty) as qty "+ 	
					   " From M_CostDetail cd "+
					        " JOIN M_MovementLine iline on (cd.m_movementline_id = iline.m_movementline_id) "+ 	
					        " JOIN M_Movement iv on (iline.m_movement_id = iv.m_movement_id) "+
					        " join m_locator lt on(iline.m_locatorto_id=lt.m_locator_id) "+
					   " WHERE  cd.AD_Client_ID=1000000 and cd.m_product_id > 0 "+
					        " AND qty>0 AND  TRUNC(movementdate) between "+DB.TO_DATE(ts3)+" and "+DB.TO_DATE(ts4)+ 	
					        " AND iv.docstatus in ('CO','CL') AND cd.isactive = 'Y' AND cd.AD_Org_ID="+m_AD_Org_ID+" and cd.ad_org_id=lt.ad_org_id "+
					   " GROUP BY cd.ad_org_id, cd.m_product_id	 "+
					   " ) "+
					" )as Master "+
					" group by ad_org_id,m_product_id "+ 
					  " )n  on(m.m_product_id=n.m_product_id) "+
					  " )as pre "+
					  " )) as tot "+
					  " group by ad_org_id,m_product_id "+
					  " order by ad_org_id,m_product_id "+
					 " )as final "+
					 " order by ad_org_id,m_product_id "+
					"";		
				return sql;	
		}
	

private HashMap storeList(String sql1) throws SQLException {
	
			System.out.println("cost detail product cost Sql="+sql1);
			PreparedStatement pstmt = null;
			ResultSet rs =null;
			int org_id=0;
		
			int product_id=0;
			BigDecimal price=Env.ZERO;
			HashMap data=new HashMap();
		
		
			pstmt = DB.prepareStatement (sql1, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				ArrayList al=new ArrayList();
				org_id = rs.getInt(1);
				product_id = rs.getInt(2);
				price=rs.getBigDecimal(3);
			    //price=price1.setScale(4, price1.ROUND_HALF_DOWN);
		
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
			return data;
}


private void mainProcess(HashMap data){
	
	//int insert_count=0; 
	product_id=0;
	price=Env.ZERO;
	StartDate = p_Date1;
	EndDate =p_Date2;
	Trx trx9=null;
	try 
	{
		String trxName9="createPL";
		trx9 = Trx.get(Trx.createTrxName(trxName9), true);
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
						
						deleteRecordByProduct(org_id,year,product_id);
						System.out.println("product_id::"+product_id+"price::"+price);
						X_M_RepostProductPrice x_M_RepostProductPrice=new X_M_RepostProductPrice(Env.getCtx(),0,get_TrxName1());
						x_M_RepostProductPrice.setAD_Org_ID(org_id);
						x_M_RepostProductPrice.setCalendarYear(year);
						x_M_RepostProductPrice.setM_Product_ID(product_id);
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
	}
	catch (Exception e) 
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
}
	
}	//	
