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
 *	  
 *  @author Muntasim_@Sysnova
 *  @date 30 May 11
 *  @updated by Masud_@Sysnova
 *  @updated 07 Feb 12 
 *  @version 1.1 
 *     
 */
 
public class CreateRepostPriceList extends SvrProcess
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
;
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
      	
      	String first_date_of_year=year_str+last_part1;
      	String last_date_of_year=year_str+last_part2;
      	
      	java.sql.Timestamp ts1 = java.sql.Timestamp.valueOf(first_date_of_year);
      	java.sql.Timestamp ts2 = java.sql.Timestamp.valueOf(last_date_of_year);

			
			String qryExtn="";
			if(m_AD_Org_ID>0)
			{
				qryExtn=" AND cd.AD_Org_ID="+m_AD_Org_ID;
			}
			try
			{ 
			// Purchase Invoice   || Inventory Move
				sql = "" + 				
				" select ad_org_id,m_product_id,sum(amt)/sum(qty)   " +   
				" FROM  " +
				" (   " + 
				" (Select cd.ad_org_id,cd.m_product_id,sum(amt)/sum(qty),sum(amt) as amt,sum(qty) as qty  " +
				"   From  " +
				"   M_CostDetail cd " +				
				"   JOIN C_InvoiceLine iline on (cd.c_invoiceline_id = iline.c_invoiceline_id) " +
				"   JOIN C_Invoice iv on (iline.c_invoice_id = iv.c_invoice_id) " +
				"   left join m_inoutline iol on(iline.m_inoutline_id=iol.m_inoutline_id) "+     //by shyamal
				"   left join m_inout io on (iol.m_inout_id=io.m_inout_id) "+
				"   WHERE "+
				"   cd.AD_Client_ID=1000000 and cd.m_product_id > 0 "+
				"	AND qty>0 AND  TRUNC(io.dateacct) between '2009-02-01' and "+DB.TO_DATE(ts2)+
				"   AND iv.docstatus in ('CO','CL') AND iv.issotrx = 'N' AND cd.isactive = 'Y' "+
				qryExtn+
				" GROUP BY cd.ad_org_id, cd.m_product_id "+ 
				"  ) "+
				"  union all "+
				"	( Select cd.ad_org_id,cd.m_product_id,sum(amt)/sum(qty),sum(amt) as amt,sum(qty) as qty "+
				"	From "+
				"	M_CostDetail cd "+
				"	JOIN M_MovementLine iline on (cd.m_movementline_id = iline.m_movementline_id) "+
				"	JOIN M_Movement iv on (iline.m_movement_id = iv.m_movement_id) "+
				"	WHERE "+
				"	cd.AD_Client_ID=1000000 and cd.m_product_id > 0 "+ 
				"	AND qty>0 AND  TRUNC(movementdate) between '2009-02-01' and "+DB.TO_DATE(ts2)+
				"	AND iv.docstatus in ('CO','CL') AND cd.isactive = 'Y'  "+
				qryExtn+
				"	GROUP BY cd.ad_org_id, cd.m_product_id "+    
				"	 ) "+
				"  union all "+
				"	(Select cd.ad_org_id,cd.m_product_id,sum(amt)/sum(qty),sum(amt) as amt,sum(qty) as qty "+
				"	From "+
				"	M_CostDetail cd "+
				"	JOIN M_InventoryLine iline on (cd.M_InventoryLine_id = iline.M_InventoryLine_id)  "+
				"	JOIN M_Inventory iv on (iline.M_Inventory_id = iv.M_Inventory_id) "+
				"	WHERE "+
				"	cd.AD_Client_ID=1000000 and cd.m_product_id > 0 "+ 
				"	AND qty>0 AND movementdate='2009-02-01' "+ 
				"	AND iv.docstatus in ('CO','CL') AND cd.isactive = 'Y' "+
				qryExtn+
				"	GROUP BY cd.ad_org_id, cd.m_product_id "+    
				"	 ) "+	
				"	) as Master "+
				"	group by ad_org_id,m_product_id "+
				"";		
				
				//" And cd.AD_ORG_ID=1000028 AND cd.m_product_id=1003006" + 
				
				
			System.out.println("cost detail product cost Sql="+sql);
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

	
}	//	