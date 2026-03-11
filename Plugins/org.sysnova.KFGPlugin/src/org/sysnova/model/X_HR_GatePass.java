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
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;

/** Generated Model for HR_GatePass
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_HR_GatePass extends PO implements I_HR_GatePass, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_HR_GatePass (Properties ctx, int HR_GatePass_ID, String trxName)
    {
      super (ctx, HR_GatePass_ID, trxName);
      /** if (HR_GatePass_ID == 0)
        {
			setDateDoc (new Timestamp(System.currentTimeMillis()));
			setHR_GatePass_ID (0);
        } */
    }

    /** Load Constructor */
    public X_HR_GatePass (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_HR_GatePass[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Set C_BPartner_ID.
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

	/** Get C_BPartner_ID.
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set DateDoc.
		@param DateDoc 
		Date of the Document
	  */
	public void setDateDoc (Timestamp DateDoc)
	{
		if (DateDoc == null)
			throw new IllegalArgumentException ("DateDoc is mandatory.");
		set_Value (COLUMNNAME_DateDoc, DateDoc);
	}

	/** Get DateDoc.
		@return Date of the Document
	  */
	public Timestamp getDateDoc () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateDoc);
	}

	/** Set HR_GatePass.
		@param HR_GatePass_ID HR_GatePass	  */
	public void setHR_GatePass_ID (int HR_GatePass_ID)
	{
		if (HR_GatePass_ID < 1)
			 throw new IllegalArgumentException ("HR_GatePass_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_HR_GatePass_ID, Integer.valueOf(HR_GatePass_ID));
	}

	/** Get HR_GatePass.
		@return HR_GatePass	  */
	public int getHR_GatePass_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_GatePass_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Value.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{

		if (Value != null && Value.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
		}
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Value.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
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
	
	/** Set DatePromised.
	@param DatePromised 
	Date of the Document
  */
	public void setDatePromised (Timestamp DatePromised)
	{
		if (DatePromised == null)
			throw new IllegalArgumentException ("DatePromised is mandatory.");
		set_Value (COLUMNNAME_DatePromised, DatePromised);
	}
	
	/** Get DatePromised.
		@return Date of the Document
	  */
	public Timestamp getDatePromised () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DatePromised);
	}
	////
	/** Set DateReceived.
	@param DateReceived 
	Date of the Document
  */
	public void setDateReceived (Timestamp DateReceived)
	{
		if (DateReceived == null)
			throw new IllegalArgumentException ("DateReceived is mandatory.");
		set_Value (COLUMNNAME_DateReceived, DateReceived);
	}
	
	/** Get DateReceived.
		@return Date of the Document
	  */
	public Timestamp getDateReceived () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateReceived);
	}
	
	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_HR_Job.Table_Name);
        org.eevolution.model.I_HR_Job result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_HR_Job)constructor.newInstance(new Object[] {getCtx(), new Integer(getHR_Job_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payroll Job.
		@param HR_Job_ID Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID)
	{
		if (HR_Job_ID < 1)
			 throw new IllegalArgumentException ("HR_Job_ID is mandatory.");
		set_Value (COLUMNNAME_HR_Job_ID, Integer.valueOf(HR_Job_ID));
	}

	/** Get Payroll Job.
		@return Payroll Job	  */
	public int getHR_Job_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Job_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


}