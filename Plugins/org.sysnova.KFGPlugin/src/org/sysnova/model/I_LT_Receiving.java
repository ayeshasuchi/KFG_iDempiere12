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

import org.compiere.model.I_C_Order;
import org.compiere.model.I_M_Product;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for LT_Receiving
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_LT_Receiving 
{

    /** TableName=LT_Receiving */
    public static final String Table_Name = "LT_Receiving";

    /** AD_Table_ID=1000076 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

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

	public I_C_Order getC_Order() throws Exception;

    /** Column name fromOrg_ID */
    public static final String COLUMNNAME_fromOrg_ID = "fromOrg_ID";

	/** Set fromOrg_ID.
	  * fromOrg_ID
	  */
	public void setfromOrg_ID (int fromOrg_ID);

	/** Get fromOrg_ID.
	  * fromOrg_ID
	  */
	public int getfromOrg_ID();

    /** Column name LT_Receiving_ID */
    public static final String COLUMNNAME_LT_Receiving_ID = "LT_Receiving_ID";

	/** Set LT_Receiving	  */
	public void setLT_Receiving_ID (int LT_Receiving_ID);

	/** Get LT_Receiving	  */
	public int getLT_Receiving_ID();

    /** Column name LT_SampleRegistration_ID */
    public static final String COLUMNNAME_LT_SampleRegistration_ID = "LT_SampleRegistration_ID";

	/** Set LT_SampleRegistration	  */
	public void setLT_SampleRegistration_ID (int LT_SampleRegistration_ID);

	/** Get LT_SampleRegistration	  */
	public int getLT_SampleRegistration_ID();

	public I_LT_SampleRegistration getLT_SampleRegistration() throws Exception;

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

    /** Column name TransPort_ID */
    public static final String COLUMNNAME_TransPort_ID = "TransPort_ID";

	/** Set TransPort_ID.
	  * Truck no or burge name
	  */
	public void setTransPort_ID (String TransPort_ID);

	/** Get TransPort_ID.
	  * Truck no or burge name
	  */
	public String getTransPort_ID();
}
