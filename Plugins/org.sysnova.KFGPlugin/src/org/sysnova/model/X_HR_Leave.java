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
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for HR_Leave
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_HR_Leave extends PO implements I_HR_Leave, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_HR_Leave (Properties ctx, int HR_Leave_ID, String trxName)
    {
      super (ctx, HR_Leave_ID, trxName);
      /** if (HR_Leave_ID == 0)
        {
			setHR_Employee_ID (0);
			setHR_Leave_ID (0);
        } */
    }

    /** Load Constructor */
    public X_HR_Leave (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_HR_Leave[")
        .append(get_ID()).append("]");
      return sb.toString();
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
			 throw new IllegalArgumentException ("HR_Employee_ID is mandatory.");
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

	/** Set Payroll HR_Leave.
		@param HR_Leave_ID Payroll HR_Leave	  */
	public void setHR_Leave_ID (int HR_Leave_ID)
	{
		if (HR_Leave_ID < 1)
			 throw new IllegalArgumentException ("HR_Leave_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_HR_Leave_ID, Integer.valueOf(HR_Leave_ID));
	}

	/** Get Payroll HR_Leave.
		@return Payroll HR_Leave	  */
	public int getHR_Leave_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Leave_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Leave Taken.
		@param HR_LeaveTaken 
		Number of days leave taken so far in this period.
	  */
	public void setHR_LeaveTaken (BigDecimal HR_LeaveTaken)
	{
		set_Value (COLUMNNAME_HR_LeaveTaken, HR_LeaveTaken);
	}

	/** Get Leave Taken.
		@return Number of days leave taken so far in this period.
	  */
	public BigDecimal getHR_LeaveTaken () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_HR_LeaveTaken);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** HR_LeaveType_ID AD_Reference_ID=1000009 */
	public static final int HR_LEAVETYPE_ID_AD_Reference_ID=1000009;
	/** Set HR_LeaveType_ID.
		@param HR_LeaveType_ID 
		HR_LeaveType_ID
	  */
	public void setHR_LeaveType_ID (int HR_LeaveType_ID)
	{
		if (HR_LeaveType_ID < 1) 
			set_Value (COLUMNNAME_HR_LeaveType_ID, null);
		else 
			set_Value (COLUMNNAME_HR_LeaveType_ID, Integer.valueOf(HR_LeaveType_ID));
	}

	/** Get HR_LeaveType_ID.
		@return HR_LeaveType_ID
	  */
	public int getHR_LeaveType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_LeaveType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

		if (LeaveType == null || LeaveType.equals("ALV") || LeaveType.equals("MLV") || LeaveType.equals("CLV") || LeaveType.equals("MAL") || LeaveType.equals("OLP") || LeaveType.equals("OLU") || LeaveType.equals("CLL") || LeaveType.equals("ALL") || LeaveType.equals("ULL")); else throw new IllegalArgumentException ("LeaveType Invalid value - " + LeaveType + " - Reference_ID=1000023 - ALV - MLV - CLV - OLP - OLU");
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

	/** Set Remaining Leave.
		@param RemainingLeave Remaining Leave	  */
	public void setRemainingLeave (BigDecimal RemainingLeave)
	{
		set_Value (COLUMNNAME_RemainingLeave, RemainingLeave);
	}

	/** Get Remaining Leave.
		@return Remaining Leave	  */
	public BigDecimal getRemainingLeave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_RemainingLeave);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Total Leave Taken.
		@param TotalLeaveTaken Total Leave Taken	  */
	public void setTotalLeaveTaken (BigDecimal TotalLeaveTaken)
	{
		set_Value (COLUMNNAME_TotalLeaveTaken, TotalLeaveTaken);
	}

	/** Get Total Leave Taken.
		@return Total Leave Taken	  */
	public BigDecimal getTotalLeaveTaken () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalLeaveTaken);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}