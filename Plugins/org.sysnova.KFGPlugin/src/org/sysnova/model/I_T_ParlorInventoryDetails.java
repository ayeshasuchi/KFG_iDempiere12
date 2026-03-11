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

import org.compiere.model.I_M_Product;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_ParlorInventoryDetails
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_ParlorInventoryDetails 
{

    /** TableName=T_ParlorInventoryDetails */
    public static final String Table_Name = "T_ParlorInventoryDetails";

    /** AD_Table_ID=1000247 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AvailableQty */
    public static final String COLUMNNAME_AvailableQty = "AvailableQty";

	/** Set AvailableQty	  */
	public void setAvailableQty (BigDecimal AvailableQty);

	/** Get AvailableQty	  */
	public BigDecimal getAvailableQty();

    /** Column name DifferenceQty */
    public static final String COLUMNNAME_DifferenceQty = "DifferenceQty";

	/** Set Difference.
	  * Difference Quantity
	  */
	public void setDifferenceQty (BigDecimal DifferenceQty);

	/** Get Difference.
	  * Difference Quantity
	  */
	public BigDecimal getDifferenceQty();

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

	public I_M_Product getM_Product() throws Exception;

    /** Column name ToDateQty */
    public static final String COLUMNNAME_ToDateQty = "ToDateQty";

	/** Set ToDateQty	  */
	public void setToDateQty (BigDecimal ToDateQty);

	/** Get ToDateQty	  */
	public BigDecimal getToDateQty();

    /** Column name T_ParlorInventoryDetails_ID */
    public static final String COLUMNNAME_T_ParlorInventoryDetails_ID = "T_ParlorInventoryDetails_ID";

	/** Set T_ParlorInventoryDetails	  */
	public void setT_ParlorInventoryDetails_ID (int T_ParlorInventoryDetails_ID);

	/** Get T_ParlorInventoryDetails	  */
	public int getT_ParlorInventoryDetails_ID();

    /** Column name T_ParlorInventory_ID */
    public static final String COLUMNNAME_T_ParlorInventory_ID = "T_ParlorInventory_ID";

	/** Set T_ParlorInventory	  */
	public void setT_ParlorInventory_ID (int T_ParlorInventory_ID);

	/** Get T_ParlorInventory	  */
	public int getT_ParlorInventory_ID();

	public I_T_ParlorInventory getT_ParlorInventory() throws Exception;
}
