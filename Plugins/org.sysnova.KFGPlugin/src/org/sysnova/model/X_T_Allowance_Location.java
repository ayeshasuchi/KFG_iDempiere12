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

/** Generated Model for T_Allowance_Location
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_Allowance_Location extends PO implements I_T_Allowance_Location, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240911L;

    /** Standard Constructor */
    public X_T_Allowance_Location (Properties ctx, int T_Allowance_Location_ID, String trxName)
    {
      super (ctx, T_Allowance_Location_ID, trxName);
      /** if (T_Allowance_Location_ID == 0)
        {
			setT_Allowance_Location_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_Allowance_Location (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Allowance_Location[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Inter-Organization.
		@param AD_OrgTo_ID 
		Organization valid for intercompany documents
	  */
	public void setAD_OrgTo_ID (int AD_OrgTo_ID)
	{
		if (AD_OrgTo_ID < 1) 
			set_Value (COLUMNNAME_AD_OrgTo_ID, null);
		else 
			set_Value (COLUMNNAME_AD_OrgTo_ID, Integer.valueOf(AD_OrgTo_ID));
	}

	/** Get Inter-Organization.
		@return Organization valid for intercompany documents
	  */
	public int getAD_OrgTo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_OrgTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Code.
		@param Code 
		Code
	  */
	public void setCode (String Code)
	{
		set_Value (COLUMNNAME_Code, Code);
	}

	/** Get Code.
		@return Code
	  */
	public String getCode () 
	{
		return (String)get_Value(COLUMNNAME_Code);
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

	/** Set Driver Trip Allowance.
		@param DriverTripAllowance Driver Trip Allowance	  */
	public void setDriverTripAllowance (BigDecimal DriverTripAllowance)
	{
		set_Value (COLUMNNAME_DriverTripAllowance, DriverTripAllowance);
	}

	/** Get Driver Trip Allowance.
		@return Driver Trip Allowance	  */
	public BigDecimal getDriverTripAllowance () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DriverTripAllowance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set End Location.
		@param EndLocation End Location	  */
	public void setEndLocation (String EndLocation)
	{
		set_Value (COLUMNNAME_EndLocation, EndLocation);
	}

	/** Get End Location.
		@return End Location	  */
	public String getEndLocation () 
	{
		return (String)get_Value(COLUMNNAME_EndLocation);
	}

	/** Set Helper Trip Allowance.
		@param HelperTripAllowance Helper Trip Allowance	  */
	public void setHelperTripAllowance (BigDecimal HelperTripAllowance)
	{
		set_Value (COLUMNNAME_HelperTripAllowance, HelperTripAllowance);
	}

	/** Get Helper Trip Allowance.
		@return Helper Trip Allowance	  */
	public BigDecimal getHelperTripAllowance () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_HelperTripAllowance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Start Location.
		@param StartLocation Start Location	  */
	public void setStartLocation (String StartLocation)
	{
		set_Value (COLUMNNAME_StartLocation, StartLocation);
	}

	/** Get Start Location.
		@return Start Location	  */
	public String getStartLocation () 
	{
		return (String)get_Value(COLUMNNAME_StartLocation);
	}

	/** Set T_Allowance_Location.
		@param T_Allowance_Location_ID T_Allowance_Location	  */
	public void setT_Allowance_Location_ID (int T_Allowance_Location_ID)
	{
		if (T_Allowance_Location_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Allowance_Location_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Allowance_Location_ID, Integer.valueOf(T_Allowance_Location_ID));
	}

	/** Get T_Allowance_Location.
		@return T_Allowance_Location	  */
	public int getT_Allowance_Location_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Allowance_Location_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Allowance_Location_UU.
		@param T_Allowance_Location_UU T_Allowance_Location_UU	  */
	public void setT_Allowance_Location_UU (String T_Allowance_Location_UU)
	{
		set_Value (COLUMNNAME_T_Allowance_Location_UU, T_Allowance_Location_UU);
	}

	/** Get T_Allowance_Location_UU.
		@return T_Allowance_Location_UU	  */
	public String getT_Allowance_Location_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_Allowance_Location_UU);
	}

	/** Single Trip = ST */
	public static final String TRIPTYPE_SingleTrip = "ST";
	/** Up/Down Trip = UT */
	public static final String TRIPTYPE_UpDownTrip = "UT";
	/** Set TripType.
		@param TripType TripType	  */
	public void setTripType (String TripType)
	{

		set_Value (COLUMNNAME_TripType, TripType);
	}

	/** Get TripType.
		@return TripType	  */
	public String getTripType () 
	{
		return (String)get_Value(COLUMNNAME_TripType);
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