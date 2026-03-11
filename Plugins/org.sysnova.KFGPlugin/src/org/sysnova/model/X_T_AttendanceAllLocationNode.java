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

import org.compiere.model.I_Persistent;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_AttendanceAllLocationNode
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_AttendanceAllLocationNode extends PO implements I_T_AttendanceAllLocationNode, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230808L;

    /** Standard Constructor */
    public X_T_AttendanceAllLocationNode (Properties ctx, int T_AttendanceAllLocationNode_ID, String trxName)
    {
      super (ctx, T_AttendanceAllLocationNode_ID, trxName);
      /** if (T_AttendanceAllLocationNode_ID == 0)
        {
			setT_AttendanceAllLocationNode_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_AttendanceAllLocationNode (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_AttendanceAllLocationNode[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Set nodeno.
		@param nodeno nodeno	  */
	public void setnodeno (BigDecimal nodeno)
	{
		set_Value (COLUMNNAME_nodeno, nodeno);
	}

	/** Get nodeno.
		@return nodeno	  */
	public BigDecimal getnodeno () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_nodeno);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_AttendanceAllLocationNode.
		@param T_AttendanceAllLocationNode_ID T_AttendanceAllLocationNode	  */
	public void setT_AttendanceAllLocationNode_ID (int T_AttendanceAllLocationNode_ID)
	{
		if (T_AttendanceAllLocationNode_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_AttendanceAllLocationNode_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_AttendanceAllLocationNode_ID, Integer.valueOf(T_AttendanceAllLocationNode_ID));
	}

	/** Get T_AttendanceAllLocationNode.
		@return T_AttendanceAllLocationNode	  */
	public int getT_AttendanceAllLocationNode_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_AttendanceAllLocationNode_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Head Office = HO */
	public static final String TYPE_HeadOffice = "HO";
	/** Other Location = OL */
	public static final String TYPE_OtherLocation = "OL";
	/** Vehicle = VH */
	public static final String TYPE_Vehicle = "VH";
	/** Set Type.
		@param Type 
		Type of Validation (SQL, Java Script, Java Language)
	  */
	public void setType (String Type)
	{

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
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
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