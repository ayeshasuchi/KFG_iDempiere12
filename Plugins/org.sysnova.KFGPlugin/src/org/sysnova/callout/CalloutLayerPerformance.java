package org.sysnova.callout;

import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.Env;

public class CalloutLayerPerformance implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutLayerPerformance.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		return null;
	}

	public String hatchName(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		int hatchName_ID = 0;
		if (value != null) {
			hatchName_ID = (Integer) value;
		}
		if (hatchName_ID != 0) {

			System.out.println(hatchName_ID);
			mTab.setValue("otherHatchery", "N");
		}
		return "";
	}

	public String otherHatchery(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		boolean isHatchery = (Boolean) value;
		if (isHatchery == true) {

			System.out.println(isHatchery);
			mTab.setValue("hatcheryName_ID", null);
		}

		return "";
	}

}