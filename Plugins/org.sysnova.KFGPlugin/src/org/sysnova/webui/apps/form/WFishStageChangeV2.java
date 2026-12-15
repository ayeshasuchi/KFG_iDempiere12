package org.sysnova.webui.apps.form;

import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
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
import org.sysnova.webui.editor.WAddFishIssueProductDailyData;
import org.sysnova.webui.editor.WAddIssueProduct;
import org.sysnova.webui.editor.WAddIssueProductDailyData;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.sysnova.webui.editor.WAddStatistics;
import org.sysnova.webui.editor.WAddStatisticsDailyData;
import org.sysnova.webui.factory.DailyProductionDataEntry;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
//import org.adempiere.webui.panel.ADTabpanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.WPAttributeDialog1;
 import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.MStorageOnHand;
import org.sysnova.model.X_T_ProductionData;
import org.sysnova.model.X_T_ProductionDataFish;
import org.sysnova.model.X_T_ProductionDataFishIssue;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.X_T_Product_Issue;
import org.compiere.model.Query;
import org.libero.process.CreatePPOrderIssueAndReceipt;
import org.compiere.model.Query;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWorkflow;
//import org.eevolution.model.MPPMRP;
//import org.eevolution.model.MPPOrder;
//import org.eevolution.model.MPPOrderBOMLine;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.eevolution.model.MPPProductPlanning;
import org.eevolution.model.X_PP_Product_Planning;
import org.libero.model.MPPOrder;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Listitem;
import org.zkoss.zul.Messagebox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * @Ayesha 29 may 22
 * This  is for Fish Daily ProductionData Entry Std Cost

 */

public class WFishStageChangeV2 extends DailyProductionDataEntry
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFishStageChangeV2.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_qtyList = new ArrayList();
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList mortalityList = new ArrayList();
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	Row productColRow = null;
	MLookup lookupProduct = null;
	Panel productListPanel = new Panel();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	////////////////////////////////////////////////////////////////////////
	private GridWindow m_mWindow = null;
	/** MTab pointer */
	private GridTab m_mTab = null;
	private String trxName = "";

	Trx trx = null;
	Properties ctx = Env.getCtx();
	GridField m_gridField = null;
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	Panel parameterPanel = new Panel();
	private Listbox wareHouseField = new Listbox();
	private Label wareHouseLabel = new Label();
	private int AD_Org_ID = 0;
	private int ad_warehouse_id = 0;

	Row productRow = null;
	private String info = "";
	int statusID = 0;
	boolean isSave = false;
	boolean isEntered = false;
	String versionNo = "v 1";
	int AD_Client_ID = 0;
	private ArrayList productList = new ArrayList();
	private ArrayList<Integer> producedproductList = new ArrayList<Integer>();
	private ArrayList<Integer> temporaryProductionID = new ArrayList<Integer>();
	private Label batchnoLabel = new Label("Batch No");
	private Listbox batchnofield = new Listbox();
	private ArrayList<Integer> locatorList = new ArrayList<Integer>();
	int T_ProductionDataFish_ID = 0;
	private ArrayList moveQtyList = new ArrayList();
	private ArrayList ProducedProductList = new ArrayList();
	ArrayList producttypeList = new ArrayList();
	private Label receiveTypeLabel = new Label("Receive Type");
	Listbox receiveTypeField = new Listbox();
	int receiveType_ID = 0;
	String p_cat = "";
	HashMap locProductWiseMortalityQtyMap = new HashMap();
	HashMap locProductWiseProduceQtyMap = new HashMap();
	int rowCnt = 0;
	ArrayList temIssuelineList = new ArrayList();
	boolean ismale = false;
	private ArrayList issueData = new ArrayList();
	private BigDecimal totalEntryAvalQty = Env.ZERO;
	private BigDecimal totalEntryReceiveQty = Env.ZERO;
	private BigDecimal totalEntryMortalityQty = Env.ZERO;
	
	//

	public WFishStageChangeV2() {

		log.info("");
		try {
			Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			confirmPanel = new ConfirmPanel(true);
			confirmPanel.addButton("Void", "Delete16.png");
			dynParameter();

			int StatusID = getStatusID();
			System.out.println("StatusID::" + StatusID);

			if (StatusID == 0) {
				createSelectionPanel();
			} else if (StatusID == 1) {
				createSelectionPanel1();
			} else if (StatusID == 2) {
				createSelectionPanel2();
			}
			AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			createMainPanel(); // Center

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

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

		if (productListPanel != null)
			productListPanel.getChildren().clear();

		if (productRows != null)
			productRows.getChildren().clear();

		if (productRow != null)
			productRow.getChildren().clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		if (mortalityList != null)
			mortalityList.clear();

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		MLookup orgLookup = MLookupFactory.get(ctx, m_WindowNo, 0, 3660, DisplayType.TableDir); // Organization
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date")); // Date set to Login Date
		int status_id = 0;
		
		for (int i = 0; i < orgLookup.getSize(); i++) {
			Object obj = orgLookup.getElementAt(i);

			if (obj instanceof KeyNamePair) {
				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgLookup.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				} else {
					// System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
				}
			}
		}

		if (AD_Org_ID != 0) {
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
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo);
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));

		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("80%");
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		// wareHouseField.setWidth("250px");
		row1.appendCellChild(wareHouseField, 2);
		ZKUpdateUtil.setHflex(wareHouseField, "true");
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] batchNoKeyNamePair = getbatchNo(AD_Org_ID, ad_warehouse_id);
		batchnofield.setRows(1);
		batchnofield.setMold("select");

		for (int i = 0; i < batchNoKeyNamePair.length; i++) {
			batchnofield.appendItem(batchNoKeyNamePair[i].getName(), batchNoKeyNamePair[i]);
		}
		row1.appendCellChild(batchnoLabel, 1);
		row1.appendCellChild(batchnofield, 2);
		ZKUpdateUtil.setHflex(batchnofield, "true");
		batchnofield.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.setStyle("background-color:#F5F5F5");
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1.appendCellChild(receiveTypeLabel, 1);
		row1.appendCellChild(receiveTypeField, 2);

		receiveTypeField.setRows(1);
		receiveTypeField.setMold("select");
		receiveTypeField.setStyle("width:100%");
		KeyNamePair[] cashSelectionFieldPair = null;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add(new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Partial Receive"));
		list11.add(new KeyNamePair(2, "Full Receive"));

		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
		list11.toArray(retValue11);
		cashSelectionFieldPair = retValue11;

		for (int i = 0; i < cashSelectionFieldPair.length; i++) {
			receiveTypeField.appendItem(cashSelectionFieldPair[i].getName(), cashSelectionFieldPair[i]);
		}
		receiveTypeField.addActionListener(this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private void createSelectionPanel1() {
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo);
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("80%");
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		int wareHouseId = 0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);

			if (wareHouseKeyNamePair[1].getKey() != -1) {
				wareHouseId = wareHouseKeyNamePair[1].getKey();
			}
		}
		row1.appendCellChild(wareHouseLabel, 1);
		// wareHouseField.setWidth("250px");
		ZKUpdateUtil.setHflex(wareHouseField, "true");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] batchNoKeyNamePair = getbatchNo(AD_Org_ID,ad_warehouse_id);
		batchnofield.setRows(1);
		batchnofield.setMold("select");

		for (int i = 0; i < batchNoKeyNamePair.length; i++) {
			batchnofield.appendItem(batchNoKeyNamePair[i].getName(), batchNoKeyNamePair[i]);
		}
		row1.appendCellChild(batchnoLabel, 1);
		row1.appendCellChild(batchnofield, 2);
		ZKUpdateUtil.setHflex(batchnofield, "true");
		batchnofield.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.setStyle("background-color:#F5F5F5");
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1.appendCellChild(receiveTypeLabel, 1);
		row1.appendCellChild(receiveTypeField, 2);

		receiveTypeField.setRows(1);
		receiveTypeField.setMold("select");
		receiveTypeField.setStyle("width:100%");
		KeyNamePair[] cashSelectionFieldPair = null;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add(new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Partial Receive"));
		list11.add(new KeyNamePair(2, "Full Receive"));

		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
		list11.toArray(retValue11);
		cashSelectionFieldPair = retValue11;

		for (int i = 0; i < cashSelectionFieldPair.length; i++) {
			receiveTypeField.appendItem(cashSelectionFieldPair[i].getName(), cashSelectionFieldPair[i]);
		}
		receiveTypeField.addActionListener(this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel1

	private void createSelectionPanel2() {
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo);
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("80%");
		// parameterLayout.setHeight("100%");
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		int wareHouseId = 0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() != -1) {
				wareHouseId = wareHouseKeyNamePair[i].getKey();
				ad_warehouse_id = wareHouseId;
			}
		}
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel, 1);
		// wareHouseField.setWidth("250px");
		ZKUpdateUtil.setHflex(wareHouseField, "true");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] batchNoKeyNamePair = getbatchNo(AD_Org_ID, ad_warehouse_id);
		batchnofield.setRows(1);
		batchnofield.setMold("select");

		for (int i = 0; i < batchNoKeyNamePair.length; i++) {
			batchnofield.appendItem(batchNoKeyNamePair[i].getName(), batchNoKeyNamePair[i]);
		}
		row1.appendCellChild(batchnoLabel, 1);
		row1.appendCellChild(batchnofield, 2);
		ZKUpdateUtil.setHflex(batchnofield, "true");
		batchnofield.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.setStyle("background-color:#F5F5F5");
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1.appendCellChild(receiveTypeLabel, 1);
		row1.appendCellChild(receiveTypeField, 2);

		receiveTypeField.setRows(1);
		receiveTypeField.setMold("select");
		receiveTypeField.setStyle("width:100%");
		KeyNamePair[] cashSelectionFieldPair = null;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add(new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Partial Receive"));
		list11.add(new KeyNamePair(2, "Full Receive"));

		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
		list11.toArray(retValue11);
		cashSelectionFieldPair = retValue11;

		for (int i = 0; i < cashSelectionFieldPair.length; i++) {
			receiveTypeField.appendItem(cashSelectionFieldPair[i].getName(), cashSelectionFieldPair[i]);
		}
		receiveTypeField.addActionListener(this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel2

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private void createMainPanel() {
		log.config(": " + "Data Entry");
		System.out.println("createmainpanel()");
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		mortalityList.clear();
		locatorList.clear();
		moveQtyList.clear();
		producttypeList.clear();

		// ===========================
		grpSelectProd.setWidth("98%");
		grpSelectProd.setHeight("68%");
		grpSelectProd.setStyle("position:absolute; overflow:auto");
		form.appendChild(confirmPanel);
		confirmPanel.setStyle("boder: normal;position:absolute; top:92%; left: 75%;overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		Caption title = new Caption("Select");

		if (grpSelectProd != null) {
			grpSelectProd.getChildren().clear();
		}
		grpSelectProd.appendChild(title);

		if (ad_warehouse_id > 0 && AD_Org_ID > 0) {
			title.setLabel("Locator Wise Existing Fish");
			display( ad_warehouse_id, AD_Org_ID);
			enableOK();
		}
	} // createMainPanel

	/**
	 * Display MO order
	 * 
	 * @param m_Locator_ID
	 * @param ad_warehouse_id
	 * @param ad_Org_ID
	 */
	private void display( int ad_warehouse_id, int ad_Org_ID) {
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

		productList.clear();
		temporaryProductionID.clear();
		locatorList.clear();
		producedproductList.clear();
		producttypeList.clear();
		locProductWiseMortalityQtyMap.clear();
		locProductWiseProduceQtyMap.clear();
		temIssuelineList.clear();
		// =============check existing mfg

		productList = getExistingMOUnprocessed(AD_Org_ID); // unprocessed t_production

		ArrayList coProductList = new ArrayList();
		if (productList != null && productList.size() > 0) {

			productRow = productRows.newRow();
			productRow.setStyle("background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label lbl = new Label("Select");
			lbl.setStyle("font-weight:bold");
			// productRow.appendCellChild(lbl, 1);

			Label t = new Label("Locator");
			t.setStyle("font-weight:bold");
			productRow.appendCellChild(t, 3);

			Label lblProduct = new Label("Fish Code");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 2);

			lblProduct = new Label("Fish Name");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 3);

			Label lblAvailableQty = new Label("Available Qty");
			lblAvailableQty.setStyle("font-weight:bold");
			productRow.appendCellChild(lblAvailableQty, 2);

			Label lblMortality = new Label("Mortality (Fish) Qty");
			lblMortality.setStyle("font-weight:bold");
			productRow.appendCellChild(lblMortality, 2);

			Label lfl = new Label("Receive Product");
			lfl.setStyle("font-weight:bold");
			productRow.appendCellChild(lfl, 2);

			lfl = new Label(" Receive Qty");
			lfl.setStyle("font-weight:bold");
			productRow.appendCellChild(lfl, 2);

			productListPanel.setStyle("height:90%; width:100%; right:0.5%; overflow:auto");
			productListPanel.appendChild(productLayout);
			grpSelectProd.appendChild(productListPanel);
 
			rowCnt = 0;
			ismale = false;
			
			totalEntryAvalQty = Env.ZERO;
			totalEntryReceiveQty = Env.ZERO;
			totalEntryMortalityQty = Env.ZERO;
			
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				coProductList.clear();
				KeyNamePair pp = (KeyNamePair) productLine.get(1);
				int M_Product_ID = pp.getKey();
				MProduct product = new MProduct(Env.getCtx(), M_Product_ID, null); // issue
				ismale = getGender(product);
				rowCnt++;
				addDisplay(productLine, Env.ZERO,rowCnt);
				producttypeList.add("BOM");
				p_cat = product.getM_Product_Category().getName();
				

				if (!ismale) { // fenmale was picked , thats why space used
					if (p_cat.contains("Fish Parent Adult")) {
						coProductList = getBomCOProductWithoutMale(M_Product_ID);
						for (int j = 0; j < coProductList.size(); j++) {
							int co_prod_ID = (Integer) coProductList.get(j);
							rowCnt++;
							addDisplayCOproduct(productLine, Env.ZERO, co_prod_ID,rowCnt);
							producttypeList.add("COProduct");
						}
					} else {
						coProductList = getBomCOProduct(M_Product_ID);
						for (int j = 0; j < coProductList.size(); j++) {
							int co_prod_ID = (Integer) coProductList.get(j);
							rowCnt++;
							addDisplayCOproduct(productLine, Env.ZERO, co_prod_ID,rowCnt);
							producttypeList.add("COProduct");
						}
					}
				}
				// end
			}
			
			BigDecimal t_consumeQty = totalEntryReceiveQty.add(totalEntryMortalityQty);
			if(totalEntryAvalQty.compareTo(t_consumeQty) == 0) {
				receiveType_ID = 2;
				receiveTypeField.setSelectedIndex(2);	
			}else {				
				receiveType_ID =1;
				receiveTypeField.setSelectedIndex(1);	
			} 			
		}
	}

	/**
	 * single MO Data
	 * 
	 * @param productLine
	 * @param rowCnt2 
	 */

	private void addDisplay(Vector productLine, BigDecimal Available_BirdQty, int rowCnt2) {

		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		int M_Product_ID = pp.getKey();
		Available_BirdQty = (BigDecimal) productLine.get(2);
		int temp_ID = Integer.valueOf(productLine.get(3) + "").intValue();
		int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue();
		MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);
		temporaryProductionID.add(temp_ID);
		locatorList.add(loc_ID);

		productRow = productRows.newRow();
		
		if(rowCnt2%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		boolean selected = true;
		Checkbox cb = new Checkbox();
		cb.setSelected(true); // true
		cb.setEnabled(true);
		cb.addActionListener(this);
		cb.addEventListener(Events.ON_CLICK, this);
		cb.setEnabled(false);
		m_selectionList.add(cb);
		// productRow.appendCellChild(cb, 1); // select

		MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
		int producedProduct_ID = 0;
		if (ismale) {
			producedProduct_ID = getBomProduct_Male(M_Product_ID);
		} else {
			producedProduct_ID = getBomHeaderProduct(M_Product_ID);
			
			String mkey = loc_ID+"_"+M_Product_ID+"_"+producedProduct_ID;
			locProductWiseProduceQtyMap.put(mkey, Env.ZERO);
		}

		producedproductList.add(producedProduct_ID);
		MProduct Producedproduct = new MProduct(Env.getCtx(), producedProduct_ID, null);

		Label labelprod = new Label(loc.getValue());
		productRow.appendCellChild(labelprod, 3);

		labelprod = new Label(mproduct.getValue());
		productRow.setTooltiptext(mproduct.getName());
		productRow.appendCellChild(labelprod, 2);

		labelprod = new Label(mproduct.getName());
		productRow.setTooltiptext(mproduct.getName());
		productRow.appendCellChild(labelprod, 3);

		m_productList.add(M_Product_ID);

		Label m_qty = new Label();
		if (temp_ID > 0) {
			X_T_ProductionDataFish Production = new X_T_ProductionDataFish(Env.getCtx(), temp_ID, get_TrxName());
			if (Production.getPP_Order_ID() > 0) {
				Available_BirdQty = getConsumeQty( M_Product_ID, temp_ID, loc_ID);
			}
		}
		m_qty.setValue(Available_BirdQty + "");
		productRow.appendCellChild(m_qty, 2); // available qty
		m_qtyList.add(m_qty);
		
		totalEntryAvalQty = totalEntryAvalQty.add(Available_BirdQty);
		
		Textbox mortality = new Textbox();
		mortality.setWidth("60px");
		mortality.setValue("0");
		productRow.appendCellChild(mortality, 2); // mortality
		mortality.addEventListener(Events.ON_CHANGE, this);
		mortalityList.add(mortality);

		labelprod = new Label(Producedproduct.getValue() + "_" + Producedproduct.getName());
		productRow.setTooltiptext(Producedproduct.getName());
		productRow.appendCellChild(labelprod, 2); // product

		Textbox moveBox = new Textbox();
		moveBox.setWidth("100px");
		moveBox.setValue("0");
		productRow.appendCellChild(moveBox, 2); // moveQtyList
		moveQtyList.add(moveBox);
				
		int temp_issue_ID = getTempdataEntryofReceive(temp_ID,loc_ID, M_Product_ID, producedProduct_ID);
		temIssuelineList.add(temp_issue_ID);
		
		if(temp_issue_ID > 0) {
			X_T_ProductionDataFishIssue issue_move = new X_T_ProductionDataFishIssue(Env.getCtx(), temp_issue_ID,null);
			mortality.setValue(""+issue_move.getMortalityQty());
			moveBox.setValue(""+issue_move.getQtyDelivered());
			
			String Producedproductcategory = Producedproduct.getM_Product_Category().getName();
			if( !Producedproductcategory.contains("Fish Parent Egg")) {
				totalEntryReceiveQty = totalEntryReceiveQty.add(issue_move.getQtyDelivered());
			}
			totalEntryMortalityQty = totalEntryMortalityQty.add(issue_move.getMortalityQty());
		}

	}

	private void addDisplayCOproduct(Vector productLine, BigDecimal Available_BirdQty, int producedProduct_ID, int rowCnt2) {

		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		int M_Product_ID = pp.getKey();
		Available_BirdQty = (BigDecimal) productLine.get(2);
		int temp_ID = Integer.valueOf(productLine.get(3) + "").intValue();
		int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue();
		MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);
		temporaryProductionID.add(temp_ID);
		locatorList.add(loc_ID);

		productRow = productRows.newRow();

		if(rowCnt2%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		Label t = new Label();
		t = new Label("");

		boolean selected = true;
		Checkbox cb = new Checkbox();
		cb.setSelected(true); // true
		cb.setEnabled(true);
		cb.addActionListener(this);
		cb.addEventListener(Events.ON_CLICK, this);
		cb.setEnabled(false);
		m_selectionList.add(cb);
		// productRow.appendCellChild(cb, 1); // select

		MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);

		producedproductList.add(producedProduct_ID);
		MProduct Producedproduct = new MProduct(Env.getCtx(), producedProduct_ID, null);

		Label labelprod = new Label(loc.getValue());
		t = new Label("");
		productRow.appendCellChild(t, 3);

		labelprod = new Label(mproduct.getValue());
		productRow.setTooltiptext(mproduct.getName());

		t = new Label("");
		productRow.appendCellChild(t, 2);

		labelprod = new Label(mproduct.getName());
		productRow.setTooltiptext(mproduct.getName());

		t = new Label("");
		productRow.appendCellChild(t, 3);

		m_productList.add(M_Product_ID);

		Label m_qty = new Label();
		if (temp_ID > 0) {
			X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), temp_ID, get_TrxName());
			if (Production.getPP_Order_ID() > 0) {
				Available_BirdQty = getConsumeQty( M_Product_ID, temp_ID, loc_ID);
			}
		}
		m_qty.setValue(Available_BirdQty + "");

		t = new Label("");
		productRow.appendCellChild(t, 2);
		m_qtyList.add(m_qty);

		Textbox mortality = new Textbox();
		mortality.setWidth("60px");
		mortality.setValue("0");
		mortalityList.add(mortality);

		t = new Label("");
		productRow.appendCellChild(t, 2);

		labelprod = new Label(Producedproduct.getValue() + "_" + Producedproduct.getName());
		productRow.setTooltiptext(Producedproduct.getName());
		productRow.appendCellChild(labelprod, 2); // product

		Textbox moveBox = new Textbox();
		moveBox.setWidth("100px");
		moveBox.setValue("0");
		productRow.appendCellChild(moveBox, 2); // moveQtyList
		moveQtyList.add(moveBox);
		
		int temp_issue_ID = getTempdataEntryofReceive(temp_ID,loc_ID, M_Product_ID, producedProduct_ID);
		temIssuelineList.add(temp_issue_ID);
		
		if(temp_issue_ID > 0) {
			X_T_ProductionDataFishIssue issue_move = new X_T_ProductionDataFishIssue(Env.getCtx(), temp_issue_ID,null);
			mortality.setValue(""+issue_move.getMortalityQty());
			moveBox.setValue(""+issue_move.getQtyDelivered());
			
			String Producedproductcategory = Producedproduct.getM_Product_Category().getName();
			if( !Producedproductcategory.contains("Fish Parent Egg")) {
				totalEntryReceiveQty = totalEntryReceiveQty.add(issue_move.getQtyDelivered());
			}
			totalEntryMortalityQty = totalEntryMortalityQty.add(issue_move.getMortalityQty());
		}
	}

	private BigDecimal getConsumeQty( int m_Product_ID, int temp_ID, int loc_ID) {
		BigDecimal qty = Env.ZERO;
		String sql = " select round(coalesce(sum(issue.consumedqty),0)+coalesce(sum( issue.movementqty),0) "
				+ "  - coalesce((select coalesce(sum(issue2.MortalityQty),0) from t_productiondatafishissue issue2 "
				+ "    where issue2.T_ProductionDataFish_ID = issue.T_ProductionDataFish_ID "
				+ "    and (issue2.Reference_M_Product_ID =issue.M_Product_ID or issue2.M_Product_ID =issue.M_Product_ID ) "
				+ "   and issue2.M_Locator_ID =  issue.m_locator_ID " + "     and issue2.Processed ='Y' " + "   ),0)"
				+ "" + ",2) " + " from t_productiondatafishissue issue " + " where  issue.isactive ='Y'"
				+ " and issue.m_product_ID =" + m_Product_ID + " and issue.m_locator_ID =" + loc_ID
				+ " and issue.T_ProductionDataFish_ID in(" + temp_ID + ") " + "and issue.processed='Y' "
				+ " group by issue.t_productiondatafish_id,issue.m_product_id,issue.m_locator_id ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return qty;
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} else if (source == batchnofield) {

			T_ProductionDataFish_ID = 0;
			ListItem listitemLocator = batchnofield.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			dispose();
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				T_ProductionDataFish_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
			receiveType_ID=0;
			receiveTypeField.setSelectedIndex(0);
			createMainPanel();
			enableOK();

		} else if (source == receiveTypeField) {

			receiveType_ID = 0;
			ListItem listitemLocator = receiveTypeField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				receiveType_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

		} else if (source == wareHouseField) {
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
 			dispose();
			ad_warehouse_id = 0;
			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}

			T_ProductionDataFish_ID = 0;
			KeyNamePair[] batchNoKeyNamePair = getbatchNo(AD_Org_ID, ad_warehouse_id);
			batchnofield.removeAllItems();
			for (int i = 0; i < batchNoKeyNamePair.length; i++) {
				batchnofield.appendItem(batchNoKeyNamePair[i].getName(), batchNoKeyNamePair[i]);
			}
		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();
			int AmotizationProduction_id = 0;
			if (btnName != null && btnName.equals("btnOk")) {
				if (isEntered) {
					FDialog.error(m_WindowNo, form, "Close This Window And Provide Entry Again ");
					 return;
				} else {
					isEntered = true;
				}

				check(); // checkingStart
			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			else if (btnName != null && btnName.equals("btnVoid")) {
				if ( productList != null && productList.size() > 0) {
					try {
						FDialog.ask(m_WindowNo, form, "Are you sure you want to Delete this Draft Document? ",
								new Callback<Boolean>() {
									@Override
									public void onCallback(Boolean result) {
										if (result) {
											if (result) {
												Void();
												FDialog.info(m_WindowNo, form, "Draft Document Deleted Successfully.");
												SessionManager.getAppDesktop().closeActiveWindow();
											}
										}
									}
								});
					} catch (Exception e1) {
						// TODO: handle exception
					}
				} else {
					FDialog.info(m_WindowNo, form, "No Draft Document Found.");
				}
			}
		}
	} // actionPerformed

	String confirmation = "";
	private String isPeriodOpen()
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingCostCollector))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	private void check() {
		Object org = orgField.getValue();
		if (org == null) {
			FDialog.error(m_WindowNo, form, "Select Organization.");
			isEntered = false;
			return;
		}
		ListItem wareHouse = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		if (wareHouse != null) {
			wareHouseFieldKeyNamePair = (KeyNamePair) wareHouse.getValue();
			ad_warehouse_id = wareHouseFieldKeyNamePair.getKey();
		}
		if (ad_warehouse_id < 1) {
			FDialog.error(m_WindowNo, form, "Select Warehosue.");
			isEntered = false;
			return;
		}

		if (T_ProductionDataFish_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Select Batch.");
			isEntered = false;
			return;
		}

		Timestamp date = (Timestamp) dateField.getValue();

		if (date == null) {
			FDialog.error(m_WindowNo, form, "Select date.");
			isEntered = false;
			return;
		}
		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			isEntered=false;// 29 July 09
			return ;
		}
		
		if(receiveType_ID < 1 ) {
			 FDialog.error(m_WindowNo, "Error: Select Receive Type	"); 
			 isEntered = false;
			 return;	
		}
		int DeliveryArea_ID=findDeliveryArea(AD_Org_ID);
		if(DeliveryArea_ID < 1 ) {
			 FDialog.error(m_WindowNo, "Error: DeliveryArea Locator Not Found	"); 
			 isEntered = false;
			 return;	
		}

		confirmation = "<br><b><font size=2><center>Confirm Move Entry<center></font></b>"
				+ "<center><font size=1.5><center>Move Data</center></font></b></b>" + "<table border='2'>"
				+ "<tr BGCOLOR='#87AFC7'>" + "<td><font size=1>Product</font></td>"
				+ "<td><font size=1>Available Qty</font></td>" + "<td><font size=1>Produced Product</font></td>"
				+ "<td><font size=1> Receive Qty</font></td>" + "</tr>";

		boolean select = false;
		int cnt = 0;
		String Cat = "";
		boolean isextra = false;
		boolean isokay = false;
		int birdcount = 0;
		int producedproduct_ID = 0;

		BigDecimal TotalavlQty = Env.ZERO;
		BigDecimal TotalmortalityQty = Env.ZERO;
		BigDecimal TotalsaleQty = Env.ZERO;
		BigDecimal TotalmeatQty = Env.ZERO;
		BigDecimal TotalNextDay = Env.ZERO;

		String confirmationFeed = " ";

		boolean isconsumeFound = false;

		BigDecimal totalAvalQty = Env.ZERO;
		BigDecimal totalMortalityQty = Env.ZERO;
		BigDecimal totalRcvQty = Env.ZERO;
		BigDecimal totaleggQty = Env.ZERO;
		
		HashMap locProductWiseAvalQtyMap = new HashMap();
		HashMap locProductWiseRcvQtyMap = new HashMap();

		BigDecimal consumedQty = Env.ZERO;
		locProductWiseMortalityQtyMap.clear();
		
		boolean isEggEntryExists = false;
		boolean isFishEntryExists = false;
		BigDecimal allowedEggQty = Env.ZERO;

		for (int loc = 0; loc < m_selectionList.size(); loc++)//
		{
			if (isSelectionSelected(m_selectionList.get(loc))) {
				select = true;
				allowedEggQty = Env.ZERO;
				Label m_qty = (Label) m_qtyList.get(loc);
				BigDecimal avlQty = new BigDecimal(m_qty.getValue());
				Textbox mortality = (Textbox) mortalityList.get(loc);
				BigDecimal mortalityQty = new BigDecimal(mortality.getValue());
				Textbox movebox = (Textbox) moveQtyList.get(loc);
				BigDecimal moveQty = new BigDecimal(movebox.getValue());
				int fomloc_ID = locatorList.get(loc);
				int Product_id = m_productList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
				int temp_production_ID = temporaryProductionID.get(loc);
							
				int producedProduct_ID = (Integer) producedproductList.get(loc);
				MProduct Producedproduct = new MProduct(Env.getCtx(), producedProduct_ID, null);				
				String Producedproductcategory = Producedproduct.getM_Product_Category().getName();
								
				String key = fomloc_ID+"_"+Product_id;
				
				//single mortality
				if(mortalityQty.compareTo(Env.ZERO) == 1) {
					if (!locProductWiseMortalityQtyMap.containsKey(key)) { 
						locProductWiseMortalityQtyMap.put(key, mortalityQty);
						totalMortalityQty = totalMortalityQty.add(mortalityQty);
					}
				}
				
				//single available
	 			BigDecimal Available_fishQty = getConsumeQty( Product_id, temp_production_ID, fomloc_ID);			 			
				if (!locProductWiseAvalQtyMap.containsKey(key)) {
					locProductWiseAvalQtyMap.put(key, Available_fishQty);
					totalAvalQty = totalAvalQty.add(Available_fishQty);
				}
				
				//receive Qty
				if(moveQty.compareTo(Env.ZERO) == 1) {
					if( !Producedproductcategory.contains("Fish Parent Egg")) {					
						if (locProductWiseRcvQtyMap.containsKey(key)) {
							BigDecimal rcvQty = (BigDecimal) locProductWiseRcvQtyMap.get(key);
							rcvQty = rcvQty.add(moveQty);
							locProductWiseRcvQtyMap.put(key, rcvQty);
						} else {
							BigDecimal rcvQty = moveQty;
							locProductWiseRcvQtyMap.put(key, rcvQty);
						}
						totalRcvQty = totalRcvQty.add(moveQty);
						isFishEntryExists = true;
					}else {
						totaleggQty = totaleggQty.add(moveQty);
						isEggEntryExists = true;
						
						//allowed 5000 egg per fish 
						allowedEggQty = Available_fishQty.multiply(new BigDecimal(500000));//
						if(moveQty.compareTo(allowedEggQty) == 1) {
							FDialog.error(m_WindowNo,
									"Error:  Receive Qty- " + moveQty + " is not correct for product " 
											+ Producedproduct.getValue() + "_" + Producedproduct.getName() 
											+ " , loc: "+ Producedproduct.getValue());
							isEntered = false;
							return;
						}
					}
					
				}
									
				if(moveQty.compareTo(Available_fishQty) == 1  && !Producedproductcategory.contains("Fish Parent Egg")) {
					FDialog.error(m_WindowNo,
							"Error:  Receive Qty- " + moveQty + " should be less than Available Qty - " + Available_fishQty
									+ " for product " + Producedproduct.getValue() + "_" + Producedproduct.getName() 
									+ " , loc: "+ Producedproduct.getValue());
					 isEntered = false;
					 return;
				}

				if (moveQty.compareTo(Env.ZERO) == 1) {
					confirmation = confirmation + "<tr>" + "<td><font size=2>" + mproduct.getValue() + "_"
							+ mproduct.getName() + "</font></td>" + "<td><font size=2>"
							+ avlQty.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>"
							+ Producedproduct.getValue() + "_" + Producedproduct.getName() + "</font></td>"
							+ "<td><font size=2>" + moveQty.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "</tr>";
					
					String mkey = fomloc_ID+"_"+Product_id+"_"+producedProduct_ID;
					
					if(locProductWiseProduceQtyMap.containsKey(mkey)) {
						locProductWiseProduceQtyMap.put(mkey, moveQty);
					}						
				}
			}
		}

		if (select == false) {
			FDialog.info(m_WindowNo, form, "No data selected");
			isEntered = false;
			return;
		}

		if (totalRcvQty.compareTo(Env.ZERO)  <= 0) {
			if(totaleggQty.compareTo(Env.ZERO)  <= 0) {
			  FDialog.error(m_WindowNo, "Error: No Receive Qty Found"); 
			  isEntered = false;
			  return;	
			}
		}
		
		if(isEggEntryExists && isFishEntryExists) {
			 FDialog.error(m_WindowNo, "Error: Fish and Egg Entry Not Allowed at the Same Time."); 
			 isEntered = false;
			 return;
		}
		
		confirmation = confirmation + "</table>";
		
		//checking for type
		
				
		Set entries = locProductWiseRcvQtyMap.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			String key = (String) entry.getKey();
			BigDecimal receiveQty = (BigDecimal) entry.getValue();
			
			int fomloc_ID = Integer.valueOf(key.split("_")[0]);
			int Product_id = Integer.valueOf(key.split("_")[1]);
			
			BigDecimal Available_fishQty = Env.ZERO;
			if (locProductWiseAvalQtyMap.containsKey(key)) {
				Available_fishQty = (BigDecimal) locProductWiseAvalQtyMap.get(key);
			}
			
			BigDecimal mortalityQty = Env.ZERO;
			if (locProductWiseMortalityQtyMap.containsKey(key)) { 
				mortalityQty = (BigDecimal) locProductWiseMortalityQtyMap.get(key);
			}
			
			MProduct product = new MProduct(Env.getCtx(), Product_id, null);
			MLocator locfrom = new MLocator(Env.getCtx(), fomloc_ID, null);
			
			BigDecimal consumeQty = receiveQty.add(mortalityQty);
			
			if (consumeQty.compareTo(Available_fishQty)  > 0) {			
				FDialog.error(m_WindowNo,
						"Error:  Receive Qty+ Mortality Qty should not be greater than Available Qty - " + Available_fishQty
								+ " for product " + product.getValue() + "_" + product.getName() + " , loc: "
								+ locfrom.getValue());
				isEntered = false;
				return;			 
			}
			
			if(receiveType_ID == 1) {
//				if (consumeQty.compareTo(Available_fishQty)  >= 0) {			
//					FDialog.error(m_WindowNo,
//							"Error:  Receive Qty+ Mortality Qty should not be equal to Available Qty - " + Available_fishQty
//									+ " for partial receive ; <br>product " + product.getValue() + "_" + product.getName() + " , loc: "
//									+ locfrom.getValue());
//					isEntered = false;
//					return;			 
//				}
				if (consumeQty.compareTo(Available_fishQty)  > 0) {	//========= Added by Mahbub on:11-05-2026		
					FDialog.error(m_WindowNo,
							"Error:  Receive Qty+ Mortality Qty should not be equal to Available Qty - " + Available_fishQty
									+ " for partial receive ; <br>product " + product.getValue() + "_" + product.getName() + " , loc: "
									+ locfrom.getValue());
					isEntered = false;
					return;			 
				}
			}
			if(receiveType_ID == 2) {
				if (consumeQty.compareTo(Available_fishQty)  != 0) {	
					FDialog.error(m_WindowNo,
							"Error:  Receive Qty+ Mortality Qty should be equal to Available Qty - " + Available_fishQty
									+ " for Full Receive ; <br>product " + product.getValue() + "_" + product.getName() + " , loc: "
									+ locfrom.getValue());
					isEntered = false;
					return;			 
				}
			}			
		}
		
		//====mortality checking 
		Set entries2 = locProductWiseMortalityQtyMap.entrySet();
		Iterator it2 = entries2.iterator();
		while (it2.hasNext()) {
			Map.Entry entry2 = (Map.Entry) it2.next();
			String key = (String) entry2.getKey();
			BigDecimal mortalityQty = (BigDecimal) entry2.getValue();
			
			int fomloc_ID = Integer.valueOf(key.split("_")[0]);
			int Product_id = Integer.valueOf(key.split("_")[1]);
			
			MProduct product = new MProduct(Env.getCtx(), Product_id, null);
			MLocator locfrom = new MLocator(Env.getCtx(), fomloc_ID, null);
			
			if (!locProductWiseRcvQtyMap.containsKey(key)) {
				FDialog.error(m_WindowNo,
						"Error:  Receive Qty not found but mortality exists "
						+ " for product " + product.getValue() + "_" + product.getName() + " , loc: "
								+ locfrom.getValue());
				isEntered = false;
				return;	
			}				
		}
		
		BigDecimal totalconsumeQty = totalRcvQty.add(totalMortalityQty);
		if(receiveType_ID == 2) {
//			if (totalAvalQty.compareTo(totalconsumeQty)  != 0) {	//======= Added by Mahbub date:11-05-2026		
//				  FDialog.error(m_WindowNo, "Error: For Full Receive /mortality all qty sould be equal to available qty"); 
//				  isEntered = false;
//				  return;			 
//			}
		}
		//end  checking

		try {
			FDialog.ask(m_WindowNo, form, confirmation + " ", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						cmd_saveissue();
					} else {
						isEntered = false;
						return;
					}
					if (isSave) {
						try {
							SessionManager.getAppDesktop().closeActiveWindow();
						} catch (Exception e3) {
							System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
						}
					}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}	
	}

	private int getBomHeaderProduct(int product_id) {
		int bom_product_ID = 0;
		int count = 0;

		String sql = " select bom.m_product_ID " + " from pp_product_bomline ln  "
				+ " join pp_product_bom bom on (bom.pp_product_bom_ID= ln.pp_product_bom_ID) "
				+ " where ln.m_product_id = " + product_id + " and ln.componenttype='CO' " + " and bom.AD_Client_ID= "
				+ AD_Client_ID;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				bom_product_ID = rs.getInt(1);
			}

		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return bom_product_ID;
	}

	/**
	 * save the extra product to the t_productiondata
	 */
	Boolean isCommit = true;
	private void cmd_saveissue() {
		isCommit = true;
		info ="";
		Timestamp now = new Timestamp(System.currentTimeMillis());
		// Data extract stating...
		Timestamp DateTrx = (Timestamp) dateField.getValue();

		int AD_Org_ID = Integer.valueOf(orgField.getValue() + "").intValue();

		ListItem wareHouse = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		if (wareHouse != null) {
			wareHouseFieldKeyNamePair = (KeyNamePair) wareHouse.getValue();
			ad_warehouse_id = wareHouseFieldKeyNamePair.getKey();
		}
		
		String rcvType = "";
		if(receiveType_ID == 1) {
			rcvType = "FishPartialReceive";
		}
		if(receiveType_ID == 2) {
			rcvType = "FishStageChange";
		}

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("ProductionDataEntry-G"), true);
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
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {

				String msg = "";
				BigDecimal mortalityQty = Env.ZERO;
				BigDecimal receiveQty = Env.ZERO;
								
				X_T_ProductionDataFish Production = new X_T_ProductionDataFish(Env.getCtx(), T_ProductionDataFish_ID,get_TrxName());
				String batchNo = Production.getBatch();
				int PP_Order_ID = Production.getPP_Order_ID();
				MPPOrder order = new MPPOrder(Env.getCtx(), PP_Order_ID, get_TrxName());								
				CreatePPOrderIssueAndReceipt crt = new CreatePPOrderIssueAndReceipt();
				
				HashMap locwiseProductQtyMap = new HashMap();
				ArrayList  COQtyMap = new ArrayList();
				HashMap ProductAttributeMap = new HashMap();
				
				for (int loc = 0; loc < m_selectionList.size(); loc++)//
				{
					if (isSelectionSelected(m_selectionList.get(loc))) {

						mortalityQty = Env.ZERO;
						ismale = false;
						
						Object source = m_selectionList.get(loc);
						int Product_id = m_productList.get(loc);
						MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
						ismale = getGender(mproduct);
						
						Label m_qty = (Label) m_qtyList.get(loc);
						BigDecimal avlQty = new BigDecimal(m_qty.getValue());

						Textbox movebox = (Textbox) moveQtyList.get(loc);
						BigDecimal moveQty = new BigDecimal(movebox.getValue());

						if (moveQty == null) {
							continue;
						}

						if (moveQty.compareTo(Env.ZERO) < 1) {
							continue;
						}

						int fomloc_ID = locatorList.get(loc);
						MLocator locfrom = new MLocator(Env.getCtx(), fomloc_ID, null);

						int producedProduct_ID = (Integer) producedproductList.get(loc);
						MProduct Producedproduct = new MProduct(Env.getCtx(), producedProduct_ID, null);
						String Producedproductcategory = Producedproduct.getM_Product_Category().getName();
						
						String type = "" + producttypeList.get(loc);
						int temp_issue_ID = (Integer) temIssuelineList.get(loc);
						
						String key = fomloc_ID + "_" + Product_id;
					
						if(!ismale && type.equals("BOM") && !Producedproductcategory.contains("Fish Parent Egg") ) {
							receiveQty = receiveQty.add(moveQty);					
						}

						// ============================= Receive Qty
						X_T_ProductionDataFishIssue issue = null;
						if(temp_issue_ID > 0) {							
							
							issue = new X_T_ProductionDataFishIssue(Env.getCtx(), temp_issue_ID, get_TrxName());
							
							issue.setT_ProductionDataFish_ID(T_ProductionDataFish_ID);
							issue.setM_Product_ID(producedProduct_ID);
							issue.setQtyDelivered(moveQty);
							issue.setName(rcvType);
							issue.setDescription(type);
							issue.setM_Locator_ID(fomloc_ID);
							issue.setAD_Org_ID(locfrom.getAD_Org_ID());
							issue.setProcessed(true);
							issue.setApproved_Date(DateTrx);
							issue.setMortalityQty(Env.ZERO);
							if(!issue.save()) {
								isCommit= false;	
								info = info + "T_ProductionDataFishIssue not saved";
							}
							
							if( !Producedproductcategory.contains("Fish Parent Egg")) {	
								//new consume
								issue = new X_T_ProductionDataFishIssue(Env.getCtx(), 0, get_TrxName());
								issue.setT_ProductionDataFish_ID(T_ProductionDataFish_ID);
								issue.setM_Product_ID(Product_id);
								issue.setConsumedQty(moveQty.negate());
								issue.setName(rcvType);
								issue.setDescription(type);
								issue.setM_Locator_ID(fomloc_ID);
								issue.setAD_Org_ID(locfrom.getAD_Org_ID());
								issue.setProcessed(true);
								issue.setDateTrx(DateTrx);
								issue.setApproved_Date(DateTrx);
								issue.setMortalityQty(Env.ZERO);
								if(locProductWiseMortalityQtyMap.containsKey(key)) {
									mortalityQty  = (BigDecimal) locProductWiseMortalityQtyMap.get(key);
									issue.setMortalityQty(mortalityQty);
									locProductWiseMortalityQtyMap.remove(key); // delete for only 1 time mortality 
								}
								if(!issue.save()) {
									isCommit= false;	
									info = info + "T_ProductionDataFishIssue not saved";
								}	
							}else {
								//mortality
								if(locProductWiseMortalityQtyMap.containsKey(key)) {
									
									issue = new X_T_ProductionDataFishIssue(Env.getCtx(), 0, get_TrxName());
									issue.setT_ProductionDataFish_ID(T_ProductionDataFish_ID);
									issue.setM_Product_ID(Product_id);
									issue.setConsumedQty(Env.ZERO);
									issue.setName(rcvType);
									issue.setDescription(type);
									issue.setM_Locator_ID(fomloc_ID);
									issue.setAD_Org_ID(locfrom.getAD_Org_ID());
									issue.setProcessed(true);
									issue.setDateTrx(DateTrx);
									issue.setApproved_Date(DateTrx);
									issue.setMortalityQty(Env.ZERO);
									if(locProductWiseMortalityQtyMap.containsKey(key)) {
										mortalityQty  = (BigDecimal) locProductWiseMortalityQtyMap.get(key);
										issue.setMortalityQty(mortalityQty);
										locProductWiseMortalityQtyMap.remove(key); // delete for only 1 time mortality 
									}
									if(!issue.save()) {
										isCommit= false;	
										info = info + "T_ProductionDataFishIssue not saved";
									}	
								}
							}
						}else {		
							
							issue = new X_T_ProductionDataFishIssue(Env.getCtx(),temp_issue_ID, get_TrxName());
							issue.setT_ProductionDataFish_ID(T_ProductionDataFish_ID);
							issue.setM_Product_ID(producedProduct_ID);
							issue.setQtyDelivered(moveQty);
							issue.setName(rcvType);
							issue.setDescription(type);
							issue.setM_Locator_ID(fomloc_ID);
							issue.setAD_Org_ID(locfrom.getAD_Org_ID());
							issue.setProcessed(true);
							issue.setDateTrx(DateTrx);
							issue.setApproved_Date(DateTrx);
							issue.setMortalityQty(Env.ZERO);
							issue.setConsumedProduct_ID(Product_id);
							if(!issue.save()) {
								isCommit= false;	
								info = info + "T_ProductionDataFishIssue not saved";
							}
							
							if( !Producedproductcategory.contains("Fish Parent Egg")) {	
								//new consume
								issue = new X_T_ProductionDataFishIssue(Env.getCtx(), 0, get_TrxName());
								issue.setT_ProductionDataFish_ID(T_ProductionDataFish_ID);
								issue.setM_Product_ID(Product_id);
								issue.setConsumedQty(moveQty.negate());
								issue.setName(rcvType);
								issue.setDescription(type);
								issue.setM_Locator_ID(fomloc_ID);
								issue.setAD_Org_ID(locfrom.getAD_Org_ID());
								issue.setProcessed(true);
								issue.setDateTrx(DateTrx);
								issue.setApproved_Date(DateTrx);
								issue.setMortalityQty(Env.ZERO);
								if(locProductWiseMortalityQtyMap.containsKey(key)) {
									mortalityQty  = (BigDecimal) locProductWiseMortalityQtyMap.get(key);
									issue.setMortalityQty(mortalityQty);
									locProductWiseMortalityQtyMap.remove(key); // delete for only 1 time mortality 
								}
								if(!issue.save()) {
									isCommit= false;	
									info = info + "T_ProductionDataFishIssue not saved";
								}
							}else {
								//mortality
								if(locProductWiseMortalityQtyMap.containsKey(key)) {
									
									issue = new X_T_ProductionDataFishIssue(Env.getCtx(), 0, get_TrxName());									
									issue.setT_ProductionDataFish_ID(T_ProductionDataFish_ID);
									issue.setM_Product_ID(Product_id);
									issue.setConsumedQty(Env.ZERO);
									issue.setName(rcvType);
									issue.setDescription(type);
									issue.setM_Locator_ID(fomloc_ID);
									issue.setAD_Org_ID(locfrom.getAD_Org_ID());
									issue.setProcessed(true);
									issue.setDateTrx(DateTrx);
									issue.setApproved_Date(DateTrx);
									issue.setMortalityQty(Env.ZERO);
									if(locProductWiseMortalityQtyMap.containsKey(key)) {
										mortalityQty  = (BigDecimal) locProductWiseMortalityQtyMap.get(key);
										issue.setMortalityQty(mortalityQty);
										locProductWiseMortalityQtyMap.remove(key); // delete for only 1 time mortality 
									}
									if(!issue.save()) {
										isCommit= false;	
										info = info + "T_ProductionDataFishIssue not saved";
									}	
								}
							}
						}
						
						//partial receive 
						if(receiveType_ID == 1) {
							if(isCommit && moveQty.compareTo(Env.ZERO) > 0 ) {
								
								int MO_AttributeSetInstanceID = createAttributeset(Producedproduct, Producedproduct.getAttributeSet(),DateTrx, get_TrxName(),batchNo);
								
								if(MO_AttributeSetInstanceID <=0) {
									isCommit= false;
									info =info +"Attribute Not Created";									
								}
								
								ArrayList issueshedOther = new ArrayList();
								
								Vector line1 = new Vector();
								line1.add(producedProduct_ID);
								line1.add(moveQty.negate());
								line1.add(MO_AttributeSetInstanceID);
								issueshedOther.add(line1);								
								
								if(Producedproductcategory.compareTo("Fish Commercial Fry Grading")==0 || 
										Producedproductcategory.compareTo("Fish Commercial Spawn")==0 ) {
									fomloc_ID=findDeliveryArea(AD_Org_ID);
								}
								
								boolean isreceived= crt.savePartial_Receive_Fish(get_TrxName(), order, order.getM_Product_ID(), 
										fomloc_ID, ad_warehouse_id, order.getQtyOrdered(), DateTrx, issueshedOther, MO_AttributeSetInstanceID);
								
								if(isreceived == false) {
									isCommit= false;
									info =info +"Recive not completed";
								}					
							}
						}else {
							//full receive
							
							//produced product
							if(isCommit && moveQty.compareTo(Env.ZERO) > 0 ) {
								
								if(fomloc_ID != order.getM_Locator_ID() && !ismale ) {
									
									if(locwiseProductQtyMap.containsKey(fomloc_ID)) {
										ArrayList producedlist = (ArrayList)locwiseProductQtyMap.get(fomloc_ID);
										
										boolean isfound = false;
										for (int ii=0; ii<producedlist.size(); ii++) {
											Vector pline= (Vector) producedlist.get(ii);
											int p_ID = (Integer) pline.get(0);
											
											if(p_ID == producedProduct_ID) {
												BigDecimal producedQty = (BigDecimal) pline.get(1);
												producedQty=producedQty.add(moveQty);
												
												pline.set(1, producedQty);
												producedlist.set(ii, pline);
												locwiseProductQtyMap.put(fomloc_ID, producedlist);
												
												isfound = true;
											}
										}	
										
										if(!isfound) {
											Vector pline= new Vector();
											pline.add(producedProduct_ID);
											pline.add(moveQty);
											producedlist.add(pline);
											
											locwiseProductQtyMap.put(fomloc_ID, producedlist);
										}
										
									}else {
										
										ArrayList producedlist = new ArrayList();
										
										Vector pline= new Vector();
										pline.add(producedProduct_ID);
										pline.add(moveQty);
										producedlist.add(pline);
										
										locwiseProductQtyMap.put(fomloc_ID, producedlist);
									}
									
								}
								
								//===============co product ============
								if(!type.equals("BOM") || ismale ) {
									
									boolean isfound= false;
									for (int jj=0; jj<COQtyMap.size(); jj++) {
										Vector pline= (Vector) COQtyMap.get(jj);
										int p_ID = (Integer) pline.get(0);
										
										if(p_ID == producedProduct_ID) {
											BigDecimal producedQty = (BigDecimal) pline.get(1);
											producedQty=producedQty.add(moveQty);
											
											pline.set(1, producedQty);
											COQtyMap.set(jj, pline);
											isfound= true;
											break;
										}								
									}
									
									if(!isfound) {
										Vector pline= new Vector();
										pline.add(producedProduct_ID);
										pline.add(moveQty);
										COQtyMap.add(pline);
									}	
								}
								//==========================
							}
						}
						
						
						
						String receiveType = "";//==== Added by Mahbub
					    Listitem item = receiveTypeField.getSelectedItem();
					    if (item != null) {
					        Object value = item.getValue();
					        if (value instanceof KeyNamePair) {
					            KeyNamePair knp = (KeyNamePair) value;
					            receiveType = knp.getName();
					        } 
					    }
					        
						if(isCommit == true && avlQty.compareTo(Env.ONE) == 0 && receiveType.equals("Full Receive")) {
							System.out.println("addToInventory()");
							isCommit = addToInventory(get_TrxName(), Product_id, fomloc_ID, avlQty);
						}//======== End by Mahbub
						
						
					}
				}
				
				//full receive
				if(receiveType_ID == 2 && isCommit) {
					issueData.clear();
					
					//issue co product and close MFG
					for (int jj=0; jj<COQtyMap.size(); jj++) {
						issueData.clear();
						Vector pline= (Vector) COQtyMap.get(jj);
						int p_ID = (Integer) pline.get(0);
						BigDecimal producedQty = (BigDecimal) pline.get(1);
						MProduct Producedproduct = new MProduct(Env.getCtx(), p_ID, null);

						int MO_AttributeSetInstanceID = createAttributeset(Producedproduct, Producedproduct.getAttributeSet(), DateTrx, get_TrxName(),batchNo);
						
						if(MO_AttributeSetInstanceID <=0) {
							isCommit= false;
							info ="Attribute Not Created";
							
						}
						
						Vector line1 = new Vector();
						line1.add(p_ID);
						line1.add(producedQty.negate());
						line1.add(MO_AttributeSetInstanceID);
						issueData.add(line1);
						
					//	ProductAttributeMap.put(p_ID,line1); //============co product
						ProductAttributeMap.put(p_ID,MO_AttributeSetInstanceID); //============co product
						int producedLoc_ID=0;
						producedLoc_ID= order.getM_Locator_ID();
						MLocator loc = new MLocator(Env.getCtx(), producedLoc_ID, null);
						Producedproduct = new MProduct(Env.getCtx(), order.getM_Product_ID(), null);
						String Producedproductcategory = Producedproduct.getM_Product_Category().getName();
						if(Producedproductcategory.compareTo("Fish Commercial Fry Grading")==0 || 
								Producedproductcategory.compareTo("Fish Commercial Spawn")==0 ) {
							producedLoc_ID=findDeliveryArea(AD_Org_ID);
						}
						
						if(issueData.size() > 0) {					
							isCommit = crt.saveIssue2(get_TrxName(), order, 0, producedLoc_ID, ad_warehouse_id, Env.ZERO,
									DateTrx, issueData, 0);
							if (isCommit == false) {
								info = info + "co_product not issued";
							}
						}
														
					}
					
					//===========issue co_product
					int producedLoc_ID=0;
					producedLoc_ID= order.getM_Locator_ID();
					MLocator loc = new MLocator(Env.getCtx(), producedLoc_ID, null);
					MProduct Producedproduct = new MProduct(Env.getCtx(), order.getM_Product_ID(), null);
					String Producedproductcategory = Producedproduct.getM_Product_Category().getName();
					if(Producedproductcategory.compareTo("Fish Commercial Fry Grading")==0 || 
							Producedproductcategory.compareTo("Fish Commercial Spawn")==0 ) {
						producedLoc_ID=findDeliveryArea(AD_Org_ID);
					}
					
										
					if(receiveQty.compareTo(Env.ZERO) > 0 && isCommit) {
						
						Producedproduct = new MProduct(Env.getCtx(), order.getM_Product_ID(), null);
						Producedproductcategory = Producedproduct.getM_Product_Category().getName();
						if(Producedproductcategory.compareTo("Fish Commercial Fry Grading")==0 || 
								Producedproductcategory.compareTo("Fish Commercial Spawn")==0 ) {
							producedLoc_ID=findDeliveryArea(AD_Org_ID);
						}
						int MO_AttributeSetInstanceID = createAttributeset(Producedproduct, Producedproduct.getAttributeSet(), DateTrx, get_TrxName(),batchNo);
						
						
						isCommit = crt.createReceipt(get_TrxName(), order, producedLoc_ID, order.getM_Product_ID(),
								MO_AttributeSetInstanceID, receiveQty, DateTrx);
						
						if(isCommit) {							
							ProductAttributeMap.put(Producedproduct.get_ID(),MO_AttributeSetInstanceID);
						}										
					}else {				
						isCommit = false;
						info = info + "close Qty not issued";
					}
					
					//System.out.println("locwiseProductQtyMap " +locwiseProductQtyMap);
					
					//============transfer other product
					if(locwiseProductQtyMap.size() > 0) {
						
						//============ Movement
						MMovement mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						String description="FishStageChangeMovement:"+DateTrx+" for PP_Order_ID:"+PP_Order_ID;
						mMovement.setDescription(description);
						int C_DocType_ID=1000022;//Material Movement 26 July 09
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						mMovement.setMovementDate(DateTrx);
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							isCommit= false;
							System.out.println("Movement not saved");
						}
						
						
						//line
						Set entries = locwiseProductQtyMap.entrySet();
						Iterator it = entries.iterator();
						while (it.hasNext() &&  isCommit && mMovement != null) {
							Map.Entry entry = (Map.Entry) it.next();
							int to_loc_ID = (int) entry.getKey();
							
							ArrayList producedlist = (ArrayList)entry.getValue();
							
							for (int ii=0; ii<producedlist.size(); ii++) {
								Vector pline= (Vector) producedlist.get(ii);
								int p_ID = (Integer) pline.get(0);
								BigDecimal producedQty = (BigDecimal) pline.get(1);
								int moveAttr_ID =0;
								if(ProductAttributeMap.containsKey(p_ID)) {
									moveAttr_ID= (Integer) ProductAttributeMap.get(p_ID);								
								}
								if(moveAttr_ID <=0) {
									isCommit= false;
								}else {
									
									StringBuffer sql = new StringBuffer("");
									int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
									sql = new StringBuffer("");
									sql.append(" SELECT coalesce(sum(qtyonhand),0) from m_storageonhand"
											+ " where m_product_ID = "+p_ID
											+" and M_AttributeSetInstance_ID= "+moveAttr_ID
											+" and M_Locator_ID= "+producedLoc_ID
											+ " and ad_client_id =" + AD_Client_ID);
									log.fine("InvSQL=" + sql.toString());
									PreparedStatement pstmt = null;
									ResultSet rs = null;
									try {
										pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
										rs = pstmt.executeQuery();
										if (rs.next()) {
											BigDecimal qty = rs.getBigDecimal(1);
											System.out.println("Storage Qty: "+qty);
										}
									} catch (SQLException e) {
										log.log(Level.SEVERE, sql.toString(), e);
										System.out.println("exp" + e.getMessage());
									} finally {
										DB.close(rs, pstmt);
										rs = null;
										pstmt = null;
									}
									
									MMovementLine mMovementLine=new MMovementLine(mMovement);
									mMovementLine.setM_Product_ID(p_ID);
									mMovementLine.setM_Locator_ID(producedLoc_ID);
									mMovementLine.setM_LocatorTo_ID(to_loc_ID);
									mMovementLine.setM_AttributeSetInstance_ID(moveAttr_ID);
									mMovementLine.setM_AttributeSetInstanceTo_ID(moveAttr_ID);
									mMovementLine.setMovementQty(producedQty);
									mMovementLine.setAD_Org_ID(loc.getAD_Org_ID());
									boolean isSavemMovementLine=mMovementLine.save();
									if(!isSavemMovementLine)
									{
										isCommit= false;
										System.out.println("MovementLine not saved");
									}																
								}														
							}						
						}					
						//================ complete Movement
						if(mMovement != null && isCommit) {
							mMovement.setDocAction(mMovement.DOCACTION_Complete);
							boolean isProcessed = false;
							isProcessed = mMovement.processIt(mMovement.DOCACTION_Complete);
							if (isProcessed == false) {
								isCommit = false;
								info = info + "<br> Movment Not completed.  "
										+ mMovement.getProcessMsg();
							}else {
								if(!mMovement.save()) {
									isCommit = false;
									info = info + "<br> Movment Not completed.  "
											+ mMovement.getProcessMsg();							
								}else {
									Production.setM_Movement_ID(mMovement.get_ID());
								}
							}
						}					
					}
					
					if(isCommit) {
						Production.setIsClosed(true);
						Production.setProcessed(true);
						if(!Production.save()) {
							isCommit= false;
						}
					}
				}
				

				//commit
				if (isCommit == true) {
					trx.commit();
					isSave = true;
					FDialog.info(m_WindowNo, form, "Data Approved.");

					if (trx != null) {
						trx.close();
						set_TrxName(null);
					}
				} else {
					isCommit = false;
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep " + e1.getMessage());
					}
					String lastError = CLogger.retrieveErrorString("");
					String retMsg = lastError
							+ "<br><font color=red><br>Error: Production not saved . Please try again.</font>";
					FDialog.error(m_WindowNo, "Error", "" + retMsg);
				}
			} else {
				System.out.println("Error :Transaction " + trx.getTrxName() + " is unable to Active.Please try again.");
				info = info + "<font color=red>Error :Transaction: " + trx.getTrxName()
						+ " is unable to Active.Please try again.</font>";
				FDialog.error(m_WindowNo, "Error", "" + info);
				isSave = false;
			}
		} catch (Exception ex) {
			System.out.println("production order exception " + ex.getMessage());
			info = "<font color=red> Error :Issue  Not Saved.Plese Give entry Again.</font>" + ex.getMessage();
			FDialog.error(m_WindowNo, "Error", "" + info);
			isSave = false;
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			FDialog.error(m_WindowNo, "Error", "" + info + ex.getMessage());
		} finally {
			if (trx != null)
				trx.close();
		}
	}
	
	private int findDeliveryArea( int AD_Org_ID) {
		
		int DeliveryArea_ID = 0;
		String sql = " Select m_locator_ID from m_locator where value like '%DeliveryArea%' and isActive='Y' and AD_Org_ID = "+AD_Org_ID ;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				DeliveryArea_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return DeliveryArea_ID;
	}

	private String inventoryCheck() {

		String msg = "@OK@";

		for (int loc = 0; loc < m_selectionList.size(); loc++)//
		{			
			if (isSelectionSelected(m_selectionList.get(loc))) {
				Object source = m_selectionList.get(loc);
				Textbox mortality = (Textbox) mortalityList.get(loc);
				int Product_id = m_productList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
				
				Label m_qty = (Label) m_qtyList.get(loc);
				BigDecimal avlQty = new BigDecimal(m_qty.getValue());

				BigDecimal isAvailqnty = Env.ZERO;
				if (isAvailqnty.compareTo(avlQty) < 0) {
					msg = msg + "\nInsufficient inventory for " + mproduct.getValue() + "_" + mproduct.getName()
							+ ",Can not continue.";

				}			
			}
		}		
		return msg;

	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = true;
		if (OK) {
			Object orgFieldValue = orgField.getValue();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				OK = true;
			} else {
				OK = false;
			}
		}
		confirmPanel.setEnabled("Ok", OK);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */
	private void cmd_selection(Object source) {		
	}// cmd_selection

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
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object Source = e.getSource();

		if (((String) name).equals("AD_Org_ID")) {
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			} else {
				AD_Org_ID = 0;
			}
			
			KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
			wareHouseField.removeAllItems();
			dispose();

			for (int i = 0; i < keyNamePair.length; i++) {
				wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
			}
			
			T_ProductionDataFish_ID = 0;
			KeyNamePair[] batchNoKeyNamePair = getbatchNo(AD_Org_ID, ad_warehouse_id);
			batchnofield.removeAllItems();
			for (int i = 0; i < batchNoKeyNamePair.length; i++) {
				batchnofield.appendItem(batchNoKeyNamePair[i].getName(), batchNoKeyNamePair[i]);
			}
			
		}
		
	} // vetoableChange

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE  AD_Org_ID=" + orgId
				+ " ORDER BY Value";

		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	public int getStatusID() {
		return statusID;
	}

	public void setStatusID(int status_id) {
		statusID = status_id;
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

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}

	public ArrayList getExistingMOUnprocessed(int AD_Org_ID ) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
 		sql = new StringBuffer("");
		sql.append(
				// 22 July 10
				"SELECT" + " issue.M_Product_ID,  p.Value as pcode, p.Name as pname," + // 1.2.3
						" round( coalesce(sum(issue.ConsumedQty),0) +coalesce(sum(issue.movementqty),0) "
						+ "  - coalesce((select coalesce(sum(issue2.MortalityQty),0) from t_productiondatafishissue issue2 "
						+ "    where issue2.T_ProductionDataFish_ID = s.T_ProductionDataFish_ID "
						+ "    and (issue2.Reference_M_Product_ID =issue.M_Product_ID or issue2.M_Product_ID =issue.M_Product_ID ) "
						+ "   and issue2.M_Locator_ID =  issue.m_locator_ID " + "     and issue2.Processed ='Y' "
						+ "   ),0)" + ",0) AS avlQty , " + // 4
						" s.T_ProductionDataFish_ID , issue.m_locator_ID" + // 5,6
						" FROM T_ProductionDataFish s"
						+ " join t_productiondatafishissue issue on(issue.T_ProductionDataFish_ID = s.T_ProductionDataFish_ID )"
						+ " INNER JOIN M_Product p ON (issue.M_Product_ID=p.M_Product_ID)" + " WHERE " + " s.AD_Org_ID="
						+ AD_Org_ID + " "
						+ " AND p.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "
						+ "			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category "
						+ "  WHERE name IN( 'Fish Parent' ,'Fish Commercial') " + "and ad_client_id = " + AD_Client_ID
						+ "		" + "	UNION "
						+ "			SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
						+ "			FROM included_m_product_category pcr, m_product_category pc "
						+ "			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
						+ "		SELECT m_product_category_id " + "		FROM included_m_product_category))::numeric[]) "
						+ " AND s.AD_Client_ID=" + AD_Client_ID + "  and s.Processed ='N' and s.isclosed='N' "
						+ " and s.T_ProductionDataFish_ID =  " + T_ProductionDataFish_ID
						+ " and issue.processed='Y' and issue.isactive='Y' " + " and s.PP_Order_ID > 0"
						+ " group by s.batch, issue.M_locator_ID,issue.M_product_ID,p.Value ,p.Name,s.T_ProductionDataFish_ID  "
						+ " having coalesce(sum(issue.ConsumedQty),0)+coalesce(sum(issue.movementqty),0) "
						+ "  - coalesce((select coalesce(sum(issue2.MortalityQty),0) from t_productiondatafishissue issue2 "
						+ "    where issue2.T_ProductionDataFish_ID = s.T_ProductionDataFish_ID "
						+ "    and (issue2.Reference_M_Product_ID =issue.M_Product_ID or issue2.M_Product_ID =issue.M_Product_ID ) "
						+ "   and issue2.M_Locator_ID =  issue.m_locator_ID " + "     and issue2.Processed ='Y' "
						+ "   ),0)" + " >0 " + " order by issue.m_locator_ID, pcode desc ");

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {

				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getBigDecimal(4)); // 2-Qty available
				line.add(rs.getInt(5)); // 3 s.T_ProductionDataFish_ID
				line.add(rs.getInt(6)); // 4 issue.m_locator_ID
				data.add(line);

			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;
	}

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getbatchNo(int ad_org_ID, int wh_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT distinct td.T_ProductionDataFish_ID,td.batch " + " FROM  T_ProductionDataFish td "
				+ " WHERE td.T_ProductionDataFish_ID in  " 
				+ " (select distinct pdfi.T_ProductionDataFish_ID "
				+ "	from T_ProductionDataFishIssue pdfi "
				+ "	join T_ProductionDataFish pdata on (pdata.T_ProductionDataFish_ID = pdfi.T_ProductionDataFish_ID) "
				+ "  join m_locator ml on (ml.m_locator_ID = pdfi.m_locator_ID and ml.M_Warehouse_ID = " + wh_ID + ") "
				+ " where pdfi.isactive ='Y' and pdfi.Processed ='N' and pdata.isclosed='N' "
				+ " and (pdfi.name like 'FishStageChange'  or pdfi.name like 'FishPartialReceive' ) "
				+ " )"
				+ " order by td.T_ProductionDataFish_ID  ";

		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	private boolean checkPreviousEntry(int AD_Org_ID, int ad_warehouse_id,
			int T_ProductionDataFish_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean processedEntry = false;

		String sql = "select 1 " + " from T_ProductionDataFish t  " + " where " + " t.ad_client_id= " + AD_Client_ID
				+ " and t.AD_Org_ID= " + AD_Org_ID + "  and t.T_ProductionDataFish_ID = " + T_ProductionDataFish_ID
				+ " and isclosed='N' " + " and t.T_ProductionDataFish_ID in  " + " ("
				+ " select T_ProductionDataFish_ID from T_ProductionDataFishIssue " + " where "
				+ " (name like 'FishStageChange'  or name like 'FishPartialReceive' )" + " and Processed= 'N' "
				+ " and isactive ='Y' " + ") " + "";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				processedEntry = true;
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return processedEntry;
	}

	private int getBomProduct_Male(int M_Product_ID) {

		int product_ID = 0;
		String sql = " select ln.m_product_ID " + " from pp_product_bomline ln"
				+ " join m_product mp on(mp.m_product_ID  =ln.m_product_ID)  " + " where  ln.pp_product_bom_ID in"
				+ "(select bom.pp_product_bom_ID " + "	from   pp_product_bomline bln"
				+ " join pp_product_bom bom on (bom.pp_product_bom_ID= bln.pp_product_bom_ID) "
				+ " where bln.m_product_id = " + M_Product_ID + " and bln.componenttype='CO' )"
				+ " and ln.componenttype='CP' and mp.name like '% Male%'" + " and ln.AD_Client_ID= " + AD_Client_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				product_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return product_ID;
	}

	private ArrayList getBomCOProductWithoutMale(int product_id) {

		ArrayList list = new ArrayList();

		String sql = " select distinct ln.m_product_ID " + " from pp_product_bomline ln  "
				+ " join m_product mp on(mp.m_product_ID  =ln.m_product_ID)  " + " where  ln.pp_product_bom_ID in"
				+ "(select bom.pp_product_bom_ID " + "	from   pp_product_bomline bln"
				+ " join pp_product_bom bom on (bom.pp_product_bom_ID= bln.pp_product_bom_ID) "
				+ " where bln.m_product_id = " + product_id + " and bln.componenttype='CO' )"
				+ " and ln.componenttype='CP' and mp.name not like '% Male%' " + " and ln.AD_Client_ID= "
				+ AD_Client_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				list.add(rs.getInt(1));
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return list;
	}

	private ArrayList getBomCOProduct(int product_id) {

		ArrayList list = new ArrayList();

		String sql = " select distinct ln.m_product_ID " + " from pp_product_bomline ln  "
				+ " join m_product mp on(mp.m_product_ID  =ln.m_product_ID)  " + " where  ln.pp_product_bom_ID in"
				+ "(select bom.pp_product_bom_ID " + "	from   pp_product_bomline bln"
				+ " join pp_product_bom bom on (bom.pp_product_bom_ID= bln.pp_product_bom_ID) "
				+ " where bln.m_product_id = " + product_id + " and bln.componenttype='CO' )"
				+ " and ln.componenttype='CP' " + " and ln.AD_Client_ID= " + AD_Client_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				list.add(rs.getInt(1));
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return list;
	}
	

	private int getTempdataEntryofReceive(int temp_ID, int loc_ID, int m_Product_ID, int producedProduct_ID) {
		
		int rec_ID = 0;
		String sql = " select coalesce(ln.T_ProductionDataFishIssue_ID,0) " 
				+ " from T_ProductionDataFishIssue ln"
				+ " where  ln.T_ProductionDataFish_ID = "+temp_ID
				+ " and ln.M_Locator_ID ="+loc_ID
				+" and ( ln.Name like 'FishPartialReceive' or ln.Name like 'FishStageChange' ) "
				+" and ln.Processed ='N' "
				+" and ln.ConsumedProduct_ID = "+m_Product_ID 
				+" and ln.m_Product_ID = "+producedProduct_ID 
				;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				rec_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return rec_ID;
	}

	// --------Ayesha
	private int createAttributeset(MProduct bproduct, MAttributeSet mAttributeSet1, Timestamp DateTrx, String trxname, String batchno) {
		
		String desc = "";
		MAttributeSet mAttributeSet = bproduct.getAttributeSet();
		int M_AttributeSetInstance_ID = 0;
		if (M_AttributeSetInstance_ID == 0 && mAttributeSet != null) {

			if (mAttributeSet.isGuaranteeDate()) {
				desc = batchno + "_" + DateTrx.toString().substring(0, 10);
				MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0, trxname);
				mAttributeSetInstance1.setDescription(desc);
				mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
				mAttributeSetInstance1.setGuaranteeDate(DateTrx);
				mAttributeSetInstance1.save();
				M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();

			} else {
				isCommit = false;
				info = info + "<font color=red>Error :AttributeSet: " + get_TrxName()
						+ " isGuaranteeDate should be mandatory in AttributeSet</font>";
			}
		}
		return M_AttributeSetInstance_ID;

	}

	private boolean getGender(MProduct product) {
		boolean ismale = false;
		if(product.getName().toLowerCase().contains(" male")) {
			ismale = true;
		}
		return ismale;
	}
	
	private void Void() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		DB.executeUpdateEx("DELETE t_productiondatafishissue "
				+ " WHERE t_productiondatafish_ID=" + T_ProductionDataFish_ID
				+" and Processed ='N' "
				+ " and (name ='FishStageChange' or name ='FishPartialReceive' )"
				, null);
	}
	
	private boolean addToInventory(String trxname, int prod_id, int loc_id, BigDecimal avlQty) {//======Added by Mahbub on: 10-05-2026
		boolean isSave = false;
		
		int org_id = 0;
		Object value1 = orgField.getValue();						
		if (value1 instanceof Integer) {
			org_id = (Integer) value1;
		}
		
		int warehouse_id = 0;
		ListItem listitemWareHouse = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		Object wareHouseFieldvalue = null;
		if (listitemWareHouse != null) {
			wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
			wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
			warehouse_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();
		}
		
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		int m_attributesetinstance_id = getAttributeID(prod_id);
		
								
		try
		{
			boolean isAtLeastOneSelected=false;
			String description="";
			
			MInventory mInventory=null;
			String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
			int M_Product_ID = 0;
			boolean isSaveSO=false;
			
			int c_doctype_id = getDocType("Internal Use Inventory");
			
			int c_charge_id = getCharge();
			
			if(productList != null)
			{
		      	
		      	mInventory=new MInventory(Env.getCtx(), 0, trxname);
		      
		      	mInventory.setAD_Org_ID(org_id);
		      	mInventory.setM_Warehouse_ID(warehouse_id);
		      	mInventory.setMovementDate(DateTrx);
		      	mInventory.setC_DocType_ID(c_doctype_id);
		      	mInventory.setDocAction(mInventory.DOCACTION_Complete);		      	
		      	mInventory.setIsApproved(true);
		      	mInventory.setProcessed(false);
				isSaveSO = mInventory.save();
				int mInventory_ID = mInventory.get_ID();

				if(isSaveSO) {
					isSave = true;
				}else {
					isSave = false;
				}
				int LineNo=10;

				if(isSaveSO){
											
					MInventoryLineExt mInventoryLine=null;
					mInventoryLine=new MInventoryLineExt(mInventory);
					boolean isSave_mInventoryLine=false;
					
					mInventoryLine.setM_Inventory_ID(mInventory_ID);
					mInventoryLine.setInventoryType("C");
					mInventoryLine.setAD_Org_ID(org_id);
					mInventoryLine.setM_Product_ID(prod_id);
					
					mInventoryLine.setM_AttributeSetInstance_ID(m_attributesetinstance_id);
					mInventoryLine.setC_Charge_ID(c_charge_id);
					
					mInventoryLine.setQtyInternalUse(avlQty);
					mInventoryLine.setLine(LineNo);
					mInventoryLine.setM_Locator_ID(loc_id);
										
					mInventoryLine.setProcessed(false);
					isSave_mInventoryLine=mInventoryLine.save();

					if(isSave_mInventoryLine) {
						mInventory.setDocStatus("CO");
						if(mInventory.save()) {
							isSave = true;
						}else {
							isSave = false;
						}
						
					}else {
						isSave = false;
					}											
				}
			}

		}
		catch(Exception ex)
		{
			
		}
															
		return isSave;
	}//addToInventory
	
	private int getAttributeID(int prod_id) { //======Added by Mahbub on: 10-05-2026
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT DISTINCT\n"
				+ "    ms.m_attributesetinstance_id,\n"
				+ "    masi.description\n"
				+ "FROM m_storage ms\n"
				+ "JOIN m_attributesetinstance masi\n"
				+ "    ON masi.m_attributesetinstance_id = ms.m_attributesetinstance_id\n"
				+ "WHERE ms.m_product_id = ?;";
		
		int m_attributesetinstance_id = 0; 	
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, AD_Client_ID);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_attributesetinstance_id = rs.getInt(1);
			}
		}catch(Exception e1) {
			log.log(Level.SEVERE, sql, e1);
			
		}finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return m_attributesetinstance_id;
	}//getAttributeID
	
	private int getDocType(String name) { //======Added by Mahbub on: 18-05-2026
		int C_DocTypeTarget_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT C_Doctype_ID FROM " + " C_Doctype " + " WHERE name = ?"
				+ " and AD_Client_ID = ? "; 
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setString(1, name);
			pstmt.setInt(2, AD_Client_ID);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				C_DocTypeTarget_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql + e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return C_DocTypeTarget_ID;
	}//getDocType
	
	private int getCharge() { //======Added by Mahbub on: 18-05-2026

		int C_Charge_ID = 0;

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Charge_ID,name from C_Charge where ad_client_ID=?"
				+ "		 and name = 'Inventory Adjustment-Crack Eggs'";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, AD_Client_ID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Charge_ID = rs.getInt(1);
			}

		} catch (SQLException e) {
			System.out.println("exp::" + e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
		}

		return C_Charge_ID;
	}//getCharge
	
}
