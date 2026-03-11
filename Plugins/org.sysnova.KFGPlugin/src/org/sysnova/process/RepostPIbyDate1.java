package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.logging.Level;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Inventory;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.X_M_Inventory;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;

/**
 *	Process Repost 
 *  @author Muntasim@Sysnova
 *  @date 01 Aug 11
 *  @update 02 Aug 11
 *  @version 1.0
 *  @updated 08 Mar 12 by@Masud@Sysnova
 *  @updated 17 Apr 12 by@Shyamal@Sysnova 
 */
public class RepostPIbyDate1 extends SvrProcess          
{
	private String sql;
	Properties ctx = Env.getCtx();
	int AD_Client_ID=0;
    String message = "";
    int m_object_id=0;
    String IdStr="";
    String description="";
	private String m_trxName1 = null;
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
			else if (name.equals("M_Inventory_ID"))
				IdStr = (String)para[i].getParameter();
			else if (name.equals("Description"))
				description = (String)para[i].getParameter();
		}
	  //  prepare
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
	}
	/**
	 * 	Process 
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		System.out.println("doIt  get_TrxName()::"+get_TrxName());
		Timestamp now11 = new Timestamp(System.currentTimeMillis());
		long now1 = System.currentTimeMillis();

		String msg ="";
		ArrayList inventoryList=new ArrayList();
		ArrayList inventoryList_str=new ArrayList();
		int M_Inventory_ID=0;
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;

	   try
	   {
		   if((IdStr !=null && IdStr.equals("")) && (description != null && description.equals("")))
		   {
			   return "NO M_Inventory_ID OR Description";
		   }
		   
			if(!IdStr.equals(""))
			{
				m_object_id=Integer.parseInt(IdStr);
				if(m_object_id==0)
					return "NO M_Inventory_ID";
			}
			
			int AD_Role_ID=Env.getAD_Role_ID(Env.getCtx());
			MRole mRole=new MRole(Env.getCtx(),AD_Role_ID,get_TrxName());
			String roleName=mRole.getName();
			System.out.println("roleName::"+roleName);
			//if(AD_Role_ID != 1000274)
			if(roleName!=null &&!roleName.equals("Physical Inventory Adjustment")) //AD_Role_ID == 1000274
			{
				return "You Have NO Permission To Do It. Only Physical Inventory Adjustment Role can do it.";
			}
			//m_object_id=1070542;
			
			String qryExtn="";
			if(m_object_id>0)
			{
				qryExtn=qryExtn+" AND M_Inventory_ID="+m_object_id;
			}
			if(description !=null && description.contains(""))
			{
				qryExtn=qryExtn+" AND description like '%"+description+"%'";
			}

			//Code to select the processed production orders which has this consumed product 
			sql = "" +
			" select " +  
			" M_Inventory_ID" +
			" FROM M_Inventory " +
			" WHERE " +
			" processed='Y' AND posted='Y'  AND docstatus in ('CO','CL','VO','RE') " +
			" " +qryExtn +
			"";
			System.out.println("Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				M_Inventory_ID = rs.getInt(1);
				if(!inventoryList_str.contains(""+M_Inventory_ID))
				{	
					if(!inventoryList_str.contains(""+M_Inventory_ID))
					{	
						inventoryList.add(M_Inventory_ID);
						inventoryList_str.add(""+M_Inventory_ID);
					}
				}			
			}
	   }
	   catch (Exception e)
	   {
		 System.out.println(e.getMessage());
	   }
	   finally
		{
			if(rs !=null)
				rs.close ();
			if(pstmt !=null)
			pstmt.close ();
			pstmt = null;
		}
	   
		String first="";
		String last="";
		int count=0;
		String retMsg1="";
		Trx trx9=null;
		try 
		{
			String trxName9="repostPhyInv";
			trx9 = Trx.get(Trx.createTrxName(trxName9), true);
			//System.out.println("trx9.getTrxName()::"+trx9.getTrxName());
			//System.out.println("IsTransaction Active: "+trx9.isActive());
	      	trx9.start();
	      	if(trx9.isActive())
		    {  
		      	set_TrxName1(trx9.getTrxName());	
				for(int i=0;i<inventoryList.size();i++)
				{
					M_Inventory_ID=((Integer)inventoryList.get(i)).intValue();
					String retMsg=repost("",M_Inventory_ID);
					if(i==0)
						first="First:"+M_Inventory_ID;
					if(i==inventoryList.size()-1)
						last="Last :"+M_Inventory_ID;
					if(retMsg!=null)
					{
						retMsg1=retMsg1+retMsg;
						count++;
					}
				}
				trx9.commit(true);
		    }
		} catch (SQLException e) 
		{
			System.out.println(e.getMessage());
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
		//repostOrder(1005557);
		
		Timestamp now22 = new Timestamp(System.currentTimeMillis());
		long now2=System.currentTimeMillis();
		//System.out.println("===now1:"+now1+"now2::"+now2);
		long diff = (now2 - now1)/1000;
		String req_time="StratTime:"+now11+"EndTime:"+now22+ "\nDiff:"+diff +"Sec";
		msg="\n"+req_time;
		addLog("Reposted:"+count);
		addLog(first+"\n"+last);
		//addLog(retMsg1);
		return msg; 

	   		
	}

	private int UpdateCostDetail(BigDecimal yearPrice,int M_InventoryLine_ID)
	{
		int no=0;
		try
		{
		    String sql1 = " UPDATE M_costdetail set amt = " + yearPrice +"*qty" +    //Masud 08-03-2012
		           		  " WHERE M_InventoryLine_ID = "+M_InventoryLine_ID+" "+   
		           "";
		    //System.out.println("update sql::"+sql1);
		   	no = DB.executeUpdate(sql1,get_TrxName1());
		}
		catch (Exception e)
		{
			 System.out.println(e.getMessage());
		}
	   	return no;
	}	
	
	private Doc_Inventory getInventoryDoc(X_M_Inventory inventory)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(ctx, AD_Client_ID);
		Doc_Inventory doc = (Doc_Inventory) Doc.get(ass, X_M_Inventory.Table_ID, inventory.getM_Inventory_ID(), false, inventory.get_TrxName());
		return doc;
	}
	
	
	public String repost(String msg,int mInventory_id) throws Exception
	{
		MInventory mInventory=null;
	    MInventoryLine[] mInventoryLines=null;
		
		BigDecimal total_price=Env.ZERO;
		String product_value="";
		int year=0;
		mInventory=new MInventory(Env.getCtx(), mInventory_id, get_TrxName1());
		
		
		if(mInventory !=null)
		{	
			Timestamp movementDate=mInventory.getMovementDate();
			year=movementDate.getYear()+1900;
			mInventoryLines = mInventory.getLines(true);
		}
		
		Timestamp st=mInventory.getMovementDate();
		java.sql.Date date2 = new java.sql.Date(st.getTime());

		MProduct m_Product=null;
		if(mInventoryLines!=null)
		{	
			int update=0;
			for (int i = 0; i < mInventoryLines.length; i++)
			{
				MInventoryLine mInventoryLine = mInventoryLines[i];
//				if(mInventoryLine.getM_InventoryLine_ID()!=1149619)
//					continue;
				 //m_Product=new MProduct(Env.getCtx(), mInventoryLine.getM_Product_ID(), get_TrxName());
				 m_Product=new MProduct(Env.getCtx(), mInventoryLine.getM_Product_ID(), get_TrxName1());
				 BigDecimal year_price=Env.ZERO;
				 if(m_Product !=null)
				 {	 
					//Get price of line by year
					 String year_str=""+(date2.getYear()+1900);
					  year_price=getPriceListCost(m_Product.getM_Product_ID(),mInventoryLine.getAD_Org_ID(),year_str); //Getting from custom table
					  if(year_price==null)
						  year_price=getMCostPrice(m_Product.getM_Product_ID(),mInventoryLine.getAD_Org_ID()); //if not found in custom table then from mcost
					  if(year_price !=null)
					  {	
						  if(year_price.compareTo(Env.ZERO)<=0) //04 Aug 11
						  {
							  System.out.println("Price can not be less than/equal Zero for "+m_Product.getM_Product_ID());
						  }
						  else
						  {
							msg=msg+m_Product.getName()+":"+year_price+",";
							//BigDecimal qty=(mInventoryLine.getQtyCount()).subtract(mInventoryLine.getQtyBook());  //Disable By Masud@Sysnova 08-03-2012 
							//total_price=year_price.multiply(qty); //Disable By Masud@Sysnova 08-03-2012 
							//UpdateCostDetail
							int up = UpdateCostDetail(year_price,mInventoryLine.getM_InventoryLine_ID());
							if(up==1)
								update++;
						  }
					  }
				 }
			}// for mInventoryLines.length end 

			System.out.println("mInventoryLines.length::"+mInventoryLines.length+"update::"+update);
			if(mInventoryLines!=null && (update==mInventoryLines.length))
		    {	
			    if(msg.endsWith(","))
			    	msg=msg.substring(0, msg.length()-1);
		    }
			if(update>0)
			{	
				//Repost
				Doc_Inventory doc = this.getInventoryDoc(mInventory);
				boolean force=true;
				boolean repost=true;
				String postStr=doc.post(force, repost);
				if(!mInventory.save())
				{
					msg="Document Not Reposted.";
				}
				else
				{
				}
			}
		}//mInventoryLines!=null end
		return msg;
	}
	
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
	
	/**  Muntasim
	 *  Get Product Costs 
	 *  @return product costs
	 */
	private BigDecimal getPriceListCost(int m_M_Product_ID,int AD_Org_ID,String year_str)
	{
		BigDecimal cost = null;
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		try
		{
		    BigDecimal list_price=Env.ZERO;
			int count=0;

		 sql= "SELECT "
			+ " pricelist"
			+ " FROM m_repostproductprice "
			+ " WHERE " 
			+ " m_product_id='"+m_M_Product_ID+"' " 
			+ " AND AD_Org_ID="+AD_Org_ID 
			+ " AND AD_Client_ID="+1000000
			+ " AND calendaryear="+year_str;
		System.out.println(" sql"+sql);
		
			pstmt = DB.prepareStatement (sql, get_TrxName1());
			rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				list_price = rs.getBigDecimal(1);
				cost=list_price;  //Shyamal@Sysnova.com 17-Apr-2012
				//cost = list_price.divide(Env.ONE,2, BigDecimal.ROUND_HALF_UP); // 01 June 11 
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println("Exception "+e.getMessage());
		}
		
		return cost;
	}   


	private BigDecimal getMCostPrice(int m_M_Product_ID,int AD_Org_ID)
	{
		BigDecimal cost = null;
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		try
		{
		    BigDecimal list_price=Env.ZERO;
			int count=0;

		 sql= "SELECT "
			+ " currentcostprice"
			+ " FROM M_Cost "
			+ " WHERE " 
			+ " m_product_id='"+m_M_Product_ID+"' " 
			+ " AND AD_Org_ID="+AD_Org_ID 
			+ " AND AD_Client_ID="+1000000+"" 
			+ " AND M_AttributeSetInstance_ID=0 AND C_AcctSchema_ID=1000000 AND M_CostType_ID=1000000 AND M_CostElement_ID=1000001" 
			+""
			;
		System.out.println(" sql"+sql);
		
			pstmt = DB.prepareStatement (sql, get_TrxName1());
			rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				list_price = rs.getBigDecimal(1);
				cost=list_price;
				//cost = list_price.divide(Env.ONE,2, BigDecimal.ROUND_HALF_UP); // 01 June 11 
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println("Exception "+e.getMessage());
		}
		
		return cost;
	}   

	
	
}	
