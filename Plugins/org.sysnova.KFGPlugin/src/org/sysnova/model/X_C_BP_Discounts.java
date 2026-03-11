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
import java.util.Properties;
import java.util.logging.Level;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.model.I_C_BPartner;
import org.compiere.model.I_M_DiscountSchema;
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for C_BP_Discounts
 *  @author Mishu (written)
 *  @date   19 june 2008 
 *  @version Release 3.4.0s - $Id$ */
public class X_C_BP_Discounts extends PO implements I_C_BP_Discounts, I_Persistent 
{

	/**
	 *
	 */

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;


	/** Standard Constructor */
    //public X_C_BP_Discounts (Properties ctx, int M_DiscountSchemaBreak_ID, String trxName)
	//public X_C_BP_Discounts (Properties ctx,String trxName)
	public X_C_BP_Discounts (Properties ctx, int C_BP_Discounts_ID, String trxName)
    {
      //super (ctx, M_DiscountSchemaBreak_ID, trxName);
		super (ctx, C_BP_Discounts_ID, trxName);
    }

    /** Load Constructor */
    public X_C_BP_Discounts (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_C_BP_Discounts[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	public I_M_DiscountSchema getM_DiscountSchema() throws Exception 
    {
        Class<?> clazz = MTable.getClass(I_M_DiscountSchema.Table_Name);
        I_M_DiscountSchema result = null;
        try	{
	        Constructor<?> constructor = null;
	    	constructor = clazz.getDeclaredConstructor(new Class[]{Properties.class, int.class, String.class});
    	    result = (I_M_DiscountSchema)constructor.newInstance(new Object[] {getCtx(), new Integer(getM_DiscountSchema_ID()), get_TrxName()});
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
			 throw new IllegalArgumentException ("C_BPartner_ID is mandatory.");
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


	/** Set Discount Schema.
		@param M_DiscountSchema_ID 
		Schema to calculate the trade discount percentage
	  */
	public void setM_DiscountSchema_ID (int M_DiscountSchema_ID)
	{
		if (M_DiscountSchema_ID < 1)
			 throw new IllegalArgumentException ("M_DiscountSchema_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_M_DiscountSchema_ID, Integer.valueOf(M_DiscountSchema_ID));
	}

	/** Get Discount Schema.
		@return Schema to calculate the trade discount percentage
	  */
	public int getM_DiscountSchema_ID () 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_M_DiscountSchema_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Sequence.
		@param SeqNo 
		Method of ordering records; lowest number comes first
	  */
//	public void setSeqNo (int SeqNo)
//	{
//		set_Value (COLUMNNAME_SeqNo, Integer.valueOf(SeqNo));
//	}

	/** Get Sequence.
		@return Method of ordering records; lowest number comes first
	  */
//	public int getSeqNo () 
//	{
//		Integer ii = (Integer)get_Value(COLUMNNAME_SeqNo);
//		if (ii == null)
//			 return 0;
//		return ii.intValue();
//	}

    /** Get Record ID/ColumnName
        @return ID/ColumnName pair
      */
//    public KeyNamePair getKeyNamePair() 
//    {
//        return new KeyNamePair(get_ID(), String.valueOf(getSeqNo()));
//    }

    /** get C_BP_Discounts_ID */
	public int getC_BP_Discounts_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BP_Discounts_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();

	}

	/** Set Discount setC_BP_Discounts_ID
	@param setC_BP_Discounts_ID 
  */
	public void setC_BP_Discounts_ID(int C_BP_Discounts_ID) {
		if (C_BP_Discounts_ID < 1)
			 throw new IllegalArgumentException ("C_BP_Discounts_ID_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_C_BP_Discounts_ID, Integer.valueOf(C_BP_Discounts_ID));

		
	}

	
	public I_C_BPartner getC_BPartner() throws Exception {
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
}