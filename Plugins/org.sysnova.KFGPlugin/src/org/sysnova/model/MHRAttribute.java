/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 2008 SC ARHIPAC SERVICE SRL. All Rights Reserved.            *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MBPartner;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.eevolution.model.I_HR_Concept;
import org.eevolution.model.X_HR_Attribute;

/**
 * HR Attribute Model
 * 
 * @author Cristina Ghita, www.arhipac.ro
 *
 */
public class MHRAttribute extends X_HR_Attribute {
	/*
	 * Asad
	 */
	public static final String HR_Basic_Salary_Concept = "B";
	// public static final String HR_Payroll_WARNING = "PayrollWarning";

	/*
	 * Aasd End
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * @param ctx
	 * @param HR_Attribute_ID
	 * @param trxName
	 */
	public MHRAttribute(Properties ctx, int HR_Attribute_ID, String trxName) {
		super(ctx, HR_Attribute_ID, trxName);
	}

	/**
	 * @param ctx
	 * @param rs
	 * @param trxName
	 */
	public MHRAttribute(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	@Override
	public I_HR_Concept getHR_Concept() {
		return MHRConcept.get(getCtx(), getHR_Concept_ID());
	}

	/*
	 * Asad @ Sysnova, 26 August,2009 The following method expected to call before
	 * and after save. It should be used to update the name.
	 */
	protected boolean beforeSave(boolean newRecord) {

		/*
		 * by ayesha for BP set Emp ID @08Feb2024@
		 */
		if (getC_BPartner_ID() > 0 && getHR_Employee_ID() <= 0) {
			String sql1 = "Select coalesce(HR_Employee_ID,0) from HR_Employee where C_Bpartner_ID = "
					+ getC_BPartner_ID();
			int emp_ID = DB.getSQLValue(get_TrxName(), sql1);
			setHR_Employee_ID(emp_ID);
		}
		// end

		/*
		 * by ayesha @02jul2023@ SelfEntryChecking
		 */

		int login_User_ID = Env.getAD_User_ID(Env.getCtx());
		MUser loginUser = new MUser(Env.getCtx(), login_User_ID, get_TrxName());

		String sql = "Select coalesce(HR_Employee_ID,0) from HR_Employee where C_Bpartner_ID = "
				+ loginUser.getC_BPartner_ID();
		int loginUser_emp_ID = DB.getSQLValue(get_TrxName(), sql);

		if (getHR_Employee_ID() > 0) {
			if (loginUser_emp_ID == getHR_Employee_ID()) {
				m_processMsg = "Self Entry not allowed.";
				log.saveError("Error", Msg.getMsg(getCtx(), "Self Entry not allowed."));
				return false;
			}
		} else {
			if (loginUser.getC_BPartner_ID() == getC_BPartner_ID()) {
				m_processMsg = "Self Entry not allowed.";
				log.saveError("Error", Msg.getMsg(getCtx(), "Self Entry not allowed."));
				return false;
			}
		}

		// end

		/*
		 * by ayesha @16Jul2023@ Amount of Attribute , Validation By role HR Admin can
		 * enter 6 digits, others can 5 digits
		 */
		if (getAmount() != null) {
			int len = ("" + ((getAmount()).intValue())).length();
			System.out.println("len " + len);

			int loginRole = Env.getAD_Role_ID(Env.getCtx());
			MRole role = new MRole(Env.getCtx(), loginRole, null);

			if (role.getName().equals("HR Admin")) {
				if (len > 6) {
					m_processMsg = "Amount should be less than or equal to 6 digit";
					log.saveError("Error", Msg.getMsg(getCtx(), "Amount should be less than or equal to 6 digit"));
					return false;
				}
			} else {
				if (len > 5) {
					m_processMsg = "Amount should be less than or equal to 5 digit";
					log.saveError("Error", Msg.getMsg(getCtx(), "Amount should be less than or equal to 5 digit"));
					return false;
				}
			}

		}
		// end

//		String sql = "SELECT HR_Concept_ID From HR_Concept WHERE HR_Concept_ID = "+getHR_Concept_ID();
//		int HR_Concept_ID = DB.getSQLValue(get_TrxName(), sql);
//		
//		/**
//		 * Asad @ Sysnova 
//		 * 28 October, 2009
//		 * In case of exclude employee-- there is option for giving amount in each entry.
//		 * It is expected all the value given in the amount field should be same.
//		 * Or only one field should have a value.
//		 * 
//		 * It is checked here. Only one positive value (all other amount value = 0) or all amount value are equal is allowed
//		 */
//		
//		sql = "SELECT a.Amount FROM HR_Attribute a JOIN HR_Concept c ON (a.HR_Concept_ID = c.HR_Concept_ID) " +
//				"WHERE c.HR_Concept_ID="+HR_Concept_ID+" AND c.AD_Client_ID="+getAD_Client_ID()+" AND c.IsActive = 'Y' AND a.IsActive='Y' " +
//						"AND c.Type IN ('X','Y') AND a.HR_Attribute_ID <> "+getHR_Attribute_ID()+" Group By a.Amount";
//		
//		BigDecimal amount = Env.ZERO;
//		int count = 0;
//		boolean error = false;
//		
//		PreparedStatement pstmt = null;
//		try
//		{
//			pstmt = DB.prepareStatement (sql, get_TrxName());
//			ResultSet rs = pstmt.executeQuery ();
//			if (rs.next ())
//			{
//				amount = rs.getBigDecimal("Amount");
//				if(amount.compareTo(getAmount()) != 0)
//				{
//					error = true;
//				}
//				if (rs.next ())
//				{
//					error = true;
//				}
//			}
//			rs.close ();
//			pstmt.close ();
//			pstmt = null;
//		}
//		catch (Exception e)
//		{
//			log.log(Level.SEVERE, sql, e);
//		}
//		try
//		{
//			if (pstmt != null)
//				pstmt.close ();
//			pstmt = null;
//		}
//		catch (Exception e)
//		{
//			pstmt = null;
//		}
//		finally
//		{
//			pstmt = null;
//		}
//		
//		if(error)
//		{
//			log.saveError("PayrollError","Error::Exclude Employee -- Attribute/New Attribute Amount must be equal for all attribute under same concept.");
//			return false;
//		}
//
//			
//		/**
//		 * Exclude employee checking end.
//		 */
//			
//		/** Check if the given salary is within the PayScale Limit */
//		
//		if(HR_Concept_ID > 0)
//		{
//			MHRConcept c = new MHRConcept(Env.getCtx(),HR_Concept_ID,get_TrxName());
//			if(c.isEmployee()==true &&  c.getType().equals(HR_Basic_Salary_Concept))
//			{
//				if(getC_BPartner_ID() > 0)
//				{
//					sql = "SELECT C_BPartner_ID FROM HR_Employee WHERE C_BPartner_ID = "+getC_BPartner_ID();
//				}
//				
//				int C_BPartner_ID = DB.getSQLValue(get_TrxName(), sql);
//				if(C_BPartner_ID < 1)
//				{
//					log.saveError("PayrollError", "Basic Attribute has no Employee::C_BPartner_ID="+C_BPartner_ID);
//					return false;
//				}
//				
//				sql = "SELECT HR_Employee_ID FROM HR_Employee WHERE C_BPartner_ID = "+getC_BPartner_ID();
//				int HR_Employee_ID = DB.getSQLValue(get_TrxName(), sql);
//				MHREmployee e = new MHREmployee(Env.getCtx(),HR_Employee_ID,get_TrxName());
//				
//				sql = "SELECT HR_Job_ID FROM HR_Job WHERE HR_Job_ID = "+e.getHR_Job_ID();
//				int HR_Job_ID = DB.getSQLValue(get_TrxName(), sql);
//				if(HR_Job_ID < 1)
//				{
//
//					log.saveError("PayrollError", "Employee has no Job_ID.Employee = "+e.getHR_Employee_ID());
//					return false;
//				}
//				X_HR_Job j = new X_HR_Job(Env.getCtx(),HR_Job_ID,get_TrxName()); 
//				
//				sql = "SELECT HR_Listline_ID FROM RV_List WHERE HR_List_ID ="+j.getHR_List_ID();
//				int HR_Listline_ID = DB.getSQLValue(get_TrxName(), sql);
//				if(HR_Listline_ID < 1)
//				{
//
//					log.saveError("PayrollError", "Job has no Pay Scale = "+e.getHR_Employee_ID());
//					return false;
//				}
//				X_HR_ListLine listline = new X_HR_ListLine(Env.getCtx(),HR_Listline_ID,get_TrxName());
//				
//				if(getAmount().compareTo(listline.getMinValue() ) == -1) /** -1 = Less than, 0 = Equal , 1 = greater than */
//				{
//
//					log.saveError("PayrollError", "Salary too low. Min ="+listline.getMinValue()+" Max = "+listline.getMaxValue());
//					return false;
//				}
//				if(getAmount().compareTo(listline.getMaxValue() ) == 1) /** -1 = Less than, 0 = Equal , 1 = greater than */
//				{
//					log.saveError("PayrollError", "Salary too high. Min ="+listline.getMinValue()+" Max = "+listline.getMaxValue());
//					return false;
//				}
//			
//			}	// if
//		} // if
		return true;
	} // beforeSave

	/*
	 * This will be called if save() is used. But I use saveEx() method which does
	 * not call the before save and after save
	 */
	protected boolean afterSave(boolean newRecord, boolean success) {
		return true;
	} // afterSave

	/*
	 * by ayesha @02jul2023@ SelfEntryChecking
	 */
	/**
	 * [OPTIONAL] Executed before Delete operation.
	 * 
	 * @return true if record can be deleted
	 */
	protected boolean beforeDelete() {
		int login_User_ID = Env.getAD_User_ID(Env.getCtx());
		MUser loginUser = new MUser(Env.getCtx(), login_User_ID, get_TrxName());

		String sql = "Select coalesce(HR_Employee_ID,0) from HR_Employee where C_Bpartner_ID = "
				+ loginUser.getC_BPartner_ID();
		int loginUser_emp_ID = DB.getSQLValue(get_TrxName(), sql);

		if (getHR_Employee_ID() > 0) {
			if (loginUser_emp_ID == getHR_Employee_ID()) {
				m_processMsg = "Self Entry not allowed.";
				log.saveError("Error", Msg.getMsg(getCtx(), "Self Entry not allowed."));
				return false;
			}
		} else {
			if (loginUser.getC_BPartner_ID() == getC_BPartner_ID()) {
				m_processMsg = "Self Entry not allowed.";
				log.saveError("Error", Msg.getMsg(getCtx(), "Self Entry not allowed."));
				return false;
			}
		}
		return true;
	}
	// end

	/*
	 * by ayesha for Error Message @03Sep2023@
	 */
	/** Process Message */
	protected String m_processMsg = null;

	/**
	 * Get Process Message
	 * 
	 * @return clear text error message
	 */
	public String getProcessMsg() {
		return m_processMsg;
	} // getProcessMsg

	// end

	/** Column name HR_Employee_Group */
	public static final String COLUMNNAME_HR_Employee_Group = "HR_Employee_Group";

	public void setHR_Employee_Group(String HR_Employee_Group) {

		if (HR_Employee_Group == null || HR_Employee_Group.equals("MT") || HR_Employee_Group.equals("NM"))
			;
		else
			throw new IllegalArgumentException(
					"HR_Employee_Group Invalid value - " + HR_Employee_Group + " - Reference_ID=1000021 - MT - NM");
		if (HR_Employee_Group != null && HR_Employee_Group.length() > 2) {
			log.warning("Length > 2 - truncated");
			HR_Employee_Group = HR_Employee_Group.substring(0, 2);
		}
		set_Value(COLUMNNAME_HR_Employee_Group, HR_Employee_Group);
	}

	/**
	 * Get Employee Group.
	 * 
	 * @return Employee Group
	 */
	public String getHR_Employee_Group() {
		return (String) get_Value(COLUMNNAME_HR_Employee_Group);
	}
}
