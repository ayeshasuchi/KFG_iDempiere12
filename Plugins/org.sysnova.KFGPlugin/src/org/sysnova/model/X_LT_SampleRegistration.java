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
package org.compiere.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for LT_SampleRegistration
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_LT_SampleRegistration extends PO implements I_LT_SampleRegistration, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_LT_SampleRegistration (Properties ctx, int LT_SampleRegistration_ID, String trxName)
    {
      super (ctx, LT_SampleRegistration_ID, trxName);
      /** if (LT_SampleRegistration_ID == 0)
        {
			setDate1 (new Timestamp(System.currentTimeMillis()));
// @#Date@
			setLT_SampleRegistration_ID (0);
// @LT_SampleRegistration_ID@
			setNo_Of_Sample (Env.ZERO);
			setSampleType (null);
        } */
    }

    /** Load Constructor */
    public X_LT_SampleRegistration (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_LT_SampleRegistration[")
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

	/** ListDetails AD_Reference_ID=1000009 */
	public static final int LISTDETAILS_AD_Reference_ID=1000009;
	/** A = 10000018 */
	public static final String LISTDETAILS_A = "10000018";
	/** B = 10000019 */
	public static final String LISTDETAILS_B = "10000019";
	/** C = 10000020 */
	public static final String LISTDETAILS_C = "10000020";
	/** Set List Details.
		@param ListDetails 
		List document details
	  */
	public void setListDetails (String ListDetails)
	{

		if (ListDetails == null || ListDetails.equals("10000018") || ListDetails.equals("10000019") || ListDetails.equals("10000020")); else throw new IllegalArgumentException ("ListDetails Invalid value - " + ListDetails + " - Reference_ID=1000009 - 10000018 - 10000019 - 10000020");
		if (ListDetails != null && ListDetails.length() > 22)
		{
			log.warning("Length > 22 - truncated");
			ListDetails = ListDetails.substring(0, 22);
		}
		set_Value (COLUMNNAME_ListDetails, ListDetails);
	}

	/** Get List Details.
		@return List document details
	  */
	public String getListDetails () 
	{
		return (String)get_Value(COLUMNNAME_ListDetails);
	}

	/** Set LT_SampleRegistration.
		@param LT_SampleRegistration_ID LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID)
	{
		if (LT_SampleRegistration_ID < 1)
			 throw new IllegalArgumentException ("LT_SampleRegistration_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_LT_SampleRegistration_ID, Integer.valueOf(LT_SampleRegistration_ID));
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

	/** Set LT_SampleRegistrationLine_ID.
		@param LT_SampleRegistrationLine_ID LT_SampleRegistrationLine_ID	  */
	public void setLT_SampleRegistrationLine_ID (BigDecimal LT_SampleRegistrationLine_ID)
	{
		set_Value (COLUMNNAME_LT_SampleRegistrationLine_ID, LT_SampleRegistrationLine_ID);
	}

	/** Get LT_SampleRegistrationLine_ID.
		@return LT_SampleRegistrationLine_ID	  */
	public BigDecimal getLT_SampleRegistrationLine_ID () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LT_SampleRegistrationLine_ID);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_M_Product getM_Product() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_Product.Table_Name);
        I_M_Product result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Product)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_Product_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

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
	
	
	/** Set Product.
	@param M_Product_ID 
	Product, Service, Item
  */
	public void setT_MPF_Registration_ID (int T_MPF_Registration_ID)
	{
		if (T_MPF_Registration_ID < 1) 
			set_Value (COLUMNNAME_T_MPF_Registration_ID, null);
		else 
			set_Value (COLUMNNAME_T_MPF_Registration_ID, Integer.valueOf(T_MPF_Registration_ID));
	}

	/** Get Product.
	@return Product, Service, Item
  */
	public int getT_MPF_Registration_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_MPF_Registration_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	

	/** Set No_Of_Sample.
		@param No_Of_Sample No_Of_Sample	  */
	public void setNo_Of_Sample (BigDecimal No_Of_Sample)
	{
		if (No_Of_Sample == null)
			throw new IllegalArgumentException ("No_Of_Sample is mandatory.");
		set_Value (COLUMNNAME_No_Of_Sample, No_Of_Sample);
	}

	/** Get No_Of_Sample.
		@return No_Of_Sample	  */
	public BigDecimal getNo_Of_Sample () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_No_Of_Sample);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set No_Of_Sample.
	@param No_Of_Sample No_Of_Sample	  */
	public void setSample_Count (BigDecimal Sample_Count)
	{
		if (Sample_Count == null)
			throw new IllegalArgumentException ("No_Of_Sample is mandatory.");
		set_Value (COLUMNNAME_Sample_Count, Sample_Count);
	}

	/** Get No_Of_Sample.
	@return No_Of_Sample	  */
	public BigDecimal getSample_Count () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Sample_Count);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	
	

	/** Set PrintBarcode.
		@param PrintBarcode 
		PrintBarcode
	  */
	public void setPrintBarcode (String PrintBarcode)
	{

		if (PrintBarcode != null && PrintBarcode.length() > 1)
		{
			log.warning("Length > 1 - truncated");
			PrintBarcode = PrintBarcode.substring(0, 1);
		}
		set_Value (COLUMNNAME_PrintBarcode, PrintBarcode);
	}

	/** Get PrintBarcode.
		@return PrintBarcode
	  */
	public String getPrintBarcode () 
	{
		return (String)get_Value(COLUMNNAME_PrintBarcode);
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

	/** Set Q/A Record No .
		@param QCRecordNO Q/A Record No 	  */
	public void setQCRecordNO (String QCRecordNO)
	{

		if (QCRecordNO != null && QCRecordNO.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			QCRecordNO = QCRecordNO.substring(0, 10);
		}
		set_Value (COLUMNNAME_QCRecordNO, QCRecordNO);
	}

	/** Get Q/A Record No .
		@return Q/A Record No 	  */
	public String getQCRecordNO () 
	{
		return (String)get_Value(COLUMNNAME_QCRecordNO);
	}

	/** Set Sample Quantity.
		@param SampleQty Sample Quantity	  */
	public void setSampleQty (BigDecimal SampleQty)
	{
		set_Value (COLUMNNAME_SampleQty, SampleQty);
	}

	/** Get Sample Quantity.
		@return Sample Quantity	  */
	public BigDecimal getSampleQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SampleQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** SampleType AD_Reference_ID=1000008 */
	public static final int SAMPLETYPE_AD_Reference_ID=1000008;
	/** Receiving = 1 */
	public static final String SAMPLETYPE_Receiving = "1";
	/** IPC(In Process Control) = 2 */
	public static final String SAMPLETYPE_IPCInProcessControl = "2";
	/** Supplier = 3 */
	public static final String SAMPLETYPE_Supplier = "3";
	/** Set SampleType.
		@param SampleType SampleType	  */
	public void setSampleType (String SampleType)
	{
		if (SampleType == null) throw new IllegalArgumentException ("SampleType is mandatory");
		if (SampleType.equals("1") || SampleType.equals("2") || SampleType.equals("3") || SampleType.equals("4")); else throw new IllegalArgumentException ("SampleType Invalid value - " + SampleType + " - Reference_ID=1000008 - 1 - 2 - 3");
		if (SampleType.length() > 22)
		{
			log.warning("Length > 22 - truncated");
			SampleType = SampleType.substring(0, 22);
		}
		set_Value (COLUMNNAME_SampleType, SampleType);
	}

	/** Get SampleType.
		@return SampleType	  */
	public String getSampleType () 
	{
		return (String)get_Value(COLUMNNAME_SampleType);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{

		if (Value != null && Value.length() > 22)
		{
			log.warning("Length > 22 - truncated");
			Value = Value.substring(0, 22);
		}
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
