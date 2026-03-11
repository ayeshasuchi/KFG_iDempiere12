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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_FlockPerformance
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_FlockPerformance extends PO implements I_T_FlockPerformance, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_FlockPerformance (Properties ctx, int T_FlockPerformance_ID, String trxName)
    {
      super (ctx, T_FlockPerformance_ID, trxName);
      /** if (T_FlockPerformance_ID == 0)
        {
			setage (Env.ZERO);
			setAvgBW (Env.ZERO);
			setbreed (null);
			setDate1 (new Timestamp(System.currentTimeMillis()));
			setDateReceived (new Timestamp(System.currentTimeMillis()));
			setDateRequired (new Timestamp(System.currentTimeMillis()));
			setFarmerName (null);
			setfeedCompany (null);
			sethatcheryName (0);
			setmaxBW (Env.ZERO);
			setminBW (Env.ZERO);
			setName (null);
			setsalesOffice (0);
			setstdBW (Env.ZERO);
			setstdFCR (Env.ZERO);
			setT_FlockPerformance_ID (0);
			settotalFeedCnsmd (Env.ZERO);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_FlockPerformance (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_FlockPerformance[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Address 1.
		@param Address1 
		Address line 1 for this location
	  */
	public void setAddress1 (String Address1)
	{

		if (Address1 != null && Address1.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			Address1 = Address1.substring(0, 255);
		}
		set_Value (COLUMNNAME_Address1, Address1);
	}

	/** Get Address 1.
		@return Address line 1 for this location
	  */
	public String getAddress1 () 
	{
		return (String)get_Value(COLUMNNAME_Address1);
	}

	/** Set Age.
		@param age Age	  */
	public void setage (BigDecimal age)
	{
		if (age == null)
			throw new IllegalArgumentException ("age is mandatory.");
		set_Value (COLUMNNAME_age, age);
	}

	/** Get Age.
		@return Age	  */
	public BigDecimal getage () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_age);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Avg BW.
		@param AvgBW Avg BW	  */
	public void setAvgBW (BigDecimal AvgBW)
	{
		if (AvgBW == null)
			throw new IllegalArgumentException ("AvgBW is mandatory.");
		set_Value (COLUMNNAME_AvgBW, AvgBW);
	}

	/** Get Avg BW.
		@return Avg BW	  */
	public BigDecimal getAvgBW () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AvgBW);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** breed AD_Reference_ID=1000055 */
	public static final int BREED_AD_Reference_ID=1000055;
	/** Arbor Acres = Arbor Acres */
	public static final String BREED_ArborAcres = "Arbor Acres";
	/** Cobb = Cobb */
	public static final String BREED_Cobb = "Cobb";
	/** Set Breed.
		@param breed Breed	  */
	public void setbreed (String breed)
	{
		if (breed == null) throw new IllegalArgumentException ("breed is mandatory");
		if (breed.equals("Arbor Acres") || breed.equals("Cobb")); else throw new IllegalArgumentException ("breed Invalid value - " + breed + " - Reference_ID=1000055 - Arbor Acres - Cobb");
		if (breed.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			breed = breed.substring(0, 100);
		}
		set_Value (COLUMNNAME_breed, breed);
	}

	/** Get Breed.
		@return Breed	  */
	public String getbreed () 
	{
		return (String)get_Value(COLUMNNAME_breed);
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

	/** Set Date received.
		@param DateReceived 
		Date a product was received
	  */
	public void setDateReceived (Timestamp DateReceived)
	{
		if (DateReceived == null)
			throw new IllegalArgumentException ("DateReceived is mandatory.");
		set_Value (COLUMNNAME_DateReceived, DateReceived);
	}

	/** Get Date received.
		@return Date a product was received
	  */
	public Timestamp getDateReceived () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateReceived);
	}

	/** Set Date Required.
		@param DateRequired 
		Date when required
	  */
	public void setDateRequired (Timestamp DateRequired)
	{
		if (DateRequired == null)
			throw new IllegalArgumentException ("DateRequired is mandatory.");
		set_Value (COLUMNNAME_DateRequired, DateRequired);
	}

	/** Get Date Required.
		@return Date when required
	  */
	public Timestamp getDateRequired () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateRequired);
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

	/** Set Farmer Name.
		@param FarmerName Farmer Name	  */
	public void setFarmerName (String FarmerName)
	{
		if (FarmerName == null)
			throw new IllegalArgumentException ("FarmerName is mandatory.");

		if (FarmerName.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			FarmerName = FarmerName.substring(0, 60);
		}
		set_Value (COLUMNNAME_FarmerName, FarmerName);
	}

	/** Get Farmer Name.
		@return Farmer Name	  */
	public String getFarmerName () 
	{
		return (String)get_Value(COLUMNNAME_FarmerName);
	}

	/** feedCompany AD_Reference_ID=1000054 */
	public static final int FEEDCOMPANY_AD_Reference_ID=1000054;
	/** Thakurgaon Feed Mill = Thakurgaon Feed Mill */
	public static final String FEEDCOMPANY_ThakurgaonFeedMill = "Thakurgaon Feed Mill";
	/** Gojaria  Feed Mill = Gojaria Feed Mill */
	public static final String FEEDCOMPANY_GojariaFeedMill = "Gojaria Feed Mill";
	/** Bhola  Feed Mill = Bhola  Feed Mill */
	public static final String FEEDCOMPANY_BholaFeedMill = "Bhola  Feed Mill";
	/** Panchagor Feed Mill = Panchagor Feed Mill */
	public static final String FEEDCOMPANY_PanchagorFeedMill = "Panchagor Feed Mill";
	/** Other = Other */
	public static final String FEEDCOMPANY_Other = "Other";
	/** Set Feed Company.
		@param feedCompany Feed Company	  */
	public void setfeedCompany (String feedCompany)
	{
		if (feedCompany == null) throw new IllegalArgumentException ("feedCompany is mandatory");
		if (feedCompany.equals("Thakurgaon Feed Mill") || feedCompany.equals("Gojaria Feed Mill") || feedCompany.equals("Bhola  Feed Mill") || feedCompany.equals("Panchagor Feed Mill") || feedCompany.equals("Other")); else throw new IllegalArgumentException ("feedCompany Invalid value - " + feedCompany + " - Reference_ID=1000054 - Thakurgaon Feed Mill - Gojaria Feed Mill - Bhola  Feed Mill - Panchagor Feed Mill - Other");
		if (feedCompany.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			feedCompany = feedCompany.substring(0, 60);
		}
		set_Value (COLUMNNAME_feedCompany, feedCompany);
	}

	/** Get Feed Company.
		@return Feed Company	  */
	public String getfeedCompany () 
	{
		return (String)get_Value(COLUMNNAME_feedCompany);
	}

	/** Set Feed Type.
		@param feedType Feed Type	  */
	public void setfeedType (String feedType)
	{

		if (feedType != null && feedType.length() > 50)
		{
			log.warning("Length > 50 - truncated");
			feedType = feedType.substring(0, 50);
		}
		set_Value (COLUMNNAME_feedType, feedType);
	}

	/** Get Feed Type.
		@return Feed Type	  */
	public String getfeedType () 
	{
		return (String)get_Value(COLUMNNAME_feedType);
	}

	/** Set Flock Size.
		@param flockSize Flock Size	  */
	public void setflockSize (BigDecimal flockSize)
	{
		set_Value (COLUMNNAME_flockSize, flockSize);
	}

	/** Get Flock Size.
		@return Flock Size	  */
	public BigDecimal getflockSize () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_flockSize);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** hatcheryName AD_Reference_ID=1000048 */
	public static final int HATCHERYNAME_AD_Reference_ID=1000048;
	/** Set Hatchery Name.
		@param hatcheryName Hatchery Name	  */
	public void sethatcheryName (int hatcheryName)
	{
		set_Value (COLUMNNAME_hatcheryName, Integer.valueOf(hatcheryName));
	}

	/** Get Hatchery Name.
		@return Hatchery Name	  */
	public int gethatcheryName () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_hatcheryName);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Lifting Date.
		@param liftDate Lifting Date	  */
	public void setliftDate (Timestamp liftDate)
	{
		set_Value (COLUMNNAME_liftDate, liftDate);
	}

	/** Get Lifting Date.
		@return Lifting Date	  */
	public Timestamp getliftDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_liftDate);
	}

	/** Set Management Condition.
		@param managementCond Management Condition	  */
	public void setmanagementCond (String managementCond)
	{

		if (managementCond != null && managementCond.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			managementCond = managementCond.substring(0, 100);
		}
		set_Value (COLUMNNAME_managementCond, managementCond);
	}

	/** Get Management Condition.
		@return Management Condition	  */
	public String getmanagementCond () 
	{
		return (String)get_Value(COLUMNNAME_managementCond);
	}

	/** Set Max BW.
		@param maxBW Max BW	  */
	public void setmaxBW (BigDecimal maxBW)
	{
		if (maxBW == null)
			throw new IllegalArgumentException ("maxBW is mandatory.");
		set_Value (COLUMNNAME_maxBW, maxBW);
	}

	/** Get Max BW.
		@return Max BW	  */
	public BigDecimal getmaxBW () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_maxBW);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Min BW.
		@param minBW Min BW	  */
	public void setminBW (BigDecimal minBW)
	{
		if (minBW == null)
			throw new IllegalArgumentException ("minBW is mandatory.");
		set_Value (COLUMNNAME_minBW, minBW);
	}

	/** Get Min BW.
		@return Min BW	  */
	public BigDecimal getminBW () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_minBW);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Mobile Number.
		@param MobileNumber 
		Mobile Number
	  */
	public void setMobileNumber (String MobileNumber)
	{

		if (MobileNumber != null && MobileNumber.length() > 20)
		{
			log.warning("Length > 20 - truncated");
			MobileNumber = MobileNumber.substring(0, 20);
		}
		set_Value (COLUMNNAME_MobileNumber, MobileNumber);
	}

	/** Get Mobile Number.
		@return Mobile Number
	  */
	public String getMobileNumber () 
	{
		return (String)get_Value(COLUMNNAME_MobileNumber);
	}

	/** Set MortalityQty.
		@param MortalityQty 
		MortalityQty
	  */
	public void setMortalityQty (BigDecimal MortalityQty)
	{
		set_Value (COLUMNNAME_MortalityQty, MortalityQty);
	}

	/** Get MortalityQty.
		@return MortalityQty
	  */
	public BigDecimal getMortalityQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MortalityQty);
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
		if (Name == null)
			throw new IllegalArgumentException ("Name is mandatory.");

		if (Name.length() > 60)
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

	/** Set Remarks.
		@param remarks Remarks	  */
	public void setremarks (String remarks)
	{

		if (remarks != null && remarks.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			remarks = remarks.substring(0, 255);
		}
		set_Value (COLUMNNAME_remarks, remarks);
	}

	/** Get Remarks.
		@return Remarks	  */
	public String getremarks () 
	{
		return (String)get_Value(COLUMNNAME_remarks);
	}

	/** salesOffice AD_Reference_ID=1000048 */
	public static final int SALESOFFICE_AD_Reference_ID=1000048;
	/** Set Region / Sales Office.
		@param salesOffice Region / Sales Office	  */
	public void setsalesOffice (int salesOffice)
	{
		set_Value (COLUMNNAME_salesOffice, Integer.valueOf(salesOffice));
	}

	/** Get Region / Sales Office.
		@return Region / Sales Office	  */
	public int getsalesOffice () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_salesOffice);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Std BW.
		@param stdBW Std BW	  */
	public void setstdBW (BigDecimal stdBW)
	{
		if (stdBW == null)
			throw new IllegalArgumentException ("stdBW is mandatory.");
		set_Value (COLUMNNAME_stdBW, stdBW);
	}

	/** Get Std BW.
		@return Std BW	  */
	public BigDecimal getstdBW () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_stdBW);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set STD FCR.
		@param stdFCR STD FCR	  */
	public void setstdFCR (BigDecimal stdFCR)
	{
		if (stdFCR == null)
			throw new IllegalArgumentException ("stdFCR is mandatory.");
		set_Value (COLUMNNAME_stdFCR, stdFCR);
	}

	/** Get STD FCR.
		@return STD FCR	  */
	public BigDecimal getstdFCR () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_stdFCR);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_FlockPerformance.
		@param T_FlockPerformance_ID T_FlockPerformance	  */
	public void setT_FlockPerformance_ID (int T_FlockPerformance_ID)
	{
		if (T_FlockPerformance_ID < 1)
			 throw new IllegalArgumentException ("T_FlockPerformance_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_FlockPerformance_ID, Integer.valueOf(T_FlockPerformance_ID));
	}

	/** Get T_FlockPerformance.
		@return T_FlockPerformance	  */
	public int getT_FlockPerformance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FlockPerformance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Total Feed Consumed.
		@param totalFeedCnsmd Total Feed Consumed	  */
	public void settotalFeedCnsmd (BigDecimal totalFeedCnsmd)
	{
		if (totalFeedCnsmd == null)
			throw new IllegalArgumentException ("totalFeedCnsmd is mandatory.");
		set_Value (COLUMNNAME_totalFeedCnsmd, totalFeedCnsmd);
	}

	/** Get Total Feed Consumed.
		@return Total Feed Consumed	  */
	public BigDecimal gettotalFeedCnsmd () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_totalFeedCnsmd);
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

	/** Set Week No.
		@param weekNo Week No	  */
	public void setweekNo (String weekNo)
	{

		if (weekNo != null && weekNo.length() > 30)
		{
			log.warning("Length > 30 - truncated");
			weekNo = weekNo.substring(0, 30);
		}
		set_Value (COLUMNNAME_weekNo, weekNo);
	}

	/** Get Week No.
		@return Week No	  */
	public String getweekNo () 
	{
		return (String)get_Value(COLUMNNAME_weekNo);
	}
}