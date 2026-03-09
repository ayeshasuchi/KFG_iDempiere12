/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                        *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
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
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.util.CLogger;
import org.compiere.util.DB;

/**
 *	C_Salesorderline_Discount (Model)
 *	
 *  @author Muntasim
 *  @version $Id: C_KFG_org_parameters. java,v 1.0 2009/08/10 
 */
public class C_KFG_org_parameters extends X_C_KFG_org_parameters
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * 	Standard Constructor
	 *	@param ctx context
	 *	@param M_DiscountSchemaBreak_ID id
	 *	@param trxName transaction
	 */
	public C_KFG_org_parameters (Properties ctx, int C_KFG_org_parameters_ID, String trxName)
	{
		super (ctx, C_KFG_org_parameters_ID, trxName);
	}	//	C_KFG_org_parameters

	/**
	 * 	Load Constructor
	 *	@param ctx context
	 *	@param rs result set
	 *	@param trxName transaction
	 */
	public C_KFG_org_parameters (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	C_KFG_org_parameters
	
	/**	Static Logger				*/
	private static CLogger		s_log = CLogger.getCLogger (C_KFG_org_parameters.class);
	
	/**
	 * 	Get org_markup value by org
	 *	@param ad_org_id ,AD_Client_ID
	 *	@return value BigDecimal as percent 
	 */
	public static BigDecimal getOrg_markup (int ad_org_id,int AD_Client_ID)
	{
		BigDecimal retValue = null;
		String sql = "SELECT "
			+ " org_markup"
			+ " FROM C_KFG_org_parameters "
			+ " WHERE " 
			+ " ad_org_id='"+ad_org_id+"' " 
			+ " AND AD_Client_ID="+AD_Client_ID;
		System.out.println("getOrg_markup sql"+sql);
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			ResultSet rs = pstmt.executeQuery ();
			if (rs.next ())
				retValue = rs.getBigDecimal(1);
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			s_log.log(Level.SEVERE, sql, e);
		}
		try
		{
			if (pstmt != null)
				pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			pstmt = null;
		}
		return retValue;
	}	//	getOrg_markup


	public String toString ()
	{
		StringBuffer sb = new StringBuffer ("C_KFG_org_parameters[");
		if (getC_KFG_org_parameters_ID()!= 0)
			sb.append(",C_KFG_org_parameters_ID()=").append(getC_KFG_org_parameters_ID());
			sb.append(",getOrg_markup()=").append(getOrg_markup());
		sb.append ("]");
		return sb.toString ();
	}	//	toString
}	//	C_KFG_org_parameters
