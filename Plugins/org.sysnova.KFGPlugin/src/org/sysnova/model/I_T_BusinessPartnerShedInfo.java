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

/** Generated Interface for T_BusinessPartnerShedInfo
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_BusinessPartnerShedInfo 
{

    /** TableName=T_BusinessPartnerShedInfo */
    public static final String Table_Name = "T_BusinessPartnerShedInfo";

    /** AD_Table_ID=1000363 */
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

    /** Column name farmsize */
    public static final String COLUMNNAME_farmsize = "farmsize";

	/** Set farmsize	  */
	public void setfarmsize (BigDecimal farmsize);

	/** Get farmsize	  */
	public BigDecimal getfarmsize();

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

    /** Column name Length */
    public static final String COLUMNNAME_Length = "Length";

	/** Set Length	  */
	public void setLength (BigDecimal Length);

	/** Get Length	  */
	public BigDecimal getLength();

    /** Column name shedno */
    public static final String COLUMNNAME_shedno = "shedno";

	/** Set shedno	  */
	public void setshedno (int shedno);

	/** Get shedno	  */
	public int getshedno();

    /** Column name T_BusinessPartnerInfo_ID */
    public static final String COLUMNNAME_T_BusinessPartnerInfo_ID = "T_BusinessPartnerInfo_ID";

	/** Set T_BusinessPartnerInfo	  */
	public void setT_BusinessPartnerInfo_ID (int T_BusinessPartnerInfo_ID);

	/** Get T_BusinessPartnerInfo	  */
	public int getT_BusinessPartnerInfo_ID();

	public I_T_BusinessPartnerInfo getT_BusinessPartnerInfo() throws RuntimeException;

    /** Column name T_BusinessPartnerShedInfo_ID */
    public static final String COLUMNNAME_T_BusinessPartnerShedInfo_ID = "T_BusinessPartnerShedInfo_ID";

	/** Set T_BusinessPartnerShedInfo	  */
	public void setT_BusinessPartnerShedInfo_ID (int T_BusinessPartnerShedInfo_ID);

	/** Get T_BusinessPartnerShedInfo	  */
	public int getT_BusinessPartnerShedInfo_ID();

    /** Column name T_BusinessPartnerShedInfo_UU */
    public static final String COLUMNNAME_T_BusinessPartnerShedInfo_UU = "T_BusinessPartnerShedInfo_UU";

	/** Set T_BusinessPartnerShedInfo_UU	  */
	public void setT_BusinessPartnerShedInfo_UU (String T_BusinessPartnerShedInfo_UU);

	/** Get T_BusinessPartnerShedInfo_UU	  */
	public String getT_BusinessPartnerShedInfo_UU();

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

    /** Column name Width */
    public static final String COLUMNNAME_Width = "Width";

	/** Set Width	  */
	public void setWidth (BigDecimal Width);

	/** Get Width	  */
	public BigDecimal getWidth();
	
	/*
	 * by ayesha @20jun2023 for Line officer in import BP
	 */


    /** Column name LineOfficer_ID */
    public static final String COLUMNNAME_LineOfficer_ID = "LineOfficer_ID";

	/** Set Business Partner .
	  * Identifies a Business Partner
	  */
	public void setLineOfficer_ID (int LineOfficer_ID);

	/** Get Business Partner .
	  * Identifies a Business Partner
	  */
	public int getLineOfficer_ID();
	
	//end
}
