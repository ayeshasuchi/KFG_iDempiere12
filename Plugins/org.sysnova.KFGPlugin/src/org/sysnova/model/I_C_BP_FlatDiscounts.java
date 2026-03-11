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
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for C_BP_discounts
 *  @author Muntasim (written) 
 *  @date   31 dec 2009
 *  @version Release 3.4.0s
 */
public interface I_C_BP_FlatDiscounts 
{

    /** TableName=C_BP_discounts */
    public static final String Table_Name = "C_BP_Flatdiscounts";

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


    /** Column name C_BP_Flatdiscounts_ID */
    public static final String COLUMNNAME_C_BP_Flatdiscounts_ID = "C_BP_Flatdiscounts_ID";

	/** Set Discount Schema Break.
	  * Trade Discount Break
	  */
	public void setC_BP_FlatDiscounts_ID (int C_BP_FlatDiscounts_ID);
	
    /** Column name FlatDiscount */
    public static final String COLUMNNAME_FlatDiscount = "FlatDiscount";

	/** Set Flat Discount %.
	  * Flat discount percentage 
	  */
	public void setFlatDiscount (BigDecimal FlatDiscount);

	/** Get Flat Discount %.
	  * Flat discount percentage 
	  */
	public BigDecimal getFlatDiscount();
	
    ////Muntasim 281208
    /** Column name IsPercentBased */
    public static final String COLUMNNAME_IsPercentBased = "ispercentbased";

    /** Set Percent based.
     *  discount   based on  Percent
     */
     public void setIsPercentBased (boolean IsPercentBased);

    /** Get Percent based.
     * discount  based on Percent
     */
     public boolean isPercentBased();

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

     /** Column name M_Warehouse_ID */
     public static final String COLUMNNAME_M_Warehouse_ID = "M_Warehouse_ID";

 	/** Set Warehouse.
 	  * Storage Warehouse and Service Point
 	  */
 	public void setM_Warehouse_ID (int M_Warehouse_ID);

 	/** Get Warehouse.
 	  * Storage Warehouse and Service Point
 	  */
 	public int getM_Warehouse_ID();

}
