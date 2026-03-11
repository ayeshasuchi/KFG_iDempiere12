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
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_Lab_Reagent_Sales_Line
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_Lab_Reagent_Sales_Line extends PO implements I_T_Lab_Reagent_Sales_Line, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250831L;

    /** Standard Constructor */
    public X_T_Lab_Reagent_Sales_Line (Properties ctx, int T_Lab_Reagent_Sales_Line_ID, String trxName)
    {
      super (ctx, T_Lab_Reagent_Sales_Line_ID, trxName);
      /** if (T_Lab_Reagent_Sales_Line_ID == 0)
        {
			setT_Lab_Reagent_Sales_Line_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Lab_Reagent_Sales_Line (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Lab_Reagent_Sales_Line[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_UOM getC_UOM() throws RuntimeException
    {
		return (org.compiere.model.I_C_UOM)MTable.get(getCtx(), org.compiere.model.I_C_UOM.Table_Name)
			.getPO(getC_UOM_ID(), get_TrxName());	}

	/** Set UOM.
		@param C_UOM_ID 
		Unit of Measure
	  */
	public void setC_UOM_ID (int C_UOM_ID)
	{
		if (C_UOM_ID < 1) 
			set_Value (COLUMNNAME_C_UOM_ID, null);
		else 
			set_Value (COLUMNNAME_C_UOM_ID, Integer.valueOf(C_UOM_ID));
	}

	/** Get UOM.
		@return Unit of Measure
	  */
	public int getC_UOM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_UOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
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

	/** Set quantity.
		@param quantity quantity	  */
	public void setquantity (BigDecimal quantity)
	{
		set_Value (COLUMNNAME_quantity, quantity);
	}

	/** Get quantity.
		@return quantity	  */
	public BigDecimal getquantity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_quantity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_Lab_Reagent_Sales getT_Lab_Reagent_Sales() throws RuntimeException
    {
		return (I_T_Lab_Reagent_Sales)MTable.get(getCtx(), I_T_Lab_Reagent_Sales.Table_Name)
			.getPO(getT_Lab_Reagent_Sales_ID(), get_TrxName());	}

	/** Set T_Lab_Reagent_Sales.
		@param T_Lab_Reagent_Sales_ID T_Lab_Reagent_Sales	  */
	public void setT_Lab_Reagent_Sales_ID (int T_Lab_Reagent_Sales_ID)
	{
		if (T_Lab_Reagent_Sales_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Lab_Reagent_Sales_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Lab_Reagent_Sales_ID, Integer.valueOf(T_Lab_Reagent_Sales_ID));
	}

	/** Get T_Lab_Reagent_Sales.
		@return T_Lab_Reagent_Sales	  */
	public int getT_Lab_Reagent_Sales_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Lab_Reagent_Sales_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Lab_Reagent_Sales_Line.
		@param T_Lab_Reagent_Sales_Line_ID T_Lab_Reagent_Sales_Line	  */
	public void setT_Lab_Reagent_Sales_Line_ID (int T_Lab_Reagent_Sales_Line_ID)
	{
		if (T_Lab_Reagent_Sales_Line_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Lab_Reagent_Sales_Line_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Lab_Reagent_Sales_Line_ID, Integer.valueOf(T_Lab_Reagent_Sales_Line_ID));
	}

	/** Get T_Lab_Reagent_Sales_Line.
		@return T_Lab_Reagent_Sales_Line	  */
	public int getT_Lab_Reagent_Sales_Line_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Lab_Reagent_Sales_Line_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), String.valueOf(getT_Lab_Reagent_Sales_Line_ID()));
    }

	/** Set T_Lab_Reagent_Sales_Line_UU.
		@param T_Lab_Reagent_Sales_Line_UU T_Lab_Reagent_Sales_Line_UU	  */
	public void setT_Lab_Reagent_Sales_Line_UU (String T_Lab_Reagent_Sales_Line_UU)
	{
		set_Value (COLUMNNAME_T_Lab_Reagent_Sales_Line_UU, T_Lab_Reagent_Sales_Line_UU);
	}

	/** Get T_Lab_Reagent_Sales_Line_UU.
		@return T_Lab_Reagent_Sales_Line_UU	  */
	public String getT_Lab_Reagent_Sales_Line_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_Lab_Reagent_Sales_Line_UU);
	}
}