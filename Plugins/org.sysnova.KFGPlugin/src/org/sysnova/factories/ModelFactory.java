/**********************************************************************
* This file is part of iDempiere ERP Open Source                      *
* http://www.idempiere.org                                            *
*                                                                     *
* Copyright (C) Contributors                                          *
*                                                                     *
* This program is free software; you can redistribute it and/or       *
* modify it under the terms of the GNU General Public License         *
* as published by the Free Software Foundation; either version 2      *
* of the License, or (at your option) any later version.              *
*                                                                     *
* This program is distributed in the hope that it will be useful,     *
* but WITHOUT ANY WARRANTY; without even the implied warranty of      *
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the        *
* GNU General Public License for more details.                        *
*                                                                     *
* You should have received a copy of the GNU General Public License   *
* along with this program; if not, write to the Free Software         *
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston,          *
* MA 02110-1301, USA.                                                 *
*                                                                     *
* Contributors:                                                       *
* - Carlos Ruiz - globalqss                                           *
**********************************************************************/

package org.sysnova.factories;

import java.sql.ResultSet;

import org.adempiere.base.IModelFactory;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.PO;
import org.compiere.util.Env;
import org.sysnova.model.I_Vehicle_Trip;
import org.sysnova.model.MAllocationHdrExt;
import org.sysnova.model.MAlternateProductBOM;
import org.sysnova.model.MAnalysis;
import org.sysnova.model.MBankStatementLineExt;
import org.sysnova.model.MBatchnumgeneration;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MBillCheckOrg;
import org.sysnova.model.MBPartnerExt;
import org.sysnova.model.MbPartnerTerms;
import org.sysnova.model.MBPBankAccountExt;
import org.sysnova.model.MBpGrDiscounts;
import org.sysnova.model.MBusinessPartnerInfo;
import org.sysnova.model.MCashLineExt;
import org.sysnova.model.MClientExt;
import org.sysnova.model.MDiscountSchemaExt;
import org.sysnova.model.MFlockPerformance;
import org.sysnova.model.MFreightOrder;
import org.sysnova.model.MFreightOrderLine;
import org.sysnova.model.MHRAttendance;
import org.sysnova.model.MHRAttribute;
import org.sysnova.model.MHRConcept;
import org.sysnova.model.MHRDepartment;
import org.sysnova.model.MHREmployee;
import org.sysnova.model.MHRHistory;
import org.sysnova.model.MHRMovement;
import org.sysnova.model.MHRPayroll;
import org.sysnova.model.MHRPayrollConcept;
import org.sysnova.model.MHRPerformanceEvaluation;
import org.sysnova.model.MHRProcess;
import org.sysnova.model.MHRRecruitmentRequisition;
import org.sysnova.model.MHRYear;
import org.sysnova.model.MICComplianceIssues;
import org.sysnova.model.MICFireExtinguisher;
import org.sysnova.model.MICFireExtinguisherItems;
import org.sysnova.model.MICFireFighting;
import org.sysnova.model.MICFirstAid;
import org.sysnova.model.MICGeneral;
import org.sysnova.model.MICLicense;
import org.sysnova.model.MICManpower;
import org.sysnova.model.MICRegulatoryRegisters;
import org.sysnova.model.MImportBusinessPartner;
import org.sysnova.model.MInLine;
import org.sysnova.model.MInOutExt;
import org.sysnova.model.MInOutLineExt;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MJournalBatchExt;
import org.sysnova.model.MLabTest;
import org.sysnova.model.MLeaveApplication;
import org.sysnova.model.MMatchInvExt;
import org.sysnova.model.MMovementExt;
import org.sysnova.model.MMPFRegistration;
import org.sysnova.model.MMPJobStandardResource;
import org.sysnova.model.MMPJobStandardTask;
import org.sysnova.model.MMPMaintain;
import org.sysnova.model.MMPMaintainResource;
import org.sysnova.model.MMPMaintainTask;
import org.sysnova.model.MMPOT;
import org.sysnova.model.MMPOTResource;
import org.sysnova.model.MMPOTTask;
import org.sysnova.model.MMPPrognosis;
import org.sysnova.model.MOrderExt;
import org.sysnova.model.MOrderLineExt;
import org.sysnova.model.MPaymentExt;
import org.sysnova.model.MPGenerateOT;
import org.sysnova.model.MPRequestOT;
import org.sysnova.model.MProductionExt;
import org.sysnova.model.MProjectExt;
import org.sysnova.model.MProjectLineExt;
import org.sysnova.model.MProjectPhaseExt;
import org.sysnova.model.MProjectTaskExt;
import org.sysnova.model.MPurchaseBillSubmission;
import org.sysnova.model.MRequisitionExt;
import org.sysnova.model.MRfQResponseLineExt;
import org.sysnova.model.MRunIngredient;
import org.sysnova.model.MSampleRegistration;
import org.sysnova.model.MSupplier;
import org.sysnova.model.MTripExpence;
import org.sysnova.model.MVehicleKplTransaction;
import org.sysnova.model.TCustomerAssignmentExt;
import org.sysnova.model.TSupervisorAssignmentExt;
import org.sysnova.model.X_M_DiscountType;
import org.sysnova.model.X_Vehicle_Trip;

public class ModelFactory implements IModelFactory {

	@Override
	public Class<?> getClass(String tableName) {

		if (MAllocationHdrExt.Table_Name.equals(tableName))
			return MAllocationHdrExt.class;
		if (MAlternateProductBOM.Table_Name.equals(tableName))
			return MAlternateProductBOM.class;
		if (MAnalysis.Table_Name.equals(tableName))
			return MAnalysis.class;
		if (MBankStatementLineExt.Table_Name.equals(tableName))
			return MBankStatementLineExt.class;
		if (MBatchnumgeneration.Table_Name.equals(tableName))
			return MBatchnumgeneration.class;
		if (MBillChecking.Table_Name.equals(tableName))
			return MBillChecking.class;
		if (MBillCheckOrg.Table_Name.equals(tableName))
			return MBillCheckOrg.class;
		if (MBPartnerExt.Table_Name.equals(tableName))
			return MBPartnerExt.class;
		if (MbPartnerTerms.Table_Name.equals(tableName))
			return MbPartnerTerms.class;
		if (MBPBankAccountExt.Table_Name.equals(tableName))
			return MBPBankAccountExt.class;
		if (MBpGrDiscounts.Table_Name.equals(tableName))
			return MBpGrDiscounts.class;
		if (MBusinessPartnerInfo.Table_Name.equals(tableName))
			return MBusinessPartnerInfo.class;
		if (MCashLineExt.Table_Name.equals(tableName))
			return MCashLineExt.class;
		if (MClientExt.Table_Name.equals(tableName))
			return MClientExt.class;
		if (MDiscountSchemaExt.Table_Name.equals(tableName))
			return MDiscountSchemaExt.class;
		if (MFlockPerformance.Table_Name.equals(tableName))
			return MFlockPerformance.class;
		if (MFreightOrder.Table_Name.equals(tableName))
			return MFreightOrder.class;
		if (MFreightOrderLine.Table_Name.equals(tableName))
			return MFreightOrderLine.class;
		if (MHRAttendance.Table_Name.equals(tableName))
			return MHRAttendance.class;
		if (MHRAttribute.Table_Name.equals(tableName))
			return MHRAttribute.class;
		if (MHRConcept.Table_Name.equals(tableName))
			return MHRConcept.class;
		if (MHRDepartment.Table_Name.equals(tableName))
			return MHRDepartment.class;
		if (MHREmployee.Table_Name.equals(tableName))
			return MHREmployee.class;
		if (MHRHistory.Table_Name.equals(tableName))
			return MHRHistory.class;
		if (MHRMovement.Table_Name.equals(tableName))
			return MHRMovement.class;
		if (MHRPayroll.Table_Name.equals(tableName))
			return MHRPayroll.class;
		if (MHRPayrollConcept.Table_Name.equals(tableName))
			return MHRPayrollConcept.class;
		if (MHRPerformanceEvaluation.Table_Name.equals(tableName))
			return MHRPerformanceEvaluation.class;
		if (MHRProcess.Table_Name.equals(tableName))
			return MHRProcess.class;
		if (MHRRecruitmentRequisition.Table_Name.equals(tableName))
			return MHRRecruitmentRequisition.class;
		if (MHRYear.Table_Name.equals(tableName))
			return MHRYear.class;
		if (MICComplianceIssues.Table_Name.equals(tableName))
			return MICComplianceIssues.class;
		if (MICFireExtinguisher.Table_Name.equals(tableName))
			return MICFireExtinguisher.class;
		if (MICFireExtinguisherItems.Table_Name.equals(tableName))
			return MICFireExtinguisherItems.class;
		if (MICFireFighting.Table_Name.equals(tableName))
			return MICFireFighting.class;
		if (MICFirstAid.Table_Name.equals(tableName))
			return MICFirstAid.class;
		if (MICGeneral.Table_Name.equals(tableName))
			return MICGeneral.class;
		if (MICLicense.Table_Name.equals(tableName))
			return MICLicense.class;
		if (MICManpower.Table_Name.equals(tableName))
			return MICManpower.class;
		if (MICRegulatoryRegisters.Table_Name.equals(tableName))
			return MICRegulatoryRegisters.class;
		if (MImportBusinessPartner.Table_Name.equals(tableName))
			return MImportBusinessPartner.class;
		if (MInLine.Table_Name.equals(tableName))
			return MInLine.class;
		if (MInOutExt.Table_Name.equals(tableName))
			return MInOutExt.class;
		if (MInOutLineExt.Table_Name.equals(tableName))
			return MInOutLineExt.class;
		if (MInventoryLineExt.Table_Name.equals(tableName))
			return MInventoryLineExt.class;
		if (MInvoiceExt.Table_Name.equals(tableName))
			return MInvoiceExt.class;
		if (MInvoiceLine.Table_Name.equals(tableName))
			return MInvoiceLineExt.class;
		if (MJournalBatchExt.Table_Name.equals(tableName))
			return MJournalBatchExt.class;
		if (MLabTest.Table_Name.equals(tableName))
			return MLabTest.class;
		if (MLeaveApplication.Table_Name.equals(tableName))
			return MLeaveApplication.class;
		if (MMatchInvExt.Table_Name.equals(tableName))
			return MMatchInvExt.class;
		if (MMovementExt.Table_Name.equals(tableName))
			return MMovementExt.class;
		if (MMPFRegistration.Table_Name.equals(tableName))
			return MMPFRegistration.class;
		if (MMPJobStandardResource.Table_Name.equals(tableName))
			return MMPJobStandardResource.class;
		if (MMPJobStandardTask.Table_Name.equals(tableName))
			return MMPJobStandardTask.class;
		if (MMPMaintain.Table_Name.equals(tableName))
			return MMPMaintain.class;
		if (MMPMaintainResource.Table_Name.equals(tableName))
			return MMPMaintainResource.class;
		if (MMPMaintainTask.Table_Name.equals(tableName))
			return MMPMaintainTask.class;
		if (MMPOT.Table_Name.equals(tableName))
			return MMPOT.class;
		if (MMPOTResource.Table_Name.equals(tableName))
			return MMPOTResource.class;
		if (MMPOTTask.Table_Name.equals(tableName))
			return MMPOTTask.class;
		if (MMPPrognosis.Table_Name.equals(tableName))
			return MMPPrognosis.class;
		if (MOrderExt.Table_Name.equals(tableName))
			return MOrderExt.class;
		if (MOrderLineExt.Table_Name.equals(tableName))
			return MOrderLineExt.class;
		if (MPaymentExt.Table_Name.equals(tableName))
			return MPaymentExt.class;
		if (MProductionExt.Table_Name.equals(tableName))
			return MProductionExt.class;
		if (MProjectExt.Table_Name.equals(tableName))
			return MProjectExt.class;
		if (MProjectLineExt.Table_Name.equals(tableName))
			return MProjectLineExt.class;
		if (MProjectPhaseExt.Table_Name.equals(tableName))
			return MProjectPhaseExt.class;
		if (MProjectTaskExt.Table_Name.equals(tableName))
			return MProjectTaskExt.class;
		if (MPurchaseBillSubmission.Table_Name.equals(tableName))
			return MPurchaseBillSubmission.class;
		if (MRequisitionExt.Table_Name.equals(tableName))
			return MRequisitionExt.class;
		if (MRfQResponseLineExt.Table_Name.equals(tableName))
			return MRfQResponseLineExt.class;
		if (MRunIngredient.Table_Name.equals(tableName))
			return MRunIngredient.class;
		if (MSampleRegistration.Table_Name.equals(tableName))
			return MSampleRegistration.class;
		if (MSupplier.Table_Name.equals(tableName))
			return MSupplier.class;
		if (MTripExpence.Table_Name.equals(tableName))
			return MTripExpence.class;
		if (MVehicleKplTransaction.Table_Name.equals(tableName))
			return MVehicleKplTransaction.class;
		if (TCustomerAssignmentExt.Table_Name.equals(tableName))
			return TCustomerAssignmentExt.class;
		if (TSupervisorAssignmentExt.Table_Name.equals(tableName))
			return TSupervisorAssignmentExt.class;
		//X_Vehicle_Trip
		if (X_Vehicle_Trip.Table_Name.equals(tableName))
			return X_Vehicle_Trip.class;
	
		
		if (X_M_DiscountType.Table_Name.equals(tableName))
			return X_M_DiscountType.class;

		return null;
	}

	@Override
	public PO getPO(String tableName, int Record_ID, String trxName) {

		if (MAllocationHdrExt.Table_Name.equals(tableName))
			return new MAllocationHdrExt(Env.getCtx(), Record_ID, trxName);
		if (MAlternateProductBOM.Table_Name.equals(tableName))
			return new MAlternateProductBOM(Env.getCtx(), Record_ID, trxName);
		if (MAnalysis.Table_Name.equals(tableName))
			return new MAnalysis(Env.getCtx(), Record_ID, trxName);
		if (MBankStatementLineExt.Table_Name.equals(tableName))
			return new MBankStatementLineExt(Env.getCtx(), Record_ID, trxName);
		if (MBatchnumgeneration.Table_Name.equals(tableName))
			return new MBatchnumgeneration(Env.getCtx(), Record_ID, trxName);
		if (MBillChecking.Table_Name.equals(tableName))
			return new MBillChecking(Env.getCtx(), Record_ID, trxName);
		if (MBillCheckOrg.Table_Name.equals(tableName))
			return new MBillCheckOrg(Env.getCtx(), Record_ID, trxName);
		if (MBPartnerExt.Table_Name.equals(tableName))
			return new MBPartnerExt(Env.getCtx(), Record_ID, trxName);
		if (MbPartnerTerms.Table_Name.equals(tableName))
			return new MbPartnerTerms(Env.getCtx(), Record_ID, trxName);
		if (MBPBankAccountExt.Table_Name.equals(tableName))
			return new MBPBankAccountExt(Env.getCtx(), Record_ID, trxName);
		if (MBpGrDiscounts.Table_Name.equals(tableName))
			return new MBpGrDiscounts(Env.getCtx(), Record_ID, trxName);
		if (MBusinessPartnerInfo.Table_Name.equals(tableName))
			return new MBusinessPartnerInfo(Env.getCtx(), Record_ID, trxName);
		if (MCashLineExt.Table_Name.equals(tableName))
			return new MCashLineExt(Env.getCtx(), Record_ID, trxName);
		if (MClientExt.Table_Name.equals(tableName))
			return new MClientExt(Env.getCtx(), Record_ID, trxName);
		if (MDiscountSchemaExt.Table_Name.equals(tableName))
			return new MDiscountSchemaExt(Env.getCtx(), Record_ID, trxName);
		if (MFlockPerformance.Table_Name.equals(tableName))
			return new MFlockPerformance(Env.getCtx(), Record_ID, trxName);
		if (MFreightOrder.Table_Name.equals(tableName))
			return new MFreightOrder(Env.getCtx(), Record_ID, trxName);
		if (MFreightOrderLine.Table_Name.equals(tableName))
			return new MFreightOrderLine(Env.getCtx(), Record_ID, trxName);
		if (MHRAttendance.Table_Name.equals(tableName))
			return new MHRAttendance(Env.getCtx(), Record_ID, trxName);
		if (MHRAttribute.Table_Name.equals(tableName))
			return new MHRAttribute(Env.getCtx(), Record_ID, trxName);
		if (MHRConcept.Table_Name.equals(tableName))
			return new MHRConcept(Env.getCtx(), Record_ID, trxName);
		if (MHRDepartment.Table_Name.equals(tableName))
			return new MHRDepartment(Env.getCtx(), Record_ID, trxName);
		if (MHREmployee.Table_Name.equals(tableName))
			return new MHREmployee(Env.getCtx(), Record_ID, trxName);
		if (MHRHistory.Table_Name.equals(tableName))
			return new MHRHistory(Env.getCtx(), Record_ID, trxName);
		if (MHRMovement.Table_Name.equals(tableName))
			return new MHRMovement(Env.getCtx(), Record_ID, trxName);
		if (MHRPayroll.Table_Name.equals(tableName))
			return new MHRPayroll(Env.getCtx(), Record_ID, trxName);
		if (MHRPayrollConcept.Table_Name.equals(tableName))
			return new MHRPayrollConcept(Env.getCtx(), Record_ID, trxName);
		if (MHRPerformanceEvaluation.Table_Name.equals(tableName))
			return new MHRPerformanceEvaluation(Env.getCtx(), Record_ID, trxName);
		if (MHRProcess.Table_Name.equals(tableName))
			return new MHRProcess(Env.getCtx(), Record_ID, trxName);
		if (MHRRecruitmentRequisition.Table_Name.equals(tableName))
			return new MHRRecruitmentRequisition(Env.getCtx(), Record_ID, trxName);
		if (MHRYear.Table_Name.equals(tableName))
			return new MHRYear(Env.getCtx(), Record_ID, trxName);
		if (MICComplianceIssues.Table_Name.equals(tableName))
			return new MICComplianceIssues(Env.getCtx(), Record_ID, trxName);
		if (MICFireExtinguisher.Table_Name.equals(tableName))
			return new MICFireExtinguisher(Env.getCtx(), Record_ID, trxName);
		if (MICFireExtinguisherItems.Table_Name.equals(tableName))
			return new MICFireExtinguisherItems(Env.getCtx(), Record_ID, trxName);
		if (MICFireFighting.Table_Name.equals(tableName))
			return new MICFireFighting(Env.getCtx(), Record_ID, trxName);
		if (MICFirstAid.Table_Name.equals(tableName))
			return new MICFirstAid(Env.getCtx(), Record_ID, trxName);
		if (MICGeneral.Table_Name.equals(tableName))
			return new MICGeneral(Env.getCtx(), Record_ID, trxName);
		if (MICLicense.Table_Name.equals(tableName))
			return new MICLicense(Env.getCtx(), Record_ID, trxName);
		if (MICManpower.Table_Name.equals(tableName))
			return new MICManpower(Env.getCtx(), Record_ID, trxName);
		if (MICRegulatoryRegisters.Table_Name.equals(tableName))
			return new MICRegulatoryRegisters(Env.getCtx(), Record_ID, trxName);
		if (MImportBusinessPartner.Table_Name.equals(tableName))
			return new MImportBusinessPartner(Env.getCtx(), Record_ID, trxName);
		if (MInLine.Table_Name.equals(tableName))
			return new MInLine(Env.getCtx(), Record_ID, trxName);
		if (MInOutExt.Table_Name.equals(tableName))
			return new MInOutExt(Env.getCtx(), Record_ID, trxName);
		if (MInOutLineExt.Table_Name.equals(tableName))
			return new MInOutLineExt(Env.getCtx(), Record_ID, trxName);
		if (MInventoryLineExt.Table_Name.equals(tableName))
			return new MInventoryLineExt(Env.getCtx(), Record_ID, trxName);
		if (MInvoiceExt.Table_Name.equals(tableName))
			return new MInvoiceExt(Env.getCtx(), Record_ID, trxName);
		if (MInvoiceLine.Table_Name.equals(tableName))
			return new MInvoiceLineExt(Env.getCtx(), Record_ID, trxName);
		if (MJournalBatchExt.Table_Name.equals(tableName))
			return new MJournalBatchExt(Env.getCtx(), Record_ID, trxName);
		if (MLabTest.Table_Name.equals(tableName))
			return new MLabTest(Env.getCtx(), Record_ID, trxName);
		if (MLeaveApplication.Table_Name.equals(tableName))
			return new MLeaveApplication(Env.getCtx(), Record_ID, trxName);
		if (MMatchInvExt.Table_Name.equals(tableName))
			return new MMatchInvExt(Env.getCtx(), Record_ID, trxName);
		if (MMovementExt.Table_Name.equals(tableName))
			return new MMovementExt(Env.getCtx(), Record_ID, trxName);
		if (MMPFRegistration.Table_Name.equals(tableName))
			return new MMPFRegistration(Env.getCtx(), Record_ID, trxName);
		if (MMPJobStandardResource.Table_Name.equals(tableName))
			return new MMPJobStandardResource(Env.getCtx(), Record_ID, trxName);
		if (MMPJobStandardTask.Table_Name.equals(tableName))
			return new MMPJobStandardTask(Env.getCtx(), Record_ID, trxName);
		if (MMPMaintain.Table_Name.equals(tableName))
			return new MMPMaintain(Env.getCtx(), Record_ID, trxName);
		if (MMPMaintainResource.Table_Name.equals(tableName))
			return new MMPMaintainResource(Env.getCtx(), Record_ID, trxName);
		if (MMPMaintainTask.Table_Name.equals(tableName))
			return new MMPMaintainTask(Env.getCtx(), Record_ID, trxName);
		if (MMPOT.Table_Name.equals(tableName))
			return new MMPOT(Env.getCtx(), Record_ID, trxName);
		if (MMPOTResource.Table_Name.equals(tableName))
			return new MMPOTResource(Env.getCtx(), Record_ID, trxName);
		if (MMPOTTask.Table_Name.equals(tableName))
			return new MMPOTTask(Env.getCtx(), Record_ID, trxName);
		if (MMPPrognosis.Table_Name.equals(tableName))
			return new MMPPrognosis(Env.getCtx(), Record_ID, trxName);
		if (MOrderExt.Table_Name.equals(tableName))
			return new MOrderExt(Env.getCtx(), Record_ID, trxName);
		if (MOrderLineExt.Table_Name.equals(tableName))
			return new MOrderLineExt(Env.getCtx(), Record_ID, trxName);
		if (MPaymentExt.Table_Name.equals(tableName))
			return new MPaymentExt(Env.getCtx(), Record_ID, trxName);
		if (MProductionExt.Table_Name.equals(tableName))
			return new MProductionExt(Env.getCtx(), Record_ID, trxName);
		if (MProjectExt.Table_Name.equals(tableName))
			return new MProjectExt(Env.getCtx(), Record_ID, trxName);
		if (MProjectLineExt.Table_Name.equals(tableName))
			return new MProjectLineExt(Env.getCtx(), Record_ID, trxName);
		if (MProjectPhaseExt.Table_Name.equals(tableName))
			return new MProjectPhaseExt(Env.getCtx(), Record_ID, trxName);
		if (MProjectTaskExt.Table_Name.equals(tableName))
			return new MProjectTaskExt(Env.getCtx(), Record_ID, trxName);
		if (MPurchaseBillSubmission.Table_Name.equals(tableName))
			return new MPurchaseBillSubmission(Env.getCtx(), Record_ID, trxName);
		if (MRequisitionExt.Table_Name.equals(tableName))
			return new MRequisitionExt(Env.getCtx(), Record_ID, trxName);
		if (MRfQResponseLineExt.Table_Name.equals(tableName))
			return new MRfQResponseLineExt(Env.getCtx(), Record_ID, trxName);
		if (MRunIngredient.Table_Name.equals(tableName))
			return new MRunIngredient(Env.getCtx(), Record_ID, trxName);
		if (MSampleRegistration.Table_Name.equals(tableName))
			return new MSampleRegistration(Env.getCtx(), Record_ID, trxName);
		if (MSupplier.Table_Name.equals(tableName))
			return new MSupplier(Env.getCtx(), Record_ID, trxName);
		if (MTripExpence.Table_Name.equals(tableName))
			return new MTripExpence(Env.getCtx(), Record_ID, trxName);
		if (MVehicleKplTransaction.Table_Name.equals(tableName))
			return new MVehicleKplTransaction(Env.getCtx(), Record_ID, trxName);
		if (TCustomerAssignmentExt.Table_Name.equals(tableName))
			return new TCustomerAssignmentExt(Env.getCtx(), Record_ID, trxName);
		if (TSupervisorAssignmentExt.Table_Name.equals(tableName))
			return new TSupervisorAssignmentExt(Env.getCtx(), Record_ID, trxName);
		//I_Vehicle_Trip
		if (X_Vehicle_Trip.Table_Name.equals(tableName))
			return new X_Vehicle_Trip(Env.getCtx(), Record_ID, trxName);
		
		if (X_M_DiscountType.Table_Name.equals(tableName))
			return new X_M_DiscountType(Env.getCtx(), Record_ID, trxName);
		return null;
	}

	@Override
	public PO getPO(String tableName, ResultSet rs, String trxName) {

		if (MAllocationHdrExt.Table_Name.equals(tableName))
			return new MAllocationHdrExt(Env.getCtx(), rs, trxName);
		if (MAlternateProductBOM.Table_Name.equals(tableName))
			return new MAlternateProductBOM(Env.getCtx(), rs, trxName);
		if (MAnalysis.Table_Name.equals(tableName))
			return new MAnalysis(Env.getCtx(), rs, trxName);
		if (MBankStatementLineExt.Table_Name.equals(tableName))
			return new MBankStatementLineExt(Env.getCtx(), rs, trxName);
		if (MBatchnumgeneration.Table_Name.equals(tableName))
			return new MBatchnumgeneration(Env.getCtx(), rs, trxName);
		if (MBillChecking.Table_Name.equals(tableName))
			return new MBillChecking(Env.getCtx(), rs, trxName);
		if (MBillCheckOrg.Table_Name.equals(tableName))
			return new MBillCheckOrg(Env.getCtx(), rs, trxName);
		if (MBPartnerExt.Table_Name.equals(tableName))
			return new MBPartnerExt(Env.getCtx(), rs, trxName);
		if (MbPartnerTerms.Table_Name.equals(tableName))
			return new MbPartnerTerms(Env.getCtx(), rs, trxName);
		if (MBPBankAccountExt.Table_Name.equals(tableName))
			return new MBPBankAccountExt(Env.getCtx(), rs, trxName);
		if (MBpGrDiscounts.Table_Name.equals(tableName))
			return new MBpGrDiscounts(Env.getCtx(), rs, trxName);
		if (MBusinessPartnerInfo.Table_Name.equals(tableName))
			return new MBusinessPartnerInfo(Env.getCtx(), rs, trxName);
		if (MCashLineExt.Table_Name.equals(tableName))
			return new MCashLineExt(Env.getCtx(), rs, trxName);
		if (MClientExt.Table_Name.equals(tableName))
			return new MClientExt(Env.getCtx(), rs, trxName);
		if (MDiscountSchemaExt.Table_Name.equals(tableName))
			return new MDiscountSchemaExt(Env.getCtx(), rs, trxName);
		if (MFlockPerformance.Table_Name.equals(tableName))
			return new MFlockPerformance(Env.getCtx(), rs, trxName);
		if (MFreightOrder.Table_Name.equals(tableName))
			return new MFreightOrder(Env.getCtx(), rs, trxName);
		if (MFreightOrderLine.Table_Name.equals(tableName))
			return new MFreightOrderLine(Env.getCtx(), rs, trxName);
		if (MHRAttendance.Table_Name.equals(tableName))
			return new MHRAttendance(Env.getCtx(), rs, trxName);
		if (MHRAttribute.Table_Name.equals(tableName))
			return new MHRAttribute(Env.getCtx(), rs, trxName);
		if (MHRConcept.Table_Name.equals(tableName))
			return new MHRConcept(Env.getCtx(), rs, trxName);
		if (MHRDepartment.Table_Name.equals(tableName))
			return new MHRDepartment(Env.getCtx(), rs, trxName);
		if (MHREmployee.Table_Name.equals(tableName))
			return new MHREmployee(Env.getCtx(), rs, trxName);
		if (MHRHistory.Table_Name.equals(tableName))
			return new MHRHistory(Env.getCtx(), rs, trxName);
		if (MHRMovement.Table_Name.equals(tableName))
			return new MHRMovement(Env.getCtx(), rs, trxName);
		if (MHRPayroll.Table_Name.equals(tableName))
			return new MHRPayroll(Env.getCtx(), rs, trxName);
		if (MHRPayrollConcept.Table_Name.equals(tableName))
			return new MHRPayrollConcept(Env.getCtx(), rs, trxName);
		if (MHRPerformanceEvaluation.Table_Name.equals(tableName))
			return new MHRPerformanceEvaluation(Env.getCtx(), rs, trxName);
		if (MHRProcess.Table_Name.equals(tableName))
			return new MHRProcess(Env.getCtx(), rs, trxName);
		if (MHRRecruitmentRequisition.Table_Name.equals(tableName))
			return new MHRRecruitmentRequisition(Env.getCtx(), rs, trxName);
		if (MHRYear.Table_Name.equals(tableName))
			return new MHRYear(Env.getCtx(), rs, trxName);
		if (MImportBusinessPartner.Table_Name.equals(tableName))
			return new MImportBusinessPartner(Env.getCtx(), rs, trxName);
		if (MInLine.Table_Name.equals(tableName))
			return new MInLine(Env.getCtx(), rs, trxName);
		if (MInOutExt.Table_Name.equals(tableName))
			return new MInOutExt(Env.getCtx(), rs, trxName);
		if (MInOutLineExt.Table_Name.equals(tableName))
			return new MInOutLineExt(Env.getCtx(), rs, trxName);
		if (MInventoryLineExt.Table_Name.equals(tableName))
			return new MInventoryLineExt(Env.getCtx(), rs, trxName);
		if (MInvoiceExt.Table_Name.equals(tableName))
			return new MInvoiceExt(Env.getCtx(), rs, trxName);
		if (MInvoiceLine.Table_Name.equals(tableName))
			return new MInvoiceLineExt(Env.getCtx(), rs, trxName);
		if (MJournalBatchExt.Table_Name.equals(tableName))
			return new MJournalBatchExt(Env.getCtx(), rs, trxName);
		if (MLabTest.Table_Name.equals(tableName))
			return new MLabTest(Env.getCtx(), rs, trxName);
		if (MLeaveApplication.Table_Name.equals(tableName))
			return new MLeaveApplication(Env.getCtx(), rs, trxName);
		if (MMatchInvExt.Table_Name.equals(tableName))
			return new MMatchInvExt(Env.getCtx(), rs, trxName);
		if (MMovementExt.Table_Name.equals(tableName))
			return new MMovementExt(Env.getCtx(), rs, trxName);
		if (MMPMaintainResource.Table_Name.equals(tableName))
			return new MMPMaintainResource(Env.getCtx(), rs, trxName);
		if (MOrderExt.Table_Name.equals(tableName))
			return new MOrderExt(Env.getCtx(), rs, trxName);
		if (MOrderLineExt.Table_Name.equals(tableName))
			return new MOrderLineExt(Env.getCtx(), rs, trxName);
		if (MPaymentExt.Table_Name.equals(tableName))
			return new MPaymentExt(Env.getCtx(), rs, trxName);
		if (MProductionExt.Table_Name.equals(tableName))
			return new MProductionExt(Env.getCtx(), rs, trxName);
		if (MProjectExt.Table_Name.equals(tableName))
			return new MProjectExt(Env.getCtx(), rs, trxName);
		if (MProjectLineExt.Table_Name.equals(tableName))
			return new MProjectLineExt(Env.getCtx(), rs, trxName);
		if (MProjectPhaseExt.Table_Name.equals(tableName))
			return new MProjectPhaseExt(Env.getCtx(), rs, trxName);
		if (MProjectTaskExt.Table_Name.equals(tableName))
			return new MProjectTaskExt(Env.getCtx(), rs, trxName);
		if (MRequisitionExt.Table_Name.equals(tableName))
			return new MRequisitionExt(Env.getCtx(), rs, trxName);
		if (MRfQResponseLineExt.Table_Name.equals(tableName))
			return new MRfQResponseLineExt(Env.getCtx(), rs, trxName);
		if (MRunIngredient.Table_Name.equals(tableName))
			return new MRunIngredient(Env.getCtx(), rs, trxName);
		if (MSampleRegistration.Table_Name.equals(tableName))
			return new MSampleRegistration(Env.getCtx(), rs, trxName);
		if (MSupplier.Table_Name.equals(tableName))
			return new MSupplier(Env.getCtx(), rs, trxName);
		if (MTripExpence.Table_Name.equals(tableName))
			return new MTripExpence(Env.getCtx(), rs, trxName);
		if (MVehicleKplTransaction.Table_Name.equals(tableName))
			return new MVehicleKplTransaction(Env.getCtx(), rs, trxName);
		if (TCustomerAssignmentExt.Table_Name.equals(tableName))
			return new TCustomerAssignmentExt(Env.getCtx(), rs, trxName);
		if (TSupervisorAssignmentExt.Table_Name.equals(tableName))
			return new TSupervisorAssignmentExt(Env.getCtx(), rs, trxName);
		//X_Vehicle_Trip
		if (X_Vehicle_Trip.Table_Name.equals(tableName))
			return new X_Vehicle_Trip(Env.getCtx(), rs, trxName);
		
		if (X_M_DiscountType.Table_Name.equals(tableName))
			return new X_M_DiscountType(Env.getCtx(), rs, trxName);
		
		return null;
	}

}
