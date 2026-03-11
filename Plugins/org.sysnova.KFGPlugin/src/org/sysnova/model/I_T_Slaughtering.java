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

/** Generated Interface for T_Slaughtering
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_Slaughtering 
{

    /** TableName=T_Slaughtering */
    public static final String Table_Name = "T_Slaughtering";

    /** AD_Table_ID=1000441 */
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

    /** Column name DateConfirm */
    public static final String COLUMNNAME_DateConfirm = "DateConfirm";

	/** Set Date Confirm.
	  * Date Confirm of this Order
	  */
	public void setDateConfirm (Timestamp DateConfirm);

	/** Get Date Confirm.
	  * Date Confirm of this Order
	  */
	public Timestamp getDateConfirm();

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

    /** Column name mortalitykg */
    public static final String COLUMNNAME_mortalitykg = "mortalitykg";

	/** Set mortalitykg	  */
	public void setmortalitykg (BigDecimal mortalitykg);

	/** Get mortalitykg	  */
	public BigDecimal getmortalitykg();

    /** Column name mortalitypcs */
    public static final String COLUMNNAME_mortalitypcs = "mortalitypcs";

	/** Set mortalitypcs	  */
	public void setmortalitypcs (BigDecimal mortalitypcs);

	/** Get mortalitypcs	  */
	public BigDecimal getmortalitypcs();

    /** Column name M_Production_ID */
    public static final String COLUMNNAME_M_Production_ID = "M_Production_ID";

	/** Set Production.
	  * Plan for producing a product
	  */
	public void setM_Production_ID (int M_Production_ID);

	/** Get Production.
	  * Plan for producing a product
	  */
	public int getM_Production_ID();

	public org.compiere.model.I_M_Production getM_Production() throws RuntimeException;

    /** Column name recvlivebirdkg */
    public static final String COLUMNNAME_recvlivebirdkg = "recvlivebirdkg";

	/** Set recvlivebirdkg	  */
	public void setrecvlivebirdkg (BigDecimal recvlivebirdkg);

	/** Get recvlivebirdkg	  */
	public BigDecimal getrecvlivebirdkg();

    /** Column name recvlivebirdpcs */
    public static final String COLUMNNAME_recvlivebirdpcs = "recvlivebirdpcs";

	/** Set recvlivebirdpcs	  */
	public void setrecvlivebirdpcs (BigDecimal recvlivebirdpcs);

	/** Get recvlivebirdpcs	  */
	public BigDecimal getrecvlivebirdpcs();

    /** Column name T_Slaughtering_ID */
    public static final String COLUMNNAME_T_Slaughtering_ID = "T_Slaughtering_ID";

	/** Set T_Slaughtering	  */
	public void setT_Slaughtering_ID (int T_Slaughtering_ID);

	/** Get T_Slaughtering	  */
	public int getT_Slaughtering_ID();

    /** Column name T_Slaughtering_UU */
    public static final String COLUMNNAME_T_Slaughtering_UU = "T_Slaughtering_UU";

	/** Set T_Slaughtering_UU	  */
	public void setT_Slaughtering_UU (String T_Slaughtering_UU);

	/** Get T_Slaughtering_UU	  */
	public String getT_Slaughtering_UU();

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
