package org.eevolution.process;

import org.compiere.process.SvrProcess;
import org.compiere.util.DB;

public class CompleteMedicalBill extends SvrProcess{

	@Override
	protected void prepare() {
		// TODO Auto-generated method stub
		
	}
	  
	String smg="";
	
	@Override
	protected String doIt() throws Exception {
	int	record_id=getRecord_ID();
	String sql="select c_invoice_id from  T_CSRLine where T_CSR_ID="+getRecord_ID()+"";
	int c_invoice_id=DB.getSQLValue(get_TrxName(), sql);
	if(c_invoice_id<=0)
	{
		return "No Invoice Entry in Bill line";
	}
	String sqlupdate = "UPDATE T_CSR SET Processed='Y' WHERE T_CSR_ID="+getRecord_ID()+"";
    DB.executeUpdateEx(sqlupdate, get_TrxName());
	return "";
	}

}
