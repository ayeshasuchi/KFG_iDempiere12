package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MActivity;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDiscountSchema;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPriceList;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.model.X_C_Order;
import org.compiere.model.X_M_BatchLine;
import org.compiere.model.X_M_Product;
import org.compiere.process.DocAction;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MOrderExt extends MOrder {

	public MOrderExt(Properties ctx, int C_Order_ID, String trxName) {
		super(ctx, C_Order_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MOrderExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}
 
	//
	@Override
	protected boolean beforeSave(boolean newRecord) {
		/**
		 * Ayesha @ sysnova Date 01 oct 2020 Choosing intra company partner was
		 * forbidden to users
		 */
		if (isSOTrx()) {
			MBPartner bp = new MBPartner(getCtx(), getC_BPartner_ID(), null);
			int bp_Org_ID = bp.getAD_OrgBP_ID_Int();
			Integer AD_Org_ID = getAD_Org_ID();

			boolean intra = calculateIntercompany(AD_Org_ID, bp_Org_ID);
			if (intra) {
				setBPartner(null);
				m_processMsg = " BP cannot be intra company";
				return false;
			}
		}
		// end

		super.beforeSave(newRecord);

		// DATE VALIDATION added by shanzida 2025-07-08
		Timestamp dateOrdered = getDateOrdered();
		Timestamp datePromised = getDatePromised();
		Timestamp expiryDate = (Timestamp) get_Value("expirydate");

		if (dateOrdered != null && datePromised != null && !datePromised.equals(dateOrdered)
				&& !dateOrdered.before(datePromised)) {
			log.saveError("Error", "Date Ordered must be before Date Promised");
			return false;
		}
		if (datePromised != null && expiryDate != null && !datePromised.equals(expiryDate)
				&& !datePromised.before(expiryDate)) {
			log.saveError("Error", "Date Promised must be before Expiry Date");
			return false;
		}
		if (dateOrdered != null && expiryDate != null && !dateOrdered.equals(expiryDate)
				&& !dateOrdered.before(expiryDate)) {
			log.saveError("Error", "Date Ordered must be before Date Expiry");
			return false;
		}

		return true;

	}

	@Override
	public String prepareIt() {

		// ##################### Start: T20 ##################
		/* ##################### End: Ayesha@28/05/2020 #################### */
		// code add by Sysnova

		Timestamp now = new Timestamp(System.currentTimeMillis());
		System.out.println("prepareIt() : " + this.getC_Order_ID() + "isSOTrx()::" + isSOTrx() + "Time:" + now);
		if (isSOTrx()) {
			boolean isEntered = false;
			// 29 Dec09
			// chk if the priceList is applicable for discount schema
			MPriceList priceList = new MPriceList(Env.getCtx(), getM_PriceList_ID(), "productPricing");
			String priceListName = priceList.getName();
			System.out.println(
					"prepareIt() : priceList.getName()" + priceList.getName() + "Order ID:" + this.getC_Order_ID());
			if (priceListName != null && !priceListName.endsWith("_NextDay")) {
				int createdLine = createDiscountLine();
				System.out.println("isEntered  TRUE" + this.getC_Order_ID());
				isEntered = true;
				System.out.println("createdLine Count::" + createdLine);
				// 28 Nov 10
				System.out.println("hasDiscount" + hasDiscount);
				if (hasDiscount && createdLine == 0) {
					m_processMsg = "Has Discount but not calculated";
					System.out.println("Has Discount but not calculated for : " + this.getC_Order_ID());
					log.info(m_processMsg);
					return DocAction.STATUS_Drafted;
				}
				log.fine("Total Discount Order Line Created = " + createdLine);
			} else if (priceListName != null && priceListName.endsWith("_NextDay"))// 24 Jan 11@Masud &
																					// Muntasim
			{
				isEntered = true;
			}
			if (!isEntered) {
				System.out.println("isEntered FALSE : " + this.getC_Order_ID());
				return DocAction.STATUS_Drafted;
			}
		}
		// end sysnova
		// ##################### End: Ayesha@28/05/2020 ####################
		// ##################### End: T20 ####################

		return super.prepareIt();

	}

	@Override
	public String completeIt() {
		super.completeIt();
		//
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		/// added by shyamal 12-10-2020
		int created = createReq_PO_Mathing();
		log.fine("" + created + " Req-PO matching line(s) created");
		// end shyamal

		// =================Start Ayesha @23/07/2020 for std cost
		/**
		 * Rifat 04 Sep 20178 Added to check Product Material Cost during PO
		 */
		MOrderLine[] oLines = getLines(true, null);
		Boolean isStdProduct = false;
		Boolean isMaizeProd = false; // ===Added by Shusmita on 2023-04-17
		HashMap prodMap = new HashMap();// ===Added by Rifat on 04 mar 2024
		for (int i = 0; i < oLines.length; i++) {
			MOrderLine oLine = oLines[i];
			MProduct product = oLine.getProduct();
			isStdProduct = false;
			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(getCtx(), getAD_Client_ID());
			MAcctSchema as = acctschemas[0];
			if (product != null && product.get_ID() > 1) {
				String costingMethod = product.getCostingMethod(as);
				if (costingMethod == null) {
					m_processMsg = "No Costing Method For Product: " + product.getValue() + "-" + product.getName();
					return DocAction.STATUS_Invalid;
				}
				if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
					isStdProduct = true;
					int M_AttributeSet_ID = product.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {
						m_processMsg = "M_AttributeSet_ID setup Not Found For Product: " + product.getValue() + "-"
								+ product.getName() + " <br> Please contact with IT dept.";
						return DocAction.STATUS_Invalid;
					}
				}
				if (product != null && product.get_ID() > 1 && product.isItem() && isStdProduct) {
					BigDecimal cost = getCurrentcost(oLine);
					if (cost.signum() != 1) {
						m_processMsg = "Product Standard Cost (Cost Element=Material) Not found. PO Line No: "
								+ oLine.getLine() + " " + product.getValue() + "-" + product.getName();
						return DocAction.STATUS_Invalid;
					}
				}

				// ===Added by Shusmita on 2023-04-17
				if (product != null && product.getValue().equals("102")) {
					isMaizeProd = true;
				}
			}
			/**
			 * Rifat added on 04 Mar 2024 Mail: To make barrier against LC purchase order
			 * (PO)
			 */
			if (!isSOTrx()) {
				if (product != null && product.get_ID() > 1) {
					if (dt.getName().equals("L/C Purchase Order")) {
						if (prodMap.containsKey(product.get_ID())) {
							int preLine = (int) prodMap.get(product.get_ID());
							m_processMsg = "L/C Purchase Order does not allow double line of same Product. "
									+ "Line No:" + preLine * 10 + " And Line No:" + (i + 1) * 10 + ". Product: "
									+ product.getValue() + " - " + product.getName();
							return DocAction.STATUS_Invalid;
						} else {
							prodMap.put(product.get_ID(), (i + 1));
						}
					}
				}
			} // Rifat end on 04 Mar 2024
		}
		// Rifat End

		// =================End Ayesha @23/07/2020 for std cost
		// ##################### Start: T20 ##################
		// Start Ayesha@28/05/2020
		/**
		 * Update m_inoutline if 1. Inter Company and Sales Order 2. Has Ref_Order_ID
		 * then update the header and Lines
		 **/
		int updated = updateInterCompanySOReference();
		log.fine("" + updated + " Lines updated for Inter Company Sales Order Reference");
		/**
		 * Update of Intercompany Counter Doc (PO) MR,Invoice ENDS
		 */

		/**
		 * @author Rifat@ Sysnova
		 * @Date 10 sept 2014
		 * @Cause: This code is writing for send sms to customer when sales order is
		 *         completed. if customer's mobile number is found then only sent sms.
		 * @mail susbect: SMS of agent regarding credit feed delivery from
		 * 
		 */
		// Blocked by Shohorab in sales order and sms confirmation is added during
		// invoice complete.
		/*
		 * try{ if(isSOTrx()){ int insert=sendConfirmationSMS(); log.fine("" + insert +
		 * " sms sent."); } } catch (Exception e) { // TODO: handle exception } //
		 */
		// rifat End

		/* added by priyanka// */
		try {
			if (!isSOTrx()) {
				// =====Blocked by Shusmita on 2023-04-17 for Maize PO SMS

				/*
				 * if(getDescription() != null) { if(getDescription().startsWith("BID: ")) { int
				 * insert=sendConfirmationSMS(); log.fine("" + insert + " sms sent."); } }
				 */

				// =====Added by Shusmita on 2023-04-17 for Maize PO SMS
				if (getDescription() != null && getDescription().startsWith("BID: ")) {
					int insert = sendConfirmationSMS("BID");
					log.fine("" + insert + " sms sent.");
				} else {
					if (isMaizeProd == true) {
						int insert = sendConfirmationSMS("MaizePO");
						log.fine("" + insert + " sms sent.");
					}
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
		}

		/**
		 * Landed cost calculation for Average Invoice Costing Method
		 * 
		 * @Mail: Landed cost calculation_Draft (Revised)
		 * @Date: 14 May 2019
		 * @author Rifat
		 * 
		 */
		if (dt.getName().equals("L/C Purchase Order")) {
			MOrder order = new MOrder(Env.getCtx(), getC_Order_ID(), get_TrxName());
			String retValue = LandedCostForAvgCost.FindPOLCMethod(order, get_TrxName());
			if (retValue.compareTo("@OK@") != 0) {
				m_processMsg = retValue;
				return DocAction.STATUS_Invalid;
			}
		}
		// Landed cost calculation End
		// end Ayesha@28/05/2020
		// ##################### End: T20 ####################

		/*
		 * by ayesha for update AD_OrgTrx @11oct2023@
		 */
		if (isSOTrx()) {
			for (int i = 0; i < oLines.length; i++) {
				MOrderLine oLine = oLines[i];
				if (oLine.getM_AttributeSetInstance_ID() > 0) {
					MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(),
							oLine.getM_AttributeSetInstance_ID(), get_TrxName());
					oLine.setAD_OrgTrx_ID(attr.getAD_Org_ID());
					if (!oLine.save()) {

						m_processMsg = "Line's AD_OrgTrx not update; " + oLine.getLine() + "_"
								+ oLine.getM_Product().getValue();
						return DocAction.STATUS_Invalid;
					}
				}
			}
		}
		// end

		//

		return DocAction.STATUS_Completed;
	}

	@Override
	public boolean voidIt() {
		super.voidIt();

		/*
		 * by ayesha for Void CBF Delivery challan only for not delivered DC @04 jul
		 * 2023
		 */
		if (getM_Batch_ID() > 0) {

			// =========== void allow only if Order not exists in M_BatchLine
			String sql = " select \n" + "	coalesce (mb.m_batchline_ID ,0)\n" + "from \n" + "	m_batchline mb \n"
					+ "where \n" + "	mb.c_order_id = " + getC_Order_ID() + " and mb.m_batch_id = " + getM_Batch_ID()
					+ " and mb.moveproducttype ='Challan' and mb.isactive ='Y'\n" + " ";

			int rec_ID = DB.getSQLValue(get_TrxName(), sql);

			if (rec_ID > 0) {
				sql = " select \n" + "	coalesce (mb.m_batchline_ID ,0)\n" + "from \n" + "	m_batchline mb \n"
						+ "where \n" + "	mb.c_order_id = " + getC_Order_ID() + " and mb.m_batch_id = "
						+ getM_Batch_ID() + " and mb.moveproducttype ='Challan' and mb.isactive ='Y'\n"
						+ "	and mb.c_order_id  not in ( select c_order_id from m_inout mi where c_order_id = "
						+ getC_Order_ID() + " )\n"
						+ "	and mb.c_order_id  not in ( select c_order_id from c_invoice ci where c_order_id = "
						+ getC_Order_ID() + " )" + " ";

				int rec_ID1 = DB.getSQLValue(get_TrxName(), sql);

				if (rec_ID1 <= 0) {
					m_processMsg = "Could not void order . May be shipment/invoice exists.";
					return false;
				} else { // =========== void allow only if Order exists in M_BatchLine & no shipment
							// exists
					X_M_BatchLine batchline = new X_M_BatchLine(Env.getCtx(), rec_ID1, get_TrxName());
					batchline.setIsActive(false);

					if (!batchline.save()) {
						m_processMsg = "Could not void order .BatchLine not updated.";
						return false;
					}
				}
			}
		}

		// end

		return true;
	}

	@Override
	public boolean reActivateIt() {
		super.reActivateIt();
		//
		// ##################### Start: T20 ##################
		// Start Ayesha@28/05/2020
		/**
		 * Asad @ Sysnova 07 December, 2009 In case of Sales Order with discount, some
		 * discount lines may be created with line >= 9000000 Delete these lines. Else
		 * complete will calculate discount including discount!!
		 */
		if (isSOTrx()) {
			int deleted = deleteDiscountLines();
			log.warning("While Re-activating C_Order = " + getC_Order_ID() + ", deleted discount lines = " + deleted);
			System.out.println(
					"While Re-activating C_Order = " + getC_Order_ID() + ", deleted discount lines = " + deleted);
		}
		/** Discount line deletion END */
		// end Ayesha@28/05/2020
		// ##################### End: T20 ####################

		return true;
		//

	}

	// =======================Ayesha 13/06/2020
	/// added by shyamal for organic Fertilizer transport discount
	private static int PCatFertilizerFG_ID = 0;
	private static int ChargeTC_ID = 0;
	static {
		String SqlPCatFertilizerFG = "select M_Product_Category_ID from M_Product_Category where trim(name)='Fertilizer FG'";
		PCatFertilizerFG_ID = DB.getSQLValue(null, SqlPCatFertilizerFG);

		/// String SqlChargeTC="select c_charge_id from c_charge where trim(name) =
		/// 'Commission-Transport'";
		// ===commission rename to Discount @03Dec2023@
		// String SqlChargeTC="select c_charge_id from c_charge where trim(name) =
		/// 'Distributors Commission Transport-Fertilizer'";
		String SqlChargeTC = "select c_charge_id from c_charge where trim(name) = 'Trade Discount Transport-Fertilizer'";

		ChargeTC_ID = DB.getSQLValue(null, SqlChargeTC);
	}
	// end
	// =======================Ayesha 13/06/2020
	// ##################### Start: T20 ##################
	/** Discount HsahMap add by sysnova */
	private HashMap m_discountList = null;
	private int m_locator_id = 0; // 08 May 10
	boolean hasDiscount = false;
	// ##################### END: T20 ##################

	// ##################### Start: T20 ##################

	/**
	 * @author Rifat@ Sysnova
	 * @Date 10 sept 2014
	 * @Cause: This file is writing for send sms to customer when sales order is
	 *         completed. if customer's mobile number is found then only sent sms.
	 * @mail susbect: SMS of agent regarding credit feed delivery from
	 * 
	 */

	// private final String URL = "jdbc:postgresql://192.168.152.56:5432/adempiere";
	// //Rifat Pc
	// private final String URL =
	// "jdbc:postgresql://172.16.253.22:5433/sms_15nov2022";
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms"; // Gnokii Server

	public int sendConfirmationSMS(String sms_type) throws SQLException {

		String mobile_number = " ";
		String type = "SOC";
		MActivity activity = new MActivity(Env.getCtx(), getC_Activity_ID(), get_TrxName());
		BigDecimal getTotal = getGrandTotal().setScale(2, BigDecimal.ROUND_CEILING);

		StringBuffer sql1 = new StringBuffer("");
		sql1 = new StringBuffer("");
		sql1.append("SELECT bpl.Phone " + " FROM " + " C_BPartner_Location bpl " + " WHERE bpl.C_BPartner_ID="
				+ getC_BPartner_ID()
				+ " AND bpl.IsActive='Y' AND bpl.Phone IS NOT NULL AND bpl.Phone LIKE '+8801%' AND char_length(bpl.Phone) = 14 "
				+ " AND bpl.AD_Client_ID = " + getAD_Client_ID() + " order by C_BPartner_Location_ID desc");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql1.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				mobile_number = rs.getString(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql1.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (mobile_number.length() != 14) {
			return 0;
		}
		BigDecimal totalQty = Env.ZERO;
		String uomName = "";
		MOrderLine[] oLines = getLines(true, null);
		java.sql.Date DatePromised = null;
		BigDecimal priceActual = Env.ZERO;
		for (int i = 0; i < oLines.length; i++) {
			MOrderLine oLine = oLines[i];
			totalQty = totalQty.add(oLine.getQtyEntered());
			MUOM uom = new MUOM(Env.getCtx(), oLine.getC_UOM_ID(), get_TrxName());
			uomName = uom.getX12DE355();
			Timestamp Pdate = oLine.getDatePromised();
			priceActual = oLine.getPriceActual();
			DatePromised = new java.sql.Date(Pdate.getTime());
		}
		totalQty = totalQty.setScale(2, BigDecimal.ROUND_CEILING);
		// String sms_text="Thank you for your order("+getDocumentNo()+") of Tk.
		// "+getTotal+" for Kazi Farms "+activity.getName();
		// String sms_text="Thank you for your order("+getDocumentNo()+") of
		// "+totalQty+uomName+" "+activity.getName()+" @ Tk. "+getTotal+" from Kazi
		// Farms";
		// String sms_text= "PO NO " +getDocumentNo()+ ", Ordered Qty " +
		// totalQty.divide(new BigDecimal(1000))
		// + "MT, Per Kg TK " + priceActual + ", Latest Delivery Date " + DatePromised +
		// ", Location " +getM_Warehouse().getName();
		// ==========@16apr22
		String sms_text = "";
		// String sms_text= "MaizePO " +getDocumentNo()+ ", OrderQty " +
		// totalQty.divide(new BigDecimal(1000))
		// + " MT, "+ priceActual + " Tk/Kg, standard moisture 14%, Last Delivery Date "
		// + DatePromised + " at " +getM_Warehouse().getName();

		if (sms_type.equals("BID")) {
			sms_text = "MaizePO " + getDocumentNo() + ", OrderQty " + totalQty.divide(new BigDecimal(1000)) + " MT, "
					+ priceActual + " Tk/Kg, standard moisture 14%, Last Delivery Date " + DatePromised + " at "
					+ getM_Warehouse().getName();
		}

		else if (sms_type.equals("MaizePO")) {
			type = "MZPO";
			MBPartner bp = new MBPartner(Env.getCtx(), getC_BPartner_ID(), get_TrxName());
			java.sql.Date orderDate = new java.sql.Date(getDateOrdered().getTime());
			DateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy");

			/*
			 * sms_text ="Party Name:" +bp.getValue()+"-"+bp.getName()+
			 * ", Delivery Location:" + getM_Warehouse().getName()+ ", Order Date:" +
			 * orderDate + ", PO Number:" + getDocumentNo()+ ", QTY MT:" +
			 * totalQty.divide(new BigDecimal(1000))+ ", Rate :" + priceActual+
			 * ", Last delivery date:" +DatePromised +
			 * ", Moisture: Standard 15 % and acceptable up to 18 % (on basis of deduction)"
			 * ;
			 */
			/**
			 * Rifat added 16 April 2025 Mail: Update Moisture Parameters for Each Feed
			 * Mill, Warehouse, and Purchase Center the sms text in the system and found a
			 * fixed text for moisture standard, actually it is variable. It need to update
			 * from the moisture standard parameter for each feed mill/ WH /purchase
			 * center's moisture acceptable stand.
			 */
			String sql = " Select ts.smstext  from t_sms ts where ts.ad_org_id =" + getAD_Org_ID()
					+ " and ts.isactive ='Y' AND type='MaizePO'" + " and ts.validfrom <='" + getDateOrdered()
					+ "' order by ts.validfrom desc";
			String sms = DB.getSQLValueString(get_TrxName(), sql);
			System.out.println("" + sms);
			if (sms == null || sms.isEmpty()) {
				throw new AdempiereException(Msg.getMsg(getCtx(), "Error")
						+ " There is no active SMS text configured for this organization. Please contact the Accounts Department for assistance");
			}
			// rifat end 16 April 2025

			sms_text = "Your PO#" + getDocumentNo() + ", Partner:" + bp.getValue() + "-" + bp.getName()
					+ ", Delivery Location: " + getM_Warehouse().getName() + ", Order Date:"
					+ dateFormat.format(orderDate) + ", Product: Corn, QTY:" + totalQty.divide(new BigDecimal(1000))
					+ " MT, Rate: " + priceActual + ", Last delivery date:" + dateFormat.format(DatePromised)
					// +", Moisture: Standard 15% and acceptable up to 18 % (on basis of
					// deduction).";// rifat blocked 16 April 2025
					// +", Moisture: Standard "+sms+" (on basis of deduction).";// rifat added 16
					// April 2025// block 22 april 2025
					+ ", Moisture:Std " + sms + ".";// rifat added 22 April 2025
		}

		java.sql.Connection myRemote = java.sql.DriverManager.getConnection(URL, "adempiere", "adempiere");
		int table_ID = -1;
		int totalInsertno = -1;
		java.sql.Connection conn = null;
		java.sql.Statement st = null;
		try {
			String sql = "SELECT nextval('outbox_id_seq')";

			java.sql.Statement stmt = myRemote.createStatement();
			java.sql.ResultSet rset = stmt.executeQuery(sql);
			while (rset.next()) {
				table_ID = rset.getInt(1);
			}
			stmt = null;
			rset = null;
			if (myRemote != null) {
				st = myRemote.createStatement();
				sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\") " + "VALUES (" + table_ID
						+ ",'" + mobile_number + "','" + sms_text + "',TO_DATE('" + getDateAcct() + "','YYYY-MM-DD'),'"
						+ type + "')";
				if (st != null)
					totalInsertno = st.executeUpdate(sql);
			}
		} catch (Exception e) {
			// TODO: handle exception
		}

		return totalInsertno;
	}

	/**
	 * Code Add by sysnova to last
	 */
	/**
	 * Asad @ Sysnova 06 December, 2009 createDiscountLine If a product and selected
	 * business partner has discounts, then this method creates those discount
	 * line(s).
	 * 
	 * @return number of discount lines created
	 */
	private int createDiscountLine() {

		int createdLine = 0;
		HashMap hm1 = null;
		if (getDiscountCollection() != null) {
			// if discount already calculated, then just get it (Should found if
			// it is from zk )
			hm1 = getDiscountCollection();
		} else {
			// if discount not calculated, then calculate it (for adempiere
			// window)
			hm1 = KFGDiscounts(); // Adempiere screen is not calculating
									// discount
		}
		// if this time no discount found, then this SO does not have any
		// discount line
		if (hm1 == null) {
			return createdLine;
		}
		/*
		 * Delete ant Line >=900000
		 */

		// int delCount=deleteDiscountRecords();
		// System.out.println("delCount::"+delCount);
		/**
		 * 1. Discount in Quantity - A new SO Line will be created with zero price, qty
		 * = discount Q1. Which product-attribute will be given ? Ans. The same
		 * product_and attribute with max available in the stock. if one line can not
		 * full fill the discount amount, then another line with available quantity will
		 * be created. And so on.
		 * 
		 * 2. Discount in amount/percentage - A new Line will be created with a
		 * Charge_ID. UOM = Each. Set the Price(+ve). Set Qty = -ve (To make line total
		 * = -ve). This type of discount will always create single for same product. As
		 * it has nothing to do with the available qty. 3.The discount line no will
		 * start from 9000000. Expecting that no SO will have so much lines. So if line
		 * no (seqNo) >= 9000000, than it is a back end generated line.
		 * 
		 * 4. As the lines are created from the Header, so no need to sql update. Rather
		 * we can use the
		 * 
		 * 5. In case of Amount discount, how to decide (later) for which product this
		 * amount discount was given? 6. If Discount > Selling price then Block this
		 * discount
		 */

		/*
		 * Masud
		 * 
		 * @Completed order Case1: No Discount for products in the Line : hasdiscount =
		 * false and createdline=0 Case 2: Has discounts for different types of product
		 * : hasdiscount = true and createdline>0 Case 3: If first product has discount
		 * but consequitive products has no discount : hasdiscount = true and
		 * createdline=1 Case 4: If first product has no discount but consequitive
		 * products has discount : hasdiscount = true and createdline>0
		 * 
		 * 
		 * @Drafted Order: if(hasdiscount = true && createdline=0) Case 1: If there is
		 * discount(hasdicount=true), but no discount line created for the processing
		 * error(createdline=0)
		 */

		Iterator iterator = hm1.keySet().iterator();
		int discountLineNo = 9000000;

		// get the price list. without price list normal price is calculated
		int priceListID = Env.getContextAsInt(getCtx(), "M_PriceList_ID");
		while (iterator.hasNext()) {
			String key = (String) iterator.next();
			int M_Product_ID = Integer.parseInt(key); // 1 = M_Product_ID
			Vector v = (Vector) hm1.get(key);
			int M_Locator_ID = 0;
			BigDecimal virtualZero = new BigDecimal("0.00000000000000000000001");
			try {
				if (v.get(8) != null) {
					M_Locator_ID = Integer.parseInt((String) v.get(8)); // 8 =
																		// M_Locator_ID
				}
			} catch (Exception ex) {
				System.out.println("Locator Not Defined. " + ex.getMessage());
			}
			int M_Warehouse_ID = getM_Warehouse_ID();
			ArrayList soDiscounts = new ArrayList();
			Vector soDiscount_v = new Vector();
			BigDecimal discountPrice = null;
			BigDecimal orderedQty = null;
			BigDecimal discountQty = null;
			BigDecimal actualPrice = null;

			try {
				discountPrice = new BigDecimal((String) v.get(0));// 0 =
																	// discountPrice
																	// ?
				orderedQty = new BigDecimal((String) v.get(1)); // 1 =
																// orderedQty
				discountQty = new BigDecimal((String) v.get(3)); // 3 =
																	// discountQty
																	// ?

				// For discount table entry
				// There may be multiple discount schema for single product
				soDiscounts = (ArrayList) v.get(5);

				// calculate discount amount. It is a negative amount
				actualPrice = new BigDecimal((String) v.get(7)); // 7 =
																	// actual_price
			} catch (Exception ex) {
				System.out.println(ex.getMessage());
			}

			/**
			 * First check whether it is possible to give the discount for this product. If
			 * total Product in Storage (MINUS) QtyOrdered > Discount Qty then Discount is
			 * possible Else no discount is possible
			 */
			// Total in Storage-Ordered -> this should be > discount qty
			/**
			 * Rifat Block Date 01 April 2023 No Need to checck inventory during Discount
			 * Mail: Re: Fwd: Announcement Kazi Tilapia fish fry price & policy, 2023
			 *
			 * if (discountQty != null && discountQty.compareTo(Env.ZERO) > 0) { // 18 May
			 * 10 System.out .println("MOrder.java===createDiscountLine()==getLocatorID()::"
			 * + getLocatorID()); if (getLocatorID() != 0) { M_Locator_ID = getLocatorID();
			 * System.out.println("MOrder.java=====getLocatorID()!=0::" + M_Locator_ID); }
			 * else { if (M_Locator_ID <= 0) { // This Query is different from zk screen //
			 * If the locator is not defined, Take the locator ID // From the collection //
			 * ####################### Start T20 ##################### /// change MStorage
			 * to MStorageOnHand for matching adempiere to idempiere
			 * 
			 * M_Locator_ID = MStorageOnHand.getM_Locator_ID(M_Warehouse_ID, M_Product_ID,
			 * 0, discountQty, get_TrxName()); // ####################### END T20
			 * #####################
			 * 
			 * log .severe("M_Locator_ID is taken using MStorag9000000;e.getM_Locator_ID
			 * method not from zk. M_Locator_ID=" + M_Locator_ID); } } String sqlSelect = ""
			 * + "SELECT COALESCE(SUM((COALESCE( s.qtyonhand ,0)))-" //ayesha + " (SELECT
			 * SUM(QtyOrdered) AS QtyOrdered FROM C_OrderLine" + " WHERE IsActive = 'Y' AND
			 * AD_Client_ID=" + getAD_Client_ID() + " AND AD_Org_ID=" + getAD_Org_ID() + "
			 * AND C_Order_ID =" + getC_Order_ID() + " AND M_Product_ID =" + M_Product_ID +
			 * " GROUP BY C_Order_ID,M_Product_ID),0) AS QtyAvailable " //+ " FROM M_Storage
			 * s INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID) " //Ayesha + "
			 * FROM M_StorageOnHand s INNER JOIN M_Locator l ON
			 * (s.M_Locator_ID=l.M_Locator_ID) " + " INNER JOIN M_Product p ON
			 * (s.M_Product_ID=p.M_Product_ID) " + " LEFT OUTER JOIN M_AttributeSetInstance
			 * asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " + "
			 * WHERE s.IsActive = 'Y' AND s.AD_Client_ID=" + getAD_Client_ID() + " AND
			 * s.AD_Org_ID=" + getAD_Org_ID() + " AND s.M_Product_ID = " + M_Product_ID + "
			 * AND s.M_Locator_ID= " + M_Locator_ID + " AND (COALESCE(s.QtyOnHand ,0))!=0 "
			 * //Ayesha + " ORDER BY QtyAvailable DESC";
			 * 
			 * PreparedStatement pstmt = null; ResultSet rs = null; boolean
			 * discountImpossible = false; try { pstmt = DB.prepareStatement(sqlSelect,
			 * get_TrxName()); rs = pstmt.executeQuery(); while (rs.next()) { BigDecimal
			 * inStorage = rs.getBigDecimal(1); if (inStorage != Env.ZERO) { if
			 * (inStorage.compareTo(discountQty) < 0) discountImpossible = true; } } } catch
			 * (Exception e) { log.log(Level.SEVERE, sqlSelect, e); } finally { DB.close(rs,
			 * pstmt); rs = null; pstmt = null; } if (discountImpossible) return
			 * createdLine; } /** discountImpossible checked
			 */
			// */// Rifat End 01 April 2023

			BigDecimal singlePriceDiff = actualPrice.subtract(discountPrice);
			BigDecimal totalPriceDiscount = singlePriceDiff.multiply(orderedQty).negate();

			// If Discount > Selling price then Block this discount
			if (getGrandTotal().compareTo(totalPriceDiscount.abs()) < 0) {
				log.severe("Amount discount is greater than GrandTotal of sales order.");
				return createdLine;
			}

			// Header Save
			int m_salesdiscount_id = 0;
			X_m_salesdiscount x_m_salesdiscount = new X_m_salesdiscount(getCtx(), 0, get_TrxName());
			x_m_salesdiscount.setC_Order_ID(getC_Order_ID());
			x_m_salesdiscount.setM_Product_ID(M_Product_ID);
			x_m_salesdiscount.setbefore_amt(actualPrice);
			x_m_salesdiscount.setafter_amt(discountPrice);
			x_m_salesdiscount.settotalSalesQty(orderedQty);
			x_m_salesdiscount.setdiscountQty(discountQty);
			BigDecimal discountAmt = (actualPrice.subtract(discountPrice)).multiply(orderedQty); // 14 June 10
			x_m_salesdiscount.setDiscountAmt(discountAmt);// 14 June 10
			x_m_salesdiscount.setAD_Org_ID(getAD_Org_ID()); // 14 Jun 10
			if (!x_m_salesdiscount.save()) {
				log.severe("Could not save discount in the custom table.");
				throw new AdempiereException(Msg.getMsg(getCtx(), "Could not save discount in the custom table.")); // by
																													// ayesha

			} else {
				m_salesdiscount_id = x_m_salesdiscount.get_ID();
			}

			// Get each discount line for current product and insert into the
			// custom discount table for report purpose
			for (int j = 0; j < soDiscounts.size(); j++) {
				try {
					soDiscount_v = (Vector) soDiscounts.get(j);
				} catch (Exception ex) {
					System.out.println(ex.getMessage());
				}
				if (soDiscount_v != null && soDiscount_v.size() > 0) {
					String discountCatagory = (String) soDiscount_v.get(5);
					String discointOrigination = (String) soDiscount_v.get(6);
					int M_DiscountSchema_ID = 0;
					String bAmt = "0";
					String aAmt = "0";
					String bQty = "0";
					String aQty = "0";
					String mDiscountSchemaBreak_ID_str = "";
					int mDiscountSchemaBreak_ID = 0;
					BigDecimal disQty = Env.ZERO;
					BigDecimal priceDifference = Env.ZERO;
					String discountDesc = "";
					String ds_origination = "";

					String M_DiscountSchema_ID_str = (String) soDiscount_v.get(0);
					M_DiscountSchema_ID = Integer.parseInt(M_DiscountSchema_ID_str);
					// get before amt,after amt,before qty,after qty
					bAmt = (String) soDiscount_v.get(1);
					aAmt = (String) soDiscount_v.get(2);
					bQty = (String) soDiscount_v.get(3);
					aQty = (String) soDiscount_v.get(4);
					ds_origination = (String) soDiscount_v.get(6); // 25 Jan 10
					mDiscountSchemaBreak_ID_str = (String) soDiscount_v.get(8); // 24
																				// Jan
																				// 10
					mDiscountSchemaBreak_ID = Integer.parseInt(mDiscountSchemaBreak_ID_str);// 24 Jan 10
					disQty = (new BigDecimal(aQty)).subtract((new BigDecimal(bQty)));

					priceDifference = (new BigDecimal(bAmt)).subtract((new BigDecimal(aAmt)));

					if (discountCatagory.equals("VV") || discountCatagory.equals("QV") || discountCatagory.equals("CC") // by
																														// ayesha
																														// for
																														// cash
																														// commision
							|| discountCatagory.equals("V")) {
						if (priceDifference.compareTo(Env.ZERO) > 0) {
							if (m_salesdiscount_id > 0) {
								BigDecimal bigDecimal = Env.ZERO;
								BigDecimal totalSalesQty = Env.ZERO;
								MDiscountSchemaBreak mDiscountSchemaBreak = new MDiscountSchemaBreak(getCtx(),
										mDiscountSchemaBreak_ID, null);

								X_m_salesdiscountline x_m_salesdiscountLine = new X_m_salesdiscountline(getCtx(), 0,
										get_TrxName());
								x_m_salesdiscountLine.setC_Order_ID(getC_Order_ID());
								x_m_salesdiscountLine.setM_Product_ID(M_Product_ID);
								x_m_salesdiscountLine.setM_DiscountSchemaBreak_ID(mDiscountSchemaBreak_ID);
								x_m_salesdiscountLine
										.setM_DiscountSchemaBreak_CreatedDate(mDiscountSchemaBreak.getCreated());
								x_m_salesdiscountLine
										.setM_DiscountSchemaBreak_UpdatedDate(mDiscountSchemaBreak.getUpdated());
								x_m_salesdiscountLine.setm_salesdiscount_ID(m_salesdiscount_id);
								x_m_salesdiscountLine.setds_origination(ds_origination);
								x_m_salesdiscountLine.setAD_Org_ID(getAD_Org_ID()); // 14 Jun
																					// 10
								if (!x_m_salesdiscountLine.save()) {
									log.severe("Could not save discount line in the custom table.");
									throw new AdempiereException(
											Msg.getMsg(getCtx(), "Could not save discount in the custom table.")); // by
																													// ayesha

								}
							}
						} // discountCatagory if loop end
					} // if end
					else if (discountCatagory.equals("QQ") || discountCatagory.equals("VQ")) {
						if (disQty.compareTo(Env.ZERO) == 0) {
							continue;
						} else {
							if (m_salesdiscount_id > 0) {
								BigDecimal bigDecimal = Env.ZERO;
								BigDecimal totalSalesQty = Env.ZERO;
								MDiscountSchemaBreak mDiscountSchemaBreak = new MDiscountSchemaBreak(getCtx(),
										mDiscountSchemaBreak_ID, null);

								X_m_salesdiscountline x_m_salesdiscountLine = new X_m_salesdiscountline(getCtx(), 0,
										get_TrxName());
								x_m_salesdiscountLine.setC_Order_ID(getC_Order_ID());
								x_m_salesdiscountLine.setM_Product_ID(M_Product_ID);
								x_m_salesdiscountLine.setM_DiscountSchemaBreak_ID(mDiscountSchemaBreak_ID);
								x_m_salesdiscountLine
										.setM_DiscountSchemaBreak_CreatedDate(mDiscountSchemaBreak.getCreated());
								x_m_salesdiscountLine
										.setM_DiscountSchemaBreak_UpdatedDate(mDiscountSchemaBreak.getUpdated());
								x_m_salesdiscountLine.setm_salesdiscount_ID(m_salesdiscount_id);
								x_m_salesdiscountLine.setds_origination(ds_origination);
								x_m_salesdiscountLine.setAD_Org_ID(getAD_Org_ID()); // 14 Jun
																					// 10
								if (!x_m_salesdiscountLine.save()) {
									log.severe("Could not save discount line in the custom table.");
									throw new AdempiereException(
											Msg.getMsg(getCtx(), "Could not save discount in the custom table.")); // by
																													// ayesha

								}
							}
						}
					} // else if end
				} // if soDiscount_v end
			} // for soDiscounts.size() end

			// Now create MOrderLine. One DiscountQty may cause multiple
			// discount line if the quantity is not available in single
			// attribute
			// But the amount discount will always create a single line for a
			// single product.

			if (discountQty.signum() <= 0 && totalPriceDiscount.signum() >= 0) {
				// log.severe("No Discount is defined");
				System.out.println("No Discount is defined for :" + M_Product_ID + "" + " Product");
				hasDiscount = false;
				// return createdLine;
			} else {
				hasDiscount = true;
			}

			// In case of quantity discount, give free quantity
			/**
			 * Rifat Block Date 01 April 2023 No Need to checck inventory during Discount
			 * Mail: Re: Fwd: Announcement Kazi Tilapia fish fry price & policy, 2023
			 *
			 * if (discountQty.signum() > 0) { // 18 May 10 System.out
			 * .println("MOrder.java==createDiscountLine()===getLocatorID()::" +
			 * getLocatorID()); if (getLocatorID() != 0) { M_Locator_ID = getLocatorID();
			 * System.out.println("MOrder.java=====getLocatorID()!=0::" + M_Locator_ID); }
			 * else { if (M_Locator_ID <= 0) { // if the locator not found in the
			 * collection, then try // to find it, But how to handle the attribute set //
			 * instance ??? if (M_Locator_ID <= 0) { // This Query is different from zk
			 * screen // If the locator is not defined, Take the locator // ID From the
			 * collection // ####################### Start T20 ##################### ///
			 * change MStorage to MStorageOnHand for matching adempiere to idempiere
			 * M_Locator_ID = MStorageOnHand.getM_Locator_ID( // ####################### END
			 * T20 ##################### M_Warehouse_ID, M_Product_ID, 0, discountQty,
			 * get_TrxName()); log .severe("M_Locator_ID is taken using
			 * MStorage.getM_Locator_ID method not from zk. M_Locator_ID=" + M_Locator_ID);
			 * } } } String sql = "SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID, " +
			 * "(COALESCE(s.qtyonhand ,0))-ol.QtyOrdered AS Remaining " //+ "FROM M_Storage
			 * s " //Ayesha + "FROM M_StorageOnHand s " + "INNER JOIN M_Locator l ON
			 * (s.M_Locator_ID=l.M_Locator_ID) " + "INNER JOIN M_Product p ON
			 * (s.M_Product_ID=p.M_Product_ID) " + "LEFT OUTER JOIN M_AttributeSetInstance
			 * asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " + "JOIN
			 * C_OrderLine ol ON (s.M_Product_ID = ol.M_Product_ID AND
			 * s.M_AttributeSetInstance_ID = ol.M_AttributeSetInstance_ID) " + "WHERE " +
			 * "s.AD_Org_ID=" + getAD_Org_ID() + " AND s.M_Product_ID = " + M_Product_ID + "
			 * AND s.M_Locator_ID= " + M_Locator_ID + " AND s.AD_Client_ID=" +
			 * getAD_Client_ID() + " AND (coalesce(s.qtyonhand ,0))!=0 " //Ayesha + " AND
			 * ol.C_Order_ID = " + getC_Order_ID() + " AND (coalesce(
			 * s.qtyonhand,0))-ol.QtyOrdered > 0 " //Ayesha + "ORDER BY Remaining DESC";
			 * PreparedStatement pstmt = null; ResultSet rs = null; try { pstmt =
			 * DB.prepareStatement(sql, get_TrxName()); rs = pstmt.executeQuery(); while
			 * (rs.next()) { if (discountQty.signum() <= 0) // less equal-> discount //
			 * amount is given. break; int d_M_Product_ID = rs.getInt("M_Product_ID"); // d_
			 * = // discount_Product_ID int d_M_AttributeSetInstance_ID = rs
			 * .getInt("M_AttributeSetInstance_ID"); BigDecimal d_discountableQty =
			 * rs.getBigDecimal(3); // available // Qty // that // can // be // given // as
			 * // discount
			 * 
			 * BigDecimal d_Qty = Env.ZERO; if (d_discountableQty.compareTo(discountQty) >=
			 * 0) // greater // / // equal { // Full Qty from this attribute d_Qty =
			 * discountQty; } else if (d_discountableQty.compareTo(discountQty) < 0) // less
			 * { // Partial Qty from this attribute d_Qty = d_discountableQty; }
			 * 
			 * MOrderLine oLine = new MOrderLine(getCtx(), 0, get_TrxName());
			 * 
			 * oLine.setC_Order_ID(getC_Order_ID()); oLine.setLine(discountLineNo);
			 * oLine.setC_BPartner_ID(getC_BPartner_ID()); oLine
			 * .setC_BPartner_Location_ID(getC_BPartner_Location_ID());
			 * oLine.setDateOrdered(getDateOrdered());
			 * oLine.setDatePromised(getDatePromised());
			 * oLine.setM_Product_ID(d_M_Product_ID);
			 * oLine.setM_Warehouse_ID(getM_Warehouse_ID()); oLine.setC_UOM_ID(100);// Each
			 * oLine.setQty(d_Qty);
			 * 
			 * oLine.setC_Currency_ID(getC_Currency_ID());
			 * oLine.setDiscount(Env.ONEHUNDRED);
			 * 
			 * oLine.setC_Tax_ID(104); // Tax = Standard oLine
			 * .setM_AttributeSetInstance_ID(d_M_AttributeSetInstance_ID);
			 * 
			 * oLine.setPrice(virtualZero);
			 * 
			 * oLine.setPriceCost(Env.ZERO); oLine.setQtyLostSales(Env.ZERO);
			 * oLine.setRRAmt(Env.ZERO); oLine.setDescription("Qty Discount For
			 * M_Product_ID=" + M_Product_ID); oLine.setAD_Org_ID(getAD_Org_ID()); // 21 Jan
			 * 10 if (!oLine.save()) { log.severe("Could not save discount line"); throw new
			 * AdempiereException(Msg.getMsg(getCtx(), "Could not save discount line") );
			 * //by ayesha
			 * 
			 * } else { discountLineNo += 10; discountQty = discountQty.subtract(oLine
			 * .getQtyEntered()); createdLine += 1; } }
			 * 
			 * } catch (Exception e) { log.log(Level.SEVERE, sql, e); } finally {
			 * DB.close(rs, pstmt); rs = null; pstmt = null; }// attempt to give discount
			 * from selling attribute END
			 * 
			 * if (discountQty.signum() > 0) // positive { // Attempt 2: try to give the
			 * discount from the non selling // attribute sql = "SELECT
			 * s.M_Product_ID,s.M_AttributeSetInstance_ID," + "(coalesce( s.qtyonhand ,0))
			 * AS QtyAvailable " //+ "FROM M_Storage s " //Ayesha + "FROM M_StorageOnHand s
			 * " + "INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID) " + "INNER
			 * JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID) " + "LEFT OUTER JOIN
			 * M_AttributeSetInstance asi ON
			 * (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " + "WHERE " +
			 * "s.AD_Org_ID=" + getAD_Org_ID() + " AND s.M_Product_ID = " + M_Product_ID + "
			 * AND s.M_Locator_ID= " + M_Locator_ID + " AND s.AD_Client_ID= " +
			 * getAD_Client_ID() + " AND (coalesce( s.qtyonhand ,0))!=0 " //Ayesha + "AND
			 * s.M_AttributeSetInstance_ID NOT IN " + "(SELECT M_AttributeSetInstance_ID " +
			 * "FROM C_OrderLine " + "WHERE C_Order_ID =" + getC_Order_ID() + " AND
			 * M_Product_ID = s.M_Product_ID) " + "ORDER BY QtyAvailable DESC"; pstmt =
			 * null; rs = null; try { pstmt = DB.prepareStatement(sql, get_TrxName()); rs =
			 * pstmt.executeQuery(); while (rs.next()) { if (discountQty.compareTo(Env.ZERO)
			 * <= 0) // less // equal break; int d_M_Product_ID = rs.getInt("M_Product_ID");
			 * int d_M_AttributeSetInstance_ID = rs .getInt("M_AttributeSetInstance_ID");
			 * BigDecimal d_discountableQty = rs.getBigDecimal(3); BigDecimal d_Qty =
			 * Env.ZERO; if (d_discountableQty.compareTo(discountQty) >= 0) // greater // /
			 * // equal { // Full Qty from this attribute d_Qty = discountQty; } else if
			 * (d_discountableQty.compareTo(discountQty) < 0) // less { // Partial Qty from
			 * this attribute d_Qty = d_discountableQty; }
			 * 
			 * MOrderLine oLine = new MOrderLine(getCtx(), 0, get_TrxName());
			 * 
			 * oLine.setC_Order_ID(getC_Order_ID()); oLine.setLine(discountLineNo);
			 * oLine.setC_BPartner_ID(getC_BPartner_ID()); oLine
			 * .setC_BPartner_Location_ID(getC_BPartner_Location_ID());
			 * oLine.setDateOrdered(getDateOrdered());
			 * oLine.setDatePromised(getDatePromised());
			 * oLine.setM_Product_ID(d_M_Product_ID);
			 * oLine.setM_Warehouse_ID(getM_Warehouse_ID()); oLine.setC_UOM_ID(100);// Each
			 * oLine.setQty(d_Qty);
			 * 
			 * oLine.setC_Currency_ID(getC_Currency_ID());
			 * 
			 * oLine.setDiscount(Env.ONEHUNDRED);
			 * 
			 * oLine.setC_Tax_ID(104); // Tax = Standard oLine
			 * .setM_AttributeSetInstance_ID(d_M_AttributeSetInstance_ID);
			 * 
			 * oLine.setPrice(virtualZero);
			 * 
			 * oLine.setPriceCost(Env.ZERO); oLine.setQtyLostSales(Env.ZERO);
			 * oLine.setRRAmt(Env.ZERO); oLine .setDescription("Qty Discount For
			 * M_Product_ID=" + M_Product_ID); oLine.setAD_Org_ID(getAD_Org_ID()); // 21 Jan
			 * 10 if (!oLine.save()) { log.severe("Could not save discount line"); throw new
			 * AdempiereException(Msg.getMsg(getCtx(), "Could not save discount line") );
			 * //by ayesha } else { discountLineNo += 10; discountQty =
			 * discountQty.subtract(oLine .getQtyEntered()); createdLine += 1; }
			 * 
			 * }
			 * 
			 * } catch (Exception e) { log.log(Level.SEVERE, sql, e); } finally {
			 * DB.close(rs, pstmt); rs = null; pstmt = null; } }// 2nd attempt to give
			 * discount from non selling attribute END
			 * 
			 * }// if discountQty.signum() > 0 END
			 */// Rifat End 01 April 2023
			/**
			 * Rifat Added Date 01 April 2023 No Need to checck inventory during Discount
			 * Mail: Re: Fwd: Announcement Kazi Tilapia fish fry price & policy, 2023
			 */
			if (discountQty.signum() > 0) {

				MOrderLine oLine = new MOrderLine(getCtx(), 0, get_TrxName());

				oLine.setC_Order_ID(getC_Order_ID());
				oLine.setLine(discountLineNo);
				oLine.setC_BPartner_ID(getC_BPartner_ID());
				oLine.setC_BPartner_Location_ID(getC_BPartner_Location_ID());
				oLine.setDateOrdered(getDateOrdered());
				oLine.setDatePromised(getDatePromised());
				oLine.setM_Product_ID(M_Product_ID);
				oLine.setM_Warehouse_ID(getM_Warehouse_ID());
				oLine.setC_UOM_ID(100);// Each
				oLine.setQty(discountQty.setScale(0, BigDecimal.ROUND_HALF_UP));

				oLine.setC_Currency_ID(getC_Currency_ID());
				oLine.setDiscount(Env.ONEHUNDRED);

				//oLine.setC_Tax_ID(104); // Tax = Standard
				oLine.setC_Tax_ID(getTax_ID());
				// oLine.setM_AttributeSetInstance_ID(d_M_AttributeSetInstance_ID);

				oLine.setPrice(virtualZero);

				oLine.setPriceCost(Env.ZERO);
				oLine.setQtyLostSales(Env.ZERO);
				oLine.setRRAmt(Env.ZERO);
				oLine.setDescription("Qty Discount For M_Product_ID=" + M_Product_ID);
				oLine.setAD_Org_ID(getAD_Org_ID()); // 21 Jan 10
				if (!oLine.save()) {
					log.severe("Could not save discount line");
					throw new AdempiereException(Msg.getMsg(getCtx(), "Could not save discount line")); // by ayesha

				} else {
					discountLineNo += 10;
					discountQty = discountQty.subtract(oLine.getQtyEntered());
					createdLine += 1;
				}
			} // rifat end 01 APril 2023
			if (totalPriceDiscount.signum() < 0) {
				/**
				 * Create a new MOrderLine with a charge ID to give the amount discount Amount
				 * discount. Give a charge Id and amount
				 */
				// ************Added by priyanka,Dec22***************//
				System.out.println(actualPrice);
				Vector soDiscount_u = new Vector();
				soDiscount_u = null;
				BigDecimal disAmt = Env.ZERO;
				for (int j = 0; j < soDiscounts.size(); j++) {
					soDiscount_u = (Vector) soDiscounts.get(j);

					// =========== Added by Priyanka to get charge ID from Discount Schema ======
					String M_DiscountSchema_ID_str = (String) soDiscount_u.get(0);
					int M_DiscountSchema_ID = Integer.parseInt(M_DiscountSchema_ID_str);
					MDiscountSchemaExt mDiscountSchema = new MDiscountSchemaExt(getCtx(), M_DiscountSchema_ID, get_TrxName());

					// ================End

					/**
					 * Added by shyamal on 23-10-2018: When Product Category FertilizerFG and
					 * Shipper(Transport) is own by KFG Then Transport commission will not create
					 * 
					 */

					X_C_Order ord = new X_C_Order(Env.getCtx(), getC_Order_ID(), get_TrxName());
					X_M_Product prod = new X_M_Product(Env.getCtx(), M_Product_ID, get_TrxName());
					// ===================================Ayesha 13/6/2020
					String shipper = ord.getM_Shipper().getName();
					if (shipper == null)
						shipper = "Others";

					if (!shipper.equals("Others") && mDiscountSchema.getC_Charge_ID() == ChargeTC_ID
							&& prod.getM_Product_Category_ID() == PCatFertilizerFG_ID)
						continue;

					// end shyamal

					// =========== by ayesha @13sept22
					// mDiscountSchema.getM_DiscountType() != null &&
					// mDiscountSchema.getM_DiscountType().getName().startsWith("Cash Commission")
					if (mDiscountSchema.getM_DiscountType_ID() > 0 && mDiscountSchema.getM_DiscountType() != null
							&& mDiscountSchema.getM_DiscountType().getName().startsWith("Cash Commission")) {

						String treadTerms = getTreadTerms(getC_BPartner_ID(), getC_Activity_ID());
						// @22mar2023
						/*
						 * if(treadTerms != null && treadTerms.toLowerCase().equals("cash")) {
						 * System.out.println("treadTerms "+treadTerms); } else continue;
						 */
						// if( treadTerms != null && treadTerms.toLowerCase().equals("credit")) {

						MBPartnerExt bp = new MBPartnerExt(Env.getCtx(), getC_BPartner_ID(), get_TrxName());

						if ((treadTerms != null && treadTerms.toLowerCase().equals("credit"))
								|| bp.IsCommissionHeldUp()) {
							System.out.println("treadTerms " + treadTerms);
							continue;
						}
					}

					// end

					// ===================================Ayesha 13/6/2020
					System.out.println(soDiscount_u);
					String a = (String) soDiscount_u.get(1);
					String b = (String) soDiscount_u.get(2);
					BigDecimal bAmt = new BigDecimal(a);
					BigDecimal aAmt = new BigDecimal(b);

					if (j == 0) {
						disAmt = (actualPrice.subtract(aAmt)).multiply(orderedQty).negate();
					} else {
						disAmt = (bAmt.subtract(aAmt)).multiply(orderedQty).negate();
					}

					// ======by ayesha
					if (disAmt.abs().compareTo(Env.ZERO) != 1)
						continue;
					// end

					MOrderLine oLine = new MOrderLine(getCtx(), 0, get_TrxName());

					oLine.setC_Order_ID(getC_Order_ID());
					oLine.setLine(discountLineNo);
					oLine.setC_BPartner_ID(getC_BPartner_ID());
					oLine.setC_BPartner_Location_ID(getC_BPartner_Location_ID());
					oLine.setDateOrdered(getDateOrdered());
					oLine.setDatePromised(getDatePromised());
					oLine.setM_Warehouse_ID(getM_Warehouse_ID());
					oLine.setC_UOM_ID(100);// Each

					oLine.setQtyEntered(Env.ONE);
					oLine.setQtyOrdered(Env.ONE);
					oLine.setC_Currency_ID(getC_Currency_ID());

					oLine.setDiscount(Env.ONEHUNDRED);

					// oLine.setC_Charge_ID(1000066); // C_Charge_ID =
					// "Shipping Expenses"

					// ===Changed by Priyanka to take Charge from Discount Schema C_Charge_ID =
					// 1000780
					// "Shipping Expenses"
					System.out.print("------------------");
					System.out.println(mDiscountSchema.getC_Charge_ID());
					oLine.setC_Charge_ID(mDiscountSchema.getC_Charge_ID());

					// ======end=========//
					oLine.setC_Tax_ID(getTax_ID()); // Tax = Standard
					oLine.setM_AttributeSetInstance_ID(0);

					/**
					 * Date 24 12 2018 Rifat Block for reduce discount
					 *
					 * oLine.setPriceEntered(disAmt); oLine.setPriceActual(disAmt);
					 */
					// Rifat Added Rifat Block for reduce discount
					MBPartner sobp = new MBPartner(getCtx(), getC_BPartner_ID(), get_TrxName());
					// BigDecimal flatdis= sobp.getFlatDiscount(); //blocked by shusmita on
					// 24-02-2019

					// ================Added by Shusmita on 24-02-2019
					BigDecimal flatdis = Env.ZERO;

					// Broiler feed
					if (prod.getM_Product_Category_ID() == 1000002 || prod.getM_Product_Category_ID() == 1000003
							|| prod.getM_Product_Category_ID() == 1000194) {
						// flatdis=sobp.getPercent1(); // rifat blocked. take this value from
						// T_DiscountHeldUpline
						flatdis = getHeldUpAmount(getC_BPartner_ID(), "Broiler", mDiscountSchema.get_ID());// rifat
																											// Added
					}

					// Layer Feed
					if (prod.getM_Product_Category_ID() == 1000099 || prod.getM_Product_Category_ID() == 1000193) {
						// flatdis=sobp.getPercent2();// rifat blocked. take this value from
						// T_DiscountHeldUpline
						flatdis = getHeldUpAmount(getC_BPartner_ID(), "Layer", mDiscountSchema.get_ID());// rifat Added
					}

					// Fish Feed
					if (prod.getM_Product_Category_ID() == 1000199 || prod.getM_Product_Category_ID() == 1000225
							|| prod.getM_Product_Category_ID() == 1001065) // ===Added by Shusmita on 2023-08-13 Fish
																			// Feed (Floating - Oil Coated)
					{
						// flatdis=sobp.getPercent3();// rifat blocked. take this value from
						// T_DiscountHeldUpline
						flatdis = getHeldUpAmount(getC_BPartner_ID(), "Fish", mDiscountSchema.get_ID());// rifat Added
					}
					// Cattle Feed // rifat add
					if (prod.getM_Product_Category_ID() == 1000948) {
						flatdis = getHeldUpAmount(getC_BPartner_ID(), "Cattle", mDiscountSchema.get_ID());// rifat Added
					}

					// ===========End by shusmita
					Boolean isHeldup = false;
					BigDecimal heldupAmt = Env.ZERO;
					// if(M_DiscountSchema_ID==1000077 && flatdis.signum()==1){//Commercial Broiler
					// Feed_General Discount// blocked rifat for request by shohorab vai
					// if(mDiscountSchema.getName().startsWith("General Discount") &&
					// flatdis.signum()==1){
					if (mDiscountSchema.getM_DiscountType_ID() > 0
							&& mDiscountSchema.getM_DiscountType().getName().startsWith("General Discount")
							&& flatdis.signum() == 1) {
						String DiscountSchemaBreak_ID_str = (String) soDiscount_u.get(8);
						int DiscountSchemaBreak_ID = Integer.parseInt(DiscountSchemaBreak_ID_str);
						MDiscountSchemaBreak br = new MDiscountSchemaBreak(getCtx(), DiscountSchemaBreak_ID,
								get_TrxName());
						BigDecimal BreakDiscount = br.getBreakDiscount();
						if (BreakDiscount.signum() == 1) {
							BigDecimal heldUPAmt = (disAmt.multiply(flatdis)).divide(BreakDiscount, 6,
									BigDecimal.ROUND_HALF_UP);

							if (heldUPAmt != null && (heldUPAmt.abs()).compareTo(disAmt.abs()) == 1) {
								throw new AdempiereException(
										Msg.getMsg(getCtx(), "Held Up amount greater than Disocunt amount"));
							}

							BigDecimal disAmtnow = (disAmt.subtract(heldUPAmt)).setScale(2, BigDecimal.ROUND_HALF_UP);
							/**
							 * Rifat blocked for helpup amt create new line Date 22 Mar 2021
							 *
							 * oLine.setPriceEntered(disAmtnow); oLine.setPriceActual(disAmtnow);
							 * oLine.setLineNetAmt(disAmtnow);
							 */
							oLine.setPriceEntered(disAmtnow);
							oLine.setPriceActual(disAmtnow);
							oLine.setLineNetAmt(disAmtnow);
							oLine.setPriceList(disAmtnow);
							if (disAmtnow.compareTo(disAmt) != 0) {
								isHeldup = true;
								// heldupAmt=disAmtnow.subtract(disAmt);
								heldupAmt = heldUPAmt;
							}
						} else {
							disAmt = disAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
							oLine.setPriceEntered(disAmt);
							oLine.setPriceActual(disAmt);
							oLine.setLineNetAmt(disAmt);
						}
					}
					/**
					 * Rifat added for helpup amt create new line Date 22 Mar 2021
					 */
					// else if(mDiscountSchema.getName().startsWith("Transport commission") &&
					// flatdis.signum()==1){
					else if (mDiscountSchema.getM_DiscountType_ID() > 0
							&& mDiscountSchema.getM_DiscountType().getName().startsWith("Transport Discount")
							&& flatdis.signum() == 1) {

						C_BP_FlatDiscounts cBP_FlatDiscounts = new C_BP_FlatDiscounts(Env.getCtx(), null, null);
						// cBP_FlatDiscounts.loadFlatDiscounts(getC_BPartner_ID(), getM_Warehouse_ID());
						// // rifat block for add valid from field in cBP_FlatDiscounts table
						cBP_FlatDiscounts.loadFlatDiscounts(getC_BPartner_ID(), getM_Warehouse_ID(), getDateOrdered());// Rifat
																														// added
																														// 07-01-2023

						// BigDecimal HeldUpDiscount=cBP_FlatDiscounts.getHeldUpPercent();
						BigDecimal FlatDiscount = cBP_FlatDiscounts.getFlatDiscount();
						if (flatdis.signum() == 1) {
							// BigDecimal heldUPAmt=(disAmt.multiply(flatdis)).divide(FlatDiscount, 6,
							// BigDecimal.ROUND_HALF_UP);
							// BigDecimal disAmtnow=(disAmt.subtract(heldUPAmt)).setScale(2,
							// BigDecimal.ROUND_HALF_UP);
							BigDecimal heldUPAmt = (disAmt.multiply(flatdis)).divide(Env.ONEHUNDRED, 6,
									BigDecimal.ROUND_HALF_UP);

							if (heldUPAmt != null && (heldUPAmt.abs()).compareTo(disAmt.abs()) == 1) {
								throw new AdempiereException(
										Msg.getMsg(getCtx(), "Held Up amount greater than Disocunt amount"));
							}

							// BigDecimal disAmtnow=disAmt;
							BigDecimal disAmtnow = (disAmt.subtract(heldUPAmt)).setScale(2, BigDecimal.ROUND_HALF_UP);

							if (heldUPAmt.signum() == -1) {
								isHeldup = true;
								// heldupAmt=disAmtnow.subtract(disAmt).setScale(2, BigDecimal.ROUND_HALF_UP);
								heldupAmt = heldUPAmt;
							}
							oLine.setPriceEntered(disAmtnow);
							oLine.setPriceActual(disAmtnow);
							oLine.setLineNetAmt(disAmtnow);
							oLine.setPriceList(disAmtnow);
						} else {
							disAmt = disAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
							oLine.setPriceEntered(disAmt);
							oLine.setPriceActual(disAmt);
							oLine.setLineNetAmt(disAmt);
							oLine.setPriceList(disAmt);
						}
					} // rifat end 22 Mar 2021
					else {
						disAmt = disAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
						oLine.setPriceEntered(disAmt);
						oLine.setPriceActual(disAmt);
						oLine.setLineNetAmt(disAmt);
					}

					// Rifat end

					oLine.setPriceCost(Env.ZERO);
					oLine.setQtyLostSales(Env.ZERO);
					oLine.setRRAmt(Env.ZERO);
					/* ADD Discount Schema ID */
					oLine.set_ValueOfColumn("M_DiscountSchema_ID", M_DiscountSchema_ID); //oLine.setM_DiscountSchema_ID(M_DiscountSchema_ID);
					oLine.setDescription("Amount Discount For M_Product_ID=" + M_Product_ID + "\n"
							+ (String) soDiscount_u.get(7) + "," + M_DiscountSchema_ID);// do not change this
																						// Line"Amount Discount For
																						// M_Product_ID="
					// oLine.setLineNetAmt(disAmt);//Rifat Block for reduce discount
					oLine.setAD_Org_ID(getAD_Org_ID()); // 21 Jan 10
					oLine.setUser2_ID(M_Product_ID);// rifat 22 march 2021
					if (!oLine.save()) {
						log.severe("Could not save discount Amount line ");
						throw new AdempiereException(Msg.getMsg(getCtx(), "Could not save discount line")); // by ayesha
					} else {
						discountLineNo += 10;
						createdLine += 1;

						boolean isheldupLinesaved = false; // by ayesha

						if (isHeldup && heldupAmt.signum() != 0) {
							if (mDiscountSchema.get_ValueAsInt("HeldUpCharge_ID") < 1) {
								log.severe("Could not found HelpUpCharge for DiscountSchema: "
										+ mDiscountSchema.getName());
								throw new AdempiereException(
										Msg.getMsg(getCtx(), "Could not found HelpUpCharge for DiscountSchema: "
												+ mDiscountSchema.getName())); // by ayesha

							}
							MOrderLine oLineHeldup = new MOrderLine(getCtx(), 0, get_TrxName());
							oLineHeldup.setC_Order_ID(getC_Order_ID());
							oLineHeldup.setLine(discountLineNo);
							oLineHeldup.setC_BPartner_ID(getC_BPartner_ID());
							oLineHeldup.setC_BPartner_Location_ID(getC_BPartner_Location_ID());
							oLineHeldup.setDateOrdered(getDateOrdered());
							oLineHeldup.setDatePromised(getDatePromised());
							oLineHeldup.setM_Warehouse_ID(getM_Warehouse_ID());
							oLineHeldup.setC_UOM_ID(100);// Each
							oLineHeldup.setQtyEntered(Env.ONE);
							oLineHeldup.setQtyOrdered(Env.ONE);
							oLineHeldup.setC_Currency_ID(getC_Currency_ID());
							oLineHeldup.setDiscount(Env.ONEHUNDRED);
							oLineHeldup.setC_Charge_ID(mDiscountSchema.get_ValueAsInt("HeldUpCharge_ID"));
							oLineHeldup.setPriceList(heldupAmt.setScale(2, BigDecimal.ROUND_HALF_UP));
							oLineHeldup.setPriceEntered(heldupAmt.setScale(2, BigDecimal.ROUND_HALF_UP));
							oLineHeldup.setPriceActual(heldupAmt.setScale(2, BigDecimal.ROUND_HALF_UP));
							oLineHeldup.setLineNetAmt(heldupAmt.setScale(2, BigDecimal.ROUND_HALF_UP));
							oLineHeldup.setPriceCost(Env.ZERO);
							oLineHeldup.setQtyLostSales(Env.ZERO);
							oLineHeldup.setRRAmt(Env.ZERO);
							//oLineHeldup.setM_DiscountSchema_ID(M_DiscountSchema_ID);
							oLineHeldup.set_ValueOfColumn("M_DiscountSchema_ID", M_DiscountSchema_ID);
							oLineHeldup.setDescription("Amount Discount For M_Product_ID=" + M_Product_ID + "\n"
									+ (String) soDiscount_u.get(7) + "," + M_DiscountSchema_ID);// do not change this
																								// Line"Amount Discount
																								// For M_Product_ID="
							oLineHeldup.setAD_Org_ID(getAD_Org_ID()); // 21 Jan 10
							oLineHeldup.setUser2_ID(M_Product_ID);
							if (!oLineHeldup.save()) {
								log.severe("Could not save Heldup discount Amount line ");
								throw new AdempiereException(
										Msg.getMsg(getCtx(), "Could not save Heldup discount line")); // by ayesha
							} else {
								discountLineNo += 10;
								createdLine += 1;

								isheldupLinesaved = true; // by ayesha
							}

							//////////////////// HELDUP PAYABLE//////////////////////
							heldupAmt = heldupAmt.negate();
							if (mDiscountSchema.get_ValueAsInt("HeldUpPayableCharge_ID") < 1) {
								log.severe("Could not found HelpUpCharge for DiscountSchema: "
										+ mDiscountSchema.getName());
								throw new AdempiereException(
										Msg.getMsg(getCtx(), "Could not found HelpUpCharge for DiscountSchema: "
												+ mDiscountSchema.getName())); // by ayesha

							}

							if (isheldupLinesaved) { // by ayesha
								MOrderLine oLineHeldupPayable = new MOrderLine(getCtx(), 0, get_TrxName());
								oLineHeldupPayable.setC_Order_ID(getC_Order_ID());
								oLineHeldupPayable.setLine(discountLineNo);
								oLineHeldupPayable.setC_BPartner_ID(getC_BPartner_ID());
								oLineHeldupPayable.setC_BPartner_Location_ID(getC_BPartner_Location_ID());
								oLineHeldupPayable.setDateOrdered(getDateOrdered());
								oLineHeldupPayable.setDatePromised(getDatePromised());
								oLineHeldupPayable.setM_Warehouse_ID(getM_Warehouse_ID());
								oLineHeldupPayable.setC_UOM_ID(100);// Each
								oLineHeldupPayable.setQtyEntered(Env.ONE);
								oLineHeldupPayable.setQtyOrdered(Env.ONE);
								oLineHeldupPayable.setC_Currency_ID(getC_Currency_ID());
								oLineHeldupPayable.setDiscount(Env.ONEHUNDRED);
								oLineHeldupPayable.setC_Charge_ID(mDiscountSchema.get_ValueAsInt("HeldUpPayableCharge_ID"));
								oLineHeldupPayable.setPriceList(heldupAmt.setScale(2, BigDecimal.ROUND_HALF_UP));
								oLineHeldupPayable.setPriceEntered(heldupAmt.setScale(2, BigDecimal.ROUND_HALF_UP));
								oLineHeldupPayable.setPriceActual(heldupAmt.setScale(2, BigDecimal.ROUND_HALF_UP));
								oLineHeldupPayable.setLineNetAmt(heldupAmt.setScale(2, BigDecimal.ROUND_HALF_UP));
								oLineHeldupPayable.setPriceCost(Env.ZERO);
								oLineHeldupPayable.setQtyLostSales(Env.ZERO);
								oLineHeldupPayable.setRRAmt(Env.ZERO);
								//oLineHeldupPayable.setM_DiscountSchema_ID(M_DiscountSchema_ID);								
								oLineHeldupPayable.set_ValueOfColumn("M_DiscountSchema_ID", M_DiscountSchema_ID);
								
								oLineHeldupPayable.setDescription("Amount Discount For M_Product_ID=" + M_Product_ID
										+ "\n" + (String) soDiscount_u.get(7) + "," + M_DiscountSchema_ID);// do not
																											// change
																											// this
																											// Line"Amount
																											// Discount
																											// For
																											// M_Product_ID="
								oLineHeldupPayable.setAD_Org_ID(getAD_Org_ID()); // 21 Jan 10
								oLineHeldupPayable.setUser2_ID(M_Product_ID);
								if (!oLineHeldupPayable.save()) {
									log.severe("Could not save Heldup discount Amount line ");
									throw new AdempiereException(
											Msg.getMsg(getCtx(), "Could not save Heldup discount line")); // by ayesha

								} else {
									discountLineNo += 10;
									createdLine += 1;
								}
							}

						}
					}
				}
				// End,Priyanka
			} // if amount discount

		} // while (loop for each product entry)

		/**
		 * Rifat Added Discount Quantity/Quantity If any customer purchase 10 tonnes
		 * (10000 kgs) premium feed at a time then he will get 5 bags (125 kgs) free,
		 * but if customer purchase 9 tonnes(9000 kgs) feed will get 4 bags (100 kgs)
		 * free.) Mail: Premium Quality Fish Feed Launching (ERP Implementation) Date 02
		 * Dec 2023
		 */
		KfgDiscountCalc kfgDiscountCalc = new KfgDiscountCalc(0, getC_BPartner_ID(), Env.ZERO, true,
				getM_PriceList_ID(), getDateOrdered(), getM_Warehouse_ID());
		ArrayList DiscountProductList = kfgDiscountCalc.computeTotalSalesDiscount(getBill_Location_ID(),
				getC_Order_ID());
		for (int j = 0; j < DiscountProductList.size(); j++) {
			Vector DiscountProductLine = (Vector) DiscountProductList.get(j);
			String type = (String) DiscountProductLine.get(0);
			if (type.compareTo("ProductBased") == 0) {
				int discountprod_id = (Integer) DiscountProductLine.get(1);
				int discountprod_Catagory_id = (Integer) DiscountProductLine.get(2);
				BigDecimal discountqty = (BigDecimal) DiscountProductLine.get(3);
				String des = (String) DiscountProductLine.get(4);
				int M_DiscountSchema_ID = (Integer) DiscountProductLine.get(5);
				int freeprod_id = 0;
				Boolean isFound = false;
				if (discountqty.signum() == 1) {
					if (discountprod_id > 1) {
						freeprod_id = discountprod_id;
					} else if (discountprod_Catagory_id > 1) {
						freeprod_id = check_avala_product(discountprod_Catagory_id, getM_Warehouse_ID());
					}
				}
				if (freeprod_id > 1 && discountqty.signum() == 1) {
					MOrderLine oLine = new MOrderLine(getCtx(), 0, get_TrxName());
					oLine.setC_Order_ID(getC_Order_ID());
					oLine.setLine(discountLineNo);
					oLine.setC_BPartner_ID(getC_BPartner_ID());
					oLine.setC_BPartner_Location_ID(getC_BPartner_Location_ID());
					oLine.setDateOrdered(getDateOrdered());
					oLine.setDatePromised(getDatePromised());
					oLine.setM_Product_ID(freeprod_id);
					MProduct mp = new MProduct(getCtx(), freeprod_id, get_TrxName());
					oLine.setM_Warehouse_ID(getM_Warehouse_ID());
					oLine.setC_UOM_ID(mp.getC_UOM_ID());
					oLine.setQty(discountqty);

					oLine.setC_Currency_ID(getC_Currency_ID());

					oLine.setDiscount(Env.ONEHUNDRED);
					oLine.setC_Tax_ID(getTax_ID()); // Tax = Standard
					// oLine.setM_AttributeSetInstance_ID(d_M_AttributeSetInstance_ID);
					BigDecimal virtualZero = new BigDecimal("0.000000000000000000001");
					oLine.setPrice(virtualZero);

					oLine.setPriceCost(Env.ZERO);
					oLine.setQtyLostSales(Env.ZERO);
					oLine.setRRAmt(Env.ZERO);
					// MProduct mp1= new MProduct(getCtx(), M_Product_ID,get_TrxName());
					oLine.setDescription("System Set Discount Product Qty " + "\n" + des);
					oLine.setAD_Org_ID(getAD_Org_ID());
					//oLine.setM_DiscountSchema_ID(M_DiscountSchema_ID);
					oLine.set_ValueOfColumn("M_DiscountSchema_ID", M_DiscountSchema_ID);
					if (!oLine.save()) {
						log.severe("Could not save discount line");
					} else {
						discountLineNo += 10;
						createdLine += 1;
					}
				}
			}
		}
		// Rifat end Date 02 Dec 2023

		return createdLine;
	}// createDiscountLine

	public HashMap getDiscountCollection() {
		return m_discountList;
	}// getDiscountCollection

	public void setDiscountCollection(HashMap hm) {
		m_discountList = hm;
	}// setDiscountCollection

	public HashMap KFGDiscounts() {
		HashMap hm1 = null;
		if (getDiscountCollection() != null) {
			hm1 = getDiscountCollection();
		} else {
			int M_PriceList_ID = getM_PriceList_ID();
			Timestamp dateOrdered = getDateOrdered();
			HashMap hm = new HashMap();
			String sql = "" + "SELECT " + " M_Product_ID,SUM(QtyOrdered)" + " FROM " + " C_OrderLine "
					+ " WHERE isactive='Y' AND M_Product_ID IS NOT NULL AND Line<1000000 AND C_Order_ID ="
					+ getC_Order_ID() + " GROUP BY " + " M_Product_ID " + " ORDER BY SUM(QtyOrdered) DESC";
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					String product_id = rs.getString(1);
					String sumQty = rs.getString(2);
					hm.put(product_id, sumQty);
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql, e);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			if (hm != null && hm.size() > 0) {
				hm1 = new HashMap();
				Vector v1 = null;
				Iterator iterator = hm.keySet().iterator();
				while (iterator.hasNext()) {
					String prdctid_str = (String) iterator.next();
					String qty_str = (String) hm.get(prdctid_str);
					int prdctid = Integer.parseInt(prdctid_str);
					BigDecimal qtySum = new BigDecimal(qty_str);
					// KfgDiscountCalc kfgDiscountCalc=new
					// KfgDiscountCalc(prdctid,getC_BPartner_ID(),qtySum,true,M_PriceList_ID,dateOrdered);
					// 03 Jan 10
					KfgDiscountCalc kfgDiscountCalc = new KfgDiscountCalc(prdctid, getC_BPartner_ID(), qtySum, true,
							M_PriceList_ID, dateOrdered, getM_Warehouse_ID());
					v1 = kfgDiscountCalc.computeDiscount();
					if (v1 != null) {
						// hasDiscount=true;
						hm1.put(prdctid_str, v1);
					}
				} // while
			} // if
		} // else
		return hm1;
	}// KFGDiscounts

	/*
	 * In case of Re-Activating a Sales Order which has custom discount lines,
	 * should be deleted. But those discount lines can not be actually deleted as
	 * shipment and inout have reference to it. So we are simply making the discount
	 * quantity and amount = 0. And inactive.
	 */
	private int deleteDiscountLines() {
		int updated = 0;
		String sql = "SELECT C_OrderLine_ID,Line FROM C_OrderLine" + " WHERE IsActive = 'Y' AND C_Order_ID = "
				+ getC_Order_ID() + " AND Line >= 9000000" + " ORDER BY Line";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				int C_OrderLine_ID = rs.getInt("C_OrderLine_ID");
				BigDecimal virtualZero = new BigDecimal("0.000000000000000000001");

				MOrderLine discountLine = new MOrderLine(getCtx(), C_OrderLine_ID, get_TrxName());
				discountLine.setQtyReserved(Env.ZERO);
				discountLine.setQty(Env.ZERO);
				discountLine.setPrice(virtualZero);
				discountLine.setLineNetAmt(Env.ZERO);
				discountLine.setIsActive(false);
				discountLine.setLine(discountLine.getLine() - 1000000);
				if (!discountLine.save()) {
					log.severe("Unable to reset and in activat discount line=" + C_OrderLine_ID);
				} else
					updated += 1;
			}
		} catch (Exception ex) {
			System.out.println("Exception while deleting discount line." + ex.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return updated;
	}// deleteDiscountLines

	/**
	 * Update the matching in Requisition Line Insert/Update the matching in the
	 * custom table Method updated by shyamal on 30-10-2019: Previously OrderLine
	 * was linked to requisitionLine, Now requisitionLine will link to Purchase
	 * orderLine.
	 * 
	 */

	private int createReq_PO_Mathing() {
		int created = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		if (isSOTrx() == false) {
			MOrder morder = new MOrder(getCtx(), getC_Order_ID(), get_TrxName());

			String sql = "SELECT rl.M_RequisitionLine_ID, rl.M_Product_ID, rl.M_AttributeSetInstance_ID "
					+ "FROM M_Requisition r JOIN M_RequisitionLine rl ON(r.M_Requisition_ID = rl.M_Requisition_ID) "
					+ "WHERE r.AD_Client_ID=" + getAD_Client_ID() + " AND r.IsActive = 'Y' AND r.DocStatus = 'CO' "
					+ "AND r.Documentno ='" + morder.getPOReference() + "' ORDER BY rl.M_RequisitionLine_ID";

			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					int M_RequisitionLine_ID = rs.getInt("M_RequisitionLine_ID");
					int M_Product_ID = rs.getInt("M_Product_ID");
					/// int M_AttributeSetInstance_ID = rs.getInt("M_AttributeSetInstance_ID");

					String sql_2 = "SELECT ol.C_OrderLine_ID "
							+ "FROM C_Order o JOIN C_OrderLine ol ON(o.C_Order_ID = ol.C_Order_ID) "
							+ "WHERE o.AD_Client_ID=" + getAD_Client_ID() + " AND o.IsActive = 'Y' AND o.IsSOTrx = 'N' "
							+ "AND o.C_Order_ID=" + getC_Order_ID() + " AND o.poreference = '" + morder.getPOReference()
							+ "' " + "AND ol.M_Product_ID=" + M_Product_ID + " ";
					/*
					 * if(M_AttributeSetInstance_ID>0) {
					 * sql_2=sql_2+" AND ol.M_AttributeSetInstance_ID="+M_AttributeSetInstance_ID+
					 * ""; }
					 */
					int C_OrderLine_ID = DB.getSQLValue(get_TrxName(), sql_2);
					if (C_OrderLine_ID < 0)
						continue;
					if (C_OrderLine_ID > 0) {
						MOrderLine orderLine = new MOrderLine(getCtx(), C_OrderLine_ID, get_TrxName());
						orderLine.set_ValueOfColumn("M_RequisitionLine_ID", M_RequisitionLine_ID);
 						if (!orderLine.save()) {
							log.warning("Could not update C_Order Line - C_OrderLine Reference.M_RequisitionLine_ID="
									+ M_RequisitionLine_ID);
						}
					}

					sql_2 = "SELECT T_Match_PO_ReqLine_ID FROM T_Match_PO_ReqLine WHERE  C_OrderLine_ID="
							+ C_OrderLine_ID + " AND M_RequisitionLine_ID=" + M_RequisitionLine_ID;
					int T_Match_PO_ReqLine_ID = DB.getSQLValue(get_TrxName(), sql_2);
					if (T_Match_PO_ReqLine_ID < 0) {
						if (M_RequisitionLine_ID > 0) {
							X_T_Match_PO_ReqLine t_record = new X_T_Match_PO_ReqLine(getCtx(), 0, get_TrxName());
							t_record.setM_RequisitionLine_ID(M_RequisitionLine_ID);
							t_record.setC_OrderLine_ID(C_OrderLine_ID);
							if (!t_record.save()) {
								log.warning("Could not insert matching in the custom Req-PO matching table.");
							} else {
								created += 1;
							}
						}
					}
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql, e);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		}
		return created;
	}

	/**
	 * Update of custom table END
	 */

	/**
	 * Asad @ Sysnova 24 November,2009 In case of Intercompany sales Adempiere
	 * creates PO,MR,Invoice(Vendor) automatically. But the C_OrderLine_ID of
	 * c_invoiceline and m_inoutline pointing to Sales Order Record. It happens as
	 * the PO -> copy of SO MR-> copy of shipment (org,bp updated) Invoice -> copy
	 * of Invoice(customer) (org,bp updated) I am going to update the C_OrderLine_ID
	 * of c_invoiceline and m_inoutline reference with PO Line
	 */
	/**
	 * Update m_inoutline if 1. Inter Company and Sales Order
	 **/
	private int updateInterCompanySOReference() {
		int updated = 0;
		if (isSOTrx() == true) {
			String sql = "SELECT Ref_Order_ID FROM C_Order o JOIN C_BPartner bp ON (o.C_BPartner_ID = bp.C_BPartner_ID) "
					+ "WHERE o.IsSOTrx = 'Y' " + // Sales Order
					"AND bp.AD_OrgBp_ID IS NOT NULL " + // Inter Company
					"AND o.C_Order_ID=" + getC_Order_ID(); // for this Sales
															// Order

			int Ref_Order_ID = DB.getSQLValue(get_TrxName(), sql);
			if (Ref_Order_ID > 0) {
				/** Matching the Inter company Sales Order and Purchase Order */
				sql = "SELECT sol.C_OrderLine_ID,pol.C_OrderLine_ID,pol.C_Order_ID " + "FROM C_Order so "
						+ "JOIN C_Order po ON (so.Ref_Order_ID = po.C_Order_ID) "
						+ "JOIN C_OrderLine sol ON (sol.C_Order_ID = so.C_Order_ID) "
						+ "JOIN C_OrderLine pol ON (pol.C_Order_ID = po.C_Order_ID) " + "WHERE so.C_Order_ID = "
						+ getC_Order_ID() + " " + "AND so.IsSOTrx = 'Y' "
						+ "AND (sol.M_Product_ID = pol.M_Product_ID or sol.C_Charge_ID = pol.C_Charge_ID) "
						+ "AND sol.ref_orderline_id = pol.c_orderline_id " + "ORDER BY sol.C_OrderLine_ID";

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try {

					pstmt = DB.prepareStatement(sql, get_TrxName());
					rs = pstmt.executeQuery();
					boolean headerUpdate = true;
					String sqlSelect = "";
					// Update of line starts
					while (rs.next()) {
						if (headerUpdate) {
							headerUpdate = false;
							// Update the M_Inout.C_Order_ID (MR Header)
							sqlSelect = "SELECT il.M_InOut_ID "
									+ "FROM M_InOutLine il JOIN M_InOut i ON (il.M_InOut_ID = i.M_InOut_ID) "
									+ "WHERE i.IsSOTrx = 'N' AND il.C_OrderLine_ID = " + rs.getInt(1);
							int M_InOut_ID = DB.getSQLValue(get_TrxName(), sqlSelect);
							if (M_InOut_ID > 0) {
								MInOut io = new MInOut(getCtx(), M_InOut_ID, get_TrxName());
								io.setC_Order_ID(rs.getInt(3)); // column3 = PO
								if (!io.save()) {
									log.warning("Could not update MaterialReceive Header.M_InOut_ID=" + M_InOut_ID);
								} else {
									updated += 1;
									log.fine("MaterialReceive Header Updated.M_InOut_ID=" + M_InOut_ID
											+ ". Old C_Order_ID = null , new C_Order_ID = " + rs.getInt(3));
								}
							}

							// Update the C_Invoice.C_Order_ID
							sqlSelect = "SELECT il.C_Invoice_ID "
									+ "FROM C_InvoiceLine il JOIN C_Invoice i ON (il.C_Invoice_ID = i.C_Invoice_ID) "
									+ "WHERE i.IsSOTrx = 'N' AND il.C_OrderLine_ID = " + rs.getInt(1);
							int C_Invoice_ID = DB.getSQLValue(get_TrxName(), sqlSelect);
							if (C_Invoice_ID > 0) {
								MInvoice invoice = new MInvoice(getCtx(), C_Invoice_ID, get_TrxName());
								invoice.setC_Order_ID(rs.getInt(3)); // column3
																		// = PO
								if (!invoice.save()) {
									log.warning("Could not update InvoiceLine .C_InvoiceLine_ID=" + C_Invoice_ID);
								} else {
									updated += 1;
									log.fine("InvoiceLine Updated.C_InvoiceLine_ID=" + C_Invoice_ID
											+ ". Old C_Order_ID = null ,new C_Order_ID = " + rs.getInt(2));
								}
							}
							// update of Header ENDs
						} // if headerUpdate

						// Update the M_InoutLine.C_OrderLine_ID (MR)
						sqlSelect = "SELECT il.M_InOutLine_ID "
								+ "FROM M_InOutLine il JOIN M_InOut i ON (il.M_InOut_ID = i.M_InOut_ID) "
								+ "WHERE i.IsSOTrx = 'N' AND il.C_OrderLine_ID = " + rs.getInt(1);
						int M_InOutLine_ID = DB.getSQLValue(get_TrxName(), sqlSelect);
						if (M_InOutLine_ID > 0) {
							MInOutLine ioLine = new MInOutLine(getCtx(), M_InOutLine_ID, get_TrxName());
							ioLine.setC_OrderLine_ID(rs.getInt(2)); // column2 =
																	// POLine
							ioLine.save();
							log.fine("MaterialReceive Line Updated.M_InOutLine_ID=" + M_InOutLine_ID
									+ ". Old C_Order_ID = " + rs.getInt(1) + ",new C_Order_ID = " + rs.getInt(2));
						}
						// Update the C_InvoiceLine.C_OrderLine_ID
						sqlSelect = "SELECT il.C_InvoiceLine_ID "
								+ "FROM C_InvoiceLine il JOIN C_Invoice i ON (il.C_Invoice_ID = i.C_Invoice_ID) "
								+ "WHERE i.IsSOTrx = 'N' AND il.C_OrderLine_ID = " + rs.getInt(1);
						int C_InvoiceLine_ID = DB.getSQLValue(get_TrxName(), sqlSelect);
						if (C_InvoiceLine_ID > 0) {
							MInvoiceLine invoiceLine = new MInvoiceLine(getCtx(), C_InvoiceLine_ID, get_TrxName());
							invoiceLine.setC_OrderLine_ID(rs.getInt(2)); // column2
																			// =
																			// POLine
							if (!invoiceLine.save()) {
								log.fine("Could not update InvoiceLine .C_InvoiceLine_ID=" + C_InvoiceLine_ID);
							} else {
								updated += 1;
								log.fine("InvoiceLine Updated.C_InvoiceLine_ID=" + C_InvoiceLine_ID
										+ ". Old C_Order_ID = " + rs.getInt(1) + ",new C_Order_ID = " + rs.getInt(2));
							}
						}
					} // while
				} // try
				catch (Exception e) {
					log.log(Level.SEVERE, sql, e);
				} finally {
					DB.close(rs, pstmt);
					rs = null;
					pstmt = null;
				}

			} // if Ref_Order_ID

		} // if isSOTrx
		return updated;
	}

	/**
	 * Update of Intercompany Counter Doc (PO) MR,Invoice ENDS
	 */

	/*
	 * @date 12May 10
	 * 
	 * @author Muntasim
	 */
	public int getLocatorID() {
		return m_locator_id;
	}// getDiscountCollection

	public void setLocatorID(int locator_id) {
		m_locator_id = locator_id;
	}// setDiscountCollection

	/*
	 * 25 Oct 10
	 */
	// private int deleteDiscountRecords()
	// {
	// int retVal=0;
	// String sql="";
	// sql =
	// " DELETE FROM C_OrderLine WHERE Line >= 9000000 AND C_Order_ID =
	// "+getC_Order_ID();
	// System.out.println("sql::"+sql);
	// retVal=DB.executeUpdate(sql, null);
	// return retVal;
	// }
	// end Code Add by sysnova to last

	// ##################### End: T20 ####################
	// ================= SameGrandParent
	public boolean calculateIntercompany(int ad_org_id, int bp_org_id) {
		boolean intra = true;
		String sql = "select find_interintra(" + ad_org_id + "," + bp_org_id + ") ";
		int count = DB.getSQLValue(null, sql);
		if (count == 0)
			intra = false;
		else if (count > 0)
			intra = true;

		return intra;
	}

	// =================Start Ayesha @23/07/2020 for std cost
	public BigDecimal getCurrentcost(MOrderLine line) {
		//
		int M_CostElement_ID = DB.getSQLValue(get_TrxName(),
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			throw new AdempiereException(Msg.getMsg(getCtx(), "Cost Element Material Not Found"));
		}
		BigDecimal cost = Env.ZERO;
		String sql = "select  coalesce((currentcostprice+currentcostpricell),0) from M_cost" + " where  ad_client_id = "
				+ line.getAD_Client_ID() + " and ad_org_id=" + line.getAD_Org_ID() + " and m_product_id= "
				+ line.getM_Product_ID() + " and M_CostElement_ID=" + M_CostElement_ID;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, line.get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}

	// =================End Ayesha @23/07/2020 for std cost

	/**
	 * Rifat added for Heldup discount
	 */
	private BigDecimal getHeldUpAmount(int Customer_ID, String FeedCat, int M_DiscountSchema_ID) {
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		BigDecimal amount = Env.ZERO;
		sql.append("select dl.amount from T_DiscountHeldUpline dl"
				+ " join T_DiscountHeldUp d on (dl.T_DiscountHeldUp_ID=d.T_DiscountHeldUp_ID)"
				+ " join M_DiscountSchema dty on (dty.m_discountType_ID=dl.m_discountType_ID)"
				+ " join t_salesActivity sa on (sa.t_salesActivity_ID=dl.t_salesActivity_ID)"
				// + " where dl.Customer_ID="+Customer_ID
				+ " where dl.C_BPartner_ID=" + Customer_ID + " and d.docstatus='CO'" + " and sa.name='" + FeedCat + "'"
				+ " AND dty.M_DiscountSchema_ID=" + M_DiscountSchema_ID + " and dl.startdate<='" + getDateAcct()
				// + "' order by dl.startdate desc"
				+ "' order by dl.startdate desc ,dl.created desc" + "");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				amount = rs.getBigDecimal(1);

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return amount;

	}

	// ================by ayesha
	private String getTreadTerms(int Customer_ID, int act_ID) {
		String terms = null;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		BigDecimal amount = Env.ZERO;
		sql.append("" + " select treadterms " + " from  t_bpartner_termsline hline"
				+ " join  t_bpartner_terms bpterms on(bpterms.t_bpartner_terms_ID =  hline.t_bpartner_terms_ID) "
				// + " where customer_id = " + Customer_ID
				+ " where  C_BPartner_ID = " + Customer_ID + " and bpterms.docstatus='CO' "
				+ " and hline.recordtype ='TT' and bpterms.recordtype ='TT' " + " and hline.C_Activity_ID  = " + act_ID
				+ " and hline.startdate<='" + getDateAcct() + "' "
				+ " order by hline.startdate desc, hline.created desc " + "  ");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				if (rs.getString(1) != null)
					terms = rs.getString(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return terms;
	}
	// end

	private int check_avala_product(int M_Product_category_id, int M_Warehouse_ID) {

		int M_Product_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" select  s.M_Product_ID,coalesce(sum(s.qtyonhand),0) from M_Storageonhand s"
				+ " Join M_Locator l on (l.M_Locator_ID=s.M_Locator_ID)" + " where l.M_Warehouse_ID=" + M_Warehouse_ID
				+ " and M_Product_ID IN( " + " Select M_Product_ID from M_Product where M_Product_category_id="
				+ M_Product_category_id + " and isactive='Y') "
				+ " group by s.M_Product_ID having coalesce(sum(s.qtyonhand),0) > 0"
				+ " order by coalesce(sum(s.qtyonhand),0) desc "
		// + " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else
		// s.qtyonhand - s.qtyreserved end,0)) > 0 "
		);

		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty = Env.ZERO;
			if (rs.next()) {
				M_Product_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return M_Product_ID;
	}

	//
	public static final String COLUMNNAME_M_Batch_ID = "M_Batch_ID";

	public void setM_Batch_ID(int M_Batch_ID) {
		if (M_Batch_ID < 1)
			set_ValueNoCheck(COLUMNNAME_M_Batch_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_M_Batch_ID, Integer.valueOf(M_Batch_ID));
	}

	/**
	 * Get M_Batch.
	 * 
	 * @return M_Batch
	 */
	public int getM_Batch_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_Batch_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}// end

	public static final String COLUMNNAME_reqRecvDate = "reqRecvDate";
	public void setreqRecvDate(Timestamp reqRecvDate) {
		set_Value(COLUMNNAME_reqRecvDate, reqRecvDate);
	}
	public Timestamp getreqRecvDate() {
		return (Timestamp) get_Value(COLUMNNAME_reqRecvDate);
	}
	//
	public static final String COLUMNNAME_T_ProformaInvoice_ID = "T_ProformaInvoice_ID";
	/** Rifat added for Std Landed cost 
	 * Date" 01 Nov 2021
	 */
	public void setT_ProformaInvoice_ID(int T_ProformaInvoice_ID) {
		if (T_ProformaInvoice_ID < 1) 
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, null);
		else 
			set_Value (COLUMNNAME_T_ProformaInvoice_ID, Integer.valueOf(T_ProformaInvoice_ID));
		
	}

	public int getT_ProformaInvoice_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_T_ProformaInvoice_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
	
	 public static final String COLUMNNAME_C_RFQ_ID = "C_RFQ_ID";
	///shyamal on 30-07-19
	//@Override
	public void setC_RFQ_ID(int C_RFQ_ID) {
		if (C_RFQ_ID < 1) 
			set_Value (COLUMNNAME_C_RFQ_ID, null);
		else 
			set_Value (COLUMNNAME_C_RFQ_ID, Integer.valueOf(C_RFQ_ID));
		
	}

	//@Override
	public int getC_RFQ_ID() {
		Integer ii = (Integer)get_Value(COLUMNNAME_C_RFQ_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	//
	private int getTax_ID() {

		String sql = "select C_Tax_ID from C_Tax where Name='Standard' and AD_Client_ID = " + Env.getAD_Client_ID(Env.getCtx());
		int C_Tax_ID = DB.getSQLValueEx(null, sql);
		return C_Tax_ID;
	}
	//
	
}
