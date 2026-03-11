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

//created by Anika
//latest file
public class CalloutSupervisor implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_ICGeneral")) {
			if (columnName.equalsIgnoreCase("Supervisor_ID")) {
				if (mField.getValue() != null && value != null) {
					return employee(ctx, WindowNo, mTab, mField, value);
				}
			}
		}

		return null;
	}

	PreparedStatement pstmt = null;
	ResultSet rs = null;
	static int employeeID = 0, superid = 0;
	Integer supervisorjobcant = 0, employeejobcant = 0;
	Integer HR_Job_ID;

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer Supervisor_ID = (Integer) value;

		if (Supervisor_ID == null)
			Supervisor_ID = 0;

		superid = Supervisor_ID;

		if (Supervisor_ID == null || Supervisor_ID.intValue() == 0)
			return "";

		Integer HR_Employee_ID = Supervisor_ID;

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		HR_Job_ID = EmpObj.getHR_Job_ID();

		System.out.println(HR_Employee_ID + " = " + HR_Job_ID);

		String sql = "select jobcant from hr_job where hr_job_id =  " + HR_Job_ID + "";

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				supervisorjobcant = rs.getInt(1);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// mTab.setValue("NoofChemStore", supervisorjobcant);

		Integer User_ID = (Integer) mTab.getValue("HR_Employee_ID");
		if (User_ID == null)
			User_ID = 0;
		employeeID = User_ID;

		if (User_ID == null || User_ID.intValue() == 0)
			return "";

		HR_Employee_ID = User_ID;

		MHREmployee EmpObj2 = new MHREmployee(ctx, HR_Employee_ID, null);

		Integer Job_ID = EmpObj2.getHR_Job_ID();

		System.out.println(HR_Employee_ID + " = " + Job_ID);

		String query = "select jobcant from hr_job where hr_job_id =  " + Job_ID + "";

		try {
			pstmt = DB.prepareStatement(query.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				employeejobcant = rs.getInt(1);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// mTab.setValue("NOofGenStore", employeejobcant);

		if (supervisorjobcant < employeejobcant) {
			mTab.setValue("Supervisor_ID", null);
			mTab.fireDataStatusEEvent("Supervisor must be in similar or higher position.", "", false);
			System.out.println(mTab.getValue("Supervisor_ID"));
			mTab.setValue("Supervisor_ID", "");
		}
		return "";
	}
}