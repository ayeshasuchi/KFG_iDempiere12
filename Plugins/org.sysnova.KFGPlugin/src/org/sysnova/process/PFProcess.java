package org.sysnova.process; 
 	
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level; 
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.sysnova.model.MHRProcess;
import org.sysnova.model.X_T_HR_PFData;

public class PFProcess extends SvrProcess 
{ 
        public static final String PARAM_HR_Process_ID = "HR_Process_ID"; 
        Trx trx = null;

        /** Payroll Process */ 
        private int                     m_HR_Process_ID;
        MHRProcess process=null;
         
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
    		process = new MHRProcess(getCtx(), m_HR_Process_ID, get_TrxName());
            long start = System.currentTimeMillis();    
            savePFData(m_HR_Process_ID);
            return "@Processed@ " + process.getName() +" - "+(System.currentTimeMillis()-start) + " ms";           
        }
        
    	public void savePFData(int hr_process_id)
    	{
    		PreparedStatement stmt=null;
    		ResultSet rs=null;
    		try {
    			String sql="select hr_movement_id,c_bpartner_id,hr_concept_id,amount from hr_movement \n"
    					+ "where hr_concept_id =(select hr_concept_id from hr_concept where value ilike '%PF%')\n"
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
    				
    				int pfid=getPFID(hr_movement_id, c_bpartner_id, hr_process_id);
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
    				pf.set_ValueOfColumn("Amt", pfamt);
    				pf.save();
    				
    			}
    		} catch (SQLException e1) {
    			e1.printStackTrace();
    		}
    	}
    	
    	public int getPFID(int hr_movement_id, int c_bpartner_id, int hr_process_id)
    	{
    		///String sql = "select T_HR_PFData_ID from T_HR_PFData where hr_movement_id="+hr_movement_id+" and c_bpartner_id="+c_bpartner_id+" and hr_process_id="+hr_process_id+"";
    		String sql = "select T_HR_PFData_ID from T_HR_PFData where hr_movement_id = ? and c_bpartner_id = ? and hr_process_id = ? ";
      		int T_HR_PFData_ID = DB.getSQLValue(get_TrxName(), sql, hr_movement_id, c_bpartner_id, hr_process_id);
      		if(T_HR_PFData_ID<0) T_HR_PFData_ID = 0;
    		return T_HR_PFData_ID;
    	}
    	
       
}