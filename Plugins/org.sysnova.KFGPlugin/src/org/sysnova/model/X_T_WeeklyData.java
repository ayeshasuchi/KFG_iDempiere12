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

/** Generated Model for T_WeeklyData
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_WeeklyData extends PO implements I_T_WeeklyData, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_WeeklyData (Properties ctx, int T_WeeklyData_ID, String trxName)
    {
      super (ctx, T_WeeklyData_ID, trxName);
      /** if (T_WeeklyData_ID == 0)
        {
			setIsAdult (false);
// N
			setT_WeeklyData_ID (0);
			setWeek_No (0);
        } */
    }

    /** Load Constructor */
    public X_T_WeeklyData (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_WeeklyData[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set day_count.
		@param day_count day_count	  */
	public void setday_count (int day_count)
	{
		set_Value (COLUMNNAME_day_count, Integer.valueOf(day_count));
	}

	/** Get day_count.
		@return day_count	  */
	public int getday_count () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_day_count);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Egg_M_Product_ID AD_Reference_ID=1000045 */
	public static final int EGG_M_PRODUCT_ID_AD_Reference_ID=1000045;
	/** Set Egg_M_Product_ID.
		@param Egg_M_Product_ID Egg_M_Product_ID	  */
	public void setEgg_M_Product_ID (int Egg_M_Product_ID)
	{
		if (Egg_M_Product_ID < 1) 
			set_Value (COLUMNNAME_Egg_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_Egg_M_Product_ID, Integer.valueOf(Egg_M_Product_ID));
	}

	/** Get Egg_M_Product_ID.
		@return Egg_M_Product_ID	  */
	public int getEgg_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Egg_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set EggQty.
		@param EggQty EggQty	  */
	public void setEggQty (BigDecimal EggQty)
	{
		set_Value (COLUMNNAME_EggQty, EggQty);
	}

	/** Get EggQty.
		@return EggQty	  */
	public BigDecimal getEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_EggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLF_BirdQty.
		@param FLF_BirdQty FLF_BirdQty	  */
	public void setFLF_BirdQty (BigDecimal FLF_BirdQty)
	{
		set_Value (COLUMNNAME_FLF_BirdQty, FLF_BirdQty);
	}

	/** Get FLF_BirdQty.
		@return FLF_BirdQty	  */
	public BigDecimal getFLF_BirdQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLF_BirdQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLF_BodyWeight.
		@param FLF_BodyWeight FLF_BodyWeight	  */
	public void setFLF_BodyWeight (BigDecimal FLF_BodyWeight)
	{
		set_Value (COLUMNNAME_FLF_BodyWeight, FLF_BodyWeight);
	}

	/** Get FLF_BodyWeight.
		@return FLF_BodyWeight	  */
	public BigDecimal getFLF_BodyWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLF_BodyWeight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set FLF_BodyWeight.
	@param FLF_BodyWeight FLF_BodyWeight	  */
	public void setEGG_Weight (BigDecimal EGG_Weight)
	{
		set_Value (COLUMNNAME_EGG_Weight, EGG_Weight);
	}

	/** Get FLF_BodyWeight.
	@return FLF_BodyWeight	  */
	public BigDecimal getEGG_Weight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_EGG_Weight);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/** Set FLF_Feedconsumption.
		@param FLF_Feedconsumption FLF_Feedconsumption	  */
	public void setFLF_Feedconsumption (BigDecimal FLF_Feedconsumption)
	{
		set_Value (COLUMNNAME_FLF_Feedconsumption, FLF_Feedconsumption);
	}

	/** Get FLF_Feedconsumption.
		@return FLF_Feedconsumption	  */
	public BigDecimal getFLF_Feedconsumption () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLF_Feedconsumption);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLF_Mortality.
		@param FLF_Mortality FLF_Mortality	  */
	public void setFLF_Mortality (BigDecimal FLF_Mortality)
	{
		set_Value (COLUMNNAME_FLF_Mortality, FLF_Mortality);
	}

	/** Get FLF_Mortality.
		@return FLF_Mortality	  */
	public BigDecimal getFLF_Mortality () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLF_Mortality);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set A_HatchedEggQty.
	@param A_HatchedEggQty	  */
	public void setA_HatchedEggQty (BigDecimal A_HatchedEggQty)
	{
		set_Value (COLUMNNAME_A_HatchedEggQty, A_HatchedEggQty);
	}

	/** Get A_HatchedEggQty.
	@return A_HatchedEggQty	  */
	public BigDecimal getA_HatchedEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_A_HatchedEggQty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	/** Set B_HatchedEggQty.
	@param A_HatchedEggQty	  */
	public void setB_HatchedEggQty (BigDecimal B_HatchedEggQty)
	{
		set_Value (COLUMNNAME_B_HatchedEggQty, B_HatchedEggQty);
	}

	/** Get B_HatchedEggQty.
	@return B_HatchedEggQty	  */
	public BigDecimal getB_HatchedEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_B_HatchedEggQty);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	

	/** FLF_M_Product_ID AD_Reference_ID=1000045 */
	public static final int FLF_M_PRODUCT_ID_AD_Reference_ID=1000045;
	/** Set FLF_M_Product_ID.
		@param FLF_M_Product_ID FLF_M_Product_ID	  */
	public void setFLF_M_Product_ID (int FLF_M_Product_ID)
	{
		if (FLF_M_Product_ID < 1) 
			set_Value (COLUMNNAME_FLF_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_FLF_M_Product_ID, Integer.valueOf(FLF_M_Product_ID));
	}

	/** Get FLF_M_Product_ID.
		@return FLF_M_Product_ID	  */
	public int getFLF_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_FLF_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set FLF_OpeningQty.
		@param FLF_OpeningQty 
		FLF_OpeningQty
	  */
	public void setFLF_OpeningQty (BigDecimal FLF_OpeningQty)
	{
		set_Value (COLUMNNAME_FLF_OpeningQty, FLF_OpeningQty);
	}

	/** Get FLF_OpeningQty.
		@return FLF_OpeningQty
	  */
	public BigDecimal getFLF_OpeningQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLF_OpeningQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLF_PurchaseQty.
		@param FLF_PurchaseQty FLF_PurchaseQty	  */
	public void setFLF_PurchaseQty (BigDecimal FLF_PurchaseQty)
	{
		set_Value (COLUMNNAME_FLF_PurchaseQty, FLF_PurchaseQty);
	}

	/** Get FLF_PurchaseQty.
		@return FLF_PurchaseQty	  */
	public BigDecimal getFLF_PurchaseQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLF_PurchaseQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLF_SoldQty.
		@param FLF_SoldQty FLF_SoldQty	  */
	public void setFLF_SoldQty (BigDecimal FLF_SoldQty)
	{
		set_Value (COLUMNNAME_FLF_SoldQty, FLF_SoldQty);
	}

	/** Get FLF_SoldQty.
		@return FLF_SoldQty	  */
	public BigDecimal getFLF_SoldQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLF_SoldQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLF_TotalBirdQty.
		@param FLF_TotalBirdQty FLF_TotalBirdQty	  */
	public void setFLF_TotalBirdQty (BigDecimal FLF_TotalBirdQty)
	{
		set_Value (COLUMNNAME_FLF_TotalBirdQty, FLF_TotalBirdQty);
	}

	/** Get FLF_TotalBirdQty.
		@return FLF_TotalBirdQty	  */
	public BigDecimal getFLF_TotalBirdQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLF_TotalBirdQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLF_Uniformity.
		@param FLF_Uniformity FLF_Uniformity	  */
	public void setFLF_Uniformity (BigDecimal FLF_Uniformity)
	{
		set_Value (COLUMNNAME_FLF_Uniformity, FLF_Uniformity);
	}

	/** Get FLF_Uniformity.
		@return FLF_Uniformity	  */
	public BigDecimal getFLF_Uniformity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLF_Uniformity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLM_BirdQty.
		@param FLM_BirdQty FLM_BirdQty	  */
	public void setFLM_BirdQty (BigDecimal FLM_BirdQty)
	{
		set_Value (COLUMNNAME_FLM_BirdQty, FLM_BirdQty);
	}

	/** Get FLM_BirdQty.
		@return FLM_BirdQty	  */
	public BigDecimal getFLM_BirdQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLM_BirdQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLM_BodyWeight.
		@param FLM_BodyWeight FLM_BodyWeight	  */
	public void setFLM_BodyWeight (BigDecimal FLM_BodyWeight)
	{
		set_Value (COLUMNNAME_FLM_BodyWeight, FLM_BodyWeight);
	}

	/** Get FLM_BodyWeight.
		@return FLM_BodyWeight	  */
	public BigDecimal getFLM_BodyWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLM_BodyWeight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLM_Feedconsumption.
		@param FLM_Feedconsumption FLM_Feedconsumption	  */
	public void setFLM_Feedconsumption (BigDecimal FLM_Feedconsumption)
	{
		set_Value (COLUMNNAME_FLM_Feedconsumption, FLM_Feedconsumption);
	}

	/** Get FLM_Feedconsumption.
		@return FLM_Feedconsumption	  */
	public BigDecimal getFLM_Feedconsumption () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLM_Feedconsumption);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLM_Mortality.
		@param FLM_Mortality FLM_Mortality	  */
	public void setFLM_Mortality (BigDecimal FLM_Mortality)
	{
		set_Value (COLUMNNAME_FLM_Mortality, FLM_Mortality);
	}

	/** Get FLM_Mortality.
		@return FLM_Mortality	  */
	public BigDecimal getFLM_Mortality () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLM_Mortality);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** FLM_M_Product_ID AD_Reference_ID=1000045 */
	public static final int FLM_M_PRODUCT_ID_AD_Reference_ID=1000045;
	/** Set FLM_M_Product_ID.
		@param FLM_M_Product_ID FLM_M_Product_ID	  */
	public void setFLM_M_Product_ID (int FLM_M_Product_ID)
	{
		if (FLM_M_Product_ID < 1) 
			set_Value (COLUMNNAME_FLM_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_FLM_M_Product_ID, Integer.valueOf(FLM_M_Product_ID));
	}

	/** Get FLM_M_Product_ID.
		@return FLM_M_Product_ID	  */
	public int getFLM_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_FLM_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set FLM_OpeningQty.
		@param FLM_OpeningQty 
		FLM_OpeningQty
	  */
	public void setFLM_OpeningQty (BigDecimal FLM_OpeningQty)
	{
		set_Value (COLUMNNAME_FLM_OpeningQty, FLM_OpeningQty);
	}

	/** Get FLM_OpeningQty.
		@return FLM_OpeningQty
	  */
	public BigDecimal getFLM_OpeningQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLM_OpeningQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLM_PurchaseQty.
		@param FLM_PurchaseQty FLM_PurchaseQty	  */
	public void setFLM_PurchaseQty (BigDecimal FLM_PurchaseQty)
	{
		set_Value (COLUMNNAME_FLM_PurchaseQty, FLM_PurchaseQty);
	}

	/** Get FLM_PurchaseQty.
		@return FLM_PurchaseQty	  */
	public BigDecimal getFLM_PurchaseQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLM_PurchaseQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLM_SoldQty.
		@param FLM_SoldQty FLM_SoldQty	  */
	public void setFLM_SoldQty (BigDecimal FLM_SoldQty)
	{
		set_Value (COLUMNNAME_FLM_SoldQty, FLM_SoldQty);
	}

	/** Get FLM_SoldQty.
		@return FLM_SoldQty	  */
	public BigDecimal getFLM_SoldQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLM_SoldQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLM_TotalBirdQty.
		@param FLM_TotalBirdQty FLM_TotalBirdQty	  */
	public void setFLM_TotalBirdQty (BigDecimal FLM_TotalBirdQty)
	{
		set_Value (COLUMNNAME_FLM_TotalBirdQty, FLM_TotalBirdQty);
	}

	/** Get FLM_TotalBirdQty.
		@return FLM_TotalBirdQty	  */
	public BigDecimal getFLM_TotalBirdQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLM_TotalBirdQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set FLM_Uniformity.
		@param FLM_Uniformity FLM_Uniformity	  */
	public void setFLM_Uniformity (BigDecimal FLM_Uniformity)
	{
		set_Value (COLUMNNAME_FLM_Uniformity, FLM_Uniformity);
	}

	/** Get FLM_Uniformity.
		@return FLM_Uniformity	  */
	public BigDecimal getFLM_Uniformity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FLM_Uniformity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set flock_no.
		@param flock_no flock_no	  */
	public void setflock_no (String flock_no)
	{

		if (flock_no != null && flock_no.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			flock_no = flock_no.substring(0, 100);
		}
		set_Value (COLUMNNAME_flock_no, flock_no);
	}

	/** Get flock_no.
		@return flock_no	  */
	public String getflock_no () 
	{
		return (String)get_Value(COLUMNNAME_flock_no);
	}

	/** Hatched_Egg_M_Product_ID AD_Reference_ID=1000045 */
	public static final int HATCHED_EGG_M_PRODUCT_ID_AD_Reference_ID=1000045;
	/** Set Hatched_Egg_M_Product_ID.
		@param Hatched_Egg_M_Product_ID Hatched_Egg_M_Product_ID	  */
	public void setHatched_Egg_M_Product_ID (int Hatched_Egg_M_Product_ID)
	{
		if (Hatched_Egg_M_Product_ID < 1) 
			set_Value (COLUMNNAME_Hatched_Egg_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_Hatched_Egg_M_Product_ID, Integer.valueOf(Hatched_Egg_M_Product_ID));
	}

	/** Get Hatched_Egg_M_Product_ID.
		@return Hatched_Egg_M_Product_ID	  */
	public int getHatched_Egg_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Hatched_Egg_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Hatched Egg Qty.
		@param Hatched_EggQty Hatched Egg Qty	  */
	public void setHatched_EggQty (BigDecimal Hatched_EggQty)
	{
		set_Value (COLUMNNAME_Hatched_EggQty, Hatched_EggQty);
	}

	/** Get Hatched Egg Qty.
		@return Hatched Egg Qty	  */
	public BigDecimal getHatched_EggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Hatched_EggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set IsAdult.
		@param IsAdult IsAdult	  */
	public void setIsAdult (boolean IsAdult)
	{
		set_Value (COLUMNNAME_IsAdult, Boolean.valueOf(IsAdult));
	}

	/** Get IsAdult.
		@return IsAdult	  */
	public boolean isAdult () 
	{
		Object oo = get_Value(COLUMNNAME_IsAdult);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** M_Egg_M_Product_ID AD_Reference_ID=1000045 */
	public static final int M_EGG_M_PRODUCT_ID_AD_Reference_ID=1000045;
	/** Set M_Egg_M_Product_ID.
		@param M_Egg_M_Product_ID M_Egg_M_Product_ID	  */
	public void setM_Egg_M_Product_ID (int M_Egg_M_Product_ID)
	{
		if (M_Egg_M_Product_ID < 1) 
			set_Value (COLUMNNAME_M_Egg_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_M_Egg_M_Product_ID, Integer.valueOf(M_Egg_M_Product_ID));
	}

	/** Get M_Egg_M_Product_ID.
		@return M_Egg_M_Product_ID	  */
	public int getM_Egg_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Egg_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_EggQty.
		@param M_EggQty M_EggQty	  */
	public void setM_EggQty (BigDecimal M_EggQty)
	{
		set_Value (COLUMNNAME_M_EggQty, M_EggQty);
	}

	/** Get M_EggQty.
		@return M_EggQty	  */
	public BigDecimal getM_EggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_M_EggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** MHatched_Egg_M_Product_ID AD_Reference_ID=1000045 */
	public static final int MHATCHED_EGG_M_PRODUCT_ID_AD_Reference_ID=1000045;
	/** Set MHatched_Egg_M_Product_ID.
		@param MHatched_Egg_M_Product_ID MHatched_Egg_M_Product_ID	  */
	public void setMHatched_Egg_M_Product_ID (int MHatched_Egg_M_Product_ID)
	{
		if (MHatched_Egg_M_Product_ID < 1) 
			set_Value (COLUMNNAME_MHatched_Egg_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_MHatched_Egg_M_Product_ID, Integer.valueOf(MHatched_Egg_M_Product_ID));
	}

	/** Get MHatched_Egg_M_Product_ID.
		@return MHatched_Egg_M_Product_ID	  */
	public int getMHatched_Egg_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_MHatched_Egg_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set MHatched_EggQty.
		@param MHatched_EggQty MHatched_EggQty	  */
	public void setMHatched_EggQty (BigDecimal MHatched_EggQty)
	{
		set_Value (COLUMNNAME_MHatched_EggQty, MHatched_EggQty);
	}

	/** Get MHatched_EggQty.
		@return MHatched_EggQty	  */
	public BigDecimal getMHatched_EggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MHatched_EggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLF_BirdQty.
		@param MLF_BirdQty MLF_BirdQty	  */
	public void setMLF_BirdQty (BigDecimal MLF_BirdQty)
	{
		set_Value (COLUMNNAME_MLF_BirdQty, MLF_BirdQty);
	}

	/** Get MLF_BirdQty.
		@return MLF_BirdQty	  */
	public BigDecimal getMLF_BirdQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLF_BirdQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLF_BodyWeight.
		@param MLF_BodyWeight MLF_BodyWeight	  */
	public void setMLF_BodyWeight (BigDecimal MLF_BodyWeight)
	{
		set_Value (COLUMNNAME_MLF_BodyWeight, MLF_BodyWeight);
	}

	/** Get MLF_BodyWeight.
		@return MLF_BodyWeight	  */
	public BigDecimal getMLF_BodyWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLF_BodyWeight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLF_Feedconsumption.
		@param MLF_Feedconsumption MLF_Feedconsumption	  */
	public void setMLF_Feedconsumption (BigDecimal MLF_Feedconsumption)
	{
		set_Value (COLUMNNAME_MLF_Feedconsumption, MLF_Feedconsumption);
	}

	/** Get MLF_Feedconsumption.
		@return MLF_Feedconsumption	  */
	public BigDecimal getMLF_Feedconsumption () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLF_Feedconsumption);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLF_Mortality.
		@param MLF_Mortality MLF_Mortality	  */
	public void setMLF_Mortality (BigDecimal MLF_Mortality)
	{
		set_Value (COLUMNNAME_MLF_Mortality, MLF_Mortality);
	}

	/** Get MLF_Mortality.
		@return MLF_Mortality	  */
	public BigDecimal getMLF_Mortality () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLF_Mortality);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** MLF_M_Product_ID AD_Reference_ID=1000045 */
	public static final int MLF_M_PRODUCT_ID_AD_Reference_ID=1000045;
	/** Set MLF_M_Product_ID.
		@param MLF_M_Product_ID MLF_M_Product_ID	  */
	public void setMLF_M_Product_ID (int MLF_M_Product_ID)
	{
		if (MLF_M_Product_ID < 1) 
			set_Value (COLUMNNAME_MLF_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_MLF_M_Product_ID, Integer.valueOf(MLF_M_Product_ID));
	}

	/** Get MLF_M_Product_ID.
		@return MLF_M_Product_ID	  */
	public int getMLF_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_MLF_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set MLF_PurchaseQty.
		@param MLF_PurchaseQty MLF_PurchaseQty	  */
	public void setMLF_PurchaseQty (BigDecimal MLF_PurchaseQty)
	{
		set_Value (COLUMNNAME_MLF_PurchaseQty, MLF_PurchaseQty);
	}

	/** Get MLF_PurchaseQty.
		@return MLF_PurchaseQty	  */
	public BigDecimal getMLF_PurchaseQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLF_PurchaseQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLF_SoldQty.
		@param MLF_SoldQty MLF_SoldQty	  */
	public void setMLF_SoldQty (BigDecimal MLF_SoldQty)
	{
		set_Value (COLUMNNAME_MLF_SoldQty, MLF_SoldQty);
	}

	/** Get MLF_SoldQty.
		@return MLF_SoldQty	  */
	public BigDecimal getMLF_SoldQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLF_SoldQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLF_TotalBirdQty.
		@param MLF_TotalBirdQty MLF_TotalBirdQty	  */
	public void setMLF_TotalBirdQty (BigDecimal MLF_TotalBirdQty)
	{
		set_Value (COLUMNNAME_MLF_TotalBirdQty, MLF_TotalBirdQty);
	}

	/** Get MLF_TotalBirdQty.
		@return MLF_TotalBirdQty	  */
	public BigDecimal getMLF_TotalBirdQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLF_TotalBirdQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLF_Uniformity.
		@param MLF_Uniformity MLF_Uniformity	  */
	public void setMLF_Uniformity (BigDecimal MLF_Uniformity)
	{
		set_Value (COLUMNNAME_MLF_Uniformity, MLF_Uniformity);
	}

	/** Get MLF_Uniformity.
		@return MLF_Uniformity	  */
	public BigDecimal getMLF_Uniformity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLF_Uniformity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLM_BirdQty.
		@param MLM_BirdQty MLM_BirdQty	  */
	public void setMLM_BirdQty (BigDecimal MLM_BirdQty)
	{
		set_Value (COLUMNNAME_MLM_BirdQty, MLM_BirdQty);
	}

	/** Get MLM_BirdQty.
		@return MLM_BirdQty	  */
	public BigDecimal getMLM_BirdQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLM_BirdQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLM_BodyWeight.
		@param MLM_BodyWeight MLM_BodyWeight	  */
	public void setMLM_BodyWeight (BigDecimal MLM_BodyWeight)
	{
		set_Value (COLUMNNAME_MLM_BodyWeight, MLM_BodyWeight);
	}

	/** Get MLM_BodyWeight.
		@return MLM_BodyWeight	  */
	public BigDecimal getMLM_BodyWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLM_BodyWeight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLM_Feedconsumption.
		@param MLM_Feedconsumption MLM_Feedconsumption	  */
	public void setMLM_Feedconsumption (BigDecimal MLM_Feedconsumption)
	{
		set_Value (COLUMNNAME_MLM_Feedconsumption, MLM_Feedconsumption);
	}

	/** Get MLM_Feedconsumption.
		@return MLM_Feedconsumption	  */
	public BigDecimal getMLM_Feedconsumption () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLM_Feedconsumption);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLM_Mortality.
		@param MLM_Mortality MLM_Mortality	  */
	public void setMLM_Mortality (BigDecimal MLM_Mortality)
	{
		set_Value (COLUMNNAME_MLM_Mortality, MLM_Mortality);
	}

	/** Get MLM_Mortality.
		@return MLM_Mortality	  */
	public BigDecimal getMLM_Mortality () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLM_Mortality);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** MLM_M_Product_ID AD_Reference_ID=1000045 */
	public static final int MLM_M_PRODUCT_ID_AD_Reference_ID=1000045;
	/** Set MLM_M_Product_ID.
		@param MLM_M_Product_ID MLM_M_Product_ID	  */
	public void setMLM_M_Product_ID (int MLM_M_Product_ID)
	{
		if (MLM_M_Product_ID < 1) 
			set_Value (COLUMNNAME_MLM_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_MLM_M_Product_ID, Integer.valueOf(MLM_M_Product_ID));
	}

	/** Get MLM_M_Product_ID.
		@return MLM_M_Product_ID	  */
	public int getMLM_M_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_MLM_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set MLM_PurchaseQty.
		@param MLM_PurchaseQty MLM_PurchaseQty	  */
	public void setMLM_PurchaseQty (BigDecimal MLM_PurchaseQty)
	{
		set_Value (COLUMNNAME_MLM_PurchaseQty, MLM_PurchaseQty);
	}

	/** Get MLM_PurchaseQty.
		@return MLM_PurchaseQty	  */
	public BigDecimal getMLM_PurchaseQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLM_PurchaseQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLM_SoldQty.
		@param MLM_SoldQty MLM_SoldQty	  */
	public void setMLM_SoldQty (BigDecimal MLM_SoldQty)
	{
		set_Value (COLUMNNAME_MLM_SoldQty, MLM_SoldQty);
	}

	/** Get MLM_SoldQty.
		@return MLM_SoldQty	  */
	public BigDecimal getMLM_SoldQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLM_SoldQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLM_TotalBirdQty.
		@param MLM_TotalBirdQty MLM_TotalBirdQty	  */
	public void setMLM_TotalBirdQty (BigDecimal MLM_TotalBirdQty)
	{
		set_Value (COLUMNNAME_MLM_TotalBirdQty, MLM_TotalBirdQty);
	}

	/** Get MLM_TotalBirdQty.
		@return MLM_TotalBirdQty	  */
	public BigDecimal getMLM_TotalBirdQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLM_TotalBirdQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set MLM_Uniformity.
		@param MLM_Uniformity MLM_Uniformity	  */
	public void setMLM_Uniformity (BigDecimal MLM_Uniformity)
	{
		set_Value (COLUMNNAME_MLM_Uniformity, MLM_Uniformity);
	}

	/** Get MLM_Uniformity.
		@return MLM_Uniformity	  */
	public BigDecimal getMLM_Uniformity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MLM_Uniformity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_M_Locator getM_Locator() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_Locator.Table_Name);
        I_M_Locator result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Locator)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_Locator_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Locator.
		@param M_Locator_ID 
		Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1) 
			set_Value (COLUMNNAME_M_Locator_ID, null);
		else 
			set_Value (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
	}

	/** Get Locator.
		@return Warehouse Locator
	  */
	public int getM_Locator_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_SetterEggQty.
		@param M_SetterEggQty M_SetterEggQty	  */
	public void setM_SetterEggQty (BigDecimal M_SetterEggQty)
	{
		set_Value (COLUMNNAME_M_SetterEggQty, M_SetterEggQty);
	}

	/** Get M_SetterEggQty.
		@return M_SetterEggQty	  */
	public BigDecimal getM_SetterEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_M_SetterEggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set SetterEggQty.
		@param SetterEggQty SetterEggQty	  */
	public void setSetterEggQty (BigDecimal SetterEggQty)
	{
		set_Value (COLUMNNAME_SetterEggQty, SetterEggQty);
	}

	/** Get SetterEggQty.
		@return SetterEggQty	  */
	public BigDecimal getSetterEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SetterEggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_WeeklyData.
		@param T_WeeklyData_ID T_WeeklyData	  */
	public void setT_WeeklyData_ID (int T_WeeklyData_ID)
	{
		if (T_WeeklyData_ID < 1)
			 throw new IllegalArgumentException ("T_WeeklyData_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_WeeklyData_ID, Integer.valueOf(T_WeeklyData_ID));
	}

	/** Get T_WeeklyData.
		@return T_WeeklyData	  */
	public int getT_WeeklyData_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_WeeklyData_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Week_No.
		@param Week_No Week_No	  */
	public void setWeek_No (int Week_No)
	{
		set_Value (COLUMNNAME_Week_No, Integer.valueOf(Week_No));
	}

	/** Get Week_No.
		@return Week_No	  */
	public int getWeek_No () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Week_No);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Week_StartDate.
		@param Week_StartDate Week_StartDate	  */
	public void setWeek_StartDate (Timestamp Week_StartDate)
	{
		set_Value (COLUMNNAME_Week_StartDate, Week_StartDate);
	}

	/** Get Week_StartDate.
		@return Week_StartDate	  */
	public Timestamp getWeek_StartDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Week_StartDate);
	}
}

