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
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for HR_Attendance
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_HR_Attendance 
{

    /** TableName=HR_Attendance */
    public static final String Table_Name = "HR_Attendance";

    /** AD_Table_ID=1000012 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AnnualLeave */
    public static final String COLUMNNAME_AnnualLeave = "AnnualLeave";

	/** Set Annual Leave	  */
	public void setAnnualLeave (BigDecimal AnnualLeave);

	/** Get Annual Leave	  */
	public BigDecimal getAnnualLeave();

    /** Column name CasualLeave */
    public static final String COLUMNNAME_CasualLeave = "CasualLeave";

	/** Set Casual Leave	  */
	public void setCasualLeave (BigDecimal CasualLeave);

	/** Get Casual Leave	  */
	public BigDecimal getCasualLeave();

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

    /** Column name FestivalHoliday */
    public static final String COLUMNNAME_FestivalHoliday = "FestivalHoliday";

	/** Set Festival Holiday	  */
	public void setFestivalHoliday (BigDecimal FestivalHoliday);

	/** Get Festival Holiday	  */
	public BigDecimal getFestivalHoliday();

    /** Column name HR_Attendance_ID */
    public static final String COLUMNNAME_HR_Attendance_ID = "HR_Attendance_ID";

	/** Set Employee Attendance	  */
	public void setHR_Attendance_ID (int HR_Attendance_ID);

	/** Get Employee Attendance	  */
	public int getHR_Attendance_ID();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception;

    /** Column name HR_Period_ID */
    public static final String COLUMNNAME_HR_Period_ID = "HR_Period_ID";

	/** Set Payroll Period	  */
	public void setHR_Period_ID (int HR_Period_ID);

	/** Get Payroll Period	  */
	public int getHR_Period_ID();

    /** Column name HR_Satisfaction_Grade */
    public static final String COLUMNNAME_HR_Satisfaction_Grade = "HR_Satisfaction_Grade";

	/** Set Employee Satisfaction Grade.
	  * Employee Satisfaction Grade
	  */
	public void setHR_Satisfaction_Grade (String HR_Satisfaction_Grade);

	/** Get Employee Satisfaction Grade.
	  * Employee Satisfaction Grade
	  */
	public String getHR_Satisfaction_Grade();

    /** Column name HR_Status */
    public static final String COLUMNNAME_HR_Status = "HR_Status";

	/** Set HR_Status.
	  * HR_Status
	  */
	public void setHR_Status (String HR_Status);

	/** Get HR_Status.
	  * HR_Status
	  */
	public String getHR_Status();

    /** Column name MedicalLeave */
    public static final String COLUMNNAME_MedicalLeave = "MedicalLeave";

	/** Set Medical Leave	  */
	public void setMedicalLeave (BigDecimal MedicalLeave);

	/** Get Medical Leave	  */
	public BigDecimal getMedicalLeave();

    /** Column name OtherLeave1 */
    public static final String COLUMNNAME_OtherLeave1 = "OtherLeave1";

	/** Set Other Leave (Paid)	  */
	public void setOtherLeave1 (BigDecimal OtherLeave1);

	/** Get Other Leave (Paid)	  */
	public BigDecimal getOtherLeave1();

    /** Column name OtherLeave2 */
    public static final String COLUMNNAME_OtherLeave2 = "OtherLeave2";

	/** Set Other Leave (Unpaid)	  */
	public void setOtherLeave2 (BigDecimal OtherLeave2);

	/** Get Other Leave (Unpaid)	  */
	public BigDecimal getOtherLeave2();

    /** Column name Present */
    public static final String COLUMNNAME_Present = "Present";

	/** Set Present Days of Employee	  */
	public void setPresent (BigDecimal Present);

	/** Get Present Days of Employee	  */
	public BigDecimal getPresent();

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

    /** Column name Status */
    public static final String COLUMNNAME_Status = "Status";

	/** Set Status.
	  * Please give the details of this employee in the description.
	  */
	public void setStatus (String Status);

	/** Get Status.
	  * Please give the details of this employee in the description.
	  */
	public String getStatus();

    /** Column name UnauthorizedAbsent */
    public static final String COLUMNNAME_UnauthorizedAbsent = "UnauthorizedAbsent";

	/** Set Unauthorized Absent	  */
	public void setUnauthorizedAbsent (BigDecimal UnauthorizedAbsent);

	/** Get Unauthorized Absent	  */
	public BigDecimal getUnauthorizedAbsent();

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

    /** Column name WeeklyHoliday */
    public static final String COLUMNNAME_WeeklyHoliday = "WeeklyHoliday";

	/** Set Weekly Holiday	  */
	public void setWeeklyHoliday (BigDecimal WeeklyHoliday);

	/** Get Weekly Holiday	  */
	public BigDecimal getWeeklyHoliday();
    /** Column name MaternityLeave */
     public static final String COLUMNNAME_MaternityLeave = "MaternityLeave";

	/** Set Maternity Leave	  */
	public void setMaternityLeave (BigDecimal MaternityLeave);

	/** Get Maternity Leave	  */
	public BigDecimal getMaternityLeave(); 

    ///shyamal added on 02-02-2020
	 /** Column name WorkonFH */
    public static final String COLUMNNAME_WorkonFH = "WorkonFH";

	/** Set WorkonFH  */
	public void setWorkonFH (BigDecimal WorkonFH);

	/** Get WorkonFH	  */
	public BigDecimal getWorkonFH();
	
	/*
	 * by ayesha for totalday @19Nov2023@
	 */

    /** Column name Day */
    public static final String COLUMNNAME_Day = "Day";

	/** Set Day	  */
	public void setDay (BigDecimal Day);

	/** Get Day	  */
	public BigDecimal getDay();
	//end

}
