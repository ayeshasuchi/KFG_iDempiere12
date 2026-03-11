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

import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_HR_RecruitmentRequisition
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_HR_RecruitmentRequisition extends PO implements I_T_HR_RecruitmentRequisition, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20221025L;

    /** Standard Constructor */
    public X_T_HR_RecruitmentRequisition (Properties ctx, int T_HR_RecruitmentRequisition_ID, String trxName)
    {
      super (ctx, T_HR_RecruitmentRequisition_ID, trxName);
      /** if (T_HR_RecruitmentRequisition_ID == 0)
        {
			setAD_RequestOrg_ID (0);
			setAgeRange (null);
			setDateRequest (new Timestamp( System.currentTimeMillis() ));
// @#Date@
			setHR_Department_ID (0);
			setHR_Employee_Function_ID (0);
			setHR_Employee_Group (null);
			setHR_ProposedJob_ID (0);
			setJobResponsibility (null);
			setManpowerJustification (null);
			setPositionRequestReason (null);
			setT_HR_RecruitmentRequisition_ID (0);
			setVacancyNo (0);
        } */
    }

    /** Load Constructor */
    public X_T_HR_RecruitmentRequisition (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_HR_RecruitmentRequisition[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set AD_RequestOrg_ID.
		@param AD_RequestOrg_ID AD_RequestOrg_ID	  */
	public void setAD_RequestOrg_ID (int AD_RequestOrg_ID)
	{
		if (AD_RequestOrg_ID < 1) 
			set_Value (COLUMNNAME_AD_RequestOrg_ID, null);
		else 
			set_Value (COLUMNNAME_AD_RequestOrg_ID, Integer.valueOf(AD_RequestOrg_ID));
	}

	/** Get AD_RequestOrg_ID.
		@return AD_RequestOrg_ID	  */
	public int getAD_RequestOrg_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_RequestOrg_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_AD_User getAD_User() throws RuntimeException
    {
		return (org.compiere.model.I_AD_User)MTable.get(getCtx(), org.compiere.model.I_AD_User.Table_Name)
			.getPO(getAD_User_ID(), get_TrxName());	}

	/** Set User/Contact.
		@param AD_User_ID 
		User within the system - Internal or Business Partner Contact
	  */
	public void setAD_User_ID (int AD_User_ID)
	{
		if (AD_User_ID < 1) 
			set_Value (COLUMNNAME_AD_User_ID, null);
		else 
			set_Value (COLUMNNAME_AD_User_ID, Integer.valueOf(AD_User_ID));
	}

	/** Get User/Contact.
		@return User within the system - Internal or Business Partner Contact
	  */
	public int getAD_User_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_User_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set AgeRange.
		@param AgeRange AgeRange	  */
	public void setAgeRange (String AgeRange)
	{
		set_Value (COLUMNNAME_AgeRange, AgeRange);
	}

	/** Get AgeRange.
		@return AgeRange	  */
	public String getAgeRange () 
	{
		return (String)get_Value(COLUMNNAME_AgeRange);
	}

	/** Set BudgetedPosition.
		@param BudgetedPosition BudgetedPosition	  */
	public void setBudgetedPosition (boolean BudgetedPosition)
	{
		set_Value (COLUMNNAME_BudgetedPosition, Boolean.valueOf(BudgetedPosition));
	}

	/** Get BudgetedPosition.
		@return BudgetedPosition	  */
	public boolean isBudgetedPosition () 
	{
		Object oo = get_Value(COLUMNNAME_BudgetedPosition);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set BusinessHeadDate.
		@param BusinessHeadDate BusinessHeadDate	  */
	public void setBusinessHeadDate (Timestamp BusinessHeadDate)
	{
		set_Value (COLUMNNAME_BusinessHeadDate, BusinessHeadDate);
	}

	/** Get BusinessHeadDate.
		@return BusinessHeadDate	  */
	public Timestamp getBusinessHeadDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_BusinessHeadDate);
	}

	/** Set BusinessHead_ID.
		@param BusinessHead_ID BusinessHead_ID	  */
	public void setBusinessHead_ID (int BusinessHead_ID)
	{
		if (BusinessHead_ID < 1) 
			set_Value (COLUMNNAME_BusinessHead_ID, null);
		else 
			set_Value (COLUMNNAME_BusinessHead_ID, Integer.valueOf(BusinessHead_ID));
	}

	/** Get BusinessHead_ID.
		@return BusinessHead_ID	  */
	public int getBusinessHead_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_BusinessHead_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set DateRequest.
		@param DateRequest DateRequest	  */
	public void setDateRequest (Timestamp DateRequest)
	{
		set_Value (COLUMNNAME_DateRequest, DateRequest);
	}

	/** Get DateRequest.
		@return DateRequest	  */
	public Timestamp getDateRequest () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateRequest);
	}

	/** Set Department.
		@param Department Department	  */
	public void setDepartment (String Department)
	{
		set_Value (COLUMNNAME_Department, Department);
	}

	/** Get Department.
		@return Department	  */
	public String getDepartment () 
	{
		return (String)get_Value(COLUMNNAME_Department);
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

	/** Set Designation.
		@param Designation Designation	  */
	public void setDesignation (String Designation)
	{
		set_Value (COLUMNNAME_Designation, Designation);
	}

	/** Get Designation.
		@return Designation	  */
	public String getDesignation () 
	{
		return (String)get_Value(COLUMNNAME_Designation);
	}

	/** Set DirectorDate.
		@param DirectorDate DirectorDate	  */
	public void setDirectorDate (Timestamp DirectorDate)
	{
		set_Value (COLUMNNAME_DirectorDate, DirectorDate);
	}

	/** Get DirectorDate.
		@return DirectorDate	  */
	public Timestamp getDirectorDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DirectorDate);
	}

	/** Set Director_ID.
		@param Director_ID Director_ID	  */
	public void setDirector_ID (int Director_ID)
	{
		if (Director_ID < 1) 
			set_Value (COLUMNNAME_Director_ID, null);
		else 
			set_Value (COLUMNNAME_Director_ID, Integer.valueOf(Director_ID));
	}

	/** Get Director_ID.
		@return Director_ID	  */
	public int getDirector_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Director_ID);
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
		set_Value (COLUMNNAME_DocumentNo, DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getDocumentNo () 
	{
		return (String)get_Value(COLUMNNAME_DocumentNo);
	}

	/** Undergraduate or Equivalent = 6 */
	public static final String EDUCATION_LEVEL_UndergraduateOrEquivalent = "6";
	/** HSC or Equivalent = 04 */
	public static final String EDUCATION_LEVEL_HSCOrEquivalent = "04";
	/** SSC or Equivalent = 03 */
	public static final String EDUCATION_LEVEL_SSCOrEquivalent = "03";
	/** Postgraduate = 06 */
	public static final String EDUCATION_LEVEL_Postgraduate = "06";
	/** PhD = 95 */
	public static final String EDUCATION_LEVEL_PhD = "95";
	/** M.Phil = 94 */
	public static final String EDUCATION_LEVEL_MPhil = "94";
	/** Post Doctorate = 93 */
	public static final String EDUCATION_LEVEL_PostDoctorate = "93";
	/** Graduate = 05 */
	public static final String EDUCATION_LEVEL_Graduate = "05";
	/** No Education = 01 */
	public static final String EDUCATION_LEVEL_NoEducation = "01";
	/** Diploma = 5 */
	public static final String EDUCATION_LEVEL_Diploma = "5";
	/** M.B.A = 92 */
	public static final String EDUCATION_LEVEL_MBA = "92";
	/** B.B.A = 8 */
	public static final String EDUCATION_LEVEL_BBA = "8";
	/** Under S.S.C = 02 */
	public static final String EDUCATION_LEVEL_UnderSSC = "02";
	/** D.V.M = 96 */
	public static final String EDUCATION_LEVEL_DVM = "96";
	/** A.H = 97 */
	public static final String EDUCATION_LEVEL_AH = "97";
	/** BS.c Engineer = 9 */
	public static final String EDUCATION_LEVEL_BSCEngineer = "9";
	/** Undergraduate or Equivalent = U */
	//public static final String EDUCATION_LEVEL_UndergraduateOrEquivalent = "U";
	/** HSC or Equivalent = H */
	//public static final String EDUCATION_LEVEL_HSCOrEquivalent = "H";
	/** SSC or Equivalent = S */
	//public static final String EDUCATION_LEVEL_SSCOrEquivalent = "S";
	/** Postgraduate = P */
	//public static final String EDUCATION_LEVEL_Postgraduate = "P";
	/** Professional Degree = 07 */
	public static final String EDUCATION_LEVEL_ProfessionalDegree = "07";
	/** Set Education_Level.
		@param Education_Level Education_Level	  */
	public void setEducation_Level (String Education_Level)
	{

		set_Value (COLUMNNAME_Education_Level, Education_Level);
	}

	/** Get Education_Level.
		@return Education_Level	  */
	public String getEducation_Level () 
	{
		return (String)get_Value(COLUMNNAME_Education_Level);
	}

	/** Set EmployeeID.
		@param EmployeeID EmployeeID	  */
	public void setEmployeeID (String EmployeeID)
	{
		set_Value (COLUMNNAME_EmployeeID, EmployeeID);
	}

	/** Get EmployeeID.
		@return EmployeeID	  */
	public String getEmployeeID () 
	{
		return (String)get_Value(COLUMNNAME_EmployeeID);
	}

	/** Transfer = TF */
	public static final String EMPLOYEETRANSFERSTATUS_Transfer = "TF";
	/** Resigned = RN */
	public static final String EMPLOYEETRANSFERSTATUS_Resigned = "RN";
	/** Dismissed = DM */
	public static final String EMPLOYEETRANSFERSTATUS_Dismissed = "DM";
	/** Terminated = TM */
	public static final String EMPLOYEETRANSFERSTATUS_Terminated = "TM";
	/** Retirement = RT */
	public static final String EMPLOYEETRANSFERSTATUS_Retirement = "RT";
	/** Others = OT */
	public static final String EMPLOYEETRANSFERSTATUS_Others = "OT";
	/** Set Employee Transfer Status.
		@param EmployeeTransferStatus Employee Transfer Status	  */
	public void setEmployeeTransferStatus (String EmployeeTransferStatus)
	{

		set_Value (COLUMNNAME_EmployeeTransferStatus, EmployeeTransferStatus);
	}

	/** Get Employee Transfer Status.
		@return Employee Transfer Status	  */
	public String getEmployeeTransferStatus () 
	{
		return (String)get_Value(COLUMNNAME_EmployeeTransferStatus);
	}

	/** Set Existing employee in the same position.
		@param ExistingEmployeeNo Existing employee in the same position	  */
	public void setExistingEmployeeNo (int ExistingEmployeeNo)
	{
		set_Value (COLUMNNAME_ExistingEmployeeNo, Integer.valueOf(ExistingEmployeeNo));
	}

	/** Get Existing employee in the same position.
		@return Existing employee in the same position	  */
	public int getExistingEmployeeNo () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ExistingEmployeeNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set ExperienceRange.
		@param ExperienceRange ExperienceRange	  */
	public void setExperienceRange (String ExperienceRange)
	{
		set_Value (COLUMNNAME_ExperienceRange, ExperienceRange);
	}

	/** Get ExperienceRange.
		@return ExperienceRange	  */
	public String getExperienceRange () 
	{
		return (String)get_Value(COLUMNNAME_ExperienceRange);
	}

	/** Set Final Approval Date.
		@param FinalApprovalDate Final Approval Date	  */
	public void setFinalApprovalDate (Timestamp FinalApprovalDate)
	{
		set_Value (COLUMNNAME_FinalApprovalDate, FinalApprovalDate);
	}

	/** Get Final Approval Date.
		@return Final Approval Date	  */
	public Timestamp getFinalApprovalDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_FinalApprovalDate);
	}

	/** Set First Interview Date.
		@param FirstInterviewDate First Interview Date	  */
	public void setFirstInterviewDate (Timestamp FirstInterviewDate)
	{
		set_Value (COLUMNNAME_FirstInterviewDate, FirstInterviewDate);
	}

	/** Get First Interview Date.
		@return First Interview Date	  */
	public Timestamp getFirstInterviewDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_FirstInterviewDate);
	}

	/** Set GMHRDate.
		@param GMHRDate GMHRDate	  */
	public void setGMHRDate (Timestamp GMHRDate)
	{
		set_Value (COLUMNNAME_GMHRDate, GMHRDate);
	}

	/** Get GMHRDate.
		@return GMHRDate	  */
	public Timestamp getGMHRDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_GMHRDate);
	}

	/** Set GMHR_ID.
		@param GMHR_ID GMHR_ID	  */
	public void setGMHR_ID (int GMHR_ID)
	{
		if (GMHR_ID < 1) 
			set_Value (COLUMNNAME_GMHR_ID, null);
		else 
			set_Value (COLUMNNAME_GMHR_ID, Integer.valueOf(GMHR_ID));
	}

	/** Get GMHR_ID.
		@return GMHR_ID	  */
	public int getGMHR_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_GMHR_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HR_Approver1Approved.
		@param HR_Approver1Approved HR_Approver1Approved	  */
	public void setHR_Approver1Approved (boolean HR_Approver1Approved)
	{
		set_Value (COLUMNNAME_HR_Approver1Approved, Boolean.valueOf(HR_Approver1Approved));
	}

	/** Get HR_Approver1Approved.
		@return HR_Approver1Approved	  */
	public boolean isHR_Approver1Approved () 
	{
		Object oo = get_Value(COLUMNNAME_HR_Approver1Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set HR_Approver1 Date.
		@param HR_Approver1Date HR_Approver1 Date	  */
	public void setHR_Approver1Date (Timestamp HR_Approver1Date)
	{
		set_Value (COLUMNNAME_HR_Approver1Date, HR_Approver1Date);
	}

	/** Get HR_Approver1 Date.
		@return HR_Approver1 Date	  */
	public Timestamp getHR_Approver1Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_HR_Approver1Date);
	}

	/** Set HR_Approver1.
		@param HR_Approver1_ID HR_Approver1	  */
	public void setHR_Approver1_ID (int HR_Approver1_ID)
	{
		if (HR_Approver1_ID < 1) 
			set_Value (COLUMNNAME_HR_Approver1_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Approver1_ID, Integer.valueOf(HR_Approver1_ID));
	}

	/** Get HR_Approver1.
		@return HR_Approver1	  */
	public int getHR_Approver1_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Approver1_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HR_Approver2Approved.
		@param HR_Approver2Approved HR_Approver2Approved	  */
	public void setHR_Approver2Approved (boolean HR_Approver2Approved)
	{
		set_Value (COLUMNNAME_HR_Approver2Approved, Boolean.valueOf(HR_Approver2Approved));
	}

	/** Get HR_Approver2Approved.
		@return HR_Approver2Approved	  */
	public boolean isHR_Approver2Approved () 
	{
		Object oo = get_Value(COLUMNNAME_HR_Approver2Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set HR_Approver2 Date.
		@param HR_Approver2Date HR_Approver2 Date	  */
	public void setHR_Approver2Date (Timestamp HR_Approver2Date)
	{
		set_Value (COLUMNNAME_HR_Approver2Date, HR_Approver2Date);
	}

	/** Get HR_Approver2 Date.
		@return HR_Approver2 Date	  */
	public Timestamp getHR_Approver2Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_HR_Approver2Date);
	}

	/** Set HR_Approver2.
		@param HR_Approver2_ID HR_Approver2	  */
	public void setHR_Approver2_ID (int HR_Approver2_ID)
	{
		if (HR_Approver2_ID < 1) 
			set_Value (COLUMNNAME_HR_Approver2_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Approver2_ID, Integer.valueOf(HR_Approver2_ID));
	}

	/** Get HR_Approver2.
		@return HR_Approver2	  */
	public int getHR_Approver2_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Approver2_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Payroll Department.
		@param HR_Department_ID Payroll Department	  */
	public void setHR_Department_ID (int HR_Department_ID)
	{
		if (HR_Department_ID < 1) 
			set_Value (COLUMNNAME_HR_Department_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Department_ID, Integer.valueOf(HR_Department_ID));
	}

	/** Get Payroll Department.
		@return Payroll Department	  */
	public int getHR_Department_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Department_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Employee Education Information.
		@param HR_Education_ID Employee Education Information	  */
	public void setHR_Education_ID (int HR_Education_ID)
	{
		if (HR_Education_ID < 1) 
			set_Value (COLUMNNAME_HR_Education_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Education_ID, Integer.valueOf(HR_Education_ID));
	}

	/** Get Employee Education Information.
		@return Employee Education Information	  */
	public int getHR_Education_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Education_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HR_Employee_Function_ID.
		@param HR_Employee_Function_ID HR_Employee_Function_ID	  */
	public void setHR_Employee_Function_ID (int HR_Employee_Function_ID)
	{
		if (HR_Employee_Function_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_Function_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_Function_ID, Integer.valueOf(HR_Employee_Function_ID));
	}

	/** Get HR_Employee_Function_ID.
		@return HR_Employee_Function_ID	  */
	public int getHR_Employee_Function_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_Function_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Management = MT */
	public static final String HR_EMPLOYEE_GROUP_Management = "MT";
	/** NonManagement = NM */
	public static final String HR_EMPLOYEE_GROUP_NonManagement = "NM";
	/** Set Employee Group.
		@param HR_Employee_Group Employee Group	  */
	public void setHR_Employee_Group (String HR_Employee_Group)
	{

		set_Value (COLUMNNAME_HR_Employee_Group, HR_Employee_Group);
	}

	/** Get Employee Group.
		@return Employee Group	  */
	public String getHR_Employee_Group () 
	{
		return (String)get_Value(COLUMNNAME_HR_Employee_Group);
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

	/** Set Payroll.
		@param HR_Payroll_ID Payroll	  */
	public void setHR_Payroll_ID (int HR_Payroll_ID)
	{
		if (HR_Payroll_ID < 1) 
			set_Value (COLUMNNAME_HR_Payroll_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Payroll_ID, Integer.valueOf(HR_Payroll_ID));
	}

	/** Get Payroll.
		@return Payroll	  */
	public int getHR_Payroll_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Payroll_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Proposed Position.
		@param HR_ProposedJob_ID Proposed Position	  */
	public void setHR_ProposedJob_ID (int HR_ProposedJob_ID)
	{
		if (HR_ProposedJob_ID < 1) 
			set_Value (COLUMNNAME_HR_ProposedJob_ID, null);
		else 
			set_Value (COLUMNNAME_HR_ProposedJob_ID, Integer.valueOf(HR_ProposedJob_ID));
	}

	/** Get Proposed Position.
		@return Proposed Position	  */
	public int getHR_ProposedJob_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_ProposedJob_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Replaced Employee Department .
		@param HR_ReplacedDepartment_ID Replaced Employee Department 	  */
	public void setHR_ReplacedDepartment_ID (int HR_ReplacedDepartment_ID)
	{
		if (HR_ReplacedDepartment_ID < 1) 
			set_Value (COLUMNNAME_HR_ReplacedDepartment_ID, null);
		else 
			set_Value (COLUMNNAME_HR_ReplacedDepartment_ID, Integer.valueOf(HR_ReplacedDepartment_ID));
	}

	/** Get Replaced Employee Department .
		@return Replaced Employee Department 	  */
	public int getHR_ReplacedDepartment_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_ReplacedDepartment_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Replaced Employee Org.
		@param HR_ReplacedOrg_ID Replaced Employee Org	  */
	public void setHR_ReplacedOrg_ID (int HR_ReplacedOrg_ID)
	{
		if (HR_ReplacedOrg_ID < 1) 
			set_Value (COLUMNNAME_HR_ReplacedOrg_ID, null);
		else 
			set_Value (COLUMNNAME_HR_ReplacedOrg_ID, Integer.valueOf(HR_ReplacedOrg_ID));
	}

	/** Get Replaced Employee Org.
		@return Replaced Employee Org	  */
	public int getHR_ReplacedOrg_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_ReplacedOrg_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Employee Being Replaced.
		@param HR_ReplaceEmployee_ID Employee Being Replaced	  */
	public void setHR_ReplaceEmployee_ID (int HR_ReplaceEmployee_ID)
	{
		if (HR_ReplaceEmployee_ID < 1) 
			set_Value (COLUMNNAME_HR_ReplaceEmployee_ID, null);
		else 
			set_Value (COLUMNNAME_HR_ReplaceEmployee_ID, Integer.valueOf(HR_ReplaceEmployee_ID));
	}

	/** Get Employee Being Replaced.
		@return Employee Being Replaced	  */
	public int getHR_ReplaceEmployee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_ReplaceEmployee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HRVerification.
		@param HRVerification HRVerification	  */
	public void setHRVerification (String HRVerification)
	{
		set_Value (COLUMNNAME_HRVerification, HRVerification);
	}

	/** Get HRVerification.
		@return HRVerification	  */
	public String getHRVerification () 
	{
		return (String)get_Value(COLUMNNAME_HRVerification);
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

	/** Set Sent To Recommender.
		@param IsSentToRecommender Sent To Recommender	  */
	public void setIsSentToRecommender (boolean IsSentToRecommender)
	{
		set_Value (COLUMNNAME_IsSentToRecommender, Boolean.valueOf(IsSentToRecommender));
	}

	/** Get Sent To Recommender.
		@return Sent To Recommender	  */
	public boolean isSentToRecommender () 
	{
		Object oo = get_Value(COLUMNNAME_IsSentToRecommender);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Job Advertisement Date.
		@param JobAdvertisementDate Job Advertisement Date	  */
	public void setJobAdvertisementDate (Timestamp JobAdvertisementDate)
	{
		set_Value (COLUMNNAME_JobAdvertisementDate, JobAdvertisementDate);
	}

	/** Get Job Advertisement Date.
		@return Job Advertisement Date	  */
	public Timestamp getJobAdvertisementDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_JobAdvertisementDate);
	}

	/** Set Job Responsibility.
		@param JobResponsibility Job Responsibility	  */
	public void setJobResponsibility (String JobResponsibility)
	{
		set_Value (COLUMNNAME_JobResponsibility, JobResponsibility);
	}

	/** Get Job Responsibility.
		@return Job Responsibility	  */
	public String getJobResponsibility () 
	{
		return (String)get_Value(COLUMNNAME_JobResponsibility);
	}

	/** Set LocatorFrom.
		@param LocatorFrom LocatorFrom	  */
	public void setLocatorFrom (String LocatorFrom)
	{
		set_Value (COLUMNNAME_LocatorFrom, LocatorFrom);
	}

	/** Get LocatorFrom.
		@return LocatorFrom	  */
	public String getLocatorFrom () 
	{
		return (String)get_Value(COLUMNNAME_LocatorFrom);
	}

	/** Set ManagingDirectorDate.
		@param ManagingDirectorDate ManagingDirectorDate	  */
	public void setManagingDirectorDate (Timestamp ManagingDirectorDate)
	{
		set_Value (COLUMNNAME_ManagingDirectorDate, ManagingDirectorDate);
	}

	/** Get ManagingDirectorDate.
		@return ManagingDirectorDate	  */
	public Timestamp getManagingDirectorDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ManagingDirectorDate);
	}

	/** Set ManagingDirector_ID.
		@param ManagingDirector_ID ManagingDirector_ID	  */
	public void setManagingDirector_ID (int ManagingDirector_ID)
	{
		if (ManagingDirector_ID < 1) 
			set_Value (COLUMNNAME_ManagingDirector_ID, null);
		else 
			set_Value (COLUMNNAME_ManagingDirector_ID, Integer.valueOf(ManagingDirector_ID));
	}

	/** Get ManagingDirector_ID.
		@return ManagingDirector_ID	  */
	public int getManagingDirector_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ManagingDirector_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set ManpowerJustification.
		@param ManpowerJustification ManpowerJustification	  */
	public void setManpowerJustification (String ManpowerJustification)
	{
		set_Value (COLUMNNAME_ManpowerJustification, ManpowerJustification);
	}

	/** Get ManpowerJustification.
		@return ManpowerJustification	  */
	public String getManpowerJustification () 
	{
		return (String)get_Value(COLUMNNAME_ManpowerJustification);
	}

	/** Set Monthly CTC (approximate).
		@param MonthlyCTC Monthly CTC (approximate)	  */
	public void setMonthlyCTC (String MonthlyCTC)
	{
		set_Value (COLUMNNAME_MonthlyCTC, MonthlyCTC);
	}

	/** Get Monthly CTC (approximate).
		@return Monthly CTC (approximate)	  */
	public String getMonthlyCTC () 
	{
		return (String)get_Value(COLUMNNAME_MonthlyCTC);
	}

	/** Set Monthly Salary Range.
		@param MonthlySalaryRange Monthly Salary Range	  */
	public void setMonthlySalaryRange (String MonthlySalaryRange)
	{
		set_Value (COLUMNNAME_MonthlySalaryRange, MonthlySalaryRange);
	}

	/** Get Monthly Salary Range.
		@return Monthly Salary Range	  */
	public String getMonthlySalaryRange () 
	{
		return (String)get_Value(COLUMNNAME_MonthlySalaryRange);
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

	/** Set Number of Approved Position.
		@param NumberApprovedPosition Number of Approved Position	  */
	public void setNumberApprovedPosition (int NumberApprovedPosition)
	{
		set_Value (COLUMNNAME_NumberApprovedPosition, Integer.valueOf(NumberApprovedPosition));
	}

	/** Get Number of Approved Position.
		@return Number of Approved Position	  */
	public int getNumberApprovedPosition () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_NumberApprovedPosition);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Position Detials.
		@param PositionDetials Position Detials	  */
	public void setPositionDetials (String PositionDetials)
	{
		set_Value (COLUMNNAME_PositionDetials, PositionDetials);
	}

	/** Get Position Detials.
		@return Position Detials	  */
	public String getPositionDetials () 
	{
		return (String)get_Value(COLUMNNAME_PositionDetials);
	}

	/** New Opening = NO */
	public static final String POSITIONREQUESTREASON_NewOpening = "NO";
	/** Replacement = RP */
	public static final String POSITIONREQUESTREASON_Replacement = "RP";
	/** Planned Addition = 10000002 */
	public static final String POSITIONREQUESTREASON_PlannedAddition = "10000002";
	/** Others = 10000003 */
	public static final String POSITIONREQUESTREASON_Others = "10000003";
	/** Set PositionRequestReason.
		@param PositionRequestReason PositionRequestReason	  */
	public void setPositionRequestReason (String PositionRequestReason)
	{

		set_Value (COLUMNNAME_PositionRequestReason, PositionRequestReason);
	}

	/** Get PositionRequestReason.
		@return PositionRequestReason	  */
	public String getPositionRequestReason () 
	{
		return (String)get_Value(COLUMNNAME_PositionRequestReason);
	}

	/** Set PositionRequestReasonOther.
		@param PositionRequestReasonOther PositionRequestReasonOther	  */
	public void setPositionRequestReasonOther (String PositionRequestReasonOther)
	{
		set_Value (COLUMNNAME_PositionRequestReasonOther, PositionRequestReasonOther);
	}

	/** Get PositionRequestReasonOther.
		@return PositionRequestReasonOther	  */
	public String getPositionRequestReasonOther () 
	{
		return (String)get_Value(COLUMNNAME_PositionRequestReasonOther);
	}

	/** Set Preferred Experience In.
		@param PreferredExperience Preferred Experience In	  */
	public void setPreferredExperience (String PreferredExperience)
	{
		set_Value (COLUMNNAME_PreferredExperience, PreferredExperience);
	}

	/** Get Preferred Experience In.
		@return Preferred Experience In	  */
	public String getPreferredExperience () 
	{
		return (String)get_Value(COLUMNNAME_PreferredExperience);
	}

	/** Set Number of Present Requirement.
		@param PresentRequirementPosition Number of Present Requirement	  */
	public void setPresentRequirementPosition (int PresentRequirementPosition)
	{
		set_Value (COLUMNNAME_PresentRequirementPosition, Integer.valueOf(PresentRequirementPosition));
	}

	/** Get Number of Present Requirement.
		@return Number of Present Requirement	  */
	public int getPresentRequirementPosition () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_PresentRequirementPosition);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set ProposedPosition.
		@param ProposedPosition ProposedPosition	  */
	public void setProposedPosition (String ProposedPosition)
	{
		set_Value (COLUMNNAME_ProposedPosition, ProposedPosition);
	}

	/** Get ProposedPosition.
		@return ProposedPosition	  */
	public String getProposedPosition () 
	{
		return (String)get_Value(COLUMNNAME_ProposedPosition);
	}

	/** Set Recommender1 Approved.
		@param Recommender1Approved Recommender1 Approved	  */
	public void setRecommender1Approved (boolean Recommender1Approved)
	{
		set_Value (COLUMNNAME_Recommender1Approved, Boolean.valueOf(Recommender1Approved));
	}

	/** Get Recommender1 Approved.
		@return Recommender1 Approved	  */
	public boolean isRecommender1Approved () 
	{
		Object oo = get_Value(COLUMNNAME_Recommender1Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Recommender1_Date.
		@param Recommender1_Date Recommender1_Date	  */
	public void setRecommender1_Date (Timestamp Recommender1_Date)
	{
		set_Value (COLUMNNAME_Recommender1_Date, Recommender1_Date);
	}

	/** Get Recommender1_Date.
		@return Recommender1_Date	  */
	public Timestamp getRecommender1_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Recommender1_Date);
	}

	/** Set Recommender1_ID.
		@param Recommender1_ID Recommender1_ID	  */
	public void setRecommender1_ID (int Recommender1_ID)
	{
		if (Recommender1_ID < 1) 
			set_Value (COLUMNNAME_Recommender1_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender1_ID, Integer.valueOf(Recommender1_ID));
	}

	/** Get Recommender1_ID.
		@return Recommender1_ID	  */
	public int getRecommender1_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender1_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Recommender1_Signature.
		@param Recommender1_Signature_ID Recommender1_Signature	  */
	public void setRecommender1_Signature_ID (int Recommender1_Signature_ID)
	{
		if (Recommender1_Signature_ID < 1) 
			set_Value (COLUMNNAME_Recommender1_Signature_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender1_Signature_ID, Integer.valueOf(Recommender1_Signature_ID));
	}

	/** Get Recommender1_Signature.
		@return Recommender1_Signature	  */
	public int getRecommender1_Signature_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender1_Signature_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Recommender2 Approved.
		@param Recommender2Approved Recommender2 Approved	  */
	public void setRecommender2Approved (boolean Recommender2Approved)
	{
		set_Value (COLUMNNAME_Recommender2Approved, Boolean.valueOf(Recommender2Approved));
	}

	/** Get Recommender2 Approved.
		@return Recommender2 Approved	  */
	public boolean isRecommender2Approved () 
	{
		Object oo = get_Value(COLUMNNAME_Recommender2Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Recommender2_Date.
		@param Recommender2_Date Recommender2_Date	  */
	public void setRecommender2_Date (Timestamp Recommender2_Date)
	{
		set_Value (COLUMNNAME_Recommender2_Date, Recommender2_Date);
	}

	/** Get Recommender2_Date.
		@return Recommender2_Date	  */
	public Timestamp getRecommender2_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Recommender2_Date);
	}

	/** Set Recommender2_ID.
		@param Recommender2_ID Recommender2_ID	  */
	public void setRecommender2_ID (int Recommender2_ID)
	{
		if (Recommender2_ID < 1) 
			set_Value (COLUMNNAME_Recommender2_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender2_ID, Integer.valueOf(Recommender2_ID));
	}

	/** Get Recommender2_ID.
		@return Recommender2_ID	  */
	public int getRecommender2_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender2_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Recommender2_Signature.
		@param Recommender2_Signature_ID Recommender2_Signature	  */
	public void setRecommender2_Signature_ID (int Recommender2_Signature_ID)
	{
		if (Recommender2_Signature_ID < 1) 
			set_Value (COLUMNNAME_Recommender2_Signature_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender2_Signature_ID, Integer.valueOf(Recommender2_Signature_ID));
	}

	/** Get Recommender2_Signature.
		@return Recommender2_Signature	  */
	public int getRecommender2_Signature_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender2_Signature_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Recommender3 Approved.
		@param Recommender3Approved Recommender3 Approved	  */
	public void setRecommender3Approved (boolean Recommender3Approved)
	{
		set_Value (COLUMNNAME_Recommender3Approved, Boolean.valueOf(Recommender3Approved));
	}

	/** Get Recommender3 Approved.
		@return Recommender3 Approved	  */
	public boolean isRecommender3Approved () 
	{
		Object oo = get_Value(COLUMNNAME_Recommender3Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Recommender3_Date.
		@param Recommender3_Date Recommender3_Date	  */
	public void setRecommender3_Date (Timestamp Recommender3_Date)
	{
		set_Value (COLUMNNAME_Recommender3_Date, Recommender3_Date);
	}

	/** Get Recommender3_Date.
		@return Recommender3_Date	  */
	public Timestamp getRecommender3_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Recommender3_Date);
	}

	/** Set Recommender3_ID.
		@param Recommender3_ID Recommender3_ID	  */
	public void setRecommender3_ID (int Recommender3_ID)
	{
		if (Recommender3_ID < 1) 
			set_Value (COLUMNNAME_Recommender3_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender3_ID, Integer.valueOf(Recommender3_ID));
	}

	/** Get Recommender3_ID.
		@return Recommender3_ID	  */
	public int getRecommender3_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender3_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Recommender3_Signature.
		@param Recommender3_Signature_ID Recommender3_Signature	  */
	public void setRecommender3_Signature_ID (int Recommender3_Signature_ID)
	{
		if (Recommender3_Signature_ID < 1) 
			set_Value (COLUMNNAME_Recommender3_Signature_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender3_Signature_ID, Integer.valueOf(Recommender3_Signature_ID));
	}

	/** Get Recommender3_Signature.
		@return Recommender3_Signature	  */
	public int getRecommender3_Signature_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender3_Signature_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Recommender4 Approved.
		@param Recommender4Approved Recommender4 Approved	  */
	public void setRecommender4Approved (boolean Recommender4Approved)
	{
		set_Value (COLUMNNAME_Recommender4Approved, Boolean.valueOf(Recommender4Approved));
	}

	/** Get Recommender4 Approved.
		@return Recommender4 Approved	  */
	public boolean isRecommender4Approved () 
	{
		Object oo = get_Value(COLUMNNAME_Recommender4Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Recommender4_Date.
		@param Recommender4_Date Recommender4_Date	  */
	public void setRecommender4_Date (Timestamp Recommender4_Date)
	{
		set_Value (COLUMNNAME_Recommender4_Date, Recommender4_Date);
	}

	/** Get Recommender4_Date.
		@return Recommender4_Date	  */
	public Timestamp getRecommender4_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Recommender4_Date);
	}

	/** Set Recommender4_ID.
		@param Recommender4_ID Recommender4_ID	  */
	public void setRecommender4_ID (int Recommender4_ID)
	{
		if (Recommender4_ID < 1) 
			set_Value (COLUMNNAME_Recommender4_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender4_ID, Integer.valueOf(Recommender4_ID));
	}

	/** Get Recommender4_ID.
		@return Recommender4_ID	  */
	public int getRecommender4_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender4_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Recommender4_Signature.
		@param Recommender4_Signature_ID Recommender4_Signature	  */
	public void setRecommender4_Signature_ID (int Recommender4_Signature_ID)
	{
		if (Recommender4_Signature_ID < 1) 
			set_Value (COLUMNNAME_Recommender4_Signature_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender4_Signature_ID, Integer.valueOf(Recommender4_Signature_ID));
	}

	/** Get Recommender4_Signature.
		@return Recommender4_Signature	  */
	public int getRecommender4_Signature_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender4_Signature_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Remarks For Position Change.
		@param RemarksForPositionChange Remarks For Position Change	  */
	public void setRemarksForPositionChange (String RemarksForPositionChange)
	{
		set_Value (COLUMNNAME_RemarksForPositionChange, RemarksForPositionChange);
	}

	/** Get Remarks For Position Change.
		@return Remarks For Position Change	  */
	public String getRemarksForPositionChange () 
	{
		return (String)get_Value(COLUMNNAME_RemarksForPositionChange);
	}

	/** Set Replaced Employee Designation.
		@param ReplacedEmployeeDesignation Replaced Employee Designation	  */
	public void setReplacedEmployeeDesignation (String ReplacedEmployeeDesignation)
	{
		set_Value (COLUMNNAME_ReplacedEmployeeDesignation, ReplacedEmployeeDesignation);
	}

	/** Get Replaced Employee Designation.
		@return Replaced Employee Designation	  */
	public String getReplacedEmployeeDesignation () 
	{
		return (String)get_Value(COLUMNNAME_ReplacedEmployeeDesignation);
	}

	/** Set Replaced Employee ID.
		@param ReplacedEmployeeID Replaced Employee ID	  */
	public void setReplacedEmployeeID (String ReplacedEmployeeID)
	{
		set_Value (COLUMNNAME_ReplacedEmployeeID, ReplacedEmployeeID);
	}

	/** Get Replaced Employee ID.
		@return Replaced Employee ID	  */
	public String getReplacedEmployeeID () 
	{
		return (String)get_Value(COLUMNNAME_ReplacedEmployeeID);
	}

	/** Set RequestBy.
		@param RequestBy RequestBy	  */
	public void setRequestBy (String RequestBy)
	{
		set_Value (COLUMNNAME_RequestBy, RequestBy);
	}

	/** Get RequestBy.
		@return RequestBy	  */
	public String getRequestBy () 
	{
		return (String)get_Value(COLUMNNAME_RequestBy);
	}

	/** Set Requisition Approved Date.
		@param RequisitionApprovedDate Requisition Approved Date	  */
	public void setRequisitionApprovedDate (Timestamp RequisitionApprovedDate)
	{
		set_Value (COLUMNNAME_RequisitionApprovedDate, RequisitionApprovedDate);
	}

	/** Get Requisition Approved Date.
		@return Requisition Approved Date	  */
	public Timestamp getRequisitionApprovedDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_RequisitionApprovedDate);
	}

	/** Set Requisition Reference No..
		@param RequisitionReferenceNo Requisition Reference No.	  */
	public void setRequisitionReferenceNo (String RequisitionReferenceNo)
	{
		set_Value (COLUMNNAME_RequisitionReferenceNo, RequisitionReferenceNo);
	}

	/** Get Requisition Reference No..
		@return Requisition Reference No.	  */
	public String getRequisitionReferenceNo () 
	{
		return (String)get_Value(COLUMNNAME_RequisitionReferenceNo);
	}

	/** KFG = KFG */
	public static final String SBU_KFG = "KFG";
	/** KML = KML */
	public static final String SBU_KML = "KML";
	/** KFIL = KFIL */
	public static final String SBU_KFIL = "KFIL";
	/** KFK = KFK */
	public static final String SBU_KFK = "KFK";
	/** Sysnova = Sysnova */
	public static final String SBU_Sysnova = "Sysnova";
	/** Hawk Eye Digital = HED */
	public static final String SBU_HawkEyeDigital = "HED";
	/** Set SBU.
		@param SBU SBU	  */
	public void setSBU (String SBU)
	{

		set_Value (COLUMNNAME_SBU, SBU);
	}

	/** Get SBU.
		@return SBU	  */
	public String getSBU () 
	{
		return (String)get_Value(COLUMNNAME_SBU);
	}

	/** Set Second Interview Date.
		@param SecondInterviewDate Second Interview Date	  */
	public void setSecondInterviewDate (Timestamp SecondInterviewDate)
	{
		set_Value (COLUMNNAME_SecondInterviewDate, SecondInterviewDate);
	}

	/** Get Second Interview Date.
		@return Second Interview Date	  */
	public Timestamp getSecondInterviewDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_SecondInterviewDate);
	}

	/** Set SendToRecommender.
		@param SendToRecommender SendToRecommender	  */
	public void setSendToRecommender (String SendToRecommender)
	{
		set_Value (COLUMNNAME_SendToRecommender, SendToRecommender);
	}

	/** Get SendToRecommender.
		@return SendToRecommender	  */
	public String getSendToRecommender () 
	{
		return (String)get_Value(COLUMNNAME_SendToRecommender);
	}

	/** Set Skills.
		@param Skills Skills	  */
	public void setSkills (String Skills)
	{
		set_Value (COLUMNNAME_Skills, Skills);
	}

	/** Get Skills.
		@return Skills	  */
	public String getSkills () 
	{
		return (String)get_Value(COLUMNNAME_Skills);
	}

	/** Newspaper = 10000004 */
	public static final String SOURCECANDIDATEPOOL_Newspaper = "10000004";
	/** Online Job Portal = 10000005 */
	public static final String SOURCECANDIDATEPOOL_OnlineJobPortal = "10000005";
	/** Headhunter = 10000006 */
	public static final String SOURCECANDIDATEPOOL_Headhunter = "10000006";
	/** Email = 10000007 */
	public static final String SOURCECANDIDATEPOOL_Email = "10000007";
	/** Internal Reference = 10000008 */
	public static final String SOURCECANDIDATEPOOL_InternalReference = "10000008";
	/** Outsource = 10000009 */
	public static final String SOURCECANDIDATEPOOL_Outsource = "10000009";
	/** Set Source of Candidate Pool.
		@param SourceCandidatePool Source of Candidate Pool	  */
	public void setSourceCandidatePool (String SourceCandidatePool)
	{

		set_Value (COLUMNNAME_SourceCandidatePool, SourceCandidatePool);
	}

	/** Get Source of Candidate Pool.
		@return Source of Candidate Pool	  */
	public String getSourceCandidatePool () 
	{
		return (String)get_Value(COLUMNNAME_SourceCandidatePool);
	}

	/** Set Subject.
		@param Subject 
		Email Message Subject
	  */
	public void setSubject (String Subject)
	{
		set_Value (COLUMNNAME_Subject, Subject);
	}

	/** Get Subject.
		@return Email Message Subject
	  */
	public String getSubject () 
	{
		return (String)get_Value(COLUMNNAME_Subject);
	}

	/** Set Recruitment Requisition.
		@param T_HR_RecruitmentRequisition_ID Recruitment Requisition	  */
	public void setT_HR_RecruitmentRequisition_ID (int T_HR_RecruitmentRequisition_ID)
	{
		if (T_HR_RecruitmentRequisition_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_HR_RecruitmentRequisition_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_HR_RecruitmentRequisition_ID, Integer.valueOf(T_HR_RecruitmentRequisition_ID));
	}

	/** Get Recruitment Requisition.
		@return Recruitment Requisition	  */
	public int getT_HR_RecruitmentRequisition_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_RecruitmentRequisition_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_RecruitmentRequisition_UU.
		@param T_HR_RecruitmentRequisition_UU T_HR_RecruitmentRequisition_UU	  */
	public void setT_HR_RecruitmentRequisition_UU (String T_HR_RecruitmentRequisition_UU)
	{
		set_Value (COLUMNNAME_T_HR_RecruitmentRequisition_UU, T_HR_RecruitmentRequisition_UU);
	}

	/** Get T_HR_RecruitmentRequisition_UU.
		@return T_HR_RecruitmentRequisition_UU	  */
	public String getT_HR_RecruitmentRequisition_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_HR_RecruitmentRequisition_UU);
	}

	/** Set Total Cost of Job Advertisement.
		@param TotalCostJobAdvertisement Total Cost of Job Advertisement	  */
	public void setTotalCostJobAdvertisement (BigDecimal TotalCostJobAdvertisement)
	{
		set_Value (COLUMNNAME_TotalCostJobAdvertisement, TotalCostJobAdvertisement);
	}

	/** Get Total Cost of Job Advertisement.
		@return Total Cost of Job Advertisement	  */
	public BigDecimal getTotalCostJobAdvertisement () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalCostJobAdvertisement);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set VacancyNo.
		@param VacancyNo VacancyNo	  */
	public void setVacancyNo (int VacancyNo)
	{
		set_Value (COLUMNNAME_VacancyNo, Integer.valueOf(VacancyNo));
	}

	/** Get VacancyNo.
		@return VacancyNo	  */
	public int getVacancyNo () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_VacancyNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set No. Of Vacant Position.
		@param VacantNo No. Of Vacant Position	  */
	public void setVacantNo (int VacantNo)
	{
		set_Value (COLUMNNAME_VacantNo, Integer.valueOf(VacantNo));
	}

	/** Get No. Of Vacant Position.
		@return No. Of Vacant Position	  */
	public int getVacantNo () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_VacantNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/*
	 * @23Nov2023@ recommender 5 to 8
	 */
	
	/** Set Recommender5 Approved.
		@param Recommender5Approved Recommender5 Approved	  */
	public void setRecommender5Approved (boolean Recommender5Approved)
	{
		set_Value (COLUMNNAME_Recommender5Approved, Boolean.valueOf(Recommender5Approved));
	}
	
	/** Get Recommender5 Approved.
		@return Recommender5 Approved	  */
	public boolean isRecommender5Approved () 
	{
		Object oo = get_Value(COLUMNNAME_Recommender5Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	/** Set Recommender5_Date.
		@param Recommender5_Date Recommender5_Date	  */
	public void setRecommender5_Date (Timestamp Recommender5_Date)
	{
		set_Value (COLUMNNAME_Recommender5_Date, Recommender5_Date);
	}
	
	/** Get Recommender5_Date.
		@return Recommender5_Date	  */
	public Timestamp getRecommender5_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Recommender5_Date);
	}
	
	/** Set Recommender5_ID.
		@param Recommender5_ID Recommender5_ID	  */
	public void setRecommender5_ID (int Recommender5_ID)
	{
		if (Recommender5_ID < 1) 
			set_Value (COLUMNNAME_Recommender5_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender5_ID, Integer.valueOf(Recommender5_ID));
	}
	
	/** Get Recommender5_ID.
		@return Recommender5_ID	  */
	public int getRecommender5_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender5_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	/** Set Recommender6 Approved.
		@param Recommender6Approved Recommender6 Approved	  */
	public void setRecommender6Approved (boolean Recommender6Approved)
	{
		set_Value (COLUMNNAME_Recommender6Approved, Boolean.valueOf(Recommender6Approved));
	}

	/** Get Recommender6 Approved.
		@return Recommender6 Approved	  */
	public boolean isRecommender6Approved () 
	{
		Object oo = get_Value(COLUMNNAME_Recommender6Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Recommender6_Date.
		@param Recommender6_Date Recommender6_Date	  */
	public void setRecommender6_Date (Timestamp Recommender6_Date)
	{
		set_Value (COLUMNNAME_Recommender6_Date, Recommender6_Date);
	}

	/** Get Recommender6_Date.
		@return Recommender6_Date	  */
	public Timestamp getRecommender6_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Recommender6_Date);
	}

	/** Set Recommender6_ID.
		@param Recommender6_ID Recommender6_ID	  */
	public void setRecommender6_ID (int Recommender6_ID)
	{
		if (Recommender6_ID < 1) 
			set_Value (COLUMNNAME_Recommender6_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender6_ID, Integer.valueOf(Recommender6_ID));
	}

	/** Get Recommender6_ID.
		@return Recommender6_ID	  */
	public int getRecommender6_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender6_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set Recommender7 Approved.
		@param Recommender7Approved Recommender7 Approved	  */
	public void setRecommender7Approved (boolean Recommender7Approved)
	{
		set_Value (COLUMNNAME_Recommender7Approved, Boolean.valueOf(Recommender7Approved));
	}

	/** Get Recommender7 Approved.
		@return Recommender7 Approved	  */
	public boolean isRecommender7Approved () 
	{
		Object oo = get_Value(COLUMNNAME_Recommender7Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Recommender7_Date.
		@param Recommender7_Date Recommender7_Date	  */
	public void setRecommender7_Date (Timestamp Recommender7_Date)
	{
		set_Value (COLUMNNAME_Recommender7_Date, Recommender7_Date);
	}

	/** Get Recommender7_Date.
		@return Recommender7_Date	  */
	public Timestamp getRecommender7_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Recommender7_Date);
	}

	/** Set Recommender7_ID.
		@param Recommender7_ID Recommender7_ID	  */
	public void setRecommender7_ID (int Recommender7_ID)
	{
		if (Recommender7_ID < 1) 
			set_Value (COLUMNNAME_Recommender7_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender7_ID, Integer.valueOf(Recommender7_ID));
	}

	/** Get Recommender7_ID.
		@return Recommender7_ID	  */
	public int getRecommender7_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender7_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set Recommender8 Approved.
		@param Recommender8Approved Recommender8 Approved	  */
	public void setRecommender8Approved (boolean Recommender8Approved)
	{
		set_Value (COLUMNNAME_Recommender8Approved, Boolean.valueOf(Recommender8Approved));
	}

	/** Get Recommender8 Approved.
		@return Recommender8 Approved	  */
	public boolean isRecommender8Approved () 
	{
		Object oo = get_Value(COLUMNNAME_Recommender8Approved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Recommender8_Date.
		@param Recommender8_Date Recommender8_Date	  */
	public void setRecommender8_Date (Timestamp Recommender8_Date)
	{
		set_Value (COLUMNNAME_Recommender8_Date, Recommender8_Date);
	}

	/** Get Recommender8_Date.
		@return Recommender8_Date	  */
	public Timestamp getRecommender8_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Recommender8_Date);
	}

	/** Set Recommender8_ID.
		@param Recommender8_ID Recommender8_ID	  */
	public void setRecommender8_ID (int Recommender8_ID)
	{
		if (Recommender8_ID < 1) 
			set_Value (COLUMNNAME_Recommender8_ID, null);
		else 
			set_Value (COLUMNNAME_Recommender8_ID, Integer.valueOf(Recommender8_ID));
	}

	/** Get Recommender8_ID.
		@return Recommender8_ID	  */
	public int getRecommender8_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Recommender8_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set Recommender1_Msg.
		@param Recommender1_Msg 
		Optional short Recommender1_Msg of the record
	  */
	public void setRecommender1_Msg (String Recommender1_Msg)
	{
		set_Value (COLUMNNAME_Recommender1_Msg, Recommender1_Msg);
	}

	/** Get Recommender1_Msg.
		@return Optional short Recommender1_Msg of the record
	  */
	public String getRecommender1_Msg () 
	{
		return (String)get_Value(COLUMNNAME_Recommender1_Msg);
	}
	

	/** Set Recommender2_Msg.
		@param Recommender2_Msg 
		Optional short Recommender2_Msg of the record
	  */
	public void setRecommender2_Msg (String Recommender2_Msg)
	{
		set_Value (COLUMNNAME_Recommender2_Msg, Recommender2_Msg);
	}

	/** Get Recommender2_Msg.
		@return Optional short Recommender2_Msg of the record
	  */
	public String getRecommender2_Msg () 
	{
		return (String)get_Value(COLUMNNAME_Recommender2_Msg);
	}
	
	/** Set Recommender3_Msg.
		@param Recommender3_Msg 
		Optional short Recommender3_Msg of the record
	  */
	public void setRecommender3_Msg (String Recommender3_Msg)
	{
		set_Value (COLUMNNAME_Recommender3_Msg, Recommender3_Msg);
	}

	/** Get Recommender3_Msg.
		@return Optional short Recommender3_Msg of the record
	  */
	public String getRecommender3_Msg () 
	{
		return (String)get_Value(COLUMNNAME_Recommender3_Msg);
	}
	

	/** Set Recommender4_Msg.
		@param Recommender4_Msg 
		Optional short Recommender4_Msg of the record
	  */
	public void setRecommender4_Msg (String Recommender4_Msg)
	{
		set_Value (COLUMNNAME_Recommender4_Msg, Recommender4_Msg);
	}

	/** Get Recommender4_Msg.
		@return Optional short Recommender4_Msg of the record
	  */
	public String getRecommender4_Msg () 
	{
		return (String)get_Value(COLUMNNAME_Recommender4_Msg);
	}


	/** Set Recommender5_Msg.
		@param Recommender5_Msg 
		Optional short Recommender5_Msg of the record
	  */
	public void setRecommender5_Msg (String Recommender5_Msg)
	{
		set_Value (COLUMNNAME_Recommender5_Msg, Recommender5_Msg);
	}

	/** Get Recommender5_Msg.
		@return Optional short Recommender5_Msg of the record
	  */
	public String getRecommender5_Msg () 
	{
		return (String)get_Value(COLUMNNAME_Recommender5_Msg);
	}


	/** Set Recommender6_Msg.
		@param Recommender6_Msg 
		Optional short Recommender6_Msg of the record
	  */
	public void setRecommender6_Msg (String Recommender6_Msg)
	{
		set_Value (COLUMNNAME_Recommender6_Msg, Recommender6_Msg);
	}

	/** Get Recommender6_Msg.
		@return Optional short Recommender6_Msg of the record
	  */
	public String getRecommender6_Msg () 
	{
		return (String)get_Value(COLUMNNAME_Recommender6_Msg);
	}


	/** Set Recommender7_Msg.
		@param Recommender7_Msg 
		Optional short Recommender7_Msg of the record
	  */
	public void setRecommender7_Msg (String Recommender7_Msg)
	{
		set_Value (COLUMNNAME_Recommender7_Msg, Recommender7_Msg);
	}

	/** Get Recommender7_Msg.
		@return Optional short Recommender7_Msg of the record
	  */
	public String getRecommender7_Msg () 
	{
		return (String)get_Value(COLUMNNAME_Recommender7_Msg);
	}


	/** Set Recommender8_Msg.
		@param Recommender8_Msg 
		Optional short Recommender8_Msg of the record
	  */
	public void setRecommender8_Msg (String Recommender8_Msg)
	{
		set_Value (COLUMNNAME_Recommender8_Msg, Recommender8_Msg);
	}

	/** Get Recommender8_Msg.
		@return Optional short Recommender8_Msg of the record
	  */
	public String getRecommender8_Msg () 
	{
		return (String)get_Value(COLUMNNAME_Recommender8_Msg);
	}


	/** Set HR_Approver1_Msg.
		@param HR_Approver1_Msg 
		Optional short HR_Approver1_Msg of the record
	  */
	public void setHR_Approver1_Msg (String HR_Approver1_Msg)
	{
		set_Value (COLUMNNAME_HR_Approver1_Msg, HR_Approver1_Msg);
	}

	/** Get HR_Approver1_Msg.
		@return Optional short HR_Approver1_Msg of the record
	  */
	public String getHR_Approver1_Msg () 
	{
		return (String)get_Value(COLUMNNAME_HR_Approver1_Msg);
	}
	

	/** Set HR_Approver2_Msg.
		@param HR_Approver2_Msg 
		Optional short HR_Approver2_Msg of the record
	  */
	public void setHR_Approver2_Msg (String HR_Approver2_Msg)
	{
		set_Value (COLUMNNAME_HR_Approver2_Msg, HR_Approver2_Msg);
	}

	/** Get HR_Approver2_Msg.
		@return Optional short HR_Approver2_Msg of the record
	  */
	public String getHR_Approver2_Msg () 
	{
		return (String)get_Value(COLUMNNAME_HR_Approver2_Msg);
	}


	/** Set GM_Msg.
		@param GM_Msg 
		Optional short GM_Msg of the record
	  */
	public void setGM_Msg (String GM_Msg)
	{
		set_Value (COLUMNNAME_GM_Msg, GM_Msg);
	}

	/** Get GM_Msg.
		@return Optional short GM_Msg of the record
	  */
	public String getGM_Msg () 
	{
		return (String)get_Value(COLUMNNAME_GM_Msg);
	}
	
	/** Set Number of Present Requirement (HR).
	@param PresentRequirementPositionHR Number of Present Requirement (HR)	  */
	public void setPresentRequirementPositionHR (int PresentRequirementPositionHR)
	{
		set_Value (COLUMNNAME_PresentRequirementPositionHR, Integer.valueOf(PresentRequirementPositionHR));
	}
	
	/** Get Number of Present Requirement (HR).
		@return Number of Present Requirement (HR)	  */
	public int getPresentRequirementPositionHR () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_PresentRequirementPositionHR);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set No. Of Vacant Position (HR).
		@param VacantNoHR No. Of Vacant Position (HR)	  */
	public void setVacantNoHR (int VacantNoHR)
	{
		set_Value (COLUMNNAME_VacantNoHR, Integer.valueOf(VacantNoHR));
	}

	/** Get No. Of Vacant Position (HR).
		@return No. Of Vacant Position (HR)	  */
	public int getVacantNoHR () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_VacantNoHR);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set Existing employee in the same position (HR).
	@param ExistingEmployeeNoByHR Existing employee in the same position (HR)	  */
	public void setExistingEmployeeNoByHR (int ExistingEmployeeNoByHR)
	{
		set_Value (COLUMNNAME_ExistingEmployeeNoByHR, Integer.valueOf(ExistingEmployeeNoByHR));
	}
	
	/** Get Existing employee in the same position (HR).
		@return Existing employee in the same position (HR)	  */
	public int getExistingEmployeeNoByHR () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ExistingEmployeeNoByHR);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set Number of Approved Position (HR).
		@param NumberApprovedPositionHR Number of Approved Position (HR)	  */
	public void setNumberApprovedPositionHR (int NumberApprovedPositionHR)
	{
		set_Value (COLUMNNAME_NumberApprovedPositionHR, Integer.valueOf(NumberApprovedPositionHR));
	}

	/** Get Number of Approved Position (HR).
		@return Number of Approved Position (HR)	  */
	public int getNumberApprovedPositionHR () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_NumberApprovedPositionHR);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	//end
	
	/*
	 * 02 nov 2024
	 */
	/** Set SentToRecDate.
	@param SentToRecDate SentToRecDate	  */
	public void setSentToRecDate (Timestamp SentToRecDate)
	{
		set_Value (COLUMNNAME_SentToRecDate, SentToRecDate);
	}
	
	/** Get SentToRecDate.
		@return SentToRecDate	  */
	public Timestamp getSentToRecDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_SentToRecDate);
	}
	//end
}
