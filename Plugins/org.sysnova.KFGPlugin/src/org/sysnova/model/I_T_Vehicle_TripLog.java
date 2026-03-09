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

/** Generated Interface for T_Vehicle_TripLog
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_Vehicle_TripLog 
{

    /** TableName=T_Vehicle_TripLog */
    public static final String Table_Name = "T_Vehicle_TripLog";

    /** AD_Table_ID=1000155 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name BreakLocation */
    public static final String COLUMNNAME_BreakLocation = "BreakLocation";

	/** Set Break Location	  */
	public void setBreakLocation (String BreakLocation);

	/** Get Break Location	  */
	public String getBreakLocation();

    /** Column name BreakTime */
    public static final String COLUMNNAME_BreakTime = "BreakTime";

	/** Set Break Time	  */
	public void setBreakTime (Timestamp BreakTime);

	/** Get Break Time	  */
	public Timestamp getBreakTime();
	
    /** Column name BreakTime */
    public static final String COLUMNNAME_DateFinish = "DateFinish";

	/** Set Break Time	  */
	public void setDateFinish (Timestamp DateFinish);

	/** Get Break Time	  */
	public Timestamp getDateFinish();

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

    /** Column name T_Vehicle_TripLog_ID */
    public static final String COLUMNNAME_T_Vehicle_TripLog_ID = "T_Vehicle_TripLog_ID";

	/** Set T_Vehicle_TripLog	  */
	public void setT_Vehicle_TripLog_ID (int T_Vehicle_TripLog_ID);

	/** Get T_Vehicle_TripLog	  */
	public int getT_Vehicle_TripLog_ID();

    /** Column name Vehicle_Trip_ID */
    public static final String COLUMNNAME_Vehicle_Trip_ID = "Vehicle_Trip_ID";

	/** Set Vehicle_Trip	  */
	public void setVehicle_Trip_ID (int Vehicle_Trip_ID);

	/** Get Vehicle_Trip	  */
	public int getVehicle_Trip_ID();

	public I_Vehicle_Trip getVehicle_Trip() throws Exception;
}
