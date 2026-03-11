package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MOrg;
import org.compiere.model.MTab;
import org.compiere.model.X_C_BP_BankAccount;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;
import org.eevolution.model.X_HR_Department;
import org.eevolution.model.X_HR_Job;
import org.sysnova.model.MHREmployee;
import org.sysnova.model.X_T_HR_RecruitmentRequisition;

public class CallOutRecruitmentRequisition implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CallOutRecruitmentRequisition.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		// For T_HR_RecruitmentRequisition
		if (tableName.equalsIgnoreCase("T_HR_RecruitmentRequisition")) {

			if (columnName.equalsIgnoreCase("DateRequest")) {
				if (value != null) {
					return date(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("HR_Employee_ID")) {
				if (value != null) {
					return employee(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("ManagingDirectorDate")) {
				if (value != null) {
					return finalDate(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("ExistingEmployeeNo")) {
				if (value != null) {
					return existingEmp(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("PresentRequirementPosition")) {
				if (value != null) {
					return presentEmp(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("NumberApprovedPosition")) {
				if (value != null) {
					return approvedPos(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("VacantNo")) {
				if (value != null) {
					return VacantPos(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("HR_ReplaceEmployee_ID")
					|| columnName.equalsIgnoreCase("ReplacedEmployeeID")) {
				if (value != null) {
					return replace(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("ReplacedEmployeeID2")) {
				if (value != null) {
					return replace2(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("ReplacedEmployeeID3")) {
				if (value != null) {
					return replace3(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("ReplacedEmployeeID4")) {
				if (value != null) {
					return replace4(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("ReplacedEmployeeID5")) {
				if (value != null) {
					return replace5(ctx, WindowNo, mTab, mField, value);
				}
			}

		}

		// For T_HR_RecruitmentJoining
		if (tableName.equalsIgnoreCase("T_HR_RecruitmentJoining")) {

			if (columnName.equalsIgnoreCase("OfferLetterDate")) {
				if (value != null) {
					return joindate(ctx, WindowNo, mTab, mField, value);
				}
			}

		}

		// For T_HR_RecruitmentEmployeeRef
		if (tableName.equalsIgnoreCase("T_HR_RecruitmentEmployeeRef")) {

			if (columnName.equalsIgnoreCase("HR_Employee_ID")) {
				if (value != null) {
					return refemployee(ctx, WindowNo, mTab, mField, value);
				}
			}

		}

		return null;
	}

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer HR_Employee_ID = (Integer) value;

		if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj != null) {
			X_HR_Job job = new X_HR_Job(Env.getCtx(), EmpObj.getHR_Job_ID(), null);
			X_HR_Department dept = new X_HR_Department(Env.getCtx(), EmpObj.getHR_Department_ID(), null);
			mTab.setValue("Designation", job.getName());
			mTab.setValue("Department", new String(dept.getName()));
			mTab.setValue("AD_Org_ID", EmpObj.getAD_Org_ID());
			mTab.setValue("EmployeeID", EmpObj.getValue());
		}

		return "";
	}

	public String joindate(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer T_HR_RecruitmentRequisition_ID = (Integer) mTab.getValue("T_HR_RecruitmentRequisition_ID");
		X_T_HR_RecruitmentRequisition req = new X_T_HR_RecruitmentRequisition(Env.getCtx(),
				T_HR_RecruitmentRequisition_ID, null);
		// Timestamp joindate=(Timestamp)mTab.getValue("JoiningDate");
		Timestamp offerdate = (Timestamp) mTab.getValue("OfferLetterDate");

		if (req.getRequisitionApprovedDate() != null && offerdate != null) {
			String sqlserviceLeng = "select (age( '" + offerdate + "', '" + req.getRequisitionApprovedDate() + "'))"
					+ "";
			String serviceLeng = DB.getSQLValueString(null, sqlserviceLeng);

			if (serviceLeng != null) {
				mTab.setValue("TimetoFill", serviceLeng);
			}
		}
		return "";
	}

	public String refemployee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer HR_Employee_ID = (Integer) value;

		if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj != null) {

			mTab.setValue("EmployeeID", EmpObj.getValue());
			mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID()));
			mTab.setValue("HR_Department_ID", new Integer(EmpObj.getHR_Department_ID()));
			mTab.setValue("AD_Org_ID", EmpObj.getAD_Org_ID());

			String sql = "select func.HR_Employee_Function_ID " + " from HR_Employee_FunctionLine funcln "
					+ " join HR_Employee_Function func on(funcln.HR_Employee_Function_ID = func.HR_Employee_Function_ID)  "
					+ " where funcln.HR_Employee_FunctionLine_ID = " + EmpObj.getHR_Employee_FunctionLine_ID() + "";
			int record_ID = DB.getSQLValue(null, sql);

			if (record_ID > 0) {
				mTab.setValue("HR_Employee_Function_ID", record_ID);

			}

		}

		return "";
	}

	public String date(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp now = new Timestamp(System.currentTimeMillis());
		now = Util.removeTime(now);

		Timestamp datereq = (Timestamp) value;
		if (datereq.before(now)) {
			mTab.setValue("DateRequest", now);
			mTab.fireDataStatusEEvent("Date request not correct", "", false);
		}

		return "";
	}

	public String finalDate(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp datereq = (Timestamp) value;
		mTab.setValue("FinalApprovalDate", datereq);
		mTab.setValue("RequisitionApprovedDate", datereq);

		return "";
	}

	public String replace(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		int HR_Employee_ID = 0;

		String val = "" + value;
		String Info = "";

		if (val != null && !val.isEmpty()) {
			String sql = " Select HR_Employee_ID from HR_Employee where value ='" + val + "' ";
			HR_Employee_ID = DB.getSQLValue(null, sql);
		}

		if (HR_Employee_ID <= 0)
			return "";

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj != null) {
			X_HR_Job job = new X_HR_Job(Env.getCtx(), EmpObj.getHR_Job_ID(), null);
			X_HR_Department dept = new X_HR_Department(Env.getCtx(), EmpObj.getHR_Department_ID(), null);
			// mTab.setValue("ReplacedEmployeeDesignation", job.getName());
			// mTab.setValue("HR_ReplacedDepartment_ID", dept.getHR_Department_ID());
			// mTab.setValue("HR_ReplacedOrg_ID", EmpObj.getAD_Org_ID());
			// mTab.setValue("ReplacedEmployeeName", EmpObj.getName());

			MOrg org = new MOrg(Env.getCtx(), EmpObj.getAD_Org_ID(), null);
			Info = EmpObj.getName() + ", " + job.getName() + ", " + dept.getName() + ", " + org.getName();
			mTab.setValue("ReplacedEmployeeIDInfo", Info);

		}

		return "";
	}

	public String existingEmp(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer no = (Integer) value;
		mTab.setValue("ExistingEmployeeNoByHR", no);
		return "";
	}

	public String presentEmp(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer no = (Integer) value;
		mTab.setValue("PresentRequirementPositionHR", no);
		return "";
	}

	public String approvedPos(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer no = (Integer) value;
		mTab.setValue("NumberApprovedPositionHR", no);
		return "";
	}

	public String VacantPos(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer no = (Integer) value;
		mTab.setValue("VacantNoHR", no);
		return "";
	}

	/*
	 * 08 feb 2024
	 */
	public String replace2(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		int HR_Employee_ID = 0;

		String val = "" + value;
		String Info = "";

		if (val != null && !val.isEmpty()) {
			String sql = " Select HR_Employee_ID from HR_Employee where value ='" + val + "' ";
			HR_Employee_ID = DB.getSQLValue(null, sql);
		}

		if (HR_Employee_ID <= 0)
			return "";

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj != null) {
			X_HR_Job job = new X_HR_Job(Env.getCtx(), EmpObj.getHR_Job_ID(), null);
			X_HR_Department dept = new X_HR_Department(Env.getCtx(), EmpObj.getHR_Department_ID(), null);
			MOrg org = new MOrg(Env.getCtx(), EmpObj.getAD_Org_ID(), null);
			Info = EmpObj.getName() + ", " + job.getName() + ", " + dept.getName() + ", " + org.getName();
			mTab.setValue("ReplacedEmployeeID2Info", Info);
		}
		return "";
	}

	public String replace3(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		int HR_Employee_ID = 0;

		String val = "" + value;
		String Info = "";

		if (val != null && !val.isEmpty()) {
			String sql = " Select HR_Employee_ID from HR_Employee where value ='" + val + "' ";
			HR_Employee_ID = DB.getSQLValue(null, sql);
		}

		if (HR_Employee_ID <= 0)
			return "";

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj != null) {
			X_HR_Job job = new X_HR_Job(Env.getCtx(), EmpObj.getHR_Job_ID(), null);
			X_HR_Department dept = new X_HR_Department(Env.getCtx(), EmpObj.getHR_Department_ID(), null);
			MOrg org = new MOrg(Env.getCtx(), EmpObj.getAD_Org_ID(), null);
			Info = EmpObj.getName() + ", " + job.getName() + ", " + dept.getName() + ", " + org.getName();
			mTab.setValue("ReplacedEmployeeID3Info", Info);
		}
		return "";
	}

	public String replace4(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		int HR_Employee_ID = 0;

		String val = "" + value;
		String Info = "";

		if (val != null && !val.isEmpty()) {
			String sql = " Select HR_Employee_ID from HR_Employee where value ='" + val + "' ";
			HR_Employee_ID = DB.getSQLValue(null, sql);
		}

		if (HR_Employee_ID <= 0)
			return "";

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj != null) {
			X_HR_Job job = new X_HR_Job(Env.getCtx(), EmpObj.getHR_Job_ID(), null);
			X_HR_Department dept = new X_HR_Department(Env.getCtx(), EmpObj.getHR_Department_ID(), null);
			MOrg org = new MOrg(Env.getCtx(), EmpObj.getAD_Org_ID(), null);
			Info = EmpObj.getName() + ", " + job.getName() + ", " + dept.getName() + ", " + org.getName();
			mTab.setValue("ReplacedEmployeeID4Info", Info);
		}
		return "";
	}

	public String replace5(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		int HR_Employee_ID = 0;

		String val = "" + value;
		String Info = "";

		if (val != null && !val.isEmpty()) {
			String sql = " Select HR_Employee_ID from HR_Employee where value ='" + val + "' ";
			HR_Employee_ID = DB.getSQLValue(null, sql);
		}

		if (HR_Employee_ID <= 0)
			return "";

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj != null) {
			X_HR_Job job = new X_HR_Job(Env.getCtx(), EmpObj.getHR_Job_ID(), null);
			X_HR_Department dept = new X_HR_Department(Env.getCtx(), EmpObj.getHR_Department_ID(), null);
			MOrg org = new MOrg(Env.getCtx(), EmpObj.getAD_Org_ID(), null);
			Info = EmpObj.getName() + ", " + job.getName() + ", " + dept.getName() + ", " + org.getName();
			mTab.setValue("ReplacedEmployeeID5Info", Info);
		}
		return "";
	}

	// end

}
