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
/** Generated Model for T_FM_ProductBOMLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_FM_ProductBOMLine extends PO implements I_T_FM_ProductBOMLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250512L;

    /** Standard Constructor */
    public X_T_FM_ProductBOMLine (Properties ctx, int T_FM_ProductBOMLine_ID, String trxName)
    {
      super (ctx, T_FM_ProductBOMLine_ID, trxName);
      /** if (T_FM_ProductBOMLine_ID == 0)
        {
			setLine (0);
// @SQL=SELECT COALESCE(MAX(Line),0)+10 AS DefaultValue FROM T_FM_ProductBOMLine WHERE T_FM_ProductBOM_ID=@T_FM_ProductBOM_ID@
			setM_Product_ID (0);
			setT_FM_ProductBOMLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_FM_ProductBOMLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_FM_ProductBOMLine[")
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

	/** Set Line No.
		@param Line 
		Unique line for this document
	  */
	public void setLine (int Line)
	{
		set_ValueNoCheck (COLUMNNAME_Line, Integer.valueOf(Line));
	}

	/** Get Line No.
		@return Unique line for this document
	  */
	public int getLine () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Line);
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

	/** Set Percent.
		@param Percent 
		Percentage
	  */
	public void setPercent (BigDecimal Percent)
	{
		set_Value (COLUMNNAME_Percent, Percent);
	}

	/** Get Percent.
		@return Percentage
	  */
	public BigDecimal getPercent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Percent);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	public I_T_FM_ProductBOM getT_FM_ProductBOM() throws RuntimeException
    {
		return (I_T_FM_ProductBOM)MTable.get(getCtx(), I_T_FM_ProductBOM.Table_Name)
			.getPO(getT_FM_ProductBOM_ID(), get_TrxName());	}

	/** Set T_FM_ProductBOM.
		@param T_FM_ProductBOM_ID T_FM_ProductBOM	  */
	public void setT_FM_ProductBOM_ID (int T_FM_ProductBOM_ID)
	{
		if (T_FM_ProductBOM_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_FM_ProductBOM_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_FM_ProductBOM_ID, Integer.valueOf(T_FM_ProductBOM_ID));
	}

	/** Get T_FM_ProductBOM.
		@return T_FM_ProductBOM	  */
	public int getT_FM_ProductBOM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FM_ProductBOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_FM_ProductBOMLine.
		@param T_FM_ProductBOMLine_ID T_FM_ProductBOMLine	  */
	public void setT_FM_ProductBOMLine_ID (int T_FM_ProductBOMLine_ID)
	{
		if (T_FM_ProductBOMLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_FM_ProductBOMLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_FM_ProductBOMLine_ID, Integer.valueOf(T_FM_ProductBOMLine_ID));
	}

	/** Get T_FM_ProductBOMLine.
		@return T_FM_ProductBOMLine	  */
	public int getT_FM_ProductBOMLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FM_ProductBOMLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_FM_ProductBOMLine_UU.
		@param T_FM_ProductBOMLine_UU T_FM_ProductBOMLine_UU	  */
	public void setT_FM_ProductBOMLine_UU (String T_FM_ProductBOMLine_UU)
	{
		set_ValueNoCheck (COLUMNNAME_T_FM_ProductBOMLine_UU, T_FM_ProductBOMLine_UU);
	}

	/** Get T_FM_ProductBOMLine_UU.
		@return T_FM_ProductBOMLine_UU	  */
	public String getT_FM_ProductBOMLine_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_FM_ProductBOMLine_UU);
	}
}