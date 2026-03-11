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
import java.sql.Savepoint;
import java.util.ArrayList;
import java.util.logging.Level;

import org.compiere.model.MOrder;
import org.compiere.model.MPayment;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;

/**
 *	Process VoidBatchProcess Batch	
 *	
 *  @author Muntasim
 *  @date 06 Sep 10
 *  @version 1.0
 *  @version v 1.0   2010/09/06 00:00 AM  Muntasim
 *  @version v 2.0   2010/10/07 10:08 AM  Muntasim
 */
public class VoidBatchProcess extends SvrProcess
{
	/** Action					*/
	private String	p_DocAction = null;
	
	/** Counter					*/
	private int			m_count = 0;
	private String		m_table_name= "";
	private String		m_err_msg= "";
	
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
			else if (name.equals("TableName"))
				m_table_name = (String)para[i].getParameter();
		}
	}   //  prepare

	/**
	 * 	Process Invoice Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		
		ArrayList documentList=new ArrayList();
		String sql="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String documentno="";

		int c_order_id=0;
		ArrayList orderList=new ArrayList();
		int c_payment_id=0;
		String docstatus="";
		//ArrayList paymentList=new ArrayList();
		ArrayList paymentList_drafted=new ArrayList();
		ArrayList paymentList_completed=new ArrayList();

		try
		{
			String qryExtn="";
			//Code to select the documentno
			sql = "" +
		    " select " + 
			" documentno " +
			" from " + 
			" I_Documentvoid" + 
			"";
			System.out.println("Code to select the documentno Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				documentno = rs.getString(1);
				documentList.add(documentno);			
			}
			String documentno_str="";
			for(int i=0;i<documentList.size();i++)
			{
				documentno=(String)documentList.get(i);
				documentno_str=documentno_str+"'"+documentno+"',";
			}
			//System.out.println("documentno_str:"+documentno_str);
			if(!documentno_str.equals(""))
			{
				documentno_str=documentno_str.substring(0, documentno_str.length()-1);
			}
			if(m_table_name !=null && m_table_name.equals("order"))
			{	
				//System.out.println("documentno_str:"+documentno_str);
				sql = "" +
			    " select " + 
				" b.c_order_id " +
				" from " + 
				" c_order b" + 
				" where " +
				//"  b.documentno in " +
				"  b.c_order_id in " +				
				" (" +documentno_str +")" +
			    " and docstatus !='VO'"+   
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
			if(m_table_name !=null && m_table_name.equals("payment"))
			{	
				sql = "" +
			    " select " + 
				" b.c_payment_id,docstatus " +
				" from " + 
				" c_payment b" + 
				" where " +
				//"  b.documentno in " +
				"  b.c_payment_id in " +
				" (" +documentno_str +")"+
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
					if(docstatus !=null && docstatus.equals("CO"))
					{
						paymentList_completed.add(c_payment_id);
					}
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

		for(int i=0;i<orderList.size();i++)
		{
			c_order_id=((Integer)orderList.get(i)).intValue();
			System.out.println("c_order_id="+c_order_id+"\n");
			voidOrder(c_order_id);
			
		}

		for(int i=0;i<paymentList_drafted.size();i++)
		{
			c_payment_id=((Integer)paymentList_drafted.get(i)).intValue();
			System.out.println("drafted c_payment_id="+c_payment_id+"\n");
			voidMPayment(c_payment_id);
		}
		
		for(int i=0;i<paymentList_completed.size();i++)
		{
			c_payment_id=((Integer)paymentList_completed.get(i)).intValue();
			System.out.println("completed c_payment_id="+c_payment_id+"\n");
			reverseMPayment(c_payment_id);
		}
		
//        sql = "DELETE FROM I_Documentvoid";
//        int no = DB.executeUpdate(sql.toString(), get_TrxName());
        String retMsg="Voided #" + m_count;
        if(!m_err_msg.equals(""))
        {
        	retMsg=retMsg+"\n Err id:"+m_err_msg;
        }
		return retMsg;
	}	//	doIt
	
	/**
	 * 	void Order
	 */
	private void voidOrder(int c_order_id)
	{
		if (c_order_id == 0)
			return;
		//MOrder mOrder = new MOrder (Env.getCtx(), c_order_id, get_TrxName());
		MOrder mOrder=null; //07 Oct 10
		Savepoint sp1=null;
		Trx trx = null;
		try
		{
			String trxName=Trx.createTrxName("KVO"); ////KfgVoidOrder
	      	trx = Trx.get(trxName, true);
	      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
	      	trx.getConnection().setAutoCommit(false);
	      	sp1=trx.setSavepoint("sp1");
			mOrder=new MOrder(Env.getCtx(), c_order_id, trx.getTrxName());
			String p_DocAction=mOrder.DOCACTION_Void;
			mOrder.setDocAction(p_DocAction);
			mOrder.processIt(p_DocAction);
			mOrder.save();
			trx.getConnection().commit();
			m_count++;
			mOrder = null;
		}
		catch(Exception e)
		{
			System.out.println("eeee"+e.getMessage());
			if(sp1 !=null)
			{
				System.out.println("Sales order Batch process Role backing start");
				try
				{
					trx.getConnection().rollback(sp1);
				}
				catch(Exception e1)
				{
					System.out.println("Save point Exception:"+e1.getMessage());
				}
				System.out.println("Role backed ");
				m_err_msg=m_err_msg+c_order_id+",";
			}
		}
		finally
		{
			if(trx !=null)
			{
				trx.close();
			}
		}
	}	//	voidOrder
	
	/**
	 * 	void payment
	 */
	private void voidMPayment(int c_payment_id)
	{
		if (c_payment_id == 0)
			return;
		//MPayment mpayment= new MPayment (Env.getCtx(), c_payment_id, get_TrxName());
		MPayment mpayment=null;
		Savepoint sp1=null;
		Trx trx = null;
		try
		{
			String trxName=Trx.createTrxName("KVP"); //KfgVoidPayment
			trx = Trx.get(trxName, true);
	      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
	      	trx.getConnection().setAutoCommit(false);
	      	sp1=trx.setSavepoint("sp1");
	      	mpayment= new MPayment (Env.getCtx(), c_payment_id, get_TrxName());
			String p_DocAction=mpayment.DOCACTION_Void;
			mpayment.setDocAction(p_DocAction);
			mpayment.processIt(p_DocAction);
			mpayment.save();
			trx.getConnection().commit();
			m_count++;
			mpayment = null;
		}
		catch(Exception e)
		{
			if(sp1 !=null)
			{
				System.out.println("Payment Void Batch process Role backing start");
				try
				{
					trx.getConnection().rollback(sp1);
				}
				catch(Exception e1)
				{
					System.out.println("Save point Exception:"+e1.getMessage());
				}
				System.out.println("Role backed ");
				m_err_msg=m_err_msg+c_payment_id+",";
			}
		}
		finally
		{
			if(trx !=null)
			{
				trx.close();
			}
		}
	}	//	payment
	
	/**
	 * 	reverse correct  payment
	 */
	private void reverseMPayment(int c_payment_id)
	{
		if (c_payment_id == 0)
			return;
		//MPayment mpayment= new MPayment (Env.getCtx(), c_payment_id, get_TrxName());
		MPayment mpayment=null;
		Savepoint sp1=null;
		Trx trx = null;
		try
		{
			String trxName=Trx.createTrxName("KRP"); //KfgReversePayment
			trx = Trx.get(trxName, true);
	      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
	      	trx.getConnection().setAutoCommit(false);
	      	sp1=trx.setSavepoint("sp1");
	      	mpayment= new MPayment (Env.getCtx(), c_payment_id, get_TrxName());
			String p_DocAction=mpayment.DOCACTION_Reverse_Correct;
			mpayment.setDocAction(p_DocAction);
			mpayment.processIt(p_DocAction);
			mpayment.save();
			trx.getConnection().commit();
			m_count++;
			mpayment = null;
		}
		catch(Exception e)
		{
			if(sp1 !=null)
			{
				System.out.println("Payment Reverse Batch process Role backing start");
				try
				{
					trx.getConnection().rollback(sp1);
				}
				catch(Exception e1)
				{
					System.out.println("Save point Exception:"+e1.getMessage());
				}
				System.out.println("Role backed ");
				m_err_msg=m_err_msg+c_payment_id+",";
			}
		}
		finally
		{
			if(trx !=null)
			{
				trx.close();
			}
		}
	}	//	payment

}	//	voidBatchProcess
