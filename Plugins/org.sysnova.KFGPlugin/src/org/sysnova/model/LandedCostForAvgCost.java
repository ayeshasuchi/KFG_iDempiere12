package org.sysnova.model;

/************************************************************
 * Landed cost calculation for Average Invoice Costing Method
 * @Mail: Landed cost calculation_Draft (Revised)
 * @Date: 14 May 2019
 * @author Rifat
 ************************************************************/

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.compiere.acct.DocLine;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAcctSchemaElement;
import org.compiere.model.MConversionRate;
import org.compiere.model.MCostDetail;
import org.compiere.model.MCostElement;
import org.compiere.model.MCostVariance;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocator;
import org.compiere.model.MOrder;
import org.compiere.model.MProduct;
import org.compiere.model.X_T_Inv;
import org.compiere.model.X_T_Lc;
import org.compiere.report.MReportTree;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.ValueNamePair;

public class LandedCostForAvgCost {

	public static String FindPOLCMethod(MOrder order, String TrxName) {
		String retValue = "@OK@";
		StringBuffer sql = new StringBuffer("");
		int T_LC_ID = 0;
		sql.append(" select T_LC_ID from T_LC where c_order_ID= " + order.get_ID());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				T_LC_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			return "" + e;
		}
		if (T_LC_ID > 1) {
			return retValue;
		}

		X_T_Lc lcsave = new X_T_Lc(order.getCtx(), T_LC_ID, order.get_TrxName());
		lcsave.setC_Order_ID(order.get_ID());
		lcsave.setC_BPartner_ID(order.getC_BPartner_ID());
		lcsave.setlcno("--");
		// =-==by ayesha for std cost
		if (order.get_ValueAsInt("T_ProformaInvoice_ID") > 1)
			lcsave.setT_ProformaInvoice_ID(order.get_ValueAsInt("T_ProformaInvoice_ID"));
		// end
		lcsave.setlctype("M");
		lcsave.setAD_Org_ID(order.getAD_Org_ID());
		lcsave.setIsSOTrx(false);
		lcsave.setNote(order.getDescription());
		if (!lcsave.save()) {
			ValueNamePair err = CLogger.retrieveError();
			return "LC Document Not Created. " + err.getName();
		}
		return retValue;
	}

	public static String getIssettlement(MOrder order, String TrxName) {
		String retValue = "@OK@";
		StringBuffer sql = new StringBuffer("");
		int T_LC_ID = 0;
		boolean issettele = false;
		sql.append(" select Issettlement,T_LC_ID from T_LC where c_order_ID= " + order.get_ID());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				issettele = rs.getBoolean(1);
				T_LC_ID = rs.getInt(2);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			return "" + e;
		}
		if (T_LC_ID < 1) {
			return "LC Document Not Created.";
		}
		if (issettele) {
			return "LC Document Already settled.";
		}

		return retValue;
	}

	public static BigDecimal getLcsettlementAmt(MOrder order, String TrxName, MAcctSchema as) {

		BigDecimal costs = Env.ONEHUNDRED;

		int precision = as.getCostingPrecision();
		if (costs.scale() > precision)
			costs = costs.setScale(precision, BigDecimal.ROUND_HALF_UP);
		return costs;
	}

	public static int getptransit_acct(MOrder order, String TrxName) {

		int Account_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT p_transit_acct FROM C_AcctSchema_Default WHERE AD_Client_ID=" + order.getAD_Client_ID());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
				Account_ID = rs.getInt(1);
			rs.close();
			pstmt.close();
		} catch (SQLException e) {

		}
		return Account_ID;
	}

	public static int getC_Order_ID(int c_invoiceLine_ID, String TrxName) {

		int c_order_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("select i.c_order_ID from  c_invoiceLine il join c_invoice i on (i.c_invoice_ID=il.c_invoice_ID)"
				+ " where c_invoiceLine_ID= " + c_invoiceLine_ID);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
				c_order_ID = rs.getInt(1);
			rs.close();
			pstmt.close();
		} catch (SQLException e) {

		}
		return c_order_ID;
	}

	public static String createMRCostDetailForAvg(MInOutLine line, String TrxName) {
		String retValue = "@OK@";

		// Get Account Schemas to create MCostDetail
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(line.getCtx(), line.getAD_Client_ID());
		for (int asn = 0; asn < acctschemas.length; asn++) {
			MAcctSchema as = acctschemas[asn];

			boolean skip = false;
			if (as.getAD_OrgOnly_ID() != 0) {
				if (as.getOnlyOrgs() == null)
					as.setOnlyOrgs(MReportTree.getChildIDs(line.getCtx(), 0,
							MAcctSchemaElement.ELEMENTTYPE_Organization, as.getAD_OrgOnly_ID()));

				// Header Level Org
				skip = as.isSkipOrg(line.getAD_Org_ID());
				// Line Level Org
				skip = as.isSkipOrg(line.getAD_Org_ID());
			}
			if (skip)
				continue;

			BigDecimal costs = null;

			MCostDetail cd = null;
			cd = MCostDetail.get(Env.getCtx(), "M_InOutLine_ID=?", line.getM_InOutLine_ID(),
					line.getM_AttributeSetInstance_ID(), as.getC_AcctSchema_ID(), line.get_TrxName());

			if (cd != null)
				costs = cd.getAmt();
			if (costs == null || costs.signum() == 0) {
				costs = Env.ZERO;
				StringBuffer sql = new StringBuffer("");
				MInOut ship = new MInOut(Env.getCtx(), line.getM_InOut_ID(), TrxName);
				
				int T_Inv_ID = ship.get_ValueAsInt("T_Inv_ID");
				sql.append(
						"select COALESCE(sum(invamt),0) from  T_Lcsettlement where IsCalculated='Y' AND c_orderLine_Id="
								+ line.getC_OrderLine_ID() + " and AD_Client_ID=" + line.getAD_Client_ID());

				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next())
						costs = costs.add(rs.getBigDecimal(1));
					rs.close();
					pstmt.close();
				} catch (SQLException e) {
					String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
							+ line.getAD_Org_ID();
					return error;
				}
				sql = new StringBuffer("");
				sql.append("select COALESCE(sum(provamt),0) from T_LcProvision"
						+ " where IsCalculated='Y' AND T_Inv_ID=" + T_Inv_ID + " and M_Product_id="
						+ line.getM_Product_ID() + " and AD_Client_ID=" + line.getAD_Client_ID());

				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next())
						costs = costs.add(rs.getBigDecimal(1));
					rs.close();
					pstmt.close();
				} catch (SQLException e) {

					String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
							+ line.getAD_Org_ID();
					return error;
				}

				sql = new StringBuffer("");
				sql.append("select COALESCE(sum(invamt),0) from T_BOLsettlement"
						+ " where IsCalculated='Y' AND T_Inv_ID=" + T_Inv_ID + " and M_Product_id="
						+ line.getM_Product_ID() + " and AD_Client_ID=" + line.getAD_Client_ID());

				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next())
						costs = costs.add(rs.getBigDecimal(1));
					rs.close();
					;
					pstmt.close();
				} catch (SQLException e) {
					String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
							+ line.getAD_Org_ID();
					return error;
				}
			}
			if (costs == null || costs.signum() == 0) // zero costs OK
			{
				MProduct product = line.getProduct();
				if (product.isStocked()) {
					String error = "NO LC settelment+LcProvision+BOL settlement value found."
							+ "\n CurrentCost qty or rate is already -ve or will become -ve after this transaction for product: "
							+ line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID();
					return error;
				} else // ignore service
					continue;
			} else {
				costs = costs.multiply(line.getMovementQty());
			}

			if (!MCostDetail.createShipment(as, line.getAD_Org_ID(), line.getM_Product_ID(),
					line.getM_AttributeSetInstance_ID(), line.getM_InOutLine_ID(), 0, costs.abs(), line.getQtyEntered(),
					line.getDescription(), false, line.get_TrxName()))
				return "Cannot create cost Detail record. \n CurrentCost qty or rate is already -ve or will become -ve after this transaction for product: "
						+ line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID();
		}

		return retValue;
	}

	public static String createMRCostDetail(MInOutLine line, String TrxName) {
		String retValue = "@OK@";

		// Get Account Schemas to create MCostDetail
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(line.getCtx(), line.getAD_Client_ID());
		for (int asn = 0; asn < acctschemas.length; asn++) {
			MAcctSchema as = acctschemas[asn];

			boolean skip = false;
			if (as.getAD_OrgOnly_ID() != 0) {
				if (as.getOnlyOrgs() == null)
					as.setOnlyOrgs(MReportTree.getChildIDs(line.getCtx(), 0,
							MAcctSchemaElement.ELEMENTTYPE_Organization, as.getAD_OrgOnly_ID()));

				// Header Level Org
				skip = as.isSkipOrg(line.getAD_Org_ID());
				// Line Level Org
				skip = as.isSkipOrg(line.getAD_Org_ID());
			}
			if (skip)
				continue;

			BigDecimal costs = null;

			MCostDetail cd = null;
			cd = MCostDetail.get(Env.getCtx(), "M_InOutLine_ID=?", line.getM_InOutLine_ID(),
					line.getM_AttributeSetInstance_ID(),
					// as.getC_AcctSchema_ID(), line.get_TrxName());
					as.getC_AcctSchema_ID(), TrxName);

			if (cd != null)
				costs = cd.getAmt();

			// =========for std cost
			HashMap StdCostMap = new HashMap();
			StringBuffer sql = new StringBuffer("");

			// Find Material Cost Element
			sql = new StringBuffer("");
			sql.append(" Select M_Costelement_ID from M_Costelement where ad_client_ID=" + line.getAD_Client_ID()
					+ " and name='Material'");
			int Material_M_Costelement_ID = 0;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					Material_M_Costelement_ID = rs.getInt(1);
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {

				String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
						+ line.getAD_Org_ID();
				return error;
			}
			if (Material_M_Costelement_ID < 1) {
				String error = "Cost Element Material Not Found";
				return error;
			}

			// Find Material+Factory Overhead+ All provision
			sql = new StringBuffer("");
			sql.append(" select sum(currentcostprice+currentcostpricell) from M_Cost c"
					+ "   join M_Costelement e on (c.M_Costelement_ID=e.M_Costelement_ID)" + "   where c.AD_Org_ID="
					+ line.getAD_Org_ID() + " and c.M_Product_ID=" + line.getM_Product_ID()
					+ " and costingmethod='S' ");
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					BigDecimal MaterialAmt = rs.getBigDecimal(1);
					if (StdCostMap.containsKey(Material_M_Costelement_ID)) {
						BigDecimal totamt = (BigDecimal) StdCostMap.get(Material_M_Costelement_ID);
						totamt = totamt.add(MaterialAmt);
						StdCostMap.put(Material_M_Costelement_ID, totamt);
					} else {
						StdCostMap.put(Material_M_Costelement_ID, MaterialAmt);
					}
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {

				String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
						+ line.getAD_Org_ID();
				return error;
			}
			if (StdCostMap.size() < 1) {
				String error = "Material Cost Not Found";
				return error;
			}

			// Find Other Cost element Std Value
			sql = new StringBuffer("");
			sql.append(" select c.M_Costelement_ID,sum(currentcostprice+currentcostpricell) from M_Cost c "
					+ "   join M_Costelement e on (c.M_Costelement_ID=e.M_Costelement_ID)" + "   where c.AD_Org_ID="
					+ line.getAD_Org_ID() + " and c.M_Product_ID=" + line.getM_Product_ID()
					+ " AND costingmethod is null Group by c.M_Costelement_ID ");
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					BigDecimal Amt = rs.getBigDecimal(2);
					int Costelement_ID = rs.getInt(1);
					if (StdCostMap.containsKey(Costelement_ID)) {
						BigDecimal totamt = (BigDecimal) StdCostMap.get(Costelement_ID);
						totamt = totamt.add(Amt);
						StdCostMap.put(Costelement_ID, totamt);
					} else {
						StdCostMap.put(Costelement_ID, Amt);
					}
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {

				String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
						+ line.getAD_Org_ID();
				return error;
			}

			// Create Costdetails for Std Material cost
			Iterator iterator = StdCostMap.keySet().iterator();
			while (iterator.hasNext()) {
				int Costelement_ID = (Integer) iterator.next();
				BigDecimal elementAmt = (BigDecimal) StdCostMap.get(Costelement_ID);
				if (elementAmt.signum() == 0) {
					continue;
				}
				if (!MCostDetail.createShipment(as, line.getAD_Org_ID(), line.getM_Product_ID(),
						line.getM_AttributeSetInstance_ID(), line.getM_InOutLine_ID(), Costelement_ID,
						elementAmt.multiply(line.getMovementQty()), line.getQtyEntered(), line.getDescription(), false,
						TrxName))
					return "Cannot create cost Detail record. \n CurrentCost qty or rate is already -ve or will become -ve after this transaction for product: "
							+ line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID();
			}

			/// end

			if (costs == null || costs.signum() == 0) {
				costs = Env.ZERO;
				// StringBuffer
				sql = new StringBuffer("");
				MInOut ship = new MInOut(Env.getCtx(), line.getM_InOut_ID(), TrxName);
				int T_Inv_ID = ship.get_ValueAsInt("T_Inv_ID");
				// ========Ayesha for std cost
				// sql.append("select COALESCE(sum(invamt),0) from T_Lcsettlement where
				// IsCalculated='Y' AND c_orderLine_Id="+line.getC_OrderLine_ID()
				// + " and AD_Client_ID="+line.getAD_Client_ID());

				sql.append(" select COALESCE(sum(invamt),0),m_costelement_ID from  T_Lcsettlement l"
						+ " join c_invoiceline cl on (cl.c_invoiceline_ID=l.c_invoiceline_ID)"
						+ " join m_product p on (cl.m_product_ID=p.m_product_ID)"
						+ " join m_product_category pc on (pc.m_product_category_ID=p.m_product_category_ID)"
						+ " where IsCalculated='Y' AND l.c_orderLine_Id=" + line.getC_OrderLine_ID()
						+ " and l.AD_Client_ID=" + line.getAD_Client_ID() + " group by m_costelement_ID");

				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
					ResultSet rs = pstmt.executeQuery();
					// ========Ayesha for std cost
					/*
					 * if (rs.next()) costs = costs.add(rs.getBigDecimal(1));
					 */
					while (rs.next()) {
						BigDecimal Amt = rs.getBigDecimal(1).negate();
						int Costelement_ID = rs.getInt(2);
						if (StdCostMap.containsKey(Costelement_ID)) {
							BigDecimal totamt = (BigDecimal) StdCostMap.get(Costelement_ID);
							totamt = totamt.add(Amt);
							StdCostMap.put(Costelement_ID, totamt);
						} else {
							StdCostMap.put(Costelement_ID, Amt);
						}
					}
					// end
					rs.close();
					pstmt.close();
				} catch (SQLException e) {
					String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
							+ line.getAD_Org_ID();
					return error;
				}

				// T_LcProvision
				sql = new StringBuffer("");

				// ==========by ayesha for std cost
				/*
				 * sql.append("select COALESCE(sum(provamt),0) from T_LcProvision" +
				 * " where IsCalculated='Y' AND T_Inv_ID="+ship.getT_Inv_ID() +
				 * " and M_Product_id="+line.getM_Product_ID() +
				 * " and AD_Client_ID="+line.getAD_Client_ID());
				 */

				sql.append(" select COALESCE(sum(provamt),0),m_costelement_ID from T_LcProvision  lcp"
						+ " join m_product p on (lcp.m_serviceproduct_ID=p.m_product_ID)"
						+ " join m_product_category pc on (pc.m_product_category_ID=p.m_product_category_ID)"
						+ " where IsCalculated='Y' AND lcp.T_Inv_ID=" + T_Inv_ID + " and lcp.M_Product_id="
						+ line.getM_Product_ID() + " and lcp.AD_Client_ID=" + line.getAD_Client_ID()
						+ " group by p.name,m_costelement_ID");

				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
					ResultSet rs = pstmt.executeQuery();
					/*
					 * if (rs.next()) costs = costs.add(rs.getBigDecimal(1));
					 */
					while (rs.next()) {
						BigDecimal Amt = rs.getBigDecimal(1).negate();
						int Costelement_ID = rs.getInt(2);
						if (StdCostMap.containsKey(Costelement_ID)) {
							BigDecimal totamt = (BigDecimal) StdCostMap.get(Costelement_ID);
							totamt = totamt.add(Amt);
							StdCostMap.put(Costelement_ID, totamt);
						} else {
							StdCostMap.put(Costelement_ID, Amt);
						}
					}
					rs.close();
					pstmt.close();
				} catch (SQLException e) {

					String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
							+ line.getAD_Org_ID();
					return error;
				}

				// =============for std cost ayesha
				// Find Actual invoice value and Rate variance
				BigDecimal invAmt = Env.ZERO;
				BigDecimal ActualinvAmt = Env.ZERO;
				// end
				sql = new StringBuffer("");
				// =============for std cost ayesha
				/*
				 * sql.append("select COALESCE(sum(invamt),0) from T_BOLsettlement" +
				 * " where IsCalculated='Y' AND T_Inv_ID="+ship.getT_Inv_ID() +
				 * " and M_Product_id="+line.getM_Product_ID() +
				 * " and AD_Client_ID="+line.getAD_Client_ID());
				 */
				sql.append(" select c_invoiceline_ID from  T_BOLsettlement " + " where IsCalculated='Y' AND T_Inv_ID="
						+ T_Inv_ID + " and M_Product_id=" + line.getM_Product_ID() + " and AD_Client_ID="
						+ line.getAD_Client_ID() + " and ruletype='Not Selected'");
				// end
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
					ResultSet rs = pstmt.executeQuery();
					// =============for std cost ayesha
					/*
					 * if (rs.next()) costs = costs.add(rs.getBigDecimal(1));
					 */
					while (rs.next()) {
						int c_invoiceline_ID = rs.getInt(1);
						MInvoiceLine il = new MInvoiceLine(line.getCtx(), c_invoiceline_ID, TrxName);
						MInvoice inv = new MInvoice(line.getCtx(), il.getC_Invoice_ID(), TrxName);

						invAmt = invAmt.add(MConversionRate.convertBase(line.getCtx(), il.getLineTotalAmt(), // CM
																												// adjusted
								inv.getC_Currency_ID(), inv.getDateAcct(), inv.getC_ConversionType_ID(),
								inv.getAD_Client_ID(), inv.getAD_Org_ID()));
						// ActualinvAmt=il.getLineTotalAmt().multiply(inv.getConversionRate());
						if ( ((BigDecimal) inv.get_Value("ConversionRate")) .signum() == 1 && inv.getC_Currency_ID() != 322) {// USD or non BDT
																										// Currency

							ActualinvAmt = il.getLineTotalAmt().multiply(((BigDecimal) inv.get_Value("ConversionRate")));
						} else {// BDT
							ActualinvAmt = il.getLineTotalAmt();
						}
					}
					// end
					rs.close();
					;
					pstmt.close();
				} catch (SQLException e) {
					String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
							+ line.getAD_Org_ID();
					return error;
				}

				// =============for std cost ayesha
				String sql1 = " select COALESCE(sum(qty),0) from T_Invline" + " where T_Inv_ID=" + T_Inv_ID
						+ " and M_Product_id=" + line.getM_Product_ID() + " and AD_Client_ID=" + line.getAD_Client_ID();
				BigDecimal linvQty = DB.getSQLValueBD(TrxName, sql1);
				if (linvQty.signum() != 1) {
					String error = "IN Pre Shipment Details (Bill Of Lading Details) window, Product "
							+ line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID() + " "
							+ " qty not found and bill of lading settlement not found for this product";
					return error;
				}
				BigDecimal MaterialAmt = invAmt.divide(linvQty.abs(), 10, BigDecimal.ROUND_HALF_UP);
				if (StdCostMap.containsKey(Material_M_Costelement_ID)) {
					BigDecimal totamt = (BigDecimal) StdCostMap.get(Material_M_Costelement_ID);
					totamt = totamt.add(MaterialAmt.negate());
					StdCostMap.put(Material_M_Costelement_ID, totamt);
				} else {
					StdCostMap.put(Material_M_Costelement_ID, MaterialAmt.negate());
				}
				BigDecimal ActialMatAmt = ActualinvAmt.divide(linvQty.abs(), 12, BigDecimal.ROUND_HALF_UP);

				// Find Material actual cost and Exchange rate Variance
				sql1 = " Select M_Costelement_ID from M_Costelement where ad_client_ID=? and name='Exchange Rate Variance'";
				int Rate_Variance_M_Costelement_ID = DB.getSQLValue(TrxName, sql1, line.getAD_Client_ID());
				if (Rate_Variance_M_Costelement_ID < 1) {
					String error = "Cost Element 'Exchange Rate Variance' Not Found";
					return error;
				}
				BigDecimal VarAmt = MaterialAmt.subtract(ActialMatAmt);
				if (StdCostMap.containsKey(Rate_Variance_M_Costelement_ID)) {
					BigDecimal totamt = (BigDecimal) StdCostMap.get(Rate_Variance_M_Costelement_ID);
					totamt = totamt.add(VarAmt);
					StdCostMap.put(Rate_Variance_M_Costelement_ID, totamt);
				} else {
					StdCostMap.put(Rate_Variance_M_Costelement_ID, VarAmt);
				}

				// Find BOLsettlement wise all cost element Actual value (except material
				// Invoice)

				sql = new StringBuffer("");
				sql.append(" select COALESCE(sum(invamt),0),m_costelement_ID from T_BOLsettlement l"
						+ " join c_invoiceline cl on (cl.c_invoiceline_ID=l.c_invoiceline_ID)"
						+ " join m_product p on (cl.m_product_ID=p.m_product_ID)"
						+ " join m_product_category pc on (pc.m_product_category_ID=p.m_product_category_ID)"
						+ " where IsCalculated='Y' AND l.T_Inv_ID=" + T_Inv_ID + " and l.M_Product_id="
						+ line.getM_Product_ID() + " and l.AD_Client_ID=" + line.getAD_Client_ID()
						+ " and ruletype!='Not Selected' group by m_costelement_ID");

				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
					ResultSet rs = pstmt.executeQuery();
					while (rs.next()) {
						BigDecimal Amt = rs.getBigDecimal(1).negate();
						int Costelement_ID = rs.getInt(2);
						if (StdCostMap.containsKey(Costelement_ID)) {
							BigDecimal totamt = (BigDecimal) StdCostMap.get(Costelement_ID);
							totamt = totamt.add(Amt);
							StdCostMap.put(Costelement_ID, totamt);
						} else {
							StdCostMap.put(Costelement_ID, Amt);
						}
					}
					rs.close();
					;
					pstmt.close();
				} catch (SQLException e) {
					String error = e.getMessage() + " " + line.getProduct().getValue() + ", AD_Org_ID: "
							+ line.getAD_Org_ID();
					return error;
				}

				// end
			}

			// Ayesha for std cost
			/*
			 * if (costs == null || costs.signum() == 0) // zero costs OK { MProduct product
			 * = line.getProduct(); if (product.isStocked()) { String error =
			 * "NO LC settelment+LcProvision+BOL settlement value found." +
			 * "\n CurrentCost qty or rate is already -ve or will become -ve after this transaction for product: "
			 * + line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID();
			 * return error; } else // ignore service continue; } else{
			 * costs=costs.multiply(line.getMovementQty()); }
			 * 
			 * if (!MCostDetail.createShipment(as, line.getAD_Org_ID(),
			 * line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(),
			 * line.getM_InOutLine_ID(), 0, costs.abs(), line.getQtyEntered(),
			 * line.getDescription(), false, line.get_TrxName())) return
			 * "Cannot create cost Detail record. \n CurrentCost qty or rate is already -ve or will become -ve after this transaction for product: "
			 * + line.getProduct().getValue() + ", AD_Org_ID: " + line.getAD_Org_ID();
			 */

			// Create All Variance for Std Material cost
			MLocator locator = new MLocator(line.getCtx(), line.getM_Locator_ID(), TrxName);
			iterator = StdCostMap.keySet().iterator();
			MCostVariance mCostVariance = new MCostVariance(Env.getCtx(), 0, TrxName);
			while (iterator.hasNext()) {
				int CostElement_ID = (Integer) iterator.next();
				int M_CostElement_ID = getcostElementReverse_ID(CostElement_ID, as, TrxName);
				if (M_CostElement_ID < 1) {
					String error = "costElement variance_ID Not Found For CostElement_ID: " + CostElement_ID + " <br>"
							+ retValue;
					return error;
				}
				BigDecimal currentcostprice = (BigDecimal) StdCostMap.get(CostElement_ID);
				if (currentcostprice.signum() == 0) {
					continue;
				}
				currentcostprice = currentcostprice.negate();

				String retValue1 = mCostVariance.createCostVariancedetail(locator.getAD_Org_ID(),
						line.getM_Product_ID(), line.getM_AttributeSetInstance_ID(), line.get_ID(), M_CostElement_ID,
						currentcostprice, line.getMovementQty(), "M_InOutLine_ID", TrxName, "N", "");
				if (retValue1.compareTo("@OK@") != 0) {
					MCostElement cl = new MCostElement(Env.getCtx(), M_CostElement_ID, TrxName);
					String error = "Line_ID" + line.get_ID() + " " + cl.getName() + " not Saved <br>" + retValue;
					return error;
				}
				retValue1 = "";
				// locator
				retValue1 = mCostVariance.Savecostvariance_average(TrxName, locator.getAD_Org_ID(), currentcostprice,
						line.getMovementQty(), line.getM_AttributeSetInstance_ID(), M_CostElement_ID,
						line.getM_Product_ID());
				if (retValue1.compareTo("@OK@") != 0) {
					MCostElement cl = new MCostElement(Env.getCtx(), M_CostElement_ID, TrxName);
					String error = "Line_ID" + line.get_ID() + " " + cl.getName() + " not Saved for Org_ID="
							+ locator.getAD_Org_ID() + "<br>" + retValue;
					return error;
				}
			}
			// end
		}

		return retValue;
	}

	public static int getadjustment_acct(MOrder order, String TrxName) {

		int Account_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT W_InvActualAdjust_Acct FROM C_AcctSchema_Default WHERE AD_Client_ID="
				+ order.getAD_Client_ID());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
				Account_ID = rs.getInt(1);
			rs.close();
			pstmt.close();
		} catch (SQLException e) {

		}
		return Account_ID;
	}

	public static boolean getIssettlementBOL(int T_inv_ID, String TrxName) {
		StringBuffer sql = new StringBuffer("");
		boolean issettele = false;
		sql.append(" select Issettlement from T_Inv where T_inv_ID= " + T_inv_ID);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				issettele = rs.getBoolean(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			return issettele;
		}

		return issettele;
	}

	public static boolean getIssettlementINvoiceLine(DocLine line, String TrxName) {
		StringBuffer sql = new StringBuffer("");
		int T_LC_ID = 0;
		boolean issettele = false;
		sql.append(" select Issettlement from c_invoiceline where c_invoiceline_ID= " + line.get_ID());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				issettele = rs.getBoolean(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			return issettele;
		}

		return issettele;
	}

	public static boolean getIsLcProvision(DocLine line, MOrder order, String TrxName) {
		StringBuffer sql = new StringBuffer("");
		int T_LcProvision_ID = 0;
		boolean IsLcProvision = false;
		// ========================================Ayesha 13/06/2020
		MInvoiceLine il = new MInvoiceLine(order.getCtx(), line.get_ID(), TrxName);
		MInvoice inv = new MInvoice(order.getCtx(), il.getC_Invoice_ID(), TrxName);
		
		int T_Inv_ID = inv.get_ValueAsInt("T_Inv_ID");
		if (T_Inv_ID < 1) {
			return IsLcProvision;
		}
		/*
		 * sql.append(" select T_LcProvision_ID from T_LcProvision" +
		 * " where m_product_id= "+line.getM_Product_ID() +
		 * " and t_Lc_ID= ( select t_Lc_ID from t_Lc lc  where lc.c_order_Id="+order.
		 * get_ID() + " )" );
		 */
		sql.append(
				" select T_LcProvision_ID from T_LcProvision" + " where m_serviceproduct_id= " + line.getM_Product_ID()
				// + " and t_Lc_ID= ( select t_Lc_ID from t_Lc lc where
				// lc.c_order_Id="+order.get_ID()+ " )" );
						+ " and t_inv_id=" + T_Inv_ID);
		// =====================================================Ayesha 13/06/2020
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				T_LcProvision_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			return IsLcProvision;
		}
		if (T_LcProvision_ID > 1) {
			return true;
		}

		return IsLcProvision;
	}

	// p_cogs_acct
	public static int getp_cogs_acct(DocLine line, int AD_Client_ID, String TrxName) {
		String sql = "SELECT p_cogs_acct " + "FROM M_Product_Acct " + "WHERE M_Product_ID=? AND AD_Client_ID=?";
		//
		int p_purchasepricevariance_acct = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, TrxName);
			pstmt.setInt(1, line.getM_Product_ID());
			pstmt.setInt(2, AD_Client_ID);
			rs = pstmt.executeQuery();
			if (rs.next())
				p_purchasepricevariance_acct = rs.getInt(1);
		} catch (SQLException e) {

		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return p_purchasepricevariance_acct;
	}

	public static int getp_purchasepricevariance_acct(DocLine line, int AD_Client_ID, String TrxName) {
		String sql = "SELECT p_purchasepricevariance_acct " + "FROM M_Product_Acct "
				+ "WHERE M_Product_ID=? AND AD_Client_ID=?";
		//
		int p_purchasepricevariance_acct = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, TrxName);
			pstmt.setInt(1, line.getM_Product_ID());
			pstmt.setInt(2, AD_Client_ID);
			rs = pstmt.executeQuery();
			if (rs.next())
				p_purchasepricevariance_acct = rs.getInt(1);
		} catch (SQLException e) {

		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return p_purchasepricevariance_acct;
	}

	public static String getT_ProformaInvoice_ID(int T_ProformaInvoice_ID, int AD_Client_ID, String TrxName) {
		String sql = "select COALESCE(T_ProformaInvoice_ID,0) from T_Lc lc" + " join T_inv i on (i.T_lc_id=lc.T_lc_id)"
				+ " where i.issettlement='Y' and lc.T_ProformaInvoice_ID= " + T_ProformaInvoice_ID
				+ " AND lc.AD_Client_ID=" + AD_Client_ID;
		//
		String retValue = "@OK@";
		int T_Proforma_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, TrxName);
			rs = pstmt.executeQuery();
			if (rs.next())
				T_Proforma_ID = rs.getInt(1);
		} catch (SQLException e) {

		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (T_Proforma_ID > 1) {
			retValue = " Under Shipment Document already issettled. You should enter PO DocumentNO and remove ProformaInvoice";
		}
		return retValue;
	}

	public static int getUnderShipment(int C_Order_Id, int AD_Client_ID, String TrxName) {
		String sql = " select T_Inv_ID from T_Inv join T_Lc on(T_Lc.T_Lc_ID=T_Inv.T_Lc_ID)"
				+ " where T_Inv.Processed='Y' and T_Lc.C_Order_Id= " + C_Order_Id + " AND T_Lc.AD_Client_ID="
				+ AD_Client_ID;
		//
		int T_Inv_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, TrxName);
			rs = pstmt.executeQuery();
			if (rs.next())
				T_Inv_ID = rs.getInt(1);
		} catch (SQLException e) {

		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return T_Inv_ID;
	}

	public static String getProductInBOL(BigDecimal lineQty, int Line, int M_Product_ID, int T_Inv_ID, int AD_Client_ID,
			String TrxName) {
		String sql = " select m_product_id,qty from T_Invline where T_Inv_Id=" + T_Inv_ID + " and m_product_id="
				+ M_Product_ID;
		//
		int m_product_id = 0;
		String retValue = "@OK@";
		BigDecimal QTY = Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, TrxName);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_product_id = rs.getInt(1);
				QTY = rs.getBigDecimal(2);
			}

		} catch (SQLException e) {

		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (m_product_id < 1) {
			X_T_Inv in = new X_T_Inv(Env.getCtx(), T_Inv_ID, TrxName);
			MProduct product = MProduct.get(Env.getCtx(), M_Product_ID);
			retValue = " Product/Item Not Found In Bill Of Lading. " + "Bill Of Lading NO: " + in.getDocumentNo()
					+ "Product: " + product.getValue() + "-" + product.getName();
		} else {
			if (QTY.compareTo(lineQty) != 0) {
				X_T_Inv in = new X_T_Inv(Env.getCtx(), T_Inv_ID, TrxName);
				MProduct product = MProduct.get(Env.getCtx(), M_Product_ID);
				retValue = " In Invoice Line Product Quantity Mismatch with In Bill Of Lading Quantity. "
						+ " Bill Of Lading NO: " + in.getDocumentNo() + " Product: " + product.getValue() + "-"
						+ product.getName() + " Line NO: " + Line + " Bill Of Lading Qty: " + QTY + "Invoice Line Qty: "
						+ lineQty;
			}
		}
		return retValue;
	}

	public static int getLCT_ProformaInvoice_ID(MOrder order, String TrxName) {
		String retValue = "@OK@";
		StringBuffer sql = new StringBuffer("");
		int T_ProformaInvoice_ID = 0;
		boolean issettele = false;
		sql.append(" select T_ProformaInvoice_ID from T_LC where c_order_ID= " + order.get_ID());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), TrxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				T_ProformaInvoice_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
		}
		return T_ProformaInvoice_ID;
	}

	public static int getcostElementReverse_ID(int costElementData_ID, MAcctSchema as, String trxName) {
		int m_costElementvariance_ID = 0;
		String sql = " SELECT m_costElementvariance_ID FROM  M_CostElement_Acct" + " WHERE  m_costElement_ID=?"
				+ " AND AD_Client_ID=? and isActive='Y'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			pstmt.setInt(1, costElementData_ID);
			pstmt.setInt(2, as.getAD_Client_ID());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_costElementvariance_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			throw new DBException(e, sql);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return m_costElementvariance_ID;
	}

}
