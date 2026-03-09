package org.compiere.process;
//org.eevolution.process.HREvaluationProcess

import org.compiere.model.MTripExpence;
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;




/**
 *	Analysis Processing
 *	
 *  @author Rifat@ Sysnova
 */


public class VehicleVoid  extends SvrProcess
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

		sql = "SELECT COUNT(*) FROM Vehicle_Trip where Vehicle_Trip_ID="+getRecord_ID();
		count2 =DB.getSQLValue(get_TrxName(), sql);
		if(count2>0)
		{
			try{
				sql = "UPDATE Vehicle_Trip SET DocStatus='VO'" +
						" WHERE Vehicle_Trip_ID = "+getRecord_ID();
				no = DB.executeUpdate(sql.toString(), get_TrxName());  
				}
				catch (Exception e) {
					// TODO: handle exception
					return PROCESS_STATUS_FAIL;
				}
			try{
				sql = "UPDATE T_TripExpence SET DocStatus='VO'" +
						" WHERE Vehicle_Trip_ID = "+getRecord_ID();
				no = DB.executeUpdate(sql.toString(), get_TrxName());  
				}
				catch (Exception e) {
					// TODO: handle exception
					return PROCESS_STATUS_FAIL;
				}
		}
		else
		{
			return PROCESS_STATUS_FAIL;
		}
		return PROCESS_STATUS_SUCCESS;
	}  
}	
		
	