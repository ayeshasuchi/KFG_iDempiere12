package org.sysnova.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.compiere.model.MBPBankAccount;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
import org.compiere.process.SvrProcess;
import org.sysnova.model.MBPartnerExt;
import org.sysnova.model.X_T_BP_TaxReturn;
import org.sysnova.model.X_T_BusinessPartnerInfo;
import org.sysnova.model.X_T_BusinessPartnerShedInfo;
import org.sysnova.model.X_T_CBF_Shed;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class CreateBPfromApprovedDoc extends SvrProcess{

	
	@Override
	protected void prepare() {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected String doIt() throws Exception {
		
		boolean isCommit = true;
		String m_processMsg ="";
		
		int T_ImportBusinessPartner_ID =getRecord_ID();
		
		if(T_ImportBusinessPartner_ID <= 0) {
			throw new AdempiereException("T_ImportBusinessPartner_ID not found");

		}
		
		// ==============create BP if approved

		ArrayList bpInfoList = getRecord(T_ImportBusinessPartner_ID);

		if(bpInfoList.size() >0) {
		
		for (int i = 0; i < bpInfoList.size(); i++) {

			int T_BusinessPartnerInfo_ID = (Integer) bpInfoList.get(i);
			X_T_BusinessPartnerInfo bpInfo = new X_T_BusinessPartnerInfo(Env.getCtx(), T_BusinessPartnerInfo_ID,
					get_TrxName());
			
			String sql =" Select C_BPartner_ID from C_BPartner where value='"+bpInfo.getValue()+"' ";
			int c_bp_ID = DB.getSQLValue(get_TrxName(), sql);
			if(c_bp_ID > 0) {
				m_processMsg = " Business Partner already exist- "+bpInfo.getValue();
				throw new AdempiereException(m_processMsg);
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
						throw new AdempiereException(m_processMsg);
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
						throw new AdempiereException(m_processMsg);
					}
				}												
			}
			//end

			MBPartnerExt bp = new MBPartnerExt(Env.getCtx(), 0, get_TrxName());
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
				throw new AdempiereException(m_processMsg);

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
						throw new AdempiereException(m_processMsg);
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
				/*
				if(bpInfo.getC_Location().getC_Country() != null ) {
					if( loc.length() > 1 )
						loc =loc+" , "+bpInfo.getC_Location().getC_Country();
					else
						loc =""+bpInfo.getC_Location().getC_Country();
				}
				*/
				bploc.setName(loc);
				//=======================
				
				if (!bploc.save()) {
					m_processMsg = "Business Partner Location not saved.";
					throw new AdempiereException(m_processMsg);
				}

				if(bpInfo.getC_Bank_ID() > 0 
						|| (bpInfo.getA_Street() != null && bpInfo.getA_Street().length() >1) 
						|| (bpInfo.getAccountNo() != null && bpInfo.getAccountNo().length() >1)
						|| (bpInfo.getRoutingNo() != null && bpInfo.getRoutingNo().length() >1)
				) {
					if(bpInfo.getA_Name() == null) {
						m_processMsg = " Account Name of Business Partner Location not found";
						throw new AdempiereException(m_processMsg);
					}
					if(bpInfo.getA_Name().length() <1 ) {
						m_processMsg = " Account Name of Business Partner Location not found";
						throw new AdempiereException(m_processMsg);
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
						throw new AdempiereException(m_processMsg);
					}
				}
				if(bpInfo.getassessmentyear()!=null) {
					X_T_BP_TaxReturn bpTax = new X_T_BP_TaxReturn(Env.getCtx(), 0, get_TrxName());
					bpTax.setFinancial_Year(bpInfo.getassessmentyear());
					bpTax.setIsSubmitted(bpInfo.isSubmitted());
					bpTax.setC_BPartner_ID(bp.getC_BPartner_ID());
					if (!bpTax.save()) {
						m_processMsg = "Business Partner Tax Return  not saved.";
						throw new AdempiereException(m_processMsg);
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
						bpShed.setAD_Org_ID(bpShedInfo.getAD_Org_ID());
						
						/*
						 * by ayesha @20jun2023 for Line officer in import BP
						 */
						bpShed.setLineOfficer_ID(bpShedInfo.getLineOfficer_ID());
						//end
						
						if (!bpShed.save()) {
							m_processMsg = "Business Partner Shed not saved.";
							throw new AdempiereException(m_processMsg);
						}
						
					}
				}
				
				///end
				/*
				if(bpInfo.getfarmsize().compareTo(Env.ZERO) == 1) {
					X_T_CBF_Shed bpShed = new X_T_CBF_Shed(Env.getCtx(), 0, get_TrxName());
					bpShed.setC_BPartner_ID(bp.getC_BPartner_ID());
					bpShed.setDescription(bpInfo.getDescription2());
					bpShed.setLength(bpInfo.getLength());
					bpShed.setWidth(bpInfo.getWidth());
					bpShed.setfarmsize(bpInfo.getfarmsize());
					bpShed.setValue(bp.getValue());
					
					if (!bpShed.save()) {
						m_processMsg = "Business Partner Shed not saved.";
						return DocAction.STATUS_Invalid;
					}
				}
				*/
			}

			bpInfo.setC_BPartner_ID(bp.getC_BPartner_ID());
			bpInfo.setI_IsImported(true);
			
			if (!bpInfo.save()) {
				m_processMsg = "Business Partner not updated in import table.";
				throw new AdempiereException(m_processMsg);
			}
		}
		}else {
			m_processMsg ="No approved record found.";
			throw new AdempiereException(m_processMsg);
		}
	
		
		
		if(isCommit) {
			return "Successfully BP Created";
		}else {
			throw new AdempiereException(m_processMsg);
		}
			
	}
	
	private ArrayList getRecord(int record_ID) {

		ArrayList data = new ArrayList();
		String sql = "select T_BusinessPartnerInfo_ID from T_BusinessPartnerInfo "
				+ " where T_ImportBusinessPartner_ID =  " + record_ID 
				+ " and isApproved= 'Y' and I_IsImported ='N' "
				+ "and isactive='Y' ";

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
				+ "and isactive='Y' ";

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


}
