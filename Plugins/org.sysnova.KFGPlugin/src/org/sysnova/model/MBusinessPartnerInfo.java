package org.compiere.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.util.DB;

/*
 * by ayesha  
 */

public class MBusinessPartnerInfo extends X_T_BusinessPartnerInfo{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MBusinessPartnerInfo(Properties ctx, int T_BusinessPartnerInfo_ID, String trxName) {
		super(ctx, T_BusinessPartnerInfo_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MBusinessPartnerInfo(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	/**
	 * Before Save
	 * 
	 * @param newRecord new
	 * @return true
	 */
	protected boolean beforeSave(boolean newRecord) {
		
		String  NID = ""+getPOReference();	
		
		if( NID != null &&  !NID.isEmpty() ) {
			
			NID =   NID.replaceAll("[^\\d]", "");
			NID = NID.trim();
			System.out.println("NID "+NID);
			
			if(NID.length() > 0) {
				String sql = "Select C_Bpartner_ID from C_Bpartner where POReference ='"+getPOReference()+"' ";
				int existingRec_ID = DB.getSQLValue(get_TrxName(), sql);
				
				if(existingRec_ID > 0) {
					log.saveError("", "National ID already used.");
					return false;
				}
			}												
		}
		
		String  taxID = ""+getTaxID();
		
		if( taxID != null &&  !taxID.isEmpty() ) {
			
			taxID =  taxID.replaceAll("[^\\d]", "");
			taxID = taxID.trim();
			System.out.println("taxID "+taxID);
			
			if(taxID.length() > 0) {
				String sql = "Select C_Bpartner_ID from C_Bpartner where taxid ='"+getTaxID()+"' ";
				int existingRec_ID = DB.getSQLValue(get_TrxName(), sql);
				
				if(existingRec_ID > 0) {
					log.saveError("", "Tax ID already used.");
					return false;
				}
			}												
		}
		
		
		return true;
	} // beforeSave

	
}
