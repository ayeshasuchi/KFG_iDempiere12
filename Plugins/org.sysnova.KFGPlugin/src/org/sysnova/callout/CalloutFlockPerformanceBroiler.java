package org.eevolution.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Properties;

import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.Env;

public class CalloutFlockPerformanceBroiler extends CalloutEngine{
	public String agelist(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
    throws AdempiereSystemError { 
		if (isCalloutActive()) 
			  return "";
		
		String agelist = (String) value; 
		String breed=(String)mTab.getValue("Breed");
		if(breed.contentEquals("Cobb 500")&&(agelist != null && !agelist.trim().isEmpty())) 
		{
			if(agelist.contentEquals("7")) {
				mTab.setValue("stdBW", 185);
				mTab.setValue("stdFCR", 0.90);
			}
			else if(agelist.contentEquals("14")) {
				mTab.setValue("stdBW", 465);
				mTab.setValue("stdFCR", 1.16);
			}
			else if(agelist.contentEquals("21")) {
				mTab.setValue("stdBW", 943);
				mTab.setValue("stdFCR", 1.26);
			}
			else if(agelist.contentEquals("28")) {
				mTab.setValue("stdBW", 1524);
				mTab.setValue("stdFCR", 1.40);
			}
		}
			else if(breed.contentEquals("IR")&&(agelist != null && !agelist.trim().isEmpty())) 
		{
				if(agelist.contentEquals("7")) {
					mTab.setValue("stdBW", 187);
					mTab.setValue("stdFCR", 0.88);
				}
				else if(agelist.contentEquals("14")) {
					mTab.setValue("stdBW", 477);
					mTab.setValue("stdFCR", 1.11);
				}
				else if(agelist.contentEquals("21")) {
					mTab.setValue("stdBW", 926);
					mTab.setValue("stdFCR", 1.27);
				}
				else if(agelist.contentEquals("28")) {
					mTab.setValue("stdBW", 1498);
					mTab.setValue("stdFCR", 1.41);
				}
			
		}
		
		return ""; 
	}
	
	public String breed(Properties ctx, int windowNo, GridTab mTab, GridField mField,Object value) 
		    throws AdempiereSystemError { 
				if (isCalloutActive()) 
					  return "";
				
				String breed = (String) value; 
				String agelist=(String)mTab.getValue("AgeList");
				if(breed.contentEquals("Cobb 500")&&(agelist != null && !agelist.trim().isEmpty())) 
				{
					if(agelist.contentEquals("7")) {
						mTab.setValue("stdBW", 185);
						mTab.setValue("stdFCR", 0.90);
					}
					else if(agelist.contentEquals("14")) {
						mTab.setValue("stdBW", 465);
						mTab.setValue("stdFCR", 1.16);
					}
					else if(agelist.contentEquals("21")) {
						mTab.setValue("stdBW", 943);
						mTab.setValue("stdFCR", 1.26);
					}
					else if(agelist.contentEquals("28")) {
						mTab.setValue("stdBW", 1524);
						mTab.setValue("stdFCR", 1.40);
					}
				}
					else if(breed.contentEquals("IR")&&(agelist != null && !agelist.trim().isEmpty())) 
				{
						if(agelist.contentEquals("7")) {
							mTab.setValue("stdBW", 187);
							mTab.setValue("stdFCR", 0.88);
						}
						else if(agelist.contentEquals("14")) {
							mTab.setValue("stdBW", 477);
							mTab.setValue("stdFCR", 1.11);
						}
						else if(agelist.contentEquals("21")) {
							mTab.setValue("stdBW", 926);
							mTab.setValue("stdFCR", 1.27);
						}
						else if(agelist.contentEquals("28")) {
							mTab.setValue("stdBW", 1498);
							mTab.setValue("stdFCR", 1.41);
						}
					
				}
				
				return ""; 
			}

}