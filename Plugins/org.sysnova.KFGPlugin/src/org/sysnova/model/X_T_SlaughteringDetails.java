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
/** Generated Model for T_SlaughteringDetails
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_SlaughteringDetails extends PO implements I_T_SlaughteringDetails, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230218L;

    /** Standard Constructor */
    public X_T_SlaughteringDetails (Properties ctx, int T_SlaughteringDetails_ID, String trxName)
    {
      super (ctx, T_SlaughteringDetails_ID, trxName);
      /** if (T_SlaughteringDetails_ID == 0)
        {
			setT_SlaughteringDetails_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_SlaughteringDetails (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_SlaughteringDetails[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Set pcs.
		@param pcs pcs	  */
	public void setpcs (BigDecimal pcs)
	{
		set_Value (COLUMNNAME_pcs, pcs);
	}

	/** Get pcs.
		@return pcs	  */
	public BigDecimal getpcs () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_pcs);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set quantity.
		@param quantity quantity	  */
	public void setquantity (BigDecimal quantity)
	{
		set_Value (COLUMNNAME_quantity, quantity);
	}

	/** Get quantity.
		@return quantity	  */
	public BigDecimal getquantity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_quantity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_SlaughteringDetails.
		@param T_SlaughteringDetails_ID T_SlaughteringDetails	  */
	public void setT_SlaughteringDetails_ID (int T_SlaughteringDetails_ID)
	{
		if (T_SlaughteringDetails_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_SlaughteringDetails_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_SlaughteringDetails_ID, Integer.valueOf(T_SlaughteringDetails_ID));
	}

	/** Get T_SlaughteringDetails.
		@return T_SlaughteringDetails	  */
	public int getT_SlaughteringDetails_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_SlaughteringDetails_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_SlaughteringDetails_UU.
		@param T_SlaughteringDetails_UU T_SlaughteringDetails_UU	  */
	public void setT_SlaughteringDetails_UU (String T_SlaughteringDetails_UU)
	{
		set_Value (COLUMNNAME_T_SlaughteringDetails_UU, T_SlaughteringDetails_UU);
	}

	/** Get T_SlaughteringDetails_UU.
		@return T_SlaughteringDetails_UU	  */
	public String getT_SlaughteringDetails_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_SlaughteringDetails_UU);
	}

	public I_T_Slaughtering getT_Slaughtering() throws RuntimeException
    {
		return (I_T_Slaughtering)MTable.get(getCtx(), I_T_Slaughtering.Table_Name)
			.getPO(getT_Slaughtering_ID(), get_TrxName());	}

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
}