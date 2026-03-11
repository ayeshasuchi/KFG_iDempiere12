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
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_ChallanLine_InvoiceLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ChallanLine_InvoiceLine extends PO implements I_T_ChallanLine_InvoiceLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20221016L;

    /** Standard Constructor */
    public X_T_ChallanLine_InvoiceLine (Properties ctx, int T_ChallanLine_InvoiceLine_ID, String trxName)
    {
      super (ctx, T_ChallanLine_InvoiceLine_ID, trxName);
      /** if (T_ChallanLine_InvoiceLine_ID == 0)
        {
			setT_ChallanLine_InvoiceLine_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ChallanLine_InvoiceLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ChallanLine_InvoiceLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_InvoiceLine getC_InvoiceLine() throws RuntimeException
    {
		return (org.compiere.model.I_C_InvoiceLine)MTable.get(getCtx(), org.compiere.model.I_C_InvoiceLine.Table_Name)
			.getPO(getC_InvoiceLine_ID(), get_TrxName());	}

	/** Set Invoice Line.
		@param C_InvoiceLine_ID 
		Invoice Detail Line
	  */
	public void setC_InvoiceLine_ID (int C_InvoiceLine_ID)
	{
		if (C_InvoiceLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_InvoiceLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_InvoiceLine_ID, Integer.valueOf(C_InvoiceLine_ID));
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

	/** Set Line Amount.
		@param LineNetAmt 
		Line Extended Amount (Quantity * Actual Price) without Freight and Charges
	  */
	public void setLineNetAmt (BigDecimal LineNetAmt)
	{
		set_ValueNoCheck (COLUMNNAME_LineNetAmt, LineNetAmt);
	}

	/** Get Line Amount.
		@return Line Extended Amount (Quantity * Actual Price) without Freight and Charges
	  */
	public BigDecimal getLineNetAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LineNetAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Tax Amount.
		@param TaxAmt 
		Tax Amount for a document
	  */
	public void setTaxAmt (BigDecimal TaxAmt)
	{
		set_ValueNoCheck (COLUMNNAME_TaxAmt, TaxAmt);
	}

	/** Get Tax Amount.
		@return Tax Amount for a document
	  */
	public BigDecimal getTaxAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TaxAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_ChallanLine getT_ChallanLine() throws RuntimeException
    {
		return (I_T_ChallanLine)MTable.get(getCtx(), I_T_ChallanLine.Table_Name)
			.getPO(getT_ChallanLine_ID(), get_TrxName());	}

	/** Set T_ChallanLine.
		@param T_ChallanLine_ID T_ChallanLine	  */
	public void setT_ChallanLine_ID (int T_ChallanLine_ID)
	{
		if (T_ChallanLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ChallanLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ChallanLine_ID, Integer.valueOf(T_ChallanLine_ID));
	}

	/** Get T_ChallanLine.
		@return T_ChallanLine	  */
	public int getT_ChallanLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ChallanLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ChallanLine_InvoiceLine.
		@param T_ChallanLine_InvoiceLine_ID T_ChallanLine_InvoiceLine	  */
	public void setT_ChallanLine_InvoiceLine_ID (int T_ChallanLine_InvoiceLine_ID)
	{
		if (T_ChallanLine_InvoiceLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ChallanLine_InvoiceLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ChallanLine_InvoiceLine_ID, Integer.valueOf(T_ChallanLine_InvoiceLine_ID));
	}

	/** Get T_ChallanLine_InvoiceLine.
		@return T_ChallanLine_InvoiceLine	  */
	public int getT_ChallanLine_InvoiceLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ChallanLine_InvoiceLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ChallanLine_InvoiceLine_UU.
		@param T_ChallanLine_InvoiceLine_UU T_ChallanLine_InvoiceLine_UU	  */
	public void setT_ChallanLine_InvoiceLine_UU (String T_ChallanLine_InvoiceLine_UU)
	{
		set_Value (COLUMNNAME_T_ChallanLine_InvoiceLine_UU, T_ChallanLine_InvoiceLine_UU);
	}

	/** Get T_ChallanLine_InvoiceLine_UU.
		@return T_ChallanLine_InvoiceLine_UU	  */
	public String getT_ChallanLine_InvoiceLine_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ChallanLine_InvoiceLine_UU);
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