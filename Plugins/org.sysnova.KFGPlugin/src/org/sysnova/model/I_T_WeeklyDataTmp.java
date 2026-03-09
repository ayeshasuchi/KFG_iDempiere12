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

/** Generated Interface for T_WeeklyDataTmp
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_T_WeeklyDataTmp 
{

    /** TableName=T_WeeklyDataTmp */
    public static final String Table_Name = "T_WeeklyDataTmp";

    /** AD_Table_ID=1000118 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name bird_qty */
    public static final String COLUMNNAME_bird_qty = "bird_qty";

	/** Set bird_qty	  */
	public void setbird_qty (BigDecimal bird_qty);

	/** Get bird_qty	  */
	public BigDecimal getbird_qty();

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

    /** Column name egg_qty */
    public static final String COLUMNNAME_egg_qty = "egg_qty";

	/** Set egg_qty	  */
	public void setegg_qty (BigDecimal egg_qty);

	/** Get egg_qty	  */
	public BigDecimal getegg_qty();

    /** Column name flock_no */
    public static final String COLUMNNAME_flock_no = "flock_no";

	/** Set flock_no	  */
	public void setflock_no (String flock_no);

	/** Get flock_no	  */
	public String getflock_no();
	
    /** Column name A_HatchedEggQty */
    public static final String COLUMNNAME_A_HatchedEggQty = "A_HatchedEggQty";

	/** Set A_HatchedEggQty	  */
	public void setA_HatchedEggQty (BigDecimal A_HatchedEggQty);

	/** Get A_HatchedEggQty	  */
	public BigDecimal getA_HatchedEggQty();
	
    /** Column name B_HatchedEggQty */
    public static final String COLUMNNAME_B_HatchedEggQty = "B_HatchedEggQty";

	/** Set B_HatchedEggQty	  */
	public void setB_HatchedEggQty (BigDecimal B_HatchedEggQty);

	/** Get B_HatchedEggQty	  */
	public BigDecimal getB_HatchedEggQty();

    /** Column name flock_to_no */
    public static final String COLUMNNAME_flock_to_no = "flock_to_no";

	/** Set flock_to_no	  */
	public void setflock_to_no (String flock_to_no);

	/** Get flock_to_no	  */
	public String getflock_to_no();

    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

    /** Column name iscommit */
    public static final String COLUMNNAME_iscommit = "iscommit";

	/** Set iscommit	  */
	public void setiscommit (boolean iscommit);

	/** Get iscommit	  */
	public boolean iscommit();

    /** Column name M_AttributeSetInstance_ID */
    public static final String COLUMNNAME_M_AttributeSetInstance_ID = "M_AttributeSetInstance_ID";

	/** Set Attribute Set Instance.
	  * Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID);

	/** Get Attribute Set Instance.
	  * Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstance_ID();

    /** Column name M_AttributeSetInstanceTo_ID */
    public static final String COLUMNNAME_M_AttributeSetInstanceTo_ID = "M_AttributeSetInstanceTo_ID";

	/** Set Attribute Set Instance To.
	  * Target Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstanceTo_ID (int M_AttributeSetInstanceTo_ID);

	/** Get Attribute Set Instance To.
	  * Target Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstanceTo_ID();

    /** Column name M_Locator_ID */
    public static final String COLUMNNAME_M_Locator_ID = "M_Locator_ID";

	/** Set Locator.
	  * Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID);

	/** Get Locator.
	  * Warehouse Locator
	  */
	public int getM_Locator_ID();

	public I_M_Locator getM_Locator() throws Exception;

    /** Column name M_LocatorTo_ID */
    public static final String COLUMNNAME_M_LocatorTo_ID = "M_LocatorTo_ID";

	/** Set Locator To.
	  * Location inventory is moved to
	  */
	public void setM_LocatorTo_ID (int M_LocatorTo_ID);

	/** Get Locator To.
	  * Location inventory is moved to
	  */
	public int getM_LocatorTo_ID();

    /** Column name M_Product_ID */
    public static final String COLUMNNAME_M_Product_ID = "M_Product_ID";

	/** Set Product.
	  * Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID);

	/** Get Product.
	  * Product, Service, Item
	  */
	public int getM_Product_ID();

	public I_M_Product getM_Product() throws Exception;

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name sold_qty */
    public static final String COLUMNNAME_sold_qty = "sold_qty";

	/** Set sold_qty	  */
	public void setsold_qty (BigDecimal sold_qty);

	/** Get sold_qty	  */
	public BigDecimal getsold_qty();

    /** Column name T_WeeklyDataTmp_ID */
    public static final String COLUMNNAME_T_WeeklyDataTmp_ID = "T_WeeklyDataTmp_ID";

	/** Set T_WeeklyDataTmp	  */
	public void setT_WeeklyDataTmp_ID (int T_WeeklyDataTmp_ID);

	/** Get T_WeeklyDataTmp	  */
	public int getT_WeeklyDataTmp_ID();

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

    /** Column name week_startdate */
    public static final String COLUMNNAME_week_startdate = "week_startdate";

	/** Set week_startdate	  */
	public void setweek_startdate (Timestamp week_startdate);

	/** Get week_startdate	  */
	public Timestamp getweek_startdate();
}
