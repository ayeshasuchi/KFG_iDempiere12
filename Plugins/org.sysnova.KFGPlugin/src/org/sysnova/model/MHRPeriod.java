package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.eevolution.model.X_HR_Period;

public class MHRPeriod extends X_HR_Period {

	public MHRPeriod(Properties ctx, int HR_Period_ID, String trxName) {
		super(ctx, HR_Period_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MHRPeriod(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//
	public static final String COLUMNNAME_IsProvision = "IsProvision";

	public void setIsProvision(boolean IsProvision) {
		set_ValueNoCheck(COLUMNNAME_IsProvision, Boolean.valueOf(IsProvision));
	}

	/**
	 * Get IsProvision.
	 */
	public boolean IsProvision() {
		Object oo = get_Value(COLUMNNAME_IsProvision);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
}
