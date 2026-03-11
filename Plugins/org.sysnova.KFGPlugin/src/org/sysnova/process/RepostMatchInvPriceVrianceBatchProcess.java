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
public class RepostMatchInvPriceVrianceBatchProcess extends SvrProcess
{
	private int			m_AD_Org_ID= 0;
	private Timestamp	p_InvoiceDateFrom = null;
	private Timestamp	p_InvoiceDateTo = null;
	private Timestamp	p_CreatedDateFrom = null;
	private Timestamp	p_CreatedDateTo = null;
	private Timestamp	p_AcctDateFrom = null;
	private Timestamp	p_AcctDateTo = null;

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
			else if (name.equals("InvoiceDateFrom"))
				p_InvoiceDateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("InvoiceDateTo"))
				p_InvoiceDateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("CreatedDateFrom"))
				p_CreatedDateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("CreatedDateTo"))
				p_CreatedDateTo = (Timestamp)para[i].getParameter();
			else if (name.equals("AcctDateFrom"))
				p_AcctDateFrom = (Timestamp)para[i].getParameter();
			else if (name.equals("AcctDateTo"))
				p_AcctDateTo = (Timestamp)para[i].getParameter();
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
		
		ArrayList inoutList=new ArrayList();
		ArrayList invoiceList=new ArrayList();
		ArrayList matchinvList=new ArrayList();
		
		
		int m_inout_id=0;
		int c_invoice_id=0;
		int m_matchinv_id=0;
		
		String sql="";
		String qryExtn="";
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		try
		{
			if(m_AD_Org_ID>0)
			{
				qryExtn=qryExtn+" AND e.AD_Org_ID="+m_AD_Org_ID;
			}
			if(p_InvoiceDateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(e.dateinvoiced)>="+DB.TO_DATE(p_InvoiceDateFrom);
			}
			if(p_InvoiceDateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(e.dateinvoiced)<="+DB.TO_DATE(p_InvoiceDateTo);
			}
			if(p_AcctDateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(a.dateacct)>="+DB.TO_DATE(p_AcctDateFrom);
			}
			if(p_AcctDateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(a.dateacct)<="+DB.TO_DATE(p_AcctDateTo);
			}
			if(p_CreatedDateFrom !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(e.Created)>="+DB.TO_DATE(p_CreatedDateFrom);
			}
			if(p_CreatedDateTo !=null)
			{
				qryExtn=qryExtn+" AND TRUNC(e.Created)<="+DB.TO_DATE(p_CreatedDateTo);
			}
			if(!invoiceIdStr.equals("") && invoiceIdStr.endsWith(","))
			{
				invoiceIdStr=invoiceIdStr.substring(0, invoiceIdStr.length()-1);
			}
			if(!invoiceIdStr.equals(""))
			{
				qryExtn=qryExtn+" AND e.C_Invoice_ID in ("+invoiceIdStr+")";
			}
			//Code to select the invoices
			sql=""+
			" select  record_id,ad_table_id,c.c_invoice_id,d.m_inout_id  "+
			" from   "+
			" Fact_Acct a  "+
			" join m_matchinv b on (a.record_id=b.m_matchinv_id)  "+
			" join c_invoiceline c on (b.c_invoiceline_id=c.c_invoiceline_id)  "+
			" join m_inoutline d on (b.m_inoutline_id=d.m_inoutline_id)  "+
			" join c_invoice e on (c.c_invoice_id=e.c_invoice_id)  "+
			" join m_inout f on (f.m_inout_id=d.m_inout_id)  "+
			" where  "+
			" a.ad_table_id=472 and a.account_id=1000053  "+ 
			" and e.docstatus='CO'  "+
			" and e.posted='Y'  "+
			" and f.docstatus='CO'  "+
			" and f.posted='Y'  "+
			" " +qryExtn +
			"";

			System.out.println("Sql="+sql);
			pstmt = DB.prepareStatement (sql, get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				m_inout_id = rs.getInt(4);
				c_invoice_id = rs.getInt(3);
				m_matchinv_id = rs.getInt(1);
				
				if(!inoutList.contains(m_inout_id))
				{	
					inoutList.add(m_inout_id);
				}
				if(!invoiceList.contains(c_invoice_id))
				{	
					invoiceList.add(c_invoice_id);
				}  
				if(!matchinvList.contains(m_matchinv_id))
				{	
					matchinvList.add(m_matchinv_id);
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
		
		String first="";
		String last="";
		String retMsg="";
		
		System.out.println("inoutList::"+inoutList);		
		System.out.println("invoiceList::"+invoiceList);
		System.out.println("matchinvList::"+matchinvList);
		
		//No Need to Repost Purchase Order
		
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
		System.out.println("Start  Invoice repost================================================================");
		String postStr=doc.post(force, repost);
		System.out.println("================================================================End  Invoice repost");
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
