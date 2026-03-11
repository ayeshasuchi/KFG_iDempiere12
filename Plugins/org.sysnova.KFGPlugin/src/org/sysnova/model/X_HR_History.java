/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for HR_History
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_HR_History extends PO implements I_HR_History, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_HR_History (Properties ctx, int HR_History_ID, String trxName)
    {
      super (ctx, HR_History_ID, trxName);
      /** if (HR_History_ID == 0)
        {
			setHR_History_ID (0);
			setServiceDate (new Timestamp(System.currentTimeMillis()));
        } */
    }

    /** Load Constructor */
    public X_HR_History (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org 
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuffer sb = new StringBuffer ("X_HR_History[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** AccountSign AD_Reference_ID=118 */
	public static final int ACCOUNTSIGN_AD_Reference_ID=118;
	/** Natural = N */
	public static final String ACCOUNTSIGN_Natural = "N";
	/** Debit = D */
	public static final String ACCOUNTSIGN_Debit = "D";
	/** Credit = C */
	public static final String ACCOUNTSIGN_Credit = "C";
	/** Set Account Sign.
		@param AccountSign 
		Indicates the Natural Sign of the Account as a Debit or Credit
	  */
	public void setAccountSign (String AccountSign)
	{

		if (AccountSign == null || AccountSign.equals("N") || AccountSign.equals("D") || AccountSign.equals("C")); else throw new IllegalArgumentException ("AccountSign Invalid value - " + AccountSign + " - Reference_ID=118 - N - D - C");
		if (AccountSign != null && AccountSign.length() > 1)
		{
			log.warning("Length > 1 - truncated");
			AccountSign = AccountSign.substring(0, 1);
		}
		set_Value (COLUMNNAME_AccountSign, AccountSign);
	}

	/** Get Account Sign.
		@return Indicates the Natural Sign of the Account as a Debit or Credit
	  */
	public String getAccountSign () 
	{
		return (String)get_Value(COLUMNNAME_AccountSign);
	}

	/** Set Adjustment Amount Paid.
		@param AdjustmentAmountPaid 
		Amount paid to adjust the loan (exclusive of normal installment amount).
	  */
	public void setAdjustmentAmountPaid (BigDecimal AdjustmentAmountPaid)
	{
		set_Value (COLUMNNAME_AdjustmentAmountPaid, AdjustmentAmountPaid);
	}

	/** Get Adjustment Amount Paid.
		@return Amount paid to adjust the loan (exclusive of normal installment amount).
	  */
	public BigDecimal getAdjustmentAmountPaid () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdjustmentAmountPaid);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Adjustment Payment Count.
		@param AdjustmentPaymentCount 
		How many times the adjustment amount is paid (excluding normal installment).
	  */
	public void setAdjustmentPaymentCount (BigDecimal AdjustmentPaymentCount)
	{
		set_Value (COLUMNNAME_AdjustmentPaymentCount, AdjustmentPaymentCount);
	}

	/** Get Adjustment Payment Count.
		@return How many times the adjustment amount is paid (excluding normal installment).
	  */
	public BigDecimal getAdjustmentPaymentCount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdjustmentPaymentCount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set AD_OrgFrom_ID.
		@param AD_OrgFrom_ID 
		AD_OrgFrom_ID
	  */
	public void setAD_OrgFrom_ID (int AD_OrgFrom_ID)
	{
		if (AD_OrgFrom_ID < 1) 
			set_Value (COLUMNNAME_AD_OrgFrom_ID, null);
		else 
			set_Value (COLUMNNAME_AD_OrgFrom_ID, Integer.valueOf(AD_OrgFrom_ID));
	}

	/** Get AD_OrgFrom_ID.
		@return AD_OrgFrom_ID
	  */
	public int getAD_OrgFrom_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_OrgFrom_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** AD_TransferToOrg_ID AD_Reference_ID=322 */
	public static final int AD_TRANSFERTOORG_ID_AD_Reference_ID=322;
	/** Set Transfer To.
		@param AD_TransferToOrg_ID Transfer To	  */
	public void setAD_TransferToOrg_ID (int AD_TransferToOrg_ID)
	{
		if (AD_TransferToOrg_ID < 1) 
			set_Value (COLUMNNAME_AD_TransferToOrg_ID, null);
		else 
			set_Value (COLUMNNAME_AD_TransferToOrg_ID, Integer.valueOf(AD_TransferToOrg_ID));
	}

	/** Get Transfer To.
		@return Transfer To	  */
	public int getAD_TransferToOrg_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_TransferToOrg_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Amount.
		@param Amount 
		Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{

		if (Description != null && Description.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			Description = Description.substring(0, 255);
		}
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	public org.eevolution.model.I_HR_Attribute getHR_Attribute() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Attribute.Table_Name);
        org.eevolution.model.I_HR_Attribute result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Attribute)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Attribute_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Employee Attribute.
		@param HR_Attribute_ID Payroll Employee Attribute	  */
	public void setHR_Attribute_ID (int HR_Attribute_ID)
	{
		if (HR_Attribute_ID < 1) 
			set_Value (COLUMNNAME_HR_Attribute_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Attribute_ID, Integer.valueOf(HR_Attribute_ID));
	}

	/** Get Payroll Employee Attribute.
		@return Payroll Employee Attribute	  */
	public int getHR_Attribute_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Attribute_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HR_DepartmentFrom_ID.
		@param HR_DepartmentFrom_ID 
		HR_DepartmentFrom_ID
	  */
	public void setHR_DepartmentFrom_ID (int HR_DepartmentFrom_ID)
	{
		if (HR_DepartmentFrom_ID < 1) 
			set_Value (COLUMNNAME_HR_DepartmentFrom_ID, null);
		else 
			set_Value (COLUMNNAME_HR_DepartmentFrom_ID, Integer.valueOf(HR_DepartmentFrom_ID));
	}

	/** Get HR_DepartmentFrom_ID.
		@return HR_DepartmentFrom_ID
	  */
	public int getHR_DepartmentFrom_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_DepartmentFrom_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Department getHR_Department() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Department.Table_Name);
        org.eevolution.model.I_HR_Department result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Department)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Department_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Department.
		@param HR_Department_ID Payroll Department	  */
	public void setHR_Department_ID (int HR_Department_ID)
	{
		if (HR_Department_ID < 1) 
			set_Value (COLUMNNAME_HR_Department_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Department_ID, Integer.valueOf(HR_Department_ID));
	}

	/** Get Payroll Department.
		@return Payroll Department	  */
	public int getHR_Department_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Department_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Employee.Table_Name);
        org.eevolution.model.I_HR_Employee result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Employee)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Employee_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Employee.
		@param HR_Employee_ID Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}

	/** Get Payroll Employee.
		@return Payroll Employee	  */
	public int getHR_Employee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Payroll History.
		@param HR_History_ID Payroll History	  */
	public void setHR_History_ID (int HR_History_ID)
	{
		if (HR_History_ID < 1)
			 throw new IllegalArgumentException ("HR_History_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_HR_History_ID, Integer.valueOf(HR_History_ID));
	}

	/** Get Payroll History.
		@return Payroll History	  */
	public int getHR_History_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_History_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HR_JobFrom_ID.
		@param HR_JobFrom_ID 
		HR_JobFrom_ID
	  */
	public void setHR_JobFrom_ID (int HR_JobFrom_ID)
	{
		if (HR_JobFrom_ID < 1) 
			set_Value (COLUMNNAME_HR_JobFrom_ID, null);
		else 
			set_Value (COLUMNNAME_HR_JobFrom_ID, Integer.valueOf(HR_JobFrom_ID));
	}

	/** Get HR_JobFrom_ID.
		@return HR_JobFrom_ID
	  */
	public int getHR_JobFrom_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_JobFrom_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Job.Table_Name);
        org.eevolution.model.I_HR_Job result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Job)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Job_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Job.
		@param HR_Job_ID Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID)
	{
		if (HR_Job_ID < 1) 
			set_Value (COLUMNNAME_HR_Job_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Job_ID, Integer.valueOf(HR_Job_ID));
	}

	/** Get Payroll Job.
		@return Payroll Job	  */
	public int getHR_Job_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Job_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Payroll List.
		@param HR_List_ID Payroll List	  */
	public void setHR_List_ID (int HR_List_ID)
	{
		if (HR_List_ID < 1) 
			set_Value (COLUMNNAME_HR_List_ID, null);
		else 
			set_Value (COLUMNNAME_HR_List_ID, Integer.valueOf(HR_List_ID));
	}

	/** Get Payroll List.
		@return Payroll List	  */
	public int getHR_List_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_List_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** HR_Promotion_Type AD_Reference_ID=1000010 */
	public static final int HR_PROMOTION_TYPE_AD_Reference_ID=1000010;
	/** Promotion Only = PO */
	public static final String HR_PROMOTION_TYPE_PromotionOnly = "PO";
	/** Promotion With New Salary = PS */
	public static final String HR_PROMOTION_TYPE_PromotionWithNewSalary = "PS";
	/** Set HR_Promotion_Type.
		@param HR_Promotion_Type HR_Promotion_Type	  */
	public void setHR_Promotion_Type (String HR_Promotion_Type)
	{

		if (HR_Promotion_Type == null || HR_Promotion_Type.equals("PO") || HR_Promotion_Type.equals("PS")); else throw new IllegalArgumentException ("HR_Promotion_Type Invalid value - " + HR_Promotion_Type + " - Reference_ID=1000010 - PO - PS");
		if (HR_Promotion_Type != null && HR_Promotion_Type.length() > 2)
		{
			log.warning("Length > 2 - truncated");
			HR_Promotion_Type = HR_Promotion_Type.substring(0, 2);
		}
		set_Value (COLUMNNAME_HR_Promotion_Type, HR_Promotion_Type);
	}

	/** Get HR_Promotion_Type.
		@return HR_Promotion_Type	  */
	public String getHR_Promotion_Type () 
	{
		return (String)get_Value(COLUMNNAME_HR_Promotion_Type);
	}

	/** Set Increment Amount.
		@param IncrementAmount Increment Amount	  */
	public void setIncrementAmount (BigDecimal IncrementAmount)
	{
		set_Value (COLUMNNAME_IncrementAmount, IncrementAmount);
	}

	/** Get Increment Amount.
		@return Increment Amount	  */
	public BigDecimal getIncrementAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_IncrementAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Increment Percentage (Basic).
		@param IncrementPercentage Increment Percentage (Basic)	  */
	public void setIncrementPercentage (BigDecimal IncrementPercentage)
	{
		set_Value (COLUMNNAME_IncrementPercentage, IncrementPercentage);
	}

	/** Get Increment Percentage (Basic).
		@return Increment Percentage (Basic)	  */
	public BigDecimal getIncrementPercentage () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_IncrementPercentage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** IncrementType AD_Reference_ID=1000024 */
	public static final int INCREMENTTYPE_AD_Reference_ID=1000024;
	/** Increment Percentage (Basic) = IPB */
	public static final String INCREMENTTYPE_IncrementPercentageBasic = "IPB";
	/** Increment Amount = AMT */
	public static final String INCREMENTTYPE_IncrementAmount = "AMT";
	/** Set Increment Type.
		@param IncrementType Increment Type	  */
	public void setIncrementType (String IncrementType)
	{

		if (IncrementType == null || IncrementType.equals("IPB") || IncrementType.equals("AMT")); else throw new IllegalArgumentException ("IncrementType Invalid value - " + IncrementType + " - Reference_ID=1000024 - IPB - AMT");
		if (IncrementType != null && IncrementType.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			IncrementType = IncrementType.substring(0, 3);
		}
		set_Value (COLUMNNAME_IncrementType, IncrementType);
	}

	/** Get Increment Type.
		@return Increment Type	  */
	public String getIncrementType () 
	{
		return (String)get_Value(COLUMNNAME_IncrementType);
	}

	/** Set Installment Amount.
		@param InstallmentAmount 
		Installment amount that should be paid for each month.
	  */
	public void setInstallmentAmount (BigDecimal InstallmentAmount)
	{
		set_Value (COLUMNNAME_InstallmentAmount, InstallmentAmount);
	}

	/** Get Installment Amount.
		@return Installment amount that should be paid for each month.
	  */
	public BigDecimal getInstallmentAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_InstallmentAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Installment Paid.
		@param InstallmentPaid 
		Number of installment paid.
	  */
	public void setInstallmentPaid (BigDecimal InstallmentPaid)
	{
		set_Value (COLUMNNAME_InstallmentPaid, InstallmentPaid);
	}

	/** Get Installment Paid.
		@return Number of installment paid.
	  */
	public BigDecimal getInstallmentPaid () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_InstallmentPaid);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Leave Taken.
		@param LeaveTaken 
		Number of days leave taken so far in this period.
	  */
	public void setLeaveTaken (BigDecimal LeaveTaken)
	{
		set_Value (COLUMNNAME_LeaveTaken, LeaveTaken);
	}

	/** Get Leave Taken.
		@return Number of days leave taken so far in this period.
	  */
	public BigDecimal getLeaveTaken () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LeaveTaken);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** LeaveType AD_Reference_ID=1000023 */
	public static final int LEAVETYPE_AD_Reference_ID=1000023;
	/** Annual Leave = ALV */
	public static final String LEAVETYPE_AnnualLeave = "ALV";
	/** Medical Leave = MLV */
	public static final String LEAVETYPE_MedicalLeave = "MLV";
	/** Casual Leave = CLV */
	public static final String LEAVETYPE_CasualLeave = "CLV";
	/** Other Leave (Paid) = OLP */
	public static final String LEAVETYPE_OtherLeavePaid = "OLP";
	/** Other Leave (Unpaid) = OLU */
	public static final String LEAVETYPE_OtherLeaveUnpaid = "OLU";
	//added by shyamal MAL tye on 05-06-14
	public static final String LEAVETYPE_MaternityLeave = "MAL";

	public static final String LEAVETYPE_CasualLateLeave = "CLL";
	public static final String LEAVETYPE_AnnualLateLeave = "ALL";
	public static final String LEAVETYPE_UnpaidLateLeave = "ULL";

	/** Set Leave Type.
		@param LeaveType Leave Type	  */
	public void setLeaveType (String LeaveType)
	{

		if (LeaveType == null || LeaveType.equals("ALV") || LeaveType.equals("MLV") || LeaveType.equals("CLV") || LeaveType.equals("OLP") || LeaveType.equals("OLU") || LeaveType.equals("MAL") || LeaveType.equals("CLL") || LeaveType.equals("ALL") || LeaveType.equals("ULL")); else throw new IllegalArgumentException ("LeaveType Invalid value - " + LeaveType + " - Reference_ID=1000023 - ALV - MLV - CLV - OLP - OLU");
		
		if (LeaveType != null && LeaveType.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			LeaveType = LeaveType.substring(0, 3);
		}
		set_Value (COLUMNNAME_LeaveType, LeaveType);
	}

	/** Get Leave Type.
		@return Leave Type	  */
	public String getLeaveType () 
	{
		return (String)get_Value(COLUMNNAME_LeaveType);
	}

	/** Set Loan Amount.
		@param LoanAmount 
		Amount of loan taken.
	  */
	public void setLoanAmount (BigDecimal LoanAmount)
	{
		set_Value (COLUMNNAME_LoanAmount, LoanAmount);
	}

	/** Get Loan Amount.
		@return Amount of loan taken.
	  */
	public BigDecimal getLoanAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LoanAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** LoanStatus AD_Reference_ID=1000026 */
	public static final int LOANSTATUS_AD_Reference_ID=1000026;
	/** Completed = CO */
	public static final String LOANSTATUS_Completed = "CO";
	/** Drafted = DR */
	public static final String LOANSTATUS_Drafted = "DR";
	/** Invalid = IN */
	public static final String LOANSTATUS_Invalid = "IN";
	/** In Progress = IP */
	public static final String LOANSTATUS_InProgress = "IP";
	/** Set Loan Status.
		@param LoanStatus 
		The status of the loan.
	  */
	public void setLoanStatus (String LoanStatus)
	{

		if (LoanStatus == null || LoanStatus.equals("CO") || LoanStatus.equals("DR") || LoanStatus.equals("IN") || LoanStatus.equals("IP")); else throw new IllegalArgumentException ("LoanStatus Invalid value - " + LoanStatus + " - Reference_ID=1000026 - CO - DR - IN - IP");
		if (LoanStatus != null && LoanStatus.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			LoanStatus = LoanStatus.substring(0, 3);
		}
		set_Value (COLUMNNAME_LoanStatus, LoanStatus);
	}

	/** Get Loan Status.
		@return The status of the loan.
	  */
	public String getLoanStatus () 
	{
		return (String)get_Value(COLUMNNAME_LoanStatus);
	}

	/** LoanType AD_Reference_ID=1000025 */
	public static final int LOANTYPE_AD_Reference_ID=1000025;
	/** Loan Against Salary = LAS */
	public static final String LOANTYPE_LoanAgainstSalary = "LAS";
	/** Loan For Installment = LFI */
	public static final String LOANTYPE_LoanForInstallment = "LFI";
	/** Set Loan Type.
		@param LoanType Loan Type	  */
	public void setLoanType (String LoanType)
	{

		if (LoanType == null || LoanType.equals("LAS") || LoanType.equals("LFI")); else throw new IllegalArgumentException ("LoanType Invalid value - " + LoanType + " - Reference_ID=1000025 - LAS - LFI");
		if (LoanType != null && LoanType.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			LoanType = LoanType.substring(0, 3);
		}
		set_Value (COLUMNNAME_LoanType, LoanType);
	}

	/** Get Loan Type.
		@return Loan Type	  */
	public String getLoanType () 
	{
		return (String)get_Value(COLUMNNAME_LoanType);
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{

		if (Name != null && Name.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			Name = Name.substring(0, 60);
		}
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

	/** Set Present Salary.
		@param PresentSalary Present Salary	  */
	public void setPresentSalary (BigDecimal PresentSalary)
	{
		set_Value (COLUMNNAME_PresentSalary, PresentSalary);
	}

	/** Get Present Salary.
		@return Present Salary	  */
	public BigDecimal getPresentSalary () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PresentSalary);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Processed.
		@param Processed 
		The document has been processed
	  */
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed () 
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Process Now.
		@param Processing Process Now	  */
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Process Now.
		@return Process Now	  */
	public boolean isProcessing () 
	{
		Object oo = get_Value(COLUMNNAME_Processing);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Quantity.
		@param Qty 
		Quantity
	  */
	public void setQty (BigDecimal Qty)
	{
		set_Value (COLUMNNAME_Qty, Qty);
	}

	/** Get Quantity.
		@return Quantity
	  */
	public BigDecimal getQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Service date.
		@param ServiceDate 
		Date service was provided
	  */
	public void setServiceDate (Timestamp ServiceDate)
	{
		if (ServiceDate == null)
			throw new IllegalArgumentException ("ServiceDate is mandatory.");
		set_Value (COLUMNNAME_ServiceDate, ServiceDate);
	}

	/** Get Service date.
		@return Date service was provided
	  */
	public Timestamp getServiceDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ServiceDate);
	}

	/** Status AD_Reference_ID=1000005 */
	public static final int STATUS_AD_Reference_ID=1000005;
	/** Probation = IP */
	public static final String STATUS_Probation = "IP";
	/** Permanent = PT */
	public static final String STATUS_Permanent = "PT";
	/** Temporary = TR */
	public static final String STATUS_Temporary = "TR";
	/** Suspended = SP */
	public static final String STATUS_Suspended = "SP";
	/** Terminated = TM */
	public static final String STATUS_Terminated = "TM";
	/** Consultant = CT */
	public static final String STATUS_Consultant = "CT";
	/** Trainee = TN */
	public static final String STATUS_Trainee = "TN";
	/** Resigned = RN */
	public static final String STATUS_Resigned = "RN";
	/** Dismissed = DM */
	public static final String STATUS_Dismissed = "DM";
	/** Discharge = DC */
	public static final String STATUS_Discharge = "DC";
	/** Death = DH */
	public static final String STATUS_Death = "DH";
	/** Retrenchment = RE */
	public static final String STATUS_Retrenchment = "RE";
	/** Removal = RM */
	public static final String STATUS_Removal = "RM";
	/** Retirement = RT */
	public static final String STATUS_Retirement = "RT";

	/** Set Status.
		@param Status 
		Status of the currently running check
	  */
	public void setStatus (String Status)
	{

		if (Status == null || Status.equals("IP") || Status.equals("PT") || Status.equals("TR") || Status.equals("SP") || Status.equals("TM") || Status.equals("CT") || Status.equals("TN") || Status.equals("RN") || Status.equals("DM") || Status.equals("DC") || Status.equals("DH") || Status.equals("RE") || Status.equals("RM") || Status.equals("RT")); else throw new IllegalArgumentException ("Status Invalid value - " + Status + " - Reference_ID=1000005 - IP - PT - TR - SP - TM - CT - TN - RN - DM - DC - DH - RE - RM - RT");
		if (Status != null && Status.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			Status = Status.substring(0, 3);
		}
		set_Value (COLUMNNAME_Status, Status);
	}

	/** Get Status.
		@return Status of the currently running check
	  */
	public String getStatus () 
	{
		return (String)get_Value(COLUMNNAME_Status);
	}

	/** Set Text Message.
		@param TextMsg 
		Text Message
	  */
	public void setTextMsg (String TextMsg)
	{

		if (TextMsg != null && TextMsg.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			TextMsg = TextMsg.substring(0, 255);
		}
		set_Value (COLUMNNAME_TextMsg, TextMsg);
	}

	/** Get Text Message.
		@return Text Message
	  */
	public String getTextMsg () 
	{
		return (String)get_Value(COLUMNNAME_TextMsg);
	}

	/** Type AD_Reference_ID=1000006 */
	public static final int TYPE_AD_Reference_ID=1000006;
	/** Loan = L */
	public static final String TYPE_Loan = "L";
	/** Transfer = T */
	public static final String TYPE_Transfer = "T";
    /** Posting = S */
	public static final String TYPE_Posting = "S";
	/** Promotion = P */
	public static final String TYPE_Promotion = "P";
	/** Bonus = B */
	public static final String TYPE_Bonus = "B";
	/** Leave = V */
	public static final String TYPE_Leave = "V";
	/** Punishment = U */
	public static final String TYPE_Punishment = "U";
	/** Increment = N */
	public static final String TYPE_Increment = "N";
	/** Mobile Limit = M */
	public static final String TYPE_MobileLimit = "M";
	/** Termination = R */
	public static final String TYPE_Termination = "R";
	public static final String TYPE_Confirmation="C";
	public static final String TYPE_ProbationExtend="E"; 
	
	/** Set Type.
		@param Type 
		Type of Validation (SQL, Java Script, Java Language)
	  */
	public void setType (String Type)
	{

		if (Type == null || Type.equals("L") || Type.equals("T") || Type.equals("P") || Type.equals("B") || Type.equals("V") || Type.equals("U") || Type.equals("N") || Type.equals("M") || Type.equals("R")); else throw new IllegalArgumentException ("Type Invalid value - " + Type + " - Reference_ID=1000006 - L - T - P - B - V - U - N - M - R");
		if (Type != null && Type.length() > 2)
		{
			log.warning("Length > 2 - truncated");
			Type = Type.substring(0, 2);
		}
		set_Value (COLUMNNAME_Type, Type);
	}

	/** Get Type.
		@return Type of Validation (SQL, Java Script, Java Language)
	  */
	public String getType () 
	{
		return (String)get_Value(COLUMNNAME_Type);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{

		if (Value != null && Value.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
		}
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
	
	/// LastAdjustedAmt 
	public void setLastAdjustedAmt (BigDecimal LastAdjustedAmt)
	{
		set_Value (COLUMNNAME_LastAdjustedAmt, LastAdjustedAmt);
	}


	public BigDecimal getLastAdjustedAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LastAdjustedAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

		/** Set DateFinish date.
		@param DateFinish 
		Date service was provided
	  */
	/// Shyamal added on 19-12-2020
	public void setDateFinish (Timestamp DateFinish)
	{
		set_Value (COLUMNNAME_DateFinish, DateFinish);
	}
	
	/** Get DateFinish date.
		@return Date DateFinish was provided
	  */
	public Timestamp getDateFinish () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFinish);
	}
	//end
	///added by shyamal on 10-01-22 
	public void setManType (String ManType)
	{
		set_Value (COLUMNNAME_ManType, ManType);
	}

	/** Get ManType.
	  */
	public String getManType () 
	{
		return (String)get_Value(COLUMNNAME_ManType);
	}
	///mantype2
	public void setManType2 (String ManType2)
	{
		set_Value (COLUMNNAME_ManType2, ManType2);
	}

	/** Get ManType.
	  */
	public String getManType2 () 
	{
		return (String)get_Value(COLUMNNAME_ManType2);
	}

	@Override
	public void setHR_Employee_FunctionLine_ID(int HR_Employee_FunctionLine_ID) {
		if (HR_Employee_FunctionLine_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_FunctionLine_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_FunctionLine_ID, Integer.valueOf(HR_Employee_FunctionLine_ID));
		
	}

	@Override
	public int getHR_Employee_FunctionLine_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_FunctionLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Override
	public void setHR_Employee_FunctionLineTo_ID(int HR_Employee_FunctionLineTo_ID) {
		if (HR_Employee_FunctionLineTo_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_FunctionLineTo_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_FunctionLineTo_ID, Integer.valueOf(HR_Employee_FunctionLineTo_ID));
		
	}

	@Override
	public int getHR_Employee_FunctionLineTo_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_FunctionLineTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}
