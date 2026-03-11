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
import java.util.ArrayList;
import java.util.logging.Level;

import org.compiere.model.MOrder;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;


/**
 *	Process SundrySOReverseBatchProcess Batch	
 *	
 *  @author Muntasim
 *  @date 03 Aug 10
 *  @version 1.0
 */
public class SundrySOVoidBatchProcess extends SvrProcess
{
	/** Action					*/
	private String	p_DocAction = null;
	
	/** Counter					*/
	private int			m_count = 0;
	private int			m_AD_Org_ID= 0;
	private int			m_C_Order_ID= 0;
	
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
			else if (name.equals("C_Order_ID"))
				m_C_Order_ID = ((BigDecimal)para[i].getParameter()).intValue();
		}
	}   //  prepare

	/**
	 * 	Process Invoice Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		
		ArrayList orderList=new ArrayList();
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		int c_order_id=0;
		try
		{
			String qryExtn="";
			if(m_AD_Org_ID>0)
			{
				qryExtn=" AND b.AD_Org_ID="+m_AD_Org_ID;
			}
			if(m_C_Order_ID>0)
			{
				qryExtn=" AND b.C_Order_ID="+m_C_Order_ID;
			}
			//Code to select the completed sales orders 
			sql = "" +
		    " select " + 
			" b.c_order_id,m_inout_id,a.documentno,a.posted ,b.documentno  ||' ['|| to_char(b.dateordered,'YYYY-MM-DD') ||']' as orderInfo,a.docstatus,b.docstatus,b.posted " +
			" from " + 
			" m_inout a,c_order b" + 
			" where " +
			" b.c_bpartner_id=1001178" + //SundrySales
			" and a.issotrx='Y' " +
			" and a.c_order_id=b.c_order_id" +
			" and a.docstatus='CO'" + //Shipment completed
			" and b.docstatus='CO'" + //Order completed 
			" and b.posted='Y'" +//Sales
			" " +qryExtn +   
			"";
			System.out.println("Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				c_order_id = rs.getInt(1);
				orderList.add(c_order_id);			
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

		String first="";
		String last="";
		for(int i=0;i<orderList.size();i++)
		{
			c_order_id=((Integer)orderList.get(i)).intValue();
			voidOrder(c_order_id);
			if(i==0)
				first="First:"+c_order_id;
			if(i==orderList.size()-1)
				last="Last :"+c_order_id;
			//System.out.println("c_order_id::"+c_order_id);
		}
		//voidOrder(1043525);
		addLog(first+"\n"+last);
		return "Voided #" + m_count;
	}	//	doIt
	
	
	/**
	 * 	void Order
	 */
	private void voidOrder(int c_order_id)
	{
		if (c_order_id == 0)
			return;
		MOrder mOrder = new MOrder (Env.getCtx(), c_order_id, get_TrxName());
		p_DocAction=mOrder.DOCACTION_Void;
		mOrder.setDocAction(p_DocAction);
		mOrder.processIt(p_DocAction);
		mOrder.save();
		//addLog(0, mOrder.getDateOrdered(), mOrder.getGrandTotal(), mOrder.getDocumentNo());
		m_count++;
		
		mOrder = null;
	}	//	voidOrder
	
}	//	voidOrderBatchProcess
