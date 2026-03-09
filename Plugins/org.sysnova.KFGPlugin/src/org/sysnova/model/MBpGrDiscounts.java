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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Msg;


/**
 *	C_BP_GR_Discounts (Model)
 *	
 *  @author Mishu
 *  @version $Id: C_BP_GR_Discounts. java,v 1.3 2008/07/05 
 *  
 */
public class MBpGrDiscounts extends X_M_BP_GR_Discounts
{

	/**
	 * 	Standard Constructor
	 *	@param ctx context
	 *	@param M_DiscountSchemaBreak_ID id
	 *	@param trxName transaction
	 */
	public MBpGrDiscounts (Properties ctx, int C_BP_GR_Discounts_ID, String trxName)
	{
		super (ctx, C_BP_GR_Discounts_ID, trxName);
	}	//	C_BP_GR_Discounts

	/**	Logger	*/
	private static CLogger s_log = CLogger.getCLogger (MBpGrDiscounts.class);

	
	/**
	 * 	Load Constructor
	 *	@param ctx context
	 *	@param rs result set
	 *	@param trxName transaction
	 */
	public MBpGrDiscounts (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	C_BP_Discounts

	
	/**
	 * 	Before Save
	 *	@param newRecord new
	 *	@return true
	 */
//	protected boolean beforeSave (boolean newRecord)
//	{
//		System.out.println("%%%%%%%%%%%%%%%%%%%%%&&&&&&&&&&&&&&&**********************before save is calleddd");
//		return true;
//	}	//	beforeSave

	/**
	 * 	After Save
	 *	@param newRecord new
	 *	@param success success
	 *	@return saved
	 */
	protected boolean afterSave (boolean newRecord, boolean success)
	{
		//System.out.println("%%%%%%%%%%%%%%%%%%%%%&&&&&&&&&&&&&&&**********************aftrer save is calleddd");
		if (!success)
			return success;
		
		//System.out.println("%%%%%%%%%%%%%%%%%%%%%&&&&&&&&&&&&&&&**********************aftrer save is calleddd");
		
		
		return  true;
	}	//	afterSave

	/**
	 * 	Before Delete
	 *	@return true
	 */
//	protected boolean beforeDelete ()
//	{
//		return true; 
//	}	//	beforeDelete
	
	public String toString ()
	{
		StringBuffer sb = new StringBuffer ("C_BP_GR_Discounts[");
		//sb.append(get_ID()).append("-Seq=").append(getSeqNo());
		if (getM_DiscountSchema_ID() != 0)
			sb.append(",M_DiscountSchema_ID()=").append(getM_DiscountSchema_ID());
		if (getC_BP_GROUP_ID()!= 0)
			sb.append(",C_BP_GROUP_ID=").append(getC_BP_GROUP_ID());
		sb.append ("]");
		return sb.toString ();
	}	//	toString
}	//	C_BP_GR_Discounts
