package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.adempiere.exceptions.DBException;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

/*
 * By Shanzida @13May2025@
 */

public class CalloutFeedMixRecipe implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_FM_ProductBOMLine")) {

		    if (columnName.equalsIgnoreCase("Percent")) {
		        if (value != null) {
		            return fromPercentage(ctx, WindowNo, mTab, mField, value);
		        }
		    }

		    if (columnName.equalsIgnoreCase("QtyBOM")) {
		        if (value != null) {
		            return fromQty(ctx, WindowNo, mTab, mField, value);
		        }
		    }
		}

		return null;
	}
    
    public String fromPercentage(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
        if (value == null)
            return "";
        BigDecimal percentage = (BigDecimal) value;
        //BigDecimal baseQty = (BigDecimal) mTab.getValue("QtyBOM");
        BigDecimal baseQty = Env.ONE;
        if (baseQty == null || baseQty.compareTo(Env.ZERO) == 0)
            baseQty = Env.ONE; // Default to 1.0 if null or zero

        BigDecimal qty = baseQty.multiply(percentage).divide(Env.ONEHUNDRED, 8, BigDecimal.ROUND_HALF_UP);
        mTab.setValue("QtyBOM", qty);

        return "";
    }

    public String fromQty(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
        if (value == null)
            return "";

        BigDecimal qty = (BigDecimal) value;
        BigDecimal baseQty = Env.ONE;
        if (baseQty == null || baseQty.compareTo(Env.ZERO) == 0)
            baseQty = Env.ONE; // Default to 1.0 if null or zero

        BigDecimal percentage = qty.multiply(Env.ONEHUNDRED).divide(baseQty, 8, BigDecimal.ROUND_HALF_UP);
        mTab.setValue("Percent", percentage);

        return "";
    }
}

