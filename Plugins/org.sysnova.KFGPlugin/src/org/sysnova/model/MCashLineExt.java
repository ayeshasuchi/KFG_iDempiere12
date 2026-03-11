package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MCash;
import org.compiere.model.MCashLine;

public class MCashLineExt extends MCashLine {

	public MCashLineExt(Properties ctx, int C_CashLine_ID, String trxName) {
		super(ctx, C_CashLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MCashLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public MCashLineExt(MCash cash) {
		super(cash);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {

		// shyamal on 07072018:activity should select when select Charge
		if (CASHTYPE_Charge.equals(getCashType())) {
			if (getC_Activity_ID() == 0) {
				log.saveError("Warning:", "Please Select Activity");
				return false;
			}
		}

		// end shyamal

		return super.beforeSave(newRecord);
	}

	public static final String COLUMNNAME_C_Activity_ID = "C_Activity_ID";

	/**
	 * Set Activity.
	 * 
	 * @param C_Activity_ID Business Activity
	 */
	public void setC_Activity_ID(int C_Activity_ID) {
		if (C_Activity_ID < 1)
			set_Value(COLUMNNAME_C_Activity_ID, null);
		else
			set_Value(COLUMNNAME_C_Activity_ID, Integer.valueOf(C_Activity_ID));
	}

	/**
	 * Get Activity.
	 * 
	 * @return Business Activity
	 */
	public int getC_Activity_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_Activity_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	public static final String COLUMNNAME_Ref_CashLine_ID = "Ref_CashLine_ID";

	/**
	 * Set Activity.
	 * 
	 * @param C_Activity_ID Business Activity
	 */
	public void setRef_CashLine_ID(int Ref_CashLine_ID) {
		if (Ref_CashLine_ID < 1)
			set_Value(COLUMNNAME_Ref_CashLine_ID, null);
		else
			set_Value(COLUMNNAME_Ref_CashLine_ID, Integer.valueOf(Ref_CashLine_ID));
	}

	/**
	 * Get Activity.
	 * 
	 * @return Business Activity
	 */
	public int getRef_CashLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_Ref_CashLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
}
