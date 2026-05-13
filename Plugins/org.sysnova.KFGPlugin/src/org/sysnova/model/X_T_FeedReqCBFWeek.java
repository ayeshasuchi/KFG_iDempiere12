/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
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
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for T_FeedReqCBFWeek
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_FeedReqCBFWeek extends PO implements I_T_FeedReqCBFWeek, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260129L;

    /** Standard Constructor */
    public X_T_FeedReqCBFWeek (Properties ctx, int T_FeedReqCBFWeek_ID, String trxName)
    {
      super (ctx, T_FeedReqCBFWeek_ID, trxName);
      /** if (T_FeedReqCBFWeek_ID == 0)
        {
			setT_FeedReqCBFWeek_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_FeedReqCBFWeek (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_FeedReqCBFWeek[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException
    {
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_Name)
			.getPO(getC_Period_ID(), get_TrxName());	}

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

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set T_FeedReqCBFWeek.
		@param T_FeedReqCBFWeek_ID T_FeedReqCBFWeek	  */
	public void setT_FeedReqCBFWeek_ID (int T_FeedReqCBFWeek_ID)
	{
		if (T_FeedReqCBFWeek_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_FeedReqCBFWeek_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_FeedReqCBFWeek_ID, Integer.valueOf(T_FeedReqCBFWeek_ID));
	}

	/** Get T_FeedReqCBFWeek.
		@return T_FeedReqCBFWeek	  */
	public int getT_FeedReqCBFWeek_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FeedReqCBFWeek_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_FeedReqCBFWeek_UU.
		@param T_FeedReqCBFWeek_UU T_FeedReqCBFWeek_UU	  */
	public void setT_FeedReqCBFWeek_UU (String T_FeedReqCBFWeek_UU)
	{
		set_Value (COLUMNNAME_T_FeedReqCBFWeek_UU, T_FeedReqCBFWeek_UU);
	}

	/** Get T_FeedReqCBFWeek_UU.
		@return T_FeedReqCBFWeek_UU	  */
	public String getT_FeedReqCBFWeek_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_FeedReqCBFWeek_UU);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/** Set Week1Qty.
		@param Week1Qty Week1Qty	  */
	public void setWeek1Qty (BigDecimal Week1Qty)
	{
		set_Value (COLUMNNAME_Week1Qty, Week1Qty);
	}

	/** Get Week1Qty.
		@return Week1Qty	  */
	public BigDecimal getWeek1Qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Week1Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Week2Qty.
		@param Week2Qty Week2Qty	  */
	public void setWeek2Qty (BigDecimal Week2Qty)
	{
		set_Value (COLUMNNAME_Week2Qty, Week2Qty);
	}

	/** Get Week2Qty.
		@return Week2Qty	  */
	public BigDecimal getWeek2Qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Week2Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Week3Qty.
		@param Week3Qty Week3Qty	  */
	public void setWeek3Qty (BigDecimal Week3Qty)
	{
		set_Value (COLUMNNAME_Week3Qty, Week3Qty);
	}

	/** Get Week3Qty.
		@return Week3Qty	  */
	public BigDecimal getWeek3Qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Week3Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Week4Qty.
		@param Week4Qty Week4Qty	  */
	public void setWeek4Qty (BigDecimal Week4Qty)
	{
		set_Value (COLUMNNAME_Week4Qty, Week4Qty);
	}

	/** Get Week4Qty.
		@return Week4Qty	  */
	public BigDecimal getWeek4Qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Week4Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Week5Qty.
		@param Week5Qty Week5Qty	  */
	public void setWeek5Qty (BigDecimal Week5Qty)
	{
		set_Value (COLUMNNAME_Week5Qty, Week5Qty);
	}

	/** Get Week5Qty.
		@return Week5Qty	  */
	public BigDecimal getWeek5Qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Week5Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}