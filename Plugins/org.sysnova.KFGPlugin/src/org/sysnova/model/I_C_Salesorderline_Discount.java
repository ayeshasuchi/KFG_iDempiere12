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

import org.compiere.model.I_C_BPartner;
import org.compiere.model.I_C_Order;
import org.compiere.model.I_M_DiscountSchema;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for C_BP_discounts
 *  @author Mishu (written) 
 *  @date   19 june 2008
 *  @version Release 3.4.0s
 */
public interface I_C_Salesorderline_Discount 
{

    /** TableName=C_BP_discounts */
    public static final String Table_Name = "C_SalesOrderLine_discount";

    /** AD_Table_ID= ???? */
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


    /** Column name C_Salesorderline_Discount_ID */
    public static final String COLUMNNAME_C_Salesorderline_Discount_ID = "C_Salesorderline_Discount_ID";

	public void setC_Salesorderline_Discount_ID (int C_Salesorderline_Discount_ID);

	public int getC_Salesorderline_Discount_ID();

    /** Column name M_DiscountSchema_ID */
    public static final String COLUMNNAME_M_DiscountSchema_ID = "M_DiscountSchema_ID";

	/** Set Discount Schema.
	  * Schema to calculate the trade discount percentage
	  */
	public void setM_DiscountSchema_ID (int M_DiscountSchema_ID);

	/** Get Discount Schema.
	  * Schema to calculate the trade discount percentage
	  */

	public int getM_DiscountSchema_ID();

	public I_M_DiscountSchema getM_DiscountSchema() throws Exception;

    /** Column name SeqNo */
    //public static final String COLUMNNAME_SeqNo = "SeqNo";

	/** Set Sequence.
	  * Method of ordering records;
 lowest number comes first
	  */
	//public void setSeqNo (int SeqNo);

	/** Get Sequence.
	  * Method of ordering records;
 		lowest number comes first
	  */
	//public int getSeqNo();
	
	public static final String COLUMNNAME_C_OrderLine_ID = "C_OrderLine_ID";
	
	/** Set Sales Order Line.
	  * Sales Order Line
	  */
	public void setC_OrderLine_ID (int C_OrderLine_ID);

	/** Get Sales Order Line.
	  * Sales Order Line
	  */
	public int getC_OrderLine_ID();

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
	
	
    /** Column name before_amt */
    public static final String COLUMNNAME_before_amt = "before_amt";

	/** Set before_amt.
	  * 
	  */
	public void setBefore_amt (String before_amt);

	/** Get before_amt.
	  * 
	  */
	public String getBefore_amt();
	
	
    /** Column name after_amt */
    public static final String COLUMNNAME_after_amt = "after_amt";

	/** Set after_amt.
	  * 
	  */
	public void setAfter_amt (String after_amt);

	/** Get after_amt.
	  * 
	  */
	public String getAfter_amt();
	
	
    /** Column name after_qty */
    public static final String COLUMNNAME_after_qty = "after_qty";

	/** Set after_qty.
	  * 
	  */
	public void setAfter_qty (String after_qty);

	/** Get after_qty
	  * 
	  */
	public String getAfter_qty();
	
    /** Column name ds_origination */
    public static final String COLUMNNAME_ds_origination= "ds_origination";

	/** Set ds_origination.
	  * 
	  */
	public void setDiscointOrigination(String ds_origination);

	/** Get ds_origination
	  * 
	  */
	public String getDiscointOrigination();
	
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

	
}
