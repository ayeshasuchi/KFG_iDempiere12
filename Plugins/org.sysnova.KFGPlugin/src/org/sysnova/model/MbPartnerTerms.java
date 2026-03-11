package org.sysnova.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;

public class MbPartnerTerms extends X_T_bPartner_Terms implements DocAction {

	public MbPartnerTerms(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public MbPartnerTerms(Properties ctx, int T_bPartner_Terms_ID, String trxName) {
		super(ctx, T_bPartner_Terms_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	/*
	 * public MBPartnerTerms(Properties ctx, int T_bPartner_Terms_ID, String
	 * trxName) { super(ctx, T_bPartner_Terms_ID, trxName); // TODO Auto-generated
	 * constructor stub }
	 */

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/*
	 * by ayesha stop for wf
	 * 
	 * @Override public void setDocStatus(String newStatus) { // TODO Auto-generated
	 * method stub
	 * 
	 * }
	 * 
	 * @Override public String getDocStatus() { // TODO Auto-generated method stub
	 * return null; }
	 */

	/** Process Message */
	private String m_processMsg = null;

	@Override
	public boolean processIt(String processAction) throws Exception {
		// TODO Auto-generated method stub
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine(this, getDocStatus());
		return engine.processIt(processAction, getDocAction());
	}

	@Override
	public boolean unlockIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean invalidateIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public String prepareIt() {
		// TODO Auto-generated method stub
		return DocAction.STATUS_InProgress;
	}

	@Override
	public boolean approveIt() {
		log.info("approveIt - " + toString());
		// setIsApproved(true);
		return true;
	}

	@Override
	public boolean rejectIt() {
		log.info("rejectIt - " + toString());
		// setIsApproved(false);
		return true;
	}

	@Override
	public String completeIt() {
		// TODO Auto-generated method stub
		setProcessed(true);
		setDocStatus(STATUS_Completed);
		setDocAction(ACTION_Close);
		return DocAction.STATUS_Completed;
	}

	@Override
	public boolean voidIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean closeIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean reverseCorrectIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean reverseAccrualIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean reActivateIt() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public String getSummary() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getDocumentInfo() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public File createPDF() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getProcessMsg() {
		return m_processMsg;
	}

	@Override
	public int getDoc_User_ID() {
		return getCreatedBy();
	}

	@Override
	public int getC_Currency_ID() {
		// TODO Auto-generated method stub
		return 322;
	}

	@Override
	public BigDecimal getApprovalAmt() {
		// TODO Auto-generated method stub
		return null;
	}

	/*
	 * @Override public String getDocAction() { // TODO Auto-generated method stub
	 * return null; }
	 */

}
