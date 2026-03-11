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
/** Generated Model for T_ProformaInvoiceLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ProformaInvoiceLine extends PO implements I_T_ProformaInvoiceLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220308L;

    /** Standard Constructor */
    public X_T_ProformaInvoiceLine (Properties ctx, int T_ProformaInvoiceLine_ID, String trxName)
    {
      super (ctx, T_ProformaInvoiceLine_ID, trxName);
      /** if (T_ProformaInvoiceLine_ID == 0)
        {
			setM_Product_ID (0);
			setPrice (Env.ZERO);
			setQtyOrdered (Env.ZERO);
			setT_ProformaInvoice_ID (0);
			setT_ProformaInvoiceLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_ProformaInvoiceLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ProformaInvoiceLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_UOM getC_UOM() throws RuntimeException
    {
		return (org.compiere.model.I_C_UOM)MTable.get(getCtx(), org.compiere.model.I_C_UOM.Table_Name)
			.getPO(getC_UOM_ID(), get_TrxName());	}

	/** Set UOM.
		@param C_UOM_ID 
		Unit of Measure
	  */
	public void setC_UOM_ID (int C_UOM_ID)
	{
		if (C_UOM_ID < 1) 
			set_Value (COLUMNNAME_C_UOM_ID, null);
		else 
			set_Value (COLUMNNAME_C_UOM_ID, Integer.valueOf(C_UOM_ID));
	}

	/** Get UOM.
		@return Unit of Measure
	  */
	public int getC_UOM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_UOM_ID);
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

	/** Set Price.
		@param Price 
		Price
	  */
	public void setPrice (BigDecimal Price)
	{
		set_Value (COLUMNNAME_Price, Price);
	}

	/** Get Price.
		@return Price
	  */
	public BigDecimal getPrice () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Price);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Ordered Quantity.
		@param QtyOrdered 
		Ordered Quantity
	  */
	public void setQtyOrdered (BigDecimal QtyOrdered)
	{
		set_Value (COLUMNNAME_QtyOrdered, QtyOrdered);
	}

	/** Get Ordered Quantity.
		@return Ordered Quantity
	  */
	public BigDecimal getQtyOrdered () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyOrdered);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_ProformaInvoice getT_ProformaInvoice() throws RuntimeException
    {
		return (I_T_ProformaInvoice)MTable.get(getCtx(), I_T_ProformaInvoice.Table_Name)
			.getPO(getT_ProformaInvoice_ID(), get_TrxName());	}

	/** Set Proforma Invoice.
		@param T_ProformaInvoice_ID Proforma Invoice	  */
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID)
	{
		if (T_ProformaInvoice_ID < 1) 
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, null);
		else 
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, Integer.valueOf(T_ProformaInvoice_ID));
	}

	/** Get Proforma Invoice.
		@return Proforma Invoice	  */
	public int getT_ProformaInvoice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProformaInvoice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ProformaInvoiceLine.
		@param T_ProformaInvoiceLine_ID T_ProformaInvoiceLine	  */
	public void setT_ProformaInvoiceLine_ID (int T_ProformaInvoiceLine_ID)
	{
		if (T_ProformaInvoiceLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ProformaInvoiceLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ProformaInvoiceLine_ID, Integer.valueOf(T_ProformaInvoiceLine_ID));
	}

	/** Get T_ProformaInvoiceLine.
		@return T_ProformaInvoiceLine	  */
	public int getT_ProformaInvoiceLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProformaInvoiceLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}