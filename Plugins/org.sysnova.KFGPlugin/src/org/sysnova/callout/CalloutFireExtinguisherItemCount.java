package org.sysnova.callout;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

//created by Anika
//latest file
public class CalloutFireExtinguisherItemCount implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		 

		return null;
	}

	PreparedStatement pstmt = null;
	ResultSet rs = null;

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		 

		Integer t_ic_fireextinguisher_id = (Integer) mTab.getValue("T_ICFire_Extinguisher_ID");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int countselect_type = 0;

		String sql = "SELECT count(t_fire_extinguisher_items_id) FROM t_fire_extinguisher_items ti  \n"
				+ "WHERE ti.t_icfire_extinguisher_id = " + t_ic_fireextinguisher_id;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				countselect_type = rs.getInt(1);
			}
		} catch (Exception e) {
			log.severe("main - " + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		mTab.setValue("ext_qty", countselect_type);

		return "";
	}

	public String DACompleteDays(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		Timestamp issueDate = (Timestamp) mTab.getValue("IssueDate");
		Timestamp completeDate = (Timestamp) mTab.getValue("CheckingDate");

		if (completeDate == null) {
			mTab.setValue("DAProcedure", "");
			return "";
		}
		if ((completeDate != null) && (issueDate == null || issueDate.compareTo(completeDate) == 1)) {
			mTab.setValue("issueDate", null);
			/// mTab.setValue("IssueClosingDate",null);
			mTab.setValue("DAProcedure", "");
			mTab.fireDataStatusEEvent("Warning:", "Issue Date can not be blank or  greater than inquiry date", false);

			return "";
		}
		if (issueDate != null) {
			if (completeDate.compareTo(issueDate) >= 0) {
				long diff = completeDate.getTime() - issueDate.getTime();
				long diffDays = diff / (24 * 60 * 60 * 1000) + 1;
				int daysdiff = (int) diffDays;
				mTab.setValue("DAProcedure", daysdiff + " Days");
				return "";
			} else {
				mTab.setValue("DAProcedure", "");
				mTab.setValue("IssueClosingDate", null);
				mTab.fireDataStatusEEvent("Warning:", "Closing Date can not be blank or less than issue date", false);
				return "";
			}
		}
		return "";
	}
}