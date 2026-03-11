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

import org.compiere.model.I_C_DocType;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_Challan
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_Challan 
{

    /** TableName=T_Challan */
    public static final String Table_Name = "T_Challan";

    /** AD_Table_ID=1000367 */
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

    /** Column name binNumber */
    public static final String COLUMNNAME_binNumber = "binNumber";

	/** Set binNumber	  */
	public void setbinNumber (String binNumber);

	/** Get binNumber	  */
	public String getbinNumber();

    /** Column name Bin_Org_ID */
    public static final String COLUMNNAME_Bin_Org_ID = "Bin_Org_ID";

	/** Set BIN Organization	  */
	public void setBin_Org_ID (int Bin_Org_ID);

	/** Get BIN Organization	  */
	public int getBin_Org_ID();

    /** Column name Challan_Code */
    public static final String COLUMNNAME_Challan_Code = "Challan_Code";

	/** Set Challan_Code	  */
	public void setChallan_Code (String Challan_Code);

	/** Get Challan_Code	  */
	public String getChallan_Code();

    /** Column name ChallanNO */
    public static final String COLUMNNAME_ChallanNO = "ChallanNO";

	/** Set Challan NO	  */
	public void setChallanNO (String ChallanNO);

	/** Get Challan NO	  */
	public String getChallanNO();

    /** Column name ChallanType */
    public static final String COLUMNNAME_ChallanType = "ChallanType";

	/** Set Challan Type	  */
	public void setChallanType (String ChallanType);

	/** Get Challan Type	  */
	public String getChallanType();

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

    /** Column name DateFrom */
    public static final String COLUMNNAME_DateFrom = "DateFrom";

	/** Set Date From.
	  * Starting date for a range
	  */
	public void setDateFrom (Timestamp DateFrom);

	/** Get Date From.
	  * Starting date for a range
	  */
	public Timestamp getDateFrom();

    /** Column name DateTo */
    public static final String COLUMNNAME_DateTo = "DateTo";

	/** Set Date To.
	  * End date of a date range
	  */
	public void setDateTo (Timestamp DateTo);

	/** Get Date To.
	  * End date of a date range
	  */
	public Timestamp getDateTo();

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getVDSDesc();
	
	/** Column name Description */
    public static final String COLUMNNAME_VDSDesc = "VDSDesc";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setVDSDesc (String VDSDesc);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();


    /** Column name DocStatus */
    public static final String COLUMNNAME_DocStatus = "DocStatus";

	/** Set Document Status.
	  * The current status of the document
	  */
	public void setDocStatus (String DocStatus);

	/** Get Document Status.
	  * The current status of the document
	  */
	public String getDocStatus();

    /** Column name DocumentNo */
    public static final String COLUMNNAME_DocumentNo = "DocumentNo";

	/** Set Document No.
	  * Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo);

	/** Get Document No.
	  * Document sequence number of the document
	  */
	public String getDocumentNo();

    /** Column name GrandTotal */
    public static final String COLUMNNAME_GrandTotal = "GrandTotal";

	/** Set Grand Total.
	  * Total amount of document
	  */
	public void setGrandTotal (BigDecimal GrandTotal);

	/** Get Grand Total.
	  * Total amount of document
	  */
	public BigDecimal getGrandTotal();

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

    /** Column name isPaymentCreated */
    public static final String COLUMNNAME_isPaymentCreated = "isPaymentCreated";

	/** Set Payment Created	  */
	public void setisPaymentCreated (boolean isPaymentCreated);

	/** Get Payment Created	  */
	public boolean isPaymentCreated();

    /** Column name rcvByTreasury_Date */
    public static final String COLUMNNAME_rcvByTreasury_Date = "rcvByTreasury_Date";

	/** Set rcvByTreasury_Date	  */
	public void setrcvByTreasury_Date (Timestamp rcvByTreasury_Date);

	/** Get rcvByTreasury_Date	  */
	public Timestamp getrcvByTreasury_Date();

    /** Column name TaxCode */
    public static final String COLUMNNAME_TaxCode = "TaxCode";

	/** Set TaxCode	  */
	public void setTaxCode (String TaxCode);

	/** Get TaxCode	  */
	public String getTaxCode();

    /** Column name taxLawName */
    public static final String COLUMNNAME_taxLawName = "taxLawName";

	/** Set taxLawName	  */
	public void settaxLawName (String taxLawName);

	/** Get taxLawName	  */
	public String gettaxLawName();

    /** Column name T_Challan_ID */
    public static final String COLUMNNAME_T_Challan_ID = "T_Challan_ID";

	/** Set T_Challan	  */
	public void setT_Challan_ID (int T_Challan_ID);

	/** Get T_Challan	  */
	public int getT_Challan_ID();

    /** Column name T_Challan_UU */
    public static final String COLUMNNAME_T_Challan_UU = "T_Challan_UU";

	/** Set T_Challan_UU	  */
	public void setT_Challan_UU (String T_Challan_UU);

	/** Get T_Challan_UU	  */
	public String getT_Challan_UU();

    /** Column name treasuryAssignTo_ID */
    public static final String COLUMNNAME_treasuryAssignTo_ID = "treasuryAssignTo_ID";

	/** Set Assign To In Treasury	  */
	public void settreasuryAssignTo_ID (int treasuryAssignTo_ID);

	/** Get Assign To In Treasury	  */
	public int gettreasuryAssignTo_ID();

    /** Column name T_TDS_ID */
    public static final String COLUMNNAME_T_TDS_ID = "T_TDS_ID";

	/** Set T_TDS	  */
	public void setT_TDS_ID (int T_TDS_ID);

	/** Get T_TDS	  */
	//public int getT_TDS_ID();

	//public I_T_TDS getT_TDS() throws RuntimeException;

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

    /** Column name VatCode */
    public static final String COLUMNNAME_VatCode = "VatCode";

	/** Set VatCode	  */
	public void setVatCode (String VatCode);

	/** Get VatCode	  */
	public String getVatCode();
	
    /** Column name DocAction */
    public static final String COLUMNNAME_DocAction = "DocAction";

	/** Set Document Action.
	  * The targeted status of the document
	  */
	public void setDocAction (String DocAction);

	/** Get Document Action.
	  * The targeted status of the document
	  */
	public String getDocAction();
	
    /** Column name Processed */
    public static final String COLUMNNAME_Processed = "Processed";

	/** Set Processed.
	  * The document has been processed
	  */
	public void setProcessed (boolean Processed);

	/** Get Processed.
	  * The document has been processed
	  */
	public boolean isProcessed();
	
    /** Column name C_DocType_ID */
    public static final String COLUMNNAME_C_DocType_ID = "C_DocType_ID";

	/** Set Document Type.
	  * Document type or rules
	  */
	public void setC_DocType_ID (int C_DocType_ID);

	/** Get Document Type.
	  * Document type or rules
	  */
	public int getC_DocType_ID();

	public I_C_DocType getC_DocType() throws Exception;
	
    /** Column name Supervisor_ID */
    public static final String COLUMNNAME_Supervisor_ID = "Supervisor_ID";

	/** Set Supervisor.
	  * Supervisor for this user/organization - used for escalation and approval
	  */
	public void setSupervisor_ID (int Supervisor_ID);

	/** Get Supervisor.
	  * Supervisor for this user/organization - used for escalation and approval
	  */
	public int getSupervisor_ID();
	
	//====================For Treasury Bill Receive on 16-05-2019=============
	
	 /** Column name billApprovedBy_ID */
    public static final String COLUMNNAME_billApprovedBy_ID = "billApprovedBy_ID";

	/** Set billApprovedBy_ID.
	  * billApprovedBy_ID
	  */
	public void setbillApprovedBy_ID (int billApprovedBy_ID);

	/** Get billApprovedBy_ID.
	  * billApprovedBy_ID
	  */
	public int getbillApprovedBy_ID();
	
	  /** Column name billApprovedDate */
    public static final String COLUMNNAME_billApprovedDate = "billApprovedDate";

	/** Set E_Payment_date	  */
	public void setbillApprovedDate (Timestamp billApprovedDate);

	/** Get billApprovedDate  */
	public Timestamp getbillApprovedDate();
}
