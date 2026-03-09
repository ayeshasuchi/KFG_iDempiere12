package org.eevolution.model;

import java.util.Properties; 
import org.compiere.model.CalloutEngine; 
import org.compiere.model.GridField; 
import org.compiere.model.GridTab; 
import org.compiere.util.AdempiereSystemError; 

public class CalloutFirstSecondMan extends CalloutEngine {
public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
                       throws AdempiereSystemError {
	if (isCalloutActive())
		return "";
	Integer HR_Employee_ID = (Integer)value;
	if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";
    MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID , null);
    mTab.setValue("Value", EmpObj.getValue());
    mTab.setValue("HR_Department_ID", new Integer(EmpObj.getHR_Department_ID())); 
    mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID())); 
    EmpObj  = null;
  return "";
 }
} 