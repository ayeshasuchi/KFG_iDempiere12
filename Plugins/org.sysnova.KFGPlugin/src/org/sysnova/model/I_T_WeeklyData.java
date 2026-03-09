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

/** Generated Interface for T_WeeklyData
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_WeeklyData 
{

    /** TableName=T_WeeklyData */
    public static final String Table_Name = "T_WeeklyData";

    /** AD_Table_ID=1000124 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name day_count */
    public static final String COLUMNNAME_day_count = "day_count";

	/** Set day_count	  */
	public void setday_count (int day_count);

	/** Get day_count	  */
	public int getday_count();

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

    /** Column name Egg_M_Product_ID */
    public static final String COLUMNNAME_Egg_M_Product_ID = "Egg_M_Product_ID";

	/** Set Egg_M_Product_ID	  */
	public void setEgg_M_Product_ID (int Egg_M_Product_ID);

	/** Get Egg_M_Product_ID	  */
	public int getEgg_M_Product_ID();

    /** Column name EggQty */
    public static final String COLUMNNAME_EggQty = "EggQty";

	/** Set EggQty	  */
	public void setEggQty (BigDecimal EggQty);

	/** Get EggQty	  */
	public BigDecimal getEggQty();

    /** Column name FLF_BirdQty */
    public static final String COLUMNNAME_FLF_BirdQty = "FLF_BirdQty";

	/** Set FLF_BirdQty	  */
	public void setFLF_BirdQty (BigDecimal FLF_BirdQty);

	/** Get FLF_BirdQty	  */
	public BigDecimal getFLF_BirdQty();

    /** Column name FLF_BodyWeight */
    public static final String COLUMNNAME_FLF_BodyWeight = "FLF_BodyWeight";

	/** Set FLF_BodyWeight	  */
	public void setFLF_BodyWeight (BigDecimal FLF_BodyWeight);

	/** Get FLF_BodyWeight	  */
	public BigDecimal getFLF_BodyWeight();
	
	
    /** Column name FLF_BodyWeight */
    public static final String COLUMNNAME_EGG_Weight = "EGG_Weight";

	/** Set FLF_BodyWeight	  */
	public void setEGG_Weight (BigDecimal EGG_Weight);

	/** Get FLF_BodyWeight	  */
	public BigDecimal getEGG_Weight();

    /** Column name FLF_Feedconsumption */
    public static final String COLUMNNAME_FLF_Feedconsumption = "FLF_Feedconsumption";

	/** Set FLF_Feedconsumption	  */
	public void setFLF_Feedconsumption (BigDecimal FLF_Feedconsumption);

	/** Get FLF_Feedconsumption	  */
	public BigDecimal getFLF_Feedconsumption();

    /** Column name FLF_Mortality */
    public static final String COLUMNNAME_FLF_Mortality = "FLF_Mortality";

	/** Set FLF_Mortality	  */
	public void setFLF_Mortality (BigDecimal FLF_Mortality);

	/** Get FLF_Mortality	  */
	public BigDecimal getFLF_Mortality();
	
	
    /** Column name A_HatchedEggQty */
    public static final String COLUMNNAME_A_HatchedEggQty = "A_HatchedEggQty";

	/** Set A_HatchedEggQty	  */
	public void setA_HatchedEggQty (BigDecimal A_HatchedEggQty);

	/** Get A_HatchedEggQty	  */
	public BigDecimal getA_HatchedEggQty();
	
    /** Column name B_HatchedEggQty */
    public static final String COLUMNNAME_B_HatchedEggQty = "B_HatchedEggQty";

	/** Set B_HatchedEggQty	  */
	public void setB_HatchedEggQty (BigDecimal B_HatchedEggQty);

	/** Get B_HatchedEggQty	  */
	public BigDecimal getB_HatchedEggQty();

    /** Column name FLF_M_Product_ID */
    public static final String COLUMNNAME_FLF_M_Product_ID = "FLF_M_Product_ID";

	/** Set FLF_M_Product_ID	  */
	public void setFLF_M_Product_ID (int FLF_M_Product_ID);

	/** Get FLF_M_Product_ID	  */
	public int getFLF_M_Product_ID();

    /** Column name FLF_OpeningQty */
    public static final String COLUMNNAME_FLF_OpeningQty = "FLF_OpeningQty";

	/** Set FLF_OpeningQty.
	  * FLF_OpeningQty
	  */
	public void setFLF_OpeningQty (BigDecimal FLF_OpeningQty);

	/** Get FLF_OpeningQty.
	  * FLF_OpeningQty
	  */
	public BigDecimal getFLF_OpeningQty();

    /** Column name FLF_PurchaseQty */
    public static final String COLUMNNAME_FLF_PurchaseQty = "FLF_PurchaseQty";

	/** Set FLF_PurchaseQty	  */
	public void setFLF_PurchaseQty (BigDecimal FLF_PurchaseQty);

	/** Get FLF_PurchaseQty	  */
	public BigDecimal getFLF_PurchaseQty();

    /** Column name FLF_SoldQty */
    public static final String COLUMNNAME_FLF_SoldQty = "FLF_SoldQty";

	/** Set FLF_SoldQty	  */
	public void setFLF_SoldQty (BigDecimal FLF_SoldQty);

	/** Get FLF_SoldQty	  */
	public BigDecimal getFLF_SoldQty();

    /** Column name FLF_TotalBirdQty */
    public static final String COLUMNNAME_FLF_TotalBirdQty = "FLF_TotalBirdQty";

	/** Set FLF_TotalBirdQty	  */
	public void setFLF_TotalBirdQty (BigDecimal FLF_TotalBirdQty);

	/** Get FLF_TotalBirdQty	  */
	public BigDecimal getFLF_TotalBirdQty();

    /** Column name FLF_Uniformity */
    public static final String COLUMNNAME_FLF_Uniformity = "FLF_Uniformity";

	/** Set FLF_Uniformity	  */
	public void setFLF_Uniformity (BigDecimal FLF_Uniformity);

	/** Get FLF_Uniformity	  */
	public BigDecimal getFLF_Uniformity();

    /** Column name FLM_BirdQty */
    public static final String COLUMNNAME_FLM_BirdQty = "FLM_BirdQty";

	/** Set FLM_BirdQty	  */
	public void setFLM_BirdQty (BigDecimal FLM_BirdQty);

	/** Get FLM_BirdQty	  */
	public BigDecimal getFLM_BirdQty();

    /** Column name FLM_BodyWeight */
    public static final String COLUMNNAME_FLM_BodyWeight = "FLM_BodyWeight";

	/** Set FLM_BodyWeight	  */
	public void setFLM_BodyWeight (BigDecimal FLM_BodyWeight);

	/** Get FLM_BodyWeight	  */
	public BigDecimal getFLM_BodyWeight();

    /** Column name FLM_Feedconsumption */
    public static final String COLUMNNAME_FLM_Feedconsumption = "FLM_Feedconsumption";

	/** Set FLM_Feedconsumption	  */
	public void setFLM_Feedconsumption (BigDecimal FLM_Feedconsumption);

	/** Get FLM_Feedconsumption	  */
	public BigDecimal getFLM_Feedconsumption();

    /** Column name FLM_Mortality */
    public static final String COLUMNNAME_FLM_Mortality = "FLM_Mortality";

	/** Set FLM_Mortality	  */
	public void setFLM_Mortality (BigDecimal FLM_Mortality);

	/** Get FLM_Mortality	  */
	public BigDecimal getFLM_Mortality();

    /** Column name FLM_M_Product_ID */
    public static final String COLUMNNAME_FLM_M_Product_ID = "FLM_M_Product_ID";

	/** Set FLM_M_Product_ID	  */
	public void setFLM_M_Product_ID (int FLM_M_Product_ID);

	/** Get FLM_M_Product_ID	  */
	public int getFLM_M_Product_ID();

    /** Column name FLM_OpeningQty */
    public static final String COLUMNNAME_FLM_OpeningQty = "FLM_OpeningQty";

	/** Set FLM_OpeningQty.
	  * FLM_OpeningQty
	  */
	public void setFLM_OpeningQty (BigDecimal FLM_OpeningQty);

	/** Get FLM_OpeningQty.
	  * FLM_OpeningQty
	  */
	public BigDecimal getFLM_OpeningQty();

    /** Column name FLM_PurchaseQty */
    public static final String COLUMNNAME_FLM_PurchaseQty = "FLM_PurchaseQty";

	/** Set FLM_PurchaseQty	  */
	public void setFLM_PurchaseQty (BigDecimal FLM_PurchaseQty);

	/** Get FLM_PurchaseQty	  */
	public BigDecimal getFLM_PurchaseQty();

    /** Column name FLM_SoldQty */
    public static final String COLUMNNAME_FLM_SoldQty = "FLM_SoldQty";

	/** Set FLM_SoldQty	  */
	public void setFLM_SoldQty (BigDecimal FLM_SoldQty);

	/** Get FLM_SoldQty	  */
	public BigDecimal getFLM_SoldQty();

    /** Column name FLM_TotalBirdQty */
    public static final String COLUMNNAME_FLM_TotalBirdQty = "FLM_TotalBirdQty";

	/** Set FLM_TotalBirdQty	  */
	public void setFLM_TotalBirdQty (BigDecimal FLM_TotalBirdQty);

	/** Get FLM_TotalBirdQty	  */
	public BigDecimal getFLM_TotalBirdQty();

    /** Column name FLM_Uniformity */
    public static final String COLUMNNAME_FLM_Uniformity = "FLM_Uniformity";

	/** Set FLM_Uniformity	  */
	public void setFLM_Uniformity (BigDecimal FLM_Uniformity);

	/** Get FLM_Uniformity	  */
	public BigDecimal getFLM_Uniformity();

    /** Column name flock_no */
    public static final String COLUMNNAME_flock_no = "flock_no";

	/** Set flock_no	  */
	public void setflock_no (String flock_no);

	/** Get flock_no	  */
	public String getflock_no();

    /** Column name Hatched_Egg_M_Product_ID */
    public static final String COLUMNNAME_Hatched_Egg_M_Product_ID = "Hatched_Egg_M_Product_ID";

	/** Set Hatched_Egg_M_Product_ID	  */
	public void setHatched_Egg_M_Product_ID (int Hatched_Egg_M_Product_ID);

	/** Get Hatched_Egg_M_Product_ID	  */
	public int getHatched_Egg_M_Product_ID();

    /** Column name Hatched_EggQty */
    public static final String COLUMNNAME_Hatched_EggQty = "Hatched_EggQty";

	/** Set Hatched Egg Qty	  */
	public void setHatched_EggQty (BigDecimal Hatched_EggQty);

	/** Get Hatched Egg Qty	  */
	public BigDecimal getHatched_EggQty();

    /** Column name IsAdult */
    public static final String COLUMNNAME_IsAdult = "IsAdult";

	/** Set IsAdult	  */
	public void setIsAdult (boolean IsAdult);

	/** Get IsAdult	  */
	public boolean isAdult();

    /** Column name M_Egg_M_Product_ID */
    public static final String COLUMNNAME_M_Egg_M_Product_ID = "M_Egg_M_Product_ID";

	/** Set M_Egg_M_Product_ID	  */
	public void setM_Egg_M_Product_ID (int M_Egg_M_Product_ID);

	/** Get M_Egg_M_Product_ID	  */
	public int getM_Egg_M_Product_ID();

    /** Column name M_EggQty */
    public static final String COLUMNNAME_M_EggQty = "M_EggQty";

	/** Set M_EggQty	  */
	public void setM_EggQty (BigDecimal M_EggQty);

	/** Get M_EggQty	  */
	public BigDecimal getM_EggQty();

    /** Column name MHatched_Egg_M_Product_ID */
    public static final String COLUMNNAME_MHatched_Egg_M_Product_ID = "MHatched_Egg_M_Product_ID";

	/** Set MHatched_Egg_M_Product_ID	  */
	public void setMHatched_Egg_M_Product_ID (int MHatched_Egg_M_Product_ID);

	/** Get MHatched_Egg_M_Product_ID	  */
	public int getMHatched_Egg_M_Product_ID();

    /** Column name MHatched_EggQty */
    public static final String COLUMNNAME_MHatched_EggQty = "MHatched_EggQty";

	/** Set MHatched_EggQty	  */
	public void setMHatched_EggQty (BigDecimal MHatched_EggQty);

	/** Get MHatched_EggQty	  */
	public BigDecimal getMHatched_EggQty();

    /** Column name MLF_BirdQty */
    public static final String COLUMNNAME_MLF_BirdQty = "MLF_BirdQty";

	/** Set MLF_BirdQty	  */
	public void setMLF_BirdQty (BigDecimal MLF_BirdQty);

	/** Get MLF_BirdQty	  */
	public BigDecimal getMLF_BirdQty();

    /** Column name MLF_BodyWeight */
    public static final String COLUMNNAME_MLF_BodyWeight = "MLF_BodyWeight";

	/** Set MLF_BodyWeight	  */
	public void setMLF_BodyWeight (BigDecimal MLF_BodyWeight);

	/** Get MLF_BodyWeight	  */
	public BigDecimal getMLF_BodyWeight();

    /** Column name MLF_Feedconsumption */
    public static final String COLUMNNAME_MLF_Feedconsumption = "MLF_Feedconsumption";

	/** Set MLF_Feedconsumption	  */
	public void setMLF_Feedconsumption (BigDecimal MLF_Feedconsumption);

	/** Get MLF_Feedconsumption	  */
	public BigDecimal getMLF_Feedconsumption();

    /** Column name MLF_Mortality */
    public static final String COLUMNNAME_MLF_Mortality = "MLF_Mortality";

	/** Set MLF_Mortality	  */
	public void setMLF_Mortality (BigDecimal MLF_Mortality);

	/** Get MLF_Mortality	  */
	public BigDecimal getMLF_Mortality();

    /** Column name MLF_M_Product_ID */
    public static final String COLUMNNAME_MLF_M_Product_ID = "MLF_M_Product_ID";

	/** Set MLF_M_Product_ID	  */
	public void setMLF_M_Product_ID (int MLF_M_Product_ID);

	/** Get MLF_M_Product_ID	  */
	public int getMLF_M_Product_ID();

    /** Column name MLF_PurchaseQty */
    public static final String COLUMNNAME_MLF_PurchaseQty = "MLF_PurchaseQty";

	/** Set MLF_PurchaseQty	  */
	public void setMLF_PurchaseQty (BigDecimal MLF_PurchaseQty);

	/** Get MLF_PurchaseQty	  */
	public BigDecimal getMLF_PurchaseQty();

    /** Column name MLF_SoldQty */
    public static final String COLUMNNAME_MLF_SoldQty = "MLF_SoldQty";

	/** Set MLF_SoldQty	  */
	public void setMLF_SoldQty (BigDecimal MLF_SoldQty);

	/** Get MLF_SoldQty	  */
	public BigDecimal getMLF_SoldQty();

    /** Column name MLF_TotalBirdQty */
    public static final String COLUMNNAME_MLF_TotalBirdQty = "MLF_TotalBirdQty";

	/** Set MLF_TotalBirdQty	  */
	public void setMLF_TotalBirdQty (BigDecimal MLF_TotalBirdQty);

	/** Get MLF_TotalBirdQty	  */
	public BigDecimal getMLF_TotalBirdQty();

    /** Column name MLF_Uniformity */
    public static final String COLUMNNAME_MLF_Uniformity = "MLF_Uniformity";

	/** Set MLF_Uniformity	  */
	public void setMLF_Uniformity (BigDecimal MLF_Uniformity);

	/** Get MLF_Uniformity	  */
	public BigDecimal getMLF_Uniformity();

    /** Column name MLM_BirdQty */
    public static final String COLUMNNAME_MLM_BirdQty = "MLM_BirdQty";

	/** Set MLM_BirdQty	  */
	public void setMLM_BirdQty (BigDecimal MLM_BirdQty);

	/** Get MLM_BirdQty	  */
	public BigDecimal getMLM_BirdQty();

    /** Column name MLM_BodyWeight */
    public static final String COLUMNNAME_MLM_BodyWeight = "MLM_BodyWeight";

	/** Set MLM_BodyWeight	  */
	public void setMLM_BodyWeight (BigDecimal MLM_BodyWeight);

	/** Get MLM_BodyWeight	  */
	public BigDecimal getMLM_BodyWeight();

    /** Column name MLM_Feedconsumption */
    public static final String COLUMNNAME_MLM_Feedconsumption = "MLM_Feedconsumption";

	/** Set MLM_Feedconsumption	  */
	public void setMLM_Feedconsumption (BigDecimal MLM_Feedconsumption);

	/** Get MLM_Feedconsumption	  */
	public BigDecimal getMLM_Feedconsumption();

    /** Column name MLM_Mortality */
    public static final String COLUMNNAME_MLM_Mortality = "MLM_Mortality";

	/** Set MLM_Mortality	  */
	public void setMLM_Mortality (BigDecimal MLM_Mortality);

	/** Get MLM_Mortality	  */
	public BigDecimal getMLM_Mortality();

    /** Column name MLM_M_Product_ID */
    public static final String COLUMNNAME_MLM_M_Product_ID = "MLM_M_Product_ID";

	/** Set MLM_M_Product_ID	  */
	public void setMLM_M_Product_ID (int MLM_M_Product_ID);

	/** Get MLM_M_Product_ID	  */
	public int getMLM_M_Product_ID();

    /** Column name MLM_PurchaseQty */
    public static final String COLUMNNAME_MLM_PurchaseQty = "MLM_PurchaseQty";

	/** Set MLM_PurchaseQty	  */
	public void setMLM_PurchaseQty (BigDecimal MLM_PurchaseQty);

	/** Get MLM_PurchaseQty	  */
	public BigDecimal getMLM_PurchaseQty();

    /** Column name MLM_SoldQty */
    public static final String COLUMNNAME_MLM_SoldQty = "MLM_SoldQty";

	/** Set MLM_SoldQty	  */
	public void setMLM_SoldQty (BigDecimal MLM_SoldQty);

	/** Get MLM_SoldQty	  */
	public BigDecimal getMLM_SoldQty();

    /** Column name MLM_TotalBirdQty */
    public static final String COLUMNNAME_MLM_TotalBirdQty = "MLM_TotalBirdQty";

	/** Set MLM_TotalBirdQty	  */
	public void setMLM_TotalBirdQty (BigDecimal MLM_TotalBirdQty);

	/** Get MLM_TotalBirdQty	  */
	public BigDecimal getMLM_TotalBirdQty();

    /** Column name MLM_Uniformity */
    public static final String COLUMNNAME_MLM_Uniformity = "MLM_Uniformity";

	/** Set MLM_Uniformity	  */
	public void setMLM_Uniformity (BigDecimal MLM_Uniformity);

	/** Get MLM_Uniformity	  */
	public BigDecimal getMLM_Uniformity();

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

	public I_M_Locator getM_Locator() throws Exception;

    /** Column name M_SetterEggQty */
    public static final String COLUMNNAME_M_SetterEggQty = "M_SetterEggQty";

	/** Set M_SetterEggQty	  */
	public void setM_SetterEggQty (BigDecimal M_SetterEggQty);

	/** Get M_SetterEggQty	  */
	public BigDecimal getM_SetterEggQty();

    /** Column name SetterEggQty */
    public static final String COLUMNNAME_SetterEggQty = "SetterEggQty";

	/** Set SetterEggQty	  */
	public void setSetterEggQty (BigDecimal SetterEggQty);

	/** Get SetterEggQty	  */
	public BigDecimal getSetterEggQty();
	
	
	
	

    /** Column name T_WeeklyData_ID */
    public static final String COLUMNNAME_T_WeeklyData_ID = "T_WeeklyData_ID";

	/** Set T_WeeklyData	  */
	public void setT_WeeklyData_ID (int T_WeeklyData_ID);

	/** Get T_WeeklyData	  */
	public int getT_WeeklyData_ID();

    /** Column name Week_No */
    public static final String COLUMNNAME_Week_No = "Week_No";

	/** Set Week_No	  */
	public void setWeek_No (int Week_No);

	/** Get Week_No	  */
	public int getWeek_No();

    /** Column name Week_StartDate */
    public static final String COLUMNNAME_Week_StartDate = "Week_StartDate";

	/** Set Week_StartDate	  */
	public void setWeek_StartDate (Timestamp Week_StartDate);

	/** Get Week_StartDate	  */
	public Timestamp getWeek_StartDate();
}

