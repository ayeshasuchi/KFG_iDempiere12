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
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for HR_Attendance
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_HR_Attendance extends PO implements I_HR_Attendance, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_HR_Attendance (Properties ctx, int HR_Attendance_ID, String trxName)
    {
      super (ctx, HR_Attendance_ID, trxName);
      /** if (HR_Attendance_ID == 0)
        {
			setHR_Attendance_ID (0);
			setHR_Employee_ID (0);
			setHR_Period_ID (0);
			setProcessed (false);
// N
        } */
    }

    /** Load Constructor */
    public X_HR_Attendance (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_HR_Attendance[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Annual Leave.
		@param AnnualLeave Annual Leave	  */
	public void setAnnualLeave (BigDecimal AnnualLeave)
	{
		set_Value (COLUMNNAME_AnnualLeave, AnnualLeave);
	}

	/** Get Annual Leave.
		@return Annual Leave	  */
	public BigDecimal getAnnualLeave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AnnualLeave);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
	}

	/** Set Casual Leave.
		@param CasualLeave Casual Leave	  */
	public void setCasualLeave (BigDecimal CasualLeave)
	{
		set_Value (COLUMNNAME_CasualLeave, CasualLeave);
	}

	/** Get Casual Leave.
		@return Casual Leave	  */
	public BigDecimal getCasualLeave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CasualLeave);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
	}

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{

		if (Description != null && Description.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			Description = Description.substring(0, 255);
		}
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set Festival Holiday.
		@param FestivalHoliday Festival Holiday	  */
	public void setFestivalHoliday (BigDecimal FestivalHoliday)
	{
		set_Value (COLUMNNAME_FestivalHoliday, FestivalHoliday);
	}

	/** Get Festival Holiday.
		@return Festival Holiday	  */
	public BigDecimal getFestivalHoliday () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FestivalHoliday);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
	}

	/** Set Employee Attendance.
		@param HR_Attendance_ID Employee Attendance	  */
	public void setHR_Attendance_ID (int HR_Attendance_ID)
	{
		if (HR_Attendance_ID < 1)
			 throw new IllegalArgumentException ("HR_Attendance_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_HR_Attendance_ID, Integer.valueOf(HR_Attendance_ID));
	}

	/** Get Employee Attendance.
		@return Employee Attendance	  */
	public int getHR_Attendance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Attendance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** HR_Period_ID AD_Reference_ID=1000001 */
	public static final int HR_PERIOD_ID_AD_Reference_ID=1000001;
	/** Set Payroll Period.
		@param HR_Period_ID Payroll Period	  */
	public void setHR_Period_ID (int HR_Period_ID)
	{
		if (HR_Period_ID < 1)
			 throw new IllegalArgumentException ("HR_Period_ID is mandatory.");
		set_Value (COLUMNNAME_HR_Period_ID, Integer.valueOf(HR_Period_ID));
	}

	/** Get Payroll Period.
		@return Payroll Period	  */
	public int getHR_Period_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Period_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** HR_Satisfaction_Grade AD_Reference_ID=1000004 */
	public static final int HR_SATISFACTION_GRADE_AD_Reference_ID=1000004;
	/** A = A */
	public static final String HR_SATISFACTION_GRADE_A = "A";
	/** B = B */
	public static final String HR_SATISFACTION_GRADE_B = "B";
	/** C = C */
	public static final String HR_SATISFACTION_GRADE_C = "C";
	/** D = D */
	public static final String HR_SATISFACTION_GRADE_D = "D";
	/** Set Employee Satisfaction Grade.
		@param HR_Satisfaction_Grade 
		Employee Satisfaction Grade
	  */
	public void setHR_Satisfaction_Grade (String HR_Satisfaction_Grade)
	{

		if (HR_Satisfaction_Grade == null || HR_Satisfaction_Grade.equals("A") || HR_Satisfaction_Grade.equals("B") || HR_Satisfaction_Grade.equals("C") || HR_Satisfaction_Grade.equals("D")); else throw new IllegalArgumentException ("HR_Satisfaction_Grade Invalid value - " + HR_Satisfaction_Grade + " - Reference_ID=1000004 - A - B - C - D");
		if (HR_Satisfaction_Grade != null && HR_Satisfaction_Grade.length() > 1)
		{
			log.warning("Length > 1 - truncated");
			HR_Satisfaction_Grade = HR_Satisfaction_Grade.substring(0, 1);
		}
		set_Value (COLUMNNAME_HR_Satisfaction_Grade, HR_Satisfaction_Grade);
	}

	/** Get Employee Satisfaction Grade.
		@return Employee Satisfaction Grade
	  */
	public String getHR_Satisfaction_Grade () 
	{
		return (String)get_Value(COLUMNNAME_HR_Satisfaction_Grade);
	}

	/** HR_Status AD_Reference_ID=1000002 */
	public static final int HR_STATUS_AD_Reference_ID=1000002;
	/** Absent = A */
	public static final String HR_STATUS_Absent = "A";
	/** Leave = L */
	public static final String HR_STATUS_Leave = "L";
	/** Present = P */
	public static final String HR_STATUS_Present = "P";
	/** Set HR_Status.
		@param HR_Status 
		HR_Status
	  */
	public void setHR_Status (String HR_Status)
	{

		if (HR_Status == null || HR_Status.equals("A") || HR_Status.equals("L") || HR_Status.equals("P")); else throw new IllegalArgumentException ("HR_Status Invalid value - " + HR_Status + " - Reference_ID=1000002 - A - L - P");
		if (HR_Status != null && HR_Status.length() > 1)
		{
			log.warning("Length > 1 - truncated");
			HR_Status = HR_Status.substring(0, 1);
		}
		set_Value (COLUMNNAME_HR_Status, HR_Status);
	}

	/** Get HR_Status.
		@return HR_Status
	  */
	public String getHR_Status () 
	{
		return (String)get_Value(COLUMNNAME_HR_Status);
	}

	/** Set Medical Leave.
		@param MedicalLeave Medical Leave	  */
	public void setMedicalLeave (BigDecimal MedicalLeave)
	{
		set_Value (COLUMNNAME_MedicalLeave, MedicalLeave);
	}

	/** Get Medical Leave.
		@return Medical Leave	  */
	public BigDecimal getMedicalLeave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MedicalLeave);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
	}

	/** Set Other Leave (Paid).
		@param OtherLeave1 Other Leave (Paid)	  */
	public void setOtherLeave1 (BigDecimal OtherLeave1)
	{
		set_Value (COLUMNNAME_OtherLeave1, OtherLeave1);
	}

	/** Get Other Leave (Paid).
		@return Other Leave (Paid)	  */
	public BigDecimal getOtherLeave1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_OtherLeave1);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
	}

	/** Set Other Leave (Unpaid).
		@param OtherLeave2 Other Leave (Unpaid)	  */
	public void setOtherLeave2 (BigDecimal OtherLeave2)
	{
		set_Value (COLUMNNAME_OtherLeave2, OtherLeave2);
	}

	/** Get Other Leave (Unpaid).
		@return Other Leave (Unpaid)	  */
	public BigDecimal getOtherLeave2 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_OtherLeave2);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
	}

	/** Set Present Days of Employee.
		@param Present Present Days of Employee	  */
	public void setPresent (BigDecimal Present)
	{
		set_Value (COLUMNNAME_Present, Present);
	}

	/** Get Present Days of Employee.
		@return Present Days of Employee	  */
	public BigDecimal getPresent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Present);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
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

	/** Status AD_Reference_ID=1000020 */
	public static final int STATUS_AD_Reference_ID=1000020;
	/** Name Change = NC */
	public static final String STATUS_NameChange = "NC";
	/** Designation Change = SC */
	public static final String STATUS_DesignationChange = "SC";
	/** Department Change = PC */
	public static final String STATUS_DepartmentChange = "PC";
	/** Terminated = TM */
	public static final String STATUS_Terminated = "TM";
	/** Resigned = RN */
	public static final String STATUS_Resigned = "RN";
	/** Long Term Absence = LA */
	public static final String STATUS_LongTermAbsence = "LA";
	/** Transferred = TF */
	public static final String STATUS_Transferred = "TF";
	/** Suspended = SP */
	public static final String STATUS_Suspended = "SP";
	/** Set Status.
		@param Status 
		Please give the details of this employee in the description.
	  */
	public void setStatus (String Status)
	{

		if (Status == null || Status.equals("NC") || Status.equals("SC") || Status.equals("PC") || Status.equals("TM") || Status.equals("RN") || Status.equals("LA") || Status.equals("TF") || Status.equals("SP")); else throw new IllegalArgumentException ("Status Invalid value - " + Status + " - Reference_ID=1000020 - NC - SC - PC - TM - RN - LA - TF - SP");
		if (Status != null && Status.length() > 2)
		{
			log.warning("Length > 2 - truncated");
			Status = Status.substring(0, 2);
		}
		set_Value (COLUMNNAME_Status, Status);
	}

	/** Get Status.
		@return Please give the details of this employee in the description.
	  */
	public String getStatus () 
	{
		return (String)get_Value(COLUMNNAME_Status);
	}

	/** Set Unauthorized Absent.
		@param UnauthorizedAbsent Unauthorized Absent	  */
	public void setUnauthorizedAbsent (BigDecimal UnauthorizedAbsent)
	{
		set_Value (COLUMNNAME_UnauthorizedAbsent, UnauthorizedAbsent);
	}

	/** Get Unauthorized Absent.
		@return Unauthorized Absent	  */
	public BigDecimal getUnauthorizedAbsent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_UnauthorizedAbsent);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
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

	/** Set Weekly Holiday.
		@param WeeklyHoliday Weekly Holiday	  */
	public void setWeeklyHoliday (BigDecimal WeeklyHoliday)
	{
		set_Value (COLUMNNAME_WeeklyHoliday, WeeklyHoliday);
	}

	/** Get Weekly Holiday.
		@return Weekly Holiday	  */
	public BigDecimal getWeeklyHoliday () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_WeeklyHoliday);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
	}

        	
	/** Set Maternity Leave.
	@param Maternity Leave	  */
	public void setMaternityLeave (BigDecimal MaternityLeave)
	{
		set_Value (COLUMNNAME_MaternityLeave, MaternityLeave);
	} 
	
	/** Get Maternity Leave.
		@return Maternity Leave	  */
	public BigDecimal getMaternityLeave () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MaternityLeave);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
	} 
///added by shyamal on 02-02-2020
	/** Set WorkonFH.*/
	public void setWorkonFH (BigDecimal WorkonFH)
	{
		set_Value (COLUMNNAME_WorkonFH, WorkonFH);
	}

	/** Get WorkonFH.
		@return WorkonFH	  */
	public BigDecimal getWorkonFH () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_WorkonFH);
		if (bd == null || bd.compareTo(Env.ZERO)<0)
			 return Env.ZERO;
		return bd;
	}
	
	/*
	 * by ayesha for totalday @19Nov2023@
	 */

	/** Set Day.
		@param Day Day	  */
	public void setDay (BigDecimal Day)
	{
		set_Value (COLUMNNAME_Day, Day);
	}

	/** Get Day.
		@return Day	  */
	public BigDecimal getDay () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Day);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	//end
}
