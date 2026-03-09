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
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_KPIEmployee
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_KPIEmployee 
{

    /** TableName=T_KPIEmployee */
    public static final String Table_Name = "T_KPIEmployee";

    /** AD_Table_ID=1000108 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AppraiseeTraining */
    public static final String COLUMNNAME_AppraiseeTraining = "AppraiseeTraining";

	/** Set AppraiseeTraining	  */
	public void setAppraiseeTraining (String AppraiseeTraining);

	/** Get AppraiseeTraining	  */
	public String getAppraiseeTraining();

    /** Column name AppraiserProposal */
    public static final String COLUMNNAME_AppraiserProposal = "AppraiserProposal";

	/** Set AppraiserProposal	  */
	public void setAppraiserProposal (String AppraiserProposal);

	/** Get AppraiserProposal	  */
	public String getAppraiserProposal();

    /** Column name ApraiserComments */
    public static final String COLUMNNAME_ApraiserComments = "ApraiserComments";

	/** Set ApraiserComments	  */
	public void setApraiserComments (String ApraiserComments);

	/** Get ApraiserComments	  */
	public String getApraiserComments();

    /** Column name DateFrom */
    public static final String COLUMNNAME_DateFrom = "DateFrom";

	/** Set Date From.
	  * Starting date for a range
	  */
	public void setDateFrom (Timestamp DateFrom);

	/** Get Date From.
	  * Starting date for a range
	  */
	public Timestamp getDateFrom();

    /** Column name DateTo */
    public static final String COLUMNNAME_DateTo = "DateTo";

	/** Set Date To.
	  * End date of a date range
	  */
	public void setDateTo (Timestamp DateTo);

	/** Get Date To.
	  * End date of a date range
	  */
	public Timestamp getDateTo();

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

    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

    /** Column name HR_Department_ID */
    public static final String COLUMNNAME_HR_Department_ID = "HR_Department_ID";

	/** Set Payroll Department	  */
	public void setHR_Department_ID (int HR_Department_ID);

	/** Get Payroll Department	  */
	public int getHR_Department_ID();

	public org.eevolution.model.I_HR_Department getHR_Department() throws Exception;

    /** Column name HR_EmployeeApraiser_ID */
    public static final String COLUMNNAME_HR_EmployeeApraiser_ID = "HR_EmployeeApraiser_ID";

	/** Set HR_EmployeeApraiser_ID	  */
	public void setHR_EmployeeApraiser_ID (int HR_EmployeeApraiser_ID);

	/** Get HR_EmployeeApraiser_ID	  */
	public int getHR_EmployeeApraiser_ID();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception;

    /** Column name HR_EmployeeReviewer_ID */
    public static final String COLUMNNAME_HR_EmployeeReviewer_ID = "HR_EmployeeReviewer_ID";

	/** Set HR_EmployeeReviewer_ID	  */
	public void setHR_EmployeeReviewer_ID (int HR_EmployeeReviewer_ID);

	/** Get HR_EmployeeReviewer_ID	  */
	public int getHR_EmployeeReviewer_ID();

    /** Column name HR_Job_ID */
    public static final String COLUMNNAME_HR_Job_ID = "HR_Job_ID";

	/** Set Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID);

	/** Get Payroll Job	  */
	public int getHR_Job_ID();

	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception;

    /** Column name IncrementAmount */
    public static final String COLUMNNAME_IncrementAmount = "IncrementAmount";

	/** Set Increment Amount	  */
	public void setIncrementAmount (BigDecimal IncrementAmount);

	/** Get Increment Amount	  */
	public BigDecimal getIncrementAmount();

    /** Column name IsAgree */
    public static final String COLUMNNAME_IsAgree = "IsAgree";

	/** Set IsAgree	  */
	public void setIsAgree (String IsAgree);

	/** Get IsAgree	  */
	public String getIsAgree();

    /** Column name IsAgree_1 */
    public static final String COLUMNNAME_IsAgree_1 = "IsAgree_1";

	/** Set IsAgree_1	  */
	public void setIsAgree_1 (String IsAgree_1);

	/** Get IsAgree_1	  */
	public String getIsAgree_1();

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

    /** Column name Position */
    public static final String COLUMNNAME_Position = "Position";

	/** Set Position	  */
	public void setPosition (String Position);

	/** Get Position	  */
	public String getPosition();

    /** Column name proposedDesig_ID */
    public static final String COLUMNNAME_proposedDesig_ID = "proposedDesig_ID";

	/** Set proposedDesig_ID	  */
	public void setproposedDesig_ID (int proposedDesig_ID);

	/** Get proposedDesig_ID	  */
	public int getproposedDesig_ID();

    /** Column name Score */
    public static final String COLUMNNAME_Score = "Score";

	/** Set Score	  */
	public void setScore (BigDecimal Score);

	/** Get Score	  */
	public BigDecimal getScore();

    /** Column name Score_1 */
    public static final String COLUMNNAME_Score_1 = "Score_1";

	/** Set Score_1	  */
	public void setScore_1 (BigDecimal Score_1);

	/** Get Score_1	  */
	public BigDecimal getScore_1();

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

    /** Column name StartPoint */
    public static final String COLUMNNAME_StartPoint = "StartPoint";

	/** Set Start Point.
	  * Start point of the gradient colors
	  */
	public void setStartPoint (String StartPoint);

	/** Get Start Point.
	  * Start point of the gradient colors
	  */
	public String getStartPoint();

    /** Column name supervisorcomments */
    public static final String COLUMNNAME_supervisorcomments = "supervisorcomments";

	/** Set supervisorcomments	  */
	public void setsupervisorcomments (String supervisorcomments);

	/** Get supervisorcomments	  */
	public String getsupervisorcomments();

    /** Column name T_KPIEmployee_ID */
    public static final String COLUMNNAME_T_KPIEmployee_ID = "T_KPIEmployee_ID";

	/** Set T_KPIEmployee	  */
	public void setT_KPIEmployee_ID (int T_KPIEmployee_ID);

	/** Get T_KPIEmployee	  */
	public int getT_KPIEmployee_ID();

    /** Column name TotalWeight */
    public static final String COLUMNNAME_TotalWeight = "TotalWeight";

	/** Set TotalWeight	  */
	public void setTotalWeight (BigDecimal TotalWeight);

	/** Get TotalWeight	  */
	public BigDecimal getTotalWeight();

    /** Column name TrainingNo1 */
    public static final String COLUMNNAME_TrainingNo1 = "TrainingNo1";

	/** Set Training 1	  */
	public void setTrainingNo1 (String TrainingNo1);

	/** Get Training 1	  */
	public String getTrainingNo1();

    /** Column name TrainingNo2 */
    public static final String COLUMNNAME_TrainingNo2 = "TrainingNo2";

	/** Set Training 2	  */
	public void setTrainingNo2 (String TrainingNo2);

	/** Get Training 2	  */
	public String getTrainingNo2();

    /** Column name TrainingNo3 */
    public static final String COLUMNNAME_TrainingNo3 = "TrainingNo3";

	/** Set Training 3	  */
	public void setTrainingNo3 (String TrainingNo3);

	/** Get Training 3	  */
	public String getTrainingNo3();

    /** Column name TrainingNo4 */
    public static final String COLUMNNAME_TrainingNo4 = "TrainingNo4";

	/** Set Training 4	  */
	public void setTrainingNo4 (String TrainingNo4);

	/** Get Training 4	  */
	public String getTrainingNo4();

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
	
	//==============by ayesha @26apr22
	   /** Column name AppraiseeComment */
    public static final String COLUMNNAME_AppraiseeComment = "AppraiseeComment";

	/** Set Appraisee's Comment 	  */
	public void setAppraiseeComment (String AppraiseeComment);

	/** Get Appraisee's Comment 	  */
	public String getAppraiseeComment();
	

    /** Column name AppraiserComment */
    public static final String COLUMNNAME_AppraiserComment = "AppraiserComment";

	/** Set Appraiser's Comment	  */
	public void setAppraiserComment (String AppraiserComment);

	/** Get Appraiser's Comment	  */
	public String getAppraiserComment();

	//@27mar2023

    /** Column name Score_2 */
    public static final String COLUMNNAME_Score_2 = "Score_2";

	/** Set Score_2	  */
	public void setScore_2 (BigDecimal Score_2);

	/** Get Score_2	  */
	public BigDecimal getScore_2();


    /** Column name ReviewerScore */
    public static final String COLUMNNAME_ReviewerScore = "ReviewerScore";

	/** Set ReviewerScore	  */
	public void setReviewerScore (BigDecimal ReviewerScore);

	/** Get ReviewerScore	  */
	public BigDecimal getReviewerScore();
	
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
	//end
	

    /** Column name TotalSelfBScore */
    public static final String COLUMNNAME_TotalSelfBScore = "TotalSelfBScore";

	/** Set TotalSelfBScore	  */
	public void setTotalSelfBScore (BigDecimal TotalSelfBScore);

	/** Get TotalSelfBScore	  */
	public BigDecimal getTotalSelfBScore();


	
}

