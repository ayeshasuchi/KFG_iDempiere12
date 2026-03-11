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

/** Generated Interface for T_Allowance_Location
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_Allowance_Location 
{

    /** TableName=T_Allowance_Location */
    public static final String Table_Name = "T_Allowance_Location";

    /** AD_Table_ID=1000467 */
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

    /** Column name AD_OrgTo_ID */
    public static final String COLUMNNAME_AD_OrgTo_ID = "AD_OrgTo_ID";

	/** Set Inter-Organization.
	  * Organization valid for intercompany documents
	  */
	public void setAD_OrgTo_ID (int AD_OrgTo_ID);

	/** Get Inter-Organization.
	  * Organization valid for intercompany documents
	  */
	public int getAD_OrgTo_ID();

    /** Column name Code */
    public static final String COLUMNNAME_Code = "Code";

	/** Set Code.
	  * Code
	  */
	public void setCode (String Code);

	/** Get Code.
	  * Code
	  */
	public String getCode();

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

    /** Column name DriverTripAllowance */
    public static final String COLUMNNAME_DriverTripAllowance = "DriverTripAllowance";

	/** Set Driver Trip Allowance	  */
	public void setDriverTripAllowance (BigDecimal DriverTripAllowance);

	/** Get Driver Trip Allowance	  */
	public BigDecimal getDriverTripAllowance();

    /** Column name EndLocation */
    public static final String COLUMNNAME_EndLocation = "EndLocation";

	/** Set End Location	  */
	public void setEndLocation (String EndLocation);

	/** Get End Location	  */
	public String getEndLocation();

    /** Column name HelperTripAllowance */
    public static final String COLUMNNAME_HelperTripAllowance = "HelperTripAllowance";

	/** Set Helper Trip Allowance	  */
	public void setHelperTripAllowance (BigDecimal HelperTripAllowance);

	/** Get Helper Trip Allowance	  */
	public BigDecimal getHelperTripAllowance();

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

    /** Column name StartLocation */
    public static final String COLUMNNAME_StartLocation = "StartLocation";

	/** Set Start Location	  */
	public void setStartLocation (String StartLocation);

	/** Get Start Location	  */
	public String getStartLocation();

    /** Column name T_Allowance_Location_ID */
    public static final String COLUMNNAME_T_Allowance_Location_ID = "T_Allowance_Location_ID";

	/** Set T_Allowance_Location	  */
	public void setT_Allowance_Location_ID (int T_Allowance_Location_ID);

	/** Get T_Allowance_Location	  */
	public int getT_Allowance_Location_ID();

    /** Column name T_Allowance_Location_UU */
    public static final String COLUMNNAME_T_Allowance_Location_UU = "T_Allowance_Location_UU";

	/** Set T_Allowance_Location_UU	  */
	public void setT_Allowance_Location_UU (String T_Allowance_Location_UU);

	/** Get T_Allowance_Location_UU	  */
	public String getT_Allowance_Location_UU();

    /** Column name TripType */
    public static final String COLUMNNAME_TripType = "TripType";

	/** Set TripType	  */
	public void setTripType (String TripType);

	/** Get TripType	  */
	public String getTripType();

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
