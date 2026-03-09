/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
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
 * Copyright (C) 2003-2007 e-Evolution,SC. All Rights Reserved.               *
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *****************************************************************************/

package org.libero.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Properties;
import java.util.logging.Level;

import javax.swing.tree.DefaultMutableTreeNode;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.compiere.model.MProduct;
import org.compiere.model.POResultSet;
import org.compiere.model.Query;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.eevolution.model.MPPProductBOMLine;


/**
 *	CalculateLowLevel for MRP
 *	
 *  @author Victor Perez, e-Evolution, S.C.
 *  @version $Id: CalculateLowLevel.java,v 1.1 2004/06/22 05:24:03 vpj-cd Exp $
 *  
 * @author Teo Sarca, SC ARHIPAC SERVICE SRL
 */
public class CalculateLowLevel extends SvrProcess
{
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	HashMap lowLevelMAP=new HashMap();
	protected void prepare()
	{
	} //	prepare

	protected String doIt() throws Exception
	{
		int count_ok = 0;
		int count_err = 0;
		lowLevelMAP=new HashMap();
		m_ctx = getCtx();
		m_trxName = get_TrxName();
		//
		POResultSet<MProduct> rs = new Query(getCtx(), MProduct.Table_Name, " AD_Client_ID=?", get_TrxName())
									.setParameters(new Object[]{Env.getAD_Client_ID(getCtx())})
									.setOrderBy(MProduct.COLUMNNAME_M_Product_ID)
									.scroll();
		rs.setCloseOnError(true);
		while(rs.hasNext()) {
			MProduct product = rs.next();
			try {
				//Riaft added 18 Nov 2021
				System.out.println(product.getValue()+product.getName());
				if(lowLevelMAP.containsKey(product.get_ID())) {
					System.out.println(count_ok+ "--------END-----------");
					int lowlevel=(int)lowLevelMAP.get(product.get_ID());
					//DefaultMutableTreeNode pt=(DefaultMutableTreeNode)lowLevelMAP.get(product.get_ID());
					//int lowlevel=(pt.getDepth());
					product.setLowLevel(lowlevel);
					product.saveEx();
					count_ok++;
					//System.out.println(lowlevel);
				} //rifat end
				else {
					System.out.println(count_ok+ "--------OUT-----------");
					int lowlevel = getLowLevel(getCtx(), product.get_ID(), get_TrxName());
					product.setLowLevel(lowlevel);
					product.saveEx();
					count_ok++;
				}
				
			}
			catch(Exception e) {
				log.log(Level.SEVERE, e.getLocalizedMessage(), e);
				count_err++;
			}
		}
		rs.close();

		return "@Ok@ #"+count_ok+" @Error@ #"+count_err;
	}
	/**
	 * Rifat added 18 Nov 2021
	 * @param ctx
	 * @param M_Product_ID
	 * @param trxName
	 * @return
	 */
	public int getLowLevel(Properties ctx, int M_Product_ID, String trxName)
	{
		return getLowLevel(M_Product_ID);
	}
	public int getLowLevel(int M_Product_ID)
	{
		int AD_Client_ID = Env.getAD_Client_ID(getCtx());
		tableproduct.clear(); //reset tableproduct cache
		DefaultMutableTreeNode ibom = null;

		tableproduct.put(M_Product_ID, 0); //insert parent into cache
		int ibom1 = iparent(AD_Client_ID, M_Product_ID, 0,0); //start traversing tree
		if(!lowLevelMAP.containsKey(M_Product_ID)) {
			lowLevelMAP.put(M_Product_ID,ibom1);
		}
		return ibom1;
	}
	private int iparent(int AD_Client_ID, int M_Product_ID, int PP_Product_BOM_ID,int depth)
	{
		int depthNow=0;
		DefaultMutableTreeNode parent = new DefaultMutableTreeNode(Integer.toString(M_Product_ID) + "|" + Integer.toString(PP_Product_BOM_ID));

		String sql = "SELECT PP_Product_BOMLine_ID FROM PP_Product_BOMLine" 
					+ " WHERE IsActive=? AND AD_Client_ID=? AND M_Product_ID=?";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, m_trxName);
			DB.setParameters(pstmt, new Object[]{true, AD_Client_ID, M_Product_ID});
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				// If not the first bom line at this level
				if (rs.getRow() > 1)
				{
					//need to reset tableproduct cache
					tableproduct.clear();
					tableproduct.put(M_Product_ID, PP_Product_BOM_ID); //insert parent into cache
				}
				depthNow = icomponent(AD_Client_ID, rs.getInt(1), M_Product_ID, parent, depth);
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
		return depthNow;
	}
	private int icomponent(int AD_Client_ID, int PP_Product_BOMLine_ID, int M_Product_ID, DefaultMutableTreeNode bom,int depth)
	{
		final String sql = 
				"SELECT pbom.M_Product_ID , pbom.Value , pbom.PP_Product_BOM_ID FROM  PP_Product_BOMLine pboml"
				+ " INNER JOIN PP_Product_BOM pbom ON (pbom.PP_Product_BOM_ID = pboml.PP_Product_BOM_ID)"
				+ " WHERE pbom.IsActive=? AND pboml.IsActive=? AND pboml.AD_Client_ID=? AND pboml.PP_Product_BOMLine_ID=? ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, m_trxName);
			DB.setParameters(pstmt, new Object[]{true, true, AD_Client_ID, PP_Product_BOMLine_ID});
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				if (M_Product_ID != rs.getInt(1))
				{
					//BOM Loop Error
					if (!tableproduct(rs.getInt(1), rs.getInt(3)))
					{
						int qq=rs.getInt(1);
						DefaultMutableTreeNode parent=null;
						if(lowLevelMAP.containsKey(rs.getInt(1))) {
							depth=(int)lowLevelMAP.get(rs.getInt(1));
						}
						else {
							depth=iparent(AD_Client_ID, rs.getInt(1), rs.getInt(3),depth);
							if(lowLevelMAP.containsKey(rs.getInt(1))) {
								int preDepth=(int)lowLevelMAP.get(rs.getInt(1));
								if(preDepth<depth) {
									lowLevelMAP.put(rs.getInt(1), depth);
								}
								else {
									depth=preDepth;
								}
							}
							else {
								lowLevelMAP.put(rs.getInt(1), depth);
							}
							
							if(lowLevelMAP.containsKey(M_Product_ID)) {
								int preDepth=(int)lowLevelMAP.get(M_Product_ID);
								if(preDepth<depth+1) {
									lowLevelMAP.put(M_Product_ID, depth+1);
								}
							}
							else {
								lowLevelMAP.put(M_Product_ID, depth+1);
							}
							
						}
						//bom.add(parent);
					}
					else
					{
						throw new AdempiereException("Cycle BOM & Formula:" + rs.getString(2) + "(" + rs.getString(3) + ")");
					}
				}
				else
				{
					//Child = Parent error
					MProduct product = MProduct.get(m_ctx, M_Product_ID);
					throw new AdempiereException("Cycle BOM & Formula:" + rs.getString(2) + "(" + rs.getString(3) +")"
													+ " - Component: " + product.getValue() + "(" + product.getM_Product_ID() + ")");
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
		return depth+1;
	}
	private boolean tableproduct(int M_Product_ID, int PP_Product_BOM_ID)
	{
		if (tableproduct.containsKey(M_Product_ID))
		{
			return true;
		}
		tableproduct.put(M_Product_ID, PP_Product_BOM_ID);
		return false;
	}
	private Hashtable<Integer, Integer> tableproduct = new Hashtable<Integer, Integer>();
	private Properties m_ctx = getCtx();
	private String m_trxName = get_TrxName();
	
	//Rifat END 18 Nov 2021
}
