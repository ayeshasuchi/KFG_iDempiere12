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

import org.compiere.model.I_T_SupervisorAssignment;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_TargetQty
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_TargetQty 
{

    /** TableName=T_TargetQty */
    public static final String Table_Name = "T_TargetQty";

    /** AD_Table_ID=1000497 */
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

    /** Column name BusinessType */
    //public static final String COLUMNNAME_BusinessType = "BusinessType";

	/** Set Business Type	  */
	//public void setBusinessType (String BusinessType);

	/** Get Business Type	  */
	//public String getBusinessType();

    /** Column name copyperiod_ID */
    public static final String COLUMNNAME_copyperiod_ID = "copyperiod_ID";

	/** Set copyperiod_id	  */
	public void setcopyperiod_ID (int copyperiod_ID);

	/** Get copyperiod_id	  */
	public int getcopyperiod_ID();

	public org.compiere.model.I_C_Period getcopyperiod() throws RuntimeException;

    /** Column name C_Period_ID */
    public static final String COLUMNNAME_C_Period_ID = "C_Period_ID";

	/** Set Period.
	  * Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID);

	/** Get Period.
	  * Period of the Calendar
	  */
	public int getC_Period_ID();

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException;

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

    /** Column name C_SalesRegion_ID */
    public static final String COLUMNNAME_C_SalesRegion_ID = "C_SalesRegion_ID";

	/** Set Sales Region.
	  * Sales coverage region
	  */
	public void setC_SalesRegion_ID (int C_SalesRegion_ID);

	/** Get Sales Region.
	  * Sales coverage region
	  */
	public int getC_SalesRegion_ID();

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

    /** Column name TargetQty */
    public static final String COLUMNNAME_TargetQty = "TargetQty";

	/** Set Target Quantity.
	  * Target Movement Quantity
	  */
	public void setTargetQty (BigDecimal TargetQty);

	/** Get Target Quantity.
	  * Target Movement Quantity
	  */
	public BigDecimal getTargetQty();

    /** Column name T_BusinessProductType_ID */
    public static final String COLUMNNAME_T_BusinessProductType_ID = "T_BusinessProductType_ID";

	/** Set T_BusinessProductType	  */
	public void setT_BusinessProductType_ID (int T_BusinessProductType_ID);

	/** Get T_BusinessProductType	  */
	public int getT_BusinessProductType_ID();

	public I_T_BusinessProductType getT_BusinessProductType() throws RuntimeException;
	
	/** Column name T_BusinessProductType_ID */
    public static final String COLUMNNAME_T_BusinessType_ID = "T_BusinessType_ID";

	/** Set T_BusinessProductType	  */
	public void setT_BusinessType_ID (int T_BusinessType_ID);

	/** Get T_BusinessProductType	  */
	public int getT_BusinessType_ID();

	public I_T_BusinessType getT_BusinessType() throws RuntimeException;

    /** Column name T_SupervisorAssignment_ID */
    public static final String COLUMNNAME_T_SupervisorAssignment_ID = "T_SupervisorAssignment_ID";

	/** Set T_SupervisorAssignment_ID	  */
	public void setT_SupervisorAssignment_ID (int T_SupervisorAssignment_ID);

	/** Get T_SupervisorAssignment_ID	  */
	public int getT_SupervisorAssignment_ID();

	public I_T_SupervisorAssignment getT_SupervisorAssignment() throws RuntimeException;

    /** Column name T_TargetQty_ID */
    public static final String COLUMNNAME_T_TargetQty_ID = "T_TargetQty_ID";

	/** Set T_TargetQty	  */
	public void setT_TargetQty_ID (int T_TargetQty_ID);

	/** Get T_TargetQty	  */
	public int getT_TargetQty_ID();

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
    //public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	//public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	//public String getValue();
}
