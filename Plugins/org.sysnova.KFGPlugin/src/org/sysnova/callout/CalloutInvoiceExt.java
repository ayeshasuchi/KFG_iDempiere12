package org.sysnova.callout;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.model.X_C_BPartner;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class CalloutInvoiceExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutInvoiceExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		
		return null;
	}

	// Added by sysnova

	public String icQtyChange(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		int C_InvoiceLine_ID = 0;
		int C_BPartner_ID = Env.getContextAsInt(ctx, WindowNo, WindowNo, "C_BPartner_ID");
		if (mTab.getValue("C_InvoiceLine_ID") != null)
			C_InvoiceLine_ID = (Integer) mTab.getValue("C_InvoiceLine_ID");
		BigDecimal QtyInvoiced = Env.ZERO;
		if (C_BPartner_ID > 0) {
			X_C_BPartner bp = new X_C_BPartner(ctx, C_BPartner_ID, null);
			if (bp.getName().contains("IC")) {
				if (C_InvoiceLine_ID > 0) {
					String sql = "SELECT QtyInvoiced,QtyEntered FROM C_InvoiceLine WHERE C_InvoiceLine_ID=?";
					PreparedStatement pstmt = null;
					try {
						pstmt = DB.prepareStatement(sql, null);
						pstmt.setInt(1, C_InvoiceLine_ID);
						ResultSet rs = pstmt.executeQuery();
						while (rs.next())
							QtyInvoiced = rs.getBigDecimal("QtyInvoiced");
						rs.close();
						pstmt.close();
						pstmt = null;
					} catch (Exception e) {
					}
				}
				if (QtyInvoiced.compareTo(Env.ZERO) > 0) {
					mTab.fireDataStatusEEvent("Qty can't be changed!", QtyInvoiced.toString(), false);
					mTab.setValue("QtyInvoiced", QtyInvoiced);
					mTab.setValue("QtyEntered", QtyInvoiced);
					bp = null;
				}
			}
		}

		return "";
	}

	public String icPriceChange(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {
		int C_InvoiceLine_ID = 0;
		int C_BPartner_ID = Env.getContextAsInt(ctx, WindowNo, WindowNo, "C_BPartner_ID");
		if (mTab.getValue("C_InvoiceLine_ID") != null)
			C_InvoiceLine_ID = (Integer) mTab.getValue("C_InvoiceLine_ID");
		BigDecimal PriceActual = Env.ZERO;
		if (C_BPartner_ID > 0) {
			X_C_BPartner bp = new X_C_BPartner(ctx, C_BPartner_ID, null);
			if (bp.getName().contains("IC")) {
				if (C_InvoiceLine_ID > 0) {
					String sql = "SELECT PriceActual,PriceEntered FROM C_InvoiceLine WHERE C_InvoiceLine_ID=?";
					PreparedStatement pstmt = null;
					try {
						pstmt = DB.prepareStatement(sql, null);
						pstmt.setInt(1, C_InvoiceLine_ID);
						ResultSet rs = pstmt.executeQuery();
						while (rs.next())
							PriceActual = rs.getBigDecimal("PriceActual");
						rs.close();
						pstmt.close();
						pstmt = null;
					} catch (Exception e) {
					}
				}
				if (PriceActual.compareTo(Env.ZERO) > 0) {
					mTab.fireDataStatusEEvent("Price can't be changed!", PriceActual.toString(), false);
					mTab.setValue("PriceEntered", PriceActual);
					mTab.setValue("PriceActual", PriceActual);
					bp = null;
				}
			}
		}

		return "";
	}
	// end sysnova
}
