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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MCostElement;
import org.compiere.model.MCostVariance;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.X_C_DocType;
import org.compiere.process.SvrProcess;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.eevolution.model.I_PP_Cost_Collector;
import org.eevolution.model.X_PP_Cost_Collector;

public class ResetCapitalizationVariance2025 extends SvrProcess {
	int clientID = 0;
	String errorInfo = "@Ok@";
	boolean isCommit = true;

	/**
	 * Prepare - e.g., get Parameters.
	 */
	@Override
	protected void prepare() {
		clientID = Env.getAD_Client_ID(getCtx());
	} // prepare

	/**
	 * Process
	 * 
	 * @return message
	 * @throws Exception
	 */
	Trx trx = null;
	ArrayList productList = new ArrayList();
	ArrayList t_costvariancedetail22List = new ArrayList();
	int M_CostElement_ID = 1000011;
	String PP_Cost_Collector_IDRepost = "0";
	String m_production_IDRepost = "0";
	String m_InOut_IDRepost = "0";
	String m_movement_IDRepost = "0";
	String m_inventory_IDRepost = "0";
	LocalDateTime now = LocalDateTime.now();
	@Override
	protected String doIt() throws Exception {
		now = LocalDateTime.now();
        System.out.println("Current Time: " + now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		PP_Cost_Collector_IDRepost = "0";
		m_production_IDRepost = "0";
		m_InOut_IDRepost = "0";
		m_movement_IDRepost = "0";
		m_inventory_IDRepost = "0";
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " SELECT " + "    CASE "
				+ "        WHEN PP_Cost_Collector_ID IS NOT NULL THEN 'PP_Cost_Collector_ID' "
				+ "        WHEN m_productionLine_ID     IS NOT NULL THEN 'm_productionLine_ID' "
				+ "        WHEN m_inventoryLine_ID      IS NOT NULL THEN 'm_inventoryLine_ID' "
				+ "        WHEN m_movementLine_ID      IS NOT NULL THEN 'm_movementLine_ID' "
				+ "        WHEN m_inoutLine_ID      IS NOT NULL THEN 'm_inoutLine_ID' "
				+ "        WHEN c_projectissue_ID      IS NOT NULL THEN 'c_projectissue_ID' "
				+ "        ELSE 'NONE'         " + "    END AS type, "
				+ "    COALESCE(PP_Cost_Collector_ID,m_productionLine_ID,m_inventoryLine_ID,m_movementLine_ID,m_inoutLine_ID,c_projectissue_ID) AS existing_id, "
				+ "    t_costvariancedetail_ID,ad_org_ID, m_product_id, m_attributesetinstance_id, amt, qty "
				+ " FROM   t_costvariancedetail where    "
				//+ " m_productionLine_ID IN (18627708,18627709,18627710,18627711,18627707) AND"
				+ " created::date >= '2025-04-12'"
				+ " and m_costelement_id =  "
				+ M_CostElement_ID + " " + " order by t_costvariancedetail_ID "; // search

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {

				Vector<Object> line = new Vector<Object>();
				line.add(rs.getString(1));// type
				line.add(rs.getInt(2));// column_ID
				line.add(rs.getInt(3));// t_costvariancedetail22_ID
				line.add(rs.getInt(4));// ad_org_ID
				line.add(rs.getInt(5));// m_product_id
				line.add(rs.getInt(6));// m_attributesetinstance_id
				line.add(rs.getBigDecimal(7));// amt
				line.add(rs.getBigDecimal(8));// qty
				t_costvariancedetail22List.add(line); // add here all

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		int count=0;
		for (int i = 0; i < t_costvariancedetail22List.size(); i++) {
			count++;
			Vector productLine = (Vector) t_costvariancedetail22List.get(i);
			String type = (String) productLine.get(0);
			int column_ID = Integer.valueOf(productLine.get(1) + "").intValue();
			int t_costvariancedetail22_ID = Integer.valueOf(productLine.get(2) + "").intValue();
			int ad_org_ID = Integer.valueOf(productLine.get(3) + "").intValue();
			int M_Product_ID = Integer.valueOf(productLine.get(4) + "").intValue();
			int m_attributesetinstance_id = Integer.valueOf(productLine.get(5) + "").intValue();
			BigDecimal amt = (BigDecimal) productLine.get(6);
			BigDecimal qty = (BigDecimal) productLine.get(7);
			BigDecimal currentcostprice = Env.ZERO;
			BigDecimal currentqty = Env.ZERO;
			int t_costvariance_ID = 0;
			BigDecimal costvarianceQty = Env.ZERO;
			BigDecimal updatedcurrentcostprice=Env.ZERO;
			System.out.println("count="+i+", type="+type+" , t_costvariancedetail_ID="+t_costvariancedetail22_ID);
			if (type.compareTo("m_inventoryLine_ID") == 0) {
				BigDecimal lineQty=Env.ZERO;
				boolean IsQtyFound=false;
				MInventoryLine pp = new MInventoryLine(Env.getCtx(), column_ID, get_TrxName());
				MDocType dt = MDocType.get(getCtx(), pp.getM_Inventory().getC_DocType_ID());
				String docSubTypeInv = dt.getDocSubTypeInv();
				Boolean isReversal=false;
				MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, get_TrxName());
				if(pp.getM_Inventory().getReversal_ID()>1) {
					if(pp.getM_Inventory_ID()>pp.getM_Inventory().getReversal_ID())
						isReversal=true;
				}
				
				if (X_C_DocType.DOCSUBTYPEINV_InternalUseInventory.equals(docSubTypeInv)){
					lineQty = pp.getQtyInternalUse().negate();
					IsQtyFound=true;
				}
				else if (X_C_DocType.DOCSUBTYPEINV_PhysicalInventory.equals(docSubTypeInv)){
					lineQty = pp.getQtyCount().subtract(pp.getQtyBook());
					if(lineQty.signum()==-1){
						IsQtyFound=true;
					}
					//rifat added 25 sep 2022 to correct variance qty during reverse.
					// when inventory is zero then no reverse happends in
					if (isReversal)
						if(lineQty.signum()==1){
							IsQtyFound=true;
						}
					//rifat end
				}
				if (!isReversal) {

					sql = " Select currentcostprice,currentqty,t_costvariance_ID from t_costvariance"
							+ "  where  isactive='Y' AND ad_org_ID=" + ad_org_ID + " and m_product_id = " + M_Product_ID
							+ " " + " and m_attributesetinstance_id = "
							+ m_attributesetinstance_id +" and m_costelement_id = 1000011";

					pstmt = null;
					rs = null;
					try {
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs = pstmt.executeQuery();
						while (rs.next()) {

							currentcostprice = rs.getBigDecimal(1);
							currentqty = rs.getBigDecimal(2);
							t_costvariance_ID = rs.getInt(3);
							updatedcurrentcostprice=rs.getBigDecimal(1);
						}
					} catch (SQLException e) {
						log.log(Level.SEVERE, sql.toString(), e);
					} finally {
						DB.close(rs, pstmt);
						rs = null;
						pstmt = null;
					}
				
				}
				else {
					sql="  select amt,qty from t_costvariancedetail"
							+ "  where AD_Org_ID="+ad_org_ID
							+ " and M_Product_ID="+M_Product_ID
							+ " and m_attributesetinstance_ID="+ m_attributesetinstance_id
							+ "  and m_costelement_id = 1000011 "
							+ " and M_InventoryLine_ID= (select reversalline_id from M_InventoryLine where M_InventoryLine_ID= "+pp.get_ID()
							+ ")";

					pstmt = null;
					rs = null;
					try {
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs = pstmt.executeQuery();
						while (rs.next()) {

							currentcostprice = rs.getBigDecimal(1);
							currentqty = rs.getBigDecimal(2);
							updatedcurrentcostprice=rs.getBigDecimal(1);
						}

					} catch (SQLException e) {
						log.log(Level.SEVERE, sql.toString(), e);
					} finally {
						DB.close(rs, pstmt);
						rs = null;
						pstmt = null;
					}
				}
				if (IsQtyFound){
					costvarianceQty=Env.ZERO;
					if(currentqty.signum()==0){
						StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty=" + currentqty
								+ ",amt=" + Env.ZERO + ", processed='N'" + " where  t_costvariancedetail_ID="
								+ t_costvariancedetail22_ID);
						int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
						if (noLine < 1) {
							throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
						}
						continue;
					}
					BigDecimal balance=currentqty.add(lineQty);//here lineQty= (-Ve) Value
					if(balance.signum()==-1)
					{
						BigDecimal totalCost=currentqty.multiply(currentcostprice);
						currentcostprice=totalCost.divide(lineQty.abs(), 12, BigDecimal.ROUND_HALF_UP);
						costvarianceQty=currentqty.negate();
					}
					else{
						costvarianceQty=lineQty;
					}
					// need correct t_costvariancedetail22 for produce product
					StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty=" + lineQty
							+ ",amt=" + currentcostprice + ", processed='N'" + " where  t_costvariancedetail_ID="
							+ t_costvariancedetail22_ID);
					int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
					if (noLine < 1) {
						throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
					}

					String retValue=mCostVariance.Savecostvariance_average(get_TrxName(), pp.getAD_Org_ID(),
							updatedcurrentcostprice,costvarianceQty, pp.getM_AttributeSetInstance_ID(),
							M_CostElement_ID, pp.getM_Product_ID());
					if(retValue.compareTo("@OK@")!=0){
						throw new AdempiereSystemError(" costvariance_average Error. AD_Org_ID=" + pp.getAD_Org_ID()
						+ " m_attributesetinstance_id=" + pp.getM_AttributeSetInstance_ID() + " M_Product_ID="
						+ pp.getM_Product_ID());
					}
					m_inventory_IDRepost = m_inventory_IDRepost + "," + pp.getM_Inventory_ID();
					
				}

			}
			else if (type.compareTo("m_movementLine_ID") == 0) {
				MMovementLine pp = new MMovementLine(Env.getCtx(), column_ID, get_TrxName());
				MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, get_TrxName());
				MLocator locator = new MLocator (getCtx(), pp.getM_Locator_ID(), get_TrxName());
				MLocator locatorTo = new MLocator (getCtx(), pp.getM_LocatorTo_ID(), get_TrxName());
				if(locator.getAD_Org_ID()!=locatorTo.getAD_Org_ID() || pp.getM_AttributeSetInstance_ID()!=pp.getM_AttributeSetInstanceTo_ID()){
					if (qty.signum() == 1) {
//						sql = " Select currentcostprice,currentqty,t_costvariance_ID from t_costvariance"
//								+ "  where  isactive='Y' AND ad_org_ID=" + ad_org_ID + " and m_product_id = " + M_Product_ID
//								+ " and m_costelement_id = 1000011" + " and m_attributesetinstance_id = "
//								+ m_attributesetinstance_id;
						sql = " Select currentcostprice,currentqty,t_costvariance_ID from t_costvariance"
								+ "  where  isactive='Y' AND ad_org_ID=" + ad_org_ID + " and m_product_id = " + M_Product_ID
								+ " " + " and m_attributesetinstance_id = "
								+ m_attributesetinstance_id +" and m_costelement_id = 1000011";

						pstmt = null;
						rs = null;
						try {
							pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
							rs = pstmt.executeQuery();
							while (rs.next()) {

								currentcostprice = rs.getBigDecimal(1);
								currentqty = rs.getBigDecimal(2);
								t_costvariance_ID = rs.getInt(3);
								updatedcurrentcostprice=rs.getBigDecimal(1);
							}
						} catch (SQLException e) {
							log.log(Level.SEVERE, sql.toString(), e);
						} finally {
							DB.close(rs, pstmt);
							rs = null;
							pstmt = null;
						}
					}
					else {
//						sql = "  select amt,qty from t_costvariancedetail"
//								+ "  where m_attributesetinstance_ID="+ m_attributesetinstance_id
//								+ "  and   AD_Org_ID="+ad_org_ID
						sql="  select amt,qty from t_costvariancedetail"
								+ "  where AD_Org_ID="+ad_org_ID
								+ " and M_Product_ID="+M_Product_ID
								+ " and m_attributesetinstance_ID="+ m_attributesetinstance_id
								+ "  and m_costelement_id = 1000011 "	
								
								+ " and M_MovementLine_ID= (select reversalline_id from M_MovementLine where M_MovementLine_ID= "+pp.get_ID()
								+ ")";
						pstmt = null;
						rs = null;
						try {
							pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
							rs = pstmt.executeQuery();
							while (rs.next()) {

								currentcostprice = rs.getBigDecimal(1);
								currentqty = rs.getBigDecimal(2);
								updatedcurrentcostprice=rs.getBigDecimal(1);
							}

						} catch (SQLException e) {
							log.log(Level.SEVERE, sql.toString(), e);
						} finally {
							DB.close(rs, pstmt);
							rs = null;
							pstmt = null;
						}
					}
					if(currentqty.signum()==0){
						continue;
					}
					BigDecimal balance=currentqty.add(pp.getMovementQty().negate());//here line.getMovementQty()= + Value
					if(balance.signum()==-1)
					{
						BigDecimal totalCost=currentqty.multiply(currentcostprice);
						currentcostprice=totalCost.divide(pp.getMovementQty().abs(), 12, BigDecimal.ROUND_HALF_UP);
						costvarianceQty=currentqty.negate();
					}
					else{
						costvarianceQty=pp.getMovementQty().negate();
					}
					// need correct t_costvariancedetail for produce product
					StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty="
							+ pp.getMovementQty() + ", amt=" + currentcostprice + ", processed='N'"
							+ " where  t_costvariancedetail_ID=" + t_costvariancedetail22_ID);
					int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
					if (noLine < 1) {
						throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
					}
					String retValue=mCostVariance.Savecostvariance_average(get_TrxName(), locator.getAD_Org_ID(),
							updatedcurrentcostprice,costvarianceQty, pp.getM_AttributeSetInstance_ID(),
							M_CostElement_ID, pp.getM_Product_ID());
					if(retValue.compareTo("@OK@")!=0){
						throw new AdempiereSystemError(" costvariance_average Error. AD_Org_ID=" + pp.getAD_Org_ID()
						+ " m_attributesetinstance_id=" + m_attributesetinstance_id + " M_Product_ID="
						+ pp.getM_Product_ID());
					}
					//locator To
					retValue=mCostVariance.Savecostvariance_average(get_TrxName(), locatorTo.getAD_Org_ID(),
							currentcostprice,pp.getMovementQty(), pp.getM_AttributeSetInstanceTo_ID(),
							M_CostElement_ID, pp.getM_Product_ID());
					if(retValue.compareTo("@OK@")!=0){
						throw new AdempiereSystemError(" costvariance_average Error. AD_Org_ID=" + pp.getAD_Org_ID()
						+ " m_attributesetinstance_id=" + pp.getM_AttributeSetInstanceTo_ID() + " M_Product_ID="
						+ pp.getM_Product_ID());
					}
					m_movement_IDRepost = m_movement_IDRepost + "," + pp.getM_Movement_ID();
				}

			}

			else if (type.compareTo("m_inoutLine_ID") == 0) {
				// get amt qty from t_costvariance
				MInOutLine pp = new MInOutLine(getCtx(), column_ID, get_TrxName());
//				if(!pp.getM_InOut().isSOTrx()) {
//					throw new AdempiereSystemError("Error: Purchase Order: t_costvariancedetail_ID" +t_costvariancedetail22_ID+" column_ID="+column_ID);
//				}
				
				
				MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, get_TrxName());
				//===========================================================================
				if (qty.signum() ==-1) {// shipment (-) and reverse (+)
//					sql = " Select currentcostprice,currentqty,t_costvariance_ID from t_costvariance"
//							+ "  where  isactive='Y' AND ad_org_ID=" + ad_org_ID + " and m_product_id = " + M_Product_ID
//							+ " and m_costelement_id = 1000011" + " and m_attributesetinstance_id = "
//							+ m_attributesetinstance_id;
					sql = " Select currentcostprice,currentqty,t_costvariance_ID from t_costvariance"
							+ "  where  isactive='Y' AND ad_org_ID=" + ad_org_ID + " and m_product_id = " + M_Product_ID
							+ " " + " and m_attributesetinstance_id = "
							+ m_attributesetinstance_id +" and m_costelement_id = 1000011";

					pstmt = null;
					rs = null;
					try {
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs = pstmt.executeQuery();
						while (rs.next()) {

							currentcostprice = rs.getBigDecimal(1);
							currentqty = rs.getBigDecimal(2);
							t_costvariance_ID = rs.getInt(3);
							updatedcurrentcostprice=rs.getBigDecimal(1);
						}
					} catch (SQLException e) {
						log.log(Level.SEVERE, sql.toString(), e);
					} finally {
						DB.close(rs, pstmt);
						rs = null;
						pstmt = null;
					}
				}
				else {
//					sql="  select amt,qty from t_costvariancedetail"
//							+ "  where m_attributesetinstance_ID="+ m_attributesetinstance_id
//							+ "  and   AD_Org_ID="+ad_org_ID
//							+ " and m_costelement_id = 1000011 "
					sql="  select amt,qty from t_costvariancedetail"
							+ "  where AD_Org_ID="+ad_org_ID
							+ " and M_Product_ID="+M_Product_ID
							+ " and m_attributesetinstance_ID="+ m_attributesetinstance_id
							+ " and m_costelement_id = 1000011 "
							+ " and M_InOutLine_ID= (select reversalline_id from M_InOutLine where M_InOutLine_ID= "+pp.get_ID()
							+ ")";

					pstmt = null;
					rs = null;
					try {
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs = pstmt.executeQuery();
						while (rs.next()) {

							currentcostprice = rs.getBigDecimal(1);
							currentqty = rs.getBigDecimal(2);
							updatedcurrentcostprice=rs.getBigDecimal(1);
						}

					} catch (SQLException e) {
						log.log(Level.SEVERE, sql.toString(), e);
					} finally {
						DB.close(rs, pstmt);
						rs = null;
						pstmt = null;
					}
				}
				//BigDecimal updatedcurrentcostprice=currentcostprice;
				costvarianceQty=Env.ZERO;
				BigDecimal balance = currentqty.add(qty);
				if (balance.signum() == -1) {
					BigDecimal totalCost = currentqty.multiply(currentcostprice);
					currentcostprice = totalCost.divide(qty.abs(), 10, BigDecimal.ROUND_HALF_UP);
					costvarianceQty=currentqty.negate();
				}
				else{
					costvarianceQty=pp.getMovementQty().negate();
				}
				// need correct t_costvariancedetail22 for produce product
				StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty=" + qty
						+ ",amt=" + currentcostprice + ", processed='N'" + " where  t_costvariancedetail_ID="
						+ t_costvariancedetail22_ID);
				int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
				if (noLine < 1) {
					throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
				}
				
				String retValue = "";
				// locator
				retValue = mCostVariance.Savecostvariance_average(get_TrxName(), pp.getAD_Org_ID(),
						//currentcostprice, Qty, sLine.getM_AttributeSetInstance_ID(), M_CostElement_ID,
						updatedcurrentcostprice, costvarianceQty, pp.getM_AttributeSetInstance_ID(), M_CostElement_ID,
						pp.getM_Product_ID());
				if (retValue.compareTo("@OK@") != 0) {
					throw new AdempiereSystemError(" costvariance_average Error. AD_Org_ID=" + pp.getAD_Org_ID()
					+ " m_attributesetinstance_id=" + m_attributesetinstance_id + " M_Product_ID="
					+ pp.getM_Product_ID());
				}
				m_InOut_IDRepost = m_InOut_IDRepost + "," + pp.getM_InOut_ID();
				// NO Purchase Order

			} // end 
			else if (type.compareTo("m_productionLine_ID") == 0) {
				// get amt qty from t_costvariance
				
//				sql = " Select currentcostprice,currentqty,t_costvariance_ID from t_costvariance"
//						+ "  where  isactive='Y' AND ad_org_ID=" + ad_org_ID + " and m_product_id = " + M_Product_ID
//						+ " and m_costelement_id = 1000011" + " and m_attributesetinstance_id = "
//						+ m_attributesetinstance_id;
				sql = " Select currentcostprice,currentqty,t_costvariance_ID from t_costvariance"
						+ "  where  isactive='Y' AND ad_org_ID=" + ad_org_ID + " and m_product_id = " + M_Product_ID
						+ " " + " and m_attributesetinstance_id = "
						+ m_attributesetinstance_id +" and m_costelement_id = 1000011";

				pstmt = null;
				rs = null;
				try {
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					while (rs.next()) {

						currentcostprice = rs.getBigDecimal(1);
						currentqty = rs.getBigDecimal(2);
						t_costvariance_ID = rs.getInt(3);
						updatedcurrentcostprice=rs.getBigDecimal(1);
					}
				} catch (SQLException e) {
					log.log(Level.SEVERE, sql.toString(), e);
				} finally {
					DB.close(rs, pstmt);
					rs = null;
					pstmt = null;
				}
				//BigDecimal updatedcurrentcostprice = currentcostprice;
				MProductionLine pp = new MProductionLine(Env.getCtx(), column_ID, get_TrxName());
				MProductionPlan plan = new MProductionPlan(Env.getCtx(), pp.getM_ProductionPlan_ID(), get_TrxName());
				MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, get_TrxName());
				if (qty.signum() == -1) {// issue only

					if (currentqty.signum() == 0) {
						StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty=" + currentqty
								+ ",amt=" + Env.ZERO + ", processed='N'" + " where  t_costvariancedetail_ID="
								+ t_costvariancedetail22_ID);
						int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
						if (noLine < 1) {
							throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
						}
						continue;
					}
					BigDecimal balance = currentqty.add(pp.getMovementQty());
					if (balance.signum() == -1) {
						BigDecimal totalCost = currentqty.multiply(currentcostprice);
						currentcostprice = totalCost.divide(pp.getMovementQty().abs(), 10, BigDecimal.ROUND_HALF_UP);
						costvarianceQty = currentqty.negate();
					} else {
						costvarianceQty = pp.getMovementQty();
					}

					// need correct t_costvariancedetail22 for produce product
					StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty="
							+ pp.getMovementQty() + ", amt=" + currentcostprice + ", processed='N'"
							+ " where  t_costvariancedetail_ID=" + t_costvariancedetail22_ID);
					int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
					if (noLine < 1) {
						throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
					}
					String retValue = "";
					retValue = mCostVariance.Savecostvariance_average(get_TrxName(), pp.getAD_Org_ID(),
							updatedcurrentcostprice, costvarianceQty, m_attributesetinstance_id, M_CostElement_ID,
							pp.getM_Product_ID());
					if (retValue.compareTo("@OK@") != 0) {
						throw new AdempiereSystemError(" costvariance_average Error. AD_Org_ID=" + pp.getAD_Org_ID()
								+ " m_attributesetinstance_id=" + m_attributesetinstance_id + " M_Product_ID="
								+ pp.getM_Product_ID());
					}
					m_production_IDRepost = m_production_IDRepost + "," + plan.getM_Production_ID();

				} else { // receive
					BigDecimal varamt = Env.ZERO;
					sql = " select COALESCE(sum(amt*qty*(-1)),0) from T_CostVariancedetail cd"
							+ " where amt!=0 and  m_costelement_id = 1000011 and m_productionLine_id in ( "
							+ " select m_productionLine_id from m_productionLine "
							// + " where m_production_id="+getM_Production_ID() // block for multiple plan
							+ " where  m_productionplan_ID=" + plan.get_ID()
							+ " and movementqty<0 ) ";
					Boolean conf = false;
					pstmt = null;
					rs = null;
					try {
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs = pstmt.executeQuery();
						if (rs.next()) {
							varamt = rs.getBigDecimal(1);
						}

					} catch (SQLException e) {
						log.log(Level.SEVERE, sql.toString(), e);
					} finally {
						DB.close(rs, pstmt);
						rs = null;
						pstmt = null;
					}
					
					//-------------------------------------Added 16 July 2025------------------------------
					BigDecimal totOutputStdAmt=Env.ZERO;
					BigDecimal LineStdAmt=Env.ZERO;
					sql=" select m_productionLine_id,sum(amt),M_product_id from m_Costdetail cd"
							+ " where "
							+ " m_productionLine_id in"
							+ " ( select m_productionLine_id from m_productionLine"
							+ " where m_productionplan_id ="+plan.get_ID()
							+ " and movementqty>0  ) group by m_productionLine_id,M_product_id";

					try {
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs = pstmt.executeQuery();
						while (rs.next()) {
							if(rs.getInt(1)==column_ID)
								LineStdAmt=rs.getBigDecimal(2);
							totOutputStdAmt=totOutputStdAmt.add(rs.getBigDecimal(2));
						}
					} catch (SQLException e) {
						log.log(Level.SEVERE, sql.toString(), e);
					}
					finally {
						DB.close(rs, pstmt);
						rs = null;
						pstmt = null;
					}
					if(totOutputStdAmt.signum()<1){
						return "No Standerd Cost Found for All Produce Product.";
					}
					BigDecimal div=totOutputStdAmt.subtract(LineStdAmt);
					if(div.signum()!=0)
						varamt=varamt.divide(totOutputStdAmt, 20, BigDecimal.ROUND_HALF_UP).multiply(LineStdAmt);				
					//-------------------------------------Added 16 July 2025------------------------------

					if (varamt.compareTo(Env.ZERO) == 0) {
						StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty=" + currentqty
								+ ",amt=" + Env.ZERO + ", processed='N'" + " where  t_costvariancedetail_ID="
								+ t_costvariancedetail22_ID);
						int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
						if (noLine < 1) {
							throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
						}
						continue;
					}
					currentcostprice = varamt.divide(pp.getMovementQty(), 10, BigDecimal.ROUND_HALF_UP);
					// need correct t_costvariancedetail22 for produce product
					StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty="
							+ pp.getMovementQty() + ", amt=" + currentcostprice + ", processed='N'"
							+ " where  t_costvariancedetail_ID=" + t_costvariancedetail22_ID);
					int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
					if (noLine < 1) {
						throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
					}

					String retValue = mCostVariance.Savecostvariance_average(get_TrxName(), pp.getAD_Org_ID(),
							currentcostprice, pp.getMovementQty(), pp.getM_AttributeSetInstance_ID(), M_CostElement_ID,
							pp.getM_Product_ID());
					if (retValue.compareTo("@OK@") != 0) {
						throw new AdempiereSystemError(" costvariance_average Error. AD_Org_ID=" + pp.getAD_Org_ID()
								+ " m_attributesetinstance_id=" + m_attributesetinstance_id + " M_Product_ID="
								+ pp.getM_Product_ID());
					}
					m_production_IDRepost = m_production_IDRepost + "," + plan.getM_Production_ID();
				}
			} // end PP_Cost_Collector_ID
			else if (type.compareTo("PP_Cost_Collector_ID") == 0) {
				// get amt qty from t_costvariance
				
//				sql = " Select currentcostprice,currentqty,t_costvariance_ID from t_costvariance"
//						+ "  where  isactive='Y' AND ad_org_ID=" + ad_org_ID + " and m_product_id = " + M_Product_ID
//						+ " and m_costelement_id = 1000011" + " and m_attributesetinstance_id = "
//						+ m_attributesetinstance_id;
				
				sql = " Select currentcostprice,currentqty,t_costvariance_ID from t_costvariance"
						+ "  where  isactive='Y' AND ad_org_ID=" + ad_org_ID + " and m_product_id = " + M_Product_ID
						+ " " + " and m_attributesetinstance_id = "
						+ m_attributesetinstance_id +" and m_costelement_id = 1000011";

				pstmt = null;
				rs = null;
				try {
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					while (rs.next()) {

						currentcostprice = rs.getBigDecimal(1);
						currentqty = rs.getBigDecimal(2);
						t_costvariance_ID = rs.getInt(3);
					}
				} catch (SQLException e) {
					log.log(Level.SEVERE, sql.toString(), e);
				} finally {
					DB.close(rs, pstmt);
					rs = null;
					pstmt = null;
				}
				X_PP_Cost_Collector pp = new X_PP_Cost_Collector(Env.getCtx(), column_ID, get_TrxName());
				MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, get_TrxName());
				if (qty.signum() == -1) {// issue only

					if (currentqty.signum() == 0) {
						StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty=" + currentqty
								+ ",amt=" + Env.ZERO + ", processed='N'" + " where  t_costvariancedetail_ID="
								+ t_costvariancedetail22_ID);
						int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
						if (noLine < 1) {
							throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
						}
						continue;
					}
					BigDecimal balance = currentqty.add(pp.getMovementQty().negate());
					BigDecimal lieQty1 = Env.ZERO;
					BigDecimal lieQty = pp.getMovementQty().negate();
					if (balance.signum() == -1) {
						BigDecimal totalCost = currentqty.multiply(currentcostprice);
						currentcostprice = totalCost.divide(pp.getMovementQty().abs(), 12, BigDecimal.ROUND_HALF_UP);
						lieQty1 = currentqty.negate();
					} else {
						lieQty1 = lieQty;
					}
					// need correct t_costvariancedetail22 for produce product
					StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty=" + lieQty
							+ ",amt=" + currentcostprice + ", processed='N'" + " where  t_costvariancedetail_ID="
							+ t_costvariancedetail22_ID);
					int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
					if (noLine < 1) {
						throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
					}
					String retValue = "";
					retValue = mCostVariance.Savecostvariance_average(get_TrxName(), pp.getAD_Org_ID(),
							currentcostprice, lieQty1, m_attributesetinstance_id, M_CostElement_ID,
							pp.getM_Product_ID());
					if (retValue.compareTo("@OK@") != 0) {
						throw new AdempiereSystemError(" costvariance_average Error. AD_Org_ID=" + pp.getAD_Org_ID()
								+ " m_attributesetinstance_id=" + m_attributesetinstance_id + " M_Product_ID="
								+ pp.getM_Product_ID());
					}
					PP_Cost_Collector_IDRepost = PP_Cost_Collector_IDRepost + "," + column_ID;
				} else { // receive
					BigDecimal totalCapitalVarAmt = Env.ZERO;
					sql = " SELECT coalesce(sum(amt*(qty*-1)),0) FROM t_costvariancedetail cc "
							+ " where cc.M_CostElement_ID=" + M_CostElement_ID + " and cc.PP_Cost_Collector_ID in ( "
							+ " select PP_Cost_Collector_ID from PP_Cost_Collector" + " where  PP_Order_ID="
							+ pp.getPP_Order_ID() + " and costcollectortype='" + pp.COSTCOLLECTORTYPE_ComponentIssue
							+ "') ";
					pstmt = null;
					rs = null;
					try {
						pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						rs = pstmt.executeQuery();
						if (rs.next()) {
							totalCapitalVarAmt = rs.getBigDecimal(1);
						}

					} catch (SQLException e) {
						log.log(Level.SEVERE, sql.toString(), e);
					} finally {
						DB.close(rs, pstmt);
						rs = null;
						pstmt = null;
					}
					// ================================
					currentqty = pp.getMovementQty();
					BigDecimal totalcostprice = totalCapitalVarAmt;
					if (totalcostprice.signum() == 0) {
						StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty=" + currentqty
								+ ",amt=" + Env.ZERO + ", processed='N'" + " where  t_costvariancedetail_ID="
								+ t_costvariancedetail22_ID);
						int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
						if (noLine < 1) {
							throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
						}
						continue;
					}
					BigDecimal lieQty = pp.getMovementQty();
					currentcostprice = totalcostprice.divide(currentqty, 12, BigDecimal.ROUND_HALF_UP);
					StringBuilder sqlUPDATE = new StringBuilder(" UPDATE t_costvariancedetail set qty=" + lieQty
							+ ",amt=" + currentcostprice + ", processed='N'" + " where  t_costvariancedetail_ID="
							+ t_costvariancedetail22_ID);
					int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
					if (noLine < 1) {
						throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
					}
					String retValue = mCostVariance.Savecostvariance_average(get_TrxName(), pp.getAD_Org_ID(),
							currentcostprice, lieQty, m_attributesetinstance_id, M_CostElement_ID,
							pp.getM_Product_ID());
					if (retValue.compareTo("@OK@") != 0) {
						throw new AdempiereSystemError(" costvariance_average Error. AD_Org_ID=" + pp.getAD_Org_ID()
								+ " m_attributesetinstance_id=" + m_attributesetinstance_id + " M_Product_ID="
								+ pp.getM_Product_ID());
					}
					PP_Cost_Collector_IDRepost = PP_Cost_Collector_IDRepost + "," + column_ID;
				}
			} // end PP_Cost_Collector_ID

		}
		update();
//		StringBuilder sqlUPDATE = new StringBuilder("UPDATE PP_Cost_Collector set posted='N' where  "
//				+ "  PP_Cost_Collector_ID IN (" + PP_Cost_Collector_IDRepost + ") ");
//		int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			//throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
//		}
//
//		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=53035 AND Record_ID IN ("
//				+ PP_Cost_Collector_IDRepost + ") AND C_AcctSchema_ID=1000000"); // AD_Table_ID=53035 Manufacturing Cost
//																					// Collector
//		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			//throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
//		}
//		sqlUPDATE = new StringBuilder(
//				"UPDATE m_production set posted='N' where  " + "  m_production_ID IN (" + m_production_IDRepost + ") ");
//		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			// throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
//		}
//		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=325 AND Record_ID IN ("
//				+ m_production_IDRepost + ") AND C_AcctSchema_ID=1000000");
//		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			// throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
//		}
//		sqlUPDATE = new StringBuilder(
//				"UPDATE m_InOUT set posted='N' where  " + "  m_InOUT_ID IN (" + m_InOut_IDRepost + ") ");
//		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			 throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
//		}
//		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=319 AND Record_ID IN ("
//				+ m_InOut_IDRepost + ") AND C_AcctSchema_ID=1000000");
//		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
//		}
//		
//		//AD_Table_ID=323// move
//		sqlUPDATE = new StringBuilder(
//				"UPDATE m_movement set posted='N' where  " + "  m_movement_ID IN (" + m_movement_IDRepost + ") ");
//		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
//		}
//		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=323 AND Record_ID IN ("
//				+ m_movement_IDRepost + ") AND C_AcctSchema_ID=1000000");
//		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
//		}
//		
//		//AD_Table_ID=321// m_inventory
//		sqlUPDATE = new StringBuilder(
//				"UPDATE m_inventory set posted='N' where  " + "  m_inventory_ID IN (" + m_inventory_IDRepost + ") ");
//		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
//		}
//		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=321 AND Record_ID IN ("
//				+ m_inventory_IDRepost + ") AND C_AcctSchema_ID=1000000");
//		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
//		if (noLine < 1) {
//			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
//		}

		LocalDateTime now1 = LocalDateTime.now();
        System.out.println("Current Time: " + now1.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        Duration diff1 = Duration.between(now1, now);
        // Print time differences
        System.out.printf("Difference  (Earlier -> Now): %d hours, %d minutes%n",
                diff1.toHours(), diff1.toMinutesPart());


		return "Start: "+now+" --> Total Updated: "+t_costvariancedetail22List.size()+"   --> END: "+now1+"  --> Difference  (Earlier -> Now):(hours) "+diff1.toHours()+" "
				+ " (minutes): " +diff1.toMinutesPart();

	}
	public void update() throws AdempiereSystemError {
		StringBuilder sqlUPDATE = new StringBuilder("UPDATE PP_Cost_Collector set posted='N' where  "
				+ "  PP_Cost_Collector_ID IN (" + PP_Cost_Collector_IDRepost + ") ");
		int noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			//throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
		}

		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=53035 AND Record_ID IN ("
				+ PP_Cost_Collector_IDRepost + ") AND C_AcctSchema_ID=1000000"); // AD_Table_ID=53035 Manufacturing Cost
																					// Collector
		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			//throw new AdempiereSystemError("Error: " + sqlUPDATE.toString());
		}
		sqlUPDATE = new StringBuilder(
				"UPDATE m_production set posted='N' where  " + "  m_production_ID IN (" + m_production_IDRepost + ") ");
		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			// throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
		}
		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=325 AND Record_ID IN ("
				+ m_production_IDRepost + ") AND C_AcctSchema_ID=1000000");
		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			// throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
		}
		sqlUPDATE = new StringBuilder(
				"UPDATE m_InOUT set posted='N' where  " + "  m_InOUT_ID IN (" + m_InOut_IDRepost + ") ");
		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
		}
		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=319 AND Record_ID IN ("
				+ m_InOut_IDRepost + ") AND C_AcctSchema_ID=1000000");
		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			// throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
		}
		
		//AD_Table_ID=323// move
		sqlUPDATE = new StringBuilder(
				"UPDATE m_movement set posted='N' where  " + "  m_movement_ID IN (" + m_movement_IDRepost + ") ");
		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
		}
		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=323 AND Record_ID IN ("
				+ m_movement_IDRepost + ") AND C_AcctSchema_ID=1000000");
		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
		}
		
		//AD_Table_ID=321// m_inventory
		sqlUPDATE = new StringBuilder(
				"UPDATE m_inventory set posted='N' where  " + "  m_inventory_ID IN (" + m_inventory_IDRepost + ") ");
		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
		}
		sqlUPDATE = new StringBuilder("DELETE Fact_Acct WHERE AD_Table_ID=321 AND Record_ID IN ("
				+ m_inventory_IDRepost + ") AND C_AcctSchema_ID=1000000");
		noLine = DB.executeUpdate(sqlUPDATE.toString(), get_TrxName());
		if (noLine < 1) {
			 //throw new AdempiereSystemError("Error: "+sqlUPDATE.toString());
		}
		
		PP_Cost_Collector_IDRepost = "0";
		m_production_IDRepost = "0";
		m_InOut_IDRepost = "0";
		m_movement_IDRepost = "0";
		m_inventory_IDRepost = "0";
	}

} // AllocationAuto