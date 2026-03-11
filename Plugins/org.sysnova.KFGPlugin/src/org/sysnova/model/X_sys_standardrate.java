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
/** Generated Model for sys_standardrate
 *  @author iDempiere (generated) 
 *  @version Release 7.1 - $Id$ */
public class X_sys_standardrate extends PO implements I_sys_standardrate, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20220206L;

    /** Standard Constructor */
    public X_sys_standardrate (Properties ctx, int sys_standardrate_ID, String trxName)
    {
      super (ctx, sys_standardrate_ID, trxName);
      /** if (sys_standardrate_ID == 0)
        {
			setsys_standardrate_ID (0);
        } */
    }

    /** Load Constructor */
    public X_sys_standardrate (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_sys_standardrate[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set ait_curr.
		@param ait_curr ait_curr	  */
	public void setait_curr (BigDecimal ait_curr)
	{
		set_Value (COLUMNNAME_ait_curr, ait_curr);
	}

	/** Get ait_curr.
		@return ait_curr	  */
	public BigDecimal getait_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ait_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set ait_new.
		@param ait_new ait_new	  */
	public void setait_new (BigDecimal ait_new)
	{
		set_Value (COLUMNNAME_ait_new, ait_new);
	}

	/** Get ait_new.
		@return ait_new	  */
	public BigDecimal getait_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ait_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set amortization_curr.
		@param amortization_curr amortization_curr	  */
	public void setamortization_curr (BigDecimal amortization_curr)
	{
		set_Value (COLUMNNAME_amortization_curr, amortization_curr);
	}

	/** Get amortization_curr.
		@return amortization_curr	  */
	public BigDecimal getamortization_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_amortization_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set amortization_new.
		@param amortization_new amortization_new	  */
	public void setamortization_new (BigDecimal amortization_new)
	{
		set_Value (COLUMNNAME_amortization_new, amortization_new);
	}

	/** Get amortization_new.
		@return amortization_new	  */
	public BigDecimal getamortization_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_amortization_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set assetvalue_curr.
		@param assetvalue_curr assetvalue_curr	  */
	public void setassetvalue_curr (BigDecimal assetvalue_curr)
	{
		set_Value (COLUMNNAME_assetvalue_curr, assetvalue_curr);
	}

	/** Get assetvalue_curr.
		@return assetvalue_curr	  */
	public BigDecimal getassetvalue_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_assetvalue_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set assetvalue_new.
		@param assetvalue_new assetvalue_new	  */
	public void setassetvalue_new (BigDecimal assetvalue_new)
	{
		set_Value (COLUMNNAME_assetvalue_new, assetvalue_new);
	}

	/** Get assetvalue_new.
		@return assetvalue_new	  */
	public BigDecimal getassetvalue_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_assetvalue_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Batch Size.
		@param BatchSize Batch Size	  */
	public void setBatchSize (BigDecimal BatchSize)
	{
		set_Value (COLUMNNAME_BatchSize, BatchSize);
	}

	/** Get Batch Size.
		@return Batch Size	  */
	public BigDecimal getBatchSize () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BatchSize);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set burden_curr.
		@param burden_curr burden_curr	  */
	public void setburden_curr (BigDecimal burden_curr)
	{
		set_Value (COLUMNNAME_burden_curr, burden_curr);
	}

	/** Get burden_curr.
		@return burden_curr	  */
	public BigDecimal getburden_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_burden_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set burden_new.
		@param burden_new burden_new	  */
	public void setburden_new (BigDecimal burden_new)
	{
		set_Value (COLUMNNAME_burden_new, burden_new);
	}

	/** Get burden_new.
		@return burden_new	  */
	public BigDecimal getburden_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_burden_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set clearing_curr.
		@param clearing_curr clearing_curr	  */
	public void setclearing_curr (BigDecimal clearing_curr)
	{
		set_Value (COLUMNNAME_clearing_curr, clearing_curr);
	}

	/** Get clearing_curr.
		@return clearing_curr	  */
	public BigDecimal getclearing_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_clearing_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set clearing_new.
		@param clearing_new clearing_new	  */
	public void setclearing_new (BigDecimal clearing_new)
	{
		set_Value (COLUMNNAME_clearing_new, clearing_new);
	}

	/** Get clearing_new.
		@return clearing_new	  */
	public BigDecimal getclearing_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_clearing_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Account Date.
		@param DateAcct 
		Accounting Date
	  */
	public void setDateAcct (Timestamp DateAcct)
	{
		set_ValueNoCheck (COLUMNNAME_DateAcct, DateAcct);
	}

	/** Get Account Date.
		@return Accounting Date
	  */
	public Timestamp getDateAcct () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DateAcct);
	}

	/** Set duty_curr.
		@param duty_curr duty_curr	  */
	public void setduty_curr (BigDecimal duty_curr)
	{
		set_Value (COLUMNNAME_duty_curr, duty_curr);
	}

	/** Get duty_curr.
		@return duty_curr	  */
	public BigDecimal getduty_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_duty_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set duty_new.
		@param duty_new duty_new	  */
	public void setduty_new (BigDecimal duty_new)
	{
		set_Value (COLUMNNAME_duty_new, duty_new);
	}

	/** Get duty_new.
		@return duty_new	  */
	public BigDecimal getduty_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_duty_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set factory_curr.
		@param factory_curr factory_curr	  */
	public void setfactory_curr (BigDecimal factory_curr)
	{
		set_Value (COLUMNNAME_factory_curr, factory_curr);
	}

	/** Get factory_curr.
		@return factory_curr	  */
	public BigDecimal getfactory_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_factory_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set factory_currll.
		@param factory_currll factory_currll	  */
	public void setfactory_currll (BigDecimal factory_currll)
	{
		set_Value (COLUMNNAME_factory_currll, factory_currll);
	}

	/** Get factory_currll.
		@return factory_currll	  */
	public BigDecimal getfactory_currll () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_factory_currll);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set factory_new.
		@param factory_new factory_new	  */
	public void setfactory_new (BigDecimal factory_new)
	{
		set_Value (COLUMNNAME_factory_new, factory_new);
	}

	/** Get factory_new.
		@return factory_new	  */
	public BigDecimal getfactory_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_factory_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set factory_newll.
		@param factory_newll factory_newll	  */
	public void setfactory_newll (BigDecimal factory_newll)
	{
		set_Value (COLUMNNAME_factory_newll, factory_newll);
	}

	/** Get factory_newll.
		@return factory_newll	  */
	public BigDecimal getfactory_newll () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_factory_newll);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set financial_curr.
		@param financial_curr financial_curr	  */
	public void setfinancial_curr (BigDecimal financial_curr)
	{
		set_Value (COLUMNNAME_financial_curr, financial_curr);
	}

	/** Get financial_curr.
		@return financial_curr	  */
	public BigDecimal getfinancial_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_financial_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set financial_new.
		@param financial_new financial_new	  */
	public void setfinancial_new (BigDecimal financial_new)
	{
		set_Value (COLUMNNAME_financial_new, financial_new);
	}

	/** Get financial_new.
		@return financial_new	  */
	public BigDecimal getfinancial_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_financial_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set freight_curr.
		@param freight_curr freight_curr	  */
	public void setfreight_curr (BigDecimal freight_curr)
	{
		set_Value (COLUMNNAME_freight_curr, freight_curr);
	}

	/** Get freight_curr.
		@return freight_curr	  */
	public BigDecimal getfreight_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_freight_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set freight_new.
		@param freight_new freight_new	  */
	public void setfreight_new (BigDecimal freight_new)
	{
		set_Value (COLUMNNAME_freight_new, freight_new);
	}

	/** Get freight_new.
		@return freight_new	  */
	public BigDecimal getfreight_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_freight_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set id.
		@param id id	  */
	public void setid (int id)
	{
		set_Value (COLUMNNAME_id, Integer.valueOf(id));
	}

	/** Get id.
		@return id	  */
	public int getid () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_id);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set insurance_curr.
		@param insurance_curr insurance_curr	  */
	public void setinsurance_curr (BigDecimal insurance_curr)
	{
		set_Value (COLUMNNAME_insurance_curr, insurance_curr);
	}

	/** Get insurance_curr.
		@return insurance_curr	  */
	public BigDecimal getinsurance_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_insurance_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set insurance_new.
		@param insurance_new insurance_new	  */
	public void setinsurance_new (BigDecimal insurance_new)
	{
		set_Value (COLUMNNAME_insurance_new, insurance_new);
	}

	/** Get insurance_new.
		@return insurance_new	  */
	public BigDecimal getinsurance_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_insurance_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set material_curr.
		@param material_curr material_curr	  */
	public void setmaterial_curr (BigDecimal material_curr)
	{
		set_Value (COLUMNNAME_material_curr, material_curr);
	}

	/** Get material_curr.
		@return material_curr	  */
	public BigDecimal getmaterial_curr () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_material_curr);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set material_currll.
		@param material_currll material_currll	  */
	public void setmaterial_currll (BigDecimal material_currll)
	{
		set_Value (COLUMNNAME_material_currll, material_currll);
	}

	/** Get material_currll.
		@return material_currll	  */
	public BigDecimal getmaterial_currll () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_material_currll);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set material_new.
		@param material_new material_new	  */
	public void setmaterial_new (BigDecimal material_new)
	{
		set_Value (COLUMNNAME_material_new, material_new);
	}

	/** Get material_new.
		@return material_new	  */
	public BigDecimal getmaterial_new () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_material_new);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set material_newll.
		@param material_newll material_newll	  */
	public void setmaterial_newll (BigDecimal material_newll)
	{
		set_Value (COLUMNNAME_material_newll, material_newll);
	}

	/** Get material_newll.
		@return material_newll	  */
	public BigDecimal getmaterial_newll () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_material_newll);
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

	/** Set pcode.
		@param pcode pcode	  */
	public void setpcode (String pcode)
	{
		set_Value (COLUMNNAME_pcode, pcode);
	}

	/** Get pcode.
		@return pcode	  */
	public String getpcode () 
	{
		return (String)get_Value(COLUMNNAME_pcode);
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

	/** Set On Hand Quantity.
		@param QtyOnHand 
		On Hand Quantity
	  */
	public void setQtyOnHand (BigDecimal QtyOnHand)
	{
		set_ValueNoCheck (COLUMNNAME_QtyOnHand, QtyOnHand);
	}

	/** Get On Hand Quantity.
		@return On Hand Quantity
	  */
	public BigDecimal getQtyOnHand () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyOnHand);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set sys_standardrate.
		@param sys_standardrate_ID sys_standardrate	  */
	public void setsys_standardrate_ID (int sys_standardrate_ID)
	{
		if (sys_standardrate_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_sys_standardrate_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_sys_standardrate_ID, Integer.valueOf(sys_standardrate_ID));
	}

	/** Get sys_standardrate.
		@return sys_standardrate	  */
	public int getsys_standardrate_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_sys_standardrate_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set varianceamt.
		@param varianceamt varianceamt	  */
	public void setvarianceamt (BigDecimal varianceamt)
	{
		set_Value (COLUMNNAME_varianceamt, varianceamt);
	}

	/** Get varianceamt.
		@return varianceamt	  */
	public BigDecimal getvarianceamt () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_varianceamt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set variancerate.
		@param variancerate variancerate	  */
	public void setvariancerate (BigDecimal variancerate)
	{
		set_Value (COLUMNNAME_variancerate, variancerate);
	}

	/** Get variancerate.
		@return variancerate	  */
	public BigDecimal getvariancerate () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_variancerate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
}