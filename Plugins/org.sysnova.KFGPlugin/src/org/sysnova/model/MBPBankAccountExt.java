package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MBPBankAccount;
import org.compiere.util.DB;
import org.compiere.util.Msg;

public class MBPBankAccountExt extends MBPBankAccount{

	public MBPBankAccountExt(Properties ctx, int C_BP_BankAccount_ID, String trxName) {
		super(ctx, C_BP_BankAccount_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	public MBPBankAccountExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) 
	{
		super.beforeSave(newRecord);
		
		/*
		 * by ayesha @11Feb2024@ stop double entry of bank acct for employee
		 */
		if(getC_BPartner_ID() > 0) {
			String sql1 = "Select coalesce(HR_Employee_ID,0) from HR_Employee where C_Bpartner_ID = "+getC_BPartner_ID();
			int emp_ID = DB.getSQLValue(get_TrxName(), sql1);
			
			if(emp_ID > 0) { // for only employee
				
				setA_Name(getC_BPartner().getName());
				
				if(getC_Bank_ID() <= 0) {
					log.saveError("Error", Msg.getMsg(getCtx(), "No Bank Found."));
					return false;
				}
				
				int C_BP_BankAccount_ID =0;
				if(newRecord) {
					sql1="";
					sql1 = "Select coalesce(C_BP_BankAccount_ID,0) from C_BP_BankAccount where C_Bpartner_ID = "+getC_BPartner_ID()
						+" and isActive ='Y' ";
					C_BP_BankAccount_ID = DB.getSQLValue(get_TrxName(), sql1);
					if(C_BP_BankAccount_ID > 0) {
						log.saveError("Error", Msg.getMsg(getCtx(), "Active Bank Account already exists."));
						return false;
					}
				}
				
				sql1 = "Select coalesce(C_BP_BankAccount_ID,0) from C_BP_BankAccount cbp "
						+ "	join hr_employee emp on (emp.C_Bpartner_ID =  cbp.C_Bpartner_ID )"
						+ " where cbp.AccountNo = '" + getAccountNo() + "' "
						+ " and cbp.c_bank_id = "+getC_Bank_ID() 
						+ " and cbp.C_BP_BankAccount_ID != "+ getC_BP_BankAccount_ID() 
						+ " and cbp.isActive ='Y' and emp.isActive='Y' ";
				C_BP_BankAccount_ID = DB.getSQLValue(get_TrxName(), sql1);
				if(C_BP_BankAccount_ID > 0) {
					log.saveError("Error", Msg.getMsg(getCtx(), "Account No already exists."));
					return false;
				}
				
			}
		}
		
		//end
		
		return true;
	}

}
