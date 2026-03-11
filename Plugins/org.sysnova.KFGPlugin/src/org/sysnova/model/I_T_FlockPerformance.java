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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_FlockPerformance
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_FlockPerformance 
{

    /** TableName=T_FlockPerformance */
    public static final String Table_Name = "T_FlockPerformance";

    /** AD_Table_ID=1000098 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name Address1 */
    public static final String COLUMNNAME_Address1 = "Address1";

	/** Set Address 1.
	  * Address line 1 for this location
	  */
	public void setAddress1 (String Address1);

	/** Get Address 1.
	  * Address line 1 for this location
	  */
	public String getAddress1();

    /** Column name age */
    public static final String COLUMNNAME_age = "age";

	/** Set Age	  */
	public void setage (BigDecimal age);

	/** Get Age	  */
	public BigDecimal getage();

    /** Column name AvgBW */
    public static final String COLUMNNAME_AvgBW = "AvgBW";

	/** Set Avg BW	  */
	public void setAvgBW (BigDecimal AvgBW);

	/** Get Avg BW	  */
	public BigDecimal getAvgBW();

    /** Column name breed */
    public static final String COLUMNNAME_breed = "breed";

	/** Set Breed	  */
	public void setbreed (String breed);

	/** Get Breed	  */
	public String getbreed();

    /** Column name Date1 */
    public static final String COLUMNNAME_Date1 = "Date1";

	/** Set Date.
	  * Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1);

	/** Get Date.
	  * Date when business is not conducted
	  */
	public Timestamp getDate1();

    /** Column name DateReceived */
    public static final String COLUMNNAME_DateReceived = "DateReceived";

	/** Set Date received.
	  * Date a product was received
	  */
	public void setDateReceived (Timestamp DateReceived);

	/** Get Date received.
	  * Date a product was received
	  */
	public Timestamp getDateReceived();

    /** Column name DateRequired */
    public static final String COLUMNNAME_DateRequired = "DateRequired";

	/** Set Date Required.
	  * Date when required
	  */
	public void setDateRequired (Timestamp DateRequired);

	/** Get Date Required.
	  * Date when required
	  */
	public Timestamp getDateRequired();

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

    /** Column name FarmerName */
    public static final String COLUMNNAME_FarmerName = "FarmerName";

	/** Set Farmer Name	  */
	public void setFarmerName (String FarmerName);

	/** Get Farmer Name	  */
	public String getFarmerName();

    /** Column name feedCompany */
    public static final String COLUMNNAME_feedCompany = "feedCompany";

	/** Set Feed Company	  */
	public void setfeedCompany (String feedCompany);

	/** Get Feed Company	  */
	public String getfeedCompany();

    /** Column name feedType */
    public static final String COLUMNNAME_feedType = "feedType";

	/** Set Feed Type	  */
	public void setfeedType (String feedType);

	/** Get Feed Type	  */
	public String getfeedType();

    /** Column name flockSize */
    public static final String COLUMNNAME_flockSize = "flockSize";

	/** Set Flock Size	  */
	public void setflockSize (BigDecimal flockSize);

	/** Get Flock Size	  */
	public BigDecimal getflockSize();

    /** Column name hatcheryName */
    public static final String COLUMNNAME_hatcheryName = "hatcheryName";

	/** Set Hatchery Name	  */
	public void sethatcheryName (int hatcheryName);

	/** Get Hatchery Name	  */
	public int gethatcheryName();

    /** Column name liftDate */
    public static final String COLUMNNAME_liftDate = "liftDate";

	/** Set Lifting Date	  */
	public void setliftDate (Timestamp liftDate);

	/** Get Lifting Date	  */
	public Timestamp getliftDate();

    /** Column name managementCond */
    public static final String COLUMNNAME_managementCond = "managementCond";

	/** Set Management Condition	  */
	public void setmanagementCond (String managementCond);

	/** Get Management Condition	  */
	public String getmanagementCond();

    /** Column name maxBW */
    public static final String COLUMNNAME_maxBW = "maxBW";

	/** Set Max BW	  */
	public void setmaxBW (BigDecimal maxBW);

	/** Get Max BW	  */
	public BigDecimal getmaxBW();

    /** Column name minBW */
    public static final String COLUMNNAME_minBW = "minBW";

	/** Set Min BW	  */
	public void setminBW (BigDecimal minBW);

	/** Get Min BW	  */
	public BigDecimal getminBW();

    /** Column name MobileNumber */
    public static final String COLUMNNAME_MobileNumber = "MobileNumber";

	/** Set Mobile Number.
	  * Mobile Number
	  */
	public void setMobileNumber (String MobileNumber);

	/** Get Mobile Number.
	  * Mobile Number
	  */
	public String getMobileNumber();

    /** Column name MortalityQty */
    public static final String COLUMNNAME_MortalityQty = "MortalityQty";

	/** Set MortalityQty.
	  * MortalityQty
	  */
	public void setMortalityQty (BigDecimal MortalityQty);

	/** Get MortalityQty.
	  * MortalityQty
	  */
	public BigDecimal getMortalityQty();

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

    /** Column name remarks */
    public static final String COLUMNNAME_remarks = "remarks";

	/** Set Remarks	  */
	public void setremarks (String remarks);

	/** Get Remarks	  */
	public String getremarks();

    /** Column name salesOffice */
    public static final String COLUMNNAME_salesOffice = "salesOffice";

	/** Set Region / Sales Office	  */
	public void setsalesOffice (int salesOffice);

	/** Get Region / Sales Office	  */
	public int getsalesOffice();

    /** Column name stdBW */
    public static final String COLUMNNAME_stdBW = "stdBW";

	/** Set Std BW	  */
	public void setstdBW (BigDecimal stdBW);

	/** Get Std BW	  */
	public BigDecimal getstdBW();

    /** Column name stdFCR */
    public static final String COLUMNNAME_stdFCR = "stdFCR";

	/** Set STD FCR	  */
	public void setstdFCR (BigDecimal stdFCR);

	/** Get STD FCR	  */
	public BigDecimal getstdFCR();

    /** Column name T_FlockPerformance_ID */
    public static final String COLUMNNAME_T_FlockPerformance_ID = "T_FlockPerformance_ID";

	/** Set T_FlockPerformance	  */
	public void setT_FlockPerformance_ID (int T_FlockPerformance_ID);

	/** Get T_FlockPerformance	  */
	public int getT_FlockPerformance_ID();

    /** Column name totalFeedCnsmd */
    public static final String COLUMNNAME_totalFeedCnsmd = "totalFeedCnsmd";

	/** Set Total Feed Consumed	  */
	public void settotalFeedCnsmd (BigDecimal totalFeedCnsmd);

	/** Get Total Feed Consumed	  */
	public BigDecimal gettotalFeedCnsmd();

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

    /** Column name weekNo */
    public static final String COLUMNNAME_weekNo = "weekNo";

	/** Set Week No	  */
	public void setweekNo (String weekNo);

	/** Get Week No	  */
	public String getweekNo();
}
