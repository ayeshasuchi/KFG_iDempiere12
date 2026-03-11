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
/** Generated Model for T_BID_Extend
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_BID_Extend extends PO implements I_T_BID_Extend, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240206L;

    /** Standard Constructor */
    public X_T_BID_Extend (Properties ctx, int T_BID_Extend_ID, String trxName)
    {
      super (ctx, T_BID_Extend_ID, trxName);
      /** if (T_BID_Extend_ID == 0)
        {
			setT_BID_Extend_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_BID_Extend (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_BID_Extend[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Date To.
		@param DateTo 
		End date of a date range
	  */
	public void setDateTo (Timestamp DateTo)
	{
		set_Value (COLUMNNAME_DateTo, DateTo);
	}

	/** Get Date To.
		@return End date of a date range
	  */
	public Timestamp getDateTo () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTo);
	}

	/** Set Decision date.
		@param DecisionDate Decision date	  */
	public void setDecisionDate (Timestamp DecisionDate)
	{
		set_Value (COLUMNNAME_DecisionDate, DecisionDate);
	}

	/** Get Decision date.
		@return Decision date	  */
	public Timestamp getDecisionDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DecisionDate);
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

	public I_M_BID getM_BID() throws RuntimeException
    {
		return (I_M_BID)MTable.get(getCtx(), I_M_BID.Table_Name)
			.getPO(getM_BID_ID(), get_TrxName());	}

	/** Set M_BID.
		@param M_BID_ID M_BID	  */
	public void setM_BID_ID (int M_BID_ID)
	{
		if (M_BID_ID < 1) 
			set_Value (COLUMNNAME_M_BID_ID, null);
		else 
			set_Value (COLUMNNAME_M_BID_ID, Integer.valueOf(M_BID_ID));
	}

	/** Get M_BID.
		@return M_BID	  */
	public int getM_BID_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BID_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BID_Extend.
		@param T_BID_Extend_ID T_BID_Extend	  */
	public void setT_BID_Extend_ID (int T_BID_Extend_ID)
	{
		if (T_BID_Extend_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_BID_Extend_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_BID_Extend_ID, Integer.valueOf(T_BID_Extend_ID));
	}

	/** Get T_BID_Extend.
		@return T_BID_Extend	  */
	public int getT_BID_Extend_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BID_Extend_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BID_Extend_UU.
		@param T_BID_Extend_UU T_BID_Extend_UU	  */
	public void setT_BID_Extend_UU (String T_BID_Extend_UU)
	{
		set_Value (COLUMNNAME_T_BID_Extend_UU, T_BID_Extend_UU);
	}

	/** Get T_BID_Extend_UU.
		@return T_BID_Extend_UU	  */
	public String getT_BID_Extend_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_BID_Extend_UU);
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