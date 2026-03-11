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
package org.sysnova.process;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Production;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MProduction;
import org.compiere.model.MSequence;
import org.compiere.model.X_M_Production;
import org.compiere.util.AdempiereUserError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.compiere.util.ValueNamePair;


/**
 *  
 *	KFGProductionProcess.java
 *	
 *  @author MUNTASIM 
 *  @version $Id: KFGProductionProcess.java,v 1.0 2008/11/5 00:01:00 Muntasim Exp $
 *  @version $Id: KFGProductionProcess.java,v 2.0 2009/07/01 04:14:00 Muntasim Exp $
 */
public class KFGProductionProcess  
{
	    Trx trx;
	    Properties ctx = Env.getCtx();// 01 July 09
	    int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());// 01 July 09
		public String productionProcess(int recordId,Trx transaction) throws Exception
		{
			
			////System.out.println("productionProcess --------1-------");
			trx=transaction;
			int p_Record_ID=recordId;
			String sql;
			String sqlupd;
			String sqlins;
			String sqldel;
			int cntu = 0;
			int cntd = 0;
			int cnti = 0;
			int totu = 0;
			int toti = 0;
			int totd = 0;
			int nextNo;
			boolean isCreated = false;
			boolean processed = false;
			int ad_Client_ID = 0;
			int ad_Org_ID = 0;

			//log.info("Search fields in M_Production");

			/**
			 * Get Info + Lock
			 */
			sql = " SELECT IsCreated " + ", Processed " + ", AD_Client_ID "
					+ ", AD_Org_ID " + " FROM M_Production "
					+ " WHERE M_Production_ID = " + p_Record_ID;
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				isCreated = rs.getString("IsCreated").equals("Y");
				processed = rs.getString("Processed").equals("Y");
				ad_Client_ID = rs.getInt("AD_Client_ID");
				ad_Org_ID = rs.getInt("AD_Org_ID");
			}
			rs.close();
			pstmt.close();
			pstmt = null;

			/**
			 * No Action
			 */
			if (processed) {
				//log.info("Already Posted");
				return "@AlreadyPosted@";
			}

			/***********************************************************************
			 * Create Lines
			 */
			if (!isCreated) {
				// For every Production Plan
				sql = "SELECT m_productionplan_id " + " ,ad_client_id "
						+ " ,ad_org_id " + " ,isactive " + " ,created "
						+ " ,createdby " + " ,updated  " + " ,updatedby  "
						+ " ,m_production_id " + " ,line " + " ,m_product_id "
						+ " ,productionqty " + " ,m_locator_id  "
						+ " ,description  " + " ,processed  "
						+ " FROM	M_ProductionPlan " + " WHERE	M_Production_ID= "
						+ p_Record_ID + " ORDER BY Line, M_Product_ID";
				PreparedStatement curpp = null;
				curpp = DB.prepareStatement(sql, get_TrxName());
				ResultSet pp = curpp.executeQuery();
				while (pp.next()) {
					//	Delete prior lines
					sqldel = "DELETE M_ProductionLine "
							+ "WHERE M_ProductionPlan_ID ="
							+ pp.getInt("M_ProductionPlan_ID");

					cntd = DB.executeUpdate(sqldel, get_TrxName());
					if (cntd == -1)
						raiseError("Deleting Production Line:ERROR", sqldel);
					totd += cntd;

					//  OriginLine
					int line = 100;
					//	Getsequenses
					nextNo = MSequence.getNextID(ad_Client_ID, "M_ProductionLine",
							get_TrxName());
					//  INSERT IN M_ProductionLine
					sqlins = "INSERT INTO M_ProductionLine "
							+ "(M_ProductionLine_ID " + ", M_ProductionPlan_ID"
							+ ", Line  " + ", AD_Client_ID " + ", AD_Org_ID "
							+ ", IsActive " + ", Created " + ", CreatedBy "
							+ ", Updated " + ", UpdatedBy " + ", M_Product_ID "
							+ ", MovementQty " + ", M_Locator_ID "
							+ ", Description) " + " VALUES ( " + nextNo + ", "
							+ pp.getInt("M_ProductionPlan_ID") + ", " + line + ", "
							+ pp.getInt("ad_client_id") + ", "
							+ pp.getInt("AD_Org_ID") + ", 'Y' " + ", sysdate "
							+ ", 0 " + ", sysdate " + ", 0 " + ", "
							+ pp.getInt("M_Product_ID") + ", "
							//+ pp.getInt("ProductionQty") + ", "
							+ pp.getBigDecimal("ProductionQty") + ", "//Muntasim 01 July 09
							+ pp.getInt("M_Locator_ID") + ", '"
							+ pp.getString("Description") + "')";
					cnti = DB.executeUpdate(sqlins, get_TrxName());
					if (cnti == -1)
						raiseError("INSERT IN M_ProductionLine", sqlins);
					toti += cnti;
					//	Create First Level
					/*sql = " SELECT m_product_bom_id, " + "ad_client_id, "
							+ "ad_org_id, " + "isactive, " + "created, "
							+ "createdby, " + "updated, " + "updatedby, "
							+ "line, " + "m_product_id, " + "m_productbom_id, "
							+ "bomqty, " + "description, " + "bomtype "
							+ " FROM	M_Product_BOM " + " WHERE M_Product_ID="
							+ pp.getInt("M_product_id") + " ORDER BY Line";*/
					
					//=========== Shusmita for 360 BOM from 3 layer table	
					sql = " SELECT pboml.pp_Product_BOMline_ID, " + "pboml.ad_client_id, "
					+ "pboml.ad_org_id, " + "pboml.isactive, " + "pboml.created, "
					+ "pboml.createdby, " + "pboml.updated, " + "pboml.updatedby, "
					+ "pboml.line, " + "pbom.m_product_id, " + "pboml.m_product_id as m_productbom_id, "
					+ "pboml.qtybom as bomqty, " + "pboml.description, " + "pbom.bomtype "
					+ " FROM M_Product mp join pp_Product_BOM pbom on(mp.m_product_id=pbom.m_product_id) join pp_Product_BOMline pboml on(pbom.pp_Product_BOM_id = pboml.pp_Product_BOM_id) " + " WHERE mp.M_Product_ID="
					+ pp.getInt("M_product_id")
					+ " ORDER BY Line";
					
					//=============``````
					
					PreparedStatement curbom = null;
					curbom = DB.prepareStatement(sql, get_TrxName());
					ResultSet bom = curbom.executeQuery();
					while (bom.next()) {
						line = line + 100;
						nextNo = MSequence.getNextID(pp.getInt("ad_client_id"),
								"M_ProductionLine", get_TrxName());
						sqlins = "INSERT INTO M_ProductionLine "
								+ "(M_ProductionLine_ID, M_ProductionPlan_ID, Line, "
								+ "AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy, "
								+ "M_Product_ID, MovementQty, M_Locator_ID) "
								+ "VALUES "
								+ "("
								+ nextNo
								+ ","
								+ pp.getInt("M_ProductionPlan_ID")
								+ ","
								+ line
								+ ","
								+ pp.getInt("AD_Client_ID")
								+ ","
								+ pp.getInt("AD_Org_ID")
								+ ",'Y',SysDate,0,SysDate,0"
								+ ","
								+ bom.getInt("M_ProductBOM_ID")
								+ ","
								//+ (-pp.getInt("ProductionQty") * bom.getInt("BOMQty"))
								+ ((pp.getBigDecimal("ProductionQty").negate()).multiply(bom.getBigDecimal("BOMQty")))  //Muntasim  7 Jan [for decimal value of bom qty ]
								+ ","
								+ pp.getInt("M_Locator_ID") + ")";
						cnti = DB.executeUpdate(sqlins, get_TrxName());
						if (cnti == -1)
							raiseError("INSERT IN M_ProductionLine First Level",
									sqlins);
						toti += cnti;
					}
					bom.close();
					curbom.close();
					curbom = null;

					//	While we have BOMs
					while (true) {
						// Are there non-stored BOMs to list details?
						sql = "   SELECT COUNT(*) " + "  FROM M_ProductionLine pl"
								+ "     , M_Product p "
								+ "  WHERE pl.M_Product_ID=p.M_Product_ID "
								+ "  AND pl.M_ProductionPlan_ID="
								+ pp.getInt("M_ProductionPlan_ID")
								+ "  AND pl.Line<>100	" //	Origin Line
								+ "  AND p.IsBOM='Y' AND " + "  p.IsStocked='N'";

						PreparedStatement cntlp = null;
						cntlp = DB.prepareStatement(sql, get_TrxName());
						ResultSet ct = cntlp.executeQuery();
						int countNo = 0;
						if (ct.next())
							countNo = ct.getInt(1);
						ct.close();
						cntlp.close();
						cntlp = null;

						//	Nothing to do
						if (countNo == 0)
							break;

						// Resolve BOMs in ProductLine which are not stocked
						sql = " SELECT pl.M_ProductionLine_ID, "
								+ " pl.Line, "
								+ " pl.M_Product_ID,"
								+ " pl.MovementQty  "
								+ " FROM   M_ProductionLine pl, "
								+ "        M_Product p  "
								+ " WHERE  pl.M_ProductionPlan_ID = "
								+ pp.getInt("M_ProductionPlan_ID")
								+ " AND    pl.M_Product_ID        = p.M_Product_ID "
								+ " AND    pl.Line<>100	 " // Origin Line
								+ " AND    p.IsBOM='Y' AND p.IsStocked='N' ";
						PreparedStatement curPLineBOM = null;
						curPLineBOM = DB.prepareStatement(sql, get_TrxName());
						ResultSet pl = curPLineBOM.executeQuery();
						while (pl.next()) {
							line = pl.getInt("line");

							// Resolve BOM Line in product line
							/*sql = " SELECT m_product_bom_id, " + "ad_client_id, "
									+ "ad_org_id, " + "isactive, " + "created, "
									+ "createdby, " + "updated, " + "updatedby, "
									+ "line, " + "m_product_id, "
									+ "m_productbom_id, " + "bomqty, "
									+ "description, " + "bomtype "
									+ " FROM	M_Product_BOM "
									+ " WHERE	M_Product_ID="
									+ pl.getInt("M_Product_ID") + " ORDER BY Line"; */
							
							//=========== Shusmita for 360 BOM from 3 layer table	
							sql = " SELECT pboml.pp_Product_BOMline_ID, " + "pboml.ad_client_id, "
							+ "pboml.ad_org_id, " + "pboml.isactive, " + "pboml.created, "
							+ "pboml.createdby, " + "pboml.updated, " + "pboml.updatedby, "
							+ "pboml.line, " + "pbom.m_product_id, " + "pboml.m_product_id as m_productbom_id, "
							+ "pboml.qtybom as bomqty, " + "pboml.description, " + "pbom.bomtype "
							+ " FROM M_Product mp join pp_Product_BOM pbom on(mp.m_product_id=pbom.m_product_id) join pp_Product_BOMline pboml on(pbom.pp_Product_BOM_id = pboml.pp_Product_BOM_id) " + " WHERE mp.M_Product_ID="
							+ pp.getInt("M_product_id")
							+ " ORDER BY Line";
							
							//=============
							PreparedStatement curbom1 = null;
							curbom1 = DB.prepareStatement(sql, get_TrxName());
							ResultSet bom1 = curbom1.executeQuery();
							while (bom1.next()) {
								line = line + 10;
								nextNo = MSequence.getNextID(pp
										.getInt("ad_client_id"),
										"M_ProductionLine", get_TrxName());
								sqlins = " INSERT INTO M_ProductionLine "
										+ " (M_ProductionLine_ID, M_ProductionPlan_ID, Line, "
										+ "AD_Client_ID,AD_Org_ID,IsActive,Created,CreatedBy,Updated,UpdatedBy, "
										+ " M_Product_ID, MovementQty, M_Locator_ID) "
										+ " VALUES "
										+ "("
										+ nextNo
										+ ","
										+ pp.getInt("M_ProductionPlan_ID")
										+ ","
										+ line
										+ ","
										+ pp.getInt("AD_Client_ID")
										+ ","
										+ pp.getInt("AD_Org_ID")
										+ ",'Y',SysDate,0,SysDate,0"
										+ ","
										+ bom1.getInt("M_ProductBOM_ID")
										+ ","
										//+ (pl.getInt("MovementQty") * bom1.getInt("BOMQty")) + ","
										+ ((pp.getBigDecimal("ProductionQty").negate()).multiply(bom1.getBigDecimal("BOMQty")))  //Muntasim  7 Jan [for decimal value of bom qty ]
										+ pp.getInt("M_Locator_ID") + ")";
								cnti = DB.executeUpdate(sqlins, get_TrxName());
								if (cnti == -1)
									raiseError(
											"INSERT IN M_ProductionLine For Resolve BOM Line in product line",
											sqlins);
								toti += cnti;

							}
							bom1.close();
							curbom1.close();
							curbom1 = null;

							//Delete BOM line
							sqldel = " DELETE  M_ProductionLine "
									+ " WHERE M_ProductionLine_ID= "
									+ pl.getInt("M_ProductionLine_ID");

							cntd = DB.executeUpdate(sqldel, get_TrxName());
							if (cntd == -1)
								raiseError("Delete BOM line", sqldel);
							totd += cntd;
						}
						pl.close();
						curPLineBOM.close();
						curPLineBOM = null;
					}
				}
				pp.close();
				curpp.close();
				curpp = null;

				// Modifying locator to have sufficient stock
				// Indicate that it is Created
				sqlupd = " UPDATE M_Production " + " SET IsCreated='Y' "
						+ " WHERE M_Production_ID=" + p_Record_ID;
				cntu = DB.executeUpdate(sqlupd, get_TrxName());
				if (cntu == -1)
					raiseError("Modifying locator to have sufficient stock", sqlupd);
				totu += cntu;

				/*******************************************************************
				 * Post Lines
				 */
			} 
			else 
			{
				// 01 july 07
				System.out.println("******************************production.completeIt1()*******************************");
				//MProduction production = new MProduction(getCtx(), p_Record_ID, get_TrxName());
				MProduction production = new MProduction(ctx, p_Record_ID, get_TrxName());
				//String msg = production.completeIt();
				String msg = production.completeIt(); //Muntasim 01 July 09 production.completeIt1();
				if (msg != null && msg.trim().length() > 0)
				{
					DB.rollback(false, get_TrxName());
					return msg;
				}
				//=======Added by shusmita on 2020-06-12
				else {
					production.setDocStatus("CO");
					if(!production.save()) {
						msg="Error:Production order is not updated with complete status.";
						return msg;
					}
				}
				//=======End by shusmita 
				totu++;
			}
			//	Only commit when entire job successful
//			//DB.commit(true, get_TrxName());
			return "OK";
		}
		/**
		 * Return the main transaction of the current process.
		 * @return the transaction name
		 */
		protected String get_TrxName()
		{
			if (trx.getTrxName() != null)
				return trx.getTrxName();
			return null;
		}	//	get_TrxName
		
		private void raiseError(String string, String sql) throws Exception {
			
			DB.rollback(false, get_TrxName());
			String msg = string;
			ValueNamePair pp = CLogger.retrieveError();
			if (pp != null)
				msg = pp.getName() + " - ";
			msg += sql;
			throw new AdempiereUserError(msg);
		}
		private Doc_Production getDoc(X_M_Production production)
		{
			// Get Account Schemas to create MCostDetail
			//MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
			MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(ctx,AD_Client_ID);
			Doc_Production doc = (Doc_Production) Doc.get(ass, X_M_Production.Table_ID, production.getM_Production_ID(), false, production.get_TrxName());
			return doc;
		}
}	