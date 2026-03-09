package org.eevolution.process;
//org.eevolution.process.HRHistoryProcessing

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.StringTokenizer;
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
//import org.jpedal.gui.ShowGUIMessage;
import org.compiere.db.*;

//import com.sun.jmx.snmp.Timestamp;

/**
 *	Payroll History Processing
 *	
 *  @author Nurul Asad @ Sysnova
 */

public class HRHistoryProcessing1  extends SvrProcess
{

	public static final String PROCESS_STATUS_SUCCESS = "OK";
	public static final String PROCESS_STATUS_FAIL = "@Error@";
	Trx trx = null;

		
	private String type = "";
	private String work_no;
	Date Sdate;
	Date Sdate1;
	Date pdate;
	private int TO_Organization_ID = 0;
	private int TO_Department_ID = 0;
	private int TO_Job_ID = 0;
	private int HR_List_ID = 0;
	int HR_History_ID = 0;
//	Timestamp startdate = null;
//	Timestamp enddate = null;
	

	
	/**
	 * 	Prepare
	 * @return 
	 * @throws Exception 
	 */
	
	int login_user_ID=0 ;  //by ayesha @19Sept2023@createdby,updatedby
	
	public String prepare1(int record_id,Trx trx1) throws Exception
	{
		trx=trx1;
		HR_History_ID = record_id;
		//startdate = startdate1; 
		//enddate = enddate1;
		prepare();
		//return doIt();
		String status = doIt();;
		return status;
	}
	
	
	
	
	public void prepare ()
	{
		
		MHRHistory history = new MHRHistory(Env.getCtx(),HR_History_ID,get_TrxName());
		
		X_HR_Employee e = new X_HR_Employee(Env.getCtx(),history.getHR_Employee_ID(),get_TrxName());
		
		//Update the present position of employee for reporting.
		history.setAD_OrgFrom_ID(e.getAD_Org_ID());
		history.setHR_DepartmentFrom_ID(e.getHR_Department_ID());
		//history.setHR_JobFrom_ID(history.getHR_JobFrom_ID());//may
		history.setHR_JobFrom_ID(e.getHR_Job_ID());

		type = history.getType();
		//leave = history.getLeaveTaken();
		//System.out.println(leave);
		work_no = e.getValue();
		
		if(type.equals(X_HR_History.TYPE_Increment))
		{}
		if(type.equals(X_HR_History.TYPE_Leave))
		{
			/*
			 * Check whether the Leave record exists against this employee.
			 * If found, do nothing. Else create a new record
			 */
			
			BigDecimal i = history.getLeaveTaken(); 
			
			long i1 = Math.round(i.floatValue()); // changed in 22sep by priyanka
			long i2 = i1 -1;
			
			//Sdate = 
			//history.getServiceDate().after(when)
			//Date Sdate2 = new Date(history.getServiceDate().getTime());
			Sdate1 = new Date(history.getServiceDate().getTime() + ( i2*86400*1000 ));
				  
		
			
			int no = -1;
			String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = "+history.getHR_Employee_ID()+
					" AND IsActive = 'Y' AND LeaveType = '"+history.getLeaveType()+"'";
			no = DB.getSQLValue(get_TrxName(), sql);
			if(no < 1)
			{
				CreateNewLeave(history.getHR_Employee_ID(),history.getLeaveType(),history.getAD_Org_ID());
				/*
				 * The commit is done after the doIt(). But it should be used in the doIt.
				 * So force commit it here.
				 */
				/** Try without committing by yourself
				 * 
				 */
//				Trx trx = Trx.get(get_TrxName(), false);
//				trx.commit();
			}
		}
		if(type.equals(X_HR_History.TYPE_Transfer) )
		{}
		if(type.equals(X_HR_History.TYPE_Promotion))
		{}
		if(type.equals(X_HR_History.TYPE_Loan))
		{
			/*
			 * Addition in the payroll table is complete. The addition in Concept attribute will be done from the 
			 * doIt() method. 
			 */
		}
		history.save();
	}
	
	/**
	 * 	Process
	 *	@return info
	 *	@throws Exception
	 */
	//prepare of doIt  @Error@ is returned than it is a failure
	public String doIt ()
		throws Exception
	{
		login_user_ID= Env.getAD_User_ID(Env.getCtx());
		
		int allowedLeave = 0;
		MHRHistory history = new MHRHistory(Env.getCtx(),HR_History_ID,get_TrxName());
		if(history.getHR_Employee_ID() < 1)
			return PROCESS_STATUS_FAIL+"No Employee ID";
		
		/*
		 * If already processed then do not process it again. We cant put it in prepare it, because prepare it doesn't return anything.
		 */
		if(history.isProcessed())
		{
			return PROCESS_STATUS_FAIL+"History Already Processed";
		}
	
		if(type.equals(X_HR_History.TYPE_Increment))
		{	
			String msg = validationIncrement(history);
			if(!msg.equals(PROCESS_STATUS_SUCCESS))
				return PROCESS_STATUS_FAIL;
			msg = updateSalary(history);
			if(msg.equals(PROCESS_STATUS_SUCCESS))
			{
				history.setProcessed(true);
				history.save();
				return "Salary Updated For Employee = "+history.getHR_Employee_ID();
			}
			else 
			{
				return PROCESS_STATUS_FAIL;
			}

		}
		else if(type.equals(X_HR_History.TYPE_Transfer)) //Transfer
		{
			/*
			 * Transfer = Change of Organization,Department,Job
			 * In case of Organization Change, we must use OrgOwnership.
			 */
			int n = -1;
			n = validationTransfer(history);
			if(n<0)
				return PROCESS_STATUS_FAIL;
			String info = updateTransfer(history);
			if(!info.equals(PROCESS_STATUS_FAIL))
			{
				
				history.setProcessed(true);
				history.save();
				return PROCESS_STATUS_SUCCESS+":"+info;
			}
			else 
				return PROCESS_STATUS_FAIL;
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
				return PROCESS_STATUS_FAIL+status;
			int n = updatePromotion(history);
			if(n == 1)
			{
				history.setProcessed(true);
				history.save();
				addLog("Promoted::"+history.getValue());
				return PROCESS_STATUS_SUCCESS+"Promoted::"+history.getValue();
			}
			else 
				return PROCESS_STATUS_FAIL;
		}
		else if(type.equals(X_HR_History.TYPE_Leave)) //Leave
		{
			/* If this is a leave application, then get the row in hr_leave, for that leave type,
			 * update the leave taken. 
			 */
			
			String sql = "SELECT HR_Leave_ID FROM HR_Leave WHERE HR_Employee_ID = ? AND LeaveType = '"+history.getLeaveType()+"'";
	
			int HR_Leave_ID = DB.getSQLValue(get_TrxName(), sql,history.getHR_Employee_ID());
			if(HR_Leave_ID > 0)//means leave record found
			{
				X_HR_Leave leave = new X_HR_Leave(Env.getCtx(),HR_Leave_ID,get_TrxName());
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
					leave.save();
					
				history.setProcessed(true);
				history.save();
					return "1";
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
					//FDialog
					//FDialog.info(, this, "Message ","Not enough leave left from this category. Choose different category."+history.getLeaveType());
					//return PROCESS_STATUS_FAIL+"Not enough leave left from this category. Choose different category.";
					return "01";
				}
			    }
				leave.setTotalLeaveTaken(leave.getTotalLeaveTaken().add(history.getLeaveTaken()));
				java.sql.Timestamp minentry = history.getServiceDate(); //priyanka@jul10,2013 for leave entry in hr_hoswsummery table 
				String Des = history.getDescription();
				
				String sqld = null;
				sqld="delete from HR_HOSwSummery where work_no= '"+work_no+"'" +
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
				
				
				
				if(Des==null)
					Des = "";
				
				Timestamp createddate=new Timestamp(System.currentTimeMillis()); // by ayesha
				/*
				sql = "insert into hr_hoswsummery"
						+ "(work_no,minentry,maxentry,late,remarks,created,updated,createdby,updatedby) "
						+ "values('"+work_no+"','"+minentry+"','"+Sdate1+"','"+history.getLeaveType()+"','"+Des+"','"+createddate+"','"+createddate+"','"+login_user_ID+"','"+login_user_ID+"') ";
				PreparedStatement ssql = DB.prepareStatement(sql);
				System.out.println("\nExecuting query: " +sql);
				ssql.executeUpdate();
				ssql.close();
				*/
				
				X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),0,get_TrxName());
		        hosw.setWorkNo(work_no);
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
					
					sql = "select minentry,maxentry,hr_hoswsummery_ID from hr_hoswsummery where trunc(minentry) = '"+minentry+"' and work_no='"+work_no+"' and late not like '%LV%'  and late not like '%MAL%' and late not like '%OL%' ";
					PreparedStatement pst1 = DB.prepareStatement(sql);
					System.out.println("\nExecuting query: " +sql);
					try
					{
						ResultSet rset = pst1.executeQuery();
						if(rset.next())
						{
							java.sql.Timestamp cminentry = rset.getTimestamp(1);
							java.sql.Timestamp cmaxentry = rset.getTimestamp(2);
							String time11 = null;
							int hr_hoswsummery_ID = rset.getInt(3);
							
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
							sql = "update hr_hoswsummery set point = '"+point+"',late = '"+Des+"' where trunc(minentry) = '"+minentry+"' and work_no='"+work_no+"' and late not like '%LV%'  and late not like '%MAL%' and late not like '%OL%'";
							PreparedStatement pst2 = DB.prepareStatement(sql);
							System.out.println("\nExecuting query: " +sql);
							pst2.executeUpdate();
							*/
							X_HR_HOSwSummery hosw2 = new X_HR_HOSwSummery(Env.getCtx(),hr_hoswsummery_ID,get_TrxName());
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
				leave.save();
				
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
			history.save();
			
			return "1";
		}
		if(type.equals(X_HR_History.TYPE_Loan))
		{
			/*
			 * Add the loan to this employee attribute. 
			 * Assume that a concept with name Loan is already created.
			 * If an employee is already added to an concept, then a new loan type is created. \
			 * Then the attribute is added to this newly created concept.
			 */
			MHREmployee e = new MHREmployee(Env.getCtx(),history.getHR_Employee_ID(),get_TrxName());
			/*
			 * Asad @ Sysnova.
			 * 18 April, 2010
			 * Loan
			 * Loan must be added to the attribute under the concept "Loan" Manually.
			 * Get those loan type concept that does not have an attribute of this employee.
			 */
			
			//String sql = "SELECT HR_Loan_ID FROM HR_Loan WHERE HR_History_ID = "+e.getHR_Employee_ID();
			//int HR_Loan_ID = DB.getSQLValue(get_TrxName(), sql);
//			if(HR_Loan_ID < 1)
//				return PROCESS_STATUS_FAIL+"No HR_Loan_ID";
			//X_HR_Loan loan = new X_HR_Loan(getCtx(),HR_Loan_ID,get_TrxName());
			
			String sql = "(SELECT c.HR_Concept_ID FROM HR_Attribute a RIGHT OUTER JOIN HR_Concept c ON(a.HR_Concept_ID = c.HR_Concept_ID) " +
					" WHERE c.Type = '"+X_HR_History.TYPE_Loan+"' AND c.IsActive='Y') " +
					" EXCEPT " +
					" (SELECT c.HR_Concept_ID FROM HR_Attribute a JOIN HR_Concept c ON(a.HR_Concept_ID = c.HR_Concept_ID " +
					" AND a.C_BPartner_ID = "+e.getC_BPartner_ID()+") WHERE c.Type = '"+X_HR_History.TYPE_Loan+"' AND c.IsActive='Y') " +
					" ORDER BY HR_Concept_ID";
			
			int HR_Concept_ID = DB.getSQLValue(get_TrxName(), sql);
			
			if(HR_Concept_ID < 1)
			{
				/*
				 * No Concept - (Of Type Loan) that does not have this employee in its attribute.
				 * So create a New Concept.
				 */
				/* Get the name */
				sql = "SELECT COUNT(c.HR_Concept_ID) FROM HR_Concept c WHERE c.Type = '"+X_HR_Concept.TYPE_Loan+"' AND c.IsActive='Y'";
				int seq = DB.getSQLValue(get_TrxName(), sql);
				String Name = "Loan_"+(seq+1);
				MHRConcept concept = new MHRConcept(Env.getCtx(),0,get_TrxName());
				
				concept.setAD_Org_ID(0);  // Subrata @ Sysnova
				
				concept.setValue(Name);
				concept.setName(Name);
				concept.setDescription(Name);  // Subrata @ Sysnova
				
				//concept.setDescription(Name+" Starting Employee ID = "+e.getValue());
				concept.setType(concept.TYPE_Loan);
				concept.setColumnType(concept.COLUMNTYPE_Amount);
				concept.setIsEmployee(true);
				concept.setAccountSign(concept.ACCOUNTSIGN_Credit);
				concept.save();
				/*
				 * Store this concept ID for future use
				 */
				HR_Concept_ID = concept.getHR_Concept_ID();
				
			}
			
			/** Creation of new attribute for Loan */
			MHRAttribute attribute = new MHRAttribute(Env.getCtx(),0,get_TrxName());
			attribute.setHR_Concept_ID(HR_Concept_ID);
			attribute.setC_BPartner_ID(e.getC_BPartner_ID());
			attribute.setHR_Employee_ID(e.getHR_Employee_ID());
			
			attribute.setDescription(history.getDescription());
			attribute.setValidFrom(history.getServiceDate());
			attribute.setColumnType(attribute.COLUMNTYPE_Amount);
			attribute.setAmount(Env.ZERO); //the installment amount will be taken from the HR_Loan Table
			 
			attribute.save();
		
			/** Store this attribute in the history HR_Attribute_ID for reference */
			history.setHR_Attribute_ID(attribute.getHR_Attribute_ID());
			history.setLoanStatus(X_HR_History.LOANSTATUS_InProgress);
			history.setProcessed(true);
			
			history.save();
			addLog("Loan processing started for Employee "+history.getValue()+
					".Manually Add this Concept (HR_Concept_ID= "+attribute.getHR_Concept_ID()+") to payroll definition");
			
			/*
			 * Creation of the attribute complete. This attribute will be added to the payroll definition manually. 
			 */
			return "Manually Add this Concept (HR_Concept_ID= "+attribute.getHR_Concept_ID()+") to payroll definition";
			
		}// Type Loan
		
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
			X_C_BPartner bp = new X_C_BPartner(getCtx(),e.getC_BPartner_ID(),get_TrxName());
			bp.setIsActive(false);
			if(!bp.save())
			{
				log.warning("Could not Inactive Employee From Business Partner");
			}
			e.setStatus(history.getStatus());
			e.setIsActive(false);
			if(!e.save())
			{
				log.warning("Could not Update Employee");
			}
			history.setProcessed(true);
			if(!history.save())
			{
				log.warning("Could not Update History");
			}
			return PROCESS_STATUS_SUCCESS;
			 
		}
		
		
		return PROCESS_STATUS_FAIL;
	}	//	doIt
	
	private int CreateNewLeave(int HR_Employee_ID, String LeaveType, int AD_Org_ID) 
	{
		/* ID = 0 creates new record. */
		X_HR_Leave leave= new X_HR_Leave(Env.getCtx(),0,get_TrxName());
		leave.setHR_Employee_ID(HR_Employee_ID);
		leave.setLeaveType(LeaveType);
		leave.setAD_Org_ID(AD_Org_ID);
		leave.setTotalLeaveTaken(Env.ZERO);
		//leave.
		leave.save();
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
			addLog("Basic Salary Not Found");
			return "BasicSalaryNotFound";
		}
		MHRAttribute att = new MHRAttribute(Env.getCtx(),HR_Attribute_ID,get_TrxName());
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
			log.warning("Could not update basic");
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
			log.saveError("PayrollError","Error::Payscale Not Defined");
			return PROCESS_STATUS_FAIL;
		}
		
		
		sql = "SELECT rvl.HR_ListLine_ID FROM RV_List rvl WHERE rvl.Value = 'PS' AND rvl.HR_List_ID = "+HR_List_ID+
		" AND  rvl.IsEmployee ='N' ORDER BY rvl.ValidFrom DESC,rvl.HR_Listline_ID DESC";

		int HR_Listline_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_Listline_ID < 1)
		{
			log.saveError("PayrollError","No Table For This Designation");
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
			log.saveError("PayrollError", "Basic Salary Not Found");
			return "BasicSalaryNotFound";
		}
		//MHRAttribute att = new MHRAttribute(Env.getCtx(),HR_Attribute_ID,get_TrxName());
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
		
		TO_Organization_ID = history.getAD_TransferToOrg_ID();
		TO_Department_ID = history.getHR_Department_ID();
		TO_Job_ID = history.getHR_Job_ID();
		
		/* Organization Selection is must */
		if(TO_Organization_ID == 0 )
		{
			addLog("No Destination Organization");
			return -1;
		}
		if(TO_Organization_ID == 0 && TO_Department_ID == 0 && TO_Job_ID == 0)
		{
			addLog("Organization, Dept and Job all must be selected");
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
					addLog("Organization, Dept and Job are same as present. Nothing to change.");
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
		if(no < 1)
			return -1;
		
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
		history.save();
		
		return 0;
		
	}

	//private int updateTransfer(MHRHistory history) 
	private String updateTransfer(MHRHistory history)
	{
		String info = "";
		if( TO_Organization_ID < 1)
			return PROCESS_STATUS_FAIL;
			//return 0;
		X_HR_Employee e = new MHREmployee(Env.getCtx(),history.getHR_Employee_ID(),get_TrxName());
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
			return info;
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
				return info;
			}
		}
		
		e.setAD_Org_ID( TO_Organization_ID);
		e.setHR_Payroll_ID(HR_Payroll_ID);
		e.setHR_Department_ID(TO_Department_ID);
		e.setHR_Job_ID(TO_Job_ID);
		e.save();
		
		//Only the employee specific attribute will change the Organization.
		//sql = "UPDATE HR_Attribute SET AD_Org_ID = "+TO_Organization_ID+" WHERE AD_Client_ID = "+getAD_Client_ID()+" AND C_BPartner_ID = "+e.getC_BPartner_ID();
		sql = "UPDATE HR_Attribute SET AD_Org_ID = "+TO_Organization_ID+" WHERE AD_Client_ID = "+getAD_Client_ID()+" AND C_BPartner_ID = "+e.getC_BPartner_ID() + 
			" AND HR_Concept_ID IN (SELECT HR_Concept_ID FROM HR_Concept c WHERE c.AD_Client_ID = "+getAD_Client_ID()+" AND c.isEmployee = 'Y')";
		no = DB.executeUpdate(sql, get_TrxName());
		info += "; "+no+" Attribute updated";
		
		//return 1;
		return info;
	}
	
	private String validationPromotion(MHRHistory history)
	{
		/*
		 * 1.Check the validity of the Promotion By Org,Dept,Job. No need. Only designation changes.
		 * 2.If New Salary/Increment is given,
		 * Then Check after New Salary/Increment whether it is compatible with new job
		 */
		/** If not same org or dept , Error */
		X_HR_Employee e = new MHREmployee(Env.getCtx(),history.getHR_Employee_ID(),get_TrxName());
		if(history.getAD_TransferToOrg_ID() == 0)
			history.setAD_TransferToOrg_ID(e.getAD_Org_ID() ); 
		if(e.getAD_Org_ID() != history.getAD_TransferToOrg_ID())
		{
			addLog("Promotion must be in same Organization");
			return "Promotion must be in same Organization";
		}
//		if(e.getHR_Department_ID() != history.getHR_Department_ID())
//		{
//			addLog("Promotion must be in same Department");
//			return "Promotion must be in same Department";
//		}
		if(history.getHR_Department_ID() < 1)
		{
			return "No Department Defined";
		}
		if(history.getHR_Job_ID() < 1)
		{
			return "No Job Defined";
		}

		/** IF from to department and job are same, then do not do anything */
		if(e.getHR_Job_ID() == history.getHR_Job_ID())
		{
			if(e.getHR_Department_ID() == history.getHR_Department_ID())
			{
				addLog("Destination Job and Department are same as Present. Nothing to change");
				return "Destination Job and Department are same as Present. Nothing to change";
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
			return "No Basic Salary Attribute Defined";
		}
		
//		if(history.getHR_Promotion_Type().equals(history.PROMOTIONTYPE_Promotion_Only))
//		{
//			/** In this case compare the standard with the current salary */
//			
//			MHRAttribute att = new MHRAttribute(Env.getCtx(),HR_Attribute_ID,get_TrxName());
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
			return "No Job Defined";
		}
		
		
		sql = "SELECT HR_List_ID FROM HR_Job WHERE HR_Job_ID= "+history.getHR_Job_ID();
		int HR_List_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_List_ID < 1)
		{
			addLog("Error::No Pay Scale Defined for Job = "+history.getHR_Job_ID());
			return "Error::No Pay Scale Defined for Job = "+history.getHR_Job_ID();
		}
		sql = "SELECT rvl.HR_ListLine_ID FROM RV_List rvl WHERE rvl.Value='PS' AND rvl.IsEmployee = 'N' " +
		"AND rvl.HR_List_ID = "+HR_List_ID+" ORDER BY rvl.ValidFrom DESC,rvl.HR_Listline_ID DESC";
		
		int HR_ListLine_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_ListLine_ID < 1)
		{
			addLog("No Pay Scale Line for this Job = "+history.getHR_Job_ID());			
			return "No Pay Scale Line for this Job = "+history.getHR_Job_ID();
		}
		X_HR_ListLine listline = new X_HR_ListLine(Env.getCtx(),HR_ListLine_ID,get_TrxName());
		if(ProposedSalary.compareTo(listline.getMinValue()) == -1 ) /** -1=less than, 0=equal , 1=greater than */
		{
			addLog("Too Low Salary.");
			return "Too Low Salary";
		}
		else if(ProposedSalary.compareTo(listline.getMaxValue()) == 1 ) /** -1=less than, 0=equal , 1=greater than */
		{
			addLog("Too High Salary.");
			return "Too High Salary";
		}
		/** Salary range is compatible with the standard */
		/** Now update the salary */
//		if(history.getHR_Promotion_Type().equals(history.PROMOTIONTYPE_Promotion_With_New_Salary))
//		{
//			MHRAttribute att = new MHRAttribute(Env.getCtx(),HR_Attribute_ID,get_TrxName());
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
		MHREmployee e = new MHREmployee(Env.getCtx(),history.getHR_Employee_ID(),get_TrxName());
		e.setHR_Job_ID(history.getHR_Job_ID());
		e.save();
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
	
	public String get_TrxName()
	{
		if (trx != null)
			return trx.getTrxName();
		return null;
	}	//	get_TrxName
	public static final String getDayName(final java.sql.Timestamp minentry, final java.util.Locale locale)
    {
     SimpleDateFormat df=new SimpleDateFormat("EEEE",locale);
     return df.format(minentry);
    }

}
