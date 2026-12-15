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

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MDiscountSchema;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MProduct;
import org.compiere.model.MTable;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

/*
 * 	//##################### Start: T20 ##################
	 by sysnova
	 *  Muntasim : In calculatePrice method rounding change 
	 *  Muntasim 281208: computeDiscount method is added
	//##################### End: T20 ####################
 */
public class MDiscountSchemaExt extends MDiscountSchema {

	public MDiscountSchemaExt(Properties ctx, int M_DiscountSchema_ID, String trxName) {
		super(ctx, M_DiscountSchema_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MDiscountSchemaExt(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	BigDecimal additional_Transport_Discount = new BigDecimal(".2"); // 20%
	int m_DiscountSchemaBreak_ID = 0; // 21 Jan 09

	private MDiscountSchemaBreak[]	m_breaks  = null;
	
	// Muntasim 281208
	///////////////////////////////////////////////////////////
	/**
	 * Compute Discount
	 * 
	 * @param Qty                   quantity
	 * @param Price                 price
	 * @param M_Product_ID          product
	 * @param M_Product_Category_ID category
	 * @param BPartnerFlatDiscount  flat discount
	 * @return Vector [0]=discountedPrice [1]=discountedQty [2]= discountVal [3]=
	 *
	 * @author Muntasim
	 * @date 21,22 june 2008
	 */
	public Vector computeDiscount(Vector discountVector, BigDecimal Qty, BigDecimal Price, int M_Product_ID,
			int M_Product_Category_ID, BigDecimal BPartnerFlatDiscount, boolean BPartner_IsPercentBased) {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		// System.out.println("now@@@@@@@@@@@@@@@@@:::"+now);

		// System.out.println("Qty::"+Qty+"Price::"+Price+"M_Product_ID::"+M_Product_ID+"BPartnerFlatDiscount::"+BPartnerFlatDiscount+"BPartner_IsPercentBased::"+BPartner_IsPercentBased+"getDiscountType()::"+getDiscountType()+"getM_DiscountSchema_ID()::"+getM_DiscountSchema_ID());

		BigDecimal discount = new BigDecimal(0);
		BigDecimal discountedPrice = new BigDecimal(0);
		BigDecimal discountedQty = new BigDecimal(0);
		BigDecimal discountVal = new BigDecimal(0);
		BigDecimal discountQty = new BigDecimal(0);

		BigDecimal discountValWithoutPercent = new BigDecimal(0);

		BigDecimal breakValue = new BigDecimal(0);

		String discountCatagory = "";
		String discountedPrice_str = "0";
		String discountedQty_str = "0";
		String discountVal_str = "0";
		String discountQty_str = "0";

		String discountValWithoutPercent_str = "0";
		int discountSchemaBreak_id = 0;// 14 June 10
		if (discountVector != null && discountVector.size() > 0) {
			// System.out.println("discountVector^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^"+discountVector.size());
			discountedPrice_str = (String) discountVector.get(0);
			discountedQty_str = (String) discountVector.get(1);
			discountVal_str = (String) discountVector.get(2);
			discountQty_str = (String) discountVector.get(3);
			discountValWithoutPercent_str = (String) discountVector.get(6);

			discountedPrice = new BigDecimal(discountedPrice_str);
			discountedQty = new BigDecimal(discountedQty_str);
			discountVal = new BigDecimal(discountVal_str);
			discountQty = new BigDecimal(discountQty_str);

			discountValWithoutPercent = new BigDecimal(discountValWithoutPercent_str);
		} else {
			discountVector = new Vector();
			discountedPrice = Price;
			discountedQty = Qty;
		}

		// ===================by ayesha for cash commission
		BigDecimal actPrice = Env.ZERO;
		if (discountVector != null && discountVector.size() > 0) {
			System.out.println("discountVector^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^" + discountVector.size());
			String actPrice_str = (String) discountVector.get(9);
			actPrice = new BigDecimal(actPrice_str);
		} else {
			actPrice = Price;
		}
		// end

		int discountCombination = getDiscountCombination();
		BigDecimal onehundred = new BigDecimal(100);
		BigDecimal multiplier = new BigDecimal(0);
		BigDecimal dividant = new BigDecimal(0);
		BigDecimal newPrice = new BigDecimal(0);
		BigDecimal convertedDiscountVal = new BigDecimal(0);

		BigDecimal Amt = Price.multiply(Qty);
		BigDecimal discount_qty = new BigDecimal(0);

		// System.out.println("discountCombination~~~~~~~~~~~~~~~~~~^"+discountCombination);

		boolean isPercentBased = false;
		boolean IsProductBased = false;

		switch (discountCombination) {
		case 11:
			// FD_BP----------------Flat discount Bussiness partner

			System.out.println("-----b4------FD_BP 1---Price::" + Price + "--------discountedPrice::" + discountedPrice
					+ "-----discount::" + discount + "-----discountVal:" + discountVal + "-----discount_qty::"
					+ discount_qty + "");
			discount = BPartnerFlatDiscount;

			if (BPartner_IsPercentBased) {
				multiplier = (onehundred).subtract(discount);
				// Muntasim 11 May
				// multiplier = multiplier.divide(onehundred, 6, BigDecimal.ROUND_HALF_UP);
				multiplier = multiplier.divide(onehundred, 3, BigDecimal.ROUND_HALF_UP);
				Amt = Amt.multiply(multiplier);
				// Muntasim 11 May
				// newPrice=Amt.divide(Qty, 6, BigDecimal.ROUND_HALF_UP);//new total amt ke Qty
				// dia vaag kore new price ber kora hosse
				newPrice = Amt.divide(Qty, 3, BigDecimal.ROUND_HALF_UP);// new total amt ke Qty dia vaag kore new price
																		// ber kora hosse
			} else {
				// Amt=Amt.subtract(discount);
				// Muntasim 11 May
				// dividant=discount.divide(Qty, 1000, BigDecimal.ROUND_HALF_UP);
				dividant = discount.divide(Qty, 3, BigDecimal.ROUND_HALF_UP);
				newPrice = Price.subtract(dividant);
				Amt = newPrice.multiply(Qty);
			}

			discountedPrice = newPrice;

			/***************/
			discount = Price.subtract(newPrice);
			convertedDiscountVal = getPercentedValue(Price, discount);
			discountVal = discountVal.add(convertedDiscountVal);
			/***************/

			/******/
			discountValWithoutPercent = (Price.multiply(Qty)).subtract(newPrice.multiply(Qty));
			/*******/
			// System.out.println("-----after------FD_BP
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:"+discountVal+"-----discount_qty::"+discount_qty+"");
			discountCatagory = "V";
			break;
		case 01:
			// FD_V_P-----------------Flat discount Value Based Percent

			// System.out.println("-----b4------FD_V_P
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");
			discount = getFlatDiscount();

			multiplier = (onehundred).subtract(discount);
			// Muntasim 11 May
			// multiplier = multiplier.divide(onehundred, 6, BigDecimal.ROUND_HALF_UP);
			multiplier = multiplier.divide(onehundred, 3, BigDecimal.ROUND_HALF_UP);
			Amt = Amt.multiply(multiplier);
			// Muntasim 11 May
			// newPrice=Amt.divide(Qty, 6, BigDecimal.ROUND_HALF_UP);//new total amt ke Qty
			// dia vaag kore new price ber kora hosse
			newPrice = Amt.divide(Qty, 3, BigDecimal.ROUND_HALF_UP);// new total amt ke Qty dia vaag kore new price ber
																	// kora hosse

			discountedPrice = newPrice;

			/***************/
			discount = Price.subtract(newPrice);
			convertedDiscountVal = getPercentedValue(Price, discount);
			discountVal = discountVal.add(convertedDiscountVal);
			/***************/

			/******/
			discountValWithoutPercent = (Price.multiply(Qty)).subtract(newPrice.multiply(Qty));
			/*******/

			// System.out.println("-----after------FD_V_P
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");
			discountCatagory = "V";
			break;
		case 00:

			// FD_V_WP----------------Flat discount Value Based Without Percent
			discount = getFlatDiscount();
			// System.out.println("-----b4------FD_V_WP
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"Amt::"+Amt);
			/*
			 * if price 25 tk and flat discount 7 if ordered Qty=17 then dividand=7/17 new
			 * price=25-7/17 and total amt=(25-7/17)*17
			 * 
			 */
			// System.out.println("-----b4------FD_V_WP
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"Amt::"+Amt);

			// Muntasim 11 May
			// dividant=discount.divide(Qty, 20, BigDecimal.ROUND_HALF_UP);
			dividant = discount.divide(Qty, 3, BigDecimal.ROUND_HALF_UP);
			newPrice = Price.subtract(dividant);
			Amt = newPrice.multiply(Qty);
			// System.out.println("-----b4------FD_V_WP
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"Amt::"+Amt+"newPrice::"+newPrice);
			discountedPrice = newPrice;

			/***************/
			discount = Price.subtract(newPrice);
			convertedDiscountVal = getPercentedValue(Price, discount);
			discountVal = discountVal.add(convertedDiscountVal);
			/***************/

			/******/
			discountValWithoutPercent = (Price.multiply(Qty)).subtract(newPrice.multiply(Qty));
			/*******/

			// System.out.println("-----after------FD_V_WP
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");
			discountCatagory = "V";
			break;
		case 100:
			// BD_VV ------Break Discount Value/Value

//        	Price Breaks
			// System.out.println("-----b4------BD_VV
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");
			getBreaks(false);
			for (int i = 0; i < m_breaks.length; i++) {
				MDiscountSchemaBreak br = m_breaks[i];
				if (!br.isActive())
					continue;

				// Criteria apply
				if (!br.applies(Amt, M_Product_ID, M_Product_Category_ID)) {
					log.finer("No: " + br);
					continue;
				} else {
					// Line applies
					// System.out.println("Line applies");
					// System.out.println("br.getBreakValue()"+br.getBreakValue());
					discountSchemaBreak_id = br.getM_DiscountSchemaBreak_ID(); // 14 Jun 10
					breakValue = br.getBreakValue();

					if (br.isBPartnerFlatDiscount()) {
						discount = BPartnerFlatDiscount;
						isPercentBased = BPartner_IsPercentBased;
					} else {
						discount = br.getBreakDiscount();
						isPercentBased = br.get_ValueAsBoolean("ispercentbased");
						IsProductBased = br.get_ValueAsBoolean("isproductBased");// rifat added
					}

				}
			} // for all breaks

			/*
			 * Rifat aded 24-14-2014 for set discount with product base.
			 */
			if (IsProductBased) {
				if (breakValue.compareTo(Env.ZERO) == 1) {
					BigDecimal total = Qty.multiply(Price);
					discountQty = total.divide(breakValue, 5, BigDecimal.ROUND_HALF_UP);
				} else {
					discountQty = Env.ZERO;
				}
				discountCatagory = "QQ";
				break;
			}

			// end Rifat

			if (isPercentBased) {
//	    		multiplier = (onehundred).subtract(discount);
//    			multiplier = multiplier.divide(onehundred, 6, BigDecimal.ROUND_HALF_UP);
//    			Amt = Amt.multiply(multiplier);
				/*
				 * 5 % discount so new amt is (100-5)*Amt/100
				 */
				multiplier = (onehundred).subtract(discount);
				multiplier = multiplier.multiply(Amt);
				// Muntasim 11 May
				// Amt= multiplier.divide(onehundred, 6, BigDecimal.ROUND_HALF_UP);
				Amt = multiplier.divide(onehundred, 3, BigDecimal.ROUND_HALF_UP);
				// System.out.println("Amt"+Amt);
			} else {
				/*
				 * this code has been blocked on 23 sep
				 */

//				//my codee 3 aug
//				if(breakValue.compareTo(Env.ZERO)!=0)
//				{				
//					BigDecimal discountMultiplier = new BigDecimal(0);
//					/*
//					 *  (Amt)*discountValue/breakValue
//					 */
//					//System.out.println("discount:b4:"+discount);
//					discountMultiplier =discount.multiply(Amt);
//					//System.out.println("discountMultiplier::"+discountMultiplier);					
//					discount= discountMultiplier .divide(breakValue,0,BigDecimal.ROUND_HALF_DOWN); // (discountedQty)/breakQty
//					//System.out.println("discount:aftr:"+discount);
//				}
//				else
//				{
//					//discount= discount;
//				}

				Amt = Amt.subtract(discount);
			}
			// Muntasim 11 May
			// newPrice=Amt.divide(Qty, 6, BigDecimal.ROUND_HALF_UP);//new total amt ke Qty
			// dia vaag kore new price ber kora hosse
			newPrice = Amt.divide(Qty, 3, BigDecimal.ROUND_HALF_UP);// new total amt ke Qty dia vaag kore new price ber
																	// kora hosse
			discountedPrice = newPrice;

			/***************/
			discount = Price.subtract(newPrice);
			convertedDiscountVal = getPercentedValue(Price, discount);
			discountVal = discountVal.add(convertedDiscountVal);
			/***************/

			/******/
			discountValWithoutPercent = (Price.multiply(Qty)).subtract(newPrice.multiply(Qty));
			/*******/

			// System.out.println("-----after------BD_VV
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");
			discountCatagory = "VV";
			break;

		case 101:
			// BD_VQ------Break Discount Value/Quantity

//        	Price Breaks
			// System.out.println("-----------BD_VQ 1-------------");
			// System.out.println("-----b4------BD_VQ
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");
			getBreaks(false);
			for (int i = 0; i < m_breaks.length; i++) {
				MDiscountSchemaBreak br = m_breaks[i];
				if (!br.isActive())
					continue;

				// Criteria apply
				if (!br.applies(Amt, M_Product_ID, M_Product_Category_ID)) {
					log.finer("No: " + br);
					continue;
				} else {
					// Line applies
					// System.out.println("Line applies");
					// System.out.println("br.getBreakValue()"+br.getBreakValue());
					discountSchemaBreak_id = br.getM_DiscountSchemaBreak_ID(); // 14 Jun 10
					breakValue = br.getBreakValue();

					if (br.isBPartnerFlatDiscount()) {
						discount = BPartnerFlatDiscount;
						isPercentBased = BPartner_IsPercentBased;
					} else {
						discount = br.getBreakDiscount();
 						
						isPercentBased = br.get_ValueAsBoolean("ispercentbased");
						IsProductBased = br.get_ValueAsBoolean("isproductBased");// rifat added
					}
					log.finer("Yes: " + br);
				}
			} // for all breaks

			/*
			 * Rifat aded 24-14-2014 for set discount with product base.
			 * 
			 * if(IsProductBased){ //IsProductBased=br.IsProductBased();//rifat added
			 * discountQty=Env.ZERO; ; discountCatagory="QQ"; break; }
			 */
			// end Rifat

			if (isPercentBased) {
				/*
				 * Example: 5% discount then calculation is 100------5 1------(5/100)
				 * x------(5/100)*x so discount_qty=(5/100)*x
				 */
				multiplier = Qty.multiply(discount);// discount*qty
				discount_qty = multiplier.divide(onehundred, 0, BigDecimal.ROUND_HALF_UP);//// discount*qty/100
			} else {
				/*
				 * Example: 5 discount then calculation is discount_qty=x
				 */

//				
//				if(breakValue.compareTo(Env.ZERO)!=0)
//				{				
//					BigDecimal discountMultiplier = new BigDecimal(0);
//					/*
//					 *  (Amt)*discount/breakValue
//					 */
//					//System.out.println("discount_qty:b4:"+discount_qty);
//					discountMultiplier =discount.multiply(Amt);
//					//System.out.println("discountMultiplier::"+discountMultiplier);					
//					//discount_qty= discountMultiplier .divide(breakValue,0,BigDecimal.ROUND_HALF_DOWN); // (discountedQty)/breakQty
//					discount_qty= discountMultiplier .divide(breakValue,0,BigDecimal.ROUND_FLOOR); // (discountedQty)/breakQty
//					//System.out.println("discount_qty:aftr:"+discount_qty);
//				}
//				else
//				{
//					discount_qty= discount;
//				}
				discount_qty = discount;
			}

			discountQty = discountQty.add(discount_qty);
			discountCatagory = "VQ";

			// System.out.println("-----after------BD_VQ
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");

			break;
		case 110:
			// BD_QQ------Break Discount Quantity/Quantity
//        	Price Breaks
			// System.out.println("-----b4------BD_QQ
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");

			getBreaks(false);
			for (int i = 0; i < m_breaks.length; i++) {
				MDiscountSchemaBreak br = m_breaks[i];
				if (!br.isActive())
					continue;

				// System.out.println("Qty: " + Qty);
				// Criteria apply
				if (!br.applies(Qty, M_Product_ID, M_Product_Category_ID)) {
					System.out.println("Line NOT applies");
					// System.out.println("No: " + br);
					log.finer("No: " + br);
					continue;
				} else {
					// Line applies
					System.out.println("Line applies");
					System.out.println("br.getBreakValue()" + br.getBreakValue());
					discountSchemaBreak_id = br.getM_DiscountSchemaBreak_ID(); // 14 Jun 10
					breakValue = br.getBreakValue();

					if (br.isBPartnerFlatDiscount()) {
						discount = BPartnerFlatDiscount;
						isPercentBased = BPartner_IsPercentBased;
					} else {
						discount = br.getBreakDiscount();
 						
						isPercentBased = br.get_ValueAsBoolean("ispercentbased");
						IsProductBased = br.get_ValueAsBoolean("isproductBased");// rifat added
					}
					log.finer("Yes: " + br);
				}
			} // for all breaks

			/*
			 * Rifat aded 24-14-2014 for set discount with product base.
			 */
			if (IsProductBased) {
				if (breakValue.compareTo(Env.ZERO) == 1) {
					// BigDecimal total=Qty.multiply(Price);
					discountQty = Qty.divide(breakValue, 5, BigDecimal.ROUND_HALF_UP);

				} else {
					discountQty = Env.ZERO;
				}
				discountCatagory = "QQ";
				break;
			}

			// end Rifat

			if (isPercentBased) {
				/*
				 * Example: 5% discount then calculation is 100------5 1------(5/100)
				 * x------(5/100)*x so discount_qty=(5/100)*x
				 */
				// multiplier = multiplier.divide(onehundred, 0, BigDecimal.ROUND_HALF_UP);
				multiplier = Qty.multiply(discount);// discount*qty
				// System.out.println("multiplier:::"+multiplier);
				discount_qty = multiplier.divide(onehundred, 0, BigDecimal.ROUND_HALF_UP); // (discount*qty)/100
				// System.out.println("discount_qty:::"+discount_qty);
			} else {
				/*
				 * Example: 5 discount then calculation is discount_qty=x
				 */
				// discountedQty

				// System.out.println("breakValue::"+breakValue);
//				if(breakValue.compareTo(Env.ZERO)!=0)
//				{	
//					BigDecimal discountMultiplier = new BigDecimal(0);
//					/*
//					 *  (discountedQty)*discount/breakQty
//					 */
//					//System.out.println("discount_qty:b4:"+discount_qty);
//					discountMultiplier =discount.multiply(discountedQty);
////					//System.out.println("discountMultiplier::"+discountMultiplier);					
//					//discount_qty= discountMultiplier .divide(breakValue,0,BigDecimal.ROUND_HALF_DOWN); // (discountedQty)/breakQty
//					discount_qty= discountMultiplier .divide(breakValue,0,BigDecimal.ROUND_FLOOR); // (discountedQty)/breakQty
//					//System.out.println("discount_qty:aftr:"+discount_qty);
//				}
//				else
//				{
//					discount_qty= discount;
//				}

				discount_qty = discount;
				// System.out.println("discount_qty::"+discount_qty);
			}
			// System.out.println("discountQty:::::::::1::::::::"+discountQty);
			discountQty = discountQty.add(discount_qty);
			// System.out.println("discountQty:::::::::2::::::::"+discountQty);
			discountCatagory = "QQ";

			// System.out.println("-----after---BD_QQ
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");
			break;
		case 111:
			// BD_QV------Break Discount Quantity/Value
//        	Price Breaks
			// System.out.println("-----b4------BD_QV
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");

			// System.out.println("-----------BD_QV 1-----Price::"+Price+"--------");
			getBreaks(false);

			for (int i = 0; i < m_breaks.length; i++) {
				MDiscountSchemaBreak br = m_breaks[i];
				if (!br.isActive())
					continue;

				// Criteria apply
				if (!br.applies(Qty, M_Product_ID, M_Product_Category_ID)) {
					// System.out.println("-----------BD_QV NOT APPLICABLE-----Qty::"+Qty+"---");
					log.finer("No: " + br);
					continue;
				} else {
					// System.out.println("-----------BD_QV APPLICABLE-----Qty::"+Qty+"---");
					// Line applies
					// System.out.println("Line applies");
					// System.out.println("br.getBreakValue()"+br.getBreakValue());
					discountSchemaBreak_id = br.getM_DiscountSchemaBreak_ID(); // 14 Jun 10
					breakValue = br.getBreakValue();

					if (br.isBPartnerFlatDiscount()) {
						/**
						 * Rifat added 07-01-2023 for set discount with FlatDiscount. Mail Sub: Add some
						 * changes to manage feed transport commission..
						 */
						if (BPartnerFlatDiscount.signum() == 0) {
							throw new AdempiereException(
									Msg.getMsg(getCtx(), "BPartner Transport Discount Not Found for this WH"));
						}
						if (BPartnerFlatDiscount.signum() == -1) {// manually assign
							BPartnerFlatDiscount = Env.ZERO;
						}
						// Rifat END

						/**
						 * Rifat aded 30-05-2016 for set discount with product base. Mail Sub: Posting
						 * the increment of Floating Fish Feed Transport Discount @ 20% in ERP.
						 */
						// int Floating_Fish_FeedCategory_ID=getFloating_Fish_FeedCategory();
						// //===blocked by Shusmita on 2023-09-05
						MProduct product = new MProduct(Env.getCtx(), M_Product_ID, null);
						int Floating_Fish_FeedCategory_ID = getFloating_Fish_FeedCategory(
								product.getM_Product_Category_ID()); //// ===Added by Shusmita on 2023-09-05
						if (product.getM_Product_Category_ID() == Floating_Fish_FeedCategory_ID) {
							discount = BPartnerFlatDiscount
									.add(BPartnerFlatDiscount.multiply(additional_Transport_Discount));
						} else {
							discount = BPartnerFlatDiscount;
						}
						isPercentBased = BPartner_IsPercentBased;
					} else {
						discount = br.getBreakDiscount();
 						
						isPercentBased = br.get_ValueAsBoolean("ispercentbased");
						IsProductBased = br.get_ValueAsBoolean("isproductBased");// rifat added
					}
				}
			} // for all breaks
			/*
			 * Rifat aded 24-14-2014 for set discount with product base.
			 * 
			 * if(IsProductBased){ //IsProductBased=br.IsProductBased();//rifat added
			 * discountQty=Env.ZERO; ; discountCatagory="QQ"; break; }
			 */
			// end Rifat

			if (isPercentBased) {
//	    		multiplier = (onehundred).subtract(discount);
//    			multiplier = multiplier.divide(onehundred, 6, BigDecimal.ROUND_HALF_UP);
//    			Amt = Amt.multiply(multiplier);

				// System.out.println("-----------BD_QV
				// 2---Price::"+Price+"---discount:"+discount+"-----discountVal::"+discountVal+"--");
				multiplier = (onehundred).subtract(discount);
				multiplier = multiplier.multiply(Amt);
				// Muntasim 11 May
				// Amt= multiplier.divide(onehundred, 6, BigDecimal.ROUND_HALF_UP);
				Amt = multiplier.divide(onehundred, 10, BigDecimal.ROUND_HALF_UP);
				// System.out.println("Amt"+Amt);
			} else {
				// System.out.println("-----------BD_QV
				// 3---Price::"+Price+"---discount:"+discount+"-----discountVal::"+discountVal+"--");
				// my codee 3 aug
//				if(breakValue.compareTo(Env.ZERO)!=0)
//				{				
//					BigDecimal discountMultiplier = new BigDecimal(0);
//					/*
//					 *  (Amt)*discountValue/breakValue
//					 */
//					//System.out.println("discount:b4:"+discount+"discountedQty::"+discountedQty);
//					discountMultiplier =discount.multiply(discountedQty);
//					//System.out.println("discountMultiplier::"+discountMultiplier);					
//					//discount= discountMultiplier .divide(breakValue,0,BigDecimal.ROUND_HALF_DOWN); // (discountedQty)/breakQty
//					discount= discountMultiplier .divide(breakValue,2,BigDecimal.ROUND_FLOOR); // (discountedQty)/breakQty
//					//System.out.println("discount:aftr:"+discount);
//				}
//				else
//				{
//					//discount= discount;
//				}
				// System.out.println("Amt::"+Amt+"Qty::"+Qty+"discount::"+discount);

				// my codee 6 oct
				discount = discount.multiply(Qty);

				Amt = Amt.subtract(discount);
				// System.out.println("Amt::"+Amt);
			}
			// Muntasim 11 May
			// newPrice=Amt.divide(Qty, 6, BigDecimal.ROUND_HALF_UP);//new total amt ke Qty
			// dia vaag kore new price ber kora hosse
			newPrice = Amt.divide(Qty, 10, BigDecimal.ROUND_HALF_UP);// new total amt ke Qty dia vaag kore new price ber
																		// kora hosse
			discountedPrice = newPrice;

			/***************/
			discount = Price.subtract(newPrice);
			convertedDiscountVal = getPercentedValue(Price, discount);
			discountVal = discountVal.add(convertedDiscountVal);
			/***************/

			/******/
			// System.out.println("Price::"+Price+"Qty::"+Qty+"Amt::"+Amt+"newPrice::"+newPrice);
			discountValWithoutPercent = (Price.multiply(Qty)).subtract(newPrice.multiply(Qty));
			discountValWithoutPercent = discountValWithoutPercent.setScale(1, BigDecimal.ROUND_CEILING);
			// System.out.println("discountValWithoutPercent::"+discountValWithoutPercent);
			/*******/

			// System.out.println("-----------BD_QV
			// 5--Price::"+Price+"----newPrice::"+newPrice+"----discountedPrice:"+discountedPrice);
			// System.out.println("-----after------BD_QV
			// 1---Price::"+Price+"--------discountedPrice::"+discountedPrice+"-----discount::"+discount+"-----discountVal:-"+discountVal+"-----discount_qty::"+discount_qty+"");

			discountCatagory = "QV";
			break;

		// ============by ayesha for cash discount
		case 1111:
			System.out.println("-----------BD_CC 1-----VPrice::" + Price + "--------");
			System.out.println("-----------BD_CC 1-----MainPrice::" + actPrice + "--------");

			getBreaks(false);

			for (int i = 0; i < m_breaks.length; i++) {
				MDiscountSchemaBreak br = m_breaks[i];
				if (!br.isActive())
					continue;

				// Criteria apply
				if (!br.applies(Qty, M_Product_ID, M_Product_Category_ID)) {
					// System.out.println("-----------BD_QV NOT APPLICABLE-----Qty::"+Qty+"---");
					log.finer("No: " + br);
					continue;
				} else {
					// System.out.println("-----------BD_QV APPLICABLE-----Qty::"+Qty+"---");
					// Line applies
					// System.out.println("Line applies");
					// System.out.println("br.getBreakValue()"+br.getBreakValue());
					discountSchemaBreak_id = br.getM_DiscountSchemaBreak_ID(); // 14 Jun 10
					breakValue = br.getBreakValue();

					if (br.isBPartnerFlatDiscount()) {
						/**
						 * Rifat added 07-01-2023 for set discount with FlatDiscount. Mail Sub: Add some
						 * changes to manage feed transport commission..
						 */
						if (BPartnerFlatDiscount.signum() == 0) {
							throw new AdempiereException(
									Msg.getMsg(getCtx(), "BPartner Transport Discount Not Found for this WH"));
						}
						if (BPartnerFlatDiscount.signum() == -1) {// manually assign
							BPartnerFlatDiscount = Env.ZERO;
						}
						// Rifat END

						/**
						 * Rifat aded 30-05-2016 for set discount with product base. Mail Sub: Posting
						 * the increment of Floating Fish Feed Transport Discount @ 20% in ERP.
						 */
						// int Floating_Fish_FeedCategory_ID=getFloating_Fish_FeedCategory();
						// //===blocked by shusmita
						MProduct product = new MProduct(Env.getCtx(), M_Product_ID, null);
						int Floating_Fish_FeedCategory_ID = getFloating_Fish_FeedCategory(
								product.getM_Product_Category_ID()); // ===Added by Shusmita on 2023-09-05
						if (product.getM_Product_Category_ID() == Floating_Fish_FeedCategory_ID) {
							discount = BPartnerFlatDiscount
									.add(BPartnerFlatDiscount.multiply(additional_Transport_Discount));
						} else {
							discount = BPartnerFlatDiscount;
						}
						isPercentBased = BPartner_IsPercentBased;
					} else {
						discount = br.getBreakDiscount();
 						
						isPercentBased = br.get_ValueAsBoolean("ispercentbased");
						IsProductBased = br.get_ValueAsBoolean("isproductBased");// rifat added
					}
				}
			} // for all breaks

			BigDecimal actualAmt = actPrice.multiply(Qty);
			System.out.println("Amt" + actualAmt);
			Amt = actPrice.multiply(Qty);

			if (isPercentBased) {
				multiplier = (onehundred).subtract(discount);
				multiplier = multiplier.multiply(Amt);
				Amt = multiplier.divide(onehundred, 10, BigDecimal.ROUND_HALF_UP);
				System.out.println("Amt" + Amt);
			} else {

				discount = discount.multiply(Qty);
				Amt = Amt.subtract(discount);
				System.out.println("Amt::" + Amt);
			}
			// Muntasim 11 May
			// newPrice=Amt.divide(Qty, 6, BigDecimal.ROUND_HALF_UP);//new total amt ke Qty
			// dia vaag kore new price ber kora hosse
			newPrice = Amt.divide(Qty, 10, BigDecimal.ROUND_HALF_UP);// new total amt ke Qty dia vaag kore new price ber
																		// kora hosse

			/***************/
			discount = actPrice.subtract(newPrice);
			convertedDiscountVal = getPercentedValue(actPrice, discount);
			discountVal = discountVal.add(convertedDiscountVal);
			System.out.println("discount ::" + discount);
			/***************/
			if (discountedPrice != null && discountedPrice.compareTo(Env.ZERO) == 1) {
				discountedPrice = discountedPrice.subtract(discount);
			} else {
				discountedPrice = newPrice;
			}
			// discountedPrice=discountedPrice.subtract(discount);
			System.out.println("discountedPrice ::" + discountedPrice);
			/******/
			// System.out.println("Price::"+Price+"Qty::"+Qty+"Amt::"+Amt+"newPrice::"+newPrice);
			discountValWithoutPercent = (actPrice.multiply(Qty)).subtract(newPrice.multiply(Qty));
			discountValWithoutPercent = discountValWithoutPercent.setScale(1, BigDecimal.ROUND_CEILING);
			// System.out.println("discountValWithoutPercent::"+discountValWithoutPercent);
			/*******/

			// System.out.println("-----------BD_QV
			// 5--Price::"+Price+"----newPrice::"+newPrice+"----discountedPrice:"+discountedPrice);
			System.out.println("-----after------BD_CC 1---Price::" + Price + "--------discountedPrice::"
					+ discountedPrice + "-----discount::" + discount + "-----discountVal:-" + discountVal
					+ "-----discount_qty::" + discount_qty + "");

			discountCatagory = "CC";
			break;
		// end

		default:
			// System.out.println("###################Default########################");
		}// switch end

		discountVector.clear();

		// System.out.println("---000000000000---discountedPrice::"+discountedPrice+"-------discountedQty::"+discountedQty+"-----discountVal::"+discountVal+"-----------discountQty::"+discountQty+"---"+"discountValWithoutPercent::"+discountValWithoutPercent);

		discountVector.add(0, "" + discountedPrice);
		discountVector.add(1, "" + discountedQty);
		discountVector.add(2, "" + discountVal);
		discountVector.add(3, "" + discountQty);
		discountVector.add(4, "" + discountCatagory);
		discountVector.add(5, null);
		discountVector.add(6, "" + discountValWithoutPercent);
		discountVector.add(7, null);// 25 Jan 10
		discountVector.add(8, IsProductBased);// 25 Jan 10 Rifat
		discountVector.add(9, "" + actPrice);// 25 sept 22 Ayesha
		setM_DiscountSchemaBreak_ID(discountSchemaBreak_id); // 14 Jun 10

		return discountVector;
	} // compute Discount

	/*
	 * 
	 * get discount combinations
	 * 
	 */
	public int getDiscountCombination() {
		int retVal = 0;

		// System.out.println("getDiscountType():::::::"+getDiscountType());

		if (DISCOUNTTYPE_FlatPercent.equals(getDiscountType())) {
			if (isBPartnerFlatDiscount()) {
				// FD_BP----------------Flat discount Bussiness partner
				retVal = 11;
			}
			if (!isBPartnerFlatDiscount() && isPercentBased()) {
				// FD_V_P-----------------Flat discount Value Based Percent
				retVal = 01;
			} else if (!isBPartnerFlatDiscount() && !isPercentBased()) {
				// FD_V_WP----------------Flat discount Value Based Without Percent
				retVal = 00;
			}
		} else if (DISCOUNTTYPE_Breaks.equals(getDiscountType())) {
			if (!isQuantityBased() && !isMixed()) {
				// BD_VV ------Break Discount Value/Value
				retVal = 100;
			} else if (!isQuantityBased() && isMixed()) {
				// BD_VQ------Break Discount Value/Quantity
				retVal = 101;
			} else if (isQuantityBased() && !isMixed()) {
				// BD_QQ------Break Discount Quantity/Quantity
				retVal = 110;
			} else if (isQuantityBased() && isMixed()) {
				// BD_QV------Break Discount Quantity/Value
				retVal = 111;
			}
		}

		// ===========by ayesha for Cash Commission
		if (isBaseAmt()) {
			retVal = 1111;
		}
		// end

		// System.out.println("isActive()::"+isActive());
		// discount schema is not active,so no discount combination
		if (!isActive()) {
			retVal = -1;
		}
		return retVal;
	}

	/**
	 * getPercentedValue
	 * 
	 * @param BigDecimal price
	 * @param BigDecimal discount
	 * @return BigDecimal val if price 300 then discount val 2 1------- 2/300
	 *         100--------- (2/300)*100
	 *
	 *
	 */

	public BigDecimal getPercentedValue(BigDecimal price, BigDecimal discount) {
		BigDecimal val = Env.ZERO;
		BigDecimal onehundred = new BigDecimal(100);

		// System.out.println("price::"+price+"discount::"+discount);
		BigDecimal multiplier = Env.ZERO;
		if (price.compareTo(Env.ZERO) > 0) {
			multiplier = discount;
			// Muntasim 11 May
			// multiplier = multiplier.divide(price, 6, BigDecimal.ROUND_HALF_DOWN);
			multiplier = multiplier.divide(price, 3, BigDecimal.ROUND_HALF_DOWN);
		}
		// System.out.println("multiplier::"+multiplier);
		val = multiplier.multiply(onehundred);
		// System.out.println("val::"+val);
		return val;
	}

	// Muntasim 281208 End
	// The original Calculate Discount method was overloaded to implement KFG
	// discounts.
	////////////////////////////////////////////////////////////

	/**
	 * Is the Date in the Valid Range
	 * 
	 * @param date date
	 * @return true if valid
	 * @author Muntasim
	 */
	public boolean isDateValid(Timestamp date) {
		if (date == null)
			return false;

		/*
		 * blocked by ayesha as like KFIL, date checking will be done in discount
		 * assignment, @13apr2023 if (getValidFrom() != null &&
		 * date.before(getValidFrom())) return false; if (getValidTo() != null &&
		 * date.after(getValidTo())) return false;
		 */
		return true;
	} // isDateValid

	// 21 Jan 10
	public int getM_DiscountSchemaBreak_ID() {
		return m_DiscountSchemaBreak_ID;
	}

	// 21 Jan 10
	public void setM_DiscountSchemaBreak_ID(int m_discountSchemaBreak_ID) {
		m_DiscountSchemaBreak_ID = m_discountSchemaBreak_ID;
	}

	/**
	 * Rifat aded 30-05-2016 for set discount with product base. Mail Sub: Posting
	 * the increment of Floating Fish Feed Transport Discount @ 20% in ERP.
	 * 
	 */
	private int getFloating_Fish_FeedCategory(int prodcategory_ID) { // prodcategory_ID parameter is added by shusmita
																		// on 2023-09-05

		int M_Product_category_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// or value='Fish Feed (Floating - Oil Coated)' is added by shusmita on
		// 2023-08-13
		sql.append(" select M_Product_category_ID from M_Product_category" + " where AD_Client_ID=" + AD_Client_ID + ""
				+ " And (value='Fish Feed -Floating' or value='Fish Feed (Floating - Oil Coated)')"
				+ " AND M_Product_category_ID =" + prodcategory_ID // ===Added by Shusmita on 2023-09-05
		);

		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				M_Product_category_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return M_Product_category_ID;
	}

	// ##################### End: T20 ####################

	/** Column name IsPercentBased */
	public static final String COLUMNNAME_IsPercentBased = "IsPercentBased";

	/** Column name ValidTo */
	public static final String COLUMNNAME_ValidTo = "ValidTo";

	public static final String COLUMNNAME_C_Charge_ID = "C_Charge_ID";

	/**
	 * Rifat blocked for heldup amt create new line Date 22 Mar 2021
	 *
	 */
	/** Column name HeldUpCharge_ID */
	public static final String COLUMNNAME_HeldUpCharge_ID = "HeldUpCharge_ID";

	/** Column name HeldUpCharge_ID */
	public static final String COLUMNNAME_HeldUpPayableCharge_ID = "HeldUpPayableCharge_ID";

	// rifat end
	// ##################### End: T20 ####################

	// =============== by ayesha
	/** Column name M_DiscountType_ID */
	public static final String COLUMNNAME_M_DiscountType_ID = "M_DiscountType_ID";

	/** Column name IsBaseAmt */
	public static final String COLUMNNAME_IsBaseAmt = "IsBaseAmt";

	//
	public static final String COLUMNNAME_IsMixed = "IsMixed";

	//
	////////////////////////////// m
	// Muntasim 281208
	/**
	 * Set Mixed based.
	 * 
	 * @param IsMixed
	 */
	public void setIsMixed(boolean IsMixed) {
		set_Value(COLUMNNAME_IsMixed, Boolean.valueOf(IsMixed));
	}

	/**
	 * Get Mixed based.
	 * 
	 * @return Trade discount break level based on Mixed (not value)
	 */
	public boolean isMixed() {
		Object oo = get_Value(COLUMNNAME_IsMixed);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Percent based.
	 * 
	 * @param IsPercentBased discount based on Percent
	 */
	public void setIsPercentBased(boolean IsPercentBased) {
		set_Value(COLUMNNAME_IsPercentBased, Boolean.valueOf(IsPercentBased));
	}

	/**
	 * Get Percent based.
	 * 
	 * @return discount based on Percent
	 */
	public boolean isPercentBased() {
		Object oo = get_Value(COLUMNNAME_IsPercentBased);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Valid to.
	 * 
	 * @param ValidTo
	 * @author Muntasim Valid to including this date (last day)
	 */
	public void setValidTo(Timestamp ValidTo) {
		set_Value(COLUMNNAME_ValidTo, ValidTo);
	}

	/**
	 * Get Valid to.
	 * 
	 * @author Muntasim
	 * @return Valid to including this date (last day)
	 */
	public Timestamp getValidTo() {
		return (Timestamp) get_Value(COLUMNNAME_ValidTo);
	}

	/**
	 * Set Charge.
	 * 
	 * @param C_Charge_ID Charge
	 */
	public void setC_Charge_ID(int C_Charge_ID) {
		if (C_Charge_ID < 1)
			set_Value(COLUMNNAME_C_Charge_ID, null);
		else
			set_Value(COLUMNNAME_C_Charge_ID, Integer.valueOf(C_Charge_ID));
	}

	/**
	 * Get Order.
	 * 
	 * @return Order
	 */
	public int getC_Charge_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_C_Charge_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Rifat blocked for heldup amt create new line Date 22 Mar 2021
	 *
	 */
	public org.compiere.model.I_C_Charge getHeldUpCharge() throws RuntimeException {
		return (org.compiere.model.I_C_Charge) MTable.get(getCtx(), org.compiere.model.I_C_Charge.Table_Name)
				.getPO(getHeldUpCharge_ID(), get_TrxName());
	}

	/**
	 * Set HeldUp Charge.
	 * 
	 * @param HeldUpCharge_ID Additional document charges
	 */
	public void setHeldUpCharge_ID(int HeldUpCharge_ID) {
		if (HeldUpCharge_ID < 1)
			set_Value(COLUMNNAME_HeldUpCharge_ID, null);
		else
			set_Value(COLUMNNAME_HeldUpCharge_ID, Integer.valueOf(HeldUpCharge_ID));
	}

	/**
	 * Get HeldUp Charge.
	 * 
	 * @return Additional document charges
	 */
	public int getHeldUpCharge_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HeldUpCharge_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public org.compiere.model.I_C_Charge getHeldUpPayableCharge() throws RuntimeException {
		return (org.compiere.model.I_C_Charge) MTable.get(getCtx(), org.compiere.model.I_C_Charge.Table_Name)
				.getPO(getHeldUpPayableCharge_ID(), get_TrxName());
	}

	/**
	 * Set HeldUp Charge.
	 * 
	 * @param HeldUpCharge_ID Additional document charges
	 */
	public void setHeldUpPayableCharge_ID(int HeldUpPayableCharge_ID) {
		if (HeldUpPayableCharge_ID < 1)
			set_Value(COLUMNNAME_HeldUpPayableCharge_ID, null);
		else
			set_Value(COLUMNNAME_HeldUpPayableCharge_ID, Integer.valueOf(HeldUpPayableCharge_ID));
	}

	/**
	 * Get HeldUp Charge.
	 * 
	 * @return Additional document charges
	 */
	public int getHeldUpPayableCharge_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HeldUpPayableCharge_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}
	///////////////////////////////////////////////////////////
	// ##################### End: T20 ####################

	// =============== by ayesha

	public I_M_DiscountType getM_DiscountType() throws RuntimeException {
		return (I_M_DiscountType) MTable.get(getCtx(), I_M_DiscountType.Table_Name).getPO(getM_DiscountType_ID(),
				get_TrxName());
	}

	/**
	 * Set M_DiscountType.
	 * 
	 * @param M_DiscountType_ID M_DiscountType
	 */
	public void setM_DiscountType_ID(int M_DiscountType_ID) {
		if (M_DiscountType_ID < 1)
			set_Value(COLUMNNAME_M_DiscountType_ID, null);
		else
			set_Value(COLUMNNAME_M_DiscountType_ID, Integer.valueOf(M_DiscountType_ID));
	}

	/**
	 * Get M_DiscountType.
	 * 
	 * @return M_DiscountType
	 */
	public int getM_DiscountType_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_DiscountType_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Base Amount.
	 * 
	 * @param IsBaseAmt Base Amount
	 */
	public void setIsBaseAmt(boolean IsBaseAmt) {
		set_Value(COLUMNNAME_IsBaseAmt, Boolean.valueOf(IsBaseAmt));
	}

	/**
	 * Get Base Amount.
	 * 
	 * @return Base Amount
	 */
	public boolean isBaseAmt() {
		Object oo = get_Value(COLUMNNAME_IsBaseAmt);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}
	
	public MDiscountSchemaBreak[] getBreaks(boolean reload)
	{
		if (m_breaks != null && !reload)
			return m_breaks;
		
		String sql = "SELECT * FROM M_DiscountSchemaBreak WHERE M_DiscountSchema_ID=? ORDER BY SeqNo";
		ArrayList<MDiscountSchemaBreak> list = new ArrayList<MDiscountSchemaBreak>();
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			pstmt.setInt (1, getM_DiscountSchema_ID());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				MDiscountSchemaBreak dsb = new MDiscountSchemaBreak(getCtx(), rs, get_TrxName());
				if (is_Immutable())
					dsb.markImmutable();
				list.add(dsb);
			}
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		m_breaks = new MDiscountSchemaBreak[list.size()];
		list.toArray (m_breaks);
		return m_breaks;
	}	//	getBreaks
	// ==================

}
