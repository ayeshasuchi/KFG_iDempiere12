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
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_EmpSalaryPayable
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_EmpSalaryPayable extends PO implements I_T_EmpSalaryPayable, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230123L;

    /** Standard Constructor */
    public X_T_EmpSalaryPayable (Properties ctx, int T_EmpSalaryPayable_ID, String trxName)
    {
      super (ctx, T_EmpSalaryPayable_ID, trxName);
      /** if (T_EmpSalaryPayable_ID == 0)
        {
			setT_EmpSalaryPayable_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_EmpSalaryPayable (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_EmpSalaryPayable[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Advance Amount.
		@param advAmt Advance Amount	  */
	public void setadvAmt (BigDecimal advAmt)
	{
		set_Value (COLUMNNAME_advAmt, advAmt);
	}

	/** Get Advance Amount.
		@return Advance Amount	  */
	public BigDecimal getadvAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_advAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	public org.compiere.model.I_C_BankAccount getC_BankAccount() throws RuntimeException
    {
		return (org.compiere.model.I_C_BankAccount)MTable.get(getCtx(), org.compiere.model.I_C_BankAccount.Table_Name)
			.getPO(getC_BankAccount_ID(), get_TrxName());	}

	/** Set C Bank Account.
		@param C_BankAccount_ID 
		Account at the Bank
	  */
	public void setC_BankAccount_ID (int C_BankAccount_ID)
	{
		if (C_BankAccount_ID < 1) 
			set_Value (COLUMNNAME_C_BankAccount_ID, null);
		else 
			set_Value (COLUMNNAME_C_BankAccount_ID, Integer.valueOf(C_BankAccount_ID));
	}

	/** Get C Bank Account.
		@return Account at the Bank
	  */
	public int getC_BankAccount_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BankAccount_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
    {
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_Name)
			.getPO(getC_BPartner_ID(), get_TrxName());	}

	/** Set Business Partner .
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set charge_amt.
		@param charge_amt charge_amt	  */
	public void setcharge_amt (BigDecimal charge_amt)
	{
		set_Value (COLUMNNAME_charge_amt, charge_amt);
	}

	/** Get charge_amt.
		@return charge_amt	  */
	public BigDecimal getcharge_amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_charge_amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set charge_percent.
		@param charge_percent charge_percent	  */
	public void setcharge_percent (BigDecimal charge_percent)
	{
		set_Value (COLUMNNAME_charge_percent, charge_percent);
	}

	/** Get charge_percent.
		@return charge_percent	  */
	public BigDecimal getcharge_percent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_charge_percent);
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
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set HR_Employee_FunctionLine.
		@param HR_Employee_FunctionLine_ID HR_Employee_FunctionLine	  */
	public void setHR_Employee_FunctionLine_ID (int HR_Employee_FunctionLine_ID)
	{
		if (HR_Employee_FunctionLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_HR_Employee_FunctionLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_HR_Employee_FunctionLine_ID, Integer.valueOf(HR_Employee_FunctionLine_ID));
	}

	/** Get HR_Employee_FunctionLine.
		@return HR_Employee_FunctionLine	  */
	public int getHR_Employee_FunctionLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_FunctionLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Payroll Period.
		@param HR_Period_ID Payroll Period	  */
	public void setHR_Period_ID (int HR_Period_ID)
	{
		if (HR_Period_ID < 1) 
			set_Value (COLUMNNAME_HR_Period_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Period_ID, Integer.valueOf(HR_Period_ID));
	}

	/** Get Payroll Period.
		@return Payroll Period	  */
	public int getHR_Period_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Period_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set isAdvProcessed.
		@param isAdvProcessed isAdvProcessed	  */
	public void setisAdvProcessed (boolean isAdvProcessed)
	{
		set_Value (COLUMNNAME_isAdvProcessed, Boolean.valueOf(isAdvProcessed));
	}

	/** Get isAdvProcessed.
		@return isAdvProcessed	  */
	public boolean isAdvProcessed () 
	{
		Object oo = get_Value(COLUMNNAME_isAdvProcessed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Payment amount.
		@param PayAmt 
		Amount being paid
	  */
	public void setPayAmt (BigDecimal PayAmt)
	{
		set_ValueNoCheck (COLUMNNAME_PayAmt, PayAmt);
	}

	/** Get Payment amount.
		@return Amount being paid
	  */
	public BigDecimal getPayAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PayAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set payroll_paytype.
		@param payroll_paytype payroll_paytype	  */
	public void setpayroll_paytype (String payroll_paytype)
	{
		set_Value (COLUMNNAME_payroll_paytype, payroll_paytype);
	}

	/** Get payroll_paytype.
		@return payroll_paytype	  */
	public String getpayroll_paytype () 
	{
		return (String)get_Value(COLUMNNAME_payroll_paytype);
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

	/** Set Processing date.
		@param ProcessingDate Processing date	  */
	public void setProcessingDate (Timestamp ProcessingDate)
	{
		set_Value (COLUMNNAME_ProcessingDate, ProcessingDate);
	}

	/** Get Processing date.
		@return Processing date	  */
	public Timestamp getProcessingDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ProcessingDate);
	}

	/** Set Tax Amount.
		@param TaxAmt 
		Tax Amount for a document
	  */
	public void setTaxAmt (BigDecimal TaxAmt)
	{
		set_ValueNoCheck (COLUMNNAME_TaxAmt, TaxAmt);
	}

	/** Get Tax Amount.
		@return Tax Amount for a document
	  */
	public BigDecimal getTaxAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TaxAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_EmpSalaryPayable.
		@param T_EmpSalaryPayable_ID T_EmpSalaryPayable	  */
	public void setT_EmpSalaryPayable_ID (int T_EmpSalaryPayable_ID)
	{
		if (T_EmpSalaryPayable_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_EmpSalaryPayable_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_EmpSalaryPayable_ID, Integer.valueOf(T_EmpSalaryPayable_ID));
	}

	/** Get T_EmpSalaryPayable.
		@return T_EmpSalaryPayable	  */
	public int getT_EmpSalaryPayable_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_EmpSalaryPayable_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_EmpSalaryPayable_UU.
		@param T_EmpSalaryPayable_UU T_EmpSalaryPayable_UU	  */
	public void setT_EmpSalaryPayable_UU (String T_EmpSalaryPayable_UU)
	{
		set_Value (COLUMNNAME_T_EmpSalaryPayable_UU, T_EmpSalaryPayable_UU);
	}

	/** Get T_EmpSalaryPayable_UU.
		@return T_EmpSalaryPayable_UU	  */
	public String getT_EmpSalaryPayable_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_EmpSalaryPayable_UU);
	}
}