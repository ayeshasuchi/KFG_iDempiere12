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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_ChallanLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ChallanLine extends PO implements I_T_ChallanLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20221016L;

    /** Standard Constructor */
    public X_T_ChallanLine (Properties ctx, int T_ChallanLine_ID, String trxName)
    {
      super (ctx, T_ChallanLine_ID, trxName);
      /** if (T_ChallanLine_ID == 0)
        {
			setT_ChallanLine_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ChallanLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ChallanLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set aitHeadName.
		@param aitHeadName aitHeadName	  */
	public void setaitHeadName (String aitHeadName)
	{
		set_Value (COLUMNNAME_aitHeadName, aitHeadName);
	}

	/** Get aitHeadName.
		@return aitHeadName	  */
	public String getaitHeadName () 
	{
		return (String)get_Value(COLUMNNAME_aitHeadName);
	}

	/** Set Bill Value.
		@param BillValue Bill Value	  */
	public void setBillValue (BigDecimal BillValue)
	{
		set_Value (COLUMNNAME_BillValue, BillValue);
	}

	/** Get Bill Value.
		@return Bill Value	  */
	public BigDecimal getBillValue () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BillValue);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	public org.compiere.model.I_C_Invoice getC_Invoice() throws RuntimeException
    {
		return (org.compiere.model.I_C_Invoice)MTable.get(getCtx(), org.compiere.model.I_C_Invoice.Table_Name)
			.getPO(getC_Invoice_ID(), get_TrxName());	}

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

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	/** Set Inv Doc.
		@param InvDoc Inv Doc	  */
	public void setInvDoc (String InvDoc)
	{
		set_Value (COLUMNNAME_InvDoc, InvDoc);
	}

	/** Get Inv Doc.
		@return Inv Doc	  */
	public String getInvDoc () 
	{
		return (String)get_Value(COLUMNNAME_InvDoc);
	}

	/** Set InvoiceLineIDs.
		@param InvoiceLineIDs InvoiceLineIDs	  */
	public void setInvoiceLineIDs (String InvoiceLineIDs)
	{
		set_Value (COLUMNNAME_InvoiceLineIDs, InvoiceLineIDs);
	}

	/** Get InvoiceLineIDs.
		@return InvoiceLineIDs	  */
	public String getInvoiceLineIDs () 
	{
		return (String)get_Value(COLUMNNAME_InvoiceLineIDs);
	}

	/** Set poName.
		@param poName poName	  */
	public void setpoName (String poName)
	{
		set_Value (COLUMNNAME_poName, poName);
	}

	/** Get poName.
		@return poName	  */
	public String getpoName () 
	{
		return (String)get_Value(COLUMNNAME_poName);
	}

	/** Set Product Name.
		@param ProductName 
		Name of the Product
	  */
	public void setProductName (String ProductName)
	{
		set_ValueNoCheck (COLUMNNAME_ProductName, ProductName);
	}

	/** Get Product Name.
		@return Name of the Product
	  */
	public String getProductName () 
	{
		return (String)get_Value(COLUMNNAME_ProductName);
	}

	/** Set Tax Amount.
		@param TaxAmt 
		Tax Amount for a document
	  */
	public void setTaxAmt (BigDecimal TaxAmt)
	{
		set_ValueNoCheck (COLUMNNAME_TaxAmt, TaxAmt);
	}

	/** Get Tax Amount.
		@return Tax Amount for a document
	  */
	public BigDecimal getTaxAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TaxAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_Bill_Checking getT_Bill_Checking() throws RuntimeException
    {
		return (I_T_Bill_Checking)MTable.get(getCtx(), I_T_Bill_Checking.Table_Name)
			.getPO(getT_Bill_Checking_ID(), get_TrxName());	}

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

	public I_T_Challan getT_Challan() throws RuntimeException
    {
		return (I_T_Challan)MTable.get(getCtx(), I_T_Challan.Table_Name)
			.getPO(getT_Challan_ID(), get_TrxName());	}

	/** Set T_Challan.
		@param T_Challan_ID T_Challan	  */
	public void setT_Challan_ID (int T_Challan_ID)
	{
		if (T_Challan_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Challan_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Challan_ID, Integer.valueOf(T_Challan_ID));
	}

	/** Get T_Challan.
		@return T_Challan	  */
	public int getT_Challan_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Challan_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ChallanLine.
		@param T_ChallanLine_ID T_ChallanLine	  */
	public void setT_ChallanLine_ID (int T_ChallanLine_ID)
	{
		if (T_ChallanLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ChallanLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ChallanLine_ID, Integer.valueOf(T_ChallanLine_ID));
	}

	/** Get T_ChallanLine.
		@return T_ChallanLine	  */
	public int getT_ChallanLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ChallanLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ChallanLine_UU.
		@param T_ChallanLine_UU T_ChallanLine_UU	  */
	public void setT_ChallanLine_UU (String T_ChallanLine_UU)
	{
		set_Value (COLUMNNAME_T_ChallanLine_UU, T_ChallanLine_UU);
	}

	/** Get T_ChallanLine_UU.
		@return T_ChallanLine_UU	  */
	public String getT_ChallanLine_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ChallanLine_UU);
	}

	/** Set TDS Name.
		@param tdsName TDS Name	  */
	public void settdsName (String tdsName)
	{
		set_Value (COLUMNNAME_tdsName, tdsName);
	}

	/** Get TDS Name.
		@return TDS Name	  */
	public String gettdsName () 
	{
		return (String)get_Value(COLUMNNAME_tdsName);
	}

	/** Set TDS Section.
		@param tdsSection TDS Section	  */
	public void settdsSection (String tdsSection)
	{
		set_Value (COLUMNNAME_tdsSection, tdsSection);
	}

	/** Get TDS Section.
		@return TDS Section	  */
	public String gettdsSection () 
	{
		return (String)get_Value(COLUMNNAME_tdsSection);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	@Override
	public void setC_Payment_ID(int C_Payment_ID) {
		// TODO Auto-generated method stub
		if (C_Payment_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Payment_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Payment_ID, Integer.valueOf(C_Payment_ID));
	}

	@Override
	public int getC_Payment_ID() {
		// TODO Auto-generated method stub
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Payment_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Override
	public void setchallan_percentage(BigDecimal challan_percentage) 
	{
		// TODO Auto-generated method stub
		set_ValueNoCheck (COLUMNNAME_challan_percentage, challan_percentage);
	}

	@Override
	public BigDecimal getchallan_percentage() 
	{
		// TODO Auto-generated method stub

		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_challan_percentage);
		if (bd == null)
			 return Env.ZERO;
		return bd;

	}

	
}