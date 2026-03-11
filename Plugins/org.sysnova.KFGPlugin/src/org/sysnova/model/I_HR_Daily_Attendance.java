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
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for HR_Daily_Attendance
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_HR_Daily_Attendance 
{

    /** TableName=HR_Daily_Attendance */
    public static final String Table_Name = "HR_Daily_Attendance";

    /** AD_Table_ID=1000036 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name DateTime */
    public static final String COLUMNNAME_DateTime = "DateTime";

	/** Set Date.
	  * Date when business is not conducted
	  */
	public void setDateTime (Timestamp DateTime);

	/** Get Date.
	  * Date when business is not conducted
	  */
	public Timestamp getDateTime();

    /** Column name HR_Badge */
    public static final String COLUMNNAME_HR_Badge = "HR_Badge";

	/** Set HR_Badge.
	  * HR_Badge
	  */
	public void setHR_Badge (String HR_Badge);

	/** Get HR_Badge.
	  * HR_Badge
	  */
	public String getHR_Badge();

    /** Column name HR_Daily_Attendance_ID */
    public static final String COLUMNNAME_HR_Daily_Attendance_ID = "HR_Daily_Attendance_ID";

	/** Set HR_Daily_Attendance	  */
	public void setHR_Daily_Attendance_ID (int HR_Daily_Attendance_ID);

	/** Get HR_Daily_Attendance	  */
	public int getHR_Daily_Attendance_ID();

    /** Column name Node_ID */
    public static final String COLUMNNAME_Node_ID = "Node_ID";

	/** Set Node_ID.
	  * Quantity
	  */
	public void setNode_ID (int Node_ID);

	/** Get Node_ID.
	  * Quantity
	  */
	public int getNode_ID();

    /** Column name Shift */
    public static final String COLUMNNAME_Shift = "Shift";

	/** Set Shift.
	  * Available Quantity (On Hand - Reserved)
	  */
	public void setShift (int Shift);

	/** Get Shift.
	  * Available Quantity (On Hand - Reserved)
	  */
	public int getShift();
}
