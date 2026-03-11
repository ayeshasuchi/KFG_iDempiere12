package org.sysnova.callout;

import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MBPartner;
import org.compiere.model.MTab;
import org.compiere.util.CLogger;
import org.compiere.util.Env;

public class CalloutPaymentExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutPaymentExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		return null;
	}

	/*
	 * Masud@Sysnova Restriction to IC Selection Dated: 15-Jun-2011
	 */
	public String bPartner(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		Integer C_BPartner_ID = (Integer) value;
		if (C_BPartner_ID == null || C_BPartner_ID.intValue() == 0)
			return "";
		MBPartner bp = new MBPartner(ctx, C_BPartner_ID, null);
		String AD_Role_Name = Env.getContext(ctx, "#AD_Role_Name");
		if (bp.getAD_OrgBP_ID_Int() > 0 && !AD_Role_Name.contains("Admin")) {
			mTab.fireDataStatusEEvent("Business Partner can't be Inter Company! Please change.", "", false);
			mTab.setValue("C_BPartner_ID", null);
		}

		return "";
	}
}
