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
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_HR_PayrollPostingData
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_HR_PayrollPostingData extends PO implements I_T_HR_PayrollPostingData, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220519L;

    /** Standard Constructor */
    public X_T_HR_PayrollPostingData (Properties ctx, int T_HR_PayrollPostingData_ID, String trxName)
    {
      super (ctx, T_HR_PayrollPostingData_ID, trxName);
      /** if (T_HR_PayrollPostingData_ID == 0)
        {
			setT_HR_PayrollPostingData_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_PayrollPostingData (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_HR_PayrollPostingData[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	public org.compiere.model.I_C_Charge getC_Charge() throws RuntimeException
    {
		return (org.compiere.model.I_C_Charge)MTable.get(getCtx(), org.compiere.model.I_C_Charge.Table_Name)
			.getPO(getC_Charge_ID(), get_TrxName());	}

	/** Set Charge.
		@param C_Charge_ID 
		Additional document charges
	  */
	public void setC_Charge_ID (int C_Charge_ID)
	{
		if (C_Charge_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Charge_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Charge_ID, Integer.valueOf(C_Charge_ID));
	}

	/** Get Charge.
		@return Additional document charges
	  */
	public int getC_Charge_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Charge_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	/*public I_HR_Employee_Function getHR_Employee_Function() throws RuntimeException
    {
		return (I_HR_Employee_Function)MTable.get(getCtx(), I_HR_Employee_Function.Table_Name)
			.getPO(getHR_Employee_Function_ID(), get_TrxName());	
	}*/

	/** Set HR_Employee_Function_ID.
		@param HR_Employee_Function_ID HR_Employee_Function_ID	  */
	public void setHR_Employee_Function_ID (int HR_Employee_Function_ID)
	{
		if (HR_Employee_Function_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_Function_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_Function_ID, Integer.valueOf(HR_Employee_Function_ID));
	}

	/** Get HR_Employee_Function_ID.
		@return HR_Employee_Function_ID	  */
	public int getHR_Employee_Function_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_Function_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

/*  public I_HR_Employee_FunctionLine getHR_Employee_FunctionLine() throws RuntimeException
    {
		return (I_HR_Employee_FunctionLine)MTable.get(getCtx(), I_HR_Employee_FunctionLine.Table_Name)
			.getPO(getHR_Employee_FunctionLine_ID(), get_TrxName());	
	}*/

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

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set Payroll Posting Data.
		@param T_HR_PayrollPostingData_ID Payroll Posting Data	  */
	public void setT_HR_PayrollPostingData_ID (int T_HR_PayrollPostingData_ID)
	{
		if (T_HR_PayrollPostingData_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_HR_PayrollPostingData_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_HR_PayrollPostingData_ID, Integer.valueOf(T_HR_PayrollPostingData_ID));
	}

	/** Get Payroll Posting Data.
		@return Payroll Posting Data	  */
	public int getT_HR_PayrollPostingData_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_PayrollPostingData_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_PayrollPostingData_UU.
		@param T_HR_PayrollPostingData_UU T_HR_PayrollPostingData_UU	  */
	public void setT_HR_PayrollPostingData_UU (String T_HR_PayrollPostingData_UU)
	{
		set_Value (COLUMNNAME_T_HR_PayrollPostingData_UU, T_HR_PayrollPostingData_UU);
	}

	/** Get T_HR_PayrollPostingData_UU.
		@return T_HR_PayrollPostingData_UU	  */
	public String getT_HR_PayrollPostingData_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_HR_PayrollPostingData_UU);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	@Override
	public void setHR_Period_ID(int HR_Period_ID) {
		if (HR_Period_ID < 1) 
			set_Value (COLUMNNAME_HR_Period_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Period_ID, Integer.valueOf(HR_Period_ID));
		
	}

	@Override
	public int getHR_Period_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Period_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	@Override
	public void setC_BankAccount_ID(int C_BankAccount_ID) {
		if (C_BankAccount_ID < 1) 
			set_Value (COLUMNNAME_C_BankAccount_ID, null);
		else 
			set_Value (COLUMNNAME_C_BankAccount_ID, Integer.valueOf(C_BankAccount_ID));
		
	}

	@Override
	public int getC_BankAccount_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BankAccount_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public org.compiere.model.I_C_ElementValue getAccount() throws RuntimeException
    {
		return (org.compiere.model.I_C_ElementValue)MTable.get(getCtx(), org.compiere.model.I_C_ElementValue.Table_Name)
			.getPO(getAccount_ID(), get_TrxName());	}

	/** Set Account.
		@param Account_ID 
		Account used
	  */
	public void setAccount_ID (int Account_ID)
	{
		if (Account_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_Account_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_Account_ID, Integer.valueOf(Account_ID));
	}

	/** Get Account.
		@return Account used
	  */
	public int getAccount_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Account_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set Charge Amount.
	@param charge_amt Charge Amount	  */
	public void setcharge_amt (BigDecimal charge_amt)
	{
		set_Value (COLUMNNAME_charge_amt, charge_amt);
	}
	
	/** Get Charge Amount.
		@return Charge Amount	  */
	public BigDecimal getcharge_amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_charge_amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Charge Percent.
		@param charge_percent Charge Percent	  */
	public void setcharge_percent (BigDecimal charge_percent)
	{
		set_Value (COLUMNNAME_charge_percent, charge_percent);
	}
	
	/** Get Charge Percent.
		@return Charge Percent	  */
	public BigDecimal getcharge_percent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_charge_percent);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Payroll Payment Type.
	@param payroll_payType Payroll Payment Type	  */
	public void setpayroll_payType (String payroll_payType)
	{
		set_Value (COLUMNNAME_payroll_payType, payroll_payType);
	}
	
	/** Get Payroll Payment Type.
		@return Payroll Payment Type	  */
	public String getpayroll_payType () 
	{
		return (String)get_Value(COLUMNNAME_payroll_payType);
	}

	
}