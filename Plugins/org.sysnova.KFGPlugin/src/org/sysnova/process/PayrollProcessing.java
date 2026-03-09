package org.eevolution.process; 
 	
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level; 
import org.adempiere.exceptions.AdempiereException; 
//import org.adempiere.exceptions.FillMandatoryException; 
import org.compiere.model.MPInstance;
import org.compiere.model.MProcess;
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.eevolution.model.MHRProcess;
import org.eevolution.model.X_T_HR_PFData; 
 	
public class PayrollProcessing extends SvrProcess 
{ 
        public static final String PARAM_HR_Process_ID = "HR_Process_ID"; 
        Trx trx = null;

        /** Payroll Process */ 
        private int                     m_HR_Process_ID;
        MHRProcess process = null;
         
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
    		////shyamal
    		
        	String MASSG="";
        	if(m_HR_Process_ID>0){
        	String sqlNoAttendance="select e.value from  hr_process pr join hr_employee e on(pr.hr_payroll_id = e.hr_payroll_id and e.isactive = 'Y') "+
        		" left outer join hr_attendance att on(pr.hr_period_id = att.hr_period_id and e.hr_employee_id = att.hr_employee_id and att.isactive = 'Y') "+
        	" where pr.hr_process_id = "+m_HR_Process_ID+" "+
            	" and (coalesce(att.present+unauthorizedabsent, 0)+coalesce(weeklyholiday,0)+coalesce(festivalholiday, 0)+coalesce(annualleave, 0)+coalesce(casualleave,"+
            	" 0)+coalesce(medicalleave, 0)+coalesce(otherleave1, 0)+coalesce(otherleave2,0)+coalesce(maternityleave, 0))"+
                " <> (select enddate-startdate+1 from hr_period per where per.hr_period_id =pr.hr_period_id) order by e.value";    	
        	try{
        	PreparedStatement pstmt15 = null;
    		ResultSet rs15 = null;
    		
    			pstmt15 = DB.prepareStatement(sqlNoAttendance.toString(), get_TrxName());
                rs15 = pstmt15.executeQuery();
                while (rs15.next())
                {
                	String empValue = rs15.getString(1);
                	MASSG=MASSG.concat(empValue).concat(", ");
                }
             
                
                if(pstmt15!=null) pstmt15.close();
                if(rs15!=null) rs15.close();
        	}
        	catch (Exception e) {
    			// TODO: handle exception
    		}
        	   if(!MASSG.equals(""))
           	{
           		return "No Attendance for Employee: "+MASSG;
           		
           	}
        	}
           
            process = new MHRProcess(getCtx(), m_HR_Process_ID, get_TrxName());
            long start = System.currentTimeMillis();    
              
            boolean ok = process.processIt(MHRProcess.ACTION_Complete); 
            process.save();// saveEx           
             
            if (!ok) 
            {
                savePFDataTest(m_HR_Process_ID); //shyamal on: 01-02-2026
            	if(process.isTest())
            		return "Test run completed for " + process.getName() +" - "+(System.currentTimeMillis()-start) + "ms";
                throw new AdempiereException(process.getProcessMsg()); 
            }
           
             //Increment Processing
            try{
              	// This code is used to automatically call KFG_IncrementCalculation_Testing process which is used to calculate Increment
             KFG_IncrementCalculation_Testing process1 = new KFG_IncrementCalculation_Testing(getCtx(), m_HR_Process_ID, get_TrxName());
             long start2 = System.currentTimeMillis(); 
             process1.prepareIt();  
            
             }  // check transaction is active or not
         catch(Exception ee)
        	  {
        	  }
            if(!process.isTest() && process.isProcessed())
            {
            	savePFDataFinal(m_HR_Process_ID);
            }
             return "@Processed@ " + process.getName() +" - "+(System.currentTimeMillis()-start) + " ms";           
        }

        public void savePFDataFinal(int hr_process_id)
    	{
			int delete = DB.executeUpdate("DELETE FROM T_HR_PFData WHERE HR_Process_ID = " +hr_process_id+ " ",get_TrxName());

    		PreparedStatement stmt=null;
    		ResultSet rs=null;
    		try {
    			String sql="select hr_movement_id,c_bpartner_id,hr_concept_id,amount from hr_movement \n"
    					+ "where hr_concept_id =(select hr_concept_id from hr_concept where value ilike 'PF')\n"
    					+ "and hr_process_id =?";
    			
    			stmt = DB.prepareStatement(sql,get_TrxName());
    			stmt.setInt(1, hr_process_id);
    			rs=stmt.executeQuery();
    			while(rs.next())
    			{
    				int hr_movement_id=rs.getInt("hr_movement_id");
    				int c_bpartner_id=rs.getInt("c_bpartner_id");
    				int hr_concept_id=rs.getInt("hr_concept_id");
    				BigDecimal pfamt=rs.getBigDecimal("amount");
    				
    				int pfid=getPFIDFinal(hr_movement_id, c_bpartner_id, hr_process_id);
    				X_T_HR_PFData pf = new X_T_HR_PFData(getCtx(), pfid, get_TrxName());
    				pf.set_ValueOfColumn("AD_Client_ID", Env.getAD_Client_ID(getCtx()));
    				pf.set_ValueOfColumn("CreatedBy", Env.getAD_User_ID(getCtx()));
    				pf.set_ValueOfColumn("UpdatedBy", Env.getAD_User_ID(getCtx()));
    				pf.set_ValueOfColumn("HR_Movement_ID", hr_movement_id);
    				pf.setAD_Org_ID(process.getAD_Org_ID());
    				pf.setHR_Process_ID(hr_process_id);
    				pf.setC_BPartner_ID(c_bpartner_id);
    				pf.setHR_Concept_ID(hr_concept_id);
    				pf.setHR_Period_ID(process.getHR_Period_ID());
    				pf.setIsActive(true);
    				pf.setAmount(pfamt);
    				pf.set_ValueOfColumn("Amt", pfamt); //company part
    				pf.save();
    				
    			}
    		} catch (SQLException e1) {
    			e1.printStackTrace();
    		}
    	}
    	
        ///shyamal on 01-02-2026: PF
    	public int getPFIDFinal(int hr_movement_id, int c_bpartner_id, int hr_process_id)
    	{
    		String sql = "select T_HR_PFData_ID from T_HR_PFData where hr_movement_id = ? and c_bpartner_id = ? and hr_process_id = ? ";
      		int T_HR_PFData_ID = DB.getSQLValue(get_TrxName(), sql, hr_movement_id, c_bpartner_id, hr_process_id);
      		if(T_HR_PFData_ID<0) T_HR_PFData_ID = 0;
    		return T_HR_PFData_ID;
    	}
    	
    	public void savePFDataTest(int hr_process_id)
    	{
			int delete = DB.executeUpdate("DELETE FROM T_HR_PFData WHERE HR_Process_ID = " +hr_process_id+ " ",get_TrxName());

    		PreparedStatement stmt=null;
    		ResultSet rs=null;
    		try {
    			String sql="select t_hr_movement_id,c_bpartner_id,hr_concept_id,amount from t_hr_movement \n"
    					+ "where hr_concept_id =(select hr_concept_id from hr_concept where value ilike 'PF')\n"
    					+ "and hr_process_id =?";
    			
    			stmt = DB.prepareStatement(sql,get_TrxName());
    			stmt.setInt(1, hr_process_id);
    			rs=stmt.executeQuery();
    			while(rs.next())
    			{
    				int t_hr_movement_id=rs.getInt("t_hr_movement_id");
    				int c_bpartner_id=rs.getInt("c_bpartner_id");
    				int hr_concept_id=rs.getInt("hr_concept_id");
    				BigDecimal pfamt=rs.getBigDecimal("amount");
    				
    				int pfid=getPFIDTest(t_hr_movement_id, c_bpartner_id, hr_process_id);
    				X_T_HR_PFData pf = new X_T_HR_PFData(getCtx(), pfid, get_TrxName());
    				pf.set_ValueOfColumn("AD_Client_ID", Env.getAD_Client_ID(getCtx()));
    				pf.set_ValueOfColumn("CreatedBy", Env.getAD_User_ID(getCtx()));
    				pf.set_ValueOfColumn("UpdatedBy", Env.getAD_User_ID(getCtx()));
    				pf.set_ValueOfColumn("T_HR_Movement_ID", t_hr_movement_id);
    				pf.setAD_Org_ID(process.getAD_Org_ID());
    				pf.setHR_Process_ID(hr_process_id);
    				pf.setC_BPartner_ID(c_bpartner_id);
    				pf.setHR_Concept_ID(hr_concept_id);
    				pf.setHR_Period_ID(process.getHR_Period_ID());
    				pf.setIsActive(true);
    				pf.setAmount(pfamt);
    				pf.set_ValueOfColumn("Amt", pfamt); //company part
    				pf.save();
    				
    			}
    		} catch (SQLException e1) {
    			e1.printStackTrace();
    		}
    	}
    	
    	public int getPFIDTest(int hr_movement_id, int c_bpartner_id, int hr_process_id)
    	{
    		///String sql = "select T_HR_PFData_ID from T_HR_PFData where hr_movement_id="+hr_movement_id+" and c_bpartner_id="+c_bpartner_id+" and                 hr_process_id="+hr_process_id+"";
    		String sql = "select T_HR_PFData_ID from T_HR_PFData where t_hr_movement_id = ? and c_bpartner_id = ? and hr_process_id = ? ";
      		int T_HR_PFData_ID = DB.getSQLValue(get_TrxName(), sql, hr_movement_id, c_bpartner_id, hr_process_id);
      		if(T_HR_PFData_ID<0) T_HR_PFData_ID = 0;
    		return T_HR_PFData_ID;
    	}
       // end
}