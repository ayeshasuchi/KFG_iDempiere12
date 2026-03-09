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

/** Generated Interface for T_Inv
 *  @author iDempiere (generated) 
 *  @version Release 4.1
 */
public interface I_T_Inv 
{

    /** TableName=T_Inv */
    public static final String Table_Name = "T_Inv";

    /** AD_Table_ID=1000324 */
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

    /** Column name bldate */
    public static final String COLUMNNAME_bldate = "bldate";

	/** Set BL Date	  */
	public void setbldate (Timestamp bldate);

	/** Get BL Date	  */
	public Timestamp getbldate();

    /** Column name blno */
    public static final String COLUMNNAME_blno = "blno";

	/** Set BL No	  */
	public void setblno (String blno);

	/** Get BL No	  */
	public String getblno();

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

    /** Column name DateDoc */
    public static final String COLUMNNAME_DateDoc = "DateDoc";

	/** Set Document Date.
	  * Date of the Document
	  */
	public void setDateDoc (Timestamp DateDoc);

	/** Get Document Date.
	  * Date of the Document
	  */
	public Timestamp getDateDoc();

    /** Column name DateReceived */
    public static final String COLUMNNAME_DateReceived = "DateReceived";

	/** Set Date received.
	  * Date a product was received
	  */
	public void setDateReceived (Timestamp DateReceived);

	/** Get Date received.
	  * Date a product was received
	  */
	public Timestamp getDateReceived();

    /** Column name depot_name */
    public static final String COLUMNNAME_depot_name = "depot_name";

	/** Set Depot Name	  */
	public void setdepot_name (String depot_name);

	/** Get Depot Name	  */
	public String getdepot_name();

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

    /** Column name etadate */
    public static final String COLUMNNAME_etadate = "etadate";

	/** Set ETA Date	  */
	public void setetadate (Timestamp etadate);

	/** Get ETA Date	  */
	public Timestamp getetadate();

    /** Column name fdr_vsl1 */
    public static final String COLUMNNAME_fdr_vsl1 = "fdr_vsl1";

	/** Set Frd Vessel1	  */
	public void setfdr_vsl1 (String fdr_vsl1);

	/** Get Frd Vessel1	  */
	public String getfdr_vsl1();

    /** Column name fdr_vsl2 */
    public static final String COLUMNNAME_fdr_vsl2 = "fdr_vsl2";

	/** Set Frd Vessel2	  */
	public void setfdr_vsl2 (String fdr_vsl2);

	/** Get Frd Vessel2	  */
	public String getfdr_vsl2();

    /** Column name InvoicedAmt */
    public static final String COLUMNNAME_InvoicedAmt = "InvoicedAmt";

	/** Set Invoiced Amount.
	  * The amount invoiced
	  */
	public void setInvoicedAmt (BigDecimal InvoicedAmt);

	/** Get Invoiced Amount.
	  * The amount invoiced
	  */
	public BigDecimal getInvoicedAmt();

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

    /** Column name LineNo */
    public static final String COLUMNNAME_LineNo = "LineNo";

	/** Set Line.
	  * Line No
	  */
	public void setLineNo (int LineNo);

	/** Get Line.
	  * Line No
	  */
	public int getLineNo();

    /** Column name mot_vsl */
    public static final String COLUMNNAME_mot_vsl = "mot_vsl";

	/** Set Mother Vessel	  */
	public void setmot_vsl (String mot_vsl);

	/** Get Mother Vessel	  */
	public String getmot_vsl();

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

    /** Column name pod */
    public static final String COLUMNNAME_pod = "pod";

	/** Set Port of Departure	  */
	public void setpod (String pod);

	/** Get Port of Departure	  */
	public String getpod();

    /** Column name pol */
    public static final String COLUMNNAME_pol = "pol";

	/** Set Port of Loading	  */
	public void setpol (String pol);

	/** Get Port of Loading	  */
	public String getpol();

    /** Column name rotno */
    public static final String COLUMNNAME_rotno = "rotno";

	/** Set ROT No	  */
	public void setrotno (String rotno);

	/** Get ROT No	  */
	public String getrotno();

    /** Column name T_Inv_ID */
    public static final String COLUMNNAME_T_Inv_ID = "T_Inv_ID";

	/** Set T_Inv	  */
	public void setT_Inv_ID (int T_Inv_ID);

	/** Get T_Inv	  */
	public int getT_Inv_ID();

    /** Column name T_Inv_UU */
    public static final String COLUMNNAME_T_Inv_UU = "T_Inv_UU";

	/** Set T_Inv_UU	  */
	public void setT_Inv_UU (String T_Inv_UU);

	/** Get T_Inv_UU	  */
	public String getT_Inv_UU();

    /** Column name T_Lc_ID */
    public static final String COLUMNNAME_T_Lc_ID = "T_Lc_ID";

	/** Set T_Lc	  */
	public void setT_Lc_ID (int T_Lc_ID);

	/** Get T_Lc	  */
	public int getT_Lc_ID();

	public I_T_Lc getT_Lc() throws RuntimeException;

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
	
	/** Column name Processed */
    public static final String COLUMNNAME_Processed = "Processed";

	/** Set Processed.
	  * The document has been processed
	  */
	public void setProcessed (boolean Processed);

	/** Get Processed.
	  * The document has been processed
	  */
	public boolean isProcessed();

    /** Column name Processing */
    public static final String COLUMNNAME_Processing = "Processing";

	/** Set Process Now	  */
	public void setProcessing (boolean Processing);

	/** Get Process Now	  */
	public boolean isProcessing();
	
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
}
