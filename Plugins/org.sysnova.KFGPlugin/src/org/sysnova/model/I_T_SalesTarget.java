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
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_SalesTarget
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_SalesTarget 
{

    /** TableName=T_SalesTarget */
    public static final String Table_Name = "T_SalesTarget";

    /** AD_Table_ID=1000126 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name broilertarget */
    public static final String COLUMNNAME_BroilerTarget = "BroilerTarget";

	/** Set broilertarget	  */
	public void setBroilerTarget (BigDecimal broilertarget);

	/** Get broilertarget	  */
	public BigDecimal getBroilerTarget();

    /** Column name copyperiod_id */
    public static final String COLUMNNAME_copyPeriod_ID = "copyPeriod_ID";

	/** Set copyperiod_id	  */
	public void setcopyPeriod_ID (int copyperiod_id);

	/** Get copyperiod_id	  */
	public int getcopyPeriod_ID ();

    /** Column name C_Period_ID */
    public static final String COLUMNNAME_C_Period_ID = "C_Period_ID";

	/** Set Period.
	  * Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID);

	/** Get Period.
	  * Period of the Calendar
	  */
	public int getC_Period_ID();

	public I_C_Period getC_Period() throws Exception;

    /** Column name C_SalesRegion_ID */
    public static final String COLUMNNAME_C_SalesRegion_ID = "C_SalesRegion_ID";

	/** Set Sales Region.
	  * Sales coverage region
	  */
	public void setC_SalesRegion_ID (int C_SalesRegion_ID);

	/** Get Sales Region.
	  * Sales coverage region
	  */
	public int getC_SalesRegion_ID();

	public I_C_SalesRegion getC_SalesRegion() throws Exception;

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

    /** Column name fishtarget */
    public static final String COLUMNNAME_fishTarget = "fishTarget";

	/** Set fishtarget	  */
	public void setfishTarget (BigDecimal fishtarget);

	/** Get fishtarget	  */
	public BigDecimal getfishTarget();

    /** Column name layertarget */
    public static final String COLUMNNAME_layerTarget = "layerTarget";

	/** Set layertarget	  */
	public void setlayerTarget (BigDecimal layertarget);

	/** Get layertarget	  */
	public BigDecimal getlayerTarget();

    /** Column name T_SalesTarget_ID */
    public static final String COLUMNNAME_T_SalesTarget_ID = "T_SalesTarget_ID";

	/** Set T_SalesTarget	  */
	public void setT_SalesTarget_ID (int T_SalesTarget_ID);

	/** Get T_SalesTarget	  */
	public int getT_SalesTarget_ID();

    /** Column name T_SupervisorAssignment_ID */
    public static final String COLUMNNAME_T_SupervisorAssignment_ID = "T_SupervisorAssignment_ID";

	/** Set T_SupervisorAssignment_ID	  */
	public void setT_SupervisorAssignment_ID (int T_SupervisorAssignment_ID);

	/** Get T_SupervisorAssignment_ID	  */
	public int getT_SupervisorAssignment_ID();

	public I_T_SupervisorAssignment getT_SupervisorAssignment() throws Exception;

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
	
	//========Added by ayesha
	 /** Column name cattlefeedtarget */
    public static final String COLUMNNAME_cattlefeedtarget = "cattlefeedtarget";
	public void setcattlefeedtarget (BigDecimal cattlefeedtarget);
	public BigDecimal getcattlefeedtarget();
	
	public static final String COLUMNNAME_fertilizertarget = "fertilizertarget";
	public void setfertilizertarget (BigDecimal fertilizertarget);
	public BigDecimal getfertilizertarget();
	//end
	
	//========Added by Shusmita on 17-12-2022
	 /** Column name duckfeedtarget */
    public static final String COLUMNNAME_duckFeedTarget = "duckFeedTarget";
	public void setduckFeedTarget (BigDecimal duckFeedTarget);
	public BigDecimal getduckFeedTarget();
}
