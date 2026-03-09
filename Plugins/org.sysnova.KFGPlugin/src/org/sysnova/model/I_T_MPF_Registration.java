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

/** Generated Interface for T_MPF_Registration
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_MPF_Registration 
{

    /** TableName=T_MPF_Registration */
    public static final String Table_Name = "T_MPF_Registration";

    /** AD_Table_ID=1000160 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name bag_weight */
    public static final String COLUMNNAME_bags_weight = "bags_weight";

	/** Set Bags' weight	  */
	public void setbags_weight (BigDecimal bag_weight);

	/** Get Bags' weight	  */
	public BigDecimal getbags_weight();
	
	
    /** Column name bag_weight */
    public static final String COLUMNNAME_loading_cost= "loading_cost";

	/** Set Bags' weight	  */
	public void setloading_cost (BigDecimal loading_cost);

	/** Get Bags' weight	  */
	public BigDecimal getloading_cost();
	
	
	
    /** Column name weight */
    public static final String COLUMNNAME_Weight1 = "Weight1";

	/** Set Bags' weight	  */
	public void setWeight1 (BigDecimal Weight1);

	/** Get Bags' weight	  */
	public BigDecimal getWeight1();
	
	
	/** Column name weight */
    public static final String COLUMNNAME_Weight2 = "Weight2";

	/** Set Bags' weight	  */
	public void setWeight2 (BigDecimal Weight2);

	/** Get Bags' weight	  */
	public BigDecimal getWeight2();
	
	
	/** Column name weight */
    public static final String COLUMNNAME_Weight3 = "Weight3";

	/** Set Bags' weight	  */
	public void setWeight3 (BigDecimal Weight3);

	/** Get Bags' weight	  */
	public BigDecimal getWeight3();
	
	
	/** Column name weight */
    public static final String COLUMNNAME_Weight4 = "Weight4";

	/** Set Bags' weight	  */
	public void setWeight4 (BigDecimal Weight4);

	/** Get Bags' weight	  */
	public BigDecimal getWeight4();
	
	

    /** Column name broken_percentage */
    public static final String COLUMNNAME_broken_percentage = "broken_percentage";

	/** Set broken_percentage	  */
	public void setbroken_percentage (BigDecimal broken_percentage);

	/** Get broken_percentage	  */
	public BigDecimal getbroken_percentage();

    /** Column name broken_qty */
    public static final String COLUMNNAME_broken_qty = "broken_qty";

	/** Set broken_qty	  */
	public void setbroken_qty (BigDecimal broken_qty);

	/** Get broken_qty	  */
	public BigDecimal getbroken_qty();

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
	
	/** Get Processed.
	  * The document has been processed
	  */
	public boolean IsComplete();

   /** Column name Processing */
   public static final String COLUMNNAME_IsComplete = "IsComplete";

	/** Set Process Now	  */
	public void setIsComplete (boolean IsComplete);
	
	
	/** Get Processed.
	  * The document has been processed
	  */
	public boolean IsReadyForBill();

  /** Column name Processing */
  public static final String COLUMNNAME_IsReadyForBill = "IsReadyForBill";

	/** Set Process Now	  */
	public void setIsReadyForBill (boolean IsReadyForBill);
	
	

	public I_C_BPartner getC_BPartner() throws Exception;

    /** Column name Challan_No */
    public static final String COLUMNNAME_Challan_No = "Challan_No";

	/** Set Challan_No	  */
	public void setChallan_No (String Challan_No);

	/** Get Challan_No	  */
	public String getChallan_No();
	
	
    /** Column name Challan_No */
    public static final String COLUMNNAME_drycostmemo = "drycostmemo";

	/** Set Challan_No	  */
	public void setdrycostmemo (String drycostmemo);

	/** Get Challan_No	  */
	public String getdrycostmemo();
	
	
    /** Column name Challan_No */
    public static final String COLUMNNAME_loadcostmemo = "loadcostmemo";

	/** Set Challan_No	  */
	public void setloadcostmemo (String loadcostmemo);

	/** Get Challan_No	  */
	public String getloadcostmemo();
	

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

	public I_C_Order getC_Order() throws Exception;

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

    /** Column name drying_qty */
    public static final String COLUMNNAME_drying_qty = "drying_qty";

	/** Set drying_qty	  */
	public void setdrying_qty (BigDecimal drying_qty);

	/** Get drying_qty	  */
	public BigDecimal getdrying_qty();
	
    /** Column name drying_qty */
    public static final String COLUMNNAME_rejected_bags = "rejected_bags";

	/** Set drying_qty	  */
	public void setrejected_bags (BigDecimal rejected_bags);

	/** Get drying_qty	  */
	public BigDecimal getrejected_bags();

    /** Column name dust_percentage */
    public static final String COLUMNNAME_dust_percentage = "dust_percentage";

	/** Set dust_percentage	  */
	public void setdust_percentage (BigDecimal dust_percentage);

	/** Get dust_percentage	  */
	public BigDecimal getdust_percentage();

    /** Column name dust_qty */
    public static final String COLUMNNAME_dust_qty = "dust_qty";

	/** Set dust_qty	  */
	public void setdust_qty (BigDecimal dust_qty);

	/** Get dust_qty	  */
	public BigDecimal getdust_qty();

    /** Column name fungus_percentage */
    public static final String COLUMNNAME_fungus_percentage = "fungus_percentage";

	/** Set fungus_percentage	  */
	public void setfungus_percentage (BigDecimal fungus_percentage);

	/** Get fungus_percentage	  */
	public BigDecimal getfungus_percentage();

    /** Column name fungus_qty */
    public static final String COLUMNNAME_fungus_qty = "fungus_qty";

	/** Set fungus_qty	  */
	public void setfungus_qty (BigDecimal fungus_qty);

	/** Get fungus_qty	  */
	public BigDecimal getfungus_qty();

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

    /** Column name InTime */
    public static final String COLUMNNAME_InTime = "InTime";

	/** Set InTime	  */
	public void setInTime (Timestamp InTime);

	/** Get InTime	  */
	public Timestamp getInTime();
	
	
	/** Column name InTime */
    public static final String COLUMNNAME_ExitTime = "ExitTime";

	/** Set InTime	  */
	public void setExitTime (Timestamp ExitTime);

	/** Get InTime	  */
	public Timestamp getExitTime();
	

    /** Column name manual_mr */
    public static final String COLUMNNAME_manual_mr = "manual_mr";

	/** Set manual_mr	  */
	public void setmanual_mr (String manual_mr);

	/** Get manual_mr	  */
	public String getmanual_mr();

    /** Column name M_InOut_ID */
    public static final String COLUMNNAME_M_InOut_ID = "M_InOut_ID";

	/** Set Shipment/Receipt.
	  * Material Shipment Document
	  */
	public void setM_InOut_ID (int M_InOut_ID);

	/** Get Shipment/Receipt.
	  * Material Shipment Document
	  */
	public int getM_InOut_ID();

	public I_M_InOut getM_InOut() throws Exception;

    /** Column name moisture_percentage */
    public static final String COLUMNNAME_moisture_percentage = "moisture_percentage";

	/** Set Moisture Percentage	  */
	public void setmoisture_percentage (BigDecimal moisture_percentage);

	/** Get Moisture Percentage	  */
	public BigDecimal getmoisture_percentage();

    /** Column name moisture_qty */
    public static final String COLUMNNAME_moisture_qty = "moisture_qty";

	/** Set moisture_qty	  */
	public void setmoisture_qty (BigDecimal moisture_qty);

	/** Get moisture_qty	  */
	public BigDecimal getmoisture_qty();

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
	
	
    /** Column name mpf_no */
    public static final String COLUMNNAME_MPF_No = "MPF_No";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setMPF_No (String MPF_No);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getMPF_No();
	
	

    /** Column name net_weight */
    public static final String COLUMNNAME_net_weight = "net_weight";

	/** Set net_weight	  */
	public void setnet_weight (BigDecimal net_weight);

	/** Get net_weight	  */
	public BigDecimal getnet_weight();

    /** Column name other_percentage */
    public static final String COLUMNNAME_other_percentage = "other_percentage";

	/** Set other_percentage	  */
	public void setother_percentage (BigDecimal other_percentage);

	/** Get other_percentage	  */
	public BigDecimal getother_percentage();
	
	
	/** Column name other_percentage */
    public static final String COLUMNNAME_Challan_Bags = "Challan_Bags";

	/** Set other_percentage	  */
	public void setChallan_Bags (BigDecimal Challan_Bags);

	/** Get other_percentage	  */
	public BigDecimal getChallan_Bags();
	
	
	/** Column name other_percentage */
    public static final String COLUMNNAME_Total_Deduction = "Total_Deduction";

	/** Set other_percentage	  */
	public void setTotal_Deduction (BigDecimal Total_Deduction);

	/** Get other_percentage	  */
	public BigDecimal getTotal_Deduction();
	
	
	/** Column name Net_Rcved */
    public static final String COLUMNNAME_Net_Rcved = "Net_Rcved";

	/** Set Net_Rcved	  */
	public void setNet_Rcved (BigDecimal Net_Rcved);

	/** Get Net_Rcved	  */
	public BigDecimal getNet_Rcved();
	

    /** Column name other_qty */
    public static final String COLUMNNAME_other_qty = "other_qty";

	/** Set other_qty	  */
	public void setother_qty (BigDecimal other_qty);

	/** Get other_qty	  */
	public BigDecimal getother_qty();

    /** Column name received_bags */
    public static final String COLUMNNAME_received_bags = "received_bags";

	/** Set received_bags	  */
	public void setreceived_bags (BigDecimal received_bags);

	/** Get received_bags	  */
	public BigDecimal getreceived_bags();
	
	/** Column name received_bags */
    public static final String COLUMNNAME_drier_received_bags = "drier_received_bags";

	/** Set received_bags	  */
	public void setdrier_received_bags (BigDecimal drier_received_bags);

	/** Get received_bags	  */
	public BigDecimal getdrier_received_bags();
	
	/** Column name received_bags */
    public static final String COLUMNNAME_drier_bags_weight = "drier_bags_weight";

	/** Set received_bags	  */
	public void setdrier_bags_weight (BigDecimal drier_bags_weight);

	/** Get received_bags	  */
	public BigDecimal getdrier_bags_weight();
	

    /** Column name received_date */
    public static final String COLUMNNAME_received_date = "received_date";

	/** Set received_date	  */
	public void setreceived_date (Timestamp received_date);

	/** Get received_date	  */
	public Timestamp getreceived_date();

    /** Column name Registration_NO */
    public static final String COLUMNNAME_Registration_NO = "Registration_NO";

	/** Set Registration_NO	  */
	public void setRegistration_NO (String Registration_NO);

	/** Get Registration_NO	  */
	public String getRegistration_NO();

    /** Column name T_MPF_Registration_ID */
    public static final String COLUMNNAME_T_MPF_Registration_ID = "T_MPF_Registration_ID";

	/** Set T_MPF_Registration	  */
	public void setT_MPF_Registration_ID (int T_MPF_Registration_ID);

	/** Get T_MPF_Registration	  */
	public int getT_MPF_Registration_ID();

    /** Column name Truck_No */
    public static final String COLUMNNAME_Truck_No = "Truck_No";

	/** Set Truck_No	  */
	public void setTruck_No (String Truck_No);

	/** Get Truck_No	  */
	public String getTruck_No();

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

    /** Column name Weight */
    public static final String COLUMNNAME_Weight = "Weight";

	/** Set Weight.
	  * Weight of a product
	  */
	public void setWeight (BigDecimal Weight);

	/** Get Weight.
	  * Weight of a product
	  */
	public BigDecimal getWeight();
	
	
	/** Column name Weight */
    public static final String COLUMNNAME_Bags_Weight = "Bags_Weight";

	/** Set Weight.
	  * Weight of a product
	  */
	public void setBags_Weight (BigDecimal Bags_Weight);

	/** Get Weight.
	  * Weight of a product
	  */
	public BigDecimal getBags_Weight();
	//=======================================Ayesha 13/06/2020
	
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
	
    /** Column name IsActive */
    public static final String COLUMNNAME_IsDrier = "IsDrier";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsDrier (boolean IsDrier);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean IsDrier();
	
	//===============================================Ayesha 13/06/2020
    /** Column name Weight */
    public static final String COLUMNNAME_deductedTK = "deductedTK";

	/** Set Weight.
	  * Weight of a product
	  */
	public void setdeductedTK (BigDecimal deductedTK);

	/** Get Weight.
	  * Weight of a product
	  */
	public BigDecimal getdeductedTK();
	
	
    /** Column name Weight */
    public static final String COLUMNNAME_UnloadingChargePerKG = "UnloadingChargePerKG";

	/** Set Weight.
	  * Weight of a product
	  */
	public void setUnloadingChargePerKG (BigDecimal UnloadingChargePerKG);

	/** Get Weight.
	  * Weight of a product
	  */
	public BigDecimal getUnloadingChargePerKG();
	
}

