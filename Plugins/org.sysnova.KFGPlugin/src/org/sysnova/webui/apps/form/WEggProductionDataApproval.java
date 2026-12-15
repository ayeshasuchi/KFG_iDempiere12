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
import org.sysnova.webui.editor.WAddStatistics;
import org.sysnova.webui.editor.WAddStatisticsEggProduction;
import org.sysnova.webui.factory.EggProductionDataApproval;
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
//import org.adempiere.webui.panel.ADTabpanel;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
 import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MCurrency;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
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
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.X_T_LastProductionDate;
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
import org.eevolution.model.MPPProductPlanning;
import org.eevolution.model.X_PP_Product_Planning;
//import org.libero.model.MPPProductPlanning;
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
 * This WEggProductionDataApproval is for Bird Egg ProductionData Approval Std Cost

 */

public class WEggProductionDataApproval extends EggProductionDataApproval
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	/** Optional Transaction */
	private String m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WEggProductionDataApproval.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private HashMap<Checkbox, Vector> totalEggList = new HashMap<Checkbox, Vector>();
	private HashMap<Vector, BigDecimal> IssueAllProductList = new HashMap<Vector, BigDecimal>();
	/** List of all selections */
	private ArrayList<Timestamp> m_dateList = new ArrayList<Timestamp>();
	/** List of all date */
	private ArrayList m_dayList = new ArrayList();
	/** List of all day */
	private ArrayList<String> m_dayList1 = new ArrayList<String>();
	private ArrayList<Integer> dayList = new ArrayList<Integer>();
	/** List of all Description */
	private ArrayList issueprodList = new ArrayList();
	/** List of all extra issue products */
	private ArrayList avlqtyList = new ArrayList();
	/** List of all MO products quantities */
	private ArrayList issueqtyList = new ArrayList();
	/** List of issue products quantities */
	private ArrayList m_selectionList1 = new ArrayList();
	/** List of all selections */
	private ArrayList m_qtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList<String> FLockList = new ArrayList<String>();
	private ArrayList<Integer> m_productList1 = new ArrayList<Integer>();
	/** List of all MO products */
	private ArrayList mortalityList = new ArrayList();
	/** List of all quantities */
	private ArrayList AttributeList = new ArrayList();
	/** List of issue products attribute */
	private ArrayList AttributeValueList = new ArrayList();
	/** List of issue products attribute value */
	private ArrayList<Integer> AttributeidList = new ArrayList<Integer>();
	/** List of issue products attribute id */
	private ArrayList production_id = new ArrayList();
	private ArrayList A_qtyList = new ArrayList();
	private ArrayList<Timestamp> nxtdateList = new ArrayList<Timestamp>();
	/** List of all nxtdate */
	/** List of all quantities */
	private ArrayList B_qtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList C_qtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList MoveqtyList = new ArrayList();
	/** List of moveQty */
	private ArrayList SaleqtyList = new ArrayList();
	/** List of iSaleqty */
	private ArrayList brokenCrushedEggList = new ArrayList();
	/** List of broken&crushed eggQty */
	private ArrayList crackedEggList = new ArrayList();
	/** List of cracked EggQty */
	private ArrayList tEggQtyList = new ArrayList();
	private ArrayList WBrEggQtyList = new ArrayList();
	/** List of cracked EggQty */
	private ArrayList EntryDay = new ArrayList();
	private ArrayList<String> Day = new ArrayList<String>();
	private int Flock = 0;
	private ArrayList issueList = new ArrayList();
	private ArrayList StatButtonList = new ArrayList();
	/** List of iSaleqty */
	private ArrayList issueButtonList = new ArrayList();
	/** List of iSaleqty */
	private HashMap<Integer, ArrayList> MOIssueData = new HashMap<Integer, ArrayList>();
	// private HashMap<Vector, ArrayList> EGG_IssueData = new HashMap<Vector,
	// ArrayList>();
	private HashMap<Integer, Vector> MOData = new HashMap<Integer, Vector>();
	private HashMap<Integer, ArrayList> eggProduction = new HashMap<Integer, ArrayList>();
	private HashMap<Integer, ArrayList> issueOrder = new HashMap<Integer, ArrayList>();
	private ArrayList<String> ValueList = new ArrayList<String>();
	private String finishedProduct = "";
	private ArrayList<Integer> uniqueOrder = new ArrayList<Integer>();
	/** List of all data of MO */

	private ArrayList data = new ArrayList();
	/** List of all data of MO */
	private ArrayList extraProductList = new ArrayList();
	/** List of all extraProduct */
	private ArrayList orderList = new ArrayList();
	private HashMap<Checkbox, Vector> Deletelist = new HashMap<Checkbox, Vector>();
	private ArrayList issueData = new ArrayList();
	private ArrayList issueData1 = new ArrayList();
	private ArrayList issueData2 = new ArrayList();
	private ArrayList productMoveData = new ArrayList();
	private ArrayList<Integer> productBCList = new ArrayList<Integer>();
	// private HashMap<Vector, Vector> EGG_statList = new HashMap<Vector, Vector>();
	private HashMap<Checkbox, Vector> eggProductFromBom = new HashMap<Checkbox, Vector>();
	private HashMap<Integer, Vector> NewOrderList = new HashMap<Integer, Vector>();
	String msgEgg = "For EGG: ";
	String msgEgg1 = "";
	String msgIssue = "";
	/** List of production id */
	private ArrayList productionList = new ArrayList();
	private String production = "";
	// private ArrayList getP=new ArrayList();
	// private ArrayList<BigDecimal> getQ=new ArrayList<BigDecimal>();
	private String ExtraProduct = "";
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox FlockField = new Listbox();
	private Label orgLabel = new Label();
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
	Grid xtraproductLayout = new Grid();
	Rows xtraproductRows = xtraproductLayout.newRows();
	////////////////////////////////////////////////////////////////////////
	/** MWindow */
	private GridWindow m_mWindow = null;
	/** GridController */
	// private ADTabpanel m_gridController = null;
	/** MTab pointer */
	private GridTab m_mTab = null;
	String trxName = "Initailize Flock";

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
	int ad_warehouse_id = 0;

	Row productRow = null;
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
	// int flock = 0;
	String versionNo = "v 1";
	// 1.4.1 2010/12/21";

	// private boolean add;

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

	int egg_produced_product_ID = 0;
	BigDecimal egg_produced_qty = Env.ZERO;

	int MS_produced_product_ID = 0;
	BigDecimal MS_produced_qty = Env.ZERO;

	int produced_product = 0;
	BigDecimal produced_qty = Env.ZERO;
	int loc_produced = -1;
	private ArrayList MS_issueData = new ArrayList();
	/////////////////////////////////////////////////////////////

	public WEggProductionDataApproval() {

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

		if (IssueAllProductList != null) {
			IssueAllProductList.clear();
		}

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
		if (productMoveData != null)
			productMoveData.clear();

		if (issueData2 != null)
			issueData2.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		if (m_dateList != null)
			m_dateList.clear();

		if (m_dayList != null)
			m_dayList.clear();

		if (m_dayList1 != null)
			m_dayList1.clear();

		if (dayList != null)
			dayList.clear();

		if (data != null)
			data.clear();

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

		if (MOIssueData != null)
			MOIssueData.clear();

		if (AttributeList != null)
			AttributeList.clear();

		if (AttributeValueList != null)
			AttributeValueList.clear();

		if (AttributeidList != null)
			AttributeidList.clear();

		if (issueList != null)
			issueList.clear();

		if (MoveqtyList != null)
			MoveqtyList.clear();

		if (SaleqtyList != null)
			SaleqtyList.clear();

		if (uniqueOrder != null)
			uniqueOrder.clear();

		if (StatButtonList != null)
			StatButtonList.clear();

		if (issueButtonList != null)
			issueButtonList.clear();

		if (A_qtyList != null)
			A_qtyList.clear();

		if (B_qtyList != null)
			B_qtyList.clear();

		if (C_qtyList != null)
			C_qtyList.clear();

		if (crackedEggList != null)
			crackedEggList.clear();

		if (brokenCrushedEggList != null)
			brokenCrushedEggList.clear();

		if (tEggQtyList != null)
			tEggQtyList.clear();

		if (WBrEggQtyList != null)
			WBrEggQtyList.clear();

		if (issueOrder != null)
			issueOrder.clear();

		if (eggProduction != null)
			eggProduction.clear();

		if (EGG_statList != null)
			EGG_statList.clear();

		if (MOData != null)
			MOData.clear();

		if (nxtdateList != null)
			nxtdateList.clear();

		if (ValueList != null)
			ValueList.clear();

		if (issueOrder != null)
			issueOrder.clear();

		if (eggProduction != null)
			eggProduction.clear();

		if (totalEggList != null)
			totalEggList.clear();

		if (EGG_IssueData != null)
			EGG_IssueData.clear();

		if (FLockList != null)
			FLockList.clear();

		if (productionList != null)
			productionList.clear();

		if (eggProductFromBom != null)
			eggProductFromBom.clear();

		productBCList.clear();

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
		// dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date")); // Date set
		// to Login Date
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
		
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		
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
		
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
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
		
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		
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
		IssueAllProductList.clear();
		m_productList.clear();
		m_productList1.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		FLockList.clear();
		finishedProduct = "";
		MOData.clear();
		data.clear();
		ValueList.clear();
		EGG_statList.clear();
		eggProductFromBom.clear();
		orderList.clear();
		AttributeidList.clear();
		uniqueOrder.clear();
		nxtdateList.clear();
		m_dateList.clear();
		m_dayList.clear();
		m_dayList1.clear();
		dayList.clear();
		A_qtyList.clear();
		B_qtyList.clear();
		C_qtyList.clear();
		crackedEggList.clear();
		brokenCrushedEggList.clear();
		tEggQtyList.clear();
		WBrEggQtyList.clear();
		StatButtonList.clear();
		mortalityList.clear();
		issueButtonList.clear();
		Deletelist.clear();
		extraProductList.clear();
		issueOrder.clear();
		eggProduction.clear();
		totalEggList.clear();
		issueData.clear();
		productMoveData.clear();
		issueData2.clear();
		EGG_IssueData.clear();
		productionList.clear();
		productBCList.clear();

		saleQtyList.clear();
		meatQtyList.clear();
		// salePriceList.clear();

		// getFlock();

		grpSelectProd.setWidth("98%");
		grpSelectProd.setHeight("42%");
		grpSelectProd.setStyle("position:absolute; overflow:auto");
		addXtraProductPanel(); // issue product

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
		xtaProdMainPanel.setStyle(" font-style:oblique;position:absolute; top:55%; bottom: 0.1%;overflow:auto;");

		if (EGG_IssueData.size() > 0) {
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
							+ "<td><center><font size=-1>" + qty + "</font><center></td>"
							// + "<td><font size=-1>" + attribute+</font></td>
							+ "</tr>";
				} else {
					Label MP = new Label("");
					MP.setStyle("color: #1b4f72 ;font-weight:bold");
					xtraproductRow.appendCellChild(MP, 1);

					ExtraProduct = ExtraProduct + "<tr>" + "<td><font size=-1>" + Pproduct.getValue() + "</font></td>"
							+ "<td><font size=-1>" + product.getValue() + "_" + product.getName() + "</font></td>"
							+ "<td><center><font size=-1>" + qty + "</font><center></td>" + "</tr>";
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

		/*
		 * Deletelist.clear();
		 * 
		 * xtraproductRow= xtraproductRows.newRow();
		 * xtraproductRow.setStyle("background-color:  #b3e5fc ;font-weight:bold");
		 * xtraproductRow.appendCellChild( new Label("Product"),1);
		 * xtraproductRow.appendCellChild( new Label("Flock"),1);
		 * xtraproductRow.appendCellChild( new Label("Issue Product"),2);
		 * xtraproductRow.appendCellChild( new Label("Issue Qty"),1);
		 * xtraproductRow.appendCellChild( new Label("Batch No. and Expire Data"),2);
		 * xtraproductRow.appendCellChild( new Label("Delete"),1);
		 * 
		 * //for (int i=0;i<EGG_IssueData.size();i++) //{ Iterator hmIterator =
		 * EGG_IssueData.entrySet().iterator(); while (hmIterator.hasNext()) { Map.Entry
		 * mapElement = (Map.Entry)hmIterator.next();
		 * 
		 * Vector data = (Vector)mapElement.getKey(); MProduct product=new
		 * MProduct(Env.getCtx(),Integer.valueOf(data.get(0)+""),null); //issue
		 * ArrayList extra = (ArrayList)mapElement.getValue();
		 * 
		 * if(extra.size()>0) { showIssue(extra,data,product); } } //}
		 */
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
		EGG_statList.clear();
		EGG_IssueData.clear();
		FLockList.clear();
		eggProductFromBom.clear();
		productionList.clear();
		AttributeidList.clear();

		executeQuery(m_Locator_ID, ad_warehouse_id, ad_Org_ID);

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
			production = "";
			for (int i = 0; i < data.size(); i++) {
				Vector productLine = (Vector) data.get(i);
				int production_id = Integer.valueOf(productLine.get(18) + "").intValue();
				production = production + production_id + ","; // store production to find the entry of issue Data
				productionList.add(production_id);
				int prod_id = Integer.valueOf(productLine.get(3) + "").intValue();
				String flock = productLine.get(2) + "";
				Vector infof = new Vector();
				infof.add(prod_id);
				infof.add(flock);
				executeExtraQuery(m_Locator_ID, ad_warehouse_id, ad_Org_ID, production_id);
				AttributeidList.add(Integer.valueOf(productLine.get(20) + "").intValue());
				addDisplay(productLine);
			}
			if (!production.equals("")) {
				production = production.substring(0, production.length() - 1);
			}
		}
	}

	// find issue product
	private void executeExtraQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID, int production) {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		ArrayList extraProductList = new ArrayList();

		String sql = "select t.m_product_id, t.qty,attr.description, t.m_attributesetinstance_id ,"
				+ " prod.value, p.M_Product_ID as MOProduct, t.t_product_issue_ID, t.t_productiondata_id ,p.flock "
				+ "	from t_product_issue  t "
				+ " join t_productiondata p on(p.t_productiondata_id = t.t_productiondata_id) "
				+ "	join m_product prod on( t.m_product_id= prod.m_product_id) "
				+ "	Left join m_attributesetinstance attr on( t.m_attributesetinstance_id = attr.m_attributesetinstance_id ) "
				+ "	where t.isActive='Y' AND t.t_productiondata_id=" + production;

		// System.out.println("executeIssueProductQuery sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(6)); // finished
				line.add(rs.getInt(1)); // issue
				line.add(rs.getBigDecimal(2)); // qty
				line.add(rs.getString(3)); // m_attribute description
				line.add(rs.getInt(4)); // m_attribute
				Checkbox dl = new Checkbox();
				line.add(dl);
				line.add(rs.getInt(8));// prodution_ID
				line.add(rs.getInt(7));// issue_ID
				// extraProductList.add(line);

				// ===================================
				String key = rs.getInt(6) + "-" + rs.getString(9) + ""; // flock wise product key
				if (EGG_IssueData.containsKey(key)) {
					ArrayList list = (ArrayList) EGG_IssueData.get(key);
					list.add(line);
					EGG_IssueData.put(key, list);

				} else {

					ArrayList list = new ArrayList();
					list.add(line);
					EGG_IssueData.put(key, list);
				}

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		// return extraProductList;
	}

	/**
	 * single MO Data
	 * 
	 * @param productLine
	 */
	private String getNewName(String productName) {
		String newProductName = "youngBird";
		int subStr2IntVal = 0;
		String subStr1 = "", subStr2 = "", subStr3 = "";
		String paddingString = "";
		try {
			subStr1 = productName.substring(0, 3);
			subStr2 = productName.substring(3, 6);
			subStr2IntVal = Integer.parseInt(subStr2);
			paddingString = "777CR";
			newProductName = subStr1 + paddingString + subStr3;

		} catch (Exception e) {
			System.out.println("e" + e.getMessage());
		}
		return newProductName;
	} // cmd_save
	int BirdAge = 0;
	String currentFlock = "";
	private void addDisplay(Vector productLine) {
		Timestamp date = (Timestamp) productLine.get(0);

		Timestamp nxtdate = (Timestamp) productLine.get(19);
		nxtdateList.add(nxtdate);
		dateField.setValue(date);
		int prod_id = Integer.valueOf(productLine.get(3) + "").intValue();
		MProduct product = new MProduct(Env.getCtx(), prod_id, null);
		int d = Integer.valueOf(productLine.get(1) + "").intValue(); // day
		BirdAge=d;
		int m_attributesetinstance_id = Integer.valueOf(productLine.get(20) + "").intValue();
		MAttributeSetInstance m_AttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
				m_attributesetinstance_id, null);
		BigDecimal Aq = (BigDecimal) productLine.get(5);
		BigDecimal Bq = (BigDecimal) productLine.get(6);
		BigDecimal Cq = (BigDecimal) productLine.get(7);
		BigDecimal crack = (BigDecimal) productLine.get(8);
		BigDecimal WBRegg = (BigDecimal) productLine.get(24);
		BigDecimal crshd = (BigDecimal) productLine.get(9);
		BigDecimal tegg = (BigDecimal) productLine.get(10);
		BigDecimal mortalityQty = (BigDecimal) productLine.get(17);
		String flock = productLine.get(2) + "";
		currentFlock=flock;
		BigDecimal Available_BirdQty = (BigDecimal) productLine.get(4);

		BigDecimal sQty = (BigDecimal) productLine.get(21);
		BigDecimal mQty = (BigDecimal) productLine.get(22);
		BigDecimal sPrice = (BigDecimal) productLine.get(23);

		productRow = productRows.newRow();

		boolean selected = true;
		Checkbox cb = new Checkbox();
		String groupName = productLine.get(0) + "";
		Radiogroup group = (Radiogroup) m_buttonGroups.get(groupName);

		if (group == null) {
			log.fine("ButtonGroup=" + groupName);
			group = new Radiogroup();
			m_buttonGroups.put(groupName, group);
			cb.setSelected(true);
			cb.setEnabled(false);
			cb.addActionListener(this);
		} else {
			group.appendChild(cb);
			cb.setSelected(true);
			cb.setEnabled(false);
			cb.addActionListener(this);
			selected = false;
		}
		cb.addEventListener(Events.ON_CLICK, this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1); // select

		Label labeldate = new Label(nxtdate.toString().substring(0, 10) + "");
		/// labeldate.setWidth("30px");
		labeldate.setTooltiptext(nxtdate + "");
		productRow.appendCellChild(labeldate, 2); // date
		m_dateList.add(date);

		Label day = new Label();
		String dy = (((d - 1) / 7)) + "W - " + (((d - 1) % 7) + "D");
		// day.setWidth("30px");
		day.setTooltiptext("Next Day " + (d / 7) + " week, day-" + (d % 7));
		day.setValue(dy); // week.day
		productRow.appendCellChild(day, 1); // day
		if (!Day.contains(dy)) {
			Day.add(dy);
		}
		m_dayList.add(day);
		m_dayList1.add(dy);
		dayList.add(d);

		Label labelfl = new Label(flock);
		labelfl.setTooltiptext(m_AttributeSetInstance.getDescription());
		productRow.appendCellChild(labelfl, 1); // flock
		FLockList.add(flock);

		Label labelprod = new Label(product.getValue() + "");
		// labelprod.setWidth("40px");
		productRow.appendCellChild(labelprod, 1); // product_Bird
		productRow.setTooltiptext(product.getName() + "");
		m_productList.add(prod_id);
		ValueList.add(product.getValue());
		if (isEggProduct(product.getValue())) {

			Vector eggProductList = getEggProductFromProductBom(prod_id);
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			for (int i = 0; i < eggProductList.size(); i++) {

				int MO_M_Product_ID = Integer.valueOf(eggProductList.get(i) + "").intValue();
				MProduct product1 = new MProduct(Env.getCtx(), MO_M_Product_ID, null);

				if (egg_produced_product_ID <= 0) {

					ArrayList GetBirdList = getAllBird_ID(MO_M_Product_ID, null);

					if (GetBirdList.size() > 0) {

						if (egg_produced_product_ID <= 0) {
							egg_produced_product_ID = MO_M_Product_ID;

							// check creak Product
							String CrProduct = getNewName(product1.getValue());
							if (CrProduct.compareTo("youngBird") == 0) {
								FDialog.error(m_WindowNo, form, "Error", "Crack Product Code Not Found For Product: "
										+ product.getValue() + "-" + product.getName());
								isEntered = false;// 29 July 09
								return;
							}
							MProduct[] productL = MProduct.get(Env.getCtx(), "value='" + CrProduct + "'", null);
							if (productL != null && productL.length > 0) {

							} else {
								FDialog.error(m_WindowNo, form, "Error", "Crack Product Code Not Found. "
										+ " Product Line: " + product.getValue() + "-" + product.getName());
								isEntered = false;// 29 July 09
								return;
							}

							MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
							MAcctSchema as = acctschemas[0];
							MProduct productCr = new MProduct(Env.getCtx(), productL[0].get_ID(), null);
							if (productCr.get_ID() > 1) {
								String costingMethod = productCr.getCostingMethod(as);
								if (costingMethod == null) {

									FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
											+ productCr.getValue() + "-" + productCr.getName());
									return;
								}
								if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

									FDialog.error(m_WindowNo, form, "Error",
											"COSTINGMETHOD_StandardCosting Mandatory For Product: "
													+ productCr.getValue() + "-" + productCr.getName());
									return;
								}
								int M_AttributeSet_ID = productCr.getM_AttributeSet_ID();
								if (M_AttributeSet_ID < 1) {

									FDialog.error(m_WindowNo, form, "Error",
											"M_AttributeSet_ID setup Not Found For Product: " + productCr.getValue()
													+ "-" + productCr.getName() + " <br> Please contact with IT dept.");
									return;
								}
								if (productCr != null && productCr.get_ID() > 1 && productCr.isItem()) {
									BigDecimal cost = getCurrentcost(productCr, null);
									if (cost.signum() != 1) {

										FDialog.error(m_WindowNo, form, "Error",
												"Product Standard Cost (Cost Element=Material) Not found. Product: "
														+ productCr.getValue() + "-" + productCr.getName());
										isEntered = false;// 29 July 09
										return;
									}
								}
							}

						}
					}
				}

				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
				MAcctSchema as = acctschemas[0];
				if (product1.get_ID() > 1) {
					String costingMethod = product1.getCostingMethod(as);
					if (costingMethod == null) {

						FDialog.error(m_WindowNo, form, "Error",
								"No Costing Method For Product: " + product1.getValue() + "-" + product1.getName());
						isEntered = false;// 29 July 09
						return;
					}
					if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

						FDialog.error(m_WindowNo, form, "Error", "COSTINGMETHOD_StandardCosting Mandatory For Product: "
								+ product1.getValue() + "-" + product1.getName());
						isEntered = false;// 29 July 09
						return;
					}
					int M_AttributeSet_ID = product1.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {

						FDialog.error(m_WindowNo, form, "Error",
								"M_AttributeSet_ID setup Not Found For Product: " + product1.getValue() + "-"
										+ product1.getName() + " <br> Please contact with IT dept.");
						isEntered = false;// 29 July 09
						return;
					}
					if (product1 != null && product1.get_ID() > 1 && product1.isItem()) {
						BigDecimal cost = getCurrentcost(product1, null);
						if (cost.signum() != 1) {

							FDialog.error(m_WindowNo, form, "Error",
									"Product Standard Cost (Cost Element=Material) Not found. Product: "
											+ product1.getValue() + "-" + product1.getName());
							isEntered = false;// 29 July 09
							return;
						}
					}
				}
				// Rifat End
			}

			if (eggProductList.size() > 0) {
				eggProductFromBom.put(cb, eggProductList);
			} else {
				FDialog.error(m_WindowNo, form, "No Egg Product Exist in Bom for Product: " + product.getValue());
				return;
			}
		}

		Label m_qty = new Label();
		m_qty.setValue(Available_BirdQty + "");
		m_qty.setWidth("40px");
		productRow.appendCellChild(m_qty, 1); // available qty
		// m_qty.setReadonly(true);
		m_qtyList.add(m_qty);

		Textbox A_qty = new Textbox();
		A_qty.setWidth("50px");

		if (Aq == null) {
			A_qty.setValue("0");
		} else {
			A_qty.setValue(Aq + "");
		}
		String value = product.getValue();
		boolean isEggProduct = isEggProduct(value);

		productRow.appendCellChild(A_qty, 1); // AQTy
		A_qty.addEventListener(Events.ON_OK, this);
		A_qty.addEventListener(Events.ON_CHANGE, this);
		A_qtyList.add(A_qty);

		Textbox B_qty = new Textbox();
		B_qty.setWidth("50px");
		if (Bq == null) {
			B_qty.setValue("0");
		} else {
			B_qty.setValue(Bq + "");
		}
		productRow.appendCellChild(B_qty, 1); // BQTy
		B_qty.addEventListener(Events.ON_OK, this);
		B_qty.addEventListener(Events.ON_CHANGE, this);
		B_qtyList.add(B_qty);

		Textbox C_qty = new Textbox();
		C_qty.setWidth("50px");
		if (Cq == null) {
			C_qty.setValue("0");
		} else {
			C_qty.setValue(Cq + "");
		}
		productRow.appendCellChild(C_qty, 1); // cQTy
		C_qty.addEventListener(Events.ON_OK, this);
		C_qty.addEventListener(Events.ON_CHANGE, this);
		C_qtyList.add(C_qty);

		Textbox crackedEgg = new Textbox();
		crackedEgg.setWidth("50px");
		if (crack == null) {
			crackedEgg.setValue("0");
		} else {
			crackedEgg.setValue(crack + "");
		}
		crackedEgg.setTooltiptext("Cracked Egg");
		productRow.appendCellChild(crackedEgg, 1); // crackedEgg
		crackedEgg.addEventListener(Events.ON_OK, this);
		crackedEgg.addEventListener(Events.ON_CHANGE, this);
		crackedEggList.add(crackedEgg);

		Label wBR_qty = new Label();
		if (WBRegg == null) {
			wBR_qty.setValue("0");
		} else {
			wBR_qty.setValue("" + WBRegg);
		}
		wBR_qty.setWidth("40px");
		wBR_qty.setStyle("color: #000080;font-weight:bold");
		productRow.appendCellChild(wBR_qty, 1); // total egg qty
		// tEggQty.setEnabled(false);
		WBrEggQtyList.add(wBR_qty);

		Textbox brokenCrushedEgg = new Textbox();
		brokenCrushedEgg.setWidth("50px");
		if (crshd == null) {
			brokenCrushedEgg.setValue("0");
		} else {
			brokenCrushedEgg.setValue(crshd + "");
		}
		brokenCrushedEgg.setTooltiptext("BrokenAndCrushed Egg");
		productRow.appendCellChild(brokenCrushedEgg, 1); // brokenCrushedEgg
		brokenCrushedEgg.addEventListener(Events.ON_OK, this);
		brokenCrushedEgg.addEventListener(Events.ON_CHANGE, this);
		brokenCrushedEggList.add(brokenCrushedEgg);

		Label t_qty = new Label();
		if (tegg == null) {
			t_qty.setValue("0");
		} else {
			t_qty.setValue("" + tegg);
		}

		t_qty.setStyle("color: #000080;font-weight:bold");
		productRow.appendCellChild(t_qty, 1); // total egg qty
		// tEggQty.setEnabled(false);
		tEggQtyList.add(t_qty);
		A_qty.setEnabled(false);
		B_qty.setEnabled(false);
		C_qty.setEnabled(false);
		crackedEgg.setEnabled(false);
		brokenCrushedEgg.setEnabled(false);

		if ((value.substring(value.length() - 3, value.length()).equals("999")) && isEggProduct) {
			A_qty.setEnabled(true);
			B_qty.setEnabled(true);
			C_qty.setEnabled(true);
			crackedEgg.setEnabled(true);
			brokenCrushedEgg.setEnabled(true);
		}

		Button addButton = new Button("View");
		addButton.setStyle("color: #1b4f72 ;font-weight:bold");
		addButton.setWidth("60px");

		// addButton.setEnabled(false);
		productRow.appendCellChild(addButton, 1);
		addButton.addActionListener(this);
		StatButtonList.add(addButton);

		Button addp = new Button("Issue");
		addp.setWidth("60px");
		addp.setTooltiptext("Add the extra products that is needed for the production for this line.");
		addp.setStyle("color: Green ;font-weight:bold");
		// addp.setEnabled(false);
		productRow.appendCellChild(addp, 1);
		addp.addActionListener(this);
		issueButtonList.add(addp);

		Textbox mortality = new Textbox();
		mortality.setWidth("50px");
		mortality.setValue(mortalityQty + "");
		// mortality.setEnabled(false);
		productRow.appendCellChild(mortality, 1); // mortality
		// mortality.setReadonly(true);
		mortalityList.add(mortality);

		Textbox saleQty = new Textbox();
		saleQty.setWidth("50px");
		saleQty.setEnabled(true);
		saleQty.setValue(sQty + "");
		productRow.appendCellChild(saleQty, 1); // saleQty
		// mortality.setReadonly(true);
		saleQtyList.add(saleQty);

		Textbox meatQty = new Textbox();
		meatQty.setWidth("50px");
		meatQty.setEnabled(true);
		meatQty.setValue(mQty + "");
		productRow.appendCellChild(meatQty, 1); // meatQty
		// mortality.setReadonly(true);
		meatQtyList.add(meatQty);
	}

	private Vector getEggProductFromProductBom(int prod_id) {

		Vector list = new Vector();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select bom.m_productbom_id,p.value from t_M_Product_BOM bom join m_product p "
				+ " on(p.m_product_id= bom.m_productbom_id)" + " where bom.m_product_id= " + prod_id
				+ " and bom.isactive ='Y' " + " and bom.ad_client_id =" + AD_Client_ID + " order by line,p.value ";

		// System.out.println("eggProductQueryList sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				list.add(rs.getInt(1));

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return list;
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

		String sql = " select to_char(t.t_Date,'YYYY-MM-DD'), t.day, t.flock, t.m_product_id,t.qty, t.a_eggqty, t.b_eggqty,t.c_eggqty, "
				+ "	t.crackedqty, t.brokenandcrushedeggqty,t.totaleggqty,t.light_hours,t.bodyweight,t.water_consumption ,t.maxtemp "
				+ ",t.mintemp ,t.uniformity ,t.mortalityqty,t.t_productiondata_id,"
				+ " to_char(t.t_Date-1,'YYYY-MM-DD'),t.M_AttributeSetInstance_ID "
				+ " ,t.SaleQty, t.ConvertedMeatQty,t.Price,  "
				+ " coalesce(t.a_eggqty+t.b_eggqty+t.c_eggqty+t.crackedqty,0),t.eggwght "
				+ "	from t_productiondata t join m_product p on(t.m_product_id = p.m_product_id) "
				+ "	where t.description ='EggProductionDataEntry' " + "	and t.ad_org_id = " + ad_Org_ID
				+ "	and t.m_locator_id= " + m_Locator_ID + "	and t.isprocessed ='N' "
				// +" order by day,t_Date,flock,m_product_id ";
				// +" order by m_product_id ,t.day,t.t_Date,t.flock";
				+ "	order by p.value ,t.day,t.t_Date,t.flock";

		// System.out.println("executeDataQuery sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getTimestamp(1)); // date 0
				line.add(rs.getInt(2));// day 1
				line.add(rs.getString(3));// flock 2
				line.add(rs.getInt(4)); // m_prouct_id 3
				line.add(rs.getBigDecimal(5));// qty 4
				line.add(rs.getBigDecimal(6));// A_egg 5
				line.add(rs.getBigDecimal(7));// B 6
				line.add(rs.getBigDecimal(8));// C 7
				line.add(rs.getBigDecimal(9));// crck 8
				line.add(rs.getBigDecimal(10));// crsh 9
				line.add(rs.getBigDecimal(11));// tegg 10
				line.add(rs.getBigDecimal(12)); // light_hours 11
				line.add(rs.getBigDecimal(13));// bodyweight 12
				line.add(rs.getBigDecimal(14));// water_consumption 13
				line.add(rs.getBigDecimal(15));// maxtemp 14
				line.add(rs.getBigDecimal(16));// mintemp 15
				line.add(rs.getBigDecimal(17));// uniformity 16
				line.add(rs.getBigDecimal(18));// mortalityqty 17
				line.add(rs.getInt(19));// t_productiondata_id 18
				line.add(rs.getTimestamp(20)); // nxtdate 19
				line.add(rs.getInt(21));// m_attr_id 20
				line.add(rs.getBigDecimal(22));// saleQty 21
				line.add(rs.getBigDecimal(23));// meatty 22
				line.add(rs.getBigDecimal(24));// price 23
				line.add(rs.getBigDecimal(25));// uniform
				data.add(line);

				Vector<Object> line1 = new Vector<Object>();
				line1.add(rs.getBigDecimal(12));// l
				line1.add(rs.getBigDecimal(14));// w
				line1.add(rs.getBigDecimal(15));// mx
				line1.add(rs.getBigDecimal(16));// mn
				line1.add(rs.getBigDecimal(13));// bdy
				line1.add(rs.getBigDecimal(17));// uniform
				line1.add(rs.getBigDecimal(26));// eggweight

				String key = rs.getInt(4) + "-" + rs.getString(3);

				/*************** stats ************/
				EGG_statList.put(key, line1);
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
			createMainPanel();
			addXtraProductPanel();
			enableOK();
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
		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();
			int AmotizationProduction_id = 0;
			if (btnName != null && btnName.equals("btnOk")) {

				if (isEntered) {
					return;
				} else {
					isEntered = true;
				}

				check(); // checkingStart
			} else if (btnName != null && btnName.equals("btnCancel")) {
				try {
					FDialog.ask(m_WindowNo, form, "Are you sure you want to Cancel this Form? ",
							new Callback<Boolean>() {

								@Override
								public void onCallback(Boolean result) {
									if (result) {
										SessionManager.getAppDesktop().closeActiveWindow();
									}
								}
							});
				} catch (Exception e1) {
					// TODO: handle exception
				}

			} else if (btnName != null && btnName.equals("btnVoid")) {
				if (data != null && data.size() > 0) {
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
				int m_product_id = m_productList.get(loc);
				String fl = FLockList.get(loc) + "";

				String key = m_product_id + "-" + fl; // flock wise product key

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
				String fl = FLockList.get(loc) + "";

				String key = m_product_id + "-" + fl + ""; // flock wise product key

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

		}
	} // actionPerformed

	private void Void() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " select t.t_productiondata_id "
				+ "	from t_productiondata t join m_product p on(t.m_product_id = p.m_product_id) "
				+ "	where t.description ='EggProductionDataEntry' " + "	and t.ad_org_id = " + AD_Org_ID
				+ "	and t.m_locator_id= " + M_Locator_ID + "	and t.isprocessed ='N' " + " ";

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				DB.executeUpdateEx("DELETE T_Product_issue WHERE t_productiondata_ID=" + rs.getInt(1), null);
				DB.executeUpdateEx("DELETE t_productiondata WHERE t_productiondata_ID=" + rs.getInt(1), null);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private int FindEggstore(int wareHouseId) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int M_Locator_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " SELECT M_Locator_ID,Value  FROM  M_Locator  " + " WHERE  M_Warehouse_ID=" + wareHouseId
				+ " AND value like '%-EggStore%'" + " ORDER BY Value";

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				M_Locator_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return M_Locator_ID;
	}

	int prev_attr_ID = 0;
	String confirmation = "";
	int day1 = 0;
	ArrayList issueshedOther = new ArrayList();

	private void check() throws Exception {
		day1 = 0;
		boolean isOpen = isPeriodOpen();
		issueshedOther.clear();
		if (!isOpen) {
			FDialog.error(m_WindowNo, form, "Period is not opened yet,Can not continue.");
			isEntered = false;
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
		int eggLocator_id = FindEggstore(ad_warehouse_id);
		if (eggLocator_id < 1) {
			FDialog.error(m_WindowNo, form, "EggStore Locator Not Found");
			isEntered = false;
			return;
		}
		boolean BodyWeightFound=false;
		issueOrder.clear();
		eggProduction.clear();
		totalEggList.clear();
		IssueAllProductList.clear();
		confirmation = "<br><b><font size=3><center>Confirm Production<center></font></b>"
				+ "<center><font size=3><center>Egg Production Data</center></font></b></b>" + "<table border='1'>"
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
		// IssueAllProductList.clear();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		// egg_produced_product_ID=0;
		egg_produced_qty = Env.ZERO;

		produced_product = 0;
		produced_qty = Env.ZERO;
		String confirmationFeed = " ";
		String mortalitymsg="";
		String bodymsg="";
		String weeklybodymsg ="";
		boolean isokay = false;
		int birdcount = 0;
		String Cat = "";
		String checkProductName = "";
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
		issueData.clear();
		productMoveData.clear();
		for (int i = 0; i < m_selectionList.size(); i++)
			if (isSelectionSelected(m_selectionList.get(i))) {
				int loc = i;
				// Textbox mortality = (Textbox) mortalityList.get(loc);
				int prod_id = m_productList.get(loc);
				String flock = FLockList.get(loc);
				day1 = dayList.get(i);
				birdcount = birdcount + 1;
				MProduct mproduct = new MProduct(Env.getCtx(), prod_id, null);
				Cat = mproduct.getM_Product_Category().getName();
				checkProductName=mproduct.getName();
				String value = ValueList.get(loc);
				Timestamp nextdate = nxtdateList.get(loc);/**************** increment date ****************/
				int day = dayList.get(loc);
				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
				MAcctSchema as = acctschemas[0];
				if (mproduct.get_ID() > 1) {
					String costingMethod = mproduct.getCostingMethod(as);
					if (costingMethod == null) {

						FDialog.error(m_WindowNo, form, "Error",
								"No Costing Method For Product: " + mproduct.getValue() + "-" + mproduct.getName());
						isEntered = false;// 29 July 09
						return;
					}
					if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

						FDialog.error(m_WindowNo, form, "Error", "COSTINGMETHOD_StandardCosting Mandatory For Product: "
								+ mproduct.getValue() + "-" + mproduct.getName());
						isEntered = false;// 29 July 09
						return;
					}
					int M_AttributeSet_ID = mproduct.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {

						FDialog.error(m_WindowNo, form, "Error",
								"M_AttributeSet_ID setup Not Found For Product: " + mproduct.getValue() + "-"
										+ mproduct.getName() + " <br> Please contact with IT dept.");
						isEntered = false;// 29 July 09
						return;
					}
					if (mproduct != null && mproduct.get_ID() > 1 && mproduct.isItem()) {
						BigDecimal cost = getCurrentcost(mproduct, null);
						if (cost.signum() != 1) {

							FDialog.error(m_WindowNo, form, "Error",
									"Product Standard Cost (Cost Element=Material) Not found. Product: "
											+ mproduct.getValue() + "-" + mproduct.getName());
							isEntered = false;// 29 July 09
							return;
						}
					}
				}
				// Rifat End
				if (mproduct.getWeight().compareTo(Env.ONE) < 1) {
					String m = mproduct.getValue() + "_" + mproduct.getName() + " do not have correct weight.";
					// FDialog.error(m_WindowNo, "Error", m);
					// return;
				}

				// Textbox salebox = (Textbox) saleQtyList.get(loc);
				// BigDecimal saleQty = new BigDecimal(salebox.getValue());

				Label m_qty = (Label) m_qtyList.get(i);
				BigDecimal avlQty = new BigDecimal(m_qty.getValue());
				total_BQty = total_BQty.add(avlQty);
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
				if (avlQty.compareTo(mortalityQty.add(saleQty)) == -1) {
					FDialog.error(m_WindowNo, form, "mortalityQty+saleQty Should Less Or Equal Available Bird Qty."
							+ "<br> Product: " + mproduct.getValue() + "-" + mproduct.getName());
					isEntered = false;
					return;
				}

				// int issue_product = prod_id;
				int m_attributesetID1 = (Integer) AttributeidList.get(i);
				BigDecimal qty1 = avlQty;
				MProduct product1 = new MProduct(Env.getCtx(), prod_id, null); // issue
				BigDecimal isAvailqnty1 = checkqnty(prod_id, m_attributesetID1, AD_Org_ID, M_Locator_ID,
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
				total_MQty = total_MQty.add(mortalityQty);
				total_MeQty = total_MeQty.add(meatQty);
				if (saleQty.compareTo(Env.ZERO) == 1) {
					if (meatQty.signum() != 1) {
						FDialog.error(m_WindowNo, form, "Converted MeatQty Should be Grater than Zero."
								+ "<br> Product: " + mproduct.getValue() + "-" + mproduct.getName());
						isEntered = false;
						return;
					}
				}
				total_SQty = total_SQty.add(saleQty);
				BigDecimal remQty = avlQty.subtract(mortalityQty.add(saleQty));
				total_RQty = total_RQty.add(remQty);
				ArrayList GetBirdList = getAllBird_ID(prod_id, null); // picking bom product ;Multiple bom checking for
																		// next product
				if (GetBirdList.size() > 0) {
					if (produced_product > 0 && isokay == true) {

						FDialog.error(m_WindowNo, "Error", "Multiple bom product found for next product"); // dispose();
						isEntered = false;
						return;

					}
					if (produced_product <= 0) {
						produced_product = prod_id;
						produced_qty = avlQty.subtract(mortalityQty.add(saleQty)).setScale(0, BigDecimal.ROUND_HALF_UP);
						loc_produced = loc;
						prev_attr_ID = (Integer) AttributeidList.get(loc);
						isokay = true;

					}
				}

				if ((mortalityQty.compareTo(Env.ZERO) == 1 || saleQty.compareTo(Env.ZERO) == 1) && MS_Exist == false) {
					MS_Exist = true;
				}
				if (saleQty.compareTo(Env.ZERO) == 1 && S_Exist == false) {
					S_Exist = true;
				}
				/**************** egg qnty ********************/
				boolean isEgg = isEggProduct(value);
				String row = "";
				BigDecimal Aegg = Env.ZERO;
				BigDecimal Begg = Env.ZERO;
				BigDecimal Cegg = Env.ZERO;
				BigDecimal Cr = Env.ZERO;
				BigDecimal Br = Env.ZERO;
				if (isEgg) {
					Aegg = new BigDecimal(((Textbox) A_qtyList.get(loc)).getValue() + "");
					Begg = new BigDecimal(((Textbox) B_qtyList.get(loc)).getValue() + "");
					Cegg = new BigDecimal(((Textbox) C_qtyList.get(loc)).getValue() + "");
					Cr = new BigDecimal(((Textbox) crackedEggList.get(loc)).getValue() + "");
					Br = new BigDecimal(((Textbox) brokenCrushedEggList.get(loc)).getValue() + "");
					total_A = total_A.add(Aegg);
					total_B = total_B.add(Begg);
					total_C = total_C.add(Cegg);
					total_Cr = total_Cr.add(Cr);
					total_Br = total_Br.add(Br);
					Vector EggData = new Vector();
					EggData.add(Aegg);
					EggData.add(Begg);
					EggData.add(Cegg);
					EggData.add(Cr);
					EggData.add(Br);
					// row = "<td><font size=2>" + Aegg + "</font></td>" + "<td><font size=2>" +
					// Begg + "</font></td>"
					// + "<td><font size=2>" + Cegg + "</font></td>" + "</tr>";

					totalEggList.put((Checkbox) m_selectionList.get(loc), EggData);

					Vector eggproductList = (Vector) eggProductFromBom.get(m_selectionList.get(loc));

					// check creak Product
					if (eggproductList.size() > 0) {
						int finishedproductA = Integer.valueOf(eggproductList.get(0) + "").intValue();
						MProduct mProdproduct = new MProduct(Env.getCtx(), finishedproductA, null);
						String CrProduct = getNewName(mProdproduct.getValue());
						if (CrProduct.compareTo("youngBird") == 0) {
							FDialog.error(m_WindowNo, form, "Error", "Crack Product Code Not Found For Product: "
									+ mproduct.getValue() + "-" + mproduct.getName());
							isEntered = false;// 29 July 09
							return;
						}
						MProduct[] productL = MProduct.get(Env.getCtx(), "value='" + CrProduct + "'", null);
						if (productL != null && productL.length > 0) {

						} else {
							FDialog.error(m_WindowNo, form, "Error", "Crack Product Code Not Found. "
									+ " Product Line: " + mproduct.getValue() + "-" + mproduct.getName());
							isEntered = false;// 29 July 09
							return;
						}
						MProduct productCr = new MProduct(Env.getCtx(), productL[0].get_ID(), null);
						if (Cr.compareTo(Env.ZERO) == 1) {

							Vector line1 = new Vector();
							line1.add(productCr.get_ID());
							line1.add(Cr.negate());
							line1.add(-1);
							issueshedOther.add(line1);
						}
					}

					int EggA = 0;
					int EggB = 0;
					int EggC = 0;
					for (int j = 0; j < eggproductList.size(); j++) {
						int finishedproductA = Integer.valueOf(eggproductList.get(j) + "").intValue();
						MProduct mProdproduct = new MProduct(Env.getCtx(), finishedproductA, null);

						if (finishedproductA == egg_produced_product_ID) {
							egg_produced_qty = Aegg;
							produced_flock = flock;
							produced_day = day + "";
							produced_nextday = nextdate;
							produced_attribute_ID = 0;
							EggA = finishedproductA;

							if (Cat.compareTo("LayerCProduction") == 0) {
								// egg_produced_qty = Aegg.add(Begg).add(Cegg);
								egg_produced_qty = Begg; // rifat change
							}
						} else {
							MProduct egg = new MProduct(Env.getCtx(), finishedproductA, null);
							if (egg.getValue().contains("B")) {
								EggB = finishedproductA;
							}
							if (egg.getValue().contains("C")) {
								EggC = finishedproductA;
							}
							if (egg.getValue().contains("B")) {
								EggA = finishedproductA;
							}
						}

						String costingMethod = mProdproduct.getCostingMethod(as);
						if (costingMethod == null) {

							FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
									+ mProdproduct.getValue() + "-" + mProdproduct.getName());
							isEntered = false;// 29 July 09
							return;
						}
						if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

							FDialog.error(m_WindowNo, form, "Error",
									"COSTINGMETHOD_StandardCosting Mandatory For Product: " + mProdproduct.getValue()
											+ "-" + mProdproduct.getName());
							isEntered = false;// 29 July 09
							return;
						}
						int M_AttributeSet_ID = mProdproduct.getM_AttributeSet_ID();
						if (M_AttributeSet_ID < 1) {

							FDialog.error(m_WindowNo, form, "Error",
									"M_AttributeSet_ID setup Not Found For Product: " + mProdproduct.getValue() + "-"
											+ mProdproduct.getName() + " <br> Please contact with IT dept.");
							isEntered = false;// 29 July 09
							return;
						}
						if (mProdproduct != null && mProdproduct.get_ID() > 1 && mProdproduct.isItem()) {
							BigDecimal cost = getCurrentcost(mProdproduct, null);
							if (cost.signum() != 1) {

								FDialog.error(m_WindowNo, form, "Error",
										"Product Standard Cost (Cost Element=Material) Not found. Product: "
												+ mProdproduct.getValue() + "-" + mProdproduct.getName());
								isEntered = false;// 29 July 09
								return;
							}
						}

					}

					if (EggA < 1 && egg_produced_product_ID < 1) {

						if (Cat.compareTo("LayerCProduction") != 0) {
							FDialog.error(m_WindowNo, "Error", "A grade Egg Code Not Found"); // dispose();
							isEntered = false;
							return;
						} else {
							FDialog.error(m_WindowNo, "Error", "No Egg Code Not Found"); // dispose();
							isEntered = false;
							return;
						}
					}

					if (Cat.compareTo("LayerCProduction") != 0) {

						if (EggB < 1) {
							FDialog.error(m_WindowNo, "Error", "B grade Egg Code Not Found"); // dispose();
							isEntered = false;
							return;
						}
						if (EggC < 1) {
							FDialog.error(m_WindowNo, "Error", "C grade Egg Code Not Found"); // dispose();
							isEntered = false;
							return;
						}
					}

					// BigDecimal sumEgg = Aegg.add(Begg).add(Cegg);
				}
				Vector statInfo = new Vector();

				String key = prod_id + "-" + flock;

				if (EGG_statList.containsKey(key)) {
					statInfo = (Vector) EGG_statList.get(key);
					BigDecimal light = Env.ZERO;
					BigDecimal water = Env.ZERO;
					BigDecimal maxt = Env.ZERO;
					BigDecimal mint = Env.ZERO;
					BigDecimal body = Env.ZERO;
					BigDecimal uniform = Env.ZERO;
					BigDecimal eggweight = Env.ZERO;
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
					if (light.signum() == -1) {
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
						String mes = "Water Consumption Value Should Be Positive Number. <br>" + mproduct.getValue()
								+ "_" + mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if (water.signum() == -1) {
						String mes = "Water Consumption Value Should Be Positive Number. <br>" + mproduct.getValue()
								+ "_" + mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					try {
						maxt = new BigDecimal(statInfo.get(2) + "");
					} catch (Exception e) {
						// TODO: handle exception
						String mes = "Maximum Temperature Value Should Be Positive Number. <br>" + mproduct.getValue()
								+ "_" + mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if (maxt.signum() == -1) {
						String mes = "Maximum Temperature Value Should Be Positive Number. <br>" + mproduct.getValue()
								+ "_" + mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					try {
						mint = new BigDecimal(statInfo.get(3) + "");
					} catch (Exception e) {
						// TODO: handle exception
						String mes = "Minimum Temperature Value Should Be Positive Number. <br>" + mproduct.getValue()
								+ "_" + mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if (mint.signum() == -1) {
						String mes = "Minimum Temperature Value Should Be Positive Number. <br>" + mproduct.getValue()
								+ "_" + mproduct.getName() + ",Can not continue.";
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
					if (body.signum() == -1) {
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
					if (uniform.signum() == -1) {
						String mes = "Uniformity% Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					if (uniform.compareTo(Env.ONEHUNDRED) == 1) {
						String mes = "Uniformity% Value Should Be less Than Or Equal with 100. <br>"
								+ mproduct.getValue() + "_" + mproduct.getName() + ",Can not continue.";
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
					if (eggweight.signum() == -1) {
						String mes = "egg weight Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
								+ mproduct.getName() + ",Can not continue.";
						FDialog.info(m_WindowNo, form, mes);
						isEntered = false;
						return;
					}
					confirmation = confirmation + "<tr>" + "<td><font size=2>" + mproduct.getValue() + "</font></td>"
							+ "<td><font size=2>" + light + "</font></td>" + "<td><font size=2>" + water
							+ "</font></td>" + "<td><font size=2>" + maxt + "</font></td>" + "<td><font size=2>" + mint
							+ "</font></td>" + "<td><font size=2>" + body + "</font></td>" + "<td><font size=2>"
							+ uniform + "</font></td>" + "<td><font size=2>" + eggweight + "</font></td>"
							+ "<td><font size=2>" + Aegg + "</font></td>" + "<td><font size=2>" + Begg + "</font></td>"
							+ "<td><font size=2>" + Cegg + "</font></td>" + "<td><font size=2>" + Cr + "</font></td>"
							+ "<td><font size=2>" + Br + "</font></td>" + "<td><font size=2>" + avlQty + "</font></td>"
							+ "<td><font size=2>" + mortalityox.getValue() + "</font></td>" + "<td><font size=2>"
							+ salebox.getValue() + "</font></td>" + "<td><font size=2>" + meatbox.getValue()
							+ "</font></td>" + "<td><font size=2>" + remQty + "</font></td>"
							/*
							 * + "<td><font size=2>"+move.getValue()+"</font></td>" +
							 * "<td><font size=2>"+sale.getValue()+"</font></td>"
							 */ + "</tr>";
				}

				if (EGG_IssueData.containsKey(key)) {
					boolean hasFeed = false;
					ArrayList extraProductList = (ArrayList) EGG_IssueData.get(key);
					for (int k = 0; k < extraProductList.size(); k++) {
						BigDecimal isAvailqnty = Env.ZERO;
						Vector productLine = (Vector) extraProductList.get(k);
						int issue_product = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
						BigDecimal issueQty = (BigDecimal) productLine.get(2);
						int attr = Integer.valueOf(productLine.get(4) + "").intValue();
						MProduct product = new MProduct(Env.getCtx(), issue_product, null); // issue
						// MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),
						// AD_Client_ID);
						// MAcctSchema as = acctschemas[0];
						MProduct issueProduct = new MProduct(Env.getCtx(), issue_product, null); // issue
						int M_Product_Category_ID = issueProduct.getM_Product_Category_ID();
						MProductCategory mProductCategory = MProductCategory.get(ctx, M_Product_Category_ID);
						int parentCategoryId = mProductCategory.getM_Product_Category_Parent_ID();
						MProductCategory mProductParentCategory = MProductCategory.get(ctx, parentCategoryId);
						String productParentCategory = mProductParentCategory.getValue();
						if (productParentCategory != null && productParentCategory.equals("Feed")) {
							hasFeed = true;
							;
						}
						if (product.get_ID() > 1) {
							String costingMethod = product.getCostingMethod(as);
							if (costingMethod == null) {

								FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
										+ product.getValue() + "-" + product.getName());
								isEntered = false;// 29 July 09
								return;
							}
							if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)) {

								// continue; // avg issue product sholud be Internal Use as Factory OH
							} else {
								if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

									FDialog.error(m_WindowNo, form, "Error",
											"COSTINGMETHOD_StandardCosting Mandatory For Product: " + product.getValue()
													+ "-" + product.getName());
									isEntered = false;// 29 July 09
									return;
								}
								int M_AttributeSet_ID = product.getM_AttributeSet_ID();
								if (M_AttributeSet_ID < 1) {

									FDialog.error(m_WindowNo, form, "Error",
											"M_AttributeSet_ID setup Not Found For Product: " + product.getValue() + "-"
													+ product.getName() + " <br> Please contact with IT dept.");
									isEntered = false;// 29 July 09
									return;
								}
								if (product != null && product.get_ID() > 1 && product.isItem()) {
									BigDecimal cost = getCurrentcost(product, null);
									if (cost.signum() != 1) {

										FDialog.error(m_WindowNo, form, "Error",
												"Product Standard Cost (Cost Element=Material) Not found. Product: "
														+ product.getValue() + "-" + product.getName());
										isEntered = false;// 29 July 09
										return;
									}
								}
							}

						}
						Vector qtyInfo = new Vector();
						qtyInfo.add(issue_product);
						qtyInfo.add(attr);

						if (IssueAllProductList.containsKey(qtyInfo)) {
							BigDecimal tq = (BigDecimal) IssueAllProductList.get(qtyInfo);
							tq = tq.add(issueQty);
							IssueAllProductList.put(qtyInfo, tq);
						} else {
							IssueAllProductList.put(qtyInfo, issueQty);
						}

					}
					if (!hasFeed) {
						confirmationFeed = confirmationFeed + "<br>No feed Entry Found for " + mproduct.getValue() + "-"
								+ mproduct.getName();
						// FDialog.warn(m_WindowNo, form, "Error", "No feed for
						// "+mproduct.getValue()+"-"+mproduct.getName()+"");
					}
				} else {
					confirmationFeed = confirmationFeed + "<br>No feed Entry Found for " + mproduct.getValue() + "-"
							+ mproduct.getName();
					// FDialog.warn(m_WindowNo, form, "Error", "No feed for
					// "+mproduct.getValue()+"-"+mproduct.getName()+".");
				}
			}
//		if (Cat.compareTo("BroilerGPProduction") == 0) {// rifat block 31 Aug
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

		if (IssueAllProductList.size() > 0) {
			Iterator hmIterator = IssueAllProductList.entrySet().iterator();
			while (hmIterator.hasNext()) {

				Map.Entry mapElement = (Map.Entry) hmIterator.next();
				Vector qtyInfo = (Vector) mapElement.getKey();
				int issue_product = Integer.valueOf(qtyInfo.get(0) + "").intValue();
				// int m_attributesetID = Integer.valueOf(qtyInfo.get(1) + "").intValue();
				BigDecimal qty = (BigDecimal) mapElement.getValue();
				MProduct product = new MProduct(Env.getCtx(), issue_product, null); // issue
				BigDecimal isAvailqnty = checkqntyWithoutAttribute(issue_product, AD_Org_ID, M_Locator_ID,
						ad_warehouse_id);

				if (isAvailqnty.compareTo(qty) < 0) {
					String mes = "Insufficient inventory for " + product.getValue() + "_" + product.getName()
							+ ",Can not continue.";
					FDialog.info(m_WindowNo, form, mes);
					isEntered = false;
					return;
				}

				BigDecimal remqty = (BigDecimal) mapElement.getValue();
				BigDecimal movqty = Env.ZERO;
				Boolean isEnter = true;
				ArrayList attributeset = new ArrayList();
				attributeset = product_AttributeIns_ID(issue_product, M_Locator_ID);
				if (attributeset.size() < 1) {
					isCommit = false;
					info = "AttributesetInstance Inventory Not avilable. Product: " + product.getValue() + "-"
							+ product.getName();
					FDialog.info(m_WindowNo, form, info);
					isEntered = false;
					return;
				}
				for (int j = 0; (j < attributeset.size()) && (isEnter == true); j++) {
					Vector attribute_set = (Vector) attributeset.get(j);
					BigDecimal lineqty = (BigDecimal) attribute_set.get(1);
					int M_AttributeSetInstance_ID = (Integer) attribute_set.get(0);
					if (remqty.compareTo(lineqty) == 1) {
						isEnter = true;
						movqty = lineqty;
						remqty = remqty.subtract(lineqty);
						Vector line1 = new Vector();
						line1.add(issue_product);
						line1.add(movqty);
						line1.add(M_AttributeSetInstance_ID);
						if (movqty.signum()==0) {
							FDialog.error(m_WindowNo, form, "Error",
									"Zero Qty Not Allow For Product: " + product.getValue() + "-" + product.getName() +" <Br> Please Delete This Issue Line");
							isEntered = false;
							return;
						}
						MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
						MAcctSchema as = acctschemas[0];
						String costingMethod = product.getCostingMethod(as);
						if (costingMethod == null) {

							FDialog.error(m_WindowNo, form, "Error",
									"No Costing Method For Product: " + product.getValue() + "-" + product.getName());
							isEntered = false;
							return;
						}
						if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)) {
							issueshedOther.add(line1);// continue; // avg issue product sholud be Internal Use as
														// Factory OH
						} else {
							issueData.add(line1);
						}
					} //
					else {
						isEnter = false;
						movqty = remqty;
						remqty = Env.ZERO;
						Vector line1 = new Vector();
						line1.add(issue_product);
						line1.add(movqty);
						line1.add(M_AttributeSetInstance_ID);
						if (movqty.signum()==0) {
							FDialog.error(m_WindowNo, form, "Error",
									"Zero Qty Not Allow For Product: " + product.getValue() + "-" + product.getName() +" <Br> Please Delete This Issue Line");
							isEntered = false;
							return;
						}
						MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
						MAcctSchema as = acctschemas[0];
						String costingMethod = product.getCostingMethod(as);
						if (costingMethod == null) {

							FDialog.error(m_WindowNo, form, "Error",
									"No Costing Method For Product: " + product.getValue() + "-" + product.getName());
							isEntered = false;
							return;
						}
						if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)) {
							issueshedOther.add(line1);// continue; // avg issue product sholud be Internal Use as
														// Factory OH
						} else {
							issueData.add(line1);
						}

					} //
				}
				if (remqty.signum() != 0) {
					isCommit = false;
					info = "Inventory Not avilable. Shortage Qty: " + remqty + " <br>Product: " + product.getValue()
							+ "-" + product.getName();
				}
			}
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

		if (EGG_IssueData.values().size() > 0) {
			confirmation = confirmation + "</table>" + ExtraProduct;
			confirmation = confirmation + "</table>";
		} else {
			confirmation = confirmation + "</table>";
		}

		if (MS_Exist) {
			if (produced_product <= 0) {

				FDialog.error(m_WindowNo, "Error", "Produced Product Not found"); // dispose();
				isEntered = false;
				return;
			}

		}
		if (egg_produced_product_ID <= 0) {

			FDialog.error(m_WindowNo, "Error", "Produced Product Not found for Egg"); // dispose();
			isEntered = false;
			return;
		}
		if (S_Exist) {
			Charge_ID = getChargeID("Other Income - Others");
			String sql = "select c_bpartner_ID from c_bpartner  where name ='SundrySales' " + "and AD_Client_ID ="
					+ AD_Client_ID;
			m_C_BPartner_ID = DB.getSQLValue(null, sql);
		}
		int C_Charge_ID = getChatgeID();
		if (C_Charge_ID < 1) {
			info = " C_Charge_ID 'Production Expenses Other' Not Found";
			FDialog.error(m_WindowNo, "Error", info);
			isEntered = false;
			return;
		}
		int C_Charge_ID_ForFuel = getChatgeIDForFuel();
		if (C_Charge_ID_ForFuel < 1) {
			info = " C_Charge_ID 'Production Expenses -Fuel' Not Found";
			FDialog.error(m_WindowNo, "Error", info);
			isEntered = false;
			return;
		}
		int C_Charge_IDCr = getChatgeIDCr();
		if (C_Charge_IDCr < 1) {
			info = " C_Charge_ID 'Inventory Adjustment-Crack Eggs' Not Found";
			FDialog.error(m_WindowNo, "Error", info);
			isEntered = false;
			return;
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
		if (confirmationFeed.length()+ mortalitymsg.length()+bodymsg.length()+weeklybodymsg.length()<2) {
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

	private int getChatgeID() {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		int C_Charge_ID = 0;

		sql = new StringBuffer("");
		sql.append("select C_Charge_id from C_charge where Ad_client_id=" + AD_Client_ID
				+ " ANd  Name='Production Expenses Other'" + "");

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
	
	private int getChatgeIDForFuel() {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		int C_Charge_ID = 0;

		sql = new StringBuffer("");
		sql.append("select C_Charge_id from C_charge where Ad_client_id=" + AD_Client_ID
				+ " ANd  Name='Production Expenses -Fuel'" + "");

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

	private int getChatgeIDCr() {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		int C_Charge_ID = 0;

		sql = new StringBuffer("");
		sql.append("select C_Charge_id from C_charge where Ad_client_id=" + AD_Client_ID
				+ " ANd  Name='Inventory Adjustment-Crack Eggs'" + "");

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

	private ArrayList product_AttributeIns_ID(int m_pro_ID, int M_locator_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT s.M_AttributeSetInstance_ID, " + " coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  "
				+ " FROM  M_StorageOnHand s"
				+ " left JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE s.AD_Org_ID= " + AD_Org_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID + " and s.M_locator_ID = " + M_locator_ID
				// + " and s.M_AttributeSetInstance_ID > 0 "
				+ " and s.qtyonhand > 0 " + " group by s.M_AttributeSetInstance_ID,asi.guaranteedate "
				+ " order by asi.guaranteedate");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Boolean conf = false;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(2).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2));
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

	private boolean isPeriodOpen() throws Exception {
		boolean isOpen = false;
		Timestamp DateTrx = (Timestamp) dateField.getValue();

		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingOrder)) {
			isOpen = false;
		} else if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingCostCollector)) {
			isOpen = false;
		} else
			isOpen = true;

		return isOpen;
	}

	/**
	 * save the extra product to the mo
	 */
	String produced_flock = "";
	String produced_day = "";
	Timestamp produced_nextday = null;
	int produced_attribute_ID = 0;
	boolean MS_Exist = false;
	boolean S_Exist = false;
	private int Charge_ID = 0;
	int m_C_BPartner_ID = 0;

	private void cmd_saveissue() {

		int eggLocator_id = FindEggstore(ad_warehouse_id);
		if (eggLocator_id < 1) {
			FDialog.error(m_WindowNo, form, "EggStore Locator Not Found");
			return;
		}
		Boolean isCommit = true;
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		AD_Org_ID = Integer.valueOf(orgField.getValue() + "").intValue();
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
			trx = Trx.get(Trx.createTrxName("EPDataApproval"), true); // donot change TrxName=EPDataApproval. user in
																		// Egg Physical Inventory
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
				boolean iu_created = false;
				int IUline = 0;
				CreatePPOrderIssueAndReceipt crt = new CreatePPOrderIssueAndReceipt();
				int PP_Order_ID = 0;
				int MS_PP_Order_ID = 0;
				MInventory mInventoryForMortality = null;
				String description = "";
				boolean isInvoiceCreated = false;
				MInvoice mInvoice = null;
				int LineNo = 10;
				productBCList.clear();
				MS_issueData.clear();
				BigDecimal lineNetAmt = Env.ZERO;
				/**Rifat Added 30 Oct 2022
				 * When 2 user try to complete, it should be blocked
				 */
				for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						int production_id = Integer.valueOf(productionList.get(i) + "");
						X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), production_id,
								get_TrxName());
						boolean isprocessed=Production.isProcessed();
						if(isprocessed) {
							FDialog.error(m_WindowNo, form, "Another user already complete This Approval Entry");
							isEntered = false;
							isCommit = false;
						}
					}
				}
				//rifat end
				// ====================for moratility sale
				if (MS_Exist && isCommit) {
					MProduct p_product = new MProduct(Env.getCtx(), produced_product, get_TrxName());
					int MO_AttributeSetInstanceID = createAttributeset(p_product, p_product.getAttributeSet(),
							prev_attr_ID, DateTrx, day1, get_TrxName());
					MS_PP_Order_ID = createMO(produced_product, produced_qty, crt, DateTrx, MO_AttributeSetInstanceID, // prev_attr_ID,
							get_TrxName());
					if (MS_PP_Order_ID <= 0) {

						isCommit = false;
						info = info + "MO not created";
					}
				}
				// =====================================Egg MFG
				if (isCommit == true) {
					// int M_AttributeSetInstance_ID
					// =createAttributeset(p_product,p_product.getAttributeSet(),prev_attr_ID,DateTrx,
					// get_TrxName());
					MProduct p_product = new MProduct(Env.getCtx(), egg_produced_product_ID, get_TrxName());

					int M_AttributeSetInstance_ID = createAttributeset(p_product, p_product.getAttributeSet(),
							prev_attr_ID, DateTrx, day1, get_TrxName());
					PP_Order_ID = createMO(egg_produced_product_ID, egg_produced_qty, crt, DateTrx,
							M_AttributeSetInstance_ID, get_TrxName(), M_Locator_ID);

					Vector<Object> line = new Vector<Object>();
					line.add(egg_produced_product_ID);
					line.add(egg_produced_qty);
					line.add(M_AttributeSetInstance_ID);
					productMoveData.add(line);
				}
				if (PP_Order_ID > 0 && isCommit) {
				} else {
					isCommit = false;
					info = info + "MO not created";

				}
				// issueData.clear();
				String Cat = "";
				boolean islastDateUpdate = false;
				for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						Vector statInfo = new Vector();
						int production_id = Integer.valueOf(productionList.get(i) + "");
						int finished_product_id = m_productList.get(i);
						MProduct prod = new MProduct(Env.getCtx(), finished_product_id, get_TrxName());
						Cat = prod.getM_Product_Category().getName();

						String value = ValueList.get(i);
						Timestamp nextdate = nxtdateList.get(i);/**************** increment date ****************/
						Timestamp movementdate = m_dateList.get(i);
						Label m_qty = (Label) m_qtyList.get(i);
						BigDecimal avlQty = new BigDecimal(m_qty.getValue());
						Textbox mortality = (Textbox) mortalityList.get(i);
						BigDecimal mortalityQty = new BigDecimal(mortality.getValue());
						int day = dayList.get(i);
						String flock = FLockList.get(i) + "";
						Vector eggproductList = (Vector) eggProductFromBom.get(m_selectionList.get(i));
						String key = finished_product_id + "-" + flock;
						X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), production_id,
								get_TrxName());
						statInfo = (Vector) EGG_statList.get(key);/******* statistics ************/
						// ArrayList extraP= (ArrayList) EGG_IssueData.get(key);
						BigDecimal Aegg = Env.ZERO;
						BigDecimal Begg = Env.ZERO;
						BigDecimal Cegg = Env.ZERO;
						BigDecimal totalEgg = Env.ZERO;
						BigDecimal brokenCrushedEgg = Env.ZERO;
						BigDecimal cracked = Env.ZERO;
						boolean isegg = isEggProduct(value);
						if (isCommit && !islastDateUpdate) {
							isCommit = updateLastProductionDate(M_Locator_ID, flock, DateTrx);
							islastDateUpdate = true;
						}
						if (!isCommit) {
							continue;
						}
						if (isegg) {// ===========111,113
							Aegg = new BigDecimal(((Textbox) A_qtyList.get(i)).getValue() + "");
							// =============A, B,c into issuedata
							Begg = new BigDecimal(((Textbox) B_qtyList.get(i)).getValue() + "");
							Cegg = new BigDecimal(((Textbox) C_qtyList.get(i)).getValue() + "");
							cracked = new BigDecimal(((Textbox) crackedEggList.get(i)).getValue() + "");
							brokenCrushedEgg = new BigDecimal(((Textbox) brokenCrushedEggList.get(i)).getValue() + "");
							totalEgg = Aegg.add(Begg).add(Cegg);
							int finishedproductA = 0;
							int finishedproductB2 = 0;
							int finishedproductC2 = 0;

							if (Cat.compareTo("LayerCProduction") != 0) {
								for (int j = 0; j < eggproductList.size(); j++) {
									int finishedproductegg = Integer.valueOf(eggproductList.get(j) + "").intValue();
									MProduct egg = new MProduct(Env.getCtx(), finishedproductegg, null);
									if (egg.getValue().contains("A")) {
										finishedproductA = finishedproductegg;
									}
									if (egg.getValue().contains("B")) {
										finishedproductB2 = finishedproductegg;
									}
									if (egg.getValue().contains("C")) {
										finishedproductC2 = finishedproductegg;
									}
								}
								if (finishedproductA < 1) {
									isCommit = false;
									info = info + " \nA grade Egg Code Not Found";
								}
								if (finishedproductB2 < 1) {
									isCommit = false;
									info = info + " \nB grade Egg Code Not Found";
								}
								if (finishedproductC2 < 1) {
									isCommit = false;
									info = info + " \nC grade Egg Code Not Found";
								}

								// int finishedproductA = Integer.valueOf(eggproductList.get(0) +
								// "").intValue();
								MProduct prod22 = new MProduct(Env.getCtx(), finishedproductA, get_TrxName());
								// int finishedproductB2 = Integer.valueOf(eggproductList.get(1) +
								// "").intValue();
								// int finishedproductC2 = Integer.valueOf(eggproductList.get(2) +
								// "").intValue();
								MProduct prod222 = new MProduct(Env.getCtx(), finishedproductC2, get_TrxName());
								if (finishedproductA != egg_produced_product_ID) {
									Vector<Object> lineA = new Vector<Object>();
									lineA.add(finishedproductA);
									lineA.add(Aegg.negate());
									MProduct prodEgg = new MProduct(Env.getCtx(), finishedproductA, get_TrxName());
									int M_AttributeSetInstance_IDA = createAttributeset(prodEgg,
											prodEgg.getAttributeSet(), prev_attr_ID, DateTrx, day, get_TrxName());
									// getAttribSetInstanceToIdByEggCategory(finishedproductA,
									// "A", flock, String.valueOf(day), nextdate, get_TrxName());
									lineA.add(M_AttributeSetInstance_IDA);
									issueData.add(lineA);// A egg

									// For Move Data
									Vector<Object> line = new Vector<Object>();
									line.add(finishedproductA);
									line.add(Aegg);
									line.add(M_AttributeSetInstance_IDA);
									productMoveData.add(line);
								}
								if (Begg.signum() == 1) {
									Vector<Object> lineB2 = new Vector<Object>();
									lineB2.add(finishedproductB2);
									lineB2.add(Begg.negate());
									MProduct prodEgg = new MProduct(Env.getCtx(), finishedproductB2, get_TrxName());
									int M_AttributeSetInstance_IDB2 = createAttributeset(prodEgg,
											prodEgg.getAttributeSet(), prev_attr_ID, DateTrx, day, get_TrxName());
									lineB2.add(M_AttributeSetInstance_IDB2);
									issueData.add(lineB2);// B egg

									Vector<Object> line = new Vector<Object>();
									line.add(finishedproductB2);
									line.add(Begg);
									line.add(M_AttributeSetInstance_IDB2);
									productMoveData.add(line);
								}
								if (Cegg.signum() == 1) {
									Vector<Object> lineC2 = new Vector<Object>();
									lineC2.add(finishedproductC2);
									lineC2.add(Cegg.negate());
									MProduct prodEgg = new MProduct(Env.getCtx(), finishedproductC2, get_TrxName());
									int M_AttributeSetInstance_IDC2 = createAttributeset(prodEgg,
											prodEgg.getAttributeSet(), prev_attr_ID, DateTrx, day, get_TrxName());
									lineC2.add(M_AttributeSetInstance_IDC2);
									issueData.add(lineC2);// c egg

									Vector<Object> line = new Vector<Object>();
									line.add(finishedproductC2);
									line.add(Cegg);
									line.add(M_AttributeSetInstance_IDC2);
									productMoveData.add(line);
								}
							} else {

								for (int j = 0; j < eggproductList.size(); j++) {
									int finishedproductegg = Integer.valueOf(eggproductList.get(j) + "").intValue();
									MProduct egg = new MProduct(Env.getCtx(), finishedproductegg, null);
									if (egg.getValue().contains("A")) {
										finishedproductA = finishedproductegg;
									}
									if (egg.getValue().contains("B")) {
										finishedproductB2 = finishedproductegg;
									}
									if (egg.getValue().contains("C")) {
										finishedproductC2 = finishedproductegg;
									}
								}
								if (finishedproductA < 1) {
									isCommit = false;
									info = info + " \nA grade Egg Code Not Found";
								}
								if (finishedproductB2 < 1) {
									isCommit = false;
									info = info + " \nB grade Egg Code Not Found";
								}
								if (finishedproductC2 < 1) {
									isCommit = false;
									info = info + " \nC grade Egg Code Not Found";
								}

								// int finishedproductA = Integer.valueOf(eggproductList.get(0) +
								// "").intValue();
								// MProduct prod22 = new MProduct(Env.getCtx(), finishedproductA,
								// get_TrxName());
								// int finishedproductB2 = Integer.valueOf(eggproductList.get(1) +
								// "").intValue();
								// int finishedproductC2 = Integer.valueOf(eggproductList.get(2) +
								// "").intValue();
								// MProduct prod222 = new MProduct(Env.getCtx(), finishedproductC2,
								// get_TrxName());
								if (Aegg.signum() == 1) {
									Vector<Object> lineA = new Vector<Object>();
									lineA.add(finishedproductA);
									lineA.add(Aegg.negate());
									MProduct prodEgg = new MProduct(Env.getCtx(), finishedproductA, get_TrxName());
									int M_AttributeSetInstance_IDA = createAttributeset(prodEgg,
											prodEgg.getAttributeSet(), prev_attr_ID, DateTrx, day, get_TrxName());
									// getAttribSetInstanceToIdByEggCategory(finishedproductA,
									// "A", flock, String.valueOf(day), nextdate, get_TrxName());
									lineA.add(M_AttributeSetInstance_IDA);
									issueData.add(lineA);// A egg

									// For Move Data
									Vector<Object> line = new Vector<Object>();
									line.add(finishedproductA);
									line.add(Aegg);
									line.add(M_AttributeSetInstance_IDA);
									productMoveData.add(line);
								}
								if (finishedproductB2 != egg_produced_product_ID) {
									Vector<Object> lineB2 = new Vector<Object>();
									lineB2.add(finishedproductB2);
									lineB2.add(Begg.negate());
									MProduct prodEgg = new MProduct(Env.getCtx(), finishedproductB2, get_TrxName());
									int M_AttributeSetInstance_IDB2 = createAttributeset(prodEgg,
											prodEgg.getAttributeSet(), prev_attr_ID, DateTrx, day, get_TrxName());
									lineB2.add(M_AttributeSetInstance_IDB2);
									issueData.add(lineB2);// B egg

									Vector<Object> line = new Vector<Object>();
									line.add(finishedproductB2);
									line.add(Begg);
									line.add(M_AttributeSetInstance_IDB2);
									productMoveData.add(line);
								}
								if (Cegg.signum() == 1) {
									Vector<Object> lineC2 = new Vector<Object>();
									lineC2.add(finishedproductC2);
									lineC2.add(Cegg.negate());
									MProduct prodEgg = new MProduct(Env.getCtx(), finishedproductC2, get_TrxName());
									int M_AttributeSetInstance_IDC2 = createAttributeset(prodEgg,
											prodEgg.getAttributeSet(), prev_attr_ID, DateTrx, day, get_TrxName());
									lineC2.add(M_AttributeSetInstance_IDC2);
									issueData.add(lineC2);// c egg

									Vector<Object> line = new Vector<Object>();
									line.add(finishedproductC2);
									line.add(Cegg);
									line.add(M_AttributeSetInstance_IDC2);
									productMoveData.add(line);
								}

							}
							////// change/delete//////////
							Production.setA_EggQty(Aegg);
							Production.setB_EggQty(Begg);
							Production.setC_EggQty(Cegg);
							Production.setCrackedQty(cracked);
							Production.setBrokenAndCrushedEggQty(brokenCrushedEgg);
							Production.setTotalEggQty(totalEgg);
							int pid = Integer.valueOf(eggproductList.get(0) + "").intValue();
							MProduct pr = new MProduct(Env.getCtx(), pid, get_TrxName());
							String pv = pr.getValue().substring(0, 6);
							Production.setProductValue(pv);
							// Production.setisProcessed(true);
						}
						// =================================Production data(per line)
						BigDecimal l = new BigDecimal(statInfo.get(0) + "");
						BigDecimal w = new BigDecimal(statInfo.get(1) + "");
						BigDecimal maxtm = new BigDecimal(statInfo.get(2) + "");
						BigDecimal mintm = new BigDecimal(statInfo.get(3) + "");
						BigDecimal bodyw = new BigDecimal(statInfo.get(4) + "");
						BigDecimal uni = new BigDecimal(statInfo.get(5) + "");
						BigDecimal eggw = new BigDecimal(statInfo.get(6) + "");
						Textbox salebox = (Textbox) saleQtyList.get(i);
						BigDecimal saleQty = new BigDecimal(salebox.getValue());
						Textbox meatbox = (Textbox) meatQtyList.get(i);
						BigDecimal meatQty = new BigDecimal(meatbox.getValue());
						int m_attr_id = AttributeidList.get(i);
						Production.setQty(avlQty.subtract(mortalityQty));
						Production.setMortalityQty(mortalityQty);
						Production.setLight_Hours(l);
						Production.setWater_consumption(w);
						Production.setBodyWeight(bodyw);
						Production.setmaxtemp(maxtm);
						Production.setmintemp(mintm);
						Production.setUniformity(uni);
						Production.setPP_Order_ID(PP_Order_ID);
						Production.setSaleQty(saleQty);
						Production.setConvertedMeatQty(meatQty);
						Production.seteggwght(eggw);
						// Production.setPrice(saleprice);
						Production.setMS_PP_Order_ID(MS_PP_Order_ID);
						// ---issue
						if (MS_Exist && isCommit) {
							if (finished_product_id != produced_product) {
								Vector<Object> line = new Vector<Object>();
								MProduct prod22 = new MProduct(Env.getCtx(), finished_product_id, get_TrxName());
								int MO_AttributeSetInstanceID = createAttributeset(prod22, prod22.getAttributeSet(),
										m_attr_id, DateTrx, day, get_TrxName());
								line.add(finished_product_id);
								line.add(avlQty.subtract(mortalityQty.add(saleQty)).negate());
								line.add(MO_AttributeSetInstanceID);
								MS_issueData.add(line);
							}
							Vector<Object> line2 = new Vector<Object>();
							line2.add(finished_product_id);
							line2.add(avlQty);
							line2.add(m_attr_id);
							MS_issueData.add(line2);
						} else {
							// update bird attribure
							String desc = "";
							int count = 0;
							MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(),
									m_attr_id, get_TrxName());
							try {
								StringTokenizer st = new StringTokenizer(mAttributeSetInstance1.getDescription(), "_");

								while (st.hasMoreTokens()) {
									count++;
									if (count == 5) {
										break; // old flock
									}
								}
							} catch (Exception e) {
								// TODO: handle exception
							}
							if (count == 5) {
								// old flock
								desc = flock + "_" + day + "_" + DateTrx.toString().substring(0, 11);
								mAttributeSetInstance1.setDescription(desc);
								mAttributeSetInstance1.setGuaranteeDate(DateTrx);
								if (!mAttributeSetInstance1.save()) {
									isCommit = false;
									info = info + "Bird AttributeSetInstance not saved.";
								}
							} else {
								desc = flock + "_" + day + "_"
										+ mAttributeSetInstance1.getGuaranteeDate().toString().substring(0, 11);
								mAttributeSetInstance1.setDescription(desc);
								if (!mAttributeSetInstance1.save()) {
									isCommit = false;
									info = info + "Bird AttributeSetInstance not saved.";
								}
							}
						}
						if (isCommit) {
							/**Rifat Added 30 Oct 2022
							 * When 2 user try to complete, it should be blocked
							 */
							boolean isprocessed=Production.isProcessed();
							if(isprocessed) {
								FDialog.error(m_WindowNo, form, "Another user already complete This Approval Entry");
								isEntered = false;
								isCommit = false;
							}
							Production.setisProcessed(true);
							// rifat end
							if (!Production.save()) {
								isCommit = false;
							}
						}
						// ====//==============update issue table=======================
						if (EGG_IssueData.containsKey(key)) {
							ArrayList extraProductList = (ArrayList) EGG_IssueData.get(key);
							for (int k = 0; k < extraProductList.size(); k++) {
								BigDecimal isAvailqnty = Env.ZERO;
								Vector productLine = (Vector) extraProductList.get(k);
								int Product_Issue_id = Integer.valueOf(productLine.get(7) + "").intValue(); // issue
								BigDecimal issueQty = (BigDecimal) productLine.get(2);
								int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
								if (Product_Issue_id > 0 && isCommit) // exists (update)
								{
									X_T_Product_Issue issue = new X_T_Product_Issue(Env.getCtx(), Product_Issue_id,
											get_TrxName());

									issue.setQty(issueQty);
									if (!issue.save()) {
										isCommit = false;
										MProduct iproduct = new MProduct(Env.getCtx(), Product_Issue_id, null);
										info = info + "T_Product_Issue not Updated.<br> Product:" + iproduct.getName()
												+ " Qty:" + issueQty;
									}
								} else // not exists (insert)
								{
									X_T_Product_Issue issue = new X_T_Product_Issue(Env.getCtx(), 0, get_TrxName());
									issue.setT_ProductionData_ID(production_id);
									issue.setM_Product_ID(issueProduct_id);
									issue.setDescription("EggProductionDataEntry");
									// issue.setM_AttributeSetInstance_ID(attrributesetinstance_id);
									issue.setQty(issueQty);
									issue.setAD_Org_ID(AD_Org_ID);
									if (!issue.save()) {
										isCommit = false;
										MProduct iproduct = new MProduct(Env.getCtx(), Product_Issue_id, null);
										info = info + "T_Product_Issue not Updated.<br> Product:" + iproduct.getName()
												+ " Qty:" + issueQty;
									}
								}
							}
						}
					}
				}
				if (isCommit && MS_Exist) {
					MPPOrder MS_PP_Order = null;
					if (MS_PP_Order_ID > 0 && isCommit && MS_issueData.size() > 0) {
						MS_PP_Order = new MPPOrder(Env.getCtx(), MS_PP_Order_ID, get_TrxName());
						isCommit = crt.saveIssue2(get_TrxName(), MS_PP_Order, 0, M_Locator_ID, ad_warehouse_id,
								Env.ZERO, DateTrx, MS_issueData, 0); // issue
						if (isCommit == false) {
							String lastError = MS_PP_Order.getProcessMsg();
							info = info + "Bird Consumption issue not saved." + lastError;
						}
					}
					// =================close MO
					if (isCommit && MS_PP_Order_ID > 0) {
						isCommit = crt.createReceipt(get_TrxName(), MS_PP_Order, M_Locator_ID,
								MS_PP_Order.getM_Product_ID(), MS_PP_Order.getM_AttributeSetInstance_ID(),
								MS_PP_Order.getQtyOrdered(), DateTrx);
						if (isCommit == false) {
							String lastError = MS_PP_Order.getProcessMsg();
							info = info + "Bird Consumption MFG not completed" + lastError;
						} else {
							info = info + "Bird Consumption MFG : " + MS_PP_Order.getDocumentNo() + "\n";
						}
					}
				}
				// ==============issue
				MPPOrder PP_Order = null;
				if (isCommit && PP_Order_ID > 0)
					PP_Order = new MPPOrder(Env.getCtx(), PP_Order_ID, get_TrxName());
				if (PP_Order_ID > 0 && isCommit && issueData.size() > 0) {
					isCommit = crt.saveIssue2(get_TrxName(), PP_Order, 0, M_Locator_ID, ad_warehouse_id, Env.ZERO,
							DateTrx, issueData, 0); // issue
					if (isCommit == false) {
						String lastError = PP_Order.getProcessMsg();
						info = info + "Egg issue product not saved. " + lastError;
					}
				}
				// =================close MO
				if (isCommit && PP_Order_ID > 0) {
					isCommit = crt.createReceipt(get_TrxName(), PP_Order, M_Locator_ID, PP_Order.getM_Product_ID(),
							PP_Order.getM_AttributeSetInstance_ID(), PP_Order.getQtyOrdered(), DateTrx);
					if (isCommit == false) {
						String lastError = PP_Order.getProcessMsg();
						info = info + "Egg MFG not completed" + lastError;
					} else {
						info = info + "<br> MFG for Egg Production: " + PP_Order.getDocumentNo() + "\n";
					}
				}
				MInventory mInventory = null;
				if (isCommit == true && issueshedOther.size() > 0) {

					int C_DocType_ID = getInternalUseDocType();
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
						System.out.println("Internal Use not saved");
						isCommit = false;
						info = info + "Internal Use not saved";
					} else {
						// isInternalUseCreated=true;
						mInventory_ID = mInventory.get_ID();
						info = info + "<br>Internal Use DocumentNo: " + mInventory.getDocumentNo();
						for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
							if (isSelectionSelected(m_selectionList.get(i))) {
								int production_id = Integer.valueOf(productionList.get(i) + "");
								X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), production_id,
										get_TrxName());
								Production.setM_Inventory_ID(mInventory_ID);
								if (!Production.save()) {
									isCommit = false;
									info = "T_Production Not Updated";
								}
							}
						}

					}
					int C_Charge_ID = getChatgeID();
					int C_Charge_ID_ForFuel = getChatgeIDForFuel();
					int C_Charge_IDCr = getChatgeIDCr();
					LineNo = 10;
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
							BigDecimal issueqty = (BigDecimal) (internaluse_ProductLine.get(1));
							int m_AttributeSetInstance_ID = (int) (internaluse_ProductLine.get(2));
							MProduct Crproduct = new MProduct(Env.getCtx(), Prduct_ID, null);
							if (m_AttributeSetInstance_ID == -1) { // For creak Egg Physical Inventory
								
								m_AttributeSetInstance_ID = createAttributeset(Crproduct, Crproduct.getAttributeSet(),
										prev_attr_ID, DateTrx, day1, get_TrxName());
								mInventoryLine.setC_Charge_ID(C_Charge_IDCr);
								Vector<Object> line = new Vector<Object>();
								line.add(Prduct_ID);
								line.add(issueqty.negate());
								line.add(m_AttributeSetInstance_ID);
								productMoveData.add(line);
							} else {
								if(Crproduct.getValue().compareTo("99114")==0) {
									mInventoryLine.setC_Charge_ID(C_Charge_ID_ForFuel);
								}
								else {
									mInventoryLine.setC_Charge_ID(C_Charge_ID);
								}
							}
							
							mInventoryLine.setM_AttributeSetInstance_ID(m_AttributeSetInstance_ID);
							mInventoryLine.setQtyInternalUse(issueqty);
							mInventoryLine.setLine(LineNo);
							mInventoryLine.setM_Locator_ID(M_Locator_ID);
							mInventoryLine.setAD_Org_ID(AD_Org_ID);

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
							}

							if (!isSave_mInventoryLine) {
								isCommit = false;
								info = info + "\n<font color=red size=3>Error : Internaluse :"
										+ mInventory.getDocumentNo() + "(Line Not Saved) Not Completed.\n" + ""
										+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
										+ "\n Please Contact System Admin\n";
							}
						}
					}
					if (mInventory_ID > 0 && isCommit) {
						mInventory.setDocAction(mInventory.DOCACTION_Complete);
						// isProcessed=false;
						boolean isProcessed = mInventory.processIt(mInventory.DOCACTION_Complete);
						if (!isProcessed) {
							isCommit = false;
							info = mInventory.getProcessMsg() + "Not completed Internal Use Document No:" + mInventory.getDocumentNo();
							// SessionManager.getAppDesktop().closeActiveWindow();
						}
						boolean isSaved = mInventory.save();
						if (!isSaved) {
							isCommit = false;
							info = info + "Not saved Internal Use Document No:" + mInventory.getDocumentNo();
							// SessionManager.getAppDesktop().closeActiveWindow();
						}
					} else {
						isCommit = false;
						info = info + "Error";
					}

				}
				MMovement mMovement = null;
				boolean isMovementCreated = false;
				int M_Movement_ID = 0;
				if (productMoveData.size() > 0 && isCommit) {
					mMovement = new MMovement(Env.getCtx(), 0, get_TrxName());
					description = "Movement-" + now + "|" + description;
					mMovement.setDescription(description);
					int C_DocType_ID = 1000022;// Material Movement
					mMovement.setMovementDate(DateTrx);
					mMovement.setC_DocType_ID(C_DocType_ID);
					mMovement.setApprovalAmt(Env.ZERO);
					mMovement.setAD_Org_ID(AD_Org_ID);
					boolean isSavemMovement = mMovement.save();
					if (!isSavemMovement) {
						isCommit = false;
						info = info + "<br><font color=red>Error: Movement not saved</font>";
					} else {
						// 01 Sep 09
						M_Movement_ID = mMovement.get_ID();
						info = info + "<br>[MovementRef:" + mMovement.getDocumentNo() + "] \n";
						isMovementCreated = true;
					}
				}
				int mMovementLine_LineNo = 10;
				if (productMoveData.size() > 0 && isCommit) {
					for (int i = 0; i < productMoveData.size() && isCommit; i++) {
						Vector internaluse_ProductLine = (Vector) productMoveData.get(i);
						int M_Product_ID = (int) (internaluse_ProductLine.get(0));
						int M_AttributeSetInstance_ID = (int) (internaluse_ProductLine.get(2));
						BigDecimal MovementQty = (BigDecimal) (internaluse_ProductLine.get(1));

						MMovementLine mMovementLine = null;
						if (MovementQty.compareTo(Env.ZERO) == 1 && isCommit) {
							mMovementLine = new MMovementLine(mMovement);
							mMovementLine.setM_Product_ID(M_Product_ID);
							mMovementLine.setM_Locator_ID(M_Locator_ID);
							mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							mMovementLine.setM_LocatorTo_ID(eggLocator_id);
							mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstance_ID);
							mMovementLine.setMovementQty(MovementQty);
							mMovementLine.setAD_Org_ID(AD_Org_ID);
							mMovementLine.setTargetQty(Env.ZERO);
							mMovementLine.setConfirmedQty(Env.ZERO);
							mMovementLine.setLine(mMovementLine_LineNo);
							boolean isSavemMovementLine = mMovementLine.save();
							if (!isSavemMovementLine) {
								isCommit = false;
								info = info + "<br><font color=red>Error: MovementLine not saved</font>";
							}
							else {
								mMovementLine_LineNo=mMovementLine_LineNo+10;
							}
						}

					}
				}
				if(mMovement !=null && isCommit)
				{	
					if(isMovementCreated)
					{	
						String status = mMovement.completeIt();
						mMovement.setDocStatus(status);
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							isCommit=false;
							info=info+"<br><font color=red>Error: Movement not saved</font>";
						}
						isSave=true;
					}
					else
					{
						isCommit=false;
						info=info+"<br><font color=red>Error: Movement not saved</font>";
						isSave=false;
					}
					if(isCommit && (mMovement.isProcessed() && mMovement.getDocStatus().equals(mMovement.DOCSTATUS_Completed))) {
						
					}
					else {
						isCommit=false;
						info=info+"<br><font color=red>Error: Movement not saved</font>";
						isSave=false;
					}
				}

				if (isCommit == true) {
					trx.commit();
					isSave = true;

					// info=info+"Order: "+PP_Order.getDocumentNo()+"<br>";
					FDialog.info(m_WindowNo, form, "MFG Saved.<br>" + info);

					if (trx != null) {
						trx.close();
						set_TrxName(null);
					}
				} else {
					isCommit = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep " + e1.getMessage());
					}
					String lastError = CLogger.retrieveErrorString("");
					String retMsg = lastError + info
							+ "<br><font color=red><br>Error: Production not saved . Please try again.</font>";
					FDialog.error(m_WindowNo, "Error", "" + retMsg);
				}
			} else {
				System.out.println("Error :Transaction " + trx.getTrxName() + " is unable to Active.Please try again.");
				info = info + "<font color=red>Error :Transaction: " + trx.getTrxName()
						+ " is unable to Active.Please try again.</font>";
				FDialog.error(m_WindowNo, "Error", info);
				isSave = false;
			}
		} catch (Exception ex) {
			System.out.println("production order exception " + ex.getMessage());
			info = info + "<font color=red> Error : Production Not Saved.Plese Give entry Again.</font>"
					+ ex.getMessage();
			FDialog.error(m_WindowNo, "Error", ex + "<br> " + info);
			isSave = false;
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
		} finally {
			if (trx != null)
				trx.close();
		}
	}

	private boolean updateLastProductionDate(int M_Locator_ID, String flock, Timestamp date) {
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		int T_LastProductionDate_ID = 0;

		sql.append(" select T_LastProductionDate_ID from T_LastProductionDate " + " where m_locator_id = "
				+ M_Locator_ID + " and flock = '" + flock + "'");
		Boolean conf = false;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				T_LastProductionDate_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			isSave = false;
			isCommit = false;
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if (T_LastProductionDate_ID > 1) {
			X_T_LastProductionDate pdata = new X_T_LastProductionDate(Env.getCtx(), T_LastProductionDate_ID,
					get_TrxName());
			pdata.setLastProductionDate(date);
			if (!pdata.save()) {
				isSave = false;
				isCommit = false;
			}
		} else {
			X_T_LastProductionDate pdata = new X_T_LastProductionDate(Env.getCtx(), 0, get_TrxName());
			pdata.setLastProductionDate(date);
			pdata.setM_Locator_ID(M_Locator_ID);
			pdata.setFlock(flock);
			if (!pdata.save()) {
				isSave = false;
				isCommit = false;
			}
		}
		if (!isCommit) {
			info = "<font color=red> Error : Last Production Date Not Saved.Plese Give entry Again.</font>";
		}
		return isCommit;
	}

	private int getChargeID(String name) {

		int c_chrage_id = 0;

		String sql = "select c_charge_id from c_charge where name ='" + name + "'";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				c_chrage_id = rs.getInt(1);
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return c_chrage_id;
	}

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

	/****************
	 * create New Manufacturing order
	 * 
	 * @param crt
	 * @param DateTrx
	 * @param m_attributesetinstance_id
	 ***************/

	private int createMO(int M_Product_ID, BigDecimal Order_Qty, CreatePPOrderIssueAndReceipt crt, Timestamp DateTrx,
			int m_attributesetinstance_id, String trx, int M_Locator_ID) {
		boolean isCommit = true;
		String info = "";
		int PP_Order_ID = 0;
		int S_Resource_ID = 0;

		if (S_Resource_ID == 0)
			S_Resource_ID = get_S_Resource_ID1(M_Product_ID, trx);

		MProduct product = new MProduct(Env.getCtx(), M_Product_ID, trx);
		if (product.isVerified() == false) {
			isCommit = false;
			info = "Product BOM Configuration not verified. Please verify the product first <br>Product ("
					+ product.getValue() + ") " + product.getName() + "";
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		MPPProductPlanning m_product_planning = null;
		m_product_planning = MPPProductPlanning.find(Env.getCtx(), 0, 0, S_Resource_ID, product.getM_Product_ID(), trx);

		if (m_product_planning == null) {
			isCommit = false;
			info = "MRP Error while Checking For <br>Product (" + product.getValue() + ") " + product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (m_product_planning == null) {
			isCommit = false;
			info = " Product Planning Not Found For <br>Product (" + product.getValue() + ") " + product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		//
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
		MWorkflow wf = new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(), trx);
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

		if (m_product_planning.getS_Resource_ID() <= 0) {
			info = " Product Planning getS_Resource_ID Not Found For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			isCommit = false;
			return 0;
		}
		if (m_product_planning.getOrder_Policy() == null) {
			info = " Product Planning Order_Policy Not Fond For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			isCommit = false;
			return 0;
		}
		if (!m_product_planning.getOrder_Policy().equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity)) {
			info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product (" + product.getValue()
					+ ") " + product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			isCommit = false;
			return 0;
		}
		if (Order_Qty.compareTo(Env.ZERO) != 1) {
			info = " Product Planning OrderQty Should be Grater than Zero" + "For <br>Product (" + product.getValue()
					+ ") " + product.getName();
			FDialog.error(m_WindowNo, "Error", info);
			isCommit = false;
			return 0;
		}

		PP_Order_ID = crt.create_PPOrder_Bird(trx, M_Product_ID, AD_Org_ID, ad_warehouse_id, M_Locator_ID,
				S_Resource_ID, Order_Qty, DateTrx, m_attributesetinstance_id);

		return PP_Order_ID;

	}

	/**
	 * 
	 * @param xid-->          issue product
	 * @param attr-->         attribute
	 * 
	 * @param AD_Org_ID
	 * @param M_Locator_ID
	 * @param ad_warehouse_id
	 * @return
	 */

	private BigDecimal checkqnty(int xid, int attr, int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id) {

		BigDecimal qnty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		ArrayList data = new ArrayList();
		data.clear();
		sql = new StringBuffer("");
		int cnt = 0;

		sql.append(" select sum(coalesce(" + " qtyonhand ,0)) AS avlQty " + "from m_storageonhand "
				+ "where m_product_id = " + xid + " and m_locator_id = " + M_Locator_ID + " and ad_org_id = "
				+ AD_Org_ID + " and m_attributesetinstance_id= " + attr);

		// System.out.println("checkAvailQnty sql.toString()$$$$$$$$$$$$::" +
		// sql.toString());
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
			log.log(Level.SEVERE, sql.toString(), e);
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

	private int getProductIssue(int xid, int attr, int production_id) {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int productIssue = 0;
		String sql = " Select t_product_issue_id " + " from t_product_issue " + " where  ad_client_id=" + AD_Client_ID
				+ " and m_attributesetinstance_id =" + attr + " and isActive='Y' " + " and t_productiondata_id = "
				+ production_id + " and  m_product_id =" + xid;

		// System.out.println(" getProductIssue sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				productIssue = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return productIssue;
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
					&& (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)
					&& (m_selectionList.size() > 0)) {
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
		// delete the extra product

		if (deleteMap.containsKey(source)) {

			if (isSelectionSelected(source)) {
				Vector info = (Vector) deleteMap.get(source);

				int m_product_id = (Integer) info.get(0);
				int dbloc = (Integer) info.get(1);
				int ploc = m_productList.indexOf(m_product_id);
				String flock = (String) FLockList.get(ploc);

				String key = m_product_id + "-" + flock;

				ArrayList issuels = (ArrayList) EGG_IssueData.get(key);
				Vector line = (Vector) issuels.get(dbloc);

				try {
					FDialog.ask(m_WindowNo, form, " Do you want to Delete ?", new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {

							if (result) {
								int Product_Issue_id = Integer.valueOf(line.get(7) + "").intValue();
								if (Product_Issue_id > 0) {
									X_T_Product_Issue issue = new X_T_Product_Issue(Env.getCtx(), Product_Issue_id,
											get_TrxName());
									issue.setIsActive(false);
									if (!issue.save()) {
										FDialog.error(m_WindowNo, "Error", " product not deleted");
										return;
									}

								}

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
		}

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
	 * Get BOM Lines of PP Order
	 * 
	 * @param requery
	 * @return Order BOM Lines
	 */
	private MPPOrderBOMLine[] m_lines = null;

	public MPPOrderBOMLine[] getLines(int PP_Order_ID, String trxName) {

		String whereClause = MPPOrderBOMLine.COLUMNNAME_PP_Order_ID + "=?";
		List<MPPOrderBOMLine> list = new Query(Env.getCtx(), MPPOrderBOMLine.Table_Name, whereClause, trxName)
				.setParameters(new Object[] { PP_Order_ID }).setOrderBy(MPPOrderBOMLine.COLUMNNAME_Line).list();
		m_lines = list.toArray(new MPPOrderBOMLine[list.size()]);
		return m_lines;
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
		String sql = " select distinct( t.M_Locator_ID), l.value " + " from t_productiondata t "
				+ " join m_locator l on(l.m_locator_id=t.m_locator_id) " + " where  t.isProcessed ='N' "
				+ " and t.description = 'EggProductionDataEntry' " + " and l.M_Warehouse_ID=" + wareHouseId;
		// System.out.println("sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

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
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return id;
	}

	private int get_S_Resource_ID1(int prodid, String trx) {// () {
		int resource_id = 0;
		// String sql = "select s_resource_id from pp_product_planning where value
		// ='Bird Production Plant'";
		String sql = "select s_resource_id from pp_product_planning where m_product_id =" + prodid;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trx);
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

	/*
	 * public int getPrecision() {return MCurrency.getStdPrecision(Env.getCtx(),
	 * 322);//BDT}
	 */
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

	private int getInternalUseDocType() {
		int doctype_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT C_DocType_ID from C_DocType where docbasetype='MMI' and docsubtypeinv='IU' "
				+ " and ad_client_id =" + AD_Client_ID);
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

	public BigDecimal getCurrentcost(MProduct mp, String trxName) {
		//
		int M_CostElement_ID = DB.getSQLValue(trxName,
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ mp.getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			FDialog.error(m_WindowNo, form, "Error", "Cost Element 'Material' Not Found");
			throw new AdempiereException(Msg.getMsg(trxName, "Cost Element 'Material' Not Found"));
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

	// --------Ayesha
	private int createAttributeset(MProduct bproduct, MAttributeSet mAttributeSet1, int attributeOf_000_ID,
			Timestamp DateTrx, int day, String trxname) {

		MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(), attributeOf_000_ID,
				trxname);
		StringTokenizer st = new StringTokenizer(mAttributeSetInstance.getDescription(), "_");
		int count = 0;
		// flock number of 000
		String flock = "";
		while (st.hasMoreTokens()) {
			if (count == 0) {
				flock = st.nextToken();
				count++;
				break;
			}
		}

		MAttributeSet mAttributeSet = bproduct.getAttributeSet();
		MAttributeInstance mAttributeInstance = null;
		int M_AttributeSetInstance_ID = 0;
		MAttributeSetInstance new_mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
				M_AttributeSetInstance_ID, trxname);
		boolean m_changed = false;

		String desc = flock;

		if (M_AttributeSetInstance_ID == 0 && mAttributeSet != null) {

			if (mAttributeSet.isGuaranteeDate()) {
				desc = desc + "_" + day + "_" + DateTrx.toString().substring(0, 11);

				MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0, trxname);
				mAttributeSetInstance1.setAD_Org_ID(AD_Org_ID);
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

	public static Vector asiList(int M_AttributeSet_ID, int MAttributeSetInstanceID, String trxName) {
		Vector v = null;
		Vector v1 = null;
		String desc = "";
		ArrayList vList = new ArrayList();
		String sql = "" + "SELECT "
				+ " mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber "
				// ,mau.M_Attribute_ID,mau.SeqNo
				+ " 	FROM  " + " 	m_attributeinstance  mai " + " 	,M_AttributeUse mau " + " 	WHERE "
				+ "     m_attributesetinstance_id=" + MAttributeSetInstanceID + "" + " 	and "
				+ "    mau.M_AttributeSet_ID=" + M_AttributeSet_ID + " "
				+ " 	and mai.m_attribute_id=mau.m_attribute_id " + " 	ORDER BY mau.SeqNo";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			int index = 0;
			while (rs.next()) {
				String m_attribute_id_str = rs.getString(1);
				String isActive = rs.getString(2);
				String m_attributevalue_id = rs.getString(3);
				String value = rs.getString(4);
				String value_number = rs.getString(5);
				if (value == null) {
					value = "0";
				}
				if (value != null && value.equals("null")) {
					value = "0";
				}
				v1 = new Vector();
				v1.add(0, "" + m_attribute_id_str);
				v1.add(1, "" + isActive);
				v1.add(2, "" + m_attributevalue_id);
				v1.add(3, "" + value);
				v1.add(4, "" + value_number);
				int m_attribute_id = Integer.parseInt(m_attribute_id_str);
				vList.add(index, v1);
				desc = desc + "_" + value;
			}

			if (desc.startsWith("_")) {
				desc = desc.substring(1);
			}

			v = new Vector();
			v.add(0, desc);
			v.add(1, vList);
		} catch (Exception e) {

		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return v;
	}
	/*
	 * Get M_attributevalue_id
	 * 
	 * 
	 */

	public int getM_attributevalue_id(int M_Attribute_ID, String val) {
		int m_attributevalue_id = 0;
		String sql = "SELECT m_attributevalue_id " + " FROM  m_attributevalue " + " WHERE M_Attribute_ID="
				+ M_Attribute_ID + "" + " AND value ='" + val + "' " + "";
		// System.out.println("sql::"+sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				m_attributevalue_id = rs.getInt(1);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return m_attributevalue_id;
	}

	boolean isCommit = true;

	private int createMO(int MO_Product_ID, BigDecimal Order_Qty, CreatePPOrderIssueAndReceipt crt, Timestamp DateTrx,
			int attributesetinstance_id, String trxName) {
		isCommit = true;
		info = "";
		int S_Resource_ID = 0;
		int PP_Order_ID = 0;

		if (S_Resource_ID == 0)
			S_Resource_ID = get_S_Resource_ID(MO_Product_ID);

		MProduct product = MProduct.get(Env.getCtx(), MO_Product_ID);
		if (product.isVerified() == false) {
			isCommit = false;
			info = "Product BOM Configuration not verified. Please verify the product first <br>Product ("
					+ product.getValue() + ") " + product.getName() + "";
			FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}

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

	private int getcharges() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int c_charge_id = 0;
		String sql = "select c_charge_id, name from c_charge where ad_client_id=" + AD_Client_ID
				+ " and name = 'Other Income - Others' " + "  order by name";
		System.out.println("sql: " + sql);

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				c_charge_id = rs.getInt(1);
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return c_charge_id;
	}
}
