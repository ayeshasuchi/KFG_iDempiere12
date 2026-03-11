package org.sysnova.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

public class CalloutMedicalBill implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutMedicalBill.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_CSR")) {
			if (columnName.equalsIgnoreCase("AuditedAmt")) {
				if (value != null) {
					return approvedBill(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("HospitalizedDate")) {
				if (value != null) {
					return hospitalizedDate(ctx, WindowNo, mTab, mField, value);
				}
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

	static BigDecimal eligibleamt = Env.ZERO;
	static BigDecimal eligibleamtMT = new BigDecimal(80000);
	static BigDecimal eligibleamtNM = new BigDecimal(40000);
	static BigDecimal basic = Env.ZERO;

	static int months = 0;
	static int ServiceMonths = 0;
	static BigDecimal alvMonths = Env.ZERO;

	static String empGroup = null;
	static Timestamp joiningDate = null;

	static Timestamp FromDutyDate = null;
	static Timestamp LastDutyDate = null;
	static int ServicelengthInMonth = 0;
	static BigDecimal totalLeaveToPay = Env.ZERO;

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal previouPaidAmt = Env.ZERO;

		Integer BPartner_ID = (Integer) value;
		if (BPartner_ID == null) {
			mTab.setValue("EligibleAmt", Env.ZERO);
			mTab.setValue("PaidAmt", Env.ZERO);
			mTab.setValue("Balance", Env.ZERO);
			return "";
		}
		C_BPartner_ID = BPartner_ID;

		Timestamp HospitalizedDate = (Timestamp) mTab.getValue("HospitalizedDate");
		String Hospital_Criteria = (String) mTab.getValue("Hospital_Criteria");

		if (HospitalizedDate != null && Hospital_Criteria.contentEquals("In")) {
			previouPaidAmt = getPreviousPaidAmt(C_BPartner_ID, HospitalizedDate);
		}

		String sql = "select HR_Employee_ID from hr_employee where c_bpartner_id=" + BPartner_ID + "";

		HR_Employee_ID = DB.getSQLValue(null, sql);
		System.out.println(HR_Employee_ID);

		if (HR_Employee_ID < 0) {
			mTab.setValue("EligibleAmt", Env.ZERO);
			mTab.setValue("PaidAmt", Env.ZERO);
			mTab.setValue("Balance", Env.ZERO);

			return "";
		}

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj.getHR_Employee_Group().equals("NM")) {
			eligibleamt = eligibleamtNM;
		} else if (EmpObj.getHR_Employee_Group().equals("MT")) {
			String sqlBasic = "select amount from hr_attribute where hr_concept_id=1000000 and c_bpartner_id="
					+ BPartner_ID + "";

			BigDecimal basicAmt = DB.getSQLValueBD(null, sqlBasic);
			if (basicAmt == null) {
				basicAmt = Env.ZERO;
			}
			basic = basicAmt;

			if (basic.compareTo(eligibleamtMT) == 1) {
				eligibleamt = basic;
			} else
				eligibleamt = eligibleamtMT;
		}
		BigDecimal eligibleBalance = eligibleamt.subtract(previouPaidAmt);
		if (HospitalizedDate != null && Hospital_Criteria.contentEquals("In")) {
			mTab.setValue("EligibleAmt", eligibleamt);
			mTab.setValue("PaidAmt", previouPaidAmt);
			mTab.setValue("Balance", eligibleBalance);
		}
		return "";
	}

	public String hospitalizedDate(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal previouPaidAmt = Env.ZERO;

		Timestamp HospitalizedDate = (Timestamp) value;
		if (HospitalizedDate == null) {
			mTab.setValue("EligibleAmt", Env.ZERO);
			mTab.setValue("PaidAmt", Env.ZERO);
			mTab.setValue("Balance", Env.ZERO);

			return "";
		}

		Integer BPartner_ID = (Integer) mTab.getValue("C_BPartner_ID");
		if (BPartner_ID == null)
			return "";
		String Hospital_Criteria = (String) mTab.getValue("Hospital_Criteria");
		C_BPartner_ID = BPartner_ID;

		if (C_BPartner_ID > 0 && Hospital_Criteria.contentEquals("In")) {
			previouPaidAmt = getPreviousPaidAmt(C_BPartner_ID, HospitalizedDate);
		}
		String casetype = (String) mTab.getValue("Case_Type");
		String sql = "select HR_Employee_ID from hr_employee where c_bpartner_id=" + BPartner_ID + "";

		HR_Employee_ID = DB.getSQLValue(null, sql);
		System.out.println(HR_Employee_ID);

		if (HR_Employee_ID < 0)
			return "";
		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj.getHR_Employee_Group().equals("NM")) {
			eligibleamt = eligibleamtNM;
		} else if (EmpObj.getHR_Employee_Group().equals("MT")) {
			String sqlBasic = "select (amount*2) as amount from hr_attribute where hr_concept_id=1000000 and c_bpartner_id="
					+ BPartner_ID + "";

			BigDecimal basicAmt = DB.getSQLValueBD(null, sqlBasic);
			if (basicAmt == null) {
				basicAmt = Env.ZERO;
			}
			basic = basicAmt;

			if (basic.compareTo(eligibleamtMT) == 1) {
				eligibleamt = basic;
			} else
				eligibleamt = eligibleamtMT;
		}

		BigDecimal eligibleBalance = eligibleamt.subtract(previouPaidAmt);
		if (C_BPartner_ID > 0 && Hospital_Criteria.contentEquals("In")) {
			if (casetype != null && casetype.equals("On Duty Accident")) {
				mTab.setValue("EligibleAmt", Env.ZERO);
				mTab.setValue("PaidAmt", Env.ZERO);
				mTab.setValue("Balance", Env.ZERO);
			} else {
				mTab.setValue("EligibleAmt", eligibleamt);
				mTab.setValue("PaidAmt", previouPaidAmt);
				mTab.setValue("Balance", eligibleBalance);
			}
		}
		return "";
	}

	public String hospitalIn(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal previouPaidAmt = Env.ZERO;

		String Hospital_Criteria = (String) value;
		if (Hospital_Criteria == null)
			return "";
		if (!Hospital_Criteria.equals("In")) {
			mTab.setValue("EligibleAmt", Env.ZERO);
			mTab.setValue("PaidAmt", Env.ZERO);
			mTab.setValue("Balance", Env.ZERO);

			return "";
		}

		Integer BPartner_ID = (Integer) mTab.getValue("C_BPartner_ID");
		Timestamp HospitalizedDate = (Timestamp) mTab.getValue("HospitalizedDate");
		if (BPartner_ID == null && HospitalizedDate == null) {
			mTab.setValue("EligibleAmt", Env.ZERO);
			mTab.setValue("PaidAmt", Env.ZERO);
			mTab.setValue("Balance", Env.ZERO);

			return "";
		}

		C_BPartner_ID = BPartner_ID;

		if (C_BPartner_ID > 0 && Hospital_Criteria.contentEquals("In") && HospitalizedDate != null) {
			previouPaidAmt = getPreviousPaidAmt(C_BPartner_ID, HospitalizedDate);
		}

		String sql = "select HR_Employee_ID from hr_employee where c_bpartner_id=" + BPartner_ID + "";

		HR_Employee_ID = DB.getSQLValue(null, sql);
		System.out.println(HR_Employee_ID);

		if (HR_Employee_ID < 0)
			return "";
		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

		if (EmpObj.getHR_Employee_Group().equals("NM")) {
			eligibleamt = eligibleamtNM;
		} else if (EmpObj.getHR_Employee_Group().equals("MT")) {
			String sqlBasic = "select (amount*2) as amount from hr_attribute where hr_concept_id=1000000 and c_bpartner_id="
					+ BPartner_ID + "";

			BigDecimal basicAmt = DB.getSQLValueBD(null, sqlBasic);
			if (basicAmt == null) {
				basicAmt = Env.ZERO;
			}
			basic = basicAmt;

			if (basic.compareTo(eligibleamtMT) == 1) {
				eligibleamt = basic;
			} else
				eligibleamt = eligibleamtMT;
		}
		BigDecimal eligibleBalance = eligibleamt.subtract(previouPaidAmt);
		String casetype = (String) mTab.getValue("Case_Type");
		if (C_BPartner_ID > 0 && Hospital_Criteria.contentEquals("In") && HospitalizedDate != null) {
			if (casetype.equals("On Duty Accident")) {
				mTab.setValue("EligibleAmt", Env.ZERO);
				mTab.setValue("PaidAmt", Env.ZERO);
				mTab.setValue("Balance", Env.ZERO);
			} else {
				mTab.setValue("EligibleAmt", eligibleamt);
				mTab.setValue("PaidAmt", previouPaidAmt);
				mTab.setValue("Balance", eligibleBalance);
			}
		}
		return "";
	}

	public String approvedBill(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		String billingtype = (String) mTab.getValue("Billing_Type");
		String casetype = (String) mTab.getValue("Case_Type");

		BigDecimal auditedAmt = (BigDecimal) mTab.getValue("AuditedAmt");

		BigDecimal approvedAmt = auditedAmt;

		BigDecimal ActualPayAmt = Env.ZERO;
		if (billingtype == null) {

		} else if (billingtype.equals("Employee")) {
			int C_BPartner_ID = (Integer) mTab.getValue("C_BPartner_ID");
			String sql = "select HR_Employee_ID from hr_employee where c_bpartner_id=" + C_BPartner_ID + "";

			HR_Employee_ID = DB.getSQLValue(null, sql);
			System.out.println(HR_Employee_ID);

			if (HR_Employee_ID < 0)
				return "";
			MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);

			if (casetype != null && casetype.equals("On Duty Accident")) {
				mTab.setValue("EligibleAmt", Env.ZERO);
				mTab.setValue("PaidAmt", Env.ZERO);
				mTab.setValue("Balance", Env.ZERO);

				mTab.setValue("ApproveAmount", auditedAmt);
				mTab.setValue("ActualAmt", auditedAmt);
			} else {
				if (EmpObj.getHR_Employee_Group().equals("MT")) {
					approvedAmt = (auditedAmt.multiply(new BigDecimal(0.8))).setScale(0, RoundingMode.HALF_UP);
				}
				mTab.setValue("ApproveAmount", approvedAmt);

				BigDecimal eligibleBalance = (BigDecimal) mTab.getValue("Balance");

				if (eligibleBalance.compareTo(approvedAmt) >= 1) {
					ActualPayAmt = approvedAmt.setScale(0, RoundingMode.HALF_UP);
				} else {
					ActualPayAmt = eligibleBalance.setScale(0, RoundingMode.HALF_UP);
				}
				mTab.setValue("ActualAmt", ActualPayAmt);
			}
		} else {
			mTab.setValue("ApproveAmount", auditedAmt);
			mTab.setValue("ActualAmt", auditedAmt);
		}

		return "";
	}

	private BigDecimal getPreviousPaidAmt(int c_bpartner_id, Timestamp HospitalizedDate) {

		String sql = "select coalesce(sum(grandtotal),0) as amt" + " from T_CSR c"
				+ " join T_CSRLine cl on(c.T_CSR_id=cl.T_CSR_id)"
				+ " join c_invoice i on(cl.c_invoice_id=i.c_invoice_id)" + " where i.docstatus in('CO','CL')"
				+ " and c.c_bpartner_id=" + c_bpartner_id + "" + " and c.hospitalizeddate between (select case when '"
				+ HospitalizedDate + "'::date>=(extract(year from '" + HospitalizedDate
				+ "'::date)||'-'||'07'||'-'||'01')::date" + " then (extract(year from '" + HospitalizedDate
				+ "'::date)||'-'||'07'||'-'||'01')::date" + " else (extract(year from '" + HospitalizedDate
				+ "'::date)-1||'-'||'07'||'-'||'01')::date end) and now()::date"
				+ " and c.case_type != 'On Duty Accident' "; // On Duty Accident exclude @29dec2025@
		BigDecimal amt = DB.getSQLValueBD(null, sql);
		if (amt == null)
			amt = Env.ZERO;
		return amt;
	}

}