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
import java.text.SimpleDateFormat;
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

import org.adempiere.exceptions.AdempiereException;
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
import org.sysnova.webui.editor.WAddFishIssueProductDailyDataV2;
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
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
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
import org.compiere.util.Util;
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
 * @Ayesha 29 may 22
 * This WFishDailyProductionDataEntry is for Fish Daily ProductionData Entry Std Cost

 */

public class WFishDailyProductionApprovalV2 extends DailyProductionDataEntry
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFishDailyProductionApprovalV2.class);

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
	// private Groupbox xtaProdSubPanel = new Groupbox();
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
	// private ArrayList salePriceList = new ArrayList();
	/** List of all quantities */
	private ArrayList nextProductList = new ArrayList();

	/** List of all quantities */
	//////////////////////////////////////////////////////////

	boolean isMO = false;
	private ArrayList<Integer> producedproductList = new ArrayList<Integer>();
	private ArrayList<Integer> temporaryProductionID = new ArrayList<Integer>();
	//////////////////////////////////////////////////////////
	private Label batchnoLabel = new Label("Batch No");
	// private Textbox batchnofield = new Textbox();
	private Listbox batchnofield = new Listbox();
	// private int batchref_ID = 0;
	String batchno = "";
	private ArrayList<Integer> locatorList = new ArrayList<Integer>();
	int existingPP_Order_ID = 0;
	HashMap issuelistProduct_LocWise = new HashMap();

	// ========================
	int existingTemp_ID = 0;

	Timestamp minEntryDate = null;
	private Button fullBatchIssuebtn = new Button();

	private BigDecimal fullBatchQty = Env.ZERO;

	// ===========================
	private boolean isMedicineStore = false;

	public WFishDailyProductionApprovalV2() {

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
		row1.setStyle("background-color:#F0F8FF");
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
		// wareHouseField.setWidth("250px");
		row1.appendCellChild(wareHouseField, 2);
		ZKUpdateUtil.setHflex(wareHouseField, "true");
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		// row1 = rows.newRow();

		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1); //
		locatorField.setWidth("250px");
		ZKUpdateUtil.setHflex(locatorField, "true");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		/*
		 * KeyNamePair[] batchNoKeyNamePair =
		 * getbatchNo(AD_Org_ID,M_Locator_ID,ad_warehouse_id); batchnofield.setRows(1);
		 * batchnofield.setMold("select");
		 * 
		 * for (int i = 0; i < batchNoKeyNamePair.length; i++) {
		 * batchnofield.appendItem(batchNoKeyNamePair[i].getName(),
		 * batchNoKeyNamePair[i]); } row1.appendCellChild(batchnoLabel, 1);
		 * row1.appendCellChild(batchnofield, 2); ZKUpdateUtil.setHflex(batchnofield,
		 * "true"); batchnofield.addEventListener(Events.ON_SELECT, this);
		 */

		// row1 = rows.newRow();
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#F5F5F5");
		row1.appendCellChild(new Label(), 9);
		row1.appendCellChild(fullBatchIssuebtn, 3);
		fullBatchIssuebtn.setLabel("Issue Product in All Batch");
		fullBatchIssuebtn.setStyle("color: Green ;font-weight:bold;right:0%");
		fullBatchIssuebtn.addActionListener(this);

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
		row1.appendCellChild(locatorLabel, 1); // locatorField.setWidth("250px");
		ZKUpdateUtil.setHflex(locatorField, "true");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		/*
		 * KeyNamePair[] batchNoKeyNamePair =
		 * getbatchNo(AD_Org_ID,M_Locator_ID,ad_warehouse_id); batchnofield.setRows(1);
		 * batchnofield.setMold("select");
		 * 
		 * for (int i = 0; i < batchNoKeyNamePair.length; i++) {
		 * batchnofield.appendItem(batchNoKeyNamePair[i].getName(),
		 * batchNoKeyNamePair[i]); } row1.appendCellChild(batchnoLabel, 1);
		 * row1.appendCellChild(batchnofield, 2); ZKUpdateUtil.setHflex(batchnofield,
		 * "true"); batchnofield.addEventListener(Events.ON_SELECT, this);
		 */

		// row1 = rows.newRow();
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#F5F5F5");
		row1.appendCellChild(new Label(), 9);
		row1.appendCellChild(fullBatchIssuebtn, 3);
		fullBatchIssuebtn.setLabel("Issue Product in All Batch");
		fullBatchIssuebtn.setStyle("color: Green ;font-weight:bold;right:0%");
		fullBatchIssuebtn.addActionListener(this);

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

		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1); //
		locatorField.setWidth("250px");
		ZKUpdateUtil.setHflex(locatorField, "true");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		/*
		 * KeyNamePair[] batchNoKeyNamePair =
		 * getbatchNo(AD_Org_ID,M_Locator_ID,ad_warehouse_id); batchnofield.setRows(1);
		 * batchnofield.setMold("select");
		 * 
		 * for (int i = 0; i < batchNoKeyNamePair.length; i++) {
		 * batchnofield.appendItem(batchNoKeyNamePair[i].getName(),
		 * batchNoKeyNamePair[i]); } row1.appendCellChild(batchnoLabel, 1);
		 * row1.appendCellChild(batchnofield, 2); ZKUpdateUtil.setHflex(batchnofield,
		 * "true"); batchnofield.addEventListener(Events.ON_SELECT, this);
		 */

		// row1 = rows.newRow();
		row1.appendChild(dateLabel);
		row1.appendChild(dateField.getComponent());

		row1 = rows.newRow();
		row1.setStyle("background-color:#F5F5F5");
		row1.appendCellChild(new Label(), 9);
		row1.appendCellChild(fullBatchIssuebtn, 3);
		fullBatchIssuebtn.setLabel("Issue Product in All Batch");
		fullBatchIssuebtn.setStyle("color: Green ;font-weight:bold;right:0%");
		fullBatchIssuebtn.addActionListener(this);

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
		// salePriceList.clear();
		nextProductList.clear();
		// =====================
		locatorList.clear();
		// ===========================
		// getFlock();
		grpSelectProd.setWidth("98%");
		grpSelectProd.setHeight("40%");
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
		// if (M_Locator_ID > 0 && ad_warehouse_id > 0 && AD_Org_ID > 0) {
		if (ad_warehouse_id > 0 && AD_Org_ID > 0) {
			title.setLabel("Existing Batch In this Locator");
			display(M_Locator_ID, ad_warehouse_id, AD_Org_ID);
			enableOK();
		}
	} // createMainPanel

	/**************************************************************************
	 * Create Extra product Panel.
	 */
	Panel xtaProdSubPanel = new Panel();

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
		xtaProdMainPanel
				.setStyle(" font-style:oblique;position:absolute;top:58%;height:42%; bottom: 0.1%; overflow:auto;");
		xtaProdSubPanel.setStyle("height:95%; width:100%; overflow:auto");
		if (issuelistProduct.size() > 0) {
			xtaProdSubPanel.appendChild(xtraproductLayout);
			xtaProdMainPanel.appendChild(xtaProdSubPanel);
			reloadproduct();
			ExtraProduct = ExtraProduct + "</table>";
		}
		enableOK();
	}

	/**************************************************************************
	 * load MO product.
	 */
	private void reloadproduct() {
		ExtraProduct = ExtraProduct + "<tr BGCOLOR='#87AFC7' >" + "<td><font size=2>" + "<b>Locator </b></font></td>"
				+ "<td><font size=2>Issue Product</font></td>" + "<td><font size=2>Issue Qty</font></td></tr>";

		xtraproductRow = xtraproductRows.newRow();
		xtraproductRow.setStyle("background-color:  #b3e5fc ;font-weight:bold");
		xtraproductRow.appendCellChild(new Label("Batch No"), 2);
		xtraproductRow.appendCellChild(new Label("Product"), 2);
		xtraproductRow.appendCellChild(new Label("Store"), 2);
		xtraproductRow.appendCellChild(new Label("Issue Product"), 4);
		xtraproductRow.appendCellChild(new Label("Issue Qty"), 1);
		xtraproductRow.appendCellChild(new Label("Delete"), 1);
		issueProductTotal.clear();

		int cnt = 1;
		Set entries = issuelistProduct.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			boolean isshown = false;

			String key = "" + entry.getKey();

			if (Integer.valueOf("" + key.split("_")[0]) <= 0) {
				continue;
			}

			ArrayList issueproductList = (ArrayList) entry.getValue();
			for (int m = 0; m < issueproductList.size(); m++) {

				xtraproductRow = xtraproductRows.newRow();
				// xtraproductRow.setStyle("font-weight:bold");

				if (cnt % 2 == 0)
					xtraproductRow.setStyle("border-width:0.1px;background:#F0F8FF");
				else
					xtraproductRow.setStyle("border-width:0.1px;background: #F5F5F5");

				cnt++;

				Vector productLine = (Vector) issueproductList.get(m);
				int main_prod_ID = Integer.valueOf(productLine.get(0) + "").intValue();
				MProduct mp = new MProduct(Env.getCtx(), main_prod_ID, null);

				int xid = Integer.valueOf(productLine.get(1) + "").intValue();

				if (xid <= 0)
					continue;

				WNumberEditor qtybox = (WNumberEditor) productLine.get(2);
				BigDecimal qty = (BigDecimal) qtybox.getValue();
				int temp_ID = Integer.valueOf(productLine.get(5) + "").intValue();
				X_T_ProductionDataFish Production = new X_T_ProductionDataFish(Env.getCtx(), temp_ID, get_TrxName());

				int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue();
				MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);

				// String attribute = productLine.get(3) + "";
				if (issueProductTotal.containsKey(xid)) {
					BigDecimal qtypre = (BigDecimal) issueProductTotal.get(xid);
					qtypre = qtypre.add(qty);
					issueProductTotal.put(xid, qtypre);
				} else {
					issueProductTotal.put(xid, qty);
				}

				MProduct product = new MProduct(Env.getCtx(), xid, null); // issue
				Checkbox cb = (Checkbox) productLine.get(3);

				Label t = new Label(Production.getBatch());
				t.setStyle("color: #1b4f72 ;font-weight:bold");
				xtraproductRow.appendCellChild(t, 2);

				t = new Label(mp.getValue() + "_" + mp.getName());
				t.setStyle("color: #1b4f72 ;font-weight:bold");
				xtraproductRow.appendCellChild(t, 2);

				t = new Label(loc.getValue());
				t.setStyle("color: #1b4f72 ;font-weight:bold");
				xtraproductRow.appendCellChild(t, 2);

				xtraproductRow.appendCellChild(new Label(product.getValue() + "_" + product.getName()), 4); // extra
				xtraproductRow.appendCellChild(new Label(qty + ""), 1); // extra qnty

				cb.setSelected(false);
				cb.setEnabled(true);
				cb.addActionListener(this);
				xtraproductRow.appendCellChild(cb, 1);

				Vector infolist = new Vector();
				infolist.add(temp_ID); // 0
				infolist.add(m); // 1
				infolist.add(loc_ID); // 2
				infolist.add(main_prod_ID); // 3
				deleteMap.put(cb, infolist);

				ExtraProduct = ExtraProduct + "<tr>" + "<td><font size=-1>" + loc.getValue() + "</font></td>"
						+ "<td><font size=-1>" + product.getValue() + "_" + product.getName() + "</font></td>"
						+ "<td><font size=-1>" + qty + "</font></td> </tr>";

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
		productionDate = null;
		currentFlock = "";

		productList.clear();
		temporaryProductionID.clear();
		locatorList.clear();

		// =============check existing mfg
		productList = getExistingMOUnprocessed(AD_Org_ID, M_Locator_ID); // unprocessed t_production
		fullBatchQty = Env.ZERO;

		if (productList != null && productList.size() > 0) {
			isMO = true;
			productRow = productRows.newRow();
			productRow.setStyle(
					"background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label lbl = new Label("Select");
			lbl.setStyle("font-weight:bold");
			// productRow.appendCellChild(lbl, 1);

			Label lbldate = new Label("Last Growing Date");
			lbldate.setStyle("font-weight:bold");
			productRow.appendCellChild(lbldate, 2);

			Label t = new Label("Batch No.");
			t.setStyle("font-weight:bold");
			productRow.appendCellChild(t, 3);

			Label lblProduct = new Label("Fish Code");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 2);

			lblProduct = new Label("Fish Name");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 3);

			lblProduct = new Label("Hapa No");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 2);

			Label lblAvailableQty = new Label("Available Qty");
			lblAvailableQty.setStyle("font-weight:bold");
			productRow.appendCellChild(lblAvailableQty, 2);

			t = new Label("Mortality");
			t.setStyle("font-weight:bold");
			productRow.appendCellChild(t, 2);

			Label lblissue = new Label("Issue Product");
			lblissue.setStyle("font-weight:bold");
			productRow.appendCellChild(lblissue, 2);

			productListPanel.setStyle("height:95%; width:100%; right:0.5%; overflow:auto");
			productListPanel.appendChild(productLayout);
			grpSelectProd.appendChild(productListPanel);
			productionDate = null;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addDisplay(productLine, Env.ZERO, i);
			}
		}

		// ========== issue product list for approval
		issuelistProduct.clear();
		executeExtraQuery(m_Locator_ID, ad_warehouse_id, ad_Org_ID);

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
		} finally {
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
		} finally {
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
		} finally {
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
	Timestamp productionDate = null;
	String currentFlock = "";
	String tempproductionID = "";

	private void addDisplay(Vector productLine, BigDecimal Available_BirdQty, int i) {

		String batchNo = productLine.get(4) + "";
		String hapaNo = productLine.get(5) + "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		int M_Product_ID = pp.getKey();
		Available_BirdQty = (BigDecimal) productLine.get(2);
		int temp_ID = Integer.valueOf(productLine.get(3) + "").intValue();
		temporaryProductionID.add(temp_ID);
		BigDecimal mortalityqty = (BigDecimal) productLine.get(6);

		productRow = productRows.newRow();

		if (i % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		boolean selected = true;
		Checkbox cb = new Checkbox();
		cb.setSelected(true); // true
		// cb.setEnabled(true);
		cb.addActionListener(this);
		cb.addEventListener(Events.ON_CLICK, this);
		cb.setEnabled(false);
		m_selectionList.add(cb);
		// productRow.appendCellChild(cb, 1); // select

		MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);

		// =================last growing date
		SimpleDateFormat formatter11 = new SimpleDateFormat("yyyy/MM/dd"); // HH:mm:ss
		Timestamp approvaldate = getApprovalDateGrowing(M_Locator_ID, temp_ID, M_Product_ID);
		String aa = "";
		if (approvaldate != null) {
			aa = formatter11.format(approvaldate);
			approvaldate = Util.removeTime(approvaldate);

			if (minEntryDate != null) {
				if (approvaldate.before(minEntryDate)) {
					minEntryDate = approvaldate;
				}
			} else {
				minEntryDate = approvaldate;
			}
		}

		Label t = new Label(aa);
		productRow.appendCellChild(t, 2); // lastDateGrowing

		aa = "" + batchNo;
		Label labelprod = new Label(aa);
		productRow.appendCellChild(labelprod, 3); // batch no

		t = new Label(mproduct.getValue());
		productRow.setTooltiptext(mproduct.getName());
		productRow.appendCellChild(t, 2); // product value

		labelprod = new Label(mproduct.getName());
		productRow.setTooltiptext(mproduct.getName());
		productRow.appendCellChild(labelprod, 3); // product name

		m_productList.add(M_Product_ID);

		if (hapaNo == null || hapaNo.equals("null"))
			hapaNo = "";
		t = new Label("" + hapaNo);
		productRow.appendCellChild(t, 2); // hapaNo

		Label m_qty = new Label();
		if (temp_ID > 0) {
			X_T_ProductionDataFish Production = new X_T_ProductionDataFish(Env.getCtx(), temp_ID, get_TrxName());
			if (Production.getPP_Order_ID() > 0) {
				Available_BirdQty = getConsumeQty(Production.getPP_Order_ID(), M_Product_ID, temp_ID, M_Locator_ID);
			}
		}
		m_qty.setValue(Available_BirdQty + "");
		productRow.appendCellChild(m_qty, 2); // available qty
		m_qtyList.add(m_qty);

		fullBatchQty = fullBatchQty.add(Available_BirdQty);

		WNumberEditor mortalityBox = new WNumberEditor();
		productRow.appendCellChild(mortalityBox.getComponent(), 2); //
		mortalityBox.setValue("" + mortalityqty);
		mortalityList.add(mortalityBox);

		Button addp = new Button("Issue");
		addp.setImage(ThemeManager.getThemeResource("images/Save16.png"));
		addp.setStyle("color: Green ;font-weight:bold");
		ZKUpdateUtil.setWidth(addp, "100%");
		productRow.appendCellChild(addp, 2);
		addp.addActionListener(this);
		String tooltiptext1 = "Add the extra products that is needed for the production for this line.";
		addp.setTooltiptext(tooltiptext1);
		issueButtonList.add(addp);

	}

	private Timestamp getApprovalDateGrowing(int loc_ID, int existingTemp_ID, int M_Product_ID) {

		Timestamp date = null;

		String sql = " select " + "	max(tp.approved_date) " + " from " + "	t_productiondatafishissue tp "
				+ " join t_productiondatafish tpi on (tpi.t_productiondatafish_ID= tp.t_productiondatafish_ID)"
				+ " where " + "	tp.t_productiondatafish_ID = " + existingTemp_ID + " and tpi.m_locator_id = " + loc_ID
				+ " and tp.reference_m_product_id = " + M_Product_ID + "	and tp.isactive ='Y' and tp.Processed ='Y' "
				+ "	and tp.description ='FishDailyProductionDataEntry'" + " ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				date = rs.getTimestamp(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return date;
	}

	private BigDecimal getConsumeQty(int pp_Order_ID, int m_Product_ID, int temp_ID, int loc_ID) {

		BigDecimal qty = Env.ZERO;
		String sql = " select " + "	round(coalesce(sum(issue.consumedqty),0)+coalesce(sum(issue.movementqty),0)"
		// + "-coalesce(sum(MortalityQty),0)"
				+ "  - coalesce((select coalesce(sum(issue2.MortalityQty),0) from t_productiondatafishissue issue2 "
				+ "    where issue2.T_ProductionDataFish_ID = issue.T_ProductionDataFish_ID "
				+ "    and (issue2.Reference_M_Product_ID =issue.M_Product_ID or issue2.M_Product_ID =issue.M_Product_ID ) "
				+ "   and issue2.M_Locator_ID =   " + loc_ID + "     and issue2.Processed ='Y' " + "   ),0)"
				+ ",0) " + " from t_productiondatafishissue issue " + " where  issue.isactive ='Y'"
				+ " and issue.m_product_ID =" + m_Product_ID + " and issue.m_locator_ID =" + loc_ID
				+ " and issue.T_ProductionDataFish_ID = " + temp_ID + "  " + " and issue.processed='Y' "
				+ " group by issue.T_ProductionDataFish_ID,issue.M_Product_ID      ";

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
		} finally {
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
		} finally {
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
			isMedicineStore = false;
			M_Locator_ID = 0;
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			dispose();
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

			if (M_Locator_ID > 0) {
				MLocator ml = new MLocator(Env.getCtx(), M_Locator_ID, null);
				String locName = ml.getValue().toLowerCase();

				if (locName.contains("rectangular") || locName.contains("circular")) {
					isMedicineStore = true;
				}
			}

			createMainPanel();
			addXtraProductPanel();
			enableOK();

		} else if (source == batchnofield) {
			// batchref_ID=0;
			batchno = "";
			existingPP_Order_ID = 0;
			ListItem listitemLocator = batchnofield.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			dispose();
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				existingPP_Order_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
				batchno = locatorFieldKeyNamePair.getName();

			}

			boolean processed = checkPreviousEntry(AD_Org_ID, M_Locator_ID, ad_warehouse_id, batchno,
					existingPP_Order_ID);

			if (processed) {
				FDialog.error(m_WindowNo, form, "Previous Entry is not permitted yet.");
				return;
			}
			createMainPanel();
			enableOK();
		} else if (source == wareHouseField) {
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			locatorField.removeAllItems();
			// FlockField.removeAllItems();
			dispose();
			ad_warehouse_id = 0;
			M_Locator_ID = 0;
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

			createMainPanel();
			addXtraProductPanel();
			enableOK();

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
			} else if (btnName != null && btnName.equals("btnVoid")) {
				if (productList != null && productList.size() > 0) {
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
				int temp_ID = (Integer) temporaryProductionID.get(loc);

				String key = temp_ID + "_" + m_product_id;

				ArrayList list = new ArrayList();
				if (issuelistProduct.containsKey(key))
					list = (ArrayList) issuelistProduct.get(key);

				ArrayList allissuelist = new ArrayList(issuelistProduct.values());

				WAddFishIssueProductDailyDataV2 vad = new WAddFishIssueProductDailyDataV2(m_WindowNo, list, AD_Org_ID,
						temp_ID, ad_warehouse_id, m_product_id, allissuelist, isMedicineStore);

				vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {

						if (vad.getList() != null && vad.getList().size() > 0)
							issuelistProduct.put(key, vad.getList());

						addXtraProductPanel();
					}
				});
			} else if (source == fullBatchIssuebtn) {
				int temp_ID = 0;
				int m_product_id = 0;
				String key = temp_ID + "_" + m_product_id;

				ArrayList list = new ArrayList();
				if (issuelistProduct.containsKey(key))
					list = (ArrayList) issuelistProduct.get(key);

				ArrayList allissuelist = combinedallIssueData();

				WAddFishIssueProductDailyDataV2 vad = new WAddFishIssueProductDailyDataV2(m_WindowNo, list, AD_Org_ID,
						temp_ID, ad_warehouse_id, m_product_id, allissuelist, isMedicineStore);

				vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {

						if (vad.getselectedList() != null && vad.getselectedList().size() > 0) {
							// divide data
							divideFullbatchData(vad.getList());
						}

						addXtraProductPanel();
					}

				});

			}
		}
	} // actionPerformed

	private ArrayList combinedallIssueData() {

		ArrayList allissueproductList = new ArrayList();
		Set entries = issuelistProduct.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			ArrayList issueproductList = (ArrayList) entry.getValue();

			for (int m = 0; m < issueproductList.size(); m++) {
				Vector productLine = (Vector) issueproductList.get(m);
				allissueproductList.add(productLine);
			}
		}
		return allissueproductList;
	}

	private boolean checkPreviousEntry(int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean processedEntry = false;

		String sql = "select 1 " + " from T_ProductionDataFish t  " + " where "// t.m_warehouse_id
				+ " t.ad_client_id= " + AD_Client_ID + " and t.AD_Org_ID= " + AD_Org_ID + " and t.m_locator_id= "
				+ M_Locator_ID + " and isclosed='N' " + "AND exists   ( " + "        SELECT " + "            1 "
				+ "        FROM " + "            T_ProductionDataFishIssue issue " + "        WHERE "
				+ "            issue.name LIKE 'FishDailyProductionDataEntry' "
				+ "            AND issue.Processed = 'N' " + "            AND issue.isactive = 'Y' "
				+ "            AND issue.T_ProductionDataFish_ID = t.T_ProductionDataFish_ID)" + "";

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

	private BigDecimal date_Check(Timestamp date, Timestamp nextdate) {
		date.setHours(00);
		date.setMinutes(00);
		date.setNanos(00);
		date.setSeconds(00);
		nextdate.setHours(00);
		nextdate.setMinutes(00);
		nextdate.setNanos(00);
		nextdate.setSeconds(00);
		long DateAcctYear = nextdate.getTime();
		long todayConvertYear = date.getTime();
		long days = (DateAcctYear - todayConvertYear) / (24 * 60 * 60 * 1000);
		BigDecimal DAYS = new BigDecimal(days);
		return DAYS;
	}

	String confirmation = "";
	HashMap loc_prod_wise_qty_list = new HashMap();

	private String isPeriodOpen() {
		// Muntasim 20 May
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingCostCollector)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}
		return isPeriodOpen;
	}

	private void check() {

		String isPeriodOpen = isPeriodOpen();
		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
			isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			isEntered = false;// 29 July 09
			return;
		}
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

		Timestamp date = (Timestamp) dateField.getValue();

		if (date == null) {
			FDialog.error(m_WindowNo, form, "Select date.");
			isEntered = false;
			return;
		}

		if (minEntryDate != null) {
			minEntryDate = Util.removeTime(minEntryDate);
			date = Util.removeTime(date);

			if (date.before(minEntryDate)) {
				System.out.println("date comp:::" + date.compareTo(minEntryDate));

				SimpleDateFormat formatter11 = new SimpleDateFormat("yyyy/MM/dd"); // HH:mm:ss

				/*
				 * FDialog.error(m_WindowNo, form, "Select correct date." +
				 * "<br> Date should be after "+formatter11.format(minEntryDate)); isEntered =
				 * false; return;
				 */
				FDialog.warn(m_WindowNo,
						"Select correct date." + "<br> Date should be after " + formatter11.format(minEntryDate));
			}
			if (date.equals(minEntryDate)) {
				System.out.println("date comp:::" + date.compareTo(minEntryDate));

				SimpleDateFormat formatter11 = new SimpleDateFormat("yyyy/MM/dd"); // HH:mm:ss

				/*
				 * FDialog.error(m_WindowNo, form, "Select correct date." +
				 * "<br> Date should be after "+formatter11.format(minEntryDate)); isEntered =
				 * false; return;
				 */

				FDialog.error(m_WindowNo,
						"Select correct date." + "<br> Date should be after " + formatter11.format(minEntryDate));
			}
		}

		confirmation = "<br><b><font size=2><center>Confirm Growing Entry<center></font></b>"
				+ "<center><font size=1.5><center>Growing Entry Draft Data</center></font></b></b>"
				+ "<table border='2'>" + "<tr BGCOLOR='#87AFC7'>" + "<td><font size=1>Product</font></td>"
				// + "<td><font size=1>light hrs</font></td>" + "<td><font size=1>Wtr Cnsmp
				// </font></td>"
				// + "<td><font size=1>Max. Temp</font></td>" + "<td><font size=1>Min.
				// Temp.</font></td>"
				// + "<td><font size=1>Body Weight</font></td>" + "<td><font
				// size=1>Uniformity</font></td>"
				+ "<td><font size=1>Available Qty</font></td>"
				// + "<td><font size=1>Mortality (Bird) Qty</font></td>"
				// + "<td><font size=1>Lame Bird Sale Qty (Total Pcs)</font></td>"
				// + "<td><font size=1>Lame Bird Sales In KG (Total Kg)</font></td>"
				// + "<td><font size=1>Next Day Bird Qty</font></td>"

				+ "</tr>";

		// for (int j=0;j<m_selectionList1.size();j++)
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

		producedproductList.clear();
		boolean isconsumeFound = false;
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
		MAcctSchema as = acctschemas[0];

		loc_prod_wise_qty_list.clear();

		HashMap salesMap = new HashMap(); // 12 Oct 09
		for (int loc = 0; loc < m_selectionList.size(); loc++)//
		{
			if (isSelectionSelected(m_selectionList.get(loc))) {
				select = true;
				Object source = m_selectionList.get(loc);
				int Product_id = m_productList.get(loc);
				Vector productLine1 = (Vector) productList.get(loc);
				String batchNo = productLine1.get(4) + "";
				MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
				int tempp_ID = (Integer) temporaryProductionID.get(loc);
				X_T_ProductionDataFish Production = new X_T_ProductionDataFish(Env.getCtx(), tempp_ID, null);
				if (Production.getPP_Order_ID() <= 0) {
					FDialog.info(m_WindowNo, form,
							"Selected Data not correct, MFG not found. Batch: " + Production.getBatch());
					isEntered = false;
					return;
				}
				WNumberEditor mortalityqtyBox = (WNumberEditor) mortalityList.get(loc);
				BigDecimal mortalityqty = Env.ZERO;
				try {
					mortalityqty = (BigDecimal) mortalityqtyBox.getValue();
				} catch (Exception e) {
					mortalityqty = Env.ZERO;
				}

				Label m_qty = (Label) m_qtyList.get(loc);
				BigDecimal avlQty = new BigDecimal(m_qty.getValue());

				if (mortalityqty != null) {
					if (mortalityqty.compareTo(Env.ZERO) == -1) {
						String mes = " Negative Mortality Qty Not Allow. <br> batchNo: " + batchNo + " Product: "
								+ mproduct.getValue() + "_" + mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}

					if (avlQty.compareTo(mortalityqty) != 1) {
						String mes = " Mortality Qty Sale Qty Should be Less Then Available Qty	. <br> batchNo: "
								+ batchNo + " Product: " + mproduct.getValue() + "_" + mproduct.getName()
								+ ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
				}

				String key = tempp_ID + "_" + Product_id;

				cnt++;
				if (issuelistProduct.containsKey(key)) {
					isextra = true;
				}

				if (issuelistProduct.containsKey(key)) {
					boolean hasFeed = false;
					isconsumeFound = false;
					ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);

					if (extraProductList.size() > 0) {
						for (int k = 0; k < extraProductList.size(); k++) {
							Vector productLine = (Vector) extraProductList.get(k);

							int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
							// BigDecimal qty = (BigDecimal) productLine.get(2);
							WNumberEditor qtybox = (WNumberEditor) productLine.get(2);
							BigDecimal qty = (BigDecimal) qtybox.getValue();
							MProduct extra_product = new MProduct(Env.getCtx(), issueProduct_id, null);
							int M_Product_Category_ID = extra_product.getM_Product_Category_ID();
							MProductCategory mProductCategory = MProductCategory.get(ctx, M_Product_Category_ID);
							int parentCategoryId = mProductCategory.getM_Product_Category_Parent_ID();
							MProductCategory mProductParentCategory = MProductCategory.get(ctx, parentCategoryId);
							String productParentCategory = mProductParentCategory.getValue();
							if (productParentCategory != null && productParentCategory.equals("Feed")) {
								hasFeed = true;
								;
							}

							/*
							 * 28may2025@storage checking loc wise"""
							 */
							int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue(); // loc
							String keylocWise = loc_ID + "_" + issueProduct_id;
							if (loc_prod_wise_qty_list.containsKey(keylocWise)) {
								BigDecimal cqty = (BigDecimal) loc_prod_wise_qty_list.get(keylocWise);
								cqty = cqty.add(qty);
								loc_prod_wise_qty_list.put(keylocWise, cqty);
							} else {
								BigDecimal cqty = qty;
								loc_prod_wise_qty_list.put(keylocWise, cqty);
							}
							// end

							/*
							 * cost checking 13feb2025
							 */
							if (extra_product.get_ID() > 1) {
								String costingMethod = extra_product.getCostingMethod(as);
								if (costingMethod == null) {

									FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
											+ extra_product.getValue() + "-" + extra_product.getName());
									isEntered = false;
									return;
								}
								if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

									FDialog.error(m_WindowNo, form, "Error",
											"COSTINGMETHOD_StandardCosting Mandatory For Product: "
													+ extra_product.getValue() + "-" + extra_product.getName());
									isEntered = false;// 29 July 09
									return;
								}
								int M_AttributeSet_ID = extra_product.getM_AttributeSet_ID();
								if (M_AttributeSet_ID < 1) {

									FDialog.error(m_WindowNo, form, "Error",
											"M_AttributeSet_ID setup Not Found For Product: " + extra_product.getValue()
													+ "-" + extra_product.getName()
													+ " <br> Please contact with IT dept.");
									isEntered = false;// 29 July 09
									return;
								}
								if (extra_product != null && extra_product.get_ID() > 1 && extra_product.isItem()) {
									BigDecimal cost = getCurrentcost(extra_product, null);
									if (cost.signum() != 1) {

										FDialog.error(m_WindowNo, form, "Error",
												"Product Standard Cost (Cost Element=Material) Not found. Product: "
														+ extra_product.getValue() + "-" + extra_product.getName());
										isEntered = false;// 29 July 09
										return;
									}
								}
							}

							if (salesMap.containsKey(issueProduct_id)) {
								BigDecimal mapqty = (BigDecimal) salesMap.get(issueProduct_id);
								mapqty = mapqty.add(qty);
								salesMap.put(issueProduct_id, mapqty);
							} else {
								BigDecimal mapqty = qty;
								salesMap.put(issueProduct_id, mapqty);
							}

						}
						isconsumeFound = true;
					}
					if (!hasFeed) {
						confirmationFeed = confirmationFeed + "<br>No feed Entry Found for Batch No:" + batchNo
								+ " Product: " + mproduct.getValue() + "-" + mproduct.getName();
						// FDialog.warn(m_WindowNo, form, "Error", "No feed for
						// "+mproduct.getValue()+"-"+mproduct.getName()+"");
					}
				} else {
					confirmationFeed = confirmationFeed + "<br>No feed Entry Found for Batch No:" + batchNo
							+ " Product: " + mproduct.getValue() + "-" + mproduct.getName();
					// FDialog.warn(m_WindowNo, form, "Error", "No feed for
					// "+mproduct.getValue()+"-"+mproduct.getName()+".");
				}

				confirmation = confirmation + "<tr>" + "<td><font size=2>" + mproduct.getValue() + "</font></td>"
				// + "<td><font size=2>" + light + "</font></td>" + "<td><font size=2>" + water
				// + "</font></td>" + "<td><font size=2>" + maxt + "</font></td>" + "<td><font
				// size=2>" + mint
				// + "</font></td>" + "<td><font size=2>" + body + "</font></td>" + "<td><font
				// size=2>"
				// + uniform + "</font></td>"
						+ "<td><font size=2>" + avlQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
						// + "<td><font size=2>" + mortalityQty.setScale(0, RoundingMode.FLOOR) +
						// "</font></td>"
						// + "<td><font size=2>" + saleQty.setScale(0, RoundingMode.FLOOR) +
						// "</font></td>"
						// + "<td><font size=2>" + meatQty.setScale(0, RoundingMode.FLOOR) +
						// "</font></td>"
						// + "<td><font size=2>" + nextDayBird.setScale(0, RoundingMode.FLOOR) +
						// "</font></td>"
						+ "</tr>";
			}
		}

		/*
		 * confirmation = confirmation + "<tr BGCOLOR='#48d229'>" + "<td><font size=2>"
		 * + "" + "</font></td>" + "<td><font size=2>" + " " + "</font></td>" +
		 * "<td><font size=2>" + " " + "</font></td>" + "<td><font size=2>" + " " +
		 * "</font></td>" + "<td><font size=2>" + " " + "</font></td>" +
		 * "<td><font size=2>" + " " + "</font></td>" + "<td><font size=3>" + "Total " +
		 * "</font></td>" + "<td><font size=2>" + TotalavlQty.setScale(0,
		 * RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>" +
		 * TotalmortalityQty.setScale(0, RoundingMode.FLOOR) + "</font></td>" +
		 * "<td><font size=2>" + TotalsaleQty.setScale(0, RoundingMode.FLOOR) +
		 * "</font></td>" + "<td><font size=2>" + TotalmeatQty.setScale(0,
		 * RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>" +
		 * TotalNextDay.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "</tr>";
		 */

		if (select == false) {
			FDialog.info(m_WindowNo, form, "No data selected");
			isEntered = false;
			return;
		}

		String ExtraProduct2 = "";
		ExtraProduct2 = ExtraProduct2 + "<b><font size=2><center>Total</center></font></b>" + "<table border='1'>";
		Set entries = salesMap.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			int prod_ID = (Integer) entry.getKey();
			MProduct mproduct = new MProduct(Env.getCtx(), prod_ID, null);
			BigDecimal qty1 = (BigDecimal) entry.getValue();
			ExtraProduct2 = ExtraProduct2 + "<tr>" + "<td><font size=-1></font></td>" + "<td><font size=-1>"
					+ mproduct.getValue() + "_" + mproduct.getName() + "</font></td>" + "<td><font size=-1>" + qty1
					+ "</font></td> </tr>";
			;
		}
		ExtraProduct2 = ExtraProduct2 + "</table>";

		if (isextra == true) {
			confirmation = confirmation + "</table>" + ExtraProduct + ExtraProduct2;
			confirmation = confirmation + "</table>";
		} else {
			confirmation = confirmation + "</table>";
		}

		int C_Charge_ID = getChatgeID();
		if (C_Charge_ID < 1) {
			info = " C_Charge_ID 'Production Expenses Other' Not Found";
			FDialog.error(m_WindowNo, "Error", info);
			isEntered = false;
			return;
		}

		String inventorymsg = inventoryCheck();

		if (inventorymsg.compareTo("@OK@") != 0) {

			FDialog.error(m_WindowNo, form, inventorymsg);
			isEntered = false;
			return;
		}
		if (confirmationFeed.length() > 2) {
			try {
				FDialog.ask(m_WindowNo, form,
						"<font color=red> " + confirmationFeed + "</font> <br>If Continue, Press Ok",
						new Callback<Boolean>() {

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

												} else {
													isEntered = false;
													return;
												}
												if (isSave) {
													try {
														SessionManager.getAppDesktop().closeActiveWindow();
													} catch (Exception e3) {
														System.out.println("Active Desktop closing exception e3:::"
																+ e3.getMessage());
													}
												}
											}
										});
									} catch (Exception e) {
										// TODO: handle exception
									}
								} else {
									isEntered = false;
									return;
								}

							}
						});
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
		if (confirmationFeed.length() < 2) {
			try {
				FDialog.ask(m_WindowNo, form, confirmation + " ", new Callback<Boolean>() {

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
		} finally {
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
			rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				if (rs.next()) {
					bom_product_ID = rs.getInt(1);
				}
			} catch (Exception e) {
				System.out.println("sql Exception " + e.getMessage());
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
		}

		return bom_product_ID;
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

				/*
				 * if (count > 0) { MProduct product = new MProduct(Env.getCtx(),
				 * bom_product_ID, get_TrxName()); String subStr1 =
				 * product.getValue().substring(2, 3); if (subStr1.contains("8")) {// 8= CBF
				 * bom_product_ID = rs.getInt(1); } } else { bom_product_ID = rs.getInt(1);
				 * count++; }
				 */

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
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (qnty == null) {
			return Env.ZERO;
		}
		return qnty;
	}

	private BigDecimal checkqntyWithoutAttribute(int xid, int AD_Org_ID, int M_Locator_ID,
			MProduct issueProduct) {
		BigDecimal qnty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		ArrayList data = new ArrayList();
		data.clear();
		sql = new StringBuffer("");
		int cnt = 0;

		String extQ = "";
		if (issueProduct.getM_AttributeSet_ID() > 0) {
			extQ = extQ + " and M_AttributeSetInstance_ID > 0 ";
		}

		sql.append(" select coalesce( sum(" + " qtyonhand ),0) AS avlQty " + " from m_storageonhand "
				+ " where m_product_id = " + xid + " and m_locator_id = " + M_Locator_ID + " and ad_org_id = "
				+ AD_Org_ID + extQ + " and (qtyonhand) > 0");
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
		} finally {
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

				HashMap issuelistProduct_LocWise = new HashMap();
				ArrayList issueshedOther = new ArrayList();
				int PP_Order_ID = 0;
				CreatePPOrderIssueAndReceipt crt = new CreatePPOrderIssueAndReceipt();
				int C_DocType_ID = getInternalUseDocType();
				int C_Charge_ID = getChatgeID();

				ArrayList reservedset = new ArrayList(); // by ayesha @23Mar2025@ for not picking same attr for issue

				for (int i = 0; i < m_selectionList.size() && isCommit; i++)//
				{
					if (isSelectionSelected(m_selectionList.get(i)) && isCommit) {

						issuelistProduct_LocWise.clear();
						reservedset.clear();

						Object source = m_selectionList.get(i);
						int Product_id = m_productList.get(i);
						MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
						int tempp_ID = (Integer) temporaryProductionID.get(i);

						Label m_qty = (Label) m_qtyList.get(i);
						BigDecimal avlQty = new BigDecimal(m_qty.getValue());

						String key = tempp_ID + "_" + Product_id;

						X_T_ProductionDataFish Production = new X_T_ProductionDataFish(Env.getCtx(), tempp_ID,
								get_TrxName());

						boolean ismortalitysaved = false;
						WNumberEditor mortalityqtyBox = (WNumberEditor) mortalityList.get(i);
						BigDecimal mortalityqty = (BigDecimal) mortalityqtyBox.getValue();
						if (mortalityqty == null)
							mortalityqty = Env.ZERO;

						int mortality_issue_ID = 0;

						if (issuelistProduct.containsKey(key) && isCommit) {

							// ======================================
							ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);
							for (int k = 0; k < extraProductList.size() && isCommit; k++) {
								Vector productLine = (Vector) extraProductList.get(k);

								int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
								int tempIssue_ID = Integer.valueOf(productLine.get(6) + "").intValue();
								if (issueProduct_id <= 0) {
									mortality_issue_ID = tempIssue_ID;
									continue;
								}

								WNumberEditor qtybox = (WNumberEditor) productLine.get(2);
								BigDecimal qty = (BigDecimal) qtybox.getValue();
								int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue(); // issue
								MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);

								X_T_ProductionDataFishIssue issue = null;
								if (tempIssue_ID > 0 && isCommit) // exists (update)
								{
									issue = new X_T_ProductionDataFishIssue(Env.getCtx(), tempIssue_ID, get_TrxName());
									issue.setConsumedQty(qty);
									issue.setProcessed(true);
									issue.setApproved_Date(DateTrx);
									issue.setM_Locator_ID(loc_ID);
									issue.setM_LocatorTo_ID(M_Locator_ID);
									issue.setMortalityQty(Env.ZERO);
									/*
									 * if(mortalityqty.compareTo(Env.ZERO) == 1 && !ismortalitysaved) {
									 * issue.setMortalityQty(mortalityqty); ismortalitysaved = true; }
									 */

									if (!issue.save()) {
										isCommit = false;
									}
								} else // not exists (insert)
								{
									issue = new X_T_ProductionDataFishIssue(Env.getCtx(), 0, get_TrxName());
									issue.setT_ProductionDataFish_ID(tempp_ID);
									issue.setM_Product_ID(issueProduct_id);
									issue.setDescription("FishDailyProductionDataEntry");
									issue.setName("FishDailyProductionDataEntry");
									issue.setConsumedQty(qty);
									issue.setAD_Org_ID(loc.getAD_Org_ID());
									issue.setM_Locator_ID(loc_ID);
									issue.setM_LocatorTo_ID(M_Locator_ID);
									issue.setProcessed(true);
									issue.setDateTrx(DateTrx);
									issue.setApproved_Date(DateTrx);

									issue.setMortalityQty(Env.ZERO);
									/*
									 * if(mortalityqty.compareTo(Env.ZERO) == 1 && !ismortalitysaved) {
									 * issue.setMortalityQty(mortalityqty); ismortalitysaved = true; }
									 */

									if (!issue.save()) {
										isCommit = false;
									}
								}

								BigDecimal remqty = qty;

								BigDecimal movqty = Env.ZERO;
								Boolean isEnter = true;
								MProduct issProduct = new MProduct(Env.getCtx(), issueProduct_id, get_TrxName());
								
								
								if(issueProduct_id  == 1048242 && loc_ID == 1002900) {
									System.out.println(" issueProduct_id  == 1048242 && loc_ID == 1002900 ");
								}
								
								ArrayList attributeset = product_AttributeIns_ID(issueProduct_id, loc_ID);
								if (attributeset.size() < 1) {
									isCommit = false;
									info = info + "AttributesetInstance Inventory Not avilable. Product: "
											+ issProduct.getValue() + "-" + issProduct.getName();
								}
								for (int j = 0; (j < attributeset.size()) && (isEnter == true); j++) {
									Vector attribute_set = (Vector) attributeset.get(j);
									BigDecimal lineqty = (BigDecimal) attribute_set.get(1);
									int M_AttributeSetInstance_ID = (Integer) attribute_set.get(0);

									/*
									 * 23 mar 2025 ayesha same product inventory issue
									 */
									BigDecimal reservedQty = Env.ZERO;
									BigDecimal rQty = Env.ZERO;
									int rloc_ID = 0;
									int rattributeID = 0;
									int rproductID = 0;
									for (int l = 0; (l < reservedset.size()) && (isEnter == true)
											&& isCommit == true; l++) {
										Vector reservedLine = (Vector) reservedset.get(l);
										rloc_ID = (Integer) reservedLine.get(0);
										rattributeID = (Integer) reservedLine.get(1);
										rQty = (BigDecimal) reservedLine.get(2);
										rproductID = (Integer) reservedLine.get(3);

										if (issueProduct_id == rproductID && M_AttributeSetInstance_ID == rattributeID
												&& rloc_ID == loc_ID) {
											reservedQty = reservedQty.add(rQty);
										}

									}

									if (reservedQty.compareTo(Env.ZERO) == 1) {
										lineqty = lineqty.subtract(reservedQty); //10may2026 reserve in same loc added //@02jun2025@ as mstorage updated on isuue 
									}
									if (lineqty.compareTo(Env.ZERO) <= 0) {
										continue;
									}
									// end

									if (remqty.compareTo(lineqty) == 1) {
										isEnter = true;
										movqty = lineqty;
										remqty = remqty.subtract(lineqty);
										Vector line1 = new Vector();
										line1.add(issueProduct_id);
										line1.add(movqty);
										line1.add(M_AttributeSetInstance_ID);
										line1.add(loc_ID);
										line1.add(issue.get_ID());

										MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),
												AD_Client_ID);
										MAcctSchema as = acctschemas[0];
										String costingMethod = issProduct.getCostingMethod(as);
										if (costingMethod == null) {

											FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
													+ issProduct.getValue() + "-" + issProduct.getName());
											isEntered = false;
											return;
										}
										if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)) {
											issueshedOther.add(line1);// continue; // avg issue product sholud be
																		// Internal Use
																		// as Factory OH
										} else {
											// consumeData.add(line1);
											// ========filter loc wise
											if (issuelistProduct_LocWise.containsKey(loc_ID)) {
												ArrayList ilist = (ArrayList) issuelistProduct_LocWise.get(loc_ID);
												ilist.add(line1);
												issuelistProduct_LocWise.put(loc_ID, ilist);

											} else {
												ArrayList ilist = new ArrayList();
												ilist.add(line1);
												issuelistProduct_LocWise.put(loc_ID, ilist);
											}
										}

									} //
									else {
										isEnter = false;
										movqty = remqty;
										remqty = Env.ZERO;
										Vector line1 = new Vector();
										line1.add(issueProduct_id);
										line1.add(movqty);
										line1.add(M_AttributeSetInstance_ID);
										line1.add(loc_ID);
										line1.add(issue.get_ID());

										MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),
												AD_Client_ID);
										MAcctSchema as = acctschemas[0];
										String costingMethod = issProduct.getCostingMethod(as);
										if (costingMethod == null) {

											FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
													+ issProduct.getValue() + "-" + issProduct.getName());
											isEntered = false;
											return;
										}
										if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)) {
											issueshedOther.add(line1);// continue; // avg issue product sholud be
																		// Internal Use
																		// as Factory OH
										} else {
											// consumeData.add(line1);
											// ========filter loc wise
											if (issuelistProduct_LocWise.containsKey(loc_ID)) {
												ArrayList ilist = (ArrayList) issuelistProduct_LocWise.get(loc_ID);
												ilist.add(line1);
												issuelistProduct_LocWise.put(loc_ID, ilist);

											} else {
												ArrayList ilist = new ArrayList();
												ilist.add(line1);
												issuelistProduct_LocWise.put(loc_ID, ilist);
											}
										}
									} //

									/*
									 * 23 mar 2025 ayesha
									 */
									Vector<Object> line_r = new Vector<Object>();

									line_r.add(loc_ID); //0
									line_r.add(M_AttributeSetInstance_ID); //1
									line_r.add(movqty);
									line_r.add(issueProduct_id);

									//System.out.println("order Product----------------------" + line_r);
									reservedset.add(line_r);
									// end
								}
								if (remqty.signum() != 0) {
									isCommit = false;
									info = info + "Inventory Not avilable. Shortage Qty: " + remqty + " <br>Product: "
											+ issProduct.getValue() + "-" + issProduct.getName() + "; Location "
											+ loc.getValue();
								}
							}
						} // if (issuelistProduct.containsKey(key) && isCommit) {

						if (mortality_issue_ID > 0 && isCommit) // exists (update)
						{
							X_T_ProductionDataFishIssue issue = new X_T_ProductionDataFishIssue(Env.getCtx(),
									mortality_issue_ID, get_TrxName());
							issue.setProcessed(true);
							issue.setApproved_Date(DateTrx);
							issue.setMortalityQty(Env.ZERO);
							issue.setM_LocatorTo_ID(M_Locator_ID);
							if (mortalityqty.compareTo(Env.ZERO) == 1 && !ismortalitysaved) {
								issue.setMortalityQty(mortalityqty);
								ismortalitysaved = true;
							}

							if (!issue.save()) {
								isCommit = false;
							}
						}

						// =============consume
						PP_Order_ID = 0;
						PP_Order_ID = Production.getPP_Order_ID();
						if (PP_Order_ID <= 0) {
							isCommit = false;
							info = " Manufacturing Order not created";
						} else {
							// =========issue loc wise
							Iterator hmIterator = issuelistProduct_LocWise.entrySet().iterator();
							while (hmIterator.hasNext() && isCommit) {
								Map.Entry mapElement = (Map.Entry) hmIterator.next();
								int loc_ID = (Integer) mapElement.getKey();

								ArrayList consumeList = (ArrayList) mapElement.getValue();

								//System.out.println("conList: \n" + consumeList);

								if (isCommit) {
									MPPOrder order = new MPPOrder(Env.getCtx(), PP_Order_ID, get_TrxName());
									isCommit = crt.saveIssue2(get_TrxName(), order, 0, loc_ID, ad_warehouse_id,
											Env.ZERO, DateTrx, consumeList, 0);

									if (isCommit == false) {
										info = info + "Product not issued";
									}
								}
							}
						}

					} // if (isSelectionSelected(m_selectionList.get(i)) && isCommit) {
				} // for (int i = 0; i < m_selectionList.size() && isCommit; i++)//

				// internal user for others product
				MInventory mInventory = null;
				if (isCommit == true && issueshedOther.size() > 0) {
					mInventory = new MInventory(Env.getCtx(), 0, get_TrxName());
					mInventory.setAD_Org_ID(AD_Org_ID);
					mInventory.setM_Warehouse_ID(ad_warehouse_id);
					mInventory.setMovementDate(DateTrx);
					mInventory.setC_DocType_ID(C_DocType_ID);
					// mInventory.setDocAction(mInventory.DOCACTION_Complete);
					mInventory.setIsApproved(true);
					mInventory.setDescription(
							"System Generate Auto Shed Other Expense for MFG.PP_Order_ID:" + PP_Order_ID);
					mInventory.setProcessed(false);
					boolean isSaveSO = mInventory.save();
					int mInventory_ID = mInventory.get_ID();

					if (!isSaveSO) {
						//System.out.println("Internal Use not saved");
						isCommit = false;
						info = info + "Internal Use not saved";
					} else {
						mInventory_ID = mInventory.get_ID();
						info = info + "<br>Internal Use DocumentNo: " + mInventory.getDocumentNo();
					}

					int LineNo = 10;
					int createdLine = 0;
					if (isCommit) {

						for (int i = 0; i < issueshedOther.size() && isCommit; i++) {
							Vector internaluse_ProductLine = (Vector) issueshedOther.get(i);
							MInventoryLineExt mInventoryLine = null;
							mInventoryLine = new MInventoryLineExt(mInventory);
							mInventoryLine.setM_Inventory_ID(mInventory_ID);
							mInventoryLine.setInventoryType("C");
							mInventoryLine.setAD_Org_ID(AD_Org_ID);
							int Prduct_ID = (int) (internaluse_ProductLine.get(0));
							mInventoryLine.setM_Product_ID(Prduct_ID);
							int m_AttributeSetInstance_ID = (int) (internaluse_ProductLine.get(2));
							mInventoryLine.setM_AttributeSetInstance_ID(m_AttributeSetInstance_ID);
							BigDecimal issueqty = (BigDecimal) (internaluse_ProductLine.get(1));
							mInventoryLine.setQtyInternalUse(issueqty);
							mInventoryLine.setLine(LineNo);
							int loc_ID = (int) (internaluse_ProductLine.get(3));
							mInventoryLine.setM_Locator_ID(loc_ID);
							mInventoryLine.setAD_Org_ID(AD_Org_ID);
							mInventoryLine.setC_Charge_ID(C_Charge_ID);
							//
							String descrip = "";
							mInventoryLine.setDescription(descrip);

							mInventoryLine.setProcessed(false);
							boolean isSave_mInventoryLine = mInventoryLine.save();
							if (!isSave_mInventoryLine) {
								isCommit = false;
								info = info + "\n<font color=red size=3>Error : Internaluse :"
										+ mInventory.getDocumentNo() + "(Line Not Saved) Not Completed.\n" + ""
										+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
										+ "\n Please Contact System Admin\n";
							} else {
								LineNo += 10;
								createdLine += 1;

								int tIssue_ID = (int) (internaluse_ProductLine.get(4));
								X_T_ProductionDataFishIssue issue = new X_T_ProductionDataFishIssue(Env.getCtx(),
										tIssue_ID, get_TrxName());

								issue.setM_InventoryLine_ID(mInventoryLine.get_ID());
								if (!issue.save()) {
									isCommit = false;
									info = info + "\n<font color=red size=3>Error : Internaluse ref :"
											+ mInventory.getDocumentNo() + "(Line Not Saved) Not Completed.\n" + ""
											+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
											+ "\n Please Contact System Admin\n";
								}
							}

							if (!isSave_mInventoryLine) {
								isCommit = false;
								info = info + "\n<font color=red size=3>Error : SalesOrder :"
										+ mInventory.getDocumentNo() + "(Line Not Saved) Not Completed.\n" + ""
										+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
										+ "\n Please Contact System Admin\n";
							}
						}
					}
					if (mInventory_ID > 0 && isCommit) {
						mInventory.setDocAction(mInventory.DOCACTION_Complete);
						boolean isProcessed = mInventory.processIt(mInventory.DOCACTION_Complete);
						boolean isSaved = mInventory.save();
						if (!isSaved) {
							isCommit = false;
							info = info + "Not saved Internal Use Document No:" + mInventory.getDocumentNo();
						}
					} else {
						isCommit = false;
						info = info + "Error";
					}
				}
				// end

				if (isCommit == true) {
					trx.commit();
					isSave = true;
					FDialog.info(m_WindowNo, form, "Data issue approved.");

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
							+ "<br><font color=red><br>Error: Production not saved . Please try again.</font>" + info;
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

	private String inventoryCheck() {

		String msg = "@OK@";

		// loc wise total
		Set entries1 = loc_prod_wise_qty_list.entrySet();
		Iterator it1 = entries1.iterator();
		while (it1.hasNext()) {
			Map.Entry entry1 = (Map.Entry) it1.next();
			String locKey = (String) entry1.getKey();

			int loc_ID = Integer.valueOf("" + locKey.split("_")[0]);
			int iusse_prod_ID = Integer.valueOf("" + locKey.split("_")[1]);
			MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);
			MProduct issueProduct = new MProduct(Env.getCtx(), iusse_prod_ID, null);
			BigDecimal cqty = (BigDecimal) entry1.getValue();

			BigDecimal Availqnty = checkqntyWithoutAttribute(iusse_prod_ID, AD_Org_ID, loc_ID,
					issueProduct);
			
			System.out.println(" prod: "+issueProduct.getValue()+" ; cqty: "+cqty+" ; loc "+loc.getValue()+";  Availqnty "+Availqnty+" ; ");
			
			if (Availqnty.compareTo(cqty) < 0) {
				msg = msg + "\nInsufficient inventory for " + issueProduct.getValue() + "_" + issueProduct.getName()
						+ " in " + loc.getValue() + ",Can not continue.";

			}
		}
		//end

		HashMap loc_product_Qty_map = new HashMap();
		
		Set entries = issuelistProduct.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			boolean isshown = false;

			ArrayList issueproductList = (ArrayList) entry.getValue();
			for (int m = 0; m < issueproductList.size(); m++) {

				Vector productLine = (Vector) issueproductList.get(m);
				int xid = Integer.valueOf(productLine.get(1) + "").intValue();
				// BigDecimal qty = (BigDecimal) productLine.get(2);
				WNumberEditor qtybox = (WNumberEditor) productLine.get(2);
				BigDecimal qty = (BigDecimal) qtybox.getValue();

				int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue();
				MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);
				MProduct issueProduct = new MProduct(Env.getCtx(), xid, null); // issue

				BigDecimal Availqnty = checkqntyWithoutAttribute(xid, AD_Org_ID, loc_ID, issueProduct);

				if (Availqnty.compareTo(qty) < 0) {
					msg = msg + "\nInsufficient inventory for " + issueProduct.getValue() + "_" + issueProduct.getName()
							+ " in " + loc.getValue() + ",Can not continue.";

				}
				
				//
				String key = xid+"_"+loc_ID;
				if(loc_product_Qty_map.containsKey(key)) {
					BigDecimal exist_qty = (BigDecimal) loc_product_Qty_map.get(key);
					exist_qty = exist_qty.add(qty);
					loc_product_Qty_map.put(key, exist_qty);
				}else {
  					loc_product_Qty_map.put(key, qty);
				}				
			}
		}
		
		//
		entries = loc_product_Qty_map.entrySet();
		it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			
			String key = ""+entry.getKey();
			int product_ID = Integer.valueOf(key.split("_")[0]).intValue();
			int loc_ID = Integer.valueOf(key.split("_")[1]).intValue();
			
			BigDecimal qty = (BigDecimal) entry.getValue();
			
			MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);
			MProduct issueProduct = new MProduct(Env.getCtx(), product_ID, null); // issue
			BigDecimal Availqnty = checkqntyWithoutAttribute(product_ID, AD_Org_ID, loc_ID, issueProduct);
			if (Availqnty.compareTo(qty) < 0) {
				msg = msg + "\nInsufficient inventory for " + issueProduct.getValue() + "_" + issueProduct.getName()
						+ " in " + loc.getValue() + ",Can not continue.";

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
			// && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)
			) {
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
			// Label day = (Label) m_dayList.get(i);
			Textbox mortality = (Textbox) mortalityList.get(i);
			Button addButton1 = (Button) StatButtonList.get(i);
			Button addButton2 = (Button) issueButtonList.get(i);
			String value = ValueList.get(i);
			// String Flockinfo = FlockNoList.get(i) + ""; // get the flockNo for select
			// object

			Textbox sqty = (Textbox) saleQtyList.get(i);
			Textbox mqty = (Textbox) meatQtyList.get(i);
			// Textbox sprice = (Textbox) salePriceList.get(i);

			if (selected) {
				// m_selectionList1.add(source);
				mortality.setEnabled(true);
				addButton1.setEnabled(true);
				addButton2.setEnabled(true);

				sqty.setEnabled(selected);
				mqty.setEnabled(selected);
				// sprice.setEnabled(selected);

				/*
				 * if (!SelectFlock.contains(Flockinfo)) { SelectFlock.add(Flockinfo); // insert
				 * selected flock }
				 */
			} else {
				mortality.setValue("0");
				mortality.setEnabled(false);
				addButton1.setEnabled(false);
				addButton2.setEnabled(false);

				sqty.setValue("0");
				sqty.setEnabled(selected);
				mqty.setValue("0");
				mqty.setEnabled(selected);
				// sprice.setValue("0");
				// sprice.setEnabled(selected);

				/*
				 * if (m_selectionList1.contains(source)){ m_selectionList1.remove(source); }
				 */
				/*
				 * if (SelectFlock.contains(Flockinfo)) { SelectFlock.remove(Flockinfo); //
				 * remove notSelected flock }
				 */
			}

		}

		// delete the extra product

		if (deleteMap.containsKey(source)) {

			Vector info = (Vector) deleteMap.get(source);
			int delete_check_loc = (Integer) info.get(1);

			int temp_ID = (Integer) info.get(0);
			int main_prod_ID = (Integer) info.get(3);
			String key = temp_ID + "_" + main_prod_ID;

			ArrayList issuelist = (ArrayList) issuelistProduct.get(key);
			Vector line = (Vector) issuelist.get(delete_check_loc);

			try {
				FDialog.ask(m_WindowNo, form, " Do you want to Delete ?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {

						if (result) {
							issuelist.remove(delete_check_loc);
							issuelistProduct.put(key, issuelist);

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

		String sql = "" + " SELECT M_Locator_ID,Value " + "	FROM  M_Locator  " + " WHERE  M_Warehouse_ID=" + wareHouseId
				+ ""
				+ " AND isActive='Y'  and ( value like '%Grading%' or value like '%Conditioning%' or value like '%CarpHatchery%' or value like '%Pond%' or value like '%Circular%' or value like '%Rectangular%' )    and isintransit ='N' " // or
																																					// value
																																					// like
																																					// '%Incubation%'
				+ " and M_Locator_ID in " + " (" + " select coalesce(issue.M_LocatorTo_ID,issue.M_Locator_ID) "
				+ "  FROM " + "            T_ProductionDataFishIssue issue " + "        WHERE "
				+ "            issue.name LIKE 'FishDailyProductionDataEntry' "
				+ "            AND issue.Processed = 'N' " + "            AND issue.isactive = 'Y' "
				+ " and exists (select 1 from t_productiondatafish tp where tp.t_productiondatafish_id = issue.t_productiondatafish_id and tp.isclosed ='N' ) " // @05feb2025@
				+ " )" + " order by length(value),value ";// +" and istransit ='N' ";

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
		} finally {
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
		temporaryProductionID.clear();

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
						+ "			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category "
						// + " WHERE name IN( 'Bird','ParentBird') "
						+ "  WHERE name IN( 'Fish Parent' ,'Fish Commercial') " + "and ad_client_id = " + AD_Client_ID
						+ "		" + "	UNION "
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

				/*
				 * Integer day = Integer.valueOf(value.substring(3, 6)); String substring =
				 * value.substring(3, 6); if (day >= 999) { continue; }
				 */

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
				line.add(0);
				line.add(0);
				data.add(line);

				int productId = rs.getInt(1);
				String attributesetInstanceFromId = rs.getString(6);
				productIDList.add("" + productId);
				attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);

				temporaryProductionID.add(0);

				boolean isEggProduct = isEggProduct(rs.getString(2));
				if (isEggProduct) {
					eggProductIDList.add("" + productId + "#" + attributesetInstanceFromId + "#" + rs.getString(8));
				}
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// System.out.println("data::"+data);
		return data;
	}

	public ArrayList getExistingMO(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		tempproductionID = "";
		sql = new StringBuffer("");
		sql.append(
				// 22 July 10
				"SELECT" + " s.M_Product_ID,  p.Value as pcode, p.Name as pname," + // 1.2.3
						" round( s.ConsumedQty ,0) AS avlQty , " + // 4
						" round( s.ConsumedQty ,0) as qtyonhand, " + // 5
						" s.M_AttributeSetInstance_ID, (select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id) as description"
						+ // 6,7
						",split_part((select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id),'_',1) as flock"
						+ ", s.t_productiondata_ID " + // 8
						" FROM t_productiondata s" + " join PP_order pp on(pp.PP_order_ID = s.PP_Order_ID)"
						+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" + " WHERE " + " s.AD_Org_ID="
						+ AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID + " "
						+ " AND p.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "
						+ "			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category "
						// + " WHERE name IN( 'Bird','ParentBird') "
						+ "  WHERE name IN( 'Fish Parent' ,'Fish Commercial') " + "and ad_client_id = " + AD_Client_ID
						+ "		" + "	UNION "
						+ "			SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
						+ "			FROM included_m_product_category pcr, m_product_category pc "
						+ "			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
						+ "		SELECT m_product_category_id " + "		FROM included_m_product_category))::numeric[]) "
						+ " AND s.AD_Client_ID=" + AD_Client_ID + " and s.description like 'FishDailyProductionEntry' "
						+ "  and s.isProcessed ='N' and pp.docstatus in ('CO') ");

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				String value = rs.getString(2);

				/*
				 * Integer day = Integer.valueOf(value.substring(3, 6)); String substring =
				 * value.substring(3, 6); if (day >= 999) { continue; }
				 */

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
				line.add(0);
				line.add(rs.getInt(9)); // 7
				data.add(line);

				int productId = rs.getInt(1);
				String attributesetInstanceFromId = rs.getString(6);
				productIDList.add("" + productId);
				attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);
				if (tempproductionID != null && tempproductionID.length() > 1) {
					tempproductionID = tempproductionID + "," + rs.getInt(9);
				} else {
					tempproductionID = tempproductionID + rs.getInt(9);
				}
				boolean isEggProduct = isEggProduct(rs.getString(2));
				if (isEggProduct) {
					eggProductIDList.add("" + productId + "#" + attributesetInstanceFromId + "#" + rs.getString(8));
				}
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// System.out.println("data::"+data);
		return data;
	}

	public ArrayList getExistingMOUnprocessed(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		tempproductionID = "";
		sql = new StringBuffer("");
		sql.append(
				// 22 July 10
				"SELECT" + " issue.M_Product_ID,  p.Value as pcode, p.Name as pname," // 1.2.3
						+ " round( coalesce(sum(issue.ConsumedQty),0)+coalesce(sum(issue.movementqty),0)"
						// + "-coalesce(sum(issue.MortalityQty)"
						+ "  - coalesce((select coalesce(sum(issue2.MortalityQty),0) from t_productiondatafishissue issue2 "
						+ "    where issue2.T_ProductionDataFish_ID = s.T_ProductionDataFish_ID "
						+ "    and (issue2.Reference_M_Product_ID =issue.M_Product_ID or issue2.M_Product_ID =issue.M_Product_ID ) "
						+ "   and issue2.M_Locator_ID =   " + M_Locator_ID + "     and issue2.Processed ='Y' "
						+ "   ),0)" + ",0) AS avlQty , " // 4
						+ " s.T_ProductionDataFish_ID , issue.M_Locator_ID, s.batch " // 5,6,7
						+ " , string_agg(issue.hapano,' | ' )  " // 8 hapano
						+ "  , coalesce((select coalesce(sum(issue2.MortalityQty),0) from t_productiondatafishissue issue2 "
						+ "    where issue2.T_ProductionDataFish_ID = s.T_ProductionDataFish_ID "
						+ "    and issue2.Reference_M_Product_ID =issue.M_Product_ID  "
						+ "   and issue2.M_Locator_ID =   " + M_Locator_ID + "     and issue2.Processed ='N' "
						+ "   ),0) mortalityQty   " // 9
						+ " FROM T_ProductionDataFish s"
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
						+ " and issue.M_locator_ID = " + M_Locator_ID + " "
						+ " and issue.processed='Y' and issue.isactive='Y' " + " and s.PP_Order_ID > 0"
						+ " group by s.batch,issue.M_product_ID,p.Value ,p.Name,s.T_ProductionDataFish_ID, issue.M_Locator_ID  "
						+ " 	having coalesce(sum(issue.ConsumedQty),0)+coalesce(sum(issue.movementqty),0)"
						// + "-coalesce(sum(issue.MortalityQty),0)"
						+ "  - coalesce((select coalesce(sum(issue2.MortalityQty),0) from t_productiondatafishissue issue2 "
						+ "    where issue2.T_ProductionDataFish_ID = s.T_ProductionDataFish_ID "
						+ "    and (issue2.Reference_M_Product_ID =issue.M_Product_ID or issue2.M_Product_ID =issue.M_Product_ID ) "
						+ "   and issue2.M_Locator_ID =   " + M_Locator_ID + "     and issue2.Processed ='Y' "
						+ "   ),0)" + " >0 " + " order by s.T_ProductionDataFish_ID" + " ");

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				String value = rs.getString(2);

				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getBigDecimal(4)); // 2-Qty available
				line.add(rs.getInt(5)); // 3 T_ProductionDataFish_ID
				line.add(rs.getString(7)); // 4 batch
				line.add(rs.getString(8)); // 5 hapano
				line.add(rs.getBigDecimal(9)); // 6 mortalityqty

				data.add(line);

				if (tempproductionID.length() > 1) {
					tempproductionID = tempproductionID + " , " + rs.getInt(5);
				} else {
					tempproductionID = "" + rs.getInt(5);
				}
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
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
		nextdate = null;
		// String sql = " select max(t_date)+1 from t_productiondata "
		String sql = "";
		// get all rows from transaction table
		sql = " select max(LastProductionDate) as MovDate , max(LastProductionDate)+1 from T_LastProductionDate  "
				+ " where  AD_Client_ID=" + AD_Client_ID + " AND M_Locator_ID=" + M_Locator_ID + " AND Flock='" + flock
				+ "'";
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
		} finally {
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
				+ " m_transaction  where  AD_Client_ID=" + AD_Client_ID + " AND M_Locator_ID=" + M_Locator_ID
				+ " AND M_Product_ID=" + productId + " AND m_attributesetinstance_id =" + m_attribtesetinstance_id
				+ " AND  movementqty >0 " + " group by m_product_id ,m_attributesetinstance_id";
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
		} finally {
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

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getbatchNo(int ad_org_ID, int m_loc_ID, int wh_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT distinct td.PP_Order_ID,td.batch " + " FROM  T_ProductionDataFish td"
				+ " join M_locator loc on( td.M_Locator_ID = loc.M_Locator_ID) " + "	WHERE  td.ad_org_ID="
				+ ad_org_ID + " and loc.m_warehouse_ID=" + wh_ID
				// + " and m_locator_ID = "+m_loc_ID
				+ " and td.isclosed='N' and td.processed='N' ";

		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	private Label TotalvatField = new Label();
	private Label TotaltvatField = new Label();
	private Label TotalDrField = new Label();
	private Label TotalCrField = new Label();
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;
	private Label TotaldiscField = new Label();

	private void addtotalpanel() {
		// grpTotal.setVisible(false);
		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		Label t = new Label();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 13);
		// TotalRow.appendCellChild(TotalDrField.rightAlign(), 2);
		/// TotalRow.appendCellChild(TotalCrField.rightAlign(), 2);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);
		// TotalRow.appendCellChild(TotalvatField.rightAlign(), 2);
		// TotalRow.appendCellChild(t.rightAlign(), 2);
		// TotalRow.appendCellChild(TotaldiscField.rightAlign(), 2);
		// TotalRow.appendCellChild(TotaltvatField.rightAlign(), 2);

		TotalField.setStyle("font-weight: bold");
		TotalvatField.setStyle("font-weight:bold;");
		TotaltvatField.setStyle("font-weight:bold;");
		TotaldiscField.setStyle("font-weight:bold;");
	}

	private void updateQty() {
		BigDecimal totalConQty = Env.ZERO;
		for (int i = 0; i < m_selectionList.size(); i++) {

			if (isSelectionSelected(m_selectionList.get(i))) {

				/*
				 * Textbox harvestQtyf = (Textbox) harvestQtyList.get(i); BigDecimal harvestQty
				 * = new BigDecimal(harvestQtyf.getValue());
				 * totalConQty=totalConQty.add(harvestQty);
				 */
			}
		}
		TotalField.setValue("" + totalConQty);
	}

	private boolean checkPreviousEntry(int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id, String batchno,
			int order_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean processedEntry = false;

		String sql = "select 1 " + " from T_ProductionDataFish t  " + " where "// t.m_warehouse_id
				+ " t.ad_client_id= " + AD_Client_ID + " and t.AD_Org_ID= " + AD_Org_ID + "  and t.batch ='" + batchno
				+ "' and t.PP_Order_ID = " + order_ID
				// + " and t.m_locator_id= "+ M_Locator_ID
				+ " and isclosed='N' "
				// + " and t.description ='FishBatchInitialization'
				+ " and t.T_ProductionDataFish_ID in  " + " ("
				+ " select T_ProductionDataFish_ID from T_ProductionDataFishIssue where "
				+ " name like 'FishDailyProductionDataEntry' and Processed= 'N' " + " and isactive ='Y' " // and
																											// M_Locator_ID=
																											// "+M_Locator_ID
				+ ") " + "";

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

	private void divideFullbatchData(ArrayList dataList) {
		//
		// issue list
		for (int i = 0; i < dataList.size(); i++) {
			Vector productLine = (Vector) dataList.get(i);
			int issueProduct_ID = Integer.valueOf(productLine.get(1) + "").intValue();
			WNumberEditor qtybox = (WNumberEditor) productLine.get(2);
			BigDecimal qty = (BigDecimal) qtybox.getValue();
			int temp_ID = Integer.valueOf(productLine.get(5) + "").intValue();
			int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue();

			if (temp_ID <= 0 && fullBatchQty.compareTo(Env.ZERO) > 0) {
				// divide for batch & product
				for (int loc = 0; loc < m_selectionList.size(); loc++)//
				{
					if (isSelectionSelected(m_selectionList.get(loc))) {
						int Product_id = m_productList.get(loc);
						MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
						int tempp_ID = (Integer) temporaryProductionID.get(loc);

						Label m_qty = (Label) m_qtyList.get(loc);
						BigDecimal avlQty = new BigDecimal(m_qty.getValue());

						String key = tempp_ID + "_" + Product_id;

						BigDecimal calc_issueqty = ((qty.divide(fullBatchQty, 10, BigDecimal.ROUND_DOWN))
								.multiply(avlQty)).setScale(5, BigDecimal.ROUND_HALF_UP);

						WNumberEditor prodissueQtyBox = new WNumberEditor();
						Checkbox dl = new Checkbox();
						prodissueQtyBox.setValue(calc_issueqty);

						Vector<Object> line = new Vector<Object>();
						line.add(Product_id); // finished product 0
						line.add(issueProduct_ID); // issue product 1
						line.add(prodissueQtyBox); // 2
						line.add(dl); // 3
						line.add(loc_ID); // 4
						line.add(tempp_ID); // 5
						line.add(0); // 6

						if (issuelistProduct.containsKey(key)) {
							ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);

							boolean isexists = false;
							for (int k = 0; k < extraProductList.size(); k++) {
								Vector productLine1 = (Vector) extraProductList.get(k);
								int M_Product_ID = Integer.valueOf(productLine1.get(1) + "").intValue();
								int existloc_ID = Integer.valueOf(productLine1.get(4) + "").intValue();
								if (issueProduct_ID == M_Product_ID && existloc_ID == loc_ID) {
									WNumberEditor issueqtybox = (WNumberEditor) productLine1.get(2);
									issueqtybox.setValue("" + ((BigDecimal) issueqtybox.getValue()).add(calc_issueqty));
									productLine1.set(2, issueqtybox);
									isexists = true;
									break;
								}
							}

							if (!isexists) {
								extraProductList.add(line);
								issuelistProduct.put(key, extraProductList);
							}
						} else {
							ArrayList extraProductList = new ArrayList();
							extraProductList.add(line);
							issuelistProduct.put(key, extraProductList);
						}
					}
				}
			}
		}
	}

	private void executeExtraQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID) {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "select "
				+ "  pi.reference_m_product_id ,pi.m_product_ID, pi.consumedqty , pi.m_locator_ID, pi.t_productiondatafish_ID,pi.t_productiondatafishissue_ID "
				+ "  , pi.datetrx " + " from t_productiondatafishissue pi "
				+ " join t_productiondatafish t on(pi.t_productiondatafish_ID = t.t_productiondatafish_ID) "
				+ " join m_product m on   ( t.m_product_id= m.m_product_id) " + "  where  pi.isActive='Y' "
				+ " and   pi.name like 'FishDailyProductionDataEntry' " + " and t.Processed='N' "
				+ " and pi.Processed='N'  " + " and t.ad_client_id= " + AD_Client_ID
				// + " and t.m_locator_id= " + m_Locator_ID
				+ " and t.T_ProductionDataFish_ID in " + " (  " + tempproductionID + " )"
				+ " order by  t.t_productiondatafish_ID , pi.t_productiondatafishissue_ID";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {

				int m_M_Product_ID = rs.getInt(1);
				int selectm_M_Product_ID = rs.getInt(2);
				WNumberEditor prodissueQtyBox = new WNumberEditor();
				prodissueQtyBox.setValue("" + rs.getBigDecimal(3));
				int loc_ID = rs.getInt(4);
				int temp_ID = rs.getInt(5);
				int tempissue_ID = rs.getInt(6);
				Checkbox dl = new Checkbox();

				Vector<Object> line = new Vector<Object>();
				line.add(m_M_Product_ID); // finished product 0
				line.add(selectm_M_Product_ID); // issue product 1
				line.add(prodissueQtyBox); // 2
				line.add(dl); // 3
				line.add(loc_ID); // 4
				line.add(temp_ID); // 5
				line.add(tempissue_ID); // 6

				String key = temp_ID + "_" + m_M_Product_ID;

				if (issuelistProduct.containsKey(key)) {
					ArrayList list = (ArrayList) issuelistProduct.get(key);
					list.add(line);
					issuelistProduct.put(key, list);

				} else {

					ArrayList list = new ArrayList();
					list.add(line);
					issuelistProduct.put(key, list);
				}
				// ==================
				dateField.setValue(rs.getTimestamp(7));
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private ArrayList product_AttributeIns_ID(int m_pro_ID, int M_locator_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		String extQ = "";
		MProduct issueProduct = new MProduct(Env.getCtx(), m_pro_ID, null);
		if (issueProduct.getM_AttributeSet_ID() > 0) {
			extQ = extQ + " and s.M_AttributeSetInstance_ID > 0 ";
		}
		
		sql = new StringBuffer("");
		sql.append("SELECT s.M_AttributeSetInstance_ID, " + " coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  "
				+ " FROM  M_StorageOnHand s"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE s.AD_Org_ID= " + AD_Org_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID + " and s.M_locator_ID = " + M_locator_ID + " " + " and s.qtyonhand > 0 "+extQ
				+ " group by s.M_AttributeSetInstance_ID,asi.guaranteedate " + " order by asi.guaranteedate");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Boolean conf = false;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(2).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(1)); //M_AttributeSetInstance_ID
					line.add(rs.getBigDecimal(2)); //qtyonhand
					data.add(line);
				}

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

	private int getInternalUseDocType() {
		int doctype_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT C_DocType_ID from C_DocType where docbasetype='MMI' and docsubtypeinv='IU' "
				+ " and ad_client_id =" + AD_Client_ID);
		log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				doctype_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp" + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return doctype_ID;
	}

	private int getChatgeID() {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		int C_Charge_ID = 0;

		sql = new StringBuffer("");
		sql.append("select C_Charge_id from C_charge where Ad_client_id=" + AD_Client_ID
				+ " AND Isactive='Y'  ANd  Name='Production Expenses Other'" + "");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Boolean conf = false;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Charge_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return C_Charge_ID;

	}

	private void Void() {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = "select " + "  pi.t_productiondatafishissue_ID " + " from t_productiondatafishissue pi "
				+ " join t_productiondatafish t on(pi.t_productiondatafish_ID = t.t_productiondatafish_ID) "
				+ " join m_product m on   ( t.m_product_id= m.m_product_id) " + "  where  pi.isActive='Y' "
				+ " and   pi.name like 'FishDailyProductionDataEntry' " + " and t.Processed='N' "
				+ " and pi.Processed='N'  " + " and t.ad_client_id= " + AD_Client_ID
				// + " and t.m_locator_id= " + M_Locator_ID
				+ " and t.t_productiondatafish_ID in (" + tempproductionID + ")"
				+ " order by  t.t_productiondatafish_ID , pi.t_productiondatafishissue_ID";

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				DB.executeUpdateEx(
						"DELETE from t_productiondatafishissue WHERE t_productiondatafishissue_ID=" + rs.getInt(1),
						null);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	/*
	 * cost checking 13feb2025
	 */
	public BigDecimal getCurrentcost(MProduct mp, String trxName) {
		//
		int M_CostElement_ID = DB.getSQLValue(trxName,
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ mp.getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			FDialog.error(m_WindowNo, form, "Error", "Cost Element 'Material' Not Found");
			throw new AdempiereException(Msg.getMsg(trxName, "Cost Element Material Not Found"));
		}
		BigDecimal cost = Env.ZERO;
		String sql = "select coalesce((currentcostprice+currentcostpricell),0) from M_cost" + " where  ad_client_id = "
				+ mp.getAD_Client_ID() + " and ad_org_id=" + AD_Org_ID + " and m_product_id= " + mp.getM_Product_ID()
				+ " and M_CostElement_ID=" + M_CostElement_ID;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}
}