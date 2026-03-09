/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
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
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 * Contributor: Carlos Ruiz - globalqss                                       *
 *****************************************************************************/
package org.eevolution.process;

import java.math.*;
import java.sql.*;
import java.util.logging.*;
import org.compiere.model.*;
import org.compiere.util.*;
import org.compiere.process.SvrProcess;
import org.compiere.process.ProcessInfoParameter;
import org.eevolution.model.MHRAttribute;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.X_HR_Attribute;
import org.eevolution.model.X_HR_Concept;
import org.eevolution.model.X_HR_Department;
import org.eevolution.model.X_HR_Employee;
import org.eevolution.model.X_I_HR_Department;
import org.eevolution.model.X_I_HR_Employee;
/**
 *	Import BPartners from I_BPartner
 *
 * 	@author 	Jorg Janke
 * 	@version 	$Id: ImportBPartner.java,v 1.2 2006/07/30 00:51:02 jjanke Exp $
 */
public class ImportHREmployee extends SvrProcess
{
	/**	Client to be imported to		*/
	private int				m_AD_Client_ID = 0;
	/**	Delete old Imported				*/
	private boolean			m_deleteOldImported = false;

	/** Effective						*/
	private Timestamp		m_DateValue = null;

	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (name.equals("AD_Client_ID"))
				m_AD_Client_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("DeleteOldImported"))
				m_deleteOldImported = "Y".equals(para[i].getParameter());
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
		if (m_DateValue == null)
			m_DateValue = new Timestamp (System.currentTimeMillis());
	}	//	prepare


	/**
	 *  Perrform process.
	 *  @return Message
	 *  @throws Exception
	 */
	protected String doIt() throws java.lang.Exception
	{
		
		StringBuffer sql = null;
		int no = 0;
		String clientCheck = " AND AD_Client_ID=" + m_AD_Client_ID;

		//	****	Prepare	****

		//	Delete Old Imported
		if (m_deleteOldImported)
		{
			sql = new StringBuffer ("DELETE I_HR_Employee "
				+ "WHERE I_IsImported='Y'").append(clientCheck);
			no = DB.executeUpdate(sql.toString(), get_TrxName());
			log.fine("Delete Old Imported =" + no);
		}

		//	Set Client, Org, IsActive, Created/Updated
		sql = new StringBuffer ("UPDATE I_HR_Employee "
			+ "SET AD_Client_ID = COALESCE (AD_Client_ID, ").append(m_AD_Client_ID).append("),"
			+ " AD_Org_ID = COALESCE (AD_Org_ID, 0),"
			+ " IsActive = COALESCE (IsActive, 'Y'),"
			+ " Created = COALESCE (Created, SysDate),"
			+ " CreatedBy = COALESCE (CreatedBy, 0),"
			+ " Updated = COALESCE (Updated, SysDate),"
			+ " UpdatedBy = COALESCE (UpdatedBy, 0),"
			+ " I_ErrorMsg = ' ',"
			+ " I_IsImported = 'N' "
			+ "WHERE I_IsImported<>'Y' OR I_IsImported IS NULL");
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		log.fine("Reset=" + no);
		
		int employee_inserted = 0;
		int skipped = 0;
		int employee_updated = 0;
		
		int attribute_updated = 0;
		int attribute_inserted = 0;
		
		boolean newRecord = true;

		sql = new StringBuffer ("SELECT imp.I_HR_Employee_ID,bp.AD_Org_ID,bp.C_BPartner_ID,bp.Value,bp.Name,imp.HR_Department_ID,imp.HR_Job_ID," +
								"imp.Status,imp.Sex,imp.HR_Employee_Group,imp.StartDate,p.hr_payroll_id,imp.Amount");
		sql.append(" FROM I_HR_Employee imp JOIN C_BPartner bp ON (imp.value = bp.value)");
		sql.append(" JOIN AD_Org o ON (bp.ad_org_id = o.ad_org_id) JOIN HR_Payroll p on (o.name = p.name)");
		sql.append(" WHERE imp.I_IsImported = 'N'").append(" AND bp.AD_Client_ID=" + m_AD_Client_ID +" AND imp.HR_Department_ID > 0 AND imp.HR_Job_ID > 0 AND imp.StartDate IS NOT NULL");
		sql.append(" ORDER BY bp.C_BPartner_ID");
		
		System.out.println("SQL="+sql.toString());
		
		log.fine("SQL="+sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();

			while (rs.next())
			{
				X_I_HR_Employee imp = new X_I_HR_Employee(getCtx(),rs.getInt("I_HR_Employee_ID"),get_TrxName());
				
				if(imp.getImportType() == null || imp.getImportType().endsWith(imp.IMPORTTYPE_AddNewEmployee))
				{

					String sqlChk = "SELECT HR_Employee_ID FROM HR_Employee WHERE C_BPartner_ID = "+rs.getInt("C_BPartner_ID");
					int HR_Employee_ID = DB.getSQLValue(get_TrxName(), sqlChk);
					if(HR_Employee_ID > 0)
					{
						//log.severe("Employee Already exists with Employee_ID="+rs.getString("Value"));
						newRecord = false;
						//continue;
					}
					int HR_Department_ID = rs.getInt("HR_Department_ID");
					int HR_Job_ID = rs.getInt("HR_Job_ID");
					
					
					Timestamp ts = rs.getTimestamp("StartDate");
					if(ts == null)
					{
						log.severe("No joining defined for Employee_ID="+rs.getString("Value"));
						imp.setI_ErrorMsg(imp.getI_ErrorMsg()+",No Joining Date");
						imp.save();
						continue;
					}
					String employeeGroup = rs.getString("HR_Employee_Group");
					if(employeeGroup.length() < 2 || employeeGroup == null)
					{
						log.severe("No Employee Group defined for Employee_ID="+rs.getString("Value"));
						imp.setI_ErrorMsg(imp.getI_ErrorMsg()+",No Employee Group");
						imp.save();
						continue;
					}
					int HR_Payroll_ID = rs.getInt("HR_Payroll_ID");
					if(HR_Payroll_ID < 1)
					{
						log.severe("payroll does not exist or No payroll defined for Employee_ID="+rs.getString("Value"));
						imp.setI_ErrorMsg(imp.getI_ErrorMsg()+",No payroll");
						imp.save();
						continue;
					}
					//Insert/Update HR_Employee
					int AD_Org_ID = rs.getInt("AD_Org_ID");
					int C_BPartner_ID = rs.getInt("C_BPartner_ID");
					if(HR_Employee_ID < 1)
						HR_Employee_ID = 0;
					MHREmployee e = new MHREmployee(getCtx(),HR_Employee_ID,get_TrxName());
					
					e.setAD_Org_ID(AD_Org_ID);
					e.setC_BPartner_ID(C_BPartner_ID);
					e.setStartDate(rs.getTimestamp("StartDate"));
					e.setHR_Department_ID(HR_Department_ID);
					e.setHR_Job_ID(HR_Job_ID);
					e.setStatus(rs.getString("Status"));
					e.setSex(rs.getString("Sex"));
					e.setHR_Payroll_ID(HR_Payroll_ID);
					e.setHR_Employee_Group(employeeGroup);
					e.setName(rs.getString("Name"));
					
					
					if(!e.save())
					{
						log.warning("Could not save Payroll_Employee");
						continue;
					}
					else
					{
						if(newRecord)
							employee_inserted += 1;
						else
							employee_updated += 1;
					}
					
					/**
					 * hard coded concept
					 */
					
					sql = new StringBuffer("SELECT HR_Concept_ID FROM HR_Concept WHERE Type = '"+X_HR_Concept.TYPE_Basic+"' AND IsEmployee = 'Y'");
					if(employeeGroup.equals(X_HR_Employee.HR_EMPLOYEE_GROUP_Management))
					{
						sql.append(" AND HR_Employee_Group = '"+X_HR_Concept.HR_EMPLOYEE_GROUP_Management+"'");
					}
					else
					{
						sql.append(" AND HR_Employee_Group = '"+X_HR_Concept.HR_EMPLOYEE_GROUP_NonManagement+"'");
					}
					
					int HR_Concept_ID = DB.getSQLValue(get_TrxName(), sql.toString());
					if(HR_Concept_ID < 1)
					{
						log.warning("No Basic Concept for this for Employee_ID="+rs.getString("Value"));
						continue;
					}
					
					//	Now store the basic in attribute
					boolean newAttribute = true;
					int HR_Attribute_ID = 0;
					if(!newRecord)
					{
						sql = new StringBuffer("SELECT HR_Attribute_ID FROM HR_Attribute WHERE AD_Client_ID = "+getAD_Client_ID());
						sql.append(" AND C_Bpartner_ID = "+C_BPartner_ID+" AND HR_Concept_ID = "+HR_Concept_ID);
						HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql.toString());
						if(HR_Attribute_ID > 0)
						{
							newAttribute = false;
						}
						else
						{
							HR_Attribute_ID = 0;
						}
					}
					
					MHRAttribute att = new MHRAttribute(getCtx(),HR_Attribute_ID,get_TrxName());
					
						
					att.setAD_Org_ID(AD_Org_ID);
					att.setC_BPartner_ID(C_BPartner_ID);
					att.setHR_Concept_ID(HR_Concept_ID);
					att.setColumnType(X_HR_Attribute.COLUMNTYPE_Amount);
					if(rs.getBigDecimal("Amount") == null)
					{
						log.warning("No Basic Salary for this for Employee_ID="+rs.getString("Value"));
						continue;
					}
					//March 29, 2010
					// All personnel should have 40 % of Gross as Basic
					if(employeeGroup.equals(X_HR_Employee.HR_EMPLOYEE_GROUP_Management))
					{
						att.setAmount(rs.getBigDecimal("Amount").multiply(new BigDecimal("0.40")));
					}
					else if(employeeGroup.equals(X_HR_Employee.HR_EMPLOYEE_GROUP_NonManagement))
					{
						att.setAmount(rs.getBigDecimal("Amount").multiply(new BigDecimal("0.40")));
					}
					else
					{
						att.setAmount(rs.getBigDecimal("Amount"));
					}
					att.setValidFrom(rs.getTimestamp("StartDate"));
					
					if(!att.save())
					{
						log.warning("Could not save Payroll Employee Attribute");
					}
					else
					{
						if(newAttribute)
							attribute_inserted += 1;
						else
							attribute_updated += 1;
						
						//X_I_HR_Employee ie = new X_I_HR_Employee(getCtx(),rs.getInt("I_HR_Employee_ID"),get_TrxName());
						imp.setI_IsImported(true);
						imp.save();
					}
				}//if
				else if(imp.getImportType() != null && imp.getImportType().equals(imp.IMPORTTYPE_UpdateExistingEmployee))
				{
					sql = new StringBuffer("SELECT C_Bpartner_ID FROM HR_Employee WHERE Value = '").append(imp.getValue()).append("'");
					int C_Bpartner_ID = DB.getSQLValue(get_TrxName(), sql.toString());
					if(C_Bpartner_ID < 1)
						continue;
					sql = new StringBuffer("SELECT HR_Attribute_ID FROM HR_Attribute WHERE  C_Bpartner_ID = ")
						.append(C_Bpartner_ID)
						.append(" AND HR_CONCEPT_ID = ")
						.append(imp.getHR_Concept_ID());
					int HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql.toString());
					if(HR_Attribute_ID > 0) //then update it
					{
						MHRAttribute att = new MHRAttribute(getCtx(),HR_Attribute_ID,get_TrxName());
						att.setAmount(imp.getAmount());
						att.setValidFrom(imp.getValidFrom());
						att.setColumnType(X_HR_Attribute.COLUMNTYPE_Amount);
						att.save();
						attribute_updated += 1;
					}
					else //No attribute found, add a new one.
					{
						MHRAttribute att = new MHRAttribute(getCtx(),0,get_TrxName());
						att.setHR_Concept_ID(imp.getHR_Concept_ID());
						att.setC_BPartner_ID(C_Bpartner_ID);
						
						sql = new StringBuffer("SELECT HR_Employee_ID FROM HR_Employee WHERE Value = '").append(imp.getValue()).append("'");
						int HR_Employee_ID = DB.getSQLValue(get_TrxName(), sql.toString());
						
						att.setHR_Employee_ID(HR_Employee_ID);
						att.setAD_Org_ID(0);
						
						att.setAmount(imp.getAmount());
						att.setValidFrom(imp.getValidFrom());
						att.setColumnType(X_HR_Attribute.COLUMNTYPE_Amount);
						att.save();
						attribute_inserted += 1;
					}
					imp.setI_IsImported(true);
					imp.save();
				}
					
			
			}// while
			
			//try to import the employee update
			sql = new StringBuffer ("SELECT imp.I_HR_Employee_ID FROM I_HR_Employee imp")
				.append(" WHERE imp.I_IsImported = 'N'").append(" AND AD_Client_ID=" + m_AD_Client_ID)
				.append(" ORDER BY value");
	
			System.out.println("SQL="+sql.toString());
			log.fine("SQL="+sql.toString());
		
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();

			while (rs.next())
			{
				X_I_HR_Employee imp = new X_I_HR_Employee(getCtx(),rs.getInt("I_HR_Employee_ID"),get_TrxName());
				
				if(imp.getImportType() != null && imp.getImportType().equals(imp.IMPORTTYPE_UpdateExistingEmployee))
				{
					sql = new StringBuffer("SELECT C_BPartner_ID FROM HR_Employee WHERE Value = '").append(imp.getValue()).append("'");
					int C_Bpartner_ID = DB.getSQLValue(get_TrxName(), sql.toString());
					if(C_Bpartner_ID < 1 || imp.getHR_Concept_ID() == 0)
						continue;
					sql = new StringBuffer("SELECT HR_Attribute_ID FROM HR_Attribute WHERE  C_Bpartner_ID = ")
						.append(C_Bpartner_ID)
						.append(" AND HR_CONCEPT_ID = ")
						.append(imp.getHR_Concept_ID());
					int HR_Attribute_ID = DB.getSQLValue(get_TrxName(), sql.toString());
					if(HR_Attribute_ID > 0) //then update it
					{
						MHRAttribute att = new MHRAttribute(getCtx(),HR_Attribute_ID,get_TrxName());
						att.setAmount(imp.getAmount());
						att.setValidFrom(imp.getValidFrom());
						att.save();
						attribute_updated += 1;
						
						imp.setI_IsImported(true);
						imp.save();
					}
					else //No attribute found, add a new one.
					{
						MHRAttribute att = new MHRAttribute(getCtx(),0,get_TrxName());
						att.setHR_Concept_ID(imp.getHR_Concept_ID());
						att.setC_BPartner_ID(C_Bpartner_ID);
						
						sql = new StringBuffer("SELECT HR_Employee_ID FROM HR_Employee WHERE Value = '").append(imp.getValue()).append("'");
						int HR_Employee_ID = DB.getSQLValue(get_TrxName(), sql.toString());
						att.setHR_Employee_ID(HR_Employee_ID);
						
						sql = new StringBuffer("SELECT AD_Org_ID FROM HR_Employee WHERE Value = '").append(imp.getValue()).append("'");
						int AD_Org_ID = DB.getSQLValue(get_TrxName(), sql.toString());
						att.setAD_Org_ID(AD_Org_ID);
						
						
						att.setAmount(imp.getAmount());
						att.setValidFrom(imp.getValidFrom());
						att.save();
						attribute_inserted += 1;
						imp.setI_IsImported(true);
						imp.save();
					}
					
				}
			
			}// while
		}//try
		catch(Exception ex)
		{
			log.warning(ex.getMessage());
		}

		//	Set Error to indicator to not imported
		sql = new StringBuffer ("UPDATE I_HR_Employee "
			+ "SET I_IsImported='N', Updated=SysDate "
			+ "WHERE I_IsImported<>'Y'").append(clientCheck);
		no = DB.executeUpdate(sql.toString(), get_TrxName());
	
		//update the isEmployee,isCustomer of Business Partner
		sql = new StringBuffer ("UPDATE C_BPartner SET IsEmployee = 'Y', IsCustomer = 'N'  WHERE Value IN " +
				"(SELECT bp.Value FROM I_HR_Employee imp JOIN C_BPartner bp on (bp.value = imp.value) " +
				"WHERE imp.I_IsImported = 'Y' AND imp.IsActive = 'Y' AND imp.Processed = 'Y')");
		no = DB.executeUpdate(sql.toString(), get_TrxName());
		
		return ""+employee_inserted+" Employee(s) imported, "+employee_updated+" Employee(s) updated,\n"
			+attribute_inserted+" attribute(s) inserted, "+attribute_updated+" attribute(s) updated.";
	}	//	doIt

}	//	ImportHREmployee
