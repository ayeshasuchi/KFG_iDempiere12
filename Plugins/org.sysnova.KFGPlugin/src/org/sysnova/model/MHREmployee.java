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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.compiere.model.MBPartner;
import org.compiere.model.MTable;
import org.compiere.model.Query;
import org.compiere.util.CCache;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Employee;
import org.eevolution.model.X_HR_Period;
import org.sysnova.process.KFG_IncrementCalculation_Testing;

/**
 * HR Employee Model
 *
 * @author Victor Perez
 * @author Cristina Ghita, www.arhipac.ro
 */
public class MHREmployee extends X_HR_Employee // --
{
	private static final long serialVersionUID = 1L;

	public static MHREmployee get(Properties ctx, int HR_Employee_ID) {
		if (HR_Employee_ID <= 0)
			return null;
		//
		MHREmployee employee = s_cache.get(HR_Employee_ID);
		if (employee != null)
			return employee;
		//
		employee = new MHREmployee(ctx, HR_Employee_ID, null);
		if (employee.get_ID() != HR_Employee_ID) {
			employee = null;
		} else {
			s_cache.put(HR_Employee_ID, employee);
		}
		return employee;
	}

	/**
	 * Get Employees of Process
	 * 
	 * @param p HR Process
	 * @return Array of Business Partners
	 */
	public static MBPartner[] getEmployees(MHRProcess p) {
		List<Object> params = new ArrayList<Object>();
		StringBuffer whereClause = new StringBuffer();

		whereClause.append(" EXISTS (SELECT 1 FROM HR_Employee e WHERE e.C_BPartner_ID = C_BPartner.C_BPartner_ID ");

		/**
		 * Asad August 30, 2009
		 */
//		whereClause.append(" EXISTS (SELECT 1 FROM HR_Employee e WHERE e.C_BPartner_ID = C_BPartner.C_BPartner_ID AND e.AD_Org_ID IN (0,"+p.getHR_Payroll_ID()+")");

		// Just active employee
		whereClause.append(" AND e.IsActive='Y' ");
		// params.add('Y');

		if (p.getHR_Payroll_ID() != 0 && p.getHR_Period_ID() != 0) // this payroll not content periods, NOT IS a Regular
																	// Payroll > ogi-cd 28Nov2007
		{
			// whereClause.append(" AND (e.HR_Payroll_ID IS NULL OR e.HR_Payroll_ID=?) " );
			// //disabled by Masud@sysnova 27-Jul-2011
			whereClause.append(" AND (e.HR_Payroll_ID=?) "); // Masud@sysnova 27-Jul-2011
			params.add(p.getHR_Payroll_ID());
		}

		if (p.getHR_Period_ID() != 0) {
			whereClause.append(" AND e.StartDate <=? ");
			params.add(new X_HR_Period(p.getCtx(), p.getHR_Period_ID(), p.get_TrxName()).getEndDate()); // Masud@Sysnova
																										// p.get_TrxName()
																										// /null
		} else {
			whereClause.append(" AND e.StartDate <=? ");
			params.add(p.getDateAcct());
		}

		if (p.getHR_Department_ID() != 0) // Selected Department
		{
			whereClause.append(" AND e.HR_Department_ID =? ");
			params.add(p.getHR_Department_ID());
		}
		/**
		 * Asad @ Sysnova 25 October,2009 Employee can be terminated/resigned/suspended.
		 * But his record will not be deleted from the database. So the
		 * Terminated/Resigned employee should not come in the payroll. TM = Terminated,
		 * RN = Resigned
		 */
		// whereClause.append(" AND e.Status NOT IN ('TM','RN') ");

		/**
		 * Asad modification ends.
		 */
		whereClause.append(" ) "); // end select from HR_Employee

		if (p.getC_BPartner_ID() != 0) // Selected Employee
		{
			whereClause.append(" AND C_BPartner_ID =? ");
			params.add(p.getC_BPartner_ID());
		}

		/*
		 * //disabled by Asad List<MBPartner> list = new Query(p.getCtx(),
		 * MBPartner.Table_Name, whereClause.toString(), p.get_TrxName())
		 * //.setParameters(params) .setOnlyActiveRecords(true)
		 * //.setOrderBy(COLUMNNAME_Name) .list();
		 * 
		 * 
		 * List<MBPartner> list = new
		 * Query(MTable.get(p.getCtx(),p.get_TableName()),"1=1",p.get_TrxName()).list();
		 * 
		 * return list.toArray(new MBPartner[list.size()]);
		 */

		// Asad @ Sysnova on 20-07-2009. Alternate code.
		MTable table = new MTable(p.getCtx(), MBPartner.Table_ID, p.get_TrxName()); // Masud@Sysnova p.get_TrxName()
		String where = whereClause.toString();
		List<MBPartner> list = new Query(table, where, p.get_TrxName()).setParameters(params).list();

		return list.toArray(new MBPartner[list.size()]);

	} // getEmployees

	public static MHREmployee getActiveEmployee(Properties ctx, int C_BPartner_ID, String trxName) {
		// disable by Asad
		/*
		 * return new Query(ctx, Table_Name, COLUMNNAME_C_BPartner_ID+"=?", trxName)
		 * .setOnlyActiveRecords(true) .setParameters(new Object[]{C_BPartner_ID});
		 * //.setOrderBy(COLUMNNAME_HR_Employee_ID+" DESC") // just in case...
		 * //.first();
		 */

		// Asad @ Sysnova on 20-07-2009. Alternate code.
		MTable table = new MTable(ctx, Table_ID, trxName);
		String whereClause = "IsActive='Y' AND C_BPartner_ID =" + C_BPartner_ID;
		List<MHREmployee> list = new Query(table, whereClause, trxName).list(); // .setOrderBy("HR_Employee_ID DESC")
		return list.get(0);

	}

	/** Cache */
	private static CCache<Integer, MHREmployee> s_cache = new CCache<Integer, MHREmployee>(Table_Name, 1000);

	/**************************************************************************
	 * Invoice Line Constructor
	 * 
	 * @param ctx            context
	 * @param HR_Employee_ID ID Employee
	 * @param trxName        transaction name
	 */
	public MHREmployee(Properties ctx, int HR_Employee_ID, String trxName) // --
	{
		super(ctx, HR_Employee_ID, trxName);
		if (HR_Employee_ID == 0) {
			setClientOrg(Env.getAD_Client_ID(Env.getCtx()), Env.getAD_Org_ID(Env.getCtx()));
		}
	} // MHREmployee

	/**
	 * Load Constructor
	 * 
	 * @param ctx context
	 * @param rs  result set record
	 */
	public MHREmployee(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	} // MHREmployee

	/*
	 * Asad @ Sysnova, 25 August,2009 The following method expected to call before
	 * and after save. It should be used to update the name.
	 */
	protected boolean beforeSave(boolean newRecord) {
		// Client / Organization Check
		if (getAD_Org_ID() == 0) {
		}
		if (getAD_Client_ID() == 0) {
		}
		/// shyamal on: 27-02-2022 : set bp value as emp value before save the data
		MBPartner bp = new MBPartner(Env.getCtx(), getC_BPartner_ID(), get_TrxName());
		setValue(bp.getValue());
		// end

		return true;
	} // beforeSave

	/*
	 * This will be called if save() is used. But I use saveEx() method which does
	 * not call the before save and after save
	 */
	protected boolean afterSave(boolean newRecord, boolean success) {
		MBPartner bp = new MBPartner(Env.getCtx(), getC_BPartner_ID(), get_TrxName());
		MHREmployee e = new MHREmployee(Env.getCtx(), getHR_Employee_ID(), get_TrxName());
		e.setName(bp.getName());
		e.setValue(bp.getValue());
		e.save();
		return true;
	} // afterSave

	// debo added code

	public static MBPartner[] getEmployees(KFG_IncrementCalculation_Testing incrementCalculation_Testing) {
		// TODO Auto-generated method stub
		List<Object> params = new ArrayList<Object>();
		StringBuffer whereClause = new StringBuffer();

		whereClause.append(" EXISTS (SELECT 1 FROM HR_Employee e WHERE e.C_BPartner_ID = C_BPartner.C_BPartner_ID ");

		whereClause.append(" AND e.IsActive='Y' ");
		// params.add('Y');

		if (incrementCalculation_Testing.getHR_Payroll_ID() != 0 && incrementCalculation_Testing.getHR_Period_ID() != 0) // this
																															// payroll
																															// not
																															// content
																															// periods,
																															// NOT
																															// IS
																															// a
																															// Regular
																															// Payroll
																															// >
																															// ogi-cd
																															// 28Nov2007
		{
			// whereClause.append(" AND (e.HR_Payroll_ID IS NULL OR e.HR_Payroll_ID=?) " );
			whereClause.append(" AND (e.HR_Payroll_ID=?) "); // Masud@Sysnova 31-07-2011
			params.add(incrementCalculation_Testing.getHR_Payroll_ID());
		}

		if (incrementCalculation_Testing.getHR_Period_ID() != 0) {
			whereClause.append(" AND e.StartDate <=? ");
			params.add(new X_HR_Period(incrementCalculation_Testing.getCtx(),
					incrementCalculation_Testing.getHR_Period_ID(), null).getEndDate());
		} else {
			whereClause.append(" AND e.StartDate <=? ");
			params.add(incrementCalculation_Testing.getDateAcct());
		}

		if (incrementCalculation_Testing.getHR_Department_ID() != 0) // Selected Department
		{
			whereClause.append(" AND e.HR_Department_ID =? ");
			params.add(incrementCalculation_Testing.getHR_Department_ID());
		}

		whereClause.append(" ) "); // end select from HR_Employee

		if (incrementCalculation_Testing.getC_BPartner_ID() != 0) // Selected Employee
		{
			whereClause.append(" AND C_BPartner_ID =? ");
			params.add(incrementCalculation_Testing.getC_BPartner_ID());
		}

		String trxName = incrementCalculation_Testing.get_TrxName();
		MTable table = new MTable(incrementCalculation_Testing.getCtx(), MBPartner.Table_ID, trxName);
		String where = whereClause.toString();
		List<MBPartner> list = new Query(table, where, trxName).setParameters(params).list();

		return list.toArray(new MBPartner[list.size()]);
	}

	//
	/** Management = MT */
	public static final String HR_EMPLOYEE_GROUP_Management = "MT";
	/** NonManagement = NM */
	public static final String HR_EMPLOYEE_GROUP_NonManagement = "NM";

	public static final String COLUMNNAME_Value = "Value";

	/**
	 * Set Search Key.
	 * 
	 * @param Value Search key for the record in the format required - must be
	 *              unique
	 */
	public void setValue(String Value) {

		if (Value != null && Value.length() > 40) {
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
		}
		set_Value(COLUMNNAME_Value, Value);
	}

	/**
	 * Get Search Key.
	 * 
	 * @return Search key for the record in the format required - must be unique
	 */
	public String getValue() {
		return (String) get_Value(COLUMNNAME_Value);
	}

	//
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

	public static final String COLUMNNAME_MobileLimit = "MobileLimit";

	/**
	 * Set MobileLimit.
	 * 
	 * @param MobileLimit MobileLimit
	 */
	public void setMobileLimit(BigDecimal MobileLimit) {
		set_Value(COLUMNNAME_MobileLimit, MobileLimit);
	}

	/**
	 * Get MobileLimit.
	 * 
	 * @return MobileLimit
	 */
	public BigDecimal getMobileLimit() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_MobileLimit);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	// shyamal on 04-01-2022
	public static final String COLUMNNAME_HR_Employee_FunctionLine_ID = "HR_Employee_FunctionLine_ID";

	public void setHR_Employee_FunctionLine_ID(int HR_Employee_FunctionLine_ID) {
		if (HR_Employee_FunctionLine_ID < 1)
			set_Value(COLUMNNAME_HR_Employee_FunctionLine_ID, null);
		else
			set_Value(COLUMNNAME_HR_Employee_FunctionLine_ID, Integer.valueOf(HR_Employee_FunctionLine_ID));

	}

	public int getHR_Employee_FunctionLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_Employee_FunctionLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public static final String COLUMNNAME_Status = "Status";

	/** Status AD_Reference_ID=1000005 */
	public static final int STATUS_AD_Reference_ID = 1000005;
	/** Probation = IP */
	public static final String STATUS_Probation = "IP";
	/** Permanent = PT */
	public static final String STATUS_Permanent = "PT";
	/** Temporary = TR */
	public static final String STATUS_Temporary = "TR";
	/** Suspended = SP */
	public static final String STATUS_Suspended = "SP";
	/** Terminated = TM */
	public static final String STATUS_Terminated = "TM";
	/** Consultant = CT */
	public static final String STATUS_Consultant = "CT";
	/** Trainee = TN */
	public static final String STATUS_Trainee = "TN";
	/** Resigned = RN */
	public static final String STATUS_Resigned = "RN";
	/** Dismissed = DM */
	public static final String STATUS_Dismissed = "DM";
	/** Discharge = DC */
	public static final String STATUS_Discharge = "DC";
	/** Death = DH */
	public static final String STATUS_Death = "DH";
	/** Retrenchment = RE */
	public static final String STATUS_Retrenchment = "RE";
	/** Removal = RM */
	public static final String STATUS_Removal = "RM";
	/** Retirement = RT */
	public static final String STATUS_Retirement = "RT";

	/**
	 * Set Status.
	 * 
	 * @param Status Status of the currently running check
	 */
	public void setStatus(String Status) {

		if (Status == null || Status.equals("IP") || Status.equals("PT") || Status.equals("TR") || Status.equals("SP")
				|| Status.equals("TM") || Status.equals("CT") || Status.equals("TN") || Status.equals("RN")
				|| Status.equals("DM") || Status.equals("DC") || Status.equals("DH") || Status.equals("RE")
				|| Status.equals("RM") || Status.equals("RT"))
			;
		else
			throw new IllegalArgumentException("Status Invalid value - " + Status
					+ " - Reference_ID=1000005 - IP - PT - TR - SP - TM - CT - TN - RN - DM - DC - DH - RE - RM - RT");
		if (Status != null && Status.length() > 2) {
			log.warning("Length > 2 - truncated");
			Status = Status.substring(0, 2);
		}
		set_Value(COLUMNNAME_Status, Status);
	}

	/**
	 * Get Status.
	 * 
	 * @return Status of the currently running check
	 */
	public String getStatus() {
		return (String) get_Value(COLUMNNAME_Status);
	}
 
	public static final String COLUMNNAME_Sex = "Sex";
	/** Sex AD_Reference_ID=1000011 */
	public static final int SEX_AD_Reference_ID=1000011;
	/** Male = M */
	public static final String SEX_Male = "M";
	/** Female = F */
	public static final String SEX_Female = "F";
	/** Set Employee Sex.
		@param Sex 
		Employee Sex
	  */
	public void setSex (String Sex)
	{

		if (Sex == null || Sex.equals("M") || Sex.equals("F")); else throw new IllegalArgumentException ("Sex Invalid value - " + Sex + " - Reference_ID=1000011 - M - F");
		if (Sex != null && Sex.length() > 1)
		{
			log.warning("Length > 1 - truncated");
			Sex = Sex.substring(0, 1);
		}
		set_Value (COLUMNNAME_Sex, Sex);
	}

	/** Get Employee Sex.
		@return Employee Sex
	  */
	public String getSex () 
	{
		return (String)get_Value(COLUMNNAME_Sex);
	}

}
// MHREmployee
