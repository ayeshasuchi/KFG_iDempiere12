package org.compiere.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.exceptions.FillMandatoryException;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.X_HR_History;
import org.eevolution.model.X_T_LeaveApplication;
import org.eevolution.process.HRHistoryProcessing;

public class MICGeneral extends X_T_ICGeneral implements DocAction{

	protected String m_processMsg = null;
	
	/**************************************************************************
	 *  Default Constructor
	 *  @param ctx context
	 *  @param  T_ICGeneral_ID    order to load, (0 create new order)
	 *  @param trxName trx name
	 */
	public MICGeneral(Properties ctx, int T_ICGeneral_ID, String trxName) {
		super(ctx, T_ICGeneral_ID, trxName);
		if (T_ICGeneral_ID == 0) {
			setDocAction(DocAction.ACTION_Complete); // CO
			setDocStatus(DocAction.STATUS_Drafted); // DR
			setProcessed(false);
		}
	}
	
	protected boolean beforeSave (boolean newRecord) {
		
		if (getAD_Org_ID() == 0) {
			int context_AD_Org_ID = Env.getAD_Org_ID(getCtx());
			if (context_AD_Org_ID != 0) {
				setAD_Org_ID(context_AD_Org_ID);
				log.warning("Changed Org to Context=" + context_AD_Org_ID);
			}
		}
		
		if (getAD_Client_ID() == 0) {
			m_processMsg = "AD_Client_ID = 0";
			return false;
		}

		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd");  
		
		Calendar cnow = Calendar.getInstance();   // this takes current date
	    System.out.println(cnow.getTime());
	    Timestamp now = new Timestamp(cnow.getTimeInMillis());
		
	    Calendar c = Calendar.getInstance();   // this takes 1st date of the month
	    c.set(Calendar.DAY_OF_MONTH, 1);
	    System.out.println(c.getTime());
	    Timestamp firstDay = new Timestamp(c.getTimeInMillis());
	    
	    Calendar bla = Calendar.getInstance();   // this takes 10th date of the month
	    bla.set(Calendar.DAY_OF_MONTH, 30);
	    System.out.println(bla.getTime());
	    Timestamp secondDay = new Timestamp(bla.getTimeInMillis());
	    
	    
	    if(now.before(firstDay) || now.after(secondDay)) {
	    	log.saveError("Error", "Save option will be open in 1st day of month");
	    	System.out.println("Sorry, the form is closed");
	    	return false;
	    }
	    
	    if(newRecord) {
	    	if(getDescription() == null) {
	    		Integer ad_org_id = getAD_Org_ID(), entrycount = 0;
		    	PreparedStatement pstmt = null;
		    	ResultSet rs = null;
		    	
		    	System.out.print(ad_org_id);
		    	
		    	String sql ="select count(ti.t_icgeneral_id) from t_icgeneral ti\n"
		    				+ "where ti.ad_org_id =   "+getAD_Org_ID()+"";
		    		
	    		try{
	    			pstmt = DB.prepareStatement(sql.toString(), null);
	    			rs = pstmt.executeQuery();
	    			while (rs.next()){
	    				entrycount = rs.getInt(1);
	    			} 
	    		}catch (Exception e){
	    			log.severe("main - " + e);
	    		}finally{ 
	    			DB.close(rs, pstmt);
	    			rs = null; pstmt = null; 
	    		}
	    		
	    		if(entrycount > 0) {
	    			log.saveError("Error", "There are already an entry for this organization, New Entry can't be given");
	        		return false;
	    		}
	    	}
	    	
	    }
	    
	    if(newRecord || is_ValueChanged("Supervisor_ID")) {
	    	Integer supervisor = getSupervisor_ID(), employee = getHR_Employee_ID(),  supervisorjobcant = 0, employeejobcant = 0;
	    	PreparedStatement pstmt = null;
	    	ResultSet rs = null;
	    	
	    	if(supervisor==null || supervisor == 0 ) {
	    		log.saveError("Error", "Supervisor Can't be empty");
	    		return false;
	    	}else {
	    		
	    		String sql ="select jobcant from hr_job hj\n"
	    				+ "join hr_employee he on (he.hr_job_id = hj.hr_job_id)\n"
	    				+ "where he.hr_employee_id =  "+supervisor+"";
	    		
	    		try{
	    			pstmt = DB.prepareStatement(sql.toString(), null);
	    			rs = pstmt.executeQuery();
	    			while (rs.next()){
	    				supervisorjobcant = rs.getInt(1);
	    			} 
	    		}catch (Exception e){
	    			log.severe("main - " + e);
	    		}finally{ 
	    			DB.close(rs, pstmt);
	    			rs = null; pstmt = null; 
	    		}
	    	}
			
			String query ="select jobcant from hr_job hj\n"
    				+ "join hr_employee he on (he.hr_job_id = hj.hr_job_id)\n"
    				+ "where he.hr_employee_id =  "+employee+"";
			
			try{
				pstmt = DB.prepareStatement(query.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					employeejobcant = rs.getInt(1);
				} 
			}catch (Exception e){
				log.severe("main - " + e);
			}finally{ 
				DB.close(rs, pstmt);
				rs = null; pstmt = null; 
			}
	    	
			if(supervisorjobcant < employeejobcant) {
				log.saveError("Error", "Supervisor must be in similar or higher position.");
	    		return false;
			}
	    }
	    
		return true;
	}
	
	/**
	 * String Representation
	 *
	 * @return info
	 */
	public String toString() {
		StringBuffer sb = new StringBuffer("MICGeneral[");
		sb.append(get_ID()).append("-").append(getDocumentNo())
				.append(",Status=").append(getDocStatus()).append(",Action=")
				.append(getDocAction()).append("]");
		System.out.print(sb.toString());		
		return sb.toString();
	} // toString

	/**
	 * Get Document Info
	 *
	 * @return document info
	 */
	public String getDocumentInfo() {
		return Msg.getElement(getCtx(), "T_ICGeneral_ID") + " "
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

	private boolean m_justPrepared = false;
	

	@Override
	public boolean processIt(String processAction) throws Exception {
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine(this, getDocStatus());
		return engine.processIt(processAction, getDocAction());
	}

	/**
	 * Unlock Document.
	 * 
	 * @return true if success
	 */
	public boolean unlockIt() {
		log.info("unlockIt - " + toString());
		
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

	@Override
	public String prepareIt() {
		log.info(toString());
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,
				ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		m_justPrepared = true;
		return DocAction.STATUS_InProgress;
	}

	public boolean approveIt() {
		log.info("approveIt - " + toString());
		// setIsApproved(true);
		return true;
	} // approveIt

	public boolean rejectIt() {
		log.info("rejectIt - " + toString());
		// setIsApproved(false);
		return true;
	} // rejectIt

	@Override
	public String completeIt() {
		return DocAction.STATUS_Completed;
	}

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
	
	private void setDefiniteDocumentNo() {
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());

		if (dt.isOverwriteSeqOnComplete()) {
			String value = DB.getDocumentNo(getC_DocType_ID(), get_TrxName(),
					true, this);
			if (value != null)
				setDocumentNo(value);
		}
	}
	
	@Override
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
	}

	@Override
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
	}

	@Override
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
	}

	@Override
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
	}

	@Override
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
	}

	@Override
	public String getSummary() {
		StringBuffer sb = new StringBuffer();
		sb.append(getDocumentNo());
		return sb.toString();
	}

	@Override
	public String getDocumentNo() {
		// TODO Auto-generated method stub
		return null;
	}


	@Override
	public String getProcessMsg() {
		return m_processMsg;
		}

	@Override
	public int getDoc_User_ID() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int getC_Currency_ID() {
		// TODO Auto-generated method stub
		return 322;
	}
	
	@Override
	public BigDecimal getApprovalAmt() {return null;}

	@Override
	public String getDocAction() {
		// TODO Auto-generated method stub
		return null;
	}

}
