package org.eevolution.process;
//org.eevolution.process.HRHistoryProcessing

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.logging.Level; 
	
import org.adempiere.exceptions.AdempiereException; 
import org.adempiere.exceptions.FillMandatoryException; 
import org.compiere.model.MBPartner;
import org.compiere.model.MUser;
import org.compiere.model.X_AD_Org;
import org.compiere.model.X_AD_User;
import org.compiere.model.X_C_BPartner;
import org.compiere.process.ProcessInfoParameter; 
import org.compiere.process.SvrProcess; 
import org.compiere.util.AdempiereUserError;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.MHRAttribute;
import org.eevolution.model.MHRConcept;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.MHRHistory;
import org.eevolution.model.MHRProcess;
import org.eevolution.model.MHRYear;
import org.eevolution.model.X_HR_Concept;
import org.eevolution.model.X_HR_Employee;
import org.eevolution.model.X_HR_HOSwSummery;
import org.eevolution.model.X_HR_History;
import org.eevolution.model.X_HR_Job;
import org.eevolution.model.X_HR_Leave;
import org.eevolution.model.X_HR_List;
import org.eevolution.model.X_HR_ListLine;
import org.eevolution.model.X_HR_ListVersion;
import org.eevolution.model.X_HR_Payroll;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.X_T_HR_FSMan;
import java.util.Locale;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;

import org.compiere.db.*;

/**
 *	Payroll History Processing
 *	
 *  @author Nurul Asad @ Sysnova
 *  @Edit Rifat 08 feb 2014 for adempiere3.6 add all throw new AdempiereUserError
 */

public class HRHistoryProcessing  extends SvrProcess
{

	public static final String PROCESS_STATUS_SUCCESS = "OK";
	public static final String PROCESS_STATUS_FAIL = "@Error@";
		
	private String type = "";
	
	private int TO_Organization_ID = 0;
	private int TO_Department_ID = 0;
	private int TO_Job_ID = 0;
	private int HR_List_ID = 0;
	

	
	/**
	 * 	Prepare
	 */
	
	
	protected void prepare ()
	{
		
		MHRHistory history = new MHRHistory(getCtx(),getRecord_ID(),get_TrxName());
		
		X_HR_Employee e = new X_HR_Employee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		
		//Update the present position of employee for reporting.
		history.setAD_OrgFrom_ID(e.getAD_Org_ID());
		history.setHR_DepartmentFrom_ID(e.getHR_Department_ID());
		//history.setHR_JobFrom_ID(history.getHR_Job_ID());
		history.setHR_JobFrom_ID(e.getHR_Job_ID());
		
		type = history.getType();
		
		if(type.equals(X_HR_History.TYPE_Increment))
		{}
		if(type.equals(X_HR_History.TYPE_Leave))
		{
			/*
			 * Check whether the Leave record exists against this employee.
			 * If found, do nothing. Else create a new record
			 */
			int no = -1;
			String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = "+history.getHR_Employee_ID()+
					" AND IsActive = 'Y' AND LeaveType = '"+history.getLeaveType()+"'";
			no = DB.getSQLValue(get_TrxName(), sql);
			if(no < 1)
			{
				int res=CreateNewLeave(history.getHR_Employee_ID(),history.getLeaveType());
				if(res<0){
					log.log(Level.SEVERE, "Could not create HR_Leave Table for prepear Method");
				}
			}
		}
		if(type.equals(X_HR_History.TYPE_Transfer) )
		{}
		if(type.equals(X_HR_History.TYPE_Promotion))
		{
			//added by shyamal on 2016-10-02: no need to select depart, it will save current dept.
			history.setHR_Department_ID(e.getHR_Department_ID());
		}
		if(type.equals(X_HR_History.TYPE_Loan))
		{
			/*
			 * Addition in the payroll table is complete. The addition in Concept attribute will be done from the 
			 * doIt() method. 
			 */
		}
		if(!history.save()){
			log.log(Level.SEVERE, "Could not save HR_History Table for prepear Method");
		}
		
	}
	int login_user_ID= 0; //Env.getAD_User_ID(Env.getCtx()); // by ayesha@19Sep2023@
	/**
	 * 	Process
	 *	@return info
	 *	@throws Exception
	 */
	//prepare of doIt  @Error@ is returned than it is a failure
	protected String doIt ()
		throws Exception
	{
		
		login_user_ID=Env.getAD_User_ID(Env.getCtx()); // by ayesha@19Sep2023@
		
		MHRHistory history = new MHRHistory(getCtx(),getRecord_ID(),get_TrxName());
		if(history.getHR_Employee_ID() < 1){
			log.saveError("PayrollError","No Employee ID found");
			throw new AdempiereUserError ("No Employee ID found");
		}
		

		/**
		 * add by shyamal on: 10-05-18
		 * full loan amount will be adjusted without payroll process
		 */
		
		if(history.isProcessed() && type.equals(X_HR_History.TYPE_Loan) && (history.getLoanStatus().equals(X_HR_History.LOANSTATUS_InProgress)))
		{
			String msgs="Paid Amount not equal to Loan Amount, Please check the Adjustment Amount";
			
			int user_ID=Env.getAD_User_ID(Env.getCtx());
			X_AD_User user= new X_AD_User(Env.getCtx(), user_ID, get_TrxName());
			String userName=user.getName();
			String userId=user.getValue();
			
			BigDecimal TotalAmt=history.getAdjustmentAmountPaid().add(history.getAdjustmentPaymentCount()).add(history.getInstallmentPaid());
			BigDecimal TotalAdjustment=history.getAdjustmentAmountPaid().add(history.getAdjustmentPaymentCount());
			if(history.getLoanAmount().compareTo(TotalAmt)==0)
			{
				history.setAdjustmentPaymentCount(TotalAdjustment);
				history.setDescription("Adjustment Done By:UserID=".concat(userId+", Name="+userName+", Date="+new Date()+" And Adjusted Amt="+history.getAdjustmentAmountPaid()));
				history.setAdjustmentAmountPaid(Env.ZERO);
				history.setLoanStatus(X_HR_History.LOANSTATUS_Completed);
				history.save();
			}
				
			if(history.getLoanStatus().equals(X_HR_History.LOANSTATUS_Completed))
			{
				msgs="Loan Completed";
			}
			return msgs;
		}
		//end shyamal

		/*
		 * If already processed then do not process it again. We cant put it in prepare it, because prepare it doesn't return anything.
		 */
		if(history.isProcessed())
		{
			log.saveError("PayrollError","History Already Processed");
			throw new AdempiereUserError ("History Already Processed. HR_Employee_ID"+history.getHR_Employee_ID());
		}
	
		if(type.equals(X_HR_History.TYPE_Increment))
		{	
			String msg = validationIncrement(history);
			if(!msg.equals(PROCESS_STATUS_SUCCESS))
				throw new AdempiereUserError (msg+"Check log. HR_Employee_ID"+history.getHR_Employee_ID());
			msg = updateSalary(history);
			if(msg.equals(PROCESS_STATUS_SUCCESS))
			{
				history.setProcessed(true);
				if(!history.save())
				{
					log.saveError("PayrollError","Could not update basic."+history.getHR_Employee_ID());
					throw new AdempiereUserError (msg+" Check log. HR_Employee_ID"+history.getHR_Employee_ID()+" , "+history.getProcessMsg() );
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
		else if(type.equals(X_HR_History.TYPE_Transfer) || type.equals(X_HR_History.TYPE_Posting)) //Transfer
		{
			/*
			 * Transfer = Change of Organization,Department,Job
			 * In case of Organization Change, we must use OrgOwnership.
			 */
			int n = -1;
			n = validationTransfer(history);
			if(n<0)	
				throw new AdempiereUserError (sms+" HR_Employee_ID"+history.getHR_Employee_ID());
			String info = updateTransfer(history);
			if(!info.equals(PROCESS_STATUS_FAIL))
			{
				
				history.setProcessed(true);
				if(!history.save())
				{
					log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
					throw new AdempiereUserError (info+ "HR_Employee_ID"+history.getHR_Employee_ID());
				}
				return PROCESS_STATUS_SUCCESS+":"+info;
			}
			else 
				throw new AdempiereUserError (info+ "HR_Employee_ID"+history.getHR_Employee_ID());
		}
		else if(type.equals(X_HR_History.TYPE_Promotion)) //Promotion
		{
			/*
			 * 1.Check the validity of the Promotion By Org,Dept,Job
			 * 2.If New Salary/Increment is given,
			 * Then Check after New Salary/Increment whether it is compatible with new job
			 */
			String status = validationPromotion(history);
			
			if(!status.equals(PROCESS_STATUS_SUCCESS))
				throw new AdempiereUserError (sms+ "HR_Employee_ID"+history.getHR_Employee_ID());
			int n = updatePromotion(history);
			if(n == 1)
			{
				history.setProcessed(true);
				if(!history.save())
				{
					log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
					throw new AdempiereUserError (" Could not Update History. HR_Employee_ID"+history.getHR_Employee_ID());
				}
				addLog("Promoted::"+history.getValue());
				return PROCESS_STATUS_SUCCESS+"Promoted::"+history.getValue();
			}
			else 
				throw new AdempiereUserError (" Could not Update History. HR_Employee_ID"+history.getHR_Employee_ID());
		}
		else if(type.equals(X_HR_History.TYPE_Leave)) //Leave
		{

			int allowedLeave = 0;
			//String Processmsg="";
			
			String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
			
			int HR_Leave_ID = DB.getSQLValue(get_TrxName(), sql,history.getHR_Employee_ID());
			if(HR_Leave_ID > 0)//means leave record found
			{
				X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,get_TrxName());
				
				// * Leave is either half day or full day. other fraction, negative or zero day is invalid 
				
				if(history.getLeaveTaken().signum() != 1) //zero or negative entry
				{
					return PROCESS_STATUS_FAIL+"Zero OR Negative entry for leave days.";
				}
				if((history.getLeaveTaken().remainder(new BigDecimal("0.5"))).compareTo(Env.ZERO) != 0 )
				{
					return PROCESS_STATUS_FAIL+"Enter Integer or multiple of 0.5 for leave days.";
				}
				
				///Added by shyamal
				if(history.getLeaveType().equals("ALL") || history.getLeaveType().equals("CLL") || history.getLeaveType().equals("ULL"))
				{
					leave.setTotalLeaveTaken(history.getLeaveTaken());
					leave.save();
					
				history.setProcessed(true);
				history.save();
					///Processmsg= "1";
				}
				///end shyamal
				
				// * If Remaining leave is not sufficient, then block the leave application
				
				//sql = "SELECT Col_1 FROM RV_List WHERE Value = '"+X_HR_Concept.TYPE_Absent+"' AND Name = '"+history.getLeaveType()+"'";
				if(!history.getLeaveType().equalsIgnoreCase("OLP") && !history.getLeaveType().equalsIgnoreCase("OLU"))
				{
					
					StringBuffer sql1 = new StringBuffer("");
					sql1.append("SELECT qty FROM hr_leavetype WHERE Value = '"+history.getLeaveType()+"'");
					System.out.println(sql1);
					//allowedLeave = DB.getSQLValue(get_TrxName(), sql);
					PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);;
					ResultSet rs = pstmt.executeQuery();
					while(rs.next())
					{
						allowedLeave = rs.getInt(1);
					}
					if(allowedLeave < 0)
						return PROCESS_STATUS_FAIL+"Leave record not found. Create Leave Limit. Value="+X_HR_Concept.TYPE_Absent+". Name="+history.getLeaveType();
				}
				
				Date now = new Date();
				int year = now.getYear() + 1900;
				
				
				sql = 	""+
						"SELECT COALESCE(sum(leavetaken),0) FROM hr_history WHERE  HR_Employee_ID = '"+history.getHR_Employee_ID()+"'"+
						" and processed = 'Y' and date_part('year',cast(servicedate as date)) =" +year+
						" and leavetype = '"+history.getLeaveType()+"'"+
						"";
				//BigDecimal TotalLeaveTaken = DB.getSQLValueBD(get_TrxName(), sql , history.getHR_Employee_ID());
				BigDecimal TotalLeaveTaken = DB.getSQLValueBD(get_TrxName(), sql);
				
				//sql = "SELECT TotalLeaveTaken FROM HR_Leave WHERE AD_Client_ID = "+getAD_Client_ID()+" AND HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
				if(TotalLeaveTaken == null)
				{
					TotalLeaveTaken = Env.ZERO;
				}
				
				if(!history.getLeaveType().equalsIgnoreCase("OLP") && !history.getLeaveType().equalsIgnoreCase("OLU"))
				{
					if(new BigDecimal(allowedLeave).subtract(TotalLeaveTaken.add(history.getLeaveTaken() ) ).signum() < 0 )
					{
						throw new AdempiereUserError (" Not enough leave left from this category. Choose different category. HR_Employee_ID "+history.getHR_Employee_ID());
					}
			    }
				leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().add(history.getLeaveTaken()));
			
			history.setProcessed(true);
			if(!history.save())
			{
				log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			
			return PROCESS_STATUS_SUCCESS;
		}
		}
		if(type.equals(X_HR_History.TYPE_Loan))
		{
			/*
			 * Add the loan to this employee attribute. 
			 * Assume that a concept with name Loan is already created.
			 * If an employee is already added to an concept, then a new loan type is created. \
			 * Then the attribute is added to this newly created concept.
			 */
			MHREmployee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
			/*
			 * Asad @ Sysnova.
			 * 18 April, 2010
			 * Loan
			 * Loan must be added to the attribute under the concept "Loan" Manually.
			 * Get those loan type concept that does not have an attribute of this employee.
			 */
			
			
			String sql = "(SELECT distinct c.HR_Concept_ID FROM HR_Attribute a RIGHT OUTER JOIN HR_Concept c ON(a.HR_Concept_ID = c.HR_Concept_ID) " +
					" WHERE c.Type = '"+X_HR_History.TYPE_Loan+"' AND c.IsActive='Y') ";/// +
				///	" EXCEPT " +
				///	" (SELECT c.HR_Concept_ID FROM HR_Attribute a JOIN HR_Concept c ON(a.HR_Concept_ID = c.HR_Concept_ID " +
				///	" AND a.C_BPartner_ID = "+e.getC_BPartner_ID()+") WHERE c.Type = '"+X_HR_History.TYPE_Loan+"' AND c.IsActive='Y') " +
				///	" ORDER BY HR_Concept_ID";
			
			int HR_Concept_ID = DB.getSQLValue(get_TrxName(), sql);
			
			if(HR_Concept_ID < 1)
			{
				log.saveError("no loan concept found","");
				throw new AdempiereUserError ("no loan concept found");
			}

			history.setLoanStatus(X_HR_History.LOANSTATUS_InProgress);
			history.setProcessed(true);
			
			if(!history.save())
			{
				log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			return "Manually Add this Concept";/// (HR_Concept_ID= "+attribute.getHR_Concept_ID()+") to payroll definition";
			
		}// Type Loan
		
		/**
		 * department and designation change part
		 */
		else if(type.equals("DDC"))
		{

			TO_Department_ID = history.getHR_Department_ID();
			TO_Job_ID = history.getHR_Job_ID();

			X_HR_Employee e = new X_HR_Employee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
			
				if(TO_Department_ID > 0 && TO_Department_ID == e.getHR_Department_ID())
				{
						log.saveError("PayrollError","Dept and Job are same as present. Nothing to change.HR_Employee_ID "+history.getHR_Employee_ID());
						sms="Dept and Job are same as present.";
						return sms;
				}
				if(TO_Job_ID > 0 && TO_Job_ID == e.getHR_Job_ID())
				{
					log.saveError("PayrollError","Job are same as present. Nothing to change.HR_Employee_ID "+history.getHR_Employee_ID());
					sms="Job are same as present.";
					return sms;
				}
				if(TO_Department_ID > 0){
					e.setHR_Department_ID(TO_Department_ID);
				}
				if(TO_Job_ID > 0){
					e.setHR_Job_ID(TO_Job_ID);
				}
				if(!e.save())
				{
					log.warning("Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
					throw new AdempiereUserError ("Could not update. HR_Employee_ID "+history.getHR_Employee_ID());
				}
				if(TO_Department_ID == 0){
					history.setHR_DepartmentFrom_ID(0);
				}
				if(TO_Job_ID == 0){
					history.setHR_JobFrom_ID(0);
				}
				history.setProcessed(true);
				if(!history.save())
				{
					log.warning("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
					throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
				}
				return PROCESS_STATUS_SUCCESS;
		}
		//end
		
		/**
		 * Asad @ Sysnova 
		 * 25 October, 2009
		 * Termination of employee. In this case update the employee status. and make the record processed.
		 */
		if(type.equals(X_HR_History.TYPE_Termination))
		{
			//status = next statu
			//statuscode = present status
			
			//make inactive from Business Partner and Employee
			if(history.getHR_Employee_ID() < 1)
				return PROCESS_STATUS_FAIL;
			MHREmployee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
			
			/**
			 * blocked by shyamal on : 27-02-16 
			 * BP should be active 
			 */
		/*	X_C_BPartner bp = new X_C_BPartner(getCtx(),e.getC_BPartner_ID(),get_TrxName());
			bp.setIsActive(false);
			if(!bp.save())
			{
				log.saveError("PayrollError","Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
				
			}*/
			
			//inactive all assign attribute for this BP
			DB.executeUpdate("update hr_attribute set isactive='N' where C_BPartner_ID = "+e.getC_BPartner_ID()+"",get_TrxName());
			//end by shyamal
			
			e.setStatus(history.getStatus());
			e.setIsActive(false);
			if(!e.save())
			{
				log.warning("Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("Could not Inactive Employee From Business Partner. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			history.setProcessed(true);
			if(!history.save())
			{
				log.warning("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
				throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			return PROCESS_STATUS_SUCCESS;
			 
		}
		if(type.equals(X_HR_History.TYPE_Confirmation))
		{
			if(history.getHR_Employee_ID() < 1)
				throw new AdempiereUserError ("Could not find HR_Employee_ID");
			history.setProcessed(true);
			if(!history.save())
			{
				log.warning("Could not Update History");
				throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			return PROCESS_STATUS_SUCCESS;
			 
		}
		if(type.equals(X_HR_History.TYPE_ProbationExtend))
		{
			if(history.getHR_Employee_ID() < 1)
				throw new AdempiereUserError ("Could not find HR_Employee_ID. ");
			history.setProcessed(true);
			if(!history.save())
			{
				log.warning("Could not Update History");
				throw new AdempiereUserError ("Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			}
			return PROCESS_STATUS_SUCCESS;
			 
		}
		
		throw new AdempiereUserError ("Does not match any terms and condition. HR_Employee_ID "+history.getHR_Employee_ID());
	}	//	doIt
	
	private int CreateNewLeave(int HR_Employee_ID, String LeaveType) 
	{
		/* ID = 0 creates new record. */
		X_HR_Leave leave= new X_HR_Leave(getCtx(),0,get_TrxName());
		leave.setHR_Employee_ID(HR_Employee_ID);
		leave.setLeaveType(LeaveType);
		leave.setTotalLeaveTaken(Env.ZERO);
		if(!leave.save()){
			log.warning("Could not save HR_Leave Table");
			return -1;
		}
		return 0;
	}
	protected String updateSalary(MHRHistory history)
	{
		/*
		 * Change this query like salary selection
		 */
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
			att.setAmount(att.getAmount().add(history.getIncrementAmount()) );
		}
		else if(history.getIncrementType().equals(X_HR_History.INCREMENTTYPE_IncrementPercentageBasic))
		{
			att.setAmount(att.getAmount().add(att.getAmount().multiply( (history.getIncrementPercentage().divide(Env.ONEHUNDRED)) ) ) ); 
		}
		
		if(!att.save())
		{
			log.saveError("PayrollError","Could not update basic "+history.getHR_Employee_ID());
			return "BasicSalaryNotUpdate"+" , "+att.getProcessMsg()+" ; ";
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
		
//		if(history.getQty().compareTo(history.getMaxIncrementNo()) == 1)
//		{
//			addLog("Too Many Increment");
//			return "TooManyIncrement";
//		}
		
		/** Now Check the salary range */
			
		sql = "SELECT HR_Attribute_ID FROM HR_Attribute a INNER JOIN HR_Concept c ON (a.HR_Concept_id = c.HR_Concept_id) " +
				"INNER JOIN HR_Employee e ON(a.C_BPartner_ID = e.C_BPartner_ID) WHERE c.Type = '"+X_HR_Concept.TYPE_Basic+"' AND e.HR_Employee_ID="+history.getHR_Employee_ID();
		int HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql);
			
		if(HR_Attribute_ID < 1)
		{
			log.saveError("PayrollError", "Basic Salary Not Found.  HR_Employee_ID "+history.getHR_Employee_ID());
			return "BasicSalaryNotFound";
		}
		
		//============by ayesha@12Jan2023
		else {
			MHRAttribute hrAttr = new MHRAttribute(Env.getCtx(), HR_Attribute_ID, get_TrxName());
			if(hrAttr.getAmount().compareTo(history.getPresentSalary()) != 0) {
				log.saveError("PayrollError", "Basic Salary Mismatch.  HR_Employee_ID "+history.getHR_Employee_ID());
				System.out.println("Attr amount: "+hrAttr.getAmount()+", hisotry amount :" +history.getPresentSalary()+"\n");
				return "BasicSalaryMismatch ";
			}
		}
		//end
		
		//MHRAttribute att = new MHRAttribute(getCtx(),HR_Attribute_ID,get_TrxName());
//		if(att.getAmount().add(history.getIncrementStep().multiply(history.getHR_Qty()) ).compareTo(history.getMaxSalary()) == 1)
//		{
//			addLog("Excess Salary");
//			return "ExcessSalary";
//		}
		
		return PROCESS_STATUS_SUCCESS;
		
	}
	
	private int validationTransfer(MHRHistory history) 
	{
		//TO ::AD_Orgbp_ID,HR_Department_ID,HR_Job_ID
		sms="";
		TO_Organization_ID = history.getAD_TransferToOrg_ID();
		TO_Department_ID = history.getHR_Department_ID();
		TO_Job_ID = history.getHR_Job_ID();
		
		/* Organization Selection is must */
		if(TO_Organization_ID == 0 )
		{
			//addLog("No Destination Organization");
			log.saveError("PayrollError","No Destination Organization. HR_Employee_ID "+history.getHR_Employee_ID());
			sms="No Destination Organization.";
			return -1;
		}
		if(TO_Organization_ID == 0 && TO_Department_ID == 0 && TO_Job_ID == 0)
		{
			log.saveError("PayrollError","Organization, Dept and Job all must be selected. HR_Employee_ID "+history.getHR_Employee_ID());
			sms="Organization, Dept and Job all must be selected.";
			return -1;
		}
		/*
		 * At least one field must be selected
		 */
		
		X_HR_Employee e = new X_HR_Employee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		
		if(TO_Organization_ID == 0)
			TO_Organization_ID = e.getAD_Org_ID();
		if(TO_Department_ID == 0)
			TO_Department_ID = e.getHR_Department_ID();
		if(TO_Job_ID == 0)
			TO_Job_ID = e.getHR_Job_ID();
		
		/*
		 * If all the fields are unchanged, then it is an invalid Transfer/Promotion.
		 * At least one value must be different from the present value
		 */
		if(TO_Organization_ID == e.getAD_Org_ID())
		{
			if(TO_Department_ID == e.getHR_Department_ID())
			{
				if(TO_Job_ID == e.getHR_Job_ID())
				{
					log.saveError("PayrollError","Organization, Dept and Job are same as present. Nothing to change.HR_Employee_ID "+history.getHR_Employee_ID());
					sms="Organization, Dept and Job are same as present.";
					return -1;
				}
			}
		}
		
		/*
		 * Check if the Organization, Department and Job hierarchy is correct. i.e the Organization has this Department,
		 * Department has the selected Job and so on.
		 */ 
		
		String sql = "";
		int no = -1;
		/*
		 * Check that the To Organization exists.
		 * No need to write code. the organization list will be filtered according to the client. So user can not select non existing organization
		 */
		
		/*
		 * Check that the To Department exists within the selected organization.
		 * It will not be necessary if the Department drop down list shows only the Department within the selected Organization.
		 * It should be done from the Adempiere system menu. But it is checked here too.
		 * It is desired that if the user keep a field blank then it will be automatically filled by the present value. 
		 */
		sql = "SELECT COUNT(*) FROM HR_Department WHERE HR_Department_ID = "+TO_Department_ID+" AND AD_Org_ID IN (0,"+TO_Organization_ID+")";
		
		no = DB.getSQLValue(get_TrxName(), sql);
		if(no < 1){
			log.saveError("PayrollError","No data found. HR_Employee_ID" +history.getHR_Employee_ID()+
					"SQL is : SELECT COUNT(*) FROM HR_Department WHERE HR_Department_ID = "+TO_Department_ID+
					" AND AD_Org_ID IN (0,"+TO_Organization_ID) ;
			sms="No data found. HR_Employee_ID" +history.getHR_Employee_ID()+
					"SQL is : SELECT COUNT(*) FROM HR_Department WHERE HR_Department_ID = "+TO_Department_ID+
					" AND AD_Org_ID IN (0,"+TO_Organization_ID;
			return -1;
		}
		//shyamal on 03-01-2022	
		if(history.getHR_Employee_FunctionLine_ID()>0)
		{
			if(history.getHR_Employee_FunctionLineTo_ID()<=0)
			{
				log.saveError("Error"," Select HR_Employee_FunctionLineTo ");
				sms="Select HR_Employee_FunctionLineTo .";
				return -1;
			}
		}
		if(history.getManType()!=null)
		{
			if(history.getManType2()==null)
			{
				log.saveError("Error"," Select Mantype for to_laction ");
				sms="Select Mantype2 .";
				return -1;
			}
		} //end	
		
		/*
		 * Check that the To Job exists within the selected Department.
		 * It will not be necessary if the Job Drop down list shows only the Job within the selected Department.
		 * It should be done from the adempiere system menu. But it is checked here too. 
		 */
//		sql = "SELECT COUNT(*) FROM HR_Job WHERE HR_Job_ID = "+TO_Job_ID+" AND (HR_Department_ID = " +TO_Department_ID+
//				" OR HR_Department_ID IS NULL) AND AD_Org_ID in (0,"+TO_Organization_ID+")";
		
//		sql = "SELECT COUNT(*) FROM HR_Job WHERE HR_Job_ID = "+TO_Job_ID+" AND HR_Department_ID IN (0," +TO_Department_ID+
//		") AND AD_Org_ID IN (0,"+TO_Organization_ID+")";
//		
//		no = DB.getSQLValue(get_TrxName(), sql);
//		if(no < 1)
//			return -1;
		
		/*
		 * Now all check is passed, so the To field can be updated.
		 */
		history.setAD_TransferToOrg_ID(TO_Organization_ID);
		history.setHR_Department_ID(TO_Department_ID);
		history.setHR_Job_ID(TO_Job_ID);
		if(!history.save())
		{
			log.saveError("PayrollError","Could not Update History. HR_Employee_ID "+history.getHR_Employee_ID());
			sms="Could not Update History.";
			return -1;
		}
		
		return 0;
		
	}

	//private int updateTransfer(MHRHistory history) 
	private String updateTransfer(MHRHistory history)
	{
		String info = "";
		if( TO_Organization_ID < 1){
			log.saveError("PayrollError","TO_Organization_ID not found. HR_Employee_ID "+history.getHR_Employee_ID());
			return PROCESS_STATUS_FAIL;
		}
			//return 0;
		X_HR_Employee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		/** This bPartnerOwnership() Will handle the base adempiere C_BPartner transfer */
		if(TO_Organization_ID != e.getAD_Org_ID())
		{
			info = bPartnerOwnership(e.getC_BPartner_ID(),TO_Organization_ID);
		}
		
		/** Now the following part will update the HR part that is added later */
		int no = -1;
		/*
		 * Now change the organization , department and designation of the employee in two table.
		 * Use the Adempiere OrgOwnership method.
		 */
		/**
		 * For transferring change
		 * 1. employee Org
		 * 2. employee Payroll
		 * 3. attribute org
		 */
		X_AD_Org org = new X_AD_Org(getCtx(),TO_Organization_ID,get_TrxName());
		
		String sql = "SELECT HR_Payroll_ID FROM HR_Payroll WHERE AD_Client_ID = "+getAD_Client_ID()+" AND AD_Org_ID = "+org.getAD_Org_ID();
		int HR_Payroll_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_Payroll_ID < 1)
		{
			addLog("Payroll does not exists. Create a new payroll for this organization and then try again.");
			info += "Payroll does not exists. Create a new payroll for this organization and then try again.";
			//return info;
			return PROCESS_STATUS_FAIL;
			//return 0;
		}
		else if (HR_Payroll_ID > 0)
		{
			X_HR_Payroll pr = new X_HR_Payroll(getCtx(),HR_Payroll_ID,get_TrxName());
			if(pr.isActive() == false)
			{
				addLog(""+pr.getName()+" exists but inactive. First make it active and then try again.");
				info += ""+pr.getName()+" exists but inactive. First make it active and then try again.";
				//return 0;
				//return info;
				return PROCESS_STATUS_FAIL;
			}
		}
		
		e.setAD_Org_ID( TO_Organization_ID);
		e.setHR_Payroll_ID(HR_Payroll_ID);
		e.setHR_Department_ID(TO_Department_ID);
		e.setHR_Job_ID(TO_Job_ID);
		if(!e.save())
		{
			log.saveError("PayrollError","Could not Update HR_Employee. HR_Employee_ID "+history.getHR_Employee_ID());
			info = "Could not Update History.";
			return PROCESS_STATUS_FAIL;
		}
		
		//Only the employee specific attribute will change the Organization.
		//sql = "UPDATE HR_Attribute SET AD_Org_ID = "+TO_Organization_ID+" WHERE AD_Client_ID = "+getAD_Client_ID()+" AND C_BPartner_ID = "+e.getC_BPartner_ID();
		sql = "UPDATE HR_Attribute attr SET AD_Org_ID = "+TO_Organization_ID+" WHERE attr.AD_Client_ID = "+getAD_Client_ID()+" AND attr.C_BPartner_ID = "+e.getC_BPartner_ID()+" AND exists(select 1 from hr_concept c where c.hr_concept_id = attr.hr_concept_id and c.isEmployee = 'Y') ";
		no = DB.executeUpdate(sql, get_TrxName());
		info += "; "+no+" Attribute updated";
		
        ///shyamal on 03-01-2022
		if(history.getManType2()!=null)
		{
			createAndUpdateFSMan(TO_Organization_ID,history.getServiceDate(), history.getHR_Employee_ID(), history.getManType2(),history);
		}
		e.setHR_Employee_FunctionLine_ID(history.getHR_Employee_FunctionLineTo_ID());
		e.save();
		//end
		//return 1;
		return info;
	}
	String sms="";
	private String validationPromotion(MHRHistory history)
	{
		 sms="";
		/*
		 * 1.Check the validity of the Promotion By Org,Dept,Job. No need. Only designation changes.
		 * 2.If New Salary/Increment is given,
		 * Then Check after New Salary/Increment whether it is compatible with new job
		 */
		/** If not same org or dept , Error */
		X_HR_Employee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		if(history.getAD_TransferToOrg_ID() == 0)
			history.setAD_TransferToOrg_ID(e.getAD_Org_ID() ); 
		if(e.getAD_Org_ID() != history.getAD_TransferToOrg_ID())
		{
			addLog("Promotion must be in same Organization");
			//return "Promotion must be in same Organization";
			sms= "Promotion must be in same Organization. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
//		if(e.getHR_Department_ID() != history.getHR_Department_ID())
//		{
//			addLog("Promotion must be in same Department");
//			return "Promotion must be in same Department";
//		}
		if(history.getHR_Department_ID() < 1)
		{
			//return "No Department Defined";
			sms= "No Department Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		if(history.getHR_Job_ID() < 1)
		{
			//return "No Job Defined";
			sms= "No Job Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}

		/** IF from to department and job are same, then do not do anything */
		if(e.getHR_Job_ID() == history.getHR_Job_ID())
		{
			if(e.getHR_Department_ID() == history.getHR_Department_ID())
			{
				addLog("Destination Job and Department are same as Present. Nothing to change");
				//return "Destination Job and Department are same as Present. Nothing to change";
				sms= "Destination Job and Department are same as Present. Nothing to change. HR_Employee_ID "+history.getHR_Employee_ID();
				return PROCESS_STATUS_FAIL;
			}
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
			//return "No Basic Salary Attribute Defined";
			sms= "No Basic Salary Attribute Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		
//		if(history.getHR_Promotion_Type().equals(history.PROMOTIONTYPE_Promotion_Only))
//		{
//			/** In this case compare the standard with the current salary */
//			
//			MHRAttribute att = new MHRAttribute(getCtx(),HR_Attribute_ID,get_TrxName());
//			ProposedSalary = att.getAmount();
//		}
//		else if(history.getHR_Promotion_Type().equals(history.PROMOTIONTYPE_Promotion_With_New_Salary))
//		{
//			ProposedSalary = history.getAmount();
//		}
//		
		/** Now check if the proposed salary is in the standard range */
		/** Get his new job . i.e The HR_JobTo_ID */
		if(history.getHR_Job_ID() < 1)
		{
			addLog("No Job Defined");
			sms= "No Job Defined. HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
			//return "No Job Defined";
		}
		
		
		sql = "SELECT HR_List_ID FROM HR_Job WHERE HR_Job_ID= "+history.getHR_Job_ID();
		int HR_List_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_List_ID < 1)
		{
			addLog("Error::No Pay Scale Defined for Job = "+history.getHR_Job_ID());
			//return "Error::No Pay Scale Defined for Job = "+history.getHR_Job_ID();
			sms= "Error::No Pay Scale Defined for Job = "+history.getHR_Job_ID()+" HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		sql = "SELECT rvl.HR_ListLine_ID FROM RV_List rvl WHERE rvl.Value='PS' AND rvl.IsEmployee = 'N' " +
		"AND rvl.HR_List_ID = "+HR_List_ID+" ORDER BY rvl.ValidFrom DESC,rvl.HR_Listline_ID DESC";
		
		int HR_ListLine_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_ListLine_ID < 1)
		{
			addLog("No Pay Scale Line for this Job = "+history.getHR_Job_ID());			
			//return "No Pay Scale Line for this Job = "+history.getHR_Job_ID();
			sms= "Error::No Pay Scale Defined for Job = "+history.getHR_Job_ID()+" HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		X_HR_ListLine listline = new X_HR_ListLine(getCtx(),HR_ListLine_ID,get_TrxName());
		if(ProposedSalary.compareTo(listline.getMinValue()) == -1 ) /** -1=less than, 0=equal , 1=greater than */
		{
			addLog("Too Low Salary.");
			//return "Too Low Salary";
			sms= "Error::Too Low Salary = "+history.getHR_Job_ID()+" HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		else if(ProposedSalary.compareTo(listline.getMaxValue()) == 1 ) /** -1=less than, 0=equal , 1=greater than */
		{
			addLog("Too High Salary.");
			//return "Too High Salary";
			sms= "Error::Too High Salary = "+history.getHR_Job_ID()+" HR_Employee_ID "+history.getHR_Employee_ID();
			return PROCESS_STATUS_FAIL;
		}
		/** Salary range is compatible with the standard */
		/** Now update the salary */
//		if(history.getHR_Promotion_Type().equals(history.PROMOTIONTYPE_Promotion_With_New_Salary))
//		{
//			MHRAttribute att = new MHRAttribute(getCtx(),HR_Attribute_ID,get_TrxName());
//			att.setAmount(ProposedSalary);
//			att.save();
//		}
		
		
		
		/** Now Check if the proposed designation is within the department */
//		sql = "SELECT COUNT(*) FROM HR_Job WHERE HR_Job.HR_Job_ID = "+history.getHR_JobTo_ID()+
//				" AND (HR_Job.HR_Department_ID="+history.getPresent_Department_ID()+" OR HR_Job.HR_Department_ID IS NULL)";
//		
//		if(DB.getSQLValue(get_TrxName(), sql) > 0)
//		{
//			return PROCESS_STATUS_SUCCESS;
//		}
//		else
//		{
//			addLog("Error:: The job is not within the specified Department. Department="+history.getPresent_Department_ID()+ "And Job = "+history.getHR_JobTo_ID());
//		}
		return PROCESS_STATUS_SUCCESS;
		//return PROCESS_STATUS_FAIL;
	}
	public int updatePromotion(MHRHistory history)
	{
		/** Actually change the Job */
		MHREmployee e = new MHREmployee(getCtx(),history.getHR_Employee_ID(),get_TrxName());
		e.setHR_Job_ID(history.getHR_Job_ID());
		if(!e.save())
		{
			log.saveError("PayrollError","Could not Update HR_Job_ID. HR_Employee_ID "+history.getHR_Employee_ID());
			return -1;
		}
		return 1;
	}
	private String bPartnerOwnership (int p_C_BPartner_ID,int p_AD_Org_ID)
	{
		/**
		 * This method is originally written in 
		 * org.compiere.process.OrgOwnership.java
		 */
		log.info ("C_BPartner_ID=" + p_C_BPartner_ID);
			
		String set = " SET AD_Org_ID=" + p_AD_Org_ID;
//		if (p_C_BP_Group_ID > 0)
//			set += " WHERE EXISTS (SELECT * FROM C_BPartner bp WHERE bp.C_BPartner_ID=x.C_BPartner_ID AND bp.C_BP_Group_ID=" + p_C_BP_Group_ID + ")";
//		else
		set += " WHERE C_BPartner_ID=" + p_C_BPartner_ID;
		set += " AND AD_Client_ID=" + getAD_Client_ID() + " AND AD_Org_ID > 0 AND AD_Org_ID<>" + p_AD_Org_ID;
		log.fine("bPartnerOwnership - " + set);

		//	BPartner
		String sql = "UPDATE C_BPartner x " + set;
		int no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_BPartner_ID"));
		
		//	Acct xxx
		sql = "UPDATE C_BP_Customer_Acct x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_AcctSchema_ID"));
		sql = "UPDATE C_BP_Employee_Acct x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_AcctSchema_ID"));
		
		sql = "UPDATE C_BP_Vendor_Acct x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_AcctSchema_ID"));
		
		//	Location
		sql = "UPDATE C_BPartner_Location x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_BPartner_Location_ID"));

		//	Contcat/User
		sql = "UPDATE AD_User x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "AD_User_ID"));
		
		//	BankAcct
		sql = "UPDATE C_BP_BankAccount x " + set;
		no = DB.executeUpdate(sql, get_TrxName());
		//addLog (0,null, new BigDecimal(no), Msg.translate(getCtx(), "C_BP_BankAccount_ID"));

		return " Business partner data updated";
	}	//	bPartnerOwnership

	//added by Tarif

	// ############# created for mleaveapplication same as doit function
		public String leaveAppDoIt(Properties ctx, int recordId, String trxName)
				throws Exception {
			
			//Added by ayesha from HRHistoryProcessing1
			
			int allowedLeave = 0;
			String Processmsg="";
			X_HR_Employee emp = null;
			Date Sdate1 = null;
			//end-----------------
			
			MHRHistory history = new MHRHistory(ctx, recordId, trxName);
			int ad_client_id = 0;
			if (history.getHR_Employee_ID() < 1) {
				log.saveError("PayrollError", "No Employee ID found");
				throw new AdempiereUserError("No Employee ID found");
			} else {
				 emp = new X_HR_Employee(ctx,
						history.getHR_Employee_ID(), trxName);

				// Update the present position of employee for reporting.
				history.setAD_OrgFrom_ID(emp.getAD_Org_ID());
				ad_client_id = emp.getAD_Client_ID();
				history.setHR_DepartmentFrom_ID(emp.getHR_Department_ID());
				history.setHR_JobFrom_ID(emp.getHR_Job_ID());

				type = history.getType();

				if (type.equals(X_HR_History.TYPE_Leave)) {
					
					BigDecimal i = history.getLeaveTaken(); 
					
					long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
					long i2 = i1 -1;
					
					//Sdate = 
					//history.getServiceDate().after(when)
					//Date Sdate2 = new Date(history.getServiceDate().getTime());
					Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
					
					
					/*
					 * Check whether the Leave record exists against this employee.
					 * If found, do nothing. Else create a new record
					 */
					int no = -1;
					String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = "
							+ history.getHR_Employee_ID()
							+ " AND IsActive = 'Y' AND LeaveType = '"
							+ history.getLeaveType() + "'";
					no = DB.getSQLValue(trxName, sql);
					if (no < 1) {
						int res = CreateNewLeave(history.getHR_Employee_ID(),
								history.getLeaveType(), trxName);
						if (res < 0) {
							log.log(Level.SEVERE,
									"Could not create HR_Leave Table for prepear Method");
							throw new AdempiereUserError("Could not create HR_Leave Table for prepear Method");
						}
						/*
						///////////////////----Ayesha for report 
						else {
							String sqld = null;
							sqld="delete from HR_HOSwSummery where work_no= '"+emp.getValue()+"'" +
									"  and trunc(minentry) = '"+history.getServiceDate()+"'" +
									"  and late = '"+history.getLeaveType()+"'";
							PreparedStatement pst3 = DB.prepareStatement(sqld);
							try{
								pst3.executeUpdate();
								pst3.close();
								
							}catch (SQLException e1) {
								// TODO Auto-generated catch block
								e1.printStackTrace();
							}
							BigDecimal i = history.getLeaveTaken(); 
							
							long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
							long i2 = i1 -1;
							Date Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
							String Des = history.getDescription();

							if(Des==null)
								Des = "";
							
							sql = "insert into hr_hoswsummery(work_no,minentry,maxentry,late,remarks) values('"+emp.getValue()+"','"+history.getServiceDate()+"','"+Sdate1+"','"+history.getLeaveType()+"','"+Des+"') ";
							PreparedStatement ssql = DB.prepareStatement(sql);
							System.out.println("\nExecuting query: " +sql);
							ssql.executeUpdate();
							ssql.close();
						}
						//end Ayesha
						  */
						
					}
				}
				if (type.equals(X_HR_History.TYPE_Promotion)) {
					// added by shyamal on 2016-10-02: no need to select depart, it
					// will
					// save current dept.
					history.setHR_Department_ID(emp.getHR_Department_ID());
				}
				if (!history.save()) {
					log.log(Level.SEVERE,
							"Could not save HR_History Table for prepear Method");
					throw new AdempiereUserError("Could not create HR_Leave Table for prepear Method");
				}
				/*
				///////////////////----Ayesha for report 
				else {
					String sqld = null;
					sqld="delete from HR_HOSwSummery where work_no= '"+emp.getValue()+"'" +
							"  and trunc(minentry) = '"+history.getServiceDate()+"'" +
							"  and late = '"+history.getLeaveType()+"'";
					PreparedStatement pst3 = DB.prepareStatement(sqld);
					try{
						pst3.executeUpdate();
						pst3.close();
						
					}catch (SQLException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
					BigDecimal i = history.getLeaveTaken(); 
					
					long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
					long i2 = i1 -1;
					Date Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
					String Des = history.getDescription();

					if(Des==null)
						Des = "";
					
					String sql = "insert into hr_hoswsummery(work_no,minentry,maxentry,late,remarks) values('"+emp.getValue()+"','"+history.getServiceDate()+"','"+Sdate1+"','"+history.getLeaveType()+"','"+Des+"') ";
					PreparedStatement ssql = DB.prepareStatement(sql);
					System.out.println("\nExecuting query: " +sql);
					ssql.executeUpdate();
					ssql.close();
				}
				//end Ayesha
				*/
				// ====================
			}

			/**
			 * add by shyamal on: 10-05-18 full loan amount will be adjusted without
			 * payroll process
			 */

			if (history.isProcessed() && type.equals(X_HR_History.TYPE_Loan)
					&& (history.getLoanStatus()
							.equals(X_HR_History.LOANSTATUS_InProgress))) {
				String msgs = "Paid Amount not equal to Loan Amount, Please check the Adjustment Amount";

				int user_ID = Env.getAD_User_ID(Env.getCtx());
				X_AD_User user = new X_AD_User(Env.getCtx(), user_ID,
						get_TrxName());
				String userName = user.getName();
				String userId = user.getValue();

				BigDecimal TotalAmt = history.getAdjustmentAmountPaid()
						.add(history.getAdjustmentPaymentCount())
						.add(history.getInstallmentPaid());
				BigDecimal TotalAdjustment = history.getAdjustmentAmountPaid()
						.add(history.getAdjustmentPaymentCount());
				if (history.getLoanAmount().compareTo(TotalAmt) == 0) {
					history.setAdjustmentPaymentCount(TotalAdjustment);
					history.setDescription("Adjustment Done By:UserID="
							.concat(userId + ", Name=" + userName + ", Date="
									+ new Date() + " And Adjusted Amt="
									+ history.getAdjustmentAmountPaid()));
					history.setAdjustmentAmountPaid(Env.ZERO);
					history.setLoanStatus(X_HR_History.LOANSTATUS_Completed);
					history.save();
				}

				if (history.getLoanStatus()
						.equals(X_HR_History.LOANSTATUS_Completed)) {
					msgs = "Loan Completed";
				}
				return msgs;
			}
			// end shyamal

			/*
			 * If already processed then do not process it again. We cant put it in
			 * prepare it, because prepare it doesn't return anything.
			 */
			if (history.isProcessed()) {
				log.saveError("PayrollError", "History Already Processed");
				throw new AdempiereUserError(
						"History Already Processed. HR_Employee_ID"
								+ history.getHR_Employee_ID());
			}

			if (type.equals(X_HR_History.TYPE_Increment)) {
				String msg = validationIncrement(history);
				if (!msg.equals(PROCESS_STATUS_SUCCESS))
					throw new AdempiereUserError(msg + "Check log. HR_Employee_ID"
							+ history.getHR_Employee_ID());
				msg = updateSalary(history);
				if (msg.equals(PROCESS_STATUS_SUCCESS)) {
					history.setProcessed(true);
					if (!history.save()) {
						log.saveError("PayrollError", "Could not update basic."
								+ history.getHR_Employee_ID());
						throw new AdempiereUserError(
								msg + " Check log. HR_Employee_ID"
										+ history.getHR_Employee_ID());
					} else {
						return "Salary Updated For Employee = "
								+ history.getHR_Employee_ID();
					}
				} else {
					log.saveError("PayrollError",
							msg + " HR_Employee_ID" + history.getHR_Employee_ID());
					throw new AdempiereUserError(msg + "Check log. HR_Employee_ID"
							+ history.getHR_Employee_ID());
				}

			} else if (type.equals(X_HR_History.TYPE_Transfer)) // Transfer
			{
				/*
				 * Transfer = Change of Organization,Department,Job In case of
				 * Organization Change, we must use OrgOwnership.
				 */
				int n = -1;
				n = validationTransfer(history);
				if (n < 0)
					throw new AdempiereUserError(
							sms + " HR_Employee_ID" + history.getHR_Employee_ID());
				String info = updateTransfer(history);
				if (!info.equals(PROCESS_STATUS_FAIL)) {

					history.setProcessed(true);
					if (!history.save()) {
						log.saveError("PayrollError",
								"Could not Update History. HR_Employee_ID "
										+ history.getHR_Employee_ID());
						throw new AdempiereUserError(info + "HR_Employee_ID"
								+ history.getHR_Employee_ID());
					}
					return PROCESS_STATUS_SUCCESS + ":" + info;
				} else
					throw new AdempiereUserError(
							info + "HR_Employee_ID" + history.getHR_Employee_ID());
			} else if (type.equals(X_HR_History.TYPE_Promotion)) // Promotion
			{
				/*
				 * 1.Check the validity of the Promotion By Org,Dept,Job 2.If New
				 * Salary/Increment is given, Then Check after New Salary/Increment
				 * whether it is compatible with new job
				 */
				String status = validationPromotion(history);

				if (!status.equals(PROCESS_STATUS_SUCCESS))
					throw new AdempiereUserError(
							sms + "HR_Employee_ID" + history.getHR_Employee_ID());
				int n = updatePromotion(history);
				if (n == 1) {
					history.setProcessed(true);
					if (!history.save()) {
						log.saveError("PayrollError",
								"Could not Update History. HR_Employee_ID "
										+ history.getHR_Employee_ID());
						throw new AdempiereUserError(
								" Could not Update History. HR_Employee_ID"
										+ history.getHR_Employee_ID());
					}
					addLog("Promoted::" + history.getValue());
					return PROCESS_STATUS_SUCCESS + "Promoted::"
							+ history.getValue();
				} else
					throw new AdempiereUserError(
							" Could not Update History. HR_Employee_ID"
									+ history.getHR_Employee_ID());
			} else if (type.equals(X_HR_History.TYPE_Leave)) // Leave
			{
				

				/* If this is a leave application, then get the row in hr_leave, for that leave type,
				 * update the leave taken. 
				 */
				
				String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
		
				int HR_Leave_ID = DB.getSQLValue(trxName, sql,history.getHR_Employee_ID());
				if(HR_Leave_ID > 0)//means leave record found
				{
					X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,trxName);
					/*
					 * Leave is either half day or full day. other fraction, negative or zero day is invalid 
					 */
					if(history.getLeaveTaken().signum() != 1) //zero or negative entry
					{
						//log.saveError("PayrollError", "Zero OR Negative entry for leave days.");
						return PROCESS_STATUS_FAIL+"Zero OR Negative entry for leave days.";
					}
					if((history.getLeaveTaken().remainder(new BigDecimal("0.5"))).compareTo(Env.ZERO) != 0 )
					{
						//addLog("");
						return PROCESS_STATUS_FAIL+"Enter Integer or multiple of 0.5 for leave days.";
					}
					
					///Added by shyamal
					if(history.getLeaveType().equals("ALL") || history.getLeaveType().equals("CLL") || history.getLeaveType().equals("ULL"))
					{
						leave.setTotalLeaveTaken(history.getLeaveTaken());
						//leave.save();
						if(!leave.save()) {
							return PROCESS_STATUS_FAIL+"Leave not saved";
						}
						
					history.setProcessed(true);
						//history.save();
						if(!history.save()) {
							return PROCESS_STATUS_FAIL+"history not saved";
						}
						
						
						Processmsg= "1";
					}
					///end shyamal
					/*
					 * If Remaining leave is not sufficient, then block the leave application
					 */
					//sql = "SELECT Col_1 FROM RV_List WHERE Value = '"+X_HR_Concept.TYPE_Absent+"' AND Name = '"+history.getLeaveType()+"'";
					if(!history.getLeaveType().equalsIgnoreCase("OLP") && !history.getLeaveType().equalsIgnoreCase("OLU"))
					{
						
						StringBuffer sql1 = new StringBuffer("");
						sql1.append("SELECT qty FROM hr_leavetype WHERE Value = '"+history.getLeaveType()+"'");
						System.out.println(sql1);
						//allowedLeave = DB.getSQLValue(get_TrxName(), sql);
						PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), trxName);;
						ResultSet rs = pstmt.executeQuery();
						while(rs.next())
						{
							allowedLeave = rs.getInt(1);
						}
						
						//============== Annualleave as application form
						if(history.getLeaveType().equalsIgnoreCase("ALV")) {
							
							BigDecimal countAnnual = new BigDecimal(0);
							countAnnual = getAlllowedAnnualleave(history.getHR_Employee_ID() ,allowedLeave, trxName )	;					
							allowedLeave =0;
							allowedLeave = countAnnual.intValue();
							
						}
						//end
						
						if(allowedLeave < 0)
							return PROCESS_STATUS_FAIL+"Leave record not found. Create Leave Limit. Value="+X_HR_Concept.TYPE_Absent+". Name="+history.getLeaveType();
					}
					
					Date now = new Date();
					int year = now.getYear() + 1900;
					
					
					sql = 	""+
							"SELECT COALESCE(sum(leavetaken),0) FROM hr_history WHERE  HR_Employee_ID = '"+history.getHR_Employee_ID()+"'"+
							" and processed = 'Y' and date_part('year',cast(servicedate as date)) =" +year+
							" and leavetype = '"+history.getLeaveType()+"'"+
							"";
					//BigDecimal TotalLeaveTaken = DB.getSQLValueBD(get_TrxName(), sql , history.getHR_Employee_ID());
					BigDecimal TotalLeaveTaken = DB.getSQLValueBD(trxName, sql);
					
					//sql = "SELECT TotalLeaveTaken FROM HR_Leave WHERE AD_Client_ID = "+getAD_Client_ID()+" AND HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
					if(TotalLeaveTaken == null)
					{
						TotalLeaveTaken = Env.ZERO;
					}
					
					if(!history.getLeaveType().equalsIgnoreCase("OLP") && !history.getLeaveType().equalsIgnoreCase("OLU"))
					{
						if(new BigDecimal(allowedLeave).subtract(TotalLeaveTaken.add(history.getLeaveTaken() ) ).signum() < 0 )
						{
						//FDialog
						//FDialog.info(, this, "Message ","Not enough leave left from this category. Choose different category."+history.getLeaveType());
						return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
						//Processmsg= "01";
					}
				    }
					leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().add(history.getLeaveTaken()));
					java.sql.Timestamp minentry = history.getServiceDate(); //priyanka@jul10,2013 for leave entry in hr_hoswsummery table 
					String Des = history.getDescription();
					
					String sqld = null;
					sqld="delete from HR_HOSwSummery where work_no= '"+emp.getValue()+"'" +
							"  and trunc(minentry) = '"+history.getServiceDate()+"'" +
							"  and late = '"+history.getLeaveType()+"'";
					PreparedStatement pst3 = DB.prepareStatement(sqld, trxName);
					try{
						pst3.executeUpdate();
						pst3.close();
						
					}catch (SQLException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
					
					
					
					if(Des==null)
						Des = "";
					Timestamp createddate=new Timestamp(System.currentTimeMillis());
				//	sql = "insert into hr_hoswsummery(work_no,minentry,maxentry,late,remarks,created,updated,createdby,updatedby) values('"+emp.getValue()+"','"+minentry+"','"+Sdate1+"','"+history.getLeaveType()+"','"+Des+"','"+createddate+"','"+createddate+"','"+login_user_ID+"','"+login_user_ID+"') ";
					//special character issue -ayesha@03jul22
					if(Des.contains("'")) {
						Des=Des.replaceAll("'", "");
					}
					/*
					sql = "insert into hr_hoswsummery
					(work_no,minentry,maxentry,late,remarks,created,updated,createdby,updatedby) 
					values('"+emp.getValue()+"','"+minentry+"','"+Sdate1+"','"+history.getLeaveType()+"',$$"+Des+"$$,'"+createddate+"','"+createddate+"','"+login_user_ID+"','"+login_user_ID+"') ";

					PreparedStatement ssql = DB.prepareStatement(sql, trxName);
					System.out.println("\nExecuting query: " +sql);
					try {
					int no = ssql.executeUpdate();
					if(no <= 0) {
						return PROCESS_STATUS_FAIL+"No valid leave record to update.";
					}
					ssql.close();
					}catch (Exception e) {
						String err = e.getMessage();
						System.out.println("err: "+err);
						return PROCESS_STATUS_FAIL+ e.getMessage();
					}
					*/
					X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),0,trxName);
			        hosw.setWorkNo(emp.getValue());
			        hosw.setMinentry(minentry);
			        hosw.setMaxentry(new Timestamp(Sdate1.getTime()));
			        hosw.setLate(history.getLeaveType());
			        hosw.setRemakrs(Des);
			        if(!hosw.save()) {
			        	return PROCESS_STATUS_FAIL+"No valid leave record to update.";
			        }	
					
					///////////////////////////for attendance//////////////////
					
					if(history.getLeaveTaken().equals(new BigDecimal(.5)))
					{
						
						sql = "select minentry,maxentry,hr_hoswsummery_ID from hr_hoswsummery where trunc(minentry) = '"+minentry+"' and work_no='"+emp.getValue()+"' and late not like '%LV%'  and late not like '%MAL%' and late not like '%OL%' ";
						PreparedStatement pst1 = DB.prepareStatement(sql,trxName);
						System.out.println("\nExecuting query: " +sql);
						try
						{
							ResultSet rset = pst1.executeQuery();
							if(rset.next())
							{
								java.sql.Timestamp cminentry = rset.getTimestamp(1);
								java.sql.Timestamp cmaxentry = rset.getTimestamp(2);
								String time11 = null;
								int hr_hoswsummery_ID =rset.getInt(3);
								
								String name = getDayName(cminentry,Locale.US);
								SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HHmmss");
								String dt2 = formatter.format(cminentry);
								BigDecimal point = Env.ZERO;
								
								
								StringTokenizer strt = new StringTokenizer(dt2, " ") ;
								while(strt.hasMoreTokens())
								{
									String date11 = strt.nextToken();
									time11 = strt.nextToken();
								
								}
								Integer j = Integer.parseInt(time11);
								if(Des!=null)
								{
									if(Des.startsWith("1"))
									{
										
										String time2 = "133100";
										Integer k = Integer.parseInt(time2);
										
										if(j>k)
										{
											Des = "Yes";
											if(k <= j && j <= Integer.parseInt("143059") )
											{
												point = new BigDecimal(1);
											}
											else if(Integer.parseInt("143100") <= j  )
											{
												point = new BigDecimal(2);
												
											}
											
										}
										else
										{
											Des = "No";
										}
										
									}
									if(Des.startsWith("2"))
									{

										String time1 = "090100";
										Integer i = Integer.parseInt(time1);
										
										
										if (j > i)
										{
											Des = "Yes";
											
											if(i <= j && j <= Integer.parseInt("100059"))
											{
												point = new BigDecimal(1);
											}
											else if(Integer.parseInt("100100")<= j && j<= Integer.parseInt("110059"))
											{
												point = new BigDecimal(2);
												
											}
											else if(Integer.parseInt("110100")<= j && j<= Integer.parseInt("120059"))
											{
												point = new BigDecimal(3);
											}
											else
											{
												point = new BigDecimal(.5);
											}
											
										
										}
										else
										{
											Des = "No";  
										}
										
										
									}
									
								}
								/*
								sql = "update hr_hoswsummery set point = '"+point+"',late = '"+Des+"' where trunc(minentry) = '"+minentry+"' 
								and work_no='"+emp.getValue()+"' and late not like '%LV%'  and late not like '%MAL%' and late not like '%OL%'";
								PreparedStatement pst2 = DB.prepareStatement(sql,trxName);
								System.out.println("\nExecuting query: " +sql);
								//pst2.executeUpdate();
								
								try {
									int no = pst2.executeUpdate();
									if(no <= 0) {
										return PROCESS_STATUS_FAIL+"No valid leave record to update.";
									}
									ssql.close();
								}catch (Exception e) {
									String err = e.getMessage();
									System.out.println("err: "+err);
									return PROCESS_STATUS_FAIL+ e.getMessage();
								}
								*/
								X_HR_HOSwSummery hosw2 = new X_HR_HOSwSummery(Env.getCtx(),hr_hoswsummery_ID,trxName);
								hosw2.setPoint(point);
								hosw2.setLate(Des);
								if(!hosw2.save()) {
									return PROCESS_STATUS_FAIL+"No valid leave record to update.";
								}																
							}							
						}
						catch (SQLException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						
						
					}
					
					
					
					
					
					
					//}
					//leave.save();
					if(!leave.save())
						return PROCESS_STATUS_FAIL+"leave not saved";
					
				}
				else
				{
					return PROCESS_STATUS_FAIL+"No valid leave record to update.";
				}
				/*
				 * Now set it processed
				 */
				//int n = setProcessed();
				history.setProcessed(true);
				//history.save();
				
				if(!history.save())
					return PROCESS_STATUS_FAIL+"leave not saved";
				
				Processmsg= "1";
			
				
				
				
				//=================================Tarif vhaiya
				/*
				 * If this is a leave application, then get the row in hr_leave, for
				 * that leave type, update the leave taken.
				//

				String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"
						+ history.getLeaveType() + "'";

				int HR_Leave_ID = DB.getSQLValue(get_TrxName(), sql,
						history.getHR_Employee_ID());
				if (HR_Leave_ID > 0)// means leave record found
				{
					X_HR_Leave leave = new X_HR_Leave(ctx, HR_Leave_ID, trxName);
					/*
					 * Leave is either half day or full day. other fraction,
					 * negative or zero day is invalid
					 //
					if (history.getLeaveTaken().signum() != 1) // zero or negative
																// entry
					{
						// log.saveError("PayrollError",
						// "Zero OR Negative entry for leave days.");
						throw new AdempiereUserError(
								" Zero OR Negative entry for leave days. HR_Employee_ID"
										+ history.getHR_Employee_ID());
					}
					if ((history.getLeaveTaken().remainder(new BigDecimal("0.5")))
							.compareTo(Env.ZERO) != 0) {
						// addLog("");
						throw new AdempiereUserError(
								"Enter Integer or multiple of 0.5 for leave days. HR_Employee_ID"
										+ history.getHR_Employee_ID());
					}

					/*
					 * If Remaining leave is not sufficient, then block the leave
					 * application
					 //
					sql = "SELECT Col_1 FROM RV_List WHERE Value = '"
							+ X_HR_Concept.TYPE_Absent + "' AND Name = '"
							+ history.getLeaveType() + "'";
					int allowedLeave = DB.getSQLValue(trxName, sql);
					if (allowedLeave < 0)
						throw new AdempiereUserError(
								"Leave record not found. Create Leave Limit. Value="
										+ X_HR_Concept.TYPE_Absent + ". Name="
										+ history.getLeaveType()
										+ " HR_Employee_ID "
										+ history.getHR_Employee_ID());

					sql = "SELECT TotalLeaveTaken FROM HR_Leave WHERE AD_Client_ID = "
							+ ad_client_id
							+ " AND HR_Employee_ID = ? AND LeaveType = '"
							+ history.getLeaveType() + "'";
					BigDecimal TotalLeaveTaken = DB.getSQLValueBD(trxName, sql,
							history.getHR_Employee_ID());

					if (TotalLeaveTaken == null) {
						throw new AdempiereUserError(
								"No leave record . HR_Employee_ID "
										+ history.getHR_Employee_ID());
					} else if (new BigDecimal(allowedLeave)
							.subtract(TotalLeaveTaken.add(history.getLeaveTaken()))
							.signum() < 0) {
						throw new AdempiereUserError(
								" Not enough leave left from this category. Choose different category. HR_Employee_ID "
										+ history.getHR_Employee_ID());
					}
					leave.setTotalLeaveTaken(leave.getTotalLeaveTaken()
							.add(history.getLeaveTaken()));
					if (!history.save()) {
						log.saveError("PayrollError",
								"Could not Update History. HR_Employee_ID "
										+ history.getHR_Employee_ID());
						throw new AdempiereUserError(
								"Could not Update History. HR_Employee_ID "
										+ history.getHR_Employee_ID());
					}

				} else {
					throw new AdempiereUserError(
							"No valid leave record to update. HR_Employee_ID "
									+ history.getHR_Employee_ID());
				}
				/*
				 * Now set it processed
				 //
				// int n = setProcessed();
				history.setProcessed(true);
				if (!history.save()) {
					log.saveError("PayrollError",
							"Could not Update History. HR_Employee_ID "
									+ history.getHR_Employee_ID());
					throw new AdempiereUserError("PayrollError",
							"Could not Update History. HR_Employee_ID "
									+ history.getHR_Employee_ID());
				}
				*/
				
				
				
				
				
				//----------------update leave
				int k =0;
				String LeaveType=history.getLeaveType();
				Timestamp startDate =history.getServiceDate();
				if(Processmsg.compareTo("1") == 0 )
				{
					if(LeaveType.equals("ALL") || LeaveType.equals("CLL") || LeaveType.equals("ULL"))
					{
						k=1;
					}
					else
					{
					k = Update_Leave(emp.getHR_Employee_ID(),startDate,LeaveType,trxName,history.getHR_History_ID(),history.getAD_Org_ID());
					}
					if(k != 0)
					{
						
						//info =  "Leave Created For Employee Attendance ID "+k;
					}
					else
					{
						return PROCESS_STATUS_FAIL;
					}
				}
				else if(Processmsg.compareTo("01") == 0)
				{
					return PROCESS_STATUS_FAIL;
					//return;
				}
				else
				{
					return PROCESS_STATUS_FAIL;
				}
				

				return PROCESS_STATUS_SUCCESS;
			}
			if (type.equals(X_HR_History.TYPE_Loan)) {
				/*
				 * Add the loan to this employee attribute. Assume that a concept
				 * with name Loan is already created. If an employee is already
				 * added to an concept, then a new loan type is created. \ Then the
				 * attribute is added to this newly created concept.
				 */
				MHREmployee e = new MHREmployee(getCtx(),
						history.getHR_Employee_ID(), get_TrxName());
				/*
				 * Asad @ Sysnova. 18 April, 2010 Loan Loan must be added to the
				 * attribute under the concept "Loan" Manually. Get those loan type
				 * concept that does not have an attribute of this employee.
				 */

				String sql = "(SELECT distinct c.HR_Concept_ID FROM HR_Attribute a RIGHT OUTER JOIN HR_Concept c ON(a.HR_Concept_ID = c.HR_Concept_ID) "
						+ " WHERE c.Type = '" + X_HR_History.TYPE_Loan
						+ "' AND c.IsActive='Y') ";// / +
				// / " EXCEPT " +
				// /
				// " (SELECT c.HR_Concept_ID FROM HR_Attribute a JOIN HR_Concept c
				// ON(a.HR_Concept_ID = c.HR_Concept_ID "
				// +
				// /
				// " AND a.C_BPartner_ID = "+e.getC_BPartner_ID()+") WHERE c.Type =
				// '"+X_HR_History.TYPE_Loan+"' AND c.IsActive='Y') "
				// +
				// / " ORDER BY HR_Concept_ID";

				int HR_Concept_ID = DB.getSQLValue(get_TrxName(), sql);

				if (HR_Concept_ID < 1) {
					log.saveError("no loan concept found", "");
					throw new AdempiereUserError("no loan concept found");
				}

				history.setLoanStatus(X_HR_History.LOANSTATUS_InProgress);
				history.setProcessed(true);

				if (!history.save()) {
					log.saveError("PayrollError",
							"Could not Update History. HR_Employee_ID "
									+ history.getHR_Employee_ID());
					throw new AdempiereUserError(
							"Could not Update History. HR_Employee_ID "
									+ history.getHR_Employee_ID());
				}
				return "Manually Add this Concept";// / (HR_Concept_ID=
													// "+attribute.getHR_Concept_ID()+")
													// to payroll definition";

			} // Type Loan

			/**
			 * department and designation change part
			 */
			else if (type.equals("DDC")) {

				TO_Department_ID = history.getHR_Department_ID();
				TO_Job_ID = history.getHR_Job_ID();

				X_HR_Employee e = new X_HR_Employee(getCtx(),
						history.getHR_Employee_ID(), get_TrxName());

				if (TO_Department_ID > 0
						&& TO_Department_ID == e.getHR_Department_ID()) {
					log.saveError("PayrollError",
							"Dept and Job are same as present. Nothing to change.HR_Employee_ID "
									+ history.getHR_Employee_ID());
					sms = "Dept and Job are same as present.";
					return sms;
				}
				if (TO_Job_ID > 0 && TO_Job_ID == e.getHR_Job_ID()) {
					log.saveError("PayrollError",
							"Job are same as present. Nothing to change.HR_Employee_ID "
									+ history.getHR_Employee_ID());
					sms = "Job are same as present.";
					return sms;
				}
				if (TO_Department_ID > 0) {
					e.setHR_Department_ID(TO_Department_ID);
				}
				if (TO_Job_ID > 0) {
					e.setHR_Job_ID(TO_Job_ID);
				}
				if (!e.save()) {
					log.warning(
							"Could not Inactive Employee From Business Partner. HR_Employee_ID "
									+ history.getHR_Employee_ID());
					throw new AdempiereUserError("Could not update. HR_Employee_ID "
							+ history.getHR_Employee_ID());
				}
				if (TO_Department_ID == 0) {
					history.setHR_DepartmentFrom_ID(0);
				}
				if (TO_Job_ID == 0) {
					history.setHR_JobFrom_ID(0);
				}
				history.setProcessed(true);
				if (!history.save()) {
					log.warning("Could not Update History. HR_Employee_ID "
							+ history.getHR_Employee_ID());
					throw new AdempiereUserError(
							"Could not Update History. HR_Employee_ID "
									+ history.getHR_Employee_ID());
				}
				return PROCESS_STATUS_SUCCESS;
			}
			// end

			/**
			 * Asad @ Sysnova 25 October, 2009 Termination of employee. In this case
			 * update the employee status. and make the record processed.
			 */
			if (type.equals(X_HR_History.TYPE_Termination)) {
				// status = next statu
				// statuscode = present status

				// make inactive from Business Partner and Employee
				if (history.getHR_Employee_ID() < 1)
					return PROCESS_STATUS_FAIL;
				MHREmployee e = new MHREmployee(getCtx(),
						history.getHR_Employee_ID(), get_TrxName());

				/**
				 * blocked by shyamal on : 27-02-16 BP should be active
				 */
				/*
				 * X_C_BPartner bp = new
				 * X_C_BPartner(getCtx(),e.getC_BPartner_ID(),get_TrxName());
				 * bp.setIsActive(false); if(!bp.save()) {
				 * log.saveError("PayrollError"
				 * ,"Could not Inactive Employee From Business Partner. HR_Employee_ID "
				 * +history.getHR_Employee_ID()); throw new AdempiereUserError
				 * ("Could not Inactive Employee From Business Partner. HR_Employee_ID "
				 * +history.getHR_Employee_ID());
				 * 
				 * }
				 */

				// inactive all assign attribute for this BP
				DB.executeUpdate(
						"update hr_attribute set isactive='N' where C_BPartner_ID = "
								+ e.getC_BPartner_ID() + "",
						get_TrxName());
				// end by shyamal

				e.setStatus(history.getStatus());
				e.setIsActive(false);
				if (!e.save()) {
					log.warning(
							"Could not Inactive Employee From Business Partner. HR_Employee_ID "
									+ history.getHR_Employee_ID());
					throw new AdempiereUserError(
							"Could not Inactive Employee From Business Partner. HR_Employee_ID "
									+ history.getHR_Employee_ID());
				}
				history.setProcessed(true);
				if (!history.save()) {
					log.warning("Could not Update History. HR_Employee_ID "
							+ history.getHR_Employee_ID());
					throw new AdempiereUserError(
							"Could not Update History. HR_Employee_ID "
									+ history.getHR_Employee_ID());
				}
				return PROCESS_STATUS_SUCCESS;

			}
			if (type.equals(X_HR_History.TYPE_Confirmation)) {
				if (history.getHR_Employee_ID() < 1)
					throw new AdempiereUserError("Could not find HR_Employee_ID");
				history.setProcessed(true);
				if (!history.save()) {
					log.warning("Could not Update History");
					throw new AdempiereUserError(
							"Could not Update History. HR_Employee_ID "
									+ history.getHR_Employee_ID());
				}
				return PROCESS_STATUS_SUCCESS;

			}
			if (type.equals(X_HR_History.TYPE_ProbationExtend)) {
				if (history.getHR_Employee_ID() < 1)
					throw new AdempiereUserError("Could not find HR_Employee_ID. ");
				history.setProcessed(true);
				if (!history.save()) {
					log.warning("Could not Update History");
					throw new AdempiereUserError(
							"Could not Update History. HR_Employee_ID "
									+ history.getHR_Employee_ID());
				}
				return PROCESS_STATUS_SUCCESS;

			}

			throw new AdempiereUserError(
					"Does not match any terms and condition. HR_Employee_ID "
							+ history.getHR_Employee_ID());
		}
		
		

		private int CreateNewLeave(int HR_Employee_ID, String LeaveType ,String trxName) 
		{
			/* ID = 0 creates new record. */
			X_HR_Leave leave= new X_HR_Leave(getCtx(),0,trxName);
			leave.setHR_Employee_ID(HR_Employee_ID);
			leave.setLeaveType(LeaveType);
			leave.setTotalLeaveTaken(Env.ZERO);
			if(!leave.save()){
				log.warning("Could not save HR_Leave Table");
				return -1;
			}
			return 0;
		}
		
		//===========by ayesha
		private BigDecimal getAlllowedAnnualleave(int hr_Employee_ID, int allowedLeave, String trxName) {
			
			BigDecimal countAnnual = new BigDecimal(0);
			MHREmployee  emp =new MHREmployee(Env.getCtx(), hr_Employee_ID, trxName);
			String empGrp = emp.getHR_Employee_Group();
			Date startDate =emp.getStartDate();
			
			BigDecimal number15 = new BigDecimal(allowedLeave);
			
			
			try {

				//BigDecimal number15 = new BigDecimal(15);
				BigDecimal number365 = new BigDecimal(365);
				BigDecimal number18 = new BigDecimal(18);
				Calendar currentDate = Calendar.getInstance();
				boolean encashment = IsEncashment(emp.getC_BPartner_ID());

				Calendar firstDayOfYear = Calendar.getInstance();
				firstDayOfYear.set(Calendar.DAY_OF_MONTH, 1);
				firstDayOfYear.set(Calendar.MONTH, 0);

				Calendar permanentDate = Calendar.getInstance();
				permanentDate.setTime(startDate);
				permanentDate.add(Calendar.MONTH, 12);

				long pDate = permanentDate.getTimeInMillis();
				long fdoy = firstDayOfYear.getTimeInMillis();
				long cdoy = currentDate.getTimeInMillis();

				if (empGrp.contains("MT")) {
					//if (encashment) //block by ayesha as al data exists in AL history table @13jan2026@
					{

						// Calendar firstDayOfYear = Calendar.getInstance();
						// firstDayOfYear.set(Calendar.DAY_OF_MONTH, 1);
						// firstDayOfYear.set(Calendar.MONTH, 0);
						//
						//
						// long fdoy = firstDayOfYear.getTimeInMillis();
						// long cdoy = currentDate.getTimeInMillis();

						long timeInMil = cdoy - fdoy;
						long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
								TimeUnit.MILLISECONDS)) + 1;

						countAnnual = ((number15.divide(number365, 3,
								RoundingMode.HALF_UP)).multiply(new BigDecimal(
								totalDayInMil)));
					}
					/*
					else {
						// Calendar permanentDate = Calendar.getInstance();
						// permanentDate.setTime(startDate);
						// permanentDate.add(Calendar.MONTH, 12);
						//
						// long pDate = permanentDate.getTimeInMillis();

						long timeInMil = cdoy - pDate;
						long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
								TimeUnit.MILLISECONDS)) + 1;

						// 15+((15/365)*timeInMil)
						countAnnual = number15.add((number15.divide(number365, 3,
								RoundingMode.HALF_UP)).multiply(new BigDecimal(
								totalDayInMil)));

					}
					*/
				} else {
					BigDecimal totalNumPresent = new BigDecimal(0);
					if (encashment) {
						totalNumPresent = this.TotalPresentDays("encashment",startDate,hr_Employee_ID);
						// long cdoy = currentDate.getTimeInMillis();

						// long timeInMil = cdoy- fdoy;
						// long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
						// TimeUnit.MILLISECONDS))+1;

					} else {

						// long cdoy = currentDate.getTimeInMillis();
						totalNumPresent = this.TotalPresentDays("no encashment",startDate,hr_Employee_ID);
						// long timeInMil = pDate - cdoy;
						// long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
						// TimeUnit.MILLISECONDS))+1;

						// 15+((15/365)*timeInMil)
						// countAnnual =
						// number15.add((number15.divide(number365)).multiply(new
						// BigDecimal(totalDayInMil)));

					}

					countAnnual = totalNumPresent.divide(number18, 3,
							RoundingMode.HALF_UP);

				}
			} catch (Exception e) {
				countAnnual = new BigDecimal(0);
			}
			
			//getOpening @29dec2025@ayesha
			BigDecimal Opening_annualLV = getOpeningAnnualLV(hr_Employee_ID);
			countAnnual = countAnnual.add(Opening_annualLV);
			//
			
			return countAnnual;
		}
		
		private boolean IsEncashment(int m_C_BPartner_ID) {

			String sql = "select 1 from hr_process as pro join hr_movement as mov on mov.hr_process_id = pro.hr_process_id where mov.c_bpartner_id='"
					+ m_C_BPartner_ID + "' AND name like '%Annual Leave%'";

			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					return true;
				}
				rs.close();
				pstmt.close();

			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
				return false;
			}
			return false;
		}
		
		private BigDecimal TotalPresentDays(String type, Date startDate, int hr_employee_id) {
			BigDecimal count = new BigDecimal(0);
			Calendar calendar = Calendar.getInstance();
			Calendar calendarEmp = Calendar.getInstance();
			int year = calendar.get(Calendar.YEAR);
			String currentYear = String.valueOf(year);
			String curYear = currentYear.substring(currentYear.length() - 2);
			calendarEmp.setTime(startDate);
			int empStartYear = calendarEmp.get(Calendar.YEAR);
			String startYear = String.valueOf(empStartYear);
			String staYear = startYear.substring(startYear.length() - 2);

			String sql = "";
			if (type == "encashment") {
				sql = "select SUM(present) from hr_attendance as att"
						+ " join hr_period as per on per.hr_period_id=att.hr_period_id"
						+ " where hr_employee_id='" + hr_employee_id + "'"
						+ " AND (name like '%" + currentYear + "' OR name like '%"
						+ curYear + "')" + " AND (name not like '%Eid%'"
						+ " AND name not like 'Annual Leave%')";
			} else {
				sql = "select SUM(present) from hr_attendance as att"
						+ " join hr_period as per on per.hr_period_id=att.hr_period_id"
						+ " where hr_employee_id='" + hr_employee_id + "'"
						+ " AND ((name like '%" + currentYear + "' OR name like '%"
						+ curYear + "') OR (name like '%" + startYear
						+ "' OR name like '%" + staYear + "'))"
						+ " AND (name not like '%Eid%'"
						+ " AND name not like 'Annual Leave%')";
			}

			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					count = rs.getBigDecimal(1);
				}
				rs.close();
				pstmt.close();

			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}

			return count;

		}
		
	//End tarif
		
		//---from HRHistoryProcessing
		public static final String getDayName(final java.sql.Timestamp minentry, final java.util.Locale locale)
	    {
	     SimpleDateFormat df=new SimpleDateFormat("EEEE",locale);
	     return df.format(minentry);
	    }
		private int Update_Leave(int HR_Employee_ID, Timestamp startDate, String LeaveType,String trxName,int HR_Attribute_ID,int  AD_Org_ID) throws SQLException {
			// TODO Auto-generated method stub
			
			StringBuffer sql = new StringBuffer("");
			//Trx trx = null;
			//trx = Trx.get(get_TrxName(), true);
			PreparedStatement pstmt=null;
			ResultSet rs=null;
			ResultSet rs1=null;
			ResultSet rs2=null;
			ResultSet rs3=null;
			ResultSet rs4=null;
			Integer HR_Period_ID = 0;
			Timestamp startdate = null;
			Timestamp enddate = null;
			//Integer HR_Employee_ID = 0;
			//Integer AD_Org_ID = 0;
			BigDecimal present = Env.ZERO;
			//BigDecimal a = new BigDecimal(1);
			boolean active = true;
			PreparedStatement sql1;
			int HR_Attendance_ID = 0;

			
			if(HR_Employee_ID > 0)
			{
				sql = new StringBuffer("");
				sql.append("SELECT hr_period_id,startdate,enddate from hr_period where cast('"+startDate+"' as date) between cast(startdate as date) and cast(enddate as date)");
				System.out.println(sql);
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs1 = pstmt.executeQuery();
				
				
				if(rs1.next())
				{
					HR_Period_ID = rs1.getInt(1);
					startdate = rs1.getTimestamp(2);
					enddate = rs1.getTimestamp(3);
				}
				rs1.close();
				pstmt.close();
				
				
				if(HR_Period_ID > 0)
				{
				String sqld = ("SELECT HR_Attendance_ID FROM HR_Attendance WHERE HR_EMPLOYEE_ID = '"+HR_Employee_ID+"'"
							+ " AND HR_PERIOD_ID = '"+HR_Period_ID+"'"
							);
				System.out.println(sqld);
				pstmt = DB.prepareStatement(sqld.toString(),trxName);
				rs2 = pstmt.executeQuery();
				if(rs2.next())
				{
					HR_Attendance_ID = rs2.getInt(1);
					System.out.println("HR_Attendance_ID " +HR_Attendance_ID);
					
				}
				pstmt.close();
				rs2.close();

					
					
				if(HR_Attribute_ID != 0)
				{
					X_HR_History HRHistory = new X_HR_History(Env.getCtx(),HR_Attribute_ID,trxName);
					present = HRHistory.getLeaveTaken();
					String LType = HRHistory.getLeaveType();
				}
				
				
				if(HR_Attendance_ID > 0)
				{
					X_HR_Attendance HRAttendance = new X_HR_Attendance(Env.getCtx(),HR_Attendance_ID,trxName);
					System.out.println("object created");
					
					if(LeaveType.contains("CLV"))
					{
						
							HRAttendance.setCasualLeave((HRAttendance.getCasualLeave()).add(present));
						
					}
					else if(LeaveType.contains("MLV"))
					{
						
							HRAttendance.setMedicalLeave((HRAttendance.getMedicalLeave()).add(present));
						
					}
					else if(LeaveType.contains("ALV"))
					{
						
							HRAttendance.setAnnualLeave((HRAttendance.getAnnualLeave()).add(present));
						
					}
					
					else if(LeaveType.contains("Unauthorized Absent"))
					{
						
							HRAttendance.setUnauthorizedAbsent((HRAttendance.getUnauthorizedAbsent()).add(present));
					}
						
					else if(LeaveType.contains("OLP"))
					{
						
							HRAttendance.setOtherLeave1((HRAttendance.getOtherLeave1()).add(present));
						
					}
					//else if(LeaveType.contains("Weekly Holiday"))
						//HRAttendance.setWeeklyHoliday(present);
					else if(LeaveType.contains("OLU"))
					{
						
							HRAttendance.setOtherLeave2((HRAttendance.getOtherLeave2()).add(present));
						
					//else if(LeaveType.contains("Festival Holiday"))
						//HRAttendance.setFestivalHoliday(present);
					}
					else if(LeaveType.contains("MAL"))
					{
						
							HRAttendance.setMaternityLeave((HRAttendance.getMaternityLeave()).add(present));
						
					}
				//added by shyamal: when any leave is entered then increase leave and decrease UnauthAbsent (if unAuth>0)	
					
					if((!LeaveType.equals("ALL") && !LeaveType.equals("CLL") && !LeaveType.equals("ULL")))
					{
						BigDecimal remUnAuthAbsent=Env.ZERO;
						if( HRAttendance.getUnauthorizedAbsent().compareTo(Env.ZERO)==1 )
						{
							remUnAuthAbsent=HRAttendance.getUnauthorizedAbsent().subtract(present);
						}
						
						if(remUnAuthAbsent.compareTo(Env.ZERO)==-1)
						{
							HRAttendance.setUnauthorizedAbsent(Env.ZERO);
						}
						else
						{
							HRAttendance.setUnauthorizedAbsent(remUnAuthAbsent);
						}
					}
					
					
					Boolean is_Save=HRAttendance.save();
					if(is_Save==false)
						throw new AdempiereException("Data Not Updated in HR_Attendance For employee" +rs.getInt(1));
					else
						//FDialog.info(m_WindowNo, form, "Message ","Leave updated For Employee Attendance ID "+HRAttendance.getHR_Attendance_ID());
						return HRAttendance.getHR_Attendance_ID();
					
				}
				else
				{
					System.out.println("----------Attendance Processing----------");
					X_HR_Attendance HRAttendance = new X_HR_Attendance(Env.getCtx(),0,trxName);
				
					HRAttendance.setAD_Org_ID(AD_Org_ID);
					HRAttendance.setIsActive(active);
					HRAttendance.setHR_Period_ID(HR_Period_ID);
					HRAttendance.setHR_Employee_ID(HR_Employee_ID);
					String value="";
					if(HR_Employee_ID != 0)
					{
						sql = new StringBuffer("");
						sql.append("select sex,value from HR_Employee where HR_Employee_ID='"+HR_Employee_ID+"'");
						System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"+sql.toString());
						try {
							pstmt = DB.prepareStatement(sql.toString(), null);
							ResultSet rS = pstmt.executeQuery();
							while(rS.next())
							{
								
								value = rS.getString(2); //rs1
							}
							rS.close();
							pstmt.close();
							
						} catch (SQLException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
							
						}
						
					}
					HRAttendance.setValue(value);
					HRAttendance.setProcessing(false);
					if(LeaveType.contains("CLV"))
					{
						
							HRAttendance.setCasualLeave((HRAttendance.getCasualLeave()).add(present));
						
					}
					else if(LeaveType.contains("MLV"))
					{
						
							HRAttendance.setMedicalLeave((HRAttendance.getMedicalLeave()).add(present));
						
					}
					else if(LeaveType.contains("ALV"))
					{
						
							HRAttendance.setAnnualLeave((HRAttendance.getAnnualLeave()).add(present));
						
					}
					
					else if(LeaveType.contains("Unauthorized Absent"))
					{
						
							HRAttendance.setUnauthorizedAbsent((HRAttendance.getUnauthorizedAbsent()).add(present));
						
					}
					else if(LeaveType.contains("OLP"))
					{
						
							HRAttendance.setOtherLeave1((HRAttendance.getOtherLeave1()).add(present));
						
					}
					//else if(LeaveType.contains("Weekly Holiday"))
						//HRAttendance.setWeeklyHoliday(present);
					else if(LeaveType.contains("OLU"))
					{
						
							HRAttendance.setOtherLeave2((HRAttendance.getOtherLeave2()).add(present));
						
					}
					//else if(LeaveType.contains("Festival Holiday"))
						//HRAttendance.setFestivalHoliday(present);
					else if(LeaveType.contains("MAL"))
					{
						
							HRAttendance.setMaternityLeave((HRAttendance.getMaternityLeave()).add(present));
						
					}
					
					Boolean is_Save=HRAttendance.save();
					
					if(is_Save==false)
						throw new AdempiereException("Data not inserted in HR_Attendance For employee" +rs.getInt(1));
					else
						//FDialog.info(m_WindowNo, form, "Message","Leave Created For Employee Attendance ID "+HRAttendance.getHR_Attendance_ID());
						return HRAttendance.getHR_Attendance_ID();

				}
				}
				else
				{
					return 0;
					
				}

			}
			return 0;
			}
//shyamal on 03-01-2022	
	public void createAndUpdateFSMan(int org_id,Timestamp datefrom, int Emp_id, String mantype, MHRHistory hist)
	{
		
		X_T_HR_FSMan fs=new X_T_HR_FSMan(getCtx(), 0, get_TrxName());
		fs.setAD_Org_ID(org_id);
		fs.setDateFrom(datefrom);
		fs.setHR_Employee_ID(Emp_id);
		fs.setValue(hist.getValue());
		fs.setManType(mantype);
		fs.setHR_Department_ID(hist.getHR_Department_ID());
		fs.setHR_Job_ID(hist.getHR_Job_ID());
		boolean fst=fs.save();
		if(fst)
		{
			String sql="update T_HR_FSMan set dateto='"+hist.getServiceDate()+"',processed='Y' where ad_org_id="+hist.getAD_Org_ID()+" and hr_employee_id="+hist.getHR_Employee_ID()+" and dateto is null";
			int no=DB.executeUpdate(sql);
		}
	} //end

	/*
	 * by ayesha @29dec2025@
	 */
	private BigDecimal getOpeningAnnualLV(int hr_employee_id) {
		Calendar calendar = Calendar.getInstance();
		int year = calendar.get(Calendar.YEAR);
		
		String openingALSql = "select opening_leave from t_hr_alhistory "
				+ " where c_year_id = (select c_year_id from c_year "
				+ "                  where fiscalyear::numeric= "+year+")" 
				+ " and hr_employee_id = " + hr_employee_id + " ";
		BigDecimal openingALAmt = DB.getSQLValueBD(get_TrxName(), openingALSql);
		if (openingALAmt == null)
			openingALAmt = Env.ZERO;
		return openingALAmt.setScale(1, BigDecimal.ROUND_HALF_UP);		
	}
	//end
}

