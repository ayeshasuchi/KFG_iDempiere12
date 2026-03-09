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
/*
 * Changes Made in the files(MHRAttendance,HRCreateAttendance,X_HR_Attendance) by shyamal 
 * Purpose: Instead of giving full salary give only working day's salary(If joining date is payroll processing month)
 */

package org.eevolution.model;

import java.math.BigDecimal;
//import java.sql.PreparedStatement;
import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.sql.Timestamp;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.GregorianCalendar;
//import java.util.Hashtable;
import java.util.Properties;
//import java.util.logging.Level;

//import org.adempiere.exceptions.AdempiereException;

//import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
//import org.compiere.util.Trx;
//import org.compiere.util.Util;


/**
 * HR Attendance Model
 *
 * @author Sysnova, Bangladesh
 * @author Nurul Asad
 */
public class MHRAttendance extends X_HR_Attendance{
	
	int joinToPeriodend=0;
	int perioddays=0;
	 BigDecimal maxPresentdays=Env.ZERO;
	 BigDecimal unAuthAbsent=Env.ZERO;
	
    /**************************************************************************
     *  Default Constructor
     *  @param ctx context
     *  @param  HR_Attendance_ID    To load, (0 create new order)
     */
    public MHRAttendance(Properties ctx, int HR_Attendance_ID, String trxName) {
        super(ctx, HR_Attendance_ID,trxName);
        
    }
    public MHRAttendance(Properties ctx, ResultSet rs, String trxName) {
        super(ctx, rs,trxName);
    }	//	MHRProcess
    
    
 
    /**
     * 	before Save
     */    
    protected boolean beforeSave(boolean newRecord)
    {
    	
    	String trxName = null;
    	trxName = get_TrxName();
    	//int id=this.getHR_Attendance_ID();
    	System.out.println("trxname " +trxName);
    	if(trxName.contains("CreateAttendance")) //priyanka,19 Jan
    	{
    		setUnauthorizedAbsent(unAuthAbsent()); //added by shyamal
    		return true;
    	}
    	String sql = "SELECT Value FROM HR_Employee WHERE HR_Employee_ID = ?";
    	String Value = DB.getSQLValueString(get_TrxName(), sql, getHR_Employee_ID());
    	if(Value != null)
    		setValue(Value);
    	
    // add by shyamal
    	if(getPresent().compareTo(presentDays())==1)
    	{

    		log.saveError("PayrollError", "Maximun Present Days is not more than the available days in this period (for this employee)." +
    				" Available day(s) in this period ="+presentDays());
    		return false;
    	}
    	///shyamal added on 02-02-2020: Work on Festival holiday hours cannot be more than 9 hours
    	if(getWorkonFH().compareTo(new BigDecimal(9))==1)
    	{
    		log.saveError("PayrollError", "Enter Single Digit Value.(Work on EID Holiday)");
    		return false;
    	}
    	///end    	

    	if(newRecord){
    	setUnauthorizedAbsent(unAuthAbsent());
    	}
    	else 
    	{
    	  if(getUnauthorizedAbsent().compareTo(unAuthAbsent=(new BigDecimal(perioddays).subtract(new BigDecimal(joinToPeriodend))))==-1)
    		{
    			log.saveError("PayrollError", "Minimun unAuthorizedAbsent (for this employee) is not less than ="+unAuthAbsent);
        		return false;
    		}
    	}
    	//add end shyamal
    	
    	// Block by shyamal
    /*	if(newRecord)
    	  return true; */
    	
    	BigDecimal sum = Env.ZERO;
    	sum = getPresent().add(getOtherLeave1()).add(getOtherLeave2()).add(getAnnualLeave())
    	.add(getCasualLeave()).add(getMaternityLeave())
    	.add(getFestivalHoliday()).add(getMedicalLeave()).add(getUnauthorizedAbsent())
    	.add(getWeeklyHoliday());
    	if( sum.signum() ==  -1)  //less than
    	{
    		log.saveError("PayrollError", "Negative Attendance is not allowed");
    		return false;
    	}
    	if( getPeriodDays(getHR_Period_ID()).compareTo(sum) !=  0)  //not equal 
    	{
    		log.saveError("PayrollError", "Attendance is not equal to available days in this period." +
    				" Available day(s) in this period ="+getPeriodDays(getHR_Period_ID()));
    		return false;
    	}
    	
    	//by ayesha @19Nov2023@ for totaldays
    	setDay(sum);
    	//end
    	//System.out.println("----------setDay----------"+sum);
    	
        return true;
    } 
    
    
    public BigDecimal getPeriodDays(int HR_Period_ID)
	{  String sql = "SELECT EndDate-StartDate+1 FROM HR_Period WHERE HR_Period_ID = "+HR_Period_ID;
		return new BigDecimal(DB.getSQLValue(get_TrxName(), sql));
    	
	}
 
    // Code added by  shyamal  
  public boolean getCountDays(int HR_Period_ID,int HR_Employee_ID)
	{
		String sql = "SELECT p.EndDate-e.StartDate+1 FROM HR_Period p,hr_employee e WHERE HR_Period_ID = "+HR_Period_ID+" and hr_employee_id="+HR_Employee_ID;         
		 joinToPeriodend = DB.getSQLValue(get_TrxName(), sql);
		String sql1 = "SELECT EndDate-StartDate+1 FROM HR_Period WHERE HR_Period_ID = "+HR_Period_ID;
		 perioddays = DB.getSQLValue(get_TrxName(), sql1);
		if(joinToPeriodend > perioddays)
			return true;
		else
			return false;
	}
    
  
  public BigDecimal unAuthAbsent(){
	  
	  if(getCountDays(getHR_Period_ID(),getHR_Employee_ID())==false)
	  {
		 unAuthAbsent=(new BigDecimal(perioddays).subtract(new BigDecimal(joinToPeriodend))).add(getUnauthorizedAbsent());
	  }
	  else
	  {
		  unAuthAbsent=getUnauthorizedAbsent ();
	  }
	 return unAuthAbsent;
  }
    
  public BigDecimal presentDays(){
	  if(getCountDays(getHR_Period_ID(),getHR_Employee_ID())==true)
	  {
		 maxPresentdays=new BigDecimal(perioddays);
	  }
	  else
	  {
		  maxPresentdays=new BigDecimal(joinToPeriodend);
	  }
	  return maxPresentdays;
  }
// code end
    
}	//	MHRAttendance
