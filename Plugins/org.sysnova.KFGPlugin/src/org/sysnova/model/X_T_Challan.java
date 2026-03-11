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

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.util.Env;
import org.compiere.model.I_C_DocType;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_Challan
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_Challan extends PO implements I_T_Challan, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20221018L;

    /** Standard Constructor */
    public X_T_Challan (Properties ctx, int T_Challan_ID, String trxName)
    {
      super (ctx, T_Challan_ID, trxName);
      /** if (T_Challan_ID == 0)
        {
			setT_Challan_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_Challan (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Challan[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set binNumber.
		@param binNumber binNumber	  */
	public void setbinNumber (String binNumber)
	{
		set_Value (COLUMNNAME_binNumber, binNumber);
	}

	/** Get binNumber.
		@return binNumber	  */
	public String getbinNumber () 
	{
		return (String)get_Value(COLUMNNAME_binNumber);
	}

	/** Set BIN Organization.
		@param Bin_Org_ID BIN Organization	  */
	public void setBin_Org_ID (int Bin_Org_ID)
	{
		if (Bin_Org_ID < 1) 
			set_Value (COLUMNNAME_Bin_Org_ID, null);
		else 
			set_Value (COLUMNNAME_Bin_Org_ID, Integer.valueOf(Bin_Org_ID));
	}

	/** Get BIN Organization.
		@return BIN Organization	  */
	public int getBin_Org_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Bin_Org_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Challan_Code.
		@param Challan_Code Challan_Code	  */
	public void setChallan_Code (String Challan_Code)
	{
		set_Value (COLUMNNAME_Challan_Code, Challan_Code);
	}

	/** Get Challan_Code.
		@return Challan_Code	  */
	public String getChallan_Code () 
	{
		return (String)get_Value(COLUMNNAME_Challan_Code);
	}

	/** Set Challan NO.
		@param ChallanNO Challan NO	  */
	public void setChallanNO (String ChallanNO)
	{
		set_Value (COLUMNNAME_ChallanNO, ChallanNO);
	}

	/** Get Challan NO.
		@return Challan NO	  */
	public String getChallanNO () 
	{
		return (String)get_Value(COLUMNNAME_ChallanNO);
	}

	/** Set Challan Type.
		@param ChallanType Challan Type	  */
	public void setChallanType (String ChallanType)
	{
		set_Value (COLUMNNAME_ChallanType, ChallanType);
	}

	/** Get Challan Type.
		@return Challan Type	  */
	public String getChallanType () 
	{
		return (String)get_Value(COLUMNNAME_ChallanType);
	}

	/** Set Date From.
		@param DateFrom 
		Starting date for a range
	  */
	public void setDateFrom (Timestamp DateFrom)
	{
		set_Value (COLUMNNAME_DateFrom, DateFrom);
	}

	/** Get Date From.
		@return Starting date for a range
	  */
	public Timestamp getDateFrom () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateFrom);
	}

	/** Set Date To.
		@param DateTo 
		End date of a date range
	  */
	public void setDateTo (Timestamp DateTo)
	{
		set_Value (COLUMNNAME_DateTo, DateTo);
	}

	/** Get Date To.
		@return End date of a date range
	  */
	public Timestamp getDateTo () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTo);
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
		set_ValueNoCheck (COLUMNNAME_DocumentNo, DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getDocumentNo () 
	{
		return (String)get_Value(COLUMNNAME_DocumentNo);
	}

	/** Set Grand Total.
		@param GrandTotal 
		Total amount of document
	  */
	public void setGrandTotal (BigDecimal GrandTotal)
	{
		set_ValueNoCheck (COLUMNNAME_GrandTotal, GrandTotal);
	}

	/** Get Grand Total.
		@return Total amount of document
	  */
	public BigDecimal getGrandTotal () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_GrandTotal);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set TaxCode.
		@param TaxCode TaxCode	  */
	public void setTaxCode (String TaxCode)
	{
		set_Value (COLUMNNAME_TaxCode, TaxCode);
	}

	/** Get TaxCode.
		@return TaxCode	  */
	public String getTaxCode () 
	{
		return (String)get_Value(COLUMNNAME_TaxCode);
	}

	/** Set taxLawName.
		@param taxLawName taxLawName	  */
	public void settaxLawName (String taxLawName)
	{
		set_Value (COLUMNNAME_taxLawName, taxLawName);
	}

	/** Get taxLawName.
		@return taxLawName	  */
	public String gettaxLawName () 
	{
		return (String)get_Value(COLUMNNAME_taxLawName);
	}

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

	/** Set T_Challan_UU.
		@param T_Challan_UU T_Challan_UU	  */
	public void setT_Challan_UU (String T_Challan_UU)
	{
		set_Value (COLUMNNAME_T_Challan_UU, T_Challan_UU);
	}

	/** Get T_Challan_UU.
		@return T_Challan_UU	  */
	public String getT_Challan_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_Challan_UU);
	}

	/** Set Assign To In Treasury.
		@param treasuryAssignTo_ID Assign To In Treasury	  */
	public void settreasuryAssignTo_ID (int treasuryAssignTo_ID)
	{
		if (treasuryAssignTo_ID < 1) 
			set_Value (COLUMNNAME_treasuryAssignTo_ID, null);
		else 
			set_Value (COLUMNNAME_treasuryAssignTo_ID, Integer.valueOf(treasuryAssignTo_ID));
	}

	/** Get Assign To In Treasury.
		@return Assign To In Treasury	  */
	public int gettreasuryAssignTo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_treasuryAssignTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/*
	public I_T_TDS getT_TDS() throws RuntimeException
    {
		return (I_T_TDS)MTable.get(getCtx(), I_T_TDS.Table_Name)
			.getPO(getT_TDS_ID(), get_TrxName());	
	}
	*/

	/** Set T_TDS.
		@param T_TDS_ID T_TDS	  */
	/*
	public void setT_TDS_ID (int T_TDS_ID)
	{
		if (T_TDS_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_TDS_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_TDS_ID, Integer.valueOf(T_TDS_ID));
	}
	*/

	/** Get T_TDS.
		@return T_TDS	  */
	public int getT_TDS_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_TDS_ID);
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
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/** Set VatCode.
		@param VatCode VatCode	  */
	public void setVatCode (String VatCode)
	{
		set_Value (COLUMNNAME_VatCode, VatCode);
	}

	/** Get VatCode.
		@return VatCode	  */
	public String getVatCode () 
	{
		return (String)get_Value(COLUMNNAME_VatCode);
	}

	@Override
	public void setT_TDS_ID(int T_TDS_ID) {
		// TODO Auto-generated method stub
		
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

	@Override
	public String getVDSDesc() {
		// TODO Auto-generated method stub
		
		return (String)get_Value(COLUMNNAME_VDSDesc);
	}

	@Override
	public void setVDSDesc(String VDSDesc) {
		// TODO Auto-generated method stub
		set_Value (COLUMNNAME_VDSDesc, VDSDesc);

	}
	
	
	
}