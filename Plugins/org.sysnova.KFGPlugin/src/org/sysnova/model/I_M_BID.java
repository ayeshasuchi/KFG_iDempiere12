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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for M_BID
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_M_BID 
{

    /** TableName=M_BID */
    public static final String Table_Name = "M_BID";

    /** AD_Table_ID=1000062 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name DecisionDate */
    public static final String COLUMNNAME_DecisionDate = "DecisionDate";

	/** Set Decision date	  */
	public void setDecisionDate (Timestamp DecisionDate);

	/** Get Decision date	  */
	public Timestamp getDecisionDate();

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
	
	/** added by priyanka,Column name MZ BID */
    public static final String COLUMNNAME_MZBid_ID = "MZBID_ID";

	/** Set MZ BID.
	  * Optional short description of the record
	  */
	public void setMZBid_ID (String Description);

	/** Get MZ BID.
	  * Optional short description of the record
	  */
	public String getMZBid_ID();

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

    /** Column name M_BID_ID */
    public static final String COLUMNNAME_M_BID_ID = "M_BID_ID";

	/** Set M_BID	  */
	public void setM_BID_ID (int M_BID_ID);

	/** Get M_BID	  */
	public int getM_BID_ID();

    /** Column name M_Product_Type */
    public static final String COLUMNNAME_M_Product_Type = "M_Product_Type";

	/** Set M_Product_Type	  */
	public void setM_Product_Type (String M_Product_Type);

	/** Get M_Product_Type	  */
	public String getM_Product_Type();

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

    /** Column name Priceoffer */
    public static final String COLUMNNAME_Priceoffer = "Priceoffer";

	/** Set Priceoffer.
	  * Priceoffer
	  */
	public void setPriceoffer (BigDecimal Priceoffer);

	/** Get Priceoffer.
	  * Priceoffer
	  */
	public BigDecimal getPriceoffer();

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

    /** Column name Qty */
    public static final String COLUMNNAME_Qty = "Qty";

	/** Set Quantity.
	  * Quantity
	  */
	public void setQty (BigDecimal Qty);

	/** Get Quantity.
	  * Quantity
	  */
	public BigDecimal getQty();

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
	
	 /** Column name salableQty */
    public static final String COLUMNNAME_salableQty = "salableQty";

	/** Set salableQty.
	  * salableQty
	  */
	public void setsalableQty (BigDecimal salableQty);

	/** Get salableQty.
	  * Quantity
	  */
	public BigDecimal getsalableQty();
	
	 /** Column name approvedRate */
    public static final String COLUMNNAME_approvedRate = "approvedRate";

	/** Set approvedRate.
	  * approvedRate
	  */
	public void setapprovedRate (BigDecimal approvedRate);

	/** Get approvedRate.
	  * approvedRate
	  */
	public BigDecimal getapprovedRate();
	
	//============by ayesha
    /** Column name BID_Partner_Location */
    public static final String COLUMNNAME_BID_Partner_Location = "BID_Partner_Location";

	/** Set Location	  */
	public void setBID_Partner_Location (String BID_Partner_Location);

	/** Get Location	  */
	public String getBID_Partner_Location();


    /** Column name ExtendedBy_ID */
    public static final String COLUMNNAME_ExtendedBy_ID = "ExtendedBy_ID";

	/** Set Extended By	  */
	public void setExtendedBy_ID (int ExtendedBy_ID);

	/** Get Extended By	  */
	public int getExtendedBy_ID();

    /** Column name Extendedby_Date */
    public static final String COLUMNNAME_Extendedby_Date = "Extendedby_Date";

	/** Set Extended Date	  */
	public void setExtendedby_Date (Timestamp Extendedby_Date);

	/** Get Extended Date	  */
	public Timestamp getExtendedby_Date();

    /** Column name ExtendedTime */
    public static final String COLUMNNAME_ExtendedTime = "ExtendedTime";

	/** Set Extended Time	  */
	public void setExtendedTime (Timestamp ExtendedTime);

	/** Get Extended Time	  */
	public Timestamp getExtendedTime();

	//end
	
	/*
	 * by ayesha@19May2024@ for saving sms 
	 */
	public static final String COLUMNNAME_BIDSMS = "BIDSMS";
    public void setBIDSMS (String BIDSMS);
    public String getBIDSMS();
	
	//end
    
    //====Added by Shusmita on 2024-07-08
    /** Column name delivery_org_ID */
    public static final String COLUMNNAME_delivery_org_ID = "delivery_org_ID";

	/** Set delivery_org_ID	  */
	public void setdelivery_org_ID (int delivery_org_ID);

	/** Get delivery_org_ID	  */
	public int getdelivery_org_ID();
	
    /** Column name farm_org_ID */
    public static final String COLUMNNAME_farm_org_ID = "farm_org_ID";

	/** Set farm_org_ID	  */
	public void setfarm_org_ID (int farm_org_ID);

	/** Get farm_org_ID	  */
	public int getfarm_org_ID();
	
	  /** Column name IsConfirmed */
    public static final String COLUMNNAME_IsConfirmed = "IsConfirmed";

	/** Set IsConfirmed.
	  * The document has been IsConfirmed
	  */
	public void setIsConfirmed (boolean IsConfirmed);

	/** Get IsConfirmed.
	  * The document has been IsConfirmed
	  */
	public boolean IsConfirmed();
    //===End by Shusmita
	public static final String COLUMNNAME_Req_DocumentNo = "Req_DocumentNo";

	/** Set Document No.
	  * Document sequence number of the document
	  */
	public void setReq_DocumentNo (String Req_DocumentNo);

	/** Get Document No.
	  * Document sequence number of the document
	  */
	public String getReq_DocumentNo();
}
