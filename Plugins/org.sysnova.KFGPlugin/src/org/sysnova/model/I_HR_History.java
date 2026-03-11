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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for HR_History
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_HR_History 
{

    /** TableName=HR_History */
    public static final String Table_Name = "HR_History";

    /** AD_Table_ID=1000015 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AccountSign */
    public static final String COLUMNNAME_AccountSign = "AccountSign";

	/** Set Account Sign.
	  * Indicates the Natural Sign of the Account as a Debit or Credit
	  */
	public void setAccountSign (String AccountSign);

	/** Get Account Sign.
	  * Indicates the Natural Sign of the Account as a Debit or Credit
	  */
	public String getAccountSign();

    /** Column name AdjustmentAmountPaid */
    public static final String COLUMNNAME_AdjustmentAmountPaid = "AdjustmentAmountPaid";

	/** Set Adjustment Amount Paid.
	  * Amount paid to adjust the loan (exclusive of normal installment amount).
	  */
	public void setAdjustmentAmountPaid (BigDecimal AdjustmentAmountPaid);

	/** Get Adjustment Amount Paid.
	  * Amount paid to adjust the loan (exclusive of normal installment amount).
	  */
	public BigDecimal getAdjustmentAmountPaid();

    /** Column name AdjustmentPaymentCount */
    public static final String COLUMNNAME_AdjustmentPaymentCount = "AdjustmentPaymentCount";

	/** Set Adjustment Payment Count.
	  * How many times the adjustment amount is paid (excluding normal installment).
	  */
	public void setAdjustmentPaymentCount (BigDecimal AdjustmentPaymentCount);

	/** Get Adjustment Payment Count.
	  * How many times the adjustment amount is paid (excluding normal installment).
	  */
	public BigDecimal getAdjustmentPaymentCount();

    /** Column name AD_OrgFrom_ID */
    public static final String COLUMNNAME_AD_OrgFrom_ID = "AD_OrgFrom_ID";

	/** Set AD_OrgFrom_ID.
	  * AD_OrgFrom_ID
	  */
	public void setAD_OrgFrom_ID (int AD_OrgFrom_ID);

	/** Get AD_OrgFrom_ID.
	  * AD_OrgFrom_ID
	  */
	public int getAD_OrgFrom_ID();

    /** Column name AD_TransferToOrg_ID */
    public static final String COLUMNNAME_AD_TransferToOrg_ID = "AD_TransferToOrg_ID";

	/** Set Transfer To	  */
	public void setAD_TransferToOrg_ID (int AD_TransferToOrg_ID);

	/** Get Transfer To	  */
	public int getAD_TransferToOrg_ID();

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

    /** Column name HR_Attribute_ID */
    public static final String COLUMNNAME_HR_Attribute_ID = "HR_Attribute_ID";

	/** Set Payroll Employee Attribute	  */
	public void setHR_Attribute_ID (int HR_Attribute_ID);

	/** Get Payroll Employee Attribute	  */
	public int getHR_Attribute_ID();

	public org.eevolution.model.I_HR_Attribute getHR_Attribute() throws Exception;

    /** Column name HR_DepartmentFrom_ID */
    public static final String COLUMNNAME_HR_DepartmentFrom_ID = "HR_DepartmentFrom_ID";

	/** Set HR_DepartmentFrom_ID.
	  * HR_DepartmentFrom_ID
	  */
	public void setHR_DepartmentFrom_ID (int HR_DepartmentFrom_ID);

	/** Get HR_DepartmentFrom_ID.
	  * HR_DepartmentFrom_ID
	  */
	public int getHR_DepartmentFrom_ID();

    /** Column name HR_Department_ID */
    public static final String COLUMNNAME_HR_Department_ID = "HR_Department_ID";

	/** Set Payroll Department	  */
	public void setHR_Department_ID (int HR_Department_ID);

	/** Get Payroll Department	  */
	public int getHR_Department_ID();

	public org.eevolution.model.I_HR_Department getHR_Department() throws Exception;

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception;

    /** Column name HR_History_ID */
    public static final String COLUMNNAME_HR_History_ID = "HR_History_ID";

	/** Set Payroll History	  */
	public void setHR_History_ID (int HR_History_ID);

	/** Get Payroll History	  */
	public int getHR_History_ID();

    /** Column name HR_JobFrom_ID */
    public static final String COLUMNNAME_HR_JobFrom_ID = "HR_JobFrom_ID";

	/** Set HR_JobFrom_ID.
	  * HR_JobFrom_ID
	  */
	public void setHR_JobFrom_ID (int HR_JobFrom_ID);

	/** Get HR_JobFrom_ID.
	  * HR_JobFrom_ID
	  */
	public int getHR_JobFrom_ID();

    /** Column name HR_Job_ID */
    public static final String COLUMNNAME_HR_Job_ID = "HR_Job_ID";

	/** Set Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID);

	/** Get Payroll Job	  */
	public int getHR_Job_ID();

	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception;

    /** Column name HR_List_ID */
    public static final String COLUMNNAME_HR_List_ID = "HR_List_ID";

	/** Set Payroll List	  */
	public void setHR_List_ID (int HR_List_ID);

	/** Get Payroll List	  */
	public int getHR_List_ID();

    /** Column name HR_Promotion_Type */
    public static final String COLUMNNAME_HR_Promotion_Type = "HR_Promotion_Type";

	/** Set HR_Promotion_Type	  */
	public void setHR_Promotion_Type (String HR_Promotion_Type);

	/** Get HR_Promotion_Type	  */
	public String getHR_Promotion_Type();

    /** Column name IncrementAmount */
    public static final String COLUMNNAME_IncrementAmount = "IncrementAmount";

	/** Set Increment Amount	  */
	public void setIncrementAmount (BigDecimal IncrementAmount);

	/** Get Increment Amount	  */
	public BigDecimal getIncrementAmount();

    /** Column name IncrementPercentage */
    public static final String COLUMNNAME_IncrementPercentage = "IncrementPercentage";

	/** Set Increment Percentage (Basic)	  */
	public void setIncrementPercentage (BigDecimal IncrementPercentage);

	/** Get Increment Percentage (Basic)	  */
	public BigDecimal getIncrementPercentage();

    /** Column name IncrementType */
    public static final String COLUMNNAME_IncrementType = "IncrementType";

	/** Set Increment Type	  */
	public void setIncrementType (String IncrementType);

	/** Get Increment Type	  */
	public String getIncrementType();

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

    /** Column name InstallmentPaid */
    public static final String COLUMNNAME_InstallmentPaid = "InstallmentPaid";

	/** Set Installment Paid.
	  * Number of installment paid.
	  */
	public void setInstallmentPaid (BigDecimal InstallmentPaid);

	/** Get Installment Paid.
	  * Number of installment paid.
	  */
	public BigDecimal getInstallmentPaid();

    /** Column name LeaveTaken */
    public static final String COLUMNNAME_LeaveTaken = "LeaveTaken";

	/** Set Leave Taken.
	  * Number of days leave taken so far in this period.
	  */
	public void setLeaveTaken (BigDecimal LeaveTaken);

	/** Get Leave Taken.
	  * Number of days leave taken so far in this period.
	  */
	public BigDecimal getLeaveTaken();

    /** Column name LeaveType */
    public static final String COLUMNNAME_LeaveType = "LeaveType";

	/** Set Leave Type	  */
	public void setLeaveType (String LeaveType);

	/** Get Leave Type	  */
	public String getLeaveType();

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

    /** Column name LoanStatus */
    public static final String COLUMNNAME_LoanStatus = "LoanStatus";

	/** Set Loan Status.
	  * The status of the loan.
	  */
	public void setLoanStatus (String LoanStatus);

	/** Get Loan Status.
	  * The status of the loan.
	  */
	public String getLoanStatus();

    /** Column name LoanType */
    public static final String COLUMNNAME_LoanType = "LoanType";

	/** Set Loan Type	  */
	public void setLoanType (String LoanType);

	/** Get Loan Type	  */
	public String getLoanType();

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

    /** Column name Qty */
    public static final String COLUMNNAME_Qty = "Qty";

	/** Set Quantity.
	  * Quantity
	  */
	public void setQty (BigDecimal Qty);

	/** Get Quantity.
	  * Quantity
	  */
	public BigDecimal getQty();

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

    /** Column name Status */
    public static final String COLUMNNAME_Status = "Status";

	/** Set Status.
	  * Status of the currently running check
	  */
	public void setStatus (String Status);

	/** Get Status.
	  * Status of the currently running check
	  */
	public String getStatus();

    /** Column name TextMsg */
    public static final String COLUMNNAME_TextMsg = "TextMsg";

	/** Set Text Message.
	  * Text Message
	  */
	public void setTextMsg (String TextMsg);

	/** Get Text Message.
	  * Text Message
	  */
	public String getTextMsg();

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
	
	  /** Column name LastAdjustedAmt */
    public static final String COLUMNNAME_LastAdjustedAmt = "LastAdjustedAmt";

	/** Set LastAdjustedAmt.
	  * LastAdjustedAmt
	  */
	public void setLastAdjustedAmt (BigDecimal LastAdjustedAmt);

	/** Get LastAdjustedAmt.
	  */
	public BigDecimal getLastAdjustedAmt();
	
	  /** Column name loan finishDate */
	/// Shyamal added on 19-12-2020
    public static final String COLUMNNAME_DateFinish = "DateFinish";

	/** Set Finish.
	  * Date Finish was provided
	  */
	public void setDateFinish (Timestamp DateFinish);

	/** Get Finish date.
	  * Date Finish was provided
	  */
	public Timestamp getDateFinish();

//added by shyamal on 10-01-22
    /** Column name ManType */
    public static final String COLUMNNAME_ManType = "ManType";

	/** Set IManType	  */
	public void setManType (String ManType);

	/** Get ManType	  */
	public String getManType();
	
    /** Column name ManType2 */
    public static final String COLUMNNAME_ManType2 = "ManType2";

	/** Set IManType2	  */
	public void setManType2 (String ManType2);

	/** Get ManType2	  */
	public String getManType2();
	
	  /** Column name HR_Employee_FunctionLine_ID */
    public static final String COLUMNNAME_HR_Employee_FunctionLine_ID = "HR_Employee_FunctionLine_ID";

	/** Set HR_Employee_FunctionLine_ID.
	  * HR_Employee_FunctionLine_ID
	  */
	public void setHR_Employee_FunctionLine_ID (int HR_Employee_FunctionLine_ID);

	/** Get HR_Employee_FunctionLine_ID.
	  * HR_Employee_FunctionLine_ID
	  */
	public int getHR_Employee_FunctionLine_ID();
	
	  /** Column name HR_Employee_FunctionLineTo_ID */
    public static final String COLUMNNAME_HR_Employee_FunctionLineTo_ID = "HR_Employee_FunctionLineTo_ID";

	/** Set HR_Employee_FunctionLineTo_ID.
	  * HR_Employee_FunctionLineTo_ID
	  */
	public void setHR_Employee_FunctionLineTo_ID (int HR_Employee_FunctionLineTo_ID);

	/** Get HR_Employee_FunctionLineTo_ID.
	  * HR_Employee_FunctionLineTo_ID
	  */
	public int getHR_Employee_FunctionLineTo_ID();

}
