package org.eevolution.model;

import java.util.Properties;

import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.eevolution.model.X_HR_Department;

public class CalloutDepartment extends CalloutEngine{

	/**
	 *	Loop detection of product category tree.
	 *
	 *  @param ctx context
	 *  @param WindowNo current Window No
	 *  @param mTab Grid Tab
	 *  @param mField Grid Field
	 *  @param value New Value
	 *  @return "" or error message
	 */
	public  String testForLoop (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue)
	{
		if (isCalloutActive() || value == null)
			return "";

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
	}	//	testForLoop
}
