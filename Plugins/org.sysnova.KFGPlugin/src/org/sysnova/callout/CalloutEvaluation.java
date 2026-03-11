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

public class CalloutEvaluation implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutEvaluation.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("HR_PerformanceEvaluation")) {

		    if (columnName.equalsIgnoreCase("QualityRating1")
		        || columnName.equalsIgnoreCase("Quantity1")
		        || columnName.equalsIgnoreCase("JobKnowledge1")
		        || columnName.equalsIgnoreCase("Cooperation1")
		        || columnName.equalsIgnoreCase("Attendance1")
		        || columnName.equalsIgnoreCase("Judgment1")
		        || columnName.equalsIgnoreCase("Planning1")
		        || columnName.equalsIgnoreCase("Creativity1")
		        || columnName.equalsIgnoreCase("Supervisory1")
		        || columnName.equalsIgnoreCase("Communication1")) {

		        if (value != null)
		            return mark1(ctx, WindowNo, mTab, mField, value);
		    }

		    if (columnName.equalsIgnoreCase("Attendance")
		        || columnName.equalsIgnoreCase("Communication")
		        || columnName.equalsIgnoreCase("Cooperation")
		        || columnName.equalsIgnoreCase("Creativity")
		        || columnName.equalsIgnoreCase("JobKnowledge")
		        || columnName.equalsIgnoreCase("Judgment")
		        || columnName.equalsIgnoreCase("Planning")
		        || columnName.equalsIgnoreCase("QualityRating")
		        || columnName.equalsIgnoreCase("quantity")
		        || columnName.equalsIgnoreCase("Supervisory")) {

		        if (value != null)
		            return mark(ctx, WindowNo, mTab, mField, value);
		    }

		    if (columnName.equalsIgnoreCase("IsExceedsJob")
		        || columnName.equalsIgnoreCase("IsMeetsJob")
		        || columnName.equalsIgnoreCase("IsMeetsMostJob")
		        || columnName.equalsIgnoreCase("IsNeedsImp")
		        || columnName.equalsIgnoreCase("IsNotMeets")
		        || columnName.equalsIgnoreCase("IsInadequate")) {

		        if (value != null)
		            return checkBox(ctx, WindowNo, mTab, mField, value);
		    }

		    if (columnName.equalsIgnoreCase("HR_Employee_ID")) {
		        if (value != null)
		            return employee(ctx, WindowNo, mTab, mField, value);
		    }
		}

		return null;
	}

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 
		Integer HR_Employee_ID = (Integer) value;
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;

		if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";
		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);
		mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID()));
		mTab.setValue("StartDate", EmpObj.getStartDate());

		// Now for Date of last promotion
		sql = "SELECT max(servicedate) FROM HR_History WHERE type='P' AND HR_Employee_ID=? ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, EmpObj.getHR_Employee_ID());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				serviceDate = rs.getTimestamp(1);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (serviceDate != null)
			mTab.setValue("HR_DOLP", serviceDate);

		// Now for DOB of Emplyee
		sql = "SELECT firstsale FROM C_BPartner WHERE value = ? ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setString(1, EmpObj.getValue());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				dob = rs.getTimestamp(1);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		if (dob != null)
			mTab.setValue("HR_DOB", dob);

		EmpObj = null;
		return "";
	}

	public String mark(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

	 
		String selectedMarks = (String) value;
		String QualityRating = (String) mTab.getValue("QualityRating");
		String quantity = (String) mTab.getValue("quantity");
		String JobKnowledge = (String) mTab.getValue("JobKnowledge");
		String Cooperation = (String) mTab.getValue("Cooperation");
		String Judgment = (String) mTab.getValue("Judgment");
		String Attendance = (String) mTab.getValue("Attendance");
		String Planning = (String) mTab.getValue("Planning");
		String Creativity = (String) mTab.getValue("Creativity");
		String Communication = (String) mTab.getValue("Communication");
		String Supervisory = (String) mTab.getValue("Supervisory");
		BigDecimal totalMark = Env.ZERO;

		if (selectedMarks == null || selectedMarks.length() == 0)
			return "";

		try {
			BigDecimal m1 = Env.ZERO;
			if (QualityRating != null && !QualityRating.equals(""))
				m1 = new BigDecimal(QualityRating);

			BigDecimal m2 = Env.ZERO;
			if (quantity != null && !quantity.equals(""))
				m2 = new BigDecimal(quantity);

			BigDecimal m3 = Env.ZERO;
			if (JobKnowledge != null && !JobKnowledge.equals(""))
				m3 = new BigDecimal(JobKnowledge);

			BigDecimal m4 = Env.ZERO;
			if (Cooperation != null && !Cooperation.equals(""))
				m4 = new BigDecimal(Cooperation);

			BigDecimal m5 = Env.ZERO;
			if (Judgment != null && !Judgment.equals(""))
				m5 = new BigDecimal(Judgment);

			BigDecimal m6 = Env.ZERO;
			if (Attendance != null && !Attendance.equals(""))
				m6 = new BigDecimal(Attendance);

			BigDecimal m7 = Env.ZERO;
			if (Planning != null && !Planning.equals(""))
				m7 = new BigDecimal(Planning);

			BigDecimal m8 = Env.ZERO;
			if (Creativity != null && !Creativity.equals(""))
				m8 = new BigDecimal(Creativity);

			BigDecimal m9 = Env.ZERO;
			if (Communication != null && !Communication.equals(""))
				m9 = new BigDecimal(Communication);

			BigDecimal m10 = Env.ZERO;
			if (Supervisory != null && !Supervisory.equals(""))
				m10 = new BigDecimal(Supervisory);

			BigDecimal mN = (totalMark.add(m1).add(m2).add(m3).add(m4).add(m5).add(m6).add(m7).add(m8).add(m9).add(m10))
					.divide(new BigDecimal(10));
			mTab.setValue("TotalQty", mN);

			// int total1=Integer.valueOf(mN.intValue());
			BigDecimal total1 = mN;

			/// if (total1 >= 27)
			if (total1.compareTo(new BigDecimal(4.8)) >= 0) // ============Changed by shusmita on 27-05-2019 4.8 instead
															// of 5 total1 >=4.8
			{
				mTab.setValue("IsExceedsJob", "Y");
				mTab.setValue("IsMeetsMostJob", "N");
				mTab.setValue("IsMeetsJob", "N");
				mTab.setValue("IsInadequate", "N");
				mTab.setValue("IsNeedsImp", "N");
				mTab.setValue("IsNotMeets", "N"); // ============Added by shusmita on 27-05-2019

			} else if (total1.compareTo(new BigDecimal(4.8)) < 0 && total1.compareTo(new BigDecimal(4)) >= 0) // ============Changed
																												// by
																												// shusmita
																												// on
																												// 27-05-2019
																												// 4.8
																												// instead
																												// of 5
																												// total1
																												// < 4.8
																												// &&
																												// total1
																												// >= 4
			{
				mTab.setValue("IsExceedsJob", "N");
				mTab.setValue("IsMeetsMostJob", "Y");
				mTab.setValue("IsMeetsJob", "N");
				mTab.setValue("IsInadequate", "N");
				mTab.setValue("IsNeedsImp", "N");
				mTab.setValue("IsNotMeets", "N"); // ============Added by shusmita on 27-05-2019

			} else if (total1.compareTo(new BigDecimal(4)) < 0 && total1.compareTo(new BigDecimal(3)) >= 0) // ===========changed
																											// by
																											// shusmita
																											// total1 <
																											// 4 &&
																											// total1 >=
																											// 3
			{
				mTab.setValue("IsExceedsJob", "N");
				mTab.setValue("IsMeetsMostJob", "N");
				mTab.setValue("IsMeetsJob", "Y");
				mTab.setValue("IsInadequate", "N");
				mTab.setValue("IsNeedsImp", "N");
				mTab.setValue("IsNotMeets", "N"); // ============Added by shusmita on 27-05-2019

			} else if (total1.compareTo(new BigDecimal(3)) < 0 && total1.compareTo(new BigDecimal(2)) >= 0) // ===========changed
																											// by
																											// shusmita
																											// total1 <
																											// 3 &&
																											// total1 >=
																											// 2
			{
				mTab.setValue("IsExceedsJob", "N");
				mTab.setValue("IsMeetsMostJob", "N");
				mTab.setValue("IsMeetsJob", "N");
				mTab.setValue("IsInadequate", "Y");
				mTab.setValue("IsNeedsImp", "N");
				mTab.setValue("IsNotMeets", "N"); // ============Added by shusmita on 27-05-2019

			} else if (total1.compareTo(new BigDecimal(2)) < 0 && total1.compareTo(new BigDecimal(1)) >= 0) // =============changed
																											// by
																											// shusmita
																											// total1 <
																											// 2 &&
																											// total1 >=
																											// 1
			{
				mTab.setValue("IsExceedsJob", "N");
				mTab.setValue("IsMeetsMostJob", "N");
				mTab.setValue("IsMeetsJob", "N");
				mTab.setValue("IsInadequate", "N");
				mTab.setValue("IsNeedsImp", "Y");
				mTab.setValue("IsNotMeets", "N"); // ============Added by shusmita on 27-05-2019

			}
			// ============Added by shusmita on 27-05-2019 for Does not Meet Expectations
			else if (total1.compareTo(new BigDecimal(1)) < 0) {
				mTab.setValue("IsExceedsJob", "N");
				mTab.setValue("IsMeetsMostJob", "N");
				mTab.setValue("IsMeetsJob", "N");
				mTab.setValue("IsInadequate", "N");
				mTab.setValue("IsNeedsImp", "N");
				mTab.setValue("IsNotMeets", "Y");

			}

		} catch (Exception e) {

		}

		return "";
	}

//public String concurrent(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
//			throws AdempiereSystemError {    
//
//	if (isCalloutActive()) 
//	     return ""; 
//     if(mTab.getValue("HR_PerformanceEvaluation_ID")!=null)
//	 {  
//		 mTab.fireDataStatusEEvent ("Document processing is stated...","Processed", false); 
//	 	 mTab.setValue("Processed", "Y"); 
//     }      
//	return "";
//}

	public String checkBox(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

	 
		/*
		 * if(mTab.getValue("HR_PerformanceEvaluation_ID")!=null) {
		 * mTab.setValue("IsExceedsJob", "N"); mTab.setValue("IsNeedsImp", "N");
		 * mTab.setValue("IsInadequate", "N"); mTab.setValue("IsMeetsJob", "N");
		 * mTab.setValue("IsMeetsMostJob", "N"); mTab.setValue(mField, "Y"); }
		 */
		return "";
	}

	public String mark1(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 
		String selectedMarks = (String) value;
		String QualityRating = (String) mTab.getValue("QualityRating1");
		String quantity = (String) mTab.getValue("quantity1");
		String JobKnowledge = (String) mTab.getValue("JobKnowledge1");
		String Cooperation = (String) mTab.getValue("Cooperation1");
		String Judgment = (String) mTab.getValue("Judgment1");
		String Attendance = (String) mTab.getValue("Attendance1");
		String Planning = (String) mTab.getValue("Planning1");
		String Creativity = (String) mTab.getValue("Creativity1");
		String Communication = (String) mTab.getValue("Communication1");
		String Supervisory = (String) mTab.getValue("Supervisory1");
		BigDecimal totalMark = Env.ZERO;

		if (selectedMarks == null || selectedMarks.length() == 0)
			return "";

		try {
			BigDecimal m1 = new BigDecimal(QualityRating);
			BigDecimal m2 = new BigDecimal(quantity);
			BigDecimal m3 = new BigDecimal(JobKnowledge);
			BigDecimal m4 = new BigDecimal(Cooperation);
			BigDecimal m5 = new BigDecimal(Judgment);
			BigDecimal m6 = new BigDecimal(Attendance);
			BigDecimal m7 = new BigDecimal(Planning);
			BigDecimal m8 = new BigDecimal(Creativity);
			BigDecimal m9 = new BigDecimal(Communication);
			BigDecimal m10 = new BigDecimal(Supervisory);

			BigDecimal mN = (totalMark.add(m1).add(m2).add(m3).add(m4).add(m5).add(m6).add(m7).add(m8).add(m9).add(m10))
					.divide(new BigDecimal(10));
			mTab.setValue("TotalQty1", mN);

		} catch (Exception e) {

		}
		return "";
	}
}