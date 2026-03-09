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

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level;

import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.MHRConcept;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.MHRMovement;
import org.eevolution.model.MHRYear;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.MHRAttendance;
import org.eevolution.model.X_HR_Employee;

/**
 *	Create Attendance for all employee under this client
 *	
 *  @author Nurul Asad @ Sysnova 
 */
public class HRCreateAttendance extends SvrProcess
{
	/**
	 * 	Prepare
	 */
	
	
	Trx trx = null;
	protected void prepare ()
	{
	}	//	prepare

	/**
	 * 	Process
	 *	@return info
	 *	@throws Exception
	 */
	protected String doIt ()
		throws Exception
	{
		
		int HR_Attendance_ID = getRecord_ID();
		MHRAttendance attendance = new MHRAttendance(getCtx(),getRecord_ID(),get_TrxName());
		
		/**
		 * First move the transferred employee attendance record according to employee organization
		 */
		String sql = "SELECT atd.HR_Attendance_ID,e.AD_Org_ID " +
					 " FROM HR_Attendance atd " +
					 	" JOIN HR_Employee e ON(atd.HR_Employee_ID = e.HR_Employee_ID) " +
					 " WHERE atd.AD_Client_ID = "+getAD_Client_ID()+
					 	" AND atd.HR_Period_ID = "+attendance.getHR_Period_ID()+
					 	" AND atd.AD_Org_ID <> e.AD_Org_ID";
		
		int updated = 0;
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int HR_Attendance_ID_NEW = rs.getInt("HR_Attendance_ID");
				int AD_Org_ID = rs.getInt("AD_Org_ID");
			
				if(HR_Attendance_ID_NEW > 0)
				{

					X_HR_Attendance atd = new X_HR_Attendance(getCtx(),HR_Attendance_ID_NEW,get_TrxName());
					atd.setAD_Org_ID(AD_Org_ID);
					if(atd.save())
						updated++;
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
		
		/**
		 * Update(Activate) the attendance records if the Employee is activated later
		 * ///processed='N' added by shyamal on 17-07-2019
		 */
		
		String sqlEmployee = "(SELECT e.HR_Employee_ID " +
		  " FROM HR_Employee e " +
		  " WHERE " +
		  " e.AD_Client_ID = "+getAD_Client_ID() +  
		  " AND e.isActive = 'Y' )";
		
		sql = "UPDATE HR_Attendance " +
			  " SET isActive = 'Y' " +
			  " WHERE HR_Period_ID = "+attendance.getHR_Period_ID() +
			  " AND isActive = 'N'" +
			  " AND processed = 'N'" +
			  " AND EXISTS(select 1 from HR_Employee ee where ee.HR_Employee_ID = HR_Attendance.HR_Employee_ID and ee.IsActive = 'Y')";
//			  " AND HR_Employee_ID IN ";
//		sql += sqlEmployee;
		int activated = DB.executeUpdate(sql, null);
		
		/**
		 * Update(Deactivate) the attendance records if the Employee is deactivated later 
		 * ///processed='N' added by shyamal on 17-07-2019
		 */
		
		sql = "UPDATE HR_Attendance " +
			  " SET isActive = 'N' " +
			  " WHERE " +
			  " AD_Client_ID = "+getAD_Client_ID() +
			  " AND HR_Period_ID = "+attendance.getHR_Period_ID()+
			  " AND processed = 'N'" +
			  " AND isActive = 'Y'" +
			  " AND NOT EXISTS(select 1 from HR_Employee ee where ee.HR_Employee_ID = HR_Attendance.HR_Employee_ID and ee.IsActive = 'Y')";
//			  " AND HR_Employee_ID NOT IN ";
//		sql += sqlEmployee;
		int deactivated = DB.executeUpdate(sql, get_TrxName());
		
		/**
		 * Create new attendance record if needed
		 */
		BigDecimal present = getPeriodDays(attendance.getHR_Period_ID());
				
		sql ="SELECT HR_Employee_ID " +
			 " FROM HR_Employee " +
			 " WHERE AD_Client_ID = " +attendance.getAD_Client_ID()+
			 " AND AD_Org_ID > 0 " +
			 " AND IsActive = 'Y' " +
			 " AND NOT EXISTS " +
				"(SELECT 1 " +
				" FROM HR_Attendance " +
				" WHERE HR_Period_ID = "+attendance.getHR_Period_ID()+
					" AND HR_Employee_ID = HR_Employee.HR_Employee_id " +
					" AND IsActive = 'Y') " +
			" Order By HR_Employee_ID";

			
		int created = 0;
		
		pstmt = null;
		try
		{
			Boolean IsSave = true;
			trx = Trx.get(Trx.createTrxName("CreateAttendance"), true); //priyanka,19 Jan
			System.out.println("HRCreateAttendance.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
			
			pstmt = DB.prepareStatement (sql, trx.getTrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int HR_Employee_ID = rs.getInt("HR_Employee_ID");
				
				X_HR_Employee e = new X_HR_Employee(getCtx(),HR_Employee_ID,trx.getTrxName());
				
				// Create a new row for this employee,this period
				MHRAttendance atd = new MHRAttendance(getCtx(),0,trx.getTrxName());
				
				atd.setAD_Org_ID(e.getAD_Org_ID());
				atd.setHR_Employee_ID(HR_Employee_ID);
				atd.setHR_Period_ID(attendance.getHR_Period_ID());
				//atd.setCasualLeave(getPeriodDays(atd.getHR_Period_ID()).subtract(atd.unAuthAbsent()));  //subtract(atd.unAuthAbsent()) added by shyamal
				atd.setCasualLeave(Env.ZERO);   //changed by priyanka
				atd.setValue(e.getValue());
				IsSave = atd.save();
				if(IsSave == false)
				{
					System.out.println(":========Transaction rollbacking start=============");
					trx.rollback();
				}
				created++;
					
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
			
			if(IsSave == true)
			{
				trx.commit();
			}
			
			
			return "@OK@ Create Attendance: Created = "+created+". Moved = "+updated+". Activated = "+activated+". Deactivated = "+deactivated;
		}
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		finally
		{
			if(trx != null)
		     {
	        	trx.close();
	     		trx = null;
		     }
			
		}
		return "@Error@ In Creating Attendance";
		
	}	//	doIt
	
	BigDecimal getPeriodDays(int HR_Period_ID)
	{
		String sql = "SELECT EndDate-StartDate+1 FROM HR_Period WHERE HR_Period_ID = "+HR_Period_ID;
		return new BigDecimal(DB.getSQLValue(get_TrxName(), sql));
	}
}	//	HRCreateAttendance