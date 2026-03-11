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
 *	Process InOutInvoiceCreateFromPO Batch	
 *	Bismillahir Rahmanir Rahim, This process is starting with the name of Allah
 *
 *  @author Masud@sysnova
 *  @version 1.0 Dated:09-Jun-2011 
 *  
 */
public class InOutInvoiceCreateFromPO extends SvrProcess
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
//	private HashMap<SParameter,MStorage[]> m_map = new HashMap<SParameter,MStorage[]>();
	private HashMap<SParameter,MStorageOnHand[]> m_map = new HashMap<SParameter,MStorageOnHand[]>();
	/** Last Parameter					*/
	private SParameter		m_lastPP = null;
	/** Last Storage					*/
//	private MStorage[]		m_lastStorages = null;
	private MStorageOnHand[]		m_lastStorages = null;
	// ####################### END T20 #####################
	private int			p_AD_Org_ID= 0;
	private Timestamp	p_DateFrom = null;
	private Timestamp	p_DateTo = null;
	private String	p_C_Order_ID = "";
	int AD_Client_ID=0;
	private HashMap<Integer,Integer> map = new HashMap<Integer,Integer>();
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
			qryExtn=qryExtn+" AND c.C_Order_ID in ( "+p_C_Order_ID+" )";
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
		 * Create a MR FROM Order,Then create a Invoice(Vendor) from This MR
		 * 
		 */
		m_sql = "SELECT C_Order_ID,M_InOut_ID FROM "+ 
			     "t_ic_doccorrection as c " + 
			     "where " +
			     "c.c_order_id in " +
			     "( "+
			     trims +
			     ") "+
			     qryExtn +
			     "";
		
				
				try{
					pstmt = DB.prepareStatement (m_sql,get_TrxName());
					ResultSet rs = pstmt.executeQuery ();
					while (rs.next ())		//	Order
					{
						map.put(rs.getInt(1), rs.getInt(2));			 	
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
				Iterator it = entries.iterator();
				while (it.hasNext()) 
			    {					
					 Map.Entry entry = (Map.Entry) it.next();				 			
				     int C_Order_ID=(Integer)entry.getKey();
				     int M_InOut_ID=(Integer)entry.getValue();
				     generateShipment(C_Order_ID ,M_InOut_ID); 
				       
			    }
				if(map.size()>0)
				  map.clear();
				it = null;
				
				// Update Table , set Processed = 'Y'
				
				StringTokenizer token = new StringTokenizer(sb.toString(),",");
				while(token.hasMoreTokens())
				{
					//System.out.println("First==="+token.nextToken());
					m_sql = "UPDATE t_ic_doccorrection set processed='Y' WHERE C_Order_ID = "+token.nextToken();
					int no = DB.executeUpdate(m_sql,get_TrxName());
					
				}
				
				
				
			  	//System.gc();				  	
			  							
		/////////////////////////////////////////////////////////////////////////////////////////////////////
//	
	    msg = "MR Created: "+MR.size()+
	          "<BR><BR><BR><BR>"+"Invoice(Vendor) Created:"+INVOICE.size()+
	          "";		
		return msg;
	}	//	InOutCreateInvoice
	
	
	/** 
	 * 	Generate Invoice(vendor) From Receipt
	 * 	@param  MInOut mout
	 *	@return info
	 */

	private void generateInvoice(int M_InOut_ID) {
		// TODO Auto-generated method stub
		
		/*
		 *  Complete a Transaction for A Document
		 */
		
		try
		{
		    MInOut receipt = new MInOut (getCtx(), M_InOut_ID, this.get_TrxName());
		    if (receipt.get_ID() == 0)
				throw new IllegalArgumentException("Receipt not found");
			if (!MInOut.DOCSTATUS_Completed.equals(receipt.getDocStatus()))
				throw new IllegalArgumentException("Receipt not completed");
			
			MInvoice invoice = new MInvoice (receipt, receipt.getMovementDate());
			if (!invoice.save())
				throw new IllegalArgumentException("Cannot save Invoice");
			MInOutLine[] shipLines = receipt.getLines(false);		
			
			for (int i = 0; i < shipLines.length; i++)
			{
				MInOutLine sLine = shipLines[i];
				MInvoiceLine line = new MInvoiceLine(invoice);
				line.setShipLine(sLine);
				if (sLine.sameOrderLineUOM())
					line.setQtyEntered(sLine.getQtyEntered());
				else
					line.setQtyEntered(sLine.getMovementQty());
				line.setQtyInvoiced(sLine.getMovementQty());
				if (!line.save())
					throw new IllegalArgumentException("Cannot save Invoice Line");
			}
			
			completeInvoice(invoice);	
			
			//Make Object reference to null			
			receipt = null;
			invoice = null;
			
		}catch(Exception e){
			
		 }

	}

	/**************************************************************************
	 * 	Create Receipt Line
	 *	@param Order order
	 *	@param orderLine line
	 *	@param qty qty	
	 */
	private void createReceiptLine(MOrder order, MOrderLine ol, int M_Warehouse_ID,int M_Locator_ID,int M_AttributeSetInstance_ID) {
		// TODO Auto-generated method stub
		
//		Create New Receipt From Order
		if (m_receipt == null)
		{			
			m_receipt = new MInOut (order, 0, order.getDateOrdered());
			m_receipt.setM_Warehouse_ID(M_Warehouse_ID);	//	sets Org too
			if (order.getC_BPartner_ID() != ol.getC_BPartner_ID())
				m_receipt.setC_BPartner_ID(ol.getC_BPartner_ID());
			if (order.getC_BPartner_Location_ID() != ol.getC_BPartner_Location_ID())
				m_receipt.setC_BPartner_Location_ID(ol.getC_BPartner_Location_ID());
			//m_receipt.setMovementType(order.isSOTrx() ? X_M_InOut.MOVEMENTTYPE_CustomerShipment : X_M_InOut.MOVEMENTTYPE_VendorReceipts);
			m_receipt.setC_DocType_ID(1000014); // MM Receipt
			if (!m_receipt.save())
				throw new IllegalStateException("Could not create Receipt");		
		}
		
		MInOutLine line = new MInOutLine (m_receipt);
		line.setOrderLine(ol, 0, Env.ZERO);
		if(order.getRef_Order_ID()>0)
		{
			if(M_AttributeSetInstance_ID>0)
			   line.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
			else
			{
			  	MOrderLine mrefl = new MOrderLine(getCtx(),ol.getRef_OrderLine_ID (),this.get_TrxName());
			  	line.setM_AttributeSetInstance_ID(mrefl.getM_AttributeSetInstance_ID());			  	
			}   
		}
		if(M_Locator_ID>0)
			line.setM_Locator_ID(M_Locator_ID);	
		line.setQtyEntered(ol.getQtyOrdered());
		line.setMovementQty(ol.getQtyOrdered());
		line.setQty(ol.getQtyOrdered()); 
		
		line.setLine(m_line + ol.getLine());
		if (!line.save())
			throw new IllegalStateException("Could not create Receipt Line");
		log.fine(line.toString());
		return;
		
		
		//		//
		//		if(line.getM_Product_ID()>0)
		//		{	mp = new MProduct(this.getCtx(),line.getM_Product_ID(),trx.getTrxName());
		//			if(mp.isASIMandatory(order.isSOTrx()))
		//			{
		//			 MAttributeSetInstance asi =  new MAttributeSetInstance(getCtx(), 0, trx.getTrxName());
		//			 asi.setM_AttributeSet_ID(mp.getM_AttributeSet_ID());
		//				if (!asi.save())
		//				{
		//					throw new IllegalStateException("Error try create ASI");
		//				}	
		//			 if(asi!=null)
		//			 {
		//				 line.setM_AttributeSetInstance_ID(asi.getM_AttributeSetInstance_ID()); 
		//			 }
		//			}
		//			
		//		}		
		//return;
		
	}

	/** 
	 * 	Generate Receipts From Order
	 * 	@param pstmt Order,MInOut Query
	 *	@return info
	 */
	private String generateShipment (int C_Order_ID, int M_InOut_ID)
	{
		
		try
		{
			
		MOrder order = new MOrder (getCtx(), C_Order_ID, this.get_TrxName());
		MOrderLine[] orderLines = order.getLines();
		
		if(M_InOut_ID>0)
		{	
			MInOut mout = new MInOut (getCtx(), M_InOut_ID,this.get_TrxName());		
			MInOutLine[] inoutLines = mout.getLines(false);
			
			for (int i = 0; i < orderLines.length; i++)
			{
				MOrderLine oL = orderLines[i]; 
				MInOutLine inoutLine = inoutLines[i];
			    createReceiptLine(order, oL, mout.getM_Warehouse_ID(),inoutLine.getM_Locator_ID(),inoutLine.getM_AttributeSetInstance_ID());	
				  	
			}
		}
		else{
			
			for (int i = 0; i < orderLines.length; i++)
			{
				MOrderLine oL = orderLines[i]; 
				 createReceiptLine(order, oL);	
			}
			
		}
		
		completeReceipt(m_receipt);	
		
		if(m_receipt!=null)
		{	
			if(m_receipt.getDocStatus().equals(m_receipt.DOCSTATUS_Completed))
			 {
				generateInvoice(m_receipt.getM_InOut_ID());
			 }
		}	
		
		//Make Object reference to null
		invoice = null;
		order = null;
		m_receipt = null;
		}catch(Exception e){
			
		 }		
		
		return "@Created@ = " + m_created;
	}
	
	private void createReceiptLine(MOrder order, MOrderLine ol) {
		// TODO Auto-generated method stub
//		Create New Receipt From Order
	
		if (m_receipt == null)
		{			
			m_receipt = new MInOut (order, 0, order.getDateOrdered());
			m_receipt.setM_Warehouse_ID(order.getM_Warehouse_ID());	//	sets Org too
			if (order.getC_BPartner_ID() != ol.getC_BPartner_ID())
				m_receipt.setC_BPartner_ID(ol.getC_BPartner_ID());
			if (order.getC_BPartner_Location_ID() != ol.getC_BPartner_Location_ID())
				m_receipt.setC_BPartner_Location_ID(ol.getC_BPartner_Location_ID());
			//m_receipt.setMovementType(order.isSOTrx() ? X_M_InOut.MOVEMENTTYPE_CustomerShipment : X_M_InOut.MOVEMENTTYPE_VendorReceipts);
			m_receipt.setC_DocType_ID(1000014); // MM Receipt
			if (!m_receipt.save())
				throw new IllegalStateException("Could not create Receipt");		
		}
		
		MInOutLine line = new MInOutLine (m_receipt);
		line.setOrderLine(ol, 0, Env.ZERO);
		if(order.getRef_Order_ID()>0)
		{			
			  	MOrderLine mrefl = new MOrderLine(getCtx(),ol.getRef_OrderLine_ID(),this.get_TrxName());
			  	line.setM_AttributeSetInstance_ID(mrefl.getM_AttributeSetInstance_ID());			  	
			   
		}
		
		line.setQtyEntered(ol.getQtyOrdered());
		line.setMovementQty(ol.getQtyOrdered());
		line.setQty(ol.getQtyOrdered()); 
		line.setLine(m_line + ol.getLine());
		
		if (!line.save())
			throw new IllegalStateException("Could not create Receipt Line");
		log.fine(line.toString());
		return;
		
	}

	
	/**
	 * 	Complete Shipment
	 */
	private void completeReceipt(MInOut mout)
	{
		if (m_receipt != null)
		{
			//	Fails if there is a confirmation
			if (!m_receipt.processIt(p_docAction))
				log.warning("Failed: " + m_receipt);
			m_receipt.save();
			//
			addLog(m_receipt.getM_InOut_ID(), m_receipt.getMovementDate(), null, m_receipt.getDocumentNo());
			m_created++;		
			
		}
		if(m_receipt!=null)
		 MR.add(m_receipt.getDocumentNo());
		
		
	}
	
	/**
	 * 	Complete Invoice
	 */
	private void completeInvoice(MInvoice m_invoice)
	{
		if (m_invoice != null)
		{
			if (!m_invoice.processIt(p_docAction))
				log.warning("completeInvoice - failed: " + m_invoice);
			m_invoice.save();
			//
			addLog(m_invoice.getC_Invoice_ID(), m_invoice.getDateInvoiced(), null, m_invoice.getDocumentNo());
			m_created++;
		}	
		if(m_invoice != null)
		 INVOICE.add(m_invoice.getDocumentNo());
		
	}	//	completeInvoice
	
}	//	InOutCreateInvoice