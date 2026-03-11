package org.sysnova.factories;

import org.compiere.grid.ICreateFrom;
import org.compiere.grid.ICreateFromFactory;
import org.compiere.model.GridTab;
import org.compiere.model.I_C_Order;
import org.compiere.model.I_C_RfQ;
import org.compiere.model.I_M_Inventory;
import org.compiere.model.I_T_Inv;
import org.sysnova.webui.apps.form.WCreateFromInv;
import org.sysnova.webui.apps.form.WCreateFromRequisitionRFQ;
import org.compiere.model.I_C_Invoice;

/**
 * 
 * @author Fabian Aguilar faaguilar@gmail.com
 *
 */
public class SysnovaCreateFromFactory implements ICreateFromFactory {
	@Override
	public ICreateFrom create(GridTab mTab) 
	{
		String tableName = mTab.getTableName();
		
		if (tableName.equals(I_C_RfQ.Table_Name))
			return new WCreateFromRequisitionRFQ(mTab);
		//added by Rifat
		//Mail: Fwd: Automation in Landed Cost Module (From PO to shipment)
		//Date: 16 Mar 2023
		else if (tableName.equals(I_T_Inv.Table_Name))
			return new WCreateFromInv(mTab);
		//end rifat
		return null;
	}
}
