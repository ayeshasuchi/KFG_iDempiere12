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
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.model.I_M_AttributeSetInstance;
import org.compiere.model.I_M_Locator;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_RequisitionLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_RequisitionLine extends PO implements I_T_RequisitionLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20210128L;

    /** Standard Constructor */
    public X_T_RequisitionLine (Properties ctx, int T_RequisitionLine_ID, String trxName)
    {
      super (ctx, T_RequisitionLine_ID, trxName);
      /** if (T_RequisitionLine_ID == 0)
        {
			setT_Requisition_ID (0);
			setT_RequisitionLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_RequisitionLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_RequisitionLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public I_M_AttributeSetInstance getM_AttributeSetInstance() throws RuntimeException
    {
		return (I_M_AttributeSetInstance)MTable.get(getCtx(), I_M_AttributeSetInstance.Table_Name)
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

	public I_M_Locator getM_Locator() throws RuntimeException
    {
		return (I_M_Locator)MTable.get(getCtx(), I_M_Locator.Table_Name)
			.getPO(getM_Locator_ID(), get_TrxName());	}

	/** Set Locator.
		@param M_Locator_ID 
		Warehouse Locator
	  */
	public void setM_Locator_ID (int M_Locator_ID)
	{
		if (M_Locator_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_Locator_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_Locator_ID, Integer.valueOf(M_Locator_ID));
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

	/** Set Movement Quantity.
		@param MovementQty 
		Quantity of a product moved.
	  */
	public void setMovementQty (BigDecimal MovementQty)
	{
		set_ValueNoCheck (COLUMNNAME_MovementQty, MovementQty);
	}

	/** Get Movement Quantity.
		@return Quantity of a product moved.
	  */
	public BigDecimal getMovementQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MovementQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set TransferQty.
		@param TransferQty TransferQty	  */
	public void setTransferQty (BigDecimal TransferQty)
	{
		set_Value (COLUMNNAME_TransferQty, TransferQty);
	}

	/** Get TransferQty.
		@return TransferQty	  */
	public BigDecimal getTransferQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TransferQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_T_Requisition getT_Requisition() throws RuntimeException
    {
		return (I_T_Requisition)MTable.get(getCtx(), I_T_Requisition.Table_Name)
			.getPO(getT_Requisition_ID(), get_TrxName());	}

	/** Set T_Requisition.
		@param T_Requisition_ID T_Requisition	  */
	public void setT_Requisition_ID (int T_Requisition_ID)
	{
		if (T_Requisition_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Requisition_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Requisition_ID, Integer.valueOf(T_Requisition_ID));
	}

	/** Get T_Requisition.
		@return T_Requisition	  */
	public int getT_Requisition_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Requisition_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_RequisitionLine.
		@param T_RequisitionLine_ID T_RequisitionLine	  */
	public void setT_RequisitionLine_ID (int T_RequisitionLine_ID)
	{
		if (T_RequisitionLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_RequisitionLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_RequisitionLine_ID, Integer.valueOf(T_RequisitionLine_ID));
	}

	/** Get T_RequisitionLine.
		@return T_RequisitionLine	  */
	public int getT_RequisitionLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_RequisitionLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_RequisitionLine_UU.
		@param T_RequisitionLine_UU T_RequisitionLine_UU	  */
	public void setT_RequisitionLine_UU (String T_RequisitionLine_UU)
	{
		set_ValueNoCheck (COLUMNNAME_T_RequisitionLine_UU, T_RequisitionLine_UU);
	}

	/** Get T_RequisitionLine_UU.
		@return T_RequisitionLine_UU	  */
	public String getT_RequisitionLine_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_RequisitionLine_UU);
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
}