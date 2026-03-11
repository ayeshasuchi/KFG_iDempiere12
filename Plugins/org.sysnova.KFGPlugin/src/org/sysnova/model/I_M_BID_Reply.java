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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for M_BID_Reply
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_M_BID_Reply 
{

    /** TableName=M_BID_Reply */
    public static final String Table_Name = "M_BID_Reply";

    /** AD_Table_ID=1000584 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 4 - System 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(4);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Client.
	  * Client/Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within client
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within client
	  */
	public int getAD_Org_ID();

    /** Column name ApprovedQty */
    public static final String COLUMNNAME_ApprovedQty = "ApprovedQty";

	/** Set ApprovedQty	  */
	public void setApprovedQty (BigDecimal ApprovedQty);

	/** Get ApprovedQty	  */
	public BigDecimal getApprovedQty();

    /** Column name auction_no */
    public static final String COLUMNNAME_auction_no = "auction_no";

	/** Set auction_no	  */
	public void setauction_no (String auction_no);

	/** Get auction_no	  */
	public String getauction_no();

    /** Column name BID_Qty */
    public static final String COLUMNNAME_BID_Qty = "BID_Qty";

	/** Set BID Qty	  */
	public void setBID_Qty (BigDecimal BID_Qty);

	/** Get BID Qty	  */
	public BigDecimal getBID_Qty();

    /** Column name bid_rate */
    public static final String COLUMNNAME_bid_rate = "bid_rate";

	/** Set bid_rate	  */
	public void setbid_rate (BigDecimal bid_rate);

	/** Get bid_rate	  */
	public BigDecimal getbid_rate();

    /** Column name bp_comments */
    public static final String COLUMNNAME_bp_comments = "bp_comments";

	/** Set bp_comments	  */
	public void setbp_comments (String bp_comments);

	/** Get bp_comments	  */
	public String getbp_comments();

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name created_at */
    public static final String COLUMNNAME_created_at = "created_at";

	/** Set created_at	  */
	public void setcreated_at (Timestamp created_at);

	/** Get created_at	  */
	public Timestamp getcreated_at();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name kfg_remarks */
    public static final String COLUMNNAME_kfg_remarks = "kfg_remarks";

	/** Set KFG_Remarks.
	  * KFG_Remarks
	  */
	public void setkfg_remarks (String kfg_remarks);

	/** Get KFG_Remarks.
	  * KFG_Remarks
	  */
	public String getkfg_remarks();

    /** Column name M_Bid_Delivery_ID */
    public static final String COLUMNNAME_M_Bid_Delivery_ID = "M_Bid_Delivery_ID";

	/** Set M_Bid_Delivery	  */
	public void setM_Bid_Delivery_ID (int M_Bid_Delivery_ID);

	/** Get M_Bid_Delivery	  */
	public int getM_Bid_Delivery_ID();

	public I_M_Bid_Delivery getM_Bid_Delivery() throws RuntimeException;

    /** Column name M_BID_ID */
    public static final String COLUMNNAME_M_BID_ID = "M_BID_ID";

	/** Set M_BID	  */
	public void setM_BID_ID (int M_BID_ID);

	/** Get M_BID	  */
	public int getM_BID_ID();

	public I_M_BID getM_BID() throws RuntimeException;

    /** Column name M_BIDLine_ID */
    public static final String COLUMNNAME_M_BIDLine_ID = "M_BIDLine_ID";

	/** Set M_BIDLine	  */
	public void setM_BIDLine_ID (int M_BIDLine_ID);

	/** Get M_BIDLine	  */
	public int getM_BIDLine_ID();
	
	
	//Added By Khalid || 07-10-2025
	/** Column name p_auctionreply_id */
    public static final String COLUMNNAME_p_auctionreply_id = "p_auctionreply_id";

	/** Set p_auctionreply_id	  */
	public void setp_auctionreply_id (int p_auctionreply_id);

	/** Get p_auctionreply_id	  */
	public int getp_auctionreply_id();

    /** Column name M_BID_Reply_ID */
    public static final String COLUMNNAME_M_BID_Reply_ID = "M_BID_Reply_ID";

	/** Set M_BID_Reply	  */
	public void setM_BID_Reply_ID (int M_BID_Reply_ID);

	/** Get M_BID_Reply	  */
	public int getM_BID_Reply_ID();

    /** Column name M_BID_Reply_UU */
    public static final String COLUMNNAME_M_BID_Reply_UU = "M_BID_Reply_UU";

	/** Set M_BID_Reply_UU	  */
	public void setM_BID_Reply_UU (String M_BID_Reply_UU);

	/** Get M_BID_Reply_UU	  */
	public String getM_BID_Reply_UU();

    /** Column name NegotiatePrice */
    public static final String COLUMNNAME_NegotiatePrice = "NegotiatePrice";

	/** Set NegotiatePrice	  */
	public void setNegotiatePrice (BigDecimal NegotiatePrice);

	/** Get NegotiatePrice	  */
	public BigDecimal getNegotiatePrice();

    /** Column name org_name */
    public static final String COLUMNNAME_org_name = "org_name";

	/** Set org_name	  */
	public void setorg_name (String org_name);

	/** Get org_name	  */
	public String getorg_name();

    /** Column name Product */
    public static final String COLUMNNAME_Product = "Product";

	/** Set Product	  */
	public void setProduct (String Product);

	/** Get Product	  */
	public String getProduct();

    /** Column name required_qty */
    public static final String COLUMNNAME_required_qty = "required_qty";

	/** Set required_qty	  */
	public void setrequired_qty (BigDecimal required_qty);

	/** Get required_qty	  */
	public BigDecimal getrequired_qty();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();
}
