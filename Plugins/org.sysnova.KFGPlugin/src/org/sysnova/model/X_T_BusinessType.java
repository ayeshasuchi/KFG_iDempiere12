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
import java.util.Properties;
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_Persistent;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_BusinessType
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_BusinessType extends PO implements I_T_BusinessType, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260108L;

    /** Standard Constructor */
    public X_T_BusinessType (Properties ctx, int T_BusinessType_ID, String trxName)
    {
      super (ctx, T_BusinessType_ID, trxName);
      /** if (T_BusinessType_ID == 0)
        {
			setName (null);
			setT_BusinessType_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_BusinessType (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_BusinessType[")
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

	/** Set T_BusinessType.
		@param T_BusinessType_ID T_BusinessType	  */
	public void setT_BusinessType_ID (int T_BusinessType_ID)
	{
		if (T_BusinessType_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_BusinessType_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_BusinessType_ID, Integer.valueOf(T_BusinessType_ID));
	}

	/** Get T_BusinessType.
		@return T_BusinessType	  */
	public int getT_BusinessType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BusinessType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BusinessType_UU.
		@param T_BusinessType_UU T_BusinessType_UU	  */
	public void setT_BusinessType_UU (String T_BusinessType_UU)
	{
		set_Value (COLUMNNAME_T_BusinessType_UU, T_BusinessType_UU);
	}

	/** Get T_BusinessType_UU.
		@return T_BusinessType_UU	  */
	public String getT_BusinessType_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_BusinessType_UU);
	}
}