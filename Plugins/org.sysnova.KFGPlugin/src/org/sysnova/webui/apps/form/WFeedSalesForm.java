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

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;

import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.FDialog1;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.sysnova.model.KfgDiscountCalc;
import org.sysnova.model.MOrderExt;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MActivity;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.SundrySales;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;

public class WFeedSalesForm extends SundrySales implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Product to create BOMs from */
	private MProduct m_product;
	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFeedSalesForm.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	private Label activityLabel = new Label(); // 09 Oct 13
	private Label wareHouseLabel = new Label();
	private Label bpartnerLabel = new Label();
	private Label priceListLabel = new Label();
	private Label descLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** Other parameters */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	// String trxName=Trx.createTrxName("KAgntsundrySalesbyShusmita"); // 16 Nov 13
	String trxName = "KAgntsundrySalesbyShusmita"; // 16 Nov 13
	Boolean isSaveAll = true; // 16 Nov 13
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	private ArrayList<WPAttributeEditor1> m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute = null;

	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	private int C_Activity_ID = 0;
	/** Line Counter */
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/** List of Sales quantities */
	private ArrayList m_SalesQtyList = new ArrayList();
	// private ArrayList<Textbox> m_SalesQtyList = new ArrayList<Textbox>();
	// private ArrayList<Textbox> m_SalesPriceList = new ArrayList<Textbox>();
	private ArrayList m_SalesPriceList = new ArrayList();

	private String info = "";

	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Listbox activityField = new Listbox(); // 09 Oct 13
	private WSearchEditor bpartnerSearch = null;
	private Listbox priceListField = new Listbox(); // 06 Aug 09

	ArrayList productList = new ArrayList();

	// Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row summaryRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;

	private Label dateLabel = new Label();
	//private WDateEditor dateField = new WDateEditor();
	private WDateEditor dateField = new WDateEditor("dateField", true, false, true,null);
	
	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	String versionNo = "v 1.1.4beta 2010/05/23"; // 23 May 10 11.38 AM
	int AD_Client_ID = 0;// 10 Aug 09
	int orgID = 0; // 11 Aug 09
	boolean isEntered = false; // 29 July 09
	private String description;// 18 Aug 09
	private HashMap summaryMap = new HashMap(); // 12 Oct 09
	Grid summaryLayout = GridFactory.newGridLayout(); // 03 Nov 09
	Rows summaryRows = summaryLayout.newRows();// 03 Nov 09
	HashMap m_discountMap = new HashMap();
	private Listbox productCategoryField = new Listbox();// 08 Nov 09
	private int productCategory_ID = 0;

	///////////////////////////////
	private Textbox desc; // 12 Aug 09
	int old_productCategory_ID = 0;
	int m_C_BPartner_ID = 0;// 23 Mar 10
	private StatusBarPanel statusBar = new StatusBarPanel(); // 03 May 10
	/////////////////////////////////////////////////////////////

	BigDecimal markupValueforchicken = new BigDecimal(.15);
	BigDecimal markupValuefortray = new BigDecimal(.10);

	// ======================================
	private Label refProductLabel = new Label("Generic Product");
	// private Listbox refProductField = new Listbox();
	private Textbox refProductField = new Textbox();
	int Ref_M_Product_ID = 0;
	private Label ProductLabel = new Label("Select Product");
	private Listbox ProductField = new Listbox();
	int M_Product_ID = 0;
	private Button addbtn = new Button();

	private Label ProductSearchLabel = new Label("Product Code ");
	private Textbox ProductSearchField = new Textbox();
	int ext_M_Product_ID = 0;

	private ArrayList m_deleteList = new ArrayList();
		
	int M_Shipper_ID=0;
	private Label shipperLabel = new Label("Shipper");
	private Listbox shipperField = new Listbox();
	
	int m_c_order_ID=0;
	// ===================================

	public WFeedSalesForm() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			// Top Selection Panel
			// 17 June 09

			if (getPriceList() == 0) {
				String sms = "Pricelist Error. KaziFarmsGroupSales Pricelist is not found.";
				FDialog.warn(m_WindowNo, sms, "Error");
				return;

			}

			int StatusID = getStatusID();
			if (StatusID == 0) {
				createSelectionPanel();
			} else if (StatusID == 1) {
				createSelectionPanel1();
			} else if (StatusID == 2) {
				createSelectionPanel2();
			}
			// Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo window
	 * @param frame    parent frame
	 */
	/*
	 * protected void initForm() { log.info(""); Env.setContext(Env.getCtx(),
	 * m_WindowNo, "", ""); try { confirmPanel = new ConfirmPanel(true);
	 * dynParameter(); // Top Selection Panel //17 June 09
	 * 
	 * if(getPriceList()== 0) { String
	 * sms="Pricelist Error. KaziFarmsGroupSales Pricelist is not found.";
	 * FDialog.warn(m_WindowNo,sms, "Error"); return ;
	 * 
	 * }
	 * 
	 * int StatusID =getStatusID(); if(StatusID==0) { createSelectionPanel(); } else
	 * if(StatusID==1) { createSelectionPanel1(); } else if(StatusID==2) {
	 * createSelectionPanel2(); } // Center createMainPanel();
	 * confirmPanel.addActionListener(Events.ON_CLICK, this); } catch(Exception e) {
	 * log.log(Level.SEVERE, "", e); } }
	 */
	// init

	/**
	 * Dispose
	 */
	public void dispose() {
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();

		if (m_selectionList != null)
			m_selectionList.clear();

		if (m_productList != null)
			m_productList.clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		productList.clear();
	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		dateField.addValueChangeListener(this);
		
		// 17 June 09
		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {

				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				} else {
					// System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
				}
			}
		}

		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
			KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
			if (keyNamePair != null && keyNamePair.length == 2) {
				status_id = 2;
			} else {
				status_id = 1;
			}
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);// 11 Aug 09
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	int pricelist_id = 0;

	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText("SalesDate");
		priceListLabel.setValue("PriceList");
		activityLabel.setValue("Activity"); // 09 Oct 13

		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");

		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		// Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setStyle("width:200px");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 3);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		locatorField.setStyle("width:200px");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 3);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 3);

		row1 = rows.newRow();
		// Date

		// Modified by Shusmita to show all category on 01-02-14
		// product category
		Label productCategoryLabel = new Label("ProductCategory:");
		/*
		 * productCategoryField.setRows(1); productCategoryField.setMold("select");
		 * productCategoryField.setName("ProductCategory");
		 * productCategoryField.setStyle("width:250px"); KeyNamePair[]
		 * productCategoryPair = null ; ArrayList<KeyNamePair> list = new
		 * ArrayList<KeyNamePair>(); list.add (new KeyNamePair(-1, "-Select-"));
		 * list.add(new KeyNamePair(1, "All")); KeyNamePair[]
		 * retValue1=getProductCategory(); //list.add(retValue1); KeyNamePair[] retValue
		 * = new KeyNamePair[list.size()]; list.toArray(retValue);
		 * productCategoryPair=retValue;
		 * 
		 * for (int i = 0; i < productCategoryPair.length; i++) {
		 * productCategoryField.appendItem(productCategoryPair[i].getName(),
		 * productCategoryPair[i]); } if(AD_Role_Name.equals("Feed Sales")) {
		 * productCategoryField.setSelectedIndex(2); setold_productCategory_ID(2); }
		 * else { productCategoryField.setSelectedIndex(1);
		 * setold_productCategory_ID(1); } productCategoryField.setEnabled(false);
		 */

		/*
		 * KeyNamePair[] productCategoryKeyNamePair =getProductCategory();
		 * productCategoryField.setRows(1); productCategoryField.setMold("select");
		 * productCategoryField.setName("ProductCategory");
		 * productCategoryField.setStyle("width:250px");
		 * //productCategoryField.appendItem("", 0); KeyNamePair[] productCategoryPair =
		 * null ; ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>(); list.add
		 * (new KeyNamePair(-1, "-Select-")); list.add(new KeyNamePair(1, "All"));
		 * KeyNamePair[] retValue = new KeyNamePair[list.size()];
		 * list.toArray(retValue); productCategoryPair=retValue;
		 * 
		 * for (int j = 0; j < productCategoryPair.length; j++) {
		 * productCategoryField.appendItem(productCategoryPair[j].getName(),
		 * productCategoryPair[j]); }
		 * 
		 * for (int i = 0; i < productCategoryKeyNamePair.length; i++) {
		 * if(productCategoryKeyNamePair[i].getName()=="" && i==0) { continue; }
		 * productCategoryField.appendItem(productCategoryKeyNamePair[i].getName(),
		 * productCategoryKeyNamePair[i]); }
		 * 
		 * row1.appendCellChild(productCategoryLabel,1);
		 * row1.appendCellChild(productCategoryField,3);
		 * productCategoryField.addActionListener(this);
		 * productCategoryField.addEventListener(Events.ON_SELECT, this);
		 */

		//row1.appendCellChild(refProductLabel, 1);
		//row1.appendCellChild(refProductField, 3);
		//refProductField.addEventListener(Events.ON_CHANGE, this);
		/*
		 * KeyNamePair[] refProductKeyNamePair = getRefProduct();
		 * refProductField.setRows(1); refProductField.setMold("select");
		 * refProductField.setStyle("width:200px");
		 * 
		 * for (int i = 0; i < refProductKeyNamePair.length; i++) {
		 * refProductField.appendItem(refProductKeyNamePair[i].getName(),
		 * refProductKeyNamePair[i]); }
		 * refProductField.addEventListener(Events.ON_SELECT, this);
		 */

		//row1.appendCellChild(ProductLabel, 1);
		//row1.appendCellChild(ProductField, 3);
		
		row1.appendCellChild(ProductSearchLabel, 1);
		row1.appendCellChild(ProductSearchField, 3);
		ProductSearchField.setTooltip("Enter Code");
		ProductSearchField.addEventListener(Events.ON_CHANGE, this);

		addbtn.setLabel("ADD");
		row1.appendCellChild(addbtn, 1);
		addbtn.addActionListener(this);
		
		KeyNamePair[] ProductKeyNamePair = getProduct(Ref_M_Product_ID);
		ProductField.setRows(1);
		ProductField.setMold("select");
		ProductField.setStyle("width:200px");

		for (int i = 0; i < ProductKeyNamePair.length; i++) {
			ProductField.appendItem(ProductKeyNamePair[i].getName(), ProductKeyNamePair[i]);
		}
		ProductField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(bpartnerLabel, 2);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		
		row1.appendCellChild(shipperLabel, 1);
		row1.appendCellChild(shipperField, 3);

		KeyNamePair[] shipperKeyNamePair = getshipper();
		shipperField.setRows(1);
		shipperField.setMold("select");
		shipperField.setStyle("width:200px");

		for (int i = 0; i < shipperKeyNamePair.length; i++) {
			shipperField.appendItem(shipperKeyNamePair[i].getName(), shipperKeyNamePair[i]);
		}
		shipperField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		// row1 = rows.newRow();

		/*
		 * try { pricelist_id=getPriceListID(getOrgID()); } catch (Exception e) {
		 * System.out.println("getPriceListID Exception:"+e.getMessage());
		 * FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
		 * isEntered=false;// 29 July 09 return; }
		 */

		priceListField.removeAllItems();
		KeyNamePair[] priceListKeyNamePair = getPriceLists();
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setStyle("width:200px");

		int priceList_index = 0;
		for (int i = 0; i < priceListKeyNamePair.length; i++) {
			priceListField.appendItem(priceListKeyNamePair[i].getName(), priceListKeyNamePair[i]);
			if (priceListKeyNamePair[i].getKey() != -1 && pricelist_id <= 0) {
				int pricelistid_key = priceListKeyNamePair[i].getKey();
				pricelist_id = pricelistid_key;

				/*
				 * if(pricelistid_key==pricelist_id) { priceList_index=i; }
				 */
			}
		}
		priceListField.addEventListener(Events.ON_SELECT, this);

		if (pricelist_id <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
			isEntered = false;
			return;
		}

		priceListField.setSelectedIndex(1);
		// priceListField.setEnabled(false);

		// row1 = rows.newRow();

		row1.appendCellChild(priceListLabel, 1);
		row1.appendCellChild(priceListField, 3);

		// 09 Oct 13 by Shusmita
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("Activity");
		activityField.setStyle("width:200px");

		for (int i = 0; i < activityKeyNamePair.length; i++) {
			activityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
		}

		row1.appendCellChild(activityLabel, 1);
		row1.appendCellChild(activityField, 3);
		activityField.addEventListener(Events.ON_SELECT, this);

		

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		// desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 7);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	/*
	 * @date 17 June 09
	 */

	private void createSelectionPanel1() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText("SalesDate");
		priceListLabel.setValue("PriceList");
		activityLabel.setValue("Activity"); // 09 Oct 13
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		// Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		// org
		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 1);

		// wh
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setStyle("width:200px");

		int wareHouseId = 0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() != -1) {
				wareHouseId = wareHouseKeyNamePair[1].getKey();
			}
		}
		//
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		row1.appendCellChild(wareHouseLabel.rightAlign(), 1);
		row1.appendCellChild(wareHouseField, 1);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		locatorField.setStyle("width:200px");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField, 3);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		// Date
		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 1);

		// Modified by Shusmita to show all category
		// product category
		Label productCategoryLabel = new Label("ProductCategory:");
		/*
		 * productCategoryField.setRows(1); productCategoryField.setMold("select");
		 * productCategoryField.setName("ProductCategory");
		 * productCategoryField.setStyle("width:250px"); KeyNamePair[]
		 * productCategoryPair = null ; ArrayList<KeyNamePair> list = new
		 * ArrayList<KeyNamePair>(); list.add (new KeyNamePair(-1, "-Select-"));
		 * list.add(new KeyNamePair(1, "All")); KeyNamePair[]
		 * retValue1=getProductCategory(); //list.add(retValue1); KeyNamePair[] retValue
		 * = new KeyNamePair[list.size()]; list.toArray(retValue);
		 * productCategoryPair=retValue;
		 * 
		 * for (int i = 0; i < productCategoryPair.length; i++) {
		 * productCategoryField.appendItem(productCategoryPair[i].getName(),
		 * productCategoryPair[i]); } if(AD_Role_Name.equals("Feed Sales")) {
		 * productCategoryField.setSelectedIndex(2); setold_productCategory_ID(2); }
		 * else { productCategoryField.setSelectedIndex(1);
		 * setold_productCategory_ID(1); } productCategoryField.setEnabled(false);
		 */

		/*
		 * KeyNamePair[] productCategoryKeyNamePair =getProductCategory();
		 * productCategoryField.setRows(1); productCategoryField.setMold("select");
		 * productCategoryField.setName("ProductCategory");
		 * productCategoryField.setStyle("width:250px");
		 * //productCategoryField.appendItem("", 0); KeyNamePair[] productCategoryPair =
		 * null ; ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>(); list.add
		 * (new KeyNamePair(-1, "-Select-")); list.add(new KeyNamePair(1, "All"));
		 * KeyNamePair[] retValue = new KeyNamePair[list.size()];
		 * list.toArray(retValue); productCategoryPair=retValue;
		 * 
		 * for (int j = 0; j < productCategoryPair.length; j++) {
		 * productCategoryField.appendItem(productCategoryPair[j].getName(),
		 * productCategoryPair[j]); }
		 * 
		 * for (int i = 0; i < productCategoryKeyNamePair.length; i++) {
		 * if(productCategoryKeyNamePair[i].getName()=="" && i==0) { continue; }
		 * productCategoryField.appendItem(productCategoryKeyNamePair[i].getName(),
		 * productCategoryKeyNamePair[i]); }
		 * 
		 * row1.appendCellChild(productCategoryLabel.rightAlign(),1);
		 * row1.appendCellChild(productCategoryField,1);
		 * productCategoryField.addActionListener(this);
		 * productCategoryField.addEventListener(Events.ON_SELECT, this);
		 * 
		 */

		row1.appendCellChild(ProductSearchLabel, 1);
		row1.appendCellChild(ProductSearchField, 3);
		ProductSearchField.setTooltip("Enter Code");
		ProductSearchField.addEventListener(Events.ON_CHANGE, this);

		addbtn.setLabel("ADD");
		row1.appendCellChild(addbtn, 1);
		addbtn.addActionListener(this);
		
		
		//row1.appendCellChild(refProductLabel, 1);
		//row1.appendCellChild(refProductField, 3);
		//refProductField.addEventListener(Events.ON_CHANGE, this);
		/*
		 * KeyNamePair[] refProductKeyNamePair = getRefProduct();
		 * refProductField.setRows(1); refProductField.setMold("select");
		 * refProductField.setStyle("width:200px");
		 * 
		 * for (int i = 0; i < refProductKeyNamePair.length; i++) {
		 * refProductField.appendItem(refProductKeyNamePair[i].getName(),
		 * refProductKeyNamePair[i]); }
		 * refProductField.addEventListener(Events.ON_SELECT, this);
		 */

		//row1.appendCellChild(ProductLabel, 1);
		//row1.appendCellChild(ProductField, 3);

		KeyNamePair[] ProductKeyNamePair = getProduct(Ref_M_Product_ID);
		ProductField.setRows(1);
		ProductField.setMold("select");
		ProductField.setStyle("width:200px");

		for (int i = 0; i < ProductKeyNamePair.length; i++) {
			ProductField.appendItem(ProductKeyNamePair[i].getName(), ProductKeyNamePair[i]);
		}
		ProductField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(bpartnerLabel.rightAlign(), 2);
		row1.appendCellChild(bpartnerSearch.getComponent(), 4);

		row1 = rows.newRow();

		// Locator

		// row1 = rows.newRow();
		// int pricelist_id=0;
		/*
		 * try { pricelist_id=getPriceListID(getOrgID()); } catch (Exception e) {
		 * System.out.println("getPriceListID Exception:"+e.getMessage());
		 * FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
		 * isEntered=false;// 29 July 09 return; }
		 */

		priceListField.removeAllItems();
		KeyNamePair[] priceListKeyNamePair = getPriceLists();
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setStyle("width:200px");

		int priceList_index = 0;
		for (int i = 0; i < priceListKeyNamePair.length; i++) {
			priceListField.appendItem(priceListKeyNamePair[i].getName(), priceListKeyNamePair[i]);
			if (priceListKeyNamePair[i].getKey() != -1) {
				int pricelistid_key = priceListKeyNamePair[i].getKey();
				pricelist_id = pricelistid_key;

				/*
				 * if(pricelistid_key==pricelist_id) { priceList_index=i; }
				 */
			}
		}
		priceListField.addEventListener(Events.ON_SELECT, this);
		if (pricelist_id <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
			isEntered = false;
			return;
		}

		priceListField.setSelectedIndex(1);
		priceListField.setEnabled(false);

		row1.appendCellChild(priceListLabel.rightAlign(), 1);
		row1.appendCellChild(priceListField, 1);

		// 09 Oct 13
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("Activity");
		activityField.setStyle("width:200px");

		for (int i = 0; i < activityKeyNamePair.length; i++) {
			activityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
		}

		row1.appendCellChild(activityLabel.rightAlign(), 1);
		row1.appendCellChild(activityField, 1);
		activityField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(ProductSearchLabel, 1);
		row1.appendCellChild(ProductSearchField, 3);
		ProductSearchField.setTooltip("Enter Code");
		ProductSearchField.addEventListener(Events.ON_CHANGE, this);

		addbtn.setLabel("ADD");
		row1.appendCellChild(addbtn, 1);
		addbtn.addActionListener(this);
		// Description
		/*
		 * descLabel.setValue("Description"); desc = new Textbox(); desc.setValue("");
		 * desc.setWidth("250px"); row1.appendChild(descLabel.rightAlign());
		 * row1.appendChild(desc);
		 */

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		// desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 7);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		// mainLayout
		// Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel1

	/*
	 * @date 17 June 09
	 */
	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel2() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText("SalesDate");
		priceListLabel.setValue("PriceList");
		activityLabel.setValue("Activity"); // 09 Oct 13
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		// Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		// org
		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 1);
		// wh
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setStyle("width:200px");

		int wareHouseId = 0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() != -1) {
				wareHouseId = wareHouseKeyNamePair[i].getKey();
				ad_warehouse_id = wareHouseId;// 17 June 09
			}
		}
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel.rightAlign(), 1);
		row1.appendCellChild(wareHouseField, 1);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setStyle("width:200px");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			// 22 March 10
			if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
				if (locatorKeyNamePair[i].getKey() != -1) {
					M_Locator_ID = locatorKeyNamePair[i].getKey();
				}
			}
		}
		if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
			locatorField.setSelectedIndex(1);
		}

		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField, 3);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 1);

		// Modified by Shusmita to show all category
		// product category
		Label productCategoryLabel = new Label("ProductCategory:");
		/*
		 * productCategoryField.setRows(1); productCategoryField.setMold("select");
		 * productCategoryField.setName("ProductCategory");
		 * productCategoryField.setStyle("width:250px"); KeyNamePair[]
		 * productCategoryPair = null ; ArrayList<KeyNamePair> list = new
		 * ArrayList<KeyNamePair>(); list.add (new KeyNamePair(-1, "-Select-"));
		 * list.add(new KeyNamePair(1, "All")); KeyNamePair[]
		 * retValue1=getProductCategory(); //list.add(retValue1); KeyNamePair[] retValue
		 * = new KeyNamePair[list.size()]; list.toArray(retValue);
		 * productCategoryPair=retValue;
		 * 
		 * for (int i = 0; i < productCategoryPair.length; i++) {
		 * productCategoryField.appendItem(productCategoryPair[i].getName(),
		 * productCategoryPair[i]); } if(AD_Role_Name.equals("Feed Sales")) {
		 * productCategoryField.setSelectedIndex(2); setold_productCategory_ID(2); }
		 * else { productCategoryField.setSelectedIndex(1);
		 * setold_productCategory_ID(1); } productCategoryField.setEnabled(false);
		 */

		/*
		 * KeyNamePair[] productCategoryKeyNamePair =getProductCategory();
		 * productCategoryField.setRows(1); productCategoryField.setMold("select");
		 * productCategoryField.setName("ProductCategory");
		 * productCategoryField.setStyle("width:250px");
		 * //productCategoryField.appendItem("", 0); KeyNamePair[] productCategoryPair =
		 * null ; ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>(); list.add
		 * (new KeyNamePair(-1, "-Select-")); list.add(new KeyNamePair(1, "All"));
		 * KeyNamePair[] retValue = new KeyNamePair[list.size()];
		 * list.toArray(retValue); productCategoryPair=retValue;
		 * 
		 * for (int j = 0; j < productCategoryPair.length; j++) {
		 * productCategoryField.appendItem(productCategoryPair[j].getName(),
		 * productCategoryPair[j]); }
		 * 
		 * for (int i = 0; i < productCategoryKeyNamePair.length; i++) {
		 * if(productCategoryKeyNamePair[i].getName()=="" && i==0) { continue; }
		 * productCategoryField.appendItem(productCategoryKeyNamePair[i].getName(),
		 * productCategoryKeyNamePair[i]); }
		 * 
		 * row1.appendCellChild(productCategoryLabel.rightAlign(),1);
		 * row1.appendCellChild(productCategoryField,1);
		 * productCategoryField.addActionListener(this);
		 * productCategoryField.addEventListener(Events.ON_SELECT, this);
		 */

		row1.appendCellChild(ProductSearchLabel, 1);
		row1.appendCellChild(ProductSearchField, 3);
		ProductSearchField.setTooltip("Enter Code");
		ProductSearchField.addEventListener(Events.ON_CHANGE, this);

		addbtn.setLabel("ADD");
		row1.appendCellChild(addbtn, 1);
		addbtn.addActionListener(this);
		
		
		//row1.appendCellChild(refProductLabel, 1);
		//row1.appendCellChild(refProductField, 3);
		//refProductField.addEventListener(Events.ON_CHANGE, this);
		/*
		 * KeyNamePair[] refProductKeyNamePair = getRefProduct();
		 * refProductField.setRows(1); refProductField.setMold("select");
		 * refProductField.setStyle("width:200px");
		 * 
		 * for (int i = 0; i < refProductKeyNamePair.length; i++) {
		 * refProductField.appendItem(refProductKeyNamePair[i].getName(),
		 * refProductKeyNamePair[i]); }
		 * refProductField.addEventListener(Events.ON_SELECT, this);
		 */

		//row1.appendCellChild(ProductLabel, 1);
		//row1.appendCellChild(ProductField, 3);

		KeyNamePair[] ProductKeyNamePair = getProduct(Ref_M_Product_ID);
		ProductField.setRows(1);
		ProductField.setMold("select");
		ProductField.setStyle("width:200px");

		for (int i = 0; i < ProductKeyNamePair.length; i++) {
			ProductField.appendItem(ProductKeyNamePair[i].getName(), ProductKeyNamePair[i]);
		}
		ProductField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(bpartnerLabel.rightAlign(), 2);
		row1.appendCellChild(bpartnerSearch.getComponent(), 4);

		row1 = rows.newRow();

		// row1 = rows.newRow();
		// int pricelist_id=0;
		/*
		 * try { pricelist_id=getPriceListID(getOrgID()); } catch (Exception e) {
		 * System.out.println("getPriceListID Exception:"+e.getMessage());
		 * FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
		 * isEntered=false;// 29 July 09 return; }
		 */
		priceListField.removeAllItems();
		KeyNamePair[] priceListKeyNamePair = getPriceLists();
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setStyle("width:200px");

		int priceList_index = 0;
		for (int i = 0; i < priceListKeyNamePair.length; i++) {
			priceListField.appendItem(priceListKeyNamePair[i].getName(), priceListKeyNamePair[i]);
			if (priceListKeyNamePair[i].getKey() != -1) {
				int pricelistid_key = priceListKeyNamePair[i].getKey();
				pricelist_id = pricelistid_key;

				/*
				 * if(pricelistid_key==pricelist_id) { priceList_index=i; }
				 */
			}
		}
		priceListField.addEventListener(Events.ON_SELECT, this);
		if (pricelist_id <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
			isEntered = false;
			return;
		}
		priceListField.setSelectedIndex(1); // added by Shusmita
		priceListField.setEnabled(false);
		row1.appendCellChild(priceListLabel.rightAlign(), 1);
		row1.appendCellChild(priceListField, 1);

		// 09 Oct 13
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("Activity");
		activityField.setStyle("width:200px");

		for (int i = 0; i < activityKeyNamePair.length; i++) {
			activityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
		}

		row1.appendCellChild(activityLabel.rightAlign(), 1);
		row1.appendCellChild(activityField, 1);
		activityField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(ProductSearchLabel, 1);
		row1.appendCellChild(ProductSearchField, 3);
		ProductSearchField.setTooltip("Enter Code");
		ProductSearchField.addEventListener(Events.ON_CHANGE, this);

		addbtn.setLabel("ADD");
		row1.appendCellChild(addbtn, 1);
		addbtn.addActionListener(this);

		// Description
		/*
		 * descLabel.setValue("Description"); desc = new Textbox(); desc.setValue("");
		 * desc.setWidth("250px"); row1.appendChild(descLabel.rightAlign());
		 * row1.appendChild(desc);
		 */

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		// desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 7);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel2

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE  AD_Org_ID=" + orgId
				+ " ORDER BY Value";// 17 June 09
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE  M_Warehouse_ID=" + wareHouseId
				+ " AND IsActive = 'Y' " // Added by Shohorab on 28Oct2013
				+ " And isintransit = 'N' " + " ORDER BY Value"; // 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getProductCategory
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getProductCategory() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT M_Product_Category_ID,Name  FROM  M_Product_Category  " + "WHERE  AD_Client_ID="
				+ AD_Client_ID + " AND IsActive = 'Y'" + " ORDER BY Name";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Product_Category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getActivity
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT C_Activity_ID,Value  FROM  C_Activity  " + "WHERE isActive='Y' AND  AD_Client_ID="
				+ AD_Client_ID + " ORDER BY Value"; // 09 Oct 13 by shusmita

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Activity", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * added by shusmita Get Array of getPriceLists
	 * 
	 * @return priceList
	 */
	private KeyNamePair[] getPriceLists() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, ""));
		int priceListID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "";
		try {
			sql = "" + " select " + " M_PriceList_ID,name" + " from " + " M_PriceList   " + " WHERE " + " AD_Client_ID="
					+ AD_Client_ID +
					// " AND Name like 'KaziFarmsGroupSales'" +
					" AND (Name like 'Feed Sales Price List%' or lower(name) like 'fertilizer%'"
					+ " or lower(name) like 'fish hatchlings%'  )" 
					+ " and isactive ='Y' " + " order by Name" + "";
//			System.out.println("sql"+sql);
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --pricelist id,name
				list.add(pp);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		return retValue;
	} // getPriceLists

	// added by shusmita
	private int getPriceList() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int priceListID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "";
		try {
			sql = "" + " select " + " M_PriceList_ID" + " from " + " M_PriceList   " + " WHERE " + " AD_Client_ID="
					+ AD_Client_ID + " AND Name like 'KaziFarmsGroupSales'" + " order by Name" + "";
//			System.out.println("sql"+sql);
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				priceListID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return priceListID;
	} // getPriceList

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators1(String qryExtn) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE " + qryExtn + " AND IsActive = 'Y'" // Added
																														// by
																														// Shohorab
																														// on
																														// 28Oct2013
				+ " ORDER BY Value"; // 17 June 09
		;
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		log.config(": " + m_product);
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_SalesQtyList.clear();
		m_SalesPriceList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.appendChild(statusBar);
		form.setBorder("normal");

		Caption title = new Caption("Products In Location");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0) {
				addProductLines(m_product, m_qty);
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	public void addProductLines(MProduct product, BigDecimal qty) {

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
		m_deleteList.clear();

		/*
		 * if(productCategory_ID > 1) {
		 * productList=getProductListWithAttribute(AD_Org_ID,M_Locator_ID,
		 * productCategory_ID); } else if(productCategory_ID == 1) {
		 * productList=getProductListForAllCategory(AD_Org_ID,M_Locator_ID); }
		 */

		// if(productList !=null && productList.size()>0)
		// {
		productColRow = productRows.newRow();

		Label t = new Label("select");
		productColRow.appendCellChild(t, 1);

		t = new Label("Product");
		productColRow.appendCellChild(t, 1);
		t = new Label("AvailableQty");
		productColRow.appendCellChild(t, 1);
		t = new Label("SalesQty");
		productColRow.appendCellChild(t, 1);
		t = new Label("SalesPrice (Per Unit)");
		productColRow.appendCellChild(t, 1);

		t = new Label("Delete");
		productColRow.appendCellChild(t, 1);

		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:180px; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);
//			BigDecimal total_AvlQty=Env.ZERO;
		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			addProductLine(productLine, i);
//				//11 Oct 09
//				 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
//				 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
//				 if(m_AvlQty.signum()>-1)
//				 {	 
//					 total_AvlQty=total_AvlQty.add(m_AvlQty);
//				 }
		}
//			if(productCategory_ID==1)
//			{	
//				summaryRow =summaryRows.newRow();
//				Label a=new Label("GrandTotal:"+total_AvlQty);
//				a.setStyle("color:green;font-size:10pt");
//				summaryRow.appendChild(a);
//				if(summaryMap !=null && summaryMap.size()>0)
//				{	
//					summaryRow=summaryRows.newRow();
//					t=new Label("Total");
//					t.setStyle("font-weight:bold");
//					summaryRow.appendChild(t);
//					
//					Set entries = summaryMap.entrySet();
//				    Iterator it = entries.iterator();
//				    while (it.hasNext()) 
//				    {
//				      Map.Entry entry = (Map.Entry) it.next();
//				      Vector v1=new Vector();
//				      v1=(Vector)entry.getValue();
//				      String prodVal=(String)v1.get(0);
//				      BigDecimal qty1=(BigDecimal)v1.get(1);
//				      summaryRow=summaryRows.newRow();
//				      t=new Label(prodVal+"="+qty1+"");
//				      t.setStyle("color:blue;font-size:8pt");
//				      summaryRow.appendChild(t);
//				    }
//				}
//				productListPanel.appendChild(summaryLayout);
//			}
		log.fine("#" + productList.size());
		// }
	} // addBOMLines

	public ArrayList getProductListWithAttribute(int AD_Org_ID, int M_Locator_ID, int productCategory_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT  " + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
		// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// - s.qtyreserved end,0)) AS avlQty , "+ //4
				" sum(coalesce(s.qtyonhand,0)) AS avlQty , " + // 4 01 Dec 13
				" sum (s.qtyonhand) as qtyReseved " + // 5
				" FROM M_StorageOnhand s   " + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) " + // AND
																												// pc.m_product_category_parent_id
																												// in
																												// (1000058,1000059))
																												// "+
																												// //Bird,Egg
				" WHERE " + "  s.M_Locator_ID = " + M_Locator_ID + " AND  s.AD_Client_ID =" + AD_Client_ID
				+ " AND  s.AD_Org_ID    = " + AD_Org_ID + " AND  pc.m_product_category_id    = " + productCategory_ID
				+ " AND  p.M_Attributeset_id is null " + // ======= Added by Shusmita on 2015-03-09 to filter non
															// attribute product
				" group by s.M_Product_ID " +
				// " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else
				// s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0 " +
				" having sum (s.qtyonhand) <> 0 " + // 01 dec 13
				" order by max (p.Value)" + "");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ===========line2[available qty]
				line.add("0"); // ===========line3[reserved qty]
				data.add(line);
				count++;
				if (count == 200)
					break;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;
	}

	public ArrayList getProductListForAllCategory(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT  " + " s.M_Product_ID,max(p.Value),max(p.Name),"
				+ " sum(coalesce(s.qtyonhand,0)) AS avlQty , " + " sum (s.qtyonhand) as qtyReseved "
				+ " FROM M_StorageOnhand s   " + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) "
				+ " WHERE  " + " s.M_Locator_ID = " + M_Locator_ID + " AND  s.AD_Client_ID =" + AD_Client_ID
				+ " AND  s.AD_Org_ID    = " + AD_Org_ID + " AND  p.M_Attributeset_id is null " + // ======= Added by
																									// Shusmita on
																									// 2015-03-09 to
																									// filter non
																									// attribute product
				" group by s.M_Product_ID " + " having sum (s.qtyonhand) <> 0 " + " order by max (p.Value)" + "");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ===========line2[available qty]
				line.add("0"); // ===========line3[reserved qty]
				data.add(line);
				count++;
				if (count == 200)
					break;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;
	}

	/*
	 * 11 Nov 09
	 */
	public ArrayList getProductListWithOutAttribute(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT  " + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
		// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// - s.qtyreserved end,0)) AS avlQty , "+ //4
				" sum(coalesce(s.qtyonhand,0)) AS avlQty , " + // 4 01 Dec 13
				" sum (s.qtyonhand) as qtyReseved " + // 5
				" FROM M_StorageOnhand s   " + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) "
				+ // Feed
				" WHERE   " + " s.M_Locator_ID = " + M_Locator_ID + " AND  s.AD_Client_ID =" + AD_Client_ID
				+ " AND  s.AD_Org_ID    = " + AD_Org_ID + " AND  p.isBom='Y'  " + " group by s.M_Product_ID " +
				// " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else
				// s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0 " +
				" having sum (s.qtyonhand) <> 0 " + // 01 Dec 13
				" order by max (p.Value)" + "");

		// System.out.println("getProductListWithOutAttribute
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ===========line2[available qty]
				line.add("0"); // ===========line3[reserved qty]
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// }
		// }
		// System.out.println("data::"+data);
		return data;
	}

	/**
	 * Add ProductLine to form. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine, int i) {
		int productId = 0;
		String availableQty = "";
		String reservedQty = "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();
		MProduct product = new MProduct(Env.getCtx(), productId, null);
		availableQty = (String) productLine.get(2);
		reservedQty = (String) productLine.get(3);

		if (product == null)
			return;
		addDisplay(product, availableQty, reservedQty, i);
	} // addProductLine

	/**
	 * Add Line to Display
	 * 
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */
	Timestamp Dateordered = null;

	private void addDisplay(MProduct product, String availableQty, String reservedQty, int i) {
		productRow = productRows.newRow();
		/*
		 * if(i%2 == 0) productRow.setStyle("background-color:#FFE4E1"); else
		 * productRow.setStyle("background-color:#FFEFD5");
		 */
		// select
		boolean selected = true;
		// String title = "";
		Checkbox cb = new Checkbox();
		// cb.setSelected(false);
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getName();
		m_productList.add(new Integer(M_Product_ID));

		// add product Name
		String pname = product.getValue() + "-" + productName;
		Label label = new Label(pname);
		// Label label = new Label(product.getValue());
		label.setTooltiptext(productName);
		productRow.appendCellChild(label, 1);
		// add avl Qty
		Label labelAvailableQty = new Label(availableQty);
		labelAvailableQty.setTooltiptext("ReservedQty:  " + reservedQty); // 11 May 10
		productRow.appendCellChild(labelAvailableQty, 1);
		m_AvlQtyList.add(availableQty);

		// added by shusmita
		// WNumberEditor salesQty = new WNumberEditor(); //added by shusmita
		// salesQty.setValue("0");
		// salesQty.setWidth("70px");
		// salesQty.setEnabled(selected);
		Textbox salesQty = new Textbox();
		salesQty.setValue("0");
		salesQty.setWidth("70px");
		salesQty.setEnabled(true);
		productRow.appendCellChild(salesQty, 1); // 02 Dec 13
		m_SalesQtyList.add(salesQty);

		WNumberEditor salesPrice = new WNumberEditor();
		salesPrice.setValue("0");
		salesPrice.setReadWrite(false); // 02 Dec 13
		/*
		 * Textbox salesPrice = new Textbox(); salesPrice.setValue("0");
		 * salesPrice.setWidth("70px"); salesPrice.setEnabled(selected);
		 * productRow.appendChild(salesPrice);
		 */
		productRow.appendCellChild(salesPrice.getComponent(), 1);
		m_SalesPriceList.add(salesPrice);

		Dateordered = (Timestamp) dateField.getValue();
		BigDecimal price = getProductPrice(pricelist_id, M_Product_ID, m_C_BPartner_ID, Env.ZERO, Dateordered); // 21
																												// March
																												// 10

		// getProductPrice(M_Product_ID,AD_Org_ID);
		salesPrice.setValue(price);
		salesPrice.setReadWrite(false);

		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
		m_deleteList.add(db);
		productRow.appendCellChild(db, 1);

		// ============= End by Shusmita

		//// shusmita
		/*
		 * BigDecimal a=new BigDecimal(availableQty); if(a.signum()!=1) {
		 * cb.setEnabled(false); salesQty.setEnabled(false);
		 * //salesQty.setReadWrite(false); salesPrice.setReadWrite(false); } else { //12
		 * Oct 09 Vector v=new Vector(); BigDecimal sumQty=Env.ZERO; BigDecimal qty2=new
		 * BigDecimal(availableQty); if(summaryMap.containsKey(""+M_Product_ID)) {
		 * v=(Vector)summaryMap.get(""+M_Product_ID); BigDecimal qty1=Env.ZERO;
		 * qty1=(BigDecimal)v.get(1); sumQty=qty1.add(qty2); v.set(1,sumQty); } else {
		 * sumQty=qty2; v.add(0, product.getValue()); v.add(1,sumQty);
		 * summaryMap.put(""+M_Product_ID, v); } }
		 */
	} // addDisplay

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		Object orgFieldValue = orgField.getValue();
		if (orgFieldValue != null) {
			AD_Org_ID = Integer.valueOf(orgFieldValue + "").intValue();
			setOrgID(AD_Org_ID);
		}

		ListItem listitemProductCategory = productCategoryField.getSelectedItem();
		Object productCategoryFieldvalue = null;
		KeyNamePair productCategoryFieldKeyNamePair = null;
		if (listitemProductCategory != null) {
			productCategoryFieldKeyNamePair = (KeyNamePair) listitemProductCategory.getValue();
			productCategoryFieldvalue = productCategoryFieldKeyNamePair.getKey();
			productCategory_ID = Integer.valueOf(productCategoryFieldvalue + "").intValue();
			old_productCategory_ID = getold_productCategory_ID();
			// 21 March 10
			// if the category changed
			if (old_productCategory_ID != productCategory_ID) {
				locatorField.clearSelection();
				clearSelection();
				M_Locator_ID = 0;
			}
			setold_productCategory_ID(productCategory_ID);
		}

		// Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group
			if (source instanceof Radio) {
				// find Button Group
				Iterator it = m_buttonGroups.values().iterator();

				while (it.hasNext()) {
					Radiogroup group = (Radiogroup) it.next();
					Enumeration en = (Enumeration) group.getChildren();

					while (en.hasMoreElements()) {
						// We found the group
						if (source == en.nextElement()) {
							Enumeration info = (Enumeration) group.getChildren();

							while (info.hasMoreElements()) {
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}

			//////////////////////////////// my enable okk
			enableOK();

		} // JCheckBox or JRadioButton
		else if (source == priceListField) {
			pricelist_id = 0;

			ListItem listitemLocator = priceListField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				pricelist_id = Integer.valueOf(locatorFieldvalue + "").intValue();

			}

			updatepricefield();

		} else if (source == ProductSearchField) {
			ext_M_Product_ID = 0;

			String pval = "" + ProductSearchField.getValue();
			ext_M_Product_ID = getProduct(pval);

			if (ext_M_Product_ID <= 0) {
				ProductSearchField.setValue("");
				FDialog.error(m_WindowNo, form, "Error", "Enter Correct Product Code");
				return;
			}

		} else if (source == refProductField) {

			/*
			 * Ref_M_Product_ID=0; ListItem listitemLocator =
			 * refProductField.getSelectedItem(); Object locatorFieldvalue =null;
			 * KeyNamePair locatorFieldKeyNamePair = null; if (listitemLocator != null) {
			 * locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
			 * locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			 * Ref_M_Product_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
			 * 
			 * } KeyNamePair[] ProductKeyNamePair = getProduct(Ref_M_Product_ID);
			 * ProductField.removeAllItems(); for (int i = 0; i < ProductKeyNamePair.length;
			 * i++) { ProductField.appendItem(ProductKeyNamePair[i].getName(),
			 * ProductKeyNamePair[i]); }
			 */
			String pcode = refProductField.getValue();
			KeyNamePair[] ProductKeyNamePair = getProductByCode(pcode);
			ProductField.removeAllItems();
			for (int i = 0; i < ProductKeyNamePair.length; i++) {
				ProductField.appendItem(ProductKeyNamePair[i].getName(), ProductKeyNamePair[i]);
			}
		} else if (source == ProductField) {
			M_Product_ID = 0;
			ListItem listitemLocator = ProductField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Product_ID = Integer.valueOf(locatorFieldvalue + "").intValue();

			}
		} 
		else if(source ==shipperField) {
			M_Shipper_ID = 0;
			ListItem listitemLocator = shipperField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Shipper_ID = Integer.valueOf(locatorFieldvalue + "").intValue();

			}
		}
		
		else if (source == addbtn) {
			if (M_Locator_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Select Loactor");
				return;
			}
			if (M_Product_ID <= 0) {

				if (ext_M_Product_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Select Product");
					return;
				}
			}

			if (M_Product_ID > 0) {

				if (m_productList.contains(M_Product_ID)) {
					M_Product_ID = 0;
					ProductField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Product already exist");
					return;
				}

				getProductListWithAttributebyProduct(AD_Org_ID, M_Locator_ID, M_Product_ID);

			} else if (ext_M_Product_ID > 0) {
				if (m_productList.contains(ext_M_Product_ID)) {
					ext_M_Product_ID = 0;
					ProductSearchField.setValue("");
					FDialog.error(m_WindowNo, form, "Error", "Product already exist");
					return;
				}

				getProductListWithAttributebyProduct(AD_Org_ID, M_Locator_ID, ext_M_Product_ID);
			}

			if (productList.size() > m_selectionList.size() && m_selectionList.size() > 0) {
				createMainPanel1();
				enableOK();
			} else {
				createMainPanel();
				enableOK();
			}

			M_Product_ID = 0;
			ProductField.setValue(null);
			ext_M_Product_ID = 0;
			ProductSearchField.setValue("");
		}

		else if (source == locatorField) {
			dispose(); // 23 Mar 10
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
				createMainPanel();
				enableOK();
			}
		}

		// 09 Oct 13 by shusmita
		else if (source == activityField) {
			ListItem listitemactivity = activityField.getSelectedItem();
			Object activityFieldvalue = null;
			KeyNamePair activityFieldKeyNamePair = null;
			if (listitemactivity != null) {
				activityFieldKeyNamePair = (KeyNamePair) listitemactivity.getValue();
				activityFieldvalue = activityFieldKeyNamePair.getKey();
				C_Activity_ID = Integer.valueOf(activityFieldvalue + "").intValue();
				// System.out.println("Activity ID : "+C_Activity_ID);
			}
			if(C_Activity_ID > 0) {
				MActivity activity = new MActivity(Env.getCtx(), C_Activity_ID, null);
				if(activity.getName().toLowerCase().contains("fertilizer")) {
					priceListField.setSelectedIndex(2);
					pricelist_id = 0;

					ListItem listitemLocator = priceListField.getSelectedItem();
					Object locatorFieldvalue = null;
					KeyNamePair locatorFieldKeyNamePair = null;
					if (listitemLocator != null) {
						locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
						locatorFieldvalue = locatorFieldKeyNamePair.getKey();
						pricelist_id = Integer.valueOf(locatorFieldvalue + "").intValue();

					}
					updatepricefield();
				}
				else if(activity.getName().toLowerCase().contains("fish hatchlings")) {
					priceListField.setSelectedIndex(3);
					pricelist_id = 0;

					ListItem listitemLocator = priceListField.getSelectedItem();
					Object locatorFieldvalue = null;
					KeyNamePair locatorFieldKeyNamePair = null;
					if (listitemLocator != null) {
						locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
						locatorFieldvalue = locatorFieldKeyNamePair.getKey();
						pricelist_id = Integer.valueOf(locatorFieldvalue + "").intValue();

					}
					updatepricefield();
				}
				else {
					priceListField.setSelectedIndex(1);
					pricelist_id = 0;

					ListItem listitemLocator = priceListField.getSelectedItem();
					Object locatorFieldvalue = null;
					KeyNamePair locatorFieldKeyNamePair = null;
					if (listitemLocator != null) {
						locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
						locatorFieldvalue = locatorFieldKeyNamePair.getKey();
						pricelist_id = Integer.valueOf(locatorFieldvalue + "").intValue();

					}
					updatepricefield();
				}
			}
		}

		else if (source == wareHouseField) {
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			locatorField.removeAllItems();
			dispose();
			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();

				if (ad_warehouse_id > 0) {
					KeyNamePair[] keyNamePair = getLocators("" + ad_warehouse_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
		} else if (source == orgField) {
		}
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (isEntered) {
				return;
			} else {
				isEntered = true;
			}
			try {
				String isPeriodOpen = isPeriodOpen();
				if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
					isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
					isEntered = false;// 29 July 09
					return;
				}

				int M_LocatorTo_ID = 0;
				M_LocatorTo_ID = M_Locator_ID;
				if (M_LocatorTo_ID <= 0)// less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select locator");
					isEntered = false;// 29 July 09
					return;
				}
				MBPartner mBPartner = null;
				if (m_C_BPartner_ID != 0) {
					mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
				}
				if (mBPartner == null) {
					FDialog.error(m_WindowNo, form, "FillMandatory",
							"select Bussness Parner to whom you want to sell.");
					isEntered = false;// 29 July 09
					return;
				}

				if (C_Activity_ID <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Activity  with which you want to sell.");
					isEntered = false;// 09 Oct 13 by shusmita
					return;
				}

				// PriceList
				Object priceListFieldvalue = null;
				ListItem priceListFieldlistitem = priceListField.getSelectedItem();
				KeyNamePair priceListFieldKeyNamePair = null;
				int priceList_ID = 0;
				String priceListFieldName = "";
				if (priceListFieldlistitem != null) {
					priceListFieldKeyNamePair = (KeyNamePair) priceListFieldlistitem.getValue();
					priceListFieldvalue = priceListFieldKeyNamePair.getKey();
					priceListFieldName = priceListFieldKeyNamePair.getName();
				}
				if (priceListFieldvalue != null) {
					priceList_ID = Integer.valueOf(priceListFieldvalue + "").intValue();
					if (priceList_ID <= 0)// less than or equal
					{
						// FDialog.error(m_WindowNo, form, "FillMandatory", "select correct pricelist
						// with which you want to sell.");
						FDialog.error(m_WindowNo, form, "FillMandatory", "Pricelist not found.");
						isEntered = false;// 29 July 09
						return;
					}
				}

				// 04 June 09
				String givenMovementList_msg = "<b><font size=1>Confirm Sales Qty.</font></b>";
				givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
						+ "<td><font size=1>Product</font></td>";
				if (productCategory_ID > 1) {
					// givenMovementList_msg=givenMovementList_msg+"<td><font
					// size=1>AttributeSetInstance</font></td>";
				}
				givenMovementList_msg = givenMovementList_msg + "<td><font size=1>AvailableQty</font></td>"
						+ "<td><font size=1>SalesQty</font></td>" + "<td><font size=1>Price</font></td>"
						+ "<td><font size=1>TotalPrice</font></td>" + "</tr>";

				BigDecimal TotalQty = Env.ZERO;
				BigDecimal gradTotalPrice = Env.ZERO;
				String productName = "";
				MProduct product1 = null;
				Timestamp dateOrdered = (Timestamp) dateField.getValue();

				HashMap hm = new HashMap();
				HashMap salesMap = new HashMap(); // 12 Oct 09
				// validations
				boolean isAtLeastOneSelected = false;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						TotalQty = Env.ZERO;
						isAtLeastOneSelected = true;
						int M_Product_ID = ((Integer) m_productList.get(i)).intValue();
						product1 = new MProduct(Env.getCtx(), M_Product_ID, null);
						productName = product1.getName();

						String m_AvlQty_str = (String) m_AvlQtyList.get(i);
						BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);
						String mAttributeSetInstanceFromDesc = "";
						BigDecimal salesQty = Env.ZERO;

						try {
							salesQty = new BigDecimal(((Textbox) m_SalesQtyList.get(i)).getValue());

						} catch (Exception e111) {
							// NumberFormatException
							System.out.println("Exception:" + e111.getMessage());
							String msg = "Give correct Entry for " + product1.getValue();
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered = false;// 29 July 09
							return;
						}

						if (productCategory_ID > 0) {
							try {
								// int im_qty
								// =Integer.valueOf(((Textbox)m_SalesQtyList.get(i)).getValue()).intValue();
								int pcID = product1.getM_Product_Category_ID();
								MProductCategory pc = new MProductCategory(Env.getCtx(), pcID, null);
								// MProductCategory pc=new
								// MProductCategory(Env.getCtx(),productCategory_ID,null);
								MUOM uom = new MUOM(Env.getCtx(), product1.getC_UOM_ID(), null);
								if (uom.getStdPrecision() == 0) { // =====Added by Shusmita on 10-02-2015 to allow
																	// fraction qty for those prod which standard
																	// precision is greater than zero
									if (!(pc.getName()).contains("Meat")) { // changed on 09-03-14 by Shusmita to allow
																			// fraction qty during Meat sales
										int im_qty = Integer.valueOf(((Textbox) m_SalesQtyList.get(i)).getValue())
												.intValue();
									}
								}
							} catch (Exception e1) {
								System.out.println("Exception:" + e1.getMessage());
								FDialog.error(m_WindowNo, form, "Error", "Fraction Sales Quantity not Allow For "
										+ product1.getValue() + "-" + product1.getName());
								isEntered = false;
								return;
							}
						}
						TotalQty = TotalQty.add(salesQty);
						// if (sales qty) > avlQty
						if (salesQty.compareTo(m_AvlQty) == 1) {
							/*
							 * String
							 * msg="<font size=-2>Sales Qty  must be less than or equal to avlQty for "
							 * +product1.getValue()+"-"+product1.getName()+"</font>";
							 * if(!mAttributeSetInstanceFromDesc.equals(""))
							 * msg="<font size=-2>Sales Qty  must be less than or equal to avlQty for "
							 * +product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]</font>";
							 * FDialog.error(m_WindowNo, form, "Error", msg); isEntered=false;// 29 July 09
							 * return;
							 */
						}
						if (salesQty.compareTo(Env.ZERO) <= 0) {
							String msg = "<font size=-2>Sales Qty can not be less than/equal Zero for "
									+ product1.getValue() + "-" + product1.getName() + "</font>";
							if (!mAttributeSetInstanceFromDesc.equals(""))
								msg = "<font size=-2>Sales Qty can not be less than/equal Zero for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]</font>";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered = false;// 29 July 09
							return;
						}
						// 02 Dec 09
						BigDecimal Qty = Env.ZERO;
						if (hm.containsKey("" + M_Product_ID)) {
							String qty_str = (String) hm.get("" + M_Product_ID);
							Qty = new BigDecimal(qty_str);
							Qty = Qty.add(salesQty);
						} else {
							Qty = salesQty;
						}
						hm.put("" + M_Product_ID, "" + Qty);
						// BigDecimal
						// price=getProductPrice(priceList_ID,M_Product_ID,m_C_BPartner_ID,salesQty,dateOrdered);
						// // 21 March 10
						Boolean isExist = getProductInPricelist(priceList_ID, M_Product_ID);
						if (isExist == false) {
							FDialog.error(m_WindowNo, form, "Error",
									"Product " + product1.getValue() + " is not in Pricelist");
							isEntered = false;// 29 July 09
							return;
						}

						WNumberEditor sPrice = (WNumberEditor) m_SalesPriceList.get(i);
						BigDecimal salesPrice = (BigDecimal) sPrice.getValue();
						// BigDecimal salesPrice=new
						// BigDecimal(((Textbox)m_SalesPriceList.get(i)).getValue());

						// BigDecimal price=salesQty.multiply(salesPrice);

						if (salesPrice.compareTo(Env.ZERO) <= 0) {
							String msg = "<font size=-2>Sales Price can not be less than/equal Zero for "
									+ product1.getValue() + "-" + product1.getName() + "</font>";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered = false;// 29 July 09
							return;
						}
						BigDecimal totalPrice = Env.ZERO;
						totalPrice = salesQty.multiply(salesPrice);
						totalPrice = salesQty.multiply(salesPrice);
						gradTotalPrice = gradTotalPrice.add(totalPrice);
						givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
								+ "<td BGCOLOR='#87AFC7'><font size=-2>" + product1.getValue() + "-" + productName
								+ "</font></td>";
						if (productCategory_ID > 0) {
							// givenMovementList_msg=givenMovementList_msg+"" +"<td BGCOLOR='#FFFF00'><font
							// size=-2>"+mAttributeSetInstanceFromDesc+"</font></td>";
						}
						givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#4E9258'><font size=-2>"
								+ m_AvlQty + "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-2>" + salesQty
								+ "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-2>" + salesPrice + "</font></td>"
								+ "<td BGCOLOR='#66FFCC'><font size=-2>" + totalPrice + "</font></td>" + "</tr>";

						// 12 Oct 09
						Vector v = new Vector();
						BigDecimal sumQty = Env.ZERO;
						BigDecimal qty2 = salesQty;
						if (salesMap.containsKey("" + M_Product_ID)) {
							v = (Vector) salesMap.get("" + M_Product_ID);
							BigDecimal qty1 = Env.ZERO;
							qty1 = (BigDecimal) v.get(1);
							sumQty = qty1.add(qty2);
							v.set(1, sumQty);
						} else {
							sumQty = qty2;
							v.add(0, product1.getValue());
							v.add(1, sumQty);
							salesMap.put("" + M_Product_ID, v);
						}
					}
				}

				// System.out.println("hm::"+hm);
				HashMap hm1 = null;
				String NotAvlQtyWithDiscountQty_msg = "";
				String discount_msg = "";
				boolean isPrinted_discount_msg = false;
				if (hm != null && hm.size() > 0) {
					hm1 = new HashMap();
					Vector v1 = null;
					Iterator iterator = hm.keySet().iterator();
					while (iterator.hasNext()) {
						String prdctid_str = (String) iterator.next();
						String qty_str = (String) hm.get(prdctid_str);
						int prdctid = Integer.parseInt(prdctid_str);
						BigDecimal qtySum = new BigDecimal(qty_str);
						// System.out.println("prdctid:::"+prdctid+"m_C_BPartner_ID::"+m_C_BPartner_ID+"priceList_ID::"+priceList_ID+"ad_warehouse_id::"+ad_warehouse_id);
						KfgDiscountCalc kfgDiscountCalc = new KfgDiscountCalc(prdctid, m_C_BPartner_ID, qtySum, true,
								priceList_ID, dateOrdered, ad_warehouse_id);

						v1 = kfgDiscountCalc.computeDiscount();
						// System.out.println("v1:::"+v1);
						int charge_id = 0;
						String prdNam = "";
						if (v1 != null) {
							v1.add(8, "" + M_Locator_ID);
							v1.add(9, "" + charge_id);
							// Chk for totalAvl Qty with Discount //03 Dec 09
							BigDecimal discountQty = new BigDecimal((String) v1.get(3)); // 3 = discountQty
							BigDecimal discountedPrice = new BigDecimal((String) v1.get(0)); // 3 = discountQty
							BigDecimal totalQty = qtySum.add(discountQty);
							if (summaryMap.containsKey(prdctid_str)) {
								Vector v = (Vector) summaryMap.get(prdctid_str);

								BigDecimal qty1 = Env.ZERO;
								prdNam = (String) v.get(0);
								qty1 = (BigDecimal) v.get(1);
								// System.out.println("qty1:"+qty1+"totalQty::"+totalQty+"qty1.compareTo(totalQty)::"+qty1.compareTo(totalQty)+"discountedPrice::"+discountedPrice);
								if (qty1.compareTo(totalQty) < 0) {
									NotAvlQtyWithDiscountQty_msg = NotAvlQtyWithDiscountQty_msg + "Product:" + prdNam
											+ "AvlQty:" + qty1 + "QtyWithDiscount:" + totalQty + "\n";
								}
							}
							if (!isPrinted_discount_msg) {
								discount_msg = "" + "<tr>"
										+ "<td><font size=-2>Product</font></td><td><font size=-2>DiscountQty</font></td><td><font size=-2>DiscountPrice</font></td>"
										+ "</tr>";
								isPrinted_discount_msg = true;
							}

							if (!discount_msg.equals("")) {
								discount_msg = discount_msg + "<tr>" + "<td><font size=-2>" + prdNam
										+ "</font></td><td><font size=-2>" + discountQty
										+ "</font></td><td><font size=-2>" + discountedPrice + "</font></td>" + "</tr>";
							}
						}
						// System.out.println("WSundrySales.java ===v1==="+v1);
						if (v1 != null) {
							hm1.put(prdctid_str, v1);
						}
					}
				}
				// System.out.println("WSundrySales.java ===hm1==="+hm1);
				// if no row selected
				if (!isAtLeastOneSelected) {
					FDialog.error(m_WindowNo, form, "Error",
							"No record has been selected.Please click on Cancel to exit.");
					isEntered = false;// 29 July 09
					return;
				}
				// 03 Dec 09
				if (!NotAvlQtyWithDiscountQty_msg.equals("")) {
					NotAvlQtyWithDiscountQty_msg = "QtyInsufficient for Giving SalesQty With DiscountQty. \n"
							+ NotAvlQtyWithDiscountQty_msg;
					FDialog.error(m_WindowNo, form, "Error", NotAvlQtyWithDiscountQty_msg);
					isEntered = false;
					return;
				}

				setDiscountMap(hm1);

				MPriceList mPriceList = null;
				MPriceListVersion mPriceListVersion = null;
				if (priceList_ID > 0) {
					mPriceList = new MPriceList(ctx, priceList_ID, null);
					mPriceListVersion = mPriceList.getPriceListVersion(dateOrdered);
				}

				if (mPriceListVersion == null) {
					FDialog.error(m_WindowNo, form, "Error",
							"No PriceListVersion for the product Found On the Sales Date.Plz select correct Sales Date.");
					isEntered = false;// 29 July 09
					return;
				}

				givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
						+ "<td BGCOLOR='#339999' colspan=3><font size=-2>PriceList Name :" + mPriceList.getName()
						+ "</font></td>" + "<td BGCOLOR='#00CC99'><font size=-2>GrandTotal:</font></td>"
						+ "<td BGCOLOR='#33FF00'colspan=2><font size=-2>" + gradTotalPrice + "</font></td>" + "</tr>";

				// 12 Oct 09
				BigDecimal qty3 = Env.ZERO;
				Set entries = salesMap.entrySet();
				Iterator it = entries.iterator();
				while (it.hasNext()) {
					Map.Entry entry = (Map.Entry) it.next();
					Vector v1 = new Vector();
					v1 = (Vector) entry.getValue();
					String prodVal = (String) v1.get(0);
					BigDecimal qty1 = (BigDecimal) v1.get(1);
					String str = prodVal + ":" + qty1;
					/*
					 * givenMovementList_msg=givenMovementList_msg+"" + "<tr>" +
					 * "<td BGCOLOR='#87AFC7'><font size=-2>"+prodVal+"</font></td>" +
					 * "<td BGCOLOR='#FFFF00'><font size=-2>"+qty1+"</font></td>" + "</tr>"
					 */
					;
					qty3 = qty3.add(qty1);
				}
				String bpName = mBPartner.getName();
				givenMovementList_msg = givenMovementList_msg + "</td></tr>";
				givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
						+ "<td BGCOLOR='#339999' colspan=3><font size=-2>Business Partner:.:" + bpName + "</font></td>"
						+ "<td BGCOLOR='#00CC99'><font size=-2>Total Product:</font></td>"
						+ "<td BGCOLOR='#33FF00'colspan=2><font size=-2>" + qty3 + "</font></td>" + "</tr>" + "";
				givenMovementList_msg = givenMovementList_msg + discount_msg;
				givenMovementList_msg = givenMovementList_msg + "</table>";
				givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09

				try {
					FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {

								// 12 July 09
								if (!isSave) {
									// 22 Aug 09
									String shortage_msg1 = "";
									boolean isInsufficient = false;
									// checking for shortage of current product
									// if(productCategory_ID==1)
									// {
									try {
										shortage_msg1 = isAvailableCurrentProducts();
									} catch (Exception e1) {
										// TODO Auto-generated catch block
										e1.printStackTrace();
									} // 11 Nov 09
									// }
									// else if(productCategory_ID==2)
									// {
									// shortage_msg1=isAvailableCurrentProducts1(); // 15 Nov 09
									// }

									if (shortage_msg1 != null && !shortage_msg1.equals("")) {
										isInsufficient = true;
									}
									if (isInsufficient) {
										try {
											SessionManager.getAppDesktop().closeActiveWindow();
										} catch (Exception e3) {
											System.out.println(
													"Active Desktop closing exception e3:::" + e3.getMessage());
										}
										isEntered = false;// 29 July 09
										isSave = false;
										info = shortage_msg1;
										FDialog.info(m_WindowNo, form, info);
									} else {
										try {
											cmd_save();
										} catch (Exception e) {
											// TODO Auto-generated catch block
											e.printStackTrace();
										}
									} // if(isInsufficient) else end
								} else {
									System.out.println("Record Already Saved. isEntered::" + isEntered);
									info = "Record Already Saved.";
									FDialog.info(m_WindowNo, form, info);
								} // if(!isSave) else end
								isEntered = false;// 29 July 09

							} else {

								isEntered = false;// 29 July 09
								return;

							}

							if (isSave) {
								if (info != null && !info.equals("")) {
									try {
										SessionManager.getAppDesktop().closeActiveWindow();
									} catch (Exception e3) {
										System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
									}
									if (info.contains("Error")) {
										FDialog.error(m_WindowNo, form, "Error", info);
									} else {
										info = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
												+ info + "</n>";

										try {
											FDialog.ask(m_WindowNo, form, info, new Callback<Boolean>() {

												@Override
												public void onCallback(Boolean result) {
													if (result) {

														//printShipment();
														printSO(m_c_order_ID);

													} else {

													}
												}
											});
										} catch (Exception e2) {
											// TODO: handle exception
										}

									}
								}
							}
						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
				}

			} catch (Exception e1) {
				e1.printStackTrace();
				FDialog.error(m_WindowNo, form, "Error",e1.getMessage());
				isEntered = false;// 29 July 09
				return;
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed

	private void updatepricefield() {

		for (int i = 0; i < productList.size(); i++) {
			BigDecimal price = Env.ZERO;
			Vector productLine = (Vector) productList.get(i);
			KeyNamePair pp = (KeyNamePair) productLine.get(1);
			int productId = pp.getKey();

			WNumberEditor salesPrice = (WNumberEditor) m_SalesPriceList.get(i);
			salesPrice.setReadWrite(false);

			BigDecimal salesQty = Env.ZERO;

			try {
				salesQty = new BigDecimal(((Textbox) m_SalesQtyList.get(i)).getValue());

			} catch (Exception e111) {
				salesQty = Env.ZERO;
			}
			Timestamp DateTrx = (Timestamp) dateField.getValue();

			if (pricelist_id > 0) {
				price = getProductPrice(pricelist_id, productId, m_C_BPartner_ID, salesQty, DateTrx); // 21 March 10
				// getProductPrice(productId,AD_Org_ID);
			}
			salesPrice.setValue(price);
		}

	}

	private void createMainPanel1() {

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}
		productColRow = productRows.newRow();

		Label t = new Label("select");
		productColRow.appendCellChild(t, 1);

		t = new Label("Product");
		productColRow.appendCellChild(t, 1);
		t = new Label("AvailableQty");
		productColRow.appendCellChild(t, 1);
		t = new Label("SalesQty");
		productColRow.appendCellChild(t, 1);
		t = new Label("SalesPrice (Per Unit)");
		productColRow.appendCellChild(t, 1);

		t = new Label("Delete");
		productColRow.appendCellChild(t, 1);

		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			addProductLine1(productLine, i);
		}

	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		Object locatorFieldvalue = null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
		}

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)
				&& (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", OK);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);

				// WNumberEditor salesQty = (WNumberEditor)m_SalesQtyList.get(i);
				// salesQty.setReadWrite(selected);

				WNumberEditor salesPrice = (WNumberEditor) m_SalesPriceList.get(i);
				salesPrice.setReadWrite(selected);
				Textbox salesQty = (Textbox) m_SalesQtyList.get(i);
				salesQty.setEnabled(selected);

				// ========== Added by Shusmita on 07-09-2015 for Chicken Parts sales order of
				// slaughtering org

				int prodID = (Integer) m_productList.get(i);
				MProduct prd = new MProduct(Env.getCtx(), prodID, null);
				MProductCategory pc = new MProductCategory(Env.getCtx(), prd.getM_Product_Category_ID(), null);
				MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);

				if (org.getName().contains("Slaughtering") && pc.getName().contains("Chicken Parts")) {
					salesPrice.setReadWrite(false);
				}

				return;
			}
		}

		if (m_deleteList.contains(source)) {
			int loc = m_deleteList.indexOf(source);

			try {
				FDialog.ask(m_WindowNo, form, "Do you want to delete?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							m_selectionList.remove(loc);
							m_deleteList.remove(loc);
							productList.remove(loc);
							m_AvlQtyList.remove(loc);
							m_SalesQtyList.remove(loc);
							m_SalesPriceList.remove(loc);
							m_productList.remove(loc);
							createMainPanel1();
							enableOK();

						} else {
							Checkbox db = (Checkbox) m_deleteList.get(loc);
							db.setSelected(false);
						}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}

		}

		log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selection

	/**
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	// private boolean isSave=false;
	private void cmd_save() throws Exception {
		save_Sales();
	} // cmd_save

	private void save_Sales() throws Exception {
		// get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		// get dated timestamp
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// Organization
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
		int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
		// Locator
		Object locatorFieldvalue = null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		int M_Locator_ID = 0;
		String locatorName_from = "";
		if (listitem != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
			locatorName_from = locatorFieldKeyNamePair.getName();
		}
		if (locatorFieldvalue != null) {
			M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
		}

		// WareHouse
		Object wareHouseFieldvalue = null;
		ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		int M_Warehouse_ID = 0;
		if (wareHouse_listitem != null) {
			wareHouseFieldKeyNamePair = (KeyNamePair) wareHouse_listitem.getValue();
			wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
		}
		if (wareHouseFieldvalue != null) {
			M_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
		}

		MBPartner mBPartner = null;
		if (m_C_BPartner_ID != 0) {
			mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
		}
		// PriceList
		Object priceListFieldvalue = null;
		ListItem priceListFieldlistitem = priceListField.getSelectedItem();
		KeyNamePair priceListFieldKeyNamePair = null;
		int priceList_ID = 0;
		String priceListFieldName = "";
		if (priceListFieldlistitem != null) {
			priceListFieldKeyNamePair = (KeyNamePair) priceListFieldlistitem.getValue();
			priceListFieldvalue = priceListFieldKeyNamePair.getKey();
			priceListFieldName = priceListFieldKeyNamePair.getName();
		}
		if (priceListFieldvalue != null) {
			priceList_ID = Integer.valueOf(priceListFieldvalue + "").intValue();
			if (priceList_ID <= 0)// less than or equal
			{
				FDialog.error(m_WindowNo, form, "FillMandatory",
						"select correct pricelist with which you want to sell.");
				isEntered = false;// 29 July 09
				return;
			}
		}

		if (C_Activity_ID <= 0)// less than or equal
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select Activity with which you want to sell.");
			isEntered = false;// 09 Oct 13 by shusmita
			return;
		}

		boolean isSalesOrderCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalSalesQty = Env.ZERO;

		String productName = "";
		MProduct product1 = null;

		// validations
		boolean isAtLeastOneSelected = false;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				TotalQty = Env.ZERO;
				isAtLeastOneSelected = true;
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				productName = product1.getName();

				// WNumberEditor sQty = (WNumberEditor)m_SalesQtyList.get(i);
				// BigDecimal salesQty = (BigDecimal)sQty.getValue();
				BigDecimal salesQty = Env.ZERO;

				try {
					salesQty = new BigDecimal(((Textbox) m_SalesQtyList.get(i)).getValue());

				} catch (Exception e111) {
					// NumberFormatException
					System.out.println("Exception:" + e111.getMessage());
					String msg = "Give correct Entry for " + product1.getValue();
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;// 29 July 09
					return;
				}

				if (productCategory_ID > 0) {
					try {
						// int im_qty
						// =Integer.valueOf(((Textbox)m_SalesQtyList.get(i)).getValue()).intValue();
						int pcID = product1.getM_Product_Category_ID();
						MProductCategory pc = new MProductCategory(Env.getCtx(), pcID, null);
						MUOM uom = new MUOM(Env.getCtx(), product1.getC_UOM_ID(), null);
						if (uom.getStdPrecision() == 0) { // =====Added by Shusmita on 10-02-2015 to allow fraction qty
															// for those prod which standard precision is greater than
															// zero
							// MProductCategory pc=new
							// MProductCategory(Env.getCtx(),productCategory_ID,null);
							if (!(pc.getName()).contains("Meat")) { // changed on 09-03-14 by Shusmita to allow fraction
																	// qty during Meat sales
								int im_qty = Integer.valueOf(((Textbox) m_SalesQtyList.get(i)).getValue()).intValue();
							}
						}
					} catch (Exception e1) {
						System.out.println("Exception:" + e1.getMessage());
						FDialog.error(m_WindowNo, form, "Error", "Fraction Sales Quantity not Allow For "
								+ product1.getValue() + "-" + product1.getName());
						isEntered = false;
						return;
					}
				}

				if (salesQty.compareTo(Env.ZERO) <= 0) {
					String msg = "<font size=2>Sales Qty can not be less than/equal Zero for " + product1.getValue()
							+ "-" + product1.getName() + "</font>";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;// 29 July 09
					return;
				}

				TotalSalesQty = TotalSalesQty.add(salesQty);

				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

				Boolean isExist = getProductInPricelist(priceList_ID, M_Product_ID1);
				if (isExist == false) {
					FDialog.error(m_WindowNo, form, "Error", "Product " + product1.getValue() + " is not in Pricelist");
					isEntered = false;// 29 July 09
					return;
				}

				TotalQty = TotalQty.add(salesQty);
				// if (sales qty) > avlQty
				if (TotalQty.compareTo(m_AvlQty) == 1) {
					// FDialog.error(m_WindowNo, form, "Error", "(sales qty ) must be less than or
					// equal avlQty .["+product1+"]");
					// return;
				}

				int M_LocatorTo_ID = M_Locator_ID;
				if (M_LocatorTo_ID <= 0)// less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select locator for [" + product1 + "]");
					return;
				}

				WNumberEditor sPrice = (WNumberEditor) m_SalesPriceList.get(i);
				BigDecimal salesPrice = (BigDecimal) sPrice.getValue();
				// BigDecimal salesPrice = new
				// BigDecimal(((Textbox)m_SalesPriceList.get(i)).getValue()); //shusmita
				if (salesPrice.compareTo(Env.ZERO) <= 0) {
					String msg = "<font size=2>Sales Price can not be less than/equal Zero for " + product1.getValue()
							+ "-" + product1.getName() + "</font>";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;// 29 July 09
					return;
				}

			}
		}

		// if no row selected
		if (!isAtLeastOneSelected) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}

		// Description
		String description = "";
		description = new String(desc.getValue());
		// start saving
		int mSalesOrderId = 0;
		int mSalesOrderLineId = 0;
		MOrderExt mOrder = null;
		String salesOrderDocNo_str = ""; // 25 Nov 09
		BigDecimal grandTotal = Env.ZERO;
		isSaveAll = true;
		// for all product lines
		try { // ==============Added by Shusmita to handle exception on 2016-03-24
			int LineNo = 10;
			int createdLine=0;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					// insert product componenets
					int M_Product_ID = ((Integer) m_productList.get(i)).intValue();

					String m_attributesetInsFromId_str = "";
					int M_AttributeSetInstance_ID = 0;
					if (productCategory_ID == 1) {
					}

					// added by Shusmita
					// WNumberEditor sQty = (WNumberEditor)m_SalesQtyList.get(i);
					// BigDecimal salesQty = (BigDecimal)sQty.getValue();
					BigDecimal salesQty = new BigDecimal(((Textbox) m_SalesQtyList.get(i)).getValue());

					WNumberEditor sPrice = (WNumberEditor) m_SalesPriceList.get(i);
					BigDecimal salesPrice = (BigDecimal) sPrice.getValue();
					// BigDecimal salesPrice = new
					// BigDecimal(((Textbox)m_SalesPriceList.get(i)).getValue()); //shusmita

					int C_DocType_ID = 0;
					int C_DocTypeTarget_ID = 0;
					// internal use code start
					boolean IsSOTrx = true;
					if (TotalSalesQty.compareTo(Env.ZERO) == 1 && !isSalesOrderCreated) {
						trx = null;
						trx = Trx.get(Trx.createTrxName(trxName), true);// KAgntsundrySalesbyShusmita
						trx.start();
						if (trx.isActive()) {
							set_TrxName(trx.getTrxName());
						} else { // Transaction is not active
							info = info + "<font color=red>Error :Transaction: " + get_TrxName()
									+ " is unable to Active.Please try again after 5 Minutes.</font>";
							if (trx != null) {
								trx.close();
								set_TrxName(null);
							}
							FDialog.info(m_WindowNo, form, info + "<br>" + "Order Not Save");
							return;
						}

						mOrder = new MOrderExt(Env.getCtx(), 0, get_TrxName());
						if (description != null && (description.equals("null") || description.equals(""))) {
							description = description + "";
						} else {
							description = description + "\n";
						}
						mOrder.setDescription(description);
						mOrder.setIsSOTrx(IsSOTrx);
						mOrder.setBPartner(mBPartner);
						mOrder.setDocAction(mOrder.DOCACTION_Complete);
						// if(productCategory_ID==2)
						// {
						// C_DocTypeTarget_ID=1000037; //KFG
						// }
						// else
						// {
						// C_DocTypeTarget_ID=1000031; //Credit Order
						C_DocTypeTarget_ID = 1000030; // Standard Order

						// }
						mOrder.setC_DocTypeTarget_ID(C_DocTypeTarget_ID);
						mOrder.setIsApproved(true);
						mOrder.setAmountRefunded(Env.ZERO);
						mOrder.setAmountTendered(Env.ZERO);
						mOrder.setInvoiceRule(mOrder.INVOICERULE_AfterDelivery);
						mOrder.setCopyFrom("N");
						mOrder.setDeliveryRule(mOrder.DELIVERYRULE_Availability); // 12 May 10
						int C_ConversionType_ID = 114;
						mOrder.setC_ConversionType_ID(C_ConversionType_ID);
						// if(productCategory_ID==2)
						// {
						// C_DocType_ID=1000037;//KFG
						// }
						// else
						// {
						// C_DocType_ID=1000031;//Credit Order
						C_DocType_ID = 1000030;// Standard Order
						// }

						mOrder.setC_DocType_ID(C_DocType_ID);
						mOrder.setC_DocTypeTarget_ID(C_DocType_ID);
						mOrder.setM_Warehouse_ID(M_Warehouse_ID);
						mOrder.setAD_Org_ID(AD_Org_ID);
						mOrder.setDateOrdered(DateTrx);
						mOrder.setDateAcct(DateTrx);
						mOrder.setDatePromised(DateTrx);
						int SalesRep_ID = 1000000; // AdminKFG
						mOrder.setSalesRep_ID(SalesRep_ID);
						mOrder.setM_PriceList_ID(priceList_ID);
						mOrder.setC_Activity_ID(C_Activity_ID);
						mOrder.set_ValueOfColumn("OrderType", M_Locator_ID + ""); //mOrder.setOrderType(M_Locator_ID + "");// ==Ayesha for shipment for intercompany sales
						if(M_Shipper_ID > 0) {
							mOrder.setM_Shipper_ID(M_Shipper_ID);
						}
						boolean isSaveSO = mOrder.save();

						if (!isSaveSO) {
							System.out.println("Sales Order not saved");
							isSaveAll = false;
						} else {
							isSalesOrderCreated = true;
							mSalesOrderId = mOrder.get_ID();
							salesOrderDocNo_str = mOrder.getDocumentNo();
							m_c_order_ID= mOrder.get_ID();
						}
					}

					BigDecimal lineNetAmt = Env.ZERO;
					if (salesQty.compareTo(Env.ZERO) == 1 && (isSaveAll != false)) {
						MOrderLine mOrderLine = null;
						boolean isSave_SalesOrderLine = false;
																		
						mOrderLine = new MOrderLine(mOrder);
						mOrderLine.setAD_Org_ID(AD_Org_ID);
						mOrderLine.setM_Product_ID(M_Product_ID);
						mOrderLine.setM_AttributeSetInstance_ID(0);
						mOrderLine.setQty(salesQty);
						mOrderLine.setPriceActual(salesPrice); // shusmita
						mOrderLine.setPriceList(salesPrice); // shusmita
						mOrderLine.setPriceEntered(salesPrice); // shusmita
						mOrderLine.setLine(LineNo);
						mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
						mOrderLine.setAD_Org_ID(AD_Org_ID);
						mOrderLine.setC_UOM_ID(
								new MProduct(Env.getCtx(), M_Product_ID, get_TrxName()).getC_UOM_ID()); // added
																										// on
																										// 10-03-14
						isSave_SalesOrderLine = mOrderLine.save();
						if (!isSave_SalesOrderLine) {
							System.out.println("SO Line not saved yyy");
							info = info + "\n<font color=red size=3>Error : SalesOrder :" + salesOrderDocNo_str
									+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, mOrder.getProcessMsg())
									+ "\n Please Contact System Admin\n";
							isSaveAll = false;
						} else {
							// Get LineNetAmt for Header Update
							mSalesOrderLineId = mOrderLine.get_ID();
							lineNetAmt = mOrderLine.getLineNetAmt();
							grandTotal = grandTotal.add(lineNetAmt);
							LineNo += 10;
							//salesQty = salesQty.subtract(mOrderLine.getQtyEntered());
							createdLine += 1;
						}
						
											
						/*
						// if(productCategory_ID > 0)
						// {
						boolean isfound = false;
						PreparedStatement pstmt = null;
						ResultSet rs = null;
						int createdLine = 0;
						// Attempt 2: try to give the discount from the non selling attribute
						String sql = "SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID,"
								+ "(coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnhand s "
								+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
								+ " WHERE " + " s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID= "
								+ M_Product_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID="
								+ AD_Org_ID + " AND (coalesce(s.qtyonhand,0))> 0 " + // 01 Dec 13
								" ORDER BY s.M_Product_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";

						System.out.println("sql ::" + sql);
						pstmt = null;
						int LineNo = 0;
						try {
							// int LineNo=0;
							pstmt = DB.prepareStatement(sql, get_TrxName());
							rs = pstmt.executeQuery();
							while (rs.next() && (isSaveAll != false)) {
								if (salesQty.compareTo(Env.ZERO) <= 0) // less equal
									break;
								int d_M_Product_ID = rs.getInt("M_Product_ID");
								int d_M_AttributeSetInstance_ID = rs.getInt("M_AttributeSetInstance_ID");
								BigDecimal d_discountableQty = rs.getBigDecimal(3);
								BigDecimal d_Qty = Env.ZERO;
								if (d_discountableQty.compareTo(salesQty) >= 0) // greater / equal
								{
									// Full Qty from this attribute
									d_Qty = salesQty;
								} else if (d_discountableQty.compareTo(salesQty) < 0) // less
								{
									// Partial Qty from this attribute
									d_Qty = d_discountableQty;
								}

								// BigDecimal price=salesQty.multiply(salesPrice); //shusmita
								/** Create a new MOrderLine from Non selling (but in stock) attribute //block end
								mOrderLine = new MOrderLine(mOrder);
								mOrderLine.setAD_Org_ID(AD_Org_ID);
								mOrderLine.setM_Product_ID(M_Product_ID);
								mOrderLine.setM_AttributeSetInstance_ID(d_M_AttributeSetInstance_ID);
								mOrderLine.setQty(d_Qty);
								mOrderLine.setPriceActual(salesPrice); // shusmita
								mOrderLine.setPriceList(salesPrice); // shusmita
								mOrderLine.setPriceEntered(salesPrice); // shusmita
								mOrderLine.setLine(LineNo);
								mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
								mOrderLine.setAD_Org_ID(AD_Org_ID);
								mOrderLine.setC_UOM_ID(
										new MProduct(Env.getCtx(), M_Product_ID, get_TrxName()).getC_UOM_ID()); // added
																												// on
																												// 10-03-14
								isSave_SalesOrderLine = mOrderLine.save();
								if (!isSave_SalesOrderLine) {
									System.out.println("SO Line not saved yyy");
									info = info + "\n<font color=red size=3>Error : SalesOrder :" + salesOrderDocNo_str
											+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
											+ Msg.translate(ctx, mOrder.getProcessMsg())
											+ "\n Please Contact System Admin\n";
									isSaveAll = false;
								} else {
									// Get LineNetAmt for Header Update
									mSalesOrderLineId = mOrderLine.get_ID();
									lineNetAmt = mOrderLine.getLineNetAmt();
									grandTotal = grandTotal.add(lineNetAmt);
									LineNo += 10;
									salesQty = salesQty.subtract(mOrderLine.getQtyEntered());
									createdLine += 1;
									isfound = true;
								}
							}
							rs.close();
							pstmt.close();
							pstmt = null;
						} catch (Exception e) {
							rs.close();
							pstmt.close();
							pstmt = null;
							log.log(Level.SEVERE, sql, e);
						} finally {
							rs = null;
							pstmt = null;
						}

						if (!isfound) {

							mOrderLine = new MOrderLine(mOrder);
							mOrderLine.setAD_Org_ID(AD_Org_ID);
							mOrderLine.setM_Product_ID(M_Product_ID);
							mOrderLine.setM_AttributeSetInstance_ID(0);
							mOrderLine.setQty(salesQty);
							mOrderLine.setPriceActual(salesPrice); // shusmita
							mOrderLine.setPriceList(salesPrice); // shusmita
							mOrderLine.setPriceEntered(salesPrice); // shusmita
							mOrderLine.setLine(LineNo);
							mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
							mOrderLine.setAD_Org_ID(AD_Org_ID);
							mOrderLine
									.setC_UOM_ID(new MProduct(Env.getCtx(), M_Product_ID, get_TrxName()).getC_UOM_ID()); // added
																															// on
																															// 10-03-14
							isSave_SalesOrderLine = mOrderLine.save();
							if (!isSave_SalesOrderLine) {
								System.out.println("SO Line not saved yyy");
								info = info + "\n<font color=red size=3>Error : SalesOrder :" + salesOrderDocNo_str
										+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
										+ Msg.translate(ctx, mOrder.getProcessMsg())
										+ "\n Please Contact System Admin\n";
								isSaveAll = false;
							} else {
								// Get LineNetAmt for Header Update
								mSalesOrderLineId = mOrderLine.get_ID();
								lineNetAmt = mOrderLine.getLineNetAmt();
								grandTotal = grandTotal.add(lineNetAmt);
								LineNo += 10;
								salesQty = salesQty.subtract(mOrderLine.getQtyEntered());
								createdLine += 1;

							}

						}
						*/

						// }
						/*
						 * else {
						 * 
						 * mOrderLine=new MOrderLine(mOrder); mOrderLine.setAD_Org_ID(AD_Org_ID);
						 * mOrderLine.setM_Product_ID(M_Product_ID);
						 * mOrderLine.setM_AttributeSetInstance_ID(0); mOrderLine.setQty(salesQty);
						 * isSave_SalesOrderLine=mOrderLine.save(); if(!isSave_SalesOrderLine) {
						 * System.out.println("SO Line not saved");
						 * info=info+"\n<font color=red size=3>Error : SalesOrder :"
						 * +salesOrderDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
						 * "The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())
						 * +"\n Please Contact System Admin\n"; isSaveAll=false; } else {
						 * lineNetAmt=mOrderLine.getLineNetAmt(); grandTotal=grandTotal.add(lineNetAmt);
						 * } }
						 */
					}
				} // line selected
			} // for all bom lines

			if (mSalesOrderId > 0 && (isSaveAll != false)) {
				if (grandTotal.compareTo(Env.ZERO) > 0) {
					mOrder.setGrandTotal(grandTotal);
				}
				Boolean isUpdateSO = mOrder.save();
				if (!isUpdateSO) {
					System.out.println("Sales Order not Updated.");
					log.warning("SalesOrder :" + salesOrderDocNo_str + " Not Updated");
					isSaveAll = false;
				}
				//mOrder.setDiscountCollection(getDiscountMap()); // 21 March 10
				//mOrder.setLocatorID(M_Locator_ID); // 12 May 10
				mOrder.setLocatorID(M_Locator_ID); 
				// 23 May 10
				if (!info.contains("Error") && isSaveAll) {
					info = info
							+ "\n<font size=2 face=verdana>Sales Order Doc No : </font><font face=verdana size=3 color='#347235'><b>"
							+ salesOrderDocNo_str + "</b></font>";

					/*
					 * mOrder.setLocatorID(M_Locator_ID); // 19 May 10
					 * mOrder.setDocAction(MOrder.DOCACTION_Complete); boolean
					 * isProcessed=mOrder.processIt(MOrder.DOCACTION_Complete); if(!mOrder.save()) {
					 * System.out.println("Sales Order not Updated.");
					 * info=info+"\n<font color=red size=3>Error : SalesOrder :"
					 * +salesOrderDocNo_str+" Not Saved & Not Completed.\n"+"" +
					 * "The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())
					 * +"\n Please Contact System Admin\n"; isSaveAll=false; } else { String
					 * processMsg=mOrder.getProcessMsg(); processMsg=Msg.parseTranslation(ctx,
					 * processMsg); description=processMsg; setDescription(processMsg); //For Print
					 * 17 Aug 09 mOrder.setDescription(description); isUpdateSO=mOrder.save();
					 * if(!isUpdateSO) { System.out.println("Sales Order not Updated.");
					 * info=info+"\n<font color=red size=3>Error : SalesOrder :"
					 * +salesOrderDocNo_str+" Not Saved & Not Completed.\n"+"" +
					 * "The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())
					 * +"\n Please Contact System Admin\n"; isSaveAll=false; } else {
					 * if(isProcessed) { isSave=true; info=
					 * info+"\n<font size=2 face=verdana>Sales Order Doc No : </font><font face=verdana size=3 color='#347235'><b>"
					 * +salesOrderDocNo_str+"</b></font>"; info=info+"Completed \n"+description;
					 * if(description.contains("Could not update")) { info=
					 * info+"<font color=red size=3>Could not update some documents.Please Contact System Admin</font>\n"
					 * ; isSaveAll=false; } } else {
					 * info=info+"\n<font color=red size=3>Error : SalesOrder :"
					 * +salesOrderDocNo_str+" Not Completed.\n"+"" +
					 * "The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())
					 * +"\n Please Contact System Admin\n"; isSaveAll=false; } }
					 * 
					 * }
					 */
				} else {
					System.out.println("Error");
					isSave = false;
					isSaveAll = false;
				}
			}
			// start processes

			// ==================================Added by Shusmita to create
			// Shipment+Invoice==================================
			if (mSalesOrderId > 0 && (isSaveAll != false)) {
				/*
				 * String msg=""; MInOut mInout=null; int minoutId=0; int minvoiceId=0; MOrder
				 * order=null;
				 * 
				 * mInout=new MInOut(Env.getCtx(), 0, get_TrxName()); mInout.setIsSOTrx(true);
				 * mInout.setDescription(desc.getValue()); mInout.setBPartner(mBPartner);
				 * //mInout.setDocAction(mInout.DOCACTION_Complete); mInout.setIsApproved(true);
				 * //mInout.setDeliveryRule(order.DELIVERYRULE_Availability);
				 * mInout.setC_Order_ID(mSalesOrderId); mInout.setSendEMail(false);
				 * 
				 * mInout.setAD_Org_ID(AD_Org_ID); mInout.setM_Warehouse_ID(M_Warehouse_ID);
				 * mInout.setDateAcct(DateTrx); mInout.setMovementDate(DateTrx);
				 * mInout.setMovementType("C-"); mInout.setC_DocType_ID(1000011);//3.5+3.6 same
				 * MMShipment mInout.setDeliveryRule("A"); mInout.setDeliveryViaRule("P");
				 * //mInout.setDocStatus("CO"); mInout.setFreightCostRule("I");
				 * mInout.setIsInDispute(false); mInout.setIsInTransit(false);
				 * mInout.setIsPrinted(false); mInout.setPriorityRule("5");
				 * mInout.setProcessed(false); mInout.setC_Activity_ID(C_Activity_ID); //======
				 * Added by Shusmita to save Activity on 20-01-2015
				 * 
				 * boolean isSaveSO=mInout.save(); if(isSaveSO) { minoutId=mInout.get_ID(); }
				 * else { isSaveAll=false; System.out.println("Shipment Not Saved .");
				 * info=info+"\n<font color=red size=3>Error : Shipment :"+mInout.getDocumentNo(
				 * )+" Not Saved.\n";
				 * 
				 * }
				 * 
				 * //System.out.println("mSalesOrderId::"+minoutId); BigDecimal
				 * lineNetAmt=Env.ZERO; order=new
				 * MOrder(Env.getCtx(),mSalesOrderId,get_TrxName()); MOrderLine[] orderLines =
				 * order.getLines(); if(minoutId >0 && (isSaveAll != false)) { int LineNo=10;
				 * int createdLine = 0;
				 * 
				 * for(int a =0;a<orderLines.length && isSaveAll;a++) { MOrderLine
				 * orderLine=orderLines[a];
				 * 
				 * MInOutLine mInoutLine=null; boolean isSave_mInoutLineLine=false;
				 * mInoutLine=new MInOutLine(mInout);
				 * mInoutLine.setC_OrderLine_ID(orderLine.get_ID());
				 * mInoutLine.setAD_Org_ID(AD_Org_ID);
				 * mInoutLine.setM_Product_ID(orderLine.getM_Product_ID());
				 * mInoutLine.setM_AttributeSetInstance_ID(orderLine.
				 * getM_AttributeSetInstance_ID());
				 * mInoutLine.setQtyEntered(orderLine.getQtyEntered());
				 * mInoutLine.setMovementQty(orderLine.getQtyEntered());
				 * mInoutLine.setLine(LineNo); //mInoutLine.setC_UOM_ID(1000000);
				 * mInoutLine.setIsInvoiced(false); mInoutLine.setIsDescription(false);
				 * mInoutLine.setM_Locator_ID(M_Locator_ID); mInoutLine.setProcessed(false);
				 * mInoutLine.setC_UOM_ID(orderLine.getC_UOM_ID()); //added on 10-03-14
				 * isSave_mInoutLineLine=mInoutLine.save(); if(!isSave_mInoutLineLine) {
				 * isSaveAll=false;
				 * info=info+"\n<font color=red size=3>Error : Shipment Line of :"+mInout.
				 * getDocumentNo()+" Not Saved.\n";
				 * 
				 * } else { LineNo +=10; createdLine +=1; } }
				 * 
				 * }
				 * 
				 * if(minoutId >0&&(isSaveAll !=false)) {
				 * mInout.setDocAction(mInout.DOCACTION_Complete); boolean
				 * isProcessed=mInout.processIt(mInout.DOCACTION_Complete);; if(isProcessed !=
				 * false){ msg="Shipment/Receipt:"+ mInout.getDocumentNo(); if(!mInout.save()) {
				 * isSaveAll=false;
				 * info=info+"\n<font color=red size=3>Error : Shipment :"+mInout.getDocumentNo(
				 * )+" Not Saved.\n"; } } else { isSaveAll=false;
				 * ///info=info+"\n<font color=red size=3>Error : Shipment :"+mInout.
				 * getDocumentNo()+" Not Completed.\n"; // info massage added by shyamal on :
				 * 21-11-16 info=""; info=
				 * info+"\n<font color=red size=3>Error: This could be costing issue, please check product's current cost and qty.\n"
				 * ;
				 * 
				 * } }
				 * 
				 * if(minoutId >0 && isSaveAll != false){
				 * 
				 * MInOut ship = new MInOut (Env.getCtx(), minoutId, get_TrxName()); if
				 * (ship.get_ID() == 0){ isSaveAll=false; info=info+"Shipment not found"; } if
				 * (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus())) { isSaveAll=false;
				 * info=info+"\n<font color=red size=3>Error : Shipment :"+mInout.getDocumentNo(
				 * )+" Not Saved And Completed.\n"; }
				 * 
				 * MInvoice invoice = new MInvoice (ship, null);
				 * invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
				 * invoice.setDocAction(invoice.DOCACTION_Complete);
				 * invoice.setM_PriceList_ID(priceList_ID); invoice.setDateAcct(DateTrx);
				 * invoice.setDateInvoiced(DateTrx); invoice.setC_Activity_ID(C_Activity_ID);
				 * //====== Added by Shusmita to save Activity on 20-01-2015
				 * 
				 * 
				 * if (!invoice.save()) { isSaveAll=false;
				 * info=info+"\n<font color=red size=3>Error : Invoice :"+invoice.getDocumentNo(
				 * )+" Not Saved.\n"; } MInOutLine[] shipLines = ship.getLines(false); for (int
				 * i = 0; i < shipLines.length && (isSaveAll !=false); i++) { MInOutLine sLine =
				 * shipLines[i]; MInvoiceLine line = new MInvoiceLine(invoice);
				 * line.setShipLine(sLine); line.setDescription(sLine.getDescription()); if
				 * (sLine.sameOrderLineUOM()) line.setQtyEntered(sLine.getQtyEntered()); else
				 * line.setQtyEntered(sLine.getMovementQty());
				 * line.setQtyInvoiced(sLine.getMovementQty()); if (!line.save()){
				 * isSaveAll=false;
				 * info=info+"\n<font color=red size=3>Error : Invoice Line  Not Saved.\n"; }
				 * 
				 * } String inv=""; boolean isProcessed=false; //invoice.save(); if(isSaveAll
				 * !=false){ invoice.setDocAction(invoice.DOCACTION_Complete);
				 * isProcessed=invoice.processIt(invoice.DOCACTION_Complete); } if(isProcessed
				 * && (isSaveAll !=false)){ msg=msg+ " - Invoice:"+ invoice.getDocumentNo();
				 * invoice.setDocStatus("CO"); boolean isInvSave=invoice.save(); if(isInvSave !=
				 * false) minvoiceId=invoice.get_ID(); else { isSaveAll=false;
				 * info=info+"\n<font color=red size=3>Error : Invoice Line  Not Saved.\n"; } }
				 * else{ isSaveAll=false;
				 * info=info+"\n<font color=red size=3>Error : Invoice :"+invoice.getDocumentNo(
				 * )+" Not Completed.\n"; } }
				 * 
				 * if(isSaveAll != false){ if(desc.getValue() != null){
				 * description=msg+" "+desc.getValue();
				 * 
				 * } else{ description=msg; } setDescription(description);
				 * order.setDescription(description); if(!order.save()){ isSaveAll=false; } }
				 */}
			boolean isUpdateSO = false;
			try {
				if (isSaveAll != false) {
					trx.commit();
				} else {
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
				}

			} catch (IllegalStateException e1) {
				info = "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info + e1);
				try {
					trx.rollback();
				} catch (Exception e11) {

				}
			} catch (Exception e1) {
				info = "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info + e1);
				try {
					trx.rollback();
				} catch (Exception e11) {

				}
			} catch (Error err) {
				info = info + "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info + err);
				try {
					trx.rollback();
				} catch (Exception e11) {

				}
			}

		} // ====End of try block on 2016-03-24
		catch (Exception e) {
			try {
				trx.rollback();
				info = info + "Transaction Rolled Back.Could not save." + e;
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
				FDialog.error(m_WindowNo, form, "Message", info + e1.getMessage());
			}
		} finally {
			if (trx != null)
				trx.close();
		}
		System.out.println("WSundrySales run process 1 end\n\n\n\n\n\n======================================");
		isSave = true;
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {

		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null) {
			AD_Org_ID = 0;
		} else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
				int StatusID = getStatusID();
				if (StatusID != 2) {
					KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
					wareHouseField.removeAllItems();
					locatorField.removeAllItems();
					dispose();
					for (int i = 0; i < keyNamePair.length; i++) {
						wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
			}

		}
		if (name.equals("C_BPartner_ID")) {
			// bpartnerSearch.setValue(value);
			if (value != null) {
				m_C_BPartner_ID = ((Integer) value).intValue();
				/**
				 * Ayesha @ sysnova Date 01 oct 2020 Choosing intra company partner was
				 * forbidden to users
				 */
				MBPartner bp = new MBPartner(ctx, m_C_BPartner_ID, null);
				int bp_Org_ID = bp.getAD_OrgBP_ID_Int();
				if(bp_Org_ID > 1) {
					boolean intra = calculateIntercompany(AD_Org_ID, bp_Org_ID);
					if (intra) {
						m_C_BPartner_ID = 0;
						value = null;
	
						FDialog.error(m_WindowNo, form, "FillMandatory",
								" Bussness Parner can't be Intra Company! Please change.");
						bpartnerSearch.setValue(value);
						return;
					} else {
						bpartnerSearch.setValue(value);
					}
				}
				
				// end
			}else {
				m_C_BPartner_ID = 0;
			}
		}
		
		if (name.equals("dateField")) {
			if (value != null) {
				Timestamp dateorder = (Timestamp)dateField.getValue();
				
				for (int i = 0; i < m_selectionList.size(); i++) {
					//if (isSelectionSelected(m_selectionList.get(i))) {
						
						int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
						MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
						
						BigDecimal price = getProductPrice(pricelist_id, M_Product_ID1, m_C_BPartner_ID, Env.ZERO, dateorder); 
						WNumberEditor sPrice = (WNumberEditor) m_SalesPriceList.get(i);
						sPrice.setValue(price);											
				}
				
			}
		}
		
		
		
//		int StatusID =getStatusID();
//		if(StatusID !=2)
//		{
//			KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
//			wareHouseField.removeAllItems();
//			locatorField.removeAllItems();
//			dispose();
//			int wareHouseId=0;
//			for (int i = 0; i < keyNamePair.length; i++)
//			{
//				wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
//				if(keyNamePair[i].getKey() !=-1)
//				{
//					wareHouseId=keyNamePair[i].getKey();
//				}
//			}
//			if(keyNamePair!=null && keyNamePair.length ==2)
//			{	
//				wareHouseField.setSelectedIndex(1);
//			}
//	
//			KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
//			for (int i = 0; i < locatorKeyNamePair.length; i++)
//			{
//				locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
//			}
//			if(locatorKeyNamePair!=null && locatorKeyNamePair.length ==2)
//			{	
//				locatorField.setSelectedIndex(1);		
//			}
//		}
	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		// Muntasim 20 May
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	/*
	 * @date 17 June 09
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/*
	 * @date 11 Aug 09
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/*
	 * 17 Aug 09 Print the shipments
	 */

	public void printShipment() {
		// String b="Shipment/Receipt: 552234 ( - Counter Document:
		// Shipment/Receipt=1004180) - Invoice: 101796 (- Counter Document:
		// Invoice=1002882) - Counter Document: Order=803497";
		int firstPosition = 0;
		int secondPosition = 0;
		String documentNo = "0";
		int M_InOut_ID = 0;
		StringBuffer sql = new StringBuffer("");
		String str = getDescription();
		// System.out.println("str::"+str);
		// String str=b;
		try {
			firstPosition = str.indexOf(":");
			secondPosition = str.indexOf("-");
			documentNo = str.substring(firstPosition + 1, secondPosition);
			documentNo = documentNo.trim();
			sql.append("SELECT" +
			// -- M_InOut_ID
					" M_InOut_ID" + // 1
					" FROM M_InOut " +
					// get documentNo
					" WHERE " + " documentno = '" + documentNo + "' " + "");
			// System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
			log.fine("SQL=" + sql.toString());
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				M_InOut_ID = rs.getInt(1);
			}
			// 25 Aug 09
			String sql1 = "";
			sql1 = "UPDATE M_InOut " + "SET Description='" + str + "'" + " WHERE " + "M_InOut_ID=" + M_InOut_ID + "";
			// System.out.println("sql1::"+sql1);
			int no = DB.executeUpdate(sql1, null);
			// System.out.println("no::"+no);
			rs.close();
			pstmt.close();
			// System.out.println("M_InOut_ID::"+M_InOut_ID);
		} catch (Exception e) {
			System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("M_InOut_ID="+M_InOut_ID);

		if (M_InOut_ID != 0) {
			// System.out.println("Shipment no["+documentNo+"]printed");
			ReportCtl.startDocumentPrint(ReportEngine.SHIPMENT, M_InOut_ID, false);
		} else {
			System.out.println("#######################################################Not printed");
		}
	}

	/*
	 * @date 17 Aug 09
	 */
	public String getDescription() {
		return description;
	}

	/*
	 * @date 17 Aug 09
	 */
	public void setDescription(String desc) {
		description = desc;
	}

	/*
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList1(int AD_Org_ID, int M_Locator_ID, int productCategory_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,max(p.Value),max(p.Name)," + // 1,2,3
				// -- Storage
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // 01 Dec 13
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) " + // AND
																												// pc.m_product_category_parent_id
																												// in
																												// (1000058,1000059))"
																												// +//
																												// 05
																												// May
																												// 10
				// get data by organization and location
				" WHERE  " + " s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.AD_Org_ID=" + AD_Org_ID + "" + " AND  pc.m_product_category_id = " + productCategory_ID
				+ " AND  p.M_Attributeset_id is null " + // ======= Added by Shusmita on 2015-03-09 to filter non
															// attribute product
				" group by s.M_Product_ID " + " having sum (s.qtyonhand) <> 0" + // 01 Dec 13
				"");

		// System.out.println("sales to agent getProductList1
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ============line2[available qty]
				data.add(line);
				int productId = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;
	}

	// Added by Shusmita for getting all product
	public ArrayList getProductListForAll1(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,max(p.Value),max(p.Name)," + // 1,2,3
				// -- Storage
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // 01 Dec 13
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) " +
				// get data by organization and location
				" WHERE " + " s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.AD_Org_ID=" + AD_Org_ID + "" + " AND  p.M_Attributeset_id is null " + // ======= Added by
																								// Shusmita on
																								// 2015-03-09 to filter
																								// non attribute product
				" group by s.M_Product_ID " + " having sum (s.qtyonhand) <> 0" + // 01 Dec 13
				"");

		// System.out.println("sales to agent getProductList1
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ============line2[available qty]
				data.add(line);
				int productId = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;
	}

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts() throws Exception {
		HashMap hm = new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				String productName = product1.getValue();
				BigDecimal birdQty = Env.ZERO;
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = m_AvlQty = new BigDecimal(m_AvlQty_str);
				birdQty = m_AvlQty;
				String key = "" + M_Product_ID1;
				hm.put(key, birdQty);
			}
		}

		String shortage_msg = "";
		int productId = 0;
		String attributesetInstanceFrom = "";
		String availableQty_str = "";
		String attributesetInstanceFromId = "";
		BigDecimal availableQty = Env.ZERO;
		ArrayList productList = null;
		if (productCategory_ID != 1)
			productList = getProductList1(AD_Org_ID, M_Locator_ID, productCategory_ID);
		else
			productList = getProductListForAll1(AD_Org_ID, M_Locator_ID);

		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			String key1 = "";
			for (int k = 0; k < productLine.size(); k++) {
				KeyNamePair pp = (KeyNamePair) productLine.get(1);
				productId = pp.getKey();
				availableQty_str = (String) productLine.get(2);
				availableQty = new BigDecimal(availableQty_str);
				key1 = "" + productId;
			}
			if (hm.containsKey(key1)) {
				BigDecimal availableQty1 = (BigDecimal) hm.get(key1);
				if (availableQty.compareTo(availableQty1) < 0) {
					shortage_msg = "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>";
					break;
				}
			}
		}
		return shortage_msg;
	}

	/**
	 * Get PriceListID
	 * 
	 * @return PriceListID
	 * @throws Exception
	 */
	private int getPriceListID(int Org_ID) throws Exception {
		int priceListID = 0;
		String sql = "";
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		// System.out.println("AD_Role_Name::"+AD_Role_Name);
		if (AD_Role_Name.equals("Feed Sales")) {
			priceListID = 1000015;
		} else {
			// Getting the priclist from the context
			priceListID = Env.getContextAsInt(ctx, "M_PriceList_ID"); // 18 Oct 09
		}
		return priceListID;
	}

	/**
	 * Muntasim 15 Oct 09 Get and calculate Product Pricing
	 * 
	 * @param M_PriceList_ID id
	 * @return product pricing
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

	public Boolean getProductInPricelist(int pricelist_id, int productID) {
		Boolean isExist = false;
		StringBuffer sql = new StringBuffer("");

		sql.append("select * from m_productprice price  " + "join m_product mp on(mp.m_product_id=price.m_product_id) "
				+ "join m_pricelist_version plv on(price.m_pricelist_version_id=plv.m_pricelist_version_id) "
				+ "join m_pricelist pl on(pl.m_pricelist_id=plv.m_pricelist_id) " + "where mp.m_product_id=" + productID
				+ " and pl.m_pricelist_id=" + pricelist_id);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				isExist = true;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return isExist;
	}

	/**
	 * Muntasim 15 Oct 09
	 */
	public BigDecimal getProductPrice(int PriceListID, int M_Product_ID, int C_BPartner_ID, BigDecimal qtyOrdered,
			Timestamp dateOrdered) {
		BigDecimal price = Env.ZERO;
		MProductPricing m_productPrice = null;
		if (PriceListID != 0) {
			m_productPrice = getProductPricing(PriceListID, M_Product_ID, C_BPartner_ID, qtyOrdered, dateOrdered, true);
			price = m_productPrice.getPriceStd();
			System.out.println(price);
		}
		return price;
	}

	public HashMap getDiscountMap() {
		return m_discountMap;
	}

	public void setDiscountMap(HashMap hm) {
		m_discountMap = hm;
	}

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts1() throws Exception {
		HashMap hm = new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				String productName = product1.getValue();
				BigDecimal othersQty = Env.ZERO;
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = m_AvlQty = new BigDecimal(m_AvlQty_str);
				othersQty = m_AvlQty;
				String key = "" + M_Product_ID1;
				hm.put(key, othersQty);
			}
		}

		String shortage_msg = "";
		int productId = 0;
		String availableQty_str = "";
		BigDecimal availableQty = Env.ZERO;
		ArrayList productList = getProductList2(AD_Org_ID, M_Locator_ID);
		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			String key1 = "";
			for (int k = 0; k < productLine.size(); k++) {
				KeyNamePair pp = (KeyNamePair) productLine.get(1);
				productId = pp.getKey();
				availableQty_str = (String) productLine.get(2);
				availableQty = new BigDecimal(availableQty_str);
				key1 = "" + productId;
			}
			if (hm.containsKey(key1)) {
				BigDecimal availableQty1 = (BigDecimal) hm.get(key1);
				if (availableQty.compareTo(availableQty1) < 0) {
					shortage_msg = "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>";
					break;
				}
			}
		}
		return shortage_msg;
	}

	/*
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList2(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,max(p.Value),max(p.Name)," + // 1,2,3
				// -- Storage
				// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
				// - s.qtyreserved end,0)) AS QtyAvailable" + //5 19 Nov 09
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // 5 02 Dec 13
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001)"
				+ // 05 May 10
				// get data by organization and location
				" WHERE  " + " s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.AD_Org_ID=" + AD_Org_ID + "" + " AND  p.M_Attributeset_id is null " + // ======= Added by
																								// Shusmita on
																								// 2015-03-09 to filter
																								// non attribute product

				" group by s.M_Product_ID " +
				// " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else
				// s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0" +
				" having sum (s.qtyonhand) <> 0" + // 02 Dec 13
				"");
		System.out.println("getProductList2 sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ================line3[available qty]
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// System.out.println("data::"+data);
		return data;
	}

	/*
	 * Muntasim 21 Dec 09
	 * 
	 */
	public void clearSelection() {
		// 21 March 10
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
	}

	/*
	 * @date 21 Mar 10
	 */
	public int getold_productCategory_ID() {
		return old_productCategory_ID;
	}

	/*
	 * @date 21 Mar 10
	 */
	public void setold_productCategory_ID(int old_productCategory_id) {
		old_productCategory_ID = old_productCategory_id;
	}

	public BigDecimal getSlaughteringPlant_ProductPrice(int M_Product_ID, int orgID) {
		BigDecimal price = Env.ZERO;

		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql.append(" Select currentcostprice from M_Cost " + " where AD_Client_ID=" + AD_Client_ID + " "
				+ "and M_Product_ID=" + M_Product_ID + " and ad_org_id=" + orgID
				+ " and M_CostElement_ID=1000001 and C_AcctSchema_ID=1000000");
		System.out.println("getSlaughteringPlant_ProductPrice sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("getSlaughteringPlant_ProductPrice =" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				price = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return price;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
	private String m_trxName = null;

	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx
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

	// =================by ayesha
	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getRefProduct() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + " SELECT  " + " distinct p.M_Product_ID,p.Value||'-'||p.Name as pp,p.Name " + // 1.2.3
		// " sum(coalesce( s.qtyonhand ,0)) AS avlQty , "+ //4
		// " sum (s.qtyonhand) as qtyonhand "+ //5
		// " FROM M_StorageOnhand s "+
		// " INNER JOIN "
				" from M_Product p " + " INNER JOIN m_product_category pc ON (p.m_product_category_id = "
				+ " pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) " + // Feed
				" WHERE p.AD_Client_ID =" + AD_Client_ID +
				// " s.AD_Org_ID = "+ AD_Org_ID +
				//// " AND s.M_Locator_ID = "+ M_Locator_ID +
				// " AND s.AD_Client_ID =" + AD_Client_ID +
				// " AND p.isBom='Y' "+
				// " group by s.M_Product_ID "+
				// " having sum(coalesce(s.qtyonhand ,0)) <> 0 " +
				" order by pp" + "";
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	private KeyNamePair[] getProduct(int Ref_M_Product_ID) {
		MProduct product = new MProduct(Env.getCtx(), Ref_M_Product_ID, null);

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + " SELECT  " + " distinct p.M_Product_ID,p.Value||'-'||p.Name as pp,p.Name " + // 1.2.3
				" from M_Product p  " + " INNER JOIN m_product_category pc ON (p.m_product_category_id = "
				+ " pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) " + // Feed
				" WHERE p.AD_Client_ID =" + AD_Client_ID + " and p.Reference_M_Product = '" + product.getValue() + "' "
				+" order by pp" + "";
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses
	
	private KeyNamePair[] getshipper() {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + " SELECT  "
				+ " 	distinct ship.M_Shipper_ID , cfg.name "  // 1.2.3
						+" from M_Shipper ship  "
						+" join M_ShipperCfg cfg on (cfg.M_ShipperCfg_ID = ship.M_ShipperCfg_ID) "
						+" WHERE ship.AD_Client_ID =" + AD_Client_ID 
						+" and ship.isActive='Y' "
						+ " order by cfg.name ";
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses


	private KeyNamePair[] getProductByCode(String pcode) {
		MProduct product = new MProduct(Env.getCtx(), Ref_M_Product_ID, null);

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + " SELECT  " + " distinct p.M_Product_ID,p.Value||'-'||p.Name as pp,p.Name " + // 1.2.3
		// " sum(coalesce( s.qtyonhand ,0)) AS avlQty , "+ //4
		// " sum (s.qtyonhand) as qtyonhand "+ //5
		// " FROM M_StorageOnhand s "+
		// " INNER JOIN "
				" from M_Product p  " + " INNER JOIN m_product_category pc ON (p.m_product_category_id = "
				+ " pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) " + // Feed
				" WHERE p.AD_Client_ID =" + AD_Client_ID + " and lower(p.Reference_M_Product) = '" + pcode.toLowerCase()
				+ "' " +
				// + "and Ref_M_Product_ID = "+Ref_M_Product_ID+
				// " s.AD_Org_ID = "+ AD_Org_ID +
				//// " AND s.M_Locator_ID = "+ M_Locator_ID +
				// " AND s.AD_Client_ID =" + AD_Client_ID +
				// " AND p.isBom='Y' "+
				// " group by s.M_Product_ID "+
				// " having sum(coalesce(s.qtyonhand ,0)) <> 0 " +
				" order by pp" + "";
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	public ArrayList getProductListWithAttributebyProduct(int AD_Org_ID, int M_Locator_ID, int Product_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		boolean isfound = false;
		sql = new StringBuffer("");
		
		/*
		sql.append(" SELECT  " + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
		// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// - s.qtyreserved end,0)) AS avlQty , "+ //4
				" sum(coalesce(s.qtyonhand,0)) AS avlQty , " + // 4 01 Dec 13
				" sum (s.qtyonhand) as qtyReseved " + // 5
				" FROM M_StorageOnhand s   " + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) " + // AND
																												// pc.m_product_category_parent_id
																												// in
																												// (1000058,1000059))
																												// "+
																												// //Bird,Egg
				" WHERE " + "  s.M_Locator_ID = " + M_Locator_ID + " AND  s.AD_Client_ID =" + AD_Client_ID
				+ " AND  s.AD_Org_ID    = " + AD_Org_ID +
				// " AND pc.m_product_category_id = "+ productCategory_ID +
				// " AND p.M_Attributeset_id is null "
				" and s.M_product_ID = " + Product_ID + // ======= Added by Shusmita on 2015-03-09 to filter non
														// attribute product
				" and s.M_AttributeSetInstance_ID > 0 " + " group by s.M_Product_ID " +
				// " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else
				// s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0 " +
				" having sum (s.qtyonhand) <> 0 " + // 01 dec 13
				" order by max (p.Value)" + "");
		*/
		sql.append(" SELECT" + 
				"	"+Product_ID+" as M_Product_ID," + 
				"	(select pp.Value from m_product pp where pp.m_product_id = "+Product_ID+") as pcode," + 
				"	(select pp.Name from m_product pp where pp.m_product_id = "+Product_ID+") as pname," + 
				"	round(coalesce(sum(s.qtyonhand),0)) AS avlQty, 0 as qtyReseved  " + 
				" FROM" + 
				"	M_StorageOnhand s" + 
				" WHERE" + 
				"	s.AD_Org_ID = "+AD_Org_ID + 
				"	AND s.M_Locator_ID = "+M_Locator_ID + 
				"	AND s.M_product_ID in(select m_product_id from m_product pp where pp.m_product_id = "+Product_ID+" OR pp.ref_m_product_id = "+Product_ID+")" + 
				"	AND s.qtyonhand != 0" + 
				" order by pcode");
		
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ===========line2[available qty]
				line.add("0"); // ===========line3[reserved qty]
				data.add(line);
				productList.add(line);
				isfound = true;
				count++;
				if (count == 200)
					break;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);

		if (!isfound) {
			MProduct product = new MProduct(Env.getCtx(), Product_ID, null);

			Vector<Object> line = new Vector<Object>();
			line.add(new Boolean(false)); // line0-Selection===================0
			KeyNamePair pp = new KeyNamePair(product.getM_Product_ID(), product.getValue());// --product id,name
			line.add(pp); // ===========line1[product key pair]
			line.add("0"); // ===========line2[available qty]
			line.add("0"); // ===========line3[reserved qty]
			data.add(line);
			productList.add(line);
		}

		return data;
	}

	public int getProduct(String value) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		boolean isfound = false;
		int p_ID = 0;
		sql = new StringBuffer("");
		sql.append(" SELECT  " + " p.M_Product_ID " + // 5
				" FROM M_Product p   " + " INNER JOIN m_product_category pc ON "
				+ " (p.m_product_category_id =pc.m_product_category_id"
				+ " AND (pc.m_product_category_parent_id=1000001" + " or lower(pc.name) like '%fertilizer%' "
						+ " or lower(pc.name) like '%fish commercial%' "
						+ ")" + ") " + // AND
				" WHERE " +
				// " p.value ='"+value+"' "
				"  lower(p.value) ='" + value.toLowerCase() + "' " + " and p.isactive ='Y' " + "");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				p_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return p_ID;
	}

	/**
	 * Add ProductLine to form. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine1(Vector productLine, int i) {
		int productId = 0;
		String availableQty = "";
		String reservedQty = "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();
		MProduct product = new MProduct(Env.getCtx(), productId, null);
		availableQty = (String) productLine.get(2);
		reservedQty = (String) productLine.get(3);

		if (product == null)
			return;
		addDisplay1(product, availableQty, reservedQty, i);
	} // addProductLine

	/**
	 * Add Line to Display
	 * 
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */

	private void addDisplay1(MProduct product, String availableQty, String reservedQty, int i) {
		productRow = productRows.newRow();
		/*
		 * if(i%2 == 0) productRow.setStyle("background-color:#FFE4E1"); else
		 * productRow.setStyle("background-color:#FFEFD5");
		 */
		// select

		if (i + 1 <= m_selectionList.size()) {

			boolean selected = true;
			// String title = "";
			Checkbox cb = (Checkbox) m_selectionList.get(i);
			productRow.appendCellChild(cb, 1);

			// Add to List & display
			int M_Product_ID = product.get_ID();
			String productName = product.getName();
			// m_productList.add (new Integer(M_Product_ID));

			// add product Name
			String pname = product.getValue() + "-" + productName;
			Label label = new Label(pname);
			// Label label = new Label(product.getValue());
			label.setTooltiptext(productName);
			productRow.appendCellChild(label, 1);
			// add avl Qty
			Label labelAvailableQty = new Label(availableQty);
			labelAvailableQty.setTooltiptext("ReservedQty:  " + reservedQty); // 11 May 10
			productRow.appendCellChild(labelAvailableQty, 1);
			// m_AvlQtyList.add(availableQty);

			Textbox salesQty = (Textbox) m_SalesQtyList.get(i);
			productRow.appendCellChild(salesQty, 1); // 02 Dec 13

			WNumberEditor salesPrice = (WNumberEditor) m_SalesPriceList.get(i);
			salesPrice.setReadWrite(false);
			productRow.appendCellChild(salesPrice.getComponent(), 1);

			Checkbox db = (Checkbox) m_deleteList.get(i);
			productRow.appendCellChild(db, 1);

		} else {

			boolean selected = true;
			// String title = "";
			Checkbox cb = new Checkbox();
			// cb.setSelected(false);
			cb.setSelected(true);
			cb.setEnabled(true);
			cb.addActionListener(this);
			m_selectionList.add(cb);
			productRow.appendCellChild(cb, 1);

			// Add to List & display
			int M_Product_ID = product.get_ID();
			String productName = product.getName();
			m_productList.add(new Integer(M_Product_ID));

			// add product Name
			String pname = product.getValue() + "-" + productName;
			Label label = new Label(pname);
			// Label label = new Label(product.getValue());
			label.setTooltiptext(productName);
			productRow.appendCellChild(label, 1);
			// add avl Qty
			Label labelAvailableQty = new Label(availableQty);
			labelAvailableQty.setTooltiptext("ReservedQty:  " + reservedQty); // 11 May 10
			productRow.appendCellChild(labelAvailableQty, 1);
			m_AvlQtyList.add(availableQty);

			// added by shusmita
			// WNumberEditor salesQty = new WNumberEditor(); //added by shusmita
			// salesQty.setValue("0");
			// salesQty.setWidth("70px");
			// salesQty.setEnabled(selected);
			Textbox salesQty = new Textbox();
			salesQty.setValue("0");
			salesQty.setWidth("70px");
			salesQty.setEnabled(true);
			productRow.appendCellChild(salesQty, 1); // 02 Dec 13
			m_SalesQtyList.add(salesQty);

			WNumberEditor salesPrice = new WNumberEditor();
			salesPrice.setValue("0");
			salesPrice.setReadWrite(false); // 02 Dec 13
			/*
			 * Textbox salesPrice = new Textbox(); salesPrice.setValue("0");
			 * salesPrice.setWidth("70px"); salesPrice.setEnabled(selected);
			 * productRow.appendChild(salesPrice);
			 */
			productRow.appendCellChild(salesPrice.getComponent(), 1);
			m_SalesPriceList.add(salesPrice);

			Dateordered = (Timestamp) dateField.getValue();
			// BigDecimal price=getProductPrice(M_Product_ID,AD_Org_ID);
			BigDecimal price = getProductPrice(pricelist_id, M_Product_ID, m_C_BPartner_ID, Env.ZERO, Dateordered); // 21
																													// March
																													// 10
			salesPrice.setValue(price);
			salesPrice.setReadWrite(false);

			Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.addActionListener(this);
			m_deleteList.add(db);
			productRow.appendCellChild(db, 1);
		}
		// ============= End by Shusmita

		//// shusmita
		/*
		 * BigDecimal a=new BigDecimal(availableQty); if(a.signum()!=1) {
		 * cb.setEnabled(false); salesQty.setEnabled(false);
		 * //salesQty.setReadWrite(false); salesPrice.setReadWrite(false); } else { //12
		 * Oct 09 Vector v=new Vector(); BigDecimal sumQty=Env.ZERO; BigDecimal qty2=new
		 * BigDecimal(availableQty); if(summaryMap.containsKey(""+M_Product_ID)) {
		 * v=(Vector)summaryMap.get(""+M_Product_ID); BigDecimal qty1=Env.ZERO;
		 * qty1=(BigDecimal)v.get(1); sumQty=qty1.add(qty2); v.set(1,sumQty); } else {
		 * sumQty=qty2; v.add(0, product.getValue()); v.add(1,sumQty);
		 * summaryMap.put(""+M_Product_ID, v); } }
		 */
	} // addDisplay

	public BigDecimal getProductPrice(int M_Product_ID, int orgID) {
		BigDecimal price = Env.ZERO;

		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		Timestamp date_order = (Timestamp) dateField.getValue();
		String sqlExt1 = "";

		sql = new StringBuffer("");

		sql.append("select coalesce(mp.pricestd,0) as pricelist " + " from M_ProductPrice mp "
				+ " INNER JOIN M_Product p ON (p.M_Product_ID=mp.M_Product_ID)  " + " where"
				+ " M_PriceList_Version_ID in  (SELECT   M_PriceList_Version_ID"
				+ " from M_PriceList_Version where ad_client_id=" + AD_Client_ID + " and M_priceList_ID = "
				+ pricelist_id + " and validfrom = "
				+ "(Select max(validfrom) from M_PriceList_Version where isActive='Y' and M_priceList_ID = "
				+ pricelist_id + " and validfrom <= '" + date_order + "' ) )" + " AND  p.M_Product_ID =" + M_Product_ID
				+ "");
		System.out.println("getSlaughteringPlant_ProductPrice sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("getSlaughteringPlant_ProductPrice =" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				price = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return price;
	}
	// end
	Trx trx1 = null;
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	String trxNamePrint = "SOPrint";

	public boolean printSO(int record_ID) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='Sales PrintFormat' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 1);
			para.setParameterName("DocumentNo");
			//para.setP_String(invDocumentNo);
			//para.setInfo(invDocumentNo);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(record_ID);
		
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		try {
			trx1 = Trx.get(Trx.createTrxName(trxNamePrint), true);
			pp.startProcess(ctx, m_pi, trx1);
			trx1.commit();
			trx1.close();
		} catch (Exception e) {
			// TODO: handle exception
		} finally {
			if (trx1 != null)
				trx1.close();
		}

		return true;
	}

}
