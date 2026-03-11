package org.sysnova.callout;

import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.Env;

public class CalloutFlockPerformance implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutFlockPerformance.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_FlockPerformance")) {

			if (columnName.equalsIgnoreCase("liftDate")) {
				if (value != null) {
					return liftDate(ctx, WindowNo, mTab, mField, value);
				}
			}

			if (columnName.equalsIgnoreCase("DateRequired")) {
				if (value != null) {
					return hatchDate(ctx, WindowNo, mTab, mField, value);
				}
			}
		}

		return null;
	}

	public String liftDate(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp liftDate = (Timestamp) value;
		Timestamp hatchDate = (Timestamp) mTab.getValue("DateRequired");
		int diffInDays = 0;

		long DAY_IN_MILLIS = 1000 * 60 * 60 * 24;

		if (liftDate != null && hatchDate != null) {

			diffInDays = (int) ((liftDate.getTime() - hatchDate.getTime()) / DAY_IN_MILLIS);
			System.out.println(diffInDays);

		}
		mTab.setValue("age", diffInDays);
		return "";
	}

	public String hatchDate(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp hatchDate = (Timestamp) value;
		Timestamp liftDate = (Timestamp) mTab.getValue("liftDate");
		int diffInDays = 0;

		long DAY_IN_MILLIS = 1000 * 60 * 60 * 24;

		if (liftDate != null && hatchDate != null) {

			diffInDays = (int) ((liftDate.getTime() - hatchDate.getTime()) / DAY_IN_MILLIS);
			System.out.println(diffInDays);

		}
		mTab.setValue("age", diffInDays);
		return "";
	}

}