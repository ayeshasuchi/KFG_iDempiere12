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
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_BudgetProductionLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_BudgetProductionLine extends PO implements I_T_BudgetProductionLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260303L;

    /** Standard Constructor */
    public X_T_BudgetProductionLine (Properties ctx, int T_BudgetProductionLine_ID, String trxName)
    {
      super (ctx, T_BudgetProductionLine_ID, trxName);
      /** if (T_BudgetProductionLine_ID == 0)
        {
			setT_BudgetProductionLine_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_BudgetProductionLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_BudgetProductionLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_ElementValue getAccount() throws RuntimeException
    {
		return (org.compiere.model.I_C_ElementValue)MTable.get(getCtx(), org.compiere.model.I_C_ElementValue.Table_Name)
			.getPO(getAccount_ID(), get_TrxName());	}

	/** Set Account.
		@param Account_ID 
		Account used
	  */
	public void setAccount_ID (int Account_ID)
	{
		if (Account_ID < 1) 
			set_Value (COLUMNNAME_Account_ID, null);
		else 
			set_Value (COLUMNNAME_Account_ID, Integer.valueOf(Account_ID));
	}

	/** Get Account.
		@return Account used
	  */
	public int getAccount_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Account_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Amount Credit.
		@param AmountCr Amount Credit	  */
	public void setAmountCr (BigDecimal AmountCr)
	{
		set_Value (COLUMNNAME_AmountCr, AmountCr);
	}

	/** Get Amount Credit.
		@return Amount Credit	  */
	public BigDecimal getAmountCr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AmountCr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Amount Debit.
		@param AmountDr Amount Debit	  */
	public void setAmountDr (BigDecimal AmountDr)
	{
		set_Value (COLUMNNAME_AmountDr, AmountDr);
	}

	/** Get Amount Debit.
		@return Amount Debit	  */
	public BigDecimal getAmountDr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AmountDr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException
    {
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_Name)
			.getPO(getC_Period_ID(), get_TrxName());	}

	/** Set Period.
		@param C_Period_ID 
		Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1) 
			set_Value (COLUMNNAME_C_Period_ID, null);
		else 
			set_Value (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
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

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getM_Product_ID(), get_TrxName());	}

	/** Set Product.
		@param M_Product_ID 
		Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID)
	{
		if (M_Product_ID < 1) 
			set_Value (COLUMNNAME_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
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

	/** Set Quantity.
		@param Qty 
		Quantity
	  */
	public void setQty (BigDecimal Qty)
	{
		set_Value (COLUMNNAME_Qty, Qty);
	}

	/** Get Quantity.
		@return Quantity
	  */
	public BigDecimal getQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Rate.
		@param Rate 
		Rate or Tax or Exchange
	  */
	public void setRate (BigDecimal Rate)
	{
		set_Value (COLUMNNAME_Rate, Rate);
	}

	/** Get Rate.
		@return Rate or Tax or Exchange
	  */
	public BigDecimal getRate () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Rate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Status AD_Reference_ID=53239 */
	public static final int STATUS_AD_Reference_ID=53239;
	/** In Progress = IP */
	public static final String STATUS_InProgress = "IP";
	/** Completed = CO */
	public static final String STATUS_Completed = "CO";
	/** Error = ER */
	public static final String STATUS_Error = "ER";
	/** Set Status.
		@param Status 
		Status of the currently running check
	  */
	public void setStatus (String Status)
	{

		set_ValueNoCheck (COLUMNNAME_Status, Status);
	}

	/** Get Status.
		@return Status of the currently running check
	  */
	public String getStatus () 
	{
		return (String)get_Value(COLUMNNAME_Status);
	}

	public I_T_BudgetProduction getT_BudgetProduction() throws RuntimeException
    {
		return (I_T_BudgetProduction)MTable.get(getCtx(), I_T_BudgetProduction.Table_Name)
			.getPO(getT_BudgetProduction_ID(), get_TrxName());	}

	/** Set Budget Production.
		@param T_BudgetProduction_ID Budget Production	  */
	public void setT_BudgetProduction_ID (int T_BudgetProduction_ID)
	{
		if (T_BudgetProduction_ID < 1) 
			set_Value (COLUMNNAME_T_BudgetProduction_ID, null);
		else 
			set_Value (COLUMNNAME_T_BudgetProduction_ID, Integer.valueOf(T_BudgetProduction_ID));
	}

	/** Get Budget Production.
		@return Budget Production	  */
	public int getT_BudgetProduction_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BudgetProduction_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Budget Production Line.
		@param T_BudgetProductionLine_ID Budget Production Line	  */
	public void setT_BudgetProductionLine_ID (int T_BudgetProductionLine_ID)
	{
		if (T_BudgetProductionLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_BudgetProductionLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_BudgetProductionLine_ID, Integer.valueOf(T_BudgetProductionLine_ID));
	}

	/** Get Budget Production Line.
		@return Budget Production Line	  */
	public int getT_BudgetProductionLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BudgetProductionLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BudgetProductionLine_UU.
		@param T_BudgetProductionLine_UU T_BudgetProductionLine_UU	  */
	public void setT_BudgetProductionLine_UU (String T_BudgetProductionLine_UU)
	{
		set_Value (COLUMNNAME_T_BudgetProductionLine_UU, T_BudgetProductionLine_UU);
	}

	/** Get T_BudgetProductionLine_UU.
		@return T_BudgetProductionLine_UU	  */
	public String getT_BudgetProductionLine_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_BudgetProductionLine_UU);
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