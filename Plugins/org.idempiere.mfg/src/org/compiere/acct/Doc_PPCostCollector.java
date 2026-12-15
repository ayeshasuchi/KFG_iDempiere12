/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 Adempiere, Inc. All Rights Reserved.               *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * Copyright (C) 2003-2007 e-Evolution,SC. All Rights Reserved.               *
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *****************************************************************************/
package org.compiere.acct;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Properties;
import java.util.Vector;

import org.adempiere.exceptions.DBException;
import org.adempiere.model.engines.CostEngine;
import org.compiere.model.MAccount;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCostDetail;
import org.compiere.model.MCostElement;
import org.compiere.model.MCostVariance;
import org.compiere.model.MDocType;
import org.compiere.model.MProduct;
import org.compiere.model.ProductCost;
import org.compiere.model.Query;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.libero.model.MPPCostCollector;
import org.libero.model.MPPOrder;
import org.libero.model.MPPOrderBOMLine;
import org.libero.model.RoutingService;
import org.libero.model.RoutingServiceFactory;

/**
 *  Post Cost Collector
 *  <pre>
 *  Table:              PP_Cost_Collector
 *  Document Types:     MOP
 *  </pre>
 *  @author victor.perez@e-evolution.com http://www.e-evolution.com
 */
//Start Ayesha@09/08/2020 for std cost

/****************
 * SL-0001**************************** Change costcollector Documents for Kazi
 * food Standard Costing
 * 
 * @Date 09 jul 2017 Rifat Reason: Add Cost element Std value during issue
 *       posing Request From KFI consultant
 */
//end Ayesha@09/08/2020 for std cost
public class Doc_PPCostCollector extends Doc {
	/**
	 * Constructor
	 * 
	 * @param ass     accounting schemata
	 * @param rs      record
	 * @param trxName trx
	 */
	public Doc_PPCostCollector(MAcctSchema ass, ResultSet rs, String trxName) {
		super(ass, MPPCostCollector.class, rs, MDocType.DOCBASETYPE_ManufacturingCostCollector, trxName);
	} // Doc Cost Collector

	/** Pseudo Line */
	protected DocLine_CostCollector m_line = null;

	/** Collector Cost */
	protected MPPCostCollector m_cc = null;

	/** Routing Service */
	protected RoutingService m_routingService = null;

	/**
	 * Load Document Details
	 * 
	 * @return error message or null
	 */
	protected String loadDocumentDetails() {
		setC_Currency_ID(NO_CURRENCY);
		m_cc = (MPPCostCollector) getPO();
		setDateDoc(m_cc.getMovementDate());
		setDateAcct(m_cc.getMovementDate());

		// Pseudo Line
		m_line = new DocLine_CostCollector(m_cc, this);
		m_line.setQty(m_cc.getMovementQty(), false); // sets Trx and Storage Qty

		// Pseudo Line Check
		if (m_line.getM_Product_ID() == 0)
			log.warning(m_line.toString() + " - No Product");
		log.fine(m_line.toString());

		// Load the RoutingService
		m_routingService = RoutingServiceFactory.get().getRoutingService(m_cc.getAD_Client_ID());

		return null;
	} // loadDocumentDetails

	/**
	 * Get Balance
	 * 
	 * @return Zero (always balanced)
	 */
	public BigDecimal getBalance() {
		BigDecimal retValue = Env.ZERO;
		return retValue;
	} // getBalance

	/**
	 * Create Facts (the accounting logic) for
	 * 
	 * @param as accounting schema
	 * @return Fact
	 */
	public ArrayList<Fact> createFacts(MAcctSchema as) {
		setC_Currency_ID(as.getC_Currency_ID());
		final ArrayList<Fact> facts = new ArrayList<Fact>();

		if (MPPCostCollector.COSTCOLLECTORTYPE_MaterialReceipt.equals(m_cc.getCostCollectorType())) {
			facts.add(createMaterialReceipt(as));
		} else if (MPPCostCollector.COSTCOLLECTORTYPE_ComponentIssue.equals(m_cc.getCostCollectorType())) {
			facts.add(createComponentIssue(as));
		} else if (MPPCostCollector.COSTCOLLECTORTYPE_MethodChangeVariance.equals(m_cc.getCostCollectorType())) {
			facts.add(createVariance(as, ProductCost.ACCTTYPE_P_MethodChangeVariance));
		} else if (MPPCostCollector.COSTCOLLECTORTYPE_UsegeVariance.equals(m_cc.getCostCollectorType())) {
			// Start Ayesha@09/08/2020 for std cost
			// facts.add(createVariance(as, ProductCost.ACCTTYPE_P_UsageVariance));
			// ****Added********SL-0001******Added*********
			// facts.add(createVariance(as, ProductCost.ACCTTYPE_P_UsageVariance));
			facts.add(createUsageVariance(as, ProductCost.ACCTTYPE_P_UsageVariance));
			/******** end********SL-0001**********end ******************/

		}
		/**
		 * Block Rifat
		 *
		 * else if
		 * (MPPCostCollector.COSTCOLLECTORTYPE_UsegeVariance.equals(m_cc.getCostCollectorType()))
		 * { facts.add(createVariance(as, ProductCost.ACCTTYPE_P_UsageVariance)); }
		 */

		// end Ayesha@09/08/2020 for std cost
		else if (MPPCostCollector.COSTCOLLECTORTYPE_RateVariance.equals(m_cc.getCostCollectorType())) {
			facts.add(createVariance(as, ProductCost.ACCTTYPE_P_RateVariance));
		} else if (MPPCostCollector.COSTCOLLECTORTYPE_MixVariance.equals(m_cc.getCostCollectorType())) {
			facts.add(createVariance(as, ProductCost.ACCTTYPE_P_MixVariance));
		} else if (MPPCostCollector.COSTCOLLECTORTYPE_ActivityControl.equals(m_cc.getCostCollectorType())) {
			facts.addAll(createActivityControl(as));
		}
		//
		// Start Ayesha@09/08/2020 for std cost
		// ****Added********SL-0001******Added*********
		else if (MPPCostCollector.COSTCOLLECTORTYPE_YeildVariance.equals(m_cc.getCostCollectorType())) {
			facts.add(createYeildVariance(as));
		} else if (MPPCostCollector.COSTCOLLECTORTYPE_VarianceAdjustment.equals(m_cc.getCostCollectorType())) {
			facts.add(createVarianceAdjustment(as, ProductCost.ACCTTYPE_P_UsageVariance));
		}
		// ****end********SL-0001******end*********

		/****************
		 * MV-0001************START**************** Create MFGMove Documents for KFG
		 * Standard Costing
		 * 
		 * @Date 05 Nov 2019 Sysnova @ Rifat Request From KFG consultant
		 */
		else if (MPPCostCollector.COSTCOLLECTORTYPE_MaterialMove_Receive.equals(m_cc.getCostCollectorType())) {
			facts.add(createMaterialMoveReceive(as));
		} else if (MPPCostCollector.COSTCOLLECTORTYPE_MaterialMove_Issue.equals(m_cc.getCostCollectorType())) {
			facts.add(createMaterialMoveIssue(as));
		}
		// Rifat end Create MFGMove Documents for KFG Standard Costing
		/****************
		 * MV-0001************START**************** Create Daily Factory Overhead for
		 * KFG Standard Costing
		 * 
		 * @Date 05 Nov 2019 Sysnova @ Rifat Request From KFG consultant
		 */
		else if (MPPCostCollector.COSTCOLLECTORTYPE_FOB.equals(m_cc.getCostCollectorType())) {
			facts.add(createDailyFOB(as));
		}
		// Rifat end Daily Factory Overhead for KFG Standard Costing

		// end Ayesha@09/08/2020 for std cost

		return facts;
	} // createFact

	protected void createLines(MCostElement element, MAcctSchema as, Fact fact, MProduct product, MAccount debit,
			MAccount credit, BigDecimal cost, BigDecimal qty) {
		if (cost == null || debit == null || credit == null)
			return;

		log.info("CostElement: " + element + "Product: " + product.getName() + " Debit: " + debit.getDescription()
				+ " Credit: " + credit.getDescription() + " Cost: " + cost + " Qty: " + qty);
		// Line pointers
		FactLine dr = null;
		FactLine cr = null;
		if (cost.signum() != 0) {
			dr = fact.createLine(m_line, debit, as.getC_Currency_ID(), cost, null);
			dr.setQty(qty);
			String desc = element.getName();
			dr.addDescription(desc);
			dr.setC_Project_ID(m_cc.getC_Project_ID());
			dr.setC_Activity_ID(m_cc.getC_Activity_ID());
			dr.setC_Campaign_ID(m_cc.getC_Campaign_ID());
			dr.setM_Locator_ID(m_cc.getM_Locator_ID());

			cr = fact.createLine(m_line, credit, as.getC_Currency_ID(), null, cost);
			cr.setQty(qty);
			cr.addDescription(desc);
			cr.setC_Project_ID(m_cc.getC_Project_ID());
			cr.setC_Activity_ID(m_cc.getC_Activity_ID());
			cr.setC_Campaign_ID(m_cc.getC_Campaign_ID());
			cr.setM_Locator_ID(m_cc.getM_Locator_ID());
		}
	}

	/**
	 * The Receipt Finish good product created the next account fact Debit Product
	 * Asset Account for each Cost Element using Current Cost Create a fact line for
	 * each cost element type Material Labor(Resources) Burden Overhead Outsite
	 * Processing Debit Scrap Account for each Cost Element using Current Cost
	 * Create a fact line for each cost element type Material Labor(Resources)
	 * Burden Overhead Outsite Processing Credit Work in Process Account for each
	 * Cost Element using Current Cost Create a fact line for each cost element type
	 * Material Labor(Resources) Burden Overhead Outsite Processing
	 */
	protected Fact createMaterialReceipt(MAcctSchema as) {
		final Fact fact = new Fact(this, as, Fact.POST_Actual);

		final MProduct product = m_cc.getM_Product();
		final MAccount credit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);

		for (MCostDetail cd : getCostDetails()) {
			MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());
			if (m_cc.getMovementQty().signum() != 0) {
				MAccount debit = m_line.getAccount(ProductCost.ACCTTYPE_P_Asset, as);

				// Start Ayesha@09/08/2020 for std cost
				// ****Added********SL-0001******Added*********
				if (cd.getAmt().compareTo(Env.ZERO) == 0)
					continue;
				if (element.getName().compareTo("Material") != 0) {
					MAccount acct = null;
					int C_ValidCombination_ID = Doc_InOut.getC_ValidCombination(element.get_ID(), as, getTrxName());
					if (C_ValidCombination_ID > 0) {
						/****************
						 * MV-0001************START**************** Create Daily Factory Overhead for
						 * KFG Standard Costing
						 * 
						 * @Date 05 Nov 2019 Sysnova @ Rifat Request From KFG consultant
						 */
						// acct = MAccount.get(as.getCtx(), C_ValidCombination_ID); //rifat blocked
						if (element.getName().compareTo("Factory Overhead Absorption") == 0) {
							BigDecimal DailyFOBCost = getDailtFOBCost();
							if (DailyFOBCost.signum() != 1) {
								acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
							} else {
								// For Daily Factory Overhead Absorption
								acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
								//acct = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
							}
						} else {
							acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
						}
						// Rifat end Daily Factory Overhead for KFG Standard Costing
					} else {
						acct = credit;
					}
					BigDecimal cost = cd.getAmt();
					if (cost.scale() > as.getStdPrecision())
						cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
					if (!element.getCostElementType().equals(MCostElement.COSTELEMENTTYPE_OutsideProcessing)) {
						if (!element.getCostElementType().equals(MCostElement.COSTELEMENTTYPE_BurdenMOverhead)) {// For
																													// Amortization
																													// Expense
							MAccount WIPdebit = m_line.getAccount(ProductCost.ACCTTYPE_P_Asset, as);
							createLines(element, as, fact, product, WIPdebit, acct, cost, m_cc.getMovementQty());
						} else {
							MAccount WIPdebit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
							createLines(element, as, fact, product, WIPdebit, acct, cost, m_cc.getMovementQty());
						}
					} else {
						createLines(element, as, fact, product, debit, acct, cost, m_cc.getMovementQty());
					}
				} else {
					// ****end********SL-0001******end*********

					// end Ayesha@09/08/2020 for std cost

					BigDecimal cost = cd.getAmt();
					if (cost.scale() > as.getStdPrecision())
						cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
					createLines(element, as, fact, product, debit, credit, cost, m_cc.getMovementQty());
				}
			}
			if (m_cc.getScrappedQty().signum() != 0) {
				MAccount debit = m_line.getAccount(ProductCost.ACCTTYPE_P_Scrap, as);
				BigDecimal cost = cd.getPrice().multiply(m_cc.getScrappedQty());
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				createLines(element, as, fact, product, debit, credit, cost, m_cc.getScrappedQty());
			}
		}
		// Start Ayesha@09/08/2020 for std cost

		/******** Add********SL-0001**********Add ******************/
		if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(as.getCostingMethod())) {
			MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, getTrxName());
			ArrayList VarianceData = mCostVariance.findVarianceDetails(m_line.getAD_Org_ID(), m_line.getM_Product_ID(),
					m_line.getM_AttributeSetInstance_ID(), m_line.get_ID(), "PP_Cost_Collector_ID", getTrxName());
			for (int ii = 0; ii < VarianceData.size(); ii++) {
				MAccount acct = null;
				Vector vLine = (Vector) VarianceData.get(ii);
				int T_costVariance_ID = ((Integer) vLine.get(0)).intValue();
				if (T_costVariance_ID < 1) {
					continue;
				}
				int M_CostElement_ID = ((Integer) vLine.get(1)).intValue();
				BigDecimal currentqty = (BigDecimal) vLine.get(2);
				BigDecimal currentcostprice = (BigDecimal) vLine.get(3);
				BigDecimal cost = currentcostprice.multiply(m_line.getQty());
				MCostElement element = MCostElement.get(getCtx(), M_CostElement_ID);
				int m_costElementvariance_ID = getcostElementReverse_ID(M_CostElement_ID, as, getTrxName());
				int C_ValidCombination_ID = Doc_InOut.getC_ValidCombinationCostVariance(m_costElementvariance_ID, as,
						getTrxName());
				if (C_ValidCombination_ID > 0) {
					acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
				} else {
					p_Error = " Cost Element variance_ID Not Found For m_costelement : " + element.getName();
					return null;
				}
				MAccount debit1 = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				createLines(element, as, fact, product, debit1, acct, cost.negate(), m_cc.getMovementQty());
			}
		}
		/******** End********SL-0001**********END ******************/

		// end Ayesha@09/08/2020 for std cost

		return fact;
	}

	/**
	 * The Issue Component product created next account fact Debit Work in Process
	 * Account for each Cost Element using current cost Create a fact line for each
	 * cost element type Material Labor(Resources) Burden Overhead Outsite
	 * Processing Credit Product Asset Account for each Cost Element using current
	 * cost Create a fact line for each cost element type Material Labor(Resources)
	 * Burden Overhead Outsite Processing Credit Floor Stock Account for each Cost
	 * Element using current cost Create a fact line for each cost element type
	 * Material Labor(Resources) Burden Overhead Outsite Processing
	 */
	protected Fact createComponentIssue(MAcctSchema as) {
		final Fact fact = new Fact(this, as, Fact.POST_Actual);
		final MProduct product = m_cc.getM_Product();

		MAccount debit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
		MAccount credit = m_line.getAccount(ProductCost.ACCTTYPE_P_Asset, as);
		if (m_cc.isFloorStock()) {
			credit = m_line.getAccount(ProductCost.ACCTTYPE_P_FloorStock, as);
		}

		for (MCostDetail cd : getCostDetails()) {
			MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());
			// Start Ayesha@09/08/2020 for std cost
			// ****Added********SL-0001******Added*********
			if (cd.getAmt().compareTo(Env.ZERO) == 0)
				continue;
			Boolean isCoProduct = false;
			if (m_cc.getPP_Order_BOMLine_ID() > 1) {
				MPPOrderBOMLine OrderBOMLine = new MPPOrderBOMLine(Env.getCtx(), m_cc.getPP_Order_BOMLine_ID(),
						getTrxName());
				isCoProduct = OrderBOMLine.isCoProduct();
			}
			if (element.getName().compareTo("Material") != 0 && isCoProduct)// isCoProduct is not issue product.
																			// itissameas receive product
			{
				MAccount acct = null;
				int C_ValidCombination_ID = Doc_InOut.getC_ValidCombination(element.get_ID(), as, getTrxName());
				if (C_ValidCombination_ID > 0) {
					/****************
					 * MV-0001************START**************** Create Daily Factory Overhead for
					 * KFG Standard Costing
					 * 
					 * @Date 05 Nov 2019 Sysnova @ Rifat Request From KFG consultant
					 */
					// acct = MAccount.get(as.getCtx(), C_ValidCombination_ID); //rifat blocked
					if (element.getName().compareTo("Factory Overhead Absorption") == 0) {
						BigDecimal DailyFOBCost = getDailtFOBCost();
						if (DailyFOBCost.signum() != 1 || isCoProduct) { // for co product fob
							acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);

						} else {
							// For Daily Factory Overhead Absorption
							acct = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
						}
					} else {
						acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
					}
					// Rifat end Daily Factory Overhead for KFG Standard Costing
				} else {
					acct = credit;
				}
				BigDecimal cost = cd.getAmt();
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				if (!element.getCostElementType().equals(MCostElement.COSTELEMENTTYPE_OutsideProcessing)) {
					MAccount WIPdebit = m_line.getAccount(ProductCost.ACCTTYPE_P_Asset, as);
					createLines(element, as, fact, product, WIPdebit, acct, cost, m_cc.getMovementQty());
				} else {
					if (element.getName().compareTo("Factory Overhead Absorption") == 0
							|| element.getName().compareTo("Amortization Expense") == 0) {
						MAccount debitFOB = m_line.getAccount(ProductCost.ACCTTYPE_P_Asset, as);
						createLines(element, as, fact, product, debitFOB, acct, cost, m_cc.getMovementQty());
					} else {
						createLines(element, as, fact, product, debit, acct, cost, m_cc.getMovementQty());
					}

				}
			} else {
				// ****end********SL-0001******end*********

				// end Ayesha@09/08/2020 for std cost
				BigDecimal cost = cd.getAmt().negate();
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				createLines(element, as, fact, product, debit, credit, cost, m_cc.getMovementQty());
			}
		}
		// start Ayesha@09/08/2020 for std cost
		/******** Add********SL-0001**********Add ******************/
		if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(as.getCostingMethod())) {
			MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, getTrxName());
			ArrayList VarianceData = mCostVariance.findVarianceDetails(m_line.getAD_Org_ID(), m_line.getM_Product_ID(),
					m_line.getM_AttributeSetInstance_ID(), m_line.get_ID(), "PP_Cost_Collector_ID", getTrxName());
			for (int ii = 0; ii < VarianceData.size(); ii++) {
				MAccount acct = null;
				Vector vLine = (Vector) VarianceData.get(ii);
				int T_costVariance_ID = ((Integer) vLine.get(0)).intValue();
				if (T_costVariance_ID < 1) {
					continue;
				}
				int M_CostElement_ID = ((Integer) vLine.get(1)).intValue();
				BigDecimal currentqty = (BigDecimal) vLine.get(2);
				BigDecimal currentcostprice = (BigDecimal) vLine.get(3);
				BigDecimal cost = currentcostprice.multiply(m_line.getQty());
				MCostElement element = MCostElement.get(getCtx(), M_CostElement_ID);
				int m_costElementvariance_ID = getcostElementReverse_ID(M_CostElement_ID, as, getTrxName());
				int C_ValidCombination_ID = Doc_InOut.getC_ValidCombinationCostVariance(m_costElementvariance_ID, as,
						getTrxName());
				if (C_ValidCombination_ID > 0) {
					acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
				} else {
					p_Error = " Cost Element variance_ID Not Found For m_costelement : " + element.getName();
					return null;
				}

				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				createLines(element, as, fact, product, debit, acct, cost, m_cc.getMovementQty());
			}
		}
		/******** End********SL-0001**********END ******************/
		// end Ayesha@09/08/2020 for std cost

		return fact;
	}

	/**
	 * Feedback Labor and Burden absorbed Debit Work in Process Account for each
	 * Labor or Burden using the current cost rate Create a fact line for labor or
	 * burden Labor(Resources) Burden Credit Labor Absorbed or Burden Absorbed
	 * Account Create a fact line for labor or burden Labor Absorbed Burden Absorbed
	 */
	protected List<Fact> createActivityControl(MAcctSchema as) {
		final ArrayList<Fact> facts = new ArrayList<Fact>();
		final Fact fact = new Fact(this, as, Fact.POST_Actual);
		facts.add(fact);

		final MProduct product = m_cc.getM_Product();

		MAccount debit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);

		for (MCostDetail cd : getCostDetails()) {
			BigDecimal costs = cd.getAmt();
			if (costs.signum() == 0)
				continue;
			MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());
			MAccount credit = m_line.getAccount(as, element);
			createLines(element, as, fact, product, debit, credit, costs, m_cc.getMovementQty());
		}
		//
		return facts;
	}

	protected Fact createVariance(MAcctSchema as, int VarianceAcctType) {
		final Fact fact = new Fact(this, as, Fact.POST_Actual);
		final MProduct product = m_cc.getM_Product();

		MAccount debit = m_line.getAccount(VarianceAcctType, as);
		MAccount credit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);

		for (MCostDetail cd : getCostDetails()) {
			MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());
			BigDecimal costs = cd.getAmt().negate();
			if (costs.scale() > as.getStdPrecision())
				costs = costs.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
			BigDecimal qty = cd.getQty().negate();
			createLines(element, as, fact, product, debit, credit, costs, qty);
		}
		return fact;
	}

	public Collection<MCostElement> getCostElements() {
		final String costingMethod = MCostElement.COSTINGMETHOD_StandardCosting;
		final Collection<MCostElement> elements = MCostElement.getByCostingMethod(getCtx(), costingMethod);
		return elements;
	}

	protected static final MProduct getProductForResource(Properties ctx, int S_Resource_ID, String trxName) {
		final String whereClause = MProduct.COLUMNNAME_S_Resource_ID + "=?";
		int M_Product_ID = new Query(ctx, MProduct.Table_Name, whereClause, trxName)
				.setParameters(new Object[] { S_Resource_ID }).firstIdOnly();
		return MProduct.get(ctx, M_Product_ID);
	}

	private List<MCostDetail> getCostDetails() {
		if (m_costDetails == null) {
			String whereClause = MCostDetail.COLUMNNAME_PP_Cost_Collector_ID + "=?";
			m_costDetails = new Query(getCtx(), MCostDetail.Table_Name, whereClause, getTrxName())
					.setParameters(new Object[] { m_cc.getPP_Cost_Collector_ID() })
					.setOrderBy(MCostDetail.COLUMNNAME_M_CostDetail_ID).list();
		}
		return m_costDetails;
	}

	private List<MCostDetail> m_costDetails = null;

	// Start Ayesha@09/08/2020 for std cost
	// ****Added********SL-0001******Added*********
	protected Fact createUsageVariance(MAcctSchema as, int VarianceAcctType) {
		final Fact fact = new Fact(this, as, Fact.POST_Actual);
		final MProduct product = m_cc.getM_Product();

		MAccount debit = m_line.getAccount(VarianceAcctType, as);
		MAccount credit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);

		/**
		 * Rifat block his own code for no needed double posting
		 *
		 * for (MCostDetail cd : getCostDetails()) { MCostElement element =
		 * MCostElement.get(getCtx(), cd.getM_CostElement_ID()); BigDecimal costs =
		 * cd.getAmt().negate(); if (costs.scale() > as.getStdPrecision()) costs =
		 * costs.setScale(as.getStdPrecision(), RoundingMode.HALF_UP); BigDecimal qty =
		 * cd.getQty().negate(); createLines(element, as, fact, product, debit, credit,
		 * costs, qty); //Account get data from cost details and posted twice and
		 * forward this cost/account in Product Product createLines(element, as, fact,
		 * product, credit,debit, costs, qty);
		 * 
		 * }
		 */
		return fact;
	}

	protected Fact createVarianceAdjustment(MAcctSchema as, int VarianceAcctType) {

		final Fact fact = new Fact(this, as, Fact.POST_Actual);
		final MProduct product = m_cc.getM_Product();

		MAccount debit = m_line.getAccount(VarianceAcctType, as);
		MAccount credit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);

		for (MCostDetail cd : getCostDetails()) {
			MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());
			BigDecimal costs = cd.getAmt();
			if (costs.scale() > as.getStdPrecision())
				costs = costs.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
			BigDecimal qty = cd.getQty().negate();
			createLines(element, as, fact, product, debit, credit, costs, qty);
		}
		/******** Add********SL-0001**********Add ******************/
		if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(as.getCostingMethod())) {
			MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, getTrxName());
			ArrayList VarianceData = mCostVariance.findVarianceDetails(m_line.getAD_Org_ID(), m_line.getM_Product_ID(),
					m_line.getM_AttributeSetInstance_ID(), m_line.get_ID(), "PP_Cost_Collector_ID", getTrxName());
			for (int ii = 0; ii < VarianceData.size(); ii++) {
				MAccount acct = null;
				Vector vLine = (Vector) VarianceData.get(ii);
				int T_costVariance_ID = ((Integer) vLine.get(0)).intValue();
				if (T_costVariance_ID < 1) {
					continue;
				}
				int M_CostElement_ID = ((Integer) vLine.get(1)).intValue();
				BigDecimal currentqty = (BigDecimal) vLine.get(2);
				BigDecimal currentcostprice = (BigDecimal) vLine.get(3);
				BigDecimal cost = currentcostprice.multiply(m_line.getQty());
				MCostElement element = MCostElement.get(getCtx(), M_CostElement_ID);
				int m_costElementvariance_ID = getcostElementReverse_ID(M_CostElement_ID, as, getTrxName());
				int C_ValidCombination_ID = Doc_InOut.getC_ValidCombinationCostVariance(m_costElementvariance_ID, as,
						getTrxName());
				if (C_ValidCombination_ID > 0) {
					acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
				} else {
					p_Error = " Cost Element variance_ID Not Found For m_costelement : " + element.getName();
					return null;
				}
				MAccount debit1 =null;
				String Category = getCategory(product,m_cc.get_TrxName());
				if(Category.equals("Egg") && element.getName().compareTo("Yeild Variance")==0){ // For Egg ,Amortization Expenses cr/dr
					CostEngine costEngine = new CostEngine();
					int Amortization_Expence_ID=costEngine.getUsageVariancID(m_cc, m_cc.get_TrxName(),"Amortization Expense");
					int C_ValidCombination_ID1 = Doc_InOut.getC_ValidCombination(Amortization_Expence_ID, as,
							getTrxName());
					if (C_ValidCombination_ID1 > 0) {
						debit1 = MAccount.get(as.getCtx(), C_ValidCombination_ID1);
					} else {
						MCostElement element1 = MCostElement.get(getCtx(), Amortization_Expence_ID);
						p_Error = " Cost Element variance_ID Not Found For m_costelement : " + element1.getName();
						return null;
					}
				}
				else {
					debit1 = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
				}
				
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				createLines(element, as, fact, product, debit1, acct, cost.negate(), m_cc.getMovementQty());
			}
		}
		// For Amortization expence
		int Amortization_Product_ID = getAmortizationProductID(m_cc, m_cc.get_TrxName());
		if (Amortization_Product_ID > 1 && MAcctSchema.COSTINGMETHOD_StandardCosting.equals(as.getCostingMethod())) {
			MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, getTrxName());
			ArrayList VarianceData = mCostVariance.findVarianceDetailsForAmortization(m_line.getAD_Org_ID(),
					Amortization_Product_ID, m_line.get_ID(), "PP_Cost_Collector_ID", getTrxName());
			for (int ii = 0; ii < VarianceData.size(); ii++) {
				MAccount acct = null;
				Vector vLine = (Vector) VarianceData.get(ii);
				int T_costVariance_ID = ((Integer) vLine.get(0)).intValue();
				if (T_costVariance_ID < 1) {
					continue;
				}
				int M_CostElement_ID = ((Integer) vLine.get(1)).intValue();
				BigDecimal currentqty = (BigDecimal) vLine.get(2);
				BigDecimal currentcostprice = (BigDecimal) vLine.get(3);
				BigDecimal cost = currentcostprice.multiply(currentqty);
				MCostElement element = MCostElement.get(getCtx(), M_CostElement_ID);
				// int m_costElementvariance_ID=getcostElementReverse_ID(M_CostElement_ID, as,
				// getTrxName());
				int C_ValidCombination_ID = Doc_InOut.getC_ValidCombinationCostVariance(M_CostElement_ID, as,
						getTrxName());
				if (C_ValidCombination_ID > 0) {
					acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
				} else {
					p_Error = " Cost Element variance_ID Not Found For m_costelement : " + element.getName();
					return null;
				}
				MAccount debit1 = null;
				int m_costElementvariance_ID = getcostElementReverse_ID(M_CostElement_ID, as, getTrxName());
				int C_ValidCombination_ID1 = Doc_InOut.getC_ValidCombination(m_costElementvariance_ID, as,
						getTrxName());
				if (C_ValidCombination_ID1 > 0) {
					debit1 = MAccount.get(as.getCtx(), C_ValidCombination_ID1);
				} else {
					p_Error = " Cost Element CostVariance_acct Not Found For m_costelement : " + element.getName();
					return null;
				}
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				// createLines(element, as, fact, product, debit1, acct, cost.negate(),
				// m_cc.getMovementQty());
				FactLine dr = null;
				FactLine cr = null;
				dr = fact.createLine(m_line, debit1, as.getC_Currency_ID(), cost.negate(), null);
				dr.setQty(m_cc.getMovementQty());
				String desc = element.getName();
				dr.addDescription(desc);
				dr.setC_Project_ID(m_cc.getC_Project_ID());
				dr.setC_Activity_ID(m_cc.getC_Activity_ID());
				dr.setC_Campaign_ID(m_cc.getC_Campaign_ID());
				dr.setM_Locator_ID(m_cc.getM_Locator_ID());
				dr.setM_Product_ID(product.getM_Product_ID());

				cr = fact.createLine(m_line, acct, as.getC_Currency_ID(), null, cost.negate());
				cr.setQty(m_cc.getMovementQty());
				cr.addDescription(desc);
				cr.setC_Project_ID(m_cc.getC_Project_ID());
				cr.setC_Activity_ID(m_cc.getC_Activity_ID());
				cr.setC_Campaign_ID(m_cc.getC_Campaign_ID());
				cr.setM_Locator_ID(m_cc.getM_Locator_ID());
				cr.setM_Product_ID(Amortization_Product_ID);
			}
		}
		/******** End********SL-0001**********END ******************/
		return fact;
	}

	private String getCategory(MProduct product, String TrxNam) {
		
		String name ="";
		
		String sql =  "select name from M_Product_Category " + 
				"	where " + 
				"	M_Product_Category_ID  = (select M_Product_Category_parent_id " + 
				"	from M_Product_Category where " + 
				"	 M_Product_Category_ID="+product.getM_Product_Category_ID()+")";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, TrxNam);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				name = rs.getString(1);//change
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}	
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
		return name;
	}
	protected Fact createYeildVariance(MAcctSchema as) {
		final Fact fact = new Fact(this, as, Fact.POST_Actual);

		final MProduct product = m_cc.getM_Product();
		final MAccount credit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
		MAccount debit = null;
		int mAccount_ID = getyeildAccount(as);

		if (mAccount_ID > 0) {
			debit = MAccount.get(as.getCtx(), mAccount_ID);
		} else {
			p_Error = " Yeildvariance Account Not Found in C_AcctSchema_Default Table.";
			return null;
		}

		for (MCostDetail cd : getCostDetails()) {
			MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());
			if (m_cc.getMovementQty().signum() != 0) {
				if (element.getCostElementType().equals(MCostElement.COSTELEMENTTYPE_OutsideProcessing)) {
					MAccount acct = null;
					int C_ValidCombination_ID = Doc_InOut.getC_ValidCombination(element.get_ID(), as, getTrxName());
					if (C_ValidCombination_ID > 0) {
						acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
					} else {
						acct = credit;
					}
					BigDecimal cost = cd.getAmt();
					if (cost.scale() > as.getStdPrecision())
						cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
					// createLines(element, as, fact, product, debit, acct, cost,
					// m_cc.getMovementQty());//rifat block 08 Jan 2019 to reduce FOB
					createLines(element, as, fact, product, debit, credit, cost, m_cc.getMovementQty());
				} else {
					BigDecimal cost = cd.getAmt();
					if (cost.scale() > as.getStdPrecision())
						cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
					createLines(element, as, fact, product, debit, credit, cost, m_cc.getMovementQty());
				}
			}
		}
		return fact;
	}

	// ****end********SL-0001******end*********
	public static int getyeildAccount(MAcctSchema as) {
		int costclearing_acct = 0;
		String sql = " select p_yeildvariance_acct from  C_AcctSchema_Default  "
				+ " WHERE  C_AcctSchema_ID=? AND AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, as.getC_AcctSchema_ID());
			pstmt.setInt(2, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				costclearing_acct = rs.getInt(1);
			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return costclearing_acct;
	}

	// ****end********SL-0001******end*********
	/******** Add********SL-0001**********Add ******************/
	public void postVariance() {

	}

	public static int getcostElementReverse_ID(int costElementData_ID, MAcctSchema as, String trxName) {
		int m_costElementvariance_ID = 0;
		String sql = " SELECT m_costElement_ID FROM  M_CostElement_Acct" + " WHERE  m_costElementvariance_ID=?"
				+ " AND AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, costElementData_ID);
			pstmt.setInt(2, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_costElementvariance_ID = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return m_costElementvariance_ID;
	}

	/******** end********SL-0001**********end ******************/
	/****************
	 * MV-0001************START**************** Create MFGMove Documents for KFG
	 * Standard Costing
	 * 
	 * @Date 05 Nov 2019 Sysnova @ Rifat Request From KFG consultant
	 */
	protected Fact createMaterialMoveIssue(MAcctSchema as) {
		final Fact fact = new Fact(this, as, Fact.POST_Actual);
		// final MProduct product = m_cc.getM_Product();
		MAccount debit = m_line.getAccount(ProductCost.ACCTTYPE_P_Cogs, as);
		MAccount credit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
		MPPCostCollector costfrom = new MPPCostCollector(getCtx(), m_line.get_ID(), getTrxName());
		MPPOrder Fromorder = new MPPOrder(getCtx(), costfrom.getPP_Order_ID(), getTrxName());
		MPPCostCollector costto = new MPPCostCollector(getCtx(), costfrom.getPP_Cost_CollectorFrom_ID(), getTrxName());
		MPPOrder ToOrder = new MPPOrder(getCtx(), costto.getPP_Order_ID(), getTrxName());
		CostEngine costEngine = new CostEngine();
		BigDecimal IntercompanyPercent = costEngine.setIntercompanyTrx(Fromorder, ToOrder, costfrom);
		for (MCostDetail cd : getCostDetails()) {
			MProduct product = MProduct.get(getCtx(), cd.getM_Product_ID());
			MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());
			if (m_cc.getMovementQty().signum() != 0) {
				BigDecimal cost = cd.getAmt();
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				createLines(element, as, fact, product, debit, credit, cost, m_cc.getMovementQty());

				// IntercompanySales
				if (IntercompanyPercent.signum() == 1) {
					BigDecimal IercompanyProfit = cost.add(
							cost.multiply(IntercompanyPercent.divide(Env.ONEHUNDRED, 12, BigDecimal.ROUND_HALF_UP)));
					if (IercompanyProfit.scale() > as.getStdPrecision())
						IercompanyProfit = IercompanyProfit.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
					MAccount debitprofit = null;
					MAccount creditprofit = null;
					int C_ValidCombination_ID1 = gettrade_recivablesAccount(as, getTrxName());
					if (C_ValidCombination_ID1 > 0) {
						debitprofit = MAccount.get(as.getCtx(), C_ValidCombination_ID1);
					} else {
						p_Error = " Cost Element p_traderecivables_acct Account Not Found IN SalesProfit Window ";
						return null;
					}

					int C_ValidCombination_ID2 = getSaleAccount(as, getTrxName());
					if (C_ValidCombination_ID2 > 0) {
						creditprofit = MAccount.get(as.getCtx(), C_ValidCombination_ID2);
					} else {
						p_Error = " Cost Element p_Sales_acct Account Not Found IN SalesProfit Window ";
						return null;
					}
					createLines(element, as, fact, product, debitprofit, creditprofit, IercompanyProfit,
							m_cc.getMovementQty());
				}
				MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, getTrxName());
				ArrayList VarianceData = mCostVariance.findVarianceDetails(m_line.getAD_Org_ID(),
						product.getM_Product_ID(), m_line.getM_AttributeSetInstance_ID(), m_line.get_ID(),
						"PP_Cost_Collector_ID", getTrxName());
				for (int ii = 0; ii < VarianceData.size(); ii++) {
					Vector vLine = (Vector) VarianceData.get(ii);
					int T_costVariance_ID = ((Integer) vLine.get(0)).intValue();
					if (T_costVariance_ID < 1) {
						continue;
					}
					int M_CostElement_ID = ((Integer) vLine.get(1)).intValue();
					BigDecimal currentqty = (BigDecimal) vLine.get(2);
					cost = (BigDecimal) vLine.get(3);
					element = MCostElement.get(getCtx(), M_CostElement_ID);
					if (cost.scale() > as.getStdPrecision())
						cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
					createLines(element, as, fact, product, debit, credit, cost, m_cc.getMovementQty());

					if (IntercompanyPercent.signum() == 1) {
						BigDecimal IercompanyProfit = cost.add(cost
								.multiply(IntercompanyPercent.divide(Env.ONEHUNDRED, 12, BigDecimal.ROUND_HALF_UP)));
						if (IercompanyProfit.scale() > as.getStdPrecision())
							IercompanyProfit = IercompanyProfit.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
						MAccount debitprofit = null;
						MAccount creditprofit = null;
						int C_ValidCombination_ID1 = gettrade_recivablesAccount(as, getTrxName());
						if (C_ValidCombination_ID1 > 0) {
							debitprofit = MAccount.get(as.getCtx(), C_ValidCombination_ID1);
						} else {
							p_Error = " Cost Element p_traderecivables_acct Account Not Found IN SalesProfit Window ";
							return null;
						}

						int C_ValidCombination_ID2 = getSaleAccount(as, getTrxName());
						if (C_ValidCombination_ID2 > 0) {
							creditprofit = MAccount.get(as.getCtx(), C_ValidCombination_ID2);
						} else {
							p_Error = " Cost Element p_Sales_acct Account Not Found IN SalesProfit Window ";
							return null;
						}
						createLines(element, as, fact, product, debitprofit, creditprofit, IercompanyProfit,
								m_cc.getMovementQty());
					}
				}
			}
		}

		return fact;
	}

	protected Fact createMaterialMoveReceive(MAcctSchema as) {

		final Fact fact = new Fact(this, as, Fact.POST_Actual);
		// final MProduct product = m_cc.getM_Product();
		MAccount debit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
		MPPCostCollector costfrom = new MPPCostCollector(getCtx(), m_line.get_ID(), getTrxName());
		MPPOrder Fromorder = new MPPOrder(getCtx(), costfrom.getPP_Order_ID(), getTrxName());
		MPPCostCollector costto = new MPPCostCollector(getCtx(), costfrom.getPP_Cost_CollectorFrom_ID(), getTrxName());
		MPPOrder ToOrder = new MPPOrder(getCtx(), costto.getPP_Order_ID(), getTrxName());
		CostEngine costEngine = new CostEngine();
		BigDecimal IntercompanyPercent = costEngine.setIntercompanyTrx(ToOrder, Fromorder, costfrom);// set reverse org
		MAccount DRmarginccount = null;
		MAccount CRpayable = null;
		int C_ValidCombination_ID1 = 0;
		if (IntercompanyPercent.signum() == 1) {
			C_ValidCombination_ID1 = getInterpayable_Account(as, getTrxName());
		} else {
			C_ValidCombination_ID1 = getIntrapayable_Account(as, getTrxName());
		}
		if (C_ValidCombination_ID1 > 0) {
			CRpayable = MAccount.get(as.getCtx(), C_ValidCombination_ID1);
		} else {
			p_Error = " Cost Element Intracompany payable Account Not Found IN SalesProfit Window ";
			return null;
		}

		int C_ValidCombination_ID2 = getMarginccount(as, getTrxName());
		if (C_ValidCombination_ID2 > 0) {
			DRmarginccount = MAccount.get(as.getCtx(), C_ValidCombination_ID2);
		} else {
			p_Error = " Cost Element Intercompany Margin Account Not Found IN SalesProfit Window ";
			return null;
		}

		for (MCostDetail cd : getCostDetails()) {
			MProduct product = MProduct.get(getCtx(), cd.getM_Product_ID());
			MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());
			if (m_cc.getMovementQty().signum() != 0) {
				BigDecimal cost = cd.getAmt();
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);

				createLines(element, as, fact, product, CRpayable, debit, cost, m_cc.getMovementQty());

				if (IntercompanyPercent.signum() == 1) {
					BigDecimal IercompanyProfit = cost.add(
							cost.multiply(IntercompanyPercent.divide(Env.ONEHUNDRED, 12, BigDecimal.ROUND_HALF_UP)));
					IercompanyProfit = IercompanyProfit.subtract(cost);
					if (IercompanyProfit.scale() > as.getStdPrecision())
						IercompanyProfit = IercompanyProfit.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
					createLines(element, as, fact, product, CRpayable, DRmarginccount, IercompanyProfit,
							m_cc.getMovementQty());
				}
				MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, getTrxName());
				ArrayList VarianceData = mCostVariance.findVarianceDetails(m_line.getAD_Org_ID(),
						product.getM_Product_ID(), m_line.getM_AttributeSetInstance_ID(), m_line.get_ID(),
						"PP_Cost_Collector_ID", getTrxName());
				for (int ii = 0; ii < VarianceData.size(); ii++) {
					Vector vLine = (Vector) VarianceData.get(ii);
					int T_costVariance_ID = ((Integer) vLine.get(0)).intValue();
					if (T_costVariance_ID < 1) {
						continue;
					}
					int M_CostElement_ID = ((Integer) vLine.get(1)).intValue();
					BigDecimal currentqty = (BigDecimal) vLine.get(2);
					cost = (BigDecimal) vLine.get(3);
					element = MCostElement.get(getCtx(), M_CostElement_ID);
					if (cost.scale() > as.getStdPrecision())
						cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
					createLines(element, as, fact, product, CRpayable, debit, cost, m_cc.getMovementQty());
					if (IntercompanyPercent.signum() == 1) {
						BigDecimal IercompanyProfit = cost.add(cost
								.multiply(IntercompanyPercent.divide(Env.ONEHUNDRED, 12, BigDecimal.ROUND_HALF_UP)));
						IercompanyProfit = IercompanyProfit.subtract(cost);
						if (IercompanyProfit.scale() > as.getStdPrecision())
							IercompanyProfit = IercompanyProfit.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
						createLines(element, as, fact, product, CRpayable, DRmarginccount, IercompanyProfit,
								m_cc.getMovementQty());
					}
				}
			}
		}
		return fact;
	}

	public static int gettrade_recivablesAccount(MAcctSchema as, String trxName) {
		int p_recivables_acct = 0;
		String sql = " SELECT p_recivables_acct FROM  T_SalesProfit " + " WHERE  AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				p_recivables_acct = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return p_recivables_acct;
	}

	public static int getInterpayable_Account(MAcctSchema as, String trxName) {
		int p_payables_acct = 0;
		String sql = " SELECT p_payables_acct FROM  T_SalesProfit " + " WHERE  AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				p_payables_acct = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return p_payables_acct;
	}

	public static int getIntrapayable_Account(MAcctSchema as, String trxName) {
		int p_payables_acct = 0;
		String sql = " SELECT p_intrapayables_acct FROM  T_SalesProfit " + " WHERE  AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				p_payables_acct = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return p_payables_acct;
	}

	public static int getSaleAccount(MAcctSchema as, String trxName) {
		int p_sales_acct = 0;
		String sql = " SELECT p_sales_acct FROM  T_SalesProfit " + " WHERE  AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				p_sales_acct = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return p_sales_acct;
	}

	public static int getMarginccount(MAcctSchema as, String trxName) {
		int p_margin_acct = 0;
		String sql = " SELECT p_margin_acct FROM  T_SalesProfit " + " WHERE  AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				p_margin_acct = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return p_margin_acct;
	}

	public static int getCOGSAccount(MAcctSchema as, String trxName) {
		int p_cogs_acct = 0;
		String sql = " SELECT p_cogs_acct FROM  T_SalesProfit " + " WHERE  AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				p_cogs_acct = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return p_cogs_acct;
	}

	public static int gettrade_payablesAccount(MAcctSchema as, String trxName) {
		int p_payables_acct = 0;
		String sql = " SELECT p_payables_acct FROM  T_SalesProfit " + " WHERE  AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				p_payables_acct = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return p_payables_acct;
	}

	public static int getMoveAccount(MAcctSchema as, String trxName) {
		int p_move_acct = 0;
		String sql = " SELECT p_move_acct FROM  T_SalesProfit " + " WHERE  AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				p_move_acct = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return p_move_acct;
	}

	// Rifat end Create MFGMove Documents for KFG Standard Costing
	/****************
	 * MV-0001************START**************** Create Daily Factory Overhead for
	 * KFG Standard Costing
	 * 
	 * @Date 05 Nov 2019 Sysnova @ Rifat Request From KFG consultant
	 */
	protected Fact createDailyFOB(MAcctSchema as) {
		final Fact fact = new Fact(this, as, Fact.POST_Actual);

		final MProduct product = m_cc.getM_Product();
		final MAccount debit = m_line.getAccount(ProductCost.ACCTTYPE_P_WorkInProcess, as);
		MAccount credit = null;
		for (MCostDetail cd : getCostDetails()) {
			MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());

			int C_ValidCombination_ID = Doc_InOut.getC_ValidCombination(element.get_ID(), as, getTrxName());
			if (C_ValidCombination_ID > 0) {
				credit = MAccount.get(as.getCtx(), C_ValidCombination_ID);
			} else {
				p_Error = " Cost Element costclearing_acct Not Found For m_costelement : " + element.getName();
				return null;
			}

			if (m_cc.getMovementQty().signum() != 0) {
				BigDecimal cost = cd.getAmt();
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				createLines(element, as, fact, product, debit, credit, cost, m_cc.getMovementQty());
			}
		}
		return fact;
	}
	// Rifat end Daily Factory Overhead for KFG Standard Costing

	/****************
	 * MV-0001************START**************** Create Daily Factory Overhead for
	 * KFG Standard Costing
	 * 
	 * @Date 05 Nov 2019 Sysnova @ Rifat Request From KFG consultant
	 */
	public BigDecimal getDailtFOBCost() {
		BigDecimal cost = Env.ZERO;
		String sql = (" Select currentcostprice from M_Cost" + " where AD_Org_ID=" + m_cc.getAD_Org_ID()
				+ " and M_Product_ID=" + m_cc.getM_Product_ID()
				+ "  and M_CostElement_ID= ( select M_CostElement_ID from M_CostElement where Name='Factory Overhead Absorption' and"
				+ " ad_client_Id=" + m_cc.getAD_Client_ID() + ")");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, m_cc.get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				//boolean isDailyFOB = rs.getBoolean(1);
				//if (isDailyFOB)
					cost = rs.getBigDecimal(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql.toString());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}

	public static int getAmortizationProductID(MPPCostCollector cc, String trxName) {
		int M_Product_ID = 0;
		String sql = (" select M_Product_ID from T_M_Product_BOM" + " where M_ProductBOM_ID=" + cc.getM_Product_ID()
				+ " AND ad_client_id=" + cc.getAD_Client_ID());

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				M_Product_ID = rs.getInt(1);

			}
		} catch (SQLException e) {
			throw new DBException(e, sql.toString());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return M_Product_ID;
	}
	// Rifat end Daily Factory Overhead for KFG Standard Costing

	// end Ayesha@09/08/2020 for std cost

} // Doc Cost Collector
