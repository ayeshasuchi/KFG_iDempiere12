package org.sysnova.process;
//org.eevolution.process.HREvaluationProcess

import org.sysnova.model.MLabTest;
import org.sysnova.model.MReceiving;
import org.sysnova.model.MSampleRegistration;
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;



/**
 *	SampleRegistration Processing
 *	
 *  @author Rifat@ Sysnova
 */

public class LabTestProcess  extends SvrProcess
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
		
		MLabTest ev = new MLabTest(Env.getCtx(),getRecord_ID(),get_TrxName());
		ev.setProcessed(true);
		ev.setProcessing(true);
		ev.save();    
		//
		sql = "UPDATE LT_LabTest SET Processed='Y' WHERE LT_LabTest_ID = "+getRecord_ID();
		no = DB.executeUpdate(sql.toString(), null);  
		try{
		sql = "UPDATE LT_LabTestline SET Processed='Y' WHERE LT_LabTest_ID = "+getRecord_ID();
		no = DB.executeUpdate(sql.toString(), null);  
		}
		catch (Exception e) {
			// TODO: handle exception
		}
		
        
		//sql = "UPDATE HR_Objectives SET Processed='Y' WHERE HR_PerformanceEvaluation_ID = "+getRecord_ID();
		//no = DB.executeUpdate(sql.toString(), null);   
		ev = null; 
		return PROCESS_STATUS_SUCCESS;
	}  
}	
		
	
