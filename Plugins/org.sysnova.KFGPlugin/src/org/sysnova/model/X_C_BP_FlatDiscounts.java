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

import org.compiere.model.I_C_BPartner;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for C_BP_Discounts
 *  @author Muntasim (written)
 *  @date   03 Jan 2010 
 *  @version Release 3.4.0s - $Id$ */
public class X_C_BP_FlatDiscounts extends PO implements I_C_BP_FlatDiscounts, I_Persistent 
{

	/**
	 *
	 */

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;


	/** Standard Constructor */
    //public X_C_BP_Discounts (Properties ctx, int M_DiscountSchemaBreak_ID, String trxName)
	//public X_C_BP_Discounts (Properties ctx,String trxName)
	public X_C_BP_FlatDiscounts (Properties ctx, int C_BP_Discounts_ID, String trxName)
    {
      //super (ctx, M_DiscountSchemaBreak_ID, trxName);
		super (ctx, C_BP_Discounts_ID, trxName);
    }

    /** Load Constructor */
    public X_C_BP_FlatDiscounts (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_C_BP_Discounts[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Business Partner .
	@param C_BPartner_ID 
	Identifies a Business Partner
  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1)
			 throw new IllegalArgumentException ("C_BPartner_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

/** Get Business Partner .
	@return Identifies a Business Partner
  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


    /** get C_BP_Discounts_ID */
	public int getC_BP_FlatDiscounts_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BP_Flatdiscounts_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();

	}

	/** Set Discount setC_BP_Discounts_ID
	@param setC_BP_Discounts_ID 
  */
	public void setC_BP_FlatDiscounts_ID(int C_BP_FlatDiscounts_ID) {
		if (C_BP_FlatDiscounts_ID < 1)
			 throw new IllegalArgumentException ("C_BP_Discounts_ID_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_C_BP_Flatdiscounts_ID, Integer.valueOf(COLUMNNAME_C_BP_Flatdiscounts_ID));

		
	}

	
	public I_C_BPartner getC_BPartner() throws Exception {
        Class<?> clazz = MTable.getClass(I_C_BPartner.Table_Name);
        I_C_BPartner result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_BPartner)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_BPartner_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
	}
	
	/** Set Flat Discount %.
	@param FlatDiscount 
	Flat discount percentage 
  */
public void setFlatDiscount (BigDecimal FlatDiscount)
{
	set_Value (COLUMNNAME_FlatDiscount, FlatDiscount);
}

/** Get Flat Discount %.
	@return Flat discount percentage 
  */
public BigDecimal getFlatDiscount () 
{
	BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FlatDiscount);
	if (bd == null)
		 return Env.ZERO;
	return bd;
}

///////////////// Muntasim 281208
/** Set Percent based.
@param IsPercentBased 
 discount   based on Percent
*/
public void setIsPercentBased (boolean IsPercentBased)
{
set_Value (COLUMNNAME_IsPercentBased, Boolean.valueOf(IsPercentBased));
}

/** Get Percent based.
@return  discount   based on Percent
*/
public boolean isPercentBased () 
{
Object oo = get_Value(COLUMNNAME_IsPercentBased);
if (oo != null) 
{
	 if (oo instanceof Boolean) 
		 return ((Boolean)oo).booleanValue(); 
	return "Y".equals(oo);
}
return false;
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


/** Set Warehouse.
@param M_Warehouse_ID 
Storage Warehouse and Service Point
*/
public void setM_Warehouse_ID (int M_Warehouse_ID)
{
if (M_Warehouse_ID < 1)
	 throw new IllegalArgumentException ("M_Warehouse_ID is mandatory.");
set_ValueNoCheck (COLUMNNAME_M_Warehouse_ID, Integer.valueOf(M_Warehouse_ID));
}

/** Get Warehouse.
@return Storage Warehouse and Service Point
*/
public int getM_Warehouse_ID () 
{
Integer ii = (Integer)get_Value(COLUMNNAME_M_Warehouse_ID);
if (ii == null)
	 return 0;
return ii.intValue();
}

}