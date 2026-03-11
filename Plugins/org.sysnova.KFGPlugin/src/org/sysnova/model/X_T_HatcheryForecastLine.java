/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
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
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_M_Product;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_HatcheryForecastLine
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS - $Id$ */
public class X_T_HatcheryForecastLine extends PO implements I_T_HatcheryForecastLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20180909L;

    /** Standard Constructor */
    public X_T_HatcheryForecastLine (Properties ctx, int T_HatcheryForecastLine_ID, String trxName)
    {
      super (ctx, T_HatcheryForecastLine_ID, trxName);
      /** if (T_HatcheryForecastLine_ID == 0)
        {
			setT_HatcheryForecast_ID (0);
			setT_HatcheryForecastLine_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HatcheryForecastLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_HatcheryForecastLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Date.
		@param Date1 
		Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1)
	{
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1 () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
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

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	public I_M_Product getM_Product() throws RuntimeException
    {
		return (I_M_Product)MTable.get(getCtx(), I_M_Product.Table_Name)
			.getPO(getM_Product_ID(), get_TrxName());	}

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

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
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

	/** Set Quantity1.
		@param Quantity1 Quantity1	  */
	public void setQuantity1 (BigDecimal Quantity1)
	{
		set_Value (COLUMNNAME_Quantity1, Quantity1);
	}

	/** Get Quantity1.
		@return Quantity1	  */
	public BigDecimal getQuantity1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Quantity1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_HatcheryForecast getT_HatcheryForecast() throws RuntimeException
    {
		return (I_T_HatcheryForecast)MTable.get(getCtx(), I_T_HatcheryForecast.Table_Name)
			.getPO(getT_HatcheryForecast_ID(), get_TrxName());	}

	/** Set T_HatcheryForecast.
		@param T_HatcheryForecast_ID T_HatcheryForecast	  */
	public void setT_HatcheryForecast_ID (int T_HatcheryForecast_ID)
	{
		if (T_HatcheryForecast_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_HatcheryForecast_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_HatcheryForecast_ID, Integer.valueOf(T_HatcheryForecast_ID));
	}

	/** Get T_HatcheryForecast.
		@return T_HatcheryForecast	  */
	public int getT_HatcheryForecast_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HatcheryForecast_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HatcheryForecastLine.
		@param T_HatcheryForecastLine_ID T_HatcheryForecastLine	  */
	public void setT_HatcheryForecastLine_ID (int T_HatcheryForecastLine_ID)
	{
		if (T_HatcheryForecastLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_HatcheryForecastLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_HatcheryForecastLine_ID, Integer.valueOf(T_HatcheryForecastLine_ID));
	}

	/** Get T_HatcheryForecastLine.
		@return T_HatcheryForecastLine	  */
	public int getT_HatcheryForecastLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HatcheryForecastLine_ID);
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