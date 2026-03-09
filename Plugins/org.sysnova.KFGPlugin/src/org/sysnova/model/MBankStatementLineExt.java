package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MBankStatementLine;

public class MBankStatementLineExt extends MBankStatementLine{

	public MBankStatementLineExt(Properties ctx, int C_BankStatementLine_ID, String trxName) {
		super(ctx, C_BankStatementLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}
	
	public MBankStatementLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave (boolean newRecord)
	{
		super.beforeSave(newRecord);
		
		////shyamal on 24-01-2017: line date should be Header Date
		setDateAcct(getParent().getStatementDate());
		setStatementLineDate(getParent().getStatementDate());
		setValutaDate(getParent().getStatementDate());
		///end 
		 		
		return true;
	}

}
