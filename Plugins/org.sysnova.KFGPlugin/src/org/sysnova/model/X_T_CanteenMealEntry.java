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

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_CanteenMealEntry
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_CanteenMealEntry extends PO implements I_T_CanteenMealEntry, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20210729L;

    /** Standard Constructor */
    public X_T_CanteenMealEntry (Properties ctx, int T_CanteenMealEntry_ID, String trxName)
    {
      super (ctx, T_CanteenMealEntry_ID, trxName);
      /** if (T_CanteenMealEntry_ID == 0)
        {
			setT_CanteenMealEntry_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_CanteenMealEntry (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_CanteenMealEntry[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Date.
		@param Date1 
		Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1)
	{
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1 () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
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

	/** Set Payroll Employee.
		@param HR_Employee_ID Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}

	/** Get Payroll Employee.
		@return Payroll Employee	  */
	public int getHR_Employee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_ID);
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

	/** Set T_CanteenMealEntry.
		@param T_CanteenMealEntry_ID T_CanteenMealEntry	  */
	public void setT_CanteenMealEntry_ID (int T_CanteenMealEntry_ID)
	{
		if (T_CanteenMealEntry_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_CanteenMealEntry_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_CanteenMealEntry_ID, Integer.valueOf(T_CanteenMealEntry_ID));
	}

	/** Get T_CanteenMealEntry.
		@return T_CanteenMealEntry	  */
	public int getT_CanteenMealEntry_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_CanteenMealEntry_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_CanteenMealEntry_UU.
		@param T_CanteenMealEntry_UU T_CanteenMealEntry_UU	  */
	public void setT_CanteenMealEntry_UU (String T_CanteenMealEntry_UU)
	{
		set_Value (COLUMNNAME_T_CanteenMealEntry_UU, T_CanteenMealEntry_UU);
	}

	/** Get T_CanteenMealEntry_UU.
		@return T_CanteenMealEntry_UU	  */
	public String getT_CanteenMealEntry_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_CanteenMealEntry_UU);
	}

	//public I_T_CanteenVendor getT_CanteenVendor() throws RuntimeException
  //  {
	//	return (I_T_CanteenVendor)MTable.get(getCtx(), I_T_CanteenVendor.Table_Name)
	//		.getPO(getT_CanteenVendor_ID(), get_TrxName());	}

	/** Set T_CanteenVendor.
		@param T_CanteenVendor_ID T_CanteenVendor	  */
	public void setT_CanteenVendor_ID (int T_CanteenVendor_ID)
	{
		if (T_CanteenVendor_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_CanteenVendor_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_CanteenVendor_ID, Integer.valueOf(T_CanteenVendor_ID));
	}

	/** Get T_CanteenVendor.
		@return T_CanteenVendor	  */
	public int getT_CanteenVendor_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_CanteenVendor_ID);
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