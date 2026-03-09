package org.sysnova.model;

import java.sql.ResultSet;
import java.util.Properties;

import org.compiere.model.MInOutLine;
import org.compiere.model.MOrderLine;
import org.compiere.util.DB;

/*
 * *  
 *  
 *  			//##################### Start: T20 ##################
 		* In beforeSave():Added by Shyamal on 24-06-15
 		* Same PO Line should not allow to receive multiple time in same MR 	

			//##################### End: T20 #################### 
 
 */
public class MInOutLineExt extends MInOutLine {

	public MInOutLineExt(Properties ctx, int M_InOutLine_ID, String trxName) {
		super(ctx, M_InOutLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MInOutLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		/**
		 * Added by Shyamal on 24-06-15 Same PO Line should not allow to receive
		 * multiple time in same MR
		 */
		if (getC_OrderLine_ID() != 0 && newRecord) {
			if (!getParent().isSOTrx()) {
				/*
				 * by ayesha for feedShipmentform @24mar22 (shipment/MR have multiple line with
				 * different attribute with same C_OrderLine_ID)
				 */

				if (get_TrxName() != null && get_TrxName().contains("ShipRif")) {
				} else {
					// end ayesha
					String sql = "SELECT C_OrderLine_ID FROM M_InOutLine WHERE M_InOut_ID=? and C_OrderLine_ID="
							+ getC_OrderLine_ID() + "";
					int ii = DB.getSQLValueEx(get_TrxName(), sql, getM_InOut_ID());
					if (ii > 0) {
						log.saveError("Line not found", "");
						return false;
					}
				}
			}
		}

		// end Added by Shyamal on 24-06-15

		/*
		 * by ayesha@10oct2023@ to check with PO Org
		 */
		if (getC_OrderLine_ID() > 0 && getRef_InOutLine_ID() <= 0) {
			MOrderLine oLine = new MOrderLine(getCtx(), getC_OrderLine_ID(), get_TrxName());
			if (oLine.getAD_Org_ID() != getAD_Org_ID()) {
				log.saveError("OrgConflict with PO", "");
				return false;
			}
		}
		// end

		return super.beforeSave(newRecord);

	}

}
