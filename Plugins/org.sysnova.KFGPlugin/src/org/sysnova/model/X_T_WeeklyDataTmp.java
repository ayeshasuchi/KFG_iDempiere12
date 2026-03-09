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

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_WeeklyDataTmp
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_WeeklyDataTmp extends PO implements I_T_WeeklyDataTmp, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_WeeklyDataTmp (Properties ctx, int T_WeeklyDataTmp_ID, String trxName)
    {
      super (ctx, T_WeeklyDataTmp_ID, trxName);
      /** if (T_WeeklyDataTmp_ID == 0)
        {
			setiscommit (false);
			setName (null);
			setT_WeeklyDataTmp_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_WeeklyDataTmp (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_WeeklyDataTmp[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set bird_qty.
		@param bird_qty bird_qty	  */
	public void setbird_qty (BigDecimal bird_qty)
	{
		set_Value (COLUMNNAME_bird_qty, bird_qty);
	}

	/** Get bird_qty.
		@return bird_qty	  */
	public BigDecimal getbird_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_bird_qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set egg_qty.
		@param egg_qty egg_qty	  */
	public void setegg_qty (BigDecimal egg_qty)
	{
		set_Value (COLUMNNAME_egg_qty, egg_qty);
	}

	/** Get egg_qty.
		@return egg_qty	  */
	public BigDecimal getegg_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_egg_qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set flock_no.
		@param flock_no flock_no	  */
	public void setflock_no (String flock_no)
	{

		if (flock_no != null && flock_no.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			flock_no = flock_no.substring(0, 100);
		}
		set_Value (COLUMNNAME_flock_no, flock_no);
	}

	/** Get flock_no.
		@return flock_no	  */
	public String getflock_no () 
	{
		return (String)get_Value(COLUMNNAME_flock_no);
	}

	/** Set flock_to_no.
		@param flock_to_no flock_to_no	  */
	public void setflock_to_no (String flock_to_no)
	{

		if (flock_to_no != null && flock_to_no.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			flock_to_no = flock_to_no.substring(0, 100);
		}
		set_Value (COLUMNNAME_flock_to_no, flock_to_no);
	}

	/** Get flock_to_no.
		@return flock_to_no	  */
	public String getflock_to_no () 
	{
		return (String)get_Value(COLUMNNAME_flock_to_no);
	}

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{

		if (Help != null && Help.length() > 2000)
		{
			log.warning("Length > 2000 - truncated");
			Help = Help.substring(0, 2000);
		}
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	/** Set iscommit.
		@param iscommit iscommit	  */
	public void setiscommit (boolean iscommit)
	{
		set_Value (COLUMNNAME_iscommit, Boolean.valueOf(iscommit));
	}

	/** Get iscommit.
		@return iscommit	  */
	public boolean iscommit () 
	{
		Object oo = get_Value(COLUMNNAME_iscommit);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	
	/** Set A_HatchedEggQty.
	@param A_HatchedEggQty	  */
	public void setA_HatchedEggQty (BigDecimal A_HatchedEggQty)
	{
		set_Value (COLUMNNAME_A_HatchedEggQty, A_HatchedEggQty);
	}

	/** Get A_HatchedEggQty.
	@return A_HatchedEggQty	  */
	public BigDecimal getA_HatchedEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_A_HatchedEggQty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	/** Set B_HatchedEggQty.
	@param A_HatchedEggQty	  */
	public void setB_HatchedEggQty (BigDecimal B_HatchedEggQty)
	{
		set_Value (COLUMNNAME_B_HatchedEggQty, B_HatchedEggQty);
	}

	/** Get B_HatchedEggQty.
	@return B_HatchedEggQty	  */
	public BigDecimal getB_HatchedEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_B_HatchedEggQty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/** Set Attribute Set Instance.
		@param M_AttributeSetInstance_ID 
		Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID)
	{
		if (M_AttributeSetInstance_ID < 1) 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, null);
		else 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, Integer.valueOf(M_AttributeSetInstance_ID));
	}

	/** Get Attribute Set Instance.
		@return Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Attribute Set Instance To.
		@param M_AttributeSetInstanceTo_ID 
		Target Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstanceTo_ID (int M_AttributeSetInstanceTo_ID)
	{
		if (M_AttributeSetInstanceTo_ID < 1) 
			set_Value (COLUMNNAME_M_AttributeSetInstanceTo_ID, null);
		else 
			set_Value (COLUMNNAME_M_AttributeSetInstanceTo_ID, Integer.valueOf(M_AttributeSetInstanceTo_ID));
	}

	/** Get Attribute Set Instance To.
		@return Target Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstanceTo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstanceTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** M_LocatorTo_ID AD_Reference_ID=191 */
	public static final int M_LOCATORTO_ID_AD_Reference_ID=191;
	/** Set Locator To.
		@param M_LocatorTo_ID 
		Location inventory is moved to
	  */
	public void setM_LocatorTo_ID (int M_LocatorTo_ID)
	{
		if (M_LocatorTo_ID < 1) 
			set_Value (COLUMNNAME_M_LocatorTo_ID, null);
		else 
			set_Value (COLUMNNAME_M_LocatorTo_ID, Integer.valueOf(M_LocatorTo_ID));
	}

	/** Get Locator To.
		@return Location inventory is moved to
	  */
	public int getM_LocatorTo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_LocatorTo_ID);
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

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		if (Name == null)
			throw new IllegalArgumentException ("Name is mandatory.");

		if (Name.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			Name = Name.substring(0, 60);
		}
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

	/** Set sold_qty.
		@param sold_qty sold_qty	  */
	public void setsold_qty (BigDecimal sold_qty)
	{
		set_Value (COLUMNNAME_sold_qty, sold_qty);
	}

	/** Get sold_qty.
		@return sold_qty	  */
	public BigDecimal getsold_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_sold_qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_WeeklyDataTmp.
		@param T_WeeklyDataTmp_ID T_WeeklyDataTmp	  */
	public void setT_WeeklyDataTmp_ID (int T_WeeklyDataTmp_ID)
	{
		if (T_WeeklyDataTmp_ID < 1)
			 throw new IllegalArgumentException ("T_WeeklyDataTmp_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_WeeklyDataTmp_ID, Integer.valueOf(T_WeeklyDataTmp_ID));
	}

	/** Get T_WeeklyDataTmp.
		@return T_WeeklyDataTmp	  */
	public int getT_WeeklyDataTmp_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_WeeklyDataTmp_ID);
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

	/** Set week_startdate.
		@param week_startdate week_startdate	  */
	public void setweek_startdate (Timestamp week_startdate)
	{
		set_Value (COLUMNNAME_week_startdate, week_startdate);
	}

	/** Get week_startdate.
		@return week_startdate	  */
	public Timestamp getweek_startdate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_week_startdate);
	}
}
