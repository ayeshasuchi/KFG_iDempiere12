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
/** Generated Model for T_PurchaseBillSubmission
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_PurchaseBillSubmission extends PO implements I_T_PurchaseBillSubmission, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20210920L;

    /** Standard Constructor */
    public X_T_PurchaseBillSubmission (Properties ctx, int T_PurchaseBillSubmission_ID, String trxName)
    {
      super (ctx, T_PurchaseBillSubmission_ID, trxName);
      /** if (T_PurchaseBillSubmission_ID == 0)
        {
			setT_PurchaseBillSubmission_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_PurchaseBillSubmission (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_PurchaseBillSubmission[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set billamount.
		@param billamount billamount	  */
	public void setbillamount (BigDecimal billamount)
	{
		set_Value (COLUMNNAME_billamount, billamount);
	}

	/** Get billamount.
		@return billamount	  */
	public BigDecimal getbillamount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_billamount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set billno.
		@param billno billno	  */
	public void setbillno (String billno)
	{
		set_Value (COLUMNNAME_billno, billno);
	}

	/** Get billno.
		@return billno	  */
	public String getbillno () 
	{
		return (String)get_Value(COLUMNNAME_billno);
	}

	public org.compiere.model.I_C_Order getC_Order() throws RuntimeException
    {
		return (org.compiere.model.I_C_Order)MTable.get(getCtx(), org.compiere.model.I_C_Order.Table_Name)
			.getPO(getC_Order_ID(), get_TrxName());	}

	/** Set Order.
		@param C_Order_ID 
		Order
	  */
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Order_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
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
	
	/** Set Order.
	@param C_DocType_ID 
	Order
  */
	public void setC_DocType_ID (int C_DocType_ID)
	{
		if (C_DocType_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_DocType_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
	}

	/** Get Order.
		@return Order
	  */
	public int getC_DocType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_DocType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set Order.
	@param C_DocType_ID 
	Order
  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Order.
		@return Order
	  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** DocAction AD_Reference_ID=135 */
	public static final int DOCACTION_AD_Reference_ID=135;
	/** Complete = CO */
	public static final String DOCACTION_Complete = "CO";
	/** Approve = AP */
	public static final String DOCACTION_Approve = "AP";
	/** Reject = RJ */
	public static final String DOCACTION_Reject = "RJ";
	/** Post = PO */
	public static final String DOCACTION_Post = "PO";
	/** Void = VO */
	public static final String DOCACTION_Void = "VO";
	/** Close = CL */
	public static final String DOCACTION_Close = "CL";
	/** Reverse - Correct = RC */
	public static final String DOCACTION_Reverse_Correct = "RC";
	/** Reverse - Accrual = RA */
	public static final String DOCACTION_Reverse_Accrual = "RA";
	/** Invalidate = IN */
	public static final String DOCACTION_Invalidate = "IN";
	/** Re-activate = RE */
	public static final String DOCACTION_Re_Activate = "RE";
	/** <None> = -- */
	public static final String DOCACTION_None = "--";
	/** Prepare = PR */
	public static final String DOCACTION_Prepare = "PR";
	/** Unlock = XL */
	public static final String DOCACTION_Unlock = "XL";
	/** Wait Complete = WC */
	public static final String DOCACTION_WaitComplete = "WC";
	/** Set Document Action.
		@param DocAction 
		The targeted status of the document
	  */
	public void setDocAction (String DocAction)
	{

		set_Value (COLUMNNAME_DocAction, DocAction);
	}

	/** Get Document Action.
		@return The targeted status of the document
	  */
	public String getDocAction () 
	{
		return (String)get_Value(COLUMNNAME_DocAction);
	}

	/** DocStatus AD_Reference_ID=131 */
	public static final int DOCSTATUS_AD_Reference_ID=131;
	/** Drafted = DR */
	public static final String DOCSTATUS_Drafted = "DR";
	/** Completed = CO */
	public static final String DOCSTATUS_Completed = "CO";
	/** Approved = AP */
	public static final String DOCSTATUS_Approved = "AP";
	/** Not Approved = NA */
	public static final String DOCSTATUS_NotApproved = "NA";
	/** Voided = VO */
	public static final String DOCSTATUS_Voided = "VO";
	/** Invalid = IN */
	public static final String DOCSTATUS_Invalid = "IN";
	/** Reversed = RE */
	public static final String DOCSTATUS_Reversed = "RE";
	/** Closed = CL */
	public static final String DOCSTATUS_Closed = "CL";
	/** Unknown = ?? */
	public static final String DOCSTATUS_Unknown = "??";
	/** In Progress = IP */
	public static final String DOCSTATUS_InProgress = "IP";
	/** Waiting Payment = WP */
	public static final String DOCSTATUS_WaitingPayment = "WP";
	/** Waiting Confirmation = WC */
	public static final String DOCSTATUS_WaitingConfirmation = "WC";
	/** Set Document Status.
		@param DocStatus 
		The current status of the document
	  */
	public void setDocStatus (String DocStatus)
	{

		set_Value (COLUMNNAME_DocStatus, DocStatus);
	}

	/** Get Document Status.
		@return The current status of the document
	  */
	public String getDocStatus () 
	{
		return (String)get_Value(COLUMNNAME_DocStatus);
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

	/** Set Approved.
		@param IsApproved 
		Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved)
	{
		set_ValueNoCheck (COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
	}

	/** Get Approved.
		@return Indicates if this document requires approval
	  */
	public boolean isApproved () 
	{
		Object oo = get_Value(COLUMNNAME_IsApproved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set issuedate.
		@param issuedate issuedate	  */
	public void setissuedate (Timestamp issuedate)
	{
		set_Value (COLUMNNAME_issuedate, issuedate);
	}

	/** Get issuedate.
		@return issuedate	  */
	public Timestamp getissuedate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_issuedate);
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

	/** Set Submitted By.
		@param Submitted_By_ID Submitted By	  */
	public void setSubmitted_By_ID (int Submitted_By_ID)
	{
		if (Submitted_By_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_Submitted_By_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_Submitted_By_ID, Integer.valueOf(Submitted_By_ID));
	}

	/** Get Submitted By.
		@return Submitted By	  */
	public int getSubmitted_By_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Submitted_By_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_PurchaseBillSubmission.
		@param T_PurchaseBillSubmission_ID T_PurchaseBillSubmission	  */
	public void setT_PurchaseBillSubmission_ID (int T_PurchaseBillSubmission_ID)
	{
		if (T_PurchaseBillSubmission_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_PurchaseBillSubmission_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_PurchaseBillSubmission_ID, Integer.valueOf(T_PurchaseBillSubmission_ID));
	}

	/** Get T_PurchaseBillSubmission.
		@return T_PurchaseBillSubmission	  */
	public int getT_PurchaseBillSubmission_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_PurchaseBillSubmission_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_PurchaseBillSubmission_UU.
		@param T_PurchaseBillSubmission_UU T_PurchaseBillSubmission_UU	  */
	public void setT_PurchaseBillSubmission_UU (String T_PurchaseBillSubmission_UU)
	{
		set_Value (COLUMNNAME_T_PurchaseBillSubmission_UU, T_PurchaseBillSubmission_UU);
	}

	/** Get T_PurchaseBillSubmission_UU.
		@return T_PurchaseBillSubmission_UU	  */
	public String getT_PurchaseBillSubmission_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_PurchaseBillSubmission_UU);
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

	/** Set vatchallan.
		@param vatchallan vatchallan	  */
	public void setvatchallan (String vatchallan)
	{
		set_Value (COLUMNNAME_vatchallan, vatchallan);
	}

	/** Get vatchallan.
		@return vatchallan	  */
	public String getvatchallan () 
	{
		return (String)get_Value(COLUMNNAME_vatchallan);
	}




}