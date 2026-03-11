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

/** Generated Interface for T_CBF_Shed
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_CBF_Shed 
{

    /** TableName=T_CBF_Shed */
    public static final String Table_Name = "T_CBF_Shed";

    /** AD_Table_ID=1000267 */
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

    /** Column name C_BPartner_ID */
    public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";

	/** Set Business Partner .
	  * Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID);

	/** Get Business Partner .
	  * Identifies a Business Partner
	  */
	public int getC_BPartner_ID();

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException;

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

    /** Column name direction */
    public static final String COLUMNNAME_direction = "direction";

	/** Set Direction	  */
	public void setdirection (String direction);

	/** Get Direction	  */
	public String getdirection();

    /** Column name farmsize */
    public static final String COLUMNNAME_farmsize = "farmsize";

	/** Set Area  (Sq.feet)	  */
	public void setfarmsize (BigDecimal farmsize);

	/** Get Area  (Sq.feet)	  */
	public BigDecimal getfarmsize();

    /** Column name floortype */
    public static final String COLUMNNAME_floortype = "floortype";

	/** Set Floor type	  */
	public void setfloortype (String floortype);

	/** Get Floor type	  */
	public String getfloortype();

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

    /** Column name newconstruction */
    public static final String COLUMNNAME_newconstruction = "newconstruction";

	/** Set New construction	  */
	public void setnewconstruction (boolean newconstruction);

	/** Get New construction	  */
	public boolean isnewconstruction();

    /** Column name rearingarea */
    public static final String COLUMNNAME_rearingarea = "rearingarea";

	/** Set Rearing area	  */
	public void setrearingarea (String rearingarea);

	/** Get Rearing area	  */
	public String getrearingarea();

    /** Column name rooftype */
    public static final String COLUMNNAME_rooftype = "rooftype";

	/** Set Roof type	  */
	public void setrooftype (String rooftype);

	/** Get Roof type	  */
	public String getrooftype();

    /** Column name shedno */
    public static final String COLUMNNAME_shedno = "shedno";

	/** Set Shed no.	  */
	public void setshedno (int shedno);

	/** Get Shed no.	  */
	public int getshedno();

    /** Column name swh */
    public static final String COLUMNNAME_swh = "swh";

	/** Set Side wall Ht	  */
	public void setswh (String swh);

	/** Get Side wall Ht	  */
	public String getswh();

    /** Column name T_CBF_Shed_ID */
    public static final String COLUMNNAME_T_CBF_Shed_ID = "T_CBF_Shed_ID";

	/** Set T_CBF_Shed	  */
	public void setT_CBF_Shed_ID (int T_CBF_Shed_ID);

	/** Get T_CBF_Shed	  */
	public int getT_CBF_Shed_ID();

    /** Column name T_CBF_Shed_UU */
    public static final String COLUMNNAME_T_CBF_Shed_UU = "T_CBF_Shed_UU";

	/** Set T_CBF_Shed_UU	  */
	public void setT_CBF_Shed_UU (String T_CBF_Shed_UU);

	/** Get T_CBF_Shed_UU	  */
	public String getT_CBF_Shed_UU();

    /** Column name total */
    public static final String COLUMNNAME_total = "total";

	/** Set Total	  */
	public void settotal (BigDecimal total);

	/** Get Total	  */
	public BigDecimal gettotal();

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

    /** Column name Width */
    public static final String COLUMNNAME_Width = "Width";

	/** Set Width	  */
	public void setWidth (BigDecimal Width);

	/** Get Width	  */
	public BigDecimal getWidth();

    /** Column name wmh */
    public static final String COLUMNNAME_wmh = "wmh";

	/** Set Wire mesh Ht	  */
	public void setwmh (String wmh);

	/** Get Wire mesh Ht	  */
	public String getwmh();
	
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
