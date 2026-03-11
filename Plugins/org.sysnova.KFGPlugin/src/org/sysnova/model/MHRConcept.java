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

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.compiere.model.MBPartner;
import org.compiere.model.MTable;
import org.compiere.model.Query;
import org.compiere.util.CCache;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;
import org.eevolution.model.X_HR_Concept;

/**
 * Payroll Concept for HRayroll Module
 * 
 * @author Oscar Gómez Islas
 * @version $Id: HRPayroll.java,v 1.0 2005/10/05 ogomezi
 * 
 * @author Cristina Ghita, www.arhipac.ro
 */
public class MHRConcept extends X_HR_Concept {
	private static final long serialVersionUID = 1L;

	public static MHRConcept get(Properties ctx, int HR_Concept_ID) {
		if (HR_Concept_ID <= 0)
			return null;
		//
		MHRConcept concept = s_cache.get(HR_Concept_ID);
		if (concept != null)
			return concept;
		//
		concept = new MHRConcept(ctx, HR_Concept_ID, null);
		if (concept.get_ID() != HR_Concept_ID) {
			concept = null;
		} else {
			s_cache.put(HR_Concept_ID, concept);
		}
		return concept;
	}

	/** Cache */
	private static CCache<Integer, MHRConcept> s_cache = new CCache<Integer, MHRConcept>(Table_Name, 100);

	/**
	 * Standard Constructor
	 * 
	 * @param ctx           context
	 * @param HR_Concept_ID
	 * @param trxName
	 */
	public MHRConcept(Properties ctx, int HR_Concept_ID, String trxName) {
		super(ctx, HR_Concept_ID, trxName);
		if (HR_Concept_ID == 0) {
			setValue("");
			setName("");
			setDescription("");
			setIsEmployee(false);
			setIsPrinted(false);
			setHR_Payroll_ID(0);
			setHR_Job_ID(0);
			setHR_Department_ID(0);
		}
	} // HRConcept

	/**
	 * Load Constructor
	 * 
	 * @param ctx     context
	 * @param rs      result set
	 * @param trxName
	 */
	public MHRConcept(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * Get Employee's of Payroll Type
	 * 
	 * @param payroll_id    Payroll ID
	 * @param department_id Department ID
	 * @param employee_id   Employee_ID
	 * @param sqlwhere      Clause SQLWhere
	 * @return lines
	 */
	public static MHRConcept[] getConcepts(int payroll_id, int department_id, int employee_id, String sqlWhere) {
		Properties ctx = Env.getCtx();
		List<Object> params = new ArrayList<Object>();
		StringBuffer whereClause = new StringBuffer();

		whereClause.append("IsActive='Y' AND AD_Client_ID=?");
		params.add(Env.getAD_Client_ID(Env.getCtx()));

		whereClause.append(" AND EXISTS (SELECT 1 FROM HR_Attribute a WHERE a.HR_Concept_ID=HR_Concept.HR_Concept_ID ")
				.append(" AND (a.HR_Payroll_ID=? OR a.HR_Payroll_ID IS NULL) )");
		params.add(payroll_id);

		if (department_id != 0) {
			whereClause.append(" AND HR_Concept.HR_Department_ID=?");
			params.add(department_id);
		}

		if (Util.isEmpty(sqlWhere)) {
			whereClause.append(sqlWhere);
		}
		// disble by Asad
		// Adempiere343 Query = Query(MTable table, String whereClause, String trxName);

		/*
		 * Original Code List<MHRConcept> list = new Query(ctx, Table_Name,
		 * whereClause.toString(), null) .setParameters(params)
		 * .setOrderBy(COLUMNNAME_Value) .list(); return list.toArray(new
		 * MHRConcept[list.size()]);
		 */
		// String trxName = null;
		MTable table = new MTable(ctx, Table_ID, null);
		String where = whereClause.toString();
		List<MHRConcept> list = new Query(table, where, null).setParameters(params).list();

		return list.toArray(new MHRConcept[list.size()]);

	} // getConcept

	public int getConceptAccountCR() {
		String sql = " HR_Expense_Acct FROM HR_Concept c "
				+ " INNER JOIN HR_Concept_Acct ca ON (c.HR_Concept_ID=ca.HR_Concept_ID)" + " WHERE c.HR_Concept_ID "
				+ getHR_Concept_ID();
		int result = DB.getSQLValue("ConceptCR", sql);
		if (result > 0)
			return result;
		return 0;
	}

	public int getConceptAccountDR() {
		String sql = " HR_Revenue_Acct FROM HR_Concept c "
				+ " INNER JOIN HR_Concept_Acct ca ON (c.HR_Concept_ID=ca.HR_Concept_ID)" + " WHERE c.HR_Concept_ID "
				+ getHR_Concept_ID();
		int result = DB.getSQLValue("ConceptCR", sql);
		if (result > 0)
			return result;
		return 0;
	}

	/*
	 * Asad @ Sysnova. 2 September 2009 This will be called if save() is used. But I
	 * use saveEx() method which does not call the before save and after save
	 */
	protected boolean beforeSave(boolean newRecord) {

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
	 * This will be called if save() is used. But I use saveEx() method which does
	 * not call the before save and after save
	 */
	private void afterSaveSync(String columnName) {

	} // afterSaveSync

	//


	/*
	 * There are many other methods that can be used such way
	 */

	/** HR_Employee_Group AD_Reference_ID=1000021 */
	public static final int HR_EMPLOYEE_GROUP_AD_Reference_ID = 1000021;
	/** Management = MT */
	public static final String HR_EMPLOYEE_GROUP_Management = "MT";
	/** NonManagement = NM */
	public static final String HR_EMPLOYEE_GROUP_NonManagement = "NM";

	/**
	 * Set Employee Group.
	 * 
	 * @param HR_Employee_Group Employee Group
	 */
	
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

	/** Mobile = M */
	public static final String TYPE_Mobile = "M";
	/** Loan = L */
	public static final String TYPE_Loan = "L";
	/** Punishment = U */
	public static final String TYPE_Punishment = "U";
	/** Absent = A */
	public static final String TYPE_Absent = "A";
	/** Basic = B */
	public static final String TYPE_Basic = "B";
	/** Percentage Of Basic = P */
	public static final String TYPE_PercentageOfBasic = "P";
	/** Exclude Employee - Amount = X */
	public static final String TYPE_ExcludeEmployee_Amount = "X";
	/** Exclude Employee - Percentage Of Basic = Y */
	public static final String TYPE_ExcludeEmployee_PercentageOfBasic = "Y";
	/** UnauthorizedAbsent = UA */
	public static final String TYPE_UnauthorizedAbsent = "UA";
	/** OtherLeave(Unpaid) = OL */
	public static final String TYPE_OtherLeaveUnpaid = "OL";

} // HRConcept