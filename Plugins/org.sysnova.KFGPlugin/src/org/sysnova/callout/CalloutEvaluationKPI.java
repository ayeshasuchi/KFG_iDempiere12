package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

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

public class CalloutEvaluationKPI implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		// ================= T_KPIGoalAssessment =================
		if (tableName.equalsIgnoreCase("T_KPIGoalAssessment")) {

			if (columnName.equalsIgnoreCase("Weight")) {
				if (value != null)
					return weight(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("ApraiserRating")) {
				if (value != null)
					return mark(ctx, WindowNo, mTab, mField, value);
			}
		}

		// ================= T_KPIBehaviour =================
		if (tableName.equalsIgnoreCase("T_KPIBehaviour")) {

			if (columnName.equalsIgnoreCase("appraiserRating1") || columnName.equalsIgnoreCase("appraiserRating2")
					|| columnName.equalsIgnoreCase("appraiserRating3")
					|| columnName.equalsIgnoreCase("appraiserRating4")
					|| columnName.equalsIgnoreCase("appraiserRating5")
					|| columnName.equalsIgnoreCase("appraiserRating6")
					|| columnName.equalsIgnoreCase("appraiserRating7")
					|| columnName.equalsIgnoreCase("appraiserRating8")
					|| columnName.equalsIgnoreCase("appraiserRating9")
					|| columnName.equalsIgnoreCase("appraiserRating10")) {

				if (value != null)
					return behaviouralMark(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("Weight1") || columnName.equalsIgnoreCase("Weight2")
					|| columnName.equalsIgnoreCase("Weight3") || columnName.equalsIgnoreCase("Weight4")
					|| columnName.equalsIgnoreCase("Weight5") || columnName.equalsIgnoreCase("Weight6")
					|| columnName.equalsIgnoreCase("Weight7") || columnName.equalsIgnoreCase("Weight8")
					|| columnName.equalsIgnoreCase("Weight9") || columnName.equalsIgnoreCase("Weight10")) {

				if (value != null)
					return behaviouralWeight(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("HR_Employee_ID")) {
				if (value != null)
					return employee(ctx, WindowNo, mTab, mField, value);
			}
		}

		// ================= T_KPIEmployee =================
		if (tableName.equalsIgnoreCase("T_KPIEmployee")) {

			if (columnName.equalsIgnoreCase("HR_Employee_ID")) {
				if (value != null)
					return employee(ctx, WindowNo, mTab, mField, value);
			}
		}

		// ================= T_HR_NMConfirmation =================
		if (tableName.equalsIgnoreCase("T_HR_NMConfirmation")) {

			if (columnName.equalsIgnoreCase("Weight1") || columnName.equalsIgnoreCase("Weight2")
					|| columnName.equalsIgnoreCase("Weight3") || columnName.equalsIgnoreCase("Weight4")
					|| columnName.equalsIgnoreCase("Weight5")) {

				if (value != null)
					return behaviouralWeight(ctx, WindowNo, mTab, mField, value);
			}
		}

		return null;
	}

	PreparedStatement pstmt = null;
	ResultSet rs = null;
	static int employeeID = 0;
	static Timestamp FromDate = null;
	static Timestamp toDate = null;
	static int recordID = 0;

	// static BigDecimal FScore = Env.ZERO;
	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		Integer suID = 0;
		Integer ssuID = 0;

	 
		getRecordID(ctx, windowNo, mTab, mField, value);

		Integer HR_Employee_ID = (Integer) value;
		if (HR_Employee_ID == null)
			HR_Employee_ID = 0;
		employeeID = HR_Employee_ID;

		String sql = "select su.ad_user_id as suID,ssu.ad_user_id as ssuID,hr_employee_id as empID "
				+ " from hr_employee e join c_bpartner bp on(e.c_bpartner_id=bp.c_bpartner_id) join ad_user u on(bp.c_bpartner_id=u.c_bpartner_id) "
				+ " join ad_user su on(u.supervisor_id=su.ad_user_id) left join ad_user ssu on(su.supervisor_id=ssu.ad_user_id) "
				+ " where e.hr_employee_id=" + HR_Employee_ID + "";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				suID = rs.getInt(1);
				ssuID = rs.getInt(2);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";
		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);
		mTab.setValue("Value", EmpObj.getValue());
		mTab.setValue("HR_Department_ID", new Integer(EmpObj.getHR_Department_ID()));
		mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID()));
		mTab.setValue("StartDate", EmpObj.getStartDate());
		if (suID != 0)
			mTab.setValue("HR_EmployeeApraiser_ID", suID);
		if (ssuID != 0)
			mTab.setValue("HR_EmployeeReviewer_ID", ssuID);

		EmpObj = null;
		return "";
	}

	/**
	 * Start date should not <= to any existing date for the employee
	 * 
	 * @param ctx
	 * @param windowNo
	 * @param mTab
	 * @param mField
	 * @param value
	 * @return
	 * @throws AdempiereSystemError
	 */
	public String dateFrom(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
	 
		Timestamp maxDate = null;
		String ext = "";
		getRecordID(ctx, windowNo, mTab, mField, value);

		Timestamp StartDate = (Timestamp) value;
		if (StartDate == null)
			return "";
		if (StartDate != null)
			FromDate = StartDate;
		if (employeeID == 0 && StartDate != null) {
			mTab.setValue("DateFrom", null);
			mTab.fireDataStatusEEvent("Warning:", "Select Employee First", false);
			return "";
		}
		if (toDate != null && StartDate.compareTo(toDate) == 1) {
			mTab.setValue("DateFrom", null);
			mTab.fireDataStatusEEvent("Warning:", "DateFrom can not be greater than DateTo ", false);
			return "";
		}
		if (recordID > 0) {
			ext = "and T_kpiemployee_id<" + recordID + "";
		}
		String sql = "select trunc(max(datefrom)) from T_kpiemployee  where hr_employee_id=" + employeeID + " " + ext;
		maxDate = DB.getSQLValueTS(null, sql);
		if (maxDate != null) {
			if (StartDate.compareTo(maxDate) == 0 || StartDate.compareTo(maxDate) == -1) {
				mTab.setValue("DateFrom", null);
				mTab.fireDataStatusEEvent("Warning:", "Date from already exist or less than existing date", false);
				return "";
			}
		}
		return "";
	}

	public String dateTo(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

	 
		getRecordID(ctx, windowNo, mTab, mField, value);
		Timestamp endDate = (Timestamp) value;
		if (endDate == null)
			return "";
		if (endDate != null)
			toDate = endDate;
		if (FromDate == null) {
			mTab.setValue("dateTo", null);
			mTab.fireDataStatusEEvent("Warning:", "Select Date From first", false);
			return "";
		}
		if (FromDate.compareTo(endDate) == 1) {
			mTab.setValue("dateTo", null);
			mTab.fireDataStatusEEvent("Warning:", "DateTo less than DateFrom ", false);
			return "";
		}
		return "";
	}

	public String mark(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 
		int GrandParentRecordID = mTab.getParentTab().getParentTab().getRecord_ID();
		int RcordID = mTab.getRecord_ID();
		if (RcordID <= 0)
			return "";
		BigDecimal m1 = Env.ZERO;
		String selectedMarks = (String) value;
		BigDecimal totalMark = Env.ZERO;

		if (selectedMarks == null || selectedMarks.length() == 0
				|| ((BigDecimal) mTab.getValue("Weight")).equals(Env.ZERO)) {
			mTab.setValue("Mark", totalMark);
			/// return "";
		}

		else

			try {
				m1 = new BigDecimal(selectedMarks);
				totalMark = ((BigDecimal) mTab.getValue("Weight")).multiply(m1).divide(new BigDecimal(100));

				mTab.setValue("Mark", totalMark);
			} catch (Exception e) {

			}

		int T_KPIEmployee_id = 0;
		int hr_employee_id = 0;
		BigDecimal tscore = Env.ZERO;
		BigDecimal twgt = Env.ZERO;

		String sql = "select e.T_KPIEmployee_id,hr_employee_id,sum(Mark) tscore,sum(weight)twgt"
				+ " from T_KPIGoalAssessment g" + " join T_KPIKeyArea k on(g.T_KPIKeyArea_id=k.T_KPIKeyArea_id)"
				+ " join T_KPIEmployee e on(k.T_KPIEmployee_ID=e.T_KPIEmployee_ID )" + " where e.T_KPIEmployee_ID="
				+ GrandParentRecordID + " group by hr_employee_id,DateTo,e.T_KPIEmployee_id";
		System.out.print("\n" + sql);

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				T_KPIEmployee_id = rs.getInt(1);
				hr_employee_id = rs.getInt(2);
				tscore = rs.getBigDecimal(3);
				twgt = rs.getBigDecimal(4);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		String sqlmark = "select mark from T_KPIGoalAssessment where T_KPIGoalAssessment_id=" + mTab.getRecord_ID()
				+ "";
		BigDecimal markValue = DB.getSQLValueBD(null, sqlmark);
		tscore = (tscore.subtract(markValue)).add(totalMark);
		System.out.print("\n" + markValue);
		System.out.print("\n" + tscore);
		if (twgt.compareTo(new BigDecimal(100)) == 1) {
			mTab.setValue("Weight", Env.ZERO);
			mTab.setValue("Mark", Env.ZERO);
			mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
		}
		String sqlUpdateTotalScore = "Update T_KPIEmployee set score=" + tscore + " where T_KPIEmployee_id="
				+ T_KPIEmployee_id + "";
		DB.executeUpdate(sqlUpdateTotalScore);

		return "";
	}

	public String weight(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 
		int GrandParentRecordID = mTab.getParentTab().getParentTab().getRecord_ID();
		int ParentRecordID = mTab.getParentTab().getRecord_ID();

		BigDecimal totalMark = Env.ZERO;

		String sqlWgt = "select weight from T_KPIGoalAssessment where T_KPIGoalAssessment_id=" + mTab.getRecord_ID()
				+ "";
		BigDecimal weightValue = DB.getSQLValueBD(null, sqlWgt);
		if (weightValue == null)
			weightValue = Env.ZERO;

		BigDecimal weightSet = (BigDecimal) value;
		String Apraiser = (String) mTab.getValue("ApraiserRating");
		if (Apraiser == null)
			Apraiser = "0";

		BigDecimal ApraiserRating = new BigDecimal(Apraiser);
		totalMark = ApraiserRating.multiply(weightSet).divide(new BigDecimal(100));

		mTab.setValue("Mark", totalMark);

		int T_KPIEmployee_id = 0;
		int hr_employee_id = 0;
		BigDecimal tscore = Env.ZERO;
		BigDecimal twgt = Env.ZERO;

		String sql = "select e.T_KPIEmployee_id,hr_employee_id,sum(Mark) tscore,sum(weight)twgt"
				+ " from T_KPIGoalAssessment g" + " join T_KPIKeyArea k on(g.T_KPIKeyArea_id=k.T_KPIKeyArea_id)"
				+ " join T_KPIEmployee e on(k.T_KPIEmployee_ID=e.T_KPIEmployee_ID )" + " where e.T_KPIEmployee_ID="
				+ GrandParentRecordID + " group by hr_employee_id,DateTo,e.T_KPIEmployee_id";

		// System.out.print("\n"+sql);

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				T_KPIEmployee_id = rs.getInt(1);
				hr_employee_id = rs.getInt(2);
				tscore = rs.getBigDecimal(3);
				twgt = rs.getBigDecimal(4);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		String sqlmark = "select mark from T_KPIGoalAssessment where T_KPIGoalAssessment_id=" + mTab.getRecord_ID()
				+ "";
		BigDecimal markValue = DB.getSQLValueBD(null, sqlmark);
		if (markValue == null)
			markValue = Env.ZERO;
		tscore = (tscore.subtract(markValue)).add(totalMark);

		// retrieve total weightage under the selected KRA
		String sqlKRA = "select sum(weight)twgt from T_KPIGoalAssessment g join T_KPIKeyArea k on(g.T_KPIKeyArea_id=k.T_KPIKeyArea_id) where k.T_KPIKeyArea_ID="
				+ ParentRecordID + "";
		BigDecimal KRAWgt = DB.getSQLValueBD(null, sqlKRA);
		if (KRAWgt == null)
			KRAWgt = Env.ZERO;

		KRAWgt = (KRAWgt.subtract(weightValue)).add(weightSet);
		// end KRA total

		// System.out.print("\n"+twgt);
		twgt = (twgt.subtract(weightValue)).add(weightSet);
		if (twgt.compareTo(new BigDecimal(100)) == 1) {
			mTab.setValue("Weight", Env.ZERO);
			mTab.setValue("Mark", Env.ZERO);
			twgt = twgt.subtract(weightSet);
			tscore = tscore.subtract(totalMark);
			KRAWgt = KRAWgt.subtract(weightSet);
			mTab.fireDataStatusEEvent("Warning:", "Total Weightage should not be more than 100", false);
		}

		// update Employee Weightage with all KPI weightage under selected employee
		String sqlUpdateTotalScore = "Update T_KPIEmployee set score=" + tscore + ",TotalWeight=" + twgt
				+ " where T_KPIEmployee_id=" + T_KPIEmployee_id + "";
		DB.executeUpdate(sqlUpdateTotalScore);

		// update KRA Weightage with total KPI weightage under selected KRA
		String sqlUpdateKRAWgt = "Update T_KPIKeyArea set score=" + KRAWgt + " where T_KPIKeyArea_ID=" + ParentRecordID
				+ "";
		DB.executeUpdate(sqlUpdateKRAWgt);

		return "";
	}

	private void getRecordID(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		String sql = "";
		recordID = mTab.getRecord_ID();
		if (recordID > 0) {
			sql = "select HR_Employee_ID,dateFrom,DateTo from T_kpiemployee  where T_kpiemployee_id=" + recordID + "";

			try {
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					employeeID = rs.getInt("HR_Employee_ID");
					FromDate = rs.getTimestamp("dateFrom");
					toDate = rs.getTimestamp("DateTo");
				}
			} catch (Exception e) {
				log.severe("main - " + e);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		}
	}

	public String behaviouralWeight(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
 
		BigDecimal m1 = Env.ZERO;
		BigDecimal selectedMarks = (BigDecimal) value;
		// if(selectedMarks.compareTo(Env.ZERO)==0) return "";
		String columnname = mField.getColumnName();
		BigDecimal totalMark = Env.ZERO;
		BigDecimal rating = Env.ZERO;
		BigDecimal tscore = Env.ZERO;
		BigDecimal twgt = Env.ZERO;
		BigDecimal FinalWgt = Env.ZERO;

		String sqlmark = "select (weight1+weight2+weight3+weight4+weight5+weight6+weight7+weight8+weight9+weight10)  from T_KPIBehaviour where T_KPIBehaviour_id="
				+ mTab.getRecord_ID() + "";
		twgt = DB.getSQLValueBD(null, sqlmark);
		if (twgt == null)
			twgt = Env.ZERO;
		String SavedWgt = "select  " + columnname + " from T_KPIBehaviour where T_KPIBehaviour_id="
				+ mTab.getRecord_ID() + "";
		BigDecimal SavedWgtValue = DB.getSQLValueBD(null, SavedWgt);
		if (SavedWgtValue == null)
			SavedWgtValue = Env.ZERO;
		FinalWgt = (twgt.subtract(SavedWgtValue).add(selectedMarks));

		try {
			m1 = selectedMarks;
			if (columnname.equals("Weight1")) {
				String ratingValue = (String) mTab.getValue("appraiserRating1");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore1", Env.ZERO);
					mTab.setValue("Weight1", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore1", totalMark);
				}
			} else if (columnname.equals("Weight2")) {
				String ratingValue = (String) mTab.getValue("appraiserRating2");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore2", Env.ZERO);
					mTab.setValue("Weight2", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore2", totalMark);
				}
			} else if (columnname.equals("Weight3")) {
				String ratingValue = (String) mTab.getValue("appraiserRating3");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore3", Env.ZERO);
					mTab.setValue("Weight3", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore3", totalMark);
				}
			} else if (columnname.equals("Weight4")) {
				String ratingValue = (String) mTab.getValue("appraiserRating4");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore4", Env.ZERO);
					mTab.setValue("Weight4", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore4", totalMark);
				}
			} else if (columnname.equals("Weight5")) {
				String ratingValue = (String) mTab.getValue("appraiserRating5");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore5", Env.ZERO);
					mTab.setValue("Weight5", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore5", totalMark);
				}
			} else if (columnname.equals("Weight6")) {
				String ratingValue = (String) mTab.getValue("appraiserRating6");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore6", Env.ZERO);
					mTab.setValue("Weight6", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore6", totalMark);
				}
			} else if (columnname.equals("Weight7")) {
				String ratingValue = (String) mTab.getValue("appraiserRating7");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore7", Env.ZERO);
					mTab.setValue("Weight7", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore7", totalMark);
				}
			} else if (columnname.equals("Weight8")) {
				String ratingValue = (String) mTab.getValue("appraiserRating8");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore8", Env.ZERO);
					mTab.setValue("Weight8", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore8", totalMark);
				}
			} else if (columnname.equals("Weight9")) {
				String ratingValue = (String) mTab.getValue("appraiserRating9");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore9", Env.ZERO);
					mTab.setValue("Weight9", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore9", totalMark);
				}
			} else if (columnname.equals("appraiserRating10")) {
				String ratingValue = (String) mTab.getValue("appraiserRating10");
				if (ratingValue != null)
					rating = new BigDecimal(ratingValue);
				totalMark = rating.multiply(m1).divide(new BigDecimal(100));
				if (FinalWgt.compareTo(new BigDecimal(100)) == 1) {
					mTab.setValue("kpiScore10", Env.ZERO);
					mTab.setValue("Weight10", Env.ZERO);
					mTab.fireDataStatusEEvent("Warning:", "Weightage is more than 100", false);
				} else {
					mTab.setValue("kpiScore10", totalMark);
				}
			}
		} catch (Exception e) {
		}
		return "";
	}

	public String behaviouralDateFrom(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		 
		Timestamp maxDate = null;
		String ext = "";
		getRecordID(ctx, windowNo, mTab, mField, value);

		Timestamp StartDate = (Timestamp) value;
		if (StartDate == null)
			return "";
		if (StartDate != null)
			FromDate = StartDate;
		if (employeeID == 0 && StartDate != null) {
			mTab.setValue("DateFrom", null);
			mTab.fireDataStatusEEvent("Warning:", "Select Employee First", false);
			return "";
		}
		if (toDate != null && StartDate.compareTo(toDate) == 1) {
			mTab.setValue("DateFrom", null);
			mTab.fireDataStatusEEvent("Warning:", "DateFrom can not be greater than DateTo ", false);
			return "";
		}
		if (recordID > 0) {
			ext = "and T_kpiemployee_id<" + recordID + "";
		}
		String sql = "select trunc(max(datefrom)) from T_KPIBehaviour  where hr_employee_id=" + employeeID + " " + ext;
		maxDate = DB.getSQLValueTS(null, sql);
		if (maxDate != null) {
			if (StartDate.compareTo(maxDate) == 0 || StartDate.compareTo(maxDate) == -1) {
				mTab.setValue("DateFrom", null);
				mTab.fireDataStatusEEvent("Warning:", "Date from already exist or less than existing date", false);
				return "";
			}
		}
		return "";
	}

	public String behaviouralDateTo(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

	 
		getRecordID(ctx, windowNo, mTab, mField, value);
		Timestamp endDate = (Timestamp) value;
		if (endDate == null)
			return "";
		if (endDate != null)
			toDate = endDate;
		if (FromDate == null) {
			mTab.setValue("dateTo", null);
			mTab.fireDataStatusEEvent("Warning:", "Select Date From first", false);
			return "";
		}
		if (FromDate.compareTo(endDate) == 1) {
			mTab.setValue("dateTo", null);
			mTab.fireDataStatusEEvent("Warning:", "DateTo less than DateFrom ", false);
			return "";
		}
		return "";
	}

	public String behaviouralMark(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 
		String selectedMarks = (String) value;

		String QualityRating = (String) mTab.getValue("appraiserrating1");
		String quantity = (String) mTab.getValue("appraiserrating2");
		String JobKnowledge = (String) mTab.getValue("appraiserrating3");
		String Cooperation = (String) mTab.getValue("appraiserrating4");
		String Judgment = (String) mTab.getValue("appraiserrating5");
		String Attendance = (String) mTab.getValue("appraiserrating6");
		String Planning = (String) mTab.getValue("appraiserrating7");
		String Creativity = (String) mTab.getValue("appraiserrating8");
		String Communication = (String) mTab.getValue("appraiserrating9");
		String Supervisory = (String) mTab.getValue("appraiserrating10");
		///
		BigDecimal totalMark = Env.ZERO;
		System.out.println("Selected Marks:" + selectedMarks);
		if (selectedMarks == null || selectedMarks.length() == 0 || selectedMarks == "") {
//return "";
			selectedMarks = "";
			mTab.setValue("kpiFinalScore", Env.ZERO);
		}

		try {

			//// set individual score//////
			BigDecimal mark = Env.ZERO;
			if (selectedMarks == "" || selectedMarks == null) {
				mark = Env.ZERO;
			} else {
				mark = new BigDecimal(selectedMarks);
			}

			String columnname = mField.getColumnName();
			System.out.println("columnname" + columnname);

			if (columnname.equals("appraiserRating1")) {
				mTab.setValue("kpiScore1", mark);
			} else if (columnname.equals("appraiserRating2")) {
				mTab.setValue("kpiScore2", mark);
			} else if (columnname.equals("appraiserRating3")) {
				mTab.setValue("kpiScore3", mark);
			} else if (columnname.equals("appraiserRating4")) {
				mTab.setValue("kpiScore4", mark);
			} else if (columnname.equals("appraiserRating5")) {
				mTab.setValue("kpiScore5", mark);
			} else if (columnname.equals("appraiserRating6")) {
				mTab.setValue("kpiScore6", mark);
			} else if (columnname.equals("appraiserRating7")) {
				mTab.setValue("kpiScore7", mark);
			} else if (columnname.equals("appraiserRating8")) {
				mTab.setValue("kpiScore8", mark);
			} else if (columnname.equals("appraiserRating9")) {
				mTab.setValue("kpiScore9", mark);
			} else if (columnname.equals("appraiserRating10")) {
				mTab.setValue("kpiScore10", mark);
			}
			/// end individual score////

			/////// Set Final score//////////

			BigDecimal m1 = QualityRating != null ? new BigDecimal(QualityRating) : BigDecimal.ZERO;
			BigDecimal m2 = quantity != null ? new BigDecimal(quantity) : BigDecimal.ZERO;
			BigDecimal m3 = JobKnowledge != null ? new BigDecimal(JobKnowledge) : BigDecimal.ZERO;
			BigDecimal m4 = Cooperation != null ? new BigDecimal(Cooperation) : BigDecimal.ZERO;
			BigDecimal m5 = Judgment != null ? new BigDecimal(Judgment) : BigDecimal.ZERO;
			BigDecimal m6 = Attendance != null ? new BigDecimal(Attendance) : BigDecimal.ZERO;
			BigDecimal m7 = Planning != null ? new BigDecimal(Planning) : BigDecimal.ZERO;
			BigDecimal m8 = Creativity != null ? new BigDecimal(Creativity) : BigDecimal.ZERO;
			BigDecimal m9 = Communication != null ? new BigDecimal(Communication) : BigDecimal.ZERO;
			BigDecimal m10 = Supervisory != null ? new BigDecimal(Supervisory) : BigDecimal.ZERO;
			
			
			BigDecimal mN = (totalMark.add(m1).add(m2).add(m3).add(m4).add(m5).add(m6).add(m7).add(m8).add(m9).add(m10))
					.divide(new BigDecimal(10));
			
			
			mTab.setValue("kpiFinalScore", mN);
//end set final score/////

		} catch (Exception e) {

		}

		return "";
	}

}
