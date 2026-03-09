package org.compiere.model;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;



//created by Anika
//latest file
public class CalloutExpiredDate extends CalloutEngine {

	Timestamp expiredDate = null;
	
	public String employee(Properties ctx, int windowNo, GridTab mTab,
			GridField mField, Object value) throws AdempiereSystemError {
	
		if (isCalloutActive())
			return ""; 	
		
		Calendar cnow = Calendar.getInstance();

	    Timestamp now = new Timestamp(cnow.getTimeInMillis());  //get current dates
	    now =  Util.removeTime( now);
		
		expiredDate =(Timestamp)mTab.getValue("expired_date");
		
		System.out.println(mTab.getValue("expired_date"));
		
		if(now.after(expiredDate)) {
			mTab.setValue("expired_date", null);
			return "Invalid Date";
		}
		
		return "";
	}
}
