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

/** Generated Interface for LT_AnalysisLine
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_LT_AnalysisLine 
{

    /** TableName=LT_AnalysisLine */
    public static final String Table_Name = "LT_AnalysisLine";

    /** AD_Table_ID=1000080 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name LT_Analysis_ID */
    public static final String COLUMNNAME_LT_Analysis_ID = "LT_Analysis_ID";

	/** Set LT_Analysis	  */
	public void setLT_Analysis_ID (int LT_Analysis_ID);

	/** Get LT_Analysis	  */
	public int getLT_Analysis_ID();

    /** Column name LT_AnalysisLine_ID */
    public static final String COLUMNNAME_LT_AnalysisLine_ID = "LT_AnalysisLine_ID";

	/** Set LT_AnalysisLine	  */
	public void setLT_AnalysisLine_ID (int LT_AnalysisLine_ID);

	/** Get LT_AnalysisLine	  */
	public int getLT_AnalysisLine_ID();

    /** Column name LT_labTest_ID */
    public static final String COLUMNNAME_LT_labTest_ID = "LT_labTest_ID";

	/** Set LT_labTest	  */
	public void setLT_labTest_ID (int LT_labTest_ID);

	/** Get LT_labTest	  */
	public int getLT_labTest_ID();

    /** Column name LT_Tester_ID */
    public static final String COLUMNNAME_LT_Tester_ID = "LT_Tester_ID";

	/** Set LT_Tester	  */
	public void setLT_Tester_ID (int LT_Tester_ID);

	/** Get LT_Tester	  */
	public int getLT_Tester_ID();

	public I_LT_Tester getLT_Tester() throws Exception;

    /** Column name LT_Test_Property_ID */
    public static final String COLUMNNAME_LT_Test_Property_ID = "LT_Test_Property_ID";

	/** Set LT_Test_Property	  */
	public void setLT_Test_Property_ID (int LT_Test_Property_ID);

	/** Get LT_Test_Property	  */
	public int getLT_Test_Property_ID();

	public I_LT_Test_Property getLT_Test_Property() throws Exception;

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

    /** Column name TestResult */
    public static final String COLUMNNAME_TestResult = "TestResult";

	/** Set TestResult.
	  * TestResult
	  */
	public void setTestResult (String TestResult);

	/** Get TestResult.
	  * TestResult
	  */
	public String getTestResult();
	
	
    /** Column name QtyEntered */
    public static final String COLUMNNAME_OnSpotStandard = "OnSpotStandard";

	/** Set Quantity.
	  * The Quantity Entered is based on the selected UoM
	  */
	public void setOnSpotStandard (BigDecimal OnSpotStandard);

	/** Get Quantity.
	  * The Quantity Entered is based on the selected UoM
	  */
	public BigDecimal getOnSpotStandard();
}
