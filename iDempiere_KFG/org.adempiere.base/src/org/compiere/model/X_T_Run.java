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
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;

/** Generated Model for T_Run
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_Run extends PO implements I_T_Run, I_Persistent 
{	
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_Run (Properties ctx, int T_Run_ID, String trxName)
    {
      super (ctx, T_Run_ID, trxName);
      /** if (T_Run_ID == 0)
        {
			setM_Product_ID (0);
			setProcessed (false);
// N
			setProductionQty (Env.ZERO);
// 1
			setT_Run_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Run (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 1 - Org 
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
      StringBuffer sb = new StringBuffer ("X_T_Run[")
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

	/** Set Movement Date.
		@param MovementDate 
		Date a product was moved in or out of inventory
	  */
	public void setMovementDate (Timestamp MovementDate)
	{
		set_Value (COLUMNNAME_MovementDate, MovementDate);
	}

	/** Get Movement Date.
		@return Date a product was moved in or out of inventory
	  */
	public Timestamp getMovementDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_MovementDate);
	}

	/** M_Product_ID AD_Reference_ID=211 */
	public static final int M_PRODUCT_ID_AD_Reference_ID=211;
	/** Set Product.
		@param M_Product_ID 
		Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID)
	{
		/* blocked by ayesha@19sept2023@
		if (M_Product_ID < 1)
			 throw new IllegalArgumentException ("M_Product_ID is mandatory.");
			 */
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

	/** Set Production Quantity.
		@param ProductionQty 
		Quantity of products to produce
	  */
	public void setProductionQty (BigDecimal ProductionQty)
	{
		if (ProductionQty == null)
			throw new IllegalArgumentException ("ProductionQty is mandatory.");
		set_Value (COLUMNNAME_ProductionQty, ProductionQty);
	}

	/** Get Production Quantity.
		@return Quantity of products to produce
	  */
	public BigDecimal getProductionQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ProductionQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Shift AD_Reference_ID=1000031 */
	public static final int SHIFT_AD_Reference_ID=1000039	;
	/** A = A */
	public static final String SHIFT_A = "A";
	/** B = B */
	public static final String SHIFT_B = "B";
	/** C = C */
	public static final String SHIFT_C = "C";
	/** Set Shift.
		@param Shift Shift	  */
	public void setShift (String Shift)
	{

		if (Shift == null || Shift.equals("A") || Shift.equals("B") || Shift.equals("C")); else throw new IllegalArgumentException ("Shift Invalid value - " + Shift + " - Reference_ID=1000031 - A - B - C");
		if (Shift != null && Shift.length() > 2)
		{
			log.warning("Length > 2 - truncated");
			Shift = Shift.substring(0, 2);
		}
		set_Value (COLUMNNAME_Shift, Shift);
	}

	/** Get Shift.
		@return Shift	  */
	public String getShift () 
	{
		return (String)get_Value(COLUMNNAME_Shift);
	}

	/** Set Run.
		@param T_Run_ID Run	  */
	public void setT_Run_ID (int T_Run_ID)
	{
		if (T_Run_ID < 1)
			 throw new IllegalArgumentException ("T_Run_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_Run_ID, Integer.valueOf(T_Run_ID));
	}

	/** Get Run.
		@return Run	  */
	public int getT_Run_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Run_ID);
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

		if (Value != null && Value.length() > 15)
		{
			log.warning("Length > 15 - truncated");
			Value = Value.substring(0, 15);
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
	
	//============Added by Shusmita on 03-01-2019
	
	/** Set Type.
	@param Type 
	 */
	public void setType (String Type)
	{
	
		if (Type != null && Type.length() > 20)
		{
			log.warning("Length > 20 - truncated");
			Type = Type.substring(0, 20);
		}
		set_Value (COLUMNNAME_Type, Type);
	}
	
	/** Get Type.
		@return Type
	  */
	public String getType () 
	{
		return (String)get_Value(COLUMNNAME_Type);
	}
	
	/* by ayesha @19Sept2023@
	 * 
	 */

	/** Set pcode.
		@param pcode pcode	  */
	public void setpcode (String pcode)
	{
		set_Value (COLUMNNAME_pcode, pcode);
	}

	/** Get pcode.
		@return pcode	  */
	public String getpcode () 
	{
		return (String)get_Value(COLUMNNAME_pcode);
	}
	//end
}
