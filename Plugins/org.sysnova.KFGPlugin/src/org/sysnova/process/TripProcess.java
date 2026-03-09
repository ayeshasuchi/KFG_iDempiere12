package org.compiere.process;
//org.eevolution.process.HREvaluationProcess


import org.compiere.model.MAnalysis;
import org.compiere.model.MTripExpence;
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;




/**
 *	Analysis Processing
 *	
 *  @author Rifat@ Sysnova
 */


public class TripProcess  extends SvrProcess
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
		
		//MTripExpence ev = new MTripExpence(Env.getCtx(),getRecord_ID(),get_TrxName());
		   
		//
		
		sql = "SELECT COUNT(*) FROM T_TripExpence where T_TripExpence_ID="+getRecord_ID();
		count2 =DB.getSQLValue(get_TrxName(), sql);
		//Code Blocked for Complete if  LT_AnalysisLine number not equle LT_labTESTline
		if(count2>0)
		{
			
			try{
				sql = "UPDATE T_TripExpence SET Processed='Y',DocStatus='CO'" +
						" WHERE T_TripExpence_ID = "+getRecord_ID();
				no = DB.executeUpdate(sql.toString(), get_TrxName());  
				}
				catch (Exception e) {
					// TODO: handle exception
				}
			
		}
		else
		{
			return PROCESS_STATUS_FAIL;
		}
		return PROCESS_STATUS_SUCCESS;
	}  
}	
		
	