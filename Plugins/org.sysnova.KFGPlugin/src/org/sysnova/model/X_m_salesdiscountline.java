/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for m_salesdiscountline
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_m_salesdiscountline extends PO implements I_m_salesdiscountline, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_m_salesdiscountline (Properties ctx, int m_salesdiscountline_ID, String trxName)
    {
      super (ctx, m_salesdiscountline_ID, trxName);
      /** if (m_salesdiscountline_ID == 0)
        {
			setm_salesdiscountLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_m_salesdiscountline (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 7 - System - Client - Org 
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
      StringBuffer sb = new StringBuffer ("X_m_salesdiscountline[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Order.
		@param C_Order_ID 
		Order
	  */
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1) 
			set_Value (COLUMNNAME_C_Order_ID, null);
		else 
			set_Value (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}

	/** Get Order.
		@return Order
	  */
	public int getC_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set ds_origination.
		@param ds_origination 
		ds_origination[ BPG means bussiness partner group,BP means business partner]
	  */
	public void setds_origination (String ds_origination)
	{

		if (ds_origination != null && ds_origination.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			ds_origination = ds_origination.substring(0, 3);
		}
		set_Value (COLUMNNAME_ds_origination, ds_origination);
	}

	/** Get ds_origination.
		@return ds_origination[ BPG means bussiness partner group,BP means business partner]
	  */
	public String getds_origination () 
	{
		return (String)get_Value(COLUMNNAME_ds_origination);
	}

	/** Set M_DiscountSchemaBreak_CreatedDate.
		@param M_DiscountSchemaBreak_CreatedDate M_DiscountSchemaBreak_CreatedDate	  */
	public void setM_DiscountSchemaBreak_CreatedDate (Timestamp M_DiscountSchemaBreak_CreatedDate)
	{
		set_Value (COLUMNNAME_M_DiscountSchemaBreak_CreatedDate, M_DiscountSchemaBreak_CreatedDate);
	}

	/** Get M_DiscountSchemaBreak_CreatedDate.
		@return M_DiscountSchemaBreak_CreatedDate	  */
	public Timestamp getM_DiscountSchemaBreak_CreatedDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_M_DiscountSchemaBreak_CreatedDate);
	}

	/** Set Discount Schema Break.
		@param M_DiscountSchemaBreak_ID 
		Trade Discount Break
	  */
	public void setM_DiscountSchemaBreak_ID (int M_DiscountSchemaBreak_ID)
	{
		if (M_DiscountSchemaBreak_ID < 1) 
			set_Value (COLUMNNAME_M_DiscountSchemaBreak_ID, null);
		else 
			set_Value (COLUMNNAME_M_DiscountSchemaBreak_ID, Integer.valueOf(M_DiscountSchemaBreak_ID));
	}

	/** Get Discount Schema Break.
		@return Trade Discount Break
	  */
	public int getM_DiscountSchemaBreak_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_DiscountSchemaBreak_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_DiscountSchemaBreak_UpdatedDate.
		@param M_DiscountSchemaBreak_UpdatedDate M_DiscountSchemaBreak_UpdatedDate	  */
	public void setM_DiscountSchemaBreak_UpdatedDate (Timestamp M_DiscountSchemaBreak_UpdatedDate)
	{
		set_Value (COLUMNNAME_M_DiscountSchemaBreak_UpdatedDate, M_DiscountSchemaBreak_UpdatedDate);
	}

	/** Get M_DiscountSchemaBreak_UpdatedDate.
		@return M_DiscountSchemaBreak_UpdatedDate	  */
	public Timestamp getM_DiscountSchemaBreak_UpdatedDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_M_DiscountSchemaBreak_UpdatedDate);
	}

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

	/** Set m_salesdiscount_ID.
		@param m_salesdiscount_ID 
		m_salesdiscount_ID
	  */
	public void setm_salesdiscount_ID (int m_salesdiscount_ID)
	{
		if (m_salesdiscount_ID < 1) 
			set_Value (COLUMNNAME_m_salesdiscount_ID, null);
		else 
			set_Value (COLUMNNAME_m_salesdiscount_ID, Integer.valueOf(m_salesdiscount_ID));
	}

	/** Get m_salesdiscount_ID.
		@return m_salesdiscount_ID
	  */
	public int getm_salesdiscount_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_m_salesdiscount_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set m_salesdiscountLine_ID.
		@param m_salesdiscountLine_ID m_salesdiscountLine_ID	  */
	public void setm_salesdiscountLine_ID (int m_salesdiscountLine_ID)
	{
		if (m_salesdiscountLine_ID < 1)
			 throw new IllegalArgumentException ("m_salesdiscountLine_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_m_salesdiscountLine_ID, Integer.valueOf(m_salesdiscountLine_ID));
	}

	/** Get m_salesdiscountLine_ID.
		@return m_salesdiscountLine_ID	  */
	public int getm_salesdiscountLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_m_salesdiscountLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}