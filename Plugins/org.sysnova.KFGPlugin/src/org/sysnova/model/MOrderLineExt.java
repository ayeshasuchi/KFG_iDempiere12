package org.sysnova.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.model.MAcctSchema;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPriceList;
import org.compiere.model.MProduct;
import org.compiere.model.MProductPricing;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MOrderLineExt extends MOrderLine {

	public MOrderLineExt(Properties ctx, int C_OrderLine_ID, String trxName) {
		super(ctx, C_OrderLine_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MOrderLineExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	public MOrderLineExt(MOrder order) {
		super(order);
		// TODO Auto-generated constructor stub
	}

	@Override
	protected boolean beforeSave(boolean newRecord) {
		// Muntasim 8 feb 2009
		if (!get_TrxName().startsWith("WFP") && m_IsSOTrx && !newRecord && !delConsequenceRecord()) {
			log.saveError("", Msg.translate(getCtx(), "SystemGenerated"));
			return false;
		}
		/// end muntasim

		super.beforeSave(newRecord);

		/*
		 * Validations if No Product or Charge or Price or Quantity Masud@Sysnova
		 * 07-Jun-2011
		 */

		if (getC_Charge_ID() == 0 && getM_Product_ID() == 0) {
			System.out.println("No Product or Charge.Line Cannot be save");
			log.saveError("", Msg.translate(getCtx(), "No Product or Charge.Line Cannot be save"));
			return false;
		}

		if (getParent().getDocStatus().equals("DR") && getLine() < 9000000 && getC_OrderLine_ID() == 0) {

			if (getPriceActual().compareTo(Env.ZERO) == 0) {
				System.out.println("No Price.Line Cannot be save");
				log.saveError("", Msg.translate(getCtx(), "No Price.Line Cannot be save"));
				return false;
			}
			if (getQtyOrdered().compareTo(Env.ZERO) == 0) {
				System.out.println("No Quantity Ordered.Line Cannot be save");
				log.saveError("", Msg.translate(getCtx(), "No Quantity Ordered.Line Cannot be save"));
				return false;
			}

		}
		/// end Masud

		//
		/**
		 * Rifat Added 21 April 2018 When user select Product, user should select other
		 * cost Or No Cost
		 * 
		 */

		if (getM_Product_ID() == 0) {
			setIsClearingExpence(false);
			setIsDutyTaxes(false);
			setIsFinancialCharge(false);
			setIsFreightInward(false);
			setIsNoOtherCost(true);
		}
		if (!m_IsSOTrx) {
			if (getM_Product_ID() != 0) {
				MProduct product = getProduct();
				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
				MAcctSchema as = acctschemas[0];
				String costingMethod = product.getCostingMethod(as);
				if (costingMethod == null) {
					log.saveError("FillMandatory", Msg.translate(getCtx(),
							"No Costing Method For Product: " + product.getValue() + "-" + product.getName()));
					return false;
				}
				if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
					if (product.getProductType().equals("I") || product.getProductType().equals("A")) {
						if (!isClearingExpence() && !isDutyTaxes() && !isFinancialCharge() && !isFreightInward()
								&& !isNoOtherCost()) {
							log.saveError("FillMandatory",
									Msg.translate(getCtx(), "Select Any Additional Cost (Cost Element)"));
							return false;
						}
						if ((isClearingExpence() || isDutyTaxes() || isFinancialCharge() || isFreightInward())
								&& isNoOtherCost()) {
							log.saveError("FillMandatory", Msg.translate(getCtx(), "UnSelect NoOtherCost"));
							return false;
						}
					} else {
						setIsClearingExpence(false);
						setIsDutyTaxes(false);
						setIsFinancialCharge(false);
						setIsFreightInward(false);
						setIsNoOtherCost(true);
					}
				} else {
					setIsClearingExpence(false);
					setIsDutyTaxes(false);
					setIsFinancialCharge(false);
					setIsFreightInward(false);
					setIsNoOtherCost(true);
				}

			}
		} else {
			setIsClearingExpence(false);
			setIsDutyTaxes(false);
			setIsFinancialCharge(false);
			setIsFreightInward(false);
			setIsNoOtherCost(true);
		}
		/**
		 * Rifat added activity, it is mandatory during auto invoice
		 *
		 */
		if (getC_Activity_ID() < 1) {
			MOrder order = new MOrder(getCtx(), getC_Order_ID(), get_TrxName());
			setC_Activity_ID(order.getC_Activity_ID());
		}

		// Rifat End 21 April 2018

		/**
		 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
		 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
		 */
		if (!m_IsSOTrx) {
			int TDSCount = 0;
			int VDSCount = 0;
			boolean TDSexempted = getTDSexempted();
			boolean TDSIncluding = getTDSIncluding();
			boolean TDSexcluding = getTDSexcluding();
			if (TDSIncluding) {

				TDSCount++;
			}
			if (TDSexcluding) {

				TDSCount++;
			}
			if (TDSCount == 1) {
				if (getM_Product_ID() != 0) {
					boolean isTDS = findProductTDS(getM_Product_ID());
					if (!isTDS) {
						MProduct m_prod = MProduct.get(getCtx(), getM_Product_ID());
						log.saveError("", Msg.translate(getCtx(), "TDS Not Setup In This Product: " + m_prod.getValue()
								+ "-" + m_prod.getName() + "." + " Line: " + getLine()));
						return false;
					}
				}
			}
			if (TDSexempted) {
				TDSCount++;
			}

			if (TDSCount == 0) {
				log.saveError("", Msg.translate(getCtx(), "TDS Not Selected"));
				return false;
			} else if (TDSCount > 1) {
				log.saveError("", Msg.translate(getCtx(), "Multiple TDS Selection Not Allowed"));
				return false;
			}

			boolean VDSexcluding = getVDSexcluding();
			boolean VDSexempted = getVDSexempted();
			boolean VDSIncluding = getVDSIncluding();
			if (VDSexcluding) {
				VDSCount++;
			}
			if (VDSIncluding) {
				VDSCount++;
			}
			if (VDSCount == 1) {
				if (getM_Product_ID() != 0) {
					String VatRate = getVATRate();
					BigDecimal vatrate = Env.ZERO;
					try {
						vatrate = new BigDecimal("" + VatRate);
					} catch (Exception e) {
						log.saveError("", Msg.translate(getCtx(), "VAT Rate Not Selected"));
						return false;
					}
				}
			}
			if (VDSexempted) {
				VDSCount++;
			}
			if (VDSCount == 0) {
				log.saveError("", Msg.translate(getCtx(), "VDS Not Selected"));
				return false;
			} else if (VDSCount > 1) {
				log.saveError("", Msg.translate(getCtx(), "Multiple VDS Selection Not Allowed"));
				return false;
			}
		}
		if (m_IsSOTrx) {
			setTDSexempted(true);
			setVDSexempted(true);
		}
		// Rifat end
		return true;
	}

	@Override
	protected boolean beforeDelete() {
		// ##################### Start: T20 ##################
		/* Start Ayesha@28/05/2020 */
		// Muntasim 8 feb 2009
		if (m_IsSOTrx && !delConsequenceRecord()) {
			log.saveError("", Msg.translate(getCtx(), "SystemGenerated"));
			return false;
		} /// end muntasim
			/// end Ayesha@28/05/2020
			// ##################### End: T20 ####################

		return super.beforeDelete();
	}

	@Override
	protected boolean afterSave(boolean newRecord, boolean success) {
		super.afterSave(newRecord, success);

		// ##################### Start: T20 ##################
		/* Start Ayesha@28/05/2020 */
		// Muntasim
		if (!get_TrxName().startsWith("WFP") && m_IsSOTrx && !getCheckDistributionRunOrder()) {
			// chk if the priceList is applicable for discount schema
			MPriceList priceList = new MPriceList(Env.getCtx(), m_M_PriceList_ID, "productPricing");
			String priceListDesc = priceList.getDescription();
			if (priceListDesc != null && !priceListDesc.equals("BplusPricelist")) {
				if (!newRecord) {
					delConsequenceRecord();
				}
				// saveDS1();
			}
		} /// end Muntasim
			// end Ayesha@28/05/2020
			// ##################### End: T20 ####################
		return success;
	}

	//

	// ##################### Start: T20 ##################

	/// code added by sysnova

	/**
	 * Muntasim 281208 Save discount
	 * 
	 * @return true if saves discount
	 */
	private boolean saveDS1() {
		int C_BPartner_ID = getC_BPartner_ID();
		boolean IsSOTrx = true;
		MProduct product = getProduct();
		int m_M_Product_ID = product.getM_Product_ID();
		BigDecimal Qty = getQtyOrdered();
		ArrayList soDiscounts = new ArrayList();
		Vector soDiscount_v = new Vector();

		/*
		 * soDiscount_v[0]---> ds_id soDiscount_v[1]---> before amt soDiscount_v[2]--->
		 * after amt soDiscount_v[3]---> after qty
		 * 
		 * soDiscount_v[7]---> discount schema name
		 * 
		 */

		MProductPricing pp = new MProductPricing(m_M_Product_ID, C_BPartner_ID, Qty, IsSOTrx);
		// int M_PriceList_ID=getPriceList();
		pp.setM_PriceList_ID(m_M_PriceList_ID);
		pp.setPriceDate(getDateOrdered());
		Vector v = null;
		String discountQty_str = "0";
		BigDecimal discountQty = Env.ZERO;
		// v=pp.computeDiscount();
		v = pp.computePrice();
		if (v != null) {
			for (int i = 0; i < v.size(); i++) {
				if (i == 3) {
					discountQty_str = (String) v.get(i);
					discountQty = new BigDecimal(discountQty_str);
				} // i==5 if loop end
				if (i == 5) {
					soDiscounts = (ArrayList) v.get(i);
				} // i==5 if loop end

			}
		}
//			else
//			{
//				System.out.println("%%%%%%%%%%%%%%MOrderLine%%%%%%null");
//			}

		int first_id = 0;
		int inc = 0;
		// int Line1=0;
		int Line1 = Line1 = getLine();
		String discountDesc = "";
		BigDecimal priceDifference = Env.ZERO;

		if (v != null && v.size() > 0 && soDiscounts != null && soDiscounts.size() > 0) {
			for (int j = 0; j < soDiscounts.size(); j++) {
				soDiscount_v = (Vector) soDiscounts.get(j);
				if (soDiscount_v != null && soDiscount_v.size() > 0) {
					String discountCatagory = (String) soDiscount_v.get(5);
					String discointOrigination = (String) soDiscount_v.get(6);
					System.out.println("discountCatagory:" + discountCatagory);
					if (discountCatagory.equals("VV") || discountCatagory.equals("QV")
							|| discountCatagory.equals("V")) {
						int M_DiscountSchema_ID = 0;
						String bAmt = "0";
						String aAmt = "0";
						String bQty = "0";
						String aQty = "0";
						BigDecimal disQty = Env.ZERO;
						for (int k = 0; k < soDiscount_v.size(); k++) {
							String M_DiscountSchema_ID_str = (String) soDiscount_v.get(0);
							M_DiscountSchema_ID = Integer.parseInt(M_DiscountSchema_ID_str);

							bAmt = (String) soDiscount_v.get(1);
							aAmt = (String) soDiscount_v.get(2);
							bQty = (String) soDiscount_v.get(3);
							aQty = (String) soDiscount_v.get(4);
							disQty = (new BigDecimal(aQty)).subtract((new BigDecimal(bQty)));

							// discount details aded to description @date 12 oct
							priceDifference = (new BigDecimal(bAmt)).subtract((new BigDecimal(aAmt)));
						} // soDiscount_v !=null if loop end
							// discount desc does not show for negative value 12 may
						System.out.println("priceDifference:" + priceDifference
								+ "priceDifference.compareTo(Env.ZERO)::" + priceDifference.compareTo(Env.ZERO));
						// discount details aded to description @date 12 oct
						if (priceDifference.compareTo(Env.ZERO) > 0) {

							// discountDesc=discountDesc+"Discount :"+" "+(String)soDiscount_v.get(7)+"
							// ["+getPercentedValue((new BigDecimal(bAmt)),priceDifference)+"%],
							// amt="+priceDifference.multiply(Qty)+"\n";
							discountDesc = discountDesc + "Discount :" + " " + (String) soDiscount_v.get(7) + " ["
									+ getPercentedValue((new BigDecimal(bAmt)), priceDifference) + "%],  amt="
									+ priceDifference.multiply(Qty).divide(Env.ONE, 2, RoundingMode.HALF_UP) + "\n";
						}

//								String sql = "SELECT COALESCE(MAX(Line),0) FROM C_OrderLine WHERE C_Order_ID=?";
//								//int Line = DB.getSQLValue (get_TrxName(), sql, getC_Order_ID());
//								Line1 = DB.getSQLValue (get_TrxName(), sql, getC_Order_ID());
//								if(Line1==0)
//								{
//									Line1=10;
//								}										

						C_Salesorderline_Discount c_Salesorderline_Discount = new C_Salesorderline_Discount(getCtx(), 0,
								get_TrxName());
						c_Salesorderline_Discount.setM_DiscountSchema_ID(M_DiscountSchema_ID);
						c_Salesorderline_Discount.setC_BPartner_ID(getC_BPartner_ID());
						c_Salesorderline_Discount.setC_Order_ID(getC_Order_ID());
						c_Salesorderline_Discount.setC_OrderLine_ID(Line1);
						c_Salesorderline_Discount.setDiscointOrigination(discointOrigination);
						c_Salesorderline_Discount.setBefore_amt(bAmt);
						c_Salesorderline_Discount.setAfter_amt(aAmt);
						c_Salesorderline_Discount.setAfter_qty(aQty);

						c_Salesorderline_Discount.save();

						if (inc == 0) {
							first_id = c_Salesorderline_Discount.get_ID();
						}
						inc++;

					} // soDiscount_v.size loop end
				} // discountCatagory if loop end

			} // soDiscounts.size() for loop end
		}
		// Muntasin 281208
		if (first_id == 0) {
			C_Salesorderline_Discount c_Salesorderline_Discount = new C_Salesorderline_Discount(getCtx(), 0,
					get_TrxName());
			c_Salesorderline_Discount.setM_DiscountSchema_ID(0);
			c_Salesorderline_Discount.setC_BPartner_ID(getC_BPartner_ID());
			c_Salesorderline_Discount.setC_Order_ID(getC_Order_ID());
			c_Salesorderline_Discount.setC_OrderLine_ID(Line1);
			c_Salesorderline_Discount.setDiscointOrigination("");
			c_Salesorderline_Discount.setBefore_amt("");
			c_Salesorderline_Discount.setAfter_amt("");
			c_Salesorderline_Discount.setAfter_qty("");
			c_Salesorderline_Discount.setDescription("BLANK_LINE");
			c_Salesorderline_Discount.save();
			first_id = c_Salesorderline_Discount.get_ID();
		}

		String child_line_ids = "";

		// if it has any qty discount
		if (discountQty.compareTo(Env.ZERO) > 0) {
			if (v != null && v.size() > 0 && soDiscounts != null && soDiscounts.size() > 0) {
				int increment = 0;
				for (int j = 0; j < soDiscounts.size(); j++) {
					soDiscount_v = (Vector) soDiscounts.get(j);
					if (soDiscount_v != null && soDiscount_v.size() > 0) {
						String discountCatagory = (String) soDiscount_v.get(5);
						String discointOrigination = (String) soDiscount_v.get(6);

						if (discountCatagory.equals("QQ") || discountCatagory.equals("VQ")) {
							int C_OrderLine_ID = 0;
							increment = increment + 1;
							// C_OrderLine_ID=get_ID()+increment;
							////////////////////////
							String maxIdsql = "SELECT COALESCE(MAX(C_OrderLine_ID),0)+1 FROM C_OrderLine";
							int maxId = DB.getSQLValue(get_TrxName(), maxIdsql);
							C_OrderLine_ID = maxId + increment;

							////////////////////////

							int Line = 0;
							String sql = "SELECT COALESCE(MAX(Line),0)+10 FROM C_OrderLine WHERE C_Order_ID=?";
							Line = DB.getSQLValue(get_TrxName(), sql, getC_Order_ID());

							// get before amt,after amt,before qty,after qty
							int M_DiscountSchema_ID = 0;
							String bAmt = "0";
							String aAmt = "0";
							String bQty = "0";
							String aQty = "0";
							BigDecimal disQty = Env.ZERO;

							for (int k = 0; k < soDiscount_v.size(); k++) {
								// System.out.println("--soDiscount_v--k="+k+"
								// !!!!!!!!!!!!!!"+soDiscount_v.get(k));
								String M_DiscountSchema_ID_str = (String) soDiscount_v.get(0);
								M_DiscountSchema_ID = Integer.parseInt(M_DiscountSchema_ID_str);

								bAmt = (String) soDiscount_v.get(1);
								aAmt = (String) soDiscount_v.get(2);
								bQty = (String) soDiscount_v.get(3);
								aQty = (String) soDiscount_v.get(4);
								disQty = (new BigDecimal(aQty)).subtract((new BigDecimal(bQty)));
							} // soDiscount_v.size loop end

							if (disQty.compareTo(Env.ZERO) == 0) {
								continue;
							} else {
								// discount details aded to description @date 12 oct
								discountDesc = discountDesc + "Discount: " + (String) soDiscount_v.get(7) + " ,Qty="
										+ disQty + "\n";
							}

							String description = "System generated free product line for LINE[" + Line1 + "].";
							String insertSql = "" + "INSERT INTO C_OrderLine("
									+ "M_Warehouse_ID,QtyInvoiced,PriceList,FreightAmt,"
									+ "AD_Org_ID,Created,UpdatedBy,CreatedBy,"
									+ "QtyEntered,QtyDelivered,QtyOrdered,DateOrdered,"
									+ "C_OrderLine_ID,AD_Client_ID,DatePromised,C_Order_ID,"
									+ "C_Currency_ID,QtyReserved,PriceEntered,M_Product_ID,"
									+ "C_UOM_ID,C_BPartner_ID,Line,PriceActual,"
									+ "C_Tax_ID,C_BPartner_Location_ID,Updated,IsActive,"
									+ "PriceLimit,Discount,IsDescription,M_AttributeSetInstance_ID,"
									+ "LineNetAmt,Processed,description" +
									// "LineNetAmt,Processed"+
									") " + "VALUES" + "(" + "" + getM_Warehouse_ID() + ",0," + getPriceList() + ",0,"
									+ "" + getAD_Org_ID() + ",SysDate," + Env.getAD_User_ID(getCtx()) + ","
									+ Env.getAD_User_ID(getCtx()) + "," +
									// ""+getQtyEntered()+","+getQtyDelivered()+","+getQtyOrdered()+",TO_DATE('"+getDateOrdered()+"','YYYY-MM-DD
									// HH24:MI:SS'),"+
									// ""+disQty+","+disQty+","+disQty+",TO_DATE('"+getDateOrdered()+"','YYYY-MM-DD
									// HH24:MI:SS'),"+
									"" + disQty + "," + Env.ZERO + "," + disQty + ",TO_DATE('" + getDateOrdered()
									+ "','YYYY-MM-DD HH24:MI:SS')," + "" + C_OrderLine_ID + "," + getAD_Client_ID()
									+ ",TO_DATE('" + getDatePromised() + "','YYYY-MM-DD HH24:MI:SS')," + getC_Order_ID()
									+ "," +
									// ""+getC_Currency_ID()+","+getQtyReserved()+","+Env.ZERO+","+getM_Product_ID()+","+
									"" + getC_Currency_ID() + "," + disQty + "," + Env.ZERO + "," + getM_Product_ID()
									+ "," + "" + getC_UOM_ID() + "," + getC_BPartner_ID() + "," + Line + ","
									+ getPriceActual() + "," + "" + getC_Tax_ID() + "," + getC_BPartner_Location_ID()
									+ ",SysDate,'Y'," + "" + getPriceLimit() + ",100.00,'N',"
									+ getM_AttributeSetInstance_ID() + "," + "" + Env.ZERO + ",'N','" + description
									+ "')";
							// ""+Env.ZERO+",'N')";

							child_line_ids = child_line_ids + Line + ",";
							// System.out.println("------my insertSql----"+insertSql);
							int no = DB.executeUpdate(insertSql, get_TrxName());

							// update ad_sequence table for next id
							int currentnext = C_OrderLine_ID + increment;
							String seqUpdateSql = "update ad_sequence set currentnext= " + currentnext
									+ " where ad_sequence_id=233";
							no = DB.executeUpdate(seqUpdateSql, get_TrxName());
							// no = DB.executeUpdate(seqUpdateSql, null);// 9 feb added code f

							C_OrderLine_ID = Line;

							C_Salesorderline_Discount c_Salesorderline_Discount = new C_Salesorderline_Discount(
									getCtx(), 0, get_TrxName());
							c_Salesorderline_Discount.setM_DiscountSchema_ID(M_DiscountSchema_ID);
							c_Salesorderline_Discount.setC_BPartner_ID(getC_BPartner_ID());
							c_Salesorderline_Discount.setC_Order_ID(getC_Order_ID());
							c_Salesorderline_Discount.setC_OrderLine_ID(C_OrderLine_ID);
							c_Salesorderline_Discount.setDiscointOrigination(discointOrigination);
							c_Salesorderline_Discount.setBefore_amt(bAmt);
							c_Salesorderline_Discount.setAfter_amt(aAmt);
							c_Salesorderline_Discount.setAfter_qty(aQty);
							c_Salesorderline_Discount.setDescription("DISCOUNT_LINE");

							c_Salesorderline_Discount.save();

						} // discountCatagory if loop end
					} // soDiscount_v !=null if loop end
				} // soDiscounts.size() for loop end
			} // v is not null
		}

		int up = 0;
		if (child_line_ids != null && child_line_ids.length() > 0) {
			child_line_ids = child_line_ids.substring(0, child_line_ids.length() - 1);
			String updateSql = "update C_Salesorderline_Discount set child_line_id= '" + child_line_ids
					+ "' where C_Salesorderline_Discount_id=" + first_id + "";
			up = DB.executeUpdate(updateSql, get_TrxName());
			// Update Order line description field
			String sql = "UPDATE C_OrderLine "
					// + " SET description='Line no ["+child_line_ids+"] has been generated for this
					// line."+discountDesc+"'"
					+ " SET description='Line no [" + child_line_ids + "] has been generated for this line.\n"
					+ discountDesc + "'" + " WHERE C_Order_ID=" + getC_Order_ID() + " AND LINE=" + Line1 + "";

			up = DB.executeUpdate(sql, get_TrxName());
		} else {
			// Update Order line description field
			String sql = "UPDATE C_OrderLine "
					// + " SET description=''"
					+ " SET description='" + discountDesc + "'" + " WHERE C_Order_ID=" + getC_Order_ID() + " AND LINE="
					+ Line1 + "";

			up = DB.executeUpdate(sql, get_TrxName());
		}
		return true;
	} // saveDS

	/**
	 * Muntasim 281208 Delete prevoius record
	 * 
	 * @return true if delete record
	 */
	private boolean delConsequenceRecord() {

		boolean retVal = false;
		String sql = "";
		String child_line_id = "";
		String description = "";

		sql = "select child_line_id,description from C_Salesorderline_Discount " + " where " + " c_order_id="
				+ getC_Order_ID() + " and " + " c_orderline_id ="
				+ " (select line from c_orderline where c_orderline_id= " + getC_OrderLine_ID() + ") ";
		// " and child_line_id is not null";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				child_line_id = rs.getString(1);
				description = rs.getString(2);
			}
			if (rs != null)
				rs.close();
			if (pstmt != null)
				pstmt.close();
			/// rs= null;
			PreparedStatement pstmt1 = null;
			if (child_line_id != null && child_line_id.length() > 0) {

				sql = "delete from c_orderline " + " where " + " c_order_id=" + getC_Order_ID() + " and line in ("
						+ child_line_id + ")";

				pstmt1 = DB.prepareStatement(sql, null);
				pstmt1.executeUpdate();
				retVal = true;
				if (pstmt1 != null) {
					pstmt1.close();
					pstmt1 = null;
				}

			}
			if (description != null && description.equals("DISCOUNT_LINE")) {
				retVal = false;
			} else {
				String child_line_id_ext = "";
				if (child_line_id != null && child_line_id.length() > 0) {
					child_line_id_ext = getLine() + "," + child_line_id;
				} else {
					child_line_id_ext = "" + getLine();
				}
				// ResultSet rs1= null;
				int found = 0;
				/*
				 * check data exist in table before deleted rifat+ shymal 020713
				 */
				StringBuffer sql2 = new StringBuffer("");
				sql2.append("Select count(*) from c_salesorderline_discount " + " where " + " c_order_id="
						+ getC_Order_ID() + " and c_orderline_id in (" + child_line_id_ext + ")");
				try {
					PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), null);
					ResultSet rs2 = pstmt2.executeQuery();
					if (rs2.next()) {
						found = rs2.getInt(1);
					}
					rs2.close();
					pstmt2.close();
					retVal = true;
				} catch (SQLException e) {
					log.log(Level.SEVERE, sql2.toString(), e);
				}

				if (found != 0) {

					PreparedStatement pstmt2 = null;

					sql = "delete from c_salesorderline_discount " + " where " + " c_order_id=" + getC_Order_ID()
							+ " and c_orderline_id in (" + child_line_id_ext + ")";
					pstmt2 = DB.prepareStatement(sql, null);
					pstmt2.executeUpdate();
					retVal = true;
					if (pstmt2 != null) {
						pstmt2.close();
						pstmt2 = null;
					}
				}
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, "(1)", e);
		} finally {

			// DB.close(rs); //9 feb block
			// DB.close(pstmt);//9 feb block

			rs = null;
			pstmt = null;
		}
		return retVal;

	}

	/**
	 * Muntasim getPercentedValue
	 * 
	 * @param BigDecimal price
	 * @param BigDecimal discount
	 * @return BigDecimal val if price 300 then discount val 2 1------- 2/300
	 *         100--------- (2/300)*100
	 *
	 *
	 */
	private boolean checkDistributionRunOrder; // Muntasim

	public BigDecimal getPercentedValue(BigDecimal price, BigDecimal discount) {
		BigDecimal val = Env.ZERO;
		BigDecimal onehundred = new BigDecimal(100);

		BigDecimal multiplier = Env.ZERO;
		if (price.compareTo(Env.ZERO) > 0) {
			multiplier = discount;
			multiplier = multiplier.divide(price, 6, RoundingMode.HALF_DOWN);
		}
		val = multiplier.multiply(onehundred);
		val = val.divide(Env.ONE, 2, RoundingMode.HALF_UP);
		return val;
	}

	/*
	 * Muntasim 9 Feb 2009
	 */
	public void setCheckDistributionRunOrder(boolean isFromDistributionRunOrder) {
		checkDistributionRunOrder = isFromDistributionRunOrder;
	}

	/*
	 * Muntasim 9 Feb 2009
	 */
	public boolean getCheckDistributionRunOrder() {
		return checkDistributionRunOrder;
	}

	protected boolean findProductTDS(int M_Product_ID) {

		boolean found = false;
		StringBuffer sql2 = new StringBuffer("");
		int T_ProductTDS_ID = 0;
		sql2.append("select T_TDS_ID from m_Product mp" + " where T_TDS_ID>1 and M_Product_ID=" + M_Product_ID);
		try {
			PreparedStatement pstmt2 = DB.prepareStatement(sql2.toString(), get_TrxName());
			ResultSet rs2 = pstmt2.executeQuery();
			if (rs2.next()) {
				T_ProductTDS_ID = rs2.getInt(1);
			}
			rs2.close();
			pstmt2.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql2.toString(), e);
		}
		if (T_ProductTDS_ID > 1) {
			return true;
		}
		return found;
	}
	/// end sysnova
	// ##################### End: T20 ####################

	//
	// =================Start Ayesha @23/07/2020 for std cost

	public static final String COLUMNNAME_NoOtherCost = "NoOtherCost";

	public static final String COLUMNNAME_DutyTaxes = "DutyTaxes";

	public static final String COLUMNNAME_FinancialCharge = "FinancialCharge";

	public static final String COLUMNNAME_FreightInward = "FreightInward";

	public static final String COLUMNNAME_ClearingExpence = "ClearingExpence";

	// =================end Ayesha @23/07/2020 for std cost

	// shyamal added on 15-03-2022:keep C_RfQLine_ID in order line
	/** Column name C_RfQLine_ID */
	public static final String COLUMNNAME_C_RfQLine_ID = "C_RfQLine_ID";
	/**
	 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
	 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
	 */
	/** Column name IsTariffRate */
	public static final String COLUMNNAME_IsTariffRate = "IsTariffRate";
	/** Column name VATRate */
	public static final String COLUMNNAME_VATRate = "VATRate";

	public static final String COLUMNNAME_TDSexempted = "TDSexempted";

	/** Column name TDSIncluding */
	public static final String COLUMNNAME_TDSIncluding = "TDSIncluding";

	/** Column name TDSexcluding */
	public static final String COLUMNNAME_TDSexcluding = "TDSexcluding";

	/** Column name VDSexempted */
	public static final String COLUMNNAME_VDSexempted = "VDSexempted";

	/** Column name VDSIncluding */
	public static final String COLUMNNAME_VDSIncluding = "VDSIncluding";

	/** Column name TDSexcluding */
	public static final String COLUMNNAME_VDSexcluding = "VDSexcluding";
	// Rifat End

	// ==============Added by Shusmita on 2022

	public static final String COLUMNNAME_T_SalesOrderLine_ID = "T_SalesOrderLine_ID";

	// =================Start Ayesha @23/07/2020 for std cost
	/**
	 * Rifat Added 21 April 2018 for batch closing
	 */

	public void setIsNoOtherCost(boolean NoOtherCost) {
		set_Value(COLUMNNAME_NoOtherCost, Boolean.valueOf(NoOtherCost));
	}

	public boolean isNoOtherCost() {
		Object oo = get_Value(COLUMNNAME_NoOtherCost);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setIsDutyTaxes(boolean DutyTaxes) {
		set_Value(COLUMNNAME_DutyTaxes, Boolean.valueOf(DutyTaxes));
	}

	public boolean isDutyTaxes() {
		Object oo = get_Value(COLUMNNAME_DutyTaxes);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setIsFinancialCharge(boolean FinancialCharge) {
		set_Value(COLUMNNAME_FinancialCharge, Boolean.valueOf(FinancialCharge));
	}

	public boolean isFinancialCharge() {
		Object oo = get_Value(COLUMNNAME_FinancialCharge);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setIsFreightInward(boolean FreightInward) {
		set_Value(COLUMNNAME_FreightInward, Boolean.valueOf(FreightInward));
	}

	public boolean isFreightInward() {
		Object oo = get_Value(COLUMNNAME_FreightInward);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setIsClearingExpence(boolean ClearingExpence) {
		set_Value(COLUMNNAME_ClearingExpence, Boolean.valueOf(ClearingExpence));
	}

	public boolean isClearingExpence() {
		Object oo = get_Value(COLUMNNAME_ClearingExpence);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	// =================End Ayesha @23/07/2020 for std cost

	// shyamal added on 15-03-2022:keep C_RfQLine_ID in order line
	public void setC_RfQLine_ID(int C_RfQLine_ID) {
		if (C_RfQLine_ID < 1)
			set_Value(COLUMNNAME_C_RfQLine_ID, null);
		else
			set_Value(COLUMNNAME_C_RfQLine_ID, Integer.valueOf(C_RfQLine_ID));
	}

	/**
	 * Get C_RfQLine_ID.
	 * 
	 * @return C_RfQLine_ID
	 */
	public int getC_RfQLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_RfQLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Rifat added 12 jun 2022 TDS/VDS for Service/ product code Mail: Product,
	 * Fixed asset and service TDS and VDS Automation Process for KFG and KFIL.
	 */
	public void setVATRate(String VATRate) {

		set_Value(COLUMNNAME_VATRate, VATRate);
	}

	/**
	 * Get VAT Rate.
	 * 
	 * @return VAT Rate
	 */
	public String getVATRate() {
		return (String) get_Value(COLUMNNAME_VATRate);
	}

	/**
	 * Set Is Tariff Rate.
	 * 
	 * @param IsTariffRate Is Tariff Rate
	 */
	public void setIsTariffRate(boolean IsTariffRate) {
		set_Value(COLUMNNAME_IsTariffRate, Boolean.valueOf(IsTariffRate));
	}

	/**
	 * Get Is Tariff Rate.
	 * 
	 * @return Is Tariff Rate
	 */
	public boolean isTariffRate() {
		Object oo = get_Value(COLUMNNAME_IsTariffRate);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexempted(boolean TDSexempted) {
		set_ValueNoCheck(COLUMNNAME_TDSexempted, Boolean.valueOf(TDSexempted));
	}

	public boolean getTDSexempted() {
		Object oo = get_Value(COLUMNNAME_TDSexempted);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSIncluding(boolean TDSIncluding) {
		set_ValueNoCheck(COLUMNNAME_TDSIncluding, Boolean.valueOf(TDSIncluding));
	}

	public boolean getTDSIncluding() {
		Object oo = get_Value(COLUMNNAME_TDSIncluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setTDSexcluding(boolean TDSexcluding) {
		set_ValueNoCheck(COLUMNNAME_TDSexcluding, Boolean.valueOf(TDSexcluding));
	}

	public boolean getTDSexcluding() {
		Object oo = get_Value(COLUMNNAME_TDSexcluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexempted(boolean VDSexempted) {
		set_ValueNoCheck(COLUMNNAME_VDSexempted, Boolean.valueOf(VDSexempted));
	}

	public boolean getVDSexempted() {
		Object oo = get_Value(COLUMNNAME_VDSexempted);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSIncluding(boolean VDSIncluding) {
		set_ValueNoCheck(COLUMNNAME_VDSIncluding, Boolean.valueOf(VDSIncluding));
	}

	public boolean getVDSIncluding() {
		Object oo = get_Value(COLUMNNAME_VDSIncluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	public void setVDSexcluding(boolean VDSexcluding) {
		set_ValueNoCheck(COLUMNNAME_VDSexcluding, Boolean.valueOf(VDSexcluding));
	}

	public boolean getVDSexcluding() {
		Object oo = get_Value(COLUMNNAME_VDSexcluding);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	// Rifat End

	// ==================Added by Shusmita on 2022-08-20
	public void setT_SalesOrderLine_ID(int T_SalesOrderLine_ID) {
		if (T_SalesOrderLine_ID < 1)
			set_Value(COLUMNNAME_T_SalesOrderLine_ID, null);
		else
			set_Value(COLUMNNAME_T_SalesOrderLine_ID, Integer.valueOf(T_SalesOrderLine_ID));

	}

	public int getT_SalesOrderLine_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_SalesOrderLine_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

}
