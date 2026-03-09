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

/** Generated Interface for T_LcProvision
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_LcProvision 
{

    /** TableName=T_LcProvision */
    public static final String Table_Name = "T_LcProvision";

    /** AD_Table_ID=1000198 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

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

    /** Column name ProvAmt */
    public static final String COLUMNNAME_ProvAmt = "ProvAmt";

	/** Set Provision Amount	  */
	public void setProvAmt (BigDecimal ProvAmt);

	/** Get Provision Amount	  */
	public BigDecimal getProvAmt();

    /** Column name T_Inv_ID */
    public static final String COLUMNNAME_T_Inv_ID = "T_Inv_ID";

	/** Set T_Lc	  */
	public void setT_Inv_ID (int T_Inv_ID);

	/** Get T_Lc	  */
	public int getT_Inv_ID();

    /** Column name T_LcProvision_ID */
    public static final String COLUMNNAME_T_LcProvision_ID = "T_LcProvision_ID";

	/** Set T_LcProvision	  */
	public void setT_LcProvision_ID (int T_LcProvision_ID);

	/** Get T_LcProvision	  */
	public int getT_LcProvision_ID();
	
	public static final String COLUMNNAME_M_ServiceProduct_ID = "M_ServiceProduct_ID";

	/** Set Product.
	  * Product, Service, Item
	  */
	public void setM_ServiceProduct_ID (int M_ServiceProduct_ID);

	/** Get Product.
	  * Product, Service, Item
	  */
	public int getM_ServiceProduct_ID();
	
	 public static final String COLUMNNAME_RuleType = "RuleType";

	/** Set Rule Type	  */
	public void setRuleType (String RuleType);

	/** Get Rule Type	  */
	public String getRuleType();
	 /** Column name elementamt */
    public static final String COLUMNNAME_elementamt = "elementamt";

	/** Set elementamt	  */
	public void setelementamt (BigDecimal elementamt);

	/** Get elementamt	  */
	public BigDecimal getelementamt();
	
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
