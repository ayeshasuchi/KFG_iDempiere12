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
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for sys_standardrate
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_sys_standardrate 
{

    /** TableName=sys_standardrate */
    public static final String Table_Name = "sys_standardrate";

    /** AD_Table_ID=1000313 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Client.
	  * Client/Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within client
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within client
	  */
	public int getAD_Org_ID();

    /** Column name ait_curr */
    public static final String COLUMNNAME_ait_curr = "ait_curr";

	/** Set ait_curr	  */
	public void setait_curr (BigDecimal ait_curr);

	/** Get ait_curr	  */
	public BigDecimal getait_curr();

    /** Column name ait_new */
    public static final String COLUMNNAME_ait_new = "ait_new";

	/** Set ait_new	  */
	public void setait_new (BigDecimal ait_new);

	/** Get ait_new	  */
	public BigDecimal getait_new();

    /** Column name amortization_curr */
    public static final String COLUMNNAME_amortization_curr = "amortization_curr";

	/** Set amortization_curr	  */
	public void setamortization_curr (BigDecimal amortization_curr);

	/** Get amortization_curr	  */
	public BigDecimal getamortization_curr();

    /** Column name amortization_new */
    public static final String COLUMNNAME_amortization_new = "amortization_new";

	/** Set amortization_new	  */
	public void setamortization_new (BigDecimal amortization_new);

	/** Get amortization_new	  */
	public BigDecimal getamortization_new();

    /** Column name assetvalue_curr */
    public static final String COLUMNNAME_assetvalue_curr = "assetvalue_curr";

	/** Set assetvalue_curr	  */
	public void setassetvalue_curr (BigDecimal assetvalue_curr);

	/** Get assetvalue_curr	  */
	public BigDecimal getassetvalue_curr();

    /** Column name assetvalue_new */
    public static final String COLUMNNAME_assetvalue_new = "assetvalue_new";

	/** Set assetvalue_new	  */
	public void setassetvalue_new (BigDecimal assetvalue_new);

	/** Get assetvalue_new	  */
	public BigDecimal getassetvalue_new();

    /** Column name BatchSize */
    public static final String COLUMNNAME_BatchSize = "BatchSize";

	/** Set Batch Size	  */
	public void setBatchSize (BigDecimal BatchSize);

	/** Get Batch Size	  */
	public BigDecimal getBatchSize();

    /** Column name burden_curr */
    public static final String COLUMNNAME_burden_curr = "burden_curr";

	/** Set burden_curr	  */
	public void setburden_curr (BigDecimal burden_curr);

	/** Get burden_curr	  */
	public BigDecimal getburden_curr();

    /** Column name burden_new */
    public static final String COLUMNNAME_burden_new = "burden_new";

	/** Set burden_new	  */
	public void setburden_new (BigDecimal burden_new);

	/** Get burden_new	  */
	public BigDecimal getburden_new();

    /** Column name clearing_curr */
    public static final String COLUMNNAME_clearing_curr = "clearing_curr";

	/** Set clearing_curr	  */
	public void setclearing_curr (BigDecimal clearing_curr);

	/** Get clearing_curr	  */
	public BigDecimal getclearing_curr();

    /** Column name clearing_new */
    public static final String COLUMNNAME_clearing_new = "clearing_new";

	/** Set clearing_new	  */
	public void setclearing_new (BigDecimal clearing_new);

	/** Get clearing_new	  */
	public BigDecimal getclearing_new();

    /** Column name DateAcct */
    public static final String COLUMNNAME_DateAcct = "DateAcct";

	/** Set Account Date.
	  * Accounting Date
	  */
	public void setDateAcct (Timestamp DateAcct);

	/** Get Account Date.
	  * Accounting Date
	  */
	public Timestamp getDateAcct();

    /** Column name duty_curr */
    public static final String COLUMNNAME_duty_curr = "duty_curr";

	/** Set duty_curr	  */
	public void setduty_curr (BigDecimal duty_curr);

	/** Get duty_curr	  */
	public BigDecimal getduty_curr();

    /** Column name duty_new */
    public static final String COLUMNNAME_duty_new = "duty_new";

	/** Set duty_new	  */
	public void setduty_new (BigDecimal duty_new);

	/** Get duty_new	  */
	public BigDecimal getduty_new();

    /** Column name factory_curr */
    public static final String COLUMNNAME_factory_curr = "factory_curr";

	/** Set factory_curr	  */
	public void setfactory_curr (BigDecimal factory_curr);

	/** Get factory_curr	  */
	public BigDecimal getfactory_curr();

    /** Column name factory_currll */
    public static final String COLUMNNAME_factory_currll = "factory_currll";

	/** Set factory_currll	  */
	public void setfactory_currll (BigDecimal factory_currll);

	/** Get factory_currll	  */
	public BigDecimal getfactory_currll();

    /** Column name factory_new */
    public static final String COLUMNNAME_factory_new = "factory_new";

	/** Set factory_new	  */
	public void setfactory_new (BigDecimal factory_new);

	/** Get factory_new	  */
	public BigDecimal getfactory_new();

    /** Column name factory_newll */
    public static final String COLUMNNAME_factory_newll = "factory_newll";

	/** Set factory_newll	  */
	public void setfactory_newll (BigDecimal factory_newll);

	/** Get factory_newll	  */
	public BigDecimal getfactory_newll();

    /** Column name financial_curr */
    public static final String COLUMNNAME_financial_curr = "financial_curr";

	/** Set financial_curr	  */
	public void setfinancial_curr (BigDecimal financial_curr);

	/** Get financial_curr	  */
	public BigDecimal getfinancial_curr();

    /** Column name financial_new */
    public static final String COLUMNNAME_financial_new = "financial_new";

	/** Set financial_new	  */
	public void setfinancial_new (BigDecimal financial_new);

	/** Get financial_new	  */
	public BigDecimal getfinancial_new();

    /** Column name freight_curr */
    public static final String COLUMNNAME_freight_curr = "freight_curr";

	/** Set freight_curr	  */
	public void setfreight_curr (BigDecimal freight_curr);

	/** Get freight_curr	  */
	public BigDecimal getfreight_curr();

    /** Column name freight_new */
    public static final String COLUMNNAME_freight_new = "freight_new";

	/** Set freight_new	  */
	public void setfreight_new (BigDecimal freight_new);

	/** Get freight_new	  */
	public BigDecimal getfreight_new();

    /** Column name id */
    public static final String COLUMNNAME_id = "id";

	/** Set id	  */
	public void setid (int id);

	/** Get id	  */
	public int getid();

    /** Column name insurance_curr */
    public static final String COLUMNNAME_insurance_curr = "insurance_curr";

	/** Set insurance_curr	  */
	public void setinsurance_curr (BigDecimal insurance_curr);

	/** Get insurance_curr	  */
	public BigDecimal getinsurance_curr();

    /** Column name insurance_new */
    public static final String COLUMNNAME_insurance_new = "insurance_new";

	/** Set insurance_new	  */
	public void setinsurance_new (BigDecimal insurance_new);

	/** Get insurance_new	  */
	public BigDecimal getinsurance_new();

    /** Column name material_curr */
    public static final String COLUMNNAME_material_curr = "material_curr";

	/** Set material_curr	  */
	public void setmaterial_curr (BigDecimal material_curr);

	/** Get material_curr	  */
	public BigDecimal getmaterial_curr();

    /** Column name material_currll */
    public static final String COLUMNNAME_material_currll = "material_currll";

	/** Set material_currll	  */
	public void setmaterial_currll (BigDecimal material_currll);

	/** Get material_currll	  */
	public BigDecimal getmaterial_currll();

    /** Column name material_new */
    public static final String COLUMNNAME_material_new = "material_new";

	/** Set material_new	  */
	public void setmaterial_new (BigDecimal material_new);

	/** Get material_new	  */
	public BigDecimal getmaterial_new();

    /** Column name material_newll */
    public static final String COLUMNNAME_material_newll = "material_newll";

	/** Set material_newll	  */
	public void setmaterial_newll (BigDecimal material_newll);

	/** Get material_newll	  */
	public BigDecimal getmaterial_newll();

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

	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException;

    /** Column name pcode */
    public static final String COLUMNNAME_pcode = "pcode";

	/** Set pcode	  */
	public void setpcode (String pcode);

	/** Get pcode	  */
	public String getpcode();

    /** Column name Processed */
    public static final String COLUMNNAME_Processed = "Processed";

	/** Set Processed.
	  * The document has been processed
	  */
	public void setProcessed (boolean Processed);

	/** Get Processed.
	  * The document has been processed
	  */
	public boolean isProcessed();

    /** Column name QtyOnHand */
    public static final String COLUMNNAME_QtyOnHand = "QtyOnHand";

	/** Set On Hand Quantity.
	  * On Hand Quantity
	  */
	public void setQtyOnHand (BigDecimal QtyOnHand);

	/** Get On Hand Quantity.
	  * On Hand Quantity
	  */
	public BigDecimal getQtyOnHand();

    /** Column name sys_standardrate_ID */
    public static final String COLUMNNAME_sys_standardrate_ID = "sys_standardrate_ID";

	/** Set sys_standardrate	  */
	public void setsys_standardrate_ID (int sys_standardrate_ID);

	/** Get sys_standardrate	  */
	public int getsys_standardrate_ID();

    /** Column name varianceamt */
    public static final String COLUMNNAME_varianceamt = "varianceamt";

	/** Set varianceamt	  */
	public void setvarianceamt (BigDecimal varianceamt);

	/** Get varianceamt	  */
	public BigDecimal getvarianceamt();

    /** Column name variancerate */
    public static final String COLUMNNAME_variancerate = "variancerate";

	/** Set variancerate	  */
	public void setvariancerate (BigDecimal variancerate);

	/** Get variancerate	  */
	public BigDecimal getvariancerate();
}
