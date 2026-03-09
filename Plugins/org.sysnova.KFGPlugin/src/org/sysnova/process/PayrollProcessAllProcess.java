package org.eevolution.process; 
//org.eevolution.process.PayrollProcessAllProcess

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level; 
import org.adempiere.exceptions.AdempiereException; 
import org.adempiere.exceptions.FillMandatoryException; 
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.eevolution.model.MHRProcess; 
import org.eevolution.model.X_HR_Process;
 	
public class PayrollProcessAllProcess extends SvrProcess 
{ 
    public static final String PARAM_HR_Period_ID = "HR_Period_ID";
// 	public static final String PARAM_IsTest = "IsTest";

    /** Payroll Process */ 
    private int                     m_HR_Period_ID;
// 	private String                  m_isTest;
     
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
            else if (name.equals(PARAM_HR_Period_ID)) 
            { 
               m_HR_Period_ID = para.getParameterAsInt(); 
            }
//          else if (name.equals(PARAM_IsTest)) 
//          { 
//             m_isTest = para.getParameter().toString(); 
//          }
            else 
            { 
               log.log(Level.SEVERE, "Unknown Parameter: " + name); 
            } 
        } 
    } 
     
    @Override 
    protected String doIt() throws Exception 
    { 
            if (m_HR_Period_ID <= 0) 
                    throw new FillMandatoryException(PARAM_HR_Period_ID); 
            /**
             * Asad @ Sysnova
             * 10 May, 2010
             * For the selected process all the active Payroll Process to reduce human effort
             */
           long start = 0;
           int successful_process = 0;
    	   int failed_process = 0;
    	   
            String sql = "SELECT HR_Process_ID FROM HR_Process WHERE  AD_Client_ID = "+getAD_Client_ID()+
            			 " AND isActive = 'Y' AND isTest = 'N' AND Processed = 'N' " +
            			 " AND HR_Period_ID = "+m_HR_Period_ID +
            			 " AND DocStatus = '"+X_HR_Process.DOCSTATUS_Drafted+"'";
           PreparedStatement pstmt = null;
           try
           {
        	   pstmt = DB.prepareStatement (sql, get_TrxName());
        	   ResultSet rs = pstmt.executeQuery ();
        	   
        	   start = System.currentTimeMillis();
        	   while (rs.next ())
        	   {
      				int HR_Process_ID = rs.getInt("HR_Process_ID");
      			
      				if(HR_Process_ID > 0)
      				{
      					MHRProcess process = new MHRProcess(getCtx(), HR_Process_ID, get_TrxName());
      				 
    	                boolean ok = process.processIt(MHRProcess.ACTION_Complete); 
    	                process.save(); 
    	                if (!ok) 
    	                { 
    	                	failed_process += 1; 
    	                } 
    	                else
    	                {
    	                	successful_process += 1;
    	                }
      					
      				}
        	   }
        	   rs.close ();
        	   pstmt.close ();
        	   pstmt = null;
           }
           catch (Exception e)
           {
        	   log.log (Level.SEVERE, sql, e);
           }
           
           return "@Processed@ " + "Successful Process = "+successful_process+". Failed Process = "+failed_process+
           			". Total time taken to process "+(successful_process+failed_process) +
           			" Organization(s) - "+(System.currentTimeMillis()-start) + " ms"; 
    } 
}
