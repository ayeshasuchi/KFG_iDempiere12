package org.sysnova.callout;

import java.math.BigDecimal;
import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MTab;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class CalloutInOutExt implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutInOutExt.class);

	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		int ad_tab_ID = mField.getAD_Tab_ID();
		MTab tab = new MTab(Env.getCtx(), ad_tab_ID, null);
		String tableName = tab.getAD_Table().getTableName();
		String columnName = mField.getColumnName();

		if (tableName.equalsIgnoreCase("M_InOutLine")) {

		    if (columnName.equalsIgnoreCase("MovementQty")
		        || columnName.equalsIgnoreCase("QtyEntered")) {

		        if (value != null) {
		            return MovementQty(ctx, WindowNo, mTab, mField, value);
		        }
		    }
		}

		return null;
	}

	// ##################### Start: T20 ##################

	/**
	 * InOut Line - Quantity. - called from MovementQty
	 * 
	 * @param ctx      context
	 * @param WindowNo window no
	 * @param mTab     tab model
	 * @param mField   field model
	 * @param value    new value
	 * @return error message
	 * @author Masud @ sysnova 2-Apr-2011
	 */

	public String MovementQty(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value) {

		BigDecimal qtyordered = Env.ZERO;
		BigDecimal qtydelivered = Env.ZERO;
		Boolean status = true;

		Integer OrderLine = (Integer) mTab.getValue("C_OrderLine_ID");
		BigDecimal Movemenqty = (BigDecimal) mTab.getValue("MovementQty");
		MInOut out = new MInOut(ctx, (Integer) mTab.getValue("M_InOut_ID"), null);
		if (OrderLine == null) {
			return "";
		}
		MOrderLine mline = new MOrderLine(ctx, OrderLine.intValue(), null);
		if (OrderLine != null && OrderLine > 0) {
			// qtyordered = mline.getQtyOrdered().multiply(new BigDecimal(1.1));
			qtyordered = mline.getQtyOrdered();
			qtydelivered = mline.getQtyDelivered().add(Movemenqty);

			/**
			 * This code is added to set remaining Qty not Full order qty if enteredQty is
			 * more than remaining qty shyamal@sysnova.com on 17-12-13
			 */
			// new code by shyamal
			MInOutLine outLine = new MInOutLine(ctx, mTab.getRecord_ID(), null);
			String totrecSQL = "select sum(qtyEntered) totRecQty from M_InOut i join M_InOutLine il on(i.M_InOut_id=il.M_InOut_id) where i.docstatus in('CO','DR') and C_Orderline_ID= "
					+ OrderLine + "";
			int totRecQty = DB.getSQLValue(null, totrecSQL);
			BigDecimal prevqty = (new BigDecimal(totRecQty)).subtract(outLine.getQtyEntered());
			BigDecimal totqty = prevqty.add(Movemenqty);
			BigDecimal RemainQty = qtyordered.subtract(prevqty);
			/// end shyamal///

			// if(status=true && qtydelivered.compareTo(qtyordered) > 0) //shyamal
			if (status = true && totqty.intValue() <= 0) // shyamal on 16-04-14
			{
				mTab.fireDataStatusEEvent("Receive qty Can not be Zero Or Negative ! Please contract with Admin.", "",
						false);
				mTab.setValue("MovementQty", RemainQty); // shyamal
				mTab.setValue("QtyEntered", RemainQty); // shyamal
				status = false;
			} else if (status = true && totqty.compareTo(qtyordered) > 0) // shyamal
			{
				/**
				 * Landed cost calculation for Average Invoice Costing Method Rifat Block Shymal
				 * dada code
				 * 
				 * @Mail: Landed cost calculation_Draft (Revised)
				 * @Date: 14 May 2019
				 * @author Rifat
				 * 
				 *         mTab.fireDataStatusEEvent ("Receive qty greater than Remaining
				 *         Ordered qty! Please contract with Admin.","", false);
				 *         //mTab.setValue("MovementQty", mline.getQtyOrdered()); //shyamal
				 *         //mTab.setValue("QtyEntered", mline.getQtyOrdered()); //shyamal
				 *         mTab.setValue("MovementQty", RemainQty); //shyamal
				 *         mTab.setValue("QtyEntered", RemainQty); //shyamal status = false;
				 */ // blocked Rifat End
				/**
				 * Landed cost calculation for Average Invoice Costing Method
				 * 
				 * @Mail: Landed cost calculation_Draft (Revised)
				 * @Date: 14 May 2019
				 * @author Rifat
				 * 
				 */
				MOrder order = new MOrder(ctx, mline.getC_Order_ID(), null);
				MDocType dt = MDocType.get(ctx, order.getC_DocType_ID());
				if (!dt.getName().equals("L/C Purchase Order")) {
					mTab.fireDataStatusEEvent(
							"Receive qty greater than Remaining Ordered qty! Please contract with Admin.", "", false);
					// mTab.setValue("MovementQty", mline.getQtyOrdered()); //shyamal
					// mTab.setValue("QtyEntered", mline.getQtyOrdered()); //shyamal
					mTab.setValue("MovementQty", RemainQty); // shyamal
					mTab.setValue("QtyEntered", RemainQty); // shyamal
					status = false;
				} else {
					mTab.setValue("MovementQty", Movemenqty);
					mTab.setValue("QtyEntered", Movemenqty);
				}
				// Landed cost calculation
			} else if (status = true && (totqty.compareTo(qtyordered) == -1 || totqty.compareTo(qtyordered) == 0)) // shyamal
			{
				mTab.setValue("MovementQty", Movemenqty); // shyamal
				mTab.setValue("QtyEntered", Movemenqty); // shyamal
				status = false;
			}
			if (status = true && out != null) {

				MBPartner bp = new MBPartner(ctx, out.getC_BPartner_ID(), null);
				if (bp.getAD_OrgBP_ID_Int() > 0) {
					if (Movemenqty.compareTo(mline.getQtyOrdered()) == -1) {
						mTab.fireDataStatusEEvent("Qty can't be changed!", "", false);
						mTab.setValue("MovementQty", mline.getQtyOrdered());
						mTab.setValue("QtyEntered", mline.getQtyOrdered());
					}
				}
			}
		}

		return "";
	}
	// ##################### End: T20 ####################
}
