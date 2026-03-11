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

/** Generated Interface for T_Fire_Extinguisher_Items
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_Fire_Extinguisher_Items 
{

    /** TableName=T_Fire_Extinguisher_Items */
    public static final String Table_Name = "T_Fire_Extinguisher_Items";

    /** AD_Table_ID=1000449 */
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

    /** Column name expired_date */
    public static final String COLUMNNAME_expired_date = "expired_date";

	/** Set Expired Date	  */
	public void setexpired_date (Timestamp expired_date);

	/** Get Expired Date	  */
	public Timestamp getexpired_date();

    /** Column name ext_number */
    public static final String COLUMNNAME_ext_number = "ext_number";

	/** Set Fire Extinguisher Number	  */
	public void setext_number (String ext_number);

	/** Get Fire Extinguisher Number	  */
	public String getext_number();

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

    /** Column name T_Fire_Extinguisher_Items_ID */
    public static final String COLUMNNAME_T_Fire_Extinguisher_Items_ID = "T_Fire_Extinguisher_Items_ID";

	/** Set T_Fire_Extinguisher_Items	  */
	public void setT_Fire_Extinguisher_Items_ID (int T_Fire_Extinguisher_Items_ID);

	/** Get T_Fire_Extinguisher_Items	  */
	public int getT_Fire_Extinguisher_Items_ID();

    /** Column name T_Fire_Extinguisher_Items_UU */
    public static final String COLUMNNAME_T_Fire_Extinguisher_Items_UU = "T_Fire_Extinguisher_Items_UU";

	/** Set T_Fire_Extinguisher_Items_UU	  */
	public void setT_Fire_Extinguisher_Items_UU (String T_Fire_Extinguisher_Items_UU);

	/** Get T_Fire_Extinguisher_Items_UU	  */
	public String getT_Fire_Extinguisher_Items_UU();

    /** Column name T_ICFire_Extinguisher_ID */
    public static final String COLUMNNAME_T_ICFire_Extinguisher_ID = "T_ICFire_Extinguisher_ID";

	/** Set T_ICFire_Extinguisher	  */
	public void setT_ICFire_Extinguisher_ID (int T_ICFire_Extinguisher_ID);

	/** Get T_ICFire_Extinguisher	  */
	public int getT_ICFire_Extinguisher_ID();

	public I_T_ICFire_Extinguisher getT_ICFire_Extinguisher() throws RuntimeException;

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
