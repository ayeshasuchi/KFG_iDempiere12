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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for M_ChickProd_Unhatched
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_M_ChickProd_Unhatched extends PO implements I_M_ChickProd_Unhatched, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220119L;

    /** Standard Constructor */
    public X_M_ChickProd_Unhatched (Properties ctx, int M_ChickProd_Unhatched_ID, String trxName)
    {
      super (ctx, M_ChickProd_Unhatched_ID, trxName);
      /** if (M_ChickProd_Unhatched_ID == 0)
        {
			setM_ChickProd_Unhatched_ID (0);
        } */
    }

    /** Load Constructor */
    public X_M_ChickProd_Unhatched (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_M_ChickProd_Unhatched[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Allocated Amountt.
		@param AllocatedAmt 
		Amount allocated to this document
	  */
	public void setAllocatedAmt (BigDecimal AllocatedAmt)
	{
		set_ValueNoCheck (COLUMNNAME_AllocatedAmt, AllocatedAmt);
	}

	/** Get Allocated Amountt.
		@return Amount allocated to this document
	  */
	public BigDecimal getAllocatedAmt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AllocatedAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Amount.
		@param Amount 
		Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set BatchNo.
		@param BatchNo 
		BatchNo
	  */
	public void setBatchNo (String BatchNo)
	{
		set_Value (COLUMNNAME_BatchNo, BatchNo);
	}

	/** Get BatchNo.
		@return BatchNo
	  */
	public String getBatchNo () 
	{
		return (String)get_Value(COLUMNNAME_BatchNo);
	}

	/** Set BurstQty.
		@param BurstQty 
		BurstQty
	  */
	public void setBurstQty (BigDecimal BurstQty)
	{
		set_Value (COLUMNNAME_BurstQty, BurstQty);
	}

	/** Get BurstQty.
		@return BurstQty
	  */
	public BigDecimal getBurstQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BurstQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set CandlingQty.
		@param CandlingQty 
		CandlingQty
	  */
	public void setCandlingQty (BigDecimal CandlingQty)
	{
		set_Value (COLUMNNAME_CandlingQty, CandlingQty);
	}

	/** Get CandlingQty.
		@return CandlingQty
	  */
	public BigDecimal getCandlingQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CandlingQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set CrackedQty.
		@param CrackedQty 
		CrackedQty
	  */
	public void setCrackedQty (BigDecimal CrackedQty)
	{
		set_Value (COLUMNNAME_CrackedQty, CrackedQty);
	}

	/** Get CrackedQty.
		@return CrackedQty
	  */
	public BigDecimal getCrackedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CrackedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set DamagedQty.
		@param DamagedQty 
		DamagedQty
	  */
	public void setDamagedQty (BigDecimal DamagedQty)
	{
		set_Value (COLUMNNAME_DamagedQty, DamagedQty);
	}

	/** Get DamagedQty.
		@return DamagedQty
	  */
	public BigDecimal getDamagedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DamagedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Hatcher_ID.
		@param Hatcher_ID Hatcher_ID	  */
	public void setHatcher_ID (int Hatcher_ID)
	{
		set_Value (COLUMNNAME_Hatcher_ID, Integer.valueOf(Hatcher_ID));
	}

	/** Get Hatcher_ID.
		@return Hatcher_ID	  */
	public int getHatcher_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Hatcher_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_M_AttributeSetInstance getM_AttributeSetInstance() throws RuntimeException
    {
		return (org.compiere.model.I_M_AttributeSetInstance)MTable.get(getCtx(), org.compiere.model.I_M_AttributeSetInstance.Table_Name)
			.getPO(getM_AttributeSetInstance_ID(), get_TrxName());	}

	/** Set Attribute Set Instance.
		@param M_AttributeSetInstance_ID 
		Product Attribute Set Instance
	  */
	public void setM_AttributeSetInstance_ID (int M_AttributeSetInstance_ID)
	{
		if (M_AttributeSetInstance_ID < 0) 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, null);
		else 
			set_Value (COLUMNNAME_M_AttributeSetInstance_ID, Integer.valueOf(M_AttributeSetInstance_ID));
	}

	/** Get Attribute Set Instance.
		@return Product Attribute Set Instance
	  */
	public int getM_AttributeSetInstance_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstance_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_ChickProd_Unhatched.
		@param M_ChickProd_Unhatched_ID M_ChickProd_Unhatched	  */
	public void setM_ChickProd_Unhatched_ID (int M_ChickProd_Unhatched_ID)
	{
		if (M_ChickProd_Unhatched_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_ChickProd_Unhatched_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_ChickProd_Unhatched_ID, Integer.valueOf(M_ChickProd_Unhatched_ID));
	}

	/** Get M_ChickProd_Unhatched.
		@return M_ChickProd_Unhatched	  */
	public int getM_ChickProd_Unhatched_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_ChickProd_Unhatched_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_M_InventoryLine getM_InventoryLine() throws RuntimeException
    {
		return (org.compiere.model.I_M_InventoryLine)MTable.get(getCtx(), org.compiere.model.I_M_InventoryLine.Table_Name)
			.getPO(getM_InventoryLine_ID(), get_TrxName());	}

	/** Set Phys.Inventory Line.
		@param M_InventoryLine_ID 
		Unique line in an Inventory document
	  */
	public void setM_InventoryLine_ID (int M_InventoryLine_ID)
	{
		if (M_InventoryLine_ID < 1) 
			set_Value (COLUMNNAME_M_InventoryLine_ID, null);
		else 
			set_Value (COLUMNNAME_M_InventoryLine_ID, Integer.valueOf(M_InventoryLine_ID));
	}

	/** Get Phys.Inventory Line.
		@return Unique line in an Inventory document
	  */
	public int getM_InventoryLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_InventoryLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_M_Locator getM_Locator() throws RuntimeException
    {
		return (org.compiere.model.I_M_Locator)MTable.get(getCtx(), org.compiere.model.I_M_Locator.Table_Name)
			.getPO(getM_Locator_ID(), get_TrxName());	}

	/** Set Locator.
		@param M_Locator_ID 
		Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1) 
			set_Value (COLUMNNAME_M_Locator_ID, null);
		else 
			set_Value (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
	}

	/** Get Locator.
		@return Warehouse Locator
	  */
	public int getM_Locator_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Locator_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Inventory Move.
		@param M_Movement_ID 
		Movement of Inventory
	  */
	public void setM_Movement_ID (int M_Movement_ID)
	{
		if (M_Movement_ID < 1) 
			set_Value (COLUMNNAME_M_Movement_ID, null);
		else 
			set_Value (COLUMNNAME_M_Movement_ID, Integer.valueOf(M_Movement_ID));
	}

	/** Get Inventory Move.
		@return Movement of Inventory
	  */
	public int getM_Movement_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Movement_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Mortality Quantity.
		@param MortalityQty 
		MortalityQty
	  */
	public void setMortalityQty (BigDecimal MortalityQty)
	{
		set_Value (COLUMNNAME_MortalityQty, MortalityQty);
	}

	/** Get Mortality Quantity.
		@return MortalityQty
	  */
	public BigDecimal getMortalityQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MortalityQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Movement Date.
		@param MovementDate 
		Date a product was moved in or out of inventory
	  */
	public void setMovementDate (Timestamp MovementDate)
	{
		set_Value (COLUMNNAME_MovementDate, MovementDate);
	}

	/** Get Movement Date.
		@return Date a product was moved in or out of inventory
	  */
	public Timestamp getMovementDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_MovementDate);
	}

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

	public org.compiere.model.I_M_Production getM_Production() throws RuntimeException
    {
		return (org.compiere.model.I_M_Production)MTable.get(getCtx(), org.compiere.model.I_M_Production.Table_Name)
			.getPO(getM_Production_ID(), get_TrxName());	}

	/** Set Production.
		@param M_Production_ID 
		Plan for producing a product
	  */
	public void setM_Production_ID (int M_Production_ID)
	{
		if (M_Production_ID < 1) 
			set_Value (COLUMNNAME_M_Production_ID, null);
		else 
			set_Value (COLUMNNAME_M_Production_ID, Integer.valueOf(M_Production_ID));
	}

	/** Get Production.
		@return Plan for producing a product
	  */
	public int getM_Production_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Production_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Processed.
		@param Processed 
		The document has been processed
	  */
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessed () 
	{
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set setter_id.
		@param Setter_ID
		setter_id
	  */
	public void setSetter_ID(int Setter_ID)
	{
		set_Value (COLUMNNAME_Setter_ID, Integer.valueOf(Setter_ID));
	}

	/** Get setter_id.
		@return setter_id
	  */
	public int getSetter_ID() 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Setter_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Qty.
		@param T_Qty Qty	  */
	public void setT_Qty (BigDecimal T_Qty)
	{
		set_Value (COLUMNNAME_T_Qty, T_Qty);
	}

	/** Get Qty.
		@return Qty	  */
	public BigDecimal getT_Qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_T_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set UnhatchedQty.
		@param UnhatchedQty 
		UnhatchedQty
	  */
	public void setUnhatchedQty (BigDecimal UnhatchedQty)
	{
		set_Value (COLUMNNAME_UnhatchedQty, UnhatchedQty);
	}

	/** Get UnhatchedQty.
		@return UnhatchedQty
	  */
	public BigDecimal getUnhatchedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_UnhatchedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}