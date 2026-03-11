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

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.I_Persistent;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for T_Batch_num_generation
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_Batch_num_generation extends PO implements I_T_Batch_num_generation, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20240504L;

    /** Standard Constructor */
    public X_T_Batch_num_generation (Properties ctx, int T_Batch_num_generation_ID, String trxName)
    {
      super (ctx, T_Batch_num_generation_ID, trxName);
      /** if (T_Batch_num_generation_ID == 0)
        {
			setbreed (null);
			setStartDate (new Timestamp( System.currentTimeMillis() ));
			setT_Batch_num_generation_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_Batch_num_generation (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_Batch_num_generation[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	/** Magin = Magin */
	public static final String BREED_Magin = "Magin";
	/** Bigin = Bigin */
	public static final String BREED_Bigin = "Bigin";
	/** Commercial = Com */
	public static final String BREED_Commercial = "Com";
	/** Carp = Carp */
	public static final String BREED_Carp = "Carp";
	/** Rui = Rui */
	public static final String BREED_Rui = "Rui";
	/** Katla = Kat */
	public static final String BREED_Katla = "Kat";
	/** Mrigel = Mri */
	public static final String BREED_Mrigel = "Mri";
	/** Grass Carp = Gra */
	public static final String BREED_GrassCarp = "Gra";
	/** Set Breed.
		@param breed Breed	  */
	public void setbreed (String breed)
	{

		set_Value (COLUMNNAME_breed, breed);
	}

	/** Get Breed.
		@return Breed	  */
	public String getbreed () 
	{
		return (String)get_Value(COLUMNNAME_breed);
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

	/** Set Process Now.
		@param Processing Process Now	  */
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Process Now.
		@return Process Now	  */
	public boolean isProcessing () 
	{
		Object oo = get_Value(COLUMNNAME_Processing);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set serial.
		@param serial serial	  */
	public void setserial (int serial)
	{
		set_Value (COLUMNNAME_serial, Integer.valueOf(serial));
	}

	/** Get serial.
		@return serial	  */
	public int getserial () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_serial);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Batch number generation.
		@param T_Batch_num_generation_ID Batch number generation	  */
	public void setT_Batch_num_generation_ID (int T_Batch_num_generation_ID)
	{
		if (T_Batch_num_generation_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_Batch_num_generation_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_Batch_num_generation_ID, Integer.valueOf(T_Batch_num_generation_ID));
	}

	/** Get Batch number generation.
		@return Batch number generation	  */
	public int getT_Batch_num_generation_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_Batch_num_generation_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_Batch_num_generation_UU.
		@param T_Batch_num_generation_UU T_Batch_num_generation_UU	  */
	public void setT_Batch_num_generation_UU (String T_Batch_num_generation_UU)
	{
		set_Value (COLUMNNAME_T_Batch_num_generation_UU, T_Batch_num_generation_UU);
	}

	/** Get T_Batch_num_generation_UU.
		@return T_Batch_num_generation_UU	  */
	public String getT_Batch_num_generation_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_Batch_num_generation_UU);
	}
}