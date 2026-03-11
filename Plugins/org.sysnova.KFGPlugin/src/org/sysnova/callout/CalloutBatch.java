package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MBPartner;
import org.compiere.model.MTab;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class CalloutBatch implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutBatch.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_BusinessPartnerInfo")) {
			if (columnName.equalsIgnoreCase("Length") || columnName.equalsIgnoreCase("Width")) {
				if (mField.getValue() != null) {
					if (value != null) {
						return shed(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}
		//
		if (tableName.equalsIgnoreCase("T_BusinessPartnerShedInfo")) {
			if (columnName.equalsIgnoreCase("Length") || columnName.equalsIgnoreCase("Width")) {
				if (mField.getValue() != null) {
					if (value != null) {
						return shed(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}
		//
		if (tableName.equalsIgnoreCase("T_CBF_Shed")) {
			if (columnName.equalsIgnoreCase("Length") || columnName.equalsIgnoreCase("Width")) {
				if (mField.getValue() != null) {
					if (value != null) {
						return shed(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}

		return null;
	}

	public String bPartner(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		Integer C_BPartner_ID = (Integer) value;
		if (C_BPartner_ID == null || C_BPartner_ID.intValue() == 0)
			return "";
		MBPartner bp = new MBPartner(ctx, C_BPartner_ID, null);
		mTab.setValue("BPCode", bp.getValue());

		return "";
	}

	public String shed(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		BigDecimal Width = (BigDecimal) mTab.getValue("Width");
		BigDecimal Length = (BigDecimal) mTab.getValue("Length");

		if (Width != null && Length != null) {
			BigDecimal farmsize = Width.multiply(Length);
			mTab.setValue("farmsize", farmsize);
		}
		return "";
	}
}
