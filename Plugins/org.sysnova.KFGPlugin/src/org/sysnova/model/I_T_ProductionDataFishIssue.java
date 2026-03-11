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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.I_M_AttributeSetInstance;
import org.compiere.model.I_M_Locator;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_ProductionDataFishIssue
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_ProductionDataFishIssue 
{

    /** TableName=T_ProductionDataFishIssue */
    public static final String Table_Name = "T_ProductionDataFishIssue";

    /** AD_Table_ID=1000364 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Client.
	  * Client/Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within client
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within client
	  */
	public int getAD_Org_ID();

    /** Column name Approved_Date */
    public static final String COLUMNNAME_Approved_Date = "Approved_Date";

	/** Set Approved_Date	  */
	public void setApproved_Date (Timestamp Approved_Date);

	/** Get Approved_Date	  */
	public Timestamp getApproved_Date();

    /** Column name Checked_By_ID */
    public static final String COLUMNNAME_Checked_By_ID = "Checked_By_ID";

	/** Set Checked By	  */
	public void setChecked_By_ID (int Checked_By_ID);

	/** Get Checked By	  */
	public int getChecked_By_ID();

    /** Column name ConsumedProduct_ID */
    public static final String COLUMNNAME_ConsumedProduct_ID = "ConsumedProduct_ID";

	/** Set ConsumedProduct_ID	  */
	public void setConsumedProduct_ID (int ConsumedProduct_ID);

	/** Get ConsumedProduct_ID	  */
	public int getConsumedProduct_ID();

	public org.compiere.model.I_M_Product getConsumedProduct() throws RuntimeException;

    /** Column name ConsumedQty */
    public static final String COLUMNNAME_ConsumedQty = "ConsumedQty";

	/** Set ConsumedQty	  */
	public void setConsumedQty (BigDecimal ConsumedQty);

	/** Get ConsumedQty	  */
	public BigDecimal getConsumedQty();

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name DateTrx */
    public static final String COLUMNNAME_DateTrx = "DateTrx";

	/** Set Transaction Date.
	  * Transaction Date
	  */
	public void setDateTrx (Timestamp DateTrx);

	/** Get Transaction Date.
	  * Transaction Date
	  */
	public Timestamp getDateTrx();

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name M_AttributeSetInstance_ID */
    public static final String COLUMNNAME_M_AttributeSetInstance_ID = "M_AttributeSetInstance_ID";

	/** Set Attribute Set Instance.
	  * Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID);

	/** Get Attribute Set Instance.
	  * Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstance_ID();

	public I_M_AttributeSetInstance getM_AttributeSetInstance() throws RuntimeException;

    /** Column name M_AttributeSetInstanceTo_ID */
    public static final String COLUMNNAME_M_AttributeSetInstanceTo_ID = "M_AttributeSetInstanceTo_ID";

	/** Set Attribute Set Instance To.
	  * Target Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstanceTo_ID (int M_AttributeSetInstanceTo_ID);

	/** Get Attribute Set Instance To.
	  * Target Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstanceTo_ID();

	public I_M_AttributeSetInstance getM_AttributeSetInstanceTo() throws RuntimeException;

    /** Column name M_Inventory_ID */
    public static final String COLUMNNAME_M_Inventory_ID = "M_Inventory_ID";

	/** Set Phys.Inventory.
	  * Parameters for a Physical Inventory
	  */
	public void setM_Inventory_ID (int M_Inventory_ID);

	/** Get Phys.Inventory.
	  * Parameters for a Physical Inventory
	  */
	public int getM_Inventory_ID();

	public org.compiere.model.I_M_Inventory getM_Inventory() throws RuntimeException;

    /** Column name M_InventoryLine_ID */
    public static final String COLUMNNAME_M_InventoryLine_ID = "M_InventoryLine_ID";

	/** Set Phys.Inventory Line.
	  * Unique line in an Inventory document
	  */
	public void setM_InventoryLine_ID (int M_InventoryLine_ID);

	/** Get Phys.Inventory Line.
	  * Unique line in an Inventory document
	  */
	public int getM_InventoryLine_ID();

	public org.compiere.model.I_M_InventoryLine getM_InventoryLine() throws RuntimeException;

    /** Column name M_Locator_ID */
    public static final String COLUMNNAME_M_Locator_ID = "M_Locator_ID";

	/** Set Locator.
	  * Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID);

	/** Get Locator.
	  * Warehouse Locator
	  */
	public int getM_Locator_ID();

	public I_M_Locator getM_Locator() throws RuntimeException;

    /** Column name MortalityQty */
    public static final String COLUMNNAME_MortalityQty = "MortalityQty";

	/** Set Mortality Quantity.
	  * MortalityQty
	  */
	public void setMortalityQty (BigDecimal MortalityQty);

	/** Get Mortality Quantity.
	  * MortalityQty
	  */
	public BigDecimal getMortalityQty();

    /** Column name MovementQty */
    public static final String COLUMNNAME_MovementQty = "MovementQty";

	/** Set Movement Quantity.
	  * Quantity of a product moved.
	  */
	public void setMovementQty (BigDecimal MovementQty);

	/** Get Movement Quantity.
	  * Quantity of a product moved.
	  */
	public BigDecimal getMovementQty();

    /** Column name M_Product_ID */
    public static final String COLUMNNAME_M_Product_ID = "M_Product_ID";

	/** Set Product.
	  * Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID);

	/** Get Product.
	  * Product, Service, Item
	  */
	public int getM_Product_ID();

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException;

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name Processed */
    public static final String COLUMNNAME_Processed = "Processed";

	/** Set Processed.
	  * The document has been processed
	  */
	public void setProcessed (boolean Processed);

	/** Get Processed.
	  * The document has been processed
	  */
	public boolean isProcessed();

    /** Column name QtyAvailable */
    public static final String COLUMNNAME_QtyAvailable = "QtyAvailable";

	/** Set Available Quantity.
	  * Available Quantity (On Hand - Reserved)
	  */
	public void setQtyAvailable (BigDecimal QtyAvailable);

	/** Get Available Quantity.
	  * Available Quantity (On Hand - Reserved)
	  */
	public BigDecimal getQtyAvailable();

    /** Column name QtyDelivered */
    public static final String COLUMNNAME_QtyDelivered = "QtyDelivered";

	/** Set Delivered Quantity.
	  * Delivered Quantity
	  */
	public void setQtyDelivered (BigDecimal QtyDelivered);

	/** Get Delivered Quantity.
	  * Delivered Quantity
	  */
	public BigDecimal getQtyDelivered();

    /** Column name Ref_Issue_ID */
    public static final String COLUMNNAME_Ref_Issue_ID = "Ref_Issue_ID";

	/** Set Ref_Issue_ID	  */
	public void setRef_Issue_ID (int Ref_Issue_ID);

	/** Get Ref_Issue_ID	  */
	public int getRef_Issue_ID();

    /** Column name T_ProductionDataFish_ID */
    public static final String COLUMNNAME_T_ProductionDataFish_ID = "T_ProductionDataFish_ID";

	/** Set T_ProductionDataFish	  */
	public void setT_ProductionDataFish_ID (int T_ProductionDataFish_ID);

	/** Get T_ProductionDataFish	  */
	public int getT_ProductionDataFish_ID();

	public I_T_ProductionDataFish getT_ProductionDataFish() throws RuntimeException;

    /** Column name T_ProductionDataFishIssue_ID */
    public static final String COLUMNNAME_T_ProductionDataFishIssue_ID = "T_ProductionDataFishIssue_ID";

	/** Set T_ProductionDataFishIssue	  */
	public void setT_ProductionDataFishIssue_ID (int T_ProductionDataFishIssue_ID);

	/** Get T_ProductionDataFishIssue	  */
	public int getT_ProductionDataFishIssue_ID();

    /** Column name T_ProductionDataFishIssue_UU */
    public static final String COLUMNNAME_T_ProductionDataFishIssue_UU = "T_ProductionDataFishIssue_UU";

	/** Set T_ProductionDataFishIssue_UU	  */
	public void setT_ProductionDataFishIssue_UU (String T_ProductionDataFishIssue_UU);

	/** Get T_ProductionDataFishIssue_UU	  */
	public String getT_ProductionDataFishIssue_UU();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();
	
	   /** Column name EggQty */
    public static final String COLUMNNAME_EggQty = "EggQty";

	/** Set EggQty	  */
	public void setEggQty (BigDecimal EggQty);

	/** Get EggQty	  */
	public BigDecimal getEggQty();
	
	  /** Column name Reference_M_Product_ID */
    public static final String COLUMNNAME_Reference_M_Product_ID = "Reference_M_Product_ID";

	/** Set Reference_M_Product	  */
	public void setReference_M_Product_ID (int Reference_M_Product_ID);

	/** Get Reference_M_Product	  */
	public int getReference_M_Product_ID();

	public org.compiere.model.I_M_Product getReference_M_Product() throws RuntimeException;
	

    /** Column name Egg_M_Product_ID */
    public static final String COLUMNNAME_Egg_M_Product_ID = "Egg_M_Product_ID";

	/** Set Egg_M_Product_ID	  */
	public void setEgg_M_Product_ID (int Egg_M_Product_ID);

	/** Get Egg_M_Product_ID	  */
	public int getEgg_M_Product_ID();
	

    /** Column name Ref_T_ProductionDataFish_ID */
    public static final String COLUMNNAME_Ref_T_ProductionDataFish_ID = "Ref_T_ProductionDataFish_ID";

	/** Set Ref_T_ProductionDataFish_ID	  */
	public void setRef_T_ProductionDataFish_ID (int Ref_T_ProductionDataFish_ID);

	/** Get Ref_T_ProductionDataFish_ID	  */
	public int getRef_T_ProductionDataFish_ID();


    /** Column name ProductA_ID */
    public static final String COLUMNNAME_ProductA_ID = "ProductA_ID";

	/** Set ProductA_ID	  */
	public void setProductA_ID (int ProductA_ID);

	/** Get ProductA_ID	  */
	public int getProductA_ID();

	public org.compiere.model.I_M_Product getProductA() throws RuntimeException;

    /** Column name ProductAQty */
    public static final String COLUMNNAME_ProductAQty = "ProductAQty";

	/** Set ProductAQty	  */
	public void setProductAQty (BigDecimal ProductAQty);

	/** Get ProductAQty	  */
	public BigDecimal getProductAQty();

    /** Column name ProductB_ID */
    public static final String COLUMNNAME_ProductB_ID = "ProductB_ID";

	/** Set ProductB_ID	  */
	public void setProductB_ID (int ProductB_ID);

	/** Get ProductB_ID	  */
	public int getProductB_ID();

	public org.compiere.model.I_M_Product getProductB() throws RuntimeException;

    /** Column name ProductBQty */
    public static final String COLUMNNAME_ProductBQty = "ProductBQty";

	/** Set ProductBQty	  */
	public void setProductBQty (BigDecimal ProductBQty);

	/** Get ProductBQty	  */
	public BigDecimal getProductBQty();

    /** Column name ProductC_ID */
    public static final String COLUMNNAME_ProductC_ID = "ProductC_ID";

	/** Set ProductC_ID	  */
	public void setProductC_ID (int ProductC_ID);

	/** Get ProductC_ID	  */
	public int getProductC_ID();

	public org.compiere.model.I_M_Product getProductC() throws RuntimeException;

    /** Column name ProductCQty */
    public static final String COLUMNNAME_ProductCQty = "ProductCQty";

	/** Set ProductCQty	  */
	public void setProductCQty (BigDecimal ProductCQty);

	/** Get ProductCQty	  */
	public BigDecimal getProductCQty();
	

    /** Column name PP_Order_ID */
    public static final String COLUMNNAME_PP_Order_ID = "PP_Order_ID";

	/** Set Manufacturing Order.
	  * Manufacturing Order
	  */
	public void setPP_Order_ID (int PP_Order_ID);

	/** Get Manufacturing Order.
	  * Manufacturing Order
	  */
	public int getPP_Order_ID();

	public org.eevolution.model.I_PP_Order getPP_Order() throws RuntimeException;
	
	
	  /** Column name M_LocatorTo_ID */
    public static final String COLUMNNAME_M_LocatorTo_ID = "M_LocatorTo_ID";

	/** Set Locator To.
	  * Location inventory is moved to
	  */
	public void setM_LocatorTo_ID (int M_LocatorTo_ID);

	/** Get Locator To.
	  * Location inventory is moved to
	  */
	public int getM_LocatorTo_ID();

	public I_M_Locator getM_LocatorTo() throws RuntimeException;

	
	/** Column name HapaNo */
	public static final String COLUMNNAME_HapaNo = "HapaNo";

	/**
	 * Set HapaNo. Optional short HapaNo of the record
	 */
	public void setHapaNo(String HapaNo);

	/**
	 * Get HapaNo. Optional short HapaNo of the record
	 */
	public String getHapaNo();

}
