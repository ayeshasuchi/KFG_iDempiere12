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

/** Generated Model for T_Amortization
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_Amortization extends PO implements I_T_Amortization, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_Amortization (Properties ctx, int T_Amortization_ID, String trxName)
    {
      super (ctx, T_Amortization_ID, trxName);
      /** if (T_Amortization_ID == 0)
        {
			setT_Amortization_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Amortization (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Amortization[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Age.
	@param Age 
	Age
  */
public void setAge (BigDecimal Age)
{
	set_Value (COLUMNNAME_Age, Age);
}

/** Get Age.
	@return Age
  */
public BigDecimal getAge () 
{
	BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Age);
	if (bd == null)
		 return Env.ZERO;
	return bd;
}

/** Set Cost.
	@param Cost 
	Cost information
  */
public void setCost (BigDecimal Cost)
{
	set_Value (COLUMNNAME_Cost, Cost);
}

/** Get Cost.
	@return Cost information
  */
public BigDecimal getCost () 
{
	BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Cost);
	if (bd == null)
		 return Env.ZERO;
	return bd;
}

	/** Set Attribute Set Instance.
		@param M_AttributeSetInstance_ID 
		Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID)
	{
		if (M_AttributeSetInstance_ID < 1) 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, null);
		else 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, Integer.valueOf(M_AttributeSetInstance_ID));
	}

	/** Get Attribute Set Instance.
		@return Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_M_Locator getM_Locator() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_Locator.Table_Name);
        I_M_Locator result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Locator)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_Locator_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Locator.
		@param M_Locator_ID 
		Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1) 
			set_Value (COLUMNNAME_M_Locator_ID, null);
		else 
			set_Value (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
	}

	/** Get Locator.
		@return Warehouse Locator
	  */
	public int getM_Locator_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Number Of Days.
		@param NumberOfDays Number Of Days	  */
	public void setNumberOfDays (BigDecimal NumberOfDays)
	{
		set_Value (COLUMNNAME_NumberOfDays, NumberOfDays);
	}

	/** Get Number Of Days.
		@return Number Of Days	  */
	public BigDecimal getNumberOfDays () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_NumberOfDays);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_Amortization.
		@param T_Amortization_ID T_Amortization	  */
	public void setT_Amortization_ID (int T_Amortization_ID)
	{
		if (T_Amortization_ID < 1)
			 throw new IllegalArgumentException ("T_Amortization_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_Amortization_ID, Integer.valueOf(T_Amortization_ID));
	}

	/** Get T_Amortization.
		@return T_Amortization	  */
	public int getT_Amortization_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Amortization_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}