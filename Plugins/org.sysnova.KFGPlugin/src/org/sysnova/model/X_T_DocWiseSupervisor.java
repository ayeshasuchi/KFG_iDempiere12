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
/** Generated Model for T_DocWiseSupervisor
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_DocWiseSupervisor extends PO implements I_T_DocWiseSupervisor, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20231219L;

    /** Standard Constructor */
    public X_T_DocWiseSupervisor (Properties ctx, int T_DocWiseSupervisor_ID, String trxName)
    {
      super (ctx, T_DocWiseSupervisor_ID, trxName);
      /** if (T_DocWiseSupervisor_ID == 0)
        {
			setT_DocWiseSupervisor_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_DocWiseSupervisor (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_DocWiseSupervisor[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_AD_User getAD_User() throws RuntimeException
    {
		return (org.compiere.model.I_AD_User)MTable.get(getCtx(), org.compiere.model.I_AD_User.Table_Name)
			.getPO(getAD_User_ID(), get_TrxName());	}

	/** Set User/Contact.
		@param AD_User_ID 
		User within the system - Internal or Business Partner Contact
	  */
	public void setAD_User_ID (int AD_User_ID)
	{
		if (AD_User_ID < 1) 
			set_Value (COLUMNNAME_AD_User_ID, null);
		else 
			set_Value (COLUMNNAME_AD_User_ID, Integer.valueOf(AD_User_ID));
	}

	/** Get User/Contact.
		@return User within the system - Internal or Business Partner Contact
	  */
	public int getAD_User_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_User_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set AD_User_Supervisor_ID.
		@param AD_User_Supervisor_ID AD_User_Supervisor_ID	  */
	public void setAD_User_Supervisor_ID (int AD_User_Supervisor_ID)
	{
		if (AD_User_Supervisor_ID < 1) 
			set_Value (COLUMNNAME_AD_User_Supervisor_ID, null);
		else 
			set_Value (COLUMNNAME_AD_User_Supervisor_ID, Integer.valueOf(AD_User_Supervisor_ID));
	}

	/** Get AD_User_Supervisor_ID.
		@return AD_User_Supervisor_ID	  */
	public int getAD_User_Supervisor_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_User_Supervisor_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Approver1_ID.
		@param Approver1_ID Approver1_ID	  */
	public void setApprover1_ID (int Approver1_ID)
	{
		if (Approver1_ID < 1) 
			set_Value (COLUMNNAME_Approver1_ID, null);
		else 
			set_Value (COLUMNNAME_Approver1_ID, Integer.valueOf(Approver1_ID));
	}

	/** Get Approver1_ID.
		@return Approver1_ID	  */
	public int getApprover1_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Approver1_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Approver2_ID.
		@param Approver2_ID Approver2_ID	  */
	public void setApprover2_ID (int Approver2_ID)
	{
		if (Approver2_ID < 1) 
			set_Value (COLUMNNAME_Approver2_ID, null);
		else 
			set_Value (COLUMNNAME_Approver2_ID, Integer.valueOf(Approver2_ID));
	}

	/** Get Approver2_ID.
		@return Approver2_ID	  */
	public int getApprover2_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Approver2_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Approver3_ID.
		@param Approver3_ID Approver3_ID	  */
	public void setApprover3_ID (int Approver3_ID)
	{
		if (Approver3_ID < 1) 
			set_Value (COLUMNNAME_Approver3_ID, null);
		else 
			set_Value (COLUMNNAME_Approver3_ID, Integer.valueOf(Approver3_ID));
	}

	/** Get Approver3_ID.
		@return Approver3_ID	  */
	public int getApprover3_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Approver3_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException
    {
		return (org.compiere.model.I_C_DocType)MTable.get(getCtx(), org.compiere.model.I_C_DocType.Table_Name)
			.getPO(getC_DocType_ID(), get_TrxName());	}

	/** Set Document Type.
		@param C_DocType_ID 
		Document type or rules
	  */
	public void setC_DocType_ID (int C_DocType_ID)
	{
		if (C_DocType_ID < 0) 
			set_Value (COLUMNNAME_C_DocType_ID, null);
		else 
			set_Value (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
	}

	/** Get Document Type.
		@return Document type or rules
	  */
	public int getC_DocType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_DocType_ID);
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

	/** Set Alternate Supervisor.
		@param IsAlternateSupervisor Alternate Supervisor	  */
	public void setIsAlternateSupervisor (boolean IsAlternateSupervisor)
	{
		set_Value (COLUMNNAME_IsAlternateSupervisor, Boolean.valueOf(IsAlternateSupervisor));
	}

	/** Get Alternate Supervisor.
		@return Alternate Supervisor	  */
	public boolean isAlternateSupervisor () 
	{
		Object oo = get_Value(COLUMNNAME_IsAlternateSupervisor);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Limit price max Margin.
		@param Limit_MaxAmt 
		Maximum difference to original limit price; ignored if zero
	  */
	public void setLimit_MaxAmt (BigDecimal Limit_MaxAmt)
	{
		set_Value (COLUMNNAME_Limit_MaxAmt, Limit_MaxAmt);
	}

	/** Get Limit price max Margin.
		@return Maximum difference to original limit price; ignored if zero
	  */
	public BigDecimal getLimit_MaxAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Limit_MaxAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Limit price min Margin.
		@param Limit_MinAmt 
		Minimum difference to original limit price; ignored if zero
	  */
	public void setLimit_MinAmt (BigDecimal Limit_MinAmt)
	{
		set_Value (COLUMNNAME_Limit_MinAmt, Limit_MinAmt);
	}

	/** Get Limit price min Margin.
		@return Minimum difference to original limit price; ignored if zero
	  */
	public BigDecimal getLimit_MinAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Limit_MinAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Request Type.
		@param RequestType Request Type	  */
	public void setRequestType (String RequestType)
	{
		set_Value (COLUMNNAME_RequestType, RequestType);
	}

	/** Get Request Type.
		@return Request Type	  */
	public String getRequestType () 
	{
		return (String)get_Value(COLUMNNAME_RequestType);
	}

	/** Set Supervisor.
		@param Supervisor_ID 
		Supervisor for this user/organization - used for escalation and approval
	  */
	public void setSupervisor_ID (int Supervisor_ID)
	{
		if (Supervisor_ID < 1) 
			set_Value (COLUMNNAME_Supervisor_ID, null);
		else 
			set_Value (COLUMNNAME_Supervisor_ID, Integer.valueOf(Supervisor_ID));
	}

	/** Get Supervisor.
		@return Supervisor for this user/organization - used for escalation and approval
	  */
	public int getSupervisor_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Supervisor_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_DocWiseSupervisor.
		@param T_DocWiseSupervisor_ID T_DocWiseSupervisor	  */
	public void setT_DocWiseSupervisor_ID (int T_DocWiseSupervisor_ID)
	{
		if (T_DocWiseSupervisor_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_DocWiseSupervisor_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_DocWiseSupervisor_ID, Integer.valueOf(T_DocWiseSupervisor_ID));
	}

	/** Get T_DocWiseSupervisor.
		@return T_DocWiseSupervisor	  */
	public int getT_DocWiseSupervisor_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_DocWiseSupervisor_ID);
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