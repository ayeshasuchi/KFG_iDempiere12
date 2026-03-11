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

/** Generated Interface for KFG_org_parameters
 *  @author Muntasim (written) 
 *  @date   10 July 2009
 *  @version Release 3.4.0s
 */
public interface I_C_KFG_org_parameters 
{

    /** TableName=C_BP_discounts */
    public static final String Table_Name = "C_KFG_org_parameters";

    /** AD_Table_ID= ???? */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */
    
    /** Column name org_markup */
    public static final String COLUMNNAME_org_markup = "org_markup";

	/** Set org_markup	  */
	public void setOrg_markup (BigDecimal org_markup);

	/** Get org_markup	  */
	public BigDecimal getOrg_markup();
	
    
	/** Column name C_KFG_org_parameters_ID */
    public static final String COLUMNNAME_C_KFG_org_parameters_ID = "C_KFG_org_parameters_ID";

	/** Set C_KFG_org_parameters_ID.
	  * 
	  */
	public void setC_KFG_org_parameters_ID (int C_KFG_org_parameters_ID);
	
	/** Get Order.
	  * Order
	  */
	public int getC_KFG_org_parameters_ID();


}
