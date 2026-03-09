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
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_HR_ALHistory
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_HR_ALHistory extends PO implements I_T_HR_ALHistory, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20251227L;

    /** Standard Constructor */
    public X_T_HR_ALHistory (Properties ctx, int T_HR_ALHistory_ID, String trxName)
    {
      super (ctx, T_HR_ALHistory_ID, trxName);
      /** if (T_HR_ALHistory_ID == 0)
        {
			setT_HR_ALHistory_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_ALHistory (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_HR_ALHistory[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Carryover_Leave.
		@param Carryover_Leave Carryover_Leave	  */
	public void setCarryover_Leave (BigDecimal Carryover_Leave)
	{
		set_Value (COLUMNNAME_Carryover_Leave, Carryover_Leave);
	}

	/** Get Carryover_Leave.
		@return Carryover_Leave	  */
	public BigDecimal getCarryover_Leave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Carryover_Leave);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Closing_Leave.
		@param Closing_Leave Closing_Leave	  */
	public void setClosing_Leave (BigDecimal Closing_Leave)
	{
		set_Value (COLUMNNAME_Closing_Leave, Closing_Leave);
	}

	/** Get Closing_Leave.
		@return Closing_Leave	  */
	public BigDecimal getClosing_Leave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Closing_Leave);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_C_Year getC_Year() throws RuntimeException
    {
		return (org.compiere.model.I_C_Year)MTable.get(getCtx(), org.compiere.model.I_C_Year.Table_Name)
			.getPO(getC_Year_ID(), get_TrxName());	}

	/** Set Year.
		@param C_Year_ID 
		Calendar Year
	  */
	public void setC_Year_ID (int C_Year_ID)
	{
		if (C_Year_ID < 1) 
			set_Value (COLUMNNAME_C_Year_ID, null);
		else 
			set_Value (COLUMNNAME_C_Year_ID, Integer.valueOf(C_Year_ID));
	}

	/** Get Year.
		@return Calendar Year
	  */
	public int getC_Year_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Year_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Document Date.
		@param DateDoc 
		Date of the Document
	  */
	public void setDateDoc (Timestamp DateDoc)
	{
		set_Value (COLUMNNAME_DateDoc, DateDoc);
	}

	/** Get Document Date.
		@return Date of the Document
	  */
	public Timestamp getDateDoc () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateDoc);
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

	/** Set Discarded_Leave.
		@param Discarded_Leave Discarded_Leave	  */
	public void setDiscarded_Leave (BigDecimal Discarded_Leave)
	{
		set_Value (COLUMNNAME_Discarded_Leave, Discarded_Leave);
	}

	/** Get Discarded_Leave.
		@return Discarded_Leave	  */
	public BigDecimal getDiscarded_Leave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Discarded_Leave);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Earned_Leave.
		@param Earned_Leave Earned_Leave	  */
	public void setEarned_Leave (BigDecimal Earned_Leave)
	{
		set_Value (COLUMNNAME_Earned_Leave, Earned_Leave);
	}

	/** Get Earned_Leave.
		@return Earned_Leave	  */
	public BigDecimal getEarned_Leave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Earned_Leave);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Encashable_Leave.
		@param Encashable_Leave Encashable_Leave	  */
	public void setEncashable_Leave (BigDecimal Encashable_Leave)
	{
		set_Value (COLUMNNAME_Encashable_Leave, Encashable_Leave);
	}

	/** Get Encashable_Leave.
		@return Encashable_Leave	  */
	public BigDecimal getEncashable_Leave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Encashable_Leave);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Encashment_Date.
		@param Encashment_Date Encashment_Date	  */
	public void setEncashment_Date (Timestamp Encashment_Date)
	{
		set_Value (COLUMNNAME_Encashment_Date, Encashment_Date);
	}

	/** Get Encashment_Date.
		@return Encashment_Date	  */
	public Timestamp getEncashment_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Encashment_Date);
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

	/** Set Leave_Till_Encash.
		@param Leave_Till_Encash Leave_Till_Encash	  */
	public void setLeave_Till_Encash (BigDecimal Leave_Till_Encash)
	{
		set_Value (COLUMNNAME_Leave_Till_Encash, Leave_Till_Encash);
	}

	/** Get Leave_Till_Encash.
		@return Leave_Till_Encash	  */
	public BigDecimal getLeave_Till_Encash () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Leave_Till_Encash);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Leave_To_Subtract.
		@param Leave_To_Subtract Leave_To_Subtract	  */
	public void setLeave_To_Subtract (BigDecimal Leave_To_Subtract)
	{
		set_Value (COLUMNNAME_Leave_To_Subtract, Leave_To_Subtract);
	}

	/** Get Leave_To_Subtract.
		@return Leave_To_Subtract	  */
	public BigDecimal getLeave_To_Subtract () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Leave_To_Subtract);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Opening_Leave.
		@param Opening_Leave Opening_Leave	  */
	public void setOpening_Leave (BigDecimal Opening_Leave)
	{
		set_Value (COLUMNNAME_Opening_Leave, Opening_Leave);
	}

	/** Get Opening_Leave.
		@return Opening_Leave	  */
	public BigDecimal getOpening_Leave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Opening_Leave);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Present Days of Employee.
		@param Present Present Days of Employee	  */
	public void setPresent (BigDecimal Present)
	{
		set_Value (COLUMNNAME_Present, Present);
	}

	/** Get Present Days of Employee.
		@return Present Days of Employee	  */
	public BigDecimal getPresent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Present);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Remaining_Leave.
		@param Remaining_Leave Remaining_Leave	  */
	public void setRemaining_Leave (BigDecimal Remaining_Leave)
	{
		set_Value (COLUMNNAME_Remaining_Leave, Remaining_Leave);
	}

	/** Get Remaining_Leave.
		@return Remaining_Leave	  */
	public BigDecimal getRemaining_Leave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Remaining_Leave);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Taken_Leave_Current.
		@param Taken_Leave_Current Taken_Leave_Current	  */
	public void setTaken_Leave_Current (BigDecimal Taken_Leave_Current)
	{
		set_Value (COLUMNNAME_Taken_Leave_Current, Taken_Leave_Current);
	}

	/** Get Taken_Leave_Current.
		@return Taken_Leave_Current	  */
	public BigDecimal getTaken_Leave_Current () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Taken_Leave_Current);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Taken_Leave_Total.
		@param Taken_Leave_Total Taken_Leave_Total	  */
	public void setTaken_Leave_Total (BigDecimal Taken_Leave_Total)
	{
		set_Value (COLUMNNAME_Taken_Leave_Total, Taken_Leave_Total);
	}

	/** Get Taken_Leave_Total.
		@return Taken_Leave_Total	  */
	public BigDecimal getTaken_Leave_Total () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Taken_Leave_Total);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_HR_ALHistory.
		@param T_HR_ALHistory_ID T_HR_ALHistory	  */
	public void setT_HR_ALHistory_ID (int T_HR_ALHistory_ID)
	{
		if (T_HR_ALHistory_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_HR_ALHistory_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_HR_ALHistory_ID, Integer.valueOf(T_HR_ALHistory_ID));
	}

	/** Get T_HR_ALHistory.
		@return T_HR_ALHistory	  */
	public int getT_HR_ALHistory_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_ALHistory_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_ALHistory_UU.
		@param T_HR_ALHistory_UU T_HR_ALHistory_UU	  */
	public void setT_HR_ALHistory_UU (String T_HR_ALHistory_UU)
	{
		set_Value (COLUMNNAME_T_HR_ALHistory_UU, T_HR_ALHistory_UU);
	}

	/** Get T_HR_ALHistory_UU.
		@return T_HR_ALHistory_UU	  */
	public String getT_HR_ALHistory_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_HR_ALHistory_UU);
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