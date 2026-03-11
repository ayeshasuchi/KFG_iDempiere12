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
/** Generated Model for T_Fire_Extinguisher_Items
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_Fire_Extinguisher_Items extends PO implements I_T_Fire_Extinguisher_Items, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230426L;

    /** Standard Constructor */
    public X_T_Fire_Extinguisher_Items (Properties ctx, int T_Fire_Extinguisher_Items_ID, String trxName)
    {
      super (ctx, T_Fire_Extinguisher_Items_ID, trxName);
      /** if (T_Fire_Extinguisher_Items_ID == 0)
        {
			setexpired_date (new Timestamp( System.currentTimeMillis() ));
			setT_Fire_Extinguisher_Items_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Fire_Extinguisher_Items (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Fire_Extinguisher_Items[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Set Expired Date.
		@param expired_date Expired Date	  */
	public void setexpired_date (Timestamp expired_date)
	{
		set_Value (COLUMNNAME_expired_date, expired_date);
	}

	/** Get Expired Date.
		@return Expired Date	  */
	public Timestamp getexpired_date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_expired_date);
	}

	/** Set Fire Extinguisher Number.
		@param ext_number Fire Extinguisher Number	  */
	public void setext_number (String ext_number)
	{
		set_Value (COLUMNNAME_ext_number, ext_number);
	}

	/** Get Fire Extinguisher Number.
		@return Fire Extinguisher Number	  */
	public String getext_number () 
	{
		return (String)get_Value(COLUMNNAME_ext_number);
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

	/** Set T_Fire_Extinguisher_Items.
		@param T_Fire_Extinguisher_Items_ID T_Fire_Extinguisher_Items	  */
	public void setT_Fire_Extinguisher_Items_ID (int T_Fire_Extinguisher_Items_ID)
	{
		if (T_Fire_Extinguisher_Items_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Fire_Extinguisher_Items_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Fire_Extinguisher_Items_ID, Integer.valueOf(T_Fire_Extinguisher_Items_ID));
	}

	/** Get T_Fire_Extinguisher_Items.
		@return T_Fire_Extinguisher_Items	  */
	public int getT_Fire_Extinguisher_Items_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Fire_Extinguisher_Items_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Fire_Extinguisher_Items_UU.
		@param T_Fire_Extinguisher_Items_UU T_Fire_Extinguisher_Items_UU	  */
	public void setT_Fire_Extinguisher_Items_UU (String T_Fire_Extinguisher_Items_UU)
	{
		set_Value (COLUMNNAME_T_Fire_Extinguisher_Items_UU, T_Fire_Extinguisher_Items_UU);
	}

	/** Get T_Fire_Extinguisher_Items_UU.
		@return T_Fire_Extinguisher_Items_UU	  */
	public String getT_Fire_Extinguisher_Items_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_Fire_Extinguisher_Items_UU);
	}

	public I_T_ICFire_Extinguisher getT_ICFire_Extinguisher() throws RuntimeException
    {
		return (I_T_ICFire_Extinguisher)MTable.get(getCtx(), I_T_ICFire_Extinguisher.Table_Name)
			.getPO(getT_ICFire_Extinguisher_ID(), get_TrxName());	}

	/** Set T_ICFire_Extinguisher.
		@param T_ICFire_Extinguisher_ID T_ICFire_Extinguisher	  */
	public void setT_ICFire_Extinguisher_ID (int T_ICFire_Extinguisher_ID)
	{
		if (T_ICFire_Extinguisher_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICFire_Extinguisher_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICFire_Extinguisher_ID, Integer.valueOf(T_ICFire_Extinguisher_ID));
	}

	/** Get T_ICFire_Extinguisher.
		@return T_ICFire_Extinguisher	  */
	public int getT_ICFire_Extinguisher_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICFire_Extinguisher_ID);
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