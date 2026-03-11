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
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for LT_labTestLine
 *  @author Adempiere (generated) 
 *  @version Release 3.4.2s - $Id$ */
public class X_LT_labTestLine extends PO implements I_LT_labTestLine, I_Persistent 
{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

    /** Standard Constructor */
    public X_LT_labTestLine (Properties ctx, int LT_labTestLine_ID, String trxName)
    {
      super (ctx, LT_labTestLine_ID, trxName);
      /** if (LT_labTestLine_ID == 0)
        {
			setLT_labTestLine_ID (0);
			setLT_Test_Property_ID (0);
			setName (null);
        } */
    }

    /** Load Constructor */
    public X_LT_labTestLine (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_LT_labTestLine[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public I_LT_labTest getLT_labTest() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_LT_labTest.Table_Name);
        I_LT_labTest result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_LT_labTest)constructor.newInstance(new Object[] {getCtx(), new Integer(getLT_labTest_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set LT_labTest.
		@param LT_labTest_ID LT_labTest	  */
	public void setLT_labTest_ID (int LT_labTest_ID)
	{
		if (LT_labTest_ID < 1) 
			set_Value (COLUMNNAME_LT_labTest_ID, null);
		else 
			set_Value (COLUMNNAME_LT_labTest_ID, Integer.valueOf(LT_labTest_ID));
	}

	/** Get LT_labTest.
		@return LT_labTest	  */
	public int getLT_labTest_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_labTest_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set LT_labTestLine.
		@param LT_labTestLine_ID LT_labTestLine	  */
	public void setLT_labTestLine_ID (int LT_labTestLine_ID)
	{
		if (LT_labTestLine_ID < 1)
			 throw new IllegalArgumentException ("LT_labTestLine_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_LT_labTestLine_ID, Integer.valueOf(LT_labTestLine_ID));
	}

	/** Get LT_labTestLine.
		@return LT_labTestLine	  */
	public int getLT_labTestLine_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_labTestLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_LT_Test_Property getLT_Test_Property() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_LT_Test_Property.Table_Name);
        I_LT_Test_Property result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_LT_Test_Property)constructor.newInstance(new Object[] {getCtx(), new Integer(getLT_Test_Property_ID()), get_TrxName()});
        } catch (Exception e) {
	        log.log(Level.SEVERE, "(id) - Table=" + Table_Name + ",Class=" + clazz, e);
	        log.saveError("Error", "Table=" + Table_Name + ",Class=" + clazz);
           throw e;
        }
        return result;
    }

	/** Set LT_Test_Property.
		@param LT_Test_Property_ID LT_Test_Property	  */
	public void setLT_Test_Property_ID (int LT_Test_Property_ID)
	{
		if (LT_Test_Property_ID < 1)
			 throw new IllegalArgumentException ("LT_Test_Property_ID is mandatory.");
		set_Value (COLUMNNAME_LT_Test_Property_ID, Integer.valueOf(LT_Test_Property_ID));
	}

	/** Get LT_Test_Property.
		@return LT_Test_Property	  */
	public int getLT_Test_Property_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_LT_Test_Property_ID);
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
		if (Name == null)
			throw new IllegalArgumentException ("Name is mandatory.");

		if (Name.length() > 100)
		{
			log.warning("Length > 100 - truncated");
			Name = Name.substring(0, 100);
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
}