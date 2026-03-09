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

/** Generated Interface for DD_Vehicle
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_DD_Vehicle 
{

    /** TableName=DD_Vehicle */
    public static final String Table_Name = "DD_Vehicle";

    /** AD_Table_ID=1000179 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name A_Asset_ID */
    public static final String COLUMNNAME_A_Asset_ID = "A_Asset_ID";

	/** Set Asset.
	  * Asset used internally or by customers
	  */
	public void setA_Asset_ID (int A_Asset_ID);

	/** Get Asset.
	  * Asset used internally or by customers
	  */
	public int getA_Asset_ID();

	public I_A_Asset getA_Asset() throws Exception;

    /** Column name AD_Image_ID */
    public static final String COLUMNNAME_AD_Image_ID = "AD_Image_ID";

	/** Set Image.
	  * Image or Icon
	  */
	public void setAD_Image_ID (int AD_Image_ID);

	/** Get Image.
	  * Image or Icon
	  */
	public int getAD_Image_ID();

	public I_AD_Image getAD_Image() throws Exception;

    /** Column name compartmentsnumber */
    public static final String COLUMNNAME_compartmentsnumber = "compartmentsnumber";

	/** Set compartmentsnumber	  */
	public void setcompartmentsnumber (int compartmentsnumber);

	/** Get compartmentsnumber	  */
	public int getcompartmentsnumber();

    /** Column name CopyFrom */
    public static final String COLUMNNAME_CopyFrom = "CopyFrom";

	/** Set Copy From.
	  * Copy From Record
	  */
	public void setCopyFrom (boolean CopyFrom);

	/** Get Copy From.
	  * Copy From Record
	  */
	public boolean isCopyFrom();

    /** Column name CreateFrom */
    public static final String COLUMNNAME_CreateFrom = "CreateFrom";

	/** Set Create lines from.
	  * Process which will generate a new document lines based on an existing document
	  */
	public void setCreateFrom (boolean CreateFrom);

	/** Get Create lines from.
	  * Process which will generate a new document lines based on an existing document
	  */
	public boolean isCreateFrom();

    /** Column name DD_CompatibilityGroup_ID */
    public static final String COLUMNNAME_DD_CompatibilityGroup_ID = "DD_CompatibilityGroup_ID";

	/** Set Transport Compatibility Group	  */
	public void setDD_CompatibilityGroup_ID (int DD_CompatibilityGroup_ID);

	/** Get Transport Compatibility Group	  */
	public int getDD_CompatibilityGroup_ID();

	public I_DD_CompatibilityGroup getDD_CompatibilityGroup() throws Exception;

    /** Column name DD_Vehicle_ID */
    public static final String COLUMNNAME_DD_Vehicle_ID = "DD_Vehicle_ID";

	/** Set DD_Vehicle	  */
	public void setDD_Vehicle_ID (int DD_Vehicle_ID);

	/** Get DD_Vehicle	  */
	public int getDD_Vehicle_ID();

    /** Column name DD_VehicleType_ID */
    public static final String COLUMNNAME_DD_VehicleType_ID = "DD_VehicleType_ID";

	/** Set DD_VehicleType	  */
	public void setDD_VehicleType_ID (int DD_VehicleType_ID);

	/** Get DD_VehicleType	  */
	public int getDD_VehicleType_ID();

	public I_DD_VehicleType getDD_VehicleType() throws Exception;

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

    /** Column name Dimension_UOM_ID */
    public static final String COLUMNNAME_Dimension_UOM_ID = "Dimension_UOM_ID";

	/** Set Dimension Unit of Measure	  */
	public void setDimension_UOM_ID (int Dimension_UOM_ID);

	/** Get Dimension Unit of Measure	  */
	public int getDimension_UOM_ID();

    /** Column name DocumentNote */
    public static final String COLUMNNAME_DocumentNote = "DocumentNote";

	/** Set Document Note.
	  * Additional information for a Document
	  */
	public void setDocumentNote (String DocumentNote);

	/** Get Document Note.
	  * Additional information for a Document
	  */
	public String getDocumentNote();

    /** Column name GenerateTo */
    public static final String COLUMNNAME_GenerateTo = "GenerateTo";

	/** Set Generate To.
	  * Generate To
	  */
	public void setGenerateTo (boolean GenerateTo);

	/** Get Generate To.
	  * Generate To
	  */
	public boolean isGenerateTo();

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

    /** Column name maximumvolume */
    public static final String COLUMNNAME_maximumvolume = "maximumvolume";

	/** Set Maximum Volume	  */
	public void setmaximumvolume (BigDecimal maximumvolume);

	/** Get Maximum Volume	  */
	public BigDecimal getmaximumvolume();

    /** Column name maximumweight */
    public static final String COLUMNNAME_maximumweight = "maximumweight";

	/** Set Maximum Weight	  */
	public void setmaximumweight (BigDecimal maximumweight);

	/** Get Maximum Weight	  */
	public BigDecimal getmaximumweight();

    /** Column name minimumvolume */
    public static final String COLUMNNAME_minimumvolume = "minimumvolume";

	/** Set Minimum volume	  */
	public void setminimumvolume (BigDecimal minimumvolume);

	/** Get Minimum volume	  */
	public BigDecimal getminimumvolume();

    /** Column name minimumweight */
    public static final String COLUMNNAME_minimumweight = "minimumweight";

	/** Set Minimum Weight	  */
	public void setminimumweight (BigDecimal minimumweight);

	/** Get Minimum Weight	  */
	public BigDecimal getminimumweight();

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

    /** Column name transportheight */
    public static final String COLUMNNAME_transportheight = "transportheight";

	/** Set transportheight	  */
	public void settransportheight (BigDecimal transportheight);

	/** Get transportheight	  */
	public BigDecimal gettransportheight();

    /** Column name transportlength */
    public static final String COLUMNNAME_transportlength = "transportlength";

	/** Set transportlength	  */
	public void settransportlength (BigDecimal transportlength);

	/** Get transportlength	  */
	public BigDecimal gettransportlength();

    /** Column name transportwidth */
    public static final String COLUMNNAME_transportwidth = "transportwidth";

	/** Set transportwidth	  */
	public void settransportwidth (BigDecimal transportwidth);

	/** Get transportwidth	  */
	public BigDecimal gettransportwidth();

    /** Column name unladenweight */
    public static final String COLUMNNAME_unladenweight = "unladenweight";

	/** Set unladenweight	  */
	public void setunladenweight (BigDecimal unladenweight);

	/** Get unladenweight	  */
	public BigDecimal getunladenweight();

    /** Column name uuid */
    public static final String COLUMNNAME_uuid = "uuid";

	/** Set uuid	  */
	public void setuuid (String uuid);

	/** Get uuid	  */
	public String getuuid();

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

    /** Column name vehiclestatus */
    public static final String COLUMNNAME_vehiclestatus = "vehiclestatus";

	/** Set Vehicle Status	  */
	public void setvehiclestatus (String vehiclestatus);

	/** Get Vehicle Status	  */
	public String getvehiclestatus();

    /** Column name Volume */
    public static final String COLUMNNAME_Volume = "Volume";

	/** Set Volume.
	  * Volume of a product
	  */
	public void setVolume (BigDecimal Volume);

	/** Get Volume.
	  * Volume of a product
	  */
	public BigDecimal getVolume();

    /** Column name Volume_UOM_ID */
    public static final String COLUMNNAME_Volume_UOM_ID = "Volume_UOM_ID";

	/** Set Volume Unit of Measure	  */
	public void setVolume_UOM_ID (int Volume_UOM_ID);

	/** Get Volume Unit of Measure	  */
	public int getVolume_UOM_ID();

    /** Column name Weight */
    public static final String COLUMNNAME_Weight = "Weight";

	/** Set Weight.
	  * Weight of a product
	  */
	public void setWeight (BigDecimal Weight);

	/** Get Weight.
	  * Weight of a product
	  */
	public BigDecimal getWeight();

    /** Column name Weight_UOM_ID */
    public static final String COLUMNNAME_Weight_UOM_ID = "Weight_UOM_ID";

	/** Set Weight Unit of Measure	  */
	public void setWeight_UOM_ID (int Weight_UOM_ID);

	/** Get Weight Unit of Measure	  */
	public int getWeight_UOM_ID();
}
