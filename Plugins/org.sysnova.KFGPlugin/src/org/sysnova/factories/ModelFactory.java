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
import org.compiere.model.PO;
import org.compiere.util.Env;
import org.sysnova.model.MAnalysis;
import org.sysnova.model.MBankStatementLineExt;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MBPartnerExt;
import org.sysnova.model.MBPBankAccountExt;
import org.sysnova.model.MBpGrDiscounts;
import org.sysnova.model.MClientExt;
import org.sysnova.model.MDiscountSchemaExt;

import org.sysnova.model.MHRAchievement;
import org.sysnova.model.MHRAttendance;
import org.sysnova.model.MHRAttribute;
import org.sysnova.model.MHRConcept;
import org.sysnova.model.MHRDepartment;
import org.sysnova.model.MHREmployee;
import org.sysnova.model.MHRHistory;
import org.sysnova.model.MHRLeave;
import org.sysnova.model.MHRMovement;
import org.sysnova.model.MHRObjectives;
import org.sysnova.model.MHRPayroll;
import org.sysnova.model.MHRPayrollConcept;
import org.sysnova.model.MHRPerformanceEvaluation;
import org.sysnova.model.MHRProcess;
import org.sysnova.model.MHRYear;

import org.sysnova.model.MImportBusinessPartner;
import org.sysnova.model.MInOutLineExt;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MJournalBatchExt;
import org.sysnova.model.MLabTest;
import org.sysnova.model.MLeaveApplication;
import org.sysnova.model.MOrderExt;
import org.sysnova.model.MOrderLineExt;
import org.sysnova.model.MPaymentExt;
import org.sysnova.model.MProductionExt;

import org.sysnova.model.MProjectExt;
import org.sysnova.model.MProjectPhaseExt;
import org.sysnova.model.MProjectTaskExt;
import org.sysnova.model.MReceiving;
import org.sysnova.model.MRequisitionExt;
import org.sysnova.model.MRun;
import org.sysnova.model.MRunIngredient;
import org.sysnova.model.MSampleRegistration;


public class ModelFactory implements IModelFactory {

	@Override
	public Class<?> getClass(String tableName) {
		if (MBPBankAccountExt.Table_Name.equals(tableName)) return MBPBankAccountExt.class;
		if (MBPartnerExt.Table_Name.equals(tableName)) return MBPartnerExt.class;
		if (MAnalysis.Table_Name.equals(tableName)) return MAnalysis.class;
		if (MBankStatementLineExt.Table_Name.equals(tableName)) return MBankStatementLineExt.class;
		if (MBillChecking.Table_Name.equals(tableName)) return MBillChecking.class;
		if (MBPartnerExt.Table_Name.equals(tableName)) return MBPartnerExt.class;
		if (MBPBankAccountExt.Table_Name.equals(tableName)) return MBPBankAccountExt.class;
		if (MBpGrDiscounts.Table_Name.equals(tableName)) return MBpGrDiscounts.class;
		if (MClientExt.Table_Name.equals(tableName)) return MClientExt.class;
		if (MDiscountSchemaExt.Table_Name.equals(tableName)) return MDiscountSchemaExt.class;
		if (MHRAchievement.Table_Name.equals(tableName)) return MHRAchievement.class;
		if (MHRAttendance.Table_Name.equals(tableName)) return MHRAttendance.class;
		if (MHRAttribute.Table_Name.equals(tableName)) return MHRAttribute.class;
		if (MHRConcept.Table_Name.equals(tableName)) return MHRConcept.class;
		if (MHRDepartment.Table_Name.equals(tableName)) return MHRDepartment.class;
		if (MHREmployee.Table_Name.equals(tableName)) return MHREmployee.class;
		if (MHRHistory.Table_Name.equals(tableName)) return MHRHistory.class;
		if (MHRLeave.Table_Name.equals(tableName)) return MHRLeave.class;
		if (MHRMovement.Table_Name.equals(tableName)) return MHRMovement.class;
		if (MHRObjectives.Table_Name.equals(tableName)) return MHRObjectives.class;
		if (MHRPayroll.Table_Name.equals(tableName)) return MHRPayroll.class;
		if (MHRPayrollConcept.Table_Name.equals(tableName)) return MHRPayrollConcept.class;
		if (MHRPerformanceEvaluation.Table_Name.equals(tableName)) return MHRPerformanceEvaluation.class;
		if (MHRProcess.Table_Name.equals(tableName)) return MHRProcess.class;
		if (MHRYear.Table_Name.equals(tableName)) return MHRYear.class;
		if (MImportBusinessPartner.Table_Name.equals(tableName)) return MImportBusinessPartner.class;
		if (MInOutLineExt.Table_Name.equals(tableName)) return MInOutLineExt.class;
		if (MInventoryLineExt.Table_Name.equals(tableName)) return MInventoryLineExt.class;
		if (MInvoiceLineExt.Table_Name.equals(tableName)) return MInvoiceLineExt.class;
		if (MJournalBatchExt.Table_Name.equals(tableName)) return MJournalBatchExt.class;
		if (MLabTest.Table_Name.equals(tableName)) return MLabTest.class;
		if (MLeaveApplication.Table_Name.equals(tableName)) return MLeaveApplication.class;
		if (MOrderExt.Table_Name.equals(tableName)) return MOrderExt.class;
		if (MOrderLineExt.Table_Name.equals(tableName)) return MOrderLineExt.class;
		if (MPaymentExt.Table_Name.equals(tableName)) return MPaymentExt.class;
		if (MProductionExt.Table_Name.equals(tableName)) return MProductionExt.class;
		if (MProjectExt.Table_Name.equals(tableName)) return MProjectExt.class;
		if (MProjectPhaseExt.Table_Name.equals(tableName)) return MProjectPhaseExt.class;
		if (MProjectTaskExt.Table_Name.equals(tableName)) return MProjectTaskExt.class;
		if (MReceiving.Table_Name.equals(tableName)) return MReceiving.class;
		if (MRequisitionExt.Table_Name.equals(tableName)) return MRequisitionExt.class;
		if (MRun.Table_Name.equals(tableName)) return MRun.class;
		if (MRunIngredient.Table_Name.equals(tableName)) return MRunIngredient.class;
		if (MSampleRegistration.Table_Name.equals(tableName)) return MSampleRegistration.class;

 		return null;
	}

	@Override
	public PO getPO(String tableName, int Record_ID, String trxName) {
		if (MBPBankAccountExt.Table_Name.equals(tableName)) return new MBPBankAccountExt(Env.getCtx(), Record_ID, trxName);
		if (MBPartnerExt.Table_Name.equals(tableName)) return new MBPartnerExt(Env.getCtx(), Record_ID, trxName);
		if (MAnalysis.Table_Name.equals(tableName)) return new MAnalysis(Env.getCtx(), Record_ID, trxName);
		if (MBankStatementLineExt.Table_Name.equals(tableName)) return new MBankStatementLineExt(Env.getCtx(), Record_ID, trxName);
		if (MBillChecking.Table_Name.equals(tableName)) return new MBillChecking(Env.getCtx(), Record_ID, trxName);
		if (MBPartnerExt.Table_Name.equals(tableName)) return new MBPartnerExt(Env.getCtx(), Record_ID, trxName);
		if (MBPBankAccountExt.Table_Name.equals(tableName)) return new MBPBankAccountExt(Env.getCtx(), Record_ID, trxName);
		if (MBpGrDiscounts.Table_Name.equals(tableName)) return new MBpGrDiscounts(Env.getCtx(), Record_ID, trxName);
		if (MClientExt.Table_Name.equals(tableName)) return new MClientExt(Env.getCtx(), Record_ID, trxName);
		if (MDiscountSchemaExt.Table_Name.equals(tableName)) return new MDiscountSchemaExt(Env.getCtx(), Record_ID, trxName);
		if (MHRAchievement.Table_Name.equals(tableName)) return new MHRAchievement(Env.getCtx(), Record_ID, trxName);
		if (MHRAttendance.Table_Name.equals(tableName)) return new MHRAttendance(Env.getCtx(), Record_ID, trxName);
		if (MHRAttribute.Table_Name.equals(tableName)) return new MHRAttribute(Env.getCtx(), Record_ID, trxName);
		if (MHRConcept.Table_Name.equals(tableName)) return new MHRConcept(Env.getCtx(), Record_ID, trxName);
		if (MHRDepartment.Table_Name.equals(tableName)) return new MHRDepartment(Env.getCtx(), Record_ID, trxName);
		if (MHREmployee.Table_Name.equals(tableName)) return new MHREmployee(Env.getCtx(), Record_ID, trxName);
		if (MHRHistory.Table_Name.equals(tableName)) return new MHRHistory(Env.getCtx(), Record_ID, trxName);
		if (MHRLeave.Table_Name.equals(tableName)) return new MHRLeave(Env.getCtx(), Record_ID, trxName);
		if (MHRMovement.Table_Name.equals(tableName)) return new MHRMovement(Env.getCtx(), Record_ID, trxName);
		if (MHRObjectives.Table_Name.equals(tableName)) return new MHRObjectives(Env.getCtx(), Record_ID, trxName);
		if (MHRPayroll.Table_Name.equals(tableName)) return new MHRPayroll(Env.getCtx(), Record_ID, trxName);
		if (MHRPayrollConcept.Table_Name.equals(tableName)) return new MHRPayrollConcept(Env.getCtx(), Record_ID, trxName);
		if (MHRPerformanceEvaluation.Table_Name.equals(tableName)) return new MHRPerformanceEvaluation(Env.getCtx(), Record_ID, trxName);
		if (MHRProcess.Table_Name.equals(tableName)) return new MHRProcess(Env.getCtx(), Record_ID, trxName);
		if (MHRYear.Table_Name.equals(tableName)) return new MHRYear(Env.getCtx(), Record_ID, trxName);
		if (MImportBusinessPartner.Table_Name.equals(tableName)) return new MImportBusinessPartner(Env.getCtx(), Record_ID, trxName);
		if (MInOutLineExt.Table_Name.equals(tableName)) return new MInOutLineExt(Env.getCtx(), Record_ID, trxName);
		if (MInventoryLineExt.Table_Name.equals(tableName)) return new MInventoryLineExt(Env.getCtx(), Record_ID, trxName);
		if (MInvoiceLineExt.Table_Name.equals(tableName)) return new MInvoiceLineExt(Env.getCtx(), Record_ID, trxName);
		if (MJournalBatchExt.Table_Name.equals(tableName)) return new MJournalBatchExt(Env.getCtx(), Record_ID, trxName);
		if (MLabTest.Table_Name.equals(tableName)) return new MLabTest(Env.getCtx(), Record_ID, trxName);
		if (MLeaveApplication.Table_Name.equals(tableName)) return new MLeaveApplication(Env.getCtx(), Record_ID, trxName);
		if (MOrderExt.Table_Name.equals(tableName)) return new MOrderExt(Env.getCtx(), Record_ID, trxName);
		if (MOrderLineExt.Table_Name.equals(tableName)) return new MOrderLineExt(Env.getCtx(), Record_ID, trxName);
		if (MPaymentExt.Table_Name.equals(tableName)) return new MPaymentExt(Env.getCtx(), Record_ID, trxName);
		if (MProductionExt.Table_Name.equals(tableName)) return new MProductionExt(Env.getCtx(), Record_ID, trxName);
		if (MProjectExt.Table_Name.equals(tableName)) return new MProjectExt(Env.getCtx(), Record_ID, trxName);
		if (MProjectPhaseExt.Table_Name.equals(tableName)) return new MProjectPhaseExt(Env.getCtx(), Record_ID, trxName);
		if (MProjectTaskExt.Table_Name.equals(tableName)) return new MProjectTaskExt(Env.getCtx(), Record_ID, trxName);
		if (MReceiving.Table_Name.equals(tableName)) return new MReceiving(Env.getCtx(), Record_ID, trxName);
		if (MRequisitionExt.Table_Name.equals(tableName)) return new MRequisitionExt(Env.getCtx(), Record_ID, trxName);
		if (MRun.Table_Name.equals(tableName)) return new MRun(Env.getCtx(), Record_ID, trxName);
		if (MRunIngredient.Table_Name.equals(tableName)) return new MRunIngredient(Env.getCtx(), Record_ID, trxName);
		if (MSampleRegistration.Table_Name.equals(tableName)) return new MSampleRegistration(Env.getCtx(), Record_ID, trxName);

		//MBankStatementLineExt
		return null;
	}

	@Override
	public PO getPO(String tableName, ResultSet rs, String trxName) {
		if (MBPBankAccountExt.Table_Name.equals(tableName)) return new MBPBankAccountExt(Env.getCtx(), rs, trxName);
		if (MBPartnerExt.Table_Name.equals(tableName)) return new MBPartnerExt(Env.getCtx(), rs, trxName);
		if (MAnalysis.Table_Name.equals(tableName)) return new MAnalysis(Env.getCtx(), rs, trxName);
		if (MBankStatementLineExt.Table_Name.equals(tableName)) return new MBankStatementLineExt(Env.getCtx(), rs, trxName);
		if (MBillChecking.Table_Name.equals(tableName)) return new MBillChecking(Env.getCtx(), rs, trxName);
		if (MBPartnerExt.Table_Name.equals(tableName)) return new MBPartnerExt(Env.getCtx(), rs, trxName);
		if (MBPBankAccountExt.Table_Name.equals(tableName)) return new MBPBankAccountExt(Env.getCtx(), rs, trxName);
		if (MBpGrDiscounts.Table_Name.equals(tableName)) return new MBpGrDiscounts(Env.getCtx(), rs, trxName);
		if (MClientExt.Table_Name.equals(tableName)) return new MClientExt(Env.getCtx(), rs, trxName);
		if (MDiscountSchemaExt.Table_Name.equals(tableName)) return new MDiscountSchemaExt(Env.getCtx(), rs, trxName);
		if (MHRAchievement.Table_Name.equals(tableName)) return new MHRAchievement(Env.getCtx(), rs, trxName);
		if (MHRAttendance.Table_Name.equals(tableName)) return new MHRAttendance(Env.getCtx(), rs, trxName);
		if (MHRAttribute.Table_Name.equals(tableName)) return new MHRAttribute(Env.getCtx(), rs, trxName);
		if (MHRConcept.Table_Name.equals(tableName)) return new MHRConcept(Env.getCtx(), rs, trxName);
		if (MHRDepartment.Table_Name.equals(tableName)) return new MHRDepartment(Env.getCtx(), rs, trxName);
		if (MHREmployee.Table_Name.equals(tableName)) return new MHREmployee(Env.getCtx(), rs, trxName);
		if (MHRHistory.Table_Name.equals(tableName)) return new MHRHistory(Env.getCtx(), rs, trxName);
		if (MHRLeave.Table_Name.equals(tableName)) return new MHRLeave(Env.getCtx(), rs, trxName);
		if (MHRMovement.Table_Name.equals(tableName)) return new MHRMovement(Env.getCtx(), rs, trxName);
		if (MHRObjectives.Table_Name.equals(tableName)) return new MHRObjectives(Env.getCtx(), rs, trxName);
		if (MHRPayroll.Table_Name.equals(tableName)) return new MHRPayroll(Env.getCtx(), rs, trxName);
		if (MHRPayrollConcept.Table_Name.equals(tableName)) return new MHRPayrollConcept(Env.getCtx(), rs, trxName);
		if (MHRPerformanceEvaluation.Table_Name.equals(tableName)) return new MHRPerformanceEvaluation(Env.getCtx(), rs, trxName);
		if (MHRProcess.Table_Name.equals(tableName)) return new MHRProcess(Env.getCtx(), rs, trxName);
		if (MHRYear.Table_Name.equals(tableName)) return new MHRYear(Env.getCtx(), rs, trxName);
		if (MImportBusinessPartner.Table_Name.equals(tableName)) return new MImportBusinessPartner(Env.getCtx(), rs, trxName);
		if (MInOutLineExt.Table_Name.equals(tableName)) return new MInOutLineExt(Env.getCtx(), rs, trxName);
		if (MInventoryLineExt.Table_Name.equals(tableName)) return new MInventoryLineExt(Env.getCtx(), rs, trxName);
		if (MInvoiceLineExt.Table_Name.equals(tableName)) return new MInvoiceLineExt(Env.getCtx(), rs, trxName);
		if (MJournalBatchExt.Table_Name.equals(tableName)) return new MJournalBatchExt(Env.getCtx(), rs, trxName);
		if (MLabTest.Table_Name.equals(tableName)) return new MLabTest(Env.getCtx(), rs, trxName);
		if (MLeaveApplication.Table_Name.equals(tableName)) return new MLeaveApplication(Env.getCtx(), rs, trxName);
		if (MOrderExt.Table_Name.equals(tableName)) return new MOrderExt(Env.getCtx(), rs, trxName);
		if (MOrderLineExt.Table_Name.equals(tableName)) return new MOrderLineExt(Env.getCtx(), rs, trxName);
		if (MPaymentExt.Table_Name.equals(tableName)) return new MPaymentExt(Env.getCtx(), rs, trxName);
		if (MProductionExt.Table_Name.equals(tableName)) return new MProductionExt(Env.getCtx(), rs, trxName);
		if (MProjectExt.Table_Name.equals(tableName)) return new MProjectExt(Env.getCtx(), rs, trxName);
		if (MProjectPhaseExt.Table_Name.equals(tableName)) return new MProjectPhaseExt(Env.getCtx(), rs, trxName);
		if (MProjectTaskExt.Table_Name.equals(tableName)) return new MProjectTaskExt(Env.getCtx(), rs, trxName);
		if (MReceiving.Table_Name.equals(tableName)) return new MReceiving(Env.getCtx(), rs, trxName);
		if (MRequisitionExt.Table_Name.equals(tableName)) return new MRequisitionExt(Env.getCtx(), rs, trxName);
		if (MRun.Table_Name.equals(tableName)) return new MRun(Env.getCtx(), rs, trxName);
		if (MRunIngredient.Table_Name.equals(tableName)) return new MRunIngredient(Env.getCtx(), rs, trxName);
		if (MSampleRegistration.Table_Name.equals(tableName)) return new MSampleRegistration(Env.getCtx(), rs, trxName);

		//MBankStatementLineExt
		return null;
	}

}
