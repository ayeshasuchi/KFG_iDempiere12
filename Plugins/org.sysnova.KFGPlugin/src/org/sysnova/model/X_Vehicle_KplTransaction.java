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
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for Vehicle_KplTransaction
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_Vehicle_KplTransaction extends PO implements I_Vehicle_KplTransaction, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_Vehicle_KplTransaction (Properties ctx, int Vehicle_KplTransaction_ID, String trxName)
    {
      super (ctx, Vehicle_KplTransaction_ID, trxName);
      /** if (Vehicle_KplTransaction_ID == 0)
        {
			setEndDate (new Timestamp(System.currentTimeMillis()));
// @#Date@
			setKPLEmpty (Env.ZERO);
			setKPLFullLoad (Env.ZERO);
			setKPLStandard (Env.ZERO);
			setStartDate (new Timestamp(System.currentTimeMillis()));
// @#Date@
			setValue (null);
			setVehicle_Info_ID (0);
			setVehicle_KplTransaction_ID (0);
        } */
    }

    /** Load Constructor */
    public X_Vehicle_KplTransaction (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_Vehicle_KplTransaction[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set End Date.
		@param EndDate 
		Date when business is not conducted
	  */
	public void setEndDate (Timestamp EndDate)
	{
		if (EndDate == null)
			throw new IllegalArgumentException ("EndDate is mandatory.");
		set_Value (COLUMNNAME_EndDate, EndDate);
	}

	/** Get End Date.
		@return Date when business is not conducted
	  */
	public Timestamp getEndDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_EndDate);
	}

	/** Set KPL Empty.
		@param KPLEmpty KPL Empty	  */
	public void setKPLEmpty (BigDecimal KPLEmpty)
	{
		if (KPLEmpty == null)
			throw new IllegalArgumentException ("KPLEmpty is mandatory.");
		set_Value (COLUMNNAME_KPLEmpty, KPLEmpty);
	}

	/** Get KPL Empty.
		@return KPL Empty	  */
	public BigDecimal getKPLEmpty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_KPLEmpty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set KPL Full Load.
		@param KPLFullLoad KPL Full Load	  */
	public void setKPLFullLoad (BigDecimal KPLFullLoad)
	{
		if (KPLFullLoad == null)
			throw new IllegalArgumentException ("KPLFullLoad is mandatory.");
		set_Value (COLUMNNAME_KPLFullLoad, KPLFullLoad);
	}

	/** Get KPL Full Load.
		@return KPL Full Load	  */
	public BigDecimal getKPLFullLoad () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_KPLFullLoad);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set KPL Standard.
		@param KPLStandard KPL Standard	  */
	public void setKPLStandard (BigDecimal KPLStandard)
	{
		if (KPLStandard == null)
			throw new IllegalArgumentException ("KPLStandard is mandatory.");
		set_Value (COLUMNNAME_KPLStandard, KPLStandard);
	}

	/** Get KPL Standard.
		@return KPL Standard	  */
	public BigDecimal getKPLStandard () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_KPLStandard);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Start Date.
		@param StartDate 
		Date when business is not conducted
	  */
	public void setStartDate (Timestamp StartDate)
	{
		if (StartDate == null)
			throw new IllegalArgumentException ("StartDate is mandatory.");
		set_Value (COLUMNNAME_StartDate, StartDate);
	}

	/** Get Start Date.
		@return Date when business is not conducted
	  */
	public Timestamp getStartDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_StartDate);
	}

	/** Set Value.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		if (Value == null)
			throw new IllegalArgumentException ("Value is mandatory.");

		if (Value.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
		}
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Value.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/** Vehicle_Info_ID AD_Reference_ID=1000056 */
	public static final int VEHICLE_INFO_ID_AD_Reference_ID=1000056;
	/** Set Vehicle.
		@param Vehicle_Info_ID Vehicle	  */
	public void setVehicle_Info_ID (int Vehicle_Info_ID)
	{
		if (Vehicle_Info_ID < 1)
			 throw new IllegalArgumentException ("Vehicle_Info_ID is mandatory.");
		set_Value (COLUMNNAME_Vehicle_Info_ID, Integer.valueOf(Vehicle_Info_ID));
	}

	/** Get Vehicle.
		@return Vehicle	  */
	public int getVehicle_Info_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Vehicle_Info_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Vehicle_KplTransaction.
		@param Vehicle_KplTransaction_ID Vehicle_KplTransaction	  */
	public void setVehicle_KplTransaction_ID (int Vehicle_KplTransaction_ID)
	{
		if (Vehicle_KplTransaction_ID < 1)
			 throw new IllegalArgumentException ("Vehicle_KplTransaction_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_Vehicle_KplTransaction_ID, Integer.valueOf(Vehicle_KplTransaction_ID));
	}

	/** Get Vehicle_KplTransaction.
		@return Vehicle_KplTransaction	  */
	public int getVehicle_KplTransaction_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Vehicle_KplTransaction_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}