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

/** Generated Interface for T_HR_RecruitmentRequisition
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_HR_RecruitmentRequisition 
{

    /** TableName=T_HR_RecruitmentRequisition */
    public static final String Table_Name = "T_HR_RecruitmentRequisition";

    /** AD_Table_ID=1000392 */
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

    /** Column name AD_RequestOrg_ID */
    public static final String COLUMNNAME_AD_RequestOrg_ID = "AD_RequestOrg_ID";

	/** Set AD_RequestOrg_ID	  */
	public void setAD_RequestOrg_ID (int AD_RequestOrg_ID);

	/** Get AD_RequestOrg_ID	  */
	public int getAD_RequestOrg_ID();

    /** Column name AD_User_ID */
    public static final String COLUMNNAME_AD_User_ID = "AD_User_ID";

	/** Set User/Contact.
	  * User within the system - Internal or Business Partner Contact
	  */
	public void setAD_User_ID (int AD_User_ID);

	/** Get User/Contact.
	  * User within the system - Internal or Business Partner Contact
	  */
	public int getAD_User_ID();

	public org.compiere.model.I_AD_User getAD_User() throws RuntimeException;

    /** Column name AgeRange */
    public static final String COLUMNNAME_AgeRange = "AgeRange";

	/** Set AgeRange	  */
	public void setAgeRange (String AgeRange);

	/** Get AgeRange	  */
	public String getAgeRange();

    /** Column name BudgetedPosition */
    public static final String COLUMNNAME_BudgetedPosition = "BudgetedPosition";

	/** Set BudgetedPosition	  */
	public void setBudgetedPosition (boolean BudgetedPosition);

	/** Get BudgetedPosition	  */
	public boolean isBudgetedPosition();

    /** Column name BusinessHeadDate */
    public static final String COLUMNNAME_BusinessHeadDate = "BusinessHeadDate";

	/** Set BusinessHeadDate	  */
	public void setBusinessHeadDate (Timestamp BusinessHeadDate);

	/** Get BusinessHeadDate	  */
	public Timestamp getBusinessHeadDate();

    /** Column name BusinessHead_ID */
    public static final String COLUMNNAME_BusinessHead_ID = "BusinessHead_ID";

	/** Set BusinessHead_ID	  */
	public void setBusinessHead_ID (int BusinessHead_ID);

	/** Get BusinessHead_ID	  */
	public int getBusinessHead_ID();

    /** Column name C_DocType_ID */
    public static final String COLUMNNAME_C_DocType_ID = "C_DocType_ID";

	/** Set Document Type.
	  * Document type or rules
	  */
	public void setC_DocType_ID (int C_DocType_ID);

	/** Get Document Type.
	  * Document type or rules
	  */
	public int getC_DocType_ID();

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException;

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

    /** Column name DateRequest */
    public static final String COLUMNNAME_DateRequest = "DateRequest";

	/** Set DateRequest	  */
	public void setDateRequest (Timestamp DateRequest);

	/** Get DateRequest	  */
	public Timestamp getDateRequest();

    /** Column name Department */
    public static final String COLUMNNAME_Department = "Department";

	/** Set Department	  */
	public void setDepartment (String Department);

	/** Get Department	  */
	public String getDepartment();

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

    /** Column name Designation */
    public static final String COLUMNNAME_Designation = "Designation";

	/** Set Designation	  */
	public void setDesignation (String Designation);

	/** Get Designation	  */
	public String getDesignation();

    /** Column name DirectorDate */
    public static final String COLUMNNAME_DirectorDate = "DirectorDate";

	/** Set DirectorDate	  */
	public void setDirectorDate (Timestamp DirectorDate);

	/** Get DirectorDate	  */
	public Timestamp getDirectorDate();

    /** Column name Director_ID */
    public static final String COLUMNNAME_Director_ID = "Director_ID";

	/** Set Director_ID	  */
	public void setDirector_ID (int Director_ID);

	/** Get Director_ID	  */
	public int getDirector_ID();

    /** Column name DocAction */
    public static final String COLUMNNAME_DocAction = "DocAction";

	/** Set Document Action.
	  * The targeted status of the document
	  */
	public void setDocAction (String DocAction);

	/** Get Document Action.
	  * The targeted status of the document
	  */
	public String getDocAction();

    /** Column name DocStatus */
    public static final String COLUMNNAME_DocStatus = "DocStatus";

	/** Set Document Status.
	  * The current status of the document
	  */
	public void setDocStatus (String DocStatus);

	/** Get Document Status.
	  * The current status of the document
	  */
	public String getDocStatus();

    /** Column name DocumentNo */
    public static final String COLUMNNAME_DocumentNo = "DocumentNo";

	/** Set Document No.
	  * Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo);

	/** Get Document No.
	  * Document sequence number of the document
	  */
	public String getDocumentNo();

    /** Column name Education_Level */
    public static final String COLUMNNAME_Education_Level = "Education_Level";

	/** Set Education_Level	  */
	public void setEducation_Level (String Education_Level);

	/** Get Education_Level	  */
	public String getEducation_Level();

    /** Column name EmployeeID */
    public static final String COLUMNNAME_EmployeeID = "EmployeeID";

	/** Set EmployeeID	  */
	public void setEmployeeID (String EmployeeID);

	/** Get EmployeeID	  */
	public String getEmployeeID();

    /** Column name EmployeeTransferStatus */
    public static final String COLUMNNAME_EmployeeTransferStatus = "EmployeeTransferStatus";

	/** Set Employee Transfer Status	  */
	public void setEmployeeTransferStatus (String EmployeeTransferStatus);

	/** Get Employee Transfer Status	  */
	public String getEmployeeTransferStatus();

    /** Column name ExistingEmployeeNo */
    public static final String COLUMNNAME_ExistingEmployeeNo = "ExistingEmployeeNo";

	/** Set Existing employee in the same position	  */
	public void setExistingEmployeeNo (int ExistingEmployeeNo);

	/** Get Existing employee in the same position	  */
	public int getExistingEmployeeNo();

    /** Column name ExperienceRange */
    public static final String COLUMNNAME_ExperienceRange = "ExperienceRange";

	/** Set ExperienceRange	  */
	public void setExperienceRange (String ExperienceRange);

	/** Get ExperienceRange	  */
	public String getExperienceRange();

    /** Column name FinalApprovalDate */
    public static final String COLUMNNAME_FinalApprovalDate = "FinalApprovalDate";

	/** Set Final Approval Date	  */
	public void setFinalApprovalDate (Timestamp FinalApprovalDate);

	/** Get Final Approval Date	  */
	public Timestamp getFinalApprovalDate();

    /** Column name FirstInterviewDate */
    public static final String COLUMNNAME_FirstInterviewDate = "FirstInterviewDate";

	/** Set First Interview Date	  */
	public void setFirstInterviewDate (Timestamp FirstInterviewDate);

	/** Get First Interview Date	  */
	public Timestamp getFirstInterviewDate();

    /** Column name GMHRDate */
    public static final String COLUMNNAME_GMHRDate = "GMHRDate";

	/** Set GMHRDate	  */
	public void setGMHRDate (Timestamp GMHRDate);

	/** Get GMHRDate	  */
	public Timestamp getGMHRDate();

    /** Column name GMHR_ID */
    public static final String COLUMNNAME_GMHR_ID = "GMHR_ID";

	/** Set GMHR_ID	  */
	public void setGMHR_ID (int GMHR_ID);

	/** Get GMHR_ID	  */
	public int getGMHR_ID();

    /** Column name HR_Approver1Approved */
    public static final String COLUMNNAME_HR_Approver1Approved = "HR_Approver1Approved";

	/** Set HR_Approver1Approved	  */
	public void setHR_Approver1Approved (boolean HR_Approver1Approved);

	/** Get HR_Approver1Approved	  */
	public boolean isHR_Approver1Approved();

    /** Column name HR_Approver1Date */
    public static final String COLUMNNAME_HR_Approver1Date = "HR_Approver1Date";

	/** Set HR_Approver1 Date	  */
	public void setHR_Approver1Date (Timestamp HR_Approver1Date);

	/** Get HR_Approver1 Date	  */
	public Timestamp getHR_Approver1Date();

    /** Column name HR_Approver1_ID */
    public static final String COLUMNNAME_HR_Approver1_ID = "HR_Approver1_ID";

	/** Set HR_Approver1	  */
	public void setHR_Approver1_ID (int HR_Approver1_ID);

	/** Get HR_Approver1	  */
	public int getHR_Approver1_ID();

    /** Column name HR_Approver2Approved */
    public static final String COLUMNNAME_HR_Approver2Approved = "HR_Approver2Approved";

	/** Set HR_Approver2Approved	  */
	public void setHR_Approver2Approved (boolean HR_Approver2Approved);

	/** Get HR_Approver2Approved	  */
	public boolean isHR_Approver2Approved();

    /** Column name HR_Approver2Date */
    public static final String COLUMNNAME_HR_Approver2Date = "HR_Approver2Date";

	/** Set HR_Approver2 Date	  */
	public void setHR_Approver2Date (Timestamp HR_Approver2Date);

	/** Get HR_Approver2 Date	  */
	public Timestamp getHR_Approver2Date();

    /** Column name HR_Approver2_ID */
    public static final String COLUMNNAME_HR_Approver2_ID = "HR_Approver2_ID";

	/** Set HR_Approver2	  */
	public void setHR_Approver2_ID (int HR_Approver2_ID);

	/** Get HR_Approver2	  */
	public int getHR_Approver2_ID();

    /** Column name HR_Department_ID */
    public static final String COLUMNNAME_HR_Department_ID = "HR_Department_ID";

	/** Set Payroll Department	  */
	public void setHR_Department_ID (int HR_Department_ID);

	/** Get Payroll Department	  */
	public int getHR_Department_ID();

    /** Column name HR_Education_ID */
    public static final String COLUMNNAME_HR_Education_ID = "HR_Education_ID";

	/** Set Employee Education Information	  */
	public void setHR_Education_ID (int HR_Education_ID);

	/** Get Employee Education Information	  */
	public int getHR_Education_ID();

    /** Column name HR_Employee_Function_ID */
    public static final String COLUMNNAME_HR_Employee_Function_ID = "HR_Employee_Function_ID";

	/** Set HR_Employee_Function_ID	  */
	public void setHR_Employee_Function_ID (int HR_Employee_Function_ID);

	/** Get HR_Employee_Function_ID	  */
	public int getHR_Employee_Function_ID();

//	public I_HR_Employee_Function getHR_Employee_Function() throws RuntimeException;

    /** Column name HR_Employee_Group */
    public static final String COLUMNNAME_HR_Employee_Group = "HR_Employee_Group";

	/** Set Employee Group	  */
	public void setHR_Employee_Group (String HR_Employee_Group);

	/** Get Employee Group	  */
	public String getHR_Employee_Group();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

    /** Column name HR_Job_ID */
    public static final String COLUMNNAME_HR_Job_ID = "HR_Job_ID";

	/** Set Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID);

	/** Get Payroll Job	  */
	public int getHR_Job_ID();

    /** Column name HR_Payroll_ID */
    public static final String COLUMNNAME_HR_Payroll_ID = "HR_Payroll_ID";

	/** Set Payroll	  */
	public void setHR_Payroll_ID (int HR_Payroll_ID);

	/** Get Payroll	  */
	public int getHR_Payroll_ID();

    /** Column name HR_ProposedJob_ID */
    public static final String COLUMNNAME_HR_ProposedJob_ID = "HR_ProposedJob_ID";

	/** Set Proposed Position	  */
	public void setHR_ProposedJob_ID (int HR_ProposedJob_ID);

	/** Get Proposed Position	  */
	public int getHR_ProposedJob_ID();

    /** Column name HR_ReplacedDepartment_ID */
    public static final String COLUMNNAME_HR_ReplacedDepartment_ID = "HR_ReplacedDepartment_ID";

	/** Set Replaced Employee Department 	  */
	public void setHR_ReplacedDepartment_ID (int HR_ReplacedDepartment_ID);

	/** Get Replaced Employee Department 	  */
	public int getHR_ReplacedDepartment_ID();

    /** Column name HR_ReplacedOrg_ID */
    public static final String COLUMNNAME_HR_ReplacedOrg_ID = "HR_ReplacedOrg_ID";

	/** Set Replaced Employee Org	  */
	public void setHR_ReplacedOrg_ID (int HR_ReplacedOrg_ID);

	/** Get Replaced Employee Org	  */
	public int getHR_ReplacedOrg_ID();

    /** Column name HR_ReplaceEmployee_ID */
    public static final String COLUMNNAME_HR_ReplaceEmployee_ID = "HR_ReplaceEmployee_ID";

	/** Set Employee Being Replaced	  */
	public void setHR_ReplaceEmployee_ID (int HR_ReplaceEmployee_ID);

	/** Get Employee Being Replaced	  */
	public int getHR_ReplaceEmployee_ID();

    /** Column name HRVerification */
    public static final String COLUMNNAME_HRVerification = "HRVerification";

	/** Set HRVerification	  */
	public void setHRVerification (String HRVerification);

	/** Get HRVerification	  */
	public String getHRVerification();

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

    /** Column name IsSentToRecommender */
    public static final String COLUMNNAME_IsSentToRecommender = "IsSentToRecommender";

	/** Set Sent To Recommender	  */
	public void setIsSentToRecommender (boolean IsSentToRecommender);

	/** Get Sent To Recommender	  */
	public boolean isSentToRecommender();

    /** Column name JobAdvertisementDate */
    public static final String COLUMNNAME_JobAdvertisementDate = "JobAdvertisementDate";

	/** Set Job Advertisement Date	  */
	public void setJobAdvertisementDate (Timestamp JobAdvertisementDate);

	/** Get Job Advertisement Date	  */
	public Timestamp getJobAdvertisementDate();

    /** Column name JobResponsibility */
    public static final String COLUMNNAME_JobResponsibility = "JobResponsibility";

	/** Set Job Responsibility	  */
	public void setJobResponsibility (String JobResponsibility);

	/** Get Job Responsibility	  */
	public String getJobResponsibility();

    /** Column name LocatorFrom */
    public static final String COLUMNNAME_LocatorFrom = "LocatorFrom";

	/** Set LocatorFrom	  */
	public void setLocatorFrom (String LocatorFrom);

	/** Get LocatorFrom	  */
	public String getLocatorFrom();

    /** Column name ManagingDirectorDate */
    public static final String COLUMNNAME_ManagingDirectorDate = "ManagingDirectorDate";

	/** Set ManagingDirectorDate	  */
	public void setManagingDirectorDate (Timestamp ManagingDirectorDate);

	/** Get ManagingDirectorDate	  */
	public Timestamp getManagingDirectorDate();

    /** Column name ManagingDirector_ID */
    public static final String COLUMNNAME_ManagingDirector_ID = "ManagingDirector_ID";

	/** Set ManagingDirector_ID	  */
	public void setManagingDirector_ID (int ManagingDirector_ID);

	/** Get ManagingDirector_ID	  */
	public int getManagingDirector_ID();

    /** Column name ManpowerJustification */
    public static final String COLUMNNAME_ManpowerJustification = "ManpowerJustification";

	/** Set ManpowerJustification	  */
	public void setManpowerJustification (String ManpowerJustification);

	/** Get ManpowerJustification	  */
	public String getManpowerJustification();

    /** Column name MonthlyCTC */
    public static final String COLUMNNAME_MonthlyCTC = "MonthlyCTC";

	/** Set Monthly CTC (approximate)	  */
	public void setMonthlyCTC (String MonthlyCTC);

	/** Get Monthly CTC (approximate)	  */
	public String getMonthlyCTC();

    /** Column name MonthlySalaryRange */
    public static final String COLUMNNAME_MonthlySalaryRange = "MonthlySalaryRange";

	/** Set Monthly Salary Range	  */
	public void setMonthlySalaryRange (String MonthlySalaryRange);

	/** Get Monthly Salary Range	  */
	public String getMonthlySalaryRange();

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

    /** Column name NumberApprovedPosition */
    public static final String COLUMNNAME_NumberApprovedPosition = "NumberApprovedPosition";

	/** Set Number of Approved Position	  */
	public void setNumberApprovedPosition (int NumberApprovedPosition);

	/** Get Number of Approved Position	  */
	public int getNumberApprovedPosition();

    /** Column name PositionDetials */
    public static final String COLUMNNAME_PositionDetials = "PositionDetials";

	/** Set Position Detials	  */
	public void setPositionDetials (String PositionDetials);

	/** Get Position Detials	  */
	public String getPositionDetials();

    /** Column name PositionRequestReason */
    public static final String COLUMNNAME_PositionRequestReason = "PositionRequestReason";

	/** Set PositionRequestReason	  */
	public void setPositionRequestReason (String PositionRequestReason);

	/** Get PositionRequestReason	  */
	public String getPositionRequestReason();

    /** Column name PositionRequestReasonOther */
    public static final String COLUMNNAME_PositionRequestReasonOther = "PositionRequestReasonOther";

	/** Set PositionRequestReasonOther	  */
	public void setPositionRequestReasonOther (String PositionRequestReasonOther);

	/** Get PositionRequestReasonOther	  */
	public String getPositionRequestReasonOther();

    /** Column name PreferredExperience */
    public static final String COLUMNNAME_PreferredExperience = "PreferredExperience";

	/** Set Preferred Experience In	  */
	public void setPreferredExperience (String PreferredExperience);

	/** Get Preferred Experience In	  */
	public String getPreferredExperience();

    /** Column name PresentRequirementPosition */
    public static final String COLUMNNAME_PresentRequirementPosition = "PresentRequirementPosition";

	/** Set Number of Present Requirement	  */
	public void setPresentRequirementPosition (int PresentRequirementPosition);

	/** Get Number of Present Requirement	  */
	public int getPresentRequirementPosition();

    /** Column name Processed */
    public static final String COLUMNNAME_Processed = "Processed";

	/** Set Processed.
	  * The document has been processed
	  */
	public void setProcessed (boolean Processed);

	/** Get Processed.
	  * The document has been processed
	  */
	public boolean isProcessed();

    /** Column name Processing */
    public static final String COLUMNNAME_Processing = "Processing";

	/** Set Process Now	  */
	public void setProcessing (boolean Processing);

	/** Get Process Now	  */
	public boolean isProcessing();

    /** Column name ProposedPosition */
    public static final String COLUMNNAME_ProposedPosition = "ProposedPosition";

	/** Set ProposedPosition	  */
	public void setProposedPosition (String ProposedPosition);

	/** Get ProposedPosition	  */
	public String getProposedPosition();

    /** Column name Recommender1Approved */
    public static final String COLUMNNAME_Recommender1Approved = "Recommender1Approved";

	/** Set Recommender1 Approved	  */
	public void setRecommender1Approved (boolean Recommender1Approved);

	/** Get Recommender1 Approved	  */
	public boolean isRecommender1Approved();

    /** Column name Recommender1_Date */
    public static final String COLUMNNAME_Recommender1_Date = "Recommender1_Date";

	/** Set Recommender1_Date	  */
	public void setRecommender1_Date (Timestamp Recommender1_Date);

	/** Get Recommender1_Date	  */
	public Timestamp getRecommender1_Date();

    /** Column name Recommender1_ID */
    public static final String COLUMNNAME_Recommender1_ID = "Recommender1_ID";

	/** Set Recommender1_ID	  */
	public void setRecommender1_ID (int Recommender1_ID);

	/** Get Recommender1_ID	  */
	public int getRecommender1_ID();

    /** Column name Recommender1_Signature_ID */
    public static final String COLUMNNAME_Recommender1_Signature_ID = "Recommender1_Signature_ID";

	/** Set Recommender1_Signature	  */
	public void setRecommender1_Signature_ID (int Recommender1_Signature_ID);

	/** Get Recommender1_Signature	  */
	public int getRecommender1_Signature_ID();

    /** Column name Recommender2Approved */
    public static final String COLUMNNAME_Recommender2Approved = "Recommender2Approved";

	/** Set Recommender2 Approved	  */
	public void setRecommender2Approved (boolean Recommender2Approved);

	/** Get Recommender2 Approved	  */
	public boolean isRecommender2Approved();

    /** Column name Recommender2_Date */
    public static final String COLUMNNAME_Recommender2_Date = "Recommender2_Date";

	/** Set Recommender2_Date	  */
	public void setRecommender2_Date (Timestamp Recommender2_Date);

	/** Get Recommender2_Date	  */
	public Timestamp getRecommender2_Date();

    /** Column name Recommender2_ID */
    public static final String COLUMNNAME_Recommender2_ID = "Recommender2_ID";

	/** Set Recommender2_ID	  */
	public void setRecommender2_ID (int Recommender2_ID);

	/** Get Recommender2_ID	  */
	public int getRecommender2_ID();

    /** Column name Recommender2_Signature_ID */
    public static final String COLUMNNAME_Recommender2_Signature_ID = "Recommender2_Signature_ID";

	/** Set Recommender2_Signature	  */
	public void setRecommender2_Signature_ID (int Recommender2_Signature_ID);

	/** Get Recommender2_Signature	  */
	public int getRecommender2_Signature_ID();

    /** Column name Recommender3Approved */
    public static final String COLUMNNAME_Recommender3Approved = "Recommender3Approved";

	/** Set Recommender3 Approved	  */
	public void setRecommender3Approved (boolean Recommender3Approved);

	/** Get Recommender3 Approved	  */
	public boolean isRecommender3Approved();

    /** Column name Recommender3_Date */
    public static final String COLUMNNAME_Recommender3_Date = "Recommender3_Date";

	/** Set Recommender3_Date	  */
	public void setRecommender3_Date (Timestamp Recommender3_Date);

	/** Get Recommender3_Date	  */
	public Timestamp getRecommender3_Date();

    /** Column name Recommender3_ID */
    public static final String COLUMNNAME_Recommender3_ID = "Recommender3_ID";

	/** Set Recommender3_ID	  */
	public void setRecommender3_ID (int Recommender3_ID);

	/** Get Recommender3_ID	  */
	public int getRecommender3_ID();

    /** Column name Recommender3_Signature_ID */
    public static final String COLUMNNAME_Recommender3_Signature_ID = "Recommender3_Signature_ID";

	/** Set Recommender3_Signature	  */
	public void setRecommender3_Signature_ID (int Recommender3_Signature_ID);

	/** Get Recommender3_Signature	  */
	public int getRecommender3_Signature_ID();

    /** Column name Recommender4Approved */
    public static final String COLUMNNAME_Recommender4Approved = "Recommender4Approved";

	/** Set Recommender4 Approved	  */
	public void setRecommender4Approved (boolean Recommender4Approved);

	/** Get Recommender4 Approved	  */
	public boolean isRecommender4Approved();

    /** Column name Recommender4_Date */
    public static final String COLUMNNAME_Recommender4_Date = "Recommender4_Date";

	/** Set Recommender4_Date	  */
	public void setRecommender4_Date (Timestamp Recommender4_Date);

	/** Get Recommender4_Date	  */
	public Timestamp getRecommender4_Date();

    /** Column name Recommender4_ID */
    public static final String COLUMNNAME_Recommender4_ID = "Recommender4_ID";

	/** Set Recommender4_ID	  */
	public void setRecommender4_ID (int Recommender4_ID);

	/** Get Recommender4_ID	  */
	public int getRecommender4_ID();

    /** Column name Recommender4_Signature_ID */
    public static final String COLUMNNAME_Recommender4_Signature_ID = "Recommender4_Signature_ID";

	/** Set Recommender4_Signature	  */
	public void setRecommender4_Signature_ID (int Recommender4_Signature_ID);

	/** Get Recommender4_Signature	  */
	public int getRecommender4_Signature_ID();

    /** Column name RemarksForPositionChange */
    public static final String COLUMNNAME_RemarksForPositionChange = "RemarksForPositionChange";

	/** Set Remarks For Position Change	  */
	public void setRemarksForPositionChange (String RemarksForPositionChange);

	/** Get Remarks For Position Change	  */
	public String getRemarksForPositionChange();

    /** Column name ReplacedEmployeeDesignation */
    public static final String COLUMNNAME_ReplacedEmployeeDesignation = "ReplacedEmployeeDesignation";

	/** Set Replaced Employee Designation	  */
	public void setReplacedEmployeeDesignation (String ReplacedEmployeeDesignation);

	/** Get Replaced Employee Designation	  */
	public String getReplacedEmployeeDesignation();

    /** Column name ReplacedEmployeeID */
    public static final String COLUMNNAME_ReplacedEmployeeID = "ReplacedEmployeeID";

	/** Set Replaced Employee ID	  */
	public void setReplacedEmployeeID (String ReplacedEmployeeID);

	/** Get Replaced Employee ID	  */
	public String getReplacedEmployeeID();

    /** Column name RequestBy */
    public static final String COLUMNNAME_RequestBy = "RequestBy";

	/** Set RequestBy	  */
	public void setRequestBy (String RequestBy);

	/** Get RequestBy	  */
	public String getRequestBy();

    /** Column name RequisitionApprovedDate */
    public static final String COLUMNNAME_RequisitionApprovedDate = "RequisitionApprovedDate";

	/** Set Requisition Approved Date	  */
	public void setRequisitionApprovedDate (Timestamp RequisitionApprovedDate);

	/** Get Requisition Approved Date	  */
	public Timestamp getRequisitionApprovedDate();

    /** Column name RequisitionReferenceNo */
    public static final String COLUMNNAME_RequisitionReferenceNo = "RequisitionReferenceNo";

	/** Set Requisition Reference No.	  */
	public void setRequisitionReferenceNo (String RequisitionReferenceNo);

	/** Get Requisition Reference No.	  */
	public String getRequisitionReferenceNo();

    /** Column name SBU */
    public static final String COLUMNNAME_SBU = "SBU";

	/** Set SBU	  */
	public void setSBU (String SBU);

	/** Get SBU	  */
	public String getSBU();

    /** Column name SecondInterviewDate */
    public static final String COLUMNNAME_SecondInterviewDate = "SecondInterviewDate";

	/** Set Second Interview Date	  */
	public void setSecondInterviewDate (Timestamp SecondInterviewDate);

	/** Get Second Interview Date	  */
	public Timestamp getSecondInterviewDate();

    /** Column name SendToRecommender */
    public static final String COLUMNNAME_SendToRecommender = "SendToRecommender";

	/** Set SendToRecommender	  */
	public void setSendToRecommender (String SendToRecommender);

	/** Get SendToRecommender	  */
	public String getSendToRecommender();

    /** Column name Skills */
    public static final String COLUMNNAME_Skills = "Skills";

	/** Set Skills	  */
	public void setSkills (String Skills);

	/** Get Skills	  */
	public String getSkills();

    /** Column name SourceCandidatePool */
    public static final String COLUMNNAME_SourceCandidatePool = "SourceCandidatePool";

	/** Set Source of Candidate Pool	  */
	public void setSourceCandidatePool (String SourceCandidatePool);

	/** Get Source of Candidate Pool	  */
	public String getSourceCandidatePool();

    /** Column name Subject */
    public static final String COLUMNNAME_Subject = "Subject";

	/** Set Subject.
	  * Email Message Subject
	  */
	public void setSubject (String Subject);

	/** Get Subject.
	  * Email Message Subject
	  */
	public String getSubject();

    /** Column name T_HR_RecruitmentRequisition_ID */
    public static final String COLUMNNAME_T_HR_RecruitmentRequisition_ID = "T_HR_RecruitmentRequisition_ID";

	/** Set Recruitment Requisition	  */
	public void setT_HR_RecruitmentRequisition_ID (int T_HR_RecruitmentRequisition_ID);

	/** Get Recruitment Requisition	  */
	public int getT_HR_RecruitmentRequisition_ID();

    /** Column name T_HR_RecruitmentRequisition_UU */
    public static final String COLUMNNAME_T_HR_RecruitmentRequisition_UU = "T_HR_RecruitmentRequisition_UU";

	/** Set T_HR_RecruitmentRequisition_UU	  */
	public void setT_HR_RecruitmentRequisition_UU (String T_HR_RecruitmentRequisition_UU);

	/** Get T_HR_RecruitmentRequisition_UU	  */
	public String getT_HR_RecruitmentRequisition_UU();

    /** Column name TotalCostJobAdvertisement */
    public static final String COLUMNNAME_TotalCostJobAdvertisement = "TotalCostJobAdvertisement";

	/** Set Total Cost of Job Advertisement	  */
	public void setTotalCostJobAdvertisement (BigDecimal TotalCostJobAdvertisement);

	/** Get Total Cost of Job Advertisement	  */
	public BigDecimal getTotalCostJobAdvertisement();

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

    /** Column name VacancyNo */
    public static final String COLUMNNAME_VacancyNo = "VacancyNo";

	/** Set VacancyNo	  */
	public void setVacancyNo (int VacancyNo);

	/** Get VacancyNo	  */
	public int getVacancyNo();

    /** Column name VacantNo */
    public static final String COLUMNNAME_VacantNo = "VacantNo";

	/** Set No. Of Vacant Position	  */
	public void setVacantNo (int VacantNo);

	/** Get No. Of Vacant Position	  */
	public int getVacantNo();
	
	/*
	 * @23Nov2023@ recommender 5 to 8
	 */
    /** Column name Recommender5Approved */
    public static final String COLUMNNAME_Recommender5Approved = "Recommender5Approved";

	/** Set Recommender5 Approved	  */
	public void setRecommender5Approved (boolean Recommender5Approved);

	/** Get Recommender5 Approved	  */
	public boolean isRecommender5Approved();

    /** Column name Recommender5_Date */
    public static final String COLUMNNAME_Recommender5_Date = "Recommender5_Date";

	/** Set Recommender5_Date	  */
	public void setRecommender5_Date (Timestamp Recommender5_Date);

	/** Get Recommender5_Date	  */
	public Timestamp getRecommender5_Date();

    /** Column name Recommender5_ID */
    public static final String COLUMNNAME_Recommender5_ID = "Recommender5_ID";

	/** Set Recommender5_ID	  */
	public void setRecommender5_ID (int Recommender5_ID);
	

    /** Column name Recommender6Approved */
    public static final String COLUMNNAME_Recommender6Approved = "Recommender6Approved";

	/** Set Recommender6 Approved	  */
	public void setRecommender6Approved (boolean Recommender6Approved);

	/** Get Recommender6 Approved	  */
	public boolean isRecommender6Approved();

    /** Column name Recommender6_Date */
    public static final String COLUMNNAME_Recommender6_Date = "Recommender6_Date";

	/** Set Recommender6_Date	  */
	public void setRecommender6_Date (Timestamp Recommender6_Date);

	/** Get Recommender6_Date	  */
	public Timestamp getRecommender6_Date();

    /** Column name Recommender6_ID */
    public static final String COLUMNNAME_Recommender6_ID = "Recommender6_ID";

	/** Set Recommender6_ID	  */
	public void setRecommender6_ID (int Recommender6_ID);

    /** Column name Recommender7Approved */
    public static final String COLUMNNAME_Recommender7Approved = "Recommender7Approved";

	/** Set Recommender7 Approved	  */
	public void setRecommender7Approved (boolean Recommender7Approved);

	/** Get Recommender7 Approved	  */
	public boolean isRecommender7Approved();

    /** Column name Recommender7_Date */
    public static final String COLUMNNAME_Recommender7_Date = "Recommender7_Date";

	/** Set Recommender7_Date	  */
	public void setRecommender7_Date (Timestamp Recommender7_Date);

	/** Get Recommender7_Date	  */
	public Timestamp getRecommender7_Date();

    /** Column name Recommender7_ID */
    public static final String COLUMNNAME_Recommender7_ID = "Recommender7_ID";

	/** Set Recommender7_ID	  */
	public void setRecommender7_ID (int Recommender7_ID);


    /** Column name Recommender8Approved */
    public static final String COLUMNNAME_Recommender8Approved = "Recommender8Approved";

	/** Set Recommender8 Approved	  */
	public void setRecommender8Approved (boolean Recommender8Approved);

	/** Get Recommender8 Approved	  */
	public boolean isRecommender8Approved();

    /** Column name Recommender8_Date */
    public static final String COLUMNNAME_Recommender8_Date = "Recommender8_Date";

	/** Set Recommender8_Date	  */
	public void setRecommender8_Date (Timestamp Recommender8_Date);

	/** Get Recommender8_Date	  */
	public Timestamp getRecommender8_Date();

    /** Column name Recommender8_ID */
    public static final String COLUMNNAME_Recommender8_ID = "Recommender8_ID";

	/** Set Recommender8_ID	  */
	public void setRecommender8_ID (int Recommender8_ID);


    /** Column name Recommender1_Msg */
    public static final String COLUMNNAME_Recommender1_Msg = "Recommender1_Msg";

	/** Set Recommender1_Msg.
	  * Optional short Recommender1_Msg of the record
	  */
	public void setRecommender1_Msg (String Recommender1_Msg);

	/** Get Recommender1_Msg.
	  * Optional short Recommender1_Msg of the record
	  */
	public String getRecommender1_Msg();
	

    /** Column name Recommender2_Msg */
    public static final String COLUMNNAME_Recommender2_Msg = "Recommender2_Msg";

	/** Set Recommender2_Msg.
	  * Optional short Recommender2_Msg of the record
	  */
	public void setRecommender2_Msg (String Recommender2_Msg);

	/** Get Recommender2_Msg.
	  * Optional short Recommender2_Msg of the record
	  */
	public String getRecommender2_Msg();
	

    /** Column name Recommender3_Msg */
    public static final String COLUMNNAME_Recommender3_Msg = "Recommender3_Msg";

	/** Set Recommender3_Msg.
	  * Optional short Recommender3_Msg of the record
	  */
	public void setRecommender3_Msg (String Recommender3_Msg);

	/** Get Recommender3_Msg.
	  * Optional short Recommender3_Msg of the record
	  */
	public String getRecommender3_Msg();
	

    /** Column name Recommender4_Msg */
    public static final String COLUMNNAME_Recommender4_Msg = "Recommender4_Msg";

	/** Set Recommender4_Msg.
	  * Optional short Recommender4_Msg of the record
	  */
	public void setRecommender4_Msg (String Recommender4_Msg);

	/** Get Recommender4_Msg.
	  * Optional short Recommender4_Msg of the record
	  */
	public String getRecommender4_Msg();
	

    /** Column name Recommender5_Msg */
    public static final String COLUMNNAME_Recommender5_Msg = "Recommender5_Msg";

	/** Set Recommender5_Msg.
	  * Optional short Recommender5_Msg of the record
	  */
	public void setRecommender5_Msg (String Recommender5_Msg);

	/** Get Recommender5_Msg.
	  * Optional short Recommender5_Msg of the record
	  */
	public String getRecommender5_Msg();
	

    /** Column name Recommender6_Msg */
    public static final String COLUMNNAME_Recommender6_Msg = "Recommender6_Msg";

	/** Set Recommender6_Msg.
	  * Optional short Recommender6_Msg of the record
	  */
	public void setRecommender6_Msg (String Recommender6_Msg);

	/** Get Recommender6_Msg.
	  * Optional short Recommender6_Msg of the record
	  */
	public String getRecommender6_Msg();
		

    /** Column name Recommender7_Msg */
    public static final String COLUMNNAME_Recommender7_Msg = "Recommender7_Msg";

	/** Set Recommender7_Msg.
	  * Optional short Recommender7_Msg of the record
	  */
	public void setRecommender7_Msg (String Recommender7_Msg);

	/** Get Recommender7_Msg.
	  * Optional short Recommender7_Msg of the record
	  */
	public String getRecommender7_Msg();
		

    /** Column name Recommender8_Msg */
    public static final String COLUMNNAME_Recommender8_Msg = "Recommender8_Msg";

	/** Set Recommender8_Msg.
	  * Optional short Recommender8_Msg of the record
	  */
	public void setRecommender8_Msg (String Recommender8_Msg);

	/** Get Recommender8_Msg.
	  * Optional short Recommender8_Msg of the record
	  */
	public String getRecommender8_Msg();
	

    /** Column name HR_Approver1_Msg */
    public static final String COLUMNNAME_HR_Approver1_Msg = "HR_Approver1_Msg";

	/** Set HR_Approver1_Msg.
	  * Optional short HR_Approver1_Msg of the record
	  */
	public void setHR_Approver1_Msg (String HR_Approver1_Msg);

	/** Get HR_Approver1_Msg.
	  * Optional short HR_Approver1_Msg of the record
	  */
	public String getHR_Approver1_Msg();
	

    /** Column name HR_Approver2_Msg */
    public static final String COLUMNNAME_HR_Approver2_Msg = "HR_Approver2_Msg";

	/** Set HR_Approver2_Msg.
	  * Optional short HR_Approver2_Msg of the record
	  */
	public void setHR_Approver2_Msg (String HR_Approver2_Msg);

	/** Get HR_Approver2_Msg.
	  * Optional short HR_Approver2_Msg of the record
	  */
	public String getHR_Approver2_Msg();
	

    /** Column name GM_Msg */
    public static final String COLUMNNAME_GM_Msg = "GM_Msg";

	/** Set GM_Msg.
	  * Optional short GM_Msg of the record
	  */
	public void setGM_Msg (String GM_Msg);

	/** Get GM_Msg.
	  * Optional short GM_Msg of the record
	  */
	public String getGM_Msg();
		

    /** Column name PresentRequirementPositionHR */
    public static final String COLUMNNAME_PresentRequirementPositionHR = "PresentRequirementPositionHR";

	/** Set Number of Present Requirement (HR)	  */
	public void setPresentRequirementPositionHR (int PresentRequirementPositionHR);

	/** Get Number of Present Requirement (HR)	  */
	public int getPresentRequirementPositionHR();

    /** Column name VacantNoHR */
    public static final String COLUMNNAME_VacantNoHR = "VacantNoHR";

	/** Set No. Of Vacant Position (HR)	  */
	public void setVacantNoHR (int VacantNoHR);

	/** Get No. Of Vacant Position (HR)	  */
	public int getVacantNoHR();
	
    /** Column name ExistingEmployeeNoByHR */
    public static final String COLUMNNAME_ExistingEmployeeNoByHR = "ExistingEmployeeNoByHR";

	/** Set Existing employee in the same position (HR)	  */
	public void setExistingEmployeeNoByHR (int ExistingEmployeeNoByHR);

	/** Get Existing employee in the same position (HR)	  */
	public int getExistingEmployeeNoByHR();
	
    /** Column name NumberApprovedPositionHR */
    public static final String COLUMNNAME_NumberApprovedPositionHR = "NumberApprovedPositionHR";

	/** Set Number of Approved Position (HR)	  */
	public void setNumberApprovedPositionHR (int NumberApprovedPositionHR);

	/** Get Number of Approved Position (HR)	  */
	public int getNumberApprovedPositionHR();

	//end
		
	/*
	 * 02 nov 2024
	 */
    /** Column name SentToRecDate */
    public static final String COLUMNNAME_SentToRecDate = "SentToRecDate";

	/** Set SentToRecDate	  */
	public void setSentToRecDate (Timestamp SentToRecDate);

	/** Get SentToRecDate	  */
	public Timestamp getSentToRecDate();
	//end
	
}
