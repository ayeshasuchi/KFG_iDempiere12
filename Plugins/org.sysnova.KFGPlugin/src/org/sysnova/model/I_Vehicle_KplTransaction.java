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
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for Vehicle_KplTransaction
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_Vehicle_KplTransaction 
{

    /** TableName=Vehicle_KplTransaction */
    public static final String Table_Name = "Vehicle_KplTransaction";

    /** AD_Table_ID=1000113 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name EndDate */
    public static final String COLUMNNAME_EndDate = "EndDate";

	/** Set End Date.
	  * Date when business is not conducted
	  */
	public void setEndDate (Timestamp EndDate);

	/** Get End Date.
	  * Date when business is not conducted
	  */
	public Timestamp getEndDate();

    /** Column name KPLEmpty */
    public static final String COLUMNNAME_KPLEmpty = "KPLEmpty";

	/** Set KPL Empty	  */
	public void setKPLEmpty (BigDecimal KPLEmpty);

	/** Get KPL Empty	  */
	public BigDecimal getKPLEmpty();

    /** Column name KPLFullLoad */
    public static final String COLUMNNAME_KPLFullLoad = "KPLFullLoad";

	/** Set KPL Full Load	  */
	public void setKPLFullLoad (BigDecimal KPLFullLoad);

	/** Get KPL Full Load	  */
	public BigDecimal getKPLFullLoad();

    /** Column name KPLStandard */
    public static final String COLUMNNAME_KPLStandard = "KPLStandard";

	/** Set KPL Standard	  */
	public void setKPLStandard (BigDecimal KPLStandard);

	/** Get KPL Standard	  */
	public BigDecimal getKPLStandard();

    /** Column name StartDate */
    public static final String COLUMNNAME_StartDate = "StartDate";

	/** Set Start Date.
	  * Date when business is not conducted
	  */
	public void setStartDate (Timestamp StartDate);

	/** Get Start Date.
	  * Date when business is not conducted
	  */
	public Timestamp getStartDate();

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

    /** Column name Vehicle_Info_ID */
    public static final String COLUMNNAME_Vehicle_Info_ID = "Vehicle_Info_ID";

	/** Set Vehicle	  */
	public void setVehicle_Info_ID (int Vehicle_Info_ID);

	/** Get Vehicle	  */
	public int getVehicle_Info_ID();

    /** Column name Vehicle_KplTransaction_ID */
    public static final String COLUMNNAME_Vehicle_KplTransaction_ID = "Vehicle_KplTransaction_ID";

	/** Set Vehicle_KplTransaction	  */
	public void setVehicle_KplTransaction_ID (int Vehicle_KplTransaction_ID);

	/** Get Vehicle_KplTransaction	  */
	public int getVehicle_KplTransaction_ID();
}
