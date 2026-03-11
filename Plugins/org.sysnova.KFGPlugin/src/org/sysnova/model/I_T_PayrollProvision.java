/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_PayrollProvision
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_PayrollProvision 
{

    /** TableName=T_PayrollProvision */
    public static final String Table_Name = "T_PayrollProvision";

    /** AD_Table_ID=1000362 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Client.
	  * Client/Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within client
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within client
	  */
	public int getAD_Org_ID();

    /** Column name Amount */
    public static final String COLUMNNAME_Amount = "Amount";

	/** Set Amount.
	  * Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount);

	/** Get Amount.
	  * Amount in a defined currency
	  */
	public BigDecimal getAmount();

    /** Column name basic_salary */
    public static final String COLUMNNAME_basic_salary = "basic_salary";

	/** Set basic_salary	  */
	public void setbasic_salary (BigDecimal basic_salary);

	/** Get basic_salary	  */
	public BigDecimal getbasic_salary();

    /** Column name C_BPartner_ID */
    public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";

	/** Set Business Partner .
	  * Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID);

	/** Get Business Partner .
	  * Identifies a Business Partner
	  */
	public int getC_BPartner_ID();

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException;

    /** Column name C_Period_ID */
    public static final String COLUMNNAME_C_Period_ID = "C_Period_ID";

	/** Set Period.
	  * Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID);

	/** Get Period.
	  * Period of the Calendar
	  */
	public int getC_Period_ID();

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException;

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

    /** Column name emp_group */
    public static final String COLUMNNAME_emp_group = "emp_group";

	/** Set emp_group	  */
	public void setemp_group (String emp_group);

	/** Get emp_group	  */
	public String getemp_group();

    /** Column name HR_Employee_Function_ID */
    public static final String COLUMNNAME_HR_Employee_Function_ID = "HR_Employee_Function_ID";

	/** Set HR_Employee_Function_ID	  */
	public void setHR_Employee_Function_ID (int HR_Employee_Function_ID);

	/** Get HR_Employee_Function_ID	  */
	public int getHR_Employee_Function_ID();

    /** Column name HR_Employee_FunctionLine_ID */
    public static final String COLUMNNAME_HR_Employee_FunctionLine_ID = "HR_Employee_FunctionLine_ID";

	/** Set HR_Employee_FunctionLine	  */
	public void setHR_Employee_FunctionLine_ID (int HR_Employee_FunctionLine_ID);

	/** Get HR_Employee_FunctionLine	  */
	public int getHR_Employee_FunctionLine_ID();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

    /** Column name HR_Period_ID */
    public static final String COLUMNNAME_HR_Period_ID = "HR_Period_ID";

	/** Set Payroll Period	  */
	public void setHR_Period_ID (int HR_Period_ID);

	/** Get Payroll Period	  */
	public int getHR_Period_ID();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name provision_type */
    public static final String COLUMNNAME_provision_type = "provision_type";

	/** Set provision_type	  */
	public void setprovision_type (String provision_type);

	/** Get provision_type	  */
	public String getprovision_type();

    /** Column name service_days */
    public static final String COLUMNNAME_service_days = "service_days";

	/** Set service_days	  */
	public void setservice_days (int service_days);

	/** Get service_days	  */
	public int getservice_days();

    /** Column name service_year */
    public static final String COLUMNNAME_service_year = "service_year";

	/** Set service_year	  */
	public void setservice_year (int service_year);

	/** Get service_year	  */
	public int getservice_year();

    /** Column name total_gratuity */
    public static final String COLUMNNAME_total_gratuity = "total_gratuity";

	/** Set total_gratuity	  */
	public void settotal_gratuity (BigDecimal total_gratuity);

	/** Get total_gratuity	  */
	public BigDecimal gettotal_gratuity();

    /** Column name total_gratuity_table */
    public static final String COLUMNNAME_total_gratuity_table = "total_gratuity_table";

	/** Set total_gratuity_table	  */
	public void settotal_gratuity_table (BigDecimal total_gratuity_table);

	/** Get total_gratuity_table	  */
	public BigDecimal gettotal_gratuity_table();

    /** Column name total_provisioned_gratuity */
    public static final String COLUMNNAME_total_provisioned_gratuity = "total_provisioned_gratuity";

	/** Set total_provisioned_gratuity	  */
	public void settotal_provisioned_gratuity (BigDecimal total_provisioned_gratuity);

	/** Get total_provisioned_gratuity	  */
	public BigDecimal gettotal_provisioned_gratuity();

    /** Column name T_PayrollProvision_ID */
    public static final String COLUMNNAME_T_PayrollProvision_ID = "T_PayrollProvision_ID";

	/** Set T_PayrollProvision	  */
	public void setT_PayrollProvision_ID (int T_PayrollProvision_ID);

	/** Get T_PayrollProvision	  */
	public int getT_PayrollProvision_ID();

    /** Column name T_PayrollProvision_UU */
    public static final String COLUMNNAME_T_PayrollProvision_UU = "T_PayrollProvision_UU";

	/** Set T_PayrollProvision_UU	  */
	public void setT_PayrollProvision_UU (String T_PayrollProvision_UU);

	/** Get T_PayrollProvision_UU	  */
	public String getT_PayrollProvision_UU();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();
}
