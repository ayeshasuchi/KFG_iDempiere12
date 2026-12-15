/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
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
 * Copyright (C) 2003-2007 e-Evolution,SC. All Rights Reserved.               *
 * Contributor(s): victor.perez@e-evolution.com http://www.e-evolution.com    *
 *****************************************************************************/

package org.adempiere.model.engines;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Properties;
import java.util.Vector;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.process.GrowingRules;
import org.compiere.model.I_AD_WF_Node;
import org.compiere.model.I_M_CostElement;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCost;
import org.compiere.model.MCostDetail;
import org.compiere.model.MCostElement;
import org.compiere.model.MCostVariance;
import org.compiere.model.MProduct;
import org.compiere.model.MTransaction;
import org.compiere.model.PO;
import org.compiere.model.Query;
import org.compiere.model.X_T_CostVariance;
import org.compiere.model.X_T_CostVariancedetail;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.libero.model.MPPCostCollector;
import org.libero.model.MPPOrder;
import org.libero.model.MPPOrderBOMLine;
import org.libero.model.MPPOrderCost;
import org.libero.model.RoutingService;
import org.libero.model.RoutingServiceFactory;
import org.libero.tables.I_PP_Order_BOMLine;

/**
 * Cost Engine
 * @author victor.perez@e-evolution.com http://www.e-evolution.com
 *
 */
//Start Ayesha@09/08/2020 for std cost
/****************SL-0001****************************
 *  Change MFG issue/recive Documents for Kazi food Standard Costing
 *  @Date 09 JuL 2017
 *  Rifat
 *  Reason: Add Cost element Std value during ISSUE/RECIEVE posing 
 *  Request From KFI consultant
 */
//end Ayesha@09/08/2020 for std cost
public class CostEngine
{
	/**	Logger							*/
	protected transient CLogger	log = CLogger.getCLogger (getClass());
	
	public String getCostingMethod()
	{
		return MCostElement.COSTINGMETHOD_StandardCosting;
	}
	
	public BigDecimal getResourceStandardCostRate(MPPCostCollector cc, int S_Resource_ID, CostDimension d, String trxName)
	{
		final MProduct resourceProduct = MProduct.forS_Resource_ID(Env.getCtx(), S_Resource_ID, null);
		return getProductStandardCostPrice(
				cc,
				resourceProduct,
				MAcctSchema.get(Env.getCtx(), d.getC_AcctSchema_ID()),
				MCostElement.get(Env.getCtx(), d.getM_CostElement_ID())
		);
	}
	
	public BigDecimal getResourceActualCostRate(MPPCostCollector cc, int S_Resource_ID, CostDimension d, String trxName)
	{
		if (S_Resource_ID <= 0)
			return Env.ZERO;
		final MProduct resourceProduct = MProduct.forS_Resource_ID(Env.getCtx(), S_Resource_ID, null);
		return getProductActualCostPrice(
				cc,
				resourceProduct,
				MAcctSchema.get(Env.getCtx(), d.getC_AcctSchema_ID()),
				MCostElement.get(Env.getCtx(), d.getM_CostElement_ID()),
				trxName
		);
	}
	
	public BigDecimal getProductActualCostPrice(MPPCostCollector cc, MProduct product, MAcctSchema as, MCostElement element, String trxName)
	{
		CostDimension d = new CostDimension(product,
				as, as.getM_CostType_ID(),
				cc.getAD_Org_ID(), //AD_Org_ID,
				product.getM_AttributeSetInstance_ID(), //M_ASI_ID,
				element.getM_CostElement_ID());
		MCost cost = d.toQuery(MCost.class, trxName).firstOnly();
		if(cost == null)
		{	
			return Env.ZERO;
			//throw new AdempiereException("@NotFound@ @M_Cost_ID@ - "+as+", "+element); 
		}	
		BigDecimal price = cost.getCurrentCostPrice().add(cost.getCurrentCostPriceLL());
		return roundCost(price, as.getC_AcctSchema_ID());
	}

	public BigDecimal getProductStandardCostPrice(MPPCostCollector cc, MProduct product, MAcctSchema as, MCostElement element)
	{
		CostDimension d = new CostDimension(product,
				as, as.getM_CostType_ID(),
				cc.getAD_Org_ID(), //AD_Org_ID,
				product.getM_AttributeSetInstance_ID(), //M_ASI_ID,
				element.getM_CostElement_ID());
		MPPOrderCost oc = d.toQuery(MPPOrderCost.class, MPPOrderCost.COLUMNNAME_PP_Order_ID+"=?",
				new Object[]{cc.getPP_Order_ID()},
				cc.get_TrxName())
		.firstOnly();
		if (oc == null)
		{
			return Env.ZERO;
		}
		BigDecimal costs = oc.getCurrentCostPrice().add(oc.getCurrentCostPriceLL());
		return roundCost(costs, as.getC_AcctSchema_ID());
	}
	
	protected BigDecimal roundCost(BigDecimal price, int C_AcctSchema_ID)
	{
		// Fix Cost Precision 
		int precision = MAcctSchema.get(Env.getCtx(), C_AcctSchema_ID).getCostingPrecision();
		BigDecimal priceRounded = price;
		if (priceRounded.scale() > precision)
		{
			priceRounded = priceRounded.setScale(precision, RoundingMode.HALF_UP);
		}
		return priceRounded;
	}

	public Collection<MCost> getByElement (MProduct product, MAcctSchema as, 
			int M_CostType_ID, int AD_Org_ID, int M_AttributeSetInstance_ID, int M_CostElement_ID)
	{
		CostDimension cd = new CostDimension(product, as, M_CostType_ID,
				AD_Org_ID, M_AttributeSetInstance_ID,
				M_CostElement_ID);
		return cd.toQuery(MCost.class, product.get_TrxName())
		.setOnlyActiveRecords(true)
		.list();
	}

	/**
	 * Get Cost Detail
	 * @param model Model Inventory Line
	 * @param as Account Schema
	 * @param M_CostElement_ID Cost Element
	 * @param M_AttributeSetInstance_ID
	 * @return MCostDetail 
	 */
	private MCostDetail getCostDetail(IDocumentLine model, MTransaction mtrx ,MAcctSchema as, int M_CostElement_ID)
	{
		final String whereClause = "AD_Client_ID=? AND AD_Org_ID=?"
			+" AND "+model.get_TableName()+"_ID=?" 
			+" AND "+MCostDetail.COLUMNNAME_M_Product_ID+"=?"
			+" AND "+MCostDetail.COLUMNNAME_M_AttributeSetInstance_ID+"=?"
			+" AND "+MCostDetail.COLUMNNAME_C_AcctSchema_ID+"=?"
			//						+" AND "+MCostDetail.COLUMNNAME_M_CostType_ID+"=?"
			+" AND "+MCostDetail.COLUMNNAME_M_CostElement_ID+"=?";
		final Object[] params = new Object[]{
				mtrx.getAD_Client_ID(), 
				mtrx.getAD_Org_ID(), 
				model.get_ID(),
				mtrx.getM_Product_ID(),
				mtrx.getM_AttributeSetInstance_ID(),
				as.getC_AcctSchema_ID(),
				//as.getM_CostType_ID(), 
				M_CostElement_ID, 
		};
		return new Query(mtrx.getCtx(),MCostDetail.Table_Name, whereClause , mtrx.get_TrxName())
		.setParameters(params)
		.firstOnly();
	}	

	/**
	 * Create Cost Detail (Material Issue, Material Receipt)
	 * @param model
	 * @param mtrx Material Transaction
	 */
	public void createCostDetail (IDocumentLine model , MTransaction mtrx)
	{
		final MPPCostCollector cc = (model instanceof MPPCostCollector ? (MPPCostCollector)model : null);
		for(MAcctSchema as : getAcctSchema(mtrx))
		{
			// Cost Detail
			final MProduct product = MProduct.get(mtrx.getCtx(), mtrx.getM_Product_ID());
			final String costingMethod = product.getCostingMethod(as);
			// Check costing method
			if (!getCostingMethod().equals(costingMethod))
			{
				throw new AdempiereException("Costing method not supported - "+costingMethod);
			}
			//
			for (MCostElement element : getCostElements(mtrx.getCtx()))
			{
				//
				//	Delete Unprocessed zero Differences
				deleteCostDetail(model, as, element.get_ID(), mtrx.getM_AttributeSetInstance_ID());
				//
				// Get Costs
				final BigDecimal qty = mtrx.getMovementQty();
				
				//Start Ayesha@09/08/2020 for std cost
				//final BigDecimal price = getProductActualCostPrice(cc, product, as, element, mtrx.get_TrxName());
				
				//****Added********SL-0001******Added*********
 				//Added 05 Dec 2018
 				BigDecimal price = Env.ZERO;//Amortization Expense
 				MCostElement el=new MCostElement(mtrx.getCtx(), element.get_ID(), mtrx.get_TrxName());
 				if(el.getName().compareTo("Factory Overhead Absorption")==0){
 					price = getProductActualCostPriceFOB(cc, product, as, element, mtrx.get_TrxName());
 				}
 				else{
 					price = getProductActualCostPrice(cc, product, as, element, mtrx.get_TrxName());
 				}
 				if(el.getName().compareTo("Material")==0){
 					BigDecimal llFOB =Env.ZERO;
 					int M_CostElement_ID=getUsageVariancID(cc, cc.get_TrxName(),"Factory Overhead Absorption");
 					if(M_CostElement_ID>0){
 						MCostElement el1=new MCostElement(mtrx.getCtx(), M_CostElement_ID, mtrx.get_TrxName());
 						llFOB = getProductActualCostPricell(cc, product, as, el1, mtrx.get_TrxName());
 					}
 					
 					BigDecimal otherCost=getCurrentCost (product,0, 
 							as,  mtrx.getAD_Org_ID(),as.getM_CostType_ID(), costingMethod,
 							mtrx.getMovementQty(), 0, true, mtrx.get_TrxName());
 					price=price.add(otherCost).add(llFOB);
 				}
 				//final BigDecimal price = getProductActualCostPrice(cc, product, as, element, mtrx.get_TrxName());
 
 				//****end********SL-0001******end********* 
				//end Ayesha@09/08/2020 for std cost
				final BigDecimal amt = roundCost(price.multiply(qty), as.getC_AcctSchema_ID());
				//
				// Create / Update Cost Detail
				MCostDetail cd = getCostDetail(model, mtrx ,as, element.get_ID());
				if (cd == null)		//	createNew
				{	
					cd = new MCostDetail (as, mtrx.getAD_Org_ID(), 
							mtrx.getM_Product_ID(), mtrx.getM_AttributeSetInstance_ID(), 
							element.get_ID(),
							amt,
							qty,
							model.getDescription(),
							mtrx.getMovementDate(), 0,  //for DateAcct mandatory in MCostDetails@Ayesha@26April2026
							mtrx.get_TrxName());
//					cd.setMovementDate(mtrx.getMovementDate());
//					if (cost != null)
//					{	
//						cd.setCurrentCostPrice(cost.getCurrentCostPrice());
//						cd.setCurrentCostPriceLL(cost.getCurrentCostPriceLL());
//					}
//					else
//					{
//						cd.setCurrentCostPrice(Env.ZERO);
//						cd.setCurrentCostPriceLL(Env.ZERO);
//					}
//					cd.setM_CostType_ID(as.getM_CostType_ID());
//					//cd.setCostingMethod(element.getCostingMethod());
//					cd.setM_Transaction_ID(mtrx.get_ID());
					if(model instanceof MPPCostCollector)
						cd.setPP_Cost_Collector_ID(model.get_ID());
				}
				else
				{
					cd.setDeltaAmt(amt.subtract(cd.getAmt()));
					cd.setDeltaQty(mtrx.getMovementQty().subtract(cd.getQty()));
					if (cd.isDelta())
					{
						cd.setProcessed(false);
						cd.setAmt(amt);
						cd.setQty(mtrx.getMovementQty());
					}
				}
				cd.saveEx();
				processCostDetail(cd);
				log.config("" + cd);
			} // for ELements	
		} // Account Schema 			
	}

	private int deleteCostDetail(IDocumentLine model, MAcctSchema as ,int M_CostElement_ID,
			int M_AttributeSetInstance_ID)
	{
		//	Delete Unprocessed zero Differences
		String sql = "DELETE FROM " + MCostDetail.Table_Name
		+ " WHERE Processed='N' AND COALESCE(DeltaAmt,0)=0 AND COALESCE(DeltaQty,0)=0"
		+ " AND "+model.get_TableName()+"_ID=?" 
		+ " AND "+MCostDetail.COLUMNNAME_C_AcctSchema_ID+"=?" 
		+ " AND "+MCostDetail.COLUMNNAME_M_AttributeSetInstance_ID+"=?"
		//			+ " AND "+MCostDetail.COLUMNNAME_M_CostType_ID+"=?"
		+ " AND "+MCostDetail.COLUMNNAME_M_CostElement_ID+"=?";
		Object[] parameters = new Object[]{ model.get_ID(), 
				as.getC_AcctSchema_ID(), 
				M_AttributeSetInstance_ID,
				//as.getM_CostType_ID(),
				M_CostElement_ID};

		int no =DB.executeUpdateEx(sql,parameters, model.get_TrxName());
		if (no != 0)
			log.config("Deleted #" + no);
		return no;
	}
	
	private void processCostDetail(MCostDetail cd)
	{
		if (!cd.isProcessed())
		{
				cd.process();
		}
	}

	public static boolean isActivityControlElement(I_M_CostElement element)
	{
		String costElementType = element.getCostElementType();
		return MCostElement.COSTELEMENTTYPE_Resource.equals(costElementType)
		|| MCostElement.COSTELEMENTTYPE_Overhead.equals(costElementType)
		|| MCostElement.COSTELEMENTTYPE_BurdenMOverhead.equals(costElementType);
	}

	private Collection<MCostElement> getCostElements(Properties ctx)
	{
		return MCostElement.getByCostingMethod(ctx, getCostingMethod());
	}
	
	private Collection<MAcctSchema> getAcctSchema(PO po)
	{
		int AD_Org_ID = po.getAD_Org_ID();
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(po.getCtx(), po.getAD_Client_ID());
		ArrayList<MAcctSchema> list = new ArrayList<MAcctSchema>(ass.length);
		for (MAcctSchema as : ass)
		{
			if(!as.isSkipOrg(AD_Org_ID))
				list.add(as);
		}
		return list;
	}
	
	private MCostDetail getCostDetail(MPPCostCollector cc, int M_CostElement_ID)
	{
		final String whereClause = MCostDetail.COLUMNNAME_PP_Cost_Collector_ID+"=?"
		+" AND "+MCostDetail.COLUMNNAME_M_CostElement_ID+"=?";
		MCostDetail cd = new Query(cc.getCtx(), MCostDetail.Table_Name, whereClause, cc.get_TrxName())
		.setParameters(new Object[]{cc.getPP_Cost_Collector_ID(), M_CostElement_ID})
		.firstOnly();
		return cd;
	}

	private MPPCostCollector createVarianceCostCollector(MPPCostCollector cc, String CostCollectorType)
	{
		MPPCostCollector ccv = new MPPCostCollector(cc.getCtx(), 0, cc.get_TrxName());
		MPPCostCollector.copyValues(cc, ccv);
		ccv.setProcessing(false);
		ccv.setProcessed(false);
		ccv.setDocStatus(MPPCostCollector.STATUS_Drafted);
		ccv.setDocAction(MPPCostCollector.ACTION_Complete);
		ccv.setCostCollectorType(CostCollectorType);
		ccv.setDocumentNo(null); // reset
		ccv.saveEx();
		return ccv;
	}
	
	/**
	 * Create & Proce Cost Detail for Variances
	 * @param ccv
	 * @param amt
	 * @param qty
	 * @param cd (optional)
	 * @param product
	 * @param as
	 * @param element
	 * @return
	 */
	private MCostDetail createVarianceCostDetail(MPPCostCollector ccv, BigDecimal amt, BigDecimal qty,
			MCostDetail cd, MProduct product, MAcctSchema as, MCostElement element)
	{
		final MCostDetail cdv = new MCostDetail(ccv.getCtx(), 0, ccv.get_TrxName());
		if (cd != null)
		{
			MCostDetail.copyValues(cd, cdv);
			cdv.setProcessed(false);
		}
		int MCostDetail_AD_Org_ID=cdv.getAD_Org_ID();
		//if(cdv.getAD_Org_ID()<1) //rifat added 20 March 2021
		{
			// some costdetails creats with 0 ad_org_Id, and thats why total qty negative in ) org
			cdv.setAD_Org_ID(ccv.getAD_Org_ID());
		}//rifat end
		if (product != null)
		{
			cdv.setM_Product_ID(product.getM_Product_ID());
			cdv.setM_AttributeSetInstance_ID(0);
		}
		if (as != null)
		{
			cdv.setC_AcctSchema_ID(as.getC_AcctSchema_ID());
		}
		if (element != null)
		{
			cdv.setM_CostElement_ID(element.getM_CostElement_ID());
		}
		//
		cdv.setPP_Cost_Collector_ID(ccv.getPP_Cost_Collector_ID());
		cdv.setAmt(amt);
		cdv.setQty(qty);
		cdv.saveEx();
		processCostDetail(cdv);
		return cdv;
	}
	
	public void createActivityControl(MPPCostCollector cc)
	{
		if (!cc.isCostCollectorType(MPPCostCollector.COSTCOLLECTORTYPE_ActivityControl))
			return;
		//
		final MProduct product = MProduct.forS_Resource_ID(cc.getCtx(), cc.getS_Resource_ID(), null);
		final RoutingService routingService = RoutingServiceFactory.get().getRoutingService(cc.getAD_Client_ID());
		final BigDecimal qty = routingService.getResourceBaseValue(cc.getS_Resource_ID(), cc);
		for (MAcctSchema as : getAcctSchema(cc))
		{
			for (MCostElement element : getCostElements(cc.getCtx()))
			{
				if (!isActivityControlElement(element))
				{
					continue;
				}
				final CostDimension d = new CostDimension(product,
						as,
						as.getM_CostType_ID(),
						cc.getAD_Org_ID(), //AD_Org_ID,
						product.getM_AttributeSetInstance_ID(), //M_ASI_ID
						element.getM_CostElement_ID());
				final BigDecimal price = getResourceActualCostRate(cc, cc.getS_Resource_ID(), d, cc.get_TrxName());
				BigDecimal costs = price.multiply(qty);
				if (costs.scale() > as.getCostingPrecision())
					costs = costs.setScale(as.getCostingPrecision(), RoundingMode.HALF_UP);
				//
				MCostDetail cd = new MCostDetail(as,
						cc.getAD_Org_ID(), //AD_Org_ID,
						d.getM_Product_ID(),
						product.getM_AttributeSetInstance_ID(), // M_AttributeSetInstance_ID,
						element.getM_CostElement_ID(),
						costs.negate(),
						qty.negate(),
						"", // Description,
						cc.getMovementDate(), 0,  //for DateAcct mandatory in MCostDetails@Ayesha@26April2026
						cc.get_TrxName());
				cd.setPP_Cost_Collector_ID(cc.getPP_Cost_Collector_ID());
				cd.saveEx();
				processCostDetail(cd);
			}
		}
	}
	
	public void createUsageVariances(MPPCostCollector ccuv)
	{
		// Apply only for material Usage Variance
		if (!ccuv.isCostCollectorType(MPPCostCollector.COSTCOLLECTORTYPE_UsegeVariance))
		{
			throw new IllegalArgumentException("Cost Collector is not Material Usage Variance");
		}
		//
		final MProduct product;
		final BigDecimal qty;
		Boolean isCoProduct=false;
		if (ccuv.getPP_Order_BOMLine_ID() > 0)
		{
			product = MProduct.get(ccuv.getCtx(), ccuv.getM_Product_ID());
			qty = ccuv.getMovementQty();
			MPPOrderBOMLine OrderBOMLine= new  MPPOrderBOMLine( Env.getCtx(),  ccuv.getPP_Order_BOMLine_ID(),  ccuv.get_TrxName());
			isCoProduct=OrderBOMLine.isCoProduct();
		}
		else
		{
			product = MProduct.forS_Resource_ID(ccuv.getCtx(), ccuv.getS_Resource_ID(), null);
			final RoutingService routingService = RoutingServiceFactory.get().getRoutingService(ccuv.getAD_Client_ID());
			qty = routingService.getResourceBaseValue(ccuv.getS_Resource_ID(), ccuv);
		}
		//
		for(MAcctSchema as : getAcctSchema(ccuv))
		{
			for (MCostElement element : getCostElements(ccuv.getCtx()))
			{
				MCostElement el=new MCostElement(ccuv.getCtx(), element.get_ID(), ccuv.get_TrxName());
				String Product_Category =product.getM_Product_Category().getName();
				if(isCoProduct && el.getName().compareTo("Material")!=0) {// rifat added for 115777B co-Product where FOB and amortization not calculate during usage variance.
					continue;
				}
				//=================Start Ayesha @09/08/2020 for std cost
				//final BigDecimal price = getProductActualCostPrice(ccuv, product, as, element, ccuv.get_TrxName());
				BigDecimal price = getProductActualCostPrice(ccuv, product, as, element, ccuv.get_TrxName());

				//****Added********SL-0001******Added*********
				final String costingMethod = product.getCostingMethod(as);
				
				if(el.getName().compareTo("Material")==0){
					BigDecimal otherCost=getCurrentCost (product,0, 
							as,  ccuv.getAD_Org_ID(),as.getM_CostType_ID(), costingMethod,
							qty, 0, true, ccuv.get_TrxName());
					price=price.add(otherCost);
				}
				//****end********SL-0001******end*********
				//=================end Ayesha @09/08/2020 for std cost
				final BigDecimal amt = roundCost(price.multiply(qty), as.getC_AcctSchema_ID());
				//
				// Create / Update Cost Detail
				createVarianceCostDetail(ccuv,
						amt, qty,
						null, // no original cost detail
						product,
						as,
						element);
			} // for ELements	
		} // Account Schema 			
	}
	
	public void createRateVariances(MPPCostCollector cc)
	{
		final MProduct product;
		if (cc.isCostCollectorType(MPPCostCollector.COSTCOLLECTORTYPE_ActivityControl))
		{
			final I_AD_WF_Node node = cc.getPP_Order_Node().getAD_WF_Node();
			product = MProduct.forS_Resource_ID(cc.getCtx(), node.getS_Resource_ID(), null);
		}
		else if (cc.isCostCollectorType(MPPCostCollector.COSTCOLLECTORTYPE_ComponentIssue))
		{
			//=================Start Ayesha @09/08/2020 for std cost
			/*final I_PP_Order_BOMLine bomLine = cc.getPP_Order_BOMLine();
			product = MProduct.get(cc.getCtx(), bomLine.getM_Product_ID());*/
			/**
			 * Rifat blocked this for additional product
			 *
			final I_PP_Order_BOMLine bomLine = cc.getPP_Order_BOMLine();
			product = MProduct.get(cc.getCtx(), bomLine.getM_Product_ID());
			*/
			//Rifat Added this for additional product
			if(cc.IsAddProduct()){
				return;
			}
			else{
				final I_PP_Order_BOMLine bomLine = cc.getPP_Order_BOMLine();
				product = MProduct.get(cc.getCtx(), bomLine.getM_Product_ID());
			}
			//end rifat
			//=================end Ayesha @09/08/2020 for std cost
		}
		else
		{
			return;
		}
		
		MPPCostCollector ccrv = null; // Cost Collector - Rate Variance
		for (MAcctSchema as : getAcctSchema(cc))
		{
			for (MCostElement element : getCostElements(cc.getCtx()))
			{
				final MCostDetail cd = getCostDetail(cc, element.getM_CostElement_ID());
				if (cd == null)
					continue;
				//
				final BigDecimal qty = cd.getQty();
				final BigDecimal priceStd = getProductStandardCostPrice(cc, product, as, element);
				final BigDecimal priceActual = getProductActualCostPrice(cc, product, as, element, cc.get_TrxName());
				final BigDecimal amtStd = roundCost(priceStd.multiply(qty), as.getC_AcctSchema_ID());
				final BigDecimal amtActual = roundCost(priceActual.multiply(qty), as.getC_AcctSchema_ID());
				if (amtStd.compareTo(amtActual) == 0)
					continue;
				//
				if (ccrv == null)
				{
					ccrv = createVarianceCostCollector(cc, MPPCostCollector.COSTCOLLECTORTYPE_RateVariance);
				}
				//
				createVarianceCostDetail(ccrv,
						amtActual.negate(), qty.negate(),
						cd, null, as, element);
				createVarianceCostDetail(ccrv,
						amtStd, qty,
						cd, null, as, element);
			}
		}
		//
		if (ccrv != null)
		{
			boolean ok = ccrv.processIt(MPPCostCollector.ACTION_Complete);
			ccrv.saveEx();
			if (!ok)
				throw new AdempiereException(ccrv.getProcessMsg());
		}
	}

	public void createMethodVariances(MPPCostCollector cc)
	{
		if(cc.isCostCollectorType(MPPCostCollector.COSTCOLLECTORTYPE_MethodChangeVariance))
		{		
			for (MAcctSchema as : getAcctSchema(cc))
			{
			
				for (MCostElement element : getCostElements(cc.getCtx()))
				{
					final MProduct product = cc.getM_Product(); 
					final BigDecimal qty = cc.getMovementQty();
					final BigDecimal priceStd = getProductActualCostPrice(cc, product, as, element, cc.get_TrxName());
					final BigDecimal amtStd = priceStd.multiply(qty);
					createVarianceCostDetail(cc,
							amtStd,qty,
							null, product, as, element);
				}
			}
			return;
		}
		//create the variance for routing	
		if (!cc.isCostCollectorType(MPPCostCollector.COSTCOLLECTORTYPE_ActivityControl))
			return;
		//
		final int std_resource_id = cc.getPP_Order_Node().getAD_WF_Node().getS_Resource_ID();
		final int actual_resource_id = cc.getS_Resource_ID();
		if (std_resource_id == actual_resource_id)
		{
			return;
		}
		//
		MPPCostCollector ccmv = null; // Cost Collector - Method Change Variance
		final RoutingService routingService = RoutingServiceFactory.get().getRoutingService(cc.getAD_Client_ID());
		for (MAcctSchema as : getAcctSchema(cc))
		{
			for (MCostElement element : getCostElements(cc.getCtx()))
			{
				final MProduct resourcePStd = MProduct.forS_Resource_ID(cc.getCtx(), std_resource_id, null); 
				final MProduct resourcePActual = MProduct.forS_Resource_ID(cc.getCtx(), actual_resource_id, null);
				final BigDecimal priceStd = getProductActualCostPrice(cc, resourcePStd, as, element, cc.get_TrxName());
				final BigDecimal priceActual = getProductActualCostPrice(cc, resourcePActual, as, element, cc.get_TrxName());
				if (priceStd.compareTo(priceActual) == 0)
				{
					continue;
				}
				//
				if (ccmv == null)
				{
					ccmv = createVarianceCostCollector(cc, MPPCostCollector.COSTCOLLECTORTYPE_MethodChangeVariance);
				}
				//
				final BigDecimal qty = routingService.getResourceBaseValue(cc.getS_Resource_ID(), cc);
				final BigDecimal amtStd = priceStd.multiply(qty); 
				final BigDecimal amtActual = priceActual.multiply(qty);
				//
				createVarianceCostDetail(ccmv,
						amtActual, qty,
						null, resourcePActual, as, element);
				createVarianceCostDetail(ccmv,
						amtStd.negate(), qty.negate(),
						null, resourcePStd, as, element);
			}
		}
		//
		if (ccmv != null)
		{
			boolean ok = ccmv.processIt(MPPCostCollector.ACTION_Complete);
			ccmv.saveEx();
			if (!ok)
				throw new AdempiereException(ccmv.getProcessMsg());
		}
	}
	
	//Start Ayesha@09/08/2020 for std cost
	
	public BigDecimal getProductActualCostPricell(MPPCostCollector cc, MProduct product, MAcctSchema as, MCostElement element, String trxName)
	{
		CostDimension d = new CostDimension(product,
				as, as.getM_CostType_ID(),
				///0, //AD_Org_ID,//rifat blocked
				//0, //M_ASI_ID//rifat blocked
				cc.getAD_Org_ID(), //AD_Org_ID,
				product.getM_AttributeSetInstance_ID(),//rifat change for get cost from specific MO org, not * org
				element.getM_CostElement_ID());
		MCost cost = d.toQuery(MCost.class, trxName).firstOnly();
		if(cost == null)
		{	
			return Env.ZERO;
			//throw new AdempiereException("@NotFound@ @M_Cost_ID@ - "+as+", "+element); 
		}	
		BigDecimal price = cost.getCurrentCostPriceLL();
		return roundCost(price, as.getC_AcctSchema_ID());
	}
	
	public void createYeildVariance (MPPCostCollector ccuv)
	{
		System.out.println("------------------------------"+ccuv.get_TrxName());
		for(MAcctSchema as : getAcctSchema(ccuv))
		{
			// Cost Detail
			BigDecimal totalYeildVariance=Env.ZERO;
			BigDecimal qty = ccuv.getMovementQty();
			final MProduct product = MProduct.get(ccuv.getCtx(), ccuv.getM_Product_ID());
			final String costingMethod = product.getCostingMethod(as);
			if (!getCostingMethod().equals(costingMethod))
			{
				throw new AdempiereException("Costing method not supported - "+costingMethod);
			}
			//
			for (MCostElement element : getCostElements(ccuv.getCtx()))
			{
				BigDecimal price=Env.ZERO;
				//price = getProductActualCostPrice(ccuv, product, as, element, ccuv.get_TrxName());
				/**
				 * Mail: Re: Factory overhead and Ledger
				 * Date 12 Dec 2018
				 * Rifat 
				 * when cost element FOA then only raw material overhead added in FO variance
				 */
				if(element.getName().compareTo("Factory Overhead Absorption")==0){//Factory Overhead Absorption
					price = getProductActualCostPricell(ccuv, product, as, element, ccuv.get_TrxName());// rifat block 01 jan 2019 . should not create this 
				}
				else{
					price = getProductActualCostPrice(ccuv, product, as, element, ccuv.get_TrxName());
				}
				 
				//****Added********SL-0001******Added*********
				MCostElement el=new MCostElement(ccuv.getCtx(), element.get_ID(), ccuv.get_TrxName());
				if(el.getName().compareTo("Material")==0){
					BigDecimal otherCost=getCurrentCost (product,0, 
							as,  ccuv.getAD_Org_ID(),as.getM_CostType_ID(), costingMethod,
							qty, 0, true, ccuv.get_TrxName());
					price=price.add(otherCost);
				}
				//****end********SL-0001******end*********
				
				final BigDecimal amt = roundCost(price.multiply(qty), as.getC_AcctSchema_ID());
				totalYeildVariance=totalYeildVariance.add(amt);
				//
				// Create / Update Cost Detail
				createVarianceCostDetail(ccuv,
						amt, qty,
						null, // no original cost detail
						product,
						as,
						element);
			} // for ELements
			
			if(totalYeildVariance.compareTo(Env.ZERO)!=0){ // new record.
				int M_CostElement_ID=getUsageVariancID(ccuv, ccuv.get_TrxName(),"Yeild Variance");
				if(M_CostElement_ID<1){
					throw new AdempiereException(" M_CostElement Yeild Variance Not found ");
				}
				BigDecimal movementQty=getMaterialReceiptQty(ccuv, ccuv.get_TrxName());
				if(movementQty.compareTo(Env.ZERO)==0){
					throw new AdempiereException(" Cost Collector Type MaterialReceipt Qty Should Not Zero");
				}
				//final BigDecimal amt = roundCost(totalYeildVariance.multiply(movementQty), as.getC_AcctSchema_ID());
				BigDecimal currentcostprice=totalYeildVariance.divide(movementQty, 12, BigDecimal.ROUND_HALF_UP);
				
				String retValue="";
				MCostVariance mCostVariance=new MCostVariance (ccuv.getCtx() ,0, ccuv.get_TrxName());	
				
				/** 
				 * This portion written for stop update variance qty in multiple time for same variance.
				 * Date 23 06 2019
				 * Rifat
				 */
				int record_ID=mCostVariance.Find_costvariance_average_NEW (ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
						ccuv.getM_AttributeSetInstance_ID(),M_CostElement_ID, ccuv.getM_Product_ID());
				if(record_ID>1){
					retValue=mCostVariance.costvariance_average_cost_collector(ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
							totalYeildVariance,Env.ZERO, ccuv.getM_AttributeSetInstance_ID(),
							M_CostElement_ID, ccuv.getM_Product_ID());
				}
				else{
					retValue=mCostVariance.Savecostvariance_average(ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
							currentcostprice,movementQty, ccuv.getM_AttributeSetInstance_ID(),
							M_CostElement_ID, ccuv.getM_Product_ID());
				}
				if(retValue.compareTo("@OK@")!=0){
					MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
					String m_processMsg = cl.getName()+" not Saved for Org_ID="+ccuv.getAD_Org_ID()
							+ "<br>"+retValue;
					throw new AdempiereException(m_processMsg);
				}
				/*
				X_T_CostVariance cv=new X_T_CostVariance (ccuv.getCtx() ,0, ccuv.get_TrxName());			
				cv.setAD_Org_ID(ccuv.getAD_Org_ID());
				cv.setC_AcctSchema_ID(as.get_ID());
				cv.setM_CostType_ID(as.getM_CostType_ID());
				cv.setM_CostElement_ID(M_CostElement_ID);
				cv.setM_Product_ID(ccuv.getM_Product_ID());
				cv.setM_AttributeSetInstance_ID(ccuv.getM_AttributeSetInstance_ID());
				cv.setCurrentQty(movementQty);
				cv.setCurrentCostPrice(currentcostprice);
				cv.setCurrentCostPriceLL(Env.ZERO);
				cv.setCumulatedQty(movementQty);
				cv.setCumulatedAmt(totalYeildVariance);
				  
				if(!cv.save()){
					throw new AdempiereException("Usage variance not Save for Product "+ccuv.getM_Product_ID());

				}
				*/
			}
			//else{
			//	throw new AdempiereException("Variance_ID not FOUND for Product "+product.getValue()+"-"+product.getName());
			//}
			
		} // Account Schema 			
	}
	
	public void createVarianceAdjustment (MPPCostCollector ccuv)
	{
		//System.out.println("------------------------------"+ccuv.get_TrxName());
		for(MAcctSchema as : getAcctSchema(ccuv))
		{
			// Cost Detail
			BigDecimal qty = ccuv.getMovementQty();
			final MProduct product = MProduct.get(ccuv.getCtx(), ccuv.getM_Product_ID());
			String Category = getCategory(product,ccuv.get_TrxName());
			final String costingMethod = product.getCostingMethod(as);
			if (!getCostingMethod().equals(costingMethod))
			{
				throw new AdempiereException("Costing method not supported - "+costingMethod);
			}
			BigDecimal amt=Env.ZERO;
			/*if(Category.equals("Egg") ){
				for (MCostElement element : getCostElements(ccuv.getCtx())){
					MCostElement el=new MCostElement(ccuv.getCtx(), element.get_ID(), ccuv.get_TrxName());
					if(el.getName().compareTo("Material")==0){
						amt =getEggUsageVariance(ccuv, ccuv.get_TrxName(),element.get_ID());
					}
				}
			}
			else*/
			{
				amt =getUsageVariance(ccuv, ccuv.get_TrxName());
				BigDecimal NonBomItemsamt =getUsageVarianceForNonBomItems(ccuv, ccuv.get_TrxName());
				amt=amt.add(NonBomItemsamt);
			}
			/*
			if(Category.equals("Bird") ){
				MPPOrder ppOrder = new MPPOrder(ccuv.getCtx(), ccuv.getPP_Order_ID(), ccuv.get_TrxName());;
				BigDecimal qtyOpen=ppOrder.getQtyOpen();
				if (qtyOpen.signum() != 0)
				{
					BigDecimal otherCost=getCurrentCost (product,0, 
							as,  ccuv.getAD_Org_ID(),as.getM_CostType_ID(), costingMethod,
							qtyOpen, 0, true, ccuv.get_TrxName());
					amt=amt.add(otherCost);
				}
			}
			*/
			
			int M_CostElement_ID=getUsageVariancID(ccuv, ccuv.get_TrxName(),"Usage variance");
			if(M_CostElement_ID<1){
				throw new AdempiereException(" M_CostElement Usage variance Not found ");
			}
			MCostElement el=new MCostElement(ccuv.getCtx(), M_CostElement_ID, ccuv.get_TrxName());;

			/*
			createVarianceCostDetail(ccuv,
				amt, qty,
				null, // no original cost detail
				product,
				as,
				el);
			// new record.
			*/
			if(amt.compareTo(Env.ZERO)!=0){
				
				/*
				BigDecimal currentcostprice=amt.divide(qty, 12, BigDecimal.ROUND_HALF_UP);
				X_T_CostVariance cv=new X_T_CostVariance (ccuv.getCtx() ,0, ccuv.get_TrxName());			
				cv.setAD_Org_ID(ccuv.getAD_Org_ID());
				cv.setC_AcctSchema_ID(as.get_ID());
				cv.setM_CostType_ID(as.getM_CostType_ID());
				cv.setM_CostElement_ID(el.get_ID());
				cv.setM_Product_ID(ccuv.getM_Product_ID());
				cv.setM_AttributeSetInstance_ID(ccuv.getM_AttributeSetInstance_ID());
				cv.setCurrentQty(ccuv.getMovementQty());
				cv.setCurrentCostPrice(currentcostprice);
				cv.setCurrentCostPriceLL(Env.ZERO);
				cv.setCumulatedQty(ccuv.getMovementQty());
				cv.setCumulatedAmt(amt);
				  
				if(!cv.save()){
					throw new AdempiereException("M_costElement_ID not Save for Product "+ccuv.getM_Product_ID());

				}
				*/
				BigDecimal currentcostprice=amt.divide(qty, 12, BigDecimal.ROUND_HALF_UP);
				String retValue="";
				MCostVariance mCostVariance=new MCostVariance (ccuv.getCtx() ,0, ccuv.get_TrxName());	
				retValue=mCostVariance.createCostVariancedetail (ccuv.getAD_Org_ID(),ccuv.getM_Product_ID(),ccuv.getM_AttributeSetInstance_ID(),
						ccuv.get_ID(),M_CostElement_ID,currentcostprice,ccuv.getMovementQty(),"PP_Cost_Collector_ID",ccuv.get_TrxName(),"N","");
				if(retValue.compareTo("@OK@")!=0)
				{
					MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
					String m_processMsg = cl.getName()+" not Saved <br>"+retValue;
					throw new AdempiereException(m_processMsg);
					//return DocAction.STATUS_Invalid;
				}

				/** 
				 * This portion written for stop update variance qty in multiple time for same variance.
				 * Date 23 06 2019
				 * Rifat
				 */
				int record_ID=mCostVariance.Find_costvariance_average_NEW(ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
						ccuv.getM_AttributeSetInstance_ID(),M_CostElement_ID, ccuv.getM_Product_ID());
				if(record_ID>1){
					retValue=mCostVariance.costvariance_average_cost_collector(ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
							amt,Env.ZERO, ccuv.getM_AttributeSetInstance_ID(),
							M_CostElement_ID, ccuv.getM_Product_ID());
				}
				else{
					retValue=mCostVariance.Savecostvariance_average(ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
							currentcostprice,ccuv.getMovementQty(), ccuv.getM_AttributeSetInstance_ID(),
							M_CostElement_ID, ccuv.getM_Product_ID());
				}
				if(retValue.compareTo("@OK@")!=0)
				{
					MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
					String m_processMsg = cl.getName()+" not Saved for Org_ID="+ccuv.getAD_Org_ID()
							+ "<br>"+retValue;
					throw new AdempiereException(m_processMsg);
				}
				
			}
			//else{
				//throw new AdempiereException("Variance_ID not FOUND for Product "+product.getValue()+"-"+product.getName());
			//}
			
			if(Category.equals("Egg") ){// Adjust Amortization Expence with Bird cost
				
				//DataCorrection(ccuv); // rifat blocked 07 Mar 2022
				int Amortization_Expence_ID=getUsageVariancID(ccuv, ccuv.get_TrxName(),"Amortization Expense");
				if(Amortization_Expence_ID<1){
					throw new AdempiereException(" M_CostElement Amortization Expense Not found ");
				}
				int m_costElementvariance_ID=getm_costElementvariance_ID(Amortization_Expence_ID, as, ccuv.get_TrxName());
				if(m_costElementvariance_ID<1){
					throw new AdempiereException(" M_CostElement Amortization Expense variance Not found ");
				}
				BigDecimal TotalExpenseamt =getAmortization_Expense(ccuv, ccuv.get_TrxName(),Amortization_Expence_ID);
				int Amortization_Product_ID=getAmortizationProductID(ccuv, ccuv.get_TrxName());
				if(Amortization_Product_ID<1){
					throw new AdempiereException(" Amortization_Product_ID (Female Bird ID) Not found ");
				}
				ArrayList storageData =avilqnty(Amortization_Product_ID,ccuv.getAD_Org_ID(),ccuv.getM_Locator_ID(), ccuv.get_TrxName());
				if(storageData.size()<1){//no storage
					MProduct product1 = MProduct.get(ccuv.getCtx(), Amortization_Product_ID);
					throw new AdempiereException(" Available Bird Qty Not found for Amortization."
							+ "<br> Product: "+product1.getValue()+"-"+product1.getName());
				}
				if(storageData.size()>1){// multiple storage
					MProduct product1 = MProduct.get(ccuv.getCtx(), Amortization_Product_ID);
					throw new AdempiereException(" Bird Qty need to be Marge.Use Flock Marge for Amortization calculation."
							+ "<br> Product: "+product1.getValue()+"-"+product1.getName());
				}
				Vector productLine = (Vector) storageData.get(0);
				BigDecimal movementQty=(BigDecimal) productLine.get(0);
				int M_AttributeSetInstance_ID=(Integer)(productLine.get(1));
				BigDecimal totaBirdCost=getBirdCost(movementQty,ccuv.getAD_Client_ID(),ccuv.getAD_Org_ID(),Amortization_Product_ID,M_AttributeSetInstance_ID,ccuv.get_TrxName());
				totaBirdCost=totaBirdCost.subtract(movementQty);;// keep 1 tk for per bird
				//totaBirdCost=movementQty;// for test purpose
				BigDecimal remBalance=totaBirdCost.add(TotalExpenseamt);
				BigDecimal currentcostprice=Env.ZERO;
				if(remBalance.signum()==-1) {
					//Partially distributed Cost // Tasdik Sir requerment
					currentcostprice=TotalExpenseamt.divide(ccuv.getMovementQty(), 12, BigDecimal.ROUND_HALF_UP);
					
					//Other amount Yeild variance For Egg
					String retValue="";
					MCostVariance mCostVariance=new MCostVariance (ccuv.getCtx() ,0, ccuv.get_TrxName());
					int M_CostElement_ID1=getUsageVariancID(ccuv, ccuv.get_TrxName(),"Yeild Variance");
					if(M_CostElement_ID1<1){
						throw new AdempiereException(" M_CostElement Yeild Variance Not found ");
					}
					retValue=mCostVariance.createCostVariancedetail (ccuv.getAD_Org_ID(),ccuv.getM_Product_ID(),ccuv.getM_AttributeSetInstance_ID(),
							ccuv.get_ID(),M_CostElement_ID1,currentcostprice,ccuv.getMovementQty(),"PP_Cost_Collector_ID",ccuv.get_TrxName(),"N","UnAllocated");
					if(retValue.compareTo("@OK@")!=0)
					{
						MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
						String m_processMsg = cl.getName()+" not Saved <br>"+retValue;
						throw new AdempiereException(m_processMsg);
						//return DocAction.STATUS_Invalid;
					}				
					int record_ID=mCostVariance.Find_costvariance_average_NEW (ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
							ccuv.getM_AttributeSetInstance_ID(),M_CostElement_ID1, ccuv.getM_Product_ID());
					if(record_ID>1){
						retValue=mCostVariance.costvariance_average_cost_collector(ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
								remBalance,Env.ZERO, ccuv.getM_AttributeSetInstance_ID(),
								M_CostElement_ID1, ccuv.getM_Product_ID());
					}
					else{
						retValue=mCostVariance.Savecostvariance_average(ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
								currentcostprice,ccuv.getMovementQty(), ccuv.getM_AttributeSetInstance_ID(),
								M_CostElement_ID1, ccuv.getM_Product_ID());
					}
					if(retValue.compareTo("@OK@")!=0){
						MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
						String m_processMsg = cl.getName()+" not Saved for Org_ID="+ccuv.getAD_Org_ID()
								+ "<br>"+retValue;
						throw new AdempiereException(m_processMsg);
					} 
					/* Rifat block 8 Aug 2022
					 * 
					if(totaBirdCost.compareTo(Env.ONE)==-1) {
						continue;
					}
					currentcostprice=totaBirdCost.negate().divide(movementQty, 12, BigDecimal.ROUND_HALF_UP); // this balance adjust to Bird
					*/
					continue;
				}
				else {
					// full amortization distributed in Bird cost
					currentcostprice=TotalExpenseamt.divide(movementQty, 12, BigDecimal.ROUND_HALF_UP);
				}
				
				String retValue="";
				MCostVariance mCostVariance=new MCostVariance (ccuv.getCtx() ,0, ccuv.get_TrxName());	
				
				retValue=mCostVariance.createCostVariancedetail (ccuv.getAD_Org_ID(),Amortization_Product_ID,M_AttributeSetInstance_ID,
						ccuv.get_ID(),m_costElementvariance_ID,currentcostprice,movementQty,"PP_Cost_Collector_ID",ccuv.get_TrxName(),"N","");
				if(retValue.compareTo("@OK@")!=0)
				{
					MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
					String m_processMsg = cl.getName()+" not Saved <br>"+retValue;
					throw new AdempiereException(m_processMsg);
					//return DocAction.STATUS_Invalid;
				}				
				int record_ID=mCostVariance.Find_costvariance_average_NEW (ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
						M_AttributeSetInstance_ID,m_costElementvariance_ID, Amortization_Product_ID);
				if(record_ID>1){
					retValue=mCostVariance.costvariance_average_cost_collector(ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
							TotalExpenseamt,Env.ZERO, M_AttributeSetInstance_ID,
							m_costElementvariance_ID, Amortization_Product_ID);
				}
				else{
					retValue=mCostVariance.Savecostvariance_average(ccuv.get_TrxName(), ccuv.getAD_Org_ID(),
							currentcostprice,movementQty, M_AttributeSetInstance_ID,
							m_costElementvariance_ID, Amortization_Product_ID);
				}
				if(retValue.compareTo("@OK@")!=0){
					MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
					String m_processMsg = cl.getName()+" not Saved for Org_ID="+ccuv.getAD_Org_ID()
							+ "<br>"+retValue;
					throw new AdempiereException(m_processMsg);
				}
				
				
			}
		} // Account Schema 			
	}
	public void DataCorrection(MPPCostCollector ccuv) {
		Timestamp ts1=ccuv.getMovementDate();
		Timestamp ts2 = Timestamp.valueOf("2022-03-10 09:01:16");  
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(ccuv.getCtx(), ccuv.getAD_Client_ID());
		MAcctSchema as = acctschemas[0];
		if(ts1.compareTo(ts2)==-1) {

			int Amortization_Product_ID=getAmortizationProductID(ccuv, ccuv.get_TrxName());
			if(Amortization_Product_ID<1){
				throw new AdempiereException(" Amortization_Product_ID (Female Bird ID) Not found ");
			}
			ArrayList storageData =avilqnty(Amortization_Product_ID,ccuv.getAD_Org_ID(),ccuv.getM_Locator_ID(), ccuv.get_TrxName());
			if(storageData.size()<1){//no storage
				MProduct product1 = MProduct.get(ccuv.getCtx(), Amortization_Product_ID);
				throw new AdempiereException(" Available Bird Qty Not found for Amortization."
						+ "<br> Product: "+product1.getValue()+"-"+product1.getName());
			}
			if(storageData.size()>1){// multiple storage
				MProduct product1 = MProduct.get(ccuv.getCtx(), Amortization_Product_ID);
				throw new AdempiereException(" Bird Qty need to be Marge.Use Flock Marge for Amortization calculation."
						+ "<br> Product: "+product1.getValue()+"-"+product1.getName());
			}
			Vector productLine = (Vector) storageData.get(0);
			BigDecimal movementQty=(BigDecimal) productLine.get(0);
			int M_AttributeSetInstance_ID=(Integer)(productLine.get(1));
			BigDecimal totaBirdCost=getBirdCost(movementQty,ccuv.getAD_Client_ID(),ccuv.getAD_Org_ID(),Amortization_Product_ID,M_AttributeSetInstance_ID,ccuv.get_TrxName());
			BigDecimal BirdCostPerUnit=totaBirdCost.divide(movementQty, 10, BigDecimal.ROUND_HALF_UP);
			if(BirdCostPerUnit.compareTo(BigDecimal.valueOf(50.0))<0) {
				BigDecimal updatedCost=Env.ZERO;
				// Find Std cost 
				String sql = " select sum(amt*qty) from t_costvariancedetail where pp_cost_collector_ID in "
						+ "( select pp_cost_collector_ID from pp_cost_collector where " + 
						" m_product_id="+ccuv.getM_Product_ID()
						+ " and m_locator_id="+ccuv.getM_Locator_ID()
						+ " and costcollectortype='180'" + 
						")  and m_costelement_id=1000010"; 
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, ccuv.get_TrxName());
					rs = pstmt.executeQuery ();
					if(rs.next ())
					{
						updatedCost=rs.getBigDecimal(1);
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
				if(updatedCost.signum()!=0) {
					BigDecimal CurrentCostPrice=updatedCost.divide(movementQty, 10, BigDecimal.ROUND_HALF_UP);
					System.out.println();
					String SqlChargeTC=" select t_costvariance_ID from t_costvariance where "
							+ " ad_client_id ="+ccuv.getAD_Client_ID()
							+ " and AD_Org_ID="+ccuv.getAD_Org_ID()
							+ " and m_product_id="+Amortization_Product_ID
							+ " and m_attributesetinstance_iD="+M_AttributeSetInstance_ID
							+ " and m_costelement_ID=1000010" + 
							"";
					int t_costvariance_ID=DB.getSQLValue(ccuv.get_TrxName(), SqlChargeTC);
					if(t_costvariance_ID>1) {
						 X_T_CostVariance cv= new X_T_CostVariance(ccuv.getCtx(),t_costvariance_ID, ccuv.get_TrxName());
						 cv.setCurrentCostPrice(CurrentCostPrice);
						 if(!cv.save()){
							 throw new AdempiereException(" Data not saved in T_CostVariance Table during Amortization Correction");
						    }
					}
					
					
				}
			}
			
		}
	}
	
	public static BigDecimal getBirdCost (BigDecimal movementQty, int AD_Client_ID,int AD_Org_ID, int Amortization_Product_ID, int M_AttributeSetInstance_ID, String trxName )
	{
		BigDecimal totalCost=Env.ZERO;
		// Find Std cost 
		String sql = " select coalesce(sum(coalesce((m.currentcostprice+m.currentcostpricell),0))*"+movementQty+",0) from M_cost m"
				+ " join M_CostElement cl on (m.M_CostElement_ID=cl.M_CostElement_ID)"
				+ " where  m.ad_client_id ="+AD_Client_ID
				+ " and m.AD_Org_ID="+AD_Org_ID
				+ " and m.m_product_id="+Amortization_Product_ID
				+ " and cl.isactive='Y' and cl.M_CostElement_ID not in ( 1000001)"; // 1000001=Average Invoice
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, trxName);
			rs = pstmt.executeQuery ();
			if(rs.next ())
			{
				totalCost=rs.getBigDecimal(1);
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
		
		sql = " select coalesce(sum((coalesce(currentcostprice,0)+coalesce(currentcostpricell,0))*currentqty),0) from t_costvariance"
				+ " where  ad_client_id ="+AD_Client_ID
				+ " and AD_Org_ID="+AD_Org_ID
				+ " and m_product_id="+Amortization_Product_ID
				+ " and m_attributesetinstance_iD="+M_AttributeSetInstance_ID; 
		pstmt = null;
		rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, trxName);
			rs = pstmt.executeQuery ();
			if(rs.next ())
			{
				BigDecimal c=rs.getBigDecimal(1);
				totalCost=totalCost.add(rs.getBigDecimal(1));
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

		
		return totalCost;
	}
	
	public static int getm_costElementvariance_ID (int costElementData_ID,MAcctSchema as, String trxName )
	{
		int m_costElementvariance_ID=0;
		String sql = " SELECT m_costElementvariance_ID FROM  M_CostElement_Acct"
				+ " WHERE  m_costElement_ID=?"
				+ " AND AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, trxName);
			pstmt.setInt (1, costElementData_ID);
			pstmt.setInt (2, as.getAD_Client_ID());
			rs = pstmt.executeQuery ();
			if(rs.next ())
			{
				m_costElementvariance_ID=rs.getInt(1);
				
				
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

		
		return m_costElementvariance_ID;
	}
	
	private ArrayList avilqnty(int m_product_id, int  AD_Org_ID, int M_Locator_ID,String trxName) {
		BigDecimal qnty=Env.ZERO;		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		ArrayList data=new ArrayList();
		data.clear();
		sql = new StringBuffer("");		
		int cnt=0;
		sql.append(" select sum(coalesce(qtyonhand,0)) AS avlQty,m_attributesetinstance_id "
					+" from m_storageonhand "
					+" where m_product_id = "+m_product_id
					+" and m_locator_id = "+M_Locator_ID
					+" and ad_org_id = " +AD_Org_ID 
					+" Group by m_attributesetinstance_id having sum(coalesce(qtyonhand,0))>0");
		Boolean conf=false;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			boolean isfound=false;
			pstmt = DB.prepareStatement(sql.toString(), trxName);
			rs = pstmt.executeQuery();
			while (rs.next())
			{	
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getBigDecimal(1));
				line.add(rs.getInt(2));
				data.add(line);				      
			}
		}catch (SQLException e){
			//log.log(Level.SEVERE, sql.toString(), e);
		}	
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;				
	}
	
	//****Added********SL-0001******Added*********
		/**
		 * 	Get Current Cost Price for Costing Level
		 *	@param product product
		 *	@param M_ASI_ID costing level asi
		 *	@param Org_ID costing level org
		 *	@param M_CostType_ID cost type
		 *	@param as AcctSchema
		 *	@param costingMethod method
		 *	@param qty quantity
		 *	@param C_OrderLine_ID optional order line
		 *	@param zeroCostsOK zero/no costs are OK
		 *	@param trxName trx
		 *	@return cost price or null
		 */
		public static BigDecimal getCurrentCost (MProduct product,int M_ASI_ID,
			MAcctSchema as, int Org_ID, int M_CostType_ID,
			String costingMethod, BigDecimal qty, int C_OrderLine_ID,
			boolean zeroCostsOK, String trxName)
		{
			BigDecimal CurrentCostPrice=Env.ZERO;
			String CostingLevel = product.getCostingLevel(as);
			if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
				Org_ID = 0;
			/*
			String sql = "SELECT"
				+ " COALESCE(SUM(c.CurrentCostPrice),0),c.M_CostElement_ID,"		// 1
				+ " ce.CostElementType, ce.CostingMethod,"		// 2,3
				+ " c.Percent,"			// 4,5
				+ " COALESCE(SUM(c.CurrentCostPriceLL),0) "		// 6
				+ " FROM M_Cost c"
				+ " JOIN M_CostElement ce ON (c.M_CostElement_ID=ce.M_CostElement_ID) "
				+ " WHERE ce.isactive='Y' and c.AD_Client_ID=? AND c.AD_Org_ID=?"		//	#1/2
				+ " AND c.M_Product_ID=?"							//	#3
				+ " AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)"	//	#4
				+ " AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=?"	//	#5/6
				+ " AND (ce.CostingMethod IS NULL) "	//	#7
				+ "GROUP BY ce.CostElementType, ce.CostingMethod, c.Percent, c.M_CostElement_ID";
			*/
			String sql = " SELECT "
						+" COALESCE(c.CurrentCostPrice,0),c.M_CostElement_ID, "
						+" (select CostElementType from M_CostElement ce where ce.M_CostElement_id = c.M_CostElement_id) as CostElementType, "
						+" (select CostingMethod from M_CostElement ce where ce.M_CostElement_id = c.M_CostElement_id) as CostingMethod, "
						+" c.Percent, "
						+" COALESCE(c.CurrentCostPriceLL,0) "
						+" FROM "
						+" M_Cost c "
						+" WHERE "
						+" c.AD_Org_ID=?"
						+" AND c.M_Product_ID=? "
						+" AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=? "
						+" AND exists(select 1 from M_CostElement ce where ce.M_CostElement_ID = c.M_CostElement_ID and ce.isactive='Y' and ce.CostingMethod IS NULL) "
						+" AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)";
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				pstmt = DB.prepareStatement (sql, trxName);
				//pstmt.setInt (1, product.getAD_Client_ID());
				pstmt.setInt (1, Org_ID);
				pstmt.setInt (2, product.getM_Product_ID());
				pstmt.setInt (3, M_CostType_ID);
				pstmt.setInt (4, as.getC_AcctSchema_ID());
				pstmt.setInt (5, M_ASI_ID);
				//pstmt.setInt (7, MCostElement_ID);
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					BigDecimal currentCostPrice = rs.getBigDecimal(1);
					if (currentCostPrice != null && currentCostPrice.signum() != 0)
					{
						CurrentCostPrice=CurrentCostPrice.add(rs.getBigDecimal(1));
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
			return CurrentCostPrice;
		}	
		
		public static ArrayList getCostVariance (MProduct product,int M_ASI_ID,
				MAcctSchema as, int Org_ID, int M_CostType_ID,
				String costingMethod, BigDecimal qty, int C_OrderLine_ID,
				boolean zeroCostsOK, String trxName){
				ArrayList data = new ArrayList();
				
				String CostingLevel = product.getCostingLevel(as);
				if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
					Org_ID = 0;
				String sql = "SELECT (coalesce(CurrentCostPrice,0)+coalesce(CurrentCostPricell,0)),M_CostElement_ID from T_CostVariance "
					+ "WHERE AD_Org_ID=?"		//	#1/2
					+ " AND M_Product_ID=?"							//	#3
					+ " AND (M_AttributeSetInstance_ID=? )"	//	#4
					+ " AND M_CostType_ID=? AND C_AcctSchema_ID=?";
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					//pstmt.setInt (1, product.getAD_Client_ID());
					pstmt.setInt (1, Org_ID);
					pstmt.setInt (2, product.getM_Product_ID());
					pstmt.setInt (3, M_ASI_ID);
					pstmt.setInt (4, M_CostType_ID);
					pstmt.setInt (5, as.getC_AcctSchema_ID());
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						BigDecimal currentCostPrice = rs.getBigDecimal(1);
						if (currentCostPrice != null && currentCostPrice.signum() != 0)
						{
							Vector<Object> line = new Vector<Object>();
							line.add(rs.getInt(2));
							line.add(rs.getBigDecimal(1));
							data.add(line);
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
				
				return data;
			}//	getCurrentCost
		
		
		
		protected int  updateinvoicePriceCostsElement(MAcctSchema as,MPPCostCollector cc, String trxName,
				int costElement_ID) {
			int T_costVariance_ID=0;
			/*
			String sql = (
					  " select T_costVariance_ID,currentcostprice+currentcostpricell,"
					  + " currentqty,m_costtype_id"
					+ " from T_costVariance"
					+ " where ad_client_id="+cc.getAD_Client_ID()
					+ " and ad_org_id = "+cc.getAD_Org_ID()
					+ " and c_acctschema_id ="+as.get_ID()
					+ " and m_costelement_id ="+costElement_ID
					+ " and m_costtype_id  = "+as.getM_CostType_ID()
					+ " and m_product_id  = "+cc.getM_Product_ID()
					+ " and m_attributesetinstance_id = "+cc.getM_AttributeSetInstance_ID()
					);
			*/
			String sql = (
					  " select "+
					  " T_costVariance_ID,currentcostprice+currentcostpricell,currentqty,m_costtype_id "+
					  " from "+
					  " T_costVariance "+
					  " where ad_org_id = "+cc.getAD_Org_ID()+
					  " and m_product_id  = "+cc.getM_Product_ID()+
					  " and m_attributesetinstance_id = "+cc.getM_AttributeSetInstance_ID()+
					  " and m_costtype_id  = "+as.getM_CostType_ID()+
					  " and c_acctschema_id ="+as.get_ID()+
					  " and m_costelement_id ="+costElement_ID);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						T_costVariance_ID=rs.getInt(1);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return T_costVariance_ID;
		}
		public BigDecimal  getUsageVariance(MPPCostCollector cc, String trxName) {
			BigDecimal totalAmt=Env.ZERO;
			/*
			String sql = (
					//sum(cd.amt)*-1 for if std issue qty 100 and actual issued 95 system set usage qty +5
					//and if actual issued 125 system set usage qty -25 thats why 
					  	" select COALESCE(sum(cd.amt)*-1,0) from  m_costdetail cd "+
						" join PP_Cost_Collector pc on (pc.PP_Cost_Collector_ID=cd.PP_Cost_Collector_ID)"+
						" where  PP_Order_ID="+cc.getPP_Order_ID()
						+ " and cd.amt!=0 and COSTCOLLECTORTYPE='120'"
					);
					*/
			/****************MV-0001************START****************
			 *  Create MFGMove Documents for KFG Standard Costing
			 *  @Date 05 Nov 2019
			 *  Sysnova @ Rifat 
			 *  Request From KFG consultant
			 */
			String sql = (
					" select COALESCE(sum(cd.amt)*-1,0) from m_costdetail cd "
					+" where cd.PP_Cost_Collector_ID in (select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
					+" and costcollectortype IN ('120','190','200')) " 
					+" and cd.amt!=0"
					);
			//Rifat end Create MFGMove Documents for KFG Standard Costing	

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						totalAmt=rs.getBigDecimal(1);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return totalAmt;
		}
		public BigDecimal  getEggUsageVariance(MPPCostCollector cc, String trxName,int m_costelement_id) {
			BigDecimal totalAmt=Env.ZERO;
			String sql = (
					" select COALESCE(sum(cd.amt)*-1,0) from m_costdetail cd "
					+" where cd.PP_Cost_Collector_ID in (select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
					+" and costcollectortype not IN ('120')) " 
					+" and cd.amt!=0 and cd.m_costelement_id ="+m_costelement_id
					);

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						totalAmt=rs.getBigDecimal(1);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return totalAmt;
		}
		public BigDecimal  getAmortization_Expense(MPPCostCollector cc, String trxName,int m_costelement_id) {
			BigDecimal totalAmt=Env.ZERO;
			String sql = (
					" select COALESCE(sum(cd.amt)*-1,0) from m_costdetail cd "
					+" where cd.PP_Cost_Collector_ID in (select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
					+" and costcollectortype not IN ('120')) " //120=Usege Variance
					+" and cd.amt!=0 and cd.m_costelement_id ="+m_costelement_id
					);

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						totalAmt=rs.getBigDecimal(1);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return totalAmt;
		}
		public BigDecimal  getUsageVarianceForNonBomItems(MPPCostCollector cc, String trxName) {
			BigDecimal totalAmt=Env.ZERO;
			/*
			String sql = (
					//sum(cd.amt)*-1 for if std issue qty 100 and actual issued 95 system set usage qty +5
					//and if actual issued 125 system set usage qty -25 thats why 
					  	" select COALESCE(sum(cd.amt)*-1,0) from  m_costdetail cd "+
						" join PP_Cost_Collector pc on (pc.PP_Cost_Collector_ID=cd.PP_Cost_Collector_ID)"+
						" where  PP_Order_ID="+cc.getPP_Order_ID()
						+ " and (pp_order_bomline_id is null or pp_order_bomline_id=0)"
						+ " and cd.amt!=0 and COSTCOLLECTORTYPE='110' and IsAddProduct='Y'"
					);
			*/
			String sql = (
					  	" select COALESCE(sum(cd.amt)*-1,0) from m_costdetail cd "
					   +" where cd.PP_Cost_Collector_ID in (select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
					   +" and (pp_order_bomline_id is null or pp_order_bomline_id=0) "
					   +" and costcollectortype = '110' and IsAddProduct='Y') "
					   +" and cd.amt!=0"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						totalAmt=rs.getBigDecimal(1);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
				int M_CostElement_ID=getUsageVariancID(cc, cc.get_TrxName(),"Factory Overhead Absorption");
				if(M_CostElement_ID>0){// subtract FOH form Usage variance
					sql = (
						  	" select COALESCE(sum(cd.amt),0) from m_costdetail cd "
						   +" where cd.PP_Cost_Collector_ID in (select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
						   +" and (pp_order_bomline_id is null or pp_order_bomline_id=0) "
						   +" and costcollectortype = '110' and IsAddProduct='Y' and movementqty<0) and m_costelement_id="+M_CostElement_ID 
						   +" and cd.amt!=0"
						);
					

					pstmt = null;
					rs = null;
					try
					{
						pstmt = DB.prepareStatement (sql, trxName);
						rs = pstmt.executeQuery ();
						while (rs.next ())
						{
							totalAmt=totalAmt.add(rs.getBigDecimal(1));
							
						}
					}
					catch (SQLException e)
					{
						throw new DBException(e, sql.toString());
					}
					finally
					{
						DB.close(rs, pstmt);
						rs = null; pstmt = null;
					}
			}
			return totalAmt;
		}
		
		public static int  getAmortizationProductID(MPPCostCollector cc, String trxName) {
			int M_Product_ID=0;
			String sql = (
					  " select M_Product_ID from T_M_Product_BOM"
					  + " where M_ProductBOM_ID="+cc.getM_Product_ID()
					  + " AND ad_client_id="+cc.getAD_Client_ID()
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						M_Product_ID=rs.getInt(1);;
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return M_Product_ID;
		}
		
		public static int  getUsageVariancID(MPPCostCollector cc, String trxName,String name) {
			int M_CostElement_ID=0;
			String sql = (
					  " select M_CostElement_ID from M_CostElement"
					+ " where isactive='Y' AND Name='"+name
					+ "' AND ad_client_id="+cc.getAD_Client_ID()
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						M_CostElement_ID=rs.getInt(1);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return M_CostElement_ID;
		}
		protected BigDecimal  getMaterialReceiptQty(MPPCostCollector cc, String trxName) {
			BigDecimal movementQty=Env.ZERO;
			String sql = (
					  " select movementQty from PP_Cost_Collector"
					  + " where  PP_Order_ID="+cc.getPP_Order_ID()
					  + " and COSTCOLLECTORTYPE='100'"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						movementQty=rs.getBigDecimal(1);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return movementQty;
		}
		public BigDecimal getProductActualCostPriceFOB(MPPCostCollector cc, MProduct product, MAcctSchema as, MCostElement element, String trxName)
		{
			CostDimension d = new CostDimension(product,
					as, as.getM_CostType_ID(),
					///0, //AD_Org_ID,//rifat blocked
					//0, //M_ASI_ID//rifat blocked
					cc.getAD_Org_ID(), //AD_Org_ID,
					product.getM_AttributeSetInstance_ID(),//rifat change for get cost from specific MO org, not * org
					element.getM_CostElement_ID());
			MCost cost = d.toQuery(MCost.class, trxName).firstOnly();
			if(cost == null)
			{	
				return Env.ZERO;
				//throw new AdempiereException("@NotFound@ @M_Cost_ID@ - "+as+", "+element); 
			}	
			BigDecimal price = cost.getCurrentCostPrice();
			return roundCost(price, as.getC_AcctSchema_ID());
		}
		//****end********SL-0001******end*********
	
		/****************MV-0001************START****************
		 *  Create MFGMove Documents for KFG Standard Costing
		 *  @Date 05 Nov 2019
		 *  Sysnova @ Rifat 
		 *  Request From KFG consultant
		 */
		public void createMaterialMove_Issue (MPPCostCollector ccuv)
		{
			// Apply only for material Usage Variance
			if (!ccuv.isCostCollectorType(MPPCostCollector.COSTCOLLECTORTYPE_MaterialMove_Issue))
			{
				throw new IllegalArgumentException("Cost Collector is not Material Move (Issue)");
			}
			//
			MPPOrder  order = new MPPOrder(ccuv.getCtx(), ccuv.getPP_Order_ID(), ccuv.get_TrxName());
			MProduct product;
			
			final BigDecimal qty;
			for(MAcctSchema as : getAcctSchema(ccuv))
			{
				String sql = "SELECT COALESCE(volume,0) FROM M_Product WHERE M_Product_ID="+ccuv.getM_Product_ID();
				BigDecimal isCostBird = DB.getSQLValueBD(ccuv.get_TrxName(), sql);
				if (isCostBird.signum()==1){ // FLF Bird And copture all cost
					ArrayList costDeatilsData=getcostDeatilsData(ccuv);
					for (int j = 0; j < costDeatilsData.size(); j++) 
					{
						Vector productLine = (Vector) costDeatilsData.get(j);
						int issueproduct = (Integer)(productLine.get(0));
						product = MProduct.get(ccuv.getCtx(), issueproduct);
						BigDecimal lineAmt=(BigDecimal) productLine.get(1);
						int element_ID = (Integer)(productLine.get(2));
						BigDecimal totalAmt=lineAmt.divide(ccuv.getQtyAvailable(), 12, BigDecimal.ROUND_HALF_UP).multiply(ccuv.getMovementQty());
						MCostElement el=new MCostElement(ccuv.getCtx(), element_ID, ccuv.get_TrxName());
						createVarianceCostDetail(ccuv,
								totalAmt.negate(), ccuv.getMovementQty(),
								null, // no original cost detail
								product,
								as,
								el);
					}
					ArrayList costDeatilsvarianceData =getCostVariancedetail(ccuv, ccuv.get_TrxName());
					for (int j = 0; j < costDeatilsvarianceData.size(); j++) 
					{
						Vector productLine = (Vector) costDeatilsvarianceData.get(j);
						int issueproduct = (Integer)(productLine.get(0));
						BigDecimal lineAmt=(BigDecimal) productLine.get(1);
						int M_CostElement_ID = (Integer)(productLine.get(2));
						BigDecimal currentcostprice=lineAmt.divide(ccuv.getQtyAvailable(), 12, BigDecimal.ROUND_HALF_UP).multiply(ccuv.getMovementQty());
						//MCostElement el=new MCostElement(ccuv.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
						String retValue="";
						MCostVariance mCostVariance=new MCostVariance (ccuv.getCtx() ,0, ccuv.get_TrxName());	
						retValue=mCostVariance.createCostVariancedetail (ccuv.getAD_Org_ID(),issueproduct,ccuv.getM_AttributeSetInstance_ID(),
								ccuv.get_ID(),M_CostElement_ID,currentcostprice,ccuv.getMovementQty(),"PP_Cost_Collector_ID",ccuv.get_TrxName(),"N","");
						if(retValue.compareTo("@OK@")!=0)
						{
							MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
							String m_processMsg = cl.getName()+" not Saved <br>"+retValue;
							throw new AdempiereException(m_processMsg);
							//return DocAction.STATUS_Invalid;
						}
					}
					
					//FOB
					
					int MasterBOMProduct_ID = getMasterBOMProduct(ccuv,ccuv.get_TrxName());
					product = MProduct.get(ccuv.getCtx(), MasterBOMProduct_ID);
					BigDecimal FOBCost=getFOBCost(ccuv, ccuv.get_TrxName(),MasterBOMProduct_ID);
					BigDecimal totalProductionDays=getweight(MasterBOMProduct_ID, ccuv.get_TrxName());
					if( FOBCost.signum()!=1){
						String m_processMsg = " Product Factory Overhead Absorption Not Found. Product: "+product.getName()
								+" <br>  AD_Org_ID="+ccuv.getAD_Org_ID();
						throw new AdempiereException(m_processMsg);
					}
					if( totalProductionDays.signum()!=1){
						String m_processMsg = " Product Total Production Days Not Found. Product: "+product.getName();
						throw new AdempiereException(m_processMsg);
					}
					//formula=moveqty*FOBCost/totalProductionDays*day
					BigDecimal PerUnitCost=FOBCost.multiply(ccuv.getMovementQty()).divide(totalProductionDays, 12, BigDecimal.ROUND_HALF_UP);
					BigDecimal MovementCost=PerUnitCost.multiply(ccuv.getDurationReal());
					int M_CostElement_ID=getUsageVariancID(ccuv, ccuv.get_TrxName(),"Factory Overhead Absorption");
					MCostElement element =new MCostElement (ccuv.getCtx() ,M_CostElement_ID, ccuv.get_TrxName());	
					createVarianceCostDetail(ccuv,
							MovementCost, ccuv.getMovementQty(),
							null, // no original cost detail
							product,
							as,
							element);
				
					
				}
				else
				{
					//all other Bird Like FLM,MLF,MFM, parent bird
					ArrayList costDeatilsData=getcostDeatilsDataForNonCostingBird(ccuv);
					for (int j = 0; j < costDeatilsData.size(); j++) 
					{
						Vector productLine = (Vector) costDeatilsData.get(j);
						int issueproduct = (Integer)(productLine.get(0));
						product = MProduct.get(ccuv.getCtx(), issueproduct);
						BigDecimal lineAmt=(BigDecimal) productLine.get(1);
						int element_ID = (Integer)(productLine.get(2));
						BigDecimal totalAmt=lineAmt.divide(ccuv.getQtyAvailable(), 12, BigDecimal.ROUND_HALF_UP).multiply(ccuv.getMovementQty());
						MCostElement el=new MCostElement(ccuv.getCtx(), element_ID, ccuv.get_TrxName());
						createVarianceCostDetail(ccuv,
								totalAmt.negate(), ccuv.getMovementQty(),
								null, // no original cost detail
								product,
								as,
								el);
					}
					ArrayList costDeatilsvarianceData =getCostVariancedetailFroNonCostingBird(ccuv, ccuv.get_TrxName());
					for (int j = 0; j < costDeatilsvarianceData.size(); j++) 
					{
						Vector productLine = (Vector) costDeatilsvarianceData.get(j);
						int issueproduct = (Integer)(productLine.get(0));
						BigDecimal lineAmt=(BigDecimal) productLine.get(1);
						int M_CostElement_ID = (Integer)(productLine.get(2));
						BigDecimal currentcostprice=lineAmt.divide(ccuv.getQtyAvailable(), 12, BigDecimal.ROUND_HALF_UP).multiply(ccuv.getMovementQty());
						//MCostElement el=new MCostElement(ccuv.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
						String retValue="";
						MCostVariance mCostVariance=new MCostVariance (ccuv.getCtx() ,0, ccuv.get_TrxName());	
						retValue=mCostVariance.createCostVariancedetail (ccuv.getAD_Org_ID(),issueproduct,ccuv.getM_AttributeSetInstance_ID(),
								ccuv.get_ID(),M_CostElement_ID,currentcostprice,ccuv.getMovementQty(),"PP_Cost_Collector_ID",ccuv.get_TrxName(),"N","");
						if(retValue.compareTo("@OK@")!=0)
						{
							MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
							String m_processMsg = cl.getName()+" not Saved <br>"+retValue;
							throw new AdempiereException(m_processMsg);
							//return DocAction.STATUS_Invalid;
						}
					}
				}
			
				/*
				BigDecimal Variance =getCostVariancedetail(ccuv, ccuv.get_TrxName());
				
				BigDecimal totalAmt=MoveFromCost.add(Variance);
				BigDecimal PerUnitCost=totalAmt.divide(ccuv.getQtyAvailable(), 12, BigDecimal.ROUND_HALF_UP);
				BigDecimal MovementCost=PerUnitCost.multiply(ccuv.getMovementQty());
				for (MCostElement element : getCostElements(ccuv.getCtx()))
				{
					final String costingMethod = product.getCostingMethod(as);
					MCostElement el=new MCostElement(ccuv.getCtx(), element.get_ID(), ccuv.get_TrxName());
					if(el.getName().compareTo("Material")==0){
						createVarianceCostDetail(ccuv,
								MovementCost.negate(), ccuv.getMovementQty().negate(),
								null, // no original cost detail
								product,
								as,
								element);
					}
					else{
						continue;
					}
				} // for ELements
				*/
			} // Account Schema 			
		}
		public void createMaterialMove_Receive (MPPCostCollector ccuv)
		{
			// Apply only for material Usage Variance
			if (!ccuv.isCostCollectorType(MPPCostCollector.COSTCOLLECTORTYPE_MaterialMove_Receive))
			{
				throw new IllegalArgumentException("Cost Collector is not Material Move (Receive)");
			}
			//
			MProduct product;
			final BigDecimal qty;
			for(MAcctSchema as : getAcctSchema(ccuv))
			{
				MPPCostCollector  costfrom = new MPPCostCollector(ccuv.getCtx(), ccuv.getPP_Cost_CollectorFrom_ID(), ccuv.get_TrxName());
				ArrayList costDeatilsData =getMoveTOCost(ccuv, ccuv.get_TrxName());
				for (int j = 0; j < costDeatilsData.size(); j++) 
				{
					Vector productLine = (Vector) costDeatilsData.get(j);
					int issueproduct = (Integer)(productLine.get(0));
					product = MProduct.get(ccuv.getCtx(), issueproduct);
					BigDecimal lineAmt=(BigDecimal) productLine.get(1);
					int element_ID = (Integer)(productLine.get(2));
					//BigDecimal totalAmt=lineAmt.divide(ccuv.getQtyAvailable(), 12, BigDecimal.ROUND_HALF_UP).multiply(ccuv.getMovementQty());
					MCostElement el=new MCostElement(ccuv.getCtx(), element_ID, ccuv.get_TrxName());
					createVarianceCostDetail(ccuv,
							lineAmt.negate(), ccuv.getMovementQty(),
							null, // no original cost detail
							product,
							as,
							el);
				}
				ArrayList costDeatilsvarianceData =getMoveTOT_CostVariancedetail(ccuv, ccuv.get_TrxName());
				for (int j = 0; j < costDeatilsvarianceData.size(); j++) 
				{
					Vector productLine = (Vector) costDeatilsvarianceData.get(j);
					int issueproduct = (Integer)(productLine.get(0));
					BigDecimal currentcostprice=(BigDecimal) productLine.get(1);
					int M_CostElement_ID = (Integer)(productLine.get(2));
					//BigDecimal currentcostprice=lineAmt.divide(ccuv.getQtyAvailable(), 12, BigDecimal.ROUND_HALF_UP).multiply(ccuv.getMovementQty());
					//MCostElement el=new MCostElement(ccuv.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
					String retValue="";
					MCostVariance mCostVariance=new MCostVariance (ccuv.getCtx() ,0, ccuv.get_TrxName());	
					retValue=mCostVariance.createCostVariancedetail (ccuv.getAD_Org_ID(),issueproduct,ccuv.getM_AttributeSetInstance_ID(),
							ccuv.get_ID(),M_CostElement_ID,currentcostprice.negate(),ccuv.getMovementQty(),"PP_Cost_Collector_ID",ccuv.get_TrxName(),"N","");
					if(retValue.compareTo("@OK@")!=0)
					{
						MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, ccuv.get_TrxName());
						String m_processMsg = cl.getName()+" not Saved <br>"+retValue;
						throw new AdempiereException(m_processMsg);
						//return DocAction.STATUS_Invalid;
					}
				}
				/*
				MPPCostCollector  costfrom = new MPPCostCollector(ccuv.getCtx(), ccuv.getPP_Cost_CollectorFrom_ID(), ccuv.get_TrxName());
				MPPOrder  order = new MPPOrder(ccuv.getCtx(), costfrom.getPP_Order_ID(), ccuv.get_TrxName());
				MPPOrder  ToOrder = new MPPOrder(ccuv.getCtx(), ccuv.getPP_Order_ID(), ccuv.get_TrxName());
				BigDecimal IntercompanyPercent=setIntercompanyTrx(order,ToOrder);
				if(IntercompanyPercent.signum()==1){
					totalAmt=totalAmt.add(totalAmt.multiply(IntercompanyPercent.divide(Env.ONEHUNDRED, 10, BigDecimal.ROUND_HALF_UP)));
				}
				product = MProduct.get(ccuv.getCtx(), ccuv.getM_Product_ID());
				for (MCostElement element : getCostElements(ccuv.getCtx()))
				{
					final String costingMethod = product.getCostingMethod(as);
					MCostElement el=new MCostElement(ccuv.getCtx(), element.get_ID(), ccuv.get_TrxName());
					if(el.getName().compareTo("Material")==0){
						createVarianceCostDetail(ccuv,
								totalAmt, ccuv.getMovementQty().negate(),
								null, // no original cost detail
								product,
								as,
								element);
					}
					else{
						continue;
					}
				} // for ELements	
				*/
			} // Account Schema 			
		}
		//Rifat Create MFGMove Documents for KFG Standard Costing
		
		/****************MV-0001************START****************
		 *  Create Daily Factory Overhead for for KFG Standard Costing
		 *  @Date 05 Nov 2019
		 *  Sysnova @ Rifat 
		 *  Request From KFG consultant
		 
		public void createDailyFOB (MPPCostCollector ccuv)
		{
			// Apply only for material Usage Variance
			if (!ccuv.isCostCollectorType(MPPCostCollector.COSTCOLLECTORTYPE_FOB))
			{
				throw new IllegalArgumentException("Cost Collector is not Daily Factory Overhead");
			}
			//
			MProduct product;
			final BigDecimal qty;
			for(MAcctSchema as : getAcctSchema(ccuv))
			{
				product = MProduct.get(ccuv.getCtx(), ccuv.getM_Product_ID());
				BigDecimal DailyFOBCost=getDailtFOBCost(ccuv, ccuv.get_TrxName());
				BigDecimal totalProductionDays=getweight(ccuv, ccuv.get_TrxName());
				if( DailyFOBCost.signum()!=1 && totalProductionDays.signum()!=1){
					continue;
				}
				BigDecimal PerUnitCost=DailyFOBCost.divide(totalProductionDays, 12, BigDecimal.ROUND_HALF_UP);
				BigDecimal MovementCost=PerUnitCost.multiply(ccuv.getMovementQty());
				int M_CostElement_ID=getUsageVariancID(ccuv, ccuv.get_TrxName(),"Factory Overhead Absorption");
				for (MCostElement element : getCostElements(ccuv.getCtx()))
				{
					if(M_CostElement_ID==element.get_ID()){
						createVarianceCostDetail(ccuv,
								MovementCost, ccuv.getMovementQty(),
								null, // no original cost detail
								product,
								as,
								element);
					}
				} // for ELements	
			} // Account Schema 			
		}
		*/
		public static BigDecimal  getFOBCost(MPPCostCollector cc, String trxName,int MasterBOMProduct_ID) {
			BigDecimal cost=Env.ZERO;
			String sql = (
					" Select (currentcostprice+currentcostpricell) from M_Cost"
					+ " where AD_Org_ID="+cc.getAD_Org_ID()
					+ " and M_Product_ID="+MasterBOMProduct_ID
					+ "  and M_CostElement_ID= ( select M_CostElement_ID from M_CostElement where Name='Factory Overhead Absorption' and"
					+ " ad_client_Id="+cc.getAD_Client_ID()
					+ ")"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					if (rs.next ())
					{
						cost=rs.getBigDecimal(1);
							
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return cost;
		}
		public BigDecimal  getweight(int MasterBOMProduct_ID, String trxName) {
			BigDecimal weight=Env.ZERO;
			String sql = ("Select weight from M_Product where M_Product_ID="+MasterBOMProduct_ID);
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					if (rs.next ())
					{
						weight=rs.getBigDecimal(1);
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return weight;
		}
		//Rifat End Create Daily Factory Overhead for for KFG Standard Costing
		public ArrayList  getcostDeatilsData(MPPCostCollector cc) {
			
			MProduct product = MProduct.get(cc.getCtx(), cc.getM_Product_ID());
			GrowingRules gR=new GrowingRules();
			ArrayList supportData =gR.getAllBird_ID(product, cc.get_TrxName());
			ArrayList data=new ArrayList();
			BigDecimal totalAmt=Env.ZERO;
			String sql = (
					" Select m_product_id,COALESCE(sum(cd.amt),0),m_costelement_id from m_costdetail cd"
					+ "  WHERE AD_Org_ID="+cc.getAD_Org_ID()
					+ " AND cd.PP_Cost_Collector_ID in "
					+ "( select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
					+ ")"
					+ " and cd.amt!=0 and m_product_id not in (0");
			if(supportData.size()>0){
				for (int k = 0; k < supportData.size(); k++) {
					Vector productLine = (Vector) supportData.get(k);
					int mprodut_id = Integer.valueOf(productLine.get(0) + "").intValue();
					if(mprodut_id!=cc.getM_Product_ID()){
						sql=sql+( " , "+mprodut_id);
					}
				}
			}
					sql=
						sql+( ")"
					+ " group by m_product_id,m_costelement_id order by m_product_id,m_costelement_id"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, cc.get_TrxName());
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						Vector<Object> line = new Vector<Object>();
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						line.add(rs.getInt(3));
						data.add(line);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return data;
		}
		public ArrayList  getcostDeatilsDataForNonCostingBird(MPPCostCollector cc) {
			
			MProduct product = MProduct.get(cc.getCtx(), cc.getM_Product_ID());
			GrowingRules gR=new GrowingRules();
			ArrayList supportData =gR.getAllBird_ID(product, cc.get_TrxName());
			ArrayList data=new ArrayList();
			BigDecimal totalAmt=Env.ZERO;
			String sql = (
					" Select m_product_id,COALESCE(sum(cd.amt),0),m_costelement_id from m_costdetail cd"
					+ "  WHERE AD_Org_ID="+cc.getAD_Org_ID()
					+ " AND cd.PP_Cost_Collector_ID in "
					+ "( select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
					+ ")"
					+ " and cd.amt!=0 and m_product_id in ("+cc.getM_Product_ID()
					+ ") group by m_product_id,m_costelement_id order by m_product_id,m_costelement_id"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, cc.get_TrxName());
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						Vector<Object> line = new Vector<Object>();
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						line.add(rs.getInt(3));
						data.add(line);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return data;
		}
		public ArrayList getCostVariancedetailForNonCostingBird(MPPCostCollector cc, String trxName) {
			
			MProduct product = MProduct.get(cc.getCtx(), cc.getM_Product_ID());
			GrowingRules gR=new GrowingRules();
			ArrayList supportData =gR.getAllBird_ID(product, cc.get_TrxName());
			ArrayList data=new ArrayList();
			BigDecimal totalAmt=Env.ZERO;
			String sql = (
					" Select m_product_id,coalesce(SUM(Amt*abs(qty)),0),m_costelement_id FROM T_CostVariancedetail cd "
							+ "  WHERE AD_Org_ID="+cc.getAD_Org_ID()
							+ " AND cd.PP_Cost_Collector_ID in "
							+ "( select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
							+ ")"
							+ " and cd.amt!=0 and m_product_id in ("+cc.getM_Product_ID()
							+ ") group by m_product_id order by m_product_id,m_costelement_id"
							);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, cc.get_TrxName());
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						Vector<Object> line = new Vector<Object>();
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						line.add(rs.getInt(3));
						data.add(line);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return data;
		}
		public ArrayList  getMoveTOCost(MPPCostCollector cc, String trxName) {
			ArrayList data=new ArrayList();
			String sql = (
					" select m_product_id,COALESCE(sum(cd.amt),0),m_costelement_id  from m_costdetail cd "
					+" WHERE AD_Client_ID="+cc.getAD_Client_ID()
					+ " AND cd.PP_Cost_Collector_ID ="+cc.getPP_Cost_CollectorFrom_ID()
					+" and cd.amt!=0"
					+ " Group By m_product_id,m_costelement_id"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						Vector<Object> line = new Vector<Object>();
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						line.add(rs.getInt(3));
						data.add(line);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return data;
		}
		public ArrayList  getMoveTOT_CostVariancedetail(MPPCostCollector cc, String trxName) {
			ArrayList data=new ArrayList();
			String sql = (
					" select m_product_id,COALESCE(sum(cd.amt),0),m_costelement_id  from T_CostVariancedetail cd "
					+" WHERE AD_Client_ID="+cc.getAD_Client_ID()
					+ " AND cd.PP_Cost_Collector_ID ="+cc.getPP_Cost_CollectorFrom_ID()
					+" and cd.amt!=0"
					+ " Group By m_product_id,m_costelement_id"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						Vector<Object> line = new Vector<Object>();
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						line.add(rs.getInt(3));
						data.add(line);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return data;
		}
		
		public int  getMasterBOMProduct(MPPCostCollector cc, String trxName) {
			int m_M_Product_ID=0;
			String sql = (
					" Select m_product_id from PP_Product_BOM b where b.isActive='Y' AND b.PP_Product_BOM_ID= "
					+ "(Select PP_Product_BOM_ID from PP_Product_BOMLine bl where bl.isActive='Y' AND bl.m_product_id="+cc.getM_Product_ID()
					+ ")"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, trxName);
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						m_M_Product_ID=rs.getInt(1);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return m_M_Product_ID;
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
		public ArrayList getCostVariancedetail(MPPCostCollector cc, String trxName) {
			
			MProduct product = MProduct.get(cc.getCtx(), cc.getM_Product_ID());
			GrowingRules gR=new GrowingRules();
			ArrayList supportData =gR.getAllBird_ID(product, cc.get_TrxName());
			ArrayList data=new ArrayList();
			BigDecimal totalAmt=Env.ZERO;
			String sql = (
					" Select m_product_id,coalesce(SUM(Amt*abs(qty)),0),m_costelement_id FROM T_CostVariancedetail cd "
					+ "  WHERE AD_Org_ID="+cc.getAD_Org_ID()
					+ " AND cd.PP_Cost_Collector_ID in "
					+ "( select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
					+ ")"
					+ " and cd.amt!=0 and m_product_id not in (0");
			if(supportData.size()>0){
				for (int k = 0; k < supportData.size(); k++) {
					Vector productLine = (Vector) supportData.get(k);
					int mprodut_id = Integer.valueOf(productLine.get(0) + "").intValue();
					if(mprodut_id!=cc.getM_Product_ID()){
						sql=sql+( ",  "+mprodut_id);
					}
				}
			}
					sql=
						sql+( ")"
					+ " group by m_product_id,m_costelement_id"
					+ " order by m_product_id,m_costelement_id"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, cc.get_TrxName());
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						Vector<Object> line = new Vector<Object>();
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						line.add(rs.getInt(3));
						data.add(line);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return data;
		}
		public ArrayList getCostVariancedetailFroNonCostingBird(MPPCostCollector cc, String trxName) {
			
			MProduct product = MProduct.get(cc.getCtx(), cc.getM_Product_ID());
			GrowingRules gR=new GrowingRules();
			ArrayList supportData =gR.getAllBird_ID(product, cc.get_TrxName());
			ArrayList data=new ArrayList();
			BigDecimal totalAmt=Env.ZERO;
			String sql = (
					" Select m_product_id,coalesce(SUM(Amt*abs(qty)),0),m_costelement_id from T_CostVariancedetail cd"
					+ "  WHERE AD_Org_ID="+cc.getAD_Org_ID()
					+ " AND cd.PP_Cost_Collector_ID in "
					+ "( select PP_Cost_Collector_ID from PP_Cost_Collector where PP_Order_ID="+cc.getPP_Order_ID()
					+ ")"
					+ " and cd.amt!=0 and m_product_id in ("+cc.getM_Product_ID()
					+ ") group by m_product_id,m_costelement_id order by m_product_id,m_costelement_id"
					);
				

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, cc.get_TrxName());
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						Vector<Object> line = new Vector<Object>();
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						line.add(rs.getInt(3));
						data.add(line);
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			return data;
		}
		
		public static BigDecimal setIntercompanyTrx(MPPOrder order,MPPOrder ToOrder,MPPCostCollector ccFrom){
			int IsIntercompany=1;
			String sql = " select find_interintra("+order.getAD_Org_ID()
					+ ", "+ToOrder.getAD_Org_ID()
					+ ") ";
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement (sql, order.get_TrxName());
					rs = pstmt.executeQuery ();
					if (rs.next ())
					{
						IsIntercompany=rs.getInt(1);//0=Intercompany
						
					}
				}
				catch (SQLException e)
				{
					throw new DBException(e, sql.toString());
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
				if(IsIntercompany==1){ //Intercompany=0 here wring for test
					sql = " SELECT coalesce(ProfitMargin,0) FROM T_SalesProfitDetails "
							+ " WHERE AD_Client_ID="+order.getAD_Client_ID()
							+ " AND M_Product_ID="+ccFrom.getM_Product_ID()
							+ " AND AD_OrgFrom_ID="+order.getAD_Org_ID()
							+ " AND AD_ToOrg_ID="+ToOrder.getAD_Org_ID();
					BigDecimal ProfitAmt = DB.getSQLValueBD(order.get_TrxName(), sql);
					if (ProfitAmt==null || ProfitAmt.signum()!=1)
						throw new AdempiereException("Intercompany Movement(Sales) Not Allowed."
								+ "<br>Sales Profit Margin  Not Declared For AD_OrgFrom_ID="+order.getAD_Org_ID()+" And AD_ToOrg_ID="+ToOrder.getAD_Org_ID());
					return ProfitAmt;
				}
				else
				{
					return Env.ZERO;
				}
		}
		
		//Rifat end Create MFGMove Documents for KFG Standard Costing
		/**
		 * 
		 * @param cc
		 * @param product
		 * @param as
		 * @param element
		 * @return
		 */
		
		public BigDecimal getResourceActualCostRate(int cc, int S_Resource_ID, CostDimension d, String trxName)
		{
			if (S_Resource_ID <= 0)
				return Env.ZERO;
			final MProduct resourceProduct = MProduct.forS_Resource_ID(Env.getCtx(), S_Resource_ID, null);
			return getProductActualCostPrice(
					cc,
					resourceProduct,
					MAcctSchema.get(Env.getCtx(), d.getC_AcctSchema_ID()),
					MCostElement.get(Env.getCtx(), d.getM_CostElement_ID()),
					trxName
			);
		}
		
		public BigDecimal getProductActualCostPrice(int cc, MProduct product, MAcctSchema as, MCostElement element, String trxName)
		{
			CostDimension d = new CostDimension(product,
					as, as.getM_CostType_ID(),
					///0, //AD_Org_ID,//rifat blocked
					//0, //M_ASI_ID//rifat blocked
					cc, //AD_Org_ID,
					product.getM_AttributeSetInstance_ID(),//rifat change for get cost from specific MO org, not * org
					element.getM_CostElement_ID());
			MCost cost = d.toQuery(MCost.class, trxName).firstOnly();
			if(cost == null)
			{	
				return Env.ZERO;
				//throw new AdempiereException("@NotFound@ @M_Cost_ID@ - "+as+", "+element); 
			}	
			BigDecimal price = cost.getCurrentCostPrice().add(cost.getCurrentCostPriceLL());
			return roundCost(price, as.getC_AcctSchema_ID());
		}

	
	//end Ayesha@09/08/2020 for std cost

}
