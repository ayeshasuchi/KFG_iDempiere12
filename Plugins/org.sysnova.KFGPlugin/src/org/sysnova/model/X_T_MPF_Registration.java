/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2007 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.compiere.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/** Generated Model for T_MPF_Registration
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_MPF_Registration extends PO implements I_T_MPF_Registration, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_MPF_Registration (Properties ctx, int T_MPF_Registration_ID, String trxName)
    {
      super (ctx, T_MPF_Registration_ID, trxName);
      /** if (T_MPF_Registration_ID == 0)
        {
			setC_Order_ID (0);
			setT_MPF_Registration_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_MPF_Registration (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_MPF_Registration[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Bags' weight.
		@param bag_weight Bags' weight	  */
	public void setbags_weight (BigDecimal bags_weight)
	{
		set_Value (COLUMNNAME_bags_weight, bags_weight);
	}

	/** Get Bags' weight.
		@return Bags' weight	  */
	public BigDecimal getbags_weight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_bags_weight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set Bags' weight.
	@param loading_cost Bags' weight	  */
	public void setloading_cost (BigDecimal loading_cost)
	{
		set_Value (COLUMNNAME_loading_cost, loading_cost);
	}

	/** Get Bags' weight.
	@return Bags' weight	  */
	public BigDecimal getloading_cost () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_loading_cost);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	
	
	/** Set weight.
	@param  weight	  */
	public void setWeight1 (BigDecimal Weight1)
	{
		set_Value (COLUMNNAME_Weight1, Weight1);
	}

	/** Get  weight.
	@return  weight	  */
	public BigDecimal getWeight1 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight1);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	/** Set weight.
	@param  weight	  */
	public void setWeight2 (BigDecimal Weight2)
	{
		set_Value (COLUMNNAME_Weight2, Weight2);
	}

	/** Get  weight.
	@return  weight	  */
	public BigDecimal getWeight2 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight2);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	
	/** Set weight.
	@param  weight	  */
	public void setWeight3 (BigDecimal Weight3)
	{
		set_Value (COLUMNNAME_Weight3, Weight3);
	}

	/** Get  weight.
	@return  weight	  */
	public BigDecimal getWeight3 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight3);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	/** Set weight.
	@param  weight	  */
	public void setWeight4 (BigDecimal Weight4)
	{
		set_Value (COLUMNNAME_Weight4, Weight4);
	}

	/** Get  weight.
	@return  weight	  */
	public BigDecimal getWeight4 () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight4);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	
	public void setIsComplete (boolean IsComplete)
	{
		set_Value (COLUMNNAME_IsComplete, Boolean.valueOf(IsComplete));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean IsComplete () 
	{
		Object oo = get_Value(COLUMNNAME_IsComplete);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	
	public void setIsReadyForBill (boolean IsReadyForBill)
	{
		set_Value (COLUMNNAME_IsReadyForBill, Boolean.valueOf(IsReadyForBill));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean IsReadyForBill () 
	{
		Object oo = get_Value(COLUMNNAME_IsReadyForBill);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	

	/** Set broken_percentage.
		@param broken_percentage broken_percentage	  */
	public void setbroken_percentage (BigDecimal broken_percentage)
	{
		set_Value (COLUMNNAME_broken_percentage, broken_percentage);
	}

	/** Get broken_percentage.
		@return broken_percentage	  */
	public BigDecimal getbroken_percentage () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_broken_percentage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set broken_qty.
		@param broken_qty broken_qty	  */
	public void setbroken_qty (BigDecimal broken_qty)
	{
		set_Value (COLUMNNAME_broken_qty, broken_qty);
	}

	/** Get broken_qty.
		@return broken_qty	  */
	public BigDecimal getbroken_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_broken_qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_C_BPartner getC_BPartner() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_BPartner.Table_Name);
        I_C_BPartner result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_BPartner)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_BPartner_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Business Partner .
		@param C_BPartner_ID 
		Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1) 
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else 
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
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

	/** Set Challan_No.
		@param Challan_No Challan_No	  */
	public void setChallan_No (String Challan_No)
	{

		if (Challan_No != null && Challan_No.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			Challan_No = Challan_No.substring(0, 10);
		}
		set_Value (COLUMNNAME_Challan_No, Challan_No);
	}

	/** Get Challan_No.
		@return Challan_No	  */
	public String getChallan_No () 
	{
		return (String)get_Value(COLUMNNAME_Challan_No);
	}
	
	
	/** Set Challan_No.
	@param Challan_No Challan_No	  */
	public void setdrycostmemo (String drycostmemo)
	{

		if (drycostmemo != null && drycostmemo.length() > 10)
		{
		log.warning("Length > 10 - truncated");
		drycostmemo = drycostmemo.substring(0, 10);
		}
		set_Value (COLUMNNAME_drycostmemo, drycostmemo);
	}

	/** Get Challan_No.
	@return Challan_No	  */
	public String getdrycostmemo () 
	{
		return (String)get_Value(COLUMNNAME_drycostmemo);
	}
	
	/** Set Challan_No.
	@param Challan_No Challan_No	  */
	public void setloadcostmemo (String loadcostmemo)
	{

		if (loadcostmemo != null && loadcostmemo.length() > 10)
		{
		log.warning("Length > 10 - truncated");
		loadcostmemo = loadcostmemo.substring(0, 10);
		}
		set_Value (COLUMNNAME_loadcostmemo, loadcostmemo);
	}

	/** Get Challan_No.
	@return Challan_No	  */
	public String getloadcostmemo () 
	{
		return (String)get_Value(COLUMNNAME_loadcostmemo);
	}
	
	
	/** Set Challan_No.
	@param Challan_No Challan_No	  */
	public void setMPF_No (String MPF_No)
	{

		if (MPF_No != null && MPF_No.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			MPF_No = MPF_No.substring(0, 10);
		}
		set_Value (COLUMNNAME_MPF_No, MPF_No);
	}

	/** Get Challan_No.
	@return Challan_No	  */
	public String getMPF_No () 
	{
		return (String)get_Value(COLUMNNAME_MPF_No);
	}
	
	
	

	public I_C_Order getC_Order() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_C_Order.Table_Name);
        I_C_Order result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_C_Order)constructor.newInstance(new Object[] {getCtx(), new Integer(getC_Order_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Order.
		@param C_Order_ID 
		Order
	  */
	public void setC_Order_ID (int C_Order_ID)
	{
		if (C_Order_ID < 1)
			 throw new IllegalArgumentException ("C_Order_ID is mandatory.");
		set_Value (COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}

	/** Get Order.
		@return Order
	  */
	public int getC_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Order_ID);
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

		if (Description != null && Description.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			Description = Description.substring(0, 255);
		}
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription () 
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Set drying_qty.
		@param drying_qty drying_qty	  */
	public void setdrying_qty (BigDecimal drying_qty)
	{
		set_Value (COLUMNNAME_drying_qty, drying_qty);
	}

	/** Get drying_qty.
		@return drying_qty	  */
	public BigDecimal getdrying_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_drying_qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set drying_qty.
	@param drying_qty drying_qty	  */
	public void setrejected_bags (BigDecimal rejected_bags)
	{
		set_Value (COLUMNNAME_rejected_bags, rejected_bags);
	}

	/** Get drying_qty.
	@return drying_qty	  */
	public BigDecimal getrejected_bags () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_rejected_bags);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/** Set dust_percentage.
		@param dust_percentage dust_percentage	  */
	public void setdust_percentage (BigDecimal dust_percentage)
	{
		set_Value (COLUMNNAME_dust_percentage, dust_percentage);
	}

	/** Get dust_percentage.
		@return dust_percentage	  */
	public BigDecimal getdust_percentage () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_dust_percentage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set dust_qty.
		@param dust_qty dust_qty	  */
	public void setdust_qty (BigDecimal dust_qty)
	{
		set_Value (COLUMNNAME_dust_qty, dust_qty);
	}

	/** Get dust_qty.
		@return dust_qty	  */
	public BigDecimal getdust_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_dust_qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set fungus_percentage.
		@param fungus_percentage fungus_percentage	  */
	public void setfungus_percentage (BigDecimal fungus_percentage)
	{
		set_Value (COLUMNNAME_fungus_percentage, fungus_percentage);
	}

	/** Get fungus_percentage.
		@return fungus_percentage	  */
	public BigDecimal getfungus_percentage () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_fungus_percentage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set fungus_qty.
		@param fungus_qty fungus_qty	  */
	public void setfungus_qty (BigDecimal fungus_qty)
	{
		set_Value (COLUMNNAME_fungus_qty, fungus_qty);
	}

	/** Get fungus_qty.
		@return fungus_qty	  */
	public BigDecimal getfungus_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_fungus_qty);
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

		if (Help != null && Help.length() > 2000)
		{
			log.warning("Length > 2000 - truncated");
			Help = Help.substring(0, 2000);
		}
		set_Value (COLUMNNAME_Help, Help);
	}

	/** Get Comment/Help.
		@return Comment or Hint
	  */
	public String getHelp () 
	{
		return (String)get_Value(COLUMNNAME_Help);
	}

	/** Set InTime.
		@param InTime InTime	  */
	public void setInTime (Timestamp InTime)
	{
		set_Value (COLUMNNAME_InTime, InTime);
	}

	/** Get InTime.
		@return InTime	  */
	public Timestamp getInTime () 
	{
		return (Timestamp)get_Value(COLUMNNAME_InTime);
	}
	
	
	/** Set InTime.
	@param InTime InTime	  */
	public void setExitTime (Timestamp ExitTime)
	{
		set_Value (COLUMNNAME_ExitTime, ExitTime);
	}

	/** Get InTime.
	@return InTime	  */
	public Timestamp getExitTime () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ExitTime);
	}
	

	/** Set manual_mr.
		@param manual_mr manual_mr	  */
	public void setmanual_mr (String manual_mr)
	{

		if (manual_mr != null && manual_mr.length() > 15)
		{
			log.warning("Length > 15 - truncated");
			manual_mr = manual_mr.substring(0, 15);
		}
		set_Value (COLUMNNAME_manual_mr, manual_mr);
	}

	/** Get manual_mr.
		@return manual_mr	  */
	public String getmanual_mr () 
	{
		return (String)get_Value(COLUMNNAME_manual_mr);
	}

	public I_M_InOut getM_InOut() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_InOut.Table_Name);
        I_M_InOut result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_InOut)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_InOut_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Shipment/Receipt.
		@param M_InOut_ID 
		Material Shipment Document
	  */
	public void setM_InOut_ID (int M_InOut_ID)
	{
		if (M_InOut_ID < 1) 
			set_Value (COLUMNNAME_M_InOut_ID, null);
		else 
			set_Value (COLUMNNAME_M_InOut_ID, Integer.valueOf(M_InOut_ID));
	}

	/** Get Shipment/Receipt.
		@return Material Shipment Document
	  */
	public int getM_InOut_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_InOut_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Moisture Percentage.
		@param moisture_percentage Moisture Percentage	  */
	public void setmoisture_percentage (BigDecimal moisture_percentage)
	{
		set_Value (COLUMNNAME_moisture_percentage, moisture_percentage);
	}

	/** Get Moisture Percentage.
		@return Moisture Percentage	  */
	public BigDecimal getmoisture_percentage () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_moisture_percentage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set moisture_qty.
		@param moisture_qty moisture_qty	  */
	public void setmoisture_qty (BigDecimal moisture_qty)
	{
		set_Value (COLUMNNAME_moisture_qty, moisture_qty);
	}

	/** Get moisture_qty.
		@return moisture_qty	  */
	public BigDecimal getmoisture_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_moisture_qty);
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

		if (Name != null && Name.length() > 60)
		{
			log.warning("Length > 60 - truncated");
			Name = Name.substring(0, 60);
		}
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

	/** Set net_weight.
		@param net_weight net_weight	  */
	public void setnet_weight (BigDecimal net_weight)
	{
		set_Value (COLUMNNAME_net_weight, net_weight);
	}

	/** Get net_weight.
		@return net_weight	  */
	public BigDecimal getnet_weight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_net_weight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set other_percentage.
		@param other_percentage other_percentage	  */
	public void setother_percentage (BigDecimal other_percentage)
	{
		set_Value (COLUMNNAME_other_percentage, other_percentage);
	}

	/** Get other_percentage.
		@return other_percentage	  */
	public BigDecimal getother_percentage () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_other_percentage);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set Net_Rcved.
	@param Net_Rcved other_percentage	  */
	public void setNet_Rcved (BigDecimal Net_Rcved)
	{
		set_Value (COLUMNNAME_Net_Rcved, Net_Rcved);
	}

	/** Get Net_Rcved.
	@return Net_Rcved	  */
	public BigDecimal getNet_Rcved () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Net_Rcved);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	
	/** Set Challan_Bags.
	@param Challan_Bags	  */
	public void setChallan_Bags (BigDecimal Challan_Bags)
	{
		set_Value (COLUMNNAME_Challan_Bags, Challan_Bags);
	}

	/** Get Net_Rcved.
	@return Net_Rcved	  */
	public BigDecimal getChallan_Bags () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Challan_Bags);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	
	/** Set Challan_Bags.
	@param Challan_Bags	  */
	public void setTotal_Deduction (BigDecimal Total_Deduction)
	{
		set_Value (COLUMNNAME_Total_Deduction, Total_Deduction);
	}

	/** Get Net_Rcved.
	@return Net_Rcved	  */
	public BigDecimal getTotal_Deduction () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Total_Deduction);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	

	/** Set other_qty.
		@param other_qty other_qty	  */
	public void setother_qty (BigDecimal other_qty)
	{
		set_Value (COLUMNNAME_other_qty, other_qty);
	}

	/** Get other_qty.
		@return other_qty	  */
	public BigDecimal getother_qty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_other_qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set received_bags.
		@param received_bags received_bags	  */
	public void setreceived_bags (BigDecimal received_bags)
	{
		set_Value (COLUMNNAME_received_bags, received_bags);
	}

	/** Get received_bags.
		@return received_bags	  */
	public BigDecimal getreceived_bags () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_received_bags);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set received_bags.
	@param received_bags received_bags	  */
	public void setdrier_received_bags (BigDecimal drier_received_bags)
	{
		set_Value (COLUMNNAME_drier_received_bags, drier_received_bags);
	}

	/** Get received_bags.
	@return received_bags	  */
	public BigDecimal getdrier_received_bags () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_drier_received_bags);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	
	/** Set received_bags.
	@param received_bags received_bags	  */
	public void setdrier_bags_weight (BigDecimal drier_bags_weight)
	{
		set_Value (COLUMNNAME_drier_bags_weight, drier_bags_weight);
	}

	/** Get received_bags.
	@return received_bags	  */
	public BigDecimal getdrier_bags_weight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_drier_bags_weight);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	

	/** Set received_date.
		@param received_date received_date	  */
	public void setreceived_date (Timestamp received_date)
	{
		set_Value (COLUMNNAME_received_date, received_date);
	}

	/** Get received_date.
		@return received_date	  */
	public Timestamp getreceived_date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_received_date);
	}

	/** Set Registration_NO.
		@param Registration_NO Registration_NO	  */
	public void setRegistration_NO (String Registration_NO)
	{

		if (Registration_NO != null && Registration_NO.length() > 15)
		{
			log.warning("Length > 15 - truncated");
			Registration_NO = Registration_NO.substring(0, 15);
		}
		set_Value (COLUMNNAME_Registration_NO, Registration_NO);
	}

	/** Get Registration_NO.
		@return Registration_NO	  */
	public String getRegistration_NO () 
	{
		return (String)get_Value(COLUMNNAME_Registration_NO);
	}

	/** Set T_MPF_Registration.
		@param T_MPF_Registration_ID T_MPF_Registration	  */
	public void setT_MPF_Registration_ID (int T_MPF_Registration_ID)
	{
		if (T_MPF_Registration_ID < 1)
			 throw new IllegalArgumentException ("T_MPF_Registration_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_MPF_Registration_ID, Integer.valueOf(T_MPF_Registration_ID));
	}

	/** Get T_MPF_Registration.
		@return T_MPF_Registration	  */
	public int getT_MPF_Registration_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_MPF_Registration_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Truck_No.
		@param Truck_No Truck_No	  */
	public void setTruck_No (String Truck_No)
	{

		if (Truck_No != null && Truck_No.length() > 20)
		{
			log.warning("Length > 20 - truncated");
			Truck_No = Truck_No.substring(0, 20);
		}
		set_Value (COLUMNNAME_Truck_No, Truck_No);
	}

	/** Get Truck_No.
		@return Truck_No	  */
	public String getTruck_No () 
	{
		return (String)get_Value(COLUMNNAME_Truck_No);
	}

	/** Set Search Key.
		@param Value 
		Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value)
	{
		if (Value == null)
			throw new IllegalArgumentException ("Value is mandatory.");

		if (Value.length() > 40)
		{
			log.warning("Length > 40 - truncated");
			Value = Value.substring(0, 40);
		}
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue () 
	{
		return (String)get_Value(COLUMNNAME_Value);
	}

	/** Set Weight.
		@param Weight 
		Weight of a product
	  */
	public void setWeight (BigDecimal Weight)
	{
		set_Value (COLUMNNAME_Weight, Weight);
	}

	/** Get Weight.
		@return Weight of a product
	  */
	public BigDecimal getWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Weight.
	@param Weight 
	Weight of a product
  */
	public void setBags_Weight (BigDecimal Weight)
	{
		set_Value (COLUMNNAME_Bags_Weight, Weight);
	}

	/** Get Weight.
	@return Weight of a product
	 */
	public BigDecimal getBags_Weight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Bags_Weight);
		if (bd == null)
		 return Env.ZERO;
	return bd;
	}
	//===============================================Ayesha 13/06/2020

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
	
	
	/** Set Description Only.
	@param IsDescription 
	if true, the line is just description and no transaction
  */
	public void setIsDrier (boolean IsDrier)
	{
		set_Value (COLUMNNAME_IsDrier, Boolean.valueOf(IsDrier));
	}
	
	/** Get Description Only.
		@return if true, the line is just description and no transaction
	  */
	public boolean IsDrier () 
	{
		Object oo = get_Value(COLUMNNAME_IsDrier);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	//===============================================Ayesha 13/06/2020
	
	/** Set Bags' weight.
	@param loading_cost Bags' weight	  */
	public void setdeductedTK (BigDecimal deductedTK)
	{
		set_Value (COLUMNNAME_deductedTK, deductedTK);
	}

	/** Get Bags' weight.
	@return Bags' weight	  */
	public BigDecimal getdeductedTK () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_deductedTK);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	/** Set Bags' weight.
	@param loading_cost Bags' weight	  */
	public void setUnloadingChargePerKG (BigDecimal UnloadingChargePerKG)
	{
		set_Value (COLUMNNAME_UnloadingChargePerKG, UnloadingChargePerKG);
	}

	/** Get Bags' weight.
	@return Bags' weight	  */
	public BigDecimal getUnloadingChargePerKG () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_UnloadingChargePerKG);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	
	
	
	
}

