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
/** Generated Model for T_ICCompliance_Issues
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ICCompliance_Issues extends PO implements I_T_ICCompliance_Issues, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230118L;

    /** Standard Constructor */
    public X_T_ICCompliance_Issues (Properties ctx, int T_ICCompliance_Issues_ID, String trxName)
    {
      super (ctx, T_ICCompliance_Issues_ID, trxName);
      /** if (T_ICCompliance_Issues_ID == 0)
        {
			setT_ICCompliance_Issues_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ICCompliance_Issues (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ICCompliance_Issues[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

	/** Set Remarks.
		@param remarks Remarks	  */
	public void setremarks (String remarks)
	{
		set_Value (COLUMNNAME_remarks, remarks);
	}

	/** Get Remarks.
		@return Remarks	  */
	public String getremarks () 
	{
		return (String)get_Value(COLUMNNAME_remarks);
	}

	/** Evacuation Plan (Applicable for manufacturing Unit) = Evacuation Plan (Applicable for manufacturing Unit) */
	public static final String REQUIREMENT_EvacuationPlanApplicableForManufacturingUnit = "Evacuation Plan (Applicable for manufacturing Unit)";
	/** Effluent treatment Plant (ETP)  = Effluent treatment Plant (ETP)  */
	public static final String REQUIREMENT_EffluentTreatmentPlantETP = "Effluent treatment Plant (ETP) ";
	/** Settling tank = Settling tank */
	public static final String REQUIREMENT_SettlingTank = "Settling tank";
	/** Set Requirement.
		@param requirement Requirement	  */
	public void setrequirement (String requirement)
	{

		set_Value (COLUMNNAME_requirement, requirement);
	}

	/** Get Requirement.
		@return Requirement	  */
	public String getrequirement () 
	{
		return (String)get_Value(COLUMNNAME_requirement);
	}

	/** Set T_ICCompliance_Issues.
		@param T_ICCompliance_Issues_ID T_ICCompliance_Issues	  */
	public void setT_ICCompliance_Issues_ID (int T_ICCompliance_Issues_ID)
	{
		if (T_ICCompliance_Issues_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICCompliance_Issues_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICCompliance_Issues_ID, Integer.valueOf(T_ICCompliance_Issues_ID));
	}

	/** Get T_ICCompliance_Issues.
		@return T_ICCompliance_Issues	  */
	public int getT_ICCompliance_Issues_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICCompliance_Issues_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ICCompliance_Issues_UU.
		@param T_ICCompliance_Issues_UU T_ICCompliance_Issues_UU	  */
	public void setT_ICCompliance_Issues_UU (String T_ICCompliance_Issues_UU)
	{
		set_Value (COLUMNNAME_T_ICCompliance_Issues_UU, T_ICCompliance_Issues_UU);
	}

	/** Get T_ICCompliance_Issues_UU.
		@return T_ICCompliance_Issues_UU	  */
	public String getT_ICCompliance_Issues_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ICCompliance_Issues_UU);
	}

	public I_T_ICGeneral getT_ICGeneral() throws RuntimeException
    {
		return (I_T_ICGeneral)MTable.get(getCtx(), I_T_ICGeneral.Table_Name)
			.getPO(getT_ICGeneral_ID(), get_TrxName());	}

	/** Set t_ICGeneral.
		@param T_ICGeneral_ID t_ICGeneral	  */
	public void setT_ICGeneral_ID (int T_ICGeneral_ID)
	{
		if (T_ICGeneral_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, Integer.valueOf(T_ICGeneral_ID));
	}

	/** Get t_ICGeneral.
		@return t_ICGeneral	  */
	public int getT_ICGeneral_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICGeneral_ID);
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

	/** Yes = Y */
	public static final String YES_NO_Yes = "Y";
	/** No = N */
	public static final String YES_NO_No = "N";
	/** Not Applied = NA */
	public static final String YES_NO_NotApplied = "NA";
	/** Set Yes No.
		@param yes_no Yes No	  */
	public void setyes_no (String yes_no)
	{

		set_Value (COLUMNNAME_yes_no, yes_no);
	}

	/** Get Yes No.
		@return Yes No	  */
	public String getyes_no () 
	{
		return (String)get_Value(COLUMNNAME_yes_no);
	}
}