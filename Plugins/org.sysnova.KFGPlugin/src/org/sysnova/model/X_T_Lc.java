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
/** Generated Model - DO NOT CHANGE */
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.util.Env;

/** Generated Model for T_Lc
 *  @author iDempiere (generated) 
 *  @version Release 4.1 - $Id$ */
public class X_T_Lc extends PO implements I_T_Lc, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20180531L;

    /** Standard Constructor */
    public X_T_Lc (Properties ctx, int T_Lc_ID, String trxName)
    {
      super (ctx, T_Lc_ID, trxName);
      /** if (T_Lc_ID == 0)
        {
			setC_BPartner_ID (0);
			setDocAction (null);
// CO
			setDocStatus (null);
// DR
			setlcno (null);
			setlctype (null);
			setT_Lc_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Lc (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Lc[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Bank Details.
		@param bankdetails Bank Details	  */
	public void setbankdetails (String bankdetails)
	{
		set_Value (COLUMNNAME_bankdetails, bankdetails);
	}

	/** Get Bank Details.
		@return Bank Details	  */
	public String getbankdetails () 
	{
		return (String)get_Value(COLUMNNAME_bankdetails);
	}

	/** Set BIN.
		@param bin BIN	  */
	public void setbin (String bin)
	{
		set_Value (COLUMNNAME_bin, bin);
	}

	/** Get BIN.
		@return BIN	  */
	public String getbin () 
	{
		return (String)get_Value(COLUMNNAME_bin);
	}

	public org.compiere.model.I_C_Bank getC_Bank() throws RuntimeException
    {
		return (org.compiere.model.I_C_Bank)MTable.get(getCtx(), org.compiere.model.I_C_Bank.Table_Name)
			.getPO(getC_Bank_ID(), get_TrxName());	
	}

	/** Set Bank.
		@param C_Bank_ID 
		Bank
	  */
	public void setC_Bank_ID (int C_Bank_ID)
	{
		if (C_Bank_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Bank_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Bank_ID, Integer.valueOf(C_Bank_ID));
	}

	/** Get Bank.
		@return Bank
	  */
	public int getC_Bank_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Bank_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
    {
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_Name)
			.getPO(getC_BPartner_ID(), get_TrxName());	}

	/** Set Business Partner .
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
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

	public org.compiere.model.I_C_Country getC_Country() throws RuntimeException
    {
		return (org.compiere.model.I_C_Country)MTable.get(getCtx(), org.compiere.model.I_C_Country.Table_Name)
			.getPO(getC_Country_ID(), get_TrxName());	}

	/** Set Country.
		@param C_Country_ID 
		Country 
	  */
	public void setC_Country_ID (int C_Country_ID)
	{
		if (C_Country_ID < 1) 
			set_Value (COLUMNNAME_C_Country_ID, null);
		else 
			set_Value (COLUMNNAME_C_Country_ID, Integer.valueOf(C_Country_ID));
	}

	/** Get Country.
		@return Country 
	  */
	public int getC_Country_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Country_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Currency getC_Currency() throws RuntimeException
    {
		return (org.compiere.model.I_C_Currency)MTable.get(getCtx(), org.compiere.model.I_C_Currency.Table_Name)
			.getPO(getC_Currency_ID(), get_TrxName());	}

	/** Set Currency.
		@param C_Currency_ID 
		The Currency for this record
	  */
	public void setC_Currency_ID (int C_Currency_ID)
	{
		if (C_Currency_ID < 1) 
			set_Value (COLUMNNAME_C_Currency_ID, null);
		else 
			set_Value (COLUMNNAME_C_Currency_ID, Integer.valueOf(C_Currency_ID));
	}

	/** Get Currency.
		@return The Currency for this record
	  */
	public int getC_Currency_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Currency_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Order getC_Order() throws RuntimeException
    {
		return (org.compiere.model.I_C_Order)MTable.get(getCtx(), org.compiere.model.I_C_Order.Table_Name)
			.getPO(getC_Order_ID(), get_TrxName());	}

	/** Set Order.
		@param C_Order_ID 
		Order
	  */
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Order_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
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

	public org.compiere.model.I_C_PaymentTerm getC_PaymentTerm() throws RuntimeException
    {
		return (org.compiere.model.I_C_PaymentTerm)MTable.get(getCtx(), org.compiere.model.I_C_PaymentTerm.Table_Name)
			.getPO(getC_PaymentTerm_ID(), get_TrxName());	}

	/** Set Payment Term.
		@param C_PaymentTerm_ID 
		The terms of Payment (timing, discount)
	  */
	public void setC_PaymentTerm_ID (int C_PaymentTerm_ID)
	{
		if (C_PaymentTerm_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_PaymentTerm_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_PaymentTerm_ID, Integer.valueOf(C_PaymentTerm_ID));
	}

	/** Get Payment Term.
		@return The terms of Payment (timing, discount)
	  */
	public int getC_PaymentTerm_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_PaymentTerm_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set daysdadp.
		@param daysdadp daysdadp	  */
	public void setdaysdadp (String daysdadp)
	{
		set_Value (COLUMNNAME_daysdadp, daysdadp);
	}

	/** Get daysdadp.
		@return daysdadp	  */
	public String getdaysdadp () 
	{
		return (String)get_Value(COLUMNNAME_daysdadp);
	}

	/** CER = CER */
	public static final String DELIVERYTERMS_CER = "CER";
	/** FOB = FOB */
	public static final String DELIVERYTERMS_FOB = "FOB";
	/** Set Delivery Terms.
		@param deliveryterms Delivery Terms	  */
	public void setdeliveryterms (String deliveryterms)
	{

		set_Value (COLUMNNAME_deliveryterms, deliveryterms);
	}

	/** Get Delivery Terms.
		@return Delivery Terms	  */
	public String getdeliveryterms () 
	{
		return (String)get_Value(COLUMNNAME_deliveryterms);
	}

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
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

		set_Value (COLUMNNAME_DocStatus, DocStatus);
	}

	/** Get Document Status.
		@return The current status of the document
	  */
	public String getDocStatus () 
	{
		return (String)get_Value(COLUMNNAME_DocStatus);
	}

	/** Set Expiry or (planned) completion Date.
		@param expirydate Expiry or (planned) completion Date	  */
	public void setexpirydate (Timestamp expirydate)
	{
		set_Value (COLUMNNAME_expirydate, expirydate);
	}

	/** Get Expiry or (planned) completion Date.
		@return Expiry or (planned) completion Date	  */
	public Timestamp getexpirydate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_expirydate);
	}

	/** The Hongkong and Shanghai Banking Corporation = The Hongkong and Shanghai Banking Corporation */
	public static final String EXPORTERBANK_TheHongkongAndShanghaiBankingCorporation = "The Hongkong and Shanghai Banking Corporation";
	/** Set Exporter Bank.
		@param exporterbank Exporter Bank	  */
	public void setexporterbank (String exporterbank)
	{

		set_Value (COLUMNNAME_exporterbank, exporterbank);
	}

	/** Get Exporter Bank.
		@return Exporter Bank	  */
	public String getexporterbank () 
	{
		return (String)get_Value(COLUMNNAME_exporterbank);
	}

	/** Set IRC.
		@param irc IRC	  */
	public void setirc (String irc)
	{
		set_Value (COLUMNNAME_irc, irc);
	}

	/** Get IRC.
		@return IRC	  */
	public String getirc () 
	{
		return (String)get_Value(COLUMNNAME_irc);
	}

	/** Set Sales Transaction.
		@param IsSOTrx 
		This is a Sales Transaction
	  */
	public void setIsSOTrx (boolean IsSOTrx)
	{
		set_ValueNoCheck (COLUMNNAME_IsSOTrx, Boolean.valueOf(IsSOTrx));
	}

	/** Get Sales Transaction.
		@return This is a Sales Transaction
	  */
	public boolean isSOTrx () 
	{
		Object oo = get_Value(COLUMNNAME_IsSOTrx);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Date Of Issue.
		@param issuedate Date Of Issue	  */
	public void setissuedate (Timestamp issuedate)
	{
		set_Value (COLUMNNAME_issuedate, issuedate);
	}

	/** Get Date Of Issue.
		@return Date Of Issue	  */
	public Timestamp getissuedate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_issuedate);
	}

	/** Set Last Shipment Date.
		@param lastshipdate Last Shipment Date	  */
	public void setlastshipdate (Timestamp lastshipdate)
	{
		set_Value (COLUMNNAME_lastshipdate, lastshipdate);
	}

	/** Get Last Shipment Date.
		@return Last Shipment Date	  */
	public Timestamp getlastshipdate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_lastshipdate);
	}

	/** Set LC Application Rules.
		@param lcapplicationrules LC Application Rules	  */
	public void setlcapplicationrules (String lcapplicationrules)
	{
		set_Value (COLUMNNAME_lcapplicationrules, lcapplicationrules);
	}

	/** Get LC Application Rules.
		@return LC Application Rules	  */
	public String getlcapplicationrules () 
	{
		return (String)get_Value(COLUMNNAME_lcapplicationrules);
	}

	/** Set L/C Number.
		@param lcno L/C Number	  */
	public void setlcno (String lcno)
	{
		set_Value (COLUMNNAME_lcno, lcno);
	}

	/** Get L/C Number.
		@return L/C Number	  */
	public String getlcno () 
	{
		return (String)get_Value(COLUMNNAME_lcno);
	}

	/** Set L/C Serial No.
		@param lcslno L/C Serial No	  */
	public void setlcslno (String lcslno)
	{
		set_Value (COLUMNNAME_lcslno, lcslno);
	}

	/** Get L/C Serial No.
		@return L/C Serial No	  */
	public String getlcslno () 
	{
		return (String)get_Value(COLUMNNAME_lcslno);
	}

	/** Set Lc Status.
		@param lcstatus Lc Status	  */
	public void setlcstatus (String lcstatus)
	{
		set_Value (COLUMNNAME_lcstatus, lcstatus);
	}

	/** Get Lc Status.
		@return Lc Status	  */
	public String getlcstatus () 
	{
		return (String)get_Value(COLUMNNAME_lcstatus);
	}

	/** Back To Back (L/C) = B */
	public static final String LCTYPE_BackToBackLC = "B";
	/** Master (L/C) = M */
	public static final String LCTYPE_MasterLC = "M";
	/** Set L/C Type.
		@param lctype L/C Type	  */
	public void setlctype (String lctype)
	{

		set_Value (COLUMNNAME_lctype, lctype);
	}

	/** Get L/C Type.
		@return L/C Type	  */
	public String getlctype () 
	{
		return (String)get_Value(COLUMNNAME_lctype);
	}

	/** Set L/C Value.
		@param lcvalue L/C Value	  */
	public void setlcvalue (BigDecimal lcvalue)
	{
		set_Value (COLUMNNAME_lcvalue, lcvalue);
	}

	/** Get L/C Value.
		@return L/C Value	  */
	public BigDecimal getlcvalue () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_lcvalue);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Master Lc Date.
		@param masterlcdate Master Lc Date	  */
	public void setmasterlcdate (Timestamp masterlcdate)
	{
		set_Value (COLUMNNAME_masterlcdate, masterlcdate);
	}

	/** Get Master Lc Date.
		@return Master Lc Date	  */
	public Timestamp getmasterlcdate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_masterlcdate);
	}

	/** Set Master Lc No.
		@param masterlcno Master Lc No	  */
	public void setmasterlcno (String masterlcno)
	{
		set_Value (COLUMNNAME_masterlcno, masterlcno);
	}

	/** Get Master Lc No.
		@return Master Lc No	  */
	public String getmasterlcno () 
	{
		return (String)get_Value(COLUMNNAME_masterlcno);
	}

	/** Set Maturity Date.
		@param maturitydate Maturity Date	  */
	public void setmaturitydate (Timestamp maturitydate)
	{
		set_Value (COLUMNNAME_maturitydate, maturitydate);
	}

	/** Get Maturity Date.
		@return Maturity Date	  */
	public Timestamp getmaturitydate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_maturitydate);
	}

	/** Set Mode of Payment.
		@param modeofpayment Mode of Payment	  */
	public void setmodeofpayment (String modeofpayment)
	{
		set_Value (COLUMNNAME_modeofpayment, modeofpayment);
	}

	/** Get Mode of Payment.
		@return Mode of Payment	  */
	public String getmodeofpayment () 
	{
		return (String)get_Value(COLUMNNAME_modeofpayment);
	}

	/** Set Note.
		@param Note 
		Optional additional user defined information
	  */
	public void setNote (String Note)
	{
		set_Value (COLUMNNAME_Note, Note);
	}

	/** Get Note.
		@return Optional additional user defined information
	  */
	public String getNote () 
	{
		return (String)get_Value(COLUMNNAME_Note);
	}

	/** Set LC Opening Date.
		@param opendate LC Opening Date	  */
	public void setopendate (Timestamp opendate)
	{
		set_Value (COLUMNNAME_opendate, opendate);
	}

	/** Get LC Opening Date.
		@return LC Opening Date	  */
	public Timestamp getopendate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_opendate);
	}

	/** Prohibited = Prohibited */
	public static final String PARTIALSHIPMENT_Prohibited = "Prohibited";
	/** Allowed = Allowed */
	public static final String PARTIALSHIPMENT_Allowed = "Allowed";
	/** Set Partial Shipment.
		@param partialshipment Partial Shipment	  */
	public void setpartialshipment (String partialshipment)
	{

		set_Value (COLUMNNAME_partialshipment, partialshipment);
	}

	/** Get Partial Shipment.
		@return Partial Shipment	  */
	public String getpartialshipment () 
	{
		return (String)get_Value(COLUMNNAME_partialshipment);
	}

	/** Set Payment date.
		@param PayDate 
		Date Payment made
	  */
	public void setPayDate (Timestamp PayDate)
	{
		set_Value (COLUMNNAME_PayDate, PayDate);
	}

	/** Get Payment date.
		@return Date Payment made
	  */
	public Timestamp getPayDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_PayDate);
	}

	/** Set printlc.
		@param printlc printlc	  */
	public void setprintlc (boolean printlc)
	{
		set_Value (COLUMNNAME_printlc, Boolean.valueOf(printlc));
	}

	/** Get printlc.
		@return printlc	  */
	public boolean isprintlc () 
	{
		Object oo = get_Value(COLUMNNAME_printlc);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Provably Shipment Date.
		@param provablyshipmentdate Provably Shipment Date	  */
	public void setprovablyshipmentdate (Timestamp provablyshipmentdate)
	{
		set_Value (COLUMNNAME_provablyshipmentdate, provablyshipmentdate);
	}

	/** Get Provably Shipment Date.
		@return Provably Shipment Date	  */
	public Timestamp getprovablyshipmentdate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_provablyshipmentdate);
	}

	/** Set Shipping Condition.
		@param shipcondition Shipping Condition	  */
	public void setshipcondition (String shipcondition)
	{
		set_Value (COLUMNNAME_shipcondition, shipcondition);
	}

	/** Get Shipping Condition.
		@return Shipping Condition	  */
	public String getshipcondition () 
	{
		return (String)get_Value(COLUMNNAME_shipcondition);
	}

	/** Set Shipment From.
		@param shipmentfrom Shipment From	  */
	public void setshipmentfrom (String shipmentfrom)
	{
		set_Value (COLUMNNAME_shipmentfrom, shipmentfrom);
	}

	/** Get Shipment From.
		@return Shipment From	  */
	public String getshipmentfrom () 
	{
		return (String)get_Value(COLUMNNAME_shipmentfrom);
	}

	/** Set Shipment To.
		@param shipmentto Shipment To	  */
	public void setshipmentto (String shipmentto)
	{
		set_Value (COLUMNNAME_shipmentto, shipmentto);
	}

	/** Get Shipment To.
		@return Shipment To	  */
	public String getshipmentto () 
	{
		return (String)get_Value(COLUMNNAME_shipmentto);
	}

	/** Prohibited = Prohibited */
	public static final String THIRDPRATYSHIPMENT_Prohibited = "Prohibited";
	/** Allowed = Allowed */
	public static final String THIRDPRATYSHIPMENT_Allowed = "Allowed";
	/** Set Third Praty Shipment.
		@param thirdpratyshipment Third Praty Shipment	  */
	public void setthirdpratyshipment (String thirdpratyshipment)
	{

		set_Value (COLUMNNAME_thirdpratyshipment, thirdpratyshipment);
	}

	/** Get Third Praty Shipment.
		@return Third Praty Shipment	  */
	public String getthirdpratyshipment () 
	{
		return (String)get_Value(COLUMNNAME_thirdpratyshipment);
	}

	/** Set TIN.
		@param tin TIN	  */
	public void settin (String tin)
	{
		set_Value (COLUMNNAME_tin, tin);
	}

	/** Get TIN.
		@return TIN	  */
	public String gettin () 
	{
		return (String)get_Value(COLUMNNAME_tin);
	}

	/** Set T_Lc.
		@param T_Lc_ID T_Lc	  */
	public void setT_Lc_ID (int T_Lc_ID)
	{
		if (T_Lc_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Lc_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Lc_ID, Integer.valueOf(T_Lc_ID));
	}

	/** Get T_Lc.
		@return T_Lc	  */
	public int getT_Lc_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Lc_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Lc_UU.
		@param T_Lc_UU T_Lc_UU	  */
	public void setT_Lc_UU (String T_Lc_UU)
	{
		set_ValueNoCheck (COLUMNNAME_T_Lc_UU, T_Lc_UU);
	}

	/** Get T_Lc_UU.
		@return T_Lc_UU	  */
	public String getT_Lc_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_Lc_UU);
	}

	/** Prohibited = Prohibited */
	public static final String TRANSFERABLE_Prohibited = "Prohibited";
	/** Allowed = Allowed */
	public static final String TRANSFERABLE_Allowed = "Allowed";
	/** Set Transferable.
		@param transferable Transferable	  */
	public void settransferable (String transferable)
	{

		set_Value (COLUMNNAME_transferable, transferable);
	}

	/** Get Transferable.
		@return Transferable	  */
	public String gettransferable () 
	{
		return (String)get_Value(COLUMNNAME_transferable);
	}

	/** Prohibited = Prohibited */
	public static final String TRANSSHIPMENT_Prohibited = "Prohibited";
	/** Allowed = Allowed */
	public static final String TRANSSHIPMENT_Allowed = "Allowed";
	/** Set Trans Shipment.
		@param transshipment Trans Shipment	  */
	public void settransshipment (String transshipment)
	{

		set_Value (COLUMNNAME_transshipment, transshipment);
	}

	/** Get Trans Shipment.
		@return Trans Shipment	  */
	public String gettransshipment () 
	{
		return (String)get_Value(COLUMNNAME_transshipment);
	}
	
	public void setIssettlement (boolean Issettlement)
	{
		set_ValueNoCheck (COLUMNNAME_Issettlement, Boolean.valueOf(Issettlement));
	}

	/** Get Approved.
		@return Indicates if this document requires approval
	  */
	public boolean Issettlement () 
	{
		Object oo = get_Value(COLUMNNAME_Issettlement);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	/**
	 * Landed cost calculation for Average Invoice Costing Method
	 * @Mail: Landed cost calculation_Draft (Revised)
	 * @Date: 14 May 2019
	 * @author Rifat
	 * 
	 */

	/** Set Business Partner .
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setT_ProformaInvoice_ID (int T_ProformaInvoice_ID)
	{
		if (T_ProformaInvoice_ID < 1) 
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, null);
		else 
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, Integer.valueOf(T_ProformaInvoice_ID));
	}

	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getT_ProformaInvoice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProformaInvoice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}