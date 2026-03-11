/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_M_AttributeSetInstance;
import org.compiere.model.I_M_Batch;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for M_BatchLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_M_BatchLine extends PO implements I_M_BatchLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20201224L;

    /** Standard Constructor */
    public X_M_BatchLine (Properties ctx, int M_BatchLine_ID, String trxName)
    {
      super (ctx, M_BatchLine_ID, trxName);
      /** if (M_BatchLine_ID == 0)
        {
			setM_BatchLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_M_BatchLine (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org 
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuffer sb = new StringBuffer ("X_M_BatchLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	public I_M_AttributeSetInstance getM_AttributeSetInstance() throws RuntimeException
    {
		return (I_M_AttributeSetInstance)MTable.get(getCtx(), I_M_AttributeSetInstance.Table_Name)
			.getPO(getM_AttributeSetInstance_ID(), get_TrxName());	}

	/** Set Attribute Set Instance.
		@param M_AttributeSetInstance_ID 
		Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID)
	{
		if (M_AttributeSetInstance_ID < 0) 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, null);
		else 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, Integer.valueOf(M_AttributeSetInstance_ID));
	}

	/** Get Attribute Set Instance.
		@return Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_M_Batch getM_Batch() throws RuntimeException
    {
		return (I_M_Batch)MTable.get(getCtx(), I_M_Batch.Table_Name)
			.getPO(getM_Batch_ID(), get_TrxName());	}

	/** Set M_Batch.
		@param M_Batch_ID M_Batch	  */
	public void setM_Batch_ID (int M_Batch_ID)
	{
		if (M_Batch_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_Batch_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_Batch_ID, Integer.valueOf(M_Batch_ID));
	}

	/** Get M_Batch.
		@return M_Batch	  */
	public int getM_Batch_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Batch_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_BatchLine.
		@param M_BatchLine_ID M_BatchLine	  */
	public void setM_BatchLine_ID (int M_BatchLine_ID)
	{
		if (M_BatchLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_BatchLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_BatchLine_ID, Integer.valueOf(M_BatchLine_ID));
	}

	/** Get M_BatchLine.
		@return M_BatchLine	  */
	public int getM_BatchLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BatchLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_BatchLine_UU.
		@param M_BatchLine_UU M_BatchLine_UU	  */
	public void setM_BatchLine_UU (String M_BatchLine_UU)
	{
		set_Value (COLUMNNAME_M_BatchLine_UU, M_BatchLine_UU);
	}

	/** Get M_BatchLine_UU.
		@return M_BatchLine_UU	  */
	public String getM_BatchLine_UU () 
	{
		return (String)get_Value(COLUMNNAME_M_BatchLine_UU);
	}

	public org.compiere.model.I_M_Movement getM_Movement() throws RuntimeException
    {
		return (org.compiere.model.I_M_Movement)MTable.get(getCtx(), org.compiere.model.I_M_Movement.Table_Name)
			.getPO(getM_Movement_ID(), get_TrxName());	}

	/** Set Inventory Move.
		@param M_Movement_ID 
		Movement of Inventory
	  */
	public void setM_Movement_ID (int M_Movement_ID)
	{
		if (M_Movement_ID < 1) 
			set_Value (COLUMNNAME_M_Movement_ID, null);
		else 
			set_Value (COLUMNNAME_M_Movement_ID, Integer.valueOf(M_Movement_ID));
	}

	/** Get Inventory Move.
		@return Movement of Inventory
	  */
	public int getM_Movement_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Movement_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_M_MovementLine getM_MovementLine() throws RuntimeException
    {
		return (org.compiere.model.I_M_MovementLine)MTable.get(getCtx(), org.compiere.model.I_M_MovementLine.Table_Name)
			.getPO(getM_MovementLine_ID(), get_TrxName());	}

	/** Set Move Line.
		@param M_MovementLine_ID 
		Inventory Move document Line
	  */
	public void setM_MovementLine_ID (int M_MovementLine_ID)
	{
		if (M_MovementLine_ID < 1) 
			set_Value (COLUMNNAME_M_MovementLine_ID, null);
		else 
			set_Value (COLUMNNAME_M_MovementLine_ID, Integer.valueOf(M_MovementLine_ID));
	}

	/** Get Move Line.
		@return Inventory Move document Line
	  */
	public int getM_MovementLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_MovementLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Mortality Quantity.
		@param MortalityQty 
		MortalityQty
	  */
	public void setMortalityQty (BigDecimal MortalityQty)
	{
		set_Value (COLUMNNAME_MortalityQty, MortalityQty);
	}

	/** Get Mortality Quantity.
		@return MortalityQty
	  */
	public BigDecimal getMortalityQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MortalityQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Movement Date.
		@param MovementDate 
		Date a product was moved in or out of inventory
	  */
	public void setMovementDate (Timestamp MovementDate)
	{
		set_Value (COLUMNNAME_MovementDate, MovementDate);
	}

	/** Get Movement Date.
		@return Date a product was moved in or out of inventory
	  */
	public Timestamp getMovementDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_MovementDate);
	}

	/** Set Movement Quantity.
		@param MovementQty 
		Quantity of a product moved.
	  */
	public void setMovementQty (BigDecimal MovementQty)
	{
		set_Value (COLUMNNAME_MovementQty, MovementQty);
	}

	/** Get Movement Quantity.
		@return Quantity of a product moved.
	  */
	public BigDecimal getMovementQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MovementQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Bird = Bird */
	public static final String MOVEPRODUCTTYPE_Bird = "Bird";
	/** Starter = Starter */
	public static final String MOVEPRODUCTTYPE_Starter = "Starter";
	/** Grower = Grower */
	public static final String MOVEPRODUCTTYPE_Grower = "Grower";
	/** Finisher = Finisher */
	public static final String MOVEPRODUCTTYPE_Finisher = "Finisher";
	/** Vaccine = Vaccine */
	public static final String MOVEPRODUCTTYPE_Vaccine = "Vaccine";
	/** Medicine = Medicine */
	public static final String MOVEPRODUCTTYPE_Medicine = "Medicine";
	/** Set MoveProductType.
		@param MoveProductType MoveProductType	  */
	public void setMoveProductType (String MoveProductType)
	{

		set_Value (COLUMNNAME_MoveProductType, MoveProductType);
	}

	/** Get MoveProductType.
		@return MoveProductType	  */
	public String getMoveProductType () 
	{
		return (String)get_Value(COLUMNNAME_MoveProductType);
	}

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getM_Product_ID(), get_TrxName());	}

	/** Set Product.
		@param M_Product_ID 
		Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID)
	{
		if (M_Product_ID < 1) 
			set_Value (COLUMNNAME_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set pcode.
		@param pcode pcode	  */
	public void setpcode (String pcode)
	{
		set_Value (COLUMNNAME_pcode, pcode);
	}

	/** Get pcode.
		@return pcode	  */
	public String getpcode () 
	{
		return (String)get_Value(COLUMNNAME_pcode);
	}

	/** Set On Hand Quantity.
		@param QtyOnHand 
		On Hand Quantity
	  */
	public void setQtyOnHand (BigDecimal QtyOnHand)
	{
		set_Value (COLUMNNAME_QtyOnHand, QtyOnHand);
	}

	/** Get On Hand Quantity.
		@return On Hand Quantity
	  */
	public BigDecimal getQtyOnHand () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyOnHand);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setLast_ProducedProduct_ID(int Last_ProducedProduct_ID) {
		if (Last_ProducedProduct_ID < 1) 
			set_Value (COLUMNNAME_Last_ProducedProduct_ID, null);
		else 
			set_Value (COLUMNNAME_Last_ProducedProduct_ID, Integer.valueOf(Last_ProducedProduct_ID));
		
	}

	@Override
	public int getLast_ProducedProduct_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_Last_ProducedProduct_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Override
	public void setM_Locator_ID(int M_Locator_ID) {
		if (M_Locator_ID < 1) 
			set_Value (COLUMNNAME_M_Locator_ID, null);
		else 
			set_Value (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
		
		
	}

	@Override
	public int getM_Locator_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Override
	public void setM_AttributeSetInstanceTo_ID(int M_AttributeSetInstanceTo_ID) {
		if (M_AttributeSetInstanceTo_ID < 1) 
			set_Value (COLUMNNAME_M_AttributeSetInstanceTo_ID, null);
		else 
			set_Value (COLUMNNAME_M_AttributeSetInstanceTo_ID, Integer.valueOf(M_AttributeSetInstanceTo_ID));
		
	}

	@Override
	public int getM_AttributeSetInstanceTo_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstanceTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Override
	public void setConvertQty(BigDecimal ConvertQty) {
		set_Value (COLUMNNAME_ConvertQty, ConvertQty);
		
	}

	@Override
	public BigDecimal getConvertQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ConvertQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set averageweight.
	@param averageweight averageweight	  */
	public void setaverageweight (BigDecimal averageweight)
	{
		set_Value (COLUMNNAME_averageweight, averageweight);
	}
	
	/** Get averageweight.
		@return averageweight	  */
	public BigDecimal getaverageweight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_averageweight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//==================== ayesha for IFT-CBF
/*
	@Override
	public void setBatchFrom(String BatchFrom) {
		set_Value (COLUMNNAME_BatchFrom, BatchFrom);
		
	}

	@Override
	public String getBatchFrom() {
		return (String)get_Value(COLUMNNAME_BatchFrom);
	}

	@Override
	public void setBatchTo(String BatchTo) {
		set_Value (COLUMNNAME_BatchTo, BatchTo);
		
	}

	@Override
	public String getBatchTo() {
		return (String)get_Value(COLUMNNAME_BatchTo);
	}

	

	@Override
	public void setBPCode(String BPCode) {
		set_Value (COLUMNNAME_BPCode, BPCode);
		
	}

	@Override
	public String getBPCode() {
		return (String)get_Value(COLUMNNAME_BPCode);
	}
	
		/** Set Business Partner .
	@param C_BPartner_ID 
	Identifies a Business Partner
  
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}
	
	/** Get Business Partner .
		@return Identifies a Business Partner
	  
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	*/
	@Override
	public void setPaidAmt(BigDecimal PaidAmt) {
		set_Value (COLUMNNAME_PaidAmt, PaidAmt);
		
	}

	@Override
	public BigDecimal getPaidAmt() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PaidAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	

	@Override
	public void setRef_M_BatchLine_ID(int Ref_M_BatchLine_ID) {
		if (Ref_M_BatchLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_Ref_M_BatchLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_Ref_M_BatchLine_ID, Integer.valueOf(Ref_M_BatchLine_ID));
		
	}

	@Override
	public int getRef_M_BatchLine_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_Ref_M_BatchLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	public void setexcessqty (BigDecimal excessqty)
	{
		set_Value (COLUMNNAME_excessqty, excessqty);
	}
	
	/** Get Target Quantity.
		@return Target Movement Quantity
	  */
	public BigDecimal getexcessqty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_excessqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setshortageqty(BigDecimal shortageqty) {
		set_Value (COLUMNNAME_shortageqty, shortageqty);
		
	}

	@Override
	public BigDecimal getshortageqty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_shortageqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setsold_qty(BigDecimal sold_qty) {
		set_Value (COLUMNNAME_sold_qty, sold_qty);
		
	}

	@Override
	public BigDecimal getsold_qty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_sold_qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setPrice(BigDecimal Price) {
		set_Value (COLUMNNAME_Price, Price);
		
	}

	@Override
	public BigDecimal getPrice() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Price);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Phys.Inventory.
	@param M_Inventory_ID 
	Parameters for a Physical Inventory
  */
	public void setM_Inventory_ID (int M_Inventory_ID)
	{
		if (M_Inventory_ID < 1) 
			set_Value (COLUMNNAME_M_Inventory_ID, null);
		else 
			set_Value (COLUMNNAME_M_Inventory_ID, Integer.valueOf(M_Inventory_ID));
	}
	
	/** Get Phys.Inventory.
		@return Parameters for a Physical Inventory
	  */
	public int getM_Inventory_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Inventory_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Order.
	@param C_Order_ID 
	Order
  */
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Order_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}
	
	/** Get Order.
		@return Order
	  */
	public int getC_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	
	//==for gc
	@Override
	public void setperKG(BigDecimal perKG) {
		set_Value (COLUMNNAME_perKG, perKG);
		
	}

	@Override
	public BigDecimal getperKG() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_perKG);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	/** Set Total Amount.
	@param TotalAmt 
	Total Amount
  */
	public void setTotalAmt (BigDecimal TotalAmt)
	{
		set_Value (COLUMNNAME_TotalAmt, TotalAmt);
	}
	
	/** Get Total Amount.
		@return Total Amount
	  */
	public BigDecimal getTotalAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set GCQty
	GCQty	
  */
	public void setGCQty (BigDecimal GCQty)
	{
		set_Value (COLUMNNAME_GCQty, GCQty);
	}
	
	
	public BigDecimal getGCQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_GCQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	
	/** Set Production Line.
	@param M_ProductionLine_ID 
	Document Line representing a production
  */
	public void setM_ProductionLine_ID (int M_ProductionLine_ID)
	{
		if (M_ProductionLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_ProductionLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_ProductionLine_ID, Integer.valueOf(M_ProductionLine_ID));
	}
	
	/** Get Production Line.
		@return Document Line representing a production
	  */
	public int getM_ProductionLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_ProductionLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	//===========
	
	/** Set Market Price.
	@param MarketPrice Market Price	  */
	public void setMarketPrice (BigDecimal MarketPrice)
	{
		set_Value (COLUMNNAME_MarketPrice, MarketPrice);
	}
	
	/** Get Market Price.
		@return Market Price	  */
	public BigDecimal getMarketPrice () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MarketPrice);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//end
	
	public void setGCType (String GCType)
	{

		set_Value (COLUMNNAME_GCType, GCType);
	}

	/** Get GCType.
		@return GCType	  */
	public String getGCType () 
	{
		return (String)get_Value(COLUMNNAME_GCType);
	}
	
	//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//

	/** Set Reference No.
		@param ReferenceNo 
		Your customer or vendor number at the Business Partner's site
	  */
	public void setReferenceNo (String ReferenceNo)
	{
		set_Value (COLUMNNAME_ReferenceNo, ReferenceNo);
	}

	/** Get Reference No.
		@return Your customer or vendor number at the Business Partner's site
	  */
	public String getReferenceNo () 
	{
		return (String)get_Value(COLUMNNAME_ReferenceNo);
	}
	

	public I_M_BID getM_BID() throws RuntimeException
    {
		return (I_M_BID)MTable.get(getCtx(), I_M_BID.Table_Name)
			.getPO(getM_BID_ID(), get_TrxName());	}

	/** Set M_BID.
		@param M_BID_ID M_BID	  */
	public void setM_BID_ID (int M_BID_ID)
	{
		if (M_BID_ID < 1) 
			set_Value (COLUMNNAME_M_BID_ID, null);
		else 
			set_Value (COLUMNNAME_M_BID_ID, Integer.valueOf(M_BID_ID));
	}

	/** Get M_BID.
		@return M_BID	  */
	public int getM_BID_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BID_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_M_BIDLine getM_BIDLine() throws RuntimeException
    {
		return (I_M_BIDLine)MTable.get(getCtx(), I_M_BIDLine.Table_Name)
			.getPO(getM_BIDLine_ID(), get_TrxName());	}

	/** Set M_BIDLine.
		@param M_BIDLine_ID M_BIDLine	  */
	public void setM_BIDLine_ID (int M_BIDLine_ID)
	{
		if (M_BIDLine_ID < 1) 
			set_Value (COLUMNNAME_M_BIDLine_ID, null);
		else 
			set_Value (COLUMNNAME_M_BIDLine_ID, Integer.valueOf(M_BIDLine_ID));
	}

	/** Get M_BIDLine.
		@return M_BIDLine	  */
	public int getM_BIDLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BIDLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
    {
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_Name)
			.getPO(getC_BPartner_ID(), get_TrxName());	}

	/** Set Business Partner .
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set Vehicle_Reg_No.
		@param Vehicle_Reg_No Vehicle_Reg_No	  */
	public void setVehicle_Reg_No (String Vehicle_Reg_No)
	{
		set_Value (COLUMNNAME_Vehicle_Reg_No, Vehicle_Reg_No);
	}

	/** Get Vehicle_Reg_No.
		@return Vehicle_Reg_No	  */
	public String getVehicle_Reg_No () 
	{
		return (String)get_Value(COLUMNNAME_Vehicle_Reg_No);
	}
	

	/** Set DriverName.
		@param DriverName 
		DriverName
	  */
	public void setDriverName (String DriverName)
	{
		set_Value (COLUMNNAME_DriverName, DriverName);
	}

	/** Get DriverName.
		@return DriverName
	  */
	public String getDriverName () 
	{
		return (String)get_Value(COLUMNNAME_DriverName);
	}
	

	/** Set CageNo.
		@param CageNo CageNo	  */
	public void setCageNo (BigDecimal CageNo)
	{
		set_Value (COLUMNNAME_CageNo, CageNo);
	}

	/** Get CageNo.
		@return CageNo	  */
	public BigDecimal getCageNo () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CageNo);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}


	/** Set Weightment Supervisor.
		@param WeightmentSupervisor Weightment Supervisor	  */
	public void setWeightmentSupervisor (String WeightmentSupervisor)
	{
		set_Value (COLUMNNAME_WeightmentSupervisor, WeightmentSupervisor);
	}

	/** Get Weightment Supervisor.
		@return Weightment Supervisor	  */
	public String getWeightmentSupervisor () 
	{
		return (String)get_Value(COLUMNNAME_WeightmentSupervisor);
	}
	
	/** Set Comment/Help.
	@param Help 
	Comment or Hint
  */
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}
	
	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}
	
	/** Set Comment/paymenttype.
	@param paymenttype 
	Comment or Hint
  */
	public void setpaymenttype (String paymenttype)
	{
		set_Value (COLUMNNAME_paymenttype, paymenttype);
	}
	
	/** Get Comment/paymenttype.
		@return Comment or Hint
	  */
	public String getpaymenttype () 
	{
		return (String)get_Value(COLUMNNAME_paymenttype);
	}

	/** Set Phone.
	@param Phone 
	Identifies a telephone number
  */
	public void setPhone (String Phone)
	{
		set_Value (COLUMNNAME_Phone, Phone);
	}
	
	/** Get Phone.
		@return Identifies a telephone number
	  */
	public String getPhone () 
	{
		return (String)get_Value(COLUMNNAME_Phone);
	}
	

	/** Set Weightment Supervisor.
		@param WeightmentSupervisor_ID Weightment Supervisor	  */
	public void setWeightmentSupervisor_ID (int WeightmentSupervisor_ID)
	{
		if (WeightmentSupervisor_ID < 1) 
			set_Value (COLUMNNAME_WeightmentSupervisor_ID, null);
		else 
			set_Value (COLUMNNAME_WeightmentSupervisor_ID, Integer.valueOf(WeightmentSupervisor_ID));
	}

	/** Get Weightment Supervisor.
		@return Weightment Supervisor	  */
	public int getWeightmentSupervisor_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_WeightmentSupervisor_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	/** Set mrno.
		@param mrno mrno	  */
	public void setmrno (String mrno)
	{
		set_Value (COLUMNNAME_mrno, mrno);
	}

	/** Get mrno.
		@return mrno	  */
	public String getmrno () 
	{
		return (String)get_Value(COLUMNNAME_mrno);
	}
	

	/** Set Discount Amount.
		@param DiscountAmt 
		Calculated amount of discount
	  */
	public void setDiscountAmt (BigDecimal DiscountAmt)
	{
		set_Value (COLUMNNAME_DiscountAmt, DiscountAmt);
	}

	/** Get Discount Amount.
		@return Calculated amount of discount
	  */
	public BigDecimal getDiscountAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DiscountAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	//================= for Trading-Chilled Chicken Meat @09jul2023
	
	/** Set Processed.
		@param Processed 
		The document has been processed
	  */
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed () 
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	
	//end
	
	//=======================end @DC@========================//
}
