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

/** Generated Interface for T_bPartner_TermsLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_bPartner_TermsLine 
{

    /** TableName=T_bPartner_TermsLine */
    public static final String Table_Name = "T_bPartner_TermsLine";

    /** AD_Table_ID=1000374 */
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

    /** Column name C_Activity_ID */
    public static final String COLUMNNAME_C_Activity_ID = "C_Activity_ID";

	/** Set Activity.
	  * Business Activity
	  */
	public void setC_Activity_ID (int C_Activity_ID);

	/** Get Activity.
	  * Business Activity
	  */
	public int getC_Activity_ID();

	public org.compiere.model.I_C_Activity getC_Activity() throws RuntimeException;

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

    /** Column name CreditAmount */
    public static final String COLUMNNAME_CreditAmount = "CreditAmount";

	/** Set Credit Amount	  */
	public void setCreditAmount (BigDecimal CreditAmount);

	/** Get Credit Amount	  */
	public BigDecimal getCreditAmount();

    /** Column name Exclucivity */
    public static final String COLUMNNAME_Exclucivity = "Exclucivity";

	/** Set Exclucivity	  */
	public void setExclucivity (boolean Exclucivity);

	/** Get Exclucivity	  */
	public boolean isExclucivity();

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

    /** Column name IsApproved */
    public static final String COLUMNNAME_IsApproved = "IsApproved";

	/** Set Approved.
	  * Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved);

	/** Get Approved.
	  * Indicates if this document requires approval
	  */
	public boolean isApproved();

    /** Column name RecordType */
    public static final String COLUMNNAME_RecordType = "RecordType";

	/** Set Record Type	  */
	public void setRecordType (String RecordType);

	/** Get Record Type	  */
	public String getRecordType();

    /** Column name T_bPartner_Terms_ID */
    public static final String COLUMNNAME_T_bPartner_Terms_ID = "T_bPartner_Terms_ID";

	/** Set T_bPartner_Terms	  */
	public void setT_bPartner_Terms_ID (int T_bPartner_Terms_ID);

	/** Get T_bPartner_Terms	  */
	public int getT_bPartner_Terms_ID();

	public I_T_bPartner_Terms getT_bPartner_Terms() throws RuntimeException;

    /** Column name T_bPartner_TermsLine_ID */
    public static final String COLUMNNAME_T_bPartner_TermsLine_ID = "T_bPartner_TermsLine_ID";

	/** Set T_bPartner_TermsLine	  */
	public void setT_bPartner_TermsLine_ID (int T_bPartner_TermsLine_ID);

	/** Get T_bPartner_TermsLine	  */
	public int getT_bPartner_TermsLine_ID();

    /** Column name T_bPartner_TermsLine_UU */
    public static final String COLUMNNAME_T_bPartner_TermsLine_UU = "T_bPartner_TermsLine_UU";

	/** Set T_bPartner_TermsLine_UU	  */
	public void setT_bPartner_TermsLine_UU (String T_bPartner_TermsLine_UU);

	/** Get T_bPartner_TermsLine_UU	  */
	public String getT_bPartner_TermsLine_UU();

    /** Column name TreadTerms */
    public static final String COLUMNNAME_TreadTerms = "TreadTerms";

	/** Set Tread Terms	  */
	public void setTreadTerms (String TreadTerms);

	/** Get Tread Terms	  */
	public String getTreadTerms();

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

    /** Column name ValidFrom */
    public static final String COLUMNNAME_ValidFrom = "ValidFrom";

	/** Set Valid from.
	  * Valid from including this date (first day)
	  */
	public void setValidFrom (Timestamp ValidFrom);

	/** Get Valid from.
	  * Valid from including this date (first day)
	  */
	public Timestamp getValidFrom();

    /** Column name ValidTo */
    public static final String COLUMNNAME_ValidTo = "ValidTo";

	/** Set Valid to.
	  * Valid to including this date (last day)
	  */
	public void setValidTo (Timestamp ValidTo);

	/** Get Valid to.
	  * Valid to including this date (last day)
	  */
	public Timestamp getValidTo();
	

    /** Column name territory_ID */
    public static final String COLUMNNAME_territory_ID = "territory_ID";

	/** Set territory_ID	  */
	public void setterritory_ID (int territory_ID);

	/** Get territory_ID	  */
	public int getterritory_ID();

	public org.compiere.model.I_C_SalesRegion getterritory() throws RuntimeException;
	

    /** Column name StartDate */
    public static final String COLUMNNAME_StartDate = "StartDate";

	/** Set Start Date.
	  * First effective day (inclusive)
	  */
	public void setStartDate (Timestamp StartDate);

	/** Get Start Date.
	  * First effective day (inclusive)
	  */
	public Timestamp getStartDate();	
	
    /** Column name EndDate */
    public static final String COLUMNNAME_EndDate = "EndDate";

	/** Set End Date.
	  * Last effective date (inclusive)
	  */
	public void setEndDate (Timestamp EndDate);

	/** Get End Date.
	  * Last effective date (inclusive)
	  */
	public Timestamp getEndDate();
	

    /** Column name Customer_ID */
    public static final String COLUMNNAME_Customer_ID = "Customer_ID";

	/** Set Customer	  */
	public void setCustomer_ID (int Customer_ID);

	/** Get Customer	  */
	public int getCustomer_ID();
	
	

    /** Column name T_SalesActivity_ID */
    public static final String COLUMNNAME_T_SalesActivity_ID = "T_SalesActivity_ID";

	/** Set T_SalesActivity	  */
	public void setT_SalesActivity_ID (int T_SalesActivity_ID);

	/** Get T_SalesActivity	  */
	public int getT_SalesActivity_ID();

}
