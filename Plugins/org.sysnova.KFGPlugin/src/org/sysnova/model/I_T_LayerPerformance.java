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

import org.compiere.model.I_C_BPartner;
import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_LayerPerformance
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_LayerPerformance 
{

    /** TableName=T_LayerPerformance */
    public static final String Table_Name = "T_LayerPerformance";

    /** AD_Table_ID=1000096 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name breed */
    public static final String COLUMNNAME_breed = "breed";

	/** Set Breed	  */
	public void setbreed (String breed);

	/** Get Breed	  */
	public String getbreed();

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

    /** Column name Date1 */
    public static final String COLUMNNAME_Date1 = "Date1";

	/** Set Date.
	  * Date when business is not conducted
	  */
	public void setDate1 (Timestamp Date1);

	/** Get Date.
	  * Date when business is not conducted
	  */
	public Timestamp getDate1();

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

    /** Column name hatcheryName */
    public static final String COLUMNNAME_hatcheryName = "hatcheryName";

	/** Set Hatchery Name	  */
	public void sethatcheryName (int hatcheryName);

	/** Get Hatchery Name	  */
	public int gethatcheryName();

    /** Column name reportedBy */
    public static final String COLUMNNAME_reportedBy = "reportedBy";

	/** Set Reported By	  */
	public void setreportedBy (String reportedBy);

	/** Get Reported By	  */
	public String getreportedBy();

    /** Column name salesOffice */
    public static final String COLUMNNAME_salesOffice = "salesOffice";

	/** Set Region / Sales Office	  */
	public void setsalesOffice (int salesOffice);

	/** Get Region / Sales Office	  */
	public int getsalesOffice();

    /** Column name T_LayerPerformance_ID */
    public static final String COLUMNNAME_T_LayerPerformance_ID = "T_LayerPerformance_ID";

	/** Set T_LayerPerformance	  */
	public void setT_LayerPerformance_ID (int T_LayerPerformance_ID);

	/** Get T_LayerPerformance	  */
	public int getT_LayerPerformance_ID();

    /** Column name totalChicks */
    public static final String COLUMNNAME_totalChicks = "totalChicks";

	/** Set Total Chicks	  */
	public void settotalChicks (BigDecimal totalChicks);

	/** Get Total Chicks	  */
	public BigDecimal gettotalChicks();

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
