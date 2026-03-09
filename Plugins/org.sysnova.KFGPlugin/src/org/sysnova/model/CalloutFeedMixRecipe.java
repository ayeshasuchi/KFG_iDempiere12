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
 * By Shanzida @13May2025@
 */

public class CalloutFeedMixRecipe extends CalloutEngine {
    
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

