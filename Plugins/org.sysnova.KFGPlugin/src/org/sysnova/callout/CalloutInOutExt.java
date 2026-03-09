package org.sysnova.callout;

import org.compiere.model.MBPartner;

public class CalloutInOutExt {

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
		// mTab.setValue("C_BPartner_ID", new Integer(order.getC_BPartner_ID()));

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
