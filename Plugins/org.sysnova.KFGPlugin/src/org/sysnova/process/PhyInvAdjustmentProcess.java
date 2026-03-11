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
import java.util.Vector;
import java.util.logging.Level;

 import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MWarehouse;
import org.compiere.process.DocAction;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;


/**
 *	Process for Physical Inventory Adjustment	
 *	
 *  @author Muntasim
 *  @date   19 July 11
 *  @update 03 Aug 11
 *  @version 1.0
 */
public class PhyInvAdjustmentProcess extends SvrProcess
{
	private int			m_AD_Org_ID= 0;
	private int			m_M_Warehouse_ID= 0;
	private String	    productIdStr= "";
	private String m_trxName1 = null;
	private Timestamp	p_Date = null;
	ArrayList balance_list=null;
	/** Document Action	*/
	private String		p_docAction = DocAction.ACTION_Complete;
	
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
			else if (name.equals("M_Warehouse_ID"))
				m_M_Warehouse_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("M_Product_ID"))
				productIdStr = (String)para[i].getParameter();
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
		
		System.out.println("doIt  get_TrxName()::"+get_TrxName());
		Timestamp now11 = new Timestamp(System.currentTimeMillis());
		long now1 = System.currentTimeMillis();

		String msg="";
		int m_warehouse_id=0,m_product_id=0,t_stockbalance_id=0;
		BigDecimal regBalance=Env.ZERO,erpBalance=Env.ZERO,differenceQty=Env.ZERO;
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		Timestamp movementDate=now11;

		try
		{
			String qryExtn="";
			if(m_AD_Org_ID>0)
			{
				qryExtn=" AND AD_Org_ID="+m_AD_Org_ID;
			}
			if(m_M_Warehouse_ID>0)
			{
				qryExtn=" AND M_Warehouse_ID="+m_M_Warehouse_ID;
			}
			if(!productIdStr.equals(""))
			{
				qryExtn=qryExtn+" AND  M_Product_ID in ("+productIdStr+")";
			}
			if(p_Date !=null)
			{
				String year_str=""+(p_Date.getYear()+1900);
				int year=Integer.parseInt(year_str);
				qryExtn=qryExtn+" AND calendaryear ="+year;
				/* blocked 03 Aug 11
				String last_part2="-12-31 00:00:00";
				String last_part2="-12-30 00:00:00";
				String last_date_of_year=year_str+last_part2;
				java.sql.Timestamp ts2 = java.sql.Timestamp.valueOf(last_date_of_year);
				movementDate=ts2;
				*/
				movementDate=p_Date;
			}
			//Code to select the un-processed lines for m_warehouse 
			sql = "" +
			" select " +  
			" m_warehouse_id,m_product_id,regbalance,erpbalance,differenceQty" +
			" from   T_StockBalance" + 
			" where   " +
			" processed='N'" +
			" AND differenceQty !=0" + //24 July 11
			" " +qryExtn +
			" " +
			" order by m_product_id" +
			"";
			System.out.println("Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			balance_list=new ArrayList();
			while (rs.next ())
			{
				m_warehouse_id= rs.getInt(1);
				m_product_id = rs.getInt(2);
				regBalance= rs.getBigDecimal(3);
				erpBalance= rs.getBigDecimal(4);
				differenceQty= rs.getBigDecimal(5);

				Vector v=new Vector();
				v.add(0, m_warehouse_id);
				v.add(1, m_product_id);
				v.add(2, regBalance);
				v.add(3, erpBalance);
				v.add(4, differenceQty);
				
				balance_list.add(v);
			}
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		finally
		{
			if(rs !=null)
				rs.close ();
			if(pstmt !=null)
			pstmt.close ();
			pstmt = null;
		}

		if(balance_list !=null && balance_list.size()==0)
			return "No record found in T_StockBalance table"; 
		
		
		String first="";
		String last="";
		int product_count=0;
		int line_count=0;
		MInventory mInventory=null;
		
		Trx trx9=null;
		try 
		{
			String trxName9="phyInvAdj";
			trx9 = Trx.get(Trx.createTrxName(trxName9), true);
			//System.out.println("trx9.getTrxName()::"+trx9.getTrxName());
			//System.out.println("IsTransaction Active: "+trx9.isActive());
	      	trx9.start();
	      	if(trx9.isActive())
		    {  
	      		set_TrxName1(trx9.getTrxName());
	      		
	      		//create header
	      		if(balance_list !=null && balance_list.size()>0)
	      		{
	      			product_count=balance_list.size();
	      			MWarehouse mWarehouse=new MWarehouse(getCtx(),m_M_Warehouse_ID,get_TrxName1()); 
	      			mInventory=create_inventory(mWarehouse.getAD_Org_ID(),m_M_Warehouse_ID,movementDate);
	      		}
	      		
				for(int i=0;i<balance_list.size();i++)
				{
					Vector v=(Vector)balance_list.get(i);
					m_warehouse_id = ((Integer)v.get(0));
					m_product_id = ((Integer)v.get(1));
					regBalance = ((BigDecimal)v.get(2));
					erpBalance = ((BigDecimal)v.get(3));
					differenceQty = ((BigDecimal)v.get(4));
					System.out.println("m_product_id::"+m_product_id+"regBalance::"+regBalance+"differenceQty:"+differenceQty);
					//create lines
					if(mInventory !=null)
					{
						sql = " select M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,sum(QtyCount) as QtyCount,sum(QtyBook) as  QtyBook" +
							  " FROM" +
							  " inventory_adjustment (" + m_warehouse_id + ", "+m_product_id+"," + differenceQty + ") as adj" +
							  " group by adj.m_locator_id, adj.m_product_id, adj.m_attributesetinstance_id" +
							  " FROM DUAL"
							  ;
						System.out.println("Sql="+sql);
						PreparedStatement cnsql = null;
						cnsql = DB.prepareStatement(sql, get_TrxName1());
						ResultSet cs = cnsql.executeQuery();
						while (cs.next())
						{	
							int M_Locator_ID=cs.getInt(1);
							int M_Product_ID=cs.getInt(2);
							int M_AttributeSetInstance_ID=cs.getInt(3);
							BigDecimal QtyCount=cs.getBigDecimal(4);
							BigDecimal QtyBook=cs.getBigDecimal(5);
							int no=create_inventoryLine(mInventory,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,QtyBook,QtyCount,erpBalance);
							line_count=line_count+no;
						}
						cs.close();
						cnsql.close();
						cnsql = null;
						
						//update T_StockBalance Processed
						//X_T_StockBalance x_T_StockBalance=new X_T_StockBalance(getCtx(),t_stockbalance_id,get_TrxName1());
						if(p_Date !=null)
						{
							//25 July 11
							String year_str=""+(p_Date.getYear()+1900);
							int year=Integer.parseInt(year_str);
						     sql =  " UPDATE T_StockBalance " +
						     		"set Processed ='Y',updated=now()" +
					    	   " WHERE " +
				               " m_warehouse_id = "+m_warehouse_id+" "+
				               " AND m_product_id = "+m_product_id+" "+
				               " AND calendaryear = "+year+
				               "";	    
					     int no = DB.executeUpdate(sql,get_TrxName1());
						}
					}
				}
				
				boolean isSave=false;
				boolean isProcessed=true;
				if (mInventory != null)
				{
					if (!mInventory.processIt(p_docAction))
					{
						log.warning("complete Inventory - failed: " + mInventory);
						addLog("complete Inventory - failed: " + mInventory);
						isProcessed=false;
					}
					isSave=mInventory.save();
				}
				
				if (mInventory != null && line_count >0 && isProcessed && isSave)
				{
					trx9.commit(true);
					addLog("DocumentNo:"+mInventory.getDocumentNo());
				}
				else
				{
					trx9.rollback();
					addLog("Not Saved");
				}
		    }
		} catch (Exception e) 
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
			trx9.rollback();
			addLog("NotSaved");
		}
		finally
		{
	        if(trx9 != null)
	        	trx9.close();
	        
	        trx9 = null;
	        set_TrxName1(null);
	        
	        balance_list=null;
	        mInventory = null;
		}		

		Timestamp now22 = new Timestamp(System.currentTimeMillis());
		long now2=System.currentTimeMillis();
		//System.out.println("===now1:"+now1+"now2::"+now2);
		long diff = (now2 - now1)/1000;
		String req_time="<BR>StratTime:"+now11+"<BR>EndTime:"+now22+ "<BR>Diff:"+diff +"Sec";
		
		msg="\n"+req_time;
		addLog("Product Count: "+product_count+" Line Count::"+line_count);
		balance_list=null;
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
	
	public MInventory create_inventory(int AD_Org_ID,int M_Warehouse_ID,Timestamp DateTrx)
	{
		
		String descExt="";
		if(p_Date !=null)
		{
			String year_str=""+(p_Date.getYear()+1900);
			int year=Integer.parseInt(year_str);
			//03 Aug 11
			String day_str=""+(p_Date.getDate());
			String mon_str=""+(p_Date.getMonth()+1); //04 Aug 11
			char padding_character='0';
			day_str=paddingString(day_str,2,padding_character,true);
			mon_str=paddingString(mon_str,2,padding_character,true);
			descExt=year+mon_str+day_str;
		}	
		MInventory mInventory=null;
		Timestamp now = new Timestamp(System.currentTimeMillis());
		int mInventoryId=0;
		mInventory=new MInventory(Env.getCtx(), 0, get_TrxName1());
		String description=descExt+" [PhyInvAdj-"+now+"]";
		mInventory.setDescription(description);
		int C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG
		mInventory.setC_DocType_ID(C_DocType_ID);
		//chk what the ware house it is 
		mInventory.setM_Warehouse_ID(M_Warehouse_ID);
		mInventory.setApprovalAmt(Env.ZERO);
		mInventory.setAD_Org_ID(AD_Org_ID);
		mInventory.setMovementDate(DateTrx);
		boolean isSave=mInventory.save();
		if(isSave)
			mInventoryId=mInventory.get_ID();
		return mInventory;
	}
	
	
	public int create_inventoryLine(MInventory mInventory,int M_Locator_ID,int M_Product_ID,int M_AttributeSetInstance_ID,BigDecimal QtyBook,BigDecimal QtyCount,BigDecimal erpBalance)
	{
		int save=0;
		BigDecimal QtyInternalUse=Env.ZERO;
		MInventoryLine mInventoryLine=null;
		mInventoryLine=new MInventoryLine(mInventory,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,QtyBook,QtyCount);
		mInventoryLine.setQtyInternalUse(QtyInternalUse);
		String InventoryType="D";  //INVENTORYTYPE_Inventory Difference
		mInventoryLine.setInventoryType(InventoryType);
		mInventoryLine.setDescription("M_Product_ID:"+M_Product_ID+"-->PrevQty:"+erpBalance);
		mInventoryLine.setM_Locator_ID(M_Locator_ID);
		mInventoryLine.setAD_Org_ID(mInventory.getAD_Org_ID());
		mInventoryLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
		if(mInventoryLine.save())
			save=1;
		return save;
	}
	
	/** @date :03 Aug 11
	  ** pad a string S with a size of N with char C 
	  ** on the left (True) or on the right(flase)
	  **/
	  public static String paddingString
	      ( String s, int n, char c , boolean paddingLeft  ) {
	    StringBuffer str = new StringBuffer(s);
	    int strLength  = str.length();
	    if ( n > 0 && n > strLength ) {
	      for ( int i = 0; i <= n ; i ++ ) {
	            if ( paddingLeft ) {
	              if ( i < n - strLength ) str.insert( 0, c );
	            }
	            else {
	              if ( i > strLength ) str.append( c );
	            }
	      }
	    }
	    return str.toString();
	  }
}	//	