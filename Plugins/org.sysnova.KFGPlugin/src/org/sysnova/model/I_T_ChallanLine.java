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

/** Generated Interface for T_ChallanLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_ChallanLine 
{

    /** TableName=T_ChallanLine */
    public static final String Table_Name = "T_ChallanLine";

    /** AD_Table_ID=1000368 */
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

    /** Column name aitHeadName */
    public static final String COLUMNNAME_aitHeadName = "aitHeadName";

	/** Set aitHeadName	  */
	public void setaitHeadName (String aitHeadName);

	/** Get aitHeadName	  */
	public String getaitHeadName();

    /** Column name BillValue */
    public static final String COLUMNNAME_BillValue = "BillValue";

	/** Set Bill Value	  */
	public void setBillValue (BigDecimal BillValue);

	/** Get Bill Value	  */
	public BigDecimal getBillValue();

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

    /** Column name C_Invoice_ID */
    public static final String COLUMNNAME_C_Invoice_ID = "C_Invoice_ID";

	/** Set Invoice.
	  * Invoice Identifier
	  */
	public void setC_Invoice_ID (int C_Invoice_ID);

	/** Get Invoice.
	  * Invoice Identifier
	  */
	public int getC_Invoice_ID();

	public org.compiere.model.I_C_Invoice getC_Invoice() throws RuntimeException;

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

    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

    /** Column name InvDoc */
    public static final String COLUMNNAME_InvDoc = "InvDoc";

	/** Set Inv Doc	  */
	public void setInvDoc (String InvDoc);

	/** Get Inv Doc	  */
	public String getInvDoc();

    /** Column name InvoiceLineIDs */
    public static final String COLUMNNAME_InvoiceLineIDs = "InvoiceLineIDs";

	/** Set InvoiceLineIDs	  */
	public void setInvoiceLineIDs (String InvoiceLineIDs);

	/** Get InvoiceLineIDs	  */
	public String getInvoiceLineIDs();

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

    /** Column name poName */
    public static final String COLUMNNAME_poName = "poName";

	/** Set poName	  */
	public void setpoName (String poName);

	/** Get poName	  */
	public String getpoName();

    /** Column name ProductName */
    public static final String COLUMNNAME_ProductName = "ProductName";

	/** Set Product Name.
	  * Name of the Product
	  */
	public void setProductName (String ProductName);

	/** Get Product Name.
	  * Name of the Product
	  */
	public String getProductName();

    /** Column name TaxAmt */
    public static final String COLUMNNAME_TaxAmt = "TaxAmt";

	/** Set Tax Amount.
	  * Tax Amount for a document
	  */
	public void setTaxAmt (BigDecimal TaxAmt);

	/** Get Tax Amount.
	  * Tax Amount for a document
	  */
	public BigDecimal getTaxAmt();

	
	   /** Column name TaxAmt */
    public static final String COLUMNNAME_challan_percentage = "challan_percentage";

	/** Set Tax Amount.
	  * Tax Amount for a document
	  */
	public void setchallan_percentage (BigDecimal challan_percentage);

	/** Get Tax Amount.
	  * Tax Amount for a document
	  */
	public BigDecimal getchallan_percentage();
	
	
	
	
    /** Column name T_Bill_Checking_ID */
    public static final String COLUMNNAME_T_Bill_Checking_ID = "T_Bill_Checking_ID";

	/** Set T_Bill_Checking	  */
	public void setT_Bill_Checking_ID (int T_Bill_Checking_ID);

	/** Get T_Bill_Checking	  */
	public int getT_Bill_Checking_ID();

	public I_T_Bill_Checking getT_Bill_Checking() throws RuntimeException;
	
	/** Column name T_Bill_Checking_ID */
    public static final String COLUMNNAME_C_Payment_ID = "C_Payment_ID";

	/** Set T_Bill_Checking	  */
	public void setC_Payment_ID (int C_Payment_ID);

	/** Get T_Bill_Checking	  */
	public int getC_Payment_ID();


    /** Column name T_Challan_ID */
    public static final String COLUMNNAME_T_Challan_ID = "T_Challan_ID";

	/** Set T_Challan	  */
	public void setT_Challan_ID (int T_Challan_ID);

	/** Get T_Challan	  */
	public int getT_Challan_ID();

	public I_T_Challan getT_Challan() throws RuntimeException;

    /** Column name T_ChallanLine_ID */
    public static final String COLUMNNAME_T_ChallanLine_ID = "T_ChallanLine_ID";

	/** Set T_ChallanLine	  */
	public void setT_ChallanLine_ID (int T_ChallanLine_ID);

	/** Get T_ChallanLine	  */
	public int getT_ChallanLine_ID();

    /** Column name T_ChallanLine_UU */
    public static final String COLUMNNAME_T_ChallanLine_UU = "T_ChallanLine_UU";

	/** Set T_ChallanLine_UU	  */
	public void setT_ChallanLine_UU (String T_ChallanLine_UU);

	/** Get T_ChallanLine_UU	  */
	public String getT_ChallanLine_UU();

    /** Column name tdsName */
    public static final String COLUMNNAME_tdsName = "tdsName";

	/** Set TDS Name	  */
	public void settdsName (String tdsName);

	/** Get TDS Name	  */
	public String gettdsName();

    /** Column name tdsSection */
    public static final String COLUMNNAME_tdsSection = "tdsSection";

	/** Set TDS Section	  */
	public void settdsSection (String tdsSection);

	/** Get TDS Section	  */
	public String gettdsSection();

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
