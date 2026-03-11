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
/** Generated Model for T_FishSalesTarget
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_FishSalesTarget extends PO implements I_T_FishSalesTarget, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240229L;

    /** Standard Constructor */
    public X_T_FishSalesTarget (Properties ctx, int T_FishSalesTarget_ID, String trxName)
    {
      super (ctx, T_FishSalesTarget_ID, trxName);
      /** if (T_FishSalesTarget_ID == 0)
        {
			setT_FishSalesTarget_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_FishSalesTarget (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_FishSalesTarget[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set BataFishTarget.
		@param BataFishTarget BataFishTarget	  */
	public void setBataFishTarget (BigDecimal BataFishTarget)
	{
		set_Value (COLUMNNAME_BataFishTarget, BataFishTarget);
	}

	/** Get BataFishTarget.
		@return BataFishTarget	  */
	public BigDecimal getBataFishTarget () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BataFishTarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set CatlaFishTarget.
		@param CatlaFishTarget CatlaFishTarget	  */
	public void setCatlaFishTarget (BigDecimal CatlaFishTarget)
	{
		set_Value (COLUMNNAME_CatlaFishTarget, CatlaFishTarget);
	}

	/** Get CatlaFishTarget.
		@return CatlaFishTarget	  */
	public BigDecimal getCatlaFishTarget () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CatlaFishTarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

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

	/** Set MrigelFishTarget.
		@param MrigelFishTarget MrigelFishTarget	  */
	public void setMrigelFishTarget (BigDecimal MrigelFishTarget)
	{
		set_Value (COLUMNNAME_MrigelFishTarget, MrigelFishTarget);
	}

	/** Get MrigelFishTarget.
		@return MrigelFishTarget	  */
	public BigDecimal getMrigelFishTarget () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MrigelFishTarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set RuiFishTarget.
		@param RuiFishTarget RuiFishTarget	  */
	public void setRuiFishTarget (BigDecimal RuiFishTarget)
	{
		set_Value (COLUMNNAME_RuiFishTarget, RuiFishTarget);
	}

	/** Get RuiFishTarget.
		@return RuiFishTarget	  */
	public BigDecimal getRuiFishTarget () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_RuiFishTarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_FishSalesTarget.
		@param T_FishSalesTarget_ID T_FishSalesTarget	  */
	public void setT_FishSalesTarget_ID (int T_FishSalesTarget_ID)
	{
		if (T_FishSalesTarget_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_FishSalesTarget_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_FishSalesTarget_ID, Integer.valueOf(T_FishSalesTarget_ID));
	}

	/** Get T_FishSalesTarget.
		@return T_FishSalesTarget	  */
	public int getT_FishSalesTarget_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FishSalesTarget_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set TilapiaFishTarget.
		@param TilapiaFishTarget TilapiaFishTarget	  */
	public void setTilapiaFishTarget (BigDecimal TilapiaFishTarget)
	{
		set_Value (COLUMNNAME_TilapiaFishTarget, TilapiaFishTarget);
	}

	/** Get TilapiaFishTarget.
		@return TilapiaFishTarget	  */
	public BigDecimal getTilapiaFishTarget () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TilapiaFishTarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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