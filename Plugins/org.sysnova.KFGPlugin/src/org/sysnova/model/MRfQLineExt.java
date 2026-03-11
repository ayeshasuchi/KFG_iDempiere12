package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MRfQLine;

public class MRfQLineExt extends MRfQLine {

	public MRfQLineExt(Properties ctx, int C_RfQLine_ID, String trxName) {
		super(ctx, C_RfQLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MRfQLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public static final String COLUMNNAME_C_Order_ID = "C_Order_ID";

	public void setC_Order_ID(int C_Order_ID) {
		if (C_Order_ID < 1)
			set_Value(COLUMNNAME_C_Order_ID, null);
		else
			set_Value(COLUMNNAME_C_Order_ID, Integer.valueOf(C_Order_ID));
	}

	/**
	 * Get M_RequisitionLine.
	 * 
	 * @return M_RequisitionLine_ID
	 */
	public int getC_Order_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_Order_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public static final String COLUMNNAME_M_RequisitionLine_ID = "M_RequisitionLine_ID";

	public void setM_RequisitionLine_ID(int M_RequisitionLine_ID) {
		if (M_RequisitionLine_ID < 1)
			set_ValueNoCheck(COLUMNNAME_M_RequisitionLine_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_M_RequisitionLine_ID, Integer.valueOf(M_RequisitionLine_ID));
	}

	public int getM_RequisitionLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_RequisitionLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

}
