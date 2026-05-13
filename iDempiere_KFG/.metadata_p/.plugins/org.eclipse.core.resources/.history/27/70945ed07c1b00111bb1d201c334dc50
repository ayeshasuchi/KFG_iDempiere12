package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import org.adempiere.exceptions.DBException;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.util.DB;
import org.compiere.util.Env;

/*
 * by ayesha @18Apr2024@
 */

public class CalloutEnergyMonitoring extends CalloutEngine {

	public String InverterDCInputCapacity(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		BigDecimal PanelCapacity = (BigDecimal) mTab.getValue("PanelCapacity");
		BigDecimal PanelCount = (BigDecimal) mTab.getValue("BoxCount");
		BigDecimal ActualCapacity = Env.ZERO;

		if (PanelCapacity != null && PanelCount != null) {
			ActualCapacity = PanelCapacity.multiply(PanelCount);
		}
		mTab.setValue("ActualCapacity", ActualCapacity);

		return "";
	}

	public String SGPrevious(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		int T_Solar_Generation_ID = (Integer) mTab.getValue("T_Solar_Generation_ID");
		BigDecimal PreviousReading = Env.ZERO;

		String sql = " SELECT coalesce(CurrentReading,0)  FROM T_Solar_Generation_Entry "
				+ " WHERE T_Solar_Generation_Entry.T_Solar_Generation_Entry_ID=( select max(T_Solar_Generation_Entry_ID) FROM T_Solar_Generation_Entry "
				+ " WHERE T_Solar_Generation_Entry.T_Solar_Generation_ID= " + T_Solar_Generation_ID + ")";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				PreviousReading = rs.getBigDecimal(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		mTab.setValue("PreviousReading", PreviousReading);

		return "";
	}

	public String PreviousReading(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		int T_UtilityMeter_Profile_ID = (Integer) mTab.getValue("T_UtilityMeter_Profile_ID");
		BigDecimal PreviousReading = Env.ZERO;

		String sql = "  SELECT coalesce(CurrentReading,0)  FROM T_Utility_Meter_Entry WHERE T_Utility_Meter_Entry.T_Utility_Meter_Entry_ID=( select max(T_Utility_Meter_Entry_ID) FROM T_Utility_Meter_Entry "
				+ " WHERE T_Utility_Meter_Entry.T_UtilityMeter_Profile_ID=" + T_UtilityMeter_Profile_ID + ")";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				PreviousReading = rs.getBigDecimal(1);

			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		mTab.setValue("PreviousReading", PreviousReading);

		BigDecimal SEPreviousReading = Env.ZERO;
		sql = "  SELECT coalesce(SECurrentReading,0)  FROM T_Utility_Meter_Entry WHERE T_Utility_Meter_Entry.T_Utility_Meter_Entry_ID=( select max(T_Utility_Meter_Entry_ID) FROM T_Utility_Meter_Entry "
				+ "WHERE T_Utility_Meter_Entry.T_UtilityMeter_Profile_ID=" + T_UtilityMeter_Profile_ID + ")";

		pstmt = null;
		rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				SEPreviousReading = rs.getBigDecimal(1);

			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		mTab.setValue("SEPreviousReading", SEPreviousReading);

		return "";
	}

	public String NetSolarGeneration(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		BigDecimal CurrentReading = (BigDecimal) mTab.getValue("CurrentReading");
		BigDecimal PreviousReading = (BigDecimal) mTab.getValue("PreviousReading");
		BigDecimal NetSolarGeneration = Env.ZERO;

		if (CurrentReading != null && PreviousReading != null) {
			NetSolarGeneration = CurrentReading.subtract(PreviousReading);
		}
		mTab.setValue("TotalAmt", NetSolarGeneration);

		return "";
	}

	public String NetSolarEnergyExport(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		BigDecimal CurrentReading = (BigDecimal) mTab.getValue("SECurrentReading");
		BigDecimal PreviousReading = (BigDecimal) mTab.getValue("SEPreviousReading");
		BigDecimal NetSolarGeneration = Env.ZERO;

		if (CurrentReading != null && PreviousReading != null) {
			NetSolarGeneration = CurrentReading.subtract(PreviousReading);
		}
		mTab.setValue("TotalAmt", NetSolarGeneration);

		return "";
	}

	public String NetElectricityConsumption(Properties ctx, int WindowNo, GridTab mTab, GridField mField,
			Object value) {
		if (isCalloutActive() || value == null)
			return "";

		BigDecimal CurrentReading = (BigDecimal) mTab.getValue("CurrentReading");
		BigDecimal PreviousReading = (BigDecimal) mTab.getValue("PreviousReading");
		BigDecimal NetSolarGeneration = Env.ZERO;

		if (CurrentReading != null && PreviousReading != null) {
			NetSolarGeneration = CurrentReading.subtract(PreviousReading);
		}
		mTab.setValue("NetUtilityConsumption", NetSolarGeneration);

		return "";
	}

	public String IRECSoldTotalAmount(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		BigDecimal Rate = (BigDecimal) mTab.getValue("Rate");
		BigDecimal sold_qty = (BigDecimal) mTab.getValue("sold_qty");
		BigDecimal totalAmount = Env.ZERO;

		if (Rate != null && sold_qty != null) {
			totalAmount = Rate.multiply(sold_qty);
		}
		mTab.setValue("TotalAmt", totalAmount);

		return "";
	}

	public String ProfitShare(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		BigDecimal percent = (BigDecimal) mTab.getValue("Percent");
		BigDecimal TotalAmt = (BigDecimal) mTab.getValue("TotalAmt");

		BigDecimal ProfitShareKFG = Env.ZERO;
		BigDecimal ProfitShareConsultant = Env.ZERO;

		if (percent != null && TotalAmt != null) {
			ProfitShareKFG = TotalAmt.multiply(percent.divide(Env.ONEHUNDRED, 10, BigDecimal.ROUND_HALF_EVEN));
		}
		if (percent != null && TotalAmt != null) {
			ProfitShareConsultant = TotalAmt.multiply(
					(Env.ONEHUNDRED.subtract(percent)).divide(Env.ONEHUNDRED, 10, BigDecimal.ROUND_HALF_EVEN));
		}
		mTab.setValue("ProfitShareKFG", ProfitShareKFG);
		mTab.setValue("ProfitShareConsultant", ProfitShareConsultant);

		return "";
	}

	public String DieselRate(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		int T_UtilityMeter_Profile_ID = (Integer) mTab.getValue("T_UtilityMeter_Profile_ID");
		BigDecimal PreviousDieselRate = Env.ZERO;

		String sql = "  SELECT coalesce(DieselRate,0)  FROM T_Utility_Meter_Entry WHERE T_Utility_Meter_Entry.T_Utility_Meter_Entry_ID=( select max(T_Utility_Meter_Entry_ID) FROM T_Utility_Meter_Entry "
				+ " WHERE T_Utility_Meter_Entry.T_UtilityMeter_Profile_ID=" + T_UtilityMeter_Profile_ID + ")";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				PreviousDieselRate = rs.getBigDecimal(1);

			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		mTab.setValue("DieselRate", PreviousDieselRate);

		return "";
	}

	public String UtilityMeter(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		int AD_Org_ID = (Integer) mTab.getValue("AD_Org_ID");
		int T_UtilityMeter_Profile_ID = 0;

		String sql = "  select T_UtilityMeter_Profile_ID from T_UtilityMeter_Profile" + " where AD_Org_ID = "
				+ AD_Org_ID + " order by T_UtilityMeter_Profile_ID fetch first row only ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				T_UtilityMeter_Profile_ID = rs.getInt(1);

			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		mTab.setValue("T_UtilityMeter_Profile_ID", T_UtilityMeter_Profile_ID);

		if (T_UtilityMeter_Profile_ID <= 0) {
			mTab.setValue("DieselRate", Env.ZERO);
			mTab.setValue("TotalAmt", Env.ZERO);
			mTab.setValue("NetUtilityConsumption", Env.ZERO);
			mTab.setValue("SEPreviousReading", Env.ZERO);
			mTab.setValue("PreviousReading", Env.ZERO);
			
		} else {
			BigDecimal PreviousReading = Env.ZERO;

			sql = "  SELECT coalesce(CurrentReading,0)  FROM T_Utility_Meter_Entry WHERE T_Utility_Meter_Entry.T_Utility_Meter_Entry_ID=( select max(T_Utility_Meter_Entry_ID) FROM T_Utility_Meter_Entry "
					+ " WHERE T_Utility_Meter_Entry.T_UtilityMeter_Profile_ID=" + T_UtilityMeter_Profile_ID + ")";

			pstmt = null;
			rs = null;
			try {
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					PreviousReading = rs.getBigDecimal(1);

				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			mTab.setValue("PreviousReading", PreviousReading);

			BigDecimal SEPreviousReading = Env.ZERO;
			sql = "  SELECT coalesce(SECurrentReading,0)  FROM T_Utility_Meter_Entry WHERE T_Utility_Meter_Entry.T_Utility_Meter_Entry_ID=( select max(T_Utility_Meter_Entry_ID) FROM T_Utility_Meter_Entry "
					+ "WHERE T_Utility_Meter_Entry.T_UtilityMeter_Profile_ID=" + T_UtilityMeter_Profile_ID + ")";

			pstmt = null;
			rs = null;
			try {
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					SEPreviousReading = rs.getBigDecimal(1);

				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			mTab.setValue("SEPreviousReading", SEPreviousReading);

			//
			BigDecimal CurrentReading = (BigDecimal) mTab.getValue("CurrentReading");
			BigDecimal NetSolarGeneration = Env.ZERO;

			if (CurrentReading != null && PreviousReading != null) {
				NetSolarGeneration = CurrentReading.subtract(PreviousReading);
			}
			mTab.setValue("NetUtilityConsumption", NetSolarGeneration);
			//
			BigDecimal SECurrentReading = (BigDecimal) mTab.getValue("SECurrentReading");
			BigDecimal SENetSolarGeneration = Env.ZERO;

			if (SECurrentReading != null && SEPreviousReading != null) {
				SENetSolarGeneration = SECurrentReading.subtract(SEPreviousReading);
			}
			mTab.setValue("TotalAmt", SENetSolarGeneration);

			BigDecimal PreviousDieselRate = Env.ZERO;

			sql = "  SELECT coalesce(DieselRate,0)  FROM T_Utility_Meter_Entry WHERE T_Utility_Meter_Entry.T_Utility_Meter_Entry_ID=( select max(T_Utility_Meter_Entry_ID) FROM T_Utility_Meter_Entry "
					+ " WHERE T_Utility_Meter_Entry.T_UtilityMeter_Profile_ID=" + T_UtilityMeter_Profile_ID + ")";

			pstmt = null;
			rs = null;
			try {
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					PreviousDieselRate = rs.getBigDecimal(1);

				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			mTab.setValue("DieselRate", PreviousDieselRate);

		}

		return "";
	}
	
	public String SolarMeter(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		if (isCalloutActive() || value == null)
			return "";

		int AD_Org_ID = (Integer) mTab.getValue("AD_Org_ID");
		
		mTab.setValue("PreviousReading", Env.ZERO);
		mTab.setValue("TotalAmt",  Env.ZERO);
		return "";
	}
}
