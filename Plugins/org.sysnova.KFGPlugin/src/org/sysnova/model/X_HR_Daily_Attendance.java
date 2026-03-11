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

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for HR_Daily_Attendance
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_HR_Daily_Attendance extends PO implements I_HR_Daily_Attendance, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_HR_Daily_Attendance (Properties ctx, int HR_Daily_Attendance_ID, String trxName)
    {
      super (ctx, HR_Daily_Attendance_ID, trxName);
      /** if (HR_Daily_Attendance_ID == 0)
        {
			setHR_Daily_Attendance_ID (0);
        } */
    }

    /** Load Constructor */
    public X_HR_Daily_Attendance (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_HR_Daily_Attendance[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Date.
		@param DateTime 
		Date when business is not conducted
	  */
	public void setDateTime (Timestamp DateTime)
	{
		set_Value (COLUMNNAME_DateTime, DateTime);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDateTime () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTime);
	}

	/** Set HR_Badge.
		@param HR_Badge 
		HR_Badge
	  */
	public void setHR_Badge (String HR_Badge)
	{

		if (HR_Badge != null && HR_Badge.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			HR_Badge = HR_Badge.substring(0, 10);
		}
		set_Value (COLUMNNAME_HR_Badge, HR_Badge);
	}

	/** Get HR_Badge.
		@return HR_Badge
	  */
	public String getHR_Badge () 
	{
		return (String)get_Value(COLUMNNAME_HR_Badge);
	}

	/** Set HR_Daily_Attendance.
		@param HR_Daily_Attendance_ID HR_Daily_Attendance	  */
	public void setHR_Daily_Attendance_ID (int HR_Daily_Attendance_ID)
	{
		if (HR_Daily_Attendance_ID < 1)
			 throw new IllegalArgumentException ("HR_Daily_Attendance_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_HR_Daily_Attendance_ID, Integer.valueOf(HR_Daily_Attendance_ID));
	}

	/** Get HR_Daily_Attendance.
		@return HR_Daily_Attendance	  */
	public int getHR_Daily_Attendance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Daily_Attendance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Node_ID.
		@param Node_ID 
		Quantity
	  */
	public void setNode_ID (int Node_ID)
	{
		if (Node_ID < 1) 
			set_Value (COLUMNNAME_Node_ID, null);
		else 
			set_Value (COLUMNNAME_Node_ID, Integer.valueOf(Node_ID));
	}

	/** Get Node_ID.
		@return Quantity
	  */
	public int getNode_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Node_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Shift.
		@param Shift 
		Available Quantity (On Hand - Reserved)
	  */
	public void setShift (int Shift)
	{
		set_Value (COLUMNNAME_Shift, Integer.valueOf(Shift));
	}

	/** Get Shift.
		@return Available Quantity (On Hand - Reserved)
	  */
	public int getShift () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Shift);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}