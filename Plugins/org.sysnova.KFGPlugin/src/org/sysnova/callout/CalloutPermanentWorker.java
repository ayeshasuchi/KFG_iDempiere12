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
public class CalloutPermanentWorker implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutPermanentWorker.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_ICManpower")) {

			if (columnName.equalsIgnoreCase("select_type")) {
				if (value != null) {
					return employee(ctx, WindowNo, mTab, mField, value);
				}
			}

		}

		return null;
	}

	PreparedStatement pstmt = null;
	ResultSet rs = null;

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {

		String select_type = (String) value;

		if (select_type.equals("Permanent Worker")) {

			Integer AD_Org_ID = (Integer) mTab.getValue("AD_Org_ID");
			Integer ptmen = 0, ptwomen = 0, pttotal = 0;

			if (AD_Org_ID == null)
				AD_Org_ID = 0;

			if (AD_Org_ID == null || AD_Org_ID.intValue() == 0)
				return "";

			String sql = "select count(case when he.sex ='M' then he.hr_employee_id end) ptmen\n"
					+ "      ,count(case when he.sex ='F' then he.hr_employee_id end) ptwomen \n"
					+ "      ,(count(case when he.sex ='M' then he.hr_employee_id end) + count(case when he.sex ='F' then he.hr_employee_id end)) pttotal\n"
					+ "from hr_employee he \n" + "where he.status ='PT' and he.ad_org_id = " + AD_Org_ID + "";

			try {
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					ptmen = rs.getInt(1);
					ptwomen = rs.getInt(2);
					pttotal = rs.getInt(3);
				}
			} catch (Exception e) {
				log.severe("main - " + e);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			mTab.setValue("men", ptmen);
			mTab.setValue("women", ptwomen);
			// mTab.setValue("permanenttotal", pttotal);
		} else {
			mTab.setValue("men", 0);
			mTab.setValue("women", 0);
		}

		return "";
	}

	public String DACompleteDays(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value)
			throws AdempiereSystemError {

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