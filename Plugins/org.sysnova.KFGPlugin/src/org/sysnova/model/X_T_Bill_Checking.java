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

/** Generated Model for T_Bill_Checking
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_Bill_Checking extends PO implements I_T_Bill_Checking, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_Bill_Checking (Properties ctx, int T_Bill_Checking_ID, String trxName)
    {
      super (ctx, T_Bill_Checking_ID, trxName);
      /** if (T_Bill_Checking_ID == 0)
        {
			setAmount (Env.ZERO);
			setBill_Number (null);
			setB_Submit_date (new Timestamp(System.currentTimeMillis()));
// @#Date@
			setDocAction (null);
// CO
			setDocStatus (null);
// DR
			setE_Payment_date (new Timestamp(System.currentTimeMillis()));
			setIsApproved (false);
// N
			setTax_Deduction (null);
			setValue (null);
			setVat_Deduction (null);
        } */
    }

    /** Load Constructor */
    public X_T_Bill_Checking (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Bill_Checking[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set AdvanceDeductionComment.
		@param AdDedcmnt AdvanceDeductionComment	  */
	public void setAdDedcmnt (String AdDedcmnt)
	{

		if (AdDedcmnt != null && AdDedcmnt.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			AdDedcmnt = AdDedcmnt.substring(0, 100);
		}
		set_Value (COLUMNNAME_AdDedcmnt, AdDedcmnt);
	}

	/** Get AdvanceDeductionComment.
		@return AdvanceDeductionComment	  */
	public String getAdDedcmnt () 
	{
		return (String)get_Value(COLUMNNAME_AdDedcmnt);
	}

	public I_AD_User getAD_User() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_AD_User.Table_Name);
        I_AD_User result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_AD_User)constructor.newInstance(new Object[] {getCtx(), new Integer(getAD_User_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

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

	/** Advance_Deduction AD_Reference_ID=1000097 */
	public static final int ADVANCE_DEDUCTION_AD_Reference_ID=1000097;
	/** Not Applicable = NA */
	public static final String ADVANCE_DEDUCTION_NotApplicable = "NA";
	/** Yes = Y */
	public static final String ADVANCE_DEDUCTION_Yes = "Y";
	/** Set Advance_Deduction.
		@param Advance_Deduction Advance_Deduction	  */
	public void setAdvance_Deduction (String Advance_Deduction)
	{

		if (Advance_Deduction == null || Advance_Deduction.equals("NA") || Advance_Deduction.equals("Y")); else throw new IllegalArgumentException ("Advance_Deduction Invalid value - " + Advance_Deduction + " - Reference_ID=1000097 - NA - Y");
		if (Advance_Deduction != null && Advance_Deduction.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Advance_Deduction = Advance_Deduction.substring(0, 5);
		}
		set_Value (COLUMNNAME_Advance_Deduction, Advance_Deduction);
	}

	/** Get Advance_Deduction.
		@return Advance_Deduction	  */
	public String getAdvance_Deduction () 
	{
		return (String)get_Value(COLUMNNAME_Advance_Deduction);
	}

	/** adv_Charge_ID AD_Reference_ID=200 */
	public static final int ADV_CHARGE_ID_AD_Reference_ID=200;
	/** Set adv_Charge_ID.
		@param adv_Charge_ID adv_Charge_ID	  */
	public void setadv_Charge_ID (int adv_Charge_ID)
	{
		if (adv_Charge_ID < 1) 
			set_Value (COLUMNNAME_adv_Charge_ID, null);
		else 
			set_Value (COLUMNNAME_adv_Charge_ID, Integer.valueOf(adv_Charge_ID));
	}

	/** Get adv_Charge_ID.
		@return adv_Charge_ID	  */
	public int getadv_Charge_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_adv_Charge_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Amount.
		@param Amount 
		Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount)
	{
		if (Amount == null)
			throw new IllegalArgumentException ("Amount is mandatory.");
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Assign Date.
		@param assignDate Assign Date	  */
	public void setassignDate (Timestamp assignDate)
	{
		set_Value (COLUMNNAME_assignDate, assignDate);
	}

	/** Get Assign Date.
		@return Assign Date	  */
	public Timestamp getassignDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_assignDate);
	}

	/** assignedBy_ID AD_Reference_ID=110 */
	public static final int ASSIGNEDBY_ID_AD_Reference_ID=110;
	/** Set assignedBy_ID.
		@param assignedBy_ID assignedBy_ID	  */
	public void setassignedBy_ID (int assignedBy_ID)
	{
		if (assignedBy_ID < 1) 
			set_Value (COLUMNNAME_assignedBy_ID, null);
		else 
			set_Value (COLUMNNAME_assignedBy_ID, Integer.valueOf(assignedBy_ID));
	}

	/** Get assignedBy_ID.
		@return assignedBy_ID	  */
	public int getassignedBy_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_assignedBy_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Bill_Number.
		@param Bill_Number Bill_Number	  */
	public void setBill_Number (String Bill_Number)
	{
		if (Bill_Number == null)
			throw new IllegalArgumentException ("Bill_Number is mandatory.");

		if (Bill_Number.length() > 20)
		{
			log.warning("Length > 20 - truncated");
			Bill_Number = Bill_Number.substring(0, 20);
		}
		set_Value (COLUMNNAME_Bill_Number, Bill_Number);
	}

	/** Get Bill_Number.
		@return Bill_Number	  */
	public String getBill_Number () 
	{
		return (String)get_Value(COLUMNNAME_Bill_Number);
	}

	/** Bill_Tax_Deduction AD_Reference_ID=1000097 */
	public static final int BILL_TAX_DEDUCTION_AD_Reference_ID=1000097;
	/** Not Applicable = NA */
	public static final String BILL_TAX_DEDUCTION_NotApplicable = "NA";
	/** Yes = Y */
	public static final String BILL_TAX_DEDUCTION_Yes = "Y";
	/** Set Bill_Tax_Deduction.
		@param Bill_Tax_Deduction Bill_Tax_Deduction	  */
	public void setBill_Tax_Deduction (String Bill_Tax_Deduction)
	{

		if (Bill_Tax_Deduction == null || Bill_Tax_Deduction.equals("NA") || Bill_Tax_Deduction.equals("Y")); else throw new IllegalArgumentException ("Bill_Tax_Deduction Invalid value - " + Bill_Tax_Deduction + " - Reference_ID=1000097 - NA - Y");
		if (Bill_Tax_Deduction != null && Bill_Tax_Deduction.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			Bill_Tax_Deduction = Bill_Tax_Deduction.substring(0, 10);
		}
		set_Value (COLUMNNAME_Bill_Tax_Deduction, Bill_Tax_Deduction);
	}

	/** Get Bill_Tax_Deduction.
		@return Bill_Tax_Deduction	  */
	public String getBill_Tax_Deduction () 
	{
		return (String)get_Value(COLUMNNAME_Bill_Tax_Deduction);
	}

	/** Bill_Vat_Deduction AD_Reference_ID=1000097 */
	public static final int BILL_VAT_DEDUCTION_AD_Reference_ID=1000097;
	/** Not Applicable = NA */
	public static final String BILL_VAT_DEDUCTION_NotApplicable = "NA";
	/** Not Applicable = NA */
	public static final String BILL_VAT_DEDUCTION_AdditionalVAT = "AV";
	/** Yes = Y */
	public static final String BILL_VAT_DEDUCTION_Yes = "Y";
	/** Set Bill_Vat_Deduction.
		@param Bill_Vat_Deduction Bill_Vat_Deduction	  */
	public void setBill_Vat_Deduction (String Bill_Vat_Deduction)
	{

		if (Bill_Vat_Deduction == null || Bill_Vat_Deduction.equals("NA") || Bill_Vat_Deduction.equals("Y") || Bill_Vat_Deduction.equals("AV")); else throw new IllegalArgumentException ("Bill_Vat_Deduction Invalid value - " + Bill_Vat_Deduction + " - Reference_ID=1000097 - NA - Y - AV");
		if (Bill_Vat_Deduction != null && Bill_Vat_Deduction.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			Bill_Vat_Deduction = Bill_Vat_Deduction.substring(0, 10);
		}
		set_Value (COLUMNNAME_Bill_Vat_Deduction, Bill_Vat_Deduction);
	}

	/** Get Bill_Vat_Deduction.
		@return Bill_Vat_Deduction	  */
	public String getBill_Vat_Deduction () 
	{
		return (String)get_Value(COLUMNNAME_Bill_Vat_Deduction);
	}

	/** Set B_Submit_date.
		@param B_Submit_date B_Submit_date	  */
	public void setB_Submit_date (Timestamp B_Submit_date)
	{
		if (B_Submit_date == null)
			throw new IllegalArgumentException ("B_Submit_date is mandatory.");
		set_ValueNoCheck (COLUMNNAME_B_Submit_date, B_Submit_date);
	}

	/** Get B_Submit_date.
		@return B_Submit_date	  */
	public Timestamp getB_Submit_date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_B_Submit_date);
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

	public I_C_DocType getC_DocType() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_DocType.Table_Name);
        I_C_DocType result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_DocType)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_DocType_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Document Type.
		@param C_DocType_ID 
		Document type or rules
	  */
	public void setC_DocType_ID (int C_DocType_ID)
	{
		if (C_DocType_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_DocType_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_DocType_ID, Integer.valueOf(C_DocType_ID));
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

	/** Checked_By_ID AD_Reference_ID=110 */
	public static final int CHECKED_BY_ID_AD_Reference_ID=110;
	/** Set Checked By.
		@param Checked_By_ID Checked By	  */
	public void setChecked_By_ID (int Checked_By_ID)
	{
		if (Checked_By_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_Checked_By_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_Checked_By_ID, Integer.valueOf(Checked_By_ID));
	}

	/** Get Checked By.
		@return Checked By	  */
	public int getChecked_By_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Checked_By_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Checked_date.
		@param Checked_date Checked_date	  */
	public void setChecked_date (Timestamp Checked_date)
	{
		set_ValueNoCheck (COLUMNNAME_Checked_date, Checked_date);
	}

	/** Get Checked_date.
		@return Checked_date	  */
	public Timestamp getChecked_date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Checked_date);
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

	/** Set Comments.
		@param Comments 
		Comments or additional information
	  */
	public void setComments (String Comments)
	{
		set_Value (COLUMNNAME_Comments, Comments);
	}

	/** Get Comments.
		@return Comments or additional information
	  */
	public String getComments () 
	{
		return (String)get_Value(COLUMNNAME_Comments);
	}

	/** Set Confirm.
		@param Confirm Confirm	  */
	public void setConfirm (boolean Confirm)
	{
		set_Value (COLUMNNAME_Confirm, Boolean.valueOf(Confirm));
	}

	/** Get Confirm.
		@return Confirm	  */
	public boolean isConfirm () 
	{
		Object oo = get_Value(COLUMNNAME_Confirm);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	/** Set IsCash.
	@param IsCash	  */
	public void setIsCash (boolean IsCash)
	{
		set_Value (COLUMNNAME_IsCash, Boolean.valueOf(IsCash));
	}

	/** Get IsCash.
	@return IsCash	  */
	public boolean IsCash () 
	{
		Object oo = get_Value(COLUMNNAME_IsCash);
		if (oo != null) 
		{
			if (oo instanceof Boolean) 
				return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	

	public I_C_Order getC_Order() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_Order.Table_Name);
        I_C_Order result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_Order)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_Order_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Order.
		@param C_Order_ID 
		Order
	  */
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1) 
			set_Value (COLUMNNAME_C_Order_ID, null);
		else 
			set_Value (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}

	/** Get Order.
		@return Order
	  */
	public int getC_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_C_Payment getC_Payment() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_Payment.Table_Name);
        I_C_Payment result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_Payment)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_Payment_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Payment.
		@param C_Payment_ID 
		Payment identifier
	  */
	public void setC_Payment_ID (int C_Payment_ID)
	{
		if (C_Payment_ID < 1) 
			set_Value (COLUMNNAME_C_Payment_ID, null);
		else 
			set_Value (COLUMNNAME_C_Payment_ID, Integer.valueOf(C_Payment_ID));
	}

	/** Get Payment.
		@return Payment identifier
	  */
	public int getC_Payment_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Payment_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	
	/** Set Payment.
	@param C_Cash_ID 
	Payment identifier
   */
	public void setC_Cash_ID (int C_Cash_ID)
	{
		if (C_Cash_ID < 1) 
			set_Value (COLUMNNAME_C_Cash_ID, null);
		else 
			set_Value (COLUMNNAME_C_Cash_ID, Integer.valueOf(C_Cash_ID));
	}

	/** Get Payment.
	@return Payment identifier
	 */
	public int getC_Cash_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Cash_ID);
		if (ii == null)
		 return 0;
		return ii.intValue();
	}
	
	

	/** Set Create Payment.
		@param CreatePayment Create Payment	  */
	public void setCreatePayment (String CreatePayment)
	{

		if (CreatePayment != null && CreatePayment.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			CreatePayment = CreatePayment.substring(0, 10);
		}
		set_Value (COLUMNNAME_CreatePayment, CreatePayment);
	}

	/** Get Create Payment.
		@return Create Payment	  */
	public String getCreatePayment () 
	{
		return (String)get_Value(COLUMNNAME_CreatePayment);
	}

	public I_C_RfQ getC_RfQ() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_RfQ.Table_Name);
        I_C_RfQ result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_RfQ)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_RfQ_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set RfQ.
		@param C_RfQ_ID 
		Request for Quotation
	  */
	public void setC_RfQ_ID (int C_RfQ_ID)
	{
		if (C_RfQ_ID < 1) 
			set_Value (COLUMNNAME_C_RfQ_ID, null);
		else 
			set_Value (COLUMNNAME_C_RfQ_ID, Integer.valueOf(C_RfQ_ID));
	}

	/** Get RfQ.
		@return Request for Quotation
	  */
	public int getC_RfQ_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_RfQ_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set DeductedAdvancedamount.
		@param DeductedAdvancedamount DeductedAdvancedamount	  */
	public void setDeductedAdvancedamount (BigDecimal DeductedAdvancedamount)
	{
		set_Value (COLUMNNAME_DeductedAdvancedamount, DeductedAdvancedamount);
	}

	/** Get DeductedAdvancedamount.
		@return DeductedAdvancedamount	  */
	public BigDecimal getDeductedAdvancedamount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DeductedAdvancedamount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set DeductedTaxAmount.
		@param DeductedTaxAmount DeductedTaxAmount	  */
	public void setDeductedTaxAmount (BigDecimal DeductedTaxAmount)
	{
		set_Value (COLUMNNAME_DeductedTaxAmount, DeductedTaxAmount);
	}

	/** Get DeductedTaxAmount.
		@return DeductedTaxAmount	  */
	public BigDecimal getDeductedTaxAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DeductedTaxAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set DeductedVatamnt.
		@param DeductedVatamnt DeductedVatamnt	  */
	public void setDeductedVatamnt (BigDecimal DeductedVatamnt)
	{
		set_Value (COLUMNNAME_DeductedVatamnt, DeductedVatamnt);
	}

	/** Get DeductedVatamnt.
		@return DeductedVatamnt	  */
	public BigDecimal getDeductedVatamnt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DeductedVatamnt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** DocAction AD_Reference_ID=135 */
	public static final int DOCACTION_AD_Reference_ID=135;
	/** Complete = CO */
	public static final String DOCACTION_Complete = "CO";
	/** Approve = AP */
	public static final String DOCACTION_Approve = "AP";
	/** Reject = RJ */
	public static final String DOCACTION_Reject = "RJ";
	/** Post = PO */
	public static final String DOCACTION_Post = "PO";
	/** Void = VO */
	public static final String DOCACTION_Void = "VO";
	/** Close = CL */
	public static final String DOCACTION_Close = "CL";
	/** Reverse - Correct = RC */
	public static final String DOCACTION_Reverse_Correct = "RC";
	/** Reverse - Accrual = RA */
	public static final String DOCACTION_Reverse_Accrual = "RA";
	/** Invalidate = IN */
	public static final String DOCACTION_Invalidate = "IN";
	/** Re-activate = RE */
	public static final String DOCACTION_Re_Activate = "RE";
	/** <None> = -- */
	public static final String DOCACTION_None = "--";
	/** Prepare = PR */
	public static final String DOCACTION_Prepare = "PR";
	/** Unlock = XL */
	public static final String DOCACTION_Unlock = "XL";
	/** Wait Complete = WC */
	public static final String DOCACTION_WaitComplete = "WC";
	/** Set Document Action.
		@param DocAction 
		The targeted status of the document
	  */
	public void setDocAction (String DocAction)
	{
		if (DocAction == null) throw new IllegalArgumentException ("DocAction is mandatory");
		if (DocAction.equals("CO") || DocAction.equals("AP") || DocAction.equals("RJ") || DocAction.equals("PO") || DocAction.equals("VO") || DocAction.equals("CL") || DocAction.equals("RC") || DocAction.equals("RA") || DocAction.equals("IN") || DocAction.equals("RE") || DocAction.equals("--") || DocAction.equals("PR") || DocAction.equals("XL") || DocAction.equals("WC")); else throw new IllegalArgumentException ("DocAction Invalid value - " + DocAction + " - Reference_ID=135 - CO - AP - RJ - PO - VO - CL - RC - RA - IN - RE - -- - PR - XL - WC");
		if (DocAction.length() > 2)
		{
			log.warning("Length > 2 - truncated");
			DocAction = DocAction.substring(0, 2);
		}
		set_Value (COLUMNNAME_DocAction, DocAction);
	}

	/** Get Document Action.
		@return The targeted status of the document
	  */
	public String getDocAction () 
	{
		return (String)get_Value(COLUMNNAME_DocAction);
	}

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
		if (DocStatus == null) throw new IllegalArgumentException ("DocStatus is mandatory");
		if (DocStatus.equals("DR") || DocStatus.equals("CO") || DocStatus.equals("AP") || DocStatus.equals("NA") || DocStatus.equals("VO") || DocStatus.equals("IN") || DocStatus.equals("RE") || DocStatus.equals("CL") || DocStatus.equals("??") || DocStatus.equals("IP") || DocStatus.equals("WP") || DocStatus.equals("WC")); else throw new IllegalArgumentException ("DocStatus Invalid value - " + DocStatus + " - Reference_ID=131 - DR - CO - AP - NA - VO - IN - RE - CL - ?? - IP - WP - WC");
		if (DocStatus.length() > 2)
		{
			log.warning("Length > 2 - truncated");
			DocStatus = DocStatus.substring(0, 2);
		}
		set_Value (COLUMNNAME_DocStatus, DocStatus);
	}

	/** Get Document Status.
		@return The current status of the document
	  */
	public String getDocStatus () 
	{
		return (String)get_Value(COLUMNNAME_DocStatus);
	}

	/** Set Document No.
		@param DocumentNo 
		Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo)
	{

		if (DocumentNo != null && DocumentNo.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			DocumentNo = DocumentNo.substring(0, 10);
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

	/** Set E_Payment_date.
		@param E_Payment_date E_Payment_date	  */
	public void setE_Payment_date (Timestamp E_Payment_date)
	{
		if (E_Payment_date == null)
			throw new IllegalArgumentException ("E_Payment_date is mandatory.");
		set_ValueNoCheck (COLUMNNAME_E_Payment_date, E_Payment_date);
	}

	/** Get E_Payment_date.
		@return E_Payment_date	  */
	public Timestamp getE_Payment_date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_E_Payment_date);
	}

	/** Set Approved.
		@param IsApproved 
		Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved)
	{
		set_Value (COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
	}

	/** Get Approved.
		@return Indicates if this document requires approval
	  */
	public boolean isApproved () 
	{
		Object oo = get_Value(COLUMNNAME_IsApproved);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Payment Created.
		@param isPaymentCreated Payment Created	  */
	public void setisPaymentCreated (boolean isPaymentCreated)
	{
		set_Value (COLUMNNAME_isPaymentCreated, Boolean.valueOf(isPaymentCreated));
	}

	/** Get Payment Created.
		@return Payment Created	  */
	public boolean isPaymentCreated () 
	{
		Object oo = get_Value(COLUMNNAME_isPaymentCreated);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	public I_M_Requisition getM_Requisition() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_Requisition.Table_Name);
        I_M_Requisition result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Requisition)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_Requisition_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Requisition.
		@param M_Requisition_ID 
		Material Requisition
	  */
	public void setM_Requisition_ID (int M_Requisition_ID)
	{
		if (M_Requisition_ID < 1) 
			set_Value (COLUMNNAME_M_Requisition_ID, null);
		else 
			set_Value (COLUMNNAME_M_Requisition_ID, Integer.valueOf(M_Requisition_ID));
	}

	/** Get Requisition.
		@return Material Requisition
	  */
	public int getM_Requisition_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Requisition_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** other_Charge_ID AD_Reference_ID=200 */
	public static final int OTHER_CHARGE_ID_AD_Reference_ID=200;
	/** Set other_Charge_ID.
		@param other_Charge_ID other_Charge_ID	  */
	public void setother_Charge_ID (int other_Charge_ID)
	{
		if (other_Charge_ID < 1) 
			set_Value (COLUMNNAME_other_Charge_ID, null);
		else 
			set_Value (COLUMNNAME_other_Charge_ID, Integer.valueOf(other_Charge_ID));
	}

	/** Get other_Charge_ID.
		@return other_Charge_ID	  */
	public int getother_Charge_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_other_Charge_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set partialAdvAllocation.
		@param partialAdvAllocation partialAdvAllocation	  */
	public void setpartialAdvAllocation (boolean partialAdvAllocation)
	{
		set_Value (COLUMNNAME_partialAdvAllocation, Boolean.valueOf(partialAdvAllocation));
	}

	/** Get partialAdvAllocation.
		@return partialAdvAllocation	  */
	public boolean ispartialAdvAllocation () 
	{
		Object oo = get_Value(COLUMNNAME_partialAdvAllocation);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set PO Comment.
		@param POCmnt PO Comment	  */
	public void setPOCmnt (String POCmnt)
	{

		if (POCmnt != null && POCmnt.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			POCmnt = POCmnt.substring(0, 100);
		}
		set_Value (COLUMNNAME_POCmnt, POCmnt);
	}

	/** Get PO Comment.
		@return PO Comment	  */
	public String getPOCmnt () 
	{
		return (String)get_Value(COLUMNNAME_POCmnt);
	}

	/** Set PR Comment.
		@param PRCmnt PR Comment	  */
	public void setPRCmnt (String PRCmnt)
	{

		if (PRCmnt != null && PRCmnt.length() > 50)
		{
			log.warning("Length > 50 - truncated");
			PRCmnt = PRCmnt.substring(0, 50);
		}
		set_Value (COLUMNNAME_PRCmnt, PRCmnt);
	}

	/** Get PR Comment.
		@return PR Comment	  */
	public String getPRCmnt () 
	{
		return (String)get_Value(COLUMNNAME_PRCmnt);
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

	/** Set Purchase_Amt.
		@param Purchase_Amt Purchase_Amt	  */
	public void setPurchase_Amt (BigDecimal Purchase_Amt)
	{
		set_Value (COLUMNNAME_Purchase_Amt, Purchase_Amt);
	}

	/** Get Purchase_Amt.
		@return Purchase_Amt	  */
	public BigDecimal getPurchase_Amt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Purchase_Amt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Purchase_Deduction AD_Reference_ID=1000097 */
	public static final int PURCHASE_DEDUCTION_AD_Reference_ID=1000097;
	/** Not Applicable = NA */
	public static final String PURCHASE_DEDUCTION_NotApplicable = "NA";
	/** Yes = Y */
	public static final String PURCHASE_DEDUCTION_Yes = "Y";
	/** Set Purchase_Deduction.
		@param Purchase_Deduction Purchase_Deduction	  */
	public void setPurchase_Deduction (String Purchase_Deduction)
	{

		if (Purchase_Deduction == null || Purchase_Deduction.equals("NA") || Purchase_Deduction.equals("Y")); else throw new IllegalArgumentException ("Purchase_Deduction Invalid value - " + Purchase_Deduction + " - Reference_ID=1000097 - NA - Y");
		if (Purchase_Deduction != null && Purchase_Deduction.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Purchase_Deduction = Purchase_Deduction.substring(0, 5);
		}
		set_Value (COLUMNNAME_Purchase_Deduction, Purchase_Deduction);
	}

	/** Get Purchase_Deduction.
		@return Purchase_Deduction	  */
	public String getPurchase_Deduction () 
	{
		return (String)get_Value(COLUMNNAME_Purchase_Deduction);
	}

	/** Set Purchase Deduction Comment.
		@param PurDedcmnt Purchase Deduction Comment	  */
	public void setPurDedcmnt (String PurDedcmnt)
	{

		if (PurDedcmnt != null && PurDedcmnt.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			PurDedcmnt = PurDedcmnt.substring(0, 100);
		}
		set_Value (COLUMNNAME_PurDedcmnt, PurDedcmnt);
	}

	/** Get Purchase Deduction Comment.
		@return Purchase Deduction Comment	  */
	public String getPurDedcmnt () 
	{
		return (String)get_Value(COLUMNNAME_PurDedcmnt);
	}

	/** Set rcvByTreasury_Date.
		@param rcvByTreasury_Date rcvByTreasury_Date	  */
	public void setrcvByTreasury_Date (Timestamp rcvByTreasury_Date)
	{
		set_Value (COLUMNNAME_rcvByTreasury_Date, rcvByTreasury_Date);
	}

	/** Get rcvByTreasury_Date.
		@return rcvByTreasury_Date	  */
	public Timestamp getrcvByTreasury_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_rcvByTreasury_Date);
	}

	/** rcvByTreasury_ID AD_Reference_ID=110 */
	public static final int RCVBYTREASURY_ID_AD_Reference_ID=110;
	/** Set rcvByTreasury_ID.
		@param rcvByTreasury_ID rcvByTreasury_ID	  */
	public void setrcvByTreasury_ID (int rcvByTreasury_ID)
	{
		if (rcvByTreasury_ID < 1) 
			set_Value (COLUMNNAME_rcvByTreasury_ID, null);
		else 
			set_Value (COLUMNNAME_rcvByTreasury_ID, Integer.valueOf(rcvByTreasury_ID));
	}

	/** Get rcvByTreasury_ID.
		@return rcvByTreasury_ID	  */
	public int getrcvByTreasury_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_rcvByTreasury_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Rdy_Paymnt.
		@param Rdy_Paymnt Rdy_Paymnt	  */
	public void setRdy_Paymnt (boolean Rdy_Paymnt)
	{
		set_Value (COLUMNNAME_Rdy_Paymnt, Boolean.valueOf(Rdy_Paymnt));
	}

	/** Get Rdy_Paymnt.
		@return Rdy_Paymnt	  */
	public boolean isRdy_Paymnt () 
	{
		Object oo = get_Value(COLUMNNAME_Rdy_Paymnt);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set RejectComment.
		@param RejectComment RejectComment	  */
	public void setRejectComment (String RejectComment)
	{
		set_Value (COLUMNNAME_RejectComment, RejectComment);
	}

	/** Get RejectComment.
		@return RejectComment	  */
	public String getRejectComment () 
	{
		return (String)get_Value(COLUMNNAME_RejectComment);
	}

	/** Set ReSubmit.
		@param ReSubmit ReSubmit	  */
	public void setReSubmit (boolean ReSubmit)
	{
		set_Value (COLUMNNAME_ReSubmit, Boolean.valueOf(ReSubmit));
	}

	/** Get ReSubmit.
		@return ReSubmit	  */
	public boolean isReSubmit () 
	{
		Object oo = get_Value(COLUMNNAME_ReSubmit);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set RFQ Comment.
		@param Rfqcmnt RFQ Comment	  */
	public void setRfqcmnt (String Rfqcmnt)
	{

		if (Rfqcmnt != null && Rfqcmnt.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			Rfqcmnt = Rfqcmnt.substring(0, 100);
		}
		set_Value (COLUMNNAME_Rfqcmnt, Rfqcmnt);
	}

	/** Get RFQ Comment.
		@return RFQ Comment	  */
	public String getRfqcmnt () 
	{
		return (String)get_Value(COLUMNNAME_Rfqcmnt);
	}

	/** Set Supplier Challan comment.
		@param SCcmnt Supplier Challan comment	  */
	public void setSCcmnt (String SCcmnt)
	{

		if (SCcmnt != null && SCcmnt.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			SCcmnt = SCcmnt.substring(0, 100);
		}
		set_Value (COLUMNNAME_SCcmnt, SCcmnt);
	}

	/** Get Supplier Challan comment.
		@return Supplier Challan comment	  */
	public String getSCcmnt () 
	{
		return (String)get_Value(COLUMNNAME_SCcmnt);
	}

	/** S_Challan AD_Reference_ID=1000095 */
	public static final int S_CHALLAN_AD_Reference_ID=1000095;
	/** Checked = C */
	public static final String S_CHALLAN_Checked = "C";
	/** Not Applicable = NA */
	public static final String S_CHALLAN_NotApplicable = "NA";
	/** Set S_Challan.
		@param S_Challan S_Challan	  */
	public void setS_Challan (String S_Challan)
	{

		if (S_Challan == null || S_Challan.equals("C") || S_Challan.equals("NA") || S_Challan.equals("NS")); else throw new IllegalArgumentException ("S_Challan Invalid value - " + S_Challan + " - Reference_ID=1000095 - C - NA -NS");
		if (S_Challan != null && S_Challan.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			S_Challan = S_Challan.substring(0, 5);
		}
		set_Value (COLUMNNAME_S_Challan, S_Challan);
	}

	/** Get S_Challan.
		@return S_Challan	  */
	public String getS_Challan () 
	{
		return (String)get_Value(COLUMNNAME_S_Challan);
	}

	/** Set sDeductedTaxAmount.
		@param sDeductedTaxAmount sDeductedTaxAmount	  */
	public void setsDeductedTaxAmount (BigDecimal sDeductedTaxAmount)
	{
		set_Value (COLUMNNAME_sDeductedTaxAmount, sDeductedTaxAmount);
	}

	/** Get sDeductedTaxAmount.
		@return sDeductedTaxAmount	  */
	public BigDecimal getsDeductedTaxAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_sDeductedTaxAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Submitted_By_ID AD_Reference_ID=110 */
	public static final int SUBMITTED_BY_ID_AD_Reference_ID=110;
	/** Set Submitted By.
		@param Submitted_By_ID Submitted By	  */
	public void setSubmitted_By_ID (int Submitted_By_ID)
	{
		if (Submitted_By_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_Submitted_By_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_Submitted_By_ID, Integer.valueOf(Submitted_By_ID));
	}

	/** Get Submitted By.
		@return Submitted By	  */
	public int getSubmitted_By_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Submitted_By_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Supervisor_ID AD_Reference_ID=110 */
	public static final int SUPERVISOR_ID_AD_Reference_ID=110;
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

	/** tax_Charge_ID AD_Reference_ID=200 */
	public static final int TAX_CHARGE_ID_AD_Reference_ID=200;
	/** Set tax_Charge_ID.
		@param tax_Charge_ID tax_Charge_ID	  */
	public void settax_Charge_ID (int tax_Charge_ID)
	{
		if (tax_Charge_ID < 1) 
			set_Value (COLUMNNAME_tax_Charge_ID, null);
		else 
			set_Value (COLUMNNAME_tax_Charge_ID, Integer.valueOf(tax_Charge_ID));
	}

	/** Get tax_Charge_ID.
		@return tax_Charge_ID	  */
	public int gettax_Charge_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_tax_Charge_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Tax Deduction Comment.
		@param TaxDedcmnt Tax Deduction Comment	  */
	public void setTaxDedcmnt (String TaxDedcmnt)
	{

		if (TaxDedcmnt != null && TaxDedcmnt.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			TaxDedcmnt = TaxDedcmnt.substring(0, 100);
		}
		set_Value (COLUMNNAME_TaxDedcmnt, TaxDedcmnt);
	}

	/** Get Tax Deduction Comment.
		@return Tax Deduction Comment	  */
	public String getTaxDedcmnt () 
	{
		return (String)get_Value(COLUMNNAME_TaxDedcmnt);
	}

	/** Tax_Deduction AD_Reference_ID=1000096 */
	public static final int supplier_challan_AD_Reference_ID=1000096;
	/** NotApplicable = NA */
	public static final String supplier_challan_NotApplicable = "NA";
	/** Submitted = S */
	public static final String supplier_challan_Submitted = "S";
	/** Set Tax_Deduction.
		@param Tax_Deduction Tax_Deduction	  */
	public void setsupplier_challan (String supplier_challan)
	{
		if (supplier_challan == null) throw new IllegalArgumentException ("Tax_Deduction is mandatory");
		if (supplier_challan.equals("NA") || supplier_challan.equals("S")); else throw new IllegalArgumentException ("Tax_Deduction Invalid value - " + supplier_challan + " - Reference_ID=1000096 - NA - S");
		if (supplier_challan.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			supplier_challan = supplier_challan.substring(0, 5);
		}
		set_Value (COLUMNNAME_supplier_challan, supplier_challan);
	}

	/** Get Tax_Deduction.
		@return Tax_Deduction	  */
	public String getsupplier_challan () 
	{
		return (String)get_Value(COLUMNNAME_supplier_challan);
	}

	/** Set T_Bill_Checking.
		@param T_Bill_Checking_ID T_Bill_Checking	  */
	public void setT_Bill_Checking_ID (int T_Bill_Checking_ID)
	{
		if (T_Bill_Checking_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Bill_Checking_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Bill_Checking_ID, Integer.valueOf(T_Bill_Checking_ID));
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

	/** TD_Payment AD_Reference_ID=1000097 */
	public static final int TD_PAYMENT_AD_Reference_ID=1000097;
	/** Not Applicable = NA */
	public static final String TD_PAYMENT_NotApplicable = "NA";
	/** Yes = Y */
	public static final String TD_PAYMENT_Yes = "Y";
	/** Set TD_Payment.
		@param TD_Payment TD_Payment	  */
	public void setTD_Payment (String TD_Payment)
	{

		if (TD_Payment == null || TD_Payment.equals("NA") || TD_Payment.equals("Y")); else throw new IllegalArgumentException ("TD_Payment Invalid value - " + TD_Payment + " - Reference_ID=1000097 - NA - Y");
		if (TD_Payment != null && TD_Payment.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			TD_Payment = TD_Payment.substring(0, 5);
		}
		set_Value (COLUMNNAME_TD_Payment, TD_Payment);
	}

	/** Get TD_Payment.
		@return TD_Payment	  */
	public String getTD_Payment () 
	{
		return (String)get_Value(COLUMNNAME_TD_Payment);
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

	/** vat_Charge_ID AD_Reference_ID=200 */
	public static final int VAT_CHARGE_ID_AD_Reference_ID=200;
	/** Set vat_Charge_ID.
		@param vat_Charge_ID vat_Charge_ID	  */
	public void setvat_Charge_ID (int vat_Charge_ID)
	{
		if (vat_Charge_ID < 1) 
			set_Value (COLUMNNAME_vat_Charge_ID, null);
		else 
			set_Value (COLUMNNAME_vat_Charge_ID, Integer.valueOf(vat_Charge_ID));
	}

	/** Get vat_Charge_ID.
		@return vat_Charge_ID	  */
	public int getvat_Charge_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_vat_Charge_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Vat Deduction Comment.
		@param VatDedCmnt Vat Deduction Comment	  */
	public void setVatDedCmnt (String VatDedCmnt)
	{

		if (VatDedCmnt != null && VatDedCmnt.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			VatDedCmnt = VatDedCmnt.substring(0, 100);
		}
		set_Value (COLUMNNAME_VatDedCmnt, VatDedCmnt);
	}

	/** Get Vat Deduction Comment.
		@return Vat Deduction Comment	  */
	public String getVatDedCmnt () 
	{
		return (String)get_Value(COLUMNNAME_VatDedCmnt);
	}

	/** Vat_Deduction AD_Reference_ID=1000096 */
	public static final int VAT_DEDUCTION_AD_Reference_ID=1000096;
	/** NotApplicable = NA */
	public static final String VAT_DEDUCTION_NotApplicable = "NA";
	/** Submitted = S */
	public static final String VAT_DEDUCTION_Submitted = "S";
	/** Set Vat_Deduction.
		@param Vat_Deduction Vat_Deduction	  */
	public void setVat_Deduction (String Vat_Deduction)
	{
		if (Vat_Deduction == null) throw new IllegalArgumentException ("Vat_Deduction is mandatory");
		if (Vat_Deduction.equals("NA") || Vat_Deduction.equals("S")); else throw new IllegalArgumentException ("Vat_Deduction Invalid value - " + Vat_Deduction + " - Reference_ID=1000096 - NA - S");
		if (Vat_Deduction.length() > 5)
		{
			log.warning("Length > 5 - truncated");
			Vat_Deduction = Vat_Deduction.substring(0, 5);
		}
		set_Value (COLUMNNAME_Vat_Deduction, Vat_Deduction);
	}

	/** Get Vat_Deduction.
		@return Vat_Deduction	  */
	public String getVat_Deduction () 
	{
		return (String)get_Value(COLUMNNAME_Vat_Deduction);
	}
	
	/** Set supplierQuery Comment.
	@param supplierQuery supplierQuery Comment	  */
	public void setsupplierQuery (String supplierQuery)
	{

		set_Value (COLUMNNAME_supplierQuery, supplierQuery);
	}
	
	/** Get supplierQuery.
		@return supplierQuery	  */
	public String getsupplierQuery () 
	{
		return (String)get_Value(COLUMNNAME_supplierQuery);
	}
	
	/** Set Rdy_Paymnt.
	@param Rdy_Paymnt Rdy_Paymnt	  */
	public void setsupplierQueryCheck (boolean supplierQueryCheck)
	{
		set_Value (COLUMNNAME_supplierQueryCheck, Boolean.valueOf(supplierQueryCheck));
	}
	
	/** Get Rdy_Paymnt.
		@return Rdy_Paymnt	  */
	public boolean supplierQueryCheck () 
	{
		Object oo = get_Value(COLUMNNAME_supplierQueryCheck);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set supplierQueryCheckDate.
		@param supplierQueryCheckDate supplierQueryCheckDate	  */
	public void setsupplierQueryCheckDate (Timestamp supplierQueryCheckDate)
	{
		set_Value (COLUMNNAME_supplierQueryCheckDate, supplierQueryCheckDate);
	}

	/** Get supplierQueryCheckDate.
		@return supplierQueryCheckDate	  */
	public Timestamp getsupplierQueryCheckDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_supplierQueryCheckDate);
	}
	
	/** Set net_payable.
	@param net_payable 
	Amount in a defined currency
  */
	public void setnet_payable (BigDecimal net_payable)
	{
		set_Value (COLUMNNAME_net_payable, net_payable);
	}
	
	/** Get net_payable.
		@return net_payable in a defined currency
	  */
	public BigDecimal getnet_payable () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_net_payable);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set totalTaxAmt.
	@param totalTaxAmt 
	Amount in a defined currency
  */
	public void settotalTaxAmt (BigDecimal totalTaxAmt)
	{
		set_Value (COLUMNNAME_totalTaxAmt, totalTaxAmt);
	}
	
	/** Get totalTaxAmt.
		@return totalTaxAmt in a defined currency
	  */
	public BigDecimal gettotalTaxAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_totalTaxAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set isDocAttached.
	@param isDocAttached isDocAttached	  */
	public void setisDocAttached (boolean isDocAttached)
	{
		set_Value (COLUMNNAME_isDocAttached, Boolean.valueOf(isDocAttached));
	}
	
	/** Get isDocAttached.
		@return isDocAttached	  */
	public boolean isDocAttached () 
	{
		Object oo = get_Value(COLUMNNAME_isDocAttached);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	/** Set isAdvancePayment.
	@param isAdvancePayment isAdvancePayment	  */
	public void setisAdvancePayment (boolean isAdvancePayment)
	{
		set_Value (COLUMNNAME_isAdvancePayment, Boolean.valueOf(isAdvancePayment));
	}
	
	/** Get isAdvancePayment.
		@return isAdvancePayment	  */
	public boolean isAdvancePayment () 
	{
		Object oo = get_Value(COLUMNNAME_isAdvancePayment);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set advAmtPercentage.
	  * advAmtPercentage
	  */
	public void setadvAmtPercentage (BigDecimal advAmtPercentage){
			set_Value (COLUMNNAME_advAmtPercentage, advAmtPercentage);
	}

	/** Get advAmtPercentage.
	  * advAmtPercentage
	  */
	public BigDecimal getadvAmtPercentage(){
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_advAmtPercentage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set C_PaySchedule_ID.
	  * C_PaySchedule_ID
	  */
	public void setC_PaySchedule_ID (int C_PaySchedule_ID){
		if (C_PaySchedule_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_PaySchedule_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_PaySchedule_ID, Integer.valueOf(C_PaySchedule_ID));

	}

	/** Get C_PaySchedule_ID.
	  * C_PaySchedule_ID
	  */
	public int getC_PaySchedule_ID(){
		Integer ii = (Integer)get_Value(COLUMNNAME_C_PaySchedule_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	
	/** Set advAmtNo.
	  * advAmtNo
	  */
	public void setadvAmtNo (int advAmtNo){
			set_Value (COLUMNNAME_advAmtNo, advAmtNo);
	}

	/** Get advAmtNo.
	  * advAmtNo
	  */
	public int getadvAmtNo(){
		Integer ii = (Integer)get_Value(COLUMNNAME_advAmtNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set billType	  */
	public void setbillType (String billType){
		if (billType != null && billType.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			billType = billType.substring(0, 100);
		}
		set_Value (COLUMNNAME_billType, billType);
	}

	/** Get billType	  */
	public String getbillType(){
	
		return (String)get_Value(COLUMNNAME_billType);
	}
	
	
	//====================For Treasury Bill Receive on 16-05-2019=============

	/** billApprovedBy_ID AD_Reference_ID=110 */
	public static final int billApprovedBy_ID_AD_Reference_ID=110;
	/** Set billApprovedBy_ID.
		@param billApprovedBy_ID   */
	public void setbillApprovedBy_ID (int billApprovedBy_ID)
	{
		if (billApprovedBy_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_billApprovedBy_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_billApprovedBy_ID, Integer.valueOf(billApprovedBy_ID));
	}

	/** Get billApprovedBy_ID.
		@return billApprovedBy_ID	  */
	public int getbillApprovedBy_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_billApprovedBy_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** treasuryAssignTo_ID AD_Reference_ID=110 */
	public static final int treasuryAssignTo_ID_AD_Reference_ID=110;
	/** Set treasuryAssignTo_ID.
		@param treasuryAssignTo_ID   */
	public void settreasuryAssignTo_ID (int treasuryAssignTo_ID)
	{
		if (treasuryAssignTo_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_treasuryAssignTo_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_treasuryAssignTo_ID, Integer.valueOf(treasuryAssignTo_ID));
	}

	/** Get treasuryAssignTo_ID.
		@return treasuryAssignTo_ID	  */
	public int gettreasuryAssignTo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_treasuryAssignTo_ID);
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
	
	/** Set billApprovedDate.
	@param billApprovedDate billApprovedDate	  */
	public void setbillApprovedDate (Timestamp billApprovedDate)
	{
		set_ValueNoCheck (COLUMNNAME_billApprovedDate, billApprovedDate);
	}
	
	/** Get billApprovedDate.
		@return billApprovedDate	  */
	public Timestamp getbillApprovedDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_billApprovedDate);
	}
	
	//=================Added on 2019-10-06 by Shusmita==============
	/** Set isAlreadyPaid.
	@param isAlreadyPaid isAlreadyPaid	  */
	public void setisAlreadyPaid (boolean isAlreadyPaid)
	{
		set_Value (COLUMNNAME_isAlreadyPaid, Boolean.valueOf(isAlreadyPaid));
	}
	
	/** Get isAlreadyPaid.
		@return isAlreadyPaid	  */
	public boolean isAlreadyPaid () 
	{
		Object oo = get_Value(COLUMNNAME_isAlreadyPaid);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	/** SD_Charge_ID AD_Reference_ID=200 */
	public static final int SD_CHARGE_ID_AD_Reference_ID=200;
	/** Set SD_Charge_ID.
		@param SD_Charge_ID SD_Charge_ID	  */
	public void setSD_Charge_ID (int SD_Charge_ID)
	{
		if (SD_Charge_ID < 1) 
			set_Value (COLUMNNAME_SD_Charge_ID, null);
		else 
			set_Value (COLUMNNAME_SD_Charge_ID, Integer.valueOf(SD_Charge_ID));
	}

	/** Get SD_Charge_ID.
		@return SD_Charge_ID	  */
	public int getSD_Charge_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_SD_Charge_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set SD_Amount.
	@param SD_Amount 
	Amount in a defined currency
  */
	public void setSD_Amount (BigDecimal SD_Amount)
	{
		set_Value (COLUMNNAME_SD_Amount, SD_Amount);
	}
	
	/** Get SD_Amount.
		@return SD_Amount in a defined currency
	  */
	public BigDecimal getSD_Amount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SD_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	//=================================================Ayesha 13/06/2020
	

	//===============Added on 2020-02-20 by Shusmita
	
	/** Set rejectFrmTreasuryDate.
	@param rejectFrmTreasuryDate rejectFrmTreasuryDate	  */
	public void setrejectFrmTreasuryDate (Timestamp rejectFrmTreasuryDate)
	{
		set_ValueNoCheck (COLUMNNAME_rejectFrmTreasuryDate, rejectFrmTreasuryDate);
	}
	
	/** Get rejectFrmTreasuryDate.
		@return rejectFrmTreasuryDate	  */
	public Timestamp getrejectFrmTreasuryDate() 
	{
		return (Timestamp)get_Value(COLUMNNAME_rejectFrmTreasuryDate);
	}
	
	/** Set rejectFrmTreasuryBy_ID.
	@param rejectFrmTreasuryBy_ID   */
	public void setrejectFrmTreasuryBy_ID (int rejectFrmTreasuryBy_ID)
	{
		if (rejectFrmTreasuryBy_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_rejectFrmTreasuryBy_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_rejectFrmTreasuryBy_ID, Integer.valueOf(rejectFrmTreasuryBy_ID));
	}
	
	/** Get rejectFrmTreasuryBy_ID.
		@return rejectFrmTreasuryBy_ID	  */
	public int getrejectFrmTreasuryBy_ID() 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_rejectFrmTreasuryBy_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set rejectFrmTreasury_comment.
	@param rejectFrmTreasury_comment  */
	public void setrejectFrmTreasury_comment (String rejectFrmTreasury_comment)
	{
	
		if (rejectFrmTreasury_comment != null && rejectFrmTreasury_comment.length() > 1000)
		{
			log.warning("Length > 1000 - truncated");
			rejectFrmTreasury_comment = rejectFrmTreasury_comment.substring(0, 1000);
		}
		set_Value (COLUMNNAME_rejectFrmTreasury_comment, rejectFrmTreasury_comment);
	}
	
	/** Get rejectFrmTreasury_comment
		@return rejectFrmTreasury_comment  */
	public String getrejectFrmTreasury_comment () 
	{
		return (String)get_Value(COLUMNNAME_rejectFrmTreasury_comment);
	}
	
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
	
	//=====================Added on 27-03-2020 by shusmita
	/** Set T_Bill_InvFinancing.
	@param T_Bill_InvFinancing_ID T_Bill_InvFinancing	  */
	public void setT_Bill_InvFinancing_ID (int T_Bill_InvFinancing_ID)
	{
		if (T_Bill_InvFinancing_ID < 1)
			// throw new IllegalArgumentException ("T_Bill_InvFinancing_ID is mandatory."); //block by Ayesha
			set_ValueNoCheck (COLUMNNAME_T_Bill_InvFinancing_ID, null);
		else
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
	
	
	//=================================================Ayesha 13/06/2020
	
	//=====================Added on 23-07-2020 by shusmita
	/** Set T_MPF_Registration.
	@param T_MPF_Registration_ID T_MPF_Registration	  */
	public void setT_MPF_Registration_ID (int T_MPF_Registration_ID)
	{
		set_ValueNoCheck (COLUMNNAME_T_MPF_Registration_ID, Integer.valueOf(T_MPF_Registration_ID));
	}
	
	/** Get T_MPF_Registration
		@return T_MPF_Registration	  */
	public int getT_MPF_Registration_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_MPF_Registration_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	//=============+Added by Shusmita on 2022-04-11

	/** Set SplitPaymentNo.
	@param  SplitPaymentNo
  */
	public void setSplitPaymentNo (String SplitPaymentNo)
	{
		set_Value (COLUMNNAME_SplitPaymentNo, SplitPaymentNo);
	}
	
	/** Get SplitPaymentNo.
		@return Comments or additional information
	  */
	public String getSplitPaymentNo () 
	{
		return (String)get_Value(COLUMNNAME_SplitPaymentNo);
	}
	
	/** Set sDeductedVatAmount.
	@param sDeductedTaxAmount sDeductedVatAmount	  */
	public void setsDeductedVatAmount (BigDecimal sDeductedVatAmount)
	{
		set_Value (COLUMNNAME_sDeductedVatAmount, sDeductedVatAmount);
	}
	
	/** Get sDeductedVatAmount.
		@return sDeductedVatAmount	  */
	public BigDecimal getsDeductedVatAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_sDeductedVatAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set totalVatAmt.
	@param totalVatAmt 
	Amount in a defined currency
  */
	public void settotalVatAmt (BigDecimal totalVatAmt)
	{
		set_Value (COLUMNNAME_totalVatAmt, totalVatAmt);
	}
	
	/** Get totalVatAmt.
		@return totalVatAmt in a defined currency
	  */
	public BigDecimal gettotalVatAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_totalVatAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Challan Issue Date.
	@param challanIssueDate Challan Issue Date	  */
	public void setchallanIssueDate (Timestamp challanIssueDate)
	{
		set_Value (COLUMNNAME_challanIssueDate, challanIssueDate);
	}
	
	/** Get Challan Issue Date.
		@return Challan Issue Date	  */
	public Timestamp getchallanIssueDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_challanIssueDate);
	}
	
	/** Set Mushak 3.6.
	@param mushak Mushak 3.6	  */
	public void setmushak (String mushak)
	{
		set_Value (COLUMNNAME_mushak, mushak);
	}
		
	public String getmushak () 
	{
		return (String)get_Value(COLUMNNAME_mushak);
	}
	
	//=====Added on 2023-03-18
	
	public void setvatProd_ID (int vatProd_ID)
	{
		if (vatProd_ID < 1) 
			set_Value (COLUMNNAME_vatProd_ID, null);
		else 
			set_Value (COLUMNNAME_vatProd_ID, Integer.valueOf(vatProd_ID));
	}

	/** Get vatProd_ID.
		@return vatProd_ID	  */
	public int getvatProd_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_vatProd_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public void settaxProd_ID (int taxProd_ID)
	{
		if (taxProd_ID < 1) 
			set_Value (COLUMNNAME_taxProd_ID, null);
		else 
			set_Value (COLUMNNAME_taxProd_ID, Integer.valueOf(taxProd_ID));
	}

	/** Get taxProd_ID.
		@return taxProd_ID	  */
	public int gettaxProd_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_taxProd_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public void setotherProd_ID (int otherProd_ID)
	{
		if (otherProd_ID < 1) 
			set_Value (COLUMNNAME_otherProd_ID, null);
		else 
			set_Value (COLUMNNAME_otherProd_ID, Integer.valueOf(otherProd_ID));
	}

	/** Get otherProd_ID.
		@return otherProd_ID	  */
	public int getotherProd_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_otherProd_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public void setSDProd_ID (int SDProd_ID)
	{
		if (SDProd_ID < 1) 
			set_Value (COLUMNNAME_SDProd_ID, null);
		else 
			set_Value (COLUMNNAME_SDProd_ID, Integer.valueOf(SDProd_ID));
	}

	/** Get SDProd_ID.
		@return SDProd_ID	  */
	public int getSDProd_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_SDProd_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//====Added by Shusmita on 2024-09-23
	
	/** Set advPay_Charge_ID.
	@param advPay_Charge_ID advPay_Charge_ID	  */
	public void setadvPay_Charge_ID (int advPay_Charge_ID)
	{
		if (advPay_Charge_ID < 1) 
			set_Value (COLUMNNAME_advPay_Charge_ID, null);
		else 
			set_Value (COLUMNNAME_advPay_Charge_ID, Integer.valueOf(advPay_Charge_ID));
	}
	
	/** Get advPay_Charge_ID.
		@return advPay_Charge_ID	  */
	public int getadvPay_Charge_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_advPay_Charge_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	//==End on 2024-09-23
}

