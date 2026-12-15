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
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
import org.compiere.util.Env;

/** Generated Model for M_Batch
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_M_Batch extends PO implements I_M_Batch, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20201214L;

    /** Standard Constructor */
    public X_M_Batch (Properties ctx, int M_Batch_ID, String trxName)
    {
      super (ctx, M_Batch_ID, trxName);
      /** if (M_Batch_ID == 0)
        {
        } */
    }

    /** Load Constructor */
    public X_M_Batch (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_M_Batch[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
    {
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_Name)
			.getPO(getC_BPartner_ID(), get_TrxName());	}

	/** Set Business Partner .
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set District.
		@param District District	  */
	public void setDistrict (String District)
	{
		set_Value (COLUMNNAME_District, District);
	}

	/** Get District.
		@return District	  */
	public String getDistrict () 
	{
		return (String)get_Value(COLUMNNAME_District);
	}

	/** Set End Date.
		@param EndDate 
		Last effective date (inclusive)
	  */
	public void setEndDate (Timestamp EndDate)
	{
		set_Value (COLUMNNAME_EndDate, EndDate);
	}

	/** Get End Date.
		@return Last effective date (inclusive)
	  */
	public Timestamp getEndDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_EndDate);
	}

	/** Set Closed Status.
		@param IsClosed 
		The status is closed
	  */
	public void setIsClosed (boolean IsClosed)
	{
		set_Value (COLUMNNAME_IsClosed, Boolean.valueOf(IsClosed));
	}

	/** Get Closed Status.
		@return The status is closed
	  */
	public boolean isClosed () 
	{
		Object oo = get_Value(COLUMNNAME_IsClosed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Line No.
		@param Line 
		Unique line for this document
	  */
	public void setLine (String Line)
	{
		set_Value (COLUMNNAME_Line, Line);
	}

	/** Get Line No.
		@return Unique line for this document
	  */
	public String getLine () 
	{
		return (String)get_Value(COLUMNNAME_Line);
	}

	/** Set M_Batch.
		@param M_Batch_ID M_Batch	  */
	public void setM_Batch_ID (int M_Batch_ID)
	{
		if (M_Batch_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_Batch_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_Batch_ID, Integer.valueOf(M_Batch_ID));
	}

	/** Get M_Batch.
		@return M_Batch	  */
	public int getM_Batch_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Batch_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_Batch_UU.
		@param M_Batch_UU M_Batch_UU	  */
	public void setM_Batch_UU (String M_Batch_UU)
	{
		set_ValueNoCheck (COLUMNNAME_M_Batch_UU, M_Batch_UU);
	}

	/** Get M_Batch_UU.
		@return M_Batch_UU	  */
	public String getM_Batch_UU () 
	{
		return (String)get_Value(COLUMNNAME_M_Batch_UU);
	}

	/** Set Start Date.
		@param StartDate 
		First effective day (inclusive)
	  */
	public void setStartDate (Timestamp StartDate)
	{
		set_Value (COLUMNNAME_StartDate, StartDate);
	}

	/** Get Start Date.
		@return First effective day (inclusive)
	  */
	public Timestamp getStartDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_StartDate);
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
	//======
	public org.compiere.model.I_M_Product getM_Product() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product)MTable.get(getCtx(), org.compiere.model.I_M_Product.Table_Name)
			.getPO(getM_Product_ID(), get_TrxName());	}

	/** Set Product.
		@param M_Product_ID 
		Product, Service, Item
	  */
	public void setM_Product_ID (int M_Product_ID)
	{
		if (M_Product_ID < 1) 
			set_Value (COLUMNNAME_M_Product_ID, null);
		else 
			set_Value (COLUMNNAME_M_Product_ID, Integer.valueOf(M_Product_ID));
	}

	/** Get Product.
		@return Product, Service, Item
	  */
	public int getM_Product_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}


	/** Set Total Amount.
	@param TotalAmt 
	Total Amount
  */
	public void setTotalAmt (BigDecimal TotalAmt)
	{
		set_Value (COLUMNNAME_TotalAmt, TotalAmt);
	}
	
	/** Get Total Amount.
		@return Total Amount
	  */
	public BigDecimal getTotalAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	

	/** Set StdGCCharge.
		@param StdGCCharge StdGCCharge	  */
	public void setStdGCCharge (BigDecimal StdGCCharge)
	{
		set_Value (COLUMNNAME_StdGCCharge, StdGCCharge);
	}

	/** Get StdGCCharge.
		@return StdGCCharge	  */
	public BigDecimal getStdGCCharge () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_StdGCCharge);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set StdGCCost.
		@param StdGCCost StdGCCost	  */
	public void setStdGCCost (BigDecimal StdGCCost)
	{
		set_Value (COLUMNNAME_StdGCCost, StdGCCost);
	}

	/** Get StdGCCost.
		@return StdGCCost	  */
	public BigDecimal getStdGCCost () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_StdGCCost);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set penalty1.
	@param penalty1 penalty1	  */
	public void setpenalty1 (BigDecimal penalty1)
	{
		set_Value (COLUMNNAME_penalty1, penalty1);
	}
	
	/** Get penalty1.
		@return penalty1	  */
	public BigDecimal getpenalty1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_penalty1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set penalty2.
		@param penalty2 penalty2	  */
	public void setpenalty2 (BigDecimal penalty2)
	{
		set_Value (COLUMNNAME_penalty2, penalty2);
	}
	
	/** Get penalty2.
		@return penalty2	  */
	public BigDecimal getpenalty2 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_penalty2);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set penalty3.
		@param penalty3 penalty3	  */
	public void setpenalty3 (BigDecimal penalty3)
	{
		set_Value (COLUMNNAME_penalty3, penalty3);
	}
	
	/** Get penalty3.
		@return penalty3	  */
	public BigDecimal getpenalty3 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_penalty3);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set perKG.
		@param perKG perKG	  */
	public void setperKG (BigDecimal perKG)
	{
		set_Value (COLUMNNAME_perKG, perKG);
	}
	
	/** Get perKG.
		@return perKG	  */
	public BigDecimal getperKG () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_perKG);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Quantity.
		@param Qty 
		Quantity
	  */
	public void setQty (BigDecimal Qty)
	{
		set_Value (COLUMNNAME_Qty, Qty);
	}

	/** Get Quantity.
		@return Quantity
	  */
	public BigDecimal getQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set reward1.
		@param reward1 reward1	  */
	public void setreward1 (BigDecimal reward1)
	{
		set_Value (COLUMNNAME_reward1, reward1);
	}
	
	/** Get reward1.
		@return reward1	  */
	public BigDecimal getreward1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_reward1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set reward2.
		@param reward2 reward2	  */
	public void setreward2 (BigDecimal reward2)
	{
		set_Value (COLUMNNAME_reward2, reward2);
	}
	
	/** Get reward2.
		@return reward2	  */
	public BigDecimal getreward2 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_reward2);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set reward3.
		@param reward3 reward3	  */
	public void setreward3 (BigDecimal reward3)
	{
		set_Value (COLUMNNAME_reward3, reward3);
	}
	
	/** Get reward3.
		@return reward3	  */
	public BigDecimal getreward3 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_reward3);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set reward4.
		@param reward4 reward4	  */
	public void setreward4 (BigDecimal reward4)
	{
		set_Value (COLUMNNAME_reward4, reward4);
	}
	
	/** Get reward4.
		@return reward4	  */
	public BigDecimal getreward4 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_reward4);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set BP Code.
	@param BPCode BP Code	  */
	public void setBPCode (String BPCode)
	{
		set_ValueNoCheck (COLUMNNAME_BPCode, BPCode);
	}
	
	/** Get BP Code.
		@return BP Code	  */
	public String getBPCode () 
	{
		return (String)get_Value(COLUMNNAME_BPCode);
	}

	/** Set Payroll Employee.
	@param HR_Employee_ID Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1) 
			set_Value (COLUMNNAME_HR_Employee_ID, null);
		else 
			set_Value (COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}
	
	/** Get Payroll Employee.
		@return Payroll Employee	  */
	public int getHR_Employee_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	/** Set Branch Name.
	@param Branch 
	Bank Branch Name
  */
	public void setBranch (String Branch)
	{
		set_Value (COLUMNNAME_Branch, Branch);
	}
	
	/** Get Branch Name.
		@return Bank Branch Name
	  */
	public String getBranch () 
	{
		return (String)get_Value(COLUMNNAME_Branch);
	}
	
	/** Set Chick Rate.
	@param ChickRate Chick Rate	  */
	public void setChickRate (BigDecimal ChickRate)
	{
		set_Value (COLUMNNAME_ChickRate, ChickRate);
	}
	
	/** Get Chick Rate.
		@return Chick Rate	  */
	public BigDecimal getChickRate () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ChickRate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Feed Rate.
	@param FeedRate Feed Rate	  */
	public void setFeedRate (BigDecimal FeedRate)
	{
		set_Value (COLUMNNAME_FeedRate, FeedRate);
	}
	
	/** Get Feed Rate.
		@return Feed Rate	  */
	public BigDecimal getFeedRate () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FeedRate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Batch Production Cost Per KG.
	@param BatchProductionCostPerKG Batch Production Cost Per KG	  */
	public void setBatchProductionCostPerKG (BigDecimal BatchProductionCostPerKG)
	{
		set_Value (COLUMNNAME_BatchProductionCostPerKG, BatchProductionCostPerKG);
	}
	
	/** Get Batch Production Cost Per KG.
		@return Batch Production Cost Per KG	  */
	public BigDecimal getBatchProductionCostPerKG () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BatchProductionCostPerKG);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	

	/** Set Grade.
		@param Grade Grade	  */
	public void setGrade (String Grade)
	{
		set_Value (COLUMNNAME_Grade, Grade);
	}

	/** Get Grade.
		@return Grade	  */
	public String getGrade () 
	{
		return (String)get_Value(COLUMNNAME_Grade);
	}


	/** Set BranchWise Production Cost Per KG Avg.
		@param BranchWiseAvgPCPerKG BranchWise Production Cost Per KG Avg	  */
	public void setBranchWiseAvgPCPerKG (BigDecimal BranchWiseAvgPCPerKG)
	{
		set_Value (COLUMNNAME_BranchWiseAvgPCPerKG, BranchWiseAvgPCPerKG);
	}

	/** Get BranchWise Production Cost Per KG Avg.
		@return BranchWise Production Cost Per KG Avg	  */
	public BigDecimal getBranchWiseAvgPCPerKG () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BranchWiseAvgPCPerKG);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	
	/*
	 * 06 Nov 2023
	 */
	

	/** Set Day.
		@param Day Day	  */
	public void setDay (int Day)
	{
		set_Value (COLUMNNAME_Day, Integer.valueOf(Day));
	}

	/** Get Day.
		@return Day	  */
	public int getDay () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Day);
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
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}
	
	/** Set T_CBF_Shed.
		@param T_CBF_Shed_ID T_CBF_Shed	  */
	public void setT_CBF_Shed_ID (int T_CBF_Shed_ID)
	{
		if (T_CBF_Shed_ID < 1) 
			set_Value (COLUMNNAME_T_CBF_Shed_ID, null);
		else 
			set_Value (COLUMNNAME_T_CBF_Shed_ID, Integer.valueOf(T_CBF_Shed_ID));
	}

	/** Get T_CBF_Shed.
		@return T_CBF_Shed	  */
	public int getT_CBF_Shed_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_CBF_Shed_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}	
	
	/**
	 * Set Date Required.
	 * 
	 * @param DateRequired Date when required
	 */
	public void setDateRequired(Timestamp DateRequired) {
		set_Value(COLUMNNAME_DateRequired, DateRequired);
	}

	/**
	 * Get Date Required.
	 * 
	 * @return Date when required
	 */
	public Timestamp getDateRequired() {
		return (Timestamp) get_Value(COLUMNNAME_DateRequired);
	}
	

	/** Set IsFinisherFeed.
		@param IsFinisherFeed IsFinisherFeed	  */
	public void setIsFinisherFeed (boolean IsFinisherFeed)
	{
		set_Value (COLUMNNAME_IsFinisherFeed, Boolean.valueOf(IsFinisherFeed));
	}

	/** Get IsFinisherFeed.
		@return IsFinisherFeed	  */
	public boolean isFinisherFeed () 
	{
		Object oo = get_Value(COLUMNNAME_IsFinisherFeed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set IsGrowerFeed.
		@param IsGrowerFeed IsGrowerFeed	  */
	public void setIsGrowerFeed (boolean IsGrowerFeed)
	{
		set_Value (COLUMNNAME_IsGrowerFeed, Boolean.valueOf(IsGrowerFeed));
	}

	/** Get IsGrowerFeed.
		@return IsGrowerFeed	  */
	public boolean isGrowerFeed () 
	{
		Object oo = get_Value(COLUMNNAME_IsGrowerFeed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set IsStarterFeed.
		@param IsStarterFeed IsStarterFeed	  */
	public void setIsStarterFeed (boolean IsStarterFeed)
	{
		set_Value (COLUMNNAME_IsStarterFeed, Boolean.valueOf(IsStarterFeed));
	}

	/** Get IsStarterFeed.
		@return IsStarterFeed	  */
	public boolean isStarterFeed () 
	{
		Object oo = get_Value(COLUMNNAME_IsStarterFeed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	//end
	
	/*
	 * 18 dec 2023
	 */
	
	public void setIsSaleAble (boolean IsSaleAble)
	{
		set_Value (COLUMNNAME_IsSaleAble, Boolean.valueOf(IsSaleAble));
	}

	public boolean IsSaleAble () 
	{
		Object oo = get_Value(COLUMNNAME_IsSaleAble);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	//end
	
	public void setT_Vaccination_Map_ID (int T_Vaccination_Map_ID)
	{
		if (T_Vaccination_Map_ID < 1) 
			set_Value (COLUMNNAME_T_Vaccination_Map_ID, null);
		else 
			set_Value (COLUMNNAME_T_Vaccination_Map_ID, Integer.valueOf(T_Vaccination_Map_ID));
	}
	
	/** Get Payroll Employee.
		@return Payroll Employee	  */
	public int getT_Vaccination_Map_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Vaccination_Map_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

/*
	 * 25 feb 2024
	 */
	/** Set Date Confirm.
	@param DateConfirm 
	Date Confirm of this Order
  */
	public void setDateConfirm (Timestamp DateConfirm)
	{
		set_ValueNoCheck (COLUMNNAME_DateConfirm, DateConfirm);
	}
	
	/** Get Date Confirm.
		@return Date Confirm of this Order
	  */
	public Timestamp getDateConfirm () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateConfirm);
	}
	//end
	
		//
		/** Set IsPreStarterFeed.
		@param IsPreStarterFeed IsPreStarterFeed	  */
	public void setIsPreStarterFeed (boolean IsPreStarterFeed)
	{
		set_Value (COLUMNNAME_IsPreStarterFeed, Boolean.valueOf(IsPreStarterFeed));
	}
	
	/** Get IsPreStarterFeed.
		@return IsPreStarterFeed	  */
	public boolean isPreStarterFeed ()
	{
		Object oo = get_Value(COLUMNNAME_IsPreStarterFeed);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	//end
	
	/** Set Feed Schedule.
		@param T_CBFFeedSchedule_ID T_CBFFeedSchedule_ID	  */
	public void setT_CBFFeedSchedule_ID (int T_CBFFeedSchedule_ID)
	{
		if (T_CBFFeedSchedule_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_CBFFeedSchedule_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_CBFFeedSchedule_ID, Integer.valueOf(T_CBFFeedSchedule_ID));
	}
	
	/** Get Feed Schedule.
		@return T_CBFFeedSchedule_ID	  */
	public int getT_CBFFeedSchedule_ID ()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_CBFFeedSchedule_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	//end @14jul2026@
}
