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
package org.compiere.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_KPIEmployee
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_KPIEmployee extends PO implements I_T_KPIEmployee, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_KPIEmployee (Properties ctx, int T_KPIEmployee_ID, String trxName)
    {
      super (ctx, T_KPIEmployee_ID, trxName);
      /** if (T_KPIEmployee_ID == 0)
        {
			setDateFrom (new Timestamp(System.currentTimeMillis()));
			setDateTo (new Timestamp(System.currentTimeMillis()));
			setHR_Employee_ID (0);
			setT_KPIEmployee_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_KPIEmployee (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_KPIEmployee[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set AppraiseeTraining.
		@param AppraiseeTraining AppraiseeTraining	  */
	public void setAppraiseeTraining (String AppraiseeTraining)
	{

		if (AppraiseeTraining != null && AppraiseeTraining.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			AppraiseeTraining = AppraiseeTraining.substring(0, 200);
		}
		set_Value (COLUMNNAME_AppraiseeTraining, AppraiseeTraining);
	}

	/** Get AppraiseeTraining.
		@return AppraiseeTraining	  */
	public String getAppraiseeTraining () 
	{
		return (String)get_Value(COLUMNNAME_AppraiseeTraining);
	}

	/** Set AppraiserProposal.
		@param AppraiserProposal AppraiserProposal	  */
	public void setAppraiserProposal (String AppraiserProposal)
	{

		if (AppraiserProposal != null && AppraiserProposal.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			AppraiserProposal = AppraiserProposal.substring(0, 200);
		}
		set_Value (COLUMNNAME_AppraiserProposal, AppraiserProposal);
	}

	/** Get AppraiserProposal.
		@return AppraiserProposal	  */
	public String getAppraiserProposal () 
	{
		return (String)get_Value(COLUMNNAME_AppraiserProposal);
	}

	/** Set ApraiserComments.
		@param ApraiserComments ApraiserComments	  */
	public void setApraiserComments (String ApraiserComments)
	{

		if (ApraiserComments != null && ApraiserComments.length() > 300)
		{
			log.warning("Length > 300 - truncated");
			ApraiserComments = ApraiserComments.substring(0, 300);
		}
		set_Value (COLUMNNAME_ApraiserComments, ApraiserComments);
	}

	/** Get ApraiserComments.
		@return ApraiserComments	  */
	public String getApraiserComments () 
	{
		return (String)get_Value(COLUMNNAME_ApraiserComments);
	}

	/** Set Date From.
		@param DateFrom 
		Starting date for a range
	  */
	public void setDateFrom (Timestamp DateFrom)
	{
		if (DateFrom == null)
			throw new IllegalArgumentException ("DateFrom is mandatory.");
		set_Value (COLUMNNAME_DateFrom, DateFrom);
	}

	/** Get Date From.
		@return Starting date for a range
	  */
	public Timestamp getDateFrom () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFrom);
	}

	/** Set Date To.
		@param DateTo 
		End date of a date range
	  */
	public void setDateTo (Timestamp DateTo)
	{
		if (DateTo == null)
			throw new IllegalArgumentException ("DateTo is mandatory.");
		set_Value (COLUMNNAME_DateTo, DateTo);
	}

	/** Get Date To.
		@return End date of a date range
	  */
	public Timestamp getDateTo () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTo);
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

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{

		if (Help != null && Help.length() > 300)
		{
			log.warning("Length > 300 - truncated");
			Help = Help.substring(0, 300);
		}
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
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

	/** HR_EmployeeApraiser_ID AD_Reference_ID=1000003 */
	public static final int HR_EMPLOYEEAPRAISER_ID_AD_Reference_ID=1000003;
	/** Set HR_EmployeeApraiser_ID.
		@param HR_EmployeeApraiser_ID HR_EmployeeApraiser_ID	  */
	public void setHR_EmployeeApraiser_ID (int HR_EmployeeApraiser_ID)
	{
		if (HR_EmployeeApraiser_ID < 1) 
			set_Value (COLUMNNAME_HR_EmployeeApraiser_ID, null);
		else 
			set_Value (COLUMNNAME_HR_EmployeeApraiser_ID, Integer.valueOf(HR_EmployeeApraiser_ID));
	}

	/** Get HR_EmployeeApraiser_ID.
		@return HR_EmployeeApraiser_ID	  */
	public int getHR_EmployeeApraiser_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_EmployeeApraiser_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Employee.Table_Name);
        org.eevolution.model.I_HR_Employee result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Employee)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Employee_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Employee.
		@param HR_Employee_ID Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1)
			 throw new IllegalArgumentException ("HR_Employee_ID is mandatory.");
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

	/** HR_EmployeeReviewer_ID AD_Reference_ID=1000003 */
	public static final int HR_EMPLOYEEREVIEWER_ID_AD_Reference_ID=1000003;
	/** Set HR_EmployeeReviewer_ID.
		@param HR_EmployeeReviewer_ID HR_EmployeeReviewer_ID	  */
	public void setHR_EmployeeReviewer_ID (int HR_EmployeeReviewer_ID)
	{
		if (HR_EmployeeReviewer_ID < 1) 
			set_Value (COLUMNNAME_HR_EmployeeReviewer_ID, null);
		else 
			set_Value (COLUMNNAME_HR_EmployeeReviewer_ID, Integer.valueOf(HR_EmployeeReviewer_ID));
	}

	/** Get HR_EmployeeReviewer_ID.
		@return HR_EmployeeReviewer_ID	  */
	public int getHR_EmployeeReviewer_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_EmployeeReviewer_ID);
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

	/** Set Increment Amount.
		@param IncrementAmount Increment Amount	  */
	public void setIncrementAmount (BigDecimal IncrementAmount)
	{
		set_Value (COLUMNNAME_IncrementAmount, IncrementAmount);
	}

	/** Get Increment Amount.
		@return Increment Amount	  */
	public BigDecimal getIncrementAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_IncrementAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** IsAgree AD_Reference_ID=1000067 */
	public static final int ISAGREE_AD_Reference_ID=1000067;
	/** Agree = Agree */
	public static final String ISAGREE_Agree = "Agree";
	/** DisAgree = DisAgree */
	public static final String ISAGREE_DisAgree = "DisAgree";
	/** Set IsAgree.
		@param IsAgree IsAgree	  */
	public void setIsAgree (String IsAgree)
	{

		if (IsAgree == null || IsAgree.equals("Agree") || IsAgree.equals("DisAgree")); else throw new IllegalArgumentException ("IsAgree Invalid value - " + IsAgree + " - Reference_ID=1000067 - Agree - DisAgree");
		if (IsAgree != null && IsAgree.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			IsAgree = IsAgree.substring(0, 10);
		}
		set_Value (COLUMNNAME_IsAgree, IsAgree);
	}

	/** Get IsAgree.
		@return IsAgree	  */
	public String getIsAgree () 
	{
		return (String)get_Value(COLUMNNAME_IsAgree);
	}

	/** IsAgree_1 AD_Reference_ID=1000067 */
	public static final int ISAGREE_1_AD_Reference_ID=1000067;
	/** Agree = Agree */
	public static final String ISAGREE_1_Agree = "Agree";
	/** DisAgree = DisAgree */
	public static final String ISAGREE_1_DisAgree = "DisAgree";
	/** Set IsAgree_1.
		@param IsAgree_1 IsAgree_1	  */
	public void setIsAgree_1 (String IsAgree_1)
	{

		if (IsAgree_1 == null || IsAgree_1.equals("Agree") || IsAgree_1.equals("DisAgree")); else throw new IllegalArgumentException ("IsAgree_1 Invalid value - " + IsAgree_1 + " - Reference_ID=1000067 - Agree - DisAgree");
		if (IsAgree_1 != null && IsAgree_1.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			IsAgree_1 = IsAgree_1.substring(0, 10);
		}
		set_Value (COLUMNNAME_IsAgree_1, IsAgree_1);
	}

	/** Get IsAgree_1.
		@return IsAgree_1	  */
	public String getIsAgree_1 () 
	{
		return (String)get_Value(COLUMNNAME_IsAgree_1);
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

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set Position.
		@param Position Position	  */
	public void setPosition (String Position)
	{

		if (Position != null && Position.length() > 50)
		{
			log.warning("Length > 50 - truncated");
			Position = Position.substring(0, 50);
		}
		set_Value (COLUMNNAME_Position, Position);
	}

	/** Get Position.
		@return Position	  */
	public String getPosition () 
	{
		return (String)get_Value(COLUMNNAME_Position);
	}

	/** Set proposedDesig_ID.
		@param proposedDesig_ID proposedDesig_ID	  */
	public void setproposedDesig_ID (int proposedDesig_ID)
	{
		if (proposedDesig_ID < 1) 
			set_Value (COLUMNNAME_proposedDesig_ID, null);
		else 
			set_Value (COLUMNNAME_proposedDesig_ID, Integer.valueOf(proposedDesig_ID));
	}

	/** Get proposedDesig_ID.
		@return proposedDesig_ID	  */
	public int getproposedDesig_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_proposedDesig_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Score.
		@param Score Score	  */
	public void setScore (BigDecimal Score)
	{
		set_Value (COLUMNNAME_Score, Score);
	}

	/** Get Score.
		@return Score	  */
	public BigDecimal getScore () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Score);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Score_1.
		@param Score_1 Score_1	  */
	public void setScore_1 (BigDecimal Score_1)
	{
		set_Value (COLUMNNAME_Score_1, Score_1);
	}

	/** Get Score_1.
		@return Score_1	  */
	public BigDecimal getScore_1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Score_1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Start Point.
		@param StartPoint 
		Start point of the gradient colors
	  */
	public void setStartPoint (String StartPoint)
	{
		set_Value (COLUMNNAME_StartPoint, StartPoint);
	}

	/** Get Start Point.
		@return Start point of the gradient colors
	  */
	public String getStartPoint () 
	{
		return (String)get_Value(COLUMNNAME_StartPoint);
	}

	/** Set supervisorcomments.
		@param supervisorcomments supervisorcomments	  */
	public void setsupervisorcomments (String supervisorcomments)
	{

		if (supervisorcomments != null && supervisorcomments.length() > 300)
		{
			log.warning("Length > 300 - truncated");
			supervisorcomments = supervisorcomments.substring(0, 300);
		}
		set_Value (COLUMNNAME_supervisorcomments, supervisorcomments);
	}

	/** Get supervisorcomments.
		@return supervisorcomments	  */
	public String getsupervisorcomments () 
	{
		return (String)get_Value(COLUMNNAME_supervisorcomments);
	}

	/** Set T_KPIEmployee.
		@param T_KPIEmployee_ID T_KPIEmployee	  */
	public void setT_KPIEmployee_ID (int T_KPIEmployee_ID)
	{
		if (T_KPIEmployee_ID < 1)
			 throw new IllegalArgumentException ("T_KPIEmployee_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_KPIEmployee_ID, Integer.valueOf(T_KPIEmployee_ID));
	}

	/** Get T_KPIEmployee.
		@return T_KPIEmployee	  */
	public int getT_KPIEmployee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIEmployee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set TotalWeight.
		@param TotalWeight TotalWeight	  */
	public void setTotalWeight (BigDecimal TotalWeight)
	{
		set_Value (COLUMNNAME_TotalWeight, TotalWeight);
	}

	/** Get TotalWeight.
		@return TotalWeight	  */
	public BigDecimal getTotalWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalWeight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** TrainingNo1 AD_Reference_ID=1000055 */
	public static final int TRAININGNO1_AD_Reference_ID=1000055;
	/** Sales & Customer Service Essentials = 7 */
	public static final String TRAININGNO1_SalesCustomerServiceEssentials = "7";
	/** HR & Administration Training  = 8 */
	public static final String TRAININGNO1_HRAdministrationTraining = "8";
	/** Business Etiquette = 9 */
	public static final String TRAININGNO1_BusinessEtiquette = "9";
	/** Driving Rules For Drivers = 10 */
	public static final String TRAININGNO1_DrivingRulesForDrivers = "10";
	/** Transport and Logistic Management  = 11 */
	public static final String TRAININGNO1_TransportAndLogisticManagement = "11";
	/** Handling Complaints/Grievance  = 12 */
	public static final String TRAININGNO1_HandlingComplaintsGrievance = "12";
	/** Occupational Health, Safety & Environment  = 1 */
	public static final String TRAININGNO1_OccupationalHealthSafetyEnvironment = "1";
	/** Business Communication(Basic) = 2 */
	public static final String TRAININGNO1_BusinessCommunicationBasic = "2";
	/** Business Communication (Advance) = 3 */
	public static final String TRAININGNO1_BusinessCommunicationAdvance = "3";
	/** Computer Application(Word, Excel, Power Point & Email)  = 4 */
	public static final String TRAININGNO1_ComputerApplicationWordExcelPowerPointEmail = "4";
	/** Supervisory Skills & Leadership Development  = 5 */
	public static final String TRAININGNO1_SupervisorySkillsLeadershipDevelopment = "5";
	/** Organizational Code Of Conduct = 6 */
	public static final String TRAININGNO1_OrganizationalCodeOfConduct = "6";
	/** Job Enrichment Training  = 13 */
	public static final String TRAININGNO1_JobEnrichmentTraining = "13";
	/** Effective Sales Techniques  = 14 */
	public static final String TRAININGNO1_EffectiveSalesTechniques = "14";
	/** ERP (HR & Payroll) = 15 */
	public static final String TRAININGNO1_ERPHRPayroll = "15";
	/** ERP (Purchase) = 16 */
	public static final String TRAININGNO1_ERPPurchase = "16";
	/** ERP (Sales) = 17 */
	public static final String TRAININGNO1_ERPSales = "17";
	/** ERP (Production)  = 18 */
	public static final String TRAININGNO1_ERPProduction = "18";
	/** ERP (Accounting/Finance)  = 19 */
	public static final String TRAININGNO1_ERPAccountingFinance = "19";
	/** ERP (Transport) = 20 */
	public static final String TRAININGNO1_ERPTransport = "20";
	/** Office Administration  = 21 */
	public static final String TRAININGNO1_OfficeAdministration = "21";
	/** Stress Management  = 22 */
	public static final String TRAININGNO1_StressManagement = "22";
	/** Time Management  = 23 */
	public static final String TRAININGNO1_TimeManagement = "23";
	/** Internal Audit  = 24 */
	public static final String TRAININGNO1_InternalAudit = "24";
	/** Executive Development  = 25 */
	public static final String TRAININGNO1_ExecutiveDevelopment = "25";
	/** Purchase and store management  = 26 */
	public static final String TRAININGNO1_PurchaseAndStoreManagement = "26";
	/** Marketing and Sales Management and Salesmanship  = 27 */
	public static final String TRAININGNO1_MarketingAndSalesManagementAndSalesmanship = "27";
	/** Annual Procurement Planning  = 28 */
	public static final String TRAININGNO1_AnnualProcurementPlanning = "28";
	/** Management Development  = 29 */
	public static final String TRAININGNO1_ManagementDevelopment = "29";
	/** Brand Management and Setting Products in a competitive Marke = 30 */
	public static final String TRAININGNO1_BrandManagementAndSettingProductsInACompetitiveMarke = "30";
	/** Disciplining Employees  = 31 */
	public static final String TRAININGNO1_DiscipliningEmployees = "31";
	/** Organizational Development and Training Management  = 32 */
	public static final String TRAININGNO1_OrganizationalDevelopmentAndTrainingManagement = "32";
	/** Strategic Management  = 33 */
	public static final String TRAININGNO1_StrategicManagement = "33";
	/** Management Information System (MIS) = 34 */
	public static final String TRAININGNO1_ManagementInformationSystemMIS = "34";
	/** Project Management  = 35 */
	public static final String TRAININGNO1_ProjectManagement = "35";
	/** Supply Chain Management (Basic) = 36 */
	public static final String TRAININGNO1_SupplyChainManagementBasic = "36";
	/** Supply Chain Management (Advance) = 37 */
	public static final String TRAININGNO1_SupplyChainManagementAdvance = "37";
	/** Total Quality Management (TQM) = 38 */
	public static final String TRAININGNO1_TotalQualityManagementTQM = "38";
	/** Practical Income Tax = 39 */
	public static final String TRAININGNO1_PracticalIncomeTax = "39";
	/** Basic Management for Managers and Executives  = 40 */
	public static final String TRAININGNO1_BasicManagementForManagersAndExecutives = "40";
	/** Corporate Account Management = 41 */
	public static final String TRAININGNO1_CorporateAccountManagement = "41";
	/** Customer Relationship Management (CRM) = 42 */
	public static final String TRAININGNO1_CustomerRelationshipManagementCRM = "42";
	/** Effective Budgeting Techniques = 43 */
	public static final String TRAININGNO1_EffectiveBudgetingTechniques = "43";
	/** Fire & Safety Management = 44 */
	public static final String TRAININGNO1_FireSafetyManagement = "44";
	/** Material, Inventory, Logistics and Transport Management = 45 */
	public static final String TRAININGNO1_MaterialInventoryLogisticsAndTransportManagement = "45";
	/** Implementing Corrective and Preventive Actions (CAPA) = 46 */
	public static final String TRAININGNO1_ImplementingCorrectiveAndPreventiveActionsCAPA = "46";
	/** Safety Management Systems = 47 */
	public static final String TRAININGNO1_SafetyManagementSystems = "47";
	/** People Management Skills = 48 */
	public static final String TRAININGNO1_PeopleManagementSkills = "48";
	/** Labor Law = 49 */
	public static final String TRAININGNO1_LaborLaw = "49";
	/** Coaching  = 50 */
	public static final String TRAININGNO1_Coaching = "50";
	/** Dealer Management  = 51 */
	public static final String TRAININGNO1_DealerManagement = "51";
	/** Negotiation Skills = 52 */
	public static final String TRAININGNO1_NegotiationSkills = "52";
	/** Other = 53 */
	public static final String TRAININGNO1_Other = "53";
	/** Set Training 1.
		@param TrainingNo1 Training 1	  */
	public void setTrainingNo1 (String TrainingNo1)
	{

		if (TrainingNo1 == null || TrainingNo1.equals("7") || TrainingNo1.equals("8") || TrainingNo1.equals("9") || TrainingNo1.equals("10") || TrainingNo1.equals("11") || TrainingNo1.equals("12") || TrainingNo1.equals("1") || TrainingNo1.equals("2") || TrainingNo1.equals("3") || TrainingNo1.equals("4") || TrainingNo1.equals("5") || TrainingNo1.equals("6") || TrainingNo1.equals("13") || TrainingNo1.equals("14") || TrainingNo1.equals("15") || TrainingNo1.equals("16") || TrainingNo1.equals("17") || TrainingNo1.equals("18") || TrainingNo1.equals("19") || TrainingNo1.equals("20") || TrainingNo1.equals("21") || TrainingNo1.equals("22") || TrainingNo1.equals("23") || TrainingNo1.equals("24") || TrainingNo1.equals("25") || TrainingNo1.equals("26") || TrainingNo1.equals("27") || TrainingNo1.equals("28") || TrainingNo1.equals("29") || TrainingNo1.equals("30") || TrainingNo1.equals("31") || TrainingNo1.equals("32") || TrainingNo1.equals("33") || TrainingNo1.equals("34") || TrainingNo1.equals("35") || TrainingNo1.equals("36") || TrainingNo1.equals("37") || TrainingNo1.equals("38") || TrainingNo1.equals("39") || TrainingNo1.equals("40") || TrainingNo1.equals("41") || TrainingNo1.equals("42") || TrainingNo1.equals("43") || TrainingNo1.equals("44") || TrainingNo1.equals("45") || TrainingNo1.equals("46") || TrainingNo1.equals("47") || TrainingNo1.equals("48") || TrainingNo1.equals("49") || TrainingNo1.equals("50") || TrainingNo1.equals("51") || TrainingNo1.equals("52") || TrainingNo1.equals("53")); else throw new IllegalArgumentException ("TrainingNo1 Invalid value - " + TrainingNo1 + " - Reference_ID=1000055 - 7 - 8 - 9 - 10 - 11 - 12 - 1 - 2 - 3 - 4 - 5 - 6 - 13 - 14 - 15 - 16 - 17 - 18 - 19 - 20 - 21 - 22 - 23 - 24 - 25 - 26 - 27 - 28 - 29 - 30 - 31 - 32 - 33 - 34 - 35 - 36 - 37 - 38 - 39 - 40 - 41 - 42 - 43 - 44 - 45 - 46 - 47 - 48 - 49 - 50 - 51 - 52 - 53");
		if (TrainingNo1 != null && TrainingNo1.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			TrainingNo1 = TrainingNo1.substring(0, 10);
		}
		set_Value (COLUMNNAME_TrainingNo1, TrainingNo1);
	}

	/** Get Training 1.
		@return Training 1	  */
	public String getTrainingNo1 () 
	{
		return (String)get_Value(COLUMNNAME_TrainingNo1);
	}

	/** TrainingNo2 AD_Reference_ID=1000055 */
	public static final int TRAININGNO2_AD_Reference_ID=1000055;
	/** Sales & Customer Service Essentials = 7 */
	public static final String TRAININGNO2_SalesCustomerServiceEssentials = "7";
	/** HR & Administration Training  = 8 */
	public static final String TRAININGNO2_HRAdministrationTraining = "8";
	/** Business Etiquette = 9 */
	public static final String TRAININGNO2_BusinessEtiquette = "9";
	/** Driving Rules For Drivers = 10 */
	public static final String TRAININGNO2_DrivingRulesForDrivers = "10";
	/** Transport and Logistic Management  = 11 */
	public static final String TRAININGNO2_TransportAndLogisticManagement = "11";
	/** Handling Complaints/Grievance  = 12 */
	public static final String TRAININGNO2_HandlingComplaintsGrievance = "12";
	/** Occupational Health, Safety & Environment  = 1 */
	public static final String TRAININGNO2_OccupationalHealthSafetyEnvironment = "1";
	/** Business Communication(Basic) = 2 */
	public static final String TRAININGNO2_BusinessCommunicationBasic = "2";
	/** Business Communication (Advance) = 3 */
	public static final String TRAININGNO2_BusinessCommunicationAdvance = "3";
	/** Computer Application(Word, Excel, Power Point & Email)  = 4 */
	public static final String TRAININGNO2_ComputerApplicationWordExcelPowerPointEmail = "4";
	/** Supervisory Skills & Leadership Development  = 5 */
	public static final String TRAININGNO2_SupervisorySkillsLeadershipDevelopment = "5";
	/** Organizational Code Of Conduct = 6 */
	public static final String TRAININGNO2_OrganizationalCodeOfConduct = "6";
	/** Job Enrichment Training  = 13 */
	public static final String TRAININGNO2_JobEnrichmentTraining = "13";
	/** Effective Sales Techniques  = 14 */
	public static final String TRAININGNO2_EffectiveSalesTechniques = "14";
	/** ERP (HR & Payroll) = 15 */
	public static final String TRAININGNO2_ERPHRPayroll = "15";
	/** ERP (Purchase) = 16 */
	public static final String TRAININGNO2_ERPPurchase = "16";
	/** ERP (Sales) = 17 */
	public static final String TRAININGNO2_ERPSales = "17";
	/** ERP (Production)  = 18 */
	public static final String TRAININGNO2_ERPProduction = "18";
	/** ERP (Accounting/Finance)  = 19 */
	public static final String TRAININGNO2_ERPAccountingFinance = "19";
	/** ERP (Transport) = 20 */
	public static final String TRAININGNO2_ERPTransport = "20";
	/** Office Administration  = 21 */
	public static final String TRAININGNO2_OfficeAdministration = "21";
	/** Stress Management  = 22 */
	public static final String TRAININGNO2_StressManagement = "22";
	/** Time Management  = 23 */
	public static final String TRAININGNO2_TimeManagement = "23";
	/** Internal Audit  = 24 */
	public static final String TRAININGNO2_InternalAudit = "24";
	/** Executive Development  = 25 */
	public static final String TRAININGNO2_ExecutiveDevelopment = "25";
	/** Purchase and store management  = 26 */
	public static final String TRAININGNO2_PurchaseAndStoreManagement = "26";
	/** Marketing and Sales Management and Salesmanship  = 27 */
	public static final String TRAININGNO2_MarketingAndSalesManagementAndSalesmanship = "27";
	/** Annual Procurement Planning  = 28 */
	public static final String TRAININGNO2_AnnualProcurementPlanning = "28";
	/** Management Development  = 29 */
	public static final String TRAININGNO2_ManagementDevelopment = "29";
	/** Brand Management and Setting Products in a competitive Marke = 30 */
	public static final String TRAININGNO2_BrandManagementAndSettingProductsInACompetitiveMarke = "30";
	/** Disciplining Employees  = 31 */
	public static final String TRAININGNO2_DiscipliningEmployees = "31";
	/** Organizational Development and Training Management  = 32 */
	public static final String TRAININGNO2_OrganizationalDevelopmentAndTrainingManagement = "32";
	/** Strategic Management  = 33 */
	public static final String TRAININGNO2_StrategicManagement = "33";
	/** Management Information System (MIS) = 34 */
	public static final String TRAININGNO2_ManagementInformationSystemMIS = "34";
	/** Project Management  = 35 */
	public static final String TRAININGNO2_ProjectManagement = "35";
	/** Supply Chain Management (Basic) = 36 */
	public static final String TRAININGNO2_SupplyChainManagementBasic = "36";
	/** Supply Chain Management (Advance) = 37 */
	public static final String TRAININGNO2_SupplyChainManagementAdvance = "37";
	/** Total Quality Management (TQM) = 38 */
	public static final String TRAININGNO2_TotalQualityManagementTQM = "38";
	/** Practical Income Tax = 39 */
	public static final String TRAININGNO2_PracticalIncomeTax = "39";
	/** Basic Management for Managers and Executives  = 40 */
	public static final String TRAININGNO2_BasicManagementForManagersAndExecutives = "40";
	/** Corporate Account Management = 41 */
	public static final String TRAININGNO2_CorporateAccountManagement = "41";
	/** Customer Relationship Management (CRM) = 42 */
	public static final String TRAININGNO2_CustomerRelationshipManagementCRM = "42";
	/** Effective Budgeting Techniques = 43 */
	public static final String TRAININGNO2_EffectiveBudgetingTechniques = "43";
	/** Fire & Safety Management = 44 */
	public static final String TRAININGNO2_FireSafetyManagement = "44";
	/** Material, Inventory, Logistics and Transport Management = 45 */
	public static final String TRAININGNO2_MaterialInventoryLogisticsAndTransportManagement = "45";
	/** Implementing Corrective and Preventive Actions (CAPA) = 46 */
	public static final String TRAININGNO2_ImplementingCorrectiveAndPreventiveActionsCAPA = "46";
	/** Safety Management Systems = 47 */
	public static final String TRAININGNO2_SafetyManagementSystems = "47";
	/** People Management Skills = 48 */
	public static final String TRAININGNO2_PeopleManagementSkills = "48";
	/** Labor Law = 49 */
	public static final String TRAININGNO2_LaborLaw = "49";
	/** Coaching  = 50 */
	public static final String TRAININGNO2_Coaching = "50";
	/** Dealer Management  = 51 */
	public static final String TRAININGNO2_DealerManagement = "51";
	/** Negotiation Skills = 52 */
	public static final String TRAININGNO2_NegotiationSkills = "52";
	/** Other = 53 */
	public static final String TRAININGNO2_Other = "53";
	/** Set Training 2.
		@param TrainingNo2 Training 2	  */
	public void setTrainingNo2 (String TrainingNo2)
	{

		if (TrainingNo2 == null || TrainingNo2.equals("7") || TrainingNo2.equals("8") || TrainingNo2.equals("9") || TrainingNo2.equals("10") || TrainingNo2.equals("11") || TrainingNo2.equals("12") || TrainingNo2.equals("1") || TrainingNo2.equals("2") || TrainingNo2.equals("3") || TrainingNo2.equals("4") || TrainingNo2.equals("5") || TrainingNo2.equals("6") || TrainingNo2.equals("13") || TrainingNo2.equals("14") || TrainingNo2.equals("15") || TrainingNo2.equals("16") || TrainingNo2.equals("17") || TrainingNo2.equals("18") || TrainingNo2.equals("19") || TrainingNo2.equals("20") || TrainingNo2.equals("21") || TrainingNo2.equals("22") || TrainingNo2.equals("23") || TrainingNo2.equals("24") || TrainingNo2.equals("25") || TrainingNo2.equals("26") || TrainingNo2.equals("27") || TrainingNo2.equals("28") || TrainingNo2.equals("29") || TrainingNo2.equals("30") || TrainingNo2.equals("31") || TrainingNo2.equals("32") || TrainingNo2.equals("33") || TrainingNo2.equals("34") || TrainingNo2.equals("35") || TrainingNo2.equals("36") || TrainingNo2.equals("37") || TrainingNo2.equals("38") || TrainingNo2.equals("39") || TrainingNo2.equals("40") || TrainingNo2.equals("41") || TrainingNo2.equals("42") || TrainingNo2.equals("43") || TrainingNo2.equals("44") || TrainingNo2.equals("45") || TrainingNo2.equals("46") || TrainingNo2.equals("47") || TrainingNo2.equals("48") || TrainingNo2.equals("49") || TrainingNo2.equals("50") || TrainingNo2.equals("51") || TrainingNo2.equals("52") || TrainingNo2.equals("53")); else throw new IllegalArgumentException ("TrainingNo2 Invalid value - " + TrainingNo2 + " - Reference_ID=1000055 - 7 - 8 - 9 - 10 - 11 - 12 - 1 - 2 - 3 - 4 - 5 - 6 - 13 - 14 - 15 - 16 - 17 - 18 - 19 - 20 - 21 - 22 - 23 - 24 - 25 - 26 - 27 - 28 - 29 - 30 - 31 - 32 - 33 - 34 - 35 - 36 - 37 - 38 - 39 - 40 - 41 - 42 - 43 - 44 - 45 - 46 - 47 - 48 - 49 - 50 - 51 - 52 - 53");
		if (TrainingNo2 != null && TrainingNo2.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			TrainingNo2 = TrainingNo2.substring(0, 10);
		}
		set_Value (COLUMNNAME_TrainingNo2, TrainingNo2);
	}

	/** Get Training 2.
		@return Training 2	  */
	public String getTrainingNo2 () 
	{
		return (String)get_Value(COLUMNNAME_TrainingNo2);
	}

	/** TrainingNo3 AD_Reference_ID=1000055 */
	public static final int TRAININGNO3_AD_Reference_ID=1000055;
	/** Sales & Customer Service Essentials = 7 */
	public static final String TRAININGNO3_SalesCustomerServiceEssentials = "7";
	/** HR & Administration Training  = 8 */
	public static final String TRAININGNO3_HRAdministrationTraining = "8";
	/** Business Etiquette = 9 */
	public static final String TRAININGNO3_BusinessEtiquette = "9";
	/** Driving Rules For Drivers = 10 */
	public static final String TRAININGNO3_DrivingRulesForDrivers = "10";
	/** Transport and Logistic Management  = 11 */
	public static final String TRAININGNO3_TransportAndLogisticManagement = "11";
	/** Handling Complaints/Grievance  = 12 */
	public static final String TRAININGNO3_HandlingComplaintsGrievance = "12";
	/** Occupational Health, Safety & Environment  = 1 */
	public static final String TRAININGNO3_OccupationalHealthSafetyEnvironment = "1";
	/** Business Communication(Basic) = 2 */
	public static final String TRAININGNO3_BusinessCommunicationBasic = "2";
	/** Business Communication (Advance) = 3 */
	public static final String TRAININGNO3_BusinessCommunicationAdvance = "3";
	/** Computer Application(Word, Excel, Power Point & Email)  = 4 */
	public static final String TRAININGNO3_ComputerApplicationWordExcelPowerPointEmail = "4";
	/** Supervisory Skills & Leadership Development  = 5 */
	public static final String TRAININGNO3_SupervisorySkillsLeadershipDevelopment = "5";
	/** Organizational Code Of Conduct = 6 */
	public static final String TRAININGNO3_OrganizationalCodeOfConduct = "6";
	/** Job Enrichment Training  = 13 */
	public static final String TRAININGNO3_JobEnrichmentTraining = "13";
	/** Effective Sales Techniques  = 14 */
	public static final String TRAININGNO3_EffectiveSalesTechniques = "14";
	/** ERP (HR & Payroll) = 15 */
	public static final String TRAININGNO3_ERPHRPayroll = "15";
	/** ERP (Purchase) = 16 */
	public static final String TRAININGNO3_ERPPurchase = "16";
	/** ERP (Sales) = 17 */
	public static final String TRAININGNO3_ERPSales = "17";
	/** ERP (Production)  = 18 */
	public static final String TRAININGNO3_ERPProduction = "18";
	/** ERP (Accounting/Finance)  = 19 */
	public static final String TRAININGNO3_ERPAccountingFinance = "19";
	/** ERP (Transport) = 20 */
	public static final String TRAININGNO3_ERPTransport = "20";
	/** Office Administration  = 21 */
	public static final String TRAININGNO3_OfficeAdministration = "21";
	/** Stress Management  = 22 */
	public static final String TRAININGNO3_StressManagement = "22";
	/** Time Management  = 23 */
	public static final String TRAININGNO3_TimeManagement = "23";
	/** Internal Audit  = 24 */
	public static final String TRAININGNO3_InternalAudit = "24";
	/** Executive Development  = 25 */
	public static final String TRAININGNO3_ExecutiveDevelopment = "25";
	/** Purchase and store management  = 26 */
	public static final String TRAININGNO3_PurchaseAndStoreManagement = "26";
	/** Marketing and Sales Management and Salesmanship  = 27 */
	public static final String TRAININGNO3_MarketingAndSalesManagementAndSalesmanship = "27";
	/** Annual Procurement Planning  = 28 */
	public static final String TRAININGNO3_AnnualProcurementPlanning = "28";
	/** Management Development  = 29 */
	public static final String TRAININGNO3_ManagementDevelopment = "29";
	/** Brand Management and Setting Products in a competitive Marke = 30 */
	public static final String TRAININGNO3_BrandManagementAndSettingProductsInACompetitiveMarke = "30";
	/** Disciplining Employees  = 31 */
	public static final String TRAININGNO3_DiscipliningEmployees = "31";
	/** Organizational Development and Training Management  = 32 */
	public static final String TRAININGNO3_OrganizationalDevelopmentAndTrainingManagement = "32";
	/** Strategic Management  = 33 */
	public static final String TRAININGNO3_StrategicManagement = "33";
	/** Management Information System (MIS) = 34 */
	public static final String TRAININGNO3_ManagementInformationSystemMIS = "34";
	/** Project Management  = 35 */
	public static final String TRAININGNO3_ProjectManagement = "35";
	/** Supply Chain Management (Basic) = 36 */
	public static final String TRAININGNO3_SupplyChainManagementBasic = "36";
	/** Supply Chain Management (Advance) = 37 */
	public static final String TRAININGNO3_SupplyChainManagementAdvance = "37";
	/** Total Quality Management (TQM) = 38 */
	public static final String TRAININGNO3_TotalQualityManagementTQM = "38";
	/** Practical Income Tax = 39 */
	public static final String TRAININGNO3_PracticalIncomeTax = "39";
	/** Basic Management for Managers and Executives  = 40 */
	public static final String TRAININGNO3_BasicManagementForManagersAndExecutives = "40";
	/** Corporate Account Management = 41 */
	public static final String TRAININGNO3_CorporateAccountManagement = "41";
	/** Customer Relationship Management (CRM) = 42 */
	public static final String TRAININGNO3_CustomerRelationshipManagementCRM = "42";
	/** Effective Budgeting Techniques = 43 */
	public static final String TRAININGNO3_EffectiveBudgetingTechniques = "43";
	/** Fire & Safety Management = 44 */
	public static final String TRAININGNO3_FireSafetyManagement = "44";
	/** Material, Inventory, Logistics and Transport Management = 45 */
	public static final String TRAININGNO3_MaterialInventoryLogisticsAndTransportManagement = "45";
	/** Implementing Corrective and Preventive Actions (CAPA) = 46 */
	public static final String TRAININGNO3_ImplementingCorrectiveAndPreventiveActionsCAPA = "46";
	/** Safety Management Systems = 47 */
	public static final String TRAININGNO3_SafetyManagementSystems = "47";
	/** People Management Skills = 48 */
	public static final String TRAININGNO3_PeopleManagementSkills = "48";
	/** Labor Law = 49 */
	public static final String TRAININGNO3_LaborLaw = "49";
	/** Coaching  = 50 */
	public static final String TRAININGNO3_Coaching = "50";
	/** Dealer Management  = 51 */
	public static final String TRAININGNO3_DealerManagement = "51";
	/** Negotiation Skills = 52 */
	public static final String TRAININGNO3_NegotiationSkills = "52";
	/** Other = 53 */
	public static final String TRAININGNO3_Other = "53";
	/** Set Training 3.
		@param TrainingNo3 Training 3	  */
	public void setTrainingNo3 (String TrainingNo3)
	{

		if (TrainingNo3 == null || TrainingNo3.equals("7") || TrainingNo3.equals("8") || TrainingNo3.equals("9") || TrainingNo3.equals("10") || TrainingNo3.equals("11") || TrainingNo3.equals("12") || TrainingNo3.equals("1") || TrainingNo3.equals("2") || TrainingNo3.equals("3") || TrainingNo3.equals("4") || TrainingNo3.equals("5") || TrainingNo3.equals("6") || TrainingNo3.equals("13") || TrainingNo3.equals("14") || TrainingNo3.equals("15") || TrainingNo3.equals("16") || TrainingNo3.equals("17") || TrainingNo3.equals("18") || TrainingNo3.equals("19") || TrainingNo3.equals("20") || TrainingNo3.equals("21") || TrainingNo3.equals("22") || TrainingNo3.equals("23") || TrainingNo3.equals("24") || TrainingNo3.equals("25") || TrainingNo3.equals("26") || TrainingNo3.equals("27") || TrainingNo3.equals("28") || TrainingNo3.equals("29") || TrainingNo3.equals("30") || TrainingNo3.equals("31") || TrainingNo3.equals("32") || TrainingNo3.equals("33") || TrainingNo3.equals("34") || TrainingNo3.equals("35") || TrainingNo3.equals("36") || TrainingNo3.equals("37") || TrainingNo3.equals("38") || TrainingNo3.equals("39") || TrainingNo3.equals("40") || TrainingNo3.equals("41") || TrainingNo3.equals("42") || TrainingNo3.equals("43") || TrainingNo3.equals("44") || TrainingNo3.equals("45") || TrainingNo3.equals("46") || TrainingNo3.equals("47") || TrainingNo3.equals("48") || TrainingNo3.equals("49") || TrainingNo3.equals("50") || TrainingNo3.equals("51") || TrainingNo3.equals("52") || TrainingNo3.equals("53")); else throw new IllegalArgumentException ("TrainingNo3 Invalid value - " + TrainingNo3 + " - Reference_ID=1000055 - 7 - 8 - 9 - 10 - 11 - 12 - 1 - 2 - 3 - 4 - 5 - 6 - 13 - 14 - 15 - 16 - 17 - 18 - 19 - 20 - 21 - 22 - 23 - 24 - 25 - 26 - 27 - 28 - 29 - 30 - 31 - 32 - 33 - 34 - 35 - 36 - 37 - 38 - 39 - 40 - 41 - 42 - 43 - 44 - 45 - 46 - 47 - 48 - 49 - 50 - 51 - 52 - 53");
		if (TrainingNo3 != null && TrainingNo3.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			TrainingNo3 = TrainingNo3.substring(0, 10);
		}
		set_Value (COLUMNNAME_TrainingNo3, TrainingNo3);
	}

	/** Get Training 3.
		@return Training 3	  */
	public String getTrainingNo3 () 
	{
		return (String)get_Value(COLUMNNAME_TrainingNo3);
	}

	/** TrainingNo4 AD_Reference_ID=1000055 */
	public static final int TRAININGNO4_AD_Reference_ID=1000055;
	/** Sales & Customer Service Essentials = 7 */
	public static final String TRAININGNO4_SalesCustomerServiceEssentials = "7";
	/** HR & Administration Training  = 8 */
	public static final String TRAININGNO4_HRAdministrationTraining = "8";
	/** Business Etiquette = 9 */
	public static final String TRAININGNO4_BusinessEtiquette = "9";
	/** Driving Rules For Drivers = 10 */
	public static final String TRAININGNO4_DrivingRulesForDrivers = "10";
	/** Transport and Logistic Management  = 11 */
	public static final String TRAININGNO4_TransportAndLogisticManagement = "11";
	/** Handling Complaints/Grievance  = 12 */
	public static final String TRAININGNO4_HandlingComplaintsGrievance = "12";
	/** Occupational Health, Safety & Environment  = 1 */
	public static final String TRAININGNO4_OccupationalHealthSafetyEnvironment = "1";
	/** Business Communication(Basic) = 2 */
	public static final String TRAININGNO4_BusinessCommunicationBasic = "2";
	/** Business Communication (Advance) = 3 */
	public static final String TRAININGNO4_BusinessCommunicationAdvance = "3";
	/** Computer Application(Word, Excel, Power Point & Email)  = 4 */
	public static final String TRAININGNO4_ComputerApplicationWordExcelPowerPointEmail = "4";
	/** Supervisory Skills & Leadership Development  = 5 */
	public static final String TRAININGNO4_SupervisorySkillsLeadershipDevelopment = "5";
	/** Organizational Code Of Conduct = 6 */
	public static final String TRAININGNO4_OrganizationalCodeOfConduct = "6";
	/** Job Enrichment Training  = 13 */
	public static final String TRAININGNO4_JobEnrichmentTraining = "13";
	/** Effective Sales Techniques  = 14 */
	public static final String TRAININGNO4_EffectiveSalesTechniques = "14";
	/** ERP (HR & Payroll) = 15 */
	public static final String TRAININGNO4_ERPHRPayroll = "15";
	/** ERP (Purchase) = 16 */
	public static final String TRAININGNO4_ERPPurchase = "16";
	/** ERP (Sales) = 17 */
	public static final String TRAININGNO4_ERPSales = "17";
	/** ERP (Production)  = 18 */
	public static final String TRAININGNO4_ERPProduction = "18";
	/** ERP (Accounting/Finance)  = 19 */
	public static final String TRAININGNO4_ERPAccountingFinance = "19";
	/** ERP (Transport) = 20 */
	public static final String TRAININGNO4_ERPTransport = "20";
	/** Office Administration  = 21 */
	public static final String TRAININGNO4_OfficeAdministration = "21";
	/** Stress Management  = 22 */
	public static final String TRAININGNO4_StressManagement = "22";
	/** Time Management  = 23 */
	public static final String TRAININGNO4_TimeManagement = "23";
	/** Internal Audit  = 24 */
	public static final String TRAININGNO4_InternalAudit = "24";
	/** Executive Development  = 25 */
	public static final String TRAININGNO4_ExecutiveDevelopment = "25";
	/** Purchase and store management  = 26 */
	public static final String TRAININGNO4_PurchaseAndStoreManagement = "26";
	/** Marketing and Sales Management and Salesmanship  = 27 */
	public static final String TRAININGNO4_MarketingAndSalesManagementAndSalesmanship = "27";
	/** Annual Procurement Planning  = 28 */
	public static final String TRAININGNO4_AnnualProcurementPlanning = "28";
	/** Management Development  = 29 */
	public static final String TRAININGNO4_ManagementDevelopment = "29";
	/** Brand Management and Setting Products in a competitive Marke = 30 */
	public static final String TRAININGNO4_BrandManagementAndSettingProductsInACompetitiveMarke = "30";
	/** Disciplining Employees  = 31 */
	public static final String TRAININGNO4_DiscipliningEmployees = "31";
	/** Organizational Development and Training Management  = 32 */
	public static final String TRAININGNO4_OrganizationalDevelopmentAndTrainingManagement = "32";
	/** Strategic Management  = 33 */
	public static final String TRAININGNO4_StrategicManagement = "33";
	/** Management Information System (MIS) = 34 */
	public static final String TRAININGNO4_ManagementInformationSystemMIS = "34";
	/** Project Management  = 35 */
	public static final String TRAININGNO4_ProjectManagement = "35";
	/** Supply Chain Management (Basic) = 36 */
	public static final String TRAININGNO4_SupplyChainManagementBasic = "36";
	/** Supply Chain Management (Advance) = 37 */
	public static final String TRAININGNO4_SupplyChainManagementAdvance = "37";
	/** Total Quality Management (TQM) = 38 */
	public static final String TRAININGNO4_TotalQualityManagementTQM = "38";
	/** Practical Income Tax = 39 */
	public static final String TRAININGNO4_PracticalIncomeTax = "39";
	/** Basic Management for Managers and Executives  = 40 */
	public static final String TRAININGNO4_BasicManagementForManagersAndExecutives = "40";
	/** Corporate Account Management = 41 */
	public static final String TRAININGNO4_CorporateAccountManagement = "41";
	/** Customer Relationship Management (CRM) = 42 */
	public static final String TRAININGNO4_CustomerRelationshipManagementCRM = "42";
	/** Effective Budgeting Techniques = 43 */
	public static final String TRAININGNO4_EffectiveBudgetingTechniques = "43";
	/** Fire & Safety Management = 44 */
	public static final String TRAININGNO4_FireSafetyManagement = "44";
	/** Material, Inventory, Logistics and Transport Management = 45 */
	public static final String TRAININGNO4_MaterialInventoryLogisticsAndTransportManagement = "45";
	/** Implementing Corrective and Preventive Actions (CAPA) = 46 */
	public static final String TRAININGNO4_ImplementingCorrectiveAndPreventiveActionsCAPA = "46";
	/** Safety Management Systems = 47 */
	public static final String TRAININGNO4_SafetyManagementSystems = "47";
	/** People Management Skills = 48 */
	public static final String TRAININGNO4_PeopleManagementSkills = "48";
	/** Labor Law = 49 */
	public static final String TRAININGNO4_LaborLaw = "49";
	/** Coaching  = 50 */
	public static final String TRAININGNO4_Coaching = "50";
	/** Dealer Management  = 51 */
	public static final String TRAININGNO4_DealerManagement = "51";
	/** Negotiation Skills = 52 */
	public static final String TRAININGNO4_NegotiationSkills = "52";
	/** Other = 53 */
	public static final String TRAININGNO4_Other = "53";
	/** Set Training 4.
		@param TrainingNo4 Training 4	  */
	public void setTrainingNo4 (String TrainingNo4)
	{

		if (TrainingNo4 == null || TrainingNo4.equals("7") || TrainingNo4.equals("8") || TrainingNo4.equals("9") || TrainingNo4.equals("10") || TrainingNo4.equals("11") || TrainingNo4.equals("12") || TrainingNo4.equals("1") || TrainingNo4.equals("2") || TrainingNo4.equals("3") || TrainingNo4.equals("4") || TrainingNo4.equals("5") || TrainingNo4.equals("6") || TrainingNo4.equals("13") || TrainingNo4.equals("14") || TrainingNo4.equals("15") || TrainingNo4.equals("16") || TrainingNo4.equals("17") || TrainingNo4.equals("18") || TrainingNo4.equals("19") || TrainingNo4.equals("20") || TrainingNo4.equals("21") || TrainingNo4.equals("22") || TrainingNo4.equals("23") || TrainingNo4.equals("24") || TrainingNo4.equals("25") || TrainingNo4.equals("26") || TrainingNo4.equals("27") || TrainingNo4.equals("28") || TrainingNo4.equals("29") || TrainingNo4.equals("30") || TrainingNo4.equals("31") || TrainingNo4.equals("32") || TrainingNo4.equals("33") || TrainingNo4.equals("34") || TrainingNo4.equals("35") || TrainingNo4.equals("36") || TrainingNo4.equals("37") || TrainingNo4.equals("38") || TrainingNo4.equals("39") || TrainingNo4.equals("40") || TrainingNo4.equals("41") || TrainingNo4.equals("42") || TrainingNo4.equals("43") || TrainingNo4.equals("44") || TrainingNo4.equals("45") || TrainingNo4.equals("46") || TrainingNo4.equals("47") || TrainingNo4.equals("48") || TrainingNo4.equals("49") || TrainingNo4.equals("50") || TrainingNo4.equals("51") || TrainingNo4.equals("52") || TrainingNo4.equals("53")); else throw new IllegalArgumentException ("TrainingNo4 Invalid value - " + TrainingNo4 + " - Reference_ID=1000055 - 7 - 8 - 9 - 10 - 11 - 12 - 1 - 2 - 3 - 4 - 5 - 6 - 13 - 14 - 15 - 16 - 17 - 18 - 19 - 20 - 21 - 22 - 23 - 24 - 25 - 26 - 27 - 28 - 29 - 30 - 31 - 32 - 33 - 34 - 35 - 36 - 37 - 38 - 39 - 40 - 41 - 42 - 43 - 44 - 45 - 46 - 47 - 48 - 49 - 50 - 51 - 52 - 53");
		if (TrainingNo4 != null && TrainingNo4.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			TrainingNo4 = TrainingNo4.substring(0, 10);
		}
		set_Value (COLUMNNAME_TrainingNo4, TrainingNo4);
	}

	/** Get Training 4.
		@return Training 4	  */
	public String getTrainingNo4 () 
	{
		return (String)get_Value(COLUMNNAME_TrainingNo4);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		if (Value == null)
			throw new IllegalArgumentException ("Value is mandatory.");

		if (Value.length() > 40)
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
	
	//==============by ayesha @26apr22

	/** Set Appraisee's Comment .
		@param AppraiseeComment Appraisee's Comment 	  */
	public void setAppraiseeComment (String AppraiseeComment)
	{
		set_Value (COLUMNNAME_AppraiseeComment, AppraiseeComment);
	}

	/** Get Appraisee's Comment .
		@return Appraisee's Comment 	  */
	public String getAppraiseeComment () 
	{
		return (String)get_Value(COLUMNNAME_AppraiseeComment);
	}
	

	/** Set Appraiser's Comment.
		@param AppraiserComment Appraiser's Comment	  */
	public void setAppraiserComment (String AppraiserComment)
	{
		set_Value (COLUMNNAME_AppraiserComment, AppraiserComment);
	}

	/** Get Appraiser's Comment.
		@return Appraiser's Comment	  */
	public String getAppraiserComment () 
	{
		return (String)get_Value(COLUMNNAME_AppraiserComment);
	}
	
	//@27mar2023
	/** Set Score_2.
	@param Score_2 Score_2	  */
	public void setScore_2 (BigDecimal Score_2)
	{
		set_Value (COLUMNNAME_Score_2, Score_2);
	}
	
	/** Get Score_2.
		@return Score_2	  */
	public BigDecimal getScore_2 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Score_2);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	

	/** Set ReviewerScore.
		@param ReviewerScore ReviewerScore	  */
	public void setReviewerScore (BigDecimal ReviewerScore)
	{
		set_Value (COLUMNNAME_ReviewerScore, ReviewerScore);
	}

	/** Get ReviewerScore.
		@return ReviewerScore	  */
	public BigDecimal getReviewerScore () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ReviewerScore);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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
	//end
	

	/** Set TotalSelfBScore.
		@param TotalSelfBScore TotalSelfBScore	  */
	public void setTotalSelfBScore (BigDecimal TotalSelfBScore)
	{
		set_Value (COLUMNNAME_TotalSelfBScore, TotalSelfBScore);
	}

	/** Get TotalSelfBScore.
		@return TotalSelfBScore	  */
	public BigDecimal getTotalSelfBScore () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalSelfBScore);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

}
