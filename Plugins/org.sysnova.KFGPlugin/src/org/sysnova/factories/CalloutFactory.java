package org.sysnova.factories;

import java.util.ArrayList;
import java.util.List;

import org.adempiere.base.IColumnCallout;
import org.adempiere.base.IColumnCalloutFactory;
import org.compiere.model.MRequisition;
import org.sysnova.callout.CalloutAnalysis11;
import org.sysnova.callout.CalloutAssetMPLog;
import org.sysnova.callout.CalloutDepartment;
import org.sysnova.callout.CalloutDisciplinaryRecord;
import org.sysnova.callout.CalloutDriverTest;
import org.sysnova.callout.CalloutEvaluation;
import org.sysnova.callout.CalloutEvaluationKPI;
import org.sysnova.callout.CalloutExitInterview;
import org.sysnova.callout.CalloutFinalSattlement;
import org.sysnova.callout.CalloutHRConfirmation;
import org.sysnova.callout.CalloutInvoiceExt;
import org.sysnova.callout.CalloutLoanApplication;
import org.sysnova.callout.CalloutMedicalBill;
import org.sysnova.callout.CalloutPayroll;
import org.sysnova.callout.CalloutRequisitionExt;
import org.sysnova.callout.CalloutSampleReg;
import org.sysnova.model.MHRDepartment;
import org.sysnova.model.X_LT_Analysis;
import org.sysnova.model.X_LT_AnalysisLine;
 

public class CalloutFactory implements IColumnCalloutFactory {

	@Override
	public IColumnCallout[] getColumnCallouts(String tableName, String columnName) {
		List<IColumnCallout> list = new ArrayList<IColumnCallout>();
		
		if (tableName.equalsIgnoreCase(X_LT_Analysis.Table_Name) || tableName.equalsIgnoreCase(X_LT_AnalysisLine.Table_Name)  ) {
			list.add(new CalloutAnalysis11());
		}
		
		if (tableName.equalsIgnoreCase("MP_AssetMeter_Log")  ) {
			list.add(new CalloutAssetMPLog());
		}
		
		if (tableName.equalsIgnoreCase(MHRDepartment.Table_Name)  ) {
			list.add(new CalloutDepartment());
		}
		
		if (tableName.equalsIgnoreCase("T_HR_DisciplinaryRecord")  ) {
			list.add(new CalloutDisciplinaryRecord());
		}
		
		if (tableName.equalsIgnoreCase("T_DriverEvaluation") || tableName.equalsIgnoreCase("T_ToolsEntry") ) {
			list.add(new CalloutDriverTest());
		}
		
		if (tableName.equalsIgnoreCase("HR_PerformanceEvaluation")) {
		    list.add(new CalloutEvaluation());
		}
		
		if (tableName.equalsIgnoreCase("T_HR_NMConfirmation")
				|| tableName.equalsIgnoreCase("HR_PerformanceEvaluation")
		        || tableName.equalsIgnoreCase("T_KPIBehaviour")
		        || tableName.equalsIgnoreCase("T_KPIEmployee")
		        || tableName.equalsIgnoreCase("T_KPIGoalAssessment")) {

		    list.add(new CalloutEvaluationKPI());
		}
		
		if (tableName.equalsIgnoreCase("HR_ExitInterview")) {
		    list.add(new CalloutExitInterview());
		}
		
		if (tableName.equalsIgnoreCase("T_EmpHistory")
		        || tableName.equalsIgnoreCase("T_HR_FSEmployee")
		        || tableName.equalsIgnoreCase("T_HR_FSPayable")
		        || tableName.equalsIgnoreCase("T_HR_FSReceivable")) {

		    list.add(new CalloutFinalSattlement());
		}
		
		if (tableName.equalsIgnoreCase("T_HR_NMConfirmation")) {
		    list.add(new CalloutHRConfirmation());
		}
		if (tableName.equalsIgnoreCase("C_LandedCost")) {
		    list.add(new CalloutInvoiceExt());
		}
		if (tableName.equalsIgnoreCase("HR_LoanApplication")) {
		    list.add(new CalloutLoanApplication());
		}
		if (tableName.equalsIgnoreCase("T_CSR")) {
		    list.add(new CalloutMedicalBill());
		}
		
		if (tableName.equalsIgnoreCase("HR_Attendance")
		        || tableName.equalsIgnoreCase("HR_Attribute")
		       ) {
		    list.add(new CalloutPayroll());
		}
		
		if (tableName.equalsIgnoreCase(MRequisition.Table_Name)) {
		    list.add(new CalloutRequisitionExt());
		}
		
		if (tableName.equalsIgnoreCase("LT_InLine")) {
		    list.add(new CalloutSampleReg());
		}
		
		return list != null ? list.toArray(new IColumnCallout[0]) : new IColumnCallout[0];
	}

}
