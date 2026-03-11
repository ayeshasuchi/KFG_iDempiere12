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

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for m_salesdiscount
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_m_salesdiscount 
{

    /** TableName=m_salesdiscount */
    public static final String Table_Name = "m_salesdiscount";

    /** AD_Table_ID=1000039 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 7 - System - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(7);

    /** Load Meta Data */

    /** Column name after_amt */
    public static final String COLUMNNAME_after_amt = "after_amt";

	/** Set after_amt	  */
	public void setafter_amt (BigDecimal after_amt);

	/** Get after_amt	  */
	public BigDecimal getafter_amt();

    /** Column name before_amt */
    public static final String COLUMNNAME_before_amt = "before_amt";

	/** Set before_amt	  */
	public void setbefore_amt (BigDecimal before_amt);

	/** Get before_amt	  */
	public BigDecimal getbefore_amt();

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

    /** Column name DiscountAmt */
    public static final String COLUMNNAME_DiscountAmt = "DiscountAmt";

	/** Set Discount Amount.
	  * Calculated amount of discount
	  */
	public void setDiscountAmt (BigDecimal DiscountAmt);

	/** Get Discount Amount.
	  * Calculated amount of discount
	  */
	public BigDecimal getDiscountAmt();

    /** Column name discountQty */
    public static final String COLUMNNAME_discountQty = "discountQty";

	/** Set discountQty.
	  * discountQty
	  */
	public void setdiscountQty (BigDecimal discountQty);

	/** Get discountQty.
	  * discountQty
	  */
	public BigDecimal getdiscountQty();

    /** Column name M_Product_ID */
    public static final String COLUMNNAME_M_Product_ID = "M_Product_ID";

	/** Set Product.
	  * Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID);

	/** Get Product.
	  * Product, Service, Item
	  */
	public int getM_Product_ID();

    /** Column name m_salesdiscount_ID */
    public static final String COLUMNNAME_m_salesdiscount_ID = "m_salesdiscount_ID";

	/** Set m_salesdiscount_ID.
	  * m_salesdiscount_ID
	  */
	public void setm_salesdiscount_ID (int m_salesdiscount_ID);

	/** Get m_salesdiscount_ID.
	  * m_salesdiscount_ID
	  */
	public int getm_salesdiscount_ID();

    /** Column name totalSalesQty */
    public static final String COLUMNNAME_totalSalesQty = "totalSalesQty";

	/** Set totalSalesQty.
	  * totalSalesQty
	  */
	public void settotalSalesQty (BigDecimal totalSalesQty);

	/** Get totalSalesQty.
	  * totalSalesQty
	  */
	public BigDecimal gettotalSalesQty();
}
