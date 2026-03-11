/**********************************************************************
 * This file is part of Adempiere ERP Bazaar                          *
 * http://www.adempiere.org                                           *
 *                                                                    *
 * Copyright (C) Trifon Trifonov.                                     *
 * Copyright (C) Contributors                                         *
 *                                                                    *
 * This program is free software;
 you can redistribute it and/or      *
 * modify it under the terms of the GNU General Public License        *
 * as published by the Free Software Foundation;
 either version 2     *
 * of the License, or (at your option) any later version.             *
 *                                                                    *
 * This program is distributed in the hope that it will be useful,    *
 * but WITHOUT ANY WARRANTY;
 without even the implied warranty of     *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the       *
 * GNU General Public License for more details.                       *
 *                                                                    *
 * You should have received a copy of the GNU General Public License  *
 * along with this program;
 if not, write to the Free Software        *
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston,         *
 * MA 02110-1301, USA.                                                *
 *                                                                    *
 * Contributors:                                                      *
 * - Trifon Trifonov (trifonnt@users.sourceforge.net)                 *
 *                                                                    *
 * Sponsors:                                                          *
 * - Company (http://www.site.com)                                    *
 **********************************************************************/
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for HR_PerformanceEvaluation
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_HR_PerformanceEvaluation 
{

    /** TableName=HR_PerformanceEvaluation */
    public static final String Table_Name = "HR_PerformanceEvaluation";

    /** AD_Table_ID=1000063 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name Attendance */
    public static final String COLUMNNAME_Attendance = "Attendance";

	/** Set Attendance	  */
	public void setAttendance (String Attendance);

	/** Get Attendance	  */
	public String getAttendance();

    /** Column name AttendanceComment */
    public static final String COLUMNNAME_AttendanceComment = "AttendanceComment";

	/** Set Attendance comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setAttendanceComment (String AttendanceComment);

	/** Get Attendance comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getAttendanceComment();

    /** Column name Communication */
    public static final String COLUMNNAME_Communication = "Communication";

	/** Set Communication	  */
	public void setCommunication (String Communication);

	/** Get Communication	  */
	public String getCommunication();

    /** Column name CommunicationComment */
    public static final String COLUMNNAME_CommunicationComment = "CommunicationComment";

	/** Set Communication comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setCommunicationComment (String CommunicationComment);

	/** Get Communication comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getCommunicationComment();

    /** Column name Cooperation */
    public static final String COLUMNNAME_Cooperation = "Cooperation";

	/** Set Cooperation.
	  * Compare Operation
	  */
	public void setCooperation (String Cooperation);

	/** Get Cooperation.
	  * Compare Operation
	  */
	public String getCooperation();

    /** Column name CooperationComment */
    public static final String COLUMNNAME_CooperationComment = "CooperationComment";

	/** Set Cooperation comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setCooperationComment (String CooperationComment);

	/** Get Cooperation comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getCooperationComment();

    /** Column name Creativity */
    public static final String COLUMNNAME_Creativity = "Creativity";

	/** Set Creativity	  */
	public void setCreativity (String Creativity);

	/** Get Creativity	  */
	public String getCreativity();

    /** Column name CreativityComment */
    public static final String COLUMNNAME_CreativityComment = "CreativityComment";

	/** Set Creativity comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setCreativityComment (String CreativityComment);

	/** Get Creativity comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getCreativityComment();

    /** Column name DateResponse */
    public static final String COLUMNNAME_DateResponse = "DateResponse";

	/** Set Response Date.
	  * Date of the Response
	  */
	public void setDateResponse (Timestamp DateResponse);

	/** Get Response Date.
	  * Date of the Response
	  */
	public Timestamp getDateResponse();

    /** Column name DecisionMD */
    public static final String COLUMNNAME_DecisionMD = "DecisionMD";

	/** Set Decision of MD	  */
	public void setDecisionMD (String DecisionMD);

	/** Get Decision of MD	  */
	public String getDecisionMD();

    /** Column name HDComments */
    public static final String COLUMNNAME_HDComments = "HDComments";

	/** Set HDComments.
	  * Comments or additional information
	  */
	public void setHDComments (String HDComments);

	/** Get HDComments.
	  * Comments or additional information
	  */
	public String getHDComments();

    /** Column name HR_Achievement_ID */
    public static final String COLUMNNAME_HR_Achievement_ID = "HR_Achievement_ID";

	/** Set Achievement	  */
	public void setHR_Achievement_ID (int HR_Achievement_ID);

	/** Get Achievement	  */
	public int getHR_Achievement_ID();

    /** Column name HRDComments */
    public static final String COLUMNNAME_HRDComments = "HRDComments";

	/** Set HRDComments.
	  * Comments or additional information
	  */
	public void setHRDComments (String HRDComments);

	/** Get HRDComments.
	  * Comments or additional information
	  */
	public String getHRDComments();

    /** Column name HR_DOB */
    public static final String COLUMNNAME_HR_DOB = "HR_DOB";

	/** Set DOB	  */
	public void setHR_DOB (Timestamp HR_DOB);

	/** Get DOB	  */
	public Timestamp getHR_DOB();

    /** Column name HR_DOEv */
    public static final String COLUMNNAME_HR_DOEv = "HR_DOEv";

	/** Set DOEv	  */
	public void setHR_DOEv (Timestamp HR_DOEv);

	/** Get DOEv	  */
	public Timestamp getHR_DOEv();

    /** Column name HR_DOLP */
    public static final String COLUMNNAME_HR_DOLP = "HR_DOLP";

	/** Set DOLP	  */
	public void setHR_DOLP (Timestamp HR_DOLP);

	/** Get DOLP	  */
	public Timestamp getHR_DOLP();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception;

    /** Column name HR_JobFrom_ID */
    public static final String COLUMNNAME_HR_JobFrom_ID = "HR_JobFrom_ID";

	/** Set HR_JobFrom_ID.
	  * HR_JobFrom_ID
	  */
	public void setHR_JobFrom_ID (int HR_JobFrom_ID);

	/** Get HR_JobFrom_ID.
	  * HR_JobFrom_ID
	  */
	public int getHR_JobFrom_ID();

    /** Column name HR_Job_ID */
    public static final String COLUMNNAME_HR_Job_ID = "HR_Job_ID";

	/** Set Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID);

	/** Get Payroll Job	  */
	public int getHR_Job_ID();

	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception;

    /** Column name HR_Objectives_ID */
    public static final String COLUMNNAME_HR_Objectives_ID = "HR_Objectives_ID";

	/** Set Objectives	  */
	public void setHR_Objectives_ID (int HR_Objectives_ID);

	/** Get Objectives	  */
	public int getHR_Objectives_ID();

    /** Column name HR_PerformanceEvaluation_ID */
    public static final String COLUMNNAME_HR_PerformanceEvaluation_ID = "HR_PerformanceEvaluation_ID";

	/** Set Performance Evaluation	  */
	public void setHR_PerformanceEvaluation_ID (int HR_PerformanceEvaluation_ID);

	/** Get Performance Evaluation	  */
	public int getHR_PerformanceEvaluation_ID();

    /** Column name IncrementAmount */
    public static final String COLUMNNAME_IncrementAmount = "IncrementAmount";

	/** Set Increment Amount	  */
	public void setIncrementAmount (BigDecimal IncrementAmount);

	/** Get Increment Amount	  */
	public BigDecimal getIncrementAmount();

    /** Column name IsExceedsJob */
    public static final String COLUMNNAME_IsExceedsJob = "IsExceedsJob";

	/** Set IsExceedsJob	  */
	public void setIsExceedsJob (boolean IsExceedsJob);

	/** Get IsExceedsJob	  */
	public boolean isExceedsJob();

    /** Column name IsInadequate */
    public static final String COLUMNNAME_IsInadequate = "IsInadequate";

	/** Set IsInadequate	  */
	public void setIsInadequate (boolean IsInadequate);

	/** Get IsInadequate	  */
	public boolean isInadequate();

    /** Column name IsMeetsJob */
    public static final String COLUMNNAME_IsMeetsJob = "IsMeetsJob";

	/** Set IsMeetsJob	  */
	public void setIsMeetsJob (boolean IsMeetsJob);

	/** Get IsMeetsJob	  */
	public boolean isMeetsJob();

    /** Column name IsMeetsMostJob */
    public static final String COLUMNNAME_IsMeetsMostJob = "IsMeetsMostJob";

	/** Set IsMeetsMostJob	  */
	public void setIsMeetsMostJob (boolean IsMeetsMostJob);

	/** Get IsMeetsMostJob	  */
	public boolean isMeetsMostJob();

    /** Column name IsNeedsImp */
    public static final String COLUMNNAME_IsNeedsImp = "IsNeedsImp";

	/** Set IsNeedsImp	  */
	public void setIsNeedsImp (boolean IsNeedsImp);

	/** Get IsNeedsImp	  */
	public boolean isNeedsImp();

    /** Column name JobKnowledge */
    public static final String COLUMNNAME_JobKnowledge = "JobKnowledge";

	/** Set Job Knowledge	  */
	public void setJobKnowledge (String JobKnowledge);

	/** Get Job Knowledge	  */
	public String getJobKnowledge();

    /** Column name JobKnowledgeComment */
    public static final String COLUMNNAME_JobKnowledgeComment = "JobKnowledgeComment";

	/** Set Job Knowledge comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setJobKnowledgeComment (String JobKnowledgeComment);

	/** Get Job Knowledge comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getJobKnowledgeComment();

    /** Column name Judgment */
    public static final String COLUMNNAME_Judgment = "Judgment";

	/** Set Judgment.
	  * Judgment
	  */
	public void setJudgment (String Judgment);

	/** Get Judgment.
	  * Judgment
	  */
	public String getJudgment();

    /** Column name JudgmentComment */
    public static final String COLUMNNAME_JudgmentComment = "JudgmentComment";

	/** Set Judgment comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setJudgmentComment (String JudgmentComment);

	/** Get Judgment comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getJudgmentComment();

    /** Column name Planning */
    public static final String COLUMNNAME_Planning = "Planning";

	/** Set Planning	  */
	public void setPlanning (String Planning);

	/** Get Planning	  */
	public String getPlanning();

    /** Column name PlanningComment */
    public static final String COLUMNNAME_PlanningComment = "PlanningComment";

	/** Set Planning comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setPlanningComment (String PlanningComment);

	/** Get Planning comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getPlanningComment();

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

    /** Column name QualityComment */
    public static final String COLUMNNAME_QualityComment = "QualityComment";

	/** Set Quality comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setQualityComment (String QualityComment);

	/** Get Quality comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getQualityComment();

    /** Column name QualityRating */
    public static final String COLUMNNAME_QualityRating = "QualityRating";

	/** Set Quality Rating.
	  * Method for rating vendors
	  */
	public void setQualityRating (String QualityRating);

	/** Get Quality Rating.
	  * Method for rating vendors
	  */
	public String getQualityRating();

    /** Column name quantity */
    public static final String COLUMNNAME_quantity = "quantity";

	/** Set quantity	  */
	public void setquantity (String quantity);

	/** Get quantity	  */
	public String getquantity();

    /** Column name quantityComment */
    public static final String COLUMNNAME_quantityComment = "quantityComment";

	/** Set quantity comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setquantityComment (String quantityComment);

	/** Get quantity comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getquantityComment();

    /** Column name StartDate */
    public static final String COLUMNNAME_StartDate = "StartDate";

	/** Set Start Date.
	  * First effective day (inclusive)
	  */
	public void setStartDate (Timestamp StartDate);

	/** Get Start Date.
	  * First effective day (inclusive)
	  */
	public Timestamp getStartDate();

    /** Column name SupervisorComments */
    public static final String COLUMNNAME_SupervisorComments = "SupervisorComments";

	/** Set SupervisorComments.
	  * Comments or additional information
	  */
	public void setSupervisorComments (String SupervisorComments);

	/** Get SupervisorComments.
	  * Comments or additional information
	  */
	public String getSupervisorComments();

    /** Column name Supervisory */
    public static final String COLUMNNAME_Supervisory = "Supervisory";

	/** Set Supervisory	  */
	public void setSupervisory (String Supervisory);

	/** Get Supervisory	  */
	public String getSupervisory();

    /** Column name SupervisoryComment */
    public static final String COLUMNNAME_SupervisoryComment = "SupervisoryComment";

	/** Set Supervisory comment.
	  * Additional comments or remarks concerning the location
	  */
	public void setSupervisoryComment (String SupervisoryComment);

	/** Get Supervisory comment.
	  * Additional comments or remarks concerning the location
	  */
	public String getSupervisoryComment();

    /** Column name TotalQty */
    public static final String COLUMNNAME_TotalQty = "TotalQty";

	/** Set Total Quantity.
	  * Total Quantity
	  */
	public void setTotalQty (BigDecimal TotalQty);

	/** Get Total Quantity.
	  * Total Quantity
	  */
	public BigDecimal getTotalQty();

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
}
