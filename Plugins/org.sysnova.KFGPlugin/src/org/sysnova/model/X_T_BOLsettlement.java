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

/** Generated Model for T_BOLsettlement
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_BOLsettlement extends PO implements I_T_BOLsettlement, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_BOLsettlement (Properties ctx, int T_BOLsettlement_ID, String trxName)
    {
      super (ctx, T_BOLsettlement_ID, trxName);
      /** if (T_BOLsettlement_ID == 0)
        {
			setC_InvoiceLine_ID (0);
			setC_OrderLine_ID (0);
			sett_bolsettlement_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_BOLsettlement (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_BOLsettlement[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public I_C_InvoiceLine getC_InvoiceLine() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_InvoiceLine.Table_Name);
        I_C_InvoiceLine result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_InvoiceLine)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_InvoiceLine_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Invoice Line.
		@param C_InvoiceLine_ID 
		Invoice Detail Line
	  */
	public void setC_InvoiceLine_ID (int C_InvoiceLine_ID)
	{
		if (C_InvoiceLine_ID < 1)
			 throw new IllegalArgumentException ("C_InvoiceLine_ID is mandatory.");
		set_Value (COLUMNNAME_C_InvoiceLine_ID, Integer.valueOf(C_InvoiceLine_ID));
	}

	/** Get Invoice Line.
		@return Invoice Detail Line
	  */
	public int getC_InvoiceLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_InvoiceLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_C_OrderLine getC_OrderLine() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_OrderLine.Table_Name);
        I_C_OrderLine result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_OrderLine)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_OrderLine_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Sales Order Line.
		@param C_OrderLine_ID 
		Sales Order Line
	  */
	public void setC_OrderLine_ID (int C_OrderLine_ID)
	{
		if (C_OrderLine_ID < 1)
			 throw new IllegalArgumentException ("C_OrderLine_ID is mandatory.");
		set_Value (COLUMNNAME_C_OrderLine_ID, Integer.valueOf(C_OrderLine_ID));
	}

	/** Get Sales Order Line.
		@return Sales Order Line
	  */
	public int getC_OrderLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_OrderLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set elementamt.
		@param elementamt elementamt	  */
	public void setelementamt (BigDecimal elementamt)
	{
		set_Value (COLUMNNAME_elementamt, elementamt);
	}

	/** Get elementamt.
		@return elementamt	  */
	public BigDecimal getelementamt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_elementamt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set invamt.
		@param invamt invamt	  */
	public void setinvamt (BigDecimal invamt)
	{
		set_Value (COLUMNNAME_invamt, invamt);
	}

	/** Get invamt.
		@return invamt	  */
	public BigDecimal getinvamt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_invamt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_M_Product getM_Product() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_Product.Table_Name);
        I_M_Product result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Product)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_Product_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Product.
		@param M_Product_ID 
		Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID)
	{
		if (M_Product_ID < 1) 
			set_Value (COLUMNNAME_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Rule Type.
		@param RuleType Rule Type	  */
	public void setRuleType (String RuleType)
	{

		if (RuleType != null && RuleType.length() > 50)
		{
			log.warning("Length > 50 - truncated");
			RuleType = RuleType.substring(0, 50);
		}
		set_Value (COLUMNNAME_RuleType, RuleType);
	}

	/** Get Rule Type.
		@return Rule Type	  */
	public String getRuleType () 
	{
		return (String)get_Value(COLUMNNAME_RuleType);
	}

	/** Set t_bolsettlement.
		@param t_bolsettlement_ID t_bolsettlement	  */
	public void sett_bolsettlement_ID (int t_bolsettlement_ID)
	{
		if (t_bolsettlement_ID < 1)
			 throw new IllegalArgumentException ("t_bolsettlement_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_t_bolsettlement_ID, Integer.valueOf(t_bolsettlement_ID));
	}

	/** Get t_bolsettlement.
		@return t_bolsettlement	  */
	public int gett_bolsettlement_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_t_bolsettlement_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	public I_T_Inv getT_Inv() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_T_Inv.Table_Name);
        I_T_Inv result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_T_Inv)constructor.newInstance(new Object[] {getCtx(), new Integer(getT_Inv_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Sales Order Line.
		@param C_OrderLine_ID 
		Sales Order Line
	  */
	public void setT_Inv_ID (int T_Inv_ID)
	{
		if (T_Inv_ID < 1)
			 throw new IllegalArgumentException ("T_Inv_ID is mandatory.");
		set_Value (COLUMNNAME_T_Inv_ID, Integer.valueOf(T_Inv_ID));
	}

	/** Get Sales Order Line.
		@return Sales Order Line
	  */
	public int getT_Inv_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Inv_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public void setIsCalculated (boolean IsCalculated)
	{
		set_ValueNoCheck (COLUMNNAME_IsCalculated, Boolean.valueOf(IsCalculated));
	}

	/** Get Approved.
		@return Indicates if this document requires approval
	  */
	public boolean IsCalculated () 
	{
		Object oo = get_Value(COLUMNNAME_IsCalculated);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
}