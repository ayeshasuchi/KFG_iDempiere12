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
package org.compiere.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Allocation;
import org.compiere.acct.Doc_Cash;
import org.compiere.acct.Doc_InOut;
import org.compiere.acct.Doc_Invoice;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MCash;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.PO;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Trx;
/*
 *  @author Masud@Sysnova
 *  @date 09 Apr 12
 *  @version 1.0
 */
import org.compiere.util.Env;

public class RepostReverseSpecialDocuments extends SvrProcess 
{


	private boolean boolParam;
	private Date dateParam;
	private String rangeFrom;
	private String rangeTo;
	private int intParam;
	private BigDecimal bigDecParam;
	private PO record;
	private String m_trxName1;
	
	private int p_AD_Org_ID; 
	private int p_AD_Table_ID=319;
	private int p_Record_ID;
	private Timestamp p_DateFrom;
	private Timestamp p_DateTo;
	private PreparedStatement pstmt;
	private java.sql.ResultSet rs;
	private ArrayList<Integer> list = new ArrayList<Integer>();
	private int countMR ;
	private int countAllocation;
	private int countInvocie;
	private String msg = "";
	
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
			/*if (para.getParameterName().equals("AD_Org_ID"))
				p_AD_Org_ID = para.getParameterAsInt();*/
			//if (para.getParameterName().equals("AD_Table_ID"))
				//p_AD_Table_ID = para.getParameterAsInt();
			/*else if (para.getParameterName().equals("dd1"))
				p_DateFrom = (Timestamp)para.getParameter();
			else if (para.getParameterName().equals("dd2")) 
				p_DateTo = (Timestamp)para.getParameter();	*/
			if (para.getParameterName().equals("Record_ID"))
				p_Record_ID = para.getParameterAsInt();  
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
       else{
    	   msg +=" Nothing Found!"+"<BR>";      
       }
		
       list.clear(); 
       list = null;
	   return msg;
	}

	/*
	 * Repost only for:
	 * MR_Invoice
	 * 319(M_InOut), 318(C_Invoice)
	 */
	private void prepareDocToRepost() 
	{
	  	String sql = "";
	  	sql =  " SELECT DISTINCT f.record_id "
	  		  +" FROM FACT_ACCT f "
	  		  +" WHERE "
	  		 // +" f.ad_org_id = '"+p_AD_Org_ID+"' "
	  		  +" f.ad_table_id = '"+p_AD_Table_ID+"' "
	  		//  +" AND f.dateacct between  '"+p_DateFrom+"' and '"+p_DateTo+"' "
	  		  +" AND (f.record_id = "+p_Record_ID +"or "+p_Record_ID+" =0 )"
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
		//======================== Added by Shusmita ======================================
		
		Trx trx9=null;
		try 
		{
			String trxName9="repostSpecialDocumentReverse";
			trx9 = Trx.get(Trx.createTrxName(trxName9), true);
	      	trx9.start();
	      	if(trx9.isActive()) 
		    {  
		      	set_TrxName1(trx9.getTrxName());	
		      	
		      	switch(p_AD_Table_ID)
				{
					case 319 : // M_InOut (MATERIAL RECEIPT)
					{
						String msg1="";
						for(Integer ID: list)
						{
							System.out.println("Reposting Material Receipt.... "+ID);
							msg1 = repostMaterialReceipt(ID);
							//===========Changed on 18-09-14 by shusmita======
							
							if(msg1 == null || !msg.equals("")){
								if(msg1 == null){
									countMR++;
								}
							}
						}  
						//msg +=" Material Receipt Reposted: "+countMR+"<BR>";
						if(countMR > 0)
							msg =msg +" Material Receipt Reposted: "+countMR+"<BR>";
						else
							msg=msg+" "+msg1;
						break;
					}
								
					case 318 : //C_Invoice (Invoice)
					{
						for(Integer ID: list)
						{
							
							System.out.print("Reposting Invoice.... : "+ID);   
							String msg = repostInvoice(ID);
							if(msg==null || !msg.equals(""))
								countInvocie++;  
						}  
						msg +=" Invoice Reposted: "+countInvocie+"<BR>"; 
						break;
					}
					
					
					
					default: 
					{  
						//msg +=" Nothing Found!"+"<BR>";       
						break;  
					}
				
				}

				trx9.commit(true);
		    }
		} catch (SQLException e) 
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
		
		
	}
	
	private String  repostInvoice(int Record_ID) 
	{ 
		
		if (Record_ID == 0)
			return null;
		MInvoice inv = new MInvoice(getCtx(), Record_ID, null);
		if(!inv.getDocStatus().equals("RE"))
			  return "";
		
		MInvoiceLine[] invlines = inv.getLines();
		BigDecimal qty  = Env.ZERO;  
		
		for(MInvoiceLine l : invlines)
		{   
			qty = qty.add(l.getQtyInvoiced());
		}   
		// Checking Negative values (-ve)	 Mandatory!	
		if(qty.compareTo(Env.ZERO) == 0 || qty.compareTo(Env.ZERO) == 1)
		  return "";
				
		Doc_Invoice doc = this.getInvoiceDoc(inv); 
		 
		boolean force = false;
		boolean repost = true;
		String postStr = doc.post(force, repost);
		inv = null; 
		doc = null; 
		invlines = null;  
		 
		return postStr;
		
	}

	
	/**
	 * 	repost Material Receipt
	 */
	private String repostMaterialReceipt(int Record_ID)
	{
		if (Record_ID == 0) 
				return null;
		MInOut mOut = new MInOut(getCtx(), Record_ID, get_TrxName1()); 
		if(!mOut.getDocStatus().equals("RE") || mOut.isSOTrx()) 
		  return "";	 			
		MInOutLine[] Outlines = mOut.getLines(); 
		BigDecimal qty  = Env.ZERO;  
		
		for(MInOutLine l : Outlines)
		{
			qty = qty.add(l.getMovementQty());
		} 
		// Checking Negative values (-ve)	 Mandatory!	
		if(qty.compareTo(Env.ZERO) == 0 || qty.compareTo(Env.ZERO) == 1)
		  return "";
		
		
		Doc_InOut doc = this.getInOutDoc(mOut);
		
		boolean force=false;
		boolean repost=true;
		String postStr=doc.post(force, repost);
		mOut = null; 
		Outlines = null;
		doc = null;
		return postStr;
	}	
	
	private Doc_InOut getInOutDoc(MInOut mOut)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_InOut doc = (Doc_InOut) Doc.get(ass, MInOut.Table_ID, mOut.getM_InOut_ID(), false, mOut.get_TrxName());
		return doc;
	}

	private Doc_Invoice getInvoiceDoc(MInvoice inv)
	{
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		Doc_Invoice doc = (Doc_Invoice) Doc.get(ass, MInvoice.Table_ID, inv.getC_Invoice_ID(), false, inv.get_TrxName());
		return doc; 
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

}