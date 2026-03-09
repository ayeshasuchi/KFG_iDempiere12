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
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_Bill_MR
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_Bill_MR extends PO implements I_T_Bill_MR, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_Bill_MR (Properties ctx, int T_Bill_MR_ID, String trxName)
    {
      super (ctx, T_Bill_MR_ID, trxName);
      /** if (T_Bill_MR_ID == 0)
        {
			setT_Bill_MR_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_Bill_MR (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 6 - System - Client 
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
      StringBuffer sb = new StringBuffer ("X_T_Bill_MR[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set allocatedOther_Amt.
		@param allocatedOther_Amt allocatedOther_Amt	  */
	public void setallocatedOther_Amt (BigDecimal allocatedOther_Amt)
	{
		set_Value (COLUMNNAME_allocatedOther_Amt, allocatedOther_Amt);
	}

	/** Get allocatedOther_Amt.
		@return allocatedOther_Amt	  */
	public BigDecimal getallocatedOther_Amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_allocatedOther_Amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set allocatedTax_Amt.
		@param allocatedTax_Amt allocatedTax_Amt	  */
	public void setallocatedTax_Amt (BigDecimal allocatedTax_Amt)
	{
		set_Value (COLUMNNAME_allocatedTax_Amt, allocatedTax_Amt);
	}

	/** Get allocatedTax_Amt.
		@return allocatedTax_Amt	  */
	public BigDecimal getallocatedTax_Amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_allocatedTax_Amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set allocatedVAT_Amt.
		@param allocatedVAT_Amt allocatedVAT_Amt	  */
	public void setallocatedVAT_Amt (BigDecimal allocatedVAT_Amt)
	{
		set_Value (COLUMNNAME_allocatedVAT_Amt, allocatedVAT_Amt);
	}

	/** Get allocatedVAT_Amt.
		@return allocatedVAT_Amt	  */
	public BigDecimal getallocatedVAT_Amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_allocatedVAT_Amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_C_Invoice getC_Invoice() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_Invoice.Table_Name);
        I_C_Invoice result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_Invoice)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_Invoice_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Invoice.
		@param C_Invoice_ID 
		Invoice Identifier
	  */
	public void setC_Invoice_ID (int C_Invoice_ID)
	{
		if (C_Invoice_ID < 1) 
			set_Value (COLUMNNAME_C_Invoice_ID, null);
		else 
			set_Value (COLUMNNAME_C_Invoice_ID, Integer.valueOf(C_Invoice_ID));
	}

	/** Get Invoice.
		@return Invoice Identifier
	  */
	public int getC_Invoice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Invoice_ID);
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

	/** Set Document No.
		@param DocumentNo 
		Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo)
	{

		if (DocumentNo != null && DocumentNo.length() > 20)
		{
			log.warning("Length > 20 - truncated");
			DocumentNo = DocumentNo.substring(0, 20);
		}
		set_Value (COLUMNNAME_DocumentNo, DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getDocumentNo () 
	{
		return (String)get_Value(COLUMNNAME_DocumentNo);
	}

	/** Set Due.
		@param Due Due	  */
	public void setDue (BigDecimal Due)
	{
		set_Value (COLUMNNAME_Due, Due);
	}

	/** Get Due.
		@return Due	  */
	public BigDecimal getDue () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Due);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{

		if (Help != null && Help.length() > 2000)
		{
			log.warning("Length > 2000 - truncated");
			Help = Help.substring(0, 2000);
		}
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	public I_M_InOut getM_InOut() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_InOut.Table_Name);
        I_M_InOut result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_InOut)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_InOut_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Shipment/Receipt.
		@param M_InOut_ID 
		Material Shipment Document
	  */
	public void setM_InOut_ID (int M_InOut_ID)
	{
		if (M_InOut_ID < 1) 
			set_Value (COLUMNNAME_M_InOut_ID, null);
		else 
			set_Value (COLUMNNAME_M_InOut_ID, Integer.valueOf(M_InOut_ID));
	}

	/** Get Shipment/Receipt.
		@return Material Shipment Document
	  */
	public int getM_InOut_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_InOut_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{

		if (Name != null && Name.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			Name = Name.substring(0, 60);
		}
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set PaymentAmt.
		@param PaymentAmt PaymentAmt	  */
	public void setPaymentAmt (BigDecimal PaymentAmt)
	{
		set_Value (COLUMNNAME_PaymentAmt, PaymentAmt);
	}

	/** Get PaymentAmt.
		@return PaymentAmt	  */
	public BigDecimal getPaymentAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PaymentAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set supplierChallanCheck.
		@param supplierChallanCheck supplierChallanCheck	  */
	public void setsupplierChallanCheck (boolean supplierChallanCheck)
	{
		set_Value (COLUMNNAME_supplierChallanCheck, Boolean.valueOf(supplierChallanCheck));
	}

	/** Get supplierChallanCheck.
		@return supplierChallanCheck	  */
	public boolean issupplierChallanCheck () 
	{
		Object oo = get_Value(COLUMNNAME_supplierChallanCheck);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	/** Set invoiceCheck.
	@param invoiceCheck invoiceCheck	  */
	public void setinvoiceCheck (boolean invoiceCheck)
	{
		set_Value (COLUMNNAME_invoiceCheck, Boolean.valueOf(invoiceCheck));
	}
	
	/** Get invoiceCheck.
		@return invoiceCheck	  */
	public boolean isinvoiceCheck () 
	{
		Object oo = get_Value(COLUMNNAME_invoiceCheck);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	public I_T_Bill_Checking getT_Bill_Checking() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_T_Bill_Checking.Table_Name);
        I_T_Bill_Checking result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_T_Bill_Checking)constructor.newInstance(new Object[] {getCtx(), new Integer(getT_Bill_Checking_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set T_Bill_Checking.
		@param T_Bill_Checking_ID T_Bill_Checking	  */
	public void setT_Bill_Checking_ID (int T_Bill_Checking_ID)
	{
		if (T_Bill_Checking_ID < 1) 
			set_Value (COLUMNNAME_T_Bill_Checking_ID, null);
		else 
			set_Value (COLUMNNAME_T_Bill_Checking_ID, Integer.valueOf(T_Bill_Checking_ID));
	}

	/** Get T_Bill_Checking.
		@return T_Bill_Checking	  */
	public int getT_Bill_Checking_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Bill_Checking_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Bill_MR.
		@param T_Bill_MR_ID T_Bill_MR	  */
	public void setT_Bill_MR_ID (int T_Bill_MR_ID)
	{
		if (T_Bill_MR_ID < 1)
			 throw new IllegalArgumentException ("T_Bill_MR_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_Bill_MR_ID, Integer.valueOf(T_Bill_MR_ID));
	}

	/** Get T_Bill_MR.
		@return T_Bill_MR	  */
	public int getT_Bill_MR_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Bill_MR_ID);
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
		if (Value == null)
			throw new IllegalArgumentException ("Value is mandatory.");

		if (Value.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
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
	
	//================Added on 2019-10-06 by Shusmita for Security Deposit===
	
	/** Set allocatedOther_Amt.
	@param allocatedSD_Amt allocatedSD_Amt	  */
	public void setallocatedSD_Amt (BigDecimal allocatedSD_Amt)
	{
		set_Value (COLUMNNAME_allocatedSD_Amt, allocatedSD_Amt);
	}
	
	/** Get allocatedSD_Amt.
		@return allocatedSD_Amt	  */
	public BigDecimal getallocatedSD_Amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_allocatedSD_Amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public void setTDS_Amt (BigDecimal TDS_Amt)
	{
		set_Value (COLUMNNAME_TDS_Amt, TDS_Amt);
	}
	
	/** Get TDS_Amt.
		@return TDS_Amt	  */
	public BigDecimal getTDS_Amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TDS_Amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public void setVDS_Amt (BigDecimal VDS_Amt)
	{
		set_Value (COLUMNNAME_VDS_Amt,VDS_Amt);
	}
	
	/** Get VDS_Amt.
		@return VDS_Amt	  */
	public BigDecimal getVDS_Amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_VDS_Amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}
