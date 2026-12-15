package org.sysnova.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Vector;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.model.I_C_Order;
import org.compiere.model.I_C_OrderLine;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MClient;
import org.compiere.model.MConversionRate;
import org.compiere.model.MCostDetail;
import org.compiere.model.MCostElement;
import org.compiere.model.MCostVariance;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MMatchInv;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLandedCostAllocation;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MStorageOnHand;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MMatchInvExt extends MMatchInv{

	public MMatchInvExt(Properties ctx, int M_MatchInv_ID, String trxName) {
		super(ctx, M_MatchInv_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MMatchInvExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean afterSave(boolean newRecord, boolean success) {
		super.afterSave(newRecord, success);
		
		// ===================Ayesha from adempiere 360--kfg for creating cosdetail at
		// complete
		MMatchInv matchInv = new MMatchInv(Env.getCtx(), this.getM_MatchInv_ID(), get_TrxName());
		String err = createMatchInvCostDetail(matchInv);
		if (err != null && err.length() > 0) {
			s_log.warning(err);
			return false;
		}

		// ================Ayesha
		return true;
	}

	// ##################### Start: T20 ##################

	// code added by sysnova createMactInvCostDetail method added and used in
	// Doc_MatchInv.java

	public String createMactInvCostDetail(MAcctSchema as, MInvoiceLine invoiceLine) {
		BigDecimal LineNetAmt = invoiceLine.getLineNetAmt();
		BigDecimal multiplier = getQty().divide(invoiceLine.getQtyInvoiced(), 12, BigDecimal.ROUND_HALF_UP).abs();
		if (multiplier.compareTo(Env.ONE) != 0)
			LineNetAmt = LineNetAmt.multiply(multiplier);

		// Source from Doc_MatchInv.createFacts(MAcctSchema)
		// Cost Detail Record - data from Expense/IncClearing (CR) record
		// MZ Goodwill
		// Create Cost Detail Matched Invoice using Total Amount and Total Qty based on
		// InvoiceLine
		MMatchInv[] mInv = MMatchInv.getInvoiceLine(getCtx(), invoiceLine.getC_InvoiceLine_ID(), get_TrxName());
		BigDecimal tQty = Env.ZERO;
		BigDecimal tAmt = Env.ZERO;
		for (int i = 0; i < mInv.length; i++) {
			if (mInv[i].isPosted() && mInv[i].getM_MatchInv_ID() != get_ID()) {
				tQty = tQty.add(mInv[i].getQty());
				multiplier = mInv[i].getQty().divide(invoiceLine.getQtyInvoiced(), 12, BigDecimal.ROUND_HALF_UP).abs();
				tAmt = tAmt.add(invoiceLine.getLineNetAmt().multiply(multiplier));
			}
		}
		tAmt = tAmt.add(LineNetAmt); // Invoice Price

		// Different currency
		MInvoice invoice = invoiceLine.getParent();
		if (as.getC_Currency_ID() != invoice.getC_Currency_ID()) {
			tAmt = MConversionRate.convert(getCtx(), tAmt, invoice.getC_Currency_ID(), as.getC_Currency_ID(),
					invoice.getDateAcct(), invoice.getC_ConversionType_ID(), invoice.getAD_Client_ID(),
					invoice.getAD_Org_ID());
			if (tAmt == null) {
				return "AP Invoice not convertible - " + as.getName();
			}
		}

		// set Qty to negative value when MovementType is Vendor Returns
		MInOutLine receiptLine = new MInOutLine(getCtx(), getM_InOutLine_ID(), get_TrxName());
		MInOut receipt = receiptLine.getParent();
		if (receipt.getMovementType().equals(MInOut.MOVEMENTTYPE_VendorReturns)) {
			tQty = tQty.add(getQty().negate()); // Qty is set to negative value
			tAmt = tAmt.negate(); // added by shyamal on 10-12-16 : when return then qty is deducted from MCost
									// and also deduct Amt.
		} else
			tQty = tQty.add(getQty());

		// Set Total Amount and Total Quantity from Matched Invoice
		/// return msg updated by shyamal
		if (!MCostDetail.createInvoice(as, getAD_Org_ID(), getM_Product_ID(), getM_AttributeSetInstance_ID(),
				invoiceLine.getC_InvoiceLine_ID(), 0, // No cost element
				tAmt, tQty, getDescription(),getDateAcct(), 0, get_TrxName()))
			return "Current cost Qty/Rate is already -ve or will become -ve after this transaction for product: "
					+ invoiceLine.getProduct().getValue() + ". Please check product cost.";
		else
			return null;
	}
	// ##################### End: T20 ####################

	// =============================Ayesha for creating cosdetail at complete
	/*
	 * 
	 * // Elaine 2008/6/20 private String createMatchInvCostDetail() { MInvoiceLine
	 * invoiceLine = new MInvoiceLine (getCtx(), getC_InvoiceLine_ID(),
	 * get_TrxName());
	 * 
	 * // Get Account Schemas to create MCostDetail MAcctSchema[] acctschemas =
	 * MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID()); for(int asn =
	 * 0; asn < acctschemas.length; asn++) { MAcctSchema as = acctschemas[asn];
	 * 
	 * if (as.isSkipOrg(getAD_Org_ID())) { continue; }
	 * 
	 * BigDecimal LineNetAmt = invoiceLine.getLineNetAmt(); BigDecimal multiplier =
	 * getQty() .divide(invoiceLine.getQtyInvoiced(), 12, BigDecimal.ROUND_HALF_UP)
	 * .abs(); if (multiplier.compareTo(Env.ONE) != 0) LineNetAmt =
	 * LineNetAmt.multiply(multiplier);
	 * 
	 * // Source from Doc_MatchInv.createFacts(MAcctSchema) // Cost Detail Record -
	 * data from Expense/IncClearing (CR) record // MZ Goodwill // Create Cost
	 * Detail Matched Invoice using Total Amount and Total Qty based on InvoiceLine
	 * MMatchInv[] mInv = MMatchInv.getInvoiceLine(getCtx(),
	 * invoiceLine.getC_InvoiceLine_ID(), get_TrxName()); BigDecimal tQty =
	 * Env.ZERO; BigDecimal tAmt = Env.ZERO; for (int i = 0 ; i < mInv.length ; i++)
	 * { if (mInv[i].isPosted() && mInv[i].getM_MatchInv_ID() != get_ID()) { tQty =
	 * tQty.add(mInv[i].getQty()); multiplier = mInv[i].getQty()
	 * .divide(invoiceLine.getQtyInvoiced(), 12, BigDecimal.ROUND_HALF_UP).abs();
	 * tAmt = tAmt.add(invoiceLine.getLineNetAmt().multiply(multiplier)); } } tAmt =
	 * tAmt.add(LineNetAmt); //Invoice Price
	 * 
	 * // Different currency MInvoice invoice = invoiceLine.getParent(); if
	 * (as.getC_Currency_ID() != invoice.getC_Currency_ID()) { tAmt =
	 * MConversionRate.convert(getCtx(), tAmt, invoice.getC_Currency_ID(),
	 * as.getC_Currency_ID(), invoice.getDateAcct(),
	 * invoice.getC_ConversionType_ID(), invoice.getAD_Client_ID(),
	 * invoice.getAD_Org_ID()); if (tAmt == null) { return
	 * "AP Invoice not convertible - " + as.getName(); } }
	 * 
	 * // set Qty to negative value when MovementType is Vendor Returns MInOutLine
	 * receiptLine = new MInOutLine (getCtx(),getM_InOutLine_ID(), get_TrxName());
	 * MInOut receipt = receiptLine.getParent(); if
	 * (receipt.getMovementType().equals(MInOut.MOVEMENTTYPE_VendorReturns)){ tQty =
	 * tQty.add(getQty().negate()); // Qty is set to negative value tAmt =
	 * tAmt.negate(); //added by shyamal on 10-12-16 : when return then qty is
	 * deducted from MCost and also deduct Amt. } else tQty = tQty.add(getQty());
	 * 
	 * // Set Total Amount and Total Quantity from Matched Invoice /// if(!) &&
	 * Return msg added by shyamal on 08-06-16 if(!MCostDetail.createInvoice(as,
	 * getAD_Org_ID(), getM_Product_ID(), getM_AttributeSetInstance_ID(),
	 * invoiceLine.getC_InvoiceLine_ID(), 0, // No cost element tAmt, tQty,
	 * getDescription(), get_TrxName())) { return
	 * "Current cost Qty/Rate is already -ve or will become -ve after this transaction for product: "
	 * + invoiceLine.getProduct().getValue()+". Please check product cost."; } //
	 * end MZ }
	 * 
	 * return ""; }
	 */

	/*
	 * for creating cosdetail at complete, Taken from Doc_MatchInv, change as
	 * required
	 */
	// Elaine 2008/6/20
	// ================= Start Ayesha 26/06/2020
	// private String createMatchInvCostDetail(MAcctSchema as) 1
	private String createMatchInvCostDetail(MMatchInv matchInv) {
		MInvoiceLine m_invoiceLine = new MInvoiceLine(getCtx(), getC_InvoiceLine_ID(), get_TrxName());
		MInOutLineExt m_receiptLine = new MInOutLineExt(getCtx(), getM_InOutLine_ID(), get_TrxName());
		// =================End Ayesha 26/06/2020
		if (m_invoiceLine != null && m_invoiceLine.get_ID() > 0 && m_receiptLine != null
				&& m_receiptLine.get_ID() > 0) {
			// =================Start Ayesha 26/06/2020
			// Get Account Schemas to create MCostDetail
			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
			for (int asn = 0; asn < acctschemas.length; asn++) {
				MAcctSchema as = acctschemas[asn];
				// MMatchInv matchInv = (MMatchInv)getPO();
				// =================End Ayesha 26/06/2020
				BigDecimal LineNetAmt = m_invoiceLine.getLineNetAmt();
				BigDecimal multiplier = getQty().divide(m_invoiceLine.getQtyInvoiced(), 12, RoundingMode.HALF_UP);
				if (multiplier.compareTo(Env.ONE) != 0)
					LineNetAmt = LineNetAmt.multiply(multiplier);

				// MZ Goodwill
				// Create Cost Detail Matched Invoice using Total Amount and Total Qty based on
				// InvoiceLine
				MMatchInv[] mInv = MMatchInv.getInvoiceLine(getCtx(), m_invoiceLine.getC_InvoiceLine_ID(),
						get_TrxName());
				BigDecimal tQty = Env.ZERO;
				BigDecimal tAmt = Env.ZERO;
				for (int i = 0; i < mInv.length; i++) {
					if (mInv[i].isPosted() && mInv[i].getM_MatchInv_ID() != get_ID()
							&& mInv[i].getM_AttributeSetInstance_ID() == matchInv.getM_AttributeSetInstance_ID()) {
						tQty = tQty.add(mInv[i].getQty());
						multiplier = mInv[i].getQty().divide(m_invoiceLine.getQtyInvoiced(), 12, RoundingMode.HALF_UP);
						tAmt = tAmt.add(m_invoiceLine.getLineNetAmt().multiply(multiplier));
					}
				}
				tAmt = tAmt.add(LineNetAmt); // Invoice Price

				// Different currency
				MInvoice invoice = m_invoiceLine.getParent();
				if (as.getC_Currency_ID() != invoice.getC_Currency_ID()) {
					tAmt = MConversionRate.convert(getCtx(), tAmt, invoice.getC_Currency_ID(), as.getC_Currency_ID(),
							invoice.getDateAcct(), invoice.getC_ConversionType_ID(), invoice.getAD_Client_ID(),
							invoice.getAD_Org_ID());
					if (tAmt == null) {
						return "AP Invoice not convertible - " + as.getName();
					}
				}

				// set Qty to negative value when MovementType is Vendor Returns
				MInOut receipt = m_receiptLine.getParent();
				if (receipt.getMovementType().equals(MInOut.MOVEMENTTYPE_VendorReturns)) {
					tQty = tQty.add(getQty().negate()); // Qty is set to negative value
					tAmt = tAmt.negate(); // added by shyamal on 10-12-16 : when return then qty is deducted from MCost
											// and also deduct Amt.
				} else
					tQty = tQty.add(getQty());

				// Set Total Amount and Total Quantity from Matched Invoice
				/// && Return msg added by shyamal on 08-06-16
				if (!MCostDetail.createInvoice(as, getAD_Org_ID(), getM_Product_ID(),
						matchInv.getM_AttributeSetInstance_ID(), m_invoiceLine.getC_InvoiceLine_ID(), 0, // No cost
																											// element
						tAmt, tQty, getDescription(),getDateAcct(),0,  get_TrxName())) {
					// return "Failed to create cost detail record";
					return "Current cost Qty/Rate is already -ve or will become -ve after this transaction for product: "
							+ m_invoiceLine.getProduct().getValue() + ". Please check product cost.";

				}

				Map<Integer, BigDecimal> landedCostMap = new LinkedHashMap<Integer, BigDecimal>();
				I_C_OrderLine orderLine = m_receiptLine.getC_OrderLine();
				if (orderLine == null)
					return "";

				int C_OrderLine_ID = orderLine.getC_OrderLine_ID();
				MOrderLandedCostAllocation[] allocations = MOrderLandedCostAllocation.getOfOrderLine(C_OrderLine_ID,
						get_TrxName());
				for (MOrderLandedCostAllocation allocation : allocations) {
					BigDecimal totalAmt = allocation.getAmt();
					BigDecimal totalQty = allocation.getQty();
					BigDecimal amt = totalAmt.multiply(tQty).divide(totalQty, 12, RoundingMode.HALF_UP);
					if (orderLine.getC_Currency_ID() != as.getC_Currency_ID()) {
						I_C_Order order = orderLine.getC_Order();
						Timestamp dateAcct = order.getDateAcct();
						BigDecimal rate = MConversionRate.getRate(order.getC_Currency_ID(), as.getC_Currency_ID(),
								dateAcct, order.getC_ConversionType_ID(), order.getAD_Client_ID(),
								order.getAD_Org_ID());
						if (rate == null) {
							String p_Error = "Purchase Order not convertible - " + as.getName();
							return null;
						}
						amt = amt.multiply(rate);
						if (amt.scale() > as.getCostingPrecision())
							amt = amt.setScale(as.getCostingPrecision(), RoundingMode.HALF_UP);
					}
					int elementId = allocation.getC_OrderLandedCost().getM_CostElement_ID();
					BigDecimal elementAmt = landedCostMap.get(elementId);
					if (elementAmt == null) {
						elementAmt = amt;
					} else {
						elementAmt = elementAmt.add(amt);
					}
					landedCostMap.put(elementId, elementAmt);
				}

				for (Integer elementId : landedCostMap.keySet()) {
					BigDecimal amt = landedCostMap.get(elementId);
					if (!MCostDetail.createShipment(as, getAD_Org_ID(), getM_Product_ID(),
							matchInv.getM_AttributeSetInstance_ID(), m_receiptLine.getM_InOutLine_ID(), elementId, amt,
							tQty, getDescription(), false, getDateAcct(),0,get_TrxName())) {
						return "Failed to create cost detail record";
					}
				}
				// end MZ
			}

			/////////////////// Std porduct Variance////////////////////////////
			/**
			 * Rifat blocked 08 Mar 2022 Move this code in invoice Mating
			 */
			// Rifat added for auto batchclose or not
			// MInvoiceLine m_invoiceLine = new MInvoiceLine (getCtx(),
			// getC_InvoiceLine_ID(), get_TrxName());
			// MInOutLine m_receiptLine = new MInOutLine (getCtx(),getM_InOutLine_ID(),
			// get_TrxName());
			boolean isAutobatchclose = true;
			MInvoice m_invoice = new MInvoice(getCtx(), m_invoiceLine.getC_Invoice_ID(), get_TrxName());
			MInOut m_receipt = new MInOut(getCtx(), m_receiptLine.getM_InOut_ID(), get_TrxName());
			MOrderLineExt ol = new MOrderLineExt(getCtx(), m_receiptLine.getC_OrderLine_ID(), get_TrxName());
			if (!m_receiptLine.isBatchclosing() && m_receiptLine.getC_OrderLine_ID() > 1 && !m_receipt.isSOTrx()
					 && m_receiptLine.getM_Product_ID() != 0
					&& m_invoiceLine.getM_InOutLine_ID() != 0) {
				MAcctSchema as = acctschemas[0];
				int mOrder_ID = ol.getC_Order_ID();// rifat added for get pricelist_ID
				MOrder mOrde = new MOrder(getCtx(), ol.getC_Order_ID(), get_TrxName());
				MDocType dt2 = MDocType.get(getCtx(), mOrde.getC_DocType_ID());
				MProduct product1 = new MProduct(getCtx(), m_receiptLine.getM_Product_ID(), get_TrxName());
				if (m_receiptLine != null && m_receiptLine.getC_OrderLine_ID() > 1 && !m_receipt.isSOTrx()) {
					if (m_receipt.getC_Order().getC_DocType_ID() > 0) {
						if (dt2.getName().equals("L/C Purchase Order")) {
							isAutobatchclose = false;
						} 
					}
				}
				if (as.getC_Currency_ID() != mOrde.getC_Currency_ID()) { // for LC
					isAutobatchclose = false;
				}
				if (!ol.isNoOtherCost()) {
					isAutobatchclose = false;
				}
				if (m_receiptLine.isBatchclosing()) {
					isAutobatchclose = false;
				}
				if (as.getC_Currency_ID() != m_invoice.getC_Currency_ID()) {
					isAutobatchclose = false;
				}
				/**
				 * Rifat added functionality to stop transactions for service products (except assets) and non-stock products.
				 * Date 21 Nov 2024
				 * Mail: Mismatch in standard costing of product assets
				 * IssueNo 3
				 */
				MProduct prod = new MProduct(getCtx(), m_invoiceLine.getM_Product_ID(), get_TrxName());
				if(prod.isService()) {
					if(prod.getProductType().compareTo(MProduct.PRODUCTTYPE_Asset)!=0) {
						isAutobatchclose = false;
					}
				}
				if(!prod.isStocked()) {
					isAutobatchclose = false;
				}// Rifat End  21 Nov 2024
				
				if (product1.get_ID() > 1 && product1.isItem()) {
					String costingMethod = product1.getCostingMethod(as);
					if (costingMethod == null) {
						isAutobatchclose = false;
						String p_Error = "No Costing Method For Product: " + product1.getValue() + "-"
								+ product1.getName();
						return null;
					}
					if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
						int M_AttributeSet_ID = product1.getM_AttributeSet_ID();
						if (M_AttributeSet_ID < 1) {
							isAutobatchclose = false;
							String p_Error = "M_AttributeSet_ID setup Not Found For Product: " + product1.getValue()
									+ "-" + product1.getName() + " <br> Please contact with IT dept.";
							return null;
						}
					} else {
						isAutobatchclose = false;
					}
				} else {
					isAutobatchclose = false;
				}
			} else {
				isAutobatchclose = false;
			}
			if (isAutobatchclose) {
				BigDecimal matchQty=getQty();
				if (m_invoiceLine.getM_Product_ID() > 1 && m_invoiceLine.getM_InOutLine_ID() > 1) {
					ArrayList costElement = new ArrayList();
					MProduct product = new MProduct(getCtx(), m_receiptLine.getM_Product_ID(), get_TrxName());
					
					MAcctSchema as = acctschemas[0];
					costElement = getCurrentCost(product, 0, as, m_invoiceLine.getAD_Org_ID(), as.getM_CostType_ID(),
							as.getCostingMethod(), matchQty, 0, true, get_TrxName());

					if (costElement != null) {// for other cost element
						for (int j = 0; j < costElement.size(); j++) {

							Vector costElementData = (Vector) costElement.get(j);
							int M_CostElement_ID1 = Integer.parseInt("" + costElementData.get(0));
							MCostVariance mCostVariance = new MCostVariance(getCtx(), 0, get_TrxName());
							int M_CostElement_ID = mCostVariance.getCost_Element_Variance(M_CostElement_ID1, as,
									get_TrxName());
							if (M_CostElement_ID < 1) {
								String p_Error = "M_CostElementvariance_ID not found for M_CostElement_ID="
										+ M_CostElement_ID1;
								return null;
							}
							BigDecimal amt = (BigDecimal) costElementData.get(1);
							BigDecimal totalamt = amt.multiply(matchQty);
							if (totalamt.signum() == 0) {
								continue;
							}

							MMatchInv[] matchInvoices = MMatchInv.getInvoiceLine(getCtx(),
									m_invoiceLine.getC_InvoiceLine_ID(), get_TrxName());
							MMatchInv minv = matchInvoices[0];

							if (minv.get_ID() < 1) {
								String p_Error = "No matching found During Batch closing";
								return null;
							}
							String retValue = mCostVariance.createCostVariancedetail(m_receiptLine.getAD_Org_ID(),
									m_receiptLine.getM_Product_ID(), matchInv.getM_AttributeSetInstance_ID(),
									minv.get_ID(), M_CostElement_ID, amt.negate(), matchQty,
									"M_MatchInv_ID", m_receiptLine.get_TrxName(), "N", "");
							if (retValue.compareTo("@OK@") != 0) {
								MCostElement cl = new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
								String p_Error = cl.getName() + " not Saved <br>" + retValue;
								return null;
							}
							retValue = mCostVariance.Savecostvariance_average(get_TrxName(),
									m_receiptLine.getAD_Org_ID(), amt.negate(), matchQty,
									matchInv.getM_AttributeSetInstance_ID(), M_CostElement_ID,
									m_receiptLine.getM_Product_ID());
							if (retValue.compareTo("@OK@") != 0) {
								MCostElement cl = new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
								String p_Error = cl.getName() + " not Saved for Org_ID=" + getAD_Org_ID() + "<br>"
										+ retValue;
								return null;
							}
						}
					}
					costElement = null;
					costElement = getMaterialCurrentCost(product, 0, as, m_receiptLine.getAD_Org_ID(),
							as.getM_CostType_ID(), as.getCostingMethod(), matchQty, 0, true,
							get_TrxName());
					if (costElement != null) {// for Only Material cost element
						for (int j = 0; j < costElement.size(); j++) {
							Vector costElementData = (Vector) costElement.get(j);
							int M_CostElement_ID1 = Integer.parseInt("" + costElementData.get(0));
							MCostVariance mCostVariance = new MCostVariance(getCtx(), 0, get_TrxName());
							int M_CostElement_ID = mCostVariance.getCost_Element_Variance(M_CostElement_ID1, as,
									get_TrxName());
							if (M_CostElement_ID < 1) {
								String p_Error = "M_CostElementvariance_ID not found for M_CostElement_ID="
										+ M_CostElement_ID1;
								return null;
							}
							BigDecimal amt = (BigDecimal) costElementData.get(1);
							BigDecimal varianceAmtPerunit = m_invoiceLine.getPriceEntered().subtract(amt);
							BigDecimal varianceAmttotal = varianceAmtPerunit.multiply(matchQty);

							if (varianceAmtPerunit.signum() != 0) {
								// MCostVariance mCostVariance=new MCostVariance (getCtx(), 0, get_TrxName());
								String retValue = mCostVariance.Savecostvariance_average(get_TrxName(), getAD_Org_ID(),
										varianceAmtPerunit, matchQty, matchInv.getM_AttributeSetInstance_ID(),
										M_CostElement_ID, m_receiptLine.getM_Product_ID());
								if (retValue.compareTo("@OK@") != 0) {
									MCostElement cl = new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
									String p_Error = cl.getName() + " not Saved for Org_ID=" + getAD_Org_ID() + "<br>"
											+ retValue;
									return null;
								}
							}
						}
					}
					m_receiptLine.setisBatchclosing(true);
					if (!m_receiptLine.save()) {
						String lastError = CLogger.retrieveErrorString("");
						String p_Error = "MR Line Not Updated during Invoice Creation." + lastError;
						return null;
					}
					boolean commitok = updateQtyOnhand(m_receiptLine,matchQty,matchInv.getM_AttributeSetInstance_ID());
					if (!commitok) {
						String lastError = CLogger.retrieveErrorString("");
						String p_Error = "updateQtyOnhand Problem. " + product.getValue() + " - " + lastError
								+ lastErrorMsg;
						return null;
					}
				}
			}
		}

		return "";
	}
	String lastErrorMsg ="";
	public boolean updateQtyOnhand(MInOutLine line1, BigDecimal matchQty, int M_AttributeSetInstance_D){

		boolean commitok=true;
		lastErrorMsg ="";
		try {
			//Vector line1=(Vector)infodata.get(lotPickcomboID);
			int M_Product_ID=line1.getM_Product_ID();
			MProduct product=new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
			int M_InOutLine_ID=line1.get_ID();
			MInOutLine sLine=new MInOutLine(Env.getCtx(), M_InOutLine_ID, get_TrxName());
			MInOut m= new MInOut(Env.getCtx(), sLine.getM_InOut_ID(), get_TrxName());
			
			Timestamp dateMPolicy= null;
			MStorageOnHand[] storages = null;
			
			if(matchQty.compareTo(Env.ZERO) > 0){
				storages = MStorageOnHand.getWarehouse(Env.getCtx(), 0,
						sLine.getM_Product_ID(), M_AttributeSetInstance_D, null,
						MClient.MMPOLICY_FiFo.equals(product.getMMPolicy()), false,
						sLine.getM_Locator_ID(), get_TrxName());
			}
			if (dateMPolicy == null && storages.length > 0)
				dateMPolicy = storages[0].getDateMaterialPolicy();
			
			if (!MStorageOnHand.removeNotClosingQty(Env.getCtx(), m.getM_Warehouse_ID(),
					sLine.getM_Locator_ID(),
					sLine.getM_Product_ID(),
					sLine.getM_AttributeSetInstance_ID(),
					matchQty,dateMPolicy,get_TrxName()))
			{
				commitok=false;
				
			}

		} 
		catch (Exception e1) {
			commitok=false;
			lastErrorMsg=e1.getMessage();
			//String lastError = CLogger.retrieveErrorString("");
			//retMsg = "" +e1.getMessage();
		}
		return commitok;
		
	}

	public static ArrayList getMaterialCurrentCost(MProduct product, int M_ASI_ID, MAcctSchema as, int Org_ID,
			int M_CostType_ID, String costingMethod, BigDecimal qty, int C_OrderLine_ID, boolean zeroCostsOK,
			String trxName) {
		int M_CostElement_ID = DB.getSQLValue(trxName,
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ product.getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			throw new AdempiereException(Msg.getMsg(product.getCtx(), "Cost Element Material Not Found"));
		}
		ArrayList data = new ArrayList();

		String CostingLevel = product.getCostingLevel(as);
		if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
			Org_ID = 0;
		String sql = "SELECT" + " COALESCE(SUM(c.CurrentCostPrice+c.CurrentCostPriceLL),0),c.M_CostElement_ID," // 1
				+ " ce.CostElementType, ce.CostingMethod," // 2,3
				+ " c.Percent," // 4,5
				+ " COALESCE(SUM(c.CurrentCostPriceLL),0) " // 6
				+ " FROM M_Cost c" + " JOIN M_CostElement ce ON (c.M_CostElement_ID=ce.M_CostElement_ID) "
				+ " WHERE c.AD_Client_ID=? AND c.AD_Org_ID=?" // #1/2
				+ " AND c.M_Product_ID=?" // #3
				+ " AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)" // #4
				+ " AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=?" // #5/6
				+ " AND (ce.CostingMethod IS not NULL) and CostingMethod='S' and costelementtype='M' "
				+ " AND ce.isactive='Y' "
				+ "GROUP BY ce.CostElementType, ce.CostingMethod, c.Percent, c.M_CostElement_ID";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, product.getAD_Client_ID());
			pstmt.setInt(2, Org_ID);
			pstmt.setInt(3, product.getM_Product_ID());
			pstmt.setInt(4, M_ASI_ID);
			pstmt.setInt(5, M_CostType_ID);
			pstmt.setInt(6, as.getC_AcctSchema_ID());
			// pstmt.setInt (7, MCostElement_ID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				BigDecimal currentCostPrice = rs.getBigDecimal(1);
				if (currentCostPrice != null && currentCostPrice.signum() != 0) {
					BigDecimal Othercost = Env.ZERO;
					if (M_CostElement_ID == rs.getInt(2)) {
						//FOHcost = getCurrentcostFOH(product, Org_ID, trxName);
						Othercost = getOtherCurrentcost(product,M_ASI_ID,as,Org_ID,M_CostType_ID,costingMethod,qty,C_OrderLine_ID,zeroCostsOK,trxName);
						// Amortization and FOH
					}
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(1).add(Othercost));
					data.add(line);
				}
			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return data;
	} // getCurrentCost
	
	public static BigDecimal getCurrentcostFOH(MProduct product,int Org_ID,String trxName) {
		//
		
		BigDecimal cost=Env.ZERO;
		String sql = "select  coalesce((currentcostprice+currentcostpricell),0) from M_cost c"
				+ " JOIN M_CostElement ce ON (c.M_CostElement_ID=ce.M_CostElement_ID)"
				+ " where ce.isactive='Y' and c.ad_client_id = "+product.getAD_Client_ID()
				+ " and c.ad_org_id="+Org_ID
				+ " and c.m_product_id= "+product.getM_Product_ID()
				+ " and ce.Name='Factory Overhead Absorption'";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, trxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) 
			{
				cost=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			//log.log(Level.SEVERE, sql, e);
		}
		return cost;
	}
	
	public static BigDecimal getOtherCurrentcost(MProduct product, int M_ASI_ID, MAcctSchema as, int Org_ID,
			int M_CostType_ID, String costingMethod, BigDecimal qty, int C_OrderLine_ID, boolean zeroCostsOK,
			String trxName) {
		int M_CostElement_ID = DB.getSQLValue(trxName,
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ product.getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			throw new AdempiereException(Msg.getMsg(product.getCtx(), "Cost Element Material Not Found"));
		}
		BigDecimal amount=Env.ZERO;

		String CostingLevel = product.getCostingLevel(as);
		if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
			Org_ID = 0;
		String sql = "SELECT" + " COALESCE(SUM(c.CurrentCostPrice+c.CurrentCostPriceLL),0),c.M_CostElement_ID," // 1
				+ " ce.CostElementType, ce.CostingMethod," // 2,3
				+ " c.Percent," // 4,5
				+ " COALESCE(SUM(c.CurrentCostPriceLL),0) " // 6
				+ " FROM M_Cost c" + " JOIN M_CostElement ce ON (c.M_CostElement_ID=ce.M_CostElement_ID) "
				+ " WHERE c.AD_Client_ID=? AND c.AD_Org_ID=?" // #1/2
				+ " AND c.M_Product_ID=?" // #3
				+ " AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)" // #4
				+ " AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=?" // #5/6
				+ " AND (ce.CostingMethod IS not NULL) and CostingMethod='S' and costelementtype='X' "
				+ " AND ce.isactive='Y' "
				+ "GROUP BY ce.CostElementType, ce.CostingMethod, c.Percent, c.M_CostElement_ID";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, product.getAD_Client_ID());
			pstmt.setInt(2, Org_ID);
			pstmt.setInt(3, product.getM_Product_ID());
			pstmt.setInt(4, M_ASI_ID);
			pstmt.setInt(5, M_CostType_ID);
			pstmt.setInt(6, as.getC_AcctSchema_ID());
			// pstmt.setInt (7, MCostElement_ID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				BigDecimal currentCostPrice = rs.getBigDecimal(1);
				if (currentCostPrice != null && currentCostPrice.signum() != 0) {
					amount=amount.add(rs.getBigDecimal(1));
				}
			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return amount;
	} // getCurrentCost

	public static ArrayList getCurrentCost(MProduct product, int M_ASI_ID, MAcctSchema as, int Org_ID,
			int M_CostType_ID, String costingMethod, BigDecimal qty, int C_OrderLine_ID, boolean zeroCostsOK,
			String trxName) {
		ArrayList data = new ArrayList();

		String CostingLevel = product.getCostingLevel(as);
		if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
			Org_ID = 0;
		String sql = "SELECT" + " COALESCE(SUM(c.CurrentCostPrice),0),c.M_CostElement_ID," // 1
				+ " ce.CostElementType, ce.CostingMethod," // 2,3
				+ " c.Percent," // 4,5
				+ " COALESCE(SUM(c.CurrentCostPriceLL),0) " // 6
				+ " FROM M_Cost c" + " JOIN M_CostElement ce ON (c.M_CostElement_ID=ce.M_CostElement_ID) "
				+ "WHERE c.AD_Client_ID=? AND c.AD_Org_ID=?" // #1/2
				+ " AND c.M_Product_ID=?" // #3
				+ " AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)" // #4
				+ " AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=?" // #5/6
				+ " AND (ce.CostingMethod IS NULL) " + " AND ce.isactive='Y' "
				+ "GROUP BY ce.CostElementType, ce.CostingMethod, c.Percent, c.M_CostElement_ID";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, product.getAD_Client_ID());
			pstmt.setInt(2, Org_ID);
			pstmt.setInt(3, product.getM_Product_ID());
			pstmt.setInt(4, M_ASI_ID);
			pstmt.setInt(5, M_CostType_ID);
			pstmt.setInt(6, as.getC_AcctSchema_ID());
			// pstmt.setInt (7, MCostElement_ID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				BigDecimal currentCostPrice = rs.getBigDecimal(1);
				if (currentCostPrice != null && currentCostPrice.signum() != 0) {
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(1));
					data.add(line);
				}
			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;
	} // getCurrentCost

	// ===========================Ayesha
}
