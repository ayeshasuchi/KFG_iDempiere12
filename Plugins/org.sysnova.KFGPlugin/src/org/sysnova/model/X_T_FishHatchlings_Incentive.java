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
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_FishHatchlings_Incentive
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_FishHatchlings_Incentive extends PO implements I_T_FishHatchlings_Incentive, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240703L;

    /** Standard Constructor */
    public X_T_FishHatchlings_Incentive (Properties ctx, int T_FishHatchlings_Incentive_ID, String trxName)
    {
      super (ctx, T_FishHatchlings_Incentive_ID, trxName);
      /** if (T_FishHatchlings_Incentive_ID == 0)
        {
			setT_FishHatchlings_Incentive_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_FishHatchlings_Incentive (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_FishHatchlings_Incentive[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_Activity getC_Activity() throws RuntimeException
    {
		return (org.compiere.model.I_C_Activity)MTable.get(getCtx(), org.compiere.model.I_C_Activity.Table_Name)
			.getPO(getC_Activity_ID(), get_TrxName());	}

	/** Set Activity.
		@param C_Activity_ID 
		Business Activity
	  */
	public void setC_Activity_ID (int C_Activity_ID)
	{
		if (C_Activity_ID < 1) 
			set_Value (COLUMNNAME_C_Activity_ID, null);
		else 
			set_Value (COLUMNNAME_C_Activity_ID, Integer.valueOf(C_Activity_ID));
	}

	/** Get Activity.
		@return Business Activity
	  */
	public int getC_Activity_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Activity_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
    {
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_Name)
			.getPO(getC_BPartner_ID(), get_TrxName());	}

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

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException
    {
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_Name)
			.getPO(getC_Period_ID(), get_TrxName());	}

	/** Set Period.
		@param C_Period_ID 
		Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1) 
			set_Value (COLUMNNAME_C_Period_ID, null);
		else 
			set_Value (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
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
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set incentiveamt.
		@param incentiveamt incentiveamt	  */
	public void setincentiveamt (BigDecimal incentiveamt)
	{
		set_Value (COLUMNNAME_incentiveamt, incentiveamt);
	}

	/** Get incentiveamt.
		@return incentiveamt	  */
	public BigDecimal getincentiveamt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_incentiveamt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Payment Location.
		@param Pay_Location_ID 
		Location of the Business Partner responsible for the payment
	  */
	public void setPay_Location_ID (int Pay_Location_ID)
	{
		if (Pay_Location_ID < 1) 
			set_Value (COLUMNNAME_Pay_Location_ID, null);
		else 
			set_Value (COLUMNNAME_Pay_Location_ID, Integer.valueOf(Pay_Location_ID));
	}

	/** Get Payment Location.
		@return Location of the Business Partner responsible for the payment
	  */
	public int getPay_Location_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Pay_Location_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Percent.
		@param Percent 
		Percentage
	  */
	public void setPercent (BigDecimal Percent)
	{
		set_Value (COLUMNNAME_Percent, Percent);
	}

	/** Get Percent.
		@return Percentage
	  */
	public BigDecimal getPercent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Percent);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Price.
		@param Price 
		Price
	  */
	public void setPrice (BigDecimal Price)
	{
		set_Value (COLUMNNAME_Price, Price);
	}

	/** Get Price.
		@return Price
	  */
	public BigDecimal getPrice () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Price);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set record_type.
		@param record_type record_type	  */
	public void setrecord_type (String record_type)
	{
		set_Value (COLUMNNAME_record_type, record_type);
	}

	/** Get record_type.
		@return record_type	  */
	public String getrecord_type () 
	{
		return (String)get_Value(COLUMNNAME_record_type);
	}

	/** Set Reference No.
		@param ReferenceNo 
		Your customer or vendor number at the Business Partner's site
	  */
	public void setReferenceNo (String ReferenceNo)
	{
		set_Value (COLUMNNAME_ReferenceNo, ReferenceNo);
	}

	/** Get Reference No.
		@return Your customer or vendor number at the Business Partner's site
	  */
	public String getReferenceNo () 
	{
		return (String)get_Value(COLUMNNAME_ReferenceNo);
	}

	/** Set region_id.
		@param region_id region_id	  */
	public void setregion_id (int region_id)
	{
		set_Value (COLUMNNAME_region_id, Integer.valueOf(region_id));
	}

	/** Get region_id.
		@return region_id	  */
	public int getregion_id () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_region_id);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Region / Sales Office.
		@param salesOffice_ID Region / Sales Office	  */
	public void setsalesOffice_ID (int salesOffice_ID)
	{
		if (salesOffice_ID < 1) 
			set_Value (COLUMNNAME_salesOffice_ID, null);
		else 
			set_Value (COLUMNNAME_salesOffice_ID, Integer.valueOf(salesOffice_ID));
	}

	/** Get Region / Sales Office.
		@return Region / Sales Office	  */
	public int getsalesOffice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_salesOffice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set SoldQty.
		@param SoldQty SoldQty	  */
	public void setSoldQty (BigDecimal SoldQty)
	{
		set_Value (COLUMNNAME_SoldQty, SoldQty);
	}

	/** Get SoldQty.
		@return SoldQty	  */
	public BigDecimal getSoldQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SoldQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_FishHatchlings_Incentive.
		@param T_FishHatchlings_Incentive_ID T_FishHatchlings_Incentive	  */
	public void setT_FishHatchlings_Incentive_ID (int T_FishHatchlings_Incentive_ID)
	{
		if (T_FishHatchlings_Incentive_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_FishHatchlings_Incentive_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_FishHatchlings_Incentive_ID, Integer.valueOf(T_FishHatchlings_Incentive_ID));
	}

	/** Get T_FishHatchlings_Incentive.
		@return T_FishHatchlings_Incentive	  */
	public int getT_FishHatchlings_Incentive_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FishHatchlings_Incentive_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_FishHatchlings_Incentive_UU.
		@param T_FishHatchlings_Incentive_UU T_FishHatchlings_Incentive_UU	  */
	public void setT_FishHatchlings_Incentive_UU (String T_FishHatchlings_Incentive_UU)
	{
		set_Value (COLUMNNAME_T_FishHatchlings_Incentive_UU, T_FishHatchlings_Incentive_UU);
	}

	/** Get T_FishHatchlings_Incentive_UU.
		@return T_FishHatchlings_Incentive_UU	  */
	public String getT_FishHatchlings_Incentive_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_FishHatchlings_Incentive_UU);
	}

	/** Set Total Amount.
		@param TotalAmt 
		Total Amount
	  */
	public void setTotalAmt (BigDecimal TotalAmt)
	{
		set_Value (COLUMNNAME_TotalAmt, TotalAmt);
	}

	/** Get Total Amount.
		@return Total Amount
	  */
	public BigDecimal getTotalAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalAmt);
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