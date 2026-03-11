package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.I_C_AllocationHdr;
import org.compiere.model.I_C_Payment;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

public interface I_C_MatchPayment 
{

    /** TableName=C_MatchPayment */
    public static final String Table_Name = "C_MatchPayment";

    /** AD_Table_ID=1000052 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */


    /** Column name C_MatchPayment_ID */
    public static final String COLUMNNAME_C_MatchPayment_ID = "C_MatchPayment_ID";

	/** Set C_MatchPayment_ID.
	  * C_MatchPayment_ID
	  */
	public void setC_MatchPayment_ID (int C_MatchPayment_ID);

	/** Get C_MatchPayment_ID.
	  * C_MatchPayment_ID
	  */
	public int getC_MatchPayment_ID();

    /** Column name C_Invoice_ID */
    public static final String COLUMNNAME_C_Invoice_ID = "C_Invoice_ID";

	/** Set Invoice.
	  * Invoice Identifier
	  */
	public void setC_Invoice_ID (int C_Invoice_ID);

	/** Get Invoice.
	  * Invoice Identifier
	  */
	public int getC_Invoice_ID();

    /** Column name C_Payment_ID */
    public static final String COLUMNNAME_C_Payment_ID = "C_Payment_ID";

	/** Set Payment.
	  * Payment identifier
	  */
	public void setC_Payment_ID (int C_Payment_ID);

	/** Get Payment.
	  * Payment identifier
	  */
	public int getC_Payment_ID();

	public I_C_Payment getC_Payment() throws Exception;

    /** Column name Amount */
    public static final String COLUMNNAME_Amount = "Amount";

	/** Set Amount.
	  * 
	  */
	public void setAmount (BigDecimal Amount);

	/** Get Amount.
	  * amount of document
	  */
	public BigDecimal getAmount();

    /** Column name DateTrx */
    public static final String COLUMNNAME_DateTrx = "DateTrx";

	/** Set Transaction Date.
	  * Transaction Date
	  */
	public void setDateTrx (Timestamp DateTrx);

	/** Get Transaction Date.
	  * Transaction Date
	  */
	public Timestamp getDateTrx();
	
	
    /** Column name C_AllocationHdr_ID */
    public static final String COLUMNNAME_C_AllocationHdr_ID = "C_AllocationHdr_ID";

	/** Set C_AllocationHdr_ID.
	  * C_AllocationHdr identifier
	  */
	public void setC_AllocationHdr_ID (int C_AllocationHdr_ID);

	/** Get C_AllocationHdr_ID.
	  * C_AllocationHdr identifier
	  */
	public int getC_AllocationHdr_ID();

	public I_C_AllocationHdr getC_AllocationHdr() throws Exception;

}




