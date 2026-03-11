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

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for M_ChickProd_Unhatched
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_M_ChickProd_Unhatched 
{

    /** TableName=M_ChickProd_Unhatched */
    public static final String Table_Name = "M_ChickProd_Unhatched";

    /** AD_Table_ID=1000053 */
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

    /** Column name AllocatedAmt */
    public static final String COLUMNNAME_AllocatedAmt = "AllocatedAmt";

	/** Set Allocated Amountt.
	  * Amount allocated to this document
	  */
	public void setAllocatedAmt (BigDecimal AllocatedAmt);

	/** Get Allocated Amountt.
	  * Amount allocated to this document
	  */
	public BigDecimal getAllocatedAmt();

    /** Column name Amount */
    public static final String COLUMNNAME_Amount = "Amount";

	/** Set Amount.
	  * Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount);

	/** Get Amount.
	  * Amount in a defined currency
	  */
	public BigDecimal getAmount();

    /** Column name BatchNo */
    public static final String COLUMNNAME_BatchNo = "BatchNo";

	/** Set BatchNo.
	  * BatchNo
	  */
	public void setBatchNo (String BatchNo);

	/** Get BatchNo.
	  * BatchNo
	  */
	public String getBatchNo();

    /** Column name BurstQty */
    public static final String COLUMNNAME_BurstQty = "BurstQty";

	/** Set BurstQty.
	  * BurstQty
	  */
	public void setBurstQty (BigDecimal BurstQty);

	/** Get BurstQty.
	  * BurstQty
	  */
	public BigDecimal getBurstQty();

    /** Column name CandlingQty */
    public static final String COLUMNNAME_CandlingQty = "CandlingQty";

	/** Set CandlingQty.
	  * CandlingQty
	  */
	public void setCandlingQty (BigDecimal CandlingQty);

	/** Get CandlingQty.
	  * CandlingQty
	  */
	public BigDecimal getCandlingQty();

    /** Column name CrackedQty */
    public static final String COLUMNNAME_CrackedQty = "CrackedQty";

	/** Set CrackedQty.
	  * CrackedQty
	  */
	public void setCrackedQty (BigDecimal CrackedQty);

	/** Get CrackedQty.
	  * CrackedQty
	  */
	public BigDecimal getCrackedQty();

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

    /** Column name DamagedQty */
    public static final String COLUMNNAME_DamagedQty = "DamagedQty";

	/** Set DamagedQty.
	  * DamagedQty
	  */
	public void setDamagedQty (BigDecimal DamagedQty);

	/** Get DamagedQty.
	  * DamagedQty
	  */
	public BigDecimal getDamagedQty();

    /** Column name Hatcher_ID */
    public static final String COLUMNNAME_Hatcher_ID = "Hatcher_ID";

	/** Set Hatcher_ID	  */
	public void setHatcher_ID (int Hatcher_ID);

	/** Get Hatcher_ID	  */
	public int getHatcher_ID();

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

	public org.compiere.model.I_M_AttributeSetInstance getM_AttributeSetInstance() throws RuntimeException;

    /** Column name M_ChickProd_Unhatched_ID */
    public static final String COLUMNNAME_M_ChickProd_Unhatched_ID = "M_ChickProd_Unhatched_ID";

	/** Set M_ChickProd_Unhatched	  */
	public void setM_ChickProd_Unhatched_ID (int M_ChickProd_Unhatched_ID);

	/** Get M_ChickProd_Unhatched	  */
	public int getM_ChickProd_Unhatched_ID();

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

	public org.compiere.model.I_M_Locator getM_Locator() throws RuntimeException;

    /** Column name M_Movement_ID */
    public static final String COLUMNNAME_M_Movement_ID = "M_Movement_ID";

	/** Set Inventory Move.
	  * Movement of Inventory
	  */
	public void setM_Movement_ID (int M_Movement_ID);

	/** Get Inventory Move.
	  * Movement of Inventory
	  */
	public int getM_Movement_ID();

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

    /** Column name MovementDate */
    public static final String COLUMNNAME_MovementDate = "MovementDate";

	/** Set Movement Date.
	  * Date a product was moved in or out of inventory
	  */
	public void setMovementDate (Timestamp MovementDate);

	/** Get Movement Date.
	  * Date a product was moved in or out of inventory
	  */
	public Timestamp getMovementDate();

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

    /** Column name M_Production_ID */
    public static final String COLUMNNAME_M_Production_ID = "M_Production_ID";

	/** Set Production.
	  * Plan for producing a product
	  */
	public void setM_Production_ID (int M_Production_ID);

	/** Get Production.
	  * Plan for producing a product
	  */
	public int getM_Production_ID();

	public org.compiere.model.I_M_Production getM_Production() throws RuntimeException;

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

    /** Column name Setter_ID*/
    public static final String COLUMNNAME_Setter_ID= "Setter_ID";

	/** Set setter_id.
	  * setter_id
	  */
	public void setSetter_ID(int Setter_ID);

	/** Get setter_id.
	  * setter_id
	  */
	public int getSetter_ID();

    /** Column name T_Qty */
    public static final String COLUMNNAME_T_Qty = "T_Qty";

	/** Set Qty	  */
	public void setT_Qty (BigDecimal T_Qty);

	/** Get Qty	  */
	public BigDecimal getT_Qty();

    /** Column name UnhatchedQty */
    public static final String COLUMNNAME_UnhatchedQty = "UnhatchedQty";

	/** Set UnhatchedQty.
	  * UnhatchedQty
	  */
	public void setUnhatchedQty (BigDecimal UnhatchedQty);

	/** Get UnhatchedQty.
	  * UnhatchedQty
	  */
	public BigDecimal getUnhatchedQty();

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
}
