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

import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for KFG_Sms
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_KFG_Sms extends PO implements I_KFG_Sms, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_KFG_Sms (Properties ctx, int KFG_Sms_ID, String trxName)
    {
      super (ctx, KFG_Sms_ID, trxName);
      /** if (KFG_Sms_ID == 0)
        {
			setIsSent (false);
// N
			setKFG_Sms_ID (0);
			setPhoneNumber (null);
			setTextMsg (null);
        } */
    }

    /** Load Constructor */
    public X_KFG_Sms (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_KFG_Sms[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set IsSent.
		@param IsSent IsSent	  */
	public void setIsSent (boolean IsSent)
	{
		set_ValueNoCheck (COLUMNNAME_IsSent, Boolean.valueOf(IsSent));
	}

	/** Get IsSent.
		@return IsSent	  */
	public boolean isSent () 
	{
		Object oo = get_Value(COLUMNNAME_IsSent);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Send sms to partner.
		@param KFG_Sms_ID Send sms to partner	  */
	public void setKFG_Sms_ID (int KFG_Sms_ID)
	{
		if (KFG_Sms_ID < 1)
			 throw new IllegalArgumentException ("KFG_Sms_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_KFG_Sms_ID, Integer.valueOf(KFG_Sms_ID));
	}

	/** Get Send sms to partner.
		@return Send sms to partner	  */
	public int getKFG_Sms_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_KFG_Sms_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Not_After.
		@param Not_After 
		Additional Name
	  */
	public void setNot_After (String Not_After)
	{

		if (Not_After != null && Not_After.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			Not_After = Not_After.substring(0, 10);
		}
		set_Value (COLUMNNAME_Not_After, Not_After);
	}

	/** Get Not_After.
		@return Additional Name
	  */
	public String getNot_After () 
	{
		return (String)get_Value(COLUMNNAME_Not_After);
	}

	/** Set Not_Before.
		@param Not_Before 
		Alphanumeric identifier of the entity
	  */
	public void setNot_Before (String Not_Before)
	{

		if (Not_Before != null && Not_Before.length() > 10)
		{
			log.warning("Length > 10 - truncated");
			Not_Before = Not_Before.substring(0, 10);
		}
		set_Value (COLUMNNAME_Not_Before, Not_Before);
	}

	/** Get Not_Before.
		@return Alphanumeric identifier of the entity
	  */
	public String getNot_Before () 
	{
		return (String)get_Value(COLUMNNAME_Not_Before);
	}

	/** Set Phone Number.
		@param PhoneNumber Phone Number	  */
	public void setPhoneNumber (String PhoneNumber)
	{
		if (PhoneNumber == null)
			throw new IllegalArgumentException ("PhoneNumber is mandatory.");

		if (PhoneNumber.length() > 30)
		{
			log.warning("Length > 30 - truncated");
			PhoneNumber = PhoneNumber.substring(0, 30);
		}
		set_Value (COLUMNNAME_PhoneNumber, PhoneNumber);
	}

	/** Get Phone Number.
		@return Phone Number	  */
	public String getPhoneNumber () 
	{
		return (String)get_Value(COLUMNNAME_PhoneNumber);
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

	/** Set Send Message.
		@param Processing Send Message	  */
	public void setProcessing (boolean Processing)
	{
		set_Value (COLUMNNAME_Processing, Boolean.valueOf(Processing));
	}

	/** Get Send Message.
		@return Send Message	  */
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

	/** Set SMS ID.
		@param SMS_ID SMS ID	  */
	public void setSMS_ID (int SMS_ID)
	{
		if (SMS_ID < 1) 
			set_Value (COLUMNNAME_SMS_ID, null);
		else 
			set_Value (COLUMNNAME_SMS_ID, Integer.valueOf(SMS_ID));
	}

	/** Get SMS ID.
		@return SMS ID	  */
	public int getSMS_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_SMS_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Text Message.
		@param TextMsg 
		Text Message
	  */
	public void setTextMsg (String TextMsg)
	{
		if (TextMsg == null)
			throw new IllegalArgumentException ("TextMsg is mandatory.");

		if (TextMsg.length() > 255)
		{
			log.warning("Length > 255 - truncated");
			TextMsg = TextMsg.substring(0, 255);
		}
		set_Value (COLUMNNAME_TextMsg, TextMsg);
	}

	/** Get Text Message.
		@return Text Message
	  */
	public String getTextMsg () 
	{
		return (String)get_Value(COLUMNNAME_TextMsg);
	}
}