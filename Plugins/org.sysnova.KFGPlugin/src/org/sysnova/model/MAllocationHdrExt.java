package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MAllocationHdr;
import org.compiere.model.MDocType;

public class MAllocationHdrExt extends MAllocationHdr{

	public MAllocationHdrExt(Properties ctx, int C_AllocationHdr_ID, String trxName) {
		super(ctx, C_AllocationHdr_ID, trxName);
 	}
	
	public MAllocationHdrExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
 	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		super.beforeSave(newRecord);
		
		// ===========Added by Shusmita on 2020-07-03 to set C_DocType_ID
		if (getC_DocType_ID() <= 0) {
			setC_DocType_ID(MDocType.getDocType("CMA"));
		}
		// =========End

		return true;
	} // beforeSave
	

}
