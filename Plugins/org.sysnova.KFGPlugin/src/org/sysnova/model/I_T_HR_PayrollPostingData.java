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
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_HR_PayrollPostingData
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
@SuppressWarnings("all")
public interface I_T_HR_PayrollPostingData 
{

    /** TableName=T_HR_PayrollPostingData */
    public static final String Table_Name = "T_HR_PayrollPostingData";

    /** AD_Table_ID=1000364 */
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

    /** Column name C_Charge_ID */
    public static final String COLUMNNAME_C_Charge_ID = "C_Charge_ID";

	/** Set Charge.
	  * Additional document charges
	  */
	public void setC_Charge_ID (int C_Charge_ID);

	/** Get Charge.
	  * Additional document charges
	  */
	public int getC_Charge_ID();

	public org.compiere.model.I_C_Charge getC_Charge() throws RuntimeException;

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

    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

    /** Column name HR_Employee_Function_ID */
    public static final String COLUMNNAME_HR_Employee_Function_ID = "HR_Employee_Function_ID";

	/** Set HR_Employee_Function_ID	  */
	public void setHR_Employee_Function_ID (int HR_Employee_Function_ID);

	/** Get HR_Employee_Function_ID	  */
	public int getHR_Employee_Function_ID();

	//public I_HR_Employee_Function getHR_Employee_Function() throws RuntimeException;

    /** Column name HR_Employee_FunctionLine_ID */
    public static final String COLUMNNAME_HR_Employee_FunctionLine_ID = "HR_Employee_FunctionLine_ID";

	/** Set HR_Employee_FunctionLine	  */
	public void setHR_Employee_FunctionLine_ID (int HR_Employee_FunctionLine_ID);

	/** Get HR_Employee_FunctionLine	  */
	public int getHR_Employee_FunctionLine_ID();

	//public I_HR_Employee_FunctionLine getHR_Employee_FunctionLine() throws RuntimeException;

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

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name T_HR_PayrollPostingData_ID */
    public static final String COLUMNNAME_T_HR_PayrollPostingData_ID = "T_HR_PayrollPostingData_ID";

	/** Set Payroll Posting Data	  */
	public void setT_HR_PayrollPostingData_ID (int T_HR_PayrollPostingData_ID);

	/** Get Payroll Posting Data	  */
	public int getT_HR_PayrollPostingData_ID();

    /** Column name T_HR_PayrollPostingData_UU */
    public static final String COLUMNNAME_T_HR_PayrollPostingData_UU = "T_HR_PayrollPostingData_UU";

	/** Set T_HR_PayrollPostingData_UU	  */
	public void setT_HR_PayrollPostingData_UU (String T_HR_PayrollPostingData_UU);

	/** Get T_HR_PayrollPostingData_UU	  */
	public String getT_HR_PayrollPostingData_UU();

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

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();
	
    /** Column name HR_Period_ID */
    public static final String COLUMNNAME_HR_Period_ID = "HR_Period_ID";

	/** Set HR Period.
	  */
	public void setHR_Period_ID (int HR_Period_ID);

	/** Get HR Period.
	  */
	public int getHR_Period_ID();
	
    /** Column name C_BankAccount_ID */
    public static final String COLUMNNAME_C_BankAccount_ID = "C_BankAccount_ID";

	/** Set HR C_BankAccount_ID.
	  */
	public void setC_BankAccount_ID (int C_BankAccount_ID);

	/** Get HR C_BankAccount_ID.
	  */
	public int getC_BankAccount_ID();
	
    /** Column name Account_ID */
    public static final String COLUMNNAME_Account_ID = "Account_ID";

	/** Set Account.
	  * Account used
	  */
	public void setAccount_ID (int Account_ID);

	/** Get Account.
	  * Account used
	  */
	public int getAccount_ID();
	
	 /** Column name charge_amt */
    public static final String COLUMNNAME_charge_amt = "charge_amt";

	/** Set Charge Amount	  */
	public void setcharge_amt (BigDecimal charge_amt);

	/** Get Charge Amount	  */
	public BigDecimal getcharge_amt();

    /** Column name charge_percent */
    public static final String COLUMNNAME_charge_percent = "charge_percent";

	/** Set Charge Percent	  */
	public void setcharge_percent (BigDecimal charge_percent);

	/** Get Charge Percent	  */
	public BigDecimal getcharge_percent();
	
	/** Column name payroll_payType */
    public static final String COLUMNNAME_payroll_payType = "payroll_payType";

	/** Set Payroll Payment Type	  */
	public void setpayroll_payType (String payroll_payType);

	/** Get Payroll Payment Type	  */
	public String getpayroll_payType();

}
