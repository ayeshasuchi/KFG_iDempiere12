/**********************************************************************
 * This file is part of Adempiere ERP Bazaar                          *
 * http://www.adempiere.org                                           *
 *                                                                    *
 * Copyright (C) Trifon Trifonov.                                     *
 * Copyright (C) Contributors                                         *
 *                                                                    *
 * This program is free software;
 you can redistribute it and/or      *
 * modify it under the terms of the GNU General Public License        *
 * as published by the Free Software Foundation;
 either version 2     *
 * of the License, or (at your option) any later version.             *
 *                                                                    *
 * This program is distributed in the hope that it will be useful,    *
 * but WITHOUT ANY WARRANTY;
 without even the implied warranty of     *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the       *
 * GNU General Public License for more details.                       *
 *                                                                    *
 * You should have received a copy of the GNU General Public License  *
 * along with this program;
 if not, write to the Free Software        *
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston,         *
 * MA 02110-1301, USA.                                                *
 *                                                                    *
 * Contributors:                                                      *
 * - Trifon Trifonov (trifonnt@users.sourceforge.net)                 *
 *                                                                    *
 * Sponsors:                                                          *
 * - Company (http://www.site.com)                                    *
 **********************************************************************/
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_Bill_Checking
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_Bill_Checking 
{

    /** TableName=T_Bill_Checking */
    public static final String Table_Name = "T_Bill_Checking";

    /** AD_Table_ID=1000152 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AdDedcmnt */
    public static final String COLUMNNAME_AdDedcmnt = "AdDedcmnt";

	/** Set AdvanceDeductionComment	  */
	public void setAdDedcmnt (String AdDedcmnt);

	/** Get AdvanceDeductionComment	  */
	public String getAdDedcmnt();

    /** Column name AD_User_ID */
    public static final String COLUMNNAME_AD_User_ID = "AD_User_ID";

	/** Set User/Contact.
	  * User within the system - Internal or Business Partner Contact
	  */
	public void setAD_User_ID (int AD_User_ID);

	/** Get User/Contact.
	  * User within the system - Internal or Business Partner Contact
	  */
	public int getAD_User_ID();

	public I_AD_User getAD_User() throws Exception;

    /** Column name Advance_Deduction */
    public static final String COLUMNNAME_Advance_Deduction = "Advance_Deduction";

	/** Set Advance_Deduction	  */
	public void setAdvance_Deduction (String Advance_Deduction);

	/** Get Advance_Deduction	  */
	public String getAdvance_Deduction();

    /** Column name adv_Charge_ID */
    public static final String COLUMNNAME_adv_Charge_ID = "adv_Charge_ID";

	/** Set adv_Charge_ID	  */
	public void setadv_Charge_ID (int adv_Charge_ID);

	/** Get adv_Charge_ID	  */
	public int getadv_Charge_ID();

    /** Column name Amount */
    public static final String COLUMNNAME_Amount = "Amount";

	/** Set Amount.
	  * Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount);

	/** Get Amount.
	  * Amount in a defined currency
	  */
	public BigDecimal getAmount();

    /** Column name assignDate */
    public static final String COLUMNNAME_assignDate = "assignDate";

	/** Set Assign Date	  */
	public void setassignDate (Timestamp assignDate);

	/** Get Assign Date	  */
	public Timestamp getassignDate();

    /** Column name assignedBy_ID */
    public static final String COLUMNNAME_assignedBy_ID = "assignedBy_ID";

	/** Set assignedBy_ID	  */
	public void setassignedBy_ID (int assignedBy_ID);

	/** Get assignedBy_ID	  */
	public int getassignedBy_ID();

    /** Column name Bill_Number */
    public static final String COLUMNNAME_Bill_Number = "Bill_Number";

	/** Set Bill_Number	  */
	public void setBill_Number (String Bill_Number);

	/** Get Bill_Number	  */
	public String getBill_Number();

    /** Column name Bill_Tax_Deduction */
    public static final String COLUMNNAME_Bill_Tax_Deduction = "Bill_Tax_Deduction";

	/** Set Bill_Tax_Deduction	  */
	public void setBill_Tax_Deduction (String Bill_Tax_Deduction);

	/** Get Bill_Tax_Deduction	  */
	public String getBill_Tax_Deduction();

    /** Column name Bill_Vat_Deduction */
    public static final String COLUMNNAME_Bill_Vat_Deduction = "Bill_Vat_Deduction";

	/** Set Bill_Vat_Deduction	  */
	public void setBill_Vat_Deduction (String Bill_Vat_Deduction);

	/** Get Bill_Vat_Deduction	  */
	public String getBill_Vat_Deduction();

    /** Column name B_Submit_date */
    public static final String COLUMNNAME_B_Submit_date = "B_Submit_date";

	/** Set B_Submit_date	  */
	public void setB_Submit_date (Timestamp B_Submit_date);

	/** Get B_Submit_date	  */
	public Timestamp getB_Submit_date();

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

	public I_C_BPartner getC_BPartner() throws Exception;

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

    /** Column name Checked_By_ID */
    public static final String COLUMNNAME_Checked_By_ID = "Checked_By_ID";

	/** Set Checked By	  */
	public void setChecked_By_ID (int Checked_By_ID);

	/** Get Checked By	  */
	public int getChecked_By_ID();

    /** Column name Checked_date */
    public static final String COLUMNNAME_Checked_date = "Checked_date";

	/** Set Checked_date	  */
	public void setChecked_date (Timestamp Checked_date);

	/** Get Checked_date	  */
	public Timestamp getChecked_date();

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

	public I_C_Invoice getC_Invoice() throws Exception;

    /** Column name Comments */
    public static final String COLUMNNAME_Comments = "Comments";

	/** Set Comments.
	  * Comments or additional information
	  */
	public void setComments (String Comments);

	/** Get Comments.
	  * Comments or additional information
	  */
	public String getComments();

    /** Column name Confirm */
    public static final String COLUMNNAME_Confirm = "Confirm";

	/** Set Confirm	  */
	public void setConfirm (boolean Confirm);

	/** Get Confirm	  */
	public boolean isConfirm();
	
	/** Column name Confirm */
    public static final String COLUMNNAME_IsCash = "IsCash";

	/** Set Confirm	  */
	public void setIsCash (boolean IsCash);

	/** Get Confirm	  */
	public boolean IsCash();

    /** Column name C_Order_ID */
    public static final String COLUMNNAME_C_Order_ID = "C_Order_ID";

	/** Set Order.
	  * Order
	  */
	public void setC_Order_ID (int C_Order_ID);

	/** Get Order.
	  * Order
	  */
	public int getC_Order_ID();

	public I_C_Order getC_Order() throws Exception;

    /** Column name C_Payment_ID */
    public static final String COLUMNNAME_C_Payment_ID = "C_Payment_ID";

	/** Set Payment.
	  * Payment identifier
	  */
	public void setC_Payment_ID (int C_Payment_ID);

	/** Get Payment.
	  * Payment identifier
	  */
	public int getC_Payment_ID();
	
	
    /** Column name C_Payment_ID */
    public static final String COLUMNNAME_C_Cash_ID = "C_Cash_ID";

	/** Set Payment.
	  * Payment identifier
	  */
	public void setC_Cash_ID (int C_Cash_ID);

	/** Get Payment.
	  * Payment identifier
	  */
	public int getC_Cash_ID();
	
	

	public I_C_Payment getC_Payment() throws Exception;

    /** Column name CreatePayment */
    public static final String COLUMNNAME_CreatePayment = "CreatePayment";

	/** Set Create Payment	  */
	public void setCreatePayment (String CreatePayment);

	/** Get Create Payment	  */
	public String getCreatePayment();

    /** Column name C_RfQ_ID */
    public static final String COLUMNNAME_C_RfQ_ID = "C_RfQ_ID";

	/** Set RfQ.
	  * Request for Quotation
	  */
	public void setC_RfQ_ID (int C_RfQ_ID);

	/** Get RfQ.
	  * Request for Quotation
	  */
	public int getC_RfQ_ID();

	public I_C_RfQ getC_RfQ() throws Exception;

    /** Column name DeductedAdvancedamount */
    public static final String COLUMNNAME_DeductedAdvancedamount = "DeductedAdvancedamount";

	/** Set DeductedAdvancedamount	  */
	public void setDeductedAdvancedamount (BigDecimal DeductedAdvancedamount);

	/** Get DeductedAdvancedamount	  */
	public BigDecimal getDeductedAdvancedamount();

    /** Column name DeductedTaxAmount */
    public static final String COLUMNNAME_DeductedTaxAmount = "DeductedTaxAmount";

	/** Set DeductedTaxAmount	  */
	public void setDeductedTaxAmount (BigDecimal DeductedTaxAmount);

	/** Get DeductedTaxAmount	  */
	public BigDecimal getDeductedTaxAmount();

    /** Column name DeductedVatamnt */
    public static final String COLUMNNAME_DeductedVatamnt = "DeductedVatamnt";

	/** Set DeductedVatamnt	  */
	public void setDeductedVatamnt (BigDecimal DeductedVatamnt);

	/** Get DeductedVatamnt	  */
	public BigDecimal getDeductedVatamnt();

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

    /** Column name E_Payment_date */
    public static final String COLUMNNAME_E_Payment_date = "E_Payment_date";

	/** Set E_Payment_date	  */
	public void setE_Payment_date (Timestamp E_Payment_date);

	/** Get E_Payment_date	  */
	public Timestamp getE_Payment_date();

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

    /** Column name M_Requisition_ID */
    public static final String COLUMNNAME_M_Requisition_ID = "M_Requisition_ID";

	/** Set Requisition.
	  * Material Requisition
	  */
	public void setM_Requisition_ID (int M_Requisition_ID);

	/** Get Requisition.
	  * Material Requisition
	  */
	public int getM_Requisition_ID();

	public I_M_Requisition getM_Requisition() throws Exception;

    /** Column name other_Charge_ID */
    public static final String COLUMNNAME_other_Charge_ID = "other_Charge_ID";

	/** Set other_Charge_ID	  */
	public void setother_Charge_ID (int other_Charge_ID);

	/** Get other_Charge_ID	  */
	public int getother_Charge_ID();

    /** Column name partialAdvAllocation */
    public static final String COLUMNNAME_partialAdvAllocation = "partialAdvAllocation";

	/** Set partialAdvAllocation	  */
	public void setpartialAdvAllocation (boolean partialAdvAllocation);

	/** Get partialAdvAllocation	  */
	public boolean ispartialAdvAllocation();

    /** Column name POCmnt */
    public static final String COLUMNNAME_POCmnt = "POCmnt";

	/** Set PO Comment	  */
	public void setPOCmnt (String POCmnt);

	/** Get PO Comment	  */
	public String getPOCmnt();

    /** Column name PRCmnt */
    public static final String COLUMNNAME_PRCmnt = "PRCmnt";

	/** Set PR Comment	  */
	public void setPRCmnt (String PRCmnt);

	/** Get PR Comment	  */
	public String getPRCmnt();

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

    /** Column name Processing */
    public static final String COLUMNNAME_Processing = "Processing";

	/** Set Process Now	  */
	public void setProcessing (boolean Processing);

	/** Get Process Now	  */
	public boolean isProcessing();

    /** Column name Purchase_Amt */
    public static final String COLUMNNAME_Purchase_Amt = "Purchase_Amt";

	/** Set Purchase_Amt	  */
	public void setPurchase_Amt (BigDecimal Purchase_Amt);

	/** Get Purchase_Amt	  */
	public BigDecimal getPurchase_Amt();

    /** Column name Purchase_Deduction */
    public static final String COLUMNNAME_Purchase_Deduction = "Purchase_Deduction";

	/** Set Purchase_Deduction	  */
	public void setPurchase_Deduction (String Purchase_Deduction);

	/** Get Purchase_Deduction	  */
	public String getPurchase_Deduction();

    /** Column name PurDedcmnt */
    public static final String COLUMNNAME_PurDedcmnt = "PurDedcmnt";

	/** Set Purchase Deduction Comment	  */
	public void setPurDedcmnt (String PurDedcmnt);

	/** Get Purchase Deduction Comment	  */
	public String getPurDedcmnt();

    /** Column name rcvByTreasury_Date */
    public static final String COLUMNNAME_rcvByTreasury_Date = "rcvByTreasury_Date";

	/** Set rcvByTreasury_Date	  */
	public void setrcvByTreasury_Date (Timestamp rcvByTreasury_Date);

	/** Get rcvByTreasury_Date	  */
	public Timestamp getrcvByTreasury_Date();

    /** Column name rcvByTreasury_ID */
    public static final String COLUMNNAME_rcvByTreasury_ID = "rcvByTreasury_ID";

	/** Set rcvByTreasury_ID	  */
	public void setrcvByTreasury_ID (int rcvByTreasury_ID);

	/** Get rcvByTreasury_ID	  */
	public int getrcvByTreasury_ID();

    /** Column name Rdy_Paymnt */
    public static final String COLUMNNAME_Rdy_Paymnt = "Rdy_Paymnt";

	/** Set Rdy_Paymnt	  */
	public void setRdy_Paymnt (boolean Rdy_Paymnt);

	/** Get Rdy_Paymnt	  */
	public boolean isRdy_Paymnt();

    /** Column name RejectComment */
    public static final String COLUMNNAME_RejectComment = "RejectComment";

	/** Set RejectComment	  */
	public void setRejectComment (String RejectComment);

	/** Get RejectComment	  */
	public String getRejectComment();

    /** Column name ReSubmit */
    public static final String COLUMNNAME_ReSubmit = "ReSubmit";

	/** Set ReSubmit	  */
	public void setReSubmit (boolean ReSubmit);

	/** Get ReSubmit	  */
	public boolean isReSubmit();

    /** Column name Rfqcmnt */
    public static final String COLUMNNAME_Rfqcmnt = "Rfqcmnt";

	/** Set RFQ Comment	  */
	public void setRfqcmnt (String Rfqcmnt);

	/** Get RFQ Comment	  */
	public String getRfqcmnt();

    /** Column name SCcmnt */
    public static final String COLUMNNAME_SCcmnt = "SCcmnt";

	/** Set Supplier Challan comment	  */
	public void setSCcmnt (String SCcmnt);

	/** Get Supplier Challan comment	  */
	public String getSCcmnt();

    /** Column name S_Challan */
    public static final String COLUMNNAME_S_Challan = "S_Challan";

	/** Set S_Challan	  */
	public void setS_Challan (String S_Challan);

	/** Get S_Challan	  */
	public String getS_Challan();

    /** Column name sDeductedTaxAmount */
    public static final String COLUMNNAME_sDeductedTaxAmount = "sDeductedTaxAmount";

	/** Set sDeductedTaxAmount	  */
	public void setsDeductedTaxAmount (BigDecimal sDeductedTaxAmount);

	/** Get sDeductedTaxAmount	  */
	public BigDecimal getsDeductedTaxAmount();

    /** Column name Submitted_By_ID */
    public static final String COLUMNNAME_Submitted_By_ID = "Submitted_By_ID";

	/** Set Submitted By	  */
	public void setSubmitted_By_ID (int Submitted_By_ID);

	/** Get Submitted By	  */
	public int getSubmitted_By_ID();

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

    /** Column name tax_Charge_ID */
    public static final String COLUMNNAME_tax_Charge_ID = "tax_Charge_ID";

	/** Set tax_Charge_ID	  */
	public void settax_Charge_ID (int tax_Charge_ID);

	/** Get tax_Charge_ID	  */
	public int gettax_Charge_ID();

    /** Column name TaxDedcmnt */
    public static final String COLUMNNAME_TaxDedcmnt = "TaxDedcmnt";

	/** Set Tax Deduction Comment	  */
	public void setTaxDedcmnt (String TaxDedcmnt);

	/** Get Tax Deduction Comment	  */
	public String getTaxDedcmnt();

    /** Column name Tax_Deduction */
    public static final String COLUMNNAME_supplier_challan = "supplier_challan";

	/** Set supplier_challan	  */
	public void setsupplier_challan (String supplier_challan);

	/** Get supplier_challan	  */
	public String getsupplier_challan();

    /** Column name T_Bill_Checking_ID */
    public static final String COLUMNNAME_T_Bill_Checking_ID = "T_Bill_Checking_ID";

	/** Set T_Bill_Checking	  */
	public void setT_Bill_Checking_ID (int T_Bill_Checking_ID);

	/** Get T_Bill_Checking	  */
	public int getT_Bill_Checking_ID();

    /** Column name TD_Payment */
    public static final String COLUMNNAME_TD_Payment = "TD_Payment";

	/** Set TD_Payment	  */
	public void setTD_Payment (String TD_Payment);

	/** Get TD_Payment	  */
	public String getTD_Payment();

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

    /** Column name vat_Charge_ID */
    public static final String COLUMNNAME_vat_Charge_ID = "vat_Charge_ID";

	/** Set vat_Charge_ID	  */
	public void setvat_Charge_ID (int vat_Charge_ID);

	/** Get vat_Charge_ID	  */
	public int getvat_Charge_ID();

    /** Column name VatDedCmnt */
    public static final String COLUMNNAME_VatDedCmnt = "VatDedCmnt";

	/** Set Vat Deduction Comment	  */
	public void setVatDedCmnt (String VatDedCmnt);

	/** Get Vat Deduction Comment	  */
	public String getVatDedCmnt();

    /** Column name Vat_Deduction */
    public static final String COLUMNNAME_Vat_Deduction = "Vat_Deduction";

	/** Set Vat_Deduction	  */
	public void setVat_Deduction (String Vat_Deduction);

	/** Get Vat_Deduction	  */
	public String getVat_Deduction();
	
	 /** Column name supplierQuery */
    public static final String COLUMNNAME_supplierQuery = "supplierQuery";

	/** Set supplierQuery Comment	  */
	public void setsupplierQuery (String supplierQuery);

	/** Get supplierQuery Comment	  */
	public String getsupplierQuery();
	
	   /** Column name supplierQueryCheck */
    public static final String COLUMNNAME_supplierQueryCheck = "supplierQueryCheck";

	/** Set supplierQueryCheck	  */
	public void setsupplierQueryCheck (boolean supplierQueryCheck);

	/** Get supplierQueryCheck	  */
	public boolean supplierQueryCheck();
	
    /** Column name supplierQueryCheckDate */
    public static final String COLUMNNAME_supplierQueryCheckDate = "supplierQueryCheckDate";

	/** Set supplierQueryCheckDate	  */
	public void setsupplierQueryCheckDate (Timestamp supplierQueryCheckDate);
	
	/** Get supplierQueryCheckDate	  */
	public Timestamp getsupplierQueryCheckDate();
	
	  /** Column name totalTaxAmt */
    public static final String COLUMNNAME_totalTaxAmt = "totalTaxAmt";

	/** Set totalTaxAmt.
	  * totalTaxAmt
	  */
	public void settotalTaxAmt (BigDecimal totalTaxAmt);

	/** Get totalTaxAmt.
	  * totalTaxAmt
	  */
	public BigDecimal gettotalTaxAmt();

	
	  /** Column name net_payable */
	public static final String COLUMNNAME_net_payable = "net_payable";

	/** Set net_payable.
	  * net_payable
	  */
	public void setnet_payable (BigDecimal net_payable);

	/** Get net_payable.
	  * net_payable
	  */
	public BigDecimal getnet_payable();
	
    /** Column name isDocAttached */
    public static final String COLUMNNAME_isDocAttached = "isDocAttached";

	/** Set isDocAttached	  */
	public void setisDocAttached (boolean isDocAttached);

	/** Get isDocAttached	  */
	public boolean isDocAttached();
	
	//============For Advance Payment ======================
	
	 /** Column name isAdvancePayment */
    public static final String COLUMNNAME_isAdvancePayment = "isAdvancePayment";

	/** Set isAdvancePayment	  */
	public void setisAdvancePayment (boolean isAdvancePayment);

	/** Get isAdvancePayment	  */
	public boolean isAdvancePayment();
	
 /** Column name advAmtPercentage */
	public static final String COLUMNNAME_advAmtPercentage = "advAmtPercentage";

	/** Set advAmtPercentage.
	  * advAmtPercentage
	  */
	public void setadvAmtPercentage (BigDecimal advAmtPercentage);

	/** Get advAmtPercentage.
	  * advAmtPercentage
	  */
	public BigDecimal getadvAmtPercentage();
	
	 /** Column name C_PaySchedule_ID */
    public static final String COLUMNNAME_C_PaySchedule_ID = "C_PaySchedule_ID";

	/** Set C_PaySchedule_ID.
	  * C_PaySchedule_ID
	  */
	public void setC_PaySchedule_ID (int C_PaySchedule_ID);

	/** Get C_PaySchedule_ID.
	  * C_PaySchedule_ID
	  */
	public int getC_PaySchedule_ID();
	
    /** Column name advAmtNo */
    public static final String COLUMNNAME_advAmtNo = "advAmtNo";

	/** Set advAmtNo	  */
	public void setadvAmtNo (int advAmtNo);

	/** Get advAmtNo	  */
	public int getadvAmtNo();
	
	 /** Column name SCcmnt */
    public static final String COLUMNNAME_billType = "billType";

	/** Set billType	  */
	public void setbillType (String billType);

	/** Get billType	  */
	public String getbillType();
	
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
	
	 /** Column name C_BankAccount_ID */
    public static final String COLUMNNAME_C_BankAccount_ID = "C_BankAccount_ID";

	/** Set C_BankAccount_ID.
	  * C_BankAccount_ID
	  */
	public void setC_BankAccount_ID (int C_BankAccount_ID);

	/** Get C_BankAccount_ID.
	  * C_BankAccount_ID
	  */
	public int getC_BankAccount_ID();
	
	 /** Column name treasuryAssignTo_ID */
    public static final String COLUMNNAME_treasuryAssignTo_ID = "treasuryAssignTo_ID";

	/** Set treasuryAssignTo_ID.
	  * treasuryAssignTo_ID
	  */
	public void settreasuryAssignTo_ID (int treasuryAssignTo_ID);

	/** Get treasuryAssignTo_ID.
	  * treasuryAssignTo_ID
	  */
	public int gettreasuryAssignTo_ID();
	
	  /** Column name billApprovedDate */
    public static final String COLUMNNAME_billApprovedDate = "billApprovedDate";

	/** Set E_Payment_date	  */
	public void setbillApprovedDate (Timestamp billApprovedDate);

	/** Get billApprovedDate  */
	public Timestamp getbillApprovedDate();
	
	//===============Added on 2019-10-06 by Shusmita===========
	 /** Column name isAlreadyPaid */
    public static final String COLUMNNAME_isAlreadyPaid = "isAlreadyPaid";

	/** Set isAlreadyPaid	  */
	public void setisAlreadyPaid (boolean isAlreadyPaid);

	/** Get isAlreadyPaid	  */
	public boolean isAlreadyPaid();
	
	 /** Column name SD_Charge_ID */
    public static final String COLUMNNAME_SD_Charge_ID = "SD_Charge_ID";

	/** Set SD_Charge_ID	  */
	public void setSD_Charge_ID (int SD_Charge_ID);

	/** Get SD_Charge_ID	  */
	public int getSD_Charge_ID();
	
	  /** Column name SD_Amount */
    public static final String COLUMNNAME_SD_Amount = "SD_Amount";

	/** Set SD_Amount	  */
	public void setSD_Amount (BigDecimal SD_Amount);

	/** Get SD_Amount	  */
	public BigDecimal getSD_Amount();
	
	//=========================Ayesha 13/06/2020
	

	//===============Added on 2020-02-20 by Shusmita===========
	
	  /** Column name rejectFrmTreasuryDate */
    public static final String COLUMNNAME_rejectFrmTreasuryDate = "rejectFrmTreasuryDate";

	/** Set rejectFrmTreasuryDate	  */
	public void setrejectFrmTreasuryDate (Timestamp rejectFrmTreasuryDate);

	/** Get rejectFrmTreasuryDate  */
	public Timestamp getrejectFrmTreasuryDate();
	
	 /** Column name treasuryAssignTo_ID */
    public static final String COLUMNNAME_rejectFrmTreasuryBy_ID = "rejectFrmTreasuryBy_ID";

	/** Set rejectFrmTreasuryBy_ID.
	  * rejectFrmTreasuryBy_ID
	  */
	public void setrejectFrmTreasuryBy_ID (int rejectFrmTreasuryBy_ID);

	/** Get rejectFrmTreasuryBy_ID.
	  * rejectFrmTreasuryBy_ID
	  */
	public int getrejectFrmTreasuryBy_ID();
	
	  /** Column name rejectFrmTreasury_comment */
    public static final String COLUMNNAME_rejectFrmTreasury_comment = "rejectFrmTreasury_comment";

	/** Set rejectFrmTreasury_comment	  */
	public void setrejectFrmTreasury_comment (String rejectFrmTreasury_comment);

	/** Get rejectFrmTreasury_comment  */
	public String getrejectFrmTreasury_comment();
	
	//=================================Added on 2020-03-25 by shusmita
	
	 /** Column name Bill_Payment_Type */
    public static final String COLUMNNAME_Bill_Payment_Type = "Bill_Payment_Type";

	/** Set Bill_Payment_Type.
	  */
	public void setBill_Payment_Type (String Bill_Payment_Type);

	/** Get Bill_Payment_Type.
	  */
	public String getBill_Payment_Type();
	
	//=======Added on 2020-03-27 by shusmita
	
    /** Column name T_Bill_InvFinancing_ID */
    public static final String COLUMNNAME_T_Bill_InvFinancing_ID = "T_Bill_InvFinancing_ID";

	/** Set T_Bill_InvFinancing	  */
	public void setT_Bill_InvFinancing_ID (int T_Bill_InvFinancing_ID);

	/** Get T_Bill_InvFinancing	  */
	public int getT_Bill_InvFinancing_ID();
	
	
	//==================================================Ayesha 13/06/2020
	
	//=======Added on 2020-07-23 by shusmita
	
    /** Column name T_MPF_Registration */
    public static final String COLUMNNAME_T_MPF_Registration_ID = "T_MPF_Registration_ID";

	/** Set T_MPF_Registration	  */
	public void setT_MPF_Registration_ID (int T_MPF_Registration_ID);

	/** Get T_MPF_Registration	  */
	public int getT_MPF_Registration_ID();
	

	//=============+Added by Shusmita on 2022-04-11
	
	 /** Column name SplitPaymentNo */
    public static final String COLUMNNAME_SplitPaymentNo = "SplitPaymentNo";

	/** Set SplitPaymentNo.
	  */
	public void setSplitPaymentNo (String SplitPaymentNo);

	/** Get SplitPaymentNo.
	  */
	public String getSplitPaymentNo();
	
	  /** Column name sDeductedVatAmount */
    public static final String COLUMNNAME_sDeductedVatAmount = "sDeductedVatAmount";

	/** Set sDeductedVatAmount	  */
	public void setsDeductedVatAmount (BigDecimal sDeductedVatAmount);

	/** Get sDeductedVatAmount	  */
	public BigDecimal getsDeductedVatAmount();
	
	  /** Column name totalVatAmt */
    public static final String COLUMNNAME_totalVatAmt = "totalVatAmt";

	/** Set totalVatAmt.
	  * totalVatAmt
	  */
	public void settotalVatAmt (BigDecimal totalVatAmt);

	/** Get totalVatAmt.
	  * totalVatAmt
	  */
	public BigDecimal gettotalVatAmt();
	
	 /** Column name mushak */
    public static final String COLUMNNAME_mushak = "mushak";

	/** Set Mushak 3.6	  */
	public void setmushak (String mushak);

	/** Get Mushak 3.6	  */
	public String getmushak();
	
	 /** Column name challanIssueDate */
    public static final String COLUMNNAME_challanIssueDate = "challanIssueDate";

	/** Set Challan Issue Date	  */
	public void setchallanIssueDate (Timestamp challanIssueDate);

	/** Get Challan Issue Date	  */
	public Timestamp getchallanIssueDate();
	
	//====Added on 2023-03-18 by Shusmita
	
	  /** Column name vatProd_ID */
    public static final String COLUMNNAME_vatProd_ID = "vatProd_ID";

	/** Set vatProd_ID	  */
	public void setvatProd_ID (int vatProd_ID);

	/** Get vatProd_ID	  */
	public int getvatProd_ID();
	
	  /** Column name taxProd_ID */
    public static final String COLUMNNAME_taxProd_ID = "taxProd_ID";

	/** Set taxProd_ID	  */
	public void settaxProd_ID (int taxProd_ID);

	/** Get taxProd_ID	  */
	public int gettaxProd_ID();
	
	  /** Column name otherProd_ID */
    public static final String COLUMNNAME_otherProd_ID = "otherProd_ID";

	/** Set otherProd_ID	  */
	public void setotherProd_ID (int otherProd_ID);

	/** Get otherProd_ID	  */
	public int getotherProd_ID();
	
	  /** Column name SDProd_ID */
    public static final String COLUMNNAME_SDProd_ID = "SDProd_ID";

	/** Set SDProd_ID	  */
	public void setSDProd_ID (int SDProd_ID);

	/** Get SDProd_ID	  */
	public int getSDProd_ID();

	//===Added by Shusmita on 2024-09-23 for advance payment charge
	
	  /** Column name advPay_Charge_ID */
    public static final String COLUMNNAME_advPay_Charge_ID = "advPay_Charge_ID";

	/** Set advPay_Charge_ID	  */
	public void setadvPay_Charge_ID (int advPay_Charge_ID);

	/** Get advPay_Charge_ID	  */
	public int getadvPay_Charge_ID();
	
	//==End on 2024-09-23

}
