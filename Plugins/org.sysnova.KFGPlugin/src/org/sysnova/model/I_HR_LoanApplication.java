/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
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
import org.compiere.util.KeyNamePair;
import org.compiere.model.*;

/** Generated Interface for HR_LoanApplication
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS
 */
public interface I_HR_LoanApplication 
{

    /** TableName=HR_LoanApplication */
    public static final String Table_Name = "HR_LoanApplication";

    /** AD_Table_ID=1000161 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AccountNo */
    public static final String COLUMNNAME_AccountNo = "AccountNo";

	/** Set Account No.
	  * Account Number
	  */
	public void setAccountNo (String AccountNo);

	/** Get Account No.
	  * Account Number
	  */
	public String getAccountNo();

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

    /** Column name ApproveAmount */
    public static final String COLUMNNAME_ApproveAmount = "ApproveAmount";

	/** Set ApproveAmount	  */
	public void setApproveAmount (BigDecimal ApproveAmount);

	/** Get ApproveAmount	  */
	public BigDecimal getApproveAmount();

    /** Column name ApproveAmtInWords */
    public static final String COLUMNNAME_ApproveAmtInWords = "ApproveAmtInWords";

	/** Set ApproveAmtInWords	  */
	public void setApproveAmtInWords (String ApproveAmtInWords);

	/** Get ApproveAmtInWords	  */
	public String getApproveAmtInWords();

    /** Column name Brance */
    public static final String COLUMNNAME_Brance = "Brance";

	/** Set Brance	  */
	public void setBrance (String Brance);

	/** Get Brance	  */
	public String getBrance();

    /** Column name C_Bank_ID */
    public static final String COLUMNNAME_C_Bank_ID = "C_Bank_ID";

	/** Set Bank.
	  * Bank
	  */
	public void setC_Bank_ID (int C_Bank_ID);

	/** Get Bank.
	  * Bank
	  */
	public int getC_Bank_ID();

	public I_C_Bank getC_Bank() throws RuntimeException;

    /** Column name C_BP_BankAccount_ID */
    public static final String COLUMNNAME_C_BP_BankAccount_ID = "C_BP_BankAccount_ID";

	/** Set Partner Bank Account.
	  * Bank Account of the Business Partner
	  */
	public void setC_BP_BankAccount_ID (int C_BP_BankAccount_ID);

	/** Get Partner Bank Account.
	  * Bank Account of the Business Partner
	  */
	public int getC_BP_BankAccount_ID();

	public I_C_BP_BankAccount getC_BP_BankAccount() throws RuntimeException;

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

    /** Column name DateStart */
    public static final String COLUMNNAME_DateStart = "DateStart";

	/** Set Date Start.
	  * Date Start for this Order
	  */
	public void setDateStart (Timestamp DateStart);

	/** Get Date Start.
	  * Date Start for this Order
	  */
	public Timestamp getDateStart();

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

    /** Column name EligibleAmt */
    public static final String COLUMNNAME_EligibleAmt = "EligibleAmt";

	/** Set EligibleAmt	  */
	public void setEligibleAmt (BigDecimal EligibleAmt);

	/** Get EligibleAmt	  */
	public BigDecimal getEligibleAmt();

    /** Column name GratuityAmt */
    public static final String COLUMNNAME_GratuityAmt = "GratuityAmt";

	/** Set GratuityAmt	  */
	public void setGratuityAmt (BigDecimal GratuityAmt);

	/** Get GratuityAmt	  */
	public BigDecimal getGratuityAmt();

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

    /** Column name HR_Department_ID */
    public static final String COLUMNNAME_HR_Department_ID = "HR_Department_ID";

	/** Set Payroll Department	  */
	public void setHR_Department_ID (int HR_Department_ID);

	/** Get Payroll Department	  */
	public int getHR_Department_ID();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

    /** Column name HR_Job_ID */
    public static final String COLUMNNAME_HR_Job_ID = "HR_Job_ID";

	/** Set Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID);

	/** Get Payroll Job	  */
	public int getHR_Job_ID();

    /** Column name HR_LoanApplication_ID */
    public static final String COLUMNNAME_HR_LoanApplication_ID = "HR_LoanApplication_ID";

	/** Set HR_LoanApplication	  */
	public void setHR_LoanApplication_ID (int HR_LoanApplication_ID);

	/** Get HR_LoanApplication	  */
	public int getHR_LoanApplication_ID();

    /** Column name HR_Period_ID */
    public static final String COLUMNNAME_HR_Period_ID = "HR_Period_ID";

	/** Set Payroll Period	  */
	public void setHR_Period_ID (int HR_Period_ID);

	/** Get Payroll Period	  */
	public int getHR_Period_ID();

    /** Column name InstallmentAmount */
    public static final String COLUMNNAME_InstallmentAmount = "InstallmentAmount";

	/** Set Installment Amount.
	  * Installment amount that should be paid for each month.
	  */
	public void setInstallmentAmount (BigDecimal InstallmentAmount);

	/** Get Installment Amount.
	  * Installment amount that should be paid for each month.
	  */
	public BigDecimal getInstallmentAmount();

    /** Column name InstallmentMonths */
    public static final String COLUMNNAME_InstallmentMonths = "InstallmentMonths";

	/** Set InstallmentMonths	  */
	public void setInstallmentMonths (BigDecimal InstallmentMonths);

	/** Get InstallmentMonths	  */
	public BigDecimal getInstallmentMonths();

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

    /** Column name LoanAmount */
    public static final String COLUMNNAME_LoanAmount = "LoanAmount";

	/** Set Loan Amount.
	  * Amount of loan taken.
	  */
	public void setLoanAmount (BigDecimal LoanAmount);

	/** Get Loan Amount.
	  * Amount of loan taken.
	  */
	public BigDecimal getLoanAmount();

    /** Column name LoanAmtInWords */
    public static final String COLUMNNAME_LoanAmtInWords = "LoanAmtInWords";

	/** Set LoanAmtInWords	  */
	public void setLoanAmtInWords (String LoanAmtInWords);

	/** Get LoanAmtInWords	  */
	public String getLoanAmtInWords();

    /** Column name LoanPolicy */
    public static final String COLUMNNAME_LoanPolicy = "LoanPolicy";

	/** Set With In Policy	  */
	public void setLoanPolicy (boolean LoanPolicy);

	/** Get With In Policy	  */
	public boolean isLoanPolicy();

    /** Column name LoanReason */
    public static final String COLUMNNAME_LoanReason = "LoanReason";

	/** Set LoanReason	  */
	public void setLoanReason (String LoanReason);

	/** Get LoanReason	  */
	public String getLoanReason();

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

    /** Column name PresentSalary */
    public static final String COLUMNNAME_PresentSalary = "PresentSalary";

	/** Set Present Salary	  */
	public void setPresentSalary (BigDecimal PresentSalary);

	/** Get Present Salary	  */
	public BigDecimal getPresentSalary();

    /** Column name PreviousLoan */
    public static final String COLUMNNAME_PreviousLoan = "PreviousLoan";

	/** Set PreviousLoan	  */
	public void setPreviousLoan (BigDecimal PreviousLoan);

	/** Get PreviousLoan	  */
	public BigDecimal getPreviousLoan();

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

    /** Column name ServiceDate */
    public static final String COLUMNNAME_ServiceDate = "ServiceDate";

	/** Set Service date.
	  * Date service was provided
	  */
	public void setServiceDate (Timestamp ServiceDate);

	/** Get Service date.
	  * Date service was provided
	  */
	public Timestamp getServiceDate();

    /** Column name ServiceLength */
    public static final String COLUMNNAME_ServiceLength = "ServiceLength";

	/** Set ServiceLength	  */
	public void setServiceLength (String ServiceLength);

	/** Get ServiceLength	  */
	public String getServiceLength();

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

    /** Column name WorkLocation */
    public static final String COLUMNNAME_WorkLocation = "WorkLocation";

	/** Set WorkLocation	  */
	public void setWorkLocation (String WorkLocation);

	/** Get WorkLocation	  */
	public String getWorkLocation();
}
