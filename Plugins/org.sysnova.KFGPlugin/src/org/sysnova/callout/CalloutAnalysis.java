package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAssetTransfer;
import org.compiere.model.MTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class CalloutAnalysis implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("LT_Analysis")) {
			if ((columnName.equalsIgnoreCase("LT_SampleRegistration_ID"))) {
				if (mField.getValue() != null) {
					if (value != null) {
						return AanalysisM_Product(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}
		//
		if (tableName.equalsIgnoreCase("LT_AnalysisLine")) {
			if ((columnName.equalsIgnoreCase("LT_Analysis_ID"))) {
				if (mField.getValue() != null) {
					if (value != null) {
						return AanalysisLineTestID(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}

		return null;
	}

	public String AanalysisM_Product(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
		 
		Integer LT_SampleRegistration_ID = (Integer) value;
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql1 = "";
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Product_ID = null;

		// Added by Shusmita to check whether the selected sampleRegistration ID is
		// processed or not.If it is not processed then the data can not be saved.

		sql1 = "SELECT LT_SampleRegistration_ID FROM LT_SampleRegistration WHERE Processed='Y' and LT_SampleRegistration_ID ="
				+ LT_SampleRegistration_ID;

		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			rs1 = pstmt1.executeQuery();
			if (rs1.next()) {
				sql = "SELECT M_Product_ID FROM M_Product WHERE  M_Product.M_Product_ID =( SELECT M_Product_ID FROM LT_SampleRegistration WHERE LT_SampleRegistration.LT_SampleRegistration_ID="
						+ LT_SampleRegistration_ID + ")";
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				if (rs.next()) {
					Product_ID = rs.getInt(1);

				}
			} else {
				mTab.setValue("LT_SampleRegistration_ID", null);
				mTab.fireDataStatusEEvent("This Sample Registration is not processed", "", false);

			}
			rs1.close();
			pstmt1.close();
		}

		catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs1 = null;
			pstmt1 = null;
			rs = null;
			pstmt = null;

		}
		if (Product_ID != null) {
			mTab.setValue("M_Product_ID", Product_ID);

		}

		return "";
	}

	public String AanalysisLineTestID(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Integer LT_Analysis_ID = (Integer) value;
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp serviceDate = null;
		Timestamp dob = null;
		Integer Test_ID = null;

		sql = "SELECT LT_labTest_ID from LT_Analysis WHERE LT_Analysis.LT_Analysis_ID=" + LT_Analysis_ID;

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				Test_ID = rs.getInt(1);

			}
		}

		catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (Test_ID != null) {
			mTab.setValue("LT_labTest_ID", Test_ID);

		}

		return "";
	}

}