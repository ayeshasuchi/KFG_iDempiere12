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
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *                 Teo Sarca, www.arhipac.ro                                  *
 *****************************************************************************/

package org.libero.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.model.engines.CostDimension;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCost;
import org.compiere.model.MCostElement;
import org.compiere.model.MCostType;
import org.compiere.model.MProduct;
import org.compiere.model.MWarehouse;
import org.compiere.model.Query;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.eevolution.model.MPPProductPlanning;
import org.libero.model.MPPMRP;

/**
 * Roll-UP Bill of Material 
 *	
 * @author victor.perez@e-evolution.com, e-Evolution, S.C.
 * @version $Id: RollupBillOfMaterial.java,v 1.1 2004/06/22 05:24:03 vpj-cd Exp $
 * 
 * @author Teo Sarca, www.arhipac.ro
 */
//Start Ayesha@10/08/2020 for std cost
/****************
 * SL-0001**************************** Change Shipment/Receipt Documents for
 * Kazi food Standard Costing
 * 
 * @Date 09 JuL 2017 Rifat Reason: Add Cost element Std value during
 *       ISSUE/RECIEVE posing Request From KFI consultant
 */
//end Ayesha@10/08/2020 for std cost
public class RollupBillOfMaterial extends SvrProcess {
	/* Organization */
	private int p_AD_Org_ID = 0;
	/* Account Schema */
	private int p_C_AcctSchema_ID = 0;
	/* Cost Type */
	private int p_M_CostType_ID = 0;
	/* Costing Method */
	private String p_ConstingMethod = MCostElement.COSTINGMETHOD_StandardCosting;
	/* Product */
	private int p_M_Product_ID = 0;
	/* Product Category */
	private int p_M_Product_Category_ID = 0;
	/* Product Type */
	private String p_ProductType = null;
	private int p_S_Resource_ID;
	private int p_M_Warehouse_ID;

	// Ayesha growing Std cost
	String value = "";
	private HashMap<String, BigDecimal> ProductList = new HashMap<String, BigDecimal>();
	// End Ayesha

	/**
	 * Prepare - e.g., get Parameters.
	 */
	protected void prepare() {
		for (ProcessInfoParameter para : getParameter()) {
			String name = para.getParameterName();

			if (para.getParameter() == null)
				;
			else if (name.equals(MCostElement.COLUMNNAME_AD_Org_ID))
				p_AD_Org_ID = para.getParameterAsInt();
			else if (name.equals(MAcctSchema.COLUMNNAME_C_AcctSchema_ID))
				p_C_AcctSchema_ID = para.getParameterAsInt();
			else if (name.equals(MCostType.COLUMNNAME_M_CostType_ID))
				p_M_CostType_ID = para.getParameterAsInt();
			else if (name.equals(MCostElement.COLUMNNAME_CostingMethod))
				p_ConstingMethod = (String) para.getParameter();
			else if (name.equals(MProduct.COLUMNNAME_M_Product_ID))
				p_M_Product_ID = para.getParameterAsInt();
			else if (name.equals(MProduct.COLUMNNAME_M_Product_Category_ID))
				p_M_Product_Category_ID = para.getParameterAsInt();
			else if (name.equals(MProduct.COLUMNNAME_ProductType))
				p_ProductType = para.getParameter() == null ? null : para.getParameter().toString();
			else if (name.equals(MProduct.COLUMNNAME_S_Resource_ID))
				p_S_Resource_ID = para.getParameter() == null ? null : para.getParameterAsInt();
			else if (name.equals(MWarehouse.COLUMNNAME_M_Warehouse_ID))
				p_M_Warehouse_ID = para.getParameter() == null ? null : para.getParameterAsInt();
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
	} // prepare

	/**
	 * Generate Calculate Cost
	 * 
	 * @return info
	 * @throws Exception
	 */
	protected String doIt() throws Exception {
		// start Ayesha@10/08/2020 for std cost
		// resetCostsLLForLLC0();
		/**
		 * Rifat Block code
		 * 
		 * @Requsted By Shohorab Vai No need to remove cost
		 */
		// resetCostsLLForLLC0();
		// Rifat End
		// end Ayesha@10/08/2020 for std cost
		//
		int maxLowLevel = MPPMRP.getMaxLowLevel(getCtx(), get_TrxName());
		// Cost Roll-up for all levels
		for (int lowLevel = maxLowLevel; lowLevel >= 0; lowLevel--) {
			for (MProduct product : getProducts(lowLevel)) {
				MPPProductPlanning pp = MPPProductPlanning.find(getCtx(), p_AD_Org_ID, p_M_Warehouse_ID, // M_Warehouse_ID
						p_S_Resource_ID, // S_Resource_ID
						product.getM_Product_ID(), get_TrxName());

				int PP_Product_BOM_ID = 0;
				if (pp != null) {
					PP_Product_BOM_ID = pp.getPP_Product_BOM_ID();
				} else {
					createNotice(product, "@NotFound@ @PP_Product_Planning_ID@");
				}
				if (PP_Product_BOM_ID <= 0) {
					PP_Product_BOM_ID = MPPProductBOM.getBOMSearchKey(product);
				}
				MPPProductBOM bom = MPPProductBOM.get(getCtx(), PP_Product_BOM_ID);
				if (bom == null) {
					createNotice(product, "@NotFound@ @PP_Product_BOM_ID@");
				}
				rollup(product, bom);
			} // for each Products
		} // for each LLC
		return "@OK@";
	}

	protected void rollup(MProduct product, MPPProductBOM bom) {
		for (MCostElement element : getCostElements()) {
			for (MCost cost : getCosts(product, element.get_ID())) {
				log.info("Calculate Lower Cost for: " + bom);
				// Start Ayesha@10/08/2020 for std cost
				/*
				 * BigDecimal price = getCurrentCostPriceLL(bom, element);
				 * log.info(element.getName() + " Cost Low Level:" + price);
				 * cost.setCurrentCostPriceLL(price); updateCoProductCosts(bom, cost);
				 */
				/****** KFG_SC-001 *********/
				String parentCategory = getCategory(product);
				/*
				 * if(parentCategory.equals("Bird")){ ProductList.clear(); int m_product_id= 0;
				 * value = product.getValue().substring(0, product.getValue().length()-3);
				 * 
				 * BigDecimal price = getCurrentCostPriceLL2(bom, element,value);
				 * log.info(element.getName() + " Cost Low Level:" + price);
				 * cost.setCurrentCostPriceLL(price.setScale(10, BigDecimal.ROUND_HALF_EVEN));
				 * //System.out.println(element.getName()+"----- "+product.getValue()+"-"+
				 * product.getName()+"  "+(cost.getCurrentCostPrice().add(cost.
				 * getCurrentCostPriceLL())).multiply(new BigDecimal("5732")));
				 * UpdateFinishedProduct_Bird(bom, cost,element,value);) } else
				 */
				if (parentCategory.equals("Egg") || parentCategory.equals("Bird")|| parentCategory.equals("Fish Parent")) {
					// if(element.getName().compareTo("Material")==0 ||
					// element.getName().compareTo("Factory Overhead Absorption")==0)
					if (element.getName().compareTo("Material") == 0
							|| element.getCostElementType().equals(MCostElement.COSTELEMENTTYPE_OutsideProcessing)) {
						BigDecimal price = getCurrentCostPriceLLForEgg(bom, element);
						log.info(element.getName() + " Cost Low Level:" + price);
						cost.setCurrentCostPriceLL(price);
					} else {
						cost.setCurrentCostPriceLL(Env.ZERO);
					}
				} else if (parentCategory.equals("DOC") || parentCategory.equals("Fish Commercial")|| parentCategory.equals("Fish Parent Growing")) {
					if (element.getName().compareTo("Material") == 0) {
						BigDecimal price = getCurrentCostPriceLLForParentBird(bom, element);
						log.info(element.getName() + " Cost Low Level:" + price);
						cost.setCurrentCostPriceLL(price);
					} else {
						cost.setCurrentCostPriceLL(Env.ZERO);
					}
				} else {
					BigDecimal price = getCurrentCostPriceLL(bom, element);
					log.info(element.getName() + " Cost Low Level:" + price);
					cost.setCurrentCostPriceLL(price);
					// System.out.println(element.getName()+"-----
					// "+product.getValue()+"-"+product.getName()+"
					// "+(cost.getCurrentCostPrice().add(cost.getCurrentCostPriceLL())).multiply(new
					// BigDecimal("5732")));
					updateCoProductCosts(bom, cost);// added by ayesha /******KFG_SC-001*********/
				}
				/****** KFG_SC-001 *********/

				// end Ayesha@10/08/2020 for std cost
				cost.saveEx();
			} // for each Costs
		} // for Elements
	}
	// Start Ayesha@10/08/2020 for std cost

	/****************
	 * KFG_SC-001************START**************** Calculate costs for co-products
	 * and Produced
	 * 
	 * @Date 06 Feb 2020 Sysnova @ Ayesha Request From ----(rifat bro)
	 */
	private void UpdateFinishedProduct_Bird(MPPProductBOM bom, MCost baseCost, MCostElement element, String value) {
		// Skip if not BOM found
		if (bom == null)
			return;

		BigDecimal costPriceTotal = Env.ZERO;
		BigDecimal SumOfCoProductCost = Env.ZERO;

		for (MPPProductBOMLine bomline : bom.getLines()) {
			if (bomline.isCoProduct())// catg.equals("Bird") ==false
			{
				continue;
			}

			MProduct component = MProduct.get(getCtx(), bomline.getM_Product_ID());
			String catg = getCategory(component);

			if ((component.getValue().substring(0, component.getValue().length() - 3).equals(value) == false)
					&& catg.equals("Bird") == true) {
				String coProduct = component.getValue().substring(0, component.getValue().length() - 3) + "999";
				for (MCost cost : getCosts(component, element.get_ID())) {
					BigDecimal qty = bomline.getQty(false);

					if (bomline.isByProduct()) {
						cost.setCurrentCostPriceLL(Env.ZERO);
					}
					BigDecimal costPrice = cost.getCurrentCostPrice().add(cost.getCurrentCostPriceLL());
					// ****Added********SL-0001******Added*********
					MAcctSchema as = MAcctSchema.get(getCtx(), p_C_AcctSchema_ID);
					final String costingMethod = component.getCostingMethod(as);
					MCostElement el = new MCostElement(getCtx(), element.get_ID(), get_TrxName());
					if (el.getName().compareTo("Material") == 0) {
						BigDecimal otherCost = getCurrentCost(component, 0, as, p_AD_Org_ID, as.getM_CostType_ID(),
								costingMethod, qty, 0, true, get_TrxName());
						costPrice = costPrice.add(otherCost);
					}
					// ****end********SL-0001******end*********
					BigDecimal componentCost = costPrice.multiply(qty);
					if (ProductList.containsKey(coProduct)) {
						BigDecimal CoQty = (BigDecimal) ProductList.get(coProduct);
						SumOfCoProductCost = SumOfCoProductCost.add(componentCost.multiply(CoQty));
						System.out
								.println(element.getName() + "----- " + component.getValue() + "-" + component.getName()
										+ "  " + (componentCost.multiply(CoQty)).multiply(new BigDecimal("5732")));

					}
				} // for each cost

			}
		}

		if (SumOfCoProductCost.signum() != 0) {
			baseCost.setCurrentCostPriceLL(
					baseCost.getCurrentCostPriceLL().add(SumOfCoProductCost.setScale(10, BigDecimal.ROUND_HALF_EVEN)));
		}
	}

	// end Ayesha Calculate costs for co-products and Produced
	private BigDecimal getCost(MProduct Product, int AD_Org_ID) {

		BigDecimal costPrice = Env.ZERO;

		String sql = " select COALESCE(sum(cost.CurrentCostPrice),0), COALESCE(sum(cost.CurrentCostPriceLL) ,0) "
				+ "	 from m_cost cost " + "	 join m_costelement el on( cost.m_costelement_id= el.m_costelement_id) "
				+ "	 where  el.isActive='Y' " + "	 and cost.m_product_id= " + Product.getM_Product_ID()
				+ "	 and cost.ad_org_id= " + AD_Org_ID + "	 and cost.m_costelement_id != 1000001 ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				costPrice = rs.getBigDecimal(1).add(rs.getBigDecimal(2));
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return costPrice;
	}

	private String getCategory(MProduct product) {

		String name = "";

		String sql = "select name from M_Product_Category " + "	where "
				+ "	M_Product_Category_ID  = (select M_Product_Category_parent_id " + "	from M_Product_Category where "
				+ "	 M_Product_Category_ID=" + product.getM_Product_Category_ID() + ")";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				name = rs.getString(1);// change
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return name;
	}

	/****************
	 * KFG_SC-001************START**************** Update costs for co-products and
	 * Produced
	 * 
	 * @Date 09 Dec 2019 Sysnova @ Ayesha Request From ----(rifat bro)
	 */
	private void updateCoProductCosts_new(MPPProductBOM bom, MCost baseCost) {
		// Skip if not BOM found
		if (bom == null)
			return;

		BigDecimal costPriceTotal = Env.ZERO;
		BigDecimal SumOfCoProductCost = Env.ZERO;
		BigDecimal hundred = new BigDecimal(100);

		for (MPPProductBOMLine bomline : bom.getLines()) {
			BigDecimal costPrice = Env.ZERO;
			if (!bomline.isCoProduct()) {
				continue;
			}

			/***************** check co-product qnty ************/
			BigDecimal Co_productQty = bomline.getQty();
			if ((Co_productQty.abs()).compareTo(Env.ZERO) == 0)
				return;

			/***************** check co-product allocation percent ************/
			if (((bomline.getCostAllocationPerc()).multiply(hundred)).compareTo(hundred) >= 0) // co-product's price
																								// allocation !=100
			{
				return;
			} else if ((bomline.getCostAllocationPerc().compareTo(Env.ZERO) == 0)
					&& ((Co_productQty.abs()).compareTo(Env.ZERO) == 1)) {
				costPrice = CostAllocationPercentIsZero(bomline.getM_Product_ID(), baseCost.getAD_Org_ID(),
						baseCost.getAD_Client_ID());
				SumOfCoProductCost = SumOfCoProductCost.add(costPrice.multiply(Co_productQty.abs()));
			} else if ((bomline.getCostAllocationPerc().compareTo(Env.ZERO) == 1)
					&& ((Co_productQty.abs()).compareTo(Env.ZERO) == 1)) {
				costPrice = baseCost.getCurrentCostPriceLL().multiply(bomline.getCostAllocationPerc(true));
				SumOfCoProductCost = SumOfCoProductCost.add(costPrice.multiply(Co_productQty.abs()));
			}

			/**************** update co-product price **************/
			// Get/Create Cost
			MCost cost = MCost.get(baseCost.getCtx(), baseCost.getAD_Client_ID(), baseCost.getAD_Org_ID(),
					bomline.getM_Product_ID(), baseCost.getM_CostType_ID(), baseCost.getC_AcctSchema_ID(),
					baseCost.getM_CostElement_ID(), 0, // ASI
					baseCost.get_TrxName());
			if (cost == null) {
				cost = new MCost(baseCost.getCtx(), 0, baseCost.get_TrxName());
				// cost.setAD_Client_ID(baseCost.getAD_Client_ID());
				cost.setAD_Org_ID(baseCost.getAD_Org_ID());
				cost.setM_Product_ID(bomline.getM_Product_ID());
				cost.setM_CostType_ID(baseCost.getM_CostType_ID());
				cost.setC_AcctSchema_ID(baseCost.getC_AcctSchema_ID());
				cost.setM_CostElement_ID(baseCost.getM_CostElement_ID());
				cost.setM_AttributeSetInstance_ID(0);
			}
			cost.setCurrentCostPriceLL(costPrice);
			cost.saveEx();
		}
		// Update Base Cost:
		if (SumOfCoProductCost.signum() != 0) {
			baseCost.setCurrentCostPriceLL(baseCost.getCurrentCostPriceLL().subtract(SumOfCoProductCost));
		}
	}
	// Ayesha end Update costs for co-products and Produced product

	/****************
	 * KFG_SC-001************START**************** Get cost of co_product when
	 * costAllocation is zero
	 * 
	 * @Date 09 Dec 2019 Sysnova @ Ayesha Request From ----(rifat bro)
	 */
	private BigDecimal CostAllocationPercentIsZero(int m_product_id, int org_id, int client_id) {
		BigDecimal cost = Env.ZERO;

		String sql = "	select sum(currentcostprice+currentcostpricell) as sum " + " from m_cost cost "
				+ " join m_costelement element on(cost.m_costelement_id= element.m_costelement_id)	"
				+ " where cost.m_product_id=" + m_product_id + " and cost.ad_org_id= " + org_id
				+ " and cost.ad_client_id= " + client_id + " and element.isActive='Y' "
				+ " group by cost.m_product_id ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1).setScale(10);// change
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}

	private BigDecimal getCurrentCostPriceLLForParentBird(MPPProductBOM bom, MCostElement element) {
		log.info("Element: " + element);
		BigDecimal costPriceLL = Env.ZERO;
		if (bom == null)
			return costPriceLL;

		for (MPPProductBOMLine bomline : bom.getLines()) {
			MProduct component = MProduct.get(getCtx(), bomline.getM_Product_ID());
			// get the rate for this resource
			for (MCost cost : getCosts(component, element.get_ID())) {
				// BigDecimal qty = bomline.getQty(true);
				BigDecimal qty = bomline.getQty(false);

				// ByProducts
				if (bomline.isByProduct()) {
					cost.setCurrentCostPriceLL(Env.ZERO);
				}

				BigDecimal costPrice = cost.getCurrentCostPrice().add(cost.getCurrentCostPriceLL());
				// ****Added********SL-0001******Added*********
				MAcctSchema as = MAcctSchema.get(getCtx(), p_C_AcctSchema_ID);
				final String costingMethod = component.getCostingMethod(as);
				// MCostElement el=new MCostElement(getCtx(), element.get_ID(), get_TrxName());
				if (element.getName().compareTo("Material") == 0 && !bomline.isCoProduct()) {
					BigDecimal otherCost = getCurrentCostAllCostElement(component, 0, as, p_AD_Org_ID,
							as.getM_CostType_ID(), costingMethod, qty, 0, true, get_TrxName());
					costPrice = otherCost;
				}
				if (element.getName().compareTo("Material") == 0 && bomline.isCoProduct() && component.getValue().endsWith("077")) {// only for Brood Tilapia Egg
					BigDecimal otherCost = getCurrentCostAllCostElementWithOutFOH(component, 0, as, p_AD_Org_ID,
							as.getM_CostType_ID(), costingMethod, qty, 0, true, get_TrxName());
					costPrice = otherCost;
				}
				// ****end********SL-0001******end*********
				BigDecimal componentCost = costPrice.multiply(qty);
				costPriceLL = costPriceLL.add(componentCost.setScale(10, BigDecimal.ROUND_HALF_EVEN));
				log.info("CostElement: " + element.getName() + ", Component: " + component.getValue() + ", CostPrice: "
						+ costPrice + ", Qty: " + qty + ", Cost: " + componentCost + " => Total Cost Element: "
						+ costPriceLL);
				System.out.println(component.getValue()+" costPriceLL: "+componentCost);
			} // for each cost
		} // for each BOM line
		return costPriceLL;
	}

	private BigDecimal getCurrentCostPriceLLForEgg(MPPProductBOM bom, MCostElement element) {
		log.info("Element: " + element);
		BigDecimal costPriceLL = Env.ZERO;
		if (bom == null)
			return costPriceLL;

		for (MPPProductBOMLine bomline : bom.getLines()) {
			MProduct component = MProduct.get(getCtx(), bomline.getM_Product_ID());
			// get the rate for this resource
			for (MCost cost : getCosts(component, element.get_ID())) {
				// BigDecimal qty = bomline.getQty(true);
				BigDecimal qty = bomline.getQty(false);

				// ByProducts
				if (bomline.isByProduct()) {
					cost.setCurrentCostPriceLL(Env.ZERO);
				}
				if (bomline.isCoProduct()) {
					if (element.getName().compareTo("Material") != 0) {
						continue;
					}
				}

				BigDecimal costPrice = cost.getCurrentCostPrice().add(cost.getCurrentCostPriceLL());
				// ****Added********SL-0001******Added*********
				MAcctSchema as = MAcctSchema.get(getCtx(), p_C_AcctSchema_ID);
				final String costingMethod = component.getCostingMethod(as);
				// MCostElement el=new MCostElement(getCtx(), element.get_ID(), get_TrxName());
				if (element.getName().compareTo("Material") == 0 && !bomline.isCoProduct()) {
					BigDecimal otherCost = getCurrentCost(component, 0, as, p_AD_Org_ID, as.getM_CostType_ID(),
							costingMethod, qty, 0, true, get_TrxName());
					costPrice = costPrice.add(otherCost);
				}
				// ****end********SL-0001******end*********
				BigDecimal componentCost = costPrice.multiply(qty);
				costPriceLL = costPriceLL.add(componentCost.setScale(10, BigDecimal.ROUND_HALF_EVEN));
				System.out.println(" Product: " + component.getValue() + " costPrice: " + costPrice + " qty:" + qty);
				log.info("CostElement: " + element.getName() + ", Component: " + component.getValue() + ", CostPrice: "
						+ costPrice + ", Qty: " + qty + ", Cost: " + componentCost + " => Total Cost Element: "
						+ costPriceLL);
			} // for each cost
		} // for each BOM line
		return costPriceLL;
	}

	// Ayesha growing std cost
	/**
	 * Get the sum Current Cost Price Level Low for this Cost Element
	 * 
	 * @param bom     MPPProductBOM
	 * @param element MCostElement
	 * @return Cost Price Lower Level
	 */
	private BigDecimal getCurrentCostPriceLL2(MPPProductBOM bom, MCostElement element, String value) {
		log.info("Element: " + element);
		BigDecimal costPriceLL = Env.ZERO;
		if (bom == null)
			return costPriceLL;

		for (MPPProductBOMLine bomline : bom.getLines()) {
			MProduct component = MProduct.get(getCtx(), bomline.getM_Product_ID());
			String catg = getCategory(component);

			if (bomline.isCoProduct()) {
				if (element.getName().equals("Factory Overhead Absorption"))
					continue;

				BigDecimal co_price = getCost(component, p_AD_Org_ID);
				BigDecimal Co_productQty = bomline.getQty().abs();
				BigDecimal costPrice = co_price.multiply(Co_productQty);
				ProductList.put(component.getValue(), Co_productQty);
				costPriceLL = costPriceLL.subtract(costPrice);
				System.out.println(element.getName() + "----- " + component.getValue() + "-" + component.getName()
						+ "  -" + (costPrice).multiply(new BigDecimal("5732")));

			}

			else if (component.getValue().substring(0, component.getValue().length() - 3).equals(value)) {
				// get the rate for this resource
				for (MCost cost : getCosts(component, element.get_ID())) {
					// BigDecimal qty = bomline.getQty(true);
					BigDecimal qty = bomline.getQty(false);

					// ByProducts
					if (bomline.isByProduct()) {
						cost.setCurrentCostPriceLL(Env.ZERO);
					}

					BigDecimal costPrice = cost.getCurrentCostPrice().add(cost.getCurrentCostPriceLL());
					// ****Added********SL-0001******Added*********
					MAcctSchema as = MAcctSchema.get(getCtx(), p_C_AcctSchema_ID);
					final String costingMethod = component.getCostingMethod(as);
					MCostElement el = new MCostElement(getCtx(), element.get_ID(), get_TrxName());
					if (el.getName().compareTo("Material") == 0) {
						BigDecimal otherCost = getCurrentCost(component, 0, as, p_AD_Org_ID, as.getM_CostType_ID(),
								costingMethod, qty, 0, true, get_TrxName());
						costPrice = costPrice.add(otherCost);
					}
					// ****end********SL-0001******end*********
					BigDecimal componentCost = costPrice.multiply(qty);
					costPriceLL = costPriceLL.add(componentCost.setScale(10, BigDecimal.ROUND_HALF_EVEN));
					System.out.println(el.getName() + "----- " + component.getValue() + "-" + component.getName() + "  "
							+ (costPriceLL).multiply(new BigDecimal("5732")));

					log.info("CostElement: " + element.getName() + ", Component: " + component.getValue()
							+ ", CostPrice: " + costPrice + ", Qty: " + qty + ", Cost: " + componentCost
							+ " => Total Cost Element: " + costPriceLL);
				} // for each cost
			} else if (!catg.equals("Bird")) {
				// get the rate for this resource
				for (MCost cost : getCosts(component, element.get_ID())) {
					// BigDecimal qty = bomline.getQty(true);
					BigDecimal qty = bomline.getQty(false);

					// ByProducts
					if (bomline.isByProduct()) {
						cost.setCurrentCostPriceLL(Env.ZERO);
					}

					BigDecimal costPrice = cost.getCurrentCostPrice().add(cost.getCurrentCostPriceLL());
					// ****Added********SL-0001******Added*********
					MAcctSchema as = MAcctSchema.get(getCtx(), p_C_AcctSchema_ID);
					final String costingMethod = component.getCostingMethod(as);
					MCostElement el = new MCostElement(getCtx(), element.get_ID(), get_TrxName());
					if (el.getName().compareTo("Material") == 0) {
						BigDecimal otherCost = getCurrentCost(component, 0, as, p_AD_Org_ID, as.getM_CostType_ID(),
								costingMethod, qty, 0, true, get_TrxName());
						costPrice = costPrice.add(otherCost);
					}
					// ****end********SL-0001******end*********
					BigDecimal componentCost = costPrice.multiply(qty);
					costPriceLL = costPriceLL.add(componentCost.setScale(10, BigDecimal.ROUND_HALF_EVEN));
					System.out.println(el.getName() + "----- " + component.getValue() + "-" + component.getName() + "  "
							+ (costPriceLL).multiply(new BigDecimal("5732")));

					log.info("CostElement: " + element.getName() + ", Component: " + component.getValue()
							+ ", CostPrice: " + costPrice + ", Qty: " + qty + ", Cost: " + componentCost
							+ " => Total Cost Element: " + costPriceLL);
				} // for each cost
			}
		}

		return costPriceLL;
	}
	// End Ayesha growing std cost

	// ****Added********SL-0001******Added*********
	/**
	 * Get Current Cost Price for Costing Level
	 * 
	 * @param product        product
	 * @param M_ASI_ID       costing level asi
	 * @param Org_ID         costing level org
	 * @param M_CostType_ID  cost type
	 * @param as             AcctSchema
	 * @param costingMethod  method
	 * @param qty            quantity
	 * @param C_OrderLine_ID optional order line
	 * @param zeroCostsOK    zero/no costs are OK
	 * @param trxName        trx
	 * @return cost price or null
	 */
	public static BigDecimal getCurrentCost(MProduct product, int M_ASI_ID, MAcctSchema as, int Org_ID,
			int M_CostType_ID, String costingMethod, BigDecimal qty, int C_OrderLine_ID, boolean zeroCostsOK,
			String trxName) {
		BigDecimal CurrentCostPrice = Env.ZERO;
		String CostingLevel = product.getCostingLevel(as);
		if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
			Org_ID = 0;
		/*
		 * String sql = "SELECT" +
		 * " COALESCE(SUM(c.CurrentCostPrice),0),c.M_CostElement_ID," // 1 +
		 * " ce.CostElementType, ce.CostingMethod," // 2,3 + " c.Percent," // 4,5 +
		 * " COALESCE(SUM(c.CurrentCostPriceLL),0) " // 6 + " FROM M_Cost c" +
		 * " JOIN M_CostElement ce ON (c.M_CostElement_ID=ce.M_CostElement_ID) " +
		 * " WHERE ce.isactive='Y' and c.AD_Client_ID=? AND c.AD_Org_ID=?" // #1/2 +
		 * " AND c.M_Product_ID=?" // #3 +
		 * " AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)" // #4
		 * + " AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=?" // #5/6 +
		 * " AND (ce.CostingMethod IS NULL) " // #7 +
		 * "GROUP BY ce.CostElementType, ce.CostingMethod, c.Percent, c.M_CostElement_ID"
		 * ;
		 */
		String sql = " SELECT " + " COALESCE(c.CurrentCostPrice,0),c.M_CostElement_ID, "
				+ " (select CostElementType from M_CostElement ce where ce.M_CostElement_id = c.M_CostElement_id) as CostElementType, "
				+ " (select CostingMethod from M_CostElement ce where ce.M_CostElement_id = c.M_CostElement_id) as CostingMethod, "
				+ " c.Percent, " + " COALESCE(c.CurrentCostPriceLL,0) " + " FROM " + " M_Cost c " + " WHERE "
				+ " c.AD_Org_ID=?" + " AND c.M_Product_ID=? " + " AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=? "
				+ " AND exists(select 1 from M_CostElement ce where ce.M_CostElement_ID = c.M_CostElement_ID and ce.isactive='Y' and ce.CostingMethod IS NULL) "
				+ " AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			// pstmt.setInt (1, product.getAD_Client_ID());
			pstmt.setInt(1, Org_ID);
			pstmt.setInt(2, product.getM_Product_ID());
			pstmt.setInt(3, M_CostType_ID);
			pstmt.setInt(4, as.getC_AcctSchema_ID());
			pstmt.setInt(5, M_ASI_ID);
			// pstmt.setInt (7, MCostElement_ID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				BigDecimal currentCostPrice = rs.getBigDecimal(1);
				if (currentCostPrice != null && currentCostPrice.signum() != 0) {
					CurrentCostPrice = CurrentCostPrice.add(rs.getBigDecimal(1));
				}
			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return CurrentCostPrice;
	}

	// end Ayesha@10/08/2020 for std cost
	// Rifat added 07nov 2020
	public static BigDecimal getCurrentCostAllCostElement(MProduct product, int M_ASI_ID, MAcctSchema as, int Org_ID,
			int M_CostType_ID, String costingMethod, BigDecimal qty, int C_OrderLine_ID, boolean zeroCostsOK,
			String trxName) {
		BigDecimal CurrentCostPrice = Env.ZERO;
		String CostingLevel = product.getCostingLevel(as);
		if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
			Org_ID = 0;
		String sql = " SELECT " + " COALESCE(c.CurrentCostPrice,0),c.M_CostElement_ID, "
				+ " (select CostElementType from M_CostElement ce where ce.M_CostElement_id = c.M_CostElement_id) as CostElementType, "
				+ " (select CostingMethod from M_CostElement ce where ce.M_CostElement_id = c.M_CostElement_id) as CostingMethod, "
				+ " c.Percent, " + " COALESCE(c.CurrentCostPriceLL,0) " + " FROM " + " M_Cost c " + " WHERE "
				+ " c.AD_Org_ID=?" + " AND c.M_Product_ID=? " + " AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=? "
				+ " AND exists(select 1 from M_CostElement ce where ce.M_CostElement_ID = c.M_CostElement_ID and ce.isactive='Y' AND (ce.CostingMethod !='I' or ce.CostingMethod is null)) "
				//+ " AND exists(select 1 from M_CostElement ce where ce.M_CostElement_ID = c.M_CostElement_ID and ce.isactive='Y') "
				+ " AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			// pstmt.setInt (1, product.getAD_Client_ID());
			pstmt.setInt(1, Org_ID);
			pstmt.setInt(2, product.getM_Product_ID());
			pstmt.setInt(3, M_CostType_ID);
			pstmt.setInt(4, as.getC_AcctSchema_ID());
			pstmt.setInt(5, M_ASI_ID);
			// pstmt.setInt (7, MCostElement_ID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				CurrentCostPrice = CurrentCostPrice.add(rs.getBigDecimal(1).add(rs.getBigDecimal(6)));
			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return CurrentCostPrice;
	}
	public static BigDecimal getCurrentCostAllCostElementWithOutFOH(MProduct product, int M_ASI_ID, MAcctSchema as, int Org_ID,
			int M_CostType_ID, String costingMethod, BigDecimal qty, int C_OrderLine_ID, boolean zeroCostsOK,
			String trxName) {
		BigDecimal CurrentCostPrice = Env.ZERO;
		String CostingLevel = product.getCostingLevel(as);
		if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
			Org_ID = 0;
		String sql = " SELECT " + " COALESCE(c.CurrentCostPrice,0),c.M_CostElement_ID, "
				+ " (select CostElementType from M_CostElement ce where ce.M_CostElement_id = c.M_CostElement_id) as CostElementType, "
				+ " (select CostingMethod from M_CostElement ce where ce.M_CostElement_id = c.M_CostElement_id) as CostingMethod, "
				+ " c.Percent, " + " COALESCE(c.CurrentCostPriceLL,0) " + " FROM " + " M_Cost c " + " WHERE "
				+ " c.AD_Org_ID=?" + " AND c.M_Product_ID=? " + " AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=? "
				+ " AND exists(select 1 from M_CostElement ce where ce.M_CostElement_ID = c.M_CostElement_ID and ce.isactive='Y' AND (ce.CostingMethod !='I' or ce.CostingMethod is null) and ce.Name!='Factory Overhead Absorption') "
				//+ " AND exists(select 1 from M_CostElement ce where ce.M_CostElement_ID = c.M_CostElement_ID and ce.isactive='Y') "
				+ " AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			// pstmt.setInt (1, product.getAD_Client_ID());
			pstmt.setInt(1, Org_ID);
			pstmt.setInt(2, product.getM_Product_ID());
			pstmt.setInt(3, M_CostType_ID);
			pstmt.setInt(4, as.getC_AcctSchema_ID());
			pstmt.setInt(5, M_ASI_ID);
			// pstmt.setInt (7, MCostElement_ID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				CurrentCostPrice = CurrentCostPrice.add(rs.getBigDecimal(1).add(rs.getBigDecimal(6)));
			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return CurrentCostPrice;
	}
	// Rifat ended 07nov 2020

	/**
	 * Update costs for co-products on BOM Lines from given BOM
	 * 
	 * @param bom      product's BOM
	 * @param element  cost element
	 * @param baseCost base product cost (BOM Cost)
	 */
	private void updateCoProductCosts(MPPProductBOM bom, MCost baseCost) {
		// Skip if not BOM found
		if (bom == null)
			return;

		BigDecimal costPriceTotal = Env.ZERO;
		for (MPPProductBOMLine bomline : bom.getLines()) {
			if (!bomline.isCoProduct()) {
				continue;
			}
			final BigDecimal costPrice = baseCost.getCurrentCostPriceLL().multiply(bomline.getCostAllocationPerc(true));
			//
			// Get/Create Cost
			MCost cost = MCost.get(baseCost.getCtx(), baseCost.getAD_Client_ID(), baseCost.getAD_Org_ID(),
					bomline.getM_Product_ID(), baseCost.getM_CostType_ID(), baseCost.getC_AcctSchema_ID(),
					baseCost.getM_CostElement_ID(), 0, // ASI
					baseCost.get_TrxName());
			if (cost == null) {
				cost = new MCost(baseCost.getCtx(), 0, baseCost.get_TrxName());
				// cost.setAD_Client_ID(baseCost.getAD_Client_ID());
				cost.setAD_Org_ID(baseCost.getAD_Org_ID());
				cost.setM_Product_ID(bomline.getM_Product_ID());
				cost.setM_CostType_ID(baseCost.getM_CostType_ID());
				cost.setC_AcctSchema_ID(baseCost.getC_AcctSchema_ID());
				cost.setM_CostElement_ID(baseCost.getM_CostElement_ID());
				cost.setM_AttributeSetInstance_ID(0);
			}
			cost.setCurrentCostPriceLL(costPrice);
			cost.saveEx();
			costPriceTotal = costPriceTotal.add(costPrice);
		}
		// Update Base Cost:
		if (costPriceTotal.signum() != 0) {
			baseCost.setCurrentCostPriceLL(costPriceTotal);
		}
	}

	/**
	 * Get the sum Current Cost Price Level Low for this Cost Element
	 * 
	 * @param bom     MPPProductBOM
	 * @param element MCostElement
	 * @return Cost Price Lower Level
	 */
	private BigDecimal getCurrentCostPriceLL(MPPProductBOM bom, MCostElement element) {
		log.info("Element: " + element);
		BigDecimal costPriceLL = Env.ZERO;
		if (bom == null)
			return costPriceLL;

		for (MPPProductBOMLine bomline : bom.getLines()) {
			// Skip co-product
			if (bomline.isCoProduct()) {
				continue;
			}
			//
			MProduct component = MProduct.get(getCtx(), bomline.getM_Product_ID());
			// get the rate for this resource
			for (MCost cost : getCosts(component, element.get_ID())) {
				BigDecimal qty = bomline.getQty(true);

				// ByProducts
				if (bomline.isByProduct()) {
					cost.setCurrentCostPriceLL(Env.ZERO);
				}

				BigDecimal costPrice = cost.getCurrentCostPrice().add(cost.getCurrentCostPriceLL());
				// Start Ayesha@10/08/2020 for std cost
				// ****Added********SL-0001******Added*********
				MAcctSchema as = MAcctSchema.get(getCtx(), p_C_AcctSchema_ID);
				final String costingMethod = component.getCostingMethod(as);
				MCostElement el = new MCostElement(getCtx(), element.get_ID(), get_TrxName());
				if (el.getName().compareTo("Material") == 0) {
					BigDecimal otherCost = getCurrentCost(component, 0, as, p_AD_Org_ID, as.getM_CostType_ID(),
							costingMethod, qty, 0, true, get_TrxName());
					costPrice = costPrice.add(otherCost);
				}
				// ****end********SL-0001******end*********
				// end Ayesha@10/08/2020 for std cost
				BigDecimal componentCost = costPrice.multiply(qty);
				costPriceLL = costPriceLL.add(componentCost);
				log.info("CostElement: " + element.getName() + ", Component: " + component.getValue() + ", CostPrice: "
						+ costPrice + ", Qty: " + qty + ", Cost: " + componentCost + " => Total Cost Element: "
						+ costPriceLL);
			} // for each cost
		} // for each BOM line
		return costPriceLL;
	}

	private Collection<MCost> getCosts(MProduct product, int M_CostElement_ID) {
		MAcctSchema as = MAcctSchema.get(getCtx(), p_C_AcctSchema_ID);
		CostDimension d = new CostDimension(product, as, p_M_CostType_ID, p_AD_Org_ID, 0, M_CostElement_ID);
		return d.toQuery(MCost.class, get_TrxName()).list();
	}

	private Collection<MProduct> getProducts(int lowLevel) {
		List<Object> params = new ArrayList<Object>();
		StringBuffer whereClause = new StringBuffer("AD_Client_ID=?").append(" AND ")
				.append(MProduct.COLUMNNAME_LowLevel).append("=?");
		params.add(getAD_Client_ID());
		params.add(lowLevel);

		whereClause.append(" AND ").append(MProduct.COLUMNNAME_IsBOM).append("=?");
		params.add(true);

		if (p_M_Product_ID > 0) {
			whereClause.append(" AND ").append(MProduct.COLUMNNAME_M_Product_ID).append("=?");
			params.add(p_M_Product_ID);
		} else if (p_M_Product_Category_ID > 0) {
			whereClause.append(" AND ").append(MProduct.COLUMNNAME_M_Product_Category_ID).append("=?");
			params.add(p_M_Product_Category_ID);
		}
		if (p_M_Product_ID <= 0 && p_ProductType != null) {
			whereClause.append(" AND ").append(MProduct.COLUMNNAME_ProductType).append("=?");
			params.add(p_ProductType);
		}

		return new Query(getCtx(), MProduct.Table_Name, whereClause.toString(), get_TrxName()).setParameters(params)
				.list();
	}

	/**
	 * Reset LowLevel Costs for products with LowLevel=0 (items)
	 */
	private void resetCostsLLForLLC0() {
		List<Object> params = new ArrayList<Object>();
		StringBuffer productWhereClause = new StringBuffer();
		productWhereClause.append("AD_Client_ID=? AND " + MProduct.COLUMNNAME_LowLevel + "=?");
		params.add(getAD_Client_ID());
		params.add(0);
		if (p_M_Product_ID > 0) {
			productWhereClause.append(" AND ").append(MProduct.COLUMNNAME_M_Product_ID).append("=?");
			params.add(p_M_Product_ID);
		} else if (p_M_Product_Category_ID > 0) {
			productWhereClause.append(" AND ").append(MProduct.COLUMNNAME_M_Product_Category_ID).append("=?");
			params.add(p_M_Product_Category_ID);
		}
		//
		final String sql = "UPDATE M_Cost c SET " + MCost.COLUMNNAME_CurrentCostPriceLL + "=0"
				+ " WHERE EXISTS (SELECT 1 FROM M_Product p WHERE p.M_Product_ID=c.M_Product_ID" + " AND "
				+ productWhereClause + ")";
		int no = DB.executeUpdateEx(sql, params.toArray(), get_TrxName());
		log.info("Updated #" + no);
	}

	private Collection<MCostElement> m_costElements = null;

	private Collection<MCostElement> getCostElements() {
		if (m_costElements == null) {
			m_costElements = MCostElement.getByCostingMethod(getCtx(), p_ConstingMethod);
		}
		return m_costElements;
	}

	/**
	 * Create Cost Rollup Notice
	 * 
	 * @param product
	 * @param msg
	 */
	private void createNotice(MProduct product, String msg) {
		String productValue = product != null ? product.getValue() : "-";
		addLog("WARNING: Product " + productValue + ": " + msg);
	}
}
