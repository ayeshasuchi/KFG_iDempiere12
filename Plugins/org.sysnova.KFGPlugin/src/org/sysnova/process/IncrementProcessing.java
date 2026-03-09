package org.eevolution.process;


import java.math.BigDecimal;
import java.util.logging.Level;

import org.compiere.model.MPInstance;
import org.compiere.model.MProcess;
import org.compiere.process.ProcessInfo;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.Env;
import org.compiere.util.Trx;

/**
 *  @author  Debo & Muntasim Sysnova
 *  @Date 02 Aug 10
 */

public class IncrementProcessing  extends SvrProcess
{
	/**
	 * 	Prepare
	 */
	
	private int		p_startNumber;
	private int		p_endNumber;
	private int saveCount=0;
	
	protected void prepare ()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("StartNumber"))
				p_startNumber = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("EndNumber"))
				p_endNumber = ((BigDecimal)para[i].getParameter()).intValue();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}

	@Override
	protected String doIt() throws Exception 
	{
		int AD_Proces_ID = 1000063;
		int Record_ID=0;
		String parameterName="";
		//int count=0;
		for(int i=p_startNumber;i<=p_endNumber;i++)
		{
			Record_ID=i;
			run_process(AD_Proces_ID,Record_ID,parameterName);
			//count++;
		}
		//return "Total Processed :"+count;
		return "Total Processed :"+saveCount;
	}
	
//	private void run_process (int AD_Proces_ID,int Record_ID,String parameterName) throws Exception 
//	{
//		//  Prepare Process
//		String trxName="IncProc";
//		Trx trx = Trx.get(trxName, false);
//		System.out.println("AD_Proces_ID::"+AD_Proces_ID);
//		//Prepare Process instance
//		MPInstance instance = new MPInstance(Env.getCtx(), AD_Proces_ID, Record_ID);
//		if (!instance.save())
//		{
//			//return false;
//		}
//		//Prepare Process ProcessInfo
//		ProcessInfo pi = new ProcessInfo ("HRHistoryProcessing", AD_Proces_ID);
//		pi.setAD_PInstance_ID (instance.getAD_PInstance_ID());
//		pi.setAD_User_ID (Env.getAD_User_ID(Env.getCtx()));
//		pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
//		pi.setRecord_ID(Record_ID);
//		
//		//Prepare Process MPInstance Parameters
//		MPInstancePara ip = new MPInstancePara(instance, 10);
//		if (!ip.save())
//		{
//			String msg = "No Parameter added";  //  not translated
//			log.log(Level.SEVERE, msg);
//			//return false;
//		}
//		//	Execute Process
//		ProcessCtl worker = new ProcessCtl(null, 0, pi, trx);
//		worker.start();    //complete tasks in unlockUI
//	}	//	run_process
	
	//03 Aug 10
	private void run_process (int AD_Proces_ID,int Record_ID,String parameterName) throws Exception 
	{
		String trxName="IncProc";
		Trx trx = Trx.get(trxName, false);
		MProcess mProcess=new MProcess(Env.getCtx(), AD_Proces_ID, trxName);
//		//Prepare Process instance
		MPInstance instance = new MPInstance(Env.getCtx(), AD_Proces_ID, Record_ID);
		if (!instance.save())
		{
			//return false;
		}
//		//Prepare Process ProcessInfo
		ProcessInfo pi = new ProcessInfo ("HRHistoryProcessing", AD_Proces_ID);
		pi.setAD_PInstance_ID (instance.getAD_PInstance_ID());
		pi.setAD_User_ID (Env.getAD_User_ID(Env.getCtx()));
		pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		pi.setRecord_ID(Record_ID);
		mProcess.processIt(pi,trx);
		if(mProcess.save())
		{
			saveCount++;
		}
	}
}
