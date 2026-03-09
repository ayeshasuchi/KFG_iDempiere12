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

/** Generated Model for T_TripExpence
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_TripExpence extends PO implements I_T_TripExpence, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_TripExpence (Properties ctx, int T_TripExpence_ID, String trxName)
    {
      super (ctx, T_TripExpence_ID, trxName);
      /** if (T_TripExpence_ID == 0)
        {
			setDate1 (new Timestamp(System.currentTimeMillis()));
// @#Date@
			setT_TripExpence_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_TripExpence (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_TripExpence[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Bridge Toll.
		@param bridgetoll Bridge Toll	  */
	public void setbridgetoll (BigDecimal bridgetoll)
	{
		set_Value (COLUMNNAME_bridgetoll, bridgetoll);
	}

	/** Get Bridge Toll.
		@return Bridge Toll	  */
	public BigDecimal getbridgetoll () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_bridgetoll);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Date.
		@param Date1 
		Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1)
	{
		if (Date1 == null)
			throw new IllegalArgumentException ("Date1 is mandatory.");
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1 () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
	}

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** DocStatus AD_Reference_ID=131 */
	public static final int DOCSTATUS_AD_Reference_ID=131;
	/** Drafted = DR */
	public static final String DOCSTATUS_Drafted = "DR";
	/** Completed = CO */
	public static final String DOCSTATUS_Completed = "CO";
	/** Approved = AP */
	public static final String DOCSTATUS_Approved = "AP";
	/** Not Approved = NA */
	public static final String DOCSTATUS_NotApproved = "NA";
	/** Voided = VO */
	public static final String DOCSTATUS_Voided = "VO";
	/** Invalid = IN */
	public static final String DOCSTATUS_Invalid = "IN";
	/** Reversed = RE */
	public static final String DOCSTATUS_Reversed = "RE";
	/** Closed = CL */
	public static final String DOCSTATUS_Closed = "CL";
	/** Unknown = ?? */
	public static final String DOCSTATUS_Unknown = "??";
	/** In Progress = IP */
	public static final String DOCSTATUS_InProgress = "IP";
	/** Waiting Payment = WP */
	public static final String DOCSTATUS_WaitingPayment = "WP";
	/** Waiting Confirmation = WC */
	public static final String DOCSTATUS_WaitingConfirmation = "WC";
	/** Set Document Status.
		@param DocStatus 
		The current status of the document
	  */
	public void setDocStatus (String DocStatus)
	{

		if (DocStatus == null || DocStatus.equals("DR") || DocStatus.equals("CO") || DocStatus.equals("AP") || DocStatus.equals("NA") || DocStatus.equals("VO") || DocStatus.equals("IN") || DocStatus.equals("RE") || DocStatus.equals("CL") || DocStatus.equals("??") || DocStatus.equals("IP") || DocStatus.equals("WP") || DocStatus.equals("WC")); else throw new IllegalArgumentException ("DocStatus Invalid value - " + DocStatus + " - Reference_ID=131 - DR - CO - AP - NA - VO - IN - RE - CL - ?? - IP - WP - WC");
		if (DocStatus != null && DocStatus.length() > 2)
		{
			log.warning("Length > 2 - truncated");
			DocStatus = DocStatus.substring(0, 2);
		}
		set_Value (COLUMNNAME_DocStatus, DocStatus);
	}

	/** Get Document Status.
		@return The current status of the document
	  */
	public String getDocStatus () 
	{
		return (String)get_Value(COLUMNNAME_DocStatus);
	}

	/** Set Driver Food Allowance.
		@param driverfoodallowance Driver Food Allowance	  */
	public void setdriverfoodallowance (BigDecimal driverfoodallowance)
	{
		set_Value (COLUMNNAME_driverfoodallowance, driverfoodallowance);
	}

	/** Get Driver Food Allowance.
		@return Driver Food Allowance	  */
	public BigDecimal getdriverfoodallowance () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_driverfoodallowance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Driver commission (kilometer).
		@param driverkmcom Driver commission (kilometer)	  */
	public void setdriverkmcom (BigDecimal driverkmcom)
	{
		set_Value (COLUMNNAME_driverkmcom, driverkmcom);
	}

	/** Get Driver commission (kilometer).
		@return Driver commission (kilometer)	  */
	public BigDecimal getdriverkmcom () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_driverkmcom);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Helper Food Allowance.
		@param helperfoodallowance Helper Food Allowance	  */
	public void sethelperfoodallowance (BigDecimal helperfoodallowance)
	{
		set_Value (COLUMNNAME_helperfoodallowance, helperfoodallowance);
	}

	/** Get Helper Food Allowance.
		@return Helper Food Allowance	  */
	public BigDecimal gethelperfoodallowance () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_helperfoodallowance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Hepler commission (kilometer).
		@param helperkmcom Hepler commission (kilometer)	  */
	public void sethelperkmcom (BigDecimal helperkmcom)
	{
		set_Value (COLUMNNAME_helperkmcom, helperkmcom);
	}

	/** Get Hepler commission (kilometer).
		@return Hepler commission (kilometer)	  */
	public BigDecimal gethelperkmcom () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_helperkmcom);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set HelperOfDayBill.
		@param HlprOfDayBill HelperOfDayBill	  */
	public void setHlprOfDayBill (BigDecimal HlprOfDayBill)
	{
		set_Value (COLUMNNAME_HlprOfDayBill, HlprOfDayBill);
	}

	/** Get HelperOfDayBill.
		@return HelperOfDayBill	  */
	public BigDecimal getHlprOfDayBill () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_HlprOfDayBill);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Labour Welfare Commission.
		@param labourwelfarecommission Labour Welfare Commission	  */
	public void setlabourwelfarecommission (BigDecimal labourwelfarecommission)
	{
		set_Value (COLUMNNAME_labourwelfarecommission, labourwelfarecommission);
	}

	/** Get Labour Welfare Commission.
		@return Labour Welfare Commission	  */
	public BigDecimal getlabourwelfarecommission () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_labourwelfarecommission);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Maintenance On Roads.
		@param maintenanceonroads Maintenance On Roads	  */
	public void setmaintenanceonroads (BigDecimal maintenanceonroads)
	{
		set_Value (COLUMNNAME_maintenanceonroads, maintenanceonroads);
	}

	/** Get Maintenance On Roads.
		@return Maintenance On Roads	  */
	public BigDecimal getmaintenanceonroads () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_maintenanceonroads);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Miscellaneous Expense.
		@param Miscellaneousexp Miscellaneous Expense	  */
	public void setMiscellaneousexp (BigDecimal Miscellaneousexp)
	{
		set_Value (COLUMNNAME_Miscellaneousexp, Miscellaneousexp);
	}

	/** Get Miscellaneous Expense.
		@return Miscellaneous Expense	  */
	public BigDecimal getMiscellaneousexp () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Miscellaneousexp);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Off Day Bill.
		@param OffDayBill Off Day Bill	  */
	public void setOffDayBill (BigDecimal OffDayBill)
	{
		set_Value (COLUMNNAME_OffDayBill, OffDayBill);
	}

	/** Get Off Day Bill.
		@return Off Day Bill	  */
	public BigDecimal getOffDayBill () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_OffDayBill);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Police Commission.
		@param policecommission Police Commission	  */
	public void setpolicecommission (BigDecimal policecommission)
	{
		set_Value (COLUMNNAME_policecommission, policecommission);
	}

	/** Get Police Commission.
		@return Police Commission	  */
	public BigDecimal getpolicecommission () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_policecommission);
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

	/** Set T_TripExpence.
		@param T_TripExpence_ID T_TripExpence	  */
	public void setT_TripExpence_ID (int T_TripExpence_ID)
	{
		if (T_TripExpence_ID < 1)
			 throw new IllegalArgumentException ("T_TripExpence_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_TripExpence_ID, Integer.valueOf(T_TripExpence_ID));
	}

	/** Get T_TripExpence.
		@return T_TripExpence	  */
	public int getT_TripExpence_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_TripExpence_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_Vehicle_Trip getVehicle_Trip() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_Vehicle_Trip.Table_Name);
        I_Vehicle_Trip result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_Vehicle_Trip)constructor.newInstance(new Object[] {getCtx(), new Integer(getVehicle_Trip_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Vehicle_Trip.
		@param Vehicle_Trip_ID Vehicle_Trip	  */
	public void setVehicle_Trip_ID (int Vehicle_Trip_ID)
	{
		if (Vehicle_Trip_ID < 1) 
			set_Value (COLUMNNAME_Vehicle_Trip_ID, null);
		else 
			set_Value (COLUMNNAME_Vehicle_Trip_ID, Integer.valueOf(Vehicle_Trip_ID));
	}

	/** Get Vehicle_Trip.
		@return Vehicle_Trip	  */
	public int getVehicle_Trip_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Vehicle_Trip_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/*
	 * by ayesha @24oct2024@ for extra food allowance
	 */

	/** Set ERP Driver Food Allowance.
		@param ERPdriverfoodallowance ERP Driver Food Allowance	  */
	public void setERPdriverfoodallowance (BigDecimal ERPdriverfoodallowance)
	{
		set_Value (COLUMNNAME_ERPdriverfoodallowance, ERPdriverfoodallowance);
	}

	/** Get ERP Driver Food Allowance.
		@return ERP Driver Food Allowance	  */
	public BigDecimal getERPdriverfoodallowance () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ERPdriverfoodallowance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set ERP Helper Food Allowance.
		@param ERPhelperfoodallowance ERP Helper Food Allowance	  */
	public void setERPhelperfoodallowance (BigDecimal ERPhelperfoodallowance)
	{
		set_Value (COLUMNNAME_ERPhelperfoodallowance, ERPhelperfoodallowance);
	}

	/** Get ERP Helper Food Allowance.
		@return ERP Helper Food Allowance	  */
	public BigDecimal getERPhelperfoodallowance () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ERPhelperfoodallowance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	

	/** Set Waiting Driver Food Allowance.
		@param Waitingdriverfoodallowance Waiting Driver Food Allowance	  */
	public void setWaitingdriverfoodallowance (BigDecimal Waitingdriverfoodallowance)
	{
		set_Value (COLUMNNAME_Waitingdriverfoodallowance, Waitingdriverfoodallowance);
	}

	/** Get Waiting Driver Food Allowance.
		@return Waiting Driver Food Allowance	  */
	public BigDecimal getWaitingdriverfoodallowance () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Waitingdriverfoodallowance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Waiting Helper Food Allowance.
		@param Waitinghelperfoodallowance Waiting Helper Food Allowance	  */
	public void setWaitinghelperfoodallowance (BigDecimal Waitinghelperfoodallowance)
	{
		set_Value (COLUMNNAME_Waitinghelperfoodallowance, Waitinghelperfoodallowance);
	}

	/** Get Waiting Helper Food Allowance.
		@return Waiting Helper Food Allowance	  */
	public BigDecimal getWaitinghelperfoodallowance () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Waitinghelperfoodallowance);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//end
}
