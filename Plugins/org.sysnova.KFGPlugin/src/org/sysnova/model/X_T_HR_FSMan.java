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

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for T_HR_FSMan
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_HR_FSMan extends PO implements I_T_HR_FSMan, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220103L;

    /** Standard Constructor */
    public X_T_HR_FSMan (Properties ctx, int T_HR_FSMan_ID, String trxName)
    {
      super (ctx, T_HR_FSMan_ID, trxName);
      /** if (T_HR_FSMan_ID == 0)
        {
			setDateFrom (new Timestamp( System.currentTimeMillis() ));
			setHR_Employee_ID (0);
			setManType (null);
			setT_HR_FSMan_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_FSMan (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_HR_FSMan[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** First Man = 1 */
	public static final String MANTYPE_FirstMan = "1";
	/** Second Man = 2 */
	public static final String MANTYPE_SecondMan = "2";
	/** Set Man Type.
		@param ManType Man Type	  */
	public void setManType (String ManType)
	{

		set_Value (COLUMNNAME_ManType, ManType);
	}

	/** Get Man Type.
		@return Man Type	  */
	public String getManType () 
	{
		return (String)get_Value(COLUMNNAME_ManType);
	}

	/** Set T_HR_FSMan.
		@param T_HR_FSMan_ID T_HR_FSMan	  */
	public void setT_HR_FSMan_ID (int T_HR_FSMan_ID)
	{
		if (T_HR_FSMan_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_HR_FSMan_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_HR_FSMan_ID, Integer.valueOf(T_HR_FSMan_ID));
	}

	/** Get T_HR_FSMan.
		@return T_HR_FSMan	  */
	public int getT_HR_FSMan_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_FSMan_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_FSMan_UU.
		@param T_HR_FSMan_UU T_HR_FSMan_UU	  */
	public void setT_HR_FSMan_UU (String T_HR_FSMan_UU)
	{
		set_Value (COLUMNNAME_T_HR_FSMan_UU, T_HR_FSMan_UU);
	}

	/** Get T_HR_FSMan_UU.
		@return T_HR_FSMan_UU	  */
	public String getT_HR_FSMan_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_HR_FSMan_UU);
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
}