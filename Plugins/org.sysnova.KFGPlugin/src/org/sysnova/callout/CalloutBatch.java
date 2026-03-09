package org.compiere.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.util.DB;
import org.compiere.util.Env;

public class CalloutBatch extends CalloutEngine {

	public String bPartner (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
	{
		Integer C_BPartner_ID = (Integer)value;
		if (C_BPartner_ID == null || C_BPartner_ID.intValue() == 0)
			return "";
		MBPartner bp =  new MBPartner(ctx,C_BPartner_ID,null);
		mTab.setValue("BPCode", bp.getValue());
		
	
	return "";
	}
	
	public String shed (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
	{
		BigDecimal Width = (BigDecimal)mTab.getValue("Width");
		BigDecimal Length = (BigDecimal)mTab.getValue("Length");

		if(Width != null && Length != null) {
			BigDecimal farmsize =  Width.multiply(Length);
			mTab.setValue("farmsize", farmsize);
		}		
		return "";
	}
}
