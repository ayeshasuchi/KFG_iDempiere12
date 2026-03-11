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
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_ICFirst_Aid
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ICFirst_Aid extends PO implements I_T_ICFirst_Aid, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230107L;

    /** Standard Constructor */
    public X_T_ICFirst_Aid (Properties ctx, int T_ICFirst_Aid_ID, String trxName)
    {
      super (ctx, T_ICFirst_Aid_ID, trxName);
      /** if (T_ICFirst_Aid_ID == 0)
        {
			setT_ICFirst_Aid_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ICFirst_Aid (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ICFirst_Aid[")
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

	/** Antiseptic Cream = Antiseptic Cream */
	public static final String FIRSTAID_ITEM_AntisepticCream = "Antiseptic Cream";
	/** One time Bandage = One time Bandage */
	public static final String FIRSTAID_ITEM_OneTimeBandage = "One time Bandage";
	/** Hand Rub = Hand Rub */
	public static final String FIRSTAID_ITEM_HandRub = "Hand Rub";
	/** Silica cream/Burn cream = Silica cream/Burn cream */
	public static final String FIRSTAID_ITEM_SilicaCreamBurnCream = "Silica cream/Burn cream";
	/** Roll Bandage = Roll Bandage */
	public static final String FIRSTAID_ITEM_RollBandage = "Roll Bandage";
	/** Scissors = Scissors */
	public static final String FIRSTAID_ITEM_Scissors = "Scissors";
	/** Cotton = Cotton */
	public static final String FIRSTAID_ITEM_Cotton = "Cotton";
	/** Surgical gauge = Surgical gauge */
	public static final String FIRSTAID_ITEM_SurgicalGauge = "Surgical gauge";
	/** Artery Forceps = Artery Forceps */
	public static final String FIRSTAID_ITEM_ArteryForceps = "Artery Forceps";
	/** Truncate = Truncate */
	public static final String FIRSTAID_ITEM_Truncate = "Truncate";
	/** Gloves = Gloves */
	public static final String FIRSTAID_ITEM_Gloves = "Gloves";
	/** Paracetamol Tablet = Paracetamol Tablet */
	public static final String FIRSTAID_ITEM_ParacetamolTablet = "Paracetamol Tablet";
	/** Nix = Nix */
	public static final String FIRSTAID_ITEM_Nix = "Nix";
	/** Viodin = Viodin */
	public static final String FIRSTAID_ITEM_Viodin = "Viodin";
	/** Nebanol Powder = Nebanol Powder */
	public static final String FIRSTAID_ITEM_NebanolPowder = "Nebanol Powder";
	/** Elbow bag = Elbow bag */
	public static final String FIRSTAID_ITEM_ElbowBag = "Elbow bag";
	/** Set First Aid Item.
		@param firstaid_item First Aid Item	  */
	public void setfirstaid_item (String firstaid_item)
	{

		set_Value (COLUMNNAME_firstaid_item, firstaid_item);
	}

	/** Get First Aid Item.
		@return First Aid Item	  */
	public String getfirstaid_item () 
	{
		return (String)get_Value(COLUMNNAME_firstaid_item);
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

	/** Set Remarks.
		@param remarks Remarks	  */
	public void setremarks (String remarks)
	{
		set_Value (COLUMNNAME_remarks, remarks);
	}

	/** Get Remarks.
		@return Remarks	  */
	public String getremarks () 
	{
		return (String)get_Value(COLUMNNAME_remarks);
	}

	/** Set T_ICFirst_Aid.
		@param T_ICFirst_Aid_ID T_ICFirst_Aid	  */
	public void setT_ICFirst_Aid_ID (int T_ICFirst_Aid_ID)
	{
		if (T_ICFirst_Aid_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICFirst_Aid_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICFirst_Aid_ID, Integer.valueOf(T_ICFirst_Aid_ID));
	}

	/** Get T_ICFirst_Aid.
		@return T_ICFirst_Aid	  */
	public int getT_ICFirst_Aid_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICFirst_Aid_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ICFirst_Aid_UU.
		@param T_ICFirst_Aid_UU T_ICFirst_Aid_UU	  */
	public void setT_ICFirst_Aid_UU (String T_ICFirst_Aid_UU)
	{
		set_Value (COLUMNNAME_T_ICFirst_Aid_UU, T_ICFirst_Aid_UU);
	}

	/** Get T_ICFirst_Aid_UU.
		@return T_ICFirst_Aid_UU	  */
	public String getT_ICFirst_Aid_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ICFirst_Aid_UU);
	}

	public I_T_ICGeneral getT_ICGeneral() throws RuntimeException
    {
		return (I_T_ICGeneral)MTable.get(getCtx(), I_T_ICGeneral.Table_Name)
			.getPO(getT_ICGeneral_ID(), get_TrxName());	}

	/** Set t_ICGeneral.
		@param T_ICGeneral_ID t_ICGeneral	  */
	public void setT_ICGeneral_ID (int T_ICGeneral_ID)
	{
		if (T_ICGeneral_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, Integer.valueOf(T_ICGeneral_ID));
	}

	/** Get t_ICGeneral.
		@return t_ICGeneral	  */
	public int getT_ICGeneral_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICGeneral_ID);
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

	/** Yes = Y */
	public static final String YES_NO_Yes = "Y";
	/** No = N */
	public static final String YES_NO_No = "N";
	/** Not Applied = NA */
	public static final String YES_NO_NotApplied = "NA";
	/** Set Yes No.
		@param yes_no Yes No	  */
	public void setyes_no (String yes_no)
	{

		set_Value (COLUMNNAME_yes_no, yes_no);
	}

	/** Get Yes No.
		@return Yes No	  */
	public String getyes_no () 
	{
		return (String)get_Value(COLUMNNAME_yes_no);
	}
}