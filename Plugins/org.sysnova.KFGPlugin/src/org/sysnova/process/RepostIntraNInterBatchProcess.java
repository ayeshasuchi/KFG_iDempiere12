/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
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
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_AllocationHdr;
import org.compiere.acct.Doc_Cash;
import org.compiere.acct.Doc_Invoice;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MCash;
import org.compiere.model.MInvoice;
import org.compiere.model.PO;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
/*
 *  @author Masud@Sysnova
 *  @date 10 Jan 11
 *  @version 1.0
 */
import org.compiere.util.Env;

public class RepostIntraNInterBatchProcess extends SvrProcess {


	private boolean boolParam;
	private Date dateParam;
	private String rangeFrom;
	private String rangeTo;
	private int intParam;
	private BigDecimal bigDecParam;
	private PO record;
	
	private int p_AD_Org_ID; 
	private int p_AD_Table_ID;
	private Timestamp p_DateFrom;
	private Timestamp p_DateTo;
	private PreparedStatement pstmt;
	private java.sql.ResultSet rs;
	private ArrayList<Integer> list = new ArrayList<Integer>();
	private int countCash ;
	private int countAllocation;
	private int countInvocie;
	private String msg = "Nothing Found!";
	
	/**
	 * The prepare function is called first and is used to load parameters
	 * which are passed to the process by the framework. Parameters to be
	 * passed are configured in Report & Process -> Parameter.
	 * 
	 */
	@Override
	protected void prepare() 
	{ 
		// Each Report & Process parameter name is set by the field DB Column Name
		for ( ProcessInfoParameter para : getParameter())
		{
			if (para.getParameterName().equals("AD_Org_ID"))
				p_AD_Org_ID = para.getParameterAsInt();
			else if (para.getParameterName().equals("AD_Table_ID"))
				p_AD_Table_ID = para.getParameterAsInt();
			else if (para.getParameterName().equals("dd1"))
				p_DateFrom = (Timestamp)para.getParameter();
			else if (para.getParameterName().equals("dd2")) 
				p_DateTo = (Timestamp)para.getParameter();			
			else 
				log.info("Parameter not found " + para.getParameterName());
		}

		// you can also retrieve the id of the current record for processes called from a window
		int recordId = getRecord_ID();
	}
	
	/**
	 * The doIt method is where your process does its work
	 */
	@Override
	protected String doIt() throws Exception 
	{
     
       prepareDocToRepost ();
       this.commit();
       
       if (list.size() > 0)
       {
    	   repostStart();
       }
		
       list.clear(); 
       list = null;
	   return msg;
	}

	/*
	 * Repost only for:
	 * InterCompany and InTRACompany
	 * 980,985,12800 and 21800 
	 */
	private void prepareDocToRepost() 
	{
	  	String sql = "";
	  	sql =  " SELECT DISTINCT f.record_id "
	  		  +" FROM FACT_ACCT f "
	  		  +" WHERE "
	  		  +" f.ad_org_id = '"+p_AD_Org_ID+"' "
	  		  +" AND f.ad_table_id = '"+p_AD_Table_ID+"' "
	  		  +" AND f.dateacct between  '"+p_DateFrom+"' and '"+p_DateTo+"' "
	  		  +" AND account_id in (1000039,1000015,1000382,1000383) "
	  		  +" order by 1"; 
	  	pstmt = DB.prepareStatement(sql, get_TrxName());
	  	try 
	  	{
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				list.add(rs.getInt(1));
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
	  	
		
		
	}
	

	private void repostStart() 
	{
		switch(p_AD_Table_ID)
		{
			case 407 : // C_CASH (CASH JOURNAL)
			{
				for(Integer ID: list)
				{
					System.out.println("Reposting Cash.... "+ID);
					repostCashJournal(ID);
					countCash++;
				}
				msg +=" Cash Reposted: "+countCash+"<BR>";
				break;
			}
			case 735 : //C_AllocationHdr (Allocation)
			{
				for(Integer ID: list)
				{
					
					System.out.print("Reposting Allocation.... : "+ID);   
					repostAllocation(ID);
					countAllocation++;
				} 
				msg +=" Allocation Reposted: "+countAllocation+"<BR>";
				break;
			}
			
			case 318 : //C_Invoice (Invoice)
			{
				for(Integer ID: list)
				{
					
					System.out.print("Reposting Invoice.... : "+ID);   
					repostInvoice(ID);
					countInvocie++;  
				} 
				msg +=" Invoice Reposted: "+countInvocie+"<BR>";
				break;
			}
			
			
			
			default:
			{
				msg +=" Nothing Found!"+"<BR>";  
				break; 
			}
		
		}
		
	}
	
	private String  repostInvoice(int Record_ID) {
		
		if (Record_ID == 0)
			return null;
		MInvoice inv = new MInvoice(getCtx(), Record_ID, null);
		Doc_Invoice doc = this.getInvoiceDoc(inv);
		 
		boolean force = false;
		boolean repost = true;
		String postStr = doc.post(force, repost);
		inv = null;
		doc = null;
		 
		return postStr;
		
	}

	private String repostAllocation(int Record_ID) {
		
		if (Record_ID == 0)
			return null;
		MAllocationHdr alloc = new MAllocationHdr(getCtx(), Record_ID, null);
		Doc_AllocationHdr doc = this.getAllocationDoc(alloc);
		
		boolean force = false;
		boolean repost = true;
		String postStr = doc.post(force, repost);
		alloc = null;
		doc = null;
		
		return postStr;
		
	}

	/**
	 * 	repost CashJournal
	 */
	private String repostCashJournal(int Record_ID)
	{
		if (Record_ID == 0)
				return null;
		MCash cash = new MCash(getCtx(), Record_ID, null);
		Doc_Cash doc = this.getCashDoc(cash);
		
		boolean force=false;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		cash = null;
		doc = null;
		return postStr;
	}	
	
	private Doc_Cash getCashDoc(MCash cash)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_Cash doc = (Doc_Cash) Doc.get(ass, MCash.Table_ID, cash.getC_Cash_ID(), false, cash.get_TrxName());
		return doc;
	}
	private Doc_AllocationHdr getAllocationDoc(MAllocationHdr alloc)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_AllocationHdr doc = (Doc_AllocationHdr) Doc.get(ass, MAllocationHdr.Table_ID, alloc.getC_AllocationHdr_ID(), false, alloc.get_TrxName());
		return doc; 
	}
	private Doc_Invoice getInvoiceDoc(MInvoice inv)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_Invoice doc = (Doc_Invoice) Doc.get(ass, MInvoice.Table_ID, inv.getC_Invoice_ID(), false, inv.get_TrxName());
		return doc; 
	}

}