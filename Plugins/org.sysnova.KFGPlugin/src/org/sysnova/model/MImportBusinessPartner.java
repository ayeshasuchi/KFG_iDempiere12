package org.sysnova.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.model.MUser;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
//import org.adempiere.webui.window.FDialog;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MImportBusinessPartner extends X_T_ImportBusinessPartner implements DocAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MImportBusinessPartner(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public MImportBusinessPartner(Properties ctx, int T_ImportBusinessPartner_ID, String trxName) {
		super(ctx, T_ImportBusinessPartner_ID, trxName);
		if (T_ImportBusinessPartner_ID == 0) {
			setDocAction(DocAction.ACTION_Complete); // CO
			setDocStatus(DocAction.STATUS_Drafted); // DR
			setProcessed(false);
		}
	}

	/** Process Message */
	private String m_processMsg = null;
	/** Just Prepared Flag */
	private boolean m_justPrepared = false;

	@Override
	public boolean processIt(String processAction) throws Exception {
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine(this, getDocStatus());
		//return engine.processIt(processAction, getDocAction());
		engine.processIt(processAction, getDocAction());
		
		if(getDocStatus().equals("IP")) {
			SysnovaEmail sysEmail = new SysnovaEmail();
			sysEmail.sendMail(MImportBusinessPartner.Table_Name,MImportBusinessPartner.Table_ID, get_ID(),getAD_User_ID(),getSupervisor_ID(),"BPIForwardTo",  getAD_Client_ID(), get_TrxName(),"F",true);											
		}
		return true;	
	}

	@Override
	public boolean unlockIt() {
		log.info("unlockIt - " + toString());
		setProcessing(false);
		return true;
	}

	@Override
	public boolean invalidateIt() {
		log.info("invalidateIt - " + toString());
		return true;
	}

	@Override
	public String prepareIt() {
		log.info(toString());
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		// Invalid
		if (getAD_User_ID() == 0) {
			// return DocAction.STATUS_Invalid;
		}
		
		//============by ayesha for supervisor checking
		
		if(getC_BPartner_ID() <= 0) {			
			m_processMsg = "Supervisor not found";
			return DocAction.STATUS_Invalid;
		}
		
		int supervisor_ID = getsupervisor_ID(getC_BPartner_ID());
		if(supervisor_ID > 0) {
			setSupervisor_ID(supervisor_ID);
		}
		
		if(getSupervisor_ID() <= 0) {	
			/*
			m_processMsg = "Supervisor user not found";
			return DocAction.STATUS_Invalid;	
		}
				
		int supervisor_ID=getSupervisor_ID();
		if(supervisor_ID<=0){
		*/
			m_processMsg = "No Supervisor Found For Approval.";
			return DocAction.STATUS_Invalid;
		}			
		//==================end

		// Std Period open?
		// Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
		// MPeriod.testPeriodOpen(getCtx(), DateTrx, MDocType.DOCBASETYPE_ARCreditMemo,
		// getAD_Org_ID());
		ArrayList bpInfoList = getRecord(getT_ImportBusinessPartner_ID());

		if(bpInfoList.size() > 0) {
		for (int i = 0; i < bpInfoList.size(); i++) {

			int T_BusinessPartnerInfo_ID = (Integer) bpInfoList.get(i);
			X_T_BusinessPartnerInfo bpInfo = new X_T_BusinessPartnerInfo(Env.getCtx(), T_BusinessPartnerInfo_ID,
					get_TrxName());
			
			String sql =" Select C_BPartner_ID from C_BPartner where value='"+bpInfo.getValue()+"' ";
			int c_bp_ID = DB.getSQLValue(get_TrxName(), sql);
			if(c_bp_ID > 0) {
				m_processMsg = " Business Partner already exist- "+bpInfo.getValue();
				return DocAction.STATUS_Invalid;
			}
			
			/*
			 * by ayesha for checking existing same Tax & NID no in BP
			 */
			String  NID = ""+bpInfo.getPOReference();	
			
			if( NID != null &&  !NID.isEmpty() ) {
				
				NID =   NID.replaceAll("[^\\d]", "");
				NID = NID.trim();
				System.out.println("NID "+NID);
				
				if(NID.length() > 0) {
					 sql = "Select C_Bpartner_ID from C_Bpartner where POReference ='"+bpInfo.getPOReference()+"' ";
					int existingRec_ID = DB.getSQLValue(get_TrxName(), sql);
					
					if(existingRec_ID > 0) {
						
						m_processMsg = "National ID already used.- "+bpInfo.getValue();
						return DocAction.STATUS_Invalid;
					}
				}												
			}
			
			String  taxID = ""+bpInfo.getTaxID();
			
			if( taxID != null &&  !taxID.isEmpty() ) {
				
				taxID =  taxID.replaceAll("[^\\d]", "");
				taxID = taxID.trim();
				System.out.println("taxID "+taxID);
				
				if(taxID.length() > 0) {
					sql = "Select C_Bpartner_ID from C_Bpartner where taxid ='"+bpInfo.getTaxID()+"' ";
					int existingRec_ID = DB.getSQLValue(get_TrxName(), sql);
					
					if(existingRec_ID > 0) {
						
						m_processMsg = "Tax ID already used. - "+bpInfo.getValue();
						return DocAction.STATUS_Invalid;
					}
				}												
			}
			//end
			
			if(bpInfo.getC_Bank_ID() > 0 
					|| (bpInfo.getA_Street() != null && bpInfo.getA_Street().length() >1) 
					|| (bpInfo.getAccountNo() != null && bpInfo.getAccountNo().length() >1)
					|| (bpInfo.getRoutingNo() != null && bpInfo.getRoutingNo().length() >1)
			) {
				if(bpInfo.getA_Name() == null) {
					m_processMsg = " Account Name of Business Partner Bank not found- "+bpInfo.getValue();
					return DocAction.STATUS_Invalid;
				}
				if(bpInfo.getA_Name().length() <1 ) {
					m_processMsg = " Account Name of Business Partner Bank not found- "+bpInfo.getValue();
					return DocAction.STATUS_Invalid;
				}
			}
		}
		}else {
			//m_processMsg ="No approved record found.";
			//return DocAction.STATUS_Invalid;
		}
		
		bpInfoList = getRecord2(getT_ImportBusinessPartner_ID());
		for (int i = 0; i < bpInfoList.size(); i++) {

			int T_BusinessPartnerInfo_ID = (Integer) bpInfoList.get(i);
			X_T_BusinessPartnerInfo bpInfo = new X_T_BusinessPartnerInfo(Env.getCtx(), T_BusinessPartnerInfo_ID,
					get_TrxName());
			
			String sql =" Select C_BPartner_ID from C_BPartner where value='"+bpInfo.getValue()+"' ";
			int c_bp_ID = DB.getSQLValue(get_TrxName(), sql);
			if(c_bp_ID > 0) {
				m_processMsg = " Business Partner already exist- "+bpInfo.getValue();
				return DocAction.STATUS_Invalid;
			}
		}
		
		if(bpInfoList.size() <= 0) {
			m_processMsg = "No record Line for Business Partner found" ;
			return DocAction.STATUS_Invalid;			
		}
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		m_justPrepared = true;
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
		// Re-Check
		if (!m_justPrepared) {
			String status = prepareIt();
			if (!DocAction.STATUS_InProgress.equals(status))
				return status;
		}

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		// Implicit Approval
		// if (!isApproved())
		// approveIt();
		log.info(toString());

		
		if(getC_BPartner_ID() <= 0) {			
			m_processMsg = "Supervisor not found";
			return DocAction.STATUS_Invalid;
		}
				
		if(getSupervisor_ID() <= 0) {			
			m_processMsg = "Supervisor user not found";
			return DocAction.STATUS_Invalid;	
		}
		

		// User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null) {
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}

		/*
		try {

			// ==============create BP if approved

			ArrayList bpInfoList = getRecord(getT_ImportBusinessPartner_ID());

			if(bpInfoList.size() >0) {
			
			for (int i = 0; i < bpInfoList.size(); i++) {

				int T_BusinessPartnerInfo_ID = (Integer) bpInfoList.get(i);
				X_T_BusinessPartnerInfo bpInfo = new X_T_BusinessPartnerInfo(Env.getCtx(), T_BusinessPartnerInfo_ID,
						get_TrxName());

				MBPartner bp = new MBPartner(Env.getCtx(), 0, get_TrxName());
				bp.setName(bpInfo.getName());
				bp.setName2(bpInfo.getName2());
				bp.setDescription(bpInfo.getDescription());
				bp.setTaxID(bpInfo.getTaxID());
				bp.setPOReference(bpInfo.getPOReference());
				bp.setbinno(bpInfo.getbinno());
				bp.setIsCustomer(bpInfo.isCustomer());
				bp.setIsVendor(bpInfo.isVendor());
				bp.setC_BP_Group_ID(bpInfo.getC_BP_Group_ID());
				bp.setValue(bpInfo.getValue());
				bp.setAD_Org_ID(0);
				//======attachment
				
				
				
				if (!bp.save()) {
					m_processMsg = "Business Partner not saved.";
					return DocAction.STATUS_Invalid;

				} else {
					
					MAttachment attachment = MAttachment.get(Env.getCtx(), X_T_BusinessPartnerInfo.Table_ID, T_BusinessPartnerInfo_ID);

					if(attachment != null && attachment.getEntries().length > 0)			
					{					
						MAttachment BPattachment = new MAttachment(Env.getCtx(), MBPartner.Table_ID, bp.get_ID(), get_TrxName());
								//MAttachment.get(Env.getCtx(), MBPartner.Table_ID, bp.get_ID());
						MAttachmentEntry[] entries = attachment.getEntries();
						for (int ii = 0; ii < entries.length; ii++)
						{
							MAttachmentEntry entry = entries[ii];
							BPattachment.addEntry(entry);
						}
						if(!BPattachment.save()) {
							m_processMsg = "Business Partner attachement not saved.";
							return DocAction.STATUS_Invalid;
						}
					}
					
					//==============

					MBPartnerLocation bploc = new MBPartnerLocation(Env.getCtx(), 0, get_TrxName());
					bploc.setC_BPartner_ID(bp.getC_BPartner_ID());
					bploc.setC_Location_ID(bpInfo.getC_Location_ID());
					bploc.setISDN(bpInfo.getISDN());
					bploc.setPhone(bpInfo.getPhone());
					bploc.setPhone2(bpInfo.getPhone2());
					bploc.setC_SalesRegion_ID(bpInfo.getC_SalesRegion_ID());
					
					//================
					String loc ="";
					
					if(bpInfo.getC_Location().getAddress1() != null)
						loc =""+bpInfo.getC_Location().getAddress1();					
					if(bpInfo.getC_Location().getAddress2() != null ) {
						if( loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getAddress2();
						else
							loc =""+bpInfo.getC_Location().getAddress2();
					}
					if(bpInfo.getC_Location().getAddress3() != null ) {
						if( loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getAddress3();
						else
							loc =""+bpInfo.getC_Location().getAddress3();
					}
					if(bpInfo.getC_Location().getAddress4() != null ) {
						if( loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getAddress4();
						else
							loc =""+bpInfo.getC_Location().getAddress4();
					}
					if(bpInfo.getC_Location().getCity() != null ) {
						if( loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getCity();
						else
							loc =""+bpInfo.getC_Location().getCity();
					}
					if(bpInfo.getC_Location().getC_Region_ID() > 0  ) {
						
						if( bpInfo.getC_Location().getC_Region().getName()  != null && loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getC_Region().getName();
						else
							loc =""+bpInfo.getC_Location().getC_Region().getName();
					}
					
					bploc.setName(loc);
					//=======================
					
					if (!bploc.save()) {
						m_processMsg = "Business Partner Location not saved.";
						return DocAction.STATUS_Invalid;
					}

					if(bpInfo.getC_Bank_ID() > 0 
							|| (bpInfo.getA_Street() != null && bpInfo.getA_Street().length() >1) 
							|| (bpInfo.getAccountNo() != null && bpInfo.getAccountNo().length() >1)
							|| (bpInfo.getRoutingNo() != null && bpInfo.getRoutingNo().length() >1)
					) {
						if(bpInfo.getA_Name() == null) {
							m_processMsg = " Account Name of Business Partner Location not found";
							return DocAction.STATUS_Invalid;
						}
						if(bpInfo.getA_Name().length() <1 ) {
							m_processMsg = " Account Name of Business Partner Location not found";
							return DocAction.STATUS_Invalid;
						}
					}
					
					if(bpInfo.getC_Bank_ID() > 0 && bpInfo.getA_Name() != null) {
						MBPBankAccount bpBank = new MBPBankAccount(Env.getCtx(), 0, get_TrxName());
						bpBank.setC_BPartner_ID(bp.getC_BPartner_ID());
						bpBank.setC_Bank_ID(bpInfo.getC_Bank_ID());
						bpBank.setA_Name(bpInfo.getA_Name());
						bpBank.setA_Street(bpInfo.getA_Street());
						bpBank.setAccountNo(bpInfo.getAccountNo());
						bpBank.setRoutingNo(bpInfo.getRoutingNo());
						bpBank.setIsACH(true);
						if (!bpBank.save()) {
							m_processMsg = "Business Partner Bank not saved.";
							return DocAction.STATUS_Invalid;
						}
					}
					//==============shed info 
					ArrayList bpShedInfoList = getShedRecord(T_BusinessPartnerInfo_ID);
					if(bpShedInfoList.size() >0) {
						for (int j = 0; j < bpShedInfoList.size(); j++) {
							
							int r_ID = (Integer) bpShedInfoList.get(j);
							X_T_BusinessPartnerShedInfo bpShedInfo = new X_T_BusinessPartnerShedInfo(Env.getCtx(), r_ID,
									get_TrxName());
							
							X_T_CBF_Shed bpShed = new X_T_CBF_Shed(Env.getCtx(), 0, get_TrxName());
							bpShed.setC_BPartner_ID(bp.getC_BPartner_ID());
							bpShed.setDescription(bpShedInfo.getDescription());
							bpShed.setLength(bpShedInfo.getLength());
							bpShed.setWidth(bpShedInfo.getWidth());
							bpShed.setfarmsize(bpShedInfo.getfarmsize());
							bpShed.setValue(bp.getValue());
							bpShed.setshedno(bpShedInfo.getshedno());
							
							if (!bpShed.save()) {
								m_processMsg = "Business Partner Shed not saved.";
								return DocAction.STATUS_Invalid;
							}
							
						}
					}
					
					///end
					
				}

				bpInfo.setC_BPartner_ID(bp.getC_BPartner_ID());
				if (!bpInfo.save()) {
					m_processMsg = "Business Partner not updated in import table.";
					return DocAction.STATUS_Invalid;
				}
			}
			}else {
				m_processMsg ="No approved record found.";
				return DocAction.STATUS_Invalid;
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
			m_processMsg = ""+e.getMessage();
			return DocAction.STATUS_Invalid;
		}
		*/

		//
		setProcessed(true);
		setDocAction(ACTION_Close);
		return DocAction.STATUS_Completed;
	}

	private ArrayList getRecord(int record_ID) {

		ArrayList data = new ArrayList();
		String sql = "select T_BusinessPartnerInfo_ID from T_BusinessPartnerInfo "
				+ " where T_ImportBusinessPartner_ID =  " + record_ID 
				+ " and isApproved= 'Y' "
				+ " and isactive='Y' ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				data.add(rs.getInt(1));
			}

		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;
	}
	
	private ArrayList getRecord2(int record_ID) {

		ArrayList data = new ArrayList();
		String sql = "select T_BusinessPartnerInfo_ID from T_BusinessPartnerInfo "
				+ " where T_ImportBusinessPartner_ID =  " + record_ID 
				//+ " and isApproved= 'Y' "
				+ " and isactive='Y' ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				data.add(rs.getInt(1));
			}

		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;
	}

	
	private ArrayList getShedRecord(int record_ID) {

		ArrayList data = new ArrayList();
		String sql = "select T_BusinessPartnerShedInfo_ID from T_BusinessPartnerShedInfo "
				+ " where T_BusinessPartnerInfo_ID =  " + record_ID 
				+ " and  farmsize > 0  "
				+ " and isactive='Y' ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				data.add(rs.getInt(1));
			}

		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;
	}

	@Override
	public boolean voidIt() {

		log.info("voidIt - " + toString());
		// Before Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_VOID);
		if (m_processMsg != null)
			return false;

		if (!closeIt())
			return false;

		// After Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;

		return true;

	}

	@Override
	public boolean closeIt() {
		log.info("closeIt - " + toString());
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;

		// After Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;

		return true;
	}

	@Override
	public boolean reverseCorrectIt() {
		log.info("reverseCorrectIt - " + toString());
		// Before reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		// After reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		return false;
	}

	@Override
	public boolean reverseAccrualIt() {
		log.info("reverseAccrualIt - " + toString());
		// Before reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		// After reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		return false;
	}

	@Override
	public boolean reActivateIt() {
		log.info("reActivateIt - " + toString());
		// Before reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REACTIVATE);
		if (m_processMsg != null)
			return false;

		// setProcessed(false);
		if (!reverseCorrectIt())
			return false;

		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;

		return true;
	}

	@Override
	public String getSummary() {
		StringBuffer sb = new StringBuffer();
		sb.append(getDocumentNo());
		// - User
		sb.append(" - ").append(getUserName());
		// - Description

		return sb.toString();
	}

	@Override
	public String getDocumentInfo() {
		return Msg.getElement(getCtx(), "T_ImportBusinessPartner_ID") + " " + getDocumentNo();
	}

	@Override
	public String getProcessMsg() {
		return m_processMsg;
	}

	@Override
	public int getDoc_User_ID() {
		return getAD_User_ID();
	}

	@Override
	public int getC_Currency_ID() {
		return 322;
	}

	@Override
	public BigDecimal getApprovalAmt() {
		return (new BigDecimal(100));
	}

	@Override
	public File createPDF() {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * String Representation
	 * 
	 * @return info
	 */
	public String toString() {
		StringBuffer sb = new StringBuffer("MImportBusinessPartner[");
		sb.append(get_ID()).append("-").append(getDocumentNo()).append(",Status=").append(getDocStatus())
				.append(",Action=").append(getDocAction()).append("]");
		return sb.toString();
	} // toString

	/**
	 * Before Save
	 * 
	 * @param newRecord new
	 * @return true
	 */
	protected boolean beforeSave(boolean newRecord) {
		
		if(getDocStatus().equals("DR")) {
			
			/*
			if(getC_BPartner_ID() <= 0) {
				
				log.saveError("", "Supervisor not found");
				return false;
			}
			
			int supervisor_ID = getsupervisor_ID(getC_BPartner_ID());
			if(supervisor_ID > 0) {
				setSupervisor_ID(supervisor_ID);
			}
			
			if(getSupervisor_ID() <= 0) {
				
				log.saveError("", "Supervisor user not found");
				return false;
			}
			*/
			
		}else {
			if(!newRecord && is_ValueChanged(COLUMNNAME_C_BPartner_ID)
					 && (getDocStatus().equals("IP") || getDocStatus().equals("CO") ) 
					 ) {
				
				log.saveError("", "Supervisor cann't be changed");
				return false;
			}
		}
		
		return true;
	} // beforeSave

	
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
		return DOCSTATUS_Completed.equals(ds) || DOCSTATUS_Closed.equals(ds) || DOCSTATUS_Reversed.equals(ds);
	} // isComplete

	/*
	private int getSupervisor_ID(){
		int supervisor_ID=0; 
		String sql = "SELECT supervisor_ID FROM T_DocWiseSupervisor "
				+ " WHERE AD_User_ID= "+getCreatedBy()
				+ " AND C_Doctype_ID="+getC_DocType_ID()
				+" and isactive ='Y' "
				+"";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				supervisor_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return supervisor_ID;
	}
	*/
	
	private int getsupervisor_ID(int C_Bpartner_ID) {

		int  User_ID =0;
		String sql =" select usr.AD_User_ID "+
				 "		from AD_User usr " + 
				"		join C_Bpartner bp on(usr.C_Bpartner_ID = bp.C_Bpartner_ID) " + 
				"		where usr.C_Bpartner_ID = " + C_Bpartner_ID+ " " +
				" 		and usr.isActive='Y'  and bp.isActive ='Y' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				User_ID =rs.getInt(1);
			}
			rs.close();
			pstmt.close();
			

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			
		}
		return User_ID;
	
	}
	
}
