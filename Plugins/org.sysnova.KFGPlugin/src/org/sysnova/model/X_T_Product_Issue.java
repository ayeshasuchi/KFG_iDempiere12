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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_Product_Issue
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_Product_Issue extends PO implements I_T_Product_Issue, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_Product_Issue (Properties ctx, int T_Product_Issue_ID, String trxName)
    {
      super (ctx, T_Product_Issue_ID, trxName);
      /** if (T_Product_Issue_ID == 0)
        {
			setName (null);
			setT_Product_Issue_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_Product_Issue (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Product_Issue[")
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
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID)
	{

		if (M_AttributeSetInstance_ID < 1) 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, null);
		else 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, Integer.valueOf(M_AttributeSetInstance_ID));
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public int getM_AttributeSetInstance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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


	/** Set Quantity.
		@param Qty 
		Quantity
	  */
	public void setQty (BigDecimal Qty)
	{
		set_Value (COLUMNNAME_Qty, Qty);
	}

	/** Get Quantity.
		@return Quantity
	  */
	public BigDecimal getQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_ProductionData.
		@param T_ProductionData_ID T_ProductionData	  */
	public void setT_ProductionData_ID (int T_ProductionData_ID)
	{
		if (T_ProductionData_ID < 1) 
			set_Value (COLUMNNAME_T_ProductionData_ID, null);
		else 
			set_Value (COLUMNNAME_T_ProductionData_ID, Integer.valueOf(T_ProductionData_ID));
	}

	/** Get T_ProductionData.
		@return T_ProductionData	  */
	public int getT_ProductionData_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProductionData_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Product_Issue.
		@param T_Product_Issue_ID T_Product_Issue	  */
	public void setT_Product_Issue_ID (int T_Product_Issue_ID)
	{
		if (T_Product_Issue_ID < 1)
			 throw new IllegalArgumentException ("T_Product_Issue_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_Product_Issue_ID, Integer.valueOf(T_Product_Issue_ID));
	}

	/** Get T_Product_Issue.
		@return T_Product_Issue	  */
	public int getT_Product_Issue_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Product_Issue_ID);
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
	/** Set BOM_Product_ID.
	@param BOM_Product_ID BOM_Product_ID	  */
	public void setBOM_Product_ID (int BOM_Product_ID)
	{
		if (BOM_Product_ID < 1) 
			set_Value (COLUMNNAME_BOM_Product_ID, null);
		else 
			set_Value (COLUMNNAME_BOM_Product_ID, Integer.valueOf(BOM_Product_ID));
	}
	
	/** Get BOM_Product_ID.
		@return BOM_Product_ID	  */
	public int getBOM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_BOM_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}
