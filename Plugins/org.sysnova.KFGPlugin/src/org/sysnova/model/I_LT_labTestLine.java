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

/** Generated Interface for LT_labTestLine
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_LT_labTestLine 
{

    /** TableName=LT_labTestLine */
    public static final String Table_Name = "LT_labTestLine";

    /** AD_Table_ID=1000072 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name LT_labTest_ID */
    public static final String COLUMNNAME_LT_labTest_ID = "LT_labTest_ID";

	/** Set LT_labTest	  */
	public void setLT_labTest_ID (int LT_labTest_ID);

	/** Get LT_labTest	  */
	public int getLT_labTest_ID();

	public I_LT_labTest getLT_labTest() throws Exception;

    /** Column name LT_labTestLine_ID */
    public static final String COLUMNNAME_LT_labTestLine_ID = "LT_labTestLine_ID";

	/** Set LT_labTestLine	  */
	public void setLT_labTestLine_ID (int LT_labTestLine_ID);

	/** Get LT_labTestLine	  */
	public int getLT_labTestLine_ID();

    /** Column name LT_Test_Property_ID */
    public static final String COLUMNNAME_LT_Test_Property_ID = "LT_Test_Property_ID";

	/** Set LT_Test_Property	  */
	public void setLT_Test_Property_ID (int LT_Test_Property_ID);

	/** Get LT_Test_Property	  */
	public int getLT_Test_Property_ID();

	public I_LT_Test_Property getLT_Test_Property() throws Exception;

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
}
