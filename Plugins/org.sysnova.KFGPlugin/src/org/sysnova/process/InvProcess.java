package org.compiere.process;
//org.eevolution.process.HREvaluationProcess

import org.compiere.model.X_T_Inv;
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;



/**
 *	SampleRegistration Processing
 *	
 *  @author Rifat@ Sysnova
 */

public class InvProcess  extends SvrProcess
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
		
		X_T_Inv ev = new X_T_Inv(Env.getCtx(),getRecord_ID(),get_TrxName());
		ev.setProcessed(true);
		ev.setProcessing(true);  
		if(!ev.save()){
			ev = null; 
			throw new Exception ("Cannot Processed. Try Again Later ");
			
		}
		
		sql = "UPDATE T_InvLine SET Processed='Y' WHERE T_Inv_ID = "+getRecord_ID();
		try{
			no = DB.executeUpdate(sql.toString(), get_TrxName());  
		}
		catch (Exception e) {
			ev = null; 
			throw new Exception ("Cannot Processed. Try Again Later ");
		}
		if(no<1){
			ev = null; 
			throw new Exception (" No Shipment Details Line Updated.");
		}
		ev = null; 
		return PROCESS_STATUS_SUCCESS;
	}  
}	
		
	
