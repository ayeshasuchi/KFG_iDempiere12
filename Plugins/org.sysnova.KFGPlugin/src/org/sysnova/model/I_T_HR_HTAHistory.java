/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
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

/** Generated Interface for T_HR_HTAHistory
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS
 */
public interface I_T_HR_HTAHistory 
{

    /** TableName=T_HR_HTAHistory */
    public static final String Table_Name = "T_HR_HTAHistory";

    /** AD_Table_ID=1000144 */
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

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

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

    /** Column name LeaveTaken */
    public static final String COLUMNNAME_LeaveTaken = "LeaveTaken";

	/** Set Leave Taken.
	  * Number of days leave taken so far in this period.
	  */
	public void setLeaveTaken (BigDecimal LeaveTaken);

	/** Get Leave Taken.
	  * Number of days leave taken so far in this period.
	  */
	public BigDecimal getLeaveTaken();

    /** Column name LeaveType */
    public static final String COLUMNNAME_LeaveType = "LeaveType";

	/** Set Leave Type	  */
	public void setLeaveType (String LeaveType);

	/** Get Leave Type	  */
	public String getLeaveType();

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

    /** Column name Processing */
    public static final String COLUMNNAME_Processing = "Processing";

	/** Set Process Now	  */
	public void setProcessing (boolean Processing);

	/** Get Process Now	  */
	public boolean isProcessing();

    /** Column name ServiceDate */
    public static final String COLUMNNAME_ServiceDate = "ServiceDate";

	/** Set Service date.
	  * Date service was provided
	  */
	public void setServiceDate (Timestamp ServiceDate);

	/** Get Service date.
	  * Date service was provided
	  */
	public Timestamp getServiceDate();

    /** Column name T_HR_HTAHistory_ID */
    public static final String COLUMNNAME_T_HR_HTAHistory_ID = "T_HR_HTAHistory_ID";

	/** Set T_HR_HTAHistory	  */
	public void setT_HR_HTAHistory_ID (int T_HR_HTAHistory_ID);

	/** Get T_HR_HTAHistory	  */
	public int getT_HR_HTAHistory_ID();

    /** Column name Type */
    public static final String COLUMNNAME_Type = "Type";

	/** Set Type.
	  * Type of Validation (SQL, Java Script, Java Language)
	  */
	public void setType (String Type);

	/** Get Type.
	  * Type of Validation (SQL, Java Script, Java Language)
	  */
	public String getType();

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
	
    /** Column name DistanceCovered */
    public static final String COLUMNNAME_DistanceCovered = "DistanceCovered";

	/** Set Amount.
	  * Amount in a defined currency
	  */
	public void setDistanceCovered (BigDecimal DistanceCovered);

	/** Get Amount.
	  * Amount in a defined currency
	  */
	public BigDecimal getDistanceCovered();
	
	/*
	 * by ayesha for HTA in Salary @24Jan2024@
	 */
	/** Column name IsPaid */
	public static final String COLUMNNAME_IsPaid = "IsPaid";

	/**
	 * Set Paid. The document is paid
	 */
	public void setIsPaid(boolean IsPaid);

	/**
	 * Get Paid. The document is paid
	 */
	public boolean isPaid();

	/** Column name JoiningDate */
	public static final String COLUMNNAME_JoiningDate = "JoiningDate";

	/** Set Joining Date */
	public void setJoiningDate(Timestamp JoiningDate);

	/** Get Joining Date */
	public Timestamp getJoiningDate();

	/** Column name PaidAmt */
	public static final String COLUMNNAME_PaidAmt = "PaidAmt";

	/** Set Paid Amount */
	public void setPaidAmt(BigDecimal PaidAmt);

	/** Get Paid Amount */
	public BigDecimal getPaidAmt();

	/** Column name DocStatus */
	public static final String COLUMNNAME_DocStatus = "DocStatus";

	/**
	 * Set Document Status. The current status of the document
	 */
	public void setDocStatus(String DocStatus);

	/**
	 * Get Document Status. The current status of the document
	 */
	public String getDocStatus();

	// end
}
