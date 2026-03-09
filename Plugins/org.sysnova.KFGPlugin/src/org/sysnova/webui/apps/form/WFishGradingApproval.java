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
import java.util.StringTokenizer;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Properties;
import java.util.Vector;
import java.util.Map.Entry;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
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
import org.adempiere.webui.window.WPAttributeDialog1;
import org.compiere.apps.form.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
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
import org.compiere.model.X_T_ProductionDataFish;
import org.compiere.model.X_T_ProductionDataFishIssue;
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
 * @Ayesha 29 may 22
 * This WFishDailyProductionDataEntry is for Fish Daily ProductionData Entry Std Cost

 */

public class WFishGradingApproval extends DailyProductionDataEntry
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFishGradingApproval.class);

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
	// private ArrayList salePriceList = new ArrayList();
	/** List of all quantities */
	private ArrayList nextProductList = new ArrayList();

	/** List of all quantities */
	//////////////////////////////////////////////////////////

	boolean isMO = false;
	private ArrayList<Integer> producedproductList = new ArrayList<Integer>();
	private ArrayList<Integer> temporaryProductionID = new ArrayList<Integer>();
	//////////////////////////////////////////////////////////
	String  batchNO= "";
	private Label batchnoLabel = new Label("Batch No");
	private Textbox batchnofield = new Textbox();
	private ArrayList harvestQtyList = new ArrayList();
	//////////////////////////////////////////////////////////
	private ArrayList<Integer> issueIDList = new ArrayList<Integer>();
	//////////////////////////////////////////////////////////
	private Label existingbatchnoLabel = new Label("Existing Batch");
	private Listbox existingbatchnoField = new Listbox();
	int old_t_productiondata_ID = 0;
	String newbatchNo="";
	boolean isexistsamebatchinotherLoc=false;
	boolean isexistlineRefID=false;
	
	private ArrayList AQtyList = new ArrayList();
	private ArrayList BQtyList = new ArrayList();
	private ArrayList CQtyList = new ArrayList();
	
	HashMap producedMap = new HashMap();
	HashMap consumedMap = new HashMap();
	//////////////////////////////////////////////////////////


	public WFishGradingApproval() {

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
			addtotalpanel();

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
		row1.appendCellChild(locatorLabel, 1);
		// locatorField.setWidth("250px");
		ZKUpdateUtil.setHflex(locatorField, "true");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);
		
		row1.appendCellChild(batchnoLabel, 1);
		row1.appendCellChild(batchnofield, 2);
				
		batchnofield.addEventListener(Events.ON_CHANGE, this);
		
		wareHouseKeyNamePair = getexistingbatchno(""+newbatchNo);
		existingbatchnoField.setRows(1);
		existingbatchnoField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			existingbatchnoField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(existingbatchnoLabel, 1);
		// existingbatchnoField.setWidth("250px");
		row1.appendCellChild(existingbatchnoField, 2);
		ZKUpdateUtil.setHflex(existingbatchnoField, "true");
		existingbatchnoField.addEventListener(Events.ON_SELECT, this);
				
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
		row1.appendCellChild(locatorLabel, 1);
		// locatorField.setWidth("250px");
		ZKUpdateUtil.setHflex(locatorField, "true");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1.appendCellChild(batchnoLabel, 1);
		row1.appendCellChild(batchnofield, 2);
		
		batchnofield.addEventListener(Events.ON_CHANGE, this);
		
		wareHouseKeyNamePair = getexistingbatchno(""+newbatchNo);
		existingbatchnoField.setRows(1);
		existingbatchnoField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			existingbatchnoField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(existingbatchnoLabel, 1);
		// existingbatchnoField.setWidth("250px");
		row1.appendCellChild(existingbatchnoField, 2);
		ZKUpdateUtil.setHflex(existingbatchnoField, "true");
		existingbatchnoField.addEventListener(Events.ON_SELECT, this);
						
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
		row1.appendCellChild(locatorLabel, 1);
		// locatorField.setWidth("250px");
		ZKUpdateUtil.setHflex(locatorField, "true");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		row1.appendCellChild(batchnoLabel, 1);
		row1.appendCellChild(batchnofield, 2);

		batchnofield.addEventListener(Events.ON_CHANGE, this);
		
		wareHouseKeyNamePair = getexistingbatchno(""+newbatchNo);
		existingbatchnoField.setRows(1);
		existingbatchnoField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			existingbatchnoField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(existingbatchnoLabel, 1);
		// existingbatchnoField.setWidth("250px");
		row1.appendCellChild(existingbatchnoField, 2);
		ZKUpdateUtil.setHflex(existingbatchnoField, "true");
		existingbatchnoField.addEventListener(Events.ON_SELECT, this);
				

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
		harvestQtyList.clear();
		// =====================
		saleQtyList.clear();
		meatQtyList.clear();
		// salePriceList.clear();
		nextProductList.clear();
		// =====================
		existedtempProduction_ID=0;
		issueIDList.clear();
		
		AQtyList.clear();
		BQtyList.clear();
		CQtyList.clear();
		// ===========================
		// getFlock();
		grpSelectProd.setWidth("98%");
		grpSelectProd.setHeight("38%");
		grpSelectProd.setStyle("position:absolute; overflow:auto");
		// addXtraProductPanel(); //issue product
		form.appendChild(confirmPanel);
		confirmPanel.setStyle("boder: normal;position:absolute; top:90%; left: 80%;overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		grpTotal.setStyle("height:11%;overflow:auto;position:absolute;width:99%;top:67%;");
		form.appendChild(grpTotal);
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
		// xtraproductRow.appendCellChild(new Label("Batch No. and Expire Data"),3);
		xtraproductRow.appendCellChild(new Label("Delete"), 1);
		issueProductTotal.clear();
		// issuelistProduct.entrySet();
		Set entries = issuelistProduct.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			String key = (String) entry.getKey();

			String pID = key.split("_")[0];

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
				// String attribute = productLine.get(3) + "";
				if (issueProductTotal.containsKey(xid)) {
					BigDecimal qtypre = (BigDecimal) issueProductTotal.get(xid);
					qtypre = qtypre.add(qty);
					issueProductTotal.put(xid, qtypre);
				} else {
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
				// xtraproductRow.appendCellChild(new Label(attribute), 3);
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
		productionDate = null;
		currentFlock = "";

		productList.clear();
		temporaryProductionID.clear();
		issueIDList.clear();
		// =============check existing mfg
		isMO= false;
		productList = getExistingMOUnprocessed(AD_Org_ID, M_Locator_ID); //t_production  
		batchnofield.setValue("");
		if(existedtempProduction_ID > 0) {
			
			productList.clear();
			productList = getExistingMOUnprocessed2(AD_Org_ID, M_Locator_ID); //t_production with pp_order
			
			X_T_ProductionDataFish Production = new X_T_ProductionDataFish(Env.getCtx(), existedtempProduction_ID, get_TrxName());
			batchnofield.setValue(Production.getBatch());
			//batchnofield.setReadonly(true);
			
			if(Production.getPP_Order_ID()>0) {
				isMO= true;
				batchnofield.setReadonly(true);
			}
			isexistsamebatchinotherLoc=false;
			if(old_t_productiondata_ID > 0) {
				
				isexistsamebatchinotherLoc=true;
				isexistlineRefID=true;
				String[] splitString  = Production.getBatch().split("_");
				
				String batchno=""+splitString[0];
				KeyNamePair[] wareHouseKeyNamePair = getexistingbatchno(""+batchno);
				existingbatchnoField.removeAllItems();
				for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
					existingbatchnoField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
					if(  wareHouseKeyNamePair[i].getKey() > 0 
							&& old_t_productiondata_ID == wareHouseKeyNamePair[i].getKey()) {
						existingbatchnoField.setSelectedIndex(i);
						
					}
				}
				
				batchnofield.setValue(splitString[0]);
				batchnofield.setReadonly(false);
			}					
		}
		/*
		productList = getExistingMOUnprocessed(AD_Org_ID, M_Locator_ID); //unprocessed t_production
		if (productList.size() <= 0) {
			productList = getExistingMO(AD_Org_ID, M_Locator_ID); // processed t_production with PP_order CO
			if (productList.size() <= 0) {
				productList = getProductList(AD_Org_ID, M_Locator_ID); // inventory
			} else {
				isMO = true;
			}			
		} else {
			isMO = true;
		}		
		*/
		
		if (productList != null && productList.size() > 0) {

			productRow = productRows.newRow();
			productRow.setStyle(
					"background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label lbl = new Label("Select");
			lbl.setStyle("font-weight:bold");
			productRow.appendCellChild(lbl, 1);
			
			Label lblProduct = new Label("Product Code");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 2);

			lblProduct = new Label("Product Name");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 4);

			Label lblAvailableQty = new Label("Available Qty");
			lblAvailableQty.setStyle("font-weight:bold");
			productRow.appendCellChild(lblAvailableQty, 2);
		
			Label lblissue = new Label("Grading Qty");
			lblissue.setStyle("font-weight:bold");
			productRow.appendCellChild(lblissue, 2);
			
			Label lblMortality = new Label("Mortality Qty");
			lblMortality.setStyle("font-weight:bold");
			productRow.appendCellChild(lblMortality, 2);
			
			Label lblEggAQty = new Label("Produced Qty");
			lblEggAQty.setStyle("font-weight:bold; text-align: center");
			productRow.appendCellChild(lblEggAQty, 6);
			
			
			productRow = productRows.newRow();
			productRow.setStyle("background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label t = new Label("");
			t.setStyle("font-weight:bold");
			productRow.appendCellChild(t, 13);
			
			t = new Label("A");
			t.setStyle("font-weight:bold; text-align: center");
			productRow.appendCellChild(t, 2);
			
			t = new Label("B");
			t.setStyle("font-weight:bold; text-align: center");
			productRow.appendCellChild(t, 2);
			
			t = new Label("C");
			t.setStyle("font-weight:bold; text-align: center");
			productRow.appendCellChild(t, 2);
												
			
			productListPanel.setStyle("height:180px; width:100%; right:0.5%; overflow:auto");
			productListPanel.appendChild(productLayout);
			grpSelectProd.appendChild(productListPanel);
			productionDate = null;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addDisplay(productLine, Env.ZERO);

			}
			
			updateQty();
		}
	}

	private BigDecimal executeQuantityQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID, int orderID,
			int production_id, String flock, int prod_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal Qty = Env.ZERO;

		String sql = "	select COALESCE(issue.qty,0) " + "	from pp_order p "
				+ "	join T_ProductionDataFish t on(p.pp_order_id=t.pp_order_id) "
				+ "	join T_ProductionDataFishIssue issue on(issue.t_productiondata_id=t.t_productiondata_id) "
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
				+ "	from pp_order p " + "	join T_ProductionDataFish t on(p.pp_order_id=t.pp_order_id) "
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
				+ "	join T_ProductionDataFish t on(p.pp_order_id=t.pp_order_id) "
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
	String tempproductionID="";
	private void addDisplay(Vector productLine, BigDecimal Available_BirdQty) {

		String Cat = "";
		int d = Integer.valueOf(productLine.get(6) + "").intValue();
		String flock = productLine.get(5) + "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		int M_Product_ID = pp.getKey();
		Available_BirdQty = (BigDecimal) productLine.get(3);
		int m_attribtesetinstance_id = Integer.valueOf(productLine.get(4) + "").intValue();
		
		int temp_ID = Integer.valueOf(productLine.get(7) + "").intValue();
		int tempIssue_ID = Integer.valueOf(productLine.get(8) + "").intValue();
		//if(isMO) {
			temporaryProductionID.add(temp_ID);
			issueIDList.add(tempIssue_ID);
		//}

		MAttributesetinstanceList.add(m_attribtesetinstance_id);

		productRow = productRows.newRow();

		boolean selected = true;
		Checkbox cb = new Checkbox();
		cb.setSelected(true); // true
		//cb.setEnabled(true);
		cb.addActionListener(this);
		cb.addEventListener(Events.ON_CLICK, this);
		//cb.setEnabled(false);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1); // select
		
		Label labelfl = new Label(flock);
		// productRow.appendCellChild(labelfl, 1); // flock
		flList.add(labelfl);
		FlockList.add(flock);

		MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);

		String fkey = M_Product_ID + "_" + flock;

		Vector<Object> line = new Vector<Object>();
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		statlistProduct.put(fkey, line);

		Label labelprod = new Label(mproduct.getValue());
		// labelprod.setTooltiptext(mproduct.getName());
		productRow.setTooltiptext(mproduct.getName());
		productRow.appendCellChild(labelprod, 2); // product

		labelprod = new Label(mproduct.getName());
		productRow.setTooltiptext(mproduct.getName());
		productRow.appendCellChild(labelprod, 4); // product

		m_productList.add(M_Product_ID);
		ValueList.add(mproduct.getValue());

		MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), m_attribtesetinstance_id, null);
		Label t = new Label("" + attr.getDescription());
		//productRow.appendCellChild(t, 2); // product
		//productRow.appendCellChild(labelfl, 2); // flock

		Label m_qty = new Label();		
		Available_BirdQty = getAvailableQty(AD_Org_ID, M_Locator_ID, M_Product_ID, m_attribtesetinstance_id, true);// (String)productLine.get(2);		
		m_qty.setValue(Available_BirdQty + "");
		// m_qty.setWidth("20px");

		productRow.appendCellChild(m_qty, 2); // available qty
		// m_qty.setReadonly(true);
		m_qtyList.add(m_qty);
				
		BigDecimal harvestQty = (BigDecimal) productLine.get(3);
		Textbox harvestQtyf = new Textbox();
		harvestQtyf.setWidth("60px");
		harvestQtyf.addEventListener(Events.ON_CHANGE, this);
		// harvestQtyf.setEnabled(false);
		harvestQtyf.setValue(""+harvestQty);
		productRow.appendCellChild(harvestQtyf, 2); // mortality
		// harvestQtyf.setReadonly(true);
		harvestQtyList.add(harvestQtyf);
		
		BigDecimal mortalityQty = (BigDecimal) productLine.get(15);
		BigDecimal AQty = (BigDecimal) productLine.get(12);
		BigDecimal BQty = (BigDecimal) productLine.get(13);
		BigDecimal CQty = (BigDecimal) productLine.get(14);
				
		Textbox mortality = new Textbox();
		mortality.setWidth("60px");
		//mortality.setEnabled(false);
		mortality.setValue(""+mortalityQty);
		productRow.appendCellChild(mortality, 2); // mortality
		// mortality.setReadonly(true);
		mortalityList.add(mortality);
		
        Textbox AQtyf = new Textbox();
		AQtyf.setWidth("60px");
		AQtyf.setValue(""+AQty);
		productRow.appendCellChild(AQtyf, 2); // mortality
		AQtyf.addEventListener(Events.ON_CHANGE, this);
		AQtyList.add(AQtyf);
		
	    Textbox BQtyf = new Textbox();
		BQtyf.setWidth("60px");
		BQtyf.setValue(""+BQty);
		productRow.appendCellChild(BQtyf, 2); // mortality
		BQtyf.addEventListener(Events.ON_CHANGE, this);
		BQtyList.add(BQtyf);
		
		Textbox CQtyf = new Textbox();
		CQtyf.setWidth("60px");
		CQtyf.setValue(""+CQty);
		productRow.appendCellChild(CQtyf, 2); // mortality
		CQtyf.addEventListener(Events.ON_CHANGE, this);
		CQtyList.add(CQtyf);
		

		Button addButton = new Button("Add");
		addButton.setImage(ThemeManager.getThemeResource("images/New16.png"));
		addButton.setStyle("color: #1b4f72 ;font-weight:bold");
		addButton.setWidth("100px");
		// addButton.setEnabled(false);
		// productRow.appendCellChild(addButton,434321 2);
		String tooltiptext = "Add statistics that is needed for the production for this line.";
		addButton.setTooltiptext(tooltiptext);
		addButton.addActionListener(this);
		StatButtonList.add(addButton);

		Button addp = new Button("Issue");
		// addp.setWidth("90px");
		addp.setImage(ThemeManager.getThemeResource("images/Save16.png"));
		addp.setStyle("color: Green ;font-weight:bold");
		addp.setWidth("100px");
		// addp.setEnabled(false);
		//productRow.appendCellChild(addp, 2);
		addp.addActionListener(this);
		String tooltiptext1 = "Add the extra products that is needed for the production for this line.";
		addp.setTooltiptext(tooltiptext1);
		issueButtonList.add(addp);
 
		// m_productList000.add(Integer.valueOf( productLine.get(9)+"").intValue());

		Cat = mproduct.getM_Product_Category().getName();

		// ============================
		Textbox saleQty = new Textbox();
		saleQty.setWidth("50px");
		// saleQty.setEnabled(selected);
		saleQty.setValue("0");
		// productRow.appendCellChild(saleQty, 2); // saleQty
		// saleQty.setReadonly(selected);
		saleQtyList.add(saleQty);

		Textbox meatQty = new Textbox();
		meatQty.setWidth("50px");
		// meatQty.setEnabled(selected);
		meatQty.setValue("0");
		// productRow.appendCellChild(meatQty, 2); // meatQty
		// meatQty.setReadonly(selected);
		meatQtyList.add(meatQty);

		selected = true;
		
		saleQty.setEnabled(selected);
		meatQty.setEnabled(selected);
		// pricebox.setEnabled(selected);		
	}

	private BigDecimal getConsumeQty(int pp_Order_ID, int m_Product_ID, String temp_ID) {
		BigDecimal qty = Env.ZERO;
		String sql = " select round(coalesce(sum(qty),0),2) " + 
				" from T_ProductionDataFishIssue  " + 
				" where  isactive ='Y'"
				+" and m_product_ID ="+m_Product_ID  
				+ " and t_productiondata_id in("+temp_ID+") "
				+ "";
		
		/*" select round(coalesce(sum(movementqty),0),2) " + 
				" from PP_Cost_Collector  " + 
				" where  pp_order_ID ="+pp_Order_ID  + 
				"  and costcollectortype='110' " + 
				" and m_product_ID ="+m_Product_ID  + 
				" and isactive ='Y'";
			*/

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
				+ "	(select max(day) from T_ProductionDataFish where flock= t.flock "
				+ "  and m_product_id=t.m_product_id and m_locator_id= " + m_Locator_ID
				+ " and pp_order_id= t.pp_order_id and m_attributesetinstance_id=t.m_attributesetinstance_id),t.t_productiondata_id,t.M_Product000_ID "
				+ "	from pp_order p join T_ProductionDataFish t on(p.pp_order_id=t.pp_order_id )  "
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
			/*
			 * boolean processed = checkPreviousEntry(AD_Org_ID, M_Locator_ID,
			 * ad_warehouse_id);
			 * 
			 * if (!processed) { FDialog.error(m_WindowNo, form,
			 * "Previous Entry is not permitted yet."); return; }
			 */
			/*
				 * else{ createMainPanel(); enableOK(); }
				 */
			// }
			/*********************************************/
			
			old_t_productiondata_ID=0;
			String batchno="";
			KeyNamePair[] wareHouseKeyNamePair = getexistingbatchno(""+batchno);
			existingbatchnoField.removeAllItems();
			for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
				existingbatchnoField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			}
						
			createMainPanel();
			enableOK();
		} 
		else if(source == existingbatchnoField) {
			
			old_t_productiondata_ID=0;
			
			ListItem listitemLocator = existingbatchnoField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				old_t_productiondata_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}			
		}			
		else if (source == wareHouseField) {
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
		} else if (source instanceof Textbox) {
			if(harvestQtyList.contains(source)) {
				
				updateQty();
			}
			
			if(source == batchnofield) {
				
				
				old_t_productiondata_ID=0;
				isexistsamebatchinotherLoc= false;
				String batchno = batchnofield.getValue();	
				KeyNamePair[] wareHouseKeyNamePair = getexistingbatchno(""+batchno);
				existingbatchnoField.removeAllItems();

				for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
					existingbatchnoField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
					
					if(wareHouseKeyNamePair[i].getKey() > 1) {
						isexistsamebatchinotherLoc= true;
					}
				}
			}
		}		
		else if (source instanceof Button) {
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
				/*
				 * int loc = issueButtonList.indexOf(source);
				 * 
				 * int m_product_id = (Integer) m_productList.get(loc); String flock = (String)
				 * FlockList.get(loc); int attr_ID = (Integer)
				 * MAttributesetinstanceList.get(loc);
				 * 
				 * // String key = m_product_id + "-" + flock + ""; // flock wise product key
				 * String key = m_product_id + "_" + attr_ID; // flock wise product key
				 * 
				 * ArrayList list = new ArrayList(); if (issuelistProduct.containsKey(key)) list
				 * = (ArrayList) issuelistProduct.get(key);
				 * 
				 * ArrayList allissuelist = new ArrayList(issuelistProduct.values());
				 * 
				 * WAddFishIssueProductDailyData vad = new
				 * WAddFishIssueProductDailyData(m_WindowNo, list, AD_Org_ID, M_Locator_ID,
				 * ad_warehouse_id, m_product_id, allissuelist, attr_ID);
				 * 
				 * vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>()
				 * {
				 * 
				 * @Override public void onEvent(Event event) throws Exception {
				 * 
				 * if (vad.getList() != null && vad.getList().size() > 0)
				 * issuelistProduct.put(key, vad.getList());
				 * 
				 * addXtraProductPanel(); } });
				 */}
		}
		
	} // actionPerformed

	private boolean checkPreviousEntry(int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean processedEntry = true;

		// String sql = "select distinct t.isProcessed "
		// String sql = "select t.isProcessed ,max(t.day)"
		String sql = "select t.isProcessed , t.day " + " from T_ProductionDataFish t  " + " where "// t.m_warehouse_id
																								// ="+ad_warehouse_id
																								// +" and"
				+ " t.ad_client_id= " + AD_Client_ID + " and t.AD_Org_ID= " + AD_Org_ID + " and t.m_locator_id= "
				+ M_Locator_ID + " and t.description ='DailyProductionEntry' ";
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
	int producedproduct_ID = 0;
	BigDecimal produced_qty = Env.ZERO;
	BigDecimal totharvestQty = Env.ZERO;
	int consumeproduct_ID = 0;
	String p_cat ="";
	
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

		Timestamp date = (Timestamp) dateField.getValue();

		if (date == null) {
			FDialog.error(m_WindowNo, form, "Select date.");
			isEntered = false;
			return;
		}
		
		boolean isOpen = isPeriodOpen();

		if (!isOpen) {
			FDialog.error(m_WindowNo, form, "Period is not opened yet,Can not continue(MCC).");
			isEntered = false;
			return;
		}
		
		String batchno = batchnofield.getValue();
		if (batchno == null) {
			FDialog.error(m_WindowNo, form, "Select Batch No.");
			isEntered = false;
			return;
		}
		if ( batchno.isEmpty() || batchno.isBlank()) {
			FDialog.error(m_WindowNo, form, "Select Batch No.");
			isEntered = false;
			return;
		}
		
		if(isexistsamebatchinotherLoc && old_t_productiondata_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Select Existing Batch");
			isEntered = false;
			return;			
		}
		
		producedproduct_ID = 0;
		produced_qty = Env.ZERO;
		
		confirmation = "<br><b><font size=2><center>Confirm Flock Initialization Entry<center></font></b>"
				+ "<center><font size=1.5><center>Flock Initialization Data</center></font></b></b>"
				+ "<table border='2'>" + "<tr BGCOLOR='#87AFC7'>" + "<td><font size=1>Product</font></td>"
				+ "<td><font size=1>Available Qty</font></td>"
				+ "<td><font size=1>Consume Qty</font></td>"
				+ "<td><font size=1>Mortality Qty</font></td>"
				+ "<td><font size=1>A Qty</font></td>"
				+ "<td><font size=1>B Qty</font></td>"
				+ "<td><font size=1>C Qty</font></td>"
				+ "</tr>";

		// for (int j=0;j<m_selectionList1.size();j++)
		boolean select = false;
		int cnt = 0;
		String Cat = "";
		boolean isextra = false;
		boolean isokay = false;
		int birdcount = 0;
		
		BigDecimal TotalavlQty = Env.ZERO;
		BigDecimal TotalmortalityQty = Env.ZERO;
		BigDecimal TotalsaleQty = Env.ZERO;
		BigDecimal TotalmeatQty = Env.ZERO;
		BigDecimal TotalNextDay = Env.ZERO;

		String confirmationFeed = " ";
		
		producedproductList.clear();
		
		//int consumeproduct_ID =0;
		//BigDecimal totharvestQty = Env.ZERO;
		totharvestQty = Env.ZERO;
		
		boolean isconsumeFound = false;
		int selectCnt=0;
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
	    MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),AD_Client_ID);
		MAcctSchema as = acctschemas[0];
		
		producedMap.clear();
		consumedMap.clear();
		produced_qty = Env.ZERO;
		
		int selectedcnt = 0;
		
		for (int loc = 0; loc < m_selectionList.size(); loc++)//
		{
			if (isSelectionSelected(m_selectionList.get(loc))) {

				select = true;
				selectedcnt++;
				Object source = m_selectionList.get(loc);
				int Product_id = m_productList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
				String value = ValueList.get(loc);
				String flock = (String) FlockList.get(loc);

				Label m_qty = (Label) m_qtyList.get(loc);
				int m_attributesetinstance_id = MAttributesetinstanceList.get(loc);
				BigDecimal avlQty = new BigDecimal(m_qty.getValue());
				
				//prev_attr_ID=m_attributesetinstance_id;
				
				BigDecimal isAvailqnty = Env.ZERO;
				isAvailqnty = checkqnty(Product_id, m_attributesetinstance_id, AD_Org_ID, M_Locator_ID,
						ad_warehouse_id);

				//if(!isMO) {
					if (isAvailqnty.compareTo(avlQty) < 0) {
						String mes = "Insufficient inventory for " + mproduct.getValue() + "_" + mproduct.getName()
								+ ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
				//}
				
				Textbox harvestQtyf = (Textbox) harvestQtyList.get(loc);
				BigDecimal harvestQty = new BigDecimal(harvestQtyf.getValue());
				
				if (harvestQty.compareTo(Env.ZERO) != 1) {
					String mes = "Enter Fish Harvest qty for " + 
							mproduct.getValue() + "_" + mproduct.getName()
							+ ",Can not continue.";
					FDialog.info(m_WindowNo, form, mes);
					isEntered = false;
					return;
				}
				if (harvestQty.compareTo(isAvailqnty)  == 1) {
					String mes = "Insufficient inventory for " + mproduct.getValue() + "_" + mproduct.getName()
							+ ",Can not continue.";
					FDialog.info(m_WindowNo, form, mes);
					isEntered = false;
					return;
				}
				if (harvestQty.compareTo(avlQty)  == 1) {
					String mes = "Insufficient inventory for " + mproduct.getValue() + "_" + mproduct.getName()
							+ ",Can not continue.";
					FDialog.info(m_WindowNo, form, mes);
					isEntered = false;
					return;
				}
				
				Textbox mortalityQtyf = (Textbox) mortalityList.get(loc);
				BigDecimal mortalityQty = new BigDecimal(mortalityQtyf.getValue());
								
				Textbox AQtyf = (Textbox) AQtyList.get(loc);
				BigDecimal AQty = new BigDecimal(AQtyf.getValue());
				
				Textbox BQtyf = (Textbox) BQtyList.get(loc);
				BigDecimal BQty = new BigDecimal(BQtyf.getValue());
				
				Textbox CQtyf = (Textbox) CQtyList.get(loc);
				BigDecimal CQty = new BigDecimal(CQtyf.getValue());
				
				BigDecimal totalproducedQty = AQty.add(BQty).add(CQty);
				
				if(totalproducedQty == null) {					
					FDialog.info(m_WindowNo, form, "Produced Qty not found");
					isEntered = false;
					return;
				}
				
				if(totalproducedQty.compareTo(harvestQty) != 0) {					
					FDialog.info(m_WindowNo, form, "(A+B+C) qty should be equals to Grading Qty ");
					isEntered = false;
					return;
				}
				
				
				p_cat=mproduct.getM_Product_Category().getName();
				System.out.println("Product: "+mproduct.getValue()+", Cat: "+p_cat);
				
				if(isexistlineRefID && old_t_productiondata_ID > 0) {
					String sql = "select distinct coalesce(M_Product_ID,0)"
							+ " from T_ProductionDataFishIssue "
							+ " where T_ProductionDataFish_ID = "+old_t_productiondata_ID
							+" and isactive ='Y' and m_product_ID ="+Product_id;
					
					int p_ID = DB.getSQLValue(null, sql);
					
					if(p_ID <= 0) {
						FDialog.info(m_WindowNo, form, "Different Product selected for Batch Initialization");
						isEntered = false;
						return;
					}				
				}
								
				if(consumeproduct_ID <= 0) {
					consumeproduct_ID=Product_id;
				}else {
					
					//if(!mproduct.getM_Product_Category().getName().equals("Fish Parent Adult"))
					//{
					if(consumeproduct_ID != Product_id) {
						FDialog.info(m_WindowNo, form, "Different Product selected for Batch Initialization");
						isEntered = false;
						return;
					//}
					}
				}								
				//================previous batch product code checking
				selectCnt++;
				
				//===========================================
				totharvestQty=totharvestQty.add(harvestQty);
				
				if (producedproduct_ID <= 0)
					producedproduct_ID = getBomHeaderProduct(Product_id);
								
				if(producedproduct_ID <= 0) {
					FDialog.error(m_WindowNo, "Error: No Produced Product Exists");
					isEntered=false;
					return;
				}else {
					producedproductList.add(producedproduct_ID);
				}
				prev_attr_ID = m_attributesetinstance_id;
				
				String pkey = Product_id+"_"+producedproduct_ID;
				
				MProduct product = MProduct.get(Env.getCtx(), producedproduct_ID);
				
				if(!product.getValue().endsWith("A")) {
					FDialog.error(m_WindowNo, "Error: No Produced Product Exists with A");
					isEntered=false;
					return;
				}
												
				if(producedMap.containsKey(pkey)) {
					BigDecimal producedQty = (BigDecimal) producedMap.get(pkey);					
					producedQty =producedQty.add(AQty);					
					producedMap.put(pkey, producedQty);
					
					produced_qty = produced_qty.add(AQty);
															
				}else {
					BigDecimal producedQty = AQty;
					producedMap.put(pkey, producedQty);		
					produced_qty = produced_qty.add(AQty);
				}
				
				//=fry part consume
				if(consumedMap.containsKey(pkey)) {
					ArrayList line  = (ArrayList) consumedMap.get(pkey);
					
					boolean isFound = false;
					
					for (int l =0;l<line.size();l++) {
						
						Vector cline = (Vector) line.get(l);
						
						int exp_ID = (Integer) cline.get(0);
						if(Product_id == exp_ID) {
							isFound = true;
							BigDecimal consumedQty = (BigDecimal) cline.get(1);
							consumedQty= consumedQty.add(harvestQty.add(mortalityQty));	
							
							cline.set(1, consumedQty);
							line.set(l, cline);
							consumedMap.put(pkey, line);
							
						}						
					}
					
					if(!isFound) {
						
						Vector cline  = new Vector();
						cline.add(Product_id);						
						BigDecimal consumedQty = Env.ZERO;						
						consumedQty= consumedQty.add(harvestQty.add(mortalityQty));							
						cline.add(consumedQty);
						cline.add("M");
						
						line.add(cline);
						consumedMap.put(pkey, line);
					}
					
				}else {
					
					Vector cline  = new Vector();
					cline.add(Product_id);
					cline.add(harvestQty.add(mortalityQty));
					cline.add("M");
					
					ArrayList line  = new ArrayList();
					line.add(cline);
					consumedMap.put(pkey, line);	
				}
				
				ArrayList coProductList = getBomCOProduct(Product_id);
				for (int j = 0; j < coProductList.size(); j++) {					
					int co_prod_ID= (Integer) coProductList.get(j);	
					MProduct cproduct = MProduct.get(Env.getCtx(), co_prod_ID);
										
					if(consumedMap.containsKey(pkey)) {
						
						ArrayList line  = (ArrayList) consumedMap.get(pkey);
						
						boolean isFound = false;
						
						for (int l =0;l<line.size();l++) {
							
							Vector cline = (Vector) line.get(l);
							
							int exp_ID = (Integer) cline.get(0);
														
							if(co_prod_ID == exp_ID) {
								isFound = true;
								BigDecimal consumedQty = (BigDecimal) cline.get(1);
								
								if(cproduct.getValue().endsWith("B")) {
									consumedQty= consumedQty.add(BQty);									
								}
								else if(cproduct.getValue().endsWith("C")) {
									consumedQty= consumedQty.add(CQty);									
								}
								
								cline.set(1, consumedQty);
								line.set(l, cline);
								consumedMap.put(pkey, line);
							}
						}
						
						if(!isFound) {
							
							Vector cline  = new Vector();
							cline.add(co_prod_ID);
							
							BigDecimal consumedQty = Env.ZERO;
							
							if(cproduct.getValue().endsWith("B")) {
								consumedQty= consumedQty.add(BQty);									
							}
							else if(cproduct.getValue().endsWith("C")) {
								consumedQty= consumedQty.add(CQty);									
							}
							cline.add(consumedQty);
							cline.add("C");
							line.add(cline);
							consumedMap.put(pkey, line);
						}
						
					}else {
						Vector cline  = new Vector();
						cline.add(co_prod_ID);
						
						BigDecimal consumedQty = Env.ZERO;
						
						if(cproduct.getValue().endsWith("B")) {
							consumedQty= consumedQty.add(BQty);									
						}
						else if(cproduct.getValue().endsWith("C")) {
							consumedQty= consumedQty.add(CQty);									
						}
						cline.add(consumedQty);
						cline.add("C");
						
						ArrayList line  = new ArrayList();
						line.add(cline);
						consumedMap.put(pkey, line);												
					}
				}
				
				if (mproduct.get_ID() > 1) {
					String costingMethod = mproduct.getCostingMethod(as);
					if (costingMethod == null) {
						
						FDialog.error(m_WindowNo, form, "Error","No Costing Method For Product: "
								+ mproduct.getValue() + "-" + mproduct.getName());
						isEntered = false;// 29 July 09
						return;
					}
					if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
						
						FDialog.error(m_WindowNo, form, "Error","COSTINGMETHOD_StandardCosting Mandatory For Product: "
								+ mproduct.getValue() + "-" + mproduct.getName());
						isEntered = false;// 29 July 09
						return;
					}
					int M_AttributeSet_ID = mproduct.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {
						
						FDialog.error(m_WindowNo, form, "Error",	"M_AttributeSet_ID setup Not Found For Product: "
								+ mproduct.getValue() + "-" + mproduct.getName()
								+ " <br> Please contact with IT dept.");
						isEntered = false;// 29 July 09
						return;
					}
					if (mproduct != null && mproduct.get_ID() > 1 && mproduct.isItem()) {
						BigDecimal cost = getCurrentcost(mproduct, null);
						if (cost.signum() != 1) {
							
							FDialog.error(m_WindowNo, form, "Error","Product Standard Cost (Cost Element=Material) Not found. Product: "
									+ mproduct.getValue() + "-" + mproduct.getName());
							isEntered = false;// 29 July 09
							return;
						}
					}
				}
				
				confirmation = confirmation + "<tr>" 
						+ "<td><font size=2>" + value + "</font></td>"
						+ "<td><font size=2>" + avlQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
						+ "<td><font size=2>" + harvestQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
						+ "<td><font size=2>" + mortalityQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
						+ "<td><font size=2>" + AQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
						+ "<td><font size=2>" + BQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
						+ "<td><font size=2>" + CQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
						
						+ "</tr>";
			}
		}
		
		System.out.println("producedMap "+producedMap);
		System.out.println("consumedMap "+consumedMap);
	
		if (select == false) {
			FDialog.info(m_WindowNo, form, "No data selected");
			isEntered = false;
			return;
		}
		
		
		if(selectedcnt > 1) {
			
			FDialog.info(m_WindowNo, form, "Multiple record not allowed");
			isEntered = false;
			return;
		}
		/*
		 * if(p_cat.equals("Fish Parent Adult")) { if (selectCnt != 2) {
		 * FDialog.info(m_WindowNo, form,
		 * "Total Fish Product Line Should be 2 For Fish Parent Adult"); isEntered =
		 * false; return; } }
		 */
		confirmation = confirmation + "<tr>" 
				+ "<td><font size=2> </font></td>"
				+ "<td><font size=2>Total Consume Qty </font></td>"
				+ "<td><font size=2>" + totharvestQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
				+ "</tr>";
		
		confirmation = confirmation + "</table>";
						
		nextProductList.clear();
		
		if(isexistlineRefID && old_t_productiondata_ID <= 0) {
			isMO= false;			
		}
		
		isMO= false;		
		if(!isMO) {
			
			
			if (producedproductList.size() <= 0) {
	
				FDialog.info(m_WindowNo, form, "No produces product found");
				isEntered = false;
				return;
			}
			
			if(producedproduct_ID <= 0) {
				FDialog.info(m_WindowNo, form, "No produces product found");
				isEntered = false;
				return;
			}
			
			int S_Resource_ID = 0;
			if (S_Resource_ID == 0)
				S_Resource_ID = get_S_Resource_ID(producedproduct_ID);

			MProduct product = MProduct.get(Env.getCtx(), producedproduct_ID);
			
			if (product.get_ID() > 1) {
				String costingMethod = product.getCostingMethod(as);
				if (costingMethod == null) {
					
					FDialog.error(m_WindowNo, form, "Error","No Costing Method For Product: "
							+ product.getValue() + "-" + product.getName());
					isEntered = false;// 29 July 09
					return;
				}
				if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
					
					FDialog.error(m_WindowNo, form, "Error","COSTINGMETHOD_StandardCosting Mandatory For Product: "
							+ product.getValue() + "-" + product.getName());
					isEntered = false;// 29 July 09
					return;
				}
				int M_AttributeSet_ID = product.getM_AttributeSet_ID();
				if (M_AttributeSet_ID < 1) {
					
					FDialog.error(m_WindowNo, form, "Error",	"M_AttributeSet_ID setup Not Found For Product: "
							+ product.getValue() + "-" + product.getName()
							+ " <br> Please contact with IT dept.");
					isEntered = false;// 29 July 09
					return;
				}
				if (product != null && product.get_ID() > 1 && product.isItem()) {
					BigDecimal cost = getCurrentcost(product, null);
					if (cost.signum() != 1) {
						
						FDialog.error(m_WindowNo, form, "Error","Product Standard Cost (Cost Element=Material) Not found. Product: "
								+ product.getValue() + "-" + product.getName());
						isEntered = false;// 29 July 09
						return;
					}
				}
			}
			
			MPPProductPlanning m_product_planning = null;
			m_product_planning = MPPProductPlanning.find(Env.getCtx(), 0, 0, S_Resource_ID, product.getM_Product_ID(),
					null);

			if (m_product_planning == null) {

				info = "MRP Error while Checking For <br>Product (" + product.getValue() + ") " + product.getName()
						+ ". Product Planning Not Found";
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;

			}
			if (m_product_planning.getPP_Product_BOM_ID() <= 0) {
				info = " Product Planning BOM Formula Not Found For <br>Product (" + product.getValue() + ") "
						+ product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;
			}
			if (m_product_planning.getAD_Workflow_ID() <= 0) {
				info = " Product Planning Workflow Not Found For <br>Product (" + product.getValue() + ") "
						+ product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;
			}
			MWorkflow wf = new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(), get_TrxName());
			if (!wf.isValid()) {
				info = " Product Workflow Not Valid For <br>Product (" + product.getValue() + ") " + product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;
			}
			if (m_product_planning.getPlanner_ID() <= 0) {
				info = " Product Planning Planner Not Found For <br>Product (" + product.getValue() + ") "
						+ product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;
			}
			/*
			 * if(m_product_planning.getM_Warehouse_ID() <= 0) { isCommit=false; info =
			 * " Product Planning M_Warehouse_ID Not Found For <br>Product ("+product.
			 * getValue()+") "+product.getName(); return 0; }
			 */
			if (m_product_planning.getS_Resource_ID() <= 0) {
				info = " Product Planning getS_Resource_ID Not Found For <br>Product (" + product.getValue() + ") "
						+ product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;
			}
			if (m_product_planning.getOrder_Policy() == null) {
				info = " Product Planning Order_Policy Not Fond For <br>Product (" + product.getValue() + ") "
						+ product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;
			}
			if (!m_product_planning.getOrder_Policy().equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity)) {
				info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product (" + product.getValue()
						+ ") " + product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;
			}
			
			/*
			 * if(p_cat.equals("Fish Parent Adult")) { produced_qty =
			 * getProducedQty(producedproduct_ID); }else { BigDecimal Inputqty =
			 * getbomInputQty(consumeproduct_ID, producedproduct_ID); BigDecimal ratio = new
			 * BigDecimal(1.0000000000).divide(Inputqty, 10, BigDecimal.ROUND_FLOOR);
			 * produced_qty = ratio.multiply(totharvestQty).setScale(0,
			 * BigDecimal.ROUND_HALF_UP); } if (produced_qty.compareTo(Env.ZERO) <= 0) {
			 * 
			 * FDialog.info(m_WindowNo, form, "No produces qty found"); isEntered = false;
			 * return; }
			 */
			
			MProduct mproduct = new MProduct(Env.getCtx(), producedproduct_ID, null);
			
			confirmation = confirmation+"<br><b> <font size=2><center>Batch: "+batchno+"<center></font></b>"
					+ "<table border='2'>" + "<tr BGCOLOR='#87AFC7'>" 
					+ "<td><font size=1>Produced Product</font></td>"
					+ "<td><font size=1>Std Produced Qty</font></td>"
					+ "</tr>";	
			confirmation = confirmation + "<tr>" 
					+ "<td><font size=2>  "+mproduct.getValue()+"_"+mproduct.getName()+"</font></td>"
					+ "<td><font size=2>" + produced_qty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
					+ "</tr>";
			confirmation = confirmation + "</table>";
			
		}else {
			/*
			 * if(!isconsumeFound) { FDialog.info(m_WindowNo, form,
			 * "No consume product found"); isEntered = false; return; }
			 */			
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
				if (count > 0) {
					MProduct product = new MProduct(Env.getCtx(), bom_product_ID, get_TrxName());
					String subStr1 = product.getValue().substring(2, 3);
					if (subStr1.contains("8")) {// 8= CBF
						bom_product_ID = rs.getInt(1);
					}
				} else {
					bom_product_ID = rs.getInt(1);
					count++;
				}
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
		
		MProduct p_product = new MProduct(Env.getCtx(), xid, get_TrxName());
		String extq = "";
		if(p_product.getM_AttributeSet_ID() > 0) {
			extq=extq+" and m_attributesetinstance_id >0 ";
		}
		sql.append(" select coalesce( sum(  qtyonhand ),0) AS avlQty   from m_storageonhand "
				+ " where m_product_id = " + xid 
				+ " and m_locator_id = " + M_Locator_ID + " and ad_org_id = " + AD_Org_ID 
				+extq
				+" and qtyonhand > 0"
				//+ " and m_attributesetinstance_id= " + attr
		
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
				+ AD_Org_ID + " and (qtyonhand) > 0");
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
	 * save the extra product to the T_ProductionDataFish
	 */
	//int existedtempProduction_ID=0;
	int prev_attr_ID=0;
	Boolean isCommit = true;
	private void cmd_saveissue() {
		//Boolean isCommit = true;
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
			trx = Trx.get(Trx.createTrxName("FishGradingBatchInitialization-G"), true);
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
				
				isCommit = true;
				
				boolean processed = false;
				String msg = "";
				String errmsg = "";

				String inventorymsg = inventoryCheck();

				if (inventorymsg.compareTo("@OK@") != 0) {
					FDialog.error(m_WindowNo, form, inventorymsg);
					isEntered = false;
					isCommit = false;
				}

				CreatePPOrderIssueAndReceipt crt = new CreatePPOrderIssueAndReceipt();
				issueData.clear();
				int PP_Order_ID=0;
				int MO_AttributeSetInstanceID=0;
				String batchno = batchnofield.getValue();	
				
				MLocator loc = new MLocator(Env.getCtx(), M_Locator_ID, get_TrxName());
				batchno=batchno+"_"+loc.getValue();
				//=======================create mo
				X_T_ProductionDataFish Production = null;
				isMO = false;
				if(existedtempProduction_ID >0) {
					Production = new X_T_ProductionDataFish(Env.getCtx(), existedtempProduction_ID, get_TrxName());
				}							
				if(!isMO) {
					MProduct p_product = new MProduct(Env.getCtx(), producedproduct_ID, get_TrxName());
					MO_AttributeSetInstanceID = createAttributeset(p_product, p_product.getAttributeSet(), 
							prev_attr_ID, DateTrx, get_TrxName(),batchno);
					PP_Order_ID = createMO(producedproduct_ID, produced_qty, crt, DateTrx, MO_AttributeSetInstanceID, get_TrxName());
					
					if (PP_Order_ID <= 0) {
						isCommit = false;
						errmsg= " Manufacturing Order not created";
					} 					
				}else {
					PP_Order_ID = Production.getPP_Order_ID();
				}
				
				//================= entry into temp production data ===========
				if( !Production.isInitiated()) {
					Production.setBatch(batchno);
					Production.setDateAcct(DateTrx);
					Production.setIsInitiated(true);
					Production.setPP_Order_ID(PP_Order_ID);
					
					if (!Production.save()) {
						isCommit = false;
						errmsg= "Temp Production data not created";
					}
				}
												
				//===============================
				for (int i = 0; i < m_selectionList.size() && isCommit ; i++) {
					
					if (isSelectionSelected(m_selectionList.get(i)) && isCommit) {
						
						Object source = m_selectionList.get(i);
						
						int consumeProduct_id = m_productList.get(i);
						MProduct product = new MProduct(Env.getCtx(), consumeProduct_id, get_TrxName());
						int m_attributesetinstance_id = MAttributesetinstanceList.get(i);
						
						Textbox harvestQtyf = (Textbox) harvestQtyList.get(i);
						BigDecimal harvestQty = new BigDecimal(harvestQtyf.getValue());
						
						int tempIssue_ID =  issueIDList.get(i);
						
						Textbox mortalityQtyf = (Textbox) mortalityList.get(i);
						BigDecimal mortalityQty = new BigDecimal(mortalityQtyf.getValue());
										
						Textbox AQtyf = (Textbox) AQtyList.get(i);
						BigDecimal AQty = new BigDecimal(AQtyf.getValue());
						
						Textbox BQtyf = (Textbox) BQtyList.get(i);
						BigDecimal BQty = new BigDecimal(BQtyf.getValue());
						
						Textbox CQtyf = (Textbox) CQtyList.get(i);
						BigDecimal CQty = new BigDecimal(CQtyf.getValue());
						
						
						X_T_ProductionDataFishIssue issue = new X_T_ProductionDataFishIssue(Env.getCtx(), tempIssue_ID, get_TrxName());
						//issue.setT_ProductionDataFish_ID(Production.getT_ProductionDataFish_ID());
						//issue.setM_Product_ID(consumeProduct_id);
						//issue.setM_AttributeSetInstance_ID(m_attributesetinstance_id);
						issue.setConsumedQty(harvestQty);
						//issue.setDescription("FishGradingBatchInitialization");
						//issue.setName("FishGradingBatchInitialization");
						//issue.setAD_Org_ID(AD_Org_ID);
						issue.setProcessed(true);
						issue.setApproved_Date(DateTrx);
						
						int pproduct_ID = getBomHeaderProduct(consumeProduct_id);
						MProduct pproduct = MProduct.get(Env.getCtx(), pproduct_ID);
						if(pproduct.getValue().endsWith("A")) {
							issue.setProductA_ID(pproduct_ID);
							issue.setProductAQty(AQty);
						}
						
						ArrayList coProductList = getBomCOProduct(consumeProduct_id);
						for (int j = 0; j < coProductList.size(); j++) {					
							int co_prod_ID= (Integer) coProductList.get(j);	
							MProduct cproduct = MProduct.get(Env.getCtx(), co_prod_ID);
							
							if(cproduct.getValue().endsWith("B")) {
								issue.setProductB_ID(co_prod_ID);
								issue.setProductBQty(BQty);								
							}
							else if(cproduct.getValue().endsWith("C")) {
								issue.setProductC_ID(co_prod_ID);
								issue.setProductCQty(CQty);								
							}
						}
																
						if(old_t_productiondata_ID > 0) {
							issue.setRef_T_ProductionDataFish_ID(old_t_productiondata_ID);
						}
						
						if(isexistlineRefID && old_t_productiondata_ID <= 0) {
							issue.setT_ProductionDataFish_ID(Production.get_ID());
						}
						
						if (!issue.save()) {
							isCommit = false;
							errmsg= " Temp Production Issue data not updated";
						}else {
														
						}												
					}
				}
				
				//================== issue  from 
				issueData.clear();
				
				Set entries = producedMap.entrySet();
				Iterator it = entries.iterator();
				int p = 0;
				int produced_product_ID = 0;
				
				while (it.hasNext() && isCommit) {
					Entry entry = (Entry) it.next();
					
					String key = "" + entry.getKey();
					
					if (consumedMap.containsKey(key)) {
						ArrayList saveDataList = (ArrayList) consumedMap.get(key);
						
						for( int i=0; i<saveDataList.size(); i++) {
							Vector cline  = (Vector) saveDataList.get(i);
							
							int exp_ID = (Integer) cline.get(0);
							BigDecimal consumedQty = (BigDecimal) cline.get(1);
							String type = ""+cline.get(2);
							MProduct cproduct = MProduct.get(Env.getCtx(), exp_ID);
							
							if(type.contains("C")) { //co -product
								int attributesetinstanceid = createAttributeset(cproduct, cproduct.getAttributeSet(),
										0, DateTrx, get_TrxName(), batchno);
								
								Vector<Object> line = new Vector();
								line.add(exp_ID);
								line.add(consumedQty.negate());
								line.add(attributesetinstanceid);
								
								issueData.add(line);
							}else {
								Vector<Object> line = new Vector();
								line.add(exp_ID);
								line.add(consumedQty);
								
								issueData.add(line);
							}							
						}												
					}					
				}
				
				//================== issue 
				System.out.println("issueData " + issueData);
				
				
				if (isCommit) {
					MPPOrder order = new MPPOrder(Env.getCtx(), PP_Order_ID, get_TrxName());
					isCommit = crt.saveIssue2(get_TrxName(), order, 0, M_Locator_ID, ad_warehouse_id, Env.ZERO,
							DateTrx, issueData, 0);
					if (isCommit == false) {
						info = "Product not issued";
					} else {

						if (!(order.getDocStatus().equals("CL") && isCommit)) {
						
							isCommit = crt.createReceipt(get_TrxName(), order, M_Locator_ID,
									order.getM_Product_ID(), order.getM_AttributeSetInstance_ID(), produced_qty,
									DateTrx);	
							
							if(isCommit) {
								
								Production.setProcessed(true);
								Production.setIsApproved(true);
								Production.setIsClosed(true);
								Production.setIsInitiated(true);
								
								if (!Production.save()) {
									isCommit = false;
									errmsg= "Temp Production data not updated ";
								}
							}
						}
						if (isCommit) {
							info = "\nManufacturing Order: " + order.getDocumentNo() + "\n" + info;
						}
					}
				}								
				//====================== end
				
				
				if (isCommit == true) {
					trx.commit();
					isSave = true;
					// FDialog.info(m_WindowNo, form, "Production Saved.<br>"+getMo);
					FDialog.info(m_WindowNo, form,info);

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

	private String inventoryCheck() {

		String msg = "@OK@";

		for (int loc = 0; loc < m_selectionList.size()  ; loc++)//
		{			
			if (isSelectionSelected(m_selectionList.get(loc))) {
				Object source = m_selectionList.get(loc);
				Textbox mortality = (Textbox) mortalityList.get(loc);
				int Product_id = m_productList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
				String value = ValueList.get(loc);
				String flock = (String) FlockList.get(loc);
			
				Label m_qty = (Label) m_qtyList.get(loc);
				int m_attributesetinstance_id = MAttributesetinstanceList.get(loc);
				BigDecimal avlQty = new BigDecimal(m_qty.getValue());

				BigDecimal isAvailqnty = Env.ZERO;
				isAvailqnty = checkqnty(Product_id, m_attributesetinstance_id, AD_Org_ID, M_Locator_ID,
						ad_warehouse_id);

				Textbox harvestQtyf = (Textbox) harvestQtyList.get(loc);
				BigDecimal harvestQty = new BigDecimal(harvestQtyf.getValue());
								
				if (harvestQty.compareTo(isAvailqnty)  == 1) {
					msg = msg + "\nInsufficient inventory for " + mproduct.getValue() + "_" + mproduct.getName()
					+ ",Can not continue.";
				}				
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
				msg = msg + "\nInsufficient inventory for " + issueProduct.getValue() + "_" + issueProduct.getName()
						+ ",Can not continue.";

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

			int m_product_id = (Integer) info.get(0);
			int dbloc = (Integer) info.get(1);
			int ploc = m_productList.indexOf(m_product_id);
			String flock = (String) FlockList.get(ploc);
			int m_attributesetinstance_id = MAttributesetinstanceList.get(ploc);

			String key = m_product_id + "_" + m_attributesetinstance_id;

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
		 * +" from pp_order p join T_ProductionDataFish t "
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
		// + " and value like '%Shed%'"
				+ " and value like '%Pond%'" 
				+" and M_Locator_ID in  "
				+ " ("
				+ " select M_Locator_ID from T_ProductionDataFishIssue where "
			//	+ " name like 'FishGradingBatchInitialization' and Processed= 'N'"
				+ " name like 'FishGradingBatchInitialization' and (Processed= 'N' or  (Ref_T_ProductionDataFish_ID > 0 and Processed = 'N') )"
				+ " and isactive ='Y'  "
				+ ") "
				+ "  order by value ";// +" and istransit ='N' ";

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
						+ "  WHERE name IN( 'Fish Parent' ,'Fish Commercial') " + "and ad_client_id = " + AD_Client_ID + "		"
						+ "	UNION " + "			SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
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
		tempproductionID="";
		sql = new StringBuffer("");
		sql.append(
				// 22 July 10
				"SELECT" + " s.M_Product_ID,  p.Value as pcode, p.Name as pname," + // 1.2.3
						" round( s.ConsumedQty ,0) AS avlQty , " + // 4
						" round( s.ConsumedQty ,0) as qtyonhand, " + // 5
						" s.M_AttributeSetInstance_ID, (select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id) as description"
						+ // 6,7
						",split_part((select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id),'_',1) as flock"
						+ ", s.t_productiondata_ID "
						+ // 8
						" FROM T_ProductionDataFish s"
						+ " join PP_order pp on(pp.PP_order_ID = s.PP_Order_ID)" 
						+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" 
						+ " WHERE " + " s.AD_Org_ID="
						+ AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID + " "
						+ " AND p.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "
						+ "			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category "
						// + " WHERE name IN( 'Bird','ParentBird') "
						+ "  WHERE name IN( 'Fish Parent','Fish Commercial' ) " + "and ad_client_id = " + AD_Client_ID + "		"
						+ "	UNION " + "			SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
						+ "			FROM included_m_product_category pcr, m_product_category pc "
						+ "			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
						+ "		SELECT m_product_category_id " 
						+ "		FROM included_m_product_category))::numeric[]) "
						+ " AND s.AD_Client_ID=" + AD_Client_ID
						+" and s.description like 'FishDailyProductionEntry' "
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
				line.add(rs.getInt(9)); //7
				data.add(line);

				int productId = rs.getInt(1);
				String attributesetInstanceFromId = rs.getString(6);
				productIDList.add("" + productId);
				attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);
				if(tempproductionID != null && tempproductionID.length() > 1) {
					tempproductionID=tempproductionID+","+rs.getInt(9);
				}else {
					tempproductionID= tempproductionID+rs.getInt(9);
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
	int existedtempProduction_ID=0;

	public ArrayList getExistingMOUnprocessed(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		tempproductionID="";
		sql = new StringBuffer("");
		sql.append(
				// 22 July 10
				"SELECT" + " s.M_Product_ID,  p.Value as pcode, p.Name as pname," + // 1.2.3
						" round( s.ConsumedQty ,0) AS avlQty , " + // 4
						" round( s.ConsumedQty ,0) as qtyonhand, " + // 5
						" s.M_AttributeSetInstance_ID, (select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id) as description"
						+ // 6,7
						",split_part((select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id),'_',1) as flock"
						+ ", s.T_ProductionDataFish_ID "
						+ // 8
						" FROM T_ProductionDataFish s" 
						+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" 
						+ " WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " " 
						//+ " AND s.M_Locator_ID=" + M_Locator_ID + " "
						+ " AND p.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in"
						+ " (select\n"
						+ "			m_product_category_id\n"
						+ "		from\n"
						+ "			m_product_category\n"
						+ "		where\n"
						+ "			name in( 'Fish Commercial Fry'  )\n"
						+ "				and ad_client_id = "+AD_Client_ID+") "
					/*	+ "(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "
						+ "			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category "
						// + " WHERE name IN( 'Bird','ParentBird') "
						+ "  WHERE name IN( 'Fish Parent','Fish Commercial' ) " + "and ad_client_id = " + AD_Client_ID + "		"
						+ "	UNION " + "			SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
						+ "			FROM included_m_product_category pcr, m_product_category pc "
						+ "			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
						+ "		SELECT m_product_category_id " 
						+ "		FROM included_m_product_category)"*/
						+ ""
						+ ")::numeric[]) "
						+ " AND s.AD_Client_ID=" + AD_Client_ID
						+" and (p.value not like '%A' and p.value not like '%B' and  p.value not like '%C') "
						+ "  and s.name like 'FishGradingBatchInitialization' "
						+ "  and s.Processed ='N' and s.isclosed='N' "
						+ " and s.T_ProductionDataFish_ID in  "
						+ " ("
						+ " select T_ProductionDataFish_ID from T_ProductionDataFishIssue where "
					//	+ " name like 'FishGradingBatchInitialization' and Processed= 'N'"
					+ " name like 'FishGradingBatchInitialization' and (Processed= 'N' or  (Ref_T_ProductionDataFish_ID > 0 and Processed = 'N') )"
						+ " and isactive ='Y' and M_Locator_ID= "+M_Locator_ID
						+ ") "
						//+ " and ( s.PP_Order_ID is null or s.PP_Order_ID <=0 )"
						+ "");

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

				if(tempproductionID != null && tempproductionID.length() > 1) {
					tempproductionID=tempproductionID+","+rs.getInt(9);
				}else {
					tempproductionID= tempproductionID+rs.getInt(9);
				}
				
				boolean isEggProduct = isEggProduct(rs.getString(2));
				if (isEggProduct) {
					eggProductIDList.add("" + productId + "#" + attributesetInstanceFromId + "#" + rs.getString(8));
				}
				existedtempProduction_ID= rs.getInt(9);
				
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
		// String sql = " select max(t_date)+1 from T_ProductionDataFish "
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
		// String sql = " select max(t_date)+1 from T_ProductionDataFish "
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
	
	public static BigDecimal getbomInputQty(int product_ID, int bom_product_ID) {
		BigDecimal qty = Env.ZERO;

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

				"Select ln.qtybom from " + " PP_Product_BOMLine ln"
						+ " join PP_Product_BOM bom on(bom.PP_Product_BOM_ID = ln.PP_Product_BOM_ID)"
						+ " where bom.M_Product_ID =  " + bom_product_ID + " and ln.M_Product_ID = " + product_ID
						+ " and ln.componenttype='CO' and ln.isActive ='Y' " + " order by ln.m_product_id ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
				if (qty == null)
					qty = Env.ZERO;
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
	
	// --------Ayesha
	private int createAttributeset(MProduct bproduct, MAttributeSet mAttributeSet1, int attributeOf_000_ID,
			Timestamp DateTrx, String trxname, String batchno) {

		/*
		 * MAttributeSetInstance mAttributeSetInstance = new
		 * MAttributeSetInstance(Env.getCtx(), attributeOf_000_ID, trxname);
		 * StringTokenizer st = new
		 * StringTokenizer(mAttributeSetInstance.getDescription(), "_"); int count = 0;
		 * // flock number of 000 String flock = ""; while (st.hasMoreTokens()) { if
		 * (count == 0) { flock = st.nextToken(); count++; break; } }
		 * 
		 * MAttributeSet mAttributeSet = bproduct.getAttributeSet(); MAttributeInstance
		 * mAttributeInstance = null;
		 * 
		 * MAttributeSetInstance new_mAttributeSetInstance = new
		 * MAttributeSetInstance(Env.getCtx(), M_AttributeSetInstance_ID, trxname);
		 * boolean m_changed = false; String desc = flock;
		 */
		String desc = "";
		MAttributeSet mAttributeSet = bproduct.getAttributeSet();
		int M_AttributeSetInstance_ID = 0;
		if (M_AttributeSetInstance_ID == 0 && mAttributeSet != null) {

			if (mAttributeSet.isGuaranteeDate()) {
				//desc = desc + "_" + DateTrx.toString().substring(0, 11);
				desc = batchno + "_" + DateTrx.toString().substring(0, 10);

				MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0, trxname);
				mAttributeSetInstance1.setDescription(desc);
				mAttributeSetInstance1.setAD_Org_ID(AD_Org_ID);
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
	

	private int createMO(int MO_Product_ID, BigDecimal Order_Qty, CreatePPOrderIssueAndReceipt crt, Timestamp DateTrx,
			int attributesetinstance_id, String trxName) {
		//boolean isCommit = true;
		info = "";
		int S_Resource_ID = 0;
		int PP_Order_ID = 0;

		if (S_Resource_ID == 0)
			S_Resource_ID = get_S_Resource_ID(MO_Product_ID);

		MProduct product = MProduct.get(Env.getCtx(), MO_Product_ID);
		MPPProductPlanning m_product_planning = null;
		m_product_planning = MPPProductPlanning.find(Env.getCtx(), 0, 0, S_Resource_ID, product.getM_Product_ID(),
				trxName);

		if (m_product_planning == null) {
			isCommit = false;
			info = "MRP Error while Checking For <br>Product (" + product.getValue() + ") " + product.getName()
					+ ". Product Planning Not Found";
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (m_product_planning.getPP_Product_BOM_ID() <= 0) {
			isCommit = false;
			info = " Product Planning BOM Formula Not Found For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (m_product_planning.getAD_Workflow_ID() <= 0) {
			isCommit = false;
			info = " Product Planning Workflow Not Found For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		MWorkflow wf = new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(), get_TrxName());
		if (!wf.isValid()) {
			info = " Product Workflow Not Valid For <br>Product (" + product.getValue() + ") " + product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (m_product_planning.getPlanner_ID() <= 0) {
			isCommit = false;
			info = " Product Planning Planner Not Found For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		/*
		 * if(m_product_planning.getM_Warehouse_ID() <= 0) { isCommit=false; info =
		 * " Product Planning M_Warehouse_ID Not Found For <br>Product ("+product.
		 * getValue()+") "+product.getName(); return 0; }
		 */
		if (m_product_planning.getS_Resource_ID() <= 0) {
			info = " Product Planning getS_Resource_ID Not Found For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			isCommit = false;
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (m_product_planning.getOrder_Policy() == null) {
			info = " Product Planning Order_Policy Not Fond For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			isCommit = false;
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (!m_product_planning.getOrder_Policy().equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity)) {
			info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product (" + product.getValue()
					+ ") " + product.getName();
			isCommit = false;
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (Order_Qty.compareTo(Env.ZERO) != 1) {
			info = " Product Planning OrderQty Should be Grater than Zero" + " For <br>Product (" + product.getValue()
					+ ") " + product.getName();
			isCommit = false;
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		PP_Order_ID = crt.create_PPOrder_Bird(trxName, MO_Product_ID, AD_Org_ID, ad_warehouse_id, M_Locator_ID, 0,
				Order_Qty, DateTrx, attributesetinstance_id); /* change Order_Qty as Bom requirement ..... */
		return PP_Order_ID;
	}

	private int get_S_Resource_ID(int prodid) {// () {
		int resource_id = 0;
		// String sql = "select s_resource_id from pp_product_planning where value
		// ='Bird Production Plant'";
		String sql = "select s_resource_id from pp_product_planning where m_product_id =" + prodid;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				resource_id = rs.getInt(1);
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return resource_id;
	}

	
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
		//grpTotal.setVisible(false);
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
		Label t= new Label();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 13);
		//TotalRow.appendCellChild(TotalDrField.rightAlign(), 2);
	///	TotalRow.appendCellChild(TotalCrField.rightAlign(), 2);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);
		//TotalRow.appendCellChild(TotalvatField.rightAlign(), 2);
		//TotalRow.appendCellChild(t.rightAlign(), 2);
		//TotalRow.appendCellChild(TotaldiscField.rightAlign(), 2);
		//TotalRow.appendCellChild(TotaltvatField.rightAlign(), 2);
		
		TotalField.setStyle("font-weight: bold");
		TotalvatField.setStyle("font-weight:bold;");
		TotaltvatField.setStyle("font-weight:bold;");
		TotaldiscField.setStyle("font-weight:bold;");
	}

	private void updateQty() {
		BigDecimal totalConQty = Env.ZERO;
		for (int i = 0; i < m_selectionList.size() && isCommit ; i++) {
			
			if (isSelectionSelected(m_selectionList.get(i)) && isCommit) {
				
				Textbox harvestQtyf = (Textbox) harvestQtyList.get(i);
				BigDecimal harvestQty = new BigDecimal(harvestQtyf.getValue());
				totalConQty=totalConQty.add(harvestQty);
			}
		}
		TotalField.setValue(""+totalConQty);
	}
	public ArrayList getExistingMOUnprocessed2(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
				// 22 July 10
				"SELECT" + " s.M_Product_ID,  p.Value as pcode, p.Name as pname," + // 1.2.3
						" round( s.ConsumedQty ,0) AS avlQty , " + // 4
						" round( s.ConsumedQty ,0) as qtyonhand, " + // 5
						" s.M_AttributeSetInstance_ID, (select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id) as description"
						+ // 6,7
						",split_part((select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id),'_',1) as flock"
						+ ", s.T_ProductionDataFish_ID , s.T_ProductionDataFishIssue_ID"
						+ " , s.DateTrx "
						+ ", coalesce(s.Ref_T_ProductionDataFish_ID,0) "
						+ // 8
						"  , ProductA_ID, ProductB_ID, ProductC_ID  , ProductAQty, ProductBQty, ProductCQty ,MortalityQty"
						+ " FROM T_ProductionDataFishIssue s" 
						+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" 
						+ " WHERE " + " s.AD_Org_ID="
						+ AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID + " "
						+ " AND p.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in"
						+ " (select\n"
						+ "			m_product_category_id\n"
						+ "		from\n"
						+ "			m_product_category\n"
						+ "		where\n"
						+ "			name in( 'Fish Commercial Fry'  )\n"
						+ "				and ad_client_id =  "+AD_Client_ID+") "
					/*	+ "(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "
						+ "			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category "
						// + " WHERE name IN( 'Bird','ParentBird') "
						+ "  WHERE name IN( 'Fish Parent','Fish Commercial' ) " + "and ad_client_id = " + AD_Client_ID + "		"
						+ "	UNION " + "			SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
						+ "			FROM included_m_product_category pcr, m_product_category pc "
						+ "			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
						+ "		SELECT m_product_category_id " 
						+ "		FROM included_m_product_category)" */
						+ ""
						+ ")::numeric[]) "
						+ " AND s.AD_Client_ID=" + AD_Client_ID
						+" and s.name like 'FishGradingBatchInitialization' "
					//	+ "  and s.Processed ='N' "
						+ "  and ( s.Processed ='N' or (s.Ref_T_ProductionDataFish_ID > 0 and s.Processed = 'N')) "
						+ " and s.T_ProductionDataFish_ID in ( "+tempproductionID+")"
						//+ " and ( s.PP_Order_ID is null or s.PP_Order_ID <=0 )"
						+ "");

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
				line.add(rs.getInt(10)); // 8
				
				line.add(rs.getInt(13)); // 9
				line.add(rs.getInt(14)); // 10
				line.add(rs.getInt(15)); // 11
				
				line.add(rs.getBigDecimal(16)); // 12-Qty available
				line.add(rs.getBigDecimal(17)); //13-Qty available
				line.add(rs.getBigDecimal(18)); // 14-Qty available
				line.add(rs.getBigDecimal(19)); // 15- mortality Qty available
				
				data.add(line);

				dateField.setValue(rs.getTimestamp(11));
				
				old_t_productiondata_ID = rs.getInt(12);
				
				int productId = rs.getInt(1);
				String attributesetInstanceFromId = rs.getString(6);
				productIDList.add("" + productId);
				attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);

				/*
				 * if(tempproductionID != null && tempproductionID.length() > 1) {
				 * tempproductionID=tempproductionID+","+rs.getInt(9); }else { tempproductionID=
				 * tempproductionID+rs.getInt(9); }
				 */
				
				boolean isEggProduct = isEggProduct(rs.getString(2));
				if (isEggProduct) {
					eggProductIDList.add("" + productId + "#" + attributesetInstanceFromId + "#" + rs.getString(8));
				}
				
				
				
				//existedtempProduction_ID= rs.getInt(9);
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

	public BigDecimal getAvailableQty(int AD_Org_ID, int M_Locator_ID, int M_Product_ID,
			int M_AttributeSetInstance_ID, boolean isall) {
		ArrayList data = new ArrayList();

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		BigDecimal qty = Env.ZERO;
		
		String extq = "";
		MProduct p_product = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
		if(p_product.getM_AttributeSet_ID() > 0) {
			extq=extq+" and m_attributesetinstance_id >0 ";
		}
				
		if(isall) {
			sql.append(

				"SELECT coalesce(sum( s.qtyonhand) ,0) AS avlQty " + // 4
						 " FROM M_StorageOnhand s" 
						+" WHERE " + " s.AD_Org_ID=" + AD_Org_ID 
						+ " AND s.M_Locator_ID=" + M_Locator_ID + " "
						+ " AND s.AD_Client_ID=" + AD_Client_ID + " and s.M_Product_ID = " + M_Product_ID
						//+ " and s.M_AttributeSetInstance_ID = " + M_AttributeSetInstance_ID
						+extq
						+" and qtyonhand > 0 "
						+"");
		}else {
			sql.append("SELECT coalesce(sum( s.qtyonhand) ,0) AS avlQty " + // 4
					 " FROM M_StorageOnhand s" 
					+" WHERE " + " s.AD_Org_ID=" + AD_Org_ID 
					+ " AND s.M_Locator_ID=" + M_Locator_ID + " "
					+ " AND s.AD_Client_ID=" + AD_Client_ID + " and s.M_Product_ID = " + M_Product_ID
					+ " and s.M_AttributeSetInstance_ID = " + M_AttributeSetInstance_ID
					+"");
		}
		System.out.println("Hacher movement sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			int count = 0;
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					qty = rs.getBigDecimal(1).setScale(0,BigDecimal.ROUND_HALF_UP);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return qty;
	}
	
	public BigDecimal getCurrentcost(MProduct mp, String trxName) {
		//
		int M_CostElement_ID = DB.getSQLValue(trxName,
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ mp.getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			FDialog.error(m_WindowNo, form, "Error","Cost Element 'Material' Not Found");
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
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}


	private BigDecimal getProducedQty(int producedproduct_ID) {
		BigDecimal p_produced_qty =Env.ZERO;
		for (int loc = 0; loc < m_selectionList.size(); loc++)//
		{
			if (isSelectionSelected(m_selectionList.get(loc))) {
				
				int Product_id = m_productList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), Product_id, null);
				if(mproduct.getName().contains(" Male"))
					continue;

				Textbox harvestQtyf = (Textbox) harvestQtyList.get(loc);
				BigDecimal harvestQty = new BigDecimal(harvestQtyf.getValue());
				
				BigDecimal Inputqty = getbomInputQty(Product_id, producedproduct_ID);
				BigDecimal ratio = new BigDecimal(1.0000000000).divide(Inputqty, 10, BigDecimal.ROUND_FLOOR);
				p_produced_qty =p_produced_qty.add( ratio.multiply(harvestQty).setScale(0, BigDecimal.ROUND_HALF_UP));
			}
		}
		return p_produced_qty;
	}
	

	private boolean isPeriodOpen()  {
		boolean isOpen = false;
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingCostCollector)) {
			isOpen = false;
		} else
			isOpen = true;

		return isOpen;
	}

	private KeyNamePair[] getexistingbatchno(String newBatchNo) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "select distinct T_ProductionDataFish_ID, Batch \n" + 
				" from T_ProductionDataFish\n" + 
				" where isclosed='N' and isactive='Y' \n" + 
				//" and lower(split_part(Batch,'_',1)) like '%"+newBatchNo+"%' \n" +
				" and lower(split_part(Batch,'_',1)) like '"+newBatchNo.toLowerCase()+"' \n" + 
				"";
		
		return DB.getKeyNamePairs(sql, true);	
	}
	
	private ArrayList getBomCOProduct(int product_id) {
		
		ArrayList list = new ArrayList();

		String sql = " select ln.m_product_ID " 
				+ " from pp_product_bomline ln  "
				+ " where  ln.pp_product_bom_ID in"
				+ "(select bom.pp_product_bom_ID "
				+ "	from   pp_product_bomline bln"
				+ " join pp_product_bom bom on (bom.pp_product_bom_ID= bln.pp_product_bom_ID) "
				+ " where bln.m_product_id = " + product_id +" and bln.componenttype='CO' )"
				+ " and ln.componenttype='CP' " 
				+ " and ln.AD_Client_ID= " + AD_Client_ID;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				list.add( rs.getInt(1) );				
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
}
