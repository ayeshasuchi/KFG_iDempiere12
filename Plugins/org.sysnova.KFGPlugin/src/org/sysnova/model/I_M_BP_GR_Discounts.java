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
import org.compiere.model.I_M_DiscountSchema;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for C_BP_GR_discounts
 *  @author Mishu (written) 
 *  @date   5 july 2008
 *  @version Release 3.4.0s
 */
public interface I_M_BP_GR_Discounts 
{

    /** TableName=C_BP_discounts */
    public static final String Table_Name = "M_BP_GR_discounts";
    
    /** AD_Table_ID= 1000013 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */
    
    
    /** Column name c_bp_group_id */
    public static final String COLUMNNAME_C_BP_GROUP_ID = "C_BP_GROUP_ID";

	/** Set Business Partner Group.
	  * Identifies a Business Partner Group
	  */
	public void setC_BP_GROUP_ID (int C_BP_GROUP_ID);

	/** Get Business Partner Group.
	  * Identifies a Business Partner Group
	  */
	public int getC_BP_GROUP_ID();

	public I_C_BPartner getC_BP_GROUP() throws Exception;


    /** Column name M_BP_GR_discounts_ID */
    public static final String COLUMNNAME_M_BP_GR_Discounts_ID = "M_BP_GR_discounts_ID";

	/** Set Discount Schema Break.
	  * Trade Discount Break
	  */
	public void setM_BP_GR_Discounts_ID (int M_BP_GR_Discounts_ID);

	/** Get Discount Schema Break.
	  * Trade Discount Break
	  */
	public int getM_BP_GR_Discounts_ID();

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
}
