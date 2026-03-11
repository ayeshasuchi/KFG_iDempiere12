/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_ICLicense
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_ICLicense extends PO implements I_T_ICLicense, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230426L;

    /** Standard Constructor */
    public X_T_ICLicense (Properties ctx, int T_ICLicense_ID, String trxName)
    {
      super (ctx, T_ICLicense_ID, trxName);
      /** if (T_ICLicense_ID == 0)
        {
			setT_ICLicense_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ICLicense (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ICLicense[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Description.
		@param Description 
		Optional short description of the record
	  */
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set Expired Date.
		@param expired_date Expired Date	  */
	public void setexpired_date (Timestamp expired_date)
	{
		set_Value (COLUMNNAME_expired_date, expired_date);
	}

	/** Get Expired Date.
		@return Expired Date	  */
	public Timestamp getexpired_date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_expired_date);
	}

	/** Trade License = Trade License */
	public static final String LICENSE_NAME_TradeLicense = "Trade License";
	/** Fire License = Fire License */
	public static final String LICENSE_NAME_FireLicense = "Fire License";
	/** Tax of Union Parisad & Holding Tax = Tax of Union Parisad & Holding Tax */
	public static final String LICENSE_NAME_TaxOfUnionParisadHoldingTax = "Tax of Union Parisad & Holding Tax";
	/** Factory & Establishment License = Factory & Establishment License */
	public static final String LICENSE_NAME_FactoryEstablishmentLicense = "Factory & Establishment License";
	/** Land Tax = Land Tax */
	public static final String LICENSE_NAME_LandTax = "Land Tax";
	/** B. Energy Regulatory commission Certificate = B. Energy Regulatory commission Certificate */
	public static final String LICENSE_NAME_BEnergyRegulatoryCommissionCertificate = "B. Energy Regulatory commission Certificate";
	/** Import Registration Certificate  = Import Registration Certificate */
	public static final String LICENSE_NAME_ImportRegistrationCertificate = "Import Registration Certificate";
	/** Environment License (Factory)  = Environment License (Factory) */
	public static final String LICENSE_NAME_EnvironmentLicenseFactory = "Environment License (Factory)";
	/** Environment License (Captive) = Environment License (Captive) */
	public static final String LICENSE_NAME_EnvironmentLicenseCaptive = "Environment License (Captive)";
	/** Electric Earthing and Wiring License = Electric Earthing and Wiring License */
	public static final String LICENSE_NAME_ElectricEarthingAndWiringLicense = "Electric Earthing and Wiring License";
	/** Drinking water test report = Drinking water test report */
	public static final String LICENSE_NAME_DrinkingWaterTestReport = "Drinking water test report";
	/** Food Safety Certificate = Food Safety Certificate */
	public static final String LICENSE_NAME_FoodSafetyCertificate = "Food Safety Certificate";
	/** Krishi Biponon Adhidoptor = Krishi Biponon Adhidoptor */
	public static final String LICENSE_NAME_KrishiBipononAdhidoptor = "Krishi Biponon Adhidoptor";
	/** License of Livestock  = License of Livestock  */
	public static final String LICENSE_NAME_LicenseOfLivestock = "License of Livestock ";
	/** BIDA License = BIDA License */
	public static final String LICENSE_NAME_BIDALicense = "BIDA License";
	/** Trade License (Feed Storage) = Trade License (Feed Storage) */
	public static final String LICENSE_NAME_TradeLicenseFeedStorage = "Trade License (Feed Storage)";
	/** Boiler License = Boiler License */
	public static final String LICENSE_NAME_BoilerLicense = "Boiler License";
	/** Environment License (Factory) For Captive – 22-70938 = Environment License (Factory) For Captive – 22-70938 */
	public static final String LICENSE_NAME_EnvironmentLicenseFactoryForCaptive22_70938 = "Environment License (Factory) For Captive – 22-70938";
	/** Environment License (Factory) For Poultry feed Manufacturing = Environment License (Factory) For Poultry feed Manufacturing */
	public static final String LICENSE_NAME_EnvironmentLicenseFactoryForPoultryFeedManufacturing = "Environment License (Factory) For Poultry feed Manufacturing";
	/** Fish feed license (Category – 1 & 2)  = Fish feed license (Category – 1 & 2)  */
	public static final String LICENSE_NAME_FishFeedLicenseCategory12 = "Fish feed license (Category – 1 & 2) ";
	/** BSTI – Certification Mark (CM) License = BSTI – Certification Mark (CM) License */
	public static final String LICENSE_NAME_BSTICertificationMarkCMLicense = "BSTI – Certification Mark (CM) License";
	/** Yearly Weighing scale verification-2022  by BSTI = Yearly Weighing scale verification-2022  by BSTI */
	public static final String LICENSE_NAME_YearlyWeighingScaleVerification_2022ByBSTI = "Yearly Weighing scale verification-2022  by BSTI";
	/** Air Test = Air Test */
	public static final String LICENSE_NAME_AirTest = "Air Test";
	/** Set License Name.
		@param license_name License Name	  */
	public void setlicense_name (String license_name)
	{

		set_Value (COLUMNNAME_license_name, license_name);
	}

	/** Get License Name.
		@return License Name	  */
	public String getlicense_name () 
	{
		return (String)get_Value(COLUMNNAME_license_name);
	}

	/** Set License Number.
		@param license_number License Number	  */
	public void setlicense_number (String license_number)
	{
		set_Value (COLUMNNAME_license_number, license_number);
	}

	/** Get License Number.
		@return License Number	  */
	public String getlicense_number () 
	{
		return (String)get_Value(COLUMNNAME_license_number);
	}

	/** Set License Renewal Date.
		@param license_renewaldate License Renewal Date	  */
	public void setlicense_renewaldate (Timestamp license_renewaldate)
	{
		set_Value (COLUMNNAME_license_renewaldate, license_renewaldate);
	}

	/** Get License Renewal Date.
		@return License Renewal Date	  */
	public Timestamp getlicense_renewaldate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_license_renewaldate);
	}

	/** No = N */
	public static final String LICENSE_YESNO_No = "N";
	/** Not Applicable = NA */
	public static final String LICENSE_YESNO_NotApplicable = "NA";
	/** Yes = Y */
	public static final String LICENSE_YESNO_Yes = "Y";
	/** On Process = OP */
	public static final String LICENSE_YESNO_OnProcess = "OP";
	/** Set License/Certificate.
		@param license_yesno License/Certificate	  */
	public void setlicense_yesno (String license_yesno)
	{

		set_Value (COLUMNNAME_license_yesno, license_yesno);
	}

	/** Get License/Certificate.
		@return License/Certificate	  */
	public String getlicense_yesno () 
	{
		return (String)get_Value(COLUMNNAME_license_yesno);
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

	/** Farm/Compost Plant = Farm */
	public static final String ORGTYPE_FarmCompostPlant = "Farm";
	/** Feed Mill = Feed */
	public static final String ORGTYPE_FeedMill = "Feed";
	/** Hatchery = Hatchery */
	public static final String ORGTYPE_Hatchery = "Hatchery";
	/** Kazi Food Industries Ltd. = KFIL */
	public static final String ORGTYPE_KaziFoodIndustriesLtd = "KFIL";
	/** Kazi Media Ltd. = KML */
	public static final String ORGTYPE_KaziMediaLtd = "KML";
	/** Set OrgType.
		@param OrgType OrgType	  */
	public void setOrgType (String OrgType)
	{

		set_Value (COLUMNNAME_OrgType, OrgType);
	}

	/** Get OrgType.
		@return OrgType	  */
	public String getOrgType () 
	{
		return (String)get_Value(COLUMNNAME_OrgType);
	}

	public I_T_ICGeneral getT_ICGeneral() throws RuntimeException
    {
		return (I_T_ICGeneral)MTable.get(getCtx(), I_T_ICGeneral.Table_Name)
			.getPO(getT_ICGeneral_ID(), get_TrxName());	}

	/** Set t_ICGeneral.
		@param T_ICGeneral_ID t_ICGeneral	  */
	public void setT_ICGeneral_ID (int T_ICGeneral_ID)
	{
		if (T_ICGeneral_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICGeneral_ID, Integer.valueOf(T_ICGeneral_ID));
	}

	/** Get t_ICGeneral.
		@return t_ICGeneral	  */
	public int getT_ICGeneral_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICGeneral_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ICLicense.
		@param T_ICLicense_ID T_ICLicense	  */
	public void setT_ICLicense_ID (int T_ICLicense_ID)
	{
		if (T_ICLicense_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_ICLicense_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_ICLicense_ID, Integer.valueOf(T_ICLicense_ID));
	}

	/** Get T_ICLicense.
		@return T_ICLicense	  */
	public int getT_ICLicense_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ICLicense_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_ICLicense_UU.
		@param T_ICLicense_UU T_ICLicense_UU	  */
	public void setT_ICLicense_UU (String T_ICLicense_UU)
	{
		set_Value (COLUMNNAME_T_ICLicense_UU, T_ICLicense_UU);
	}

	/** Get T_ICLicense_UU.
		@return T_ICLicense_UU	  */
	public String getT_ICLicense_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_ICLicense_UU);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
}