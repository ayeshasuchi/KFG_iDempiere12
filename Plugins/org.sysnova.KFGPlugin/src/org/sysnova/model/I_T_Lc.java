/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.util.KeyNamePair;

/** Generated Interface for T_Lc
 *  @author iDempiere (generated) 
 *  @version Release 4.1
 */
public interface I_T_Lc 
{

    /** TableName=T_Lc */
    public static final String Table_Name = "T_Lc";

    /** AD_Table_ID=1000319 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Client.
	  * Client/Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within client
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within client
	  */
	public int getAD_Org_ID();

    /** Column name bankdetails */
    public static final String COLUMNNAME_bankdetails = "bankdetails";

	/** Set Bank Details	  */
	public void setbankdetails (String bankdetails);

	/** Get Bank Details	  */
	public String getbankdetails();

    /** Column name bin */
    public static final String COLUMNNAME_bin = "bin";

	/** Set BIN	  */
	public void setbin (String bin);

	/** Get BIN	  */
	public String getbin();

    /** Column name C_Bank_ID */
    public static final String COLUMNNAME_C_Bank_ID = "C_Bank_ID";

	/** Set Bank.
	  * Bank
	  */
	public void setC_Bank_ID (int C_Bank_ID);

	/** Get Bank.
	  * Bank
	  */
	public int getC_Bank_ID();

	public org.compiere.model.I_C_Bank getC_Bank() throws RuntimeException;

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

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException;

    /** Column name C_Country_ID */
    public static final String COLUMNNAME_C_Country_ID = "C_Country_ID";

	/** Set Country.
	  * Country 
	  */
	public void setC_Country_ID (int C_Country_ID);

	/** Get Country.
	  * Country 
	  */
	public int getC_Country_ID();

	public org.compiere.model.I_C_Country getC_Country() throws RuntimeException;

    /** Column name C_Currency_ID */
    public static final String COLUMNNAME_C_Currency_ID = "C_Currency_ID";

	/** Set Currency.
	  * The Currency for this record
	  */
	public void setC_Currency_ID (int C_Currency_ID);

	/** Get Currency.
	  * The Currency for this record
	  */
	public int getC_Currency_ID();

	public org.compiere.model.I_C_Currency getC_Currency() throws RuntimeException;

    /** Column name C_Order_ID */
    public static final String COLUMNNAME_C_Order_ID = "C_Order_ID";

	/** Set Order.
	  * Order
	  */
	public void setC_Order_ID (int C_Order_ID);

	/** Get Order.
	  * Order
	  */
	public int getC_Order_ID();

	public org.compiere.model.I_C_Order getC_Order() throws RuntimeException;

    /** Column name C_PaymentTerm_ID */
    public static final String COLUMNNAME_C_PaymentTerm_ID = "C_PaymentTerm_ID";

	/** Set Payment Term.
	  * The terms of Payment (timing, discount)
	  */
	public void setC_PaymentTerm_ID (int C_PaymentTerm_ID);

	/** Get Payment Term.
	  * The terms of Payment (timing, discount)
	  */
	public int getC_PaymentTerm_ID();

	public org.compiere.model.I_C_PaymentTerm getC_PaymentTerm() throws RuntimeException;

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name daysdadp */
    public static final String COLUMNNAME_daysdadp = "daysdadp";

	/** Set daysdadp	  */
	public void setdaysdadp (String daysdadp);

	/** Get daysdadp	  */
	public String getdaysdadp();

    /** Column name deliveryterms */
    public static final String COLUMNNAME_deliveryterms = "deliveryterms";

	/** Set Delivery Terms	  */
	public void setdeliveryterms (String deliveryterms);

	/** Get Delivery Terms	  */
	public String getdeliveryterms();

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

    /** Column name DocAction */
    public static final String COLUMNNAME_DocAction = "DocAction";

	/** Set Document Action.
	  * The targeted status of the document
	  */
	public void setDocAction (String DocAction);

	/** Get Document Action.
	  * The targeted status of the document
	  */
	public String getDocAction();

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

    /** Column name expirydate */
    public static final String COLUMNNAME_expirydate = "expirydate";

	/** Set Expiry or (planned) completion Date	  */
	public void setexpirydate (Timestamp expirydate);

	/** Get Expiry or (planned) completion Date	  */
	public Timestamp getexpirydate();

    /** Column name exporterbank */
    public static final String COLUMNNAME_exporterbank = "exporterbank";

	/** Set Exporter Bank	  */
	public void setexporterbank (String exporterbank);

	/** Get Exporter Bank	  */
	public String getexporterbank();

    /** Column name irc */
    public static final String COLUMNNAME_irc = "irc";

	/** Set IRC	  */
	public void setirc (String irc);

	/** Get IRC	  */
	public String getirc();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name IsSOTrx */
    public static final String COLUMNNAME_IsSOTrx = "IsSOTrx";

	/** Set Sales Transaction.
	  * This is a Sales Transaction
	  */
	public void setIsSOTrx (boolean IsSOTrx);

	/** Get Sales Transaction.
	  * This is a Sales Transaction
	  */
	public boolean isSOTrx();

    /** Column name issuedate */
    public static final String COLUMNNAME_issuedate = "issuedate";

	/** Set Date Of Issue	  */
	public void setissuedate (Timestamp issuedate);

	/** Get Date Of Issue	  */
	public Timestamp getissuedate();

    /** Column name lastshipdate */
    public static final String COLUMNNAME_lastshipdate = "lastshipdate";

	/** Set Last Shipment Date	  */
	public void setlastshipdate (Timestamp lastshipdate);

	/** Get Last Shipment Date	  */
	public Timestamp getlastshipdate();

    /** Column name lcapplicationrules */
    public static final String COLUMNNAME_lcapplicationrules = "lcapplicationrules";

	/** Set LC Application Rules	  */
	public void setlcapplicationrules (String lcapplicationrules);

	/** Get LC Application Rules	  */
	public String getlcapplicationrules();

    /** Column name lcno */
    public static final String COLUMNNAME_lcno = "lcno";

	/** Set L/C Number	  */
	public void setlcno (String lcno);

	/** Get L/C Number	  */
	public String getlcno();

    /** Column name lcslno */
    public static final String COLUMNNAME_lcslno = "lcslno";

	/** Set L/C Serial No	  */
	public void setlcslno (String lcslno);

	/** Get L/C Serial No	  */
	public String getlcslno();

    /** Column name lcstatus */
    public static final String COLUMNNAME_lcstatus = "lcstatus";

	/** Set Lc Status	  */
	public void setlcstatus (String lcstatus);

	/** Get Lc Status	  */
	public String getlcstatus();

    /** Column name lctype */
    public static final String COLUMNNAME_lctype = "lctype";

	/** Set L/C Type	  */
	public void setlctype (String lctype);

	/** Get L/C Type	  */
	public String getlctype();

    /** Column name lcvalue */
    public static final String COLUMNNAME_lcvalue = "lcvalue";

	/** Set L/C Value	  */
	public void setlcvalue (BigDecimal lcvalue);

	/** Get L/C Value	  */
	public BigDecimal getlcvalue();

    /** Column name masterlcdate */
    public static final String COLUMNNAME_masterlcdate = "masterlcdate";

	/** Set Master Lc Date	  */
	public void setmasterlcdate (Timestamp masterlcdate);

	/** Get Master Lc Date	  */
	public Timestamp getmasterlcdate();

    /** Column name masterlcno */
    public static final String COLUMNNAME_masterlcno = "masterlcno";

	/** Set Master Lc No	  */
	public void setmasterlcno (String masterlcno);

	/** Get Master Lc No	  */
	public String getmasterlcno();

    /** Column name maturitydate */
    public static final String COLUMNNAME_maturitydate = "maturitydate";

	/** Set Maturity Date	  */
	public void setmaturitydate (Timestamp maturitydate);

	/** Get Maturity Date	  */
	public Timestamp getmaturitydate();

    /** Column name modeofpayment */
    public static final String COLUMNNAME_modeofpayment = "modeofpayment";

	/** Set Mode of Payment	  */
	public void setmodeofpayment (String modeofpayment);

	/** Get Mode of Payment	  */
	public String getmodeofpayment();

    /** Column name Note */
    public static final String COLUMNNAME_Note = "Note";

	/** Set Note.
	  * Optional additional user defined information
	  */
	public void setNote (String Note);

	/** Get Note.
	  * Optional additional user defined information
	  */
	public String getNote();

    /** Column name opendate */
    public static final String COLUMNNAME_opendate = "opendate";

	/** Set LC Opening Date	  */
	public void setopendate (Timestamp opendate);

	/** Get LC Opening Date	  */
	public Timestamp getopendate();

    /** Column name partialshipment */
    public static final String COLUMNNAME_partialshipment = "partialshipment";

	/** Set Partial Shipment	  */
	public void setpartialshipment (String partialshipment);

	/** Get Partial Shipment	  */
	public String getpartialshipment();

    /** Column name PayDate */
    public static final String COLUMNNAME_PayDate = "PayDate";

	/** Set Payment date.
	  * Date Payment made
	  */
	public void setPayDate (Timestamp PayDate);

	/** Get Payment date.
	  * Date Payment made
	  */
	public Timestamp getPayDate();

    /** Column name printlc */
    public static final String COLUMNNAME_printlc = "printlc";

	/** Set printlc	  */
	public void setprintlc (boolean printlc);

	/** Get printlc	  */
	public boolean isprintlc();

    /** Column name provablyshipmentdate */
    public static final String COLUMNNAME_provablyshipmentdate = "provablyshipmentdate";

	/** Set Provably Shipment Date	  */
	public void setprovablyshipmentdate (Timestamp provablyshipmentdate);

	/** Get Provably Shipment Date	  */
	public Timestamp getprovablyshipmentdate();

    /** Column name shipcondition */
    public static final String COLUMNNAME_shipcondition = "shipcondition";

	/** Set Shipping Condition	  */
	public void setshipcondition (String shipcondition);

	/** Get Shipping Condition	  */
	public String getshipcondition();

    /** Column name shipmentfrom */
    public static final String COLUMNNAME_shipmentfrom = "shipmentfrom";

	/** Set Shipment From	  */
	public void setshipmentfrom (String shipmentfrom);

	/** Get Shipment From	  */
	public String getshipmentfrom();

    /** Column name shipmentto */
    public static final String COLUMNNAME_shipmentto = "shipmentto";

	/** Set Shipment To	  */
	public void setshipmentto (String shipmentto);

	/** Get Shipment To	  */
	public String getshipmentto();

    /** Column name thirdpratyshipment */
    public static final String COLUMNNAME_thirdpratyshipment = "thirdpratyshipment";

	/** Set Third Praty Shipment	  */
	public void setthirdpratyshipment (String thirdpratyshipment);

	/** Get Third Praty Shipment	  */
	public String getthirdpratyshipment();

    /** Column name tin */
    public static final String COLUMNNAME_tin = "tin";

	/** Set TIN	  */
	public void settin (String tin);

	/** Get TIN	  */
	public String gettin();

    /** Column name T_Lc_ID */
    public static final String COLUMNNAME_T_Lc_ID = "T_Lc_ID";

	/** Set T_Lc	  */
	public void setT_Lc_ID (int T_Lc_ID);

	/** Get T_Lc	  */
	public int getT_Lc_ID();

    /** Column name T_Lc_UU */
    public static final String COLUMNNAME_T_Lc_UU = "T_Lc_UU";

	/** Set T_Lc_UU	  */
	public void setT_Lc_UU (String T_Lc_UU);

	/** Get T_Lc_UU	  */
	public String getT_Lc_UU();

    /** Column name transferable */
    public static final String COLUMNNAME_transferable = "transferable";

	/** Set Transferable	  */
	public void settransferable (String transferable);

	/** Get Transferable	  */
	public String gettransferable();

    /** Column name transshipment */
    public static final String COLUMNNAME_transshipment = "transshipment";

	/** Set Trans Shipment	  */
	public void settransshipment (String transshipment);

	/** Get Trans Shipment	  */
	public String gettransshipment();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();
	
	/** Column name IsApproved */
    public static final String COLUMNNAME_Issettlement = "Issettlement";

	/** Set Approved.
	  * Indicates if this document requires approval
	  */
	public void setIssettlement (boolean Issettlement);

	/** Get Approved.
	  * Indicates if this document requires approval
	  */
	public boolean Issettlement();
	
	/**
	 * Landed cost calculation for Average Invoice Costing Method
	 * @Mail: Landed cost calculation_Draft (Revised)
	 * @Date: 14 May 2019
	 * @author Rifat
	 * 
	 */
	/** Column name C_BPartner_ID */
    public static final String COLUMNNAME_T_ProformaInvoice_ID = "T_ProformaInvoice_ID";

	/** Set Business Partner .
	  * Identifies a Business Partner
	  */
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID);
}
