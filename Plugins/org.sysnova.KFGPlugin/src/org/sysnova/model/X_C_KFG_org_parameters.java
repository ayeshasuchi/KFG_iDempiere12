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
import org.compiere.model.I_Persistent;
import org.compiere.model.MTable;
import org.compiere.model.PO;
import org.compiere.model.POInfo;

/** Generated Model for X_C_KFG_org_parameters()
 *  @author Muntasim (written)
 *  @date   10 July 2009 
 *  @version Release 3.4.0s - $Id$ */
public class X_C_KFG_org_parameters extends PO implements I_C_KFG_org_parameters, I_Persistent 
{

	private static final long serialVersionUID = 1L;

	/** Standard Constructor */
	public X_C_KFG_org_parameters (Properties ctx, int C_KFG_org_parameters_ID, String trxName)
    {
		super (ctx, C_KFG_org_parameters_ID, trxName);
    }

    /** Load Constructor */
    public X_C_KFG_org_parameters (Properties ctx, ResultSet rs, String trxName)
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
      StringBuffer sb = new StringBuffer ("X_C_KFG_org_parameters_ID()[")
        .append(get_ID()).append("]");
      return sb.toString();
    }
	
    /** Get org_markup.
	@return org_markup	  */
    public BigDecimal getOrg_markup() 
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_org_markup);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	
    /** Set org_markup.
	@param BigDecimal org_markup	  */
	public void setOrg_markup(BigDecimal org_markup) 
	{
		set_Value (COLUMNNAME_org_markup, org_markup);
	}

	/** get C_KFG_org_parameters_ID.
	C_KFG_org_parameters_ID
	 */
	public int getC_KFG_org_parameters_ID() 
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_KFG_org_parameters_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set C_KFG_org_parameters_ID.
	@param C_KFG_org_parameters_ID 
	C_KFG_org_parameters_ID
	 */
	public void setC_KFG_org_parameters_ID(int C_KFG_org_parameters_ID) {
		if (C_KFG_org_parameters_ID < 1)
			 throw new IllegalArgumentException ("C_KFG_org_parameters_ID is mandatory.");
		set_ValueNoCheck (COLUMNNAME_C_KFG_org_parameters_ID, Integer.valueOf(C_KFG_org_parameters_ID));
	}
}