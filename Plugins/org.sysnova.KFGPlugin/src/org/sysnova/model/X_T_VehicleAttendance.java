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
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_VehicleAttendance
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_VehicleAttendance extends PO implements I_T_VehicleAttendance, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230405L;

    /** Standard Constructor */
    public X_T_VehicleAttendance (Properties ctx, int T_VehicleAttendance_ID, String trxName)
    {
      super (ctx, T_VehicleAttendance_ID, trxName);
      /** if (T_VehicleAttendance_ID == 0)
        {
			setT_VehicleAttendance_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_VehicleAttendance (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_VehicleAttendance[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Dept.
		@param Dept Dept	  */
	public void setDept (String Dept)
	{
		set_Value (COLUMNNAME_Dept, Dept);
	}

	/** Get Dept.
		@return Dept	  */
	public String getDept () 
	{
		return (String)get_Value(COLUMNNAME_Dept);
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

	/** Set dt_date.
		@param dt_date dt_date	  */
	public void setdt_date (Timestamp dt_date)
	{
		set_Value (COLUMNNAME_dt_date, dt_date);
	}

	/** Get dt_date.
		@return dt_date	  */
	public Timestamp getdt_date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_dt_date);
	}

	/** Set node_no.
		@param node_no node_no	  */
	public void setnode_no (int node_no)
	{
		set_Value (COLUMNNAME_node_no, Integer.valueOf(node_no));
	}

	/** Get node_no.
		@return node_no	  */
	public int getnode_no () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_node_no);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Reference No.
		@param ReferenceNo 
		Your customer or vendor number at the Business Partner's site
	  */
	public void setReferenceNo (String ReferenceNo)
	{
		set_Value (COLUMNNAME_ReferenceNo, ReferenceNo);
	}

	/** Get Reference No.
		@return Your customer or vendor number at the Business Partner's site
	  */
	public String getReferenceNo () 
	{
		return (String)get_Value(COLUMNNAME_ReferenceNo);
	}

	/** Set Vehicle Attendance.
		@param T_VehicleAttendance_ID Vehicle Attendance	  */
	public void setT_VehicleAttendance_ID (int T_VehicleAttendance_ID)
	{
		if (T_VehicleAttendance_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_VehicleAttendance_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_VehicleAttendance_ID, Integer.valueOf(T_VehicleAttendance_ID));
	}

	/** Get Vehicle Attendance.
		@return Vehicle Attendance	  */
	public int getT_VehicleAttendance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_VehicleAttendance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_VehicleAttendance_UU.
		@param T_VehicleAttendance_UU T_VehicleAttendance_UU	  */
	public void setT_VehicleAttendance_UU (String T_VehicleAttendance_UU)
	{
		set_Value (COLUMNNAME_T_VehicleAttendance_UU, T_VehicleAttendance_UU);
	}

	/** Get T_VehicleAttendance_UU.
		@return T_VehicleAttendance_UU	  */
	public String getT_VehicleAttendance_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_VehicleAttendance_UU);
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

	/** Set Vehicle_Reg_No.
		@param Vehicle_Reg_No Vehicle_Reg_No	  */
	public void setVehicle_Reg_No (String Vehicle_Reg_No)
	{
		set_Value (COLUMNNAME_Vehicle_Reg_No, Vehicle_Reg_No);
	}

	/** Get Vehicle_Reg_No.
		@return Vehicle_Reg_No	  */
	public String getVehicle_Reg_No () 
	{
		return (String)get_Value(COLUMNNAME_Vehicle_Reg_No);
	}

	/** Set work_no.
		@param work_no work_no	  */
	public void setwork_no (String work_no)
	{
		set_Value (COLUMNNAME_work_no, work_no);
	}

	/** Get work_no.
		@return work_no	  */
	public String getwork_no () 
	{
		return (String)get_Value(COLUMNNAME_work_no);
	}
	

	/** Set VehicleAttendanceTime.
		@param VehicleAttendanceTime VehicleAttendanceTime	  */
	public void setVehicleAttendanceTime (int VehicleAttendanceTime)
	{
		set_Value (COLUMNNAME_VehicleAttendanceTime, Integer.valueOf(VehicleAttendanceTime));
	}

	/** Get VehicleAttendanceTime.
		@return VehicleAttendanceTime	  */
	public int getVehicleAttendanceTime () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_VehicleAttendanceTime);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

}