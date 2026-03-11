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
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;
/** Generated Model for T_BP_Incentive
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_BP_Incentive extends PO implements I_T_BP_Incentive, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20210222L;

    /** Standard Constructor */
    public X_T_BP_Incentive (Properties ctx, int T_BP_Incentive_ID, String trxName)
    {
      super (ctx, T_BP_Incentive_ID, trxName);
      /** if (T_BP_Incentive_ID == 0)
        {
			setT_BP_Incentive_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_BP_Incentive (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_BP_Incentive[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set agingamt1.
		@param agingamt1 agingamt1	  */
	public void setagingamt1 (BigDecimal agingamt1)
	{
		set_Value (COLUMNNAME_agingamt1, agingamt1);
	}

	/** Get agingamt1.
		@return agingamt1	  */
	public BigDecimal getagingamt1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_agingamt1);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set agingamt2.
		@param agingamt2 agingamt2	  */
	public void setagingamt2 (BigDecimal agingamt2)
	{
		set_Value (COLUMNNAME_agingamt2, agingamt2);
	}

	/** Get agingamt2.
		@return agingamt2	  */
	public BigDecimal getagingamt2 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_agingamt2);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set agingamt3.
		@param agingamt3 agingamt3	  */
	public void setagingamt3 (BigDecimal agingamt3)
	{
		set_Value (COLUMNNAME_agingamt3, agingamt3);
	}

	/** Get agingamt3.
		@return agingamt3	  */
	public BigDecimal getagingamt3 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_agingamt3);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set agingamt4.
		@param agingamt4 agingamt4	  */
	public void setagingamt4 (BigDecimal agingamt4)
	{
		set_Value (COLUMNNAME_agingamt4, agingamt4);
	}

	/** Get agingamt4.
		@return agingamt4	  */
	public BigDecimal getagingamt4 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_agingamt4);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set BAchqty.
		@param BAchqty BAchqty	  */
	public void setBAchqty (BigDecimal BAchqty)
	{
		set_Value (COLUMNNAME_BAchqty, BAchqty);
	}

	/** Get BAchqty.
		@return BAchqty	  */
	public BigDecimal getBAchqty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BAchqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set btargetqty.
		@param btargetqty btargetqty	  */
	public void setbtargetqty (BigDecimal btargetqty)
	{
		set_Value (COLUMNNAME_btargetqty, btargetqty);
	}

	/** Get btargetqty.
		@return btargetqty	  */
	public BigDecimal getbtargetqty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_btargetqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set cattlefeedtarget.
		@param cattlefeedtarget cattlefeedtarget	  */
	public void setcattlefeedtarget (BigDecimal cattlefeedtarget)
	{
		set_Value (COLUMNNAME_cattlefeedtarget, cattlefeedtarget);
	}

	/** Get cattlefeedtarget.
		@return cattlefeedtarget	  */
	public BigDecimal getcattlefeedtarget () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_cattlefeedtarget);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set cattleLift.
		@param cattleLift cattleLift	  */
	public void setcattleLift (BigDecimal cattleLift)
	{
		set_Value (COLUMNNAME_cattleLift, cattleLift);
	}

	/** Get cattleLift.
		@return cattleLift	  */
	public BigDecimal getcattleLift () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_cattleLift);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	public org.compiere.model.I_C_Period getC_Period() throws RuntimeException
    {
		return (org.compiere.model.I_C_Period)MTable.get(getCtx(), org.compiere.model.I_C_Period.Table_Name)
			.getPO(getC_Period_ID(), get_TrxName());	}

	/** Set Period.
		@param C_Period_ID 
		Period of the Calendar
	  */
	public void setC_Period_ID (int C_Period_ID)
	{
		if (C_Period_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Period_ID, Integer.valueOf(C_Period_ID));
	}

	/** Get Period.
		@return Period of the Calendar
	  */
	public int getC_Period_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Period_ID);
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

	/** Set FAchqty.
		@param FAchqty FAchqty	  */
	public void setFAchqty (BigDecimal FAchqty)
	{
		set_Value (COLUMNNAME_FAchqty, FAchqty);
	}

	/** Get FAchqty.
		@return FAchqty	  */
	public BigDecimal getFAchqty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FAchqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set fishtargetqty.
		@param fishtargetqty fishtargetqty	  */
	public void setfishtargetqty (BigDecimal fishtargetqty)
	{
		set_Value (COLUMNNAME_fishtargetqty, fishtargetqty);
	}

	/** Get fishtargetqty.
		@return fishtargetqty	  */
	public BigDecimal getfishtargetqty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_fishtargetqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set incentiveamt.
		@param incentiveamt incentiveamt	  */
	public void setincentiveamt (BigDecimal incentiveamt)
	{
		set_Value (COLUMNNAME_incentiveamt, incentiveamt);
	}

	/** Get incentiveamt.
		@return incentiveamt	  */
	public BigDecimal getincentiveamt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_incentiveamt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set LAchqty.
		@param LAchqty LAchqty	  */
	public void setLAchqty (BigDecimal LAchqty)
	{
		set_Value (COLUMNNAME_LAchqty, LAchqty);
	}

	/** Get LAchqty.
		@return LAchqty	  */
	public BigDecimal getLAchqty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_LAchqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set layertargetqty.
		@param layertargetqty layertargetqty	  */
	public void setlayertargetqty (BigDecimal layertargetqty)
	{
		set_Value (COLUMNNAME_layertargetqty, layertargetqty);
	}

	/** Get layertargetqty.
		@return layertargetqty	  */
	public BigDecimal getlayertargetqty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_layertargetqty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set T_BP_Incentive.
		@param T_BP_Incentive_ID T_BP_Incentive	  */
	public void setT_BP_Incentive_ID (int T_BP_Incentive_ID)
	{
		if (T_BP_Incentive_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_BP_Incentive_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_BP_Incentive_ID, Integer.valueOf(T_BP_Incentive_ID));
	}

	/** Get T_BP_Incentive.
		@return T_BP_Incentive	  */
	public int getT_BP_Incentive_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_BP_Incentive_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_BP_Incentive_UU.
		@param T_BP_Incentive_UU T_BP_Incentive_UU	  */
	public void setT_BP_Incentive_UU (String T_BP_Incentive_UU)
	{
		set_Value (COLUMNNAME_T_BP_Incentive_UU, T_BP_Incentive_UU);
	}

	/** Get T_BP_Incentive_UU.
		@return T_BP_Incentive_UU	  */
	public String getT_BP_Incentive_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_BP_Incentive_UU);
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

	/** Set withholdamt.
		@param withholdamt withholdamt	  */
	public void setwithholdamt (BigDecimal withholdamt)
	{
		set_Value (COLUMNNAME_withholdamt, withholdamt);
	}

	/** Get withholdamt.
		@return withholdamt	  */
	public BigDecimal getwithholdamt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_withholdamt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set withholdperc.
		@param withholdperc withholdperc	  */
	public void setwithholdperc (BigDecimal withholdperc)
	{
		set_Value (COLUMNNAME_withholdperc, withholdperc);
	}

	/** Get withholdperc.
		@return withholdperc	  */
	public BigDecimal getwithholdperc () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_withholdperc);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}