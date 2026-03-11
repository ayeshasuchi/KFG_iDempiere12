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

/** Generated Model for M_BID_Reply
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_M_BID_Reply extends PO implements I_M_BID_Reply, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20251007L;

    /** Standard Constructor */
    public X_M_BID_Reply (Properties ctx, int M_BID_Reply_ID, String trxName)
    {
      super (ctx, M_BID_Reply_ID, trxName);
      /** if (M_BID_Reply_ID == 0)
        {
			setM_BID_Reply_ID (0);
        } */
    }

    /** Load Constructor */
    public X_M_BID_Reply (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 4 - System 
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
      StringBuffer sb = new StringBuffer ("X_M_BID_Reply[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set ApprovedQty.
		@param ApprovedQty ApprovedQty	  */
	public void setApprovedQty (BigDecimal ApprovedQty)
	{
		set_Value (COLUMNNAME_ApprovedQty, ApprovedQty);
	}

	/** Get ApprovedQty.
		@return ApprovedQty	  */
	public BigDecimal getApprovedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ApprovedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set auction_no.
		@param auction_no auction_no	  */
	public void setauction_no (String auction_no)
	{
		set_Value (COLUMNNAME_auction_no, auction_no);
	}

	/** Get auction_no.
		@return auction_no	  */
	public String getauction_no () 
	{
		return (String)get_Value(COLUMNNAME_auction_no);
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

	/** Set bid_rate.
		@param bid_rate bid_rate	  */
	public void setbid_rate (BigDecimal bid_rate)
	{
		set_Value (COLUMNNAME_bid_rate, bid_rate);
	}

	/** Get bid_rate.
		@return bid_rate	  */
	public BigDecimal getbid_rate () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_bid_rate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set bp_comments.
		@param bp_comments bp_comments	  */
	public void setbp_comments (String bp_comments)
	{
		set_Value (COLUMNNAME_bp_comments, bp_comments);
	}

	/** Get bp_comments.
		@return bp_comments	  */
	public String getbp_comments () 
	{
		return (String)get_Value(COLUMNNAME_bp_comments);
	}

	/** Set created_at.
		@param created_at created_at	  */
	public void setcreated_at (Timestamp created_at)
	{
		set_ValueNoCheck (COLUMNNAME_created_at, created_at);
	}

	/** Get created_at.
		@return created_at	  */
	public Timestamp getcreated_at () 
	{
		return (Timestamp)get_Value(COLUMNNAME_created_at);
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

	/** Set KFG_Remarks.
		@param kfg_remarks 
		KFG_Remarks
	  */
	public void setkfg_remarks (String kfg_remarks)
	{
		set_Value (COLUMNNAME_kfg_remarks, kfg_remarks);
	}

	/** Get KFG_Remarks.
		@return KFG_Remarks
	  */
	public String getkfg_remarks () 
	{
		return (String)get_Value(COLUMNNAME_kfg_remarks);
	}

	public I_M_Bid_Delivery getM_Bid_Delivery() throws RuntimeException
    {
		return (I_M_Bid_Delivery)MTable.get(getCtx(), I_M_Bid_Delivery.Table_Name)
			.getPO(getM_Bid_Delivery_ID(), get_TrxName());	}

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

	/** Set M_BIDLine.
		@param M_BIDLine_ID M_BIDLine	  */
	public void setM_BIDLine_ID (int M_BIDLine_ID)
	{
		if (M_BIDLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_BIDLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_BIDLine_ID, Integer.valueOf(M_BIDLine_ID));
	}

	/** Get M_BIDLine.
		@return M_BIDLine	  */
	public int getM_BIDLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BIDLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set p_auctionreply_id.
	@param p_auctionreply_id M_BID_Reply(golocdb)	  */
	public void setp_auctionreply_id(int p_auctionreply_id) {
		if (p_auctionreply_id < 1) 
			set_ValueNoCheck (COLUMNNAME_p_auctionreply_id, null);
		else 
			set_ValueNoCheck (COLUMNNAME_p_auctionreply_id, Integer.valueOf(p_auctionreply_id));
	}

	/** Get p_auctionreply_id.
	@return p_auctionreply_id	  */
	public int getp_auctionreply_id() {
		Integer ii = (Integer)get_Value(COLUMNNAME_p_auctionreply_id);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set M_BID_Reply.
		@param M_BID_Reply_ID M_BID_Reply	  */
	public void setM_BID_Reply_ID (int M_BID_Reply_ID)
	{
		if (M_BID_Reply_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_BID_Reply_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_BID_Reply_ID, Integer.valueOf(M_BID_Reply_ID));
	}

	/** Get M_BID_Reply.
		@return M_BID_Reply	  */
	public int getM_BID_Reply_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BID_Reply_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_BID_Reply_UU.
		@param M_BID_Reply_UU M_BID_Reply_UU	  */
	public void setM_BID_Reply_UU (String M_BID_Reply_UU)
	{
		set_ValueNoCheck (COLUMNNAME_M_BID_Reply_UU, M_BID_Reply_UU);
	}

	/** Get M_BID_Reply_UU.
		@return M_BID_Reply_UU	  */
	public String getM_BID_Reply_UU () 
	{
		return (String)get_Value(COLUMNNAME_M_BID_Reply_UU);
	}

	/** Set NegotiatePrice.
		@param NegotiatePrice NegotiatePrice	  */
	public void setNegotiatePrice (BigDecimal NegotiatePrice)
	{
		set_Value (COLUMNNAME_NegotiatePrice, NegotiatePrice);
	}

	/** Get NegotiatePrice.
		@return NegotiatePrice	  */
	public BigDecimal getNegotiatePrice () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_NegotiatePrice);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set org_name.
		@param org_name org_name	  */
	public void setorg_name (String org_name)
	{
		set_Value (COLUMNNAME_org_name, org_name);
	}

	/** Get org_name.
		@return org_name	  */
	public String getorg_name () 
	{
		return (String)get_Value(COLUMNNAME_org_name);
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

	/** Set required_qty.
		@param required_qty required_qty	  */
	public void setrequired_qty (BigDecimal required_qty)
	{
		set_Value (COLUMNNAME_required_qty, required_qty);
	}

	/** Get required_qty.
		@return required_qty	  */
	public BigDecimal getrequired_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_required_qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}