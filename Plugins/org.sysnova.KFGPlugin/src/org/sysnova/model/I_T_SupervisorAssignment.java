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

/** Generated Interface for T_SupervisorAssignment
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_SupervisorAssignment 
{

    /** TableName=T_SupervisorAssignment */
    public static final String Table_Name = "T_SupervisorAssignment";

    /** AD_Table_ID=1000120 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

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

    /** Column name FishCSO_ID */
    public static final String COLUMNNAME_FishCSO_ID = "FishCSO_ID";

	/** Set FishCSO_ID	  */
	public void setFishCSO_ID (int FishCSO_ID);

	/** Get FishCSO_ID	  */
	public int getFishCSO_ID();
	
    /** Column name smFishCSO_ID */
    public static final String COLUMNNAME_smFishCSO_ID = "smFishCSO_ID";

	/** Set smFishCSO_ID	  */
	public void setsmFishCSO_ID (int smFishCSO_ID);

	/** Get smFishCSO_ID	  */
	public int getsmFishCSO_ID();

    /** Column name GM_ID */
    public static final String COLUMNNAME_GM_ID = "GM_ID";

	/** Set GM_ID	  */
	public void setGM_ID (int GM_ID);

	/** Get GM_ID	  */
	public int getGM_ID();

    /** Column name layerCSO_ID */
    public static final String COLUMNNAME_layerCSO_ID = "layerCSO_ID";
    
	/** Set layerCSO_ID	  */
	public void setlayerCSO_ID (int layerCSO_ID);

	/** Get layerCSO_ID	  */
	public int getlayerCSO_ID();


	
    /** Column name smlayerCSO_ID */
    public static final String COLUMNNAME_smLayerCSO_ID = "smLayerCSO_ID";
	/** Set smLayerCSO_ID	  */
	public void setsmLayerCSO_ID (int smLayerCSO_ID);

	/** Get smLayerCSO_ID	  */
	public int getsmLayerCSO_ID();

    /** Column name region_ID */
    public static final String COLUMNNAME_region_ID = "region_ID";

	/** Set Region	  */
	public void setregion_ID (int region_ID);

	/** Get Region	  */
	public int getregion_ID();

    /** Column name RSM_ID */
    public static final String COLUMNNAME_RSM_ID = "RSM_ID";

	/** Set RSM	  */
	public void setRSM_ID (int RSM_ID);

	/** Get RSM	  */
	public int getRSM_ID();

    /** Column name SalesManager_ID */
    public static final String COLUMNNAME_SalesManager_ID = "SalesManager_ID";

	/** Set SalesManager	  */
	public void setSalesManager_ID (int SalesManager_ID);

	/** Get SalesManager	  */
	public int getSalesManager_ID();

    /** Column name salesOffice_ID */
    public static final String COLUMNNAME_salesOffice_ID = "salesOffice_ID";

	/** Set Region / Sales Office	  */
	public void setsalesOffice_ID (int salesOffice_ID);

	/** Get Region / Sales Office	  */
	public int getsalesOffice_ID();

    /** Column name territory_ID */
    public static final String COLUMNNAME_territory_ID = "territory_ID";

	/** Set Territory	  */
	public void setterritory_ID (int territory_ID);

	/** Get Territory	  */
	public int getterritory_ID();

    /** Column name terrOfficer_ID */
    public static final String COLUMNNAME_terrOfficer_ID = "terrOfficer_ID";

	/** Set Territory Officer	  */
	public void setterrOfficer_ID (int terrOfficer_ID);

	/** Get Territory Officer	  */
	public int getterrOfficer_ID();

    /** Column name T_SupervisorAssignment_ID */
    public static final String COLUMNNAME_T_SupervisorAssignment_ID = "T_SupervisorAssignment_ID";

	/** Set T_SupervisorAssignment	  */
	public void setT_SupervisorAssignment_ID (int T_SupervisorAssignment_ID);

	/** Get T_SupervisorAssignment	  */
	public int getT_SupervisorAssignment_ID();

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
	
	 /** Column name gmLayerCSO_ID */
    public static final String COLUMNNAME_gmLayerCSO_ID = "gmLayerCSO_ID";

	/** Set gmLayerCSO_ID	  */
	public void setgmLayerCSO_ID (int gmLayerCSO_ID);

	/** Get gmLayerCSO_ID	  */
	public int getgmLayerCSO_ID();
	
    /** Column name gmFishCSO_ID */
    public static final String COLUMNNAME_gmFishCSO_ID = "gmFishCSO_ID";

	/** Set gmFishCSO_ID	  */
	public void setgmFishCSO_ID (int gmFishCSO_ID);

	/** Get gmFishCSO_ID	  */
	public int getgmFishCSO_ID();
	
	//2025-05-21 added by shanzida
	/** Column name CattleCSO_ID */
    public static final String COLUMNNAME_CattleCSO_ID = "CattleCSO_ID";

	/** Set CattleCSO_ID	  */
	public void setCattleCSO_ID (int CattleCSO_ID);

	/** Get CattleCSO_ID	  */
	public int getCattleCSO_ID();
	
    /** Column name smCattleCSO_ID */
    public static final String COLUMNNAME_smCattleCSO_ID = "smCattleCSO_ID";

	/** Set smCattleCSO_ID	  */
	public void setsmCattleCSO_ID (int smCattleCSO_ID);

	/** Get smCattleCSO_ID	  */
	public int getsmCattleCSO_ID();
	
	/** Column name gmCattleCSO_ID */
    public static final String COLUMNNAME_gmCattleCSO_ID = "gmCattleCSO_ID";

	/** Set gmCattleCSO_ID	  */
	public void setgmCattleCSO_ID (int gmCattleCSO_ID);

	/** Get gmCattleCSO_ID	  */
	public int getgmCattleCSO_ID();
	
	
}