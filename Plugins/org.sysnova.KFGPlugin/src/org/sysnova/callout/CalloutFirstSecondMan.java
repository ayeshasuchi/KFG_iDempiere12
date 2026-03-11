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
import org.sysnova.model.MHREmployee;

public class CalloutFirstSecondMan implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_HR_FSMan")) {
			if ((columnName.equalsIgnoreCase("HR_Employee_ID"))) {
				if (mField.getValue() != null) {
					if (value != null) {
						return employee(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}
		 

		return null;
	}

	public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField, Object value) {
	 
		Integer HR_Employee_ID = (Integer) value;
		if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";
		MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID, null);
		mTab.setValue("Value", EmpObj.getValue());
		mTab.setValue("HR_Department_ID", new Integer(EmpObj.getHR_Department_ID()));
		mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID()));
		EmpObj = null;
		return "";
	}
}