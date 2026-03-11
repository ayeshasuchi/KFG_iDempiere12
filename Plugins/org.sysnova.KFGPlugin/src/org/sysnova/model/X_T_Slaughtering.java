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
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_Slaughtering
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_Slaughtering extends PO implements I_T_Slaughtering, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230218L;

    /** Standard Constructor */
    public X_T_Slaughtering (Properties ctx, int T_Slaughtering_ID, String trxName)
    {
      super (ctx, T_Slaughtering_ID, trxName);
      /** if (T_Slaughtering_ID == 0)
        {
			setT_Slaughtering_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_Slaughtering (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Slaughtering[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Date Confirm.
		@param DateConfirm 
		Date Confirm of this Order
	  */
	public void setDateConfirm (Timestamp DateConfirm)
	{
		set_ValueNoCheck (COLUMNNAME_DateConfirm, DateConfirm);
	}

	/** Get Date Confirm.
		@return Date Confirm of this Order
	  */
	public Timestamp getDateConfirm () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateConfirm);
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

	/** Set mortalitykg.
		@param mortalitykg mortalitykg	  */
	public void setmortalitykg (BigDecimal mortalitykg)
	{
		set_Value (COLUMNNAME_mortalitykg, mortalitykg);
	}

	/** Get mortalitykg.
		@return mortalitykg	  */
	public BigDecimal getmortalitykg () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_mortalitykg);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set mortalitypcs.
		@param mortalitypcs mortalitypcs	  */
	public void setmortalitypcs (BigDecimal mortalitypcs)
	{
		set_Value (COLUMNNAME_mortalitypcs, mortalitypcs);
	}

	/** Get mortalitypcs.
		@return mortalitypcs	  */
	public BigDecimal getmortalitypcs () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_mortalitypcs);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_M_Production getM_Production() throws RuntimeException
    {
		return (org.compiere.model.I_M_Production)MTable.get(getCtx(), org.compiere.model.I_M_Production.Table_Name)
			.getPO(getM_Production_ID(), get_TrxName());	}

	/** Set Production.
		@param M_Production_ID 
		Plan for producing a product
	  */
	public void setM_Production_ID (int M_Production_ID)
	{
		if (M_Production_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_Production_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_Production_ID, Integer.valueOf(M_Production_ID));
	}

	/** Get Production.
		@return Plan for producing a product
	  */
	public int getM_Production_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Production_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set recvlivebirdkg.
		@param recvlivebirdkg recvlivebirdkg	  */
	public void setrecvlivebirdkg (BigDecimal recvlivebirdkg)
	{
		set_Value (COLUMNNAME_recvlivebirdkg, recvlivebirdkg);
	}

	/** Get recvlivebirdkg.
		@return recvlivebirdkg	  */
	public BigDecimal getrecvlivebirdkg () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_recvlivebirdkg);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set recvlivebirdpcs.
		@param recvlivebirdpcs recvlivebirdpcs	  */
	public void setrecvlivebirdpcs (BigDecimal recvlivebirdpcs)
	{
		set_Value (COLUMNNAME_recvlivebirdpcs, recvlivebirdpcs);
	}

	/** Get recvlivebirdpcs.
		@return recvlivebirdpcs	  */
	public BigDecimal getrecvlivebirdpcs () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_recvlivebirdpcs);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_Slaughtering.
		@param T_Slaughtering_ID T_Slaughtering	  */
	public void setT_Slaughtering_ID (int T_Slaughtering_ID)
	{
		if (T_Slaughtering_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Slaughtering_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Slaughtering_ID, Integer.valueOf(T_Slaughtering_ID));
	}

	/** Get T_Slaughtering.
		@return T_Slaughtering	  */
	public int getT_Slaughtering_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Slaughtering_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Slaughtering_UU.
		@param T_Slaughtering_UU T_Slaughtering_UU	  */
	public void setT_Slaughtering_UU (String T_Slaughtering_UU)
	{
		set_Value (COLUMNNAME_T_Slaughtering_UU, T_Slaughtering_UU);
	}

	/** Get T_Slaughtering_UU.
		@return T_Slaughtering_UU	  */
	public String getT_Slaughtering_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_Slaughtering_UU);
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