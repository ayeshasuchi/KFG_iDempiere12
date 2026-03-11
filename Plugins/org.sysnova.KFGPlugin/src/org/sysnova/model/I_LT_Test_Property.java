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

/** Generated Interface for LT_Test_Property
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_LT_Test_Property 
{

    /** TableName=LT_Test_Property */
    public static final String Table_Name = "LT_Test_Property";

    /** AD_Table_ID=1000067 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name LT_Test_Property_group */
    public static final String COLUMNNAME_LT_Test_Property_group = "LT_Test_Property_group";

	/** Set Group List.
	  * List document details
	  */
	public void setLT_Test_Property_group (String LT_Test_Property_group);

	/** Get Group List.
	  * List document details
	  */
	public String getLT_Test_Property_group();

    /** Column name LT_Test_Property_ID */
    public static final String COLUMNNAME_LT_Test_Property_ID = "LT_Test_Property_ID";

	/** Set LT_Test_Property	  */
	public void setLT_Test_Property_ID (int LT_Test_Property_ID);

	/** Get LT_Test_Property	  */
	public int getLT_Test_Property_ID();

    /** Column name LT_Test_Property_type */
    public static final String COLUMNNAME_LT_Test_Property_type = "LT_Test_Property_type";

	/** Set Test List .
	  * List document details
	  */
	public void setLT_Test_Property_type (String LT_Test_Property_type);

	/** Get Test List .
	  * List document details
	  */
	public String getLT_Test_Property_type();

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();
}
