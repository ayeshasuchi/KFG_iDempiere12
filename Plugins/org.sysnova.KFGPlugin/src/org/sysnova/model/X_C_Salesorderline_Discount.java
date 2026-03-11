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
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_C_BPartner;
import org.compiere.model.I_C_Order;
import org.compiere.model.I_M_DiscountSchema;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for C_Salesorderline_Discount_ID()s
 *  @author Mishu (written)
 *  @date   25 june 2008 
 *  @version Release 3.4.0s - $Id$ */
public class X_C_Salesorderline_Discount extends PO implements I_C_Salesorderline_Discount, I_Persistent 
{

	private static final long serialVersionUID = 1L;


	/** Standard Constructor */
	public X_C_Salesorderline_Discount (Properties ctx, int C_Salesorderline_Discount_ID, String trxName)
    {
		super (ctx, C_Salesorderline_Discount_ID, trxName);
    }

    /** Load Constructor */
    public X_C_Salesorderline_Discount (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_C_Salesorderline_Discount_ID()[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public I_M_DiscountSchema getM_DiscountSchema() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_DiscountSchema.Table_Name);
        I_M_DiscountSchema result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_DiscountSchema)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_DiscountSchema_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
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


	/** Set Discount Schema.
		@param M_DiscountSchema_ID 
		Schema to calculate the trade discount percentage
	  */
	public void setM_DiscountSchema_ID (int M_DiscountSchema_ID)
	{
//		if (M_DiscountSchema_ID < 1)
//			 throw new IllegalArgumentException ("M_DiscountSchema_ID is mandatory.");
//		set_ValueNoCheck (COLUMNNAME_M_DiscountSchema_ID, Integer.valueOf(M_DiscountSchema_ID));
		set_Value (COLUMNNAME_M_DiscountSchema_ID, M_DiscountSchema_ID);
	}

	/** Get Discount Schema.
		@return Schema to calculate the trade discount percentage
	  */
	public int getM_DiscountSchema_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_DiscountSchema_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Sequence.
		@param SeqNo 
		Method of ordering records; lowest number comes first
	  */
//	public void setSeqNo (int SeqNo)
//	{
//		set_Value (COLUMNNAME_SeqNo, Integer.valueOf(SeqNo));
//	}

	/** Get Sequence.
		@return Method of ordering records; lowest number comes first
	  */
//	public int getSeqNo () 
//	{
//		Integer ii = (Integer)get_Value(COLUMNNAME_SeqNo);
//		if (ii == null)
//			 return 0;
//		return ii.intValue();
//	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
//    public KeyNamePair getKeyNamePair() 
//    {
//        return new KeyNamePair(get_ID(), String.valueOf(getSeqNo()));
//    }

    /** get C_Salesorderline_Discount_ID */
	public int getC_Salesorderline_Discount_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Salesorderline_Discount_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Discount setC_Salesorderline_Discount_ID
	@param setC_Salesorderline_Discount_ID 
  */
	public void setC_Salesorderline_Discount_ID(int C_Salesorderline_Discount_ID) 
	{
		if (C_Salesorderline_Discount_ID < 1)
			 throw new IllegalArgumentException ("C_Salesorderline_Discount_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_C_Salesorderline_Discount_ID, Integer.valueOf(C_Salesorderline_Discount_ID));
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

	
	public I_C_Order getC_Order() throws Exception {
        Class<?> clazz = MTable.getClass(I_C_Order.Table_Name);
        I_C_Order result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_Order)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_Order_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
	}

	
	public int getC_OrderLine_ID() 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_OrderLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public void setC_OrderLine_ID(int C_OrderLine_ID) 
	{
		if (C_OrderLine_ID < 1)
			 throw new IllegalArgumentException ("C_OrderLine_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_C_OrderLine_ID, Integer.valueOf(C_OrderLine_ID));
	}

	
	public int getC_Order_ID() 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public void setC_Order_ID(int C_Order_ID) 
	{
		if (C_Order_ID < 1)
			 throw new IllegalArgumentException ("C_Order_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}
	
	
	/** Set before_amt.
	@param  before_amt.
	 */
	public void setBefore_amt(String before_amt)
	{
		set_Value (COLUMNNAME_before_amt, before_amt);
	}
	
	/** Get before_amt
		@return before_amt.
	  */
	public String getBefore_amt() 
	{
		return (String)get_Value(COLUMNNAME_before_amt);
	}

	
	/** Set after_amt.
	@param  after_amt.
	 */
	public void setAfter_amt(String after_amt)
	{
		set_Value (COLUMNNAME_after_amt, after_amt);
	}
	
	/** Get after_amt
		@return after_amt.
	  */
	public String getAfter_amt() 
	{
		return (String)get_Value(COLUMNNAME_after_amt);
	}
	
	/** Set after_qty.
	@param  after_qty.
	 */
	public void setAfter_qty(String after_qty)
	{
		set_Value (COLUMNNAME_after_qty, after_qty);
	}
	
	/** Get after_qty
		@return after_qty
	  */
	public String getAfter_qty() 
	{
		return (String)get_Value(COLUMNNAME_after_qty);
	}
	

	/** Set ds_origination.
	@param  ds_origination.
	 */
	public void setDiscointOrigination(String ds_origination)
	{
		set_Value (COLUMNNAME_ds_origination, ds_origination);
	}
	
	/** Get ds_origination
		@return ds_origination
	  */
	public String getDiscointOrigination() 
	{
		return (String)get_Value(COLUMNNAME_ds_origination);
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
	
}