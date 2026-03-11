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
/** Generated Model for T_ICGeneral
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ICGeneral extends PO implements I_T_ICGeneral, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230425L;

    /** Standard Constructor */
    public X_T_ICGeneral (Properties ctx, int T_ICGeneral_ID, String trxName)
    {
      super (ctx, T_ICGeneral_ID, trxName);
      /** if (T_ICGeneral_ID == 0)
        {
			setDocAction (null);
// CO
			setSupervisor_ID (0);
			setT_ICGeneral_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_ICGeneral (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ICGeneral[")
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
			set_ValueNoCheck (COLUMNNAME_C_DocType_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
	}

	/** Get Document Type.
		@return Document type or rules
	  */
	
	//anika
	public void setCreatedBy (int CreatedBy)
	{
		if (CreatedBy < 0) 
			set_ValueNoCheck (COLUMNNAME_CreatedBy, null);
		else 
			set_ValueNoCheck (COLUMNNAME_CreatedBy, Integer.valueOf(CreatedBy));
	}
	//anika
	public int getC_DocType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_DocType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException
    {
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_Name)
			.getPO(getC_Period_ID(), get_TrxName());	}

	/** Set Period.
		@param C_Period_ID 
		Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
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

	/** Set Payroll Job.
		@param HR_Job_ID Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID)
	{
		if (HR_Job_ID < 1) 
			set_Value (COLUMNNAME_HR_Job_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Job_ID, Integer.valueOf(HR_Job_ID));
	}

	/** Get Payroll Job.
		@return Payroll Job	  */
	public int getHR_Job_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Job_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Mobile Number.
		@param MobileNumber 
		Mobile Number
	  */
	public void setMobileNumber (String MobileNumber)
	{
		set_Value (COLUMNNAME_MobileNumber, MobileNumber);
	}

	/** Get Mobile Number.
		@return Mobile Number
	  */
	public String getMobileNumber () 
	{
		return (String)get_Value(COLUMNNAME_MobileNumber);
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

	/** Set No of Chemical Store.
		@param NoofChemStore No of Chemical Store	  */
	public void setNoofChemStore (int NoofChemStore)
	{
		set_Value (COLUMNNAME_NoofChemStore, Integer.valueOf(NoofChemStore));
	}

	/** Get No of Chemical Store.
		@return No of Chemical Store	  */
	public int getNoofChemStore () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_NoofChemStore);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set No of General Store.
		@param NOofGenStore No of General Store	  */
	public void setNOofGenStore (int NOofGenStore)
	{
		set_Value (COLUMNNAME_NOofGenStore, Integer.valueOf(NOofGenStore));
	}

	/** Get No of General Store.
		@return No of General Store	  */
	public int getNOofGenStore () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_NOofGenStore);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set No of Office Room.
		@param NOofOfficeRoom No of Office Room	  */
	public void setNOofOfficeRoom (int NOofOfficeRoom)
	{
		set_Value (COLUMNNAME_NOofOfficeRoom, Integer.valueOf(NOofOfficeRoom));
	}

	/** Get No of Office Room.
		@return No of Office Room	  */
	public int getNOofOfficeRoom () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_NOofOfficeRoom);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set No of Production Room.
		@param NoofProductionRoom No of Production Room	  */
	public void setNoofProductionRoom (int NoofProductionRoom)
	{
		set_Value (COLUMNNAME_NoofProductionRoom, Integer.valueOf(NoofProductionRoom));
	}

	/** Get No of Production Room.
		@return No of Production Room	  */
	public int getNoofProductionRoom () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_NoofProductionRoom);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Open Space (If any).
		@param OpenSpace Open Space (If any)	  */
	public void setOpenSpace (String OpenSpace)
	{
		set_Value (COLUMNNAME_OpenSpace, OpenSpace);
	}

	/** Get Open Space (If any).
		@return Open Space (If any)	  */
	public String getOpenSpace () 
	{
		return (String)get_Value(COLUMNNAME_OpenSpace);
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

	/** Set Register Date.
		@param register_date Register Date	  */
	public void setregister_date (Timestamp register_date)
	{
		set_Value (COLUMNNAME_register_date, register_date);
	}

	/** Get Register Date.
		@return Register Date	  */
	public Timestamp getregister_date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_register_date);
	}

	/** Set Supervisor.
		@param Supervisor_ID 
		Supervisor for this user/organization - used for escalation and approval
	  */
	public void setSupervisor_ID (int Supervisor_ID)
	{
		if (Supervisor_ID < 1) 
			set_Value (COLUMNNAME_Supervisor_ID, null);
		else 
			set_Value (COLUMNNAME_Supervisor_ID, Integer.valueOf(Supervisor_ID));
	}

	/** Get Supervisor.
		@return Supervisor for this user/organization - used for escalation and approval
	  */
	public int getSupervisor_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Supervisor_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set t_ICGeneral.
		@param T_ICGeneral_ID t_ICGeneral	  */
	public void setT_ICGeneral_ID (int T_ICGeneral_ID)
	{
		if (T_ICGeneral_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, Integer.valueOf(T_ICGeneral_ID));
	}

	/** Get t_ICGeneral.
		@return t_ICGeneral	  */
	public int getT_ICGeneral_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICGeneral_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set t_ICGeneral_UU.
		@param T_ICGeneral_UU t_ICGeneral_UU	  */
	public void setT_ICGeneral_UU (String T_ICGeneral_UU)
	{
		set_Value (COLUMNNAME_T_ICGeneral_UU, T_ICGeneral_UU);
	}

	/** Get t_ICGeneral_UU.
		@return t_ICGeneral_UU	  */
	public String getT_ICGeneral_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ICGeneral_UU);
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
}