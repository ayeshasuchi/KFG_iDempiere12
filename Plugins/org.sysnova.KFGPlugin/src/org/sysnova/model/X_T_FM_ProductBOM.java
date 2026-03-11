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
/** Generated Model for T_FM_ProductBOM
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_FM_ProductBOM extends PO implements I_T_FM_ProductBOM, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250512L;

    /** Standard Constructor */
    public X_T_FM_ProductBOM (Properties ctx, int T_FM_ProductBOM_ID, String trxName)
    {
      super (ctx, T_FM_ProductBOM_ID, trxName);
      /** if (T_FM_ProductBOM_ID == 0)
        {
			setName (null);
			setT_FM_ProductBOM_ID (0);
			setValidFrom (new Timestamp( System.currentTimeMillis() ));
        } */
    }

    /** Load Constructor */
    public X_T_FM_ProductBOM (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_FM_ProductBOM[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set batchsize.
		@param batchsize batchsize	  */
	public void setbatchsize (BigDecimal batchsize)
	{
		set_Value (COLUMNNAME_batchsize, batchsize);
	}

	/** Get batchsize.
		@return batchsize	  */
	public BigDecimal getbatchsize () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_batchsize);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Confirm.
		@param Confirm Confirm	  */
	public void setConfirm (String Confirm)
	{
		set_Value (COLUMNNAME_Confirm, Confirm);
	}

	/** Get Confirm.
		@return Confirm	  */
	public String getConfirm () 
	{
		return (String)get_Value(COLUMNNAME_Confirm);
	}

	/** Set Copy From.
		@param CopyFrom 
		Copy From Record
	  */
	public void setCopyFrom (String CopyFrom)
	{
		set_Value (COLUMNNAME_CopyFrom, CopyFrom);
	}

	/** Get Copy From.
		@return Copy From Record
	  */
	public String getCopyFrom () 
	{
		return (String)get_Value(COLUMNNAME_CopyFrom);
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

	/** Set Document No.
		@param DocumentNo 
		Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo)
	{
		set_ValueNoCheck (COLUMNNAME_DocumentNo, DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	public String getDocumentNo () 
	{
		return (String)get_Value(COLUMNNAME_DocumentNo);
	}

	/** Set factoryoverhead.
		@param factoryoverhead factoryoverhead	  */
	public void setfactoryoverhead (BigDecimal factoryoverhead)
	{
		set_Value (COLUMNNAME_factoryoverhead, factoryoverhead);
	}

	/** Get factoryoverhead.
		@return factoryoverhead	  */
	public BigDecimal getfactoryoverhead () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_factoryoverhead);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set isprocessed.
		@param isprocessed isprocessed	  */
	public void setisprocessed (boolean isprocessed)
	{
		set_Value (COLUMNNAME_isprocessed, Boolean.valueOf(isprocessed));
	}

	/** Get isprocessed.
		@return isprocessed	  */
	public boolean isprocessed () 
	{
		Object oo = get_Value(COLUMNNAME_isprocessed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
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

	/** Set Print Report.
		@param printReport Print Report	  */
	public void setprintReport (String printReport)
	{
		set_Value (COLUMNNAME_printReport, printReport);
	}

	/** Get Print Report.
		@return Print Report	  */
	public String getprintReport () 
	{
		return (String)get_Value(COLUMNNAME_printReport);
	}

	/** Set T_FM_ProductBOM.
		@param T_FM_ProductBOM_ID T_FM_ProductBOM	  */
	public void setT_FM_ProductBOM_ID (int T_FM_ProductBOM_ID)
	{
		if (T_FM_ProductBOM_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_FM_ProductBOM_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_FM_ProductBOM_ID, Integer.valueOf(T_FM_ProductBOM_ID));
	}

	/** Get T_FM_ProductBOM.
		@return T_FM_ProductBOM	  */
	public int getT_FM_ProductBOM_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_FM_ProductBOM_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_FM_ProductBOM_UU.
		@param T_FM_ProductBOM_UU T_FM_ProductBOM_UU	  */
	public void setT_FM_ProductBOM_UU (String T_FM_ProductBOM_UU)
	{
		set_ValueNoCheck (COLUMNNAME_T_FM_ProductBOM_UU, T_FM_ProductBOM_UU);
	}

	/** Get T_FM_ProductBOM_UU.
		@return T_FM_ProductBOM_UU	  */
	public String getT_FM_ProductBOM_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_FM_ProductBOM_UU);
	}

	/** Set Valid from.
		@param ValidFrom 
		Valid from including this date (first day)
	  */
	public void setValidFrom (Timestamp ValidFrom)
	{
		set_Value (COLUMNNAME_ValidFrom, ValidFrom);
	}

	/** Get Valid from.
		@return Valid from including this date (first day)
	  */
	public Timestamp getValidFrom () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ValidFrom);
	}
}