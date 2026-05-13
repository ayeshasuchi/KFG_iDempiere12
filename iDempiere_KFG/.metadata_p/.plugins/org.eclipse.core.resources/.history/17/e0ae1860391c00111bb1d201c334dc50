package org.compiere.process;
//org.eevolution.process.HREvaluationProcess


import org.compiere.model.MAnalysis;
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;




/**
 *	Analysis Processing
 *	
 *  @author Rifat@ Sysnova
 */


public class AnalysisProcess  extends SvrProcess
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
		
		MAnalysis ev = new MAnalysis(Env.getCtx(),getRecord_ID(),get_TrxName());
		ev.setProcessed(true);
		ev.setProcessing(true);
		ev.save();    
		//
		
		sql = "SELECT COUNT(*) FROM LT_labTESTline where LT_labTESTline.LT_labTEST_ID IN (SELECT LT_labTEST_ID FROM LT_Analysis where LT_Analysis.LT_Analysis_ID="+getRecord_ID()+")";
		count1 =DB.getSQLValue(get_TrxName(), sql);
		
		sql = "SELECT COUNT(*) FROM LT_AnalysisLine where LT_Analysis_ID="+getRecord_ID();
		count2 =DB.getSQLValue(get_TrxName(), sql);
		//Code Blocked for Complete if  LT_AnalysisLine number not equle LT_labTESTline
		if((count1==count2)||(count1!=count2))
		{
			
			sql = "UPDATE LT_Analysis SET Processed='Y' WHERE LT_Analysis_ID = "+getRecord_ID();
			no = DB.executeUpdate(sql.toString(), null); 
			try{
				sql = "UPDATE LT_Analysisline SET Processed='Y' WHERE LT_Analysis_ID = "+getRecord_ID();
				no = DB.executeUpdate(sql.toString(), null);  
				}
				catch (Exception e) {
					// TODO: handle exception
				}
			
		}
		else
		{
			return PROCESS_STATUS_FAIL;
		}
        
		//sql = "UPDATE HR_Objectives SET Processed='Y' WHERE HR_PerformanceEvaluation_ID = "+getRecord_ID();
		//no = DB.executeUpdate(sql.toString(), null);   
		ev = null; 
		return PROCESS_STATUS_SUCCESS;
	}  
}	
		
	