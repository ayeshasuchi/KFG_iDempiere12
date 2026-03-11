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

import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_KPIBehaviour
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS - $Id$ */
public class X_T_KPIBehaviour extends PO implements I_T_KPIBehaviour, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20190327L;

    /** Standard Constructor */
    public X_T_KPIBehaviour (Properties ctx, int T_KPIBehaviour_ID, String trxName)
    {
      super (ctx, T_KPIBehaviour_ID, trxName);
      /** if (T_KPIBehaviour_ID == 0)
        {
			setDateFrom (new Timestamp( System.currentTimeMillis() ));
// '2016-07-01'
			setDateTo (new Timestamp( System.currentTimeMillis() ));
// '2017-06-30'
			setHR_Employee_ID (0);
			setT_KPIBehaviour_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_KPIBehaviour (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_KPIBehaviour[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** appraiserRating1 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING1_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING1_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING1_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING1_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING1_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING1_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating1.
		@param appraiserRating1 appraiserRating1	  */
	public void setappraiserRating1 (String appraiserRating1)
	{

		set_Value (COLUMNNAME_appraiserRating1, appraiserRating1);
	}

	/** Get appraiserRating1.
		@return appraiserRating1	  */
	public String getappraiserRating1 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating1);
	}

	/** appraiserRating10 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING10_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING10_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING10_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING10_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING10_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING10_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating10.
		@param appraiserRating10 appraiserRating10	  */
	public void setappraiserRating10 (String appraiserRating10)
	{

		set_Value (COLUMNNAME_appraiserRating10, appraiserRating10);
	}

	/** Get appraiserRating10.
		@return appraiserRating10	  */
	public String getappraiserRating10 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating10);
	}

	/** appraiserRating2 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING2_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING2_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING2_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING2_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING2_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING2_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating2.
		@param appraiserRating2 appraiserRating2	  */
	public void setappraiserRating2 (String appraiserRating2)
	{

		set_Value (COLUMNNAME_appraiserRating2, appraiserRating2);
	}

	/** Get appraiserRating2.
		@return appraiserRating2	  */
	public String getappraiserRating2 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating2);
	}

	/** appraiserRating3 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING3_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING3_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING3_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING3_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING3_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING3_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating3.
		@param appraiserRating3 appraiserRating3	  */
	public void setappraiserRating3 (String appraiserRating3)
	{

		set_Value (COLUMNNAME_appraiserRating3, appraiserRating3);
	}

	/** Get appraiserRating3.
		@return appraiserRating3	  */
	public String getappraiserRating3 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating3);
	}

	/** appraiserRating4 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING4_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING4_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING4_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING4_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING4_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING4_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating4.
		@param appraiserRating4 appraiserRating4	  */
	public void setappraiserRating4 (String appraiserRating4)
	{

		set_Value (COLUMNNAME_appraiserRating4, appraiserRating4);
	}

	/** Get appraiserRating4.
		@return appraiserRating4	  */
	public String getappraiserRating4 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating4);
	}

	/** appraiserRating5 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING5_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING5_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING5_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING5_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING5_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING5_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating5.
		@param appraiserRating5 appraiserRating5	  */
	public void setappraiserRating5 (String appraiserRating5)
	{

		set_Value (COLUMNNAME_appraiserRating5, appraiserRating5);
	}

	/** Get appraiserRating5.
		@return appraiserRating5	  */
	public String getappraiserRating5 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating5);
	}

	/** appraiserRating6 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING6_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING6_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING6_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING6_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING6_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING6_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating6.
		@param appraiserRating6 appraiserRating6	  */
	public void setappraiserRating6 (String appraiserRating6)
	{

		set_Value (COLUMNNAME_appraiserRating6, appraiserRating6);
	}

	/** Get appraiserRating6.
		@return appraiserRating6	  */
	public String getappraiserRating6 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating6);
	}

	/** appraiserRating7 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING7_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING7_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING7_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING7_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING7_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING7_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating7.
		@param appraiserRating7 appraiserRating7	  */
	public void setappraiserRating7 (String appraiserRating7)
	{

		set_Value (COLUMNNAME_appraiserRating7, appraiserRating7);
	}

	/** Get appraiserRating7.
		@return appraiserRating7	  */
	public String getappraiserRating7 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating7);
	}

	/** appraiserRating8 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING8_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING8_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING8_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING8_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING8_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING8_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating8.
		@param appraiserRating8 appraiserRating8	  */
	public void setappraiserRating8 (String appraiserRating8)
	{

		set_Value (COLUMNNAME_appraiserRating8, appraiserRating8);
	}

	/** Get appraiserRating8.
		@return appraiserRating8	  */
	public String getappraiserRating8 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating8);
	}

	/** appraiserRating9 AD_Reference_ID=1000066 */
	public static final int APPRAISERRATING9_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String APPRAISERRATING9_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String APPRAISERRATING9_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String APPRAISERRATING9_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String APPRAISERRATING9_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String APPRAISERRATING9_AEqFarExceedsExpectationsFEE = "5";
	/** Set appraiserRating9.
		@param appraiserRating9 appraiserRating9	  */
	public void setappraiserRating9 (String appraiserRating9)
	{

		set_Value (COLUMNNAME_appraiserRating9, appraiserRating9);
	}

	/** Get appraiserRating9.
		@return appraiserRating9	  */
	public String getappraiserRating9 () 
	{
		return (String)get_Value(COLUMNNAME_appraiserRating9);
	}

	/** Set Date From.
		@param DateFrom 
		Starting date for a range
	  */
	public void setDateFrom (Timestamp DateFrom)
	{
		set_Value (COLUMNNAME_DateFrom, DateFrom);
	}

	/** Get Date From.
		@return Starting date for a range
	  */
	public Timestamp getDateFrom () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFrom);
	}

	/** Set Date To.
		@param DateTo 
		End date of a date range
	  */
	public void setDateTo (Timestamp DateTo)
	{
		set_Value (COLUMNNAME_DateTo, DateTo);
	}

	/** Get Date To.
		@return End date of a date range
	  */
	public Timestamp getDateTo () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTo);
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

	/** Set Goal1.
		@param Goal1 Goal1	  */
	public void setGoal1 (String Goal1)
	{
		set_Value (COLUMNNAME_Goal1, Goal1);
	}

	/** Get Goal1.
		@return Goal1	  */
	public String getGoal1 () 
	{
		return (String)get_Value(COLUMNNAME_Goal1);
	}

	/** Set Goal10.
		@param Goal10 Goal10	  */
	public void setGoal10 (String Goal10)
	{
		set_Value (COLUMNNAME_Goal10, Goal10);
	}

	/** Get Goal10.
		@return Goal10	  */
	public String getGoal10 () 
	{
		return (String)get_Value(COLUMNNAME_Goal10);
	}

	/** Set Goal2.
		@param Goal2 Goal2	  */
	public void setGoal2 (String Goal2)
	{
		set_Value (COLUMNNAME_Goal2, Goal2);
	}

	/** Get Goal2.
		@return Goal2	  */
	public String getGoal2 () 
	{
		return (String)get_Value(COLUMNNAME_Goal2);
	}

	/** Set Goal3.
		@param Goal3 Goal3	  */
	public void setGoal3 (String Goal3)
	{
		set_Value (COLUMNNAME_Goal3, Goal3);
	}

	/** Get Goal3.
		@return Goal3	  */
	public String getGoal3 () 
	{
		return (String)get_Value(COLUMNNAME_Goal3);
	}

	/** Set Goal4.
		@param Goal4 Goal4	  */
	public void setGoal4 (String Goal4)
	{
		set_Value (COLUMNNAME_Goal4, Goal4);
	}

	/** Get Goal4.
		@return Goal4	  */
	public String getGoal4 () 
	{
		return (String)get_Value(COLUMNNAME_Goal4);
	}

	/** Set Goal5.
		@param Goal5 Goal5	  */
	public void setGoal5 (String Goal5)
	{
		set_Value (COLUMNNAME_Goal5, Goal5);
	}

	/** Get Goal5.
		@return Goal5	  */
	public String getGoal5 () 
	{
		return (String)get_Value(COLUMNNAME_Goal5);
	}

	/** Set Goal6.
		@param Goal6 Goal6	  */
	public void setGoal6 (String Goal6)
	{
		set_Value (COLUMNNAME_Goal6, Goal6);
	}

	/** Get Goal6.
		@return Goal6	  */
	public String getGoal6 () 
	{
		return (String)get_Value(COLUMNNAME_Goal6);
	}

	/** Set Goal7.
		@param Goal7 Goal7	  */
	public void setGoal7 (String Goal7)
	{
		set_Value (COLUMNNAME_Goal7, Goal7);
	}

	/** Get Goal7.
		@return Goal7	  */
	public String getGoal7 () 
	{
		return (String)get_Value(COLUMNNAME_Goal7);
	}

	/** Set Goal8.
		@param Goal8 Goal8	  */
	public void setGoal8 (String Goal8)
	{
		set_Value (COLUMNNAME_Goal8, Goal8);
	}

	/** Get Goal8.
		@return Goal8	  */
	public String getGoal8 () 
	{
		return (String)get_Value(COLUMNNAME_Goal8);
	}

	/** Set Goal9.
		@param Goal9 Goal9	  */
	public void setGoal9 (String Goal9)
	{
		set_Value (COLUMNNAME_Goal9, Goal9);
	}

	/** Get Goal9.
		@return Goal9	  */
	public String getGoal9 () 
	{
		return (String)get_Value(COLUMNNAME_Goal9);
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

	/** Set HR_EmployeeApraiser_ID.
		@param HR_EmployeeApraiser_ID HR_EmployeeApraiser_ID	  */
	public void setHR_EmployeeApraiser_ID (int HR_EmployeeApraiser_ID)
	{
		if (HR_EmployeeApraiser_ID < 1) 
			set_Value (COLUMNNAME_HR_EmployeeApraiser_ID, null);
		else 
			set_Value (COLUMNNAME_HR_EmployeeApraiser_ID, Integer.valueOf(HR_EmployeeApraiser_ID));
	}

	/** Get HR_EmployeeApraiser_ID.
		@return HR_EmployeeApraiser_ID	  */
	public int getHR_EmployeeApraiser_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_EmployeeApraiser_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set HR_EmployeeReviewer_ID.
		@param HR_EmployeeReviewer_ID HR_EmployeeReviewer_ID	  */
	public void setHR_EmployeeReviewer_ID (int HR_EmployeeReviewer_ID)
	{
		if (HR_EmployeeReviewer_ID < 1) 
			set_Value (COLUMNNAME_HR_EmployeeReviewer_ID, null);
		else 
			set_Value (COLUMNNAME_HR_EmployeeReviewer_ID, Integer.valueOf(HR_EmployeeReviewer_ID));
	}

	/** Get HR_EmployeeReviewer_ID.
		@return HR_EmployeeReviewer_ID	  */
	public int getHR_EmployeeReviewer_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_EmployeeReviewer_ID);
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

	/** Set kpiAppraiseeComment1.
		@param kpiAppraiseeComment1 kpiAppraiseeComment1	  */
	public void setkpiAppraiseeComment1 (String kpiAppraiseeComment1)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment1, kpiAppraiseeComment1);
	}

	/** Get kpiAppraiseeComment1.
		@return kpiAppraiseeComment1	  */
	public String getkpiAppraiseeComment1 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment1);
	}

	/** Set kpiAppraiseeComment10.
		@param kpiAppraiseeComment10 kpiAppraiseeComment10	  */
	public void setkpiAppraiseeComment10 (String kpiAppraiseeComment10)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment10, kpiAppraiseeComment10);
	}

	/** Get kpiAppraiseeComment10.
		@return kpiAppraiseeComment10	  */
	public String getkpiAppraiseeComment10 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment10);
	}

	/** Set kpiAppraiseeComment2.
		@param kpiAppraiseeComment2 kpiAppraiseeComment2	  */
	public void setkpiAppraiseeComment2 (String kpiAppraiseeComment2)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment2, kpiAppraiseeComment2);
	}

	/** Get kpiAppraiseeComment2.
		@return kpiAppraiseeComment2	  */
	public String getkpiAppraiseeComment2 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment2);
	}

	/** Set kpiAppraiseeComment3.
		@param kpiAppraiseeComment3 kpiAppraiseeComment3	  */
	public void setkpiAppraiseeComment3 (String kpiAppraiseeComment3)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment3, kpiAppraiseeComment3);
	}

	/** Get kpiAppraiseeComment3.
		@return kpiAppraiseeComment3	  */
	public String getkpiAppraiseeComment3 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment3);
	}

	/** Set kpiAppraiseeComment4.
		@param kpiAppraiseeComment4 kpiAppraiseeComment4	  */
	public void setkpiAppraiseeComment4 (String kpiAppraiseeComment4)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment4, kpiAppraiseeComment4);
	}

	/** Get kpiAppraiseeComment4.
		@return kpiAppraiseeComment4	  */
	public String getkpiAppraiseeComment4 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment4);
	}

	/** Set kpiAppraiseeComment5.
		@param kpiAppraiseeComment5 kpiAppraiseeComment5	  */
	public void setkpiAppraiseeComment5 (String kpiAppraiseeComment5)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment5, kpiAppraiseeComment5);
	}

	/** Get kpiAppraiseeComment5.
		@return kpiAppraiseeComment5	  */
	public String getkpiAppraiseeComment5 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment5);
	}

	/** Set kpiAppraiseeComment6.
		@param kpiAppraiseeComment6 kpiAppraiseeComment6	  */
	public void setkpiAppraiseeComment6 (String kpiAppraiseeComment6)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment6, kpiAppraiseeComment6);
	}

	/** Get kpiAppraiseeComment6.
		@return kpiAppraiseeComment6	  */
	public String getkpiAppraiseeComment6 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment6);
	}

	/** Set kpiAppraiseeComment7.
		@param kpiAppraiseeComment7 kpiAppraiseeComment7	  */
	public void setkpiAppraiseeComment7 (String kpiAppraiseeComment7)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment7, kpiAppraiseeComment7);
	}

	/** Get kpiAppraiseeComment7.
		@return kpiAppraiseeComment7	  */
	public String getkpiAppraiseeComment7 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment7);
	}

	/** Set kpiAppraiseeComment8.
		@param kpiAppraiseeComment8 kpiAppraiseeComment8	  */
	public void setkpiAppraiseeComment8 (String kpiAppraiseeComment8)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment8, kpiAppraiseeComment8);
	}

	/** Get kpiAppraiseeComment8.
		@return kpiAppraiseeComment8	  */
	public String getkpiAppraiseeComment8 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment8);
	}

	/** Set kpiAppraiseeComment9.
		@param kpiAppraiseeComment9 kpiAppraiseeComment9	  */
	public void setkpiAppraiseeComment9 (String kpiAppraiseeComment9)
	{
		set_Value (COLUMNNAME_kpiAppraiseeComment9, kpiAppraiseeComment9);
	}

	/** Get kpiAppraiseeComment9.
		@return kpiAppraiseeComment9	  */
	public String getkpiAppraiseeComment9 () 
	{
		return (String)get_Value(COLUMNNAME_kpiAppraiseeComment9);
	}

	/** Set kpiFinalScore.
		@param kpiFinalScore kpiFinalScore	  */
	public void setkpiFinalScore (BigDecimal kpiFinalScore)
	{
		set_Value (COLUMNNAME_kpiFinalScore, kpiFinalScore);
	}

	/** Get kpiFinalScore.
		@return kpiFinalScore	  */
	public BigDecimal getkpiFinalScore () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiFinalScore);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore1.
		@param kpiScore1 kpiScore1	  */
	public void setkpiScore1 (BigDecimal kpiScore1)
	{
		set_Value (COLUMNNAME_kpiScore1, kpiScore1);
	}

	/** Get kpiScore1.
		@return kpiScore1	  */
	public BigDecimal getkpiScore1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore10.
		@param kpiScore10 kpiScore10	  */
	public void setkpiScore10 (BigDecimal kpiScore10)
	{
		set_Value (COLUMNNAME_kpiScore10, kpiScore10);
	}

	/** Get kpiScore10.
		@return kpiScore10	  */
	public BigDecimal getkpiScore10 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore10);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore2.
		@param kpiScore2 kpiScore2	  */
	public void setkpiScore2 (BigDecimal kpiScore2)
	{
		set_Value (COLUMNNAME_kpiScore2, kpiScore2);
	}

	/** Get kpiScore2.
		@return kpiScore2	  */
	public BigDecimal getkpiScore2 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore2);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore3.
		@param kpiScore3 kpiScore3	  */
	public void setkpiScore3 (BigDecimal kpiScore3)
	{
		set_Value (COLUMNNAME_kpiScore3, kpiScore3);
	}

	/** Get kpiScore3.
		@return kpiScore3	  */
	public BigDecimal getkpiScore3 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore3);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore4.
		@param kpiScore4 kpiScore4	  */
	public void setkpiScore4 (BigDecimal kpiScore4)
	{
		set_Value (COLUMNNAME_kpiScore4, kpiScore4);
	}

	/** Get kpiScore4.
		@return kpiScore4	  */
	public BigDecimal getkpiScore4 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore4);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore5.
		@param kpiScore5 kpiScore5	  */
	public void setkpiScore5 (BigDecimal kpiScore5)
	{
		set_Value (COLUMNNAME_kpiScore5, kpiScore5);
	}

	/** Get kpiScore5.
		@return kpiScore5	  */
	public BigDecimal getkpiScore5 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore5);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore6.
		@param kpiScore6 kpiScore6	  */
	public void setkpiScore6 (BigDecimal kpiScore6)
	{
		set_Value (COLUMNNAME_kpiScore6, kpiScore6);
	}

	/** Get kpiScore6.
		@return kpiScore6	  */
	public BigDecimal getkpiScore6 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore6);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore7.
		@param kpiScore7 kpiScore7	  */
	public void setkpiScore7 (BigDecimal kpiScore7)
	{
		set_Value (COLUMNNAME_kpiScore7, kpiScore7);
	}

	/** Get kpiScore7.
		@return kpiScore7	  */
	public BigDecimal getkpiScore7 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore7);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore8.
		@param kpiScore8 kpiScore8	  */
	public void setkpiScore8 (BigDecimal kpiScore8)
	{
		set_Value (COLUMNNAME_kpiScore8, kpiScore8);
	}

	/** Get kpiScore8.
		@return kpiScore8	  */
	public BigDecimal getkpiScore8 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore8);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiScore9.
		@param kpiScore9 kpiScore9	  */
	public void setkpiScore9 (BigDecimal kpiScore9)
	{
		set_Value (COLUMNNAME_kpiScore9, kpiScore9);
	}

	/** Get kpiScore9.
		@return kpiScore9	  */
	public BigDecimal getkpiScore9 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_kpiScore9);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set kpiSelfComment1.
		@param kpiSelfComment1 kpiSelfComment1	  */
	public void setkpiSelfComment1 (String kpiSelfComment1)
	{
		set_Value (COLUMNNAME_kpiSelfComment1, kpiSelfComment1);
	}

	/** Get kpiSelfComment1.
		@return kpiSelfComment1	  */
	public String getkpiSelfComment1 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment1);
	}

	/** Set kpiSelfComment10.
		@param kpiSelfComment10 kpiSelfComment10	  */
	public void setkpiSelfComment10 (String kpiSelfComment10)
	{
		set_Value (COLUMNNAME_kpiSelfComment10, kpiSelfComment10);
	}

	/** Get kpiSelfComment10.
		@return kpiSelfComment10	  */
	public String getkpiSelfComment10 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment10);
	}

	/** Set kpiSelfComment2.
		@param kpiSelfComment2 kpiSelfComment2	  */
	public void setkpiSelfComment2 (String kpiSelfComment2)
	{
		set_Value (COLUMNNAME_kpiSelfComment2, kpiSelfComment2);
	}

	/** Get kpiSelfComment2.
		@return kpiSelfComment2	  */
	public String getkpiSelfComment2 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment2);
	}

	/** Set kpiSelfComment3.
		@param kpiSelfComment3 kpiSelfComment3	  */
	public void setkpiSelfComment3 (String kpiSelfComment3)
	{
		set_Value (COLUMNNAME_kpiSelfComment3, kpiSelfComment3);
	}

	/** Get kpiSelfComment3.
		@return kpiSelfComment3	  */
	public String getkpiSelfComment3 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment3);
	}

	/** Set kpiSelfComment4.
		@param kpiSelfComment4 kpiSelfComment4	  */
	public void setkpiSelfComment4 (String kpiSelfComment4)
	{
		set_Value (COLUMNNAME_kpiSelfComment4, kpiSelfComment4);
	}

	/** Get kpiSelfComment4.
		@return kpiSelfComment4	  */
	public String getkpiSelfComment4 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment4);
	}

	/** Set kpiSelfComment5.
		@param kpiSelfComment5 kpiSelfComment5	  */
	public void setkpiSelfComment5 (String kpiSelfComment5)
	{
		set_Value (COLUMNNAME_kpiSelfComment5, kpiSelfComment5);
	}

	/** Get kpiSelfComment5.
		@return kpiSelfComment5	  */
	public String getkpiSelfComment5 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment5);
	}

	/** Set kpiSelfComment6.
		@param kpiSelfComment6 kpiSelfComment6	  */
	public void setkpiSelfComment6 (String kpiSelfComment6)
	{
		set_Value (COLUMNNAME_kpiSelfComment6, kpiSelfComment6);
	}

	/** Get kpiSelfComment6.
		@return kpiSelfComment6	  */
	public String getkpiSelfComment6 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment6);
	}

	/** Set kpiSelfComment7.
		@param kpiSelfComment7 kpiSelfComment7	  */
	public void setkpiSelfComment7 (String kpiSelfComment7)
	{
		set_Value (COLUMNNAME_kpiSelfComment7, kpiSelfComment7);
	}

	/** Get kpiSelfComment7.
		@return kpiSelfComment7	  */
	public String getkpiSelfComment7 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment7);
	}

	/** Set kpiSelfComment8.
		@param kpiSelfComment8 kpiSelfComment8	  */
	public void setkpiSelfComment8 (String kpiSelfComment8)
	{
		set_Value (COLUMNNAME_kpiSelfComment8, kpiSelfComment8);
	}

	/** Get kpiSelfComment8.
		@return kpiSelfComment8	  */
	public String getkpiSelfComment8 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment8);
	}

	/** Set kpiSelfComment9.
		@param kpiSelfComment9 kpiSelfComment9	  */
	public void setkpiSelfComment9 (String kpiSelfComment9)
	{
		set_Value (COLUMNNAME_kpiSelfComment9, kpiSelfComment9);
	}

	/** Get kpiSelfComment9.
		@return kpiSelfComment9	  */
	public String getkpiSelfComment9 () 
	{
		return (String)get_Value(COLUMNNAME_kpiSelfComment9);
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

	/** remarks AD_Reference_ID=1000068 */
	public static final int REMARKS_AD_Reference_ID=1000068;
	/** Agree = Y */
	public static final String REMARKS_Agree = "Y";
	/** Disagree = N */
	public static final String REMARKS_Disagree = "N";
	/** Set Remarks.
		@param remarks Remarks	  */
	public void setremarks (String remarks)
	{

		set_Value (COLUMNNAME_remarks, remarks);
	}

	/** Get Remarks.
		@return Remarks	  */
	public String getremarks () 
	{
		return (String)get_Value(COLUMNNAME_remarks);
	}

	/** selfRating1 AD_Reference_ID=1000066 */
	public static final int SELFRATING1_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING1_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING1_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING1_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING1_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING1_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating1.
		@param selfRating1 selfRating1	  */
	public void setselfRating1 (String selfRating1)
	{

		set_Value (COLUMNNAME_selfRating1, selfRating1);
	}

	/** Get selfRating1.
		@return selfRating1	  */
	public String getselfRating1 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating1);
	}

	/** selfRating10 AD_Reference_ID=1000066 */
	public static final int SELFRATING10_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING10_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING10_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING10_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING10_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING10_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating10.
		@param selfRating10 selfRating10	  */
	public void setselfRating10 (String selfRating10)
	{

		set_Value (COLUMNNAME_selfRating10, selfRating10);
	}

	/** Get selfRating10.
		@return selfRating10	  */
	public String getselfRating10 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating10);
	}

	/** selfRating2 AD_Reference_ID=1000066 */
	public static final int SELFRATING2_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING2_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING2_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING2_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING2_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING2_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating2.
		@param selfRating2 selfRating2	  */
	public void setselfRating2 (String selfRating2)
	{

		set_Value (COLUMNNAME_selfRating2, selfRating2);
	}

	/** Get selfRating2.
		@return selfRating2	  */
	public String getselfRating2 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating2);
	}

	/** selfRating3 AD_Reference_ID=1000066 */
	public static final int SELFRATING3_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING3_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING3_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING3_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING3_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING3_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating3.
		@param selfRating3 selfRating3	  */
	public void setselfRating3 (String selfRating3)
	{

		set_Value (COLUMNNAME_selfRating3, selfRating3);
	}

	/** Get selfRating3.
		@return selfRating3	  */
	public String getselfRating3 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating3);
	}

	/** selfRating4 AD_Reference_ID=1000066 */
	public static final int SELFRATING4_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING4_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING4_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING4_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING4_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING4_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating4.
		@param selfRating4 selfRating4	  */
	public void setselfRating4 (String selfRating4)
	{

		set_Value (COLUMNNAME_selfRating4, selfRating4);
	}

	/** Get selfRating4.
		@return selfRating4	  */
	public String getselfRating4 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating4);
	}

	/** selfRating5 AD_Reference_ID=1000066 */
	public static final int SELFRATING5_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING5_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING5_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING5_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING5_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING5_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating5.
		@param selfRating5 selfRating5	  */
	public void setselfRating5 (String selfRating5)
	{

		set_Value (COLUMNNAME_selfRating5, selfRating5);
	}

	/** Get selfRating5.
		@return selfRating5	  */
	public String getselfRating5 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating5);
	}

	/** selfRating6 AD_Reference_ID=1000066 */
	public static final int SELFRATING6_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING6_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING6_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING6_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING6_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING6_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating6.
		@param selfRating6 selfRating6	  */
	public void setselfRating6 (String selfRating6)
	{

		set_Value (COLUMNNAME_selfRating6, selfRating6);
	}

	/** Get selfRating6.
		@return selfRating6	  */
	public String getselfRating6 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating6);
	}

	/** selfRating7 AD_Reference_ID=1000066 */
	public static final int SELFRATING7_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING7_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING7_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING7_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING7_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING7_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating7.
		@param selfRating7 selfRating7	  */
	public void setselfRating7 (String selfRating7)
	{

		set_Value (COLUMNNAME_selfRating7, selfRating7);
	}

	/** Get selfRating7.
		@return selfRating7	  */
	public String getselfRating7 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating7);
	}

	/** selfRating8 AD_Reference_ID=1000066 */
	public static final int SELFRATING8_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING8_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING8_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING8_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING8_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING8_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating8.
		@param selfRating8 selfRating8	  */
	public void setselfRating8 (String selfRating8)
	{

		set_Value (COLUMNNAME_selfRating8, selfRating8);
	}

	/** Get selfRating8.
		@return selfRating8	  */
	public String getselfRating8 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating8);
	}

	/** selfRating9 AD_Reference_ID=1000066 */
	public static final int SELFRATING9_AD_Reference_ID=1000066;
	/** E=Requires Significant Improvement (RSI) = 1 */
	public static final String SELFRATING9_EEqRequiresSignificantImprovementRSI = "1";
	/** D=Partially Meets Expectations (PME) = 2 */
	public static final String SELFRATING9_DEqPartiallyMeetsExpectationsPME = "2";
	/** C=Meets Expectations (ME) = 3 */
	public static final String SELFRATING9_CEqMeetsExpectationsME = "3";
	/** B=Exceeds Expectations (EE) = 4 */
	public static final String SELFRATING9_BEqExceedsExpectationsEE = "4";
	/** A=Far Exceeds Expectations (FEE) = 5 */
	public static final String SELFRATING9_AEqFarExceedsExpectationsFEE = "5";
	/** Set selfRating9.
		@param selfRating9 selfRating9	  */
	public void setselfRating9 (String selfRating9)
	{

		set_Value (COLUMNNAME_selfRating9, selfRating9);
	}

	/** Get selfRating9.
		@return selfRating9	  */
	public String getselfRating9 () 
	{
		return (String)get_Value(COLUMNNAME_selfRating9);
	}

	/** Set Start Date.
		@param StartDate 
		First effective day (inclusive)
	  */
	public void setStartDate (Timestamp StartDate)
	{
		set_Value (COLUMNNAME_StartDate, StartDate);
	}

	/** Get Start Date.
		@return First effective day (inclusive)
	  */
	public Timestamp getStartDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_StartDate);
	}

	/** Set T_KPIBehaviour.
		@param T_KPIBehaviour_ID T_KPIBehaviour	  */
	public void setT_KPIBehaviour_ID (int T_KPIBehaviour_ID)
	{
		if (T_KPIBehaviour_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_KPIBehaviour_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_KPIBehaviour_ID, Integer.valueOf(T_KPIBehaviour_ID));
	}

	/** Get T_KPIBehaviour.
		@return T_KPIBehaviour	  */
	public int getT_KPIBehaviour_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIBehaviour_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set TotalSelfBScore.
		@param TotalSelfBScore TotalSelfBScore	  */
	public void setTotalSelfBScore (BigDecimal TotalSelfBScore)
	{
		set_Value (COLUMNNAME_TotalSelfBScore, TotalSelfBScore);
	}

	/** Get TotalSelfBScore.
		@return TotalSelfBScore	  */
	public BigDecimal getTotalSelfBScore () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalSelfBScore);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Weight1.
		@param Weight1 
		Weight of a product
	  */
	public void setWeight1 (BigDecimal Weight1)
	{
		set_Value (COLUMNNAME_Weight1, Weight1);
	}

	/** Get Weight1.
		@return Weight of a product
	  */
	public BigDecimal getWeight1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Weight10.
		@param Weight10 
		Weight of a product
	  */
	public void setWeight10 (BigDecimal Weight10)
	{
		set_Value (COLUMNNAME_Weight10, Weight10);
	}

	/** Get Weight10.
		@return Weight of a product
	  */
	public BigDecimal getWeight10 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight10);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Weight2.
		@param Weight2 
		Weight of a product
	  */
	public void setWeight2 (BigDecimal Weight2)
	{
		set_Value (COLUMNNAME_Weight2, Weight2);
	}

	/** Get Weight2.
		@return Weight of a product
	  */
	public BigDecimal getWeight2 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight2);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Weight3.
		@param Weight3 
		Weight of a product
	  */
	public void setWeight3 (BigDecimal Weight3)
	{
		set_Value (COLUMNNAME_Weight3, Weight3);
	}

	/** Get Weight3.
		@return Weight of a product
	  */
	public BigDecimal getWeight3 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight3);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Weight4.
		@param Weight4 
		Weight of a product
	  */
	public void setWeight4 (BigDecimal Weight4)
	{
		set_Value (COLUMNNAME_Weight4, Weight4);
	}

	/** Get Weight4.
		@return Weight of a product
	  */
	public BigDecimal getWeight4 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight4);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Weight5.
		@param Weight5 
		Weight of a product
	  */
	public void setWeight5 (BigDecimal Weight5)
	{
		set_Value (COLUMNNAME_Weight5, Weight5);
	}

	/** Get Weight5.
		@return Weight of a product
	  */
	public BigDecimal getWeight5 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight5);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Weight6.
		@param Weight6 
		Weight of a product
	  */
	public void setWeight6 (BigDecimal Weight6)
	{
		set_Value (COLUMNNAME_Weight6, Weight6);
	}

	/** Get Weight6.
		@return Weight of a product
	  */
	public BigDecimal getWeight6 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight6);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Weight7.
		@param Weight7 
		Weight of a product
	  */
	public void setWeight7 (BigDecimal Weight7)
	{
		set_Value (COLUMNNAME_Weight7, Weight7);
	}

	/** Get Weight7.
		@return Weight of a product
	  */
	public BigDecimal getWeight7 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight7);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Weight8.
		@param Weight8 
		Weight of a product
	  */
	public void setWeight8 (BigDecimal Weight8)
	{
		set_Value (COLUMNNAME_Weight8, Weight8);
	}

	/** Get Weight8.
		@return Weight of a product
	  */
	public BigDecimal getWeight8 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight8);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Weight9.
		@param Weight9 
		Weight of a product
	  */
	public void setWeight9 (BigDecimal Weight9)
	{
		set_Value (COLUMNNAME_Weight9, Weight9);
	}

	/** Get Weight9.
		@return Weight of a product
	  */
	public BigDecimal getWeight9 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight9);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	//==============by ayesha @26apr22

	/** Set Appraisee's Comment .
		@param AppraiseeComment Appraisee's Comment 	  */
	public void setAppraiseeComment (String AppraiseeComment)
	{
		set_Value (COLUMNNAME_AppraiseeComment, AppraiseeComment);
	}

	/** Get Appraisee's Comment .
		@return Appraisee's Comment 	  */
	public String getAppraiseeComment () 
	{
		return (String)get_Value(COLUMNNAME_AppraiseeComment);
	}
	

	/** Set Appraiser's Comment.
		@param AppraiserComment Appraiser's Comment	  */
	public void setAppraiserComment (String AppraiserComment)
	{
		set_Value (COLUMNNAME_AppraiserComment, AppraiserComment);
	}

	/** Get Appraiser's Comment.
		@return Appraiser's Comment	  */
	public String getAppraiserComment () 
	{
		return (String)get_Value(COLUMNNAME_AppraiserComment);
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
	
	//end
	

	/** Set ReviewerScore.
		@param ReviewerScore ReviewerScore	  */
	public void setReviewerScore (BigDecimal ReviewerScore)
	{
		set_Value (COLUMNNAME_ReviewerScore, ReviewerScore);
	}

	/** Get ReviewerScore.
		@return ReviewerScore	  */
	public BigDecimal getReviewerScore () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ReviewerScore);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	
}