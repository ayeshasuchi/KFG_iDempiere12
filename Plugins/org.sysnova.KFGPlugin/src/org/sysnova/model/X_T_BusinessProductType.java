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
import org.compiere.model.MTable;
import org.compiere.model.I_Persistent;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_BusinessProductType
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_BusinessProductType extends PO implements I_T_BusinessProductType, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260108L;

    /** Standard Constructor */
    public X_T_BusinessProductType (Properties ctx, int T_BusinessProductType_ID, String trxName)
    {
      super (ctx, T_BusinessProductType_ID, trxName);
      /** if (T_BusinessProductType_ID == 0)
        {
			setName (null);
			setT_BusinessProductType_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_BusinessProductType (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_BusinessProductType[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_Activity getC_Activity() throws RuntimeException
    {
		return (org.compiere.model.I_C_Activity)MTable.get(getCtx(), org.compiere.model.I_C_Activity.Table_Name)
			.getPO(getC_Activity_ID(), get_TrxName());	}

	/** Set Activity.
		@param C_Activity_ID 
		Business Activity
	  */
	public void setC_Activity_ID (int C_Activity_ID)
	{
		if (C_Activity_ID < 1) 
			set_Value (COLUMNNAME_C_Activity_ID, null);
		else 
			set_Value (COLUMNNAME_C_Activity_ID, Integer.valueOf(C_Activity_ID));
	}

	/** Get Activity.
		@return Business Activity
	  */
	public int getC_Activity_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Activity_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set T_BusinessProductType.
		@param T_BusinessProductType_ID T_BusinessProductType	  */
	public void setT_BusinessProductType_ID (int T_BusinessProductType_ID)
	{
		if (T_BusinessProductType_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_BusinessProductType_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_BusinessProductType_ID, Integer.valueOf(T_BusinessProductType_ID));
	}

	/** Get T_BusinessProductType.
		@return T_BusinessProductType	  */
	public int getT_BusinessProductType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BusinessProductType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BusinessProductType_UU.
		@param T_BusinessProductType_UU T_BusinessProductType_UU	  */
	public void setT_BusinessProductType_UU (String T_BusinessProductType_UU)
	{
		set_Value (COLUMNNAME_T_BusinessProductType_UU, T_BusinessProductType_UU);
	}

	/** Get T_BusinessProductType_UU.
		@return T_BusinessProductType_UU	  */
	public String getT_BusinessProductType_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_BusinessProductType_UU);
	}

	public I_T_BusinessType getT_BusinessType() throws RuntimeException
    {
		return (I_T_BusinessType)MTable.get(getCtx(), I_T_BusinessType.Table_Name)
			.getPO(getT_BusinessType_ID(), get_TrxName());	}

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
}