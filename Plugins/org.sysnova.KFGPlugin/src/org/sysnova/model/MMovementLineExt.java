package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;

public class MMovementLineExt extends MMovementLine{

	public MMovementLineExt(MMovement parent) {
		super(parent);
		// TODO Auto-generated constructor stub
	}
	public MMovementLineExt(Properties ctx, int M_MovementLine_ID, String trxName) {
		super(ctx, M_MovementLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	
	public MMovementLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public static final String COLUMNNAME_T_RequisitionLine_ID = "T_RequisitionLine_ID";
	public void setT_RequisitionLine_ID(int T_RequisitionLine_ID) {
		if (T_RequisitionLine_ID < 1) 
			set_Value (COLUMNNAME_T_RequisitionLine_ID, null);
		else 
			set_Value (COLUMNNAME_T_RequisitionLine_ID, Integer.valueOf(T_RequisitionLine_ID));
		
		
	}

 	public int getT_RequisitionLine_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_T_RequisitionLine_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

}
