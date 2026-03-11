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
package org.sysnova.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPGroup;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MPeriod;
import org.compiere.model.MUser;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

/**
 *	Requisition Model
 *	
 *  @author Jorg Janke
 *
 *  @author victor.perez@e-evolution.com, e-Evolution http://www.e-evolution.com
 * 			<li> FR [ 2520591 ] Support multiples calendar for Org 
 *			@see http://sourceforge.net/tracker2/?func=detail&atid=879335&aid=2520591&group_id=176962 
 *  @version $Id: MBillChecking.java,v 1.2 2006/07/30 00:51:05 jjanke Exp $
 *  @author red1
 *  		<li>FR [ 2214883 ] Remove SQL code and Replace for Query  
 *  @author Teo Sarca, www.arhipac.ro
 *  		<li>FR [ 2744682 ] Requisition: improve error reporting
 */
public class MBillChecking extends X_T_Bill_Checking implements DocAction
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 898606565778668659L;

	/**
	 * 	Standard Constructor
	 *	@param ctx context
	 *	@param M_BillChecking_ID id
	 */
	public MBillChecking (Properties ctx, int M_BillChecking_ID, String trxName)
	{
		super (ctx, M_BillChecking_ID, trxName);
		if (M_BillChecking_ID == 0)
		{
		//	setDocumentNo (null);
		//	setAD_User_ID (0);
		//	setM_PriceList_ID (0);
		//	setM_Warehouse_ID(0);
			//setDateDoc(new Timestamp(System.currentTimeMillis()));
			//setDateRequired (new Timestamp(System.currentTimeMillis()));
			setDocAction (DocAction.ACTION_Complete);	// CO
			setDocStatus (DocAction.STATUS_Drafted);		// DR
		//	setPriorityRule (PRIORITYRULE_Medium);	// 5
			//setTotalLines (Env.ZERO);
			//setIsApproved (false);
			//setPosted (false);
			setProcessed (false);
		}
	}	//	MBillChecking

	/**
	 * 	Load Constructor
	 *	@param ctx context
	 *	@param rs result set
	 */
	public MBillChecking (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	MBillChecking
	
	
	
	/**
	 * 	String Representation
	 *	@return info
	 */
	public String toString ()
	{
		StringBuffer sb = new StringBuffer ("MBillChecking[");
		sb.append(get_ID()).append("-").append(getDocumentNo())
			.append(",Status=").append(getDocStatus()).append(",Action=").append(getDocAction())
			.append ("]");
		return sb.toString ();
	}	//	toString
	
	/**
	 * 	Get Document Info
	 *	@return document info
	 */
	public String getDocumentInfo()
	{
		return Msg.getElement(getCtx(), "M_BillChecking_ID") + " " + getDocumentNo();
	}	//	getDocumentInfo
	
	/**
	 * 	Create PDF
	 *	@return File or null
	 */
	public File createPDF ()
	{
		try
		{
			File temp = File.createTempFile(get_TableName()+get_ID()+"_", ".pdf");
			return createPDF (temp);
		}
		catch (Exception e)
		{
			log.severe("Could not create PDF - " + e.getMessage());
		}
		return null;
	}	//	getPDF

	/**
	 * 	Create PDF file
	 *	@param file output file
	 *	@return file if success
	 */
	public File createPDF (File file)
	{
	//	ReportEngine re = ReportEngine.get (getCtx(), ReportEngine.INVOICE, getC_Invoice_ID());
	//	if (re == null)
			return null;
	//	return re.getPDF(file);
	}	//	createPDF


	
	/**
	 * 	Before Save
	 *	@param newRecord new
	 *	@return true
	 */
	protected boolean beforeSave (boolean newRecord)
	{
		/*Boolean resubmit = true;
		int Invoice_ID=0;
		Invoice_ID=this.getC_Invoice_ID();
		int T_Bill_Checking_ID=this.getT_Bill_Checking_ID();
		Boolean paymnt = false;
		//paymnt = this.isRdy_Paymnt();
		Boolean reject = false;
		reject = this.isReSubmit();
		int c_charge_id = 0;
		int bill_Checking_id=0;
		
		Boolean Cnfrm = false;
		String sql1 = "select T_Bill_Checking_id,Confirm from T_Bill_Checking where " +
			     " T_Bill_Checking_id=" +T_Bill_Checking_ID;
		System.out.println(sql1);
		try
		{
		PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
		ResultSet rs = pstmt.executeQuery();
		while (rs.next())
		{
			Cnfrm = rs.getBoolean(2);
			bill_Checking_id=rs.getInt(1);
		}
		rs.close();
		pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql1.toString(), e);
		}
		
		String sql2 = "select c_invoiceline.c_charge_id from t_bill_checking" +
				 	  " join c_invoice on (t_bill_checking.c_invoice_id = c_invoice.c_invoice_id) " +
				 	  " join c_invoiceline on (c_invoiceline.c_invoice_id = c_invoice.c_invoice_id) " +
				 	  " where c_invoiceline.c_charge_id > 0 ";
		System.out.println(sql2);
		try
		{
		PreparedStatement pstmt = DB.prepareStatement(sql2.toString(), null);
		ResultSet rs = pstmt.executeQuery();
		while (rs.next())
		{
			c_charge_id = rs.getInt(1);
		}
		rs.close();
		pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql2.toString(), e);
		}
		
		reject = this.isReSubmit();
		String rfq = this.getRFQ();
		String PR = this.getPR();
		String PO = this.getP_Order();
		String S_challan = this.getS_Challan();
		String S_Vat_Challan = this.getS_Vat_Challan();
		String A_deduciton = this.getAdvance_Deduction();
		String p_deduction = this.getPurchase_Deduction();
		String tax_deduction = this.getTax_Deduction();
		String A_R_Q = this.getAccuracy_RQA();
		String C_Quan = this.getQty();
		String MR = this.getM_Receipt();
		String e_Vat_deduction = this.getVat_Deduction();
		String e_tax_deduction = this.getTax_Deduction();
		String c_cost_center = this.getCost_Center();
		//String c_amnt = this.getInvoiceAmt();
		String c_service = this.getService_Charger();
		//Boolean Cnfrm = this.isConfirm();
		
		if (Cnfrm == true && rfq == null){
			log.saveError("Error", "RFQ Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && PR == null){
			log.saveError("Error", "PR Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && PO == null){
			log.saveError("Error", "PO Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && S_challan == null){
			log.saveError("Error", "Supplier Challan Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && S_Vat_Challan == null){
			log.saveError("Error", "Supplier Vat Challan Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && A_deduciton == null){
			log.saveError("Error", "Avance Deduction Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && p_deduction == null){
			log.saveError("Error", "Purchase Deduction Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && A_R_Q == null){
			log.saveError("Error", "Accuracy amount,rate,quantity Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && tax_deduction == null){
			log.saveError("Error", "Tax Deduction Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && C_Quan == null){
			log.saveError("Error", "Check Quantity Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && MR == null){
			log.saveError("Error", "Check Material Receipt Feild is mendatory");
			return false;
		}
		else if (Cnfrm == true && e_Vat_deduction == null){
			log.saveError("Error", "Expected Vat Deduction Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && e_tax_deduction == null){
			log.saveError("Error", "Erp Tax Deduction Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && c_cost_center == null){
			log.saveError("Error", "Erp Cost Center Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && c_amnt == null){
			log.saveError("Error", "Check Amount Field is mendatory");
			return false;
		}
		else if (Cnfrm == true && c_charge_id!=0){
			log.saveError("Error", "Check Service Field is mendatory");
			return false;
		}

		
		String sql = "select c_invoice_id,resubmit from T_Bill_Checking where " +
				     " c_invoice_id=" +Invoice_ID+
		             " AND t_bill_checking_id !="+T_Bill_Checking_ID;
		System.out.println(sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				resubmit=rs.getBoolean(2);
				Invoice_ID=rs.getInt(1);
			}
			
		rs.close();
		pstmt.close();
	}
	catch (SQLException e)
	{
		log.log(Level.SEVERE, sql.toString(), e);
	}
		if(reject == true && paymnt == true){
			log.saveError("Error", "Sorry,You can only choose one.Either Ready For Payment or Reject");
			return false;
		}
 		if(bill_Checking_id == 0 && resubmit == false)
		{
			log.saveError("Error", " Bill already submitted. You can not create more than one bill submission entry for same invoice.");
			return false;
		   
		}*/
		return true;
	}	//	beforeSave
	
	@Override
	protected boolean beforeDelete() {
		
		return true;
	}

	/**************************************************************************
	 * 	Process document
	 *	@param processAction document action
	 *	@return true if performed
	 */
	public boolean processIt (String processAction)
	{
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine (this, getDocStatus());
		return engine.processIt (processAction, getDocAction());
	}	//	process
	
	/**	Process Message 			*/
	private String			m_processMsg = null;
	/**	Just Prepared Flag			*/
	private boolean 		m_justPrepared = false;

	/**
	 * 	Unlock Document.
	 * 	@return true if success 
	 */
	public boolean unlockIt()
	{
		log.info("unlockIt - " + toString());
		setProcessing(false);
		return true;
	}	//	unlockIt
	
	/**
	 * 	Invalidate Document
	 * 	@return true if success 
	 */
	public boolean invalidateIt()
	{
		log.info("invalidateIt - " + toString());
		return true;
	}	//	invalidateIt
	
	/**
	 *	Prepare Document
	 * 	@return new status (In Progress or Invalid) 
	 */
	public String prepareIt()
	{
		log.info(toString());
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
		
		//	Invalid
		if (getAD_User_ID() == 0)
		{
			//return DocAction.STATUS_Invalid;
		}

		
		//	Std Period open?
		Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
		MPeriod.testPeriodOpen(getCtx(), DateTrx, MDocType.DOCBASETYPE_ARCreditMemo, getAD_Org_ID());
		
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
		
		m_justPrepared = true;
		return DocAction.STATUS_InProgress;
	}	//	prepareIt
	
	/**
	 * 	Approve Document
	 * 	@return true if success 
	 */
	public boolean  approveIt()
	{
		log.info("approveIt - " + toString());
		//setIsApproved(true);
		return true;
	}	//	approveIt
	
	/**
	 * 	Reject Approval
	 * 	@return true if success 
	 */
	public boolean rejectIt()
	{
		log.info("rejectIt - " + toString());
		//setIsApproved(false);
		return true;
	}	//	rejectIt
	
	/**
	 * 	Complete Document
	 * 	@return new status (Complete, In Progress, Invalid, Waiting ..)
	 */
	int InvoiceActivity_ID=0; //=====by ayesha 24oct21
	public String completeIt()
	{
		//	Re-Check
		if (!m_justPrepared)
		{
			String status = prepareIt();
			if (!DocAction.STATUS_InProgress.equals(status))
				return status;
		}

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
		
		//	Implicit Approval
		//if (!isApproved())
		//	approveIt();
		log.info(toString());
		
		//	User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null)
		{
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}
		
		try{			
			//====added by ayesha 24oct21
			InvoiceActivity_ID=0;
			//====Added by Shusmita to add activity only for Agent BP Group on 2022-02-16
			MBPartner bp = new MBPartner(Env.getCtx(),getC_BPartner_ID(),get_TrxName());
			MBPGroup bpg = new MBPGroup(Env.getCtx(),bp.getC_BP_Group_ID(),get_TrxName());

			String bpartner_group_name=bpg.getName();
			boolean isAgent=false;
			if(bpartner_group_name !=null)
			{
				isAgent=bpartner_group_name.contains("Agent");
			}
			if(isAgent)
			{
				InvoiceActivity_ID= getInvoiceActivity(this);
			}
			//====End by Shusmita
			//InvoiceActivity_ID= getInvoiceActivity(this); //====Blocked by Shusmita
			//end
			
			if(isAdvancePayment()== false && (getvat_Charge_ID() > 0 || getvatProd_ID() > 0) && getDeductedVatamnt().compareTo(Env.ZERO) == 1){
				Boolean vatInvCreated=CreateInvoice(getvat_Charge_ID(), getDeductedVatamnt(),"VAT",getvatProd_ID());
				if(!vatInvCreated){
					m_processMsg = valid;
					return DocAction.STATUS_Invalid;
				}
			}
			//============= && gettax_Charge_ID() > 0
			if(isAdvancePayment()== false && !getBill_Payment_Type().equals("Invoice Financing WHT-Bank") 
					&& getDeductedTaxAmount().compareTo(Env.ZERO) == 1){
				Boolean taxInvCreated=CreateInvoice(gettax_Charge_ID(), getDeductedTaxAmount(),"TAX",gettaxProd_ID());
				if(!taxInvCreated){
					m_processMsg = valid;
					return DocAction.STATUS_Invalid;
				}
			}
			if(isAdvancePayment()== false && (getother_Charge_ID() > 0 || getotherProd_ID() > 0) && getPurchase_Amt().compareTo(Env.ZERO) == 1){
				Boolean otherInvCreated=CreateInvoice(getother_Charge_ID(), getPurchase_Amt(),"Other",getotherProd_ID());
				if(!otherInvCreated){
					m_processMsg = valid;
					return DocAction.STATUS_Invalid;
				}
			}
			
			//====================Added on 2019-10-06 by Shusmita for Security Deposit==========
			if(getSD_Charge_ID() > 0 && getSD_Amount().compareTo(Env.ZERO) == 1){
				Boolean SDCreated=CreateInvoice(getSD_Charge_ID(), getSD_Amount(),"Security Deposit",getSDProd_ID());
				if(!SDCreated){
					m_processMsg = valid;
					return DocAction.STATUS_Invalid;
				}
			}
			//====================End on 2019-10-06 by Shusmita for Security Deposit==========
			
			if(getnet_payable().compareTo(Env.ZERO) == 0 && 
					(getsDeductedTaxAmount().compareTo(Env.ZERO) == 1 ||  getsDeductedVatAmount().compareTo(Env.ZERO) == 1)){
				
				
				ArrayList billMRList=getBillMRList();
				for (int i=0; i<billMRList.size(); i++)
				{	
					int X_T_Bill_MR_ID=(Integer)billMRList.get(i);
					X_T_Bill_MR billMr=new X_T_Bill_MR(Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
					MInvoice billInv=new MInvoice(Env.getCtx(),billMr.getC_Invoice_ID(),get_TrxName());
					BigDecimal TDSAmt=billMr.getTDS_Amt();
					int invID=billMr.getC_Invoice_ID();
					if(invID>0 && X_T_Bill_MR_ID>0 && TDSAmt.signum()!=0) {
						int Withholding_Tax_ID=getWithholding_TaxVat("Withholding Tax Payable- Vendors");
						if(Withholding_Tax_ID<1) {
							m_processMsg = "Withholding Tax Payable- Vendors Service Product Not Found";
							return DocAction.STATUS_Invalid;
						}
						
						boolean isCommit=CreateTDSCreditMemo(X_T_Bill_MR_ID,invID,TDSAmt,Withholding_Tax_ID,"TDS");
						if(!isCommit){
							m_processMsg = "Could not create system deducted TDS Credit Memo";;
							return DocAction.STATUS_Invalid;
						}
					}
					
					//====Added by Shusmita on 2023-01-31 For VDS
					X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
					if(invID>0 && X_T_Bill_MR_ID>0 && blmr.getVDS_Amt().signum()!=0) {
						int Withholding_Vat_ID=getWithholding_TaxVat("Withholding VAT Payable-Vendors");
						if(Withholding_Vat_ID<1) {
							m_processMsg = "Withholding VAT Payable- Vendors Service Product Not Found";
							return DocAction.STATUS_Invalid;
						}
						boolean isCommit=CreateTDSCreditMemo(X_T_Bill_MR_ID,invID,blmr.getVDS_Amt(),Withholding_Vat_ID,"VDS");
						if(!isCommit){
							m_processMsg = "Could not create system deducted VDS Credit Memo";;
							return DocAction.STATUS_Invalid;
						}
					}
				}
			}
			
			//===Added by Shusmita on 2023-01-30 for creating credit memo for System Deducted TDS if net payable 0
			
			
			//====End on 
		}
		catch(Exception e){
			log.log(Level.SEVERE,"", e);
		}
		
		setbillApprovedBy_ID(Env.getAD_User_ID(Env.getCtx()));
		setbillApprovedDate((Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date"));

		// Set the definite document number after completed (if needed)
		setDefiniteDocumentNo();

		//
		setProcessed(true);
		setDocAction(ACTION_Close);
		return DocAction.STATUS_Completed;
	}	//	completeIt
	
	
	private int getInvoiceActivity(MBillChecking mBillChecking) {
		
		int C_Activity_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		try{
			String sql_chk = "select  coalesce(inv.C_Activity_ID,0) "
					+ " from T_Bill_MR mr "
					+ " join C_Invoice inv on(mr.C_Invoice_ID=inv.C_Invoice_ID)"
					+ " where mr.isActive ='Y' "
					+ " and  mr.T_Bill_Checking_ID = "+mBillChecking.getT_Bill_Checking_ID()
					+" and  mr.AD_Client_ID = "+AD_Client_ID;
			
			PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			if (rs1.next())
			{
				C_Activity_ID=rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
		}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		
		return C_Activity_ID;
	}

	private boolean CreateInvoice(int chargeID,BigDecimal payAmt,String type,int prod_ID){
		
		Boolean IsCommit=true;
		String info="";
		int C_DocType_ID = getInv_DocType();
		Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");

		
		MInvoice invoice = new MInvoice (Env.getCtx(), 0,get_TrxName() );
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		invoice.setC_DocType_ID(C_DocType_ID);
		invoice.setC_DocTypeTarget_ID(C_DocType_ID);
		invoice.setIsSOTrx(false);
		invoice.setPOReference("BillCheck:"+getT_Bill_Checking_ID());
		invoice.setDescription(type+" Deduction for Bill : "+getBill_Number());
		invoice.setC_Activity_ID(InvoiceActivity_ID); //===by ayesha 24oct21
		if(getC_Order_ID() > 0){
			MOrder ordr=new MOrder (Env.getCtx(),getC_Order_ID(),get_TrxName() );
			//=========================================Ayesha 13/06/2020
			
			/*invoice.setAD_Org_ID(ordr.getAD_Org_ID());
			invoice.setC_BPartner_ID(ordr.getC_BPartner_ID());
			invoice.setM_PriceList_ID(ordr.getM_PriceList_ID());
			invoice.setC_Order_ID(getC_Order_ID()); //============added on 2019-12-31*/
			
			invoice.setAD_Org_ID(getAD_Org_ID()); //======Changed on 2020-02-11 
			invoice.setC_BPartner_ID(getC_BPartner_ID()); //======Changed on 2020-02-11 
			invoice.setM_PriceList_ID(ordr.getM_PriceList_ID());
			 if(ordr.getC_DocType_ID()>0){
				 MDocType dt = MDocType.get(getCtx(), ordr.getC_DocType_ID());
				if (dt.getName().equals("L/C Purchase Order")){
					invoice.setDescription("PO DocNo : "+ordr.getDocumentNo());
				}
				else {
					 invoice.setC_Order_ID(getC_Order_ID()); //============added on 2019-12-31
				 }
			 }
			
			//=====================================Ayesha 13/06/2020
			
		}
		else{
			if(getC_Invoice_ID() > 0){
				MInvoice inv=new MInvoice (Env.getCtx(),getC_Invoice_ID(),get_TrxName() );
				invoice.setAD_Org_ID(inv.getAD_Org_ID());
				invoice.setC_BPartner_ID(inv.getC_BPartner_ID());
				invoice.setM_PriceList_ID(inv.getM_PriceList_ID());
			}
		}
		
		if (!invoice.save()){
			info=info+" Can not save Invoice.";
			IsCommit=false;
		}
		else{
			info=info+" Invoice : "+ invoice.getDocumentNo();
			
			if(type.equals("TAX")) {
				ArrayList taxAmtList = getBillSectionWiseTax(getT_Bill_Checking_ID());
				
				//if(taxAmtList != null && taxAmtList.size() > 0) {
					for(int i=0;i<taxAmtList.size();i++) {
						Vector line1=(Vector)taxAmtList.get(i);
						int p_charge_ID = (Integer)line1.get(0);
						String p_section_Name = (String)line1.get(1);
						int T_BillTaxDeduction_ID = (Integer)line1.get(2);
			        	BigDecimal p_taxAmt = (BigDecimal)line1.get(3);	
						int T_TDS_ID = (Integer)line1.get(4);
						int p_Prod_ID = (Integer)line1.get(5);

			        	MInvoiceLineExt invoiceline = new MInvoiceLineExt (invoice);
						if(p_Prod_ID > 0)
							invoiceline.setM_Product_ID(p_Prod_ID);    
						else
							invoiceline.setC_Charge_ID(p_charge_ID);        					

						invoiceline.setQtyInvoiced(Env.ONE);
						invoiceline.setQtyEntered(Env.ONE);
						invoiceline.setPriceActual(p_taxAmt);
						invoiceline.setPriceEntered(p_taxAmt);
						invoiceline.setPriceLimit(p_taxAmt);
						invoiceline.setDescription("Bill Checking : "+getT_Bill_Checking_ID());
						invoiceline.setTDSexempted(true); //=====Added on 2022-07-02
						invoiceline.setVDSexempted(true); //=====Added on 2022-07-02
						invoiceline.setLaw(p_section_Name);
						invoiceline.setT_TDS_ID(T_TDS_ID);
	
						if (!invoiceline.save()){
							info=info+" Can not save Invoice Line for Section Wise TAX.";
							IsCommit=false;
						}
					}
				//}
				//======Added on 2023-03-06 for previous bill which does not have section wise TAX
				/*else 
				{
					MInvoiceLine invoiceline = new MInvoiceLine (invoice);
					
					invoiceline.setC_Charge_ID(chargeID);        					
					invoiceline.setQtyInvoiced(Env.ONE);
					invoiceline.setQtyEntered(Env.ONE);
					invoiceline.setPriceActual(payAmt);
					invoiceline.setPriceEntered(payAmt);
					invoiceline.setPriceLimit(payAmt);
					invoiceline.setDescription("Bill Checking : "+getT_Bill_Checking_ID());
					invoiceline.setTDSexempted(true); //=====Added on 2022-07-02
					invoiceline.setVDSexempted(true); //=====Added on 2022-07-02

					if (!invoiceline.save()){
						info=info+" Can not save Invoice Line for "+type+".";
						IsCommit=false;
					}
						
				}*/
			}
			
			else {
				MInvoiceLineExt invoiceline = new MInvoiceLineExt (invoice);
				if(prod_ID > 0)
					invoiceline.setM_Product_ID(prod_ID);    
				else
					invoiceline.setC_Charge_ID(chargeID);  
				
				invoiceline.setQtyInvoiced(Env.ONE);
				invoiceline.setQtyEntered(Env.ONE);
				invoiceline.setPriceActual(payAmt);
				invoiceline.setPriceEntered(payAmt);
				invoiceline.setPriceLimit(payAmt);
				invoiceline.setDescription("Bill Checking : "+getT_Bill_Checking_ID());
				invoiceline.setTDSexempted(true); //=====Added on 2022-07-02
				invoiceline.setVDSexempted(true); //=====Added on 2022-07-02

				if (!invoiceline.save()){
					info=info+" Can not save Invoice Line for "+type+".";
					IsCommit=false;
				}
			}
			
						
		}
		
		if(IsCommit == true){
			boolean isProcessed=false;

			invoice.setDocAction(invoice.DOCACTION_Complete);
			isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
			
			if(!isProcessed){
				IsCommit=false;
			}
			else
			{
				invoice.setDocStatus(invoice.DOCSTATUS_Completed);
				if(!invoice.save()) IsCommit=false;

				if(IsCommit !=false){

					ArrayList billMRList=getBillMRList();
					BigDecimal creditMemoAmt=payAmt;

					for(int i=0;i<billMRList.size() && (creditMemoAmt.compareTo(Env.ZERO) > 0);i++){
						int billMR_ID=(Integer)billMRList.get(i);
						X_T_Bill_MR billMr=new X_T_Bill_MR(Env.getCtx(),billMR_ID,get_TrxName());
						MInvoice billInv=new MInvoice(Env.getCtx(),billMr.getC_Invoice_ID(),get_TrxName());
						BigDecimal billInvPayAmt=billMr.getPaymentAmt().subtract(billMr.getallocatedVAT_Amt()).subtract(billMr.getallocatedTax_Amt()).subtract(billMr.getallocatedOther_Amt());
						BigDecimal unallocatedAmt=billInv.getGrandTotal().subtract(getUnAllocatedAmount(billMr.getC_Invoice_ID()));
						BigDecimal writeOffAmt=Env.ZERO;

						BigDecimal alloc_amt=Env.ZERO;
						
						if(billInvPayAmt.compareTo(Env.ZERO) <= 0)
							continue;
						if(billInvPayAmt.compareTo(unallocatedAmt) > 0) 
							billInvPayAmt = unallocatedAmt;
					
						if(creditMemoAmt.compareTo(billInvPayAmt) > 0){
							alloc_amt=billInvPayAmt;
						}
						else{
							alloc_amt=creditMemoAmt;
						}
						creditMemoAmt=creditMemoAmt.subtract(alloc_amt);

						BigDecimal overUnderAmt=unallocatedAmt.subtract(alloc_amt);
						BigDecimal overUnderAmt1=payAmt.subtract(alloc_amt);
						
						MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
						alloc.setAD_Org_ID(billInv.getAD_Org_ID());
						alloc.setC_Currency_ID(322); //BDT
						alloc.setDateAcct(DateTrx);
						alloc.setDateTrx(DateTrx);
						boolean isAllocSave=alloc.save();
						if(!isAllocSave){
							info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
							IsCommit=false;
						}

						if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && IsCommit !=false){
							MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
							aLine.setAD_Org_ID(billInv.getAD_Org_ID());
							aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
							aLine.setC_BPartner_ID(billInv.getC_BPartner_ID());
							aLine.setC_Invoice_ID(billInv.getC_Invoice_ID());
							aLine.setDateTrx(DateTrx);							
							aLine.setAmount(alloc_amt.negate());
							aLine.setWriteOffAmt(writeOffAmt.negate());
							aLine.setOverUnderAmt(overUnderAmt.negate());
						
							
							if(!aLine.save()){
								info=info+"\n<font color=red size=3>Error :Allocation Line not saved for invoice : "+billInv.getDocumentNo()+"</font>";
								IsCommit=false;
							}
						
							MAllocationLine aLine1 = new MAllocationLine (Env.getCtx(),0,get_TrxName());
							aLine1.setAD_Org_ID(invoice.getAD_Org_ID());
							aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
							aLine1.setC_BPartner_ID(invoice.getC_BPartner_ID());
							aLine1.setC_Invoice_ID(invoice.getC_Invoice_ID());
							aLine1.setDateTrx(DateTrx);							
							aLine1.setAmount(alloc_amt);
							aLine1.setWriteOffAmt(writeOffAmt);
							aLine1.setOverUnderAmt(overUnderAmt1);
						
							if(!aLine1.save()){
								info=info+"\n<font color=red size=3>Error :Allocation Line not saved for "+type+" Deduction : "+invoice.getDocumentNo()+"</font>";
								IsCommit=false;
							}
						}
						if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
							String docstatus=alloc.completeIt();
							if(docstatus.equals(alloc.DOCSTATUS_Completed)){
								alloc.setDocStatus(docstatus);
								if(!alloc.save()){
									info=info+"Allocation header not saved";
									IsCommit=false;
								}
								else{
									if(type.equals("VAT"))
										billMr.setallocatedVAT_Amt(alloc_amt);
									else if(type.equals("TAX"))
										billMr.setallocatedTax_Amt(alloc_amt);
									else if(type.equals("Other"))
										billMr.setallocatedOther_Amt(alloc_amt);
									else if(type.equals("Security Deposit"))
										billMr.setallocatedSD_Amt(alloc_amt);
									if(!billMr.save()){
										info=info+"\n<font color=red size=3>Error :Bill MR not updated.</font>";
										IsCommit=false;
									}
								}
							}
							else{
								info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
								IsCommit=false;
							}
						}
					}
				}						
			}
		}
		
		return IsCommit;
	}
	
	private int getInv_DocType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		try{
			String sql_chk = "Select C_DocType_ID from C_DocType where docbaseType='APC' and isActive='Y' and AD_Client_ID="+AD_Client_ID;
			
			PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				C_DocType_ID=rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
		}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		
		return C_DocType_ID;
	}
	
	private ArrayList getBillMRList(){
		ArrayList billMRList=new ArrayList();
		int bill_mr_id=0;
		
		String sql = "Select T_Bill_MR_ID from T_Bill_MR "
				+ " where C_Invoice_ID > 0 and T_Bill_Checking_ID = "+getT_Bill_Checking_ID()
				+ " order by PaymentAmt desc " //===========Added by shusmita on 2019-08-27
				;

		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try 
		{
			rs = pstmt.executeQuery();
			while(rs.next()){	
				bill_mr_id=rs.getInt(1);
				billMRList.add(bill_mr_id);
			}
			rs.close();
			pstmt.close();
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		return billMRList;
	}
	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID)
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select abs(sum(al.amount))"
				    +" from 	C_invoice inv"
				    +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				    +" where inv.C_Invoice_ID="+C_Invoice_ID+" and ah.docstatus in ('CO','CL') ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return alloacted;
	}
	
	/**
	 * 	Set the definite document number after completed
	 */
	private void setDefiniteDocumentNo() {
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());

		if (dt.isOverwriteSeqOnComplete()) {
			String value = DB.getDocumentNo(getC_DocType_ID(), get_TrxName(), true, this);
			if (value != null)
				setDocumentNo(value);
		}
	}

	/**
	 * 	Void Document.
	 * 	Same as Close.
	 * 	@return true if success 
	 */
	public boolean voidIt()
	{
		log.info("voidIt - " + toString());
		// Before Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_VOID);
		if (m_processMsg != null)
			return false;
		
		if (!closeIt())
			return false;
		
		// After Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;
		
		return true;
	}	//	voidIt
	
	/**
	 * 	Close Document.
	 * 	Cancel not delivered Qunatities
	 * 	@return true if success 
	 */
	public boolean closeIt()
	{
		log.info("closeIt - " + toString());
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;

		// After Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;
		
		return true;
	}	//	closeIt
	
	/**
	 * 	Reverse Correction
	 * 	@return true if success 
	 */
	public boolean reverseCorrectIt()
	{
		log.info("reverseCorrectIt - " + toString());
		// Before reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		// After reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		return false;
	}	//	reverseCorrectionIt
	
	/**
	 * 	Reverse Accrual - none
	 * 	@return true if success 
	 */
	public boolean reverseAccrualIt()
	{
		log.info("reverseAccrualIt - " + toString());
		// Before reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		// After reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;				
		
		return false;
	}	//	reverseAccrualIt
	
	/** 
	 * 	Re-activate
	 * 	@return true if success 
	 */
	public boolean reActivateIt()
	{
		log.info("reActivateIt - " + toString());
		// Before reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REACTIVATE);
		if (m_processMsg != null)
			return false;

	//	setProcessed(false);
		if (! reverseCorrectIt())
			return false;

		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;

		return true;
	}	//	reActivateIt
	
	/*************************************************************************
	 * 	Get Summary
	 *	@return Summary of Document
	 */
	public String getSummary()
	{
		StringBuffer sb = new StringBuffer();
		sb.append(getDocumentNo());
		//	 - User
		sb.append(" - ").append(getUserName());
		//	 - Description

		return sb.toString();
	}	//	getSummary
	
	/**
	 * 	Get Process Message
	 *	@return clear text error message
	 */
	public String getProcessMsg()
	{
		return m_processMsg;
	}	//	getProcessMsg
	
	/**
	 * 	Get Document Owner
	 *	@return AD_User_ID
	 */
	public int getDoc_User_ID()
	{
		return getAD_User_ID();
	}
	
	/**
	 * 	Get Document Currency
	 *	@return C_Currency_ID
	 */
	public int getC_Currency_ID()
	{
		//MPriceList pl = MPriceList.get(getCtx(), getM_PriceList_ID(), get_TrxName());
		return 322;
	}

	/**
	 * 	Get Document Approval Amount
	 *	@return amount
	 */
	public BigDecimal getApprovalAmt()
	{
		return getnet_payable(); //getAmount(); //by Shusmita
	}	
	/**
	 * 	Get User Name
	 *	@return user name
	 */
	public String getUserName()
	{
		return MUser.get(getCtx(), getAD_User_ID()).getName();
	}	//	getUserName

	/**
	 * 	Document Status is Complete or Closed
	 *	@return true if CO, CL or RE
	 */
	public boolean isComplete()
	{
		String ds = getDocStatus();
		return DOCSTATUS_Completed.equals(ds) 
			|| DOCSTATUS_Closed.equals(ds)
			|| DOCSTATUS_Reversed.equals(ds);
	}	//	isComplete
	
	private ArrayList getBillSectionWiseTax (int billCheck_ID) {
		ArrayList tax_list=new ArrayList();
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int bp_acc_ID=0;
		
		String sql = "Select T_BillTaxDeduction_ID,C_Charge_ID,tax_section,Amount,T_TDS_ID,M_Product_ID "
				+ " from T_BillTaxDeduction "
				+ " where coalesce(Amount,0) != 0 and isActive='Y' and T_Bill_Checking_ID = "+billCheck_ID;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line= new Vector();
				line.add(rs.getInt(2));
				line.add(rs.getString(3));
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(4));
				line.add(rs.getInt(5));
				line.add(rs.getInt(6));

				tax_list.add(line);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return tax_list;
	}
	
	private int getWithholding_TaxVat(String cname){
		int C_Charge_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		//String sql = " SELECT C_Charge_ID FROM C_Charge WHERE name = '"+cname+"' " ;
		String sql = " SELECT M_Product_ID FROM M_Product WHERE producttype='S' and name = '"+cname+"' " ;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				C_Charge_ID=rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return C_Charge_ID;
	}
	
	private boolean CreateTDSCreditMemo(int X_T_Bill_MR_ID,int invID,BigDecimal payAmt,int chargeID,String ptype){
		String info="";
		X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),getT_Bill_Checking_ID(),get_TrxName());
		X_T_Bill_MR Bill_MR=new X_T_Bill_MR(Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
		Boolean IsCommit=true;
		X_T_Bill_MR billMr=new X_T_Bill_MR(Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
		MInvoice billInv=new MInvoice(Env.getCtx(),billMr.getC_Invoice_ID(),get_TrxName());
		BigDecimal billInvPayAmt=billMr.getPaymentAmt().subtract(billMr.getallocatedVAT_Amt()).subtract(billMr.getallocatedTax_Amt()).subtract(billMr.getallocatedOther_Amt());
		if(billInvPayAmt.compareTo(Env.ZERO) <= 0)
			return IsCommit;

		int C_DocType_ID = getInv_DocType();
		Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");

		MInvoice invoice = new MInvoice (Env.getCtx(), 0,get_TrxName() );
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		invoice.setC_DocType_ID(C_DocType_ID);
		invoice.setC_DocTypeTarget_ID(C_DocType_ID);
		invoice.setIsSOTrx(false);
		invoice.setPOReference("BillCheck:"+billCheck.getT_Bill_Checking_ID());
		invoice.setDescription(ptype+" Deduction for Bill : "+billCheck.getBill_Number());
		if(billCheck.getC_Order_ID() > 0){
			MOrder ordr=new MOrder (Env.getCtx(),billCheck.getC_Order_ID(),get_TrxName() );			
			invoice.setAD_Org_ID(billCheck.getAD_Org_ID());
			invoice.setC_BPartner_ID(billCheck.getC_BPartner_ID()); 
			invoice.setM_PriceList_ID(ordr.getM_PriceList_ID());
			 if(ordr.getC_DocType_ID()>0){
				 MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
				if (dt.getName().equals("L/C Purchase Order")){
					invoice.setDescription("PO DocNo : "+ordr.getDocumentNo());
				}
				else {
					 invoice.setC_Order_ID(billCheck.getC_Order_ID());
				 }
			 }			
		}
		else{
			if(Bill_MR.getC_Invoice_ID() > 0){
				MInvoice inv=new MInvoice (Env.getCtx(),Bill_MR.getC_Invoice_ID(),get_TrxName() );
				invoice.setAD_Org_ID(inv.getAD_Org_ID());
				invoice.setC_BPartner_ID(inv.getC_BPartner_ID());
				invoice.setM_PriceList_ID(inv.getM_PriceList_ID());
			}
		}
		
		if (!invoice.save()){
			info=info+" Can not save Invoice.";
			IsCommit=false;
		}
		else{
			info=info+" Credit Memo Invoice : "+ invoice.getDocumentNo();
			
			MInvoiceLineExt invoiceline = new MInvoiceLineExt (invoice);
			
			//invoiceline.setC_Charge_ID(chargeID);  
			invoiceline.setM_Product_ID(chargeID);  
			invoiceline.setQtyInvoiced(Env.ONE);
			invoiceline.setQtyEntered(Env.ONE);
			invoiceline.setPriceActual(payAmt);
			invoiceline.setPriceEntered(payAmt);
			invoiceline.setPriceLimit(payAmt);
			invoiceline.setDescription("Bill Checking : "+billCheck.getT_Bill_Checking_ID());
			invoiceline.setTDSexempted(true); 
			invoiceline.setVDSexempted(true); 

			if (!invoiceline.save()){
				info=info+" Can not save Invoice Line for Product.";
				IsCommit=false;
			}			
		}
		
		if(IsCommit == true){
			boolean isProcessed=false;

			invoice.setDocAction(invoice.DOCACTION_Complete);
			isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
			
			if(!isProcessed){
				IsCommit=false;
			}
			else
			{
				invoice.setDocStatus(invoice.DOCSTATUS_Completed);
				if(!invoice.save()) IsCommit=false;

				if(IsCommit !=false){
					BigDecimal creditMemoAmt=payAmt;

					BigDecimal unallocatedAmt=billInv.getGrandTotal().subtract(getUnAllocatedAmount(billMr.getC_Invoice_ID()));
					BigDecimal writeOffAmt=Env.ZERO;

					BigDecimal alloc_amt=Env.ZERO;
					
					if(billInvPayAmt.compareTo(unallocatedAmt) > 0) 
						billInvPayAmt = unallocatedAmt;
				
					if(creditMemoAmt.compareTo(billInvPayAmt) > 0){
						alloc_amt=billInvPayAmt;
					}
					else{
						alloc_amt=creditMemoAmt;
					}
					creditMemoAmt=creditMemoAmt.subtract(alloc_amt);

					BigDecimal overUnderAmt=unallocatedAmt.subtract(alloc_amt);
					BigDecimal overUnderAmt1=payAmt.subtract(alloc_amt);
					
					if((overUnderAmt.abs()).compareTo(Env.ONE) < 0){
						writeOffAmt=overUnderAmt;
						overUnderAmt=Env.ZERO;
					}
					
					MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
					alloc.setAD_Org_ID(billInv.getAD_Org_ID());
					alloc.setC_Currency_ID(322); //BDT
					alloc.setDateAcct(DateTrx);
					alloc.setDateTrx(DateTrx);
					boolean isAllocSave=alloc.save();
					if(!isAllocSave){
						info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
						IsCommit=false;
					}

					if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && IsCommit !=false){
						MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
						aLine.setAD_Org_ID(billInv.getAD_Org_ID());
						aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
						aLine.setC_BPartner_ID(billInv.getC_BPartner_ID());
						aLine.setC_Invoice_ID(billInv.getC_Invoice_ID());
						aLine.setDateTrx(DateTrx);							
						aLine.setAmount(alloc_amt.negate());
						aLine.setWriteOffAmt(writeOffAmt.negate());
						aLine.setOverUnderAmt(overUnderAmt.negate());
					
						
						if(!aLine.save()){
							info=info+"\n<font color=red size=3>Error :Allocation Line not saved for invoice : "+billInv.getDocumentNo()+"</font>";
							IsCommit=false;
						}
					
						MAllocationLine aLine1 = new MAllocationLine (Env.getCtx(),0,get_TrxName());
						aLine1.setAD_Org_ID(invoice.getAD_Org_ID());
						aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
						aLine1.setC_BPartner_ID(invoice.getC_BPartner_ID());
						aLine1.setC_Invoice_ID(invoice.getC_Invoice_ID());
						aLine1.setDateTrx(DateTrx);							
						aLine1.setAmount(alloc_amt);
						aLine1.setWriteOffAmt(Env.ZERO);
						aLine1.setOverUnderAmt(overUnderAmt1);
					
						
						if(!aLine1.save()){
							info=info+"\n<font color=red size=3>Error :Allocation Line not saved for TDS Deduction : "+invoice.getDocumentNo()+"</font>";
							IsCommit=false;
						}
					}
					if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
						String docstatus=alloc.completeIt();
						if(docstatus.equals(alloc.DOCSTATUS_Completed)){
							alloc.setDocStatus(docstatus);
							if(!alloc.save()){
								info=info+"Allocation header not saved";
								IsCommit=false;
							}
							else{
								if(!billMr.save()){
									info=info+"\n<font color=red size=3>Error :Bill MR not updated.</font>";
									IsCommit=false;
								}
							}
						}
						else{
							info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
							IsCommit=false;
						}
					}
				}						
			}
		}
		
		return IsCommit;
	}
	
}	//	MBillChecking
