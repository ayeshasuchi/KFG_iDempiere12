package org.eevolution.process;

import org.eevolution.model.X_HR_LoanApplication;
import org.compiere.process.SvrProcess;

public class LoanApplicationProcess extends SvrProcess{

	@Override
	protected void prepare() {
		// TODO Auto-generated method stub
	}

	String msg="Completed";

	@Override
	protected String doIt() throws Exception {
		X_HR_LoanApplication ti=new X_HR_LoanApplication(getCtx(), getRecord_ID(), get_TrxName());
		if(ti.isProcessed())
		{
			msg="Already Processed";
		}
		else
		{
			ti.setProcessed(true);
			ti.saveEx();
		}
		return msg;
	}

}
