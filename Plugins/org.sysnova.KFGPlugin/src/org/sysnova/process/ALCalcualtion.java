package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.model.MOrg;
import org.compiere.model.MYear;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;
import org.eevolution.model.MHRConcept;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.MHRMovement;
import org.eevolution.model.MHRProcess;
import org.eevolution.model.X_HR_Period;
import org.eevolution.model.X_T_HR_Movement;
import org.sysnova.model.X_T_HR_ALHistory;

/**
 * @author ayesha@Sysnova.com on: 23-12-2025
 */
public class ALCalcualtion extends SvrProcess {
	int p_C_Year_ID = 0;
	int p_AD_Org_ID = 0;
	int p_HR_Employee_ID = 0;
	int p_HR_Period_ID = 0;
	//
	ArrayList employeeDataList = new ArrayList();
	BigDecimal halfNumber = new BigDecimal(0.5);
	Timestamp processDate = null;
	boolean isCommit = true;
	String errmsg = "";
	int createdTotal = 0;
	//
	int NextYearID = 0;
	int prevYearID = 0;
	// Payment
	boolean isTest = false;
	public static int m_concept = 0;
	int HR_Process_ID = 0;
	MHRConcept concept = null;
	public static String m_columnType = "";
	public static String m_columnRef = "";
	int Payroll_C_DocType_ID = 0;
	int Payroll_ID = 0;
	int T_HR_Movement_ID = 0;
	int HR_Movement_ID = 0;
	MYear year = null;
	Timestamp yearEnd = null;
	Timestamp prevYearStart = null;
	Timestamp prevYearEnd = null;
	//

	protected void prepare() {
		for (ProcessInfoParameter para : getParameter()) {
			if (para.getParameterName().equals("C_Year_ID"))
				p_C_Year_ID = para.getParameterAsInt();
			else if (para.getParameterName().equals("AD_Org_ID"))
				p_AD_Org_ID = para.getParameterAsInt();
			else if (para.getParameterName().equals("HR_Employee_ID"))
				p_HR_Employee_ID = para.getParameterAsInt();
			else if (para.getParameterName().equals("DateTrx"))
				processDate = (Timestamp) para.getParameter();
			else if (para.getParameterName().equals("HR_Period_ID"))
				p_HR_Period_ID = para.getParameterAsInt();
			else if (para.getParameterName().equals("IsTest"))
				isTest = para.getParameterAsBoolean();
			else
				log.info("Parameter not found " + para.getParameterName());
		}
	}

	//
	@Override
	protected String doIt() throws Exception {
		if (processDate == null)
			processDate = new Timestamp(System.currentTimeMillis());
		processDate = Util.removeTime(processDate);
		//
		errmsg = "";
		createdTotal = 0;
		//
		getBasicData();
		// picking employee list and their annual days for the year
		employeeDataList.clear();
		getEmployeeData();

		// save data per employee in history table
		for (int i = 0; i < employeeDataList.size(); i++) {
			Vector line = (Vector) employeeDataList.get(i);
			calculateALForHistoryTable(line);
		}
		//
		return "@Created@=" + createdTotal + " of Total " + employeeDataList.size() + "\n" + errmsg;
	}

	private void getBasicData() {

		year = new MYear(Env.getCtx(), p_C_Year_ID, null);
		yearEnd = Timestamp.valueOf(year.getFiscalYear() + "-12-31" + " 00:00:00.0");
		prevYearStart = Timestamp
				.valueOf(Integer.valueOf(year.getFiscalYear()).intValue() - 1 + "-01-01" + " 00:00:00.0");
		prevYearEnd = Timestamp
				.valueOf(Integer.valueOf(year.getFiscalYear()).intValue() - 1 + "-12-31" + " 00:00:00.0");
		//
		String sql = " select HR_Concept_ID  from HR_Concept  where value ='7002' "; // Annual Leave Compensation
		m_concept = DB.getSQLValue(get_TrxName(), sql);
		//
		concept = new MHRConcept(getCtx(), m_concept, get_TrxName());
		m_columnType = concept.getColumnType();
		m_columnRef = concept.getType();
		//
		NextYearID = getNextYearID();
		prevYearID = getPrevYearID();
		//
		sql = " select C_DocType_ID from C_DocType  where name = 'Payroll' ";
		Payroll_C_DocType_ID = DB.getSQLValue(get_TrxName(), sql);
		//
	}

	private void calculateALForHistoryTable(Vector line) {
		// Transaction control flag
		isCommit = true;

		int empid = (Integer) line.get(0);
		int T_DisallowAL_ID = (Integer) line.get(7);
		MHREmployee emp = new MHREmployee(Env.getCtx(), empid, get_TrxName());

		// Leave calculation variables
		BigDecimal Taken_Leave_Current = Env.ZERO;
		BigDecimal Taken_Leave_Total = Env.ZERO;
		BigDecimal remaining_leave_forEncashAndCarry = Env.ZERO;
		BigDecimal encashable_leave = Env.ZERO;
		BigDecimal carryover_leave = Env.ZERO;
		BigDecimal discarded_leave = Env.ZERO;
		BigDecimal closing_leave = Env.ZERO;
		BigDecimal maxAllowAL_Leave = Env.ZERO;

		// Leave taken after/before encashment
		BigDecimal Leave_Till_Encash = Env.ZERO; // Leave taken till encash date // till today from next year Jan of
													// process year like (2025, need to pick of 26'jan)
		BigDecimal Leave_To_Subtract = Env.ZERO; // Leave already adjusted in previous year // from Jan to old year
													// encash date
		//
		String empvalue = "" + line.get(1);
		int ad_org_id = (Integer) line.get(2);

		// Max allowable AL carry forward (e.g., 40 / 60 days)
		if (emp.get_Value("MaxAmt") != null) {
			maxAllowAL_Leave = (BigDecimal) emp.get_Value("MaxAmt");
			if (maxAllowAL_Leave == null)
				maxAllowAL_Leave = Env.ZERO;
		} else {
			isCommit = false;
			errmsg = errmsg + "\n" + "max allowable AL Not found for Emp- " + empvalue;
		}

		BigDecimal presentDays = (BigDecimal) line.get(4);
		// AlEarnedForSelectedyear
		BigDecimal AlEarnedForSelectedyear = (BigDecimal) line.get(3);

		BigDecimal prevEarnedLeave = Env.ZERO;
		BigDecimal prevLeaveTaken = Env.ZERO;
		BigDecimal prevPresent = Env.ZERO;

		// (probation -> permanenet this year ) till emp start date
		if ((emp.getStartDate().after(prevYearStart))
				&& (emp.getStartDate().before(prevYearEnd) || emp.getStartDate().equals(prevYearEnd))) {

			String sql = " select (sum(present)/18) as totalAL, sum(annualleave)  annualleave , (sum(present)) present "
					+ " from hr_employee emp\n" + " join hr_attendance att on(emp.hr_employee_id=att.hr_employee_id)\n"
					+ " where  hr_period_id in(select distinct hr_period_id from hr_period hp where isactive='Y' and periodno <=12 and c_year_id = "
					+ prevYearID + "" + " and startdate >= (select hp.startdate from hr_period hp where '"
					+ emp.getStartDate() + "' between hp.startdate and hp.enddate " + "  and periodno <=12 )"
					+ " and enddate <=  '" + prevYearEnd + "' " + ")" + " and emp.hr_employee_ID  =  " + empid + " ";
			System.out.print(" more than 1 " + sql);
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					prevEarnedLeave = rs.getBigDecimal("totalAL");
					prevLeaveTaken = rs.getBigDecimal("annualleave");
					prevPresent = rs.getBigDecimal("present");
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql, e);
			} finally {
				DB.close(rs, pstmt);
			}

			//
			sql = "" + "SELECT\n" + "    count(h.servicedate::date + gs.day_offset) AS leave_date\n"
					+ "FROM hr_history h\n" + "JOIN generate_series(0, h.leavetaken - 1) AS gs(day_offset)\n"
					+ "     ON TRUE\n" + "WHERE h.leavetype in( 'ALL') \n" + "  AND h.hr_employee_id =  " + empid + "\n"
					+ "  and h.servicedate::date between  '" + emp.getStartDate() + "' and '" + prevYearEnd + "' ";

			BigDecimal lateLeavePrev = DB.getSQLValueBD(get_TrxName(), sql);
			if (lateLeavePrev == null)
				lateLeavePrev = Env.ZERO;
			if (prevLeaveTaken == null)
				prevLeaveTaken = Env.ZERO;
			if (prevEarnedLeave == null)
				prevEarnedLeave = Env.ZERO;
			if (prevPresent == null)
				prevPresent = Env.ZERO;
			prevLeaveTaken = prevLeaveTaken.add(lateLeavePrev);
			//
			AlEarnedForSelectedyear = AlEarnedForSelectedyear.add(prevEarnedLeave);
			presentDays = presentDays.add(prevPresent);
		}

		// get opening from previous year
		BigDecimal openingALAmt = getOpeningAL(empid);

		// check if exists record for this year pick else create new
		int T_HR_ALHistory_ID = getALAlreadyExist(empid);
		X_T_HR_ALHistory current_alHistory = new X_T_HR_ALHistory(Env.getCtx(), T_HR_ALHistory_ID, get_TrxName());
		// Total leave taken (all years)
		BigDecimal annualLeaveAttn = (BigDecimal) line.get(6);
		Taken_Leave_Total = annualLeaveAttn.add(getAnnualLateLeave(empid)).add(prevLeaveTaken);

		// Leave taken after year end till encash date
		Leave_Till_Encash = getLeave_Till_Encash(empid, NextYearID);

		// Leave already processed earlier // old record processing date
		Timestamp last_processed_date = getlast_processed_date(empid, prevYearID);
		if (last_processed_date != null) {
			Leave_To_Subtract = getLeave_To_Subtract(empid, last_processed_date);
		}
		//

		// only leave for selected year extracting opeing leave , need for 50%
		// seperation for encashmment
		Taken_Leave_Current = (Taken_Leave_Total).subtract(openingALAmt);
		if (Taken_Leave_Current.signum() <= 0)
			Taken_Leave_Current = Env.ZERO;

		//
		BigDecimal AlEarnedForSelectedyear_balance = AlEarnedForSelectedyear;
		BigDecimal leave_deduction = (Taken_Leave_Total.add(Leave_Till_Encash)).subtract(Leave_To_Subtract);
		// Deduct leave from opening first
		BigDecimal opening_reamining = openingALAmt;
		if (leave_deduction.compareTo(openingALAmt) > 0) {
			leave_deduction = leave_deduction.subtract(openingALAmt);
			opening_reamining = Env.ZERO;
			AlEarnedForSelectedyear_balance = AlEarnedForSelectedyear.subtract(leave_deduction);
		} else {
			opening_reamining = openingALAmt.subtract(leave_deduction);
		}

		// remaining_leave_forEncashAndCarry (only for current leave )
		remaining_leave_forEncashAndCarry = AlEarnedForSelectedyear_balance;
		if (T_DisallowAL_ID > 0 || remaining_leave_forEncashAndCarry.signum() <= 0) {
			encashable_leave = Env.ZERO;
			carryover_leave = remaining_leave_forEncashAndCarry;
		} else {
			// 50% encash, 50% carry forward
			encashable_leave = remaining_leave_forEncashAndCarry.multiply(halfNumber);
			carryover_leave = remaining_leave_forEncashAndCarry.subtract(encashable_leave);
		}

		// if adding carryoverleave , closing leave became greater than 60/40 days
		// (setup as employee) then it will be discarded & carryoverleave will be
		// reduced
		closing_leave = opening_reamining.add(carryover_leave);
		//
		if (closing_leave.compareTo(maxAllowAL_Leave) == 1) {
			// reduce closing_leave,carryover_leave and rest keep in discarded leave
			discarded_leave = closing_leave.subtract(maxAllowAL_Leave);
			closing_leave = closing_leave.subtract(discarded_leave);
			carryover_leave = carryover_leave.subtract(discarded_leave);
		}

		// save
		// opening_leave|earned_leave|taken_leave_total|taken_leave_current|remaining_leave|encashable_leave|carryover_leave|discarded_leave|closing_leave
		current_alHistory.setAD_Org_ID(ad_org_id);
		current_alHistory.setC_Year_ID(p_C_Year_ID);
		current_alHistory.setHR_Employee_ID(empid);
		current_alHistory.setValue(empvalue);
		current_alHistory.setPresent(presentDays);
		current_alHistory.setOpening_Leave(openingALAmt); // update or not
		current_alHistory.setEarned_Leave(AlEarnedForSelectedyear);
		current_alHistory.setTaken_Leave_Total(Taken_Leave_Total);
		current_alHistory.setTaken_Leave_Current(Taken_Leave_Current);
		current_alHistory.setRemaining_Leave(remaining_leave_forEncashAndCarry);
		current_alHistory.setEncashable_Leave(encashable_leave);
		current_alHistory.setCarryover_Leave(carryover_leave);
		current_alHistory.setDiscarded_Leave(discarded_leave);
		current_alHistory.setClosing_Leave(closing_leave);
		current_alHistory.setDateDoc(processDate);
		// encash data
		current_alHistory.setEncashment_Date(processDate);
		current_alHistory.setLeave_Till_Encash(Leave_Till_Encash);
		current_alHistory.setLeave_To_Subtract(Leave_To_Subtract);

		//
		if (!current_alHistory.save()) {
			isCommit = false;
			errmsg = errmsg + "\n" + "Not saved for Emp- " + empvalue;
		} else {
			// update next year

			if (NextYearID > 0) {
				int nextT_HR_ALHistory_ID = getNextALRecord(empid, NextYearID);
				//
				X_T_HR_ALHistory next_alHistory = new X_T_HR_ALHistory(Env.getCtx(), nextT_HR_ALHistory_ID,
						get_TrxName());
				next_alHistory.setAD_Org_ID(ad_org_id);
				next_alHistory.setC_Year_ID(NextYearID);
				next_alHistory.setHR_Employee_ID(empid);
				next_alHistory.setValue(empvalue);
				next_alHistory.setOpening_Leave(closing_leave);
				//
				if (!next_alHistory.save()) {
					isCommit = false;
					errmsg = errmsg + "\n" + "Next entry Not saved for Emp- " + empvalue;
				}
			}
		}

		// entry for salary payment
		BigDecimal perdaygross = (BigDecimal) line.get(5);
		
		HR_Process_ID = 0;
		String sql = " select HR_Process_ID from HR_Process  where AD_Org_ID = " + emp.getAD_Org_ID() + " and HR_Period_ID = "
				+ p_HR_Period_ID;
		HR_Process_ID = DB.getSQLValue(get_TrxName(), sql);
		int delete = DB.executeUpdate("DELETE FROM HR_Movement m WHERE HR_Process_ID = " +HR_Process_ID+" and C_BPartner_ID = "+ emp.getC_BPartner_ID(), get_TrxName());
		log.info("info HR_Movement deleted = "+ delete + " records");
		
		delete = DB.executeUpdate("DELETE FROM T_HR_Movement m WHERE HR_Process_ID = " +HR_Process_ID+"  and C_BPartner_ID =  "+ emp.getC_BPartner_ID(), get_TrxName());
		log.info("info HR_Movement deleted = "+ delete + " records");
		//		
		if (isCommit && encashable_leave.compareTo(Env.ZERO) == 1 && emp.isActive()) {
			saveMovement(emp, encashable_leave, perdaygross);
		}
		//
		// isCommit = false;
		//
		if (isCommit != false) {
			this.commit();
			createdTotal++;
		} else {
			this.rollback();
		}
	}

	private void saveMovement(MHREmployee emp, BigDecimal encashable_leave, BigDecimal perdaygross) {

		X_HR_Period period = new X_HR_Period(Env.getCtx(), p_HR_Period_ID, get_TrxName());
		MOrg org = new MOrg(Env.getCtx(), emp.getAD_Org_ID(), get_TrxName());
		
		Payroll_ID = 0;
		//
		String sql = " select HR_Payroll_ID from HR_Payroll  where AD_Org_ID = " + emp.getAD_Org_ID();
		Payroll_ID = DB.getSQLValue(get_TrxName(), sql);
		//
		

		sql = " select T_HR_Movement_ID from T_HR_Movement  where  HR_Process_ID = " + HR_Process_ID
				+ " AND C_BPartner_ID  =   " + emp.getC_BPartner_ID();
		T_HR_Movement_ID = DB.getSQLValue(get_TrxName(), sql);

		sql = " select HR_Movement_ID from HR_Movement  where  HR_Process_ID = " + HR_Process_ID
				+ " AND C_BPartner_ID  =   " + emp.getC_BPartner_ID();
		HR_Movement_ID = DB.getSQLValue(get_TrxName(), sql);
		//
		if (HR_Process_ID <= 0) {
			MHRProcess annualProcess = new MHRProcess(getCtx(), HR_Process_ID, get_TrxName());
			annualProcess.setName(org.getName() + "_" + period.getName());
			annualProcess.setC_DocTypeTarget_ID(Payroll_C_DocType_ID);
			annualProcess.setC_DocType_ID(Payroll_C_DocType_ID);
			annualProcess.setDateAcct(period.getEndDate());
			annualProcess.setHR_Payroll_ID(Payroll_ID);
			annualProcess.setAD_Org_ID(emp.getAD_Org_ID());
			annualProcess.setHR_Period_ID(p_HR_Period_ID);
			annualProcess.set_ValueOfColumn("IsExclude", true);
			annualProcess.setProcessed(true);
			//
			if (!annualProcess.save()) {
				isCommit = false;
				errmsg = errmsg + "\n" + "HR Process Not saved for Emp- " + emp.getValue();
			} else {
				HR_Process_ID = annualProcess.get_ID();
			}
		}

		//

		if (isTest) {

			X_T_HR_Movement tmovement = new X_T_HR_Movement(Env.getCtx(), T_HR_Movement_ID, get_TrxName());
			tmovement.setAD_Org_ID(emp.getAD_Org_ID());
			tmovement.setQty(encashable_leave);
			tmovement.setAmount(perdaygross.multiply(encashable_leave));
			tmovement.setTextMsg(period.getName());
			tmovement.setDescription(period.getName());
			tmovement.setServiceDate(period.getStartDate());
			tmovement.setC_BPartner_ID(emp.getC_BPartner_ID());
			tmovement.setHR_Concept_ID(m_concept);
			tmovement.setHR_Concept_Category_ID(concept.getHR_Concept_Category_ID());
			tmovement.setHR_Process_ID(HR_Process_ID);
			tmovement.setHR_Department_ID(emp.getHR_Department_ID());
			tmovement.setHR_Job_ID(emp.getHR_Job_ID());
			tmovement.setColumnType(m_columnType);
			// tmovement.setAD_Rule_ID(AD_Rule_ID);
			tmovement.setValidFrom(period.getStartDate());
			tmovement.setValidTo(period.getEndDate());
			// tmovement.setIsPrinted(isPrinted);
			// tmovement.setIsRegistered(isRegistered);
			// tmovement.setC_Activity_ID(C_Activity_ID);
			tmovement.setProcessed(true);
			tmovement.save();

		} else {

			MHRMovement movement = new MHRMovement(Env.getCtx(), HR_Movement_ID, get_TrxName());

			if (movement.isProcessed()) {
				isCommit = false;
				errmsg = errmsg + "\n" + "PaySlip already saved for Emp- " + emp.getValue();
			}

			movement.setQty(encashable_leave);
			movement.setAmount(perdaygross.multiply(encashable_leave));
			movement.setTextMsg(period.getName());
			movement.setDescription(period.getName());
			movement.setServiceDate(period.getStartDate());
			movement.setC_BPartner_ID(emp.getC_BPartner_ID());
			movement.setHR_Concept_ID(m_concept);
			movement.setHR_Concept_Category_ID(concept.getHR_Concept_Category_ID());
			movement.setHR_Process_ID(HR_Process_ID);
			movement.setHR_Department_ID(emp.getHR_Department_ID());
			movement.setHR_Job_ID(emp.getHR_Job_ID());
			movement.setColumnType(m_columnType);
			// movement.setAD_Rule_ID(AD_Rule_ID);
			movement.setValidFrom(period.getStartDate());
			movement.setValidTo(period.getEndDate());
			// movement.setIsPrinted(isPrinted);
			// movement.setIsRegistered(isRegistered);
			// movement.setC_Activity_ID(C_Activity_ID);
			movement.setProcessed(true);
			if (!movement.save()) {
				isCommit = false;
				errmsg = errmsg + "\n" + "PaySlip not saved for Emp- " + emp.getValue();
			}
		}
	}

	private Timestamp getlast_processed_date(int empid, int prevYearID) {
		String sql = "select Encashment_Date from t_hr_alhistory " + " where c_year_id = " + prevYearID
				+ " and hr_employee_id = " + empid + " ";
		Timestamp date = DB.getSQLValueTS(get_TrxName(), sql);
		return date;
	}

	private BigDecimal getLeave_To_Subtract(int empid, Timestamp last_processed_date) {

		String esql = "";

		if (last_processed_date.before(processDate)) {
			// esql = " AND h.servicedate::date <= '"+last_processed_date+"'::date " ;
		}
		String AviledAL = "" + "SELECT\n" + "    count(h.servicedate::date + gs.day_offset) AS leave_date\n"
				+ "FROM hr_history h\n" + "JOIN generate_series(0, h.leavetaken - 1) AS gs(day_offset)\n"
				+ "     ON TRUE\n" + "WHERE h.leavetype in( 'ALV','ALL') \n" + "  AND h.hr_employee_id =  " + empid
				+ "\n"
				+ " AND h.servicedate::date >=  (select (fiscalyear||'-01'||'-01')::date  from c_year where c_year_id ="
				+ p_C_Year_ID + ") " // jan
				+ esql + "  AND h.servicedate::date <= '" + last_processed_date + "'::date " // need to open
				+ "";

		BigDecimal AlAvailed = DB.getSQLValueBD(get_TrxName(), AviledAL);
		if (AlAvailed == null)
			AlAvailed = Env.ZERO;
		return AlAvailed;
	}

	private BigDecimal getLeave_Till_Encash(int empid, int NextYearID) {

		String AviledAL = "" + "SELECT\n" + "    count(h.servicedate::date + gs.day_offset) AS leave_date\n"
				+ "FROM hr_history h\n" + "JOIN generate_series(0, h.leavetaken - 1) AS gs(day_offset)\n"
				+ "     ON TRUE\n" + "WHERE h.leavetype in( 'ALV','ALL') \n" + "  AND h.hr_employee_id =  " + empid
				+ "\n"
				+ " AND h.servicedate::date >=  (select (fiscalyear||'-01'||'-01')::date  from c_year where c_year_id ="
				+ NextYearID + ") " // jan
				// + " AND h.servicedate::date <= CURRENT_DATE; " //today //need to open
				+ "  AND h.servicedate::date <= '" + processDate + "'::date "; // today //need to open
		;

		BigDecimal AlAvailed = DB.getSQLValueBD(get_TrxName(), AviledAL);
		if (AlAvailed == null)
			AlAvailed = Env.ZERO;
		return AlAvailed;

	}

	private void getEmployeeData() {
		//
		String ext = "";
		if (p_AD_Org_ID > 0) {
			ext = ext + " and emp.ad_org_id =" + p_AD_Org_ID + "\n";
		}
		if (p_HR_Employee_ID > 0) {
			ext = ext + " and emp.HR_Employee_ID =" + p_HR_Employee_ID + "\n";
		}
		//
		String employeesData = "select "
				+ "	hr_employee_id,empvalue,ad_org_id,totalAL,EarnAL,coalesce(perdaygross,0) as perdaygross, coalesce(present,0) present \n"
				+ " , coalesce(annualleave,0) annualleave "
				+ " ,coalesce((select T_DisallowAL_ID from T_DisallowAL  where HR_Period_ID = " + p_HR_Period_ID
				+ " and HR_Employee_ID = f.HR_Employee_ID  and isActive ='Y' fetch first row only ),0) T_DisallowAL_ID "
				+ " from \n" + " ("
				+ " select emp.hr_employee_id,emp.value as empvalue,emp.ad_org_id,(sum(present)/18) as totalAL,\n"
				+ " round((sum(present)/18),2) as EarnAL,\n"
				+ " ((select amount*2 from hr_attribute where hr_concept_id =(select hr_concept_id from hr_concept where type='B')\n"
				+ " and hr_employee_id =emp.hr_employee_id)/30) as perdaygross" + " , (sum(present)) present "
				+ ", sum(att.annualleave) annualleave " + " from hr_employee emp\n"
				+ " join hr_attendance att on(emp.hr_employee_id=att.hr_employee_id)\n"
				+ " where  hr_period_id in(select distinct hr_period_id from hr_period hp where isactive='Y' and periodno <=12 and c_year_id = "
				+ p_C_Year_ID + ")\n" + " and EXTRACT(YEAR FROM AGE('" + yearEnd + "'::date+1, emp.startdate)) >= 1 "
				+ " and emp.status in ( 'IP','PT' ) " + " and att.processed ='Y' and att.isactive ='Y'  " + ext
				+ " group by emp.ad_org_id,emp.hr_employee_id,emp.value" + ") as f";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(employeesData, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt("hr_employee_id")); // 0
				line.add(rs.getString("empvalue")); // 1
				line.add(rs.getInt("ad_org_id")); // 2
				line.add(rs.getBigDecimal("EarnAL")); // 3
				line.add(rs.getBigDecimal("present")); // 4
				line.add(rs.getBigDecimal("perdaygross")); // 5
				line.add(rs.getBigDecimal("annualleave")); // 6
				line.add(rs.getInt("T_DisallowAL_ID")); // 7
				//
				employeeDataList.add(line);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, employeesData, e);
		} finally {
			DB.close(rs, pstmt);
		}
	}

	private BigDecimal getOpeningAL(int empid) {
		String openingALSql = "select closing_leave from t_hr_alhistory "
				+ " where c_year_id = (select c_year_id from c_year "
				+ "                  where fiscalyear::numeric=(select fiscalyear::numeric-1 from c_year where c_year_id = "
				+ p_C_Year_ID + "))" + " and hr_employee_id = " + empid + " ";
		BigDecimal openingALAmt = DB.getSQLValueBD(get_TrxName(), openingALSql);
		if (openingALAmt == null)
			openingALAmt = Env.ZERO;
		return openingALAmt;
	}

	private BigDecimal getAviledAL(int empid) {

		String AviledAL = "" + "SELECT\n" + "    count(h.servicedate::date + gs.day_offset) AS leave_date\n"
				+ "FROM hr_history h\n" + "JOIN generate_series(0, h.leavetaken - 1) AS gs(day_offset)\n"
				+ "     ON TRUE\n" + "WHERE h.leavetype in( 'ALV','ALL') \n" + "  AND h.hr_employee_id =  " + empid
				+ "\n" + "  and EXTRACT(YEAR FROM (h.servicedate::date)) =  '" + year.getFiscalYear() + "' ";

		BigDecimal AlAvailed = DB.getSQLValueBD(get_TrxName(), AviledAL);
		if (AlAvailed == null)
			AlAvailed = Env.ZERO;
		return AlAvailed;
	}

	private BigDecimal getAnnualLateLeave(int empid) {

		String AviledAL = "" + "SELECT\n" + "    count(h.servicedate::date + gs.day_offset) AS leave_date\n"
				+ "FROM hr_history h\n" + "JOIN generate_series(0, h.leavetaken - 1) AS gs(day_offset)\n"
				+ "     ON TRUE\n" + "WHERE h.leavetype in( 'ALL') \n" + "  AND h.hr_employee_id =  " + empid + "\n"
				+ "  and EXTRACT(YEAR FROM (h.servicedate::date)) =  '" + year.getFiscalYear() + "' ";

		BigDecimal AlAvailed = DB.getSQLValueBD(get_TrxName(), AviledAL);
		if (AlAvailed == null)
			AlAvailed = Env.ZERO;
		return AlAvailed;
	}

	private int getNextYearID() {
		String AviledAL = "select c_year_id from c_year\n"
				+ "where fiscalyear::numeric=(select fiscalyear::numeric+1 from c_year\n" + "where c_year_id =  "
				+ p_C_Year_ID + " " + ")";
		int rec_ID = DB.getSQLValue(get_TrxName(), AviledAL);
		return rec_ID;
	}

	private int getPrevYearID() {
		String AviledAL = "select c_year_id from c_year\n"
				+ "where fiscalyear::numeric=(select fiscalyear::numeric-1 from c_year\n" + "where c_year_id =  "
				+ p_C_Year_ID + " " + ")";
		int rec_ID = DB.getSQLValue(get_TrxName(), AviledAL);
		return rec_ID;
	}

	private int getALAlreadyExist(int empid) {
		String alhistorySQL = "select T_HR_ALHistory_ID FROM T_HR_ALHistory WHERE c_year_id = " + p_C_Year_ID
				+ "  and HR_Employee_ID=" + empid + "";
		int T_HR_ALHistory_ID = DB.getSQLValue(null, alhistorySQL);
		return T_HR_ALHistory_ID;
	}

	private int getNextALRecord(int empid, int year_ID) {
		String alhistorySQL = "select T_HR_ALHistory_ID FROM T_HR_ALHistory WHERE c_year_id = " + year_ID
				+ "  and HR_Employee_ID=" + empid + "";
		int T_HR_ALHistory_ID = DB.getSQLValue(null, alhistorySQL);
		return T_HR_ALHistory_ID;
	}
}
