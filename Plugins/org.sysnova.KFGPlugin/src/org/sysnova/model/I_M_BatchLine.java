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
import org.compiere.model.I_M_Batch;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for M_BatchLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_M_BatchLine 
{

    /** TableName=M_BatchLine */
    public static final String Table_Name = "M_BatchLine";

    /** AD_Table_ID=1000284 */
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

    /** Column name M_Batch_ID */
    public static final String COLUMNNAME_M_Batch_ID = "M_Batch_ID";

	/** Set M_Batch	  */
	public void setM_Batch_ID (int M_Batch_ID);

	/** Get M_Batch	  */
	public int getM_Batch_ID();

	public I_M_Batch getM_Batch() throws RuntimeException;

    /** Column name M_BatchLine_ID */
    public static final String COLUMNNAME_M_BatchLine_ID = "M_BatchLine_ID";

	/** Set M_BatchLine	  */
	public void setM_BatchLine_ID (int M_BatchLine_ID);

	/** Get M_BatchLine	  */
	public int getM_BatchLine_ID();

    /** Column name M_BatchLine_UU */
    public static final String COLUMNNAME_M_BatchLine_UU = "M_BatchLine_UU";

	/** Set M_BatchLine_UU	  */
	public void setM_BatchLine_UU (String M_BatchLine_UU);

	/** Get M_BatchLine_UU	  */
	public String getM_BatchLine_UU();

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

	public org.compiere.model.I_M_Movement getM_Movement() throws RuntimeException;

    /** Column name M_MovementLine_ID */
    public static final String COLUMNNAME_M_MovementLine_ID = "M_MovementLine_ID";

	/** Set Move Line.
	  * Inventory Move document Line
	  */
	public void setM_MovementLine_ID (int M_MovementLine_ID);

	/** Get Move Line.
	  * Inventory Move document Line
	  */
	public int getM_MovementLine_ID();

	public org.compiere.model.I_M_MovementLine getM_MovementLine() throws RuntimeException;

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

    /** Column name MoveProductType */
    public static final String COLUMNNAME_MoveProductType = "MoveProductType";

	/** Set MoveProductType	  */
	public void setMoveProductType (String MoveProductType);

	/** Get MoveProductType	  */
	public String getMoveProductType();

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

    /** Column name pcode */
    public static final String COLUMNNAME_pcode = "pcode";

	/** Set pcode	  */
	public void setpcode (String pcode);

	/** Get pcode	  */
	public String getpcode();

    /** Column name QtyOnHand */
    public static final String COLUMNNAME_QtyOnHand = "QtyOnHand";

	/** Set On Hand Quantity.
	  * On Hand Quantity
	  */
	public void setQtyOnHand (BigDecimal QtyOnHand);

	/** Get On Hand Quantity.
	  * On Hand Quantity
	  */
	public BigDecimal getQtyOnHand();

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
	
	
    /** Column name Last_ProducedProduct_ID */
    public static final String COLUMNNAME_Last_ProducedProduct_ID = "Last_ProducedProduct_ID";

	/** Set Last_ProducedProduct_ID.
	  */
	public void setLast_ProducedProduct_ID (int Last_ProducedProduct_ID);

	/** Get Last_ProducedProduct_ID.
	  */
	public int getLast_ProducedProduct_ID();
	
	
	 /** Column name Last_ProducedProduct_ID */
    public static final String COLUMNNAME_M_Locator_ID= "M_Locator_ID";

	/** Set Last_ProducedProduct_ID.
	  */
	public void setM_Locator_ID (int M_Locator_ID);

	/** Get Last_ProducedProduct_ID.
	  */
	public int getM_Locator_ID();
	
	//==========
	 /** Column name M_AttributeSetInstanceTo_ID */
    public static final String COLUMNNAME_M_AttributeSetInstanceTo_ID= "M_AttributeSetInstanceTo_ID";

	/** Set M_AttributeSetInstanceTo_ID.
	  */
	public void setM_AttributeSetInstanceTo_ID (int M_AttributeSetInstanceTo_ID);

	/** Get M_AttributeSetInstanceTo_ID.
	  */
	public int getM_AttributeSetInstanceTo_ID();
	
	//==========================converted & avgWeight
    public static final String COLUMNNAME_ConvertQty = "ConvertQty";
	public void setConvertQty (BigDecimal ConvertQty);
	public BigDecimal getConvertQty();
	
    public static final String COLUMNNAME_averageweight = "averageweight";
	public void setaverageweight (BigDecimal averageweight);
	public BigDecimal getaverageweight();
	
	
	//=================================
	
 /*   public static final String COLUMNNAME_BatchFrom = "BatchFrom";
	public void setBatchFrom (String BatchFrom);
	public String getBatchFrom();
	
	
    public static final String COLUMNNAME_BatchTo = "BatchTo";
	public void setBatchTo (String BatchTo);
	public String getBatchTo();
	
	
	
	public static final String COLUMNNAME_BPCode = "BPCode";
	public void setBPCode (String BPCode);
	public String getBPCode();
	
	/** Column name paid by 
    public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";

	public void setC_BPartner_ID (int C_BPartner_ID);

	public int getC_BPartner_ID();
*/	

	public static final String COLUMNNAME_PaidAmt= "PaidAmt";
	public void setPaidAmt(BigDecimal PaidAmt);
	public BigDecimal getPaidAmt();
	
    
	
	public static final String COLUMNNAME_Ref_M_BatchLine_ID = "Ref_M_BatchLine_ID";

	public void setRef_M_BatchLine_ID (int Ref_M_BatchLine_ID);

	public int getRef_M_BatchLine_ID();
	
	 /** Column name excessqty */
    public static final String COLUMNNAME_excessqty = "excessqty";

	public void setexcessqty (BigDecimal excessqty);

	/** Get excessqty Quantity.
	  */
	public BigDecimal getexcessqty();
	
	
	 /** Column name excessqty */
    public static final String COLUMNNAME_shortageqty = "shortageqty";

	public void setshortageqty (BigDecimal shortageqty);

	/** Get excessqty Quantity.
	  */
	public BigDecimal getshortageqty();
	
	 /** Column name excessqty */
    public static final String COLUMNNAME_sold_qty = "sold_qty";

	public void setsold_qty (BigDecimal sold_qty);

	/** Get excessqty Quantity.
	  */
	public BigDecimal getsold_qty();
	
	
	 /** Column name excessqty */
    public static final String COLUMNNAME_Price = "Price";

	public void setPrice (BigDecimal Price);

	/** Get excessqty Quantity.
	  */
	public BigDecimal getPrice();
	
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

	   /** Column name C_Order_ID */
    public static final String COLUMNNAME_C_Order_ID = "C_Order_ID";

	/** Set Order.
	  * Order
	  */
	public void setC_Order_ID (int C_Order_ID);

	/** Get Order.
	  * Order
	  */
	public int getC_Order_ID();
	
	
	
	//for gc
    public static final String COLUMNNAME_perKG = "perKG";
	public void setperKG (BigDecimal perKG);
	public BigDecimal getperKG();
	
    /** Column name TotalAmt */
    public static final String COLUMNNAME_TotalAmt = "TotalAmt";

	/** Set Total Amount.
	  * Total Amount
	  */
	public void setTotalAmt (BigDecimal TotalAmt);

	/** Get Total Amount.
	  * Total Amount
	  */
	public BigDecimal getTotalAmt();

  
    /** Column name QtyOnHand */
    public static final String COLUMNNAME_GCQty = "GCQty";

	/** Set On Hand Quantity.
	  * On Hand Quantity
	  */
	public void setGCQty (BigDecimal GCQty);

	/** Get On Hand Quantity.
	  * On Hand Quantity
	  */
	public BigDecimal getGCQty();


    /** Column name M_ProductionLine_ID */
    public static final String COLUMNNAME_M_ProductionLine_ID = "M_ProductionLine_ID";

	/** Set Production Line.
	  * Document Line representing a production
	  */
	public void setM_ProductionLine_ID (int M_ProductionLine_ID);

	/** Get Production Line.
	  * Document Line representing a production
	  */
	public int getM_ProductionLine_ID();


	
//////////////////////////////////
    /** Column name MarketPrice */
    public static final String COLUMNNAME_MarketPrice = "MarketPrice";

	/** Set Market Price	  */
	public void setMarketPrice (BigDecimal MarketPrice);

	/** Get Market Price	  */
	public BigDecimal getMarketPrice();
	
	//end


    /** Column name GCType */
    public static final String COLUMNNAME_GCType = "GCType";

	/** Set GCType	  */
	public void setGCType (String GCType);

	/** Get GCType	  */
	public String getGCType();
	
	//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//

    /** Column name ReferenceNo */
    public static final String COLUMNNAME_ReferenceNo = "ReferenceNo";

	/** Set Reference No.
	  * Your customer or vendor number at the Business Partner's site
	  */
	public void setReferenceNo (String ReferenceNo);

	/** Get Reference No.
	  * Your customer or vendor number at the Business Partner's site
	  */
	public String getReferenceNo();


    /** Column name M_BID_ID */
    public static final String COLUMNNAME_M_BID_ID = "M_BID_ID";

	/** Set M_BID	  */
	public void setM_BID_ID (int M_BID_ID);

	/** Get M_BID	  */
	public int getM_BID_ID();

	public I_M_BID getM_BID() throws RuntimeException;

    /** Column name M_BIDLine_ID */
    public static final String COLUMNNAME_M_BIDLine_ID = "M_BIDLine_ID";

	/** Set M_BIDLine	  */
	public void setM_BIDLine_ID (int M_BIDLine_ID);

	/** Get M_BIDLine	  */
	public int getM_BIDLine_ID();

	public I_M_BIDLine getM_BIDLine() throws RuntimeException;
	

    /** Column name C_BPartner_ID */
    public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";

	/** Set Business Partner .
	  * Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID);

	/** Get Business Partner .
	  * Identifies a Business Partner
	  */
	public int getC_BPartner_ID();

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException;
	
	   /** Column name Vehicle_Reg_No */
    public static final String COLUMNNAME_Vehicle_Reg_No = "Vehicle_Reg_No";

	/** Set Vehicle_Reg_No	  */
	public void setVehicle_Reg_No (String Vehicle_Reg_No);

	/** Get Vehicle_Reg_No	  */
	public String getVehicle_Reg_No();

	   /** Column name DriverName */
    public static final String COLUMNNAME_DriverName = "DriverName";

	/** Set DriverName.
	  * DriverName
	  */
	public void setDriverName (String DriverName);

	/** Get DriverName.
	  * DriverName
	  */
	public String getDriverName();
	

    /** Column name CageNo */
    public static final String COLUMNNAME_CageNo = "CageNo";

	/** Set CageNo	  */
	public void setCageNo (BigDecimal CageNo);

	/** Get CageNo	  */
	public BigDecimal getCageNo();


	

    /** Column name WeightmentSupervisor */
    public static final String COLUMNNAME_WeightmentSupervisor = "WeightmentSupervisor";

	/** Set Weightment Supervisor	  */
	public void setWeightmentSupervisor (String WeightmentSupervisor);

	/** Get Weightment Supervisor	  */
	public String getWeightmentSupervisor();
	
	   /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

	   /** Column name paymenttype */
	public static final String COLUMNNAME_paymenttype = "paymenttype";

	/** Set Comment/paymenttype.
	  * Comment or Hint
	  */
	public void setpaymenttype (String paymenttype);

	/** Get Comment/paymenttype.
	  * Comment or Hint
	  */
	public String getpaymenttype();
	

    /** Column name Phone */
    public static final String COLUMNNAME_Phone = "Phone";

	/** Set Phone.
	  * Identifies a telephone number
	  */
	public void setPhone (String Phone);

	/** Get Phone.
	  * Identifies a telephone number
	  */
	public String getPhone();

    /** Column name WeightmentSupervisor_ID */
    public static final String COLUMNNAME_WeightmentSupervisor_ID = "WeightmentSupervisor_ID";

	/** Set Weightment Supervisor	  */
	public void setWeightmentSupervisor_ID (int WeightmentSupervisor_ID);

	/** Get Weightment Supervisor	  */
	public int getWeightmentSupervisor_ID();
	
	   /** Column name mrno */
    public static final String COLUMNNAME_mrno = "mrno";

	/** Set mrno	  */
	public void setmrno (String mrno);

	/** Get mrno	  */
	public String getmrno();
	

    /** Column name DiscountAmt */
    public static final String COLUMNNAME_DiscountAmt = "DiscountAmt";

	/** Set Discount Amount.
	  * Calculated amount of discount
	  */
	public void setDiscountAmt (BigDecimal DiscountAmt);

	/** Get Discount Amount.
	  * Calculated amount of discount
	  */
	public BigDecimal getDiscountAmt();
	
	//================= for Trading-Chilled Chicken Meat @09jul2023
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
	//end 
	//=======================end @DC@========================//
	
}
