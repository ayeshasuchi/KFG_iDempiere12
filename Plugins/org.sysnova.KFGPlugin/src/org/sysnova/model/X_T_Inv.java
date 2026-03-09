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

/** Generated Model for T_Inv
 *  @author iDempiere (generated) 
 *  @version Release 4.1 - $Id$ */
public class X_T_Inv extends PO implements I_T_Inv, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20190620L;

    /** Standard Constructor */
    public X_T_Inv (Properties ctx, int T_Inv_ID, String trxName)
    {
      super (ctx, T_Inv_ID, trxName);
      /** if (T_Inv_ID == 0)
        {
			setDateDoc (new Timestamp( System.currentTimeMillis() ));
// @#Date@
			setDocumentNo (null);
			setT_Inv_ID (0);
			setT_Lc_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Inv (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Inv[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set BL Date.
		@param bldate BL Date	  */
	public void setbldate (Timestamp bldate)
	{
		set_Value (COLUMNNAME_bldate, bldate);
	}

	/** Get BL Date.
		@return BL Date	  */
	public Timestamp getbldate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_bldate);
	}

	/** Set BL No.
		@param blno BL No	  */
	public void setblno (String blno)
	{
		set_Value (COLUMNNAME_blno, blno);
	}

	/** Get BL No.
		@return BL No	  */
	public String getblno () 
	{
		return (String)get_Value(COLUMNNAME_blno);
	}

	/** Set Document Date.
		@param DateDoc 
		Date of the Document
	  */
	public void setDateDoc (Timestamp DateDoc)
	{
		set_Value (COLUMNNAME_DateDoc, DateDoc);
	}

	/** Get Document Date.
		@return Date of the Document
	  */
	public Timestamp getDateDoc () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateDoc);
	}

	/** Set Date received.
		@param DateReceived 
		Date a product was received
	  */
	public void setDateReceived (Timestamp DateReceived)
	{
		set_Value (COLUMNNAME_DateReceived, DateReceived);
	}

	/** Get Date received.
		@return Date a product was received
	  */
	public Timestamp getDateReceived () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateReceived);
	}

	/** Set Depot Name.
		@param depot_name Depot Name	  */
	public void setdepot_name (String depot_name)
	{
		set_Value (COLUMNNAME_depot_name, depot_name);
	}

	/** Get Depot Name.
		@return Depot Name	  */
	public String getdepot_name () 
	{
		return (String)get_Value(COLUMNNAME_depot_name);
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

	/** Set ETA Date.
		@param etadate ETA Date	  */
	public void setetadate (Timestamp etadate)
	{
		set_Value (COLUMNNAME_etadate, etadate);
	}

	/** Get ETA Date.
		@return ETA Date	  */
	public Timestamp getetadate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_etadate);
	}

	/** Set Frd Vessel1.
		@param fdr_vsl1 Frd Vessel1	  */
	public void setfdr_vsl1 (String fdr_vsl1)
	{
		set_Value (COLUMNNAME_fdr_vsl1, fdr_vsl1);
	}

	/** Get Frd Vessel1.
		@return Frd Vessel1	  */
	public String getfdr_vsl1 () 
	{
		return (String)get_Value(COLUMNNAME_fdr_vsl1);
	}

	/** Set Frd Vessel2.
		@param fdr_vsl2 Frd Vessel2	  */
	public void setfdr_vsl2 (String fdr_vsl2)
	{
		set_Value (COLUMNNAME_fdr_vsl2, fdr_vsl2);
	}

	/** Get Frd Vessel2.
		@return Frd Vessel2	  */
	public String getfdr_vsl2 () 
	{
		return (String)get_Value(COLUMNNAME_fdr_vsl2);
	}

	/** Set Invoiced Amount.
		@param InvoicedAmt 
		The amount invoiced
	  */
	public void setInvoicedAmt (BigDecimal InvoicedAmt)
	{
		set_ValueNoCheck (COLUMNNAME_InvoicedAmt, InvoicedAmt);
	}

	/** Get Invoiced Amount.
		@return The amount invoiced
	  */
	public BigDecimal getInvoicedAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_InvoicedAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Line.
		@param LineNo 
		Line No
	  */
	public void setLineNo (int LineNo)
	{
		set_Value (COLUMNNAME_LineNo, Integer.valueOf(LineNo));
	}

	/** Get Line.
		@return Line No
	  */
	public int getLineNo () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LineNo);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Mother Vessel.
		@param mot_vsl Mother Vessel	  */
	public void setmot_vsl (String mot_vsl)
	{
		set_Value (COLUMNNAME_mot_vsl, mot_vsl);
	}

	/** Get Mother Vessel.
		@return Mother Vessel	  */
	public String getmot_vsl () 
	{
		return (String)get_Value(COLUMNNAME_mot_vsl);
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

	/** Set Port of Departure.
		@param pod Port of Departure	  */
	public void setpod (String pod)
	{
		set_Value (COLUMNNAME_pod, pod);
	}

	/** Get Port of Departure.
		@return Port of Departure	  */
	public String getpod () 
	{
		return (String)get_Value(COLUMNNAME_pod);
	}

	/** Set Port of Loading.
		@param pol Port of Loading	  */
	public void setpol (String pol)
	{
		set_Value (COLUMNNAME_pol, pol);
	}

	/** Get Port of Loading.
		@return Port of Loading	  */
	public String getpol () 
	{
		return (String)get_Value(COLUMNNAME_pol);
	}

	/** Set ROT No.
		@param rotno ROT No	  */
	public void setrotno (String rotno)
	{
		set_Value (COLUMNNAME_rotno, rotno);
	}

	/** Get ROT No.
		@return ROT No	  */
	public String getrotno () 
	{
		return (String)get_Value(COLUMNNAME_rotno);
	}

	/** Set T_Inv.
		@param T_Inv_ID T_Inv	  */
	public void setT_Inv_ID (int T_Inv_ID)
	{
		if (T_Inv_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Inv_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Inv_ID, Integer.valueOf(T_Inv_ID));
	}

	/** Get T_Inv.
		@return T_Inv	  */
	public int getT_Inv_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Inv_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Inv_UU.
		@param T_Inv_UU T_Inv_UU	  */
	public void setT_Inv_UU (String T_Inv_UU)
	{
		set_ValueNoCheck (COLUMNNAME_T_Inv_UU, T_Inv_UU);
	}

	/** Get T_Inv_UU.
		@return T_Inv_UU	  */
	public String getT_Inv_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_Inv_UU);
	}

	public I_T_Lc getT_Lc() throws RuntimeException
    {
		return (I_T_Lc)MTable.get(getCtx(), I_T_Lc.Table_Name)
			.getPO(getT_Lc_ID(), get_TrxName());	}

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
}