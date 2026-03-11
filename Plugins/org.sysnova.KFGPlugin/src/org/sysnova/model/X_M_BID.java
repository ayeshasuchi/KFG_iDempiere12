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

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for M_BID
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_M_BID extends PO implements I_M_BID, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_M_BID (Properties ctx, int M_BID_ID, String trxName)
    {
      super (ctx, M_BID_ID, trxName);
      /** if (M_BID_ID == 0)
        {
			setM_BID_ID (0);
			setName (null);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_M_BID (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_M_BID[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Decision date.
		@param DecisionDate Decision date	  */
	public void setDecisionDate (Timestamp DecisionDate)
	{
		set_Value (COLUMNNAME_DecisionDate, DecisionDate);
	}

	/** Get Decision date.
		@return Decision date	  */
	public Timestamp getDecisionDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_DecisionDate);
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
	
	
	/** Set MZBid_ID.
	@param MZBid_ID 
	Optional short description of the record
  */
	public void setMZBid_ID (String MZBid_ID)
	{
	
		if (MZBid_ID != null && MZBid_ID.length() <= 10)
		{
			
			set_Value (COLUMNNAME_MZBid_ID, MZBid_ID);
		}
		
	}

	/** Get MZBid_ID.
		@return Optional short description of the record
	  */
	public String getMZBid_ID () 
	{
		return (String)get_Value(COLUMNNAME_MZBid_ID);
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

	/** Set M_BID.
		@param M_BID_ID M_BID	  */
	public void setM_BID_ID (int M_BID_ID)
	{
		if (M_BID_ID < 1)
			 throw new IllegalArgumentException ("M_BID_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_M_BID_ID, Integer.valueOf(M_BID_ID));
	}

	/** Get M_BID.
		@return M_BID	  */
	public int getM_BID_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_BID_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** M_Product_Type AD_Reference_ID=1000037 */
	public static final int M_PRODUCT_TYPE_AD_Reference_ID=1000037;
	/** Cull Bird = C */
	public static final String M_PRODUCT_TYPE_CullBird = "C";
	/**  Egg = E  */
	public static final String M_PRODUCT_TYPE_Egg = "E";
	/** Broiler Feed = B */
	public static final String M_PRODUCT_TYPE_BroilerFeed = "B";
	/** Set M_Product_Type.
		@param M_Product_Type M_Product_Type	  */
	public void setM_Product_Type (String M_Product_Type)
	{

		// if (M_Product_Type == null || M_Product_Type.equals("C") || M_Product_Type.equals("EW")  || M_Product_Type.equals("EB")  || M_Product_Type.equals("EBG")  || M_Product_Type.equals("B")); else throw new IllegalArgumentException ("M_Product_Type Invalid value - " + M_Product_Type + " - Reference_ID=1000037 - C - E  - B");
		// if (M_Product_Type == null || M_Product_Type.equals("C") || M_Product_Type.equals("EBA") || M_Product_Type.equals("EWA") || M_Product_Type.equals("EBR") || M_Product_Type.equals("EWR") || M_Product_Type.equals("EBS") || M_Product_Type.equals("EBF") || M_Product_Type.equals("EWS") || M_Product_Type.equals("EW")  || M_Product_Type.equals("EB") || M_Product_Type.equals("EBD") || M_Product_Type.equals("EWD")  || M_Product_Type.equals("EBG") || M_Product_Type.equals("EBN") || M_Product_Type.equals("EWN")  || M_Product_Type.equals("BD") || M_Product_Type.equals("BC")|| M_Product_Type.equals("MZ") || M_Product_Type.equals("BCR") || M_Product_Type.equals("BLR") || M_Product_Type.equals("BCN") || M_Product_Type.equals("BLN")); else throw new IllegalArgumentException ("M_Product_Type Invalid value - " + M_Product_Type + " - Reference_ID=1000037 - C - E  - B");
		if (M_Product_Type != null && M_Product_Type.length() > 6)
		{
			log.warning("Length > 6 - truncated");
			M_Product_Type = M_Product_Type.substring(0, 6);
		}
		set_Value (COLUMNNAME_M_Product_Type, M_Product_Type);
	}

	/** Get M_Product_Type.
		@return M_Product_Type	  */
	public String getM_Product_Type () 
	{
		return (String)get_Value(COLUMNNAME_M_Product_Type);
	}

	/** Set Name.
		@param Name 
		Alphanumeric identifier of the entity
	  */
	public void setName (String Name)
	{
		if (Name == null)
			throw new IllegalArgumentException ("Name is mandatory.");

		if (Name.length() > 60)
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

	/** Set Priceoffer.
		@param Priceoffer 
		Priceoffer
	  */
	public void setPriceoffer (BigDecimal Priceoffer)
	{
		set_Value (COLUMNNAME_Priceoffer, Priceoffer);
	}

	/** Get Priceoffer.
		@return Priceoffer
	  */
	public BigDecimal getPriceoffer () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Priceoffer);
		if (bd == null)
			 return Env.ZERO;
		return bd;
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
	
	/** Set Quantity.
	@param Qty 
	Quantity
  */
	public void setsalableQty (BigDecimal salableQty)
	{
		set_Value (COLUMNNAME_salableQty, salableQty);
	}
	
	/** Get Quantity.
		@return Quantity
	  */
	public BigDecimal getsalableQty () 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_salableQty);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
	/** Set Quantity.
	@param Qty 
	Quantity
	*/
	public void setapprovedRate (BigDecimal approvedRate)
	{
	set_Value (COLUMNNAME_approvedRate, approvedRate);
	}
	
	/** Get Quantity.
	@return Quantity
	*/
	public BigDecimal getapprovedRate () 
	{
	BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_approvedRate);
	if (bd == null)
		 return Env.ZERO;
	return bd;
	}
	
	//============by ayesha
	/** Set Location.
	@param BID_Partner_Location Location	  */
	public void setBID_Partner_Location (String BID_Partner_Location)
	{
	
		set_Value (COLUMNNAME_BID_Partner_Location, BID_Partner_Location);
	}
	
	/** Get Location.
		@return Location	  */
	public String getBID_Partner_Location () 
	{
		return (String)get_Value(COLUMNNAME_BID_Partner_Location);
	}
	

	/** Set Extended By.
		@param ExtendedBy_ID Extended By	  */
	public void setExtendedBy_ID (int ExtendedBy_ID)
	{
		if (ExtendedBy_ID < 1) 
			set_Value (COLUMNNAME_ExtendedBy_ID, null);
		else 
			set_Value (COLUMNNAME_ExtendedBy_ID, Integer.valueOf(ExtendedBy_ID));
	}

	/** Get Extended By.
		@return Extended By	  */
	public int getExtendedBy_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_ExtendedBy_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Extended Date.
	@param Extendedby_Date Extended Date	  */
	public void setExtendedby_Date (Timestamp Extendedby_Date)
	{
		set_Value (COLUMNNAME_Extendedby_Date, Extendedby_Date);
	}
	
	/** Get Extended Date.
		@return Extended Date	  */
	public Timestamp getExtendedby_Date () 
	{
		return (Timestamp)get_Value(COLUMNNAME_Extendedby_Date);
	}

	/** Set Extended Time.
		@param ExtendedTime Extended Time	  */
	public void setExtendedTime (Timestamp ExtendedTime)
	{
		set_Value (COLUMNNAME_ExtendedTime, ExtendedTime);
	}

	/** Get Extended Time.
		@return Extended Time	  */
	public Timestamp getExtendedTime () 
	{
		return (Timestamp)get_Value(COLUMNNAME_ExtendedTime);
	}

	//end
	
	/*
	 * by ayesha@19May2024@ for saving sms 
	 */
	public void setBIDSMS (String BIDSMS)
	{
        set_Value (COLUMNNAME_BIDSMS, BIDSMS);
	}
	
	public String getBIDSMS () 
	{
		return (String)get_Value(COLUMNNAME_BIDSMS);
	}
	//end
	
	//===Added by Shusmita on 2024-07-08
	
	/** Set delivery_org_ID.
	@param delivery_org_ID	  */
	public void setdelivery_org_ID (int delivery_org_ID)
	{
		set_ValueNoCheck (COLUMNNAME_delivery_org_ID, Integer.valueOf(delivery_org_ID));
	}
	
	/** Get delivery_org_ID.
		@return delivery_org_ID	  */
	public int getdelivery_org_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_delivery_org_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set farm_org_ID.
	@param farm_org_ID	  */
	public void setfarm_org_ID (int farm_org_ID)
	{
		set_ValueNoCheck (COLUMNNAME_farm_org_ID, Integer.valueOf(farm_org_ID));
	}
	
	/** Get farm_org_ID.
		@return farm_org_ID	  */
	public int getfarm_org_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_farm_org_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set IsConfirmed.
	@param IsConfirmed 
	The document has been Confirmed
  */
	public void setIsConfirmed (boolean IsConfirmed)
	{
		set_Value (COLUMNNAME_IsConfirmed, Boolean.valueOf(IsConfirmed));
	}
	
	/** Get IsConfirmed.
		@return The document has been Confirmed
	  */
	public boolean IsConfirmed () 
	{
		Object oo = get_Value(COLUMNNAME_IsConfirmed);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	@Override
	public void setReq_DocumentNo (String Req_DocumentNo)
	{
		set_ValueNoCheck (COLUMNNAME_Req_DocumentNo, Req_DocumentNo);
	}

	/** Get Document No.
		@return Document sequence number of the document
	  */
	@Override
	public String getReq_DocumentNo ()
	{
		return (String)get_Value(COLUMNNAME_Req_DocumentNo);
	}
	
	//===End by Shusmita
}
