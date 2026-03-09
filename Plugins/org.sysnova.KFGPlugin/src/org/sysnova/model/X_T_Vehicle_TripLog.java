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

import java.lang.reflect.Constructor;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;

/** Generated Model for T_Vehicle_TripLog
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_Vehicle_TripLog extends PO implements I_T_Vehicle_TripLog, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_Vehicle_TripLog (Properties ctx, int T_Vehicle_TripLog_ID, String trxName)
    {
      super (ctx, T_Vehicle_TripLog_ID, trxName);
      /** if (T_Vehicle_TripLog_ID == 0)
        {
			setT_Vehicle_TripLog_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Vehicle_TripLog (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Vehicle_TripLog[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Break Location.
		@param BreakLocation Break Location	  */
	public void setBreakLocation (String BreakLocation)
	{

		if (BreakLocation != null && BreakLocation.length() > 50)
		{
			log.warning("Length > 50 - truncated");
			BreakLocation = BreakLocation.substring(0, 50);
		}
		set_Value (COLUMNNAME_BreakLocation, BreakLocation);
	}

	/** Get Break Location.
		@return Break Location	  */
	public String getBreakLocation () 
	{
		return (String)get_Value(COLUMNNAME_BreakLocation);
	}

	/** Set Break Time.
		@param BreakTime Break Time	  */
	public void setBreakTime (Timestamp BreakTime)
	{
		set_Value (COLUMNNAME_BreakTime, BreakTime);
	}

	/** Get Break Time.
		@return Break Time	  */
	public Timestamp getDateFinish () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFinish);
	}
	
	/** Set Break Time.
	@param BreakTime Break Time	  */
	public void setDateFinish (Timestamp DateFinish)
	{
		set_Value (COLUMNNAME_DateFinish, DateFinish);
	}
	
	/** Get Break Time.
		@return Break Time	  */
	public Timestamp getBreakTime () 
	{
		return (Timestamp)get_Value(COLUMNNAME_BreakTime);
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

	/** Set T_Vehicle_TripLog.
		@param T_Vehicle_TripLog_ID T_Vehicle_TripLog	  */
	public void setT_Vehicle_TripLog_ID (int T_Vehicle_TripLog_ID)
	{
		if (T_Vehicle_TripLog_ID < 1)
			 throw new IllegalArgumentException ("T_Vehicle_TripLog_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_Vehicle_TripLog_ID, Integer.valueOf(T_Vehicle_TripLog_ID));
	}

	/** Get T_Vehicle_TripLog.
		@return T_Vehicle_TripLog	  */
	public int getT_Vehicle_TripLog_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Vehicle_TripLog_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_Vehicle_Trip getVehicle_Trip() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_Vehicle_Trip.Table_Name);
        I_Vehicle_Trip result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_Vehicle_Trip)constructor.newInstance(new Object[] {getCtx(), new Integer(getVehicle_Trip_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Vehicle_Trip.
		@param Vehicle_Trip_ID Vehicle_Trip	  */
	public void setVehicle_Trip_ID (int Vehicle_Trip_ID)
	{
		if (Vehicle_Trip_ID < 1) 
			set_Value (COLUMNNAME_Vehicle_Trip_ID, null);
		else 
			set_Value (COLUMNNAME_Vehicle_Trip_ID, Integer.valueOf(Vehicle_Trip_ID));
	}

	/** Get Vehicle_Trip.
		@return Vehicle_Trip	  */
	public int getVehicle_Trip_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Vehicle_Trip_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}
