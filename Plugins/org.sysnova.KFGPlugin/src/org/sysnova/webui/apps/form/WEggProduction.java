
package org.sysnova.webui.apps.form;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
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
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Set;
import java.util.StringTokenizer;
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
import org.sysnova.webui.editor.WAddStatistics;
import org.sysnova.webui.editor.WAddStatisticsDailyData;
import org.sysnova.webui.editor.WAddStatisticsEggProduction;
import org.sysnova.webui.factory.EggProduction;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.sysnova.webui.editor.WAddIssueProduct;
import org.sysnova.webui.editor.WAddIssueProductDailyData;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.sysnova.process.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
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
import org.libero.model.MPPMRP;
import org.libero.model.MPPOrder;
import org.libero.model.MPPOrderBOMLine;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
//import org.compiere.model.MPPProductPlanning;
//import org.libero.model.X_PP_Product_Planning;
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
 * This WEggProduction is for Bird Egg Production Std Cost

 */
public class WEggProduction extends EggProduction
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Optional Transaction */
	private String m_trxName = null;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WEggProduction.class);
	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	/** List of all selections */
	private ArrayList m_dateList = new ArrayList();
	private ArrayList m_nextdateList = new ArrayList();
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
	private ArrayList StatButtonList = new ArrayList();
	/** List of iSaleqty */
	private ArrayList issueButtonList = new ArrayList();
	/** List of iSaleqty */
	private ArrayList brokenCrushedEggList = new ArrayList();
	/** List of broken&crushed eggQty */
	private ArrayList crackedEggList = new ArrayList();
	/** List of cracked EggQty */
	private ArrayList tEggQtyList = new ArrayList();
	private ArrayList WBrEggQtyList = new ArrayList();
	/** List of cracked EggQty */
	private ArrayList m_selectionList1 = new ArrayList();
	/** List of all selections */
	private ArrayList m_qtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	/** List of all MO products */
	private ArrayList<Integer> m_productList1 = new ArrayList<Integer>();
	/** List of all MO products */
	private ArrayList<String> flList = new ArrayList<String>();
	/** List of all MO products */
	private ArrayList mortalityList = new ArrayList();
	/** List of all quantities */
	private ArrayList A_qtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList B_qtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList C_qtyList = new ArrayList();
	/** List of all quantities */
	private HashMap<Integer, Vector> statList = new HashMap<Integer, Vector>();
	/** List of production id */
	// private HashMap<Vector,Vector> EGG_statList= new HashMap<Vector,Vector>();
	// /** List of production id */
	// private HashMap<Vector,ArrayList> EGG_IssueData= new
	// HashMap<Vector,ArrayList>(); /** List of issueData*/

	private ArrayList AttributeList = new ArrayList();
	/** List of attribute */
	private ArrayList AttributeValueList = new ArrayList();
	/** List of attribute value */
	private ArrayList AttributeidList = new ArrayList();
	/** List of attribute id */
	private HashMap<Integer, Integer> production_id = new HashMap<Integer, Integer>();
	/** List of production id */
	private ArrayList FlockList = new ArrayList();
	private ArrayList<Integer> FlockNoList = new ArrayList<Integer>();
	private ArrayList<String> ValueList = new ArrayList<String>();
	private ArrayList<String> SelectFlock = new ArrayList<String>();
	private ArrayList issueList = new ArrayList();
	private ArrayList data = new ArrayList();
	/** List of all data of MO */
	/** List of all extraProduct */
	private ArrayList extraProductList = new ArrayList();
	private HashMap<Integer, ArrayList> extraProductList_by_order = new HashMap<Integer, ArrayList>();
	private ArrayList orderList = new ArrayList();
	private HashMap<Checkbox, Vector> Deletelist = new HashMap<Checkbox, Vector>();
	private ArrayList issueData = new ArrayList();
	private String finishedProduct = "";
	private String ExtraProduct = "";
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox FlockField = new Listbox();
	private Label orgLabel = new Label();
	private WEditor orgField;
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
	private String trxName = "Initailize Flock";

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

	private ArrayList saleQtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList meatQtyList = new ArrayList();
	/** List of all quantities */
	// private ArrayList salePriceList = new ArrayList();
	/** List of all quantities */
	private HashMap EGG_statList = new HashMap();
	/** List of stats */
	private HashMap EGG_IssueData = new HashMap();

	/** List of issueData */

	/////////////////////////////////////////////////////////////

	public WEggProduction() {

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

		if (extraProductList != null)
			extraProductList.clear();

		if (Deletelist != null)
			Deletelist.clear();

		if (AttributeList != null)
			AttributeList.clear();

		if (AttributeValueList != null)
			AttributeValueList.clear();

		if (AttributeidList != null)
			AttributeidList.clear();

		if (FlockList != null)
			FlockList.clear();

		if (issueList != null)
			issueList.clear();

		if (A_qtyList != null)
			A_qtyList.clear();

		if (B_qtyList != null)
			B_qtyList.clear();

		if (C_qtyList != null)
			C_qtyList.clear();

		if (FlockNoList != null)
			FlockNoList.clear();

		if (SelectFlock != null)
			SelectFlock.clear();

		if (ValueList != null)
			ValueList.clear();

		if (StatButtonList != null)
			StatButtonList.clear();

		if (issueButtonList != null)
			issueButtonList.clear();

		if (crackedEggList != null)
			crackedEggList.clear();

		if (brokenCrushedEggList != null)
			brokenCrushedEggList.clear();

		if (tEggQtyList != null)
			tEggQtyList.clear();
		if (WBrEggQtyList != null)
			WBrEggQtyList.clear();

		if (flList != null)
			flList.clear();

		if (statList != null)
			statList.clear();

		if (EGG_statList != null)
			EGG_statList.clear();

		if (EGG_IssueData != null)
			EGG_IssueData.clear();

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
		row1.setStyle("background-color:#FFEFD5");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		// row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		wareHouseField.setWidth("200px");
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
		locatorField.setWidth("200px");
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
		row1.setStyle("background-color:#FFEFD5");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);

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
		wareHouseField.setWidth("200px");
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
		locatorField.setWidth("200px");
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
		row1.setStyle("background-color:#FFEFD5");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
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
		wareHouseField.setWidth("200px");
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
		locatorField.setWidth("200px");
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
		m_qtyList.clear();
		m_buttonGroups.clear();
		FlockList.clear();
		StatButtonList.clear();
		issueButtonList.clear();
		finishedProduct = "";
		statList.clear();
		extraProductList.clear();
		m_dayList.clear();
		FlockNoList.clear();
		orderList.clear();
		m_dateList.clear();
		m_nextdateList.clear();
		m_dayList1.clear();
		flList.clear();
		m_productList1.clear();
		A_qtyList.clear();
		B_qtyList.clear();
		C_qtyList.clear();
		crackedEggList.clear();
		brokenCrushedEggList.clear();
		tEggQtyList.clear();
		WBrEggQtyList.clear();
		mortalityList.clear();
		ValueList.clear();
		SelectFlock.clear();
		Deletelist.clear();
		EGG_statList.clear();
		EGG_IssueData.clear();

		saleQtyList.clear();
		meatQtyList.clear();
		// salePriceList.clear();

		// getFlock();
		grpSelectProd.setWidth("99%");
		grpSelectProd.setHeight("44%");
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

		xtaProdMainPanel.getChildren().clear();
		String title1 = "Issue product";
		Caption title = new Caption(title1);
		// xtaProdMainPanel.appendChild(title);
		xtaProdMainPanel.setWidth("70%");
		form.appendChild(xtaProdMainPanel);
		xtaProdMainPanel.setStyle(" font-style:oblique;position:absolute;top:58%; bottom: 0.1%; overflow:auto;");

		if (EGG_IssueData.size() > 0) {
			xtaProdMainPanel.appendChild(title);
			xtaProdSubPanel.appendChild(xtraproductLayout);
			xtaProdMainPanel.appendChild(xtaProdSubPanel);
			reloadproduct();
			ExtraProduct = ExtraProduct + "</table>";
		}
	}

	/**************************************************************************
	 * load MO product.
	 */
	HashMap deleteMap = new HashMap();

	private void reloadproduct() {

		ExtraProduct = ExtraProduct + "<center><font size=3><center>Consume Product Data</center></font></b></b>"
				+ "<table border='1'> <tr BGCOLOR='#F7DC6F' >" + "<td><font size=2>" + "<b>Product </b></font></td>"
				+ "<td><font size=2>Issue Product</font></td>" + "<td><font size=2>Issue Qty</font></td>"
				// + "<td><font size=2>Batch No. and Expire Data</font></td>"
				+ "</tr>";

		xtraproductRow = xtraproductRows.newRow();
		xtraproductRow.setStyle("background-color:  #b3e5fc ;font-weight:bold");
		xtraproductRow.appendCellChild(new Label("Bird Code"), 1);
		xtraproductRow.appendCellChild(new Label("Issue Product"), 4);
		xtraproductRow.appendCellChild(new Label("Issue Qty"), 1);
		// xtraproductRow.appendCellChild(new Label("Batch No. and Expire Data"), 2);
		xtraproductRow.appendCellChild(new Label("Delete"), 1);

		deleteMap.clear();

		Set entries = EGG_IssueData.entrySet();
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
				String attribute = productLine.get(3) + "";
				MProduct product = new MProduct(Env.getCtx(), xid, null); // issue
				Checkbox cb = (Checkbox) productLine.get(5);

				if (isshown == false) {

					Label MP = new Label(Pproduct.getValue());
					MP.setStyle("color: #1b4f72 ;font-weight:bold");
					xtraproductRow.appendCellChild(MP, 1);
					isshown = true;
					ExtraProduct = ExtraProduct + "<tr>" + "<td><font size=-1>" + Pproduct.getValue() + "</font></td>"
							+ "<td><font size=-1>" + product.getValue() + "_" + product.getName() + "</font></td>"
							+ "<td><center><font size=-1>" + qty + "</font><center></td>" + "<td><font size=-1>"
							+ attribute + "</font></td>" + "</tr>";
				} else {
					Label MP = new Label("");
					MP.setStyle("color: #1b4f72 ;font-weight:bold");
					xtraproductRow.appendCellChild(MP, 1);

					ExtraProduct = ExtraProduct + "<tr>" + "<td><font size=-1>" + Pproduct.getValue() + "</font></td>"
							+ "<td><font size=-1>" + product.getValue() + "_" + product.getName() + "</font></td>"
							+ "<td><center><font size=-1>" + qty + "</font><center></td>" 
							+ "</tr>";
				}

				xtraproductRow.appendCellChild(new Label(product.getValue() + "_" + product.getName()), 4); // extra
																											// product
				xtraproductRow.appendCellChild(new Label(qty + ""), 1); // extra qnty
				// if(attribute.length()>0)
				// {
				// xtraproductRow.appendCellChild(new Label(attribute), 2);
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

	/**************************************************************************
	 * load issue product as Extra product.
	 */

	private void showIssue(ArrayList extra, Vector data, MProduct prod) {
		int count = 0;
		for (int m = 0; m < extra.size(); m++) {
			xtraproductRow = xtraproductRows.newRow();
			if (count == 0) {
				xtraproductRow.appendCellChild(new Label(prod.getValue()), 1);// product
				xtraproductRow.appendCellChild(new Label(data.get(1) + ""), 1);// flock
				ExtraProduct = ExtraProduct + "<tr>" + "<td><font size=-1>" + prod.getValue() + "</font></td>"
						+ "<td><font size=-1>" + data.get(1) + "" + "</font></td>";
				count = 1;
			} else {
				xtraproductRow.appendCellChild(new Label(""), 1);// product
				xtraproductRow.appendCellChild(new Label(""), 1);// flock
				ExtraProduct = ExtraProduct + "<tr>" + "<td><font size=-1></font></td>"
						+ "<td><font size=-1></font></td>";
			}
			Vector productLine = (Vector) extra.get(m);
			int issue_prod = Integer.valueOf(productLine.get(0) + "").intValue();
			MProduct product = new MProduct(Env.getCtx(), issue_prod, null); // issue
			BigDecimal qty = (BigDecimal) productLine.get(1);
			String attribute = productLine.get(2) + "";
			xtraproductRow.appendCellChild(new Label(product.getValue() + "_" + product.getName()), 2);// issue_product
			xtraproductRow.appendCellChild(new Label(qty + ""), 1);// issue_product qty
			xtraproductRow.appendCellChild(new Label(attribute), 2);// issue_product attribute

			if (productLine.size() < 6) {
				Checkbox cb = new Checkbox();
				// cb.setImage("/images/Cancel16.png");
				cb.setSelected(false);
				cb.setEnabled(true);
				cb.addActionListener(this);
				xtraproductRow.appendCellChild(cb, 1);
				productLine.add(cb);
				extra.set(m, productLine);
				Deletelist.put(cb, data);
			} else {
				Checkbox cb = (Checkbox) productLine.get(5);
				// cb.setImage("/images/Cancel16.png");
				cb.setSelected(false);
				cb.setEnabled(true);
				cb.addActionListener(this);
				xtraproductRow.appendCellChild(cb, 1);
				Deletelist.put(cb, data);
			}

			ExtraProduct = ExtraProduct + "<td><font size=-1>" + product.getValue() + "_" + product.getName()
					+ "</font></td>" + "<td><font size=-1>" + qty + "</font></td>" + "<td><font size=-1>" + attribute
					+ "</font></td>" + "</tr>";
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
		productListPanel.setStyle("height:98%; width:100%; right:0.5%; overflow:auto");
		productListPanel.appendChild(productLayout);
		grpSelectProd.appendChild(productListPanel);
		data.clear();
		productionDate = null;
		currentFlock = "";
		BirdAge = 0;
		executeQuery(m_Locator_ID, ad_warehouse_id, ad_Org_ID);
		ValueList.clear();

		if (data != null && data.size() > 0) {
			productRow = productRows.newRow();
			productRow.setStyle(" background-color: #b3e5fc ;color:#800000; text-align:center;border-bottom:none;");

			Label lbl = new Label("Select");
			// lbl.setWidth("25px");
			lbl.setStyle("font-weight:bold");
			productRow.appendCellChild(lbl, 1);

			Label lbldate = new Label("Last Production Date");
			// lbldate.setWidth("15px");
			lbldate.setStyle("font-weight:bold");
			productRow.appendCellChild(lbldate, 2);

			Label lblday = new Label("Week-Day");
			// lblday.setWidth("15px");
			lblday.setStyle("font-weight:bold");
			productRow.appendCellChild(lblday, 1);

			Label lfl = new Label("FLock");
			//////////////// lfl.setWidth("15px");
			lfl.setStyle("font-weight:bold");
			productRow.appendCellChild(lfl, 1);

			Label lblProduct = new Label("Bird Code");
			// lblProduct.setWidth("20px");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 1);

			Label lblAvailableQty = new Label("Bird Qty");
			// lblAvailableQty.setWidth("20px");
			lblAvailableQty.setStyle("font-weight:bold");
			productRow.appendCellChild(lblAvailableQty, 1);

			Label lblEggAQty = new Label(" Egg Qty");
			// lblEggAQty.setWidth("200px");
			lblEggAQty.setStyle("font-weight:bold");
			productRow.appendCellChild(lblEggAQty, 6);
			/*
			 * Label lblcrack = new Label("Cr"); lblcrack.setWidth("20px");
			 * productRow.appendChild(lblcrack);
			 * 
			 * Label lblc = new Label("Br"); lblc.setWidth("30px");
			 * productRow.appendChild(lblc);
			 */
			Label lblegg = new Label("Total Egg");
			// lblegg.setWidth("40px");
			lblegg.setStyle("font-weight:bold");
			productRow.appendCellChild(lblegg, 1);

			Label stat = new Label("Statistic");
			// stat.setWidth("20px");
			stat.setStyle("font-weight:bold");
			productRow.appendCellChild(stat, 1);

			Label lblissue = new Label("Issue Product");
			// lblissue.setWidth("20px");
			lblissue.setStyle("font-weight:bold");
			productRow.appendCellChild(lblissue, 1);

			Label lblMortality = new Label("Mortality (Bird) Qty");
			// lblMortality.setWidth("15px");
			lblMortality.setStyle("font-weight:bold");
			productRow.appendCellChild(lblMortality, 1);

			lbl = new Label("Lame Bird Sale (Qty)");
			lbl.setStyle("font-weight:bold");
			productRow.appendCellChild(lbl, 1);

			lbl = new Label("Lame Bird Sale (KG)");
			lbl.setStyle("font-weight:bold");
			productRow.appendCellChild(lbl, 1);

			// lbl = new Label("Sale Price");
			// lbl.setStyle("font-weight:bold");
			// productRow.appendCellChild(lbl, 1);

			// ===2nd up
			productRow = productRows.newRow();
			productRow.setStyle(" background-color: #fae7ce;text-align:center;border-bottom:normal");

			productRow.appendCellChild(new Label(""), 1);
			productRow.appendCellChild(new Label(""), 2);
			productRow.appendCellChild(new Label(""), 1);
			productRow.appendCellChild(new Label(""), 1);
			productRow.appendCellChild(new Label(""), 1);
			productRow.appendCellChild(new Label(""), 1);
			Label lblA = new Label("A");
			lblA.setStyle("font-weight:bold");
			productRow.appendCellChild(lblA, 1);
			Label lblB = new Label("B");
			lblB.setStyle("font-weight:bold");
			productRow.appendCellChild(lblB, 1);
			Label lblC = new Label("C");
			lblC.setStyle("font-weight:bold");
			productRow.appendCellChild(lblC, 1);
			Label lblCr = new Label("Cr");
			lblCr.setStyle("font-weight:bold");
			productRow.appendCellChild(lblCr, 1);

			Label lblall = new Label("(Total)");
			lblall.setStyle("font-weight:bold");
			productRow.appendCellChild(lblall, 1);

			Label lblBr = new Label("Br");
			lblBr.setStyle("font-weight:bold");
			productRow.appendCellChild(lblBr, 1);
			Label lblt = new Label("(All)");
			lblt.setStyle("font-weight:bold");
			productRow.appendCellChild(lblt, 1);
			productRow.appendCellChild(new Label(""), 1);
			productRow.appendCellChild(new Label(""), 1);
			productRow.appendCellChild(new Label("(Total)"), 1);
			productRow.appendCellChild(new Label("(Total Pcs)"), 1);
			productRow.appendCellChild(new Label("(Total Kg)"), 1);
			// productRow.appendCellChild(new Label("(Total Tk)"), 1);

			FlockNoList.clear();
			for (int i = 0; i < data.size(); i++) {
				Vector productLine = (Vector) data.get(i);
				/*
				 * int prod_id= Integer.valueOf( productLine.get(1)+"").intValue(); int
				 * order_id= Integer.valueOf( productLine.get(3)+"").intValue();
				 * 
				 * Vector<Object> line = new Vector<Object>(); line.add(order_id);
				 * line.add(prod_id); orderList.add(line);
				 */
				FlockNoList.add(Integer.valueOf(productLine.get(4) + "").intValue());
				addDisplay(productLine);
			}
		}
	}
	Timestamp nextdate = null;
	private Timestamp getdatefromLastProductionDate(int productId, String flock, int m_Locator_ID,
			int m_attribtesetinstance_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp date = null;// new Timestamp(System.currentTimeMillis());

		// String sql = " select max(t_date)+1 from t_productiondata "
		String sql = "";
		// get all rows from transaction table
		sql = " select max(LastProductionDate) as MovDate,max(LastProductionDate+1) from T_LastProductionDate  " + " where  AD_Client_ID="
				+ AD_Client_ID + " AND M_Locator_ID=" + M_Locator_ID + " AND Flock='" + flock + "'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				date = rs.getTimestamp(1);
				nextdate=rs.getTimestamp(2);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
			// System.out.println("-------------ex---------------"+e.getStackTrace());
		}finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return date;
	}

	private BigDecimal findAmortizationday(int attribute_ID, int mproduct) {
		BigDecimal numofDays = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("  Select coalesce(sum(coalesce((numberofdays),0)+coalesce((age-1),0)),0) from t_amortization "
				+ " where " + " AD_Client_ID=" + AD_Client_ID + " AND AD_Org_ID=" + AD_Org_ID + " AND M_Locator_ID="
				+ M_Locator_ID + " AND M_attributesetinstance_ID=" + attribute_ID + " ");
		log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				numofDays = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp" + e.getMessage());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return numofDays;
	}

	private Timestamp getProductionInfoForProduction(int prodId, int attribsetInstanceId, String flock) {
		Timestamp date = null;
		ArrayList ProductBOM = new ArrayList();
		String egg_product_id_str = "";
		MProduct mProduct = new MProduct(Env.getCtx(), prodId, null);
		String sql1 = "SELECT M_ProductBOM_ID FROM t_M_Product_BOM WHERE M_Product_ID=" + prodId
				+ " and IsActive='Y' ORDER BY Line ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql1.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				ProductBOM.add(line);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql1.toString(), e);

		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		for (int j = 0; j < ProductBOM.size(); j++) {
			Vector productLine = (Vector) ProductBOM.get(j);
			MProduct product = new MProduct(Env.getCtx(), (int) productLine.get(0), null);
			;
			int egg_M_Product_ID = product.get_ID();
			if (egg_product_id_str.length() < 2) {
				egg_product_id_str = "" + egg_M_Product_ID;
				//System.out.println("111111111, " + egg_product_id_str);
			} else {
				egg_product_id_str = egg_product_id_str + "," + egg_M_Product_ID;
				//System.out.println("222222222222222, " + egg_product_id_str);
			}

		}
		String allowed_product_id = "";
		if (egg_product_id_str.length() > 2) 
			allowed_product_id = egg_product_id_str + "," + prodId; 
		else
			allowed_product_id = ""+prodId; 
		String sql = " select " + " to_char(max(mp.MovementDate),'YYYY-MM-DD') as movDate, to_char(max(mp.MovementDate+1),'YYYY-MM-DD') as movDate " + " from "
				+ " M_StorageOnhand s " + " join m_productionplan pp on(s.m_locator_id = pp.m_locator_id) "
				+ " join m_production mp on(pp.m_production_id = mp.m_production_id) "
				+ " join m_productionline pl on(pp.m_productionplan_id = pl.m_productionplan_id and pp.m_product_id = pl.m_product_id) "
				+ " join m_attributesetinstance att on(pl.m_attributesetinstance_id =  att.m_attributesetinstance_id) "
				+ " where " + " s.m_locator_id= " + M_Locator_ID + " AND s.m_product_id= " + prodId
				+ " AND s.m_attributesetinstance_id= " + attribsetInstanceId + " AND pp.m_product_id in ("
				+ allowed_product_id + ") " + " AND split_part(att.description,'_',1) = '" + flock + "' "
				+ " AND mp.processed = 'Y' ";
		

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);;
			rs = pstmt.executeQuery();
			while (rs.next()) {
				date = rs.getTimestamp(1);
				nextdate=rs.getTimestamp(2);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("-------getProductionInfoForProduction------ex---------------" + e.getStackTrace());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return date;
	} // getProductionInfo
	
	
	
	private Timestamp getdatefromTransaction(int productId, String flock, int m_Locator_ID,
			int m_attribtesetinstance_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp date = null;// new Timestamp(System.currentTimeMillis());
		nextdate = null;// 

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

	/**
	 * single MO Data
	 * 
	 * @param productLine
	 */
	Timestamp productionDate = null;
	String currentFlock = "";
	int BirdAge = 0;

	private void addDisplay(Vector productLine) {
		int finishedproduct_id = Integer.valueOf(productLine.get(0) + "").intValue();
		MProduct mproduct = new MProduct(Env.getCtx(), finishedproduct_id, null);
		BigDecimal Available_BirdQty = (BigDecimal) productLine.get(1);
		// int order_id= Integer.valueOf( productLine.get(3)+"").intValue();
		String flock = productLine.get(2) + "";
		String Value = productLine.get(3) + "";
		int m_attributesetinstance_id = Integer.valueOf(productLine.get(4) + "").intValue();
		MAttributeSetInstance m_AttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
				m_attributesetinstance_id, null);
		if (BirdAge == 0 || flock.compareTo(currentFlock) != 0) {
			BirdAge = 0;
			try {
				System.out.println(m_AttributeSetInstance.getDescription());
				StringTokenizer st = new StringTokenizer(m_AttributeSetInstance.getDescription(), "_");
				int count = 0;
				
				while (st.hasMoreTokens()) {
					count++;
					String day = st.nextToken();
					if (count == 5) {
						BirdAge = 0;
						break; // old flock
					}
					if (count == 2) {
						
						BirdAge = Integer.valueOf(day + "").intValue();
					}
				}
			} catch (Exception e) {
				BirdAge = 0;
				// TODO: handle exception
			}
			if (BirdAge < 1) {
				BigDecimal day = findAmortizationday(m_attributesetinstance_id, finishedproduct_id);
				BirdAge = Integer.valueOf(day + "").intValue();
			}
			if (BirdAge < 1) {
				info = " Bird Age Not Found For <br>Product (" + mproduct.getValue() + ") " + mproduct.getName();
				FDialog.error(m_WindowNo, "Error", info);
				return;
			}
		}
		if (productionDate == null || flock.compareTo(currentFlock) != 0) {
			productionDate = getdatefromLastProductionDate(finishedproduct_id, flock, M_Locator_ID,
					m_attributesetinstance_id);
			if (productionDate == null) {
				productionDate = getProductionInfoForProduction(finishedproduct_id, m_attributesetinstance_id, flock);
			}
			if (productionDate == null) { // only move one to another shed in last day
				productionDate = getdatefromTransaction(finishedproduct_id, flock, M_Locator_ID,
						m_attributesetinstance_id);
				}
			currentFlock = flock;
		}
		if (productionDate == null) {
			FDialog.error(m_WindowNo, form, "Last Production Date Not Found");
			return;
		}

		String value = productLine.get(3) + "";
		productRow = productRows.newRow();

		boolean selected = false;
		Checkbox cb = new Checkbox();
		String groupName = String.valueOf(productLine.get(0));
		Radiogroup group = (Radiogroup) m_buttonGroups.get(groupName);

		if (group == null) {
			log.fine("ButtonGroup=" + groupName);
			group = new Radiogroup();
			m_buttonGroups.put(groupName, group);
			cb.setSelected(!selected);
			cb.setEnabled(false);
			cb.addActionListener(this);
		} else {
			group.appendChild(cb);
			cb.setSelected(!selected);
			cb.setEnabled(true);
			cb.addActionListener(this);
			selected = false;
		}
		cb.addEventListener(Events.ON_CLICK, this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1); // select

		Label labeldate = new Label(productionDate.toString().substring(0, 10));
		// labeldate.setWidth("15px");
		productRow.appendCellChild(labeldate, 2); // date
		m_dateList.add(productionDate);
		m_nextdateList.add(nextdate);

		Label day = new Label();
		// day.setWidth("15px");
		// day.setValue(((BirdAge / 7) + 1) + "W - " + ((BirdAge % 7))+ "D"); //
		// week.day
		day.setValue(((BirdAge / 7)) + "W - " + ((BirdAge % 7)) + "D"); // week.day
		day.setTooltip("Week/Day");
		productRow.appendCellChild(day, 1); // day
		m_dayList.add(day);
		m_dayList1.add(BirdAge);

		Label labelfl = new Label(flock);
		// labelfl.setWidth("15px");

		labelfl.setTooltiptext(m_AttributeSetInstance.getDescription());
		productRow.appendCellChild(labelfl, 1); // flock
		flList.add(flock);

		Vector<Object> line = new Vector<Object>();
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		line.add(Env.ZERO);
		/*
		 * Vector <Object>line1 = new Vector<Object>(); line1.add(finishedproduct_id);
		 * line1.add(flock); EGG_statList.put(line1, line)
		 */

		String fkey = finishedproduct_id + "-" + flock;
		EGG_statList.put(fkey, line);

		Label labelprod = new Label(value);
		labelprod.setTooltiptext("" + mproduct.getName());
		// labelprod.setWidth("30px");
		productRow.setTooltiptext(mproduct.getName());
		productRow.appendCellChild(labelprod, 1); // product
		// productRow.setTooltip(""+mproduct.getName());
		m_productList.add(finishedproduct_id);
		ValueList.add(value);

		if (!m_productList1.contains(finishedproduct_id)) {
			m_productList1.add(finishedproduct_id);
		}
		Label m_qty = new Label();
		m_qty.setValue(Available_BirdQty + "");
		m_qty.setWidth("40px");
		productRow.appendCellChild(m_qty, 1); // available qty
		// m_qty.setReadonly(true);
		m_qtyList.add(m_qty);
		boolean isEggProduct = isEggProduct(value);

		Textbox A_qty = new Textbox();
		A_qty.setWidth("50px");
		A_qty.setEnabled(selected);
		if ((value.substring(value.length() - 3, value.length()).equals("999")) && isEggProduct) {
			A_qty.setEnabled(!selected);
			// total.setEnabled(true);
		}
		A_qty.setValue("0");
		productRow.appendCellChild(A_qty, 1); // AQTy
		// A_qty.setEnabled(selected);
		A_qty.addEventListener(Events.ON_OK, this);
		A_qty.addEventListener(Events.ON_CHANGE, this);
		A_qtyList.add(A_qty);

		Textbox B_qty = new Textbox();
		B_qty.setWidth("50px");
		B_qty.setEnabled(selected);
		if ((value.substring(value.length() - 3, value.length()).equals("999")) && isEggProduct) {
			B_qty.setEnabled(!selected);
			// total.setEnabled(true);
		}
		B_qty.setValue("0");
		productRow.appendCellChild(B_qty, 1); // BQTy
		// B_qty.setEnabled(selected);
		B_qty.addEventListener(Events.ON_OK, this);
		B_qty.addEventListener(Events.ON_CHANGE, this);
		B_qtyList.add(B_qty);

		Textbox C_qty = new Textbox();
		C_qty.setWidth("50px");
		C_qty.setEnabled(selected);
		if ((value.substring(value.length() - 3, value.length()).equals("999")) && isEggProduct) {
			C_qty.setEnabled(!selected);
			// total.setEnabled(true);
		}
		C_qty.setValue("0");
		productRow.appendCellChild(C_qty, 1); // cQTy
		// C_qty.setEnabled(selected);
		C_qty.addEventListener(Events.ON_OK, this);
		C_qty.addEventListener(Events.ON_CHANGE, this);
		C_qtyList.add(C_qty);

		Textbox crackedEgg = new Textbox();
		crackedEgg.setWidth("50px");
		crackedEgg.setEnabled(selected);
		if ((value.substring(value.length() - 3, value.length()).equals("999")) && isEggProduct) {
			crackedEgg.setEnabled(!selected);
			// total.setEnabled(true);
		}
		crackedEgg.setValue("0");
		productRow.appendCellChild(crackedEgg, 1); // crackedEgg
		// crackedEgg.setReadonly(true);
		crackedEgg.addEventListener(Events.ON_OK, this);
		crackedEgg.addEventListener(Events.ON_CHANGE, this);
		crackedEggList.add(crackedEgg);

		Label wBR_qty = new Label();
		wBR_qty.setValue("0.0");
		wBR_qty.setWidth("40px");
		wBR_qty.setStyle("color: #000080;font-weight:bold");
		productRow.appendCellChild(wBR_qty, 1); // total egg qty
		// tEggQty.setEnabled(false);
		WBrEggQtyList.add(wBR_qty);

		Textbox brokenCrushedEgg = new Textbox();
		brokenCrushedEgg.setWidth("50px");
		brokenCrushedEgg.setEnabled(selected);
		if ((value.substring(value.length() - 3, value.length()).equals("999")) && isEggProduct) {
			brokenCrushedEgg.setEnabled(!selected);
			// total.setEnabled(true);
		}
		brokenCrushedEgg.setValue("0");
		productRow.appendCellChild(brokenCrushedEgg, 1); // brokenCrushedEgg
		// brokenCrushedEgg.setReadonly(true);
		brokenCrushedEgg.addEventListener(Events.ON_OK, this);
		brokenCrushedEgg.addEventListener(Events.ON_CHANGE, this);
		brokenCrushedEggList.add(brokenCrushedEgg);

		Label t_qty = new Label();
		t_qty.setValue("0.0");
		t_qty.setWidth("40px");
		t_qty.setStyle("color: #000080;font-weight:bold");
		productRow.appendCellChild(t_qty, 1); // total egg qty
		// tEggQty.setEnabled(false);
		tEggQtyList.add(t_qty);

		Button addButton = new Button("Add");
		// addButton.setImage(ThemeManager.getThemeResource("images/New16.png"));
		addButton.setStyle("color: #1b4f72 ;font-weight:bold");
		addButton.setWidth("60px");
		addButton.setEnabled(!selected);
		productRow.appendCellChild(addButton, 1);
		addButton.addActionListener(this);
		StatButtonList.add(addButton);

		Button addp = new Button("Issue");
		// addp.setImage(ThemeManager.getThemeResource("images/Save16.png"));
		addp.setStyle("color: Green ;font-weight:bold");
		addp.setWidth("60px");
		addp.setEnabled(!selected);
		productRow.appendCellChild(addp, 1);
		addp.addActionListener(this);
		issueButtonList.add(addp);

		Textbox mortality = new Textbox();
		mortality.setWidth("50px");
		mortality.setEnabled(!selected);
		mortality.setValue("0");
		productRow.appendCellChild(mortality, 1); // mortality
		// mortality.setReadonly(true);
		mortalityList.add(mortality);

		Textbox saleQty = new Textbox();
		saleQty.setWidth("50px");
		saleQty.setEnabled(!selected);
		saleQty.setValue("0");
		productRow.appendCellChild(saleQty, 1); // saleQty
		// mortality.setReadonly(true);
		saleQtyList.add(saleQty);

		Textbox meatQty = new Textbox();
		meatQty.setWidth("50px");
		meatQty.setEnabled(!selected);
		meatQty.setValue("0");
		productRow.appendCellChild(meatQty, 1); // meatQty
		// mortality.setReadonly(true);
		meatQtyList.add(meatQty);

		// Textbox pricebox = new Textbox();
		// pricebox.setWidth("50px");
		// pricebox.setEnabled(!selected);
		// pricebox.setValue("0");
		// productRow.appendCellChild(pricebox, 1); // mortality
		// salePriceList.add(pricebox);
	}

	private Timestamp getProductionDate(int m_Locator_ID, int ad_warehouse_id, int aD_Org_ID, int finishedproduct_id,
			String flock, int day, int m_attributesetinstance_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp date = null;

		String sql = "	select t_date+1 " + "	from t_productiondata " + "	where ad_org_id=" + aD_Org_ID
				+ " and m_locator_id=" + m_Locator_ID + "	and description = 'EggProductionDataEntry' "
				+ "	and m_product_id = " + finishedproduct_id + "	and flock= '" + flock.trim() + "'"
				+ " and m_attributesetinstance_id = " + m_attributesetinstance_id + "	and day= " + day;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				date = rs.getTimestamp(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return date;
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
		data.clear();
		String sql = "	select sum(coalesce( qtyonhand ,0)) AS avlQty, "
				+ "	prod.value, split_part(atr.description,'_',1) as flock,m.m_product_id,m.m_attributesetinstance_id "
				+ "	from m_storageonhand m  join m_product prod on( m.m_product_id= prod.m_product_id) "
				+ "	join m_attributesetinstance atr on( m.m_attributesetinstance_id= atr.m_attributesetinstance_id) "
				+ "	where m.ad_org_id=" + ad_Org_ID + " and m.m_locator_id= " + m_Locator_ID + ""
				+ "	and substring(prod.value,4,6)='999' and m.qtyonhand>0 and m.m_attributesetinstance_id >0 "
				+ "	group by flock,prod.value,m.m_product_id,m.m_attributesetinstance_id "
				+ "	order by flock,prod.value ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(4)); // prod_id
				line.add(rs.getBigDecimal(1).setScale(0, BigDecimal.ROUND_HALF_EVEN)); // avlqnty
				line.add(rs.getString(3));// flock
				line.add(rs.getString(2));// value-->'999'
				line.add(rs.getInt(5));// m_attributesetinstance_id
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
			boolean processed = checkPreviousEntry(AD_Org_ID, M_Locator_ID, ad_warehouse_id);

			if (!processed) {
				FDialog.error(m_WindowNo, form, "Previous Entry is not permitted yet.");
				return;
			}

			createMainPanel();
			enableOK();
			// }
		} else if (source == wareHouseField) {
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
		} else if (source instanceof Textbox) {
			if ((A_qtyList.contains(source))) {
				int loc = A_qtyList.indexOf(source);
				Textbox A_qty = (Textbox) A_qtyList.get(loc);
				Textbox B_qty = (Textbox) B_qtyList.get(loc);
				Textbox C_qty = (Textbox) C_qtyList.get(loc);
				Textbox Crack_qty = (Textbox) crackedEggList.get(loc);
				Textbox brk_qty = (Textbox) brokenCrushedEggList.get(loc);
				Label t_qty = (Label) tEggQtyList.get(loc);
				Label WBr_qty = (Label) WBrEggQtyList.get(loc);

				Label avlqty = (Label) m_qtyList.get(loc);
				try {
					BigDecimal A = new BigDecimal(A_qty.getValue());
					A = A.setScale(0, BigDecimal.ROUND_UNNECESSARY);
					A_qty.setValue(A + "");
				} catch (Exception e2) {
					A_qty.setValue(Env.ZERO + "");
				}
				BigDecimal A = new BigDecimal(A_qty.getValue());
				if (A.signum() == -1) {
					A_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "A-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal B = new BigDecimal(B_qty.getValue());
				if (B.signum() == -1) {
					B_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "B-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal C = new BigDecimal(C_qty.getValue());
				if (C.signum() == -1) {
					C_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "C-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal Cr = new BigDecimal(Crack_qty.getValue());
				if (Cr.signum() == -1) {
					Crack_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Crack-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal br_qty = new BigDecimal(brk_qty.getValue());
				if (br_qty.signum() == -1) {
					brk_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Broken-Egg Qty Negative Not Allow");
					return;
				}

				BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
						.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
								.add(new BigDecimal(brk_qty.getValue()));

				if (((new BigDecimal(A_qty.getValue()).compareTo(new BigDecimal(avlqty.getValue()))) == 1)
						|| (t.compareTo(new BigDecimal(avlqty.getValue())) == 1)) {
					A_qty.setValue(Env.ZERO + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "A-Egg Qty Should Not Be Greater Than Bird Qty");
				} else {
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
				}
			} else if ((B_qtyList.contains(source))) {
				int loc = B_qtyList.indexOf(source);
				Textbox A_qty = (Textbox) A_qtyList.get(loc);
				Textbox B_qty = (Textbox) B_qtyList.get(loc);
				Textbox C_qty = (Textbox) C_qtyList.get(loc);
				Textbox Crack_qty = (Textbox) crackedEggList.get(loc);
				Textbox brk_qty = (Textbox) brokenCrushedEggList.get(loc);
				Label t_qty = (Label) tEggQtyList.get(loc);
				Label avlqty = (Label) m_qtyList.get(loc);
				Label WBr_qty = (Label) WBrEggQtyList.get(loc);
				BigDecimal A = new BigDecimal(A_qty.getValue());
				try {
					BigDecimal B = new BigDecimal(B_qty.getValue());
					B = B.setScale(0, BigDecimal.ROUND_UNNECESSARY);
					B_qty.setValue(B + "");
				} catch (Exception e2) {
					B_qty.setValue(Env.ZERO + "");
				}
				if (A.signum() == -1) {
					A_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "A-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal B = new BigDecimal(B_qty.getValue());
				if (B.signum() == -1) {
					B_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "B-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal C = new BigDecimal(C_qty.getValue());
				if (C.signum() == -1) {
					C_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "C-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal Cr = new BigDecimal(Crack_qty.getValue());
				if (Cr.signum() == -1) {
					Crack_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Crack-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal br_qty = new BigDecimal(brk_qty.getValue());
				if (br_qty.signum() == -1) {
					brk_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Broken-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
						.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
								.add(new BigDecimal(brk_qty.getValue()));

				if (((new BigDecimal(B_qty.getValue()).compareTo(new BigDecimal(avlqty.getValue()))) == 1)
						|| (t.compareTo(new BigDecimal(avlqty.getValue())) == 1)) {
					B_qty.setValue(Env.ZERO + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					t_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "B-Egg Qty Should Not Be Greater Than Bird Qty");
				} else {
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
				}
			} else if ((C_qtyList.contains(source))) {
				int loc = C_qtyList.indexOf(source);
				Textbox A_qty = (Textbox) A_qtyList.get(loc);
				Textbox B_qty = (Textbox) B_qtyList.get(loc);
				Textbox C_qty = (Textbox) C_qtyList.get(loc);
				Textbox Crack_qty = (Textbox) crackedEggList.get(loc);
				Textbox brk_qty = (Textbox) brokenCrushedEggList.get(loc);
				Label t_qty = (Label) tEggQtyList.get(loc);
				Label WBr_qty = (Label) WBrEggQtyList.get(loc);
				Label avlqty = (Label) m_qtyList.get(loc);
				try {
					BigDecimal A = new BigDecimal(C_qty.getValue());
					A = A.setScale(0, BigDecimal.ROUND_UNNECESSARY);
					C_qty.setValue(A + "");
				} catch (Exception e2) {
					C_qty.setValue(Env.ZERO + "");
				}
				BigDecimal A = new BigDecimal(A_qty.getValue());
				if (A.signum() == -1) {
					A_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "A-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal B = new BigDecimal(B_qty.getValue());
				if (B.signum() == -1) {
					B_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "B-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal C = new BigDecimal(C_qty.getValue());
				if (C.signum() == -1) {
					C_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "C-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal Cr = new BigDecimal(Crack_qty.getValue());
				if (Cr.signum() == -1) {
					Crack_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Crack-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal br_qty = new BigDecimal(brk_qty.getValue());
				if (br_qty.signum() == -1) {
					brk_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Broken-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
						.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
								.add(new BigDecimal(brk_qty.getValue()));

				if (((new BigDecimal(C_qty.getValue()).compareTo(new BigDecimal(avlqty.getValue()))) == 1)
						|| (t.compareTo(new BigDecimal(avlqty.getValue())) == 1)) {
					C_qty.setValue(Env.ZERO + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "C-Egg Qty Should Not Be Greater Than Bird Qty");
				} else {
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
				}
			} else if ((crackedEggList.contains(source))) {
				int loc = crackedEggList.indexOf(source);
				Textbox A_qty = (Textbox) A_qtyList.get(loc);
				Textbox B_qty = (Textbox) B_qtyList.get(loc);
				Textbox C_qty = (Textbox) C_qtyList.get(loc);
				Textbox Crack_qty = (Textbox) crackedEggList.get(loc);
				Textbox brk_qty = (Textbox) brokenCrushedEggList.get(loc);
				Label t_qty = (Label) tEggQtyList.get(loc);
				Label WBr_qty = (Label) WBrEggQtyList.get(loc);
				Label avlqty = (Label) m_qtyList.get(loc);
				try {
					BigDecimal A = new BigDecimal(Crack_qty.getValue());
					A = A.setScale(0, BigDecimal.ROUND_UNNECESSARY);
					Crack_qty.setValue(A + "");
				} catch (Exception e2) {
					Crack_qty.setValue(Env.ZERO + "");
				}
				BigDecimal A = new BigDecimal(A_qty.getValue());
				if (A.signum() == -1) {
					A_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "A-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal B = new BigDecimal(B_qty.getValue());
				if (B.signum() == -1) {
					B_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "B-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal C = new BigDecimal(C_qty.getValue());
				if (C.signum() == -1) {
					C_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "C-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal Cr = new BigDecimal(Crack_qty.getValue());
				if (Cr.signum() == -1) {
					Crack_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Crack-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal br_qty = new BigDecimal(brk_qty.getValue());
				if (br_qty.signum() == -1) {
					brk_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Broken-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
						.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
								.add(new BigDecimal(brk_qty.getValue()));

				if (((new BigDecimal(Crack_qty.getValue()).compareTo(new BigDecimal(avlqty.getValue()))) == 1)
						|| (t.compareTo(new BigDecimal(avlqty.getValue())) == 1)) {
					Crack_qty.setValue(Env.ZERO + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Crack-Egg Qty Should Not Be Greater Than Bird Qty");
				} else {
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
				}
			} else if ((brokenCrushedEggList.contains(source))) {
				int loc = brokenCrushedEggList.indexOf(source);
				Textbox A_qty = (Textbox) A_qtyList.get(loc);
				Textbox B_qty = (Textbox) B_qtyList.get(loc);
				Textbox C_qty = (Textbox) C_qtyList.get(loc);
				Textbox Crack_qty = (Textbox) crackedEggList.get(loc);
				Textbox brk_qty = (Textbox) brokenCrushedEggList.get(loc);
				Label t_qty = (Label) tEggQtyList.get(loc);
				Label WBr_qty = (Label) WBrEggQtyList.get(loc);
				Label avlqty = (Label) m_qtyList.get(loc);
				try {
					BigDecimal A = new BigDecimal(brk_qty.getValue());
					A = A.setScale(0, BigDecimal.ROUND_UNNECESSARY);
					brk_qty.setValue(A + "");
				} catch (Exception e2) {
					brk_qty.setValue(Env.ZERO + "");
				}
				BigDecimal A = new BigDecimal(A_qty.getValue());
				if (A.signum() == -1) {
					A_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "A-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal B = new BigDecimal(B_qty.getValue());
				if (B.signum() == -1) {
					B_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "B-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal C = new BigDecimal(C_qty.getValue());
				if (C.signum() == -1) {
					C_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "C-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal Cr = new BigDecimal(Crack_qty.getValue());
				if (Cr.signum() == -1) {
					Crack_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Crack-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal br_qty = new BigDecimal(brk_qty.getValue());
				if (br_qty.signum() == -1) {
					brk_qty.setValue(Env.ZERO + "");
					BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Broken-Egg Qty Negative Not Allow");
					return;
				}
				BigDecimal t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
						.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
								.add(new BigDecimal(brk_qty.getValue()));

				if (((new BigDecimal(brk_qty.getValue()).compareTo(new BigDecimal(avlqty.getValue()))) == 1)
						|| (t.compareTo(new BigDecimal(avlqty.getValue())) == 1)) {
					brk_qty.setValue(Env.ZERO + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()))
									.add(new BigDecimal(brk_qty.getValue()));
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
					FDialog.error(m_WindowNo, "Error", "Broken/Crushed-Egg Qty Should Not Be Greater Than Bird Qty");
				} else {
					t_qty.setValue(t + "");
					t = (new BigDecimal(C_qty.getValue()).add(new BigDecimal(A_qty.getValue()))
							.add(new BigDecimal(B_qty.getValue()))).add(new BigDecimal(Crack_qty.getValue()));
					WBr_qty.setValue(t + "");
				}
			}

		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();
			int AmotizationProduction_id = 0;
			if (btnName != null && btnName.equals("btnOk")) {
				if (isEntered) {
					//return;
				} else {
					isEntered = true;
				}
				check(); // checkingStart
			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			} else if (StatButtonList.contains(source)) {
				int loc = StatButtonList.indexOf(source);
				int m_product_id = m_productList.get(loc);
				String flock = flList.get(loc) + "";
				String key = m_product_id + "-" + flock; // flock wise product key

				Vector list = new Vector();
				if (EGG_statList.containsKey(key))
					list = (Vector) EGG_statList.get(key);

				WAddStatisticsEggProduction vad = new WAddStatisticsEggProduction(m_WindowNo, key, list);

				vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {

						if (vad.getList() != null && vad.getList().size() > 0)
							EGG_statList.put(key, vad.getList());

						System.out.println(EGG_statList);
					}
				});
			} else if (issueButtonList.contains(source)) {
				int loc = issueButtonList.indexOf(source);
				int m_product_id = m_productList.get(loc);
				String flock = flList.get(loc) + "";

				String key = m_product_id + "-" + flock + ""; // flock wise product key

				ArrayList list = new ArrayList();
				if (EGG_IssueData.containsKey(key))
					list = (ArrayList) EGG_IssueData.get(key);

				ArrayList allissuelist = new ArrayList(EGG_IssueData.values());

				WAddIssueProductDailyData vad = new WAddIssueProductDailyData(m_WindowNo, list, AD_Org_ID, M_Locator_ID,
						ad_warehouse_id, m_product_id, allissuelist);

				vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {

						if (vad.getList() != null && vad.getList().size() > 0)
							EGG_IssueData.put(key, vad.getList());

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
		/*
		 * String sql = "select t.isProcessed ,max(t.day)" +" from pp_order p "
		 * +" join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
		 * +" where p.m_warehouse_id ="+ad_warehouse_id +" and p.docstatus ='CO' "
		 * +" and p.ad_client_id= "+AD_Client_ID +" and p.AD_Org_ID= "+AD_Org_ID
		 * +" and p.m_locator_id= "+M_Locator_ID
		 * +" and t.description ='EggProductionDataEnrty' "; //
		 * +" and t.day = (select max(day) from  pp_order p join t_productiondata t " //
		 * +" on(p.pp_order_id=t.pp_order_id)) ";
		 */
		String sql = "select t.isProcessed ,t.day" + " from t_productiondata t  " + " where  t.ad_client_id= "
				+ AD_Client_ID + " and t.AD_Org_ID= " + AD_Org_ID + " and t.m_locator_id= " + M_Locator_ID
				+ " and t.description ='EggProductionDataEntry' ";
		// + " group by t.isprocessed " ;

		// System.out.println("sql"+sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				processedEntry = rs.getBoolean(1);
				if (processedEntry == false) {
					return processedEntry;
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
		return processedEntry;
	}

	String confirmation = "";
	HashMap issueProductTotal = new HashMap();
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
		if (ad_warehouse_id == -1) {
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
		if (M_Locator_ID == -1) {
			FDialog.error(m_WindowNo, form, "Select Locator.");
			isEntered = false;
			return;
		}
		confirmation = "<br><b><font size=3><center>Confirm Production<center></font></b>"
				+ "<center><font size=3><center>Egg Production draft Data</center></font></b></b>" + "<table border='1'>"
				+ "<tr BGCOLOR='#f7f9fa'>" + "<td><font size=1>Product</font></td>"
				+ "<td><font size=1>light hrs</font></td>" + "<td><font size=1>Wtr Cnsmp </font></td>"
				+ "<td><font size=1>Max. Temp.t</font></td>" + "<td><font size=1>Min. Temp.</font></td>"
				+ "<td><font size=1>Body Weight</font></td>" + "<td><font size=1>Uniformity</font></td>"
				+ "<td><font size=1>Egg Weight</font></td>" + "<td><font size=1>Egg (A)</font></td>"
				+ "<td><font size=1>Egg (B)</font></td>" + "<td><font size=1>Egg (C)</font></td>"
				+ "<td><font size=1>Egg (Cr)</font></td>" + "<td><font size=1>Egg (Br)</font></td>"
				+ "<td><font size=1>Available Bird Qty</font></td>"
				+ "<td><font size=1>Mortality (Bird) Qty</font></td>"
				+ "<td><font size=1>Lame Bird Sale Qty (Total Pcs)</font></td>"
				+ "<td><font size=1>Lame Bird Sales In KG (Total Kg)</font></td>"
				+ "<td><font size=1>Next Day Bird Qty</font></td>"

				+ "</tr>";
		int birdcount = 0;
		String Cat = "";
		String checkProductName = "";
		String confirmationFeed = " ";
		String mortalitymsg="";
		String bodymsg="";
		String weeklybodymsg ="";
		issueProductTotal.clear();
		BigDecimal total_A = Env.ZERO;
		BigDecimal total_B = Env.ZERO;
		BigDecimal total_C = Env.ZERO;
		BigDecimal total_Cr = Env.ZERO;
		BigDecimal total_Br = Env.ZERO;
		BigDecimal total_BQty = Env.ZERO;
		BigDecimal total_MQty = Env.ZERO;
		BigDecimal total_SQty = Env.ZERO;
		BigDecimal total_MeQty = Env.ZERO;
		BigDecimal total_RQty = Env.ZERO;
		boolean BodyWeightFound=false;
		for (int loc = 0; loc < m_selectionList.size(); loc++) {
			// int loc=0;
			if (isSelectionSelected(m_selectionList.get(loc))) {
				
				Timestamp date = (Timestamp) m_nextdateList.get(loc);
				Timestamp currentdate = (Timestamp) m_dateList.get(loc);
				BigDecimal DAYS=date_Check(currentdate,date);
				if(DAYS.compareTo(Env.ONE)!=0) {
					FDialog.error(m_WindowNo, form, "Current Date and Next Date Mismatch.");
					isEntered = false;
					return;
				}
				birdcount = birdcount + 1;
				int finishedProduct_id = m_productList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), finishedProduct_id, null);
				Cat = mproduct.getM_Product_Category().getName();
				checkProductName=mproduct.getName();
				Vector statInfo = new Vector();
				Vector productLine = (Vector) data.get(loc);
				BigDecimal Available_BirdQty = (BigDecimal) productLine.get(1);

				Textbox mortalityox = (Textbox) mortalityList.get(loc);
				try {
					BigDecimal A = new BigDecimal(mortalityox.getValue());
				} catch (Exception e2) {
					mortalityox.setValue(Env.ZERO + "");
				}
				BigDecimal mortalityQty = new BigDecimal(mortalityox.getValue());
				if (mortalityQty.signum() == -1) {
					FDialog.error(m_WindowNo, form, "Negative Mortality Qty Not Allow" + "<br> Product: "
							+ mproduct.getValue() + "-" + mproduct.getName());
					isEntered = false;
					return;
				}
				if (mortalityQty.compareTo(new BigDecimal(49))==1) {
					if(mortalitymsg.length()<2) {
						mortalitymsg="<br><br>Mortality Warning<br>------------------------";
					}
					mortalitymsg=mortalitymsg+"<br> Mortality Qty "+mortalityQty+" is too High for Line "+mproduct.getValue()+"-"+mproduct.getName()+"";
				}
				total_MQty = total_MQty.add(mortalityQty);
				Textbox salebox = (Textbox) saleQtyList.get(loc);
				try {
					BigDecimal A = new BigDecimal(salebox.getValue());
				} catch (Exception e2) {
					salebox.setValue(Env.ZERO + "");
				}
				BigDecimal saleQty = new BigDecimal(salebox.getValue());
				if (saleQty.signum() == -1) {
					FDialog.error(m_WindowNo, form, "Negative sales Qty Not Allow" + "<br> Product: "
							+ mproduct.getValue() + "-" + mproduct.getName());
					isEntered = false;
					return;
				}
				total_SQty = total_SQty.add(saleQty);
				if (Available_BirdQty.compareTo(mortalityQty.add(saleQty)) == -1) {
					FDialog.error(m_WindowNo, form, "mortalityQty+saleQty Should Less Or Equal Available Bird Qty."
							+ "<br> Product: " + mproduct.getValue() + "-" + mproduct.getName());
					isEntered = false;
					return;
				}
				int m_attributesetID1 = (Integer) FlockNoList.get(loc);
				total_BQty = total_BQty.add(Available_BirdQty);
				BigDecimal qty1 = Available_BirdQty;
				MProduct product1 = new MProduct(Env.getCtx(), finishedProduct_id, null); // issue
				BigDecimal isAvailqnty1 = checkqnty(finishedProduct_id, m_attributesetID1, AD_Org_ID, M_Locator_ID,
						ad_warehouse_id);

				if (isAvailqnty1.compareTo(qty1) < 0) {
					String mes = "Insufficient inventory for " + product1.getValue() + "_" + product1.getName()
							+ "<br> Saved Qty= " + qty1 + "<br> Available Now= " + isAvailqnty1;
					FDialog.info(m_WindowNo, form, mes);
					isEntered = false;
					return;
				}
				Textbox meatbox = (Textbox) meatQtyList.get(loc);
				try {
					BigDecimal A = new BigDecimal(meatbox.getValue());
				} catch (Exception e2) {
					meatbox.setValue(Env.ZERO + "");
				}
				BigDecimal meatQty = new BigDecimal(meatbox.getValue());
				total_MeQty = total_MeQty.add(meatQty);
				BigDecimal remQty = Available_BirdQty.subtract(mortalityQty.add(saleQty));
				total_RQty = total_RQty.add(remQty);
				/*
				 * Textbox pricebox = (Textbox) salePriceList.get(loc); try { BigDecimal A = new
				 * BigDecimal(pricebox.getValue()); } catch (Exception e2) {
				 * pricebox.setValue(Env.ZERO + ""); } BigDecimal saleprice = new
				 * BigDecimal(pricebox.getValue());
				 */
				if (saleQty.compareTo(Env.ZERO) == 1) {
					if (meatQty.signum() != 1) {
						FDialog.error(m_WindowNo, form, "Converted MeatQty Should be Grater than Zero."
								+ "<br> Product: " + mproduct.getValue() + "-" + mproduct.getName());
						isEntered = false;
						return;
					}
					/*
					 * if (saleprice.signum() != 1) { FDialog.error(m_WindowNo, form,
					 * "Sales Price Should be Grater than Zero." + "<br> Product: " +
					 * mproduct.getValue() + "-" + mproduct.getName()); isEntered = false; return; }
					 */
				}

				String flock = flList.get(loc) + "";

				String data = finishedProduct_id + "-" + flock;

				if (EGG_statList.containsKey(data)) {
					statInfo = (Vector) EGG_statList.get(data);
					
					BigDecimal light =Env.ZERO;
					BigDecimal water = Env.ZERO;
					BigDecimal maxt =Env.ZERO;
					BigDecimal mint =Env.ZERO;
					BigDecimal body =Env.ZERO;
					BigDecimal uniform =Env.ZERO;
					BigDecimal eggweight =Env.ZERO;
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
					
					try {
						eggweight = new BigDecimal(statInfo.get(6) + "");
					} catch (Exception e) {
						// TODO: handle exception
						String mes = "egg weight Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if(eggweight.signum()==-1) {
						String mes = "egg weight Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}

					Textbox A_qty = (Textbox) A_qtyList.get(loc);
					Textbox B_qty = (Textbox) B_qtyList.get(loc);
					Textbox C_qty = (Textbox) C_qtyList.get(loc);
					Textbox Crack_qty = (Textbox) crackedEggList.get(loc);
					Textbox brk_qty = (Textbox) brokenCrushedEggList.get(loc);
					BigDecimal A = new BigDecimal(A_qty.getValue());
					BigDecimal B = new BigDecimal(B_qty.getValue());
					BigDecimal C = new BigDecimal(C_qty.getValue());
					BigDecimal Cr = new BigDecimal(Crack_qty.getValue());
					BigDecimal Br = new BigDecimal(brk_qty.getValue());
					total_A = total_A.add(A);
					total_B = total_B.add(B);
					total_C = total_C.add(C);
					total_Cr = total_Cr.add(Cr);
					total_Br = total_Br.add(Br);
					/*
					 * + "<td><font size=1>Egg (A)</font></td>" +
					 * "<td><font size=1>Egg (B)</font></td>" +
					 * "<td><font size=1>Egg (C)</font></td>" +
					 * "<td><font size=1>Egg (Cr)</font></td>" +
					 * "<td><font size=1>Egg (Br)</font></td>" +
					 * "<td><font size=1>Available Bird Qty</font></td>" +
					 * "<td><font size=1>Mortality (Bird) Qty</font></td>" +
					 * "<td><font size=1>Lame Bird Sale Qty (Total Pcs)</font></td>" +
					 * "<td><font size=1>Lame Bird Sales In KG (Total Kg)</font></td>" +
					 * "<td><font size=1>Next Day Bird Qty</font></td>"
					 */

					confirmation = confirmation + "<tr>" + "<td><font size=2>" + mproduct.getValue() + "</font></td>"
							+ "<td><font size=2>" + light + "</font></td>" + "<td><font size=2>" + water
							+ "</font></td>" + "<td><font size=2>" + maxt + "</font></td>" + "<td><font size=2>" + mint
							+ "</font></td>" + "<td><font size=2>" + body + "</font></td>" + "<td><font size=2>"
							+ uniform + "</font></td>" + "<td><font size=2>" + eggweight + "</font></td>"
							+ "<td><font size=2>" + A + "</font></td>" + "<td><font size=2>" + B + "</font></td>"
							+ "<td><font size=2>" + C + "</font></td>" + "<td><font size=2>" + Cr + "</font></td>"
							+ "<td><font size=2>" + Br + "</font></td>" + "<td><font size=2>" + Available_BirdQty
							+ "</font></td>" + "<td><font size=2>" + mortalityox.getValue() + "</font></td>"
							+ "<td><font size=2>" + salebox.getValue() + "</font></td>" + "<td><font size=2>"
							+ meatbox.getValue() + "</font></td>" + "<td><font size=2>" + remQty + "</font></td>"
							/*
							 * + "<td><font size=2>"+move.getValue()+"</font></td>" +
							 * "<td><font size=2>"+sale.getValue()+"</font></td>"
							 */ + "</tr>";
				}
				if (EGG_IssueData.containsKey(data)) {
					boolean hasFeed = false;
					ArrayList extraProductList = (ArrayList) EGG_IssueData.get(data);

					if (extraProductList.size() > 0) {
						for (int k = 0; k < extraProductList.size(); k++) {
							BigDecimal isAvailqnty = Env.ZERO;
							Vector productLine1 = (Vector) extraProductList.get(k);
							int issueProduct_id = Integer.valueOf(productLine1.get(1) + "").intValue(); // issue
							BigDecimal qty = (BigDecimal) productLine1.get(2);
							int attrributesetinstance_id = Integer.valueOf(productLine1.get(4) + "").intValue();
							MProduct issueProduct = new MProduct(Env.getCtx(), issueProduct_id, null); // issue
							int M_Product_Category_ID = issueProduct.getM_Product_Category_ID();
							MProductCategory mProductCategory = MProductCategory.get(ctx, M_Product_Category_ID);
							int parentCategoryId = mProductCategory.getM_Product_Category_Parent_ID();
							MProductCategory mProductParentCategory = MProductCategory.get(ctx, parentCategoryId);
							String productParentCategory = mProductParentCategory.getValue();
							if (productParentCategory != null && productParentCategory.equals("Feed")) {
								hasFeed = true;
								;
							}
							if (issueProductTotal.containsKey(issueProduct_id)) {
								BigDecimal qtypre = (BigDecimal) issueProductTotal.get(issueProduct_id);
								qtypre = qtypre.add(qty);
								issueProductTotal.put(issueProduct_id, qtypre);
							} else {
								issueProductTotal.put(issueProduct_id, qty);
							}

						}
					}
					if (!hasFeed) {
						if(confirmationFeed.length()<2) {
							confirmationFeed="Feed Warning<br>------------------------";
							}
						confirmationFeed = confirmationFeed + "<br>No feed Entry Found for " + mproduct.getValue() + "-"
								+ mproduct.getName();
						// FDialog.warn(m_WindowNo, form, "Error", "No feed for
						// "+mproduct.getValue()+"-"+mproduct.getName()+"");
					}
				} else {
					if(confirmationFeed.length()<2) {
						confirmationFeed="Feed Warning<br>------------------------";
						}
					confirmationFeed = confirmationFeed + "<br>No feed Entry Found for " + mproduct.getValue() + "-"
							+ mproduct.getName();
					// FDialog.warn(m_WindowNo, form, "Error", "No feed for
					// "+mproduct.getValue()+"-"+mproduct.getName()+".");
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
				FDialog.warn(m_WindowNo, form, "Error", "Insufficient inventory for " + issueProduct.getValue() + "_"
						+ issueProduct.getName() + ",Can not continue.");

			}
		}
//		if (Cat.compareTo("BroilerGPProduction") == 0) {// rifat blocked 31 Aug
//			if (birdcount != 4) {// BroilerGPGrowing
//				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 4 For GPProduction");
//				isEntered = false;
//				return;
//			}
//		}
		
		if (Cat.compareTo("BroilerGPProduction") == 0) {// rifat Added 31 Aug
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
		else if (Cat.compareTo("BroilerPProduction") == 0) {
			if (birdcount != 2) {// BroilerGPGrowing
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 2 For PProduction");
				isEntered = false;
				return;
			}
		} else if (Cat.compareTo("LayerPProduction") == 0) {
			if (birdcount != 2) {// BroilerGPGrowing
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 2 For LayerPProduction");
				isEntered = false;
				return;
			}
		} else if (Cat.compareTo("LayerCProduction") == 0) {
			if (birdcount != 1) {// LayerCProduction
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 2 For LayerCProduction");
				isEntered = false;
				return;
			}
		} else {
			FDialog.info(m_WindowNo, form, "Bird catagory Unknown");
			isEntered = false;
			return;
		}
		confirmation = confirmation + "<tr BGCOLOR='#48d229'>" + "<td><font size=3>" + "Total: " + "</font></td>"
				+ "<td><font size=2>" + " " + "</font></td>" + "<td><font size=2>" + " " + "</font></td>"
				+ "<td><font size=2>" + " " + "</font></td>" + "<td><font size=2>" + " " + "</font></td>"
				+ "<td><font size=2>" + " " + "</font></td>" + "<td><font size=2>" + "</font></td>" + "</font></td>"
				+ "<td><font size=2>" + "</font></td>" + "<td><font size=2>" + total_A.setScale(0, RoundingMode.FLOOR)
				+ "</font></td>" + "<td><font size=2>" + total_B.setScale(0, RoundingMode.FLOOR) + "</font></td>"
				+ "<td><font size=2>" + total_C.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>"
				+ total_Cr.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>"
				+ total_Br.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>"
				+ total_BQty.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>"
				+ total_MQty.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>"
				+ total_SQty.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>"
				+ total_MeQty.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "<td><font size=2>"
				+ total_RQty.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "</tr>";
		if (EGG_IssueData.size() > 0) {
			confirmation = confirmation + "</table>" + ExtraProduct;
			confirmation = confirmation + "</table>";
		} else {
			confirmation = confirmation + "</table>";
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
		if (confirmationFeed.length()+ mortalitymsg.length()+bodymsg.length()+weeklybodymsg.length() >2) {
			try {
				FDialog.ask(m_WindowNo, form,
						"<font color=red> " + confirmationFeed+mortalitymsg+bodymsg+weeklybodymsg + "</font> <br>If Continue, Press Ok",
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
													saveissue();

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
		if (confirmationFeed.length()+ mortalitymsg.length()+bodymsg.length()+weeklybodymsg.length()<2) {
			try {
				FDialog.ask(m_WindowNo, form, confirmation + " ", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							// isEntered=true;
							saveissue();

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
	}
	private boolean CheckBodyWeightData() {
		//currentFlock,M_Locator_ID
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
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
				if(BirdAge-lastday>6) {
					bfound=false;
				}
			}
			else {
				if(BirdAge>6) {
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
		sql.append(" select sum(coalesce(" + " qtyonhand ,0)) AS avlQty " + " from m_storageonhand "
				+ " where m_product_id = " + xid + " and m_locator_id = " + M_Locator_ID + " and ad_org_id = "
				+ AD_Org_ID + " and m_attributesetinstance_id= " + attr);

		// System.out.println("getProductinfo
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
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

	/**
	 * save the extra product to the t_productiondata
	 */

	private void saveissue() {
		Boolean isCommit = true;
		Timestamp now = new Timestamp(System.currentTimeMillis());
		// Data extract stating...
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		int AD_Org_ID = Integer.valueOf(orgField.getValue() + "").intValue();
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
			trx = Trx.get(Trx.createTrxName("EPDataEntry"), true);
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
				// boolean isok = true;
				String msg = "";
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
						isCommit= false;
						isSave = false;
						FDialog.warn(m_WindowNo, form, "Error", "Insufficient inventory for " + issueProduct.getValue() + "_"
								+ issueProduct.getName() + ",Can not continue.");

					}
				}

				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i)) && isCommit) {

						String value = ValueList.get(i);
						boolean isEggProduct = isEggProduct(value);
						String pvalue = value.substring(value.length() - 3, value.length());
						String Flockinfo = flList.get(i) + "";
						int finishedProduct_id = m_productList.get(i);
						//Label date1 = (Label) m_nextdateList.get(i);
						Timestamp date = (Timestamp) m_nextdateList.get(i);
						Timestamp currentdate = (Timestamp) m_dateList.get(i);
						BigDecimal DAYS=date_Check(currentdate,date);
						if(DAYS.compareTo(Env.ONE)!=0) {
							info = "<font color=red> Error :Current Date and Next Date Mismatch.</font>";
							isCommit = false;
						}
						
						Vector statInfo = new Vector();
						String key = finishedProduct_id + "-" + Flockinfo;

						statInfo = (Vector) EGG_statList.get(key);
						BigDecimal l = new BigDecimal(statInfo.get(0) + "");
						BigDecimal w = new BigDecimal(statInfo.get(1) + "");
						BigDecimal maxtm = new BigDecimal(statInfo.get(2) + "");
						BigDecimal mintm = new BigDecimal(statInfo.get(3) + "");
						BigDecimal bodyw = new BigDecimal(statInfo.get(4) + "");
						BigDecimal uni = new BigDecimal(statInfo.get(5) + "");
						BigDecimal eggW = new BigDecimal(statInfo.get(6) + "");
						int day1 = m_dayList1.get(i);
						int m_attr_id = FlockNoList.get(i);
						Label m_qty = (Label) m_qtyList.get(i);
						BigDecimal avlQty = new BigDecimal(m_qty.getValue());
						Textbox mortality = (Textbox) mortalityList.get(i);
						BigDecimal mortalityQty = new BigDecimal(mortality.getValue());

						Textbox salebox = (Textbox) saleQtyList.get(i);
						BigDecimal saleQty = new BigDecimal(salebox.getValue());

						Textbox meatbox = (Textbox) meatQtyList.get(i);
						BigDecimal meatQty = new BigDecimal(meatbox.getValue());

						// Textbox pricebox = (Textbox) salePriceList.get(i);
						// BigDecimal saleprice = new BigDecimal(pricebox.getValue());

						/*********** insert into t_productiondata ***************/
						X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), 0, get_TrxName());
						Production.setT_Date(date);
						Production.setM_Product_ID(finishedProduct_id);
						Production.setQty(avlQty); // available = qty-(move+moratality+sale)
						Production.setMortalityQty(mortalityQty);
						Production.setAD_Org_ID(AD_Org_ID);
						Production.setLight_Hours(l);
						Production.setWater_consumption(w);
						Production.setBodyWeight(bodyw);
						Production.setmaxtemp(maxtm);
						Production.setmintemp(mintm);
						Production.setUniformity(uni);
						Production.seteggwght(eggW);
						Production.setFlock(Flockinfo);
						Production.setDescription("EggProductionDataEntry");
						Production.setisProcessed(processed);
						Production.setDay(day1 + 1);
						Production.setFlock(Flockinfo);
						Production.setM_Locator_ID(M_Locator_ID);
						Production.setM_AttributeSetInstance_ID(m_attr_id);
						Production.setSaleQty(saleQty);
						Production.setConvertedMeatQty(meatQty);
						// Production.setPrice(saleprice);

						if (pvalue.equals("999") && isEggProduct && isCommit) {
							Textbox A_qty = (Textbox) A_qtyList.get(i);
							Textbox B_qty = (Textbox) B_qtyList.get(i);
							Textbox C_qty = (Textbox) C_qtyList.get(i);
							Textbox cracked = (Textbox) crackedEggList.get(i);
							Textbox brkn = (Textbox) brokenCrushedEggList.get(i);
							Label total = (Label) tEggQtyList.get(i);

							BigDecimal A_Egg = new BigDecimal(A_qty.getValue());
							BigDecimal B_Egg = new BigDecimal(B_qty.getValue());
							BigDecimal C_Egg = new BigDecimal(C_qty.getValue());
							BigDecimal Cracked_Egg = new BigDecimal(cracked.getValue());
							BigDecimal BrokenAndCrushedEgg = new BigDecimal(brkn.getValue());
							BigDecimal tEgg = new BigDecimal(total.getValue());

							Production.setA_EggQty(A_Egg);
							Production.setB_EggQty(B_Egg);
							Production.setC_EggQty(C_Egg);
							Production.setCrackedQty(Cracked_Egg);
							Production.setBrokenAndCrushedEggQty(BrokenAndCrushedEgg);
							// BigDecimal val=(new BigDecimal)total.getValue();
							Production.setTotalEggQty(tEgg);
						}
						if (!Production.save()) {
							isCommit = false;
						}
						if (isCommit) {
							int productionID = Production.getT_ProductionData_ID();

							if (EGG_IssueData.containsKey(key)) {
								ArrayList extraProductList = (ArrayList) EGG_IssueData.get(key);

								for (int k = 0; k < extraProductList.size() && isCommit; k++) {
									issueData.clear();
									BigDecimal isAvailqnty = Env.ZERO;
									Vector productLine = (Vector) extraProductList.get(k);
									int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
									BigDecimal qty = (BigDecimal) productLine.get(2);
									int attrributesetinstance_id = Integer.valueOf(productLine.get(4) + "").intValue();
									MProduct product = new MProduct(Env.getCtx(), issueProduct_id, get_TrxName()); // issue
									
									// CreatePPOrderIssueAndReceipt crt=new CreatePPOrderIssueAndReceipt();
									if (isCommit) {
										X_T_Product_Issue issue = new X_T_Product_Issue(Env.getCtx(), 0, get_TrxName());
										issue.setT_ProductionData_ID(productionID);
										issue.setM_Product_ID(issueProduct_id);
										issue.setM_AttributeSetInstance_ID(attrributesetinstance_id);
										issue.setQty(qty);
										issue.setDescription("EggProductionDataEntry");
										issue.setAD_Org_ID(AD_Org_ID);
										if (!issue.save()) {
											isCommit = false;
										}
									}
								}
							}

						}
					}
				}

				if (isCommit == true) {
					trx.commit();
					isSave = true;
					// FDialog.info(m_WindowNo, form, "Production Saved.<br>"+getMo);
					FDialog.info(m_WindowNo, form, "Egg Production Draft Data Saved.");

					if (trx != null) {
						trx.close();
						set_TrxName(null);
					}
				} else {
					isSave = false;
					isCommit = false;
					String lastError1 = "";
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep " + e1.getMessage());
						lastError1 = e1.getMessage();
					}
					String lastError = CLogger.retrieveErrorString("");
					String retMsg = info+"<font color=red><br>Error: Production not saved . Please try again.</font>";
					FDialog.error(m_WindowNo, retMsg + "<br>" + lastError1);
				}
			} else {
				System.out.println("Error :Transaction " + trx.getTrxName() + " is unable to Active.Please try again.");
				info = info + "<font color=red>Error :Transaction: " + trx.getTrxName()
						+ " is unable to Active.Please try again.</font>";
				isSave = false;
			}
		} catch (Exception ex) {
			System.out.println("production order exception " + ex.getMessage());
			info = "<font color=red> Error :Issue  Not Saved.Plese Give entry Again.</font>"+ ex.getMessage();
			isSave = false;
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			FDialog.error(m_WindowNo, info + "<br>" + ex.getMessage());
		} finally {
			if (trx != null)
				trx.close();
		}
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
			Textbox AQty = (Textbox) A_qtyList.get(i);
			Textbox BQty = (Textbox) B_qtyList.get(i);
			Textbox CQty = (Textbox) C_qtyList.get(i);
			Textbox cracked = (Textbox) crackedEggList.get(i);
			Textbox broken = (Textbox) brokenCrushedEggList.get(i);
			Label total = (Label) tEggQtyList.get(i);
			Button addButton1 = (Button) StatButtonList.get(i);
			Button addButton2 = (Button) issueButtonList.get(i);
			String value = ValueList.get(i);
			// String Flockinfo= FlockNoList.get(i)+""; //get the flockNo for select object
			boolean isEggProduct = isEggProduct(value);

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

				if ((value.substring(value.length() - 3, value.length()).equals("999")) && isEggProduct) {
					AQty.setEnabled(true);
					cracked.setEnabled(true);
					broken.setEnabled(true);
					BQty.setEnabled(true);
					CQty.setEnabled(true);
					// total.setEnabled(true);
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
				// sprice.setValue("0");
				// sprice.setEnabled(selected);

				if ((value.substring(value.length() - 3, value.length()).equals("999"))) {
					AQty.setValue("0");
					AQty.setEnabled(false);
					BQty.setValue("0");
					BQty.setEnabled(false);
					CQty.setValue("0");
					CQty.setEnabled(false);
					cracked.setValue("0");
					cracked.setEnabled(false);
					broken.setValue("0");
					broken.setEnabled(false);
					total.setValue("0");
					// total.setEnabled(false);
				}

				/*
				 * if ( SelectFlock.contains(Flockinfo) ) { SelectFlock.remove(Flockinfo);
				 * //remove notSelected flock }
				 */
			}
		}

		if (deleteMap.containsKey(source)) {

			Vector info = (Vector) deleteMap.get(source);

			int m_product_id = (Integer) info.get(0);
			int dbloc = (Integer) info.get(1);
			int ploc = m_productList.indexOf(m_product_id);
			String flock = (String) flList.get(ploc);

			String key = m_product_id + "-" + flock;

			ArrayList issuels = (ArrayList) EGG_IssueData.get(key);
			Vector line = (Vector) issuels.get(dbloc);

			try {
				FDialog.ask(m_WindowNo, form, " Do you want to Delete ?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {

						if (result) {

							issuels.remove(dbloc);
							EGG_IssueData.put(key, issuels);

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
		 * //delete the extra product if (Deletelist.containsKey(source)) { try {
		 * FDialog.ask(m_WindowNo, form,"Do You want to delete ?", new
		 * Callback<Boolean>() {
		 * 
		 * @Override public void onCallback(Boolean result) { if(result) {
		 * 
		 * Vector data = (Vector) Deletelist.get(source); ArrayList extraProductList =
		 * (ArrayList) EGG_IssueData.get(data);
		 * 
		 * for ( int loc =0; loc<extraProductList.size();loc++) { Vector productline =
		 * (Vector) extraProductList.get(loc); Checkbox cb = (Checkbox)
		 * productline.get(5); if(cb==source) { extraProductList.remove(loc); break; } }
		 * EGG_IssueData.put(data, extraProductList); addXtraProductPanel();
		 * 
		 * }else { ((Checkbox)source).setSelected(false); } } }); } catch (Exception e)
		 * { // TODO: handle exception }
		 */

		/*
		 * boolean ask=FDialog.ask(m_WindowNo, form, "Do You want to delete ?"); if(ask)
		 * { Vector data = (Vector) Deletelist.get(source); ArrayList extraProductList =
		 * (ArrayList) EGG_IssueData.get(data);
		 * 
		 * for ( int loc =0; loc<extraProductList.size();loc++) { Vector productline =
		 * (Vector) extraProductList.get(loc); Checkbox cb = (Checkbox)
		 * productline.get(5); if(cb==source) { extraProductList.remove(loc); break; } }
		 * EGG_IssueData.put(data, extraProductList); addXtraProductPanel(); } else {
		 * ((Checkbox)source).setSelected(false); }
		 */
		// }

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
		// }
	} // vetoableChange

	/**
	 * Get quantity of isssueProduct
	 * 
	 * @param prod
	 * @param aD_Org_ID
	 * @param locator
	 * @param m_Locator_ID
	 */
	private BigDecimal getQuantity(int prod, int attribute_id, int aD_Org_ID, int m_Locator_ID) {
		BigDecimal quantity = Env.ZERO;

		String sql = " select sum(coalesce(qtyonhand " + " ,0)) AS avlQty " + " from m_storageonhand "
				+ " where m_product_id = " + prod + " and m_locator_id = " + m_Locator_ID + " and ad_org_id ="
				+ aD_Org_ID + "  " + " and qtyonhand>0  and" + " m_attributesetinstance_id=" + attribute_id
				+ "group by m_attributesetinstance_id having sum(coalesce(case when qtyreserved < 0 then qtyonhand "
				+ " else qtyonhand - qtyreserved end,0))>0 ";
		// +" order by qtyonhand desc " ;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				quantity = rs.getBigDecimal(1);
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (quantity == null) {
			return Env.ZERO;
		}
		
		return quantity;
	}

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
		String sql = " select m_locator_id, value " + " from   m_locator " + " where  m_warehouse_id =" + wareHouseId
				+ " and value like '%-Shed%'	" + " order by value ";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	/******************** increment day by 1 ****************/
	private Timestamp incrementdate(String date_s) {
		int firstDash = date_s.indexOf('-');
		int secondDash = date_s.indexOf('-', firstDash + 1);
		int year = Integer.parseInt(date_s.substring(0, firstDash)) - 1900;
		int month = Integer.parseInt(date_s.substring(firstDash + 1, secondDash)) - 1;
		int day = Integer.parseInt(date_s.substring(secondDash + 1)) + 1; // increment
		Timestamp date = new Timestamp(year, month, day, 0, 0, 0, 0); // new date
		return date;
	}

	private int getProductID(String pvalue) {
		int id = 0;
		String sql = "SELECT  m_product_id FROM m_product  WHERE value='" + pvalue + "'";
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

	/*
	 * check if it is is an egg product
	 * 
	 */
	private boolean isEggProduct(String productName) {
		boolean isEggProduct = false;
		int subStr2IntVal = 0;
		String subStr2 = "";
		try {
			subStr2 = productName.substring(2, 3);
			subStr2IntVal = Integer.parseInt(subStr2);
			if (subStr2IntVal % 2 != 0) {
				isEggProduct = true;
			}
		} catch (Exception e) {
			System.out.println("e" + e.getMessage());
		}
		return isEggProduct;
	}
}
