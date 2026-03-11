package org.sysnova.callout;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.model.MHREmployee;

/*
 * by ayesha DACompleteDays change
 * Auto calculation of "Total time required to complete the DA procedure" field must be from the date of Show Cause to Issue Closing 
 */
public class CalloutDisciplinaryRecord implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_HR_DisciplinaryRecord")) {
			if ((columnName.equalsIgnoreCase("C_BPartner_ID"))) {
				if (mField.getValue() != null) {
					if (value != null) {
						return employee(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
			//
			if (columnName.equalsIgnoreCase("issuedate") || columnName.equalsIgnoreCase("issueclosingdate")) {
				if (mField.getValue() != null) {
					if (value != null) {
						return DACompleteDays(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}

		return null;
	}

	PreparedStatement pstmt = null;
	ResultSet rs = null;
	// static int employeeID = 0;
	// static int recordID = 0;

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer C_Bpartner_ID = (Integer) value;
		if (C_Bpartner_ID == null)
			C_Bpartner_ID = 0;
		// employeeID = C_Bpartner_ID;

		if (C_Bpartner_ID == null || C_Bpartner_ID.intValue() == 0)
			return "";
		// X_C_BPartner bpObj = new X_C_BPartner(ctx, C_Bpartner_ID, null);
		String sql = "select HR_Employee_ID from HR_Employee where C_Bpartner_ID=" + C_Bpartner_ID + "";
		int HR_Employee_ID = DB.getSQLValue(null, sql);
		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);
		mTab.setValue("Value", EmpObj.getValue());
		mTab.setValue("HR_Department_ID", new Integer(EmpObj.getHR_Department_ID()));
		mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID()));
		mTab.setValue("AD_Org_ID", EmpObj.getAD_Org_ID());
		mTab.setValue("HR_Employee_ID", EmpObj.getHR_Employee_ID());

		EmpObj = null;
		return "";
	}

	public String DACompleteDays(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp issueDate = (Timestamp) mTab.getValue("IssueDate");
		Timestamp completeDate = (Timestamp) mTab.getValue("issueclosingdate");

		if (completeDate == null) {
			mTab.setValue("DAProcedure", "");
			return "";
		}
		if ((completeDate != null) && (issueDate == null || issueDate.compareTo(completeDate) == 1)) {
			mTab.setValue("issueDate", null);
			/// mTab.setValue("IssueClosingDate",null);
			mTab.setValue("DAProcedure", "");
			mTab.fireDataStatusEEvent("Warning:", "Issue Closing Date can not be blank or  greater than inquiry date",
					false);

			return "";
		}
		if (issueDate != null) {
			if (completeDate.compareTo(issueDate) >= 0) {
				long diff = completeDate.getTime() - issueDate.getTime();
				long diffDays = diff / (24 * 60 * 60 * 1000) + 1;
				int daysdiff = (int) diffDays;
				mTab.setValue("DAProcedure", daysdiff + " Days");
				return "";
			} else {
				mTab.setValue("DAProcedure", "");
				mTab.setValue("IssueClosingDate", null);
				mTab.fireDataStatusEEvent("Warning:", "Closing Date can not be blank or less than issue date", false);
				return "";
			}
		}
		return "";
	}

	public String DACompleteDays_prev_27dec22(Properties ctx, int windowNo, GridTab mTab, GridField mField,
			Object value) {

		Timestamp issueDate = (Timestamp) mTab.getValue("IssueDate");
		Timestamp completeDate = (Timestamp) mTab.getValue("CheckingDate");

		if (completeDate == null) {
			mTab.setValue("DAProcedure", "");
			return "";
		}
		if ((completeDate != null) && (issueDate == null || issueDate.compareTo(completeDate) == 1)) {
			mTab.setValue("issueDate", null);
			/// mTab.setValue("IssueClosingDate",null);
			mTab.setValue("DAProcedure", "");
			mTab.fireDataStatusEEvent("Warning:", "Issue Date can not be blank or  greater than inquiry date", false);

			return "";
		}
		if (issueDate != null) {
			if (completeDate.compareTo(issueDate) >= 0) {
				long diff = completeDate.getTime() - issueDate.getTime();
				long diffDays = diff / (24 * 60 * 60 * 1000) + 1;
				int daysdiff = (int) diffDays;
				mTab.setValue("DAProcedure", daysdiff + " Days");
				return "";
			} else {
				mTab.setValue("DAProcedure", "");
				mTab.setValue("IssueClosingDate", null);
				mTab.fireDataStatusEEvent("Warning:", "Closing Date can not be blank or less than issue date", false);
				return "";
			}
		}
		return "";
	}
}
