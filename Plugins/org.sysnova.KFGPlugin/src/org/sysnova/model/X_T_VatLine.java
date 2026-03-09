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

/** Generated Model for T_VatLine
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_VatLine extends PO implements I_T_VatLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_VatLine (Properties ctx, int T_VatLine_ID, String trxName)
    {
      super (ctx, T_VatLine_ID, trxName);
      /** if (T_VatLine_ID == 0)
        {
			setLine (0);
			setM_Product_ID (0);
			setProcessed (false);
// N
			setRecordLine_ID (0);
			setT_Vat_ID (0);
			setT_VatLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_VatLine (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 6 - System - Client 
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
      StringBuffer sb = new StringBuffer ("X_T_VatLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Amount.
		@param Amt 
		Amount
	  */
	public void setAmt (BigDecimal Amt)
	{
		set_Value (COLUMNNAME_Amt, Amt);
	}

	/** Get Amount.
		@return Amount
	  */
	public BigDecimal getAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Line No.
		@param Line 
		Unique line for this document
	  */
	public void setLine (int Line)
	{
		set_Value (COLUMNNAME_Line, Integer.valueOf(Line));
	}

	/** Get Line No.
		@return Unique line for this document
	  */
	public int getLine () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Line);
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

	/** Set Processed.
		@param Processed 
		The document has been processed
	  */
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed () 
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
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

	/** Set RecordLine_ID.
		@param RecordLine_ID 
		RecordLine_ID
	  */
	public void setRecordLine_ID (int RecordLine_ID)
	{
		if (RecordLine_ID < 1)
			 throw new IllegalArgumentException ("RecordLine_ID is mandatory.");
		set_Value (COLUMNNAME_RecordLine_ID, Integer.valueOf(RecordLine_ID));
	}

	/** Get RecordLine_ID.
		@return RecordLine_ID
	  */
	public int getRecordLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_RecordLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Vat.
		@param T_Vat_ID T_Vat	  */
	public void setT_Vat_ID (int T_Vat_ID)
	{
		if (T_Vat_ID < 1)
			 throw new IllegalArgumentException ("T_Vat_ID is mandatory.");
		set_Value (COLUMNNAME_T_Vat_ID, Integer.valueOf(T_Vat_ID));
	}

	/** Get T_Vat.
		@return T_Vat	  */
	public int getT_Vat_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Vat_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_VatLine.
		@param T_VatLine_ID T_VatLine	  */
	public void setT_VatLine_ID (int T_VatLine_ID)
	{
		if (T_VatLine_ID < 1)
			 throw new IllegalArgumentException ("T_VatLine_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_VatLine_ID, Integer.valueOf(T_VatLine_ID));
	}

	/** Get T_VatLine.
		@return T_VatLine	  */
	public int getT_VatLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_VatLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set VatAmt.
		@param VatAmt 
		VatAmt
	  */
	public void setVatAmt (BigDecimal VatAmt)
	{
		set_Value (COLUMNNAME_VatAmt, VatAmt);
	}

	/** Get VatAmt.
		@return VatAmt
	  */
	public BigDecimal getVatAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_VatAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}