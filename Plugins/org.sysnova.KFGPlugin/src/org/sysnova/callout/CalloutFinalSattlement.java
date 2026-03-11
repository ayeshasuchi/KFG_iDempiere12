package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.GregorianCalendar;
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
import org.compiere.util.Language;
import org.eevolution.model.X_HR_Period;
import org.sysnova.model.MHREmployee;

public class CalloutFinalSattlement implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_HR_FSEmployee")) {

			if (columnName.equalsIgnoreCase("DateTo")) {
				if (value != null)
					return getLastDutyDate(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("C_BPartner_ID")) {
				if (value != null)
					return employee(ctx, WindowNo, mTab, mField, value);
			}
		}

		if (tableName.equalsIgnoreCase("T_HR_FSPayable")) {

			if (columnName.equalsIgnoreCase("DateFrom")) {
				if (value != null)
					return dateFrom(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("DateTo")) {
				if (value != null)
					return dateTo(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("DateFinish")) {
				if (value != null)
					return dateFinish(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("Particulars")) {
				if (value != null)
					return bikeAndAlAllowance(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("EidBonus")) {
				if (value != null)
					return eidBonus(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("PresentSubAllowance1")
					|| columnName.equalsIgnoreCase("PresentSubAllowance2")
					|| columnName.equalsIgnoreCase("PresentSubAllowance3")) {
				if (value != null)
					return subsistanceAllowance(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("PresentFS1") || columnName.equalsIgnoreCase("PresentFS2")
					|| columnName.equalsIgnoreCase("ALFS1") || columnName.equalsIgnoreCase("ALFS2")
					|| columnName.equalsIgnoreCase("LVFS1") || columnName.equalsIgnoreCase("LVFS2")) {
				if (value != null)
					return unPaidSalary(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("overtimevalue")) {
				if (value != null)
					return overTime(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("NoticeDay")) {
				if (value != null)
					return noticePay(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("PresentAllowance1") || columnName.equalsIgnoreCase("PresentAllowance2")) {
				if (value != null)
					return unpaidAllowance(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("UnauthorizedAbsent")) {
				if (value != null)
					return unAuthorisedAbsent(ctx, WindowNo, mTab, mField, value);
			}
		}

		if (tableName.equalsIgnoreCase("T_HR_FSReceivable")) {

			if (columnName.equalsIgnoreCase("Particulars")) {
				if (value != null)
					return advancedAgainstSFI(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("NoticeDay")) {
				if (value != null)
					return noticePayReceivable(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("MobileLimit")) {
				if (value != null)
					return mobileSetAllowance(ctx, WindowNo, mTab, mField, value);
			}

			if (columnName.equalsIgnoreCase("AmountRefunded")) {
				if (value != null)
					return bikeLoadRefund(ctx, WindowNo, mTab, mField, value);
			}
		}

		if (tableName.equalsIgnoreCase("T_EmpHistory")) {

			if (columnName.equalsIgnoreCase("C_BPartner_ID")) {
				if (value != null)
					return employee(ctx, WindowNo, mTab, mField, value);
			}
		}

		return null;
	}

	PreparedStatement pstmt = null;
	ResultSet rs = null;
	static int HR_Employee_ID = 0;
	static MHREmployee emp = null;
	static int C_BPartner_ID = 0;
	static Timestamp FromDate = null;
	static Timestamp toDate = null;
	static Timestamp finishDate = null;
	static int recordID = 0;
	static BigDecimal Basic = Env.ZERO;

	static BigDecimal periodDaysofDateFrom = Env.ZERO;
	static BigDecimal periodDaysofDateTo = Env.ZERO;
	static BigDecimal periodFromSalary = Env.ZERO;
	static BigDecimal periodToSalary = Env.ZERO;
	static BigDecimal TotalSalary = Env.ZERO;
	static BigDecimal OverTimeAmount = Env.ZERO;

	static BigDecimal EidBonusPercent = Env.ZERO;
	static BigDecimal eidBonusAmount = Env.ZERO;

	static BigDecimal periodFromAllowance = Env.ZERO;
	static BigDecimal periodToAllowance = Env.ZERO;
	static BigDecimal TotalAllowance = Env.ZERO;
	static int months = 0;
	static int ServiceMonths = 0;
	/// static int alvMonths=0;
	static BigDecimal alvMonths = Env.ZERO;

	static String empGroup = null;
	static Timestamp joiningDate = null;

	static Timestamp FromDutyDate = null;
	static Timestamp LastDutyDate = null;
	static int ServicelengthInMonth = 0;
	static BigDecimal totalLeaveToPay = Env.ZERO;

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer BPartner_ID = (Integer) value;
		if (BPartner_ID == null)
			return "";
		C_BPartner_ID = BPartner_ID;

		String sqlExist = "select C_BPartner_ID from T_HR_FSEmployee where C_BPartner_ID=" + C_BPartner_ID + "";
		int bpExist = DB.getSQLValue(null, sqlExist);
		if (bpExist > 0) {
			mTab.setValue("C_BPartner_ID", null);
			mTab.fireDataStatusEEvent("Warning:", "Employee's Final Sattelment Already Exist ", false);
			return "";
		}

		String sql = "select HR_Employee_ID from hr_employee where c_bpartner_id=" + BPartner_ID + "";

		HR_Employee_ID = DB.getSQLValue(null, sql);
		System.out.println(HR_Employee_ID);

		if (HR_Employee_ID < 0) // || HR_Employee_ID.intValue() == 0)
			return "";
		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);
		mTab.setValue("Value", EmpObj.getValue());
		mTab.setValue("HR_Employee_ID", new Integer(EmpObj.getHR_Employee_ID()));
		mTab.setValue("HR_Department_ID", new Integer(EmpObj.getHR_Department_ID()));
		mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID()));
		mTab.setValue("StartDate", EmpObj.getStartDate());
		mTab.setValue("AD_Org_ID", EmpObj.getAD_Org_ID());

		EmpObj = null;
		return "";
	}

	public String unPaidSalary(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal presentFS1 = (BigDecimal) mTab.getValue("presentFS1");
		BigDecimal ALFS1 = (BigDecimal) mTab.getValue("ALFS1");
		BigDecimal LVFS1 = (BigDecimal) mTab.getValue("LVFS1");

		BigDecimal TotalFS1 = presentFS1.add(ALFS1).add(LVFS1);

		BigDecimal presentFS2 = (BigDecimal) mTab.getValue("presentFS2");
		BigDecimal ALFS2 = (BigDecimal) mTab.getValue("ALFS2");
		BigDecimal LVFS2 = (BigDecimal) mTab.getValue("LVFS2");

		BigDecimal TotalFS2 = presentFS2.add(ALFS2).add(LVFS2);

		System.out.println("presentFS1:" + TotalFS1);
		System.out.println("presentFS2:" + TotalFS2);

		getBasicData(ctx, windowNo, mTab, mField, value);
		if (periodDaysofDateFrom.compareTo(Env.ZERO) == 1) {
			periodFromSalary = (((Basic.multiply(new BigDecimal(2))).divide(periodDaysofDateFrom, 10,
					BigDecimal.ROUND_HALF_DOWN)).multiply(TotalFS1)).setScale(0, BigDecimal.ROUND_HALF_UP);
			periodToSalary = (((Basic.multiply(new BigDecimal(2))).divide(periodDaysofDateTo, 10,
					BigDecimal.ROUND_HALF_DOWN)).multiply(TotalFS2)).setScale(0, BigDecimal.ROUND_HALF_UP);
		}
		TotalSalary = periodFromSalary.add(periodToSalary);
		mTab.setValue("Amount", TotalSalary);
		return "";
	}

	public String overTime(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		getBasicData(ctx, windowNo, mTab, mField, value);

		BigDecimal overTimeHours = (BigDecimal) mTab.getValue("overtimevalue");

		System.out.println("overTimeHours:" + overTimeHours);

		OverTimeAmount = (((Basic.multiply(new BigDecimal(2))).divide(new BigDecimal(208), 10,
				BigDecimal.ROUND_HALF_DOWN)).multiply(overTimeHours)).setScale(0, BigDecimal.ROUND_HALF_UP);

		mTab.setValue("Amount", OverTimeAmount);
		return "";
	}

	public String eidBonus(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal EidBonusPercent = (BigDecimal) mTab.getValue("EidBonus");
		getBasicData(ctx, windowNo, mTab, mField, value);

		if (EidBonusPercent.compareTo(Env.ONEHUNDRED) == 1) {
			mTab.setValue("Amount", Env.ZERO);
			mTab.fireDataStatusEEvent("Warning:", "Eid bonus Percent should not be greter than 100% ", false);
			return "";
		}
		eidBonusAmount = ((Basic.multiply(EidBonusPercent)).divide(new BigDecimal(100), 10, BigDecimal.ROUND_HALF_DOWN))
				.setScale(0, BigDecimal.ROUND_HALF_UP);

		mTab.setValue("Amount", eidBonusAmount);
		return "";
	}

	public String noticePay(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal noticeAmount = Env.ZERO;
		getBasicData(ctx, windowNo, mTab, mField, value);

		BigDecimal NoticeDay = (BigDecimal) mTab.getValue("NoticeDay");
		// stop multiplication by 2 for Management as somrat bhaiya asked
		// @Ayesha@09jan2024@
		// if(emp.getHR_Employee_Group().equals("NM")){
		noticeAmount = ((Basic.divide(new BigDecimal(30), 10, BigDecimal.ROUND_HALF_DOWN)).multiply(NoticeDay))
				.setScale(0, BigDecimal.ROUND_HALF_UP);
		/*
		 * } else if(emp.getHR_Employee_Group().equals("MT")) {
		 * noticeAmount=(((Basic.multiply(new BigDecimal(2))).divide(new
		 * BigDecimal(30),10,BigDecimal.ROUND_HALF_DOWN)).multiply(NoticeDay)).setScale(
		 * 0, BigDecimal.ROUND_HALF_UP); }
		 */
		mTab.setValue("Amount", noticeAmount);
		return "";
	}

	public String unpaidAllowance(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal presentAl1 = (BigDecimal) mTab.getValue("PresentAllowance1");
		BigDecimal presentAl2 = (BigDecimal) mTab.getValue("PresentAllowance2");

		System.out.println("presentAl1:" + presentAl1);
		System.out.println("presentAl2:" + presentAl2);

		getBasicData(ctx, windowNo, mTab, mField, value);
		BigDecimal Allowance = getMonthlyAllowance();

		if (Allowance != null && Allowance.compareTo(Env.ZERO) == 1) {
			if (periodDaysofDateFrom.compareTo(Env.ZERO) == 1) {
				periodFromAllowance = ((Allowance.divide(periodDaysofDateFrom, 10, BigDecimal.ROUND_HALF_DOWN))
						.multiply(presentAl1)).setScale(0, BigDecimal.ROUND_HALF_UP);
				periodToAllowance = ((Allowance.divide(periodDaysofDateTo, 10, BigDecimal.ROUND_HALF_DOWN))
						.multiply(presentAl2)).setScale(0, BigDecimal.ROUND_HALF_UP);
				TotalAllowance = periodFromAllowance.add(periodToAllowance);
				mTab.setValue("Amount", TotalAllowance);
			}
		}
		return "";
	}

	public String bikeAndAlAllowance(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal paidAmt = Env.ZERO;

		getBasicData(ctx, windowNo, mTab, mField, value);

		String Particular = (String) value;
		if (Particular != null && Particular.equals("RML")) {
			paidAmt = motorByke();
			mTab.setValue("Amount", paidAmt);
		} else if (Particular != null && Particular.equals("ALE")) {
			paidAmt = AnnualLeaveEncashment();
			mTab.setValue("ALEncashDays", totalLeaveToPay);
			mTab.setValue("Amount", paidAmt);

		} else if (Particular != null && Particular.equals("GRP")) {
			paidAmt = gratuityAmount();
			mTab.setValue("Amount", paidAmt);
		} else {
			mTab.setValue("ALEncashDays", Env.ZERO);
			mTab.setValue("Amount", Env.ZERO);
		}
		return "";
	}

	public String dateFrom(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 getBasicData(ctx, windowNo, mTab, mField, value);

		Timestamp StartDate = (Timestamp) mTab.getValue("DateFrom");
		FromDate = StartDate;
		
		return "";
	}

	public String dateTo(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 
			getBasicData(ctx, windowNo, mTab, mField, value);

		Timestamp endDate = (Timestamp) mTab.getValue("DateTo");
		toDate = endDate;
		
		return "";
	}

	public String dateFinish(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 
			getBasicData(ctx, windowNo, mTab, mField, value);

		Timestamp Date3 = (Timestamp) mTab.getValue("DateFinish");
		finishDate = Date3;
		
		return "";
	}

	public String subsistanceAllowance(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal DaysofDateFrom = Env.ZERO;
		BigDecimal DaysofDateTo = Env.ZERO;
		BigDecimal DaysofDate3 = Env.ZERO;
		int HR_PeriodFrom_ID = 0;
		int HR_PeriodTo_ID = 0;
		int HR_Period3_ID = 0;
		BigDecimal periodFromSubAl = Env.ZERO;
		BigDecimal periodToSubAl = Env.ZERO;
		BigDecimal period3SubAl = Env.ZERO;
		BigDecimal TotalSubAllowance = Env.ZERO;

	 
		BigDecimal PresentSubAllowance1 = (BigDecimal) mTab.getValue("PresentSubAllowance1");
		BigDecimal PresentSubAllowance2 = (BigDecimal) mTab.getValue("PresentSubAllowance2");
		BigDecimal PresentSubAllowance3 = (BigDecimal) mTab.getValue("PresentSubAllowance3");

		BigDecimal totalSubsistanceDays = PresentSubAllowance1.add(PresentSubAllowance2).add(PresentSubAllowance3);
		if (totalSubsistanceDays.compareTo(new BigDecimal(60)) == 1) {
			mTab.setValue(mField, Env.ZERO);
			PresentSubAllowance1 = (BigDecimal) mTab.getValue("PresentSubAllowance1");
			PresentSubAllowance2 = (BigDecimal) mTab.getValue("PresentSubAllowance2");
			PresentSubAllowance3 = (BigDecimal) mTab.getValue("PresentSubAllowance3");
			mTab.fireDataStatusEEvent("Warning:", "Subsistance Days Can not be more than 60 days ", false);
			/// return "";
		}

		FromDate = (Timestamp) mTab.getValue("DateFrom");
		toDate = (Timestamp) mTab.getValue("DateTo");
		finishDate = (Timestamp) mTab.getValue("DateFinish");

		System.out.println("PresentSubAllowance1:" + PresentSubAllowance1);
		System.out.println("PresentSubAllowance2:" + PresentSubAllowance2);
		System.out.println("PresentSubAllowance3:" + PresentSubAllowance3);

		getBasicData(ctx, windowNo, mTab, mField, value);

		BigDecimal subAllowance = getSubsitenceAllowance();

		if (FromDate != null) {
			String sqlPeriodFrom = "select HR_Period_ID from hr_period where '" + FromDate
					+ "' between startdate and enddate";
			HR_PeriodFrom_ID = DB.getSQLValue(null, sqlPeriodFrom);
			if (HR_PeriodFrom_ID > 0) {
				DaysofDateFrom = getMonthDays(HR_PeriodFrom_ID);
				periodFromSubAl = (((subAllowance).divide(DaysofDateFrom, 10, BigDecimal.ROUND_HALF_DOWN))
						.multiply(PresentSubAllowance1)).setScale(0, BigDecimal.ROUND_HALF_UP);
			}
		}
		if (toDate != null) {
			String sqlPeriodTo = "select HR_Period_ID from hr_period where '" + toDate
					+ "' between startdate and enddate";
			HR_PeriodTo_ID = DB.getSQLValue(null, sqlPeriodTo);
			if (HR_PeriodTo_ID > 0) {
				DaysofDateTo = getMonthDays(HR_PeriodTo_ID);
				periodToSubAl = (((subAllowance).divide(DaysofDateTo, 10, BigDecimal.ROUND_HALF_DOWN))
						.multiply(PresentSubAllowance2)).setScale(0, BigDecimal.ROUND_HALF_UP);
			}
		}
		if (finishDate != null) {
			String sqlPeriod3 = "select HR_Period_ID from hr_period where '" + finishDate
					+ "' between startdate and enddate";
			HR_Period3_ID = DB.getSQLValue(null, sqlPeriod3);
			if (HR_Period3_ID > 0) {
				DaysofDate3 = getMonthDays(HR_Period3_ID);
				period3SubAl = (((subAllowance).divide(DaysofDate3, 10, BigDecimal.ROUND_HALF_DOWN))
						.multiply(PresentSubAllowance3)).setScale(0, BigDecimal.ROUND_HALF_UP);
			}
		}

		TotalSubAllowance = periodFromSubAl.add(periodToSubAl).add(period3SubAl);
		mTab.setValue("Amount", TotalSubAllowance);
		return "";
	}

	private void getBasicData(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		Integer parentRecord_ID = (Integer) mTab.getParentTab().getRecord_ID();
		String sqlBP = "select C_BPartner_ID from T_HR_FSEmployee where T_HR_FSEmployee_id=" + parentRecord_ID + "";
		C_BPartner_ID = DB.getSQLValue(null, sqlBP);

		String sqlEmp = "select HR_Employee_ID from HR_Employee where C_BPartner_ID=" + C_BPartner_ID + "";
		int HR_Employee_ID = DB.getSQLValue(null, sqlEmp);

		emp = new MHREmployee(Env.getCtx(), HR_Employee_ID, null);
		C_BPartner_ID = emp.getC_BPartner_ID();
		empGroup = emp.getHR_Employee_Group();
		joiningDate = emp.getStartDate();

		String sqlbasicSalary = "select coalesce(amount,0) as amount from hr_attribute "
				+ " where hr_concept_id=(select hr_concept_id from hr_concept where type='B') and c_bpartner_id="
				+ C_BPartner_ID + "";

		BigDecimal amount = DB.getSQLValueBD(null, sqlbasicSalary);
		if (amount.compareTo(Env.ZERO) == 1)
			Basic = amount;
		System.out.println(Basic);

		String sqlPeriodFrom = "select HR_Period_ID from hr_period where (select datefrom  from T_HR_FSEmployee where T_HR_FSEmployee_id="
				+ parentRecord_ID + ") between startdate and enddate";
		int HR_PeriodFrom_ID = DB.getSQLValue(null, sqlPeriodFrom);
		if (HR_PeriodFrom_ID > 0) {
			periodDaysofDateFrom = getMonthDays(HR_PeriodFrom_ID);
		}
		String sqlPeriodTo = "select HR_Period_ID from hr_period where (select dateto  from T_HR_FSEmployee where T_HR_FSEmployee_id="
				+ parentRecord_ID + ") between startdate and enddate";
		int HR_PeriodTo_ID = DB.getSQLValue(null, sqlPeriodTo);
		if (HR_PeriodTo_ID > 0) {
			periodDaysofDateTo = getMonthDays(HR_PeriodTo_ID);

			String sqlFromDutyDate = "select datefrom  from T_HR_FSEmployee where c_bpartner_id=" + C_BPartner_ID + "";
			FromDutyDate = DB.getSQLValueTS(null, sqlFromDutyDate);

			String sqlLastDutyDate = "select dateto  from T_HR_FSEmployee where c_bpartner_id=" + C_BPartner_ID + "";
			LastDutyDate = DB.getSQLValueTS(null, sqlLastDutyDate);

			String sqlServicelengthInMonth = "select ((select date_part('year',age('" + LastDutyDate + "'::date,'"
					+ joiningDate + "'::date))::int)*12)" + " +(select date_part('month',age('" + LastDutyDate
					+ "'::date,'" + joiningDate + "'::date))::int)" + " +(select floor((date_part('day',age('"
					+ LastDutyDate + "'::date,'" + joiningDate + "'::date))+1::int)/" + periodDaysofDateTo + "))";
			ServicelengthInMonth = DB.getSQLValue(null, sqlServicelengthInMonth);
		}
	}

	private BigDecimal getMonthDays(int HR_Period_id_ID) {
		X_HR_Period period = new X_HR_Period(Env.getCtx(), HR_Period_id_ID, null);

		int days = 0;
		int month = period.getStartDate().getMonth() + 1;
		int y = period.getStartDate().getYear();
		int year = 1900 + y;
		int date = 0;

		System.out.println("Paryoll Month : " + month);
		System.out.println("Payroll Year : " + year);

		GregorianCalendar cal = new GregorianCalendar(Language.getLoginLanguage().getLocale());
		cal.set(year, month, date);
		days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
		BigDecimal TotalDays = new BigDecimal(days);
		System.out.println("Total Days: " + days);
		period = null;

		return TotalDays;
	}

	public String getLastDutyDate(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value)  {
	 

		Timestamp dateLastDuty = (Timestamp) mTab.getValue("DateTo");
		// Timestamp dateLastDuty=(Timestamp)value;
		if (dateLastDuty == null) {
			return "";
		}
		Integer BPartner_ID = (Integer) mTab.getValue("C_BPartner_ID");
		if (BPartner_ID == null)
			return "";
		C_BPartner_ID = BPartner_ID;
		String sql = "select HR_Employee_ID from hr_employee where c_bpartner_id=" + BPartner_ID + "";

		HR_Employee_ID = DB.getSQLValue(null, sql);

		String sqlLastWorkingDate = "select servicedate from hr_history where isactive= 'Y' and processed='Y' and status in('DM','RN','SP','TM','DH','DC','RT','RE','RM')"
				+ " and hr_employee_id=" + HR_Employee_ID + "";
		Timestamp lastWorkingDate = DB.getSQLValueTS(null, sqlLastWorkingDate);

		if (lastWorkingDate == null) {
			mTab.fireDataStatusEEvent("Warning:", "Employee Still in Service ", false);
			mTab.setValue("DateTo", null);
		} else if (dateLastDuty.compareTo(lastWorkingDate) == 1) {
			mTab.fireDataStatusEEvent("Warning:",
					"Last Duty Date can not be greater than Resign Date: " + lastWorkingDate, false);
			mTab.setValue("DateTo", null);
		}
		return "";
	}

	private BigDecimal getMonthlyAllowance() {
		// ---organization wise-----
		String sql = "select coalesce(sum(allowance),0) allowance" + " from("
				+ " ( select coalesce(sum(allowance),0) allowance , hr_concept_id" + " from("
				+ " select hr_concept_id,(case when type='P' then ((basic*amount)/100) else amount end) as allowance"
				+ " from(" + " select distinct c.hr_concept_id,c.value,c.name as concept,c.type,c.accountsign,a.amount"
				+ " ,(select amount from hr_attribute " + "	where c_bpartner_id=" + emp.getC_BPartner_ID()
				+ " and hr_concept_id =(select hr_concept_id from hr_concept"
				+ "	where type='B' and isactive='Y')) as basic" + " from" + " hr_payroll p"
				+ " join hr_payrollconcept pc on(p.hr_payroll_id=pc.hr_payroll_ID)"
				+ " join hr_concept c on(pc.hr_concept_id=c.hr_concept_ID)"
				+ " join hr_attribute a on (c.hr_concept_id=a.hr_concept_id)" + " where p.isactive='Y' and p.ad_org_id="
				+ emp.getAD_Org_ID() + "" + " and a.hr_job_id is null" + " and a.hr_department_id is null"
				+ " and isemployee='N' and c.isactive='Y'" + " and accountsign='D' and isreceipt='N'"
				+ " and c.value not in('1001','5001','5002','5003')" + " order by value" + " ) as p"
				+ " ) as f group by hr_concept_id)" + " union all"
				/// ----Designation wise-----
				+ " ( select coalesce(sum(allowance),0) allowance , hr_concept_id" + " from("
				+ " select hr_concept_id,(case when type='P' then ((basic*amount)/100) else amount end) as allowance"
				+ " from(" + " select distinct c.hr_concept_id,c.value,c.name as concept,c.type,c.accountsign,a.amount"
				+ " ,(select amount from hr_attribute " + " 	where c_bpartner_id=" + emp.getC_BPartner_ID()
				+ " and hr_concept_id =(select hr_concept_id from hr_concept"
				+ "	where type='B' and isactive='Y')) as basic" + " from" + " hr_payroll p"
				+ " join hr_payrollconcept pc on(p.hr_payroll_id=pc.hr_payroll_ID)"
				+ " join hr_concept c on(pc.hr_concept_id=c.hr_concept_ID)"
				+ " join hr_attribute a on (c.hr_concept_id=a.hr_concept_id)"
				+ " where p.isactive='Y' and (a.hr_job_id is not null)" + " and p.ad_org_id=" + emp.getAD_Org_ID() + ""
				+ " and a.ad_org_id in(" + emp.getAD_Org_ID() + ",0)" + " and a.hr_job_id=" + emp.getHR_Job_ID() + ""
				+ " and accountsign='D' and isreceipt='N'" + " and c.value not in('1001','5001','5002','5003')"
				+ " and isemployee='N' and c.isactive='Y'" + " order by value" + " ) as p"
				+ " ) as f group by hr_concept_id)" + " union all"
				/// -----Employee wise-----
				+ " ( select coalesce(sum(allowance),0) allowance , hr_concept_id" + " from("
				+ " select hr_concept_id,(case when type='P' then ((basic*amount)/100) else amount end) as allowance"
				+ " from(" + " select distinct c.hr_concept_id,c.value,c.name as concept,c.type,c.accountsign,a.amount"
				+ " ,(select amount from hr_attribute " + "	where c_bpartner_id=" + emp.getC_BPartner_ID()
				+ " and hr_concept_id =(select hr_concept_id from hr_concept"
				+ "	where type='B' and isactive='Y')) as basic" + " from" + " hr_payroll p"
				+ " join hr_payrollconcept pc on(p.hr_payroll_id=pc.hr_payroll_ID)"
				+ " join hr_concept c on(pc.hr_concept_id=c.hr_concept_ID)"
				+ " join hr_attribute a on (c.hr_concept_id=a.hr_concept_id)"
				+ " where p.isactive='Y' and isemployee='Y' and c.isactive='Y'" + " and p.ad_org_id="
				+ emp.getAD_Org_ID() + "" + " and a.c_bpartner_id=" + emp.getC_BPartner_ID() + ""
				+ " and accountsign='D' and isreceipt='N'" + " and c.value not in('1001','5001','5002','5003')"
				+ " order by value" + " ) as p" + " ) as f group by hr_concept_id)" + " ) as f";
		BigDecimal allowance = DB.getSQLValueBD(null, sql);
		return allowance;
	}

	private BigDecimal getSubsitenceAllowance() {
		BigDecimal basicAllowance = getMonthlyAllowance();

		String sql = "select basic+coalesce(sum(hmc),0)as hmc"
				+ " from(select concept,basic/2 as basic,amount,((basic*amount)/100) as hmc"
				+ " from(select distinct c.name as concept," + " (select amount from hr_attribute where c_bpartner_id="
				+ emp.getC_BPartner_ID() + ""
				+ " and hr_concept_id=(select hr_concept_id from hr_concept where value='1001' and isactive='Y')) as basic,amount"
				+ " from hr_attribute a" + " join hr_concept c on(a.hr_concept_id=c.hr_concept_id)"
				+ " where c.value in('5001','5002','5003') and c.isactive='Y'" + " ) as p) as f group by basic";
		BigDecimal subAllowance = DB.getSQLValueBD(null, sql);
		BigDecimal SubsistenceAllowance = basicAllowance.add(subAllowance);
		return SubsistenceAllowance;
	}

	public BigDecimal motorByke() {
		int LoanMonths = 0;
		BigDecimal paidAmt = Env.ZERO;

		String sqlLoanServiceDate = "select servicedate as servicedate"
				+ " from hr_history where isactive='Y' and type='L' and loantype='LFM' and loanstatus!='CO' "
				+ " and processed='Y' and hr_employee_id=" + emp.getHR_Employee_ID() + "";
		Timestamp loanServiceDate = DB.getSQLValueTS(null, sqlLoanServiceDate);

		String sqlLastWorkingDate = "select servicedate from hr_history where isactive= 'Y' and status in('DM','RN','SP','TM','DH','DC','RT','RE','RM')"
				+ " and hr_employee_id=" + emp.getHR_Employee_ID() + ""
				+ " and processed='Y' and hr_employee_id in(select hr_employee_id from hr_history where isactive='Y'"
				+ " and type='L' and loantype='LFM' and loanstatus!='CO' and processed='Y')";
		Timestamp lastWorkingDate = DB.getSQLValueTS(null, sqlLastWorkingDate);

		if (loanServiceDate != null && LastDutyDate != null) {
			String sqlLoanMonths = "select ((select date_part('year',age('" + LastDutyDate + "'::date,'"
					+ loanServiceDate + "'::date))::int)*12)" + " +(select date_part('month',age('" + LastDutyDate
					+ "'::date,'" + loanServiceDate + "'::date))::int)" + " +(select floor((date_part('day',age('"
					+ LastDutyDate + "'::date,'" + loanServiceDate + "'::date))+1::int)/" + periodDaysofDateTo + "))";
			LoanMonths = DB.getSQLValue(null, sqlLoanMonths);
		}

		String sqlPaidAmt = "select (adjustmentpaymentcount+installmentpaid) as paid"
				+ " from hr_history where isactive='Y' and type='L' and loantype='LFM' and loanstatus!='CO'"
				+ " and hr_employee_id=" + emp.getHR_Employee_ID() + "";
		paidAmt = DB.getSQLValueBD(null, sqlPaidAmt);

		if (LoanMonths > 0 && (paidAmt != null && paidAmt.compareTo(Env.ZERO) == 1)) {
			if (LoanMonths > 0 && LoanMonths < 12) {
				paidAmt = (paidAmt.multiply(new BigDecimal(50)))
						.divide(new BigDecimal(100), 10, BigDecimal.ROUND_HALF_DOWN)
						.setScale(0, BigDecimal.ROUND_HALF_UP);
			} else if (LoanMonths > 11 && LoanMonths < 23) {
				paidAmt = (paidAmt.multiply(new BigDecimal(60)))
						.divide(new BigDecimal(100), 10, BigDecimal.ROUND_HALF_DOWN)
						.setScale(0, BigDecimal.ROUND_HALF_UP);
			} else if (LoanMonths > 23 && LoanMonths < 36) {
				paidAmt = (paidAmt.multiply(new BigDecimal(75)))
						.divide(new BigDecimal(100), 10, BigDecimal.ROUND_HALF_DOWN)
						.setScale(0, BigDecimal.ROUND_HALF_UP);
			} else if (LoanMonths > 36 && LoanMonths < 48) {
				paidAmt = paidAmt.setScale(0, BigDecimal.ROUND_HALF_UP);
			}
		}
		return paidAmt;
	}

	public BigDecimal AnnualLeaveEncashment() {

		String sqllastWorkingPeriod = "select hr_period_id from hr_period where (select dateto from T_HR_FSEmployee "
				+ "	where c_bpartner_id=" + emp.getC_BPartner_ID() + ") between startdate and enddate";
		int lastWorkingPeriod_id = DB.getSQLValue(null, sqllastWorkingPeriod);
		Timestamp AlStartDate = null;
		BigDecimal alAmt = Env.ZERO;
		BigDecimal AlTaken = Env.ZERO;
		BigDecimal AlBasicPerDay = Env.ZERO;

		String sqlPeriodAl = "select sum(ALfs1+ALfs2) as al from T_HR_FSpayable where c_bpartner_id=" + C_BPartner_ID
				+ "";
		BigDecimal periodAlDays = DB.getSQLValueBD(null, sqlPeriodAl);
		if (periodAlDays == null) {
			periodAlDays = Env.ZERO;
			AlTaken = Env.ZERO;
		}
		if (empGroup.equals("MT")) {
			AlBasicPerDay = (Basic.divide(new BigDecimal(30), 10, BigDecimal.ROUND_HALF_DOWN));
		} else if (empGroup.equals("NM")) {
			AlBasicPerDay = ((Basic.multiply(new BigDecimal(2))).divide(new BigDecimal(30), 10,
					BigDecimal.ROUND_HALF_DOWN));
		}

		if (ServicelengthInMonth < 12) {
			return Env.ZERO;
		}

		/// String sqlAlStartDate="select enddate+1 as initdate from hr_period"
		String sqlAlStartDate = "select extract('year' from enddate)||'-01-01' as initdate from hr_period "
				+ " where hr_period_id=(select hr_period_id from hr_process where hr_process_id=(select hr_process_id from  hr_movement "
				+ " where  hr_movement_id=(select coalesce(max(hr_movement_id),0) from hr_movement "
				+ " where HR_Concept_ID=(select HR_Concept_ID from hr_concept where value='7002') and c_bpartner_id="
				+ C_BPartner_ID + ")))"; // rakeshBPID=1025253
		AlStartDate = DB.getSQLValueTS(null, sqlAlStartDate);
		if (AlStartDate == null)
			AlStartDate = joiningDate;

		if (empGroup.equals("MT")) {
			if (LastDutyDate != null && AlStartDate != null) {
				String sqlAlvMonths = "select ((select date_part('year',age('" + LastDutyDate + "'::date,'"
						+ AlStartDate + "'::date))::int)*12)" + " +(select date_part('month',age('" + LastDutyDate
						+ "'::date,'" + AlStartDate + "'::date))::int)"
						/// +" +(select
						/// floor((date_part('day',age('"+LastDutyDate+"'::date,'"+AlStartDate+"'::date))+1::int)/"+periodDaysofDateTo+"))";
						+ " +(select ((date_part('day',age('" + LastDutyDate + "'::date,'" + AlStartDate
						+ "'::date))+1::int)/" + periodDaysofDateTo + "))";
				/// alvMonths=DB.getSQLValue(null, sqlAlvMonths);
				alvMonths = DB.getSQLValueBD(null, sqlAlvMonths);
			}
			/*
			 * String
			 * sqlAlTaken="select sum(leavetaken) as leavetaken from (select distinct leavetaken"
			 * +" from hr_history where isactive='Y' and processed='Y' and type= 'V' and leavetype='ALV'"
			 * +" and servicedate between '"+AlStartDate+"' and '"
			 * +LastDutyDate+"' and hr_employee_id="+emp.getHR_Employee_ID()+") as p";
			 */

			String sqlAlTaken = "select sum(annualleave) as al from hr_attendance " + " where  hr_employee_id="
					+ emp.getHR_Employee_ID() + " and processed ='Y'"
					+ " and hr_period_id in(select hr_period_id from  hr_period where isactive='Y' and (periodno between 1 and 12)"
					+ " and (lower(name) not like '%eid%' and lower(name) not like '%leave%')"
					+ " and ((startdate between '" + AlStartDate + "' and '" + FromDutyDate + "') or (enddate between '"
					+ AlStartDate + "' and '" + FromDutyDate + "')))" + " and hr_period_id not in("
					+ lastWorkingPeriod_id + ")";

			AlTaken = DB.getSQLValueBD(null, sqlAlTaken);
			if (AlTaken == null)
				AlTaken = Env.ZERO;
			AlTaken = AlTaken.add(periodAlDays);

			BigDecimal AlPerMonth = new BigDecimal(15).divide(new BigDecimal(12), 10, BigDecimal.ROUND_HALF_DOWN);
			/// totalLeaveToPay=(AlPerMonth.multiply(new
			/// BigDecimal(alvMonths))).subtract(AlTaken);
			totalLeaveToPay = (AlPerMonth.multiply(alvMonths)).subtract(AlTaken);
			alAmt = (AlBasicPerDay.multiply(totalLeaveToPay)).setScale(0, BigDecimal.ROUND_HALF_UP);
		} else if (empGroup.equals("NM")) {
			String sqlPresent = "select sum(present) as present from hr_attendance " + " where  hr_employee_id="
					+ emp.getHR_Employee_ID() + " and processed ='Y' and isactive='Y' "
					+ " and hr_period_id in(select hr_period_id from  hr_period where isactive='Y' and (periodno between 1 and 12)"
					+ " and (lower(name) not like '%eid%' and lower(name) not like '%leave%')"
					+ " and ((startdate between '" + AlStartDate + "' and '" + FromDutyDate + "') or (enddate between '"
					+ AlStartDate + "' and '" + FromDutyDate + "')))" + " and hr_period_id not in("
					+ lastWorkingPeriod_id + ")";
			BigDecimal PresentDays = DB.getSQLValueBD(null, sqlPresent);
			if (PresentDays == null)
				PresentDays = Env.ZERO;

			String sqlAl = "select sum(annualleave) as al from hr_attendance " + " where  hr_employee_id="
					+ emp.getHR_Employee_ID() + " and processed ='Y'"
					+ " and hr_period_id in(select hr_period_id from  hr_period where isactive='Y' and (periodno between 1 and 12)"
					+ " and (lower(name) not like '%eid%' and lower(name) not like '%leave%')"
					+ " and ((startdate between '" + AlStartDate + "' and '" + FromDutyDate + "') or (enddate between '"
					+ AlStartDate + "' and '" + FromDutyDate + "')))" + " and hr_period_id not in("
					+ lastWorkingPeriod_id + ")";
			AlTaken = DB.getSQLValueBD(null, sqlAl);
			if (AlTaken == null)
				AlTaken = Env.ZERO;

			AlTaken = AlTaken.add(periodAlDays);

			String sqlPeriodPresent = "select sum(presentfs1+presentfs2) as present from T_HR_FSpayable where c_bpartner_id="
					+ C_BPartner_ID + "";
			BigDecimal periodPresentDays = DB.getSQLValueBD(null, sqlPeriodPresent);

			BigDecimal totalPresentDays = PresentDays.add(periodPresentDays);
			if (totalPresentDays.compareTo(Env.ZERO) == 1) {
				totalLeaveToPay = (totalPresentDays.divide(new BigDecimal(18), 10, BigDecimal.ROUND_HALF_DOWN))
						.subtract(AlTaken);
				alAmt = (AlBasicPerDay.multiply(totalLeaveToPay)).setScale(0, BigDecimal.ROUND_HALF_UP);
				;
			}

		}
		return alAmt;
	}

	/**
	 * 25-11-18: Unauthorised amount will be based on basic previously it was based
	 * on gross
	 */

	public String unAuthorisedAbsent(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		 

		getBasicData(ctx, windowNo, mTab, mField, value);

		BigDecimal unAuthAbsentDay = (BigDecimal) mTab.getValue("UnauthorizedAbsent");
		BigDecimal unAuthAbsentAmount = (((Basic).divide(new BigDecimal(30), 10, BigDecimal.ROUND_HALF_DOWN))
				.multiply(unAuthAbsentDay)).setScale(0, BigDecimal.ROUND_HALF_UP);

		mTab.setValue("Amount", unAuthAbsentAmount);
		return "";
	}

	/**
	 * Company Receivable Part
	 */

	public String noticePayReceivable(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		 
		getBasicData(ctx, windowNo, mTab, mField, value);

		BigDecimal NoticeDay = (BigDecimal) mTab.getValue("NoticeDay");
		/**
		 * 25-11-18: notice pay amount will be based on basic previously it was based on
		 * gross
		 */
		/// BigDecimal noticeAmount=(((Basic.multiply(new BigDecimal(2))).divide(new
		/// BigDecimal(30),10,BigDecimal.ROUND_HALF_DOWN)).multiply(NoticeDay)).setScale(0,
		/// BigDecimal.ROUND_HALF_UP);
		BigDecimal noticeAmount = (((Basic).divide(new BigDecimal(30), 10, BigDecimal.ROUND_HALF_DOWN))
				.multiply(NoticeDay)).setScale(0, BigDecimal.ROUND_HALF_UP);

		mTab.setValue("Amount", noticeAmount);
		return "";
	}

	public String advancedAgainstSFI(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		 

		getBasicData(ctx, windowNo, mTab, mField, value);

		String Particular = (String) value;
		if (Particular != null && (Particular.equals("LAS") || Particular.equals("LFF") || Particular.equals("LIC"))) {

			String sqlPaidAmt = "select topay from(select hr_history_id,(sum(loanamount)-(sum(adjustmentpaymentcount)+sum(installmentpaid))) as topay"
					+ " from hr_history where isactive='Y' and type='L' and loantype='" + Particular
					+ "' and loanstatus='IP'" + " and processed='Y' and hr_employee_id=" + emp.getHR_Employee_ID()
					+ " group by hr_history_id) as f";
			BigDecimal paidAmt = DB.getSQLValueBD(null, sqlPaidAmt);

			if ((paidAmt != null && paidAmt.compareTo(Env.ZERO) == 1)) {
				paidAmt = paidAmt.setScale(0, BigDecimal.ROUND_HALF_UP);
				mTab.setValue("Amount", paidAmt);
			} else {
				mTab.setValue("Amount", Env.ZERO);
			}
		} else {
			mTab.setValue("Amount", Env.ZERO);
		}
		return "";
	}

	public String mobileSetAllowance(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		 
		BigDecimal MobileSetAmt = (BigDecimal) mTab.getValue("MobileLimit");
		getBasicData(ctx, windowNo, mTab, mField, value);

		if (MobileSetAmt.compareTo(Env.ZERO) == 0) {
			return "";
		}

		String sqlLastWorkingDate = "select servicedate from hr_history where isactive= 'Y' and processed='Y' and status in('DM','RN','SP','TM','DH','DC','RT','RE','RM')"
				+ " and hr_employee_id=" + emp.getHR_Employee_ID() + "";
		Timestamp lastWorkingDate = DB.getSQLValueTS(null, sqlLastWorkingDate);
		if (lastWorkingDate == null) {
			mTab.fireDataStatusEEvent("Warning:", "Employee Still in Service ", false);
			return "";
		}
		String sqlmobileSetDate = "select startdate from HR_Company_Asset where isactive='Y' and type='M' and (enddate::date is null)"
				+ " and hr_employee_id=" + emp.getHR_Employee_ID() + "";
		Timestamp mobileSetDate = DB.getSQLValueTS(null, sqlmobileSetDate);

		if (mobileSetDate != null && lastWorkingDate != null) {
			/*
			 * //String
			 * sqlMonths="select coalesce((extract(month from age('"+lastWorkingDate+
			 * "'::date+1,'"+mobileSetDate+"'::date))::numeric),0) as months"; String
			 * sqlMonths="select (date_part('year',age('"+lastWorkingDate+"'::date+1,'"+
			 * mobileSetDate+"'::date)))*12+(date_part('month',age('"+lastWorkingDate+
			 * "'::date+1,'"+mobileSetDate+"'::date))) as months";
			 * months=DB.getSQLValue(null, sqlMonths);
			 * 
			 * if(months>0 && months<36) { int remainMonths=36-months; BigDecimal
			 * MobileSetBalance=(MobileSetAmt.divide(new BigDecimal(36),10,
			 * BigDecimal.ROUND_HALF_DOWN)).multiply(new
			 * BigDecimal(remainMonths)).setScale(0, BigDecimal.ROUND_HALF_UP);
			 * mTab.setValue("Amount",MobileSetBalance); }
			 */

			// ============== by ayesha @08April2024@ day wise calculation
			String sqlTotalWorkingDays = "select DATE_PART('day', '" + lastWorkingDate + "'::date+1-'" + mobileSetDate
					+ "'::date)";
			int totalWorkingDays = DB.getSQLValue(null, sqlTotalWorkingDays);

			int years = 3;
			int daysInYear = 365;
			int totalDays = years * daysInYear;

			BigDecimal MobileSetUsed = (MobileSetAmt.divide(new BigDecimal(totalDays), 10, BigDecimal.ROUND_HALF_DOWN))
					.multiply(new BigDecimal(totalWorkingDays)).setScale(0, BigDecimal.ROUND_HALF_UP);

			BigDecimal MobileSetBalance = MobileSetAmt.subtract(MobileSetUsed);
			mTab.setValue("Amount", MobileSetBalance);

			// end
		}
		return "";
	}

	public String bikeLoadRefund(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		 

		int LoanMonths = 0;
		BigDecimal paidAmt = Env.ZERO;

		paidAmt = (BigDecimal) mTab.getValue("AmountRefunded");
		getBasicData(ctx, windowNo, mTab, mField, value);

		String sqlLoanServiceDate = "select servicedate as servicedate"
				+ " from hr_history where isactive='Y' and type='L' and loantype='LFM' and loanstatus!='CO' "
				+ " and processed='Y' and hr_employee_id=" + emp.getHR_Employee_ID() + "";
		Timestamp loanServiceDate = DB.getSQLValueTS(null, sqlLoanServiceDate);

		String sqlLastWorkingDate = "select servicedate from hr_history where isactive= 'Y' and status in('DM','RN','SP','TM','DH','DC','RT','RE','RM')"
				+ " and hr_employee_id=" + emp.getHR_Employee_ID() + ""
				+ " and processed='Y' and hr_employee_id in(select hr_employee_id from hr_history where isactive='Y'"
				+ " and type='L' and loantype='LFM' and loanstatus!='CO' and processed='Y')";
		Timestamp lastWorkingDate = DB.getSQLValueTS(null, sqlLastWorkingDate);

		if (loanServiceDate != null && LastDutyDate != null) {
			String sqlLoanMonths = "select ((select date_part('year',age('" + LastDutyDate + "'::date,'"
					+ loanServiceDate + "'::date))::int)*12)" + " +(select date_part('month',age('" + LastDutyDate
					+ "'::date,'" + loanServiceDate + "'::date))::int)" + " +(select floor((date_part('day',age('"
					+ LastDutyDate + "'::date,'" + loanServiceDate + "'::date))+1::int)/" + periodDaysofDateTo + "))";
			LoanMonths = DB.getSQLValue(null, sqlLoanMonths);
		}

		if (LoanMonths > 0 && (paidAmt != null && paidAmt.compareTo(Env.ZERO) == 1)) {
			if (LoanMonths > 0 && LoanMonths < 12) {
				paidAmt = (paidAmt.multiply(new BigDecimal(50)))
						.divide(new BigDecimal(100), 10, BigDecimal.ROUND_HALF_DOWN)
						.setScale(2, BigDecimal.ROUND_HALF_UP);
			} else if (LoanMonths > 11 && LoanMonths < 23) {
				paidAmt = (paidAmt.multiply(new BigDecimal(60)))
						.divide(new BigDecimal(100), 10, BigDecimal.ROUND_HALF_DOWN)
						.setScale(2, BigDecimal.ROUND_HALF_UP);
			} else if (LoanMonths > 23 && LoanMonths < 36) {
				paidAmt = (paidAmt.multiply(new BigDecimal(75)))
						.divide(new BigDecimal(100), 10, BigDecimal.ROUND_HALF_DOWN)
						.setScale(2, BigDecimal.ROUND_HALF_UP);
			} else if (LoanMonths > 36 && LoanMonths < 48) {
				paidAmt = paidAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
			}

			mTab.setValue("Amount", paidAmt);
		} else
			mTab.setValue("Amount", Env.ZERO);

		return "";
	}

	private BigDecimal gratuityAmount() {
		BigDecimal GratuityAmt = Env.ZERO;

		String sql = "select	case when (select date_part('year',age(h.servicedate+1,emp.startdate)))>=10 then"
				+ " ((CASE WHEN (date_part('month',age(h.servicedate+1,emp.startdate))) >= 6"
				+ "        THEN (date_part('year',age(h.servicedate+1,emp.startdate)) + 1 )"
				+ "        ELSE date_part('year',age(h.servicedate+1,emp.startdate))" + "   END"
				+ "  )::int * (case when coalesce(round(TRUNC((h.presentsalary+h.incrementamount),0)),0) =0 then (select amount from hr_attribute where hr_concept_id=1000000 and c_bpartner_id="
				+ emp.getC_BPartner_ID()
				+ ") else coalesce(round(TRUNC((h.presentsalary+h.incrementamount),0)),0) end)*1.5)" + " else"
				+ " ((CASE WHEN (date_part('month',age(h.servicedate+1,emp.startdate))) >= 6"
				+ "        THEN (date_part('year',age(h.servicedate+1,emp.startdate)) + 1 )"
				+ "        ELSE date_part('year',age(h.servicedate+1,emp.startdate))" + "   END"
				+ "  )::int * (case when coalesce(round(TRUNC((h.presentsalary+h.incrementamount),0)),0) =0 then (select amount from hr_attribute where hr_concept_id=1000000 and c_bpartner_id="
				+ emp.getC_BPartner_ID()
				+ ") else coalesce(round(TRUNC((h.presentsalary+h.incrementamount),0)),0) end))"
				+ " end  as Total_Gratuity_Amount"

				+ " from" + " 	hr_employee emp" + " join hr_history h on(h.hr_employee_id = emp.hr_employee_id)"
				+ " join hr_job j on(emp.hr_job_id = j.hr_job_id)"
				+ " join hr_department d on(emp.hr_department_id = d.hr_department_id)"
				+ " join ad_org org on(emp.ad_org_id = org.ad_org_id)" + " where" + " emp.c_bpartner_id = "
				+ emp.getC_BPartner_ID() + " and" + " emp.status IN ('DM','RN','SP','TM','DH','DC','RT','RE','RM')"
				+ " and h.type='R'"
				+ " and case when emp.hr_employee_group='MT' then ((select age((select max(servicedate) from hr_history where hr_employee_id=emp.HR_Employee_ID),"
				+ " 	    (select startdate from hr_employee where hr_employee_id=emp.HR_Employee_ID)))>= (select age('01/01/2005','01/01/2000')))"
				+ "    else ((select age((select max(servicedate) from hr_history where hr_employee_id=emp.HR_Employee_ID),"
				+ "    (select startdate from hr_employee where hr_employee_id=emp.HR_Employee_ID)))>= (select age('01/01/2006','01/01/2005')))  end"
				+ " order by h.servicedate desc";
		BigDecimal Gratuity = DB.getSQLValueBD(null, sql);
		if (Gratuity != null && Gratuity.compareTo(Env.ZERO) == 1) {
			GratuityAmt = Gratuity;
		}
		return GratuityAmt;
	}

}
