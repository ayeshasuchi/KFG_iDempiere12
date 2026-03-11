/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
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
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for I_HR_Employee
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_I_HR_Employee extends PO implements I_I_HR_Employee, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_I_HR_Employee (Properties ctx, int I_HR_Employee_ID, String trxName)
    {
      super (ctx, I_HR_Employee_ID, trxName);
      /** if (I_HR_Employee_ID == 0)
        {
			setI_HR_Employee_ID (0);
        } */
    }

    /** Load Constructor */
    public X_I_HR_Employee (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org 
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuffer sb = new StringBuffer ("X_I_HR_Employee[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Absent.
		@param Absent Absent	  */
	public void setAbsent (BigDecimal Absent)
	{
		set_Value (COLUMNNAME_Absent, Absent);
	}

	/** Get Absent.
		@return Absent	  */
	public BigDecimal getAbsent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Absent);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set ActualBill.
		@param ActualBill ActualBill	  */
	public void setActualBill (BigDecimal ActualBill)
	{
		set_Value (COLUMNNAME_ActualBill, ActualBill);
	}

	/** Get ActualBill.
		@return ActualBill	  */
	public BigDecimal getActualBill () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ActualBill);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Amount.
		@param Amount 
		Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_C_BPartner getC_BPartner() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_BPartner.Table_Name);
        I_C_BPartner result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_BPartner)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_BPartner_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Business Partner .
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Department.
		@param Department Department	  */
	public void setDepartment (String Department)
	{

		if (Department != null && Department.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Department = Department.substring(0, 40);
		}
		set_Value (COLUMNNAME_Department, Department);
	}

	/** Get Department.
		@return Department	  */
	public String getDepartment () 
	{
		return (String)get_Value(COLUMNNAME_Department);
	}

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{

		if (Description != null && Description.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			Description = Description.substring(0, 255);
		}
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set Designation.
		@param Designation Designation	  */
	public void setDesignation (String Designation)
	{

		if (Designation != null && Designation.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			Designation = Designation.substring(0, 60);
		}
		set_Value (COLUMNNAME_Designation, Designation);
	}

	/** Get Designation.
		@return Designation	  */
	public String getDesignation () 
	{
		return (String)get_Value(COLUMNNAME_Designation);
	}

	public org.eevolution.model.I_HR_Concept getHR_Concept() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Concept.Table_Name);
        org.eevolution.model.I_HR_Concept result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Concept)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Concept_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Concept.
		@param HR_Concept_ID Payroll Concept	  */
	public void setHR_Concept_ID (int HR_Concept_ID)
	{
		if (HR_Concept_ID < 1) 
			set_Value (COLUMNNAME_HR_Concept_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Concept_ID, Integer.valueOf(HR_Concept_ID));
	}

	/** Get Payroll Concept.
		@return Payroll Concept	  */
	public int getHR_Concept_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Concept_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Department getHR_Department() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Department.Table_Name);
        org.eevolution.model.I_HR_Department result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Department)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Department_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Department.
		@param HR_Department_ID Payroll Department	  */
	public void setHR_Department_ID (int HR_Department_ID)
	{
		if (HR_Department_ID < 1) 
			set_Value (COLUMNNAME_HR_Department_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Department_ID, Integer.valueOf(HR_Department_ID));
	}

	/** Get Payroll Department.
		@return Payroll Department	  */
	public int getHR_Department_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Department_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** HR_Employee_Group AD_Reference_ID=1000021 */
	public static final int HR_EMPLOYEE_GROUP_AD_Reference_ID=1000021;
	/** Management = MT */
	public static final String HR_EMPLOYEE_GROUP_Management = "MT";
	/** NonManagement = NM */
	public static final String HR_EMPLOYEE_GROUP_NonManagement = "NM";
	/** Set Employee Group.
		@param HR_Employee_Group Employee Group	  */
	public void setHR_Employee_Group (String HR_Employee_Group)
	{

		if (HR_Employee_Group == null || HR_Employee_Group.equals("MT") || HR_Employee_Group.equals("NM")); else throw new IllegalArgumentException ("HR_Employee_Group Invalid value - " + HR_Employee_Group + " - Reference_ID=1000021 - MT - NM");
		if (HR_Employee_Group != null && HR_Employee_Group.length() > 2)
		{
			log.warning("Length > 2 - truncated");
			HR_Employee_Group = HR_Employee_Group.substring(0, 2);
		}
		set_Value (COLUMNNAME_HR_Employee_Group, HR_Employee_Group);
	}

	/** Get Employee Group.
		@return Employee Group	  */
	public String getHR_Employee_Group () 
	{
		return (String)get_Value(COLUMNNAME_HR_Employee_Group);
	}

	/** HR_Employee_ID AD_Reference_ID=1000003 */
	public static final int HR_EMPLOYEE_ID_AD_Reference_ID=1000003;
	/** Set Payroll Employee.
		@param HR_Employee_ID Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}

	/** Get Payroll Employee.
		@return Payroll Employee	  */
	public int getHR_Employee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Job.Table_Name);
        org.eevolution.model.I_HR_Job result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Job)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Job_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Job.
		@param HR_Job_ID Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID)
	{
		if (HR_Job_ID < 1) 
			set_Value (COLUMNNAME_HR_Job_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Job_ID, Integer.valueOf(HR_Job_ID));
	}

	/** Get Payroll Job.
		@return Payroll Job	  */
	public int getHR_Job_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Job_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_List getHR_List() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_List.Table_Name);
        org.eevolution.model.I_HR_List result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_List)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_List_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll List.
		@param HR_List_ID Payroll List	  */
	public void setHR_List_ID (int HR_List_ID)
	{
		if (HR_List_ID < 1) 
			set_Value (COLUMNNAME_HR_List_ID, null);
		else 
			set_Value (COLUMNNAME_HR_List_ID, Integer.valueOf(HR_List_ID));
	}

	/** Get Payroll List.
		@return Payroll List	  */
	public int getHR_List_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_List_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Import Error Message.
		@param I_ErrorMsg 
		Messages generated from import process
	  */
	public void setI_ErrorMsg (String I_ErrorMsg)
	{

		if (I_ErrorMsg != null && I_ErrorMsg.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			I_ErrorMsg = I_ErrorMsg.substring(0, 255);
		}
		set_Value (COLUMNNAME_I_ErrorMsg, I_ErrorMsg);
	}

	/** Get Import Error Message.
		@return Messages generated from import process
	  */
	public String getI_ErrorMsg () 
	{
		return (String)get_Value(COLUMNNAME_I_ErrorMsg);
	}

	/** Set Import Payroll Employee.
		@param I_HR_Employee_ID Import Payroll Employee	  */
	public void setI_HR_Employee_ID (int I_HR_Employee_ID)
	{
		if (I_HR_Employee_ID < 1)
			 throw new IllegalArgumentException ("I_HR_Employee_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_I_HR_Employee_ID, Integer.valueOf(I_HR_Employee_ID));
	}

	/** Get Import Payroll Employee.
		@return Import Payroll Employee	  */
	public int getI_HR_Employee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_I_HR_Employee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Imported.
		@param I_IsImported 
		Has this import been processed
	  */
	public void setI_IsImported (boolean I_IsImported)
	{
		set_Value (COLUMNNAME_I_IsImported, Boolean.valueOf(I_IsImported));
	}

	/** Get Imported.
		@return Has this import been processed
	  */
	public boolean isI_IsImported () 
	{
		Object oo = get_Value(COLUMNNAME_I_IsImported);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** ImportType AD_Reference_ID=1000027 */
	public static final int IMPORTTYPE_AD_Reference_ID=1000027;
	/** Add New Employee = ANE */
	public static final String IMPORTTYPE_AddNewEmployee = "ANE";
	/** Update Existing Employee = UEE */
	public static final String IMPORTTYPE_UpdateExistingEmployee = "UEE";
	/** Set Payroll Import Type.
		@param ImportType Payroll Import Type	  */
	public void setImportType (String ImportType)
	{

		if (ImportType == null || ImportType.equals("ANE") || ImportType.equals("UEE")); else throw new IllegalArgumentException ("ImportType Invalid value - " + ImportType + " - Reference_ID=1000027 - ANE - UEE");
		if (ImportType != null && ImportType.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			ImportType = ImportType.substring(0, 3);
		}
		set_Value (COLUMNNAME_ImportType, ImportType);
	}

	/** Get Payroll Import Type.
		@return Payroll Import Type	  */
	public String getImportType () 
	{
		return (String)get_Value(COLUMNNAME_ImportType);
	}

	/** Set MobileLimit.
		@param MobileLimit MobileLimit	  */
	public void setMobileLimit (BigDecimal MobileLimit)
	{
		set_Value (COLUMNNAME_MobileLimit, MobileLimit);
	}

	/** Get MobileLimit.
		@return MobileLimit	  */
	public BigDecimal getMobileLimit () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MobileLimit);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{

		if (Name != null && Name.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			Name = Name.substring(0, 60);
		}
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

	/** Set Processed.
		@param Processed 
		The document has been processed
	  */
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed () 
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Process Now.
		@param Processing Process Now	  */
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Process Now.
		@return Process Now	  */
	public boolean isProcessing () 
	{
		Object oo = get_Value(COLUMNNAME_Processing);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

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

	/** Set Start Date.
		@param StartDate 
		First effective day (inclusive)
	  */
	public void setStartDate (Timestamp StartDate)
	{
		set_Value (COLUMNNAME_StartDate, StartDate);
	}

	/** Get Start Date.
		@return First effective day (inclusive)
	  */
	public Timestamp getStartDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_StartDate);
	}

	/** Status AD_Reference_ID=1000005 */
	public static final int STATUS_AD_Reference_ID=1000005;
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
	/** Set Status.
		@param Status 
		Status of the currently running check
	  */
	public void setStatus (String Status)
	{

		if (Status == null || Status.equals("IP") || Status.equals("PT") || Status.equals("TR") || Status.equals("SP") || Status.equals("TM") || Status.equals("CT") || Status.equals("TN") || Status.equals("RN")); else throw new IllegalArgumentException ("Status Invalid value - " + Status + " - Reference_ID=1000005 - IP - PT - TR - SP - TM - CT - TN - RN");
		if (Status != null && Status.length() > 2)
		{
			log.warning("Length > 2 - truncated");
			Status = Status.substring(0, 2);
		}
		set_Value (COLUMNNAME_Status, Status);
	}

	/** Get Status.
		@return Status of the currently running check
	  */
	public String getStatus () 
	{
		return (String)get_Value(COLUMNNAME_Status);
	}

	/** Set Valid from.
		@param ValidFrom 
		Valid from including this date (first day)
	  */
	public void setValidFrom (Timestamp ValidFrom)
	{
		set_Value (COLUMNNAME_ValidFrom, ValidFrom);
	}

	/** Get Valid from.
		@return Valid from including this date (first day)
	  */
	public Timestamp getValidFrom () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ValidFrom);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{

		if (Value != null && Value.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
		}
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
}