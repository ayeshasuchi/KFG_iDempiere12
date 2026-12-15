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
package org.compiere.model;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.base.Core;
import org.adempiere.base.CreditStatus;
import org.adempiere.base.ICreditManager;
import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.BackDateTrxNotAllowedException;
import org.adempiere.exceptions.DBException;
import org.adempiere.exceptions.NegativeInventoryDisallowedException;
import org.adempiere.exceptions.PeriodClosedException;
import org.adempiere.util.IReservationTracer;
import org.adempiere.util.IReservationTracerFactory;
import org.adempiere.util.ShippingUtil;
import org.compiere.acct.Doc;
import org.compiere.print.MPrintFormat;
import org.compiere.print.ReportEngine;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.process.IDocsPostProcess;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ServerProcessCtl;
import org.compiere.report.MReportTree;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.TimeUtil;
import org.compiere.util.Trx;
import org.compiere.util.TrxEventListener;
import org.compiere.util.Util;
import org.compiere.wf.MWFActivity;
import org.compiere.wf.MWorkflow;

/**
 *  Shipment/Receipt Model
 *
 *  @author Jorg Janke
 *  @version $Id: MInOut.java,v 1.4 2006/07/30 00:51:03 jjanke Exp $
 *
 *  Modifications: Added the RMA functionality (Ashley Ramdass)
 *  @author Karsten Thiemann, Schaeffer AG
 * 			<li>Bug [ 1759431 ] Problems with VCreateFrom
 *  @author victor.perez@e-evolution.com, e-Evolution http://www.e-evolution.com
 * 			<li>FR [ 1948157  ]  Is necessary the reference for document reverse
 * 			<li> FR [ 2520591 ] Support multiples calendar for Org
 *			@see https://sourceforge.net/p/adempiere/feature-requests/631/
 *  @author Armen Rizal, Goodwill Consulting
 * 			<li>BF [ 1745154 ] Cost in Reversing Material Related Docs
 *  @see https://sourceforge.net/p/adempiere/feature-requests/412/
 *  @author Teo Sarca, teo.sarca@gmail.com
 * 			<li>BF [ 2993853 ] Voiding/Reversing Receipt should void confirmations
 * 				https://sourceforge.net/p/adempiere/bugs/2395/
 *  			//##################### Start: T20 ##################

 * 
 * By Sysnova
 * 
 * rifat: rifat added for get pricelist_ID
 * @author Rifat 130813
 	* 	Create Automatic invoice and complete it. 
	 
 * Shusmita: added on 05 Dec 13 to get invoice partner 
 * Added by Shusmita to complete the invoice of inter company
 * 
 * added by sysnova	(not in fresh343 and also 360)
 *  Code block by shyamal on 12-11-14:
 * When product has no attribute, costdetail is created at the time of complete with a default attributesetinstance.
 * after posting costdetail is updated again, then search with product attribute zero in costdetail but not found
 * and again create one more costdetail entry with Zero attribute.
 * Now Costdetail will create same as product attribute at the time of posting  according to attribute 
 * (if no attribute then zero else with attribute)
 * AND for 3.6 costdetail is updated gain after posting
 * 
			//##################### End: T20 ####################
 */

//=================Start Ayesha @23/07/2020 for std cost
/****************MI-0001****************************
*  Change Shipment/Receipt Documents for Kazi food Standard Costing
*  @Date 30 Jul 2017
*  Rifat
*  Reason: Add new field for notClosingQty In MStorage Table
*  When Material Receipt Completed then onHandqty not updated And notClosingQty will be upadte with MR Qty
*  when Bathclosing procee run from Bathclosing from, move this qty from notClosingQty to onHandqty.
*  causes: if batch not closed, that means all cost to come. this if make issue, cost not correct.
*  Request From KFI consultant
*/
/****************
* SCC-0001**************************** Add Code for Standard costing Variance
* to Idempiere4.1 a) Add a record in T_CostVariancedetail table like as
* MCostdetail and during posting time pick data from T_CostVariancedetail table
* b)update/insert amt and qty at T_CostVariance table @ Date 26 June 2018 @
* Rifat
*/
//=================end Ayesha @23/07/2020 for std cost

public class MInOut extends X_M_InOut implements DocAction, IDocsPostProcess
{
	/**
	 * generated serial id
	 */
	private static final long serialVersionUID = 327740106819501242L;
	
	/** Matching SQL Template for M_InOut */
	private static final String BASE_MATCHING_SQL = 
			"""
				SELECT hdr.M_InOut_ID, hdr.DocumentNo, hdr.MovementDate, bp.Name, hdr.C_BPartner_ID,
				lin.Line, lin.M_InOutLine_ID, p.Name, lin.M_Product_ID,
				CASE WHEN (dt.DocBaseType='MMS' AND hdr.issotrx='N') THEN lin.MovementQty * -1 ELSE lin.MovementQty END,
				%s, org.Name, hdr.AD_Org_ID 
				 FROM M_InOut hdr 
				 INNER JOIN AD_Org org ON (hdr.AD_Org_ID=org.AD_Org_ID)
				 INNER JOIN C_BPartner bp ON (hdr.C_BPartner_ID=bp.C_BPartner_ID)
				 INNER JOIN M_InOutLine lin ON (hdr.M_InOut_ID=lin.M_InOut_ID)
				 INNER JOIN M_Product p ON (lin.M_Product_ID=p.M_Product_ID)
				 INNER JOIN C_DocType dt ON (hdr.C_DocType_ID = dt.C_DocType_ID AND (dt.DocBaseType='MMR' OR (dt.DocBaseType='MMS' AND hdr.isSOTrx ='N')))
				 FULL JOIN %s m ON (lin.M_InOutLine_ID=m.M_InOutLine_ID) 
				 WHERE hdr.DocStatus IN ('CO','CL')				  
			""";
	
	/** Matching SQL template for GROUP BY */
	private static final String BASE_MATCHING_GROUP_BY_SQL =
			"""
				GROUP BY hdr.M_InOut_ID,hdr.DocumentNo,hdr.MovementDate,bp.Name,hdr.C_BPartner_ID,
				  lin.Line,lin.M_InOutLine_ID,p.Name,lin.M_Product_ID,lin.MovementQty, org.Name, hdr.AD_Org_ID, dt.DocBaseType, hdr.IsSOTrx
				HAVING %s <> %s
			""";
	
	public static final String NOT_FULLY_MATCHED_TO_ORDER = BASE_MATCHING_SQL.formatted(
			"SUM(CASE WHEN m.M_InOutLine_ID IS NOT NULL THEN COALESCE(m.Qty,0) ELSE 0 END)", 
			"M_MatchPO");
	
	public static final String NOT_FULLY_MATCHED_TO_ORDER_GROUP_BY = BASE_MATCHING_GROUP_BY_SQL.formatted(
			"CASE WHEN (dt.DocBaseType='MMS' AND hdr.issotrx='N') THEN lin.MovementQty * -1 ELSE lin.MovementQty END",
			"SUM(CASE WHEN m.M_InOutLine_ID IS NOT NULL THEN COALESCE(m.Qty,0) ELSE 0 END)"); 
			
	public static final String FULL_OR_PARTIALLY_MATCHED_TO_ORDER = BASE_MATCHING_SQL.formatted(
			"SUM(CASE WHEN m.M_InOutLine_ID IS NOT NULL THEN COALESCE(m.Qty,0) ELSE 0 END)", 
			"M_MatchPO");
	
	public static final String FULL_OR_PARTIALLY_MATCHED_TO_ORDER_GROUP_BY = BASE_MATCHING_GROUP_BY_SQL.formatted(
			"0",
			"SUM(CASE WHEN m.M_InOutLine_ID IS NOT NULL THEN COALESCE(m.Qty,0) ELSE 0 END)");
	
	public static final String NOT_FULLY_MATCHED_TO_INVOICE = BASE_MATCHING_SQL.formatted("SUM(COALESCE(m.Qty,0))", 
			"M_MatchInv");
	
	public static final String NOT_FULLY_MATCHED_TO_INVOICE_GROUP_BY = BASE_MATCHING_GROUP_BY_SQL.formatted(
			"CASE WHEN (dt.DocBaseType='MMS' AND hdr.issotrx='N') THEN lin.MovementQty * -1 ELSE lin.MovementQty END",
			"SUM(COALESCE(m.Qty,0))");
	
	public static final String FULL_OR_PARTIALLY_MATCHED_TO_INVOICE = BASE_MATCHING_GROUP_BY_SQL.formatted(
			"SUM(COALESCE(m.Qty,0))", 
			"M_MatchInv");
	
	public static final String FULL_OR_PARTIALLY_MATCHED_TO_INVOICE_GROUP_BY = BASE_MATCHING_GROUP_BY_SQL.formatted(
			"0",
			"SUM(COALESCE(m.Qty,0))");
	
	/**
	 * @param C_BPartner_ID
	 * @param M_Product_ID
	 * @param C_OrderLine_ID
	 * @param from
	 * @param to
	 * @param trxName
	 * @return list of material receipts not fully matched to order
	 */
	public static List<MatchingRecord> getNotFullyMatchedToOrder(int C_BPartner_ID, int M_Product_ID, int C_OrderLine_ID, Timestamp from, Timestamp to, String trxName) {
		StringBuilder builder = new StringBuilder(NOT_FULLY_MATCHED_TO_ORDER);
		if (C_OrderLine_ID > 0) {
			builder.append(" AND m.C_OrderLine_ID=").append(C_OrderLine_ID);
		}
		if (M_Product_ID > 0) {
			builder.append(" AND lin.M_Product_ID=").append(M_Product_ID);
		}
		if (C_BPartner_ID > 0) {
			builder.append(" AND hdr.C_BPartner_ID=").append(C_BPartner_ID);
		}
		if (from != null) {
			builder.append(" AND ").append("hdr.MovementDate").append(" >= ").append(DB.TO_DATE(from));
		}
		if (to != null) {
			builder.append(" AND ").append("hdr.MovementDate").append(" <= ").append(DB.TO_DATE(to));
		}
		String sql = MRole.getDefault().addAccessSQL(
				builder.toString(), "hdr", MRole.SQL_FULLYQUALIFIED, MRole.SQL_RO)
				+ NOT_FULLY_MATCHED_TO_ORDER_GROUP_BY;
		
		List<MatchingRecord> records = new ArrayList<>();
		try (PreparedStatement stmt = DB.prepareStatement(sql, trxName)) {
			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				MatchingRecord matchingRecord = new MatchingRecord(rs.getInt(1), rs.getString(2), rs.getTimestamp(3), rs.getString(4), rs.getInt(5), rs.getInt(6), rs.getInt(7), 
						rs.getString(8), rs.getInt(9), rs.getBigDecimal(10), rs.getBigDecimal(11), rs.getString(12), rs.getInt(13));
				records.add(matchingRecord);
			}
		} catch (SQLException e) {
			throw new DBException(e.getMessage(), e);
		}
		return records;
	}
	
	/**
	 * @param C_BPartner_ID
	 * @param M_Product_ID
	 * @param C_OrderLine_ID
	 * @param from
	 * @param to
	 * @param trxName
	 * @return list of material receipts full or partially match to order 
	 */
	public static List<MatchingRecord> getFullOrPartiallyMatchedToOrder(int C_BPartner_ID, int M_Product_ID, int C_OrderLine_ID, Timestamp from, Timestamp to, String trxName) {
		StringBuilder builder = new StringBuilder(FULL_OR_PARTIALLY_MATCHED_TO_ORDER);
		if (C_OrderLine_ID > 0) {
			builder.append(" AND m.C_OrderLine_ID=").append(C_OrderLine_ID);
		}
		if (M_Product_ID > 0) {
			builder.append(" AND lin.M_Product_ID=").append(M_Product_ID);
		}
		if (C_BPartner_ID > 0) {
			builder.append(" AND hdr.C_BPartner_ID=").append(C_BPartner_ID);
		}
		if (from != null) {
			builder.append(" AND ").append("hdr.MovementDate").append(" >= ").append(DB.TO_DATE(from));
		}
		if (to != null) {
			builder.append(" AND ").append("hdr.MovementDate").append(" <= ").append(DB.TO_DATE(to));
		}
		String sql = MRole.getDefault().addAccessSQL(
				builder.toString(), "hdr", MRole.SQL_FULLYQUALIFIED, MRole.SQL_RO)
				+ FULL_OR_PARTIALLY_MATCHED_TO_ORDER_GROUP_BY;
		
		List<MatchingRecord> records = new ArrayList<>();
		try (PreparedStatement stmt = DB.prepareStatement(sql, trxName)) {
			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				MatchingRecord matchingRecord = new MatchingRecord(rs.getInt(1), rs.getString(2), rs.getTimestamp(3), rs.getString(4), rs.getInt(5), rs.getInt(6), rs.getInt(7), 
						rs.getString(8), rs.getInt(9), rs.getBigDecimal(10), rs.getBigDecimal(11), rs.getString(12), rs.getInt(13));
				records.add(matchingRecord);
			}
		} catch (SQLException e) {
			throw new DBException(e.getMessage(), e);
		}
		return records;
	}
	
	/**
	 * @param C_BPartner_ID
	 * @param M_Product_ID
	 * @param C_InvoiceLine_ID
	 * @param from
	 * @param to
	 * @param trxName
	 * @return list of material receipts not fully match to invoice
	 */
	public static List<MatchingRecord> getNotFullyMatchedToInvoice(int C_BPartner_ID, int M_Product_ID, int C_InvoiceLine_ID, Timestamp from, Timestamp to, String trxName) {
		StringBuilder builder = new StringBuilder(NOT_FULLY_MATCHED_TO_INVOICE);
		if (C_InvoiceLine_ID > 0) {
			builder.append(" AND m.C_InvoiceLine_ID=").append(C_InvoiceLine_ID);
		}
		if (M_Product_ID > 0) {
			builder.append(" AND lin.M_Product_ID=").append(M_Product_ID);
		}
		if (C_BPartner_ID > 0) {
			builder.append(" AND hdr.C_BPartner_ID=").append(C_BPartner_ID);
		}
		if (from != null) {
			builder.append(" AND ").append("hdr.MovementDate").append(" >= ").append(DB.TO_DATE(from));
		}
		if (to != null) {
			builder.append(" AND ").append("hdr.MovementDate").append(" <= ").append(DB.TO_DATE(to));
		}
		String sql = MRole.getDefault().addAccessSQL(
				builder.toString(), "hdr", MRole.SQL_FULLYQUALIFIED, MRole.SQL_RO)
				+ NOT_FULLY_MATCHED_TO_INVOICE_GROUP_BY;
		
		List<MatchingRecord> records = new ArrayList<>();
		try (PreparedStatement stmt = DB.prepareStatement(sql, trxName)) {
			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				MatchingRecord matchingRecord = new MatchingRecord(rs.getInt(1), rs.getString(2), rs.getTimestamp(3), rs.getString(4), rs.getInt(5), rs.getInt(6), rs.getInt(7), 
						rs.getString(8), rs.getInt(9), rs.getBigDecimal(10), rs.getBigDecimal(11), rs.getString(12), rs.getInt(13));
				records.add(matchingRecord);
			}
		} catch (SQLException e) {
			throw new DBException(e.getMessage(), e);
		}
		return records;
	}
	
	/**
	 * @param C_BPartner_ID
	 * @param M_Product_ID
	 * @param C_InvoiceLine_ID
	 * @param from
	 * @param to
	 * @param trxName
	 * @return list of material receipts full or partially match to invoice 
	 */
	public static List<MatchingRecord> getFullOrPartiallyMatchedToInvoice(int C_BPartner_ID, int M_Product_ID, int C_InvoiceLine_ID, Timestamp from, Timestamp to, String trxName) {
		StringBuilder builder = new StringBuilder(FULL_OR_PARTIALLY_MATCHED_TO_INVOICE);
		if (C_InvoiceLine_ID > 0) {
			builder.append(" AND m.C_InvoiceLine_ID=").append(C_InvoiceLine_ID);
		}
		if (M_Product_ID > 0) {
			builder.append(" AND lin.M_Product_ID=").append(M_Product_ID);
		}
		if (C_BPartner_ID > 0) {
			builder.append(" AND hdr.C_BPartner_ID=").append(C_BPartner_ID);
		}
		if (from != null) {
			builder.append(" AND ").append("hdr.MovementDate").append(" >= ").append(DB.TO_DATE(from));
		}
		if (to != null) {
			builder.append(" AND ").append("hdr.MovementDate").append(" <= ").append(DB.TO_DATE(to));
		}
		String sql = MRole.getDefault().addAccessSQL(
				builder.toString(), "hdr", MRole.SQL_FULLYQUALIFIED, MRole.SQL_RO)
				+ FULL_OR_PARTIALLY_MATCHED_TO_INVOICE_GROUP_BY;
		
		List<MatchingRecord> records = new ArrayList<>();
		try (PreparedStatement stmt = DB.prepareStatement(sql, trxName)) {
			ResultSet rs = stmt.executeQuery();
			while (rs.next()) {
				MatchingRecord matchingRecord = new MatchingRecord(rs.getInt(1), rs.getString(2), rs.getTimestamp(3), rs.getString(4), rs.getInt(5), rs.getInt(6), rs.getInt(7), 
						rs.getString(8), rs.getInt(9), rs.getBigDecimal(10), rs.getBigDecimal(11), rs.getString(12), rs.getInt(13));
				records.add(matchingRecord);
			}
		} catch (SQLException e) {
			throw new DBException(e.getMessage(), e);
		}
		return records;
	}
	
	/**
	 * record for matchings
	 */
	public static record MatchingRecord(int M_InOut_ID, String documentNo, Timestamp documentDate, String businessPartnerName, int C_BPartner_ID, int line, int M_InOutLine_ID,
			String productName, int M_Product_ID, BigDecimal movementQty, BigDecimal matchedQty, String organizationName, int AD_Org_ID) {}
	
	/**
	 * 	Create Shipment From Order
	 *	@param order order
	 *	@param movementDate optional movement date
	 *	@param forceDelivery ignore order delivery rule
	 *	@param allAttributeInstances if true, all attribute set instances
	 *	@param minGuaranteeDate optional minimum guarantee date if all attribute instances
	 *	@param complete complete document (Process if false, Complete if true)
	 *	@param trxName transaction
	 *	@return Shipment or null
	 */
	public static MInOut createFrom (MOrder order, Timestamp movementDate,
			boolean forceDelivery, boolean allAttributeInstances, Timestamp minGuaranteeDate,
			boolean complete, String trxName)
	{		
		if (order == null)
			throw new IllegalArgumentException("No Order");
		//
		if (!forceDelivery && DELIVERYRULE_CompleteLine.equals(order.getDeliveryRule()))
		{
			return null;
		}

		//	Create Header
		MInOut retValue = new MInOut (order, 0, movementDate);
		retValue.setDocAction(complete ? DOCACTION_Complete : DOCACTION_Prepare);

		//	Check if we can create the lines
		MOrderLine[] oLines = order.getLines(true, "M_Product_ID");
		for (int i = 0; i < oLines.length; i++)
		{
			// Calculate how much is left to deliver (ordered - delivered)
			BigDecimal qty = oLines[i].getQtyOrdered().subtract(oLines[i].getQtyDelivered());
			//	Nothing to deliver
			if (qty.signum() == 0)
				continue;
			//	Stock Info
			MStorageOnHand[] storages = null;
			MProduct product = oLines[i].getProduct();
			if (product != null && product.get_ID() != 0 && product.isStocked())
			{
				String MMPolicy = product.getMMPolicy();
				storages = MStorageOnHand.getWarehouse (order.getCtx(), order.getM_Warehouse_ID(),
					oLines[i].getM_Product_ID(), oLines[i].getM_AttributeSetInstance_ID(),
					minGuaranteeDate, MClient.MMPOLICY_FiFo.equals(MMPolicy), true, 0, trxName);
			} else {
				continue;
			}

			if (!forceDelivery)
			{
				BigDecimal maxQty = Env.ZERO;
				for (int ll = 0; ll < storages.length; ll++)
					maxQty = maxQty.add(storages[ll].getQtyOnHand());
				if (DELIVERYRULE_Availability.equals(order.getDeliveryRule()))
				{
					if (maxQty.compareTo(qty) < 0)
						qty = maxQty;
				}
				else if (DELIVERYRULE_CompleteLine.equals(order.getDeliveryRule()))
				{
					if (maxQty.compareTo(qty) < 0)
						continue;
				}
			}
			//	Create Line
			if (retValue.get_ID() == 0)	//	not saved yet
				retValue.saveEx(trxName);
			//	Create a line until qty is reached
			for (int ll = 0; ll < storages.length; ll++)
			{
				BigDecimal lineQty = storages[ll].getQtyOnHand();
				if (lineQty.compareTo(qty) > 0)
					lineQty = qty;
				MInOutLine line = new MInOutLine (retValue);
				line.setOrderLine(oLines[i], storages[ll].getM_Locator_ID(),
					order.isSOTrx() ? lineQty : Env.ZERO);
				line.setQty(lineQty);	//	Correct UOM for QtyEntered
				if (oLines[i].getQtyEntered().compareTo(oLines[i].getQtyOrdered()) != 0)
					line.setQtyEntered(lineQty
						.multiply(oLines[i].getQtyEntered())
						.divide(oLines[i].getQtyOrdered(), 12, RoundingMode.HALF_UP));
				line.setC_Project_ID(oLines[i].getC_Project_ID());
				line.saveEx(trxName);
				//	Delivered everything ?
				qty = qty.subtract(lineQty);

				if (qty.signum() == 0)
					break;
			}
		}	//	for all order lines

		//	No Lines saved
		if (retValue.get_ID() == 0)
			return null;

		return retValue;
		
	}

	/**
	 * 	Create new Shipment by copying
	 * 	@param from shipment
	 * 	@param dateDoc date of the document date
	 * 	@param C_DocType_ID doc type
	 * 	@param isSOTrx sales order
	 * 	@param counter create counter links
	 * 	@param trxName trx
	 * 	@param setOrder set the order link
	 *	@return Shipment
	 */
	public static MInOut copyFrom (MInOut from, Timestamp dateDoc, Timestamp dateAcct,
		int C_DocType_ID, boolean isSOTrx, boolean counter, String trxName, boolean setOrder)
	{
		MInOut to = new MInOut (from.getCtx(), 0, null);
		to.set_TrxName(trxName);
		copyValues(from, to, from.getAD_Client_ID(), from.getAD_Org_ID());
		to.set_ValueNoCheck ("M_InOut_ID", I_ZERO);
		to.set_ValueNoCheck ("DocumentNo", null);
		//
		to.setDocStatus (DOCSTATUS_Drafted);		//	Draft
		to.setDocAction(DOCACTION_Complete);
		//
		to.setC_DocType_ID (C_DocType_ID);
		to.setIsSOTrx(isSOTrx);
		if (counter)
		{
			to.setMovementType();
		}

		//
		to.setDateOrdered (dateDoc);
		to.setDateAcct (dateAcct);
		to.setMovementDate(dateDoc);
		to.setDatePrinted(null);
		to.setIsPrinted (false);
		to.setDateReceived(null);
		to.setNoPackages(0);
		to.setShipDate(null);
		to.setPickDate(null);
		to.setIsInTransit(false);
		//
		to.setIsApproved (false);
		to.setC_Invoice_ID(0);
		to.setTrackingNo(null);
		to.setIsInDispute(false);
		//
		to.setPosted (false);
		to.setProcessed (false);
		//[ 1633721 ] Reverse Documents- Processing=Y
		to.setProcessing(false);
		to.setC_Order_ID(0);	//	Overwritten by setOrder
		to.setM_RMA_ID(0);      //  Overwritten by setOrder
		if (counter)
		{
			to.setC_Order_ID(0);
			to.setRef_InOut_ID(from.getM_InOut_ID());
			//	Try to find Order/Invoice link
			if (from.getC_Order_ID() != 0)
			{
				MOrder peer = new MOrder (from.getCtx(), from.getC_Order_ID(), from.get_TrxName());
				if (peer.getRef_Order_ID() != 0)
					to.setC_Order_ID(peer.getRef_Order_ID());
			}
			if (from.getC_Invoice_ID() != 0)
			{
				MInvoice peer = new MInvoice (from.getCtx(), from.getC_Invoice_ID(), from.get_TrxName());
				if (peer.getRef_Invoice_ID() != 0)
					to.setC_Invoice_ID(peer.getRef_Invoice_ID());
			}
			//find RMA link
			if (from.getM_RMA_ID() != 0)
			{
				MRMA peer = new MRMA (from.getCtx(), from.getM_RMA_ID(), from.get_TrxName());
				if (peer.getRef_RMA_ID() > 0)
					to.setM_RMA_ID(peer.getRef_RMA_ID());
			}
		}
		else
		{
			to.setRef_InOut_ID(0);
			if (setOrder)
			{
				to.setC_Order_ID(from.getC_Order_ID());
				to.setM_RMA_ID(from.getM_RMA_ID()); // Copy also RMA
			}
		}
		//
		if (!to.save(trxName))
			throw new IllegalStateException("Could not create Shipment");
		if (counter)
			from.setRef_InOut_ID(to.getM_InOut_ID());

		if (to.copyLinesFrom(from, counter, setOrder) <= 0)
			throw new IllegalStateException("Could not create Shipment Lines");

		return to;
	}	//	copyFrom

	/**
	 * 	Create new Shipment by copying
	 * 	@param from shipment
	 * 	@param dateDoc date of the document date
	 * 	@param C_DocType_ID doc type
	 * 	@param isSOTrx sales order
	 * 	@param counter create counter links
	 * 	@param trxName trx
	 * 	@param setOrder set the order link
	 *	@return Shipment
	 *  @deprecated
	 */
	@Deprecated
	public static MInOut copyFrom (MInOut from, Timestamp dateDoc,
		int C_DocType_ID, boolean isSOTrx, boolean counter, String trxName, boolean setOrder)
	{
		MInOut to = copyFrom ( from, dateDoc, dateDoc,
				C_DocType_ID, isSOTrx, counter,
				trxName, setOrder);
		return to;

	}

    /**
     * UUID based Constructor
     * @param ctx  Context
     * @param M_InOut_UU  UUID key
     * @param trxName Transaction
     */
    public MInOut(Properties ctx, String M_InOut_UU, String trxName) {
        super(ctx, M_InOut_UU, trxName);
		if (Util.isEmpty(M_InOut_UU))
			setInitialDefaults();
    }

	/**
	 * 	Standard Constructor
	 *	@param ctx context
	 *	@param M_InOut_ID
	 *	@param trxName trx name
	 */
	public MInOut (Properties ctx, int M_InOut_ID, String trxName)
	{
		this (ctx, M_InOut_ID, trxName, (String[]) null);
	}	//	MInOut

	/**
	 * @param ctx
	 * @param M_InOut_ID
	 * @param trxName
	 * @param virtualColumns
	 */
	public MInOut(Properties ctx, int M_InOut_ID, String trxName, String... virtualColumns) {
		super(ctx, M_InOut_ID, trxName, virtualColumns);
		if (M_InOut_ID == 0)
			setInitialDefaults();
	}

	/**
	 * Set the initial defaults for a new record
	 */
	private void setInitialDefaults() {
		setIsSOTrx (false);
		setMovementDate (new Timestamp (System.currentTimeMillis ()));
		setDateAcct (getMovementDate());
		setDeliveryRule (DELIVERYRULE_Availability);
		setDeliveryViaRule (DELIVERYVIARULE_Pickup);
		setFreightCostRule (FREIGHTCOSTRULE_FreightIncluded);
		setDocStatus (DOCSTATUS_Drafted);
		setDocAction (DOCACTION_Complete);
		setPriorityRule (PRIORITYRULE_Medium);
		setNoPackages(0);
		setIsInTransit(false);
		setIsPrinted (false);
		setSendEMail (false);
		setIsInDispute(false);
		//
		setIsApproved(false);
		super.setProcessed (false);
		setProcessing(false);
		setPosted(false);
	}

	/**
	 *  Load Constructor
	 *  @param ctx context
	 *  @param rs result set record
	 *	@param trxName transaction
	 */
	public MInOut (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	MInOut

	/**
	 * 	Order Constructor - create header only
	 *	@param order order
	 *	@param movementDate optional movement date (default today)
	 *	@param C_DocTypeShipment_ID document type or 0
	 */
	public MInOut (MOrder order, int C_DocTypeShipment_ID, Timestamp movementDate)
	{
		this (order.getCtx(), 0, order.get_TrxName());
		setClientOrg(order);
		setC_BPartner_ID (order.getC_BPartner_ID());
		setC_BPartner_Location_ID (order.getC_BPartner_Location_ID());	//	shipment address
		setAD_User_ID(order.getAD_User_ID());
		//
		setM_Warehouse_ID (order.getM_Warehouse_ID());
		setIsSOTrx (order.isSOTrx());
		if (C_DocTypeShipment_ID == 0) {
			MDocType dto = MDocType.get(getCtx(), order.getC_DocType_ID());
			C_DocTypeShipment_ID = dto.getC_DocTypeShipment_ID();
			if (C_DocTypeShipment_ID <= 0) 
				throw new AdempiereException("@NotFound@ @C_DocTypeShipment_ID@ - @C_DocType_ID@:"
					 +dto.get_Translation(MDocType.COLUMNNAME_Name));
		}
		setC_DocType_ID (C_DocTypeShipment_ID);

		setMovementType();
		
		//	Default - Today
		if (movementDate != null)
			setMovementDate (movementDate);
		setDateAcct (getMovementDate());

		//	Copy from Order
		setC_Order_ID(order.getC_Order_ID());
		setDeliveryRule (order.getDeliveryRule());
		setDeliveryViaRule (order.getDeliveryViaRule());
		setM_Shipper_ID(order.getM_Shipper_ID());
		setFreightCostRule (order.getFreightCostRule());
		setFreightAmt(order.getFreightAmt());
		setSalesRep_ID(order.getSalesRep_ID());
		//
		setC_Activity_ID(order.getC_Activity_ID());
		setC_Campaign_ID(order.getC_Campaign_ID());
		setC_Charge_ID(order.getC_Charge_ID());
		setChargeAmt(order.getChargeAmt());
		//
		setC_Project_ID(order.getC_Project_ID());
		setDateOrdered(order.getDateOrdered());
		setDescription(order.getDescription());
		setPOReference(order.getPOReference());
		setSalesRep_ID(order.getSalesRep_ID());
		setAD_OrgTrx_ID(order.getAD_OrgTrx_ID());
		setUser1_ID(order.getUser1_ID());
		setUser2_ID(order.getUser2_ID());
		setPriorityRule(order.getPriorityRule());
		// Drop shipment
		setIsDropShip(order.isDropShip());
		setDropShip_BPartner_ID(order.getDropShip_BPartner_ID());
		setDropShip_Location_ID(order.getDropShip_Location_ID());
		setDropShip_User_ID(order.getDropShip_User_ID());
	}	//	MInOut

	/**
	 * 	Invoice Constructor - create header only
	 *	@param invoice invoice
	 *	@param C_DocTypeShipment_ID document type or 0
	 *	@param movementDate optional movement date (default today)
	 *	@param M_Warehouse_ID warehouse
	 */
	public MInOut (MInvoice invoice, int C_DocTypeShipment_ID, Timestamp movementDate, int M_Warehouse_ID)
	{
		this (invoice.getCtx(), 0, invoice.get_TrxName());
		setClientOrg(invoice);
		setC_BPartner_ID (invoice.getC_BPartner_ID());
		setC_BPartner_Location_ID (invoice.getC_BPartner_Location_ID());	//	shipment address
		setAD_User_ID(invoice.getAD_User_ID());
		//
		setM_Warehouse_ID (M_Warehouse_ID);
		setIsSOTrx (invoice.isSOTrx());
		setMovementType (invoice.isSOTrx() ? MOVEMENTTYPE_CustomerShipment : MOVEMENTTYPE_VendorReceipts);
		MOrder order = null;
		if (invoice.getC_Order_ID() != 0)
			order = new MOrder (invoice.getCtx(), invoice.getC_Order_ID(), invoice.get_TrxName());
		if (C_DocTypeShipment_ID == 0 && order != null)
			C_DocTypeShipment_ID = DB.getSQLValue(null,
				"SELECT C_DocTypeShipment_ID FROM C_DocType WHERE C_DocType_ID=?",
				order.getC_DocType_ID());
		if (C_DocTypeShipment_ID != 0)
			setC_DocType_ID (C_DocTypeShipment_ID);
		else
			setC_DocType_ID();

		//	Default - Today
		if (movementDate != null)
			setMovementDate (movementDate);
		setDateAcct (getMovementDate());

		//	Copy from Invoice
		setC_Order_ID(invoice.getC_Order_ID());
		setSalesRep_ID(invoice.getSalesRep_ID());
		//
		setC_Activity_ID(invoice.getC_Activity_ID());
		setC_Campaign_ID(invoice.getC_Campaign_ID());
		setC_Charge_ID(invoice.getC_Charge_ID());
		setChargeAmt(invoice.getChargeAmt());
		//
		setC_Project_ID(invoice.getC_Project_ID());
		setDateOrdered(invoice.getDateOrdered());
		setDescription(invoice.getDescription());
		setPOReference(invoice.getPOReference());
		setAD_OrgTrx_ID(invoice.getAD_OrgTrx_ID());
		setUser1_ID(invoice.getUser1_ID());
		setUser2_ID(invoice.getUser2_ID());

		if (order != null)
		{
			setDeliveryRule (order.getDeliveryRule());
			setDeliveryViaRule (order.getDeliveryViaRule());
			setM_Shipper_ID(order.getM_Shipper_ID());
			setFreightCostRule (order.getFreightCostRule());
			setFreightAmt(order.getFreightAmt());

			// Drop Shipment
			setIsDropShip(order.isDropShip());
			setDropShip_BPartner_ID(order.getDropShip_BPartner_ID());
			setDropShip_Location_ID(order.getDropShip_Location_ID());
			setDropShip_User_ID(order.getDropShip_User_ID());
		}
	}	//	MInOut

	/**
	 * 	Copy Constructor - create header only
	 *	@param original original
	 *	@param movementDate optional movement date (default today)
	 *	@param C_DocTypeShipment_ID document type or 0
	 */
	public MInOut (MInOut original, int C_DocTypeShipment_ID, Timestamp movementDate)
	{
		this (original.getCtx(), 0, original.get_TrxName());
		setClientOrg(original);
		setC_BPartner_ID (original.getC_BPartner_ID());
		setC_BPartner_Location_ID (original.getC_BPartner_Location_ID());	//	shipment address
		setAD_User_ID(original.getAD_User_ID());
		//
		setM_Warehouse_ID (original.getM_Warehouse_ID());
		setIsSOTrx (original.isSOTrx());
		setMovementType (original.getMovementType());
		if (C_DocTypeShipment_ID == 0)
			setC_DocType_ID(original.getC_DocType_ID());
		else
			setC_DocType_ID (C_DocTypeShipment_ID);

		//	Default - Today
		if (movementDate != null)
			setMovementDate (movementDate);
		setDateAcct (getMovementDate());

		//	Copy from Order
		setC_Order_ID(original.getC_Order_ID());
		setDeliveryRule (original.getDeliveryRule());
		setDeliveryViaRule (original.getDeliveryViaRule());
		setM_Shipper_ID(original.getM_Shipper_ID());
		setFreightCostRule (original.getFreightCostRule());
		setFreightAmt(original.getFreightAmt());
		setSalesRep_ID(original.getSalesRep_ID());
		//
		setC_Activity_ID(original.getC_Activity_ID());
		setC_Campaign_ID(original.getC_Campaign_ID());
		setC_Charge_ID(original.getC_Charge_ID());
		setChargeAmt(original.getChargeAmt());
		//
		setC_Project_ID(original.getC_Project_ID());
		setDateOrdered(original.getDateOrdered());
		setDescription(original.getDescription());
		setPOReference(original.getPOReference());
		setSalesRep_ID(original.getSalesRep_ID());
		setAD_OrgTrx_ID(original.getAD_OrgTrx_ID());
		setUser1_ID(original.getUser1_ID());
		setUser2_ID(original.getUser2_ID());

		// DropShipment
		setIsDropShip(original.isDropShip());
		setDropShip_BPartner_ID(original.getDropShip_BPartner_ID());
		setDropShip_Location_ID(original.getDropShip_Location_ID());
		setDropShip_User_ID(original.getDropShip_User_ID());

	}	//	MInOut

	/**	Lines					*/
	protected MInOutLine[]	m_lines = null;
	/** Confirmations			*/
	protected MInOutConfirm[]	m_confirms = null;
	/** BPartner				*/
	protected MBPartner		m_partner = null;

	/**
	 * 	Get Document Status Name
	 *	@return Document Status Name
	 */
	public String getDocStatusName()
	{
		return MRefList.getListName(getCtx(), 131, getDocStatus());
	}	//	getDocStatusName

	/**
	 * 	Add to Description
	 *	@param description text
	 */
	public void addDescription (String description)
	{
		String desc = getDescription();
		if (desc == null)
			setDescription(description);
		else{
			StringBuilder msgd = new StringBuilder(desc).append(" | ").append(description);
			setDescription(msgd.toString());
		}	
	}	//	addDescription

	/**
	 *	String representation
	 *	@return info
	 */
	@Override
	public String toString ()
	{
		StringBuilder sb = new StringBuilder ("MInOut[")
			.append (get_ID()).append("-").append(getDocumentNo())
			.append(",DocStatus=").append(getDocStatus())
			.append ("]");
		return sb.toString ();
	}	//	toString

	/**
	 * 	Get Document Info
	 *	@return document info (not translated)
	 */
	@Override
	public String getDocumentInfo()
	{
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		StringBuilder msgreturn = new StringBuilder().append(dt.getNameTrl()).append(" ").append(getDocumentNo());
		return msgreturn.toString();
	}	//	getDocumentInfo

	/**
	 * 	Create PDF
	 *	@return File or null
	 */
	@Override
	public File createPDF ()
	{
		try
		{
			StringBuilder msgfile = new StringBuilder().append(get_TableName()).append(get_ID()).append("_");
			File temp = File.createTempFile(msgfile.toString(), ".pdf");
			return createPDF (temp);
		}
		catch (Exception e)
		{
			log.severe("Could not create PDF - " + e.getMessage());
		}
		return null;
	}	//	getPDF

	/**
	 * 	Create PDF file
	 *	@param file output file
	 *	@return file if success
	 */
	public File createPDF (File file)
	{
		ReportEngine re = ReportEngine.get (getCtx(), ReportEngine.SHIPMENT, getM_InOut_ID(), get_TrxName());
		if (re == null)
			return null;
		MPrintFormat format = re.getPrintFormat();
		// We have a Jasper Print Format
		// ==============================
		if(format.getJasperProcess_ID() > 0)	
		{
			ProcessInfo pi = new ProcessInfo ("", format.getJasperProcess_ID());
			pi.setRecord_ID ( getM_InOut_ID() );
			pi.setIsBatch(true);
			pi.setTransientObject(format);
			
			ServerProcessCtl.process(pi, null);
			
			return pi.getPDFReport();
		}
		// Standard Print Format (Non-Jasper)
		// ==================================
		return re.getPDF(file);
	}	//	createPDF

	/**
	 * 	Get Lines of Shipment
	 * 	@param requery refresh from db
	 * 	@return lines
	 */
	public MInOutLine[] getLines (boolean requery)
	{
		if (m_lines != null && !requery) {
			set_TrxName(m_lines, get_TrxName());
			return m_lines;
		}
		List<MInOutLine> list = new Query(getCtx(), I_M_InOutLine.Table_Name, "M_InOut_ID=?", get_TrxName())
		.setParameters(getM_InOut_ID())
		.setOrderBy(MInOutLine.COLUMNNAME_Line+","+MInOutLine.COLUMNNAME_M_InOutLine_ID)
		.list();
		//
		m_lines = new MInOutLine[list.size()];
		list.toArray(m_lines);
		return m_lines;
	}	//	getMInOutLines

	/**
	 * 	Get Lines of Shipment
	 * 	@return lines
	 */
	public MInOutLine[] getLines()
	{
		return getLines(false);
	}	//	getLines


	/**
	 * 	Get Confirmations
	 * 	@param requery true to requery from DB
	 *	@return array of Confirmations
	 */
	public MInOutConfirm[] getConfirmations(boolean requery)
	{
		if (m_confirms != null && !requery)
		{
			set_TrxName(m_confirms, get_TrxName());
			return m_confirms;
		}
		List<MInOutConfirm> list = new Query(getCtx(), I_M_InOutConfirm.Table_Name, "M_InOut_ID=?", get_TrxName())
		.setParameters(getM_InOut_ID())
		.list();
		m_confirms = new MInOutConfirm[list.size ()];
		list.toArray (m_confirms);
		return m_confirms;
	}	//	getConfirmations

	/**
	 * 	Copy Lines From other Shipment
	 *	@param otherShipment shipment
	 *	@param counter set counter info
	 *	@param setOrder set order link
	 *	@return number of lines copied
	 */
	public int copyLinesFrom (MInOut otherShipment, boolean counter, boolean setOrder)
	{
		if (isProcessed() || isPosted() || otherShipment == null)
			return 0;
		MInOutLine[] fromLines = otherShipment.getLines(false);
		int count = 0;
		for (int i = 0; i < fromLines.length; i++)
		{
			// ##################### Start: T20 ##################

			/**
			 * @author Rifat@ Sysnova
			 * @Date 15 Nov 2015
			 * @Cause: This code is writing for delete InterCompany discount line and adjust
			 *         this discount amount with product amount
			 * 
			 */
			// C_Charge_ID=1000066
			if (counter) {
				int lineNo = fromLines[i].getLine();
				// System.out.println(fromLines[i].getDescription());
				// if(fromLines[i].getC_Charge_ID()==1000066 && lineNo>=9000000) /*blocked by
				// Priyanka**/

				if (fromLines[i].getDescription() != null && lineNo >= 9000000) {
					if (fromLines[i].getDescription().startsWith("Amount Discount")
							&& lineNo >= 9000000) /* added by Priyanka */
					{
						count++;
						continue;
					}
				}
			} // end Rifat

			// ##################### End: T20 ####################
						
			MInOutLine line = new MInOutLine (this);
			MInOutLine fromLine = fromLines[i];
			line.set_TrxName(get_TrxName());
			if (counter)	//	header
				PO.copyValues(fromLine, line, getAD_Client_ID(), getAD_Org_ID());
			else
				PO.copyValues(fromLine, line, fromLine.getAD_Client_ID(), fromLine.getAD_Org_ID());
			line.setM_InOut_ID(getM_InOut_ID());
			line.set_ValueNoCheck ("M_InOutLine_ID", I_ZERO);	//	new
			//	Reset
			if (!setOrder)
			{
				line.setC_OrderLine_ID(0);
				line.setM_RMALine_ID(0);  // Reset RMA Line
			}
			if (!counter)
				line.setM_AttributeSetInstance_ID(0);

			line.setRef_InOutLine_ID(0);
			line.setIsInvoiced(false);
			//
			line.setConfirmedQty(Env.ZERO);
			line.setPickedQty(Env.ZERO);
			line.setScrappedQty(Env.ZERO);
			line.setTargetQty(Env.ZERO);
			//	Set Locator based on header Warehouse
			if (getM_Warehouse_ID() != otherShipment.getM_Warehouse_ID())
			{
				line.setM_Locator_ID(0);
				line.setM_Locator_ID(Env.ZERO);
			}
			//
			if (counter)
			{
				line.setRef_InOutLine_ID(fromLine.getM_InOutLine_ID());
				if (fromLine.getC_OrderLine_ID() != 0)
				{
					MOrderLine peer = new MOrderLine (getCtx(), fromLine.getC_OrderLine_ID(), get_TrxName());
					if (peer.getRef_OrderLine_ID() != 0)
						line.setC_OrderLine_ID(peer.getRef_OrderLine_ID());
				}
				//RMALine link
				if (fromLine.getM_RMALine_ID() != 0)
				{
					MRMALine peer = new MRMALine (getCtx(), fromLine.getM_RMALine_ID(), get_TrxName());
					if (peer.getRef_RMALine_ID() > 0)
						line.setM_RMALine_ID(peer.getRef_RMALine_ID());
				}
			}
			
			//
			line.setProcessed(false);
			if (line.save(get_TrxName()))
				count++;
			//	Cross Link
			if (counter)
			{
				fromLine.setRef_InOutLine_ID(line.getM_InOutLine_ID());
				fromLine.saveEx(get_TrxName());
			}
		}
		if (fromLines.length != count) {
			log.log(Level.SEVERE, "Line difference - From=" + fromLines.length + " <> Saved=" + count);
			count = -1; // caller must validate error in count and rollback accordingly - BF [3160928]
		}
		return count;
	}	//	copyLinesFrom

	/** Reversal Flag		*/
	protected boolean m_reversal = false;

	/**
	 * 	Set reversal state (instance variable)
	 *	@param reversal reversal
	 */
	protected void setReversal(boolean reversal)
	{
		m_reversal = reversal;
	}	//	setReversal
	
	/**
	 * 	Is Reversal
	 *	@return true reversal state is set to true
	 */
	public boolean isReversal()
	{
		return m_reversal;
	}	//	isReversal

	/**
	 * 	Set Processed.
	 * 	Propagate to Lines/Taxes
	 *	@param processed processed
	 */
	@Override
	public void setProcessed (boolean processed)
	{
		super.setProcessed (processed);
		if (get_ID() == 0)
			return;
		StringBuilder sql = new StringBuilder("UPDATE M_InOutLine SET Processed='")
			.append((processed ? "Y" : "N"))
			.append("' WHERE M_InOut_ID=").append(getM_InOut_ID());
		int noLine = DB.executeUpdate(sql.toString(), get_TrxName());
		m_lines = null;
		if (log.isLoggable(Level.FINE)) log.fine(processed + " - Lines=" + noLine);
	}	//	setProcessed

	/**
	 * 	Get BPartner
	 *	@return business partner
	 */
	public MBPartner getBPartner()
	{
		if (m_partner == null)
			m_partner = new MBPartner (getCtx(), getC_BPartner_ID(), get_TrxName());
		return m_partner;
	}	//	getPartner

	/**
	 * 	Set Document Type
	 * 	@param DocBaseType MDocType.DOCBASETYPE_*
	 */
	public void setC_DocType_ID (String DocBaseType)
	{
		String sql = "SELECT C_DocType_ID FROM C_DocType "
			+ "WHERE AD_Client_ID=? AND DocBaseType=?"
			+ " AND IsActive='Y'"
			+ " AND IsSOTrx='" + (isSOTrx() ? "Y" : "N") + "' "
			+ "ORDER BY IsDefault DESC";
		int C_DocType_ID = DB.getSQLValue(null, sql, getAD_Client_ID(), DocBaseType);
		if (C_DocType_ID <= 0)
			log.log(Level.SEVERE, "Not found for AC_Client_ID="
				+ getAD_Client_ID() + " - " + DocBaseType);
		else
		{
			if (log.isLoggable(Level.FINE)) log.fine("DocBaseType=" + DocBaseType + " - C_DocType_ID=" + C_DocType_ID);
			setC_DocType_ID (C_DocType_ID);
			boolean isSOTrx = MDocType.DOCBASETYPE_MaterialDelivery.equals(DocBaseType);
			setIsSOTrx (isSOTrx);
		}
	}	//	setC_DocType_ID

	/**
	 * 	Set Default C_DocType_ID.
	 * 	Based on IsSOTrx flag.
	 */
	public void setC_DocType_ID()
	{
		if (isSOTrx())
			setC_DocType_ID(MDocType.DOCBASETYPE_MaterialDelivery);
		else
			setC_DocType_ID(MDocType.DOCBASETYPE_MaterialReceipt);
	}	//	setC_DocType_ID

	/**
	 * 	Set Business Partner Defaults and Details
	 * 	@param bp business partner
	 */
	public void setBPartner (MBPartner bp)
	{
		if (bp == null)
			return;

		setC_BPartner_ID(bp.getC_BPartner_ID());

		//	Set Locations
		MBPartnerLocation[] locs = bp.getLocations(false);
		if (locs != null)
		{
			for (int i = 0; i < locs.length; i++)
			{
				if (locs[i].isShipTo())
					setC_BPartner_Location_ID(locs[i].getC_BPartner_Location_ID());
			}
			//	set to first if not set
			if (getC_BPartner_Location_ID() == 0 && locs.length > 0)
				setC_BPartner_Location_ID(locs[0].getC_BPartner_Location_ID());
		}
		if (getC_BPartner_Location_ID() == 0)
			log.log(Level.SEVERE, "Has no To Address: " + bp);

		//	Set Contact
		MUser[] contacts = bp.getContacts(false);
		if (contacts != null && contacts.length > 0)	//	get first User
			setAD_User_ID(contacts[0].getAD_User_ID());
	}	//	setBPartner

	/**
	 * 	Create the missing next Confirmation
	 */
	public void createConfirmation()
	{
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		boolean pick = dt.isPickQAConfirm();
		boolean ship = dt.isShipConfirm();
		//	Nothing to do
		if (!pick && !ship)
		{
			log.fine("No need");
			return;
		}

		//	Create Both .. after each other
		if (pick && ship)
		{
			boolean havePick = false;
			boolean haveShip = false;
			MInOutConfirm[] confirmations = getConfirmations(false);
			for (int i = 0; i < confirmations.length; i++)
			{
				MInOutConfirm confirm = confirmations[i];
				if (MInOutConfirm.CONFIRMTYPE_PickQAConfirm.equals(confirm.getConfirmType()))
				{
					if (!confirm.isProcessed())		//	wait intil done
					{
						if (log.isLoggable(Level.FINE)) log.fine("Unprocessed: " + confirm);
						return;
					}
					havePick = true;
				}
				else if (MInOutConfirm.CONFIRMTYPE_ShipReceiptConfirm.equals(confirm.getConfirmType()))
					haveShip = true;
			}
			//	Create Pick
			if (!havePick)
			{
				MInOutConfirm.create (this, MInOutConfirm.CONFIRMTYPE_PickQAConfirm, false);
				return;
			}
			//	Create Ship
			if (!haveShip)
			{
				MInOutConfirm.create (this, MInOutConfirm.CONFIRMTYPE_ShipReceiptConfirm, false);
				return;
			}
			return;
		}
		//	Create just one
		if (pick)
			MInOutConfirm.create (this, MInOutConfirm.CONFIRMTYPE_PickQAConfirm, true);
		else if (ship)
			MInOutConfirm.create (this, MInOutConfirm.CONFIRMTYPE_ShipReceiptConfirm, true);
	}	//	createConfirmation
	
	/**
	 * Void confirmations
	 */
	protected void voidConfirmations()
	{
		for(MInOutConfirm confirm : getConfirmations(true))
		{
			if (!confirm.isProcessed())
			{
				if (!confirm.processIt(MInOutConfirm.DOCACTION_Void))
					throw new AdempiereException(confirm.getProcessMsg());
				confirm.saveEx();
			}
		}
	}

	/**
	 * 	Set Warehouse and check/set Organization
	 *	@param M_Warehouse_ID id
	 */
	public void setM_Warehouse_ID (int M_Warehouse_ID)
	{
		if (M_Warehouse_ID == 0)
		{
			log.severe("Ignored - Cannot set AD_Warehouse_ID to 0");
			return;
		}
		super.setM_Warehouse_ID (M_Warehouse_ID);
		//
		MWarehouse wh = MWarehouse.get(getCtx(), getM_Warehouse_ID());
		if (wh.getAD_Org_ID() != getAD_Org_ID())
		{
			log.warning("M_Warehouse_ID=" + M_Warehouse_ID
				+ ", Overwritten AD_Org_ID=" + getAD_Org_ID() + "->" + wh.getAD_Org_ID());
			setAD_Org_ID(wh.getAD_Org_ID());
		}
	}	//	setM_Warehouse_ID

	/**
	 * Get Movement Type based on Document Type's DocBaseType and isSOTrx
	 * @param ctx 
	 * @param C_DocType_ID Document Type ID
	 * @param issotrx is sales transaction
	 * @param trxName transaction name
	 * @return Movement Type (MOVEMENTTYPE_*)
	 */
	public static String getMovementType(Properties ctx, int C_DocType_ID, boolean issotrx, String trxName) {
		String movementType = null;
		MDocType docType = MDocType.get(C_DocType_ID);
		
		if (docType == null) return null;
		
        if (docType.getDocBaseType().equals(MDocType.DOCBASETYPE_MaterialDelivery)) 
            movementType = docType.isSOTrx() ? MOVEMENTTYPE_CustomerShipment : MOVEMENTTYPE_VendorReturns; 
        else if (docType.getDocBaseType().equals(MDocType.DOCBASETYPE_MaterialReceipt)) 
            movementType = docType.isSOTrx() ? MOVEMENTTYPE_CustomerReturns : MOVEMENTTYPE_VendorReceipts;  
        
		return movementType;
	}

	/**
	 * Sets Movement Type based on Document Type's DocBaseType and isSOTrx
	 */
	public void setMovementType() {
		
		if(getC_DocType_ID() <= 0) {
			log.saveError("FillMandatory", Msg.translate(getCtx(), "C_DocType_ID"));
			return;
		}
		
		String movementType = getMovementType(getCtx(), getC_DocType_ID(), isSOTrx(), get_TrxName());
        setMovementType(movementType); 
	}
	
	@Override
	protected boolean beforeSave (boolean newRecord)
	{
		if(newRecord || is_ValueChanged("C_DocType_ID")) {
			setMovementType();
		}
		// Validate warehouse and document belongs to the same organization
		MWarehouse wh = MWarehouse.get(getCtx(), getM_Warehouse_ID());
		if (newRecord)
		{
			if (wh.getAD_Org_ID() != getAD_Org_ID())
			{
				log.saveError("WarehouseOrgConflict", "");
				return false;
			}
		}
		// Change DELIVERYRULE_Force to DELIVERYRULE_Availability if warehouse disallow negative inventory
		boolean disallowNegInv = wh.isDisallowNegativeInv();
		String DeliveryRule = getDeliveryRule();
		if((disallowNegInv && DELIVERYRULE_Force.equals(DeliveryRule)) ||
				(DeliveryRule == null || DeliveryRule.length()==0))
			setDeliveryRule(DELIVERYRULE_Availability);

        // Shipment/Receipt must fill one of Order or RMA field, not both
        if (getC_Order_ID() != 0 && getM_RMA_ID() != 0)
        {
            log.saveError("OrderOrRMA", "");
            return false;
        }
        // Set document type to C_DocTypeShipment_ID of RMA document type (sales transaction only)
        if (isSOTrx() && getM_RMA_ID() != 0)
        {
            MRMA rma = new MRMA(getCtx(), getM_RMA_ID(), get_TrxName());
            MDocType docType = MDocType.get(getCtx(), rma.getC_DocType_ID());
            setC_DocType_ID(docType.getC_DocTypeShipment_ID());
        }
                
        if (newRecord && isSOTrx())
        {
        	// Set ShipperAccount and FreightCharges 
        	if (MInOut.FREIGHTCOSTRULE_CustomerAccount.equals(getFreightCostRule()))
    		{
        		if (Util.isEmpty(getShipperAccount()))
        		{
        			String shipperAccount = ShippingUtil.getBPShipperAccount(getM_Shipper_ID(), getC_BPartner_ID(), getC_BPartner_Location_ID(), getAD_Org_ID(), get_TrxName());
        			setShipperAccount(shipperAccount);
        		}
        		
        		if (Util.isEmpty(getFreightCharges()))
        			setFreightCharges(MInOut.FREIGHTCHARGES_Collect);
    		}
        }
        // Set SalesRep_ID from order or RMA (original MInOut)
        if (getSalesRep_ID() == 0) {
        	if (getC_Order_ID() > 0) {
        		MOrder order = new MOrder(getCtx(), getC_Order_ID(), get_TrxName());
        		setSalesRep_ID(order.getSalesRep_ID());
        	} else if (getM_RMA_ID() > 0) {
        		MRMA rma = new MRMA(getCtx(), getM_RMA_ID(), get_TrxName());
        		MInOut originalReceipt = rma.getShipment();
        		setSalesRep_ID(originalReceipt.getSalesRep_ID());
        	}
        }

		return true;
	}	//	beforeSave

	@Override
	protected boolean afterSave (boolean newRecord, boolean success)
	{
		if (!success || newRecord)
			return success;

		// Propagate AD_Org_ID change to lines
		if (is_ValueChanged("AD_Org_ID"))
		{
			final String sql = "UPDATE M_InOutLine ol"
					+ " SET AD_Org_ID ="
					+ "(SELECT AD_Org_ID"
					+ " FROM M_InOut o WHERE ol.M_InOut_ID=o.M_InOut_ID) "
					+ "WHERE M_InOut_ID=?";
			int no = DB.executeUpdateEx(sql, new Object[] {getM_InOut_ID()}, get_TrxName());
			if (log.isLoggable(Level.FINE)) log.fine("Lines -> #" + no);
		}
		return true;
	}	//	afterSave

	/**
	 * 	Process document
	 *	@param processAction document action
	 *	@return true if performed
	 */
	@Override
	public boolean processIt (String processAction)
	{
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine (this, getDocStatus());
		return engine.processIt (processAction, getDocAction());
	}	//	process

	/**	Process Message 			*/
	protected String		m_processMsg = null;
	/**	Just Prepared Flag			*/
	protected boolean		m_justPrepared = false;

	/**
	 * 	Unlock Document.
	 * 	@return true if success
	 */
	@Override
	public boolean unlockIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setProcessing(false);
		return true;
	}	//	unlockIt

	/**
	 * 	Invalidate Document
	 * 	@return true if success
	 */
	@Override
	public boolean invalidateIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setDocAction(DOCACTION_Prepare);
		return true;
	}	//	invalidateIt

	/**
	 *	Prepare Document
	 * 	@return new status (In Progress or Invalid)
	 */
	@Override
	public String prepareIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());

		//  Order OR RMA can be processed on a shipment/receipt
		if (getC_Order_ID() != 0 && getM_RMA_ID() != 0)
		{
		    m_processMsg = "@OrderOrRMA@";
		    return DocAction.STATUS_Invalid;
		}
		//	Std Period open?
		if (!MPeriod.isOpen(getCtx(), getDateAcct(), dt.getDocBaseType(), getAD_Org_ID()))
		{
			m_processMsg = "@PeriodClosed@";
			return DocAction.STATUS_Invalid;
		}
		
		if (!MAcctSchema.isBackDateTrxAllowed(getCtx(), getDateAcct(), get_TrxName()))
		{
			m_processMsg = "@BackDateTrxNotAllowed@";
			return DocAction.STATUS_Invalid;
		}

		// Validate Close Order
		if (!isReversal())
		{
			StringBuilder sql = new StringBuilder("SELECT DISTINCT o.DocumentNo FROM M_InOut io ")
					.append("JOIN M_InOutLine iol ON (io.M_InOut_ID=iol.M_InOut_ID) ")
					.append("JOIN C_OrderLine ol ON (iol.C_OrderLine_ID=ol.C_OrderLine_ID) ")
					.append("JOIN C_Order o ON (ol.C_Order_ID=o.C_Order_ID) ")
					.append("WHERE o.DocStatus='CL' AND (ol.M_Product_ID > 0 OR ol.C_Charge_ID > 0) AND iol.MovementQty != 0 ")
					.append("AND ol.IsActive='Y' AND iol.IsActive='Y' ")
					.append("AND io.M_InOut_ID=? ");
			List<List<Object>> closeOrders = DB.getSQLArrayObjectsEx(get_TrxName(), sql.toString(), getM_InOut_ID());
			if (closeOrders != null && closeOrders.size() > 0) 
			{
				m_processMsg = Msg.getMsg(p_ctx,"OrderClosed")+" (";
				for(int i = 0; i< closeOrders.size(); i++)
				{
					if (i > 0)
						m_processMsg += ", ";
					m_processMsg += closeOrders.get(i).get(0).toString();
				}
				m_processMsg += ")";
				return DocAction.STATUS_Invalid;
			}
		}
				
		//	Credit Check
		ICreditManager creditManager = Core.getCreditManager(this);
		if (creditManager != null)
		{
			CreditStatus status = creditManager.checkCreditStatus(DOCACTION_Prepare);
			if (status.isError())
			{
				m_processMsg = status.getErrorMsg();
				return DocAction.STATUS_Invalid;
			}
		}

		//	Lines
		MInOutLine[] lines = getLines(true);
		if (lines == null || lines.length == 0)
		{
			m_processMsg = "@NoLines@";
			return DocAction.STATUS_Invalid;
		}
		BigDecimal Volume = Env.ZERO;
		BigDecimal Weight = Env.ZERO;

		//	Mandatory Attributes
		for (int i = 0; i < lines.length; i++)
		{
			MInOutLine line = lines[i];
			MProduct product = line.getProduct();
			if (product != null)
			{
				Volume = Volume.add(product.getVolume().multiply(line.getMovementQty()));
				Weight = Weight.add(product.getWeight().multiply(line.getMovementQty()));
			}
			//
			if (line.getM_AttributeSetInstance_ID() != 0)
				continue;
			if (product != null && product.isASIMandatoryFor(MAttributeSet.MANDATORYTYPE_WhenShipping,isSOTrx()))
			{
				if (product.getAttributeSet() != null && !product.getAttributeSet().excludeTableEntry(MInOutLine.Table_ID, isSOTrx())) {
					BigDecimal qtyDiff = line.getMovementQty();
					// verify if the ASIs are captured on lineMA
					MInOutLineMA mas[] = MInOutLineMA.get(getCtx(),
							line.getM_InOutLine_ID(), get_TrxName());
					BigDecimal qtyma = Env.ZERO;
					for (MInOutLineMA ma : mas) {
						if (! ma.isAutoGenerated()) {
							qtyma = qtyma.add(ma.getMovementQty());
						}
					}
					if (qtyma.subtract(qtyDiff).signum() != 0) {
						m_processMsg = "@M_AttributeSet_ID@ @IsMandatory@ (@Line@ #" + lines[i].getLine() +
								", @M_Product_ID@=" + product.getValue() + ")";
						return DocAction.STATUS_Invalid;
					}
				}
			}
		}
		setVolume(Volume);
		setWeight(Weight);

		if (!isReversal())	//	don't change reversal
		{
			createConfirmation();
		}

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		// Check if Order is Valid - load all C_Order_ID and replace/remove C_Order_ID if not valid
		if (getC_Order_ID() > 0) {
		    int[] orderIds = DB.getIDsEx(get_TrxName(), 
		    		" SELECT DISTINCT ol.C_Order_ID "
		    		+ " FROM M_InOutLine iol "
		    		+ " JOIN C_OrderLine ol ON (iol.C_OrderLine_ID=ol.C_OrderLine_ID) "
		    		+ " WHERE iol.M_InOut_ID=?", getM_InOut_ID());
		    if (orderIds.length == 1 && orderIds[0] != getC_Order_ID())
		        setC_Order_ID(orderIds[0]);
		    else if (orderIds.length > 1)
		        setC_Order_ID(0);
		}
		
		// Check if RMA is Valid - load all M_RMA_ID and replace/remove M_RMA_ID if not valid
		if (getM_RMA_ID() > 0) {
		    int[] rmaIds = DB.getIDsEx(get_TrxName(), 
		    		" SELECT DISTINCT rmal.M_RMA_ID "
		    		+ " FROM M_InOutLine iol "
		    		+ " JOIN M_RMALine rmal ON (iol.M_RMALine_ID=rmal.M_RMALine_ID) "
		    		+ " WHERE iol.M_InOut_ID=?", getM_InOut_ID());
		    if (rmaIds.length == 1 && rmaIds[0] != getM_RMA_ID())
		        setM_RMA_ID(rmaIds[0]);
		    else if (rmaIds.length > 1)
		        setM_RMA_ID(0);
		}
		
		m_justPrepared = true;
		if (!DOCACTION_Complete.equals(getDocAction()))
			setDocAction(DOCACTION_Complete);
		return DocAction.STATUS_InProgress;
	}	//	prepareIt

	/**
	 * Check if Document is Customer Return.
	 * @return True if Document is Customer Return
	 */
	public boolean isCustomerReturn() {
		MDocType doctype = MDocType.get(getC_DocType_ID());
		if(isSOTrx() && doctype.getDocBaseType().equals("MMR") && doctype.isSOTrx())
			return true;
		return false;
	}

	/**
	 * 	Approve Document
	 * 	@return true if success
	 */
	@Override
	public boolean  approveIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setIsApproved(true);
		return true;
	}	//	approveIt

	/**
	 * 	Reject Approval
	 * 	@return true if success
	 */
	@Override
	public boolean rejectIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setIsApproved(false);
		return true;
	}	//	rejectIt

	/**
	 * 	Complete Document
	 * 	@return new status (Complete, In Progress, Invalid, Waiting ..)
	 */
	@Override
	public String completeIt()
	{
		
		// ##################### Start: T20 ##################
		// sysnova
		int p_M_PriceList_ID = 0;
		int p_Inv_Bpartner_ID = 0;
		int AD_Orgbp_ID = 0;
		// end sysnova
		// ##################### End: T20 ####################

		// =================Start Ayesha @23/07/2020 for std cost
		Boolean isAutoInv = true;
		// =================End Ayesha @23/07/2020 for std cost
				
		//	Re-Check
		if (!m_justPrepared)
		{
			String status = prepareIt();
			m_justPrepared = false;
			if (!DocAction.STATUS_InProgress.equals(status))
				return status;
		}

		// Set the definite document number after completed (if needed)
		setDefiniteDocumentNo();

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		if (pendingCustomerConfirmations()) {
			m_processMsg = "@Open@: @M_InOutConfirm_ID@";
			return DocAction.STATUS_InProgress;
		}

		//	Implicit Approval
		if (!isApproved())
			approveIt();
		if (log.isLoggable(Level.INFO)) log.info(toString());
		
		if (!isReversal())
		{
			try {
				periodClosedCheckForBackDateTrx(null);
			} catch (PeriodClosedException e) {
				m_processMsg = e.getLocalizedMessage();
				return DocAction.STATUS_Invalid;
			}
		}
		
		//	Stock Coverage Check
		if (!isReversal() && !stockCoverageCheckForBackDateTrx(null))
		{
			m_processMsg = "@InsufficientStockCoverage@";
			return DocAction.STATUS_Invalid;
		}
			
		StringBuilder info = new StringBuilder();

		StringBuilder errors = new StringBuilder();
		//	For all lines
		MInOutLine[] lines = getLines(false);
		
		// =========ayesha for std cost
		Boolean isStdProduct = false;
		Boolean isLCProduct = false;
		// end
				
		for (int lineIndex = 0; lineIndex < lines.length; lineIndex++)
		{
			isStdProduct = false;
			
			MInOutLine sLine = lines[lineIndex];
			MProduct product = sLine.getProduct();

			try
			{
				// =================Start Ayesha @23/07/2020 for std cost
				/**
				 * Rifat Added For stop reverse when Batch Is closed
				 */
				if (!isSOTrx() && isReversal()) {
					if (sLine.get_ValueAsBoolean("isBatchclosing")) {
						m_processMsg = "Batch Already Closed. Line: " + sLine.getLine();
						return DOCSTATUS_Invalid;
					}
				}
				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
				MAcctSchema as = acctschemas[0];
				if (product != null && product.get_ID() > 1) {
					String costingMethod = product.getCostingMethod(as);
					if (costingMethod == null) {
						m_processMsg = "No Costing Method For Product: " + product.getValue() + "-" + product.getName();
						return DocAction.STATUS_Invalid;
					}
					if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
						isStdProduct = true;
						int M_AttributeSet_ID = product.getM_AttributeSet_ID();
						if (M_AttributeSet_ID < 1) {
							m_processMsg = "M_AttributeSet_ID setup Not Found For Product: " + product.getValue() + "-"
									+ product.getName() + " <br> Please contact with IT dept.";
							return DocAction.STATUS_Invalid;
						}
					}
				}

				MDocType dt2 = MDocType.get(getCtx(), getC_DocType_ID());
				if (!dt2.getName().equals("MM Returns")) {
					if (product != null && product.get_ID() > 1) {
						if (isStdProduct) {
							BigDecimal cost = getCurrentcost(sLine);
							if (cost.signum() != 1) {
								m_processMsg = "Product Standard Cost (Cost Element=Material) Not found. MR Line No: "
										+ sLine.getLine() + " [" + product.getValue() + "]";
								return DocAction.STATUS_Invalid;
							}
						}

						// if(!product.isItem() && !product.isAsset()){
						// m_processMsg = "Service Product Not allow during MR Complete. MR Line No: "+
						// sLine.getLine()+" [" + product.getValue() + "]";
						// return DocAction.STATUS_Invalid;
						// }
						if (sLine.getC_OrderLine_ID() == 0) {
							m_processMsg = "Could not Complete MR. C_OrderLine_ID not found for MR Line No: "
									+ sLine.getLine() + "[" + product.getValue() + "]";
							return DocAction.STATUS_Invalid;
						}
						if (product.isAsset()) { // rifat added 02 March 2022
							if (isLCProduct) {
								isAutoInv = false;
							}
						}
						if (!isSOTrx() && isAutoInv) {
							// MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(),
							// getAD_Client_ID());
							// MAcctSchema as = acctschemas[0];
							MOrderLine ol = (MOrderLine) sLine.getC_OrderLine();
							int mOrder_ID = ol.getC_Order_ID();// rifat added for get pricelist_ID
							MOrder mOrde = new MOrder(getCtx(), ol.getC_Order_ID(), get_TrxName());
							if (as.getC_Currency_ID() != mOrde.getC_Currency_ID()) {
								isAutoInv = false;
							}
							if (!ol.get_ValueAsBoolean("NoOtherCost")) {
								isAutoInv = false;
							}

						}
					} else {
						sLine.set_Value("isBatchclosing", true); // for charge
						if (!sLine.save()) {
							m_processMsg = CLogger.retrieveErrorString(
									"Could not save isBatchclosing. lineNo: " + ((lineIndex * 10) + 1));
							return DocAction.STATUS_Invalid;
						}
					}
				}
				if (isSOTrx()) {
					sLine.set_Value("isBatchclosing", true);
					if (!sLine.save()) {
						m_processMsg = CLogger.retrieveErrorString(
								"Could not save isBatchclosing. lineNo: " + ((lineIndex * 10) + 1));
						return DocAction.STATUS_Invalid;
					}
				}
				// =================end Ayesha @23/07/2020 for std cost

				// ##################### Start: T20 ##################

				/**
				 * shyamal@sysnova.com on 26-10-2017:non inventory items can not be MR
				 */
				//if(!product.isStocked() && !product.isAsset()) { // rifat Added . Mail : Re: Mismatch in standard costing of product assets. Date 26 Nov 2024
				if(!product.isStocked() && !product.isAsset() && !isSOTrx()) {
					String msg = "Non Stocked Product are not allowed for MR " + product.getValue()
					+ "-" + product.getName();
					m_processMsg = msg;
					return DocAction.STATUS_Invalid;
				}// rifat End 26 Nov 2024
				if (sLine.getM_Product_ID() > 0 && MProduct.PRODUCTTYPE_Asset.equals(product.getProductType()) ) {

				} else if (sLine.getM_Product_ID() > 0 && !MProduct.PRODUCTTYPE_Item.equals(product.getProductType())) {
					String msg = "Non inventory products(Service,Expense) are not allowed for MR " + product.getValue()
							+ "-" + product.getName();
					m_processMsg = msg;
					return DocAction.STATUS_Invalid;
				}
				// end Shyamal
				// ##################### End: T20 ####################
				/**
				 * Rifat added 01 Dec 2024
				 * Mail: Re: User can receive a different product in MR instead of the purchased product.
				 */
				if(sLine.getC_OrderLine().getM_Product_ID() != sLine.getM_Product_ID()) {
					if (sLine.getC_OrderLine().getM_Product_ID() != 0 && sLine.getM_Product_ID()>1)
					{
						boolean found=findref_m_product(sLine.getC_OrderLine().getM_Product_ID(),product.get_ID());
						if(!found)
						{
							MProduct SLproduct = MProduct.get (getCtx(), sLine.getC_OrderLine().getM_Product_ID());
							String msg = "The purchased product and the received product must either be identical or belong to the same hierarchy/tree"
									+ ". Material receipt product" + product.getValue()+ "-" + product.getName()
									+ ". Sales Order product" + SLproduct.getValue()+ "-" + SLproduct.getName();
							m_processMsg = msg;
							return DocAction.STATUS_Invalid;
						}					
					}else {
						if (sLine.getC_OrderLine().getM_Product_ID()<1) {
							MProduct SLproduct = MProduct.get (getCtx(), sLine.getC_OrderLine().getM_Product_ID());
							String msg = " Sales Order Product Not Found. Line: "+sLine.getC_OrderLine().getLine()
									+ ". Sales Order product" + SLproduct.getValue()+ "-" + SLproduct.getName();
							m_processMsg = msg;
							return DocAction.STATUS_Invalid;
						}
						if (sLine.getM_Product_ID()<1) {
							String msg = " Material receipt Product Not Found. Line: "+sLine.getLine()
							+ ". Material receipt product" + product.getValue()+ "-" + product.getName();
							m_processMsg = msg;
							return DocAction.STATUS_Invalid;
						}
						
					}
				}
				
				// Rifat End 01 Dec 2024
				
				//	Qty & Type
				String MovementType = getMovementType();
				BigDecimal Qty = sLine.getMovementQty();
				if (MovementType.charAt(1) == '-')	//	C- Customer Shipment - V- Vendor Return
					Qty = Qty.negate();
	
				// ##################### Start: T20 ####################

				BigDecimal QtySO = Env.ZERO;
				BigDecimal QtyPO = Env.ZERO;

				// ##################### End: T20 ####################
				
				//	Update Order Line
				MOrderLine oLine = null;
				
				// sysnova
				MOrder mOrde = null;
				MBPartner mBPartner = null;
				// end sysnova
				
				if (sLine.getC_OrderLine_ID() != 0)
				{
					oLine = new MOrderLine (getCtx(), sLine.getC_OrderLine_ID(), get_TrxName());
					
					// ##################### Start: T20 ##################

					// Code added by sysnova
					/**
					 * Landed cost calculation for Average Invoice Costing Method
					 * 
					 * @Mail: Landed cost calculation_Draft (Revised)
					 * @Date: 14 May 2019
					 * @author Rifat
					 * 
					 */
					if (getC_Order().getC_DocType_ID() > 0) {
						MDocType dt = MDocType.get(getCtx(), getC_Order().getC_DocType_ID());
						if (dt.getName().equals("L/C Purchase Order")) {
							isLCProduct = true; // ayesha for std cost
							MOrder order = new MOrder(Env.getCtx(), getC_Order_ID(), get_TrxName());
							String retValue = LandedCostForAvgCost.getIssettlement(order, get_TrxName());
							if (retValue.compareTo("@OK@") != 0) {
								m_processMsg = retValue;
								return DocAction.STATUS_Invalid;
							}
							boolean issettele = LandedCostForAvgCost.getIssettlementBOL(get_ValueAsInt("T_Inv_ID"), get_TrxName());
							if (!issettele) {
								return "Bill Of Ladding Not settled.";
							}
						}
					}
					
					/**
					 * Rifat added 12 jun 2022
					 * TDS/VDS for Service/ product code
					 * Mail: Product, Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
					 */
					if (!isSOTrx() ) {

						int TDSCount=0;
						int VDSCount=0;
						boolean TDSexempted=oLine.get_ValueAsBoolean("TDSexempted");
						boolean TDSIncluding=oLine.get_ValueAsBoolean("TDSIncluding");
						boolean TDSexcluding=oLine.get_ValueAsBoolean("TDSexcluding");
						if(TDSIncluding){
							
							TDSCount++;
						}
						if(TDSexcluding){
							
							TDSCount++;
						}
						if(TDSCount==1){
							if (oLine.getM_Product_ID() != 0){
								boolean isTDS=findProductTDS(oLine.getM_Product_ID());
								if(!isTDS){
									MProduct m_prod =  MProduct.get (getCtx(), oLine.getM_Product_ID());
									String retValue= "TDS Not Setup In This Product: "+m_prod.getValue()+"-"+m_prod.getName()+"."
											+ " Line: "+oLine.getLine();
									m_processMsg = retValue;
									return DocAction.STATUS_Invalid;
								}
							}
						}
						if(TDSexempted){
							TDSCount++;
						}
						
						if(TDSCount==0){
							MProduct m_prod =  MProduct.get (getCtx(), oLine.getM_Product_ID());
							String retValue= "TDS Not Selected In Purchase OrderLine For  This Product: "+m_prod.getValue()+"-"+m_prod.getName()+"."
									+ " Line: "+oLine.getLine();
							m_processMsg = retValue;
							return DocAction.STATUS_Invalid;
						}
						else if(TDSCount>1){
							MProduct m_prod =  MProduct.get (getCtx(), oLine.getM_Product_ID());
							String retValue= "Multiple TDS Selection Not Allowed In Purchase OrderLine For  This Product: "+m_prod.getValue()+"-"+m_prod.getName()+"."
									+ " Line: "+oLine.getLine();
							m_processMsg = retValue;
							return DocAction.STATUS_Invalid;
						}
						
						boolean VDSexcluding=oLine.get_ValueAsBoolean("VDSexcluding");
						boolean VDSexempted=oLine.get_ValueAsBoolean("VDSexempted");
						boolean VDSIncluding=oLine.get_ValueAsBoolean("VDSIncluding");
						if(VDSexcluding){
							VDSCount++;
						}
						if(VDSIncluding){
							VDSCount++;
						}
						if(VDSCount==1){
							if (oLine.getM_Product_ID() != 0){
								String VatRate=oLine.get_ValueAsString("VATRate");
								BigDecimal vatrate=Env.ZERO;
								try {
									vatrate=new BigDecimal(""+VatRate);
								}catch (Exception e) {
									MProduct m_prod =  MProduct.get (getCtx(), oLine.getM_Product_ID());
									String retValue= "VAT Rate Not Selected In Purchase OrderLine For  This Product: "+m_prod.getValue()+"-"+m_prod.getName()+"."
											+ " Line: "+oLine.getLine();
									m_processMsg = retValue;
									return DocAction.STATUS_Invalid;
								}
							}
						}
						if(VDSexempted){
							VDSCount++;
						}
						if(VDSCount==0){
							MProduct m_prod =  MProduct.get (getCtx(), oLine.getM_Product_ID());
							String retValue= "VDS Not Selected In Purchase OrderLine For  This Product: "+m_prod.getValue()+"-"+m_prod.getName()+"."
									+ " Line: "+oLine.getLine();
							m_processMsg = retValue;
							return DocAction.STATUS_Invalid;
						}
						else if(VDSCount>1){
							MProduct m_prod =  MProduct.get (getCtx(), oLine.getM_Product_ID());
							String retValue= "Multiple VDS Selection Not Allowed In Purchase OrderLine For  This Product: "+m_prod.getValue()+"-"+m_prod.getName()+"."
									+ " Line: "+oLine.getLine();
							m_processMsg = retValue;
							return DocAction.STATUS_Invalid;
						}
					}
					//Rifat end
					
					
					// Landed cost calculation End
					int mOrder_ID = oLine.getC_Order_ID();// rifat added for get pricelist_ID
					mOrde = new MOrder(getCtx(), oLine.getC_Order_ID(), get_TrxName());// rifat added for get
																						// pricelist_ID
					mBPartner = new MBPartner(getCtx(), mOrde.getC_BPartner_ID(), get_TrxName());
					AD_Orgbp_ID = mBPartner.getAD_OrgBP_ID_Int();
					p_M_PriceList_ID = mOrde.getM_PriceList_ID();
					// added on 05 Dec 13 by shusmita
					try {
						p_Inv_Bpartner_ID = mOrde.getBill_BPartner_ID(); // added on 05 Dec 13 to get invoice partner
						if (p_Inv_Bpartner_ID == 0) {
							p_Inv_Bpartner_ID = mOrde.getC_BPartner_ID();
						}
					} catch (Exception e) {
						// TODO: handle exception
						p_Inv_Bpartner_ID = mOrde.getC_BPartner_ID();
					}
					// end Code added by sysnova

					// ##################### End: T20 ####################
					
					if (log.isLoggable(Level.FINE)) log.fine("OrderLine - Reserved=" + oLine.getQtyReserved()
						+ ", Delivered=" + oLine.getQtyDelivered());
					
					// ##################### Start: T20 ####################

					if (isSOTrx())
						QtySO = sLine.getMovementQty();
					else
						QtyPO = sLine.getMovementQty();

					// ##################### End: T20 ####################
				}
				boolean orderClosed = oLine != null && DocAction.STATUS_Closed.equals(oLine.getParent().getDocStatus());
				
	            // Load RMA Line
	            MRMALine rmaLine = null;
	
	            if (sLine.getM_RMALine_ID() != 0)
	            {
	                rmaLine = new MRMALine(getCtx(), sLine.getM_RMALine_ID(), get_TrxName());
	            }
	
				if (log.isLoggable(Level.INFO)) log.info("Line=" + sLine.getLine() + " - Qty=" + sLine.getMovementQty());
	
				//	Stock Movement - Counterpart MOrder.reserveStock
				if (product != null
					&& product.isStocked() )
				{
					//Ignore the Material Policy when is Reverse Correction
					if(!isReversal())
					{
						BigDecimal movementQty = sLine.getMovementQty();
						BigDecimal qtyOnLineMA = MInOutLineMA.getManualQty(sLine.getM_InOutLine_ID(), get_TrxName());
	
						if (   (movementQty.signum() != 0 && qtyOnLineMA.signum() != 0 && movementQty.signum() != qtyOnLineMA.signum()) // must have same sign
							|| (qtyOnLineMA.abs().compareTo(movementQty.abs())>0)) { // compare absolute values
							// More then line qty on attribute tab for line 10
							m_processMsg = "@Over_Qty_On_Attribute_Tab@ " + sLine.getLine();
							return DOCSTATUS_Invalid;
						}
						
						checkMaterialPolicy(sLine,movementQty.subtract(qtyOnLineMA));
					}
	
					log.fine("Material Transaction");
					MTransaction mtrx = null;
					
					if (!isReversal()) 
					{
						if (oLine != null) 
						{
							BigDecimal toDelivered = oLine.getQtyOrdered()
									.subtract(oLine.getQtyDelivered());
							if (toDelivered.signum() < 0) // IDEMPIERE-2889
								toDelivered = Env.ZERO;
						}
					} 
					
					BigDecimal storageReservationToUpdate = sLine.getMovementQty();
					if (oLine != null)
					{
						if (!isReversal()) 
						{
							if (storageReservationToUpdate.compareTo(oLine.getQtyReserved()) > 0) 
								storageReservationToUpdate = oLine.getQtyReserved();
						}
						else
						{
							BigDecimal tmp = storageReservationToUpdate.negate().add(oLine.getQtyReserved());
							if (tmp.compareTo(oLine.getQtyOrdered()) > 0)
								storageReservationToUpdate = oLine.getQtyOrdered().subtract(oLine.getQtyReserved());
						}
					}
					
					//
					if (sLine.getM_AttributeSetInstance_ID() == 0)
					{
						MInOutLineMA mas[] = MInOutLineMA.get(getCtx(),
							sLine.getM_InOutLine_ID(), get_TrxName());
						for (int j = 0; j < mas.length; j++)
						{
							MInOutLineMA ma = mas[j];
							BigDecimal QtyMA = ma.getMovementQty();
							if (MovementType.charAt(1) == '-')	//	C- Customer Shipment - V- Vendor Return
								QtyMA = QtyMA.negate();
	
							if (product != null && QtyMA.signum() < 0 && MovementType.equals(MOVEMENTTYPE_CustomerShipment) && ma.getM_AttributeSetInstance_ID() > 0
								&& oLine != null && oLine.getM_AttributeSetInstance_ID()==0 && !ma.isAutoGenerated() && !isReversal()) 
							{
								String status = moveOnHandToShipmentASI(product, sLine.getM_Locator_ID(), ma.getM_AttributeSetInstance_ID(), QtyMA.negate(), ma.getDateMaterialPolicy(), 
										sLine.get_ID(), false, get_TrxName());
								if (status != null)
									return status;
							}
							
							//	Update Storage - see also Match.createMatchRecord
							
							//
							
							// =================Start Ayesha @23/07/2020 for std cost
							/**************** MI-0001 ****************************/
							/**
							 * Blocked Original
							 * 
							if (!MStorageOnHand.add(getCtx(),
								sLine.getM_Locator_ID(),
								sLine.getM_Product_ID(),
								ma.getM_AttributeSetInstance_ID(),
								QtyMA,ma.getDateMaterialPolicy(),
								get_TrxName()))
							{
								String lastError = CLogger.retrieveErrorString("");
								m_processMsg = "Cannot correct Inventory OnHand (MA) [" + product.getValue() + "] - " + lastError;
								return DocAction.STATUS_Invalid;
							}
							 */
							if (!isSOTrx() && (!isLCProduct && product.isItem() && isStdProduct))// only for std product
							{
								
								if (!MStorageOnHand.addNotClosingQty(getCtx(), getM_Warehouse_ID(),
										sLine.getM_Locator_ID(), sLine.getM_Product_ID(),
										ma.getM_AttributeSetInstance_ID(), QtyMA, ma.getDateMaterialPolicy(),
										get_TrxName())) {
									String lastError = CLogger.retrieveErrorString("");
									m_processMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - "
											+ lastError;
									m_processMsg = m_processMsg
											+ " Inventory is already negative or will be negative after this transaction";
									return DocAction.STATUS_Invalid;
								}
							} else {
								if (!MStorageOnHand.add(getCtx(),
										sLine.getM_Locator_ID(),
										sLine.getM_Product_ID(),
										ma.getM_AttributeSetInstance_ID(),
										QtyMA,ma.getDateMaterialPolicy(),
										get_TrxName())) {
									String lastError = CLogger.retrieveErrorString("");
									m_processMsg = "Cannot correct Inventory OnHand (MA) [" + product.getValue() + "] - " + lastError;
									m_processMsg = m_processMsg
											+ "Inventory is already negative or will be negative after this transaction";
									return DocAction.STATUS_Invalid;
								}
								
								sLine.set_Value("isBatchclosing", true);
								if (!sLine.save()) {
									m_processMsg = CLogger.retrieveErrorString(
											"Could not save isBatchclosing. lineNo: " + ((lineIndex * 10) + 1));
									return DocAction.STATUS_Invalid;
								}
							}
							// Rifat end
							// =================end Ayesha @23/07/2020 for std cost
							
														
							//	Create Transaction
							mtrx = new MTransaction (getCtx(), sLine.getAD_Org_ID(),
								MovementType, sLine.getM_Locator_ID(),
								sLine.getM_Product_ID(), ma.getM_AttributeSetInstance_ID(),
								QtyMA, getMovementDate(), get_TrxName());
							mtrx.setM_InOutLine_ID(sLine.getM_InOutLine_ID());
							if (!mtrx.save())
							{
								m_processMsg = "Could not create Material Transaction (MA) [" + product.getValue() + "]";
								return DocAction.STATUS_Invalid;
							}
							
							if (product != null && QtyMA.signum() > 0 && MovementType.equals(MOVEMENTTYPE_CustomerShipment) && ma.getM_AttributeSetInstance_ID() > 0
									&& oLine != null && oLine.getM_AttributeSetInstance_ID()==0 && !ma.isAutoGenerated() && isReversal()) 
							{
								String status = moveOnHandToShipmentASI(product, sLine.getM_Locator_ID(), ma.getM_AttributeSetInstance_ID(), QtyMA.negate(), ma.getDateMaterialPolicy(), 
										sLine.get_ID(), true, get_TrxName());
								if (status != null)
									return status;
							}
						}
												
						if (oLine!=null && mtrx!=null && !orderClosed && 
						   ((!isReversal() && oLine.getQtyReserved().signum() > 0) || (isReversal() && oLine.getQtyOrdered().signum() > 0)))
						{					
							if (sLine.getC_OrderLine_ID() != 0 && oLine.getM_Product_ID() > 0)
							{
								IReservationTracer tracer = null;
								IReservationTracerFactory factory = Core.getReservationTracerFactory();
								if (factory != null) {
									tracer = factory.newTracer(getC_DocType_ID(), getDocumentNo(), sLine.getLine(), 
											sLine.get_Table_ID(), sLine.get_ID(), oLine.getM_Warehouse_ID(), 
											oLine.getM_Product_ID(), oLine.getM_AttributeSetInstance_ID(), isSOTrx(), 
											get_TrxName());
								}
								if (!MStorageReservation.add(getCtx(), oLine.getM_Warehouse_ID(),
										oLine.getM_Product_ID(),
										oLine.getM_AttributeSetInstance_ID(),
										storageReservationToUpdate.negate(),
										isSOTrx(),
										get_TrxName(), tracer))
								{
									String lastError = CLogger.retrieveErrorString("");
									m_processMsg = "Cannot correct Inventory " + (isSOTrx()? "Reserved" : "Ordered") + " (MA) - [" + product.getValue() + "] - " + lastError;
									return DocAction.STATUS_Invalid;
								}
							}
						}
						
						// ##################### Start: T20 ##################

						// added by sysnova (not in fresh343 and also 360)
						/**
						 * Code block by shyamal on 18-11-14: When product has no attribute, costdetail
						 * is created at the time of complete with a default attributesetinstance. after
						 * posting costdetail is updated again, then search with product attribute zero
						 * in costdetail but not found and again create one more costdetail entry with
						 * Zero attribute. Now Costdetail will create same as product attribute at the
						 * time of posting according to attribute (if no attribute then zero else with
						 * attribute) AND for 3.6 costdetail is updated gain after posting updated by
						 * shyamal 18-06-16: instead of ma.getM_AttributeSetInstance_ID() set
						 * sLine.getM_AttributeSetInstance_ID() to set shipment line attribute
						 */
						/// String msg = createCostDetail(sLine, ma.getM_AttributeSetInstance_ID(),
						/// QtyMA);
						// ============by ayesha for std cost
						/*
						 * rifat block for Landed cost Date 03 Nov 2021 String msg =
						 * createCostDetail(sLine, sLine.getM_AttributeSetInstance_ID(), Qty); if (msg
						 * != null && msg.trim().length() > 0) { m_processMsg = msg; return
						 * DocAction.STATUS_Invalid; } //end added by sysnova
						 */
						/**
						 * Added for Landed cost Date 03 Nov 2021
						 */
						if (oLine != null && oLine.getC_OrderLine_ID() > 1 && !isSOTrx()) {
							if (getC_Order().getC_DocType_ID() > 0) {
								dt2 = MDocType.get(getCtx(), getC_Order().getC_DocType_ID());
								if (dt2.getName().equals("L/C Purchase Order") && (product.isStocked()|| product.isAsset())) {
									if (isStdProduct) {
										String retValue = LandedCostForAvgCost.createMRCostDetail(sLine, get_TrxName());
										if (retValue.compareTo("@OK@") != 0) {
											m_processMsg = retValue;
											return DocAction.STATUS_Invalid;
										}
									} else {
										String retValue = LandedCostForAvgCost.createMRCostDetailForAvg(sLine, get_TrxName());
										if (retValue.compareTo("@OK@") != 0) {
											m_processMsg = retValue;
											return DocAction.STATUS_Invalid;
										}
									}

								} else {
									String msg = createCostDetail(sLine, sLine.getM_AttributeSetInstance_ID(), Qty);
									if (msg != null && msg.trim().length() > 0) {
										m_processMsg = msg;
										return DocAction.STATUS_Invalid;
									}
								}
							}
						} else {
							String msg = createCostDetail(sLine, sLine.getM_AttributeSetInstance_ID(), Qty);
							if (msg != null && msg.trim().length() > 0) {
								m_processMsg = msg;
								return DocAction.STATUS_Invalid;
							}
						}
						// Rifat end
						// end ayesha for std cost

						// ##################### End: T20 ####################
						
					}

					if (mtrx == null)
					{
						if (product != null  && MovementType.equals(MOVEMENTTYPE_CustomerShipment) && sLine.getM_AttributeSetInstance_ID() > 0 && Qty.signum() < 0
							&& oLine != null && oLine.getM_AttributeSetInstance_ID()==0 && !isReversal()) 
						{
							String status = moveOnHandToShipmentASI(product, sLine.getM_Locator_ID(), sLine.getM_AttributeSetInstance_ID(), Qty.negate(), null, sLine.get_ID(), false, get_TrxName());
							if (status != null)
								return status;
						}
						
						Timestamp dateMPolicy= null;
						BigDecimal pendingQty = Qty;
						if (pendingQty.signum() < 0) {  // taking from inventory
							MStorageOnHand[] storages = MStorageOnHand.getWarehouse(getCtx(), 0,
									sLine.getM_Product_ID(), sLine.getM_AttributeSetInstance_ID(), null,
									MClient.MMPOLICY_FiFo.equals(product.getMMPolicy()), false,
									sLine.getM_Locator_ID(), get_TrxName());
							for (MStorageOnHand storage : storages) {
								if (pendingQty.signum() == 0)
									break;
								if (storage.getQtyOnHand().compareTo(pendingQty.negate()) >= 0) {
									dateMPolicy = storage.getDateMaterialPolicy();
									break;
								} else if (storage.getQtyOnHand().signum() > 0) {
									BigDecimal onHand = storage.getQtyOnHand();
									// this locator has less qty than required, ship all qtyonhand and iterate to next locator
									
									// =================Start Ayesha @23/07/2020 for std cost
									/**************** MI-0001 ****************************/
									if (!isSOTrx())// only for purchase
									{	//!isSOTrx() && (!isLCProduct && product.isItem() && isStdProduct)
										if (isLCProduct || !isStdProduct) {
											if (!MStorageOnHand.add(getCtx(), 
													sLine.getM_Locator_ID(),
													sLine.getM_Product_ID(),
													sLine.getM_AttributeSetInstance_ID(),
													onHand.negate(),storage.getDateMaterialPolicy(),get_TrxName())) {
												String lastError = CLogger.retrieveErrorString("");
												m_processMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - "
														+ lastError;
												m_processMsg = m_processMsg
														+ " Inventory is already negative or will be negative after this transaction";
												return DocAction.STATUS_Invalid;
											}
											sLine.set_Value("isBatchclosing", true);
											if (!sLine.save()) {
												m_processMsg = CLogger.retrieveErrorString(
														"Could not save isBatchclosing. lineNo: " + ((lineIndex * 10) + 1));
												return DocAction.STATUS_Invalid;
											}
										} else {
											if (!MStorageOnHand.addNotClosingQty(getCtx(), getM_Warehouse_ID(),
													sLine.getM_Locator_ID(), sLine.getM_Product_ID(),
													sLine.getM_AttributeSetInstance_ID(), onHand.negate()
													, storage.getDateMaterialPolicy(), get_TrxName())) {
												String lastError = CLogger.retrieveErrorString("");
												m_processMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - "
														+ lastError;
												m_processMsg = m_processMsg
														+ " Inventory is already negative or will be negative after this transaction";
												return DocAction.STATUS_Invalid;
											}
										}
									} else {
										if (!MStorageOnHand.add(getCtx(), 
												sLine.getM_Locator_ID(),
												sLine.getM_Product_ID(),
												sLine.getM_AttributeSetInstance_ID(),
												onHand.negate(),storage.getDateMaterialPolicy(),get_TrxName())) {
											String lastError = CLogger.retrieveErrorString("");
											m_processMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - "
													+ lastError;
											m_processMsg = m_processMsg
													+ " Inventory is already negative or will be negative after this transaction";
											return DocAction.STATUS_Invalid;
										}
									}
									/*									
									if (!MStorageOnHand.add(getCtx(), 
											sLine.getM_Locator_ID(),
											sLine.getM_Product_ID(),
											sLine.getM_AttributeSetInstance_ID(),
											onHand.negate(),storage.getDateMaterialPolicy(),get_TrxName()))
									{
										String lastError = CLogger.retrieveErrorString("");
										m_processMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - " + lastError;
										return DocAction.STATUS_Invalid;
									}
									*/
									
									pendingQty = pendingQty.add(onHand);
								}
							}

							if (dateMPolicy == null && storages.length > 0)
								dateMPolicy = storages[0].getDateMaterialPolicy();
						}
	
						if (dateMPolicy == null && product.getM_AttributeSet_ID() > 0) {
							MAttributeSet as1 = MAttributeSet.get(getCtx(), product.getM_AttributeSet_ID()); //
							if (as1.isUseGuaranteeDateForMPolicy()) {
								MAttributeSetInstance asi = new MAttributeSetInstance(getCtx(), sLine.getM_AttributeSetInstance_ID(), get_TrxName());
								if (asi != null && asi.getGuaranteeDate() != null) {
									dateMPolicy = asi.getGuaranteeDate();
								}
							}
						}

						if (dateMPolicy == null)
							dateMPolicy = getMovementDate();						
						
						// =================Start Ayesha @23/07/2020 for std cost
						/**************** MI-0001 ****************************/
						if (!isSOTrx())// only for purchase
						{	//!isSOTrx() && (!isLCProduct && product.isItem() && isStdProduct)
							if (isLCProduct || !isStdProduct) {
								if (pendingQty.signum() != 0 &&
										!MStorageOnHand.add(getCtx(), 
												sLine.getM_Locator_ID(),
												sLine.getM_Product_ID(),
												sLine.getM_AttributeSetInstance_ID(),
												pendingQty,dateMPolicy,get_TrxName())) {
									String lastError = CLogger.retrieveErrorString("");
									m_processMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - "
											+ lastError;
									m_processMsg = m_processMsg
											+ " Inventory is already negative or will be negative after this transaction";
									return DocAction.STATUS_Invalid;
								}
								sLine.set_Value("isBatchclosing", true);
								if (!sLine.save()) {
									m_processMsg = CLogger.retrieveErrorString(
											"Could not save isBatchclosing. lineNo: " + ((lineIndex * 10) + 1));
									return DocAction.STATUS_Invalid;
								}
							} else {
								if (pendingQty.signum() != 0 &&
										!MStorageOnHand.addNotClosingQty(getCtx(), getM_Warehouse_ID(),
										sLine.getM_Locator_ID(), sLine.getM_Product_ID(),
										sLine.getM_AttributeSetInstance_ID(), pendingQty
										, dateMPolicy, get_TrxName())) {
									String lastError = CLogger.retrieveErrorString("");
									m_processMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - "
											+ lastError;
									m_processMsg = m_processMsg
											+ " Inventory is already negative or will be negative after this transaction";
									return DocAction.STATUS_Invalid;
								}
							}
						} else {
							if (pendingQty.signum() != 0 &&
									!MStorageOnHand.add(getCtx(), 
											sLine.getM_Locator_ID(),
											sLine.getM_Product_ID(),
											sLine.getM_AttributeSetInstance_ID(),
											pendingQty,dateMPolicy,get_TrxName())) {
								String lastError = CLogger.retrieveErrorString("");
								m_processMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - "
										+ lastError;
								m_processMsg = m_processMsg
										+ " Inventory is already negative or will be negative after this transaction";
								return DocAction.STATUS_Invalid;
							}
						}
						
						/*
						//						Fallback: Update Storage - see also Match.createMatchRecord
						if (pendingQty.signum() != 0 &&
							!MStorageOnHand.add(getCtx(), 
							sLine.getM_Locator_ID(),
							sLine.getM_Product_ID(),
							sLine.getM_AttributeSetInstance_ID(),
							pendingQty,dateMPolicy,get_TrxName()))
						{
							String lastError = CLogger.retrieveErrorString("");
							m_processMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - " + lastError;
							return DocAction.STATUS_Invalid;
						}
						*/
						
						if (oLine!=null && oLine.getM_Product_ID() > 0 && !orderClosed &&
							((!isReversal() && oLine.getQtyReserved().signum() > 0) || (isReversal() && oLine.getQtyOrdered().signum() > 0)))  
						{
							IReservationTracer tracer = null;
							IReservationTracerFactory factory = Core.getReservationTracerFactory();
							if (factory != null) {
								tracer = factory.newTracer(getC_DocType_ID(), getDocumentNo(), sLine.getLine(), 
										sLine.get_Table_ID(), sLine.get_ID(), oLine.getM_Warehouse_ID(), 
										oLine.getM_Product_ID(), oLine.getM_AttributeSetInstance_ID(), isSOTrx(), 
										get_TrxName());
							}
							if (!MStorageReservation.add(getCtx(), oLine.getM_Warehouse_ID(),
									oLine.getM_Product_ID(),
									oLine.getM_AttributeSetInstance_ID(),
									storageReservationToUpdate.negate(), isSOTrx(), get_TrxName(), tracer))
							{
								m_processMsg = "Cannot correct Inventory Reserved " + (isSOTrx()? "Reserved [" :"Ordered [") + product.getValue() + "]";
								return DocAction.STATUS_Invalid;
							}
						}
						
						//	FallBack: Create Transaction
						mtrx = new MTransaction (getCtx(), sLine.getAD_Org_ID(),
							MovementType, sLine.getM_Locator_ID(),
							sLine.getM_Product_ID(), sLine.getM_AttributeSetInstance_ID(),
							Qty, getMovementDate(), get_TrxName());
						mtrx.setM_InOutLine_ID(sLine.getM_InOutLine_ID());
						if (!mtrx.save())
						{
							m_processMsg = CLogger.retrieveErrorString("Could not create Material Transaction [" + product.getValue() + "]");
							return DocAction.STATUS_Invalid;
						}
						
						if (product != null  && MovementType.equals(MOVEMENTTYPE_CustomerShipment) && sLine.getM_AttributeSetInstance_ID() > 0 && Qty.signum() > 0
							&& oLine != null && oLine.getM_AttributeSetInstance_ID()==0 && isReversal()) 
						{
							String status = moveOnHandToShipmentASI(product, sLine.getM_Locator_ID(), sLine.getM_AttributeSetInstance_ID(), Qty.negate(), getMovementDate(), sLine.get_ID(), true, get_TrxName());
							if (status != null)
								return status;
						}
						
						// ##################### Start: T20 ##################

						// added by sysnova (not in fresh343 and also 360)
						/**
						 * Code block by shyamal on 18-11-14: When product has no attribute, costdetail
						 * is created at the time of complete with a default attributesetinstance. after
						 * posting costdetail is updated again, then search with product attribute zero
						 * in costdetail but not found and again create one more costdetail entry with
						 * Zero attribute. Now Costdetail will create same as product attribute at the
						 * time of posting according to attribute (if no attribute then zero else with
						 * attribute) AND for 3.6 costdetail is updated gain after posting
						 */
						/*
						 * Rifat blocked for Landed cost Date 03 Nov 2021
						 * 
						 *
						 * String msg = createCostDetail(sLine, sLine.getM_AttributeSetInstance_ID(),
						 * Qty); if (msg != null && msg.trim().length() > 0) { m_processMsg = msg;
						 * return DocAction.STATUS_Invalid; }
						 */
						// end added by sysnova

						/**
						 * Landed cost calculation for Std Costing Method Date 03 Nov 2021
						 */
						if (oLine != null && oLine.getC_OrderLine_ID() > 1 && !isSOTrx()) {
							if (getC_Order().getC_DocType_ID() > 0) {
								dt2 = MDocType.get(getCtx(), getC_Order().getC_DocType_ID());
								if (dt2.getName().equals("L/C Purchase Order") && (product.isStocked()|| product.isAsset())) {
									if (isStdProduct) {
										String retValue = LandedCostForAvgCost.createMRCostDetail(sLine, get_TrxName());
										if (retValue.compareTo("@OK@") != 0) {
											m_processMsg = retValue;
											return DocAction.STATUS_Invalid;
										}
									} else {
										String retValue = LandedCostForAvgCost.createMRCostDetailForAvg(sLine, get_TrxName());
										if (retValue.compareTo("@OK@") != 0) {
											m_processMsg = retValue;
											return DocAction.STATUS_Invalid;
										}
									}
								} else {
									String msg = createCostDetail(sLine, sLine.getM_AttributeSetInstance_ID(), Qty);
									if (msg != null && msg.trim().length() > 0) {
										m_processMsg = msg;
										return DocAction.STATUS_Invalid;
									}
								}
							}
						} else {
							String msg = createCostDetail(sLine, sLine.getM_AttributeSetInstance_ID(), Qty);
							if (msg != null && msg.trim().length() > 0) {
								m_processMsg = msg;
								return DocAction.STATUS_Invalid;
							}
						} // rifat end

						// ##################### End: T20 ####################
					}
					
					// ##################### Start: T20 ##################

					/**
					 * Landed cost calculation for Average Invoice Costing Method
					 * 
					 * @Mail: Landed cost calculation_Draft (Revised)
					 * @Date: 14 May 2019
					 * @author Rifat Rifat block for std cost Date 07 Nov 2021
					 * 
					 *         //shyamal added on: 14-02-21 if(oLine==null) {} //end shyamal also
					 *         added else before if else if(oLine.getC_OrderLine_ID()>1 &&
					 *         !isSOTrx()){ if(getC_Order().getC_DocType_ID()>0){ MDocType dt =
					 *         MDocType.get(getCtx(), getC_Order().getC_DocType_ID()); if
					 *         (dt.getName().equals("L/C Purchase Order") && product.isStocked()){
					 *         String
					 *         retValue=LandedCostForAvgCost.createMRCostDetail(sLine,get_TrxName());
					 *         if(retValue.compareTo("@OK@")!=0) { m_processMsg = retValue; return
					 *         DocAction.STATUS_Invalid; } } } }
					 */// Landed cost calculation

					// ##################### End: T20 ####################
				}	//	stock movement
	
				/**
				 * Rifat Added 30 july 2024
				 * Add Asset cost details
				 */
				if (oLine != null && oLine.getC_OrderLine_ID() > 1 && !isSOTrx()) {
					if (getC_Order().getC_DocType_ID() > 0) {
						dt2 = MDocType.get(getCtx(), getC_Order().getC_DocType_ID());
						if (dt2.getName().equals("L/C Purchase Order") && product.isAsset()) {
							if (isStdProduct) {
								String retValue = LandedCostForAvgCost.createMRCostDetail(sLine, get_TrxName());
								if (retValue.compareTo("@OK@") != 0) {
									m_processMsg = retValue;
									return DocAction.STATUS_Invalid;
								}
							} else {
								String retValue = LandedCostForAvgCost.createMRCostDetailForAvg(sLine, get_TrxName());
								if (retValue.compareTo("@OK@") != 0) {
									m_processMsg = retValue;
									return DocAction.STATUS_Invalid;
								}
							}
						}
					}
				}
				// rifat end 30 july
				
				//	Correct Order Line
				if (product != null && oLine != null && !orderClosed)		//	other in Match.createMatchRecord
				{
					if (oLine.getQtyOrdered().signum() >= 0)
					{
						oLine.setQtyReserved(oLine.getQtyReserved().subtract(sLine.getMovementQty()));

						if (oLine.getQtyReserved().signum() == -1)
							oLine.setQtyReserved(Env.ZERO);
						else if (oLine.getQtyDelivered().compareTo(oLine.getQtyOrdered()) > 0)
							oLine.setQtyReserved(Env.ZERO);
					}
				}
	
				//	Update Sales Order Line
				if (oLine != null)
				{
					if (isSOTrx()							//	PO is done by Matching
						|| sLine.getM_Product_ID() == 0)	//	PO Charges, empty lines
					{
						if (isSOTrx())
							oLine.setQtyDelivered(oLine.getQtyDelivered().subtract(Qty));
						else
							oLine.setQtyDelivered(oLine.getQtyDelivered().add(Qty));
						oLine.setDateDelivered(getMovementDate());	//	overwrite=last
					}
					if (!oLine.save())
					{
						m_processMsg = "Could not update Order Line";
						return DocAction.STATUS_Invalid;
					}
					else
						if (log.isLoggable(Level.FINE)) log.fine("OrderLine -> Reserved=" + oLine.getQtyReserved()
							+ ", Delivered=" + oLine.getQtyReserved());
				}
	            //  Update RMA Line Qty Delivered
	            else if (rmaLine != null)
	            {
	                if (isSOTrx())
	                {
	                    rmaLine.setQtyDelivered(rmaLine.getQtyDelivered().add(Qty));
	                }
	                else
	                {
	                    rmaLine.setQtyDelivered(rmaLine.getQtyDelivered().subtract(Qty));
	                }
	                if (!rmaLine.save())
	                {
	                    m_processMsg = "Could not update RMA Line";
	                    return DocAction.STATUS_Invalid;
	                }
	            }
	
				//	Create Asset for SO
				if (product != null
					&& isSOTrx()
					&& product.isCreateAsset()
					&& !product.getM_Product_Category().getA_Asset_Group().isFixedAsset()
					&& sLine.getMovementQty().signum() > 0
					&& !isReversal())
				{
					// =================Start Ayesha @23/07/2020 for std cost
					isAutoInv = false;
					// =================end Ayesha @23/07/2020 for std cost
					
					log.fine("Asset");
					info.append("@A_Asset_ID@: ");
					int noAssets = sLine.getMovementQty().intValue();
					if (!product.isOneAssetPerUOM())
						noAssets = 1;
					for (int i = 0; i < noAssets; i++)
					{
						if (i > 0)
							info.append(" - ");
						int deliveryCount = i+1;
						if (!product.isOneAssetPerUOM())
							deliveryCount = 0;
						MAsset asset = new MAsset (this, sLine, deliveryCount);
						if (!asset.save(get_TrxName()))
						{
							m_processMsg = "Could not create Asset";
							return DocAction.STATUS_Invalid;
						}
						info.append(asset.getValue());
					}
				}	//	Asset
	
	
				//	Matching
				if (!isSOTrx()
					&& sLine.getM_Product_ID() != 0
					&& !isReversal())
				{
					BigDecimal matchQty = sLine.getMovementQty();
					//	Invoice - Receipt Match (requires Product)
					MInvoiceLine iLine = MInvoiceLine.getOfInOutLine (sLine);
					if (iLine != null && iLine.getM_Product_ID() != 0   && !isLCProduct )
					{
						if (matchQty.compareTo(iLine.getQtyInvoiced())>0)
							matchQty = iLine.getQtyInvoiced();
	
						MMatchInv[] matches = MMatchInv.get(getCtx(),
							sLine.getM_InOutLine_ID(), iLine.getC_InvoiceLine_ID(), get_TrxName());
						if (matches == null || matches.length == 0)
						{
							MMatchInv inv = new MMatchInv (iLine, getMovementDate(), matchQty);
							if (sLine.getM_AttributeSetInstance_ID() != iLine.getM_AttributeSetInstance_ID())
							{
								iLine.setM_AttributeSetInstance_ID(sLine.getM_AttributeSetInstance_ID());
								iLine.saveEx();	//	update matched invoice with ASI
								inv.setM_AttributeSetInstance_ID(sLine.getM_AttributeSetInstance_ID());
								inv.setDescription("create Inv Matching. isLCProduct: "+isLCProduct); // Rifat addded For Note
							}
							if (!inv.save(get_TrxName()))
							{
								m_processMsg = CLogger.retrieveErrorString("Could not create Inv Matching");
								return DocAction.STATUS_Invalid;
							}
							addDocsPostProcess(inv);
						}
					}
	
					//	Link to Order
					if (sLine.getC_OrderLine_ID() != 0)
					{
						log.fine("PO Matching");
						//	Ship - PO
						/**
						 * Landed cost calculation for Average Invoice Costing Method
						 * 
						 * @Mail: Landed cost calculation_Draft (Revised)
						 * @Date: 14 Mar 2021
						 * @author Rifat
						 */
						//if (!isLCOrder) // rifat blocked (open for std cost by ayesha)
						{
							// Landed cost calculation
							MMatchPO po = MMatchPO.create (null, sLine, getMovementDate(), matchQty);
							if (po != null) {
								if (!po.save(get_TrxName()))
								{
									m_processMsg = "Could not create PO Matching";
									return DocAction.STATUS_Invalid;
								}
								if (!po.isPosted())
									addDocsPostProcess(po);
								
								MMatchInv[] matchInvList = MMatchInv.getInOut(getCtx(), getM_InOut_ID(), get_TrxName());
								for (MMatchInv matchInvCreated : matchInvList)
									addDocsPostProcess(matchInvCreated);
							}
							//	Update PO with ASI
							if (   oLine != null && oLine.getM_AttributeSetInstance_ID() == 0
								&& sLine.getMovementQty().compareTo(oLine.getQtyOrdered()) == 0) //  just if full match [ 1876965 ]
							{
								oLine.setM_AttributeSetInstance_ID(sLine.getM_AttributeSetInstance_ID());
								oLine.saveEx(get_TrxName());
							}
						}
						
						// ##################### Start: T20 ##################						
						/**
						 * Landed cost calculation for Average Invoice Costing Method
						 * 
						 * @Mail: Landed cost calculation_Draft (Revised)
						 * @Date: 14 May 2019
						 * @author Rifat
						 * 
						 */
						if (!isSOTrx() && getC_Order().getC_DocType_ID() > 0) {
							MDocType dt = MDocType.get(getCtx(), getC_Order().getC_DocType_ID());
							if (dt.getName().equals("L/C Purchase Order") && (product.isStocked() || product.isAsset())) {
								MOrderLine orderLine = new MOrderLine(getCtx(), sLine.getC_OrderLine_ID(),
										get_TrxName());
								BigDecimal excessqty = orderLine.getQtyDelivered().subtract(orderLine.getQtyOrdered());
								if (excessqty.signum() == 1) {
									if (excessqty.compareTo(sLine.getMovementQty()) == -1) {									
										sLine.set_Value("excessqty", excessqty);	 //sLine.setexcessqty(excessqty);																		
									} else {
										sLine.set_Value("excessqty", sLine.getMovementQty()); //sLine.setexcessqty(sLine.getMovementQty());
									}
									if (!sLine.save()) {
										m_processMsg = "Could not update excessqty in MR Line";
										return DocAction.STATUS_Invalid;
									}
								}
							}
						}
						/**
						 * Requirement on LC Landed cost module
						 * Rifat Added 01 Nov 2022
						 * Create Auto PFI from RFQ
						 * create a barrier (5%)  against Bill of Lading qty during material receive  to get correct cost sheet.  
						 * Mail:  Creation Barrier against Shipment Document NO. for receiving qty
						 */
						if (isLCProduct) {
							int T_Inv_ID=get_ValueAsInt("T_Inv_ID");
							BigDecimal BlQty=Env.ZERO;
							BigDecimal qtyentered=Env.ZERO;
							if(T_Inv_ID>1) {
								String sql = "Select COALESCE(sum(qty),0) from T_InvLine"
										+ " Where m_product_id="+sLine.getM_Product_ID()
										+ " And T_Inv_ID="+T_Inv_ID
										+ " And isactive='Y'";
								PreparedStatement pstmt = null;
								ResultSet rs = null;
								try {
									pstmt = DB.prepareStatement(sql, get_TrxName());
									rs = pstmt.executeQuery();
									while (rs.next()) {
										BlQty=rs.getBigDecimal(1);
									}
								} catch (SQLException e) {
									throw new DBException(e, sql);
								} finally {
									DB.close(rs, pstmt);
									rs = null;
									pstmt = null;
								}
								if(BlQty.compareTo(Env.ZERO)!=1) {
									m_processMsg = " In Under Shipment Position (Bill Of Lading), Product Qty not Found. LineNo: "+sLine.getLine();
									return DocAction.STATUS_Invalid;
								}
								MOrderLine orderLine = new MOrderLine(getCtx(), sLine.getC_OrderLine_ID(),
										get_TrxName());
								sql = " select COALESCE(sum(ml.MovementQty),0)from M_InOutLine ml "
										+ "join M_InOut m on (m.M_InOut_ID=ml.M_InOut_ID) "
										+ "where C_Order_ID="+orderLine.getC_Order_ID()
										+ " and m.docstatus='CO' and m.T_Inv_ID="+T_Inv_ID
										+ " and ml.m_product_id="+sLine.getM_Product_ID();
								pstmt = null;
								rs = null;
								try {
									pstmt = DB.prepareStatement(sql, get_TrxName());
									rs = pstmt.executeQuery();
									while (rs.next()) {
										qtyentered=rs.getBigDecimal(1);
									}
								} catch (SQLException e) {
									throw new DBException(e, sql);
								} finally {
									DB.close(rs, pstmt);
									rs = null;
									pstmt = null;
								}
								qtyentered=qtyentered.add(sLine.getMovementQty());
								if(qtyentered.compareTo(BlQty)==1) {
									BigDecimal excessqty = qtyentered.subtract(BlQty);
									BigDecimal percent = (excessqty.multiply(Env.ONEHUNDRED)).divide(BlQty, 12, BigDecimal.ROUND_HALF_UP);
									if(percent.compareTo(new BigDecimal("5.0"))==1) {// create a barrier (5%)  against Bill of Lading qty during material receive  to get correct cost sheet.  
										m_processMsg = "MR qty should not more than 5% from Bill of Lading qty. Line No:" +sLine.getLine()+". "
												+ " BL Qty: "+BlQty.setScale(2, BigDecimal.ROUND_HALF_UP)+".Total MR Qty: "+qtyentered.setScale(2, BigDecimal.ROUND_HALF_UP);
										return DocAction.STATUS_Invalid;
									}
								}
								
							}
							else {
								m_processMsg = "Under Shipment Document For Lc MR. Please contact With Commercial Department.";
								return DocAction.STATUS_Invalid;
							}
						}
						// Landed cost calculation
						// ##################### End: T20 ####################
					}
					else	//	No Order - Try finding links via Invoice
					{
						//	Invoice has an Order Link
						if (iLine != null && iLine.getC_OrderLine_ID() != 0)
						{
							//	Invoice is created before  Shipment
							log.fine("PO(Inv) Matching");
							//	Ship - Invoice
							MMatchPO po = MMatchPO.create (iLine, sLine,
								getMovementDate(), matchQty);
							if (po != null) {
								if (!po.save(get_TrxName()))
								{
									m_processMsg = "Could not create PO(Inv) Matching";
									return DocAction.STATUS_Invalid;
								}
								if (!po.isPosted())
									addDocsPostProcess(po);
							}
							
							//	Update PO with ASI
							oLine = new MOrderLine (getCtx(), iLine.getC_OrderLine_ID(), get_TrxName());
							if (   oLine != null && oLine.getM_AttributeSetInstance_ID() == 0
								&& sLine.getMovementQty().compareTo(oLine.getQtyOrdered()) == 0) //  just if full match [ 1876965 ]
							{
								oLine.setM_AttributeSetInstance_ID(sLine.getM_AttributeSetInstance_ID());
								oLine.saveEx(get_TrxName());
							}
						}
					}	//	No Order
				}	//	PO Matching
				
				//shyamal on: 08-02-2022 Asset creation during LC PO
				if(isLCProduct)
				{
					if(sLine.getM_Product_ID()>0 && MProduct.PRODUCTTYPE_Asset.equals(product.getProductType()))
					{
						if(sLine.getM_Product().getM_Product_Category().getA_Asset_Group().isOneAssetPerUOM() && (sLine.getQtyEntered().compareTo(Env.ONE)==1))
						{
							int rlQty=sLine.getQtyEntered().intValue();
							for(int i=1; i<=rlQty;i++)
							{
								MAssetAddition.createAsset(sLine);
							}
						}
						else
						{
							MAssetAddition.createAsset(sLine);
						}
					}
				}//shyamal on: 08-02-2022 Asset creation during LC PO end
				

				// =================Start Ayesha @23/07/2020 for std cost
				/**** Rifat********SCC-0001******Add *********/
				if (isSOTrx() && sLine.getM_Product_ID() > 1) {
					// MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(),
					// getAD_Client_ID());
					// MAcctSchema as = acctschemas[0];
					MLocator locator = new MLocator(getCtx(), sLine.getM_Locator_ID(), get_TrxName());
					/**
					 * Rifat Added For Both Std costing and avg costiong;
					 * 
					 */
					// if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
					if (isStdProduct) {
						MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, get_TrxName());
						ArrayList VarianceData = null;
						if (!isReversal()){
							if (dt2.getName().equals("MM Returns")) {
								VarianceData = mCostVariance.findVarianceForMMReturns(locator.getAD_Org_ID(),
										sLine.getM_Product_ID(), sLine.getM_AttributeSetInstance_ID(), get_TrxName());
							} else {
								VarianceData = mCostVariance.findVariance(locator.getAD_Org_ID(), sLine.getM_Product_ID(),
										sLine.getM_AttributeSetInstance_ID(), get_TrxName());
							}
						}
						else {
							VarianceData = mCostVariance.findVarianceForreverse(sLine,locator.getAD_Org_ID(),
									sLine.getM_Product_ID(), sLine.getM_AttributeSetInstance_ID(), get_TrxName());
						}
						
						for (int ii = 0; ii < VarianceData.size(); ii++) {
							Vector vLine = (Vector) VarianceData.get(ii);
							int T_costVariance_ID = ((Integer) vLine.get(0)).intValue();
							if (T_costVariance_ID < 1) {
								continue;
							}
							int M_CostElement_ID = ((Integer) vLine.get(1)).intValue();
							BigDecimal currentqty = (BigDecimal) vLine.get(2);
							BigDecimal currentcostprice = (BigDecimal) vLine.get(3);
							BigDecimal updatedcurrentcostprice=(BigDecimal)vLine.get(3);
							BigDecimal costvarianceQty=Env.ZERO;
							/**
							 * Rifat Added 02 Sep 2019 Make CostVariancedetail Average
							 */
							BigDecimal balance = currentqty.add(Qty);
							if (balance.signum() == -1) {
								BigDecimal totalCost = currentqty.multiply(currentcostprice);
								currentcostprice = totalCost.divide(Qty.abs(), 12, BigDecimal.ROUND_HALF_UP);
								costvarianceQty=currentqty.negate();
							}
							else{
								//costvarianceQty=sLine.getMovementQty();// rifat blocked
								//rifat blocked 25 sep 2022 to correct variance qty during reverse.
								// when inventory is zero then no reverse happends in 
								/*
								if (!isReversal()){
									costvarianceQty=sLine.getMovementQty();
								}
								else {
									costvarianceQty=sLine.getMovementQty().negate();
								} // rifat added
								*/
								costvarianceQty=sLine.getMovementQty().negate();// rifat added
							}
							// Rifat End
							String retValue = mCostVariance.createCostVariancedetail(locator.getAD_Org_ID(),
									sLine.getM_Product_ID(), sLine.getM_AttributeSetInstance_ID(), sLine.get_ID(),
									M_CostElement_ID, currentcostprice, Qty, "M_InOutLine_ID", sLine.get_TrxName(), "Y",
									"");
							if (retValue.compareTo("@OK@") != 0) {
								MCostElement cl = new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
								m_processMsg = cl.getName() + " not Saved <br>" + retValue;
								return DocAction.STATUS_Invalid;
							}

							retValue = "";
							// locator
							retValue = mCostVariance.Savecostvariance_average(get_TrxName(), locator.getAD_Org_ID(),
									//currentcostprice, Qty, sLine.getM_AttributeSetInstance_ID(), M_CostElement_ID,
									updatedcurrentcostprice, costvarianceQty, sLine.getM_AttributeSetInstance_ID(), M_CostElement_ID,
									sLine.getM_Product_ID());
							if (retValue.compareTo("@OK@") != 0) {
								MCostElement cl = new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
								m_processMsg = cl.getName() + " not Saved for Org_ID=" + locator.getAD_Org_ID() + "<br>"
										+ retValue;
								return DocAction.STATUS_Invalid;
							}
						}
					}
				}
				/**** Rifat********SCC-0001******End *********/
				// =================end Ayesha @23/07/2020 for std cost
			}
			catch (NegativeInventoryDisallowedException e)
			{
				log.severe(e.getMessage());
				errors.append(Msg.getElement(getCtx(), "Line")).append(" ").append(sLine.getLine()).append(": ");
				errors.append(e.getMessage()).append("\n");
			}
		}	//	for all lines

		if (errors.toString().length() > 0)
		{
			m_processMsg = errors.toString();
			return DocAction.STATUS_Invalid;
		}
		
		//	Counter Documents
		MInOut counter = createCounterDoc();
		if (counter != null)
			info.append(" - @CounterDoc@: @M_InOut_ID@=").append(counter.getDocumentNo());

		//  Drop Shipments
		MInOut dropShipment = createDropShipment();
		if (dropShipment != null)
		{
			info.append(" - @DropShipment@: @M_InOut_ID@=").append(dropShipment.getDocumentNo());
			ProcessInfo pi = MWFActivity.getCurrentWorkflowProcessInfo();
			if (pi != null)
			{
				Trx.get(get_TrxName(), false).addTrxEventListener(new TrxEventListener() {					
					@Override
					public void afterRollback(Trx trx, boolean success) {
						trx.removeTrxEventListener(this);
					}
					
					@Override
					public void afterCommit(Trx trx, boolean success) {
						if (success)
							pi.addLog(pi.getAD_PInstance_ID(), null, null, dropShipment.getDocumentInfo(), Table_ID, dropShipment.get_ID());
						trx.removeTrxEventListener(this);
					}
					
					@Override
					public void afterClose(Trx trx) {
					}
				});
			}
		}
		if (dropShipment != null)
			addDocsPostProcess(dropShipment);
		//	User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null)
		{
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}

		m_processMsg = info.toString();
		setProcessed(true);
		setDocAction(DOCACTION_Close);
		
		// ##################### Start: T20 ##################
		// Ayesha 31/05/2020
		/*
		 * Rifat added 150813 for Create Automatic invoice and complete it.
		 * 
		 */
		if (!isReversal() && !isLCProduct) // 09 Oct 13 to reverse material receipt documents
			// if(!isSOTrx()){
			if (!isSOTrx() && isAutoInv) {// =Std cost
				if (AD_Orgbp_ID < 1) {// not create & completed invoice if intercompany Transition
										// added by shyamal on 10-12-16 for vendor retun price list set to kfg group
										// purchase
					if (getM_RMA_ID() > 0) {
						p_M_PriceList_ID = getPurchasePriceList();
					}
					// end
					if (p_M_PriceList_ID != 0) {
						res = createAutoConfirm(p_M_PriceList_ID, p_Inv_Bpartner_ID);
						if (res == false) {
							m_processMsg = mass;
							return DocAction.STATUS_Invalid;
						}
					}
					else {
						m_processMsg = "Could not Find PriceList";
						return DocAction.STATUS_Invalid;
					}
				}

				// Added by Shusmita on 21-09-13 to complete the invoice of inter company
				else {

					int c_order_id = getC_Order_ID();
					boolean invoice = false;
					invoice = getInvoice(c_order_id);
					if (invoice == false) {
						m_processMsg = msg;
						return DocAction.STATUS_Invalid;
					}
				}

			}
		// *///Ayesha 31/05/2020
		// ##################### End: T20 ####################
		

		/*
		 * by ayesha for update AD_OrgTrx @11oct2023@
		 */
		if (isSOTrx()) {
			for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
				MInOutLine sLine = lines[lineIndex];
				if (sLine.getM_AttributeSetInstance_ID() > 0) {
					MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(),
							sLine.getM_AttributeSetInstance_ID(), get_TrxName());
					sLine.setAD_OrgTrx_ID(attr.getAD_Org_ID());
					if (!sLine.save()) {
						m_processMsg = "Line's AD_OrgTrx not update; " + sLine.getLine() + "_"
								+ sLine.getM_Product().getValue();
						return DocAction.STATUS_Invalid;
					}
				}
			}
		}
		//end
		
		
		return DocAction.STATUS_Completed;
	}	//	completeIt

	/**
	 * Outstanding (not processed) Customer Confirmations ?
	 * @return true if there are pending Customer Confirmations (MInOutConfirm.CONFIRMTYPE_CustomerConfirmation)
	 */
	public boolean pendingCustomerConfirmations() {
		MInOutConfirm[] confirmations = getConfirmations(true);
		for (int i = 0; i < confirmations.length; i++) {
			MInOutConfirm confirm = confirmations[i];
			if (!confirm.isProcessed()) {
				if (MInOutConfirm.CONFIRMTYPE_CustomerConfirmation.equals(confirm.getConfirmType())) {
					continue;
				}
				return true;
			}
		}
		return false;
	}

	/**
	 * Outstanding (not processed) Confirmations ?
	 * @return true if there are pending Confirmations
	 */
	public boolean pendingConfirmations() {
		MInOutConfirm[] confirmations = getConfirmations(true);
		for (int i = 0; i < confirmations.length; i++) {
			MInOutConfirm confirm = confirmations[i];
			if (!confirm.isProcessed()) {
				return true;
			}
		}
		return false;
	}

	/* Save array of documents to process AFTER completing this one */
	protected ArrayList<PO> docsPostProcess = new ArrayList<PO>();

	/**
	 * Add doc for post processing (after processing of document action)
	 * @param doc
	 */
	protected void addDocsPostProcess(PO doc) {
		docsPostProcess.add(doc);
	}

	@Override
	public List<PO> getDocsPostProcess() {
		return docsPostProcess;
	}

	/**
	 * Automatically creates a customer shipment for any
	 * drop shipment material receipt.
	 * Based on createCounterDoc() by JJ.
	 * @return shipment if created else null
	 */
	protected MInOut createDropShipment() {

		if ( isSOTrx() || !isDropShip() || getC_Order_ID() == 0 )
			return null;

		int linkedOrderID = new MOrder (getCtx(), getC_Order_ID(), get_TrxName()).getLink_Order_ID();
		if (linkedOrderID <= 0)
			return null;

		//	Document Type
		int C_DocTypeTarget_ID = 0;
		MDocType[] shipmentTypes = MDocType.getOfDocBaseType(getCtx(), MDocType.DOCBASETYPE_MaterialDelivery);

		for (int i = 0; i < shipmentTypes.length; i++ )
		{
			if (shipmentTypes[i].isSOTrx() && ( C_DocTypeTarget_ID == 0 || shipmentTypes[i].isDefault() ) )
				C_DocTypeTarget_ID = shipmentTypes[i].getC_DocType_ID();
		}

		//	Deep Copy
		MInOut dropShipment = copyFrom(this, getMovementDate(), getDateAcct(),
			C_DocTypeTarget_ID, !isSOTrx(), false, get_TrxName(), true);

		dropShipment.setC_Order_ID(linkedOrderID);

		// get invoice id from linked order
		int invID = new MOrder (getCtx(), linkedOrderID, get_TrxName()).getC_Invoice_ID();
		if ( invID != 0 )
			dropShipment.setC_Invoice_ID(invID);

		dropShipment.setC_BPartner_ID(getDropShip_BPartner_ID());
		dropShipment.setC_BPartner_Location_ID(getDropShip_Location_ID());
		dropShipment.setAD_User_ID(getDropShip_User_ID());
		dropShipment.setIsDropShip(false);
		dropShipment.setDropShip_BPartner_ID(0);
		dropShipment.setDropShip_Location_ID(0);
		dropShipment.setDropShip_User_ID(0);
		dropShipment.setMovementType(MOVEMENTTYPE_CustomerShipment);
		if (!Util.isEmpty(getTrackingNo()) && getM_Shipper_ID() > 0 && 
				DELIVERYVIARULE_Shipper.equals(getDeliveryViaRule()))
		{
			dropShipment.setTrackingNo(getTrackingNo());
			dropShipment.setDeliveryViaRule(DELIVERYVIARULE_Shipper);
			dropShipment.setM_Shipper_ID(getM_Shipper_ID());
		}
		
		//	References (Should not be required
		dropShipment.setSalesRep_ID(getSalesRep_ID());
		dropShipment.saveEx(get_TrxName());

		//		Update line order references to linked sales order lines
		MInOutLine[] lines = dropShipment.getLines(true);
		for (int i = 0; i < lines.length; i++)
		{
			MInOutLine dropLine = lines[i];
			MOrderLine ol = new MOrderLine(getCtx(), dropLine.getC_OrderLine_ID(), get_TrxName());
			if ( ol.getC_OrderLine_ID() != 0 ) {
				dropLine.setC_OrderLine_ID(ol.getLink_OrderLine_ID());
				dropLine.saveEx();
			}
		}

		if (log.isLoggable(Level.FINE)) log.fine(dropShipment.toString());

		// do not post immediate dropshipment, should post after source shipment
		dropShipment.set_Attribute(DocumentEngine.DOCUMENT_POST_IMMEDIATE_AFTER_COMPLETE, Boolean.FALSE);
		ProcessInfo processInfo = MWorkflow.runDocumentActionWorkflow(dropShipment, DocAction.ACTION_Complete);
		if (processInfo.isError())
			throw new RuntimeException(Msg.getMsg(getCtx(), "FailedProcessingDocument") + ": " + dropShipment.toString() + " - " + dropShipment.getProcessMsg());
		dropShipment.saveEx();

		return dropShipment;
	}

	/**
	 * 	Set the definite document number after completed
	 */
	protected void setDefiniteDocumentNo() {
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		if (dt.isOverwriteDateOnComplete()) {
			setMovementDate(TimeUtil.getDay(0));
			if (getDateAcct().before(getMovementDate())) {
				setDateAcct(getMovementDate());
				MPeriod.testPeriodOpen(getCtx(), getDateAcct(), getC_DocType_ID(), getAD_Org_ID());
				MAcctSchema.testBackDateTrxAllowed(getCtx(), getDateAcct(), get_TrxName());
			}
		}
		if (dt.isOverwriteSeqOnComplete()) {
			String value = DB.getDocumentNo(getC_DocType_ID(), get_TrxName(), true, this);
			if (value != null)
				setDocumentNo(value);
		}
	}

	/**
	 * 	Check Material Policy.
	 * 	Create MInOutLineMA and set line ASI (if needed).
	 *  @param line
	 *  @param qty
	 */
	protected void checkMaterialPolicy(MInOutLine line,BigDecimal qty)
	{
			
		int no = MInOutLineMA.deleteInOutLineMA(line.getM_InOutLine_ID(), get_TrxName());
		if (no > 0)
			if (log.isLoggable(Level.CONFIG)) log.config("Delete old #" + no);
		
		if(Env.ZERO.compareTo(qty)==0)
			return;
		
		//	Incoming Trx
		String MovementType = getMovementType();
		boolean inTrx = MovementType.charAt(1) == '+';	//	V+ Vendor Receipt

		boolean needSave = false;

		MProduct product = line.getProduct();

		//	Need to have Location
		if (product != null
				&& line.getM_Locator_ID() == 0)
		{
			line.setM_Warehouse_ID(getM_Warehouse_ID());
			line.setM_Locator_ID(inTrx ? Env.ZERO : line.getMovementQty());	//	default Locator
			needSave = true;
		}

		//	Attribute Set Instance
		//  Create an  Attribute Set Instance to any receipt FIFO/LIFO
		if (product != null && line.getM_AttributeSetInstance_ID() == 0)
		{
			//Validate Transaction
			if (getMovementType().compareTo(MInOut.MOVEMENTTYPE_VendorReceipts) == 0 )
			{
				//auto balance negative on hand
				BigDecimal qtyToReceive = autoBalanceNegative(line, product,qty);
				
				//Allocate remaining qty.
				if (qtyToReceive.compareTo(Env.ZERO)>0)
				{
					MInOutLineMA ma = MInOutLineMA.addOrCreate(line, 0, qtyToReceive, getMovementDate(),true); 
					ma.saveEx();
				}
				
			} else if (getMovementType().compareTo(MInOut.MOVEMENTTYPE_CustomerReturns) == 0){
				BigDecimal qtyToReturn = autoBalanceNegative(line, product,qty);
				
				if (line.getM_RMALine_ID()!=0 && qtyToReturn.compareTo(Env.ZERO)>0){
					//Linking to shipment line
					MRMALine rmaLine = new MRMALine(getCtx(), line.getM_RMALine_ID(), get_TrxName());
					if(rmaLine.getM_InOutLine_ID()>0){
						//retrieving ASI which is not already returned
						MInOutLineMA shipmentMAS[] = MInOutLineMA.getNonReturned(getCtx(), rmaLine.getM_InOutLine_ID(), get_TrxName());
						
						for(MInOutLineMA sMA : shipmentMAS){
							BigDecimal lineMAQty = sMA.getMovementQty();
							if(lineMAQty.compareTo(qtyToReturn)>0){
								lineMAQty = qtyToReturn;
							}
							
							MInOutLineMA ma = MInOutLineMA.addOrCreate(line, sMA.getM_AttributeSetInstance_ID(), lineMAQty, sMA.getDateMaterialPolicy(),true); 
							ma.saveEx();			
							
							qtyToReturn = qtyToReturn.subtract(lineMAQty);
							if(qtyToReturn.compareTo(Env.ZERO)==0)
								break;
						}
					}
				}
				if(qtyToReturn.compareTo(Env.ZERO)>0){
					//Use movement data for  Material policy if no linkage found to Shipment.
					MInOutLineMA ma = MInOutLineMA.addOrCreate(line, 0, qtyToReturn, getMovementDate(),true); 
					ma.saveEx();			
				}	
			}
			// Create consume the Attribute Set Instance using policy FIFO/LIFO
			else if(getMovementType().compareTo(MInOut.MOVEMENTTYPE_VendorReturns) == 0 || getMovementType().compareTo(MInOut.MOVEMENTTYPE_CustomerShipment) == 0)
			{
				String MMPolicy = product.getMMPolicy();
				Timestamp minGuaranteeDate = getMovementDate();
				MStorageOnHand[] storages = MStorageOnHand.getWarehouse(getCtx(), getM_Warehouse_ID(), line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
						minGuaranteeDate, MClient.MMPOLICY_FiFo.equals(MMPolicy), true, line.getM_Locator_ID(), get_TrxName(), false);
				BigDecimal qtyToDeliver = qty;
				for (MStorageOnHand storage: storages)
				{
					if (storage.getQtyOnHand().compareTo(qtyToDeliver) >= 0)
					{
						MInOutLineMA ma = new MInOutLineMA (line,
								storage.getM_AttributeSetInstance_ID(),
								qtyToDeliver,storage.getDateMaterialPolicy(),true);
						ma.saveEx();
						qtyToDeliver = Env.ZERO;
					}
					else
					{
						MInOutLineMA ma = new MInOutLineMA (line,
								storage.getM_AttributeSetInstance_ID(),
								storage.getQtyOnHand(),storage.getDateMaterialPolicy(),true);
						ma.saveEx();
						qtyToDeliver = qtyToDeliver.subtract(storage.getQtyOnHand());
						if (log.isLoggable(Level.FINE)) log.fine( ma + ", QtyToDeliver=" + qtyToDeliver);
					}

					if (qtyToDeliver.signum() == 0)
						break;
				}

				if (qtyToDeliver.signum() != 0)
				{					
					//Over Delivery
					MInOutLineMA ma = MInOutLineMA.addOrCreate(line, line.getM_AttributeSetInstance_ID(), qtyToDeliver, getMovementDate(),true);
					ma.saveEx();
					if (log.isLoggable(Level.FINE)) log.fine("##: " + ma);
				}
			}	//	outgoing Trx
		}	//	attributeSetInstance

		if (needSave)
		{
			line.saveEx();
		}
	}	//	checkMaterialPolicy

	protected BigDecimal autoBalanceNegative(MInOutLine line, MProduct product,BigDecimal qtyToReceive) {
		MStorageOnHand[] storages = MStorageOnHand.getWarehouseNegative(getCtx(), getM_Warehouse_ID(), line.getM_Product_ID(), 0,
				null, MClient.MMPOLICY_FiFo.equals(product.getMMPolicy()), line.getM_Locator_ID(), get_TrxName(), false);
		
		Timestamp dateMPolicy = null;
			
		for (MStorageOnHand storage : storages)
		{
			if (storage.getQtyOnHand().signum() < 0 && qtyToReceive.compareTo(Env.ZERO)>0)
			{
				dateMPolicy = storage.getDateMaterialPolicy();
				BigDecimal lineMAQty = qtyToReceive;
				if(lineMAQty.compareTo(storage.getQtyOnHand().negate())>0)
					lineMAQty = storage.getQtyOnHand().negate();
				
				//Using ASI from storage record
				MInOutLineMA ma = new MInOutLineMA (line, storage.getM_AttributeSetInstance_ID(), lineMAQty,dateMPolicy,true);
				ma.saveEx();			
				qtyToReceive = qtyToReceive.subtract(lineMAQty);
			}
		}
		return qtyToReceive;
	}

	/**
	 * 	Create Counter Document
	 * 	@return InOut
	 */
	protected MInOut createCounterDoc()
	{
		//	Is this a counter doc ?
		if (getRef_InOut_ID() != 0)
			return null;

		//	Org Must be linked to BPartner
		MOrg org = MOrg.get(getCtx(), getAD_Org_ID());
		int counterC_BPartner_ID = org.getLinkedC_BPartner_ID(get_TrxName());
		if (counterC_BPartner_ID == 0)
			return null;
		//	Business Partner needs to be linked to Org
		MBPartner bp = new MBPartner (getCtx(), getC_BPartner_ID(), get_TrxName());
		int counterAD_Org_ID = bp.getAD_OrgBP_ID();
		if (counterAD_Org_ID == 0)
			return null;

		MBPartner counterBP = new MBPartner (getCtx(), counterC_BPartner_ID, null);
		MOrgInfo counterOrgInfo = MOrgInfo.get(getCtx(), counterAD_Org_ID, get_TrxName());
		if (log.isLoggable(Level.INFO)) log.info("Counter BP=" + counterBP.getName());

		//	Document Type
		int C_DocTypeTarget_ID = 0;
		MDocTypeCounter counterDT = MDocTypeCounter.getCounterDocType(getCtx(), getC_DocType_ID());
		if (counterDT != null)
		{
			if (log.isLoggable(Level.FINE)) log.fine(counterDT.toString());
			if (!counterDT.isCreateCounter() || !counterDT.isValid())
				return null;
			C_DocTypeTarget_ID = counterDT.getCounter_C_DocType_ID();
		}
		else	//	indirect
		{
			C_DocTypeTarget_ID = MDocTypeCounter.getCounterDocType_ID(getCtx(), getC_DocType_ID());
			if (log.isLoggable(Level.FINE)) log.fine("Indirect C_DocTypeTarget_ID=" + C_DocTypeTarget_ID);
			if (C_DocTypeTarget_ID <= 0)
				return null;
		}

		//	Deep Copy
		MInOut counter = copyFrom(this, getMovementDate(), getDateAcct(),
			C_DocTypeTarget_ID, !isSOTrx(), true, get_TrxName(), true);

		//
		counter.setAD_Org_ID(counterAD_Org_ID);
		counter.setM_Warehouse_ID(counterOrgInfo.getM_Warehouse_ID());
		//
		counter.setBPartner(counterBP);

		if ( isDropShip() )
		{
			counter.setIsDropShip(true );
			counter.setDropShip_BPartner_ID(getDropShip_BPartner_ID());
			counter.setDropShip_Location_ID(getDropShip_Location_ID());
			counter.setDropShip_User_ID(getDropShip_User_ID());
		}

		//	References (Should not be required)
		counter.setSalesRep_ID(getSalesRep_ID());
		counter.saveEx(get_TrxName());

		String MovementType = counter.getMovementType();
		boolean inTrx = MovementType.charAt(1) == '+';	//	V+ Vendor Receipt

		//	Update copied lines
		MInOutLine[] counterLines = counter.getLines(true);
		for (int i = 0; i < counterLines.length; i++)
		{
			MInOutLine counterLine = counterLines[i];
			counterLine.setClientOrg(counter);
			counterLine.setM_Warehouse_ID(counter.getM_Warehouse_ID());
			counterLine.setM_Locator_ID(0);
			counterLine.setM_Locator_ID(inTrx ? Env.ZERO : counterLine.getMovementQty());
			//
			counterLine.saveEx(get_TrxName());
		}

		if (log.isLoggable(Level.FINE)) log.fine(counter.toString());

		//	Document Action
		if (counterDT != null)
		{
			if (counterDT.getDocAction() != null)
			{
				counter.setDocAction(counterDT.getDocAction());
				// added AdempiereException by zuhri
				if (!counter.processIt(counterDT.getDocAction()))
					throw new AdempiereException(Msg.getMsg(getCtx(), "FailedProcessingDocument") + " - " + counter.getProcessMsg());
				// end added
				counter.saveEx(get_TrxName());
			}
		}
		return counter;
	}	//	createCounterDoc

	/**
	 * 	Void Document.
	 * 	@return true if success
	 */
	@Override
	public boolean voidIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());		

		if (DOCSTATUS_Closed.equals(getDocStatus())
			|| DOCSTATUS_Reversed.equals(getDocStatus())
			|| DOCSTATUS_Voided.equals(getDocStatus()))
		{
			m_processMsg = "Document Closed: " + getDocStatus();
			return false;
		}

		//	Not Processed
		if (DOCSTATUS_Drafted.equals(getDocStatus())
			|| DOCSTATUS_Invalid.equals(getDocStatus())
			|| DOCSTATUS_InProgress.equals(getDocStatus())
			|| DOCSTATUS_Approved.equals(getDocStatus())
			|| DOCSTATUS_NotApproved.equals(getDocStatus()) )
		{
			// Before Void
			m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_VOID);
			if (m_processMsg != null)
				return false;
			
			//	Set lines to 0
			MInOutLine[] lines = getLines(false);
			for (int i = 0; i < lines.length; i++)
			{
				MInOutLine line = lines[i];
				BigDecimal old = line.getMovementQty();
				if (old.signum() != 0)
				{
					line.setQty(Env.ZERO);
					StringBuilder msgadd = new StringBuilder("Void (").append(old).append(")");
					line.addDescription(msgadd.toString());
					line.saveEx(get_TrxName());
				}
			}
			//
			// Void Confirmations
			setDocStatus(DOCSTATUS_Voided); // need to set & save docstatus to be able to check it in MInOutConfirm.voidIt()
			saveEx();
			voidConfirmations();
		}
		else
		{
			boolean accrual = false;
			try 
			{
				MPeriod.testPeriodOpen(getCtx(), getDateAcct(), getC_DocType_ID(), getAD_Org_ID());
			}
			catch (PeriodClosedException e) 
			{
				accrual = true;
			}
			
			try
			{
				MAcctSchema.testBackDateTrxAllowed(getCtx(), getDateAcct(), get_TrxName());
			}
			catch (BackDateTrxNotAllowedException e)
			{
				accrual = true;
			}
			
			if (accrual)
				return reverseAccrualIt();
			else
				return reverseCorrectIt();
		}

		// After Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;

		setProcessed(true);
		setDocAction(DOCACTION_None);
		return true;
	}	//	voidIt

	/**
	 * 	Close Document.
	 * 	@return true if success
	 */
	@Override
	public boolean closeIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;

		setProcessed(true);
		setDocAction(DOCACTION_None);

		// After Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;
		return true;
	}	//	closeIt

	/**
	 * 	Reverse Correction - same date
	 * 	@return true if success
	 */
	@Override
	public boolean reverseCorrectIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		MInOut reversal = reverse(false);
		if (reversal == null)
			return false;

		// After reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		m_processMsg = reversal.getDocumentNo();
		setProcessed(true);
		setDocStatus(DOCSTATUS_Reversed);		//	 may come from void
		setDocAction(DOCACTION_None);
		return true;
	}	//	reverseCorrectionIt

	/**
	 * Reverse this document
	 * @param accrual true to create reversal document using current date, false to use the accounting date of this document
	 * @return reversal MInOut
	 */
	protected MInOut reverse(boolean accrual) {
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		Timestamp reversalDate = accrual ? Env.getContextAsDate(getCtx(), Env.DATE) : getDateAcct();
		if (reversalDate == null) {
			reversalDate = new Timestamp(System.currentTimeMillis());
		}
		Timestamp reversalMovementDate = accrual ? reversalDate : getMovementDate();
		if (!MPeriod.isOpen(getCtx(), reversalDate, dt.getDocBaseType(), getAD_Org_ID()))
		{
			m_processMsg = "@PeriodClosed@";
			return null;
		}
		if (!MAcctSchema.isBackDateTrxAllowed(getCtx(), reversalDate, get_TrxName()))
		{
			m_processMsg = "@BackDateTrxNotAllowed@";
			return null;
		}
		
		try {
			periodClosedCheckForBackDateTrx(reversalDate);
		} catch (PeriodClosedException e) {
			m_processMsg = e.getLocalizedMessage();
			return null;
		}
		
		//	Stock Coverage Check
		if (!stockCoverageCheckForBackDateTrx(reversalDate))
		{
			m_processMsg = "@InsufficientStockCoverageForReversal@";
			return null;
		}

		//	Reverse/Delete Matching
		if (!isSOTrx())
		{
			if (!reverseMatching(reversalDate))
				return null;			
		}

		//	Deep Copy
		MInOut reversal = copyFrom (this, reversalMovementDate, reversalDate,
			getC_DocType_ID(), isSOTrx(), false, get_TrxName(), true);
		if (reversal == null)
		{
			m_processMsg = "Could not create Ship Reversal";
			return null;
		}
		reversal.setReversal(true);

		//	Reverse Line Qty
		MInOutLine[] sLines = getLines(false);
		MInOutLine[] rLines = reversal.getLines(false);
		for (int i = 0; i < rLines.length; i++)
		{
			MInOutLine rLine = rLines[i];
			rLine.setQtyEntered(rLine.getQtyEntered().negate());
			rLine.setMovementQty(rLine.getMovementQty().negate());
			rLine.setM_AttributeSetInstance_ID(sLines[i].getM_AttributeSetInstance_ID());
			// Goodwill: store original (voided/reversed) document line
			rLine.setReversalLine_ID(sLines[i].getM_InOutLine_ID());
			if (!rLine.save(get_TrxName()))
			{
				m_processMsg = "Could not correct Ship Reversal Line";
				return null;
			}
			//	We need to copy MA
			if (rLine.getM_AttributeSetInstance_ID() == 0)
			{
				MInOutLineMA mas[] = MInOutLineMA.get(getCtx(),
					sLines[i].getM_InOutLine_ID(), get_TrxName());
				for (int j = 0; j < mas.length; j++)
				{
					MInOutLineMA ma = new MInOutLineMA (rLine,
						mas[j].getM_AttributeSetInstance_ID(),
						mas[j].getMovementQty().negate(),mas[j].getDateMaterialPolicy(),mas[j].isAutoGenerated());
					ma.saveEx();
				}
			}
			//	De-Activate Asset
			MAsset asset = MAsset.getFromShipment(getCtx(), sLines[i].getM_InOutLine_ID(), get_TrxName());
			if (asset != null)
			{
				asset.setIsActive(false);
				asset.setDescription(asset.getDescription() + " (" + reversal.getDocumentNo() + " #" + rLine.getLine() + "<-)");
				asset.saveEx();
			}
			// Un-Link inoutline to Invoiceline
			String sql = "SELECT C_InvoiceLine_ID FROM C_InvoiceLine WHERE M_InOutLine_ID=?";
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				pstmt = DB.prepareStatement(sql, get_TrxName());
				pstmt.setInt(1, sLines[i].getM_InOutLine_ID());
				rs = pstmt.executeQuery();
				while (rs.next())
				{
					int invoiceLineId = rs.getInt(1);
					if (invoiceLineId > 0 ){
						MInvoiceLine iLine = new MInvoiceLine(getCtx(),invoiceLineId , get_TrxName());
						iLine.setM_InOutLine_ID(0);
						iLine.saveEx();
					}
				}
			}
			catch (SQLException e)
			{
				throw new DBException(e, sql);
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
		}
		reversal.setC_Order_ID(getC_Order_ID());
		// Set M_RMA_ID
		reversal.setM_RMA_ID(getM_RMA_ID());
		StringBuilder msgadd = new StringBuilder("{->").append(getDocumentNo()).append(")");
		reversal.addDescription(msgadd.toString());
		reversal.setReversal_ID(getM_InOut_ID());
		reversal.saveEx(get_TrxName());
		//
		reversal.docsPostProcess = this.docsPostProcess;
		this.docsPostProcess = new ArrayList<PO>();
		//
		if (!reversal.processIt(DocAction.ACTION_Complete)
			|| !reversal.getDocStatus().equals(DocAction.STATUS_Completed))
		{
			m_processMsg = "Reversal ERROR: " + reversal.getProcessMsg();
			return null;
		}
		reversal.closeIt();
		reversal.setProcessing (false);
		reversal.setDocStatus(DOCSTATUS_Reversed);
		reversal.setDocAction(DOCACTION_None);
		reversal.saveEx(get_TrxName());
		//
		msgadd = new StringBuilder("(").append(reversal.getDocumentNo()).append("<-)");
		addDescription(msgadd.toString());
		
		//
		// Void Confirmations
		setDocStatus(DOCSTATUS_Reversed); // need to set & save docstatus to be able to check it in MInOutConfirm.voidIt()
		saveEx();
		this.setReversal_ID(reversal.getM_InOut_ID());
		voidConfirmations();
		return reversal;
	}

	/**
	 * Reverse match invoice and match PO.
	 * @param reversalDate
	 * @return false if there errors, true otherwise
	 */
	protected boolean reverseMatching(Timestamp reversalDate) {
		MMatchInv[] mInv = MMatchInv.getInOut(getCtx(), getM_InOut_ID(), get_TrxName());
		for (MMatchInv mMatchInv : mInv)
		{		
			if (mMatchInv.getReversal_ID() > 0)
				continue;
			
			String description = mMatchInv.getDescription();
			if (description == null || !description.endsWith("<-)"))
			{
				if (!mMatchInv.reverse(reversalDate))
				{
					log.log(Level.SEVERE, "Failed to create reversal for match invoice " + mMatchInv.getDocumentNo());
					return false;
				}
				addDocsPostProcess(new MMatchInv(Env.getCtx(), mMatchInv.getReversal_ID(), get_TrxName()));
			}
		}
		MMatchPO[] mMatchPOList = MMatchPO.getInOut(getCtx(), getM_InOut_ID(), get_TrxName());
		for (MMatchPO mMatchPO : mMatchPOList) 
		{
			if (mMatchPO.getReversal_ID() > 0)
				continue;
			
			String description = mMatchPO.getDescription();
			if (description == null || !description.endsWith("<-)"))
			{
				if (!mMatchPO.reverse(reversalDate))
				{
					log.log(Level.SEVERE, "Failed to create reversal for match purchase order " + mMatchPO.getDocumentNo());
					return false;
				}
				addDocsPostProcess(new MMatchPO(Env.getCtx(), mMatchPO.getReversal_ID(), get_TrxName()));
			}
		}
		return true;
	}

	/**
	 * 	Reverse Accrual - current date
	 * 	@return false
	 */
	@Override
	public boolean reverseAccrualIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		MInOut reversal = reverse(true);
		if (reversal == null)
			return false;
		
		// After reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		m_processMsg = reversal.getDocumentNo();
		setProcessed(true);
		setDocStatus(DOCSTATUS_Reversed);		//	 may come from void
		setDocAction(DOCACTION_None);
		return true;
	}	//	reverseAccrualIt

	/**
	 * 	Re-activate
	 * 	@return false
	 */
	@Override
	public boolean reActivateIt()
	{
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REACTIVATE);
		if (m_processMsg != null)
			return false;

		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;

		return false;
	}	//	reActivateIt

	/**
	 * 	Get Summary
	 *	@return Summary of Document
	 */
	@Override
	public String getSummary()
	{
		StringBuilder sb = new StringBuilder();
		sb.append(getDocumentNo());
		//	: Total Lines = 123.00 (#1)
		sb.append(":")
			.append(" (#").append(getLines(false).length).append(")");
		//	 - Description
		if (getDescription() != null && getDescription().length() > 0)
			sb.append(" - ").append(getDescription());
		return sb.toString();
	}	//	getSummary

	/**
	 * 	Get Process Message
	 *	@return clear text error message
	 */
	@Override
	public String getProcessMsg()
	{
		return m_processMsg;
	}	//	getProcessMsg

	/**
	 * 	Get Document Owner (Responsible)
	 *	@return AD_User_ID
	 */
	@Override
	public int getDoc_User_ID()
	{
		return getSalesRep_ID();
	}	//	getDoc_User_ID

	/**
	 * 	Get Document Approval Amount
	 *	@return 0
	 */
	@Override
	public BigDecimal getApprovalAmt()
	{
		return Env.ZERO;
	}	//	getApprovalAmt

	/**
	 * 	Get C_Currency_ID
	 *	@return Accounting Currency
	 */
	@Override
	public int getC_Currency_ID ()
	{
		return Env.getContextAsInt(getCtx(),Env.C_CURRENCY_ID);
	}	//	getC_Currency_ID

	/**
	 * 	Document Status is Complete or Closed
	 *	@return true if CO, CL or RE
	 */
	public boolean isComplete()
	{
		String ds = getDocStatus();
		return DOCSTATUS_Completed.equals(ds)
			|| DOCSTATUS_Closed.equals(ds)
			|| DOCSTATUS_Reversed.equals(ds);
	}	//	isComplete

	/**
	 * For product with mix of No ASI and ASI inventory, this move Non ASI on hand to the new ASI created at shipment line or shipment line ma
	 * @param product
	 * @param M_Locator_ID shipment line locator id
	 * @param M_AttributeSetInstance_ID
	 * @param qty
	 * @param dateMaterialPolicy
	 * @param M_InOutLine_ID
	 * @param reversal
	 * @param trxName
	 * @return error doc status if there are any errors, null otherwise
	 */
	protected String moveOnHandToShipmentASI(MProduct product, int M_Locator_ID, int M_AttributeSetInstance_ID, BigDecimal qty,
			Timestamp dateMaterialPolicy, int M_InOutLine_ID, boolean reversal, String trxName) {
		if (qty.signum() == 0 || (qty.signum() < 0 && !reversal) || (qty.signum() > 0 && reversal))
			return null;
		if (M_AttributeSetInstance_ID == 0)
			return null;
		if (dateMaterialPolicy != null) {
			MStorageOnHand asi = MStorageOnHand.get(getCtx(), M_Locator_ID, product.getM_Product_ID(), M_AttributeSetInstance_ID, dateMaterialPolicy, trxName);
			if (asi != null && asi.getQtyOnHand().signum() != 0 && !reversal)
				return null;
			
			if (reversal) {
				if (!MStorageOnHand.add(getCtx(), M_Locator_ID, product.getM_Product_ID(), 0, qty.negate(), dateMaterialPolicy, trxName)) {
					String lastError = CLogger.retrieveErrorString("");
					m_processMsg = "Cannot move Inventory OnHand to Non ASI [" + product.getValue() + "] - " + lastError;
					return DocAction.STATUS_Invalid;
				}
				MTransaction trxFrom = new MTransaction (Env.getCtx(), getAD_Org_ID(), getMovementType(), M_Locator_ID, product.getM_Product_ID(), 0,
						qty.negate(), getMovementDate(), trxName);
				trxFrom.setM_InOutLine_ID(M_InOutLine_ID);
				if (!trxFrom.save()) {
					m_processMsg = "Transaction From not inserted (MA) [" + product.getValue() + "] - ";
					return DocAction.STATUS_Invalid;
				}
				if (!MStorageOnHand.add(getCtx(), M_Locator_ID, product.getM_Product_ID(), M_AttributeSetInstance_ID, qty, dateMaterialPolicy, trxName)) {
					String lastError = CLogger.retrieveErrorString("");
					m_processMsg = "Cannot move Inventory OnHand to Shipment ASI [" + product.getValue() + "] - " + lastError;
					return DocAction.STATUS_Invalid;
				}
				MTransaction trxTo = new MTransaction (Env.getCtx(), getAD_Org_ID(), getMovementType(), M_Locator_ID, product.getM_Product_ID(), M_AttributeSetInstance_ID,
						qty, getMovementDate(), trxName);
				trxTo.setM_InOutLine_ID(M_InOutLine_ID);
				if (!trxTo.save()) {
					m_processMsg = "Transaction To not inserted (MA) [" + product.getValue() + "] - ";
					return DocAction.STATUS_Invalid;
				}
			} else {
				return doMove(product, M_Locator_ID, M_AttributeSetInstance_ID, dateMaterialPolicy, qty, M_InOutLine_ID, reversal, trxName);
			}
		} else {
			BigDecimal totalASI = BigDecimal.ZERO;			
			MStorageOnHand[] storages = MStorageOnHand.getWarehouse(getCtx(), 0,
					product.getM_Product_ID(), M_AttributeSetInstance_ID, null,
					MClient.MMPOLICY_FiFo.equals(product.getMMPolicy()), false,
					M_Locator_ID, get_TrxName());
			for (MStorageOnHand onhand : storages) {
				totalASI = totalASI.add(onhand.getQtyOnHand());
			}
			if (!reversal && totalASI.signum() != 0) 
				return null;
			else if (reversal && (totalASI.compareTo(qty) < 0))
				return null;
			
			return doMove(product, M_Locator_ID, M_AttributeSetInstance_ID, dateMaterialPolicy, qty, M_InOutLine_ID, reversal, trxName);
		}
		
		return null;
	}

	/**
	 * Move non ASI on hand (M_AttributeSetInstance_ID==0) to ASI storage record
	 * @param product
	 * @param M_Locator_ID
	 * @param M_AttributeSetInstance_ID
	 * @param dateMaterialPolicy
	 * @param qty
	 * @param M_InOutLine_ID
	 * @param reversal
	 * @param trxName
	 * @return null or error doc status
	 */
	private String doMove(MProduct product, int M_Locator_ID, int M_AttributeSetInstance_ID, Timestamp dateMaterialPolicy, BigDecimal qty,
			int M_InOutLine_ID, boolean reversal, String trxName) {
		MStorageOnHand[] storages;
		BigDecimal totalOnHand = BigDecimal.ZERO;
		Timestamp onHandDateMaterialPolicy = null;
		storages = MStorageOnHand.getWarehouse(getCtx(), 0,
				product.getM_Product_ID(), 0, null,
				MClient.MMPOLICY_FiFo.equals(product.getMMPolicy()), true,
				M_Locator_ID, get_TrxName());
		List<MStorageOnHand> nonASIList = new ArrayList<>();
		for (MStorageOnHand storage : storages) {
			if (storage.getM_AttributeSetInstance_ID() == 0) {
				totalOnHand = totalOnHand.add(storage.getQtyOnHand());
				nonASIList.add(storage);
			}
		}
		if (totalOnHand.compareTo(qty) >= 0 || reversal) {
			BigDecimal totalToMove = qty;
			for (MStorageOnHand onhand : nonASIList) {
				BigDecimal toMove = totalToMove;
				if (!reversal && toMove.compareTo(onhand.getQtyOnHand()) >= 0) {
					toMove = onhand.getQtyOnHand();							
				}
				if (!MStorageOnHand.add(getCtx(), M_Locator_ID, product.getM_Product_ID(), 0, toMove.negate(), onhand.getDateMaterialPolicy(), trxName)) {
					String lastError = CLogger.retrieveErrorString("");
					m_processMsg = "Cannot move Inventory OnHand to Non ASI [" + product.getValue() + "] - " + lastError;
					return DocAction.STATUS_Invalid;
				}
				MTransaction trxFrom = new MTransaction (Env.getCtx(), getAD_Org_ID(), getMovementType(), M_Locator_ID, product.getM_Product_ID(), 0,
						toMove.negate(), getMovementDate(), trxName);
				trxFrom.setM_InOutLine_ID(M_InOutLine_ID);
				if (!trxFrom.save()) {
					m_processMsg = "Transaction From not inserted (MA) [" + product.getValue() + "] - ";
					return DocAction.STATUS_Invalid;
				}
				onHandDateMaterialPolicy = onhand.getDateMaterialPolicy();
				totalToMove = totalToMove.subtract(toMove);
				if ((!reversal && totalToMove.signum() <= 0) || (reversal && totalToMove.signum() >= 0))
					break;
			}
			if (!MStorageOnHand.add(getCtx(), M_Locator_ID, product.getM_Product_ID(), M_AttributeSetInstance_ID, qty, 
					(dateMaterialPolicy != null ? dateMaterialPolicy : onHandDateMaterialPolicy), trxName)) {
				String lastError = CLogger.retrieveErrorString("");
				m_processMsg = "Cannot move Inventory OnHand to Shipment ASI [" + product.getValue() + "] - " + lastError;
				return DocAction.STATUS_Invalid;
			}
			MTransaction trxTo = new MTransaction (Env.getCtx(), getAD_Org_ID(), getMovementType(), M_Locator_ID, product.getM_Product_ID(), M_AttributeSetInstance_ID,
					qty, getMovementDate(), trxName);
			trxTo.setM_InOutLine_ID(M_InOutLine_ID);
			if (!trxTo.save()) {
				m_processMsg = "Transaction To not inserted (MA) [" + product.getValue() + "] - ";
				return DocAction.STATUS_Invalid;
			}
		}
		return null;
	}
	
	/**
	 * Create Line from orderline/invoiceline/rmaline
	 * @param C_OrderLine_ID
	 * @param C_InvoiceLine_ID
	 * @param M_RMALine_ID
	 * @param M_Product_ID
	 * @param C_UOM_ID
	 * @param Qty
	 * @param M_Locator_ID
	 */
	public void createLineFrom(int C_OrderLine_ID, int C_InvoiceLine_ID, int M_RMALine_ID, 
			int M_Product_ID, int C_UOM_ID, BigDecimal Qty, int M_Locator_ID)
	{
		MInvoiceLine il = null;
		if (C_InvoiceLine_ID != 0)
			il = new MInvoiceLine (Env.getCtx(), C_InvoiceLine_ID, get_TrxName());
		
		MInOutLine iol = new MInOutLine (this);
		iol.setM_Product_ID(M_Product_ID, C_UOM_ID);	//	Line UOM
		iol.setQty(Qty);							//	Movement/Entered
		//
		MOrderLine ol = null;
		MRMALine rmal = null;
		if (C_OrderLine_ID != 0)
		{
			iol.setC_OrderLine_ID(C_OrderLine_ID);
			ol = new MOrderLine (Env.getCtx(), C_OrderLine_ID, get_TrxName());
			if (ol.getQtyEntered().compareTo(ol.getQtyOrdered()) != 0)
			{
				iol.setMovementQty(Qty
						.multiply(ol.getQtyOrdered())
						.divide(ol.getQtyEntered(), 12, RoundingMode.HALF_UP));
				iol.setC_UOM_ID(ol.getC_UOM_ID());
			}
			iol.setM_AttributeSetInstance_ID(ol.getM_AttributeSetInstance_ID());
			iol.setDescription(ol.getDescription());
			//
			iol.setC_Project_ID(ol.getC_Project_ID());
			iol.setC_ProjectPhase_ID(ol.getC_ProjectPhase_ID());
			iol.setC_ProjectTask_ID(ol.getC_ProjectTask_ID());
			iol.setC_Activity_ID(ol.getC_Activity_ID());
			iol.setC_Campaign_ID(ol.getC_Campaign_ID());
			iol.setAD_OrgTrx_ID(ol.getAD_OrgTrx_ID());
			iol.setUser1_ID(ol.getUser1_ID());
			iol.setUser2_ID(ol.getUser2_ID());
		}
		else if (il != null)
		{
			if (il.getC_OrderLine_ID() > 0)
				iol.setC_OrderLine_ID(il.getC_OrderLine_ID());
			if (il.getQtyEntered().compareTo(il.getQtyInvoiced()) != 0)
			{
				iol.setMovementQty(Qty
						.multiply(il.getQtyInvoiced())
						.divide(il.getQtyEntered(), 12, RoundingMode.HALF_UP));
				iol.setC_UOM_ID(il.getC_UOM_ID());
			}
			iol.setDescription(il.getDescription());
			iol.setC_Project_ID(il.getC_Project_ID());
			iol.setC_ProjectPhase_ID(il.getC_ProjectPhase_ID());
			iol.setC_ProjectTask_ID(il.getC_ProjectTask_ID());
			iol.setC_Activity_ID(il.getC_Activity_ID());
			iol.setC_Campaign_ID(il.getC_Campaign_ID());
			iol.setAD_OrgTrx_ID(il.getAD_OrgTrx_ID());
			iol.setUser1_ID(il.getUser1_ID());
			iol.setUser2_ID(il.getUser2_ID());
		}
		else if (M_RMALine_ID != 0)
		{
			rmal = new MRMALine(Env.getCtx(), M_RMALine_ID, get_TrxName());
			iol.setM_RMALine_ID(M_RMALine_ID);
			iol.setQtyEntered(Qty);
			iol.setDescription(rmal.getDescription());
			iol.setM_AttributeSetInstance_ID(rmal.getM_AttributeSetInstance_ID());
			iol.setC_Project_ID(rmal.getC_Project_ID());
			iol.setC_ProjectPhase_ID(rmal.getC_ProjectPhase_ID());
			iol.setC_ProjectTask_ID(rmal.getC_ProjectTask_ID());
			iol.setC_Activity_ID(rmal.getC_Activity_ID());
			iol.setAD_OrgTrx_ID(rmal.getAD_OrgTrx_ID());
			iol.setUser1_ID(rmal.getUser1_ID());
			iol.setUser2_ID(rmal.getUser2_ID());
		}

		//	Charge
		if (M_Product_ID == 0)
		{
			if (ol != null && ol.getC_Charge_ID() != 0)			//	from order
				iol.setC_Charge_ID(ol.getC_Charge_ID());
			else if (il != null && il.getC_Charge_ID() != 0)	//	from invoice
				iol.setC_Charge_ID(il.getC_Charge_ID());
			else if (rmal != null && rmal.getC_Charge_ID() != 0) // from rma
				iol.setC_Charge_ID(rmal.getC_Charge_ID());
		}
		// Set locator
		iol.setM_Locator_ID(M_Locator_ID);
		iol.saveEx();
		//	Create Invoice Line Link
		if (il != null)
		{
			il.setM_InOutLine_ID(iol.getM_InOutLine_ID());
			il.saveEx();
		}
	}
	
	/**
	 * Update from order/invoice/rma
	 * <ul>
	 * <li>if linked to another order/invoice/rma - remove link</li>
	 * <li>if no link set it</li>
	 * </ul>
	 * @param order
	 * @param invoice
	 * @param rma
	 */
	public void updateFrom(MOrder order, MInvoice invoice, MRMA rma)
	{
		if (order != null && order.getC_Order_ID() != 0)
		{
			setC_Order_ID (order.getC_Order_ID());
			setAD_OrgTrx_ID(order.getAD_OrgTrx_ID());
			setC_Project_ID(order.getC_Project_ID());
			setC_Campaign_ID(order.getC_Campaign_ID());
			setC_Activity_ID(order.getC_Activity_ID());
			setSalesRep_ID (order.getSalesRep_ID());
			setUser1_ID(order.getUser1_ID());
			setUser2_ID(order.getUser2_ID());

			if ( order.isDropShip() )
			{
				setM_Warehouse_ID( order.getM_Warehouse_ID() );
				setIsDropShip(order.isDropShip());
				setDropShip_BPartner_ID(order.getDropShip_BPartner_ID());
				setDropShip_Location_ID(order.getDropShip_Location_ID());
				setDropShip_User_ID(order.getDropShip_User_ID());
				if (MOrder.DELIVERYVIARULE_Shipper.equals(order.getDeliveryViaRule()) && order.getM_Shipper_ID() > 0)
				{
					setDeliveryViaRule(order.getDeliveryViaRule());
					setM_Shipper_ID(order.getM_Shipper_ID());
				}
			}
		}
		if (invoice != null && invoice.getC_Invoice_ID() != 0)
		{
			if (getC_Order_ID() == 0)
				setC_Order_ID (invoice.getC_Order_ID());
			setC_Invoice_ID (invoice.getC_Invoice_ID());
			setAD_OrgTrx_ID(invoice.getAD_OrgTrx_ID());
			setC_Project_ID(invoice.getC_Project_ID());
			setC_Campaign_ID(invoice.getC_Campaign_ID());
			setC_Activity_ID(invoice.getC_Activity_ID());
			setUser1_ID(invoice.getUser1_ID());
			setUser2_ID(invoice.getUser2_ID());
		}
		if (rma != null && rma.getM_RMA_ID() != 0)
		{
			MInOut originalIO = rma.getShipment();
			setIsSOTrx(rma.isSOTrx());
			setC_Order_ID(0);
			setC_Invoice_ID(0);
			setM_RMA_ID(rma.getM_RMA_ID());
			setAD_OrgTrx_ID(originalIO.getAD_OrgTrx_ID());
			setC_Project_ID(originalIO.getC_Project_ID());
			setC_Campaign_ID(originalIO.getC_Campaign_ID());
			setC_Activity_ID(originalIO.getC_Activity_ID());
			setUser1_ID(originalIO.getUser1_ID());
			setUser2_ID(originalIO.getUser2_ID());
		}
		saveEx();
	}
	
	/**
	 * Stock Coverage Check for Back-Date Transaction
	 * - A reversal should not be possible if there is insufficient stock coverage
	 * - A shipment should not be allowed if there is insufficient stock coverage
	 * @param reversalDate reversal date - null when it is not a reversal
	 * @return false when there is insufficient stock coverage
	 */
	private boolean stockCoverageCheckForBackDateTrx(Timestamp reversalDate)
	{
		MClientInfo info = MClientInfo.get(getCtx(), getAD_Client_ID(), get_TrxName()); 
		MAcctSchema as = info.getMAcctSchema1();
		if (!MAcctSchema.COSTINGMETHOD_AveragePO.equals(as.getCostingMethod()) 
				&& !MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(as.getCostingMethod()))
			return true;
		as.load(get_TrxName());
		if (as.getBackDateDay() == 0)
			return true;
		
		String MovementType = getMovementType();
		if (reversalDate != null && MovementType.equals(MOVEMENTTYPE_VendorReceipts)) {
			final StringBuilder selectSql = new StringBuilder();
			selectSql.append("WITH base_cd AS (");
			selectSql.append("  SELECT ");
			selectSql.append("    cd.DateAcct, ");
			selectSql.append("    cd.M_CostDetail_ID, ");
			selectSql.append("    CASE ");
			selectSql.append("      WHEN COALESCE(refcd.DateAcct, cd.DateAcct) = cd.DateAcct ");
			selectSql.append("      THEN COALESCE(cd.Ref_CostDetail_ID, cd.M_CostDetail_ID) ");
			selectSql.append("      ELSE cd.M_CostDetail_ID ");
			selectSql.append("    END AS Ref_CostDetail_ID ");
			selectSql.append("  FROM M_CostDetail cd ");
			selectSql.append("  LEFT JOIN M_CostDetail refcd ON refcd.M_CostDetail_ID = cd.Ref_CostDetail_ID ");
			selectSql.append("  WHERE cd.M_CostDetail_ID = ? ");
			selectSql.append(") ");
			selectSql.append("SELECT t.* ");
			selectSql.append("FROM M_CostDetail t ");
			selectSql.append("WHERE ");
			selectSql.append("  t.AD_Client_ID = ? ");
			selectSql.append("  AND t.C_AcctSchema_ID = ? ");
			selectSql.append("  AND t.M_Product_ID = ? ");
			selectSql.append("  AND ( ");
			selectSql.append("    t.DateAcct > (SELECT DateAcct FROM base_cd) ");
			selectSql.append("    OR ( ");
			selectSql.append("      t.DateAcct = (SELECT DateAcct FROM base_cd) ");
			selectSql.append("      AND COALESCE(t.Ref_CostDetail_ID, t.M_CostDetail_ID) > (SELECT Ref_CostDetail_ID FROM base_cd) ");
			selectSql.append("    ) ");
			selectSql.append("    OR ( ");
			selectSql.append("      t.DateAcct = (SELECT DateAcct FROM base_cd) ");
			selectSql.append("      AND COALESCE(t.Ref_CostDetail_ID, t.M_CostDetail_ID) = (SELECT Ref_CostDetail_ID FROM base_cd) ");
			selectSql.append("      AND t.M_CostDetail_ID > (SELECT M_CostDetail_ID FROM base_cd) ");
			selectSql.append("    ) ");
			selectSql.append("  ) ");
			selectSql.append("  AND t.DateAcct >= ? ");
			selectSql.append("  AND t.Processed = 'Y' ");
			selectSql.append("  AND (M_InOutLine_ID <> 0 OR C_ProjectIssue_ID <> 0) ");
			
			MMatchPO[] mMatchPOList = MMatchPO.getInOut(getCtx(), getM_InOut_ID(), get_TrxName());
			for (MMatchPO mMatchPO : mMatchPOList)
			{
				if (mMatchPO.getReversal_ID() > 0)
					continue;
				
				MCostDetail cd = MCostDetail.getOrder (as, mMatchPO.getM_Product_ID(), mMatchPO.getM_AttributeSetInstance_ID(),
						mMatchPO.getC_OrderLine_ID(), 0, reversalDate, get_TrxName());
				if (cd == null)
					continue;
				
				BigDecimal qty = cd.getQty().negate();
				List<MCostDetail> costDetailList = new ArrayList<MCostDetail>();
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try {
					pstmt = DB.prepareStatement(selectSql.toString(), get_TrxName());
					pstmt.setInt(1, cd.getM_CostDetail_ID());
					pstmt.setInt(2, getAD_Client_ID());
					pstmt.setInt(3, as.getC_AcctSchema_ID());
					pstmt.setInt(4, cd.getM_Product_ID());
					pstmt.setTimestamp(5, cd.getDateAcct());
					rs = pstmt.executeQuery();
					while (rs.next())
						costDetailList.add(new MCostDetail(getCtx(), rs, get_TrxName()));
				} catch (SQLException e) {
					throw new DBException(e, selectSql.toString());
				} finally {
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
				
				for (MCostDetail costDetail : costDetailList) {
					if (costDetail.getM_InOutLine_ID() > 0) {
						MInOutLine inoutLine = new MInOutLine(getCtx(), costDetail.getM_InOutLine_ID(), get_TrxName());
						MInOut inout = inoutLine.getParent();						
						if (inout.getReversal_ID() > 0) // reversed shipment
							continue;
						MOrder sOrder = new MOrder(getCtx(), inout.getC_Order_ID(), get_TrxName());
						if (sOrder.getLink_Order_ID() > 0) {
							MOrder lOrder = new MOrder(getCtx(), sOrder.getLink_Order_ID(), get_TrxName());
							if (lOrder.isDropShip()) // drop shipment
								continue;
						}
					} else if (costDetail.getC_ProjectIssue_ID() > 0) {
						MProjectIssue projectIssue = new MProjectIssue(getCtx(), costDetail.getC_ProjectIssue_ID(), get_TrxName());
						if (projectIssue.getReversal_ID() > 0) // reversed project issue
							continue;
					} else {
						continue;
					}
					if (costDetail.getCurrentQty().add(qty).signum() < 0) {
						log.log(Level.SEVERE, "Insufficient stock coverage" + costDetail);
						return false;
					}
				}
			}
		} else if (reversalDate == null && MovementType.equals(MOVEMENTTYPE_CustomerShipment)) {
			if (getC_Order_ID() > 0) {
				MOrder sOrder = new MOrder(getCtx(), getC_Order_ID(), get_TrxName());
				if (sOrder.getLink_Order_ID() > 0) {
					MOrder lOrder = new MOrder(getCtx(), sOrder.getLink_Order_ID(), get_TrxName());
					if (lOrder.isDropShip()) // drop shipment
						return true;
				}
			}
 			MInOutLine[] sLines = getLines(false);
			for (MInOutLine sLine : sLines) {
				int AD_Org_ID = sLine.getAD_Org_ID();
				int M_AttributeSetInstance_ID = sLine.getM_AttributeSetInstance_ID();

				if (MAcctSchema.COSTINGLEVEL_Client.equals(as.getCostingLevel()))
				{
					AD_Org_ID = 0;
					M_AttributeSetInstance_ID = 0;
				}
				else if (MAcctSchema.COSTINGLEVEL_Organization.equals(as.getCostingLevel()))
					M_AttributeSetInstance_ID = 0;
				else if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(as.getCostingLevel()))
					AD_Org_ID = 0;
				
				MCostElement ce = MCostElement.getMaterialCostElement(getCtx(), as.getCostingMethod(), AD_Org_ID);
				
				BigDecimal qty = sLine.getMovementQty();
				if (MovementType.charAt(1) == '-')	//	C- Customer Shipment - V- Vendor Return
					qty = qty.negate();
				
				ICostInfo costInfo = MCost.getCostInfo(getCtx(), getAD_Client_ID(), AD_Org_ID, sLine.getM_Product_ID(),
						as.getM_CostType_ID(), as.getC_AcctSchema_ID(), ce.getM_CostElement_ID(),
						M_AttributeSetInstance_ID, 
						getDateAcct(), null, get_TrxName());
				if (costInfo != null && costInfo.getCurrentQty().add(qty).signum() < 0) {
					log.log(Level.SEVERE, "Insufficient stock coverage" + MProduct.get(getCtx(), sLine.getM_Product_ID(), get_TrxName()));
					return false;
				}
			}
		}
		return true;
	}
	
	/**
	 * Period Closed Check for Back-Date Transaction
	 * @param reversalDate reversal date - null when it is not a reversal
	 * @return false when failed the period closed check
	 */
	private boolean periodClosedCheckForBackDateTrx(Timestamp reversalDate)
	{
		MClientInfo info = MClientInfo.get(getCtx(), getAD_Client_ID(), get_TrxName()); 
		MAcctSchema as = info.getMAcctSchema1();
		if (!MAcctSchema.COSTINGMETHOD_AveragePO.equals(as.getCostingMethod()) 
				&& !MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(as.getCostingMethod()))
			return true;
		
		if (as.getBackDateDay() == 0)
			return true;
		
		Timestamp dateAcct = reversalDate != null ? reversalDate : getDateAcct();
		
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT COUNT(*) FROM M_CostDetail ");
		sql.append("WHERE M_Product_ID IN (SELECT M_Product_ID FROM M_InOutLine WHERE M_InOut_ID=?) ");
		sql.append("AND Processed='Y' ");
		sql.append(reversalDate != null ? "AND DateAcct>=? " : "AND DateAcct>? ");
		int no = DB.getSQLValueEx(get_TrxName(), sql.toString(), get_ID(), dateAcct);
		if (no <= 0)
			return true;
		
		MInOutLine[] sLines = getLines(false);
		for (MInOutLine sLine : sLines) {
			int AD_Org_ID = sLine.getAD_Org_ID();
			int M_AttributeSetInstance_ID = sLine.getM_AttributeSetInstance_ID();

			if (MAcctSchema.COSTINGLEVEL_Client.equals(as.getCostingLevel()))
			{
				AD_Org_ID = 0;
				M_AttributeSetInstance_ID = 0;
			}
			else if (MAcctSchema.COSTINGLEVEL_Organization.equals(as.getCostingLevel()))
				M_AttributeSetInstance_ID = 0;
			else if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(as.getCostingLevel()))
				AD_Org_ID = 0;
			
			MCostElement ce = MCostElement.getMaterialCostElement(getCtx(), as.getCostingMethod(), AD_Org_ID);
			
			int M_CostDetail_ID = 0;
			if (!isSOTrx()) {
				MMatchPO[] mMatchPOList = MMatchPO.get(getCtx(), sLine.getM_InOutLine_ID(), get_TrxName());
				for (MMatchPO mMatchPO : mMatchPOList)
				{
					int C_OrderLine_ID = mMatchPO.getC_OrderLine_ID();
					Timestamp dateAcct0 = mMatchPO.getDateAcct();
					if (mMatchPO.getReversal_ID() > 0 && mMatchPO.get_ID() > mMatchPO.getReversal_ID()) {
						C_OrderLine_ID = mMatchPO.getReversal().getC_OrderLine_ID();
						dateAcct0 = mMatchPO.getReversal().getDateAcct();
					}
					MCostDetail cd = MCostDetail.getOrder(as, mMatchPO.getM_Product_ID(), mMatchPO.getM_AttributeSetInstance_ID(),
							C_OrderLine_ID, 0, dateAcct0, get_TrxName());
					if (cd != null)
						M_CostDetail_ID = cd.getM_CostDetail_ID();
				}
				
				if (M_CostDetail_ID == 0) 
				{
					MCostHistory history = MCostHistory.get(getCtx(), getAD_Client_ID(), AD_Org_ID, sLine.getM_Product_ID(), 
							as.getM_CostType_ID(), as.getC_AcctSchema_ID(), ce.getCostingMethod(), ce.getM_CostElement_ID(),
							M_AttributeSetInstance_ID, dateAcct, get_TrxName());
					if (history != null)
						M_CostDetail_ID = history.getM_CostDetail_ID();
				}
				
				if (M_CostDetail_ID > 0) {
					MCostDetail.periodClosedCheckForDocsAfterBackDateTrx(getAD_Client_ID(), as.getC_AcctSchema_ID(), 
							sLine.getM_Product_ID(), M_CostDetail_ID, dateAcct, get_TrxName());
				}
			} else {
				int M_InOutLine_ID = sLine.getM_InOutLine_ID();
				if (sLine.getReversalLine_ID() > 0 && sLine.get_ID() > sLine.getReversalLine_ID())
					M_InOutLine_ID = sLine.getReversalLine_ID();
				MCostDetail cd = MCostDetail.getShipment(as, sLine.getM_Product_ID(), M_AttributeSetInstance_ID, 
						M_InOutLine_ID, 0, get_TrxName());
				if (cd != null)
					M_CostDetail_ID = cd.getM_CostDetail_ID();
				else {
					MCostHistory history = MCostHistory.get(getCtx(), getAD_Client_ID(), AD_Org_ID, sLine.getM_Product_ID(), 
							as.getM_CostType_ID(), as.getC_AcctSchema_ID(), ce.getCostingMethod(), ce.getM_CostElement_ID(),
							M_AttributeSetInstance_ID, dateAcct, get_TrxName());
					if (history != null)
						M_CostDetail_ID = history.getM_CostDetail_ID();
				}
				
				if (M_CostDetail_ID > 0) {
					MCostDetail.periodClosedCheckForDocsAfterBackDateTrx(getAD_Client_ID(), as.getC_AcctSchema_ID(), 
							sLine.getM_Product_ID(), M_CostDetail_ID, dateAcct, get_TrxName());
				}
			}
		}
		return true;
	}
	
	// added by sysnova (not in fresh343 and also 360)
	/**
	 * @param line
	 * @param qty
	 * @param M_AttributeSetInstance_ID
	 * @return error message
	 */
	public String createCostDetail(MInOutLine line, int M_AttributeSetInstance_ID, BigDecimal qty) {
		// if matching is use, MR cost detail create in matching
		if (isUseMatching()) {
			return null;
		}

		// Get Account Schemas to create MCostDetail
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
		for (int asn = 0; asn < acctschemas.length; asn++) {
			MAcctSchema as = acctschemas[asn];

			boolean skip = false;
			if (as.getAD_OrgOnly_ID() != 0) {
				if (as.getOnlyOrgs() == null)
					as.setOnlyOrgs(MReportTree.getChildIDs(getCtx(), 0, MAcctSchemaElement.ELEMENTTYPE_Organization,
							as.getAD_OrgOnly_ID()));

				// Header Level Org
				skip = as.isSkipOrg(getAD_Org_ID());
				// Line Level Org
				skip = as.isSkipOrg(line.getAD_Org_ID());
			}
			if (skip)
				continue;

			BigDecimal costs = null;

			/**
			 * Added by Shyamal on 16-04-16 if block added when reverse then take original
			 * price from costdetail
			 */

			MCostDetail cd = null;
			if (isReversal() && line.getReversalLine_ID() > 0) {
				cd = MCostDetail.get(Env.getCtx(), "M_InOutLine_ID=?", line.getReversalLine_ID(),
						M_AttributeSetInstance_ID, as.getC_AcctSchema_ID(), line.get_TrxName());
			}

			else {
				// if Shipment CostDetail exist then get Cost from Cost Detail
				cd = MCostDetail.get(Env.getCtx(), "M_InOutLine_ID=?", line.getM_InOutLine_ID(),
						M_AttributeSetInstance_ID, as.getC_AcctSchema_ID(), line.get_TrxName());
			}

			if (cd != null)
				costs = cd.getAmt();
			if (costs == null || costs.signum() == 0) {
				ProductCost pc = new ProductCost(Env.getCtx(), line.getM_Product_ID(), M_AttributeSetInstance_ID,
						line.get_TrxName());
				pc.setQty(qty);
				// =============by ayesha for std cost @14 mar 22
				// costs = pc.getProductCosts(as, line.getAD_Org_ID(), as.getCostingMethod(), 0,
				// false);
				MProduct product = new MProduct(getCtx(), line.getM_Product_ID(), line.get_TrxName());
				Boolean isStdProduct = false;
				String costingMethod = "";
				if (product.get_ID() > 1) {
					costingMethod = product.getCostingMethod(as);
					if (costingMethod != null && MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
						isStdProduct = true;
					}
				}
				if (!isStdProduct) {
					costs = pc.getProductCosts(as, line.getAD_Org_ID(), costingMethod, 0, false);
				} else {
					// end
					costs = pc.getProductCosts(as, line.getAD_Org_ID(), as.getCostingMethod(), 0, false);
				} // ayesha end
			}
			if (costs == null || costs.signum() == 0) // zero costs OK
			{
				MProduct product = line.getProduct();
				if (product.isStocked()) {
					String error = "CurrentCost qty or rate is already -ve or will become -ve after this transaction for product: "
							+ line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID();
					log.log(Level.WARNING, error);
					return error;
				} else // ignore service
					continue;
			}
			/// costs.abs()=> abs() added by shyamal
			if (!MCostDetail.createShipment(as, line.getAD_Org_ID(), line.getM_Product_ID(), M_AttributeSetInstance_ID,
					line.getM_InOutLine_ID(), 0, costs.abs(), qty, line.getDescription(), true, getMovementDate(), 0, line.get_TrxName())) //Timestamp DateAcct, int Ref_CostDetail_ID
				return "CurrentCost qty or rate is already -ve or will become -ve after this transaction for product: "
						+ line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID();
		}
		return null;
	}

	/**
	 * @return true if matching is use
	 */
	public boolean isUseMatching() {
		// only for shipment, MR cost detail create in matching
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		boolean isShipment = dt.getDocBaseType().equals(Doc.DOCTYPE_MatShipment);
		if (!isShipment) {
			// MR for RMA does not create matching record
			if (getM_RMA_ID() > 0 && getC_Order_ID() == 0)
				return false;
			else
				return true;
		}
		/// added by shyamal on 10-12-16:when vendor return then act like MR Document
		else if (isShipment && getM_RMA_ID() > 0 && getC_Order_ID() == 0) {
			return true;
		}
		// end
		else {
			return false;
		}
	}

	// method added by shyamal on 10-12-16: set group purchase priceList when vendor
	// return
	private int getPurchasePriceList() {
		String issoTrx = "N";
		if (isSOTrx())
			issoTrx = "Y";
		String sql = "select coalesce(min(m_pricelist_id),0) from m_pricelist where  isdefault='Y' and  issopricelist='"
				+ issoTrx + "' and ad_client_id = " + getAD_Client_ID() + "";
		int PricelistID = DB.getSQLValue(get_TrxName(), sql);
		return PricelistID;
	}

	// ##################### End: T20 ####################

	// =================Start Ayesha @23/07/2020 for std cost
	/**************** SCC-0001***********Start *****************/
	public BigDecimal getCurrentcost(MInOutLine line) {
		//
		int M_CostElement_ID = DB.getSQLValue(get_TrxName(),
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			throw new AdempiereException(Msg.getMsg(getCtx(), "Cost Element Material Not Found"));
		}
		BigDecimal cost = Env.ZERO;
		String sql = "select  coalesce((currentcostprice+currentcostpricell),0) from M_cost" + " where  ad_client_id = "
				+ line.getAD_Client_ID() + " and ad_org_id=" + line.getAD_Org_ID() + " and m_product_id= "
				+ line.getM_Product_ID() + " and M_CostElement_ID=" + M_CostElement_ID;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, line.get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}

	/**************** SCC-0001******************END **********/
	protected boolean findref_m_product(int OrderM_Product_ID, int ship_m_product_id) {

		boolean found = false;
		StringBuffer sql2 = new StringBuffer("");
		PreparedStatement pstmt2 = null;
		ResultSet rs2 = null;
		sql2.append(" select m_product_id from m_product p" + " where p.isActive='Y' AND (p.m_product_id=  "
				+ OrderM_Product_ID + " OR p.ref_m_product_id = " + OrderM_Product_ID + ")");
		try {
			pstmt2 = DB.prepareStatement(sql2.toString(), get_TrxName());
			rs2 = pstmt2.executeQuery();
			while (rs2.next()) {
				if (ship_m_product_id == rs2.getInt(1)) {
					found = true;
				}
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql2.toString(), e);
		} finally {
			DB.close(rs2, pstmt2);
			rs2 = null;
			pstmt2 = null;
		}
		return found;
	}

	protected boolean findProductTDS(int M_Product_ID) {

		boolean found = false;
		StringBuffer sql2 = new StringBuffer("");
		int T_ProductTDS_ID = 0;
		sql2.append("select T_TDS_ID from m_Product mp" + " where T_TDS_ID>1 and M_Product_ID=" + M_Product_ID);
		try {
			PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), get_TrxName());
			ResultSet rs2 = pstmt2.executeQuery();
			if (rs2.next()) {
				T_ProductTDS_ID = rs2.getInt(1);
			}
			rs2.close();
			pstmt2.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql2.toString(), e);
		}
		if (T_ProductTDS_ID > 1) {
			return true;
		}
		return found;
	}
	///end sysnova	
	// =================end Ayesha @23/07/2020 for std cost
	
	/// Code added by sysnova
	/**
	 * @author Rifat 130813 Create Automatic invoice and complete it.
	 * 
	 */
	String mass = "";
	boolean res = false;

	public boolean createAutoConfirm(int p_M_PriceList_ID, int p_Inv_Bpartner_ID) {
		try {
			mass = "";
			int p_M_InOut_ID = 0;
			p_M_InOut_ID = getM_InOut_ID();
			if (p_M_InOut_ID == 0) {
				mass = "No Shipment";
				return false;
			}
			MInOut ship = new MInOut(getCtx(), p_M_InOut_ID, get_TrxName()); /// get_TrxName() added insteadof null
			if (ship.get_ID() == 0) {
				mass = "Shipment not found";
				return false;
			}
			/**
			 * Landed cost calculation for Average Invoice Costing Method
			 * 
			 * @Mail: Landed cost calculation_Draft (Revised)
			 * @Date: 14 May 2019
			 * @author Rifat
			 * 
			 */
			if (getC_Order_ID() > 1 && getC_Order().getC_DocType_ID() > 0) {
				MDocType dt = MDocType.get(getCtx(), getC_Order().getC_DocType_ID());
				if (dt.getName().equals("L/C Purchase Order")) {
					// Should not create Auto Invoice For Landed cost calculation
					return true;
				}
			}
			// Landed cost calculation
			/*
			 * if (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus())){
			 * mass="Shipment not completed"; return false; }
			 */
			MInvoice invoice = new MInvoice(ship, null);
			invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
			invoice.setDocAction(invoice.DOCACTION_Complete);
			if (p_M_PriceList_ID != 0 && ship.getM_RMA_ID() != 0)
				invoice.setM_PriceList_ID(p_M_PriceList_ID);
			if (p_Inv_Bpartner_ID != 0)
				invoice.setC_BPartner_ID(p_Inv_Bpartner_ID); // added on 05 Dec 13 by Shusmita
			invoice.setDateInvoiced(getDateAcct());
			invoice.setDateAcct(getDateAcct());
			/**  code added by Rifat
			  *  As per new SRO no.-179-Law/2022/192 inserted on dated : 01 June 2022 stated that
			  *  Dtae : 5 Sep 2022
			  */
			if (getC_Order_ID() > 1) {
				MOrder od = new MOrder(getCtx(), getC_Order_ID(), get_TrxName());											
				invoice.set_Value("Supplier_Status", od.get_ValueAsString("Supplier_Status"));
			}
			//rifat end
			if (!invoice.save()) {
				mass = "Cannot save Invoice";
				return false;
			}
			MInOutLine[] shipLines = ship.getLines(false);
			for (int i = 0; i < shipLines.length; i++) {
				MInOutLine sLine = shipLines[i];
				MInvoiceLine line = new MInvoiceLine(invoice);
				line.setShipLine(sLine);
				if (sLine.sameOrderLineUOM())
					line.setQtyEntered(sLine.getQtyEntered());
				else
					line.setQtyEntered(sLine.getMovementQty());
				line.setQtyInvoiced(sLine.getMovementQty());
				if (!line.save()) {
					mass = "Cannot save Invoice Line";
					return false;
				}
			}
			invoice.setDocAction(invoice.DOCACTION_Complete);
			boolean isProcessed = invoice.processIt(invoice.DOCACTION_Complete);
			if (isProcessed) {

				invoice.setDocStatus("CO");
				if (!invoice.save()) {
					mass = "Cannot save Invoice Line";
					return false;
				}
			} else {
				mass = "invoice not Completed";
				return false;
			}
			
			//
			if(!invoice.getDocStatus().equals(invoice.DOCSTATUS_Completed)){
				mass = "Cannot save Invoice Line";
				return false;
			}
			//
			
		} catch (Exception e) {
			mass = e.getMessage();
			return false;
			// TODO: handle exception
		}
		return true;

	}// rifat end

	// Added by Shusmita to complete the invoice of inter company

	String msg = "";

	public boolean getInvoice(int c_order_id) {
		String sql = "Select * from c_invoice where DocStatus in ('DR','IP') AND c_order_id=" + c_order_id;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName()); // get_TrxName() isteadof null
																							// by shusmita
			rs = pstmt.executeQuery();

			String docStatus = null;
			while (rs.next()) {
				MInvoice inv = new MInvoice(Env.getCtx(), rs, get_TrxName());
				int c_invoice_id = inv.getC_Invoice_ID();
				docStatus = inv.getDocStatus();
				if (docStatus.equals(inv.DOCSTATUS_Drafted) || docStatus.equals(inv.DOCSTATUS_InProgress)) {
					boolean isProcessed = false;
					isProcessed = inv.processIt(inv.DOCACTION_Complete);
					if (isProcessed) {
						inv.setDocStatus("CO");
						/// inv.save(get_TrxName());
						if (!inv.save()) {
							msg = "invoice not Completed";
							return false;
						}
					} else {
						msg = "invoice not Completed";
						return false;
					}
				}
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			msg = e.getMessage();
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
			return false;
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return true;

	}
}	//	MInOut
