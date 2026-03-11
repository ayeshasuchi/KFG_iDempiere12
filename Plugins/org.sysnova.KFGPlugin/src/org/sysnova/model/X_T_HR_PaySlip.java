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
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for T_HR_PaySlip
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_HR_PaySlip extends PO implements I_T_HR_PaySlip, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_HR_PaySlip (Properties ctx, int T_HR_PaySlip_ID, String trxName)
    {
      super (ctx, T_HR_PaySlip_ID, trxName);
      /** if (T_HR_PaySlip_ID == 0)
        {
			setT_HR_PaySlip_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_HR_PaySlip (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_HR_PaySlip[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Amount Credit.
		@param AmountCr Amount Credit	  */
	public void setAmountCr (BigDecimal AmountCr)
	{
		set_Value (COLUMNNAME_AmountCr, AmountCr);
	}

	/** Get Amount Credit.
		@return Amount Credit	  */
	public BigDecimal getAmountCr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AmountCr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Amount Debit.
		@param AmountDr Amount Debit	  */
	public void setAmountDr (BigDecimal AmountDr)
	{
		set_Value (COLUMNNAME_AmountDr, AmountDr);
	}

	/** Get Amount Debit.
		@return Amount Debit	  */
	public BigDecimal getAmountDr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AmountDr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Credit Concept.
		@param ConceptCr Credit Concept	  */
	public void setConceptCr (String ConceptCr)
	{

		if (ConceptCr != null && ConceptCr.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			ConceptCr = ConceptCr.substring(0, 60);
		}
		set_Value (COLUMNNAME_ConceptCr, ConceptCr);
	}

	/** Get Credit Concept.
		@return Credit Concept	  */
	public String getConceptCr () 
	{
		return (String)get_Value(COLUMNNAME_ConceptCr);
	}

	/** Set Debit Concept.
		@param ConceptDr Debit Concept	  */
	public void setConceptDr (String ConceptDr)
	{

		if (ConceptDr != null && ConceptDr.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			ConceptDr = ConceptDr.substring(0, 60);
		}
		set_Value (COLUMNNAME_ConceptDr, ConceptDr);
	}

	/** Get Debit Concept.
		@return Debit Concept	  */
	public String getConceptDr () 
	{
		return (String)get_Value(COLUMNNAME_ConceptDr);
	}

	public org.eevolution.model.I_HR_Concept getHR_Concept() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Concept.Table_Name);
        org.eevolution.model.I_HR_Concept result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Concept)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Concept_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Concept.
		@param HR_Concept_ID Payroll Concept	  */
	public void setHR_Concept_ID (int HR_Concept_ID)
	{
		if (HR_Concept_ID < 1) 
			set_Value (COLUMNNAME_HR_Concept_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Concept_ID, Integer.valueOf(HR_Concept_ID));
	}

	/** Get Payroll Concept.
		@return Payroll Concept	  */
	public int getHR_Concept_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Concept_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Movement getHR_Movement() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Movement.Table_Name);
        org.eevolution.model.I_HR_Movement result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Movement)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Movement_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Movement.
		@param HR_Movement_ID Payroll Movement	  */
	public void setHR_Movement_ID (int HR_Movement_ID)
	{
		if (HR_Movement_ID < 1) 
			set_Value (COLUMNNAME_HR_Movement_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Movement_ID, Integer.valueOf(HR_Movement_ID));
	}

	/** Get Payroll Movement.
		@return Payroll Movement	  */
	public int getHR_Movement_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Movement_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Process getHR_Process() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Process.Table_Name);
        org.eevolution.model.I_HR_Process result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Process)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Process_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Process.
		@param HR_Process_ID Payroll Process	  */
	public void setHR_Process_ID (int HR_Process_ID)
	{
		if (HR_Process_ID < 1) 
			set_Value (COLUMNNAME_HR_Process_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Process_ID, Integer.valueOf(HR_Process_ID));
	}

	/** Get Payroll Process.
		@return Payroll Process	  */
	public int getHR_Process_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Process_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Payroll PaySlip.
		@param T_HR_PaySlip_ID Payroll PaySlip	  */
	public void setT_HR_PaySlip_ID (int T_HR_PaySlip_ID)
	{
		if (T_HR_PaySlip_ID < 1)
			 throw new IllegalArgumentException ("T_HR_PaySlip_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_HR_PaySlip_ID, Integer.valueOf(T_HR_PaySlip_ID));
	}

	/** Get Payroll PaySlip.
		@return Payroll PaySlip	  */
	public int getT_HR_PaySlip_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_PaySlip_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}