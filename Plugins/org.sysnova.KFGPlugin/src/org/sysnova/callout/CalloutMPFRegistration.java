package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.model.X_T_MPF_Registration;

public class CalloutMPFRegistration implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutMPFRegistration.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_MPF_Registration")) {
			if (columnName.equalsIgnoreCase("C_Order_ID")) {
				if (mField.getValue() != null) {
					if (value != null) {
						return orderDetails(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}

		return null;
	}

	public String orderDetails(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		Integer C_Order_ID = (Integer) value;
		if (C_Order_ID == null || C_Order_ID.intValue() == 0)
			return "";

		String sql = "";
		PreparedStatement pstmt = null;

		sql = " Select line.m_product_id " + " from c_orderline line "
				+ " join c_order ordr on (ordr.c_order_id = line.c_order_id) "
				+ " where ordr.C_Order_ID=? and issotrx = 'N'";

		ResultSet rs_2 = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, C_Order_ID.intValue());
			rs_2 = pstmt.executeQuery();
			if (rs_2.next()) {
				if (rs_2.getInt(1) != 1003006) {
					mTab.fireDataStatusEEvent("Please select purchase order where maize exists.", "", false);
					mTab.setValue("C_Order_ID", null);
					return "";
				}
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return e.getLocalizedMessage();
		}

		sql = " Select T_MPF_Registration_ID from T_MPF_Registration" + " where isreject = 'N' and C_Order_ID=? " + " ";

		ResultSet rs_1 = null;
		BigDecimal shipmentQty = Env.ZERO;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, C_Order_ID.intValue());
			rs_1 = pstmt.executeQuery();
			while (rs_1.next()) {
				int T_MPF_Registration_ID = rs_1.getInt(1);
				if (T_MPF_Registration_ID > 0) {
					X_T_MPF_Registration mpf = new X_T_MPF_Registration(Env.getCtx(), T_MPF_Registration_ID, null);
					int M_Inout_ID = 0;
					M_Inout_ID = mpf.getM_InOut_ID();
					if (M_Inout_ID == 0) {
						shipmentQty = shipmentQty.add(mpf.getWeight());

					}
				}
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return e.getLocalizedMessage();
		}

		sql = " select ordr.dateordered,ordr.datepromised,bp.C_BPartner_ID bp,qtyordered,qtydelivered "
				+ " From c_order ordr " // 4..5
				+ " join C_BPartner bp on (bp.C_BPartner_ID = ordr.C_BPartner_ID) " // 6..8
				+ " join C_orderline line on (line.c_order_id = ordr.c_order_id) " + " WHERE  ordr.C_Order_ID =?" // 1
				+ " ";

		pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, C_Order_ID.intValue());
			rs = pstmt.executeQuery();
			if (rs.next()) {

				BigDecimal onHandQty = Env.ZERO;

				onHandQty = rs.getBigDecimal(4).subtract(rs.getBigDecimal(5).add(shipmentQty));
				mTab.setValue("DateOrdered", rs.getTimestamp(1));
				mTab.setValue("DatePromised", rs.getTimestamp(2));
				mTab.setValue("QtyOrdered", rs.getBigDecimal(4));
				mTab.setValue("C_BPartner_ID", rs.getInt(3));
				mTab.setValue("QtyDelivered", rs.getBigDecimal(5));
				mTab.setValue("onhand_qty", onHandQty);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return e.getLocalizedMessage();
		} finally {
			DB.close(rs, pstmt);

		}
		return null;

	}

}
