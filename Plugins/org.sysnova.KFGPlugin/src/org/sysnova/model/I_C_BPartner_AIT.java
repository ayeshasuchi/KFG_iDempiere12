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
import org.compiere.model.I_C_TaxCategory;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for C_BPartner_AIT
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_C_BPartner_AIT 
{

    /** TableName=C_BPartner_AIT */
    public static final String Table_Name = "C_BPartner_AIT";

    /** AD_Table_ID=1000120 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name C_BPartner_AIT_ID */
    public static final String COLUMNNAME_C_BPartner_AIT_ID = "C_BPartner_AIT_ID";

	/** Set AIT	  */
	public void setC_BPartner_AIT_ID (int C_BPartner_AIT_ID);

	/** Get AIT	  */
	public int getC_BPartner_AIT_ID();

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

    /** Column name C_TaxCategory_ID */
    public static final String COLUMNNAME_C_TaxCategory_ID = "C_TaxCategory_ID";

	/** Set Tax Category.
	  * Tax Category
	  */
	public void setC_TaxCategory_ID (int C_TaxCategory_ID);

	/** Get Tax Category.
	  * Tax Category
	  */
	public int getC_TaxCategory_ID();

	public I_C_TaxCategory getC_TaxCategory() throws Exception;

    /** Column name CumulatedVatAmt */
    public static final String COLUMNNAME_CumulatedVatAmt = "CumulatedVatAmt";

	/** Set Accumulated Vat Amt.
	  * Total Amount
	  */
	public void setCumulatedVatAmt (BigDecimal CumulatedVatAmt);

	/** Get Accumulated Vat Amt.
	  * Total Amount
	  */
	public BigDecimal getCumulatedVatAmt();

    /** Column name Deduction */
    public static final String COLUMNNAME_Deduction = "Deduction";

	/** Set Deduction	  */
	public void setDeduction (BigDecimal Deduction);

	/** Get Deduction	  */
	public BigDecimal getDeduction();

    /** Column name Financial_Year */
    public static final String COLUMNNAME_Financial_Year = "Financial_Year";

	/** Set Financial_Year	  */
	public void setFinancial_Year (String Financial_Year);

	/** Get Financial_Year	  */
	public String getFinancial_Year();

    /** Column name Org_TaxID */
    public static final String COLUMNNAME_Org_TaxID = "Org_TaxID";

	/** Set Org_TaxID	  */
	public void setOrg_TaxID (String Org_TaxID);

	/** Get Org_TaxID	  */
	public String getOrg_TaxID();

    /** Column name Purchase_Amt */
    public static final String COLUMNNAME_Purchase_Amt = "Purchase_Amt";

	/** Set Purchase_Amt	  */
	public void setPurchase_Amt (BigDecimal Purchase_Amt);

	/** Get Purchase_Amt	  */
	public BigDecimal getPurchase_Amt();
	
	/** Column name Tax_ID */
    public static final String COLUMNNAME_T_TDS_ID = "T_TDS_ID";
	public void setT_TDS_ID (int T_TDS_ID);
	public int getT_TDS_ID();
}
