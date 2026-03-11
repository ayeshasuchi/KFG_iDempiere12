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

/** Generated Interface for T_ICManpower
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_ICManpower 
{

    /** TableName=T_ICManpower */
    public static final String Table_Name = "T_ICManpower";

    /** AD_Table_ID=1000423 */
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

    /** Column name men */
    public static final String COLUMNNAME_men = "men";

	/** Set Men	  */
	public void setmen (int men);

	/** Get Men	  */
	public int getmen();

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

    /** Column name select_type */
    public static final String COLUMNNAME_select_type = "select_type";

	/** Set Select Type	  */
	public void setselect_type (String select_type);

	/** Get Select Type	  */
	public String getselect_type();

    /** Column name T_ICGeneral_ID */
    public static final String COLUMNNAME_T_ICGeneral_ID = "T_ICGeneral_ID";

	/** Set T_ICGeneral	  */
	public void setT_ICGeneral_ID (int T_ICGeneral_ID);

	/** Get T_ICGeneral	  */
	public int getT_ICGeneral_ID();

	public I_T_ICGeneral getT_ICGeneral() throws RuntimeException;

    /** Column name T_ICManpower_ID */
    public static final String COLUMNNAME_T_ICManpower_ID = "T_ICManpower_ID";

	/** Set T_ICManpower	  */
	public void setT_ICManpower_ID (int T_ICManpower_ID);

	/** Get T_ICManpower	  */
	public int getT_ICManpower_ID();

    /** Column name T_ICManpower_UU */
    public static final String COLUMNNAME_T_ICManpower_UU = "T_ICManpower_UU";

	/** Set T_ICManpower_UU	  */
	public void setT_ICManpower_UU (String T_ICManpower_UU);

	/** Get T_ICManpower_UU	  */
	public String getT_ICManpower_UU();

    /** Column name totalmenwomen */
    public static final String COLUMNNAME_totalmenwomen = "totalmenwomen";

	/** Set Total	  */
	public void settotalmenwomen (int totalmenwomen);

	/** Get Total	  */
	public int gettotalmenwomen();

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

    /** Column name women */
    public static final String COLUMNNAME_women = "women";

	/** Set Women	  */
	public void setwomen (int women);

	/** Get Women	  */
	public int getwomen();
}
