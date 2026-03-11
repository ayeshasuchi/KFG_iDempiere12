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
/** Generated Model for T_ICFire_Extinguisher
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ICFire_Extinguisher extends PO implements I_T_ICFire_Extinguisher, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20221226L;

    /** Standard Constructor */
    public X_T_ICFire_Extinguisher (Properties ctx, int T_ICFire_Extinguisher_ID, String trxName)
    {
      super (ctx, T_ICFire_Extinguisher_ID, trxName);
      /** if (T_ICFire_Extinguisher_ID == 0)
        {
			setT_ICFire_Extinguisher_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ICFire_Extinguisher (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ICFire_Extinguisher[")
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

	/** Set Fire Extinguisher Quantity.
		@param ext_qty Fire Extinguisher Quantity	  */
	public void setext_qty (int ext_qty)
	{
		set_Value (COLUMNNAME_ext_qty, Integer.valueOf(ext_qty));
	}

	/** Get Fire Extinguisher Quantity.
		@return Fire Extinguisher Quantity	  */
	public int getext_qty () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ext_qty);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Office Room = Office Room */
	public static final String LOCATION_OfficeRoom = "Office Room";
	/** Store Room(Chemical and General combined) = Store Room(Chemical and General combined) */
	public static final String LOCATION_StoreRoomChemicalAndGeneralCombined = "Store Room(Chemical and General combined)";
	/** Manufacturing/Maintenance/Production Section = Manufacturing/Maintenance/Production Section */
	public static final String LOCATION_ManufacturingMaintenanceProductionSection = "Manufacturing/Maintenance/Production Section";
	/** Generator/Boiler/Sub-Station = Generator/Boiler/Sub-Station */
	public static final String LOCATION_GeneratorBoilerSub_Station = "Generator/Boiler/Sub-Station";
	/** Chemical Store = Chemical Store */
	public static final String LOCATION_ChemicalStore = "Chemical Store";
	/** Set location.
		@param location location	  */
	public void setlocation (String location)
	{

		set_Value (COLUMNNAME_location, location);
	}

	/** Get location.
		@return location	  */
	public String getlocation () 
	{
		return (String)get_Value(COLUMNNAME_location);
	}

	/** ABC = ABC */
	public static final String LOC_TYPE_ABC = "ABC";
	/** CO2 = CO2 */
	public static final String LOC_TYPE_CO2 = "CO2";
	/** Foam = Foam */
	public static final String LOC_TYPE_Foam = "Foam";
	/** Set Type.
		@param loc_type Type	  */
	public void setloc_type (String loc_type)
	{

		set_Value (COLUMNNAME_loc_type, loc_type);
	}

	/** Get Type.
		@return Type	  */
	public String getloc_type () 
	{
		return (String)get_Value(COLUMNNAME_loc_type);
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

	/** Set T_ICFire_Extinguisher_UU.
		@param T_ICFire_Extinguisher_UU T_ICFire_Extinguisher_UU	  */
	public void setT_ICFire_Extinguisher_UU (String T_ICFire_Extinguisher_UU)
	{
		set_Value (COLUMNNAME_T_ICFire_Extinguisher_UU, T_ICFire_Extinguisher_UU);
	}

	/** Get T_ICFire_Extinguisher_UU.
		@return T_ICFire_Extinguisher_UU	  */
	public String getT_ICFire_Extinguisher_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ICFire_Extinguisher_UU);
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
}