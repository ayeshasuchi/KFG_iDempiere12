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
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.*;

/** Generated Model for T_SupervisorAssignment
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_SupervisorAssignment extends PO implements I_T_SupervisorAssignment, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_SupervisorAssignment (Properties ctx, int T_SupervisorAssignment_ID, String trxName)
    {
      super (ctx, T_SupervisorAssignment_ID, trxName);
      /** if (T_SupervisorAssignment_ID == 0)
        {
			setT_SupervisorAssignment_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_SupervisorAssignment (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_SupervisorAssignment[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public I_C_Period getC_Period() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_Period.Table_Name);
        I_C_Period result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_Period)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_Period_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Period.
		@param C_Period_ID 
		Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1) 
			set_Value (COLUMNNAME_C_Period_ID, null);
		else 
			set_Value (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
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

	/** FishCSO_ID AD_Reference_ID=252 */
	public static final int FISHCSO_ID_AD_Reference_ID=252;
	/** Set FishCSO_ID.
		@param FishCSO_ID FishCSO_ID	  */
	public void setFishCSO_ID (int FishCSO_ID)
	{
		if (FishCSO_ID < 1) 
			set_Value (COLUMNNAME_FishCSO_ID, null);
		else 
			set_Value (COLUMNNAME_FishCSO_ID, Integer.valueOf(FishCSO_ID));
	}

	/** Get FishCSO_ID.
		@return FishCSO_ID	  */
	public int getFishCSO_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_FishCSO_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** smFishCSO_ID AD_Reference_ID=252 */
	public static final int smFISHCSO_ID_AD_Reference_ID=252;
	/** Set FishCSO_ID.
		@param FishCSO_ID FishCSO_ID	  */
	public void setsmFishCSO_ID (int smFishCSO_ID)
	{
		if (smFishCSO_ID < 1) 
			set_Value (COLUMNNAME_smFishCSO_ID, null);
		else 
			set_Value (COLUMNNAME_smFishCSO_ID, Integer.valueOf(smFishCSO_ID));
	}

	/** Get FishCSO_ID.
		@return FishCSO_ID	  */
	public int getsmFishCSO_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_smFishCSO_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** GM_ID AD_Reference_ID=252 */
	public static final int GM_ID_AD_Reference_ID=252;
	/** Set GM_ID.
		@param GM_ID GM_ID	  */
	public void setGM_ID (int GM_ID)
	{
		if (GM_ID < 1) 
			set_Value (COLUMNNAME_GM_ID, null);
		else 
			set_Value (COLUMNNAME_GM_ID, Integer.valueOf(GM_ID));
	}

	/** Get GM_ID.
		@return GM_ID	  */
	public int getGM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_GM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** layerCSO_ID AD_Reference_ID=252 */
	public static final int LAYERCSO_ID_AD_Reference_ID=252;
	/** Set layerCSO_ID.
		@param layerCSO_ID layerCSO_ID	  */
	public void setlayerCSO_ID (int layerCSO_ID)
	{
		if (layerCSO_ID < 1) 
			set_Value (COLUMNNAME_layerCSO_ID, null);
		else 
			set_Value (COLUMNNAME_layerCSO_ID, Integer.valueOf(layerCSO_ID));
	}

	/** Get layerCSO_ID.
		@return layerCSO_ID	  */
	public int getlayerCSO_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_layerCSO_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** smLayerCSO_ID AD_Reference_ID=252 */
	public static final int smLAYERCSO_ID_AD_Reference_ID=252;
	/** Set smLayerCSO_ID.
		@param smLayerCSO_ID smLayerCSO_ID	  */
	public void setsmLayerCSO_ID (int smLayerCSO_ID)
	{
		if (smLayerCSO_ID < 1) 
			set_Value (COLUMNNAME_smLayerCSO_ID, null);
		else 
			set_Value (COLUMNNAME_smLayerCSO_ID, Integer.valueOf(smLayerCSO_ID));
	}

	/** Get smLayerCSO_ID.
		@return smLayerCSO_ID	  */
	public int getsmLayerCSO_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_smLayerCSO_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** region_ID AD_Reference_ID=179 */
	public static final int REGION_ID_AD_Reference_ID=179;
	/** Set Region.
		@param region_ID Region	  */
	public void setregion_ID (int region_ID)
	{
		if (region_ID < 1) 
			set_Value (COLUMNNAME_region_ID, null);
		else 
			set_Value (COLUMNNAME_region_ID, Integer.valueOf(region_ID));
	}

	/** Get Region.
		@return Region	  */
	public int getregion_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_region_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** RSM_ID AD_Reference_ID=252 */
	public static final int RSM_ID_AD_Reference_ID=252;
	/** Set RSM.
		@param RSM_ID RSM	  */
	public void setRSM_ID (int RSM_ID)
	{
		if (RSM_ID < 1) 
			set_Value (COLUMNNAME_RSM_ID, null);
		else 
			set_Value (COLUMNNAME_RSM_ID, Integer.valueOf(RSM_ID));
	}

	/** Get RSM.
		@return RSM	  */
	public int getRSM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_RSM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** SalesManager_ID AD_Reference_ID=252 */
	public static final int SALESMANAGER_ID_AD_Reference_ID=252;
	/** Set SalesManager.
		@param SalesManager_ID SalesManager	  */
	public void setSalesManager_ID (int SalesManager_ID)
	{
		if (SalesManager_ID < 1) 
			set_Value (COLUMNNAME_SalesManager_ID, null);
		else 
			set_Value (COLUMNNAME_SalesManager_ID, Integer.valueOf(SalesManager_ID));
	}

	/** Get SalesManager.
		@return SalesManager	  */
	public int getSalesManager_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_SalesManager_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** salesOffice_ID AD_Reference_ID=1000053 */
	public static final int SALESOFFICE_ID_AD_Reference_ID=1000053;
	/** Set Region / Sales Office.
		@param salesOffice_ID Region / Sales Office	  */
	public void setsalesOffice_ID (int salesOffice_ID)
	{
		if (salesOffice_ID < 1) 
			set_Value (COLUMNNAME_salesOffice_ID, null);
		else 
			set_Value (COLUMNNAME_salesOffice_ID, Integer.valueOf(salesOffice_ID));
	}

	/** Get Region / Sales Office.
		@return Region / Sales Office	  */
	public int getsalesOffice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_salesOffice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** territory_ID AD_Reference_ID=144 */
	public static final int TERRITORY_ID_AD_Reference_ID=144;
	/** Set Territory.
		@param territory_ID Territory	  */
	public void setterritory_ID (int territory_ID)
	{
		if (territory_ID < 1) 
			set_Value (COLUMNNAME_territory_ID, null);
		else 
			set_Value (COLUMNNAME_territory_ID, Integer.valueOf(territory_ID));
	}

	/** Get Territory.
		@return Territory	  */
	public int getterritory_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_territory_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** terrOfficer_ID AD_Reference_ID=252 */
	public static final int TERROFFICER_ID_AD_Reference_ID=252;
	/** Set Territory Officer.
		@param terrOfficer_ID Territory Officer	  */
	public void setterrOfficer_ID (int terrOfficer_ID)
	{
		if (terrOfficer_ID < 1) 
			set_Value (COLUMNNAME_terrOfficer_ID, null);
		else 
			set_Value (COLUMNNAME_terrOfficer_ID, Integer.valueOf(terrOfficer_ID));
	}

	/** Get Territory Officer.
		@return Territory Officer	  */
	public int getterrOfficer_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_terrOfficer_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_SupervisorAssignment.
		@param T_SupervisorAssignment_ID T_SupervisorAssignment	  */
	public void setT_SupervisorAssignment_ID (int T_SupervisorAssignment_ID)
	{
		if (T_SupervisorAssignment_ID < 1)
			 throw new IllegalArgumentException ("T_SupervisorAssignment_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_SupervisorAssignment_ID, Integer.valueOf(T_SupervisorAssignment_ID));
	}

	/** Get T_SupervisorAssignment.
		@return T_SupervisorAssignment	  */
	public int getT_SupervisorAssignment_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_SupervisorAssignment_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		if (Value == null)
			throw new IllegalArgumentException ("Value is mandatory.");

		if (Value.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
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
	
	/** gmFishCSO_ID AD_Reference_ID=252 */
	public static final int GMFISHCSO_ID_AD_Reference_ID=252;
	/** Set gmFishCSO_ID.
		@param gmFishCSO_ID gmFishCSO_ID	  */
	public void setgmFishCSO_ID (int gmFishCSO_ID)
	{
		if (gmFishCSO_ID < 1) 
			set_Value (COLUMNNAME_gmFishCSO_ID, null);
		else 
			set_Value (COLUMNNAME_gmFishCSO_ID, Integer.valueOf(gmFishCSO_ID));
	}

	/** Get gmFishCSO_ID.
		@return gmFishCSO_ID	  */
	public int getgmFishCSO_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_gmFishCSO_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** gmLayerCSO_ID AD_Reference_ID=252 */
	public static final int GMLAYERCSO_ID_AD_Reference_ID=252;
	/** Set gmLayerCSO_ID.
		@param gmLayerCSO_ID gmLayerCSO_ID	  */
	public void setgmLayerCSO_ID (int gmLayerCSO_ID)
	{
		if (gmLayerCSO_ID < 1) 
			set_Value (COLUMNNAME_gmLayerCSO_ID, null);
		else 
			set_Value (COLUMNNAME_gmLayerCSO_ID, Integer.valueOf(gmLayerCSO_ID));
	}

	/** Get gmLayerCSO_ID.
		@return gmLayerCSO_ID	  */
	public int getgmLayerCSO_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_gmLayerCSO_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//2025-05-21 added by shanzida
	
	/** CattleCSO_ID AD_Reference_ID=252 */
	public static final int CattleCSO_ID_AD_Reference_ID=252;
	/** Set CattleCSO_ID.
		@param CattleCSO_ID FishCSO_ID	  */
	public void setCattleCSO_ID (int CattleCSO_ID)
	{
		if (CattleCSO_ID < 1) 
			set_Value (COLUMNNAME_CattleCSO_ID, null);
		else 
			set_Value (COLUMNNAME_CattleCSO_ID, Integer.valueOf(CattleCSO_ID));
	}

	/** Get CattleCSO_ID.
		@return CattleCSO_ID	  */
	public int getCattleCSO_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_CattleCSO_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** smCattleCSO_ID AD_Reference_ID=252 */
	public static final int smCattleCSO_ID_AD_Reference_ID=252;
	/** Set CattleCSO_ID.
		@param CattleCSO_ID CattleCSO_ID	  */
	public void setsmCattleCSO_ID (int smCattleCSO_ID)
	{
		if (smCattleCSO_ID < 1) 
			set_Value (COLUMNNAME_smCattleCSO_ID, null);
		else 
			set_Value (COLUMNNAME_smCattleCSO_ID, Integer.valueOf(smCattleCSO_ID));
	}

	/** Get CattleCSO_ID.
		@return CattleCSO_ID	  */
	public int getsmCattleCSO_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_smCattleCSO_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** gmCattleCSO_ID AD_Reference_ID=252 */
	public static final int GMCattleCSO_ID_AD_Reference_ID=252;
	/** Set gmCattleCSO_ID.
		@param gmCattleCSO_ID gmCattleCSO_ID	  */
	public void setgmCattleCSO_ID (int gmCattleCSO_ID)
	{
		if (gmCattleCSO_ID < 1) 
			set_Value (COLUMNNAME_gmCattleCSO_ID, null);
		else 
			set_Value (COLUMNNAME_gmCattleCSO_ID, Integer.valueOf(gmCattleCSO_ID));
	}

	/** Get gmCattleCSO_ID.
		@return gmCattleCSO_ID	  */
	public int getgmCattleCSO_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_gmCattleCSO_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

}