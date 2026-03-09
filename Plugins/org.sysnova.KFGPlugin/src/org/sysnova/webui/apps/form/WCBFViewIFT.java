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

/**
* Susmita
*/

package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ReaderInputStream;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.CBFCalculateFeedQty;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MBillChecking;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
import org.compiere.model.X_T_RequisitionLine;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.process.ProcessInfo;
//import org.compiere.report.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.CBFIntraFarmInventoryTransfer;
import org.sysnova.webui.factory.ContractFarmMovement;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WCBFViewIFT extends Window implements EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	int m_WindowNo = 0;

	/** Optional Transaction */
	private String m_trxName = null;

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCBFViewIFT.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList numberBox = new ArrayList();
	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	ArrayList attributeset = new ArrayList();
	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private Label orgField = new Label();
	// private WEditor moveWarehouseField;

	private Listbox moveWarehouseField = new Listbox();
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();

	private Label locatorToLabel = new Label();
	private Label wareHouseToLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	private Label ProCategoryLabel = new Label();

	private Label isVatLabel = new Label();
	////////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;
	/** Other parameters */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName = "KOrgPrdMov"; // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	// private ArrayList<WPAttributeEditor1> m_attributesetInsList = new
	// ArrayList<WPAttributeEditor1>();
	private ArrayList<Integer> m_attributesetInsList = new ArrayList<Integer>();
	WPAttributeEditor1 productAttribute = null;
	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	private int productCategory_ID = 0;
	private int locatorTo_ID = 0;

	/** Line Counter */
	private int m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList m_locatorList = new ArrayList();

	/** List of Mov Qty quantities */
	private ArrayList<Textbox> m_MovQtyList = new ArrayList<Textbox>();
	private String info = "";

	private Listbox wareHouseField = new Listbox();

	ArrayList productList = new ArrayList();

	// Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouseFrom_id = 0;
	int ad_warehouseTo_id = 0;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	// String versionNo="v 2.0 2010/06/16"; //16 Jun 10 05.30 PM
	String versionNo = "v 2.1 2010/12/23"; // 23 Dec 10 05.25 PM
	int M_Movement_ID = 0; // 01 Sep 09
	// private Listbox locatorField1 = new Listbox();//08 Nov 09
	private Label moveWarehouseLabel = new Label();
	// private Listbox moveWarehouseField = new Listbox();

	Grid summaryLayout = GridFactory.newGridLayout();
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow = null;
	private HashMap summaryMap = new HashMap();
	int orgID = 0; // 11 Aug 09

	private Listbox productField = new Listbox();//
	private ArrayList productField_ID_List = new ArrayList();
	Label productLabel = new Label("Product:");
	int old_productCategory_ID = 0;
	private Textbox description = new Textbox();
	DecimalFormat df = new DecimalFormat();
	int AD_User_ID = 0;
	int m_locatorfrom_id = 0;
	private int M_LocatorTo_ID = 0;
	private Listbox locatorField = new Listbox();
	private Listbox locatorToField = new Listbox();
	private Listbox ProCategoryField = new Listbox();
	int AD_Client_ID = 0;
	int M_Product_Category_ID = 0;

	private Label orgToLabel = new Label("Child Org To");// Org To");//--Ayesha @08oct2020
	private Listbox orgToField = new Listbox();
	int AD_OrgTo_ID = 0;
	/// ===========Ayesha
	private Listbox ProductField = new Listbox();
	Label avlLabel = new Label("AvailabeQty:");
	Label mqtyLabel = new Label("MoveQty:");
	Textbox moveQty = new Textbox();
	Textbox avlQty = new Textbox();
	int move_id = 0;
	String moveDoc = "";
	int to_move_id = 0;

	private Listbox ProAttribField = new Listbox();
	Label ProAttribLabel = new Label("AttribFrom:");
	int Move_M_Product_ID = 0;
	int M_AttributeSetInstanceFrom_ID = 0;

	private Label CtLabel = new Label("IsCategory");
	Checkbox CtCb = new Checkbox();

	Boolean IsCtShow = false;
	private Label fromDateLabel = new Label();
	private WDateEditor fromDateField = new WDateEditor();
	private Label toDateLabel = new Label();
	private WDateEditor toDateField = new WDateEditor();
	Checkbox dateRangecb = new Checkbox();

	private ArrayList<String> m_CatList = new ArrayList<String>();

	private ArrayList<String> m_UOMList = new ArrayList<String>();

	// =================Vehicle info
	private Label DriverLabel = new Label("Paid By");
	private Label VLabel = new Label("Vehicle Capacity");
	private Label MobileLabel = new Label("Mobile No.");
	private Label VtypeLabel = new Label("Vehicle Type");
	private Label RegNoLabel = new Label("Vehicle Reg. No.");

	Textbox DriverSearch = new Textbox();
	Textbox VSearch = new Textbox();
	Textbox MobileSearch = new Textbox();
	Textbox VtypeSearch = new Textbox();
	Textbox RegNoSearch = new Textbox();

	private Label BatchLabel = new Label("From Batch");
	private Listbox BatchField = new Listbox();

	private Label BatchLabel1 = new Label("To Batch");
	private Listbox BatchField1 = new Listbox();

	private Label paidAmtL = new Label("Carrying Amount");

//	//Textbox paidAmt = new Textbox();

	int M_Batch_ID = 0;
	int M_Batch_ID_to = 0;

	private ArrayList BatchFeedList = new ArrayList();
	private ArrayList BatchFeedListTo = new ArrayList();
	WNumberEditor paidAmt = null;

	int m_from_batch_ID = 0;
	int m_to_batch_ID = 0;
	/////////////////////////////////////////////////////////////
	private Groupbox grpSelectProd2 = new Groupbox();
	Grid productLayout2 = new Grid();
	Rows productRows2 = productLayout2.newRows();

	Row productRow2 = null;
	Row productColRow2 = null;
	Panel productListPanel2 = new Panel();
	ArrayList productList2 = new ArrayList();
	
	X_M_Batch batchFrom = null;
	X_M_Batch batchTo = null;
	/////////////////////////////////////////////////////////////
	Panel productListPanel3 = new Panel();
	Grid productLayout3 = new Grid();
	Rows productRows3 = productLayout3.newRows();
	Row productColRow3 = null;
	
	/////////////////////////////////////////////////////////////

	public WCBFViewIFT() {
	}

	public WCBFViewIFT(int window_no, int from_batch_ID, int to_batch_ID) {
		m_WindowNo = window_no;
		m_from_batch_ID = from_batch_ID;
		m_to_batch_ID = to_batch_ID;
		// invoiceList=invList;
		initForm();
		this.setHeight("95%");
		this.setWidth("95%");

		AEnv.showWindow(this);
	}

	protected void initForm() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel_all();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init	

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// fromDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// toDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		fromDateField = new WDateEditor("DateFrom", false, false, true, "Date From");
		toDateField = new WDateEditor("DateTo", false, false, true, "Date To");

		/*
		 * MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 3660,
		 * DisplayType.TableDir); orgField = new WTableDirEditor ("AD_Org_ID", false,
		 * false, true, orgL); orgField.addValueChangeListener(this);
		 */

		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

		bpartnerSearch1 = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch1.addValueChangeListener(this);

		paidBybpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		paidBybpartnerSearch.addValueChangeListener(this);

		paidAmt = new WNumberEditor("paidPayAmt", false, false, true, DisplayType.Quantity, "");
		paidAmt.addValueChangeListener(this);

		// MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660,
		// DisplayType.TableDir);
		// orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false,
		// true);
		// orgField.addValueChangeListener(this);

		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int status_id = 0;
		/*
		 * for (int i = 0; i < orgLookup.getSize(); i++) { Object obj =
		 * orgLookup.getElementAt(i); if (obj instanceof KeyNamePair) {
		 * 
		 * KeyNamePair lookupKNPair = (KeyNamePair) obj; int y=lookupKNPair.getKey();
		 * if(orgLookup.getSize()==2 && y!=-1) { AD_Org_ID=lookupKNPair.getKey(); } } }
		 */

		// if(AD_Org_ID!=0)

		/*
		 * MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660,
		 * DisplayType.TableDir); orgField = new WSearchEditor("AD_Org_ID", true, false,
		 * true, orgLookup); orgField.addValueChangeListener(this);
		 */

		if (AD_Org_ID != 0) {

			status_id = 1;

		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);// 11 Aug 09
		
		batchFrom = new X_M_Batch(Env.getCtx(), m_from_batch_ID, null);
		batchTo = new X_M_Batch(Env.getCtx(), m_to_batch_ID, null);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	Checkbox cbVat = new Checkbox();
	private Label bpartnerLabel = new Label(" Farmer from");
	private WSearchEditor bpartnerSearch = null;

	private Label bpartnerLabel1 = new Label(" Farmer to");
	private WSearchEditor bpartnerSearch1 = null;

	private Label paidByLabel = new Label(" Paid By");
	private WSearchEditor paidBybpartnerSearch = null;

	private void createSelectionPanel() {
		orgLabel.setValue("Organization"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Movement Date"));
		wareHouseLabel.setValue("Warehouse From");
		wareHouseToLabel.setValue("Warehouse To");
		locatorLabel.setValue("Location From");
		locatorToLabel.setValue("Location To");
		ProCategoryLabel.setValue("Category");
		isVatLabel.setValue("Is VAT Applicable");

		Caption caption = new Caption("Location Selection"); // 01 Aug 09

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
		MOrg Org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		// orgField.set
		orgField.setValue(Org.getName());
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField, 2);
		orgLabel.setStyle("font-weight:bold;");
		// orgField.setStyle("font-weight:bold;");

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("200px");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseLabel.setStyle("font-weight:bold;");
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		bpartnerLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);

		BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel, 1);
		row1.appendCellChild(BatchField, 2);
		BatchField.addEventListener(Events.ON_SELECT, this);

		// row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
//		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		// row1.appendCellChild(locatorLabel,1);
		// row1.appendCellChild(locatorField,2);
		locatorLabel.setStyle("font-weight:bold;");
		/**************** Nov7,2016 ********************/
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
		MUser user = new MUser(Env.getCtx(), AD_User_ID, null);

		// row1.appendCellChild(orgToLabel,1);
		orgToLabel.setStyle("font-weight:bold;");
		orgToField.setRows(1);
		orgToField.setMold("select");
		orgToField.setWidth("200px");
		KeyNamePair[] orgToFieldKeyNamePair = getOrgTo();

		for (int i = 0; i < orgToFieldKeyNamePair.length; i++) {
			orgToField.appendItem(orgToFieldKeyNamePair[i].getName(), orgToFieldKeyNamePair[i]);
		}
		// row1.appendCellChild(orgToField,2);
		orgToField.addActionListener(this);

		moveWarehouseLabel.setValue("Warehouse To");

		// MLookup warehouseLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 1151,
		// DisplayType.TableDir);
		// moveWarehouseField = new WTableDirEditor(warehouseLookup, "M_Warehouse_ID",
		// "", false, false, true);
		// moveWarehouseField.addValueChangeListener(this);

		KeyNamePair[] FromwareHouseKeyNamePair = getWareHousesTo("0");
		moveWarehouseField.setRows(1);
		moveWarehouseField.setMold("select");
		moveWarehouseField.setWidth("200px");
		for (int i = 0; i < FromwareHouseKeyNamePair.length; i++) {
			moveWarehouseField.appendItem(FromwareHouseKeyNamePair[i].getName(), FromwareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(moveWarehouseLabel, 1);
		row1.appendCellChild(moveWarehouseField, 2);
		moveWarehouseLabel.setStyle("font-weight:bold;");
		moveWarehouseField.addEventListener(Events.ON_SELECT, this);

		bpartnerLabel1.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel1, 1);
		row1.appendCellChild(bpartnerSearch1.getComponent(), 2);

		BatchLabel1.setStyle("font-weight:bold;");
		BatchField1.removeAllItems();
		BatchField1.setRows(1);
		BatchField1.setMold("select");
		row1.appendCellChild(BatchLabel1, 1);
		row1.appendCellChild(BatchField1, 2);
		BatchField1.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(dateLabel, 1);
		dateLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(dateField.getComponent(), 2);

		row1 = rows.newRow();
		// paidAmt.setWidth("70px");
		row1.appendCellChild(paidAmtL, 1);
		// paidAmt.setStyle("font-weight:bold;");
		row1.appendCellChild(paidAmt.getComponent(), 2);

		paidByLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(paidByLabel, 1);
		row1.appendCellChild(paidBybpartnerSearch.getComponent(), 2);

		/*
		 * 
		 * DriverLabel.setStyle("font-weight:bold;");
		 * row1.appendCellChild(DriverLabel,1); row1.appendCellChild(DriverSearch,2);
		 * 
		 * 
		 * 
		 * 
		 * 
		 * row1 = rows.newRow(); Hbox hbox1=new Hbox(); hbox1.setWidth("100%");
		 * fromDateLabel.setText("From"); toDateLabel.setText("To");
		 * row1.appendCellChild(dateRangecb,1); dateRangecb.addActionListener(this);
		 * hbox1.appendChild(fromDateLabel.rightAlign());
		 * hbox1.appendChild(fromDateField.getComponent());
		 * hbox1.appendChild(toDateLabel.rightAlign());
		 * hbox1.appendChild(toDateField.getComponent());
		 * fromDateField.addValueChangeListener(this);
		 * toDateField.addValueChangeListener(this); row1.appendCellChild(hbox1,5);
		 * 
		 * 
		 * //-bloced by Ayesha
		 * 
		 * KeyNamePair[] locatorToKeyNamePair = getToLocators("0");
		 * locatorToField.setRows(1); locatorToField.setMold("select"); //
		 * locatorField.setName("selectionLicator");
		 * 
		 * for (int i = 0; i < locatorToKeyNamePair.length; i++) {
		 * locatorToField.appendItem(locatorToKeyNamePair[i].getName(),
		 * locatorToKeyNamePair[i]); }
		 * 
		 * row1.appendCellChild(locatorToLabel,1);
		 * row1.appendCellChild(locatorToField,1);
		 * locatorToLabel.setStyle("font-weight:bold;");
		 * locatorToField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * //-end bloced by Ayesha row1 = rows.newRow();
		 * 
		 * row1.appendCellChild(CtLabel,1); row1.appendCellChild(CtCb,2);
		 * CtCb.addActionListener(this); //CtCb.setEnabled(IsCtShow);
		 * CtCb.setSelected(false);
		 * 
		 * 
		 * 
		 * /********add product category**********
		 * 
		 * KeyNamePair[] proCategoryKeyNamePair = getCategory();
		 * ProCategoryField.setRows(1); ProCategoryField.setMold("select");
		 * ProCategoryField.setWidth("200px"); for (int i = 0; i <
		 * proCategoryKeyNamePair.length; i++) {
		 * ProCategoryField.appendItem(proCategoryKeyNamePair[i].getName(),
		 * proCategoryKeyNamePair[i]); }
		 * 
		 * row1.appendCellChild(ProCategoryLabel,1);
		 * row1.appendCellChild(ProCategoryField,2);
		 * ProCategoryLabel.setStyle("font-weight:bold;");
		 * ProCategoryField.setEnabled(false);
		 * ProCategoryField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * /****************** /*cbVat.setSelected(false); cbVat.setEnabled(true);
		 * cbVat.addActionListener(this); row1.appendChild(isVatLabel);
		 * isVatLabel.setStyle("font-weight:bold;"); row1.appendChild(cbVat);
		 * 
		 * //row1 = rows.newRow(); bpartnerLabel.setValue("Business Partner");
		 * bpartnerLabel.setStyle("font-weight:bold;"); row1.appendChild(bpartnerLabel);
		 * row1.appendChild(bpartnerSearch.getComponent());
		 * 
		 * //------------Ayesha
		 * 
		 * 
		 * KeyNamePair[] productKeyNamePair = getProduct(); ProductField.setRows(1);
		 * ProductField.setMold("select");
		 * 
		 * for (int i = 0; i < productKeyNamePair.length; i++) {
		 * ProductField.appendItem(productKeyNamePair[i].getName(),
		 * productKeyNamePair[i]); }
		 * 
		 * row1.appendCellChild(productLabel,1); row1.appendCellChild(ProductField,2);
		 * productLabel.setStyle("font-weight:bold;"); ProductField.setEnabled(false);
		 * ProductField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * row1 = rows.newRow();
		 * 
		 * KeyNamePair[] proAttribKeyNamePair = getAttribfrom(0);
		 * ProAttribField.setRows(1); ProAttribField.setMold("select");
		 * ProAttribField.setWidth("200px");
		 * 
		 * 
		 * for (int i = 0; i < proAttribKeyNamePair.length; i++) {
		 * ProAttribField.appendItem(proAttribKeyNamePair[i].getName(),
		 * proAttribKeyNamePair[i]); }
		 * 
		 * 
		 * row1.appendCellChild(ProAttribLabel,1);
		 * row1.appendCellChild(ProAttribField,2);
		 * ProAttribLabel.setStyle("font-weight:bold;");
		 * ProAttribField.setEnabled(false);
		 * ProAttribField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * 
		 * 
		 * avlQty.setValue("0"); avlQty.setWidth("70px"); avlQty.setEnabled(false);
		 * //avlQty.addEventListener(Events.ON_OK, this);
		 * //avlQty.addEventListener(Events.ON_CHANGE, this);
		 * row1.appendCellChild(avlLabel,1); avlLabel.setStyle("font-weight:bold;");
		 * avlQty.setEnabled(false); avlQty.setReadonly(true);
		 * row1.appendCellChild(avlQty,2);
		 * 
		 * 
		 * moveQty.setValue("0"); moveQty.setWidth("70px"); moveQty.setEnabled(false);
		 * moveQty.addEventListener(Events.ON_OK, this);
		 * moveQty.addEventListener(Events.ON_CHANGE, this);
		 * row1.appendCellChild(mqtyLabel,1); mqtyLabel.setStyle("font-weight:bold;");
		 * moveQty.setEnabled(false); row1.appendCellChild(moveQty,1);
		 * 
		 * //====================Driver Information row1 = rows.newRow();
		 * DriverLabel.setStyle("font-weight:bold;");
		 * row1.appendCellChild(DriverLabel,1); row1.appendCellChild(DriverSearch,2);
		 * 
		 * MobileLabel.setStyle("font-weight:bold;");
		 * row1.appendCellChild(MobileLabel,1); row1.appendCellChild(MobileSearch,2);
		 * 
		 * VtypeLabel.setStyle("font-weight:bold;"); row1.appendCellChild(VtypeLabel,1);
		 * row1.appendCellChild(VtypeSearch,2);
		 * 
		 * row1 = rows.newRow();
		 * 
		 * RegNoLabel.setStyle("font-weight:bold;"); row1.appendCellChild(RegNoLabel,1);
		 * row1.appendCellChild(RegNoSearch,2);
		 * 
		 * VLabel.setStyle("font-weight:bold;"); row1.appendCellChild(VLabel,1);
		 * row1.appendCellChild(VSearch,2); //-----------end Ayesha
		 * 
		 * 
		 */

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		// parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();

		row1 = rows.newRow();
		row1 = rows.newRow();
		Label Desc = new Label();
		Desc.setValue("Description:");
		Desc.setStyle("");
		row1.appendCellChild(Desc, 1);
		description.setMultiline(true);
		row1.appendCellChild(description, 7);
		Desc.setStyle("font-weight:bold;");
		description.setStyle("width:950px;height:100%;left:0%");
		parameterLayout2.setVisible(true);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private KeyNamePair[] getOrgTo() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select distinct AD_org_ID,og.name " + " from AD_org og " + " Where  og.isActive='Y' "// and
																											// AD_Org_ID
																											// !=
																											// "+AD_Org_ID
																											// //and
																											// org.name
																											// like
																											// '%SPC%' "
				+ " and og.ad_client_id=" + AD_Client_ID
				+ " and (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS (\n"
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id =og.ad_org_ID\n" + " UNION\n"
				+ " SELECT org.ad_org_id, org.parent_org_id\n" + " FROM\n" + " included_ad_orginfo orgr\n"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))\n" + " SELECT ad_org_id\n"
				+ " FROM included_ad_orginfo\n" + " WHERE parent_org_id is null\n" + " )\n"
				+ " =(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS (\n"
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id =" + AD_Org_ID + "\n" + " UNION\n"
				+ " SELECT org.ad_org_id, org.parent_org_id\n" + " FROM\n" + " included_ad_orginfo orgr\n"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))\n" + " SELECT ad_org_id\n"
				+ " FROM included_ad_orginfo\n" + " WHERE parent_org_id is null\n" + " )" + " order by og.name ";

		return DB.getKeyNamePairs(sql, true);
	}
	/*
	 * private int LoggedLocatorInfo(int AD_User_ID) { String sql = ""+ "";
	 * 
	 * return 0; }
	 */

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		// Rifat end
		String sql = "" + "SELECT w.M_Warehouse_ID,w.name  FROM  M_Warehouse  w";

		sql = sql + " WHERE  w.AD_Org_ID=" + AD_Org_ID + " AND isintransit='N'  AND w.isActive='Y'" // 13 June 10 //and
																									// w.value not like
																									// '%Godown%'
				+ " ORDER BY w.Value";// 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
		// return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
		// sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	private KeyNamePair[] getWareHousesTo(String orgId) {

		String sql = "" + "SELECT w.M_Warehouse_ID,w.name  FROM  M_Warehouse  w" + " WHERE  w.AD_Org_ID=" + AD_Org_ID
				+ " AND isintransit='N' AND w.isActive='Y'" + " And w.M_Warehouse_ID != " + ad_warehouseFrom_id // 13
																												// June
																												// 10
				+ " ORDER BY w.Value";// 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
		// return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
		// sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		/*---Ayesha
		String ext="";
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_User_Name");
		if(AD_Role_Name !=null && AD_Role_Name.equals("AdminKFG"))
		{
			
		}
		else
		{
			ext=" AND Value not like '%Transit%' ";
		}
		*/
		// end

		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE isActive='Y' AND  M_Warehouse_ID="
				+ wareHouseId
				// +" AND value like '%-RawMaterials%'"
				+ " AND isintransit='N' "
				// +ext+
				+ " ORDER BY Value"; // 17 June 09

		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	// private KeyNamePair[] getToLocators(String wareHouseId)
	private void getToLocators(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE isActive='Y' AND M_Warehouse_ID="
				+ wareHouseId
				// +" AND value like '%-RawMaterials%'"
				+ " and value like '%GStore%' " + " ORDER BY Value"; // 17 June 09

		System.out.println("sql" + sql);
		// return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
		// sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
		// return DB.getKeyNamePairs(sql, true);
		System.out.println(sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				M_LocatorTo_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
	} // getWareHouses

	/**
	 * Get Array of getCategory
	 * 
	 * @return Category
	 */
	private KeyNamePair[] getCategory() {
		String sql = "" + "SELECT m_product_category_id,Name  FROM  m_product_category  " + "WHERE  ad_client_id="
				+ AD_Client_ID + " ORDER BY Name";

		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Product_Category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		
	} // createMainPanel

	public void addProductLines() {

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		productList.clear();
		// productList=this.getProductListWithOutAttribute(AD_Org_ID,m_locatorfrom_id);

		productList = this.getProductListfromBatch(M_Batch_ID);

		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();

			/*
			 * Label t=new Label("Sl"); t.setStyle("font-weight:bold");
			 * productColRow.appendCellChild(t,1);
			 * 
			 * t=new Label("Select"); t.setStyle("font-weight:bold");
			 * productColRow.appendCellChild(t,1);
			 */
			Label t = new Label("Select");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Product Category");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			// t=new Label("Product Name");
			t = new Label("Product");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			// -----Ayesha

			t = new Label("Product UOM");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Movement Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);
			// productColRow.appendChild(t);

			grpSelectProd.appendChild(productListPanel);
			// productListPanel.setStyle("height:250px; width:100%; overflow:auto");
			productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addProductLine(productLine);

			}

			/*
			 * summaryRow =summaryRows.newRow(); Label a=new
			 * Label("GrandTotal:"+total_AvlQty); a.setStyle("color:green;font-size:10pt");
			 * summaryRow.appendChild(a); if(summaryMap !=null && summaryMap.size()>0) {
			 * summaryRow=summaryRows.newRow(); t=new Label("Total");
			 * t.setStyle("font-weight:bold"); summaryRow.appendChild(t);
			 * 
			 * Set entries = summaryMap.entrySet(); Iterator it = entries.iterator(); while
			 * (it.hasNext()) { Map.Entry entry = (Map.Entry) it.next(); Vector v1=new
			 * Vector(); v1=(Vector)entry.getValue(); String prodVal=(String)v1.get(0);
			 * BigDecimal qty1=(BigDecimal)v1.get(1); summaryRow=summaryRows.newRow(); t=new
			 * Label(prodVal+"="+qty1+""); t.setStyle("color:blue;font-size:10pt");
			 * summaryRow.appendChild(t); } } productListPanel.appendChild(summaryLayout);
			 */

		}
	} // addBOMLines

	private ArrayList getProductListfromBatch(int m_Batch_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("select sum(bl.qtyonhand), max(bl.M_Product_ID) ,max(bl.moveproducttype) "
				+ " from " + "		m_batch b "
				+ "		join m_batchline bl on(b.m_batch_ID = bl.m_batch_ID) " + "		where b.m_batch_ID = "+ m_Batch_ID 
				+"		and bl.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' ) "
				+" AND exists(select 1 from m_product_category pc where pc.m_product_category_id = "
				+ " (select mp.m_product_category_id from m_product mp where mp.m_product_ID = bl.M_Product_ID ) "
				+ "   AND pc.m_product_category_parent_id = 1000001) "	
				+"		group by  bl.M_Product_ID,b.m_batch_id ");

		System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				BigDecimal availableQty = rs.getBigDecimal(1);
				availableQty = availableQty.setScale(3, BigDecimal.ROUND_DOWN);

				if (availableQty.compareTo(Env.ZERO) <= 0) {
					continue;
				}

				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(2));
				line.add(availableQty);
				line.add(rs.getString(3));
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data;

	}

	public ArrayList getProductListWithOutAttribute(int AD_Org_ID, int m_locatorfrom_id) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		// MProductCategory pc = new
		// MProductCategory(Env.getCtx(),M_Product_Category_ID,null);
		Timestamp fromDateTrx = (Timestamp) fromDateField.getValue();
		Timestamp toDateTrx = (Timestamp) toDateField.getValue();
		String dateQueryExt = "";
		if (dateRangecb.isChecked()) {
			dateQueryExt = " " + " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))>="
					+ DB.TO_DATE(fromDateTrx) + " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))<="
					+ DB.TO_DATE(toDateTrx);
		}
		sql = new StringBuffer("");
		sql.append("SELECT Distinct " + " s.M_Product_ID,p.Value,p.Name," + // 1,2,3
				" s.M_Locator_ID, " + // 4
				// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
				// - s.qtyreserved end,0)) AS QtyAvailable" + //5 19 Nov 09
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // added on 25-04-2019 by Shusmita
				" ,row_number() over(order by p.Value) as row"
				+ " ,cc.name, max(asi.description) ,coalesce(s.M_AttributeSetInstance_ID,0) "
				+ " FROM M_StorageOnHand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id
				+ " AND s.AD_Client_ID=" + AD_Client_ID + "" + " and s.m_locator_id = " + m_locatorfrom_id
				+ dateQueryExt);

		/*
		 * sql= sql.append ("and (cc.m_product_category_id = "+ M_Product_Category_ID +
		 * " or cc.m_product_category_id in (select m_product_category_id from m_product_category where m_product_category_id in(WITH RECURSIVE included_product_parentinfo(m_product_category_id, m_product_category_parent_id) AS ( "
		 * +
		 * " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE (m_product_category_id = "
		 * + M_Product_Category_ID+" or "+M_Product_Category_ID+" is null) " +
		 * " UNION SELECT org.m_product_category_id, org.m_product_category_parent_id" +
		 * " FROM included_product_parentinfo orgr, m_product_category org " +
		 * " WHERE orgr.m_product_category_id = org.m_product_category_parent_id) " +
		 * " SELECT m_product_category_id " + " FROM included_product_parentinfo) " +
		 * " ))"
		 */
		sql = sql.append(" group by s.M_Product_ID,s.M_AttributeSetInstance_ID,p.Value,p.Name,s.M_Locator_ID,cc.name "
				+ " HAVING sum (s.QtyOnHand) > 0" + // sum (s.QtyOnHand-s.QtyReserved)
				" order by p.Value");

		System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				BigDecimal availableQty = rs.getBigDecimal(5);
				availableQty = availableQty.setScale(3, BigDecimal.ROUND_DOWN);

				// df.setMaximumFractionDigits(3);
				// df.setMinimumFractionDigits(2);
				// df.setGroupingUsed(false);
				// String available_qty=df.format(availableQty);
				// System.out.println(availableQty.setScale(3,BigDecimal.ROUND_DOWN));
				// availableQty= new BigDecimal(available_qty);
				if (availableQty.compareTo(Env.ZERO) <= 0) {
					continue;
				}

				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				// line.add(rs.getBigDecimal(5)); // 3-Qty available
				// //================line2[available qty]
				line.add(availableQty); // 3-Qty available //================line2[available qty]
				line.add(rs.getInt(6));
				line.add(rs.getString(7));
				line.add(rs.getString(8));
				line.add(rs.getInt(9));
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

	/**
	 * Add ProductLine to this. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine) {
		int productId = 0;
		// String availableQty="";
		// KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId = Integer.valueOf(productLine.get(0) + "").intValue();

		MProduct product = new MProduct(Env.getCtx(), productId, null);

		BigDecimal availableQty = Env.ZERO;// (BigDecimal)productLine.get(2);
		BigDecimal mvQty = new BigDecimal(productLine.get(3) + "");
		String uom = productLine.get(2) + "";
		String cat = productLine.get(4) + "";
		Checkbox cb = (Checkbox) productLine.get(5);

		int attributesetinstance_ID = Integer.valueOf(productLine.get(6) + "");
		MAttributeSetInstance attributesetinstance = new MAttributeSetInstance(Env.getCtx(), attributesetinstance_ID,
				null);

		// Integer row = (Integer)productLine.get(3);

		if (product == null)
			return;

		// addDisplay (product,availableQty,row);
		addDisplay(product, availableQty, mvQty, uom, cat, cb, attributesetinstance.getDescription(),
				attributesetinstance_ID);
	} // addProductLine

	/**
	 * Add Line to Display
	 * 
	 * @param cat
	 * @param uom
	 * @param mvQty
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */

	// private void addDisplay (MProduct product,BigDecimal availableQty,Integer
	// row)
	private void addDisplay(MProduct product, BigDecimal availableQty, BigDecimal mvQty, String uom, String cat,
			Checkbox cb, String attributesetinstance, int attributesetinstance_ID) {
		productRow = productRows.newRow();
		// select
		boolean selected = true;
		String title = "";

		// String Srow=row.toString();
		// Label labelrow= new Label (Srow);
		// productRow.appendCellChild(labelrow,1);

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

		Label lcat = new Label(cat);
		productRow.appendCellChild(lcat, 1);

		Label label = new Label(product.getValue() + "-" + product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

		Label luom = new Label(uom);
		productRow.appendCellChild(luom, 1);

		/*
		 * availableQty.setScale(3,BigDecimal.ROUND_DOWN);
		 * df.setMaximumFractionDigits(3); df.setMinimumFractionDigits(2);
		 * df.setGroupingUsed(false); String available_qty=df.format(availableQty);
		 * System.out.println(available_qty); Label labelAvailableQty= new Label
		 * (available_qty); productRow.appendCellChild(labelAvailableQty,1);
		 * m_AvlQtyList.add(available_qty);
		 * 
		 */
		Label lattribute = new Label(attributesetinstance);
		productRow.appendCellChild(lattribute, 2);
		m_attributesetInsFromList.add(String.valueOf(attributesetinstance_ID));

		// WNumberEditor movQty = new WNumberEditor("productAmt", false, false, true,
		// DisplayType.Quantity, "");
		Label lqty = new Label(mvQty.toString());
		// mvQty.setReadWrite(false);
		productRow.appendCellChild(lqty, 1);
		// numberBox.add(movQty);

		if (availableQty.signum() != 1) {
			// cb.setEnabled(false);
			// movQty.setReadWrite(false);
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
		else if (source == wareHouseField) {

			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			locatorField.removeAllItems();
			dispose();
			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				ad_warehouseFrom_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();

				if (ad_warehouseFrom_id > 0) {
					KeyNamePair[] keyNamePair = getLocators("" + ad_warehouseFrom_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
		}

		else if (source == BatchField) {
			ListItem listitemBatch = BatchField.getSelectedItem();
			KeyNamePair BatchFieldKeyNamePair = null;
			Object BatchFieldvalue = null;

			if (listitemBatch != null) {
				BatchFieldKeyNamePair = (KeyNamePair) listitemBatch.getValue();
				BatchFieldvalue = BatchFieldKeyNamePair.getKey();
				M_Batch_ID = Integer.valueOf(BatchFieldvalue + "").intValue();

			}
			// ==moveData
			if (M_Batch_ID > 0) {

				BatchFeedList.clear();
				BatchFeedList = getBatchdata(M_Batch_ID);
				createMainPanel_all();
				enableOK();
			}
		}
		// =========================
		else if (source == BatchField1) {
			ListItem listitemBatch = BatchField1.getSelectedItem();
			KeyNamePair BatchFieldKeyNamePair = null;
			Object BatchFieldvalue = null;

			if (listitemBatch != null) {
				BatchFieldKeyNamePair = (KeyNamePair) listitemBatch.getValue();
				BatchFieldvalue = BatchFieldKeyNamePair.getKey();
				M_Batch_ID_to = Integer.valueOf(BatchFieldvalue + "").intValue();

			}
			// ==moveData
			if (M_Batch_ID_to > 0) {

				BatchFeedListTo.clear();
				BatchFeedListTo = getBatchdata(M_Batch_ID_to);

			}

		}
		// =======================
		else if (source == orgToField) {

			ListItem listitemorgToField = orgToField.getSelectedItem();
			KeyNamePair orgToFieldKeyNamePair = null;
			Object orgToFieldvalue = null;
			ad_warehouseTo_id = 0;
			moveWarehouseField.removeAllItems();

			if (listitemorgToField != null) {
				orgToFieldKeyNamePair = (KeyNamePair) listitemorgToField.getValue();
				orgToFieldvalue = orgToFieldKeyNamePair.getKey();
				AD_OrgTo_ID = Integer.valueOf(orgToFieldvalue + "").intValue();
			}
			KeyNamePair[] keyNamePair = getWareHousesTo("" + AD_OrgTo_ID);

			for (int i = 0; i < keyNamePair.length; i++) {
				moveWarehouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
			}
		} else if (source == moveWarehouseField) {
			ListItem listitemWareHouse = moveWarehouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			locatorToField.removeAllItems();
			// dispose();
			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				ad_warehouseTo_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();

				if (ad_warehouseTo_id > 0) {
					// KeyNamePair[] keyNamePair =
					getToLocators("" + ad_warehouseTo_id);
					/*
					 * locatorToField.removeAllItems(); for (int i = 0; i < keyNamePair.length; i++)
					 * { locatorToField.appendItem(keyNamePair[i].getName(), keyNamePair[i]); }
					 */
					// locatorToFieldvalue= keyNamePair.getKey();
					// M_LocatorTo_ID=Integer.valueOf( locatorToFieldvalue+"").intValue();
				}
			}

		} else if (source == locatorField) {
			ListItem listitemLocator = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue = null;
			// locatorField.removeAllItems();
			productList.clear();
			ProAttribField.removeAllItems();
			m_selectionList.clear();
			ProCategoryField.setSelectedIndex(0);
			ProductField.removeAllItems();
			CtCb.setSelected(false);
			ProAttribField.setEnabled(false);
			ProductField.setEnabled(false);
			ProCategoryField.setEnabled(false);
			avlQty.setEnabled(false);
			moveQty.setEnabled(false);
			dispose();
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				m_locatorfrom_id = Integer.valueOf(locatorFieldvalue + "").intValue();

			}

			// -----m_locatorfrom_id

			if (isSelectionSelected(CtCb)) {

				if (M_Product_Category_ID > 0 && ad_warehouseFrom_id > 0 && m_locatorfrom_id > 0) {
					createMainPanel();
					enableOK();
				}
			} else {
				createMainPanel_all();
				enableOK();
			}

		}
		/*
		 * else if (source == locatorToField) { ListItem listitemToLocator =
		 * locatorToField.getSelectedItem(); KeyNamePair locatorToFieldKeyNamePair =
		 * null; Object locatorToFieldvalue=null; //locatorField.removeAllItems();
		 * //dispose(); if (listitemToLocator != null) { locatorToFieldKeyNamePair =
		 * (KeyNamePair)listitemToLocator.getValue(); locatorToFieldvalue=
		 * locatorToFieldKeyNamePair.getKey(); M_LocatorTo_ID=Integer.valueOf(
		 * locatorToFieldvalue+"").intValue();
		 * 
		 * 
		 * } //--block start if(M_Product_Category_ID>0 && ad_warehouseFrom_id > 0 &&
		 * m_locatorfrom_id>0) { createMainPanel(); enableOK(); }
		 */

		// }
		else if (source == ProCategoryField) {
			if (isSelectionSelected(CtCb)) {
				ListItem listitemCategory = ProCategoryField.getSelectedItem();
				KeyNamePair categoryFieldKeyNamePair = null;
				Object categoryFieldvalue = null;
				// dispose();
				ProAttribField.removeAllItems();
				if (listitemCategory != null) {
					categoryFieldKeyNamePair = (KeyNamePair) listitemCategory.getValue();
					categoryFieldvalue = categoryFieldKeyNamePair.getKey();
					String categoryName = categoryFieldKeyNamePair.getName();
					if (categoryName.compareTo("Finished Goods") == 0) {
						cbVat.setSelected(true);
					}
					M_Product_Category_ID = Integer.valueOf(categoryFieldvalue + "").intValue();

				}
				if (M_Product_Category_ID > 0) {
					// -----------Ayesha
					KeyNamePair[] keyNamePair = getProduct();
					ProductField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						ProductField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					ProAttribField.removeAllItems();
					avlQty.setValue("0");
					moveQty.setValue("0");

					// createMainPanel();
					// enableOK();
					// ----------Ayesha
				}

			}
		}
		// --_Ayesha
		else if (source == ProductField) {
			if (isSelectionSelected(CtCb)) {
				ListItem listprod = ProductField.getSelectedItem();
				KeyNamePair ProductFieldKeyNamePair = null;
				Object ProductFieldvalue = null;
				ProAttribField.removeAllItems();
				avlQty.setValue("0");
				if (listprod != null) {
					ProductFieldKeyNamePair = (KeyNamePair) listprod.getValue();
					ProductFieldvalue = ProductFieldKeyNamePair.getKey();

					Move_M_Product_ID = Integer.valueOf(ProductFieldvalue + "").intValue();
					if (Move_M_Product_ID > 0) {
						moveQty.setValue("0");
						moveQty.setEnabled(true);

						KeyNamePair[] proAttribKeyNamePair = getAttribfrom(Move_M_Product_ID);
						System.out.println("test::::" + proAttribKeyNamePair.length);
						if (proAttribKeyNamePair.length > 1) {
							ProAttribField.setEnabled(true);
							for (int i = 0; i < proAttribKeyNamePair.length; i++) {
								ProAttribField.appendItem(proAttribKeyNamePair[i].getName(), proAttribKeyNamePair[i]);
							}
						} else {
							M_AttributeSetInstanceFrom_ID = 0;
							ProAttribField.setEnabled(false);
							BigDecimal avl = getAvailableQty(Move_M_Product_ID, 0);
							MProduct mp = new MProduct(Env.getCtx(), Move_M_Product_ID, null);
							int precision = mp.getC_UOM().getStdPrecision();
							avl = avl.setScale(precision, BigDecimal.ROUND_DOWN);
							if (avl.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, this, "Not available");
								isEntered = false;
								return;
							}
							avlQty.setValue(avl.toString());
							moveQty.setValue("0");
						}

						/*
						 * BigDecimal avl = getAvailableQty(M_Product_ID);
						 * avlQty.setValue(avl.toString());
						 */
						// --AttributesetInstance
					}
				}
			}
		} else if (source == ProAttribField) {
			if (isSelectionSelected(CtCb)) {
				M_AttributeSetInstanceFrom_ID = 0;
				// ProAttribField.removeAllItems();
				ListItem listitemAttrib = ProAttribField.getSelectedItem();
				KeyNamePair AttribFieldKeyNamePair = null;
				Object AttribFieldvalue = null;
				// dispose();
				if (listitemAttrib != null) {
					AttribFieldKeyNamePair = (KeyNamePair) listitemAttrib.getValue();
					AttribFieldvalue = AttribFieldKeyNamePair.getKey();
					String AttribName = AttribFieldKeyNamePair.getName();

					M_AttributeSetInstanceFrom_ID = Integer.valueOf(AttribFieldvalue + "").intValue();

					if (M_AttributeSetInstanceFrom_ID > 0) {

						moveQty.setValue("0");
						moveQty.setEnabled(true);

						BigDecimal avl = getAvailableQty(Move_M_Product_ID, M_AttributeSetInstanceFrom_ID);
						MProduct mp = new MProduct(Env.getCtx(), Move_M_Product_ID, null);
						int precision = mp.getC_UOM().getStdPrecision();
						avlQty.setValue(avl.setScale(precision, BigDecimal.ROUND_DOWN).toString());
					} /*
						 * else { moveQty.setValue("0"); moveQty.setEnabled(true); BigDecimal avl =
						 * getAvailableQty(Move_M_Product_ID,0); avlQty.setValue(avl.toString()); }
						 */

				}
			}
		} else if (source instanceof Textbox) {
			/*
			 * if(isSelectionSelected(CtCb)) { if(source==moveQty) { ListItem listprod =
			 * ProductField.getSelectedItem(); KeyNamePair ProductFieldKeyNamePair = null;
			 * Object ProductFieldvalue=null; if (listprod != null) {
			 * ProductFieldKeyNamePair = (KeyNamePair)listprod.getValue();
			 * ProductFieldvalue= ProductFieldKeyNamePair.getKey();
			 * 
			 * 
			 * int M_Product_ID=Integer.valueOf( ProductFieldvalue+"").intValue();
			 * if(M_Product_ID >0) { MProduct mp = new MProduct(Env.getCtx(), M_Product_ID,
			 * null);
			 * 
			 * BigDecimal movemntqty=new BigDecimal(moveQty.getValue());
			 * 
			 * if(movemntqty.compareTo(Env.ZERO)<=0) { FDialog.info(m_WindowNo,
			 * this,"Enter valid quantity."); isEntered=false; return; }
			 * 
			 * if(movemntqty.compareTo(Env.ZERO)==1) {
			 * 
			 * if(mp.getM_Product_Category().getM_Product_Category_Parent().getName().equals
			 * ("Egg")) { movemntqty =movemntqty.setScale(0, BigDecimal.ROUND_FLOOR); }
			 * if(mp.getM_Product_Category().getM_Product_Category_Parent().getName().equals
			 * ("Bird")) { movemntqty =movemntqty.setScale(0, BigDecimal.ROUND_FLOOR); }
			 * 
			 * int precision= mp.getC_UOM().getStdPrecision();
			 * movemntqty=movemntqty.setScale(precision,BigDecimal.ROUND_FLOOR );
			 * 
			 * if(movemntqty.compareTo(Env.ZERO)<=0) { FDialog.info(m_WindowNo,
			 * this,"Enter valid quantity."); isEntered=false; return; }
			 * 
			 * BigDecimal availableQty= new BigDecimal( avlQty.getValue()+"") ;
			 * 
			 * if(availableQty.compareTo(movemntqty)<0) { FDialog.info(m_WindowNo,
			 * this,"The product quantity is not available."); isEntered=false; return; }
			 * 
			 * boolean flag = false;
			 * 
			 * 
			 * ListItem listitemAttrib = ProAttribField.getSelectedItem(); KeyNamePair
			 * AttribFieldKeyNamePair = null; Object AttribFieldvalue=null; if
			 * (listitemAttrib != null) { AttribFieldKeyNamePair =
			 * (KeyNamePair)listitemAttrib.getValue(); AttribFieldvalue=
			 * AttribFieldKeyNamePair.getKey(); int
			 * AttributeSetInstanceFrom_ID=Integer.valueOf( AttribFieldvalue+"").intValue();
			 * 
			 * 
			 * if(AttributeSetInstanceFrom_ID>1) { for ( int i=0;i< productList.size();i++)
			 * { Vector <Object> line = (Vector)productList.get(i); int prod_id =
			 * Integer.valueOf(line.get(1)+"").intValue(); int attribute_ID =
			 * Integer.valueOf(line.get(6)+"").intValue(); if(prod_id==M_Product_ID) {
			 * 
			 * if(attribute_ID==AttributeSetInstanceFrom_ID) { line.set(3, movemntqty);
			 * productList.set(i,line); flag=true; break; } } } } } else {
			 * 
			 * for ( int i=0;i< productList.size();i++) { Vector <Object> line =
			 * (Vector)productList.get(i); int prod_id =
			 * Integer.valueOf(line.get(1)+"").intValue(); int attribute_ID =
			 * Integer.valueOf(line.get(6)+"").intValue(); if(prod_id==M_Product_ID) {
			 * 
			 * line.set(3, movemntqty); productList.set(i,line); flag=true; break; } } }
			 * 
			 * 
			 * if(flag==false) { Vector <Object> line = new Vector<Object>();
			 * 
			 * Checkbox cb = new Checkbox(); cb.setSelected(false); cb.setEnabled(true);
			 * 
			 * line.add(mp.getValue()); line.add(M_Product_ID); line.add(mp.getUOMSymbol());
			 * line.add(movemntqty); line.add(mp.getM_Product_Category().getName());
			 * line.add(cb);//(cb); line.add(M_AttributeSetInstanceFrom_ID);
			 * productList.add(line); M_AttributeSetInstanceFrom_ID=0; }
			 * 
			 * 
			 * } } }
			 * 
			 * //avlQty.setValue("0"); //moveQty.setValue("0"); createMainPanel();
			 * enableOK(); //moveQty.setEnabled(false); } }
			 */
		}
		// --end
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			dispose();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
		} else {
			System.out.println(
					"AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");

			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed

	private BigDecimal getAvailableQty(int m_Product_ID, int M_AttributeSetInstanceFrom_ID) {

		BigDecimal qty = Env.ZERO;
		String sql = " SELECT  sum(coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnHand s "
				+ " where  s.AD_Client_ID=" + AD_Client_ID + " and s.m_locator_id = " + m_locatorfrom_id
				+ " and s.m_product_id = " + m_Product_ID + " and s.QtyOnHand>0 " + "and s.M_AttributeSetInstance_ID ="
				+ M_AttributeSetInstanceFrom_ID + " group  by s.M_AttributeSetInstance_ID ";

		System.out.println(sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return qty;
	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		try {
			// Muntasim 23 May 09
			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				// FDialog.error(m_WindowNo, this, "Error", isPeriodOpen);
				// isEntered=false;// 29 July 09
				// return ;
			}

			int M_WareHouseTo_ID = 0;
			if (ad_warehouseTo_id <= 0)// less than or equl
			{

				// FDialog.error(m_WindowNo, this, "FillMandatory", "select Warehouse for
				// movement");
				// return;
			} else {
				M_WareHouseTo_ID = ad_warehouseTo_id;

			}

			/*
			 * getLocatorTo(ad_warehouseFrom_id,AD_Org_ID); if(locatorTo_ID <=0) {
			 * FDialog.error(m_WindowNo, this, "FillMandatory",
			 * "There is no transit location for this organization"); return;
			 * 
			 * }
			 * 
			 * if(M_LocatorTo_ID<0) { FDialog.error(m_WindowNo, this, "Error",
			 * "There is no Gstore location for selected warehouse to"); return; }
			 */
			if (M_Batch_ID_to <= 0) {

				FDialog.error(m_WindowNo, this, "Error", "Select To Batch");
				return;

			}

			if (M_Batch_ID_to <= 0) {

				if (ad_warehouseTo_id <= 0)// less than or equl
				{
					FDialog.error(m_WindowNo, this, "Error", "Select  warehouse to");
					return;
				}
			}

			X_M_Batch batchFrom = new X_M_Batch(Env.getCtx(), M_Batch_ID, null);
			X_M_Batch batchTo = new X_M_Batch(Env.getCtx(), M_Batch_ID_to, null);

			if (batchFrom.getT_CBF_Shed_ID() <= 0) {
				// FDialog.error(m_WindowNo, this, "Error", "Shed ID not found in Batch:
				// "+batchFrom.getValue());
				// return;
			}
			if (batchTo.getT_CBF_Shed_ID() <= 0) {
				// FDialog.error(m_WindowNo, this, "Error", "Shed ID not found in Batch:
				// "+batchTo.getValue());
				// return;
			}

			if (batchFrom.getT_CBF_Shed_ID() > 0 && batchTo.getT_CBF_Shed_ID() > 0) {
				if (batchFrom.getT_CBF_Shed_ID() == batchTo.getT_CBF_Shed_ID()) {
					FDialog.error(m_WindowNo, this, "Error", "Same Shed ID");
					return;
				}
			}

			BigDecimal pAmt = (BigDecimal) paidAmt.getValue();

			if (pAmt != null && pAmt.compareTo(Env.ZERO) == 1) {
				if (paidby_C_Bpartner_ID <= 0) {
					FDialog.error(m_WindowNo, this, "Error", "Please Select Paid By");
					return;
				} else {
					boolean ok = true;
					if (paidby_C_Bpartner_ID == m_C_BPartner_ID) {

					} else if (paidby_C_Bpartner_ID == m_C_BPartner_ID_to) {

					} else {
						ok = false;
					}
					if (ok == false) {
						FDialog.error(m_WindowNo, this, "Error",
								"Paid by Farmer should be 'Farmer to' or 'Farmer from' ");
						return;
					}

				}
			}

			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalMovementQty = Env.ZERO;
			String productName = "";
			MProduct product1 = null;
			String givenMovementList_msg = "<b><font size=1>Confirm Movement Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Product Category</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Product UOM</font></td>" +
					// "<td BGCOLOR='#C0C0C0'><font size=1>AttributFrom</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>AvailQty</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Movement Quantity</font></td>" + "</tr>";

			// Locator To

			HashMap moveMap = new HashMap(); // 12 Oct 09
			/*
			 * if(isSelectionSelected(CtCb)) { moveMap.clear(); if(productList.size()>0) {
			 * for (int i=0; i<productList.size() ; i++) {
			 * 
			 * Vector prLine=(Vector)productList.get(i);
			 * 
			 * int prod_id = Integer.valueOf(prLine.get(1)+"").intValue(); int attrib_id =
			 * Integer.valueOf(prLine.get(6)+"").intValue(); BigDecimal availableQty=
			 * getAvailableQty(prod_id,attrib_id) ; //(BigDecimal)prLine.get(2); //
			 * WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i); BigDecimal
			 * movementqty=new BigDecimal(prLine.get(3)+""); MProduct mp = new
			 * MProduct(Env.getCtx(), prod_id, null); int precision=
			 * mp.getC_UOM().getStdPrecision();
			 * availableQty=availableQty.setScale(precision, BigDecimal.ROUND_DOWN);
			 * MAttributeSetInstance attributesetinstancefrom=null; if(attrib_id>0) {
			 * attributesetinstancefrom = new MAttributeSetInstance(Env.getCtx(), attrib_id,
			 * null); } if(movementqty == null) { FDialog.error(m_WindowNo, this, "Error",
			 * "Please give the movement quantity"); isEntered=false;// 29 July 09 return; }
			 * if(movementqty.compareTo(Env.ZERO)<=0) { FDialog.error(m_WindowNo, this,
			 * "Error",
			 * "Movement qty can not be less than/equal Zero .["+product1.getName()+"-"+
			 * product1.getValue()+""+"]"); isEntered=false;// 29 July 09 return; }
			 * if(availableQty.compareTo(movementqty)<0) { FDialog.info(m_WindowNo,
			 * this,"The product quantity is not available."); isEntered=false; return; }
			 * //MProduct mp= new MProduct(Env.getCtx(),prod_id,null); String uom =
			 * prLine.get(2)+""; String cat = prLine.get(4)+"";
			 * givenMovementList_msg=givenMovementList_msg+"" + "<tr>" +
			 * "<td BGCOLOR='#87AFC7'><font size=-3>"+cat+"</font></td>" +
			 * "<td BGCOLOR='#87AFC7'><font size=-3>"+mp.getName()+"["+mp.getValue()+"]"+
			 * "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=-3>"+uom+"</font></td>" ;
			 * if(attributesetinstancefrom !=null) {
			 * givenMovementList_msg=givenMovementList_msg+
			 * "<td BGCOLOR='#FFFF00'><font size=-3>"+attributesetinstancefrom.
			 * getDescription()+"</font></td>" ; }else {
			 * givenMovementList_msg=givenMovementList_msg+
			 * "<td BGCOLOR='#FFFF00'><font size=-3></font></td>" ; }
			 * 
			 * //"<td><font size=-2>"+attributesetinstancefrom.getDescription()+
			 * "</font></td>" + givenMovementList_msg=givenMovementList_msg+
			 * "<td BGCOLOR='#4E9258' ><font size=-3>"+availableQty+"</font></td>" +
			 * "<td BGCOLOR='#66FFCC' ><font size=-3>"+movementqty+"</font></td>" + "</tr>";
			 * Vector v=new Vector(); BigDecimal sumQty=Env.ZERO; BigDecimal
			 * qty2=movementqty; if(moveMap.containsKey(""+prod_id)) {
			 * v=(Vector)moveMap.get(""+prod_id); BigDecimal qty1=Env.ZERO;
			 * qty1=(BigDecimal)v.get(1); sumQty=qty1.add(qty2); v.set(1,sumQty); } else {
			 * sumQty=qty2; v.add(0, mp.getValue()); v.add(1,sumQty);
			 * moveMap.put(""+prod_id, v); } } } else {
			 * 
			 * FDialog.error(m_WindowNo, this, "Error",
			 * "No record has been selected.Please click on Cancel to exit.");
			 * isEntered=false;// 29 July 09 return; } }else {
			 */
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					Vector prLine = (Vector) productList.get(i);
					BigDecimal availableQty = (BigDecimal) prLine.get(1);
					WNumberEditor mov_Qty = (WNumberEditor) numberBox.get(i);
					BigDecimal movemntqty = (BigDecimal) mov_Qty.getValue();
					// int M_AttributeSetInstance_ID=
					// ((Integer)m_attributesetInsList.get(i)).intValue();

					if (movemntqty == null) {
						FDialog.error(m_WindowNo, this, "Error", "Please give the movement quantity");
						isEntered = false;// 29 July 09
						return;
					}

					if (availableQty.compareTo(movemntqty) < 0) {
						FDialog.info(m_WindowNo, this, "The product quantity is not available.");
						isEntered = false;
						return;
					}
					if (movemntqty.compareTo(Env.ZERO) <= 0) {
						FDialog.info(m_WindowNo, this, "The product quantity is not available.");
						isEntered = false;
						return;
					}

				}

			}
			// }

			// productList.clear();
			// productList=this.getProductListWithOutAttribute(AD_Org_ID,m_locatorfrom_id);

			/*
			 * for (int i=0; i<m_selectionList.size() ; i++) { if
			 * (isSelectionSelected(m_selectionList.get(i))) { Vector
			 * prLine=(Vector)productList.get(i); BigDecimal
			 * availableQty=(BigDecimal)prLine.get(2); WNumberEditor mov_Qty =
			 * (WNumberEditor)numberBox.get(i); BigDecimal
			 * movemntqty=(BigDecimal)mov_Qty.getValue();
			 * 
			 * if(movemntqty == null) { FDialog.error(m_WindowNo, this, "Error",
			 * "Please give the movement quantity"); isEntered=false;// 29 July 09 return; }
			 * 
			 * if(availableQty.compareTo(movemntqty)<0) { FDialog.info(m_WindowNo,
			 * this,"The product quantity is not available."); isEntered=false; return; }
			 * 
			 * }
			 * 
			 * }
			 */
			// if(!isSelectionSelected(CtCb)) {
			moveMap = new HashMap(); // 12 Oct 09
			// validations
			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isAtLeastOneSelected = true;
					int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
					productName = product1.getName();

					WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
					String valueQty = movQty.getValue() + "";
					BigDecimal movementQty = (BigDecimal) movQty.getValue();

					if (movementQty == null) {
						FDialog.error(m_WindowNo, this, "Error", "Please give the movement quantity");
						isEntered = false;// 29 July 09
						return;
					}

					TotalMovementQty = TotalMovementQty.add(movementQty);

					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

					TotalQty = Env.ZERO;
					TotalQty = TotalQty.add(movementQty);

					if (movementQty.compareTo(m_AvlQty) == 1) {
						FDialog.error(m_WindowNo, this, "Error", "Movement qty must be less than/equal avlQty .["
								+ product1.getName() + "-" + product1.getValue() + "" + "]");
						isEntered = false;// 29 July 09
						return;
					}
					if (movementQty.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, this, "Error", "Movement qty can not be less than/equal Zero .["
								+ product1.getName() + "-" + product1.getValue() + "" + "]");
						isEntered = false;// 29 July 09
						return;
					}

					/*
					 * givenMovementList_msg=givenMovementList_msg+"" + "<tr>" +
					 * "<td><font size=-2>"+productName+"["+product1.getValue()+"]"+"</font></td>" +
					 * "<td><font size=-2>"+m_AvlQty+"</font></td>" +
					 * "<td><font size=-2>"+movementQty+"</font></td>" + "</tr>";
					 */
					// 12 Oct 09
					Vector v = new Vector();
					BigDecimal sumQty = Env.ZERO;
					BigDecimal qty2 = movementQty;
					if (moveMap.containsKey("" + M_Product_ID1)) {
						v = (Vector) moveMap.get("" + M_Product_ID1);
						BigDecimal qty1 = Env.ZERO;
						qty1 = (BigDecimal) v.get(1);
						sumQty = qty1.add(qty2);
						v.set(1, sumQty);
					} else {
						sumQty = qty2;
						v.add(0, product1.getValue());
						v.add(1, sumQty);
						moveMap.put("" + M_Product_ID1, v);
					}

					// int attrib_id= ((Integer)m_attributesetInsList.get(i)).intValue();
//
					// MAttributeSetInstance attributesetinstancefrom=null;
					// if(attrib_id>0) {
					// attributesetinstancefrom = new MAttributeSetInstance(Env.getCtx(), attrib_id,
					// null);
					// }
					String cat = m_CatList.get(i) + "";
					String uom = m_UOMList.get(i) + "";

					int precision = product1.getC_UOM().getStdPrecision();
					movementQty = movementQty.setScale(precision, BigDecimal.ROUND_FLOOR);

					givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#87AFC7'><font size=-3>"
							+ cat + "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=-3>" + product1.getName() + "["
							+ product1.getValue() + "]" + "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=-3>" + uom
							+ "</font></td>";
					/*
					 * if(attributesetinstancefrom !=null) {
					 * givenMovementList_msg=givenMovementList_msg+
					 * "<td BGCOLOR='#FFFF00'><font size=-3>"+attributesetinstancefrom.
					 * getDescription()+"</font></td>" ; }else {
					 * givenMovementList_msg=givenMovementList_msg+
					 * "<td BGCOLOR='#FFFF00' ><font size=-3></font></td>" ; }
					 */
					// "<td><font size=-2>"+attributesetinstancefrom.getDescription()+"</font></td>"
					// +
					givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#4E9258' ><font size=-3>" + m_AvlQty
							+ "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-3>" + movementQty + "</font></td>"
							+ "</tr>";
				}
			}
			// if no row selected
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, this, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}
			// }

			// 12 Oct 09
			BigDecimal qty3 = Env.ZERO;
			givenMovementList_msg = givenMovementList_msg + "<tr><td colspan=4>";
			Set entries = moveMap.entrySet();
			Iterator it = entries.iterator();
			while (it.hasNext()) {
				Map.Entry entry = (Map.Entry) it.next();
				Vector v1 = new Vector();
				v1 = (Vector) entry.getValue();
				String prodVal = (String) v1.get(0);
				BigDecimal qty1 = (BigDecimal) v1.get(1);
				String str = prodVal + ":" + qty1;

				qty1.setScale(2, BigDecimal.ROUND_DOWN);
				df.setMaximumFractionDigits(3);
				df.setMinimumFractionDigits(1);
				df.setGroupingUsed(false);

				givenMovementList_msg = givenMovementList_msg + "" + "<tr >" + "<td BGCOLOR='#87AFC7'><font size=-2>"
						+ prodVal + "</font></td>" + "<td BGCOLOR='#FFFF00'><font size=-2>" + qty1 + "</font></td>"
						+ "</tr>";
				qty3 = qty3.add(qty1);
			}

			givenMovementList_msg = givenMovementList_msg + "</td></tr>";
			givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td ><font size=-2>GrandTotal:</font></td>"
					+ "<td colspan=3><font size=-1><center>Product:<b>" + qty3 + "</center></b></font></td>" + "</tr>"
					+ "";

			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>";

			try {
				FDialog.ask(m_WindowNo, this, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							// 12 July 09
							if (!isSave) {
								try {
									cmd_save();
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							} else {
								info = "Record Already Saved.";
								FDialog.info(m_WindowNo, (Component) this, info);
							}
							isEntered = false;// 29 July 09

						} else {
							isEntered = false;// 29 July 09
							return;
						}
						//
						try {
							SessionManager.getAppDesktop().closeActiveWindow();
						} catch (Exception e3) {
							System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
						}
						if (isSave) {
							if (info != null && !info.equals("")) {
								FDialog.info(m_WindowNo, (Component) this, info);
							}
						} else {
							if (info != null && !info.equals("")) {
								FDialog.error(m_WindowNo, (Component) this, "Rollbacked:", info);
								info = "";
							}
						}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}

			/*
			 * boolean ask=FDialog.ask(m_WindowNo, this, givenMovementList_msg); if(ask) {
			 * // 12 July 09 if(!isSave) { cmd_save(); } else {
			 * info="Record Already Saved."; FDialog.info(m_WindowNo, this, info); }
			 * isEntered=false;// 29 July 09 } else { isEntered=false;// 29 July 09 return;
			 * } // try { SessionManager.getAppDesktop().closeActiveWindow(); } catch
			 * (Exception e3) {
			 * System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
			 * } if(isSave) { if(info !=null && !info.equals("")) { //01 Sep 09
			 * FDialog.info(m_WindowNo, this, info); } } else{ if(info !=null &&
			 * !info.equals("")) { FDialog.error(m_WindowNo, this,
			 * "Rollbacked:",info);info=""; } }
			 */

		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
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

		if (!isSelectionSelected(CtCb)) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (source == m_selectionList.get(i)) {
					boolean selected = isSelectionSelected(source);

					WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
					movQty.setReadWrite(selected);
					return;
				}
			}
		} else {

			for (int i = 0; i < m_selectionList.size(); i++) {
				if (source == m_selectionList.get(i)) {
					boolean selected = isSelectionSelected(source);

					// WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					// movQty.setReadWrite(selected);
					if (selected) {
						int loc = i;
						try {
							FDialog.ask(m_WindowNo, this, "", "Do you want to delete ?", new Callback<Boolean>() {

								@Override
								public void onCallback(Boolean result) {
									if (result) {
										try {
											m_selectionList.remove(loc);
											productList.remove(loc);

											createMainPanel();
											enableOK();
										} catch (Exception e) {
											// TODO: handle exception
										}
									} else {
										Checkbox cb = (Checkbox) source;
										cb.setSelected(false);
										createMainPanel();
										enableOK();
										return;
									}
								}
							});
						} catch (Exception e) {

						}
					}

					return;
				}
			}
		}

		if (source == CtCb) {
			boolean selected = isSelectionSelected(source);
			if (selected) {
				ProCategoryField.setEnabled(selected);
				ProAttribField.setEnabled(selected);
				ProductField.setEnabled(selected);
				avlQty.setEnabled(selected);
				moveQty.setEnabled(selected);
				dateRangecb.setSelected(false);
				productList.clear();
				ProAttribField.removeAllItems();
				m_selectionList.clear();
				ProCategoryField.setSelectedIndex(0);
				ProductField.removeAllItems();
				moveQty.setValue("0");
				avlQty.setValue("0");
				// avlQty.setReadonly(true);
				createMainPanel();
				enableOK();

			} else {
				ProCategoryField.setEnabled(selected);
				ProAttribField.setEnabled(selected);
				ProductField.setEnabled(selected);
				avlQty.setEnabled(selected);
				moveQty.setEnabled(selected);
				moveQty.setValue("0");
				avlQty.setValue("0");
				productList.clear();
				ProAttribField.removeAllItems();
				m_selectionList.clear();
				ProCategoryField.setSelectedIndex(0);
				ProductField.removeAllItems();
				dateRangecb.setSelected(false);
				///
				createMainPanel_all();
				enableOK();

			}
		}

		if (source == dateRangecb) {
			if (isSelectionSelected(CtCb)) {
				dateRangecb.setSelected(false);
			} else {
				if (isSelectionSelected(source)) {
					createMainPanel_all();
					enableOK();
				} else {
					createMainPanel_all();
					enableOK();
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
		save_Move();
		// return isSave;
	} // cmd_save

	private void save_Move() throws Exception {

		// get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		// Organization
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
		// int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();

		// Locator To
		int M_WareHouseTo_ID = 0;
		Object moveWarehouseFieldvalue = null;
		// ListItem moveWarehouseFieldvalueListitem =
		// moveWarehouseField.getSelectedItem();
		KeyNamePair moveOrgKeyNamePair = null;
		/*
		 * if (moveWarehouseFieldvalueListitem != null) { moveOrgKeyNamePair =
		 * (KeyNamePair)moveWarehouseFieldvalueListitem.getValue();
		 * moveWarehouseFieldvalue= moveOrgKeyNamePair.getKey(); }
		 */
		if (moveWarehouseFieldvalue != null) {
			M_WareHouseTo_ID = Integer.valueOf(moveWarehouseFieldvalue + "").intValue();
		}

		if (ad_warehouseTo_id <= 0)// less than or equl
		{
			// FDialog.error(m_WindowNo, this, "FillMandatory", "select warehouse for
			// movement");
			// return;
		} else {
			M_WareHouseTo_ID = ad_warehouseTo_id;

		}

		/*
		 * getLocatorTo(ad_warehouseFrom_id,AD_Org_ID); if(locatorTo_ID <=0) {
		 * FDialog.error(m_WindowNo, this, "FillMandatory",
		 * "There is no transit location for this organization"); return;
		 * 
		 * }
		 */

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

		/*
		 * if(isSelectionSelected(CtCb)) { for (int i=0; i<productList.size() ; i++) {
		 * 
		 * Vector prLine=(Vector)productList.get(i);
		 * 
		 * int prod_id = Integer.valueOf(prLine.get(1)+"").intValue(); int attrib_id =
		 * Integer.valueOf(prLine.get(6)+"").intValue(); BigDecimal availableQty=
		 * getAvailableQty(prod_id,attrib_id) ; //(BigDecimal)prLine.get(2); //
		 * WNumberEditor mov_Qty = (WNumberEditor)numberBox.get(i); MProduct mp = new
		 * MProduct(Env.getCtx(), prod_id, null); int precision=
		 * mp.getC_UOM().getStdPrecision();
		 * availableQty=availableQty.setScale(precision, BigDecimal.ROUND_DOWN);
		 * BigDecimal movementqty=new BigDecimal(prLine.get(3)+"");
		 * if(availableQty.compareTo(movementqty)<0) { FDialog.info(m_WindowNo,
		 * this,"The product quantity is not available."); isEntered=false; return; }
		 * if(movementqty.compareTo(Env.ZERO)<=0) { FDialog.info(m_WindowNo,
		 * this,"The product quantity is not available."); isEntered=false; return; }
		 * 
		 * }
		 * 
		 * } //
		 * productList=this.getProductListWithOutAttribute(AD_Org_ID,m_locatorfrom_id);
		 * else {
		 */
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				Vector prLine = (Vector) productList.get(i);
				BigDecimal availableQty = (BigDecimal) prLine.get(1);
				WNumberEditor mov_Qty = (WNumberEditor) numberBox.get(i);
				BigDecimal movementqty = (BigDecimal) mov_Qty.getValue();
				if (availableQty.compareTo(movementqty) < 0) {
					FDialog.info(m_WindowNo, this, "The product quantity is not available.");
					isEntered = false;
					return;
				}
				if (movementqty.compareTo(Env.ZERO) <= 0) {
					FDialog.info(m_WindowNo, this, "The product quantity is not available.");
					isEntered = false;
					return;
				}

			}

		}
		// }

		try {
			trx = Trx.get(Trx.createTrxName(trxName), true);
			System.out.println("WIcecreamMovement.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();
			System.out.println("IsTransaction Active: " + trx.isActive());

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				boolean is_save = true;
				boolean paidAmtentered = false;

				BigDecimal pAmt = (BigDecimal) paidAmt.getValue();

				boolean savepaidAmt = false;
				boolean savepaidAmt2 = false;

				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						// insert product componenets
						WNumberEditor movQty1 = (WNumberEditor) numberBox.get(i);
						BigDecimal MovementQty = (BigDecimal) movQty1.getValue();
						int M_Product_ID = ((Integer) m_productList.get(i)).intValue();

						String m_AvlQty_str = (String) m_AvlQtyList.get(i);
						BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

						String descriptn = "";
						descriptn = (String) description.getValue();
						// int C_DocType_ID=0;
						MProduct product = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());

						WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
						BigDecimal movementQty = (BigDecimal) movQty.getValue();

						BigDecimal marketprice = getMarketprice(M_Batch_ID, M_Product_ID);

						if (is_save == true) {

							// ---into batchline from
							X_M_BatchLine bline = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
							bline.setM_Batch_ID(M_Batch_ID);
							bline.setMoveProductType("IFT");
							bline.setMovementQty(movementQty.negate());
							bline.setQtyOnHand(movementQty.negate());
							bline.setM_Product_ID(M_Product_ID);
							bline.setMovementDate(DateTrx);
							bline.setpcode(product.getValue());
							// bline.setBatchFrom(M_Batch_ID+"");

							if (m_C_BPartner_ID == paidby_C_Bpartner_ID && pAmt.compareTo(Env.ZERO) == 1
									&& paidAmtentered == false) {
								// bline.setBPCode(bpcode);
								bline.setPaidAmt(pAmt);
								paidAmtentered = true;
								// bline.setC_BPartner_ID(m_C_BPartner_ID);
								// savepaidAmt=true;

							}

							if (marketprice != null && marketprice.compareTo(Env.ZERO) == 1) {

								bline.setMarketPrice(marketprice);
							}

							if (!bline.save()) {
								is_save = false;
								System.out.println("QtyOnhand not updated for IFT Product");
								info = info + " QtyOnhand not updated for IFT Product " + product.getValue();
							} else {

								/*
								 * ============UpdateBAtchLine for(int k=0;k<BatchFeedList.size();k++) { Vector
								 * productLine1=(Vector)BatchFeedList.get(k); int prod_ID =
								 * Integer.valueOf(productLine1.get(0)+"").intValue(); if(prod_ID==M_Product_ID)
								 * { int bLine_ID = Integer.valueOf(productLine1.get(1)+"").intValue();
								 * X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(),
								 * bLine_ID,get_TrxName());
								 * batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(movementQty));
								 * System.out.println(" Qty: "+batchln.getQtyOnHand()); if(!batchln.save()) {
								 * is_save=false; System.out.println("QtyOnhand not updated for IFT Product");
								 * info=info+" QtyOnhand not updated for IFT Product "+product.getValue(); }
								 * break; } }
								 */
								info = " Product movement completed\n";

							}

							// ---into batchline from
							if (M_Batch_ID_to > 0 && is_save) {
								X_M_BatchLine bline2 = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
								bline2.setM_Batch_ID(M_Batch_ID_to);
								bline2.setMoveProductType("IFT");
								bline2.setMovementQty(movementQty);
								bline2.setQtyOnHand(movementQty);
								bline2.setM_Product_ID(M_Product_ID);
								bline2.setRef_M_BatchLine_ID(bline.getM_BatchLine_ID());
								bline2.setMovementDate(DateTrx);
								bline2.setpcode(product.getValue());
								//// bline2.setBatchFrom(M_Batch_ID+"");
								// bline2.setBatchFrom(M_Batch_ID_to+"");
								if (m_C_BPartner_ID_to == paidby_C_Bpartner_ID && pAmt.compareTo(Env.ZERO) == 1
										&& paidAmtentered == false) {
									// bline2.setBPCode(bpcode);
									bline2.setPaidAmt(pAmt);
									paidAmtentered = true;
									// bline2.setC_BPartner_ID(m_C_BPartner_ID_to);
									// savepaidAmt2=true;
								}

								if (marketprice != null && marketprice.compareTo(Env.ZERO) == 1) {

									bline2.setMarketPrice(marketprice);
								}

								if (!bline2.save()) {
									is_save = false;
									System.out.println("QtyOnhand not updated for IFT Product");
									info = info + " QtyOnhand not updated for IFT Product " + product.getValue();
								} else {
									bline.setRef_M_BatchLine_ID(bline2.getM_BatchLine_ID());
									if (!bline.save()) {
										is_save = false;
										System.out.println("QtyOnhand not updated for IFT Product");
										info = info + " QtyOnhand not updated for IFT Product " + product.getValue();
									} else {
										info = " Product movement completed\n";
									}

									/*
									 * //============UpdateBAtchLine boolean isExist =false; for(int
									 * k=0;k<BatchFeedListTo.size() && is_save ;k++) { Vector
									 * productLine1=(Vector)BatchFeedListTo.get(k); int prod_ID =
									 * Integer.valueOf(productLine1.get(0)+"").intValue(); if(prod_ID==M_Product_ID)
									 * { isExist=true; int bLine_ID =
									 * Integer.valueOf(productLine1.get(1)+"").intValue(); X_M_BatchLine batchln =
									 * new X_M_BatchLine(Env.getCtx(), bLine_ID,get_TrxName());
									 * batchln.setQtyOnHand(batchln.getQtyOnHand().add(movementQty));
									 * System.out.println("FeedQty: "+batchln.getQtyOnHand()); if(!batchln.save()) {
									 * is_save=false; System.out.println("QtyOnhand not updated for IFT Product");
									 * info=info+" QtyOnhand not updated for IFT Product "+product.getValue(); }
									 * break; } }
									 * 
									 * if(isExist ==false) {
									 * 
									 * String category ="";
									 * 
									 * if(product.getM_Product_Category().getName().equals("Vaccine") ||
									 * product.getM_Product_Category().getName().equals("Medicine") ||
									 * product.getM_Product_Category().getName().equals("Chemical") ) {
									 * category=product.getM_Product_Category().getName(); } else{
									 * if(product.getM_Product_Category().getM_Product_Category_Parent_ID()>0) {
									 * category=(product.getM_Product_Category().getM_Product_Category_Parent()).
									 * getName(); } }
									 * 
									 * X_M_BatchLine bl = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
									 * bl.setM_Batch_ID(M_Batch_ID_to); bl.setMoveProductType(category);
									 * bl.setMovementQty(movementQty); bl.setQtyOnHand(movementQty);
									 * bl.setM_Product_ID(M_Product_ID); bl.setMovementDate(DateTrx); if(!bl.save())
									 * { is_save=false; System.out.println("QtyOnhand not updated for IFT Product");
									 * info=info+" QtyOnhand not updated for IFT Product "+product.getValue(); } }
									 */

								}
							}
						}
					}
					// }
				} // line selected
				// } // for all bom lines

				System.out.println("WIcecreamMovement.java=====before commite 11");
				// before commit....checking....
				if (is_save == true) {

					trx.commit();
					isSave = true;
					System.out.println("WIcecreamMovement.java=====commited 11");
					// String in="<font color=blue face=verdana>Make sure your printer is
					// ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					isSave = true;
					// boolean ask1=FDialog.ask(m_WindowNo, this, in);
					// if(ask1)
					// {
					// printReport(mMovement.getDocumentNo());
					// }
				} else {
					System.out.println("Product Movement is not saved ");
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";

				}
				// }

			} else { // Transaction is not active
				System.out.println("Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}

		} catch (Exception e) {
			System.out.println("Organization Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "
					+ e.getMessage());
			isSave = false;
			System.out.println("Excep" + e.getMessage());
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			// No Production order created
			info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		} finally {
			if (trx != null)
				trx.close();
		}

	}

	private int getm_attributesetInsFromIdfromBatch(int m_Batch_ID) {
		int M_AttributeSetInstance_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT M_AttributeSetInstance_ID from M_BatchLine where M_Batch_ID = " + m_Batch_ID
				+ " and ad_client_id =" + AD_Client_ID + " and moveproducttype ='Bird' ");
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				M_AttributeSetInstance_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp" + e.getMessage());
		}

		return M_AttributeSetInstance_ID;
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	// public boolean printReport(String documentno) {
	public boolean printReport(int M_Movement_ID) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
		// + "WHERE Name='KFI Challan Report' ";
				+ "WHERE Name='Stock Transfer Challan Print Format' ";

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
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocNO");
			// para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			// para.setP_String(documentno);
			// para.setInfo(documentno);
			// para.setP_String(documentno);
			// para.setInfo(M_Movement_ID);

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
		m_pi.setRecord_ID(M_Movement_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	int m_C_BPartner_ID = 0;
	int m_C_BPartner_ID_to = 0;
	int paidby_C_Bpartner_ID = 0;

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		// System.out.println("name::"+name);
		if (value == null) {
			AD_Org_ID = 0;
		}

		else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
					/*
					 * KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
					 * wareHouseField.removeAllItems(); locatorField.removeAllItems(); dispose();
					 * for (int i = 0; i < keyNamePair.length; i++) {
					 * wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					 * //moveWarehouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]); }
					 */
				} else {
					AD_Org_ID = 0;
				}
			} else if (((String) name).equals("M_Warehouse_ID")) {

				ad_warehouseTo_id = Integer.parseInt(("" + value));

				if (ad_warehouseTo_id > 0) {
					KeyNamePair[] keyNamePair = getLocators("" + ad_warehouseTo_id);
					locatorToField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						locatorToField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}

			} else if (name.equals("paidPayAmt")) {

				BigDecimal pAmt = (BigDecimal) paidAmt.getValue();

				BigDecimal number2000 = new BigDecimal(2000);

				if (pAmt.compareTo(number2000) == 1) {
					paidAmt.setValue("0");
					FDialog.error(m_WindowNo, this, "Enterd Amount cannot be greater than 2000 BDT");
					isEntered = false;
					return;
				}

			}

			else if (name.equals("C_BPartner_ID")) {

				if (source == bpartnerSearch) {
					bpartnerSearch.setValue(value);
					m_C_BPartner_ID = 0;
					if (value != null) {
						m_C_BPartner_ID = ((Integer) value).intValue();//

						if (m_C_BPartner_ID > 0) {

							loadBatch();
							createMainPanel_all();
							enableOK();
							return;
						} else {
							// error
						}
					}
				} else if (source == bpartnerSearch1) {
					bpartnerSearch1.setValue(value);
					m_C_BPartner_ID_to = 0;
					if (value != null) {
						m_C_BPartner_ID_to = ((Integer) value).intValue();//

						if (m_C_BPartner_ID_to > 0) {

							loadBatch1();
							return;
						} else {
							// error
						}
					}

				} else {
					paidBybpartnerSearch.setValue(value);
					paidby_C_Bpartner_ID = 0;
					if (value != null) {
						paidby_C_Bpartner_ID = ((Integer) value).intValue();//

						boolean ok = true;
						if (paidby_C_Bpartner_ID == m_C_BPartner_ID) {

						} else if (paidby_C_Bpartner_ID == m_C_BPartner_ID_to) {

						} else {
							ok = false;
						}
						if (ok == false) {
							FDialog.error(m_WindowNo, this, "Error",
									"Paid by Farmer should be 'Farmer to' or 'Farmer from' ");
							return;
						}
					}
				}

			} else if (name.equals("productAmt")) {

				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						Vector prLine = (Vector) productList.get(i);

						WNumberEditor mov_Qty = (WNumberEditor) numberBox.get(i);
						WNumberEditor num = (WNumberEditor) source;

						System.out.println(num.getComponent() + " " + mov_Qty.getComponent());

						if (num.getComponent() == mov_Qty.getComponent()) {
							int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
							MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
							BigDecimal movementQty = (BigDecimal) mov_Qty.getValue();
							BigDecimal m_AvlQty = (BigDecimal) prLine.get(1);

							int precision = product1.getC_UOM().getStdPrecision();
							movementQty = movementQty.setScale(precision, BigDecimal.ROUND_FLOOR);
							mov_Qty.setValue(movementQty);
							if (movementQty == null) {
								FDialog.error(m_WindowNo, this, "Error", "Please give the movement quantity");
								mov_Qty.setValue(Env.ZERO);
								isEntered = false;// 29 July 09
								return;
							}

							if (movementQty.compareTo(m_AvlQty) == 1) {
								FDialog.error(m_WindowNo, this, "Error",
										"Movement qty must be less than/equal avlQty .[" + product1.getName() + "-"
												+ product1.getValue() + "" + "]");
								mov_Qty.setValue(Env.ZERO);
								isEntered = false;// 29 July 09
								return;
							}
							if (movementQty.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, this, "Error",
										"Movement qty can not be less than/equal Zero .[" + product1.getName() + "-"
												+ product1.getValue() + "" + "]");

								mov_Qty.setValue(Env.ZERO);
								isEntered = false;// 29 July 09
								return;
							}
							mov_Qty.setValue(movementQty);
						}

					}
				}
			}
		}

	} // vetoableChange

	private void loadBatch() {
		BatchField.removeAllItems();
		M_Batch_ID = 0;
		KeyNamePair[] BatchKeyNamePair = getBatch(m_C_BPartner_ID);
		BatchField.setRows(1);
		BatchField.setMold("select");
		BatchField.setStyle("width:220px");

		for (int i = 0; i < BatchKeyNamePair.length; i++) {
			BatchField.appendItem(BatchKeyNamePair[i].getName(), BatchKeyNamePair[i]);
		}
		// ===============
		if (BatchKeyNamePair.length < 2) {
			FDialog.error(m_WindowNo, this, "No Active Batch Found");
			isEntered = false;
			return;

		}

	}

	private void loadBatch1() {
		BatchField1.removeAllItems();
		KeyNamePair[] BatchKeyNamePair = getBatch(m_C_BPartner_ID_to);
		BatchField1.setRows(1);
		BatchField1.setMold("select");
		BatchField1.setStyle("width:220px");

		for (int i = 0; i < BatchKeyNamePair.length; i++) {
			BatchField1.appendItem(BatchKeyNamePair[i].getName(), BatchKeyNamePair[i]);
		}
		// ===============
		if (BatchKeyNamePair.length < 2) {
			FDialog.error(m_WindowNo, this, "No Active Batch Found");
			isEntered = false;
			return;

		}
	}

	private KeyNamePair[] getBatch(int m_C_BPartner_ID) {

		String sql = "" + "SELECT b.M_Batch_ID,b.Value "// ||'-' ||bp.name||'-'|| b.district ||'-'||b.line|| '[' ||
														// split_part(b.startdate::text,' ',1)||']' ) as value "
				+ "   FROM  M_Batch  b" + " join C_BPartner bp on(bp.C_BPartner_ID =b.C_BPartner_ID) "
				+ "WHERE b.C_BPartner_ID=" + m_C_BPartner_ID + " AND b.isclosed ='N' " + " ORDER BY b.Value"; // 17 June
																												// 09
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}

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

	/**
	 * Check if Line is created
	 * 
	 * @author Muntasim
	 * @date 01 Sep 09
	 */
	private boolean isLineCreated(int headerId) throws Exception {
		boolean isCreated = false;

		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT" + " M_MovementLine_ID " + " FROM M_MovementLine" + " WHERE " + " M_Movement_ID=" + headerId
				+ "" + "");
		// System.out.println("isLineCreated sql::"+sql.toString());
		// log.fine("isLineCreated SQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				isCreated = true;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return isCreated;
	}

	/*
	 * @date 01 Sep 09 Delete alll the records as an error has been occured.
	 * 
	 */
	private boolean deleteAllRecords() throws Exception {
		boolean retVal = false;
		try {
			String sql = "";
			sql = " DELETE  FROM M_MovementLine " + " WHERE M_Movement_ID in " + "(" + M_Movement_ID + ")";
			System.out.println("sql::" + sql);
			DB.executeUpdate(sql, null);
			sql = " DELETE  FROM M_Movement" + " WHERE M_Movement_ID in " + "(" + M_Movement_ID + ")";
			System.out.println("sql::" + sql);
			DB.executeUpdate(sql, null);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return retVal;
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
	 * Muntasim 21 Dec 09
	 * 
	 */
	public void clearSelection() {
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

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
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

	private ArrayList product_AttributeIns_ID(int m_pro_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1 = "";

		BigDecimal zero = Env.ZERO;
		sql = new StringBuffer("");
		sql.append("SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, " +
		// "coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// end) ,0) AS QtyAvailable " + //blocked on 25-04-2019
				"coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  " + // ====added on 25-04-2019 by Shusmita
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ "WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id + " and s.M_locator_ID = "
				+ m_locatorfrom_id +
				// " and asi.M_AttributeSetInstance_ID!=0"+ //--Ayesha
				// " and s.qtyonhand!=0 "+
				"  and s.qtyonhand > 0 " + " group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
				+ "order by asi.guaranteedate");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(3).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));

					System.out.println("order Product----------------------" + line);
					data.add(line);
				}

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;

	}

	private void getLocatorTo(int warehouse_id, int AD_Org_ID) {
		// String sql = "" +"select m_locator_id from m_locator where
		// m_warehouse_id="+warehouse_id;

		String sql = " " + " SELECT loc.m_locator_id,loc.value  from m_locator as loc "
				+ " join m_warehouse as warehouse on (warehouse.m_warehouse_id = loc.m_warehouse_id) " +
				// " where loc.isActive='Y' AND warehouse.isintransit = 'Y' and
				// warehouse.ad_org_id = '"+AD_Org_ID+"'"+
				" where loc.isActive='Y' AND loc.isintransit = 'Y' and warehouse.ad_org_id = '" + AD_Org_ID + "' "
				+ " and warehouse.m_warehouse_id = " + warehouse_id + " order by loc.value";
		System.out.println(sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				locatorTo_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
	}

	// --------------Ayesha
	protected void printMovementFrom(int M_Movement_ID) {
		if (M_Movement_ID != 0) {
			// System.out.println("Shipment no["+documentNo+"]printed");
			ReportCtl.startDocumentPrint(ReportEngine.MOVEMENT, M_Movement_ID, false);
		} else {
			System.out.println("#######################################################Not printed");
		}

	}

	protected void printMovementTo(int M_Movement_ID) {
		if (M_Movement_ID != 0) {
			// System.out.println("Shipment no["+documentNo+"]printed");
			ReportCtl.startDocumentPrint(ReportEngine.MOVEMENT, M_Movement_ID, false);
		} else {
			System.out.println("#######################################################Not printed");
		}

	}

	private KeyNamePair[] getAttribfrom(int M_Product_ID) {

		ArrayList data = new ArrayList();
		String sql = "";
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1 = "";

		BigDecimal zero = Env.ZERO;

		sql = "SELECT asi.M_AttributeSetInstance_ID, asi.description " +
		// "coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// end) ,0) AS QtyAvailable " + //blocked on 25-04-2019
		// "coalesce(sum(s.qtyonhand),0) AS QtyAvailable " + //====added on 25-04-2019
		// by Shusmita
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ "WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ M_Product_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id + " and s.M_locator_ID = "
				+ m_locatorfrom_id +
				// " and asi.M_AttributeSetInstance_ID!=0"+ //--Ayesha
				"  and s.qtyonhand >0  and asi.M_AttributeSetInstance_ID >0 "
				+ " group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
				+ "order by asi.guaranteedate";

		System.out.println("Attributesetinstance sql.toString()$$$$$$$$$$$$::" + sql.toString());
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getProduct() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		ArrayList data = new ArrayList();
		String sql = "SELECT Distinct " + " s.M_Product_ID,p.Value ||'-'||p.Name as prod " + // 1,2,3
		// " s.M_Locator_ID, "+// 4
		// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// - s.qtyreserved end,0)) AS QtyAvailable" + //5 19 Nov 09
		// " sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + //added on 25-04-2019 by
		// Shusmita
		// " ,row_number() over(order by p.Value) as row" +
				" FROM M_StorageOnHand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)" + " WHERE "
				+ " s.AD_Org_ID=" + AD_Org_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id + " AND s.AD_Client_ID="
				+ AD_Client_ID + "" + " and s.m_locator_id = " + m_locatorfrom_id + " and (cc.m_product_category_id = "
				+ M_Product_Category_ID
				+ " or cc.m_product_category_id in (select m_product_category_id from m_product_category where m_product_category_id in(WITH RECURSIVE included_product_parentinfo(m_product_category_id, m_product_category_parent_id) AS ( "
				+ " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE (m_product_category_id = "
				+ M_Product_Category_ID + " or " + M_Product_Category_ID + " is null) "
				+ " UNION SELECT org.m_product_category_id, org.m_product_category_parent_id"
				+ " FROM included_product_parentinfo orgr, m_product_category org "
				+ " WHERE orgr.m_product_category_id = org.m_product_category_parent_id) "
				+ " SELECT m_product_category_id " + " FROM included_product_parentinfo) " + " ))"
				+ " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" + " HAVING sum (s.QtyOnHand) > 0" + // sum
																												// (s.QtyOnHand-s.QtyReserved)
				" order by prod";
		System.out.println("productSql sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("ProductSQL=" + sql.toString());
		return DB.getKeyNamePairs(sql, true);
	}

	private void createMainPanel_all() {
		// log.config(": " + m_product);
		this.getChildren().clear();

		m_selectionList.clear();
		numberBox.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_CatList.clear();
		m_UOMList.clear();
		// attributeset.clear();
		m_attributesetInsFromList.clear();
		// m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();

		grpSelectProd.setStyle("background-color:#ADD8E6;height:40%; width:100%;position:absolute; overflow:auto");
		this.appendChild(grpSelectProd);
		
		grpSelectProd2.setStyle("background-color:#FFE4E1;height:50%; width:100%;position:absolute; top:40%; overflow:auto");
		this.appendChild(grpSelectProd2);
		
		confirmPanel.setStyle("height:3%; width:15%;position:absolute; left:84%;top:92%; overflow:auto");

		this.appendChild(confirmPanel);
		this.setBorder("normal");

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "From Batch [ "+batchFrom.getValue()+" ]"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		title.setStyle("font-weight:bold;"); //font-size:15px;color:blue;
		
		title = new Caption(Msg.getMsg(Env.getCtx(), "To Batch [ "+batchTo.getValue()+" ]"));
		grpSelectProd2.getChildren().clear();
		grpSelectProd2.appendChild(title);
		title.setStyle("font-weight:bold;font-size:15px;color:blue;");
		
		
		addProductLines_all();
		confirmPanel.setEnabled("Ok", true);
		
	} // createMainPanel

	public void addProductLines_all() {

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}

		if (productColRow2 != null) {
			productColRow2.getChildren().clear();
		}

		if (productRows2 != null) {
			productRows2.getChildren().clear();
		}

		if (productRow2 != null) {
			productRow2.getChildren().clear();
		}

		if (productListPanel2 != null) {
			productListPanel2.getChildren().clear();
		}
		
		if (productRows3 != null) {
			productRows3.getChildren().clear();
		}

		if (productColRow3 != null) {
			productColRow3.getChildren().clear();
		}

		if (productListPanel3 != null) {
			productListPanel3.getChildren().clear();
		}

		productList.clear();
		productList = this.getProductListfromBatch(m_from_batch_ID);
		
		productList2.clear();
		productList2 = this.getProductListfromBatch(m_to_batch_ID);

		Vector to_batchData = getAvailBirdFeedQty(m_to_batch_ID);
		
		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();
			
			Label t = new Label("Select");
			t.setStyle("font-weight:bold");
			//productColRow.appendCellChild(t, 1);

			t = new Label("Product Category");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Product");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			t = new Label("Product UOM");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Available Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Movement Quantity");
			t.setStyle("font-weight:bold");
			//productColRow.appendCellChild(t, 1);

			
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:90%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				int productId = Integer.valueOf(productLine.get(0) + "").intValue();
				addProductLine_all(productLine);
			}
		}
		
		addHeaderToData(to_batchData);
		grpSelectProd2.appendChild(productListPanel3);
		productListPanel3.appendChild(productLayout3);
					
		grpSelectProd2.appendChild(productListPanel2);
		productListPanel2.setStyle("height:95%; width:100%; overflow:auto");
		productListPanel2.appendChild(productLayout2);
		
		if (productList2 != null && productList2.size() > 0) {
			
			productColRow2 = productRows2.newRow();
			
			Label t = new Label("Select");
			t.setStyle("font-weight:bold");
			//productColRow2.appendCellChild(t, 1);

			t = new Label("Product Category");
			t.setStyle("font-weight:bold");
			productColRow2.appendCellChild(t, 1);

			t = new Label("Product");
			t.setStyle("font-weight:bold");
			productColRow2.appendCellChild(t, 2);

			t = new Label("Product UOM");
			t.setStyle("font-weight:bold");
			productColRow2.appendCellChild(t, 1);

			t = new Label("Available Quantity");
			t.setStyle("font-weight:bold");
			productColRow2.appendCellChild(t, 1);

			t = new Label("Movement Quantity");
			t.setStyle("font-weight:bold");
			//productColRow2.appendCellChild(t, 1);
									
			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < productList2.size(); i++) {
				Vector productLine = (Vector) productList2.get(i);
				int productId = Integer.valueOf(productLine.get(0) + "").intValue();
				addProductLine_all2(productLine);
			}			
		}		
	} // addBOMLines


	private void addProductLine_all(Vector productLine) {
		int productId = 0;
		// String availableQty="";

		productId = Integer.valueOf(productLine.get(0) + "").intValue();
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		BigDecimal availableQty = (BigDecimal) productLine.get(1);

		String cat = product.getM_Product_Category().getName();
		String uom = product.getUOMSymbol();

		if (product == null)
			return;

		if (product == null)
			return;

		// addDisplay (product,availableQty,row);
		addDisplay_all(product, availableQty, Env.ZERO, uom, cat);
	} // addProductLine

	
	private void addDisplay_all(MProduct product, BigDecimal availableQty, BigDecimal mvQty, String uom, String cat) {

		availableQty.setScale(3, BigDecimal.ROUND_DOWN);
		// df.setMaximumFractionDigits(3);
		// df.setMinimumFractionDigits(2);
		// df.setGroupingUsed(false);
		String available_qty = availableQty.toString();
		// df.format(availableQty);
		System.out.println(available_qty);

		productRow = productRows.newRow();
		// select
		boolean selected = true;
		String title = "";

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		//productRow.appendCellChild(cb, 1);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getName();
		m_productList.add(new Integer(M_Product_ID));

		// add product Name

		Label lcat = new Label(cat);
		productRow.appendCellChild(lcat, 1);

		Label label = new Label(product.getValue() + "-" + product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

		Label luom = new Label(uom);
		productRow.appendCellChild(luom, 1);

		m_CatList.add(cat);
		m_UOMList.add(uom);

		Label labelAvailableQty = new Label(available_qty);
		productRow.appendCellChild(labelAvailableQty, 1);
		m_AvlQtyList.add(available_qty);

		WNumberEditor movQty = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		movQty.setReadWrite(false);
		//productRow.appendCellChild(movQty.getComponent(), 1);
		movQty.addValueChangeListener(this);
		numberBox.add(movQty);

		if (availableQty.signum() != 1) {
			cb.setEnabled(false);
			movQty.setReadWrite(false);
		}

	} // addDisplay

	private void addProductLine_all2(Vector productLine) {
		int productId = 0;
		// String availableQty="";

		productId = Integer.valueOf(productLine.get(0) + "").intValue();
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		BigDecimal availableQty = (BigDecimal) productLine.get(1);

		String cat = product.getM_Product_Category().getName();
		String uom = product.getUOMSymbol();

		if (product == null)
			return;

		if (product == null)
			return;

		// addDisplay (product,availableQty,row);
		addDisplay_all2(product, availableQty, Env.ZERO, uom, cat);
	} // addProductLine
	
	private void addDisplay_all2(MProduct product, BigDecimal availableQty, BigDecimal mvQty, String uom, String cat) {

		availableQty.setScale(3, BigDecimal.ROUND_DOWN);
		String available_qty = availableQty.toString();
		System.out.println(available_qty);

		productRow2 = productRows2.newRow();
		// select
		boolean selected = true;
		String title = "";

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		//productRow2.appendCellChild(cb, 1);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getName();
		m_productList.add(new Integer(M_Product_ID));

		// add product Name

		Label lcat = new Label(cat);
		productRow2.appendCellChild(lcat, 1);

		Label label = new Label(product.getValue() + "-" + product.getName());
		label.setTooltiptext(product.getName());
		productRow2.appendCellChild(label, 2);

		Label luom = new Label(uom);
		productRow2.appendCellChild(luom, 1);

		m_CatList.add(cat);
		m_UOMList.add(uom);

		Label labelAvailableQty = new Label(available_qty);
		productRow2.appendCellChild(labelAvailableQty, 1);
		m_AvlQtyList.add(available_qty);

		WNumberEditor movQty = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		movQty.setReadWrite(false);
		//productRow2.appendCellChild(movQty.getComponent(), 1);
		movQty.addValueChangeListener(this);
		numberBox.add(movQty);

		if (availableQty.signum() != 1) {
			cb.setEnabled(false);
			movQty.setReadWrite(false);
		}

	} // addDisplay
	
	private int getInternalUseDocType() {
		int doctype_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT C_DocType_ID from C_DocType where docbasetype='MMI' and docsubtypeinv='IU' "
				+ " and ad_client_id =" + AD_Client_ID);
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				doctype_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp" + e.getMessage());
		}

		return doctype_ID;
	}

	private ArrayList getBatchdata(int M_Batch_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(

				"	SELECT coalesce(s.M_Product_ID,0), coalesce(M_BatchLine_ID,0) " + "	FROM  M_Batch batch  "
						+ "	join M_BatchLine s on(s.M_Batch_ID = batch.M_Batch_ID) "
						// +" JOIN M_Product p ON (s.Last_producedproduct_ID=p.M_Product_ID) "
						+ " where s.moveproducttype in('Feed', 'Medicine','Vaccine','Chemical','Disinfectant','Antibiotic' ) "// !=
																																// 'Bird'
																																// "
						+ " AND s.AD_Client_ID = " + AD_Client_ID + "	AND s.M_Batch_ID = " + M_Batch_ID);

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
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

	private BigDecimal getMarketprice(int m_Batch_ID, int m_Product_ID) {

		BigDecimal rate = Env.ZERO;

		String sql = "select \n" + "	coalesce (mb.marketprice ,0)\n" + "from \n" + "	m_batchline mb \n" + "where\n"
				+ "	mb.m_batch_id  = " + m_Batch_ID + "  and mb.moveproducttype ='Feed'\n" + "	and mb.m_product_id = "
				+ m_Product_ID + "\n" + " order by \n" + "	mb.m_batchline_ID desc\n" + "	fetch first row only  "

				+ " ";

		System.out.println("getBatch::sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());// get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				rate = rs.getBigDecimal(1);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return rate;
	}
	
	//@30 oct 2024
	private Vector getAvailBirdFeedQty(int m_batch_id) {
		Vector line = new Vector();
		
		String sql = " select "
				+ "	coalesce((select coalesce(bline.qtyonhand,0) "
				+ " from m_batchline bline "
				+ " where bline.m_batch_ID =  "+m_batch_id
				+ " and bline.moveproducttype = 'Bird' and bline.isActive = 'Y'),0) birdQty"
				+ "  , coalesce((select  coalesce (sum(mb.qtyonhand),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%starter%'),0) starterQty "
				+ "  , coalesce((select  coalesce (sum(mb.qtyonhand),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%grower%'),0) growerQty "
				+ "  , coalesce((select  coalesce (sum(mb.qtyonhand),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%finisher%'),0) finisherQty "
				/*
				+ " 	,coalesce(( select coalesce (sum(tr2.movementqty),0)   "
				+ "				from 	 "
				+ "					t_requisition tr   "
				+ "					join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)  "
				+ "					join m_product mp on (mp.m_product_id = tr2.m_product_id)  "
				+ "					join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)  "
				+ "				where  \n"
				+ "					tr.m_batch_id = "+m_batch_id
				+ "					and lower(mp.name) like '%starter%' and mp.isactive ='Y'  "
				+ "					and mpc.m_product_category_parent_id =1000001 ),0) starterrequestedQty "
				+ " 	,coalesce(( select coalesce (sum(tr2.movementqty),0)   "
				+ "				from 	 "
				+ "					t_requisition tr   "
				+ "					join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)  "
				+ "					join m_product mp on (mp.m_product_id = tr2.m_product_id)  "
				+ "					join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)  "
				+ "				where  \n"
				+ "					tr.m_batch_id = "+m_batch_id
				+ "					and lower(mp.name) like '%grower%' and mp.isactive ='Y'  "
				+ "					and mpc.m_product_category_parent_id =1000001 ),0) growerrequestedQty"
				+ " 	,coalesce(( select coalesce (sum(tr2.movementqty),0)   "
				+ "				from 	 "
				+ "					t_requisition tr   "
				+ "					join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)  "
				+ "					join m_product mp on (mp.m_product_id = tr2.m_product_id)  "
				+ "					join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)  "
				+ "				where  \n"
				+ "					tr.m_batch_id = "+m_batch_id
				+ "					and lower(mp.name) like '%finisher%' and mp.isactive ='Y'  "
				+ "					and mpc.m_product_category_parent_id =1000001 ),0) finisherrequestedQty"
				*/
				//23mar2025
				+ " ,0,0,0 "
				+ " 	,coalesce((select coalesce(bline.movementQty,0) "
				+ " from m_batchline bline "
				+ " where bline.m_batch_ID =  "+m_batch_id
				+ " and bline.moveproducttype = 'Bird' and bline.isActive = 'Y'),0) birdmoveQty "
				+ "  , coalesce((select  coalesce (sum(mb.movementQty),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%starter%'),0) starterRcvQty "
				+ "  , coalesce((select  coalesce (sum(mb.movementQty),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%grower%'),0) growerRcvQty "
				+ "  , coalesce((select  coalesce (sum(mb.movementQty),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%finisher%'),0) finisherRcvQty "
				//end 23mar2025
				+ " from m_batch batch "
				+ " where batch.m_batch_ID = "+m_batch_id;

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, null);
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	line.add(rs.getBigDecimal(1)); //birdQty
            	line.add(rs.getBigDecimal(2)); //starterQty
            	line.add(rs.getBigDecimal(3)); //growerQty
            	line.add(rs.getBigDecimal(4)); //finisherQty
            	line.add(rs.getBigDecimal(5)); //starterrequestedQty
            	line.add(rs.getBigDecimal(6)); //growerrequestedQty
            	line.add(rs.getBigDecimal(7)); //finisherrequestedQty
            	line.add(rs.getBigDecimal(8)); //birdmoveQty
            	line.add(rs.getBigDecimal(9)); //starterRcvQty
            	line.add(rs.getBigDecimal(10)); //growerRcvQty
            	line.add(rs.getBigDecimal(11)); //finisherRcvQty
            	//dataList.add(line);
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
        return line;
	}	
	
	private void addHeaderToData(Vector to_batchData) {
		
		//add bird line 
		BigDecimal availableBirdQty = (BigDecimal) to_batchData.get(0);
		BigDecimal availableStarterQty = (BigDecimal) to_batchData.get(1);
		BigDecimal availableGrowerQty = (BigDecimal) to_batchData.get(2);
		BigDecimal availableFinisherQty = (BigDecimal) to_batchData.get(3);
		BigDecimal moveBirdQty = (BigDecimal) to_batchData.get(7);
		
		productColRow3 = productRows3.newRow();
		
		Label t = new Label("Bird PlacementQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+moveBirdQty.setScale(0,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Bird AvailQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+availableBirdQty.setScale(0,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Starter AvailQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+availableStarterQty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Grower AvailQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+availableGrowerQty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Finisher AvailQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+availableFinisherQty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		//
		CBFCalculateFeedQty feedmethod = new CBFCalculateFeedQty();
		
		//BigDecimal starter_Feed_Qty = feedmethod.getFeedQty(null, availableBirdQty, "Starter", 0);
		BigDecimal starter_Feed_Qty = feedmethod.getFeedQty(null, moveBirdQty, "Starter", 0);
		BigDecimal grower_Feed_Qty = feedmethod.getFeedQty(null, availableBirdQty, "Grower", 0);
		BigDecimal finisher_Feed_Qty = feedmethod.getFeedQty(null, availableBirdQty, "Finisher", batchTo.getDay());
		
		productColRow3 = productRows3.newRow();
		t = new Label("Starter EligibleQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+starter_Feed_Qty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Grower EligibleQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+grower_Feed_Qty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Finisher EligibleQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+finisher_Feed_Qty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		
		//BigDecimal requestedStarterQty = (BigDecimal) to_batchData.get(4);
		//BigDecimal requestedGrowerQty = (BigDecimal) to_batchData.get(5);
		//BigDecimal requestedFinisherQty = (BigDecimal) to_batchData.get(6);
		
		BigDecimal receivedStarterQty = (BigDecimal) to_batchData.get(8);
		BigDecimal receivedGrowerQty = (BigDecimal) to_batchData.get(9);
		BigDecimal receivedFinisherQty = (BigDecimal) to_batchData.get(10);
		
		productColRow3 = productRows3.newRow();
		t = new Label("Starter Feed Received:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+receivedStarterQty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Grower Feed Received:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+receivedGrowerQty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Finisher Feed Received:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+receivedFinisherQty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		//remaining		
		BigDecimal allowableStarterQty = starter_Feed_Qty.subtract(receivedStarterQty);
		BigDecimal allowableGrowerQty = grower_Feed_Qty.subtract(receivedGrowerQty);
		BigDecimal allowableFinisherQty = finisher_Feed_Qty.subtract(receivedFinisherQty);
		
		if(allowableStarterQty.compareTo(Env.ZERO) <= 0)
			allowableStarterQty = Env.ZERO;
		if(allowableGrowerQty.compareTo(Env.ZERO) <= 0)
			allowableGrowerQty = Env.ZERO;
		if(allowableFinisherQty.compareTo(Env.ZERO) <= 0)
			allowableFinisherQty = Env.ZERO;
		
		productColRow3 = productRows3.newRow();
		t = new Label("Starter AllowableQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+allowableStarterQty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Grower AllowableQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+allowableGrowerQty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
		
		t = new Label("Finisher AllowableQty:");
		productColRow3.appendCellChild(t, 1);
		t = new Label(""+allowableFinisherQty.setScale(2,BigDecimal.ROUND_HALF_EVEN));
		productColRow3.appendCellChild(t, 1);
	}

}
