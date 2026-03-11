/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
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
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_M_Product;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_RawMaterialPurchase
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS - $Id$ */
public class X_T_RawMaterialPurchase extends PO implements I_T_RawMaterialPurchase, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20151008L;

    /** Standard Constructor */
    public X_T_RawMaterialPurchase (Properties ctx, int T_RawMaterialPurchase_ID, String trxName)
    {
      super (ctx, T_RawMaterialPurchase_ID, trxName);
      /** if (T_RawMaterialPurchase_ID == 0)
        {
			setT_RawMaterialPurchase_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_RawMaterialPurchase (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_RawMaterialPurchase[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set BomName.
		@param BomName BomName	  */
	public void setBomName (String BomName)
	{
		set_Value (COLUMNNAME_BomName, BomName);
	}

	/** Get BomName.
		@return BomName	  */
	public String getBomName () 
	{
		return (String)get_Value(COLUMNNAME_BomName);
	}

	/** Set BomNeed.
		@param BomNeed BomNeed	  */
	public void setBomNeed (BigDecimal BomNeed)
	{
		set_Value (COLUMNNAME_BomNeed, BomNeed);
	}

	/** Get BomNeed.
		@return BomNeed	  */
	public BigDecimal getBomNeed () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BomNeed);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set BomNeedFinalQty.
		@param BomNeedFinalQty BomNeedFinalQty	  */
	public void setBomNeedFinalQty (BigDecimal BomNeedFinalQty)
	{
		set_Value (COLUMNNAME_BomNeedFinalQty, BomNeedFinalQty);
	}

	/** Get BomNeedFinalQty.
		@return BomNeedFinalQty	  */
	public BigDecimal getBomNeedFinalQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BomNeedFinalQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set BOM_Product_ID.
		@param BOM_Product_ID BOM_Product_ID	  */
	public void setBOM_Product_ID (int BOM_Product_ID)
	{
		if (BOM_Product_ID < 1) 
			set_Value (COLUMNNAME_BOM_Product_ID, null);
		else 
			set_Value (COLUMNNAME_BOM_Product_ID, Integer.valueOf(BOM_Product_ID));
	}

	/** Get BOM_Product_ID.
		@return BOM_Product_ID	  */
	public int getBOM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_BOM_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set BomProductValue.
		@param BomProductValue BomProductValue	  */
	public void setBomProductValue (String BomProductValue)
	{
		set_Value (COLUMNNAME_BomProductValue, BomProductValue);
	}

	/** Get BomProductValue.
		@return BomProductValue	  */
	public String getBomProductValue () 
	{
		return (String)get_Value(COLUMNNAME_BomProductValue);
	}

	/** Set Date Promised.
		@param DatePromised 
		Date Order was promised
	  */
	public void setDatePromised (Timestamp DatePromised)
	{
		set_Value (COLUMNNAME_DatePromised, DatePromised);
	}

	/** Get Date Promised.
		@return Date Order was promised
	  */
	public Timestamp getDatePromised () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DatePromised);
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

	/** Set ForecastQty.
		@param ForecastQty ForecastQty	  */
	public void setForecastQty (BigDecimal ForecastQty)
	{
		set_Value (COLUMNNAME_ForecastQty, ForecastQty);
	}

	/** Get ForecastQty.
		@return ForecastQty	  */
	public BigDecimal getForecastQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ForecastQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	public I_M_Product getM_Product() throws RuntimeException
    {
		return (I_M_Product)MTable.get(getCtx(), I_M_Product.Table_Name)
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

	/** Set OnHandBomQty.
		@param OnHandBomQty OnHandBomQty	  */
	public void setOnHandBomQty (BigDecimal OnHandBomQty)
	{
		set_Value (COLUMNNAME_OnHandBomQty, OnHandBomQty);
	}

	/** Get OnHandBomQty.
		@return OnHandBomQty	  */
	public BigDecimal getOnHandBomQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_OnHandBomQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set OnPurchasedQty.
		@param OnPurchasedQty OnPurchasedQty	  */
	public void setOnPurchasedQty (BigDecimal OnPurchasedQty)
	{
		set_Value (COLUMNNAME_OnPurchasedQty, OnPurchasedQty);
	}

	/** Get OnPurchasedQty.
		@return OnPurchasedQty	  */
	public BigDecimal getOnPurchasedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_OnPurchasedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Product.
		@param Product Product	  */
	public void setProduct (String Product)
	{
		set_Value (COLUMNNAME_Product, Product);
	}

	/** Get Product.
		@return Product	  */
	public String getProduct () 
	{
		return (String)get_Value(COLUMNNAME_Product);
	}

	/** Set ProductNeedQty.
		@param ProductNeedQty ProductNeedQty	  */
	public void setProductNeedQty (BigDecimal ProductNeedQty)
	{
		set_Value (COLUMNNAME_ProductNeedQty, ProductNeedQty);
	}

	/** Get ProductNeedQty.
		@return ProductNeedQty	  */
	public BigDecimal getProductNeedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ProductNeedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Product Key.
		@param ProductValue 
		Key of the Product
	  */
	public void setProductValue (String ProductValue)
	{
		set_Value (COLUMNNAME_ProductValue, ProductValue);
	}

	/** Get Product Key.
		@return Key of the Product
	  */
	public String getProductValue () 
	{
		return (String)get_Value(COLUMNNAME_ProductValue);
	}

	/** Set PurchaseScheduleDate.
		@param PurchaseScheduleDate PurchaseScheduleDate	  */
	public void setPurchaseScheduleDate (Timestamp PurchaseScheduleDate)
	{
		set_Value (COLUMNNAME_PurchaseScheduleDate, PurchaseScheduleDate);
	}

	/** Get PurchaseScheduleDate.
		@return PurchaseScheduleDate	  */
	public Timestamp getPurchaseScheduleDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_PurchaseScheduleDate);
	}

	/** Set Quantity.
		@param QtyBOM 
		Indicate the Quantity  use in this BOM
	  */
	public void setQtyBOM (BigDecimal QtyBOM)
	{
		set_Value (COLUMNNAME_QtyBOM, QtyBOM);
	}

	/** Get Quantity.
		@return Indicate the Quantity  use in this BOM
	  */
	public BigDecimal getQtyBOM () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyBOM);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set StoreQty.
		@param StoreQty StoreQty	  */
	public void setStoreQty (BigDecimal StoreQty)
	{
		set_Value (COLUMNNAME_StoreQty, StoreQty);
	}

	/** Get StoreQty.
		@return StoreQty	  */
	public BigDecimal getStoreQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_StoreQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_RawMaterialPurchase.
		@param T_RawMaterialPurchase_ID T_RawMaterialPurchase	  */
	public void setT_RawMaterialPurchase_ID (int T_RawMaterialPurchase_ID)
	{
		if (T_RawMaterialPurchase_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_RawMaterialPurchase_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_RawMaterialPurchase_ID, Integer.valueOf(T_RawMaterialPurchase_ID));
	}

	/** Get T_RawMaterialPurchase.
		@return T_RawMaterialPurchase	  */
	public int getT_RawMaterialPurchase_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_RawMaterialPurchase_ID);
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