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
import org.compiere.model.I_M_Locator;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_Unproductive
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_Unproductive extends PO implements I_T_Unproductive, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220109L;

    /** Standard Constructor */
    public X_T_Unproductive (Properties ctx, int T_Unproductive_ID, String trxName)
    {
      super (ctx, T_Unproductive_ID, trxName);
      /** if (T_Unproductive_ID == 0)
        {
			setT_Unproductive_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Unproductive (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Unproductive[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Set Date.
		@param Date1 
		Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1)
	{
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1 () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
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

	public I_M_Locator getM_Locator() throws RuntimeException
    {
		return (I_M_Locator)MTable.get(getCtx(), I_M_Locator.Table_Name)
			.getPO(getM_Locator_ID(), get_TrxName());	}

	/** Set Locator.
		@param M_Locator_ID 
		Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_Locator_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
	}

	/** Get Locator.
		@return Warehouse Locator
	  */
	public int getM_Locator_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	public org.compiere.model.I_M_Warehouse getM_Warehouse() throws RuntimeException
    {
		return (org.compiere.model.I_M_Warehouse)MTable.get(getCtx(), org.compiere.model.I_M_Warehouse.Table_Name)
			.getPO(getM_Warehouse_ID(), get_TrxName());	}

	/** Set Warehouse.
		@param M_Warehouse_ID 
		Storage Warehouse and Service Point
	  */
	public void setM_Warehouse_ID (int M_Warehouse_ID)
	{
		if (M_Warehouse_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_Warehouse_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_Warehouse_ID, Integer.valueOf(M_Warehouse_ID));
	}

	/** Get Warehouse.
		@return Storage Warehouse and Service Point
	  */
	public int getM_Warehouse_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Warehouse_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set SoldAmt.
		@param SoldAmt 
		Sold Bird Amount
	  */
	public void setSoldAmt (BigDecimal SoldAmt)
	{
		set_Value (COLUMNNAME_SoldAmt, SoldAmt);
	}

	/** Get SoldAmt.
		@return Sold Bird Amount
	  */
	public BigDecimal getSoldAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SoldAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set SoldQty.
		@param SoldQty SoldQty	  */
	public void setSoldQty (BigDecimal SoldQty)
	{
		set_Value (COLUMNNAME_SoldQty, SoldQty);
	}

	/** Get SoldQty.
		@return SoldQty	  */
	public BigDecimal getSoldQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SoldQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set SoldWeight.
		@param SoldWeight 
		Sold Bird Weight
	  */
	public void setSoldWeight (BigDecimal SoldWeight)
	{
		set_Value (COLUMNNAME_SoldWeight, SoldWeight);
	}

	/** Get SoldWeight.
		@return Sold Bird Weight
	  */
	public BigDecimal getSoldWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SoldWeight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_ProductionData getT_ProductionData() throws RuntimeException
    {
		return (I_T_ProductionData)MTable.get(getCtx(), I_T_ProductionData.Table_Name)
			.getPO(getT_ProductionData_ID(), get_TrxName());	}

	/** Set T_ProductionData.
		@param T_ProductionData_ID T_ProductionData	  */
	public void setT_ProductionData_ID (int T_ProductionData_ID)
	{
		if (T_ProductionData_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ProductionData_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ProductionData_ID, Integer.valueOf(T_ProductionData_ID));
	}

	/** Get T_ProductionData.
		@return T_ProductionData	  */
	public int getT_ProductionData_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProductionData_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Unproductive.
		@param T_Unproductive_ID T_Unproductive	  */
	public void setT_Unproductive_ID (int T_Unproductive_ID)
	{
		if (T_Unproductive_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Unproductive_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Unproductive_ID, Integer.valueOf(T_Unproductive_ID));
	}

	/** Get T_Unproductive.
		@return T_Unproductive	  */
	public int getT_Unproductive_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Unproductive_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Unproductive_UU.
		@param T_Unproductive_UU T_Unproductive_UU	  */
	public void setT_Unproductive_UU (String T_Unproductive_UU)
	{
		set_Value (COLUMNNAME_T_Unproductive_UU, T_Unproductive_UU);
	}

	/** Get T_Unproductive_UU.
		@return T_Unproductive_UU	  */
	public String getT_Unproductive_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_Unproductive_UU);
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