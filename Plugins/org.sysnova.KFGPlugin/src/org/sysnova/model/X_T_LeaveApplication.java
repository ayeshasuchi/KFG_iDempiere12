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

import org.compiere.util.KeyNamePair;

/**
 * Generated Model for T_LeaveApplication
 * 
 * @author Adempiere (generated)
 * @version Release 3.4.2s - $Id$
 */
public class X_T_LeaveApplication extends PO implements I_T_LeaveApplication,
		I_Persistent {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	/** Standard Constructor */
	public X_T_LeaveApplication(Properties ctx, int T_LeaveApplication_ID,
			String trxName) {
		super(ctx, T_LeaveApplication_ID, trxName);
		/**
		 * if (T_LeaveApplication_ID == 0) { setEmployee_Id (0);
		 * setHR_Department_ID (0); setHR_Employee_ID (0); setHR_Job_ID (0);
		 * setLeave_Type (null); setLeaving_From (new
		 * Timestamp(System.currentTimeMillis())); setLeaving_To (new
		 * Timestamp(System.currentTimeMillis())); setName (null); }
		 */
	}

	/** Load Constructor */
	public X_T_LeaveApplication(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * AccessLevel
	 * 
	 * @return 3 - Client - Org
	 */
	protected int get_AccessLevel() {
		return accessLevel.intValue();
	}

	/** Load Meta Data */
	protected POInfo initPO(Properties ctx) {
		POInfo poi = POInfo.getPOInfo(ctx, Table_ID, get_TrxName());
		return poi;
	}

	public String toString() {
		StringBuffer sb = new StringBuffer("X_T_LeaveApplication[").append(
				get_ID()).append("]");
		return sb.toString();
	}

	/**
	 * Set Contact_Address.
	 * 
	 * @param Contact_Address
	 *            Contact Address
	 */
	public void setContact_Address(String Contact_Address) {

		if (Contact_Address != null && Contact_Address.length() > 255) {
			log.warning("Length > 255 - truncated");
			Contact_Address = Contact_Address.substring(0, 255);
		}
		set_Value(COLUMNNAME_Contact_Address, Contact_Address);
	}

	/**
	 * Get Contact_Address.
	 * 
	 * @return Contact Address
	 */
	public String getContact_Address() {
		return (String) get_Value(COLUMNNAME_Contact_Address);
	}

	/**
	 * Set Date_of_Joning.
	 * 
	 * @param Date_of_Joning
	 *            Date of joning after leaving
	 */
	public void setDate_of_Joning(Timestamp Date_of_Joning) {
		set_Value(COLUMNNAME_Date_of_Joning, Date_of_Joning);
	}

	/**
	 * Get Date_of_Joning.
	 * 
	 * @return Date of joning after leaving
	 */
	public Timestamp getDate_of_Joning() {
		return (Timestamp) get_Value(COLUMNNAME_Date_of_Joning);
	}

	/**
	 * Set Description.
	 * 
	 * @param Description
	 *            Optional short description of the record
	 */
	public void setDescription(String Description) {

		if (Description != null && Description.length() > 255) {
			log.warning("Length > 255 - truncated");
			Description = Description.substring(0, 255);
		}
		set_Value(COLUMNNAME_Description, Description);
	}

	/**
	 * Get Description.
	 * 
	 * @return Optional short description of the record
	 */
	public String getDescription() {
		return (String) get_Value(COLUMNNAME_Description);
	}

	/**
	 * Set During_Leave_Period.
	 * 
	 * @param During_Leave_Period
	 *            During Leave Period
	 */
	public void setDuring_Leave_Period(String During_Leave_Period) {

		if (During_Leave_Period != null && During_Leave_Period.length() > 150) {
			log.warning("Length > 150 - truncated");
			During_Leave_Period = During_Leave_Period.substring(0, 150);
		}
		set_Value(COLUMNNAME_During_Leave_Period, During_Leave_Period);
	}

	/**
	 * Get During_Leave_Period.
	 * 
	 * @return During Leave Period
	 */
	public String getDuring_Leave_Period() {
		return (String) get_Value(COLUMNNAME_During_Leave_Period);
	}

	/**
	 * Set Employee_Id.
	 * 
	 * @param Employee_Id
	 *            employee id will insert this column
	 */
	/*
	 * public void setEmployee_Id(int Employee_Id) {
	 * set_Value(COLUMNNAME_Employee_Id, Integer.valueOf(Employee_Id)); }
	 * 
	 * /** Get Employee_Id.
	 * 
	 * @return employee id will insert this column
	 */
	/*
	 * public int getEmployee_Id() { Integer ii = (Integer)
	 * get_Value(COLUMNNAME_Employee_Id); if (ii == null) return 0; return
	 * ii.intValue(); }
	 */

	/**
	 * Set Comment/Help.
	 * 
	 * @param Help
	 *            Comment or Hint
	 */
	public void setHelp(String Help) {

		if (Help != null && Help.length() > 2000) {
			log.warning("Length > 2000 - truncated");
			Help = Help.substring(0, 2000);
		}
		set_Value(COLUMNNAME_Help, Help);
	}

	/**
	 * Get Comment/Help.
	 * 
	 * @return Comment or Hint
	 */
	public String getHelp() {
		return (String) get_Value(COLUMNNAME_Help);
	}

	public org.eevolution.model.I_HR_Department getHR_Department()
			throws Exception {
		Class<?> clazz = MTable
				.getClass(org.eevolution.model.I_HR_Department.Table_Name);
		org.eevolution.model.I_HR_Department result = null;
		try {
			Constructor<?> constructor = null;
			constructor = clazz.getDeclaredConstructor(new Class[] {
					Properties.class, int.class, String.class });
			result = (org.eevolution.model.I_HR_Department) constructor
					.newInstance(new Object[] { getCtx(),
							new Integer(getHR_Department_ID()), get_TrxName() });
		} catch (Exception e) {
			log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class="
					+ clazz, e);
			log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
			throw e;
		}
		return result;
	}

	/**
	 * Set Payroll Department.
	 * 
	 * @param HR_Department_ID
	 *            Payroll Department
	 */
	public void setHR_Department_ID(int HR_Department_ID) {
		if (HR_Department_ID < 1)
			throw new IllegalArgumentException("HR_Department_ID is mandatory.");
		set_Value(COLUMNNAME_HR_Department_ID,
				Integer.valueOf(HR_Department_ID));
	}

	/**
	 * Get Payroll Department.
	 * 
	 * @return Payroll Department
	 */
	public int getHR_Department_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_Department_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception {
		Class<?> clazz = MTable
				.getClass(org.eevolution.model.I_HR_Employee.Table_Name);
		org.eevolution.model.I_HR_Employee result = null;
		try {
			Constructor<?> constructor = null;
			constructor = clazz.getDeclaredConstructor(new Class[] {
					Properties.class, int.class, String.class });
			result = (org.eevolution.model.I_HR_Employee) constructor
					.newInstance(new Object[] { getCtx(),
							new Integer(getHR_Employee_ID()), get_TrxName() });
		} catch (Exception e) {
			log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class="
					+ clazz, e);
			log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
			throw e;
		}
		return result;
	}

	/**
	 * Set Payroll Employee.
	 * 
	 * @param HR_Employee_ID
	 *            Payroll Employee
	 */
	public void setHR_Employee_ID(int HR_Employee_ID) {
		if (HR_Employee_ID < 1)
			throw new IllegalArgumentException("HR_Employee_ID is mandatory.");
		set_Value(COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}

	/**
	 * Get Payroll Employee.
	 * 
	 * @return Payroll Employee
	 */
	public int getHR_Employee_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_Employee_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception {
		Class<?> clazz = MTable
				.getClass(org.eevolution.model.I_HR_Job.Table_Name);
		org.eevolution.model.I_HR_Job result = null;
		try {
			Constructor<?> constructor = null;
			constructor = clazz.getDeclaredConstructor(new Class[] {
					Properties.class, int.class, String.class });
			result = (org.eevolution.model.I_HR_Job) constructor
					.newInstance(new Object[] { getCtx(),
							new Integer(getHR_Job_ID()), get_TrxName() });
		} catch (Exception e) {
			log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class="
					+ clazz, e);
			log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
			throw e;
		}
		return result;
	}

	/**
	 * Set Payroll Job.
	 * 
	 * @param HR_Job_ID
	 *            Payroll Job
	 */
	public void setHR_Job_ID(int HR_Job_ID) {
		if (HR_Job_ID < 1)
			throw new IllegalArgumentException("HR_Job_ID is mandatory.");
		set_Value(COLUMNNAME_HR_Job_ID, Integer.valueOf(HR_Job_ID));
	}

	/**
	 * Get Payroll Job.
	 * 
	 * @return Payroll Job
	 */
	public int getHR_Job_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_Job_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Leave_Type.
	 * 
	 * @param Leave_Type
	 *            leaving short reason.
	 */
	public void setLeave_Type(String Leave_Type) {
		if (Leave_Type == null)
			throw new IllegalArgumentException("Leave_Type is mandatory.");

		if (Leave_Type.length() > 10) {
			log.warning("Length > 10 - truncated");
			Leave_Type = Leave_Type.substring(0, 10);
		}
		set_Value(COLUMNNAME_Leave_Type, Leave_Type);
	}

	/**
	 * Get Leave_Type.
	 * 
	 * @return leaving short reason.
	 */
	public String getLeave_Type() {
		return (String) get_Value(COLUMNNAME_Leave_Type);
	}

	/**
	 * Set Leaving_From.
	 * 
	 * @param Leaving_From
	 *            Date from Leaving
	 */
	public void setLeaving_From(Timestamp Leaving_From) {
		if (Leaving_From == null)
			throw new IllegalArgumentException("Leaving_From is mandatory.");
		set_Value(COLUMNNAME_Leaving_From, Leaving_From);
	}

	/**
	 * Get Leaving_From.
	 * 
	 * @return Date from Leaving
	 */
	public Timestamp getLeaving_From() {
		return (Timestamp) get_Value(COLUMNNAME_Leaving_From);
	}

	/**
	 * Set Leaving_To.
	 * 
	 * @param Leaving_To
	 *            Date leaving to.
	 */
	public void setLeaving_To(Timestamp Leaving_To) {
		if (Leaving_To == null)
			throw new IllegalArgumentException("Leaving_To is mandatory.");
		set_Value(COLUMNNAME_Leaving_To, Leaving_To);
	}

	/**
	 * Get Leaving_To.
	 * 
	 * @return Date leaving to.
	 */
	public Timestamp getLeaving_To() {
		return (Timestamp) get_Value(COLUMNNAME_Leaving_To);
	}

	/**
	 * Set Replacement_Leave.
	 * 
	 * @param Replacement_Leave
	 *            Date from Replacement_Leave
	 */
	public void setReplacement_Leave(Timestamp Replacement_Leave) {
		if (Replacement_Leave == null)
			throw new IllegalArgumentException("Leaving_From is mandatory.");
		set_Value(COLUMNNAME_Replacement_Leave, Replacement_Leave);
	}

	/**
	 * Get Replacement_Leave.
	 * 
	 * @return Replacement_Leave
	 */
	public Timestamp getReplacement_Leave() {
		return (Timestamp) get_Value(COLUMNNAME_Replacement_Leave);
	}

	/**
	 * Set Name.
	 * 
	 * @param Name
	 *            Alphanumeric identifier of the entity
	 */
	public void setName(String Name) {
		if (Name == null)
			throw new IllegalArgumentException("Name is mandatory.");

		if (Name.length() > 60) {
			log.warning("Length > 60 - truncated");
			Name = Name.substring(0, 60);
		}
		set_Value(COLUMNNAME_Name, "test");
	}

	/**
	 * Get Name.
	 * 
	 * @return Alphanumeric identifier of the entity
	 */
	public String getName() {
		return (String) get_Value(COLUMNNAME_Name);
	}

	/**
	 * Set purpose.
	 * 
	 * @param purpose
	 *            Alphanumeric identifier of the entity
	 */
	public void setPurpose(String purpose) {
		if (purpose.length() > 255) {
			log.warning("Length > 255 - truncated");
			purpose = purpose.substring(0, 255);
		}
		set_Value(COLUMNNAME_Purpose, purpose);
	}

	/**
	 * Get purpose.
	 * 
	 * @return Alphanumeric identifier of the entity
	 */
	public String getPurpose() {
		return (String) get_Value(COLUMNNAME_Purpose);
	}

	/**
	 * Set during_leave_period.
	 * 
	 * @param purpose
	 *            Alphanumeric identifier of the entity
	 */
	public void setPhone_No(String Phone_No) {

		if (Phone_No.length() > 150) {
			log.warning("Length > 150 - truncated");
			Phone_No = Phone_No.substring(0, 150);
		}
		set_Value(COLUMNNAME_Phone_No, Phone_No);
	}

	/**
	 * Get purpose.
	 * 
	 * @return Alphanumeric identifier of the entity
	 */
	public String getPhoneNo() {
		return (String) get_Value(COLUMNNAME_Phone_No);
	}

	/**
	 * Set Search Key.
	 * 
	 * @param Value
	 *            Search key for the record in the format required - must be
	 *            unique
	 */
	public void setValue(String Value) {
		if (Value == null)
			throw new IllegalArgumentException("Value is mandatory.");

		if (Value.length() > 40) {
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
		}
		set_Value(COLUMNNAME_Value, Value);
	}

	/**
	 * Get Search Key.
	 * 
	 * @return Search key for the record in the format required - must be unique
	 */
	public String getValue() {
		return (String) get_Value(COLUMNNAME_Value);
	}

	/**
	 * Get Record ID/ColumnName
	 * 
	 * @return ID/ColumnName pair
	 */
	public KeyNamePair getKeyNamePair() {
		return new KeyNamePair(get_ID(), getName());
	}

	/**
	 * Set org_Id.
	 * 
	 * @param org_Id
	 *            employee id will insert this column
	 */
	public void setOrg_Id(int org_Id) {
		set_Value(COLUMNNAME_Org_ID, Integer.valueOf(org_Id));
	}

	/**
	 * Get Employee_Id.
	 * 
	 * @return employee id will insert this column
	 */
	public int getOrg_Id() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Org_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set total Leave Day
	 * 
	 * @param Leave
	 *            Day
	 */
	public void setT_Leave_day(String T_Leave_Day) {

		if (T_Leave_Day.length() > 14) {
			log.warning("Length > 14 - truncated");
			T_Leave_Day = T_Leave_Day.substring(0, 14);
		}
		set_Value(COLUMNNAME_T_Leave_Day, T_Leave_Day);
	}

	/**
	 * Get Leave_Type.
	 * 
	 * @return leaving short reason.
	 */
	public String getT_Leave_Day() {
		return (String) get_Value(COLUMNNAME_T_Leave_Day);
	}

	/**
	 * Set relieving_officer
	 * 
	 * @param relieving_officer
	 */
	public void setRelieving_officer(String relieving_officer) {

		set_Value(COLUMNNAME_relieving_officer, relieving_officer);
	}

	/**
	 * Get Leave_Type.
	 * 
	 * @return leaving short reason.
	 */
	public String getRelieving_officer() {
		return (String) get_Value(COLUMNNAME_relieving_officer);
	}

	/**
	 * Set c_bpartner_id.
	 * 
	 * @param c_bpartner_id
	 */
	public void setC_bpartner_id(int c_bpartner_id) {
		set_Value(COLUMNNAME_C_bpartner_id, Integer.valueOf(c_bpartner_id));
	}

	/**
	 * Get Employee_Id.
	 * 
	 * @return employee id will insert this column
	 */
	public int getC_bpartner_id() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_bpartner_id);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Date from half day selection.
	 * 
	 * @param half
	 *            day
	 */
	public void setFromdate_halfDay(BigDecimal halfday) {
		set_Value(COLUMNNAME_Fromdate_halfDay, halfday);
	}

	/**
	 * Get halfday.
	 * 
	 * @return halfday will insert this column
	 */
	public BigDecimal getTodate_halfDay() {
		BigDecimal ii = (BigDecimal) get_Value(COLUMNNAME_Todate_halfDay);
		if (ii == null)
			return new BigDecimal(0);
		;
		return ii;
	}

	/**
	 * Set Date from half day selection.
	 * 
	 * @param half
	 *            day
	 */
	public void setTodate_halfDay(BigDecimal halfday) {
		set_Value(COLUMNNAME_Todate_halfDay, halfday);
	}

	/**
	 * Get Employee_Id.
	 * 
	 * @return employee id will insert this column
	 */
	public BigDecimal getFromdate_halfDay() {
		BigDecimal ii = (BigDecimal) get_Value(COLUMNNAME_Fromdate_halfDay);
		if (ii == null)
			return new BigDecimal(0);
		return ii;
	}

	/**
	 * Set Document Action.
	 * 
	 * @param DocAction
	 *            The targeted status of the document
	 */
	public void setDocAction(String DocAction) {
		if (DocAction == null)
			throw new IllegalArgumentException("DocAction is mandatory");
		if (DocAction.equals("CO") || DocAction.equals("AP")
				|| DocAction.equals("RJ") || DocAction.equals("PO")
				|| DocAction.equals("VO") || DocAction.equals("CL")
				|| DocAction.equals("RC") || DocAction.equals("RA")
				|| DocAction.equals("IN") || DocAction.equals("RE")
				|| DocAction.equals("--") || DocAction.equals("PR")
				|| DocAction.equals("XL") || DocAction.equals("WC"))
			;
		else
			throw new IllegalArgumentException(
					"DocAction Invalid value - "
							+ DocAction
							+ " - Reference_ID=135 - CO - AP - RJ - PO - VO - CL - RC - RA - IN - RE - -- - PR - XL - WC");
		if (DocAction.length() > 2) {
			log.warning("Length > 2 - truncated");
			DocAction = DocAction.substring(0, 2);
		}
		set_Value(COLUMNNAME_DocAction, DocAction);
	}

	/**
	 * Get Document Action.
	 * 
	 * @return The targeted status of the document
	 */
	public String getDocAction() {
		return (String) get_Value(COLUMNNAME_DocAction);
	}

	/**
	 * Set Processed.
	 * 
	 * @param Processed
	 *            The document has been processed
	 */
	public void setProcessed(boolean Processed) {
		set_Value(COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/**
	 * Get Processed.
	 * 
	 * @return The document has been processed
	 */
	public boolean isProcessed() {
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Process Now.
	 * 
	 * @param Processing
	 *            Process Now
	 */
	public void setProcessing(boolean Processing) {
		set_Value(COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/**
	 * Get Process Now.
	 * 
	 * @return Process Now
	 */
	public boolean isProcessing() {
		Object oo = get_Value(COLUMNNAME_Processing);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set User/Contact.
	 * 
	 * @param AD_User_ID
	 *            User within the system - Internal or Business Partner Contact
	 */
	public void setAD_User_ID(int AD_User_ID) {
		if (AD_User_ID < 1)
			set_Value(COLUMNNAME_AD_User_ID, null);
		else
			set_Value(COLUMNNAME_AD_User_ID, Integer.valueOf(AD_User_ID));
	}

	/**
	 * Get User/Contact.
	 * 
	 * @return User within the system - Internal or Business Partner Contact
	 */
	public int getAD_User_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_AD_User_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Document Type.
	 * 
	 * @param C_DocType_ID
	 *            Document type or rules
	 */
	public void setC_DocType_ID(int C_DocType_ID) {
		if (C_DocType_ID < 1)
			set_ValueNoCheck(COLUMNNAME_C_DocType_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_C_DocType_ID,
					Integer.valueOf(C_DocType_ID));
	}

	/**
	 * Get Document Type.
	 * 
	 * @return Document type or rules
	 */
	public int getC_DocType_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_DocType_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Document No.
	 * 
	 * @param DocumentNo
	 *            Document sequence number of the document
	 */
	public void setDocumentNo(String DocumentNo) {

		if (DocumentNo != null && DocumentNo.length() > 10) {
			log.warning("Length > 10 - truncated");
			DocumentNo = DocumentNo.substring(0, 10);
		}
		set_Value(COLUMNNAME_DocumentNo, DocumentNo);
	}

	/**
	 * Get Document No.
	 * 
	 * @return Document sequence number of the document
	 */
	public String getDocumentNo() {
		return (String) get_Value(COLUMNNAME_DocumentNo);
	}

	/** Completed = CO */
	public static final String DOCSTATUS_Completed = "CO";

	/** Reversed = RE */
	public static final String DOCSTATUS_Reversed = "RE";
	/** Closed = CL */
	public static final String DOCSTATUS_Closed = "CL";

	/*
	 * @Override public BigDecimal getDeductedVatamnt() { // TODO Auto-generated
	 * method stub return null; }
	 */

	@Override
	public void setDocStatus(String DocStatus) {
		// TODO Auto-generated method stub
		if (DocStatus == null)
			throw new IllegalArgumentException("DocStatus is mandatory");
		if (DocStatus.equals("DR") || DocStatus.equals("CO")
				|| DocStatus.equals("AP") || DocStatus.equals("NA")
				|| DocStatus.equals("VO") || DocStatus.equals("IN")
				|| DocStatus.equals("RE") || DocStatus.equals("CL")
				|| DocStatus.equals("??") || DocStatus.equals("IP")
				|| DocStatus.equals("WP") || DocStatus.equals("WC"))
			;
		else
			throw new IllegalArgumentException(
					"DocStatus Invalid value - "
							+ DocStatus
							+ " - Reference_ID=131 - DR - CO - AP - NA - VO - IN - RE - CL - ?? - IP - WP - WC");
		if (DocStatus.length() > 2) {
			log.warning("Length > 2 - truncated");
			DocStatus = DocStatus.substring(0, 2);
		}
		set_Value(COLUMNNAME_DocStatus, DocStatus);
	}

	@Override
	public String getDocStatus() {
		// TODO Auto-generated method stub
		return (String) get_Value(COLUMNNAME_DocStatus);
	}

	/** Supervisor_ID AD_Reference_ID=110 */
	public static final int SUPERVISOR_ID_AD_Reference_ID = 110;

	/**
	 * Set Supervisor.
	 * 
	 * @param Supervisor_ID
	 *            Supervisor for this user/organization - used for escalation
	 *            and approval
	 */
	public void setSupervisor_ID(int Supervisor_ID) {
		if (Supervisor_ID < 1)
			set_Value(COLUMNNAME_Supervisor_ID, null);
		else
			set_Value(COLUMNNAME_Supervisor_ID, Integer.valueOf(Supervisor_ID));
	}

	/**
	 * Get Supervisor.
	 * 
	 * @return Supervisor for this user/organization - used for escalation and
	 *         approval
	 */
	public int getSupervisor_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Supervisor_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	
//=======================by ayesha	
	/**
	 * Set IsSendMail.
	 * 
	 * @param IsSendMail
	 *            The document has been IsSendMail
	 */
	public void setIsSendMail(boolean IsSendMail) {
		set_Value(COLUMNNAME_IsSendMail, Boolean.valueOf(IsSendMail));
	}

	/**
	 * Get IsSendMail.
	 * 
	 * @return The document has been IsSendMail
	 */
	public boolean isIsSendMail() {
		Object oo = get_Value(COLUMNNAME_IsSendMail);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	
	/**
	 * Set RelievingOfficer.
	 * 
	 * @param RelievingOfficer
	 *            Optional short RelievingOfficer of the record
	 */
	public void setRelievingOfficer(String RelievingOfficer) {

		set_Value(COLUMNNAME_RelievingOfficer, RelievingOfficer);
	}

	/**
	 * Get RelievingOfficer.
	 * 
	 * @return Optional short RelievingOfficer of the record
	 */
	public String getRelievingOfficer() {
		return (String) get_Value(COLUMNNAME_RelievingOfficer);
	}
//end
}
