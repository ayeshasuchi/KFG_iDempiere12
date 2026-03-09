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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.util.DB;
import org.compiere.util.Env;


/**
 *	C_BP_FlatDiscounts (Model)
 *	
 *  @author Mishu
 *  @version $Id: C_BP_FlatDiscounts. java,v 1.3 2010/01/03 12:05:05 PM 
 */
public class C_BP_FlatDiscounts extends X_C_BP_FlatDiscounts
{
	/**
	 * 	Standard Constructor
	 *	@param ctx context
	 *	@param M_DiscountSchemaBreak_ID id
	 *	@param trxName transaction
	 */
	public C_BP_FlatDiscounts (Properties ctx, int C_BP_FlatDiscounts_ID, String trxName)
	{
		super (ctx, C_BP_FlatDiscounts_ID, trxName);
	}	//	C_BP_Discounts

	/**
	 * 	Load Constructor
	 *	@param ctx context
	 *	@param rs result set
	 *	@param trxName transaction
	 */
	public C_BP_FlatDiscounts (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}	//	C_BP_FlatDiscounts


	public String toString ()
	{
		StringBuffer sb = new StringBuffer ("C_BP_FlatDiscounts[");
		if (getC_BPartner_ID()!= 0)
			sb.append(",C_BPartner_ID=").append(getC_BPartner_ID());
		sb.append ("]");
		return sb.toString ();
	}	//	toString
	
	   ///////////////////////
	   /**     Muntasim 
	    *      Get C_BP_FlatDiscounts
	    *      @param C_BPartner_ID,M_Warehouse_ID
	    *      @return 
	    */
	   //public void loadFlatDiscounts(int C_BPartner_ID,int M_Warehouse_ID) // rifat block for add valid from field in cBP_FlatDiscounts table
	   public void loadFlatDiscounts(int C_BPartner_ID,int M_Warehouse_ID, Timestamp m_PriceDate)//Rifat added 07-01-2023
	   {
		   BigDecimal FlatDiscount = null;
		   boolean  bpartner_IsPercentBased = false; 
           //String sql = "SELECT FlatDiscount,ispercentbased FROM C_BP_FlatDiscounts WHERE C_BPartner_ID ="+C_BPartner_ID +"AND M_Warehouse_ID="+M_Warehouse_ID;
		   String sql = "SELECT FlatDiscount,ispercentbased FROM C_BP_FlatDiscounts"
	           		+ " WHERE isActive='Y' AND C_BPartner_ID ="+C_BPartner_ID +" AND M_Warehouse_ID="+M_Warehouse_ID
	           		 + " AND ValidFrom<='"+m_PriceDate+"' order by ValidFrom desc ";//Rifat added 07-01-2023
		   ArrayList<MBpGrDiscounts> list = new ArrayList<MBpGrDiscounts>();
           PreparedStatement pstmt = null;
           try
           {
               pstmt = DB.prepareStatement (sql, get_TrxName());
               ResultSet rs = pstmt.executeQuery ();
               //while (rs.next ())// rifat block for add valid from field in cBP_FlatDiscounts table
               if (rs.next ())//Rifat added 07-01-2023
               {
   				FlatDiscount = rs.getBigDecimal(1);
				if (FlatDiscount == null)
					FlatDiscount = Env.ZERO;
				bpartner_IsPercentBased = "Y".equals(rs.getString(2));
				this.setFlatDiscount(FlatDiscount);
				this.setIsPercentBased(bpartner_IsPercentBased);
               }
               rs.close ();
               pstmt.close ();
               pstmt = null;
           }
           catch (Exception e)
           {
                 log.log(Level.SEVERE, sql, e);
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
	} // 	
}	//	C_BP_FlatDiscounts
