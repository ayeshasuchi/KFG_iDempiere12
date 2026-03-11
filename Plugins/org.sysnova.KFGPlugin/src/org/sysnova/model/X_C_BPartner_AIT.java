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
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.I_C_BPartner;
import org.compiere.model.I_C_TaxCategory;
import org.compiere.model.I_Persistent;
import org.compiere.model.PO;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for C_BPartner_AIT
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_C_BPartner_AIT extends PO implements I_C_BPartner_AIT, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_C_BPartner_AIT (Properties ctx, int C_BPartner_AIT_ID, String trxName)
    {
      super (ctx, C_BPartner_AIT_ID, trxName);
      /** if (C_BPartner_AIT_ID == 0)
        {
			setC_BPartner_AIT_ID (0);
        } */
    }

    /** Load Constructor */
    public X_C_BPartner_AIT (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_C_BPartner_AIT[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set AIT.
		@param C_BPartner_AIT_ID AIT	  */
	public void setC_BPartner_AIT_ID (int C_BPartner_AIT_ID)
	{
		if (C_BPartner_AIT_ID < 1)
			 throw new IllegalArgumentException ("C_BPartner_AIT_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_C_BPartner_AIT_ID, Integer.valueOf(C_BPartner_AIT_ID));
	}

	/** Get AIT.
		@return AIT	  */
	public int getC_BPartner_AIT_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_AIT_ID);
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

	public I_C_TaxCategory getC_TaxCategory() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_TaxCategory.Table_Name);
        I_C_TaxCategory result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_TaxCategory)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_TaxCategory_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Tax Category.
		@param C_TaxCategory_ID 
		Tax Category
	  */
	public void setC_TaxCategory_ID (int C_TaxCategory_ID)
	{
		if (C_TaxCategory_ID < 1) 
			set_Value (COLUMNNAME_C_TaxCategory_ID, null);
		else 
			set_Value (COLUMNNAME_C_TaxCategory_ID, Integer.valueOf(C_TaxCategory_ID));
	}

	/** Get Tax Category.
		@return Tax Category
	  */
	public int getC_TaxCategory_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_TaxCategory_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Accumulated Vat Amt.
		@param CumulatedVatAmt 
		Total Amount
	  */
	public void setCumulatedVatAmt (BigDecimal CumulatedVatAmt)
	{
		set_Value (COLUMNNAME_CumulatedVatAmt, CumulatedVatAmt);
	}

	/** Get Accumulated Vat Amt.
		@return Total Amount
	  */
	public BigDecimal getCumulatedVatAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CumulatedVatAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Deduction.
		@param Deduction Deduction	  */
	public void setDeduction (BigDecimal Deduction)
	{
		set_Value (COLUMNNAME_Deduction, Deduction);
	}

	/** Get Deduction.
		@return Deduction	  */
	public BigDecimal getDeduction () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Deduction);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Financial_Year.
		@param Financial_Year Financial_Year	  */
	public void setFinancial_Year (String Financial_Year)
	{

		if (Financial_Year != null && Financial_Year.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Financial_Year = Financial_Year.substring(0, 40);
		}
		set_Value (COLUMNNAME_Financial_Year, Financial_Year);
	}

	/** Get Financial_Year.
		@return Financial_Year	  */
	public String getFinancial_Year () 
	{
		return (String)get_Value(COLUMNNAME_Financial_Year);
	}

	/** Set Org_TaxID.
		@param Org_TaxID Org_TaxID	  */
	public void setOrg_TaxID (String Org_TaxID)
	{

		if (Org_TaxID != null && Org_TaxID.length() > 20)
		{
			log.warning("Length > 20 - truncated");
			Org_TaxID = Org_TaxID.substring(0, 20);
		}
		set_Value (COLUMNNAME_Org_TaxID, Org_TaxID);
	}

	/** Get Org_TaxID.
		@return Org_TaxID	  */
	public String getOrg_TaxID () 
	{
		return (String)get_Value(COLUMNNAME_Org_TaxID);
	}

	/** Set Purchase_Amt.
		@param Purchase_Amt Purchase_Amt	  */
	public void setPurchase_Amt (BigDecimal Purchase_Amt)
	{
		set_Value (COLUMNNAME_Purchase_Amt, Purchase_Amt);
	}

	/** Get Purchase_Amt.
		@return Purchase_Amt	  */
	public BigDecimal getPurchase_Amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Purchase_Amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public int getT_TDS_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_TDS_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	public void setT_TDS_ID (int T_TDS_ID)
	{
		set_Value (COLUMNNAME_T_TDS_ID, Integer.valueOf(T_TDS_ID));
	}

	/** Get Costing Precision.
		@return Rounding used costing calculations
	  */
	public int getT_VDS_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_TDS_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
}