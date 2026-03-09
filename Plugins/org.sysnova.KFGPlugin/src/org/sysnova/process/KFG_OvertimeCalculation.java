/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * Copyright (C) 2003-2008 e-Evolution,SC. All Rights Reserved.               *
 * Contributor(s): Oscar Gómez  www.e-evolution.com                           *
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *****************************************************************************/
//package org.eevolution.process;
package org.eevolution.process;

import java.sql.Timestamp;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Movement;
//##################### Start: T20 ##################
/*
 * Unsed package 
import org.eevolution.model.MHRYear;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.MHRAttendance;
import org.eevolution.model.X_KFG_Warehouse;
import org.compiere.util.Msg;
import org.eevolution.model.MHRConcept;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.MHRMovement;
import org.eevolution.model.X_HR_Employee;
*/
//##################### End: T20 ####################


/**
 *	Create Attendance for all employee under this client
 *	
 *  @author Debobrota Das @ Sysnova , date - 26-0.08-2010
 */
public class KFG_OvertimeCalculation extends SvrProcess
{
	/**
	 * 	Prepare
	 */
	
	//private int 		p_AD_Client_ID = 0;   			// Client
	private int 		p_HR_Period_ID = 0;   			// Payroll Period
	private int 		p_AD_Org_ID = 0;
	
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			
			if (name.equals("HR_Period_ID"))
				p_HR_Period_ID = para[i].getParameterAsInt();
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
	}	//	prepare

	/**
	 * 	Process
	 *	@return info
	 *	@throws Exception
	 */
	protected String doIt () throws Exception
	{
		int ClientID=Env.getAD_Client_ID(getCtx());
		//int overtimevalue = 0;
		int epmloyee_id = 0;
		int update = 0;
		int count = 0;
		int inner = 0;
		
		int HR_Concept_ID1 = 0; 
		int HR_Concept_ID2 = 0;
		
		long start = System.currentTimeMillis();
		
		System.out.println("The latest peiod : " +p_HR_Period_ID);
		
		// Get all employee working hour which is not more than 50 hr. 50 hr is just for temporary consideration
		// This query will fetch list of active employee and their over time amount
		// Query Updated by Mr. Shohorab on:15-12-14 for better performance and added by shyamal
		String sql = "select hr_employee.hr_employee_id, hr_job.hr_job_id, hr_attendance.overtimevalue "+
					 "from	hr_attendance "+
					 	    "join hr_employee on hr_attendance.hr_employee_id=hr_employee.hr_employee_id "+
					 	    "join hr_job on hr_employee.hr_job_id=hr_job.hr_job_id "+
					 "where	hr_attendance.hr_period_id = "+p_HR_Period_ID+" "+
					        "and coalesce(hr_attendance.overtimevalue, 0) > 0 "+
					        "and hr_attendance.ad_client_id = "+ClientID+" "+
					        "and hr_employee.isactive='Y'";
		if(p_AD_Org_ID>0)
		{
			sql+=" and hr_attendance.ad_org_id="+p_AD_Org_ID;
		}

		
		PreparedStatement pstmt = null;
		try{
		pstmt = DB.prepareStatement (sql, get_TrxName());
		ResultSet rs = pstmt.executeQuery ();
		while (rs.next ())
		{	
			int hr_employee_id = rs.getInt("hr_employee_id");
			if(hr_employee_id <= 0)
				continue;
			///int overtime = rs.getInt("overtimevalue");
			///if(overtime <=  0 )
			///BigDecimal overtime = rs.getBigDecimal("overtimevalue");
			///if(overtime.compareTo(Env.ONE)==-1)
			double overtime = rs.getDouble("overtimevalue");
			if(overtime<=0)
				continue;
				

			// Query Updated by Mr. Shohorab on:15-12-14 for better performance and added by shyamal		
		String Innersql = " select 	 max(hr_movement.ad_org_id) as ad_org_id, "+
						    "max(hr_employee.hr_employee_id) as hr_employee_id, "+
					        "hr_movement.c_bpartner_id, "+
					        "max(c_bpartner.name) as emp_name, "+
					        "hr_concept.hr_concept_id, "+
					        "max(hr_concept.name), sum(hr_movement.amount) as amount, "+
					        "max(hr_movement.hr_department_id) as hr_department_id, "+
					        "hr_movement.hr_process_id, "+
					        "max(hr_period.hr_period_id) "+
					"from "+
					        "hr_movement "+
					        "join c_bpartner on hr_movement.c_bpartner_id=c_bpartner.c_bpartner_id "+
					        "join hr_concept on hr_movement.hr_concept_id=hr_concept.hr_concept_id "+
					        "join hr_employee on hr_employee.c_bpartner_id=c_bpartner.c_bpartner_id "+
					        "join hr_process on hr_movement.hr_process_id=hr_process.hr_process_id "+
					        "join hr_period on hr_process.hr_period_id=hr_period.hr_period_id "+
					"where "+
					        "hr_movement.hr_process_id in(select hr_process_id from hr_process pp where pp.hr_period_id = "+p_HR_Period_ID+") "+
					        "and hr_movement.c_bpartner_id= (select c_bpartner_id from hr_employee ee where ee.hr_employee_id = "+hr_employee_id+") "+
 					        "and hr_movement.hr_concept_id=1000000 "+
					        "and hr_process.docstatus = 'CO' "+
					"group by hr_movement.hr_process_id, hr_movement.c_bpartner_id, hr_concept.hr_concept_id "+
					"having sum(hr_movement.amount) <> 0";

												
			
			
		 PreparedStatement Innerpstmt = null;
			
			try {
				Innerpstmt = DB.prepareStatement (Innersql, get_TrxName());
				ResultSet Innerrs = Innerpstmt.executeQuery ();
				while(Innerrs.next()) {
					//int inner = 0;
					//int org_id = Innerrs.getInt("ad_org_id");
					int process_id = Innerrs.getInt("hr_process_id");
					//int period_id = Innerrs.getInt("hr_period_id");
					//int employee_id = Innerrs.getInt("hr_employee_id");	
					int job_id = rs.getInt("hr_job_id");
					int partner_id = Innerrs.getInt("c_bpartner_id");	
					//String name = Innerrs.getString("emp_name");
					//int concept_id = Innerrs.getInt("hr_concept_id");
					//int concept_amount = Innerrs.getInt("amount");	
					
					/*
					 * Basic Should come from Attribute instead of HR Movement
					 * Masud @ Sysnova   13-Sep-2011  11:08 AM
					 */
					
					String sqln = "SELECT sum(Amount) FROM HR_Attribute where HR_Concept_ID=1000000 AND HR_Employee_ID = "+hr_employee_id;
					int concept_amount = DB.getSQLValue(get_TrxName(),sqln); 				
					
					
					///int overtime_amount = rs.getInt("overtimevalue");
					double overtime_amount = rs.getInt("overtimevalue");
					// Query Updated by Mr. Shohorab on:15-12-14 for better performance and added by shyamal
					String 	Innersql1 = "select ad_org.ad_org_id, hr_attribute.hr_attribute_id, hr_attribute.amount "+
										"from "+
										     "hr_attribute "+
										     "join ad_org on hr_attribute.ad_org_id=ad_org.ad_org_id "+
										"where "+
											 "hr_attribute.hr_concept_id in(select hr_concept_id from hr_concept where name='1011_Overtime_Calculated_Dynamic_Value') "+ 
											 "and hr_attribute.ad_client_id = "+ClientID+"";

					int amount1;
					PreparedStatement Innerpstmt1 = null;
					Innerpstmt1 = DB.prepareStatement (Innersql1, get_TrxName());
					ResultSet Innerrs1 = Innerpstmt1.executeQuery ();
					
					while(Innerrs1.next()){
					
					//int HR_Concept_ID = 1000147;
					int hr_attribute_id = Innerrs1.getInt("hr_attribute_id");
					System.out.println("The Attribut Value is :  " +hr_attribute_id);

						//while(Innerrs1.next()){
							amount1 = Innerrs1.getInt("amount");  // this amout is just treate as fold 
					
							
					// this condition will check whether overtime is between 0 to 200 		
					///if (overtime > 0 && overtime <= 200)   // this condition will check whether overtime is between 0 to 200 		
					if (overtime>0 && overtime<=200)
					{
					
						
						String oversql = "select	hr_concept.hr_concept_id " +
										"from	hr_concept  " +
										"where	hr_concept.name='1010_Overtime_Time' ";
						
						PreparedStatement psmt_overtime1 = null;
						psmt_overtime1 = DB.prepareStatement (oversql, get_TrxName());
						ResultSet overtimers1 = psmt_overtime1.executeQuery ();
						
						while(overtimers1.next()){
							
						HR_Concept_ID1 = overtimers1.getInt("hr_concept_id");
						}
	
					int HR_Concept_ID = HR_Concept_ID1;
					
						
					if(!available_check(partner_id,HR_Concept_ID, process_id)) //  partner_id and concept_id is not available. This function for new data
					{
						System.out.println("This Block When Data is not available in hr_movement table.");	

					///double calculation = (double)(((amount1)*(((double)concept_amount)/208))*(double)(overtime_amount));  // calculation part
					double calculation = (double)(((2)*(((double)concept_amount)/208))*(double)(overtime_amount));  // calculation part
					System.out.println("The Value of Total amount Will be paid :  " +calculation);
										
					X_HR_Movement add = new X_HR_Movement(getCtx(),0,get_TrxName());
					int HR_Department_ID = Innerrs.getInt("hr_department_id");
					Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
					BigDecimal cal = new BigDecimal(calculation);

						add.setC_BPartner_ID(partner_id);
						add.setAmount(cal);
						add.setHR_Department_ID(HR_Department_ID);
						add.setHR_Concept_ID(HR_Concept_ID);
						add.setValidFrom(now);
						add.setValidTo(now);
						add.setHR_Process_ID(process_id);
						add.setHR_Job_ID(job_id);
						if(add.save())
						{
							count ++;
							inner ++;
						}
						else
						{
							log.warning("Error saving in the movement_table table");
						}
						
					}  // end of if condition of partner_id and concept_id is not available. This function for new data
					
					
					else
						{
							System.out.println("This Block When Data is available in hr_movement table. Need to updated");
							int partner_id1 = 0;
							int concept_id1 = 0;
							int movement_id = 0;
							String 	sql_c_bpartner_id = "select hr_movement.c_bpartner_id, hr_movement.hr_concept_id " +
							  			  "from	hr_movement " +
							  			  "where hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" '";
							
							String 	sql_hr_concept_id = "select hr_movement.hr_concept_id " +
				  			  			  "from	hr_movement " +
				  			  			  "where hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" '";
							
							String 	sql_hr_movement_id = "select hr_movement.hr_movement_id " +
	  			  			  			  "from	hr_movement " +
	  			  			              "where processed='N' and hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" ' and hr_movement.hr_process_id= ' "+process_id+" ' ";
							
							
							partner_id1 = DB.getSQLValue(get_TrxName(),sql_c_bpartner_id);
							concept_id1 = DB.getSQLValue(get_TrxName(),sql_hr_concept_id);
							movement_id = DB.getSQLValue(get_TrxName(),sql_hr_movement_id);
							
							//X_HR_Movement partner_id11 = new X_HR_Movement(getCtx(),partner_id1,get_TrxName());
							//X_HR_Movement concept_id11 = new X_HR_Movement(getCtx(),concept_id1,get_TrxName());
							X_HR_Movement movement_id1 = new X_HR_Movement(getCtx(),movement_id,get_TrxName());
							

							
							BigDecimal newAmount = movement_id1.getAmount();
							//BigDecimal newAmount = (movement_id1.getAmount().add(movement_id1.getAmount()));
							//int process_id1 = movement_id1.getHR_Process_ID();
							int process_id1 = movement_id1.getHR_Process_ID();
							int job_id1 = movement_id1.getHR_Job_ID();
							
							if ((movement_id > 0)) 
							{
								
								System.out.println("The partner  id :  " +movement_id1.getC_BPartner_ID());
								System.out.println("The concept  id :  " +movement_id1.getHR_Concept_ID());
								System.out.println("The hr_process_id :  " +process_id1);
								System.out.println("The hr_period_id :  " +p_HR_Period_ID);
								System.out.println("The amount id :  " +movement_id1.getAmount());
								
								
								movement_id1.setC_BPartner_ID(partner_id1);
								movement_id1.setHR_Concept_ID(concept_id1);
								movement_id1.setAmount(newAmount);
								movement_id1.setHR_Process_ID(process_id1);
								movement_id1.setHR_Job_ID(job_id1);
								
								if(movement_id1.save())
								{
									update ++;
								}
								else
								{
									log.warning("Error saving in the movement_table table");
								}
								
								
								
								System.out.println("Show totl amount Value : " +newAmount);	
								
							}
							
							
							
							System.out.println("This Block When Data is available in hr_movement table. Need to updated");
							
						}
						
					}  // end of if which is checking overtime value between 0 to 200
					
					
					else  // start of else which is checking overtime value between >  200
					{
						
						///int overtime2 = 200; 
						
						///if(overtime2 == 200)  // this condition will work when == 200
						
						double overtime2 = 200.00; 
						if(overtime2 == 200)  // this condition will work when == 200
						{
							String oversql = "select	hr_concept.hr_concept_id " +
							"from	hr_concept  " +
							"where	hr_concept.name='1010_Overtime_Time' ";
			
							PreparedStatement psmt_overtime1 = null;
							psmt_overtime1 = DB.prepareStatement (oversql, get_TrxName());
							ResultSet overtimers1 = psmt_overtime1.executeQuery ();
							
							while(overtimers1.next()){
								
							HR_Concept_ID1 = overtimers1.getInt("hr_concept_id");
							}
				
							int HR_Concept_ID = HR_Concept_ID1;
						
							
						if(!available_check(partner_id,HR_Concept_ID, process_id)) //  partner_id and concept_id is not available. This function for new data
						{
							System.out.println("This Block When Data is not available in hr_movement table.");	
				
						///double calculation = (double)(((amount1)*(((double)concept_amount)/208))*(double)(overtime2));  // calculation part
						double calculation = (double)(((2)*(((double)concept_amount)/208))*(double)(overtime2));  // calculation part
						System.out.println("The Value of Total amount Will be paid :  " +calculation);
											
						X_HR_Movement add = new X_HR_Movement(getCtx(),0,get_TrxName());
						int HR_Department_ID = Innerrs.getInt("hr_department_id");
						Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
						BigDecimal cal = new BigDecimal(calculation);
				
							add.setC_BPartner_ID(partner_id);
							add.setAmount(cal);
							add.setHR_Department_ID(HR_Department_ID);
							add.setHR_Concept_ID(HR_Concept_ID);
							add.setValidFrom(now);
							add.setValidTo(now);
							add.setHR_Process_ID(process_id);
							add.setHR_Job_ID(job_id);
							if(add.save())
							{
								count ++;
								inner ++;
							}
							else
							{
								log.warning("Error saving in the movement_table table");
							}
							
						}  // end of if condition of partner_id and concept_id is not available. This function for new data
						
						
					else
						{
							System.out.println("This Block When Data is available in hr_movement table. Need to updated");
							int partner_id1 = 0;
							int concept_id1 = 0;
							int movement_id = 0;
							String 	sql_c_bpartner_id = "select hr_movement.c_bpartner_id, hr_movement.hr_concept_id " +
							  			  "from	hr_movement " +
							  			  "where hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" '";
							
							String 	sql_hr_concept_id = "select hr_movement.hr_concept_id " +
				  			  			  "from	hr_movement " +
				  			  			  "where hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" '";
							
							String 	sql_hr_movement_id = "select hr_movement.hr_movement_id " +
					  			  			  "from	hr_movement " +
					  			              "where hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" ' and hr_movement.hr_process_id= ' "+process_id+" ' ";
							
							
							partner_id1 = DB.getSQLValue(get_TrxName(),sql_c_bpartner_id);
							concept_id1 = DB.getSQLValue(get_TrxName(),sql_hr_concept_id);
							movement_id = DB.getSQLValue(get_TrxName(),sql_hr_movement_id);
							
							//X_HR_Movement partner_id11 = new X_HR_Movement(getCtx(),partner_id1,get_TrxName());
							//X_HR_Movement concept_id11 = new X_HR_Movement(getCtx(),concept_id1,get_TrxName());
							X_HR_Movement movement_id1 = new X_HR_Movement(getCtx(),movement_id,get_TrxName());
							
			
							
							BigDecimal newAmount = movement_id1.getAmount();
							//BigDecimal newAmount = (movement_id1.getAmount().add(movement_id1.getAmount()));
							//int process_id1 = movement_id1.getHR_Process_ID();
							int process_id1 = movement_id1.getHR_Process_ID();
							int job_id1 = movement_id1.getHR_Job_ID();
							
							if ((movement_id > 0)) 
							{
								
								System.out.println("The partner  id :  " +movement_id1.getC_BPartner_ID());
								System.out.println("The concept  id :  " +movement_id1.getHR_Concept_ID());
								System.out.println("The hr_process_id :  " +process_id1);
								System.out.println("The hr_period_id :  " +p_HR_Period_ID);
								System.out.println("The amount id :  " +movement_id1.getAmount());
								
								
								movement_id1.setC_BPartner_ID(partner_id1);
								movement_id1.setHR_Concept_ID(concept_id1);
								movement_id1.setAmount(newAmount);
								movement_id1.setHR_Process_ID(process_id1);
								movement_id1.setHR_Job_ID(job_id1);
								
								if(movement_id1.save())
								{
									update ++;
								}
								else
								{
									log.warning("Error saving in the movement_table table");
								}
								
								
								
								System.out.println("Show totl amount Value : " +newAmount);	
								
							}
							
							
							
							System.out.println("This Block When Data is available in hr_movement table. Need to updated");
							
						}			
						
						}
									
						
						
						//else  // this else part will calculate only when overtime < 200
						//{
						
							///int ovetime1 = (overtime - 200) ;   //this if part will calculate only when overtime < 200

							///if(ovetime1 < 200)
							double ovetime1 = (overtime - 200) ;   //this if part will calculate only when overtime < 200

							if(ovetime1 < 200)
							{

								String oversql1 = "select	hr_concept.hr_concept_id " +
								"from	hr_concept  " +
								"where	hr_concept.name='1012_Other_Overtime_Time' ";
				
								PreparedStatement psmt_overtime2 = null;
								psmt_overtime2 = DB.prepareStatement (oversql1, get_TrxName());
								ResultSet overtimers2 = psmt_overtime2.executeQuery ();
								
								while(overtimers2.next()){
									
								HR_Concept_ID2 = overtimers2.getInt("hr_concept_id");
								}
												
								int HR_Concept_ID = HR_Concept_ID2;
							
								
								
							if(!available_check(partner_id,HR_Concept_ID, process_id)) //  partner_id and concept_id is not available. This function for new data
							{
								System.out.println("This Block When Data is not available in hr_movement table.");	

							double calculation = (double)(((amount1)*(((double)concept_amount)/208))*(double)(ovetime1));  // calculation part
							System.out.println("The Value of Total amount Will be paid :  " +calculation);
												
							X_HR_Movement add = new X_HR_Movement(getCtx(),0,get_TrxName());
							int HR_Department_ID = Innerrs.getInt("hr_department_id");
							Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
							BigDecimal cal = new BigDecimal(calculation);

								add.setC_BPartner_ID(partner_id);
								add.setAmount(cal);
								add.setHR_Department_ID(HR_Department_ID);
								add.setHR_Concept_ID(HR_Concept_ID);
								add.setValidFrom(now);
								add.setValidTo(now);
								add.setHR_Process_ID(process_id);
								add.setHR_Job_ID(job_id);
								if(add.save())
								{
									count ++;
									inner ++;
								}
								else
								{
									log.warning("Error saving in the movement_table table");
								}
								
							}  // end of if condition of partner_id and concept_id is not available. This function for new data
							
							
							else
								{
									System.out.println("This Block When Data is available in hr_movement table. Need to updated");
									int partner_id1 = 0;
									int concept_id1 = 0;
									int movement_id = 0;
									String 	sql_c_bpartner_id = "select hr_movement.c_bpartner_id, hr_movement.hr_concept_id " +
									  			  "from	hr_movement " +
									  			  "where hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" '";
									
									String 	sql_hr_concept_id = "select hr_movement.hr_concept_id " +
						  			  			  "from	hr_movement " +
						  			  			  "where hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" '";
									
									String 	sql_hr_movement_id = "select hr_movement.hr_movement_id " +
			  			  			  			  "from	hr_movement " +
			  			  			              "where hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" ' and hr_movement.hr_process_id= ' "+process_id+" ' ";
									
									
									partner_id1 = DB.getSQLValue(get_TrxName(),sql_c_bpartner_id);
									concept_id1 = DB.getSQLValue(get_TrxName(),sql_hr_concept_id);
									movement_id = DB.getSQLValue(get_TrxName(),sql_hr_movement_id);
									
									//X_HR_Movement partner_id11 = new X_HR_Movement(getCtx(),partner_id1,get_TrxName());
									//X_HR_Movement concept_id11 = new X_HR_Movement(getCtx(),concept_id1,get_TrxName());
									X_HR_Movement movement_id1 = new X_HR_Movement(getCtx(),movement_id,get_TrxName());
									

									
									BigDecimal newAmount = movement_id1.getAmount();
									//BigDecimal newAmount = (movement_id1.getAmount().add(movement_id1.getAmount()));
									//int process_id1 = movement_id1.getHR_Process_ID();
									int process_id1 = movement_id1.getHR_Process_ID();
									int job_id1 = movement_id1.getHR_Job_ID();
									
									if ((movement_id > 0)) 
									{
										
										System.out.println("The partner  id :  " +movement_id1.getC_BPartner_ID());
										System.out.println("The concept  id :  " +movement_id1.getHR_Concept_ID());
										System.out.println("The hr_process_id :  " +process_id1);
										System.out.println("The hr_period_id :  " +p_HR_Period_ID);
										System.out.println("The amount id :  " +movement_id1.getAmount());
										
										
										movement_id1.setC_BPartner_ID(partner_id1);
										movement_id1.setHR_Concept_ID(concept_id1);
										movement_id1.setAmount(newAmount);
										movement_id1.setHR_Process_ID(process_id1);
										movement_id1.setHR_Job_ID(job_id1);
										
										if(movement_id1.save())
										{
											update ++;
										}
										else
										{
											log.warning("Error saving in the movement_table table");
										}
										
										
										
										System.out.println("Show totl amount Value : " +newAmount);	
										
									}
									
								}
					}
							
							
						//} // end of else where only overtime 200 calculation will be done 
						
	
					}   // end of else of if part which is calculating > 200 overtime hour 
					
				}  // end of while loop of dynamic concept value query


						
					//inner ++;
				}  //end of inner while loop
					
				Innerrs.close ();
				Innerpstmt.close();
				Innerpstmt = null;
				epmloyee_id += 1;
				//log.warning("End of employee id  = "+hr_employee_id+". Number of employee id processed = "+epmloyee_id);
				//log.warning(""+inner+" Record(s) inserted and updated : " +update+  " for employee id = "+hr_employee_id);
				log.warning("End of employee id  = "+hr_employee_id+". Number of employee id processed = "+epmloyee_id);
				log.warning(""+inner+" Record(s) inserted and updated : " +update+  " for employee id = "+hr_employee_id);
				
				
			} // end of inner try block
			
			catch(Exception e){
				System.out.println("The Record is not saved in hr_movement table : " +e.getMessage());
			}
			
//			epmloyee_id += 1;
//			log.warning("End of employee id  = "+hr_employee_id+". Number of employee id processed = "+epmloyee_id);
//			log.warning(""+inner+" Record(s) inserted and updated : " +update+  " for employee id = "+hr_employee_id);
			
		}  // end of outer try block
		
	}
		
		catch(Exception e){
			log.log (Level.SEVERE, sql, e);
			}
		

		return "Done . Employee Created :  " +epmloyee_id+ " in which newly inserted : " +inner+ " and updated : " +update+ " Tiem taken : " +(System.currentTimeMillis()-start)+ "MS";
	}	//	doIt
	
	
	boolean available_check(int partner_id, int HR_Concept_ID, int process_id)
	{
		String 	sql = "select count(*) " +
					  "from	hr_movement " +
					  "where processed='N' and hr_movement.c_bpartner_id= ' "+partner_id+" '  and hr_movement.hr_concept_id= ' "+HR_Concept_ID+" '  and hr_movement.hr_process_id= '"+process_id+"' ";
		
		int count = DB.getSQLValue(get_TrxName(), sql);
		if (count > 0) 
			return true;
		else
			return false;
	}
	
	
}	//	HRCreateAttendance
