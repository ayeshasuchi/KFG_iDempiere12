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
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for M_Bid_Delivery
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_M_Bid_Delivery extends PO implements I_M_Bid_Delivery, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250817L;

    /** Standard Constructor */
    public X_M_Bid_Delivery (Properties ctx, int M_Bid_Delivery_ID, String trxName)
    {
      super (ctx, M_Bid_Delivery_ID, trxName);
      /** if (M_Bid_Delivery_ID == 0)
        {
			setM_Bid_Delivery_ID (0);
        } */
    }

    /** Load Constructor */
    public X_M_Bid_Delivery (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_M_Bid_Delivery[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set BID Qty.
		@param BID_Qty BID Qty	  */
	public void setBID_Qty (BigDecimal BID_Qty)
	{
		set_Value (COLUMNNAME_BID_Qty, BID_Qty);
	}

	/** Get BID Qty.
		@return BID Qty	  */
	public BigDecimal getBID_Qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BID_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Last Delivery Date.
		@param LastDeliveryDate 
		Last Day of Delivery
	  */
	public void setLastDeliveryDate (Timestamp LastDeliveryDate)
	{
		set_Value (COLUMNNAME_LastDeliveryDate, LastDeliveryDate);
	}

	/** Get Last Delivery Date.
		@return Last Day of Delivery
	  */
	public Timestamp getLastDeliveryDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_LastDeliveryDate);
	}

	/** Set M_Bid_Delivery.
		@param M_Bid_Delivery_ID M_Bid_Delivery	  */
	public void setM_Bid_Delivery_ID (int M_Bid_Delivery_ID)
	{
		if (M_Bid_Delivery_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_Bid_Delivery_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_Bid_Delivery_ID, Integer.valueOf(M_Bid_Delivery_ID));
	}

	/** Get M_Bid_Delivery.
		@return M_Bid_Delivery	  */
	public int getM_Bid_Delivery_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Bid_Delivery_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), String.valueOf(getM_Bid_Delivery_ID()));
    }

	/** Set M_Bid_Delivery_UU.
		@param M_Bid_Delivery_UU M_Bid_Delivery_UU	  */
	public void setM_Bid_Delivery_UU (String M_Bid_Delivery_UU)
	{
		set_Value (COLUMNNAME_M_Bid_Delivery_UU, M_Bid_Delivery_UU);
	}

	/** Get M_Bid_Delivery_UU.
		@return M_Bid_Delivery_UU	  */
	public String getM_Bid_Delivery_UU () 
	{
		return (String)get_Value(COLUMNNAME_M_Bid_Delivery_UU);
	}

	public I_M_BID getM_BID() throws RuntimeException
    {
		return (I_M_BID)MTable.get(getCtx(), I_M_BID.Table_Name)
			.getPO(getM_BID_ID(), get_TrxName());	}

	/** Set M_BID.
		@param M_BID_ID M_BID	  */
	public void setM_BID_ID (int M_BID_ID)
	{
		if (M_BID_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_BID_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_BID_ID, Integer.valueOf(M_BID_ID));
	}

	/** Get M_BID.
		@return M_BID	  */
	public int getM_BID_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BID_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Qty Required.
		@param QtyRequired Qty Required	  */
	public void setQtyRequired (BigDecimal QtyRequired)
	{
		set_Value (COLUMNNAME_QtyRequired, QtyRequired);
	}

	/** Get Qty Required.
		@return Qty Required	  */
	public BigDecimal getQtyRequired () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyRequired);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Remarks.
		@param remarks 
		Remarks
	  */
	public void setremarks (String remarks)
	{
		set_Value (COLUMNNAME_remarks, remarks);
	}

	/** Get Remarks.
		@return Remarks
	  */
	public String getremarks () 
	{
		return (String)get_Value(COLUMNNAME_remarks);
	}
}