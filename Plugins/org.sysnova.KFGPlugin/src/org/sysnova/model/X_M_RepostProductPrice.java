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

/** Generated Model for M_RepostProductPrice
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_M_RepostProductPrice extends PO implements I_M_RepostProductPrice, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_M_RepostProductPrice (Properties ctx, int M_RepostProductPrice_ID, String trxName)
    {
      super (ctx, M_RepostProductPrice_ID, trxName);
      /** if (M_RepostProductPrice_ID == 0)
        {
			setM_RepostProductPrice_ID (0);
        } */
    }

    /** Load Constructor */
    public X_M_RepostProductPrice (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_M_RepostProductPrice[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Year.
		@param CalendarYear 
		Calendar Year
	  */
	public void setCalendarYear (int CalendarYear)
	{
		set_Value (COLUMNNAME_CalendarYear, Integer.valueOf(CalendarYear));
	}

	/** Get Year.
		@return Calendar Year
	  */
	public int getCalendarYear () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_CalendarYear);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Invoice Price.
		@param InvoicePrice 
		Unit price to be invoiced or 0 for default price
	  */
	public void setInvoicePrice (BigDecimal InvoicePrice)
	{
		set_Value (COLUMNNAME_InvoicePrice, InvoicePrice);
	}

	/** Get Invoice Price.
		@return Unit price to be invoiced or 0 for default price
	  */
	public BigDecimal getInvoicePrice () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_InvoicePrice);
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

	/** Set M_RepostProductPrice.
		@param M_RepostProductPrice_ID M_RepostProductPrice	  */
	public void setM_RepostProductPrice_ID (int M_RepostProductPrice_ID)
	{
		if (M_RepostProductPrice_ID < 1)
			 throw new IllegalArgumentException ("M_RepostProductPrice_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_M_RepostProductPrice_ID, Integer.valueOf(M_RepostProductPrice_ID));
	}

	/** Get M_RepostProductPrice.
		@return M_RepostProductPrice	  */
	public int getM_RepostProductPrice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_RepostProductPrice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Percent.
		@param Percent 
		Percentage
	  */
	public void setPercent (BigDecimal Percent)
	{
		set_Value (COLUMNNAME_Percent, Percent);
	}

	/** Get Percent.
		@return Percentage
	  */
	public BigDecimal getPercent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Percent);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set List Price.
		@param PriceList 
		List Price
	  */
	public void setPriceList (BigDecimal PriceList)
	{
		set_Value (COLUMNNAME_PriceList, PriceList);
	}

	/** Get List Price.
		@return List Price
	  */
	public BigDecimal getPriceList () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PriceList);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}