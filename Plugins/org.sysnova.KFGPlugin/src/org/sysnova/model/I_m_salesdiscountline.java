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

/** Generated Interface for m_salesdiscountline
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_m_salesdiscountline 
{

    /** TableName=m_salesdiscountline */
    public static final String Table_Name = "m_salesdiscountline";

    /** AD_Table_ID=1000041 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 7 - System - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(7);

    /** Load Meta Data */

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

    /** Column name ds_origination */
    public static final String COLUMNNAME_ds_origination = "ds_origination";

	/** Set ds_origination.
	  * ds_origination[ BPG means bussiness partner group,BP means business partner]
	  */
	public void setds_origination (String ds_origination);

	/** Get ds_origination.
	  * ds_origination[ BPG means bussiness partner group,BP means business partner]
	  */
	public String getds_origination();

    /** Column name M_DiscountSchemaBreak_CreatedDate */
    public static final String COLUMNNAME_M_DiscountSchemaBreak_CreatedDate = "M_DiscountSchemaBreak_CreatedDate";

	/** Set M_DiscountSchemaBreak_CreatedDate	  */
	public void setM_DiscountSchemaBreak_CreatedDate (Timestamp M_DiscountSchemaBreak_CreatedDate);

	/** Get M_DiscountSchemaBreak_CreatedDate	  */
	public Timestamp getM_DiscountSchemaBreak_CreatedDate();

    /** Column name M_DiscountSchemaBreak_ID */
    public static final String COLUMNNAME_M_DiscountSchemaBreak_ID = "M_DiscountSchemaBreak_ID";

	/** Set Discount Schema Break.
	  * Trade Discount Break
	  */
	public void setM_DiscountSchemaBreak_ID (int M_DiscountSchemaBreak_ID);

	/** Get Discount Schema Break.
	  * Trade Discount Break
	  */
	public int getM_DiscountSchemaBreak_ID();

    /** Column name M_DiscountSchemaBreak_UpdatedDate */
    public static final String COLUMNNAME_M_DiscountSchemaBreak_UpdatedDate = "M_DiscountSchemaBreak_UpdatedDate";

	/** Set M_DiscountSchemaBreak_UpdatedDate	  */
	public void setM_DiscountSchemaBreak_UpdatedDate (Timestamp M_DiscountSchemaBreak_UpdatedDate);

	/** Get M_DiscountSchemaBreak_UpdatedDate	  */
	public Timestamp getM_DiscountSchemaBreak_UpdatedDate();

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

    /** Column name m_salesdiscountLine_ID */
    public static final String COLUMNNAME_m_salesdiscountLine_ID = "m_salesdiscountLine_ID";

	/** Set m_salesdiscountLine_ID	  */
	public void setm_salesdiscountLine_ID (int m_salesdiscountLine_ID);

	/** Get m_salesdiscountLine_ID	  */
	public int getm_salesdiscountLine_ID();
}
