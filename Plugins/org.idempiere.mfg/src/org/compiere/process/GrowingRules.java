/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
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
package org.compiere.process;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.acct.Doc;
import org.compiere.model.MProduct;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *  rifat
 *  
 */
public class GrowingRules 
{
	
	public static ArrayList getAllBird_ID (MProduct product, String trxName){
			ArrayList data = new ArrayList();
			
			String sql = 
					" Select m_product_id,qtybom from PP_Product_BOMLine where PP_Product_BOM_ID IN "
					+ 		"( select PP_Product_BOM_ID from PP_Product_BOMLine where m_product_id ="+product.get_ID()+")"
					+ " and m_product_id in "
					+ " ( select m_product_id from m_product mp where M_Product_Category_ID in "
						+ "	(select M_Product_Category_ID from M_Product where m_product_id ="+product.get_ID()+"))"
					+ " and componenttype='CO'"
					+ " order by m_product_id";
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				pstmt = DB.prepareStatement (sql, trxName);
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					BigDecimal qtybom = rs.getBigDecimal(1);
					if (qtybom != null && qtybom.signum() != 0)
					{
						Vector<Object> line = new Vector<Object>();
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						data.add(line);
					}		
				}
			}
			catch (SQLException e)
			{
				throw new DBException(e, sql);
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
			return data;
		}
	
	///end Code add by sysnova
}	//	MCostDetail
