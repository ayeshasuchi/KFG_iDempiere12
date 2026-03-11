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

/** Generated Interface for M_Bid_Delivery
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_M_Bid_Delivery 
{

    /** TableName=M_Bid_Delivery */
    public static final String Table_Name = "M_Bid_Delivery";

    /** AD_Table_ID=1000506 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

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

    /** Column name BID_Qty */
    public static final String COLUMNNAME_BID_Qty = "BID_Qty";

	/** Set BID Qty	  */
	public void setBID_Qty (BigDecimal BID_Qty);

	/** Get BID Qty	  */
	public BigDecimal getBID_Qty();

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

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

    /** Column name LastDeliveryDate */
    public static final String COLUMNNAME_LastDeliveryDate = "LastDeliveryDate";

	/** Set Last Delivery Date.
	  * Last Day of Delivery
	  */
	public void setLastDeliveryDate (Timestamp LastDeliveryDate);

	/** Get Last Delivery Date.
	  * Last Day of Delivery
	  */
	public Timestamp getLastDeliveryDate();

    /** Column name M_Bid_Delivery_ID */
    public static final String COLUMNNAME_M_Bid_Delivery_ID = "M_Bid_Delivery_ID";

	/** Set M_Bid_Delivery	  */
	public void setM_Bid_Delivery_ID (int M_Bid_Delivery_ID);

	/** Get M_Bid_Delivery	  */
	public int getM_Bid_Delivery_ID();

    /** Column name M_Bid_Delivery_UU */
    public static final String COLUMNNAME_M_Bid_Delivery_UU = "M_Bid_Delivery_UU";

	/** Set M_Bid_Delivery_UU	  */
	public void setM_Bid_Delivery_UU (String M_Bid_Delivery_UU);

	/** Get M_Bid_Delivery_UU	  */
	public String getM_Bid_Delivery_UU();

    /** Column name M_BID_ID */
    public static final String COLUMNNAME_M_BID_ID = "M_BID_ID";

	/** Set M_BID	  */
	public void setM_BID_ID (int M_BID_ID);

	/** Get M_BID	  */
	public int getM_BID_ID();

	public I_M_BID getM_BID() throws RuntimeException;

    /** Column name QtyRequired */
    public static final String COLUMNNAME_QtyRequired = "QtyRequired";

	/** Set Qty Required	  */
	public void setQtyRequired (BigDecimal QtyRequired);

	/** Get Qty Required	  */
	public BigDecimal getQtyRequired();

    /** Column name remarks */
    public static final String COLUMNNAME_remarks = "remarks";

	/** Set Remarks.
	  * Remarks
	  */
	public void setremarks (String remarks);

	/** Get Remarks.
	  * Remarks
	  */
	public String getremarks();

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
