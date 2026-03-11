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
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_PurchaseBillSubline
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_PurchaseBillSubline extends PO implements I_T_PurchaseBillSubline, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20211025L;

    /** Standard Constructor */
    public X_T_PurchaseBillSubline (Properties ctx, int T_PurchaseBillSubline_ID, String trxName)
    {
      super (ctx, T_PurchaseBillSubline_ID, trxName);
      /** if (T_PurchaseBillSubline_ID == 0)
        {
			setT_PurchaseBillSubline_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_PurchaseBillSubline (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_PurchaseBillSubline[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set billamount.
		@param billamount billamount	  */
	public void setbillamount (BigDecimal billamount)
	{
		set_Value (COLUMNNAME_billamount, billamount);
	}

	/** Get billamount.
		@return billamount	  */
	public BigDecimal getbillamount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_billamount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set billno.
		@param billno billno	  */
	public void setbillno (String billno)
	{
		set_Value (COLUMNNAME_billno, billno);
	}

	/** Get billno.
		@return billno	  */
	public String getbillno () 
	{
		return (String)get_Value(COLUMNNAME_billno);
	}

	public org.compiere.model.I_C_Invoice getC_Invoice() throws RuntimeException
    {
		return (org.compiere.model.I_C_Invoice)MTable.get(getCtx(), org.compiere.model.I_C_Invoice.Table_Name)
			.getPO(getC_Invoice_ID(), get_TrxName());	}

	/** Set Invoice.
		@param C_Invoice_ID 
		Invoice Identifier
	  */
	public void setC_Invoice_ID (int C_Invoice_ID)
	{
		if (C_Invoice_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Invoice_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Invoice_ID, Integer.valueOf(C_Invoice_ID));
	}

	/** Get Invoice.
		@return Invoice Identifier
	  */
	public int getC_Invoice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Invoice_ID);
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

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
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

	/** Set T_PurchaseBillSubline.
		@param T_PurchaseBillSubline_ID T_PurchaseBillSubline	  */
	public void setT_PurchaseBillSubline_ID (int T_PurchaseBillSubline_ID)
	{
		if (T_PurchaseBillSubline_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_PurchaseBillSubline_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_PurchaseBillSubline_ID, Integer.valueOf(T_PurchaseBillSubline_ID));
	}

	/** Get T_PurchaseBillSubline.
		@return T_PurchaseBillSubline	  */
	public int getT_PurchaseBillSubline_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_PurchaseBillSubline_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_PurchaseBillSubline_UU.
		@param T_PurchaseBillSubline_UU T_PurchaseBillSubline_UU	  */
	public void setT_PurchaseBillSubline_UU (String T_PurchaseBillSubline_UU)
	{
		set_Value (COLUMNNAME_T_PurchaseBillSubline_UU, T_PurchaseBillSubline_UU);
	}

	/** Get T_PurchaseBillSubline_UU.
		@return T_PurchaseBillSubline_UU	  */
	public String getT_PurchaseBillSubline_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_PurchaseBillSubline_UU);
	}

	public I_T_PurchaseBillSubmission getT_PurchaseBillSubmission() throws RuntimeException
    {
		return (I_T_PurchaseBillSubmission)MTable.get(getCtx(), I_T_PurchaseBillSubmission.Table_Name)
			.getPO(getT_PurchaseBillSubmission_ID(), get_TrxName());	}

	/** Set T_PurchaseBillSubmission.
		@param T_PurchaseBillSubmission_ID T_PurchaseBillSubmission	  */
	public void setT_PurchaseBillSubmission_ID (int T_PurchaseBillSubmission_ID)
	{
		if (T_PurchaseBillSubmission_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_PurchaseBillSubmission_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_PurchaseBillSubmission_ID, Integer.valueOf(T_PurchaseBillSubmission_ID));
	}

	/** Get T_PurchaseBillSubmission.
		@return T_PurchaseBillSubmission	  */
	public int getT_PurchaseBillSubmission_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_PurchaseBillSubmission_ID);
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