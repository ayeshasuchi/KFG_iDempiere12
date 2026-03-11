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

/** Generated Model for LT_Tester
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_LT_Tester extends PO implements I_LT_Tester, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_LT_Tester (Properties ctx, int LT_Tester_ID, String trxName)
    {
      super (ctx, LT_Tester_ID, trxName);
      /** if (LT_Tester_ID == 0)
        {
			setListDetails (null);
			setLT_Tester_ID (0);
			setName (null);
        } */
    }

    /** Load Constructor */
    public X_LT_Tester (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_LT_Tester[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** C_BPartner_ID AD_Reference_ID=252 */
	public static final int C_BPARTNER_ID_AD_Reference_ID=252;
	/** Set Employee.
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Employee.
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** ListDetails AD_Reference_ID=1000035 */
	public static final int LISTDETAILS_AD_Reference_ID=1000035;
	/** Third Party = 10000000 */
	public static final String LISTDETAILS_ThirdParty = "10000000";
	/** In House = 10000001 */
	public static final String LISTDETAILS_InHouse = "10000001";
	/** Set List Details.
		@param ListDetails 
		List document details
	  */
	public void setListDetails (String ListDetails)
	{
		if (ListDetails == null) throw new IllegalArgumentException ("ListDetails is mandatory");
		if (ListDetails.equals("10000000") || ListDetails.equals("10000001")); else throw new IllegalArgumentException ("ListDetails Invalid value - " + ListDetails + " - Reference_ID=1000035 - 10000000 - 10000001");
		if (ListDetails.length() > 20)
		{
			log.warning("Length > 20 - truncated");
			ListDetails = ListDetails.substring(0, 20);
		}
		set_Value (COLUMNNAME_ListDetails, ListDetails);
	}

	/** Get List Details.
		@return List document details
	  */
	public String getListDetails () 
	{
		return (String)get_Value(COLUMNNAME_ListDetails);
	}

	/** Set LT_Tester.
		@param LT_Tester_ID LT_Tester	  */
	public void setLT_Tester_ID (int LT_Tester_ID)
	{
		if (LT_Tester_ID < 1)
			 throw new IllegalArgumentException ("LT_Tester_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_LT_Tester_ID, Integer.valueOf(LT_Tester_ID));
	}

	/** Get LT_Tester.
		@return LT_Tester	  */
	public int getLT_Tester_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Tester_ID);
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