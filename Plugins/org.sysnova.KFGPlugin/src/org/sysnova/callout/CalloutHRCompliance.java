package org.eevolution.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties; 
import org.compiere.model.CalloutEngine; 
import org.compiere.model.GridField; 
import org.compiere.model.GridTab; 
import org.compiere.util.AdempiereSystemError; 


//created by Anika
public class CalloutHRCompliance extends CalloutEngine {
	
	PreparedStatement pstmt = null;
	ResultSet rs = null;
	static int employeeID=0;
	static Timestamp FromDate=null;
	static Timestamp toDate=null;
	static int recordID=0;

public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
                       throws AdempiereSystemError {
 
	if (isCalloutActive())
	
		return "";
	//getRecordID(ctx, windowNo, mTab, mField, value);

	Integer HR_Employee_ID = (Integer)value;
	if(HR_Employee_ID==null) HR_Employee_ID=0;
		employeeID=HR_Employee_ID;
				
		if (HR_Employee_ID == null || HR_Employee_ID.intValue() == 0)
			return "";
	    MHREmployee EmpObj = new MHREmployee(ctx, HR_Employee_ID , null);
	//    mTab.setValue("Value", EmpObj.getValue()); 
	//    mTab.setValue("HR_Department_ID", new Integer(EmpObj.getHR_Department_ID())); 
	    mTab.setValue("HR_Job_ID", new Integer(EmpObj.getHR_Job_ID())); 
	//    mTab.setValue("StartDate", EmpObj.getStartDate());
	//    mTab.setValue("AD_Org_ID", EmpObj.getAD_Org_ID());
	//    if(suID!=0)
	//    mTab.setValue("HR_EmployeeApraiser_ID", suID);
	//    if(ssuID!=0)
	//    mTab.setValue("HR_EmployeeReviewer_ID", ssuID); 
	     
	    EmpObj  = null;
	  return "";
 }

}