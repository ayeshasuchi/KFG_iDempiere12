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

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.I_Persistent;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for LT_Analysis
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_LT_Analysis extends PO implements I_LT_Analysis, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_LT_Analysis (Properties ctx, int LT_Analysis_ID, String trxName)
    {
      super (ctx, LT_Analysis_ID, trxName);
      /** if (LT_Analysis_ID == 0)
        {
			setDate1 (new Timestamp(System.currentTimeMillis()));
// @#Date@
			setLT_Analysis_ID (0);
			setLT_labTest_ID (0);
			setLT_SampleRegistration_ID (0);
        } */
    }

    /** Load Constructor */
    public X_LT_Analysis (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_LT_Analysis[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Date.
		@param Date1 
		Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1)
	{
		if (Date1 == null)
			throw new IllegalArgumentException ("Date1 is mandatory.");
		set_Value (COLUMNNAME_Date1, Date1);
	}

	/** Get Date.
		@return Date when business is not conducted
	  */
	public Timestamp getDate1 () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Date1);
	}

	/** Set Date To.
		@param DateTo 
		End date of a date range
	  */
	public void setDateTo (Timestamp DateTo)
	{
		set_Value (COLUMNNAME_DateTo, DateTo);
	}

	/** Get Date To.
		@return End date of a date range
	  */
	public Timestamp getDateTo () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTo);
	}

	/** Set LT_Analysis.
		@param LT_Analysis_ID LT_Analysis	  */
	public void setLT_Analysis_ID (int LT_Analysis_ID)
	{
		if (LT_Analysis_ID < 1)
			 throw new IllegalArgumentException ("LT_Analysis_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_LT_Analysis_ID, Integer.valueOf(LT_Analysis_ID));
	}

	/** Get LT_Analysis.
		@return LT_Analysis	  */
	public int getLT_Analysis_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Analysis_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	
	/** Set C_Order_ID.
	@param C_Order_ID LT_Analysis	  */
	public void setC_Order_ID (int C_Order_ID)
	{
		set_ValueNoCheck (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}
	
	/** Get C_Order_ID.
		@return C_Order_ID	  */
	public int getC_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	

	/** LT_labTest_ID AD_Reference_ID=1000047 */
	public static final int LT_LABTEST_ID_AD_Reference_ID=1000047;
	/** Set LT_labTest.
		@param LT_labTest_ID LT_labTest	  */
	public void setLT_labTest_ID (int LT_labTest_ID)
	{
		if (LT_labTest_ID < 1)
			 throw new IllegalArgumentException ("LT_labTest_ID is mandatory.");
		set_Value (COLUMNNAME_LT_labTest_ID, Integer.valueOf(LT_labTest_ID));
	}

	/** Get LT_labTest.
		@return LT_labTest	  */
	public int getLT_labTest_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_labTest_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** LT_SampleRegistration_ID AD_Reference_ID=1000045 */
	public static final int LT_SAMPLEREGISTRATION_ID_AD_Reference_ID=1000045;
	/** Set LT_SampleRegistration.
		@param LT_SampleRegistration_ID LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID)
	{
		if (LT_SampleRegistration_ID < 1)
			 throw new IllegalArgumentException ("LT_SampleRegistration_ID is mandatory.");
		set_Value (COLUMNNAME_LT_SampleRegistration_ID, Integer.valueOf(LT_SampleRegistration_ID));
	}

	/** Get LT_SampleRegistration.
		@return LT_SampleRegistration	  */
	public int getLT_SampleRegistration_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_SampleRegistration_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** M_Product_ID AD_Reference_ID=1000043 */
	public static final int M_PRODUCT_ID_AD_Reference_ID=1000043;
	/** Set Product.
		@param M_Product_ID 
		Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID)
	{
		if (M_Product_ID < 1) 
			set_Value (COLUMNNAME_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Processed.
		@param Processed 
		The document has been processed
	  */
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed () 
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Process Now.
		@param Processing Process Now	  */
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Process Now.
		@return Process Now	  */
	public boolean isProcessing () 
	{
		Object oo = get_Value(COLUMNNAME_Processing);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	/** Status AD_Reference_ID=1000011 */
	public static final int STATUS_AD_Reference_ID=1000011;
	/** Passed = P */
	public static final String STATUS_Passed = "P";
	/** Reject = R */
	public static final String STATUS_Reject = "R";
	/** Set Status.
		@param Status 
		Status of the currently running check
	  */
	public void setStatus (String Status)
	{

		if (Status == null || Status.equals("P") || Status.equals("R")); else throw new IllegalArgumentException ("Status Invalid value - " + Status + " - Reference_ID=1000011 - P - R");
		if (Status != null && Status.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			Status = Status.substring(0, 10);
		}
		set_Value (COLUMNNAME_Status, Status);
	}

	/** Get Status.
		@return Status of the currently running check
	  */
	public String getStatus () 
	{
		return (String)get_Value(COLUMNNAME_Status);
	}
	
	/** Set Note.
	@param Note 
	Optional additional user defined information
  */
	public void setNote (String Note)
	{
	
		if (Note != null && Note.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			Note = Note.substring(0, 255);
		}
		set_Value (COLUMNNAME_Note, Note);
	}
	
	/** Get Note.
		@return Optional additional user defined information
	  */
	public String getNote () 
	{
		return (String)get_Value(COLUMNNAME_Note);
	}
	
	/** Set Note.
	@param Note 
	Optional additional user defined information
  */
	public void setUnloading_Point (String Unloading_Point)
	{
	
		if (Unloading_Point != null && Unloading_Point.length() > 15)
		{
			log.warning("Length > 15 - truncated");
			Unloading_Point = Unloading_Point.substring(0, 15);
		}
		set_Value (COLUMNNAME_Unloading_Point, Unloading_Point);
	}
	
	/** Get Note.
		@return Optional additional user defined information
	  */
	public String getUnloading_Point () 
	{
		return (String)get_Value(COLUMNNAME_Unloading_Point);
	}
	
}