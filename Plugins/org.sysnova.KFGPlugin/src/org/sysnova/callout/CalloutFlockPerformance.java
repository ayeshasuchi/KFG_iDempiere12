package org.eevolution.model;

import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.util.AdempiereSystemError;

public class CalloutFlockPerformance extends CalloutEngine{
	public String liftDate(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
    throws AdempiereSystemError { 
		if (isCalloutActive()) 
			  return "";
		
		Timestamp liftDate = (Timestamp) value; 
		Timestamp hatchDate = (Timestamp) mTab.getValue("DateRequired");
		int diffInDays=0;
		
		long DAY_IN_MILLIS = 1000 * 60 * 60 * 24;

		if(liftDate != null && hatchDate != null){
			
			diffInDays = (int) ((liftDate.getTime() - hatchDate.getTime())/ DAY_IN_MILLIS );
			System.out.println(diffInDays);
			
		}
		mTab.setValue("age",diffInDays);
		return ""; 
	}
	
	public String hatchDate(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
    throws AdempiereSystemError { 
		if (isCalloutActive()) 
			  return "";
		
		Timestamp hatchDate = (Timestamp) value; 
		Timestamp liftDate = (Timestamp) mTab.getValue("liftDate");
		int diffInDays=0;
		
		long DAY_IN_MILLIS = 1000 * 60 * 60 * 24;

		if(liftDate != null && hatchDate != null){
			
			diffInDays = (int) ((liftDate.getTime() - hatchDate.getTime())/ DAY_IN_MILLIS );
			System.out.println(diffInDays);
			
		}
		mTab.setValue("age",diffInDays);
		return ""; 
	}	

}