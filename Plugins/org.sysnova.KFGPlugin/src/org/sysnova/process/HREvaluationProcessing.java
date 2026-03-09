package org.eevolution.process;
//org.eevolution.process.HREvaluationProcess

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level; 
	
import org.adempiere.exceptions.AdempiereException; 
import org.adempiere.exceptions.FillMandatoryException; 
import org.compiere.model.MBPartner;
import org.compiere.model.X_AD_Org;
import org.compiere.model.X_C_BPartner;
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.MHRPerformanceEvaluation;
import org.eevolution.model.MHRProcess;
import org.eevolution.model.MHRYear;
import org.eevolution.model.X_HR_Concept;
import org.eevolution.model.X_HR_Employee;
import org.eevolution.model.X_HR_History;
import org.eevolution.model.X_HR_Job;
import org.eevolution.model.X_HR_Leave;
import org.eevolution.model.X_HR_List;
import org.eevolution.model.X_HR_ListLine;
import org.eevolution.model.X_HR_ListVersion;
import org.eevolution.model.X_HR_Payroll;
///import org.jpedal.gui.ShowGUIMessage;


/**
 *	Payroll History Processing
 *	
 *  @author Masud Ikbal@ Sysnova
 */

public class HREvaluationProcessing  extends SvrProcess
{

	public static final String PROCESS_STATUS_SUCCESS = "OK";
	public static final String PROCESS_STATUS_FAIL = "@Error@";
		
	private String sql = "";
	
	private int TO_Organization_ID = 0;
	private int TO_Department_ID = 0;
	private int TO_Job_ID = 0;
	private int HR_List_ID = 0;
	private int no = 0;

	
	/**
	 * 	Prepare
	 */
	
	
	protected void prepare ()
	{
		
	}



	@Override
	protected String doIt() throws Exception {
		
		MHRPerformanceEvaluation ev = new MHRPerformanceEvaluation(Env.getCtx(),getRecord_ID(),get_TrxName());
		ev.setProcessed(true);
		ev.setProcessing(true);
		ev.save();    
		//
		sql = "UPDATE HR_Achievement SET Processed='Y' WHERE HR_PerformanceEvaluation_ID = "+getRecord_ID();
		no = DB.executeUpdate(sql.toString(), null);   
        
		sql = "UPDATE HR_Objectives SET Processed='Y' WHERE HR_PerformanceEvaluation_ID = "+getRecord_ID();
		no = DB.executeUpdate(sql.toString(), null);   
		ev = null; 
		return PROCESS_STATUS_SUCCESS;
	}  
}	
		
	
