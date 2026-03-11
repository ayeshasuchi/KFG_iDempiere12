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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.logging.Level;

import org.compiere.model.MPayment;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *	Process CompletePayment Batch	
 *	
 *  @author Muntasim
 *  @date 19 Sep 10
 *  @version 1.0
 */
public class CompletePaymentBatchProcess extends SvrProcess
{
	/** Action					*/
	private String	p_DocAction = null;
	
	/** Counter					*/
	private int			m_count = 0;
	private String		m_table_name= "";
	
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
		}
	}   //  prepare

	/**
	 * 	Process Invoice Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		
		ArrayList paymentImpList=new ArrayList();
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String c_payment_id_imp="";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		int c_order_id=0;
		int c_payment_id=0;
		String docstatus="";
		ArrayList paymentList_drafted=new ArrayList();
		try
		{
			String qryExtn="";
			//Code to select the documentno
			sql = "" +
		    " select " + 
			" c_payment_id " +
			" from " + 
			" i_payment" +
			" where ad_client_id=" +AD_Client_ID+
			" AND c_payment_id is not null"+
			//" where i_payment_id=1001039" +
			"";
			System.out.println("Code to select the c_payment_id Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				c_payment_id_imp = rs.getString(1);
				paymentImpList.add(c_payment_id_imp);			
			}
			String c_payment_id_imp_str="";
			for(int i=0;i<paymentImpList.size();i++)
			{
				c_payment_id_imp=(String)paymentImpList.get(i);
				c_payment_id_imp_str=c_payment_id_imp_str+"'"+c_payment_id_imp+"',";
			}
			//System.out.println("documentno_str:"+documentno_str);
			if(!c_payment_id_imp_str.equals(""))
			{
				c_payment_id_imp_str=c_payment_id_imp_str.substring(0, c_payment_id_imp_str.length()-1);
			}
			sql = "" +
		    " select " + 
			" b.c_payment_id,docstatus " +
			" from " + 
			" c_payment b" + 
			" where " +
			//"  b.documentno in " +
			"  b.c_payment_id in " +
			" (" +c_payment_id_imp_str +")"+
			" and docstatus !='VO'"+
			"";
			System.out.println("Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				c_payment_id = rs.getInt(1);
				docstatus =rs.getString(2);
				if(docstatus !=null && docstatus.equals("DR"))
				{
					paymentList_drafted.add(c_payment_id);
				}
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

		for(int i=0;i<paymentList_drafted.size();i++)
		{
			c_payment_id=((Integer)paymentList_drafted.get(i)).intValue();
			System.out.println("drafted c_payment_id="+c_payment_id+"\n");
			completeMPayment(c_payment_id);
		}

		return "Completed #" + m_count;
	}	//	doIt
	
	/**
	 * 	complete payment
	 */
	private void completeMPayment(int c_payment_id)
	{
		if (c_payment_id == 0)
			return;
		MPayment mpayment= new MPayment (Env.getCtx(), c_payment_id, get_TrxName());
		String p_DocAction=mpayment.DOCACTION_Complete;
		mpayment.setDocAction(p_DocAction);
		mpayment.processIt(p_DocAction);
		mpayment.save();
		m_count++;
		mpayment = null;
	}	//	payment
}	//	CompletePaymentBatchProcess
