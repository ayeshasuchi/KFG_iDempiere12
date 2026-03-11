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

/** Generated Interface for T_DocWiseSupervisor
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_DocWiseSupervisor 
{

    /** TableName=T_DocWiseSupervisor */
    public static final String Table_Name = "T_DocWiseSupervisor";

    /** AD_Table_ID=1000182 */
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

    /** Column name AD_User_ID */
    public static final String COLUMNNAME_AD_User_ID = "AD_User_ID";

	/** Set User/Contact.
	  * User within the system - Internal or Business Partner Contact
	  */
	public void setAD_User_ID (int AD_User_ID);

	/** Get User/Contact.
	  * User within the system - Internal or Business Partner Contact
	  */
	public int getAD_User_ID();

	public org.compiere.model.I_AD_User getAD_User() throws RuntimeException;

    /** Column name AD_User_Supervisor_ID */
    public static final String COLUMNNAME_AD_User_Supervisor_ID = "AD_User_Supervisor_ID";

	/** Set AD_User_Supervisor_ID	  */
	public void setAD_User_Supervisor_ID (int AD_User_Supervisor_ID);

	/** Get AD_User_Supervisor_ID	  */
	public int getAD_User_Supervisor_ID();

    /** Column name Approver1_ID */
    public static final String COLUMNNAME_Approver1_ID = "Approver1_ID";

	/** Set Approver1_ID	  */
	public void setApprover1_ID (int Approver1_ID);

	/** Get Approver1_ID	  */
	public int getApprover1_ID();

    /** Column name Approver2_ID */
    public static final String COLUMNNAME_Approver2_ID = "Approver2_ID";

	/** Set Approver2_ID	  */
	public void setApprover2_ID (int Approver2_ID);

	/** Get Approver2_ID	  */
	public int getApprover2_ID();

    /** Column name Approver3_ID */
    public static final String COLUMNNAME_Approver3_ID = "Approver3_ID";

	/** Set Approver3_ID	  */
	public void setApprover3_ID (int Approver3_ID);

	/** Get Approver3_ID	  */
	public int getApprover3_ID();

    /** Column name C_DocType_ID */
    public static final String COLUMNNAME_C_DocType_ID = "C_DocType_ID";

	/** Set Document Type.
	  * Document type or rules
	  */
	public void setC_DocType_ID (int C_DocType_ID);

	/** Get Document Type.
	  * Document type or rules
	  */
	public int getC_DocType_ID();

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException;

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

    /** Column name IsAlternateSupervisor */
    public static final String COLUMNNAME_IsAlternateSupervisor = "IsAlternateSupervisor";

	/** Set Alternate Supervisor	  */
	public void setIsAlternateSupervisor (boolean IsAlternateSupervisor);

	/** Get Alternate Supervisor	  */
	public boolean isAlternateSupervisor();

    /** Column name Limit_MaxAmt */
    public static final String COLUMNNAME_Limit_MaxAmt = "Limit_MaxAmt";

	/** Set Limit price max Margin.
	  * Maximum difference to original limit price;
 ignored if zero
	  */
	public void setLimit_MaxAmt (BigDecimal Limit_MaxAmt);

	/** Get Limit price max Margin.
	  * Maximum difference to original limit price;
 ignored if zero
	  */
	public BigDecimal getLimit_MaxAmt();

    /** Column name Limit_MinAmt */
    public static final String COLUMNNAME_Limit_MinAmt = "Limit_MinAmt";

	/** Set Limit price min Margin.
	  * Minimum difference to original limit price;
 ignored if zero
	  */
	public void setLimit_MinAmt (BigDecimal Limit_MinAmt);

	/** Get Limit price min Margin.
	  * Minimum difference to original limit price;
 ignored if zero
	  */
	public BigDecimal getLimit_MinAmt();

    /** Column name RequestType */
    public static final String COLUMNNAME_RequestType = "RequestType";

	/** Set Request Type	  */
	public void setRequestType (String RequestType);

	/** Get Request Type	  */
	public String getRequestType();

    /** Column name Supervisor_ID */
    public static final String COLUMNNAME_Supervisor_ID = "Supervisor_ID";

	/** Set Supervisor.
	  * Supervisor for this user/organization - used for escalation and approval
	  */
	public void setSupervisor_ID (int Supervisor_ID);

	/** Get Supervisor.
	  * Supervisor for this user/organization - used for escalation and approval
	  */
	public int getSupervisor_ID();

    /** Column name T_DocWiseSupervisor_ID */
    public static final String COLUMNNAME_T_DocWiseSupervisor_ID = "T_DocWiseSupervisor_ID";

	/** Set T_DocWiseSupervisor	  */
	public void setT_DocWiseSupervisor_ID (int T_DocWiseSupervisor_ID);

	/** Get T_DocWiseSupervisor	  */
	public int getT_DocWiseSupervisor_ID();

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
