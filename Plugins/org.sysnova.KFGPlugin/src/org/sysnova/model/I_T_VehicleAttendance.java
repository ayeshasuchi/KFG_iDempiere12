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

/** Generated Interface for T_VehicleAttendance
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_T_VehicleAttendance 
{

    /** TableName=T_VehicleAttendance */
    public static final String Table_Name = "T_VehicleAttendance";

    /** AD_Table_ID=1000448 */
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

    /** Column name Dept */
    public static final String COLUMNNAME_Dept = "Dept";

	/** Set Dept	  */
	public void setDept (String Dept);

	/** Get Dept	  */
	public String getDept();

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

    /** Column name dt_date */
    public static final String COLUMNNAME_dt_date = "dt_date";

	/** Set dt_date	  */
	public void setdt_date (Timestamp dt_date);

	/** Get dt_date	  */
	public Timestamp getdt_date();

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

    /** Column name node_no */
    public static final String COLUMNNAME_node_no = "node_no";

	/** Set node_no	  */
	public void setnode_no (int node_no);

	/** Get node_no	  */
	public int getnode_no();

    /** Column name ReferenceNo */
    public static final String COLUMNNAME_ReferenceNo = "ReferenceNo";

	/** Set Reference No.
	  * Your customer or vendor number at the Business Partner's site
	  */
	public void setReferenceNo (String ReferenceNo);

	/** Get Reference No.
	  * Your customer or vendor number at the Business Partner's site
	  */
	public String getReferenceNo();

    /** Column name T_VehicleAttendance_ID */
    public static final String COLUMNNAME_T_VehicleAttendance_ID = "T_VehicleAttendance_ID";

	/** Set Vehicle Attendance	  */
	public void setT_VehicleAttendance_ID (int T_VehicleAttendance_ID);

	/** Get Vehicle Attendance	  */
	public int getT_VehicleAttendance_ID();

    /** Column name T_VehicleAttendance_UU */
    public static final String COLUMNNAME_T_VehicleAttendance_UU = "T_VehicleAttendance_UU";

	/** Set T_VehicleAttendance_UU	  */
	public void setT_VehicleAttendance_UU (String T_VehicleAttendance_UU);

	/** Get T_VehicleAttendance_UU	  */
	public String getT_VehicleAttendance_UU();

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

    /** Column name Vehicle_Reg_No */
    public static final String COLUMNNAME_Vehicle_Reg_No = "Vehicle_Reg_No";

	/** Set Vehicle_Reg_No	  */
	public void setVehicle_Reg_No (String Vehicle_Reg_No);

	/** Get Vehicle_Reg_No	  */
	public String getVehicle_Reg_No();

    /** Column name work_no */
    public static final String COLUMNNAME_work_no = "work_no";

	/** Set work_no	  */
	public void setwork_no (String work_no);

	/** Get work_no	  */
	public String getwork_no();
	

    /** Column name VehicleAttendanceTime */
    public static final String COLUMNNAME_VehicleAttendanceTime = "VehicleAttendanceTime";

	/** Set VehicleAttendanceTime	  */
	public void setVehicleAttendanceTime (int VehicleAttendanceTime);

	/** Get VehicleAttendanceTime	  */
	public int getVehicleAttendanceTime();
}
