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
/** Generated Model for T_DiscountHeldUpLine
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_T_DiscountHeldUpLine extends PO implements I_T_DiscountHeldUpLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20221016L;

    /** Standard Constructor */
    public X_T_DiscountHeldUpLine (Properties ctx, int T_DiscountHeldUpLine_ID, String trxName)
    {
      super (ctx, T_DiscountHeldUpLine_ID, trxName);
      /** if (T_DiscountHeldUpLine_ID == 0)
        {
			setT_DiscountHeldUpLine_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_DiscountHeldUpLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_DiscountHeldUpLine[")
        .append(get_ID()).append("]");
      return sb.toString();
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

	public org.compiere.model.I_C_Activity getC_Activity() throws RuntimeException
    {
		return (org.compiere.model.I_C_Activity)MTable.get(getCtx(), org.compiere.model.I_C_Activity.Table_Name)
			.getPO(getC_Activity_ID(), get_TrxName());	}

	/** Set Activity.
		@param C_Activity_ID 
		Business Activity
	  */
	public void setC_Activity_ID (int C_Activity_ID)
	{
		if (C_Activity_ID < 1) 
			set_Value (COLUMNNAME_C_Activity_ID, null);
		else 
			set_Value (COLUMNNAME_C_Activity_ID, Integer.valueOf(C_Activity_ID));
	}

	/** Get Activity.
		@return Business Activity
	  */
	public int getC_Activity_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Activity_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	public org.compiere.model.I_C_BP_Group getC_BP_Group() throws RuntimeException
    {
		return (org.compiere.model.I_C_BP_Group)MTable.get(getCtx(), org.compiere.model.I_C_BP_Group.Table_Name)
			.getPO(getC_BP_Group_ID(), get_TrxName());	}

	/** Set Business Partner Group.
		@param C_BP_Group_ID 
		Business Partner Group
	  */
	public void setC_BP_Group_ID (int C_BP_Group_ID)
	{
		if (C_BP_Group_ID < 1) 
			set_Value (COLUMNNAME_C_BP_Group_ID, null);
		else 
			set_Value (COLUMNNAME_C_BP_Group_ID, Integer.valueOf(C_BP_Group_ID));
	}

	/** Get Business Partner Group.
		@return Business Partner Group
	  */
	public int getC_BP_Group_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BP_Group_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set customer_id.
		@param customer_ID customer_id	  */
	public void setcustomer_ID (int customer_ID)
	{
		if (customer_ID < 1) 
			set_Value (COLUMNNAME_customer_ID, null);
		else 
			set_Value (COLUMNNAME_customer_ID, Integer.valueOf(customer_ID));
	}

	/** Get customer_id.
		@return customer_id	  */
	public int getcustomer_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_customer_ID);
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

	public I_M_DiscountType getM_DiscountType() throws RuntimeException
    {
		return (I_M_DiscountType)MTable.get(getCtx(), I_M_DiscountType.Table_Name)
			.getPO(getM_DiscountType_ID(), get_TrxName());	}

	/** Set M_DiscountType.
		@param M_DiscountType_ID M_DiscountType	  */
	public void setM_DiscountType_ID (int M_DiscountType_ID)
	{
		if (M_DiscountType_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_DiscountType_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_DiscountType_ID, Integer.valueOf(M_DiscountType_ID));
	}

	/** Get M_DiscountType.
		@return M_DiscountType	  */
	public int getM_DiscountType_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_DiscountType_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_M_Product_Category getM_Product_Category() throws RuntimeException
    {
		return (org.compiere.model.I_M_Product_Category)MTable.get(getCtx(), org.compiere.model.I_M_Product_Category.Table_Name)
			.getPO(getM_Product_Category_ID(), get_TrxName());	}

	/** Set Product Category.
		@param M_Product_Category_ID 
		Category of a Product
	  */
	public void setM_Product_Category_ID (int M_Product_Category_ID)
	{
		if (M_Product_Category_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_Product_Category_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_Product_Category_ID, Integer.valueOf(M_Product_Category_ID));
	}

	/** Get Product Category.
		@return Category of a Product
	  */
	public int getM_Product_Category_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product_Category_ID);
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

	public I_T_DiscountHeldUp getT_DiscountHeldUp() throws RuntimeException
    {
		return (I_T_DiscountHeldUp)MTable.get(getCtx(), I_T_DiscountHeldUp.Table_Name)
			.getPO(getT_DiscountHeldUp_ID(), get_TrxName());	}

	/** Set T_DiscountHeldUp.
		@param T_DiscountHeldUp_ID T_DiscountHeldUp	  */
	public void setT_DiscountHeldUp_ID (int T_DiscountHeldUp_ID)
	{
		if (T_DiscountHeldUp_ID < 1) 
			set_Value (COLUMNNAME_T_DiscountHeldUp_ID, null);
		else 
			set_Value (COLUMNNAME_T_DiscountHeldUp_ID, Integer.valueOf(T_DiscountHeldUp_ID));
	}

	/** Get T_DiscountHeldUp.
		@return T_DiscountHeldUp	  */
	public int getT_DiscountHeldUp_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_DiscountHeldUp_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_DiscountHeldUpLine.
		@param T_DiscountHeldUpLine_ID T_DiscountHeldUpLine	  */
	public void setT_DiscountHeldUpLine_ID (int T_DiscountHeldUpLine_ID)
	{
		if (T_DiscountHeldUpLine_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_DiscountHeldUpLine_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_DiscountHeldUpLine_ID, Integer.valueOf(T_DiscountHeldUpLine_ID));
	}

	/** Get T_DiscountHeldUpLine.
		@return T_DiscountHeldUpLine	  */
	public int getT_DiscountHeldUpLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_DiscountHeldUpLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_DiscountHeldUpLine_UU.
		@param T_DiscountHeldUpLine_UU T_DiscountHeldUpLine_UU	  */
	public void setT_DiscountHeldUpLine_UU (String T_DiscountHeldUpLine_UU)
	{
		set_ValueNoCheck (COLUMNNAME_T_DiscountHeldUpLine_UU, T_DiscountHeldUpLine_UU);
	}

	/** Get T_DiscountHeldUpLine_UU.
		@return T_DiscountHeldUpLine_UU	  */
	public String getT_DiscountHeldUpLine_UU () 
	{
		return (String)get_Value(COLUMNNAME_T_DiscountHeldUpLine_UU);
	}

	public org.compiere.model.I_C_SalesRegion getterritory() throws RuntimeException
    {
		return (org.compiere.model.I_C_SalesRegion)MTable.get(getCtx(), org.compiere.model.I_C_SalesRegion.Table_Name)
			.getPO(getterritory_ID(), get_TrxName());	}

	/** Set territory_ID.
		@param territory_ID territory_ID	  */
	public void setterritory_ID (int territory_ID)
	{
		if (territory_ID < 1) 
			set_Value (COLUMNNAME_territory_ID, null);
		else 
			set_Value (COLUMNNAME_territory_ID, Integer.valueOf(territory_ID));
	}

	/** Get territory_ID.
		@return territory_ID	  */
	public int getterritory_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_territory_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_SalesActivity.
		@param T_SalesActivity_ID T_SalesActivity	  */
	public void setT_SalesActivity_ID (int T_SalesActivity_ID)
	{
		if (T_SalesActivity_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_T_SalesActivity_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_T_SalesActivity_ID, Integer.valueOf(T_SalesActivity_ID));
	}

	/** Get T_SalesActivity.
		@return T_SalesActivity	  */
	public int getT_SalesActivity_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_SalesActivity_ID);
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