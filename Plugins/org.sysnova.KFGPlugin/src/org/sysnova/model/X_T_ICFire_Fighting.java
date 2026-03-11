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
/** Generated Model for T_ICFire_Fighting
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ICFire_Fighting extends PO implements I_T_ICFire_Fighting, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20221226L;

    /** Standard Constructor */
    public X_T_ICFire_Fighting (Properties ctx, int T_ICFire_Fighting_ID, String trxName)
    {
      super (ctx, T_ICFire_Fighting_ID, trxName);
      /** if (T_ICFire_Fighting_ID == 0)
        {
			setT_ICFire_Fighting_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ICFire_Fighting (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ICFire_Fighting[")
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

	/** Fire Alarm = Fire Alarm */
	public static final String FIREFIGHTING_ITEMS_FireAlarm = "Fire Alarm";
	/** Smoke Detector = Smoke Detector */
	public static final String FIREFIGHTING_ITEMS_SmokeDetector = "Smoke Detector";
	/** Exhaust Fan = Exhaust Fan */
	public static final String FIREFIGHTING_ITEMS_ExhaustFan = "Exhaust Fan";
	/** Emergency Light = Emergency Light */
	public static final String FIREFIGHTING_ITEMS_EmergencyLight = "Emergency Light";
	/** Are all exits indicated by signs? = Are all exits indicated by signs? */
	public static final String FIREFIGHTING_ITEMS_AreAllExitsIndicatedBySigns = "Are all exits indicated by signs?";
	/** Required no of fire Helmet = Required no of fire Helmet */
	public static final String FIREFIGHTING_ITEMS_RequiredNoOfFireHelmet = "Required no of fire Helmet";
	/** Fire Hook = Fire Hook */
	public static final String FIREFIGHTING_ITEMS_FireHook = "Fire Hook";
	/** Required Fire Hand Gloves = Required Fire Hand Gloves */
	public static final String FIREFIGHTING_ITEMS_RequiredFireHandGloves = "Required Fire Hand Gloves";
	/** Fire Bucket = Fire Bucket */
	public static final String FIREFIGHTING_ITEMS_FireBucket = "Fire Bucket";
	/** Water Drum = Water Drum */
	public static final String FIREFIGHTING_ITEMS_WaterDrum = "Water Drum";
	/** Stretcher = Stretcher */
	public static final String FIREFIGHTING_ITEMS_Stretcher = "Stretcher";
	/** Required Gas Musk = Required Gas Musk */
	public static final String FIREFIGHTING_ITEMS_RequiredGasMusk = "Required Gas Musk";
	/** Respiratory mask = Respiratory mask */
	public static final String FIREFIGHTING_ITEMS_RespiratoryMask = "Respiratory mask";
	/** Fire Blanket = Fire Blanket */
	public static final String FIREFIGHTING_ITEMS_FireBlanket = "Fire Blanket";
	/** Gum Boot = Gum Boot */
	public static final String FIREFIGHTING_ITEMS_GumBoot = "Gum Boot";
	/** Lock Cutter = Lock Cutter */
	public static final String FIREFIGHTING_ITEMS_LockCutter = "Lock Cutter";
	/** Set Fire Fighting Items.
		@param firefighting_items Fire Fighting Items	  */
	public void setfirefighting_items (String firefighting_items)
	{

		set_Value (COLUMNNAME_firefighting_items, firefighting_items);
	}

	/** Get Fire Fighting Items.
		@return Fire Fighting Items	  */
	public String getfirefighting_items () 
	{
		return (String)get_Value(COLUMNNAME_firefighting_items);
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

	/** Set T_ICFire_Fighting.
		@param T_ICFire_Fighting_ID T_ICFire_Fighting	  */
	public void setT_ICFire_Fighting_ID (int T_ICFire_Fighting_ID)
	{
		if (T_ICFire_Fighting_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICFire_Fighting_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICFire_Fighting_ID, Integer.valueOf(T_ICFire_Fighting_ID));
	}

	/** Get T_ICFire_Fighting.
		@return T_ICFire_Fighting	  */
	public int getT_ICFire_Fighting_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICFire_Fighting_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ICFire_Fighting_UU.
		@param T_ICFire_Fighting_UU T_ICFire_Fighting_UU	  */
	public void setT_ICFire_Fighting_UU (String T_ICFire_Fighting_UU)
	{
		set_Value (COLUMNNAME_T_ICFire_Fighting_UU, T_ICFire_Fighting_UU);
	}

	/** Get T_ICFire_Fighting_UU.
		@return T_ICFire_Fighting_UU	  */
	public String getT_ICFire_Fighting_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ICFire_Fighting_UU);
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

	/** yes_no AD_Reference_ID=319 */
	public static final int YES_NO_AD_Reference_ID=319;
	/** Yes = Y */
	public static final String YES_NO_Yes = "Y";
	/** No = N */
	public static final String YES_NO_No = "N";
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