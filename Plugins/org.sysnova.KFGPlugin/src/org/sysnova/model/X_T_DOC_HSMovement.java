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
/** Generated Model - DO NOT CHANGE */
package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_M_Product;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_DOC_HSMovement
 *  @author Adempiere (generated) 
 *  @version Release 3.6.0LTS - $Id$ */
public class X_T_DOC_HSMovement extends PO implements I_T_DOC_HSMovement, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20190103L;

    /** Standard Constructor */
    public X_T_DOC_HSMovement (Properties ctx, int T_DOC_HSMovement_ID, String trxName)
    {
      super (ctx, T_DOC_HSMovement_ID, trxName);
      /** if (T_DOC_HSMovement_ID == 0)
        {
			setT_DOC_HSMovement_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_DOC_HSMovement (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_DOC_HSMovement[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Actual Quantity.
		@param ActualQuantity Actual Quantity	  */
	public void setActualQuantity (BigDecimal ActualQuantity)
	{
		set_Value (COLUMNNAME_ActualQuantity, ActualQuantity);
	}

	/** Get Actual Quantity.
		@return Actual Quantity	  */
	public BigDecimal getActualQuantity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ActualQuantity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Comment/Help.
		@param Help 
		Comment or Hint
	  */
	public void setHelp (String Help)
	{
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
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

	public I_M_Product getM_Product() throws RuntimeException
    {
		return (I_M_Product)MTable.get(getCtx(), I_M_Product.Table_Name)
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

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		set_Value (COLUMNNAME_Name, Name);
	}

	/** Get Name.
		@return Alphanumeric identifier of the entity
	  */
	public String getName () 
	{
		return (String)get_Value(COLUMNNAME_Name);
	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
    public KeyNamePair getKeyNamePair() 
    {
        return new KeyNamePair(get_ID(), getName());
    }

	/** Set OrgFrom_ID.
		@param OrgFrom_ID OrgFrom_ID	  */
	public void setOrgFrom_ID (int OrgFrom_ID)
	{
		if (OrgFrom_ID < 1) 
			set_Value (COLUMNNAME_OrgFrom_ID, null);
		else 
			set_Value (COLUMNNAME_OrgFrom_ID, Integer.valueOf(OrgFrom_ID));
	}

	/** Get OrgFrom_ID.
		@return OrgFrom_ID	  */
	public int getOrgFrom_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_OrgFrom_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set OrgTo_ID.
		@param OrgTo_ID OrgTo_ID	  */
	public void setOrgTo_ID (int OrgTo_ID)
	{
		if (OrgTo_ID < 1) 
			set_Value (COLUMNNAME_OrgTo_ID, null);
		else 
			set_Value (COLUMNNAME_OrgTo_ID, Integer.valueOf(OrgTo_ID));
	}

	/** Get OrgTo_ID.
		@return OrgTo_ID	  */
	public int getOrgTo_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_OrgTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set quantity.
		@param quantity quantity	  */
	public void setquantity (BigDecimal quantity)
	{
		set_Value (COLUMNNAME_quantity, quantity);
	}

	/** Get quantity.
		@return quantity	  */
	public BigDecimal getquantity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_quantity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set T_DOC_HSMovement.
		@param T_DOC_HSMovement_ID T_DOC_HSMovement	  */
	public void setT_DOC_HSMovement_ID (int T_DOC_HSMovement_ID)
	{
		if (T_DOC_HSMovement_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_DOC_HSMovement_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_DOC_HSMovement_ID, Integer.valueOf(T_DOC_HSMovement_ID));
	}

	/** Get T_DOC_HSMovement.
		@return T_DOC_HSMovement	  */
	public int getT_DOC_HSMovement_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_DOC_HSMovement_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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
}