/**********************************************************************
 * This file is part of Adempiere ERP Bazaar                          *
 * http://www.adempiere.org                                           *
 *                                                                    *
 * Copyright (C) Trifon Trifonov.                                     *
 * Copyright (C) Contributors                                         *
 *                                                                    *
 * This program is free software;
 you can redistribute it and/or      *
 * modify it under the terms of the GNU General Public License        *
 * as published by the Free Software Foundation;
 either version 2     *
 * of the License, or (at your option) any later version.             *
 *                                                                    *
 * This program is distributed in the hope that it will be useful,    *
 * but WITHOUT ANY WARRANTY;
 without even the implied warranty of     *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the       *
 * GNU General Public License for more details.                       *
 *                                                                    *
 * You should have received a copy of the GNU General Public License  *
 * along with this program;
 if not, write to the Free Software        *
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston,         *
 * MA 02110-1301, USA.                                                *
 *                                                                    *
 * Contributors:                                                      *
 * - Trifon Trifonov (trifonnt@users.sourceforge.net)                 *
 *                                                                    *
 * Sponsors:                                                          *
 * - Company (http://www.site.com)                                    *
 **********************************************************************/
package org.compiere.model;

import java.math.BigDecimal;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_Bill_MR
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_Bill_MR 
{

    /** TableName=T_Bill_MR */
    public static final String Table_Name = "T_Bill_MR";

    /** AD_Table_ID=1000153 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 6 - System - Client 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(6);

    /** Load Meta Data */

    /** Column name allocatedOther_Amt */
    public static final String COLUMNNAME_allocatedOther_Amt = "allocatedOther_Amt";

	/** Set allocatedOther_Amt	  */
	public void setallocatedOther_Amt (BigDecimal allocatedOther_Amt);

	/** Get allocatedOther_Amt	  */
	public BigDecimal getallocatedOther_Amt();

    /** Column name allocatedTax_Amt */
    public static final String COLUMNNAME_allocatedTax_Amt = "allocatedTax_Amt";

	/** Set allocatedTax_Amt	  */
	public void setallocatedTax_Amt (BigDecimal allocatedTax_Amt);

	/** Get allocatedTax_Amt	  */
	public BigDecimal getallocatedTax_Amt();

    /** Column name allocatedVAT_Amt */
    public static final String COLUMNNAME_allocatedVAT_Amt = "allocatedVAT_Amt";

	/** Set allocatedVAT_Amt	  */
	public void setallocatedVAT_Amt (BigDecimal allocatedVAT_Amt);

	/** Get allocatedVAT_Amt	  */
	public BigDecimal getallocatedVAT_Amt();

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

	public I_C_Invoice getC_Invoice() throws Exception;

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

    /** Column name DocumentNo */
    public static final String COLUMNNAME_DocumentNo = "DocumentNo";

	/** Set Document No.
	  * Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo);

	/** Get Document No.
	  * Document sequence number of the document
	  */
	public String getDocumentNo();

    /** Column name Due */
    public static final String COLUMNNAME_Due = "Due";

	/** Set Due	  */
	public void setDue (BigDecimal Due);

	/** Get Due	  */
	public BigDecimal getDue();

    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

    /** Column name M_InOut_ID */
    public static final String COLUMNNAME_M_InOut_ID = "M_InOut_ID";

	/** Set Shipment/Receipt.
	  * Material Shipment Document
	  */
	public void setM_InOut_ID (int M_InOut_ID);

	/** Get Shipment/Receipt.
	  * Material Shipment Document
	  */
	public int getM_InOut_ID();

	public I_M_InOut getM_InOut() throws Exception;

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name PaymentAmt */
    public static final String COLUMNNAME_PaymentAmt = "PaymentAmt";

	/** Set PaymentAmt	  */
	public void setPaymentAmt (BigDecimal PaymentAmt);

	/** Get PaymentAmt	  */
	public BigDecimal getPaymentAmt();

    /** Column name supplierChallanCheck */
    public static final String COLUMNNAME_supplierChallanCheck = "supplierChallanCheck";

	/** Set supplierChallanCheck	  */
	public void setsupplierChallanCheck (boolean supplierChallanCheck);

	/** Get supplierChallanCheck	  */
	public boolean issupplierChallanCheck();
	
	  /** Column name invoiceCheck */
    public static final String COLUMNNAME_invoiceCheck = "invoiceCheck";

	/** Set supplierChallanCheck	  */
	public void setinvoiceCheck (boolean invoiceCheck);

	/** Get invoiceCheck	  */
	public boolean isinvoiceCheck();

    /** Column name T_Bill_Checking_ID */
    public static final String COLUMNNAME_T_Bill_Checking_ID = "T_Bill_Checking_ID";

	/** Set T_Bill_Checking	  */
	public void setT_Bill_Checking_ID (int T_Bill_Checking_ID);

	/** Get T_Bill_Checking	  */
	public int getT_Bill_Checking_ID();

	public I_T_Bill_Checking getT_Bill_Checking() throws Exception;

    /** Column name T_Bill_MR_ID */
    public static final String COLUMNNAME_T_Bill_MR_ID = "T_Bill_MR_ID";

	/** Set T_Bill_MR	  */
	public void setT_Bill_MR_ID (int T_Bill_MR_ID);

	/** Get T_Bill_MR	  */
	public int getT_Bill_MR_ID();

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();
	
	//============Added on 2019-10-06 by Shusmita for Security Deposit
	 /** Column name allocatedSD_Amt */
    public static final String COLUMNNAME_allocatedSD_Amt = "allocatedSD_Amt";

	/** Set allocatedSD_Amt	  */
	public void setallocatedSD_Amt (BigDecimal allocatedSD_Amt);

	/** Get allocatedSD_Amt	  */
	public BigDecimal getallocatedSD_Amt();
	
	//============Added on 09 Dec 2020 by rifat for invoice TDS
	 /** Column name TDS_Amt */
    public static final String COLUMNNAME_TDS_Amt = "TDS_Amt";

	/** Set TDS_Amt	  */
	public void setTDS_Amt (BigDecimal TDS_Amt);

	/** Get TDS_Amt	  */
	public BigDecimal getTDS_Amt();
	
	//============Added on 2022-06-27 by Shusmita for invoice VDS
	 /** Column name VDS_Amt */
    public static final String COLUMNNAME_VDS_Amt = "VDS_Amt";

	/** Set VDS_Amt	  */
	public void setVDS_Amt (BigDecimal VDS_Amt);

	/** Get VDS_Amt	  */
	public BigDecimal getVDS_Amt();
}
