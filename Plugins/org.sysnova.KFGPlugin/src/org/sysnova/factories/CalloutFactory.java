package org.sysnova.factories;

import java.util.ArrayList;
import java.util.List;

import org.adempiere.base.IColumnCallout;
import org.adempiere.base.IColumnCalloutFactory;
import org.compiere.model.CalloutRequisition;
import org.compiere.model.MAssetTransfer;
import org.sysnova.callout.CallOutRecruitmentRequisition;
import org.sysnova.callout.CalloutA_Asset_TransferExt;
import org.sysnova.callout.CalloutAnalysis;
import org.sysnova.callout.CalloutAssetMPLog;
import org.sysnova.callout.CalloutBatch;
import org.sysnova.callout.CalloutDepartment;
import org.sysnova.callout.CalloutDisciplinaryRecord;
import org.sysnova.callout.CalloutDriverTest;
import org.sysnova.callout.CalloutEnergyMonitoring;
import org.sysnova.callout.CalloutEvaluation;
import org.sysnova.callout.CalloutEvaluationKPI;
import org.sysnova.callout.CalloutExitInterview;
import org.sysnova.callout.CalloutExpiredDate;
import org.sysnova.callout.CalloutFeedMixRecipe;
import org.sysnova.callout.CalloutFinalSattlement;
import org.sysnova.callout.CalloutFirstSecondMan;
import org.sysnova.callout.CalloutFlockPerformance;
import org.sysnova.callout.CalloutHRCompliance;
import org.sysnova.callout.CalloutHRConfirmation;
import org.sysnova.callout.CalloutInOutExt;
import org.sysnova.callout.CalloutInvLine;
import org.sysnova.callout.CalloutLoanApplication;
import org.sysnova.callout.CalloutMPFRegistration;
import org.sysnova.callout.CalloutMedicalBill;
import org.sysnova.callout.CalloutPayroll;
import org.sysnova.callout.CalloutPermanentWorker;
import org.sysnova.callout.CalloutPermanentWorkerNumber;
import org.sysnova.callout.CalloutProjectExt;
import org.sysnova.callout.CalloutRequisitionExt;
import org.sysnova.callout.CalloutSupervisor;
import org.sysnova.callout.CalloutTaskEfficiency;

public class CalloutFactory implements IColumnCalloutFactory {

	@Override
	public IColumnCallout[] getColumnCallouts(String tableName, String columnName) {
		List<IColumnCallout> list = new ArrayList<IColumnCallout>();

		if (tableName.equalsIgnoreCase(MAssetTransfer.Table_Name)) {
			list.add(new CalloutA_Asset_TransferExt());
		}
		//
		if (tableName.equalsIgnoreCase("LT_Analysis") || tableName.equalsIgnoreCase("LT_AnalysisLine")) {
			list.add(new CalloutAnalysis());
		}
		//
		if (tableName.equalsIgnoreCase("MP_AssetMeter_Log")) {
			list.add(new CalloutAssetMPLog());
		}
		//
		if (tableName.equalsIgnoreCase("T_BusinessPartnerInfo")
				|| tableName.equalsIgnoreCase("T_BusinessPartnerShedInfo")
				|| tableName.equalsIgnoreCase("T_CBF_Shed")) {
			list.add(new CalloutBatch());
		}
		//
		if (tableName.equalsIgnoreCase("HR_Department")) {
			list.add(new CalloutDepartment());
		}
		if (tableName.equalsIgnoreCase("T_HR_DisciplinaryRecord")) {
			list.add(new CalloutDisciplinaryRecord());
		}
		//
		if (tableName.equalsIgnoreCase("T_DriverEvaluation") || tableName.equalsIgnoreCase("T_ToolsEntry")) {
			list.add(new CalloutDriverTest());
		}
		//
		if (tableName.equalsIgnoreCase("T_Inverter_Profile") || tableName.equalsIgnoreCase("T_Solar_Generation_Entry")
				|| tableName.equalsIgnoreCase("T_Utility_Meter_Entry") || tableName.equalsIgnoreCase("T_IREC_Entry")) {
			list.add(new CalloutEnergyMonitoring());
		}
		if (tableName.equalsIgnoreCase("T_KPIGoalAssessment") || tableName.equalsIgnoreCase("T_KPIBehaviour")
				|| tableName.equalsIgnoreCase("T_KPIEmployee") || tableName.equalsIgnoreCase("T_HR_NMConfirmation")) {

			list.add(new CalloutEvaluationKPI());
		}

		if (tableName.equalsIgnoreCase("HR_PerformanceEvaluation")) {
			list.add(new CalloutEvaluation());
		}

		if (tableName.equalsIgnoreCase("HR_ExitInterview")) {
			list.add(new CalloutExitInterview());
		}
		if (tableName.equalsIgnoreCase("T_ICLicense") || tableName.equalsIgnoreCase("T_ICFirst_Aid")
				|| tableName.equalsIgnoreCase("T_Fire_Extinguisher_Items")) {

			list.add(new CalloutExpiredDate());
		}
		//
		if (tableName.equalsIgnoreCase("T_FM_ProductBOMLine")) {
			list.add(new CalloutFeedMixRecipe());
		}
		if (tableName.equalsIgnoreCase("T_HR_FSEmployee") || tableName.equalsIgnoreCase("T_HR_FSPayable")
				|| tableName.equalsIgnoreCase("T_HR_FSReceivable") || tableName.equalsIgnoreCase("T_EmpHistory")) {

			list.add(new CalloutFinalSattlement());
		}

		if (tableName.equalsIgnoreCase("T_HR_FSMan")) {
			list.add(new CalloutFirstSecondMan());
		}

		if (tableName.equalsIgnoreCase("T_FlockPerformance")) {
			list.add(new CalloutFlockPerformance());
		}

		if (tableName.equalsIgnoreCase("T_ICGeneral")) {
			list.add(new CalloutHRCompliance());
		}

		if (tableName.equalsIgnoreCase("T_HR_NMConfirmation")) {
			list.add(new CalloutHRConfirmation());
		}

		if (tableName.equalsIgnoreCase("M_InOutLine")) {
			list.add(new CalloutInOutExt());
		}
		if (tableName.equalsIgnoreCase("T_InvLine")) {
			list.add(new CalloutInvLine());
		}
		if (tableName.equalsIgnoreCase("HR_LoanApplication")) {
			list.add(new CalloutLoanApplication());
		}
		if (tableName.equalsIgnoreCase("T_CSR")) {
			list.add(new CalloutMedicalBill());
		}
		if (tableName.equalsIgnoreCase("T_MPF_Registration")) {
			list.add(new CalloutMPFRegistration());
		}
		if (tableName.equalsIgnoreCase("HR_Attribute") || tableName.equalsIgnoreCase("HR_Attendance")) {

			list.add(new CalloutPayroll());
		}
		if (tableName.equalsIgnoreCase("T_ICManpower")) {
			list.add(new CalloutPermanentWorkerNumber());
			list.add(new CalloutPermanentWorker());
		}
		
		if (tableName.equalsIgnoreCase("C_ProjectTask")) {
		    list.add(new CalloutProjectExt());
		}

		if (tableName.equalsIgnoreCase("C_ProjectLine")) {
		    list.add(new CalloutProjectExt());
		}
		if (tableName.equalsIgnoreCase("T_HR_RecruitmentRequisition")
			    || tableName.equalsIgnoreCase("T_HR_RecruitmentJoining")
			    || tableName.equalsIgnoreCase("T_HR_RecruitmentEmployeeRef")) {

			    list.add(new CallOutRecruitmentRequisition());
			}
		
		if (tableName.equalsIgnoreCase("M_Requisition")
			    || tableName.equalsIgnoreCase("T_Consumed_Components")) {
			    
			    list.add(new CalloutRequisitionExt());
			}
		if (tableName.equalsIgnoreCase("T_ICGeneral")) {
		    list.add(new CalloutSupervisor());
		}
		if (tableName.equalsIgnoreCase("MP_OT_Task")) {
		    list.add(new CalloutTaskEfficiency());
		}
		
		
		
		
		
		

		return list != null ? list.toArray(new IColumnCallout[0]) : new IColumnCallout[0];
	}

}
