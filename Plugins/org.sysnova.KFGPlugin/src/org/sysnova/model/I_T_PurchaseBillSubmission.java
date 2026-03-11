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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_PurchaseBillSubmission
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_PurchaseBillSubmission 
{

    /** TableName=T_PurchaseBillSubmission */
    public static final String Table_Name = "T_PurchaseBillSubmission";

    /** AD_Table_ID=1000307 */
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
	
	
    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_C_DocType_ID = "C_DocType_ID";

	/** Set Organization.
	  * Organizational entity within client
	  */
	public void setC_DocType_ID (int C_DocType_ID);

	/** Get Organization.
	  * Organizational entity within client
	  */
	public int getC_DocType_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";

	/** Set Organization.
	  * Organizational entity within client
	  */
	public void setC_BPartner_ID (int C_BPartner_ID);

	/** Get Organization.
	  * Organizational entity within client
	  */
	public int getC_BPartner_ID();
	
	
    /** Column name billamount */
    public static final String COLUMNNAME_billamount = "billamount";

	/** Set billamount	  */
	public void setbillamount (BigDecimal billamount);

	/** Get billamount	  */
	public BigDecimal getbillamount();

    /** Column name billno */
    public static final String COLUMNNAME_billno = "billno";

	/** Set billno	  */
	public void setbillno (String billno);

	/** Get billno	  */
	public String getbillno();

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

    /** Column name IsApproved */
    public static final String COLUMNNAME_IsApproved = "IsApproved";

	/** Set Approved.
	  * Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved);

	/** Get Approved.
	  * Indicates if this document requires approval
	  */
	public boolean isApproved();

    /** Column name issuedate */
    public static final String COLUMNNAME_issuedate = "issuedate";

	/** Set issuedate	  */
	public void setissuedate (Timestamp issuedate);

	/** Get issuedate	  */
	public Timestamp getissuedate();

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

    /** Column name Submitted_By_ID */
    public static final String COLUMNNAME_Submitted_By_ID = "Submitted_By_ID";

	/** Set Submitted By	  */
	public void setSubmitted_By_ID (int Submitted_By_ID);

	/** Get Submitted By	  */
	public int getSubmitted_By_ID();

    /** Column name T_PurchaseBillSubmission_ID */
    public static final String COLUMNNAME_T_PurchaseBillSubmission_ID = "T_PurchaseBillSubmission_ID";

	/** Set T_PurchaseBillSubmission	  */
	public void setT_PurchaseBillSubmission_ID (int T_PurchaseBillSubmission_ID);

	/** Get T_PurchaseBillSubmission	  */
	public int getT_PurchaseBillSubmission_ID();

    /** Column name T_PurchaseBillSubmission_UU */
    public static final String COLUMNNAME_T_PurchaseBillSubmission_UU = "T_PurchaseBillSubmission_UU";

	/** Set T_PurchaseBillSubmission_UU	  */
	public void setT_PurchaseBillSubmission_UU (String T_PurchaseBillSubmission_UU);

	/** Get T_PurchaseBillSubmission_UU	  */
	public String getT_PurchaseBillSubmission_UU();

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

    /** Column name vatchallan */
    public static final String COLUMNNAME_vatchallan = "vatchallan";

	/** Set vatchallan	  */
	public void setvatchallan (String vatchallan);

	/** Get vatchallan	  */
	public String getvatchallan();
}
