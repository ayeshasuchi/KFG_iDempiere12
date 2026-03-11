package org.sysnova.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.Env;

//created by Anika
public class CalloutTaskEfficiency implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutTaskEfficiency.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("MP_OT_Task")) {
			if (columnName.equalsIgnoreCase("Actual_Duration") || columnName.equalsIgnoreCase("Duration")) {
				if (mField.getValue() != null && value != null) {
					return employee(ctx, WindowNo, mTab, mField, value);
				}
			}
		}

		return null;
	}

	PreparedStatement pstmt = null;
	ResultSet rs = null;
	BigDecimal employeeID = new BigDecimal(0.0);
	static Timestamp FromDate = null;
	static Timestamp toDate = null;
	static int recordID = 0;

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal stdduration = (BigDecimal) mTab.getValue("Duration");
		BigDecimal atdduration = (BigDecimal) mTab.getValue("Actual_Duration");
		BigDecimal taskeff;

		if (stdduration == null)
			stdduration = new BigDecimal(0.0);
		if (atdduration == null)
			atdduration = new BigDecimal(0.0);

		if (stdduration == null || stdduration.intValue() == 0)
			return "";
		if (atdduration == null || atdduration.intValue() == 0)
			return "";
		if ((stdduration.compareTo(new BigDecimal(0.0)) > 0.0) && (atdduration.compareTo(new BigDecimal(0.0)) > 0.0)) {
			taskeff = (stdduration.divide(atdduration, 2, RoundingMode.HALF_UP).multiply(new BigDecimal(100.0)));
		} else {
			taskeff = new BigDecimal(0.0);
		}

		mTab.setValue("task_efficiency", taskeff);

		return "";
	}
}