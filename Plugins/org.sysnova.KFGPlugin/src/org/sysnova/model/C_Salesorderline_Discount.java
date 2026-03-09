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

import org.compiere.util.DB;


/**
 *	C_Salesorderline_Discount (Model)
 *	
 *  @author Mishu
 *  @version $Id: C_BP_Discounts. java,v 1.3 2008/06/25 
 */
public class C_Salesorderline_Discount extends X_C_Salesorderline_Discount
{
	/**
	 * 	Standard Constructor
	 *	@param ctx context
	 *	@param M_DiscountSchemaBreak_ID id
	 *	@param trxName transaction
	 */
	public C_Salesorderline_Discount (Properties ctx, int C_Salesorderline_Discount_ID, String trxName)
	{
		super (ctx, C_Salesorderline_Discount_ID, trxName);
	}	//	C_Salesorderline_Discount

	/**
	 * 	Load Constructor
	 *	@param ctx context
	 *	@param rs result set
	 *	@param trxName transaction
	 */
	public C_Salesorderline_Discount (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	C_Salesorderline_Discount


	public String toString ()
	{
		StringBuffer sb = new StringBuffer ("C_Salesorderline_Discount[");
		//sb.append(get_ID()).append("-Seq=").append(getSeqNo());
		if (getC_Salesorderline_Discount_ID()!= 0)
			sb.append(",C_Salesorderline_Discount_ID()=").append(getC_Salesorderline_Discount_ID());
		if (getM_DiscountSchema_ID() != 0)
			sb.append(",M_DiscountSchema_ID()=").append(getM_DiscountSchema_ID());
		if (getC_BPartner_ID()!= 0)
			sb.append(",C_BPartner_ID=").append(getC_BPartner_ID());
		if (getC_Order_ID()!= 0)
			sb.append(",C_Order_ID=").append(getC_Order_ID());
		if (getC_OrderLine_ID()!= 0)
			sb.append(",C_OrderLine_ID=").append(getC_OrderLine_ID());
		if (getC_OrderLine_ID()!= 0)
			sb.append(",before_amt=").append(getBefore_amt());
		if (getC_OrderLine_ID()!= 0)
			sb.append(",after_amt=").append(getAfter_amt());
		if (getC_OrderLine_ID()!= 0)
			sb.append(",after_qty=").append(getAfter_qty());
			sb.append(",ds_origination=").append(getDiscointOrigination());
		sb.append ("]");
		return sb.toString ();
	}	//	toString
}	//	C_Salesorderline_Discount
