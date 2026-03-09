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
package org.compiere.acct;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.model.MAccount;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAcctSchemaElement;
import org.compiere.model.MCostDetail;
import org.compiere.model.MCostElement;
import org.compiere.model.MCostVariance;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLineMA;
import org.compiere.model.ProductCost;
import org.compiere.model.Query;
import org.compiere.model.X_M_Production;
import org.compiere.model.X_M_ProductionLine;
import org.compiere.model.X_M_ProductionPlan;
import org.compiere.report.MReportTree;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  Post {@link MProduction} Documents.
 *  <pre>
 *  Table:              M_Production (325)
 *  Document Types:     MMP
 *  </pre>
 *  @author Jorg Janke
 *  @version  $Id: Doc_Production.java,v 1.3 2006/07/30 00:53:33 jjanke Exp $
 *  //##################### Start: T20 ##################

 *   By sysnova: same as 343 and 360: so this file is taken from 343 with kfi customise
 *  	rifat blocked 100613 for stop suspence balance
	//##################### End: T20 ####################
	 *  change constructor by Ayesha 
	 * 
 */
public class Doc_Production extends Doc
{
	/**
	 *  Constructor
	 * 	@param as accounting schema
	 * 	@param rs record
	 * 	@param trxName trx
	 */
	public Doc_Production (MAcctSchema as, ResultSet rs, String trxName)
	{
		super (as, X_M_Production.class, rs, null, trxName);
	}   //  Doc_Production

	/**
	 *  Load Document Details
	 *  @return error message or null
	 */
	@Override
	public String loadDocumentDetails()
	{
		setC_Currency_ID (NO_CURRENCY);
		X_M_Production prod = (X_M_Production)getPO();
		setDateDoc (prod.getMovementDate());
		setDateAcct(prod.getMovementDate());
		//	Contained Objects
		p_lines = loadLines(prod);
		if (log.isLoggable(Level.FINE)) log.fine("Lines=" + p_lines.length);
		return null;
	}   //  loadDocumentDetails

	private Map<Integer, BigDecimal> mQtyProduced;
	
	/**
	 * IDEMPIERE-3082
	 * @param mQtyProduced
	 * @param line
	 * @param isUsePlan
	 * @param addMoreQty when you want get value, just pass null
	 * @return qty produce for line (include addMoreQty if addMoreQty is not null)
	 */
	private BigDecimal manipulateQtyProduced (Map<Integer, BigDecimal> mQtyProduced, X_M_ProductionLine line, Boolean isUsePlan, BigDecimal addMoreQty){
		BigDecimal qtyProduced = null;
		Integer key = isUsePlan?line.getM_ProductionPlan_ID():line.getM_Production_ID();
		
		if (mQtyProduced.containsKey(key)){
			qtyProduced = mQtyProduced.get(key);
		}else{
			qtyProduced = BigDecimal.ZERO;
			mQtyProduced.put(key, qtyProduced);
		}
		
		if (addMoreQty != null){
			qtyProduced = qtyProduced.add(addMoreQty);
			mQtyProduced.put(key, qtyProduced);
		}
			
		return qtyProduced;
	}
	/**
	 *	Load production lines
	 *	@param prod production
	 *  @return DoaLine Array
	 */
	private DocLine[] loadLines(X_M_Production prod)
	{
		ArrayList<DocLine> list = new ArrayList<DocLine>();
		mQtyProduced = new HashMap<>(); 
		String sqlPL = null;
		if (prod.isUseProductionPlan()){
			//	Production Plan
			//	-- ProductionLine	- the real level
			sqlPL = "SELECT * FROM "
							+ " M_ProductionLine pro_line INNER JOIN M_ProductionPlan plan ON pro_line.M_ProductionPlan_id = plan.M_ProductionPlan_id "
							+ " INNER JOIN M_Production pro ON pro.M_Production_id = plan.M_Production_id "
							+ " WHERE pro.M_Production_ID=? "
							+ " ORDER BY plan.M_ProductionPlan_id, pro_line.Line";
		}else{
			//	Production
			//	-- ProductionLine	- the real level
			sqlPL = "SELECT * FROM M_ProductionLine pl "
					+ "WHERE pl.M_Production_ID=? "
					+ "ORDER BY pl.Line";
		}
		
		PreparedStatement pstmtPL = null;
		ResultSet rsPL = null;
		try
		{			
			pstmtPL = DB.prepareStatement(sqlPL, getTrxName());
			pstmtPL.setInt(1,get_ID());
			rsPL = pstmtPL.executeQuery();
			while (rsPL.next())
			{
				X_M_ProductionLine line = new X_M_ProductionLine(getCtx(), rsPL, getTrxName());
				if (line.getMovementQty().signum() == 0)
				{
					if (log.isLoggable(Level.INFO)) log.info("LineQty=0 - " + line);
					continue;
				}
				DocLine docLine = new DocLine (line, this);
				docLine.setQty (line.getMovementQty(), false);
				//	Identify finished BOM Product
				//=======Blocked by shusmita on 2020-06-13
				/*
				 *
				if (prod.isUseProductionPlan())
					docLine.setProductionBOM(line.getM_Product_ID() == line.getM_ProductionPlan().getM_Product_ID());
				else*/
				//=======End by shusmita on 2020-06-13
					//docLine.setProductionBOM(line.getM_Product_ID() == prod.getM_Product_ID());
				docLine.setProductionBOM(line.getM_Product_ID() == line.getM_ProductionPlan().getM_Product_ID() && docLine.getQty().compareTo(Env.ZERO)==1);//added rifat				
				
				if (docLine.isProductionBOM()){
					manipulateQtyProduced (mQtyProduced, line, prod.isUseProductionPlan(), line.getMovementQty());
				}
				//
				if (log.isLoggable(Level.FINE)) log.fine(docLine.toString());
				list.add (docLine);
			}
		}
		catch (Exception ee)
		{
			log.log(Level.SEVERE, sqlPL, ee);
		}
		finally
		{
			DB.close(rsPL, pstmtPL);
			rsPL = null;
			pstmtPL = null;
		}
			
		DocLine[] dl = new DocLine[list.size()];
		list.toArray(dl);
		return dl;
	}	//	loadLines

	/**
	 *  Get Balance
	 *  @return Zero (always balanced)
	 */
	@Override
	public BigDecimal getBalance()
	{
		BigDecimal retValue = Env.ZERO;
		return retValue;
	}   //  getBalance

	/**
	 *  Create Facts (the accounting logic) for
	 *  MMP.
	 *  <pre>
	 *  Production
	 *      Inventory       DR      CR
	 *  </pre>
	 *  @param as account schema
	 *  @return Fact
	 */
	@Override
	public ArrayList<Fact> createFacts (MAcctSchema as)
	{
		//  create Fact Header
		Fact fact = new Fact(this, as, Fact.POST_Actual);
		setC_Currency_ID (as.getC_Currency_ID());

		//  Line pointer
		FactLine fl = null;
		X_M_Production prod = (X_M_Production)getPO();
		HashMap<String, BigDecimal> costMap =  new HashMap<String, BigDecimal>();

		for (int i = 0; i < p_lines.length; i++)
		{
			DocLine line = p_lines[i];
			//	Calculate Costs
			BigDecimal costs = BigDecimal.ZERO;
			BigDecimal material_costs = Env.ZERO;//Muntasim
			
			/********Add********SL-0001**********Add******************/
			for (MCostDetail cd : getCostDetails(line))
			{
				MCostElement element = MCostElement.get(getCtx(), cd.getM_CostElement_ID());
				BigDecimal cost = cd.getAmt();
				if(cost.signum()==0){
					continue;
				}
				if (cost.scale() > as.getStdPrecision())
					cost = cost.setScale(as.getStdPrecision(), RoundingMode.HALF_UP);
				
				fl = fact.createLine(line,line.getAccount(ProductCost.ACCTTYPE_P_Asset, as),as.getC_Currency_ID(), cost);
				if (fl == null)
				{
					p_Error = "No Costs for Line " + line.getLine() + " - " + line;
					return null;
				}
				fl.setM_Locator_ID(line.getM_Locator_ID());
				fl.setQty(line.getQty());
				
				//Rifat added 18 Feb 2023 for : Kazi Farms Trading_Product Cost Calculation
				MOrg ad_org=new MOrg(Env.getCtx(),line.getAD_Org_ID(),getTrxName());
				if(ad_org.getName().equals("Trading-Chilled Chicken Meat") || ad_org.getName().equals("Nijmawna Slaughtering House")) {
					if(element.getName().compareTo("Factory Overhead Absorption")==0 && line.getQty().signum()==1){//Factory Overhead Absorption
						
						FactLine cr = null;
						MAccount acct=null;
						int C_ValidCombination_ID=getC_ValidCombination (element.get_ID(), as, getTrxName());
						if(C_ValidCombination_ID>0)
						{
							acct = MAccount.get(as.getCtx(), C_ValidCombination_ID);
						}
						else
						{
							p_Error = "No Costs for Line " + line.getLine() + " - " + line;
							return null;
						}
						
						cr = fact.createLine(line,acct,as.getC_Currency_ID(), cost.negate());
						if (cr == null)
						{
							p_Error = "No Costs for Line " + line.getLine() + " - " + line;
							return null;
						}
						cr.setM_Locator_ID(line.getM_Locator_ID());
						cr.setQty(line.getQty());
					}
				} // rifat end Kazi Farms Trading_Product Cost Calculation
				//createLines(element, as, fact, product, debit, credit, cost, m_cc.getMovementQty());
			}
			
			
			
			
			BigDecimal totalCost=Env.ZERO;
			if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(as.getCostingMethod()))
			{
				MCostVariance mCostVariance=new MCostVariance (Env.getCtx(), 0, getTrxName());	
				ArrayList VarianceData=mCostVariance.findVarianceDetails(line.getAD_Org_ID(), line.getM_Product_ID(),line.getM_AttributeSetInstance_ID(),
						line.get_ID(),"M_ProductionLine_ID", getTrxName());
				for (int ii = 0; ii < VarianceData.size(); ii++){
					MAccount acct=null;
					Vector vLine=(Vector)VarianceData.get(ii);
					int T_costVariance_ID  = ((Integer)vLine.get(0)).intValue();
					if(T_costVariance_ID<1){
						continue;
					}
					int M_CostElement_ID  = ((Integer)vLine.get(1)).intValue();
					BigDecimal currentqty=(BigDecimal)vLine.get(2);
					BigDecimal currentcostprice=(BigDecimal)vLine.get(3);
					BigDecimal variance=currentcostprice.multiply(line.getQty());
					totalCost=totalCost.add(currentcostprice.multiply(line.getQty()));
					int m_costElementvariance_ID=getcostElementReverse_ID (M_CostElement_ID, as, getTrxName());
					int C_ValidCombination_ID=Doc_InOut.getC_ValidCombinationCostVariance (m_costElementvariance_ID, as, getTrxName());
					if(C_ValidCombination_ID>0){
						acct = MAccount.get (as.getCtx(), C_ValidCombination_ID);
					}else{
						p_Error = " Cost Element variance_ID Not Found For m_costelement_ID: "+M_CostElement_ID;
						return null;
					}
					FactLine fc= fact.createLine(line, acct,
							as.getC_Currency_ID(), variance);
					fc.setM_Locator_ID(line.getM_Locator_ID());
					fc.setQty(line.getQty());
					
				}
			}
			/********end********SL-0001**********Add******************/
			
			/* blocked by sysnova
			X_M_ProductionLine prodline = (X_M_ProductionLine)line.getPO();
			MProductionLineMA mas[] = MProductionLineMA.get(getCtx(), prodline.get_ID(), getTrxName());
			MProduct product = (MProduct) prodline.getM_Product();
			String CostingLevel = product.getCostingLevel(as);
			String costingMethod = product.getCostingMethod(as);

			if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel) ) 
			{
				if (line.getM_AttributeSetInstance_ID() == 0 && (mas!=null && mas.length> 0 )) 
				{
					for (int j = 0; j < mas.length; j++)
					{
						MProductionLineMA ma = mas[j];													
						MCostDetail cd = MCostDetail.getProduction(as, line.getM_Product_ID(), ma.getM_AttributeSetInstance_ID(),
								line.get_ID(), getTrxName());	
						if (cd != null)
							costs = costs.add(cd.getAmt());	
						else 
						{
							ProductCost pc = line.getProductCost();
							pc.setQty(ma.getMovementQty());
							pc.setM_M_AttributeSetInstance_ID(ma.getM_AttributeSetInstance_ID());
							costs = costs.add(line.getProductCosts(as, line.getAD_Org_ID(), false));
						}
						costMap.put(line.get_ID()+ "_"+ ma.getM_AttributeSetInstance_ID(), costs);
					}
				} 
				else
				{
					MCostDetail cd = MCostDetail.getProduction(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.get_ID(), getTrxName());
					if (cd != null) 
					{
						costs = cd.getAmt();
					} 
					else 
					{
						costs = line.getProductCosts(as, line.getAD_Org_ID(), false);
					}
					costMap.put(line.get_ID()+ "_"+ line.getM_AttributeSetInstance_ID(), costs);
				}
			
			} 
			else 
			{
			
				// MZ Goodwill
				// if Production CostDetail exist then get Cost from Cost Detail
				MCostDetail cd = MCostDetail.getProduction(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
						line.get_ID(), getTrxName());
				if (cd != null) 
				{
					costs = cd.getAmt();
				} 
				else 
				{
					costs = line.getProductCosts(as, line.getAD_Org_ID(), false);
				}
				costMap.put(line.get_ID()+ "_"+ line.getM_AttributeSetInstance_ID(), costs);

			}
			
			int stdPrecision = as.getStdPrecision();
			BigDecimal bomCost = Env.ZERO;	
			BigDecimal qtyProduced = null;
			if (line.isProductionBOM())
			{
				X_M_ProductionLine endProLine = (X_M_ProductionLine)line.getPO();
				int parentEndPro = prod.isUseProductionPlan()?endProLine.getM_ProductionPlan_ID():endProLine.getM_Production_ID();
				
				//	Get BOM Cost - Sum of individual lines				
				for (int ii = 0; ii < p_lines.length; ii++)
				{
					DocLine line0 = p_lines[ii];
					X_M_ProductionLine bomProLine = (X_M_ProductionLine)line0.getPO();
					int parentBomPro = prod.isUseProductionPlan()?bomProLine.getM_ProductionPlan_ID():bomProLine.getM_Production_ID();
					
					if (parentBomPro != parentEndPro)
						continue;
					if (!line0.isProductionBOM()) {
						MProduct product0 = (MProduct) bomProLine.getM_Product();
						String CostingLevel0 = product0.getCostingLevel(as);
						if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel0) )
						{
							if (bomProLine.getM_AttributeSetInstance_ID() == 0 ) 
							{
								MProductionLineMA bomLineMA[] = MProductionLineMA.get(getCtx(), line0.get_ID(), getTrxName());
								if (bomLineMA!=null && bomLineMA.length> 0 )
								{
								 // get cost of children for batch costing level (auto generate)									
									BigDecimal costs0 = BigDecimal.ZERO ;
									for (int j = 0; j < bomLineMA.length; j++)
									{
										BigDecimal maCost = BigDecimal.ZERO ;
										MProductionLineMA ma = bomLineMA[j];								
										// get cost of children
										MCostDetail cd0 = MCostDetail.getProduction(as, line0.getM_Product_ID(), ma.getM_AttributeSetInstance_ID(),
												line0.get_ID(), getTrxName());
										if (cd0 != null) 
											maCost = cd0.getAmt();
										else 
										{
											ProductCost pc = line0.getProductCost();
											pc.setQty(ma.getMovementQty());
											pc.setM_M_AttributeSetInstance_ID(ma.getM_AttributeSetInstance_ID());
											maCost = line0.getProductCosts(as, line0.getAD_Org_ID(), false);
										}
										costMap.put(line0.get_ID()+ "_"+ ma.getM_AttributeSetInstance_ID(),maCost);
										costs0 = costs0.add(maCost);
									}						
									bomCost = bomCost.add(costs0);
								} 
								else
									p_Error = "Failed to post - No Attribute Set for line";
								
							} 
							else
							{
								// get cost of children  for batch costing level 
								MCostDetail cd0 = MCostDetail.getProduction(as, line0.getM_Product_ID(), line0.getM_AttributeSetInstance_ID(),
										line0.get_ID(), getTrxName());
								BigDecimal costs0;
								if (cd0 != null) 
								{
									costs0 = cd0.getAmt();
								} 
								else 
								{
									costs0 = line0.getProductCosts(as, line0.getAD_Org_ID(), false);
								}
								costMap.put(line0.get_ID()+ "_"+ line0.getM_AttributeSetInstance_ID(),costs0);
								bomCost = bomCost.add(costs0);
							}
							
						}  
						else
						{
						// get cost of children
							MCostDetail cd0 = MCostDetail.getProduction(as, line0.getM_Product_ID(), line0.getM_AttributeSetInstance_ID(),
									line0.get_ID(), getTrxName());
							BigDecimal costs0;
							if (cd0 != null) 
							{
								costs0 = cd0.getAmt();
							} 
							else 
							{
								costs0 = line0.getProductCosts(as, line0.getAD_Org_ID(), false);
							}
							costMap.put(line0.get_ID()+ "_"+ line0.getM_AttributeSetInstance_ID(),costs0);
							bomCost = bomCost.add(costs0);
						}
					}
				}
				
				qtyProduced = manipulateQtyProduced (mQtyProduced, endProLine, prod.isUseProductionPlan(), null);
				if (line.getQty().compareTo(qtyProduced) != 0) 
				{
					BigDecimal factor = line.getQty().divide(qtyProduced, 12, RoundingMode.HALF_UP);
					bomCost = bomCost.multiply(factor);
				}
				
				if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
				{
					//post roll-up  
					fl = fact.createLine(line, 
							line.getAccount(ProductCost.ACCTTYPE_P_Asset, as),
							as.getC_Currency_ID(), bomCost.negate().setScale(stdPrecision, RoundingMode.HALF_UP));
					if (fl == null) 
					{ 
						p_Error = "Couldn't post roll-up " + line.getLine() + " - " + line; 
						return null; 
					}
					fl.setQty(qtyProduced);				
				} 
				else if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod))
				{					
					BigDecimal variance = costs.subtract(bomCost.negate()).setScale(stdPrecision, RoundingMode.HALF_UP);
					// only post variance if it's not zero 
					if (variance.signum() != 0) 
					{
						//post variance 
						fl = fact.createLine(line, 
								line.getAccount(ProductCost.ACCTTYPE_P_RateVariance, as),
								as.getC_Currency_ID(), variance.negate()); 
						if (fl == null) 
						{ 
							p_Error = "Couldn't post variance " + line.getLine() + " - " + line; 
							return null; 
						}
						fl.setQty(Env.ZERO);
					}
				}
			}
			// end MZ

			//  Inventory       DR      CR
			if (!(line.isProductionBOM() && MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel)))
			{
				BigDecimal factLineAmt = costs;
				if (line.isProductionBOM() && !(MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)))
				{
					factLineAmt = bomCost.negate();
				}
				fl = fact.createLine(line,
					line.getAccount(ProductCost.ACCTTYPE_P_Asset, as),
					as.getC_Currency_ID(), factLineAmt.setScale(stdPrecision, RoundingMode.HALF_UP));
				if (fl == null)
				{
					p_Error = "No Costs for Line " + line.getLine() + " - " + line;
					return null;
				}
				fl.setM_Locator_ID(line.getM_Locator_ID());
				fl.setQty(line.getQty());
			}

			//	Cost Detail
			String description = line.getDescription();
			if (description == null)
				description = "";
			if (line.isProductionBOM())
				description += "(*)";
			if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel)) 
			{
				if (line.isProductionBOM())
				{
					int Ref_CostDetail_ID = 0;
					if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
					{
						MCostDetail cd = MCostDetail.getProduction(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
								line.getReversalLine_ID(), 0, getTrxName());
						if (cd != null)
							Ref_CostDetail_ID = cd.getM_CostDetail_ID();
					}
					if (!MCostDetail.createProduction(as, line.getAD_Org_ID(),
							line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.get_ID(), 0,
							bomCost.negate(), qtyProduced,
							description, line.getDateAcct(), Ref_CostDetail_ID, getTrxName()))
					 {
						 p_Error = "Failed to create cost detail record";
						 return null;
					 }
				}
				else if (line.getM_AttributeSetInstance_ID() == 0 && (mas!=null && mas.length> 0 ))
				{
					 for (int j = 0; j < mas.length; j++)
					 {
						MProductionLineMA ma = mas[j];
						BigDecimal maCost = costMap.get(line.get_ID()+ "_"+ ma.getM_AttributeSetInstance_ID());		
						int Ref_CostDetail_ID = 0;
						if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
						{
							MCostDetail cd = MCostDetail.getProduction(as, line.getM_Product_ID(), ma.getM_AttributeSetInstance_ID(),
									line.getReversalLine_ID(), 0, getTrxName());
							if (cd != null)
								Ref_CostDetail_ID = cd.getM_CostDetail_ID();
						}
						if (!MCostDetail.createProduction(as, line.getAD_Org_ID(),
								line.getM_Product_ID(), ma.getM_AttributeSetInstance_ID(),
								line.get_ID(), 0,
								maCost, ma.getMovementQty(),
								description, line.getDateAcct(), Ref_CostDetail_ID, getTrxName()))
						{
							p_Error = "Failed to create cost detail record";
							return null;
						}
					 }
				 } 
				 else
				 {
					 int Ref_CostDetail_ID = 0;
					 if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
					 {
						 MCostDetail cd = MCostDetail.getProduction(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
								 line.getReversalLine_ID(), 0, getTrxName());
						 if (cd != null)
							 Ref_CostDetail_ID = cd.getM_CostDetail_ID();
					 }
					 if (!MCostDetail.createProduction(as, line.getAD_Org_ID(),
							line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.get_ID(), 0,
							costs, line.getQty(),
							description, line.getDateAcct(), Ref_CostDetail_ID, getTrxName()))
					 {
						 p_Error = "Failed to create cost detail record";
						 return null;
					 } 
				 }
			} 
			else
			{		
				if (line.isProductionBOM() && !(MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)))
				{
					int Ref_CostDetail_ID = 0;
					if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
					{
						MCostDetail cd = MCostDetail.getProduction(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
								line.getReversalLine_ID(), 0, getTrxName());
						if (cd != null)
							Ref_CostDetail_ID = cd.getM_CostDetail_ID();
					}
					if (!MCostDetail.createProduction(as, line.getAD_Org_ID(),
							line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
							line.get_ID(), 0,
							bomCost.negate(), line.getQty(),
							description, line.getDateAcct(), Ref_CostDetail_ID, getTrxName()))
						{
							p_Error = "Failed to create cost detail record";
							return null;
						}
				}
				else
				{
					int Ref_CostDetail_ID = 0;
					if (line.getReversalLine_ID() > 0 && line.get_ID() > line.getReversalLine_ID())
					{
						MCostDetail cd = MCostDetail.getProduction(as, line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
								line.getReversalLine_ID(), 0, getTrxName());
						if (cd != null)
							Ref_CostDetail_ID = cd.getM_CostDetail_ID();
					}
					if (!MCostDetail.createProduction(as, line.getAD_Org_ID(),
						line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
						line.get_ID(), 0,
						costs, line.getQty(),
						description, line.getDateAcct(), Ref_CostDetail_ID, getTrxName()))
					{
						p_Error = "Failed to create cost detail record";
						return null;
					}
				}
			}
			*/
		}
		//
		ArrayList<Fact> facts = new ArrayList<Fact>();
		facts.add(fact);
		return facts;
	}   //  createFact
	//
	//##################### Start: T20 ##################

	/**
	 * @param productionLine
	 * @return false if error
	 */
	public boolean createCostDetail(X_M_ProductionLine productionLine) {
		DocLine line = null;
		for (int i = 0; i < p_lines.length; i++) {
			if (p_lines[i].get_ID() == productionLine.getM_ProductionLine_ID()) {
				line = p_lines[i];
				break;
			}
		}
		if (line == null)
			return false;

		for (int i = 0; i < m_ass.length; i++) {
			// if acct schema has "only" org, skip
			boolean skip = false;
			if (m_ass[i].getAD_OrgOnly_ID() != 0) {
				if (m_ass[i].getOnlyOrgs() == null)
					m_ass[i].setOnlyOrgs(MReportTree.getChildIDs(getCtx(), 0,
							MAcctSchemaElement.ELEMENTTYPE_Organization, m_ass[i].getAD_OrgOnly_ID()));

				// Header Level Org
				skip = m_ass[i].isSkipOrg(getAD_Org_ID());
				// Line Level Org
				skip = m_ass[i].isSkipOrg(line.getAD_Org_ID());
			}
			if (skip)
				continue;

			// create if needed
			MCostDetail cd = getOrCreate(m_ass[i], line);
			if (cd == null)
				return false;
		}
		return true;
	}

	public MCostDetail getOrCreate(MAcctSchema as, DocLine line) {
		// create if needed
		MCostDetail cd = MCostDetail.get(getCtx(), "M_ProductionLine_ID=?", line.get_ID(),
				line.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), getTrxName());
		if (cd != null)
			return cd;

		BigDecimal cost = getLineCost(as, line);
		if (!createCostDetail(as, line, cost)) {
			return null;
		} else {
			cd = MCostDetail.get(getCtx(), "M_ProductionLine_ID=?", line.get_ID(), line.getM_AttributeSetInstance_ID(),
					as.getC_AcctSchema_ID(), getTrxName());
			return cd;
		}
	}

	/**
	 * @param as
	 * @param line
	 * @return line cost
	 */
	public BigDecimal getLineCost(MAcctSchema as, DocLine line) {
		BigDecimal costs;
		if (line.isProductionBOM()) {
			// Get BOM Cost - Sum of individual lines
			BigDecimal bomCost = Env.ZERO;
			for (int ii = 0; ii < p_lines.length; ii++) {
				DocLine line0 = p_lines[ii];
				if (line0.getM_ProductionPlan_ID() != line.getM_ProductionPlan_ID())
					continue;
				if (!line0.isProductionBOM()) {
					MCostDetail cd = getOrCreate(as, line0);
					if (cd == null)
						/// throw new AdempiereException("Failed to create cost detail record for line "
						/// + line0.getLine() + " - " + line0);
						throw new AdempiereException(
								"Current cost Qty/Rate is already -ve or will become -ve after this transaction for line: "
										+ line0.getLine() + ", Product code: " + line0.getProduct().getValue()
										+ " - AD_Org_ID: " + line0.getAD_Org_ID());
					bomCost = bomCost.add(cd.getAmt());
				}
			}
			costs = bomCost.negate();
			// [ 1965015 ] Posting not balanced when is producing more than 1 product -
			// Globalqss 2008/06/26
			X_M_ProductionPlan mpp = new X_M_ProductionPlan(getCtx(), line.getM_ProductionPlan_ID(), getTrxName());
			if (line.getQty() != mpp.getProductionQty()) {
				// if the line doesn't correspond with the whole qty produced then apply prorate
				// costs = costs * line_qty / production_qty
				costs = costs.multiply(line.getQty());
				// costs = costs.divide(mpp.getProductionQty(), as.getCostingPrecision(),
				// RoundingMode.HALF_UP);
				costs = costs.divide(mpp.getProductionQty(), as.getCostingPrecision(), BigDecimal.ROUND_HALF_UP); // by
																													// ayesha
																													// for
																													// std
																													// cost

			}
		} else
			costs = line.getProductCosts(as, line.getAD_Org_ID(), false);

		return costs;
	}

	/**
	 *
	 * @param as
	 * @param line
	 * @param costs
	 * @return false if error
	 */
	public boolean createCostDetail(MAcctSchema as, DocLine line, BigDecimal costs) {
		String description = line.getDescription();
		if (description == null)
			description = "";
		if (line.isProductionBOM())
			description += "(*)";
		BigDecimal otherCost = Env.ZERO;
		if (isHasOtherCost(line)) {
			BigDecimal t = costs;
			costs = line.getOtherCosts(as, getTrxName(), costs); // call from DocLine which is customise in docline.ja
			otherCost = costs.subtract(t);
			/**
			 * Code add by shyamal 03-04-13 with repostProduction process no overhead value
			 * will add when year bellow 2013, from 2013 onward over value will add, if
			 * percent value is exist in m_repostproductprice table then percent will
			 * calculate with this otherwise take default from MCost percent value
			 */
			int year = getDateDoc().getYear() + 1900;
			if (year < 2013) {
				costs = costs.subtract(otherCost);
				otherCost = Env.ZERO;
			}
		}
		boolean b = MCostDetail.createProduction(as, line.getAD_Org_ID(), line.getM_Product_ID(),
				line.getM_AttributeSetInstance_ID(), line.get_ID(), 0, costs, line.getQty(), description, getTrxName());
		if (b && otherCost.signum() != 0) {
			MCostDetail cd = MCostDetail.get(getCtx(), "M_ProductionLine_ID=?", line.get_ID(),
					line.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), getTrxName());
			cd.setOtherCost(otherCost);
			cd.save();
		}
		return b;
	}

	private boolean isHasOtherCost(DocLine line) {
		X_M_ProductionPlan mpp1 = new X_M_ProductionPlan(getCtx(), line.getM_ProductionPlan_ID(), getTrxName());
		MProduction m_MProduction = new MProduction(getCtx(), mpp1.getM_Production_ID(), getTrxName());
		String productionName = "";
		int checkValue = 1;
		/**
		 * Rifat added when ZeroDaysproductionother cost not needed
		 */
		try {
			String prodName = m_MProduction.getName();

			if (prodName.startsWith("ZeroDaysproduction") || prodName.startsWith("NotOtherCostInproduction")) {
				return false;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		// Rifat End

		try {
			productionName = mpp1.getM_Production().getName();
			System.out.println("productionName()::" + productionName);

			if (!productionName.equals("") && productionName.startsWith("R999")) {
				System.out.println("Reverse9999999999999999999999999999999999999999999999999999999999999999999999");
				checkValue = -1;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		if (line.getQty().signum() == checkValue) {
			return true;
		} else {
			return false;
		}
	}

	// ##################### End: T20 ####################

	// ============by ayesha for std cost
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

	private List<MCostDetail> getCostDetails(DocLine line) {
		m_costDetails = null;
		String whereClause = MCostDetail.COLUMNNAME_M_ProductionLine_ID + "=?";
		m_costDetails = new Query(getCtx(), MCostDetail.Table_Name, whereClause, getTrxName())
				.setParameters(new Object[] { line.get_ID() }).setOrderBy(MCostDetail.COLUMNNAME_M_CostDetail_ID)
				.list();

		return m_costDetails;
	}

	private List<MCostDetail> m_costDetails = null;

	public static int getC_ValidCombination(int costElementData_ID, MAcctSchema as, String trxName) {
		int costclearing_acct = 0;
		String sql = " SELECT costclearing_acct FROM  M_CostElement_Acct "
				+ " WHERE  m_costElement_ID=? AND C_AcctSchema_ID=? AND AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, costElementData_ID);
			pstmt.setInt(2, as.getC_AcctSchema_ID());
			pstmt.setInt(3, as.getAD_Client_ID());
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
	// end
}   //  Doc_Production
