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

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.eevolution.model.MHRConcept;
import org.eevolution.model.MHRMovement;
import org.eevolution.model.MHRYear;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.MHRAttendance;
import org.eevolution.model.X_HR_Concept;
import org.eevolution.model.X_HR_Employee;

/**
 *	Create Periods of Payroll
 *	
 *  @author Oscar Gómez Islas
 *  @version $Id: HRCreatePeriods.java,v 1.0 2005/10/05 04:58:38 ogomezi Exp $
 */
public class HRCreateStandardConcept extends SvrProcess
{
	/**
	 * 	Prepare
	 */
	// Define the basic concept type
	
	//common for all employee
	private String Concept_Type_Basic = "Basic";
	private String Concept_Type_HouseRent = "House Rent";
	private String Concept_Type_Medical = "Medical";
	private String Concept_Type_Conveyance = "Conveyance";
	
	private String Concept_Type_Others = "Others"; 	/* Only for management */
	
	private String Concept_Type_Education = "Education"; /* Only for non management */
	
	private String Employee_Group = null;
	private String Employee_Group_NMS = "NonManagement";
	private String Employee_Group_MS = "Management";
	
	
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
		int conceptCreated = 0;
		int creationFailed = 0;
		
		for(int i = 0; i < 2;i++)
		{
			/** 
			 * 1.
			 * Check Basic salary concept is created
			 */ 
			String sql = "";
			if( i == 0)
				sql = "select hr_concept_id from hr_concept where name = 'Basic' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_Management+"'";
			else if(i == 1)
				sql = "select hr_concept_id from hr_concept where name = 'Basic' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement+"'";
			int no = DB.getSQLValue(get_TrxName(), sql.toString());
			if(no < 0) 
			{
				
				X_HR_Concept concept = new X_HR_Concept(getCtx(),0,get_TrxName());
				concept.setAD_Org_ID(0);
				if(i == 0)
				{
					concept.setValue(Concept_Type_Basic+"_"+Employee_Group_MS);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_Management); //Employee group
				}
				else if(i==1)
				{
					concept.setValue(Concept_Type_Basic+"_"+Employee_Group_NMS);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement); //Employee group
				}
				concept.setName(Concept_Type_Basic);
				concept.setType(X_HR_Concept.TYPE_Basic);
				concept.setAccountSign(X_HR_Concept.ACCOUNTSIGN_Debit);
				concept.setColumnType(X_HR_Concept.COLUMNTYPE_Amount);
				concept.setIsEmployee(true);
				
				if(!concept.save())
				{
					creationFailed += 1;
				}
				else
				{
					conceptCreated += 1;
				}
			}
			
			/**
			 * 2. 
			 * Check House Rent Concept of Management staff is created
			 */
			if(i==0)
				sql = "select hr_concept_id from hr_concept where name = 'House Rent' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_Management+"'";
			else if (i==1)
				sql = "select hr_concept_id from hr_concept where name = 'House Rent' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement+"'";

			if(no < 0) //No House Rent defined , create one
			{
				
				X_HR_Concept concept = new X_HR_Concept(getCtx(),0,get_TrxName());
				concept.setAD_Org_ID(0);
				if(i == 0)
				{
					concept.setValue(Concept_Type_HouseRent+"_"+Employee_Group_MS);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_Management); //Employee group
				}
				else if (i==1)
				{
					concept.setValue(Concept_Type_HouseRent+"_"+Employee_Group_NMS);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement); //Employee group
				}
				concept.setName(Concept_Type_HouseRent);
				concept.setType(X_HR_Concept.TYPE_PercentageOfBasic);
				concept.setAccountSign(X_HR_Concept.ACCOUNTSIGN_Debit);
				concept.setColumnType(X_HR_Concept.COLUMNTYPE_Amount);
				concept.setIsEmployee(false);
				
				if(!concept.save())
				{
					creationFailed += 1;
				}
				else
				{
					conceptCreated += 1;
				}
			}
			
			/**
			 * 3. 
			 * Check Medical Concept of Management staff is created
			 */
			if(i==0)
				sql = "select hr_concept_id from hr_concept where name = 'Medical' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_Management+"'";
			else if(i==1)
				sql = "select hr_concept_id from hr_concept where name = 'Medical' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement+"'";
			
			no = DB.getSQLValue(get_TrxName(), sql.toString());
			if(no < 0) //No House Rent defined , create one
			{
				X_HR_Concept concept = new X_HR_Concept(getCtx(),0,get_TrxName());
				concept.setAD_Org_ID(0);
				if(i == 0)
				{
					concept.setValue(Concept_Type_Medical+"_"+Employee_Group_MS);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_Management); //Employee group
				}
				else if (i ==1)
				{
					concept.setValue(Concept_Type_Medical+"_"+Employee_Group_NMS);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement); //Employee group
				}
				concept.setName(Concept_Type_Medical);
				concept.setType(X_HR_Concept.TYPE_PercentageOfBasic);
				concept.setAccountSign(X_HR_Concept.ACCOUNTSIGN_Debit);
				concept.setColumnType(X_HR_Concept.COLUMNTYPE_Amount);
				concept.setIsEmployee(false);
				
				if(!concept.save())
				{
					creationFailed += 1;
				}
				else
				{
					conceptCreated += 1;
				}
			}
			
			/**
			 * 4. 
			 * Check Conveyance Concept is created
			 */
			if(i == 0)
				sql = "select hr_concept_id from hr_concept where name = 'Conveyance' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_Management+"'";
			else if(i == 1)
				sql = "select hr_concept_id from hr_concept where name = 'Conveyance' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement+"'";
			
			no = DB.getSQLValue(get_TrxName(), sql.toString());
			if(no < 0) //No House Rent defined , create one
			{
				X_HR_Concept concept = new X_HR_Concept(getCtx(),0,get_TrxName());
				concept.setAD_Org_ID(concept.getAD_Org_ID());
				if(i == 0)
				{
					concept.setValue(Concept_Type_Conveyance+"_"+Employee_Group_MS);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_Management); //Employee group (Management)
				}
				else if(i==1)
				{
					concept.setValue(Concept_Type_Conveyance+"_"+Employee_Group_NMS);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement); //Employee group (Management)
				}
				concept.setName(Concept_Type_Conveyance);
				concept.setType(X_HR_Concept.TYPE_PercentageOfBasic);
				concept.setAccountSign(X_HR_Concept.ACCOUNTSIGN_Debit);
				concept.setColumnType(X_HR_Concept.COLUMNTYPE_Amount);
				concept.setIsEmployee(false);
				
				
				if(!concept.save())
				{
					creationFailed += 1;
				}
				else
				{
					conceptCreated += 1;
				}
			}
			
			/**
			 * 5. 
			 * Check Other Management Concept is created
			 */
			
			if(i == 0)
			{
				sql = "select hr_concept_id from hr_concept where name = 'Others' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_Management+"'";
				no = DB.getSQLValue(get_TrxName(), sql.toString());
				if(no < 0) 
				{
					X_HR_Concept concept = new X_HR_Concept(getCtx(),0,get_TrxName());
					concept.setAD_Org_ID(concept.getAD_Org_ID());
					concept.setValue(Concept_Type_Others+"_"+Employee_Group_MS);
					concept.setName(Concept_Type_Others);
					concept.setType(X_HR_Concept.TYPE_PercentageOfBasic);
					concept.setAccountSign(X_HR_Concept.ACCOUNTSIGN_Debit);
					concept.setColumnType(X_HR_Concept.COLUMNTYPE_Amount);
					concept.setIsEmployee(false);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_Management); //Employee group
					
					if(!concept.save())
					{
						creationFailed += 1;
					}
					else
					{
						conceptCreated += 1;
					}
				}
			}
			if(i == 1)
			{
				sql = "select hr_concept_id from hr_concept where name = 'Education' and hr_employee_group = '"+X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement+"'";
				no = DB.getSQLValue(get_TrxName(), sql.toString());
				if(no < 0) 
				{
					X_HR_Concept concept = new X_HR_Concept(getCtx(),0,get_TrxName());
					concept.setAD_Org_ID(concept.getAD_Org_ID());
					concept.setValue(Concept_Type_Education+"_"+Employee_Group_NMS);
					concept.setName(Concept_Type_Education);
					concept.setType(X_HR_Concept.TYPE_PercentageOfBasic);
					concept.setAccountSign(X_HR_Concept.ACCOUNTSIGN_Debit);
					concept.setColumnType(X_HR_Concept.COLUMNTYPE_Amount);
					concept.setIsEmployee(false);
					concept.setHR_Employee_Group(X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement); //Employee group
					
					if(!concept.save())
					{
						creationFailed += 1;
					}
					else
					{
						conceptCreated += 1;
					}
				}
			}//if
		}//for
		return " Concept Created ="+conceptCreated+", Creation Attempt Failed = "+creationFailed;
	}	//	doIt
	
}	//	HRCreateStandardConcept
