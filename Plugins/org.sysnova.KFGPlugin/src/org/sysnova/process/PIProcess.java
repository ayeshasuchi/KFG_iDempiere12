package org.compiere.process;
//org.eevolution.process.HREvaluationProcess

import org.compiere.model.X_T_Inv;
import org.compiere.model.X_T_ProformaInvoice;
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;



/**
 *	SampleRegistration Processing
 *	
 *  @author Rifat@ Sysnova
 */

public class PIProcess  extends SvrProcess
{

	public static final String PROCESS_STATUS_SUCCESS = "OK";
	public static final String PROCESS_STATUS_FAIL = "@Error@";
		
	private String sql = "";
	

	private int no = 0;

	
	/**
	 * 	Prepare
	 */
	
	
	protected void prepare ()
	{
		
	}

	@Override
	protected String doIt() throws Exception {
		X_T_ProformaInvoice ev = new X_T_ProformaInvoice(Env.getCtx(),getRecord_ID(),get_TrxName());
		if(ev.getC_Currency_ID()<1){
			ev = null; 
			throw new Exception ("select Currency Field");
		}
		ev.setProcessed(true);
		ev.setProcessing(true);  
		if(!ev.save()){
			ev = null; 
			throw new Exception ("Cannot Processed. Try Again Later ");
		}
		ev = null; 
		return PROCESS_STATUS_SUCCESS;
	}  
}	
		
	
