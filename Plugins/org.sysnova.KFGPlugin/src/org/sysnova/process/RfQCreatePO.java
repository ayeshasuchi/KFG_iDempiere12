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
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MRfQ;
import org.compiere.model.MRfQResponse;
import org.compiere.model.MRfQResponseLine;
import org.compiere.model.MRfQResponseLineQty;
import org.compiere.model.X_C_RfQLine;
import org.compiere.model.X_M_Requisition;
import org.compiere.model.X_M_RequisitionLine;
import org.sysnova.model.MOrderExt;
import org.sysnova.model.MOrderLineExt;
import org.sysnova.model.MRequisitionExt;
import org.sysnova.model.MRfQLineExt;
import org.sysnova.model.MRfQResponseLineExt;
import org.sysnova.model.X_T_ProformaInvoice;
import org.sysnova.model.X_T_ProformaInvoiceLine;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

/**
 * Create RfQ PO. Create purchase order(s) for the resonse(s) and lines marked
 * as Selected Winner using the selected Purchase Quantity (in RfQ Line
 * Quantity)
 * 
 * @author Jorg Janke
 * @version $Id: RfQCreatePO.java,v 1.2 2006/07/30 00:51:02 jjanke Exp $
 * 
 * @author Teo Sarca, teo.sarca@gmail.com
 *         <li>BF [ 2892588 ] Create PO from RfQ is not setting correct the
 *         price fields
 *         https://sourceforge.net/tracker/?func=detail&aid=2892588&group_id=176962&atid=879332
 */
public class RfQCreatePO extends SvrProcess {
	/** RfQ */
	private int p_C_RfQ_ID = 0;
	private int p_C_DocType_ID = 0;
	private boolean p_isnoothercost = false;
	private boolean p_isothercost = false;

	/**
	 * Prepare
	 */
	protected void prepare() {
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++) {
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("C_DocType_ID"))
				p_C_DocType_ID = para[i].getParameterAsInt();
			else if (name.equals("isothercost"))
				p_isothercost = para[i].getParameterAsBoolean();
			else if (name.equals("isnoothercost"))
				p_isnoothercost = para[i].getParameterAsBoolean();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
		p_C_RfQ_ID = getRecord_ID();
	} // prepare

	/**
	 * Process. Create purchase order(s) for the resonse(s) and lines marked as
	 * Selected Winner using the selected Purchase Quantity (in RfQ Line Quantity) .
	 * If a Response is marked as Selected Winner, all lines are created (and
	 * Selected Winner of other responses ignored). If there is no response marked
	 * as Selected Winner, the lines are used.
	 * 
	 * @return message
	 */
	protected String doIt() throws Exception {
		if (p_isothercost && p_isnoothercost) {
			throw new IllegalArgumentException("Other cost or No Other cost only one shuld be yes");
		}
		if (!p_isothercost && !p_isnoothercost) {
			throw new IllegalArgumentException("Other cost or No Other cost only one shuld be yes");
		}

		MRfQ rfq = new MRfQ(getCtx(), p_C_RfQ_ID, get_TrxName());
		if (rfq.get_ID() == 0)
			throw new IllegalArgumentException("No RfQ found");
		log.info(rfq.toString());

		// Complete
		MRfQResponse[] responses = rfq.getResponses(true, true);
		log.config("#Responses=" + responses.length);
		if (responses.length == 0)
			throw new IllegalArgumentException("No completed RfQ Responses found");

		// Winner for entire RfQ
		for (int i = 0; i < responses.length; i++) {
			MRfQResponse response = responses[i];
			if (!response.isSelectedWinner())
				continue;
			//
			MBPartner bp = new MBPartner(getCtx(), response.getC_BPartner_ID(), get_TrxName());
			log.config("Winner=" + bp);
///////////////////////////////////////////////////			
			MOrderExt order = null;
			X_T_ProformaInvoice PFI = null;
			// For all Response Lines
			int RequisitionId = 0;
			int RequisitionIdOld = 0;
			MRfQResponseLine[] lines = response.getLines(false);
			for (int j = 0; j < lines.length; j++) {
				MRfQResponseLine line1 = lines[j];
				MRfQResponseLineExt line = new MRfQResponseLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());

				/// if (!line.isActive() || !line.isSelectedWinner())
				/// continue;
				// New/different BP
				if (bp == null || bp.getC_BPartner_ID() != response.getC_BPartner_ID()) {
					bp = new MBPartner(getCtx(), response.getC_BPartner_ID(), get_TrxName());
					order = null;

				}
				log.config("Line=" + line + ", Winner=" + bp);

				String sql = "select 	(select distinct m_requisition_id from m_requisitionline where  m_requisitionline_id=l.m_requisitionline_id) as reqid"
						+ " from c_rfq r" + " join c_rfqline l on(r.c_rfq_id=l.c_rfq_id)"
						+ " join c_RfQResponse rp  on(rp.c_rfq_id=r.c_rfq_id)"
						+ " join c_RfQResponseline rpl  on(rp.c_RfQResponse_id=rpl.c_RfQResponse_id and l.c_rfqline_id=rpl.c_rfqline_id)"
						+ " where r.c_rfq_id=" + response.getC_RfQ_ID() + " and C_RfQResponseLine_ID="
						+ line.getC_RfQResponseLine_ID() + " and rp.c_order_id is null";

				RequisitionId = DB.getSQLValue(get_TrxName(), sql);

				if (RequisitionId <= 0) {
					continue; // return "No Lines to create PO";
				}

				MRequisitionExt req = new MRequisitionExt(getCtx(), RequisitionId, get_TrxName());
				req.getAD_Org_ID();
				req.getDocumentNo();

				// New Order
				/// if (order == null)
				if (RequisitionIdOld != RequisitionId) {
					order = new MOrderExt(getCtx(), 0, get_TrxName());
					order.setAD_Org_ID(req.getAD_Org_ID());
					order.setPOReference(req.getDocumentNo());
					order.setM_Warehouse_ID(req.getM_Warehouse_ID());
					order.setIsSOTrx(false);
					/// order.setC_DocTypeTarget_ID();
					order.setC_DocTypeTarget_ID(p_C_DocType_ID);
					order.setBPartner(bp);
					order.setC_BPartner_Location_ID(response.getC_BPartner_Location_ID());
					order.setSalesRep_ID(rfq.getSalesRep_ID());
					// added by shyamal on 10-02-2022
					order.setC_Currency_ID(rfq.getC_Currency_ID());
					// shyamal on 15-03-2022
					if (req.getreqRecvDate() != null)
						order.setreqRecvDate(req.getreqRecvDate());
					// end
					order.saveEx();
					/// noOrders++;
					addLog(0, null, null, order.getDocumentNo());

					/**
					 * Requirement on LC Landed cost module Rifat Added 01 Nov 2022 Create Auto PFI
					 * from RFQ
					 */
					MDocType dt = MDocType.get(getCtx(), p_C_DocType_ID);
					if (dt.getName().equals("L/C Purchase Order")) {
						PFI = new X_T_ProformaInvoice(getCtx(), 0, get_TrxName());
						PFI.setAD_Org_ID(order.getAD_Org_ID());
						PFI.setPI_No("" + order.getDocumentNo());
						PFI.setPI_Date(order.getDateAcct());
						PFI.setC_BPartner_ID(order.getC_BPartner_ID());
						PFI.setC_Currency_ID(order.getC_Currency_ID());
						if (!PFI.save()) {
							throw new IllegalArgumentException("Proforma Invoice not Saved");
						}
						order.setT_ProformaInvoice_ID(PFI.get_ID());
						order.saveEx();
					}
					// Rifat End
				}
				RequisitionIdOld = RequisitionId;

				line.getC_RfQLine_ID();

				MRfQLineExt rfql = new MRfQLineExt(getCtx(), line.getC_RfQLine_ID(), get_TrxName());
				rfql.setC_Order_ID(order.getC_Order_ID());
				rfql.save();
				order.setC_RFQ_ID(rfql.getC_RfQ_ID());
				order.save();

				String Des, Des1, Des2 = "";
				// For all Qtys
				MRfQResponseLineQty[] qtys = line.getQtys(false);
				for (int k = 0; k < qtys.length; k++) {
					MRfQResponseLineQty qty = qtys[k];
					if (qty.getRfQLineQty().isActive() && qty.getRfQLineQty().isPurchaseQty()) {
						MOrderLineExt ol = new MOrderLineExt(order);
						ol.setAD_Org_ID(req.getAD_Org_ID());
						ol.setM_Product_ID(line.getRfQLine().getM_Product_ID(), qty.getRfQLineQty().getC_UOM_ID());

						if (line.getDescription() == null) {
							Des = "";
						} else {
							Des = line.getDescription();
						}
						if (line.get_ValueAsString("Description1") == null) {
							Des1 = "";
						} else {
							Des1 = line.get_ValueAsString("Description1");
						}
						if (line.get_ValueAsString("Description2") == null) {
							Des2 = "";
						} else {
							Des2 = line.get_ValueAsString("Description2");
						}

						ol.setDescription(Des.concat(" ").concat(Des1).concat(" ").concat(Des2));
						ol.setQty(qty.getRfQLineQty().getQty());

						/*
						 * /// BigDecimal price = qty.getNetAmt(); /// ol.setPrice();
						 * ///ol.setPrice(price); //ol.setPrice(line.getPrice());
						 * ol.setPrice(line.getNegotiatedPrice());
						 * ol.setPriceActual(line.getNegotiatedPrice());
						 * ol.setPriceEntered(line.getNegotiatedPrice());
						 * ol.setPriceList(line.getNegotiatedPrice());
						 * ol.setPriceCost(line.getNegotiatedPrice()); ol.saveEx();
						 */
						ol.setPrice(line.getPrice());
						ol.setPriceActual(line.getPrice());
						ol.setPriceEntered(line.getPrice());
						ol.setPriceList(line.getPrice());
						ol.setPriceCost(line.getPrice());
						//
						ol.setIsClearingExpence(p_isothercost);
						ol.setIsNoOtherCost(p_isnoothercost);
						// shyamal on 15-03-2022
						ol.setC_RfQLine_ID(line.getRfQLine().getC_RfQLine_ID());
						//
						/**
						 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
						 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
						 */

						ol.setTDSexcluding(line.getTDSexcluding());
						ol.setTDSexempted(line.getTDSexempted());
						ol.setTDSIncluding(line.getTDSIncluding());

						ol.setVDSexcluding(line.getVDSexcluding());
						ol.setVDSexempted(line.getVDSexempted());
						ol.setVDSIncluding(line.getVDSIncluding());
						ol.setVATRate(line.getVATRate());
						ol.setIsTariffRate(line.isTariffRate());
						// end

						/*
						 * copy requisition description and create new attr with prev requisition
						 * attr@Ayesha@16jul2024
						 */
						if (line.getC_RfQLine_ID() > 0) {
							if (rfql.get_ValueAsInt("M_RequisitionLine_ID") > 0) { // line.getRfQLine().getM_RequisitionLine_ID()
								String req_des = "";
								int new_M_AttributeSetInstance_ID = 0;
								X_M_RequisitionLine rlDes = new X_M_RequisitionLine(Env.getCtx(),
										rfql.get_ValueAsInt("M_RequisitionLine_ID"), get_TrxName()); // line.getRfQLine().getM_RequisitionLine_ID()
								// description
								if (rlDes.getDescription() == null) {
									req_des = "";
								} else {
									req_des = rlDes.getDescription();
								}
								// attribute
								if (rlDes.getM_AttributeSetInstance_ID() > 0) {
									new_M_AttributeSetInstance_ID = createNewAttr(rlDes.getM_AttributeSetInstance_ID());
									if (new_M_AttributeSetInstance_ID <= 0) {
										throw new IllegalArgumentException(
												"Requisition's Attribute not saved in PO line.");
									}
								}

								ol.setDescription(ol.getDescription().concat(req_des));
								if (new_M_AttributeSetInstance_ID > 0) {
									ol.setM_AttributeSetInstance_ID(new_M_AttributeSetInstance_ID);
								}
							}
						}

						// end

						ol.saveEx();

						/**
						 * Requirement on LC Landed cost module Rifat Added 01 Nov 2022 Create Auto PFI
						 * from RFQ
						 */
						MDocType dt = MDocType.get(getCtx(), p_C_DocType_ID);
						if (dt.getName().equals("L/C Purchase Order")) {
							if (PFI.get_ID() > 1) {
								X_T_ProformaInvoiceLine pfiLine = new X_T_ProformaInvoiceLine(getCtx(), 0,
										get_TrxName());
								pfiLine.setT_ProformaInvoice_ID(PFI.get_ID());
								pfiLine.setAD_Org_ID(ol.getAD_Org_ID());
								pfiLine.setM_Product_ID(ol.getM_Product_ID());
								pfiLine.setC_UOM_ID(ol.getC_UOM_ID());
								pfiLine.setQtyOrdered(ol.getQtyEntered());
								pfiLine.setPrice(ol.getPriceActual());
								if (!pfiLine.save()) {
									throw new IllegalArgumentException("Proforma Invoice Line not Saved");
								}
							}
						}
						// Rifat End
					}
				} // for all Qtys
			} // for all Response Lines
			if (order != null) {
				response.setC_Order_ID(order.getC_Order_ID());
				response.saveEx();
				return order.getDocumentNo();
			}
		}

		// Selected Winner on Line Level
		int noOrders = 0;
		for (int i = 0; i < responses.length; i++) {
			MRfQResponse response = responses[i];
			MBPartner bp = null;
			MOrderExt order = null;
			X_T_ProformaInvoice PFI = null;
			int RequisitionId = 0;
			int RequisitionIdOld = 0;
			// For all Response Lines
			MRfQResponseLine[] lines = response.getLines(false);
			for (int j = 0; j < lines.length; j++) {
				MRfQResponseLine line1 = lines[j];
				MRfQResponseLineExt line = new MRfQResponseLineExt(Env.getCtx(), line1.get_ID(), get_TrxName());
				if (!line.isActive() || !line.isSelectedWinner())
					continue;
				// New/different BP
				if (bp == null || bp.getC_BPartner_ID() != response.getC_BPartner_ID()) {
					bp = new MBPartner(getCtx(), response.getC_BPartner_ID(), get_TrxName());
					order = null;
				}
				log.config("Line=" + line + ", Winner=" + bp);

				///
				String sql = "select 	(select distinct m_requisition_id from m_requisitionline where  m_requisitionline_id=l.m_requisitionline_id) as reqid"
						+ " from c_rfq r" + " join c_rfqline l on(r.c_rfq_id=l.c_rfq_id)"
						+ " join c_RfQResponse rp  on(rp.c_rfq_id=r.c_rfq_id)"
						+ " join c_RfQResponseline rpl  on(rp.c_RfQResponse_id=rpl.c_RfQResponse_id and l.c_rfqline_id=rpl.c_rfqline_id)"
						+ " where r.c_rfq_id=" + response.getC_RfQ_ID() + " and C_RfQResponseLine_ID="
						+ line.getC_RfQResponseLine_ID() + " and rp.c_order_id is null";

				RequisitionId = DB.getSQLValue(get_TrxName(), sql);

				if (RequisitionId <= 0) {
					return "No Lines to create PO";
				}

				MRequisitionExt req = new MRequisitionExt(getCtx(), RequisitionId, get_TrxName());
				req.getAD_Org_ID();
				req.getDocumentNo();

				////
				// New Order
				/// if (order == null)
				if (RequisitionIdOld != RequisitionId) {
					order = new MOrderExt(getCtx(), 0, get_TrxName());
					order.setAD_Org_ID(req.getAD_Org_ID());
					order.setPOReference(req.getDocumentNo());
					order.setM_Warehouse_ID(req.getM_Warehouse_ID());
					order.setIsSOTrx(false);
					/// order.setC_DocTypeTarget_ID();
					order.setC_DocTypeTarget_ID(p_C_DocType_ID);
					order.setBPartner(bp);
					order.setC_BPartner_Location_ID(response.getC_BPartner_Location_ID());
					order.setSalesRep_ID(rfq.getSalesRep_ID());
					// added by shyamal on 10-02-2022
					order.setC_Currency_ID(rfq.getC_Currency_ID());
					// shyamal on 15-03-2022
					if (req.getreqRecvDate() != null)
						order.setreqRecvDate(req.getreqRecvDate());
					// end
					order.saveEx();
					noOrders++;
					addLog(0, null, null, order.getDocumentNo());
					/**
					 * Requirement on LC Landed cost module Rifat Added 01 Nov 2022 Create Auto PFI
					 * from RFQ
					 */
					MDocType dt = MDocType.get(getCtx(), p_C_DocType_ID);
					if (dt.getName().equals("L/C Purchase Order")) {
						PFI = new X_T_ProformaInvoice(getCtx(), 0, get_TrxName());
						PFI.setAD_Org_ID(order.getAD_Org_ID());
						PFI.setPI_No("" + order.getDocumentNo());
						PFI.setPI_Date(order.getDateAcct());
						PFI.setC_BPartner_ID(order.getC_BPartner_ID());
						PFI.setC_Currency_ID(order.getC_Currency_ID());
						if (!PFI.save()) {
							throw new IllegalArgumentException("Proforma Invoice not Saved");
						}
						order.setT_ProformaInvoice_ID(PFI.get_ID());
						order.saveEx();
					}
					// Rifat End
				}

				RequisitionIdOld = RequisitionId;

				MRfQLineExt rfql = new MRfQLineExt(getCtx(), line.getC_RfQLine_ID(), get_TrxName());
				rfql.setC_Order_ID(order.getC_Order_ID());
				rfql.save();
				order.setC_RFQ_ID(rfql.getC_RfQ_ID());
				order.save();

				// For all Qtys
				String Des, Des1, Des2 = "";

				MRfQResponseLineQty[] qtys = line.getQtys(false);
				for (int k = 0; k < qtys.length; k++) {
					MRfQResponseLineQty qty = qtys[k];
					if (qty.getRfQLineQty().isActive() && qty.getRfQLineQty().isPurchaseQty()) {
						MOrderLineExt ol = new MOrderLineExt(order);
						ol.setAD_Org_ID(req.getAD_Org_ID());
						ol.setM_Product_ID(line.getRfQLine().getM_Product_ID(), qty.getRfQLineQty().getC_UOM_ID());

						if (line.getDescription() == null) {
							Des = "";
						} else {
							Des = line.getDescription();
						}
						if (line.get_ValueAsString("Description1") == null) {
							Des1 = "";
						} else {
							Des1 = line.get_ValueAsString("Description1");
						}
						if (line.get_ValueAsString("Description2") == null) {
							Des2 = "";
						} else {
							Des2 = line.get_ValueAsString("Description2");
						}
						ol.setDescription(Des.concat(" ").concat(Des1).concat(" ").concat(Des2));
						ol.setQty(qty.getRfQLineQty().getQty());
						/*
						 * ///BigDecimal price = qty.getNetAmt(); ///ol.setPrice();
						 * ///ol.setPrice(price); ///ol.setPrice(line.getPrice());
						 * ol.setPrice(line.getNegotiatedPrice());
						 * ol.setPriceActual(line.getNegotiatedPrice());
						 * ol.setPriceEntered(line.getNegotiatedPrice());
						 * ol.setPriceList(line.getNegotiatedPrice());
						 * ol.setPriceCost(line.getNegotiatedPrice()); ol.saveEx();
						 */
						ol.setPrice(line.getPrice());
						ol.setPriceActual(line.getPrice());
						ol.setPriceEntered(line.getPrice());
						ol.setPriceList(line.getPrice());
						ol.setPriceCost(line.getPrice());
						//
						ol.setIsClearingExpence(p_isothercost);
						ol.setIsNoOtherCost(p_isnoothercost);
						// shyamal on 15-03-2022
						ol.setC_RfQLine_ID(line.getRfQLine().getC_RfQLine_ID());
						//
						/***
						 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
						 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
						 */

						ol.setTDSexcluding(line.getTDSexcluding());
						ol.setTDSexempted(line.getTDSexempted());
						ol.setTDSIncluding(line.getTDSIncluding());

						ol.setVDSexcluding(line.getVDSexcluding());
						ol.setVDSexempted(line.getVDSexempted());
						ol.setVDSIncluding(line.getVDSIncluding());
						ol.setVATRate(line.getVATRate());
						ol.setIsTariffRate(line.isTariffRate());
						// end
						ol.saveEx();
						/**
						 * Requirement on LC Landed cost module Rifat Added 01 Nov 2022 Create Auto PFI
						 * from RFQ
						 */
						MDocType dt = MDocType.get(getCtx(), p_C_DocType_ID);
						if (dt.getName().equals("L/C Purchase Order")) {
							if (PFI.get_ID() > 1) {
								X_T_ProformaInvoiceLine pfiLine = new X_T_ProformaInvoiceLine(getCtx(), 0,
										get_TrxName());
								pfiLine.setT_ProformaInvoice_ID(PFI.get_ID());
								pfiLine.setAD_Org_ID(ol.getAD_Org_ID());
								pfiLine.setM_Product_ID(ol.getM_Product_ID());
								pfiLine.setC_UOM_ID(ol.getC_UOM_ID());
								pfiLine.setQtyOrdered(ol.getQtyEntered());
								pfiLine.setPrice(ol.getPriceActual());
								if (!pfiLine.save()) {
									throw new IllegalArgumentException("Proforma Invoice Line not Saved");
								}
							}
						}
						// Rifat End
					}
				} // for all Qtys
			} // for all Response Lines
			if (order != null) {
				response.setC_Order_ID(order.getC_Order_ID());
				response.saveEx();
			}
		}

		/*
		 * ///newly added MRfQ rfq1 = new MRfQ (getCtx(), p_C_RfQ_ID, get_TrxName()); if
		 * (rfq.get_ID() == 0) throw new IllegalArgumentException("No RfQ found");
		 * log.info("doIt - " + rfq); // rfq1.setProcessed(true); rfq1.save();
		 * 
		 * MRfQResponse[] responses1 = rfq.getResponses (false, false); for (int i = 0;
		 * i < responses1.length; i++) { responses1[i].setProcessed(true);
		 * responses1[i].save(); } ///newly added end
		 */

		return "#" + noOrders;
	} // doIt

	/*
	 * copy requisition description and create new attr with prev requisition
	 * attr@Ayesha@16jul2024
	 */
	private int createNewAttr(int old_AttributeSetInstance_ID) {
		int m_AttributeSetInstance_ID = 0;

		MAttributeSetInstance old_mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
				old_AttributeSetInstance_ID, get_TrxName());

		MAttributeSetInstance new_mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(), 0, get_TrxName());
		new_mAttributeSetInstance.setAD_Org_ID(old_mAttributeSetInstance.getAD_Org_ID());
		new_mAttributeSetInstance.setM_AttributeSet_ID(old_mAttributeSetInstance.getM_AttributeSet_ID());
		new_mAttributeSetInstance.setDescription(old_mAttributeSetInstance.getDescription());
		new_mAttributeSetInstance.setM_Lot_ID(old_mAttributeSetInstance.getM_Lot_ID());
		new_mAttributeSetInstance.setSerNo(old_mAttributeSetInstance.getSerNo());
		new_mAttributeSetInstance.setLot(old_mAttributeSetInstance.getLot());
		new_mAttributeSetInstance.setGuaranteeDate(old_mAttributeSetInstance.getGuaranteeDate());

		if (new_mAttributeSetInstance.save()) {
			m_AttributeSetInstance_ID = new_mAttributeSetInstance.getM_AttributeSetInstance_ID();
		}
		return m_AttributeSetInstance_ID;
	}
	// end
} // RfQCreatePO
