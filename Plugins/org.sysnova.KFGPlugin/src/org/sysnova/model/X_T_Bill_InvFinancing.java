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

/** Generated Model for T_Bill_InvFinancing
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_Bill_InvFinancing extends PO implements I_T_Bill_InvFinancing, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_Bill_InvFinancing (Properties ctx, int T_Bill_InvFinancing_ID, String trxName)
    {
      super (ctx, T_Bill_InvFinancing_ID, trxName);
      /** if (T_Bill_InvFinancing_ID == 0)
        {
			setT_Bill_InvFinancing_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_Bill_InvFinancing (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Bill_InvFinancing[")
        .append(get_ID()).append("]");
      return sb.toString();
    }


	public I_C_BPartner getC_BPartner() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_BPartner.Table_Name);
        I_C_BPartner result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_BPartner)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_BPartner_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Business Partner .
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set C_Bank_ID.
		@param C_Bank_ID   */
	public void setC_Bank_ID (int C_Bank_ID)
	{
		if (C_Bank_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Bank_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Bank_ID, Integer.valueOf(C_Bank_ID));
	}

	/** Get C_Bank_ID.
		@return C_Bank_ID	  */
	public int getC_Bank_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Bank_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set C_BankAccount_ID.
		@param C_BankAccount_ID   */
	public void setC_BankAccount_ID (int C_BankAccount_ID)
	{
		if (C_BankAccount_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_BankAccount_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_BankAccount_ID, Integer.valueOf(C_BankAccount_ID));
	}

	/** Get C_BankAccount_ID.
		@return C_BankAccount_ID	  */
	public int getC_BankAccount_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BankAccount_ID);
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

	/** Set AccountNo.
		@param AccountNo 
	  */
	public void setAccountNo (String AccountNo)
	{

		if (AccountNo != null && AccountNo.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			AccountNo = AccountNo.substring(0, 200);
		}
		set_Value (COLUMNNAME_AccountNo, AccountNo);
	}

	/** Get AccountNo.
		@return AccountNo
	  */
	public String getAccountNo () 
	{
		return (String)get_Value(COLUMNNAME_AccountNo);
	}

	/** Set AccountName.
		@param AccountName 
	  */
	public void setAccountName (String AccountName)
	{

		if (AccountName != null && AccountName.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			AccountName = AccountName.substring(0, 200);
		}
		set_Value (COLUMNNAME_AccountName,AccountName);
	}

	/** Get AccountName.
		@return AccountName
	  */
	public String getAccountName() 
	{
		return (String)get_Value(COLUMNNAME_AccountName);
	}

	/** Set branchName.
		@param branchName 
	  */
	public void setbranchName (String branchName)
	{

		if (branchName != null && branchName.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			branchName = branchName.substring(0, 200);
		}
		set_Value (COLUMNNAME_branchName, branchName);
	}

	/** Get branchName
		@return branchName
	  */
	public String getbranchName () 
	{
		return (String)get_Value(COLUMNNAME_branchName);
	}
	
	/** Set toBank.
		@param toBank
	  */
	public void settoBank (String toBank)
	{

		if (toBank != null && toBank.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			toBank = toBank.substring(0, 200);
		}
		set_Value (COLUMNNAME_toBank, toBank);
	}

	/** Get toBank
		@return toBank
	  */
	public String gettoBank () 
	{
		return (String)get_Value(COLUMNNAME_toBank);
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


	/** Set T_Bill_InvFinancing.
		@param T_Bill_InvFinancing_ID T_Bill_InvFinancing	  */
	public void setT_Bill_InvFinancing_ID (int T_Bill_InvFinancing_ID)
	{
		if (T_Bill_InvFinancing_ID < 1)
			 throw new IllegalArgumentException ("T_Bill_InvFinancing_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_Bill_InvFinancing_ID, Integer.valueOf(T_Bill_InvFinancing_ID));
	}

	/** Get T_Bill_InvFinancing.
		@return T_Bill_InvFinancing	  */
	public int getT_Bill_InvFinancing_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Bill_InvFinancing_ID);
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
	
	/** Set C_BP_BankAccount_ID.
	@param C_BP_BankAccount_ID  */
	public void setC_BP_BankAccount_ID (int C_BP_BankAccount_ID)
	{
		if (C_BP_BankAccount_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_BP_BankAccount_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_BP_BankAccount_ID, Integer.valueOf(C_BP_BankAccount_ID));
	}

	/** Get C_BP_BankAccount_ID.
		@return C_BP_BankAccount_ID	  */
	public int getC_BP_BankAccount_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BP_BankAccount_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set RoutingNo
		@param RoutingNo
	  */
	public void setRoutingNo (String RoutingNo)
	{
	
		if (RoutingNo != null && RoutingNo.length() > 200)
		{
			log.warning("Length > 200 - truncated");
			RoutingNo = RoutingNo.substring(0, 200);
		}
		set_Value (COLUMNNAME_RoutingNo, RoutingNo);
	}
	
	/** Get RoutingNo
		@return RoutingNo
	  */
	public String getRoutingNo () 
	{
		return (String)get_Value(COLUMNNAME_RoutingNo);
	}
	/** Set InvoiceFinancingFormat
	@param InvoiceFinancingFormat
  */
	public void setInvoiceFinancingFormat (String InvoiceFinancingFormat)
	{
	
		if (InvoiceFinancingFormat != null && InvoiceFinancingFormat.length() > 250)
		{
			log.warning("Length > 250 - truncated");
			InvoiceFinancingFormat = InvoiceFinancingFormat.substring(0, 250);
		}
		set_Value (COLUMNNAME_InvoiceFinancingFormat, InvoiceFinancingFormat);
	}
	
	/** Get InvoiceFinancingFormat
		@return InvoiceFinancingFormat
	  */
	public String getInvoiceFinancingFormat () 
	{
		return (String)get_Value(COLUMNNAME_InvoiceFinancingFormat);
	}
	
	/** Set IsStimulas.  */
	public void setIsStimulas (boolean IsStimulas)
	{
		set_Value (COLUMNNAME_IsStimulas, Boolean.valueOf(IsStimulas));
	}
	
	/** Get Confirm.  */
	public boolean isIsStimulas () 
	{
		Object oo = get_Value(COLUMNNAME_IsStimulas);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	} 

	//=============Added by Ayesha
	/** DocStatus AD_Reference_ID=131 */
	public static final int DOCSTATUS_AD_Reference_ID=131;
	/** Drafted = DR */
	public static final String DOCSTATUS_Drafted = "DR";
	/** Completed = CO */
	public static final String DOCSTATUS_Completed = "CO";
	/** Approved = AP */
	public static final String DOCSTATUS_Approved = "AP";
	/** Not Approved = NA */
	public static final String DOCSTATUS_NotApproved = "NA";
	/** Voided = VO */
	public static final String DOCSTATUS_Voided = "VO";
	/** Invalid = IN */
	public static final String DOCSTATUS_Invalid = "IN";
	/** Reversed = RE */
	public static final String DOCSTATUS_Reversed = "RE";
	/** Closed = CL */
	public static final String DOCSTATUS_Closed = "CL";
	/** Unknown = ?? */
	public static final String DOCSTATUS_Unknown = "??";
	/** In Progress = IP */
	public static final String DOCSTATUS_InProgress = "IP";
	/** Waiting Payment = WP */
	public static final String DOCSTATUS_WaitingPayment = "WP";
	/** Waiting Confirmation = WC */
	public static final String DOCSTATUS_WaitingConfirmation = "WC";
	/** Set Document Status.
		@param DocStatus 
		The current status of the document
	  */
	public void setDocStatus (String DocStatus)
	{

		set_Value (COLUMNNAME_DocStatus, DocStatus);
	}

	/** Get Document Status.
		@return The current status of the document
	  */
	public String getDocStatus () 
	{
		return (String)get_Value(COLUMNNAME_DocStatus);
	}
	
	//end
	//===============================Added on 2020-03-24 by shusmita
	

	/** Set Bill_Payment_Type.
		@param  Bill_Payment_Type
	  */
	public void setBill_Payment_Type (String Bill_Payment_Type)
	{
		set_Value (COLUMNNAME_Bill_Payment_Type, Bill_Payment_Type);
	}

	/** Get Bill_Payment_Type.
		@return Comments or additional information
	  */
	public String getBill_Payment_Type () 
	{
		return (String)get_Value(COLUMNNAME_Bill_Payment_Type);
	}
	
	//===============================Added on 2020-03-24 by shusmita
	

	/** Set customOffCode.
		@param  customOffCode
	  */
	public void setcustomOffCode (String customOffCode)
	{
		set_Value (COLUMNNAME_customOffCode, customOffCode);
	}

	/** Get BcustomOffCode.
		@return Comments or additional information
	  */
	public String getcustomOffCode () 
	{
		return (String)get_Value(COLUMNNAME_customOffCode);
	}
	
	/** Set regYear.
	@param  regYear
	  */
	public void setregYear (String regYear)
	{
		set_Value (COLUMNNAME_regYear, regYear);
	}
	
	/** Get regYear.
		@return Comments or additional information
	  */
	public String getregYear () 
	{
		return (String)get_Value(COLUMNNAME_regYear);
	}
	
	/** Set regNo.
	@param  regNo
	*/
	public void setregNo (String regNo)
	{
	set_Value (COLUMNNAME_regNo, regNo);
	}
	
	/** Get regNo.
	@return Comments or additional information
	*/
	public String getregNo () 
	{
	return (String)get_Value(COLUMNNAME_regNo);
	}
	
	/** Set declarantCode.
	@param  declarantCode
	*/
	public void setdeclarantCode (String declarantCode)
	{
	set_Value (COLUMNNAME_declarantCode, declarantCode);
	}
	
	/** Get declarantCode.
	@return Comments or additional information
	*/
	public String getdeclarantCode () 
	{
	return (String)get_Value(COLUMNNAME_declarantCode);
	}
	
	/** Set rcvrAddress.
	@param  rcvrAddress
	*/
	public void setrcvrAddress (String rcvrAddress)
	{
		set_Value (COLUMNNAME_rcvrAddress, rcvrAddress);
	}
	
	/** Get rcvrAddress.
	@return Comments or additional information
	*/
	public String getrcvrAddress () 
	{
		return (String)get_Value(COLUMNNAME_rcvrAddress);
	}
	
	/** SetwhtAmt	  */
	public void setwhtAmt (BigDecimal whtAmt)
	{
		set_Value (COLUMNNAME_whtAmt, whtAmt);
	}
	
	/** Get whtAmt.
		@return whtAmt	  */
	public BigDecimal getwhtAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_whtAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}

