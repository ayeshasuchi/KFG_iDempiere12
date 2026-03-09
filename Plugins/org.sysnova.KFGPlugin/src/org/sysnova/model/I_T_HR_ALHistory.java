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
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_HR_ALHistory
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
@SuppressWarnings("all")
public interface I_T_HR_ALHistory 
{

    /** TableName=T_HR_ALHistory */
    public static final String Table_Name = "T_HR_ALHistory";

    /** AD_Table_ID=1000483 */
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

    /** Column name Carryover_Leave */
    public static final String COLUMNNAME_Carryover_Leave = "Carryover_Leave";

	/** Set Carryover_Leave	  */
	public void setCarryover_Leave (BigDecimal Carryover_Leave);

	/** Get Carryover_Leave	  */
	public BigDecimal getCarryover_Leave();

    /** Column name Closing_Leave */
    public static final String COLUMNNAME_Closing_Leave = "Closing_Leave";

	/** Set Closing_Leave	  */
	public void setClosing_Leave (BigDecimal Closing_Leave);

	/** Get Closing_Leave	  */
	public BigDecimal getClosing_Leave();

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

    /** Column name C_Year_ID */
    public static final String COLUMNNAME_C_Year_ID = "C_Year_ID";

	/** Set Year.
	  * Calendar Year
	  */
	public void setC_Year_ID (int C_Year_ID);

	/** Get Year.
	  * Calendar Year
	  */
	public int getC_Year_ID();

	public org.compiere.model.I_C_Year getC_Year() throws RuntimeException;

    /** Column name DateDoc */
    public static final String COLUMNNAME_DateDoc = "DateDoc";

	/** Set Document Date.
	  * Date of the Document
	  */
	public void setDateDoc (Timestamp DateDoc);

	/** Get Document Date.
	  * Date of the Document
	  */
	public Timestamp getDateDoc();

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

    /** Column name Discarded_Leave */
    public static final String COLUMNNAME_Discarded_Leave = "Discarded_Leave";

	/** Set Discarded_Leave	  */
	public void setDiscarded_Leave (BigDecimal Discarded_Leave);

	/** Get Discarded_Leave	  */
	public BigDecimal getDiscarded_Leave();

    /** Column name Earned_Leave */
    public static final String COLUMNNAME_Earned_Leave = "Earned_Leave";

	/** Set Earned_Leave	  */
	public void setEarned_Leave (BigDecimal Earned_Leave);

	/** Get Earned_Leave	  */
	public BigDecimal getEarned_Leave();

    /** Column name Encashable_Leave */
    public static final String COLUMNNAME_Encashable_Leave = "Encashable_Leave";

	/** Set Encashable_Leave	  */
	public void setEncashable_Leave (BigDecimal Encashable_Leave);

	/** Get Encashable_Leave	  */
	public BigDecimal getEncashable_Leave();

    /** Column name Encashment_Date */
    public static final String COLUMNNAME_Encashment_Date = "Encashment_Date";

	/** Set Encashment_Date	  */
	public void setEncashment_Date (Timestamp Encashment_Date);

	/** Get Encashment_Date	  */
	public Timestamp getEncashment_Date();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

    /** Column name HR_Period_ID */
    public static final String COLUMNNAME_HR_Period_ID = "HR_Period_ID";

	/** Set Payroll Period	  */
	public void setHR_Period_ID (int HR_Period_ID);

	/** Get Payroll Period	  */
	public int getHR_Period_ID();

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

    /** Column name Leave_Till_Encash */
    public static final String COLUMNNAME_Leave_Till_Encash = "Leave_Till_Encash";

	/** Set Leave_Till_Encash	  */
	public void setLeave_Till_Encash (BigDecimal Leave_Till_Encash);

	/** Get Leave_Till_Encash	  */
	public BigDecimal getLeave_Till_Encash();

    /** Column name Leave_To_Subtract */
    public static final String COLUMNNAME_Leave_To_Subtract = "Leave_To_Subtract";

	/** Set Leave_To_Subtract	  */
	public void setLeave_To_Subtract (BigDecimal Leave_To_Subtract);

	/** Get Leave_To_Subtract	  */
	public BigDecimal getLeave_To_Subtract();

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

    /** Column name Opening_Leave */
    public static final String COLUMNNAME_Opening_Leave = "Opening_Leave";

	/** Set Opening_Leave	  */
	public void setOpening_Leave (BigDecimal Opening_Leave);

	/** Get Opening_Leave	  */
	public BigDecimal getOpening_Leave();

    /** Column name Present */
    public static final String COLUMNNAME_Present = "Present";

	/** Set Present Days of Employee	  */
	public void setPresent (BigDecimal Present);

	/** Get Present Days of Employee	  */
	public BigDecimal getPresent();

    /** Column name Remaining_Leave */
    public static final String COLUMNNAME_Remaining_Leave = "Remaining_Leave";

	/** Set Remaining_Leave	  */
	public void setRemaining_Leave (BigDecimal Remaining_Leave);

	/** Get Remaining_Leave	  */
	public BigDecimal getRemaining_Leave();

    /** Column name Taken_Leave_Current */
    public static final String COLUMNNAME_Taken_Leave_Current = "Taken_Leave_Current";

	/** Set Taken_Leave_Current	  */
	public void setTaken_Leave_Current (BigDecimal Taken_Leave_Current);

	/** Get Taken_Leave_Current	  */
	public BigDecimal getTaken_Leave_Current();

    /** Column name Taken_Leave_Total */
    public static final String COLUMNNAME_Taken_Leave_Total = "Taken_Leave_Total";

	/** Set Taken_Leave_Total	  */
	public void setTaken_Leave_Total (BigDecimal Taken_Leave_Total);

	/** Get Taken_Leave_Total	  */
	public BigDecimal getTaken_Leave_Total();

    /** Column name T_HR_ALHistory_ID */
    public static final String COLUMNNAME_T_HR_ALHistory_ID = "T_HR_ALHistory_ID";

	/** Set T_HR_ALHistory	  */
	public void setT_HR_ALHistory_ID (int T_HR_ALHistory_ID);

	/** Get T_HR_ALHistory	  */
	public int getT_HR_ALHistory_ID();

    /** Column name T_HR_ALHistory_UU */
    public static final String COLUMNNAME_T_HR_ALHistory_UU = "T_HR_ALHistory_UU";

	/** Set T_HR_ALHistory_UU	  */
	public void setT_HR_ALHistory_UU (String T_HR_ALHistory_UU);

	/** Get T_HR_ALHistory_UU	  */
	public String getT_HR_ALHistory_UU();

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
}
