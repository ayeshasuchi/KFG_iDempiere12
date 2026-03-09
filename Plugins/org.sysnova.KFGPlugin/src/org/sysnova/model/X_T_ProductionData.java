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

/** Generated Model for T_ProductionData
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_ProductionData extends PO implements I_T_ProductionData, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_ProductionData (Properties ctx, int T_ProductionData_ID, String trxName)
    {
      super (ctx, T_ProductionData_ID, trxName);
      /** if (T_ProductionData_ID == 0)
        {
			setT_ProductionData_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_ProductionData (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_ProductionData[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Body Weight.
		@param BodyWeight Body Weight	  */
	public void setBodyWeight (BigDecimal BodyWeight)
	{
		set_Value (COLUMNNAME_BodyWeight, BodyWeight);
	}

	/** Get Body Weight.
		@return Body Weight	  */
	public BigDecimal getBodyWeight () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BodyWeight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Day.
		@param Day Day	  */
	public void setDay (int Day)
	{
		if (Day < 0) 
			set_Value (COLUMNNAME_Day, null);
		else 
			set_Value (COLUMNNAME_Day, Integer.valueOf(Day));
	}

	/** Get Day.
		@return Day	  */
	public int getDay () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Day);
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
	
	
	/** Set ProductValue.
		@param ProductValue 
	  */
	public void setProductValue(String ProductValue)
	{
	
		if (ProductValue != null && ProductValue.length() > 40)
		{
			log.warning("Length > 255 - truncated");
			ProductValue = ProductValue.substring(0, 40);
		}
		set_Value (COLUMNNAME_ProductValue, ProductValue);
	}
	
	/** Get ProductValue.
	  */
	public String getProductValue () 
	{
		return (String)get_Value(COLUMNNAME_ProductValue);
	}

	
	/** Set isProcessed.
		@param isProcessed isProcessed	  */
	public void setisProcessed (boolean isProcessed)
	{
		set_Value (COLUMNNAME_isProcessed, Boolean.valueOf(isProcessed));
	}

	/** Get isProcessed.
		@return isProcessed	  */
	public boolean isProcessed () 
	{
		Object oo = get_Value(COLUMNNAME_isProcessed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Light Hours.
		@param Light_Hours 
		Receive  hours of light daily
	  */
	public void setLight_Hours (BigDecimal Light_Hours)
	{
		set_Value (COLUMNNAME_Light_Hours, Light_Hours);
	}

	/** Get Light Hours.
		@return Receive  hours of light daily
	  */
	public BigDecimal getLight_Hours () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Light_Hours);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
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
	public int getM_Inventory_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Inventory_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	public void setM_Inventory_ID (int M_Inventory_ID)
	{
		if (M_Inventory_ID < 1) 
			set_Value (COLUMNNAME_M_Inventory_ID, null);
		else 
			set_Value (COLUMNNAME_M_Inventory_ID, Integer.valueOf(M_Inventory_ID));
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
	
	
	
		/** Set TotalEggQty
	  */
	public void setTotalEggQty (BigDecimal TotalEggQty)
	{
		set_Value (COLUMNNAME_TotalEggQty, TotalEggQty);
	}
	
	/** Get TotalEggQty
	  */
	public BigDecimal getTotalEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TotalEggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
		/** Set SaleQty.
		@param SaleQty 
		
	  */
	public void setSaleQty (BigDecimal SaleQty)
	{
		set_Value (COLUMNNAME_SaleQty, SaleQty);
	}
	
	/** 
	 * Get SaleQty
	  */
	public BigDecimal getSaleQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_SaleQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	
		
		/** Set A_EggQty
		@param A_EggQty A_EggQty	  */
	public void setA_EggQty (BigDecimal A_EggQty)
	{
		set_Value (COLUMNNAME_A_EggQty, A_EggQty);
	}
	
	/** Get A_EggQty
		@return A_EggQty A_EggQty	  */
	public BigDecimal getA_EggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_A_EggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
		
		/** Set B_EggQty
		@param B_EggQty B_EggQty	  */
	public void setB_EggQty (BigDecimal B_EggQty)
	{
		set_Value (COLUMNNAME_B_EggQty, B_EggQty);
	}
	
	/** Get B_EggQty
		@return B_EggQty B_EggQty	  */
	public BigDecimal getB_EggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_B_EggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
		/** Set C_EggQty
		@param C_EggQty C_EggQty	  */
	public void setC_EggQty (BigDecimal C_EggQty)
	{
		set_Value (COLUMNNAME_C_EggQty, C_EggQty);
	}
	
	/** Get C_EggQty
		@return C_EggQty C_EggQty	  */
	public BigDecimal getC_EggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_C_EggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
			
		/** Set BrokenAndCrushedEggQty
		@param BrokenAndCrushedEggQty BrokenAndCrushedEggQty	  */
	public void setBrokenAndCrushedEggQty (BigDecimal BrokenAndCrushedEggQty)
	{
		set_Value (COLUMNNAME_BrokenAndCrushedEggQty, BrokenAndCrushedEggQty);
	}
	
	/** Get BrokenAndCrushedEggQty
		@return BrokenAndCrushedEggQty BrokenAndCrushedEggQty	  */
	public BigDecimal getBrokenAndCrushedEggQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BrokenAndCrushedEggQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
		
	
	
		
		/** Set MovementQty.
		@param MovementQty 
		
	  */
	public void setMovementQty (BigDecimal MovementQty)
	{
		set_Value (COLUMNNAME_MovementQty, MovementQty);
	}
	
	/** Get MovementQty..
		
	  */
	public BigDecimal getMovementQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MovementQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
			

	/** Set maxtemp.
		@param maxtemp maxtemp	  */
	public void setmaxtemp (BigDecimal maxtemp)
	{
		set_Value (COLUMNNAME_maxtemp, maxtemp);
	}

	/** Get maxtemp.
		@return maxtemp	  */
	public BigDecimal getmaxtemp () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_maxtemp);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	
	
	/** Set flock.
	@param  flock	  */
	public void setFlock (String Flock)
	{
		set_Value (COLUMNNAME_Flock, Flock);
	}
	
	/** Get flock.
		@return 	  */
	public String getFlock () 
	{
		return (String)get_Value(COLUMNNAME_Flock);
	}
	
	
	
	

	/** Set mintemp.
		@param mintemp mintemp	  */
	public void setmintemp (BigDecimal mintemp)
	{
		set_Value (COLUMNNAME_mintemp, mintemp);
	}

	/** Get mintemp.
		@return mintemp	  */
	public BigDecimal getmintemp () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_mintemp);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Mortality Quantity.
		@param MortalityQty 
		MortalityQty
	  */
	public void setMortalityQty (BigDecimal MortalityQty)
	{
		set_Value (COLUMNNAME_MortalityQty, MortalityQty);
	}

	/** Get Mortality Quantity.
		@return MortalityQty
	  */
	public BigDecimal getMortalityQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MortalityQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	public I_M_Product getM_Product() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_Product.Table_Name);
        I_M_Product result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Product)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_Product_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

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

	public org.eevolution.model.I_PP_Order getPP_Order() throws Exception 
    {
        Class<?> clazz = MTable.getClass(org.eevolution.model.I_PP_Order.Table_Name);
        org.eevolution.model.I_PP_Order result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (org.eevolution.model.I_PP_Order)constructor.newInstance(new Object[] {getCtx(), new Integer(getPP_Order_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set Manufacturing Order.
		@param PP_Order_ID 
		Manufacturing Order
	  */
	public void setPP_Order_ID (int PP_Order_ID)
	{
		if (PP_Order_ID < 1) 
			set_Value (COLUMNNAME_PP_Order_ID, null);
		else 
			set_Value (COLUMNNAME_PP_Order_ID, Integer.valueOf(PP_Order_ID));
	}

	/** Get Manufacturing Order.
		@return Manufacturing Order
	  */
	public int getPP_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_PP_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set On Hand Quantity.
		@param QtyOnHand 
		On Hand Quantity
	  */
	public void setQty (BigDecimal QtyOnHand)
	{
		set_Value (COLUMNNAME_Qty, QtyOnHand);
	}

	/** Get On Hand Quantity.
		@return On Hand Quantity
	  */
	public BigDecimal getQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Qty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Date.
		@param T_Date Date	  */
	public void setT_Date (Timestamp T_Date)
	{
		set_Value (COLUMNNAME_T_Date, T_Date);
	}

	/** Get Date.
		@return Date	  */
	public Timestamp getT_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_T_Date);
	}

	/** Set T_ProductionData.
		@param T_ProductionData_ID T_ProductionData	  */
	public void setT_ProductionData_ID (int T_ProductionData_ID)
	{
		if (T_ProductionData_ID < 1)
			 throw new IllegalArgumentException ("T_ProductionData_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_ProductionData_ID, Integer.valueOf(T_ProductionData_ID));
	}

	/** Get T_ProductionData.
		@return T_ProductionData	  */
	public int getT_ProductionData_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProductionData_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Uniformity.
		@param Uniformity Uniformity	  */
	public void setUniformity (BigDecimal Uniformity)
	{
		set_Value (COLUMNNAME_Uniformity, Uniformity);
	}

	/** Get Uniformity.
		@return Uniformity	  */
	public BigDecimal getUniformity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Uniformity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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

	/** Set Water_consumption.
		@param Water_consumption Water_consumption	  */
	public void setWater_consumption (BigDecimal Water_consumption)
	{
		set_Value (COLUMNNAME_Water_consumption, Water_consumption);
	}

	/** Get Water_consumption.
		@return Water_consumption	  */
	public BigDecimal getWater_consumption () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Water_consumption);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	//@Ayesha 17/12/2019
	
	
	/** Set AppExp
	@param AppExp Approximate Expectation	  */
	public void setAppExp (BigDecimal AppExp)
	{
		set_Value (COLUMNNAME_AppExp, AppExp);
	}
	
	/** Get AppExp.
		@return AppExp	  */
	public BigDecimal getAppExp () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AppExp);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set CrackedQty
	@param CrackedQty	  */
	public void setCrackedQty (BigDecimal CrackedQty)
	{
		set_Value (COLUMNNAME_CrackedQty, CrackedQty);
	}
	
	/** Get CrackedQty.
		@return CrackedQty	  */
	public BigDecimal getCrackedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CrackedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set DamagedQty
	@param DamagedQty	  */
	public void setDamagedQty (BigDecimal DamagedQty)
	{
		set_Value (COLUMNNAME_DamagedQty, DamagedQty);
	}
	
	/** Get DamagedQty.
		@return DamagedQty	  */
	public BigDecimal getDamagedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_DamagedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set CandlingQty
	@param CandlingQty	  */
	public void setCandlingQty (BigDecimal CandlingQty)
	{
		set_Value (COLUMNNAME_CandlingQty, CandlingQty);
	}
	
	/** Get CandlingQty.
		@return CandlingQty	  */
	public BigDecimal getCandlingQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_CandlingQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	
	/** Set UnhatchedQty
	@param UnhatchedQty	  */
	public void setUnhatchedQty (BigDecimal UnhatchedQty)
	{
		set_Value (COLUMNNAME_UnhatchedQty, UnhatchedQty);
	}
	
	/** Get UnhatchedQty.
		@return UnhatchedQty	  */
	public BigDecimal getUnhatchedQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_UnhatchedQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set BurstQty
	@param BurstQty	  */
	public void setBurstQty (BigDecimal BurstQty)
	{
		set_Value (COLUMNNAME_BurstQty, BurstQty);
	}
	
	/** Get BurstQty.
		@return BurstQty	  */
	public BigDecimal getBurstQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BurstQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set ChickA
	@param ChickA	  */
	public void setChickA (BigDecimal ChickA)
	{
		set_Value (COLUMNNAME_ChickA, ChickA);
	}
	
	/** Get ChickA.
		@return ChickA	  */
	public BigDecimal getChickA () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ChickA);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set ChickB
	@param ChickB	  */
	public void setChickB (BigDecimal ChickB)
	{
		set_Value (COLUMNNAME_ChickB, ChickB);
	}
	
	/** Get ChickB.
		@return ChickB	  */
	public BigDecimal getChickB () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ChickB);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set ChickC
	@param ChickC	  */
	public void setChickC (BigDecimal ChickC)
	{
		set_Value (COLUMNNAME_ChickC, ChickC);
	}
	
	/** Get ChickC.
		@return ChickC	  */
	public BigDecimal getChickC () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ChickC);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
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

	@Override
	public void setM_Product000_ID(int M_Product000_ID) {
		set_Value (COLUMNNAME_M_Product000_ID, M_Product000_ID);		
	}

	@Override
	public int getM_Product000_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Product000_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Override
	public void setConvertedBirdQty(BigDecimal ConvertedBirdQty) {
		set_Value (COLUMNNAME_ConvertedBirdQty, ConvertedBirdQty);		
	}

	@Override
	public BigDecimal getConvertedBirdQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ConvertedBirdQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setAvgMeatQty(BigDecimal AvgMeatQty) {
		set_Value (COLUMNNAME_AvgMeatQty, AvgMeatQty);			
	}
	
	@Override
	public BigDecimal getAvgMeatQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AvgMeatQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	

	@Override
	public void setToatalMeatQty(BigDecimal ToatalMeatQty) {
		set_Value (COLUMNNAME_ToatalMeatQty, ToatalMeatQty);			
	}

	@Override
	public BigDecimal getToatalMeatQty() {
		
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ToatalMeatQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setM_Production_ID(int M_Production_ID) {
		set_Value (COLUMNNAME_M_Production_ID, M_Production_ID);				
	}

	@Override
	public int getM_Production_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Production_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	@Override
	public void setM_Movement_ID(int M_Movement_ID) {
		set_Value (COLUMNNAME_M_Movement_ID, M_Movement_ID);
		
	}

	@Override
	public int getM_Movement_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_M_Movement_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}	
	
	public void setSetter_ID(int setter_id) 
	{
		set_Value (COLUMNNAME_setter_id, Integer.valueOf(setter_id));		
	}

	public int getSetter_ID() {

		Integer ii = (Integer)get_Value(COLUMNNAME_setter_id);
		if (ii == null)
			 return 0;
		return ii.intValue();

	}
	public I_M_Locator getSetter() throws Exception {
        Class<?> clazz = MTable.getClass(I_M_Locator.Table_Name);
        I_M_Locator result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Locator)constructor.newInstance(new Object[] {getCtx(), new Integer(getSetter_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
	}

	public void setHatcher_ID(int hatcher_id) {
		// TODO Auto-generated method stub
		if (hatcher_id < 1) 
			set_Value (COLUMNNAME_hatcher_id, null);
		else 
			set_Value (COLUMNNAME_hatcher_id, Integer.valueOf(hatcher_id));
		
	}

	public int getHatcher_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_hatcher_id);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_M_Locator getHatcher() throws Exception {
        Class<?> clazz = MTable.getClass(I_M_Locator.Table_Name);
        I_M_Locator result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_Locator)constructor.newInstance(new Object[] {getCtx(), new Integer(getHatcher_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
	}
//--------------------------------------------------
	@Override
	public void setFemaleAQty(BigDecimal FemaleAQty) {
		set_Value (COLUMNNAME_FemaleAQty, FemaleAQty);
		
	}

	@Override
	public BigDecimal getFemaleAQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FemaleAQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setFemaleBPQty(BigDecimal FemaleBPQty) {
		set_Value (COLUMNNAME_FemaleBPQty, FemaleBPQty);
		
	}

	@Override
	public BigDecimal getFemaleBPQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FemaleBPQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setMaleAComQty(BigDecimal MaleAComQty) {
		set_Value (COLUMNNAME_MaleAComQty, MaleAComQty);
		
	}

	@Override
	public BigDecimal getMaleAComQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MaleAComQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setMaleBPPlusQty(BigDecimal MaleBPPlusQty) {
		set_Value (COLUMNNAME_MaleBPPlusQty, MaleBPPlusQty);
		
	}

	@Override
	public BigDecimal getMaleBPPlusQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MaleBPPlusQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setMaleBQty(BigDecimal MaleBQty) {
		set_Value (COLUMNNAME_MaleBQty, MaleBQty);
		
	}

	@Override
	public BigDecimal getMaleBQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MaleBQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setMaleAQty(BigDecimal MaleAQty) {
		set_Value (COLUMNNAME_MaleAQty, MaleAQty);
		
	}

	@Override
	public BigDecimal getMaleAQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MaleAQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setMaleBPQty(BigDecimal MaleBPQty) {
		set_Value (COLUMNNAME_MaleBPQty, MaleBPQty);
		
	}

	@Override
	public BigDecimal getMaleBPQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_MaleBPQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setFemaleAComQty(BigDecimal FemaleAComQty) {
		set_Value (COLUMNNAME_FemaleAComQty, FemaleAComQty);
		
	}

	@Override
	public BigDecimal geFemaleAComQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FemaleAComQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setFemaleBPPlusQty(BigDecimal FemaleBPPlusQty) {
		set_Value (COLUMNNAME_FemaleBPPlusQty, FemaleBPPlusQty);
		
	}

	@Override
	public BigDecimal geFemaleBPPlusQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FemaleBPPlusQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setFemaleBQty(BigDecimal FemaleBQty) {
		set_Value (COLUMNNAME_FemaleBQty, FemaleBQty);
		
	}

	@Override
	public BigDecimal geFemaleBQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_FemaleBQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setPrice(BigDecimal Price) {
		set_Value (COLUMNNAME_Price, Price);
		
	}

	@Override
	public BigDecimal getPrice() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Price);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setWeight(BigDecimal Weight) {
		set_Value (COLUMNNAME_Weight, Weight);
		
	}

	@Override
	public BigDecimal getWeight() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Weight);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setConvertedMeatQty(BigDecimal ConvertedMeatQty) {
		// TODO Auto-generated method stub
		set_Value (COLUMNNAME_ConvertedMeatQty, ConvertedMeatQty);
	}

	@Override
	public BigDecimal getConvertedMeatQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_ConvertedMeatQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Manufacturing Order.
	@param MS_PP_Order_ID 
	Manufacturing Order
  */
	public void setMS_PP_Order_ID (int MS_PP_Order_ID)
	{
		if (MS_PP_Order_ID < 1) 
			set_Value (COLUMNNAME_MS_PP_Order_ID, null);
		else 
			set_Value (COLUMNNAME_MS_PP_Order_ID, Integer.valueOf(MS_PP_Order_ID));
	}
	
	/** Get Manufacturing Order.
		@return Manufacturing Order
	  */
	public int getMS_PP_Order_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_MS_PP_Order_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	//=========================com egg
	@Override
	public void setAComQty(BigDecimal AComQty) {
		set_Value (COLUMNNAME_AComQty, AComQty);
		
	}

	@Override
	public BigDecimal getAComQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AComQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setBComQty(BigDecimal BComQty) {
		set_Value (COLUMNNAME_BComQty, BComQty);
		
	}

	@Override
	public BigDecimal getBComQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BComQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	@Override
	public void setBPComQty(BigDecimal BPComQty) {
		set_Value (COLUMNNAME_BPComQty, BPComQty);
		
	}

	@Override
	public BigDecimal getBPComQty() {
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_BPComQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	//================================
	
	/** Set Invoice.
	@param C_Invoice_ID 
	Invoice Identifier
  */
	public void setC_Invoice_ID (int C_Invoice_ID)
	{
		if (C_Invoice_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_C_Invoice_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_C_Invoice_ID, Integer.valueOf(C_Invoice_ID));
	}
	
	/** Get Invoice.
		@return Invoice Identifier
	  */
	public int getC_Invoice_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_Invoice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	@Override
	public void setM_AttributeSetInstanceTo_ID(int M_AttributeSetInstanceTo_ID) {
		if (M_AttributeSetInstanceTo_ID < 1) 
			set_Value (COLUMNNAME_M_AttributeSetInstanceTo_ID, null);
		else 
			set_Value (COLUMNNAME_M_AttributeSetInstanceTo_ID, Integer.valueOf(M_AttributeSetInstanceTo_ID));
		
	}

	@Override
	public int getM_AttributeSetInstanceTo_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_M_AttributeSetInstanceTo_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	public void seteggwght (BigDecimal eggwght)
	{
		set_Value (COLUMNNAME_eggwght, eggwght);
	}

	/** Get eggwght.
		@return eggwght	  */
	public BigDecimal geteggwght () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_eggwght);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public void setBatchNo (String BatchNo)
	{

		if (BatchNo != null && BatchNo.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			BatchNo = BatchNo.substring(0, 255);
		}
		set_Value (COLUMNNAME_BatchNo, BatchNo);
	}

	/** Get BatchNo.
		@return Optional short BatchNo of the record
	  */
	public String getBatchNo () 

	{
		return (String)get_Value(COLUMNNAME_BatchNo);
	}
	public void setProcessed (boolean Processed)
	{
		set_Value (COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/** Get Processed.
		@return The document has been processed
	  */
	public boolean isProcessd () 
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
	/** Set isProcessed.
	@param isProcessed isProcessed	  */
	public void setIsCalculated (boolean IsCalculated)
	{
		set_Value (COLUMNNAME_IsCalculated, Boolean.valueOf(IsCalculated));
	}
	
	/** Get isProcessed.
		@return isProcessed	  */
	public boolean IsCalculated () 
	{
		Object oo = get_Value(COLUMNNAME_IsCalculated);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	public void setUsageQuantity (BigDecimal UsageQuantity)
	{
		set_Value (COLUMNNAME_UsageQuantity, UsageQuantity);
	}

	/** Get Body Weight.
		@return Body Weight	  */
	public BigDecimal getUsageQuantity () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_UsageQuantity);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	public void setReference (int Reference)
	{
		if (Reference < 1) 
			set_Value (COLUMNNAME_Reference, null);
		else 
			set_Value (COLUMNNAME_Reference, Integer.valueOf(Reference));
	}
	
	/** Get Manufacturing Order.
		@return Manufacturing Order
	  */
	public int getReference () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_Reference);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
}
