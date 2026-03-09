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

/** Generated Interface for T_Bill_InvFinancing
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_Bill_InvFinancing 
{

    /** TableName=T_Bill_InvFinancing */
    public static final String Table_Name = "T_Bill_InvFinancing";

    /** AD_Table_ID=1000153 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 6 - System - Client 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(6);

    /** Load Meta Data */

    /** Column name C_BPartner_ID */
    public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";

	/** Set Business Partner .
	  * Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID);

	/** Get Business Partner .
	  * Identifies a Business Partner
	  */
	public int getC_BPartner_ID();

	public I_C_BPartner getC_BPartner() throws Exception;


    /** Column name C_Bank_ID*/
    public static final String COLUMNNAME_C_Bank_ID = "C_Bank_ID";

	/** Set Bank.
	  * Bank Identifier
	  */
	public void setC_Bank_ID (int C_Bank_ID);

	/** Get C_Bank_ID.
	  * C_Bank_ID Identifier
	  */
	public int getC_Bank_ID();


    /** Column name C_BankAccount_ID */
    public static final String COLUMNNAME_C_BankAccount_ID = "C_BankAccount_ID";

	/** Set C_BankAccount_ID.
	  * C_BankAccount_ID
	  */
	public void setC_BankAccount_ID (int C_BankAccount_ID);

	/** Get C_BankAccount_ID.
	  * C_BankAccount_ID
	  */
	public int getC_BankAccount_ID();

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

    /** Column name AccountNo*/
    public static final String COLUMNNAME_AccountNo = "AccountNo";

	/** Set AccountNo.
	  * AccountNo
	  */
	public void setAccountNo (String AccountNo);

	/** Get AccountNo.
	  * AccountNo
	  */
	public String getAccountNo();

    /** Column name AccountName*/
    public static final String COLUMNNAME_AccountName = "AccountName";

	/** Set AccountName.
	  * AccountName
	  */
	public void setAccountName (String AccountName);
	


	/** Get AccountName.
	  * AccountName
	  */
	public String getAccountName();

 /** Column name branchName*/
    public static final String COLUMNNAME_branchName = "branchName";

	/** Set branchName.
	  * branchName
	  */
	public void setbranchName (String branchName);

	/** Get branchName.
	  * branchName
	  */
	public String getbranchName();

 /** Column name toBank*/
    public static final String COLUMNNAME_toBank = "toBank";

	/** Set toBank.
	  * toBank
	  */
	public void settoBank (String toBank);

	/** Get toBank.
	  * toBank
	  */
	public String gettoBank();

    /** Column name PaymentAmt */
    public static final String COLUMNNAME_PaymentAmt = "PaymentAmt";

	/** Set PaymentAmt	  */
	public void setPaymentAmt (BigDecimal PaymentAmt);

	/** Get PaymentAmt	  */
	public BigDecimal getPaymentAmt();

    /** Column name T_Bill_InvFinancing_ID */
    public static final String COLUMNNAME_T_Bill_InvFinancing_ID = "T_Bill_InvFinancing_ID";

	/** Set T_Bill_InvFinancing	  */
	public void setT_Bill_InvFinancing_ID (int T_Bill_InvFinancing_ID);

	/** Get T_Bill_InvFinancing	  */
	public int getT_Bill_InvFinancing_ID();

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
	
	/** Column name RoutingNo*/
	public static final String COLUMNNAME_RoutingNo = "RoutingNo";

	/** Set RoutingNo.
	  * RoutingNo
	  */
	public void setRoutingNo (String RoutingNo);
	
	/** Get RoutingNo.
	  * RoutingNo
	  */
	public String getRoutingNo();
	
	/** Column name C_BP_BankAccount_ID*/
	public static final String COLUMNNAME_C_BP_BankAccount_ID = "C_BP_BankAccount_ID";
	
	/** Set C_BP_BankAccount_ID.
	  * C_BP_BankAccount_ID
	  */
	public void setC_BP_BankAccount_ID (int C_BP_BankAccount_ID);
	
	/** Get C_BP_BankAccount_ID.
	  * C_BP_BankAccount_ID
	  */
	public int getC_BP_BankAccount_ID();
	
	/** Column name printFormatName*/
	public static final String COLUMNNAME_InvoiceFinancingFormat = "InvoiceFinancingFormat";

	/** Set InvoiceFinancingFormat.
	  * printFormatName
	  */
	public void setInvoiceFinancingFormat (String InvoiceFinancingFormat);
	
	/** Get InvoiceFinancingFormat.
	  * printFormatName
	  */
	public String getInvoiceFinancingFormat();
	
	 /** Column name IsStimulas */
    public static final String COLUMNNAME_IsStimulas = "IsStimulas";

	/** Set IsStimulas.
	  
	  */
	public void setIsStimulas (boolean IsStimulas);

	/** Get IsStimulas.
	  
	  */
	public boolean isIsStimulas();
	
	//====Added by Ayesha
    /** Column name DocStatus */
    public static final String COLUMNNAME_DocStatus = "DocStatus";

	/** Set Document Status.
	  * The current status of the document
	  */
	public void setDocStatus (String DocStatus);

	/** Get Document Status.
	  * The current status of the document
	  */
	public String getDocStatus();
	//end
	//=================================Added on 2020-03-25 by shusmita
	
	 /** Column name Bill_Payment_Type */
    public static final String COLUMNNAME_Bill_Payment_Type = "Bill_Payment_Type";

	/** Set Bill_Payment_Type.
	  */
	public void setBill_Payment_Type (String Bill_Payment_Type);

	/** Get Bill_Payment_Type.
	  */
	public String getBill_Payment_Type();
	
	//=======Added on 2021-07-02 by shusmita
	
	 /** Column name customOffCode */
    public static final String COLUMNNAME_customOffCode = "customOffCode";

	/** Set customOffCode.
	  */
	public void setcustomOffCode (String customOffCode);

	/** Get customOffCode.
	  */
	public String getcustomOffCode();
	

	 /** Column name regYear */
   public static final String COLUMNNAME_regYear = "regYear";

	/** Set regYear.
	  */
	public void setregYear (String regYear);

	/** Get regYear.
	  */
	public String getregYear();
	
	/** Column name regNo */
   public static final String COLUMNNAME_regNo = "regNo";

	/** Set regNo.
	  */
	public void setregNo (String regNo);

	/** Get regNo.
	  */
	public String getregNo();
	
	/** Column name declarantCode */
   public static final String COLUMNNAME_declarantCode = "declarantCode";

	/** Set declarantCode.
	  */
	public void setdeclarantCode (String declarantCode);

	/** Get declarantCode.
	  */
	public String getdeclarantCode();
	
	
/** Column name rcvrAddress */
   public static final String COLUMNNAME_rcvrAddress = "rcvrAddress";

	/** Set rcvrAddress.
	  */
	public void setrcvrAddress (String rcvrAddress);

	/** Get rcvrAddress.
	  */
	public String getrcvrAddress();
	
	/** Column name whtAmt */
   public static final String COLUMNNAME_whtAmt = "whtAmt";

	/** Set whtAmt.
	  */
	public void setwhtAmt (BigDecimal whtAmt);

	/** Get whtAmt.
	  */
	public BigDecimal getwhtAmt();
	
}

