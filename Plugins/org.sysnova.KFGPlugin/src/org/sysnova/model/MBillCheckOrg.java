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
package org.compiere.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.util.CCache;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
/**
 *	MBillCheckOrg
 *	
 *  @author Shanzida Nahid
 *  @version $Id: MBillCheckOrg.java,v 1.0 2025/06/02 $
 *  
 *  @author Shanzida Nahid
 * 
 */
public class MBillCheckOrg extends X_T_BillCheck_Org
{
	/**
	 * 
	 */
	private static final long serialVersionUID = -4928105180010713510L;


	/**
	 * 	Get MBillCheckOrg from Cache
	 *	@param ctx context
	 *	@param T_BillCheck_Org_ID id
	 *	@return MBillCheckOrg
	 */
	public static MBillCheckOrg get (Properties ctx, int T_BillCheck_Org_ID)
	{
		Integer key = Integer.valueOf(T_BillCheck_Org_ID);
		MBillCheckOrg retValue = (MBillCheckOrg)s_cache.get (key);
		if (retValue != null)
			return retValue;
		retValue = new MBillCheckOrg (ctx, T_BillCheck_Org_ID, null);
		if (retValue.get_ID() != 0)
			s_cache.put (key, retValue);
		return retValue;
	}	//	get

	/**	Cache						*/
	private static CCache<Integer, MBillCheckOrg> s_cache 
		= new CCache<Integer, MBillCheckOrg> (Table_Name, 10);
	
	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MBillCheckOrg.class);
	
	
	/**************************************************************************
	 * 	Standard Constructor
	 *	@param ctx context
	 *	@param T_BillCheck_Org_ID id
	 *	@param trxName transaction
	 */
	public MBillCheckOrg (Properties ctx, int T_BillCheck_Org_ID, String trxName)
	{
		super (ctx, T_BillCheck_Org_ID, trxName);
		if (T_BillCheck_Org_ID == 0)
		{

		}
	}

	/**
	 * 	Load Constructor
	 *	@param ctx ctx
	 *	@param rs result set
	 *	@param trxName transaction
	 */
	public MBillCheckOrg (Properties ctx, ResultSet rs, String trxName)
	{
		super(ctx, rs, trxName);
	}

	/**
	 * 	Before Save
	 *	@param newRecord new
	 *	@param success success
	 *	@return success
	 */

	@Override
	protected boolean beforeSave(boolean newRecord) {
		if (newRecord) {
			int invOrgId = getINV_Org_ID();     //invoice organization
			int billOrgId = getBill_Org_ID();   //billing organization
			
			if (invOrgId == 0) {
				log.saveError("Error", "Please enter Invoice Organization.");
                return false;
			}
			if (billOrgId == 0) {
				log.saveError("Error", "Please enter Billing Organization.");
                return false;
			}

			s_log.info("Validating inv_org_id=" + invOrgId + " with bill_org_id=" + billOrgId);

			String sql = "SELECT bill_org_id, (select ad_org.name from ad_org where ad_org.ad_org_id=bill_org_id FETCH FIRST 1 ROWS ONLY) org FROM T_BillCheck_Org " +
						 "WHERE isactive='Y' AND bill_type='MPF_Payment' " +
						 "AND inv_org_id="+invOrgId+" AND bill_org_id<>"+billOrgId;
			String sql1 = "SELECT bill_org_id, (select ad_org.name from ad_org where ad_org.ad_org_id=bill_org_id FETCH FIRST 1 ROWS ONLY) org FROM T_BillCheck_Org " +
					 "WHERE isactive='Y' AND bill_type='MPF_Payment' " +
					 "AND inv_org_id="+invOrgId+" AND bill_org_id="+billOrgId;
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			PreparedStatement pstmt1 = null;
			ResultSet rs1 = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					int ID = rs.getInt(1);
					log.saveError("Error", "This Invoice Organization is already assigned to another Billing Organization = " + rs.getString(2) + ")");
                    return false;
				}
				try {
					pstmt1 = DB.prepareStatement(sql1, get_TrxName());
					rs1 = pstmt1.executeQuery();
					if (rs1.next()) {
	                    String sameOrgName = rs1.getString(2);
	                    log.saveError("Error", "This Invoice Organization is already assigned to the same Billing Organization: " + sameOrgName + ". Please inactivate the previous record.");
	                    return false;
	                }
				} catch (SQLException e) {
					log.log(Level.SEVERE, sql.toString(), e);
				}
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		}
		return true; // Allow save
	
	}
	

}
