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
import org.compiere.util.Env;

/** Generated Model for T_InvLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_InvLine extends PO implements I_T_InvLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20230318L;

    /** Standard Constructor */
    public X_T_InvLine (Properties ctx, int T_InvLine_ID, String trxName)
    {
      super (ctx, T_InvLine_ID, trxName);
      /** if (T_InvLine_ID == 0)
        {
			setC_UOM_ID (0);
// @#C_UOM_ID@
			setLine (0);
			setM_Product_ID (0);
			setQty (Env.ZERO);
			setT_Inv_ID (0);
			setT_InvLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_InvLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_InvLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public org.compiere.model.I_C_UOM getC_UOM() throws RuntimeException
    {
		return (org.compiere.model.I_C_UOM)MTable.get(getCtx(), org.compiere.model.I_C_UOM.Table_Name)
			.getPO(getC_UOM_ID(), get_TrxName());	}

	/** Set UOM.
		@param C_UOM_ID 
		Unit of Measure
	  */
	public void setC_UOM_ID (int C_UOM_ID)
	{
		if (C_UOM_ID < 1) 
			set_Value (COLUMNNAME_C_UOM_ID, null);
		else 
			set_Value (COLUMNNAME_C_UOM_ID, Integer.valueOf(C_UOM_ID));
	}

	/** Get UOM.
		@return Unit of Measure
	  */
	public int getC_UOM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_UOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Delivery Date.
		@param DeliveryDate Delivery Date	  */
	public void setDeliveryDate (Timestamp DeliveryDate)
	{
		set_Value (COLUMNNAME_DeliveryDate, DeliveryDate);
	}

	/** Get Delivery Date.
		@return Delivery Date	  */
	public Timestamp getDeliveryDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DeliveryDate);
	}

	/** Set Document Endorsement Date.
		@param DocumentEndorsementDate Document Endorsement Date	  */
	public void setDocumentEndorsementDate (Timestamp DocumentEndorsementDate)
	{
		set_Value (COLUMNNAME_DocumentEndorsementDate, DocumentEndorsementDate);
	}

	/** Get Document Endorsement Date.
		@return Document Endorsement Date	  */
	public Timestamp getDocumentEndorsementDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DocumentEndorsementDate);
	}

	/** Set ETDDate.
		@param ETDDate ETDDate	  */
	public void setETDDate (Timestamp ETDDate)
	{
		set_Value (COLUMNNAME_ETDDate, ETDDate);
	}

	/** Get ETDDate.
		@return ETDDate	  */
	public Timestamp getETDDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ETDDate);
	}

	/** Set Line No.
		@param Line 
		Unique line for this document
	  */
	public void setLine (int Line)
	{
		set_Value (COLUMNNAME_Line, Integer.valueOf(Line));
	}

	/** Get Line No.
		@return Unique line for this document
	  */
	public int getLine () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Line);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set portdeliverystatus.
		@param portdeliverystatus portdeliverystatus	  */
	public void setportdeliverystatus (boolean portdeliverystatus)
	{
		set_Value (COLUMNNAME_portdeliverystatus, Boolean.valueOf(portdeliverystatus));
	}

	/** Get portdeliverystatus.
		@return portdeliverystatus	  */
	public boolean isportdeliverystatus () 
	{
		Object oo = get_Value(COLUMNNAME_portdeliverystatus);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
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

	public I_T_Inv getT_Inv() throws RuntimeException
    {
		return (I_T_Inv)MTable.get(getCtx(), I_T_Inv.Table_Name)
			.getPO(getT_Inv_ID(), get_TrxName());	}

	/** Set Under Shipment Document.
		@param T_Inv_ID Under Shipment Document	  */
	public void setT_Inv_ID (int T_Inv_ID)
	{
		if (T_Inv_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Inv_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Inv_ID, Integer.valueOf(T_Inv_ID));
	}

	/** Get Under Shipment Document.
		@return Under Shipment Document	  */
	public int getT_Inv_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Inv_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_InvLine.
		@param T_InvLine_ID T_InvLine	  */
	public void setT_InvLine_ID (int T_InvLine_ID)
	{
		if (T_InvLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_InvLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_InvLine_ID, Integer.valueOf(T_InvLine_ID));
	}

	/** Get T_InvLine.
		@return T_InvLine	  */
	public int getT_InvLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_InvLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}