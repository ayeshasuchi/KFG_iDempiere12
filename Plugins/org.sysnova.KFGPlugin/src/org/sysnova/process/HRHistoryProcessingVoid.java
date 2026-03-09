package org.eevolution.process;

import java.math.BigDecimal;
import org.compiere.process.SvrProcess;
import org.compiere.util.AdempiereUserError;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MHRAttribute;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.MHRHistory;
import org.eevolution.model.X_HR_Concept;
import org.eevolution.model.X_HR_Employee;
import org.eevolution.model.X_HR_History;
import org.eevolution.model.X_HR_ListLine;

/**
 *	Payroll History Processing
 *  @author shyamal@sysnova.com
 */

public class HRHistoryProcessingVoid  extends SvrProcess
{

	public static final String PROCESS_STATUS_SUCCESS = "OK";
	public static final String PROCESS_STATUS_FAIL = "@Error@";
		
	private String type = "";
	
	X_HR_Employee e=null;
	protected void prepare ()
	{
		MHRHistory history = new MHRHistory(getCtx(),getRecord_ID(),get_TrxName());
		e = new X_HR_Employee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		
		type = history.getType();
	}
	
	/**
	 * 	Process
	 *	@return info
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		MHRHistory history = new MHRHistory(getCtx(),getRecord_ID(),get_TrxName());
		
		if(history.getHR_Employee_ID() < 1){
			log.saveError("PayrollError","No Employee ID found");
			throw new AdempiereUserError ("No Employee ID found");
		}
		
		if(!e.isActive()){
			log.saveError("Warning","Employee is Inactive. HR_Employee_ID "+history.getHR_Employee_ID());
			return "PayscaleNotDefined";
		}

		
		String sql = "select max(HR_History_ID) from HR_History where hr_employee_id="+history.getHR_Employee_ID()+" and type='"+history.getType()+"' and processed='Y' and isactive='Y'";
		int lastHistory_ID=DB.getSQLValue(get_TrxName(), sql);
		if(getRecord_ID()==lastHistory_ID && history.isProcessed() && history.isActive()){

			if(type.equals(X_HR_History.TYPE_Increment))
			{
				String msg = validationIncrement(history);
				if(!msg.equals(PROCESS_STATUS_SUCCESS))
					throw new AdempiereUserError (msg+"Check log. HR_Employee_ID"+history.getHR_Employee_ID());
				msg = updateSalary(history);
				if(msg.equals(PROCESS_STATUS_SUCCESS))
				{
					history.setIsActive(false);
					history.setProcessing(true);
					history.setDescription("*Voided*");
					if(!history.save())
					{
						log.saveError("PayrollError","Could not update basic."+history.getHR_Employee_ID());
						throw new AdempiereUserError (msg+" Check log. HR_Employee_ID"+history.getHR_Employee_ID());
					}
					else{
						return "Salary Updated For Employee = "+history.getHR_Employee_ID();
					}
				}
				else 
				{
					log.saveError("PayrollError",msg+" HR_Employee_ID"+history.getHR_Employee_ID());
					throw new AdempiereUserError (msg+"Check log. HR_Employee_ID"+history.getHR_Employee_ID());
				}
	
			}
	
			else if(type.equals(X_HR_History.TYPE_Promotion)) //Promotion
			{
				String status = validationPromotion(history);
				
				if(!status.equals(PROCESS_STATUS_SUCCESS))
					throw new AdempiereUserError (sms+ "HR_Employee_ID"+history.getHR_Employee_ID());
				int n = updatePromotion(history);
				if(n == 1)
				{
					history.setIsActive(false);
					history.setProcessing(true);
					history.setDescription("*Voided*");
					if(!history.save())
					{
						log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
						throw new AdempiereUserError (" Could not Update History. HR_Employee_ID"+history.getHR_Employee_ID());
					}
					addLog("Promoted::"+history.getValue());
					return PROCESS_STATUS_SUCCESS+"Promotion voided::"+history.getValue();
				}
				else 
					throw new AdempiereUserError (" Could not Update History. HR_Employee_ID"+history.getHR_Employee_ID());
			}
		}
		throw new AdempiereUserError ("This is not latest document to correct Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
	}	//	doIt
	

	protected String updateSalary(MHRHistory history)
	{
		 String sql = "SELECT HR_Attribute_ID FROM HR_Attribute a INNER JOIN HR_Concept c ON (a.HR_Concept_id = c.HR_Concept_id) " +
			"INNER JOIN HR_Employee e ON(a.C_BPartner_ID = e.C_BPartner_ID) WHERE c.Type = '"+X_HR_Concept.TYPE_Basic+"' AND e.HR_Employee_ID="+history.getHR_Employee_ID();
		int HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql);
	
		if(HR_Attribute_ID < 1)
		{
			addLog("Basic Salary Not Found "+history.getHR_Employee_ID());
			return "BasicSalaryNotFound";
		}
		MHRAttribute att = new MHRAttribute(getCtx(),HR_Attribute_ID,get_TrxName());
		if(history.getIncrementType().equals(X_HR_History.INCREMENTTYPE_IncrementAmount))
		{
			att.setAmount(att.getAmount().subtract(history.getIncrementAmount()) );
		}
		else if(history.getIncrementType().equals(X_HR_History.INCREMENTTYPE_IncrementPercentageBasic))
		{
			att.setAmount(att.getAmount().subtract(att.getAmount().multiply( (history.getIncrementPercentage().divide(Env.ONEHUNDRED))))); 
		}
		
		if(!att.save())
		{
			log.saveError("PayrollError","Could not update basic "+history.getHR_Employee_ID());
			return "BasicSalaryNotUpdate";
		}

		return PROCESS_STATUS_SUCCESS;
	}
	protected String validationIncrement(MHRHistory history)
	{
		
		String sql ="";
		try
		{
			sql = "SELECT HR_List_ID FROM HR_Job WHERE HR_Job_ID="+history.getHR_Employee().getHR_Job_ID();
		}
		catch(Exception ex)
		{
			return ex.getMessage();
		}
		
		int HR_List_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_List_ID < 1)
		{
			log.saveError("PayrollError","Error::Payscale Not Defined. HR_Employee_ID "+history.getHR_Employee_ID());
			return "PayscaleNotDefined";
		}
		
		
		sql = "SELECT rvl.HR_ListLine_ID FROM RV_List rvl WHERE rvl.Value = 'PS' AND rvl.HR_List_ID = "+HR_List_ID+
		" AND  rvl.IsEmployee ='N' ORDER BY rvl.ValidFrom DESC,rvl.HR_Listline_ID DESC";

		int HR_Listline_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_Listline_ID < 1)
		{
			log.saveError("PayrollError","No Table For This Designation. HR_Employee_ID"+history.getHR_Employee_ID());
			return "NoTableForThisDesignation";
		}
		

		/** Now Check the salary range */
			
		sql = "SELECT HR_Attribute_ID FROM HR_Attribute a INNER JOIN HR_Concept c ON (a.HR_Concept_id = c.HR_Concept_id) " +
				"INNER JOIN HR_Employee e ON(a.C_BPartner_ID = e.C_BPartner_ID) WHERE c.Type = '"+X_HR_Concept.TYPE_Basic+"' AND e.HR_Employee_ID="+history.getHR_Employee_ID();
		int HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql);
			
		if(HR_Attribute_ID < 1)
		{
			log.saveError("PayrollError", "Basic Salary Not Found.  HR_Employee_ID "+history.getHR_Employee_ID());
			return "BasicSalaryNotFound";
		}
		return PROCESS_STATUS_SUCCESS;
	}
	

	String sms="";
	private String validationPromotion(MHRHistory history)
	{
		 sms="";
		/** If not same org or dept , Error */
		X_HR_Employee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		if(history.getHR_Department_ID() < 1)
		{
			sms= "No Department Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		if(history.getHR_Job_ID() < 1)
		{
			sms= "No Job Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		BigDecimal ProposedSalary = Env.ZERO;
		int HR_Attribute_ID = 0;
		
		String sql = "SELECT HR_Attribute_ID FROM HR_Attribute a INNER JOIN HR_Concept c ON (a.HR_Concept_ID = c.HR_Concept_ID) " +
		" INNER JOIN HR_Employee e ON(a.C_BPartner_ID = e.C_BPartner_ID) " +
		" WHERE c.Type = '"+X_HR_Concept.TYPE_Basic+"' AND e.HR_Employee_id = "+history.getHR_Employee_ID();

		HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_Attribute_ID < 1)
		{
			addLog("No Basic Salary Attribute Defined");
			sms= "No Basic Salary Attribute Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		
		if(history.getHR_Job_ID() < 1)
		{
			addLog("No Job Defined");
			sms= "No Job Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}

		sql = "SELECT HR_List_ID FROM HR_Job WHERE HR_Job_ID= "+history.getHR_Job_ID();
		int HR_List_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_List_ID < 1)
		{
			addLog("Error::No Pay Scale Defined for Job = "+history.getHR_Job_ID());
			sms= "Error::No Pay Scale Defined for Job = "+history.getHR_Job_ID()+" HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		sql = "SELECT rvl.HR_ListLine_ID FROM RV_List rvl WHERE rvl.Value='PS' AND rvl.IsEmployee = 'N' " +
		"AND rvl.HR_List_ID = "+HR_List_ID+" ORDER BY rvl.ValidFrom DESC,rvl.HR_Listline_ID DESC";
		
		int HR_ListLine_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_ListLine_ID < 1)
		{
			addLog("No Pay Scale Line for this Job = "+history.getHR_Job_ID());			
			sms= "Error::No Pay Scale Defined for Job = "+history.getHR_Job_ID()+" HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		X_HR_ListLine listline = new X_HR_ListLine(getCtx(),HR_ListLine_ID,get_TrxName());
		if(ProposedSalary.compareTo(listline.getMinValue()) == -1 ) /** -1=less than, 0=equal , 1=greater than */
		{
			addLog("Too Low Salary.");
			sms= "Error::Too Low Salary = "+history.getHR_Job_ID()+" HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		else if(ProposedSalary.compareTo(listline.getMaxValue()) == 1 ) /** -1=less than, 0=equal , 1=greater than */
		{
			addLog("Too High Salary.");
			sms= "Error::Too High Salary = "+history.getHR_Job_ID()+" HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		return PROCESS_STATUS_SUCCESS;
	}

	
	public int updatePromotion(MHRHistory history)
	{
		/** Actually change the Job */
		MHREmployee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		e.setHR_Job_ID(history.getHR_JobFrom_ID());
		if(!e.save())
		{
			log.saveError("PayrollError","Could not Update HR_Job_ID. HR_Employee_ID "+history.getHR_Employee_ID());
			return -1;
		}
		return 1;
	}
}
