package org.sysnova.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_C_AllocationHdr;
import org.compiere.model.I_C_Invoice;
import org.compiere.model.I_C_Payment;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for C_MatchPayment
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_C_MatchPayment extends PO implements I_C_MatchPayment, I_Persistent 
{
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_C_MatchPayment (Properties ctx, int C_MatchPayment_ID, String trxName)
    {
      super (ctx, C_MatchPayment_ID, trxName);
    }

    /** Load Constructor */
    public X_C_MatchPayment (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 1 - Org 
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }


    public String toString()
    {
      StringBuffer sb = new StringBuffer ("X_C_MatchPayment[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set C_MatchPayment.
		@param C_MatchPayment_ID 
		C_MatchPayment Identifier
	  */
	public void setC_MatchPayment_ID (int C_MatchPayment_ID)
	{
		if (C_MatchPayment_ID < 1)
			 throw new IllegalArgumentException ("C_MatchPayment_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_C_MatchPayment_ID, Integer.valueOf(C_MatchPayment_ID));
	}

	/** Get C_MatchPayment.
		@return C_MatchPayment Identifier
	  */
	public int getC_MatchPayment_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_MatchPayment_ID);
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

	/** Set Amount.
		@param Amount 
		Total amount of document
	  */
	public void setAmount (BigDecimal Amount)
	{
		//if (Amount == null)
		//	throw new IllegalArgumentException ("Amount is mandatory.");
		//set_ValueNoCheck (COLUMNNAME_Amount, Amount);
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Total amount of document
	  */
	public BigDecimal getAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Transaction Date.
		@param DateTrx 
		Transaction Date
	  */
	public void setDateTrx (Timestamp DateTrx)
	{
		if (DateTrx == null)
			throw new IllegalArgumentException ("DateTrx is mandatory.");
		set_Value (COLUMNNAME_DateTrx, DateTrx);
	}

	/** Get Transaction Date.
		@return Transaction Date
	  */
	public Timestamp getDateTrx () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTrx);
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
			set_ValueNoCheck (COLUMNNAME_C_Invoice_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Invoice_ID, Integer.valueOf(C_Invoice_ID));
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

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }
    
	

	/** Set Payment.
		@param C_Payment_ID 
		Payment identifier
	  */
	public void setC_AllocationHdr_ID (int C_AllocationHdr_ID)
	{
		if (C_AllocationHdr_ID < 1) 
			set_Value (COLUMNNAME_C_AllocationHdr_ID, null);
		else 
			set_Value (COLUMNNAME_C_AllocationHdr_ID, Integer.valueOf(C_AllocationHdr_ID));
	}

	/** Get C_AllocationHdr_ID.
		@return Payment identifier
	  */
	public int getC_AllocationHdr_ID() 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_AllocationHdr_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_C_AllocationHdr getC_AllocationHdr() throws Exception 
	{
		 Class<?> clazz = MTable.getClass(I_C_AllocationHdr.Table_Name);
	        I_C_AllocationHdr result = null;
	        try	{
		        Constructor<?> constructor = null;
		    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
	    	    result = (I_C_AllocationHdr)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_AllocationHdr_ID()), get_TrxName()});
	        } catch (Exception e) {
		        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
		        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
	           throw e;
	        }
	        return result;
	}
}
