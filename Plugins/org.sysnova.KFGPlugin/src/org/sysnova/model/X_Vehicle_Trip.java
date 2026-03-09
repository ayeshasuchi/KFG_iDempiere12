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

/** Generated Model for Vehicle_Trip
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_Vehicle_Trip extends PO implements I_Vehicle_Trip, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_Vehicle_Trip (Properties ctx, int Vehicle_Trip_ID, String trxName)
    {
      super (ctx, Vehicle_Trip_ID, trxName);
      /** if (Vehicle_Trip_ID == 0)
        {
			setValue (null);
			setVehicle_Trip_ID (0);
        } */
    }

    /** Load Constructor */
    public X_Vehicle_Trip (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_Vehicle_Trip[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set ACFuel.
		@param ACFuel ACFuel	  */
	public void setACFuel (BigDecimal ACFuel)
	{
		set_Value (COLUMNNAME_ACFuel, ACFuel);
	}

	/** Get ACFuel.
		@return ACFuel	  */
	public BigDecimal getACFuel () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ACFuel);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** C_BPartnerHelper_ID AD_Reference_ID=252 */
	public static final int C_BPARTNERHELPER_ID_AD_Reference_ID=252;
	/** Set C_BPartnerHelper_ID.
		@param C_BPartnerHelper_ID C_BPartnerHelper_ID	  */
	public void setC_BPartnerHelper_ID (int C_BPartnerHelper_ID)
	{
		if (C_BPartnerHelper_ID < 1) 
			set_Value (COLUMNNAME_C_BPartnerHelper_ID, null);
		else 
			set_Value (COLUMNNAME_C_BPartnerHelper_ID, Integer.valueOf(C_BPartnerHelper_ID));
	}

	/** Get C_BPartnerHelper_ID.
		@return C_BPartnerHelper_ID	  */
	public int getC_BPartnerHelper_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartnerHelper_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Date.
		@param Date1 
		Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1)
	{
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1 () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
	}

	/** Set Finish Date.
		@param DateFinish 
		Finish or (planned) completion date
	  */
	public void setDateFinish (Timestamp DateFinish)
	{
		set_Value (COLUMNNAME_DateFinish, DateFinish);
	}

	/** Get Finish Date.
		@return Finish or (planned) completion date
	  */
	public Timestamp getDateFinish () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFinish);
	}

	/** Set DistanceCovered.
		@param DistanceCovered DistanceCovered	  */
	public void setDistanceCovered (BigDecimal DistanceCovered)
	{
		set_Value (COLUMNNAME_DistanceCovered, DistanceCovered);
	}

	/** Get DistanceCovered.
		@return DistanceCovered	  */
	public BigDecimal getDistanceCovered () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DistanceCovered);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set dmgqty.
		@param dmgqty dmgqty	  */
	public void setdmgqty (BigDecimal dmgqty)
	{
		set_Value (COLUMNNAME_dmgqty, dmgqty);
	}

	/** Get dmgqty.
		@return dmgqty	  */
	public BigDecimal getdmgqty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_dmgqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set dmgvalue.
		@param dmgvalue dmgvalue	  */
	public void setdmgvalue (String dmgvalue)
	{

		if (dmgvalue != null && dmgvalue.length() > 30)
		{
			log.warning("Length > 30 - truncated");
			dmgvalue = dmgvalue.substring(0, 30);
		}
		set_Value (COLUMNNAME_dmgvalue, dmgvalue);
	}

	/** Get dmgvalue.
		@return dmgvalue	  */
	public String getdmgvalue () 
	{
		return (String)get_Value(COLUMNNAME_dmgvalue);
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

	/** Set edesc.
		@param edesc edesc	  */
	public void setedesc (String edesc)
	{

		if (edesc != null && edesc.length() > 256)
		{
			log.warning("Length > 256 - truncated");
			edesc = edesc.substring(0, 256);
		}
		set_Value (COLUMNNAME_edesc, edesc);
	}

	/** Get edesc.
		@return edesc	  */
	public String getedesc () 
	{
		return (String)get_Value(COLUMNNAME_edesc);
	}

	/** Set efintnk.
		@param efintnk efintnk	  */
	public void setefintnk (BigDecimal efintnk)
	{
		set_Value (COLUMNNAME_efintnk, efintnk);
	}

	/** Get efintnk.
		@return efintnk	  */
	public BigDecimal getefintnk () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_efintnk);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set eodmtr.
		@param eodmtr eodmtr	  */
	public void seteodmtr (BigDecimal eodmtr)
	{
		set_Value (COLUMNNAME_eodmtr, eodmtr);
	}

	/** Get eodmtr.
		@return eodmtr	  */
	public BigDecimal geteodmtr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_eodmtr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set fprchsd.
		@param fprchsd fprchsd	  */
	public void setfprchsd (BigDecimal fprchsd)
	{
		set_Value (COLUMNNAME_fprchsd, fprchsd);
	}

	/** Get fprchsd.
		@return fprchsd	  */
	public BigDecimal getfprchsd () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_fprchsd);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** From_location AD_Reference_ID=1000053 */
	public static final int FROM_LOCATION_AD_Reference_ID=1000053;
	/** Set From_location.
		@param From_location From_location	  */
	public void setFrom_location (int From_location)
	{
		set_Value (COLUMNNAME_From_location, Integer.valueOf(From_location));
	}

	/** Get From_location.
		@return From_location	  */
	public int getFrom_location () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_From_location);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Fuel_Allocated.
		@param Fuel_Allocated Fuel_Allocated	  */
	public void setFuel_Allocated (BigDecimal Fuel_Allocated)
	{
		set_Value (COLUMNNAME_Fuel_Allocated, Fuel_Allocated);
	}

	/** Get Fuel_Allocated.
		@return Fuel_Allocated	  */
	public BigDecimal getFuel_Allocated () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Fuel_Allocated);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Fuel_Required.
		@param Fuel_Required Fuel_Required	  */
	public void setFuel_Required (BigDecimal Fuel_Required)
	{
		set_Value (COLUMNNAME_Fuel_Required, Fuel_Required);
	}

	/** Get Fuel_Required.
		@return Fuel_Required	  */
	public BigDecimal getFuel_Required () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Fuel_Required);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set HelperName.
		@param HelperName HelperName	  */
	public void setHelperName (String HelperName)
	{

		if (HelperName != null && HelperName.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			HelperName = HelperName.substring(0, 100);
		}
		set_Value (COLUMNNAME_HelperName, HelperName);
	}

	/** Get HelperName.
		@return HelperName	  */
	public String getHelperName () 
	{
		return (String)get_Value(COLUMNNAME_HelperName);
	}

	/** Set MobilOK.
		@param MobilOK MobilOK	  */
	public void setMobilOK (boolean MobilOK)
	{
		set_Value (COLUMNNAME_MobilOK, Boolean.valueOf(MobilOK));
	}

	/** Get MobilOK.
		@return MobilOK	  */
	public boolean isMobilOK () 
	{
		Object oo = get_Value(COLUMNNAME_MobilOK);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set process.
		@param process process	  */
	public void setprocess (boolean process)
	{
		set_Value (COLUMNNAME_process, Boolean.valueOf(process));
	}

	/** Get process.
		@return process	  */
	public boolean isprocess () 
	{
		Object oo = get_Value(COLUMNNAME_process);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set sdesc.
		@param sdesc sdesc	  */
	public void setsdesc (String sdesc)
	{

		if (sdesc != null && sdesc.length() > 256)
		{
			log.warning("Length > 256 - truncated");
			sdesc = sdesc.substring(0, 256);
		}
		set_Value (COLUMNNAME_sdesc, sdesc);
	}

	/** Get sdesc.
		@return sdesc	  */
	public String getsdesc () 
	{
		return (String)get_Value(COLUMNNAME_sdesc);
	}

	/** Set sfintnk.
		@param sfintnk sfintnk	  */
	public void setsfintnk (BigDecimal sfintnk)
	{
		set_Value (COLUMNNAME_sfintnk, sfintnk);
	}

	/** Get sfintnk.
		@return sfintnk	  */
	public BigDecimal getsfintnk () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_sfintnk);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set sodmtr.
		@param sodmtr sodmtr	  */
	public void setsodmtr (BigDecimal sodmtr)
	{
		set_Value (COLUMNNAME_sodmtr, sodmtr);
	}

	/** Get sodmtr.
		@return sodmtr	  */
	public BigDecimal getsodmtr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_sodmtr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set tmpok.
		@param tmpok tmpok	  */
	public void settmpok (boolean tmpok)
	{
		set_Value (COLUMNNAME_tmpok, Boolean.valueOf(tmpok));
	}

	/** Get tmpok.
		@return tmpok	  */
	public boolean istmpok () 
	{
		Object oo = get_Value(COLUMNNAME_tmpok);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** To_Location AD_Reference_ID=1000053 */
	public static final int TO_LOCATION_AD_Reference_ID=1000053;
	/** Set To_Location.
		@param To_Location To_Location	  */
	public void setTo_Location (int To_Location)
	{
		set_Value (COLUMNNAME_To_Location, Integer.valueOf(To_Location));
	}

	/** Get To_Location.
		@return To_Location	  */
	public int getTo_Location () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_To_Location);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set trip.
		@param trip trip	  */
	public void settrip (BigDecimal trip)
	{
		set_Value (COLUMNNAME_trip, trip);
	}

	/** Get trip.
		@return trip	  */
	public BigDecimal gettrip () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_trip);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Vehicle_Info_ID AD_Reference_ID=1000052 */
	public static final int VEHICLE_INFO_ID_AD_Reference_ID=1000052;
	/** Set Vehicle_Info_ID.
		@param Vehicle_Info_ID Vehicle_Info_ID	  */
	public void setVehicle_Info_ID (int Vehicle_Info_ID)
	{
		if (Vehicle_Info_ID < 1) 
			set_Value (COLUMNNAME_Vehicle_Info_ID, null);
		else 
			set_Value (COLUMNNAME_Vehicle_Info_ID, Integer.valueOf(Vehicle_Info_ID));
	}

	/** Get Vehicle_Info_ID.
		@return Vehicle_Info_ID	  */
	public int getVehicle_Info_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Vehicle_Info_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Vehicle_Trip.
		@param Vehicle_Trip_ID Vehicle_Trip	  */
	public void setVehicle_Trip_ID (int Vehicle_Trip_ID)
	{
		if (Vehicle_Trip_ID < 1)
			 throw new IllegalArgumentException ("Vehicle_Trip_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_Vehicle_Trip_ID, Integer.valueOf(Vehicle_Trip_ID));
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

	/** vehinsp AD_Reference_ID=1000054 */
	public static final int VEHINSP_AD_Reference_ID=1000054;
	/** Ok = Ok */
	public static final String VEHINSP_Ok = "Ok";
	/** Minor Damage = Minor Damage */
	public static final String VEHINSP_MinorDamage = "Minor Damage";
	/** Major Damage = Major Damage */
	public static final String VEHINSP_MajorDamage = "Major Damage";
	/** Set vehinsp.
		@param vehinsp vehinsp	  */
	public void setvehinsp (String vehinsp)
	{

		if (vehinsp == null || vehinsp.equals("Ok") || vehinsp.equals("Minor Damage") || vehinsp.equals("Major Damage")); else throw new IllegalArgumentException ("vehinsp Invalid value - " + vehinsp + " - Reference_ID=1000054 - Ok - Minor Damage - Major Damage");
		if (vehinsp != null && vehinsp.length() > 30)
		{
			log.warning("Length > 30 - truncated");
			vehinsp = vehinsp.substring(0, 30);
		}
		set_Value (COLUMNNAME_vehinsp, vehinsp);
	}

	/** Get vehinsp.
		@return vehinsp	  */
	public String getvehinsp () 
	{
		return (String)get_Value(COLUMNNAME_vehinsp);
	}

	/** Set Document Void.
		@param Void 
		Document Void
	  */
	public void setVoid (String Void)
	{

		if (Void != null && Void.length() > 1)
		{
			log.warning("Length > 1 - truncated");
			Void = Void.substring(0, 1);
		}
		set_Value (COLUMNNAME_Void, Void);
	}

	/** Get Document Void.
		@return Document Void
	  */
	public String getVoid () 
	{
		return (String)get_Value(COLUMNNAME_Void);
	}
	
	public void setQty (BigDecimal Qty)
	{
		set_Value (COLUMNNAME_Qty, Qty);
	}

	/** Get dmgqty.
		@return dmgqty	  */
	public BigDecimal getQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	public void setProductName (String ProductName)
	{

		if (ProductName != null && ProductName.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			ProductName = ProductName.substring(0, 255);
		}
		set_Value (COLUMNNAME_ProductName, ProductName);
	}

	/** Get HelperName.
		@return HelperName	  */
	public String getProductName () 
	{
		return (String)get_Value(COLUMNNAME_ProductName);
	}
	
	public void setDistanceCoveredGPRS (BigDecimal DistanceCoveredGPRS)
	{
		set_Value (COLUMNNAME_DistanceCoveredGPRS, DistanceCoveredGPRS);
	}

	/** Get DistanceCovered.
		@return DistanceCovered	  */
	public BigDecimal getDistanceCoveredGPRS () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DistanceCoveredGPRS);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/*
	 * 11sep2024
	 */
	public I_T_Allowance_Location getT_Allowance_Location() throws RuntimeException
    {
		return (I_T_Allowance_Location)MTable.get(getCtx(), I_T_Allowance_Location.Table_Name)
			.getPO(getT_Allowance_Location_ID(), get_TrxName());	}

	/** Set T_Allowance_Location.
		@param T_Allowance_Location_ID T_Allowance_Location	  */
	public void setT_Allowance_Location_ID (int T_Allowance_Location_ID)
	{
		if (T_Allowance_Location_ID < 1) 
			set_Value (COLUMNNAME_T_Allowance_Location_ID, null);
		else 
			set_Value (COLUMNNAME_T_Allowance_Location_ID, Integer.valueOf(T_Allowance_Location_ID));
	}

	/** Get T_Allowance_Location.
		@return T_Allowance_Location	  */
	public int getT_Allowance_Location_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Allowance_Location_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}	
	//end
}
