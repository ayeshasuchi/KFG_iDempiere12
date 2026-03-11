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
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_CBF_Shed
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_CBF_Shed extends PO implements I_T_CBF_Shed, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220507L;

    /** Standard Constructor */
    public X_T_CBF_Shed (Properties ctx, int T_CBF_Shed_ID, String trxName)
    {
      super (ctx, T_CBF_Shed_ID, trxName);
      /** if (T_CBF_Shed_ID == 0)
        {
			setT_CBF_Shed_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_CBF_Shed (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_CBF_Shed[")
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

	/** Set Direction.
		@param direction Direction	  */
	public void setdirection (String direction)
	{
		set_Value (COLUMNNAME_direction, direction);
	}

	/** Get Direction.
		@return Direction	  */
	public String getdirection () 
	{
		return (String)get_Value(COLUMNNAME_direction);
	}

	/** Set Area  (Sq.feet).
		@param farmsize Area  (Sq.feet)	  */
	public void setfarmsize (BigDecimal farmsize)
	{
		set_Value (COLUMNNAME_farmsize, farmsize);
	}

	/** Get Area  (Sq.feet).
		@return Area  (Sq.feet)	  */
	public BigDecimal getfarmsize () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_farmsize);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Floor type.
		@param floortype Floor type	  */
	public void setfloortype (String floortype)
	{
		set_Value (COLUMNNAME_floortype, floortype);
	}

	/** Get Floor type.
		@return Floor type	  */
	public String getfloortype () 
	{
		return (String)get_Value(COLUMNNAME_floortype);
	}

	/** Set Length.
		@param Length Length	  */
	public void setLength (BigDecimal Length)
	{
		set_Value (COLUMNNAME_Length, Length);
	}

	/** Get Length.
		@return Length	  */
	public BigDecimal getLength () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Length);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set New construction.
		@param newconstruction New construction	  */
	public void setnewconstruction (boolean newconstruction)
	{
		set_Value (COLUMNNAME_newconstruction, Boolean.valueOf(newconstruction));
	}

	/** Get New construction.
		@return New construction	  */
	public boolean isnewconstruction () 
	{
		Object oo = get_Value(COLUMNNAME_newconstruction);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Rearing area.
		@param rearingarea Rearing area	  */
	public void setrearingarea (String rearingarea)
	{
		set_Value (COLUMNNAME_rearingarea, rearingarea);
	}

	/** Get Rearing area.
		@return Rearing area	  */
	public String getrearingarea () 
	{
		return (String)get_Value(COLUMNNAME_rearingarea);
	}

	/** Set Roof type.
		@param rooftype Roof type	  */
	public void setrooftype (String rooftype)
	{
		set_Value (COLUMNNAME_rooftype, rooftype);
	}

	/** Get Roof type.
		@return Roof type	  */
	public String getrooftype () 
	{
		return (String)get_Value(COLUMNNAME_rooftype);
	}

	/** Set Shed no..
		@param shedno Shed no.	  */
	public void setshedno (int shedno)
	{
		set_Value (COLUMNNAME_shedno, Integer.valueOf(shedno));
	}

	/** Get Shed no..
		@return Shed no.	  */
	public int getshedno () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_shedno);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Side wall Ht.
		@param swh Side wall Ht	  */
	public void setswh (String swh)
	{
		set_Value (COLUMNNAME_swh, swh);
	}

	/** Get Side wall Ht.
		@return Side wall Ht	  */
	public String getswh () 
	{
		return (String)get_Value(COLUMNNAME_swh);
	}

	/** Set T_CBF_Shed.
		@param T_CBF_Shed_ID T_CBF_Shed	  */
	public void setT_CBF_Shed_ID (int T_CBF_Shed_ID)
	{
		if (T_CBF_Shed_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_CBF_Shed_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_CBF_Shed_ID, Integer.valueOf(T_CBF_Shed_ID));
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

	/** Set T_CBF_Shed_UU.
		@param T_CBF_Shed_UU T_CBF_Shed_UU	  */
	public void setT_CBF_Shed_UU (String T_CBF_Shed_UU)
	{
		set_Value (COLUMNNAME_T_CBF_Shed_UU, T_CBF_Shed_UU);
	}

	/** Get T_CBF_Shed_UU.
		@return T_CBF_Shed_UU	  */
	public String getT_CBF_Shed_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_CBF_Shed_UU);
	}

	/** Set Total.
		@param total Total	  */
	public void settotal (BigDecimal total)
	{
		set_Value (COLUMNNAME_total, total);
	}

	/** Get Total.
		@return Total	  */
	public BigDecimal gettotal () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_total);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Type.
		@param Type 
		Type of Validation (SQL, Java Script, Java Language)
	  */
	public void setType (String Type)
	{
		set_Value (COLUMNNAME_Type, Type);
	}

	/** Get Type.
		@return Type of Validation (SQL, Java Script, Java Language)
	  */
	public String getType () 
	{
		return (String)get_Value(COLUMNNAME_Type);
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

	/** Set Width.
		@param Width Width	  */
	public void setWidth (BigDecimal Width)
	{
		set_Value (COLUMNNAME_Width, Width);
	}

	/** Get Width.
		@return Width	  */
	public BigDecimal getWidth () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Width);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Wire mesh Ht.
		@param wmh Wire mesh Ht	  */
	public void setwmh (String wmh)
	{
		set_Value (COLUMNNAME_wmh, wmh);
	}

	/** Get Wire mesh Ht.
		@return Wire mesh Ht	  */
	public String getwmh () 
	{
		return (String)get_Value(COLUMNNAME_wmh);
	}
	
	/*
	 * by ayesha @20jun2023 for Line officer in import BP
	 */

	public void setLineOfficer_ID (int LineOfficer_ID)
	{
		if (LineOfficer_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_LineOfficer_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_LineOfficer_ID, Integer.valueOf(LineOfficer_ID));
	}
	
	/** Get Business Partner .
		@return Identifies a Business Partner
	  */
	public int getLineOfficer_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LineOfficer_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	//end
}
