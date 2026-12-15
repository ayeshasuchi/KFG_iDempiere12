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
import org.sysnova.process.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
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
import org.zkoss.zul.Messagebox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * @Ayesha
 * This WDailyProductionDataEntry1 is for Bird Daily ProductionData Entry Std Cost

 */

public class WDailyProductionDataEntry1 extends DailyProductionDataEntry
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WDailyProductionDataEntry1.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	/** List of all selections */
	private ArrayList m_dateList = new ArrayList();
	/** List of all date */
	private ArrayList<Integer> m_dayList1 = new ArrayList<Integer>();
	/** List of all day */
	private ArrayList m_dayList = new ArrayList();
	/** List of all day */
	private ArrayList lighthrsList = new ArrayList();
	/** List of all light hours */
	private ArrayList WtrCnsmpList = new ArrayList();
	/** List of all water consumption */
	private ArrayList MaxTmpList = new ArrayList();
	/** List of all Max temp. */
	private ArrayList MinTmpList = new ArrayList();
	/** List of all Min Temp */
	private ArrayList BdyWghtList = new ArrayList();
	/** List of all Body Weight */
	private ArrayList UniformityList = new ArrayList();
	/** List of all Uniformity */
	private ArrayList DescriptionList = new ArrayList();
	/** List of all Description */
	private ArrayList issueprodList = new ArrayList();
	/** List of all extra issue products */
	private ArrayList avlqtyList = new ArrayList();
	/** List of all MO products quantities */
	private ArrayList issueqtyList = new ArrayList();
	/** List of issue products quantities */
	private ArrayList MoveqtyList = new ArrayList();
	/** List of moveQty */
	private ArrayList SaleqtyList = new ArrayList();
	/** List of iSaleqty */
	private ArrayList StatButtonList = new ArrayList();
	/** List of iSaleqty */
	private ArrayList issueButtonList = new ArrayList();
	/** List of iSaleqty */
	private ArrayList m_selectionList1 = new ArrayList();
	/** List of all selections */
	private ArrayList m_qtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	/** List of all MO products */
	private ArrayList<Integer> m_productList1 = new ArrayList<Integer>();
	/** List of all MO products */
	private ArrayList<Integer> m_productList000 = new ArrayList<Integer>();
	/** List of all MO products */
	private ArrayList flList = new ArrayList<String>();
	/** List of all MO products */
	private ArrayList mortalityList = new ArrayList();
	/** List of all quantities */
	private HashMap<Checkbox, Vector> statList = new HashMap<Checkbox, Vector>();
	/** List of production id */
	private HashMap<Vector, Integer> production_idList = new HashMap<Vector, Integer>();
	/** List of production id */
	private ArrayList FlockList = new ArrayList();
	private ArrayList OrderInfoData = new ArrayList();
	private ArrayList<Integer> MAttributesetinstanceList = new ArrayList<Integer>();

	private ArrayList<String> FlockNoList = new ArrayList<String>();
	private ArrayList<String> ValueList = new ArrayList<String>();
	private ArrayList<String> SelectFlock = new ArrayList<String>();
	private ArrayList issueList = new ArrayList();
	private ArrayList data = new ArrayList();
	/** List of all data of MO */
	// private ArrayList extraProductList=new ArrayList();/** List of all
	// extraProduct */
	private HashMap<Integer, ArrayList> extraProductList_by_order = new HashMap<Integer, ArrayList>();
	private ArrayList orderList = new ArrayList();
	private ArrayList Deletelist = new ArrayList();
	private ArrayList issueData = new ArrayList();
	private String finishedProduct = "";
	private String ExtraProduct = "";

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox FlockField = new Listbox();
	private Label orgLabel = new Label();
	// private WEditor orgField;
	private WTableDirEditor orgField;
	private Groupbox xtaProdMainPanel = new Groupbox();
	private Groupbox xtaProdSubPanel = new Groupbox();
	private Label locatorLabel = new Label();
	private Label FlockLabel = new Label();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	Row productColRow = null;
	MLookup lookupProduct = null;
	Panel productListPanel = new Panel();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	// Rows eggRows = productLayout.newRows();
	Grid xtraproductLayout = new Grid();
	Rows xtraproductRows = xtraproductLayout.newRows();
	////////////////////////////////////////////////////////////////////////
	/** MWindow */
	private GridWindow m_mWindow = null;
	/** GridController */
	// private ADTabpanel m_gridController = null;
	/** MTab pointer */
	private GridTab m_mTab = null;
	private String trxName = "";
	private String orderID_Data = "";

	Trx trx = null;
	Properties ctx = Env.getCtx();
	GridField m_gridField = null;
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	Panel parameterPanel = new Panel();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Label wareHouseLabel = new Label();
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	private int ad_warehouse_id = 0;

	Row productRow = null;
	Row eggRow = null;
	Row xtraproductRow = null;
	Groupbox xtraproductListPanel = new Groupbox();
	Row DOCColRow = null;
	Panel DOCListPanel = new Panel();
	private String info = "";
	int M_Production_ID = 0;
	int statusID = 0;
	boolean isSave = false;
	boolean is = false;
	boolean isEntered = false;
	int week = 0;
	String versionNo = "v 1";
	// 1.4.1 2010/12/21";

	/////////////////////////////////////////////////////////////
	ArrayList productList = new ArrayList();
	HashSet productIDList = new HashSet();
	HashSet attibuteSetInstanceIDList = new HashSet();
	HashSet eggProductIDList = new HashSet();

	HashMap statlistProduct = new HashMap();
	HashMap issuelistProduct = new HashMap();
	HashMap issueProductTotal = new HashMap();
	private int firstM_product_ID = 0;

	HashMap deleteMap = new HashMap();
	int AD_Client_ID = 0;

	//////////////////////////////////////////////////////////

	private ArrayList m_nextdateList = new ArrayList();
	/** List of all date */
	private ArrayList saleQtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList meatQtyList = new ArrayList();
	/** List of all quantities */
	//private ArrayList salePriceList = new ArrayList();
	/** List of all quantities */
	private ArrayList nextProductList = new ArrayList();

	/** List of all quantities */
	//////////////////////////////////////////////////////////

	public WDailyProductionDataEntry1() {

		log.info("");
		try {
			Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			confirmPanel = new ConfirmPanel(true);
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

		if (m_selectionList1 != null)
			m_selectionList1.clear();

		if (m_productList != null)
			m_productList.clear();

		if (m_productList1 != null)
			m_productList1.clear();

		if (productListPanel != null)
			productListPanel.getChildren().clear();

		if (productRows != null)
			productRows.getChildren().clear();

		if (productRow != null)
			productRow.getChildren().clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (orderList != null)
			orderList.clear();

		if (issueData != null)
			issueData.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		if (m_dateList != null)
			m_dateList.clear();
		if (m_nextdateList != null)
			m_nextdateList.clear();
		

		if (m_dayList != null)
			m_dayList.clear();

		if (m_dayList1 != null)
			m_dayList1.clear();

		if (data != null)
			data.clear();

		if (lighthrsList != null)
			lighthrsList.clear();

		if (WtrCnsmpList != null)
			WtrCnsmpList.clear();

		if (MaxTmpList != null)
			MaxTmpList.clear();

		if (MinTmpList != null)
			MinTmpList.clear();

		if (BdyWghtList != null)
			BdyWghtList.clear();

		if (UniformityList != null)
			UniformityList.clear();

		if (DescriptionList != null)
			DescriptionList.clear();

		if (issueprodList != null)
			issueprodList.clear();

		if (avlqtyList != null)
			avlqtyList.clear();

		if (issueqtyList != null)
			issueqtyList.clear();

		if (mortalityList != null)
			mortalityList.clear();

		if (Deletelist != null)
			Deletelist.clear();

		if (FlockList != null)
			FlockList.clear();

		if (issueList != null)
			issueList.clear();

		if (FlockNoList != null)
			FlockNoList.clear();

		if (SelectFlock != null)
			SelectFlock.clear();

		if (MoveqtyList != null)
			MoveqtyList.clear();

		if (SaleqtyList != null)
			SaleqtyList.clear();

		if (ValueList != null)
			ValueList.clear();

		if (StatButtonList != null)
			StatButtonList.clear();

		if (issueButtonList != null)
			issueButtonList.clear();

		if (flList != null)
			flList.clear();

		if (statList != null)
			statList.clear();

		if (Deletelist != null)
			Deletelist.clear();

		if (issueList != null)
			issueList.clear();

		if (production_idList != null)
			production_idList.clear();

		m_productList000.clear();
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
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		FlockLabel.setValue("FLock No.:");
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
		row1.setStyle("background-color:#FFF5EE");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");

		// row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		wareHouseField.setWidth("250px");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		// row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		locatorField.setWidth("250px");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		/*
		 * row1 = rows.newRow(); row1.appendChild(dateLabel);
		 * row1.appendChild(dateField.getComponent());
		 */
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private void createSelectionPanel1() {
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo);
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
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
		row1.setStyle("background-color:#FFF5EE");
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
		wareHouseField.setWidth("250px");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		if (locatorKeyNamePair != null && locatorKeyNamePair.length > 1) {
			locatorField.setSelectedIndex(0);
		}
		row1.appendCellChild(locatorLabel, 1);
		locatorField.setWidth("250px");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		/*
		 * row1 = rows.newRow(); row1.appendChild(dateLabel);
		 * row1.appendChild(dateField.getComponent());
		 */
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel1

	private void createSelectionPanel2() {
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo);
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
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
		row1.setStyle("background-color:#FFF5EE");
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
		wareHouseField.setWidth("250px");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		locatorField.setWidth("250px");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		/*
		 * row1 = rows.newRow(); row1.appendChild(dateLabel);
		 * row1.appendChild(dateField.getComponent());
		 */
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
		m_selectionList1.clear();
		m_productList.clear();
		m_productList000.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		FlockList.clear();
		StatButtonList.clear();
		issueButtonList.clear();
		finishedProduct = "";
		statList.clear();
		data.clear();
		SelectFlock.clear();
		m_productList1.clear();
		// extraProductList.clear();
		mortalityList.clear();
		flList.clear();
		FlockNoList.clear();
		orderList.clear();
		m_dateList.clear();
		m_nextdateList.clear();
		m_dayList.clear();
		m_dayList1.clear();
		production_idList.clear();

		// =============================
		productList.clear();
		productIDList.clear();
		attibuteSetInstanceIDList.clear();
		eggProductIDList.clear();
		statlistProduct.clear();
		issuelistProduct.clear();
		issueProductTotal.clear();
		deleteMap.clear();

		// =====================
		saleQtyList.clear();
		meatQtyList.clear();
		//salePriceList.clear();
		nextProductList.clear();
		// =====================

		// ===========================
		// getFlock();
		grpSelectProd.setWidth("98%");
		grpSelectProd.setHeight("38%");
		grpSelectProd.setStyle("position:absolute; overflow:auto");
		// addXtraProductPanel(); //issue product
		form.appendChild(confirmPanel);
		confirmPanel.setStyle("boder: normal;position:absolute; top:80%; left: 80%;overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		Caption title = new Caption("Select");

		if (grpSelectProd != null) {
			grpSelectProd.getChildren().clear();
		}
		grpSelectProd.appendChild(title);
		if (M_Locator_ID > 0 && ad_warehouse_id > 0 && AD_Org_ID > 0) {
			title.setLabel("Data Entry");
			display(M_Locator_ID, ad_warehouse_id, AD_Org_ID);
			enableOK();
		}
	} // createMainPanel

	/**************************************************************************
	 * Create Extra product Panel.
	 */
	private void addXtraProductPanel() {
		if (xtraproductRows != null) {
			xtraproductRows.getChildren().clear();
		}
		if (xtraproductRow != null) {
			xtraproductRow.getChildren().clear();
		}
		if (xtaProdSubPanel != null) {
			xtaProdSubPanel.getChildren().clear();
		}
		if (xtaProdMainPanel != null) {
			xtaProdMainPanel.getChildren().clear();
		}
		ExtraProduct = "";
		ExtraProduct = ExtraProduct + "<b><font size=2><center>Issue Product</center></font></b>"
				+ "<table border='1'>";
		xtaProdMainPanel.getChildren().clear();
		String title1 = "Issue product";
		Caption title = new Caption(title1);
		xtaProdMainPanel.appendChild(title);
		xtaProdMainPanel.setWidth("70%");
		form.appendChild(xtaProdMainPanel);
		xtaProdMainPanel.setStyle(" font-style:oblique;position:absolute;top:52%; bottom: 0.1%; overflow:auto;");

		if (issuelistProduct.size() > 0) {
			xtaProdSubPanel.appendChild(xtraproductLayout);
			xtaProdMainPanel.appendChild(xtaProdSubPanel);
			reloadproduct();
			ExtraProduct = ExtraProduct + "</table>";
		}
	}

	/**************************************************************************
	 * load MO product.
	 */
	private void reloadproduct() {
		ExtraProduct = ExtraProduct + "<tr BGCOLOR='#87AFC7' >" + "<td><font size=2>" + "<b>Product </b></font></td>"
				+ "<td><font size=2>Issue Product</font></td>" + "<td><font size=2>Issue Qty</font></td></tr>";

		xtraproductRow = xtraproductRows.newRow();
		xtraproductRow.setStyle("background-color:  #b3e5fc ;font-weight:bold");
		xtraproductRow.appendCellChild(new Label("Product"), 1);
		xtraproductRow.appendCellChild(new Label("Issue Product"), 4);
		xtraproductRow.appendCellChild(new Label("Issue Qty"), 1);
		//xtraproductRow.appendCellChild(new Label("Batch No. and Expire Data"),3);
		xtraproductRow.appendCellChild(new Label("Delete"), 1);
		issueProductTotal.clear();
		//issuelistProduct.entrySet();
		Set entries = issuelistProduct.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			String key = (String) entry.getKey();

			String pID = key.split("-")[0];

			int main_product_ID = Integer.valueOf(pID);
			MProduct Pproduct = new MProduct(Env.getCtx(), main_product_ID, null); // header

			boolean isshown = false;

			ArrayList issueproductList = (ArrayList) entry.getValue();
			for (int m = 0; m < issueproductList.size(); m++) {

				xtraproductRow = xtraproductRows.newRow();
				xtraproductRow.setStyle("font-weight:bold");

				Vector productLine = (Vector) issueproductList.get(m);
				int xid = Integer.valueOf(productLine.get(1) + "").intValue();
				BigDecimal qty = (BigDecimal) productLine.get(2);
				//String attribute = productLine.get(3) + "";
				if(issueProductTotal.containsKey(xid)) {
					BigDecimal qtypre= (BigDecimal) issueProductTotal.get(xid);
					qtypre=qtypre.add(qty);
					issueProductTotal.put(xid, qtypre);
				}
				else {
					issueProductTotal.put(xid, qty);
				}
				
				MProduct product = new MProduct(Env.getCtx(), xid, null); // issue
				Checkbox cb = (Checkbox) productLine.get(5);

				if (isshown == false) {

					Label MP = new Label(Pproduct.getValue());
					MP.setStyle("color: #1b4f72 ;font-weight:bold");
					xtraproductRow.appendCellChild(MP, 1);
					isshown = true;
					ExtraProduct = ExtraProduct + "<tr>" + "<td><font size=-1>" + Pproduct.getValue() + "</font></td>"
							+ "<td><font size=-1>" + product.getValue() + "_" + product.getName() + "</font></td>"
							+ "<td><font size=-1>" + qty + "</font></td> </tr>";
				} else {
					Label MP = new Label("");
					MP.setStyle("color: #1b4f72 ;font-weight:bold");
					xtraproductRow.appendCellChild(MP, 1);

					ExtraProduct = ExtraProduct + "<tr>" + "<td><font size=-1>" + Pproduct.getValue() + "</font></td>"
							+ "<td><font size=-1>" + product.getValue() + "_" + product.getName() + "</font></td>"
							+ "<td><font size=-1>" + qty + "</font></td>" + "</tr>";
				}

				xtraproductRow.appendCellChild(new Label(product.getValue() + "_" + product.getName()), 4); // extra
																											// product
				xtraproductRow.appendCellChild(new Label(qty + ""), 1); // extra qnty
				// if(attribute.length()>0)
				// {
				//xtraproductRow.appendCellChild(new Label(attribute), 3);
				// }
				// cb.setImage("/images/Cancel16.png");
				cb.setSelected(false);
				cb.setEnabled(true);
				cb.addActionListener(this);
				xtraproductRow.appendCellChild(cb, 1);

				Vector infolist = new Vector();
				infolist.add(main_product_ID);
				infolist.add(m);
				deleteMap.put(cb, infolist);

			}
		}

	}
	/**
	 * Display MO order
	 * 
	 * @param m_Locator_ID
	 * @param ad_warehouse_id
	 * @param ad_Org_ID
	 */
	private void display(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID) {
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

		data.clear();
		FlockList.clear();
		orderList.clear();
		MAttributesetinstanceList.clear();
		productionDate =null;
		currentFlock = "";

		productList = getProductList(AD_Org_ID, M_Locator_ID);
		if (productList != null && productList.size() > 0) {

			productRow = productRows.newRow();
			productRow.setStyle(
					"background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label lbl = new Label("Select");
			lbl.setStyle("font-weight:bold");
			// lbl.setWidth("25px");
			productRow.appendCellChild(lbl, 1);

			Label lbldate = new Label("Last Growing Date");
			lbldate.setStyle("font-weight:bold");
			/// lbldate.setWidth("15px");
			productRow.appendCellChild(lbldate, 2);

			Label lblday = new Label("Week-Day");
			lblday.setStyle("font-weight:bold");
			// lblday.setWidth("15px");
			productRow.appendCellChild(lblday, 2);

			Label lfl = new Label("Flock");
			lfl.setStyle("font-weight:bold");
			// lfl.setWidth("15px");
			productRow.appendCellChild(lfl, 1);

			Label lblProduct = new Label("Growing Bird Code");
			lblProduct.setStyle("font-weight:bold");
			// lblProduct.setWidth("20px");
			productRow.appendCellChild(lblProduct, 2);

			Label lblAvailableQty = new Label("Available Bird Qty");
			lblAvailableQty.setStyle("font-weight:bold");
			// lblAvailableQty.setWidth("20px");
			productRow.appendCellChild(lblAvailableQty, 2);

			Label stat = new Label("Statistics");
			stat.setStyle("font-weight:bold");
			// stat.setWidth("40px");
			productRow.appendCellChild(stat, 2);

			Label lblissue = new Label("Issue Product");
			lblissue.setStyle("font-weight:bold");
			// lblissue.setWidth("40px");
			productRow.appendCellChild(lblissue, 2);
			
			Label lblMortality = new Label("Mortality (Bird) Qty");
			lblMortality.setStyle("font-weight:bold");
			// lblMortality.setWidth("40px");
			productRow.appendCellChild(lblMortality, 2);

			// ======================
			lbl = new Label("Lame Bird Sale Qty (Total Pcs)");
			lbl.setStyle("font-weight:bold");
			productRow.appendCellChild(lbl, 2);

			lbl = new Label("Lame Bird Sales In KG (Total Kg)");
			lbl.setStyle("font-weight:bold");
			productRow.appendCellChild(lbl, 2);

			//lbl = new Label("Sale Price (Total Tk)");
			//lbl.setStyle("font-weight:bold");
			//productRow.appendCellChild(lbl, 1);
			// ===============================

			productListPanel.setStyle("height:180px; width:100%; right:0.5%; overflow:auto");
			productListPanel.appendChild(productLayout);
			grpSelectProd.appendChild(productListPanel);
			productionDate=null;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addDisplay(productLine, Env.ZERO);

			}
		}

	}

	private BigDecimal executeQuantityQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID, int orderID,
			int production_id, String flock, int prod_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal Qty = Env.ZERO;

		String sql = "	select COALESCE(issue.qty,0) " + "	from pp_order p "
				+ "	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
				+ "	join t_product_issue issue on(issue.t_productiondata_id=t.t_productiondata_id) "
				+ "	where p.m_warehouse_id =" + ad_warehouse_id + "	and p.docstatus ='CO' " + "	and p.ad_client_id="
				+ AD_Client_ID + " and p.AD_Org_ID= " + ad_Org_ID + "	and p.m_locator_id=" + m_Locator_ID
				+ " and t.description='FlockInitialization' " + "	and p.pp_order_id= " + orderID
				+ "	and t.isprocessed='N' and t.flock ='" + flock + "' and t.m_product_id = " + prod_id
				+ " and issue.t_productiondata_id = " + production_id;
		// System.out.println("sql"+sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Qty = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		/********************
		 * other quantity ,mortalityqty,saleQty, moveQty
		 *************************/
		String sql2 = " select COALESCE(sum(mortalityqty),0), COALESCE(sum(saleqty),0),COALESCE( sum(movementqty),0) "
				+ "	from pp_order p " + "	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
				+ "	where p.m_warehouse_id =" + ad_warehouse_id + "	and p.docstatus ='CO' " + "	and p.ad_client_id="
				+ AD_Client_ID + " and p.AD_Org_ID= " + ad_Org_ID + "	and p.m_locator_id= " + m_Locator_ID
				+ "	and p.pp_order_id=" + orderID + "  and t.flock ='" + flock + "' and t.m_product_id = " + prod_id;

		// System.out.println("sql"+sql2);
		try {
			pstmt = DB.prepareStatement(sql2.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(3).signum() < 0) {
					Qty = Qty.add(rs.getBigDecimal(3));
					Qty = Qty.subtract(rs.getBigDecimal(1).add(rs.getBigDecimal(2)));
				} else {
					Qty = Qty.subtract(rs.getBigDecimal(1).add(rs.getBigDecimal(2))).add(rs.getBigDecimal(3));
				}

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return Qty;
	}

	/// change this
	private void executeFlockQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		FlockList.clear();
		String sql = " select count( t.pp_order_id), split_part(m.description,'_',1) " + " from pp_order p "
				+ "	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
				+ "	join m_attributesetinstance m on (p.m_attributesetinstance_ID=m.m_attributesetinstance_ID) "
				+ "	where p.m_warehouse_id =" + ad_warehouse_id + "  and p.docstatus !='CL' " + "	and p.ad_client_id="
				+ AD_Client_ID + " and p.AD_Org_ID= " + ad_Org_ID + "	and p.m_locator_id=" + m_Locator_ID
				+ " and t.description='FlockInitialization'  " + "	and t.isprocessed='N' "
				+ "	group by split_part(m.description,'_',1)";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				FlockList.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	/**
	 * single MO Data
	 * 
	 * @param productLine
	 */
	Timestamp productionDate =null;
	String currentFlock = "";
	int Day=0;
	private void addDisplay(Vector productLine, BigDecimal Available_BirdQty) {
		
		String Cat = "";
		int d = Integer.valueOf(productLine.get(6) + "").intValue();
		Day = Integer.valueOf(productLine.get(6) + "").intValue();

		String flock = productLine.get(5) + "";
		// String value=productLine.get(6)+"";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		int M_Product_ID = pp.getKey();
		Available_BirdQty = (BigDecimal) productLine.get(3);
		int m_attribtesetinstance_id = Integer.valueOf(productLine.get(4) + "").intValue();
		if (productionDate == null || flock.compareTo(currentFlock)!=0) {
			productionDate = getdatefromLastProductionDate(M_Product_ID, flock, M_Locator_ID,
					m_attribtesetinstance_id);
			if (productionDate == null) {
				productionDate = getdatefromTransaction(M_Product_ID, flock, M_Locator_ID,
						m_attribtesetinstance_id);
			}
			currentFlock=flock;
		}
		if (productionDate == null) {
			FDialog.error(m_WindowNo, form, "Last Production Date Not Found");
			return;
		}

		MAttributesetinstanceList.add(m_attribtesetinstance_id);

		productRow = productRows.newRow();

		boolean selected = true;
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		// cb.setEnabled(true);
		cb.addActionListener(this);
		cb.addEventListener(Events.ON_CLICK, this);
		cb.setEnabled(false);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1); // select

		Label labeldate = new Label(productionDate.toString().substring(0, 11));
		labeldate.setTooltiptext("Next day: "+nextdate);
		// labeldate.setWidth("15px");
		productRow.appendCellChild(labeldate, 2); // date
		// m_dateList.add(labeldate);
		m_dateList.add(productionDate);
		m_nextdateList.add(nextdate);
		

		Label day = new Label();
		day.setValue(((d / 7)) + "W - " + ((d % 7))+ "D"); // week.day
		//day.setTooltip("Week-Day");
		productRow.appendCellChild(day, 2); // day
		m_dayList.add(day);
		m_dayList1.add(d);

		Label labelfl = new Label(flock);
		// labelfl.setWidth("15px");
		productRow.appendCellChild(labelfl, 1); // flock
		flList.add(labelfl);
		FlockList.add(flock);

		MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);

		String fkey = M_Product_ID + "-" + flock;

		Vector<Object> line = new Vector<Object>();
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		statlistProduct.put(fkey, line);

		Label labelprod = new Label(mproduct.getValue());
		// labelprod.setWidth("30px");
		//labelprod.setTooltiptext(mproduct.getName());
		productRow.setTooltiptext(mproduct.getName());
		productRow.appendCellChild(labelprod, 2); // product
		m_productList.add(M_Product_ID);
		ValueList.add(mproduct.getValue());

		Label m_qty = new Label();
		m_qty.setValue(Available_BirdQty + "");
		// m_qty.setWidth("20px");
		
		productRow.appendCellChild(m_qty, 2); // available qty
		// m_qty.setReadonly(true);
		m_qtyList.add(m_qty);

		Button addButton = new Button("Add");
		addButton.setImage(ThemeManager.getThemeResource("images/New16.png"));
		addButton.setStyle("color: #1b4f72 ;font-weight:bold");
		addButton.setWidth("100px");
		// addButton.setEnabled(false);
		productRow.appendCellChild(addButton, 2);
		String tooltiptext = "Add statistics that is needed for the production for this line.";
		addButton.setTooltiptext(tooltiptext);
		addButton.addActionListener(this);
		StatButtonList.add(addButton);

		Button addp = new Button("Issue");
		//addp.setWidth("90px");
		addp.setImage(ThemeManager.getThemeResource("images/Save16.png"));
		addp.setStyle("color: Green ;font-weight:bold");
		addp.setWidth("100px");
		// addp.setEnabled(false);
		productRow.appendCellChild(addp, 2);
		addp.addActionListener(this);
		String tooltiptext1 = "Add the extra products that is needed for the production for this line.";
		addp.setTooltiptext(tooltiptext1);
		issueButtonList.add(addp);
		
		Textbox mortality = new Textbox();
		mortality.setWidth("60px");
		// mortality.setEnabled(false);
		mortality.setValue("0");
		productRow.appendCellChild(mortality, 2); // mortality
		// mortality.setReadonly(true);
		mortalityList.add(mortality);

		// m_productList000.add(Integer.valueOf( productLine.get(9)+"").intValue());

		Cat = mproduct.getM_Product_Category().getName();

		// ============================
		Textbox saleQty = new Textbox();
		saleQty.setWidth("50px");
		// saleQty.setEnabled(selected);
		saleQty.setValue("0");
		productRow.appendCellChild(saleQty, 2); // saleQty
		// saleQty.setReadonly(selected);
		saleQtyList.add(saleQty);

		Textbox meatQty = new Textbox();
		meatQty.setWidth("50px");
		// meatQty.setEnabled(selected);
		meatQty.setValue("0");
		productRow.appendCellChild(meatQty, 2); // meatQty
		// meatQty.setReadonly(selected);
		meatQtyList.add(meatQty);

		//Textbox pricebox = new Textbox();
		//pricebox.setWidth("50px");
		// pricebox.setEnabled(selected);
		//pricebox.setValue("0");
		//productRow.appendCellChild(pricebox, 1); // mortality
		// pricebox.setReadonly(selected);
		//salePriceList.add(pricebox);
		// ==================================
		selected = true;
		//if (Cat.compareTo("BroilerPGrowing") == 0 || Cat.compareTo("BroilerPChick") == 0) {
		//	selected = true;
		//}
		saleQty.setEnabled(selected);
		meatQty.setEnabled(selected);
		//pricebox.setEnabled(selected);

	}

	/**
	 * Find data of MO
	 * 
	 * @param m_Locator_ID
	 * @param ad_warehouse_id
	 * @param ad_Org_ID
	 */
	private void executeQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal move = Env.ZERO;
		BigDecimal sale = Env.ZERO;
		BigDecimal mortality = Env.ZERO;
		data.clear();
		String sql = " select p.datestartschedule, t.m_product_id, t.qty ,t.flock,t.pp_order_id, "
				+ "	m.value,t.m_attributesetinstance_id , "
				+ "	(select max(day) from t_productiondata where flock= t.flock "
				+ "  and m_product_id=t.m_product_id and m_locator_id= " + m_Locator_ID
				+ " and pp_order_id= t.pp_order_id and m_attributesetinstance_id=t.m_attributesetinstance_id),t.t_productiondata_id,t.M_Product000_ID "
				+ "	from pp_order p join t_productiondata t on(p.pp_order_id=t.pp_order_id )  "
				+ "	join m_product m on  (m.m_product_id=t.m_product_id)  " + "	where p.m_warehouse_id = "
				+ ad_warehouse_id + " and p.ad_client_id= " + AD_Client_ID + "	and p.AD_Org_ID= " + ad_Org_ID
				+ " and p.m_locator_id= " + m_Locator_ID + "  and p.docstatus ='CO' "
				+ "	and t.description='FlockInitialization'  and t.isprocessed='N' and p.isActive='Y' "
				+ "	group by t.flock, p.datestartschedule,t.m_product_id, qty,t.day ,m.value,t.pp_order_id, "
				+ "	p.docstatus, p.qtydelivered,m.value,t.m_attributesetinstance_id,t.t_productiondata_id,t.M_Product000_ID "
				+ "	order by t.flock,t.m_product_id ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getDate(1)); // date 0
				line.add(rs.getInt(2)); // prod_id 1
				line.add(rs.getBigDecimal(3)); // avlqnty 2
				line.add(rs.getInt(5));// order_id 3
				line.add(rs.getString(4));// flock 4
				line.add(rs.getInt(8));// day 5
				String pvalue = rs.getString(6).substring(0, (rs.getString(6).length()) - 3);
				String str = String.format("%03d", rs.getInt(8)); // 001 (by day)
				line.add(pvalue + str); // value 6
				line.add(rs.getInt(7));// m_attributesetinstance_id 7
				line.add(rs.getInt(9));// t_productiondata_id 8
				line.add(rs.getInt(10));// 000_id 9
				data.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	/**
	 * Get value/product code from product_id
	 * 
	 * @param prod_id
	 * 
	 */
	private String getvalue(int prod_id) {
		String value = "";
		String sql = " select value from m_product where m_product_id=" + prod_id;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				value = rs.getString(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return value;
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
		} // JCheckBox or JRadioButton
		else if (source == locatorField) {
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			dispose();
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
			/*********** checking previus entry is approved or not **************/
			// if(orderID_Data.length()>1 && M_Locator_ID>1) {
			boolean processed = checkPreviousEntry(AD_Org_ID, M_Locator_ID, ad_warehouse_id);

			if (!processed) {
				FDialog.error(m_WindowNo, form, "Previous Entry is not permitted yet.");
				return;
			} /*
				 * else{ createMainPanel(); enableOK(); }
				 */
			// }
			/*********************************************/
			createMainPanel();
			enableOK();
		} else if (source == wareHouseField) {
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			locatorField.removeAllItems();
			// FlockField.removeAllItems();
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
			} else if (StatButtonList.contains(source)) {
				int loc = StatButtonList.indexOf(source);
				int m_product_id = (Integer) m_productList.get(loc);
				String flock = (String) FlockList.get(loc);

				String key = m_product_id + "-" + flock; // flock wise product key

				Vector list = new Vector();
				if (statlistProduct.containsKey(key))
					list = (Vector) statlistProduct.get(key);

				WAddStatisticsDailyData vad = new WAddStatisticsDailyData(m_WindowNo, key, list);

				vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {

						if (vad.getList() != null && vad.getList().size() > 0)
							statlistProduct.put(key, vad.getList());

						System.out.println(statlistProduct);
					}
				});
			} else if (issueButtonList.contains(source)) {
				int loc = issueButtonList.indexOf(source);

				int m_product_id = (Integer) m_productList.get(loc);
				String flock = (String) FlockList.get(loc);

				String key = m_product_id + "-" + flock + ""; // flock wise product key

				ArrayList list = new ArrayList();
				if (issuelistProduct.containsKey(key))
					list = (ArrayList) issuelistProduct.get(key);

				ArrayList allissuelist = new ArrayList(issuelistProduct.values());

				WAddIssueProductDailyData vad = new WAddIssueProductDailyData(m_WindowNo, list, AD_Org_ID, M_Locator_ID,
						ad_warehouse_id, m_product_id, allissuelist);

				vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {

						if (vad.getList() != null && vad.getList().size() > 0)
							issuelistProduct.put(key, vad.getList());

						addXtraProductPanel();
					}
				});
			}
		}
	} // actionPerformed

	private boolean checkPreviousEntry(int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean processedEntry = true;

		// String sql = "select distinct t.isProcessed "
		// String sql = "select t.isProcessed ,max(t.day)"
		String sql = "select t.isProcessed , t.day " + " from t_productiondata t  " + " where "// t.m_warehouse_id
																								// ="+ad_warehouse_id
																								// +" and"
				+ " t.ad_client_id= " + AD_Client_ID + " and t.AD_Org_ID= " + AD_Org_ID + " and t.m_locator_id= "
				+ M_Locator_ID
				+ " and t.description ='DailyProductionEntry' ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				// if(rs.getInt(2) >=1) {
				processedEntry = rs.getBoolean(1);
				if (processedEntry == false) {
					return processedEntry;
				}
				// }
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return processedEntry;
	}
	private BigDecimal date_Check(Timestamp date,Timestamp nextdate) {
		date.setHours(00);
		date.setMinutes(00);
		date.setNanos(00);
		date.setSeconds(00);
		nextdate.setHours(00);
		nextdate.setMinutes(00);
		nextdate.setNanos(00);
		nextdate.setSeconds(00);
	    long DateAcctYear = nextdate.getTime();
	    long todayConvertYear  = date.getTime();
		long days = (DateAcctYear-todayConvertYear)/ (24 * 60 * 60 * 1000);
		BigDecimal DAYS = new BigDecimal(days);
		return DAYS;
	}
	String confirmation ="";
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
		ListItem locator = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (locator != null) {
			locatorFieldKeyNamePair = (KeyNamePair) locator.getValue();
			M_Locator_ID = locatorFieldKeyNamePair.getKey();
		}
		if (M_Locator_ID < 1) {
			FDialog.error(m_WindowNo, form, "Select Locator.");
			isEntered = false;
			return;
		}
		confirmation = "<br><b><font size=2><center>Confirm Growing Entry<center></font></b>"
				+ "<center><font size=1.5><center>Growing Entry Draft Data</center></font></b></b>" + "<table border='2'>"
				+ "<tr BGCOLOR='#87AFC7'>" + "<td><font size=1>Product</font></td>"
				+ "<td><font size=1>light hrs</font></td>" + "<td><font size=1>Wtr Cnsmp </font></td>"
				+ "<td><font size=1>Max. Temp</font></td>" + "<td><font size=1>Min. Temp.</font></td>"
				+ "<td><font size=1>Body Weight</font></td>" + "<td><font size=1>Uniformity</font></td>" 
				+ "<td><font size=1>Available Bird Qty</font></td>"
				+ "<td><font size=1>Mortality (Bird) Qty</font></td>"
				+ "<td><font size=1>Lame Bird Sale Qty (Total Pcs)</font></td>"
				+ "<td><font size=1>Lame Bird Sales In KG (Total Kg)</font></td>"
				+ "<td><font size=1>Next Day Bird Qty</font></td>"
				
				+ "</tr>";

		// for (int j=0;j<m_selectionList1.size();j++)
		boolean select = false;
		int cnt = 0;
		String Cat = "";
		String checkProductName = "";
		boolean isextra = false;
		boolean isokay = false;
		boolean BodyWeightFound=false;
		int birdcount = 0;
		int producedproduct_ID = 0;
		BigDecimal TotalavlQty=Env.ZERO;
		BigDecimal TotalmortalityQty=Env.ZERO;
		BigDecimal TotalsaleQty=Env.ZERO;
		BigDecimal TotalmeatQty=Env.ZERO;
		BigDecimal TotalNextDay=Env.ZERO;
		
		String confirmationFeed ="";
		String mortalitymsg="";
		String bodymsg="";
		String weeklybodymsg ="";
		for (int loc = 0; loc < m_selectionList.size(); loc++)//
		{

			if (isSelectionSelected(m_selectionList.get(loc))) {
				
				Timestamp date = (Timestamp) m_dateList.get(loc);
				Timestamp nextdate = (Timestamp) m_nextdateList.get(loc);
				BigDecimal DAYS=date_Check(date,nextdate);
				if(DAYS.compareTo(Env.ONE)!=0) {
					FDialog.error(m_WindowNo, form, "Current Date and Next Date Mismatch.");
					isEntered = false;
					return;
				}
				birdcount = birdcount + 1;
				select = true;
				Object source = m_selectionList.get(loc);
				int Product_id = m_productList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
				String value = ValueList.get(loc);
				String flock = (String) FlockList.get(loc);
				int day = m_dayList1.get(loc);
				Cat = mproduct.getM_Product_Category().getName();
				checkProductName=mproduct.getName();
				String str = String.format("%03d", day + 1); // 001 (by day)
				String pv = mproduct.getValue().substring(0, value.length() - 3) + str;

				int next_product = getProductID(pv);
				ArrayList GetBirdList = getAllBird_ID(next_product, null);

				Label m_qty = (Label) m_qtyList.get(loc);
				int m_attributesetinstance_id = MAttributesetinstanceList.get(loc);
				BigDecimal avlQty = new BigDecimal(m_qty.getValue());

				BigDecimal isAvailqnty = Env.ZERO;
				isAvailqnty = checkqnty(Product_id, m_attributesetinstance_id, AD_Org_ID, M_Locator_ID,
						ad_warehouse_id);

				if (isAvailqnty.compareTo(avlQty) < 0) {
					String mes = "Insufficient inventory for " + mproduct.getValue() + "_" + mproduct.getName()
							+ ",Can not continue.";
					FDialog.info(m_WindowNo, form, mes);
					isEntered = false;
					return;
				}

				Textbox mortality = (Textbox) mortalityList.get(loc);
				BigDecimal mortalityQty = new BigDecimal(mortality.getValue());
				Textbox salebox = (Textbox) saleQtyList.get(loc);
				BigDecimal saleQty = new BigDecimal(salebox.getValue());

				if (avlQty.compareTo(mortalityQty.add(saleQty)) != 1) {
					String mes = " Mortality (Bird) Qty+ Sale Qty Should be Less Then Bird Qty. <br>" + mproduct.getValue()
							+ "_" + mproduct.getName() + ",Can not continue.";
					FDialog.info(m_WindowNo, form, mes);
					isEntered = false;
					return;
				}
				
				if (mortalityQty.compareTo(new BigDecimal(49))==1) {
					if(mortalitymsg.length()<2) {
						mortalitymsg="<br><br>Mortality Warning<br>------------------------";
					}
					mortalitymsg=mortalitymsg+"<br> Mortality Qty "+mortalityQty+" is too High for Line "+mproduct.getValue()+"-"+mproduct.getName()+"";
				}
				Textbox meatbox = (Textbox) meatQtyList.get(loc);
				BigDecimal meatQty = new BigDecimal(meatbox.getValue());
				//Textbox pricebox = (Textbox) salePriceList.get(loc);
				//BigDecimal saleprice = new BigDecimal(pricebox.getValue());
				if (saleQty.signum() == 1) {
					if (meatQty.signum() != 1) {
						String mes = "  Enter Lame Bird Sales In KG (Total Kg). <br>" + mproduct.getValue() + "_" + mproduct.getName()
								+ ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}/*
					if (saleprice.signum() != 1) {
						String mes = "  Enter Sale Price. <br>" + mproduct.getValue() + "_" + mproduct.getName()
								+ ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}*/
				} else {
					if (meatQty.signum() == 1) {
						String mes = "  Enter Sale Qty  Or Remove Lame Bird Sales In KG (Total Kg). <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}/*
					if (saleprice.signum() == 1) {
						String mes = " Enter Sale Qty  Or Sale Price. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}*/
				}
				TotalavlQty=TotalavlQty.add(avlQty);
				TotalmortalityQty=TotalmortalityQty.add(mortalityQty);
				TotalsaleQty=TotalsaleQty.add(saleQty);
				TotalmeatQty=TotalmeatQty.add(meatQty);

				if (producedproduct_ID <= 0)
					producedproduct_ID = getBomHeaderProduct(Product_id);
				int GetBomNo = getBOM(mproduct);

				if (GetBomNo < 1) {
					// FDialog.error(m_WindowNo, "Error: No Bom Exists");
					// isEntered=false;
					// return;
				}

				if (GetBomNo > 1) {
					// FDialog.error(m_WindowNo, "Error: More than 1 bom exists");
					// isEntered=false;
					// return;
				}

				String key = Product_id + "-" + flock;

				if (mproduct.getWeight().compareTo(Env.ONE) < 1) {
					// String m=mproduct.getValue()+"_"+mproduct.getName()+" do not have correct
					// weight.";
					// FDialog.error(m_WindowNo, "Error", m); //dispose();
					// isEntered=false;
					// return;
				}

				Vector statInfo = new Vector();
				// Vector orderinfo=(Vector)orderList.get(loc);
				// int order_id= Integer.valueOf( orderinfo.get(0)+"").intValue();
				// if (statList.containsKey(m_selectionList1.get(j)))
				if (statlistProduct.containsKey(key)) {
					// statInfo= (Vector) statList.get(m_selectionList1.get(j)) ;
					statInfo = (Vector) statlistProduct.get(key);
					BigDecimal light =Env.ZERO;
					BigDecimal water = Env.ZERO;
					BigDecimal maxt =Env.ZERO;
					BigDecimal mint =Env.ZERO;
					BigDecimal body =Env.ZERO;
					BigDecimal uniform =Env.ZERO;
					try {
						light = new BigDecimal(statInfo.get(0) + "");
					} catch (Exception e) {
						// TODO: handle exception
						String mes = " Light Hours Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if(light.signum()==-1) {
						String mes = " Light Hours Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					try {
						water = new BigDecimal(statInfo.get(1) + "");
					} catch (Exception e) {
						// TODO: handle exception
						String mes = "Water Consumption Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if(water.signum()==-1) {
						String mes = "Water Consumption Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					} 
					try {
						 maxt = new BigDecimal(statInfo.get(2) + "");
					} catch (Exception e) {
						// TODO: handle exception
						String mes = "Maximum Temperature Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if(maxt.signum()==-1) {
						String mes = "Maximum Temperature Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					} 
					try {
						mint = new BigDecimal(statInfo.get(3) + "");
					} catch (Exception e) {
						// TODO: handle exception
						String mes = "Minimum Temperature Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if(mint.signum()==-1) {
						String mes = "Minimum Temperature Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					try {
						body = new BigDecimal(statInfo.get(4) + "");
					} catch (Exception e) {
						// TODO: handle exception
						String mes = "Body Weight Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if(body.signum()==-1) {
						String mes = "Body Weight Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					} 
					if (body.compareTo(new BigDecimal(6))!=-1) {
						if(bodymsg.length()<2) {
							bodymsg="<br><br>Body Weight Warning<br>-----------------------------";
						}
						bodymsg=bodymsg+"<br> Body Weight "+body+" KG is too High for Line "+mproduct.getValue()+"-"+mproduct.getName()+"";
					}
					if (body.signum()==1) {
						BodyWeightFound=true;
					}
					try {
						uniform = new BigDecimal(statInfo.get(5) + "");
					} catch (Exception e) {
						// TODO: handle exception
						String mes = "Uniformity% Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if(uniform.signum()==-1) {
						String mes = "Uniformity% Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if(uniform.compareTo(Env.ONEHUNDRED)==1) {
						String mes = "Uniformity% Value Should Be less Than Or Equal with 100. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					} 
					  
					BigDecimal nextDayBird=avlQty.subtract(mortalityQty).subtract(saleQty);
					TotalNextDay=TotalNextDay.add(nextDayBird);
					confirmation = confirmation + "<tr>" + "<td><font size=2>" + value + "</font></td>"
							+ "<td><font size=2>" + light + "</font></td>" + "<td><font size=2>" + water
							+ "</font></td>" + "<td><font size=2>" + maxt + "</font></td>" + "<td><font size=2>" + mint
							+ "</font></td>" + "<td><font size=2>" + body + "</font></td>" + "<td><font size=2>"
							+ uniform + "</font></td>" 
							+ "<td><font size=2>" + avlQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
							+ "<td><font size=2>" + mortalityQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
							+ "<td><font size=2>" + saleQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
							+ "<td><font size=2>" + meatQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
							+ "<td><font size=2>" + nextDayBird.setScale(0, RoundingMode.FLOOR) + "</font></td>"
							+ "</tr>";
				}
				cnt++;
				if (issuelistProduct.containsKey(key)) {
					isextra = true;
				}

				if (issuelistProduct.containsKey(key)) {
					boolean hasFeed=false;
					ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);

					if (extraProductList.size() > 0) {
						for (int k = 0; k < extraProductList.size(); k++) {
							Vector productLine = (Vector) extraProductList.get(k);

							int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
							BigDecimal qty = (BigDecimal) productLine.get(2);
							MProduct extra_product = new MProduct(Env.getCtx(), issueProduct_id, null);
							int M_Product_Category_ID=extra_product.getM_Product_Category_ID();
							MProductCategory mProductCategory= MProductCategory.get(ctx, M_Product_Category_ID);
							int parentCategoryId=mProductCategory.getM_Product_Category_Parent_ID();
							MProductCategory mProductParentCategory= MProductCategory.get(ctx, parentCategoryId);
							String productParentCategory=mProductParentCategory.getValue();
							if(productParentCategory !=null && productParentCategory.equals("Feed"))
							{	
								hasFeed=true;;
							}

						}
					}
					if(!hasFeed)
					{	
						if(confirmationFeed.length()<2) {
						confirmationFeed="Feed Warning<br>------------------------";
						}
						confirmationFeed=confirmationFeed+"<br>No feed Entry Found for "+mproduct.getValue()+"-"+mproduct.getName();
						//FDialog.warn(m_WindowNo, form, "Error", "No feed for "+mproduct.getValue()+"-"+mproduct.getName()+"");
					}
				}
				else {
					if(confirmationFeed.length()<2) {
						confirmationFeed="Feed Warning<br>------------------------";
						}
					confirmationFeed=confirmationFeed+"<br>No feed Entry Found for "+mproduct.getValue()+"-"+mproduct.getName();
					//FDialog.warn(m_WindowNo, form, "Error", "No feed for "+mproduct.getValue()+"-"+mproduct.getName()+".");
				}
			}
		}
		if(!BodyWeightFound) {
			Boolean Isbfound=CheckBodyWeightData();
			if(!Isbfound) {
				//weeklybodymsg
				if(weeklybodymsg.length()<2) {
					weeklybodymsg="<br><br>Weekly Body Weight Warning<br>-----------------------------\"";
				}
				weeklybodymsg=weeklybodymsg+"<br>Body Weight not entered last 7 days";
			}
		}
		
		
		confirmation = confirmation + "<tr BGCOLOR='#48d229'>" + "<td><font size=2>" + "" + "</font></td>"
				+ "<td><font size=2>" + " " + "</font></td>" + "<td><font size=2>" + " "
				+ "</font></td>" + "<td><font size=2>" + " " + "</font></td>" + "<td><font size=2>" + " "
				+ "</font></td>" + "<td><font size=2>" + " " + "</font></td>" + "<td><font size=3>"
				+ "Total " + "</font></td>" 
				+ "<td><font size=2>" + TotalavlQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
				+ "<td><font size=2>" + TotalmortalityQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
				+ "<td><font size=2>" + TotalsaleQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
				+ "<td><font size=2>" + TotalmeatQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
				+ "<td><font size=2>" + TotalNextDay.setScale(0, RoundingMode.FLOOR) + "</font></td>"
				+ "</tr>";

		if (select == false) {
			FDialog.info(m_WindowNo, form, "No data selected");
			isEntered = false;
			return;
		}
		if (Cat.compareTo("BroilerGPGrowing") == 0) {
			if(checkProductName.startsWith("GP SASSO Fast Growing")) {
				if (birdcount != 5) {// color bird
					FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 5 For GP SASSO Fast Growing");
					isEntered = false;
					return;
				}
			}
			else if (birdcount != 4) {// BroilerGPGrowing
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 4 For GPGrowing");
				isEntered = false;
				return;
			}
		}
		else if (Cat.compareTo("BroilerGPChick") == 0) {
			if(checkProductName.startsWith("GP SASSO Fast Growing")) {
				if (birdcount != 5) {// color bird
					FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 5 For GP SASSO Fast Growing");
					isEntered = false;
					return;
				}
			}
			else if (birdcount != 4) {// BroilerGPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 4 For GPGrowing");
				isEntered = false;
				return;
			}
		} 
		else if (Cat.compareTo("BroilerPGrowing") == 0) {
			if (birdcount != 2) {// BroilerPGrowing
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 2 For PGrowing");
				isEntered = false;
				return;
			}
		} else if (Cat.compareTo("BroilerPChick") == 0) {
			if (birdcount != 2) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 2 For PChick");
				isEntered = false;
				return;
			}
		}
		else if (Cat.compareTo("LayerPGrowing") == 0) {
			if (birdcount != 2) {// LayerPGrowing
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 2 For LayerPGrowing");
				isEntered = false;
				return;
			}
		}
		else if (Cat.compareTo("LayerPChick") == 0) {
			if (birdcount != 2) {// LayerPGrowing
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 2 For LayerPChick");
				isEntered = false;
				return;
			}
		}
		
		else if (Cat.compareTo("BroilerCChick") == 0) {
			if (birdcount != 1) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 1 For BroilerCChick");
				isEntered = false;
				return;
			}
		} 
		else if (Cat.compareTo("BroilerCGrowing") == 0) {
			if (birdcount != 1) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 1 For BroilerCGrowing");
				isEntered = false;
				return;
			}
		}
		else if (Cat.compareTo("LayerCChick") == 0) {
			if (birdcount != 1) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 1 For LayerCChick");
				isEntered = false;
				return;
			}
		}
		else if (Cat.compareTo("LayerCGrowing") == 0) {
			if (birdcount != 1) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 1 For LayerCGrowing");
				isEntered = false;
				return;
			}
		}
		else if (Cat.compareTo("SassoCGrowing") == 0) {
			if (birdcount != 1) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 1 For SassoCGrowing");
				isEntered = false;
				return;
			}
		}
		//
		else {
			FDialog.info(m_WindowNo, form, "Bird catagory Unknown");
			isEntered = false;
			return;
		}

		nextProductList.clear();
		if (producedproduct_ID <= 0) {

			FDialog.info(m_WindowNo, form, "No produces product found");
			isEntered = false;
			return;
		} else {

			// ==found next product from bom
			for (int loc = 0; loc < m_selectionList.size(); loc++)//
			{

				Object source = m_selectionList.get(loc);
				Textbox mortality = (Textbox) mortalityList.get(loc);
				int Product_id = m_productList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);

				int next_product_ID = getnextproductINFO(Product_id, producedproduct_ID);
				nextProductList.add(next_product_ID);

			}
		}

		// ===================count of produced product
		cnt = 0;
		for (int l = 0; l < nextProductList.size(); l++) {

			int Product_id = (Integer) nextProductList.get(l);
			if (Product_id == producedproduct_ID) {
				cnt++;

			}
		}

		if (cnt > 1) {
			FDialog.error(m_WindowNo, form, "next Produced product found more than 1 times ");
			isEntered = false;
			return;
		}
		// ==============

		if (isextra == true) {
			confirmation = confirmation + "</table>" + ExtraProduct;
			confirmation = confirmation + "</table>";
		} else {
			confirmation = confirmation + "</table>";
		}
		String inventorymsg = inventoryCheck();

		if (inventorymsg.compareTo("@OK@") != 0) {

			FDialog.error(m_WindowNo, form, inventorymsg);
			isEntered = false;
			return;
		}
		
		if(confirmationFeed.length()+ mortalitymsg.length()+bodymsg.length()+weeklybodymsg.length() >2) {
			try {
				FDialog.ask(m_WindowNo, form, "<font color=red> "+confirmationFeed+mortalitymsg+bodymsg+weeklybodymsg+"</font> <br>If Continue, Press Ok", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							
							try {
								FDialog.ask(m_WindowNo, form, confirmation, new Callback<Boolean>() {

									@Override
									public void onCallback(Boolean result) {
										if (result) {
											// isEntered=true;
											cmd_saveissue();

										}
										else {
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
						else {
							isEntered = false;
							return;
						}
						
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
		if(confirmationFeed.length()+ mortalitymsg.length()+bodymsg.length()+weeklybodymsg.length()<2) {
			try {
				FDialog.ask(m_WindowNo, form, confirmation+" ", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							// isEntered=true;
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

		

		/*
		 * boolean ask=FDialog.ask(m_WindowNo, this, confirmation);
		 * 
		 * if (ask){ saveissue(); } if(isSave){ try{
		 * SessionManager.getAppDesktop().closeActiveWindow(); }catch (Exception e3) {
		 * System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
		 * } }
		 */
	}
	private boolean CheckBodyWeightData() {
		//currentFlock,M_Locator_ID
		boolean bfound=true;
		String sql = " select day from t_productiondata where flock='"+currentFlock
				+ "' and m_locator_ID="+M_Locator_ID
				+ " and bodyweight>0 "+
				" and AD_Client_ID= " + AD_Client_ID+
				" order by day desc";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				int lastday = rs.getInt(1);
				if(Day-lastday>6) {
					bfound=false;
				}
			}
			else {
				if(Day>6) {
					bfound=false;
				}
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return bfound;
	}

	private int getnextproductINFO(int product_id, int producedproduct_ID) {
		int bom_product_ID = 0;
		MProduct mproduct = new MProduct(Env.getCtx(), product_id, null);
		String firstthreeposition = mproduct.getValue().substring(0, 3);

		String sql = " select ln.m_product_ID, lnp.value " + " from pp_product_bomline ln  "
				+ " join pp_product_bom bom on (bom.pp_product_bom_ID= ln.pp_product_bom_ID) "
				+ " join m_product lnp on(ln.m_product_ID = lnp.m_product_ID) " +
				// "--join m_product mp on(mp.m_product_ID = bom.m_product_ID) " +
				" where bom.m_product_ID= " + producedproduct_ID + " and SUBSTRING(lnp.value,1,3)='"
				+ firstthreeposition + "' " + " and ln.componenttype='CP' " + " and bom.AD_Client_ID= " + AD_Client_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				bom_product_ID = rs.getInt(1);
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		if (bom_product_ID <= 0) {

			sql = " select  bom.m_product_ID " + " from pp_product_bomline ln  "
					+ " join pp_product_bom bom on (bom.pp_product_bom_ID= ln.pp_product_bom_ID) "
					+ " join m_product lnp on(ln.m_product_ID = lnp.m_product_ID) " +
					// "--join m_product mp on(mp.m_product_ID = bom.m_product_ID) " +
					" where bom.m_product_ID= " + producedproduct_ID + " and SUBSTRING(lnp.value,1,3)='"
					+ firstthreeposition + "' " + " and ln.componenttype='CO' " + " and bom.AD_Client_ID= "
					+ AD_Client_ID;

			pstmt = null;
			rs =null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				if (rs.next()) {
					bom_product_ID = rs.getInt(1);
				}
			} catch (Exception e) {
				System.out.println("sql Exception " + e.getMessage());
			}finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		}

		return bom_product_ID;
	}

	private int getBomHeaderProduct(int product_id) {
		int bom_product_ID = 0;
		int count=0;

		String sql = " select bom.m_product_ID " + " from pp_product_bomline ln  "
				+ " join pp_product_bom bom on (bom.pp_product_bom_ID= ln.pp_product_bom_ID) "
				+ " where ln.m_product_id = " + product_id + " and ln.componenttype='CO' " + " and bom.AD_Client_ID= "
				+ AD_Client_ID ;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if(count>0) {
					MProduct product = new MProduct(Env.getCtx(), bom_product_ID, get_TrxName());
					String subStr1=product.getValue().substring(2, 3);
					if(subStr1.contains("8")) {// 8= CBF
						bom_product_ID = rs.getInt(1);
					}
				}
				else {
					bom_product_ID = rs.getInt(1);
					count++;
				}
				
			}

		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return bom_product_ID;
	}

	/************ check available qty *************/
	private BigDecimal checkqnty(int xid, int attr, int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id) {
		BigDecimal qnty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		ArrayList data = new ArrayList();
		data.clear();
		sql = new StringBuffer("");
		int cnt = 0;

		sql.append(" select coalesce( sum(" + " qtyonhand ),0) AS avlQty " + " from m_storageonhand "
				+ " where m_product_id = " + xid + " and m_locator_id = " + M_Locator_ID + " and ad_org_id = "
				+ AD_Org_ID + " and m_attributesetinstance_id= " + attr
		// " group by s.M_Product_ID ,s.M_AttributeSetInstance_ID "+
		// " having sum(s.qtyonhand) > 0"
		);
		// System.out.println("checkQnty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				qnty = rs.getBigDecimal(1);
			}

		} catch (SQLException e) {
			// log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (qnty == null) {
			return Env.ZERO;
		}
		return qnty;
	}
	
	private BigDecimal checkqntyWithoutAttribute(int xid, int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id) {
		BigDecimal qnty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		ArrayList data = new ArrayList();
		data.clear();
		sql = new StringBuffer("");
		int cnt = 0;

		sql.append(" select coalesce( sum(" + " qtyonhand ),0) AS avlQty " + " from m_storageonhand "
				+ " where m_product_id = " + xid + " and m_locator_id = " + M_Locator_ID + " and ad_org_id = "
				+ AD_Org_ID + " and (qtyonhand) > 0"
		);
		Boolean conf = false;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				qnty = rs.getBigDecimal(1);
			}

		} catch (SQLException e) {
			// log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (qnty == null) {
			return Env.ZERO;
		}
		return qnty;
	}

	/**
	 * save the extra product to the t_productiondata
	 */
	private void cmd_saveissue() {
		Boolean isCommit = true;
		production_idList.clear();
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

		ListItem listitemLocator = locatorField.getSelectedItem();
		Object locatorFieldvalue = null;
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitemLocator != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
			M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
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
				boolean processed = false;
				String msg = "";
				
				String inventorymsg = inventoryCheck();

				if (inventorymsg.compareTo("@OK@") != 0) {
					FDialog.error(m_WindowNo, form, inventorymsg);
					isEntered = false;
					isCommit = false;
				}

				// for (int j=0;j<m_selectionList1.size();j++)
				for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
					/*
					 * int i=0; if(m_selectionList.contains(m_selectionList1.get(j))) {
					 * i=m_selectionList.indexOf(m_selectionList1.get(j)); }
					 */
					if (isSelectionSelected(m_selectionList.get(i)) && isCommit) {
						Object source = m_selectionList.get(i);
						BigDecimal l = Env.ZERO;
						BigDecimal w = Env.ZERO;
						BigDecimal maxtm = Env.ZERO;
						BigDecimal mintm = Env.ZERO;
						BigDecimal bodyw = Env.ZERO;
						BigDecimal uni = Env.ZERO;
						String value = ValueList.get(i);
						// String pvalue = value.substring(value.length()-3,value.length());
						String Flockinfo = FlockList.get(i) + "";
						int finishedProduct_id = m_productList.get(i);
						MProduct product = new MProduct(Env.getCtx(), finishedProduct_id, get_TrxName());

						// Label date1 = (Label) m_dateList.get(i);
						Timestamp date = (Timestamp) m_dateList.get(i);
						Timestamp nextdate = (Timestamp) m_nextdateList.get(i);
						BigDecimal DAYS=date_Check(date,nextdate);
						if(DAYS.compareTo(Env.ONE)!=0) {
							info = "<font color=red> Error :Current Date and Next Date Mismatch.</font>";
							isCommit = false;
						}
						Vector statInfo = new Vector();
						String key = finishedProduct_id + "-" + Flockinfo;

						if (statlistProduct.containsKey(key)) {
							// statInfo= (Vector) statList.get(m_selectionList1.get(j)) ;
							statInfo = (Vector) statlistProduct.get(key);
							l = new BigDecimal(statInfo.get(0) + "");
							w = new BigDecimal(statInfo.get(1) + "");
							maxtm = new BigDecimal(statInfo.get(2) + "");
							mintm = new BigDecimal(statInfo.get(3) + "");
							bodyw = new BigDecimal(statInfo.get(4) + "");
							uni = new BigDecimal(statInfo.get(5) + "");
						}
						/*
						 * BigDecimal l= new BigDecimal(statInfo.get(0)+""); BigDecimal w= new
						 * BigDecimal(statInfo.get(1)+""); BigDecimal maxtm= new
						 * BigDecimal(statInfo.get(2)+""); BigDecimal mintm= new
						 * BigDecimal(statInfo.get(3)+""); BigDecimal bodyw= new
						 * BigDecimal(statInfo.get(4)+""); BigDecimal uni= new
						 * BigDecimal(statInfo.get(5)+"");
						 */
						int day1 = m_dayList1.get(i);
						Label m_qty = (Label) m_qtyList.get(i);
						int m_attributesetinstance_id = MAttributesetinstanceList.get(i);
						BigDecimal avlQty = new BigDecimal(m_qty.getValue());
						Textbox mortality = (Textbox) mortalityList.get(i);
						BigDecimal mortalityQty = new BigDecimal(mortality.getValue());

						// int product_id_000= m_productList000.get(i);

						Textbox salebox = (Textbox) saleQtyList.get(i);
						BigDecimal saleQty = new BigDecimal(salebox.getValue());

						Textbox meatbox = (Textbox) meatQtyList.get(i);
						BigDecimal meatQty = new BigDecimal(meatbox.getValue());

						//Textbox pricebox = (Textbox) salePriceList.get(i);
						//BigDecimal saleprice = new BigDecimal(pricebox.getValue());

						/*********** insert into t_productiondata ***************/
						X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), 0, get_TrxName());
						Production.setT_Date(nextdate);// date);
						// String str = String.format("%03d", day1+1); // 001 (by day)
						// String pv= product.getValue().substring(0,value.length()-3)+str;
						int next_product = (Integer) nextProductList.get(i); // getProductID(pv);
						Production.setM_Product_ID(next_product);
						Production.setQty(avlQty); // available = qty-(move+moratality+sale)
						Production.setMortalityQty(mortalityQty);
						Production.setAD_Org_ID(AD_Org_ID);
						Production.setLight_Hours(l);
						Production.setWater_consumption(w);
						Production.setBodyWeight(bodyw);
						Production.setmaxtemp(maxtm);
						Production.setmintemp(mintm);
						Production.setUniformity(uni);
						Production.setDescription("DailyProductionEntry");
						Production.setisProcessed(processed);
						Production.setDay(day1 + 1);
						// Production.setPP_Order_ID(order_id);
						Production.setFlock(Flockinfo);
						Production.setM_Locator_ID(M_Locator_ID);
						Production.setM_AttributeSetInstance_ID(m_attributesetinstance_id);
						Production.setM_Product000_ID(finishedProduct_id);

						Production.setSaleQty(saleQty);
						Production.setConvertedMeatQty(meatQty);
						//Production.setPrice(saleprice);

						if (!Production.save()) {
							isCommit = false;
						}
						if (!isCommit) {
							msg = msg + "Production not saved for product: " + product.getValue() + "<br><br>";
						}

						// ==save extra
						
						if (issuelistProduct.containsKey(key)) {

							ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);

							if (extraProductList.size() > 0) {
								for (int k = 0; k < extraProductList.size(); k++) {
									Vector productLine = (Vector) extraProductList.get(k);

									int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
									BigDecimal qty = (BigDecimal) productLine.get(2);
									//int attrributesetinstance_id = Integer.valueOf(productLine.get(4) + "").intValue();

									X_T_Product_Issue issue = new X_T_Product_Issue(Env.getCtx(), 0, get_TrxName());
									issue.setT_ProductionData_ID(Production.getT_ProductionData_ID());
									issue.setM_Product_ID(issueProduct_id);
									//issue.setM_AttributeSetInstance_ID(attrributesetinstance_id);
									issue.setQty(qty);
									issue.setDescription("DailyProductionDataEntry");
									issue.setAD_Org_ID(AD_Org_ID);
									if (!issue.save()) {
										isCommit = false;
									}

								}
							}
						}

						// ==

					}
				}

				if (isCommit == true) {
					trx.commit();
					isSave = true;
					// FDialog.info(m_WindowNo, form, "Production Saved.<br>"+getMo);
					FDialog.info(m_WindowNo, form, "Data Saved.");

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
			info = "<font color=red> Error :Issue  Not Saved.Plese Give entry Again.</font>"+ex.getMessage();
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

	private String inventoryCheck() {

		String msg = "@OK@";

		for (int loc = 0; loc < m_selectionList.size(); loc++)//
		{
			/*
			 * int loc=0; if(m_selectionList.contains(m_selectionList1.get(j))) { loc=
			 * m_selectionList.indexOf(m_selectionList1.get(j)); }
			 */
			if (isSelectionSelected(m_selectionList.get(loc))) {
				Object source = m_selectionList.get(loc);
				Textbox mortality = (Textbox) mortalityList.get(loc);
				int Product_id = m_productList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
				String value = ValueList.get(loc);
				String flock = (String) FlockList.get(loc);
				int day = m_dayList1.get(loc);

				String str = String.format("%03d", day + 1); // 001 (by day)
				String pv = mproduct.getValue().substring(0, value.length() - 3) + str;

				int next_product = getProductID(pv);
				ArrayList GetBirdList = getAllBird_ID(next_product, null);

				Label m_qty = (Label) m_qtyList.get(loc);
				int m_attributesetinstance_id = MAttributesetinstanceList.get(loc);
				BigDecimal avlQty = new BigDecimal(m_qty.getValue());

				BigDecimal isAvailqnty = Env.ZERO;
				isAvailqnty = checkqnty(Product_id, m_attributesetinstance_id, AD_Org_ID, M_Locator_ID,
						ad_warehouse_id);

				if (isAvailqnty.compareTo(avlQty) < 0) {
					msg = msg + "\nInsufficient inventory for " + mproduct.getValue() + "_" + mproduct.getName()
							+ ",Can not continue.";

				}

				String key = Product_id + "-" + flock;

				// ==extra product
				/*
				if (issuelistProduct.containsKey(key)) {

					ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);

					if (extraProductList.size() > 0) {
						for (int k = 0; k < extraProductList.size(); k++) {
							isAvailqnty = Env.ZERO;
							Vector productLine = (Vector) extraProductList.get(k);
							int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
							BigDecimal qty = (BigDecimal) productLine.get(2);
							int attrributesetinstance_id = Integer.valueOf(productLine.get(4) + "").intValue();
							MProduct issueProduct = new MProduct(Env.getCtx(), issueProduct_id, null); // issue
							isAvailqnty = checkqnty(issueProduct_id, attrributesetinstance_id, AD_Org_ID, M_Locator_ID,
									ad_warehouse_id);

							if (isAvailqnty.compareTo(qty) < 0) {
								msg = msg + "\nInsufficient inventory for " + issueProduct.getValue() + "_"
										+ issueProduct.getName() + ",Can not continue.";

							}
						}
					}

				}
				*/
				//
			}
		}
		Set entries = issueProductTotal.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			int issueProduct_id = (int) entry.getKey();
			BigDecimal qty = (BigDecimal) entry.getValue();
			MProduct issueProduct = new MProduct(Env.getCtx(), issueProduct_id, null); // issue
			BigDecimal isAvailqnty = checkqntyWithoutAttribute(issueProduct_id, AD_Org_ID, M_Locator_ID,
					ad_warehouse_id);

			if (isAvailqnty.compareTo(qty) < 0) {
				msg = msg + "\nInsufficient inventory for " + issueProduct.getValue() + "_"
						+ issueProduct.getName() + ",Can not continue.";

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
		boolean OK = M_Locator_ID != 0;
		if (OK) {
			Object orgFieldValue = orgField.getValue();
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;

			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
			}
			// if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) &&
			// (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0) &&
			// (m_selectionList1.size()>0) )
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)
					&& (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)) {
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
		if (m_selectionList.contains(source)) {
			int i = m_selectionList.indexOf(source);
			boolean selected = isSelectionSelected(source);
			Label day = (Label) m_dayList.get(i);
			Textbox mortality = (Textbox) mortalityList.get(i);
			Button addButton1 = (Button) StatButtonList.get(i);
			Button addButton2 = (Button) issueButtonList.get(i);
			String value = ValueList.get(i);
			String Flockinfo = FlockNoList.get(i) + ""; // get the flockNo for select object

			Textbox sqty = (Textbox) saleQtyList.get(i);
			Textbox mqty = (Textbox) meatQtyList.get(i);
			//Textbox sprice = (Textbox) salePriceList.get(i);

			if (selected) {
				// m_selectionList1.add(source);
				mortality.setEnabled(true);
				addButton1.setEnabled(true);
				addButton2.setEnabled(true);

				sqty.setEnabled(selected);
				mqty.setEnabled(selected);
				//sprice.setEnabled(selected);

				if (!SelectFlock.contains(Flockinfo)) {
					SelectFlock.add(Flockinfo); // insert selected flock
				}
			} else {
				mortality.setValue("0");
				mortality.setEnabled(false);
				addButton1.setEnabled(false);
				addButton2.setEnabled(false);

				sqty.setValue("0");
				sqty.setEnabled(selected);
				mqty.setValue("0");
				mqty.setEnabled(selected);
				//sprice.setValue("0");
				//sprice.setEnabled(selected);

				/*
				 * if (m_selectionList1.contains(source)){ m_selectionList1.remove(source); }
				 */
				if (SelectFlock.contains(Flockinfo)) {
					SelectFlock.remove(Flockinfo); // remove notSelected flock
				}
			}

		}

		// delete the extra product

		if (deleteMap.containsKey(source)) {

			Vector info = (Vector) deleteMap.get(source);

			int m_product_id = (Integer) info.get(0);
			int dbloc = (Integer) info.get(1);
			int ploc = m_productList.indexOf(m_product_id);
			String flock = (String) FlockList.get(ploc);

			String key = m_product_id + "-" + flock;

			ArrayList issuels = (ArrayList) issuelistProduct.get(key);
			Vector line = (Vector) issuels.get(dbloc);

			try {
				FDialog.ask(m_WindowNo, form, " Do you want to Delete ?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {

						if (result) {

							issuels.remove(dbloc);
							issuelistProduct.put(key, issuels);

						} else {
							((Checkbox) line.get(5)).setSelected(false);
						}
						addXtraProductPanel();
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}

		}

		/*
		 * 
		 * boolean ask=FDialog.ask(m_WindowNo, form, "Do You want to delete ?");
		 * if(ask){ extraProductList.remove(i); addXtraProductPanel(); } else{
		 * ((Checkbox)source).setSelected(false); }
		 */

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

		if (value == null) {
			AD_Org_ID = 0;
		} else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
			}
		}
		KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.removeAllItems();
		locatorField.removeAllItems();
		dispose();

		for (int i = 0; i < keyNamePair.length; i++) {
			wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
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

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		/*
		 * String sql = " select distinct p.m_locator_id, l.value "
		 * +" from pp_order p join t_productiondata t "
		 * +" on(p.pp_order_id=t.pp_order_id) join  m_locator l "
		 * +" on(l.m_locator_id=p.m_locator_id) "
		 * +" where  p.m_warehouse_id ="+wareHouseId
		 * +" and p.docstatus ='CO' and p.isActive='Y' "
		 * +" and p.ad_client_id= "+AD_Client_ID +" and p.AD_Org_ID="+ AD_Org_ID
		 * +" and t.isProcessed='N' " //and t.day=0 "
		 * +" and Length(t.flock)>0 and t.flock != '0' and l.M_Warehouse_ID="
		 * +wareHouseId +" order by l.value ";
		 */

		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE  M_Warehouse_ID=" + wareHouseId + ""
				+ " and value like '%Shed%'" + "  order by value ";// +" and istransit ='N' ";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	private int getProductID(String pvalue) {
		int id = 0;
		String sql = "SELECT  m_product_id FROM m_product  WHERE value='" + pvalue + "' and AD_Client_ID= "
				+ AD_Client_ID;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				id = rs.getInt(1);
			}

		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return id;
	}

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

	public ArrayList getProductList(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				// 22 July 10
				"SELECT" + " s.M_Product_ID, max(p.Value) as pcode, max(p.Name) as pname," + // 1.2.3
						" round(sum (s.qtyonhand),0) AS avlQty , " + // 4
						" round(sum (s.qtyonhand),0) as qtyonhand, " + // 5
						" s.M_AttributeSetInstance_ID, (select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id) as description"
						+ // 6,7
						",split_part((select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id),'_',1) as flock"
						+ // 8
						" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
						+ " WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID + " "
						+ " AND s.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "
						+ "			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name IN( 'Bird','ParentBird') and ad_client_id = "
						+ AD_Client_ID + "			UNION "
						+ "			SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
						+ "			FROM included_m_product_category pcr, m_product_category pc "
						+ "			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
						+ "		SELECT m_product_category_id " + "		FROM included_m_product_category))::numeric[]) "
						+ " AND s.AD_Client_ID=" + AD_Client_ID
						+ " group by s.M_Product_ID ,s.M_AttributeSetInstance_ID" + " having sum(s.qtyonhand) > 0 "
						+ " order by pcode, flock, avlQty");

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				String value = rs.getString(2);
				Integer day = Integer.valueOf(value.substring(3, 6));
				String substring = value.substring(3, 6);
				if (day >= 999) {
					continue;
				}

				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(7)); // 2-attrib from //=================line2[attrib set from]
				line.add(rs.getBigDecimal(4)); // 3-Qty available
																					// //================line3[available
																					// qty]
				line.add(rs.getString(6)); // =================line4[attrib set from id]
				line.add(rs.getString(8)); // =================line5[Flock id] // 26 July 10
				line.add(day);
				data.add(line);

				int productId = rs.getInt(1);
				String attributesetInstanceFromId = rs.getString(6);
				productIDList.add("" + productId);
				attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);

				boolean isEggProduct = isEggProduct(rs.getString(2));
				if (isEggProduct) {
					eggProductIDList.add("" + productId + "#" + attributesetInstanceFromId + "#" + rs.getString(8));
				}
			}
			
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}

		// System.out.println("data::"+data);
		return data;
	}

	/*
	 * check if it is is an egg product
	 * 
	 */
	private boolean isEggProduct(String productName) {
		boolean isEggProduct = false;
		int subStr2IntVal = 0;
		String subStr2 = "";
		try {
			subStr2 = productName.substring(3, 6);
			subStr2IntVal = Integer.parseInt(subStr2);
			if (subStr2IntVal == 999) {
				isEggProduct = true;
			}
		} catch (Exception e) {
			System.out.println("e" + e.getMessage());
		}
		return isEggProduct;
	}

	Timestamp nextdate = null;
	
	private Timestamp getdatefromLastProductionDate(int productId, String flock, int m_Locator_ID,
			int m_attribtesetinstance_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp date = null;// new Timestamp(System.currentTimeMillis());
		nextdate=null;
		// String sql = " select max(t_date)+1 from t_productiondata "
		String sql = "";
		// get all rows from transaction table
		sql = " select max(LastProductionDate) as MovDate , max(LastProductionDate)+1 from T_LastProductionDate  "
				+ " where  AD_Client_ID=" + AD_Client_ID 
				+ " AND M_Locator_ID="+ M_Locator_ID 
				+ " AND Flock='" + flock+"'" ;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				date = rs.getTimestamp(1);
				nextdate = rs.getTimestamp(2);
					
			}

		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
			// System.out.println("-------------ex---------------"+e.getStackTrace());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
	
		return date;
	}

	private Timestamp getdatefromTransaction(int productId, String flock, int m_Locator_ID,
			int m_attribtesetinstance_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp date = null;// new Timestamp(System.currentTimeMillis());
		nextdate = null;
		// String sql = " select max(t_date)+1 from t_productiondata "
		String sql = "";
		// get all rows from transaction table
		sql = " select " + " min(MovementDate) as MovDate ,  min(MovementDate)+1 from "
				+ " m_transaction  where  AD_Client_ID=" + AD_Client_ID + " AND M_Locator_ID="
				+ M_Locator_ID + " AND M_Product_ID=" + productId + " AND m_attributesetinstance_id ="
				+ m_attribtesetinstance_id + " AND  movementqty >0 "
				+ " group by m_product_id ,m_attributesetinstance_id";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				date = rs.getTimestamp(1);
				nextdate = rs.getTimestamp(2);
					
			}

		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
			// System.out.println("-------------ex---------------"+e.getStackTrace());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	
		return date;
	}

	public static ArrayList getAllBird_ID(int product_ID, String trxName) {
		ArrayList data = new ArrayList();

		String sql =
				/*
				 * " Select m_product_id,qtybom from PP_Product_BOMLine where PP_Product_BOM_ID IN "
				 * + "( select PP_Product_BOM_ID from PP_Product_BOMLine where m_product_id ="
				 * +product_ID+")" + " and m_product_id in " +
				 * " ( select m_product_id from m_product mp where M_Product_Category_ID in " +
				 * "	(select M_Product_Category_ID from M_Product where m_product_id ="
				 * +product_ID+"))" + " and componenttype='CO' and isActive ='Y' " +
				 * " order by m_product_id";
				 */

				"Select ln.m_product_id,ln.qtybom from " + " PP_Product_BOMLine ln"
						+ " join PP_Product_BOM bom on(bom.PP_Product_BOM_ID = ln.PP_Product_BOM_ID)"
						+ " where bom.M_Product_ID =  " + product_ID
						+ " and ln.componenttype='CO' and ln.isActive ='Y' " + " order by ln.m_product_id ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				// BigDecimal currentCostPrice = rs.getBigDecimal(1);
				// if (currentCostPrice != null && currentCostPrice.signum() != 0)
				// {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				data.add(line);
				// }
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

	private int getBOM(MProduct product) {
		int cnt = 0;

		String sql = "select count(bom.pp_product_bom_id) from " + "	pp_product_bom bom "
				+ "	join pp_product_bomline line on(bom.pp_product_bom_id = line.pp_product_bom_id)"
				// +" where line.m_product_id="+product.getM_Product_ID();
				+ "	where line.m_product_id=" + product.getM_Product_ID() + " and line.isactive='Y' ";// Ayesha
																										// --20/08/2020

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				cnt = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cnt;
	}
}
