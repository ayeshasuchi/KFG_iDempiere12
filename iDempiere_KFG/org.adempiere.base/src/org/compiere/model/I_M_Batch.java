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
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.compiere.model.MTable;
import org.compiere.util.KeyNamePair;

/** Generated Interface for M_Batch
 *  @author iDempiere (generated) 
 *  @version Release 7.1
 */
public interface I_M_Batch 
{

    /** TableName=M_Batch */
    public static final String Table_Name = "M_Batch";

    /** AD_Table_ID=1000276 */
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

    /** Column name District */
    public static final String COLUMNNAME_District = "District";

	/** Set District	  */
	public void setDistrict (String District);

	/** Get District	  */
	public String getDistrict();

    /** Column name EndDate */
    public static final String COLUMNNAME_EndDate = "EndDate";

	/** Set End Date.
	  * Last effective date (inclusive)
	  */
	public void setEndDate (Timestamp EndDate);

	/** Get End Date.
	  * Last effective date (inclusive)
	  */
	public Timestamp getEndDate();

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

    /** Column name IsClosed */
    public static final String COLUMNNAME_IsClosed = "IsClosed";

	/** Set Closed Status.
	  * The status is closed
	  */
	public void setIsClosed (boolean IsClosed);

	/** Get Closed Status.
	  * The status is closed
	  */
	public boolean isClosed();

    /** Column name Line */
    public static final String COLUMNNAME_Line = "Line";

	/** Set Line No.
	  * Unique line for this document
	  */
	public void setLine (String Line);

	/** Get Line No.
	  * Unique line for this document
	  */
	public String getLine();

    /** Column name M_Batch_ID */
    public static final String COLUMNNAME_M_Batch_ID = "M_Batch_ID";

	/** Set M_Batch	  */
	public void setM_Batch_ID (int M_Batch_ID);

	/** Get M_Batch	  */
	public int getM_Batch_ID();

    /** Column name M_Batch_UU */
    public static final String COLUMNNAME_M_Batch_UU = "M_Batch_UU";

	/** Set M_Batch_UU	  */
	public void setM_Batch_UU (String M_Batch_UU);

	/** Get M_Batch_UU	  */
	public String getM_Batch_UU();

    /** Column name StartDate */
    public static final String COLUMNNAME_StartDate = "StartDate";

	/** Set Start Date.
	  * First effective day (inclusive)
	  */
	public void setStartDate (Timestamp StartDate);

	/** Get Start Date.
	  * First effective day (inclusive)
	  */
	public Timestamp getStartDate();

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
	
	//= /** Column name M_Product_ID */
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

    /** Column name Qty */
    public static final String COLUMNNAME_Qty = "Qty";

	/** Set Quantity.
	  * Quantity
	  */
	public void setQty (BigDecimal Qty);

	/** Get Quantity.
	  * Quantity
	  */
	public BigDecimal getQty();
	
	
	//=======for gc
	
	public static final String COLUMNNAME_perKG = "perKG";
	public void setperKG (BigDecimal perKG);
	public BigDecimal getperKG();
	
    /** Column name TotalAmt */
    public static final String COLUMNNAME_TotalAmt = "TotalAmt";

	/** Set Total Amount.
	  * Total Amount
	  */
	public void setTotalAmt (BigDecimal TotalAmt);

	/** Get Total Amount.
	  * Total Amount
	  */
	public BigDecimal getTotalAmt();

	   /** Column name StdGCCharge */
    public static final String COLUMNNAME_StdGCCharge = "StdGCCharge";

	/** Set StdGCCharge	  */
	public void setStdGCCharge (BigDecimal StdGCCharge);

	/** Get StdGCCharge	  */
	public BigDecimal getStdGCCharge();

    /** Column name StdGCCost */
    public static final String COLUMNNAME_StdGCCost = "StdGCCost";

	/** Set StdGCCost	  */
	public void setStdGCCost (BigDecimal StdGCCost);

	/** Get StdGCCost	  */
	public BigDecimal getStdGCCost();
	
	   /** Column name penalty1 */
    public static final String COLUMNNAME_penalty1 = "penalty1";

	/** Set penalty1	  */
	public void setpenalty1 (BigDecimal penalty1);

	/** Get penalty1	  */
	public BigDecimal getpenalty1();

    /** Column name penalty2 */
    public static final String COLUMNNAME_penalty2 = "penalty2";

	/** Set penalty2	  */
	public void setpenalty2 (BigDecimal penalty2);

	/** Get penalty2	  */
	public BigDecimal getpenalty2();

    /** Column name penalty3 */
    public static final String COLUMNNAME_penalty3 = "penalty3";

	/** Set penalty3	  */
	public void setpenalty3 (BigDecimal penalty3);

	/** Get penalty3	  */
	public BigDecimal getpenalty3();
    /** Column name reward1 */
    public static final String COLUMNNAME_reward1 = "reward1";

	/** Set reward1	  */
	public void setreward1 (BigDecimal reward1);

	/** Get reward1	  */
	public BigDecimal getreward1();

    /** Column name reward2 */
    public static final String COLUMNNAME_reward2 = "reward2";

	/** Set reward2	  */
	public void setreward2 (BigDecimal reward2);

	/** Get reward2	  */
	public BigDecimal getreward2();

    /** Column name reward3 */
    public static final String COLUMNNAME_reward3 = "reward3";

	/** Set reward3	  */
	public void setreward3 (BigDecimal reward3);

	/** Get reward3	  */
	public BigDecimal getreward3();

    /** Column name reward4 */
    public static final String COLUMNNAME_reward4 = "reward4";

	/** Set reward4	  */
	public void setreward4 (BigDecimal reward4);

	/** Get reward4	  */
	public BigDecimal getreward4();

    /** Column name BPCode */
    public static final String COLUMNNAME_BPCode = "BPCode";

	/** Set BP Code	  */
	public void setBPCode (String BPCode);

	/** Get BP Code	  */
	public String getBPCode();

	
    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();
	
	   /** Column name Branch */
    public static final String COLUMNNAME_Branch = "Branch";

	/** Set Branch Name.
	  * Bank Branch Name
	  */
	public void setBranch (String Branch);

	/** Get Branch Name.
	  * Bank Branch Name
	  */
	public String getBranch();
	
	   /** Column name ChickRate */
    public static final String COLUMNNAME_ChickRate = "ChickRate";

	/** Set Chick Rate	  */
	public void setChickRate (BigDecimal ChickRate);

	/** Get Chick Rate	  */
	public BigDecimal getChickRate();
	
	   /** Column name FeedRate */
    public static final String COLUMNNAME_FeedRate = "FeedRate";

	/** Set Feed Rate	  */
	public void setFeedRate (BigDecimal FeedRate);

	/** Get Feed Rate	  */
	public BigDecimal getFeedRate();
	
	//=========
	   /** Column name BatchProductionCostPerKG */
    public static final String COLUMNNAME_BatchProductionCostPerKG = "BatchProductionCostPerKG";

	/** Set Batch Production Cost Per KG	  */
	public void setBatchProductionCostPerKG (BigDecimal BatchProductionCostPerKG);

	/** Get Batch Production Cost Per KG	  */
	public BigDecimal getBatchProductionCostPerKG();
	

    /** Column name BranchWiseAvgPCPerKG */
    public static final String COLUMNNAME_BranchWiseAvgPCPerKG = "BranchWiseAvgPCPerKG";

	/** Set BranchWise Production Cost Per KG Avg	  */
	public void setBranchWiseAvgPCPerKG (BigDecimal BranchWiseAvgPCPerKG);

	/** Get BranchWise Production Cost Per KG Avg	  */
	public BigDecimal getBranchWiseAvgPCPerKG();
	
    /** Column name Grade */
    public static final String COLUMNNAME_Grade = "Grade";

	/** Set Grade	  */
	public void setGrade (String Grade);

	/** Get Grade	  */
	public String getGrade();

	
	/*
	 * 06 Nov 2023
	 */
    /** Column name Day */
    public static final String COLUMNNAME_Day = "Day";

	/** Set Day	  */
	public void setDay (int Day);

	/** Get Day	  */
	public int getDay();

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
	
    /** Column name T_CBF_Shed_ID */
    public static final String COLUMNNAME_T_CBF_Shed_ID = "T_CBF_Shed_ID";

	/** Set T_CBF_Shed	  */
	public void setT_CBF_Shed_ID (int T_CBF_Shed_ID);

	/** Get T_CBF_Shed	  */
	public int getT_CBF_Shed_ID();
	

	/** Column name DateRequired */
	public static final String COLUMNNAME_DateRequired = "DateRequired";

	/**
	 * Set Date Required. Date when required
	 */
	public void setDateRequired(Timestamp DateRequired);

	/**
	 * Get Date Required. Date when required
	 */
	public Timestamp getDateRequired();
	
	

    /** Column name IsFinisherFeed */
    public static final String COLUMNNAME_IsFinisherFeed = "IsFinisherFeed";

	/** Set IsFinisherFeed	  */
	public void setIsFinisherFeed (boolean IsFinisherFeed);

	/** Get IsFinisherFeed	  */
	public boolean isFinisherFeed();

    /** Column name IsGrowerFeed */
    public static final String COLUMNNAME_IsGrowerFeed = "IsGrowerFeed";

	/** Set IsGrowerFeed	  */
	public void setIsGrowerFeed (boolean IsGrowerFeed);

	/** Get IsGrowerFeed	  */
	public boolean isGrowerFeed();

    /** Column name IsStarterFeed */
    public static final String COLUMNNAME_IsStarterFeed = "IsStarterFeed";

	/** Set IsStarterFeed	  */
	public void setIsStarterFeed (boolean IsStarterFeed);

	/** Get IsStarterFeed	  */
	public boolean isStarterFeed();
	//end
	
	/*
	 * 18 dec 2023
	 */	
    public static final String COLUMNNAME_IsSaleAble = "IsSaleAble";
	public void setIsSaleAble (boolean IsSaleAble);
	public boolean IsSaleAble();
	//end

 public static final String COLUMNNAME_DateConfirm = "DateConfirm";
    public void setDateConfirm (Timestamp DateConfirm);
	public Timestamp getDateConfirm();
	//end
	
	public static final String COLUMNNAME_T_Vaccination_Map_ID = "T_Vaccination_Map_ID";
	public void setT_Vaccination_Map_ID (int T_Vaccination_Map_ID);
	public int getT_Vaccination_Map_ID();
	
	   /** Column name IsPreStarterFeed */
    public static final String COLUMNNAME_IsPreStarterFeed = "IsPreStarterFeed";

	/** Set IsPreStarterFeed	  */
	public void setIsPreStarterFeed (boolean IsPreStarterFeed);

	/** Get IsPreStarterFeed	  */
	public boolean isPreStarterFeed();
	//end

    /** Column name T_CBFFeedSchedule_ID */
    public static final String COLUMNNAME_T_CBFFeedSchedule_ID = "T_CBFFeedSchedule_ID";

	/** Set Feed Schedule	  */
	public void setT_CBFFeedSchedule_ID (int T_CBFFeedSchedule_ID);

	/** Get Feed Schedule	  */
	public int getT_CBFFeedSchedule_ID();
	//end @14jul2026@
}
