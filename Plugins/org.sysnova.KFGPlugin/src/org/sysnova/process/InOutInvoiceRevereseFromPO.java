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
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.*;

import org.compiere.model.*;
import org.compiere.process.DocAction;
import org.compiere.process.InOutGenerate.SParameter;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
 
/**
 *	Process InOutInvoiceRevereseFromPO Batch	
 *	Bismillahir Rahmanir Rahim, This process is starting with the name of Allah
 *
 *  @author Masud@sysnova
 *  @version 1.0 Dated:09-Jun-2011 
 *  
 */
public class InOutInvoiceRevereseFromPO extends SvrProcess
{
	/**	Manual Selection		*/
	private boolean 	p_Selection = false;
	/** Warehouse				*/
	private int			p_M_Warehouse_ID = 0;
	/** BPartner				*/
	private int			p_C_BPartner_ID = 0;
	/** Promise Date			*/
	private Timestamp	p_DatePromised = null;
	/** Include Orders w. unconfirmed Shipments	*/
	private boolean		p_IsUnconfirmedInOut = false;
	/** DocAction				*/
	private String		p_docAction = DocAction.ACTION_Complete;
	/** Consolidate				*/
	private boolean		p_ConsolidateDocument = true;
    /** Shipment Date                       */
	private Timestamp       p_DateShipped = null;

	/** Numner of Shipments		*/
	private int			m_created = 0;
	/**	Line Number				*/
	private int			m_line = 0;
	/** Movement Date			*/
	private Timestamp	m_movementDate = null;
	/**	Last BP Location		*/
	private int			m_lastC_BPartner_Location_ID = -1;

	/** The Query sql			*/
	private String 		m_sql = null;

	
	/** Storages temp space				*/
	// ####################### Start T20 #####################
	/// change MStorage to MStorageOnHand for matching adempiere to idempiere
	
	private HashMap<SParameter,MStorageOnHand[]> m_map = new HashMap<SParameter,MStorageOnHand[]>();
	/** Last Parameter					*/
	private SParameter		m_lastPP = null;
	/** Last Storage					*/
	private MStorageOnHand[]		m_lastStorages = null;
	// ####################### END T20 #####################
	private int			p_AD_Org_ID= 0;
	private Timestamp	p_DateFrom = null;
	private Timestamp	p_DateTo = null;
	private String	p_C_Order_ID = "";
	int AD_Client_ID=0;
	private HashMap<Integer,String> map = new HashMap<Integer,String>();
	private ArrayList<Integer> order = new ArrayList();
	/**	The current Shipment	*/
	private MInOut 		m_receipt = null;
	//Trx trx = null;
	//String trxName = "RecreateICTrx";
	
	Vector<String> MR = new Vector();
	Vector<String> MRRev = new Vector();
	Vector<String> MRVO = new Vector();
	Vector<String> INRev = new Vector();
	Vector<String> INVO = new Vector();
	
	Vector<String> INVOICE = new Vector();
	MInOut mInout = null;
	MInvoice invoice = null;
	StringBuffer sb  = new StringBuffer();
	String trims = "0";
	int count = 0;
	Iterator it = null;
	
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName(); 
			if (para[i].getParameter() == null)
				;
			else if (name.equals("C_Order_ID"))
				p_C_Order_ID = (String)para[i].getParameter();
			
		}
	  //  prepare
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
	}	//	prepare

	/**
	 * 	Process InterCompanyTrx Batch
	 *	@return message
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		log.info("Selection=" + ""
				+ ", M_Warehouse_ID=" + "" 
				+ ", C_BPartner_ID=" + "" 
				+ ", Consolidate=" + ""
				+ ", IsUnconfirmed=" + ""
				+ ", Movement=" + "");

		String qryExtn="",msg = "";
		PreparedStatement pstmt = null;
				
		
		if(!p_C_Order_ID.equals(""))
		{
			qryExtn=qryExtn+" AND m.C_Order_ID in ( "+p_C_Order_ID+" )";
		}		
		
		
		        /*
		         *  Get data from table
		         */
					  	
		        m_sql = "SELECT c_order_id From t_ic_doccorrection WHERE Processed='N' Order by c_order_id ";
		        try{
					pstmt = DB.prepareStatement (m_sql,get_TrxName());
					ResultSet rs = pstmt.executeQuery ();
					while (rs.next ())		//	Order
					{
						count++;
						sb.append(rs.getInt(1)).append(",");	
						if(count == 30) 
							break;
						
					}
					if(sb.length()>0)
					  trims  = sb.substring(0, sb.length()-1);
					System.out.println("MM=========================="+trims);
					rs.close ();
					pstmt.close ();
					pstmt = null;	
				}
				catch (Exception e)	{
					log.log(Level.SEVERE, m_sql, e);
				}
				try{
					if (pstmt != null)
						pstmt.close ();
					pstmt = null;
				}
				catch (Exception e){
					pstmt = null;
				} 
		 
		 /*
		  *  MR Void/Reverse Start......
		  */							
						m_sql = "SELECT DISTINCT M_InOut_ID,Docstatus FROM "+ 
					     "M_InOut m  "+
					     "WHERE "+
					     "m.c_order_id in "+
					     "( "+
					     trims +
					     ") "+
					     qryExtn+
					     "";
								try{
									pstmt = DB.prepareStatement (m_sql,get_TrxName());
									ResultSet rs = pstmt.executeQuery ();
									while (rs.next ())		//	Order
									{
										map.put(rs.getInt(1), rs.getString(2));			 	
									}
									rs.close ();
									pstmt.close ();
									pstmt = null;	
								}
								catch (Exception e)	{
									log.log(Level.SEVERE, m_sql, e);
								}
								try{
									if (pstmt != null)
										pstmt.close ();
									pstmt = null;
								}
								catch (Exception e){
									pstmt = null;
								} 
								
								Set entries = map.entrySet();
								it = entries.iterator();
								while (it.hasNext()) 
							    {
									 Map.Entry entry = (Map.Entry) it.next();				 			
								     int M_InOut_ID=(Integer)entry.getKey();
								     String DocStatus=(String)entry.getValue();
								     if(DocStatus.contains("CO") ||DocStatus.contains("CL"))
								       reverseShipment(M_InOut_ID);
								     if(DocStatus.contains("DR") || DocStatus.contains("IN") || DocStatus.contains("IP")) 
								    	voidShipment(M_InOut_ID); 								       
							    }
								
								if(map.size()>0)
									 map.clear();
								it = null;
								
								/*
								 *  Invoice Reverse/Void start...........
								 */
								
								m_sql = "SELECT DISTINCT C_Invoice_ID,Docstatus FROM "+ 
							     "C_Invoice m  "+
							     "WHERE "+
							     "m.c_order_id in "+
							     "( "+
							     trims +
							     ") "+
							     qryExtn+
							     "";
										
										try{
											pstmt = DB.prepareStatement (m_sql,get_TrxName());
											ResultSet rs = pstmt.executeQuery ();
											while (rs.next ())		//	Order
											{
												map.put(rs.getInt(1), rs.getString(2));			 	
											}
											rs.close ();
											pstmt.close ();
											pstmt = null;	
										}
										catch (Exception e)	{
											log.log(Level.SEVERE, m_sql, e);  
										}
										try{
											if (pstmt != null)
												pstmt.close ();  
											pstmt = null;
										}
										catch (Exception e){
											pstmt = null;
										} 
										
										entries = map.entrySet();
										it = entries.iterator(); 
										
										while (it.hasNext()) 
									    {
											 Map.Entry entry = (Map.Entry) it.next();				 			
										     int C_Invoice_ID=(Integer)entry.getKey();
										     String DocStatus=(String)entry.getValue();
										     if(DocStatus.contains("CO") ||DocStatus.contains("CL"))
										       reverseInvoice(C_Invoice_ID);
										     if(DocStatus.contains("DR") || DocStatus.contains("IN") || DocStatus.contains("IP")) 
										    	voidInvoice(C_Invoice_ID); 
										       
									    }					
								
								
								
								// Update Table , set Processed = 'Y'
								
								StringTokenizer token = new StringTokenizer(sb.toString(),",");
								while(token.hasMoreTokens())
								{
									//System.out.println("First==="+token.nextToken());
									m_sql = "UPDATE t_ic_doccorrection set processed='Y' WHERE C_Order_ID = "+token.nextToken();
									int no = DB.executeUpdate(m_sql,get_TrxName());
									
								}					
						
						//	System.gc();
						map = null;   
						it = null;  	
	   		  	
						
						
		/////////////////////////////////////////////////////////////////////////////////////////////////////
//	
	    msg = "MR Reversed: "+MRRev.size()+
	          "<BR><BR>"+"MR Voided:"+MRVO.size()+  
	          "<BR><BR><BR><BR>"+"Invoice(Vendor) Reversed:"+INRev.size()+
	          "<BR><BR>"+"Invoice(Vendor) Voided:"+INVO.size();		
		return msg;
	}	//	InOutCreateInvoice
	
	
	private void voidInvoice(int C_Invoice_ID) {
		// TODO Auto-generated method stub
		if (C_Invoice_ID == 0)
			return;
		try{		
			invoice = new MInvoice (Env.getCtx(), C_Invoice_ID, get_TrxName());
			String p_DocAction=invoice.DOCACTION_Void;
			invoice.setDocAction(p_DocAction);
			invoice.processIt(p_DocAction);
			invoice.save();
			if(invoice.getDocStatus().equals(invoice.DOCSTATUS_Voided))
			{
				INVO.add(invoice.getDocumentNo());
			}
		}catch(Exception e){
			
		 }
		
		invoice = null;
		
	}

	private void reverseInvoice(int C_Invoice_ID) {
		// TODO Auto-generated method stub
		if (C_Invoice_ID == 0)
			return;
		try{		
			invoice = new MInvoice (Env.getCtx(), C_Invoice_ID, get_TrxName());
			String p_DocAction=invoice.DOCACTION_Reverse_Correct;
			invoice.setDocAction(p_DocAction);
			invoice.processIt(p_DocAction);
			invoice.save();
			if(invoice.getDocStatus().equals(invoice.DOCSTATUS_Reversed))
			{
				INRev.add(invoice.getDocumentNo());
			}
		}catch(Exception e){
			
		 }
		
		mInout = null;
		
	}

	private void voidShipment(int M_InOut_ID) {
		// TODO Auto-generated method stub
		if (M_InOut_ID == 0)
			return;
		try{		
			mInout = new MInOut (Env.getCtx(), M_InOut_ID, get_TrxName());
			String p_DocAction=mInout.DOCACTION_Void;
			mInout.setDocAction(p_DocAction);
			mInout.processIt(p_DocAction);
			mInout.save();
			if(mInout.getDocStatus().equals(mInout.DOCSTATUS_Voided))
			{
				MRVO.add(mInout.getDocumentNo());
			}
		}catch(Exception e){
			
		 }
		
		mInout = null;
		
	}

	/** 
	 * 	Reverse Receipts 
	 * 	@param pstmt Purchase Order ID
	 *	@return info
	 */
	private void reverseShipment(int M_InOut_ID) {
		// TODO Auto-generated method stub

		
		if (M_InOut_ID == 0)
			return;
		try{		
			mInout = new MInOut (Env.getCtx(), M_InOut_ID, get_TrxName());
			String p_DocAction=mInout.DOCACTION_Reverse_Correct;
			mInout.setDocAction(p_DocAction);
			mInout.processIt(p_DocAction);
			mInout.save();
			if(mInout.getDocStatus().equals(mInout.DOCSTATUS_Reversed))
			{
				MRRev.add(mInout.getDocumentNo());
			}
		}catch(Exception e){
			
		 }
		
		mInout = null;
	}	
	
	
}	//	InOutCreateInvoice