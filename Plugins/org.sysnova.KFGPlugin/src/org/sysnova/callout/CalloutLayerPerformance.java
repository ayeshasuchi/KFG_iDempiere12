package org.eevolution.model;

import java.util.Properties;

import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.util.AdempiereSystemError;

public class CalloutLayerPerformance extends CalloutEngine{
	public String hatchName(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
    throws AdempiereSystemError { 
		if (isCalloutActive()) 
			  return "";
		
		int hatchName_ID=0;
		if(value != null){
		 hatchName_ID = (Integer) value; 
		}
		if(hatchName_ID != 0){
			
			System.out.println(hatchName_ID);
			mTab.setValue("otherHatchery","N");
		}
		return ""; 
	}
	
	public String otherHatchery(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
    throws AdempiereSystemError { 
		if (isCalloutActive()) 
			  return "";
		
		boolean isHatchery=(Boolean)value;
		if(isHatchery == true){
			
			System.out.println(isHatchery);
			mTab.setValue("hatcheryName_ID",null);
		}
	
		return ""; 
	}
	

	
}