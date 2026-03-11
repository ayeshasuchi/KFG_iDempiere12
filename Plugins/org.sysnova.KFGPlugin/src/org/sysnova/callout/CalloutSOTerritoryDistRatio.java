package org.sysnova.callout;

import java.math.BigDecimal;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class CalloutSOTerritoryDistRatio implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		return null;
	}

	public String setSORatio(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal ratio = Env.ZERO;
		if (mTab.getValue("Ratio") == null) {
			ratio = Env.ZERO;
		} else
			ratio = (BigDecimal) mTab.getValue("Ratio");

		String sql1 = "select coalesce(sum(coalesce(ratio,0)),0) from T_DOC_TerritoryRation where T_DOC_TerritoryRation_id="
				+ mTab.getRecord_ID() + "";
		BigDecimal currentOldRatio = DB.getSQLValueBD(null, sql1);

		String sql = "select coalesce(sum(coalesce(ratio,0)),0) from T_DOC_TerritoryRation where T_DOC_SORation_id="
				+ mTab.getParentTab().getRecord_ID() + "";
		BigDecimal totalOldratio = DB.getSQLValueBD(null, sql);

		String sqltotal = "select coalesce(sum(coalesce(ratio,0)),0) from T_DOC_SORation";
		BigDecimal totalRatio1 = DB.getSQLValueBD(null, sqltotal);
		BigDecimal totalRatio = totalRatio1.subtract(currentOldRatio).add(ratio);
		BigDecimal totalRatioremain = (totalRatio1.subtract(currentOldRatio).subtract(Env.ONEHUNDRED)).abs();
		if (totalRatio.compareTo(Env.ONEHUNDRED) == 1) {
			mTab.setValue("Ratio", Env.ZERO);
			mTab.fireDataStatusEEvent("Warning:",
					"Total Ratio is More Than 100, Can set Maximun " + totalRatioremain + " ", false);
			return "";
		}

		BigDecimal SORatio = totalOldratio.subtract(currentOldRatio).add(ratio);

		String sqlupdate = "update T_DOC_SORation set ratio=" + SORatio + " where T_DOC_SORation_id="
				+ mTab.getParentTab().getRecord_ID() + "";
		DB.executeUpdate(sqlupdate);

		return "";
	}
}