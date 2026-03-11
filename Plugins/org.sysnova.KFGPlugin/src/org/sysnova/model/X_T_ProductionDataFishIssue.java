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
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_M_AttributeSetInstance;
import org.compiere.model.I_M_Locator;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_ProductionDataFishIssue
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ProductionDataFishIssue extends PO implements I_T_ProductionDataFishIssue, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220618L;

    /** Standard Constructor */
    public X_T_ProductionDataFishIssue (Properties ctx, int T_ProductionDataFishIssue_ID, String trxName)
    {
      super (ctx, T_ProductionDataFishIssue_ID, trxName);
      /** if (T_ProductionDataFishIssue_ID == 0)
        {
			setName (null);
			setT_ProductionDataFishIssue_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ProductionDataFishIssue (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ProductionDataFishIssue[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Approved_Date.
		@param Approved_Date Approved_Date	  */
	public void setApproved_Date (Timestamp Approved_Date)
	{
		set_Value (COLUMNNAME_Approved_Date, Approved_Date);
	}

	/** Get Approved_Date.
		@return Approved_Date	  */
	public Timestamp getApproved_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Approved_Date);
	}

	/** Set Checked By.
		@param Checked_By_ID Checked By	  */
	public void setChecked_By_ID (int Checked_By_ID)
	{
		if (Checked_By_ID < 1) 
			set_Value (COLUMNNAME_Checked_By_ID, null);
		else 
			set_Value (COLUMNNAME_Checked_By_ID, Integer.valueOf(Checked_By_ID));
	}

	/** Get Checked By.
		@return Checked By	  */
	public int getChecked_By_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Checked_By_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_M_Product getConsumedProduct() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getConsumedProduct_ID(), get_TrxName());	}

	/** Set ConsumedProduct_ID.
		@param ConsumedProduct_ID ConsumedProduct_ID	  */
	public void setConsumedProduct_ID (int ConsumedProduct_ID)
	{
		if (ConsumedProduct_ID < 1) 
			set_Value (COLUMNNAME_ConsumedProduct_ID, null);
		else 
			set_Value (COLUMNNAME_ConsumedProduct_ID, Integer.valueOf(ConsumedProduct_ID));
	}

	/** Get ConsumedProduct_ID.
		@return ConsumedProduct_ID	  */
	public int getConsumedProduct_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ConsumedProduct_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set ConsumedQty.
		@param ConsumedQty ConsumedQty	  */
	public void setConsumedQty (BigDecimal ConsumedQty)
	{
		set_Value (COLUMNNAME_ConsumedQty, ConsumedQty);
	}

	/** Get ConsumedQty.
		@return ConsumedQty	  */
	public BigDecimal getConsumedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ConsumedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Transaction Date.
		@param DateTrx 
		Transaction Date
	  */
	public void setDateTrx (Timestamp DateTrx)
	{
		set_Value (COLUMNNAME_DateTrx, DateTrx);
	}

	/** Get Transaction Date.
		@return Transaction Date
	  */
	public Timestamp getDateTrx () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTrx);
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

	public I_M_AttributeSetInstance getM_AttributeSetInstanceTo() throws RuntimeException
    {
		return (I_M_AttributeSetInstance)MTable.get(getCtx(), I_M_AttributeSetInstance.Table_Name)
			.getPO(getM_AttributeSetInstanceTo_ID(), get_TrxName());	}

	/** Set Attribute Set Instance To.
		@param M_AttributeSetInstanceTo_ID 
		Target Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstanceTo_ID (int M_AttributeSetInstanceTo_ID)
	{
		if (M_AttributeSetInstanceTo_ID < 1) 
			set_Value (COLUMNNAME_M_AttributeSetInstanceTo_ID, null);
		else 
			set_Value (COLUMNNAME_M_AttributeSetInstanceTo_ID, Integer.valueOf(M_AttributeSetInstanceTo_ID));
	}

	/** Get Attribute Set Instance To.
		@return Target Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstanceTo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstanceTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_M_Inventory getM_Inventory() throws RuntimeException
    {
		return (org.compiere.model.I_M_Inventory)MTable.get(getCtx(), org.compiere.model.I_M_Inventory.Table_Name)
			.getPO(getM_Inventory_ID(), get_TrxName());	}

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

	public org.compiere.model.I_M_InventoryLine getM_InventoryLine() throws RuntimeException
    {
		return (org.compiere.model.I_M_InventoryLine)MTable.get(getCtx(), org.compiere.model.I_M_InventoryLine.Table_Name)
			.getPO(getM_InventoryLine_ID(), get_TrxName());	}

	/** Set Phys.Inventory Line.
		@param M_InventoryLine_ID 
		Unique line in an Inventory document
	  */
	public void setM_InventoryLine_ID (int M_InventoryLine_ID)
	{
		if (M_InventoryLine_ID < 1) 
			set_Value (COLUMNNAME_M_InventoryLine_ID, null);
		else 
			set_Value (COLUMNNAME_M_InventoryLine_ID, Integer.valueOf(M_InventoryLine_ID));
	}

	/** Get Phys.Inventory Line.
		@return Unique line in an Inventory document
	  */
	public int getM_InventoryLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_InventoryLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_M_Locator getM_Locator() throws RuntimeException
    {
		return (I_M_Locator)MTable.get(getCtx(), I_M_Locator.Table_Name)
			.getPO(getM_Locator_ID(), get_TrxName());	}

	/** Set Locator.
		@param M_Locator_ID 
		Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1) 
			set_Value (COLUMNNAME_M_Locator_ID, null);
		else 
			set_Value (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
	}

	/** Get Locator.
		@return Warehouse Locator
	  */
	public int getM_Locator_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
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

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), getName());
    }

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

	/** Set Available Quantity.
		@param QtyAvailable 
		Available Quantity (On Hand - Reserved)
	  */
	public void setQtyAvailable (BigDecimal QtyAvailable)
	{
		set_Value (COLUMNNAME_QtyAvailable, QtyAvailable);
	}

	/** Get Available Quantity.
		@return Available Quantity (On Hand - Reserved)
	  */
	public BigDecimal getQtyAvailable () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyAvailable);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Delivered Quantity.
		@param QtyDelivered 
		Delivered Quantity
	  */
	public void setQtyDelivered (BigDecimal QtyDelivered)
	{
		set_Value (COLUMNNAME_QtyDelivered, QtyDelivered);
	}

	/** Get Delivered Quantity.
		@return Delivered Quantity
	  */
	public BigDecimal getQtyDelivered () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyDelivered);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Ref_Issue_ID.
		@param Ref_Issue_ID Ref_Issue_ID	  */
	public void setRef_Issue_ID (int Ref_Issue_ID)
	{
		if (Ref_Issue_ID < 1) 
			set_Value (COLUMNNAME_Ref_Issue_ID, null);
		else 
			set_Value (COLUMNNAME_Ref_Issue_ID, Integer.valueOf(Ref_Issue_ID));
	}

	/** Get Ref_Issue_ID.
		@return Ref_Issue_ID	  */
	public int getRef_Issue_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Ref_Issue_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_T_ProductionDataFish getT_ProductionDataFish() throws RuntimeException
    {
		return (I_T_ProductionDataFish)MTable.get(getCtx(), I_T_ProductionDataFish.Table_Name)
			.getPO(getT_ProductionDataFish_ID(), get_TrxName());	}

	/** Set T_ProductionDataFish.
		@param T_ProductionDataFish_ID T_ProductionDataFish	  */
	public void setT_ProductionDataFish_ID (int T_ProductionDataFish_ID)
	{
		if (T_ProductionDataFish_ID < 1) 
			set_Value (COLUMNNAME_T_ProductionDataFish_ID, null);
		else 
			set_Value (COLUMNNAME_T_ProductionDataFish_ID, Integer.valueOf(T_ProductionDataFish_ID));
	}

	/** Get T_ProductionDataFish.
		@return T_ProductionDataFish	  */
	public int getT_ProductionDataFish_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProductionDataFish_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ProductionDataFishIssue.
		@param T_ProductionDataFishIssue_ID T_ProductionDataFishIssue	  */
	public void setT_ProductionDataFishIssue_ID (int T_ProductionDataFishIssue_ID)
	{
		if (T_ProductionDataFishIssue_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ProductionDataFishIssue_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ProductionDataFishIssue_ID, Integer.valueOf(T_ProductionDataFishIssue_ID));
	}

	/** Get T_ProductionDataFishIssue.
		@return T_ProductionDataFishIssue	  */
	public int getT_ProductionDataFishIssue_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProductionDataFishIssue_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ProductionDataFishIssue_UU.
		@param T_ProductionDataFishIssue_UU T_ProductionDataFishIssue_UU	  */
	public void setT_ProductionDataFishIssue_UU (String T_ProductionDataFishIssue_UU)
	{
		set_Value (COLUMNNAME_T_ProductionDataFishIssue_UU, T_ProductionDataFishIssue_UU);
	}

	/** Get T_ProductionDataFishIssue_UU.
		@return T_ProductionDataFishIssue_UU	  */
	public String getT_ProductionDataFishIssue_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ProductionDataFishIssue_UU);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
	

	public org.compiere.model.I_M_Product getReference_M_Product() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getReference_M_Product_ID(), get_TrxName());	}

	/** Set Reference_M_Product.
		@param Reference_M_Product_ID Reference_M_Product	  */
	public void setReference_M_Product_ID (int Reference_M_Product_ID)
	{
		if (Reference_M_Product_ID < 1) 
			set_Value (COLUMNNAME_Reference_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_Reference_M_Product_ID, Integer.valueOf(Reference_M_Product_ID));
	}

	/** Get Reference_M_Product.
		@return Reference_M_Product	  */
	public int getReference_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Reference_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	/** Set EggQty.
		@param EggQty EggQty	  */
	public void setEggQty (BigDecimal EggQty)
	{
		set_Value (COLUMNNAME_EggQty, EggQty);
	}

	/** Get EggQty.
		@return EggQty	  */
	public BigDecimal getEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_EggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Egg_M_Product_ID.
	@param Egg_M_Product_ID Egg_M_Product_ID	  */
	public void setEgg_M_Product_ID (int Egg_M_Product_ID)
	{
		if (Egg_M_Product_ID < 1) 
			set_Value (COLUMNNAME_Egg_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_Egg_M_Product_ID, Integer.valueOf(Egg_M_Product_ID));
	}
	
	/** Get Egg_M_Product_ID.
		@return Egg_M_Product_ID	  */
	public int getEgg_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Egg_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set Ref_T_ProductionDataFish_ID.
		@param Ref_T_ProductionDataFish_ID Ref_T_ProductionDataFish_ID	  */
	public void setRef_T_ProductionDataFish_ID (int Ref_T_ProductionDataFish_ID)
	{
		if (Ref_T_ProductionDataFish_ID < 1) 
			set_Value (COLUMNNAME_Ref_T_ProductionDataFish_ID, null);
		else 
			set_Value (COLUMNNAME_Ref_T_ProductionDataFish_ID, Integer.valueOf(Ref_T_ProductionDataFish_ID));
	}

	/** Get Ref_T_ProductionDataFish_ID.
		@return Ref_T_ProductionDataFish_ID	  */
	public int getRef_T_ProductionDataFish_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Ref_T_ProductionDataFish_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	public org.compiere.model.I_M_Product getProductA() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getProductA_ID(), get_TrxName());	}

	/** Set ProductA_ID.
		@param ProductA_ID ProductA_ID	  */
	public void setProductA_ID (int ProductA_ID)
	{
		if (ProductA_ID < 1) 
			set_Value (COLUMNNAME_ProductA_ID, null);
		else 
			set_Value (COLUMNNAME_ProductA_ID, Integer.valueOf(ProductA_ID));
	}

	/** Get ProductA_ID.
		@return ProductA_ID	  */
	public int getProductA_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ProductA_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set ProductAQty.
		@param ProductAQty ProductAQty	  */
	public void setProductAQty (BigDecimal ProductAQty)
	{
		set_Value (COLUMNNAME_ProductAQty, ProductAQty);
	}

	/** Get ProductAQty.
		@return ProductAQty	  */
	public BigDecimal getProductAQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ProductAQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_M_Product getProductB() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getProductB_ID(), get_TrxName());	}

	/** Set ProductB_ID.
		@param ProductB_ID ProductB_ID	  */
	public void setProductB_ID (int ProductB_ID)
	{
		if (ProductB_ID < 1) 
			set_Value (COLUMNNAME_ProductB_ID, null);
		else 
			set_Value (COLUMNNAME_ProductB_ID, Integer.valueOf(ProductB_ID));
	}

	/** Get ProductB_ID.
		@return ProductB_ID	  */
	public int getProductB_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ProductB_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set ProductBQty.
		@param ProductBQty ProductBQty	  */
	public void setProductBQty (BigDecimal ProductBQty)
	{
		set_Value (COLUMNNAME_ProductBQty, ProductBQty);
	}

	/** Get ProductBQty.
		@return ProductBQty	  */
	public BigDecimal getProductBQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ProductBQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_M_Product getProductC() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getProductC_ID(), get_TrxName());	}

	/** Set ProductC_ID.
		@param ProductC_ID ProductC_ID	  */
	public void setProductC_ID (int ProductC_ID)
	{
		if (ProductC_ID < 1) 
			set_Value (COLUMNNAME_ProductC_ID, null);
		else 
			set_Value (COLUMNNAME_ProductC_ID, Integer.valueOf(ProductC_ID));
	}

	/** Get ProductC_ID.
		@return ProductC_ID	  */
	public int getProductC_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ProductC_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set ProductCQty.
		@param ProductCQty ProductCQty	  */
	public void setProductCQty (BigDecimal ProductCQty)
	{
		set_Value (COLUMNNAME_ProductCQty, ProductCQty);
	}

	/** Get ProductCQty.
		@return ProductCQty	  */
	public BigDecimal getProductCQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ProductCQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}


	public org.eevolution.model.I_PP_Order getPP_Order() throws RuntimeException
    {
		return (org.eevolution.model.I_PP_Order)MTable.get(getCtx(), org.eevolution.model.I_PP_Order.Table_Name)
			.getPO(getPP_Order_ID(), get_TrxName());	}

	/** Set Manufacturing Order.
		@param PP_Order_ID 
		Manufacturing Order
	  */
	public void setPP_Order_ID (int PP_Order_ID)
	{
		if (PP_Order_ID < 1) 
			set_Value (COLUMNNAME_PP_Order_ID, null);
		else 
			set_Value (COLUMNNAME_PP_Order_ID, Integer.valueOf(PP_Order_ID));
	}

	/** Get Manufacturing Order.
		@return Manufacturing Order
	  */
	public int getPP_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_PP_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	public I_M_Locator getM_LocatorTo() throws RuntimeException
    {
		return (I_M_Locator)MTable.get(getCtx(), I_M_Locator.Table_Name)
			.getPO(getM_LocatorTo_ID(), get_TrxName());	}

	/** Set Locator To.
		@param M_LocatorTo_ID 
		Location inventory is moved to
	  */
	public void setM_LocatorTo_ID (int M_LocatorTo_ID)
	{
		if (M_LocatorTo_ID < 1) 
			set_Value (COLUMNNAME_M_LocatorTo_ID, null);
		else 
			set_Value (COLUMNNAME_M_LocatorTo_ID, Integer.valueOf(M_LocatorTo_ID));
	}

	/** Get Locator To.
		@return Location inventory is moved to
	  */
	public int getM_LocatorTo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_LocatorTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public void setHapaNo(String HapaNo) {
		set_Value(COLUMNNAME_HapaNo, HapaNo);
	}
	
	public String getHapaNo() {
		return (String) get_Value(COLUMNNAME_HapaNo);
	}
}
