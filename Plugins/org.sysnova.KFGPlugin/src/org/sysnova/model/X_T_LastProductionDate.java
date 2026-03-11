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
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.I_M_Locator;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_LastProductionDate
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_LastProductionDate extends PO implements I_T_LastProductionDate, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220104L;

    /** Standard Constructor */
    public X_T_LastProductionDate (Properties ctx, int T_LastProductionDate_ID, String trxName)
    {
      super (ctx, T_LastProductionDate_ID, trxName);
      /** if (T_LastProductionDate_ID == 0)
        {
			setLastProductionDate (new Timestamp( System.currentTimeMillis() ));
			setT_LastProductionDate_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_LastProductionDate (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_LastProductionDate[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Flock.
		@param Flock Flock	  */
	public void setFlock (String Flock)
	{
		set_Value (COLUMNNAME_Flock, Flock);
	}

	/** Get Flock.
		@return Flock	  */
	public String getFlock () 
	{
		return (String)get_Value(COLUMNNAME_Flock);
	}

	/** Set LastProductionDate.
		@param LastProductionDate LastProductionDate	  */
	public void setLastProductionDate (Timestamp LastProductionDate)
	{
		set_Value (COLUMNNAME_LastProductionDate, LastProductionDate);
	}

	/** Get LastProductionDate.
		@return LastProductionDate	  */
	public Timestamp getLastProductionDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_LastProductionDate);
	}

	public I_M_Locator getM_Locator() throws RuntimeException
    {
		return (I_M_Locator)MTable.get(getCtx(), I_M_Locator.Table_Name)
			.getPO(getM_Locator_ID(), get_TrxName());	}

	/** Set Locator.
		@param M_Locator_ID 
		Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_Locator_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
	}

	/** Get Locator.
		@return Warehouse Locator
	  */
	public int getM_Locator_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_LastProductionDate.
		@param T_LastProductionDate_ID T_LastProductionDate	  */
	public void setT_LastProductionDate_ID (int T_LastProductionDate_ID)
	{
		if (T_LastProductionDate_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_LastProductionDate_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_LastProductionDate_ID, Integer.valueOf(T_LastProductionDate_ID));
	}

	/** Get T_LastProductionDate.
		@return T_LastProductionDate	  */
	public int getT_LastProductionDate_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_LastProductionDate_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_LastProductionDate_UU.
		@param T_LastProductionDate_UU T_LastProductionDate_UU	  */
	public void setT_LastProductionDate_UU (String T_LastProductionDate_UU)
	{
		set_Value (COLUMNNAME_T_LastProductionDate_UU, T_LastProductionDate_UU);
	}

	/** Get T_LastProductionDate_UU.
		@return T_LastProductionDate_UU	  */
	public String getT_LastProductionDate_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_LastProductionDate_UU);
	}
}