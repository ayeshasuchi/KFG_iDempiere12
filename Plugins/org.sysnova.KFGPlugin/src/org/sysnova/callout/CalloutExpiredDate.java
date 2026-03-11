package org.sysnova.callout;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MTab;
import org.compiere.util.AdempiereSystemError;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Util;



//created by Anika
//latest file
public class CalloutExpiredDate implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutAnalysis.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("T_ICLicense")
			    || tableName.equalsIgnoreCase("T_ICFirst_Aid")
			    || tableName.equalsIgnoreCase("T_Fire_Extinguisher_Items")) {

			    if (columnName.equalsIgnoreCase("expired_date")) {
			        if (value != null) {
			            return employee(ctx, WindowNo, mTab, mField, value);
			        }
			    }
			}

		return null;
	}

	Timestamp expiredDate = null;
	
	public String employee(Properties ctx, int windowNo, GridTab mTab,
			GridField mField, Object value)   {
	
	 
		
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
