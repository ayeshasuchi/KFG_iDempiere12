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
package org.sysnova.model;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.util.Env;
import org.compiere.model.I_C_BPartner;
import org.compiere.model.I_C_Order;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for M_BIDLine
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_M_BIDLine extends PO implements I_M_BIDLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_M_BIDLine (Properties ctx, int M_BIDLine_ID, String trxName)
    {
      super (ctx, M_BIDLine_ID, trxName);
      /** if (M_BIDLine_ID == 0)
        {
			setM_BIDLine_ID (0);
        } */
    }

    /** Load Constructor */
    public X_M_BIDLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_M_BIDLine[")
        .append(get_ID()).append("]");
      return sb.toString();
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
			set_Value (COLUMNNAME_C_Order_ID, null);
		else 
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

	/** Set inbox_id.
		@param inbox_id 
		inbox_id
	  */
	public void setinbox_id (int inbox_id)
	{
		set_Value (COLUMNNAME_inbox_id, Integer.valueOf(inbox_id));
	}

	/** Get inbox_id.
		@return inbox_id
	  */
	public int getinbox_id () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_inbox_id);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_BID_ID.
		@param M_BID_ID M_BID_ID	  */
	public void setM_BID_ID (int M_BID_ID)
	{
		if (M_BID_ID < 1) 
			set_ValueNoCheck (COLUMNNAME_M_BID_ID, null);
		else 
			set_ValueNoCheck (COLUMNNAME_M_BID_ID, Integer.valueOf(M_BID_ID));
	}

	/** Get M_BID_ID.
		@return M_BID_ID	  */
	public int getM_BID_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BID_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set M_BIDLine_ID.
		@param M_BIDLine_ID M_BIDLine_ID	  */
	public void setM_BIDLine_ID (int M_BIDLine_ID)
	{
		if (M_BIDLine_ID < 1)
			 throw new IllegalArgumentException ("M_BIDLine_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_M_BIDLine_ID, Integer.valueOf(M_BIDLine_ID));
	}

	/** Get M_BIDLine_ID.
		@return M_BIDLine_ID	  */
	public int getM_BIDLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BIDLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set outbox_id.
		@param outbox_id 
		outbox_id
	  */
	public void setoutbox_id (int outbox_id)
	{
		set_Value (COLUMNNAME_outbox_id, Integer.valueOf(outbox_id));
	}

	/** Get outbox_id.
		@return outbox_id
	  */
	public int getoutbox_id () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_outbox_id);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set sent_outbox_id.
	@param outbox_id 
	outbox_id
   */
	public void setsent_outbox_id (int outbox_id)
	{
		set_Value (COLUMNNAME_sent_outbox_id, Integer.valueOf(outbox_id));
	}
	
	/** Get sent_outbox_id.
		@return outbox_id
	  */
	public int getsent_outbox_id () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_sent_outbox_id);
		if (ii == null)
			 return 0;
		return ii.intValue();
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

	/** Set Quantity to Order.
		@param QtyToOrder Quantity to Order	  */
	public void setQtyToOrder (BigDecimal QtyToOrder)
	{
		set_Value (COLUMNNAME_QtyToOrder, QtyToOrder);
	}

	/** Get Quantity to Order.
		@return Quantity to Order	  */
	public BigDecimal getQtyToOrder () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_QtyToOrder);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set Additional Qty to Order.
	@param QtyToOrder Quantity to Order	  */
	public void setAdditionalQty (BigDecimal AdditionalQty)
	{
		set_Value (COLUMNNAME_AdditionalQty, AdditionalQty);
	}
	
	/** Get Quantity to Order.
		@return Quantity to Order	  */
	public BigDecimal getAdditionalQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_AdditionalQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	

	/** Set Rate.
		@param Rate 
		Rate or Tax or Exchange
	  */
	public void setRate (BigDecimal Rate)
	{
		set_Value (COLUMNNAME_Rate, Rate);
	}

	/** Get Rate.
		@return Rate or Tax or Exchange
	  */
	public BigDecimal getRate () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Rate);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	
	/** Set NegotiatePrice.
	@param NegotiatePrice 
	Rate or Tax or Exchange
  */
	public void setNegotiatePrice (BigDecimal negotiateprice)
	{
		set_Value (COLUMNNAME_NegotiatePrice, negotiateprice);
	}
	
		/** Get NegotiatePrice.
			@return Rate or Tax or Exchange
		  */
	public BigDecimal getNegotiatePrice () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_NegotiatePrice);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set ReceiveDate.
		@param ReceiveDate 
		ReceiveDate
	  */
	public void setReceiveDate (Timestamp ReceiveDate)
	{
		set_Value (COLUMNNAME_ReceiveDate, ReceiveDate);
	}

	/** Get ReceiveDate.
		@return ReceiveDate
	  */
	public Timestamp getReceiveDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ReceiveDate);
	}

	/** Set SendDate.
		@param SendDate 
		SendDate
	  */
	public void setSendDate (Timestamp SendDate)
	{
		set_Value (COLUMNNAME_SendDate, SendDate);
	}

	/** Get SendDate.
		@return SendDate
	  */
	public Timestamp getSendDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_SendDate);
	}
	
	//====Added by Shusmita on 2024-05-26
	
	/** Set appReply_ID.
	@param appReply_ID 
	appReply_ID
	 */
	public void setappReply_ID (int appReply_ID)
	{
		set_Value (COLUMNNAME_appReply_ID, Integer.valueOf(appReply_ID));
	}
	
	/** Get appReply_ID.
		@return appReply_ID
	  */
	public int getappReply_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_appReply_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	public void setOTP (String OTP)
    {
        set_Value (COLUMNNAME_OTP, OTP);
    }
    
    public String getOTP ()
    {
        return (String)get_Value(COLUMNNAME_OTP);
    }

    /** Set Symbol.
		@param UOMSymbol 
		Symbol for a Unit of Measure
	  */
	public void setUOMSymbol (String UOMSymbol)
	{
		set_ValueNoCheck (COLUMNNAME_UOMSymbol, UOMSymbol);
	}

	/** Get Symbol.
		@return Symbol for a Unit of Measure
	  */
	public String getUOMSymbol () 
	{
		return (String)get_Value(COLUMNNAME_UOMSymbol);
	}
}
