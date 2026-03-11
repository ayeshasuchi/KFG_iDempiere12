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

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/**
 * Generated Interface for T_LeaveApplication
 * 
 * @author Trifon Trifonov (generated)
 * @version Release 3.4.2s
 */
public interface I_T_LeaveApplication {

	/** TableName=T_LeaveApplication */
	public static final String Table_Name = "T_LeaveApplication";

	/** AD_Table_ID=1000158 */
	public static final int Table_ID = MTable.getTable_ID(Table_Name);

	KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

	/**
	 * AccessLevel = 3 - Client - Org
	 */
	BigDecimal accessLevel = BigDecimal.valueOf(3);

	/** Load Meta Data */

	/** Column name Contact_Address */
	public static final String COLUMNNAME_Contact_Address = "Contact_Address";

	/**
	 * Set Contact_Address. Contact Address
	 */
	public void setContact_Address(String Contact_Address);

	/**
	 * Get Contact_Address. Contact Address
	 */
	public String getContact_Address();

	/** Column name Date_of_Joning */
	public static final String COLUMNNAME_Date_of_Joning = "date_of_joning";

	/**
	 * Set Date_of_Joning. Date of joning after leaving
	 */
	public void setDate_of_Joning(Timestamp Date_of_Joning);

	/**
	 * Get Date_of_Joning. Date of joning after leaving
	 */
	public Timestamp getDate_of_Joning();

	/** Column name Description */
	public static final String COLUMNNAME_Description = "Description";

	/**
	 * Set Description. Optional short description of the record
	 */
	public void setDescription(String Description);

	/**
	 * Get Description. Optional short description of the record
	 */
	public String getDescription();

	/** Column name During_Leave_Period */
	public static final String COLUMNNAME_During_Leave_Period = "During_Leave_Period";

	/**
	 * Set During_Leave_Period. During Leave Period
	 */
	public void setDuring_Leave_Period(String During_Leave_Period);

	/**
	 * Get During_Leave_Period. During Leave Period
	 */
	public String getDuring_Leave_Period();

	/** Column name Employee_Id */
	// public static final String COLUMNNAME_Employee_Id = "Employee_Id";

	/**
	 * Set Employee_Id. employee id will insert this column
	 */
	// public void setEmployee_Id(int Employee_Id);

	/**
	 * Get Employee_Id. employee id will insert this column
	 */
	// public int getEmployee_Id();

	/** Column name Help */
	public static final String COLUMNNAME_Help = "Help";

	/**
	 * Set Comment/Help. Comment or Hint
	 */
	public void setHelp(String Help);

	/**
	 * Get Comment/Help. Comment or Hint
	 */
	public String getHelp();

	/** Column name HR_Department_ID */
	public static final String COLUMNNAME_HR_Department_ID = "HR_Department_ID";

	/** Set Payroll Department */
	public void setHR_Department_ID(int HR_Department_ID);

	/** Get Payroll Department */
	public int getHR_Department_ID();

	public org.eevolution.model.I_HR_Department getHR_Department()
			throws Exception;

	/** Column name HR_Employee_ID */
	public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee */
	public void setHR_Employee_ID(int HR_Employee_ID);

	/** Get Payroll Employee */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception;

	/** Column name HR_Job_ID */
	public static final String COLUMNNAME_HR_Job_ID = "HR_Job_ID";

	/** Set Payroll Job */
	public void setHR_Job_ID(int HR_Job_ID);

	/** Get Payroll Job */
	public int getHR_Job_ID();

	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception;

	/** Column name Leave_Type */
	public static final String COLUMNNAME_Leave_Type = "Leave_Type";

	/** Column name Leave_Type */
	public static final String COLUMNNAME_T_Leave_Day = "T_Leave_day";

	/**
	 * Set Leave_Type. leaving short reason.
	 */
	public void setLeave_Type(String Leave_Type);

	/**
	 * Get Leave_Type. leaving short reason.
	 */
	public String getLeave_Type();

	/** Column name Leaving_From */
	public static final String COLUMNNAME_Leaving_From = "Leaving_From";

	/**
	 * Set Leaving_From. Date from Leaving
	 */
	public void setLeaving_From(Timestamp Leaving_From);

	/**
	 * Get Leaving_From. Date from Leaving
	 */
	public Timestamp getLeaving_From();

	/** Column name Leaving_To */
	public static final String COLUMNNAME_Leaving_To = "Leaving_To";

	/**
	 * Set Leaving_To. Date leaving to.
	 */
	public void setLeaving_To(Timestamp Leaving_To);

	/**
	 * Get Leaving_To. Date leaving to.
	 */
	public Timestamp getLeaving_To();

	/** Column name Replacement_Leave */
	public static final String COLUMNNAME_Replacement_Leave = "RLVDate";

	/**
	 * Set Replacement_Leave. Date from Replacement_Leave
	 */
	public void setReplacement_Leave(Timestamp Replacement_Leave);

	/**
	 * Get Replacement_Leave. Date from Replacement_Leave
	 */
	public Timestamp getReplacement_Leave();

	/** Column name Name */
	public static final String COLUMNNAME_Name = "Name";

	/** Column name purpose */
	public static final String COLUMNNAME_Purpose = "Purpose";

	/** Column name during leave period */
	public static final String COLUMNNAME_Phone_No = "phone_no";

	/** Column name Value */
	public static final String COLUMNNAME_Value = "Value";

	/**
	 * Set Name. Alphanumeric identifier of the entity
	 */
	public void setName(String Name);

	/**
	 * Get Name. Alphanumeric identifier of the entity
	 */
	public String getName();

	/** Column name Org_ID */
	public static final String COLUMNNAME_Org_ID = "Org_ID";

	/** Column name Org_ID */
	public static final String COLUMNNAME_relieving_officer = "relieving_officer";

	/** Column name Org_ID */
	public static final String COLUMNNAME_C_bpartner_id = "C_bpartner_id";

	/** Column name From date half day selection */
	public static final String COLUMNNAME_Fromdate_halfDay = "FromHalfDay";

	/** Column name To date half day selection */
	public static final String COLUMNNAME_Todate_halfDay = "ToHalfDay";

	/** Column name DocAction */
	public static final String COLUMNNAME_DocAction = "DocAction";

	/**
	 * Set Document Action. The targeted status of the document
	 */
	public void setDocAction(String DocAction);

	/**
	 * Get Document Action. The targeted status of the document
	 */
	public String getDocAction();

	/** Column name DocStatus */
	public static final String COLUMNNAME_DocStatus = "DocStatus";

	/**
	 * Set Document Status. The current status of the document
	 */
	public void setDocStatus(String DocStatus);

	/**
	 * Get Document Status. The current status of the document
	 */
	public String getDocStatus();

	/** Column name Processed */
	public static final String COLUMNNAME_Processed = "Processed";

	/**
	 * Set Processed. The document has been processed
	 */
	public void setProcessed(boolean Processed);

	/** Column name Processing */
	public static final String COLUMNNAME_Processing = "Processing";

	/** Set Process Now */
	public void setProcessing(boolean Processing);

	/** Get Process Now */
	public boolean isProcessing();

	/** Column name AD_User_ID */
	public static final String COLUMNNAME_AD_User_ID = "AD_User_ID";

	/**
	 * Set User/Contact. User within the system - Internal or Business Partner
	 * Contact
	 */
	public void setAD_User_ID(int AD_User_ID);

	/**
	 * Get User/Contact. User within the system - Internal or Business Partner
	 * Contact
	 */
	public int getAD_User_ID();

	/** Column name DocumentNo */
	public static final String COLUMNNAME_DocumentNo = "DocumentNo";

	/**
	 * Set Document No. Document sequence number of the document
	 */
	public void setDocumentNo(String DocumentNo);

	/**
	 * Get Document No. Document sequence number of the document
	 */
	public String getDocumentNo();

	/** Column name C_DocType_ID */
	public static final String COLUMNNAME_C_DocType_ID = "C_DocType_ID";

	/**
	 * Set Document Type. Document type or rules
	 */
	public void setC_DocType_ID(int C_DocType_ID);

	/**
	 * Get Document Type. Document type or rules
	 */
	public int getC_DocType_ID();

	/** Column name Supervisor_ID */
	public static final String COLUMNNAME_Supervisor_ID = "Supervisor_ID";

	/**
	 * Set Supervisor. Supervisor for this user/organization - used for
	 * escalation and approval
	 */
	public void setSupervisor_ID(int Supervisor_ID);

	/**
	 * Get Supervisor. Supervisor for this user/organization - used for
	 * escalation and approval
	 */
	public int getSupervisor_ID();

	//=============by ayesha
	/** Column name IsSendMail */
	public static final String COLUMNNAME_IsSendMail = "IsSendMail";

	/**
	 * Set IsSendMail. The document has been IsSendMail
	 */
	public void setIsSendMail(boolean IsSendMail);


	/** Column name RelievingOfficer */
	public static final String COLUMNNAME_RelievingOfficer = "RelievingOfficer";

	/**
	 * Set RelievingOfficer. Optional short RelievingOfficer of the record
	 */
	public void setRelievingOfficer(String RelievingOfficer);

	/**
	 * Get RelievingOfficer. Optional short RelievingOfficer of the record
	 */
	public String getRelievingOfficer();
	//end
}
