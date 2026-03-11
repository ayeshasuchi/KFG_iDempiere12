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
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_bPartner_TermsLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_bPartner_TermsLine extends PO implements I_T_bPartner_TermsLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220801L;

    /** Standard Constructor */
    public X_T_bPartner_TermsLine (Properties ctx, int T_bPartner_TermsLine_ID, String trxName)
    {
      super (ctx, T_bPartner_TermsLine_ID, trxName);
      /** if (T_bPartner_TermsLine_ID == 0)
        {
			setT_bPartner_TermsLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_bPartner_TermsLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_bPartner_TermsLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_Activity getC_Activity() throws RuntimeException
    {
		return (org.compiere.model.I_C_Activity)MTable.get(getCtx(), org.compiere.model.I_C_Activity.Table_Name)
			.getPO(getC_Activity_ID(), get_TrxName());	}

	/** Set Activity.
		@param C_Activity_ID 
		Business Activity
	  */
	public void setC_Activity_ID (int C_Activity_ID)
	{
		if (C_Activity_ID < 1) 
			set_Value (COLUMNNAME_C_Activity_ID, null);
		else 
			set_Value (COLUMNNAME_C_Activity_ID, Integer.valueOf(C_Activity_ID));
	}

	/** Get Activity.
		@return Business Activity
	  */
	public int getC_Activity_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Activity_ID);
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

	/** Set Credit Amount.
		@param CreditAmount Credit Amount	  */
	public void setCreditAmount (BigDecimal CreditAmount)
	{
		set_Value (COLUMNNAME_CreditAmount, CreditAmount);
	}

	/** Get Credit Amount.
		@return Credit Amount	  */
	public BigDecimal getCreditAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CreditAmount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Exclucivity.
		@param Exclucivity Exclucivity	  */
	public void setExclucivity (boolean Exclucivity)
	{
		set_Value (COLUMNNAME_Exclucivity, Boolean.valueOf(Exclucivity));
	}

	/** Get Exclucivity.
		@return Exclucivity	  */
	public boolean isExclucivity () 
	{
		Object oo = get_Value(COLUMNNAME_Exclucivity);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Approved.
		@param IsApproved 
		Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved)
	{
		set_ValueNoCheck (COLUMNNAME_IsApproved, Boolean.valueOf(IsApproved));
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

	/** Set Record Type.
		@param RecordType Record Type	  */
	public void setRecordType (String RecordType)
	{
		set_Value (COLUMNNAME_RecordType, RecordType);
	}

	/** Get Record Type.
		@return Record Type	  */
	public String getRecordType () 
	{
		return (String)get_Value(COLUMNNAME_RecordType);
	}

	public I_T_bPartner_Terms getT_bPartner_Terms() throws RuntimeException
    {
		return (I_T_bPartner_Terms)MTable.get(getCtx(), I_T_bPartner_Terms.Table_Name)
			.getPO(getT_bPartner_Terms_ID(), get_TrxName());	}

	/** Set T_bPartner_Terms.
		@param T_bPartner_Terms_ID T_bPartner_Terms	  */
	public void setT_bPartner_Terms_ID (int T_bPartner_Terms_ID)
	{
		if (T_bPartner_Terms_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_bPartner_Terms_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_bPartner_Terms_ID, Integer.valueOf(T_bPartner_Terms_ID));
	}

	/** Get T_bPartner_Terms.
		@return T_bPartner_Terms	  */
	public int getT_bPartner_Terms_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_bPartner_Terms_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_bPartner_TermsLine.
		@param T_bPartner_TermsLine_ID T_bPartner_TermsLine	  */
	public void setT_bPartner_TermsLine_ID (int T_bPartner_TermsLine_ID)
	{
		if (T_bPartner_TermsLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_bPartner_TermsLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_bPartner_TermsLine_ID, Integer.valueOf(T_bPartner_TermsLine_ID));
	}

	/** Get T_bPartner_TermsLine.
		@return T_bPartner_TermsLine	  */
	public int getT_bPartner_TermsLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_bPartner_TermsLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_bPartner_TermsLine_UU.
		@param T_bPartner_TermsLine_UU T_bPartner_TermsLine_UU	  */
	public void setT_bPartner_TermsLine_UU (String T_bPartner_TermsLine_UU)
	{
		set_Value (COLUMNNAME_T_bPartner_TermsLine_UU, T_bPartner_TermsLine_UU);
	}

	/** Get T_bPartner_TermsLine_UU.
		@return T_bPartner_TermsLine_UU	  */
	public String getT_bPartner_TermsLine_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_bPartner_TermsLine_UU);
	}

	/** Cash = Cash */
	public static final String TREADTERMS_Cash = "Cash";
	/** Credit = Credit */
	public static final String TREADTERMS_Credit = "Credit";
	/** Set Tread Terms.
		@param TreadTerms Tread Terms	  */
	public void setTreadTerms (String TreadTerms)
	{

		set_Value (COLUMNNAME_TreadTerms, TreadTerms);
	}

	/** Get Tread Terms.
		@return Tread Terms	  */
	public String getTreadTerms () 
	{
		return (String)get_Value(COLUMNNAME_TreadTerms);
	}

	/** Set Valid from.
		@param ValidFrom 
		Valid from including this date (first day)
	  */
	public void setValidFrom (Timestamp ValidFrom)
	{
		set_Value (COLUMNNAME_ValidFrom, ValidFrom);
	}

	/** Get Valid from.
		@return Valid from including this date (first day)
	  */
	public Timestamp getValidFrom () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ValidFrom);
	}

	/** Set Valid to.
		@param ValidTo 
		Valid to including this date (last day)
	  */
	public void setValidTo (Timestamp ValidTo)
	{
		set_Value (COLUMNNAME_ValidTo, ValidTo);
	}

	/** Get Valid to.
		@return Valid to including this date (last day)
	  */
	public Timestamp getValidTo () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ValidTo);
	}
	

	/** Set Start Date.
		@param StartDate 
		First effective day (inclusive)
	  */
	public void setStartDate (Timestamp StartDate)
	{
		set_Value (COLUMNNAME_StartDate, StartDate);
	}

	/** Get Start Date.
		@return First effective day (inclusive)
	  */
	public Timestamp getStartDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_StartDate);
	}
	

	public org.compiere.model.I_C_SalesRegion getterritory() throws RuntimeException
    {
		return (org.compiere.model.I_C_SalesRegion)MTable.get(getCtx(), org.compiere.model.I_C_SalesRegion.Table_Name)
			.getPO(getterritory_ID(), get_TrxName());	}

	/** Set territory_ID.
		@param territory_ID territory_ID	  */
	public void setterritory_ID (int territory_ID)
	{
		if (territory_ID < 1) 
			set_Value (COLUMNNAME_territory_ID, null);
		else 
			set_Value (COLUMNNAME_territory_ID, Integer.valueOf(territory_ID));
	}

	/** Get territory_ID.
		@return territory_ID	  */
	public int getterritory_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_territory_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set End Date.
	@param EndDate 
	Last effective date (inclusive)
  */
	public void setEndDate (Timestamp EndDate)
	{
		set_Value (COLUMNNAME_EndDate, EndDate);
	}
	
	/** Get End Date.
		@return Last effective date (inclusive)
	  */
	public Timestamp getEndDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_EndDate);
	}

	

	/** Set Customer.
		@param Customer_ID Customer	  */
	public void setCustomer_ID (int Customer_ID)
	{
		if (Customer_ID < 1) 
			set_Value (COLUMNNAME_Customer_ID, null);
		else 
			set_Value (COLUMNNAME_Customer_ID, Integer.valueOf(Customer_ID));
	}

	/** Get Customer.
		@return Customer	  */
	public int getCustomer_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Customer_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	


	/** Set T_SalesActivity.
		@param T_SalesActivity_ID T_SalesActivity	  */
	public void setT_SalesActivity_ID (int T_SalesActivity_ID)
	{
		if (T_SalesActivity_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_SalesActivity_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_SalesActivity_ID, Integer.valueOf(T_SalesActivity_ID));
	}

	/** Get T_SalesActivity.
		@return T_SalesActivity	  */
	public int getT_SalesActivity_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_SalesActivity_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

}