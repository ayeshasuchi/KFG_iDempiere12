/***********************************************************************
 * This file is part of iDempiere ERP Open Source                      *
 * http://www.idempiere.org                                            *
 *                                                                     *
 * Copyright (C) Contributors                                          *
 *                                                                     *
 * This program is free software; you can redistribute it and/or       *
 * modify it under the terms of the GNU General Public License         *
 * as published by the Free Software Foundation; either version 2      *
 * of the License, or (at your option) any later version.              *
 *                                                                     *
 * This program is distributed in the hope that it will be useful,     *
 * but WITHOUT ANY WARRANTY; without even the implied warranty of      *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the        *
 * GNU General Public License for more details.                        *
 *                                                                     *
 * You should have received a copy of the GNU General Public License   *
 * along with this program; if not, write to the Free Software         *
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston,          *
 * MA 02110-1301, USA.                                                 *
 **********************************************************************/
package org.compiere.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Util;

/**
 * Production line model
 */
public class MProductionLine extends X_M_ProductionLine {
	/**
	 * generated serial id
	 */
	private static final long serialVersionUID = 3720901152312853611L;

	protected MProduction productionParent;

    /**
     * UUID based Constructor
     * @param ctx  Context
     * @param M_ProductionLine_UU  UUID key
     * @param trxName Transaction
     */
    public MProductionLine(Properties ctx, String M_ProductionLine_UU, String trxName) {
        super(ctx, M_ProductionLine_UU, trxName);
		if (Util.isEmpty(M_ProductionLine_UU))
			setInitialDefaults();
    }

	/**
	 * 	Standard Constructor
	 *	@param ctx ctx
	 *	@param M_ProductionLine_ID id
	 */
	public MProductionLine (Properties ctx, int M_ProductionLine_ID, String trxName)
	{
		this (ctx, M_ProductionLine_ID, trxName, (String[]) null);
	}	// MProductionLine

	/**
	 * @param ctx
	 * @param M_ProductionLine_ID
	 * @param trxName
	 * @param virtualColumns
	 */
	public MProductionLine(Properties ctx, int M_ProductionLine_ID, String trxName, String... virtualColumns) {
		super(ctx, M_ProductionLine_ID, trxName, virtualColumns);
		if (M_ProductionLine_ID == 0)
			setInitialDefaults();
	}

	/**
	 * Set the initial defaults for a new record
	 */
	private void setInitialDefaults() {
		setLine (0);
		setM_AttributeSetInstance_ID (0);
		setM_ProductionLine_ID (0);
		setM_Production_ID (0);
		setMovementQty (Env.ZERO);
		setProcessed (false);
	}

	/**
	 * @param ctx
	 * @param rs
	 * @param trxName
	 */
	public MProductionLine (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	MProductionLine
	
	/**
	 * Parent Constructor
	 * @param header
	 */
	public MProductionLine( MProduction header ) {
		super( header.getCtx(), 0, header.get_TrxName() );
		setM_Production_ID( header.get_ID());
		setAD_Client_ID(header.getAD_Client_ID());
		setAD_Org_ID(header.getAD_Org_ID());
		productionParent = header;
	}
	
	/**
	 * @param header
	 */
	public MProductionLine( MProductionPlan header ) {
		super( header.getCtx(), 0, header.get_TrxName() );
		setM_ProductionPlan_ID( header.get_ID());
		setAD_Client_ID(header.getAD_Client_ID());
		setAD_Org_ID(header.getAD_Org_ID());
	}
	
	/**
	 * Create material transactions
	 * @param date
	 * @param mustBeStocked true to verify on hand quantity
	 * @return "" for success, error message if failed
	 */
	public String createTransactions(Timestamp date, boolean mustBeStocked) {
		int reversalId = getProductionReversalId ();
		if (reversalId <= 0  )
		{
			// delete existing ASI records
			int deleted = deleteMA();
			if (log.isLoggable(Level.FINE))log.log(Level.FINE, "Deleted " + deleted + " attribute records ");
		}
		MProduct prod = new MProduct(getCtx(), getM_Product_ID(), get_TrxName());
		if (log.isLoggable(Level.FINE))log.log(Level.FINE,"Loaded Product " + prod.toString());
		
		if ( !prod.isStocked() || prod.getProductType().compareTo(MProduct.PRODUCTTYPE_Item ) != 0 )  {
			// no need to do any movements
			if (log.isLoggable(Level.FINE))log.log(Level.FINE, "Production Line " + getLine() + " does not require stock movement");
			return "";
		}
		StringBuilder errorString = new StringBuilder();
		
		MAttributeSetInstance asi = new MAttributeSetInstance(getCtx(), getM_AttributeSetInstance_ID(), get_TrxName());
		I_M_AttributeSet attributeset = prod.getM_AttributeSet_ID() > 0 ? MAttributeSet.get(prod.getM_AttributeSet_ID()) : null;
		boolean isAutoGenerateLot = false;
		if (attributeset != null)
			isAutoGenerateLot = attributeset.isAutoGenerateLot();		
		String asiString = asi.get_ID() > 0 ? asi.getDescription() : "";
		if ( asiString == null )
			asiString = "";
		
		if (log.isLoggable(Level.FINEST))	log.log(Level.FINEST, "asi Description is: " + asiString);
		// create transactions for finished goods
		if ( getM_Product_ID() == getEndProduct_ID()) {
			if (reversalId <= 0  && isAutoGenerateLot && getM_AttributeSetInstance_ID() == 0)
			{
				asi = MAttributeSetInstance.generateLot(getCtx(), (MProduct)getM_Product(), get_TrxName());
				setM_AttributeSetInstance_ID(asi.getM_AttributeSetInstance_ID());
			} 
			Timestamp dateMPolicy = date;
			if(getM_AttributeSetInstance_ID()>0){
				Timestamp t = MStorageOnHand.getDateMaterialPolicy(getM_Product_ID(), getM_AttributeSetInstance_ID(), getM_Locator_ID(), get_TrxName());
				if (t != null)
					dateMPolicy = t;
			}
			
			dateMPolicy = Util.removeTime(dateMPolicy);
			//for reversal, keep the ma copy from original trx
			if (reversalId <= 0  ) 
			{
				MProductionLineMA lineMA = new MProductionLineMA( this,
						asi.get_ID(), getMovementQty(),dateMPolicy);
				if ( !lineMA.save(get_TrxName()) ) {
					log.log(Level.SEVERE, "Could not save MA for " + toString());
					errorString.append("Could not save MA for " + toString() + "\n" );
				}
			}
			MTransaction matTrx = new MTransaction (getCtx(), getAD_Org_ID(), 
					"P+", 
					getM_Locator_ID(), getM_Product_ID(), asi.get_ID(), 
					getMovementQty(), date, get_TrxName());
			matTrx.setM_ProductionLine_ID(get_ID());
			if ( !matTrx.save(get_TrxName()) ) {
				log.log(Level.SEVERE, "Could not save transaction for " + toString());
				errorString.append("Could not save transaction for " + toString() + "\n");
			}
			MStorageOnHand storage = MStorageOnHand.getCreate(getCtx(), getM_Locator_ID(),
					getM_Product_ID(), asi.get_ID(),dateMPolicy, get_TrxName());
			storage.addQtyOnHand(getMovementQty());
			if (log.isLoggable(Level.FINE))log.log(Level.FINE, "Created finished goods line " + getLine());
			
			//===ayesha for std cost
			/**
			 *****Rifat********CNV-0001******Added*********
			 * Rifat added for std costing
			 *  15 jan 2019
			 */
			createCostDetail(matTrx);
			/****Rifat********CNV-0001******End*********/
			//end 
			
			return errorString.toString();
		}
		
		// create transactions and update stock used in production
		MStorageOnHand[] storages = MStorageOnHand.getAll( getCtx(), getM_Product_ID(),
				getM_Locator_ID(), get_TrxName(), false, 0,getM_AttributeSetInstance_ID()); //,getM_AttributeSetInstance_ID() added by sysnova
		
		MProductionLineMA lineMA = null;
		MTransaction matTrx = null;
		BigDecimal qtyToMove = getMovementQty().negate();

		if (qtyToMove.signum() > 0) {
			for (int sl = 0; sl < storages.length; sl++) {
	
				BigDecimal lineQty = storages[sl].getQtyOnHand();
				
				if (log.isLoggable(Level.FINE))log.log(Level.FINE, "QtyAvailable " + lineQty );
				if (lineQty.signum() > 0) 
				{
					if (lineQty.compareTo(qtyToMove ) > 0)
							lineQty = qtyToMove;
	
					MAttributeSetInstance slASI = storages[sl].getM_AttributeSetInstance_ID() > 0 ? new MAttributeSetInstance(getCtx(),
							storages[sl].getM_AttributeSetInstance_ID(),get_TrxName()) : null;
					String slASIString = slASI != null ? slASI.getDescription() : "";
					if (slASIString == null)
						slASIString = "";
					
					if (log.isLoggable(Level.FINEST))log.log(Level.FINEST,"slASI-Description =" + slASIString);
						
					if (asi.getM_AttributeSet_ID() == 0 || slASIString.equals(asiString))  
					//storage matches specified ASI or is a costing asi (inc. 0)
				    // This process will move negative stock on hand quantities
					{
						lineMA = MProductionLineMA.get(this,storages[sl].getM_AttributeSetInstance_ID(),storages[sl].getDateMaterialPolicy());
						lineMA.setMovementQty(lineMA.getMovementQty().add(lineQty.negate()));
						if ( !lineMA.save(get_TrxName()) ) {
							log.log(Level.SEVERE, "Could not save MA for " + toString());
							errorString.append("Could not save MA for " + toString() + "\n" );
						} else {
							if (log.isLoggable(Level.FINE))log.log(Level.FINE, "Saved MA for " + toString());
						}
						matTrx = new MTransaction (getCtx(), getAD_Org_ID(), 
								"P-", 
								getM_Locator_ID(), getM_Product_ID(), lineMA.getM_AttributeSetInstance_ID(), 
								lineQty.negate(), date, get_TrxName());
						matTrx.setM_ProductionLine_ID(get_ID());
						if ( !matTrx.save(get_TrxName()) ) {
							log.log(Level.SEVERE, "Could not save transaction for " + toString());
							errorString.append("Could not save transaction for " + toString() + "\n");
						} else {
							if (log.isLoggable(Level.FINE))log.log(Level.FINE, "Saved transaction for " + toString());
						}
						DB.getDatabase().forUpdate(storages[sl], 120);
						storages[sl].addQtyOnHand(lineQty.negate());
						qtyToMove = qtyToMove.subtract(lineQty);
						if (log.isLoggable(Level.FINE))log.log(Level.FINE, getLine() + " Qty moved = " + lineQty + ", Remaining = " + qtyToMove );
					}
				}
				
				if ( qtyToMove.signum() == 0 )			
					break;
				
			} // for available storages
		}
		else if (qtyToMove.signum() < 0 )
		{
		
			MClientInfo m_clientInfo = MClientInfo.get(getCtx(), getAD_Client_ID(), get_TrxName());
			MAcctSchema acctSchema = new MAcctSchema(getCtx(), m_clientInfo.getC_AcctSchema1_ID(), get_TrxName());				
			if (asi.get_ID() == 0 && MAcctSchema.COSTINGLEVEL_BatchLot.equals(prod.getCostingLevel(acctSchema)) )
			{
				//add quantity to last attributesetinstance
				String sqlWhere = "M_Product_ID=? AND M_Locator_ID=? AND M_AttributeSetInstance_ID > 0 ";
				MStorageOnHand storage = new Query(getCtx(), MStorageOnHand.Table_Name, sqlWhere, get_TrxName())
						.setParameters(getM_Product_ID(), getM_Locator_ID())
						.setOrderBy(MStorageOnHand.COLUMNNAME_DateMaterialPolicy+" DESC,"+ MStorageOnHand.COLUMNNAME_M_AttributeSetInstance_ID +" DESC")
						.first();
			
				if (storage != null)
				{
					setM_AttributeSetInstance_ID(storage.getM_AttributeSetInstance_ID());
					asi = new MAttributeSetInstance(getCtx(), storage.getM_AttributeSetInstance_ID(), get_TrxName());
					asiString = asi.get_ID() > 0 ? asi.getDescription() : "";
				} 
				else
				{	
					String costingMethod = prod.getCostingMethod(acctSchema);
					StringBuilder localWhereClause = new StringBuilder("M_Product_ID =?" )
							.append(" AND C_AcctSchema_ID=?")
							.append(" AND ce.CostingMethod = ? ")
							.append(" AND CurrentCostPrice <> 0 ");
						MCost cost = new Query(getCtx(),I_M_Cost.Table_Name,localWhereClause.toString(),get_TrxName())
						.setParameters(getM_Product_ID(), acctSchema.get_ID(), costingMethod)
						.addJoinClause(" INNER JOIN M_CostElement ce ON (M_Cost.M_CostElement_ID =ce.M_CostElement_ID ) ")
						.setOrderBy("Updated DESC")
						.first();
					if (cost != null)
					{
						setM_AttributeSetInstance_ID(cost.getM_AttributeSetInstance_ID());
						asi = new MAttributeSetInstance(getCtx(), cost.getM_AttributeSetInstance_ID(), get_TrxName());
						asiString = asi.getDescription();
						
					} 
					else
					{
						log.log(Level.SEVERE, "Cannot retrieve cost of Product r " + prod.toString());
						errorString.append( "Cannot retrieve cost of Product " +prod.toString() ) ;
					}

				}			
			
			}
		}
				
		if ( !( qtyToMove.signum() == 0) ) {
			if (mustBeStocked && qtyToMove.signum() > 0)
			{
				MLocator loc = new MLocator(getCtx(), getM_Locator_ID(), get_TrxName());
				errorString.append( "Insufficient qty on hand of " + prod.toString() + " at "
						+ loc.toString() + "\n");
			}
			else
			{
				MStorageOnHand storage = MStorageOnHand.getCreate(Env.getCtx(), getM_Locator_ID(), getM_Product_ID(),
						asi.get_ID(), date, get_TrxName(), true);
				
				BigDecimal lineQty = qtyToMove;
				MAttributeSetInstance slASI = storage.getM_AttributeSetInstance_ID() > 0 
						? new MAttributeSetInstance(getCtx(), storage.getM_AttributeSetInstance_ID(),get_TrxName()) : null;
				String slASIString = slASI != null ? slASI.getDescription() : "";
				if (slASIString == null)
					slASIString = "";
				
				if (log.isLoggable(Level.FINEST))log.log(Level.FINEST,"slASI-Description =" + slASIString);
					
				if (asi.getM_AttributeSet_ID() == 0 || slASIString.compareTo(asiString) == 0)  
				//storage matches specified ASI or is a costing asi (inc. 0)
			    // This process will move negative stock on hand quantities
				{
					lineMA = MProductionLineMA.get(this,storage.getM_AttributeSetInstance_ID(),storage.getDateMaterialPolicy());
					lineMA.setMovementQty(lineMA.getMovementQty().add(lineQty.negate()));
					
					if ( !lineMA.save(get_TrxName()) ) {
						log.log(Level.SEVERE, "Could not save MA for " + toString());
						errorString.append("Could not save MA for " + toString() + "\n" );
					} else {
						if (log.isLoggable(Level.FINE))log.log(Level.FINE, "Saved MA for " + toString());
					}
					matTrx = new MTransaction (getCtx(), getAD_Org_ID(), 
							"P-", 
							getM_Locator_ID(), getM_Product_ID(), asi.get_ID(), 
							lineQty.negate(), date, get_TrxName());
					matTrx.setM_ProductionLine_ID(get_ID());
					if ( !matTrx.save(get_TrxName()) ) {
						log.log(Level.SEVERE, "Could not save transaction for " + toString());
						errorString.append("Could not save transaction for " + toString() + "\n");
					} else {
						if (log.isLoggable(Level.FINE))log.log(Level.FINE, "Saved transaction for " + toString());
					}
					storage.addQtyOnHand(lineQty.negate());
					qtyToMove = qtyToMove.subtract(lineQty);
					if (log.isLoggable(Level.FINE))log.log(Level.FINE, getLine() + " Qty moved = " + lineQty + ", Remaining = " + qtyToMove );
				} else {
					errorString.append( "Storage doesn't match ASI " + prod.toString() + " / "
							+ slASIString + " vs. " + asiString + "\n");
				}
				
			}
			
		}
			
		//====ayesha for std cost
		/**
		 *****Rifat********CNV-0001******Added*********
		 * Rifat added for std costing
		 *  15 jan 2019
		 */
		createCostDetail(matTrx);
		/****Rifat********CNV-0001******End*********/
		//end 
		
				
		return errorString.toString();
		
	}

	/**
	 * @return end product id (from production or production plan)
	 */
	protected int getEndProduct_ID() {
		if (productionParent != null) {
			return productionParent.getM_Product_ID();
		} else if (getM_Production_ID() > 0) {
			return getM_Production().getM_Product_ID();
		} else {
			return getM_ProductionPlan().getM_Product_ID();
		}
	}

	/**
	 * Delete M_ProductionLineMA records
	 * @return number of records deleted
	 */
	protected int deleteMA() {
		String sql = "DELETE FROM M_ProductionLineMA WHERE M_ProductionLine_ID = " + get_ID();
		int count = DB.executeUpdateEx( sql, get_TrxName() );
		return count;
	}

	@Override
	public String toString() {
		if ( getM_Product_ID() == 0 )
			return ("No product defined for production line " + getLine());
		MProduct product = new MProduct(getCtx(),getM_Product_ID(), get_TrxName());
		return ( "Production line:" + getLine() + " -- " + getMovementQty() + " of " + product.getValue());
	}

	@Override
	protected boolean beforeSave(boolean newRecord) 
	{
		if (productionParent == null && getM_Production_ID() > 0)
			productionParent = new MProduction(getCtx(), getM_Production_ID(), get_TrxName());

		if (getM_Production_ID() > 0) 
		{
			if (newRecord && productionParent.isProcessed()) {
				log.saveError("ParentComplete", Msg.translate(getCtx(), "M_Production_ID"));
				return false;
			}
			// Set IsEndProduct flag
			if ( productionParent.getM_Product_ID() == getM_Product_ID() && productionParent.getProductionQty().signum() == getMovementQty().signum())
				setIsEndProduct(true);
			else 
				setIsEndProduct(false);
		} 
		else 
		{
			I_M_ProductionPlan plan = getM_ProductionPlan();
			MProduction prod = new MProduction(getCtx(), plan.getM_Production_ID(), get_TrxName());
			if (newRecord && prod.isProcessed()) {
				log.saveError("ParentComplete", Msg.translate(getCtx(), "M_Production_ID"));
				return false;
			}
			// Set IsEndProduct flag
			if (plan.getM_Product_ID() == getM_Product_ID() && plan.getProductionQty().signum() == getMovementQty().signum())
				setIsEndProduct(true);
			else 
				setIsEndProduct(false);
		}
		
		// Create quality test results for end product with ASI
		if ( isEndProduct() && getM_AttributeSetInstance_ID() != 0 )
		{
			String where = "M_QualityTest_ID IN (SELECT M_QualityTest_ID " +
			"FROM M_Product_QualityTest WHERE M_Product_ID=?) " +
			"AND M_QualityTest_ID NOT IN (SELECT M_QualityTest_ID " +
			"FROM M_QualityTestResult WHERE M_AttributeSetInstance_ID=?)";

			List<MQualityTest> tests = new Query(getCtx(), MQualityTest.Table_Name, where, get_TrxName())
			.setOnlyActiveRecords(true).setParameters(getM_Product_ID(), getM_AttributeSetInstance_ID()).list();
			// create quality control results
			for (MQualityTest test : tests)
			{
				test.createResult(getM_AttributeSetInstance_ID());
			}
		}
		
		// Update movement quantity for non end product line
		if ( !isEndProduct() )
		{
			//setMovementQty(getQtyUsed().negate()); //blocked by Ayesha 11/06/2020, it sets movementqty to zero, bcz we don't provide QtyUsed
		}
		
		return true;
	}
	
	@Override
	protected boolean beforeDelete() {		
		deleteMA();
		return true;
	}

	/**
	 * 	Get Reversal_ID of parent production
	 *	@return Reversal_ID
	 */
	public int getProductionReversalId() {
		if (getM_Production_ID() > 0)
			return DB.getSQLValueEx(get_TrxName(), "SELECT Reversal_ID FROM M_Production WHERE M_Production_ID=?", getM_Production_ID());
		else
			return DB.getSQLValueEx(get_TrxName(), "SELECT p.Reversal_ID FROM M_ProductionPlan pp INNER JOIN M_Production p ON (pp.M_Production_ID = p.M_Production_ID) WHERE pp.M_ProductionPlan_ID=?", getM_ProductionPlan_ID());
	}

	/**
	 * @return array of MProductionLineMA
	 */
	public MProductionLineMA[] getLineMAs() {
		ArrayList<MProductionLineMA> list = new ArrayList<MProductionLineMA>();
		
		String sql = "SELECT pl.M_ProductionLine_ID, pl,M_AttributeSetInstance_ID , pl.MovementQty, pl.DateMaterialPolicy "
			+ "FROM M_ProductionLineMA pl "
			+ "WHERE pl.M_ProductionLine_ID = ?";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			pstmt.setInt(1, get_ID());			
			rs = pstmt.executeQuery();
			while (rs.next())
				list.add( new MProductionLineMA( this, rs.getInt(2), rs.getBigDecimal(3), rs.getTimestamp(4) ) );	
		}
		catch (SQLException ex)
		{
			throw new AdempiereException("Unable to load production lines", ex);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		MProductionLineMA[] retValue = new MProductionLineMA[list.size()];
		list.toArray(retValue);
		return retValue;
	}
	
	//
	
	//==ayesha for std cost
	
	/**
	 * ****Rifat********CNV-0001******Start*********
	 */
	public void createCostDetail ( MTransaction mtrx)
	{
		MProductionLine model=new MProductionLine(getCtx(), getM_ProductionLine_ID(), get_TrxName());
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
				
				//****Added********SL-0001******Added*********
				//Added 05 Dec 2018
				BigDecimal price = Env.ZERO;
				MCostElement el=new MCostElement(mtrx.getCtx(), element.get_ID(), get_TrxName());
				price = getProductActualCostPrice(model, product, as, element, get_TrxName());
				if(price.signum()==0)
					continue;
				/*
				if(el.getName().compareTo("Material")==0){
					price = getProductActualCostPrice(model, product, as, element, get_TrxName());
					int FOb_element_ID=getUsageVariancID(model, get_TrxName(),"Factory Overhead Absorption");
					MCostElement element1=new MCostElement(mtrx.getCtx(), FOb_element_ID, get_TrxName());
					BigDecimal otherCost=getProductActualCostPricell(model, product, as, element1, get_TrxName());
					price=price.add(otherCost);
				}
				else{
					price = getProductActualCostPriceFOB(model, product, as, element, get_TrxName());
				}*/
				
				final BigDecimal amt = roundCost(price.multiply(qty), as.getC_AcctSchema_ID());
				//
				// Create / Update Cost Detail
				MCostDetail cd = getCostDetail(model, mtrx ,as, element.get_ID());;
				if (cd == null)		//	createNew
				{	
					cd = new MCostDetail (as, mtrx.getAD_Org_ID(), 
							mtrx.getM_Product_ID(), mtrx.getM_AttributeSetInstance_ID(), 
							element.get_ID(),
							amt,
							qty,
							model.getDescription(),
							mtrx.getMovementDate(), 0, //for DateAcct mandatory in MCostDetails@Ayesha@26April2026
							get_TrxName());
					cd.setM_ProductionLine_ID(model.get_ID());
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
		if(mtrx.getMovementQty().signum()==-1)//only issue product
			FindIssueVariance(mtrx);
	}
	private void FindIssueVariance( MTransaction mtrx)
	{
		MCostVariance mCostVariance=new MCostVariance (getCtx(), 0, get_TrxName());	
		ArrayList VarianceData=mCostVariance.findVariance(mtrx.getAD_Org_ID(), mtrx.getM_Product_ID(),mtrx.getM_AttributeSetInstance_ID(), get_TrxName());
		for (int ii = 0; ii < VarianceData.size(); ii++){
			int aaa=mtrx.getM_ProductionLine_ID();
			Vector vLine=(Vector)VarianceData.get(ii);
			int T_costVariance_ID  = ((Integer)vLine.get(0)).intValue();
			if(T_costVariance_ID<1){
				continue;
			}
			int M_CostElement_ID  = ((Integer)vLine.get(1)).intValue();
			BigDecimal currentqty=(BigDecimal)vLine.get(2);
			BigDecimal currentcostprice=(BigDecimal)vLine.get(3);
			BigDecimal costvarianceQty=Env.ZERO;
			BigDecimal updatedcurrentcostprice=(BigDecimal)vLine.get(3);
			/**
			 * Rifat Added 02 Sep 2019
			 * Make CostVariancedetail Average
			 */
			BigDecimal balance=currentqty.add(mtrx.getMovementQty());
			if(balance.signum()==-1)
			{
				BigDecimal totalCost=currentqty.multiply(currentcostprice);
				currentcostprice=totalCost.divide(mtrx.getMovementQty().abs(), 12, BigDecimal.ROUND_HALF_UP);
				costvarianceQty=currentqty.negate();
			}
			else{
				costvarianceQty=mtrx.getMovementQty();
			}
			//Rifat End 
			String retValue=mCostVariance.createCostVariancedetail (mtrx.getAD_Org_ID(),mtrx.getM_Product_ID(),mtrx.getM_AttributeSetInstance_ID(),
					mtrx.getM_ProductionLine_ID(),M_CostElement_ID,currentcostprice,mtrx.getMovementQty(),"M_ProductionLine_ID",get_TrxName(),"N","");
			if(retValue.compareTo("@OK@")!=0)
			{
				MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
				String m_processMsg = cl.getName()+" not Saved <br>"+retValue;
				throw new AdempiereException("Costing method not supported - "+m_processMsg);
			}
			retValue="";
			//locator
			retValue=mCostVariance.Savecostvariance_average(get_TrxName(), mtrx.getAD_Org_ID(),
					updatedcurrentcostprice,costvarianceQty, mtrx.getM_AttributeSetInstance_ID(),
					M_CostElement_ID, mtrx.getM_Product_ID());
			if(retValue.compareTo("@OK@")!=0){
				MCostElement cl=new MCostElement(Env.getCtx(), M_CostElement_ID, get_TrxName());
				String m_processMsg = cl.getName()+" not Saved for Org_ID="+mtrx.getAD_Org_ID()
						+ "<br>"+retValue;
				throw new AdempiereException("Costing method not supported - "+m_processMsg);
			}
		}
	}
	private void processCostDetail(MCostDetail cd)
	{
		if (!cd.isProcessed())
		{
				cd.process();
		}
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
	private Collection<MAcctSchema> getAcctSchema(PO po)
	{
		if(po == null) {
			System.out.println("test");
		}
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
	
	public String getCostingMethod()
	{
		return MCostElement.COSTINGMETHOD_StandardCosting;
	}
	
	private int deleteCostDetail(MProductionLine model, MAcctSchema as ,int M_CostElement_ID,
			int M_AttributeSetInstance_ID)
	{
		//	Delete Unprocessed zero Differences
		String sql = "DELETE  FROM  " + MCostDetail.Table_Name // FROM  added by ayesha @21Sept2026@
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
	public static BigDecimal getCurrentCost (MProduct product,int M_ASI_ID,
			MAcctSchema as, int Org_ID, int M_CostType_ID,
			String costingMethod, BigDecimal qty, int C_OrderLine_ID,
			boolean zeroCostsOK, String trxName)
		{
			BigDecimal CurrentCostPrice=Env.ZERO;
			String CostingLevel = product.getCostingLevel(as);
			if (MAcctSchema.COSTINGLEVEL_BatchLot.equals(CostingLevel))
				Org_ID = 0;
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
	private Collection<MCostElement> getCostElements(Properties ctx)
	{
		return MCostElement.getByCostingMethod(ctx, getCostingMethod());
	}
	public BigDecimal getProductActualCostPrice(MProductionLine cc, MProduct product, MAcctSchema as, MCostElement element, String trxName)
	{
		BigDecimal currentCostPrice = Env.ZERO;
		BigDecimal currentCostPricell = Env.ZERO;
		String CostingLevel = product.getCostingLevel(as);
		String sql = " SELECT "
					+" COALESCE(c.CurrentCostPrice,0), COALESCE(c.CurrentCostPriceLL,0) "
					+" FROM "
					+" M_Cost c "
					+" WHERE "
					+" c.AD_Org_ID=?"
					+" AND c.M_Product_ID=? "
					+" AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=? "
					//+" AND exists(select 1 from M_CostElement ce where ce.M_CostElement_ID = c.M_CostElement_ID and ce.isactive='Y' and ce.CostingMethod IS NULL) "
					+" AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)"
					+" AND c.M_CostElement_ID=? ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, trxName);
			//pstmt.setInt (1, product.getAD_Client_ID());
			pstmt.setInt (1, cc.getAD_Org_ID());
			pstmt.setInt (2, product.getM_Product_ID());
			pstmt.setInt (3, as.getM_CostType_ID());
			pstmt.setInt (4, as.getC_AcctSchema_ID());
			pstmt.setInt (5, product.getM_AttributeSetInstance_ID());
			pstmt.setInt (6, element.get_ID());
			rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				currentCostPrice = rs.getBigDecimal(1);
				currentCostPricell = rs.getBigDecimal(2);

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


		BigDecimal price = currentCostPrice.add(currentCostPricell);
		return roundCost(price, as.getC_AcctSchema_ID());
	}
	public BigDecimal getProductActualCostPriceFOB(MProductionLine cc, MProduct product, MAcctSchema as, MCostElement element, String trxName)
	{
		BigDecimal currentCostPrice = Env.ZERO;
		String CostingLevel = product.getCostingLevel(as);
		String sql = " SELECT "
					+" COALESCE(c.CurrentCostPrice,0) "
					+" FROM "
					+" M_Cost c "
					+" WHERE "
					+" c.AD_Org_ID=?"
					+" AND c.M_Product_ID=? "
					+" AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=? "
					//+" AND exists(select 1 from M_CostElement ce where ce.M_CostElement_ID = c.M_CostElement_ID and ce.isactive='Y' and ce.CostingMethod IS NULL) "
					+" AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)"
					+" AND c.M_CostElement_ID=? ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, trxName);
			//pstmt.setInt (1, product.getAD_Client_ID());
			pstmt.setInt (1, cc.getAD_Org_ID());
			pstmt.setInt (2, product.getM_Product_ID());
			pstmt.setInt (3, as.getM_CostType_ID());
			pstmt.setInt (4, as.getC_AcctSchema_ID());
			pstmt.setInt (5, product.getM_AttributeSetInstance_ID());
			pstmt.setInt (6, element.get_ID());
			rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				currentCostPrice = rs.getBigDecimal(1);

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


		BigDecimal price = currentCostPrice;
		return roundCost(price, as.getC_AcctSchema_ID());
	}
	protected int  getUsageVariancID(MProductionLine cc, String trxName,String name) {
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
	private MCostDetail getCostDetail(MProductionLine model, MTransaction mtrx ,MAcctSchema as, int M_CostElement_ID)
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
		return new Query(mtrx.getCtx(),MCostDetail.Table_Name, whereClause , get_TrxName())
		.setParameters(params)
		.firstOnly();
	}
	public BigDecimal getProductActualCostPricell(MProductionLine cc, MProduct product, MAcctSchema as, MCostElement element, String trxName)
	{
		BigDecimal currentCostPrice = Env.ZERO;
		BigDecimal currentCostPricell = Env.ZERO;
		String CostingLevel = product.getCostingLevel(as);
		String sql = " SELECT "
					+" COALESCE(c.CurrentCostPriceLL,0)  "
					+" FROM "
					+" M_Cost c "
					+" WHERE "
					+" c.AD_Org_ID=?"
					+" AND c.M_Product_ID=? "
					+" AND c.M_CostType_ID=? AND c.C_AcctSchema_ID=? "
					//+" AND exists(select 1 from M_CostElement ce where ce.M_CostElement_ID = c.M_CostElement_ID and ce.isactive='Y' and ce.CostingMethod IS NULL) "
					+" AND (c.M_AttributeSetInstance_ID=? OR c.M_AttributeSetInstance_ID=0)"
					+" AND c.M_CostElement_ID=? ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, trxName);
			//pstmt.setInt (1, product.getAD_Client_ID());
			pstmt.setInt (1, cc.getAD_Org_ID());
			pstmt.setInt (2, product.getM_Product_ID());
			pstmt.setInt (3, as.getM_CostType_ID());
			pstmt.setInt (4, as.getC_AcctSchema_ID());
			pstmt.setInt (5, product.getM_AttributeSetInstance_ID());
			pstmt.setInt (6, element.get_ID());
			rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				currentCostPricell = rs.getBigDecimal(1);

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


		BigDecimal price = currentCostPricell;
		return roundCost(price, as.getC_AcctSchema_ID());
	}
	/****Rifat********CNV-0001******End*********/
	
	//end 
}
