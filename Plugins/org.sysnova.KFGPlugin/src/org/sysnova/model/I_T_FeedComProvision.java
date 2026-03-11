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

/** Generated Interface for T_FeedComProvision
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_FeedComProvision 
{

    /** TableName=T_FeedComProvision */
    public static final String Table_Name = "T_FeedComProvision";

    /** AD_Table_ID=1000385 */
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

    /** Column name calculatedComAmt */
    public static final String COLUMNNAME_calculatedComAmt = "calculatedComAmt";

	/** Set Calculated Commission Amt	  */
	public void setcalculatedComAmt (BigDecimal calculatedComAmt);

	/** Get Calculated Commission Amt	  */
	public BigDecimal getcalculatedComAmt();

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

    /** Column name commisionType */
    public static final String COLUMNNAME_commisionType = "commisionType";

	/** Set Commision Type	  */
	public void setcommisionType (String commisionType);

	/** Get Commision Type	  */
	public String getcommisionType();

    /** Column name CommissionAmt */
    public static final String COLUMNNAME_CommissionAmt = "CommissionAmt";

	/** Set Commission Amount.
	  * Commission Amount
	  */
	public void setCommissionAmt (BigDecimal CommissionAmt);

	/** Get Commission Amount.
	  * Commission Amount
	  */
	public BigDecimal getCommissionAmt();

    /** Column name comPercent */
    public static final String COLUMNNAME_comPercent = "comPercent";

	/** Set Commission Percent (%)	  */
	public void setcomPercent (BigDecimal comPercent);

	/** Get Commission Percent (%)	  */
	public BigDecimal getcomPercent();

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

    /** Column name CurrentQty */
    public static final String COLUMNNAME_CurrentQty = "CurrentQty";

	/** Set Current Quantity.
	  * Current Quantity
	  */
	public void setCurrentQty (BigDecimal CurrentQty);

	/** Get Current Quantity.
	  * Current Quantity
	  */
	public BigDecimal getCurrentQty();

    /** Column name Date1 */
    public static final String COLUMNNAME_Date1 = "Date1";

	/** Set Date.
	  * Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1);

	/** Get Date.
	  * Date when business is not conducted
	  */
	public Timestamp getDate1();

    /** Column name DateProcessed */
    public static final String COLUMNNAME_DateProcessed = "DateProcessed";

	/** Set Date Processed	  */
	public void setDateProcessed (Timestamp DateProcessed);

	/** Get Date Processed	  */
	public Timestamp getDateProcessed();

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

    /** Column name isprocessed */
    public static final String COLUMNNAME_isprocessed = "isprocessed";

	/** Set isprocessed	  */
	public void setisprocessed (boolean isprocessed);

	/** Get isprocessed	  */
	public boolean isprocessed();

    /** Column name isProvisioned */
    public static final String COLUMNNAME_isProvisioned = "isProvisioned";

	/** Set isProvisioned	  */
	public void setisProvisioned (boolean isProvisioned);

	/** Get isProvisioned	  */
	public boolean isProvisioned();

    /** Column name OldQty */
    public static final String COLUMNNAME_OldQty = "OldQty";

	/** Set Old Current Quantity.
	  * Old current quantity before the processing of M_CostDetail
	  */
	public void setOldQty (BigDecimal OldQty);

	/** Get Old Current Quantity.
	  * Old current quantity before the processing of M_CostDetail
	  */
	public BigDecimal getOldQty();

    /** Column name provisionDate */
    public static final String COLUMNNAME_provisionDate = "provisionDate";

	/** Set Provision Date	  */
	public void setprovisionDate (Timestamp provisionDate);

	/** Get Provision Date	  */
	public Timestamp getprovisionDate();

    /** Column name provision_type */
    public static final String COLUMNNAME_provision_type = "provision_type";

	/** Set provision_type	  */
	public void setprovision_type (String provision_type);

	/** Get provision_type	  */
	public String getprovision_type();

    /** Column name SalesVolume */
    public static final String COLUMNNAME_SalesVolume = "SalesVolume";

	/** Set Sales Volume in 1.000.
	  * Total Volume of Sales in Thousands of Currency
	  */
	public void setSalesVolume (BigDecimal SalesVolume);

	/** Get Sales Volume in 1.000.
	  * Total Volume of Sales in Thousands of Currency
	  */
	public BigDecimal getSalesVolume();

    /** Column name T_FeedComProvision_ID */
    public static final String COLUMNNAME_T_FeedComProvision_ID = "T_FeedComProvision_ID";

	/** Set T_FeedComProvision	  */
	public void setT_FeedComProvision_ID (int T_FeedComProvision_ID);

	/** Get T_FeedComProvision	  */
	public int getT_FeedComProvision_ID();

    /** Column name T_FeedComProvision_UU */
    public static final String COLUMNNAME_T_FeedComProvision_UU = "T_FeedComProvision_UU";

	/** Set T_FeedComProvision_UU	  */
	public void setT_FeedComProvision_UU (String T_FeedComProvision_UU);

	/** Get T_FeedComProvision_UU	  */
	public String getT_FeedComProvision_UU();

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
}
