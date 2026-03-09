/**********************************************************************
 * This file is part of Adempiere ERP Bazaar                          *
 * http://www.adempiere.org                                           *
 *                                                                    *
 * Copyright (C) Trifon Trifonov.                                     *
 * Copyright (C) Contributors                                         *
 *                                                                    *
 * This program is free software;
 you can redistribute it and/or      *
 * modify it under the terms of the GNU General Public License        *
 * as published by the Free Software Foundation;
 either version 2     *
 * of the License, or (at your option) any later version.             *
 *                                                                    *
 * This program is distributed in the hope that it will be useful,    *
 * but WITHOUT ANY WARRANTY;
 without even the implied warranty of     *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the       *
 * GNU General Public License for more details.                       *
 *                                                                    *
 * You should have received a copy of the GNU General Public License  *
 * along with this program;
 if not, write to the Free Software        *
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston,         *
 * MA 02110-1301, USA.                                                *
 *                                                                    *
 * Contributors:                                                      *
 * - Trifon Trifonov (trifonnt@users.sourceforge.net)                 *
 *                                                                    *
 * Sponsors:                                                          *
 * - Company (http://www.site.com)                                    *
 **********************************************************************/
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_ProductionData
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_ProductionData 
{

    /** TableName=T_ProductionData */
    public static final String Table_Name = "T_ProductionData";

    /** AD_Table_ID=1000223 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name BodyWeight */
    public static final String COLUMNNAME_BodyWeight = "BodyWeight";

	/** Set Body Weight	  */
	public void setBodyWeight (BigDecimal BodyWeight);

	/** Get Body Weight	  */
	public BigDecimal getBodyWeight();

    /** Column name Day */
    public static final String COLUMNNAME_Day = "Day";

	/** Set Day	  */
	public void setDay (int Day);

	/** Get Day	  */
	public int getDay();
	
	
	
	  /** Column name Day */
    public static final String COLUMNNAME_Flock = "Flock";

	/** Set Day	  */
	public void setFlock (String Flock);

	/** Get Day	  */
	public String getFlock();	
	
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
	
	public static final String COLUMNNAME_M_Inventory_ID = "M_Inventory_ID";
	
	/** Set Locator.
	  * Warehouse Locator
	  */
	public void setM_Inventory_ID (int M_Inventory_ID);

	/** Get Locator.
	  * Warehouse Locator
	  */
	public int getM_Inventory_ID();
	
	
	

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
	
	//Ayesha@18/12/2019
	
	/** Column name ProductValue */
    public static final String COLUMNNAME_ProductValue = "ProductValue";

	/** Set ProductValue.
	  */
	public void setProductValue(String ProductValue);

	/** Get ProductValue.
	  */
	public String getProductValue();

 
	
    /** Column name isProcessed */
    public static final String COLUMNNAME_isProcessed = "isProcessed";

	/** Set isProcessed	  */
	public void setisProcessed (boolean isProcessed);

	/** Get isProcessed	  */
	public boolean isProcessed();

    /** Column name Light_Hours */
    public static final String COLUMNNAME_Light_Hours = "Light_Hours";

	/** Set Light Hours.
	  * Receive  hours of light daily
	  */
	public void setLight_Hours (BigDecimal Light_Hours);

	/** Get Light Hours.
	  * Receive  hours of light daily
	  */
	public BigDecimal getLight_Hours();
	
	
	 /** Column name TotalEggQty */
    public static final String COLUMNNAME_TotalEggQty = "TotalEggQty";

	/** Set TotalEggQty.
	  */
	public void setTotalEggQty (BigDecimal TotalEggQty);

	/** Get TotalEggQty
	  */
	public BigDecimal getTotalEggQty();
	
	
	
	
	

    /** Column name maxtemp */
    public static final String COLUMNNAME_maxtemp = "maxtemp";

	/** Set maxtemp	  */
	public void setmaxtemp (BigDecimal maxtemp);

	/** Get maxtemp	  */
	public BigDecimal getmaxtemp();

    /** Column name mintemp */
    public static final String COLUMNNAME_mintemp = "mintemp";

	/** Set mintemp	  */
	public void setmintemp (BigDecimal mintemp);

	/** Get mintemp	  */
	public BigDecimal getmintemp();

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
	
	
	
	
	
	 /** Column name A_EggQty */
    public static final String COLUMNNAME_A_EggQty = "A_EggQty";

	/** Set  A_EggQty
	  */
	public void setA_EggQty (BigDecimal A_EggQty);

	/** Get  A_EggQty
	  */
	public BigDecimal getA_EggQty();
	
	
	 /** Column name B_EggQty */
    public static final String COLUMNNAME_B_EggQty = "B_EggQty";

	/** Set  B_EggQty
	  */
	public void setB_EggQty (BigDecimal B_EggQty);

	/** Get  B_EggQty
	  */
	public BigDecimal getB_EggQty();
	
	
	 /** Column name C_EggQty */
    public static final String COLUMNNAME_C_EggQty = "C_EggQty";

	/** Set  C_EggQty
	  */
	public void setC_EggQty (BigDecimal C_EggQty);

	/** Get  C_EggQty
	  */
	public BigDecimal getC_EggQty();
	

	 /** Column name BrokenAndCrushedEggQty */
    public static final String COLUMNNAME_BrokenAndCrushedEggQty = "BrokenAndCrushedEggQty";

	/** Set  BrokenAndCrushedEggQty
	  */
	public void setBrokenAndCrushedEggQty (BigDecimal BrokenAndCrushedEggQty);

	/** Get  BrokenAndCrushedEggQty
	  */
	public BigDecimal getBrokenAndCrushedEggQty();
	
	
	
	
	
	
	
	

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

	public I_M_Product getM_Product() throws Exception;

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

	public org.eevolution.model.I_PP_Order getPP_Order() throws Exception;

    /** Column name QtyOnHand */
    public static final String COLUMNNAME_Qty = "Qty";

	/** Set On Hand Quantity.
	  * On Hand Quantity
	  */
	public void setQty (BigDecimal Qty);

	/** Get On Hand Quantity.
	  * On Hand Quantity
	  */
	public BigDecimal getQty();
	
	

	public BigDecimal getMaleBPQty();
	
	/** Column name eggwght */
    public static final String COLUMNNAME_eggwght = "eggwght";

	/** Set eggwght	  */
	public void seteggwght (BigDecimal eggwght);

	/** Get eggwght	  */
	public BigDecimal geteggwght();

    /** Column name T_Date */
    public static final String COLUMNNAME_T_Date = "T_Date";

	/** Set Date	  */
	public void setT_Date (Timestamp T_Date);

	/** Get Date	  */
	public Timestamp getT_Date();

    /** Column name T_ProductionData_ID */
    public static final String COLUMNNAME_T_ProductionData_ID = "T_ProductionData_ID";

	/** Set T_ProductionData	  */
	public void setT_ProductionData_ID (int T_ProductionData_ID);

	/** Get T_ProductionData	  */
	public int getT_ProductionData_ID();

    /** Column name Uniformity */
    public static final String COLUMNNAME_Uniformity = "Uniformity";

	/** Set Uniformity	  */
	public void setUniformity (BigDecimal Uniformity);

	/** Get Uniformity	  */
	public BigDecimal getUniformity();
	
	
	/** Column name SaleQty */
    public static final String COLUMNNAME_SaleQty = "SaleQty";

	/** Set SaleQty	  */
	public void setSaleQty (BigDecimal SaleQty);

	/** Get SaleQty	  */
	public BigDecimal getSaleQty();
	
	
	
	/** Column name MovementQty */
    public static final String COLUMNNAME_MovementQty = "MovementQty";

	/** Set MovementQty	  */
	public void setMovementQty (BigDecimal MovementQty);

	/** Get MovementQty	  */
	public BigDecimal getMovementQty();
	
	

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

    /** Column name Water_consumption */
    public static final String COLUMNNAME_Water_consumption = "Water_consumption";

	/** Set Water_consumption	  */
	public void setWater_consumption (BigDecimal Water_consumption);

	/** Get Water_consumption	  */
	public BigDecimal getWater_consumption();
	
	
	
	
	// @Ayesha 17/12/1019 
	 /** Column name AppExp */
    public static final String COLUMNNAME_AppExp = "AppExp";

	/** Set AppExp.
	  *
	  */
	public void setAppExp (BigDecimal AppExp);

	/** Get AppExp.
	  */
	public BigDecimal getAppExp();
	
	
	 /** Column name CrackedQty */
    public static final String COLUMNNAME_CrackedQty = "CrackedQty";

	/** Set CrackedQty.
	  */
	public void setCrackedQty(BigDecimal CrackedQty);

	/** Get CrackedQty.
	  */
	public BigDecimal getCrackedQty();
	
	
	 /** Column name DamagedQty */
    public static final String COLUMNNAME_DamagedQty = "DamagedQty";

	/** Set DamagedQty.
	  */
	public void setDamagedQty(BigDecimal DamagedQty);

	/** Get DamagedQty.
	  */
	public BigDecimal getDamagedQty();
	

	
	 /** Column name CandlingQty */
    public static final String COLUMNNAME_CandlingQty = "CandlingQty";

	/** Set CandlingQty.
	  */
	public void setCandlingQty(BigDecimal CandlingQty);

	/** Get CandlingQty.
	  */
	public BigDecimal getCandlingQty();
	
	 /** Column name UnhatchedQty */
    public static final String COLUMNNAME_UnhatchedQty = "UnhatchedQty";

	/** Set UnhatchedQty.
	  */
	public void setUnhatchedQty(BigDecimal UnhatchedQty);

	/** Get UnhatchedQty.
	  */
	public BigDecimal getUnhatchedQty();
	
	
	 /** Column name BurstQty */
    public static final String COLUMNNAME_BurstQty = "BurstQty";

	/** Set BurstQty.
	  */
	public void setBurstQty(BigDecimal BurstQty);

	/** Get BurstQty.
	  */
	public BigDecimal getBurstQty();
	
	
	 /** Column name ChickA */
    public static final String COLUMNNAME_ChickA = "ChickA";

	/** Set ChickA.
	  */
	public void setChickA(BigDecimal ChickA);

	/** Get ChickA.
	  */
	public BigDecimal getChickA();
	

	 /** Column name ChickB */
    public static final String COLUMNNAME_ChickB = "ChickB";

	/** Set ChickB.
	  */
	public void setChickB(BigDecimal ChickB);

	/** Get ChickB.
	  */
	public BigDecimal getChickB();
	
	
	 /** Column name ChickC */
    public static final String COLUMNNAME_ChickC = "ChickC";

	/** Set ChickC.
	  */
	public void setChickC(BigDecimal ChickC);

	/** Get ChickC.
	  */
	public BigDecimal getChickC();
	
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
	
	//0000_product
	public static final String COLUMNNAME_M_Product000_ID="M_Product000_ID";	
	public void setM_Product000_ID (int M_Product000_ID);	
	public int getM_Product000_ID();
	
	//meatqty
	
	public static final String COLUMNNAME_ToatalMeatQty="ToatalMeatQty";
	public void setToatalMeatQty(BigDecimal ToatalMeatQty);
	public BigDecimal getToatalMeatQty();
	
	
	//convertedQty
	
	public static final String COLUMNNAME_ConvertedBirdQty="ConvertedBirdQty";
	public void setConvertedBirdQty(BigDecimal ConvertedBirdQty);
	public BigDecimal getConvertedBirdQty();
	
	
	//avgqty
	public static final String COLUMNNAME_AvgMeatQty="AvgMeatQty";
	public void setAvgMeatQty(BigDecimal AvgMeatQty);
	public BigDecimal getAvgMeatQty();
	
	//production_id	
    public static final String COLUMNNAME_M_Production_ID = "M_Production_ID";	
	public void setM_Production_ID (int M_Production_ID);
	public int getM_Production_ID();
	
	//movement ID
	public static final String COLUMNNAME_M_Movement_ID = "M_Movement_ID";	
	public void setM_Movement_ID (int M_Movement_ID);
	public int getM_Movement_ID();
	
	
	 /** Column name setter Locator id */
    public static final String COLUMNNAME_setter_id = "setter_id";

	/** Set setter Locator.
	  * Warehouse Locator
	  */
	public void setSetter_ID (int setter_id);

	/** Get Setter Locator.
	  * Warehouse Locator
	  */
	public int getSetter_ID();
	
	 /** Column name hatcher Locator id */
    public static final String COLUMNNAME_hatcher_id = "hatcher_id";

	/** Set hatcher Locator.
	  * Warehouse Locator
	  */
	public void setHatcher_ID (int hatcher_id);

	/** Get hatcher Locator.
	  * Warehouse Locator
	  */
	public int getHatcher_ID();
	
	//---
	
	
	//FemaleAQty
	public static final String COLUMNNAME_FemaleAQty="FemaleAQty";
	public void setFemaleAQty(BigDecimal FemaleAQty);
	public BigDecimal getFemaleAQty();
	
	//FemaleBPQty
	public static final String COLUMNNAME_FemaleBPQty="FemaleBPQty";
	public void setFemaleBPQty(BigDecimal FemaleBPQty);
	public BigDecimal getFemaleBPQty();
	
	///MaleAComQty
	public static final String COLUMNNAME_MaleAComQty="MaleAComQty";
	public void setMaleAComQty(BigDecimal MaleAComQty);
	public BigDecimal getMaleAComQty();
	
	//MaleBPPlusQty
	public static final String COLUMNNAME_MaleBPPlusQty="MaleBPPlusQty";
	public void setMaleBPPlusQty(BigDecimal MaleBPPlusQty);
	public BigDecimal getMaleBPPlusQty();
	
	//MaleBQty
	public static final String COLUMNNAME_MaleBQty="MaleBQty";
	public void setMaleBQty(BigDecimal MaleBQty);
	public BigDecimal getMaleBQty();
	
	///MaleAQty
	public static final String COLUMNNAME_MaleAQty="MaleAQty";
	public void setMaleAQty(BigDecimal MaleAQty);
	public BigDecimal getMaleAQty();
	
	//MaleBPQty
	public static final String COLUMNNAME_MaleBPQty="MaleBPQty";
	public void setMaleBPQty(BigDecimal MaleBPQty);
	
	
	//FemaleAComQty
	public static final String COLUMNNAME_FemaleAComQty="FemaleAComQty";
	public void setFemaleAComQty(BigDecimal FemaleAComQty);
	public BigDecimal geFemaleAComQty();
	
	//FemaleBPPlusQty
	public static final String COLUMNNAME_FemaleBPPlusQty="FemaleBPPlusQty";
	public void setFemaleBPPlusQty(BigDecimal FemaleBPPlusQty);
	public BigDecimal geFemaleBPPlusQty();
	
	//FemaleBQty
	public static final String COLUMNNAME_FemaleBQty="FemaleBQty";
	public void setFemaleBQty(BigDecimal FemaleBQty);
	public BigDecimal geFemaleBQty();
	
	//=====================================================================================
	/** Column name Price */
    public static final String COLUMNNAME_Price = "Price";

	/** Set Price	  */
	public void setPrice (BigDecimal Price);

	/** Get Price	  */
	public BigDecimal getPrice();
	
	/** Column name Price */
    public static final String COLUMNNAME_Weight = "Weight";

	/** Set Price	  */
	public void setWeight (BigDecimal Weight);

	/** Get Price	  */
	public BigDecimal getWeight();
	
	public static final String COLUMNNAME_ConvertedMeatQty = "ConvertedMeatQty";
    public void setConvertedMeatQty (BigDecimal ConvertedMeatQty);
    public BigDecimal getConvertedMeatQty();
    
    public static final String COLUMNNAME_MS_PP_Order_ID = "MS_PP_Order_ID";
    public void setMS_PP_Order_ID (int MS_PP_Order_ID);
    public int getMS_PP_Order_ID();
    
    ///==================================================================
    ///AComQty
  	public static final String COLUMNNAME_AComQty="AComQty";
  	public void setAComQty(BigDecimal AComQty);
  	public BigDecimal getAComQty();
  	
  	///BComQty
  	public static final String COLUMNNAME_BComQty="BComQty";
  	public void setBComQty(BigDecimal BComQty);
  	public BigDecimal getBComQty();
  	
  	///BPComQty
  	public static final String COLUMNNAME_BPComQty="BPComQty";
  	public void setBPComQty(BigDecimal BPComQty);
  	public BigDecimal getBPComQty(); 
  	
  	/** Column name C_Invoice_ID */
    public static final String COLUMNNAME_C_Invoice_ID = "C_Invoice_ID";

	/** Set Invoice.
	  * Invoice Identifier
	  */
	public void setC_Invoice_ID (int C_Invoice_ID);

	/** Get Invoice.
	  * Invoice Identifier
	  */
	public int getC_Invoice_ID();

	 /** Column name M_AttributeSetInstanceTo_ID */
    public static final String COLUMNNAME_M_AttributeSetInstanceTo_ID= "M_AttributeSetInstanceTo_ID";

	/** Set M_AttributeSetInstanceTo_ID.
	  */
	public void setM_AttributeSetInstanceTo_ID (int M_AttributeSetInstanceTo_ID);

	/** Get M_AttributeSetInstanceTo_ID.
	  */
	public int getM_AttributeSetInstanceTo_ID();
	
	public static final String COLUMNNAME_BatchNo = "BatchNo";

	/** BatchNo	  */
	public void setBatchNo (String BatchNo);

	/** Get BatchNo	  */
	public String getBatchNo();
	
	public static final String COLUMNNAME_Processed = "Processed";

	/** Set Processed.
	  * The document has been processed
	  */
	public void setProcessed (boolean Processed);

	/** Get Processed.
	  * The document has been processed
	  */
	public boolean isProcessd();
	
	/** Column name isProcessed */
    public static final String COLUMNNAME_IsCalculated = "IsCalculated";

	/** Set isProcessed	  */
	public void setIsCalculated (boolean IsCalculated);

	/** Get isProcessed	  */
	public boolean IsCalculated();
	
	public static final String COLUMNNAME_UsageQuantity="UsageQuantity";
	public void setUsageQuantity(BigDecimal UsageQuantity);
	public BigDecimal getUsageQuantity();
	
	public static final String COLUMNNAME_Reference = "Reference";
    public void setReference (int Reference);
    public int getReference();
	
	
}
