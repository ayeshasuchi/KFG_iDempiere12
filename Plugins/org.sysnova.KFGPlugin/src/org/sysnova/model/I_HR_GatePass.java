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

/** Generated Interface for HR_GatePass
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_HR_GatePass 
{

    /** TableName=HR_GatePass */
    public static final String Table_Name = "HR_GatePass";

    /** AD_Table_ID=1000057 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name C_BPartner_ID */
    public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";

	/** Set C_BPartner_ID.
	  * Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID);

	/** Get C_BPartner_ID.
	  * Identifies a Business Partner
	  */
	public int getC_BPartner_ID();

	public I_C_BPartner getC_BPartner() throws Exception;

    /** Column name DateDoc */
    public static final String COLUMNNAME_DateDoc = "DateDoc";

	/** Set DateDoc.
	  * Date of the Document
	  */
	public void setDateDoc (Timestamp DateDoc);

	/** Get DateDoc.
	  * Date of the Document
	  */
	public Timestamp getDateDoc();

    /** Column name HR_GatePass_ID */
    public static final String COLUMNNAME_HR_GatePass_ID = "HR_GatePass_ID";

	/** Set HR_GatePass	  */
	public void setHR_GatePass_ID (int HR_GatePass_ID);

	/** Get HR_GatePass	  */
	public int getHR_GatePass_ID();

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Value.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Value.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();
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

	/** Column name DatePromised */
    public static final String COLUMNNAME_DatePromised = "DatePromised";

	/** Set DateDoc.
	  * Date of the Document
	  */
	public void setDatePromised (Timestamp DatePromised);

	/** Get DateDoc.
	  * Date of the Document
	  */
	public Timestamp getDatePromised();
	
	/** Column name DateReceived */
    public static final String COLUMNNAME_DateReceived = "DateReceived";

	/** Set DateDoc.
	  * Date of the Document
	  */
	public void setDateReceived (Timestamp DateReceived);

	/** Get DateDoc.
	  * Date of the Document
	  */
	public Timestamp getDateReceived();
	
	 /** Column name HR_Job_ID */
    public static final String COLUMNNAME_HR_Job_ID = "HR_Job_ID";

	/** Set Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID);

	/** Get Payroll Job	  */
	public int getHR_Job_ID();

	public org.eevolution.model.I_HR_Job getHR_Job() throws Exception;
    
}
