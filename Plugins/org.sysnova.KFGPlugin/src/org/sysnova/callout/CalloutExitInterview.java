package org.sysnova.callout;

import java.math.BigDecimal;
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

public class CalloutExitInterview implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("HR_ExitInterview")) {

		    // ================= Factor1..Factor24 =================
		    if (columnName.startsWith("Factor")) {  // Covers Factor1..Factor24
		        if (value != null) {
		            return mark1(ctx, WindowNo, mTab, mField, value);
		        }
		    }

		    // ================= HR Employee =================
		    if (columnName.equalsIgnoreCase("HR_Employee_ID")) {
		        if (value != null) {
		            return employee(ctx, WindowNo, mTab, mField, value);
		        }
		    }

		    // ================= Is Resign Submitted =================
		    if (columnName.equalsIgnoreCase("IsResignSubmitted")) {
		        if (value != null) {
		            return isResignSubmitted(ctx, WindowNo, mTab, mField, value);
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
		boolean isAlreadyExist = alreadyExist(HR_Employee_ID);
		if (isAlreadyExist) {
			mTab.setValue("HR_Employee_ID", null);
			mTab.fireDataStatusEEvent("Warning:", " Data Already Exist ", false);
			return "";
		}
		String isResignSubmitted = (String) mTab.getValue("isResignSubmitted");
		if (isResignSubmitted != null && isResignSubmitted.equals("N")) {
			mTab.fireDataStatusEEvent("Warning:", "Resign Letter not submitted  ", false);
			isResignSubmitted(ctx, windowNo, mTab, mField, value);
		} else {
			/// MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID , null);
			mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID()));
			mTab.setValue("HR_Department_ID", new Integer(EmpObj.getHR_Department_ID()));
			mTab.setValue("Value", new String(EmpObj.getValue()));
			mTab.setValue("AD_Org_ID", new Integer(EmpObj.getAD_Org_ID()));
		}

		EmpObj = null;
		return "";
	}

	public String isResignSubmitted(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

	 
		String isResignSubmitted = (String) mTab.getValue("isResignSubmitted");
		if (isResignSubmitted == null)
			return "";

		if (isResignSubmitted.equals("N")) {
			mTab.setValue("HR_Job_ID", null);
			mTab.setValue("HR_Department_ID", null);
			mTab.setValue("Value", null);
			mTab.setValue("AD_Org_ID", null);
			mTab.setValue("HR_Employee_ID", null);
		}

		return "";
	}

	public boolean alreadyExist(int empid) {
		String sql = "select HR_ExitInterview_ID from HR_ExitInterview where HR_Employee_ID=" + empid + "";
		int exitID = DB.getSQLValue(null, sql);
		if (exitID > 0)
			return true;
		else
			return false;
	}

	public String mark1(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal totalPoints = Env.ZERO;

		 
		String selectedMarks = (String) value;
		System.out.println(selectedMarks);
		if (selectedMarks == null)
			return "";
		if (selectedMarks.equals("")) {
			String Factor = (String) mTab.getValue(mField.getColumnName());
			mTab.setValue(mField.getColumnName(), "a0");
		}
		String Factor1 = (String) mTab.getValue("Factor1");
		BigDecimal factor1 = Env.ZERO;
		if (Factor1 != null) {
			Factor1 = Factor1.substring(1, Factor1.length());
			factor1 = new BigDecimal(Factor1);
		}
		String Factor2 = (String) mTab.getValue("Factor2");
		BigDecimal factor2 = Env.ZERO;
		if (Factor2 != null) {
			Factor2 = Factor2.substring(1, Factor2.length());
			factor2 = new BigDecimal(Factor2);
		}
		String Factor3 = (String) mTab.getValue("Factor3");
		BigDecimal factor3 = Env.ZERO;
		if (Factor3 != null) {
			Factor3 = Factor3.substring(1, Factor3.length());
			factor3 = new BigDecimal(Factor3);
		}

		String Factor4 = (String) mTab.getValue("Factor4");
		BigDecimal factor4 = Env.ZERO;
		if (Factor4 != null) {
			Factor4 = Factor4.substring(1, Factor4.length());
			factor4 = new BigDecimal(Factor4);
		}

		String Factor5 = (String) mTab.getValue("Factor5");
		BigDecimal factor5 = Env.ZERO;
		if (Factor5 != null) {
			Factor5 = Factor5.substring(1, Factor5.length());
			factor5 = new BigDecimal(Factor5);
		}

		String Factor6 = (String) mTab.getValue("Factor6");
		BigDecimal factor6 = Env.ZERO;
		if (Factor6 != null) {
			Factor6 = Factor6.substring(1, Factor6.length());
			factor6 = new BigDecimal(Factor6);
		}

		String Factor7 = (String) mTab.getValue("Factor7");
		BigDecimal factor7 = Env.ZERO;
		if (Factor7 != null) {
			Factor7 = Factor7.substring(1, Factor7.length());
			factor7 = new BigDecimal(Factor7);
		}

		String Factor8 = (String) mTab.getValue("Factor8");
		BigDecimal factor8 = Env.ZERO;
		if (Factor8 != null) {
			Factor8 = Factor8.substring(1, Factor8.length());
			factor8 = new BigDecimal(Factor8);
		}

		String Factor9 = (String) mTab.getValue("Factor9");
		BigDecimal factor9 = Env.ZERO;
		if (Factor9 != null) {
			Factor9 = Factor9.substring(1, Factor9.length());
			factor9 = new BigDecimal(Factor9);
		}

		String Factor10 = (String) mTab.getValue("Factor10");
		BigDecimal factor10 = Env.ZERO;
		if (Factor10 != null) {
			Factor10 = Factor10.substring(1, Factor10.length());
			factor10 = new BigDecimal(Factor10);
		}

		String Factor11 = (String) mTab.getValue("Factor11");
		BigDecimal factor11 = Env.ZERO;
		if (Factor11 != null) {
			Factor11 = Factor11.substring(1, Factor11.length());
			factor11 = new BigDecimal(Factor11);
		}

		String Factor12 = (String) mTab.getValue("Factor12");
		BigDecimal factor12 = Env.ZERO;
		if (Factor12 != null) {
			Factor12 = Factor12.substring(1, Factor12.length());
			factor12 = new BigDecimal(Factor12);
		}

		String Factor13 = (String) mTab.getValue("Factor13");
		BigDecimal factor13 = Env.ZERO;
		if (Factor13 != null) {
			Factor13 = Factor13.substring(1, Factor13.length());
			factor13 = new BigDecimal(Factor13);
		}

		String Factor14 = (String) mTab.getValue("Factor14");
		BigDecimal factor14 = Env.ZERO;
		if (Factor14 != null) {
			Factor14 = Factor14.substring(1, Factor14.length());
			factor14 = new BigDecimal(Factor14);
		}

		String Factor15 = (String) mTab.getValue("Factor15");
		BigDecimal factor15 = Env.ZERO;
		if (Factor15 != null) {
			Factor15 = Factor15.substring(1, Factor15.length());
			factor15 = new BigDecimal(Factor15);
		}

		String Factor16 = (String) mTab.getValue("Factor16");
		BigDecimal factor16 = Env.ZERO;
		if (Factor16 != null) {
			Factor16 = Factor16.substring(1, Factor16.length());
			factor16 = new BigDecimal(Factor16);
		}

		String Factor17 = (String) mTab.getValue("Factor17");
		BigDecimal factor17 = Env.ZERO;
		if (Factor17 != null) {
			Factor17 = Factor17.substring(1, Factor17.length());
			factor17 = new BigDecimal(Factor17);
		}

		String Factor18 = (String) mTab.getValue("Factor18");
		BigDecimal factor18 = Env.ZERO;
		if (Factor18 != null) {
			Factor18 = Factor18.substring(1, Factor18.length());
			factor18 = new BigDecimal(Factor18);
		}

		String Factor19 = (String) mTab.getValue("Factor19");
		BigDecimal factor19 = Env.ZERO;
		if (Factor19 != null) {
			Factor19 = Factor19.substring(1, Factor19.length());
			factor19 = new BigDecimal(Factor19);
		}

		String Factor20 = (String) mTab.getValue("Factor20");
		BigDecimal factor20 = Env.ZERO;
		if (Factor20 != null) {
			Factor20 = Factor20.substring(1, Factor20.length());
			factor20 = new BigDecimal(Factor20);
		}

		String Factor21 = (String) mTab.getValue("Factor21");
		BigDecimal factor21 = Env.ZERO;
		if (Factor21 != null) {
			Factor21 = Factor21.substring(1, Factor21.length());
			factor21 = new BigDecimal(Factor21);
		}

		String Factor22 = (String) mTab.getValue("Factor22");
		BigDecimal factor22 = Env.ZERO;
		if (Factor22 != null) {
			Factor22 = Factor22.substring(1, Factor22.length());
			factor22 = new BigDecimal(Factor22);
		}

		String Factor23 = (String) mTab.getValue("Factor23");
		BigDecimal factor23 = Env.ZERO;
		if (Factor23 != null) {
			Factor23 = Factor23.substring(1, Factor23.length());
			factor23 = new BigDecimal(Factor23);
		}

		String Factor24 = (String) mTab.getValue("Factor24");
		BigDecimal factor24 = Env.ZERO;
		if (Factor24 != null) {
			Factor24 = Factor24.substring(1, Factor24.length());
			factor24 = new BigDecimal(Factor24);
		}

		totalPoints = factor1.add(factor2).add(factor3).add(factor4).add(factor5).add(factor6).add(factor7).add(factor8)
				.add(factor9).add(factor10).add(factor11).add(factor12).add(factor13).add(factor14).add(factor15)
				.add(factor16).add(factor17).add(factor18).add(factor19).add(factor20).add(factor21).add(factor22)
				.add(factor23).add(factor24);
		if (totalPoints.compareTo(new BigDecimal(100)) == 1) {
			String Factor = (String) mTab.getValue(mField.getColumnName());
			Factor = Factor.substring(1, Factor.length());
			BigDecimal factor = new BigDecimal(Factor);
			totalPoints = totalPoints.subtract(factor);
			mTab.setValue(mField.getColumnName(), null);

			mTab.setValue("TotalAmt", totalPoints);
			mTab.fireDataStatusEEvent("Warning:", "Total Points Should not be more than 100.", false);
			return "";
		}
		mTab.setValue("TotalAmt", totalPoints);

		return "";
	}

}