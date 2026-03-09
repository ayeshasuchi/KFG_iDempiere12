package org.eevolution.process; 
 	
import java.util.logging.Level; 
import org.compiere.model.MPInstance;
import org.compiere.model.MProcess;
import org.compiere.process.DocAction;
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Trx;
import org.eevolution.model.MHRProcess;
import org.eevolution.model.X_HR_Period; 
 	
public class PayrollProcessing_Increment_Arrear extends SvrProcess 
{ 
        public static final String PARAM_HR_Process_ID = "HR_Process_ID"; 
        Trx trx = null;

        /** Payroll Process */ 
        private int                     m_HR_Process_ID;
         
        @Override 
        protected void prepare() 
        { 
            for (ProcessInfoParameter para : getParameter()) 
            { 
                String name = para.getParameterName(); 
                if (para.getParameter() == null) 
                { 
                        log.fine("Null Parameter: " + name); 
                } 
                else if (name.equals(PARAM_HR_Process_ID)) 
                { 
                        m_HR_Process_ID = para.getParameterAsInt(); 
                } 
                else 
                { 
                        log.log(Level.SEVERE, "Unknown Parameter: " + name); 
                } 
            } 
        } 
         
        @Override 
        protected String doIt() throws Exception  
        {
    		///Stop synchronous payroll processing by Shyamal
        	MPInstance instance = new MPInstance(getCtx(), getAD_PInstance_ID(), null);
        	MProcess    p = new MProcess(getCtx(), instance.getAD_Process_ID(), null);
    		if(p.getValue().equals("HR_PayrollProcessing")){
    			String sql="select count(isprocessing) from AD_PInstance where AD_Process_ID="+p.getAD_Process_ID()+" and isprocessing='Y'";
    			int isRunning=DB.getSQLValue(null,sql);
    			if(isRunning>1){
    				return "This process (HR_PayrollProcessing) is being running by other user. please wait to finish the running process...";
    			}
    		}
           
            MHRProcess process = new MHRProcess(getCtx(), m_HR_Process_ID, get_TrxName());
            long start = System.currentTimeMillis();    
              if(process.isTest())
              {
            	  return "PROCESS IS IN TEST MODE, NO CALCULATION DONE";
              }
             //Increment Processing
            try{
              	 KFG_IncrementCalculation_Testing process1 = new KFG_IncrementCalculation_Testing(getCtx(), m_HR_Process_ID, get_TrxName());
	             process1.prepareIt();  
             	}  // check transaction is active or not
            catch(Exception ee)
        	  {
        	  }
            finally {
            	finalizaAttendanceRecord(process);
            	completeProcess(process);
			}
             return "@Processed@ " + process.getName() +" - "+(System.currentTimeMillis()-start) + " ms";           
         }
    	int finalizaAttendanceRecord(MHRProcess process)
       	{
       		int no = 0;
       		String sql = "UPDATE HR_Attendance" +
       					 " SET Processed = 'Y'" +
       					 " WHERE AD_Client_ID = "+getAD_Client_ID() + 
       					 " AND HR_Period_ID = "+process.getHR_Period_ID() +
       					 " AND AD_Org_ID = "+process.getAD_Org_ID();
       		
       		no = DB.executeUpdate(sql, get_TrxName() );
       		return no;
       	}
    	
    	  public void completeProcess(MHRProcess process) 
    	    {
    		   	X_HR_Period period = new X_HR_Period(getCtx(),process.getHR_Period_ID(),get_TrxName());
    	    	period.setProcessed(true);
    	    	period.save();
    	    	process.setProcessed(true);	
    	    	process.setDocStatus("CO");
    	    	process.setDocAction("CL");
    	    	process.save();
    	    }
    	    
}