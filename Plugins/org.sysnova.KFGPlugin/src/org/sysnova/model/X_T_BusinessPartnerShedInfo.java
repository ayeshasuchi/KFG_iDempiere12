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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_BusinessPartnerShedInfo
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_BusinessPartnerShedInfo extends PO implements I_T_BusinessPartnerShedInfo, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220516L;

    /** Standard Constructor */
    public X_T_BusinessPartnerShedInfo (Properties ctx, int T_BusinessPartnerShedInfo_ID, String trxName)
    {
      super (ctx, T_BusinessPartnerShedInfo_ID, trxName);
      /** if (T_BusinessPartnerShedInfo_ID == 0)
        {
			setT_BusinessPartnerShedInfo_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_BusinessPartnerShedInfo (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_BusinessPartnerShedInfo[")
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

	/** Set farmsize.
		@param farmsize farmsize	  */
	public void setfarmsize (BigDecimal farmsize)
	{
		set_Value (COLUMNNAME_farmsize, farmsize);
	}

	/** Get farmsize.
		@return farmsize	  */
	public BigDecimal getfarmsize () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_farmsize);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Length.
		@param Length Length	  */
	public void setLength (BigDecimal Length)
	{
		set_Value (COLUMNNAME_Length, Length);
	}

	/** Get Length.
		@return Length	  */
	public BigDecimal getLength () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Length);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set shedno.
		@param shedno shedno	  */
	public void setshedno (int shedno)
	{
		set_Value (COLUMNNAME_shedno, Integer.valueOf(shedno));
	}

	/** Get shedno.
		@return shedno	  */
	public int getshedno () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_shedno);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_T_BusinessPartnerInfo getT_BusinessPartnerInfo() throws RuntimeException
    {
		return (I_T_BusinessPartnerInfo)MTable.get(getCtx(), I_T_BusinessPartnerInfo.Table_Name)
			.getPO(getT_BusinessPartnerInfo_ID(), get_TrxName());	}

	/** Set T_BusinessPartnerInfo.
		@param T_BusinessPartnerInfo_ID T_BusinessPartnerInfo	  */
	public void setT_BusinessPartnerInfo_ID (int T_BusinessPartnerInfo_ID)
	{
		if (T_BusinessPartnerInfo_ID < 1) 
			set_Value (COLUMNNAME_T_BusinessPartnerInfo_ID, null);
		else 
			set_Value (COLUMNNAME_T_BusinessPartnerInfo_ID, Integer.valueOf(T_BusinessPartnerInfo_ID));
	}

	/** Get T_BusinessPartnerInfo.
		@return T_BusinessPartnerInfo	  */
	public int getT_BusinessPartnerInfo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BusinessPartnerInfo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BusinessPartnerShedInfo.
		@param T_BusinessPartnerShedInfo_ID T_BusinessPartnerShedInfo	  */
	public void setT_BusinessPartnerShedInfo_ID (int T_BusinessPartnerShedInfo_ID)
	{
		if (T_BusinessPartnerShedInfo_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_BusinessPartnerShedInfo_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_BusinessPartnerShedInfo_ID, Integer.valueOf(T_BusinessPartnerShedInfo_ID));
	}

	/** Get T_BusinessPartnerShedInfo.
		@return T_BusinessPartnerShedInfo	  */
	public int getT_BusinessPartnerShedInfo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BusinessPartnerShedInfo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BusinessPartnerShedInfo_UU.
		@param T_BusinessPartnerShedInfo_UU T_BusinessPartnerShedInfo_UU	  */
	public void setT_BusinessPartnerShedInfo_UU (String T_BusinessPartnerShedInfo_UU)
	{
		set_Value (COLUMNNAME_T_BusinessPartnerShedInfo_UU, T_BusinessPartnerShedInfo_UU);
	}

	/** Get T_BusinessPartnerShedInfo_UU.
		@return T_BusinessPartnerShedInfo_UU	  */
	public String getT_BusinessPartnerShedInfo_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_BusinessPartnerShedInfo_UU);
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

	/** Set Width.
		@param Width Width	  */
	public void setWidth (BigDecimal Width)
	{
		set_Value (COLUMNNAME_Width, Width);
	}

	/** Get Width.
		@return Width	  */
	public BigDecimal getWidth () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Width);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/*
	 * by ayesha @20jun2023 for Line officer in import BP
	 */

	public void setLineOfficer_ID (int LineOfficer_ID)
	{
		if (LineOfficer_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_LineOfficer_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_LineOfficer_ID, Integer.valueOf(LineOfficer_ID));
	}
	
	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getLineOfficer_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LineOfficer_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	//end
	
}
