package org.sysnova.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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

public class CalloutDriverTest implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutDriverTest.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_DriverEvaluation")) {

		    if (columnName.equalsIgnoreCase("LaneManage")
		        || columnName.equalsIgnoreCase("SeatBeltManage")
		        || columnName.equalsIgnoreCase("CheckUpVehicle")
		        || columnName.equalsIgnoreCase("MandatoryDoc")
		        || columnName.equalsIgnoreCase("SafetyEquipSpareTools")
		        || columnName.equalsIgnoreCase("UniformRefJacket")
		        || columnName.equalsIgnoreCase("MonEngStartingPhase")
		        || columnName.equalsIgnoreCase("SpeedManage")
		        || columnName.equalsIgnoreCase("Overtaking")
		        || columnName.equalsIgnoreCase("DrivingStyle")
		        || columnName.equalsIgnoreCase("ParkingVehicle")
		        || columnName.equalsIgnoreCase("PhysicalCondition")
		        || columnName.equalsIgnoreCase("MentalCondition")
		        || columnName.equalsIgnoreCase("Positiveness")
		        || columnName.equalsIgnoreCase("Accelerator")
		        || columnName.equalsIgnoreCase("Clutch")
		        || columnName.equalsIgnoreCase("FootBrake")
		        || columnName.equalsIgnoreCase("Steering")
		        || columnName.equalsIgnoreCase("HandBrake")
		        || columnName.equalsIgnoreCase("Turning")
		        || columnName.equalsIgnoreCase("Gear")
		        || columnName.equalsIgnoreCase("TrafficSignal")
		        || columnName.equalsIgnoreCase("RoadMarking")
		        || columnName.equalsIgnoreCase("RoadSign")
		        || columnName.equalsIgnoreCase("PhoneManage")
		        || columnName.equalsIgnoreCase("UseOfMirror")
		        || columnName.equalsIgnoreCase("MonitorInsCluster")
		        || columnName.equalsIgnoreCase("DefensiveDriving")
		        || columnName.equalsIgnoreCase("TrimCard")
		        || columnName.equalsIgnoreCase("RestManage")
		        || columnName.equalsIgnoreCase("BodyLanguage")
		        || columnName.equalsIgnoreCase("DrivingManageWeather")) {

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
		//
		if (tableName.equalsIgnoreCase("T_ToolsEntry")) {
		    if (columnName.equalsIgnoreCase("HR_Employee_ID")) {

		        if (mField.getValue() != null) {
		            if (value != null) {
		                return employee(ctx, WindowNo, mTab, mField, value);
		            }
		        }

		    }
		}
		
		return null;
	}

	PreparedStatement pstmt = null;
	ResultSet rs = null;
	static int employeeID = 0;
	// static Timestamp FromDate=null;
	// static Timestamp toDate=null;
	static int recordID = 0;

	public String employee(Properties ctx, int windowNo, GridTab mTab,
			GridField mField, Object value)   {
		// Integer suID = 0;
		// Integer ssuID = 0;
 

		getRecordID(ctx, windowNo, mTab, mField, value);

		Integer HR_Employee_ID = (Integer) value;
		if (HR_Employee_ID == null)
			HR_Employee_ID = 0;
		employeeID = HR_Employee_ID;

		/*
		 * String sql =
		 * "select su.ad_user_id as suID,ssu.ad_user_id as ssuID,hr_employee_id as empID "
		 * +
		 * " from hr_employee e join c_bpartner bp on(e.c_bpartner_id=bp.c_bpartner_id) join ad_user u on(bp.c_bpartner_id=u.c_bpartner_id) "
		 * +
		 * " join ad_user su on(u.supervisor_id=su.ad_user_id) left join ad_user ssu on(su.supervisor_id=ssu.ad_user_id) "
		 * + " where e.hr_employee_id=" + HR_Employee_ID + ""; try { pstmt =
		 * DB.prepareStatement(sql.toString(), null); rs = pstmt.executeQuery();
		 * while (rs.next()) { suID = rs.getInt(1); ssuID = rs.getInt(2); } }
		 * catch (Exception e) { log.severe("main - " + e); } finally {
		 * DB.close(rs, pstmt); rs = null; pstmt = null; }
		 */
		if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";
		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);
		mTab.setValue("Value", EmpObj.getValue());
		mTab.setValue("HR_Department_ID",
				new Integer(EmpObj.getHR_Department_ID()));
		mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID()));
		// mTab.setValue("StartDate", EmpObj.getStartDate());
		mTab.setValue("AD_Org_ID", EmpObj.getAD_Org_ID());
		/*
		 * if(suID!=0) mTab.setValue("HR_EmployeeApraiser_ID", suID);
		 * if(ssuID!=0) mTab.setValue("HR_EmployeeReviewer_ID", ssuID);
		 */
		EmpObj = null;
		return "";
	}

	private void getRecordID(Properties ctx, int windowNo, GridTab mTab,
			GridField mField, Object value) {
		String sql = "";
		recordID = mTab.getRecord_ID();
		if (recordID > 0) {
			sql = "select HR_Employee_ID from T_DriverEvaluation  where T_DriverEvaluation_ID="
					+ recordID + "";
			try {
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					employeeID = rs.getInt("HR_Employee_ID");
					/*
					 * FromDate=rs.getTimestamp("dateFrom");
					 * toDate=rs.getTimestamp("DateTo");
					 */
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

	public String behaviouralMark(Properties ctx, int windowNo, GridTab mTab,
			GridField mField, Object value)  {

		 
		try {

			String Accelerator = (String) mTab.getValue("Accelerator");
			String BodyLanguage = (String) mTab.getValue("BodyLanguage");
			String CheckUpVehicle = (String) mTab.getValue("CheckUpVehicle");
			String Clutch = (String) mTab.getValue("Clutch");
			String DefensiveDriving = (String) mTab
					.getValue("DefensiveDriving");

			String DrivingManageWeather = (String) mTab
					.getValue("DrivingManageWeather");
			String DrivingStyle = (String) mTab.getValue("DrivingStyle");
			String FootBrake = (String) mTab.getValue("FootBrake");
			String Gear = (String) mTab.getValue("Gear");
			String HandBrake = (String) mTab.getValue("HandBrake");

			String LaneManage = (String) mTab.getValue("LaneManage");
			String MandatoryDoc = (String) mTab.getValue("MandatoryDoc");
			String MentalCondition = (String) mTab.getValue("MentalCondition");
			String MonEngStartingPhase = (String) mTab
					.getValue("MonEngStartingPhase");
			String MonitorInsCluster = (String) mTab
					.getValue("MonitorInsCluster");

			String Overtaking = (String) mTab.getValue("Overtaking");
			String ParkingVehicle = (String) mTab.getValue("ParkingVehicle");
			String PhoneManage = (String) mTab.getValue("PhoneManage");
			String PhysicalCondition = (String) mTab
					.getValue("PhysicalCondition");
			String Positiveness = (String) mTab.getValue("Positiveness");

			String RestManage = (String) mTab.getValue("RestManage");
			String RoadMarking = (String) mTab.getValue("RoadMarking");
			String RoadSign = (String) mTab.getValue("RoadSign");
			String SafetyEquipSpareTools = (String) mTab
					.getValue("SafetyEquipSpareTools");
			String SeatBeltManage = (String) mTab.getValue("SeatBeltManage");

			String SpeedManage = (String) mTab.getValue("SpeedManage");
			String Steering = (String) mTab.getValue("Steering");
			String TrafficSignal = (String) mTab.getValue("TrafficSignal");
			String TrimCard = (String) mTab.getValue("TrimCard");
			String Turning = (String) mTab.getValue("Turning");

			String UniformRefJacket = (String) mTab
					.getValue("UniformRefJacket");
			String UseOfMirror = (String) mTab.getValue("UseOfMirror");

			BigDecimal m1 = Env.ZERO, m2 = Env.ZERO, m3 = Env.ZERO, m4 = Env.ZERO, m5 = Env.ZERO;
			BigDecimal m6 = Env.ZERO, m7 = Env.ZERO, m8 = Env.ZERO, m9 = Env.ZERO, m10 = Env.ZERO;
			BigDecimal m11 = Env.ZERO, m12 = Env.ZERO, m13 = Env.ZERO, m14 = Env.ZERO, m15 = Env.ZERO;
			BigDecimal m16 = Env.ZERO, m17 = Env.ZERO, m18 = Env.ZERO, m19 = Env.ZERO, m20 = Env.ZERO;
			BigDecimal m21 = Env.ZERO, m22 = Env.ZERO, m23 = Env.ZERO, m24 = Env.ZERO, m25 = Env.ZERO;
			BigDecimal m26 = Env.ZERO, m27 = Env.ZERO, m28 = Env.ZERO, m29 = Env.ZERO, m30 = Env.ZERO;
			BigDecimal m31 = Env.ZERO, m32 = Env.ZERO, m33 = Env.ZERO, m34 = Env.ZERO, m35 = Env.ZERO;
			BigDecimal m36 = Env.ZERO, m37 = Env.ZERO, m38 = Env.ZERO, m39 = Env.ZERO, m40 = Env.ZERO;
			BigDecimal m41 = Env.ZERO, m42 = Env.ZERO, m43 = Env.ZERO, m44 = Env.ZERO;

			BigDecimal s1 = Env.ZERO, s2 = Env.ZERO, s3 = Env.ZERO, s4 = Env.ZERO, s5 = Env.ZERO, s6 = Env.ZERO;

			BigDecimal two = new BigDecimal(2.0);
			BigDecimal three = new BigDecimal(3.0);
			BigDecimal four = new BigDecimal(4.0);
			BigDecimal five = new BigDecimal(5.0);
			BigDecimal six = new BigDecimal(6.0);
			BigDecimal seven = new BigDecimal(7.0);

			// ##### Pro-Activeness

			if (CheckUpVehicle == null)
				m1 = Env.ZERO;
			else if (employeeID > 0) {
				m1 = new BigDecimal(CheckUpVehicle);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (MandatoryDoc == null)
				m2 = Env.ZERO;
			else if (employeeID > 0) {
				m2 = new BigDecimal(MandatoryDoc);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (SafetyEquipSpareTools == null)
				m3 = Env.ZERO;
			else if (employeeID > 0) {
				m3 = new BigDecimal(SafetyEquipSpareTools);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (UniformRefJacket == null)
				m4 = Env.ZERO;
			else if (employeeID > 0) {
				m4 = new BigDecimal(UniformRefJacket);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (MonEngStartingPhase == null)
				m5 = Env.ZERO;
			else if (employeeID > 0) {
				m5 = new BigDecimal(MonEngStartingPhase);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (SeatBeltManage == null)
				m6 = Env.ZERO;
			else if (employeeID > 0) {
				m6 = new BigDecimal(SeatBeltManage);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			m7 = m1.add(m2).add(m3).add(m4).add(m5).add(m6);
			m8 = m7.divide(six, 2, RoundingMode.CEILING);
			s1 = m8.multiply(two);
			mTab.setValue("ProActive_S", s1);

			// ########## Driving Skills

			if (DrivingStyle == null)
				m9 = Env.ZERO;
			else if (employeeID > 0) {
				m9 = new BigDecimal(DrivingStyle);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (LaneManage == null)
				m10 = Env.ZERO;
			else if (employeeID > 0) {
				m10 = new BigDecimal(LaneManage);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (SpeedManage == null)
				m11 = Env.ZERO;
			else if (employeeID > 0) {
				m11 = new BigDecimal(SpeedManage);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (Overtaking == null)
				m12 = Env.ZERO;
			else if (employeeID > 0) {
				m12 = new BigDecimal(Overtaking);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (Turning == null)
				m13 = Env.ZERO;
			else if (employeeID > 0) {
				m13 = new BigDecimal(Turning);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			m14 = m9.add(m10).add(m11).add(m12).add(m13);
			m15 = m14.divide(five, 2, RoundingMode.CEILING);
			s2 = m15.multiply(five);
			mTab.setValue("DrivingSkills_S", s2);

			// ########## Discipline

			if (TrafficSignal == null)
				m16 = Env.ZERO;
			else if (employeeID > 0) {
				m16 = new BigDecimal(TrafficSignal);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (RoadMarking == null)
				m17 = Env.ZERO;
			else if (employeeID > 0) {
				m17 = new BigDecimal(RoadMarking);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (RoadSign == null)
				m18 = Env.ZERO;
			else if (employeeID > 0) {
				m18 = new BigDecimal(RoadSign);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (PhoneManage == null)
				m19 = Env.ZERO;
			else if (employeeID > 0) {
				m19 = new BigDecimal(PhoneManage);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			m20 = m16.add(m17).add(m18).add(m19);
			m21 = m20.divide(four);
			s3 = m21.multiply(three);
			mTab.setValue("Discipline_S", s3);

			// ########### Safety Priority

			if (UseOfMirror == null)
				m22 = Env.ZERO;
			else if (employeeID > 0) {
				m22 = new BigDecimal(UseOfMirror);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (MonitorInsCluster == null)
				m23 = Env.ZERO;
			else if (employeeID > 0) {
				m23 = new BigDecimal(MonitorInsCluster);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (DefensiveDriving == null)
				m24 = Env.ZERO;
			else if (employeeID > 0) {
				m24 = new BigDecimal(DefensiveDriving);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (DrivingManageWeather == null)
				m25 = Env.ZERO;
			else if (employeeID > 0) {
				m25 = new BigDecimal(DrivingManageWeather);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (TrimCard == null)
				m26 = Env.ZERO;
			else if (employeeID > 0) {
				m26 = new BigDecimal(TrimCard);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (RestManage == null)
				m27 = Env.ZERO;
			else if (employeeID > 0) {
				m27 = new BigDecimal(RestManage);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (ParkingVehicle == null)
				m28 = Env.ZERO;
			else if (employeeID > 0) {
				m28 = new BigDecimal(ParkingVehicle);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			m29 = m22.add(m23).add(m24).add(m25).add(m26).add(m27).add(m28);
			m30 = m29.divide(seven, 2, RoundingMode.CEILING);
			s4 = m30.multiply(four);
			mTab.setValue("SafetyPriority_S", s4);

			// ########### Driver's Mood

			if (PhysicalCondition == null)
				m31 = Env.ZERO;
			else if (employeeID > 0) {
				m31 = new BigDecimal(PhysicalCondition);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (MentalCondition == null)
				m32 = Env.ZERO;
			else if (employeeID > 0) {
				m32 = new BigDecimal(MentalCondition);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (BodyLanguage == null)
				m33 = Env.ZERO;
			else if (employeeID > 0) {
				m33 = new BigDecimal(BodyLanguage);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (Positiveness == null)
				m34 = Env.ZERO;
			else if (employeeID > 0) {
				m34 = new BigDecimal(Positiveness);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			m35 = m31.add(m32).add(m33).add(m34);
			m36 = m35.divide(four, 2, RoundingMode.CEILING);
			s5 = m36.multiply(two);
			mTab.setValue("DriverMood_S", s5);

			// ##### Control on vehicle

			if (Accelerator == null)
				m37 = Env.ZERO;
			else if (employeeID > 0) {
				m37 = new BigDecimal(Accelerator);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (Clutch == null)
				m38 = Env.ZERO;
			else if (employeeID > 0) {
				m38 = new BigDecimal(Clutch);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (Gear == null)
				m39 = Env.ZERO;
			else if (employeeID > 0) {
				m39 = new BigDecimal(Gear);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (FootBrake == null)
				m40 = Env.ZERO;
			else if (employeeID > 0) {
				m40 = new BigDecimal(FootBrake);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (Steering == null)
				m41 = Env.ZERO;
			else if (employeeID > 0) {
				m41 = new BigDecimal(Steering);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			if (HandBrake == null)
				m42 = Env.ZERO;
			else if (employeeID > 0) {
				m42 = new BigDecimal(HandBrake);
			} else {
				mTab.fireDataStatusEEvent("Warning:",
						"Insert Driver Name First", false);
				return "";
			}

			m43 = m37.add(m38).add(m39).add(m40).add(m41).add(m42);
			m44 = m43.divide(six, 2, RoundingMode.CEILING);
			s6 = m44.multiply(four);
			mTab.setValue("ControlOnVehicle_S", s6);

			score = s1.add(s2).add(s3).add(s4).add(s5).add(s6);

			mTab.setValue("FinalScore", score);
		} catch (Exception e) {
			e.getStackTrace();
		}
		return "";
	}
}