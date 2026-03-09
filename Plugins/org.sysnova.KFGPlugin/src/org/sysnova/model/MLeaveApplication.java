/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.compiere.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.eevolution.model.X_HR_Employee;
import org.eevolution.model.X_HR_History;
import org.eevolution.model.X_T_LeaveApplication;
import org.eevolution.process.HRHistoryProcessing;

/**
 * Requisition Model
 *
 * @author Jorg Janke
 *
 * @author victor.perez@e-evolution.com, e-Evolution http://www.e-evolution.com
 *         <li>FR [ 2520591 ] Support multiples calendar for Org
 * @see http 
 *      ://sourceforge.net/tracker2/?func=detail&atid=879335&aid=2520591&group_id
 *      =176962
 * @version $Id: MBillChecking.java,v 1.2 2006/07/30 00:51:05 jjanke Exp $
 * @author red1 <li>FR [ 2214883 ] Remove SQL code and Replace for Query
 * @author Teo Sarca, www.arhipac.ro <li>FR [ 2744682 ] Requisition: improve
 *         error reporting
 */
public class MLeaveApplication extends X_T_LeaveApplication implements
		DocAction {
	/**
	 * 
	 */
	private static final long serialVersionUID = 898606565778668659L;

	/**
	 * Standard Constructor
	 *
	 * @param ctx
	 *            context
	 * @param M_BillChecking_ID
	 *            id
	 */
	public MLeaveApplication(Properties ctx, int M_LeaveApp_ID, String trxName) {
		super(ctx, M_LeaveApp_ID, trxName);
		if (M_LeaveApp_ID == 0) {
			// setDocumentNo (null);
			// setAD_User_ID (0);
			// setM_PriceList_ID (0);
			// setM_Warehouse_ID(0);
			// setDateDoc(new Timestamp(System.currentTimeMillis()));
			// setDateRequired (new Timestamp(System.currentTimeMillis()));
			setDocAction(DocAction.ACTION_Complete); // CO
			setDocStatus(DocAction.STATUS_Drafted); // DR
			// setPriorityRule (PRIORITYRULE_Medium); // 5
			// setTotalLines (Env.ZERO);
			// setIsApproved (false);
			// setPosted (false);
			setProcessed(false);
		}
	} // MBillChecking

	/**
	 * Load Constructor
	 *
	 * @param ctx
	 *            context
	 * @param rs
	 *            result set
	 */
	public MLeaveApplication(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	} // MBillChecking

	/**
	 * String Representation
	 *
	 * @return info
	 */
	public String toString() {
		StringBuffer sb = new StringBuffer("MLeaveApplication[");
		sb.append(get_ID()).append("-").append(getDocumentNo())
				.append(",Status=").append(getDocStatus()).append(",Action=")
				.append(getDocAction()).append("]");
		return sb.toString();
	} // toString

	/**
	 * Get Document Info
	 *
	 * @return document info
	 */
	public String getDocumentInfo() {
		return Msg.getElement(getCtx(), "M_LeaveApp_ID") + " "
				+ getDocumentNo();
	} // getDocumentInfo

	/**
	 * Create PDF
	 *
	 * @return File or null
	 */
	public File createPDF() {
		try {
			File temp = File.createTempFile(get_TableName() + get_ID() + "_",
					".pdf");
			return createPDF(temp);
		} catch (Exception e) {
			log.severe("Could not create PDF - " + e.getMessage());
		}
		return null;
	} // getPDF

	/**
	 * Create PDF file
	 *
	 * @param file
	 *            output file
	 * @return file if success
	 */
	public File createPDF(File file) {
		// ReportEngine re = ReportEngine.get (getCtx(), ReportEngine.INVOICE,
		// getC_Invoice_ID());
		// if (re == null)
		return null;
		// return re.getPDF(file);
	} // createPDF

	/**
	 * Before Save
	 *
	 * @param newRecord
	 *            new
	 * @return true
	 */
	protected boolean beforeSave(boolean newRecord) {
		/*
		 * Boolean resubmit = true; int Invoice_ID=0;
		 * Invoice_ID=this.getC_Invoice_ID(); int
		 * T_Bill_Checking_ID=this.getT_Bill_Checking_ID(); Boolean paymnt =
		 * false; //paymnt = this.isRdy_Paymnt(); Boolean reject = false; reject
		 * = this.isReSubmit(); int c_charge_id = 0; int bill_Checking_id=0;
		 * 
		 * Boolean Cnfrm = false; String sql1 =
		 * "select T_Bill_Checking_id,Confirm from T_Bill_Checking where " +
		 * " T_Bill_Checking_id=" +T_Bill_Checking_ID; System.out.println(sql1);
		 * try { PreparedStatement pstmt = DB.prepareStatement(sql1.toString(),
		 * null); ResultSet rs = pstmt.executeQuery(); while (rs.next()) { Cnfrm
		 * = rs.getBoolean(2); bill_Checking_id=rs.getInt(1); } rs.close();
		 * pstmt.close(); } catch (SQLException e) { log.log(Level.SEVERE,
		 * sql1.toString(), e); }
		 * 
		 * String sql2 = "select c_invoiceline.c_charge_id from t_bill_checking"
		 * +
		 * " join c_invoice on (t_bill_checking.c_invoice_id = c_invoice.c_invoice_id) "
		 * +
		 * " join c_invoiceline on (c_invoiceline.c_invoice_id = c_invoice.c_invoice_id) "
		 * + " where c_invoiceline.c_charge_id > 0 "; System.out.println(sql2);
		 * try { PreparedStatement pstmt = DB.prepareStatement(sql2.toString(),
		 * null); ResultSet rs = pstmt.executeQuery(); while (rs.next()) {
		 * c_charge_id = rs.getInt(1); } rs.close(); pstmt.close(); } catch
		 * (SQLException e) { log.log(Level.SEVERE, sql2.toString(), e); }
		 * 
		 * reject = this.isReSubmit(); String rfq = this.getRFQ(); String PR =
		 * this.getPR(); String PO = this.getP_Order(); String S_challan =
		 * this.getS_Challan(); String S_Vat_Challan = this.getS_Vat_Challan();
		 * String A_deduciton = this.getAdvance_Deduction(); String p_deduction
		 * = this.getPurchase_Deduction(); String tax_deduction =
		 * this.getTax_Deduction(); String A_R_Q = this.getAccuracy_RQA();
		 * String C_Quan = this.getQty(); String MR = this.getM_Receipt();
		 * String e_Vat_deduction = this.getVat_Deduction(); String
		 * e_tax_deduction = this.getTax_Deduction(); String c_cost_center =
		 * this.getCost_Center(); //String c_amnt = this.getInvoiceAmt(); String
		 * c_service = this.getService_Charger(); //Boolean Cnfrm =
		 * this.isConfirm();
		 * 
		 * if (Cnfrm == true && rfq == null){ log.saveError("Error",
		 * "RFQ Field is mendatory"); return false; } else if (Cnfrm == true &&
		 * PR == null){ log.saveError("Error", "PR Field is mendatory"); return
		 * false; } else if (Cnfrm == true && PO == null){
		 * log.saveError("Error", "PO Field is mendatory"); return false; } else
		 * if (Cnfrm == true && S_challan == null){ log.saveError("Error",
		 * "Supplier Challan Field is mendatory"); return false; } else if
		 * (Cnfrm == true && S_Vat_Challan == null){ log.saveError("Error",
		 * "Supplier Vat Challan Field is mendatory"); return false; } else if
		 * (Cnfrm == true && A_deduciton == null){ log.saveError("Error",
		 * "Avance Deduction Field is mendatory"); return false; } else if
		 * (Cnfrm == true && p_deduction == null){ log.saveError("Error",
		 * "Purchase Deduction Field is mendatory"); return false; } else if
		 * (Cnfrm == true && A_R_Q == null){ log.saveError("Error",
		 * "Accuracy amount,rate,quantity Field is mendatory"); return false; }
		 * else if (Cnfrm == true && tax_deduction == null){
		 * log.saveError("Error", "Tax Deduction Field is mendatory"); return
		 * false; } else if (Cnfrm == true && C_Quan == null){
		 * log.saveError("Error", "Check Quantity Field is mendatory"); return
		 * false; } else if (Cnfrm == true && MR == null){
		 * log.saveError("Error", "Check Material Receipt Feild is mendatory");
		 * return false; } else if (Cnfrm == true && e_Vat_deduction == null){
		 * log.saveError("Error", "Expected Vat Deduction Field is mendatory");
		 * return false; } else if (Cnfrm == true && e_tax_deduction == null){
		 * log.saveError("Error", "Erp Tax Deduction Field is mendatory");
		 * return false; } else if (Cnfrm == true && c_cost_center == null){
		 * log.saveError("Error", "Erp Cost Center Field is mendatory"); return
		 * false; } else if (Cnfrm == true && c_amnt == null){
		 * log.saveError("Error", "Check Amount Field is mendatory"); return
		 * false; } else if (Cnfrm == true && c_charge_id!=0){
		 * log.saveError("Error", "Check Service Field is mendatory"); return
		 * false; }
		 * 
		 * 
		 * String sql =
		 * "select c_invoice_id,resubmit from T_Bill_Checking where " +
		 * " c_invoice_id=" +Invoice_ID+
		 * " AND t_bill_checking_id !="+T_Bill_Checking_ID;
		 * System.out.println(sql); try { PreparedStatement pstmt =
		 * DB.prepareStatement(sql.toString(), null); ResultSet rs =
		 * pstmt.executeQuery(); while (rs.next()) { resubmit=rs.getBoolean(2);
		 * Invoice_ID=rs.getInt(1); }
		 * 
		 * rs.close(); pstmt.close(); } catch (SQLException e) {
		 * log.log(Level.SEVERE, sql.toString(), e); } if(reject == true &&
		 * paymnt == true){ log.saveError("Error",
		 * "Sorry,You can only choose one.Either Ready For Payment or Reject");
		 * return false; } if(bill_Checking_id == 0 && resubmit == false) {
		 * log.saveError("Error",
		 * " Bill already submitted. You can not create more than one bill submission entry for same invoice."
		 * ); return false;
		 * 
		 * }
		 */
		//===ayesha
		PreparedStatement pstmt=null;
		ResultSet rs1=null;
		Integer HR_Period_ID = 0;
		Timestamp startdate = null;
		Timestamp enddate = null;
		Timestamp startDate = getLeaving_From();
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT hr_period_id,startdate,enddate from hr_period where cast('"+startDate+"' as date) between cast(startdate as date) and cast(enddate as date)");
		System.out.println(sql);
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs1 = pstmt.executeQuery();
			if(rs1.next())
			{
				HR_Period_ID = rs1.getInt(1);
				startdate = rs1.getTimestamp(2);
				enddate = rs1.getTimestamp(3);
			}
			rs1.close();
			pstmt.close();
			
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		if(HR_Period_ID > 0)
		{
			
		}else
		{
			m_processMsg="No Payroll Period Is Defined";
			return false;
			
		}
		//end
		
		//=================leave day checking
		BigDecimal leaveDay = new BigDecimal(""+getT_Leave_Day());
		if(leaveDay.compareTo(Env.ZERO) != 1 ) {
			m_processMsg="leaveDay is negative or Zero";
			return false;
		}
		
		//================= processed date checking
		Timestamp leaveDate = getLeaving_From();
		String sql1 = "select * from hr_attendance where hr_period_id in "
				+ "(select hr_period_id from hr_period "
				+ "where ad_client_id = '"
				+ getAD_Client_ID()
				+ "' and '"
				+ leaveDate
				+ "' between startdate and enddate "
				+ " and (periodno between 1 and 12) "
				+ ")"
				+ " and processed='Y' and hr_employee_id='"
				+ getHR_Employee_ID() + "' ";
		System.out.println("sql ::: " + sql1);
		try {
			pstmt = DB.prepareStatement(sql1,
					get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				m_processMsg="Salary Processed!!! Can not apply for previous month.";
				return false;
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql1.toString(), e);
		}

		//=====================
		
		
		return true;
	} // beforeSave

	@Override
	protected boolean beforeDelete() {

		return true;
	}

	/**************************************************************************
	 * Process document
	 *
	 * @param processAction
	 *            document action
	 * @return true if performed
	 */
	public boolean processIt(String processAction) {
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine(this, getDocStatus());
		return engine.processIt(processAction, getDocAction());
	} // process

	/** Process Message */
	private String m_processMsg = null;
	/** Just Prepared Flag */
	private boolean m_justPrepared = false;

	/**
	 * Unlock Document.
	 * 
	 * @return true if success
	 */
	public boolean unlockIt() {
		log.info("unlockIt - " + toString());
		setProcessing(false);
		return true;
	} // unlockIt

	/**
	 * Invalidate Document
	 * 
	 * @return true if success
	 */
	public boolean invalidateIt() {
		log.info("invalidateIt - " + toString());
		return true;
	} // invalidateIt

	/**
	 * Prepare Document
	 * 
	 * @return new status (In Progress or Invalid)
	 */
	public String prepareIt() {
		log.info(toString());
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		// Invalid
		if (getAD_User_ID() == 0) {
			// return DocAction.STATUS_Invalid;
		}

		// Std Period open?
		/*
		 * Timestamp DateTrx = (Timestamp) Env.getContextAsDate(Env.getCtx(),
		 * "#Date"); MPeriod.testPeriodOpen(getCtx(), DateTrx,
		 * MDocType.DOCBASETYPE_ARCreditMemo, getAD_Org_ID());
		 * 
		 * m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
		 * ModelValidator.TIMING_AFTER_PREPARE); if (m_processMsg != null)
		 * return DocAction.STATUS_Invalid;
		 */

		m_justPrepared = true;
		return DocAction.STATUS_InProgress;
	} // prepareIt

	/**
	 * Approve Document
	 * 
	 * @return true if success
	 */
	public boolean approveIt() {
		log.info("approveIt - " + toString());
		// setIsApproved(true);
		return true;
	} // approveIt

	/**
	 * Reject Approval
	 * 
	 * @return true if success
	 */
	public boolean rejectIt() {
		log.info("rejectIt - " + toString());
		// setIsApproved(false);
		return true;
	} // rejectIt

	/**
	 * Complete Document
	 * 
	 * @return new status (Complete, In Progress, Invalid, Waiting ..)
	 */
	public String completeIt() {
		// Re-Check
		if (!m_justPrepared) {
			String status = prepareIt();
			if (!DocAction.STATUS_InProgress.equals(status))
				return status;
		}

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		// Implicit Approval
		// if (!isApproved())
		// approveIt();
		log.info(toString());

		// User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null) {
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}

		/*
		 * try{ if(getvat_Charge_ID() > 0 &&
		 * getDeductedVatamnt().compareTo(Env.ZERO) == 1){ Boolean
		 * vatInvCreated=CreateInvoice(getvat_Charge_ID(),
		 * getDeductedVatamnt(),"VAT"); if(!vatInvCreated){ m_processMsg =
		 * valid; return DocAction.STATUS_Invalid; } } if(gettax_Charge_ID() > 0
		 * && getDeductedTaxAmount().compareTo(Env.ZERO) == 1){ Boolean
		 * taxInvCreated=CreateInvoice(gettax_Charge_ID(),
		 * getDeductedTaxAmount(),"TAX"); if(!taxInvCreated){ m_processMsg =
		 * valid; return DocAction.STATUS_Invalid; } } if(getother_Charge_ID() >
		 * 0 && getPurchase_Amt().compareTo(Env.ZERO) == 1){ Boolean
		 * otherInvCreated=CreateInvoice(getother_Charge_ID(),
		 * getPurchase_Amt(),"Other"); if(!otherInvCreated){ m_processMsg =
		 * valid; return DocAction.STATUS_Invalid; } } } catch(Exception e){
		 * log.log(Level.SEVERE,"", e); }
		 */
		// Set the definite document number after completed (if needed)
		setDefiniteDocumentNo();

		//
		setProcessed(true);
		// setDocStatus(STATUS_Completed);
		setDocAction(ACTION_Close);

		try {
			
			X_T_LeaveApplication lv = new X_T_LeaveApplication(Env.getCtx(),
					get_ID(), get_TrxName());
			BigDecimal leaveDays = new BigDecimal(lv.getT_Leave_Day()
					.toString());
			
			//================by ayesha
			BigDecimal fromhalfday = Env.ZERO;
			BigDecimal tohalfday = Env.ZERO;
			if( lv.getFromdate_halfDay().compareTo(Env.ZERO) == 1 )
				fromhalfday=(BigDecimal) lv.getFromdate_halfDay() ;
			if( lv.getTodate_halfDay().compareTo(Env.ZERO) == 1)
				tohalfday = (BigDecimal) lv.getTodate_halfDay();
			if( fromhalfday.compareTo(Env.ZERO) == 1 && tohalfday.compareTo(Env.ZERO) == 1) {
				if(fromhalfday.compareTo(Env.ONE) == 0 && tohalfday.compareTo(Env.ONE) == 0 ) {
					m_processMsg = "Invalid Combination of half day.";
					return DocAction.STATUS_Invalid;
				}
				if(fromhalfday.compareTo(Env.ONE) == 0 && tohalfday.compareTo(Env.ONE) ==1 ) {
					m_processMsg = "Invalid Combination of half day.";
					return DocAction.STATUS_Invalid;
				}
				if(fromhalfday.compareTo(Env.ONE) == 1 && tohalfday.compareTo(Env.ONE) ==1 ) {
					m_processMsg = "Invalid Combination of half day.";
					return DocAction.STATUS_Invalid;
				}
			}	
			//end
			
			BigDecimal halfAmt = new BigDecimal(.5);
			if( fromhalfday.compareTo(Env.ONE) == 1   &&  tohalfday.compareTo(Env.ZERO) == 1    ) {
				
				//=============from half day
				Timestamp startDate = (Timestamp)(lv.getLeaving_From());
				X_HR_History history = new X_HR_History(Env.getCtx(), 0,
						get_TrxName());
				int a = get_ID();
				
				leaveDays= halfAmt;
				
				history.setAD_Org_ID(getAD_Org_ID());
				history.setHR_Employee_ID(getHR_Employee_ID());
				history.setServiceDate(startDate);
				history.setLeaveTaken(leaveDays);// (durationValue);
				int leaveType = Integer.parseInt(getLeave_Type().toString());
				String leave_Type = null;
				if (leaveType == 2) {
					leave_Type = "MLV";
				} else if (leaveType == 3) {
					leave_Type = "CLV";
				} else if (leaveType == 4) {
					leave_Type = "OLP";
				} else if (leaveType == 5) {
					leave_Type = "OLU";
				} else if (leaveType == 6) {
					leave_Type = "MAL";
				} else if (leaveType == 1) {
					leave_Type = "ALV";
				} 
				else if (leaveType == 10) {
					leave_Type = "RLV";
				}
				//--replacement save as other leave paid
				if(leave_Type.equals("RLV")) {
					leave_Type = "OLP";
				}
				//==========end
				history.setLeaveType(leave_Type);
				history.setValue(getValue());
				history.setType("V");
				history.setProcessed(false);
				history.setProcessing(false);
				history.setDescription(fromhalfday+"");
				
				boolean rst = history.save();

				if (rst) {
					int recordId = history.get_ID();
					HRHistoryProcessing processing = new HRHistoryProcessing();
					//processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
					String msg = processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
					if(msg != null && msg.contains("Error")) {
						m_processMsg = "history not saved";
						return DocAction.STATUS_Invalid;
					}
					//================@02may2023
					else {
						
						java.sql.Timestamp minentry = history.getServiceDate();
						Date Sdate1 = null;
						
						BigDecimal i = history.getLeaveTaken(); 						
						long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
						long i2 = i1 -1;
						Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
						X_HR_Employee emp = new X_HR_Employee(Env.getCtx(),history.getHR_Employee_ID(), get_TrxName());
						int hr_hoswsummery_ID=0;
						
						String sql = "select minentry,maxentry,hr_hoswsummery_ID"
								+ " from hr_hoswsummery where minentry = '"+minentry+"' "
										+ " and maxentry ='"+Sdate1+"' "
								+ " and work_no='"+emp.getValue()+"' "
										+ " ";

						PreparedStatement pstmt = null;
				        ResultSet rs = null;
				        try {
				            pstmt = DB.prepareStatement (sql, get_TrxName());
				            rs = pstmt.executeQuery();
				            while (rs.next()) {
				            	hr_hoswsummery_ID = rs.getInt(3);
				            }
				        } // try
				        catch (SQLException ex)
				        {
				            throw new DBException(ex);
				        }
				        finally {
				            DB.close(rs, pstmt);
				            rs = null; pstmt = null;
				        } 
				        
				        if(hr_hoswsummery_ID <= 0) {
				        	m_processMsg = "hr_hoswsummery not saved";
							return DocAction.STATUS_Invalid;
				        }
					}

				}else {
					m_processMsg = "history not saved";
					return DocAction.STATUS_Invalid;
				}
				//end
				
				//================middle leave
				startDate = (Timestamp)(lv.getLeaving_From());
				Timestamp lstartDate = new Timestamp(startDate.getTime() + (1*60*60*24*1000 ));								
				Timestamp endDate = (Timestamp)(lv.getLeaving_To());
				Timestamp lenddate = new Timestamp(endDate.getTime() - (1*60*60*24*1000 ));
				
				
				Calendar calendarFrom = Calendar.getInstance();
				Calendar calendarTo = Calendar.getInstance();
				calendarFrom.setTimeInMillis(lstartDate.getTime());
				calendarTo.setTimeInMillis(lenddate.getTime());

				long dayFrom = calendarFrom.getTimeInMillis();
				long dayTo = calendarTo.getTimeInMillis();

				long timeInMil = dayTo - dayFrom;
				
				//long timeInMil = lenddate.getTime() - lstartDate.getTime();
				long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
						TimeUnit.MILLISECONDS));
				BigDecimal leaveDay = BigDecimal.valueOf(totalDayInMil);
				leaveDay=leaveDay.add(Env.ONE); //@01Oct2023@
				
				
				if(lstartDate.equals(lenddate)) {
					//leaveDay =Env.ONE;
				}
				
				if(leaveDay.compareTo(Env.ZERO) >= 0 ) {
					
					history = new X_HR_History(Env.getCtx(), 0,
							get_TrxName());
					a = get_ID();
					
					leaveDays= leaveDay;
					
					history.setAD_Org_ID(getAD_Org_ID());
					history.setHR_Employee_ID(getHR_Employee_ID());
					history.setServiceDate(lstartDate);
					history.setLeaveTaken(leaveDays);// (durationValue);
					leaveType = Integer.parseInt(getLeave_Type().toString());
					leave_Type = null;
					if (leaveType == 2) {
						leave_Type = "MLV";
					} else if (leaveType == 3) {
						leave_Type = "CLV";
					} else if (leaveType == 4) {
						leave_Type = "OLP";
					} else if (leaveType == 5) {
						leave_Type = "OLU";
					} else if (leaveType == 6) {
						leave_Type = "MAL";
					} else if (leaveType == 1) {
						leave_Type = "ALV";
					} 
					else if (leaveType == 10) {
						leave_Type = "RLV";
					}
					//--replacement save as other leave paid
					if(leave_Type.equals("RLV")) {
						leave_Type = "OLP";
					}
					//==========end
					history.setLeaveType(leave_Type);
					history.setValue(getValue());
					history.setType("V");
					history.setProcessed(false);
					history.setProcessing(false);
					history.setDescription(getPurpose());
					
					rst = history.save();

					if (rst) {
						int recordId = history.get_ID();
						HRHistoryProcessing processing = new HRHistoryProcessing();
						//processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
						String msg = processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
						if(msg != null && msg.contains("Error")) {
							m_processMsg = "history not saved";
							return DocAction.STATUS_Invalid;
						}
						//================@02may2023
						else {
							
							java.sql.Timestamp minentry = history.getServiceDate();
							Date Sdate1 = null;
							
							BigDecimal i = history.getLeaveTaken(); 						
							long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
							long i2 = i1 -1;
							Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
							X_HR_Employee emp = new X_HR_Employee(Env.getCtx(),history.getHR_Employee_ID(), get_TrxName());
							int hr_hoswsummery_ID=0;
							
							String sql = "select minentry,maxentry,hr_hoswsummery_ID"
									+ " from hr_hoswsummery where minentry = '"+minentry+"' "
											+ " and maxentry ='"+Sdate1+"' "
									+ " and work_no='"+emp.getValue()+"' "
											+ " ";

							PreparedStatement pstmt = null;
					        ResultSet rs = null;
					        try {
					            pstmt = DB.prepareStatement (sql, get_TrxName());
					            rs = pstmt.executeQuery();
					            while (rs.next()) {
					            	hr_hoswsummery_ID = rs.getInt(3);
					            }
					        } // try
					        catch (SQLException ex)
					        {
					            throw new DBException(ex);
					        }
					        finally {
					            DB.close(rs, pstmt);
					            rs = null; pstmt = null;
					        } 
					        
					        if(hr_hoswsummery_ID <= 0) {
					        	m_processMsg = "hr_hoswsummery not saved";
								return DocAction.STATUS_Invalid;
					        }
						}

					}else {
						m_processMsg = "history not saved";
						return DocAction.STATUS_Invalid;
					}
				}
				
				//==============to half day
				startDate = (Timestamp)(lv.getLeaving_To());

				history = new X_HR_History(Env.getCtx(), 0,
						get_TrxName());
				a = get_ID();
				
				leaveDays= halfAmt;
				
				history.setAD_Org_ID(getAD_Org_ID());
				history.setHR_Employee_ID(getHR_Employee_ID());
				history.setServiceDate(startDate);
				history.setLeaveTaken(leaveDays);// (durationValue);
				leaveType = Integer.parseInt(getLeave_Type().toString());
				leave_Type = null;
				if (leaveType == 2) {
					leave_Type = "MLV";
				} else if (leaveType == 3) {
					leave_Type = "CLV";
				} else if (leaveType == 4) {
					leave_Type = "OLP";
				} else if (leaveType == 5) {
					leave_Type = "OLU";
				} else if (leaveType == 6) {
					leave_Type = "MAL";
				} else if (leaveType == 1) {
					leave_Type = "ALV";
				} 
				else if (leaveType == 10) {
					leave_Type = "RLV";
				}
				//--replacement save as other leave paid
				if(leave_Type.equals("RLV")) {
					leave_Type = "OLP";
				}
				//==========end
				history.setLeaveType(leave_Type);
				history.setValue(getValue());
				history.setType("V");
				history.setProcessed(false);
				history.setProcessing(false);
				history.setDescription(tohalfday+"");
				
				rst = history.save();

				if (rst) {
					int recordId = history.get_ID();
					HRHistoryProcessing processing = new HRHistoryProcessing();
					//processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
					String msg = processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
					if(msg != null && msg.contains("Error")) {
						m_processMsg = "history not saved";
						return DocAction.STATUS_Invalid;
					}
					
					//================@02may2023
					else {
						
						java.sql.Timestamp minentry = history.getServiceDate();
						Date Sdate1 = null;
						
						BigDecimal i = history.getLeaveTaken(); 						
						long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
						long i2 = i1 -1;
						Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
						X_HR_Employee emp = new X_HR_Employee(Env.getCtx(),history.getHR_Employee_ID(), get_TrxName());
						int hr_hoswsummery_ID=0;
						
						String sql = "select minentry,maxentry,hr_hoswsummery_ID"
								+ " from hr_hoswsummery where minentry = '"+minentry+"' "
										+ " and maxentry ='"+Sdate1+"' "
								+ " and work_no='"+emp.getValue()+"' "
										+ " ";

						PreparedStatement pstmt = null;
				        ResultSet rs = null;
				        try {
				            pstmt = DB.prepareStatement (sql, get_TrxName());
				            rs = pstmt.executeQuery();
				            while (rs.next()) {
				            	hr_hoswsummery_ID = rs.getInt(3);
				            }
				        } // try
				        catch (SQLException ex)
				        {
				            throw new DBException(ex);
				        }
				        finally {
				            DB.close(rs, pstmt);
				            rs = null; pstmt = null;
				        } 
				        
				        if(hr_hoswsummery_ID <= 0) {
				        	m_processMsg = "hr_hoswsummery not saved";
							return DocAction.STATUS_Invalid;
				        }
					}

				}else {
					m_processMsg = "history not saved";
					return DocAction.STATUS_Invalid;
				}
				//end								
			}
			else if(fromhalfday.compareTo(Env.ZERO) == 1)
			{
				//if(fromhalfday.compareTo(new BigDecimal(0.5)) == 0) {
					
					Timestamp startDate = (Timestamp)(lv.getLeaving_From());
					X_HR_History history = new X_HR_History(Env.getCtx(), 0,
							get_TrxName());
					int a = get_ID();
					
					leaveDays= halfAmt;
					
					history.setAD_Org_ID(getAD_Org_ID());
					history.setHR_Employee_ID(getHR_Employee_ID());
					history.setServiceDate(startDate);
					history.setLeaveTaken(leaveDays);// (durationValue);
					int leaveType = Integer.parseInt(getLeave_Type().toString());
					String leave_Type = null;
					if (leaveType == 2) {
						leave_Type = "MLV";
					} else if (leaveType == 3) {
						leave_Type = "CLV";
					} else if (leaveType == 4) {
						leave_Type = "OLP";
					} else if (leaveType == 5) {
						leave_Type = "OLU";
					} else if (leaveType == 6) {
						leave_Type = "MAL";
					} else if (leaveType == 1) {
						leave_Type = "ALV";
					} 
					else if (leaveType == 10) {
						leave_Type = "RLV";
					}
					//--replacement save as other leave paid
					if(leave_Type.equals("RLV")) {
						leave_Type = "OLP";
					}
					//==========end
					history.setLeaveType(leave_Type);
					history.setValue(getValue());
					history.setType("V");
					history.setProcessed(false);
					history.setProcessing(false);
					history.setDescription(fromhalfday+"");
					
					boolean rst = history.save();

					if (rst) {
						int recordId = history.get_ID();
						HRHistoryProcessing processing = new HRHistoryProcessing();
						//processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
						String msg = processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
						if(msg != null && msg.contains("Error")) {
							m_processMsg = "history not saved";
							return DocAction.STATUS_Invalid;
						}
						//================@02may2023
						else {
							
							java.sql.Timestamp minentry = history.getServiceDate();
							Date Sdate1 = null;
							
							BigDecimal i = history.getLeaveTaken(); 						
							long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
							long i2 = i1 -1;
							Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
							X_HR_Employee emp = new X_HR_Employee(Env.getCtx(),history.getHR_Employee_ID(), get_TrxName());
							int hr_hoswsummery_ID=0;
							
							String sql = "select minentry,maxentry,hr_hoswsummery_ID"
									+ " from hr_hoswsummery where minentry = '"+minentry+"' "
											+ " and maxentry ='"+Sdate1+"' "
									+ " and work_no='"+emp.getValue()+"' "
											+ " ";

							PreparedStatement pstmt = null;
					        ResultSet rs = null;
					        try {
					            pstmt = DB.prepareStatement (sql, get_TrxName());
					            rs = pstmt.executeQuery();
					            while (rs.next()) {
					            	hr_hoswsummery_ID = rs.getInt(3);
					            }
					        } // try
					        catch (SQLException ex)
					        {
					            throw new DBException(ex);
					        }
					        finally {
					            DB.close(rs, pstmt);
					            rs = null; pstmt = null;
					        } 
					        
					        if(hr_hoswsummery_ID <= 0) {
					        	m_processMsg = "hr_hoswsummery not saved";
								return DocAction.STATUS_Invalid;
					        }
						}

					}else {
						m_processMsg = "history not saved";
						return DocAction.STATUS_Invalid;
					}
					
					//==rest part
					startDate = (Timestamp)(lv.getLeaving_From());
					Timestamp lstartDate = new Timestamp(startDate.getTime() + (1*60*60*24*1000 ));								
					Timestamp endDate = (Timestamp)(lv.getLeaving_To());
					
					
					Calendar calendarFrom = Calendar.getInstance();
					Calendar calendarTo = Calendar.getInstance();
					calendarFrom.setTimeInMillis(lstartDate.getTime());
					calendarTo.setTimeInMillis(endDate.getTime());

					long dayFrom = calendarFrom.getTimeInMillis();
					long dayTo = calendarTo.getTimeInMillis();

					long timeInMil = dayTo - dayFrom;
					
					//long timeInMil = endDate.getTime() - lstartDate.getTime();
					long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
							TimeUnit.MILLISECONDS));
					BigDecimal leaveDay = BigDecimal.valueOf(totalDayInMil);
					leaveDay=leaveDay.add(Env.ONE); //@01Oct2023@
					
					if(lstartDate.equals(endDate)) {
						//leaveDay =Env.ONE;
					}
					
					if(leaveDay.compareTo(Env.ZERO) == 1) {
						
						history = new X_HR_History(Env.getCtx(), 0,
								get_TrxName());
						a = get_ID();
						
						leaveDays= leaveDay;
						
						history.setAD_Org_ID(getAD_Org_ID());
						history.setHR_Employee_ID(getHR_Employee_ID());
						history.setServiceDate(lstartDate);
						history.setLeaveTaken(leaveDays);// (durationValue);
						leaveType = Integer.parseInt(getLeave_Type().toString());
						leave_Type = null;
						if (leaveType == 2) {
							leave_Type = "MLV";
						} else if (leaveType == 3) {
							leave_Type = "CLV";
						} else if (leaveType == 4) {
							leave_Type = "OLP";
						} else if (leaveType == 5) {
							leave_Type = "OLU";
						} else if (leaveType == 6) {
							leave_Type = "MAL";
						} else if (leaveType == 1) {
							leave_Type = "ALV";
						} 
						else if (leaveType == 10) {
							leave_Type = "RLV";
						}
						//--replacement save as other leave paid
						if(leave_Type.equals("RLV")) {
							leave_Type = "OLP";
						}
						//==========end
						history.setLeaveType(leave_Type);
						history.setValue(getValue());
						history.setType("V");
						history.setProcessed(false);
						history.setProcessing(false);
						history.setDescription(getPurpose());
						
						rst = history.save();

						if (rst) {
							int recordId = history.get_ID();
							HRHistoryProcessing processing = new HRHistoryProcessing();
							//processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
							String msg = processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
							if(msg != null && msg.contains("Error")) {
								m_processMsg = "history not saved";
								return DocAction.STATUS_Invalid;
							}
							
							//================@02may2023
							else {
								
								java.sql.Timestamp minentry = history.getServiceDate();
								Date Sdate1 = null;
								
								BigDecimal i = history.getLeaveTaken(); 						
								long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
								long i2 = i1 -1;
								Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
								X_HR_Employee emp = new X_HR_Employee(Env.getCtx(),history.getHR_Employee_ID(), get_TrxName());
								int hr_hoswsummery_ID=0;
								
								String sql = "select minentry,maxentry,hr_hoswsummery_ID"
										+ " from hr_hoswsummery where minentry = '"+minentry+"' "
												+ " and maxentry ='"+Sdate1+"' "
										+ " and work_no='"+emp.getValue()+"' "
												+ " ";

								PreparedStatement pstmt = null;
						        ResultSet rs = null;
						        try {
						            pstmt = DB.prepareStatement (sql, get_TrxName());
						            rs = pstmt.executeQuery();
						            while (rs.next()) {
						            	hr_hoswsummery_ID = rs.getInt(3);
						            }
						        } // try
						        catch (SQLException ex)
						        {
						            throw new DBException(ex);
						        }
						        finally {
						            DB.close(rs, pstmt);
						            rs = null; pstmt = null;
						        } 
						        
						        if(hr_hoswsummery_ID <= 0) {
						        	m_processMsg = "hr_hoswsummery not saved";
									return DocAction.STATUS_Invalid;
						        }
							}

						}else {
							m_processMsg = "history not saved";
							return DocAction.STATUS_Invalid;
						}
					}					
				
			}else  if(tohalfday.compareTo(Env.ZERO) == 1){
				//if(tohalfday.compareTo(new BigDecimal(0.5)) == 0) {
				
				//rest part 
				Timestamp startDate = (Timestamp)(lv.getLeaving_From());
				Timestamp endDate = (Timestamp)(lv.getLeaving_To());
				Timestamp lenddate = new Timestamp(endDate.getTime() - (1*60*60*24*1000 ));

				Calendar calendarFrom = Calendar.getInstance();
				Calendar calendarTo = Calendar.getInstance();
				calendarFrom.setTimeInMillis(startDate.getTime());
				calendarTo.setTimeInMillis(lenddate.getTime());

				long dayFrom = calendarFrom.getTimeInMillis();
				long dayTo = calendarTo.getTimeInMillis();

				long timeInMil = dayTo - dayFrom;
				
				//long timeInMil = lenddate.getTime() - startDate.getTime();
				long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
						TimeUnit.MILLISECONDS));
				BigDecimal leaveDay = BigDecimal.valueOf(totalDayInMil);
				leaveDay=leaveDay.add(Env.ONE); //@01Oct2023@
				
				if(startDate.equals(lenddate)) {
					//leaveDay =Env.ONE;
				}
				
				if(leaveDay.compareTo(Env.ZERO) == 1) {
					
					X_HR_History history = new X_HR_History(Env.getCtx(), 0,
							get_TrxName());
					int a = get_ID();
					
					leaveDays= leaveDay;
					
					history.setAD_Org_ID(getAD_Org_ID());
					history.setHR_Employee_ID(getHR_Employee_ID());
					history.setServiceDate(startDate);
					history.setLeaveTaken(leaveDays);// (durationValue);
					int leaveType = Integer.parseInt(getLeave_Type().toString());
					String leave_Type = null;
					if (leaveType == 2) {
						leave_Type = "MLV";
					} else if (leaveType == 3) {
						leave_Type = "CLV";
					} else if (leaveType == 4) {
						leave_Type = "OLP";
					} else if (leaveType == 5) {
						leave_Type = "OLU";
					} else if (leaveType == 6) {
						leave_Type = "MAL";
					} else if (leaveType == 1) {
						leave_Type = "ALV";
					} 
					else if (leaveType == 10) {
						leave_Type = "RLV";
					}
					//--replacement save as other leave paid
					if(leave_Type.equals("RLV")) {
						leave_Type = "OLP";
					}
					//==========end
					history.setLeaveType(leave_Type);
					history.setValue(getValue());
					history.setType("V");
					history.setProcessed(false);
					history.setProcessing(false);
					history.setDescription(getPurpose());
					
					boolean rst = history.save();

					if (rst) {
						int recordId = history.get_ID();
						HRHistoryProcessing processing = new HRHistoryProcessing();
						//processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
						String msg = processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
						if(msg != null && msg.contains("Error")) {
							m_processMsg = "history not saved";
							return DocAction.STATUS_Invalid;
						}
						//================@02may2023
						else {
							
							java.sql.Timestamp minentry = history.getServiceDate();
							Date Sdate1 = null;
							
							BigDecimal i = history.getLeaveTaken(); 						
							long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
							long i2 = i1 -1;
							Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
							X_HR_Employee emp = new X_HR_Employee(Env.getCtx(),history.getHR_Employee_ID(), get_TrxName());
							int hr_hoswsummery_ID=0;
							
							String sql = "select minentry,maxentry,hr_hoswsummery_ID"
									+ " from hr_hoswsummery where minentry = '"+minentry+"' "
											+ " and maxentry ='"+Sdate1+"' "
									+ " and work_no='"+emp.getValue()+"' "
											+ " ";

							PreparedStatement pstmt = null;
					        ResultSet rs = null;
					        try {
					            pstmt = DB.prepareStatement (sql, get_TrxName());
					            rs = pstmt.executeQuery();
					            while (rs.next()) {
					            	hr_hoswsummery_ID = rs.getInt(3);
					            }
					        } // try
					        catch (SQLException ex)
					        {
					            throw new DBException(ex);
					        }
					        finally {
					            DB.close(rs, pstmt);
					            rs = null; pstmt = null;
					        } 
					        
					        if(hr_hoswsummery_ID <= 0) {
					        	m_processMsg = "hr_hoswsummery not saved";
								return DocAction.STATUS_Invalid;
					        }
						}

					}else {
						m_processMsg = "history not saved";
						return DocAction.STATUS_Invalid;
					}
				}		
				
				//=============== last half 
				startDate = (Timestamp)(lv.getLeaving_To());

				X_HR_History history = new X_HR_History(Env.getCtx(), 0,
						get_TrxName());
				int a = get_ID();
				
				leaveDays= halfAmt;
				
				history.setAD_Org_ID(getAD_Org_ID());
				history.setHR_Employee_ID(getHR_Employee_ID());
				history.setServiceDate(startDate);
				history.setLeaveTaken(leaveDays);// (durationValue);
				int leaveType = Integer.parseInt(getLeave_Type().toString());
				String leave_Type = null;
				if (leaveType == 2) {
					leave_Type = "MLV";
				} else if (leaveType == 3) {
					leave_Type = "CLV";
				} else if (leaveType == 4) {
					leave_Type = "OLP";
				} else if (leaveType == 5) {
					leave_Type = "OLU";
				} else if (leaveType == 6) {
					leave_Type = "MAL";
				} else if (leaveType == 1) {
					leave_Type = "ALV";
				} 
				else if (leaveType == 10) {
					leave_Type = "RLV";
				}
				//--replacement save as other leave paid
				if(leave_Type.equals("RLV")) {
					leave_Type = "OLP";
				}
				//==========end
				history.setLeaveType(leave_Type);
				history.setValue(getValue());
				history.setType("V");
				history.setProcessed(false);
				history.setProcessing(false);
				history.setDescription(tohalfday+"");
				
				boolean rst = history.save();

				if (rst) {
					int recordId = history.get_ID();
					HRHistoryProcessing processing = new HRHistoryProcessing();
					//processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
					String msg = processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
					if(msg != null && msg.contains("Error")) {
						m_processMsg = "history not saved";
						return DocAction.STATUS_Invalid;
					}
					//================@02may2023
					else {
						
						java.sql.Timestamp minentry = history.getServiceDate();
						Date Sdate1 = null;
						
						BigDecimal i = history.getLeaveTaken(); 						
						long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
						long i2 = i1 -1;
						Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
						X_HR_Employee emp = new X_HR_Employee(Env.getCtx(),history.getHR_Employee_ID(), get_TrxName());
						int hr_hoswsummery_ID=0;
						
						String sql = "select minentry,maxentry,hr_hoswsummery_ID"
								+ " from hr_hoswsummery where minentry = '"+minentry+"' "
										+ " and maxentry ='"+Sdate1+"' "
								+ " and work_no='"+emp.getValue()+"' "
										+ " ";

						PreparedStatement pstmt = null;
				        ResultSet rs = null;
				        try {
				            pstmt = DB.prepareStatement (sql, get_TrxName());
				            rs = pstmt.executeQuery();
				            while (rs.next()) {
				            	hr_hoswsummery_ID = rs.getInt(3);
				            }
				        } // try
				        catch (SQLException ex)
				        {
				            throw new DBException(ex);
				        }
				        finally {
				            DB.close(rs, pstmt);
				            rs = null; pstmt = null;
				        } 
				        
				        if(hr_hoswsummery_ID <= 0) {
				        	m_processMsg = "hr_hoswsummery not saved";
							return DocAction.STATUS_Invalid;
				        }
					}

				}else {
					m_processMsg = "history not saved";
					return DocAction.STATUS_Invalid;
				}
				
			}else {
				
				X_HR_History history = new X_HR_History(Env.getCtx(), 0,
						get_TrxName());
				int a = get_ID();
				
				history.setAD_Org_ID(getAD_Org_ID());
				history.setHR_Employee_ID(getHR_Employee_ID());
				history.setServiceDate(lv.getLeaving_From());
				/*BigDecimal leaveDays = new BigDecimal(lv.getT_Leave_Day()
						.toString());*/
				history.setLeaveTaken(leaveDays);// (durationValue);
				int leaveType = Integer.parseInt(getLeave_Type().toString());
				String leave_Type = null;
				if (leaveType == 2) {
					leave_Type = "MLV";
				} else if (leaveType == 3) {
					leave_Type = "CLV";
				} else if (leaveType == 4) {
					leave_Type = "OLP";
				} else if (leaveType == 5) {
					leave_Type = "OLU";
				} else if (leaveType == 6) {
					leave_Type = "MAL";
				} else if (leaveType == 1) {
					leave_Type = "ALV";
				} 
				/*else if (leaveType == 7) {
					leave_Type = "CLL";
				} else if (leaveType == 8) {
					leave_Type = "ULL";
				} */
				else if (leaveType == 10) {
					leave_Type = "RLV";
				}
				//--replacement save as other leave paid
				if(leave_Type.equals("RLV")) {
					leave_Type = "OLP";
				}
				//==========end
				history.setLeaveType(leave_Type);
				history.setValue(getValue());
				history.setType("V");
				history.setProcessed(false);
				history.setProcessing(false);
				history.setDescription(getPurpose());
				
							
				boolean rst = history.save();

				if (rst) {
					// history.setHR_History_ID(history.get_ID());
					int recordId = history.get_ID();

					/*
					 * MWorkflow workFlow = new MWorkflow(Env.getCtx(), 0,
					 * get_TrxName());
					 * 
					 * ProcessInfo pi = new ProcessInfo("", 1000063,
					 * workFlow.get_Table_ID(), recordId);// 1000015); MWFProcess
					 * mprocess = null; try { mprocess = new MWFProcess(workFlow,
					 * pi, get_TrxName()); } catch (Exception e) {
					 * e.printStackTrace(); }
					 * 
					 * boolean processed = mprocess.startWork();
					 */

					// if (processed) {

					HRHistoryProcessing processing = new HRHistoryProcessing();
					// processing.prepare();
					String msg = processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
					if(msg != null && msg.contains("Error")) {
						m_processMsg = "history not saved";
						return DocAction.STATUS_Invalid;
					}
					//================@02may2023
					else {
						
						java.sql.Timestamp minentry = history.getServiceDate();
						Date Sdate1 = null;
						
						BigDecimal i = history.getLeaveTaken(); 						
						long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
						long i2 = i1 -1;
						Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
						X_HR_Employee emp = new X_HR_Employee(Env.getCtx(),history.getHR_Employee_ID(), get_TrxName());
						int hr_hoswsummery_ID=0;
						
						String sql = "select minentry,maxentry,hr_hoswsummery_ID"
								+ " from hr_hoswsummery where minentry = '"+minentry+"' "
										+ " and maxentry ='"+Sdate1+"' "
								+ " and work_no='"+emp.getValue()+"' "
										+ " ";

						PreparedStatement pstmt = null;
				        ResultSet rs = null;
				        try {
				            pstmt = DB.prepareStatement (sql, get_TrxName());
				            rs = pstmt.executeQuery();
				            while (rs.next()) {
				            	hr_hoswsummery_ID = rs.getInt(3);
				            }
				        } // try
				        catch (SQLException ex)
				        {
				            throw new DBException(ex);
				        }
				        finally {
				            DB.close(rs, pstmt);
				            rs = null; pstmt = null;
				        } 
				        
				        if(hr_hoswsummery_ID <= 0) {
				        	m_processMsg = "hr_hoswsummery not saved";
							return DocAction.STATUS_Invalid;
				        }
					}
					// }

				}
				else {
					m_processMsg = "history not saved";
					return DocAction.STATUS_Invalid;
				}
				//end
			}
		} catch (Exception e) {
			
				m_processMsg = "leave not saved";
				return DocAction.STATUS_Invalid;			
		}

		return DocAction.STATUS_Completed;
	} // completeIt

	/*
	 * private boolean CreateInvoice(int chargeID,BigDecimal payAmt,String
	 * type){
	 * 
	 * Boolean IsCommit=true; String info=""; int C_DocType_ID =
	 * getInv_DocType(); Timestamp
	 * DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
	 * 
	 * 
	 * MInvoice invoice = new MInvoice (Env.getCtx(), 0,get_TrxName() );
	 * invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
	 * invoice.setDocAction(invoice.DOCACTION_Complete);
	 * invoice.setDateInvoiced(DateTrx); invoice.setDateAcct(DateTrx);
	 * invoice.setC_DocType_ID(C_DocType_ID);
	 * invoice.setC_DocTypeTarget_ID(C_DocType_ID); invoice.setIsSOTrx(false);
	 * invoice.setPOReference("BillCheck:"+getT_Bill_Checking_ID());
	 * invoice.setDescription(type+" Deduction for Bill : "+getBill_Number());
	 * if(getC_Order_ID() > 0){ MOrder ordr=new MOrder
	 * (Env.getCtx(),getC_Order_ID(),get_TrxName() );
	 * invoice.setAD_Org_ID(ordr.getAD_Org_ID());
	 * invoice.setC_BPartner_ID(ordr.getC_BPartner_ID());
	 * invoice.setM_PriceList_ID(ordr.getM_PriceList_ID()); } else{
	 * if(getC_Invoice_ID() > 0){ MInvoice inv=new MInvoice
	 * (Env.getCtx(),getC_Invoice_ID(),get_TrxName() );
	 * invoice.setAD_Org_ID(inv.getAD_Org_ID());
	 * invoice.setC_BPartner_ID(inv.getC_BPartner_ID());
	 * invoice.setM_PriceList_ID(inv.getM_PriceList_ID()); } }
	 * 
	 * if (!invoice.save()){ info=info+" Can not save Invoice."; IsCommit=false;
	 * } else{ info=info+" Invoice : "+ invoice.getDocumentNo();
	 * 
	 * MInvoiceLine invoiceline = new MInvoiceLine (invoice);
	 * 
	 * invoiceline.setC_Charge_ID(chargeID);
	 * invoiceline.setQtyInvoiced(Env.ONE); invoiceline.setQtyEntered(Env.ONE);
	 * invoiceline.setPriceActual(payAmt); invoiceline.setPriceEntered(payAmt);
	 * invoiceline.setPriceLimit(payAmt);
	 * invoiceline.setDescription("Bill Checking : "+getT_Bill_Checking_ID());
	 * 
	 * if (!invoiceline.save()){
	 * info=info+" Can not save Invoice Line for Product."; IsCommit=false; } }
	 * 
	 * if(IsCommit == true){ boolean isProcessed=false;
	 * 
	 * invoice.setDocAction(invoice.DOCACTION_Complete);
	 * isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
	 * 
	 * if(!isProcessed){ IsCommit=false; } else {
	 * invoice.setDocStatus(invoice.DOCSTATUS_Completed); if(!invoice.save())
	 * IsCommit=false;
	 * 
	 * if(IsCommit !=false){
	 * 
	 * ArrayList billMRList=getBillMRList(); BigDecimal creditMemoAmt=payAmt;
	 * 
	 * for(int i=0;i<billMRList.size() && (creditMemoAmt.compareTo(Env.ZERO) >
	 * 0);i++){ int billMR_ID=(Integer)billMRList.get(i); X_T_Bill_MR billMr=new
	 * X_T_Bill_MR(Env.getCtx(),billMR_ID,get_TrxName()); MInvoice billInv=new
	 * MInvoice(Env.getCtx(),billMr.getC_Invoice_ID(),get_TrxName()); BigDecimal
	 * billInvPayAmt=billMr.getPaymentAmt(); BigDecimal
	 * unallocatedAmt=billInv.getGrandTotal
	 * ().subtract(getUnAllocatedAmount(billMr.getC_Invoice_ID())); BigDecimal
	 * writeOffAmt=Env.ZERO;
	 * 
	 * BigDecimal alloc_amt=Env.ZERO;
	 * 
	 * if(creditMemoAmt.compareTo(billInvPayAmt) > 0){ alloc_amt=billInvPayAmt;
	 * } else{ alloc_amt=creditMemoAmt;
	 * creditMemoAmt=creditMemoAmt.subtract(billInvPayAmt); }
	 * 
	 * BigDecimal overUnderAmt=unallocatedAmt.subtract(alloc_amt); BigDecimal
	 * overUnderAmt1=payAmt.subtract(alloc_amt);
	 * 
	 * MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
	 * alloc.setAD_Org_ID(billInv.getAD_Org_ID()); alloc.setC_Currency_ID(322);
	 * //BDT alloc.setDateAcct(DateTrx); alloc.setDateTrx(DateTrx); boolean
	 * isAllocSave=alloc.save(); if(!isAllocSave){ info=info+
	 * "\n<font color=red size=3>Error :Allocation header not saved.</font>";
	 * IsCommit=false; }
	 * 
	 * if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && IsCommit !=false){
	 * MAllocationLine aLine = new MAllocationLine
	 * (Env.getCtx(),0,get_TrxName());
	 * aLine.setAD_Org_ID(billInv.getAD_Org_ID());
	 * aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());
	 * aLine.setC_BPartner_ID(billInv.getC_BPartner_ID());
	 * aLine.setC_Invoice_ID(billInv.getC_Invoice_ID());
	 * aLine.setDateTrx(DateTrx); aLine.setAmount(alloc_amt.negate());
	 * aLine.setWriteOffAmt(writeOffAmt.negate());
	 * aLine.setOverUnderAmt(overUnderAmt.negate());
	 * 
	 * 
	 * if(!aLine.save()){ info=info+
	 * "\n<font color=red size=3>Error :Allocation Line not saved for invoice : "
	 * +billInv.getDocumentNo()+"</font>"; IsCommit=false; }
	 * 
	 * MAllocationLine aLine1 = new MAllocationLine
	 * (Env.getCtx(),0,get_TrxName());
	 * aLine1.setAD_Org_ID(invoice.getAD_Org_ID());
	 * aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());
	 * aLine1.setC_BPartner_ID(invoice.getC_BPartner_ID());
	 * aLine1.setC_Invoice_ID(invoice.getC_Invoice_ID());
	 * aLine1.setDateTrx(DateTrx); aLine1.setAmount(alloc_amt);
	 * aLine1.setWriteOffAmt(writeOffAmt);
	 * aLine1.setOverUnderAmt(overUnderAmt1);
	 * 
	 * 
	 * if(!aLine1.save()){
	 * info=info+"\n<font color=red size=3>Error :Allocation Line not saved for "
	 * +type+" Deduction : "+invoice.getDocumentNo()+"</font>"; IsCommit=false;
	 * } } if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){ String
	 * docstatus=alloc.completeIt();
	 * if(docstatus.equals(alloc.DOCSTATUS_Completed)){
	 * alloc.setDocStatus(docstatus); if(!alloc.save()){
	 * info=info+"Allocation header not saved"; IsCommit=false; } else{
	 * if(type.equals("VAT")) billMr.setallocatedVAT_Amt(alloc_amt); else
	 * if(type.equals("TAX")) billMr.setallocatedTax_Amt(alloc_amt); else
	 * billMr.setallocatedOther_Amt(alloc_amt); if(!billMr.save()){
	 * info=info+"\n<font color=red size=3>Error :Bill MR not updated.</font>";
	 * IsCommit=false; } } } else{
	 * info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>"
	 * ; IsCommit=false; } } } } } }
	 * 
	 * return IsCommit; }
	 */

	private int getInv_DocType() {
		int C_DocType_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		try {
			String sql_chk = "Select C_DocType_ID from C_DocType where docbaseType='APC' and isActive='Y' and AD_Client_ID="
					+ AD_Client_ID;

			PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(),
					null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next()) {
				C_DocType_ID = rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
		} catch (SQLException e1) {
			log.log(Level.SEVERE, "", e1);
		}

		return C_DocType_ID;
	}

	/*
	 * private ArrayList getBillMRList(){ ArrayList billMRList=new ArrayList();
	 * int bill_mr_id=0;
	 * 
	 * String sql = "Select T_Bill_MR_ID from T_Bill_MR " +
	 * " where C_Invoice_ID > 0 and T_Bill_Checking_ID = "
	 * +getT_Bill_Checking_ID() ;
	 * 
	 * 
	 * ResultSet rs=null; PreparedStatement pstmt=null;
	 * 
	 * pstmt = DB.prepareStatement(sql.toString(), null); try { rs =
	 * pstmt.executeQuery(); while(rs.next()){ bill_mr_id=rs.getInt(1);
	 * billMRList.add(bill_mr_id); } rs.close(); pstmt.close(); } catch
	 * (SQLException e) { e.printStackTrace(); } return billMRList; }
	 */
	/*
	 * private BigDecimal getUnAllocatedAmount(int C_Invoice_ID) { BigDecimal
	 * alloacted=Env.ZERO;
	 * 
	 * String sql = " Select abs(sum(al.amount))" +" from 	C_invoice inv"
	 * +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
	 * +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
	 * +
	 * " where inv.C_Invoice_ID="+C_Invoice_ID+" and ah.docstatus in ('CO','CL') "
	 * ;
	 * 
	 * ResultSet rs=null; PreparedStatement pstmt=null;
	 * 
	 * pstmt = DB.prepareStatement(sql.toString(), get_TrxName()); try { rs =
	 * pstmt.executeQuery(); while(rs.next()){ if(rs.getBigDecimal(1) != null)
	 * alloacted=rs.getBigDecimal(1); } rs.close(); pstmt.close(); } catch
	 * (SQLException e) { e.printStackTrace(); } return alloacted; }
	 */
	/**
	 * Set the definite document number after completed
	 */
	private void setDefiniteDocumentNo() {
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());

		if (dt.isOverwriteSeqOnComplete()) {
			String value = DB.getDocumentNo(getC_DocType_ID(), get_TrxName(),
					true, this);
			if (value != null)
				setDocumentNo(value);
		}
	}

	/**
	 * Void Document. Same as Close.
	 * 
	 * @return true if success
	 */
	public boolean voidIt() {
		log.info("voidIt - " + toString());
		// Before Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_BEFORE_VOID);
		if (m_processMsg != null)
			return false;

		if (!closeIt())
			return false;

		// After Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;

		return true;
	} // voidIt

	/**
	 * Close Document. Cancel not delivered Qunatities
	 * 
	 * @return true if success
	 */
	public boolean closeIt() {
		log.info("closeIt - " + toString());
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;

		// After Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;

		return true;
	} // closeIt

	/**
	 * Reverse Correction
	 * 
	 * @return true if success
	 */
	public boolean reverseCorrectIt() {
		log.info("reverseCorrectIt - " + toString());
		// Before reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_BEFORE_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		// After reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_AFTER_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		return false;
	} // reverseCorrectionIt

	/**
	 * Reverse Accrual - none
	 * 
	 * @return true if success
	 */
	public boolean reverseAccrualIt() {
		log.info("reverseAccrualIt - " + toString());
		// Before reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_BEFORE_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		// After reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_AFTER_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		return false;
	} // reverseAccrualIt

	/**
	 * Re-activate
	 * 
	 * @return true if success
	 */
	public boolean reActivateIt() {
		log.info("reActivateIt - " + toString());
		// Before reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_BEFORE_REACTIVATE);
		if (m_processMsg != null)
			return false;

		// setProcessed(false);
		if (!reverseCorrectIt())
			return false;

		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;

		return true;
	} // reActivateIt

	/*************************************************************************
	 * Get Summary
	 *
	 * @return Summary of Document
	 */
	public String getSummary() {
		StringBuffer sb = new StringBuffer();
		sb.append(getDocumentNo());
		// - User
		sb.append(" - ").append(getUserName());
		// - Description

		return sb.toString();
	} // getSummary

	/**
	 * Get Process Message
	 *
	 * @return clear text error message
	 */
	public String getProcessMsg() {
		return m_processMsg;
	} // getProcessMsg

	/**
	 * Get Document Owner
	 *
	 * @return AD_User_ID
	 */
	public int getDoc_User_ID() {
		return getAD_User_ID();
	}

	/**
	 * Get Document Currency
	 *
	 * @return C_Currency_ID
	 */
	public int getC_Currency_ID() {
		// MPriceList pl = MPriceList.get(getCtx(), getM_PriceList_ID(),
		// get_TrxName());
		return 322;
	}

	/**
	 * Get Document Approval Amount
	 *
	 * @return amount
	 */
	/*
	 * public BigDecimal getApprovalAmt() { return getAmount(); }
	 */
	/**
	 * Get User Name
	 *
	 * @return user name
	 */
	public String getUserName() {
		return MUser.get(getCtx(), getAD_User_ID()).getName();
	} // getUserName

	/**
	 * Document Status is Complete or Closed
	 *
	 * @return true if CO, CL or RE
	 */
	public boolean isComplete() {
		String ds = getDocStatus();
		return DOCSTATUS_Completed.equals(ds) || DOCSTATUS_Closed.equals(ds)
				|| DOCSTATUS_Reversed.equals(ds);
	} // isComplete

	@Override
	public BigDecimal getApprovalAmt() {
		// TODO Auto-generated method stub
		return null;
	}

} // MBillChecking
