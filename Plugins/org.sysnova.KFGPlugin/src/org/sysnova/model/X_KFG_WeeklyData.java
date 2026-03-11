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
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for KFG_WeeklyData
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_KFG_WeeklyData extends PO implements I_KFG_WeeklyData, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_KFG_WeeklyData (Properties ctx, int KFG_WeeklyData_ID, String trxName)
    {
      super (ctx, KFG_WeeklyData_ID, trxName);
      /** if (KFG_WeeklyData_ID == 0)
        {
			setKFG_WeeklyData_ID (0);
        } */
    }

    /** Load Constructor */
    public X_KFG_WeeklyData (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_KFG_WeeklyData[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Close Date.
		@param CloseDate 
		Close Date
	  */
	public void setCloseDate (Timestamp CloseDate)
	{
		set_Value (COLUMNNAME_CloseDate, CloseDate);
	}

	/** Get Close Date.
		@return Close Date
	  */
	public Timestamp getCloseDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_CloseDate);
	}

	/** Set Day.
		@param Day Day	  */
	public void setDay (BigDecimal Day)
	{
		set_Value (COLUMNNAME_Day, Day);
	}

	/** Get Day.
		@return Day	  */
	public BigDecimal getDay () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Day);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Flock.
		@param Flock Flock	  */
	public void setFlock (String Flock)
	{

		if (Flock != null && Flock.length() > 50)
		{
			log.warning("Length > 50 - truncated");
			Flock = Flock.substring(0, 50);
		}
		set_Value (COLUMNNAME_Flock, Flock);
	}

	/** Get Flock.
		@return Flock	  */
	public String getFlock () 
	{
		return (String)get_Value(COLUMNNAME_Flock);
	}

	/** Set KFG Weekly Data.
		@param KFG_WeeklyData_ID KFG Weekly Data	  */
	public void setKFG_WeeklyData_ID (int KFG_WeeklyData_ID)
	{
		if (KFG_WeeklyData_ID < 1)
			 throw new IllegalArgumentException ("KFG_WeeklyData_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_KFG_WeeklyData_ID, Integer.valueOf(KFG_WeeklyData_ID));
	}

	/** Get KFG Weekly Data.
		@return KFG Weekly Data	  */
	public int getKFG_WeeklyData_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_KFG_WeeklyData_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Attribute Set Instance.
		@param M_AttributeSetInstance_ID 
		Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstance_ID (BigDecimal M_AttributeSetInstance_ID)
	{
		set_Value (COLUMNNAME_M_AttributeSetInstance_ID, M_AttributeSetInstance_ID);
	}

	/** Get Attribute Set Instance.
		@return Product Attribute Set Instance
	  */
	public BigDecimal getM_AttributeSetInstance_ID () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_M_AttributeSetInstance_ID);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_M_Locator getM_Locator() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_Locator.Table_Name);
        I_M_Locator result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Locator)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_Locator_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Locator.
		@param M_Locator_ID 
		Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1) 
			set_Value (COLUMNNAME_M_Locator_ID, null);
		else 
			set_Value (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
	}

	/** Get Locator.
		@return Warehouse Locator
	  */
	public int getM_Locator_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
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
	
	/** Set EggQuantity.
	@param EggQuantity EggQuantity	  */
public void setEggQty (BigDecimal EggQty)
{
	set_Value (COLUMNNAME_EggQty, EggQty);
}

/** Get EggQuantity.
	@return EggQuantity	  */
public BigDecimal getEggQty () 
{
	BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_EggQty);
	if (bd == null)
		 return Env.ZERO;
	return bd;
}

	/** Set Start Date.
		@param StartDate 
		First effective day (inclusive)
	  */
	public void setStartDate (Timestamp StartDate)
	{
		set_Value (COLUMNNAME_StartDate, StartDate);
	}

	/** Get Start Date.
		@return First effective day (inclusive)
	  */
	public Timestamp getStartDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_StartDate);
	}

	/** Type AD_Reference_ID=1000031 */
	public static final int TYPE_AD_Reference_ID=1000031;
	/** GF = GF */
	public static final String TYPE_GF = "GF";
	/** GM = GM */
	public static final String TYPE_GM = "GM";
	/** PF = PF */
	public static final String TYPE_PF = "PF";
	/** PM = PM */
	public static final String TYPE_PM = "PM";
	/** GX = GX */
	public static final String TYPE_GX = "GX";
	public static final String TYPE_PX = "PX";
	/** Set Type.
		@param Type 
		Type of Validation (SQL, Java Script, Java Language)
	  */
	public void setType (String Type)
	{

		if (Type == null || Type.equals("GX") ||Type.equals("GF") || Type.equals("GM") || Type.equals("PF") || Type.equals("PX") ||Type.equals("PM")); else throw new IllegalArgumentException ("Type Invalid value - " + Type + " - Reference_ID=1000031 - GF - GM - PF - PM");
		if (Type != null && Type.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			Type = Type.substring(0, 10);
		}
		set_Value (COLUMNNAME_Type, Type);
	}

	/** Get Type.
		@return Type of Validation (SQL, Java Script, Java Language)
	  */
	public String getType () 
	{
		return (String)get_Value(COLUMNNAME_Type);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{

		if (Value != null && Value.length() > 40)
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

	/** Set Week.
		@param Week Week	  */
	public void setWeek (BigDecimal Week)
	{
		set_Value (COLUMNNAME_Week, Week);
	}

	/** Get Week.
		@return Week	  */
	public BigDecimal getWeek () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Week);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
//shyamal	
	public void setProcessed (String processed)
	{
		set_Value (COLUMNNAME_Processed, processed);
	}
	public String getProcessed () 
	{
		return (String)get_Value(COLUMNNAME_Processed);
	}
	
	public void setBdyWgt (BigDecimal bdywgt)
	{
		set_Value (COLUMNNAME_BdyWgt, bdywgt);
	}
	public BigDecimal getBdyWgt () 
	{
		return (BigDecimal)get_Value(COLUMNNAME_BdyWgt);
	}
	//end shyamal

}