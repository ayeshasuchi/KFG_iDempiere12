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
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.I_C_Order;
import org.compiere.model.I_M_Product;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for LT_Receiving
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_LT_Receiving extends PO implements I_LT_Receiving, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_LT_Receiving (Properties ctx, int LT_Receiving_ID, String trxName)
    {
      super (ctx, LT_Receiving_ID, trxName);
      /** if (LT_Receiving_ID == 0)
        {
			setC_Order_ID (0);
			setLT_Receiving_ID (0);
			setM_Product_ID (0);
			setTransPort_ID (null);
        } */
    }

    /** Load Constructor */
    public X_LT_Receiving (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_LT_Receiving[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public I_C_Order getC_Order() throws Exception 
    {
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

	/** Set Order.
		@param C_Order_ID 
		Order
	  */
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1)
			 throw new IllegalArgumentException ("C_Order_ID is mandatory.");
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

	/** fromOrg_ID AD_Reference_ID=1000049 */
	public static final int FROMORG_ID_AD_Reference_ID=1000049;
	/** Set fromOrg_ID.
		@param fromOrg_ID 
		fromOrg_ID
	  */
	public void setfromOrg_ID (int fromOrg_ID)
	{
		if (fromOrg_ID < 1) 
			set_Value (COLUMNNAME_fromOrg_ID, null);
		else 
			set_Value (COLUMNNAME_fromOrg_ID, Integer.valueOf(fromOrg_ID));
	}

	/** Get fromOrg_ID.
		@return fromOrg_ID
	  */
	public int getfromOrg_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_fromOrg_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set LT_Receiving.
		@param LT_Receiving_ID LT_Receiving	  */
	public void setLT_Receiving_ID (int LT_Receiving_ID)
	{
		if (LT_Receiving_ID < 1)
			 throw new IllegalArgumentException ("LT_Receiving_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_LT_Receiving_ID, Integer.valueOf(LT_Receiving_ID));
	}

	/** Get LT_Receiving.
		@return LT_Receiving	  */
	public int getLT_Receiving_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Receiving_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_LT_SampleRegistration getLT_SampleRegistration() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_LT_SampleRegistration.Table_Name);
        I_LT_SampleRegistration result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_LT_SampleRegistration)constructor.newInstance(new Object[] {getCtx(), new Integer(getLT_SampleRegistration_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set LT_SampleRegistration.
		@param LT_SampleRegistration_ID LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID)
	{
		if (LT_SampleRegistration_ID < 1) 
			set_Value (COLUMNNAME_LT_SampleRegistration_ID, null);
		else 
			set_Value (COLUMNNAME_LT_SampleRegistration_ID, Integer.valueOf(LT_SampleRegistration_ID));
	}

	/** Get LT_SampleRegistration.
		@return LT_SampleRegistration	  */
	public int getLT_SampleRegistration_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_SampleRegistration_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_M_Product getM_Product() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_Product.Table_Name);
        I_M_Product result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Product)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_Product_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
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

	/** Set TransPort_ID.
		@param TransPort_ID 
		Truck no or burge name
	  */
	public void setTransPort_ID (String TransPort_ID)
	{
		if (TransPort_ID == null)
			throw new IllegalArgumentException ("TransPort_ID is mandatory.");

		if (TransPort_ID.length() > 22)
		{
			log.warning("Length > 22 - truncated");
			TransPort_ID = TransPort_ID.substring(0, 22);
		}
		set_Value (COLUMNNAME_TransPort_ID, TransPort_ID);
	}

	/** Get TransPort_ID.
		@return Truck no or burge name
	  */
	public String getTransPort_ID () 
	{
		return (String)get_Value(COLUMNNAME_TransPort_ID);
	}
}