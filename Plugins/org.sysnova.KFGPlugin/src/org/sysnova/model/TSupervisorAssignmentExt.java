package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.MPayment;
import org.compiere.model.X_T_SupervisorAssignment;
import org.compiere.util.Env;

//=================Shanzida 2026-01-12=============

public class TSupervisorAssignmentExt extends X_T_SupervisorAssignment {

	private static final long serialVersionUID = 1L;

	public TSupervisorAssignmentExt(Properties ctx, int T_SupervisorAssignment_ID, String trxName) {
		super(ctx, T_SupervisorAssignment_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public TSupervisorAssignmentExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

    /** Column name T_BusinessType_ID */
    public static final String COLUMNNAME_T_BusinessType_ID = "T_BusinessType_ID";

	public void setT_BusinessType_ID(int T_BusinessType_ID) {
		if (T_BusinessType_ID < 1)
			set_Value(COLUMNNAME_T_BusinessType_ID, null);
		else
			set_Value(COLUMNNAME_T_BusinessType_ID, Integer.valueOf(T_BusinessType_ID));
	}

	/**
	 * Get Charge.
	 * 
	 * @return Additional document charges
	 */
	public int getT_BusinessType_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_BusinessType_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	
}