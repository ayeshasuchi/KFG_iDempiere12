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

import org.compiere.model.I_C_BPartner;
import org.compiere.model.I_C_Order;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for M_BIDLine
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_M_BIDLine 
{

    /** TableName=M_BIDLine */
    public static final String Table_Name = "M_BIDLine";

    /** AD_Table_ID=1000061 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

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

	public I_C_Order getC_Order() throws Exception;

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

    /** Column name inbox_id */
    public static final String COLUMNNAME_inbox_id = "inbox_id";

	/** Set inbox_id.
	  * inbox_id
	  */
	public void setinbox_id (int inbox_id);

	/** Get inbox_id.
	  * inbox_id
	  */
	public int getinbox_id();

    /** Column name M_BID_ID */
    public static final String COLUMNNAME_M_BID_ID = "M_BID_ID";

	/** Set M_BID_ID	  */
	public void setM_BID_ID (int M_BID_ID);

	/** Get M_BID_ID	  */
	public int getM_BID_ID();

    /** Column name M_BIDLine_ID */
    public static final String COLUMNNAME_M_BIDLine_ID = "M_BIDLine_ID";

	/** Set M_BIDLine_ID	  */
	public void setM_BIDLine_ID (int M_BIDLine_ID);

	/** Get M_BIDLine_ID	  */
	public int getM_BIDLine_ID();

    /** Column name outbox_id */
    public static final String COLUMNNAME_outbox_id = "outbox_id";
    
    

	/** Set outbox_id.
	  * outbox_id
	  */
	public void setoutbox_id (int outbox_id);

	/** Get outbox_id.
	  * outbox_id
	  */
	public int getoutbox_id();
	
	/** Column name sent_outbox_id */
    public static final String COLUMNNAME_sent_outbox_id = "sent_outbox_id";
    
    
	/** Set sent_outbox_id.
	  * outbox_id
	  */
	public void setsent_outbox_id (int outbox_id);

	/** Get sent_outbox_id.
	  * outbox_id
	  */
	public int getsent_outbox_id();
    
    
	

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

    /** Column name QtyToOrder */
    public static final String COLUMNNAME_QtyToOrder = "QtyToOrder";

	/** Set Quantity to Order	  */
	public void setQtyToOrder (BigDecimal QtyToOrder);

	/** Get Quantity to Order	  */
	public BigDecimal getQtyToOrder();
	
	
    /** Column name AdditionalQty */
    public static final String COLUMNNAME_AdditionalQty = "AdditionalQty";

	/** Set Quantity to Order	  */
	public void setAdditionalQty (BigDecimal AdditionalQty);

	/** Get Quantity to Order	  */
	public BigDecimal getAdditionalQty();
	
	

    /** Column name Rate */
    public static final String COLUMNNAME_Rate = "Rate";

	/** Set Rate.
	  * Rate or Tax or Exchange
	  */
	public void setRate (BigDecimal Rate);

	/** Get Rate.
	  * Rate or Tax or Exchange
	  */
	public BigDecimal getRate();
	
	
	/** Column name Rate */
    public static final String COLUMNNAME_NegotiatePrice = "NegotiatePrice";

	/** Set Rate.
	  * Rate or Tax or Exchange
	  */
	public void setNegotiatePrice (BigDecimal NegotiatePrice);

	/** Get Rate.
	  * Rate or Tax or Exchange
	  */
	public BigDecimal getNegotiatePrice();
	

    /** Column name ReceiveDate */
    public static final String COLUMNNAME_ReceiveDate = "ReceiveDate";

	/** Set ReceiveDate.
	  * ReceiveDate
	  */
	public void setReceiveDate (Timestamp ReceiveDate);

	/** Get ReceiveDate.
	  * ReceiveDate
	  */
	public Timestamp getReceiveDate();

    /** Column name SendDate */
    public static final String COLUMNNAME_SendDate = "SendDate";

	/** Set SendDate.
	  * SendDate
	  */
	public void setSendDate (Timestamp SendDate);

	/** Get SendDate.
	  * SendDate
	  */
	public Timestamp getSendDate();
	
	//=============Added by Shusmita on 2024-05-26 
	
	 /** Column name appReply_ID */
    public static final String COLUMNNAME_appReply_ID = "appReply_ID";

	/** Set appReply_ID.
	  * appReply_ID
	  */
	public void setappReply_ID (int appReply_ID);

	/** Get appReply_ID.
	  * appReply_ID
	  */
	public int getappReply_ID();
	
    public static final String COLUMNNAME_OTP = "OTP";
    public void setOTP (String OTP);
    public String getOTP();

    /** Column name UOMSymbol */
    public static final String COLUMNNAME_UOMSymbol = "UOMSymbol";

    /** Set Symbol.
      * Symbol for a Unit of Measure
      */
    public void setUOMSymbol (String UOMSymbol);

    /** Get Symbol.
      * Symbol for a Unit of Measure
      */
    public String getUOMSymbol();
}
