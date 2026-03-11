package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.eevolution.model.X_HR_Attribute;
import org.eevolution.model.X_HR_Department;
 import org.eevolution.model.X_HR_Job;
import org.sysnova.model.MHREmployee;

//##################### Start: T20 ##################
/*
 * unused packages
 * 
import org.eevolution.model.MHREmployee_Import;
import org.eevolution.model.MHRAttendance;
import org.eevolution.model.X_HR_Payroll;
import java.util.Date;
 * */
//##################### End: T20 ####################
/**
 * 
 * @author Asad
 * 10 November,2009
 * To import the Swiper Attendance data into the Adempiere System
 */

public class UpdateImportTable extends SvrProcess
{	
	public static final String PARAM_AD_Org_ID = "AD_Org_ID";
	private int 		p_AD_Org_ID = 0;   			// Organization to differentiate
	
	protected void prepare ()
	{
		for (ProcessInfoParameter para : getParameter()) 
        { 
            String name = para.getParameterName(); 
            if (para.getParameter() == null) 
            { 
                    log.fine("Null Parameter: " + name); 
            } 
            else if (name.equals(PARAM_AD_Org_ID)) 
            { 
            	p_AD_Org_ID = para.getParameterAsInt(); 
            } 
            else 
            { 
                    log.log(Level.SEVERE, "Unknown Parameter: " + name); 
            } 
        }
	}
	
	protected String doIt () throws Exception
    {
		
		int count = 0;
		//Import department select org_id = 1000000 = KaziFarmsLimited
		if(p_AD_Org_ID == 1000000)
		{
			String sql = "select distinct department from hr_employee_import where department is not null order by department";
			PreparedStatement pstmt = null;
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery ();
				count = 0;
				while (rs.next ())
				{
					String Name = rs.getString("Department");
					if(Name.length() <= 0)
						continue;
					X_HR_Department department = new X_HR_Department(getCtx(),0,get_TrxName());
					department.setAD_Org_ID(0);
					
					department.setName(Name);
					department.setValue(Name);
					department.setDescription(Name);
					if(!department.save())
					{
						log.warning("Could not update import table");
					}
					else
					{
						count++;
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
			finally
			{
				
			}
			return ""+count+" Department Updated/Inserted";
		}
		//End of Department Import
		
		//Import Designation/Job p_AD_Org_ID == 1000001 = BhalukaFarmsLimited
		if(p_AD_Org_ID == 1000001)
		{
			String sql = "select distinct designation from hr_employee_import where designation is not null order by designation";
			PreparedStatement pstmt = null;
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery ();
				count = 0;
				while (rs.next ())
				{
					String Name = rs.getString("Designation");
					if(Name.length() <= 0)
						continue;
					X_HR_Job job = new X_HR_Job(getCtx(),0,get_TrxName());
					job.setAD_Org_ID(0);
					
					job.setName(Name);
					job.setValue(Name);
					job.setDescription(Name);
					
					job.setHR_Department_ID(1000000);
					//job.setHR_List_ID(1000005);
					job.set_ValueOfColumn("HR_List_ID", 1000005);
					if(!job.save())
					{
						log.warning("Could not update import table");
					}
					else
					{
						count++;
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
			finally
			{
				
			}
			return ""+count+" Designation Updated/Inserted";
		}
		//End of Designation/Job Import
		
		
		//Import Employee	p_AD_Org_ID == 1000002=HyBridFarmsLimited
		if(p_AD_Org_ID == 1000002)
		{
			count = 0;
			String sql = "select bp.ad_org_id,bp.c_bpartner_id,imp.startdate,bp.value,bp.name,d.hr_department_id,j.hr_job_id,imp.ismanagement,imp.amount,pr.hr_payroll_id " +
					"from c_bpartner bp join hr_employee_import imp on(bp.value = imp.value and bp.ad_client_id = 1000000 and imp.isManagement is not null) " +
					"join hr_department d on (imp.department = d.name) " +
					"join hr_job j on (imp.designation = j.name) " +
					"join ad_org org on(bp.ad_org_id = org.ad_org_id) " +
					"join hr_payroll pr  on (org.name = pr.name and org.ad_org_id = pr.ad_org_id) " +
					"order by bp.ad_org_id,bp.c_bpartner_id,imp.startdate,bp.value,bp.name,imp.department,imp.designation,imp.amount,imp.ismanagement";
			PreparedStatement pstmt = null;
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery ();
				count = 0;
				while (rs.next ())
				{
					int  ad_org_id = rs.getInt("AD_Org_ID");
					int  c_bpartner_id = rs.getInt("C_BPartner_ID");
					Timestamp startdate = rs.getTimestamp("StartDate");
					String value = rs.getString("Value");
					String Name = rs.getString("Name");
					int hr_department_id = rs.getInt("HR_Department_ID");
					int hr_job_id = rs.getInt("HR_Job_ID");
					String isManagement = rs.getString("IsManagement");
					BigDecimal amount = rs.getBigDecimal("Amount");
					
					int hr_payroll_id = rs.getInt("HR_Payroll_ID");
					
					
					MHREmployee e = new MHREmployee(getCtx(),0,get_TrxName());
					e.setAD_Org_ID(ad_org_id);
					e.setC_BPartner_ID(c_bpartner_id);
					e.setStartDate(startdate);
					
					e.setName(Name);
					
					e.setHR_Department_ID(hr_department_id);
					e.setHR_Job_ID(hr_job_id);
					
					e.setHR_Payroll_ID(hr_payroll_id);
					if(isManagement.equals("Y"))
					{
						e.setHR_Employee_Group(MHREmployee.HR_EMPLOYEE_GROUP_Management);
					}
					else
					{
						e.setHR_Employee_Group(MHREmployee.HR_EMPLOYEE_GROUP_NonManagement);
					}
					
					if(!e.save())
					{
						log.warning("Could not update import table");
					}
					else
					{
						count++;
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
			finally
			{
				
			}
			return ""+count+" Employee Updated/Inserted";
		}
		
		//End of Import Employee
		
		
		//Import Basic for Management	p_AD_Org_ID 1000003 = KaziBreedersLimited
		if(p_AD_Org_ID == 1000003)	
		{
			String sql = "select hr_concept_id from hr_concept where name = 'Basic' and hr_employee_group = 'MT'";
			int hr_concept_id = DB.getSQLValue(get_TrxName(), sql);
			
			sql = "select e.ad_org_id,e.hr_payroll_id,e.c_bpartner_id,imp.amount,imp.created " +
					"from hr_employee e join c_bpartner bp on (e.c_bpartner_id = bp.c_bpartner_id) " +
					"join hr_employee_import imp on (bp.value = imp.value) " +
					"where hr_employee_group in ('MT')";
			PreparedStatement pstmt = null;
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					int ad_org_id = rs.getInt("AD_Org_ID");
					int hr_payroll_id = rs.getInt("HR_Payroll_ID");
					int c_bpartner_id = rs.getInt("C_BPartner_ID");
					BigDecimal amount = rs.getBigDecimal("Amount");
					
					Timestamp validfrom = rs.getTimestamp("Created");
					
					X_HR_Attribute att = new X_HR_Attribute(getCtx(),0,get_TrxName());
					att.setHR_Concept_ID(hr_concept_id);
					
					att.setAD_Org_ID(ad_org_id);
					att.setHR_Payroll_ID(hr_payroll_id);
					att.setC_BPartner_ID(c_bpartner_id);
					att.setAmount(amount.multiply(new BigDecimal("0.50")));
					att.setValidFrom(validfrom);
					att.setColumnType(X_HR_Attribute.COLUMNTYPE_Amount);
					if(!att.save())
					{
						log.warning("Could not update import table");
					}
					else
					{
						count++;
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
			finally
			{
				
			}
			return ""+count+" Basic Attribute Updated/Inserted";
		}
		
		//End of Import Basic Salary for Management
		
		//Import Basic for Non Management p_AD_Org_ID = 1000004= KaziBroilersLimited
		if(p_AD_Org_ID == 1000004)
		{
			String sql = "select hr_concept_id from hr_concept where name = 'Basic' and hr_employee_group = 'NM'";
			int hr_concept_id = DB.getSQLValue(get_TrxName(), sql);
			
			sql = "select e.ad_org_id,e.hr_payroll_id,e.c_bpartner_id,imp.amount,imp.created " +
					"from hr_employee e join c_bpartner bp on (e.c_bpartner_id = bp.c_bpartner_id) " +
					"join hr_employee_import imp on (bp.value = imp.value) " +
					"where hr_employee_group in ('NM')";
			PreparedStatement pstmt = null;
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					int ad_org_id = rs.getInt("AD_Org_ID");
					int hr_payroll_id = rs.getInt("HR_Payroll_ID");
					int c_bpartner_id = rs.getInt("C_BPartner_ID");
					BigDecimal amount = rs.getBigDecimal("Amount");
					
					Timestamp validfrom = rs.getTimestamp("Created");
					
					X_HR_Attribute att = new X_HR_Attribute(getCtx(),0,get_TrxName());
					att.setHR_Concept_ID(hr_concept_id);
					
					att.setAD_Org_ID(ad_org_id);
					att.setHR_Payroll_ID(hr_payroll_id);
					att.setC_BPartner_ID(c_bpartner_id);
					att.setAmount(amount.multiply(new BigDecimal("0.370000")));
					att.setValidFrom(validfrom);
					att.setColumnType(X_HR_Attribute.COLUMNTYPE_Amount);
					if(!att.save())
					{
						log.warning("Could not update import table");
					}
					else
					{
						count++;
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
			finally
			{
				
			}
			return ""+count+" Basic Attribute Updated/Inserted";
		}
		//END of Import Basic for Non Management
		return "No Match Found";
	} //doIt
	
}// UpdateImportTable
