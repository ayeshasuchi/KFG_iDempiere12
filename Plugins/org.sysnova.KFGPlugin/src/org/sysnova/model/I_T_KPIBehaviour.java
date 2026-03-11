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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_KPIBehaviour
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS
 */
public interface I_T_KPIBehaviour 
{

    /** TableName=T_KPIBehaviour */
    public static final String Table_Name = "T_KPIBehaviour";

    /** AD_Table_ID=1000114 */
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

    /** Column name appraiserRating1 */
    public static final String COLUMNNAME_appraiserRating1 = "appraiserRating1";

	/** Set appraiserRating1	  */
	public void setappraiserRating1 (String appraiserRating1);

	/** Get appraiserRating1	  */
	public String getappraiserRating1();

    /** Column name appraiserRating10 */
    public static final String COLUMNNAME_appraiserRating10 = "appraiserRating10";

	/** Set appraiserRating10	  */
	public void setappraiserRating10 (String appraiserRating10);

	/** Get appraiserRating10	  */
	public String getappraiserRating10();

    /** Column name appraiserRating2 */
    public static final String COLUMNNAME_appraiserRating2 = "appraiserRating2";

	/** Set appraiserRating2	  */
	public void setappraiserRating2 (String appraiserRating2);

	/** Get appraiserRating2	  */
	public String getappraiserRating2();

    /** Column name appraiserRating3 */
    public static final String COLUMNNAME_appraiserRating3 = "appraiserRating3";

	/** Set appraiserRating3	  */
	public void setappraiserRating3 (String appraiserRating3);

	/** Get appraiserRating3	  */
	public String getappraiserRating3();

    /** Column name appraiserRating4 */
    public static final String COLUMNNAME_appraiserRating4 = "appraiserRating4";

	/** Set appraiserRating4	  */
	public void setappraiserRating4 (String appraiserRating4);

	/** Get appraiserRating4	  */
	public String getappraiserRating4();

    /** Column name appraiserRating5 */
    public static final String COLUMNNAME_appraiserRating5 = "appraiserRating5";

	/** Set appraiserRating5	  */
	public void setappraiserRating5 (String appraiserRating5);

	/** Get appraiserRating5	  */
	public String getappraiserRating5();

    /** Column name appraiserRating6 */
    public static final String COLUMNNAME_appraiserRating6 = "appraiserRating6";

	/** Set appraiserRating6	  */
	public void setappraiserRating6 (String appraiserRating6);

	/** Get appraiserRating6	  */
	public String getappraiserRating6();

    /** Column name appraiserRating7 */
    public static final String COLUMNNAME_appraiserRating7 = "appraiserRating7";

	/** Set appraiserRating7	  */
	public void setappraiserRating7 (String appraiserRating7);

	/** Get appraiserRating7	  */
	public String getappraiserRating7();

    /** Column name appraiserRating8 */
    public static final String COLUMNNAME_appraiserRating8 = "appraiserRating8";

	/** Set appraiserRating8	  */
	public void setappraiserRating8 (String appraiserRating8);

	/** Get appraiserRating8	  */
	public String getappraiserRating8();

    /** Column name appraiserRating9 */
    public static final String COLUMNNAME_appraiserRating9 = "appraiserRating9";

	/** Set appraiserRating9	  */
	public void setappraiserRating9 (String appraiserRating9);

	/** Get appraiserRating9	  */
	public String getappraiserRating9();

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

    /** Column name Goal1 */
    public static final String COLUMNNAME_Goal1 = "Goal1";

	/** Set Goal1	  */
	public void setGoal1 (String Goal1);

	/** Get Goal1	  */
	public String getGoal1();

    /** Column name Goal10 */
    public static final String COLUMNNAME_Goal10 = "Goal10";

	/** Set Goal10	  */
	public void setGoal10 (String Goal10);

	/** Get Goal10	  */
	public String getGoal10();

    /** Column name Goal2 */
    public static final String COLUMNNAME_Goal2 = "Goal2";

	/** Set Goal2	  */
	public void setGoal2 (String Goal2);

	/** Get Goal2	  */
	public String getGoal2();

    /** Column name Goal3 */
    public static final String COLUMNNAME_Goal3 = "Goal3";

	/** Set Goal3	  */
	public void setGoal3 (String Goal3);

	/** Get Goal3	  */
	public String getGoal3();

    /** Column name Goal4 */
    public static final String COLUMNNAME_Goal4 = "Goal4";

	/** Set Goal4	  */
	public void setGoal4 (String Goal4);

	/** Get Goal4	  */
	public String getGoal4();

    /** Column name Goal5 */
    public static final String COLUMNNAME_Goal5 = "Goal5";

	/** Set Goal5	  */
	public void setGoal5 (String Goal5);

	/** Get Goal5	  */
	public String getGoal5();

    /** Column name Goal6 */
    public static final String COLUMNNAME_Goal6 = "Goal6";

	/** Set Goal6	  */
	public void setGoal6 (String Goal6);

	/** Get Goal6	  */
	public String getGoal6();

    /** Column name Goal7 */
    public static final String COLUMNNAME_Goal7 = "Goal7";

	/** Set Goal7	  */
	public void setGoal7 (String Goal7);

	/** Get Goal7	  */
	public String getGoal7();

    /** Column name Goal8 */
    public static final String COLUMNNAME_Goal8 = "Goal8";

	/** Set Goal8	  */
	public void setGoal8 (String Goal8);

	/** Get Goal8	  */
	public String getGoal8();

    /** Column name Goal9 */
    public static final String COLUMNNAME_Goal9 = "Goal9";

	/** Set Goal9	  */
	public void setGoal9 (String Goal9);

	/** Get Goal9	  */
	public String getGoal9();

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

    /** Column name kpiAppraiseeComment1 */
    public static final String COLUMNNAME_kpiAppraiseeComment1 = "kpiAppraiseeComment1";

	/** Set kpiAppraiseeComment1	  */
	public void setkpiAppraiseeComment1 (String kpiAppraiseeComment1);

	/** Get kpiAppraiseeComment1	  */
	public String getkpiAppraiseeComment1();

    /** Column name kpiAppraiseeComment10 */
    public static final String COLUMNNAME_kpiAppraiseeComment10 = "kpiAppraiseeComment10";

	/** Set kpiAppraiseeComment10	  */
	public void setkpiAppraiseeComment10 (String kpiAppraiseeComment10);

	/** Get kpiAppraiseeComment10	  */
	public String getkpiAppraiseeComment10();

    /** Column name kpiAppraiseeComment2 */
    public static final String COLUMNNAME_kpiAppraiseeComment2 = "kpiAppraiseeComment2";

	/** Set kpiAppraiseeComment2	  */
	public void setkpiAppraiseeComment2 (String kpiAppraiseeComment2);

	/** Get kpiAppraiseeComment2	  */
	public String getkpiAppraiseeComment2();

    /** Column name kpiAppraiseeComment3 */
    public static final String COLUMNNAME_kpiAppraiseeComment3 = "kpiAppraiseeComment3";

	/** Set kpiAppraiseeComment3	  */
	public void setkpiAppraiseeComment3 (String kpiAppraiseeComment3);

	/** Get kpiAppraiseeComment3	  */
	public String getkpiAppraiseeComment3();

    /** Column name kpiAppraiseeComment4 */
    public static final String COLUMNNAME_kpiAppraiseeComment4 = "kpiAppraiseeComment4";

	/** Set kpiAppraiseeComment4	  */
	public void setkpiAppraiseeComment4 (String kpiAppraiseeComment4);

	/** Get kpiAppraiseeComment4	  */
	public String getkpiAppraiseeComment4();

    /** Column name kpiAppraiseeComment5 */
    public static final String COLUMNNAME_kpiAppraiseeComment5 = "kpiAppraiseeComment5";

	/** Set kpiAppraiseeComment5	  */
	public void setkpiAppraiseeComment5 (String kpiAppraiseeComment5);

	/** Get kpiAppraiseeComment5	  */
	public String getkpiAppraiseeComment5();

    /** Column name kpiAppraiseeComment6 */
    public static final String COLUMNNAME_kpiAppraiseeComment6 = "kpiAppraiseeComment6";

	/** Set kpiAppraiseeComment6	  */
	public void setkpiAppraiseeComment6 (String kpiAppraiseeComment6);

	/** Get kpiAppraiseeComment6	  */
	public String getkpiAppraiseeComment6();

    /** Column name kpiAppraiseeComment7 */
    public static final String COLUMNNAME_kpiAppraiseeComment7 = "kpiAppraiseeComment7";

	/** Set kpiAppraiseeComment7	  */
	public void setkpiAppraiseeComment7 (String kpiAppraiseeComment7);

	/** Get kpiAppraiseeComment7	  */
	public String getkpiAppraiseeComment7();

    /** Column name kpiAppraiseeComment8 */
    public static final String COLUMNNAME_kpiAppraiseeComment8 = "kpiAppraiseeComment8";

	/** Set kpiAppraiseeComment8	  */
	public void setkpiAppraiseeComment8 (String kpiAppraiseeComment8);

	/** Get kpiAppraiseeComment8	  */
	public String getkpiAppraiseeComment8();

    /** Column name kpiAppraiseeComment9 */
    public static final String COLUMNNAME_kpiAppraiseeComment9 = "kpiAppraiseeComment9";

	/** Set kpiAppraiseeComment9	  */
	public void setkpiAppraiseeComment9 (String kpiAppraiseeComment9);

	/** Get kpiAppraiseeComment9	  */
	public String getkpiAppraiseeComment9();

    /** Column name kpiFinalScore */
    public static final String COLUMNNAME_kpiFinalScore = "kpiFinalScore";

	/** Set kpiFinalScore	  */
	public void setkpiFinalScore (BigDecimal kpiFinalScore);

	/** Get kpiFinalScore	  */
	public BigDecimal getkpiFinalScore();

    /** Column name kpiScore1 */
    public static final String COLUMNNAME_kpiScore1 = "kpiScore1";

	/** Set kpiScore1	  */
	public void setkpiScore1 (BigDecimal kpiScore1);

	/** Get kpiScore1	  */
	public BigDecimal getkpiScore1();

    /** Column name kpiScore10 */
    public static final String COLUMNNAME_kpiScore10 = "kpiScore10";

	/** Set kpiScore10	  */
	public void setkpiScore10 (BigDecimal kpiScore10);

	/** Get kpiScore10	  */
	public BigDecimal getkpiScore10();

    /** Column name kpiScore2 */
    public static final String COLUMNNAME_kpiScore2 = "kpiScore2";

	/** Set kpiScore2	  */
	public void setkpiScore2 (BigDecimal kpiScore2);

	/** Get kpiScore2	  */
	public BigDecimal getkpiScore2();

    /** Column name kpiScore3 */
    public static final String COLUMNNAME_kpiScore3 = "kpiScore3";

	/** Set kpiScore3	  */
	public void setkpiScore3 (BigDecimal kpiScore3);

	/** Get kpiScore3	  */
	public BigDecimal getkpiScore3();

    /** Column name kpiScore4 */
    public static final String COLUMNNAME_kpiScore4 = "kpiScore4";

	/** Set kpiScore4	  */
	public void setkpiScore4 (BigDecimal kpiScore4);

	/** Get kpiScore4	  */
	public BigDecimal getkpiScore4();

    /** Column name kpiScore5 */
    public static final String COLUMNNAME_kpiScore5 = "kpiScore5";

	/** Set kpiScore5	  */
	public void setkpiScore5 (BigDecimal kpiScore5);

	/** Get kpiScore5	  */
	public BigDecimal getkpiScore5();

    /** Column name kpiScore6 */
    public static final String COLUMNNAME_kpiScore6 = "kpiScore6";

	/** Set kpiScore6	  */
	public void setkpiScore6 (BigDecimal kpiScore6);

	/** Get kpiScore6	  */
	public BigDecimal getkpiScore6();

    /** Column name kpiScore7 */
    public static final String COLUMNNAME_kpiScore7 = "kpiScore7";

	/** Set kpiScore7	  */
	public void setkpiScore7 (BigDecimal kpiScore7);

	/** Get kpiScore7	  */
	public BigDecimal getkpiScore7();

    /** Column name kpiScore8 */
    public static final String COLUMNNAME_kpiScore8 = "kpiScore8";

	/** Set kpiScore8	  */
	public void setkpiScore8 (BigDecimal kpiScore8);

	/** Get kpiScore8	  */
	public BigDecimal getkpiScore8();

    /** Column name kpiScore9 */
    public static final String COLUMNNAME_kpiScore9 = "kpiScore9";

	/** Set kpiScore9	  */
	public void setkpiScore9 (BigDecimal kpiScore9);

	/** Get kpiScore9	  */
	public BigDecimal getkpiScore9();

    /** Column name kpiSelfComment1 */
    public static final String COLUMNNAME_kpiSelfComment1 = "kpiSelfComment1";

	/** Set kpiSelfComment1	  */
	public void setkpiSelfComment1 (String kpiSelfComment1);

	/** Get kpiSelfComment1	  */
	public String getkpiSelfComment1();

    /** Column name kpiSelfComment10 */
    public static final String COLUMNNAME_kpiSelfComment10 = "kpiSelfComment10";

	/** Set kpiSelfComment10	  */
	public void setkpiSelfComment10 (String kpiSelfComment10);

	/** Get kpiSelfComment10	  */
	public String getkpiSelfComment10();

    /** Column name kpiSelfComment2 */
    public static final String COLUMNNAME_kpiSelfComment2 = "kpiSelfComment2";

	/** Set kpiSelfComment2	  */
	public void setkpiSelfComment2 (String kpiSelfComment2);

	/** Get kpiSelfComment2	  */
	public String getkpiSelfComment2();

    /** Column name kpiSelfComment3 */
    public static final String COLUMNNAME_kpiSelfComment3 = "kpiSelfComment3";

	/** Set kpiSelfComment3	  */
	public void setkpiSelfComment3 (String kpiSelfComment3);

	/** Get kpiSelfComment3	  */
	public String getkpiSelfComment3();

    /** Column name kpiSelfComment4 */
    public static final String COLUMNNAME_kpiSelfComment4 = "kpiSelfComment4";

	/** Set kpiSelfComment4	  */
	public void setkpiSelfComment4 (String kpiSelfComment4);

	/** Get kpiSelfComment4	  */
	public String getkpiSelfComment4();

    /** Column name kpiSelfComment5 */
    public static final String COLUMNNAME_kpiSelfComment5 = "kpiSelfComment5";

	/** Set kpiSelfComment5	  */
	public void setkpiSelfComment5 (String kpiSelfComment5);

	/** Get kpiSelfComment5	  */
	public String getkpiSelfComment5();

    /** Column name kpiSelfComment6 */
    public static final String COLUMNNAME_kpiSelfComment6 = "kpiSelfComment6";

	/** Set kpiSelfComment6	  */
	public void setkpiSelfComment6 (String kpiSelfComment6);

	/** Get kpiSelfComment6	  */
	public String getkpiSelfComment6();

    /** Column name kpiSelfComment7 */
    public static final String COLUMNNAME_kpiSelfComment7 = "kpiSelfComment7";

	/** Set kpiSelfComment7	  */
	public void setkpiSelfComment7 (String kpiSelfComment7);

	/** Get kpiSelfComment7	  */
	public String getkpiSelfComment7();

    /** Column name kpiSelfComment8 */
    public static final String COLUMNNAME_kpiSelfComment8 = "kpiSelfComment8";

	/** Set kpiSelfComment8	  */
	public void setkpiSelfComment8 (String kpiSelfComment8);

	/** Get kpiSelfComment8	  */
	public String getkpiSelfComment8();

    /** Column name kpiSelfComment9 */
    public static final String COLUMNNAME_kpiSelfComment9 = "kpiSelfComment9";

	/** Set kpiSelfComment9	  */
	public void setkpiSelfComment9 (String kpiSelfComment9);

	/** Get kpiSelfComment9	  */
	public String getkpiSelfComment9();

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

    /** Column name remarks */
    public static final String COLUMNNAME_remarks = "remarks";

	/** Set Remarks	  */
	public void setremarks (String remarks);

	/** Get Remarks	  */
	public String getremarks();

    /** Column name selfRating1 */
    public static final String COLUMNNAME_selfRating1 = "selfRating1";

	/** Set selfRating1	  */
	public void setselfRating1 (String selfRating1);

	/** Get selfRating1	  */
	public String getselfRating1();

    /** Column name selfRating10 */
    public static final String COLUMNNAME_selfRating10 = "selfRating10";

	/** Set selfRating10	  */
	public void setselfRating10 (String selfRating10);

	/** Get selfRating10	  */
	public String getselfRating10();

    /** Column name selfRating2 */
    public static final String COLUMNNAME_selfRating2 = "selfRating2";

	/** Set selfRating2	  */
	public void setselfRating2 (String selfRating2);

	/** Get selfRating2	  */
	public String getselfRating2();

    /** Column name selfRating3 */
    public static final String COLUMNNAME_selfRating3 = "selfRating3";

	/** Set selfRating3	  */
	public void setselfRating3 (String selfRating3);

	/** Get selfRating3	  */
	public String getselfRating3();

    /** Column name selfRating4 */
    public static final String COLUMNNAME_selfRating4 = "selfRating4";

	/** Set selfRating4	  */
	public void setselfRating4 (String selfRating4);

	/** Get selfRating4	  */
	public String getselfRating4();

    /** Column name selfRating5 */
    public static final String COLUMNNAME_selfRating5 = "selfRating5";

	/** Set selfRating5	  */
	public void setselfRating5 (String selfRating5);

	/** Get selfRating5	  */
	public String getselfRating5();

    /** Column name selfRating6 */
    public static final String COLUMNNAME_selfRating6 = "selfRating6";

	/** Set selfRating6	  */
	public void setselfRating6 (String selfRating6);

	/** Get selfRating6	  */
	public String getselfRating6();

    /** Column name selfRating7 */
    public static final String COLUMNNAME_selfRating7 = "selfRating7";

	/** Set selfRating7	  */
	public void setselfRating7 (String selfRating7);

	/** Get selfRating7	  */
	public String getselfRating7();

    /** Column name selfRating8 */
    public static final String COLUMNNAME_selfRating8 = "selfRating8";

	/** Set selfRating8	  */
	public void setselfRating8 (String selfRating8);

	/** Get selfRating8	  */
	public String getselfRating8();

    /** Column name selfRating9 */
    public static final String COLUMNNAME_selfRating9 = "selfRating9";

	/** Set selfRating9	  */
	public void setselfRating9 (String selfRating9);

	/** Get selfRating9	  */
	public String getselfRating9();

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

    /** Column name T_KPIBehaviour_ID */
    public static final String COLUMNNAME_T_KPIBehaviour_ID = "T_KPIBehaviour_ID";

	/** Set T_KPIBehaviour	  */
	public void setT_KPIBehaviour_ID (int T_KPIBehaviour_ID);

	/** Get T_KPIBehaviour	  */
	public int getT_KPIBehaviour_ID();

    /** Column name TotalSelfBScore */
    public static final String COLUMNNAME_TotalSelfBScore = "TotalSelfBScore";

	/** Set TotalSelfBScore	  */
	public void setTotalSelfBScore (BigDecimal TotalSelfBScore);

	/** Get TotalSelfBScore	  */
	public BigDecimal getTotalSelfBScore();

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

    /** Column name Weight1 */
    public static final String COLUMNNAME_Weight1 = "Weight1";

	/** Set Weight1.
	  * Weight of a product
	  */
	public void setWeight1 (BigDecimal Weight1);

	/** Get Weight1.
	  * Weight of a product
	  */
	public BigDecimal getWeight1();

    /** Column name Weight10 */
    public static final String COLUMNNAME_Weight10 = "Weight10";

	/** Set Weight10.
	  * Weight of a product
	  */
	public void setWeight10 (BigDecimal Weight10);

	/** Get Weight10.
	  * Weight of a product
	  */
	public BigDecimal getWeight10();

    /** Column name Weight2 */
    public static final String COLUMNNAME_Weight2 = "Weight2";

	/** Set Weight2.
	  * Weight of a product
	  */
	public void setWeight2 (BigDecimal Weight2);

	/** Get Weight2.
	  * Weight of a product
	  */
	public BigDecimal getWeight2();

    /** Column name Weight3 */
    public static final String COLUMNNAME_Weight3 = "Weight3";

	/** Set Weight3.
	  * Weight of a product
	  */
	public void setWeight3 (BigDecimal Weight3);

	/** Get Weight3.
	  * Weight of a product
	  */
	public BigDecimal getWeight3();

    /** Column name Weight4 */
    public static final String COLUMNNAME_Weight4 = "Weight4";

	/** Set Weight4.
	  * Weight of a product
	  */
	public void setWeight4 (BigDecimal Weight4);

	/** Get Weight4.
	  * Weight of a product
	  */
	public BigDecimal getWeight4();

    /** Column name Weight5 */
    public static final String COLUMNNAME_Weight5 = "Weight5";

	/** Set Weight5.
	  * Weight of a product
	  */
	public void setWeight5 (BigDecimal Weight5);

	/** Get Weight5.
	  * Weight of a product
	  */
	public BigDecimal getWeight5();

    /** Column name Weight6 */
    public static final String COLUMNNAME_Weight6 = "Weight6";

	/** Set Weight6.
	  * Weight of a product
	  */
	public void setWeight6 (BigDecimal Weight6);

	/** Get Weight6.
	  * Weight of a product
	  */
	public BigDecimal getWeight6();

    /** Column name Weight7 */
    public static final String COLUMNNAME_Weight7 = "Weight7";

	/** Set Weight7.
	  * Weight of a product
	  */
	public void setWeight7 (BigDecimal Weight7);

	/** Get Weight7.
	  * Weight of a product
	  */
	public BigDecimal getWeight7();

    /** Column name Weight8 */
    public static final String COLUMNNAME_Weight8 = "Weight8";

	/** Set Weight8.
	  * Weight of a product
	  */
	public void setWeight8 (BigDecimal Weight8);

	/** Get Weight8.
	  * Weight of a product
	  */
	public BigDecimal getWeight8();

    /** Column name Weight9 */
    public static final String COLUMNNAME_Weight9 = "Weight9";

	/** Set Weight9.
	  * Weight of a product
	  */
	public void setWeight9 (BigDecimal Weight9);

	/** Get Weight9.
	  * Weight of a product
	  */
	public BigDecimal getWeight9();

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
	

    /** Column name ReviewerScore */
    public static final String COLUMNNAME_ReviewerScore = "ReviewerScore";

	/** Set ReviewerScore	  */
	public void setReviewerScore (BigDecimal ReviewerScore);

	/** Get ReviewerScore	  */
	public BigDecimal getReviewerScore();

  
}
