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

/** Generated Interface for T_TripExpence
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_TripExpence 
{

    /** TableName=T_TripExpence */
    public static final String Table_Name = "T_TripExpence";

    /** AD_Table_ID=1000133 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name bridgetoll */
    public static final String COLUMNNAME_bridgetoll = "bridgetoll";

	/** Set Bridge Toll	  */
	public void setbridgetoll (BigDecimal bridgetoll);

	/** Get Bridge Toll	  */
	public BigDecimal getbridgetoll();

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

    /** Column name DocStatus */
    public static final String COLUMNNAME_DocStatus = "DocStatus";

	/** Set Document Status.
	  * The current status of the document
	  */
	public void setDocStatus (String DocStatus);

	/** Get Document Status.
	  * The current status of the document
	  */
	public String getDocStatus();

    /** Column name driverfoodallowance */
    public static final String COLUMNNAME_driverfoodallowance = "driverfoodallowance";

	/** Set Driver Food Allowance	  */
	public void setdriverfoodallowance (BigDecimal driverfoodallowance);

	/** Get Driver Food Allowance	  */
	public BigDecimal getdriverfoodallowance();

    /** Column name driverkmcom */
    public static final String COLUMNNAME_driverkmcom = "driverkmcom";

	/** Set Driver commission (kilometer)	  */
	public void setdriverkmcom (BigDecimal driverkmcom);

	/** Get Driver commission (kilometer)	  */
	public BigDecimal getdriverkmcom();

    /** Column name helperfoodallowance */
    public static final String COLUMNNAME_helperfoodallowance = "helperfoodallowance";

	/** Set Helper Food Allowance	  */
	public void sethelperfoodallowance (BigDecimal helperfoodallowance);

	/** Get Helper Food Allowance	  */
	public BigDecimal gethelperfoodallowance();

    /** Column name helperkmcom */
    public static final String COLUMNNAME_helperkmcom = "helperkmcom";

	/** Set Hepler commission (kilometer)	  */
	public void sethelperkmcom (BigDecimal helperkmcom);

	/** Get Hepler commission (kilometer)	  */
	public BigDecimal gethelperkmcom();

    /** Column name HlprOfDayBill */
    public static final String COLUMNNAME_HlprOfDayBill = "HlprOfDayBill";

	/** Set HelperOfDayBill	  */
	public void setHlprOfDayBill (BigDecimal HlprOfDayBill);

	/** Get HelperOfDayBill	  */
	public BigDecimal getHlprOfDayBill();

    /** Column name labourwelfarecommission */
    public static final String COLUMNNAME_labourwelfarecommission = "labourwelfarecommission";

	/** Set Labour Welfare Commission	  */
	public void setlabourwelfarecommission (BigDecimal labourwelfarecommission);

	/** Get Labour Welfare Commission	  */
	public BigDecimal getlabourwelfarecommission();

    /** Column name maintenanceonroads */
    public static final String COLUMNNAME_maintenanceonroads = "maintenanceonroads";

	/** Set Maintenance On Roads	  */
	public void setmaintenanceonroads (BigDecimal maintenanceonroads);

	/** Get Maintenance On Roads	  */
	public BigDecimal getmaintenanceonroads();

    /** Column name Miscellaneousexp */
    public static final String COLUMNNAME_Miscellaneousexp = "Miscellaneousexp";

	/** Set Miscellaneous Expense	  */
	public void setMiscellaneousexp (BigDecimal Miscellaneousexp);

	/** Get Miscellaneous Expense	  */
	public BigDecimal getMiscellaneousexp();

    /** Column name OffDayBill */
    public static final String COLUMNNAME_OffDayBill = "OffDayBill";

	/** Set Off Day Bill	  */
	public void setOffDayBill (BigDecimal OffDayBill);

	/** Get Off Day Bill	  */
	public BigDecimal getOffDayBill();

    /** Column name policecommission */
    public static final String COLUMNNAME_policecommission = "policecommission";

	/** Set Police Commission	  */
	public void setpolicecommission (BigDecimal policecommission);

	/** Get Police Commission	  */
	public BigDecimal getpolicecommission();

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

    /** Column name Processing */
    public static final String COLUMNNAME_Processing = "Processing";

	/** Set Process Now	  */
	public void setProcessing (boolean Processing);

	/** Get Process Now	  */
	public boolean isProcessing();

    /** Column name T_TripExpence_ID */
    public static final String COLUMNNAME_T_TripExpence_ID = "T_TripExpence_ID";

	/** Set T_TripExpence	  */
	public void setT_TripExpence_ID (int T_TripExpence_ID);

	/** Get T_TripExpence	  */
	public int getT_TripExpence_ID();

    /** Column name Vehicle_Trip_ID */
    public static final String COLUMNNAME_Vehicle_Trip_ID = "Vehicle_Trip_ID";

	/** Set Vehicle_Trip	  */
	public void setVehicle_Trip_ID (int Vehicle_Trip_ID);

	/** Get Vehicle_Trip	  */
	public int getVehicle_Trip_ID();

	public I_Vehicle_Trip getVehicle_Trip() throws Exception;
	
	/*
	 * by ayesha @24oct2024@ for extra food allowance
	 */

    /** Column name ERPdriverfoodallowance */
    public static final String COLUMNNAME_ERPdriverfoodallowance = "ERPdriverfoodallowance";

	/** Set ERP Driver Food Allowance	  */
	public void setERPdriverfoodallowance (BigDecimal ERPdriverfoodallowance);

	/** Get ERP Driver Food Allowance	  */
	public BigDecimal getERPdriverfoodallowance();

    /** Column name ERPhelperfoodallowance */
    public static final String COLUMNNAME_ERPhelperfoodallowance = "ERPhelperfoodallowance";

	/** Set ERP Helper Food Allowance	  */
	public void setERPhelperfoodallowance (BigDecimal ERPhelperfoodallowance);

	/** Get ERP Helper Food Allowance	  */
	public BigDecimal getERPhelperfoodallowance();
	
    /** Column name Waitingdriverfoodallowance */
    public static final String COLUMNNAME_Waitingdriverfoodallowance = "Waitingdriverfoodallowance";

	/** Set Waiting Driver Food Allowance	  */
	public void setWaitingdriverfoodallowance (BigDecimal Waitingdriverfoodallowance);

	/** Get Waiting Driver Food Allowance	  */
	public BigDecimal getWaitingdriverfoodallowance();

    /** Column name Waitinghelperfoodallowance */
    public static final String COLUMNNAME_Waitinghelperfoodallowance = "Waitinghelperfoodallowance";

	/** Set Waiting Helper Food Allowance	  */
	public void setWaitinghelperfoodallowance (BigDecimal Waitinghelperfoodallowance);

	/** Get Waiting Helper Food Allowance	  */
	public BigDecimal getWaitinghelperfoodallowance();
	
	//end
}
