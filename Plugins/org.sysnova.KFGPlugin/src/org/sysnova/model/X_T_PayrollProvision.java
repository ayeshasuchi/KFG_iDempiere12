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
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_PayrollProvision
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_PayrollProvision extends PO implements I_T_PayrollProvision, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240219L;

    /** Standard Constructor */
    public X_T_PayrollProvision (Properties ctx, int T_PayrollProvision_ID, String trxName)
    {
      super (ctx, T_PayrollProvision_ID, trxName);
      /** if (T_PayrollProvision_ID == 0)
        {
			setT_PayrollProvision_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_PayrollProvision (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_PayrollProvision[")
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

	/** Set basic_salary.
		@param basic_salary basic_salary	  */
	public void setbasic_salary (BigDecimal basic_salary)
	{
		set_Value (COLUMNNAME_basic_salary, basic_salary);
	}

	/** Get basic_salary.
		@return basic_salary	  */
	public BigDecimal getbasic_salary () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_basic_salary);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException
    {
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_Name)
			.getPO(getC_Period_ID(), get_TrxName());	}

	/** Set Period.
		@param C_Period_ID 
		Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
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

	/** Set emp_group.
		@param emp_group emp_group	  */
	public void setemp_group (String emp_group)
	{
		set_Value (COLUMNNAME_emp_group, emp_group);
	}

	/** Get emp_group.
		@return emp_group	  */
	public String getemp_group () 
	{
		return (String)get_Value(COLUMNNAME_emp_group);
	}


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

	/** Set provision_type.
		@param provision_type provision_type	  */
	public void setprovision_type (String provision_type)
	{
		set_Value (COLUMNNAME_provision_type, provision_type);
	}

	/** Get provision_type.
		@return provision_type	  */
	public String getprovision_type () 
	{
		return (String)get_Value(COLUMNNAME_provision_type);
	}

	/** Set service_days.
		@param service_days service_days	  */
	public void setservice_days (int service_days)
	{
		set_Value (COLUMNNAME_service_days, Integer.valueOf(service_days));
	}

	/** Get service_days.
		@return service_days	  */
	public int getservice_days () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_service_days);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set service_year.
		@param service_year service_year	  */
	public void setservice_year (int service_year)
	{
		set_Value (COLUMNNAME_service_year, Integer.valueOf(service_year));
	}

	/** Get service_year.
		@return service_year	  */
	public int getservice_year () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_service_year);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set total_gratuity.
		@param total_gratuity total_gratuity	  */
	public void settotal_gratuity (BigDecimal total_gratuity)
	{
		set_Value (COLUMNNAME_total_gratuity, total_gratuity);
	}

	/** Get total_gratuity.
		@return total_gratuity	  */
	public BigDecimal gettotal_gratuity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_total_gratuity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set total_gratuity_table.
		@param total_gratuity_table total_gratuity_table	  */
	public void settotal_gratuity_table (BigDecimal total_gratuity_table)
	{
		set_Value (COLUMNNAME_total_gratuity_table, total_gratuity_table);
	}

	/** Get total_gratuity_table.
		@return total_gratuity_table	  */
	public BigDecimal gettotal_gratuity_table () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_total_gratuity_table);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set total_provisioned_gratuity.
		@param total_provisioned_gratuity total_provisioned_gratuity	  */
	public void settotal_provisioned_gratuity (BigDecimal total_provisioned_gratuity)
	{
		set_Value (COLUMNNAME_total_provisioned_gratuity, total_provisioned_gratuity);
	}

	/** Get total_provisioned_gratuity.
		@return total_provisioned_gratuity	  */
	public BigDecimal gettotal_provisioned_gratuity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_total_provisioned_gratuity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_PayrollProvision.
		@param T_PayrollProvision_ID T_PayrollProvision	  */
	public void setT_PayrollProvision_ID (int T_PayrollProvision_ID)
	{
		if (T_PayrollProvision_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_PayrollProvision_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_PayrollProvision_ID, Integer.valueOf(T_PayrollProvision_ID));
	}

	/** Get T_PayrollProvision.
		@return T_PayrollProvision	  */
	public int getT_PayrollProvision_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_PayrollProvision_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_PayrollProvision_UU.
		@param T_PayrollProvision_UU T_PayrollProvision_UU	  */
	public void setT_PayrollProvision_UU (String T_PayrollProvision_UU)
	{
		set_ValueNoCheck (COLUMNNAME_T_PayrollProvision_UU, T_PayrollProvision_UU);
	}

	/** Get T_PayrollProvision_UU.
		@return T_PayrollProvision_UU	  */
	public String getT_PayrollProvision_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_PayrollProvision_UU);
	}
}