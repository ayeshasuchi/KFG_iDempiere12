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
/** Generated Model for T_ICRegulatory_Registers
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ICRegulatory_Registers extends PO implements I_T_ICRegulatory_Registers, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230118L;

    /** Standard Constructor */
    public X_T_ICRegulatory_Registers (Properties ctx, int T_ICRegulatory_Registers_ID, String trxName)
    {
      super (ctx, T_ICRegulatory_Registers_ID, trxName);
      /** if (T_ICRegulatory_Registers_ID == 0)
        {
			setT_ICRegulatory_Registers_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ICRegulatory_Registers (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ICRegulatory_Registers[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Set Expired Date.
		@param expired_date Expired Date	  */
	public void setexpired_date (Timestamp expired_date)
	{
		set_Value (COLUMNNAME_expired_date, expired_date);
	}

	/** Get Expired Date.
		@return Expired Date	  */
	public Timestamp getexpired_date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_expired_date);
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

	/** No = N */
	public static final String REGISTERS_KEEPING_No = "N";
	/** Not Applicable = NA */
	public static final String REGISTERS_KEEPING_NotApplicable = "NA";
	/** Yes = Y */
	public static final String REGISTERS_KEEPING_Yes = "Y";
	/** On Processed = OP */
	public static final String REGISTERS_KEEPING_OnProcessed = "OP";
	/** Set Registers Keeping.
		@param registers_keeping Registers Keeping	  */
	public void setregisters_keeping (String registers_keeping)
	{

		set_Value (COLUMNNAME_registers_keeping, registers_keeping);
	}

	/** Get Registers Keeping.
		@return Registers Keeping	  */
	public String getregisters_keeping () 
	{
		return (String)get_Value(COLUMNNAME_registers_keeping);
	}

	/** Leave Register = Leave Register */
	public static final String REGISTERS_NAME_LeaveRegister = "Leave Register";
	/** Compensatory Leave Register = Compensatory Leave Register */
	public static final String REGISTERS_NAME_CompensatoryLeaveRegister = "Compensatory Leave Register";
	/** OT Hour Calculation & Daily Attendance & OT Register = OT Hour Calculation & Daily Attendance & OT Register */
	public static final String REGISTERS_NAME_OTHourCalculationDailyAttendanceOTRegister = "OT Hour Calculation & Daily Attendance & OT Register";
	/** Wage Register = Wage Register */
	public static final String REGISTERS_NAME_WageRegister = "Wage Register";
	/** Safety Record Book = Safety Record Book */
	public static final String REGISTERS_NAME_SafetyRecordBook = "Safety Record Book";
	/** Worker Register = Worker Register */
	public static final String REGISTERS_NAME_WorkerRegister = "Worker Register";
	/** Fine Collection Register = Fine Collection Register */
	public static final String REGISTERS_NAME_FineCollectionRegister = "Fine Collection Register";
	/** Pregnancy Notice before and after delivery (if applicable) = Pregnancy Notice before and after delivery (if applicable) */
	public static final String REGISTERS_NAME_PregnancyNoticeBeforeAndAfterDeliveryIfApplicable = "Pregnancy Notice before and after delivery (if applicable)";
	/** Maternity benefit payment Register (if applicable) = Maternity benefit payment Register (if applicable) */
	public static final String REGISTERS_NAME_MaternityBenefitPaymentRegisterIfApplicable = "Maternity benefit payment Register (if applicable)";
	/** Fire Fighting,Rescue Team & FirstAID Team formation Register = Fire Fighting,Rescue Team & FirstAID Team formation Register */
	public static final String REGISTERS_NAME_FireFightingRescueTeamFirstAIDTeamFormationRegister = "Fire Fighting,Rescue Team & FirstAID Team formation Register";
	/** Fire Drill in every six months and register (if applicable) = Fire Drill in every six months and register (if applicable) */
	public static final String REGISTERS_NAME_FireDrillInEverySixMonthsAndRegisterIfApplicable = "Fire Drill in every six months and register (if applicable)";
	/** Personal Protective equipment register = Personal Protective equipment register */
	public static final String REGISTERS_NAME_PersonalProtectiveEquipmentRegister = "Personal Protective equipment register";
	/** Accidental Notice & Final Report of Accident (if applicable) = Accidental Notice & Final Report of Accident (if applicable) */
	public static final String REGISTERS_NAME_AccidentalNoticeFinalReportOfAccidentIfApplicable = "Accidental Notice & Final Report of Accident (if applicable)";
	/** Dangerous Accident/Matter Notice (if applicable) = Dangerous Accident/Matter Notice (if applicable) */
	public static final String REGISTERS_NAME_DangerousAccidentMatterNoticeIfApplicable = "Dangerous Accident/Matter Notice (if applicable)";
	/** Register of accident and dangerous incident = Register of accident and dangerous incident */
	public static final String REGISTERS_NAME_RegisterOfAccidentAndDangerousIncident = "Register of accident and dangerous incident";
	/** Acknowledgment of female worker to work at night after 10 PM = Acknowledgment of female worker to work at night after 10 PM */
	public static final String REGISTERS_NAME_AcknowledgmentOfFemaleWorkerToWorkAtNightAfter10PM = "Acknowledgment of female worker to work at night after 10 PM";
	/** Register of deducting wages for damage = Register of deducting wages for damage */
	public static final String REGISTERS_NAME_RegisterOfDeductingWagesForDamage = "Register of deducting wages for damage";
	/** Yearly & Half Yearly Return submission = Yearly & Half Yearly Return submission */
	public static final String REGISTERS_NAME_YearlyHalfYearlyReturnSubmission = "Yearly & Half Yearly Return submission";
	/** Safety Committee Formation (if applicable) = Safety Committee Formation (if applicable) */
	public static final String REGISTERS_NAME_SafetyCommitteeFormationIfApplicable = "Safety Committee Formation (if applicable)";
	/** Display of Abstract of the BLA-2006 & BLR-2015 = Display of Abstract of the BLA-2006 & BLR-2015 */
	public static final String REGISTERS_NAME_DisplayOfAbstractOfTheBLA_2006BLR_2015 = "Display of Abstract of the BLA-2006 & BLR-2015";
	/** Address of concern office of the DIFE should be displayed = Address of concern office of the DIFE should be displayed */
	public static final String REGISTERS_NAME_AddressOfConcernOfficeOfTheDIFEShouldBeDisplayed = "Address of concern office of the DIFE should be displayed";
	/** First Aid Box = First Aid Box */
	public static final String REGISTERS_NAME_FirstAidBox = "First Aid Box";
	/** Appointment Letter = Appointment Letter */
	public static final String REGISTERS_NAME_AppointmentLetter = "Appointment Letter";
	/** ID card = ID card */
	public static final String REGISTERS_NAME_IDCard = "ID card";
	/** Service Book for permanent worker = Service Book for permanent worker */
	public static final String REGISTERS_NAME_ServiceBookForPermanentWorker = "Service Book for permanent worker";
	/** Appointment letter, ID card & service book issue register = Appointment letter, ID card & service book issue register */
	public static final String REGISTERS_NAME_AppointmentLetterIDCardServiceBookIssueRegister = "Appointment letter, ID card & service book issue register";
	/** Approved Notice of working hour for adult worker from DIFE = Approved Notice of working hour for adult worker from DIFE */
	public static final String REGISTERS_NAME_ApprovedNoticeOfWorkingHourForAdultWorkerFromDIFE = "Approved Notice of working hour for adult worker from DIFE";
	/** Nomination Form = Nomination Form */
	public static final String REGISTERS_NAME_NominationForm = "Nomination Form";
	/** Approved layout Plan from DIFE = Approved layout Plan from DIFE */
	public static final String REGISTERS_NAME_ApprovedLayoutPlanFromDIFE = "Approved layout Plan from DIFE";
	/** Set Registers Name.
		@param registers_name Registers Name	  */
	public void setregisters_name (String registers_name)
	{

		set_Value (COLUMNNAME_registers_name, registers_name);
	}

	/** Get Registers Name.
		@return Registers Name	  */
	public String getregisters_name () 
	{
		return (String)get_Value(COLUMNNAME_registers_name);
	}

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

	public I_T_ICGeneral getT_ICGeneral() throws RuntimeException
    {
		return (I_T_ICGeneral)MTable.get(getCtx(), I_T_ICGeneral.Table_Name)
			.getPO(getT_ICGeneral_ID(), get_TrxName());	}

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

	/** Set T_ICRegulatory_Registers.
		@param T_ICRegulatory_Registers_ID T_ICRegulatory_Registers	  */
	public void setT_ICRegulatory_Registers_ID (int T_ICRegulatory_Registers_ID)
	{
		if (T_ICRegulatory_Registers_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICRegulatory_Registers_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICRegulatory_Registers_ID, Integer.valueOf(T_ICRegulatory_Registers_ID));
	}

	/** Get T_ICRegulatory_Registers.
		@return T_ICRegulatory_Registers	  */
	public int getT_ICRegulatory_Registers_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICRegulatory_Registers_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ICRegulatory_Registers_UU.
		@param T_ICRegulatory_Registers_UU T_ICRegulatory_Registers_UU	  */
	public void setT_ICRegulatory_Registers_UU (String T_ICRegulatory_Registers_UU)
	{
		set_Value (COLUMNNAME_T_ICRegulatory_Registers_UU, T_ICRegulatory_Registers_UU);
	}

	/** Get T_ICRegulatory_Registers_UU.
		@return T_ICRegulatory_Registers_UU	  */
	public String getT_ICRegulatory_Registers_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ICRegulatory_Registers_UU);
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