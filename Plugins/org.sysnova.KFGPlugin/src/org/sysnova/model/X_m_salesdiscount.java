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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for m_salesdiscount
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_m_salesdiscount extends PO implements I_m_salesdiscount, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_m_salesdiscount (Properties ctx, int m_salesdiscount_ID, String trxName)
    {
      super (ctx, m_salesdiscount_ID, trxName);
      /** if (m_salesdiscount_ID == 0)
        {
			setm_salesdiscount_ID (0);
        } */
    }

    /** Load Constructor */
    public X_m_salesdiscount (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 7 - System - Client - Org 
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
      StringBuffer sb = new StringBuffer ("X_m_salesdiscount[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set after_amt.
		@param after_amt after_amt	  */
	public void setafter_amt (BigDecimal after_amt)
	{
		set_Value (COLUMNNAME_after_amt, after_amt);
	}

	/** Get after_amt.
		@return after_amt	  */
	public BigDecimal getafter_amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_after_amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set before_amt.
		@param before_amt before_amt	  */
	public void setbefore_amt (BigDecimal before_amt)
	{
		set_Value (COLUMNNAME_before_amt, before_amt);
	}

	/** Get before_amt.
		@return before_amt	  */
	public BigDecimal getbefore_amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_before_amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Order.
		@param C_Order_ID 
		Order
	  */
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1) 
			set_Value (COLUMNNAME_C_Order_ID, null);
		else 
			set_Value (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}

	/** Get Order.
		@return Order
	  */
	public int getC_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Discount Amount.
		@param DiscountAmt 
		Calculated amount of discount
	  */
	public void setDiscountAmt (BigDecimal DiscountAmt)
	{
		set_Value (COLUMNNAME_DiscountAmt, DiscountAmt);
	}

	/** Get Discount Amount.
		@return Calculated amount of discount
	  */
	public BigDecimal getDiscountAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DiscountAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set discountQty.
		@param discountQty 
		discountQty
	  */
	public void setdiscountQty (BigDecimal discountQty)
	{
		set_Value (COLUMNNAME_discountQty, discountQty);
	}

	/** Get discountQty.
		@return discountQty
	  */
	public BigDecimal getdiscountQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_discountQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set m_salesdiscount_ID.
		@param m_salesdiscount_ID 
		m_salesdiscount_ID
	  */
	public void setm_salesdiscount_ID (int m_salesdiscount_ID)
	{
		if (m_salesdiscount_ID < 1)
			 throw new IllegalArgumentException ("m_salesdiscount_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_m_salesdiscount_ID, Integer.valueOf(m_salesdiscount_ID));
	}

	/** Get m_salesdiscount_ID.
		@return m_salesdiscount_ID
	  */
	public int getm_salesdiscount_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_m_salesdiscount_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set totalSalesQty.
		@param totalSalesQty 
		totalSalesQty
	  */
	public void settotalSalesQty (BigDecimal totalSalesQty)
	{
		set_Value (COLUMNNAME_totalSalesQty, totalSalesQty);
	}

	/** Get totalSalesQty.
		@return totalSalesQty
	  */
	public BigDecimal gettotalSalesQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_totalSalesQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}