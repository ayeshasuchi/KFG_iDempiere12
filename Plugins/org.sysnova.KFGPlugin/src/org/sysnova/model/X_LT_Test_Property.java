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

import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for LT_Test_Property
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_LT_Test_Property extends PO implements I_LT_Test_Property, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_LT_Test_Property (Properties ctx, int LT_Test_Property_ID, String trxName)
    {
      super (ctx, LT_Test_Property_ID, trxName);
      /** if (LT_Test_Property_ID == 0)
        {
			setLT_Test_Property_group (null);
			setLT_Test_Property_ID (0);
			setLT_Test_Property_type (null);
			setName (null);
        } */
    }

    /** Load Constructor */
    public X_LT_Test_Property (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_LT_Test_Property[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** LT_Test_Property_group AD_Reference_ID=1000037 */
	public static final int LT_TEST_PROPERTY_GROUP_AD_Reference_ID=1000037;
	/** Proximate = 10000006 */
	public static final String LT_TEST_PROPERTY_GROUP_Proximate = "10000006";
	/** Amino Acid = 10000007 */
	public static final String LT_TEST_PROPERTY_GROUP_AminoAcid = "10000007";
	/** Adulterants = 10000008 */
	public static final String LT_TEST_PROPERTY_GROUP_Adulterants = "10000008";
	/** Anti Nutritional = 10000009 */
	public static final String LT_TEST_PROPERTY_GROUP_AntiNutritional = "10000009";
	/** fatty Acid = 10000010 */
	public static final String LT_TEST_PROPERTY_GROUP_FattyAcid = "10000010";
	/** Heavy metals = 10000011 */
	public static final String LT_TEST_PROPERTY_GROUP_HeavyMetals = "10000011";
	/** Minerals = 10000012 */
	public static final String LT_TEST_PROPERTY_GROUP_Minerals = "10000012";
	/** Toxins = 10000013 */
	public static final String LT_TEST_PROPERTY_GROUP_Toxins = "10000013";
	/** Contaminants = 10000014 */
	public static final String LT_TEST_PROPERTY_GROUP_Contaminants = "10000014";
	/** Vitamins = 10000015 */
	public static final String LT_TEST_PROPERTY_GROUP_Vitamins = "10000015";
	/** Physical = 10000016 */
	public static final String LT_TEST_PROPERTY_GROUP_Physical = "10000016";
	/** Others = 10000017 */
	public static final String LT_TEST_PROPERTY_GROUP_Others = "10000017";
	/** Set Group List.
		@param LT_Test_Property_group 
		List document details
	  */
	public void setLT_Test_Property_group (String LT_Test_Property_group)
	{
		if (LT_Test_Property_group == null) throw new IllegalArgumentException ("LT_Test_Property_group is mandatory");
		if (LT_Test_Property_group.equals("10000006") || LT_Test_Property_group.equals("10000007") || LT_Test_Property_group.equals("10000008") || LT_Test_Property_group.equals("10000009") || LT_Test_Property_group.equals("10000010") || LT_Test_Property_group.equals("10000011") || LT_Test_Property_group.equals("10000012") || LT_Test_Property_group.equals("10000013") || LT_Test_Property_group.equals("10000014") || LT_Test_Property_group.equals("10000015") || LT_Test_Property_group.equals("10000016") || LT_Test_Property_group.equals("10000017")); else throw new IllegalArgumentException ("LT_Test_Property_group Invalid value - " + LT_Test_Property_group + " - Reference_ID=1000037 - 10000006 - 10000007 - 10000008 - 10000009 - 10000010 - 10000011 - 10000012 - 10000013 - 10000014 - 10000015 - 10000016 - 10000017");
		if (LT_Test_Property_group.length() > 22)
		{
			log.warning("Length > 22 - truncated");
			LT_Test_Property_group = LT_Test_Property_group.substring(0, 22);
		}
		set_Value (COLUMNNAME_LT_Test_Property_group, LT_Test_Property_group);
	}

	/** Get Group List.
		@return List document details
	  */
	public String getLT_Test_Property_group () 
	{
		return (String)get_Value(COLUMNNAME_LT_Test_Property_group);
	}

	/** Set LT_Test_Property.
		@param LT_Test_Property_ID LT_Test_Property	  */
	public void setLT_Test_Property_ID (int LT_Test_Property_ID)
	{
		if (LT_Test_Property_ID < 1)
			 throw new IllegalArgumentException ("LT_Test_Property_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_LT_Test_Property_ID, Integer.valueOf(LT_Test_Property_ID));
	}

	/** Get LT_Test_Property.
		@return LT_Test_Property	  */
	public int getLT_Test_Property_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Test_Property_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** LT_Test_Property_type AD_Reference_ID=1000036 */
	public static final int LT_TEST_PROPERTY_TYPE_AD_Reference_ID=1000036;
	/** Number = 10000002 */
	public static final String LT_TEST_PROPERTY_TYPE_Number = "10000002";
	/** Character = 10000003 */
	public static final String LT_TEST_PROPERTY_TYPE_Character = "10000003";
	/** Boolean = 10000004 */
	public static final String LT_TEST_PROPERTY_TYPE_Boolean = "10000004";
	/** Percentage (%) = 10000005 */
	public static final String LT_TEST_PROPERTY_TYPE_Percentage = "10000005";
	/** Set Test List .
		@param LT_Test_Property_type 
		List document details
	  */
	public void setLT_Test_Property_type (String LT_Test_Property_type)
	{
		if (LT_Test_Property_type == null) throw new IllegalArgumentException ("LT_Test_Property_type is mandatory");
		if (LT_Test_Property_type.equals("10000002") || LT_Test_Property_type.equals("10000003") || LT_Test_Property_type.equals("10000004") || LT_Test_Property_type.equals("10000005")); else throw new IllegalArgumentException ("LT_Test_Property_type Invalid value - " + LT_Test_Property_type + " - Reference_ID=1000036 - 10000002 - 10000003 - 10000004 - 10000005");
		if (LT_Test_Property_type.length() > 22)
		{
			log.warning("Length > 22 - truncated");
			LT_Test_Property_type = LT_Test_Property_type.substring(0, 22);
		}
		set_Value (COLUMNNAME_LT_Test_Property_type, LT_Test_Property_type);
	}

	/** Get Test List .
		@return List document details
	  */
	public String getLT_Test_Property_type () 
	{
		return (String)get_Value(COLUMNNAME_LT_Test_Property_type);
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		if (Name == null)
			throw new IllegalArgumentException ("Name is mandatory.");

		if (Name.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			Name = Name.substring(0, 100);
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

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{

		if (Value != null && Value.length() > 22)
		{
			log.warning("Length > 22 - truncated");
			Value = Value.substring(0, 22);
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
}