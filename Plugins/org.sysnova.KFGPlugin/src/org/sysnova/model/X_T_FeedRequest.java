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
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/**
 * Generated Model for T_FeedRequest
 * 
 * @author iDempiere (generated)
 * @version Release 7.1 - $Id$
 */
public class X_T_FeedRequest extends PO implements I_T_FeedRequest, I_Persistent {

	/**
	 *
	 */
	private static final long serialVersionUID = 20251207L;

	/** Standard Constructor */
	public X_T_FeedRequest(Properties ctx, int T_FeedRequest_ID, String trxName) {
		super(ctx, T_FeedRequest_ID, trxName);
		/**
		 * if (T_FeedRequest_ID == 0) { setName (null); setT_FeedRequest_ID (0);
		 * setValue (null); }
		 */
	}

	/** Load Constructor */
	public X_T_FeedRequest(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * AccessLevel
	 * 
	 * @return 3 - Client - Org
	 */
	protected int get_AccessLevel() {
		return accessLevel.intValue();
	}

	/** Load Meta Data */
	protected POInfo initPO(Properties ctx) {
		POInfo poi = POInfo.getPOInfo(ctx, Table_ID, get_TrxName());
		return poi;
	}

	public String toString() {
		StringBuffer sb = new StringBuffer("X_T_FeedRequest[").append(get_ID()).append("]");
		return sb.toString();
	}

	/**
	 * Set Checked By.
	 * 
	 * @param Checked_By_ID Checked By
	 */
	public void setChecked_By_ID(int Checked_By_ID) {
		if (Checked_By_ID < 1)
			set_Value(COLUMNNAME_Checked_By_ID, null);
		else
			set_Value(COLUMNNAME_Checked_By_ID, Integer.valueOf(Checked_By_ID));
	}

	/**
	 * Get Checked By.
	 * 
	 * @return Checked By
	 */
	public int getChecked_By_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Checked_By_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Checking Date.
	 * 
	 * @param CheckingDate Checking Date
	 */
	public void setCheckingDate(Timestamp CheckingDate) {
		set_Value(COLUMNNAME_CheckingDate, CheckingDate);
	}

	/**
	 * Get Checking Date.
	 * 
	 * @return Checking Date
	 */
	public Timestamp getCheckingDate() {
		return (Timestamp) get_Value(COLUMNNAME_CheckingDate);
	}

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException {
		return (org.compiere.model.I_C_Period) MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_Name)
				.getPO(getC_Period_ID(), get_TrxName());
	}

	/**
	 * Set Period.
	 * 
	 * @param C_Period_ID Period of the Calendar
	 */
	public void setC_Period_ID(int C_Period_ID) {
		if (C_Period_ID < 1)
			set_Value(COLUMNNAME_C_Period_ID, null);
		else
			set_Value(COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/**
	 * Get Period.
	 * 
	 * @return Period of the Calendar
	 */
	public int getC_Period_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_Period_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Transaction Date.
	 * 
	 * @param DateTrx Transaction Date
	 */
	public void setDateTrx(Timestamp DateTrx) {
		set_Value(COLUMNNAME_DateTrx, DateTrx);
	}

	/**
	 * Get Transaction Date.
	 * 
	 * @return Transaction Date
	 */
	public Timestamp getDateTrx() {
		return (Timestamp) get_Value(COLUMNNAME_DateTrx);
	}

	/**
	 * Set Description.
	 * 
	 * @param Description Optional short description of the record
	 */
	public void setDescription(String Description) {
		set_Value(COLUMNNAME_Description, Description);
	}

	/**
	 * Get Description.
	 * 
	 * @return Optional short description of the record
	 */
	public String getDescription() {
		return (String) get_Value(COLUMNNAME_Description);
	}

	/** Farm = 1 */
	public static final String FEEDREQTYPE_Farm = "1";
	/** Sale = 2 */
	public static final String FEEDREQTYPE_Sale = "2";
	/** CBF = 3 */
	public static final String FEEDREQTYPE_CBF = "3";

	/**
	 * Set FeedReqType.
	 * 
	 * @param FeedReqType FeedReqType
	 */
	public void setFeedReqType(String FeedReqType) {

		set_Value(COLUMNNAME_FeedReqType, FeedReqType);
	}

	/**
	 * Get FeedReqType.
	 * 
	 * @return FeedReqType
	 */
	public String getFeedReqType() {
		return (String) get_Value(COLUMNNAME_FeedReqType);
	}

	/**
	 * Set Approved.
	 * 
	 * @param IsApproved Indicates if this document requires approval
	 */
	public void setIsApproved(boolean IsApproved) {
		set_Value(COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
	}

	/**
	 * Get Approved.
	 * 
	 * @return Indicates if this document requires approval
	 */
	public boolean isApproved() {
		Object oo = get_Value(COLUMNNAME_IsApproved);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Waiting For Vetting.
	 * 
	 * @param IsWaitingForVetting Waiting For Vetting
	 */
	public void setIsWaitingForVetting(boolean IsWaitingForVetting) {
		set_Value(COLUMNNAME_IsWaitingForVetting, Boolean.valueOf(IsWaitingForVetting));
	}

	/**
	 * Get Waiting For Vetting.
	 * 
	 * @return Waiting For Vetting
	 */
	public boolean isWaitingForVetting() {
		Object oo = get_Value(COLUMNNAME_IsWaitingForVetting);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException {
		return (org.compiere.model.I_M_Product) MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
				.getPO(getM_Product_ID(), get_TrxName());
	}

	/**
	 * Set Product.
	 * 
	 * @param M_Product_ID Product, Service, Item
	 */
	public void setM_Product_ID(int M_Product_ID) {
		if (M_Product_ID < 1)
			set_Value(COLUMNNAME_M_Product_ID, null);
		else
			set_Value(COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/**
	 * Get Product.
	 * 
	 * @return Product, Service, Item
	 */
	public int getM_Product_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Name.
	 * 
	 * @param Name Alphanumeric identifier of the entity
	 */
	public void setName(String Name) {
		set_Value(COLUMNNAME_Name, Name);
	}

	/**
	 * Get Name.
	 * 
	 * @return Alphanumeric identifier of the entity
	 */
	public String getName() {
		return (String) get_Value(COLUMNNAME_Name);
	}

	/**
	 * Get Record ID/ColumnName
	 * 
	 * @return ID/ColumnName pair
	 */
	public KeyNamePair getKeyNamePair() {
		return new KeyNamePair(get_ID(), getName());
	}

	/**
	 * Set Target Quantity.
	 * 
	 * @param TargetQty Target Movement Quantity
	 */
	public void setTargetQty(BigDecimal TargetQty) {
		set_Value(COLUMNNAME_TargetQty, TargetQty);
	}

	/**
	 * Get Target Quantity.
	 * 
	 * @return Target Movement Quantity
	 */
	public BigDecimal getTargetQty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_TargetQty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set T_FeedRequest.
	 * 
	 * @param T_FeedRequest_ID T_FeedRequest
	 */
	public void setT_FeedRequest_ID(int T_FeedRequest_ID) {
		if (T_FeedRequest_ID < 1)
			set_ValueNoCheck(COLUMNNAME_T_FeedRequest_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_T_FeedRequest_ID, Integer.valueOf(T_FeedRequest_ID));
	}

	/**
	 * Get T_FeedRequest.
	 * 
	 * @return T_FeedRequest
	 */
	public int getT_FeedRequest_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_FeedRequest_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set T_FeedRequest_UU.
	 * 
	 * @param T_FeedRequest_UU T_FeedRequest_UU
	 */
	public void setT_FeedRequest_UU(String T_FeedRequest_UU) {
		set_Value(COLUMNNAME_T_FeedRequest_UU, T_FeedRequest_UU);
	}

	/**
	 * Get T_FeedRequest_UU.
	 * 
	 * @return T_FeedRequest_UU
	 */
	public String getT_FeedRequest_UU() {
		return (String) get_Value(COLUMNNAME_T_FeedRequest_UU);
	}

	/**
	 * Set Search Key.
	 * 
	 * @param Value Search key for the record in the format required - must be
	 *              unique
	 */
	public void setValue(String Value) {
		set_Value(COLUMNNAME_Value, Value);
	}

	/**
	 * Get Search Key.
	 * 
	 * @return Search key for the record in the format required - must be unique
	 */
	public String getValue() {
		return (String) get_Value(COLUMNNAME_Value);
	}

	/**
	 * Set Version.
	 * 
	 * @param Version Version of the table definition
	 */
	public void setVersion(int Version) {
		set_Value(COLUMNNAME_Version, Integer.valueOf(Version));
	}

	/**
	 * Get Version.
	 * 
	 * @return Version of the table definition
	 */
	public int getVersion() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Version);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set bird_qty.
	 * 
	 * @param bird_qty bird_qty
	 */
	public void setbird_qty(BigDecimal bird_qty) {
		set_Value(COLUMNNAME_bird_qty, bird_qty);
	}

	/**
	 * Get bird_qty.
	 * 
	 * @return bird_qty
	 */
	public BigDecimal getbird_qty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_bird_qty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Inter-Organization.
	 * 
	 * @param AD_OrgTo_ID Organization valid for intercompany documents
	 */
	public void setAD_OrgTo_ID(int AD_OrgTo_ID) {
		if (AD_OrgTo_ID < 1)
			set_ValueNoCheck(COLUMNNAME_AD_OrgTo_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_AD_OrgTo_ID, Integer.valueOf(AD_OrgTo_ID));
	}

	/**
	 * Get Inter-Organization.
	 * 
	 * @return Organization valid for intercompany documents
	 */
	public int getAD_OrgTo_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_AD_OrgTo_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	/**
	 * Set Week1Qty.
	 * 
	 * @param Week1Qty Week1Qty
	 */
	public void setWeek1Qty(BigDecimal Week1Qty) {
		set_Value(COLUMNNAME_Week1Qty, Week1Qty);
	}

	/**
	 * Get Week1Qty.
	 * 
	 * @return Week1Qty
	 */
	public BigDecimal getWeek1Qty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Week1Qty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Week2Qty.
	 * 
	 * @param Week2Qty Week2Qty
	 */
	public void setWeek2Qty(BigDecimal Week2Qty) {
		set_Value(COLUMNNAME_Week2Qty, Week2Qty);
	}

	/**
	 * Get Week2Qty.
	 * 
	 * @return Week2Qty
	 */
	public BigDecimal getWeek2Qty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Week2Qty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Week3Qty.
	 * 
	 * @param Week3Qty Week3Qty
	 */
	public void setWeek3Qty(BigDecimal Week3Qty) {
		set_Value(COLUMNNAME_Week3Qty, Week3Qty);
	}

	/**
	 * Get Week3Qty.
	 * 
	 * @return Week3Qty
	 */
	public BigDecimal getWeek3Qty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Week3Qty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Week4Qty.
	 * 
	 * @param Week4Qty Week4Qty
	 */
	public void setWeek4Qty(BigDecimal Week4Qty) {
		set_Value(COLUMNNAME_Week4Qty, Week4Qty);
	}

	/**
	 * Get Week4Qty.
	 * 
	 * @return Week4Qty
	 */
	public BigDecimal getWeek4Qty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Week4Qty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Week5Qty.
	 * 
	 * @param Week5Qty Week5Qty
	 */
	public void setWeek5Qty(BigDecimal Week5Qty) {
		set_Value(COLUMNNAME_Week5Qty, Week5Qty);
	}

	/**
	 * Get Week5Qty.
	 * 
	 * @return Week5Qty
	 */
	public BigDecimal getWeek5Qty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Week5Qty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	//

	public void setRequest_Qty(BigDecimal Request_Qty) {
		set_Value(COLUMNNAME_Request_Qty, Request_Qty);
	}

	public BigDecimal getRequest_Qty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Request_Qty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	public void setApprovedQty(BigDecimal ApprovedQty) {
		set_Value(COLUMNNAME_ApprovedQty, ApprovedQty);
	}

	public BigDecimal getApprovedQty() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_ApprovedQty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	//
	/**
	 * Set Approved.
	 * 
	 * @param IsPlanUpdated Indicates if this document requires approval
	 */
	public void setIsPlanUpdated(boolean IsPlanUpdated) {
		set_Value(COLUMNNAME_IsPlanUpdated, Boolean.valueOf(IsPlanUpdated));
	}

	/**
	 * Get Approved.
	 * 
	 * @return Indicates if this document requires approval
	 */
	public boolean IsPlanUpdated() {
		Object oo = get_Value(COLUMNNAME_IsPlanUpdated);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}


}
