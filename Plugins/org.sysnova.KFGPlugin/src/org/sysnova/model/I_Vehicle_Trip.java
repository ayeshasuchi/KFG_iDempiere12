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

/** Generated Interface for Vehicle_Trip
 *  @author Trifon Trifonov (generated) 
 *  @version Release 3.4.2s
 */
public interface I_Vehicle_Trip 
{

    /** TableName=Vehicle_Trip */
    public static final String Table_Name = "Vehicle_Trip";

    /** AD_Table_ID=1000094 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name ACFuel */
    public static final String COLUMNNAME_ACFuel = "ACFuel";

	/** Set ACFuel	  */
	public void setACFuel (BigDecimal ACFuel);

	/** Get ACFuel	  */
	public BigDecimal getACFuel();

    /** Column name C_BPartnerHelper_ID */
    public static final String COLUMNNAME_C_BPartnerHelper_ID = "C_BPartnerHelper_ID";

	/** Set C_BPartnerHelper_ID	  */
	public void setC_BPartnerHelper_ID (int C_BPartnerHelper_ID);

	/** Get C_BPartnerHelper_ID	  */
	public int getC_BPartnerHelper_ID();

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

    /** Column name DateFinish */
    public static final String COLUMNNAME_DateFinish = "DateFinish";

	/** Set Finish Date.
	  * Finish or (planned) completion date
	  */
	public void setDateFinish (Timestamp DateFinish);

	/** Get Finish Date.
	  * Finish or (planned) completion date
	  */
	public Timestamp getDateFinish();

    /** Column name DistanceCovered */
    public static final String COLUMNNAME_DistanceCovered = "DistanceCovered";

	/** Set DistanceCovered	  */
	public void setDistanceCovered (BigDecimal DistanceCovered);

	/** Get DistanceCovered	  */
	public BigDecimal getDistanceCovered();

    /** Column name dmgqty */
    public static final String COLUMNNAME_dmgqty = "dmgqty";

	/** Set dmgqty	  */
	public void setdmgqty (BigDecimal dmgqty);

	/** Get dmgqty	  */
	public BigDecimal getdmgqty();

    /** Column name dmgvalue */
    public static final String COLUMNNAME_dmgvalue = "dmgvalue";

	/** Set dmgvalue	  */
	public void setdmgvalue (String dmgvalue);

	/** Get dmgvalue	  */
	public String getdmgvalue();

    /** Column name DocStatus */
    public static final String COLUMNNAME_DocStatus = "DocStatus";

	/** Set Document Status.
	  * The current status of the document
	  */
	public void setDocStatus (String DocStatus);

	/** Get Document Status.
	  * The current status of the document
	  */
	public String getDocStatus();

    /** Column name edesc */
    public static final String COLUMNNAME_edesc = "edesc";

	/** Set edesc	  */
	public void setedesc (String edesc);

	/** Get edesc	  */
	public String getedesc();

    /** Column name efintnk */
    public static final String COLUMNNAME_efintnk = "efintnk";

	/** Set efintnk	  */
	public void setefintnk (BigDecimal efintnk);

	/** Get efintnk	  */
	public BigDecimal getefintnk();

    /** Column name eodmtr */
    public static final String COLUMNNAME_eodmtr = "eodmtr";

	/** Set eodmtr	  */
	public void seteodmtr (BigDecimal eodmtr);

	/** Get eodmtr	  */
	public BigDecimal geteodmtr();

    /** Column name fprchsd */
    public static final String COLUMNNAME_fprchsd = "fprchsd";

	/** Set fprchsd	  */
	public void setfprchsd (BigDecimal fprchsd);

	/** Get fprchsd	  */
	public BigDecimal getfprchsd();

    /** Column name From_location */
    public static final String COLUMNNAME_From_location = "From_location";

	/** Set From_location	  */
	public void setFrom_location (int From_location);

	/** Get From_location	  */
	public int getFrom_location();

    /** Column name Fuel_Allocated */
    public static final String COLUMNNAME_Fuel_Allocated = "Fuel_Allocated";

	/** Set Fuel_Allocated	  */
	public void setFuel_Allocated (BigDecimal Fuel_Allocated);

	/** Get Fuel_Allocated	  */
	public BigDecimal getFuel_Allocated();

    /** Column name Fuel_Required */
    public static final String COLUMNNAME_Fuel_Required = "Fuel_Required";

	/** Set Fuel_Required	  */
	public void setFuel_Required (BigDecimal Fuel_Required);

	/** Get Fuel_Required	  */
	public BigDecimal getFuel_Required();

    /** Column name HelperName */
    public static final String COLUMNNAME_HelperName = "HelperName";

	/** Set HelperName	  */
	public void setHelperName (String HelperName);

	/** Get HelperName	  */
	public String getHelperName();

    /** Column name MobilOK */
    public static final String COLUMNNAME_MobilOK = "MobilOK";

	/** Set MobilOK	  */
	public void setMobilOK (boolean MobilOK);

	/** Get MobilOK	  */
	public boolean isMobilOK();

    /** Column name process */
    public static final String COLUMNNAME_process = "process";

	/** Set process	  */
	public void setprocess (boolean process);

	/** Get process	  */
	public boolean isprocess();

    /** Column name sdesc */
    public static final String COLUMNNAME_sdesc = "sdesc";

	/** Set sdesc	  */
	public void setsdesc (String sdesc);

	/** Get sdesc	  */
	public String getsdesc();

    /** Column name sfintnk */
    public static final String COLUMNNAME_sfintnk = "sfintnk";

	/** Set sfintnk	  */
	public void setsfintnk (BigDecimal sfintnk);

	/** Get sfintnk	  */
	public BigDecimal getsfintnk();

    /** Column name sodmtr */
    public static final String COLUMNNAME_sodmtr = "sodmtr";

	/** Set sodmtr	  */
	public void setsodmtr (BigDecimal sodmtr);

	/** Get sodmtr	  */
	public BigDecimal getsodmtr();

    /** Column name tmpok */
    public static final String COLUMNNAME_tmpok = "tmpok";

	/** Set tmpok	  */
	public void settmpok (boolean tmpok);

	/** Get tmpok	  */
	public boolean istmpok();

    /** Column name To_Location */
    public static final String COLUMNNAME_To_Location = "To_Location";

	/** Set To_Location	  */
	public void setTo_Location (int To_Location);

	/** Get To_Location	  */
	public int getTo_Location();

    /** Column name trip */
    public static final String COLUMNNAME_trip = "trip";

	/** Set trip	  */
	public void settrip (BigDecimal trip);

	/** Get trip	  */
	public BigDecimal gettrip();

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

    /** Column name Vehicle_Info_ID */
    public static final String COLUMNNAME_Vehicle_Info_ID = "Vehicle_Info_ID";

	/** Set Vehicle_Info_ID	  */
	public void setVehicle_Info_ID (int Vehicle_Info_ID);

	/** Get Vehicle_Info_ID	  */
	public int getVehicle_Info_ID();

    /** Column name Vehicle_Trip_ID */
    public static final String COLUMNNAME_Vehicle_Trip_ID = "Vehicle_Trip_ID";

	/** Set Vehicle_Trip	  */
	public void setVehicle_Trip_ID (int Vehicle_Trip_ID);

	/** Get Vehicle_Trip	  */
	public int getVehicle_Trip_ID();

    /** Column name vehinsp */
    public static final String COLUMNNAME_vehinsp = "vehinsp";

	/** Set vehinsp	  */
	public void setvehinsp (String vehinsp);

	/** Get vehinsp	  */
	public String getvehinsp();

    /** Column name Void */
    public static final String COLUMNNAME_Void = "Void";

	/** Set Document Void.
	  * Document Void
	  */
	public void setVoid (String Void);

	/** Get Document Void.
	  * Document Void
	  */
	public String getVoid();
	
	/** Column name dmgqty */
    public static final String COLUMNNAME_Qty = "Qty";

	/** Set dmgqty	  */
	public void setQty (BigDecimal Qty);

	/** Get dmgqty	  */
	public BigDecimal getQty();
	
	public static final String COLUMNNAME_ProductName = "ProductName";

	/** Set HelperName	  */
	public void setProductName (String ProductName);

	/** Get HelperName	  */
	public String getProductName();
	
	public static final String COLUMNNAME_DistanceCoveredGPRS = "DistanceCoveredGPRS";

	/** Set DistanceCovered	  */
	public void setDistanceCoveredGPRS (BigDecimal DistanceCoveredGPRS);

	/** Get DistanceCovered	  */
	public BigDecimal getDistanceCoveredGPRS();
	
	/*
	 * 11sep2024
	 */

    /** Column name T_Allowance_Location_ID */
    public static final String COLUMNNAME_T_Allowance_Location_ID = "T_Allowance_Location_ID";

	/** Set T_Allowance_Location	  */
	public void setT_Allowance_Location_ID (int T_Allowance_Location_ID);

	/** Get T_Allowance_Location	  */
	public int getT_Allowance_Location_ID();

	public I_T_Allowance_Location getT_Allowance_Location() throws RuntimeException;
	
	//end
}
