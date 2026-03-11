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
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Inventory;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCost;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MProduct;
import org.compiere.model.X_M_Inventory;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;


/**
 *	Process RepostInternalUseBatchProcess 	
 *	
 *  @author Muntasim
 *  @date 27 Jan 11
 *  @version 1.0
 *  @version 1.1 @date :27 Jan 11
 */
public class RepostInternalUseBatchProcess extends SvrProcess
{
	private int			m_AD_Org_ID= 0;
	private Timestamp	p_DateFrom = null;
	private Timestamp	p_DateTo = null;
	private Timestamp	p_CreatedDateFrom = null;
	private Timestamp	p_CreatedDateTo = null;
	private int			p_M_Inventory_ID= 0;
	private String	    productIdStr= "";
	ArrayList invList=new ArrayList();
	private MInventoryLine[]	m_lines = null;
	Properties ctx = Env.getCtx();
	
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
			else if (name.equals("DateFrom"))
				p_DateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("DateTo"))
				p_DateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("CreatedDateFrom"))
				p_CreatedDateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("CreatedDateTo"))
				p_CreatedDateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("M_Product_ID"))
				productIdStr = (String)para[i].getParameter();
			else if (name.equals("M_Inventory_ID"))
				p_M_Inventory_ID = ((BigDecimal)para[i].getParameter()).intValue();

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
		int M_Inventory_ID=0;
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		try
		{
			String qryExtn="";
			if(m_AD_Org_ID>0)
			{
				qryExtn=" AND inv.AD_Org_ID="+m_AD_Org_ID;
			}
			if(!productIdStr.equals(""))
			{
				qryExtn=qryExtn+" AND  invline.M_Product_ID in ("+productIdStr+")";
			}
			if(p_DateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(inv.MovementDate)>="+DB.TO_DATE(p_DateFrom);
			}
			if(p_DateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(inv.MovementDate)<="+DB.TO_DATE(p_DateTo);
			}
			if(p_CreatedDateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(inv.Created)>="+DB.TO_DATE(p_CreatedDateFrom);
			}
			if(p_CreatedDateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(inv.Created)<="+DB.TO_DATE(p_CreatedDateTo);
			}
			if(p_M_Inventory_ID>0)
			{
				qryExtn=qryExtn+" AND inv.M_Inventory_ID="+p_M_Inventory_ID;
			}
			//1000168-Broken Egg
			//1000094==Burst
			//1000095==candling
			//1000096==Cracked Egg
			//1000097==Damaged Egg
			//1000092==Mortality
			//1000093==Unhatched
			//1000160=Chick Disposal
			
			//Code to select the processed M_Inventory which has this product 
			sql = "" +
			" select " +  
			" distinct(inv.M_Inventory_ID),inv.processedon" +
			" from   M_Inventory inv" +
			" join M_InventoryLine invline on (inv.M_Inventory_ID=invline.M_Inventory_ID)" + 
			" where   " +
			" inv.processed='Y'" +
			" AND qtyinternaluse >0" +
			" and c_charge_id in (1000168,1000094,1000095,1000096,1000097,1000092,1000093,1000160)" +
			" " +qryExtn +
			" group by inv.M_Inventory_ID,inv.processedon" +
			" order by inv.processedon" +
			"";
			System.out.println("Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				M_Inventory_ID = rs.getInt(1);
				invList.add(M_Inventory_ID);			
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

		System.out.println("invList::"+invList);
		
		String first="";
		String last="";
		int count=0;
		for(int i=0;i<invList.size();i++)
		{
			M_Inventory_ID=((Integer)invList.get(i)).intValue();
			boolean isUpdate=UpdateInvoice(M_Inventory_ID);
			if(i==0)
				first="First:"+M_Inventory_ID;
			if(i==invList.size()-1)
				last="Last :"+M_Inventory_ID;
			if(isUpdate)
				count++;
		}
		
		Timestamp now22 = new Timestamp(System.currentTimeMillis());
		long now2=System.currentTimeMillis();
		System.out.println("RepostInternalUseProcess= ===now1:"+now1+"now2::"+now2);
		long diff = (now2 - now1)/1000;
		msg="Reposted:"+count;
		addLog("StratTime:"+now11+"EndTime:"+now22+ "\nDiff:"+diff +"Sec");
		addLog(first+"\n"+last);
		return msg; 
	}	//	doIt
	
	private boolean  UpdateInvoice(int invID)
	{
		boolean isReposted=false;
		int productID = 0;
		BigDecimal currentCost=Env.ZERO;
		BigDecimal movementQty = Env.ZERO;
		BigDecimal newamt = Env.ZERO;
		String sql1="";
		int M_InventoryLine_ID = 0;
		int AD_Org = 0;
		MInventoryLine[] mlines = getLines(invID);
		for(int i=0;i<mlines.length;i++)
		{
			MInventoryLine mline = mlines[i];
			M_InventoryLine_ID = mline.getM_InventoryLine_ID();
			if (mline.getM_Product_ID() >  0) 
			{
				AD_Org=mline.getAD_Org_ID();
				productID = mline.getM_Product_ID();
				movementQty = mline.getMovementQty().abs();			
				currentCost = getProductCost(productID,0,AD_Org);
				newamt = movementQty.multiply(currentCost).negate();
				if(currentCost.compareTo(Env.ZERO)== 1)
				{	
				//System.out.println("selctsql:where M_InventoryLine_ID = "+M_InventoryLine_ID);
				sql1 = " UPDATE M_CostDetail "+
				       " set amt = "+newamt+" "+
				       " where M_InventoryLine_ID = "+M_InventoryLine_ID+" ";
				System.out.println("updatesql:"+sql1);
				int no = DB.executeUpdate(sql1,get_TrxName());
				System.out.println(no);
			    }
	        }
		}	
	    if(invID != 0)
	    {
		  repostInventory(invID);
		  isReposted=true;
	    }	
	    else 
	    {
		  isReposted=false;
	    }
		return isReposted;  
	}	

	private Doc_Inventory getInventoryDoc(X_M_Inventory inventory)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_Inventory doc = (Doc_Inventory) Doc.get(ass, X_M_Inventory.Table_ID, inventory.getM_Inventory_ID(), false, inventory.get_TrxName());
		return doc;
	}
	
	/**
	 * 	repost Order
	 */
	private String repostInventory(int record_id)
	{
		if (record_id == 0)
				return null;
		MInventory inv=new MInventory(Env.getCtx(),record_id,get_TrxName()); 
		Doc_Inventory doc = this.getInventoryDoc(inv);
		boolean force=true;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		inv = null;
		return postStr;
	}	//	repostOrder
	
	/**
	 * 	Get Lines of MInventoryLine
	 * 	@param requery refresh from db
	 * 	@return lines
	 */
	public MInventoryLine[] getLines (int M_Inventory_ID)
	{
		ArrayList<MInventoryLine> list = new ArrayList<MInventoryLine>();
		String sql = "SELECT * FROM M_InventoryLine WHERE M_Inventory_ID="+M_Inventory_ID+" ORDER BY Line";
		//System.out.println("sql::"+sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new MInventoryLine(getCtx(), rs, get_TrxName()));
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql, ex);
			list = null;
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
		//
		if (list == null)
			return null;
		//
		m_lines = new MInventoryLine[list.size()];
		list.toArray(m_lines);
		return m_lines;
	}	//	

	public BigDecimal getProductCost(int M_Product_ID,int M_AttributeSetInstance_ID,int org)
	{
		BigDecimal currentCost=Env.ZERO;
		MProduct product=new MProduct(ctx,M_Product_ID,null);
		String C_AcctSchema_ID_str =Msg.translate(Env.getCtx(), "$C_AcctSchema_ID");
		int C_AcctSchema_ID=Integer.parseInt(C_AcctSchema_ID_str);
		MAcctSchema as =new MAcctSchema(ctx,C_AcctSchema_ID,null);
		String costingMethod=null;
		boolean zeroCostsOK=true;
		MCost mCost=new MCost(ctx,0,null);
		currentCost=mCost.getCurrentCost (product,M_AttributeSetInstance_ID,as, org, costingMethod,Env.ONE, 0,zeroCostsOK, null,"",0);
		return currentCost;
	}
}	//	