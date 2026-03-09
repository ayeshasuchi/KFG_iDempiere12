/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.callout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.base.Core;
import org.adempiere.base.IProductPricing;
import org.adempiere.model.GridTabWrapper;
import org.compiere.util.DB;
import org.compiere.util.Env;

/**
 *	Requisition Callouts
 *  @author Jorg Janke
 *  @version $Id: CalloutRequisition.java,v 1.3 2006/07/30 00:51:05 jjanke Exp $
 */
public class CalloutRequisitionExt extends CalloutEngine
{
	/**
	 *	Requisition Line - Product.
	 *		- PriceStd
	 *  @param ctx context
	 *  @param WindowNo current Window No
	 *  @param mTab Grid Tab
	 *  @param mField Grid Field
	 *  @param value New Value
	 *  @return null or error message
	 */
	public String product (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
	{
		Integer M_Product_ID = (Integer)value;
		if (M_Product_ID == null || M_Product_ID.intValue() == 0)
			return "";
		final I_M_Requisition req = GridTabWrapper.create(mTab.getParentTab(), I_M_Requisition.class);
		final I_M_RequisitionLine line = GridTabWrapper.create(mTab, I_M_RequisitionLine.class);
		setPrice(ctx, WindowNo, req, line);
		MProduct product = MProduct.get(ctx, M_Product_ID);
		line.setC_UOM_ID(product.getC_UOM_ID());

		return "";
	}	//	product

	/**
	 * Requisition line - Qty
	 * 	- Price, LineNetAmt
	 *  @param ctx context
	 *  @param WindowNo current Window No
	 *  @param mTab Grid Tab
	 *  @param mField Grid Field
	 *  @param value New Value
	 *  @return null or error message
	 */
	public String amt (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
	{
		if (isCalloutActive() || value == null)
			return "";
		
		final I_M_Requisition req = GridTabWrapper.create(mTab.getParentTab(), I_M_Requisition.class);
		final I_M_RequisitionLine line = GridTabWrapper.create(mTab, I_M_RequisitionLine.class);
		//	Qty changed - recalc price
		if (mField.getColumnName().equals(I_M_RequisitionLine.COLUMNNAME_Qty) 
			&& "Y".equals(Env.getContext(ctx, WindowNo, "DiscountSchema")))
		{
			setPrice(ctx, WindowNo, req, line);
		}

		int StdPrecision = Env.getContextAsInt(ctx, WindowNo, "StdPrecision");
		BigDecimal Qty = line.getQty();
		BigDecimal PriceActual = line.getPriceActual();
		if (log.isLoggable(Level.FINE)) log.fine("amt - Qty=" + Qty + ", Price=" + PriceActual + ", Precision=" + StdPrecision);

		//	Multiply
		BigDecimal LineNetAmt = Qty.multiply(PriceActual);
		if (LineNetAmt.scale() > StdPrecision)
			LineNetAmt = LineNetAmt.setScale(StdPrecision, RoundingMode.HALF_UP);
		line.setLineNetAmt(LineNetAmt);
		if (log.isLoggable(Level.INFO)) log.info("amt - LineNetAmt=" + LineNetAmt);
		//
		return "";
	}	//	amt

	private void setPrice(Properties ctx, int WindowNo, I_M_Requisition req, I_M_RequisitionLine line)
	{
		int C_BPartner_ID = line.getC_BPartner_ID();
		BigDecimal Qty = line.getQty();
		boolean isSOTrx = false;
		IProductPricing pp = Core.getProductPricing();
		pp.setInitialValues(line.getM_Product_ID(), C_BPartner_ID, Qty, isSOTrx, null);
		//
		int M_PriceList_ID = req.getM_PriceList_ID();
		pp.setM_PriceList_ID(M_PriceList_ID);
		int M_PriceList_Version_ID = Env.getContextAsInt(ctx, WindowNo, "M_PriceList_Version_ID");
		pp.setM_PriceList_Version_ID(M_PriceList_Version_ID);
		Timestamp orderDate = req.getDateRequired();
		pp.setPriceDate(orderDate);
		//
		line.setPriceActual(pp.getPriceStd());
		Env.setContext(ctx, WindowNo, "EnforcePriceLimit", pp.isEnforcePriceLimit() ? "Y" : "N");	//	not used
		Env.setContext(ctx, WindowNo, "DiscountSchema", pp.isDiscountSchema() ? "Y" : "N");
	}
	
	//##################### Start: T20 ##################

	//Added by Shusmita  for Requisition window
		public  String docDate (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
		{
			if (isCalloutActive()) 
				  return "";		
			Timestamp EndDate= null;
			
			if(value != null)
			{
				String general_feedValue=null;
				String generalPurchase = (String)mTab.getValue("generalPurchase");
				String feedMerchandise = (String)mTab.getValue("feedMerchandising");
				
				if(generalPurchase != null || feedMerchandise!= null ){
					if(generalPurchase != null){
						general_feedValue=generalPurchase;
					}
					else{
						if(feedMerchandise != null){
							general_feedValue=feedMerchandise;
						}
					}
				}
				else{
					mTab.fireDataStatusEEvent ("Please select either General Purchase or Feed Merchandising option.","", false);
					mTab.setValue("DateDoc", null);
					return ""; 
				}
				
				if(general_feedValue != null && general_feedValue.equals("Local Dhaka")){
					
					Timestamp docDate = (Timestamp)mTab.getValue("DateDoc");
					BigDecimal durationValue = new BigDecimal(25);
					long duration=durationValue.longValue(); // changed data type int to long
				
					if(docDate != null && duration > 0)
					{
						//long duration1=duration-1; 
						EndDate = new Timestamp(docDate.getTime() + (duration*60*60*24*1000 ));
						mTab.setValue("DateRequired", EndDate);

					}
				}
			}
			return ""; 
		}	
		
		public  String requiredDate (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
		{
			if (isCalloutActive()) 
				  return "";		
			Timestamp EndDate= null;
			
			if(value != null)
			{
				String general_feedValue=null;
				String generalPurchase = (String)mTab.getValue("generalPurchase");
				String feedMerchandise = (String)mTab.getValue("feedMerchandising");
				
				if((generalPurchase != null && generalPurchase != "") || (feedMerchandise != null && feedMerchandise != "") ){
					if(generalPurchase != null){
						general_feedValue=generalPurchase;
					}
					else{
						if(feedMerchandise != null){
							general_feedValue=feedMerchandise;
						}
					}
				}
				else{
					mTab.fireDataStatusEEvent ("Please select either General Purchase or Feed Merchandising option.","", false);
					mTab.setValue("DateRequired", null);
					return ""; 
				}
				
				if(general_feedValue != null && general_feedValue.equals("Local Dhaka")){
					
					Timestamp docDate = (Timestamp)mTab.getValue("DateDoc");
					Timestamp reqDate = (Timestamp)mTab.getValue("DateRequired");
					Timestamp reqrdDate = null;
					BigDecimal durationValue = new BigDecimal(25);
					long duration=durationValue.longValue(); // changed data type int to long
				
					if(docDate != null)
					{
						reqrdDate = new Timestamp(docDate.getTime() + (duration*60*60*24*1000 ));
						if(reqDate.after(reqrdDate)){
							EndDate = reqDate;
						}
						else{
							mTab.fireDataStatusEEvent ("Required date should be 25 days after document date for 'Local Dhaka' option.","", false);
							//EndDate=null;
							EndDate = reqrdDate;

						}
					}				
				}
				else{
					EndDate = (Timestamp)mTab.getValue("DateRequired");
				}
			}
			mTab.setValue("DateRequired", EndDate);
			
			return ""; 
		}	
		
		public  String generalPurchase (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
		{
			if (isCalloutActive()) 
				  return "";		
			String feedMerchandiseValue="";
			
			if(value != null)
			{
				String generalPurchase = (String)mTab.getValue("generalPurchase");
				String feedMerchandise = (String)mTab.getValue("feedMerchandising");
			
				if(generalPurchase != null)
				{
					feedMerchandiseValue = null;
				}
				if(generalPurchase.equals("Local Dhaka")){
					
					Timestamp docDate = (Timestamp)mTab.getValue("DateDoc");
					Timestamp reqDate = (Timestamp)mTab.getValue("DateRequired");
					Timestamp reqrdDate = null;
					BigDecimal durationValue = new BigDecimal(25);
					long duration=durationValue.longValue(); // changed data type int to long
				
					if(docDate != null)
					{
						reqrdDate = new Timestamp(docDate.getTime() + (duration*60*60*24*1000 ));
						mTab.setValue("DateRequired", reqrdDate);

						/*if(reqDate.after(reqrdDate)){
							mTab.setValue("DateRequired", reqDate);
						}
						else{
							mTab.fireDataStatusEEvent ("Required date should be 25 days after document date for 'Local Dhaka' option.","", false);
							mTab.setValue("DateRequired", null);
						}*/
					}				
				}
				else{
					//mTab.setValue("DateRequired", null);
				}
			}
			mTab.setValue("feedMerchandising", feedMerchandiseValue);
			return ""; 
		}	
		
		public  String feedMerchandising (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
		{
			if (isCalloutActive()) 
				  return "";		
			String generalPurchaseValue="";
			
			if(value != null)
			{
				String generalPurchase = (String)mTab.getValue("generalPurchase");
				String feedMerchandise = (String)mTab.getValue("feedMerchandising");
			
				if(feedMerchandise != null)
				{
					generalPurchaseValue = null;
				}
				if(feedMerchandise.equals("Local Dhaka")){
					
					Timestamp docDate = (Timestamp)mTab.getValue("DateDoc");
					Timestamp reqDate = (Timestamp)mTab.getValue("DateRequired");
					Timestamp reqrdDate = null;
					BigDecimal durationValue = new BigDecimal(25);
					long duration=durationValue.longValue(); // changed data type int to long
				
					if(docDate != null)
					{
						reqrdDate = new Timestamp(docDate.getTime() + (duration*60*60*24*1000 ));
						mTab.setValue("DateRequired", reqrdDate);

						/*if(reqDate.after(reqrdDate)){
							mTab.setValue("DateRequired", reqDate);
						}
						else{
							mTab.fireDataStatusEEvent ("Required date should be 25 days after document date for 'Local Dhaka' option.","", false);
							mTab.setValue("DateRequired", null);
						}*/
					}				
				}
				else{
					//mTab.setValue("DateRequired", null);
				}
			}
			mTab.setValue("generalPurchase", generalPurchaseValue);
			return ""; 
		}	

	//======================End Shusmita
	//##################### End: T20 ####################
	
	//by ayesha @Requisition Approval @ 20 jul 2023
	public  String SupervisorBP_ID (Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
	{
		if (isCalloutActive()) 
			  return "";		
		
		if(value == null)
		{
			return "";	
		}
		
		int AD_User_ID = 0;
		
		if(value != null)
		{
			Integer C_Bpartner_ID = (Integer) value;
			String sql = " Select AD_User_ID from AD_User where C_Bpartner_ID ="+C_Bpartner_ID
					+" and isactive ='Y' fetch first 1 row only ";
			AD_User_ID = DB.getSQLValue(null, sql);						
		}
		
		mTab.setValue("Supervisor_ID", AD_User_ID);
		
		return ""; 
	}
	
	//end
		
}	//	CalloutRequisition
