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
import java.util.Date;
import java.sql.Timestamp;

import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for HR_HOSwSummery 
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_HR_HOSwSummery 
{

    /** TableName=HR_HOSwSummery */
    public static final String Table_Name = "HR_HOSwSummery";

    /** AD_Table_ID=1000012 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);
    
    

    /** Load Meta Data */
    /** Column name HR_History_ID */
    public static final String COLUMNNAME_HR_HOSwSummery_ID = "HR_HOSwSummery_ID";

	/** Set Payroll History	  */
	public void setHR_HOSwSummery_ID (int HR_HOSwSummery_ID);

	/** Get Payroll History	  */
	public int getHR_HOSwSummery_ID();

	    /** Column name Card_No */
    public static final String COLUMNNAME_CardNo = "card_no";

	/** Set Card_No.
	  * Optional short description of the record
	  */
	public void setCardNo (String COLUMNNAME_CardNo);

	/** Get Card_No.
	  * Optional short description of the record
	  */
	public String getCardNo();
	

    /** Column name WorkNo */
    public static final String COLUMNNAME_WorkNo = "work_no";

	/** Set WorkNo.
	  * Optional short description of the record
	  */
	public void setWorkNo (String COLUMNNAME_WorkNo);

	/** Get WorkNo.
	  * Optional short description of the record
	  */
	public String getWorkNo();
	
	/** Column name Minentry */
    public static final String COLUMNNAME_Minentry = "minentry";

	/** Set Minentry.
	  * Optional short description of the record
	  */
	public void setMinentry (Date COLUMNNAME_Minentry);

	/** Get Minentry.
	  * Optional short description of the record
	  */
	public Timestamp getMinentry();
	
	/** Column name Maxentry */
    public static final String COLUMNNAME_Maxentry = "maxentry";

	/** Set Maxentry.
	  * Optional short description of the record
	  */
	public void setMaxentry (Date COLUMNNAME_Maxentry);

	/** Get Maxentry.
	  * Optional short description of the record
	  */
	public Timestamp getMaxentry();
	
	/** Column name late */
    public static final String COLUMNNAME_Late = "late";

	/** Set late.
	  * Optional late of the record
	  */
	public void setLate (String COLUMNNAME_Late);

	/** Get late.
	  * Optional late of the record
	  */
	public String getLate();
	
	/** Column name remarks */
    public static final String COLUMNNAME_Remarks = "remarks";

	/** Set remarks.
	  * Optional remarks of the record
	  */
	public void setRemakrs (String COLUMNNAME_Remarks);

	/** Get remarks.
	  * Optional remarks of the record
	  */
	public String getRemarks();
	
	/** Column name dept */
    public static final String COLUMNNAME_Dept = "dept";

	/** Set dept.
	  * Optional dept of the record
	  */
	public void setDept (String COLUMNNAME_Dept);

	/** Get dept.
	  * Optional dept of the record
	  */
	public String getDept();
	
	/** Column name point */
    public static final String COLUMNNAME_Point = "point";

	/** Set Employee point	  */
	public void setPoint (BigDecimal point);

	/** Get Employee Attendance	  */
	public int getPoint();
	
	

}
