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

import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_BP_TaxReturn
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_BP_TaxReturn extends PO implements I_T_BP_TaxReturn, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250224L;

    /** Standard Constructor */
    public X_T_BP_TaxReturn (Properties ctx, int T_BP_TaxReturn_ID, String trxName)
    {
      super (ctx, T_BP_TaxReturn_ID, trxName);
      /** if (T_BP_TaxReturn_ID == 0)
        {
			setC_BPartner_ID (0);
			setT_BP_TaxReturn_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_BP_TaxReturn (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_BP_TaxReturn[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** 2020-21 = 2020-21 */
	public static final String FINANCIAL_YEAR_2020_21 = "2020-21";
	/** 2021-2022 = 2021-2022 */
	public static final String FINANCIAL_YEAR_2021_2022 = "2021-2022";
	/** 2022-2023 = 2022-2023 */
	public static final String FINANCIAL_YEAR_2022_2023 = "2022-2023";
	/** 2023-2024 = 2023-2024 */
	public static final String FINANCIAL_YEAR_2023_2024 = "2023-2024";
	/** 2024-2025 = 2024-2025 */
	public static final String FINANCIAL_YEAR_2024_2025 = "2024-2025";
	/** Set Financial_Year.
		@param Financial_Year Financial_Year	  */
	public void setFinancial_Year (String Financial_Year)
	{

		set_Value (COLUMNNAME_Financial_Year, Financial_Year);
	}

	/** Get Financial_Year.
		@return Financial_Year	  */
	public String getFinancial_Year () 
	{
		return (String)get_Value(COLUMNNAME_Financial_Year);
	}

	/** Set IsSubmitted.
		@param IsSubmitted IsSubmitted	  */
	public void setIsSubmitted (boolean IsSubmitted)
	{
		set_Value (COLUMNNAME_IsSubmitted, Boolean.valueOf(IsSubmitted));
	}

	/** Get IsSubmitted.
		@return IsSubmitted	  */
	public boolean isSubmitted () 
	{
		Object oo = get_Value(COLUMNNAME_IsSubmitted);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set T_BP_TaxReturn_ID.
		@param T_BP_TaxReturn_ID T_BP_TaxReturn_ID	  */
	public void setT_BP_TaxReturn_ID (int T_BP_TaxReturn_ID)
	{
		if (T_BP_TaxReturn_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_BP_TaxReturn_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_BP_TaxReturn_ID, Integer.valueOf(T_BP_TaxReturn_ID));
	}

	/** Get T_BP_TaxReturn_ID.
		@return T_BP_TaxReturn_ID	  */
	public int getT_BP_TaxReturn_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BP_TaxReturn_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BP_TaxReturn_UU.
		@param T_BP_TaxReturn_UU T_BP_TaxReturn_UU	  */
	public void setT_BP_TaxReturn_UU (String T_BP_TaxReturn_UU)
	{
		set_Value (COLUMNNAME_T_BP_TaxReturn_UU, T_BP_TaxReturn_UU);
	}

	/** Get T_BP_TaxReturn_UU.
		@return T_BP_TaxReturn_UU	  */
	public String getT_BP_TaxReturn_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_BP_TaxReturn_UU);
	}
}