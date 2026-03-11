package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.model.MBPartner;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProductPrice;
import org.compiere.model.MProductPricing;
import org.compiere.model.MWarehouse;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class KfgDiscountCalc {
	private int m_M_Product_ID = 0;
	private int m_C_BPartner_ID = 0;
	private BigDecimal m_Qty = Env.ONE;
	private boolean m_isSOTrx = true;
	//
	private int m_M_PriceList_ID = 0;
	private int m_M_PriceList_Version_ID = 0;
	private Timestamp m_PriceDate = null;
	/** Precision -1 = no rounding */
	private int m_precision = -1;

	private boolean m_calculated = false;
	private Boolean m_found = null;

	private BigDecimal m_PriceList = Env.ZERO;
	private BigDecimal m_PriceStd = Env.ZERO;
	private BigDecimal m_PriceLimit = Env.ZERO;
	private int m_C_Currency_ID = 0;
	private boolean m_enforcePriceLimit = false;
	private int m_C_UOM_ID = 0;
	private int m_M_Product_Category_ID = 0;
	private boolean m_discountSchema = false;
	private boolean m_isTaxIncluded = false;
	private int m_M_Warehouse_ID = 0;

	/** Logger */
	protected CLogger log = CLogger.getCLogger(getClass());

	private boolean bpartner_IsPercentBased = false; // Muntasim
	//
	// Muntasim 291208
	/** BP_Discounts */
	private C_BP_Discounts[] bp_discounts = null;
	/** BP_GR_Discounts */
	private MBpGrDiscounts[] bp_gr_discounts = null;
	private Vector v = null;

	public KfgDiscountCalc(int M_Product_ID, int C_BPartner_ID, BigDecimal Qty, boolean isSOTrx, int M_PriceList_ID,
			Timestamp dateOrdered) {
		m_M_Product_ID = M_Product_ID;
		m_C_BPartner_ID = C_BPartner_ID;
		if (Qty != null && Env.ZERO.compareTo(Qty) != 0)
			m_Qty = Qty;
		m_isSOTrx = isSOTrx;
		m_M_PriceList_ID = M_PriceList_ID;
		m_PriceDate = dateOrdered;

		MPriceList mPriceList = null;
		MPriceListVersion mPriceListVersion = null;
		if (m_M_PriceList_ID > 0) {
			mPriceList = new MPriceList(Env.getCtx(), m_M_PriceList_ID, null);
			mPriceListVersion = mPriceList.getPriceListVersion(m_PriceDate);
			if (mPriceListVersion != null) {
				m_M_PriceList_Version_ID = mPriceListVersion.getM_PriceList_Version_ID();
			}
		}
	} // MProductPricing

	int AD_Org_ID = 0;

	public KfgDiscountCalc(int M_Product_ID, int C_BPartner_ID, BigDecimal Qty, boolean isSOTrx, int M_PriceList_ID,
			Timestamp dateOrdered, int M_Warehouse_ID) {
		m_M_Product_ID = M_Product_ID;
		m_C_BPartner_ID = C_BPartner_ID;
		if (Qty != null && Env.ZERO.compareTo(Qty) != 0)
			m_Qty = Qty;
		m_isSOTrx = isSOTrx;
		m_M_PriceList_ID = M_PriceList_ID;
		m_PriceDate = dateOrdered;
		m_M_Warehouse_ID = M_Warehouse_ID;
		AD_Org_ID = 0;
		MWarehouse M_Warehouse = new MWarehouse(Env.getCtx(), M_Warehouse_ID, null);
		AD_Org_ID = M_Warehouse.getAD_Org_ID();
		MPriceList mPriceList = null;
		MPriceListVersion mPriceListVersion = null;
		if (m_M_PriceList_ID > 0) {
			mPriceList = new MPriceList(Env.getCtx(), m_M_PriceList_ID, null);
			mPriceListVersion = mPriceList.getPriceListVersion(m_PriceDate);
			if (mPriceListVersion != null) {
				m_M_PriceList_Version_ID = mPriceListVersion.getM_PriceList_Version_ID();
				// 24 Jan 10
				String whereClause = "AND M_Product_ID=" + M_Product_ID;
				MProductPrice[] mProductPriceAl = mPriceListVersion.getProductPrice(whereClause);
				for (int i = 0; i < mProductPriceAl.length; i++) {
					MProductPrice mProductPrice = mProductPriceAl[i];
					m_PriceStd = mProductPrice.getPriceList();
					if (m_PriceStd.compareTo(Env.ZERO) < 1) {
						log.severe("No Price for the priceDate :" + m_PriceDate + " For product_id :" + m_M_Product_ID);
					}
				}
			}
		}
	} // MProductPricing

	/**
	 * Calculate Price based on Price List Version
	 * 
	 * @return true if calculated
	 */
	private boolean calculatePLV() {
		if (m_M_Product_ID == 0 || m_M_PriceList_Version_ID == 0)
			return false;
		//
		String sql = "SELECT bomPriceStd(p.M_Product_ID,pv.M_PriceList_Version_ID) AS PriceStd," // 1
				+ " bomPriceList(p.M_Product_ID,pv.M_PriceList_Version_ID) AS PriceList," // 2
				+ " bomPriceLimit(p.M_Product_ID,pv.M_PriceList_Version_ID) AS PriceLimit," // 3
				+ " p.C_UOM_ID,pv.ValidFrom,pl.C_Currency_ID,p.M_Product_Category_ID," // 4..7
				+ " pl.EnforcePriceLimit, pl.IsTaxIncluded " // 8..9
				+ "FROM M_Product p" + " INNER JOIN M_ProductPrice pp ON (p.M_Product_ID=pp.M_Product_ID)"
				+ " INNER JOIN  M_PriceList_Version pv ON (pp.M_PriceList_Version_ID=pv.M_PriceList_Version_ID)"
				+ " INNER JOIN M_Pricelist pl ON (pv.M_PriceList_ID=pl.M_PriceList_ID) " + "WHERE pv.IsActive='Y'"
				+ " AND p.M_Product_ID=?" // #1
				+ " AND pv.M_PriceList_Version_ID=?"; // #2
		m_calculated = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, m_M_Product_ID);
			pstmt.setInt(2, m_M_PriceList_Version_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				// Prices
				m_PriceStd = rs.getBigDecimal(1);
				if (rs.wasNull())
					m_PriceStd = Env.ZERO;
				m_PriceList = rs.getBigDecimal(2);
				if (rs.wasNull())
					m_PriceList = Env.ZERO;
				m_PriceLimit = rs.getBigDecimal(3);
				if (rs.wasNull())
					m_PriceLimit = Env.ZERO;
				//
				m_C_UOM_ID = rs.getInt(4);
				m_C_Currency_ID = rs.getInt(6);
				m_M_Product_Category_ID = rs.getInt(7);
				m_enforcePriceLimit = "Y".equals(rs.getString(8));
				m_isTaxIncluded = "Y".equals(rs.getString(9));
				//
				log.fine("M_PriceList_Version_ID=" + m_M_PriceList_Version_ID + " - " + m_PriceStd);
				m_calculated = true;
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
			m_calculated = false;
		}
		return m_calculated;
	} // calculatePLV

	////////////////////////////////
	/**
	 * computeDiscount
	 * 
	 * @return Vector if calculated v[0]-->discounted price price will be
	 *         substracted v[1]-->discounted qty
	 * 
	 *         v[2]-->discountQty qty will increase v[3]-->discountedVal val will
	 *         increase
	 * 
	 * 
	 */
	public Vector computeDiscount() {
		calculatePLV();

		System.out.println("KfgDiscountCalc.java ----------computeDiscount----Muntasim----");
		Vector v = null;
		m_discountSchema = false;
		if (m_C_BPartner_ID == 0 || m_M_Product_ID == 0)
			return v;
		// 24 Jan 10
		if (m_PriceStd.compareTo(Env.ZERO) == 0) {
			m_PriceStd = getProductPrice(m_M_PriceList_ID, m_M_Product_ID, m_C_BPartner_ID, m_Qty, m_PriceDate);
		}
		int M_DiscountSchema_ID = 0;
		BigDecimal FlatDiscount = null;

		//////////////////////////// ----------------------here we should select all the
		//////////////////////////// discount schemas define in bussiness
		//////////////////////////// partner------------------------------------
		// 03 Jan 10
		// Discount schema will be with location for each busssiness partner
		C_BP_FlatDiscounts cBP_FlatDiscounts = new C_BP_FlatDiscounts(Env.getCtx(), null, null);
		// cBP_FlatDiscounts.loadFlatDiscounts(m_C_BPartner_ID, m_M_Warehouse_ID);//
		// rifat block for add valid from field in cBP_FlatDiscounts table
		cBP_FlatDiscounts.loadFlatDiscounts(m_C_BPartner_ID, m_M_Warehouse_ID, m_PriceDate);// Rifat added 07-01-2023
		FlatDiscount = cBP_FlatDiscounts.getFlatDiscount();
		bpartner_IsPercentBased = cBP_FlatDiscounts.isPercentBased();

		ArrayList soDiscounts = new ArrayList();
		Vector soDiscount_v = new Vector();

		/*
		 * soDiscount_v[0]---> ds_id soDiscount_v[1]---> before amt soDiscount_v[2]--->
		 * after amt soDiscount_v[3]---> after qty
		 */

		MBPartnerExt bp_parter = new MBPartnerExt(Env.getCtx(), m_C_BPartner_ID, null); //     MBPartner.get(Env.getCtx(), m_C_BPartner_ID);
		int m_DiscountSchema_ID = 0;
		String discountOrigination = "";
		boolean isValidDateRange = true;
		// calculate group discounts
		BigDecimal prce = Env.ZERO;
		// bp_gr_discounts=bp_parter.getMBpGrDiscounts(true);
		bp_gr_discounts = bp_parter.getMBpGrDiscounts(true, m_PriceDate, AD_Org_ID); // 24 Dec 09
		for (int i = 0; i < bp_gr_discounts.length; i++) {
			MBpGrDiscounts bp_gr_dscnts = bp_gr_discounts[i];
			m_DiscountSchema_ID = bp_gr_dscnts.getM_DiscountSchema_ID();
			// 24 Jan 10
			// For first time price // 04 Dec 09
			if (i == 0) {
				prce = m_PriceStd;
			}

			MDiscountSchemaExt sd1 = new MDiscountSchemaExt(Env.getCtx(), m_DiscountSchema_ID, "productPricing");

			// ============by ayesha
			/*
			 * //=========== by ayesha @13sept22 if( sd1.getM_DiscountType_ID() > 0 &&
			 * sd1.getM_DiscountType() != null &&
			 * sd1.getM_DiscountType().getName().startsWith("Cash Commission")){
			 * 
			 * String treadTerms = getTreadTerms(bp_parter.getC_BPartner_ID(),m_PriceDate);
			 * if(treadTerms != null && treadTerms.toLowerCase().equals("cash")) {
			 * System.out.println("treadTerms "+treadTerms); } else {
			 * System.out.println("treadTerms "+treadTerms); continue; } } //end
			 * 
			 */

			// end

			// 17 Dec 09
			/**
			 * Rifat Added Discount Quantity/Quantity If any customer purchase 10 tonnes
			 * (10000 kgs) premium feed at a time then he will get 5 bags (125 kgs) free,
			 * but if customer purchase 9 tonnes(9000 kgs) feed will get 4 bags (100 kgs)
			 * free.) Mail: Premium Quality Fish Feed Launching (ERP Implementation) Date 02
			 * Dec 2023
			 */
			if (sd1.getCumulativeLevel().compareTo("T") == 0) // If CumulativeLevel =T then discount schema for total
																// sales amount, not Line wise
				continue;
			// rifat end

			isValidDateRange = sd1.isDateValid(m_PriceDate);
			if (!isValidDateRange)
				continue;

			discountOrigination = "BGP";// this discount has been originated from the discount assgined in bussines
										// partner group
			String bAmt = "0";
			String aAmt = "0";
			String bQty = "0";
			String aQty = "0";
			if (v != null && v.size() > 0) {
				m_PriceStd = new BigDecimal((String) v.get(0));
				bAmt = "" + m_PriceStd;
				bQty = "" + (String) v.get(3);
			}
			v = sd1.computeDiscount(v, m_Qty, m_PriceStd, m_M_Product_ID, m_M_Product_Category_ID, FlatDiscount,
					bpartner_IsPercentBased);
//			//For first time price // 04 Dec 09
//			if(i==0)
//			{
//				prce=m_PriceStd;
//			}
			aAmt = (String) v.get(0);
			aQty = (String) v.get(3);
			String discountCatagory = (String) v.get(4);

			soDiscount_v = new Vector();
			soDiscount_v.add(0, "" + m_DiscountSchema_ID);
			soDiscount_v.add(1, "" + bAmt);
			soDiscount_v.add(2, "" + aAmt);
			soDiscount_v.add(3, "" + bQty);
			soDiscount_v.add(4, "" + aQty);
			soDiscount_v.add(5, "" + discountCatagory);
			soDiscount_v.add(6, "" + discountOrigination);
			soDiscount_v.add(7, sd1.getName());
			soDiscount_v.add(8, "" + sd1.getM_DiscountSchemaBreak_ID()); // 24 Jan 10

			soDiscounts.add(soDiscount_v);

		}

		// calculating business partner discounts
		// bp_discounts=bp_parter.getBP_Discounts(true);
		bp_discounts = bp_parter.getBP_Discounts(true, m_PriceDate, AD_Org_ID); // 24 Dec 09
		for (int i = 0; i < bp_discounts.length; i++) {
			C_BP_Discounts bp_dscnts = bp_discounts[i];
			System.out.println(bp_dscnts.toString());
			m_DiscountSchema_ID = bp_dscnts.getM_DiscountSchema_ID();
			// 24 Jan 10
			// For first time price // 04 Dec 09
			if (i == 0) {
				if (prce.compareTo(Env.ZERO) == 0) {
					prce = m_PriceStd;
				}
			}

			MDiscountSchemaExt sd1 = new MDiscountSchemaExt(Env.getCtx(), m_DiscountSchema_ID, "productPricing");

			/*
			 * //=========== by ayesha @13sept22 if(sd1.getM_DiscountType_ID() > 0 &&
			 * sd1.getM_DiscountType() != null &&
			 * sd1.getM_DiscountType().getName().startsWith("Cash Commission")){
			 * 
			 * String treadTerms = getTreadTerms(bp_parter.getC_BPartner_ID(),m_PriceDate);
			 * if(treadTerms != null && treadTerms.toLowerCase().equals("cash")) {
			 * System.out.println("treadTerms "+treadTerms); } else continue; } //end
			 */

			// 17 Dec 09
			/**
			 * Rifat Added Discount Quantity/Quantity If any customer purchase 10 tonnes
			 * (10000 kgs) premium feed at a time then he will get 5 bags (125 kgs) free,
			 * but if customer purchase 9 tonnes(9000 kgs) feed will get 4 bags (100 kgs)
			 * free.) Mail: Premium Quality Fish Feed Launching (ERP Implementation) Date 02
			 * Dec 2023
			 */
			if (sd1.getCumulativeLevel().compareTo("T") == 0) // If CumulativeLevel =T then discount schema for total
																// sales amount, not Line wise
				continue;
			// rifat end
			isValidDateRange = sd1.isDateValid(m_PriceDate);
			if (!isValidDateRange)
				continue;

			discountOrigination = "BP";// this discount has been originated from the discount assgined in bussines
										// partner
			String bAmt = "0";
			String aAmt = "0";
			String bQty = "0";
			String aQty = "0";
			if (v != null && v.size() > 0) {
				m_PriceStd = new BigDecimal((String) v.get(0));
				bAmt = "" + m_PriceStd;
				bQty = "" + (String) v.get(3);
			}
			v = sd1.computeDiscount(v, m_Qty, m_PriceStd, m_M_Product_ID, m_M_Product_Category_ID, FlatDiscount,
					bpartner_IsPercentBased);
			// For first time price // 04 Dec 09
//			if(i==0)
//			{
//				if(prce.compareTo(Env.ZERO)==0)
//				{	
//					prce=m_PriceStd;
//				}
//			}
			aAmt = (String) v.get(0);
			aQty = (String) v.get(3);
			String discountCatagory = (String) v.get(4);

			soDiscount_v = new Vector();
			soDiscount_v.add(0, "" + m_DiscountSchema_ID);
			soDiscount_v.add(1, "" + bAmt);
			soDiscount_v.add(2, "" + aAmt);
			soDiscount_v.add(3, "" + bQty);
			soDiscount_v.add(4, "" + aQty);
			soDiscount_v.add(5, "" + discountCatagory);
			soDiscount_v.add(6, "" + discountOrigination);
			soDiscount_v.add(7, sd1.getName());
			soDiscount_v.add(8, "" + sd1.getM_DiscountSchemaBreak_ID()); // 24 Jan 10
			soDiscounts.add(soDiscount_v);
		}
		if (v != null) {
			// v.add(7,""+prce);
			// 24 Jan 10
			v.set(7, "" + prce);
		}
		// -------------------------------------------------------
		if (v != null && v.size() > 0) {
			v.set(5, soDiscounts);
			for (int i = 0; i < v.size(); i++) {
				if (i == 0) {
					m_PriceStd = new BigDecimal((String) v.get(i));
				}
				if (i == 5) {
					soDiscounts = (ArrayList) v.get(i);
				}
			}
		}

		return v;
	} // computeDiscount

	/**
	 * @author Muntasim
	 * 
	 *         Get and calculate Product Pricing
	 * @param M_PriceList_ID id
	 * @return product pricing
	 * @date 24 Jan 10
	 */
	public MProductPricing getProductPricing(int M_PriceList_ID, int M_Product_ID, int C_BPartner_ID,
			BigDecimal qtyOrdered, Timestamp dateOrdered, boolean m_IsSOTrx) {
		// Product Pricing
		MProductPricing m_productPrice = null;
		m_productPrice = new MProductPricing(M_Product_ID, C_BPartner_ID, qtyOrdered, m_IsSOTrx);
		m_productPrice.setM_PriceList_ID(M_PriceList_ID);
		m_productPrice.setPriceDate(dateOrdered);
		m_productPrice.calculatePrice();
		return m_productPrice;
	} // getProductPrice

	/**
	 * @author Muntasim
	 * @date 24 Jan 10
	 */
	public BigDecimal getProductPrice(int PriceListID, int M_Product_ID, int C_BPartner_ID, BigDecimal qtyOrdered,
			Timestamp dateOrdered) {
		BigDecimal price = Env.ZERO;
		MProductPricing m_productPrice = null;
		if (PriceListID != 0) {
			m_productPrice = getProductPricing(PriceListID, M_Product_ID, C_BPartner_ID, qtyOrdered, dateOrdered, true);
			price = m_productPrice.getPriceStd();
		}
		return price;
	}

	// ================by ayesha
	private String getTreadTerms(int Customer_ID, Timestamp m_PriceDate) {
		String terms = null;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		BigDecimal amount = Env.ZERO;
		sql.append("" + " select treadterms " + " from  t_bpartner_termsline hline"
				+ " join  t_bpartner_terms bpterms on(bpterms.t_bpartner_terms_ID =  hline.t_bpartner_terms_ID) "
				+ " where  customer_id = " + Customer_ID + " and bpterms.docstatus='CO' "
				+ " and hline.recordtype ='TT' and bpterms.recordtype ='TT' " + " and hline.startdate<='" + m_PriceDate
				+ "' " + " order by hline.startdate desc" + "  ");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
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

	/**
	 * Rifat Added Discount Quantity/Quantity If any customer purchase 10 tonnes
	 * (10000 kgs) premium feed at a time then he will get 5 bags (125 kgs) free,
	 * but if customer purchase 9 tonnes(9000 kgs) feed will get 4 bags (100 kgs)
	 * free.) Mail: Premium Quality Fish Feed Launching (ERP Implementation) Date 02
	 * Dec 2023
	 */
	public ArrayList computeTotalSalesDiscount(int Bill_Location_ID, int C_Order_ID) {
		calculatePLV();

		Vector v = null;
		m_discountSchema = false;
		if (m_C_BPartner_ID == 0)
			return null;

		MBPartnerExt bp_parter = new MBPartnerExt(Env.getCtx(), m_C_BPartner_ID, null); // MBPartner bp_parter = MBPartner.get(Env.getCtx(), m_C_BPartner_ID);
		int m_DiscountSchema_ID = 0;
		String discountOrigination = "";
		boolean isValidDateRange = true;
		// calculate group discounts
		BigDecimal prce = Env.ZERO;
		ArrayList DiscountList = new ArrayList();
		// bp_gr_discounts=bp_parter.getMBpGrDiscounts(true);
		bp_gr_discounts = bp_parter.getMBpGrDiscounts(true, m_PriceDate, AD_Org_ID);
		for (int i = 0; i < bp_gr_discounts.length; i++) {
			MBpGrDiscounts bp_gr_dscnts = bp_gr_discounts[i];
			m_DiscountSchema_ID = bp_gr_dscnts.getM_DiscountSchema_ID();
			if (i == 0) {
				prce = m_PriceStd;
			}

			MDiscountSchemaExt sd1 = new MDiscountSchemaExt(Env.getCtx(), m_DiscountSchema_ID, "productPricing");
			if (sd1.getCumulativeLevel().compareTo("T") != 0)
				continue;
			isValidDateRange = sd1.isDateValid(m_PriceDate);
			if (!isValidDateRange)
				continue;
			BigDecimal TotalSalesQty = Env.ZERO;
			ArrayList DiscountProductList = getDiscountProductList(sd1);
			ArrayList OrderLIne = getOrderLIneProductList(C_Order_ID);
			for (int ii = 0; ii < OrderLIne.size(); ii++) {
				Vector orderLineData = (Vector) OrderLIne.get(ii);
				int prod_id = (Integer) orderLineData.get(0);
				int prod_Catagory_id = (Integer) orderLineData.get(1);
				for (int j = 0; j < DiscountProductList.size(); j++) {
					Vector discountLineData = (Vector) DiscountProductList.get(j);
					int discountprod_id = (Integer) discountLineData.get(0);
					int discountprod_Catagory_id = (Integer) discountLineData.get(1);
					if (discountprod_id == prod_id || discountprod_Catagory_id == prod_Catagory_id) {
						BigDecimal lineQtytot = (BigDecimal) orderLineData.get(2);
						TotalSalesQty = TotalSalesQty.add(lineQtytot);
					}
				}
			}
			if (TotalSalesQty.signum() != 1)
				continue;
			if (sd1.getDiscountType().compareTo(MDiscountSchemaExt.DISCOUNTTYPE_Breaks) == 0 && sd1.isQuantityBased()
					&& !sd1.isMixed()) { // BD_QQ------Break Discount Quantity/Quantity
				/**
				 * Per Discount Break get 1 reward product If Break Value 2000kg, then
				 * TotalSaleskg>=2000, get reward product If Break Value 80000, then
				 * 80000/2000=4, so get 4 reward product
				 */
				ArrayList DiscountBreak = GetDiscountBreak(sd1);
				if (DiscountBreak.size() < 1) {
					continue;
				}
				Vector DiscountBreakLine = (Vector) DiscountBreak.get(0);// donot set multiple Discount Break for
																			// Multiple time discount
				BigDecimal breakvalue = (BigDecimal) DiscountBreakLine.get(0);
				int M_DiscountSchemaBreak_ID = (Integer) DiscountBreakLine.get(2);
				if (TotalSalesQty.compareTo(breakvalue) >= 0) {
					ArrayList PromoProductList = GetPromoProductList(M_DiscountSchemaBreak_ID);
					BigDecimal getQty = TotalSalesQty.divide(breakvalue, 0, BigDecimal.ROUND_FLOOR);
					if (getQty.signum() != 1)
						continue;
					for (int j = 0; j < PromoProductList.size(); j++) {
						Vector PromoLineData = (Vector) PromoProductList.get(j);
						int discountprod_id = (Integer) PromoLineData.get(0);
						int discountprod_Catagory_id = (Integer) PromoLineData.get(1);
						BigDecimal freeQty = (BigDecimal) PromoLineData.get(2);

						Vector<Object> line = new Vector<Object>();

						line.add("ProductBased");
						line.add(discountprod_id);
						line.add(discountprod_Catagory_id);
						line.add(getQty.multiply(freeQty));
						line.add(sd1.getName() + "," + sd1.get_ID());
						line.add(sd1.get_ID());
						DiscountList.add(line);

					}
				}
			}
		}

		bp_discounts = bp_parter.getBP_Discounts(true, m_PriceDate, Bill_Location_ID); // rifat added for partner
																						// location wize discount 21 Apr
																						// 2016
		for (int i = 0; i < bp_discounts.length; i++) {
			C_BP_Discounts bp_dscnts = bp_discounts[i];
			m_DiscountSchema_ID = bp_dscnts.getM_DiscountSchema_ID();
			if (i == 0) {
				prce = m_PriceStd;
			}

			MDiscountSchemaExt sd1 = new MDiscountSchemaExt(Env.getCtx(), m_DiscountSchema_ID, "productPricing");
			if (sd1.getCumulativeLevel().compareTo("T") != 0)
				continue;
			isValidDateRange = sd1.isDateValid(m_PriceDate);
			if (!isValidDateRange)
				continue;
			BigDecimal TotalSalesQty = Env.ZERO;
			ArrayList DiscountProductList = getDiscountProductList(sd1);
			ArrayList OrderLIne = getOrderLIneProductList(C_Order_ID);
			for (int ii = 0; ii < OrderLIne.size(); ii++) {
				Vector orderLineData = (Vector) OrderLIne.get(ii);
				int prod_id = (Integer) orderLineData.get(0);
				int prod_Catagory_id = (Integer) orderLineData.get(1);
				for (int j = 0; j < DiscountProductList.size(); j++) {
					Vector discountLineData = (Vector) DiscountProductList.get(j);
					int discountprod_id = (Integer) discountLineData.get(0);
					int discountprod_Catagory_id = (Integer) discountLineData.get(1);
					if (discountprod_id == prod_id || discountprod_Catagory_id == prod_Catagory_id) {
						BigDecimal lineQtytot = (BigDecimal) orderLineData.get(2);
						TotalSalesQty = TotalSalesQty.add(lineQtytot);
					}
				}
			}
			if (TotalSalesQty.signum() != 1)
				continue;
			if (sd1.getDiscountType().compareTo(MDiscountSchemaExt.DISCOUNTTYPE_Breaks) == 0 && sd1.isQuantityBased()
					&& !sd1.isMixed()) { // BD_QQ------Break Discount Quantity/Quantity
				/**
				 * Per Discount Break get 1 reward product If Break Value 2000kg, then
				 * TotalSaleskg>=2000, get reward product If Break Value 80000, then
				 * 80000/2000=4, so get 4 reward product
				 */
				ArrayList DiscountBreak = GetDiscountBreak(sd1);
				if (DiscountBreak.size() < 1) {
					continue;
				}
				Vector DiscountBreakLine = (Vector) DiscountBreak.get(0);// donot set multiple Discount Break for
																			// Multiple time discount
				BigDecimal breakvalue = (BigDecimal) DiscountBreakLine.get(0);
				int M_DiscountSchemaBreak_ID = (Integer) DiscountBreakLine.get(2);
				if (TotalSalesQty.compareTo(breakvalue) >= 0) {
					ArrayList PromoProductList = GetPromoProductList(M_DiscountSchemaBreak_ID);
					BigDecimal getQty = TotalSalesQty.divide(breakvalue, 0, BigDecimal.ROUND_FLOOR);
					if (getQty.signum() != 1)
						continue;
					for (int j = 0; j < PromoProductList.size(); j++) {
						Vector PromoLineData = (Vector) PromoProductList.get(j);
						int discountprod_id = (Integer) PromoLineData.get(0);
						int discountprod_Catagory_id = (Integer) PromoLineData.get(1);
						BigDecimal freeQty = (BigDecimal) PromoLineData.get(2);

						Vector<Object> line = new Vector<Object>();

						line.add("ProductBased");
						line.add(discountprod_id);
						line.add(discountprod_Catagory_id);
						line.add(getQty.multiply(freeQty));
						line.add(sd1.getName() + "," + sd1.get_ID());
						line.add(sd1.get_ID());
						DiscountList.add(line);

					}
				}
			}
		}
		return DiscountList;
	}

	private ArrayList getDiscountProductList(MDiscountSchemaExt Schema) {
		ArrayList DiscountProductList = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		sql.append(" select coalesce(m_product_id,0) , coalesce(m_product_category_id,0) from T_ProductDiscountSchema"
				+ " where m_discountschema_id =" + Schema.get_ID() + " and isactive='Y'");

		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getInt(1));
				line.add(rs.getInt(2));

				DiscountProductList.add(line);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return DiscountProductList;
	}

	private ArrayList getOrderLIneProductList(int C_Order_ID) {
		ArrayList DiscountProductList = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		sql.append(
				" select coalesce(cl.m_product_id,0) , coalesce(m_product_category_id,0),qtyentered ,linenetamt from c_orderline cl"
						+ " join m_product m on (m.m_product_id =cl.m_product_id)" + " where c_order_ID=" + C_Order_ID
						+ "  AND Line < 66660 ORDER BY Line");

		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getBigDecimal(3));
				line.add(rs.getBigDecimal(4));

				DiscountProductList.add(line);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return DiscountProductList;
	}

	private ArrayList GetDiscountBreak(MDiscountSchemaExt Schema) {
		ArrayList DiscountBreak = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		sql.append(
				" select coalesce(breakvalue ,0) , coalesce(breakdiscount ,0),M_DiscountSchemaBreak_ID from  M_DiscountSchemaBreak"
						+ " where m_discountschema_id =" + Schema.get_ID()
						+ " and isactive='Y' order by breakvalue desc ");

		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getBigDecimal(1));
				line.add(rs.getBigDecimal(2));
				line.add(rs.getInt(3));

				DiscountBreak.add(line);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return DiscountBreak;
	}

	private ArrayList GetPromoProductList(int M_DiscountSchemaBreak_ID) {
		ArrayList DiscountBreak = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		sql.append(" select coalesce(m_product_id,0) , coalesce(m_product_category_id,0),freeqty from T_PromoReward"
				+ " where m_discountschemabreak_id =" + M_DiscountSchemaBreak_ID + " and isactive='Y'");

		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getBigDecimal(3));

				DiscountBreak.add(line);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return DiscountBreak;
	}
	// rifat end 02 Dec 2023

}
