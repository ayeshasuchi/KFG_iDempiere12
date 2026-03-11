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
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_FeedComProvision
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_FeedComProvision extends PO implements I_T_FeedComProvision, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230305L;

    /** Standard Constructor */
    public X_T_FeedComProvision (Properties ctx, int T_FeedComProvision_ID, String trxName)
    {
      super (ctx, T_FeedComProvision_ID, trxName);
      /** if (T_FeedComProvision_ID == 0)
        {
			setT_FeedComProvision_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_FeedComProvision (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_FeedComProvision[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Calculated Commission Amt.
		@param calculatedComAmt Calculated Commission Amt	  */
	public void setcalculatedComAmt (BigDecimal calculatedComAmt)
	{
		set_Value (COLUMNNAME_calculatedComAmt, calculatedComAmt);
	}

	/** Get Calculated Commission Amt.
		@return Calculated Commission Amt	  */
	public BigDecimal getcalculatedComAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_calculatedComAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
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

	/** Set Commision Type.
		@param commisionType Commision Type	  */
	public void setcommisionType (String commisionType)
	{
		set_Value (COLUMNNAME_commisionType, commisionType);
	}

	/** Get Commision Type.
		@return Commision Type	  */
	public String getcommisionType () 
	{
		return (String)get_Value(COLUMNNAME_commisionType);
	}

	/** Set Commission Amount.
		@param CommissionAmt 
		Commission Amount
	  */
	public void setCommissionAmt (BigDecimal CommissionAmt)
	{
		set_Value (COLUMNNAME_CommissionAmt, CommissionAmt);
	}

	/** Get Commission Amount.
		@return Commission Amount
	  */
	public BigDecimal getCommissionAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CommissionAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Commission Percent (%).
		@param comPercent Commission Percent (%)	  */
	public void setcomPercent (BigDecimal comPercent)
	{
		set_Value (COLUMNNAME_comPercent, comPercent);
	}

	/** Get Commission Percent (%).
		@return Commission Percent (%)	  */
	public BigDecimal getcomPercent () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_comPercent);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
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

	/** Set Current Quantity.
		@param CurrentQty 
		Current Quantity
	  */
	public void setCurrentQty (BigDecimal CurrentQty)
	{
		set_Value (COLUMNNAME_CurrentQty, CurrentQty);
	}

	/** Get Current Quantity.
		@return Current Quantity
	  */
	public BigDecimal getCurrentQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CurrentQty);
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
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1 () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
	}

	/** Set Date Processed.
		@param DateProcessed Date Processed	  */
	public void setDateProcessed (Timestamp DateProcessed)
	{
		set_Value (COLUMNNAME_DateProcessed, DateProcessed);
	}

	/** Get Date Processed.
		@return Date Processed	  */
	public Timestamp getDateProcessed () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateProcessed);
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

	/** Set isprocessed.
		@param isprocessed isprocessed	  */
	public void setisprocessed (boolean isprocessed)
	{
		set_Value (COLUMNNAME_isprocessed, Boolean.valueOf(isprocessed));
	}

	/** Get isprocessed.
		@return isprocessed	  */
	public boolean isprocessed () 
	{
		Object oo = get_Value(COLUMNNAME_isprocessed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set isProvisioned.
		@param isProvisioned isProvisioned	  */
	public void setisProvisioned (boolean isProvisioned)
	{
		set_Value (COLUMNNAME_isProvisioned, Boolean.valueOf(isProvisioned));
	}

	/** Get isProvisioned.
		@return isProvisioned	  */
	public boolean isProvisioned () 
	{
		Object oo = get_Value(COLUMNNAME_isProvisioned);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Old Current Quantity.
		@param OldQty 
		Old current quantity before the processing of M_CostDetail
	  */
	public void setOldQty (BigDecimal OldQty)
	{
		set_ValueNoCheck (COLUMNNAME_OldQty, OldQty);
	}

	/** Get Old Current Quantity.
		@return Old current quantity before the processing of M_CostDetail
	  */
	public BigDecimal getOldQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_OldQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Provision Date.
		@param provisionDate Provision Date	  */
	public void setprovisionDate (Timestamp provisionDate)
	{
		set_Value (COLUMNNAME_provisionDate, provisionDate);
	}

	/** Get Provision Date.
		@return Provision Date	  */
	public Timestamp getprovisionDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_provisionDate);
	}

	/** Set provision_type.
		@param provision_type provision_type	  */
	public void setprovision_type (String provision_type)
	{
		set_Value (COLUMNNAME_provision_type, provision_type);
	}

	/** Get provision_type.
		@return provision_type	  */
	public String getprovision_type () 
	{
		return (String)get_Value(COLUMNNAME_provision_type);
	}

	/** Set Sales Volume in 1.000.
		@param SalesVolume 
		Total Volume of Sales in Thousands of Currency
	  */
	public void setSalesVolume (BigDecimal SalesVolume)
	{
		set_Value (COLUMNNAME_SalesVolume, SalesVolume);
	}

	/** Get Sales Volume in 1.000.
		@return Total Volume of Sales in Thousands of Currency
	  */
	public BigDecimal getSalesVolume () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SalesVolume);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_FeedComProvision.
		@param T_FeedComProvision_ID T_FeedComProvision	  */
	public void setT_FeedComProvision_ID (int T_FeedComProvision_ID)
	{
		if (T_FeedComProvision_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_FeedComProvision_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_FeedComProvision_ID, Integer.valueOf(T_FeedComProvision_ID));
	}

	/** Get T_FeedComProvision.
		@return T_FeedComProvision	  */
	public int getT_FeedComProvision_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FeedComProvision_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_FeedComProvision_UU.
		@param T_FeedComProvision_UU T_FeedComProvision_UU	  */
	public void setT_FeedComProvision_UU (String T_FeedComProvision_UU)
	{
		set_Value (COLUMNNAME_T_FeedComProvision_UU, T_FeedComProvision_UU);
	}

	/** Get T_FeedComProvision_UU.
		@return T_FeedComProvision_UU	  */
	public String getT_FeedComProvision_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_FeedComProvision_UU);
	}
}