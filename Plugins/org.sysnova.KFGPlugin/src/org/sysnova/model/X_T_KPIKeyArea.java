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
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_KPIKeyArea
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_KPIKeyArea extends PO implements I_T_KPIKeyArea, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_KPIKeyArea (Properties ctx, int T_KPIKeyArea_ID, String trxName)
    {
      super (ctx, T_KPIKeyArea_ID, trxName);
      /** if (T_KPIKeyArea_ID == 0)
        {
			setName (null);
			setT_KPIKeyArea_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_KPIKeyArea (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_KPIKeyArea[")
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

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{

		if (Help != null && Help.length() > 2000)
		{
			log.warning("Length > 2000 - truncated");
			Help = Help.substring(0, 2000);
		}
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
		if (Name == null)
			throw new IllegalArgumentException ("Name is mandatory.");

		if (Name.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			Name = Name.substring(0, 60);
		}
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

	/** Set Score.
		@param Score Score	  */
	public void setScore (BigDecimal Score)
	{
		set_Value (COLUMNNAME_Score, Score);
	}

	/** Get Score.
		@return Score	  */
	public BigDecimal getScore () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Score);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_KPIEmployee getT_KPIEmployee() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_T_KPIEmployee.Table_Name);
        I_T_KPIEmployee result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_T_KPIEmployee)constructor.newInstance(new Object[] {getCtx(), new Integer(getT_KPIEmployee_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set T_KPIEmployee.
		@param T_KPIEmployee_ID T_KPIEmployee	  */
	public void setT_KPIEmployee_ID (int T_KPIEmployee_ID)
	{
		if (T_KPIEmployee_ID < 1) 
			set_Value (COLUMNNAME_T_KPIEmployee_ID, null);
		else 
			set_Value (COLUMNNAME_T_KPIEmployee_ID, Integer.valueOf(T_KPIEmployee_ID));
	}

	/** Get T_KPIEmployee.
		@return T_KPIEmployee	  */
	public int getT_KPIEmployee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIEmployee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_KPIKeyArea.
		@param T_KPIKeyArea_ID T_KPIKeyArea	  */
	public void setT_KPIKeyArea_ID (int T_KPIKeyArea_ID)
	{
		if (T_KPIKeyArea_ID < 1)
			 throw new IllegalArgumentException ("T_KPIKeyArea_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_KPIKeyArea_ID, Integer.valueOf(T_KPIKeyArea_ID));
	}

	/** Get T_KPIKeyArea.
		@return T_KPIKeyArea	  */
	public int getT_KPIKeyArea_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIKeyArea_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Search Key.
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

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
}
