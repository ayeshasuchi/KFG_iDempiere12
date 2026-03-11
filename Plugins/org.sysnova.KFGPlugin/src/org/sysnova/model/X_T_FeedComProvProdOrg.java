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
/** Generated Model for T_FeedComProvProdOrg
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_FeedComProvProdOrg extends PO implements I_T_FeedComProvProdOrg, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230612L;

    /** Standard Constructor */
    public X_T_FeedComProvProdOrg (Properties ctx, int T_FeedComProvProdOrg_ID, String trxName)
    {
      super (ctx, T_FeedComProvProdOrg_ID, trxName);
      /** if (T_FeedComProvProdOrg_ID == 0)
        {
			setT_FeedComProvProdOrg_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_FeedComProvProdOrg (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_FeedComProvProdOrg[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Trx Organization.
		@param AD_OrgTrx_ID 
		Performing or initiating organization
	  */
	public void setAD_OrgTrx_ID (int AD_OrgTrx_ID)
	{
		if (AD_OrgTrx_ID < 1) 
			set_Value (COLUMNNAME_AD_OrgTrx_ID, null);
		else 
			set_Value (COLUMNNAME_AD_OrgTrx_ID, Integer.valueOf(AD_OrgTrx_ID));
	}

	/** Get Trx Organization.
		@return Performing or initiating organization
	  */
	public int getAD_OrgTrx_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_OrgTrx_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Paid.
		@param IsPaid 
		The document is paid
	  */
	public void setIsPaid (boolean IsPaid)
	{
		set_ValueNoCheck (COLUMNNAME_IsPaid, Boolean.valueOf(IsPaid));
	}

	/** Get Paid.
		@return The document is paid
	  */
	public boolean isPaid () 
	{
		Object oo = get_Value(COLUMNNAME_IsPaid);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Quantity.
		@param Qty 
		Quantity
	  */
	public void setQty (BigDecimal Qty)
	{
		set_Value (COLUMNNAME_Qty, Qty);
	}

	/** Get Quantity.
		@return Quantity
	  */
	public BigDecimal getQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_FeedComProvisionLine getT_FeedComProvisionLine() throws RuntimeException
    {
		return (I_T_FeedComProvisionLine)MTable.get(getCtx(), I_T_FeedComProvisionLine.Table_Name)
			.getPO(getT_FeedComProvisionLine_ID(), get_TrxName());	}

	/** Set T_FeedComProvisionLine.
		@param T_FeedComProvisionLine_ID T_FeedComProvisionLine	  */
	public void setT_FeedComProvisionLine_ID (int T_FeedComProvisionLine_ID)
	{
		if (T_FeedComProvisionLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_FeedComProvisionLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_FeedComProvisionLine_ID, Integer.valueOf(T_FeedComProvisionLine_ID));
	}

	/** Get T_FeedComProvisionLine.
		@return T_FeedComProvisionLine	  */
	public int getT_FeedComProvisionLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FeedComProvisionLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_FeedComProvProdOrg.
		@param T_FeedComProvProdOrg_ID T_FeedComProvProdOrg	  */
	public void setT_FeedComProvProdOrg_ID (int T_FeedComProvProdOrg_ID)
	{
		if (T_FeedComProvProdOrg_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_FeedComProvProdOrg_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_FeedComProvProdOrg_ID, Integer.valueOf(T_FeedComProvProdOrg_ID));
	}

	/** Get T_FeedComProvProdOrg.
		@return T_FeedComProvProdOrg	  */
	public int getT_FeedComProvProdOrg_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FeedComProvProdOrg_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_FeedComProvProdOrg_UU.
		@param T_FeedComProvProdOrg_UU T_FeedComProvProdOrg_UU	  */
	public void setT_FeedComProvProdOrg_UU (String T_FeedComProvProdOrg_UU)
	{
		set_Value (COLUMNNAME_T_FeedComProvProdOrg_UU, T_FeedComProvProdOrg_UU);
	}

	/** Get T_FeedComProvProdOrg_UU.
		@return T_FeedComProvProdOrg_UU	  */
	public String getT_FeedComProvProdOrg_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_FeedComProvProdOrg_UU);
	}
}