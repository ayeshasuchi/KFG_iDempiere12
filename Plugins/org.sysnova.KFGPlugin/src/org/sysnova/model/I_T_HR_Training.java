/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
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
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_HR_Training
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS
 */
public interface I_T_HR_Training 
{

    /** TableName=T_HR_Training */
    public static final String Table_Name = "T_HR_Training";

    /** AD_Table_ID=1000111 */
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

    /** Column name Status1 */
    public static final String COLUMNNAME_Status1 = "Status1";

	/** Set Status1	  */
	public void setStatus1 (String Status1);

	/** Get Status1	  */
	public String getStatus1();

    /** Column name Status2 */
    public static final String COLUMNNAME_Status2 = "Status2";

	/** Set Status2	  */
	public void setStatus2 (String Status2);

	/** Get Status2	  */
	public String getStatus2();

    /** Column name Status3 */
    public static final String COLUMNNAME_Status3 = "Status3";

	/** Set Status3	  */
	public void setStatus3 (String Status3);

	/** Get Status3	  */
	public String getStatus3();

    /** Column name Status4 */
    public static final String COLUMNNAME_Status4 = "Status4";

	/** Set Status4	  */
	public void setStatus4 (String Status4);

	/** Get Status4	  */
	public String getStatus4();

    /** Column name T_HR_Training_ID */
    public static final String COLUMNNAME_T_HR_Training_ID = "T_HR_Training_ID";

	/** Set T_HR_Training	  */
	public void setT_HR_Training_ID (int T_HR_Training_ID);

	/** Get T_HR_Training	  */
	public int getT_HR_Training_ID();

    /** Column name T_KPIEmployee_ID */
    public static final String COLUMNNAME_T_KPIEmployee_ID = "T_KPIEmployee_ID";

	/** Set T_KPIEmployee	  */
	public void setT_KPIEmployee_ID (int T_KPIEmployee_ID);

	/** Get T_KPIEmployee	  */
	public int getT_KPIEmployee_ID();

    /** Column name TraingOther1 */
    public static final String COLUMNNAME_TraingOther1 = "TraingOther1";

	/** Set TraingOther1	  */
	public void setTraingOther1 (String TraingOther1);

	/** Get TraingOther1	  */
	public String getTraingOther1();

    /** Column name TraingOther2 */
    public static final String COLUMNNAME_TraingOther2 = "TraingOther2";

	/** Set TraingOther2	  */
	public void setTraingOther2 (String TraingOther2);

	/** Get TraingOther2	  */
	public String getTraingOther2();

    /** Column name TrainingNo1 */
    public static final String COLUMNNAME_TrainingNo1 = "TrainingNo1";

	/** Set Training 1	  */
	public void setTrainingNo1 (String TrainingNo1);

	/** Get Training 1	  */
	public String getTrainingNo1();

    /** Column name TrainingNo2 */
    public static final String COLUMNNAME_TrainingNo2 = "TrainingNo2";

	/** Set Training 2	  */
	public void setTrainingNo2 (String TrainingNo2);

	/** Get Training 2	  */
	public String getTrainingNo2();

    /** Column name TrainingNo3 */
    public static final String COLUMNNAME_TrainingNo3 = "TrainingNo3";

	/** Set Training 3	  */
	public void setTrainingNo3 (String TrainingNo3);

	/** Get Training 3	  */
	public String getTrainingNo3();

    /** Column name TrainingNo4 */
    public static final String COLUMNNAME_TrainingNo4 = "TrainingNo4";

	/** Set Training 4	  */
	public void setTrainingNo4 (String TrainingNo4);

	/** Get Training 4	  */
	public String getTrainingNo4();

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
}
