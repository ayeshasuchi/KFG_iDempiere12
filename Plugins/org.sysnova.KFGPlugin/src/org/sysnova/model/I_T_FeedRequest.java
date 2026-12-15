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
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_FeedRequest
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
@SuppressWarnings("all")
public interface I_T_FeedRequest 
{

    /** TableName=T_FeedRequest */
    public static final String Table_Name = "T_FeedRequest";

    /** AD_Table_ID=1000586 */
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

    /** Column name Checked_By_ID */
    public static final String COLUMNNAME_Checked_By_ID = "Checked_By_ID";

	/** Set Checked By	  */
	public void setChecked_By_ID (int Checked_By_ID);

	/** Get Checked By	  */
	public int getChecked_By_ID();

    /** Column name CheckingDate */
    public static final String COLUMNNAME_CheckingDate = "CheckingDate";

	/** Set Checking Date	  */
	public void setCheckingDate (Timestamp CheckingDate);

	/** Get Checking Date	  */
	public Timestamp getCheckingDate();

    /** Column name C_Period_ID */
    public static final String COLUMNNAME_C_Period_ID = "C_Period_ID";

	/** Set Period.
	  * Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID);

	/** Get Period.
	  * Period of the Calendar
	  */
	public int getC_Period_ID();

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException;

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

    /** Column name DateTrx */
    public static final String COLUMNNAME_DateTrx = "DateTrx";

	/** Set Transaction Date.
	  * Transaction Date
	  */
	public void setDateTrx (Timestamp DateTrx);

	/** Get Transaction Date.
	  * Transaction Date
	  */
	public Timestamp getDateTrx();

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

    /** Column name FeedReqType */
    public static final String COLUMNNAME_FeedReqType = "FeedReqType";

	/** Set FeedReqType	  */
	public void setFeedReqType (String FeedReqType);

	/** Get FeedReqType	  */
	public String getFeedReqType();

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

    /** Column name IsApproved */
    public static final String COLUMNNAME_IsApproved = "IsApproved";

	/** Set Approved.
	  * Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved);

	/** Get Approved.
	  * Indicates if this document requires approval
	  */
	public boolean isApproved();

    /** Column name IsWaitingForVetting */
    public static final String COLUMNNAME_IsWaitingForVetting = "IsWaitingForVetting";

	/** Set Waiting For Vetting	  */
	public void setIsWaitingForVetting (boolean IsWaitingForVetting);

	/** Get Waiting For Vetting	  */
	public boolean isWaitingForVetting();

    /** Column name M_Product_ID */
    public static final String COLUMNNAME_M_Product_ID = "M_Product_ID";

	/** Set Product.
	  * Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID);

	/** Get Product.
	  * Product, Service, Item
	  */
	public int getM_Product_ID();

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException;

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name TargetQty */
    public static final String COLUMNNAME_TargetQty = "TargetQty";

	/** Set Target Quantity.
	  * Target Movement Quantity
	  */
	public void setTargetQty (BigDecimal TargetQty);

	/** Get Target Quantity.
	  * Target Movement Quantity
	  */
	public BigDecimal getTargetQty();

    /** Column name T_FeedRequest_ID */
    public static final String COLUMNNAME_T_FeedRequest_ID = "T_FeedRequest_ID";

	/** Set T_FeedRequest	  */
	public void setT_FeedRequest_ID (int T_FeedRequest_ID);

	/** Get T_FeedRequest	  */
	public int getT_FeedRequest_ID();

    /** Column name T_FeedRequest_UU */
    public static final String COLUMNNAME_T_FeedRequest_UU = "T_FeedRequest_UU";

	/** Set T_FeedRequest_UU	  */
	public void setT_FeedRequest_UU (String T_FeedRequest_UU);

	/** Get T_FeedRequest_UU	  */
	public String getT_FeedRequest_UU();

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

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();
	

    /** Column name Version */
    public static final String COLUMNNAME_Version = "Version";

	/** Set Version.
	  * Version of the table definition
	  */
	public void setVersion (int Version);

	/** Get Version.
	  * Version of the table definition
	  */
	public int getVersion();
	
	
	   /** Column name bird_qty */
    public static final String COLUMNNAME_bird_qty = "bird_qty";

	/** Set bird_qty	  */
	public void setbird_qty (BigDecimal bird_qty);

	/** Get bird_qty	  */
	public BigDecimal getbird_qty();
	
    public static final String COLUMNNAME_AD_OrgTo_ID = "AD_OrgTo_ID";
	public void setAD_OrgTo_ID (int AD_OrgTo_ID);
	public int getAD_OrgTo_ID();

    /** Column name Week1Qty */
    public static final String COLUMNNAME_Week1Qty = "Week1Qty";

	/** Set Week1Qty	  */
	public void setWeek1Qty (BigDecimal Week1Qty);

	/** Get Week1Qty	  */
	public BigDecimal getWeek1Qty();

    /** Column name Week2Qty */
    public static final String COLUMNNAME_Week2Qty = "Week2Qty";

	/** Set Week2Qty	  */
	public void setWeek2Qty (BigDecimal Week2Qty);

	/** Get Week2Qty	  */
	public BigDecimal getWeek2Qty();

    /** Column name Week3Qty */
    public static final String COLUMNNAME_Week3Qty = "Week3Qty";

	/** Set Week3Qty	  */
	public void setWeek3Qty (BigDecimal Week3Qty);

	/** Get Week3Qty	  */
	public BigDecimal getWeek3Qty();

    /** Column name Week4Qty */
    public static final String COLUMNNAME_Week4Qty = "Week4Qty";

	/** Set Week4Qty	  */
	public void setWeek4Qty (BigDecimal Week4Qty);

	/** Get Week4Qty	  */
	public BigDecimal getWeek4Qty();

    /** Column name Week5Qty */
    public static final String COLUMNNAME_Week5Qty = "Week5Qty";

	/** Set Week5Qty	  */
	public void setWeek5Qty (BigDecimal Week5Qty);

	/** Get Week5Qty	  */
	public BigDecimal getWeek5Qty();

//
	public static final String COLUMNNAME_ApprovedQty = "ApprovedQty";
	public void setApprovedQty(BigDecimal ApprovedQty);
	public BigDecimal getApprovedQty();	

    	public static final String COLUMNNAME_Request_Qty = "Request_Qty";
	public void setRequest_Qty (BigDecimal Request_Qty);
	public BigDecimal getRequest_Qty();


	public static final String COLUMNNAME_IsPlanUpdated = "IsPlanUpdated";
	public void setIsPlanUpdated(boolean IsPlanUpdated);
	public boolean IsPlanUpdated();

}
