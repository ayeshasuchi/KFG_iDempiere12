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
package org.compiere.model;

import java.math.BigDecimal;

import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_BOLsettlement
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_BOLsettlement 
{

    /** TableName=T_BOLsettlement */
    public static final String Table_Name = "T_BOLsettlement";

    /** AD_Table_ID=1000201 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name C_InvoiceLine_ID */
    public static final String COLUMNNAME_C_InvoiceLine_ID = "C_InvoiceLine_ID";

	/** Set Invoice Line.
	  * Invoice Detail Line
	  */
	public void setC_InvoiceLine_ID (int C_InvoiceLine_ID);

	/** Get Invoice Line.
	  * Invoice Detail Line
	  */
	public int getC_InvoiceLine_ID();

	public I_C_InvoiceLine getC_InvoiceLine() throws Exception;

    /** Column name C_OrderLine_ID */
    public static final String COLUMNNAME_C_OrderLine_ID = "C_OrderLine_ID";

	/** Set Sales Order Line.
	  * Sales Order Line
	  */
	public void setC_OrderLine_ID (int C_OrderLine_ID);

	/** Get Sales Order Line.
	  * Sales Order Line
	  */
	public int getC_OrderLine_ID();

	public I_C_OrderLine getC_OrderLine() throws Exception;

    /** Column name elementamt */
    public static final String COLUMNNAME_elementamt = "elementamt";

	/** Set elementamt	  */
	public void setelementamt (BigDecimal elementamt);

	/** Get elementamt	  */
	public BigDecimal getelementamt();

    /** Column name invamt */
    public static final String COLUMNNAME_invamt = "invamt";

	/** Set invamt	  */
	public void setinvamt (BigDecimal invamt);

	/** Get invamt	  */
	public BigDecimal getinvamt();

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

    /** Column name RuleType */
    public static final String COLUMNNAME_RuleType = "RuleType";

	/** Set Rule Type	  */
	public void setRuleType (String RuleType);

	/** Get Rule Type	  */
	public String getRuleType();

    /** Column name t_bolsettlement_ID */
    public static final String COLUMNNAME_t_bolsettlement_ID = "t_bolsettlement_ID";

	/** Set t_bolsettlement	  */
	public void sett_bolsettlement_ID (int t_bolsettlement_ID);

	/** Get t_bolsettlement	  */
	public int gett_bolsettlement_ID();

    /** Column name t_inv_id */
    public static final String COLUMNNAME_T_Inv_ID = "T_Inv_ID";

	/** Set Sales Order Line.
	  * Sales Order Line
	  */
	public void setT_Inv_ID (int T_Inv_ID);

	/** Get Sales Order Line.
	  * Sales Order Line
	  */
	public int getT_Inv_ID();

	public I_T_Inv getT_Inv() throws Exception;
	
	public static final String COLUMNNAME_IsCalculated = "IsCalculated";

	/** Set Approved.
	  * Indicates if this document requires approval
	  */
	public void setIsCalculated (boolean IsCalculated);

	/** Get Approved.
	  * Indicates if this document requires approval
	  */
	public boolean IsCalculated();
	
}
