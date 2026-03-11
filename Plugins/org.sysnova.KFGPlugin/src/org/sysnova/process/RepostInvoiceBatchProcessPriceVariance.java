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
import java.util.logging.Level;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_InOut;
import org.compiere.acct.Doc_Invoice;
import org.compiere.acct.Doc_MatchInv;
import org.compiere.acct.Doc_Order;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.compiere.model.MMatchInv;
import org.compiere.model.MOrder;
import org.compiere.model.X_C_Invoice;
import org.compiere.model.X_C_Order;
import org.compiere.model.X_M_InOut;
import org.compiere.model.X_M_MatchInv;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;


/**
 *	Process Repost RepostInvoiceBatchProcessForPriceVariance
 *	
 *  @author Muntasim
 *  @date 22 Nov 10
 *  @version 1.0
 */
public class RepostInvoiceBatchProcessPriceVariance extends SvrProcess
{
	private int			m_AD_Org_ID= 0;
	private Timestamp	p_DateFrom = null;
	private Timestamp	p_DateTo = null;
	private Timestamp	p_CreatedDateFrom = null;
	private Timestamp	p_CreatedDateTo = null;
	private String	    invoiceIdStr= "";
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
			else if (name.equals("C_Invoice_ID"))
				invoiceIdStr = (String)para[i].getParameter();
		}
	}   //  prepare

	/**
	 * 	Process Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		String msg="";
		
		ArrayList orderList=new ArrayList();
		ArrayList inoutList=new ArrayList();
		ArrayList invoiceList=new ArrayList();
		ArrayList invoiceLineList=new ArrayList();
		ArrayList matchinvList=new ArrayList();
		
		
		int c_order_id=0;
		int m_inout_id=0;
		int c_invoice_id=0;
		int c_invoiceline_id=0;
		int m_matchinv_id=0;
		
		String sql="";
		String qryExtn="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		try
		{
			if(m_AD_Org_ID>0)
			{
				qryExtn=qryExtn+" AND b.AD_Org_ID="+m_AD_Org_ID;
			}
			if(p_DateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(b.Dateordered)>="+DB.TO_DATE(p_DateFrom);
			}
			if(p_DateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(b.Dateordered)<="+DB.TO_DATE(p_DateTo);
			}
			if(p_CreatedDateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(b.Created)>="+DB.TO_DATE(p_CreatedDateFrom);
			}
			if(p_CreatedDateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(b.Created)<="+DB.TO_DATE(p_CreatedDateTo);
			}
			if(!invoiceIdStr.equals("") && invoiceIdStr.endsWith(","))
			{
				invoiceIdStr=invoiceIdStr.substring(0, invoiceIdStr.length()-1);
			}
			if(!invoiceIdStr.equals(""))
			{
				qryExtn=qryExtn+" AND d.C_Invoice_ID in ("+invoiceIdStr+")";
			}
			//Code to select the invoices
			sql=""+
			" select     " +
			" b.c_order_id,m_inout_id,d.c_invoice_id " + 
			//" --,b.documentno as ordrdocno,a.documentno as mrdocno,a.posted ,b.documentno  ||' ['|| to_char(b.dateordered,'YYYY-MM-DD') ||']' as orderInfo,a.docstatus,b.docstatus,b.posted " + 
			//" --,c.priceactual,c.pricelist,a.issotrx " +
			" ,e.c_invoiceline_id"+
			" from   " +
			" m_inout a " +  
			" join c_order b on(a.c_order_id=b.c_order_id) " +  
			" join c_orderline c on(b.c_order_id=c.c_order_id) " +          
			" join c_invoice d on(b.c_order_id=d.c_order_id)       " +    
			" join c_invoiceline e on(d.c_invoice_id=e.c_invoice_id) " +  
			" where    " +
			" a.issotrx='Y'" +  //--sales order 
			" and  " +
			" a.docstatus='CO' " +  //--material receive completed
			" and d.docstatus='CO'    " +//--invoice  completed
			" and a.posted='Y'   " +
			" and d.posted='Y'   " +
			//" --AND TRUNC(b.Dateordered)>='2010-02-01' " +
			//" --AND TRUNC(b.Dateordered)<='2010-02-01' " +
			" AND c.priceactual != c.pricelist " +
			" AND c.priceactual>0 " +
			//" and c.c_order_id in (1079466) " +
			//"AND d.C_Invoice_ID in (1102588)"+
			" " +qryExtn +
			"";

			System.out.println("Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				c_order_id = rs.getInt(1);
				m_inout_id = rs.getInt(2);
				c_invoice_id = rs.getInt(3);
				c_invoiceline_id = rs.getInt(4);
				
				
				if(!orderList.contains(c_order_id))
				{	
					orderList.add(c_order_id);
				}

				if(!inoutList.contains(m_inout_id))
				{	
					inoutList.add(m_inout_id);
				}
				if(!invoiceList.contains(c_invoice_id))
				{	
					invoiceList.add(c_invoice_id);
				}  
				if(!invoiceLineList.contains(c_invoiceline_id))
				{	
					invoiceLineList.add(c_invoiceline_id);
				}

			}
			
			
			String c_invoiceLine_id_str="";
			System.out.println("invoiceLineList.size()::"+invoiceLineList.size());
			for(int i=0;i<invoiceLineList.size();i++)
			{
				c_invoiceline_id=((Integer)invoiceLineList.get(i)).intValue();
				c_invoiceLine_id_str=c_invoiceLine_id_str+c_invoiceline_id+",";
			}
			
			if(!c_invoiceLine_id_str.equals(""))
			{
				c_invoiceLine_id_str=c_invoiceLine_id_str.substring(0, c_invoiceLine_id_str.length()-1);
			}
			System.out.println("c_invoiceLine_id_str::"+c_invoiceLine_id_str);

			
			sql="" +
				" select distinct(m_matchinv_id) from  "+ 
				" m_MatchInv  "+
				" where   "+
				" c_invoiceline_id in  ("+ c_invoiceLine_id_str+")"+
				" AND posted='Y'"+ 
				  "";
			System.out.println("match iNv Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				m_matchinv_id = rs.getInt(1);
				if(!matchinvList.contains(m_matchinv_id))
				{	
					matchinvList.add(m_matchinv_id);
				}
			}
			System.out.println("matchinvList::"+matchinvList);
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
		
		
		String c_invoice_id_str="";
		for(int i=0;i<invoiceList.size();i++)
		{
			c_invoice_id=((Integer)invoiceList.get(i)).intValue();
			c_invoice_id_str=c_invoice_id_str+c_invoice_id+",";
		}
		
		if(!c_invoice_id_str.equals(""))
		{
			c_invoice_id_str=c_invoice_id_str.substring(0, c_invoice_id_str.length()-1);
		}
		System.out.println("c_invoice_id_str::"+c_invoice_id_str);
		
		if(!c_invoice_id_str.equals(""))
		{
			qryExtn="";
			qryExtn=" and t1.C_Invoice_ID in ("+c_invoice_id_str+") ";
		}
		
		//Code to update 
		try
		{
			int count=0;
			String sqlUpdate = "" +
			" UPDATE C_InvoiceLine t1 " +
			" SET pricelist = t1.priceactual " +
			" FROM C_InvoiceLine t2 " +
			" WHERE t1.C_InvoiceLine_id = t2.C_InvoiceLine_id " + 
			" and t1.priceactual != t1.pricelist  " +
			//" and " +
			//" t1.C_InvoiceLine_ID in (100,101,102) " +
			" " +qryExtn +
			"";
			System.out.println("sqlUpdate"+sqlUpdate);
			//int n = DB.executeUpdate(sqlUpdate, get_TrxName());
			int n = DB.executeUpdate(sqlUpdate, get_TrxName());
			if(n != 1)
			{
				log.warning("not updated correctly");
			}
			else
			{
				count++;
			}
			
			System.out.println("Invcount::"+count);
		}
		catch (Exception e)
		{
			System.out.println("exp"+e.getMessage());
		}

		
		String first="";
		String last="";
		String retMsg="";
		//No Need to Repost Purchase Order
		System.out.println("inoutList::"+inoutList);
		int countInout=0;
		for(int i=0;i<inoutList.size();i++)
		{
			m_inout_id=((Integer)inoutList.get(i)).intValue();
			retMsg=repostInOut(m_inout_id);
			if(i==0)
				first="First:"+m_inout_id;
			if(i==inoutList.size()-1)
				last="Last :"+m_inout_id;
			if(retMsg==null)
				countInout++;
		}
		msg=msg+"MinOut:Reposted:"+countInout+"\n";
		if(countInout>0)
			addLog("MaterialReceive/Shipment:"+first+"\n"+last);

		
		int countInvoice=0;
		for(int i=0;i<invoiceList.size();i++)
		{
			c_invoice_id=((Integer)invoiceList.get(i)).intValue();
			retMsg=repostInvoice(c_invoice_id);
			if(i==0)
				first="First:"+c_invoice_id;
			if(i==invoiceList.size()-1)
				last="Last :"+c_invoice_id;
			if(retMsg==null)
				countInvoice++;
		}
		addLog("Invoice:"+first+"\n"+last);
		if(countInvoice>0)
			msg=msg+"InvoiceReposted:"+countInvoice;
		
		int countMatchInvoice=0;
		for(int i=0;i<matchinvList.size();i++)
		{
			m_matchinv_id=((Integer)matchinvList.get(i)).intValue();
			retMsg=repostMatchInv(m_matchinv_id);
			if(i==0)
				first="First:"+m_matchinv_id;
			if(i==invoiceList.size()-1)
				last="Last :"+m_matchinv_id;
			if(retMsg==null)
				countMatchInvoice++;
		}
		if(countMatchInvoice>0)
			addLog("MatchInvoice:"+first+"\n"+last);
		msg=msg+"MatchInvoiceReposted:"+countMatchInvoice;
		//repostOrder(1005557);
		
		return msg; 
	}	//	doIt
	
	
	private Doc_Invoice getInvoiceDoc(X_C_Invoice invoice)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_Invoice doc = (Doc_Invoice) Doc.get(ass, X_C_Invoice.Table_ID, invoice.getC_Invoice_ID(), false, invoice.get_TrxName());
		return doc;
	}
	
	/**
	 * 	repost invoice
	 */
	private String repostInvoice(int record_id)
	{
		if (record_id == 0)
				return null;
		//MInvoice invoice=new MInvoice(Env.getCtx(),record_id,null);
		MInvoice invoice=new MInvoice(Env.getCtx(),record_id,get_TrxName());
		Doc_Invoice doc = this.getInvoiceDoc(invoice);
		boolean force=false;
		boolean repost=true;
		System.out.println("Start  repost================================================================");
		String postStr=doc.post(force, repost);
		System.out.println("================================================================End  repost");
		invoice = null;
		return postStr;
	}	//	repostInvoice


	
	private Doc_InOut getInOutDoc(X_M_InOut inOut)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_InOut doc = (Doc_InOut) Doc.get(ass, X_M_InOut.Table_ID, inOut.getM_InOut_ID(), false, inOut.get_TrxName());
		return doc;
	}
	
	/**
	 * 	repost InOut
	 */
	private String repostInOut(int record_id)
	{
		if (record_id == 0)
				return null;
		MInOut inOut=new MInOut(Env.getCtx(),record_id,null);
		Doc_InOut doc = this.getInOutDoc(inOut);
		boolean force=false;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		inOut = null;
		return postStr;
	}	//	repostInOut


	private Doc_MatchInv getMatchInvDoc(X_M_MatchInv matchInv)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_MatchInv doc = (Doc_MatchInv) Doc.get(ass, X_M_MatchInv.Table_ID, matchInv.getM_MatchInv_ID(), false, matchInv.get_TrxName());
		return doc;
	}
	/**
	 * 	repost MatchInv
	 */
	private String repostMatchInv(int record_id)
	{
		if (record_id == 0)
				return null;
		MMatchInv matchInv=new MMatchInv(Env.getCtx(),record_id,null);
		Doc_MatchInv doc = this.getMatchInvDoc(matchInv);
		boolean force=false;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		matchInv = null;
		return postStr;
	}	//	repostInOut

	
	
}	//	
