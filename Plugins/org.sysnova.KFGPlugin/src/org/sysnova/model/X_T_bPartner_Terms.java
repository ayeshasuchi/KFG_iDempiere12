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

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_bPartner_Terms
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_bPartner_Terms extends PO implements I_T_bPartner_Terms, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220801L;

    /** Standard Constructor */
    public X_T_bPartner_Terms (Properties ctx, int T_bPartner_Terms_ID, String trxName)
    {
      super (ctx, T_bPartner_Terms_ID, trxName);
      /** if (T_bPartner_Terms_ID == 0)
        {
			setDocumentNo (null);
			setT_bPartner_Terms_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_bPartner_Terms (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_bPartner_Terms[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException
    {
		return (org.compiere.model.I_C_DocType)MTable.get(getCtx(), org.compiere.model.I_C_DocType.Table_Name)
			.getPO(getC_DocType_ID(), get_TrxName());	}

	/** Set Document Type.
		@param C_DocType_ID 
		Document type or rules
	  */
	public void setC_DocType_ID (int C_DocType_ID)
	{
		if (C_DocType_ID < 0) 
			set_Value (COLUMNNAME_C_DocType_ID, null);
		else 
			set_Value (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
	}

	/** Get Document Type.
		@return Document type or rules
	  */
	public int getC_DocType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_DocType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_SalesRegion getC_SalesRegion() throws RuntimeException
    {
		return (org.compiere.model.I_C_SalesRegion)MTable.get(getCtx(), org.compiere.model.I_C_SalesRegion.Table_Name)
			.getPO(getC_SalesRegion_ID(), get_TrxName());	}

	/** Set Sales Region.
		@param C_SalesRegion_ID 
		Sales coverage region
	  */
	public void setC_SalesRegion_ID (int C_SalesRegion_ID)
	{
		if (C_SalesRegion_ID < 1) 
			set_Value (COLUMNNAME_C_SalesRegion_ID, null);
		else 
			set_Value (COLUMNNAME_C_SalesRegion_ID, Integer.valueOf(C_SalesRegion_ID));
	}

	/** Get Sales Region.
		@return Sales coverage region
	  */
	public int getC_SalesRegion_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_SalesRegion_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Document No.
		@param DocumentNo 
		Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo)
	{
		set_ValueNoCheck (COLUMNNAME_DocumentNo, DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getDocumentNo () 
	{
		return (String)get_Value(COLUMNNAME_DocumentNo);
	}

	/** Set Approved.
		@param IsApproved 
		Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved)
	{
		set_Value (COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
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

	/** Tread Terms = TT */
	public static final String RECORDTYPE_TreadTerms = "TT";
	/** Exclusivity Type = ET */
	public static final String RECORDTYPE_ExclusivityType = "ET";
	/** Credit Limit = CL */
	public static final String RECORDTYPE_CreditLimit = "CL";
	/** Set Record Type.
		@param RecordType Record Type	  */
	public void setRecordType (String RecordType)
	{

		set_Value (COLUMNNAME_RecordType, RecordType);
	}

	/** Get Record Type.
		@return Record Type	  */
	public String getRecordType () 
	{
		return (String)get_Value(COLUMNNAME_RecordType);
	}

	/** Set Submitted By.
		@param Submitted_By_ID Submitted By	  */
	public void setSubmitted_By_ID (int Submitted_By_ID)
	{
		if (Submitted_By_ID < 1) 
			set_Value (COLUMNNAME_Submitted_By_ID, null);
		else 
			set_Value (COLUMNNAME_Submitted_By_ID, Integer.valueOf(Submitted_By_ID));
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

	/** Set T_bPartner_Terms.
		@param T_bPartner_Terms_ID T_bPartner_Terms	  */
	public void setT_bPartner_Terms_ID (int T_bPartner_Terms_ID)
	{
		if (T_bPartner_Terms_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_bPartner_Terms_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_bPartner_Terms_ID, Integer.valueOf(T_bPartner_Terms_ID));
	}

	/** Get T_bPartner_Terms.
		@return T_bPartner_Terms	  */
	public int getT_bPartner_Terms_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_bPartner_Terms_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_bPartner_Terms_UU.
		@param T_bPartner_Terms_UU T_bPartner_Terms_UU	  */
	public void setT_bPartner_Terms_UU (String T_bPartner_Terms_UU)
	{
		set_Value (COLUMNNAME_T_bPartner_Terms_UU, T_bPartner_Terms_UU);
	}

	/** Get T_bPartner_Terms_UU.
		@return T_bPartner_Terms_UU	  */
	public String getT_bPartner_Terms_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_bPartner_Terms_UU);
	}
	
	
	/**
	 * Set Supervisor.
	 * 
	 * @param Supervisor_ID
	 *            Supervisor for this user/organization - used for escalation
	 *            and approval
	 */
	public void setSupervisor_ID(int Supervisor_ID) {
		if (Supervisor_ID < 1)
			set_Value(COLUMNNAME_Supervisor_ID, null);
		else
			set_Value(COLUMNNAME_Supervisor_ID, Integer.valueOf(Supervisor_ID));
	}

	/**
	 * Get Supervisor.
	 * 
	 * @return Supervisor for this user/organization - used for escalation and
	 *         approval
	 */
	public int getSupervisor_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Supervisor_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	

	/** Set Approved_Date.
		@param Approved_Date Approved_Date	  */
	public void setApproved_Date (Timestamp Approved_Date)
	{
		set_Value (COLUMNNAME_Approved_Date, Approved_Date);
	}

	/** Get Approved_Date.
		@return Approved_Date	  */
	public Timestamp getApproved_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Approved_Date);
	}

}