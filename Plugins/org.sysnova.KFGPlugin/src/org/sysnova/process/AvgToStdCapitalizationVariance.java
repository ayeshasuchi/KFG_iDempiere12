/******************************************************************************
 * Product: Compiere ERP & CRM Smart Business Solution                        *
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
package org.sysnova.process;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.Date;
import java.util.Map.Entry;
import java.util.logging.*;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.*;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.*;
import org.sysnova.model.X_sys_standardrate;


public class AvgToStdCapitalizationVariance extends SvrProcess
{
	/**	The Product			*/
	private int		p_M_Product_ID = 0;
	private BigDecimal new_Material_Cost=Env.ZERO;
	private BigDecimal new_Insurance_Cost=Env.ZERO;
	private BigDecimal new_Freight_Cost=Env.ZERO;
	private BigDecimal new_Financial_Cost=Env.ZERO;
	private BigDecimal new_duty_Cost=Env.ZERO;
	private BigDecimal new_Clearing_Cost=Env.ZERO;
	private BigDecimal new_Invoice_Cost=Env.ZERO;
	private BigDecimal new_aTV_Cost=Env.ZERO;
	
	
	/**
	 * 	Prepare
	 */
	protected void prepare ()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("M_Product_ID"))
				p_M_Product_ID = para[i].getParameterAsInt();
			else if (name.equals("material_new"))
				new_Material_Cost = para[i].getParameterAsBigDecimal();
			else if (name.equals("ait_new"))
				new_aTV_Cost = para[i].getParameterAsBigDecimal();
			else if (name.equals("clearing_new"))
				new_Clearing_Cost = para[i].getParameterAsBigDecimal();
			else if (name.equals("duty_new"))
				new_duty_Cost = para[i].getParameterAsBigDecimal();
			else if (name.equals("financial_new"))
				new_Financial_Cost = para[i].getParameterAsBigDecimal();
			else if (name.equals("freight_new"))
				new_Freight_Cost = para[i].getParameterAsBigDecimal();
			else if (name.equals("insurance_new"))
				new_Insurance_Cost = para[i].getParameterAsBigDecimal();
			else
				log.log(Level.SEVERE, "Unknown Parameter: " + name);
		}
	}	//	prepare

	/**
	 * 	Process
	 *	@return Info
	 *	@throws Exception
	 */
	protected String doIt() throws Exception
	{
		if (p_M_Product_ID != 0)
		{
			Date date = new Date();
			Timestamp DateTrx = new Timestamp(date.getTime());
			MProduct product = new MProduct(Env.getCtx(), p_M_Product_ID, get_TrxName());
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),AD_Client_ID);
			MAcctSchema as = acctschemas[0];
			if (product.get_ID() > 1) {
				String costingMethod = product.getCostingMethod(as);
				if (costingMethod == null) {
					throw new AdempiereException(Msg.getMsg(get_TrxName(), "No Costing Method For Product: "+ product.getValue() + "-" + product.getName()));
				}
				if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
					throw new AdempiereException(Msg.getMsg(get_TrxName(), "COSTINGMETHOD_StandardCosting Mandatory For Product: " + product.getValue() + "-" + product.getName()));
				}
				int M_AttributeSet_ID = product.getM_AttributeSet_ID();
				if (M_AttributeSet_ID < 1) {
					throw new AdempiereException(Msg.getMsg(get_TrxName(), "M_AttributeSet_ID setup Not Found For Product: "+ product.getValue() + "-" + product.getName()));
				}
				if (!product.isItem()) {
					throw new AdempiereException(Msg.getMsg(get_TrxName(), "Product Type should Be Item " + product.getValue() + "-" + product.getName()));
				}
			}
			if(new_Material_Cost.signum()!=1) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), "Material cost Not Found. Product " + product.getValue() + "-" + product.getName()));

			}
			String errorMsg="";
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			String sql = "select ad_org_id,m_locator_ID,qtyonhand from m_storageonhand where qtyonhand<0 and m_product_id="+p_M_Product_ID;
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					errorMsg=errorMsg+" <br> ad_org_id= "+rs.getInt(1)+" m_locator_ID= "+rs.getInt(2)+" qtyonhand="+rs.getBigDecimal(3);
				}
			}
			catch (Exception e)
			{
				throw e;
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
			if(errorMsg.length()>2) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), errorMsg));
			}
			int Material_CostElement_ID = DB.getSQLValue(get_TrxName(),
					"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
							+ product.getAD_Client_ID());
			if (Material_CostElement_ID < 1) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), "Cost Element Material Not Found"));
			}
			
			int aTV_CostElement_ID = DB.getSQLValue(get_TrxName(),
					"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='AIT/ATV' and AD_Client_ID="
							+ product.getAD_Client_ID());
			if (aTV_CostElement_ID < 1) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), "Cost Element AIT/ATV Not Found"));
			}
			int Invoice_CostElement_ID = DB.getSQLValue(get_TrxName(),
					"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Average Invoice' and AD_Client_ID="
							+ product.getAD_Client_ID());
			if (Invoice_CostElement_ID < 1) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), "Cost Element Average Invoice Not Found"));
			}
			int Clearing_CostElement_ID = DB.getSQLValue(get_TrxName(),
					"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Clearing Expense' and AD_Client_ID="
							+ product.getAD_Client_ID());
			if (Clearing_CostElement_ID < 1) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), "Cost Element Clearing Expense Not Found"));
			}
			int Taxes_CostElement_ID = DB.getSQLValue(get_TrxName(),
					"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Duty and Taxes' and AD_Client_ID="
							+ product.getAD_Client_ID());
			if (Taxes_CostElement_ID < 1) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), "Cost Element Duty and Taxes Not Found"));
			}
			int Financial_CostElement_ID = DB.getSQLValue(get_TrxName(),
					"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Financial Charge' and AD_Client_ID="
							+ product.getAD_Client_ID());
			if (Financial_CostElement_ID < 1) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), "Cost Element Financial Charge Not Found"));
			}
			int Freight_CostElement_ID = DB.getSQLValue(get_TrxName(),
					"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Freight Inward' and AD_Client_ID="
							+ product.getAD_Client_ID());
			if (Freight_CostElement_ID < 1) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), "Cost Element Freight Inward Not Found"));
			}
			int Insurance_CostElement_ID = DB.getSQLValue(get_TrxName(),
					"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Insurance Expenses' and AD_Client_ID="
							+ product.getAD_Client_ID());
			if (Insurance_CostElement_ID < 1) {
				throw new AdempiereException(Msg.getMsg(get_TrxName(), "Cost Element Insurance Expenses Not Found"));
			}
			HashMap avgCostMap = new HashMap();
			sql = "select ad_org_ID,coalesce(currentcostprice,0)+coalesce(currentcostpricell,0) from m_cost"
			 		+ " where m_product_id = "+p_M_Product_ID
			 		+ " and m_costelement_ID="+Invoice_CostElement_ID
			 		+ " and ad_org_ID!=0";
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					if(!avgCostMap.containsKey(rs.getInt(1))) {
						avgCostMap.put(rs.getInt(1),rs.getBigDecimal(2));
					}
				}
			}
			catch (Exception e)
			{
				throw e;
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
			
			sql = "select ad_org_ID from ad_org where (ad_client_id="+AD_Client_ID
					+ " and isactive='Y') or ad_org_ID=0";
			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					BigDecimal invoiceCost=Env.ZERO;
					BigDecimal currentQty =Env.ZERO;
					if(avgCostMap.containsKey(rs.getInt(1))) {
						invoiceCost = (BigDecimal) avgCostMap.get(rs.getInt(1));
						currentQty = DB.getSQLValueBD(get_TrxName(),
								"select coalesce(sum(qtyonhand),0) from m_storageonhand where ad_org_id="+rs.getInt(1)+" and m_product_id="+ product.get_ID());
						
					}
					BigDecimal newCost =new_Material_Cost.add(new_aTV_Cost).add(new_Clearing_Cost).add(new_duty_Cost).add(new_Financial_Cost)
							.add(new_Freight_Cost).add(new_Insurance_Cost);
					BigDecimal variancerate= invoiceCost.subtract(newCost);
					X_sys_standardrate stdData= new X_sys_standardrate(Env.getCtx(), 0, get_TrxName());
					stdData.setAD_Org_ID(rs.getInt(1));
					stdData.setpcode(product.getValue());
					stdData.setmaterial_curr(invoiceCost);
					stdData.setmaterial_new(new_Material_Cost);
					stdData.setait_new(new_aTV_Cost);
					stdData.setclearing_new(new_Clearing_Cost);
					stdData.setduty_new(new_duty_Cost);
					stdData.setfinancial_new(new_Financial_Cost);
					stdData.setfreight_new(new_Freight_Cost);
					stdData.setinsurance_new(new_Insurance_Cost);
					stdData.setM_Product_ID(p_M_Product_ID);
					stdData.setQtyOnHand(currentQty);
					stdData.setassetvalue_curr(invoiceCost.multiply(currentQty));
					stdData.setassetvalue_new(newCost.multiply(currentQty));
					stdData.setvariancerate(variancerate);
					stdData.setvarianceamt(variancerate.multiply(currentQty));
					stdData.setDateAcct(DateTrx);
					stdData.setProcessed(false);
					if(!stdData.save()) {
						throw new AdempiereException(Msg.getMsg(get_TrxName(), "Data not insert in sys_standardrate table. AD_Org_ID="+rs.getInt(1)));
					}
				}
			}
			catch (Exception e)
			{
				throw e;
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
			// insert cost element for all org with 0 value
			sql = 	" Insert into m_cost(ad_client_id, ad_org_id, m_product_id, m_costtype_id, c_acctschema_id, m_costelement_id, m_attributesetinstance_id, createdby, updatedby, currentcostprice, currentqty)" + 
					" select " + 
					"    org.ad_client_id, org.ad_org_id, std.m_product_id, 1000000 as m_costtype_id, 1000000 as c_acctschema_id, ce.m_costelement_id, 0 as m_attributesetinstance_id," + 
					"    0 as createdby, 0 as updatedby, 0 as currentcostprice, 0 as currentqty" + 
					" from" + 
					"    sys_standardrate std" + 
					"    join m_costelement ce on(1=1)" + 
					"    join ad_org org on(org.ad_client_id = "+AD_Client_ID
					+ "  and org.isactive = 'Y' and org.ad_org_ID=0)" + 
					" where" + 
					"    ce.m_costelement_id in("+Material_CostElement_ID
					+ " , "+aTV_CostElement_ID
					// + " , 1000009" //Amortization Expense not needed
					+ " , "+Clearing_CostElement_ID
					+ " , "+Taxes_CostElement_ID
					//+ " , 1000027" Factory Overhead Absorption"
					+ " , "+Financial_CostElement_ID
					+ " , "+Freight_CostElement_ID
					+ " , "+Insurance_CostElement_ID
					+ " )" + 
					"    and ((ce.m_costelement_id="+Material_CostElement_ID
					+ " and Material_new>0) or (ce.m_costelement_id="+Insurance_CostElement_ID
					+ " and Insurance_new>0) or (ce.m_costelement_id="+Financial_CostElement_ID
					+ " and Financial_new>0) or (ce.m_costelement_id="+Taxes_CostElement_ID
					+ " and Duty_new>0) or (ce.m_costelement_id="+Clearing_CostElement_ID
					+ " and Clearing_new>0) or (ce.m_costelement_id="+Freight_CostElement_ID
					+ " and Freight_new>0) or (ce.m_costelement_id="+aTV_CostElement_ID
					+ " and ait_new>0)"
					//+ " or (ce.m_costelement_id in(1000027, 1000009)"
					+ ")" + 
					"    and not exists(select 1 from m_cost mc where mc.ad_org_id = org.ad_org_id and mc.m_product_id = std.m_product_id and mc.m_costelement_id = ce.m_costelement_id)" + 
					"   ";

			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					//no need
					System.out.println("Insert Mcost");
				}
			}
			catch (Exception e)
			{
				throw e;
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
			//--Equal cost price for all products/organization from * :
			sql = 	" update m_cost mc" + 
					" set" + 
					"    currentcostprice = coalesce((select currentcostprice from m_cost mcc where mcc.ad_org_id = 0 and mcc.m_product_id = mc.m_product_id and mcc.m_costelement_id = mc.m_costelement_id), mc.currentcostprice)," + 
					"    currentcostpricell = coalesce((select currentcostpricell from m_cost mcc where mcc.ad_org_id = 0 and mcc.m_product_id = mc.m_product_id and mcc.m_costelement_id = mc.m_costelement_id), mc.currentcostpricell)" + 
					" where" + 
					"    mc.ad_client_id=" +AD_Client_ID+ 
					"    and mc.ad_org_id <> 0" + 
					"    and mc.m_product_id =" +p_M_Product_ID+ 
					"    and mc.m_costelement_id in(" +Material_CostElement_ID
					+ " , "+aTV_CostElement_ID
					// + " , 1000009" //Amortization Expense not needed
					+ " , "+Clearing_CostElement_ID
					+ " , "+Taxes_CostElement_ID
					//+ " , 1000027" Factory Overhead Absorption"
					+ " , "+Financial_CostElement_ID
					+ " , "+Freight_CostElement_ID
					+ " , "+Insurance_CostElement_ID
					//+ "1000000, 1000022, 1000018, 1000014, 1000012, 1000020, 1000027, 1000009"
					+ ")" + 
					" ";

			try
			{
				pstmt = DB.prepareStatement (sql, get_TrxName());
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					//no need
					System.out.println("Update Mcost");
				}
			}
			catch (Exception e)
			{
				throw e;
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
			boolean iscreated=false;
			int M_AttributeSetInstance_ID_New=0;
			Set entries2 = avgCostMap.entrySet();
			Iterator it2 = entries2.iterator();
			while (it2.hasNext()) {
				Entry entry = (Entry) it2.next();
				int ad_org_id = (Integer) entry.getKey();
				
				
				sql = "select qtyonhand,m_locator_id from m_storageonhand where qtyonhand<>0 and "
						+ " ad_org_id="+ad_org_id
						+ " and m_product_ID="+p_M_Product_ID
						+ " and m_attributesetinstance_ID=0";
				try
				{
					pstmt = DB.prepareStatement (sql, get_TrxName());
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						if(!iscreated) {
							iscreated=true;
							MAttributeSet mAttributeSet = product.getAttributeSet();
							if (mAttributeSet != null) {

								// batchNo
								if (mAttributeSet.isGuaranteeDate()) {
									
									String desc = "CAP" + "_" + DateTrx.toString().substring(0, 11);

									MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(
											Env.getCtx(), 0, get_TrxName());
									mAttributeSetInstance1.setDescription(desc);
									mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
									mAttributeSetInstance1.setGuaranteeDate(DateTrx);
									mAttributeSetInstance1.save();
									M_AttributeSetInstance_ID_New = mAttributeSetInstance1.getM_AttributeSetInstance_ID();
								}
							}
							if (M_AttributeSetInstance_ID_New <= 0) {
								throw new AdempiereException(Msg.getMsg(get_TrxName(), "AttributeSetInstance Not Created. AD_Org_ID="+rs.getInt(1)));
							}
						}
						BigDecimal qtyonhand=rs.getBigDecimal(1);
						int m_locator_id=rs.getInt(2);
						MStorageOnHand s1 = MStorageOnHand.getCreate(getCtx(), m_locator_id, p_M_Product_ID, M_AttributeSetInstance_ID_New,null, get_TrxName());
						s1.setQtyOnHand(qtyonhand);
						if(!s1.save()) {
							throw new AdempiereException(Msg.getMsg(get_TrxName(), "New Storage Not Created. AD_Org_ID="+rs.getInt(1)));
						}
						
						MStorageOnHand s2 = MStorageOnHand.getCreate(getCtx(), m_locator_id, p_M_Product_ID, 0,null, get_TrxName());
						s2.setQtyOnHand(Env.ZERO);
						if(!s2.save()) {
							throw new AdempiereException(Msg.getMsg(get_TrxName(), "Previous Storage Not Updated. AD_Org_ID="+rs.getInt(1)));
						}
					}
				}
				catch (Exception e)
				{
					throw e;
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
				//capitalization_variance_adjust
				sql = "Select * from capitalization_variance_adjust("+ad_org_id
						+ ", "+p_M_Product_ID
						+ ")";
				try
				{
					pstmt = DB.prepareStatement (sql, get_TrxName());
					rs = pstmt.executeQuery ();
					while (rs.next ())
					{
						//no need
						System.out.println("Update capitalization_variance_adjust");
					}
				}
				catch (Exception e)
				{
					throw e;
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			}

		}
		else {
			throw new AdempiereException(Msg.getMsg(get_TrxName(), "@Not Created@ # Product Mandatory"));
		}
		
		return "@Updated@ #";
	}	//	doIt

	
}	//	BOMValidate
