/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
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

import org.compiere.model.I_Persistent;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_HR_HTAHistory
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS - $Id$ */
public class X_T_HR_HTAHistory extends PO implements I_T_HR_HTAHistory, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20171115L;

    /** Standard Constructor */
    public X_T_HR_HTAHistory (Properties ctx, int T_HR_HTAHistory_ID, String trxName)
    {
      super (ctx, T_HR_HTAHistory_ID, trxName);
      /** if (T_HR_HTAHistory_ID == 0)
        {
			setT_HR_HTAHistory_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_HTAHistory (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_HR_HTAHistory[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Amount.
		@param Amount 
		Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	/** Set Payroll Employee.
		@param HR_Employee_ID Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}

	/** Get Payroll Employee.
		@return Payroll Employee	  */
	public int getHR_Employee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Leave Taken.
		@param LeaveTaken 
		Number of days leave taken so far in this period.
	  */
	public void setLeaveTaken (BigDecimal LeaveTaken)
	{
		set_Value (COLUMNNAME_LeaveTaken, LeaveTaken);
	}

	/** Get Leave Taken.
		@return Number of days leave taken so far in this period.
	  */
	public BigDecimal getLeaveTaken () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LeaveTaken);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** LeaveType AD_Reference_ID=1000023 */
	public static final int LEAVETYPE_AD_Reference_ID=1000023;
	/** Annual Leave = ALV */
	public static final String LEAVETYPE_AnnualLeave = "ALV";
	/** Medical Leave = MLV */
	public static final String LEAVETYPE_MedicalLeave = "MLV";
	/** Casual Leave = CLV */
	public static final String LEAVETYPE_CasualLeave = "CLV";
	/** Other Leave (Paid) = OLP */
	public static final String LEAVETYPE_OtherLeavePaid = "OLP";
	/** Other Leave (Unpaid) = OLU */
	public static final String LEAVETYPE_OtherLeaveUnpaid = "OLU";
	/** Maternity Leave = MAL */
	public static final String LEAVETYPE_MaternityLeave = "MAL";
	/** Annual Late Leave = ALL */
	public static final String LEAVETYPE_AnnualLateLeave = "ALL";
	/** Casual Late Leave = CLL */
	public static final String LEAVETYPE_CasualLateLeave = "CLL";
	/** Unpaid Late Leave = ULL */
	public static final String LEAVETYPE_UnpaidLateLeave = "ULL";
	/** Set Leave Type.
		@param LeaveType Leave Type	  */
	public void setLeaveType (String LeaveType)
	{

		set_Value (COLUMNNAME_LeaveType, LeaveType);
	}

	/** Get Leave Type.
		@return Leave Type	  */
	public String getLeaveType () 
	{
		return (String)get_Value(COLUMNNAME_LeaveType);
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set Processed.
		@param Processed 
		The document has been processed
	  */
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed () 
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Process Now.
		@param Processing Process Now	  */
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Process Now.
		@return Process Now	  */
	public boolean isProcessing () 
	{
		Object oo = get_Value(COLUMNNAME_Processing);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Service date.
		@param ServiceDate 
		Date service was provided
	  */
	public void setServiceDate (Timestamp ServiceDate)
	{
		set_Value (COLUMNNAME_ServiceDate, ServiceDate);
	}

	/** Get Service date.
		@return Date service was provided
	  */
	public Timestamp getServiceDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ServiceDate);
	}

	/** Set T_HR_HTAHistory.
		@param T_HR_HTAHistory_ID T_HR_HTAHistory	  */
	public void setT_HR_HTAHistory_ID (int T_HR_HTAHistory_ID)
	{
		if (T_HR_HTAHistory_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_HR_HTAHistory_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_HR_HTAHistory_ID, Integer.valueOf(T_HR_HTAHistory_ID));
	}

	/** Get T_HR_HTAHistory.
		@return T_HR_HTAHistory	  */
	public int getT_HR_HTAHistory_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_HTAHistory_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Type AD_Reference_ID=1000086 */
	public static final int TYPE_AD_Reference_ID=1000086;
	/** HTA = HTA */
	public static final String TYPE_HTA = "HTA";
	/** Set Type.
		@param Type 
		Type of Validation (SQL, Java Script, Java Language)
	  */
	public void setType (String Type)
	{

		set_Value (COLUMNNAME_Type, Type);
	}

	/** Get Type.
		@return Type of Validation (SQL, Java Script, Java Language)
	  */
	public String getType () 
	{
		return (String)get_Value(COLUMNNAME_Type);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
	
	/** Set DistanceCovered.
	@param DistanceCovered 
	*/
public void setDistanceCovered (BigDecimal DistanceCovered)
{
	set_Value (COLUMNNAME_DistanceCovered, DistanceCovered);
}

/** Get Amount.
	@return Amount in a defined currency
  */
public BigDecimal getDistanceCovered () 
{
	BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DistanceCovered);
	if (bd == null)
		 return Env.ZERO;
	return bd;
}

	/*
	 * by ayesha for HTA in Salary @24Jan2024@
	 */
	
	/**
	 * Set Document Status.
	 * 
	 * @param DocStatus The current status of the document
	 */
	public void setDocStatus(String DocStatus) {
	
		set_Value(COLUMNNAME_DocStatus, DocStatus);
	}
	
	/**
	 * Get Document Status.
	 * 
	 * @return The current status of the document
	 */
	public String getDocStatus() {
		return (String) get_Value(COLUMNNAME_DocStatus);
	}
	
	/**
	 * Set Paid.
	 * 
	 * @param IsPaid The document is paid
	 */
	public void setIsPaid(boolean IsPaid) {
		set_Value(COLUMNNAME_IsPaid, Boolean.valueOf(IsPaid));
	}
	
	/**
	 * Get Paid.
	 * 
	 * @return The document is paid
	 */
	public boolean isPaid() {
		Object oo = get_Value(COLUMNNAME_IsPaid);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	
	/**
	 * Set Joining Date.
	 * 
	 * @param JoiningDate Joining Date
	 */
	public void setJoiningDate(Timestamp JoiningDate) {
		set_Value(COLUMNNAME_JoiningDate, JoiningDate);
	}
	
	/**
	 * Get Joining Date.
	 * 
	 * @return Joining Date
	 */
	public Timestamp getJoiningDate() {
		return (Timestamp) get_Value(COLUMNNAME_JoiningDate);
	}
	
	/**
	 * Set Paid Amount.
	 * 
	 * @param PaidAmt Paid Amount
	 */
	public void setPaidAmt(BigDecimal PaidAmt) {
		set_Value(COLUMNNAME_PaidAmt, PaidAmt);
	}
	
	/**
	 * Get Paid Amount.
	 * 
	 * @return Paid Amount
	 */
	public BigDecimal getPaidAmt() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_PaidAmt);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	//end 


}
