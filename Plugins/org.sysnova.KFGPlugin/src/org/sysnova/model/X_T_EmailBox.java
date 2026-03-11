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
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for T_EmailBox
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_T_EmailBox extends PO implements I_T_EmailBox, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_T_EmailBox (Properties ctx, int T_EmailBox_ID, String trxName)
    {
      super (ctx, T_EmailBox_ID, trxName);
      /** if (T_EmailBox_ID == 0)
        {
			setT_EmailBox_ID (0);
        } */
    }

    /** Load Constructor */
    public X_T_EmailBox (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_T_EmailBox[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set processed_api.
		@param processed_api	  */
	public void setprocessed_api (boolean processed_api)
	{
		set_Value (COLUMNNAME_processed_api, Boolean.valueOf(processed_api));
	}

	/** Get processed_api.
		@return processed_api	  */
	public boolean processed_api () 
	{
		Object oo = get_Value(COLUMNNAME_processed_api);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set Mobile Number.
		@param EMail 
		Mobile Number
	  */
	public void setEMail (String EMail)
	{
		set_Value (COLUMNNAME_EMail, EMail);
	}

	/** Get Mobile Number.
		@return Mobile Number
	  */
	public String getEMail () 
	{
		return (String)get_Value(COLUMNNAME_EMail);
	}



	/** Set T_EmailBox.
		@param T_EmailBox_ID T_EmailBox	  */
	public void setT_EmailBox_ID (int T_EmailBox_ID)
	{
		if (T_EmailBox_ID < 1)
			 throw new IllegalArgumentException ("T_EmailBox_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_T_EmailBox_ID, Integer.valueOf(T_EmailBox_ID));
	}

	/** Get T_EmailBox.
		@return T_EmailBox	  */
	public int getT_EmailBox_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_EmailBox_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	

	@Override
	public void setType(String Type) {	
		
		set_Value (COLUMNNAME_Type, Type);
	}

	@Override
	public String getType() {
		return (String)get_Value(COLUMNNAME_Type);
	}

	@Override
	public void setText(String Text) {	
		
		set_Value (COLUMNNAME_Text, Text);
	}
	@Override
	public String getText() {
		return (String)get_Value(COLUMNNAME_Text);
	}


	
	@Override
	public void setSubject(String Subject) {
		set_Value (COLUMNNAME_Subject, Subject);
		
	}

	@Override
	public String getSubject() {
		return (String)get_Value(COLUMNNAME_Subject);
	}

	@Override
	public void setRecord_ID(int Record_ID) {
		set_Value (COLUMNNAME_Record_ID,Record_ID);
		
	}

	@Override
	public int getRecord_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_Record_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	
	@Override
	public void setErrorMsg(String ErrorMsg) {
		set_Value (COLUMNNAME_ErrorMsg,ErrorMsg);
		
	}

	@Override
	public String getErrorMsg() {
		return (String)get_Value(COLUMNNAME_ErrorMsg);
	}
	

	/** Set IsHtml.
		@param IsHtml	  */
	public void setIsHtml (boolean IsHtml)
	{
		set_Value (COLUMNNAME_IsHtml, Boolean.valueOf(IsHtml));
	}

	/** Get IsHtml.
		@return IsHtml	  */
	public boolean IsHtml () 
	{
		Object oo = get_Value(COLUMNNAME_IsHtml);
		if (oo != null) 
		{
			 if (oo instanceof Boolean) 
				 return ((Boolean)oo).booleanValue(); 
			return "Y".equals(oo);
		}
		return false;
	}
	
	@Override
	public void setAD_User_ID(int AD_User_ID) {
		set_Value (COLUMNNAME_AD_User_ID,AD_User_ID);
		
	}

	@Override
	public int getAD_User_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_AD_User_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	/** Set processedDate.
	 */
	public void setprocessedDate (Timestamp processedDate)
	{
		set_Value (COLUMNNAME_processedDate, processedDate);
	}
	
	/** Get processedDate
	  */
	public Timestamp getprocessedDate () 
	{
		return (Timestamp)get_Value(COLUMNNAME_processedDate);
	}
	
}
