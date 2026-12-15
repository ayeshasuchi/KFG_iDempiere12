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
 * Copyright (C) 2003-2007 e-Evolution,SC. All Rights Reserved.               *
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *****************************************************************************/
package org.sysnova.process;


import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Hashtable;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.print.ReportEngine;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Language;
import org.sysnova.model.MHRConcept;
import org.eevolution.model.X_HR_Process;
import org.eevolution.model.X_HR_Period;
import org.sysnova.model.X_T_HR_Movement;

import org.sysnova.model.X_HR_History;

import org.sysnova.model.X_HR_Attendance;
import org.sysnova.model.MHRMovement;
import org.sysnova.model.MHREmployee;
import org.sysnova.model.MHRPayrollConcept;
import org.sysnova.model.MHRProcess;
import org.sysnova.model.MHRConcept;
import org.sysnova.model.MHRAttribute;

/**
 *  Debobrota Das @ Sysnova   : //   Step :  Actual HR process ----> Increment process -----> Overtime process 
 *  
 *  Update by : Masud@Sysnova   01-08-2011 *  
 *  posted column checking is commented by shyamal on:01-02-15 b'cos posted column is deleted from 360 to avoid for posting search
 */

public class KFG_IncrementCalculation_Testing extends MHRProcess implements DocAction {
	private static final long serialVersionUID = 1L;  
	public boolean complete = true;
	public static int m_process   = 0;
	public static int m_bpartner  = 0;
	public static int m_concept   = 0;
	public static int m_period    = 0;
	public static int m_payroll   = 0;
	public static int m_attribute = 0;
	public static String column_type = "I"; // this I is called Increment Type
	public static String m_columnType   = "";
	public static String m_columnRef    = "";	// When is Info (I), then it's a parameter that doesn't have business partner
	public static Timestamp m_dateFrom   = new Timestamp (System.currentTimeMillis());
	public static Timestamp m_dateTo     = new Timestamp (System.currentTimeMillis());	
	public static String m_From          = "";
	public static String m_To            = "";
	public static Hashtable<Integer,MHRMovement> m_movement = new Hashtable<Integer, MHRMovement>();
	
	public static MHRPayrollConcept[] linesConcept;
	public static MBPartner[] linesEmployee;
	
	/** This hash table is used for test Run */
	public static Hashtable<Integer,X_T_HR_Movement> t_movement = new Hashtable<Integer, X_T_HR_Movement>();
	
	/**	Lines					*/
	private MHRMovement[]		m_lines = null;

	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MHREmployee.class);
	
    /**************************************************************************
     *  Default Constructor
     *  @param ctx context
     *  @param  HR_Process_ID    To load, (0 create new order)
     */
    public KFG_IncrementCalculation_Testing(Properties ctx, int HR_Process_ID, String trxName) {
        super(ctx, HR_Process_ID,trxName);
        if (HR_Process_ID == 0) {
            setDocStatus(DOCSTATUS_Drafted);
            setDocAction(DOCACTION_Prepare);
            setC_DocType_ID(0);
            set_ValueNoCheck ("DocumentNo", null);
            setProcessed(false);
            setProcessing(false);
            ///setPosted(false);
            setHR_Department_ID(0);
            setC_BPartner_ID(0);
        }
    }

    /**
     * 	Set Processed.
     *	@param processed processed
     */
    public void setProcessed(boolean processed)
    {
        super.setProcessed(processed);
        if (get_ID() == 0)
            return;
        final String sql = "UPDATE HR_Process SET Processed=? WHERE HR_Process_ID=?";
    }	//	setProcessed
    
    
    /**
     * 	before Save
     * 	Create lines From concept payment
     */    
    protected boolean beforeSave(boolean newRecord)
    {
    	/**
    	 * Check for Basic Salary and Missing Payroll END.
    	 */
        if (getAD_Client_ID() == 0)
		{
            throw new AdempiereException("@AD_Client_ID@ = 0");
        }
        if (getAD_Org_ID() == 0)
		{
            int context_AD_Org_ID = Env.getAD_Org_ID(getCtx());
            if (context_AD_Org_ID == 0)
			{
            	throw new AdempiereException("@AD_Org_ID@ = *");
            }
            setAD_Org_ID(context_AD_Org_ID);
            log.warning("Changed Org to Context=" + context_AD_Org_ID);
        }
        setC_DocType_ID(getC_DocTypeTarget_ID());
        
    	return true;
    }     
    
    /**
     *  Asad @ Sysnova
     *  22 May, 2010 
     * 	after Save
     *  Check the validity of the employee
     * 	Reset the selected concept (HR_Concept.isReceipt = 'Y')
     */    
	protected boolean afterSave (boolean newRecord, boolean success)
    {
		if(this.getDocStatus().equals(X_HR_Process.DOCSTATUS_Drafted))
		{
			String err = checkvalidity(this);
			if(!err.equals("OK"))
				throw new AdempiereException(err);
		}
		
		if(success == false)
			return success;
		if(!this.getDocStatus().equals(X_HR_Process.DOCSTATUS_Completed))
			return success;
		
		if( this.getDocStatus().equals(X_HR_Process.DOCSTATUS_Completed) && this.isProcessed() ) 
		{
			int concept_count = 0;
	    	int concept_reset = 0;
	    	String sql = "SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID = "+getAD_Client_ID()+" AND isActive = 'Y' AND isReceipt ='Y'";
	    	PreparedStatement pstmt = null;
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					int HR_Concept_ID = rs.getInt("HR_Concept_ID");
					int no = resetConcept(HR_Concept_ID,this);
					log.fine("HR_Concept_ID = "+HR_Concept_ID+". Attribute reset = "+no);
					concept_count += 1;
					concept_reset += no;
				}
				rs.close ();
				pstmt.close ();
				pstmt = null;
			}
			catch (Exception e)
			{
				log.log (Level.SEVERE, sql, e);
			}
		}
    	return success;
    }//	afterSave
    
    
    /**************************************************************************
     * 	Process document
     *	@param processAction document action
     *	@return true if performed
     */
    public boolean processIt(String processAction) 
    {
        DocumentEngine engine = new DocumentEngine(this, getDocStatus());
        return engine.processIt(processAction, getDocAction());
    }	//	processIt
    
    
    /**	Process Message 			*/
    private String		m_processMsg = null;
    /**	Just Prepared Flag			*/
    private boolean		m_justPrepared = false;
    
    
    /**
     * 	Unlock Document.
     * 	@return true if success
     */
    public boolean unlockIt() {
        log.info("unlockIt - " + toString());
        setProcessing(false);
        return true;
    }	//	unlockIt
    
    
    /**
     * 	Invalidate Document
     * 	@return true if success
     */
    public boolean invalidateIt() {
        log.info("invalidateIt - " + toString());
        setDocAction(DOCACTION_Prepare);
        return true;
    }	//	invalidateIt
    
    
    /**************************************************************************
     *	Prepare Document
     * 	@return new status (In Progress or Invalid)
     */
    public String prepareIt()
    {
    	
        log.info("prepareIt - " + toString());
        
        X_HR_Period period = new X_HR_Period(Env.getCtx(),getHR_Period_ID(),get_TrxName());
 		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
        
		//	New or in Progress/Invalid
		if (   DOCSTATUS_Drafted.equals(getDocStatus()) 
			|| DOCSTATUS_InProgress.equals(getDocStatus())
			|| DOCSTATUS_Invalid.equals(getDocStatus())  
			|| getC_DocType_ID() == 0)
		{
			setC_DocType_ID(getC_DocTypeTarget_ID()); 
		}
        m_justPrepared = true;
        m_period = getHR_Period_ID();
        System.out.println("period id : "+m_period);
        m_payroll = getHR_Payroll_ID(); //it is payroll process's payroll
		Env.setContext(Env.getCtx(), "_Process", getHR_Process_ID());
		Env.setContext(Env.getCtx(), "_Period", getHR_Period_ID());
		Env.setContext(Env.getCtx(), "_Payroll", getHR_Payroll_ID());
		Env.setContext(Env.getCtx(), "_Department", getHR_Department_ID());
		
		log.info("info data - " + " Process: " +getHR_Process_ID()+ ", Period: " +getHR_Period_ID()+ ", Payroll: " +getHR_Payroll_ID()+ ", Department: " +getHR_Department_ID());
		// X_HR_Period pPayroll;
		// info Period
		if (getHR_Period_ID() > 0)
		{
			// pPayroll   = new X_HR_Period(Env.getCtx(),getHR_Period_ID(),get_TrxName());
			m_dateFrom = period.getStartDate();
			m_dateTo   = period.getEndDate();
			m_From     = DB.TO_DATE(period.getStartDate());
			m_To       = DB.TO_DATE(period.getEndDate());
			Env.setContext(Env.getCtx(), "_From", period.getStartDate());
			Env.setContext(Env.getCtx(), "_To", period.getEndDate());				
		}
	
		linesConcept = MHRPayrollConcept.getPayrollConcepts(this);   // for MHRPayrollConcept.getPayrollConcepts() few code i have written in MHRPayrollConcept java file. likw public static MHRPayrollConcept[] getPayrollConcepts(KFG_IncrementCalculation_Testing incrementCalculation_Testing) 
		linesEmployee = MHREmployee.getEmployees(this);				//  for MHREmployee.getEmployees() few code i have code i have written in MHREmployee java file
		//
		int count = 1;
		
		System.out.println("Period ID : " +m_period);
		System.out.println("Process ID : " +getHR_Process_ID());
		
		for(MBPartner bp: linesEmployee)	//=============================================================== Employee
		{
			if(!(isTest()))   //this is checked to ignore test table 
			{
				m_bpartner = bp.getC_BPartner_ID();
				String sqlEmployee="select hr_employee_id from hr_employee where c_bpartner_id = "+m_bpartner+""; 
				int V_HR_Employee_ID=DB.getSQLValue(get_TrxName(), sqlEmployee);
				int count1 = 0;
				int count2 = 0;
				int c_bpartner_id =0;
				int hr_history_id = 0;
				int hr_employee_id = 0;
				c_bpartner_id = 0;
				String type = null;
				int incrementamount = 0 ; 
				String incrementtype = null ;
				Timestamp servicedate = null;
				Timestamp bacl_start_date = null;
				Timestamp bacl_end_date = null;
				Timestamp period_end_date =null;
				int period_days = 0 ;
				int increment_days = 0;
				int back_increment_days = 0;
				int back_month=0;
				int back_days=0;

				// this query is used to get all employee who will get increment. this is all about amt not %
				System.out.println("Partner ID : " +m_bpartner);
			
				String sql1 =  "select 	hr_history.hr_history_id,hr_employee.hr_employee_id,c_bpartner.c_bpartner_id,hr_history.type, " +
						   "hr_history.incrementamount,hr_history.incrementtype,servicedate " +
				  "from 	hr_history  " +
				  			"join hr_employee on hr_history.hr_employee_id=hr_employee.hr_employee_id " +
				  			"join c_bpartner on hr_employee.c_bpartner_id=c_bpartner.c_bpartner_id " +
				  "where 	hr_history.hr_employee_id = " + V_HR_Employee_ID + "" +
				  			" AND hr_history.type='N' " +
				  			" AND incrementtype='AMT' " +
				  			" AND hr_history.processed= 'Y' " +
				  			" AND hr_history.processing= 'N' order by hr_history.servicedate desc";
				PreparedStatement pstmt1 = null;
				try{
				pstmt1 = DB.prepareStatement (sql1, get_TrxName());
				ResultSet rs1 = pstmt1.executeQuery ();   
				while (rs1.next ())
				{	
				hr_history_id = rs1.getInt("hr_history_id");
				hr_employee_id = rs1.getInt("hr_employee_id");
				c_bpartner_id = rs1.getInt("c_bpartner_id");
				type=rs1.getString("type");
				incrementamount = rs1.getInt("incrementamount");
				incrementtype=rs1.getString("incrementtype");
				servicedate=rs1.getTimestamp("servicedate");
		/*		}
				
				}	//end of try block 
				catch (Exception e)  
				{
					System.out.println("");
				}
	*/
				BigDecimal increment = new BigDecimal(incrementamount);
			
			/*
			 * Asad @ Sysnova
			 * Basic Salary: Global for all concepts.
			 * Stored for calculation on other percentage based concept
			 */
			BigDecimal BasicSalary = Env.ONE.negate(); //-1 indicates basic salary is not initialized.
			BigDecimal BasicSalary1 = Env.ONE.negate(); //-1 indicates basic salary is not initialized.
			
			/*
			 * Asad Addition End
			 */
			log.info("Employee " + count + "  ---------------------- " + bp.getName());
			count++;
			//m_bpartner = bp.getC_BPartner_ID();
			MHREmployee employee = MHREmployee.getActiveEmployee(getCtx(), m_bpartner, get_TrxName());
			//Env.setContext(Env.getCtx(), "_DateBirth", employee.getDateBirth());
			Env.setContext(Env.getCtx(), "_DateStart", employee.getStartDate());
			Env.setContext(Env.getCtx(), "_DateEnd", employee.getEndDate() == null ? "2999-12-31 00:00:00 0.0" : employee.getEndDate().toString());
			Env.setContext(Env.getCtx(), "_Days", org.compiere.util.TimeUtil.getDaysBetween(period.getStartDate(),period.getEndDate())+1);
			Env.setContext(Env.getCtx(), "_C_BPartner_ID", bp.getC_BPartner_ID());
			
			// this block is to get total days in period  -------------------- 
			String total_days_sql = "select startdate , enddate , ((enddate-startdate)+1) as days from hr_period " +
						 "where hr_period_id =   '"+getHR_Period_ID()+"'";

			PreparedStatement pstmt_days = null;
			try{
				pstmt_days = DB.prepareStatement (total_days_sql, get_TrxName());
			ResultSet rs_days = pstmt_days.executeQuery ();
			while (rs_days.next ())
			{	
				period_days = rs_days.getInt("days"); 
				period_end_date = rs_days.getTimestamp("enddate");
			}
			} // end of try
			catch(Exception e)
			{
				System.out.println("The error msg is  : " +e.getMessage());
			}
			
			System.out.println("Total period Days : " +period_days);

			/*
			 * Masud
			 * Date: 01-08-2011
			 * Wrong days
			 * Changed interval to Int 
			 */ 
			
			// this block is to get total increment days if increment in the same month ----------  debo
			String increment_days_sql = "select 	max(servicedate),date_part('month', max(servicedate) ), " +
													"hr_period.startdate ,date_part('month', hr_period.startdate ), " +
													"abs(cast(date_part('day',age(hr_period.startdate,max(hr_history.servicedate))) as integer)) as total_increment_days "+
													//"(max(servicedate)-hr_period.startdate) as total_increment_days " +   
										"from " +
										"hr_history " +
										"join hr_employee on hr_history.hr_employee_id=hr_employee.hr_employee_id " +
										//"join c_bpartner on hr_employee.c_bpartner_id=c_bpartner.c_bpartner_id " +
										"join hr_period on(hr_period.hr_period_id = "+getHR_Period_ID()+") " +
										"where " +
											"hr_history.hr_employee_id = " + V_HR_Employee_ID + " " +
										  	" AND hr_history.processed= 'Y' " +
										  	" AND hr_history.processing= 'N' " +
											" and hr_history.type='N'  " +
											" AND hr_period.hr_period_id = "+getHR_Period_ID()+" " +   // here getHR_Process_ID is period id.
										"group by hr_period.startdate " +
										"having date_part('month', max(servicedate) ) = date_part('month', hr_period.startdate ) ";


			PreparedStatement pstmt_increment_days = null;
			try{
				pstmt_increment_days = DB.prepareStatement (increment_days_sql, get_TrxName());
			ResultSet rs_increment_days = pstmt_increment_days.executeQuery ();
			while (rs_increment_days.next ())
			{	
				increment_days = rs_increment_days.getInt("total_increment_days"); 
			}
			} // end of try   org.postgresql.util.PSQLException: Bad value for type int : 24 days
			catch(Exception e)
			{
				System.out.println("The error msg is  : " +e.getMessage());
			}
			System.out.println("Total in the same month increment Days : " +increment_days);
			
			/*
			 * Masud@Sysnova
			 * month and days calculation 
			 * Two columns: month and day
			 * Date: 30-07-2011
			 * 
			 */
			
			// this block is to get back date total increment days  ---------  debo  
			String back_increment_days_sql = "select service_Date,servicedate_month,startdate,period_month,\n"+
					" case when periodno>12 then (total_increment_days+days-1) else total_increment_days end as total_increment_days,months,"+
					" case when periodno>12 then 0 else days end days \n"+
					" from\n"+
					" (select max(servicedate) as service_Date,date_part('month', max(servicedate)) as servicedate_month, \n" +
					" hr_period.startdate ,date_part('month', hr_period.startdate ) as period_month, hr_period.periodno , \n" +
					" ((max(servicedate)-hr_period.startdate)+1) as total_increment_days, \n" + 
					" cast(date_part('mon',age(hr_period.startdate,max(hr_history.servicedate))) as integer) as months, \n" +  
					" cast(date_part('day',age(hr_period.startdate,max(hr_history.servicedate))) as integer) as days \n" +
					" from \n" +
					" hr_history \n" +
					" join hr_employee on hr_history.hr_employee_id=hr_employee.hr_employee_id \n" +
					//"join c_bpartner on hr_employee.c_bpartner_id=c_bpartner.c_bpartner_id " +
					" join hr_period on(hr_period.hr_period_id = "+getHR_Period_ID()+") \n" +
					" where \n" +
					" hr_history.hr_employee_id = " + V_HR_Employee_ID + " \n" +
					" AND hr_history.processed= 'Y' \n" +
					" AND hr_history.processing= 'N' \n" +
					" and hr_history.type='N'  \n" +
				///	" AND hr_period.hr_period_id = "+getHR_Period_ID()+" \n" +   // here getHR_Process_ID is period id. 
					" AND hr_history.servicedate = '"+servicedate+"' \n" +   // 01-10-26 by shyamal
					" group by hr_period.startdate,hr_period.periodno) as p " ;
					//"having date_part('month', max(servicedate) ) <= date_part('month', hr_period.startdate ) ";


			PreparedStatement pstmt_back_increment_days = null;
			try{
				pstmt_back_increment_days = DB.prepareStatement (back_increment_days_sql, get_TrxName());
			ResultSet rs_back_increment_days = pstmt_back_increment_days.executeQuery ();
			while (rs_back_increment_days.next ())
			{	
				bacl_start_date = rs_back_increment_days.getTimestamp("service_Date");     
				bacl_end_date = rs_back_increment_days.getTimestamp("startdate");
				
				back_month = rs_back_increment_days.getInt("months"); 
				back_days = rs_back_increment_days.getInt("days"); 
				
				back_increment_days = rs_back_increment_days.getInt("total_increment_days"); 
			}
			} // end of try
			catch(Exception e)
			{
				System.out.println("The error msg is  : " +e.getMessage());
			}
			
			System.out.println("Total in back increment Days : " +back_increment_days);

			String already_available_value_sql = 		"select 	hr_movement.hr_movement_id, " +
															"hr_movement.c_bpartner_id, " +
															"hr_process.hr_process_id,  " +
															"hr_period.hr_period_id, " +
															"hr_movement.hr_concept_id, " +
															"hr_period.startdate,date_part('day', (hr_period.startdate) ), " + 
															"enddate,date_part('day', (hr_period.enddate) ), amount  " +
														"from 	hr_movement  " +
																"join hr_process on hr_movement.hr_process_id=hr_process.hr_process_id " +
																"join hr_period on hr_process.hr_period_id=hr_period.hr_period_id " +
														"where " +
															"hr_movement.hr_process_id = "+getHR_Process_ID()+" " +
															" AND hr_movement.c_bpartner_id = "+m_bpartner+" "; 
			
			
			if (c_bpartner_id == m_bpartner && (increment_days > 1 && increment_days <= 31))  // check whether partner fall in increment process
			{												
			System.out.println("*******************************************************Start of already Processed calculation******************************************************* ");
			PreparedStatement pstmtal_ready_available_value = null;
			try{
			pstmtal_ready_available_value = DB.prepareStatement (already_available_value_sql, get_TrxName());
			ResultSet rs_already_available_value = pstmtal_ready_available_value.executeQuery ();
			while (rs_already_available_value.next ())
			{
			int hr_movement_id_exist = rs_already_available_value.getInt("hr_movement_id");
			int c_bpartner_id_exist = rs_already_available_value.getInt("c_bpartner_id");	
			int hr_concept_id_exist = rs_already_available_value.getInt("hr_concept_id");	
			int hr_period_id_exist = rs_already_available_value.getInt("hr_period_id");	
			int hr_process_id_exist = rs_already_available_value.getInt("hr_process_id");	
			int amount_exist = rs_already_available_value.getInt("amount");
			MHRConcept con=new MHRConcept(getCtx(), hr_concept_id_exist, get_TableName());
				if(con.isReceipt() || con.getType().equals("C")) continue;	// Updated by Shyamal to handle arrears calculation when increment is in middle of processing period
			double total_exist_amount = (((double)amount_exist)/((double)period_days)); 
			int remaning_days = (period_days - increment_days);
			double increment_total_day_amount = total_exist_amount*(remaning_days);  // calculation for single day
			System.out.println("Amount For Remaing (Increment) days period : " +increment_total_day_amount);	
			BigDecimal total_existing_days_amount = new BigDecimal(increment_total_day_amount);
			
			//shyamal on 01-03-26
			if(con.getValue().equals("PF"))
			{
				total_existing_days_amount = total_existing_days_amount.setScale(0, RoundingMode.HALF_UP);
			}
			//end
			
			// this part is for updating existing record of hr_movement
			String 	sql_hr_movement_id = "select hr_movement.hr_movement_id from hr_movement where hr_movement.hr_movement_id = '"+hr_movement_id_exist+"' " ;
			int movement_id = 0;
			movement_id = DB.getSQLValue(get_TrxName(),sql_hr_movement_id);
			MHRMovement movement_id1 = new MHRMovement (Env.getCtx(), movement_id, get_TrxName());
			movement_id1.setHR_Movement_ID(hr_movement_id_exist);
			movement_id1.setAmount(total_existing_days_amount);
			movement_id1.save();
			
			//this part is used to update hr_history table's processing column. always this is N. After udating become = Y
			String 	sql_hr_history_id = "select hr_history.hr_history_id from hr_history where hr_history.hr_history_id = "+hr_history_id+" " ;
			int history_id = DB.getSQLValue(get_TrxName(), sql_hr_history_id);
			X_HR_History history = new X_HR_History(Env.getCtx(), history_id, get_TrxName());
			history.setHR_History_ID(hr_history_id);
			history.setProcessing(complete);
			history.save();
			
			}
			System.out.println("*******************************************************End of already Processed calculation******************************************************* ");	
			}
			
			catch(Exception e)
			{
				System.out.println("Exception is :  " +e.getMessage());
			}
			
			}
			
			// if days == 1 in the same month just update history table for that employee. 
			//cause the whole month is calculation using updated basic total
			if(increment_days == 1) 
			{
				String 	sql_hr_history_id1 = "select hr_history.hr_history_id from hr_history where hr_history.hr_history_id = "+hr_history_id+" " ;
				int history_id1 = DB.getSQLValue(get_TrxName(), sql_hr_history_id1);
				X_HR_History history1 = new X_HR_History(Env.getCtx(), history_id1, get_TrxName());
				int history11 = history1.getHR_History_ID();
				if(history11 > 0)
				{
				history1.setProcessing(complete);
				history1.save();
				}
			} //end
			//added by shyamal on 13-10-15: update history  processing =Y for current month increment
			if(increment_days == 0) 
			{
				String 	sql_hr_history_id1 = "select hr_history.hr_history_id from hr_history where hr_history.hr_history_id = "+hr_history_id+" " ;
				int history_id1 = DB.getSQLValue(get_TrxName(), sql_hr_history_id1);
				X_HR_History history1 = new X_HR_History(Env.getCtx(), history_id1, get_TrxName());
				int history11 = history1.getHR_History_ID();
				if(history11 > 0)
				{
				history1.setProcessing(complete);
				history1.save();
				}
			} //end shyamal
			
			if(increment_days != 0 || back_increment_days !=0)
			{
			// this query is helping to get eid bonus id 
			String sql_bonus_id = " select distinct hr_concept_id, name from hr_concept where value = '7001' ";
			int bonus_id = DB.getSQLValue(get_TrxName(), sql_bonus_id);
			MHRConcept bonus_concept_id = new MHRConcept (Env.getCtx(),bonus_id, get_TrxName());
			int bonus_concept_id1 = bonus_concept_id.getHR_Concept_ID();
			//end 
			
			// this query will fetch available number of EID bonus ....................
			String sql_bonus = "select 		count(hr_concept.hr_concept_id) as bonus_count, " + 
											"hr_concept.name as concept_name, " +
											"hr_movement.c_bpartner_id " +
								"from 	hr_movement " +
											"join hr_process  on hr_movement.hr_process_id=hr_process.hr_process_id " +
											"join hr_period  on hr_process.hr_period_id=hr_period.hr_period_id " +
											"join hr_concept  on hr_movement.hr_concept_id=hr_concept.hr_concept_id " +
								"where 	hr_movement.c_bpartner_id = '"+m_bpartner+"' " +
											" and hr_concept.value = '7001' " +
											//"and (hr_period.startdate between '"+bacl_start_date+"' and '"+bacl_end_date+"' ) " +
											//"and (hr_period.startdate >= '"+bacl_start_date+"' and hr_period.startdate < '"+period_end_date+"' ) " +
											" and (hr_period.startdate >= '"+bacl_start_date+"' and trunc(hr_period.enddate) < '"+period_end_date+"' ) " +
											" and (hr_movement.description != 'I' or hr_movement.description is null) " +
								"group by hr_movement.c_bpartner_id, hr_concept.name ";
			
			// this part will calculate eid bonus from back period      k whether partner fall in increment process
			{
				int bonus_count = 0;
				System.out.println("*******************************************************Start of already bonus Processed calculation******************************************************* ");
				PreparedStatement pstmtal_bonus = null;
				try{
				pstmtal_bonus = DB.prepareStatement (sql_bonus, get_TrxName());
				ResultSet rs_bonus = pstmtal_bonus.executeQuery ();
				while (rs_bonus.next ())
				{
				int count_bonus = rs_bonus.getInt("bonus_count");
					
				double bonus_extra_amount = (((double)count_bonus)*((double)incrementamount)); 
				System.out.println("Totla Bonus amount is :  " +bonus_extra_amount);
				// this part is adding extra bonus value into 
				MHRMovement movement1 = new MHRMovement (Env.getCtx(), 0, get_TrxName());
				movement1.setAmount(new BigDecimal(bonus_extra_amount));						
				movement1.setC_BPartner_ID(m_bpartner);
				movement1.setHR_Concept_ID(bonus_concept_id1);
				movement1.setHR_Process_ID(getHR_Process_ID());
				movement1.setHR_Department_ID(employee.getHR_Department_ID());
				movement1.setHR_Job_ID(employee.getHR_Job_ID());
				movement1.setDescription(column_type);  //  this is I = Increment Type always
				movement1.setValidFrom(m_dateFrom);
				movement1.setValidTo(m_dateTo);
				movement1.setC_Activity_ID(employee.getC_Activity_ID());
				movement1.setProcessed(true);
				movement1.save();
				// end 

				bonus_count ++;
				}
				System.out.println("*******************************************************End of already Processed bonus calculation******************************************************* ");	
				}
				
				catch(Exception e)
				{
					System.out.println("Exception is :  " +e.getMessage());
				}
			} // end of eid bonus from back period
			
			} // end of eid bonus from back period
			
			for(MHRPayrollConcept pc : linesConcept) // ====================================================  Concept      (for loop for getting all concept) 
			{
				if (c_bpartner_id == m_bpartner && (increment_days > 1 && increment_days <= 31))  // this if condition will check in between month increment calculation
				{
					String 	sql_hr_history_id = "select hr_history.hr_history_id from hr_history where hr_history.hr_history_id = "+hr_history_id+" " ;
					int history_id = DB.getSQLValue(get_TrxName(), sql_hr_history_id);
					X_HR_History history = new X_HR_History(Env.getCtx(), history_id, get_TrxName());
					history.setProcessing(complete);
					history.save();
				
				m_concept          = pc.getHR_Concept_ID();
				MHRConcept concept = new MHRConcept(getCtx(), m_concept, get_TrxName());
				m_columnType       = concept.getColumnType();
				m_columnRef        = concept.getType();
				
				/**
				 * Asad @ Sysnova
				 * 15 December, 2009 
				 * Check if the concept is compatible with this group of employee. Management/Non Management */

				if(concept.getHR_Employee_Group() != null)
				{
					if(employee.getHR_Employee_Group() != null)
					{
						if(!concept.getHR_Employee_Group().equals(employee.getHR_Employee_Group()))
							continue;
					}
				}
				/** END */
				
				// Check the concept is within a valid range for the attribute
				String attSql = "SELECT att.HR_Attribute_ID FROM HR_Attribute att" 
				 		 + " WHERE " + m_From + ">= att.ValidFrom AND (" + m_To + " <= att.ValidTo OR att.ValidTo IS NULL)"
				 		 + " AND att.HR_Concept_ID =" + m_concept
				 		 + " AND att.isActive ='Y'"
				 		 + " AND EXISTS (SELECT 1 FROM HR_Concept conc WHERE conc.isActive = 'Y' AND conc.HR_Concept_ID = att.HR_Concept_ID )";
				if (concept.isEmployee())
				{
					attSql += " AND att.C_BPartner_ID = " + employee.getC_BPartner_ID();
				}
				attSql += " ORDER BY att.ValidFrom DESC";
				m_attribute = DB.getSQLValue(get_TrxName(),attSql);
				if (m_attribute < 0 || concept.isRegistered())
				{
					log.info("Skip concept "+concept+" - attribute not found");
					continue;
				}
				MHRAttribute att =  new MHRAttribute(Env.getCtx(),m_attribute,get_TrxName());
				log.info("Concept - " + concept.getName());
				
				/**
				 * Asad @ Sysnova 08-10-2009
				 * Exclude specific Organization,Department,Job,Employee From a concept
				 * X = Amount
				 * Y = Percentage
				 */
				boolean excludeEmployee = false;
				if(concept.getType().equals(concept.TYPE_ExcludeEmployee_PercentageOfBasic)
						|| concept.getType().equals(concept.TYPE_ExcludeEmployee_Amount) )
				{
					excludeEmployee = true;
					boolean contd = false;
					
					String sql = "SELECT HR_Department_ID,HR_Job_ID,HR_Payroll_ID,C_BPartner_ID,HR_List_ID,HR_Employee_Group FROM HR_Attribute WHERE HR_Concept_ID = "+concept.getHR_Concept_ID()
					+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
					
					PreparedStatement pstmt = null;
					ResultSet rs = null;
					try
					{
						pstmt = DB.prepareStatement(sql, get_TrxName());
			            rs = pstmt.executeQuery();
			            while (rs.next())
			            {
			            	int exclude_HR_Department_ID = rs.getInt("HR_Department_ID");
			            	int exclude_HR_Job_ID = rs.getInt("HR_Job_ID");
			            	int exclude_HR_Payroll_ID = rs.getInt("HR_Payroll_ID");
			            	int exclude_C_BPartner_ID = rs.getInt("C_BPartner_ID");
			            	int exclude_HR_List_ID = rs.getInt("HR_List_ID");
			            	String exclude_HR_Employee_Group = rs.getString("HR_Employee_Group");
			            	
			            	if(!concept.isEmployee()) //Not employee specific, may be common to all
			            	{
			            		//Filter department (Filter by department only)
			            		if(employee.getHR_Department_ID() > 0 && exclude_HR_Department_ID > 0 && exclude_HR_Job_ID <= 0)
			            		{
			            			if(employee.getHR_Department_ID() == exclude_HR_Department_ID)
			            			{
			            				contd = true;
			            				break;
			            			}
			            		}
			            		//Filter designation(Filter by department and designation)
			            		if(employee.getHR_Job_ID() > 0 && exclude_HR_Job_ID > 0)
			            		{
			            			if(employee.getHR_Job_ID() == exclude_HR_Job_ID)
			            			{
			            				contd = true;
			            				break;
			            			}
			            		}
			            		//Filter payroll
			            		if(employee.getHR_Payroll_ID() > 0 && exclude_HR_Payroll_ID > 0)
			            		{
			            			if(employee.getHR_Payroll_ID() == exclude_HR_Payroll_ID)
			            			{
			            				contd = true;
			            				break;
			            			}
			            		}
			            		if(employee.getHR_Employee_Group() != null)
			            		{
			            			if(exclude_HR_Employee_Group != null)
			            			{
				            			if(employee.getHR_Employee_Group().equals(exclude_HR_Employee_Group))
				            			{
				            				contd = true;
				            				break;
				            			}
			            			}
			            		}			            		
			            	}
			            	else
			            	{
			            		//Filter employee
			            		if(employee.getC_BPartner_ID() > 0 && exclude_C_BPartner_ID > 0)
			            		{
			            			if(employee.getHR_Payroll_ID() == exclude_C_BPartner_ID)
			            			{
			            				contd = true;
			            				break;
			            			}
			            		}
			            	}
			            }// while
			            if(contd == true)
			            	continue;
			        }
				    catch (Exception e)
				    {
				       log.log(Level.SEVERE, sql, e);
				    }
				    finally
				    {
				    	DB.close(rs);
				        DB.close(pstmt);
				        rs= null;
				        pstmt = null;
				    }
				} //Exclude Employee
				/**
				 * Code for excluding employee end
				 */
				/*
				 * Asad @ Sysnova 26-07-2009
				 * To control the Departmentwise,Job(Designation)wise allocation
				 */
				/** If the previous filter (exclude employee) works then this filter should not work */
				if(!concept.isEmployee() && excludeEmployee == false)	//not employee specific concept, may be general to all employee.
				{
					//Filter organization
					if(employee.getAD_Org_ID() > 0 && att.getAD_Org_ID() > 0)
					{
						if(employee.getAD_Org_ID() != att.getAD_Org_ID())
							continue;
					}
					//Filter department
					if(employee.getHR_Department_ID() > 0 && att.getHR_Department_ID() > 0)
					{
						if(employee.getHR_Department_ID() != att.getHR_Department_ID())
							continue;
					}
					//Filter designation
					if(employee.getHR_Job_ID() > 0 && att.getHR_Job_ID() > 0)
					{
						if(employee.getHR_Job_ID() != att.getHR_Job_ID())
							continue;
					}
					//Filter payroll
					if(employee.getHR_Payroll_ID() > 0 && att.getHR_Payroll_ID() > 0)
					{
						if(employee.getHR_Payroll_ID() != att.getHR_Payroll_ID())
							continue;
					}
					/**
					 * Asad @ Sysnova
					 * 14 December,2009 
					 * According to modified decision all employee are 
					 * 1. Management staff (Asst. Officer / Higher)
					 * 2. Non Management staff (Below Asst. Officer / Worker)
					 */
					
					
					if(employee.getHR_Employee_Group() !=null)
					{
						if(att.getHR_Employee_Group() != null)
						{
							if(!employee.getHR_Employee_Group().equals(att.getHR_Employee_Group()))
								continue;
						}
					}
				}
			
				if(concept.getType().equals(MHRConcept.TYPE_Basic))
				{
					if(BasicSalary.signum() == 1)
					{
						log.warning("Warning::Basic Salary already initialized. But updating again. Probably you have more than one basic concept");
					}
					BasicSalary = att.getAmount(); //Stored for future use purpose
					BasicSalary1 = (BasicSalary.subtract(increment));
					double BasicSalary11 = BasicSalary1.doubleValue();
					double total_basic_amount = (BasicSalary11/(double)period_days);  // calculation for single day
					double increment_total_day_amount = (total_basic_amount*(double)increment_days);  // calculation for before increment day
						System.out.println("*******************************************************(Basic Start)*******************************************************");
						System.out.println("Partner ID : " +bp.getC_BPartner_ID());
						System.out.println("Concept ID : " +concept.getHR_Concept_ID());
						System.out.println("After Increment amount : " +BasicSalary);
						System.out.println("Before Increment Amount : " +BasicSalary11);
						System.out.println("Total Before Incremented Period Amount : " +increment_total_day_amount);
										
						BigDecimal increment_total_day_amount11 = new BigDecimal(increment_total_day_amount);
						MHRMovement movement = new MHRMovement (Env.getCtx(), 0, get_TrxName());
						movement.setAmount(increment_total_day_amount11);						
						movement.setC_BPartner_ID(m_bpartner);
						movement.setHR_Concept_ID(m_concept);
						movement.setHR_Concept_Category_ID(concept.getHR_Concept_Category_ID());
						movement.setHR_Process_ID(getHR_Process_ID());
						movement.setHR_Department_ID(employee.getHR_Department_ID());
						movement.setHR_Job_ID(employee.getHR_Job_ID());
						movement.setDescription(column_type);  //  this is I = Increment Type always
						movement.setAD_Rule_ID(att.getAD_Rule_ID());
						movement.setValidFrom(m_dateFrom);
						movement.setValidTo(m_dateTo);
						movement.setIsPrinted(att.isPrinted());
						movement.setIsRegistered(concept.isRegistered());
						movement.setC_Activity_ID(employee.getC_Activity_ID());
						movement.setProcessed(true);
						movement.save();
						System.out.println("*******************************************************(Basic End)*******************************************************");
				}// Basic
				else if(concept.getType().equals(MHRConcept.TYPE_PercentageOfBasic) || 
						concept.getType().equals(MHRConcept.TYPE_ExcludeEmployee_PercentageOfBasic)) // PercentageOfBasic Salary /** && concept.isEmployee()*/
				{	
					if(BasicSalary.signum() != 1)
					{
						/** Basic Salary Not initialized. Try to get the basic salary */
						BasicSalary = getBasicSalary(bp.getC_BPartner_ID());
						if(BasicSalary.signum() != 1)
						{
							log.warning("No Basic Salary Defined for Employee="+bp.getC_BPartner_ID());
							continue;
						}
					}
					
					BigDecimal BasicSalary12 = (BasicSalary.subtract(increment));  
					System.out.println("Amount to be calculated in %  : " +BasicSalary12);
					//BigDecimal amount = BasicSalary1.multiply(att.getAmount()).divide(Env.ONEHUNDRED);
					BigDecimal amount = BasicSalary12.multiply(att.getAmount()).divide(Env.ONEHUNDRED);
					//BigDecimal amount = BasicSalary1.multiply(att.getAmount()).divide(Env.ONEHUNDRED); it was before
					double percentage_whole_period_days = amount.doubleValue();
					double total_basic_amount = (percentage_whole_period_days/(double)period_days);  // calculation for single day
					double increment_total_day_amount1 = (total_basic_amount*(double)increment_days);  // calculation for before increment day
					
					if(amount.signum()==-1)
					{	
						//log.saveWarning("PayrollWarning", "Warning: Negative entry");
						log.warning("Negative entry");    
					}
							
					if(amount.signum()== 0)
					{	
						//log.saveWarning("PayrollWarning", "Warning: Zero entry");
						log.warning("Skipping Zero entry");
						continue;
					}
						
					System.out.println("*******************************************************(Percentage of Basic Start)*******************************************************");
						System.out.println("Partner ID : " +bp.getC_BPartner_ID());
						System.out.println("Concept ID : " +concept.getHR_Concept_ID());
						System.out.println("Amount For Whole month Period: " +amount);
						System.out.println("Amount For One day : " +total_basic_amount);
						System.out.println("Amount For Increment period : " +increment_total_day_amount1);
						
						BigDecimal increment_total_day_amount22 = new BigDecimal(increment_total_day_amount1);

                       //////shyamal on 01-02-2026: for PF 
						if(concept.getValue().equals("PF"))
						{
							boolean isPFAllow=(boolean)employee.get_Value("isAllowPF");
							if(isPFAllow)
							{
								boolean IsPFEligible= IsPFEligible(employee.getHR_Employee_ID());
								if(IsPFEligible)
								{
									increment_total_day_amount22 = increment_total_day_amount22.multiply(att.getAmount()).divide(Env.ONEHUNDRED);
									increment_total_day_amount22=increment_total_day_amount22.setScale(0, RoundingMode.HALF_UP);
								}
								else
								{
									increment_total_day_amount22=Env.ZERO;
								}
							}
						}
						if(increment_total_day_amount22.compareTo(Env.ZERO)==0)
						{	
							log.warning("Skipping Zero entry");
							continue;
						}
						
					    ////end PF ////
						
                        MHRMovement movement = new MHRMovement (Env.getCtx(), 0, get_TrxName());
						movement.setAmount(increment_total_day_amount22);						
						movement.setC_BPartner_ID(m_bpartner);
						movement.setHR_Concept_ID(m_concept);
						movement.setHR_Concept_Category_ID(concept.getHR_Concept_Category_ID());
						movement.setHR_Process_ID(getHR_Process_ID());
						movement.setHR_Department_ID(employee.getHR_Department_ID());
						movement.setHR_Job_ID(employee.getHR_Job_ID());
						movement.setDescription(column_type);  //  this is I = Increment Type always
						movement.setAD_Rule_ID(att.getAD_Rule_ID());
						movement.setValidFrom(m_dateFrom);
						movement.setValidTo(m_dateTo);
						movement.setIsPrinted(att.isPrinted());
						movement.setIsRegistered(concept.isRegistered());
						movement.setC_Activity_ID(employee.getC_Activity_ID());
						movement.setProcessed(true);
						movement.save();
						System.out.println("*******************************************************(Percentage of Basic End)*******************************************************");
				} // PercentageOfBasic
				}  // end of if condition which is calculating increment in the same month 
				// this if condition is to be used to calculate back date increment. 
				if (c_bpartner_id == m_bpartner && (back_increment_days < 0))  // here 1000213 is hard code for EID bonus concept id. This concept will be skipped 
				{
					String 	sql_hr_history_id = "select hr_history.hr_history_id from hr_history where hr_history.hr_history_id = "+hr_history_id+" " ;
					int history_id = DB.getSQLValue(get_TrxName(), sql_hr_history_id);
					X_HR_History history = new X_HR_History(Env.getCtx(), history_id, get_TrxName());
					history.setProcessing(complete);
					history.save();
					//shyamal on 10-08-23
					history.getServiceDate();
					String sqlPeriod="select hr_period_id from hr_period where '"+history.getServiceDate()+"' between startdate and enddate  ";
					int periodID=DB.getSQLValue(get_TrxName(), sqlPeriod);
					X_HR_Period hpd=new X_HR_Period(getCtx(), periodID,get_TrxName());
					//end
					m_concept          = pc.getHR_Concept_ID();
					MHRConcept concept = new MHRConcept(getCtx(), m_concept, get_TrxName());
					m_columnType       = concept.getColumnType();
					m_columnRef        = concept.getType();
				
				/**
				 * Asad @ Sysnova
				 * 15 December, 2009 
				 * Check if the concept is compatible with this group of employee. Management/Non Management */

				if(concept.getHR_Employee_Group() != null)
				{
					if(employee.getHR_Employee_Group() != null)
					{
						if(!concept.getHR_Employee_Group().equals(employee.getHR_Employee_Group()))
							continue;
					}
				}
				/** END */
				// Check the concept is within a valid range for the attribute
				String attSql = "SELECT att.HR_Attribute_ID FROM HR_Attribute att" 
					 		 + " WHERE " + m_From + ">= att.ValidFrom AND (" + m_To + " <= att.ValidTo OR att.ValidTo IS NULL)"
					 		 + " AND att.HR_Concept_ID =" + m_concept
					 		 + " AND att.isActive ='Y'"
					 		 + " AND EXISTS (SELECT 1 FROM HR_Concept conc WHERE conc.isActive = 'Y' AND conc.HR_Concept_ID = att.HR_Concept_ID )";
					if (concept.isEmployee())
					{
						attSql += " AND att.C_BPartner_ID = " + employee.getC_BPartner_ID();
						//attSql += " AND (att.HR_Employee_ID =" + employee.get_ID() + " OR att.HR_Employee_ID IS NULL)";
					}
					attSql += " ORDER BY att.ValidFrom DESC";
					m_attribute = DB.getSQLValue(get_TrxName(),attSql);
					if (m_attribute < 0 || concept.isRegistered())
					{
						log.info("Skip concept "+concept+" - attribute not found");
						continue;
					}
		
				MHRAttribute att =  new MHRAttribute(Env.getCtx(),m_attribute,get_TrxName());
				log.info("Concept - " + concept.getName());
				
				/**
				 * Asad @ Sysnova 08-10-2009
				 * Exclude specific Organization,Department,Job,Employee From a concept
				 * X = Amount
				 * Y = Percentage
				 */
				boolean excludeEmployee = false;
				if(concept.getType().equals(concept.TYPE_ExcludeEmployee_PercentageOfBasic)
						|| concept.getType().equals(concept.TYPE_ExcludeEmployee_Amount) )
				{
					excludeEmployee = true;
					boolean contd = false;
					
					String sql = "SELECT HR_Department_ID,HR_Job_ID,HR_Payroll_ID,C_BPartner_ID,HR_List_ID,HR_Employee_Group FROM HR_Attribute WHERE HR_Concept_ID = "+concept.getHR_Concept_ID()
					+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
					
					PreparedStatement pstmt = null;
					ResultSet rs = null;
					try
					{
						pstmt = DB.prepareStatement(sql, get_TrxName());
			            rs = pstmt.executeQuery();
			            while (rs.next())
			            {
			            	int exclude_HR_Department_ID = rs.getInt("HR_Department_ID");
			            	int exclude_HR_Job_ID = rs.getInt("HR_Job_ID");
			            	int exclude_HR_Payroll_ID = rs.getInt("HR_Payroll_ID");
			            	int exclude_C_BPartner_ID = rs.getInt("C_BPartner_ID");
			            	int exclude_HR_List_ID = rs.getInt("HR_List_ID");
			            	String exclude_HR_Employee_Group = rs.getString("HR_Employee_Group");
			            	
			            	if(!concept.isEmployee()) //Not employee specific, may be common to all
			            	{
			            		//Filter department (Filter by department only)
			            		if(employee.getHR_Department_ID() > 0 && exclude_HR_Department_ID > 0 && exclude_HR_Job_ID <= 0)
			            		{
			            			if(employee.getHR_Department_ID() == exclude_HR_Department_ID)
			            			{
			            				contd = true;
			            				break;
			            			}
			            		}
			            		//Filter designation(Filter by department and designation)
			            		if(employee.getHR_Job_ID() > 0 && exclude_HR_Job_ID > 0)
			            		{
			            			if(employee.getHR_Job_ID() == exclude_HR_Job_ID)
			            			{
			            				contd = true;
			            				break;
			            			}
			            		}
			            		//Filter payroll
			            		if(employee.getHR_Payroll_ID() > 0 && exclude_HR_Payroll_ID > 0)
			            		{
			            			if(employee.getHR_Payroll_ID() == exclude_HR_Payroll_ID)
			            			{
			            				contd = true;
			            				break;
			            			}
			            		}
				            		if(employee.getHR_Employee_Group() != null)
			            		{
			            			if(exclude_HR_Employee_Group != null)
			            			{
				            			if(employee.getHR_Employee_Group().equals(exclude_HR_Employee_Group))
				            			{
				            				contd = true;
				            				break;
				            			}
			            			}
			            		}			            		
			            	}
			            	else
			            	{
			            		//Filter employee
			            		if(employee.getC_BPartner_ID() > 0 && exclude_C_BPartner_ID > 0)
			            		{
			            			if(employee.getHR_Payroll_ID() == exclude_C_BPartner_ID)
			            			{
			            				contd = true;
			            				break;
			            			}
			            		}
			            	}

			            }// while
			            if(contd == true)
			            	continue;
			        }
				    catch (Exception e)
				    {
				       log.log(Level.SEVERE, sql, e);
				    }
				    finally
				    {
				    	DB.close(rs);
				        DB.close(pstmt);
				        rs= null;
				        pstmt = null;
				    }
				} //Exclude Employee
				
				/**
				 * Code for excluding employee end
				 */
				/*
				 * Asad @ Sysnova 26-07-2009
				 * To control the Departmentwise,Job(Designation)wise allocation
				 */
				/** If the previous filter (exclude employee) works then this filter should not work */
				
				else if(!concept.isEmployee() && excludeEmployee == false)	//not employee specific concept, may be general to all employee.
				{
					
					//Filter organization
					if(employee.getAD_Org_ID() > 0 && att.getAD_Org_ID() > 0)
					{
						if(employee.getAD_Org_ID() != att.getAD_Org_ID())
							continue;
					}
					//Filter department
					if(employee.getHR_Department_ID() > 0 && att.getHR_Department_ID() > 0)
					{
						if(employee.getHR_Department_ID() != att.getHR_Department_ID())
							continue;
					}
					//Filter designation
					if(employee.getHR_Job_ID() > 0 && att.getHR_Job_ID() > 0)
					{
						if(employee.getHR_Job_ID() != att.getHR_Job_ID())
							continue;
					}
					//Filter payroll
					if(employee.getHR_Payroll_ID() > 0 && att.getHR_Payroll_ID() > 0)
					{
						if(employee.getHR_Payroll_ID() != att.getHR_Payroll_ID())
							continue;
					}
					if(employee.getHR_Employee_Group() !=null)
					{
						if(att.getHR_Employee_Group() != null)
						{
							if(!employee.getHR_Employee_Group().equals(att.getHR_Employee_Group()))
								continue;
						}
					}
				
				}

				System.out.println("Concept name : " +concept.getName());
				System.out.println("Concept ID : " +m_concept);
				if(concept.getType().equals(MHRConcept.TYPE_Basic))
				{
					if(BasicSalary.signum() == 1)
					{
						log.warning("Warning::Basic Salary already initialized. But updating again. Probably you have more than one basic concept");
					}

					BasicSalary = att.getAmount(); //Stored for future use purpose
					BasicSalary1 = (BasicSalary.subtract(increment));
					BigDecimal back_increment_total_day=new BigDecimal (back_increment_days*(-1));
					BigDecimal back_increment_total_day_amount = BasicSalary1.multiply(back_increment_total_day);  // calculation for back days amount
						System.out.println("Start Date (Basic):: :: "+bacl_start_date);
						System.out.println("End Date (Basic)  :: :: "+bacl_end_date);
						double back_amount =  incrementamount;
						double total_amount =0;
						double total_amount_month =0;
						double total_amount_days =0;
						int days =0;
						
						int start_dates_day =0;
						start_dates_day = bacl_start_date.getDate();
												
						// from here back date basic calculation will be done
						System.out.println("Total month : " +back_month);
						System.out.println("Total days : " +back_days);
						
						/*
						 *  Masud@Sysnova.com
						 *  Date: 31-Jul-2011
						 */
						
						if(back_month!=0)
						{
							total_amount_month = (back_amount*back_month);
						}
						if(back_days!=0)
						{							
							int m1=1+bacl_start_date.getMonth();
							int date1 = bacl_start_date.getDate();
							int start_year=bacl_start_date.getYear();
							
							System.out.println("Month : " +m1);
							System.out.println("Date : " +date1);

							int year = 1900+start_year;
					        int month = m1;//Calendar.FEBRUARY;
					        int date = 0;
					        System.out.println("Year : " +year);
					        System.out.println("Month : " +month);
					        GregorianCalendar cal = new GregorianCalendar(Language.getLoginLanguage().getLocale());
					        cal.set(year, month, date);
					        days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

							total_amount_days = (((back_amount)/(double)(days))*(double)back_days);
						}
					
						System.out.println("Total days in start month : " +days);
						System.out.println("Total increment amount : " +back_amount);
						System.out.println("Total month amount : " +total_amount_month);
						System.out.println("Total days amount : " +total_amount_days);
																			
						total_amount = (double)(total_amount_month)+(double)(total_amount_days);
						System.out.println("Total amount : " +total_amount);
	
						System.out.println("*******************************************************(Basic Start)*******************************************************");
						
						MHRMovement movement = new MHRMovement (Env.getCtx(), 0, get_TrxName());
						movement.setAmount(new BigDecimal(total_amount));						
						movement.setC_BPartner_ID(m_bpartner);
						movement.setHR_Concept_ID(m_concept);
						movement.setHR_Concept_Category_ID(concept.getHR_Concept_Category_ID());
						movement.setHR_Process_ID(getHR_Process_ID());
						movement.setHR_Department_ID(employee.getHR_Department_ID());
						movement.setHR_Job_ID(employee.getHR_Job_ID());
						movement.setDescription(column_type);  //  this is I = Increment Type always
						movement.setAD_Rule_ID(att.getAD_Rule_ID());
						movement.setValidFrom(m_dateFrom);
						movement.setValidTo(m_dateTo);
						movement.setIsPrinted(att.isPrinted());
						movement.setIsRegistered(concept.isRegistered());
						movement.setC_Activity_ID(employee.getC_Activity_ID());
						movement.setProcessed(true);
						movement.save();

						System.out.println("*******************************************************(Basic End)*******************************************************");
					
				}// Basic
				
				else if((concept.getType().equals(MHRConcept.TYPE_PercentageOfBasic) || 
						concept.getType().equals(MHRConcept.TYPE_ExcludeEmployee_PercentageOfBasic)) && 
						((concept.getName().equals("5001_House Rent(+)(%Basic)")) || (concept.getName().equals("5002_Medical(+)(%Basic)")) || (concept.getName().equals("5003_Conveyance(+)(%Basic)"))  || (concept.getValue().equals("PF")))) // PercentageOfBasic Salary /** && concept.isEmployee()*/
				{

					if(BasicSalary.signum() != 1)
					{
						/** Basic Salary Not initialized. Try to get the basic salary */
						BasicSalary = getBasicSalary(bp.getC_BPartner_ID());
						if(BasicSalary.signum() != 1)
						{
							log.warning("No Basic Salary Defined for Employee="+bp.getC_BPartner_ID());
							continue;
						}
					}
					
					///Arear for PF shyamal on:01-03-26
					if(concept.getValue().equals("PF"))
					{
						
						boolean isPFAllow=(boolean)employee.get_Value("isAllowPF");
						if(isPFAllow)
						{
							Timestamp PFEligibleDate= PFEligibleDate(employee.getHR_Employee_ID());
							if(PFEligibleDate.compareTo(bacl_start_date)<=0)
							{
								Timestamp pfDate = Timestamp.valueOf("2026-01-01 00:00:00");
								if (bacl_start_date.before(pfDate)) 
								{
									    System.out.println("Service date is before 2026-01-01");
									    bacl_start_date=pfDate;
									   
									    back_increment_days = (int) ChronoUnit.DAYS.between(
									    		bacl_start_date.toLocalDateTime().toLocalDate(),
									    		m_dateFrom.toLocalDateTime().toLocalDate()
									    );
									    back_increment_days=(back_increment_days-1);
									    System.out.println(back_increment_days);
									    
			
									    LocalDate startDate = m_dateFrom.toLocalDateTime().toLocalDate();
									    LocalDate serviceDate = bacl_start_date.toLocalDateTime().toLocalDate();
									    Period pd = Period.between(serviceDate, startDate);
			
									    back_month = pd.getMonths();
									    back_days = pd.getDays();
									
									}
									/*else
									{
										 back_month = 0;
										 back_days = 0;
										
									}*/
								
							}
							else
							{
								 back_month = 0;
								 back_days = 0;
								
							}
						}
					}
					/// end Arear for PF shyamal on:01-03-26
					
					//incrementamount
					
					BigDecimal amount = increment.multiply(att.getAmount()).divide(Env.ONEHUNDRED);
					double amount2 = amount.doubleValue();
					System.out.println("Start Date (Percentage of Basic):: :: "+bacl_start_date);
					System.out.println("End Date (Percentage of Basic):::: "+bacl_end_date);
					double back_amount =  amount2;
					double total_amount =0;
					double total_amount_month =0;
					double total_amount_days =0;
					int days =0;
					int start_dates_day =0;
					start_dates_day = bacl_start_date.getDate();
					// from here back date basic calculation will be done
					System.out.println("Total month : " +back_month);
					System.out.println("Total days : " +back_days);
					if(back_month!=0)
					{
						total_amount_month = (back_amount*back_month);
					}
					if(back_days!=0)
					{							
						int m1=1+bacl_start_date.getMonth();
						int date1 = bacl_start_date.getDate();
						int start_year=bacl_start_date.getYear();
						
						System.out.println("Month : " +m1);
						System.out.println("Date : " +date1);
						
						bacl_start_date=servicedate; ///shyamal on: 01-03-26 for PF

						int year = 1900+start_year;
				        int month = m1;//Calendar.FEBRUARY; 
				        int date = 0;
				        System.out.println("Year : " +year);
				        System.out.println("Month : " +month);
				        GregorianCalendar cal = new GregorianCalendar(Language.getLoginLanguage().getLocale());
				        cal.set(year, month, date);
				        days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

						total_amount_days = (((back_amount)/(double)(days))*(double)back_days);
					}
					System.out.println("Total days in start month : " +days);
					System.out.println("Total increment amount : " +back_amount);
					System.out.println("Total month amount : " +total_amount_month);
					System.out.println("Total days amount : " +total_amount_days);
																		
					total_amount = (double)(total_amount_month)+(double)(total_amount_days);
					System.out.println("Total amount : " +total_amount);
					if(amount.signum()==-1)
					{	
						log.warning("Negative entry");    
					}
					if(amount.signum()== 0)
					{	
						log.warning("Skipping Zero entry");
						continue;
					}
					if(total_amount== 0.0)
					{	
						log.warning("Skipping Zero entry");
						continue;
					}
						System.out.println("*******************************************************(Percentage of Basic Start)*******************************************************");
					
						MHRMovement movement = new MHRMovement (Env.getCtx(), 0, get_TrxName());
						movement.setAmount(new BigDecimal(total_amount));						
						movement.setC_BPartner_ID(m_bpartner);
						movement.setHR_Concept_ID(m_concept);
						movement.setHR_Concept_Category_ID(concept.getHR_Concept_Category_ID());
						movement.setHR_Process_ID(getHR_Process_ID());
						movement.setHR_Department_ID(employee.getHR_Department_ID());
						movement.setHR_Job_ID(employee.getHR_Job_ID());
						movement.setDescription(column_type);  //  this is I = Increment Type always
						movement.setAD_Rule_ID(att.getAD_Rule_ID());
						movement.setValidFrom(m_dateFrom);
						movement.setValidTo(m_dateTo);
						movement.setIsPrinted(att.isPrinted());
						movement.setIsRegistered(concept.isRegistered());
						movement.setC_Activity_ID(employee.getC_Activity_ID());
						movement.setProcessed(true);
						movement.save();

						System.out.println("*******************************************************(Percentage of Basic End)*******************************************************");

				} // PercentageOfBasic
				
				//	added by shyamal on 10-08-2023
				else if(concept.getType().equals(MHRConcept.TYPE_UnauthorizedAbsent) )
				{
					String sql = "SELECT coalesce(UnauthorizedAbsent,0) FROM HR_Attendance WHERE HR_Employee_ID = " + employee.getHR_Employee_ID() + " AND HR_Period_ID = ?" //+getHR_Period_ID()
						+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
					
					BigDecimal DaysAbsent = DB.getSQLValueBD(get_TrxName(), sql, periodID); //getHR_Period_ID());
                    if(DaysAbsent==null) DaysAbsent=Env.ZERO;					
					if(DaysAbsent.compareTo(Env.ZERO) == -1)
					{ 
						log.warning("Absence is Invalid for HR_Employee_ID =" + getHR_Employee_ID());
						continue;
					}					
					else
					{
						if(DaysAbsent.signum() != 1)
						{
							continue;
						}
						BigDecimal absentPenalty=Env.ZERO;
						
						if(employee.getStartDate().compareTo(history.getServiceDate())>=0){
							String sqlPerioddays="select (enddate::date-startdate::date)+1 from hr_period where '"+employee.getStartDate()+"' between startdate and enddate  ";
							int perioddays=DB.getSQLValue(get_TrxName(), sqlPerioddays);
							absentPenalty=(((increment.multiply(new BigDecimal(2))).divide(new BigDecimal(perioddays),4, BigDecimal.ROUND_HALF_UP)).multiply(DaysAbsent)).abs();
						}
						else
						{
							absentPenalty=((increment.divide(new BigDecimal(30),4, BigDecimal.ROUND_HALF_UP)).multiply(DaysAbsent)).abs();
						}
						if(absentPenalty.compareTo(Env.ZERO) == 1){
						    saveMovement(Env.ZERO,absentPenalty,att.getTextMsg(),att.getDescription()
						    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);
						}
					}
				} //TYPE_UnauthorizedAbsent
				else if(concept.getType().equals(MHRConcept.TYPE_OtherLeaveUnpaid) && !concept.getName().contains("Late Leave"))
				{
					BigDecimal DaysAbsent=Env.ZERO;
					String sql = "SELECT coalesce(OtherLeave2,0) FROM HR_Attendance WHERE HR_Employee_ID = "+employee.getHR_Employee_ID()+ " AND HR_Period_ID = ?"//+getHR_Period_ID()
						+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
					 DaysAbsent = DB.getSQLValueBD(get_TrxName(), sql, periodID);//getHR_Period_ID());
                      if(DaysAbsent==null) DaysAbsent=Env.ZERO;
						if(DaysAbsent.signum() != 1)
						{
							continue;
						}
						BigDecimal AbsentPenalty = (((increment.multiply(new BigDecimal(2))).multiply(DaysAbsent)).divide(new BigDecimal(back_increment_days),4, BigDecimal.ROUND_HALF_UP)).abs();
						if(AbsentPenalty.compareTo(Env.ZERO) == 1){
						    saveMovement(Env.ZERO,AbsentPenalty,att.getTextMsg(),att.getDescription()
						    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);						
						}
				} //Unpaid leave
				else if(concept.getValue().equals("1010")) // || concept.getValue().equals("1012"))
				{
					BigDecimal othour=Env.ZERO;
					String sql = "SELECT coalesce(overtimevalue,0) FROM HR_Attendance WHERE HR_Employee_ID = " + employee.getHR_Employee_ID() + " AND HR_Period_ID = ?"//+getHR_Period_ID()
						+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
					 othour = DB.getSQLValueBD(get_TrxName(), sql, periodID);//getHR_Period_ID());
                        if(othour==null) othour=Env.ZERO;
						if(othour.signum() != 1)
						{
							continue;
						}
						BigDecimal otamt = ((increment.multiply(new BigDecimal(2))).divide(new BigDecimal(208),4, BigDecimal.ROUND_HALF_UP)).multiply(othour).abs();
						if(otamt.compareTo(Env.ZERO) == 1){
						    saveMovement(Env.ZERO,otamt,att.getTextMsg(),att.getDescription()
						    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);						
						}
				} //overtime
				else if(concept.getValue().equals("1013"))
				{
					BigDecimal workonfh=Env.ZERO;
					String sql = "SELECT coalesce(workonfh,0) FROM HR_Attendance WHERE HR_Employee_ID = " + employee.getHR_Employee_ID() + " AND HR_Period_ID = ?"//+getHR_Period_ID()
						+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
						workonfh = DB.getSQLValueBD(get_TrxName(), sql, periodID);//getHR_Period_ID());
                        if(workonfh==null) workonfh=Env.ZERO;
						if(workonfh.signum() != 1)
						{
							continue;
						}
						BigDecimal workonfhAmt = ((increment.multiply(new BigDecimal(2))).divide(new BigDecimal(30),4, BigDecimal.ROUND_HALF_UP)).multiply(workonfh).abs();
						if(workonfhAmt.compareTo(Env.ZERO) == 1){
						    saveMovement(Env.ZERO,workonfhAmt,att.getTextMsg(),att.getDescription()
						    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);						
						}
				} //work on festival holiday
			/*	else if(concept.getValue().equals("2041"))
				{
					BigDecimal perioddays=getPeriodDays(periodID);
					String sqlUnauth = "SELECT coalesce(UnauthorizedAbsent,0) FROM HR_Attendance WHERE HR_Employee_ID = " + employee.getHR_Employee_ID() + " AND HR_Period_ID = ?"//+getHR_Period_ID()
							+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
					BigDecimal unauth = DB.getSQLValueBD(get_TrxName(), sqlUnauth, periodID);//getHR_Period_ID());
                    if(unauth==null) unauth=Env.ZERO;
					
					String sqlUnpaidLV = "SELECT coalesce(OtherLeave2,0) FROM HR_Attendance WHERE HR_Employee_ID = " + employee.getHR_Employee_ID() + " AND HR_Period_ID = ?"//+getHR_Period_ID()
							+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
					BigDecimal unpaidLV = DB.getSQLValueBD(get_TrxName(), sqlUnpaidLV, periodID);//getHR_Period_ID());
					if(unpaidLV==null) unpaidLV=Env.ZERO;

					BigDecimal present=perioddays.subtract(unauth).subtract(unpaidLV);
					
					if(present.signum() != 1)
					{
						continue;
					}
					BigDecimal specialAmt = (att.getAmount().divide(perioddays,4, BigDecimal.ROUND_HALF_UP)).multiply(present).abs();
					if(specialAmt.compareTo(Env.ZERO) == 1){
					    saveMovement(Env.ZERO,specialAmt,att.getTextMsg(),att.getDescription()
					    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
							employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
							,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
							,true
							);						
					}
				}*/
				//end added by shyamal on 10-08-2023
				}  // end of if condition which is calculating back date increment in the not same month  
			}
			System.out.println("------------------------  end of concept  ------------------------");
			}  	
			///
		 }
				
		
			catch (Exception e)  
			{
				System.out.println("");
			}
			///
		}
		}
		System.out.println("------------------------  end of employee  ------------------------");
		/** tag the attendance field as read only */
		if(isTest() == false)
		{
			String sql = "SELECT HR_Attendance_ID " +
					" FROM HR_Attendance " +
					" WHERE HR_Employee_ID = " + getHR_Employee_ID() +
					" AND HR_Period_ID = "+getHR_Period_ID()+
					" AND AD_Client_ID = " +getAD_Client_ID()+
					" AND IsActive = 'Y'";
					
			int HR_Attendance_ID = DB.getSQLValue(get_TrxName(), sql);
			if(HR_Attendance_ID > 0)
			{
				X_HR_Attendance atd = new X_HR_Attendance(getCtx(),HR_Attendance_ID,get_TrxName());
				atd.setProcessing(true);
				if(!atd.save())
				{
					log.warning("Counld not update attendance entry");
				}
			}
		}
		if(isTest())
		{
			return DocAction.STATUS_Drafted;
		}
		else
			return DocAction.STATUS_InProgress;
    }	//	prepareIt
    
    /**
     * 	Approve Document
     * 	@return true if success
     */
    public boolean  approveIt() {
    	return true;
    }	//	approveIt
    
    
    /**
     * 	Reject Approval
     * 	@return true if success
     */
    public boolean rejectIt() {
        log.info("rejectIt - " + toString());
        return true;
    }	//	rejectIt
    
    
    /**************************************************************************
     * 	Complete Document
     * 	@return new status (Complete, In Progress, Invalid, Waiting ..)
     */
    public String completeIt() 
    {
    	if (DOCACTION_Prepare.equals(getDocAction()))
		{
			setProcessed(false);
			return DocAction.STATUS_InProgress;
		}
 		//
	   	X_HR_Period period = new X_HR_Period(getCtx(),getHR_Period_ID(),get_TrxName());
    	period.setProcessed(true);
    	period.save();
		setProcessed(true);	
		setDocAction(DOCACTION_Close);
		return DocAction.STATUS_Completed;
    	
    }	//	completeIt
    
    
    /**
     * 	Post Document - nothing
     * 	@return true if success
     */
    public boolean postIt() {
        log.info("postIt - " + toString());
        return false;
    }	//	postIt
    
    
    /**
     * 	Void Document.
     * 	Set Qtys to 0 - Sales: reverse all documents
     * 	@return true if success
     */
    public boolean voidIt() {
        log.info("voidIt - " + toString());
        setProcessed(true);
        setDocAction(DOCACTION_None);
        return true;
    }	//	voidIt
       
    
	/**
	 * 	Close Document.
	 * 	Cancel not delivered Qunatities
	 * 	@return true if success 
	 */
	public boolean closeIt()
	{
    	if (isProcessed())
    	{
    		log.info(toString());
    		setProcessed(true);
    		setDocAction(DOCACTION_None);
    		return true;
         	}     	
		return false;
	}	//	closeIt
	
	
    /**
     * 	Reverse Correction - same void
     * 	@return true if success
     */
    public boolean reverseCorrectIt() {
        log.info("reverseCorrectIt - " + toString());
        return voidIt();
    }	//	reverseCorrectionIt

    
    /**
     * 	Reverse Accrual - none
     * 	@return true if success
     */
    public boolean reverseAccrualIt() {
        log.info("reverseAccrualIt - " + toString());
        return false;
    }	//	reverseAccrualIt
    
    
    /**
     * 	Re-activate.
     * 	@return true if success
     */
    public boolean reActivateIt() {
        log.info("reActivateIt - " + toString());
        
        org.compiere.model.MDocType dt = org.compiere.model.MDocType.get(getCtx(), getC_DocType_ID());
        String DocSubTypeSO = dt.getDocSubTypeSO();
        
        //	Reverse Direct Documents
        if (   MDocType.DOCSUBTYPESO_OnCreditOrder.equals(DocSubTypeSO)		//	(W)illCall(I)nvoice
        	|| MDocType.DOCSUBTYPESO_WarehouseOrder.equals(DocSubTypeSO)	//	(W)illCall(P)ickup
        	|| MDocType.DOCSUBTYPESO_POSOrder.equals(DocSubTypeSO))			//	(W)alkIn(R)eceipt
        {
             return false;
        }
        else {
            log.fine("reActivateIt - Existing documents not modified - SubType=" + DocSubTypeSO);
        }
       
 		//	Delete 
		String sql = "DELETE FROM HR_Movement WHERE HR_Process_ID =" + this.getHR_Process_ID() + " AND IsRegistered = 'N'" ;
		int no = DB.executeUpdate(sql, get_TrxName());
		log.fine("HR_Process deleted #" + no);
        
        setDocAction(DOCACTION_Complete);
        setProcessed(false);
        return true;
    }	//	reActivateIt
    
	
    /**
     * 	Get Document Owner (Responsible)
     *	@return AD_User_ID
     */
    public int getDoc_User_ID() {
        return 0;
    }	//	getDoc_User_ID
	
	
    /**
    * 	Get Document Approval Amount
    *	@return amount
    */
    public java.math.BigDecimal getApprovalAmt() {
        return new BigDecimal(0);
    }	//	getApprovalAmt
    
    public int getC_Currency_ID() {
        return 0;
    }
    
    public String getProcessMsg() {
        return m_processMsg;
    }
    
    public String getSummary(){
        return "";
    }
    
    /**
     * 	Create PDF
     *	@return File or null
     */
    public File createPDF ()
    {
		try
		{
			File temp = File.createTempFile(get_TableName()+get_ID()+"_", ".pdf");
			return createPDF (temp);
		}
		catch (Exception e)
		{
			log.severe("Could not create PDF - " + e.getMessage());
		}
		return null;
    }	//	getPDF
    
    /**
	 * 	Create PDF file
	 *	@param file output file
	 *	@return file if success
	 */
	public File createPDF (File file)
	{
		ReportEngine re = ReportEngine.get (getCtx(), ReportEngine.ORDER, 0);
		if (re == null)
			return null;
		return re.getPDF(file);
	}	//	createPDF
        
    /**
	 * 	Get Document Info
	 *	@return document info (untranslated)
	 */
	public String getDocumentInfo()
	{
		org.compiere.model.MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		return dt.getName() + " " + getDocumentNo();
	}	//	getDocumentInfo
	

	/**
	 * 	Get Lines
	 *	@param requery requery
	 *	@return lines
	 */
	public MHRMovement[] getLines (boolean requery, int HR_Process_ID)
	{
		//if (m_lines != null && !requery)
		//	return m_lines;
		
		ArrayList<MHRMovement> list = new ArrayList<MHRMovement>();
		
		String sql = "SELECT * FROM HR_Movement m" +
		  " INNER JOIN HR_Concept_Acct ca ON (ca.HR_Concept_ID=m.HR_Concept_ID AND ca.IsActive = 'Y')"
		 +" INNER JOIN HR_Concept      c  ON (c.HR_Concept_ID=m.HR_Concept_ID AND c.IsActive = 'Y')"
		 +" INNER JOIN C_BPartner      bp ON (bp.C_BPartner_ID = m.C_BPartner_ID)"
		 +" INNER JOIN C_BP_Group      pg ON (pg.C_BP_Group_ID = bp.C_BP_Group_ID)"
		 +" WHERE m.HR_Process_ID=? AND (m.Qty <> 0 OR m.Amount <> 0) AND c.AccountSign != 'N' AND ca.IsBalancing != 'Y'"
		 +" ORDER BY pg.C_BP_Group_ID";
		 
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			pstmt.setInt (1, HR_Process_ID);
			ResultSet rs = pstmt.executeQuery ();
			
			while (rs.next ())
			{
				list.add (new MHRMovement (getCtx(), rs, get_TrxName()));
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		try
		{
			if (pstmt != null)
				pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			pstmt = null;
		}
		
		m_lines = new MHRMovement[list.size ()];
		list.toArray (m_lines);
		return m_lines;
	}
	
	/**
	 * 	Get Lines
	 *	@param requery requery
	 *	@return lines
	 */
	public BigDecimal getAmount (int HR_Process_ID)
	{
		String sql = "SELECT SUM(m.Amount) FROM HR_Movement m" +
		 " INNER JOIN HR_Concept_Acct ca ON (ca.HR_Concept_ID=m.HR_Concept_ID AND ca.IsActive = 'Y')"+
		 " WHERE m.HR_Process_ID=? AND (m.Qty <> 0 OR m.Amount <> 0)";
		return DB.getSQLValueBD(get_TrxName(), sql, HR_Process_ID);
	}	//	getTotalAcct
	
	
	public static double getConcept (String pconcept)
	{
		String sqlConcept = "SELECT HR_Concept_ID FROM HR_Concept WHERE TRIM(VALUE) = ?";
		int HR_Concept_ID = DB.getSQLValue("HR_Concept", sqlConcept, pconcept.trim());
		if (HR_Concept_ID < 0)
			return 0;
		MHRMovement m = m_movement.get(new Integer(HR_Concept_ID));
		if (m == null)
			return 0;
		String type = m.getColumnType();
		Double value = type.equals(MHRMovement.COLUMNTYPE_Amount) ? m.getAmount().doubleValue() : m.getQty().doubleValue();
		return value;
	}
	
	public static void setConcept (String pconcept,long value)
	{
		try
		{
			String sqlConcept = "SELECT HR_Concept_ID FROM HR_Concept WHERE TRIM(VALUE) = ?";
			int HR_Concept_ID = DB.getSQLValue("HR_Concept", sqlConcept, pconcept.trim());
			if (HR_Concept_ID < 0)
				return;
			MHRConcept c = new MHRConcept(Env.getCtx(),HR_Concept_ID,null); 
			MHRMovement m = new MHRMovement(Env.getCtx(),0,null);
			m.setColumnType(c.getColumnType());
			if (c.getColumnType().equals(MHRConcept.COLUMNTYPE_Amount))
				m.setAmount(BigDecimal.valueOf(value));
			else if (c.getColumnType().equals(MHRConcept.COLUMNTYPE_Quantity))
				m.setQty(BigDecimal.valueOf(value));
			else
				return;
			m.setHR_Process_ID(m_process);
			m.setHR_Concept_ID(HR_Concept_ID);
			m.setC_BPartner_ID(m_bpartner);
			m.setDescription("Added From Rule");
			m.setValidFrom(m_dateTo);
			m.setValidTo(m_dateTo);
			m.save();
			if (m == null || m.getHR_Concept_ID() == 0)
				s_log.warning("setConcept: Not Saved");
		} catch(Exception e)
		{
			s_log.warning(e.getMessage());
		}
	}
	
	public static double getConceptGroup (String pconcept)
	{
		String sqlConcept = "SELECT MAX(HR_Concept_Category_ID) FROM HR_Concept_Category WHERE TRIM(VALUE) = ?";
		int HR_Concept_Category_ID = DB.getSQLValue(null, sqlConcept, pconcept.trim());
		if (HR_Concept_Category_ID < 0)
			return 0;
		Double value = Env.ZERO.doubleValue();
		for(MHRPayrollConcept pc : linesConcept)
		{
			MHRConcept con = new MHRConcept(Env.getCtx(),pc.getHR_Concept_ID(),null);
			if(con.getHR_Concept_Category_ID() == HR_Concept_Category_ID)
			{
				if(m_movement.get(new Integer(pc.getHR_Concept_ID())).getColumnType().equals(MHRConcept.COLUMNTYPE_Amount))
					value += m_movement.get(new Integer(pc.getHR_Concept_ID())).getAmount().doubleValue();
				else if (m_movement.get(new Integer(pc.getHR_Concept_ID())).getColumnType().equals(MHRConcept.COLUMNTYPE_Quantity))
					value += m_movement.get(new Integer(pc.getHR_Concept_ID())).getQty().doubleValue();
			}
		}
		return value;
	}
	
	
	/**
	 * 	Get Concept [get concept to search key ]
	 * Parameter:		pList 		- Value List
	 * 						amount	- Amount to search
	 * 						column	- Number of column to return (1.......8)
	 * Return:			The amount corresponding to the designated column 'column'
	 */
	public static double getList (String pList, double amount, String column) // tax, getconceptgroup("ing"),"2")
	{
		double Value = 0;
		if (m_columnType.equals(MHRConcept.COLUMNTYPE_Amount))
		{
			column = column.toString().length() == 1 ? "Col_"+column : "Amount"+column;
			String sqlList = "SELECT (SELECT " +column+ " FROM HR_ListLine ll WHERE ll.HR_ListVersion_ID=lv.HR_ListVersion_ID AND "
				  + " ( " +amount+ " BETWEEN ll.MinValue AND ll.MaxValue) ) "
				  + " FROM HR_List l "
				  + " INNER JOIN HR_ListVersion lv ON (lv.HR_List_ID=l.HR_List_ID)"
				  + " WHERE l.Value = '" +pList+ "' AND l.AD_Client_ID = ? AND (" +m_From+ " BETWEEN  lv.ValidFrom AND lv.ValidTo ) ";
			Value = DB.getSQLValueBD(null,sqlList,Env.getAD_Client_ID(Env.getCtx())).doubleValue();
		}
		
	    if (Value < 0)
	    	throw new IllegalStateException("getList Out of Range");
		return Value;
	} // getConcept
	
	
	/**
	 * 	Get Attribute [get Attribute to search key concept ]
	 * Parameter	:		pConcept - Value to Concept
	 * Return:				Amount of concept, applying to employee
	 */ 
	public static double getAttribute (String pConcept)
	{
		BigDecimal Value = Env.ZERO;
		int HR_Concept_ID = DB.getSQLValue(null, "SELECT HR_Concept_ID FROM HR_Concept WHERE TRIM(VALUE) = ?", pConcept.trim());
		if (HR_Concept_ID < 0)
			return 0;
		MHRConcept concept = new MHRConcept(Env.getCtx(), HR_Concept_ID, null);
		String field = concept.getColumnType().equals(MHRConcept.COLUMNTYPE_Quantity) ? "SELECT MAX(att.QTY) " : "SELECT MAX(att.AMOUNT) ";
		String sqlQ = " FROM HR_Attribute att"
			+" INNER JOIN HR_Concept c ON (c.HR_Concept_ID=att.HR_Concept_ID)"
			+" WHERE c.Value = '" +pConcept+ "' AND att.AD_Client_ID = ? "
			+" AND " +m_From+ " >= att.ValidFrom "; //AND " +To+ " <= att.ValidFrom "; Put final date always in attributes
		if (!concept.getType().equals(MHRConcept.TYPE_Information))
			sqlQ += " AND att.C_BPartner_ID = "+m_bpartner;
		Value = DB.getSQLValueBD(null,field+sqlQ,Env.getAD_Client_ID(Env.getCtx()));	
		if(Value == null)
			return 0;		
		return Value.doubleValue();
	} // getAttribute
	
	

	public static Timestamp getAttributeDate (String pConcept)//(int HR_Process_ID,int HR_Employee_ID,String vConcept)
	{
		Timestamp valueDate = new Timestamp (System.currentTimeMillis());
		int HR_Concept_ID = DB.getSQLValue(null, "SELECT HR_Concept_ID FROM HR_Concept WHERE TRIM(VALUE) = ?", pConcept.trim());
		if (HR_Concept_ID < 0)
			return null;
		MHRConcept concept = new MHRConcept(Env.getCtx(),HR_Concept_ID,null);
			String valueString = "";
				String sqlA = "SELECT ServiceDate FROM HR_Attribute att"
					+" INNER JOIN HR_Concept c ON (c.HR_Concept_ID=att.HR_Concept_ID)"
					+" WHERE c.Value = '" +pConcept+ "' AND att.AD_Client_ID = ?";
				if (!concept.getType().equals(MHRConcept.TYPE_Information))
					sqlA=sqlA+" AND att.C_BPartner_ID = " + m_bpartner;
				valueString = DB.getSQLValueString(null,sqlA,Env.getAD_Client_ID(Env.getCtx()));
				valueDate = Timestamp.valueOf( valueString.substring(0, 10)+ " 00:00:00.0" );
		return valueDate;
	}
	
	/**
	 * 	Get Days, Date in Format Timestamp
	 */ 
	public static int getDays (Timestamp date1, Timestamp date2)//(int HR_Process_ID,int HR_Employee_ID,String vConcept)
	{		
		return org.compiere.util.TimeUtil.getDaysBetween(date1,date2)+1;
	}
	
	
	/**
	 * 	Get Days, Date in Format String
	 */ 
	public static int getDays (String date1, String date2)//(int HR_Process_ID,int HR_Employee_ID,String vConcept)
	{		
		Timestamp dat1 = Timestamp.valueOf(date1);
		Timestamp dat2 = Timestamp.valueOf(date2);
		return org.compiere.util.TimeUtil.getDaysBetween(dat1,dat2)+1;
	}
	
	/**
	 * 	Get Months, Date in Format Timestamp
	 */ 
	public static int getMonths(Timestamp start,Timestamp end)
	{
		boolean negative = false;
		if (end.before(start))
		{
			negative = true;
			Timestamp temp = start;
			start = end;
			end = temp;
		}
		
		GregorianCalendar cal = new GregorianCalendar();
		cal.setTime(start);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		GregorianCalendar calEnd = new GregorianCalendar();
		
		calEnd.setTime(end);
		calEnd.set(Calendar.HOUR_OF_DAY, 0);
		calEnd.set(Calendar.MINUTE, 0);
		calEnd.set(Calendar.SECOND, 0);
		calEnd.set(Calendar.MILLISECOND, 0);
		
		if (cal.get(Calendar.YEAR) == calEnd.get(Calendar.YEAR))
		{
			if (negative)
				return (calEnd.get(Calendar.MONTH) - cal.get(Calendar.MONTH)) * -1;
			return calEnd.get(Calendar.MONTH) - cal.get(Calendar.MONTH);
		}

		//	not very efficient, but correct
		int counter = 0;
		while (calEnd.after(cal))
		{
			cal.add (Calendar.MONTH, 1);
			counter++;
		}
		if (negative)
			return counter * -1;
		return counter;
	}
	
	
	/* Concept for a range from-to in periods
	 *  -- periods with values of 0 -1 1, etc. actual previous one period, next period
	 *  0 corresponds to actual period
	 *  Value of HR_Movement
	 *  pFrom and pTo the search is done by the period value, it helps to search from previous years
	 */
	public static double getConcept (String pConcept, int periodFrom,int periodTo)
	{
		BigDecimal Value = Env.ZERO;
		String sqlConcept = "SELECT HR_Concept_ID FROM HR_Concept WHERE TRIM(VALUE) = ?";
		int HR_Concept_ID = DB.getSQLValue(null, sqlConcept, pConcept.trim());
		if (HR_Concept_ID < 0)
			return 0;
		X_HR_Period p = new X_HR_Period(Env.getCtx(), m_period, null);
		MHRConcept concept = new MHRConcept(Env.getCtx(),HR_Concept_ID,null);
		String field = concept.getColumnType().equals(MHRConcept.COLUMNTYPE_Quantity) ? "SUM(QTY)" : "SUM(AMOUNT)";
		String sql = "SELECT " +field+ " FROM HR_Movement m"
				+" INNER JOIN hr_process p ON p.hr_process_id=m.hr_process_id"
				+" INNER JOIN hr_period  pr ON pr.hr_period_id=p.hr_period_id"
				+" WHERE m.C_BPartner_ID=" +m_bpartner + " AND p.HR_Payroll_ID=?"
				+" AND m.HR_Concept_ID = " +HR_Concept_ID+ " AND m.AD_Client_ID =" + Env.getAD_Client_ID(Env.getCtx());
		if (periodFrom < 0)
			sql += " AND pr.PeriodNo >= " +p.getPeriodNo() +periodFrom;
		if (periodTo > 0)
			sql += " AND pr.PeriodNo <= " +p.getPeriodNo() +periodTo;
		//
		int record = DB.getSQLValue(null,sql,m_payroll);
		if(record > 0)
			Value = DB.getSQLValueBD(null,sql,m_payroll);
		return Value.doubleValue();
	} // getConcept
	
	
	public static double getConcept (String pConcept, String pPayroll,int periodFrom,int periodTo)
	{
		BigDecimal Value = Env.ZERO;
		String sqlConcept = "SELECT HR_Concept_ID FROM HR_Concept WHERE TRIM(VALUE) = ?";
		int HR_Concept_ID = DB.getSQLValue(null, sqlConcept, pConcept.trim());
		if (HR_Concept_ID < 0)
			return 0;
		X_HR_Period p = new X_HR_Period(Env.getCtx(),m_period,null);
		MHRConcept concept = new MHRConcept(Env.getCtx(),HR_Concept_ID,null);
		String field = concept.getColumnType().equals(MHRConcept.COLUMNTYPE_Quantity) ? "SUM(QTY)" : "SUM(AMOUNT)";
		String sql = "SELECT " +field+ " FROM HR_Movement m"
				+" INNER JOIN hr_process p ON p.hr_process_id=m.hr_process_id"
				+" INNER JOIN hr_period  pr ON pr.hr_period_id=p.hr_period_id"
				+" WHERE m.C_BPartner_ID=" +m_bpartner + " AND p.HR_Payroll_ID=?"
				+" AND m.HR_Concept_ID = " +HR_Concept_ID+ " AND m.AD_Client_ID =" + Env.getAD_Client_ID(Env.getCtx());
			sql += " AND pr.PeriodNo >= " + (p.getPeriodNo() + periodFrom);
			sql += " AND pr.PeriodNo <= " + (p.getPeriodNo() + periodTo);
		//
		int record = DB.getSQLValue(null,sql,DB.getSQLValue(null,"SELECT HR_PAYROLL_ID FROM HR_PAYROLL WHERE VALUE=?", pPayroll));
		if (record > 0)
			Value = DB.getSQLValueBD(null,sql,DB.getSQLValue(null,"SELECT HR_PAYROLL_ID FROM HR_PAYROLL WHERE VALUE=?", pPayroll));
		return Value.doubleValue();
	} // getConcept
	
	public double getAttribute (Properties ctx, String vAttribute, Timestamp dateFrom, Timestamp m_dateTo)
	{
		return 0;
	}
	
	public double getAttribute (Properties ctx, String vAttribute, int periodFrom,int periodTo,
			String pFrom,String pTo)
	{
		return 0;
	}
	
		
	public static double getDays (int period)
	{
		return Env.getContextAsInt(Env.getCtx(), "_DaysPeriod") + 1;
	}
	
	public void movement ()
	{
		String sql = "SELECT HR_Movement_ID FROM HR_Movement WHERE HR_Process_ID = " + getHR_Process_ID()
							+ " AND C_BPartner_ID = " + m_bpartner;
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				MHRMovement mvm = new MHRMovement(Env.getCtx(), rs.getInt(1), get_TrxName());
				if(m_movement.containsKey(new Integer(mvm.getHR_Concept_ID())))
				{
					MHRMovement lastM = m_movement.get(new Integer(mvm.getHR_Concept_ID()));
					String columntype = lastM.getColumnType();
					if (columntype.equals(MHRConcept.COLUMNTYPE_Amount))
						mvm.setAmount(mvm.getAmount().add(lastM.getAmount()));
					else if (columntype.equals(MHRConcept.COLUMNTYPE_Quantity))
						mvm.setQty(mvm.getQty().add(lastM.getQty()));
				}
				
				m_movement.put(new Integer(mvm.getHR_Concept_ID()), mvm);
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		try
		{
			if (pstmt != null)
				pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			pstmt = null;
		}
		return;
	}
	/*
	 * Asad @ Sysnova
	 * 1 September,2009
	 */
	BigDecimal getBasicSalary(int C_BPartner_ID)
	{
		String sql = "SELECT a.HR_Attribute_ID FROM HR_Attribute a INNER JOIN HR_Concept c ON (a.HR_Concept_ID = c.HR_Concept_ID) " +
			"WHERE c.Type = '"+MHRConcept.TYPE_Basic+"' AND c.isEmployee='Y' AND a.C_Bpartner_ID = "+C_BPartner_ID;
		int HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql);
		if(HR_Attribute_ID < 1)
		{
			return Env.ZERO;
		}
		MHRAttribute a = new MHRAttribute(Env.getCtx(),HR_Attribute_ID,get_TrxName());
		return a.getAmount();
	}
	/**
	 * Within a period it returns the Number of working days. i.e-Excludes weekly holiday and predefined govt/other holiday
	 * that is defined in C_NonBusinessDay.
	 * @param HR_Period_ID
	 * @return NoOfWorkingDaysInThisPeriod
	 */
	public BigDecimal getWorkingDays(int HR_Period_ID)
	{
		String sql = "SELECT COUNT(* ) " +
		"FROM " +
		"(SELECT (SELECT StartDate FROM HR_Period WHERE HR_Period_ID = "+HR_Period_ID+") + s.t AS Date," +
		"EXTRACT(DOW FROM (SELECT StartDate FROM HR_Period WHERE HR_Period_ID = "+HR_Period_ID+") + s.t) AS DateOfWeek " +
		"FROM generate_series(0,(SELECT Enddate-startdate+0 FROM HR_Period WHERE HR_Period_ID = "+HR_Period_ID+")) AS s(t) " +
		") AS WDList " +
		"WHERE dateofweek <> 5 AND date NOT IN (SELECT Date1 FROM C_NonBusinessDay WHERE AD_Client_ID = "+getAD_Client_ID()+")";
		
		/**
		 * dateofweek <> 5 (0 = Sun, 6 = Sat)
		 * DateOfWeek = 5 = FRIDAY
		 */
		
		return new BigDecimal(DB.getSQLValue(get_TrxName(), sql));

	}
	
	public BigDecimal getPeriodDays(int HR_Period_ID)
	{
		String sql = "SELECT EndDate-StartDate+1 FROM HR_Period WHERE HR_Period_ID = "+HR_Period_ID;
		return new BigDecimal(DB.getSQLValue(get_TrxName(), sql));
	}
	/**
	 * Asad @ Sysnova
	 * 1 September,2009
	 * Code ended
	 */
	
	/**
	 * Absent deduction calculation
	 */
	public BigDecimal absentDeduction(MHREmployee e,BigDecimal Basic, BigDecimal DaysAbsent)
	{
		BigDecimal absentPenalty = Env.ZERO;
		try
		{
			String sql = "SELECT COALESCE(SUM(COALESCE(att.Amount,0)),0) " +
					" FROM HR_PayrollConcept pc  " +
					" JOIN HR_Attribute att ON (pc.HR_Concept_ID = att.HR_Concept_ID AND att.C_BPartner_ID = "+e.getC_BPartner_ID()+" AND pc.IsActive = 'Y') " +
					" JOIN HR_Concept c ON (c.HR_Concept_ID = att.HR_Concept_ID AND c.Accountsign IN ('D','C','N') AND c.isEmployee = 'Y' AND att.IsActive = 'Y') " +
					" WHERE pc.HR_Payroll_ID=? "+
					" AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID = "+getAD_Client_ID()+" AND isPaid ='Y') " +
					" AND c.Type IN ('"+MHRConcept.TYPE_Basic+"','"+MHRConcept.TYPE_Concept+"') " +
					" AND "+m_From + ">= att.ValidFrom AND (" + m_To + " <= att.ValidTo OR att.ValidTo IS NULL)";
			BigDecimal personal = DB.getSQLValueBD(get_TrxName(), sql, e.getHR_Payroll_ID());
			
			// Criteria two : fixed amount based on department,designation,payroll,organization (Concept - non employee specific)
			sql = "SELECT COALESCE(SUM(COALESCE(att.Amount,0)),0) " +
				  " FROM " +
				  " HR_PayrollConcept pc " +
				  " JOIN HR_Attribute att ON (pc.HR_Concept_ID = att.HR_Concept_ID AND att.C_BPartner_ID IS NULL AND pc.IsActive = 'Y') " +
				  " JOIN HR_Concept c ON (c.HR_Concept_ID = att.HR_Concept_ID AND c.Accountsign IN ('D','C','N') AND c.isEmployee = 'N' AND att.IsActive = 'Y') " +
				  " WHERE  " +
				  " c.Type = '"+MHRConcept.TYPE_Concept+"'" +
				  " AND pc.HR_Payroll_ID=? "+
				  " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID = "+getAD_Client_ID()+" AND isPaid ='Y') " +
				  " AND (att.HR_Payroll_ID = "+e.getHR_Payroll_ID()+" OR att.HR_Payroll_ID IS NULL) " +
				  " AND (att.HR_Department_ID = "+e.getHR_Department_ID()+" OR att.HR_Department_ID IS NULL) " + 
				  " AND (att.HR_Job_ID = "+e.getHR_Job_ID()+" OR att.HR_Job_ID IS NULL) " +
				  " AND "+m_From + ">= att.ValidFrom AND (" + m_To + " <= att.ValidTo OR att.ValidTo IS NULL)";
			BigDecimal amountConditional = DB.getSQLValueBD(get_TrxName(), sql, e.getHR_Payroll_ID());
			
			// Criteria 3 : percentage of basic applicable to this employee (Percentage of basic - non employee specific)
			sql = "SELECT COALESCE(SUM(COALESCE(att.Amount,0)),0) " +
				  " FROM HR_PayrollConcept pc " +
				  " JOIN  HR_Attribute att ON (pc.HR_Concept_ID = att.HR_Concept_ID AND att.C_BPartner_ID IS NULL AND pc.IsActive = 'Y') " +
				  " JOIN HR_Concept c ON (c.HR_Concept_ID = att.HR_Concept_ID AND c.Accountsign IN ('D','C','N') AND c.isEmployee = 'N' AND att.IsActive = 'Y') " +
				  " WHERE c.Type = '"+MHRConcept.TYPE_PercentageOfBasic+"' " +
				  " AND pc.HR_Payroll_ID=? " +
				  " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID = "+getAD_Client_ID()+" AND isPaid ='Y') " +
				  " AND (att.HR_Payroll_ID = "+e.getHR_Payroll_ID()+" OR att.HR_Payroll_ID IS NULL) " +
				  " AND (att.HR_Department_ID = "+e.getHR_Department_ID()+" OR att.HR_Department_ID IS NULL) " +
				  " AND (att.HR_Job_ID = "+e.getHR_Job_ID()+" OR att.HR_Job_ID IS NULL) " +
				  " AND "+m_From + ">= att.ValidFrom AND (" + m_To + " <= att.ValidTo OR att.ValidTo IS NULL)";

			BigDecimal percentageConditional = DB.getSQLValueBD(get_TrxName(), sql, e.getHR_Payroll_ID());
			percentageConditional = percentageConditional.multiply(Basic).divide(Env.ONEHUNDRED);
			
			// Criteria 4 : percentage of basic employee specific
			sql = "SELECT COALESCE(SUM(COALESCE(att.Amount,0)),0) " +
			      " FROM HR_PayrollConcept pc " +
			      " JOIN  HR_Attribute att ON (pc.HR_Concept_ID = att.HR_Concept_ID AND att.C_BPartner_ID = "+e.getC_BPartner_ID()+" AND pc.IsActive = 'Y') " +
			      " JOIN HR_Concept c ON (c.HR_Concept_ID = att.HR_Concept_ID AND c.Accountsign IN ('D','C','N') AND c.isEmployee = 'Y' AND att.IsActive = 'Y') " +
			      " WHERE c.Type = '"+MHRConcept.TYPE_PercentageOfBasic+"' " +
			      " AND pc.HR_Payroll_ID=? " +
			      " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID = "+getAD_Client_ID()+" AND isPaid ='Y') " +
			      " AND "+m_From + ">= att.ValidFrom AND (" + m_To + " <= att.ValidTo OR att.ValidTo IS NULL)";
			BigDecimal percentagePersonal = DB.getSQLValueBD(get_TrxName(), sql, e.getHR_Payroll_ID());
			percentagePersonal = percentagePersonal.multiply(Basic).divide(Env.ONEHUNDRED);
			
			absentPenalty = personal.add(amountConditional).add(percentageConditional).add(percentagePersonal);
			/*
			 * Absent penalty must be >= 0
			 */
			if(absentPenalty.signum() == -1)
				return Env.ZERO;
			absentPenalty = absentPenalty.multiply(DaysAbsent).divide(getPeriodDays(getHR_Period_ID()), RoundingMode.FLOOR);
		}
		catch(Exception ex)
		{
			log.warning(ex.getMessage());
		}

		return absentPenalty;
	}//absentDeduction
	
	
	/**
	   	 * Asad @  Sysnvoa
	   	 * 22 May 2010
	   	 * @param HR_Concept_ID
	   	 */
	   	
   	int resetConcept(int HR_Concept_ID,KFG_IncrementCalculation_Testing p)
   	{
   		//Filter is Organization, Payroll, Department, Job, Business partner
   		int no;
   		String sqlEmployee = "";
   		sqlEmployee = "SELECT e.C_BPartner_ID " +
				  	  " FROM HR_Employee e " +
				  	  " WHERE e.AD_Client_ID = "+getAD_Client_ID() +
				  	  " AND e.AD_Org_ID = "+p.getAD_Org_ID();
   		if(p.getHR_Payroll_ID() > 0)
   			sqlEmployee += " AND e.HR_Payroll_ID = "+p.getHR_Payroll_ID();
   		if(p.getHR_Department_ID() > 0)
   			sqlEmployee += " AND e.HR_Department_ID = "+p.getHR_Department_ID();
   		if(p.getHR_Job_ID() > 0)
   			sqlEmployee += " AND e.HR_Job_ID = "+p.getHR_Job_ID();
   		if(p.getC_BPartner_ID() > 0)
   			sqlEmployee += " AND e.C_Bpartner_ID = "+p.getC_BPartner_ID();
   		
   		String sql = "UPDATE HR_Attribute " +
   					 " SET Updated=now(),Amount = 0 " +
   					 " WHERE AD_Client_ID = "+getAD_Client_ID()+
   					 		" AND isActive = 'Y' " +
   					 		" AND HR_Concept_ID = "+HR_Concept_ID+
   					 		" AND C_BPartner_ID > 0 " +
   					 		" AND Amount <> 0 " +
   					 		" AND C_BPartner_ID IN ("+ sqlEmployee+")";
   		
   		no = DB.executeUpdate(sql, get_TrxName());
   		return no;
   	}// resetConcept
   	
   	private String checkvalidity(KFG_IncrementCalculation_Testing process)
   	{
	   	  /**
	         * Asad @ Sysnova
	         * 22 May 2010
	         */
	        /** First Check if all the settings under this process is OK.
	         *  The setting includes
	         *  1. Basic for all employee
	         *  2. Employee's without attendance record.
	         */
	        // 1. Basic for all employee
	        String sql = "SELECT COUNT(e.C_BPartner_ID) " +
	        			 " FROM " +
	        			 		" HR_Employee e " +
	        			 		" LEFT JOIN HR_Attribute att ON (e.C_BPartner_ID = att.C_BPartner_ID) " +
	        			 		" LEFT JOIN HR_Concept c ON (c.HR_Concept_ID = att.HR_Concept_ID) " + 
	        			 " WHERE  " +
	        			 		" (c.Type = '"+MHRConcept.TYPE_Basic+"' OR att.HR_Concept_ID IS NULL) " +
	        			 		" AND att.C_BPartner_ID IS NULL " +
	        			 		" AND e.AD_Client_ID = "+getAD_Client_ID()+ 
	        			 		" AND e.AD_Org_ID = "+process.getAD_Org_ID();
	        int employee_no_basic = DB.getSQLValue(get_TrxName(),sql);
	        
	        /**
	         * Payroll is user option. It should not be blocked in code level. Use the reports to check invalid payroll
	         */
	      sql = "SELECT COUNT(e.C_BPartner_ID) " +
	      		" FROM " +
	      			" HR_Employee e " +
	      		" WHERE " +
	      			" e.AD_Client_ID = "+getAD_Client_ID() + 
	      			" AND e.isActive = 'Y'" +
	      			" AND e.AD_Org_ID = "+process.getAD_Org_ID() +
	      			" AND e.HR_Employee_ID NOT IN" + 
		      			" (SELECT a.HR_Employee_ID " +
		      			" FROM " +
		      				" HR_Attendance a " +
		      			" WHERE " +
		      				" a.AD_Client_ID = "+getAD_Client_ID() +
		      				" AND a.AD_Org_ID = "+process.getAD_Org_ID() +
		      				" AND a.HR_Period_ID = "+process.getHR_Period_ID() +
		      				" AND a.isActive = 'Y')";
	     int no_attendance_record = DB.getSQLValue(get_TrxName(),sql);
	
	            
	     sql = "Process="+process.getName()+": ";
	     boolean block = false;
	     if(employee_no_basic > 0)
	     {
	 	    block = true;
		    sql += "Employee without basic = "+employee_no_basic;
	     }
	    
	     if(no_attendance_record > 0)
	     {
		    block = true;
		    sql += ". Employee without attendance record = "+no_attendance_record+". Please run the create period for this period and then try again.";
	     }
	     if(block)
	     {
		    return sql;
	     }
	     return "OK";
   	}
   //	added by shyamal on 10-08-2023
   	private void saveMovement(BigDecimal qty, BigDecimal amount,
			String textMsg,String description, Timestamp serviceDate, int C_BPartner_ID,
			int HR_Concept_ID, int HR_Concept_Category_ID, int HR_Process_ID,
			int HR_Department_ID, int HR_Job_ID, String ColumnType, int AD_Rule_ID,
			Timestamp from, Timestamp to, boolean isPrinted, boolean isRegistered,
			int C_Activity_ID, boolean isProcessed) {
		// TODO Auto-generated method stub
               	
    	if(isTest()){        	
        	
        	X_T_HR_Movement tmovement = new X_T_HR_Movement (Env.getCtx(), 0, get_TrxName());
    		tmovement.setQty(qty); 
    		tmovement.setAmount(amount);
    		tmovement.setTextMsg(textMsg);	
    		tmovement.setDescription(description); 
    		tmovement.setServiceDate(serviceDate);
    		tmovement.setC_BPartner_ID(C_BPartner_ID);
    		tmovement.setHR_Concept_ID(HR_Concept_ID);
    		tmovement.setHR_Concept_Category_ID(HR_Concept_Category_ID);
    		tmovement.setHR_Process_ID(HR_Process_ID);
    		tmovement.setHR_Department_ID(HR_Department_ID);
    		tmovement.setHR_Job_ID(HR_Job_ID);
    		tmovement.setColumnType(ColumnType);
    		tmovement.setAD_Rule_ID(AD_Rule_ID);
    		tmovement.setValidFrom(from);
    		tmovement.setValidTo(to);
    		tmovement.setIsPrinted(isPrinted);
    		tmovement.setIsRegistered(isRegistered);
    		tmovement.setC_Activity_ID(C_Activity_ID);
    		tmovement.setProcessed(true);    		
    		tmovement.save();
    		
    	}
    	else{
    		
    		MHRMovement movement = new MHRMovement (Env.getCtx(), 0, get_TrxName());
    		movement.setQty(qty); 
    		movement.setAmount(amount);
    		movement.setTextMsg(textMsg);	
    		movement.setDescription(description); 
    		movement.setServiceDate(serviceDate);
    		movement.setC_BPartner_ID(C_BPartner_ID);
    		movement.setHR_Concept_ID(HR_Concept_ID);
    		movement.setHR_Concept_Category_ID(HR_Concept_Category_ID);
    		movement.setHR_Process_ID(HR_Process_ID);
    		movement.setHR_Department_ID(HR_Department_ID);
    		movement.setHR_Job_ID(HR_Job_ID);
    		movement.setColumnType(ColumnType);
    		movement.setAD_Rule_ID(AD_Rule_ID);
    		movement.setValidFrom(from);
    		movement.setValidTo(to);
    		movement.setIsPrinted(isPrinted);
    		movement.setIsRegistered(isRegistered);
    		movement.setC_Activity_ID(C_Activity_ID);
    		movement.setProcessed(true);    
    		movement.save();
    	}
 	}

   	public boolean IsPFEligible(int HR_Employee_ID)
  	{
    	boolean IsPFEligible=false;
  		String sql = "SELECT hr_employee_id FROM hr_employee e \n"
  				+ "where e.isactive='Y' and (e.StartDate+365)::date <= '"+m_dateFrom+"' \n"
  				+ "and pf_enddate is null \n"
  				+ "and hr_employee_id="+HR_Employee_ID;
  		int empid = DB.getSQLValue(get_TrxName(), sql);
  		if(empid>0)
 		{
  			IsPFEligible=true;
 		}
 		return  IsPFEligible;
  	}
   	
   	public Timestamp PFEligibleDate(int HR_Employee_ID)
  	{
  		String sql = "SELECT (e.StartDate+365)::date FROM hr_employee e \n"
  				+ "where e.isactive='Y' and pf_enddate is null and hr_employee_id="+HR_Employee_ID;
  		Timestamp PFEligibleDate = DB.getSQLValueTS(get_TrxName(), sql);
 		return  PFEligibleDate;
  	}

}	//	KFG_IncrementCalculation_Testing