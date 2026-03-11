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
/** Generated Model for T_DiseasePrevBonus
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_DiseasePrevBonus extends PO implements I_T_DiseasePrevBonus, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230523L;

    /** Standard Constructor */
    public X_T_DiseasePrevBonus (Properties ctx, int T_DiseasePrevBonus_ID, String trxName)
    {
      super (ctx, T_DiseasePrevBonus_ID, trxName);
      /** if (T_DiseasePrevBonus_ID == 0)
        {
			setT_DiseasePrevBonus_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_DiseasePrevBonus (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_DiseasePrevBonus[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Set Date From.
		@param DateFrom 
		Starting date for a range
	  */
	public void setDateFrom (Timestamp DateFrom)
	{
		set_Value (COLUMNNAME_DateFrom, DateFrom);
	}

	/** Get Date From.
		@return Starting date for a range
	  */
	public Timestamp getDateFrom () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFrom);
	}

	/** Set Date To.
		@param DateTo 
		End date of a date range
	  */
	public void setDateTo (Timestamp DateTo)
	{
		set_Value (COLUMNNAME_DateTo, DateTo);
	}

	/** Get Date To.
		@return End date of a date range
	  */
	public Timestamp getDateTo () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTo);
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

	/** Set T_DiseasePrevBonus.
		@param T_DiseasePrevBonus_ID T_DiseasePrevBonus	  */
	public void setT_DiseasePrevBonus_ID (int T_DiseasePrevBonus_ID)
	{
		if (T_DiseasePrevBonus_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_DiseasePrevBonus_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_DiseasePrevBonus_ID, Integer.valueOf(T_DiseasePrevBonus_ID));
	}

	/** Get T_DiseasePrevBonus.
		@return T_DiseasePrevBonus	  */
	public int getT_DiseasePrevBonus_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_DiseasePrevBonus_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_DiseasePrevBonus_UU.
		@param T_DiseasePrevBonus_UU T_DiseasePrevBonus_UU	  */
	public void setT_DiseasePrevBonus_UU (String T_DiseasePrevBonus_UU)
	{
		set_Value (COLUMNNAME_T_DiseasePrevBonus_UU, T_DiseasePrevBonus_UU);
	}

	/** Get T_DiseasePrevBonus_UU.
		@return T_DiseasePrevBonus_UU	  */
	public String getT_DiseasePrevBonus_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_DiseasePrevBonus_UU);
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

	/** Set Working Day.
		@param work_day Working Day	  */
	public void setwork_day (int work_day)
	{
		set_Value (COLUMNNAME_work_day, Integer.valueOf(work_day));
	}

	/** Get Working Day.
		@return Working Day	  */
	public int getwork_day () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_work_day);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}