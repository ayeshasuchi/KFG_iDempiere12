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

import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;

/** Generated Model for T_OutstandingSMS
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_OutstandingSMS extends PO implements I_T_OutstandingSMS, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260904L;

    /** Standard Constructor */
    public X_T_OutstandingSMS (Properties ctx, int T_OutstandingSMS_ID, String trxName)
    {
      super (ctx, T_OutstandingSMS_ID, trxName);
      /** if (T_OutstandingSMS_ID == 0)
        {
			setT_OutstandingSMS_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_OutstandingSMS (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_OutstandingSMS[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Amount.
		@param Amount 
		Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
    {
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_Name)
			.getPO(getC_BPartner_ID(), get_TrxName());	}

	/** Set Business Partner .
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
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

	/** Set Phone.
		@param Phone 
		Identifies a telephone number
	  */
	public void setPhone (String Phone)
	{
		set_ValueNoCheck (COLUMNNAME_Phone, Phone);
	}

	/** Get Phone.
		@return Identifies a telephone number
	  */
	public String getPhone () 
	{
		return (String)get_Value(COLUMNNAME_Phone);
	}

	/** Set Customer Outstanding SMS.
		@param T_OutstandingSMS_ID Customer Outstanding SMS	  */
	public void setT_OutstandingSMS_ID (int T_OutstandingSMS_ID)
	{
		if (T_OutstandingSMS_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_OutstandingSMS_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_OutstandingSMS_ID, Integer.valueOf(T_OutstandingSMS_ID));
	}

	/** Get Customer Outstanding SMS.
		@return Customer Outstanding SMS	  */
	public int getT_OutstandingSMS_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_OutstandingSMS_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_OutstandingSMS_UU.
		@param T_OutstandingSMS_UU T_OutstandingSMS_UU	  */
	public void setT_OutstandingSMS_UU (String T_OutstandingSMS_UU)
	{
		set_Value (COLUMNNAME_T_OutstandingSMS_UU, T_OutstandingSMS_UU);
	}

	/** Get T_OutstandingSMS_UU.
		@return T_OutstandingSMS_UU	  */
	public String getT_OutstandingSMS_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_OutstandingSMS_UU);
	}
}