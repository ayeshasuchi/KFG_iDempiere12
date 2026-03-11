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

public class CalloutHRConfirmation implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutHRConfirmation.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_HR_NMConfirmation")) {

		    if (columnName.equalsIgnoreCase("appraiserRating1")
		        || columnName.equalsIgnoreCase("appraiserRating2")
		        || columnName.equalsIgnoreCase("appraiserRating3")
		        || columnName.equalsIgnoreCase("appraiserRating4")
		        || columnName.equalsIgnoreCase("appraiserRating5")) {

		        if (value != null) {
		            return behaviouralMark(ctx, WindowNo, mTab, mField, value);
		        }
		    }

		    if (columnName.equalsIgnoreCase("HR_Employee_ID")) {
		        if (value != null) {
		            return employee(ctx, WindowNo, mTab, mField, value);
		        }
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
		mTab.setValue("AD_Org_ID", EmpObj.getAD_Org_ID());
		if (suID != 0)
			mTab.setValue("HR_EmployeeApraiser_ID", suID);
		if (ssuID != 0)
			mTab.setValue("HR_EmployeeReviewer_ID", ssuID);

		EmpObj = null;
		return "";
	}

	private void getRecordID(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		String sql = "";
		recordID = mTab.getRecord_ID();
		if (recordID > 0) {
			sql = "select HR_Employee_ID,dateFrom,DateTo from T_HR_NMConfirmation  where T_HR_NMConfirmation_id="
					+ recordID + "";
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

	BigDecimal score = Env.ZERO;

	public String behaviouralMark(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 
		try {
			String QualityRating = (String) mTab.getValue("appraiserrating1");
			String quantity = (String) mTab.getValue("appraiserrating2");
			String JobKnowledge = (String) mTab.getValue("appraiserrating3");
			String Cooperation = (String) mTab.getValue("appraiserrating4");
			String Judgment = (String) mTab.getValue("appraiserrating5");

			BigDecimal w1 = (BigDecimal) mTab.getValue("Weight1");
			BigDecimal w2 = (BigDecimal) mTab.getValue("Weight2");
			BigDecimal w3 = (BigDecimal) mTab.getValue("Weight3");
			BigDecimal w4 = (BigDecimal) mTab.getValue("Weight4");
			BigDecimal w5 = (BigDecimal) mTab.getValue("Weight5");

			BigDecimal m1, m2, m3, m4, m5 = Env.ZERO;
			BigDecimal s1, s2, s3, s4, s5 = Env.ZERO;

			if (QualityRating == null)
				m1 = Env.ZERO;
			else
				m1 = new BigDecimal(QualityRating);

			s1 = m1.multiply(w1).divide(Env.ONEHUNDRED);
			mTab.setValue("kpiScore1", s1);

			if (quantity == null)
				m2 = Env.ZERO;
			else
				m2 = new BigDecimal(quantity);

			s2 = m2.multiply(w2).divide(Env.ONEHUNDRED);
			mTab.setValue("kpiScore2", s2);

			if (JobKnowledge == null)
				m3 = Env.ZERO;
			else
				m3 = new BigDecimal(JobKnowledge);

			s3 = m3.multiply(w3).divide(Env.ONEHUNDRED);
			mTab.setValue("kpiScore3", s3);

			if (Cooperation == null)
				m4 = Env.ZERO;
			else
				m4 = new BigDecimal(Cooperation);

			s4 = m4.multiply(w4).divide(Env.ONEHUNDRED);
			mTab.setValue("kpiScore4", s4);

			if (Judgment == null)
				m5 = Env.ZERO;
			else
				m5 = new BigDecimal(Judgment);

			s5 = m5.multiply(w5).divide(Env.ONEHUNDRED);
			mTab.setValue("kpiScore5", s5);

			score = s1.add(s2).add(s3).add(s4).add(s5);
			mTab.setValue("Score", score);

		} catch (Exception e) {
			e.getStackTrace();
		}
		return "";
	}
}