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

/** Generated Model for T_LcProvision
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_LcProvision extends PO implements I_T_LcProvision, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_LcProvision (Properties ctx, int T_LcProvision_ID, String trxName)
    {
      super (ctx, T_LcProvision_ID, trxName);
      /** if (T_LcProvision_ID == 0)
        {
			setM_Product_ID (0);
			setT_Inv_ID (0);
			setT_LcProvision_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_LcProvision (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_LcProvision[")
        .append(get_ID()).append("]");
      return sb.toString();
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
			 throw new IllegalArgumentException ("M_Product_ID is mandatory.");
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

	/** Set Note.
		@param Note 
		Optional additional user defined information
	  */
	public void setNote (String Note)
	{

		if (Note != null && Note.length() > 1000)
		{
			log.warning("Length > 1000 - truncated");
			Note = Note.substring(0, 1000);
		}
		set_Value (COLUMNNAME_Note, Note);
	}

	/** Get Note.
		@return Optional additional user defined information
	  */
	public String getNote () 
	{
		return (String)get_Value(COLUMNNAME_Note);
	}

	/** Set Provision Amount.
		@param ProvAmt Provision Amount	  */
	public void setProvAmt (BigDecimal ProvAmt)
	{
		set_Value (COLUMNNAME_ProvAmt, ProvAmt);
	}

	/** Get Provision Amount.
		@return Provision Amount	  */
	public BigDecimal getProvAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ProvAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** T_Inv_ID AD_Reference_ID=1000114 */
	//public static final int T_Inv_ID_AD_Reference_ID=1000114;
	/** Set T_Lc.
		@param T_Inv_ID T_Lc	  */
	public void setT_Inv_ID (int T_Inv_ID)
	{
		if (T_Inv_ID < 1)
			 throw new IllegalArgumentException ("T_Inv_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_Inv_ID, Integer.valueOf(T_Inv_ID));
	}

	/** Get T_Lc.
		@return T_Lc	  */
	public int getT_Inv_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Inv_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_LcProvision.
		@param T_LcProvision_ID T_LcProvision	  */
	public void setT_LcProvision_ID (int T_LcProvision_ID)
	{
		if (T_LcProvision_ID < 1)
			 throw new IllegalArgumentException ("T_LcProvision_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_LcProvision_ID, Integer.valueOf(T_LcProvision_ID));
	}

	/** Get T_LcProvision.
		@return T_LcProvision	  */
	public int getT_LcProvision_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_LcProvision_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public void setM_ServiceProduct_ID (int M_ServiceProduct_ID)
	{
		if (M_ServiceProduct_ID < 1)
			 throw new IllegalArgumentException ("M_ServiceProduct_ID is mandatory.");
		set_Value (COLUMNNAME_M_ServiceProduct_ID, Integer.valueOf(M_ServiceProduct_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_ServiceProduct_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_ServiceProduct_ID);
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
