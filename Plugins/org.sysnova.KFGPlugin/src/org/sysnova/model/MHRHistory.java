/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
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
 *****************************************************************************/
package org.eevolution.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.util.DB;
import org.compiere.util.Env;


/**
 *	HR_History (Model)
 *	
 *  @author Asad
 *  @version MHRHistory.java,v 10 August, 2009
 */
public class MHRHistory extends X_HR_History
{

	/**
	 * 	Standard Constructor
	 *	@param ctx context
	 *	@param MHRHistory id
	 *	@param trxName transaction
	 */
	public MHRHistory (Properties ctx, int HR_History_ID, String trxName)
	{
		super (ctx, HR_History_ID, trxName);
	}	//	MHRHistory

	/**
	 * 	Load Constructor
	 *	@param ctx context
	 *	@param rs result set
	 *	@param trxName transaction
	 */
	public MHRHistory (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	MHRHistory
	
	protected boolean beforeSave (boolean newRecord)
	{
		String sqlSelect = "";
		if(getValue() != null && getValue().length() > 0 && getHR_Employee_ID() < 1 )
		{
			
			sqlSelect = "SELECT HR_Employee_ID FROM HR_Employee WHERE Value = '"+getValue()+"'"+" AND AD_Org_ID = "+getAD_Org_ID();
			int HR_Employee_ID = DB.getSQLValue(get_TrxName(), sqlSelect);
			if(HR_Employee_ID < 1)
			{
				m_processMsg = "No Employee";
				log.saveError("PayrollError", "No Employee");
				return false;
			}
			else
				setHR_Employee_ID(HR_Employee_ID);
		}
		else if(getHR_Employee_ID() > 0 && (getValue() == null || getValue().length() <= 0) )
		{
			sqlSelect = "SELECT Value FROM HR_Employee WHERE HR_Employee_ID = ?";
			String Value = DB.getSQLValueString(get_TrxName(), sqlSelect, getHR_Employee_ID());
			setValue(Value);
		}
		
		if(getType().equals(X_HR_History.TYPE_MobileLimit))
		{
			/**
			 * The limit is directly given in HR_Employee.MobileLimit field
			 **/
			
			
		}
		/**
		 * Asad 
		 * 12 April, 2010
		 */
		if(getType().equals(X_HR_History.TYPE_Leave))
		{
			
		}
		
		if(getType().equals(X_HR_History.TYPE_Increment))
		{
			if(getPresentSalary() == null || getPresentSalary().signum() == 1)
			{}
			else if(getHR_Employee_ID() > 0)
			{
				X_HR_Employee e = new X_HR_Employee(getCtx(),getHR_Employee_ID(),get_TrxName());
				String sql = "SELECT Amount FROM HR_Attribute att JOIN HR_Concept c ON (c.HR_Concept_ID = att.HR_Concept_ID) " +
						" WHERE c.Type = '"+X_HR_Concept.TYPE_Basic+"' AND C_BPartner_ID = ?";
				
				BigDecimal salary = DB.getSQLValueBD(get_TrxName(), sql, e.getC_BPartner_ID());
				if(salary != null && salary.signum() == 1)
					setPresentSalary(salary);
			}
			
			/*
			 *  by ayesha checking Integer inc amount@03Sept2023@
			 */
			
			BigDecimal incAmt = getIncrementAmount();
			try {
				String incAmt_s = ""+incAmt;
				//System.out.println("incAmt_s:: "+incAmt_s);
				
				if(incAmt_s.contains(".")) { //10.00 
					
					String[] split_part = incAmt_s.split("\\.");
					String sec_part = split_part[1];
					sec_part =sec_part.replace("0", "");
					if(sec_part.length() > 0) {
						// value is not an Integer
						m_processMsg = "Increment Amount should be Integer.";
						log.saveError("PayrollError", "Increment Amount should be Integer.");
						return false;
					}					
				}else {
					int i = Integer.parseInt(""+incAmt);
					   // value is an Integer
				}				   
			} catch (NumberFormatException e) {
			   // value is not an Integer
				m_processMsg = "Increment Amount should be Integer.";
				log.saveError("PayrollError", "Increment Amount should be Integer.");
				return false;
			}
			//end			
		}
    //shyamal on 03-01-2022	
		MHREmployee emp=new MHREmployee(getCtx(), getHR_Employee_ID(), get_TrxName());
		if(getType().equals(X_HR_History.TYPE_Transfer) || getType().equals(X_HR_History.TYPE_Posting))
		{
			setHR_Employee_FunctionLine_ID(emp.getHR_Employee_FunctionLine_ID());	
			
			String sql="select mantype from T_HR_FSMan where ad_org_id="+getAD_Org_ID()+" and hr_employee_id="+getHR_Employee_ID()+" and dateto is null";
			String mt=DB.getSQLValueString(get_TrxName(), sql);
			if(mt!=null) setManType(mt);
		} //end
		return true;
	}	//	beforeSave
	
	/*
	 * This will be called if save() is used. But I use saveEx() method which does not call the 
	 * before save and after save
	 */
	protected boolean afterSave (boolean newRecord, boolean success)
	{
		return true;
	}	//	afterSave


	/* 
	 * by ayesha for Error Message @03Sep2023@
	 */
	/**	Process Message 			*/
	protected String		m_processMsg = null;
	/**
	 * 	Get Process Message
	 *	@return clear text error message
	 */
	public String getProcessMsg()
	{
		return m_processMsg;
	}	//	getProcessMsg
	
	//end
	
	
}	//	MHRHistory
