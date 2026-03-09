package org.compiere.process;
//org.eevolution.process.HREvaluationProcess


import org.compiere.model.MAnalysis;
import org.compiere.model.MBatchnumgeneration;
import org.compiere.model.X_T_Batch_num_generation;
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;




/**
 *	Analysis Processing
 *	
 *  @author Rifat@ Sysnova
 */


public class BatchgnerationProcess  extends SvrProcess
{

	public static final String PROCESS_STATUS_SUCCESS = "OK";
	public static final String PROCESS_STATUS_FAIL = "@Error@";
		
	private String sql = "";
	

	private int no = 0;
	int count1 = 0;
	int count2 = 0;
	//private String get_TrxName();
	
	/**
	 * 	Prepare
	 */
	
	
	protected void prepare ()
	{
		
	}



	@Override
	protected String doIt() throws Exception {
		
		X_T_Batch_num_generation ev = new X_T_Batch_num_generation(Env.getCtx(),getRecord_ID(),get_TrxName());
		ev.setProcessed(true);
		ev.setProcessing(true);
		ev.save();    
		ev = null; 
		return PROCESS_STATUS_SUCCESS;
	}  
}	
		
	