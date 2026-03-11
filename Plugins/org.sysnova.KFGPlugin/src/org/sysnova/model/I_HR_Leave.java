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
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for HR_Leave
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_HR_Leave 
{

    /** TableName=HR_Leave */
    public static final String Table_Name = "HR_Leave";

    /** AD_Table_ID=1000019 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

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

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws Exception;

    /** Column name HR_Leave_ID */
    public static final String COLUMNNAME_HR_Leave_ID = "HR_Leave_ID";

	/** Set Payroll HR_Leave	  */
	public void setHR_Leave_ID (int HR_Leave_ID);

	/** Get Payroll HR_Leave	  */
	public int getHR_Leave_ID();

    /** Column name HR_LeaveTaken */
    public static final String COLUMNNAME_HR_LeaveTaken = "HR_LeaveTaken";

	/** Set Leave Taken.
	  * Number of days leave taken so far in this period.
	  */
	public void setHR_LeaveTaken (BigDecimal HR_LeaveTaken);

	/** Get Leave Taken.
	  * Number of days leave taken so far in this period.
	  */
	public BigDecimal getHR_LeaveTaken();

    /** Column name HR_LeaveType_ID */
    public static final String COLUMNNAME_HR_LeaveType_ID = "HR_LeaveType_ID";

	/** Set HR_LeaveType_ID.
	  * HR_LeaveType_ID
	  */
	public void setHR_LeaveType_ID (int HR_LeaveType_ID);

	/** Get HR_LeaveType_ID.
	  * HR_LeaveType_ID
	  */
	public int getHR_LeaveType_ID();

    /** Column name LeaveType */
    public static final String COLUMNNAME_LeaveType = "LeaveType";

	/** Set Leave Type	  */
	public void setLeaveType (String LeaveType);

	/** Get Leave Type	  */
	public String getLeaveType();

    /** Column name RemainingLeave */
    public static final String COLUMNNAME_RemainingLeave = "RemainingLeave";

	/** Set Remaining Leave	  */
	public void setRemainingLeave (BigDecimal RemainingLeave);

	/** Get Remaining Leave	  */
	public BigDecimal getRemainingLeave();

    /** Column name TotalLeaveTaken */
    public static final String COLUMNNAME_TotalLeaveTaken = "TotalLeaveTaken";

	/** Set Total Leave Taken	  */
	public void setTotalLeaveTaken (BigDecimal TotalLeaveTaken);

	/** Get Total Leave Taken	  */
	public BigDecimal getTotalLeaveTaken();
}
