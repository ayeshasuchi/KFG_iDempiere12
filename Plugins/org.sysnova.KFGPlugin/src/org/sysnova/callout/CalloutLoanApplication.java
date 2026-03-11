package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.model.X_C_BP_BankAccount;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Period;
import org.sysnova.model.MHREmployee;
import org.sysnova.model.X_HR_History;

public class CalloutLoanApplication implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutLoanApplication.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("HR_LoanApplication")) {

			if (columnName.equalsIgnoreCase("HR_Employee_ID")) {
				if (value != null) {
					return employee(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("ApproveAmount")) {
				if (value != null) {
					return approveAmt(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("LoanPolicy")) {
				if (value != null) {
					return loanPolicy(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("InstallmentMonths")) {
				if (value != null) {
					return installAmt(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("LoanAmount")) {
				if (value != null) {
					return loanAmt(ctx, WindowNo, mTab, mField, value);
				}
			}

		}

		return null;
	}

	Timestamp previouLoanFinishDate = null;
	BigDecimal maxInstallmentMonths = new BigDecimal(12);

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer HR_Employee_ID = (Integer) value;

		if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";

		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);
		////
		String sqlloadeli = "select max(hr_history_id) as hr_history_id from hr_history where type='L' and loantype='LAS' and hr_employee_id="
				+ EmpObj.getHR_Employee_ID() + "";
		int hr_history_id = DB.getSQLValue(null, sqlloadeli);
		if (hr_history_id > 0) {
			X_HR_History hist = new X_HR_History(ctx, hr_history_id, null);

			if (hist.getLoanStatus().equals("IP")) {
				Integer HR_Employee_I = (Integer) mTab.getValue("HR_Employee_ID");
				mTab.setValue("HR_Employee_ID", null);
				mTab.setValue("Value", null);
				mTab.fireDataStatusEEvent("Warning:", "You already have a loan  ", false);
				return "";
			}
		}
		///
		mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID()));
		mTab.setValue("HR_Department_ID", new Integer(EmpObj.getHR_Department_ID()));
		mTab.setValue("Value", new String(EmpObj.getValue()));
		mTab.setValue("DateStart", EmpObj.getStartDate());
		mTab.setValue("AD_Org_ID", EmpObj.getAD_Org_ID());

		String sql = "select c_bp_bankaccount_id from c_bp_bankaccount where c_bpartner_id=" + EmpObj.getC_BPartner_ID()
				+ "";
		int c_bp_bankaccount_id = DB.getSQLValue(null, sql);

		String sqlSalary = "select (amount) as salary from hr_attribute where hr_concept_id=1000000 and c_bpartner_id="
				+ EmpObj.getC_BPartner_ID() + "";
		BigDecimal Salary = DB.getSQLValueBD(null, sqlSalary);

		String sqlserviceLeng = "select (age(now()::date,startdate::date)) as sl from hr_employee where hr_employee_id="
				+ EmpObj.getHR_Employee_ID() + "";
		String serviceLeng = DB.getSQLValueString(null, sqlserviceLeng);

		String sqlServiceYear = "select extract(year from age(now()::date,startdate::date)) as sl from hr_employee where hr_employee_id="
				+ EmpObj.getHR_Employee_ID() + "";
		int ServiceYear = DB.getSQLValue(null, sqlServiceYear);

		String sqlServiceMonth = "select extract(month from age(now()::date,startdate)) as sl from hr_employee where hr_employee_id="
				+ EmpObj.getHR_Employee_ID() + "";
		int ServiceMonth = DB.getSQLValue(null, sqlServiceMonth);

		String sqlPreviousLoan = "select coalesce((loanamount-installmentpaid+adjustmentpaymentcount),0) remain from hr_history where type='L' and loantype='LAS' and loanstatus='IP' and hr_employee_id="
				+ EmpObj.getHR_Employee_ID() + "";
		int PreviousLoan = DB.getSQLValue(null, sqlPreviousLoan);
		if (PreviousLoan < 0) {
			PreviousLoan = 0;
		}

		// String prevLoan="Balance: "+PreviousLoan;
		int prevLoan = PreviousLoan;

		BigDecimal Gratuity = Env.ZERO;
		BigDecimal loanEligibleAmt = Env.ZERO;
		int calculatedYear = 0;

		if (ServiceMonth >= 6)
			calculatedYear = ServiceYear + 1;
		else
			calculatedYear = ServiceYear;

		if ((ServiceYear >= 1 && ServiceYear < 5) && (EmpObj.getHR_Employee_Group().equals("NM"))) {
			Gratuity = Salary.multiply(new BigDecimal(calculatedYear));
		} else if (ServiceYear < 10 && ServiceYear >= 5) {
			Gratuity = Salary.multiply(new BigDecimal(calculatedYear));
		} else if (ServiceYear >= 10) {
			Gratuity = ((Salary.multiply(new BigDecimal(1.5))).multiply(new BigDecimal(calculatedYear)));
		}

		if (Gratuity.compareTo(Env.ZERO) == 1) {
			if (ServiceYear >= 10) {
				/// loanEligibleAmt=Gratuity.multiply(new BigDecimal(0.8));

				BigDecimal GratuityAmt = Gratuity.multiply(new BigDecimal(0.8));
				BigDecimal SixMonthsGrossAmt = Salary.multiply(new BigDecimal(12)); /// 6 months grossie.
																					/// basic*2*6=basic*12

				loanEligibleAmt = SixMonthsGrossAmt;
				if (GratuityAmt.compareTo(SixMonthsGrossAmt) == -1) {
					loanEligibleAmt = GratuityAmt;
				}
			} else if (ServiceYear < 10 && ServiceYear >= 5) {
				loanEligibleAmt = Gratuity.multiply(new BigDecimal(0.6));
			} else if ((ServiceYear < 5 && ServiceYear >= 1) && (EmpObj.getHR_Employee_Group().equals("NM"))) {
				loanEligibleAmt = Gratuity.multiply(new BigDecimal(0.5));
				Salary = Salary.multiply(new BigDecimal(0.5)); /// aded on 17-12-2020 , new policy

				if (loanEligibleAmt.compareTo(Salary) == -1) {
					loanEligibleAmt = Salary;
				}
			}
		} else if (ServiceYear >= 1) {
			/// loanEligibleAmt=Salary;
			loanEligibleAmt = Salary.multiply(new BigDecimal(0.5)); /// aded on 17-12-2020 , new policy
		}

		X_C_BP_BankAccount ba = new X_C_BP_BankAccount(Env.getCtx(), c_bp_bankaccount_id, null);
		ba.getC_Bank_ID();
		ba.getC_BP_BankAccount_ID();
		ba.getAccountNo();
		String st = ba.getA_Street();
		if (st == null) {
			st = "";
		}
		if (c_bp_bankaccount_id > 0) {
			mTab.setValue("C_Bank_ID", new Integer(ba.getC_Bank_ID()));
			;
			mTab.setValue("C_BP_BankAccount_ID", new Integer(ba.getC_BP_BankAccount_ID()));
			mTab.setValue("AccountNo", new String(ba.getAccountNo()));
			mTab.setValue("Brance", st);
		}
		mTab.setValue("ServiceLength", serviceLeng);
		mTab.setValue("PresentSalary", (Salary.multiply(new BigDecimal(2))).setScale(0, BigDecimal.ROUND_HALF_UP));
		mTab.setValue("GratuityAmt", Gratuity.setScale(0, BigDecimal.ROUND_HALF_UP));
		mTab.setValue("EligibleAmt", loanEligibleAmt.setScale(0, BigDecimal.ROUND_HALF_UP));
		mTab.setValue("PreviousLoan", prevLoan);

		EmpObj = null;
		return "";
	}

	public String loanAmt(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal previousLoanAmt = Env.ZERO;

		Boolean loanPolicy = (Boolean) mTab.getValue("LoanPolicy");
		BigDecimal loanAmt = (BigDecimal) mTab.getValue("LoanAmount");
		BigDecimal eligibleAmt = (BigDecimal) mTab.getValue("EligibleAmt");

		if (mTab.getValue("PreviousLoan") instanceof Integer) {
			Integer previousLoanAmt1 = (Integer) mTab.getValue("PreviousLoan");

			if (previousLoanAmt1 != null)
				previousLoanAmt = new BigDecimal(previousLoanAmt1);
		} else if (mTab.getValue("PreviousLoan") instanceof BigDecimal) {
			BigDecimal previousLoanAmt11 = (BigDecimal) mTab.getValue("PreviousLoan");
			if (previousLoanAmt11 != null)
				previousLoanAmt = previousLoanAmt11;
		}

		if (loanPolicy) {
			if (previousLoanAmt.compareTo(Env.ZERO) == 1) {
				mTab.setValue("LoanAmount", Env.ZERO);
				mTab.setValue("ApproveAmount", Env.ZERO);
				mTab.fireDataStatusEEvent("Warning:", " Already have a loan ", false);
				return "";
			} else if (loanAmt != null && loanAmt.compareTo(eligibleAmt) == 1) {
				mTab.setValue("LoanAmount", eligibleAmt);
				mTab.setValue("ApproveAmount", Env.ZERO);
				mTab.fireDataStatusEEvent("Warning:", "Loan amount should not be more than eligible amount  ", false);
				return "";
			}
			mTab.setValue("ApproveAmount", Env.ZERO);
		}
		installAmt(ctx, windowNo, mTab, mField, value);
		return "";
	}

	public String approveAmt(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Boolean loanPolicy = (Boolean) mTab.getValue("LoanPolicy");
		BigDecimal approveAmt = (BigDecimal) mTab.getValue("ApproveAmount");
		BigDecimal loanAmt = (BigDecimal) mTab.getValue("LoanAmount");

		if (loanPolicy) {
			if (approveAmt != null && approveAmt.compareTo(loanAmt) == 1) {
				mTab.setValue("ApproveAmount", Env.ZERO);
				mTab.fireDataStatusEEvent("Warning:", "Approve amount should not be more than loan amount  ", false);
				return "";
			}
		}
		installAmt(ctx, windowNo, mTab, mField, value);
		return "";
	}

	public String loanPolicy(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		mTab.setValue("LoanAmount", Env.ZERO);
		mTab.setValue("ApproveAmount", Env.ZERO);

		return "";
	}

	public String installAmt(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal installMonths = (BigDecimal) mTab.getValue("InstallmentMonths");
		BigDecimal approveAmount = (BigDecimal) mTab.getValue("ApproveAmount");
		BigDecimal loanAmount = (BigDecimal) mTab.getValue("LoanAmount");

		BigDecimal installAmt = Env.ZERO;

		/// added on 17-12-2020
		Boolean loanPolicy = (Boolean) mTab.getValue("LoanPolicy");
		if (loanPolicy) {
			if (installMonths != null && installMonths.compareTo(maxInstallmentMonths) == 1) {
				mTab.setValue("InstallmentMonths", maxInstallmentMonths);
				mTab.fireDataStatusEEvent("Warning:", "Install Month Can not be more than 12 months  ", false);
			}
		}
		///

		if (installMonths != null && installMonths.compareTo(Env.ZERO) == 1) {
			if (installMonths.compareTo(maxInstallmentMonths) == 1)
				installMonths = maxInstallmentMonths;
			if (approveAmount != null && approveAmount.compareTo(Env.ZERO) == 1) {
				installAmt = approveAmount.divide(installMonths, 4, BigDecimal.ROUND_HALF_UP);
				mTab.setValue("InstallmentAmount", installAmt);
			} else if (loanAmount != null && loanAmount.compareTo(Env.ZERO) == 1) {
				installAmt = loanAmount.divide(installMonths, 4, BigDecimal.ROUND_HALF_UP);
				mTab.setValue("InstallmentAmount", installAmt);
			} else {
				mTab.setValue("InstallmentAmount", Env.ZERO);
			}
		}
		return "";
	}

	/*
	 * public String loanReason(Properties ctx, int windowNo, GridTab mTab,
	 * GridField mField,Object value) throws AdempiereSystemError {
	 * 
	 * Object lr=mTab.getValue("LoanReason"); if(lr==null) {
	 * mTab.fireDataStatusEEvent("Warning:", "Select Loan Reason ", false); return
	 * ""; } String loanreason=(String)lr;
	 * 
	 * if(loanreason.contains("Critical illness")) { return ""; } else { String
	 * sqlloadeli="select max(hr_history_id) as hr_history_id from hr_history where type='L' and loantype='LAS' and hr_employee_id="
	 * +HR_Employee_ID+""; int hr_history_id =DB.getSQLValue(null, sqlloadeli);
	 * if(hr_history_id>0) { X_HR_History hist=new X_HR_History(ctx, hr_history_id,
	 * null);
	 * 
	 * if(hist.getLoanStatus().equals("CO")) {
	 * previouLoanFinishDate=hist.getDateFinish(); Timestamp currentdate=new
	 * Timestamp(System.currentTimeMillis()); String
	 * sql12="SELECT '"+currentdate+"'::date- interval '12 month'"; Timestamp
	 * tt=DB.getSQLValueTS(null, sql12);
	 * 
	 * if(previouLoanFinishDate.compareTo(tt)==1) { Integer
	 * HR_Employee_I=(Integer)mTab.getValue("HR_Employee_ID");
	 * mTab.setValue("HR_Employee_ID",null); mTab.setValue("Value",null);
	 * mTab.fireDataStatusEEvent("Warning:",
	 * "Minimum 12 months required for next loan  ", false); return ""; } } } }
	 * return ""; }
	 */
	public String periodValidation(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Object loanPeriod = mTab.getValue("HR_Period_ID");
		if (loanPeriod == null)
			return "";
		Integer HR_Employee_ID = (Integer) mTab.getValue("HR_Employee_ID");
		if (HR_Employee_ID <= 0) {
			mTab.setValue("HR_Period_ID", null);
			mTab.fireDataStatusEEvent("Warning:", "Select Employee ", false);
			return "";
		}
		int loanPeriodId = (Integer) mTab.getValue("HR_Period_ID");
		X_HR_Period pd = new X_HR_Period(ctx, loanPeriodId, null);
		Timestamp currentdate = new Timestamp(System.currentTimeMillis());

		String sql = "select HR_Period_ID from hr_period where isactive='Y' and ad_client_id="
				+ Env.getAD_Client_ID(Env.getCtx()) + " and trunc('" + currentdate
				+ "'::date) between startdate and enddate  ";
		int periodid = DB.getSQLValue(null, sql);
		if (periodid < 0) {
			mTab.setValue("HR_Period_ID", null);
			mTab.fireDataStatusEEvent("Warning:", "Create period for current year ", false);
			return "";
		}
		/// if(loanPeriodId<periodid)
		if (currentdate.compareTo(pd.getEndDate()) == 1) {
			mTab.setValue("HR_Period_ID", null);
			mTab.fireDataStatusEEvent("Warning:", "Can not apply for previous period ", false);
			return "";
		}

		Object lr = mTab.getValue("LoanReason");
		if (lr == null) {
			mTab.setValue("HR_Period_ID", null);
			mTab.fireDataStatusEEvent("Warning:", "Select Loan Reason ", false);
			return "";
		}
		String loanreason = (String) lr;

		if (loanreason.contains("Critical illness")) {
			return "";
		} else {
			String sqlloadeli = "select max(hr_history_id) as hr_history_id from hr_history where type='L' and loantype='LAS' and hr_employee_id="
					+ HR_Employee_ID + "";
			int hr_history_id = DB.getSQLValue(null, sqlloadeli);
			if (hr_history_id > 0) {
				X_HR_History hist = new X_HR_History(ctx, hr_history_id, null);

				if (hist.getLoanStatus().equals("CO")) {
					previouLoanFinishDate = hist.getDateFinish();
					String sql12 = "SELECT '" + currentdate + "'::date- interval '12 month'";
					/// String sql12="SELECT '"+pd.getStartDate()+"'::date- interval '12 month'";
					Timestamp tt = DB.getSQLValueTS(null, sql12);

					if (previouLoanFinishDate.compareTo(tt) == 1) {
						Integer HR_Employee_I = (Integer) mTab.getValue("HR_Employee_ID");
						mTab.setValue("HR_Employee_ID", null);
						mTab.setValue("Value", null);
						mTab.setValue("HR_Period_ID", null);
						mTab.fireDataStatusEEvent("Warning:", "Minimum 12 months required for next loan  ", false);
						return "";
					}
				}
			}
		}

		return "";
	}

}