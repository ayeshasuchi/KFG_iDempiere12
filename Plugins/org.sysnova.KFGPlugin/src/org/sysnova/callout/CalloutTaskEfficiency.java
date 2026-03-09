package org.compiere.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties; 
import org.compiere.util.AdempiereSystemError; 

//created by Anika
public class CalloutTaskEfficiency extends CalloutEngine {
	
	PreparedStatement pstmt = null;
	ResultSet rs = null;
	BigDecimal employeeID=new BigDecimal(0.0);
	static Timestamp FromDate=null;
	static Timestamp toDate=null;
	static int recordID=0;

public String employee(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
                       throws AdempiereSystemError {
 
	if (isCalloutActive())
		return "";

	BigDecimal stdduration = (BigDecimal)mTab.getValue("Duration");
	BigDecimal atdduration = (BigDecimal)mTab.getValue("Actual_Duration");
	BigDecimal taskeff;
	
	if(stdduration==null) stdduration=new BigDecimal(0.0);
	if(atdduration==null) atdduration=new BigDecimal(0.0);	
				
	if (stdduration == null || stdduration.intValue() == 0)
		return "";
	if (atdduration == null || atdduration.intValue() == 0)
		return "";
	if((stdduration.compareTo(new BigDecimal(0.0)) > 0.0) && (atdduration.compareTo(new BigDecimal(0.0)) > 0.0)) {
		taskeff = (stdduration.divide(atdduration,2, RoundingMode.HALF_UP).multiply(new BigDecimal(100.0)));
	}else {
		taskeff = new BigDecimal(0.0);
	}
	
	mTab.setValue("task_efficiency", taskeff); 

	return "";
	}
}