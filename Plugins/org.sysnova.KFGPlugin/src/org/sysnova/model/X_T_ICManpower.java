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
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_ICManpower
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ICManpower extends PO implements I_T_ICManpower, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20221218L;

    /** Standard Constructor */
    public X_T_ICManpower (Properties ctx, int T_ICManpower_ID, String trxName)
    {
      super (ctx, T_ICManpower_ID, trxName);
      /** if (T_ICManpower_ID == 0)
        {
			setT_ICManpower_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_ICManpower (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ICManpower[")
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

	/** Set Men.
		@param men Men	  */
	public void setmen (int men)
	{
		set_Value (COLUMNNAME_men, Integer.valueOf(men));
	}

	/** Get Men.
		@return Men	  */
	public int getmen () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_men);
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

	/** Permanent Worker = Permanent Worker */
	public static final String SELECT_TYPE_PermanentWorker = "Permanent Worker";
	/** Daily Basis Worker = Daily Basis Worker */
	public static final String SELECT_TYPE_DailyBasisWorker = "Daily Basis Worker";
	/** Contractual Worker = Contractual Worker */
	public static final String SELECT_TYPE_ContractualWorker = "Contractual Worker";
	/** Trainee Worker = Trainee Worker */
	public static final String SELECT_TYPE_TraineeWorker = "Trainee Worker";
	/** Set Select Type.
		@param select_type Select Type	  */
	public void setselect_type (String select_type)
	{

		set_Value (COLUMNNAME_select_type, select_type);
	}

	/** Get Select Type.
		@return Select Type	  */
	public String getselect_type () 
	{
		return (String)get_Value(COLUMNNAME_select_type);
	}

	public I_T_ICGeneral getT_ICGeneral() throws RuntimeException
    {
		return (I_T_ICGeneral)MTable.get(getCtx(), I_T_ICGeneral.Table_Name)
			.getPO(getT_ICGeneral_ID(), get_TrxName());	}

	/** Set T_ICGeneral.
		@param T_ICGeneral_ID T_ICGeneral	  */
	public void setT_ICGeneral_ID (int T_ICGeneral_ID)
	{
		if (T_ICGeneral_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, Integer.valueOf(T_ICGeneral_ID));
	}

	/** Get T_ICGeneral.
		@return T_ICGeneral	  */
	public int getT_ICGeneral_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICGeneral_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ICManpower.
		@param T_ICManpower_ID T_ICManpower	  */
	public void setT_ICManpower_ID (int T_ICManpower_ID)
	{
		if (T_ICManpower_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICManpower_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICManpower_ID, Integer.valueOf(T_ICManpower_ID));
	}

	/** Get T_ICManpower.
		@return T_ICManpower	  */
	public int getT_ICManpower_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICManpower_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ICManpower_UU.
		@param T_ICManpower_UU T_ICManpower_UU	  */
	public void setT_ICManpower_UU (String T_ICManpower_UU)
	{
		set_Value (COLUMNNAME_T_ICManpower_UU, T_ICManpower_UU);
	}

	/** Get T_ICManpower_UU.
		@return T_ICManpower_UU	  */
	public String getT_ICManpower_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ICManpower_UU);
	}

	/** Set Total.
		@param totalmenwomen Total	  */
	public void settotalmenwomen (int totalmenwomen)
	{
		set_Value (COLUMNNAME_totalmenwomen, Integer.valueOf(totalmenwomen));
	}

	/** Get Total.
		@return Total	  */
	public int gettotalmenwomen () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_totalmenwomen);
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

	/** Set Women.
		@param women Women	  */
	public void setwomen (int women)
	{
		set_Value (COLUMNNAME_women, Integer.valueOf(women));
	}

	/** Get Women.
		@return Women	  */
	public int getwomen () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_women);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}