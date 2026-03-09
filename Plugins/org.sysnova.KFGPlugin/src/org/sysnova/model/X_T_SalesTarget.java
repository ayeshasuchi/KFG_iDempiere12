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

/** Generated Model for T_SalesTarget
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_SalesTarget extends PO implements I_T_SalesTarget, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_SalesTarget (Properties ctx, int T_SalesTarget_ID, String trxName)
    {
      super (ctx, T_SalesTarget_ID, trxName);
      /** if (T_SalesTarget_ID == 0)
        {
			setT_SalesTarget_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_SalesTarget (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_SalesTarget[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set broilertarget.
		@param broilertarget broilertarget	  */
	public void setBroilerTarget (BigDecimal broilertarget)
	{
		set_Value (COLUMNNAME_BroilerTarget, broilertarget);
	}

	/** Get broilertarget.
		@return broilertarget	  */
	public BigDecimal getBroilerTarget () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BroilerTarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** copyperiod_id AD_Reference_ID=275 */
	public static final int COPYPERIOD_ID_AD_Reference_ID=275;
	/** Set copyperiod_id.
		@param copyperiod_id copyperiod_id	  */
	public void setcopyPeriod_ID (int copyperiod_id)
	{
		set_Value (COLUMNNAME_copyPeriod_ID, Integer.valueOf(copyperiod_id));
	}

	/** Get copyperiod_id.
		@return copyperiod_id	  */
	public int getcopyPeriod_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_copyPeriod_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_C_Period getC_Period() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_Period.Table_Name);
        I_C_Period result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_Period)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_Period_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Period.
		@param C_Period_ID 
		Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1) 
			set_Value (COLUMNNAME_C_Period_ID, null);
		else 
			set_Value (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_C_SalesRegion getC_SalesRegion() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_SalesRegion.Table_Name);
        I_C_SalesRegion result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_SalesRegion)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_SalesRegion_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Sales Region.
		@param C_SalesRegion_ID 
		Sales coverage region
	  */
	public void setC_SalesRegion_ID (int C_SalesRegion_ID)
	{
		if (C_SalesRegion_ID < 1) 
			set_Value (COLUMNNAME_C_SalesRegion_ID, null);
		else 
			set_Value (COLUMNNAME_C_SalesRegion_ID, Integer.valueOf(C_SalesRegion_ID));
	}

	/** Get Sales Region.
		@return Sales coverage region
	  */
	public int getC_SalesRegion_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_SalesRegion_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set fishtarget.
		@param fishtarget fishtarget	  */
	public void setfishTarget (BigDecimal fishtarget)
	{
		set_Value (COLUMNNAME_fishTarget, fishtarget);
	}

	/** Get fishtarget.
		@return fishtarget	  */
	public BigDecimal getfishTarget () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_fishTarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set layertarget.
		@param layertarget layertarget	  */
	public void setlayerTarget (BigDecimal layertarget)
	{
		set_Value (COLUMNNAME_layerTarget, layertarget);
	}

	/** Get layertarget.
		@return layertarget	  */
	public BigDecimal getlayerTarget () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_layerTarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_SalesTarget.
		@param T_SalesTarget_ID T_SalesTarget	  */
	public void setT_SalesTarget_ID (int T_SalesTarget_ID)
	{
		if (T_SalesTarget_ID < 1)
			 throw new IllegalArgumentException ("T_SalesTarget_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_SalesTarget_ID, Integer.valueOf(T_SalesTarget_ID));
	}

	/** Get T_SalesTarget.
		@return T_SalesTarget	  */
	public int getT_SalesTarget_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_SalesTarget_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_T_SupervisorAssignment getT_SupervisorAssignment() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_T_SupervisorAssignment.Table_Name);
        I_T_SupervisorAssignment result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_T_SupervisorAssignment)constructor.newInstance(new Object[] {getCtx(), new Integer(getT_SupervisorAssignment_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set T_SupervisorAssignment_ID.
		@param T_SupervisorAssignment_ID T_SupervisorAssignment_ID	  */
	public void setT_SupervisorAssignment_ID (int T_SupervisorAssignment_ID)
	{
		if (T_SupervisorAssignment_ID < 1) 
			set_Value (COLUMNNAME_T_SupervisorAssignment_ID, null);
		else 
			set_Value (COLUMNNAME_T_SupervisorAssignment_ID, Integer.valueOf(T_SupervisorAssignment_ID));
	}

	/** Get T_SupervisorAssignment_ID.
		@return T_SupervisorAssignment_ID	  */
	public int getT_SupervisorAssignment_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_SupervisorAssignment_ID);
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

	//===========Added by Ayesha
	@Override
	public void setcattlefeedtarget(BigDecimal cattlefeedtarget) {
		set_Value (COLUMNNAME_cattlefeedtarget, cattlefeedtarget);
		
	}

	@Override
	public BigDecimal getcattlefeedtarget() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_cattlefeedtarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//end
	
	//===========Added by Priyanka
	@Override
	public void setfertilizertarget(BigDecimal fertilizertarget) {
		set_Value (COLUMNNAME_fertilizertarget, fertilizertarget);
		
	}

	@Override
	public BigDecimal getfertilizertarget() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_fertilizertarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//end
	
	//===========Added by Shusmita on 17-12-2022
	@Override
	public void setduckFeedTarget(BigDecimal duckFeedTarget) {
		set_Value (COLUMNNAME_duckFeedTarget, duckFeedTarget);
		
	}

	@Override
	public BigDecimal getduckFeedTarget() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_duckFeedTarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//end
}
