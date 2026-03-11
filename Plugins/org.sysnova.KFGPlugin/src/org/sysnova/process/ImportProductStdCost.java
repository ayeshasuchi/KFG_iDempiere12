package org.sysnova.process;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.Vector;

import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Trx;

public class ImportProductStdCost extends SvrProcess {

	private final String USER_AGENT = "Mozilla/5.0";
	/*public static final MediaType JSON = MediaType
			.parse("application/json; charset=utf-8");
	OkHttpClient client = new OkHttpClient();*/

	
	String info="";
	String ErrorMsg="";	
	String DateAcct = "2019-07-01"; //financial year
	int ad_client_id=Env.getAD_Client_ID(Env.getCtx());

	@Override
	protected void prepare() {

	}

	public ImportProductStdCost() {
		/*
		 * String user = "su"; String pass = "prismvat"; String appname = "qqq";
		 * String client_id = "WiTTKP8584acVGMy"; String client_secret =
		 * "oZirOrXVvKFwu2Fa";
		 * 
		 * String url_accessToken =
		 * "http://kazifarms.prismvat.net/auth/accesstoken/"; String url_login =
		 * "http://kazifarms.prismvat.net/auth/apilogin/"; String url_addItem =
		 * "http://kazifarms.prismvat.net/item/add/?api="; ArrayList itemList =
		 * GetData();
		 * 
		 * ProductAPI http = new ProductAPI();
		 * 
		 * String token = null; try { token =
		 * http.getAccessToken(url_accessToken, appname, client_id,
		 * client_secret); } catch (IOException e) { e.printStackTrace(); }
		 * System.out.println("Access Token : " + token);
		 * 
		 * try { http.add(url_addItem, appname, client_id, client_secret, user,
		 * pass, url_accessToken, itemList); } catch (IOException e) {
		 * e.printStackTrace(); }
		 */
	}
	@Override
	protected String doIt() throws Exception {
		
		boolean isCommit= true;
		String user = "apiuser";
		String pass = "1234";
		/*String appname = "apiinterface";
		String client_id = "c4QUhbLWSryGkNE4";
		String client_secret = "t49RAeAzTXvcFBEh";*/
		String appname = "apiinterface";
		String client_id = "c4QUhbLWSryGkNE4";
		String client_secret = "t49RAeAzTXvcFBEh";
		
		String baseURL= "http://kfil.prismvat.net";
		
		String url_accessToken = baseURL+"/auth/accesstoken/";
		String url_login = baseURL+"/auth/apilogin/";		
		String url_addItem = baseURL+"/item/add/?api=";
		String url_addProduct = baseURL+"/product/add/?api=";
		String url_addCustomer = baseURL+"/customer/customer/add/?api=";
		String url_addVendor = baseURL+"/vendor/vendor/add/?api=";
		String url_addStockIn = baseURL+"/delivery/in/add/?api=";		
		String url_addPurchaseL = baseURL+"/purchase_order/add/?api=";//default(Local)
		String url_addSaleL = baseURL+"/sale_order/add/?api=";
		String url_addDebitNote =baseURL+ "/purchase_order/cancellation/add/?api=";
		String url_addCreditNote = baseURL+"/sale_order/cancellation/add/?api=";
		String url_addManualSectionDelivery = baseURL+"/process_inventory/production/section_delivery/add_manual/?api=";
		String url_addManualMaterialConsume = baseURL+"/process_inventory/production/material_consume/add_manual/?api=";
		String url_addMaterialDisposal = baseURL+"/delivery/disposal/raw_material/add/?api=";
		String url_addTransferOrder = baseURL+"/inventory_transfer/add/?api=";
		String url_addPurchaseF = baseURL+"/purchase_order/add/?api&outline=foreign";//import
		String url_addSaleForeign = baseURL+"/sale_order/add/?api&outline=foreign";
		String url_addPurchaseS = baseURL+"/purchase_order/add/?api&outline=service";//service
		String url_addSaleS= baseURL+"/sale_order/add/?api&outline=service";//service

		ImportProductStdCost http = new ImportProductStdCost();
		
		//=====================Get All Data========================================================//
		//String sql = "select ad_client_id from ad_client where name='Kazi Food Industries'";
		//ad_client_id = DB.getSQLValue(get_TrxName(), sql);
		if (ad_client_id <= 0){
			//throw new IllegalStateException("client Not Found In ERP.");
		}
		//ApiDataCreate(ad_client_id,0);
		/*Vector  last_itemInfo= getLastItemID();	
		int last_item_id = Integer.valueOf(last_itemInfo.get(1)+"").intValue();
		ArrayList itemList = GetItem(last_item_id,ad_client_id);*/
		
	//	Vector  last_productInfo= getLastProductID();	
		int last_product_id = 11;
		//ArrayList ProductList = GetProductData(last_product_id, ad_client_id);
		
		//Vector  last_ServiceFromChargeInfo= getLastServiceFromChargeID();	
		int last_ServiceFromCharge_id = 1;
		// ServiceFromChargeList = GetServiceFromChargeData(last_ServiceFromCharge_id, ad_client_id);
		
		//Vector  last_customerInfo= getLastCustomerID();	
		int last_customer_id = 1;
		ArrayList CustomerList = GetCustomerData(last_customer_id ,ad_client_id);
		
	//	Vector  last_VendorInfo= getLastVendorID();	
		int last_Vendor_id = 1;
		ArrayList VendorList = GetVendorData(last_Vendor_id,  ad_client_id);
		
	/*	Vector  last_StockInInfo= getLastStockInID();
		int last_StockIn_id = Integer.valueOf(last_StockInInfo.get(1)+"").intValue();
		ArrayList StockInList = GetStockIn(last_StockIn_id);*/
		
	//	Vector  last_PurchaseInfoL= getLastPurchaseID();	
		int last_Purchase_id = 1;
		HashMap<Integer, ArrayList>  PurchaseListL = GetPurchaseData(last_Purchase_id, ad_client_id);
		
			Vector  last_PurchaseInfoF= getLastPurchaseIDF();	
		int last_Purchase_idF = Integer.valueOf(last_PurchaseInfoF.get(1)+"").intValue();
		HashMap<Integer, ArrayList>   PurchaseListF = GetPurchaseDataF(last_Purchase_idF, ad_client_id);
		
		Vector  last_PurchaseServiceInfo= getLastPurchaseServiceID();	
		int last_PurchaseService_id = Integer.valueOf(last_PurchaseServiceInfo.get(1)+"").intValue();
		HashMap<Integer, ArrayList>  PurchaseServiceList = GetPurchaseServiceData(last_PurchaseService_id, ad_client_id);
		
		Vector  last_SaleInfoL= getLastSaleID();
		int last_Sale_idL = Integer.valueOf(last_SaleInfoL.get(1)+"").intValue();	
		HashMap<Integer, ArrayList>  SaleListL = GetSaleData(last_Sale_idL, ad_client_id); 
		
		Vector  last_SaleInfoF= getLastSaleIDF();
		int last_Sale_idF = Integer.valueOf(last_SaleInfoF.get(1)+"").intValue();		
		HashMap<Integer, ArrayList>  SaleListF = GetSaleDataF(last_Sale_idF, ad_client_id);
		
		Vector  last_SaleServiceInfo= getLastSaleServiceID();	
		int last_SaleService_id = Integer.valueOf(last_SaleServiceInfo.get(1)+"").intValue();
		HashMap<Integer, ArrayList>  SaleServiceList = GetSaleServiceData(last_SaleService_id, ad_client_id);
		
		Vector  last_DebitNoteInfo= getLastDebitNoteID();	
		int last_DebitNote_id = Integer.valueOf(last_DebitNoteInfo.get(1)+"").intValue();					
		HashMap<Integer, ArrayList>  DebitNoteList = GetDebitNoteData(last_DebitNote_id,ad_client_id);
		
		Vector  last_CreditNoteInfo= getLastCreditNoteID();	
		int last_CreditNote_id = Integer.valueOf(last_CreditNoteInfo.get(1)+"").intValue();
		HashMap<Integer, ArrayList>  CreditNoteList = GetCreditNoteData(last_CreditNote_id, ad_client_id);
				
		Vector  last_ManualMaterialConsumeInfo_for_CostCollector= getLastManualMaterialConsumeID_for_CostCollector();
		Vector  last_ManualMaterialConsumeInfo_for_MProductionLine= getLastManualMaterialConsumeID_for_MProductionLine();	
		int last_ManualMaterialConsume_id_for_CostCollector = Integer.valueOf(last_ManualMaterialConsumeInfo_for_CostCollector.get(1)+"").intValue();
		int last_ManualMaterialConsume_id_for_MProductionLine = Integer.valueOf(last_ManualMaterialConsumeInfo_for_MProductionLine.get(1)+"").intValue();
		ArrayList ManualMaterialConsumeList1 = GetManualMaterialConsume_for_CostCollector(last_ManualMaterialConsume_id_for_CostCollector,ad_client_id);
		ArrayList ManualMaterialConsumeList2 = GetManualMaterialConsume_for_MProductionLine(last_ManualMaterialConsume_id_for_MProductionLine,ad_client_id);	
		
		Vector  last_ManualSectionDeliveryInfo_for_CostCollector= getLastManualSectionDeliveryID_for_CostCollector();
		Vector  last_ManualSectionDeliveryInfo_for_MProductionLine= getLastManualSectionDeliveryID_for_MProductionLine();	
		int last_ManualSectionDelivery_id_for_CostCollector = Integer.valueOf(last_ManualSectionDeliveryInfo_for_CostCollector.get(1)+"").intValue();
		int last_ManualSectionDelivery_id_for_MProductionLine = Integer.valueOf(last_ManualSectionDeliveryInfo_for_MProductionLine.get(1)+"").intValue();
		ArrayList ManualSectionDeliveryList1 = GetManualSectionDelivery_for_CostCollector(last_ManualSectionDelivery_id_for_CostCollector,ad_client_id);
		ArrayList ManualSectionDeliveryList2 = GetManualSectionDelivery_for_MProductionLine(last_ManualSectionDelivery_id_for_MProductionLine,ad_client_id);		
		
		Vector  last_MaterialDisposalInfo= getLastMaterialDisposalID();	
		int last_MaterialDisposal_id = Integer.valueOf(last_MaterialDisposalInfo.get(1)+"").intValue();
		ArrayList MaterialDisposalList = GetMaterialDisposal(last_MaterialDisposal_id,ad_client_id);
		
		Vector  last_TransferOrderInfo= getLastTransferOrderID();	
		int last_TransferOrder_id = Integer.valueOf(last_TransferOrderInfo.get(1)+"").intValue();
		ArrayList TransferOrderList = GetTransferOrder(last_TransferOrder_id,ad_client_id);
		return ""; 
		
		//=====================End Get All Data========================================================//
	/*	
		String cookie="";
		String accessToken="";
		String status="";
		
		try {
			Response tokenResponse = http.getAccessToken(url_accessToken, appname, client_id,client_secret);
		
			String result = tokenResponse.body().string();
			JSONObject jsonObject = new JSONObject(result);
			accessToken = jsonObject.get("access_token").toString();			
			System.out.println("Access Token : " + accessToken);
						
			List<String> Cookielist = tokenResponse.headers().values("Set-Cookie");
			cookie = (Cookielist .get(0).split(";"))[0];//session_id
			
			String loginMessage= http.login( url_login,  appname,  client_id,client_secret,user,  pass, accessToken,  cookie);
			
			JSONObject jsonObject2 = new JSONObject(loginMessage);
			status = jsonObject2.get("status").toString();
			
			if(status.equals("Success") && isCommit)
			{
				try
				{
					
					
					if(isCommit){
						//isCommit = http.addItem(url_addItem, appname, client_id, client_secret, user,pass, accessToken,cookie,get_TrxName(),last_itemInfo,itemList);				
					}														
					if(isCommit){
						isCommit = http.addProduct(url_addProduct, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_productInfo,ProductList,last_ServiceFromChargeInfo,ServiceFromChargeList );							
					}
					if(isCommit){
						isCommit = http.addCustomer(url_addCustomer, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_customerInfo,CustomerList );						
					}
					if(isCommit){
						isCommit = http.addVendor(url_addVendor, appname, client_id, client_secret, user,	pass, accessToken,cookie,ad_client_id,last_VendorInfo,VendorList);
					}
					if(isCommit){
						//isCommit = http.addStockIn(url_addStockIn, appname, client_id, client_secret, user,pass, accessToken,cookie,get_TrxName(),ad_client_id,last_StockInInfo,StockInList);								
					}
					if(isCommit){
						isCommit = http.addPurchaseLocal(url_addPurchaseL, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_PurchaseInfoL,PurchaseListL);									
					}
					if(isCommit){
						isCommit = http.addPurchaseForeign(url_addPurchaseF, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_PurchaseInfoF,PurchaseListF);							
					}
					if(isCommit){
						isCommit = http.addPurchaseService(url_addPurchaseS, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id, last_PurchaseServiceInfo,PurchaseServiceList);							
					}
					if(isCommit){
						isCommit = http.addSale(url_addSaleL, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id, last_SaleInfoL, SaleListL);										
					}
					if(isCommit){
						isCommit = http.addSaleForeign(url_addSaleForeign, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_SaleInfoF,SaleListF);										
					}
					if(isCommit){
						isCommit = http.addSaleService(url_addSaleS, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_SaleServiceInfo, SaleServiceList);							
					}
					if(isCommit){
						isCommit = http.addDebitNote(url_addDebitNote, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_DebitNoteInfo,DebitNoteList);										
					}
					if(isCommit){
						isCommit = http.addCreditNote(url_addCreditNote, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_CreditNoteInfo,CreditNoteList);												
					}
					if(isCommit){
						isCommit = http.addManualMaterialConsume(url_addManualMaterialConsume, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,
								last_ManualMaterialConsumeInfo_for_CostCollector,last_ManualMaterialConsumeInfo_for_MProductionLine,ManualMaterialConsumeList1,ManualMaterialConsumeList2);												
					}
					if(isCommit){
						isCommit = http.addManualSectionDelivery(url_addManualSectionDelivery, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,
								last_ManualSectionDeliveryInfo_for_CostCollector,last_ManualSectionDeliveryInfo_for_MProductionLine,ManualSectionDeliveryList1,ManualSectionDeliveryList2);														
					}
					if(isCommit){
						isCommit = http.addMaterialDisposal(url_addMaterialDisposal, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_MaterialDisposalInfo,MaterialDisposalList);
					}
					if(isCommit){
						isCommit = http.addTransferOrder(url_addTransferOrder, appname, client_id, client_secret, user,pass, accessToken,cookie,ad_client_id,last_TransferOrderInfo,TransferOrderList);															
					}
					
					if(isSave!=false){
						System.out.println("Completed");
					}else{						
						info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
						throw new IllegalStateException(info);
					}
				}catch (Exception e){
					isCommit=false;					
					info=info+"<br><font color=red>Error: Document Not Saved. Please try again."+e.getMessage()+"</font>";
					throw new IllegalStateException(info+e.getMessage());
				}										
		    }
		}
		catch (Exception e){			
			info=info+"<br><font color=red>Error: Document Not Saved. Please try again."+e.getMessage()+"</font>";
			throw new IllegalStateException(info);
		}
		*/	
		
				//return null;
	}

	private void ApiDataCreate(int ad_client_id,int AD_Org_ID) {
		
		int cnt=0;
		String sql ="select count(*) from t_apidata";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		

		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				cnt=rs.getInt(1); //t_apidata_id
				
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		
		if( cnt<=0){
			
		}
		
		
		
	}

	
	private HashMap<Integer, ArrayList> GetSaleServiceData(int last_SaleService_id,  int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		
		HashMap<Integer, ArrayList> so_info = new HashMap<Integer, ArrayList>();
				
		String sql = "select C_Currency_id from C_Currency where iso_code='BDT'";
		int C_Currency_id = DB.getSQLValue(get_TrxName(), sql);
		if (C_Currency_id <= 0){
			throw new IllegalStateException("Currency Not Found In ERP.");
		}	
		
		sql = "select c_doctype_id from c_doctype where name ='AR Invoice' and AD_Client_ID="+ad_client_id;
		int c_doctype_id = DB.getSQLValue(get_TrxName(), sql);
		if (c_doctype_id <= 0){
			throw new IllegalStateException("DocumentType AP Invoice Not Found In ERP.");				
		}
		
		
		sql =" 	select partner.value,partner.c_bpartner_id,product.c_charge_id,line.c_charge_id,invoice.dateacct,line.qtyentered, "
			+"	line.priceactual,invoice.c_invoice_id,invoice.ad_org_id,invoice.documentno,org.email ,loc.name, "
			+" 	partner.taxid "	
			+"	from c_invoice invoice "
			+"	join c_bpartner partner on (invoice.c_bpartner_id = partner.c_bpartner_id) "
			+"	join c_invoiceline line on (line.c_invoice_id = invoice.c_invoice_id) "
			+"	join c_charge product on (product.c_charge_id = line.c_charge_id) "
			+"	join ad_orginfo org on (invoice.ad_org_id = org.ad_org_id) "
			+"  join C_BPartner_Location loc on(loc.C_BPartner_Location_ID= invoice.C_BPartner_Location_ID ) "
			+"	where "
			+"		invoice.ad_client_id = "+ad_client_id
			+"		and invoice.issotrx = 'Y' "
			+"		and invoice.c_invoice_id > "+last_SaleService_id
			+"		and invoice.docstatus = 'CO' "
			+"		and invoice.c_doctype_id = "+c_doctype_id
			+"		and invoice.c_currency_id= "+C_Currency_id +" and line.isactive='Y' "
			+"		and line.c_charge_id != 0  and line.priceactual >= 0.0001 " 
			+ "		and product.name not in( select name from m_product where ad_client_id="+ad_client_id+")"   
			+"		and LENGTH(org.email)>2 and org.email is not null "
			+"		and LENGTH(org.fax)>0 and org.fax is not null "
			+"		and to_char(invoice.dateacct, 'YYYY-MM-DD') >= '"+DateAcct+"'"
			+"	order by invoice.c_invoice_id ";
														
			
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
											
				//if(rs.getInt(4) >0  ){
					if(rs.getBigDecimal(7).compareTo(BigDecimal.valueOf(0.0001)) >= 0 ){
						
						int c_order_id=rs.getInt(8);
						
						if(so_info.containsKey(c_order_id))
						{
							ArrayList poData = (ArrayList) so_info.get(c_order_id);
							
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno					
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
								line.add(rs.getString(13));	//
							}
							else{
								line.add("N/A");
							}							
							poData.add(line);
							so_info.put(c_order_id, poData);
						}
						else
						{
							ArrayList poData = new ArrayList();
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
								line.add(rs.getString(13));	//bin
							}
							else{
								line.add("N/A");
							}
							poData.add(line);
							so_info.put(c_order_id, poData);
						}					
					}
				//}
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return so_info;			
	}

	private Vector getLastSaleServiceID() {

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, SaleService from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//sale_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

	

	private HashMap GetPurchaseServiceData(int last_PurchaseService_id, int ad_client_id) {
		
 		PreparedStatement pstmt = null;
		ResultSet rs = null;		
		HashMap<Integer, ArrayList> po_info = new HashMap<Integer, ArrayList>();
				
		String sql = "select C_Currency_id from C_Currency where iso_code='BDT'";
		int C_Currency_id = DB.getSQLValue(get_TrxName(), sql);
		if (C_Currency_id <= 0){
			throw new IllegalStateException("Currency Not Found In ERP.");				
		}		
		sql = "select c_doctype_id from c_doctype where name ='AP Invoice' and AD_Client_ID= "+ad_client_id;
		int c_doctype_id = DB.getSQLValue(get_TrxName(), sql);
		if (c_doctype_id <= 0){
			throw new IllegalStateException("DocumentType AP Invoice Not Found In ERP.");				
		}
						
		sql = "	select partner.value,partner.c_bpartner_id,product.c_charge_id,line.c_charge_id,invoice.dateacct,line.qtyentered, "
			+"	line.priceactual,invoice.c_invoice_id,invoice.ad_org_id,invoice.documentno,org.email ,loc.name "
			+"	from c_invoice invoice "
			+"	join c_bpartner partner on (invoice.c_bpartner_id = partner.c_bpartner_id) "
			+"	join c_invoiceline line on (line.c_invoice_id = invoice.c_invoice_id) "
			+"	join c_charge product on (product.c_charge_id = line.c_charge_id) "
			+"	join ad_orginfo org on (invoice.ad_org_id = org.ad_org_id) "
			+" join C_BPartner_Location loc on(loc.C_BPartner_Location_ID= invoice.C_BPartner_Location_ID )  "
			+"	where "
			+"		invoice.ad_client_id = "+ ad_client_id
			+"		and invoice.issotrx = 'N' "
			+"		and invoice.c_invoice_id > "+ last_PurchaseService_id
			+"		and invoice.docstatus = 'CO' "
			+"		and invoice.c_doctype_id= "+c_doctype_id
			+"		and invoice.c_currency_id=  "+C_Currency_id +" and line.isactive='Y' "
			+"		and line.c_charge_id != 0 "
			+"		and product.name not in( select name from m_product where ad_client_id="+ad_client_id+")"
			+"		and LENGTH(org.email)>2 and org.email is not null "
			+"		and LENGTH(org.fax)>0 and org.fax is not null "
			+"		and to_char(invoice.dateacct, 'YYYY-MM-DD') >= '"+DateAcct+"'"
			+"	order by invoice.c_invoice_id 	"	;								

		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
											
				if(rs.getInt(4) >0  ){
					if(rs.getBigDecimal(7).compareTo(BigDecimal.valueOf(0.0001)) >= 0 ){
						
						int c_order_id=rs.getInt(8);
						
						if(po_info.containsKey(c_order_id))
						{
							ArrayList poData = (ArrayList) po_info.get(c_order_id);
							
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno					
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							poData.add(line);
							po_info.put(c_order_id, poData);
						}
						else
						{
							ArrayList poData = new ArrayList();
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							poData.add(line);
							po_info.put(c_order_id, poData);
						}					
					}
				}
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return po_info;			
	}

	private Vector getLastPurchaseServiceID() {

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, PurchaseService from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//sale_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}


	private HashMap<Integer, ArrayList> GetSaleDataF(int last_Sale_id,  int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		
		HashMap<Integer, ArrayList> so_info = new HashMap<Integer, ArrayList>();
				
		String sql = "select C_Currency_id from C_Currency where iso_code='BDT'";
		int C_Currency_id = DB.getSQLValue(get_TrxName(), sql);
		if (C_Currency_id <= 0){
			throw new IllegalStateException("Currency Not Found In ERP.");
		}			
		 sql =" 	select partner.value,partner.c_bpartner_id,product.value,line.m_product_id,invoice.dateacct,line.qtyentered, "
			+"	line.priceactual,invoice.c_invoice_id,invoice.ad_org_id,invoice.documentno,org.email ,loc.name, "
			+" 	partner.taxid ,   bill.bill_of_entry_number, line.line, line.description, line.linenetamt"	
			+"	from c_invoice invoice "
			+"	join c_bpartner partner on (invoice.c_bpartner_id = partner.c_bpartner_id) "
			+"	join c_invoiceline line on (line.c_invoice_id = invoice.c_invoice_id) "
			+" 	join c_order ord on (ord.c_order_id = invoice.c_order_id) "
			+"	join t_lc lc on (lc.c_order_id = ord.c_order_id)"
			+"	left join t_billofentry bill on ( lc.t_lc_id = bill.t_lc_id)"
			+"	left join m_product product on (product.m_product_id = line.m_product_id) "
			+"	join ad_orginfo org on (invoice.ad_org_id = org.ad_org_id) "
			+"  join C_BPartner_Location loc on(loc.C_BPartner_Location_ID= invoice.C_BPartner_Location_ID ) "
			+"	where "
			+"		invoice.ad_client_id = "+ad_client_id
			+"		and invoice.issotrx = 'Y' "
			+"		and invoice.c_invoice_id > "+last_Sale_id			
			+"		and invoice.docstatus = 'CO' "
			+"		and invoice.c_currency_id != "+C_Currency_id+" and line.isactive='Y' "
			//+"		and line.m_product_id != 0 "
			+"		and LENGTH(org.email)>2 and org.email is not null "
			+"		and LENGTH(org.fax)>0 and org.fax is not null "
			+"		and to_char(invoice.dateacct, 'YYYY-MM-DD') >= '"+DateAcct+"'"
			+"	order by invoice.c_invoice_id ";
														
			
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {											
				//if(rs.getInt(4) >0  ){
					//if(rs.getBigDecimal(7).compareTo(BigDecimal.valueOf(0.0001)) >= 0 ){
						
						int c_order_id=rs.getInt(8);
						
						if(so_info.containsKey(c_order_id))
						{
							ArrayList poData = (ArrayList) so_info.get(c_order_id);
							
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno					
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
								line.add(rs.getString(13));	//
							}
							else{
								line.add("N/A");
							}
							if(rs.getString(14) != null && !rs.getString(14).isEmpty()){
								line.add(rs.getString(14));	//
							}
							else{
								line.add("000000");
							}
							line.add(rs.getString(15));//lineNo
							line.add(rs.getString(16));//description
							line.add(rs.getString(17));//linenetamt
							poData.add(line);
							so_info.put(c_order_id, poData);
						}
						else
						{
							ArrayList poData = new ArrayList();
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
								line.add(rs.getString(13));	//bin
							}
							else{
								line.add("N/A");
							}
							if(rs.getString(14) != null && !rs.getString(14).isEmpty()){
								line.add(rs.getString(14));	//
							}
							else{
								line.add("000000");
							}
							line.add(rs.getString(15));//lineNo
							line.add(rs.getString(16));//description
							line.add(rs.getString(17));//linenetamt
							poData.add(line);
							so_info.put(c_order_id, poData);
						}					
					//}
				//}
			//}
			rs.close();
			pstmt.close();
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return so_info;			
	}

	private Vector getLastSaleIDF() {

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, saleforeign from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//sale_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

	// ============================== getAccessToken end  ==============================//


	// ============================== login end ========================//


	// ============================== item add start ========================//


	// ============================== item add end ========================//

	// ============================== Get Last Item ========================//

	private Vector getLastItemID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, item from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//item_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

// ============================== Get Last Item End ========================//

// ============================== get item Start ===================//

	private ArrayList GetItem(int last_item_id,int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList list = new ArrayList();
		
		String sql = " select name, value ,m_product_category_id ,ad_org_id "
					+"	from m_product_category "
					+"	where ad_client_id="+ad_client_id+" and m_product_category_id > "+last_item_id
					+"	order by m_product_category_id ";
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object>  line = new Vector<Object>();
				line.add(rs.getString(1));//name
				line.add(rs.getString(2));//value	
				line.add(rs.getInt(3));//m_product_category_id	
				line.add(rs.getInt(4));//ad_org_id	
				list.add(line);
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		System.out.println(list);
		return list;
	}
// ============================== get item End ===================//
	
	
	
	
	private Vector getLastMaterialDisposalID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, MaterialDisposal from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//MaterialDisposal_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

// ============================== Get Last MaterialDisposal End ========================//

// ============================== get MaterialDisposal Start ===================//

	private ArrayList GetMaterialDisposal(int last_MaterialDisposal_id, int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList list = new ArrayList();
		
		String sql ="	select line.m_inventoryline_id, prod.m_product_id, prod.value,line.qtyinternaluse , "
						+"	inv.movementdate, line.ad_org_id ,inv.documentno, org.email "
						+"	from m_inventoryline line join m_inventory inv on(inv.m_inventory_id= line.m_inventory_id) "
						+"	join ad_orginfo org on(org.ad_org_id = line.ad_org_id) "
						+"	join m_product prod on( prod.m_product_id = line.m_product_id)  "
						+"	where line.qtyinternaluse>0 and line.ad_client_id= "+ad_client_id
						+"	and line.m_inventoryline_id > "+last_MaterialDisposal_id
						+"		and LENGTH(org.email)>2 and org.email is not null "
						+"		and LENGTH(org.fax)>0 and org.fax is not null "
						+"	and to_char(inv.movementdate, 'YYYY-MM-DD') >= '"+DateAcct+"' "
						+"	order by line.m_inventoryline_id "	;	
							
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object>  line = new Vector<Object>();
				line.add(rs.getInt(1));//m_inventoryline_id 0
				line.add(rs.getInt(2));//m_product_id	1
				line.add(rs.getString(3));//value	2
				line.add(rs.getBigDecimal(4));//qty	3
				line.add(rs.getTimestamp(5));//date 4
				line.add(rs.getInt(6));//ad_org_id 5
				line.add(rs.getString(7));//documentno	6
				line.add(rs.getString(8));//inventoryCode	7
				list.add(line);
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		System.out.println(list);
		return list;
	}

	private Vector getLastTransferOrderID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, TransferOrder from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//TransferOrder_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

// ============================== Get Last TransferOrder End ========================//

// ============================== get TransferOrder Start ===================//

	private ArrayList GetTransferOrder(int last_TransferOrder_id, int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList list = new ArrayList();
		
		String sql = "select line.m_movementline_id, prod.m_product_id, prod.value,line.movementqty, "
					+"	m.movementdate, line.ad_org_id ,m.documentno , org.email, org2.email"
					+"	from m_movementline line "
					+"	join m_movement m on(m.m_movement_id= line.m_movement_id) "
					+"	join ad_orginfo org on(line.ad_org_id= org.ad_org_id) "
					+"	join m_locator loc on(line.m_locatorto_id= loc.m_locator_id) "
					+"	join ad_orginfo org2 on( loc.ad_org_id= org2.ad_org_id) "
					+"	join m_product prod on( prod.m_product_id = line.m_product_id) "
					+"	where  line.ad_client_id="+ad_client_id
					+"	and line.m_movementline_id > "+last_TransferOrder_id
					+"  and org.email != org2.email "
					+"	and LENGTH(org.email)>2 and org.email is not null "
					+"	and LENGTH(org.fax)>0 and org.fax is not null "
					+"	and LENGTH(org2.email)>2 and org2.email is not null "
					+"	and LENGTH(org2.fax)>0 and org2.fax is not null "
					+"	and to_char(m.movementdate, 'YYYY-MM-DD') >= '"+DateAcct+"'" 
					+"	order by line.m_movementline_id ";

		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object>  line = new Vector<Object>();
				line.add(rs.getInt(1));//m_movementline_id 0
				line.add(rs.getInt(2));//m_product_id	1
				line.add(rs.getString(3));//value	2
				line.add(rs.getBigDecimal(4));//qty	3
				line.add(rs.getTimestamp(5));//date 4
				line.add(rs.getInt(6));//ad_org_id 5
				line.add(rs.getString(7));//documentno 6
				line.add(rs.getString(8));//from inventory 7
				line.add(rs.getString(9));//to_inventory 8
				list.add(line);
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		System.out.println(list);
		return list;
	}
	
	
	private Vector getLastStockInID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, StockIn from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//StockIn_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

// ============================== Get Last StockIn End ========================//

// ============================== get StockIn Start ===================//

	private ArrayList GetStockIn(int last_StockIn_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList list = new ArrayList();
		
		String sql = " select line.m_inventoryline_id, prod.m_product_id, prod.value,line.qtyinternaluse ,"
					+" line.created, line.ad_org_id "
					+" from m_inventoryline line"
					+" join m_product prod on( prod.m_product_id = line.m_product_id) "
					+" where line.qtyinternaluse < 0  and line.ad_client_id="+ad_client_id
					+" and line.m_inventoryline_id > "+last_StockIn_id  
					+" order by line.m_inventoryline_id ";
	
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object>  line = new Vector<Object>();
				line.add(rs.getInt(1));//m_inventoryline_id 0
				line.add(rs.getInt(2));//m_product_id	1
				line.add(rs.getString(3));//value	2
				line.add(rs.getBigDecimal(4));//qty	3
				line.add(rs.getTimestamp(5));//date 4
				line.add(rs.getInt(6));//ad_org_id 5
				list.add(line);
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		System.out.println(list);
		return list;
	}


	// ============================== ManualSectionDelivery add end ========================//

	// ============================== Get Last ManualSectionDelivery ========================//

	private Vector getLastManualSectionDeliveryID_for_CostCollector() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, CostCollectorDelivery from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//ManualSectionDelivery_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

// ============================== Get Last ManualSectionDelivery End ========================//
	
	
	private Vector getLastManualSectionDeliveryID_for_MProductionLine() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, MProductionLineDelivery from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//ManualSectionDelivery_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

// ============================== get ManualSectionDelivery Start ===================//
	//issue.CostCollectorType='100'
	private ArrayList GetManualSectionDelivery_for_CostCollector(int last_ManualSectionDelivery_id, int ad_client_id) {
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList po_info =  new ArrayList();
		
		String sql = " select issue.PP_Cost_Collector_ID as issue_id , issue.m_product_id as Product , prod.value as code, " 
					+"	issue.dateacct as vdate , issue.movementqty as qty, issue.ad_org_id ,ord.documentno, org.email "
					+"	from PP_Cost_Collector issue "
					+ "	join pp_order ord on( issue.pp_order_id= ord.pp_order_id) "
					+" join ad_orginfo org on(issue.ad_org_id= org.ad_org_id )  "
					+"	join m_product prod on(issue.m_product_id= prod.m_product_id) "
					+"	where issue.CostCollectorType='100' and issue.ad_client_id="+ad_client_id
					+" 	and to_char(issue.dateacct,'YYYY-MM-DD') >= '"+DateAcct+"' "
					+" 	and issue.PP_Cost_Collector_ID > "+last_ManualSectionDelivery_id +" and prod.group2 is not null and LENGTH(prod.group2)>0 "
					+"	and LENGTH(org.email)>2 and org.email is not null and LENGTH(org.fax)>0 "
					+"	and org.fax is not null "
					+"	order by issue.PP_Cost_Collector_ID	";
						
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				
				Vector<Object> line = new Vector<Object> ();
				line.add(rs.getInt(1));//PP_Cost_Collector_ID 0
				line.add(rs.getInt(2));//m_product_id 	1
				line.add(rs.getString(3));//value	2
				line.add(rs.getTimestamp(4));//vdate	3
				line.add(rs.getBigDecimal(5));//qty		4
				line.add(rs.getInt(6));//ad_org_id		5
				line.add(rs.getString(7));//documentno		6
				line.add(rs.getString(8));//ineventory		7
				po_info.add(line);							
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return po_info;		
	}
// ============================== get ManualSectionDelivery End ===================//
	
	
	private ArrayList GetManualSectionDelivery_for_MProductionLine(int last_ManualSectionDelivery_id,int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList po_info = new  ArrayList();	
		
		String sql = " select line.M_productionline_ID as issue_id , line.m_product_id as Product , prod.value as code, " 
					+"	production.created as vdate , line.movementqty as qty , line.ad_org_id,production.M_productionplan_id, org.email  "
					+"	from M_productionline line "
					+"	join M_productionplan production on ( line.M_productionplan_id = production.M_productionplan_id) "
					+"	join ad_orginfo org on( line.ad_org_id= org.ad_org_id ) "
					+"	join m_product prod on(line.m_product_id= prod.m_product_id) "
					+"	where line.movementqty > 0 and  line.ad_client_id="+ad_client_id
					+"	and LENGTH(org.email)>2 and org.email is not null "
					+"	and LENGTH(org.fax)>0 and org.fax is not null "
					+" 	and to_char(line.created,'YYYY-MM-DD') >= '"+DateAcct+"'"
					+" 	and line.M_productionline_ID > "+last_ManualSectionDelivery_id +" and prod.group2 is not null and LENGTH(prod.group2)>0 "
					+"	order by  line.M_productionline_ID ";
			
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object> ();
				line.add(rs.getInt(1));//PP_Cost_Collector_ID 0
				line.add(rs.getInt(2));//m_product_id 	1
				line.add(rs.getString(3));//value	2
				line.add(rs.getTimestamp(4));//vdate	3
				line.add(rs.getBigDecimal(5));//qty		4
				line.add(rs.getInt(6));//ad_org_id		5
				line.add(rs.getString(7));//documentno		6
				line.add(rs.getString(8));//ineventory		7
				po_info.add(line);	
			}
			rs.close();
			pstmt.close();
	
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return po_info;
	}
	
	

	// ============================== Get Last ManualMaterialConsume ========================//

	private Vector getLastManualMaterialConsumeID_for_CostCollector() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, CostCollectorConsume from t_apidata ";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//MaterialConsume
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

// ============================== Get Last ManualSectionConsume End ========================//
	
	
	private Vector getLastManualMaterialConsumeID_for_MProductionLine() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, MProductionLineConsume from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//MProductionLineConsume
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

// ============================== get ManualSectionConsume Start ===================//

	private ArrayList GetManualMaterialConsume_for_CostCollector(int last_ManualMaterialConsume_id,int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList po_info =  new ArrayList();
		
		String sql = " select issue.PP_Cost_Collector_ID as issue_id , issue.m_product_id as Product , prod.value as code, " 
					+"	issue.dateacct as vdate , issue.movementqty as qty, issue.ad_org_id ,ord.documentno, org.email "
					+"	from PP_Cost_Collector issue "
					+ "	join pp_order ord on( issue.pp_order_id= ord.pp_order_id) "
					+" join ad_orginfo org on(issue.ad_org_id= org.ad_org_id )  "
					+"	join m_product prod on(issue.m_product_id= prod.m_product_id) "
					+"	where issue.CostCollectorType='110' and issue.ad_client_id="+ad_client_id
					+" 	and to_char(issue.dateacct,'YYYY-MM-DD') >= '"+DateAcct+"' "
					+" 	and issue.PP_Cost_Collector_ID > "+last_ManualMaterialConsume_id
					+"	and LENGTH(org.email)>2 and org.email is not null and LENGTH(org.fax)>0 "
					+"	and org.fax is not null "
					+"	order by issue.PP_Cost_Collector_ID	";
						
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				
				Vector<Object> line = new Vector<Object> ();
				line.add(rs.getInt(1));//PP_Cost_Collector_ID 0
				line.add(rs.getInt(2));//m_product_id 	1
				line.add(rs.getString(3));//value	2
				line.add(rs.getTimestamp(4));//vdate	3
				line.add(rs.getBigDecimal(5));//qty		4
				line.add(rs.getInt(6));//ad_org_id		5
				line.add(rs.getString(7));//documentno		6
				line.add(rs.getString(8));//ineventory		7
				po_info.add(line);							
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return po_info;
	}
// ============================== get ManualSectionConsume End ===================//
	
	
	private ArrayList GetManualMaterialConsume_for_MProductionLine(int last_ManualMaterialConsume_id, int ad_client_id) {
			
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList po_info = new  ArrayList();	
		
		String sql = " select line.M_productionline_ID as issue_id , line.m_product_id as Product , prod.value as code, " 
					+"	production.movementdate as vdate , line.movementqty as qty , line.ad_org_id ,production.documentno, org.email  "
					+"	from M_productionline line "
					+"	join M_production production on( line.M_production_id= production.M_production_id) "
					+"	join ad_orginfo org on( line.ad_org_id= org.ad_org_id ) "
					+"	join m_product prod on(line.m_product_id= prod.m_product_id) "
					+"	where line.movementqty < 0 and  line.ad_client_id="+ad_client_id
					+"	and LENGTH(org.email)>2 and org.email is not null "
					+"	and LENGTH(org.fax)>0 and org.fax is not null "
					+" 	and to_char(production.movementdate,'YYYY-MM-DD') >= '"+DateAcct+"'"
					+" 	and line.M_productionline_ID > "+last_ManualMaterialConsume_id
					+"	order by  line.M_productionline_ID ";
				
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object> ();
				line.add(rs.getInt(1));//PP_Cost_Collector_ID 0
				line.add(rs.getInt(2));//m_product_id 	1
				line.add(rs.getString(3));//value	2
				line.add(rs.getTimestamp(4));//vdate	3
				line.add(rs.getBigDecimal(5));//qty		4
				line.add(rs.getInt(6));//ad_org_id		5
				line.add(rs.getString(7));//documentno		6
				line.add(rs.getString(8));//ineventory		7
				po_info.add(line);	
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return po_info;
	}
	


	private Vector getLastSaleID() {

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, sale from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//sale_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}


	private HashMap<Integer, ArrayList> GetSaleData(int last_Sale_id, int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		
		HashMap<Integer, ArrayList> so_info = new HashMap<Integer, ArrayList>();
				
		String sql = "select C_Currency_id from C_Currency where iso_code='BDT'";
		int C_Currency_id = DB.getSQLValue(get_TrxName(), sql);
		if (C_Currency_id <= 0){
			throw new IllegalStateException("Currency Not Found In ERP.");
		}	
		
		sql = "select c_doctype_id from c_doctype where name ='AR Invoice' and AD_Client_ID="+ad_client_id;
		int c_doctype_id = DB.getSQLValue(get_TrxName(), sql);
		if (c_doctype_id <= 0){
			throw new IllegalStateException("DocumentType AP Invoice Not Found In ERP.");				
		}
		
		
	/*	sql =" 	select partner.value,partner.c_bpartner_id,product.value,line.m_product_id,invoice.dateacct,line.qtyentered, "
			+"	line.priceactual,invoice.c_invoice_id,invoice.ad_org_id,invoice.documentno,org.email ,loc.name, "
			+" 	partner.taxid "	
			+"	from c_invoice invoice "
			+"	join c_bpartner partner on (invoice.c_bpartner_id = partner.c_bpartner_id) "
			+"	join c_invoiceline line on (line.c_invoice_id = invoice.c_invoice_id) "
			+"	join m_product product on (product.m_product_id = line.m_product_id) "
			+"	join ad_orginfo org on (invoice.ad_org_id = org.ad_org_id) "
			+"  join C_BPartner_Location loc on(loc.C_BPartner_Location_ID= invoice.C_BPartner_Location_ID ) "
			+"	where "
			+"		invoice.ad_client_id = "+ad_client_id
			+"		and invoice.issotrx = 'Y' "
			+"		and invoice.c_invoice_id > "+last_Sale_id
			+"		and invoice.docstatus = 'CO' "
			+"		and invoice.c_doctype_id = "+c_doctype_id
			+"		and invoice.c_currency_id= "+C_Currency_id
			+"		and line.m_product_id != 0 " 
			+"		and LENGTH(org.email)>2 and org.email is not null "
			+"		and LENGTH(org.fax)>0 and org.fax is not null "
			+"		and to_char(invoice.dateacct, 'YYYY-MM-DD') >= '"+DateAcct+"'"
			+"	order by invoice.c_invoice_id ";
														
		
		
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
											
				if(rs.getInt(4) >0  ){
					if(rs.getBigDecimal(7).compareTo(BigDecimal.valueOf(0.0001)) >= 0 ){
						
						int c_order_id=rs.getInt(8);
						
						if(so_info.containsKey(c_order_id))
						{
							ArrayList poData = (ArrayList) so_info.get(c_order_id);
							
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno					
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
								line.add(rs.getString(13));	//
							}
							else{
								line.add("N/A");
							}							
							poData.add(line);
							so_info.put(c_order_id, poData);
						}
						else
						{
							ArrayList poData = new ArrayList();
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
								line.add(rs.getString(13));	//bin
							}
							else{
								line.add("N/A");
							}
							poData.add(line);
							so_info.put(c_order_id, poData);
						}					
					}
				}
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}*/
			
		sql =" 	select partner.value,partner.c_bpartner_id,product.value,line.m_product_id,invoice.dateacct,line.qtyentered, "
				+"	line.priceactual,invoice.c_invoice_id,invoice.ad_org_id,invoice.documentno,org.email ,loc.name, "
				+" 	partner.taxid , line.line, line.description, line.linenetamt   "	
				+"	from c_invoice invoice "
				+"	join c_bpartner partner on (invoice.c_bpartner_id = partner.c_bpartner_id) "
				+"	join c_invoiceline line on (line.c_invoice_id = invoice.c_invoice_id) "
				+"	left join m_product product on (product.m_product_id = line.m_product_id) "
				+"	join ad_orginfo org on (invoice.ad_org_id = org.ad_org_id) "
				+"  join C_BPartner_Location loc on(loc.C_BPartner_Location_ID= invoice.C_BPartner_Location_ID ) "
				+"	where "
				+"		invoice.ad_client_id = "+ad_client_id
				+"		and invoice.issotrx = 'Y' "
				+"		and invoice.c_invoice_id > "+last_Sale_id
				+"		and invoice.docstatus = 'CO' "
				+"		and invoice.c_doctype_id = "+c_doctype_id
				+"		and invoice.c_currency_id= "+C_Currency_id +" and line.isactive='Y' "
				//+"		and line.m_product_id != 0 " 
				+"		and LENGTH(org.email)>2 and org.email is not null "
				+"		and LENGTH(org.fax)>0 and org.fax is not null "
				+"		and to_char(invoice.dateacct, 'YYYY-MM-DD') >= '"+DateAcct+"'"
				+"	order by invoice.c_invoice_id,line.line ";
															
			
			
			try {
				pstmt = DB.prepareStatement(sql,null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
												
					//if(rs.getInt(4) >0  ){
						//if(rs.getBigDecimal(7).compareTo(BigDecimal.valueOf(0.0001)) >= 0 ){
							
							int c_order_id=rs.getInt(8);
							
							if(so_info.containsKey(c_order_id))
							{
								ArrayList poData = (ArrayList) so_info.get(c_order_id);
								
								Vector<Object> line = new Vector<Object> ();				
								line.add(rs.getString(1));//partner_code
								line.add(rs.getInt(2));//partner_id
								line.add(rs.getString(3));//product value
								line.add(rs.getInt(4)); //m_product_id	
								line.add(rs.getTimestamp(5)); //dateAcc
								line.add(rs.getBigDecimal(6));//qty
								line.add(rs.getBigDecimal(7)); //unitprice
								line.add(rs.getInt(8));//c_invoice_id	
								line.add(rs.getInt(9));//ad_org_id	
								line.add(rs.getString(10));//documentno					
								line.add(rs.getString(11));//inventoryCode
								line.add(rs.getString(12));//address
								if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
									line.add(rs.getString(13));	//
								}
								else{
									line.add("N/A");
								}
								line.add(rs.getString(14));//lineNo
								line.add(rs.getString(15));//description
								line.add(rs.getString(16));//linenetamt
								poData.add(line);
								so_info.put(c_order_id, poData);
							}
							else
							{
								ArrayList poData = new ArrayList();
								Vector<Object> line = new Vector<Object> ();				
								line.add(rs.getString(1));//partner_code
								line.add(rs.getInt(2));//partner_id
								line.add(rs.getString(3));//product value
								line.add(rs.getInt(4)); //m_product_id	
								line.add(rs.getTimestamp(5)); //dateAcc
								line.add(rs.getBigDecimal(6));//qty
								line.add(rs.getBigDecimal(7)); //unitprice
								line.add(rs.getInt(8));//c_invoice_id	
								line.add(rs.getInt(9));//ad_org_id	
								line.add(rs.getString(10));//documentno
								line.add(rs.getString(11));//inventoryCode
								line.add(rs.getString(12));//address
								if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
									line.add(rs.getString(13));	//bin
								}
								else{
									line.add("N/A");
								}
								line.add(rs.getString(14));//lineNo
								line.add(rs.getString(15));//description
								line.add(rs.getString(16));//linenetamt
								poData.add(line);
								so_info.put(c_order_id, poData);
							}					
						}
					//}
				//}
				rs.close();
				pstmt.close();
			
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			} 	
			finally {
				try {
					if (rs != null) {
						rs.close();
						rs = null;
					}
					if (pstmt != null) {
						pstmt.close();
						pstmt = null;
					}
				} catch (Exception e) {
					log.log(Level.SEVERE, sql.toString(), e);
				}
			}			
		return so_info;			
	}

	
	
	private Vector getLastPurchaseID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, purchase from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//purchase
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

	private HashMap GetPurchaseData(int last_Purchase_id, int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		
		HashMap<Integer, ArrayList> po_info = new HashMap<Integer, ArrayList>();
				
		String sql = "select C_Currency_id from C_Currency where iso_code='BDT'";
		int C_Currency_id = DB.getSQLValue(get_TrxName(), sql);
		if (C_Currency_id <= 0){
			throw new IllegalStateException("Currency Not Found In ERP.");				
		}		
		sql = "select c_doctype_id from c_doctype where name ='AP Invoice' and AD_Client_ID= "+ad_client_id;
		int c_doctype_id = DB.getSQLValue(get_TrxName(), sql);
		if (c_doctype_id <= 0){
			throw new IllegalStateException("DocumentType AP Invoice Not Found In ERP.");				
		}
						
		sql =" 	select partner.value,partner.c_bpartner_id,product.value,line.m_product_id,invoice.dateacct,line.qtyentered, "
			+"	line.priceactual,invoice.c_invoice_id,invoice.ad_org_id,invoice.documentno,org.email ,loc.name "
			+"	from c_invoice invoice "
			+"	join c_bpartner partner on (invoice.c_bpartner_id = partner.c_bpartner_id) "
			+"	join c_invoiceline line on (line.c_invoice_id = invoice.c_invoice_id) "
			+"	join m_product product on (product.m_product_id = line.m_product_id) "
			+"	join ad_orginfo org on (invoice.ad_org_id = org.ad_org_id) "
			+" join C_BPartner_Location loc on(loc.C_BPartner_Location_ID= invoice.C_BPartner_Location_ID )  "
			+"	where "
			+"		invoice.ad_client_id = "+ad_client_id
			+"		and invoice.issotrx = 'N' "
			+"		and invoice.c_invoice_id > "+last_Purchase_id
			+"		and invoice.docstatus = 'CO' "
			+"		and invoice.c_doctype_id= "+c_doctype_id
			+"		and invoice.c_currency_id= "+C_Currency_id +" and line.isactive='Y' "
			+"		and line.m_product_id != 0 "
			+"		and LENGTH(org.email)>2 and org.email is not null "
			+"		and LENGTH(org.fax)>0 and org.fax is not null "
			+"		and to_char(invoice.dateacct, 'YYYY-MM-DD') >= '"+DateAcct+"'"
			+"	order by invoice.c_invoice_id ";												

		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
											
				if(rs.getInt(4) >0  ){
					if(rs.getBigDecimal(7).compareTo(BigDecimal.valueOf(0.0001)) >= 0 ){
						
						int c_order_id=rs.getInt(8);
						
						if(po_info.containsKey(c_order_id))
						{
							ArrayList poData = (ArrayList) po_info.get(c_order_id);
							
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno					
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							poData.add(line);
							po_info.put(c_order_id, poData);
						}
						else
						{
							ArrayList poData = new ArrayList();
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							poData.add(line);
							po_info.put(c_order_id, poData);
						}					
					}
				}
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return po_info;			
	}
	
	

	private Vector getLastPurchaseIDF() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, purchaseforeign from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//purchase
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

	private HashMap GetPurchaseDataF(int last_Purchase_id, int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList list = new ArrayList();
		HashMap<Integer, ArrayList> po_info = new HashMap<Integer, ArrayList>();
		
		String sql = "select C_Currency_id from C_Currency where iso_code='BDT'";
		int C_Currency_id = DB.getSQLValue(get_TrxName(), sql);
		if (C_Currency_id <= 0){
			throw new IllegalStateException("Currency Not Found In ERP.");
		}
		sql = "select c_doctype_id from c_doctype where name ='AP Invoice' and AD_Client_ID= "+ad_client_id;
		int c_doctype_id = DB.getSQLValue(get_TrxName(), sql);
		if (c_doctype_id <= 0){
			throw new IllegalStateException("DocumentType AP Invoice Not Found In ERP.");				
		}
					
		 sql =" 	select partner.value,partner.c_bpartner_id,product.value,line.m_product_id,invoice.dateacct,line.qtyentered, "
					+"	line.priceactual,invoice.c_invoice_id,invoice.ad_org_id,invoice.documentno,org.email ,loc.name ,bill.bill_of_entry_number"
					+"	from c_invoice invoice "
					+"	join c_bpartner partner on (invoice.c_bpartner_id = partner.c_bpartner_id) "
					+"	join c_invoiceline line on (line.c_invoice_id = invoice.c_invoice_id) "
					+" 	join c_order ord on (ord.c_order_id = invoice.c_order_id) "
					+"	join t_lc lc on (lc.c_order_id = ord.c_order_id)"
					+"	left join t_billofentry bill on ( lc.t_lc_id = bill.t_lc_id)"
					+"	join m_product product on (product.m_product_id = line.m_product_id) "
					+"	join ad_orginfo org on (invoice.ad_org_id = org.ad_org_id) "
					+"  join C_BPartner_Location loc on(loc.c_bpartner_id= partner.c_bpartner_id ) "
					+"	where "
					+"		invoice.ad_client_id = "+ad_client_id
					+"		and invoice.issotrx = 'N' "
					+"		and invoice.c_invoice_id > "+last_Purchase_id
					+"		and invoice.docstatus = 'CO' "
					+"		and invoice.c_doctype_id= "+c_doctype_id
					+"		and invoice.c_currency_id != "+C_Currency_id +" and line.isactive='Y' "
					+"		and line.m_product_id != 0 "
					+"		and LENGTH(org.email)>2 and org.email is not null "
					+"		and LENGTH(org.fax)>2 and org.fax is not null "
					+"		and to_char(invoice.dateacct, 'YYYY-MM-DD') >= '"+DateAcct+"'"
					+"	order by invoice.c_invoice_id ";
														
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
											
				//if(rs.getInt(4) >0  ){
					if(rs.getBigDecimal(7).compareTo(BigDecimal.valueOf(0.0001)) >= 0 ){
						
						int c_order_id=rs.getInt(8);
						
						if(po_info.containsKey(c_order_id))
						{
							ArrayList poData = (ArrayList) po_info.get(c_order_id);
							
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno					
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty())
							{
								line.add(rs.getString(13));//bill
							}
							else
							{
								line.add("000000");//bill
							}						
							poData.add(line);
							po_info.put(c_order_id, poData);
						}
						else
						{
							ArrayList poData = new ArrayList();
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty())
							{
								line.add(rs.getString(13));//bill
							}
							else
							{
								line.add("000000");//bill
							}
							poData.add(line);
							po_info.put(c_order_id, poData);
						}					
					}
				//}
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return po_info;			
	}
	


	private int getLastPO() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int c_order_id=0;

		String sql =" select purchase from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				
				c_order_id = rs.getInt(1);//purchase
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return c_order_id;
	}

	private Timestamp getDateAcct(String pDoc, String trxname) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp date=null;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select dateacct from c_invoice where documentno = '"+pDoc+"'" ;		
	
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				date= rs.getTimestamp(1);
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return date;
	}

	private Vector getLastDebitNoteID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, DebitNote from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//DebitNote
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

	private HashMap GetDebitNoteData(int last_DebitNote_id, int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		
		HashMap<Integer, ArrayList> po_info = new HashMap<Integer, ArrayList>();
				
		String sql = "select C_Currency_id from C_Currency where iso_code='BDT'";
		int C_Currency_id = DB.getSQLValue(get_TrxName(), sql);
		if (C_Currency_id <= 0){
			throw new IllegalStateException("Currency Not Found In ERP.");				
		}		
		sql = "select c_doctype_id from c_doctype where name ='AP Invoice' and AD_Client_ID= "+ad_client_id;
		int c_doctype_id = DB.getSQLValue(get_TrxName(), sql);
		if (c_doctype_id <= 0){
			throw new IllegalStateException("DocumentType AP Invoice Not Found In ERP.");				
		}
						
		sql =" 	select partner.value,partner.c_bpartner_id,product.value,line.m_product_id,invoice.dateacct,line.qtyentered, "
			+"	line.priceactual,invoice.c_invoice_id,invoice.ad_org_id,invoice.documentno,org.email ,loc.name ,invoice.description"
			+"	from c_invoice invoice "
			+"	join c_bpartner partner on (invoice.c_bpartner_id = partner.c_bpartner_id) "
			+"	join c_invoiceline line on (line.c_invoice_id = invoice.c_invoice_id) "
			+"	join m_product product on (product.m_product_id = line.m_product_id) "
			+"	join ad_orginfo org on (invoice.ad_org_id = org.ad_org_id) "
			+" join C_BPartner_Location loc on(loc.C_BPartner_Location_ID= invoice.C_BPartner_Location_ID )  "
			+"	where "
			+"		invoice.ad_client_id = "+ad_client_id
			+"		and invoice.issotrx = 'N' "
			+"		and invoice.c_invoice_id > "+last_DebitNote_id
			+"		and invoice.docstatus ='RE' "
			+"		and invoice.c_doctype_id= "+c_doctype_id
			+"		and invoice.c_currency_id= "+C_Currency_id +" and line.isactive='Y' "
			+"		and line.m_product_id != 0 "
			+"		and LENGTH(org.email)>2 and org.email is not null "
			+"		and LENGTH(org.fax)>0 and org.fax is not null "
			+"		and to_char(invoice.dateacct, 'YYYY-MM-DD') >= '"+DateAcct+"'"
			+"	order by invoice.c_invoice_id ";
															

		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
											
				if(rs.getInt(4) >0  ){
					if(rs.getBigDecimal(7).compareTo(BigDecimal.valueOf(0.0001)) >= 0 ){
						
						int c_order_id=rs.getInt(8);
						
						if(po_info.containsKey(c_order_id))
						{
							ArrayList poData = (ArrayList) po_info.get(c_order_id);
							
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno					
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							line.add(rs.getString(13));//description
							poData.add(line);
							po_info.put(c_order_id, poData);
						}
						else
						{
							ArrayList poData = new ArrayList();
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							line.add(rs.getString(13));//description
							poData.add(line);
							po_info.put(c_order_id, poData);
						}					
					}
				}
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return po_info;			
	}

	

	private int getLastSO() {

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int c_order_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select sale from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				
				c_order_id = rs.getInt(1);//sale_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return c_order_id;
	}

	private Vector getLastCreditNoteID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, CreditNote from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//CreditNote
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

	private HashMap GetCreditNoteData(int last_CreditNote_id,int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		
		HashMap<Integer, ArrayList> so_info = new HashMap<Integer, ArrayList>();
				
		String sql = "select C_Currency_id from C_Currency where iso_code='BDT'";
		int C_Currency_id = DB.getSQLValue(get_TrxName(), sql);
		if (C_Currency_id <= 0){
			throw new IllegalStateException("Currency Not Found In ERP.");
		}	
		
		sql = "select c_doctype_id from c_doctype where name ='AR Invoice' and AD_Client_ID="+ad_client_id;
		int c_doctype_id = DB.getSQLValue(get_TrxName(), sql);
		if (c_doctype_id <= 0){
			throw new IllegalStateException("DocumentType AP Invoice Not Found In ERP.");				
		}
		
		
		sql =" 	select partner.value,partner.c_bpartner_id,product.value,line.m_product_id,invoice.dateacct,line.qtyentered, "
			+"	line.priceactual,invoice.c_invoice_id,invoice.ad_org_id,invoice.documentno,org.email ,loc.name, "
			+" 	partner.taxid ,invoice.description "	
			+"	from c_invoice invoice "
			+"	join c_bpartner partner on (invoice.c_bpartner_id = partner.c_bpartner_id) "
			+"	join c_invoiceline line on (line.c_invoice_id = invoice.c_invoice_id) "
			+"	join m_product product on (product.m_product_id = line.m_product_id) "
			+"	join ad_orginfo org on (invoice.ad_org_id = org.ad_org_id) "
			+"  join C_BPartner_Location loc on(loc.C_BPartner_Location_ID= invoice.C_BPartner_Location_ID ) "
			+"	where "
			+"		invoice.ad_client_id = "+ad_client_id
			+"		and invoice.issotrx = 'Y' "
			+"		and invoice.c_invoice_id > "+last_CreditNote_id
			+"		and invoice.docstatus = 'RE' "
			+"		and invoice.c_doctype_id = "+c_doctype_id
			+"		and invoice.c_currency_id= "+C_Currency_id +" and line.isactive='Y' "
			+"		and line.m_product_id != 0 "
			+"		and LENGTH(org.email)>2 and org.email is not null "
			+"		and LENGTH(org.fax)>0 and org.fax is not null "
			+"		and to_char(invoice.dateacct, 'YYYY-MM-DD') >= '"+DateAcct+"'"
			+"	order by invoice.c_invoice_id ";
														
			
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
											
				if(rs.getInt(4) >0  ){
					if(rs.getBigDecimal(7).compareTo(BigDecimal.valueOf(0.0001)) >= 0 ){
						
						int c_order_id=rs.getInt(8);
						
						if(so_info.containsKey(c_order_id))
						{
							ArrayList poData = (ArrayList) so_info.get(c_order_id);
							
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno					
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
								line.add(rs.getString(13));	//
							}
							else{
								line.add("N/A");
							}
							line.add(rs.getString(14));//desc
							poData.add(line);
							so_info.put(c_order_id, poData);
						}
						else
						{
							ArrayList poData = new ArrayList();
							Vector<Object> line = new Vector<Object> ();				
							line.add(rs.getString(1));//partner_code
							line.add(rs.getInt(2));//partner_id
							line.add(rs.getString(3));//product value
							line.add(rs.getInt(4)); //m_product_id	
							line.add(rs.getTimestamp(5)); //dateAcc
							line.add(rs.getBigDecimal(6));//qty
							line.add(rs.getBigDecimal(7)); //unitprice
							line.add(rs.getInt(8));//c_invoice_id	
							line.add(rs.getInt(9));//ad_org_id	
							line.add(rs.getString(10));//documentno
							line.add(rs.getString(11));//inventoryCode
							line.add(rs.getString(12));//address
							if(rs.getString(13) != null && !rs.getString(13).isEmpty()){
								line.add(rs.getString(13));	//bin
							}
							else{
								line.add("N/A");
							}
							line.add(rs.getString(14));//desc
							poData.add(line);
							so_info.put(c_order_id, poData);
						}					
					}
				}
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return so_info;			
	}
	
	

	private Vector getLastVendorID() {

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, vendor_id from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//vendor_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

	private ArrayList GetVendorData(int last_Vendor_id, int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList list = new ArrayList();
		
		String sql = "	select name, value , ad_org_id , c_bpartner_id , binno , poreference " //TaxID "
						+"	from c_bpartner cb where  ad_client_id="+ad_client_id
						+"	and c_bpartner_id > "+last_Vendor_id
					//	+" and  (binno is not null or poreference is not null) "
						+"	order by c_bpartner_id  ";
							
				/* "	select name, value , ad_org_id , c_bpartner_id , TaxID "
					+"	from c_bpartner cb where isvendor='Y' and  ad_client_id="+ad_client_id+" and "
					+"	c_bpartner_id > "+last_Vendor_id
					+"	order by c_bpartner_id  ";*/
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object> ();				
				line.add(rs.getString(1));//name
				line.add(rs.getString(2));//value
				line.add(rs.getInt(3));//ad_org_id
				line.add(rs.getInt(4)); //c_bpartner_id	
				/*if( rs.getString(5) != null && rs.getString(5).length()>4 ){
					line.add(rs.getString(5));	//binno
				}
				else{
					if(rs.getString(6) != null && rs.getString(6).length()> 4){
						line.add(rs.getString(6));	//NID
					}*/
				/*if( rs.getString(5) != null  ){
					
					int bin= Integer.valueOf(rs.getString(5)).intValue();
					if(bin>0){
						line.add(rs.getString(5));	//binno
					}
					else{
						
						if(rs.getString(6) != null){
							int nid= Integer.valueOf(rs.getString(6)).intValue();
							if(nid>0){
								line.add(rs.getString(6));	//nid
							}
						}
					}
				}
				else{
					if(rs.getString(6) != null){
						int nid= Integer.valueOf(rs.getString(6)).intValue();
						if(nid>0){
							line.add(rs.getString(6));	//nid
						}
					}
					else 
						continue;
				}*/
				if( rs.getString(5) != null  && rs.getString(5).length()>2){
						
						line.add(rs.getString(5));	//binno
					}
					else{
							
							if(rs.getString(6) != null && rs.getString(6).length()>2){
								
									line.add(rs.getString(6));	//nid								
							}
							else { 
								//continue;
								line.add("N/A");	//nid	
							}						
					}


				//line.add(rs.getString(5));//NID 
				list.add(line);
				System.out.println("v:\n"+ line);
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		//System.out.println("Vendor\n"+list);
		return list;		
	}


	

	private Vector getLastCustomerID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, customer from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//customer_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}
	
	private ArrayList GetCustomerData(int last_customer_id, int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList list = new ArrayList();
		
		String sql = "	select name, value , ad_org_id , c_bpartner_id , binno, poreference "//TaxID "
					+"	from c_bpartner cb where ad_client_id="+ad_client_id
					+"	and c_bpartner_id > "+last_customer_id
					//+" and (binno is not null or poreference is not null) "
					+"	order by c_bpartner_id  ";
		
		/*"	select name, value , ad_org_id , c_bpartner_id , TaxID "
		+"	from c_bpartner cb where iscustomer='Y' and  ad_client_id="+ad_client_id+" and "
		+"	c_bpartner_id > "+last_customer_id
		+"	order by c_bpartner_id  ";*/
		
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object> ();				
				line.add(rs.getString(1));//name
				line.add(rs.getString(2));//value
				line.add(rs.getInt(3));//ad_org_id
				line.add(rs.getInt(4)); //c_bpartner_id	

				if( rs.getString(5) != null  && rs.getString(5).length()>2){
						
						line.add(rs.getString(5));	//binno
					}
					else{
							
							if(rs.getString(6) != null && rs.getString(6).length()>2){
								
									line.add(rs.getString(6));	//nid								
							}
							else { 
								//continue;
								line.add("N/A");	//nid	
							}						
					}



				/*if( rs.getString(5) != null  ){
					
					int bin= Integer.valueOf(rs.getString(5)).intValue();
					if(bin>0){
						line.add(rs.getString(5));	//binno
					}
					else{
						
						if(rs.getString(6) != null){
							int nid= Integer.valueOf(rs.getString(6)).intValue();
							if(nid>0){
								line.add(rs.getString(6));	//nid
							}
						}
					}
				}
				else{
					if(rs.getString(6) != null){
						int nid= Integer.valueOf(rs.getString(6)).intValue();
						if(nid>0){
							line.add(rs.getString(6));	//nid
						}
					}
					else 
						continue;
				}*/
			/*	if(rs.getString(6) != null && !rs.getString(6).isEmpty()){
					line.add(rs.getString(5));	//NID
				}
				else{
					continue;
				}*/
				//line.add(rs.getString(5));//NID 
				list.add(line);
				System.out.println("customer:\n"+ line);
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}//System.out.println("customer:\n"+ list);
		return list;	
	}

	//============================= Add Product =====================================//

	private String getUOM() {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String 	uom="";
		
		String sql = " select x12de355 from  c_uom  where name ='Pieces'  ";
										
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				uom= rs.getString(1);
			}
			rs.close();
			pstmt.close();
			
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return uom;
	}

	//============================= Add Product End =====================================//

	//============================= Get Last Product uploaded =====================================//

	private ArrayList GetServiceFromChargeData(int last_ServiceFromCharge_id,  int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList list = new ArrayList();
		
		String sql = " select c_charge_id, name,ad_org_id,isrebateable  "
					+"	from c_charge "
					+"	where ad_client_id= "+ad_client_id +" and c_charge_id > "+last_ServiceFromCharge_id
					+ "	and name not in( select name from  m_product where ad_client_id="+ad_client_id +") "
							+ "order by c_charge_id ";
								
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object> ();
				line.add(rs.getInt(1)); //c_charge_id
				line.add(rs.getString(2));//name
				line.add(rs.getInt(3));//ad_org_id	
				line.add(rs.getString(4));//ad_org_id	
				list.add(line);
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		System.out.println(list);
		return list;
	}

	private Vector getLastServiceFromChargeID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int charge_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, charge from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//charge_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}

	private Vector getLastProductID() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int product_id=0;
		Vector<Object> line = new Vector<Object> ();

		String sql =" select t_apidata_id, product from t_apidata ta";		
	
		try {
			pstmt = DB.prepareStatement(sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				line.add(rs.getInt(1)); //t_apidata_id
				line.add(rs.getInt(2));//product_id
			}							
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return line;
	}
	//============================= Get Last Product Uploaded End =====================================//


	private ArrayList GetProductData(int last_product_id, int ad_client_id) {
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList list = new ArrayList();
		
		String sql = "	select mp.m_product_id,mp.ad_org_id, mp.ad_client_id,mp.name, uom.x12de355, mp.group2,mp.value,mp.producttype ,mp.isbom, mp.upc "
							+"	from m_product mp "
							+"		join c_uom uom on(mp.c_uom_id= uom.c_uom_id) "
							+"	where "
							+"		mp.m_product_id > "+last_product_id
							+"		and mp.ad_client_id="+ad_client_id
							+"		and mp.producttype in ('I','S','E','A')  "
						//	+ "	and mp.upc is not null	" 
							+"	order by mp.m_product_id "; 
								
		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object> ();
				line.add(rs.getInt(1)); //m_product_id
				line.add(rs.getInt(2));//ad_org_id
				line.add(rs.getInt(3));//ad_client_id
				line.add(rs.getString(4));//name
				line.add(rs.getString(5));//c_uom
				line.add(rs.getString(6));//group2	
				String res= rs.getString(6);
				if(res != null && !res.isEmpty()){
					line.add("Y");	//
				}
				else{
					line.add("N");
				}
				line.add(rs.getString(7));//value	
				line.add(rs.getString(8));//productType	
				line.add(rs.getString(9));//productType	
				line.add(rs.getString(10));//hscode
				list.add(line);
			}
			rs.close();
			pstmt.close();
		
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} 	
		finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		System.out.println(list);
		return list;
	}	
			
/*	private String			m_trxName = null;
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx */
}
