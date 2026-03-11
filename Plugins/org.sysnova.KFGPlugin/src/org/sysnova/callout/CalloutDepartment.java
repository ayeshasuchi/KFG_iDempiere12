package org.sysnova.callout;

import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.CLogger;
import org.compiere.util.Env;
import org.eevolution.model.X_HR_Department;
import org.sysnova.model.MHRDepartment;

public class CalloutDepartment implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutDepartment.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("HR_Department")) {
			if ((columnName.equalsIgnoreCase("HR_Department_Parent_ID"))) {
				if (mField.getValue() != null) {
					if (value != null) {
						return testForLoop(ctx, WindowNo, mTab, mField, value);
					}
				}
			}
		}
		return null;
	}

	/**
	 * Loop detection of product category tree.
	 *
	 * @param ctx      context
	 * @param WindowNo current Window No
	 * @param mTab     Grid Tab
	 * @param mField   Grid Field
	 * @param value    New Value
	 * @return "" or error message
	 */
	public String testForLoop(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value ) {

		Integer DepartmentId = (Integer) mTab.getValue(MHRDepartment.COLUMNNAME_HR_Department_ID);
		if (DepartmentId == null)
			DepartmentId = Integer.valueOf(0);

		if (DepartmentId.intValue() > 0) {
			MHRDepartment dept = new MHRDepartment(ctx, DepartmentId.intValue(), null);
			dept.setHR_Department_Parent_ID(((Integer) value).intValue());
			if (dept.hasLoopInTree())
				return "DepartmentLoopDetected";
		}

		return "";
	} // testForLoop
}
