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

/** Generated Interface for T_BP_Incentive
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_BP_Incentive 
{

    /** TableName=T_BP_Incentive */
    public static final String Table_Name = "T_BP_Incentive";

    /** AD_Table_ID=1000278 */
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

    /** Column name agingamt1 */
    public static final String COLUMNNAME_agingamt1 = "agingamt1";

	/** Set agingamt1	  */
	public void setagingamt1 (BigDecimal agingamt1);

	/** Get agingamt1	  */
	public BigDecimal getagingamt1();

    /** Column name agingamt2 */
    public static final String COLUMNNAME_agingamt2 = "agingamt2";

	/** Set agingamt2	  */
	public void setagingamt2 (BigDecimal agingamt2);

	/** Get agingamt2	  */
	public BigDecimal getagingamt2();

    /** Column name agingamt3 */
    public static final String COLUMNNAME_agingamt3 = "agingamt3";

	/** Set agingamt3	  */
	public void setagingamt3 (BigDecimal agingamt3);

	/** Get agingamt3	  */
	public BigDecimal getagingamt3();

    /** Column name agingamt4 */
    public static final String COLUMNNAME_agingamt4 = "agingamt4";

	/** Set agingamt4	  */
	public void setagingamt4 (BigDecimal agingamt4);

	/** Get agingamt4	  */
	public BigDecimal getagingamt4();

    /** Column name BAchqty */
    public static final String COLUMNNAME_BAchqty = "BAchqty";

	/** Set BAchqty	  */
	public void setBAchqty (BigDecimal BAchqty);

	/** Get BAchqty	  */
	public BigDecimal getBAchqty();

    /** Column name btargetqty */
    public static final String COLUMNNAME_btargetqty = "btargetqty";

	/** Set btargetqty	  */
	public void setbtargetqty (BigDecimal btargetqty);

	/** Get btargetqty	  */
	public BigDecimal getbtargetqty();

    /** Column name cattlefeedtarget */
    public static final String COLUMNNAME_cattlefeedtarget = "cattlefeedtarget";

	/** Set cattlefeedtarget	  */
	public void setcattlefeedtarget (BigDecimal cattlefeedtarget);

	/** Get cattlefeedtarget	  */
	public BigDecimal getcattlefeedtarget();

    /** Column name cattleLift */
    public static final String COLUMNNAME_cattleLift = "cattleLift";

	/** Set cattleLift	  */
	public void setcattleLift (BigDecimal cattleLift);

	/** Get cattleLift	  */
	public BigDecimal getcattleLift();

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

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException;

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

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException;

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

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

    /** Column name FAchqty */
    public static final String COLUMNNAME_FAchqty = "FAchqty";

	/** Set FAchqty	  */
	public void setFAchqty (BigDecimal FAchqty);

	/** Get FAchqty	  */
	public BigDecimal getFAchqty();

    /** Column name fishtargetqty */
    public static final String COLUMNNAME_fishtargetqty = "fishtargetqty";

	/** Set fishtargetqty	  */
	public void setfishtargetqty (BigDecimal fishtargetqty);

	/** Get fishtargetqty	  */
	public BigDecimal getfishtargetqty();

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

    /** Column name incentiveamt */
    public static final String COLUMNNAME_incentiveamt = "incentiveamt";

	/** Set incentiveamt	  */
	public void setincentiveamt (BigDecimal incentiveamt);

	/** Get incentiveamt	  */
	public BigDecimal getincentiveamt();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name LAchqty */
    public static final String COLUMNNAME_LAchqty = "LAchqty";

	/** Set LAchqty	  */
	public void setLAchqty (BigDecimal LAchqty);

	/** Get LAchqty	  */
	public BigDecimal getLAchqty();

    /** Column name layertargetqty */
    public static final String COLUMNNAME_layertargetqty = "layertargetqty";

	/** Set layertargetqty	  */
	public void setlayertargetqty (BigDecimal layertargetqty);

	/** Get layertargetqty	  */
	public BigDecimal getlayertargetqty();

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

    /** Column name T_BP_Incentive_ID */
    public static final String COLUMNNAME_T_BP_Incentive_ID = "T_BP_Incentive_ID";

	/** Set T_BP_Incentive	  */
	public void setT_BP_Incentive_ID (int T_BP_Incentive_ID);

	/** Get T_BP_Incentive	  */
	public int getT_BP_Incentive_ID();

    /** Column name T_BP_Incentive_UU */
    public static final String COLUMNNAME_T_BP_Incentive_UU = "T_BP_Incentive_UU";

	/** Set T_BP_Incentive_UU	  */
	public void setT_BP_Incentive_UU (String T_BP_Incentive_UU);

	/** Get T_BP_Incentive_UU	  */
	public String getT_BP_Incentive_UU();

    /** Column name Type */
    public static final String COLUMNNAME_Type = "Type";

	/** Set Type.
	  * Type of Validation (SQL, Java Script, Java Language)
	  */
	public void setType (String Type);

	/** Get Type.
	  * Type of Validation (SQL, Java Script, Java Language)
	  */
	public String getType();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();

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

    /** Column name withholdamt */
    public static final String COLUMNNAME_withholdamt = "withholdamt";

	/** Set withholdamt	  */
	public void setwithholdamt (BigDecimal withholdamt);

	/** Get withholdamt	  */
	public BigDecimal getwithholdamt();

    /** Column name withholdperc */
    public static final String COLUMNNAME_withholdperc = "withholdperc";

	/** Set withholdperc	  */
	public void setwithholdperc (BigDecimal withholdperc);

	/** Get withholdperc	  */
	public BigDecimal getwithholdperc();
}
