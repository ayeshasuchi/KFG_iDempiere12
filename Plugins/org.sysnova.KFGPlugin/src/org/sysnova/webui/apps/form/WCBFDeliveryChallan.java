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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Date;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.adempiere.webui.AdempiereWebUI;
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
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.FDialog1;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.sysnova.model.KfgDiscountCalc;
import org.sysnova.model.MOrderExt;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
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
import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.sysnova.model.X_M_BID;
import org.sysnova.model.X_M_BIDLine;
import org.compiere.model.X_M_BatchLine;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.sysnova.model.CBFSendSMS;
import org.sysnova.webui.factory.CBFSalesOrderForm;
import org.sysnova.webui.factory.SundrySales;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

public class WCBFDeliveryChallan extends CBFSalesOrderForm implements IFormController, EventListener<Event>, ValueChangeListener {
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
	private static CLogger log = CLogger.getCLogger(WCBFDeliveryChallan.class);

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
	private WTableDirEditor orgField;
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
	String trxName = "CBFDeliveryChallan"; // 16 Nov 13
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
	private WDateEditor dateField = new WDateEditor();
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
	
	
	//=====Ayesha
	private Label BatchLabel = new Label("Batch");
	private Listbox BatchField = new Listbox();
	int M_Batch_ID=0;
	int m_farmer_ID=0;
	private WSearchEditor bpartnerSearch1 = null;
	private Label farmerLabel = new Label("Farmer");
	private ArrayList<Integer> MBatchLineList = new ArrayList<Integer>();
	
	private ArrayList<Integer> m_attrList = new ArrayList<Integer>();

	//===========================================
	private Label bidInfoLabel = new Label("BID Info");
	//private Listbox bidInfoField = new Listbox();
	private Textbox bidNoField = new Textbox();
	int M_BID_ID=0;
	
	// ===
	private Groupbox grpAdjustmentPanel = new Groupbox();
	Panel AdjustDataListPanel = new Panel();
	Grid AdjustProductLayout = new Grid();
	Rows AdjustProductRows = AdjustProductLayout.newRows();
	Row AdjustProductColRow = null;
	
	private Label bidBPlineInfoLabel = new Label("Customer");
	private Listbox bidBPlineInfoField = new Listbox();
	int M_BIDline_ID=0;
	int customer_ID=0;
	
	private Label BatchAvalQtyLabel = new Label("Batch Avail Qty");
	private Label BatchAvalQtyField = new Label("");
	
	private Label birdPcLabel = new Label("No. of Total Birds");
	WNumberEditor birdPcField = new WNumberEditor("birdPcField", false, false, true, DisplayType.Integer, "");
	
	private Label weightLabel = new Label("Avg. Wt./Birds");
	WNumberEditor weightField = new WNumberEditor("weightField", false, false, true, DisplayType.Number, "");

	private Button addCageList = new Button("ADD");
	
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();
	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalbirdsPc = Env.ZERO;
	BigDecimal Totalweight = Env.ZERO;
	private Label TotalbirdLabel = new Label("");
	private Label TotalwgtLabel = new Label("");
	private Label TotalavgLabel = new Label("");
	private Label TotalLabel = new Label("Total");
	private Label TotalbirdsPc = new Label("");
	private Label Totalweightfield = new Label("");
	private Label Totalavgweightfield = new Label("");
	
	private Label vehNoLabel = new Label("Vehicle No");
	private Textbox vehNoField = new Textbox();

	private Label driverLabel = new Label("Driver Name");
	private Textbox driverField = new Textbox();

	private Label BiDLinerateLabel = new Label("BID Rate");
	//private Textbox BiDLinerateField = new Textbox();
	WNumberEditor BiDLinerateField = new WNumberEditor("BiDLinerateField", false, false, true, DisplayType.Number, "");
	
	private Label BiDQtyLabel = new Label("BID Qty");
	private Textbox BiDQtyField = new Textbox();
	
	private Label delvNoLabel = new Label("D.C. No.");
	private Textbox delvNoField = new Textbox();
	
	private Label WSLabel = new Label("Weightment Supervisor");
	//private Textbox WSField = new Textbox();
	
	private Button BatchCloseBtn = new Button("Batch Close");
	private Label cageNoLabel = new Label("No. of Total Cage");
	WNumberEditor cageNoField = new WNumberEditor("cageNoField", false, false, true, DisplayType.Integer, "");
	
	private Label netweightLabel = new Label("Birds Net Weight");
	WNumberEditor netweightField = new WNumberEditor("netweightField", false, false, true, DisplayType.Number, "");

	private Button bFile = new Button();
	private MAttachment m_attachment = null;
	
	private int meat_product_ID = 0;
	private int last_bird_ID = 0;
	
	private Label sorateLabel = new Label("Sales Rate");
	WNumberEditor sorateField = new WNumberEditor("sorate", false, false, true, DisplayType.Number, "");
	
	private Label payTypeLabel = new Label("Payment Type");
	private Listbox payTypeField =  new Listbox();
	
	private Label payRefLabel = new Label("Payment Reference");
	private Textbox payRefField = new Textbox();
	
	private Label nonBIDPhoneLabel = new Label("Mobile No.");
	private Textbox nonBIDPhoneField = new Textbox();
	
	private WSearchEditor weightSupField = null;
	int weightSup_ID = 0;
	
	private Label BIDpriceLabel = new Label("BID Approved Rate");
	WNumberEditor BIDpriceField = new WNumberEditor("BIDprice", false, false, true, DisplayType.Number, "");
	
	private Label discAmtLabel = new Label("Discount Rate");
	WNumberEditor discAmtField = new WNumberEditor("discAmt", false, false, true, DisplayType.Number, "");
	BigDecimal disAmt  = Env.ZERO;
	
	private Label manualMRLabel = new Label("MR No.");
	private Textbox manualMRField = new Textbox();
	
	private Label sopriceLabel = new Label("Sales Price");
	WNumberEditor sopriceField = new WNumberEditor("soprice", false, false, true, DisplayType.Number, "");
	
	//=============================@15May2024@ by ayesha
	private int CBF_DC_NO = 7777;
	//=============================
	//for sms @07jul2024
	BigDecimal IRDOCqty = Env.ZERO;	
	//=============================
	
	public WCBFDeliveryChallan() {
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
				//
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
			addBidLinePanel();
						
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	private void addBidLinePanel() {
		
		if (AdjustProductColRow != null) {
			AdjustProductColRow.getChildren().clear();
		}

		if (AdjustProductRows != null) {
			AdjustProductRows.getChildren().clear();
		}
		
		
		Caption title1 = new Caption("BiD Information");
		grpAdjustmentPanel.getChildren().clear();
		grpAdjustmentPanel.appendChild(title1);
		grpAdjustmentPanel.setStyle("height:30%; width:98%;  position:absolute; top:62%; overflow:auto;background:#F5F5F5");

		AdjustDataListPanel.setStyle("width:100%; height:100%;  overflow:auto");
		AdjustDataListPanel.appendChild(AdjustProductLayout);
		grpAdjustmentPanel.appendChild(AdjustDataListPanel);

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
	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID= Env.getAD_Client_ID(Env.getCtx());
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		
		bpartnerSearch1 = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch1.addValueChangeListener(this);
		
		
		String validationcode=" C_BPartner.isactive ='Y' and C_BPartner.C_BPartner_ID in ( "
				+ " select   he.c_bpartner_id  \n"
				+ "from\n"
				+ "	hr_employee he \n"
				+ "	join ad_org ao on(ao.ad_org_id = he.ad_org_id)\n"
				+ "where ao.name like '%CBF%' "
				+ ") ";
		MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893 /* C_bpartner.C_bpartner_ID*/,
					DisplayType.Search, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0 /* C_BPartner Customers */,
					false, "");
		weightSupField= new WSearchEditor("C_BPartner_ID", true, false, true,partnerL);
		weightSupField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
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
	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09 Organization
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		bpartnerLabel.setValue("Non-BID Customer");
		dateLabel.setText("Delivery Date");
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
		row1.setStyle("border-width:0.1px;background:#d7ecff");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setStyle("width:200px");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		locatorField.setStyle("width:200px");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(locatorField, "100%");
		
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
				
		row1.appendCellChild(farmerLabel, 1);
		row1.appendCellChild(bpartnerSearch1.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch1.getComponent(), "100%");
		
		//BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel,1);
		row1.appendCellChild(BatchField,2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(BatchField, "100%");
		
		row1.appendCellChild(BatchAvalQtyLabel,1);
		row1.appendCellChild(BatchAvalQtyField,2);
		
		row1.appendCellChild(delvNoLabel,1);
		row1.appendCellChild(delvNoField,2);
		ZKUpdateUtil.setWidth(delvNoField, "100%");
		delvNoLabel.setStyle("font-weight: bold; color: green;");
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
									
		row1.appendCellChild(bidInfoLabel,1);
		row1.appendCellChild(bidNoField,2);
		ZKUpdateUtil.setWidth(bidNoField, "100%");
		bidNoField.addEventListener(Events.ON_CHANGE, this);
				
		row1.appendCellChild(bidBPlineInfoLabel,1);
		KeyNamePair[] bidBPlineInfoKeyNamePair = getbidBPlineInfo(M_BID_ID);
		bidBPlineInfoField.setRows(1);
		bidBPlineInfoField.setMold("select");
		bidBPlineInfoField.setName("selectionLicator");
		
		for (int i = 0; i < bidBPlineInfoKeyNamePair.length; i++)
		{
			bidBPlineInfoField.appendItem(bidBPlineInfoKeyNamePair[i].getName(), bidBPlineInfoKeyNamePair[i]);
		}
		row1.appendCellChild(bidBPlineInfoField,2);
		bidBPlineInfoField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(bidBPlineInfoField, "100%");
		
		row1.appendCellChild(BiDLinerateLabel,1);
		row1.appendCellChild(BiDLinerateField.getComponent(),2);
		BiDLinerateField.setReadWrite(false);
		ZKUpdateUtil.setWidth(BiDLinerateField.getComponent(), "100%");
		
		row1.appendCellChild(BiDQtyLabel,1);
		row1.appendCellChild(BiDQtyField,2);
		BiDQtyField.setReadonly(true);
		ZKUpdateUtil.setWidth(BiDQtyField, "100%");
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
				
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
	
		row1.appendCellChild(nonBIDPhoneLabel, 1);
		row1.appendCellChild(nonBIDPhoneField, 2);
		ZKUpdateUtil.setWidth(nonBIDPhoneField, "100%");
					
		row1.appendCellChild(WSLabel, 1);
		row1.appendCellChild(weightSupField.getComponent(), 2);
		ZKUpdateUtil.setWidth(weightSupField.getComponent(), "100%");
		
		row1.appendCellChild(vehNoLabel, 1);
		row1.appendCellChild(vehNoField, 2);
		ZKUpdateUtil.setWidth(vehNoField, "100%");
			
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		row1.appendCellChild(driverLabel, 1);
		row1.appendCellChild(driverField, 2);
		ZKUpdateUtil.setWidth(driverField, "100%");
		
	
		
		row1.appendCellChild(payTypeLabel, 1);
		row1.appendCellChild(payTypeField, 2);
		ZKUpdateUtil.setWidth(payTypeField, "100%");
		
		payTypeField.setRows(1);
		payTypeField.setMold("select");
		KeyNamePair[] payTypeFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Bank"));
		list11.add(new KeyNamePair(2, "Mobile Banking"));
		list11.add(new KeyNamePair(3, "Agent Banking"));
		list11.add(new KeyNamePair(4, "Cash"));
		
		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
        list11.toArray(retValue11);
        payTypeFieldPair=retValue11;

		for (int i = 0; i < payTypeFieldPair.length; i++)
		{
			payTypeField.appendItem(payTypeFieldPair[i].getName(), payTypeFieldPair[i]);
		}
		payTypeField.addActionListener(this);
		payTypeField.setSelectedIndex(1);

		
		row1.appendCellChild(payRefLabel, 1);
		row1.appendCellChild(payRefField, 2);
		ZKUpdateUtil.setWidth(payRefField, "100%");
		payRefField.setMultiline(true);
		
		row1.appendCellChild(manualMRLabel, 1);
		row1.appendCellChild(manualMRField, 2);
		ZKUpdateUtil.setWidth(manualMRField, "100%");
		
						
		//=================================
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
		
		row1.appendCellChild(cageNoLabel, 1);
		cageNoLabel.setStyle("font-weight:bold; color: blue");
		row1.appendCellChild(cageNoField.getComponent(), 2);
		ZKUpdateUtil.setWidth(cageNoField.getComponent(), "100%");
				
		row1.appendCellChild(birdPcLabel, 1);
		birdPcLabel.setStyle("font-weight:bold; color: blue");
		row1.appendCellChild(birdPcField.getComponent(), 2);
		ZKUpdateUtil.setWidth(birdPcField.getComponent(), "100%");
		birdPcField.addValueChangeListener(this);
		
		row1.appendCellChild(netweightLabel, 1);
		netweightLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(netweightField.getComponent(), 2);
		ZKUpdateUtil.setWidth(netweightField.getComponent(), "100%");
		netweightField.addValueChangeListener(this);
						
		row1.appendCellChild(weightLabel, 1);
		weightLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(weightField.getComponent(), 2);
		ZKUpdateUtil.setWidth(weightField.getComponent(), "100%");
		weightField.setReadWrite(false);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		row1.appendCellChild(BIDpriceLabel, 1);
		BIDpriceLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(BIDpriceField.getComponent(), 2);
		ZKUpdateUtil.setWidth(BIDpriceField.getComponent(), "100%");
		BIDpriceField.setReadWrite(false);
		
		row1.appendCellChild(discAmtLabel,1);
		discAmtLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(discAmtField.getComponent(), 2);
		ZKUpdateUtil.setWidth(discAmtField.getComponent(), "100%");
		discAmtField.addValueChangeListener(this);
		
		row1.appendCellChild(sorateLabel, 1);
		sorateLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(sorateField.getComponent(), 2);
		ZKUpdateUtil.setWidth(sorateField.getComponent(), "100%");
		sorateField.setReadWrite(false);
	
		row1.appendCellChild(sopriceLabel, 1);
		sopriceLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(sopriceField.getComponent(), 2);
		ZKUpdateUtil.setWidth(sopriceField.getComponent(), "100%");
		sopriceField.setReadWrite(false);
			
		//row1.appendCellChild(new Label(), 3);
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
		//row1.appendCellChild(BatchCloseBtn, 3);
		BatchCloseBtn.setStyle("color: green; font-weight:bold; padding-left: 5%;  ");
		BatchCloseBtn.addActionListener(this);
		
		bFile.setLabel("Select File to Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold; color: green;");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 2);
		
		//@28April2024 by ayesha
		C_Activity_ID =0;
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("Activity");
		ZKUpdateUtil.setWidth(activityField, "100%");
		for (int i = 0; i < activityKeyNamePair.length; i++)
		{
			activityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
			if( C_Activity_ID <= 0 && activityKeyNamePair[i].getKey() > 1) {
				C_Activity_ID = activityKeyNamePair[i].getKey();
				activityField.setSelectedIndex(i);
			}
		}

		row1.appendCellChild(activityLabel.rightAlign(),1);
		row1.appendCellChild(activityField,1);
		activityField.addEventListener(Events.ON_SELECT, this);
		activityField.setEnabled(false);
		
		//end
		
		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		// desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:100%;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 6);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	/*
	 * @date 17 June 09
	 */

	private KeyNamePair[] getbidBPlineInfo(int M_Bid_ID) {
		
		AD_Client_ID= Env.getAD_Client_ID(Env.getCtx());
		String sql = 
				"SELECT  m_bidline_id,  bp.value||'_'|| bp.name " +
						" FROM m_bidline a"+
						" join c_bpartner bp on(a.c_bpartner_id=bp.c_bpartner_id)"+
						" WHERE  m_bid_id="+M_Bid_ID+" AND a.AD_Client_ID="+AD_Client_ID+""
						+ " and coalesce (rate,0) > 0 "
						//+ " and a.receivedate is not null "
						 +" Order by rate ";
		
		return DB.getKeyNamePairs (sql, true);		
	}
 
	private void createSelectionPanel1() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("Non-BID Customer");
		dateLabel.setText("Delivery Date");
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
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		// org
		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 1);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		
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

		// Locator
		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		locatorField.setStyle("width:200px");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField, 1);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);


		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
				
		row1.appendCellChild(farmerLabel, 1);
		row1.appendCellChild(bpartnerSearch1.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch1.getComponent(), "100%");
		
		//BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel,1);
		row1.appendCellChild(BatchField,2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(BatchField, "100%");
		
		row1.appendCellChild(BatchAvalQtyLabel,1);
		row1.appendCellChild(BatchAvalQtyField,2);
		
		row1.appendCellChild(delvNoLabel,1);
		row1.appendCellChild(delvNoField,2);
		ZKUpdateUtil.setWidth(delvNoField, "100%");
		delvNoLabel.setStyle("font-weight: bold; color: green;");
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
									
		row1.appendCellChild(bidInfoLabel,1);
		row1.appendCellChild(bidNoField,2);
		ZKUpdateUtil.setWidth(bidNoField, "100%");
		bidNoField.addEventListener(Events.ON_CHANGE, this);
				
		row1.appendCellChild(bidBPlineInfoLabel,1);
		KeyNamePair[] bidBPlineInfoKeyNamePair = getbidBPlineInfo(M_BID_ID);
		bidBPlineInfoField.setRows(1);
		bidBPlineInfoField.setMold("select");
		bidBPlineInfoField.setName("selectionLicator");
		
		for (int i = 0; i < bidBPlineInfoKeyNamePair.length; i++)
		{
			bidBPlineInfoField.appendItem(bidBPlineInfoKeyNamePair[i].getName(), bidBPlineInfoKeyNamePair[i]);
		}
		row1.appendCellChild(bidBPlineInfoField,2);
		bidBPlineInfoField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(bidBPlineInfoField, "100%");
		
		row1.appendCellChild(BiDLinerateLabel,1);
		row1.appendCellChild(BiDLinerateField.getComponent(),2);
		BiDLinerateField.setReadWrite(false);
		ZKUpdateUtil.setWidth(BiDLinerateField.getComponent(), "100%");
		
		row1.appendCellChild(BiDQtyLabel,1);
		row1.appendCellChild(BiDQtyField,2);
		BiDQtyField.setReadonly(true);
		ZKUpdateUtil.setWidth(BiDQtyField, "100%");
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
				
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
	
		row1.appendCellChild(nonBIDPhoneLabel, 1);
		row1.appendCellChild(nonBIDPhoneField, 2);
		ZKUpdateUtil.setWidth(nonBIDPhoneField, "100%");
					
		row1.appendCellChild(WSLabel, 1);
		row1.appendCellChild(weightSupField.getComponent(), 2);
		ZKUpdateUtil.setWidth(weightSupField.getComponent(), "100%");
		
		row1.appendCellChild(vehNoLabel, 1);
		row1.appendCellChild(vehNoField, 2);
		ZKUpdateUtil.setWidth(vehNoField, "100%");
			
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		row1.appendCellChild(driverLabel, 1);
		row1.appendCellChild(driverField, 2);
		ZKUpdateUtil.setWidth(driverField, "100%");
		
	
		
		row1.appendCellChild(payTypeLabel, 1);
		row1.appendCellChild(payTypeField, 2);
		ZKUpdateUtil.setWidth(payTypeField, "100%");
		
		payTypeField.setRows(1);
		payTypeField.setMold("select");
		KeyNamePair[] payTypeFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Bank"));
		list11.add(new KeyNamePair(2, "Mobile Banking"));
		list11.add(new KeyNamePair(3, "Agent Banking"));
		list11.add(new KeyNamePair(4, "Cash"));
		
		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
        list11.toArray(retValue11);
        payTypeFieldPair=retValue11;

		for (int i = 0; i < payTypeFieldPair.length; i++)
		{
			payTypeField.appendItem(payTypeFieldPair[i].getName(), payTypeFieldPair[i]);
		}
		payTypeField.addActionListener(this);
		payTypeField.setSelectedIndex(1);
		
		row1.appendCellChild(payRefLabel, 1);
		row1.appendCellChild(payRefField, 2);
		ZKUpdateUtil.setWidth(payRefField, "100%");
		payRefField.setMultiline(true);
		
		row1.appendCellChild(manualMRLabel, 1);
		row1.appendCellChild(manualMRField, 2);
		ZKUpdateUtil.setWidth(manualMRField, "100%");
		
						
		//=================================
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
		
		row1.appendCellChild(cageNoLabel, 1);
		cageNoLabel.setStyle("font-weight:bold; color: blue");
		row1.appendCellChild(cageNoField.getComponent(), 2);
		ZKUpdateUtil.setWidth(cageNoField.getComponent(), "100%");
				
		row1.appendCellChild(birdPcLabel, 1);
		birdPcLabel.setStyle("font-weight:bold; color: blue");
		row1.appendCellChild(birdPcField.getComponent(), 2);
		ZKUpdateUtil.setWidth(birdPcField.getComponent(), "100%");
		birdPcField.addValueChangeListener(this);
		
		row1.appendCellChild(netweightLabel, 1);
		netweightLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(netweightField.getComponent(), 2);
		ZKUpdateUtil.setWidth(netweightField.getComponent(), "100%");
		netweightField.addValueChangeListener(this);
						
		row1.appendCellChild(weightLabel, 1);
		weightLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(weightField.getComponent(), 2);
		ZKUpdateUtil.setWidth(weightField.getComponent(), "100%");
		weightField.setReadWrite(false);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		row1.appendCellChild(BIDpriceLabel, 1);
		BIDpriceLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(BIDpriceField.getComponent(), 2);
		ZKUpdateUtil.setWidth(BIDpriceField.getComponent(), "100%");
		BIDpriceField.setReadWrite(false);
		
		row1.appendCellChild(discAmtLabel,1);
		discAmtLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(discAmtField.getComponent(), 2);
		ZKUpdateUtil.setWidth(discAmtField.getComponent(), "100%");
		discAmtField.addValueChangeListener(this);
		
		row1.appendCellChild(sorateLabel, 1);
		sorateLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(sorateField.getComponent(), 2);
		ZKUpdateUtil.setWidth(sorateField.getComponent(), "100%");
		sorateField.setReadWrite(false);
	
		row1.appendCellChild(sopriceLabel, 1);
		sopriceLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(sopriceField.getComponent(), 2);
		ZKUpdateUtil.setWidth(sopriceField.getComponent(), "100%");
		sopriceField.setReadWrite(false);
			
		//row1.appendCellChild(new Label(), 3);
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
		
		//row1.appendCellChild(BatchCloseBtn, 3);
		BatchCloseBtn.setStyle("color: green; font-weight:bold; padding-left: 5%;  ");
		BatchCloseBtn.addActionListener(this);
		
		bFile.setLabel("Select File to Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold; color: green;");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 2);
		
		//@28April2024 by ayesha
		C_Activity_ID =0;
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("Activity");
		ZKUpdateUtil.setWidth(activityField, "100%");
		for (int i = 0; i < activityKeyNamePair.length; i++)
		{
			activityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
			if( C_Activity_ID <= 0 && activityKeyNamePair[i].getKey() > 1) {
				C_Activity_ID = activityKeyNamePair[i].getKey();
				activityField.setSelectedIndex(i);
			}
		}

		row1.appendCellChild(activityLabel.rightAlign(),1);
		row1.appendCellChild(activityField,1);
		activityField.addEventListener(Events.ON_SELECT, this);
		activityField.setEnabled(false);
		
		//end
		
		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		// desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:100%;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 6);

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
		bpartnerLabel.setValue("Non-BID Customer");
		dateLabel.setText("Delivery Date");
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
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		// org
		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 1);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		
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
		row1.appendCellChild(locatorField, 1);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);


		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
				
		row1.appendCellChild(farmerLabel, 1);
		row1.appendCellChild(bpartnerSearch1.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch1.getComponent(), "100%");
		
		//BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel,1);
		row1.appendCellChild(BatchField,2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(BatchField, "100%");
		
		row1.appendCellChild(BatchAvalQtyLabel,1);
		row1.appendCellChild(BatchAvalQtyField,2);
		
		row1.appendCellChild(delvNoLabel,1);
		row1.appendCellChild(delvNoField,2);
		ZKUpdateUtil.setWidth(delvNoField, "100%");
		delvNoLabel.setStyle("font-weight: bold; color: green;");
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
									
		row1.appendCellChild(bidInfoLabel,1);
		row1.appendCellChild(bidNoField,2);
		ZKUpdateUtil.setWidth(bidNoField, "100%");
		bidNoField.addEventListener(Events.ON_CHANGE, this);
				
		row1.appendCellChild(bidBPlineInfoLabel,1);
		KeyNamePair[] bidBPlineInfoKeyNamePair = getbidBPlineInfo(M_BID_ID);
		bidBPlineInfoField.setRows(1);
		bidBPlineInfoField.setMold("select");
		bidBPlineInfoField.setName("selectionLicator");
		
		for (int i = 0; i < bidBPlineInfoKeyNamePair.length; i++)
		{
			bidBPlineInfoField.appendItem(bidBPlineInfoKeyNamePair[i].getName(), bidBPlineInfoKeyNamePair[i]);
		}
		row1.appendCellChild(bidBPlineInfoField,2);
		bidBPlineInfoField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(bidBPlineInfoField, "100%");
		
		row1.appendCellChild(BiDLinerateLabel,1);
		row1.appendCellChild(BiDLinerateField.getComponent(),2);
		BiDLinerateField.setReadWrite(false);
		ZKUpdateUtil.setWidth(BiDLinerateField.getComponent(), "100%");
		
		row1.appendCellChild(BiDQtyLabel,1);
		row1.appendCellChild(BiDQtyField,2);
		BiDQtyField.setReadonly(true);
		ZKUpdateUtil.setWidth(BiDQtyField, "100%");
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
				
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
	
		row1.appendCellChild(nonBIDPhoneLabel, 1);
		row1.appendCellChild(nonBIDPhoneField, 2);
		ZKUpdateUtil.setWidth(nonBIDPhoneField, "100%");
					
		row1.appendCellChild(WSLabel, 1);
		row1.appendCellChild(weightSupField.getComponent(), 2);
		ZKUpdateUtil.setWidth(weightSupField.getComponent(), "100%");
		
		row1.appendCellChild(vehNoLabel, 1);
		row1.appendCellChild(vehNoField, 2);
		ZKUpdateUtil.setWidth(vehNoField, "100%");
			
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		row1.appendCellChild(driverLabel, 1);
		row1.appendCellChild(driverField, 2);
		ZKUpdateUtil.setWidth(driverField, "100%");
		
	
		
		row1.appendCellChild(payTypeLabel, 1);
		row1.appendCellChild(payTypeField, 2);
		ZKUpdateUtil.setWidth(payTypeField, "100%");
		
		payTypeField.setRows(1);
		payTypeField.setMold("select");
		KeyNamePair[] payTypeFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Bank"));
		list11.add(new KeyNamePair(2, "Mobile Banking"));
		list11.add(new KeyNamePair(3, "Agent Banking"));
		list11.add(new KeyNamePair(4, "Cash"));
		
		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
        list11.toArray(retValue11);
        payTypeFieldPair=retValue11;

		for (int i = 0; i < payTypeFieldPair.length; i++)
		{
			payTypeField.appendItem(payTypeFieldPair[i].getName(), payTypeFieldPair[i]);
		}
		payTypeField.addActionListener(this);
		payTypeField.setSelectedIndex(1);
		
		row1.appendCellChild(payRefLabel, 1);
		row1.appendCellChild(payRefField, 2);
		ZKUpdateUtil.setWidth(payRefField, "100%");
		payRefField.setMultiline(true);
		
		row1.appendCellChild(manualMRLabel, 1);
		row1.appendCellChild(manualMRField, 2);
		ZKUpdateUtil.setWidth(manualMRField, "100%");
		
						
		//=================================
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
		
		row1.appendCellChild(cageNoLabel, 1);
		cageNoLabel.setStyle("font-weight:bold; color: blue");
		row1.appendCellChild(cageNoField.getComponent(), 2);
		ZKUpdateUtil.setWidth(cageNoField.getComponent(), "100%");
				
		row1.appendCellChild(birdPcLabel, 1);
		birdPcLabel.setStyle("font-weight:bold; color: blue");
		row1.appendCellChild(birdPcField.getComponent(), 2);
		ZKUpdateUtil.setWidth(birdPcField.getComponent(), "100%");
		birdPcField.addValueChangeListener(this);
		
		row1.appendCellChild(netweightLabel, 1);
		netweightLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(netweightField.getComponent(), 2);
		ZKUpdateUtil.setWidth(netweightField.getComponent(), "100%");
		netweightField.addValueChangeListener(this);
						
		row1.appendCellChild(weightLabel, 1);
		weightLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(weightField.getComponent(), 2);
		ZKUpdateUtil.setWidth(weightField.getComponent(), "100%");
		weightField.setReadWrite(false);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#d7ecff");
		
		row1.appendCellChild(BIDpriceLabel, 1);
		BIDpriceLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(BIDpriceField.getComponent(), 2);
		ZKUpdateUtil.setWidth(BIDpriceField.getComponent(), "100%");
		BIDpriceField.setReadWrite(false);
		
		row1.appendCellChild(discAmtLabel,1);
		discAmtLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(discAmtField.getComponent(), 2);
		ZKUpdateUtil.setWidth(discAmtField.getComponent(), "100%");
		discAmtField.addValueChangeListener(this);
		
		row1.appendCellChild(sorateLabel, 1);
		sorateLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(sorateField.getComponent(), 2);
		ZKUpdateUtil.setWidth(sorateField.getComponent(), "100%");
		sorateField.setReadWrite(false);
	
		row1.appendCellChild(sopriceLabel, 1);
		sopriceLabel.setStyle("font-weight:bold;color: blue");
		row1.appendCellChild(sopriceField.getComponent(), 2);
		ZKUpdateUtil.setWidth(sopriceField.getComponent(), "100%");
		sopriceField.setReadWrite(false);
			
		//row1.appendCellChild(new Label(), 3);
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#f0f8ff");
		
		//row1.appendCellChild(BatchCloseBtn, 3);
		BatchCloseBtn.setStyle("color: green; font-weight:bold; padding-left: 5%;  ");
		BatchCloseBtn.addActionListener(this);
		
		bFile.setLabel("Select File to Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold; color: green;");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 2);
		
		//@28April2024 by ayesha
		C_Activity_ID =0;
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("Activity");
		ZKUpdateUtil.setWidth(activityField, "100%");
		for (int i = 0; i < activityKeyNamePair.length; i++)
		{
			activityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
			if( C_Activity_ID <= 0 && activityKeyNamePair[i].getKey() > 1) {
				C_Activity_ID = activityKeyNamePair[i].getKey();
				activityField.setSelectedIndex(i);
			}
		}

		row1.appendCellChild(activityLabel.rightAlign(),1);
		row1.appendCellChild(activityField,1);
		activityField.addEventListener(Events.ON_SELECT, this);
		activityField.setEnabled(false);
		
		//end

		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		// desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:100%;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 6);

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
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " 
				+ "WHERE  M_Warehouse_ID=" + wareHouseId
				+ " and value like '%FarmerStore%' "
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
				+ AD_Client_ID + " and name ='CBF' "
						+ " ORDER BY Value"; // 09 Oct 13 by shusmita

		return DB.getKeyNamePairs(sql, true);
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
					+ AD_Client_ID + " AND Name like 'KaziFarmsGroupSales'" + " order by Name" + "";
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
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int M_PriceList_ID =0;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer(" ");
		sql.append(" SELECT M_PriceList_ID,name  FROM  M_PriceList  " +
					" WHERE  isActive='Y' and name like 'KaziFarmsGroupSales' and AD_Client_ID="+AD_Client_ID
					+" ORDER BY M_PriceList_ID" );
		

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				M_PriceList_ID=rs.getInt(1);


			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return M_PriceList_ID;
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
		MBatchLineList.clear();
		m_attrList.clear();
		
		form.appendChild(grpSelectionPanel);
		//form.appendChild(grpSelectProd);
		//form.appendChild(grpAdjustmentPanel);
		//grpTotal.setStyle("height:8%;overflow:auto;left:0%;position:absolute;width:99%;top:85%;");
		//form.appendChild(grpTotal);
		form.appendChild(confirmPanel);
		form.appendChild(statusBar);
		form.setBorder("normal");

		Caption title = new Caption("Birds In Cage");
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
		
		//=================total panel 
		if(TotalRows !=null)
		{
			TotalRows.getChildren().clear();
		}
		if(TotalRow !=null)
		{
			TotalRow.getChildren().clear();
		}
		if(TotalListPanel !=null)
		{
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalRow.setStyle("border-width:0.1px;background:#f0f8ff");
		TotalLabel.setStyle("font-weight: bold");
		Label t = new Label("");
		
		t = new Label("No of Birds");
		TotalRow.appendCellChild(t.rightAlign(), 2);
		TotalRow.appendCellChild(TotalbirdsPc.rightAlign(), 1);

		t = new Label("Birds Net Weight");
		TotalRow.appendCellChild(t.rightAlign(), 2);
		TotalRow.appendCellChild(Totalweightfield.rightAlign(), 1);
		
		t = new Label("Avg. Wt/Birds");
		TotalRow.appendCellChild(t.rightAlign(), 2);
		TotalRow.appendCellChild(Totalavgweightfield.rightAlign(), 1);
		
		TotalbirdsPc.setStyle("font-weight: bold");
		Totalweightfield.setStyle("font-weight: bold");
		Totalavgweightfield.setStyle("font-weight: bold");
		
		TotalbirdsPc.setValue(""+totalbirdsPc.setScale(0,BigDecimal.ROUND_FLOOR));
		Totalweightfield.setValue(""+Totalweight);
		
		if(totalbirdsPc != null && totalbirdsPc.compareTo(Env.ZERO) == 1 
				&&  Totalweight != null && Totalweight.compareTo(Env.ZERO) == 1 ) {
			Totalavgweightfield.setValue(""+Totalweight.divide(totalbirdsPc,5,BigDecimal.ROUND_HALF_EVEN));
		}
		else {
			Totalavgweightfield.setValue(""+Env.ZERO);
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
		
		 totalbirdsPc = Env.ZERO;
		 Totalweight = Env.ZERO;
		
		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();
			productColRow.setStyle("border-width:0.1px;background:#f0f8ff");

			Label t = new Label("Select");
			productColRow.appendCellChild(t, 1);
			t.setStyle("font-weight:bold; color:blue;");
			
			t = new Label("Cage No.");
			productColRow.appendCellChild(t, 1);
			t.setStyle("font-weight:bold; color:blue;");
			
			t = new Label("Birds In Cage");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold; color:blue;");
			
			t = new Label("Load Wt.");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold; color:blue;");
			
			t = new Label("Delete");
			productColRow.appendCellChild(t, 1);
			t.setStyle("font-weight:bold; color:blue;");

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addDisplay(productLine, i);				
			}			
			log.fine("#" + productList.size());
		}
	} // addBOMLines

	private ArrayList getMeatfromBatch(int m_Batch_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append("select max(ln.M_Product_ID) , coalesce(sum(ln.QtyOnHand),0), max(ln.M_BatchLine_ID)" + 
				" from M_BatchLine ln " + 
				" join M_Batch b on(b.M_Batch_ID = ln.M_Batch_ID) " + 
				" where b.M_Batch_ID =  " + M_Batch_ID+" and b.AD_Client_ID = "+AD_Client_ID+ " and ln.MoveProductType = 'Meat' "+
				" group by ln.M_Product_ID " + 
				" having sum(ln.QtyOnHand) > 0 ");
		/*
		sql.append("select ln.M_Product_ID , coalesce(ln.QtyOnHand,0),ln.M_BatchLine_ID, ln.M_attributeSetInstance_ID" + 
				" from M_BatchLine ln " + 
				" join M_Batch b on(b.M_Batch_ID = ln.M_Batch_ID) " + 
				" where b.M_Batch_ID =  " + M_Batch_ID+" and b.AD_Client_ID = "+AD_Client_ID+ " and ln.MoveProductType = 'Meat' "+
				" and ln.QtyOnHand > 0 ");
		*/
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				//KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(rs.getInt(1)); // ===========line1[product key pair]
				line.add(rs.getString(2)); // ===========line2[available qty]
				line.add("0"); // ===========line3[reserved qty]
				line.add(rs.getInt(3)); // ===========line4[reserved qty]
				line.add("0"); // ===========line5[M_attributeSetInstance_ID] //line.add(rs.getInt(4)); // ===========line5[M_attributeSetInstance_ID]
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
		//KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = Integer.valueOf(productLine.get(1)+"").intValue(); //pp.getKey();
		MProduct product = new MProduct(Env.getCtx(), productId, null);
		availableQty = (String) productLine.get(3);
		reservedQty = (String) productLine.get(3);
		int M_BatchLine_ID = Integer.valueOf(productLine.get(4)+"").intValue();
		if (product == null)
			return;
		
		int attr_ID = Integer.valueOf(productLine.get(5)+"").intValue();
		addDisplay(product, availableQty, reservedQty, i,M_BatchLine_ID,attr_ID);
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

	private void addDisplay(Vector productLine, int i) {
			
		int sl = i+1;
		
		productRow = productRows.newRow();
	
		if (i % 2 == 0)
			productRow.setStyle("background-color:#FFE4E1");
		else
			productRow.setStyle("background-color:#FFEFD5");

		Checkbox cb = (Checkbox) productLine.get(0)   ;   
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);
		
		Label t = new Label(""+sl);
		productRow.appendCellChild(t, 1);
		
		WNumberEditor birdpcField = (WNumberEditor)productLine.get(1)   ;   
		productRow.appendCellChild(birdpcField.getComponent(),2);

		WNumberEditor weightField = (WNumberEditor)productLine.get(2)   ;   
		productRow.appendCellChild(weightField.getComponent(),2);
		
		Checkbox db = (Checkbox) productLine.get(3)   ;   
		productRow.appendCellChild(db, 1);
		
		totalbirdsPc= totalbirdsPc.add((BigDecimal)birdpcField.getValue());
		Totalweight= Totalweight.add((BigDecimal)weightField.getValue());
		
	} // addDisplay

	/**
	 * Add Line to Display
	 * 
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */

	private void addDisplay(MProduct product, String availableQty, String reservedQty, int i, int M_BatchLine_ID, int attr_ID) {
		
		
		productRow = productRows.newRow();
		/*
		 * if(i%2 == 0) productRow.setStyle("background-color:#FFE4E1"); else
		 * productRow.setStyle("background-color:#FFEFD5");
		 */
		// select
		boolean selected = true;
		// String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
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
		
		
		MAttributeSetInstance attributesetinstance = new MAttributeSetInstance(Env.getCtx(), attr_ID, get_TrxName());
		label = new Label(attributesetinstance.getDescription());
		//label.setTooltiptext(productName);
	//	productRow.appendCellChild(label, 1);
		m_attrList.add(attr_ID);
		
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
		salesQty.setEnabled(false);
		productRow.appendCellChild(salesQty, 1); // 02 Dec 13
		m_SalesQtyList.add(salesQty);

		MBatchLineList.add(M_BatchLine_ID);
		
		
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

		// ========== Added by Shusmita on 07-09-2015 for Chicken Parts sales order of
		// slaughtering org. Here the sales price will be currentcostprice + 15% of
		// currentcostprice

		MProductCategory pc = new MProductCategory(Env.getCtx(), product.getM_Product_Category_ID(), null);
		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);

		if (org.getName().contains("Slaughtering") && pc.getName().contains("Chicken Parts")) {
			BigDecimal price = getSlaughteringPlant_ProductPrice(M_Product_ID, AD_Org_ID);
			BigDecimal priceWithMarkUp = price.add((price.multiply(markupValueforchicken)));
			salesPrice.setValue(priceWithMarkUp);
			salesPrice.setReadWrite(false);
		}
		// Rifat added for Tray factory

		if (org.getName().contains("Tray") && pc.getName().contains("Egg Tray")) {
			BigDecimal price = getSlaughteringPlant_ProductPrice(M_Product_ID, AD_Org_ID);
			BigDecimal priceWithMarkUp = price.add((price.multiply(markupValuefortray)));
			salesPrice.setValue(priceWithMarkUp);
			salesPrice.setReadWrite(false);
		}

		// ============= End by Shusmita

		//// shusmita

		BigDecimal a = new BigDecimal(availableQty);
		if (a.signum() != 1) {
			cb.setEnabled(false);
			salesQty.setEnabled(false);
			// salesQty.setReadWrite(false);
			salesPrice.setReadWrite(false);
		} else {
			// 12 Oct 09
			Vector v = new Vector();
			BigDecimal sumQty = Env.ZERO;
			BigDecimal qty2 = new BigDecimal(availableQty);
			if (summaryMap.containsKey("" + M_Product_ID)) {
				v = (Vector) summaryMap.get("" + M_Product_ID);
				BigDecimal qty1 = Env.ZERO;
				qty1 = (BigDecimal) v.get(1);
				sumQty = qty1.add(qty2);
				v.set(1, sumQty);
			} else {
				sumQty = qty2;
				v.add(0, product.getValue());
				v.add(1, sumQty);
				summaryMap.put("" + M_Product_ID, v);
			}
		}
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

		if(source == productCategoryField) {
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
		else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());

		}

		else if(source == addCageList) {
			
			if(birdPcField.getValue() == null || weightField.getValue() == null) {				
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct entry to add");
				return;				
			}
			
			createlist();
			
			createMainPanel();
			enableOK();
			
			weightField.setValue(null);
						
		}
		else if(source == BatchCloseBtn) {
			
			
						
		}
		else if(source == bidNoField) {

			M_BID_ID = 0;
			
			String bidno = "" + bidNoField.getValue();

			if (bidno != null && !bidno.equals("null") && !bidno.isEmpty() && !bidno.isBlank()) {

				String sql = " ";
				
				if(bidno.equals(""+CBF_DC_NO)) {
					sql = " select m_bid_ID  , coalesce(approvedrate,0)  "
							+ " from m_bid where value ='" + bidno + "' " //and ad_org_ID =  "+AD_Org_ID
							+ " and isactive ='Y' "
							+ " and processed ='Y' ";
				}else {
					sql = " select m_bid_ID  , coalesce(approvedrate,0)  "
							+ " from m_bid where value ='" + bidno + "' and ad_org_ID =  "+AD_Org_ID
							+ " and isactive ='Y' "
							+ " and processed ='Y' ";
				}
				
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try {
					pstmt = DB.prepareStatement(sql, get_TrxName());
					rs = pstmt.executeQuery();
					while (rs.next()) {
						M_BID_ID = rs.getInt(1);
						
						BigDecimal approvedrate = rs.getBigDecimal(2);
						BIDpriceField.setValue(""+approvedrate);
						sorateField.setValue(""+approvedrate);
						
						discAmtField.setValue(""+Env.ZERO);
						 
						updateprice();
					}
				} // try
				catch (SQLException ex) {
					throw new DBException(ex);
				} finally {
					DB.close(rs, pstmt);
					rs = null;
					pstmt = null;
				}
				
				//update farmer
				if(bidno.equals(""+CBF_DC_NO)) {
					bpartnerSearch.setValue(""+m_farmer_ID);
					m_C_BPartner_ID = m_farmer_ID;
				}
				
			} else {
				bidNoField.setValue("");
				BIDpriceField.setValue(""+Env.ZERO);
				sorateField.setValue(""+Env.ZERO);				
				discAmtField.setValue(""+Env.ZERO);
				sopriceField.setValue(""+Env.ZERO);
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct BID no");
				return;
			}
			
			if(M_BID_ID <= 0) {
				bidNoField.setValue("");
				BIDpriceField.setValue(""+Env.ZERO);
				sorateField.setValue(""+Env.ZERO);				
				discAmtField.setValue(""+Env.ZERO);
				sopriceField.setValue(""+Env.ZERO);
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct BID no");
				return;
			}
			
			int M_BIDline_ID=0;
			int customer_ID=0;
			bidBPlineInfoField.removeAllItems();
			KeyNamePair[] bidBPlineInfoKeyNamePair = getbidBPlineInfo(M_BID_ID);
			for (int i = 0; i < bidBPlineInfoKeyNamePair.length; i++)
			{
				bidBPlineInfoField.appendItem(bidBPlineInfoKeyNamePair[i].getName(), bidBPlineInfoKeyNamePair[i]);
			}			
		}
		else if(source == bidBPlineInfoField) {
			M_BIDline_ID = 0;
			ListItem listitemLocator = bidBPlineInfoField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_BIDline_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
			
			customer_ID=0;
			if(M_BIDline_ID > 0) {
				X_M_BIDLine bidln = new X_M_BIDLine(Env.getCtx(), M_BIDline_ID, null);
				customer_ID= bidln.getC_BPartner_ID();
				
				if(bidln.getNegotiatePrice().compareTo(Env.ZERO) == 1) {
					BiDLinerateField.setValue(""+bidln.getNegotiatePrice());
					//sopriceField.setValue(""+bidln.getNegotiatePrice());
				}else {
					BiDLinerateField.setValue(""+bidln.getRate());
					//sopriceField.setValue(""+bidln.getRate());
				}								
				BiDQtyField.setValue(""+bidln.getQty());
			}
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
				//createMainPanel();
				//enableOK();
			}
			
			//createMainPanel();
			//enableOK();
		}
		//=========================
		else if (source == BatchField)
		{
			M_Batch_ID=0;
			ListItem listitemBatch = BatchField.getSelectedItem();
			KeyNamePair BatchFieldKeyNamePair = null;
			Object BatchFieldvalue=null;
			
			if (listitemBatch != null)
			{
				BatchFieldKeyNamePair = (KeyNamePair)listitemBatch.getValue();
				BatchFieldvalue= BatchFieldKeyNamePair.getKey();
				M_Batch_ID=Integer.valueOf(BatchFieldvalue+"").intValue();
				
			}
			
			BatchAvalQtyField.setValue(""+Env.ZERO);		
			
			if(M_Batch_ID > 0) {
				
				X_M_BatchLine bln = new X_M_BatchLine(Env.getCtx(), M_Batch_ID, get_TrxName());

				BigDecimal avalQtyNow = getAvailableProductsFromBatch(AD_Org_ID, M_Locator_ID,M_Batch_ID);
				
				BigDecimal challanQty  = getChallanQtyFromBatch(AD_Org_ID, M_Locator_ID,M_Batch_ID);				
				avalQtyNow=avalQtyNow.subtract(challanQty);
				
				BatchAvalQtyField.setValue(""+avalQtyNow.setScale(0,BigDecimal.ROUND_HALF_UP));			
			}
				
			//==moveData
			/*
			 * if(M_Batch_ID>0) {
			 * 
			 * //BatchFeedList.clear(); //BatchFeedList = getBatchdata(M_Batch_ID);
			 * createMainPanel(); enableOK(); }
			 */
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
					M_Locator_ID=0;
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
			
			ischeck();
						
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			/*
			 * if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			 * createMainPanel(); enableOK(); }
			 */}
	} // actionPerformed

	private void updateprice() {
		 
		BigDecimal totalweight = Env.ZERO;
		BigDecimal salesRate = Env.ZERO;
		BigDecimal disAmt  = Env.ZERO;
		
		if(netweightField.getValue() != null) {
			totalweight = (BigDecimal) netweightField.getValue();
		}
		if(sorateField.getValue() != null) {
			salesRate = (BigDecimal) sorateField.getValue();
		}
		
		BigDecimal salesprice  = totalweight.multiply(salesRate).setScale(2,BigDecimal.ROUND_HALF_EVEN);
		sopriceField.setValue(""+salesprice);		
		
	}

	private void ischeck() {
		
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
			
			String dcNo = delvNoField.getValue();
			
			if(dcNo == null || dcNo.isEmpty())
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select D.C. No.");
				isEntered = false;// 29 July 09
				return;
			}
			
			int dcintformat = 0;
			try 
		    {
				dcintformat = Integer.valueOf(dcNo).intValue();
		    } 
		    catch (Exception ex) 
		    {
		    	FDialog.error(m_WindowNo, form, "FillMandatory", "Enter correct D.C. No.\n"
						+ " (D.C. No. should be one with six numerical digits)"
						+ "");
				isEntered = false; 
				return;
		    }
			
			if(dcNo.length() != 6) {				
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter correct D.C. No.\n"
						+ " (D.C. No. should be one with six numerical digits)"
						+ "");
				
				isEntered = false;// 29 July 09
				return;
			}
		     
			
			String sql = " Select M_batchLine_ID from M_batchLine where lower(referenceno) = '"+dcNo.toLowerCase()+"' and isactive ='Y' ";
			int rec_ID = DB.getSQLValue(null, sql);
			
			if(rec_ID > 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "D.C. No. already used.");
				isEntered = false;// 29 July 09
				return;
			}
			
			
			
			MBPartner mBPartner = null;
			
			if(m_C_BPartner_ID <= 0) {
				
				if(customer_ID <=0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Customer/Enter Non-BID Customer to whom you want to sell.");
					isEntered = false; 
					return;
				}
				
				String bidNo = bidNoField.getValue();
				
				if(bidNo == null || bidNo.isEmpty())
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select BID Info");
					isEntered = false;// 29 July 09
					return;
				}
				
				if(M_BID_ID <=  0)
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select BID Info");
					isEntered = false;// 29 July 09
					return;
				}
				
				//@08oct2023@
				if(customer_ID > 0) {
				mBPartner = new MBPartner(ctx, customer_ID, null);
				
				if(mBPartner.getName().toLowerCase().contains("sundrysales")) {
					String mobileNo = nonBIDPhoneField.getValue();
					if(mobileNo == null || mobileNo.isEmpty() || mobileNo.equals("null") ) {
						FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Mobile No. for Customer .");
						isEntered = false;// 29 July 09
						return;					
					}
					
					mobileNo=mobileNo.replace(" ", "");
					
					Boolean isNumber = isNumeric(mobileNo.trim());
					
					if (!isNumber)  {
						
						FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Mobile No. for Customer . "
				    			+ " \n(Mobile No. should be one with 11 numerical digits)"
								+ "");
						isEntered = false; 
						return;
					}
													
					if(mobileNo.length() != 11) {				
						FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Mobile No. for Customer . "
								+ "\n (Mobile No. should be one with 11 numerical digits)"
								+ "");
						
						isEntered = false;// 29 July 09
						return;
					}					
				}
				}
				
			}else {
				if(customer_ID > 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Customer or Non-BID Customer "
							+ "to whom you want to sell.");
					isEntered = false; 
					return;
				}
				
				String mobileNo = nonBIDPhoneField.getValue();
				if(mobileNo == null || mobileNo.isEmpty() || mobileNo.equals("null") ) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Mobile No. for Non-BID Customer .");
					isEntered = false;// 29 July 09
					return;					
				}
				
				mobileNo=mobileNo.replace(" ", "");
				
				Boolean isNumber = isNumeric(mobileNo.trim());
				
				if (!isNumber)  {
					
					FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Mobile No. for Non-BID Customer . "
			    			+ " \n(Mobile No. should be one with 11 numerical digits)"
							+ "");
					isEntered = false; 
					return;
				}
												
				if(mobileNo.length() != 11) {				
					FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Mobile No. for Non-BID Customer . "
							+ "\n (Mobile No. should be one with 11 numerical digits)"
							+ "");
					
					isEntered = false;// 29 July 09
					return;
				}												
			}
			
			if(customer_ID > 0) {
				
				if(m_C_BPartner_ID > 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Customer or Non-BID Customer "
							+ "to whom you want to sell.");
					isEntered = false; 
					return;
				}
			}
			
			if (m_C_BPartner_ID != 0) {
				mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			
			if(customer_ID > 0) {
				mBPartner = new MBPartner(ctx, customer_ID, null);
			}

			// =====================Ayesha for pricelist==========
			boolean inter = true;
			int bp_Org_ID = mBPartner.getAD_OrgBP_ID_Int();
			if (bp_Org_ID > 0) {

				boolean intra = calculateIntercompany(AD_Org_ID, bp_Org_ID);
				if (intra) {
					FDialog.error(m_WindowNo, form, "Error", "Business Partner cannot be intra.");
					isEntered = false;
					inter = false;
					return;
				}
			} 
			
			if(m_farmer_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Farmer ");
				isEntered = false; 
				return;
			}
			
			if(m_farmer_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Farmer ");
				isEntered = false; 
				return;
			}
			
			int AD_Org_ID = 0;
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			if (orgFieldvalue != null) {
				AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
			} else {
			}
			int cbp_Org_ID = getbranch(m_farmer_ID);
			
			if(AD_Org_ID != cbp_Org_ID) {
				FDialog.error(m_WindowNo, form, "Error", "Org not matched for selected bp");
				isEntered = false;// 29 July 09
				return;
			}
			
			if(M_Batch_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Batch ");
				isEntered = false; 
				return;
			}
			
			//String wsname = WSField.getValue();
			//if(wsname == null || wsname.isEmpty())
			
			//weightSup_ID = Integer.valueOf(""+weightSupField.getValue()).intValue();
			if(weightSup_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Weightment Supervisor");
				isEntered = false;// 29 July 09
				return;
			}
			
			String vehNo  =  vehNoField.getValue();
			if(vehNo == null || vehNo.isEmpty())
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Vehicle No");
				isEntered = false;// 29 July 09
				return;
			}
			
			String driverName  =  driverField.getValue();
			if(driverName == null || driverName.isEmpty())
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Driver Name");
				isEntered = false;// 29 July 09
				return;
			}	
			
			int paytype_ID =0;
			ListItem listitemLocator = payTypeField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				paytype_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
			
			if(paytype_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Payment Type");
				isEntered = false;// 29 July 09
				return;
			}
			
			
			if(paytype_ID == 4) {
				
				String mrno = ""+manualMRField.getValue();
				if(mrno == null || mrno.isEmpty())
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Enter MR No.");
					isEntered = false;// 29 July 09
					return;
				}				
			}
			
			String payref  =  payRefField.getValue();
			if(payref == null || payref.isEmpty())
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Payment Reference");
				isEntered = false;// 29 July 09
				return;
			}	
					
			BigDecimal totalcageNo = (BigDecimal) cageNoField.getValue();
			if(totalcageNo == null || totalcageNo.compareTo(Env.ZERO) <= 0) {						
				FDialog.error(m_WindowNo, form, "Error", "Please enter No. of Total Cage");
				isEntered = false;// 29 July 09
				return;
			}
			
			BigDecimal totalbirdNo = (BigDecimal) birdPcField.getValue();
			if(totalbirdNo == null || totalbirdNo.compareTo(Env.ZERO) <= 0) {						
				FDialog.error(m_WindowNo, form, "Error", "Please enter No. of Total Birds");
				isEntered = false;// 29 July 09
				return;
			}
			
			try {
				if (!isIntegerValue(totalbirdNo)) {
					FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Convert Qty.");
					isEntered = false;// 29 July 09
					return;
				}
			} catch (Exception e1) {
				// NumberFormatException
				System.out.println("Exception:" + e1.getMessage());
				FDialog.error(m_WindowNo, form, "Error", "Give correct No. of Total Birds");
				isEntered = false;// 29 July 09
				return;
			}
			
			BigDecimal avalQtyNow = getAvailableProductsFromBatch(AD_Org_ID, M_Locator_ID,M_Batch_ID);
			BigDecimal challanQty  = getChallanQtyFromBatch(AD_Org_ID, M_Locator_ID,M_Batch_ID);				
			avalQtyNow=avalQtyNow.subtract(challanQty);
			
			if(avalQtyNow == null || avalQtyNow.compareTo(Env.ZERO) <= 0) {						
				FDialog.error(m_WindowNo, form, "Error", "Birds not found in selected batch");
				isEntered = false;// 29 July 09
				return;
			}
			
			if(totalbirdNo.compareTo(avalQtyNow) == 1) {						
				FDialog.error(m_WindowNo, form, "Error", "Birds not found in selected batch");
				isEntered = false;// 29 July 09
				return;
			}
			
			
			BigDecimal avgWt_birds = (BigDecimal) weightField.getValue();
			if(avgWt_birds == null || avgWt_birds.compareTo(Env.ZERO) <= 0) {						
				FDialog.error(m_WindowNo, form, "Error", "Please enter Avg. Wt./Birds	");
				isEntered = false;// 29 July 09
				return;
			}
				
			BigDecimal netweight = (BigDecimal) netweightField.getValue();
			if(netweight == null || netweight.compareTo(Env.ZERO) <= 0) {						
				FDialog.error(m_WindowNo, form, "Error", "Please enter Birds Net Weight		");
				isEntered = false;// 29 July 09
				return;
			}
			
			//======decimal place checking 08feb2024
			int totalDecplace = findDecimalPlace(netweight.toString());
			if(totalDecplace > 8) {
				FDialog.error(m_WindowNo, form, "Error", "Please enter correct Birds Net Weight. Check decimal places.");
				isEntered = false;// 29 July 09
				return;
			}
			//end
			
			BigDecimal salesPrice = (BigDecimal) sorateField.getValue();
			if(salesPrice == null || salesPrice.compareTo(Env.ZERO) <= 0) {						
				FDialog.error(m_WindowNo, form, "Error", "Sales rate not found");
				isEntered = false;// 29 July 09
				return;
			}
			
			meat_product_ID =0;
			
			sql =" select coalesce(last_producedproduct_id,0) from M_BatchLine"
					+ "  where"
					+ "   M_Batch_ID = "+M_Batch_ID
					+"  and moveproducttype='Bird' "
					+ " ";
			
			int M_product_ID  = DB.getSQLValue(null, sql);
			last_bird_ID = M_product_ID;
			MProduct product = new MProduct(Env.getCtx(), M_product_ID, null); 
			String productName = product.getValue();
			
			String subStr1 = "", subStr2 = "", subStr3 = "";
			String paddingString = "";
			String newName = "";
			try {
				
				subStr1 = productName.substring(0, 3);
				subStr2 = productName.substring(3, 6);
				
				paddingString = "444";
				newName = subStr1 + paddingString + subStr3;
				
			} catch (Exception e1) {
				e1.printStackTrace();
			}
			
			MProduct[] productList = MProduct.get(Env.getCtx(), "value='" + newName + "'", null);
			MProduct mProduct = null;
			if (productList != null && productList.length > 0) {
				mProduct = productList[0];
				
			} else {
				System.out.println("productList is null No Meat Product Found for :" + productName);
				
				FDialog.error(m_WindowNo, form, "Error", "productList is null No Meat Product Found for :"+ productName);
				isEntered = false;// 29 July 09
				return;
			}
			
			meat_product_ID = mProduct.get_ID();
			
			if(meat_product_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "productList is null No Meat Product Found for :"+ productName);
				isEntered = false;// 29 July 09
				return;				
			}
			
			/*
			C_Activity_ID =0;
			
			sql = "" + "	SELECT C_Activity_ID,Value  FROM  C_Activity   "
					+ "	WHERE isActive='Y' AND  AD_Client_ID=" + AD_Client_ID 
					+ " and name ='CBF' "
					+ " ORDER BY Value";  

			C_Activity_ID = DB.getSQLValue(null, sql);
			*/
			
			if(C_Activity_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "CBF activity not Found.");
				isEntered = false;// 29 July 09
				return;				
			}
			
			String givenMovementList_msg = "<b><font size=1>Confirm Delivery Challan.</font></b>"
					+ " <br><br> <b><font size=1>Customer: "+mBPartner.getName()+"</font></b> "
					+ " <br> <b><font size=1>Product : "+mProduct.getValue()+"_"+mProduct.getName()+"</font></b><br> "
					+ " ";
			
			givenMovementList_msg = givenMovementList_msg + "<br>" 
					+ "<table border='1'>" 
					+ "<tr BGCOLOR='#C0C0C0'>"
					+ "<td><font size=1>No. of Total Cage</font></td>"
					+ "<td><font size=1>No. of Total Birds	</font></td>"
					+ "<td><font size=1>Avg. Wt./Birds	</font></td>" 
					+ "<td><font size=1>Birds Net Weight	</font></td>" 
					+ "</tr>";
			
			givenMovementList_msg = givenMovementList_msg 
					+ "<tr BGCOLOR='#C0C0C0'>"
					+ "<td><font size=-2>"+totalcageNo+"</font></td>"
					+ "<td><font size=-2>"+totalbirdNo.setScale(0,BigDecimal.ROUND_FLOOR)+"</font></td>"
					+ "<td><font size=-2>"+avgWt_birds+"</font></td>" 
					+ "<td><font size=-2>"+netweight+"</font></td>" 
					+ "</tr>";

			
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09
					

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							if (!isSave) {
								try {
									cmd_save();
								} catch (Exception e) {
									e.printStackTrace();
								}
							} else {
								System.out.println("Record Already Saved. isEntered::" + isEntered);
								info = "Record Already Saved.";
								FDialog.info(m_WindowNo, form, info);
							} // if(!isSave) else end
							isEntered = false;

						} else {

							isEntered = false;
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
									
									try {
										FDialog.ask(m_WindowNo, form, info, new Callback<Boolean>() {

											@Override
											public void onCallback(Boolean result) {
												if (result) {
													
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
		}
		
		
	}

	

	private void createlist() {
				
		Vector line = new Vector();
		
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		
		WNumberEditor birdPclineField = new WNumberEditor("birdPclineField", false, false, true, DisplayType.Integer, "");
		birdPclineField.setValue(birdPcField.getValue());

		WNumberEditor weightlineField = new WNumberEditor("weightlineField", false, false, true, DisplayType.Number, "");
		weightlineField.setValue(weightField.getValue());
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
		
		line.add(cb);
		line.add(birdPclineField);
		line.add(weightlineField);
		line.add(db);
		
		productList.add(line);
					
	}

	private BigDecimal getAvailableProductsFromBatch(int aD_Org_ID2, int m_Locator_ID2, int m_Batch_ID) {
		
		BigDecimal qty = Env.ZERO;
		
		String sql = "	SELECT  coalesce(s.qtyonhand,0) AS qtyonhand "
				+ " FROM  M_Batch batch  " 
				+ "	join M_BatchLine s on(s.M_Batch_ID = batch.M_Batch_ID) "
				+ "	JOIN M_Product p ON (s.Last_producedproduct_ID=p.M_Product_ID) "
				+ "  where s.moveproducttype='Bird' " + " AND s.AD_Client_ID = " + AD_Client_ID
				+ "	AND s.M_Batch_ID = " + m_Batch_ID;
				
		PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
               if(rs.getBigDecimal(1) != null) {
            	   qty= rs.getBigDecimal(1);
               }
            	
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        }
		
		return  qty;	
	}
	
	private BigDecimal getChallanQtyFromBatch(int aD_Org_ID2, int m_Locator_ID2, int m_Batch_ID) {
		
		BigDecimal qty = Env.ZERO;
		
		String sql = "	SELECT  coalesce(sum(s.movementqty),0) AS movementqty "
				+ " FROM  M_Batch batch  " 
				+ "	join M_BatchLine s on(s.M_Batch_ID = batch.M_Batch_ID) "
				//+ "	JOIN M_Product p ON (s.Last_producedproduct_ID=p.M_Product_ID) "
				+ "  where s.moveproducttype='Challan' and  s.isactive ='Y' " + " AND s.AD_Client_ID = " + AD_Client_ID
				+"  and "
				+ " ( s.c_order_ID not in ( select distinct c_order_ID from m_inout where docstatus in ('CO','CL' ) and c_order_ID>0 ) "
				+ " or ( ( s.c_order_ID<=0 or s.c_order_ID is null )  and s.processed='N'  ) ) " //for Trading @09jul2023
				+ "	AND s.M_Batch_ID = " + m_Batch_ID;
				
		PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
               if(rs.getBigDecimal(1) != null) {
            	   qty= rs.getBigDecimal(1);
               }
            	
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        }
		
		return  qty;	
	}

	private BigDecimal getCost(int m_Product_ID) {
		BigDecimal unitprice = Env.ZERO;
		// Getting the IC Transfer Pricelist price for the produced product
		BigDecimal list_price = Env.ZERO;
		BigDecimal limit_price = Env.ZERO;
		StringBuffer sql = new StringBuffer("");

		sql.append("select currentcostprice from m_cost price  " + " where price.m_product_id=" + m_Product_ID
				+ " and price.AD_Org_ID = " + AD_Org_ID + " AND price.m_costelement_ID = 1000001 ");

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				list_price = rs.getBigDecimal(1);
				unitprice = list_price;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return unitprice;

	}

	private BigDecimal getICCost(int m_Product_ID) {
		BigDecimal unitprice = Env.ZERO;
		// Getting the IC Transfer Pricelist price for the produced product
		BigDecimal list_price = Env.ZERO;
		BigDecimal limit_price = Env.ZERO;
		StringBuffer sql = new StringBuffer("");

		sql.append("select pricelist from m_productprice price  "
				+ "join m_product mp on(mp.m_product_id=price.m_product_id) "
				+ "join m_pricelist_version plv on(price.m_pricelist_version_id=plv.m_pricelist_version_id) "
				+ "join m_pricelist pl on(pl.m_pricelist_id=plv.m_pricelist_id) " + " where mp.m_product_id="
				+ m_Product_ID + " and pl.Name='IC Transfer - Commercial Rate' ");

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				list_price = rs.getBigDecimal(1);
				unitprice = list_price;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return unitprice;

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
				
			}
		}
		
		for (int i = 0; i < m_selectionList.size(); i++) {
			
			Vector productLine = (Vector) productList.get(i);
			Checkbox db = (Checkbox) productLine.get(3)   ;  
			
			int sl = i+1;
			String msg =" Do you want to delete Cage No- "+sl+" ?";
			
			if(db ==source) {
				int loc=i;
				try {
					FDialog.ask(m_WindowNo, form,"",msg, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									productList.remove(loc);
									createMainPanel();
									enableOK();
									
								}
								else{
									return;
								}
						}
					});
				} 
				catch (Exception e) {
				}
				
				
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


		String dcNo = delvNoField.getValue();
		
		if(dcNo == null || dcNo.isEmpty())
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select D.C. No.");
			isEntered = false;// 29 July 09
			return;
		}
		
		String sql = " Select M_batchLine_ID from M_batchLine where lower(referenceno) = '"+dcNo.toLowerCase()+"' and isactive ='Y' ";
		int rec_ID = DB.getSQLValue(null, sql);
		
		if(rec_ID > 0)
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "D.C. No. already used.");
			isEntered = false;// 29 July 09
			return;
		}
		
		
		MBPartner mBPartner = null;
		
		if(m_C_BPartner_ID <= 0) {
			
			if(customer_ID <=0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Customer/Enter Non-BID Customer to whom you want to sell.");
				isEntered = false; 
				return;
			}
			
			String bidNo = bidNoField.getValue();
			
			if(bidNo == null || bidNo.isEmpty())
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select BID Info");
				isEntered = false;// 29 July 09
				return;
			}
			
			if(M_BID_ID <=  0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select BID Info");
				isEntered = false;// 29 July 09
				return;
			}
			
		}else {
			if(customer_ID > 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Customer or Non-BID Customer "
						+ "to whom you want to sell.");
				isEntered = false; 
				return;
			}
		}
		
		if(customer_ID > 0) {
			
			if(m_C_BPartner_ID > 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Customer or Non-BID Customer "
						+ "to whom you want to sell.");
				isEntered = false; 
				return;
			}
		}
		
		if (m_C_BPartner_ID != 0) {
			mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
		}
		
		if(customer_ID > 0) {
			mBPartner = new MBPartner(ctx, customer_ID, null);
		}

		// =====================Ayesha for pricelist==========
		boolean inter = true;
		int bp_Org_ID = mBPartner.getAD_OrgBP_ID_Int();
		if (bp_Org_ID > 0) {

			boolean intra = calculateIntercompany(AD_Org_ID, bp_Org_ID);
			if (intra) {
				FDialog.error(m_WindowNo, form, "Error", "Business Partner cannot be intra.");
				isEntered = false;
				inter = false;
				return;
			}
		} 
		
		if(m_farmer_ID <= 0) {
			FDialog.error(m_WindowNo, form, "FillMandatory", "select Farmer ");
			isEntered = false; 
			return;
		}
		
		if(m_farmer_ID <= 0) {
			FDialog.error(m_WindowNo, form, "FillMandatory", "select Farmer ");
			isEntered = false; 
			return;
		}
		
		if(M_Batch_ID <= 0) {
			FDialog.error(m_WindowNo, form, "FillMandatory", "select Batch ");
			isEntered = false; 
			return;
		}
		
		//String wsname = WSField.getValue();
		//if(wsname == null || wsname.isEmpty())
		weightSup_ID = Integer.valueOf(""+weightSupField.getValue()).intValue();
		if(weightSup_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Weightment Supervisor");
			isEntered = false;// 29 July 09
			return;
		}
		
		String vehNo  =  vehNoField.getValue();
		if(vehNo == null || vehNo.isEmpty())
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Vehicle No");
			isEntered = false;// 29 July 09
			return;
		}
		
		String driverName  =  driverField.getValue();
		if(driverName == null || driverName.isEmpty())
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Driver Name");
			isEntered = false;// 29 July 09
			return;
		}		
		
		int paytype_ID =0;
		ListItem listitemLocator = payTypeField.getSelectedItem();
		locatorFieldvalue = null;
		locatorFieldKeyNamePair = null;
		if (listitemLocator != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
			paytype_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
		}
		String mrno = "";
		if(paytype_ID == 4) {
			
			mrno = ""+manualMRField.getValue();
			if(mrno == null || mrno.isEmpty())
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter MR No.");
				isEntered = false;// 29 July 09
				return;
			}				
		}
		
		BigDecimal totalcageNo = (BigDecimal) cageNoField.getValue();
		if(totalcageNo == null || totalcageNo.compareTo(Env.ZERO) <= 0) {						
			FDialog.error(m_WindowNo, form, "Error", "Please enter No. of Total Cage");
			isEntered = false;// 29 July 09
			return;
		}
		
		BigDecimal totalbirdNo = (BigDecimal) birdPcField.getValue();
		if(totalbirdNo == null || totalbirdNo.compareTo(Env.ZERO) <= 0) {						
			FDialog.error(m_WindowNo, form, "Error", "Please enter No. of Total Birds");
			isEntered = false;// 29 July 09
			return;
		}
		
		BigDecimal avalQtyNow = getAvailableProductsFromBatch(AD_Org_ID, M_Locator_ID,M_Batch_ID);
		BigDecimal challanQty  = getChallanQtyFromBatch(AD_Org_ID, M_Locator_ID,M_Batch_ID);				
		avalQtyNow=avalQtyNow.subtract(challanQty);
		
		if(avalQtyNow == null || avalQtyNow.compareTo(Env.ZERO) <= 0) {						
			FDialog.error(m_WindowNo, form, "Error", "Birds not found in selected batch");
			isEntered = false;// 29 July 09
			return;
		}
		
		if(totalbirdNo.compareTo(avalQtyNow) == 1) {						
			FDialog.error(m_WindowNo, form, "Error", "Birds not found in selected batch");
			isEntered = false;// 29 July 09
			return;
		}
		
		BigDecimal avgWt_birds = (BigDecimal) weightField.getValue();
		if(avgWt_birds == null || avgWt_birds.compareTo(Env.ZERO) <= 0) {						
			FDialog.error(m_WindowNo, form, "Error", "Please enter Avg. Wt./Birds	");
			isEntered = false;// 29 July 09
			return;
		}
			
		BigDecimal netweight = (BigDecimal) netweightField.getValue();
		if(netweight == null || netweight.compareTo(Env.ZERO) <= 0) {						
			FDialog.error(m_WindowNo, form, "Error", "Please enter Birds Net Weight		");
			isEntered = false;// 29 July 09
			return;
		}
		
		BigDecimal salesPrice = (BigDecimal) sorateField.getValue();
		if(salesPrice == null || salesPrice.compareTo(Env.ZERO) <= 0) {						
			FDialog.error(m_WindowNo, form, "Error", "Sales rate not found");
			isEntered = false;// 29 July 09
			return;
		}
		
		String paytype ="";
				
		ListItem listitemproduct = payTypeField.getSelectedItem();
		Object productFieldvalue =null;
		KeyNamePair productFieldKeyNamePair = null;
		if (listitemproduct != null)
		{
			productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
			productFieldvalue= productFieldKeyNamePair.getKey();
			paytype= ""+productFieldKeyNamePair.getName();	
		}
		
		String payRef =""+payRefField.getValue() ; 
		
			
		String description = "";
		description = new String(desc.getValue());
		
		int M_PriceList_ID=getPriceList();
		
		isSaveAll = true;
		
		String SONo ="";
		int mSalesOrderId=0;
	
		IRDOCqty = Env.ZERO;
		
		try { 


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
			
			boolean IsSOTrx = true;
			int C_DocTypeTarget_ID = 1000030;
			int C_ConversionType_ID = 114;
			int SalesRep_ID = 1000000; // AdminKFG
			
			boolean isSave_SalesOrderLine = false;
			boolean isSalesOrderCreated = false;

			//===============create Sales Order
			MOrderExt 	mOrder = new MOrderExt(Env.getCtx(), 0, get_TrxName());
			if (description != null && (description.equals("null") || description.equals(""))) {
				description = description + "";
			} else {
				description = description + "\n";
			}
			description ="CBF DC. "+ "\n"+description;
			
			mOrder.setDescription(description);
			mOrder.setIsSOTrx(IsSOTrx);
			mOrder.setBPartner(mBPartner);
			mOrder.setDocAction(mOrder.DOCACTION_Complete);
			mOrder.setC_DocTypeTarget_ID(C_DocTypeTarget_ID);
			mOrder.setIsApproved(true);
			mOrder.setAmountRefunded(Env.ZERO);
			mOrder.setAmountTendered(Env.ZERO);
			mOrder.setInvoiceRule(mOrder.INVOICERULE_AfterDelivery);
			mOrder.setCopyFrom("N");
			mOrder.setDeliveryRule(mOrder.DELIVERYRULE_Availability); // 12 May 10			
			mOrder.setC_ConversionType_ID(C_ConversionType_ID);
			mOrder.setC_DocType_ID(C_DocTypeTarget_ID);
			mOrder.setM_Warehouse_ID(M_Warehouse_ID);
			mOrder.setAD_Org_ID(AD_Org_ID);
			mOrder.setDateOrdered(DateTrx);
			mOrder.setDateAcct(DateTrx);
			mOrder.setDatePromised(DateTrx);
			mOrder.setSalesRep_ID(SalesRep_ID);
			mOrder.setM_PriceList_ID(M_PriceList_ID);
			mOrder.setC_Activity_ID(C_Activity_ID);
			mOrder.set_ValueOfColumn("OrderType",M_Locator_ID + "");// ==Ayesha for shipment for intercompany sales
			//mOrder.setOrderType(M_Locator_ID + "");// ==Ayesha for shipment for intercompany sales
			mOrder.setM_Batch_ID(M_Batch_ID);
			
			boolean isSaveSO = mOrder.save();

			if (!isSaveSO) {
				System.out.println("Sales Order not saved");
				isSaveAll = false;
			} else {
				isSalesOrderCreated = true;
				mSalesOrderId = mOrder.get_ID();
				SONo = mOrder.getDocumentNo();
				
				MOrderLine mOrderLine = new MOrderLine(mOrder);
				mOrderLine.setAD_Org_ID(AD_Org_ID);
				mOrderLine.setM_Product_ID(meat_product_ID);
				mOrderLine.setM_AttributeSetInstance_ID(0);
				mOrderLine.setQty(netweight);
				mOrderLine.setPriceActual(salesPrice); // shusmita
				mOrderLine.setPriceList(salesPrice); // shusmita
				mOrderLine.setPriceEntered(salesPrice); // shusmita
				mOrderLine.setLine(10);
				mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
				mOrderLine.setC_UOM_ID(new MProduct(Env.getCtx(), meat_product_ID, get_TrxName()).getC_UOM_ID());
				
				isSave_SalesOrderLine = mOrderLine.save();
				if (!isSave_SalesOrderLine) {
					System.out.println("SO Line not saved yyy");
					info = info + "\n<font color=red size=3>Error : SalesOrder :"
							+ SONo + "(Line Not Saved) Not Completed.\n" + ""
							+ "The reason May be:" + Msg.translate(Env.getCtx(), mOrder.getProcessMsg())
							+ "\n Please Contact System Admin\n";
					isSaveAll = false;
				} 
			}
			
			if(isSaveAll && isSalesOrderCreated  &&   isSave_SalesOrderLine ) {
				
				mOrder.setDocAction(MOrder.DOCACTION_Complete);
				boolean isProcessed = mOrder.processIt(MOrder.DOCACTION_Complete);
				if (!mOrder.save()) {
					System.out.println("Sales Order not Updated.");
					info = info + "\n<font color=red size=3>Error : SalesOrder :" + SONo
							+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
							+ Msg.translate(ctx, mOrder.getProcessMsg()) + "\n Please Contact System Admin\n";
					isSaveAll = false;
				}
			}
			
			//===================BatchLine entry
			String mobileNo = ""+nonBIDPhoneField.getValue();
			disAmt = (BigDecimal)  discAmtField.getValue();
			
			if(isSaveAll && isSalesOrderCreated  &&   isSave_SalesOrderLine ) {
				
				X_M_BatchLine bline = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
				
				bline.setM_Batch_ID(M_Batch_ID);
				bline.setMoveProductType("Challan");
				bline.setMovementDate(DateTrx);				
				bline.setPrice(salesPrice);
				bline.setM_Product_ID(last_bird_ID);
				bline.setAD_Org_ID(AD_Org_ID);
				bline.setM_Locator_ID(M_Locator_ID);
				bline.setDescription(description);
				
				bline.setC_Order_ID(mOrder.get_ID());
				
				bline.setReferenceNo(dcNo);
				bline.setM_BID_ID(M_BID_ID);
				bline.setM_BIDLine_ID(M_BIDline_ID);
				bline.setC_BPartner_ID(mBPartner.get_ID());
				
				//bline.setWeightmentSupervisor(wsname);
				bline.setWeightmentSupervisor_ID(weightSup_ID);
				bline.setVehicle_Reg_No(vehNo);
				bline.setDriverName(driverName);
				
				bline.setmrno(mrno);
				bline.setPhone(mobileNo);
				bline.setDiscountAmt(disAmt);
				
				bline.setCageNo(totalcageNo);
				bline.setMovementQty(totalbirdNo);
				bline.setaverageweight(avgWt_birds);
				bline.setsold_qty(netweight);
				
				bline.setpaymenttype(paytype);
				bline.setHelp(payRef);
				
				if(!bline.save()) {
					System.out.println("batch Line not saved yyy");
					info = info + "\n<font color=red size=3>Error : batch Line not saved  :"
							+ "\n Please Contact System Admin\n";
					isSaveAll = false;
				}
				else {
					/// ====save attachement
					
					if (m_attachment != null) {
						m_attachment.setRecord_ID(bline.get_ID());
						if (!m_attachment.save()) {
							isSaveAll = false;
							info = "Error :Attachment Not Saved";
						} else {
							m_attachment = null;
						}
					} else {
						// m_attachment.delete(true);
						// m_attachment = null;
					}
				}
				
				//for sms
				IRDOCqty = IRDOCqty.add(totalbirdNo);							
				//end
			}

			//===========
			//for sms
			if(isSaveAll) {
				//send sms
				CBFSendSMS cbfsms = new CBFSendSMS();
				boolean iscommit = cbfsms.CBFSMS(get_TrxName(),DateTrx,M_Batch_ID, dcNo
						,IRDOCqty.negate(),Env.ZERO,Env.ZERO,Env.ZERO,Env.ZERO,Env.ZERO							
						,null);	
				
				if (!iscommit) {
					isSaveAll = false;
					info = " SMS not send.\n";
				}
			}
			//end

			//===============commit
			try {
				if (isSaveAll != false) {
					trx.commit();
					info = "Delivery Challan["+dcNo+"] & Sales Order: "+SONo+" saved.";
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
		Object source = e.getSource();
				
		if(source == discAmtField) {
			 disAmt  = Env.ZERO;
			 if (value != null) {
				 disAmt = (BigDecimal)  discAmtField.getValue();
			 }
			 
			 BigDecimal BidPrice =   (BigDecimal)  BIDpriceField.getValue(); 
			 if(BidPrice == null) {
				 BidPrice = Env.ZERO;
			 }
			 			 
			 BigDecimal salesRate = BidPrice.subtract(disAmt);
			 if(salesRate == null) {
				 salesRate = Env.ZERO;
			 }
			 if(salesRate.compareTo(Env.ZERO) <= 0 ) {
				 salesRate = Env.ZERO;
			 }
			 
			 sorateField.setValue(salesRate);
			 updateprice();
			 
		}
		if(source == netweightField) {
			
			BigDecimal totalweight = Env.ZERO;
			BigDecimal NoOfBirdSold = Env.ZERO;
			BigDecimal avgWt = Env.ZERO;
			
			if(netweightField.getValue() != null) {
				totalweight = (BigDecimal) netweightField.getValue();
			}
			if(birdPcField.getValue() != null) {
				NoOfBirdSold = (BigDecimal) birdPcField.getValue();
			}
			
			if(NoOfBirdSold != null && totalweight != null && NoOfBirdSold.compareTo(Env.ZERO) == 1) {
				avgWt = (totalweight.divide(NoOfBirdSold, 10, BigDecimal.ROUND_HALF_EVEN)).setScale(2,BigDecimal.ROUND_HALF_EVEN);						
			}
			
			weightField.setValue(avgWt);
			updateprice();
		}
		else if (((String) name).equals("AD_Org_ID")) {
				
			AD_Org_ID = 0;
		
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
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
		else if (("" + name).equals("M_Locator_ID")) {
			
			M_Locator_ID =0;
			if (value != null) {
				M_Locator_ID = Integer.parseInt(("" + value));
			}
		}
		else if (name.equals("C_BPartner_ID")) {
			
			if(source == bpartnerSearch) {
				
				m_C_BPartner_ID =0;
				if(value != null) {
					m_C_BPartner_ID = ((Integer) value).intValue();
				}
				
				
				/**
				 * Ayesha @ sysnova Date 01 oct 2020 Choosing intra company partner was
				 * forbidden to users
				 */
				MBPartner bp = new MBPartner(ctx, m_C_BPartner_ID, null);
				int bp_Org_ID = bp.getAD_OrgBP_ID_Int();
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
			else if(source == weightSupField) {
				weightSup_ID =0;
				if(value != null) {
					weightSup_ID = ((Integer) value).intValue();
				}
			}
			else {
				m_farmer_ID = 0 ;
				
				if(value != null) {
					m_farmer_ID = ((Integer) value).intValue();
				}
				loadBatch();					
			}			
		}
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
		
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				int M_Product_ID = ((Integer) m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID, null);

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
				}

		
				// if (sales qty) > avlQty
				if (salesQty.compareTo(m_AvlQty) == 1) {
					String msg = "<font size=-2>Sales Qty  must be less than or equal to avlQty for "
							+ product1.getValue() + "-" + product1.getName() + "</font>";
					if (!mAttributeSetInstanceFromDesc.equals(""))
						msg = "<font size=-2>Sales Qty  must be less than or equal to avlQty for "
								+ product1.getValue() + "</font>";
					FDialog.error(m_WindowNo, form, "Error", msg);
					
				}
				if (salesQty.compareTo(Env.ZERO) <= 0) {
					String msg = "<font size=-2>Sales Qty can not be less than/equal Zero for "
							+ product1.getValue() + "-" + product1.getName() + "</font>";
					if (!mAttributeSetInstanceFromDesc.equals(""))
						msg = "<font size=-2>Sales Qty can not be less than/equal Zero for "
								+ product1.getValue() + "</font>";
					FDialog.error(m_WindowNo, form, "Error", msg);
					
				}
				
				//================inventory checking
				BigDecimal avlQty =  isAvailableProducts(AD_Org_ID, M_Locator_ID, M_Product_ID,0);
				if (salesQty.compareTo(avlQty) == 1) {
					shortage_msg = "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>";
					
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

		sql.append(" Select currentcostprice from M_Cost " + " where AD_Client_ID=" + AD_Client_ID
				+ " and M_Product_ID=" + M_Product_ID + " and ad_org_id=" + orgID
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
	
	private void loadBatch() {
		BatchField.removeAllItems();
		M_Batch_ID=0;
		KeyNamePair[] BatchKeyNamePair = getBatch(m_farmer_ID);
		BatchField.setRows(1);
		BatchField.setMold("select");
		BatchField.setStyle("width:220px");
		
		for (int i = 0; i < BatchKeyNamePair.length; i++)
		{
			BatchField.appendItem(BatchKeyNamePair[i].getName(), BatchKeyNamePair[i]);
		}
		//===============
		if(BatchKeyNamePair.length<2) {
			FDialog.error(m_WindowNo, form,"No Active Batch Found");
			//FDialog.error(m_WindowNo, form,"No Batch Found");
			isEntered=false;
			return;
			
		}
		
	}
	private KeyNamePair[] getBatch(int m_C_BPartner_ID) {
		
		String sql = ""
			+"SELECT b.M_Batch_ID,b.Value "//||'-' ||bp.name||'-'||  b.district ||'-'||b.line|| '[' || split_part(b.startdate::text,' ',1)||']'  ) as value "
			+ "   FROM  M_Batch  b"
			+ " join C_BPartner bp on(bp.C_BPartner_ID =b.C_BPartner_ID) " +
					" WHERE b.C_BPartner_ID="+m_C_BPartner_ID +""
							+ "  and b.M_batch_ID in ( select b.M_Batch_ID " + 
							"				from M_BatchLine ln   " + 
							"				join M_Batch b on(b.M_Batch_ID = ln.M_Batch_ID)  " + 
							"				where  ln.MoveProductType = 'Bird' " +  //Meat
							"				and b.c_bpartner_ID=  " + m_C_BPartner_ID+
							"				and ln.QtyOnHand > 0 ) "
							//+ " AND b.isclosed ='N' "					
					+" ORDER BY b.Value";	//17 June 09
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}
	public ArrayList getMeatfromBatch1(int M_Batch_ID) {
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
	
	public BigDecimal isAvailableProducts(int AD_Org_ID, int M_Locator_ID, int m_M_Product_ID,
			int M_AttributeSetInstance_ID1) {
		StringBuffer sql = new StringBuffer("");
		BigDecimal avalQty = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		// by ayesha for std cost
		MProduct product = new MProduct(Env.getCtx(), m_M_Product_ID, null);
		String extq = "";
		if (M_AttributeSetInstance_ID1 > 0) {
			extq = extq + " AND s.M_AttributeSetInstance_ID =" + M_AttributeSetInstance_ID1 + " ";
		}
		if (product.getM_AttributeSet_ID() > 0) {
			extq = extq + " and s.M_AttributeSetInstance_ID >0  ";
		}

		sql.append(" SELECT coalesce(sum( s.qtyonhand ),0) AS QtyAvailable" + // 2 19 Nov 09
				" 	FROM M_StorageOnhand s" + " WHERE " + " 	s.M_Locator_ID=" + M_Locator_ID
				+ " 	AND s.M_Product_ID=" + m_M_Product_ID + extq
		// +" and s.M_AttributeSetInstance_ID >0 " // by ayesha for std cost
		// " AND s.M_AttributeSetInstance_ID =" +M_AttributeSetInstance_ID1
		);

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				avalQty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// System.out.println("data::"+data);
		return avalQty;
	}
	
	private ArrayList product_AttributeIns_ID(int productID, String get_TrxName, int loc_ID) {

		ArrayList attributeset = new ArrayList ();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1 = "";
		
		String extq = "";
		MProduct product = new MProduct(Env.getCtx(), productID, null);

		if (product.getM_AttributeSet_ID() > 0) {
			extq = extq + " and s.M_AttributeSetInstance_ID >0  ";
		}

		BigDecimal zero = Env.ZERO;
		sql = new StringBuffer("");
		sql.append("SELECT s.M_Product_ID,s.M_Locator_ID,s.M_AttributeSetInstance_ID, "
				+ " coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  "
				+ " FROM  M_Storage s "
				+ " WHERE s.AD_Org_ID= " + AD_Org_ID + " AND s.AD_Client_ID= " + AD_Client_ID
				+ " AND s.M_Product_ID =  "+productID+" and s.M_Locator_ID = "+loc_ID
				+ extq
				+ " and s.qtyonhand>0 " 
				+ " group by s.M_Product_ID,s.M_Locator_ID,s.M_AttributeSetInstance_ID  "
				+ " order by  s.M_Product_ID ");

		//// System.out.println("getProductinfo
		//// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if ((rs.getBigDecimal(2)).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(2));
					line.add(rs.getInt(3));
					line.add(rs.getBigDecimal(4));
					line.add(rs.getInt(1));

					//// System.out.println("order Product----------------------"+line);
					attributeset.add(line);
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return attributeset;

	}
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getBidInfo(String orgId,String productType)
	{
		String ext="";
		if(productType !=null && !productType.equals(""))
				ext=" AND m_product_type='"+productType+"'";
		String sql = ""+
					" SELECT " +
					//" M_BID_ID,name || '['|| value ||'-' || processed ||']'   " +
				//	" M_BID_ID,decisiondate || '['|| value ||'-' || processed ||']'   " +
				" M_BID_ID,( case when ExtendedTime is not null then ExtendedTime"
				+ " else decisiondate end) "
				+ "  || '['|| value ||'-' || processed ||']'   " + //by ayesha
					" FROM  M_BID " +
					" WHERE AD_Org_ID="+orgId+ ext +
					" and processed='Y' "+
					" ORDER BY M_BID_ID DESC";	
					  //" ORDER BY decisiondate";
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);	
	}	//	getWareHouses

	private ArrayList getBirdfromFarm(int org_ID, int loc_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append("select line.M_Product_ID ,  line.M_BatchLine_ID, mp.value,b.M_Batch_ID \n" + 
				",b.c_bpartner_ID, cb.value||'_'||cb.name\n" + 
				",coalesce (line.movementqty,0) as moveqty, coalesce (line.mortalityqty,0) mortalityqty\n" + 
				",coalesce (line.convertqty,0) convertqty , coalesce (line.qtyonhand,0) qtyonhand "
				+ " ,  coalesce (line.last_producedproduct_id,0), b.value \n" + 
				" from M_BatchLine line   \n" + 
				" join M_Batch b on(b.M_Batch_ID = line.M_Batch_ID)   \n" + 
				" join m_product mp on(mp.m_product_id = line.last_producedproduct_id)\n" + 
				" join c_bpartner cb on (cb.c_bpartner_id = b.c_bpartner_id)\n" + 
				" where b.AD_Client_ID = "+AD_Client_ID+" and b.ad_org_id = "+org_ID
				+" and line.m_locator_ID = "+loc_ID+" \n" + 
				"	  and line.MoveProductType = 'Bird' \n" + 
				"	  and b.isclosed='N' \n" + 
				"order by cb.value ");
		
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				line.add(rs.getInt(11)); // ===========line1[product ID]
				line.add(rs.getInt(5)); // ===========line2[bp]
				line.add(rs.getBigDecimal(10)); // ===========line3[aval qty]
				line.add(rs.getInt(4)); // ===========line4[batch_ID]
				line.add(rs.getInt(2)); // ===========line5[batchline_ID]
				line.add(rs.getString(3)); // ===========line6[product val]
				line.add(rs.getString(6)); // ===========line7[bp]
				line.add(rs.getString(12)); // ===========line8[batch value]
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
	
	private int  getbranch(int bp_ID) {
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int Org_ID=0;

		sql.append( "select l.AD_Org_ID, l.branch from  " + 
				" t_cbfline l " + 
				" join t_cbflinebp lbp on(lbp.t_cbfline_ID= l.t_cbfline_ID)  " + 
				" where lbp.C_Bpartner_ID =   "+bp_ID
				);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Org_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}	
		return Org_ID;
	}
	

	private void processUploadMedia(Media media) {
		String fileName = media.getName();
		log.config(fileName);
		if(m_attachment == null)
			m_attachment = new MAttachment(Env.getCtx(), X_M_BatchLine.Table_ID, 0, null);
		m_attachment.addEntry(fileName, getMediaData(media));
		bFile.setLabel(media.getName());
	}

	private byte[] getMediaData(Media media) {
		byte[] bytes = null;

		try {

			if (media.inMemory())
				bytes = media.isBinary() ? media.getByteData()
						: media.getStringData().getBytes(getCharset(media.getContentType()));
			else {
				InputStream is = media.getStreamData();
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				byte[] buf = new byte[1000];
				int byteread = 0;

				while ((byteread = is.read(buf)) != -1)
					baos.write(buf, 0, byteread);

				bytes = baos.toByteArray();
			}
		} catch (IOException e) {
			log.log(Level.SEVERE, e.getLocalizedMessage(), e);
			throw new IllegalStateException(e.getLocalizedMessage());
		}

		return bytes;
	}

	static private String getCharset(String contentType) {
		if (contentType != null) {
			int j = contentType.indexOf("charset=");
			if (j >= 0) {
				String cs = contentType.substring(j + 8).trim();
				if (cs.length() > 0)
					return cs;
			}
		}
		return "UTF-8";
	}
	
	/*
	 *  20 July 11
	 */
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;

	    try 
	    {
	        bd.toBigIntegerExact();
	        ret = true;
	    } 
	    catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
	}
	
	public static boolean isNumeric(String str) 
	{ 
		 try {    
		    new BigDecimal(str);
		    return true;
		 } 
		 catch(NumberFormatException e)
		 {  
		    return false;  
		 }  
	}
	
	//======decimal place checking 08feb2024
	public static Integer findDecimalPlace(String n) {
	   	if(n.contains("."))
			return n.replaceAll(".*\\.(?=\\d?)", "").length();
		return 0;
	}
	//end
	
}
