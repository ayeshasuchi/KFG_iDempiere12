/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for HR_PerformanceEvaluation
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_HR_PerformanceEvaluation extends PO implements I_HR_PerformanceEvaluation, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_HR_PerformanceEvaluation (Properties ctx, int HR_PerformanceEvaluation_ID, String trxName)
    {
      super (ctx, HR_PerformanceEvaluation_ID, trxName);
      /** if (HR_PerformanceEvaluation_ID == 0)
        {
			setAttendance (null);
			setCommunication (null);
			setCooperation (null);
			setCreativity (null);
			setHR_DOEv (new Timestamp(System.currentTimeMillis()));
			setHR_Employee_ID (0);
			setHR_PerformanceEvaluation_ID (0);
			setJobKnowledge (null);
			setJudgment (null);
			setPlanning (null);
			setQualityRating (null);
			setquantity (null);
			setSupervisory (null);
        } */
    }

    /** Load Constructor */
    public X_HR_PerformanceEvaluation (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_HR_PerformanceEvaluation[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Attendance AD_Reference_ID=1000033 */
	public static final int ATTENDANCE_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String ATTENDANCE_Average = "1";
	/** Good = 2 */
	public static final String ATTENDANCE_Good = "2";
	/** Excellent = 3 */
	public static final String ATTENDANCE_Excellent = "3";
	/** Set Attendance.
		@param Attendance Attendance	  */
	public void setAttendance (String Attendance)
	{
		if (Attendance == null) throw new IllegalArgumentException ("Attendance is mandatory");
		if (Attendance.equals("1") || Attendance.equals("2") || Attendance.equals("3")); else throw new IllegalArgumentException ("Attendance Invalid value - " + Attendance + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (Attendance.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Attendance = Attendance.substring(0, 5);
		}
		set_Value (COLUMNNAME_Attendance, Attendance);
	}

	/** Get Attendance.
		@return Attendance	  */
	public String getAttendance () 
	{
		return (String)get_Value(COLUMNNAME_Attendance);
	}

	/** Set Attendance comment.
		@param AttendanceComment 
		Additional comments or remarks concerning the location
	  */
	public void setAttendanceComment (String AttendanceComment)
	{

		if (AttendanceComment != null && AttendanceComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			AttendanceComment = AttendanceComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_AttendanceComment, AttendanceComment);
	}

	/** Get Attendance comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getAttendanceComment () 
	{
		return (String)get_Value(COLUMNNAME_AttendanceComment);
	}

	/** Communication AD_Reference_ID=1000033 */
	public static final int COMMUNICATION_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String COMMUNICATION_Average = "1";
	/** Good = 2 */
	public static final String COMMUNICATION_Good = "2";
	/** Excellent = 3 */
	public static final String COMMUNICATION_Excellent = "3";
	/** Set Communication.
		@param Communication Communication	  */
	public void setCommunication (String Communication)
	{
		if (Communication == null) throw new IllegalArgumentException ("Communication is mandatory");
		if (Communication.equals("1") || Communication.equals("2") || Communication.equals("3")); else throw new IllegalArgumentException ("Communication Invalid value - " + Communication + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (Communication.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Communication = Communication.substring(0, 5);
		}
		set_Value (COLUMNNAME_Communication, Communication);
	}

	/** Get Communication.
		@return Communication	  */
	public String getCommunication () 
	{
		return (String)get_Value(COLUMNNAME_Communication);
	}

	/** Set Communication comment.
		@param CommunicationComment 
		Additional comments or remarks concerning the location
	  */
	public void setCommunicationComment (String CommunicationComment)
	{

		if (CommunicationComment != null && CommunicationComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			CommunicationComment = CommunicationComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_CommunicationComment, CommunicationComment);
	}

	/** Get Communication comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getCommunicationComment () 
	{
		return (String)get_Value(COLUMNNAME_CommunicationComment);
	}

	/** Cooperation AD_Reference_ID=1000033 */
	public static final int COOPERATION_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String COOPERATION_Average = "1";
	/** Good = 2 */
	public static final String COOPERATION_Good = "2";
	/** Excellent = 3 */
	public static final String COOPERATION_Excellent = "3";
	/** Set Cooperation.
		@param Cooperation 
		Compare Operation
	  */
	public void setCooperation (String Cooperation)
	{
		if (Cooperation == null) throw new IllegalArgumentException ("Cooperation is mandatory");
		if (Cooperation.equals("1") || Cooperation.equals("2") || Cooperation.equals("3")); else throw new IllegalArgumentException ("Cooperation Invalid value - " + Cooperation + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (Cooperation.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Cooperation = Cooperation.substring(0, 5);
		}
		set_Value (COLUMNNAME_Cooperation, Cooperation);
	}

	/** Get Cooperation.
		@return Compare Operation
	  */
	public String getCooperation () 
	{
		return (String)get_Value(COLUMNNAME_Cooperation);
	}

	/** Set Cooperation comment.
		@param CooperationComment 
		Additional comments or remarks concerning the location
	  */
	public void setCooperationComment (String CooperationComment)
	{

		if (CooperationComment != null && CooperationComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			CooperationComment = CooperationComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_CooperationComment, CooperationComment);
	}

	/** Get Cooperation comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getCooperationComment () 
	{
		return (String)get_Value(COLUMNNAME_CooperationComment);
	}

	/** Creativity AD_Reference_ID=1000033 */
	public static final int CREATIVITY_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String CREATIVITY_Average = "1";
	/** Good = 2 */
	public static final String CREATIVITY_Good = "2";
	/** Excellent = 3 */
	public static final String CREATIVITY_Excellent = "3";
	/** Set Creativity.
		@param Creativity Creativity	  */
	public void setCreativity (String Creativity)
	{
		if (Creativity == null) throw new IllegalArgumentException ("Creativity is mandatory");
		if (Creativity.equals("1") || Creativity.equals("2") || Creativity.equals("3")); else throw new IllegalArgumentException ("Creativity Invalid value - " + Creativity + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (Creativity.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Creativity = Creativity.substring(0, 5);
		}
		set_Value (COLUMNNAME_Creativity, Creativity);
	}

	/** Get Creativity.
		@return Creativity	  */
	public String getCreativity () 
	{
		return (String)get_Value(COLUMNNAME_Creativity);
	}

	/** Set Creativity comment.
		@param CreativityComment 
		Additional comments or remarks concerning the location
	  */
	public void setCreativityComment (String CreativityComment)
	{

		if (CreativityComment != null && CreativityComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			CreativityComment = CreativityComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_CreativityComment, CreativityComment);
	}

	/** Get Creativity comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getCreativityComment () 
	{
		return (String)get_Value(COLUMNNAME_CreativityComment);
	}

	/** Set Response Date.
		@param DateResponse 
		Date of the Response
	  */
	public void setDateResponse (Timestamp DateResponse)
	{
		set_Value (COLUMNNAME_DateResponse, DateResponse);
	}

	/** Get Response Date.
		@return Date of the Response
	  */
	public Timestamp getDateResponse () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateResponse);
	}

	/** Set Decision of MD.
		@param DecisionMD Decision of MD	  */
	public void setDecisionMD (String DecisionMD)
	{

		if (DecisionMD != null && DecisionMD.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			DecisionMD = DecisionMD.substring(0, 200);
		}
		set_Value (COLUMNNAME_DecisionMD, DecisionMD);
	}

	/** Get Decision of MD.
		@return Decision of MD	  */
	public String getDecisionMD () 
	{
		return (String)get_Value(COLUMNNAME_DecisionMD);
	}

	/** Set HDComments.
		@param HDComments 
		Comments or additional information
	  */
	public void setHDComments (String HDComments)
	{

		if (HDComments != null && HDComments.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			HDComments = HDComments.substring(0, 200);
		}
		set_Value (COLUMNNAME_HDComments, HDComments);
	}

	/** Get HDComments.
		@return Comments or additional information
	  */
	public String getHDComments () 
	{
		return (String)get_Value(COLUMNNAME_HDComments);
	}

	/** Set Achievement.
		@param HR_Achievement_ID Achievement	  */
	public void setHR_Achievement_ID (int HR_Achievement_ID)
	{
		if (HR_Achievement_ID < 1) 
			set_Value (COLUMNNAME_HR_Achievement_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Achievement_ID, Integer.valueOf(HR_Achievement_ID));
	}

	/** Get Achievement.
		@return Achievement	  */
	public int getHR_Achievement_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Achievement_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HRDComments.
		@param HRDComments 
		Comments or additional information
	  */
	public void setHRDComments (String HRDComments)
	{

		if (HRDComments != null && HRDComments.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			HRDComments = HRDComments.substring(0, 200);
		}
		set_Value (COLUMNNAME_HRDComments, HRDComments);
	}

	/** Get HRDComments.
		@return Comments or additional information
	  */
	public String getHRDComments () 
	{
		return (String)get_Value(COLUMNNAME_HRDComments);
	}

	/** Set DOB.
		@param HR_DOB DOB	  */
	public void setHR_DOB (Timestamp HR_DOB)
	{
		set_Value (COLUMNNAME_HR_DOB, HR_DOB);
	}

	/** Get DOB.
		@return DOB	  */
	public Timestamp getHR_DOB () 
	{
		return (Timestamp)get_Value(COLUMNNAME_HR_DOB);
	}

	/** Set DOEv.
		@param HR_DOEv DOEv	  */
	public void setHR_DOEv (Timestamp HR_DOEv)
	{
		if (HR_DOEv == null)
			throw new IllegalArgumentException ("HR_DOEv is mandatory.");
		set_Value (COLUMNNAME_HR_DOEv, HR_DOEv);
	}

	/** Get DOEv.
		@return DOEv	  */
	public Timestamp getHR_DOEv () 
	{
		return (Timestamp)get_Value(COLUMNNAME_HR_DOEv);
	}

	/** Set DOLP.
		@param HR_DOLP DOLP	  */
	public void setHR_DOLP (Timestamp HR_DOLP)
	{
		set_Value (COLUMNNAME_HR_DOLP, HR_DOLP);
	}

	/** Get DOLP.
		@return DOLP	  */
	public Timestamp getHR_DOLP () 
	{
		return (Timestamp)get_Value(COLUMNNAME_HR_DOLP);
	}

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Employee.Table_Name);
        org.eevolution.model.I_HR_Employee result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Employee)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Employee_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Employee.
		@param HR_Employee_ID Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1)
			 throw new IllegalArgumentException ("HR_Employee_ID is mandatory.");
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

	/** HR_JobFrom_ID AD_Reference_ID=1000034 */
	public static final int HR_JOBFROM_ID_AD_Reference_ID=1000034;
	/** Set HR_JobFrom_ID.
		@param HR_JobFrom_ID 
		HR_JobFrom_ID
	  */
	public void setHR_JobFrom_ID (int HR_JobFrom_ID)
	{
		if (HR_JobFrom_ID < 1) 
			set_Value (COLUMNNAME_HR_JobFrom_ID, null);
		else 
			set_Value (COLUMNNAME_HR_JobFrom_ID, Integer.valueOf(HR_JobFrom_ID));
	}

	/** Get HR_JobFrom_ID.
		@return HR_JobFrom_ID
	  */
	public int getHR_JobFrom_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_JobFrom_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Job.Table_Name);
        org.eevolution.model.I_HR_Job result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Job)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Job_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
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

	/** Set Objectives.
		@param HR_Objectives_ID Objectives	  */
	public void setHR_Objectives_ID (int HR_Objectives_ID)
	{
		if (HR_Objectives_ID < 1) 
			set_Value (COLUMNNAME_HR_Objectives_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Objectives_ID, Integer.valueOf(HR_Objectives_ID));
	}

	/** Get Objectives.
		@return Objectives	  */
	public int getHR_Objectives_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Objectives_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Performance Evaluation.
		@param HR_PerformanceEvaluation_ID Performance Evaluation	  */
	public void setHR_PerformanceEvaluation_ID (int HR_PerformanceEvaluation_ID)
	{
		if (HR_PerformanceEvaluation_ID < 1)
			 throw new IllegalArgumentException ("HR_PerformanceEvaluation_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_HR_PerformanceEvaluation_ID, Integer.valueOf(HR_PerformanceEvaluation_ID));
	}

	/** Get Performance Evaluation.
		@return Performance Evaluation	  */
	public int getHR_PerformanceEvaluation_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_PerformanceEvaluation_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Increment Amount.
		@param IncrementAmount Increment Amount	  */
	public void setIncrementAmount (BigDecimal IncrementAmount)
	{
		set_Value (COLUMNNAME_IncrementAmount, IncrementAmount);
	}

	/** Get Increment Amount.
		@return Increment Amount	  */
	public BigDecimal getIncrementAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_IncrementAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set IsExceedsJob.
		@param IsExceedsJob IsExceedsJob	  */
	public void setIsExceedsJob (boolean IsExceedsJob)
	{
		set_Value (COLUMNNAME_IsExceedsJob, Boolean.valueOf(IsExceedsJob));
	}

	/** Get IsExceedsJob.
		@return IsExceedsJob	  */
	public boolean isExceedsJob () 
	{
		Object oo = get_Value(COLUMNNAME_IsExceedsJob);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set IsInadequate.
		@param IsInadequate IsInadequate	  */
	public void setIsInadequate (boolean IsInadequate)
	{
		set_Value (COLUMNNAME_IsInadequate, Boolean.valueOf(IsInadequate));
	}

	/** Get IsInadequate.
		@return IsInadequate	  */
	public boolean isInadequate () 
	{
		Object oo = get_Value(COLUMNNAME_IsInadequate);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set IsMeetsJob.
		@param IsMeetsJob IsMeetsJob	  */
	public void setIsMeetsJob (boolean IsMeetsJob)
	{
		set_Value (COLUMNNAME_IsMeetsJob, Boolean.valueOf(IsMeetsJob));
	}

	/** Get IsMeetsJob.
		@return IsMeetsJob	  */
	public boolean isMeetsJob () 
	{
		Object oo = get_Value(COLUMNNAME_IsMeetsJob);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set IsMeetsMostJob.
		@param IsMeetsMostJob IsMeetsMostJob	  */
	public void setIsMeetsMostJob (boolean IsMeetsMostJob)
	{
		set_Value (COLUMNNAME_IsMeetsMostJob, Boolean.valueOf(IsMeetsMostJob));
	}

	/** Get IsMeetsMostJob.
		@return IsMeetsMostJob	  */
	public boolean isMeetsMostJob () 
	{
		Object oo = get_Value(COLUMNNAME_IsMeetsMostJob);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set IsNeedsImp.
		@param IsNeedsImp IsNeedsImp	  */
	public void setIsNeedsImp (boolean IsNeedsImp)
	{
		set_Value (COLUMNNAME_IsNeedsImp, Boolean.valueOf(IsNeedsImp));
	}

	/** Get IsNeedsImp.
		@return IsNeedsImp	  */
	public boolean isNeedsImp () 
	{
		Object oo = get_Value(COLUMNNAME_IsNeedsImp);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** JobKnowledge AD_Reference_ID=1000033 */
	public static final int JOBKNOWLEDGE_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String JOBKNOWLEDGE_Average = "1";
	/** Good = 2 */
	public static final String JOBKNOWLEDGE_Good = "2";
	/** Excellent = 3 */
	public static final String JOBKNOWLEDGE_Excellent = "3";
	/** Set Job Knowledge.
		@param JobKnowledge Job Knowledge	  */
	public void setJobKnowledge (String JobKnowledge)
	{
		if (JobKnowledge == null) throw new IllegalArgumentException ("JobKnowledge is mandatory");
		if (JobKnowledge.equals("1") || JobKnowledge.equals("2") || JobKnowledge.equals("3")); else throw new IllegalArgumentException ("JobKnowledge Invalid value - " + JobKnowledge + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (JobKnowledge.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			JobKnowledge = JobKnowledge.substring(0, 5);
		}
		set_Value (COLUMNNAME_JobKnowledge, JobKnowledge);
	}

	/** Get Job Knowledge.
		@return Job Knowledge	  */
	public String getJobKnowledge () 
	{
		return (String)get_Value(COLUMNNAME_JobKnowledge);
	}

	/** Set Job Knowledge comment.
		@param JobKnowledgeComment 
		Additional comments or remarks concerning the location
	  */
	public void setJobKnowledgeComment (String JobKnowledgeComment)
	{

		if (JobKnowledgeComment != null && JobKnowledgeComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			JobKnowledgeComment = JobKnowledgeComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_JobKnowledgeComment, JobKnowledgeComment);
	}

	/** Get Job Knowledge comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getJobKnowledgeComment () 
	{
		return (String)get_Value(COLUMNNAME_JobKnowledgeComment);
	}

	/** Judgment AD_Reference_ID=1000033 */
	public static final int JUDGMENT_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String JUDGMENT_Average = "1";
	/** Good = 2 */
	public static final String JUDGMENT_Good = "2";
	/** Excellent = 3 */
	public static final String JUDGMENT_Excellent = "3";
	/** Set Judgment.
		@param Judgment 
		Judgment
	  */
	public void setJudgment (String Judgment)
	{
		if (Judgment == null) throw new IllegalArgumentException ("Judgment is mandatory");
		if (Judgment.equals("1") || Judgment.equals("2") || Judgment.equals("3")); else throw new IllegalArgumentException ("Judgment Invalid value - " + Judgment + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (Judgment.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Judgment = Judgment.substring(0, 5);
		}
		set_Value (COLUMNNAME_Judgment, Judgment);
	}

	/** Get Judgment.
		@return Judgment
	  */
	public String getJudgment () 
	{
		return (String)get_Value(COLUMNNAME_Judgment);
	}

	/** Set Judgment comment.
		@param JudgmentComment 
		Additional comments or remarks concerning the location
	  */
	public void setJudgmentComment (String JudgmentComment)
	{

		if (JudgmentComment != null && JudgmentComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			JudgmentComment = JudgmentComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_JudgmentComment, JudgmentComment);
	}

	/** Get Judgment comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getJudgmentComment () 
	{
		return (String)get_Value(COLUMNNAME_JudgmentComment);
	}

	/** Planning AD_Reference_ID=1000033 */
	public static final int PLANNING_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String PLANNING_Average = "1";
	/** Good = 2 */
	public static final String PLANNING_Good = "2";
	/** Excellent = 3 */
	public static final String PLANNING_Excellent = "3";
	/** Set Planning.
		@param Planning Planning	  */
	public void setPlanning (String Planning)
	{
		if (Planning == null) throw new IllegalArgumentException ("Planning is mandatory");
		if (Planning.equals("1") || Planning.equals("2") || Planning.equals("3")); else throw new IllegalArgumentException ("Planning Invalid value - " + Planning + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (Planning.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Planning = Planning.substring(0, 5);
		}
		set_Value (COLUMNNAME_Planning, Planning);
	}

	/** Get Planning.
		@return Planning	  */
	public String getPlanning () 
	{
		return (String)get_Value(COLUMNNAME_Planning);
	}

	/** Set Planning comment.
		@param PlanningComment 
		Additional comments or remarks concerning the location
	  */
	public void setPlanningComment (String PlanningComment)
	{

		if (PlanningComment != null && PlanningComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			PlanningComment = PlanningComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_PlanningComment, PlanningComment);
	}

	/** Get Planning comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getPlanningComment () 
	{
		return (String)get_Value(COLUMNNAME_PlanningComment);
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

	/** Set Quality comment.
		@param QualityComment 
		Additional comments or remarks concerning the location
	  */
	public void setQualityComment (String QualityComment)
	{

		if (QualityComment != null && QualityComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			QualityComment = QualityComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_QualityComment, QualityComment);
	}

	/** Get Quality comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getQualityComment () 
	{
		return (String)get_Value(COLUMNNAME_QualityComment);
	}

	/** QualityRating AD_Reference_ID=1000033 */
	public static final int QUALITYRATING_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String QUALITYRATING_Average = "1";
	/** Good = 2 */
	public static final String QUALITYRATING_Good = "2";
	/** Excellent = 3 */
	public static final String QUALITYRATING_Excellent = "3";
	/** Set Quality Rating.
		@param QualityRating 
		Method for rating vendors
	  */
	public void setQualityRating (String QualityRating)
	{
		if (QualityRating == null) throw new IllegalArgumentException ("QualityRating is mandatory");
		if (QualityRating.equals("1") || QualityRating.equals("2") || QualityRating.equals("3")); else throw new IllegalArgumentException ("QualityRating Invalid value - " + QualityRating + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (QualityRating.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			QualityRating = QualityRating.substring(0, 5);
		}
		set_Value (COLUMNNAME_QualityRating, QualityRating);
	}

	/** Get Quality Rating.
		@return Method for rating vendors
	  */
	public String getQualityRating () 
	{
		return (String)get_Value(COLUMNNAME_QualityRating);
	}

	/** quantity AD_Reference_ID=1000033 */
	public static final int QUANTITY_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String QUANTITY_Average = "1";
	/** Good = 2 */
	public static final String QUANTITY_Good = "2";
	/** Excellent = 3 */
	public static final String QUANTITY_Excellent = "3";
	/** Set quantity.
		@param quantity quantity	  */
	public void setquantity (String quantity)
	{
		if (quantity == null) throw new IllegalArgumentException ("quantity is mandatory");
		if (quantity.equals("1") || quantity.equals("2") || quantity.equals("3")); else throw new IllegalArgumentException ("quantity Invalid value - " + quantity + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (quantity.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			quantity = quantity.substring(0, 5);
		}
		set_Value (COLUMNNAME_quantity, quantity);
	}

	/** Get quantity.
		@return quantity	  */
	public String getquantity () 
	{
		return (String)get_Value(COLUMNNAME_quantity);
	}

	/** Set quantity comment.
		@param quantityComment 
		Additional comments or remarks concerning the location
	  */
	public void setquantityComment (String quantityComment)
	{

		if (quantityComment != null && quantityComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			quantityComment = quantityComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_quantityComment, quantityComment);
	}

	/** Get quantity comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getquantityComment () 
	{
		return (String)get_Value(COLUMNNAME_quantityComment);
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

	/** Set SupervisorComments.
		@param SupervisorComments 
		Comments or additional information
	  */
	public void setSupervisorComments (String SupervisorComments)
	{

		if (SupervisorComments != null && SupervisorComments.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			SupervisorComments = SupervisorComments.substring(0, 200);
		}
		set_Value (COLUMNNAME_SupervisorComments, SupervisorComments);
	}

	/** Get SupervisorComments.
		@return Comments or additional information
	  */
	public String getSupervisorComments () 
	{
		return (String)get_Value(COLUMNNAME_SupervisorComments);
	}

	/** Supervisory AD_Reference_ID=1000033 */
	public static final int SUPERVISORY_AD_Reference_ID=1000033;
	/** Average = 1 */
	public static final String SUPERVISORY_Average = "1";
	/** Good = 2 */
	public static final String SUPERVISORY_Good = "2";
	/** Excellent = 3 */
	public static final String SUPERVISORY_Excellent = "3";
	/** Set Supervisory.
		@param Supervisory Supervisory	  */
	public void setSupervisory (String Supervisory)
	{
		if (Supervisory == null) throw new IllegalArgumentException ("Supervisory is mandatory");
		if (Supervisory.equals("1") || Supervisory.equals("2") || Supervisory.equals("3")); else throw new IllegalArgumentException ("Supervisory Invalid value - " + Supervisory + " - Reference_ID=1000033 - 1 - 2 - 3");
		if (Supervisory.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Supervisory = Supervisory.substring(0, 5);
		}
		set_Value (COLUMNNAME_Supervisory, Supervisory);
	}

	/** Get Supervisory.
		@return Supervisory	  */
	public String getSupervisory () 
	{
		return (String)get_Value(COLUMNNAME_Supervisory);
	}

	/** Set Supervisory comment.
		@param SupervisoryComment 
		Additional comments or remarks concerning the location
	  */
	public void setSupervisoryComment (String SupervisoryComment)
	{

		if (SupervisoryComment != null && SupervisoryComment.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			SupervisoryComment = SupervisoryComment.substring(0, 100);
		}
		set_Value (COLUMNNAME_SupervisoryComment, SupervisoryComment);
	}

	/** Get Supervisory comment.
		@return Additional comments or remarks concerning the location
	  */
	public String getSupervisoryComment () 
	{
		return (String)get_Value(COLUMNNAME_SupervisoryComment);
	}

	/** Set Total Quantity.
		@param TotalQty 
		Total Quantity
	  */
	public void setTotalQty (BigDecimal TotalQty)
	{
		set_Value (COLUMNNAME_TotalQty, TotalQty);
	}

	/** Get Total Quantity.
		@return Total Quantity
	  */
	public BigDecimal getTotalQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalQty);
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

		if (Value != null && Value.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
		}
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