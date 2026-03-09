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
import org.compiere.model.I_T_SupervisorAssignment;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_TargetQty
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_TargetQty extends PO implements I_T_TargetQty, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20260108L;

    /** Standard Constructor */
    public X_T_TargetQty (Properties ctx, int T_TargetQty_ID, String trxName)
    {
      super (ctx, T_TargetQty_ID, trxName);
      /** if (T_TargetQty_ID == 0)
        {
			setT_TargetQty_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_TargetQty (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_TargetQty[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** POULTRY = POULTRY */
	public static final String BUSINESSTYPE_POULTRY = "POULTRY";
	/**  FISH =  FISH */
	public static final String BUSINESSTYPE_FISH = " FISH";
	/** FERTILIZER = FERTILIZER */
	public static final String BUSINESSTYPE_FERTILIZER = "FERTILIZER";
	/** Set Business Type.
		@param BusinessType Business Type	  */
	/*public void setBusinessType (String BusinessType)
	{

		set_Value (COLUMNNAME_BusinessType, BusinessType);
	}*/

	/** Get Business Type.
		@return Business Type	  */
	/*public String getBusinessType () 
	{
		return (String)get_Value(COLUMNNAME_BusinessType);
	}*/

	public org.compiere.model.I_C_Period getcopyperiod() throws RuntimeException
    {
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_Name)
			.getPO(getcopyperiod_ID(), get_TrxName());	}

	/** Set copyperiod_id.
		@param copyperiod_ID copyperiod_id	  */
	public void setcopyperiod_ID (int copyperiod_ID)
	{
		if (copyperiod_ID < 1) 
			set_Value (COLUMNNAME_copyperiod_ID, null);
		else 
			set_Value (COLUMNNAME_copyperiod_ID, Integer.valueOf(copyperiod_ID));
	}

	/** Get copyperiod_id.
		@return copyperiod_id	  */
	public int getcopyperiod_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_copyperiod_ID);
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

	/** Set Sales Region.
		@param C_SalesRegion_ID 
		Sales coverage region
	  */
	public void setC_SalesRegion_ID (int C_SalesRegion_ID)
	{
		if (C_SalesRegion_ID < 1) 
			set_Value (COLUMNNAME_C_SalesRegion_ID, null);
		else 
			set_Value (COLUMNNAME_C_SalesRegion_ID, Integer.valueOf(C_SalesRegion_ID));
	}

	/** Get Sales Region.
		@return Sales coverage region
	  */
	public int getC_SalesRegion_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_SalesRegion_ID);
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

	/** Set Target Quantity.
		@param TargetQty 
		Target Movement Quantity
	  */
	public void setTargetQty (BigDecimal TargetQty)
	{
		set_Value (COLUMNNAME_TargetQty, TargetQty);
	}

	/** Get Target Quantity.
		@return Target Movement Quantity
	  */
	public BigDecimal getTargetQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TargetQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_BusinessProductType getT_BusinessProductType() throws RuntimeException
    {
		return (I_T_BusinessProductType)MTable.get(getCtx(), I_T_BusinessProductType.Table_Name)
			.getPO(getT_BusinessProductType_ID(), get_TrxName());	}

	/** Set T_BusinessProductType.
		@param T_BusinessProductType_ID T_BusinessProductType	  */
	public void setT_BusinessProductType_ID (int T_BusinessProductType_ID)
	{
		if (T_BusinessProductType_ID < 1) 
			set_Value (COLUMNNAME_T_BusinessProductType_ID, null);
		else 
			set_Value (COLUMNNAME_T_BusinessProductType_ID, Integer.valueOf(T_BusinessProductType_ID));
	}

	/** Get T_BusinessProductType.
		@return T_BusinessProductType	  */
	public int getT_BusinessProductType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BusinessProductType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public I_T_BusinessType getT_BusinessType() throws RuntimeException
    {
		return (I_T_BusinessType)MTable.get(getCtx(), I_T_BusinessType.Table_Name)
			.getPO(getT_BusinessType_ID(), get_TrxName());	}

	/** Set T_BusinessType.
		@param T_BusinessType_ID T_BusinessType	  */
	public void setT_BusinessType_ID (int T_BusinessType_ID)
	{
		if (T_BusinessType_ID < 1) 
			set_Value (COLUMNNAME_T_BusinessType_ID, null);
		else 
			set_Value (COLUMNNAME_T_BusinessType_ID, Integer.valueOf(T_BusinessType_ID));
	}

	/** Get T_BusinessType.
		@return T_BusinessType	  */
	public int getT_BusinessType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BusinessType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_T_SupervisorAssignment getT_SupervisorAssignment() throws RuntimeException
    {
		return (I_T_SupervisorAssignment)MTable.get(getCtx(), I_T_SupervisorAssignment.Table_Name)
			.getPO(getT_SupervisorAssignment_ID(), get_TrxName());	}

	/** Set T_SupervisorAssignment_ID.
		@param T_SupervisorAssignment_ID T_SupervisorAssignment_ID	  */
	public void setT_SupervisorAssignment_ID (int T_SupervisorAssignment_ID)
	{
		if (T_SupervisorAssignment_ID < 1) 
			set_Value (COLUMNNAME_T_SupervisorAssignment_ID, null);
		else 
			set_Value (COLUMNNAME_T_SupervisorAssignment_ID, Integer.valueOf(T_SupervisorAssignment_ID));
	}

	/** Get T_SupervisorAssignment_ID.
		@return T_SupervisorAssignment_ID	  */
	public int getT_SupervisorAssignment_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_SupervisorAssignment_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_TargetQty.
		@param T_TargetQty_ID T_TargetQty	  */
	public void setT_TargetQty_ID (int T_TargetQty_ID)
	{
		if (T_TargetQty_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_TargetQty_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_TargetQty_ID, Integer.valueOf(T_TargetQty_ID));
	}

	/** Get T_TargetQty.
		@return T_TargetQty	  */
	public int getT_TargetQty_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_TargetQty_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	/*public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}*/

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	/*public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}*/
}