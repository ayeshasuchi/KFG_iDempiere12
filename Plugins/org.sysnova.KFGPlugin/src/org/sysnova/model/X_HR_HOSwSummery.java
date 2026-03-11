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
import java.sql.Timestamp;
import java.sql.ResultSet;
import java.util.Date;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for HR_HOSwSummery
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_HR_HOSwSummery extends PO implements I_HR_HOSwSummery, I_Persistent 
{
	/**
	 *
	 */
	private static final long serialVersionUID = 20100614L;

	/**
	 *
	 */
	/** Standard Constructor */
    public X_HR_HOSwSummery (Properties ctx, int hr_HOSwSummery_ID, String trxName)
    {
      super (ctx, hr_HOSwSummery_ID, trxName);
      /** if (M_Storage_ID == 0)
        {
			setM_AttributeSetInstance_ID (0);
			setM_Locator_ID (0);
			setM_Product_ID (0);
			setQtyOnHand (Env.ZERO);
			setQtyOrdered (Env.ZERO);
			setQtyReserved (Env.ZERO);
        } */
    }

    /** Load Constructor */
    public X_HR_HOSwSummery (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_HR_HOSwSummery[")
        .append(get_ID()).append("]");
      return sb.toString();
    }
    /** Set hr_HOSwSummery_id.
	@param hr_HOSwSummery_id  */
	public void setHR_HOSwSummery_ID (int HOSwSummery_ID)
	{
		if (HOSwSummery_ID < 1)
			 throw new IllegalArgumentException ("HR_HOSwSummery_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_HR_HOSwSummery_ID, Integer.valueOf(HOSwSummery_ID));
	}
	
	/** Get hr_HOSwSummery_id.
		@return hr_HOSwSummery_id	  */
	public int getHR_HOSwSummery_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_HOSwSummery_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set CardNo.
		@param CardNo 
		Optional short description of the record
	  */
	public void setCardNo (String cardNo)
	{
		if (cardNo != null && cardNo.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			cardNo = cardNo.substring(0, 255);
		}
		set_Value (COLUMNNAME_CardNo, cardNo);
	}

	/** Get CardNo.
		@return Optional short description of the record
	  */
	public String getCardNo () 
	{
		return (String)get_Value(COLUMNNAME_CardNo);
	}
	
	/** Set WorkNo.
	@param WorkNo 
	Optional short description of the record
	 */
	public void setWorkNo (String workNo)
	{
		if (workNo != null && workNo.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			workNo = workNo.substring(0, 255);
		}
		set_Value (COLUMNNAME_WorkNo, workNo);
	}
	
	/** Get CardNo.
		@return Optional short description of the record
	  */
	public String getWorkNo () 
	{
		return (String)get_Value(COLUMNNAME_WorkNo);
	}
	
	/** Set minentry.
	@param minentry
	Date service was provided
	 */
	public void setMinentry (Date minentry)
	{
		if (minentry == null)
			throw new IllegalArgumentException ("Minentry is mandatory.");
		set_Value (COLUMNNAME_Minentry, minentry);
	}
	
	/** Get minentry
		@return Date service was provided
	  */
	public Timestamp getMinentry () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Minentry);
	}
	
	/** Set minentry.
	@param minentry
	Date service was provided
	 */
	public void setMaxentry (Date maxentry)
	{
		if (maxentry == null)
			throw new IllegalArgumentException ("Maxentry is mandatory.");
		set_Value (COLUMNNAME_Maxentry, maxentry);
	}
	
	/** Get minentry
		@return Date service was provided
	  */
	public Timestamp getMaxentry () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Maxentry);
	}
	
	/** Set late.
	@param late 
	Optional short description of the record
	 */
	public void setLate (String late)
	{
		if (late != null && late.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			late = late.substring(0, 5);
		}
		set_Value (COLUMNNAME_Late, late);
	}
	
	/** Get CardNo.
		@return Optional short description of the record
	  */
	public String getLate () 
	{
		return (String)get_Value(COLUMNNAME_Late);
	}
	
	/** Set dept.
	@param dept 
	Optional short description of the record
	 */
	public void setDept (String dept)
	{
		if (dept != null && dept.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			dept = dept.substring(0, 5);
		}
		set_Value (COLUMNNAME_Dept, dept);
	}
	
	/** Get dept.
		@return Optional short description of the record
	  */
	public String getDept () 
	{
		return (String)get_Value(COLUMNNAME_Dept);
	}
	
	/** Set point.
	@param point  */
	public void setPoint (BigDecimal point)
	{
		set_ValueNoCheck (COLUMNNAME_Point, point);
	}
	
	/** Get point.
		@return point	  */
	public int getPoint () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Point);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	

	/** Set remarks.
	@param remarks 
	Optional short description of the record
	 */
//	public void setRemarks (String remarks)
//	{
//		if (remarks != null && remarks.length() > 120)
//		{
//			log.warning("Length > 120 - truncated");
//			remarks = remarks.substring(0, 120);
//		}
//		set_Value (COLUMNNAME_Remarks, remarks);
//	}
//	
	/** Get CardNo.
		@return Optional short description of the record
	  */
	public String getRemarks () 
	{
		return (String)get_Value(COLUMNNAME_Remarks);
	}

	@Override
	public void setRemakrs(String remarks) {
		if (remarks != null && remarks.length() > 120)
		{
			log.warning("Length > 120 - truncated");
			remarks = remarks.substring(0, 120);
		}
		set_Value (COLUMNNAME_Remarks, remarks);
		// TODO Auto-generated method stub
		
	}

	/*@Override
	public void setRemakrs(String COLUMNNAME_Remarks) {
		// TODO Auto-generated method stub
		
	}*/

}
