/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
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
import org.compiere.model.*;

/** Generated Model for T_HR_Training
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS - $Id$ */
public class X_T_HR_Training extends PO implements I_T_HR_Training, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20190518L;

    /** Standard Constructor */
    public X_T_HR_Training (Properties ctx, int T_HR_Training_ID, String trxName)
    {
      super (ctx, T_HR_Training_ID, trxName);
      /** if (T_HR_Training_ID == 0)
        {
			setT_HR_Training_ID (0);
			setT_KPIEmployee_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_Training (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_HR_Training[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Status1.
		@param Status1 Status1	  */
	public void setStatus1 (String Status1)
	{
		set_Value (COLUMNNAME_Status1, Status1);
	}

	/** Get Status1.
		@return Status1	  */
	public String getStatus1 () 
	{
		return (String)get_Value(COLUMNNAME_Status1);
	}

	/** Set Status2.
		@param Status2 Status2	  */
	public void setStatus2 (String Status2)
	{
		set_Value (COLUMNNAME_Status2, Status2);
	}

	/** Get Status2.
		@return Status2	  */
	public String getStatus2 () 
	{
		return (String)get_Value(COLUMNNAME_Status2);
	}

	/** Set Status3.
		@param Status3 Status3	  */
	public void setStatus3 (String Status3)
	{
		set_Value (COLUMNNAME_Status3, Status3);
	}

	/** Get Status3.
		@return Status3	  */
	public String getStatus3 () 
	{
		return (String)get_Value(COLUMNNAME_Status3);
	}

	/** Set Status4.
		@param Status4 Status4	  */
	public void setStatus4 (String Status4)
	{
		set_Value (COLUMNNAME_Status4, Status4);
	}

	/** Get Status4.
		@return Status4	  */
	public String getStatus4 () 
	{
		return (String)get_Value(COLUMNNAME_Status4);
	}

	/** Set T_HR_Training.
		@param T_HR_Training_ID T_HR_Training	  */
	public void setT_HR_Training_ID (int T_HR_Training_ID)
	{
		if (T_HR_Training_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_HR_Training_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_HR_Training_ID, Integer.valueOf(T_HR_Training_ID));
	}

	/** Get T_HR_Training.
		@return T_HR_Training	  */
	public int getT_HR_Training_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_Training_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_KPIEmployee.
		@param T_KPIEmployee_ID T_KPIEmployee	  */
	public void setT_KPIEmployee_ID (int T_KPIEmployee_ID)
	{
		if (T_KPIEmployee_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_KPIEmployee_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_KPIEmployee_ID, Integer.valueOf(T_KPIEmployee_ID));
	}

	/** Get T_KPIEmployee.
		@return T_KPIEmployee	  */
	public int getT_KPIEmployee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIEmployee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set TraingOther1.
		@param TraingOther1 TraingOther1	  */
	public void setTraingOther1 (String TraingOther1)
	{
		set_Value (COLUMNNAME_TraingOther1, TraingOther1);
	}

	/** Get TraingOther1.
		@return TraingOther1	  */
	public String getTraingOther1 () 
	{
		return (String)get_Value(COLUMNNAME_TraingOther1);
	}

	/** Set TraingOther2.
		@param TraingOther2 TraingOther2	  */
	public void setTraingOther2 (String TraingOther2)
	{
		set_Value (COLUMNNAME_TraingOther2, TraingOther2);
	}

	/** Get TraingOther2.
		@return TraingOther2	  */
	public String getTraingOther2 () 
	{
		return (String)get_Value(COLUMNNAME_TraingOther2);
	}

	
	/** Set Training 1.
		@param TrainingNo1 Training 1	  */
	public void setTrainingNo1 (String TrainingNo1)
	{

		set_Value (COLUMNNAME_TrainingNo1, TrainingNo1);
	}

	/** Get Training 1.
		@return Training 1	  */
	public String getTrainingNo1 () 
	{
		return (String)get_Value(COLUMNNAME_TrainingNo1);
	}

	
	/** Set Training 2.
		@param TrainingNo2 Training 2	  */
	public void setTrainingNo2 (String TrainingNo2)
	{

		set_Value (COLUMNNAME_TrainingNo2, TrainingNo2);
	}

	/** Get Training 2.
		@return Training 2	  */
	public String getTrainingNo2 () 
	{
		return (String)get_Value(COLUMNNAME_TrainingNo2);
	}

	
	/** Set Training 3.
		@param TrainingNo3 Training 3	  */
	public void setTrainingNo3 (String TrainingNo3)
	{

		set_Value (COLUMNNAME_TrainingNo3, TrainingNo3);
	}

	/** Get Training 3.
		@return Training 3	  */
	public String getTrainingNo3 () 
	{
		return (String)get_Value(COLUMNNAME_TrainingNo3);
	}

	
	/** Set Training 4.
		@param TrainingNo4 Training 4	  */
	public void setTrainingNo4 (String TrainingNo4)
	{

		set_Value (COLUMNNAME_TrainingNo4, TrainingNo4);
	}

	/** Get Training 4.
		@return Training 4	  */
	public String getTrainingNo4 () 
	{
		return (String)get_Value(COLUMNNAME_TrainingNo4);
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
