/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.compiere.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for DD_Vehicle
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_DD_Vehicle extends PO implements I_DD_Vehicle, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_DD_Vehicle (Properties ctx, int DD_Vehicle_ID, String trxName)
    {
      super (ctx, DD_Vehicle_ID, trxName);
      /** if (DD_Vehicle_ID == 0)
        {
			setDD_Vehicle_ID (0);
			setDD_VehicleType_ID (0);
			setDimension_UOM_ID (0);
			setName (null);
			setvehiclestatus (null);
			setVolume_UOM_ID (0);
			setWeight_UOM_ID (0);
        } */
    }

    /** Load Constructor */
    public X_DD_Vehicle (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org 
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuffer sb = new StringBuffer ("X_DD_Vehicle[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public I_A_Asset getA_Asset() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_A_Asset.Table_Name);
        I_A_Asset result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_A_Asset)constructor.newInstance(new Object[] {getCtx(), new Integer(getA_Asset_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Asset.
		@param A_Asset_ID 
		Asset used internally or by customers
	  */
	public void setA_Asset_ID (int A_Asset_ID)
	{
		if (A_Asset_ID < 1) 
			set_Value (COLUMNNAME_A_Asset_ID, null);
		else 
			set_Value (COLUMNNAME_A_Asset_ID, Integer.valueOf(A_Asset_ID));
	}

	/** Get Asset.
		@return Asset used internally or by customers
	  */
	public int getA_Asset_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_A_Asset_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_AD_Image getAD_Image() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_AD_Image.Table_Name);
        I_AD_Image result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_AD_Image)constructor.newInstance(new Object[] {getCtx(), new Integer(getAD_Image_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Image.
		@param AD_Image_ID 
		Image or Icon
	  */
	public void setAD_Image_ID (int AD_Image_ID)
	{
		if (AD_Image_ID < 1) 
			set_Value (COLUMNNAME_AD_Image_ID, null);
		else 
			set_Value (COLUMNNAME_AD_Image_ID, Integer.valueOf(AD_Image_ID));
	}

	/** Get Image.
		@return Image or Icon
	  */
	public int getAD_Image_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_Image_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set compartmentsnumber.
		@param compartmentsnumber compartmentsnumber	  */
	public void setcompartmentsnumber (int compartmentsnumber)
	{
		set_Value (COLUMNNAME_compartmentsnumber, Integer.valueOf(compartmentsnumber));
	}

	/** Get compartmentsnumber.
		@return compartmentsnumber	  */
	public int getcompartmentsnumber () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_compartmentsnumber);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Copy From.
		@param CopyFrom 
		Copy From Record
	  */
	public void setCopyFrom (boolean CopyFrom)
	{
		set_Value (COLUMNNAME_CopyFrom, Boolean.valueOf(CopyFrom));
	}

	/** Get Copy From.
		@return Copy From Record
	  */
	public boolean isCopyFrom () 
	{
		Object oo = get_Value(COLUMNNAME_CopyFrom);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Create lines from.
		@param CreateFrom 
		Process which will generate a new document lines based on an existing document
	  */
	public void setCreateFrom (boolean CreateFrom)
	{
		set_Value (COLUMNNAME_CreateFrom, Boolean.valueOf(CreateFrom));
	}

	/** Get Create lines from.
		@return Process which will generate a new document lines based on an existing document
	  */
	public boolean isCreateFrom () 
	{
		Object oo = get_Value(COLUMNNAME_CreateFrom);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	public I_DD_CompatibilityGroup getDD_CompatibilityGroup() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_DD_CompatibilityGroup.Table_Name);
        I_DD_CompatibilityGroup result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_DD_CompatibilityGroup)constructor.newInstance(new Object[] {getCtx(), new Integer(getDD_CompatibilityGroup_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Transport Compatibility Group.
		@param DD_CompatibilityGroup_ID Transport Compatibility Group	  */
	public void setDD_CompatibilityGroup_ID (int DD_CompatibilityGroup_ID)
	{
		if (DD_CompatibilityGroup_ID < 1) 
			set_Value (COLUMNNAME_DD_CompatibilityGroup_ID, null);
		else 
			set_Value (COLUMNNAME_DD_CompatibilityGroup_ID, Integer.valueOf(DD_CompatibilityGroup_ID));
	}

	/** Get Transport Compatibility Group.
		@return Transport Compatibility Group	  */
	public int getDD_CompatibilityGroup_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_DD_CompatibilityGroup_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set DD_Vehicle.
		@param DD_Vehicle_ID DD_Vehicle	  */
	public void setDD_Vehicle_ID (int DD_Vehicle_ID)
	{
		if (DD_Vehicle_ID < 1)
			 throw new IllegalArgumentException ("DD_Vehicle_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_DD_Vehicle_ID, Integer.valueOf(DD_Vehicle_ID));
	}

	/** Get DD_Vehicle.
		@return DD_Vehicle	  */
	public int getDD_Vehicle_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_DD_Vehicle_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_DD_VehicleType getDD_VehicleType() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_DD_VehicleType.Table_Name);
        I_DD_VehicleType result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_DD_VehicleType)constructor.newInstance(new Object[] {getCtx(), new Integer(getDD_VehicleType_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set DD_VehicleType.
		@param DD_VehicleType_ID DD_VehicleType	  */
	public void setDD_VehicleType_ID (int DD_VehicleType_ID)
	{
		if (DD_VehicleType_ID < 1)
			 throw new IllegalArgumentException ("DD_VehicleType_ID is mandatory.");
		set_Value (COLUMNNAME_DD_VehicleType_ID, Integer.valueOf(DD_VehicleType_ID));
	}

	/** Get DD_VehicleType.
		@return DD_VehicleType	  */
	public int getDD_VehicleType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_DD_VehicleType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{

		if (Description != null && Description.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			Description = Description.substring(0, 255);
		}
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Dimension_UOM_ID AD_Reference_ID=114 */
	public static final int DIMENSION_UOM_ID_AD_Reference_ID=114;
	/** Set Dimension Unit of Measure.
		@param Dimension_UOM_ID Dimension Unit of Measure	  */
	public void setDimension_UOM_ID (int Dimension_UOM_ID)
	{
		if (Dimension_UOM_ID < 1)
			 throw new IllegalArgumentException ("Dimension_UOM_ID is mandatory.");
		set_Value (COLUMNNAME_Dimension_UOM_ID, Integer.valueOf(Dimension_UOM_ID));
	}

	/** Get Dimension Unit of Measure.
		@return Dimension Unit of Measure	  */
	public int getDimension_UOM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Dimension_UOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Document Note.
		@param DocumentNote 
		Additional information for a Document
	  */
	public void setDocumentNote (String DocumentNote)
	{

		if (DocumentNote != null && DocumentNote.length() > 2000)
		{
			log.warning("Length > 2000 - truncated");
			DocumentNote = DocumentNote.substring(0, 2000);
		}
		set_Value (COLUMNNAME_DocumentNote, DocumentNote);
	}

	/** Get Document Note.
		@return Additional information for a Document
	  */
	public String getDocumentNote () 
	{
		return (String)get_Value(COLUMNNAME_DocumentNote);
	}

	/** Set Generate To.
		@param GenerateTo 
		Generate To
	  */
	public void setGenerateTo (boolean GenerateTo)
	{
		set_Value (COLUMNNAME_GenerateTo, Boolean.valueOf(GenerateTo));
	}

	/** Get Generate To.
		@return Generate To
	  */
	public boolean isGenerateTo () 
	{
		Object oo = get_Value(COLUMNNAME_GenerateTo);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{

		if (Help != null && Help.length() > 2000)
		{
			log.warning("Length > 2000 - truncated");
			Help = Help.substring(0, 2000);
		}
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	/** Set Maximum Volume.
		@param maximumvolume Maximum Volume	  */
	public void setmaximumvolume (BigDecimal maximumvolume)
	{
		set_Value (COLUMNNAME_maximumvolume, maximumvolume);
	}

	/** Get Maximum Volume.
		@return Maximum Volume	  */
	public BigDecimal getmaximumvolume () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_maximumvolume);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Maximum Weight.
		@param maximumweight Maximum Weight	  */
	public void setmaximumweight (BigDecimal maximumweight)
	{
		set_Value (COLUMNNAME_maximumweight, maximumweight);
	}

	/** Get Maximum Weight.
		@return Maximum Weight	  */
	public BigDecimal getmaximumweight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_maximumweight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Minimum volume.
		@param minimumvolume Minimum volume	  */
	public void setminimumvolume (BigDecimal minimumvolume)
	{
		set_Value (COLUMNNAME_minimumvolume, minimumvolume);
	}

	/** Get Minimum volume.
		@return Minimum volume	  */
	public BigDecimal getminimumvolume () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_minimumvolume);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Minimum Weight.
		@param minimumweight Minimum Weight	  */
	public void setminimumweight (BigDecimal minimumweight)
	{
		set_Value (COLUMNNAME_minimumweight, minimumweight);
	}

	/** Get Minimum Weight.
		@return Minimum Weight	  */
	public BigDecimal getminimumweight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_minimumweight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		if (Name == null)
			throw new IllegalArgumentException ("Name is mandatory.");

		if (Name.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			Name = Name.substring(0, 60);
		}
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set transportheight.
		@param transportheight transportheight	  */
	public void settransportheight (BigDecimal transportheight)
	{
		set_Value (COLUMNNAME_transportheight, transportheight);
	}

	/** Get transportheight.
		@return transportheight	  */
	public BigDecimal gettransportheight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_transportheight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set transportlength.
		@param transportlength transportlength	  */
	public void settransportlength (BigDecimal transportlength)
	{
		set_Value (COLUMNNAME_transportlength, transportlength);
	}

	/** Get transportlength.
		@return transportlength	  */
	public BigDecimal gettransportlength () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_transportlength);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set transportwidth.
		@param transportwidth transportwidth	  */
	public void settransportwidth (BigDecimal transportwidth)
	{
		set_Value (COLUMNNAME_transportwidth, transportwidth);
	}

	/** Get transportwidth.
		@return transportwidth	  */
	public BigDecimal gettransportwidth () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_transportwidth);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set unladenweight.
		@param unladenweight unladenweight	  */
	public void setunladenweight (BigDecimal unladenweight)
	{
		set_Value (COLUMNNAME_unladenweight, unladenweight);
	}

	/** Get unladenweight.
		@return unladenweight	  */
	public BigDecimal getunladenweight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_unladenweight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set uuid.
		@param uuid uuid	  */
	public void setuuid (String uuid)
	{

		if (uuid != null && uuid.length() > 36)
		{
			log.warning("Length > 36 - truncated");
			uuid = uuid.substring(0, 36);
		}
		set_Value (COLUMNNAME_uuid, uuid);
	}

	/** Get uuid.
		@return uuid	  */
	public String getuuid () 
	{
		return (String)get_Value(COLUMNNAME_uuid);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{

		if (Value != null && Value.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			Value = Value.substring(0, 60);
		}
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/** Set Vehicle Status.
		@param vehiclestatus Vehicle Status	  */
	public void setvehiclestatus (String vehiclestatus)
	{
		if (vehiclestatus == null)
			throw new IllegalArgumentException ("vehiclestatus is mandatory.");

		if (vehiclestatus.length() > 3)
		{
			log.warning("Length > 3 - truncated");
			vehiclestatus = vehiclestatus.substring(0, 3);
		}
		set_Value (COLUMNNAME_vehiclestatus, vehiclestatus);
	}

	/** Get Vehicle Status.
		@return Vehicle Status	  */
	public String getvehiclestatus () 
	{
		return (String)get_Value(COLUMNNAME_vehiclestatus);
	}

	/** Set Volume.
		@param Volume 
		Volume of a product
	  */
	public void setVolume (BigDecimal Volume)
	{
		set_Value (COLUMNNAME_Volume, Volume);
	}

	/** Get Volume.
		@return Volume of a product
	  */
	public BigDecimal getVolume () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Volume);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Volume_UOM_ID AD_Reference_ID=114 */
	public static final int VOLUME_UOM_ID_AD_Reference_ID=114;
	/** Set Volume Unit of Measure.
		@param Volume_UOM_ID Volume Unit of Measure	  */
	public void setVolume_UOM_ID (int Volume_UOM_ID)
	{
		if (Volume_UOM_ID < 1)
			 throw new IllegalArgumentException ("Volume_UOM_ID is mandatory.");
		set_Value (COLUMNNAME_Volume_UOM_ID, Integer.valueOf(Volume_UOM_ID));
	}

	/** Get Volume Unit of Measure.
		@return Volume Unit of Measure	  */
	public int getVolume_UOM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Volume_UOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Weight.
		@param Weight 
		Weight of a product
	  */
	public void setWeight (BigDecimal Weight)
	{
		set_Value (COLUMNNAME_Weight, Weight);
	}

	/** Get Weight.
		@return Weight of a product
	  */
	public BigDecimal getWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Weight_UOM_ID AD_Reference_ID=114 */
	public static final int WEIGHT_UOM_ID_AD_Reference_ID=114;
	/** Set Weight Unit of Measure.
		@param Weight_UOM_ID Weight Unit of Measure	  */
	public void setWeight_UOM_ID (int Weight_UOM_ID)
	{
		if (Weight_UOM_ID < 1)
			 throw new IllegalArgumentException ("Weight_UOM_ID is mandatory.");
		set_Value (COLUMNNAME_Weight_UOM_ID, Integer.valueOf(Weight_UOM_ID));
	}

	/** Get Weight Unit of Measure.
		@return Weight Unit of Measure	  */
	public int getWeight_UOM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Weight_UOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}
