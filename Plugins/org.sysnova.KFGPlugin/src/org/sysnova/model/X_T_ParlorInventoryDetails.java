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
package org.sysnova.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.util.Env;
import org.compiere.model.I_M_Product;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_ParlorInventoryDetails
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_ParlorInventoryDetails extends PO implements I_T_ParlorInventoryDetails, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_ParlorInventoryDetails (Properties ctx, int T_ParlorInventoryDetails_ID, String trxName)
    {
      super (ctx, T_ParlorInventoryDetails_ID, trxName);
      /** if (T_ParlorInventoryDetails_ID == 0)
        {
			setM_Product_ID (0);
			setT_ParlorInventoryDetails_ID (0);
			setT_ParlorInventory_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_ParlorInventoryDetails (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ParlorInventoryDetails[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set AvailableQty.
		@param AvailableQty AvailableQty	  */
	public void setAvailableQty (BigDecimal AvailableQty)
	{
		set_Value (COLUMNNAME_AvailableQty, AvailableQty);
	}

	/** Get AvailableQty.
		@return AvailableQty	  */
	public BigDecimal getAvailableQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AvailableQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Difference.
		@param DifferenceQty 
		Difference Quantity
	  */
	public void setDifferenceQty (BigDecimal DifferenceQty)
	{
		set_Value (COLUMNNAME_DifferenceQty, DifferenceQty);
	}

	/** Get Difference.
		@return Difference Quantity
	  */
	public BigDecimal getDifferenceQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DifferenceQty);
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

	/** Set ToDateQty.
		@param ToDateQty ToDateQty	  */
	public void setToDateQty (BigDecimal ToDateQty)
	{
		set_Value (COLUMNNAME_ToDateQty, ToDateQty);
	}

	/** Get ToDateQty.
		@return ToDateQty	  */
	public BigDecimal getToDateQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ToDateQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_ParlorInventoryDetails.
		@param T_ParlorInventoryDetails_ID T_ParlorInventoryDetails	  */
	public void setT_ParlorInventoryDetails_ID (int T_ParlorInventoryDetails_ID)
	{
		if (T_ParlorInventoryDetails_ID < 1)
			 throw new IllegalArgumentException ("T_ParlorInventoryDetails_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_ParlorInventoryDetails_ID, Integer.valueOf(T_ParlorInventoryDetails_ID));
	}

	/** Get T_ParlorInventoryDetails.
		@return T_ParlorInventoryDetails	  */
	public int getT_ParlorInventoryDetails_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ParlorInventoryDetails_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_T_ParlorInventory getT_ParlorInventory() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_T_ParlorInventory.Table_Name);
        I_T_ParlorInventory result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_T_ParlorInventory)constructor.newInstance(new Object[] {getCtx(), new Integer(getT_ParlorInventory_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set T_ParlorInventory.
		@param T_ParlorInventory_ID T_ParlorInventory	  */
	public void setT_ParlorInventory_ID (int T_ParlorInventory_ID)
	{
		if (T_ParlorInventory_ID < 1)
			 throw new IllegalArgumentException ("T_ParlorInventory_ID is mandatory.");
		set_Value (COLUMNNAME_T_ParlorInventory_ID, Integer.valueOf(T_ParlorInventory_ID));
	}

	/** Get T_ParlorInventory.
		@return T_ParlorInventory	  */
	public int getT_ParlorInventory_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ParlorInventory_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}