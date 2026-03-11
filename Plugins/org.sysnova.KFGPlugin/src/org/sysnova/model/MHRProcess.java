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
package org.sysnova.model;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MPeriod;
import org.compiere.model.MRule;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.model.Scriptlet;
import org.compiere.print.ReportEngine;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Language;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.eevolution.model.X_HR_Period;
import org.eevolution.model.X_HR_Process;
import org.sysnova.process.KFG_IncrementCalculation_Testing;

/**
 * HR Process Model
 *
 * @author e-Evolution, Mexico
 * @author Cristina Ghita, SC ARHIPAC SERVICE SRL
 * 				<li>BF [ 2031197 ] Skips saving
 * posted column checking is commented by shyamal on:01-02-15 b'cos posted column is deleted from 360 to avoid for posting search
 * updated by shyamal on 13-02-2017: Multiple loan for an employee will work based concept,
 * Concept type will be loan.PayrollPeocessing will match the "Concept Value" = "History LoanType" to process the loan. 
 */
public class MHRProcess extends X_HR_Process implements DocAction {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public static int m_process   = 0;
	public static int m_bpartner  = 0;
	public static int m_concept   = 0;
	public static int m_period    = 0;
	public static int m_payroll   = 0;
	public static int m_attribute = 0;
	public boolean started = true;
	public boolean finished = false;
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
	
	/*
	 * by ayesha for HTA in Salary @24Jan2024@
	 */
	private HashMap HTA_allowance_EmployeeList = new HashMap();
	//end

	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MHREmployee.class);
	
    /**************************************************************************
     *  Default Constructor
     *  @param ctx context
     *  @param  HR_Process_ID    To load, (0 create new order)
     */
    public MHRProcess(Properties ctx, int HR_Process_ID, String trxName) {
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
     *  Load Constructor
     *  @param ctx context
     *  @param rs result set record
     */
    public MHRProcess(Properties ctx, ResultSet rs, String trxName) {
        super(ctx, rs,trxName);
    }	//	MHRProcess
    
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
        DB.executeUpdateEx(sql, new Object[]{processed, get_ID()}, get_TrxName());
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
		/* blocked by ayesha@29jan2024@ 
        //added by shyamal on: 10-08-2023
		if(getHR_Period().getPeriodNo()>12)
		{
			return success;
		}
		//end shyamal
		 */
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
		
		//Process successfully completed. Reset the default concepts
		if( this.getDocStatus().equals(X_HR_Process.DOCSTATUS_Completed) && this.isProcessed() ) 
		{
			int concept_count = 0;
	    	int concept_reset = 0;
	    	
	    	String sql = "SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+", 0) AND isActive = 'Y' AND isReceipt ='Y'";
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
		
		//Std Period open?
		//Disabled by Asad - we are using Adempiere343 where this check is not given. But if it is necessary we can add the code.
		//MPeriod.testPeriodOpen Is not tested
		//MPeriod.testPeriodOpen(getCtx(), period.getDateAcct(), getC_DocTypeTarget_ID());
		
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
        m_payroll = getHR_Payroll_ID(); //it is payroll process's payroll
        
		Env.setContext(Env.getCtx(), "_Process", getHR_Process_ID());
		Env.setContext(Env.getCtx(), "_Period", getHR_Period_ID());
		Env.setContext(Env.getCtx(), "_Payroll", getHR_Payroll_ID());
		Env.setContext(Env.getCtx(), "_Department", getHR_Department_ID());
		
		System.out.println("The prcess id : " +getHR_Process_ID());
		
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
	
		// RE-Process, delete movement except concept type Incidence
		///boolean posted = false;
		boolean processed = false;
		boolean processing = false;
		
		if(!isTest())
		{
			int delete = DB.executeUpdate("DELETE FROM HR_Movement m WHERE HR_Process_ID = " +getHR_Process_ID()+ " AND IsRegistered != 'Y' ", get_TrxName());
			log.info("info HR_Movement deleted = "+ delete + " records");
			
			/*
			 * by ayesha for HTA@28Jan2024@
			 */
			delete = DB.executeUpdate(" update t_hr_htahistory set ispaid ='N' ,paidamt = 0,docstatus='CO'"
					+ "	 where docstatus ='CL'   AND joiningdate is not null "
					+ " AND joiningdate::date BETWEEN '" + period.getStartDate() + "' AND '" + period.getEndDate() + "' " , get_TrxName());
			log.info("info t_hr_htahistory updated = "+ delete + " records");
			
			/*
			 * Masud@Sysnova  27-Jul-2011 
			 */
			///posted = this.isPosted();
			processed = this.isProcessed();
			processing = this.isProcessing();
			
			/* Now set processing = 'Y'  */
			this.setProcessing(true);
			this.save();		
			
		}	
		// Test-Process, delete from T_HR_Movement
		if(isTest())
		{
			/*
			 * Masud@Sysnova  27-Jul-2011 
			 */
			///posted = this.isPosted();
			processed = this.isProcessed();
			processing = this.isProcessing();			
			
			int delete = DB.executeUpdate("DELETE FROM T_HR_Movement WHERE HR_Process_ID = " +getHR_Process_ID()+ " AND IsRegistered != 'Y' ",get_TrxName());
			log.info("info T_HR_Movement deleted = "+ delete + " records");
		}
		
		linesConcept = MHRPayrollConcept.getPayrollConcepts(this);
		linesEmployee = MHREmployee.getEmployees(this);
		
		/*
		 * by ayesha for HTA in Salary @24Jan2024@
		 */
		HTA_allowance_EmployeeList.clear();
		HTA_allowance_EmployeeList = getHTA_allowance_EmployeeList(this);
		
		//end 
		
		//
		int count = 1;
		
	try{
	 ///  if(posted==false && processed==false && processing==false)  // check posted = N , processed = N and processing=N then run payroll
	if(processed==false && processing==false)
		{
		
		for(MBPartner bp: linesEmployee)	//=============================================================== Employee
		{
			/*
			 * Asad @ Sysnova
			 * Basic Salary: Global for all concepts.
			 * Stored for calculation on other percentage based concept
			 */
			BigDecimal BasicSalary = Env.ONE.negate(); //-1 indicates basic salary is not initialized.
			log.info("Employee " + count + "  ---------------------- " + bp.getName());
			count++;
			m_bpartner = bp.getC_BPartner_ID();
			MHREmployee employee = MHREmployee.getActiveEmployee(getCtx(), m_bpartner, get_TrxName());
			//Env.setContext(Env.getCtx(), "_DateBirth", employee.getDateBirth());
			Env.setContext(Env.getCtx(), "_DateStart", employee.getStartDate());
			Env.setContext(Env.getCtx(), "_DateEnd", employee.getEndDate() == null ? "2999-12-31 00:00:00 0.0" : employee.getEndDate().toString());
			Env.setContext(Env.getCtx(), "_Days", org.compiere.util.TimeUtil.getDaysBetween(period.getStartDate(),period.getEndDate())+1);
			Env.setContext(Env.getCtx(), "_C_BPartner_ID", bp.getC_BPartner_ID());
			
			m_movement.clear();
			movement();
			
			/*
			 *  Masud @ Sysnova
			 *  Dated: 16-Aug-2011
			 *  Basic Salary : Global for all concepts
			 *  Calculated for duration of a particular period.<StartDate> <EndDate>
			 */
			 BigDecimal PeriodBasicSalary = Env.ZERO; 
				if(BasicSalary.signum() != 1)
				{
					/** Basic Salary Not initialized. Try to get the basic salary */
					BasicSalary = getBasicSalary(bp.getC_BPartner_ID());
					if(BasicSalary.signum() != 1)
					{
						//log.saveError("PayrollError", "No Basic Salary Defined for Employee="+bp.getC_BPartner_ID());
						log.warning("No Basic Salary Defined for Employee="+bp.getC_BPartner_ID());
						continue;
					}
					
				}
				
				BigDecimal PerdayBasicSalary=Env.ZERO;
				if(BasicSalary.signum() == 1){
					
					int days =0;
					int month = period.getStartDate().getMonth()+1;    
					int y = period.getStartDate().getYear();
					int year = 1900+y;					
					int date = 0;
					
					System.out.println("Paryoll Month : " +month);
					System.out.println("Payroll Year : " +year);
					
					 GregorianCalendar cal = new GregorianCalendar(Language.getLoginLanguage().getLocale());
				     cal.set(year, month, date);
				     days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
				     BigDecimal TotalDays = new BigDecimal(days);
				     System.out.println("Total Days: " +days);
				     ///BigDecimal PerdayBasicSalary = BasicSalary.divide(TotalDays,4, BigDecimal.ROUND_HALF_DOWN);
				     PerdayBasicSalary = BasicSalary.divide(TotalDays,4, BigDecimal.ROUND_HALF_DOWN);
				     System.out.println("PerdayBasicSalary: " +PerdayBasicSalary);
				     int interval = getInterval(period.getEndDate(), period.getStartDate())+1;
				     
				     PeriodBasicSalary = PerdayBasicSalary.multiply(new BigDecimal(interval));  
				}
				
			
			
			for(MHRPayrollConcept pc : linesConcept) // ==================================================== Concept
			{	
				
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
				 		 + " AND EXISTS (SELECT * FROM HR_Concept conc WHERE conc.isActive = 'Y' AND conc.HR_Concept_ID = att.HR_Concept_ID )";
				if (concept.isEmployee())
				{
					attSql += " AND att.C_BPartner_ID = " + employee.getC_BPartner_ID();
					//attSql += " AND (att.HR_Employee_ID =" + employee.get_ID() + " OR att.HR_Employee_ID IS NULL)";
				}
				attSql += " ORDER BY att.ValidFrom DESC";
				
				/*
				 * Masud@Sysnova  
				 * Consider multiple attributes for a Concept
				 * Updated: 13-Sep-2011    09:33 AM 
				 */
				PreparedStatement pstmt1 = null;
				ResultSet rs1 = null;				
				try
				{
					
				pstmt1 = DB.prepareStatement(attSql.toString(), get_TrxName());
				rs1 = pstmt1.executeQuery();
				while (rs1.next())
				{				    				
				//m_attribute = DB.getSQLValue(get_TrxName(),attSql);  // Disabled by Masud@Sysnova   13-Sep-2011
				m_attribute = rs1.getInt(1);  
					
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
			            		/*
			            		 * 
								 * Asad @ Sysnova
								 * 14 December,2009 
								 * According to modified decision all employee are 
								 * 1. Management staff (Asst. Officer / Higher)
								 * 2. Non Management staff (Below Asst. Officer / Worker)
								 * 
								 * 25 January, 2010
								 * It should be changed to new grouping
								 */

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
			
				/*
				 * Asad addition ends.
				 */
			
				/*
				 * MHRConcept.TYPE_ExcludeEmployee_Amount;
				 * MHRConcept.TYPE_ExcludeEmployee_PercentageOfBasic
				 * for excluding employee
				 */
				/*
				if(concept.getType().equals(MHRConcept.TYPE_Concept) ||
						concept.getType().equals(MHRConcept.TYPE_ExcludeEmployee_Amount) ) // Not Rule Engine - Only put HashTable
				{
					
					
					if(att.getAmount().compareTo(Env.ZERO) == 1){
						saveMovement(att.getQty(),att.getAmount(),att.getTextMsg(),att.getDescription(),
						        att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);					
					}
					
				}*/
				
				if(concept.getType().equals(MHRConcept.TYPE_Concept) ||
						concept.getType().equals(MHRConcept.TYPE_ExcludeEmployee_Amount)) // Not Rule Engine - Only put HashTable
				{
					/**
					 * Work on weekend or festivalholiday(except eid) then get 1 day gross 
					 * work on EID Holiday then get 2 Days gross 
					 */
					
					///if(concept.getType().equals(MHRConcept.TYPE_WorkonHoliday) )
					///if((concept.getValue().equals("1013")) && (employee.getHR_Employee_Group().equals("NM")) && (employee.getAD_Client_ID()==1000000)) ///work on Holiday bonus
					if((concept.getValue().equals("1013")) && (employee.getAD_Client_ID()==1000000)) ///work on Holiday bonus
                    {
						String sql = "SELECT (coalesce(workonfh,0)) as hb FROM HR_Attendance WHERE HR_Employee_ID = "+employee.getHR_Employee_ID()+" AND HR_Period_ID = ?"
								+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
							
						BigDecimal workonHoliday = DB.getSQLValueBD(get_TrxName(), sql, getHR_Period_ID());
						
						BigDecimal workonHolidayBonus = (PerdayBasicSalary.multiply(workonHoliday)).multiply(new BigDecimal(2));
						
						
						if(workonHolidayBonus.compareTo(Env.ZERO) == 1){
						    saveMovement(Env.ZERO,workonHolidayBonus,att.getTextMsg(),att.getDescription()
						    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);
						}
					}
					/*
					 * by ayesha for HTA in Salary @24Jan2024@
					 */
					else if(concept.getValue().equals("2042")){ //Home Travel Allowance (HTA) 
							
						if (HTA_allowance_EmployeeList.containsKey(employee.get_ID())) {
							
							BigDecimal htaAmt = Env.ZERO;
							
							ArrayList <X_T_HR_HTAHistory > datalist = (ArrayList <X_T_HR_HTAHistory >) HTA_allowance_EmployeeList.get(employee.get_ID());
							
							for(X_T_HR_HTAHistory  HR_HTAHistory : datalist)
							{
								HR_HTAHistory.set_TrxName(get_TrxName());
								
								if(HR_HTAHistory.getAmount().compareTo(Env.ZERO) == 1) {
									//movement 
									htaAmt =htaAmt.add(HR_HTAHistory.getAmount());
									
									
									//update history 
									
									if(!isTest()) {
										HR_HTAHistory.setDocStatus("CL");
										HR_HTAHistory.setIsPaid(true);
										HR_HTAHistory.setPaidAmt(HR_HTAHistory.getAmount());
										
										if(!HR_HTAHistory.save()) {
											log.warning("HR_HTAHistory not saved.");
											continue;
										}
									}
								}								
							}
							
							saveMovement(Env.ZERO,htaAmt,att.getTextMsg(),att.getDescription()
							    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
									employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
									,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
									,true
									);
						}
					}
					//end
					
					/*
					 *  Masud@Sysnova 27-Jul-2011
					 */
					else
					{
						if(att.getAmount().compareTo(Env.ZERO) == 1){
							saveMovement(att.getQty(),att.getAmount(),att.getTextMsg(),att.getDescription(),
							        att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
									employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
									,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
									,true
									);					
						}
					}
				}
				
				/**
				 *	Asad @ Sysnova
				 * 28 October, 2009
				 * Basic Salary is a simple concept. But it is isolated from the normal concept type so that 
				 * it can be automatically put in the employee attribute when new employee is added.
				 */
				else if(concept.getType().equals(MHRConcept.TYPE_Basic))
				{
					if(BasicSalary.signum() == 1)
					{
						log.warning("Warning::Basic Salary already initialized. But updating again. Probably you have more than one basic concept");
					}			
					/*
					 *  Masud@Sysnova 27-Jul-2011
					 */
					if(PeriodBasicSalary.compareTo(Env.ZERO) == 1){
					    saveMovement(att.getQty(),PeriodBasicSalary,att.getTextMsg(),att.getDescription(),
					        att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
							employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
							,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
							,true
							);						
					}
				}// Basic
				
				/*
				 * Asad @ Sysnova 27-08-2009
				 * This amount is a percentage of the basic salary.
				 * If Basic is not defined earlier, it has no meaning. Must be employee specific.
				 */		
				else if(concept.getType().equals(MHRConcept.TYPE_PercentageOfBasic) || 
						concept.getType().equals(MHRConcept.TYPE_ExcludeEmployee_PercentageOfBasic) ) // PercentageOfBasic Salary /** && concept.isEmployee()*/
				{

					/*
					 * Masud @ Sysnova   16-Aug-2011
					 * In case of Eid-bonus/Those concepts which is both %ofBasic and isEmpoyee()
					 * Basic should calculated from Attribute instead of PeriodBasicSalary
					 */
					BigDecimal amount = Env.ZERO;
					 ////// shyamal on 01-02-2026: for PF deduction
					if(concept.getValue().equals("PF"))
					{
					    boolean isPFAllow=(boolean)employee.get_Value("isAllowPF");
						if(isPFAllow)
						{
							boolean IsPFEligible= IsPFEligible(employee.getHR_Employee_ID());
							if(IsPFEligible)
							{
								amount = BasicSalary.multiply(att.getAmount()).divide(Env.ONEHUNDRED);
								amount=amount.setScale(0, RoundingMode.HALF_UP);
							}
						}
					}
					///////end
					else if(!concept.isEmployee() && concept.isDefault()){
					  amount = PeriodBasicSalary.multiply(att.getAmount()).divide(Env.ONEHUNDRED);	
					}
					
					else{
					  amount = BasicSalary.multiply(att.getAmount()).divide(Env.ONEHUNDRED);	
					}
							
					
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
					
					/*
					 *  Masud@Sysnova 27-Jul-2011
					 */
					if(amount.compareTo(Env.ZERO) == 1){
					    saveMovement(Env.ZERO,amount,att.getTextMsg(),att.getDescription()
					    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
							employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
							,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
							,true
							);				    
					}
				
				} // PercentageOfBasic
			
				/**
				 * 
				 * From the evolution, we are not using the rule engine at all. So the following 
				 * code segment for rule engine can be removed.
				 */
				else if(concept.getType().equals(MHRConcept.TYPE_Mobile))
				{
					//now insert in movement
					BigDecimal excessBill = Env.ZERO;
					excessBill = att.getAmount().subtract(employee.getMobileLimit()); //if ActualBill-Limit > 0, then take it from salary
					
					/*
					 *  Masud@Sysnova 27-Jul-2011
					 */
					
					if(excessBill.signum() == 1)
					{
						if(excessBill.compareTo(Env.ZERO) == 1){
						    saveMovement(Env.ZERO,excessBill,att.getTextMsg(),att.getDescription()
						    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);		
						}
					} 
					
					
				}//mobile bill
				
				else if(concept.getType().equals(MHRConcept.TYPE_Loan)) // loan Processing
				{
					//conceptValue =concept.getValue() will match history loantype value to process the Different loan
					
					BigDecimal amount = Env.ZERO;
					
					String sql = "SELECT min(HR_History_ID) HR_History_ID FROM HR_History his WHERE his.Type = '"+MHRConcept.TYPE_Loan+"' " +
							" AND IsActive = 'Y' and servicedate<='"+m_dateTo+"' and loanstatus='IP' and loantype='"+concept.getValue().trim()+"' AND HR_Employee_ID = "+employee.getHR_Employee_ID(); //HR_Attribute_ID = "+att.getHR_Attribute_ID();  //and loanstatus='IP'
				
					int HR_History_ID = DB.getSQLValue(get_TrxName(), sql);				
					
					
					if(HR_History_ID <  1)
					{
						log.warning("No HR_History_ID found.");
						continue;
					}
					else
					{
						X_HR_History history = new X_HR_History(getCtx(),HR_History_ID,get_TrxName());
						
						if(history.getLoanStatus().equals(STATUS_Completed)) 
						   continue;
						else 
						{
							BigDecimal balance = history.getLoanAmount()
									.subtract((history.getInstallmentPaid())
											.add(history.getAdjustmentPaymentCount()));
							
								if(history.getInstallmentAmount().compareTo(balance) > 0)
									amount = balance;
								else
									amount = history.getInstallmentAmount();
								
								BigDecimal AdjustmentAmt=Env.ZERO;
								if(!isTest())
								{
									///history.setInstallmentPaid(history.getInstallmentPaid().add(history.getInstallmentAmount()));
									history.setInstallmentPaid(history.getInstallmentPaid().add(amount));
									
									if(history.getAdjustmentAmountPaid().compareTo(Env.ZERO)>0 && (history.getInstallmentAmount().add(history.getAdjustmentAmountPaid())).compareTo(balance) > 0){
										if(history.getInstallmentAmount().compareTo(balance) > 0)
											AdjustmentAmt=Env.ZERO;
										else
											AdjustmentAmt=balance.subtract(history.getInstallmentAmount());
									}
									else 
										AdjustmentAmt=history.getAdjustmentAmountPaid();
									history.setAdjustmentPaymentCount(history.getAdjustmentPaymentCount().add(AdjustmentAmt));
								
									history.setLastAdjustedAmt(AdjustmentAmt);  ///added new
									history.setAdjustmentAmountPaid(Env.ZERO);
									history.save();
								}
						}				

						if(amount.compareTo(Env.ZERO) == 1){
						    saveMovement(Env.ZERO,amount,att.getTextMsg(),att.getDescription()
						    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);		
						}
						
						 BigDecimal balance1 = history.getLoanAmount()
									.subtract((history.getInstallmentPaid())
											.add(history.getAdjustmentPaymentCount()) );
						 
						
						   if(balance1.intValue()>0 && att.getAmount().signum() > 0 && history.getInstallmentAmount().signum()==0){
							   history.setInstallmentAmount(att.getAmount());
							   history.save();
						   }
						 
						if(balance1.intValue()<=0){
							history.setLoanStatus(STATUS_Completed);
							history.setProcessed(true);
							history.save();		

							///att.setIsActive(false);
							att.setAmount(Env.ZERO);
							att.save();
						 }
					}
				}//Loan
				
				else if(concept.getType().equals(MHRConcept.TYPE_Absent) ) // Absent days Processing
				{
					/**
					 * We are not using Absent
					 * Use Unauthorized Absent and Leave Without Pay instead
					 */
				}	//Attendance
				
				else if(concept.getType().equals(MHRConcept.TYPE_UnauthorizedAbsent) )
				{
					/**OLD:: Get the absent days of this employee. If it is > 0, then deduct from salary. */
					
					/**Asad 04.02.2010
					 * According to latest decision, the attendance will be given for each type of data
					 * but only few types of attendance data will be used to deduce salary 
					 */
					
					String sql = "SELECT UnauthorizedAbsent FROM HR_Attendance WHERE HR_Employee_ID = "+employee.getHR_Employee_ID()+" AND HR_Period_ID = ?" //+getHR_Period_ID()
						+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
					
//					int absent = DB.getSQLValue(get_TrxName(), sql);
//					if(absent < 0 || (absent % 0.5 != 0) )	//presence must be multiple of 0.5
//					{
//						log.warning("Absence is Invalid for HR_Employee_ID ="+getHR_Employee_ID());
//						continue;
//					}
					
					/*
					 *  Masud @ Sysnova  
					 *  Dated: 24-Nov-2011  
					 */  
					BigDecimal DaysAbsent = DB.getSQLValueBD(get_TrxName(), sql, getHR_Period_ID());					
					if(DaysAbsent.compareTo(Env.ZERO) == -1)
					{ 
						log.warning("Absence is Invalid for HR_Employee_ID ="+getHR_Employee_ID());
						continue;
					}					
					else
					{
						//BigDecimal DaysAbsent = getWorkingDays(getHR_Period_ID()).subtract(new BigDecimal(present));
						//BigDecimal DaysAbsent = new BigDecimal(absent);
						
						/**
						 * If DaysAbsent <= 0, then there should not be any movement table entry.
						 */
						if(DaysAbsent.signum() != 1)
						{
							continue;
						}
						/** Put it in the movement as a credit amount */
						if(BasicSalary.signum() != 1)
						{
							BasicSalary = getBasicSalary(bp.getC_BPartner_ID());
						}
						if(BasicSalary.signum() !=1 )
						{
							log.warning("Basic salary not found for HR_Employee_ID ="+getHR_Employee_ID());
							continue;
						}
						/** Penalty is based on gross salary.*/
					
						//BigDecimal AbsentPenalty = absentDeduction(employee.getAD_Org_ID(),getHR_Period_ID(),employee.getHR_Payroll_ID(),employee.getC_BPartner_ID(),BasicSalary,DaysAbsent);
						///BigDecimal AbsentPenalty = absentDeduction(employee,BasicSalary,DaysAbsent);
//////	
						BigDecimal AbsentPenalty=Env.ZERO;
						BigDecimal AbsentPenaltyBasic=Env.ZERO;
						BigDecimal AbsentPenaltyGross=Env.ZERO;
					
						if(m_dateFrom.compareTo(employee.getStartDate())==-1)
						{
							BigDecimal grossDeductionDays=getGrossDeductionDays(getHR_Period_ID(),employee.getHR_Employee_ID());
							AbsentPenaltyGross = absentDeduction(employee,BasicSalary,grossDeductionDays);
							
							BigDecimal basicDeductionDays= DaysAbsent.subtract(grossDeductionDays);
							if(basicDeductionDays.compareTo(Env.ZERO)==1)
							{
								AbsentPenaltyBasic = absentDeductionBasedonBasic(employee,BasicSalary,basicDeductionDays);
							}
							AbsentPenalty=AbsentPenaltyGross.add(AbsentPenaltyBasic);
						}
						else
						{
							AbsentPenalty = absentDeductionBasedonBasic(employee,BasicSalary,DaysAbsent);
						}
						
						//Now put it in the movement
						/*
						 *  Masud@Sysnova 27-Jul-2011
						 */
						if(AbsentPenalty.compareTo(Env.ZERO) == 1){
						    saveMovement(Env.ZERO,AbsentPenalty,att.getTextMsg(),att.getDescription()
						    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);
						}
					}
				} //TYPE_UnauthorizedAbsent
				
				else if(concept.getType().equals(MHRConcept.TYPE_OtherLeaveUnpaid) )
				{
					/**OLD:: Get the absent days of this employee. If it is > 0, then deduct from salary. */
					
					/**Asad 04.02.2010
					 * According to latest decision, the attendance will be given for each type of data
					 * but only few types of attendance data will be used to deduce salary 
					 */
				
					///Unpaid Late Leave	 Added by shyamal on 21-06-14
					
					BigDecimal DaysAbsent=Env.ZERO;
					
					if(concept.getName().equals("Unpaid Late Leave"))
					{
						String sqlULL="SELECT coalesce(sum(leavetaken), 0) FROM HR_history WHERE HR_Employee_ID = "+employee.getHR_Employee_ID()+ "  AND servicedate between '"+m_dateFrom+"' and '"+m_dateTo+"' and processed='Y' "+
									  " and leavetype='ULL' and AD_Client_ID = " +getAD_Client_ID()+" AND IsActive = 'Y'" ;
						BigDecimal upll=DB.getSQLValueBD(get_TrxName(), sqlULL);
						if(upll.compareTo(Env.ZERO)==1) DaysAbsent = upll;
					}
					
					else
					{
					String sql = "SELECT OtherLeave2 FROM HR_Attendance WHERE HR_Employee_ID = "+employee.getHR_Employee_ID()+ " AND HR_Period_ID = ?"//+getHR_Period_ID()
						+" AND AD_Client_ID = " +getAD_Client_ID()+" AND AD_Org_ID IN (0," +getAD_Org_ID()+") AND IsActive = 'Y'";
					
					/*
					 *  Masud @ Sysnova
					 *  Dated: 24-Nov-2011 
					 */
					 DaysAbsent = DB.getSQLValueBD(get_TrxName(), sql, getHR_Period_ID());
					}
					
//					int absent = DB.getSQLValue(get_TrxName(), sql); 					
//					if(absent < 0 || (absent % 0.5 != 0) )	//presence must be multiple of 0.5
//					{
//						log.warning("Absence is Invalid for HR_Employee_ID ="+getHR_Employee_ID());
//						continue;
//					}
					if(DaysAbsent.compareTo(Env.ZERO) == -1 )
					{
						log.warning("Absence is Invalid for HR_Employee_ID ="+getHR_Employee_ID());
						continue;
					}
					else
					{
						//BigDecimal DaysAbsent = getWorkingDays(getHR_Period_ID()).subtract(new BigDecimal(present));
						//BigDecimal DaysAbsent = new BigDecimal(absent);
						
						/**
						 * If DaysAbsent <= 0, then there should not be any movement table entry.
						 */
						if(DaysAbsent.signum() != 1)
						{
							continue;
						}
						/** Put it in the movement as a credit amount */
						if(BasicSalary.signum() != 1)
						{
							BasicSalary = getBasicSalary(bp.getC_BPartner_ID());
						}
						if(BasicSalary.signum() !=1 )
						{
							log.warning("Basic salary not found for HR_Employee_ID ="+getHR_Employee_ID());
							continue;
						}
						/** Penalty is based on gross salary.*/
					
						//BigDecimal AbsentPenalty = absentDeduction(employee.getAD_Org_ID(),getHR_Period_ID(),employee.getHR_Payroll_ID(),employee.getC_BPartner_ID(),BasicSalary,DaysAbsent);
						BigDecimal AbsentPenalty = absentDeduction(employee,BasicSalary,DaysAbsent);
						
						//Now put it in the movement
						/*
						 *  Masud@Sysnova 27-Jul-2011
						 */
						if(AbsentPenalty.compareTo(Env.ZERO) == 1){
						    saveMovement(Env.ZERO,AbsentPenalty,att.getTextMsg(),att.getDescription()
						    	,att.getServiceDate(),m_bpartner,m_concept,concept.getHR_Concept_Category_ID(),getHR_Process_ID(),
								employee.getHR_Department_ID(),employee.getHR_Job_ID(),m_columnType,att.getAD_Rule_ID()
								,m_dateFrom,m_dateTo,att.isPrinted(),concept.isRegistered(),employee.getC_Activity_ID()
								,true
								);						
						}
					}
				} //TYPE_UnauthorizedAbsent
				
				 } // Attributes of WHILE END    
		 		} catch (Exception e){
					log.severe("main - " + e);
				}
				finally {
					DB.close(rs1, pstmt1);
					rs1 = null; pstmt1 = null;
				}// END of finally    
				
			} // concept

			
			for (MHRPayrollConcept pc: linesConcept) 
			{
				if(isTest())
				{
					break;
				}
				MHRMovement m = m_movement.get(pc.getHR_Concept_ID());
				if(m == null)
					continue;
				MHRConcept  c = MHRConcept.get(getCtx(), pc.getHR_Concept_ID());
				if( !c.isRegistered() &&
						(m.getQty().signum() >= 0
						|| m.getAmount().signum() >= 0
						|| !Util.isEmpty(m.getTextMsg()))
					)
				{	
					m.save();// saveEx
				}
				else
				{
					log.fine("Skip saving "+m);
				}
			}
						
		 } // employee
			
		 } // end of if where checking posted , processed and processing = N  condition
		} // try block
		
		catch(Exception e){
			System.out.println("Process not done because : "+e.getMessage());
		}	
		
		
		/** tag the attendance field as read only */
		if(isTest() == false)
		{
			int no = finalizaAttendanceRecord(this);
		}
		
		if(isTest()){		
		
			return DocAction.STATUS_Drafted;
		}
		
		///else if(posted==false && processed==false && processing==false)
		else if(processed==false && processing==false)
		{		
//			this.setProcessing(true);
//			this.save();
			return DocAction.STATUS_InProgress;
		}
		else 
		{
			return DocAction.STATUS_Drafted;
		}

    }	//	prepareIt
    
    
   /*
    * Masud@Sysnova 16-Aug-2011
    * returns: interval of two dates 
    */
    private int getInterval(Timestamp endDate, Timestamp startDate) {
		// TODO Auto-generated method stub
    	long d1 = startDate.getTime();
		long d2 = endDate.getTime();		
		int interval = (int)((d2-d1)/(1000*60*60*24));		
		return interval;
	}
    
    /*
     * Masud@Sysnova  27-Jul-2011 
     * common method added
     * 
     */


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
    		m_movement.put(m_concept, movement); /*  Adempiere will save it from the hash table */
    	}
    	

		
	}
	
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
		 
		/*String sql = "SELECT * "+ //m.HR_Concept_id,bp.c_bp_group_id,MAX(c.Name),SUM(m.Amount),MAX(c.AccountSign),MAX(CA.IsBalancing)" + // 1,2,3,4,5,6
	  	" FROM HR_Movement m" +
			" INNER JOIN HR_Concept_Acct ca ON (ca.HR_Concept_ID=m.HR_Concept_ID AND ca.IsActive = 'Y')" +
			" INNER JOIN HR_Concept      c  ON (c.HR_Concept_ID=m.HR_Concept_ID AND c.IsActive = 'Y')" +
			" INNER JOIN C_BPartner      bp ON (bp.C_BPartner_ID = m.C_BPartner_ID)" +
			" WHERE m.HR_Process_ID=? AND (m.Qty <> 0 OR m.Amount <> 0) AND c.AccountSign != 'N' AND ca.IsBalancing != 'Y'"+
			" GROUP BY m.hr_concept_id,bp.c_BP_group_ID ";*/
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
	}	//	getLines
	
	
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
	
	
	/**
	 * 	Get Attribute [get Attribute to search key concept ]
	 * 
	 */ 
	/*public static Timestamp getAttributeDate (String pConcept)//(int HR_Process_ID,int HR_Employee_ID,String vConcept)
	{
		Timestamp valueDate = new Timestamp (System.currentTimeMillis());
		//if(m_columnType.equals(MHRConcept.COLUMNTYPE_Date))
		//{
			String valueString = "";
			//if(m_columnType.equals(MHRConcept.COLUMNTYPE_Date)){
				String sqlA = "SELECT ServiceDate FROM HR_Attributes att"
					+" INNER JOIN HR_Concept c ON (c.HR_Concept_ID=att.HR_Concept_ID)"
					+" WHERE c.Value = '" +pConcept+ "' AND att.AD_Client_ID = "+Env.getAD_Client_ID(Env.getCtx())
					+" AND att.C_BPartner_ID = ?";
					//+" AND " +From+ ">= att.ValidFrom AND " +To+ " >= att.ValidFrom "; // I dropped it, but it must be added (?)				
				valueString = DB.getSQLValueString(null,sqlA,m_bpartner);
				valueDate = Timestamp.valueOf( valueString.substring(0, 10)+ " 00:00:00.0" );
		//}
		return valueDate;
	}
	*/

	public static Timestamp getAttributeDate (String pConcept)//(int HR_Process_ID,int HR_Employee_ID,String vConcept)
	{
		Timestamp valueDate = new Timestamp (System.currentTimeMillis());
		int HR_Concept_ID = DB.getSQLValue(null, "SELECT HR_Concept_ID FROM HR_Concept WHERE TRIM(VALUE) = ?", pConcept.trim());
		if (HR_Concept_ID < 0)
			return null;
		MHRConcept concept = new MHRConcept(Env.getCtx(),HR_Concept_ID,null);
		//if(m_columnType.equals(MHRConcept.COLUMNTYPE_Date))
		//{
			String valueString = "";
			//if(m_columnType.equals(MHRConcept.COLUMNTYPE_Date)){
				String sqlA = "SELECT ServiceDate FROM HR_Attribute att"
					+" INNER JOIN HR_Concept c ON (c.HR_Concept_ID=att.HR_Concept_ID)"
					+" WHERE c.Value = '" +pConcept+ "' AND att.AD_Client_ID = ?";
				if (!concept.getType().equals(MHRConcept.TYPE_Information))
					sqlA=sqlA+" AND att.C_BPartner_ID = " + m_bpartner;
					//+" AND " +From+ ">= att.ValidFrom AND " +To+ " >= att.ValidFrom "; // I dropped it, but it must be added (?)		
				valueString = DB.getSQLValueString(null,sqlA,Env.getAD_Client_ID(Env.getCtx()));
				valueDate = Timestamp.valueOf( valueString.substring(0, 10)+ " 00:00:00.0" );
		//}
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
	
	/* Concept by range from-to in periods from a different payroll
	 *  -- periods with values 0 -1 1, etc. actual previous one period, next period
	 *  0 corresponds to actual period
	 *  Value of HR_Movement
	 *  pFrom and pTo the search is done by the period value, it helps to search from previous years
	 *  pPayroll is the value of the payroll.
	 */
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
	
	/* Attribute that had from some date to another to date,
	 *   if it finds just one period it's seen for the attribute of such period 
	 *   if there are two or more attributes 
	   based on the days */
	public double getAttribute (Properties ctx, String vAttribute, Timestamp dateFrom, Timestamp m_dateTo)
	{
		// TODO ???
		return 0;
	}
	
	/* Attribute that had from some period to another to period,
	 *  -- periods with values 0 -1 1, etc. actual previous one period, next period
	 *  0 corresponds to actual period
	 *  Value of HR_Attribute
	 *   if it finds just one period it's seen for the attribute of such period 
	 *   if there are two or more attributes 
     *  pFrom and pTo the search is done by the period value, it helps to search from previous years
	   based on the days	   */
	public double getAttribute (Properties ctx, String vAttribute, int periodFrom,int periodTo,
			String pFrom,String pTo)
	{
		// TODO ???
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
//		String sql = "SELECT a.HR_Attribute_ID FROM HR_Attribute a INNER JOIN HR_Concept c ON (a.HR_Concept_ID = c.HR_Concept_ID) " +
//				"WHERE c.Type = 'B' AND c.isEmployee='Y' AND a.C_Bpartner_ID = "+C_BPartner_ID;
		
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
		//get individual allowance
		// Criteria 1: All individual (Basic or Concept employee specific)
		BigDecimal absentPenalty = Env.ZERO;
		try
		{
			String sql = "SELECT COALESCE(SUM(COALESCE(att.Amount,0)),0) " +
					" FROM HR_PayrollConcept pc  " +
					" JOIN HR_Attribute att ON (pc.HR_Concept_ID = att.HR_Concept_ID AND att.C_BPartner_ID = "+e.getC_BPartner_ID()+" AND pc.IsActive = 'Y') " +
					" JOIN HR_Concept c ON (c.HR_Concept_ID = att.HR_Concept_ID AND c.Accountsign IN ('D','C','N') AND c.isEmployee = 'Y' AND att.IsActive = 'Y') " +
					" WHERE pc.HR_Payroll_ID=? "+
					" AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+",0) AND (IsReceipt = 'Y' or isPaid ='Y')) " +
					" AND c.accountsign = 'D' "+ //added by shyamal on 31-05-16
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
				  " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+",0) AND (IsReceipt = 'Y' or isPaid ='Y')) " +
				  " AND c.accountsign = 'D' "+ //added by shyamal on 31-05-16
				  " AND (att.AD_Org_ID = "+e.getAD_Org_ID()+" OR att.AD_Org_ID=0) "+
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
				  " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+",0) AND (IsReceipt = 'Y' or isPaid ='Y')) " +
				  " AND c.accountsign = 'D' "+ //added by shyamal on 31-05-16
				  " AND (att.AD_Org_ID = "+e.getAD_Org_ID()+" OR att.AD_Org_ID=0) "+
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
			      " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+",0) AND (IsReceipt = 'Y' or isPaid ='Y')) " +
			      " AND c.accountsign = 'D' "+ //added by shyamal on 31-05-16
			      " AND "+m_From + ">= att.ValidFrom AND (" + m_To + " <= att.ValidTo OR att.ValidTo IS NULL)";
			BigDecimal percentagePersonal = DB.getSQLValueBD(get_TrxName(), sql, e.getHR_Payroll_ID());
			percentagePersonal = percentagePersonal.multiply(Basic).divide(Env.ONEHUNDRED);
			
			absentPenalty = personal.add(amountConditional).add(percentageConditional).add(percentagePersonal);
			/*
			 * Absent penalty must be >= 0
			 */
			if(absentPenalty.signum() == -1)
				return Env.ZERO;
			//absentPenalty = absentPenalty.multiply(DaysAbsent).divide(getPeriodDays(getHR_Period_ID()), RoundingMode.FLOOR);
			absentPenalty = absentPenalty.multiply(DaysAbsent).divide(getMonthDays(), RoundingMode.FLOOR);
		}
		catch(Exception ex)
		{
			log.warning(ex.getMessage());
		}

		return absentPenalty;
	}//absentDeduction
	

	public BigDecimal absentDeductionBasedonBasic(MHREmployee e,BigDecimal Basic, BigDecimal DaysAbsent)
	{
		//get individual allowance
		// Criteria 1: All individual (Basic or Concept employee specific)
		BigDecimal absentPenalty = Env.ZERO;
		try
		{
			String sql = "SELECT COALESCE(SUM(COALESCE(att.Amount,0)),0) " +
					" FROM HR_PayrollConcept pc  " +
					" JOIN HR_Attribute att ON (pc.HR_Concept_ID = att.HR_Concept_ID AND att.C_BPartner_ID = "+e.getC_BPartner_ID()+" AND pc.IsActive = 'Y') " +
					" JOIN HR_Concept c ON (c.HR_Concept_ID = att.HR_Concept_ID AND c.Accountsign IN ('D','C','N') AND c.isEmployee = 'Y' AND att.IsActive = 'Y') " +
					" WHERE pc.HR_Payroll_ID=? "+
					" AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+",0) AND (IsReceipt = 'Y' or isPaid ='Y')) " +
					" AND c.accountsign = 'D' "+ //added by shyamal on 31-05-16
					" AND c.Type IN ('"+MHRConcept.TYPE_Concept+"') " +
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
				  " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+",0) AND (IsReceipt = 'Y' or isPaid ='Y')) " +
				  " AND c.accountsign = 'D' "+ //added by shyamal on 31-05-16
				  " AND (att.AD_Org_ID = "+e.getAD_Org_ID()+" OR att.AD_Org_ID=0) "+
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
				  " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+",0) AND (IsReceipt = 'Y' or isPaid ='Y')) " +
				  " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+",0) AND value in('5001','5002','5003')) " +
				  " AND c.accountsign = 'D' "+ //added by shyamal on 31-05-16
				  " AND (att.AD_Org_ID = "+e.getAD_Org_ID()+" OR att.AD_Org_ID=0) "+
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
			      " AND pc.HR_Concept_ID NOT IN (SELECT HR_Concept_ID FROM HR_Concept WHERE AD_Client_ID in("+getAD_Client_ID()+",0) AND (IsReceipt = 'Y' or isPaid ='Y')) " +
			      " AND c.accountsign = 'D' "+ //added by shyamal on 31-05-16
			      " AND "+m_From + ">= att.ValidFrom AND (" + m_To + " <= att.ValidTo OR att.ValidTo IS NULL)";
			BigDecimal percentagePersonal = DB.getSQLValueBD(get_TrxName(), sql, e.getHR_Payroll_ID());
			percentagePersonal = percentagePersonal.multiply(Basic).divide(Env.ONEHUNDRED);
			
			absentPenalty = personal.add(amountConditional).add(percentageConditional).add(percentagePersonal);
			absentPenalty = absentPenalty.multiply(DaysAbsent).divide(getMonthDays(), RoundingMode.HALF_UP);

			BigDecimal basicPenalty=Basic.multiply(DaysAbsent).divide(new BigDecimal(30), RoundingMode.HALF_UP);

			absentPenalty=absentPenalty.add(basicPenalty);

			/*
			 * Absent penalty must be >= 0
			 */
			if(absentPenalty.signum() == -1)
				return Env.ZERO;

		}
		catch(Exception ex)
		{
			log.warning(ex.getMessage());
		}

		return absentPenalty;
	}//UnAuthorisedAbsentDeduction

	
	private BigDecimal getMonthDays() 
	{
		X_HR_Period period = new X_HR_Period(Env.getCtx(),getHR_Period_ID(),get_TrxName());	 	
		
		int days =0;
		int month = period.getStartDate().getMonth()+1;    
		int y = period.getStartDate().getYear();
		int year = 1900+y;					
		int date = 0;
		
		System.out.println("Paryoll Month : " +month);
		System.out.println("Payroll Year : " +year);
		
		 GregorianCalendar cal = new GregorianCalendar(Language.getLoginLanguage().getLocale());
	     cal.set(year, month, date);
	     days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
	     BigDecimal TotalDays = new BigDecimal(days);
	     System.out.println("Total Days: " +days);
	     period = null;
		
		return TotalDays;
	}

	/**
	   	 * Asad @  Sysnvoa
	   	 * 22 May 2010
	   	 * @param HR_Concept_ID
	   	 */
	   	
   	int resetConcept(int HR_Concept_ID,MHRProcess p)
   	{
   		//Filter is Organization, Payroll, Department, Job, Business partner
   		int no;
   		String sqlEmployee = "";
   		sqlEmployee = "SELECT e.C_BPartner_ID " +
				  	  " FROM HR_Employee e " +
				  	  " WHERE " +//e.AD_Client_ID = "+getAD_Client_ID() +
				  	  " e.AD_Org_ID = "+p.getAD_Org_ID();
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
   					 " WHERE "+ //AD_Client_ID = "+getAD_Client_ID()+
   					 		" isActive = 'Y' " +
   					 		" AND HR_Concept_ID = "+HR_Concept_ID+
   					 		" AND C_BPartner_ID > 0 " +
   					 		" AND Amount <> 0 " +
   					 		" AND C_BPartner_ID IN ("+ sqlEmployee+")";
   		
   		no = DB.executeUpdate(sql, get_TrxName());
   		return no;
   	}// resetConcept
   	
   	private String checkvalidity(MHRProcess process)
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
	        			 		" AND att.C_BPartner_ID IS NULL and e.isactive='Y' " +
	        			 		" AND e.AD_Client_ID = "+getAD_Client_ID()+ 
	        			 		" AND e.AD_Org_ID = "+process.getAD_Org_ID();
	        int employee_no_basic = DB.getSQLValue(get_TrxName(),sql);
	        
	        /**
	         * Payroll is user option. It should not be blocked in code level. Use the reports to check invalid payroll
	         */
//	       //2. Employee's Payroll (Should be equal to that payroll which organization is equal to employee's organization)
//	       sql = "SELECT COUNT(e.C_BPartner_ID) " +
//	       		" FROM " +
//	       		" HR_Employee e " +
//	       		" LEFT JOIN HR_Payroll pr ON (e.HR_Payroll_ID = pr.HR_Payroll_ID) " +
//	       		" WHERE  " +
//	       		" e.AD_Client_ID = "+getAD_Client_ID()+ 
//	       		" AND e.AD_Org_ID = "+process.getAD_Org_ID()+ 
//	       		" AND ((e.AD_Org_ID <> pr.AD_Org_ID) OR e.HR_Payroll_ID IS NULL)";
//	       int wrong_or_no_payroll = DB.getSQLValue(get_TrxName(),sql);
	       
	       //2. No/inactive record for employee in the attendance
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
	    
	     //if(no_attendance_record > 0)
	     if(no_attendance_record > 0 & !(get_ValueAsBoolean("IsExclude") ) ) // if(no_attendance_record > 0 ) changes by ayesha@28Dec2025@ for annual leave 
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
   	
   	
   	int finalizaAttendanceRecord(MHRProcess process)
   	{
   		int no = 0;
   		String sql = "UPDATE HR_Attendance" +
   					 " SET Processed = 'Y'" +
   					 " WHERE AD_Client_ID = "+getAD_Client_ID() + 
   					 " AND HR_Period_ID = "+process.getHR_Period_ID() +
   					 " AND AD_Org_ID = "+process.getAD_Org_ID();
   		
   		no = DB.executeUpdate(sql, get_TrxName() );
   		return no;
   	}
   	
   	  // Code added by  shyamal  on 2018-08-05
	int joinToPeriodend1=0;
   	BigDecimal joinToPeriodend=Env.ZERO;
   	BigDecimal deductionDays=Env.ZERO;
 
    public BigDecimal getGrossDeductionDays(int HR_Period_ID,int HR_Employee_ID)
  	{
  		String sql = "SELECT (e.StartDate::date-p.StartDate::date+1)-1 as days FROM HR_Period p,hr_employee e WHERE HR_Period_ID = "+HR_Period_ID+" and hr_employee_id="+HR_Employee_ID;         
  		 joinToPeriodend = DB.getSQLValueBD(get_TrxName(), sql);
  		if(joinToPeriodend!=null && joinToPeriodend.compareTo(Env.ZERO)==1)
 		{
 			deductionDays=joinToPeriodend;
 		}
 		return  deductionDays;
  	}
       
    
    /*
	 * by ayesha for HTA in Salary @24Jan2024@
	 */
	private HashMap getHTA_allowance_EmployeeList(MHRProcess p) {

		HashMap dataList_emp = new HashMap();
		X_HR_Period period = new X_HR_Period(Env.getCtx(), p.getHR_Period_ID(), get_TrxName());

		int emp_ID = 0;
		int t_hr_htahistory_ID = 0;

		String sql = " SELECT DISTINCT " 
				+ "    thh.hr_employee_id, thh.t_hr_htahistory_id " 
				+ " FROM "
				+ "    t_hr_htahistory thh " 
				+ "    JOIN hr_employee he ON (he.hr_employee_id = thh.hr_employee_id) "
				+ " WHERE " 
					+ "    he.isactive = 'Y' AND thh.isactive = 'Y'  AND thh.joiningdate is not null " 
					+ "    AND thh.joiningdate::date BETWEEN '" + period.getStartDate() + "' AND '" + period.getEndDate() + "' "
					+ "    AND thh.docstatus = 'CO' AND thh.processed = 'Y' "
					+ "    AND thh.ispaid = 'N' AND thh.paidamt <= 0 ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {

				emp_ID = rs.getInt(1);
				t_hr_htahistory_ID = rs.getInt(2);
				X_T_HR_HTAHistory HR_HTAHistory  = new X_T_HR_HTAHistory(Env.getCtx(), t_hr_htahistory_ID, get_TrxName());
				
				if (dataList_emp.containsKey(emp_ID)) {
					ArrayList <X_T_HR_HTAHistory > datalist = (ArrayList<X_T_HR_HTAHistory >) dataList_emp.get(emp_ID);
					datalist.add(HR_HTAHistory);
					dataList_emp.put(emp_ID, datalist);

				} else {
					ArrayList <X_T_HR_HTAHistory > datalist = new ArrayList<X_T_HR_HTAHistory >();
					datalist.add(HR_HTAHistory);
					dataList_emp.put(emp_ID, datalist);
				}
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return dataList_emp;
	}
   //end
	
    //shyamal on 01-02-2026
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
    //end
	
	  public static final String COLUMNNAME_IsTest = "IsTest";
	/**
	 *September 15,2009
	 *Asad @ Sysnova 
	 */
	/** Set Test.
	@param IsTest 
	Execute in Test Mode
  */
	public void setIsTest (boolean IsTest)
	{
		set_Value (COLUMNNAME_IsTest, Boolean.valueOf(IsTest));
	}

	/** Get Test.
		@return Execute in Test Mode
	 */
	public boolean isTest () 
	{
		Object oo = get_Value(COLUMNNAME_IsTest);
		if (oo != null) 
		{
			if (oo instanceof Boolean) 
				return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
    
}	//	MHRProcess
