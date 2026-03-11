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
import org.sysnova.webui.editor.WAddStatisticsDailyData;
import org.sysnova.webui.factory.DailyProductionApproval;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.sysnova.webui.editor.WAddFishIssueProductDailyData;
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
//import org.adempiere.webui.panel.ADTabpanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.sysnova.process.KFGProductionProcess;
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
import org.compiere.model.PO;
import org.compiere.model.POResultSet;
import org.sysnova.model.X_T_ProductionData;
import org.sysnova.model.X_T_ProductionDataFish;
import org.sysnova.model.X_T_ProductionDataFishIssue;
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
//import org.eevolution.model.MPPMRP;
//import org.eevolution.model.MPPOrder;
//import org.eevolution.model.MPPOrderBOMLine;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.eevolution.model.MPPProductPlanning;
import org.eevolution.model.X_PP_Product_Planning;
import org.libero.model.MPPOrder;
import org.libero.model.MPPOrderBOMLine;
import org.libero.model.MPPOrderCost;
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
 * @Ayeshavad
 * 
 * This WDailyProductionApproval is for Bird Daily ProductionData Approval Std Cost

 */

public class WFishEggProductionDataApproval extends DailyProductionApproval
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFishEggProductionDataApproval.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private HashMap<Integer, Vector> totalEggList = new HashMap<Integer, Vector>();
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
	private ArrayList<Integer> ProductionList = new ArrayList<Integer>();
	private ArrayList A_qtyList = new ArrayList();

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
	/** List of cracked EggQty */
	private ArrayList EntryDay = new ArrayList();
	private ArrayList<String> FlockList = new ArrayList<String>();
	private ArrayList<String> Day = new ArrayList<String>();
	private int Flock = 0;
	private ArrayList issueList = new ArrayList();
	private ArrayList StatButtonList = new ArrayList();
	/** List of iSaleqty */
	private ArrayList issueButtonList = new ArrayList();
	/** List of iSaleqty */
	private HashMap<Integer, ArrayList> MOIssueData = new HashMap<Integer, ArrayList>();
	private HashMap<Integer, Vector> MOData = new HashMap<Integer, Vector>();
	private HashMap<Integer, ArrayList> eggProduction = new HashMap<Integer, ArrayList>();
	private HashMap<Integer, ArrayList> issueOrder = new HashMap<Integer, ArrayList>();
	private ArrayList<String> ValueList = new ArrayList<String>();
	private String finishedProduct = "";
	private ArrayList<Integer> uniqueOrder = new ArrayList<Integer>();
	/** List of all data of MO */
	private ArrayList data = new ArrayList();
	/** List of all data of MO */
	// private ArrayList extraProductList = new ArrayList();
	/** List of all extraProduct */
	private ArrayList<Integer> orderList = new ArrayList<Integer>();
	private ArrayList Deletelist = new ArrayList();
	private ArrayList issueData = new ArrayList();
	private ArrayList issueData1 = new ArrayList();
	private ArrayList<Vector> IssueInfo = new ArrayList<Vector>();
	private ArrayList issueData2 = new ArrayList();
	private HashMap<Checkbox, Vector> statList = new HashMap<Checkbox, Vector>();
	private HashMap<Integer, ArrayList> orderIssueList = new HashMap<Integer, ArrayList>();
	private HashMap<Vector, BigDecimal> IssueTotalQty = new HashMap<Vector, BigDecimal>();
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
	Grid xtraproductLayout = new Grid();
	Rows xtraproductRows = xtraproductLayout.newRows();
	////////////////////////////////////////////////////////////////////////
	/** MWindow */
	private GridWindow m_mWindow = null;
	/** GridController */
	// private ADTabpanel m_gridController = null;
	/** MTab pointer */
	private GridTab m_mTab = null;
	// String trxName = "Initailize Flock";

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

	int produced_product = 0;
	BigDecimal produced_qty = Env.ZERO;
	int loc_produced = -1;

	HashMap statlistProduct = new HashMap();
	HashMap issuelistProduct = new HashMap();
	HashMap issueProductTotal = new HashMap();
	private int firstM_product_ID = 0;

	HashMap deleteMap = new HashMap();
	int AD_Client_ID = 0;

	HashMap issueMApList = new HashMap();

	private ArrayList saleQtyList = new ArrayList();
	/** List of all quantities */
	private ArrayList meatQtyList = new ArrayList();

	/** List of all quantities */
	// private ArrayList salePriceList = new ArrayList(); /** List of all quantities
	// */
	private ArrayList<Integer> MAttributesetinstanceList = new ArrayList<Integer>();

	private HashMap produceList = new HashMap();

	/////////////////////////////////////////////////////////////
	private Label batchnoLabel = new Label("Batch No");
	//private Textbox batchnofield = new Textbox();
	private Listbox batchnofield = new Listbox();
	//private int batchref_ID = 0;
	String batchno="";
	private ArrayList<Integer> locatorList = new ArrayList<Integer>();
	int existingPP_Order_ID=0;
	HashMap issuelistProduct_LocWise = new HashMap();
	private ArrayList<Integer> temporaryProductionID = new ArrayList<Integer>();

	//========================
	int existingTemp_ID=0;
	private ArrayList eggboxList = new ArrayList();
	private ArrayList<Integer> EGGIDList = new ArrayList<Integer>();
	HashMap producedproductList = new HashMap();
	private ArrayList issuelineList = new ArrayList();
	///////////////////////////

	public WFishEggProductionDataApproval() {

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
			AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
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

		if (FlockList != null)
			FlockList.clear();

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

		if (issueOrder != null)
			issueOrder.clear();

		if (eggProduction != null)
			eggProduction.clear();

		if (statList != null)
			statList.clear();

		if (MOData != null)
			MOData.clear();

		if (ValueList != null)
			ValueList.clear();

		if (issueOrder != null)
			issueOrder.clear();

		if (eggProduction != null)
			eggProduction.clear();

		if (totalEggList != null)
			totalEggList.clear();

		if (ProductionList != null)
			ProductionList.clear();

		if (IssueInfo != null)
			IssueInfo.clear();

		if (IssueTotalQty != null)
			IssueTotalQty.clear();

		if (orderIssueList != null)
			orderIssueList.clear();
		// xtaProdSubPanel.getChildren().clear();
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
		/*
		 * KeyNamePair[] locatorKeyNamePair = getLocators("0"); locatorField.setRows(1);
		 * locatorField.setMold("select");
		 * 
		 * for (int i = 0; i < locatorKeyNamePair.length; i++) {
		 * locatorField.appendItem(locatorKeyNamePair[i].getName(),
		 * locatorKeyNamePair[i]); }
		 * 
		 * row1.appendCellChild(locatorLabel, 1); locatorField.setWidth("200px");
		 * row1.appendCellChild(locatorField, 2);
		 * locatorField.addEventListener(Events.ON_SELECT, this);
		 */
		KeyNamePair[] batchNoKeyNamePair = getbatchNo(AD_Org_ID,M_Locator_ID,ad_warehouse_id);
		batchnofield.setRows(1);
		batchnofield.setMold("select");

		for (int i = 0; i < batchNoKeyNamePair.length; i++) {
			batchnofield.appendItem(batchNoKeyNamePair[i].getName(), batchNoKeyNamePair[i]);
		}
		row1.appendCellChild(batchnoLabel, 1);
		row1.appendCellChild(batchnofield, 2);
		ZKUpdateUtil.setHflex(batchnofield, "true");
		batchnofield.addEventListener(Events.ON_SELECT, this);
		/*
		 * row1 = rows.newRow(); row1.appendChild(dateLabel);
		 * row1.appendChild(dateField.getComponent());
		 */
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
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

		/*
		 * KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		 * locatorField.setRows(1); locatorField.setMold("select");
		 * locatorField.setName("selectionLicator");
		 * 
		 * for (int i = 0; i < locatorKeyNamePair.length; i++) {
		 * locatorField.appendItem(locatorKeyNamePair[i].getName(),
		 * locatorKeyNamePair[i]); }
		 * 
		 * if (locatorKeyNamePair != null && locatorKeyNamePair.length > 1) {
		 * locatorField.setSelectedIndex(0); } row1.appendCellChild(locatorLabel, 1);
		 * locatorField.setWidth("200px"); row1.appendCellChild(locatorField, 2);
		 * locatorField.addEventListener(Events.ON_SELECT, this);
		 */

		KeyNamePair[] batchNoKeyNamePair = getbatchNo(AD_Org_ID,M_Locator_ID,ad_warehouse_id);
		batchnofield.setRows(1);
		batchnofield.setMold("select");

		for (int i = 0; i < batchNoKeyNamePair.length; i++) {
			batchnofield.appendItem(batchNoKeyNamePair[i].getName(), batchNoKeyNamePair[i]);
		}
		row1.appendCellChild(batchnoLabel, 1);
		row1.appendCellChild(batchnofield, 2);
		ZKUpdateUtil.setHflex(batchnofield, "true");
		batchnofield.addEventListener(Events.ON_SELECT, this);
		
		/*
		 * row1 = rows.newRow(); row1.appendChild(dateLabel);
		 * row1.appendChild(dateField.getComponent());
		 */
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);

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

		/*
		 * KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		 * locatorField.setRows(1); locatorField.setMold("select");
		 * locatorField.setName("selectionLocator");
		 * 
		 * for (int i = 0; i < locatorKeyNamePair.length; i++) {
		 * locatorField.appendItem(locatorKeyNamePair[i].getName(),
		 * locatorKeyNamePair[i]); } row1.appendCellChild(locatorLabel, 1);
		 * locatorField.setWidth("200px"); row1.appendCellChild(locatorField, 2);
		 * locatorField.addEventListener(Events.ON_SELECT, this);
		 */
		
		KeyNamePair[] batchNoKeyNamePair = getbatchNo(AD_Org_ID,M_Locator_ID,ad_warehouse_id);
		batchnofield.setRows(1);
		batchnofield.setMold("select");

		for (int i = 0; i < batchNoKeyNamePair.length; i++) {
			batchnofield.appendItem(batchNoKeyNamePair[i].getName(), batchNoKeyNamePair[i]);
		}
		row1.appendCellChild(batchnoLabel, 1);
		row1.appendCellChild(batchnofield, 2);
		ZKUpdateUtil.setHflex(batchnofield, "true");
		batchnofield.addEventListener(Events.ON_SELECT, this);
		
		/*
		 * row1 = rows.newRow(); row1.appendChild(dateLabel);
		 * row1.appendChild(dateField.getComponent());
		 */
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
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
		m_productList1.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		FlockList.clear();
		finishedProduct = "";
		MOData.clear();
		data.clear();
		ValueList.clear();
		statList.clear();
		orderList.clear();
		AttributeidList.clear();
		uniqueOrder.clear();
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
		StatButtonList.clear();
		mortalityList.clear();
		issueButtonList.clear();
		Deletelist.clear();
		// extraProductList.clear();
		issueOrder.clear();
		eggProduction.clear();
		totalEggList.clear();
		issueData.clear();
		ProductionList.clear();
		IssueInfo.clear();
		IssueTotalQty.clear();
		orderIssueList.clear();

		statlistProduct.clear();
		issuelistProduct.clear();
		issueProductTotal.clear();
		deleteMap.clear();
		produceList.clear();
		// getFlock();

		saleQtyList.clear();
		meatQtyList.clear();
		MAttributesetinstanceList.clear();
		temporaryProductionID.clear();
		// salePriceList.clear();
		
		eggboxList.clear();
		EGGIDList.clear();
		issuelineList.clear();

		grpSelectProd.setWidth("98%");
		grpSelectProd.setHeight("38%");
		grpSelectProd.setStyle("position:absolute; overflow:auto");
	//	addXtraProductPanel(); // issue product
		form.appendChild(confirmPanel);
		confirmPanel.setStyle("boder: normal;position:absolute; top:80%;left: 80%; overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);

		Caption title = new Caption("Select");

		if (grpSelectProd != null) {
			grpSelectProd.getChildren().clear();
		}
		grpSelectProd.appendChild(title);

		//if (M_Locator_ID > 0 && ad_warehouse_id > 0 && AD_Org_ID > 0) {
		if (ad_warehouse_id > 0 && AD_Org_ID > 0) {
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
		xtaProdMainPanel.setStyle(" font-style:oblique;position:absolute; top:52%; bottom: 0.1%;overflow:auto;");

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
	int print = 0, cnt = 0;

	private void reloadproduct() {

		ExtraProduct = ExtraProduct + "<tr BGCOLOR='#87AFC7' >" 
		+ "<td><font size=2>" + "<b>Locator </b></font></td>"
		+ "<td><font size=2>" + "<b>Fish </b></font></td>"
				+ "<td><font size=2>Issue Product</font></td>"
				+ "<td><center><font size=2>Issue Qty</font><center></td>" + "</tr>";

		xtraproductRow = xtraproductRows.newRow();
		xtraproductRow.setStyle("background-color:  #b3e5fc ;font-weight:bold");
		xtraproductRow.appendCellChild(new Label("Locator"), 2);
		xtraproductRow.appendCellChild(new Label("Fish"), 2);
		xtraproductRow.appendCellChild(new Label("Issue Product"), 4);
		xtraproductRow.appendCellChild(new Label("Issue Qty"), 1);
		// xtraproductRow.appendCellChild( new Label("Batch No. and Expire Data"),2);
		xtraproductRow.appendCellChild(new Label("Delete"), 1);
		issueProductTotal.clear();

		Set entries = issuelistProduct.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			/*
			 * String key = (String) entry.getKey();
			 * 
			 * String pID = key.split("_")[0];
			 * 
			 * int main_product_ID = Integer.valueOf(pID); MProduct Pproduct = new
			 * MProduct(Env.getCtx(), main_product_ID, null); // header
			 * 
			 * boolean isshown = false;
			 */

			ArrayList issueproductList = (ArrayList) entry.getValue();
			for (int m = 0; m < issueproductList.size(); m++) {

				xtraproductRow = xtraproductRows.newRow();
				xtraproductRow.setStyle("font-weight:bold");

				Vector productLine = (Vector) issueproductList.get(m);
				
				int fid = Integer.valueOf(productLine.get(0) + "").intValue();
				MProduct fproduct = new MProduct(Env.getCtx(), fid, null); // issue

				int xid = Integer.valueOf(productLine.get(1) + "").intValue();
				BigDecimal qty = (BigDecimal) productLine.get(2);
				// String attribute= productLine.get(3)+"";
				MProduct product = new MProduct(Env.getCtx(), xid, null); // issue
				Checkbox cb = (Checkbox) productLine.get(5);
				
				int loc_ID = Integer.valueOf(productLine.get(8) + "").intValue();
				MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);

				if (issueProductTotal.containsKey(xid)) {
					BigDecimal qtypre = (BigDecimal) issueProductTotal.get(xid);
					qtypre = qtypre.add(qty);
					issueProductTotal.put(xid, qtypre);
				} else {
					issueProductTotal.put(xid, qty);
				}

				Label MP = new Label(loc.getValue());
				MP.setStyle("color: #1b4f72 ;font-weight:bold");
				xtraproductRow.appendCellChild(MP, 2);
				
				MP = new Label(fproduct.getValue() + "_" + fproduct.getName());
				MP.setStyle("color: #1b4f72 ;font-weight:bold");
				xtraproductRow.appendCellChild(MP, 2);

				xtraproductRow.appendCellChild(new Label(product.getValue() + "_" + product.getName()), 4); // extra
																											// product
				xtraproductRow.appendCellChild(new Label(qty + ""), 1); // extra qnty
				cb.setSelected(false);
				cb.setEnabled(true);
				cb.addActionListener(this);
				xtraproductRow.appendCellChild(cb, 1);

				Vector infolist = new Vector();
				infolist.add(existingPP_Order_ID);
				infolist.add(m);
				infolist.add(loc_ID);
				deleteMap.put(cb, infolist);
				
				ExtraProduct = ExtraProduct + "<tr>"
				+ "<td><font size=-1>" + loc.getValue() + "</font></td>"
						+ "<td><font size=-1>" + fproduct.getValue() + "_" + fproduct.getName() + "</font></td>"
						+ "<td><font size=-1>" + product.getValue() + "_" + product.getName() + "</font></td>"
						+ "<td><center><font size=-1>" + qty + "</font><center></td>" + "</tr>";
				
			}
		}
	}

	/*
	 * 
	 * 
	 * 
	 * Deletelist.clear(); issueList.clear();
	 * 
	 * for (int m = 0; m < extraProductList.size(); m++) { Deletelist.add(""); }
	 * xtraproductRow = xtraproductRows.newRow();
	 * xtraproductRow.setStyle("background-color:  #b3e5fc ;font-weight:bold");
	 * xtraproductRow.appendCellChild(new Label("Day"),1);
	 * xtraproductRow.appendCellChild(new Label("Product"),1);
	 * xtraproductRow.appendCellChild(new Label("Issue Product"),2);
	 * xtraproductRow.appendCellChild(new Label("Issue Qty"),1);
	 * xtraproductRow.appendCellChild(new Label("Batch No. and Expire Data"),2);
	 * xtraproductRow.appendCellChild(new Label("Delete"),1);
	 * 
	 * ExtraProduct = ExtraProduct + "<tr BGCOLOR='#87AFC7' >" + "<td><font size=2>"
	 * + "<b>Day </b></font></td>" + "<td><font size=2>" +
	 * "<b>Product </b></font></td>" + "<td><font size=2>Issue Product</font></td>"
	 * + "<td><font size=2>Issue Qty</font></td>" +
	 * "<td><font size=2>Batch No. and Expire Data</font></td>" + "</tr>";
	 * 
	 * IssueTotalQty.clear(); for (int l = 0; l < Day.size(); l++) { BigDecimal day1
	 * = new BigDecimal(Day.get(l)); cnt = 1; // productprint=1;
	 * Collections.sort(m_productList1); for (int k = 0; k < m_productList1.size();
	 * k++) { print = 1; int m_product =
	 * Integer.valueOf(m_productList1.get(k).toString()); loadAll(m_product, day1);
	 * } } }
	 * 
	 * /**************************************************************************
	 * load issue product as Extra product.
	 * 
	 * 
	 * private void loadAll(int m_product, BigDecimal day) {
	 * 
	 * for (int m = 0; m < extraProductList.size(); m++) { Vector productLine =
	 * (Vector) extraProductList.get(m); int finshedproduct_id =
	 * Integer.valueOf(productLine.get(0) + "").intValue(); BigDecimal day2 = new
	 * BigDecimal(productLine.get(5).toString()); String val= productLine.get(7)+"";
	 * 
	 * if (finshedproduct_id == m_product && (day.compareTo(day2) == 0)) { //
	 * MProduct Pproduct = new MProduct(Env.getCtx(), finshedproduct_id, null); //
	 * header int issueproduct_id = Integer.valueOf(productLine.get(1) +
	 * "").intValue(); BigDecimal qty = (BigDecimal) productLine.get(2); String
	 * attributevalue = productLine.get(3).toString(); MProduct finished_product =
	 * new MProduct(Env.getCtx(), finshedproduct_id, null); // issue MProduct
	 * issue_product = new MProduct(Env.getCtx(), issueproduct_id, null); // issue
	 * String finshedproduct_value = productLine.get(7)+""; xtraproductRow =
	 * xtraproductRows.newRow(); xtraproductRow.setStyle("font-weight:bold");
	 * 
	 * Vector infof = new Vector(); infof.add(issueproduct_id);
	 * infof.add(Integer.valueOf(productLine.get(4) + "").intValue());
	 * infof.add(Integer.valueOf(productLine.get(6) + "").intValue());
	 * 
	 * //======== feed not mandatory boolean mandatory =
	 * checkCategory(issue_product.getM_Product_Category_ID());
	 * 
	 * if(!IssueInfo.contains(infof)) { IssueInfo.add(infof); } /*
	 * if(!IssueTotalQty.containsKey(infof)) { IssueTotalQty.put(infof,Env.ZERO); }
	 * //block ExtraProduct = ExtraProduct + "<tr>";
	 * 
	 * if (cnt == 1) { Label d = new Label(day.toString());
	 * d.setStyle("font-weight:bold"); xtraproductRow.appendCellChild(d,1); cnt = 0;
	 * ExtraProduct = ExtraProduct + "<td><font size=-1>" + day + "</font></td>"; }
	 * else { xtraproductRow.appendCellChild(new Label(""),1); ExtraProduct =
	 * ExtraProduct + "<td><font size=-1></font></td>"; } if (print == 1) {
	 * 
	 * ///int day1= day.intValue(); //String str = String.format("%03d", day1); //
	 * 009 //String pvalue= finished_product.getValue().substring(0,
	 * finished_product.getValue().length()-3);// value Label MP = new Label(val);
	 * MP.setStyle("color: #1b4f72 ;font-weight:bold");
	 * xtraproductRow.appendCellChild(MP,1); print = 0; ExtraProduct = ExtraProduct
	 * + "<td><font size=-1>" + val + "</font></td>"; } else {
	 * xtraproductRow.appendCellChild(new Label(""),1); ExtraProduct = ExtraProduct
	 * + "<td><font size=-1></font></td>"; } xtraproductRow.appendCellChild(new
	 * Label(String.valueOf(issue_product.getValue()) + "_" +
	 * issue_product.getName()),2); // extra xtraproductRow.appendCellChild(new
	 * Label(qty.toString()),1); // extra qnty if (attributevalue.length() > 0) {
	 * xtraproductRow.appendCellChild(new Label(attributevalue),2); } else {
	 * xtraproductRow.appendCellChild(new Label(""),2); } ExtraProduct =
	 * ExtraProduct + "<td><font size=-1>" + issue_product.getValue() + "_" +
	 * issue_product.getName() + "</font></td>" + "<td><font size=-1>" + qty +
	 * "</font></td>" + "<td><font size=-1>" + attributevalue + "</font></td>" +
	 * "</tr>";
	 * 
	 * Checkbox cb = new Checkbox(); cb.setSelected(false); cb.setEnabled(true);
	 * cb.addActionListener(this); xtraproductRow.appendCellChild(cb,1);
	 * Deletelist.set(m, cb); } } }
	 */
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
		productListPanel.setStyle("height:180px; width:100%; right:0.5%; overflow:auto");
		productListPanel.appendChild(productLayout);
		grpSelectProd.appendChild(productListPanel);
		data.clear();
		statList.clear();
		ProductionList.clear();
		AttributeidList.clear();
		locatorList.clear();
		
		executeQuery(m_Locator_ID, ad_warehouse_id, ad_Org_ID);

		if (data != null && data.size() > 0) {
			productRow = productRows.newRow();
			productRow.setStyle(
					"background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label lbl = new Label("Select");
			lbl.setStyle("font-weight:bold");
			//productRow.appendCellChild(lbl, 1);

			Label lbldate = new Label("Production Date");
			lbldate.setStyle("font-weight:bold");
		//	productRow.appendCellChild(lbldate, 2);

			Label lblday = new Label("Week-Day");
			lblday.setStyle("font-weight:bold");
			// productRow.appendCellChild(lblday, 2);

			Label lfl = new Label("Flock");
			lfl.setStyle("font-weight:bold");
			// productRow.appendCellChild(lfl, 1);

			Label t =new Label("Locator");
			t.setStyle("font-weight:bold");
			productRow.appendCellChild(t,3);
			
			Label lblProduct = new Label("Fish Code");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 2);

			lblProduct = new Label("Fish Name");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct, 3);

			lfl = new Label("Batch");
			lfl.setStyle("font-weight:bold");
		//	productRow.appendCellChild(lfl, 2);

			Label lblAvailableQty = new Label("Fish Qty");
			lblAvailableQty.setStyle("font-weight:bold");
			productRow.appendCellChild(lblAvailableQty, 2);

			Label stat = new Label("Statistics");
			stat.setStyle("font-weight:bold");
			// productRow.appendCellChild(stat, 2);

			Label lblissue = new Label("Issue Product");
			lblissue.setStyle("font-weight:bold");
			// lblissue.setWidth("40px");
			productRow.appendCellChild(lblissue, 2);

			Label lblegg = new Label("Egg Qty");
			lblegg.setStyle("font-weight:bold");
			productRow.appendCellChild(lblegg, 2);

			Label lblMortality = new Label("Mortality (Fish) Qty");
			lblMortality.setStyle("font-weight:bold");
			productRow.appendCellChild(lblMortality, 2);

			// ======================
			lbl = new Label("Lame Bird Sale Qty (Total Pcs)");
			lbl.setStyle("font-weight:bold");
			// productRow.appendCellChild(lbl, 2);

			lbl = new Label("Lame Bird Sales In KG (Total Kg)");
			lbl.setStyle("font-weight:bold");
			// productRow.appendCellChild(lbl, 2);
			// ===============================

			production = "";

			for (int i = 0; i < data.size(); i++) {
				Vector productLine = (Vector) data.get(i);
				addDisplay(productLine, Env.ZERO);
			}
			
			// find issue product
			issuelistProduct.clear();
			issueProductTotal.clear();

			executeExtraQuery(m_Locator_ID, ad_warehouse_id, ad_Org_ID);
		}
		addXtraProductPanel(); // issue product
	}

	private BigDecimal executeQuantityQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID, int orderID,
			int production_id, String flock, int prod_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal Qty = Env.ZERO;

		String sql = "	select COALESCE(issue.qty,0),COALESCE(t.mortalityqty,0) " + "	from pp_order p "
				+ "	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
				+ "	join t_product_issue issue on(issue.t_productiondata_id=t.t_productiondata_id) "
				+ "	where p.m_warehouse_id =" + ad_warehouse_id + "	and p.ad_client_id=" + AD_Client_ID
				+ " and p.AD_Org_ID= " + ad_Org_ID + "	and p.m_locator_id=" + m_Locator_ID
				+ " and t.description='FlockInitialization' " + "	and p.pp_order_id= " + orderID
				+ "	and t.isprocessed='N' and t.flock ='" + flock + "' and t.m_product_id = " + prod_id
				+ " 	and issue.description = 'FlockInitialization'";

		// System.out.println("sql"+sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Qty = rs.getBigDecimal(1).subtract(rs.getBigDecimal(2));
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
		String sql2 = " select COALESCE(sum(mortalityqty),0), COALESCE(sum(saleqty),0), COALESCE(sum(movementqty),0) "
				+ "	from pp_order p " + "	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
				+ "	where p.m_warehouse_id =" + ad_warehouse_id + "	and p.ad_client_id=" + AD_Client_ID
				+ " and p.AD_Org_ID= " + ad_Org_ID + "	and p.m_locator_id= " + m_Locator_ID + "	and p.pp_order_id="
				+ orderID + "  and t.isprocessed='Y' " + "  and t.description != 'FlockInitialization' "
				+ "  and t.flock ='" + flock + "' and t.m_product_id = " + prod_id;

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

	// find issue product
	private void executeExtraQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID) {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		try {
			if(tempproductionID.length()<2) {
				return ;
			}
		} catch (Exception e) {
			return ;
		}
		String sql = "select pi.Reference_M_Product_ID as MO, pi.m_product_id as issue ,pi.m_attributesetinstance_id as issue_m_attributesetinstance_id,"
				+ " pi.consumedQty as issueQty, 0,t.m_product_id, m.value as MO_Value , pi.t_productiondatafish_ID "
				+ " , t.batch ,pi.t_productiondatafishissue_ID  , t.m_attributesetinstance_id "
				+ ", pi.M_locator_ID, pi.datetrx" 
				+ " from t_productiondatafishissue pi "
				+ " join t_productiondatafish t on ( pi.t_productiondatafish_ID = t.t_productiondatafish_ID ) "
				+ " join m_product m on   ( t.m_product_id= m.m_product_id) " 
				+ "  where  pi.isActive='Y' "
				+ " and   pi.t_productiondatafish_ID in ( " + tempproductionID + " ) " + " and t.Processed='N' "
				+ " and pi.Processed='N' and pi.name like 'FishEggProductionDataEntryIssue' "
				// +" p.m_warehouse_id =" + ad_warehouse_id // +" and p.docstatus ='CO' " +
				+ " and t.ad_client_id= " + AD_Client_ID 
				//+ " and t.AD_Org_ID= " + ad_Org_ID 
			//	+ " and t.m_locator_id= " + m_Locator_ID 
				+ " order by  t.m_product_id ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1)); // finished
				line.add(rs.getInt(2)); // issue
				line.add(rs.getBigDecimal(4)); // qty
				MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(ctx, (rs.getInt(3)), null);
				line.add(mAttributeSetInstance.getDescription()); // m_attribute description
				line.add(rs.getInt(3)); // m_attribute
				Checkbox dl = new Checkbox();
				line.add(dl);
				line.add(rs.getInt(8));// prodution_ID
				line.add(rs.getInt(10));// issue_ID
				line.add(rs.getInt(12));// loc_ID
				// extraProductList.add(line);

				
				// ===================================
				//String key = rs.getInt(1) + "_" + rs.getInt(11);
				String key = "" +existingPP_Order_ID;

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
				dateField.setValue(rs.getTimestamp(13));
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

	private void addDisplay(Vector productLine, BigDecimal Available_BirdQty) {
		/*
		 * String Cat = ""; Timestamp date = (Timestamp) productLine.get(1); //
		 * Timestamp nxtdate = (Timestamp)productLine.get(15); Timestamp previousdate =
		 * (Timestamp) productLine.get(20); // nxtdateList.add(nxtdate);
		 * dateField.setValue(date);// period check int prod_id =
		 * Integer.valueOf(productLine.get(2) + "").intValue(); // BigDecimal
		 * Available_BirdQty = (BigDecimal) productLine.get(3); int d =
		 * Integer.valueOf(productLine.get(21) + "").intValue(); // day BigDecimal
		 * mortalityQty = (BigDecimal) productLine.get(12); String flock =
		 * productLine.get(13) + ""; int production_id =
		 * Integer.valueOf(productLine.get(5) + "").intValue(); BigDecimal sQty =
		 * (BigDecimal) productLine.get(17); BigDecimal mQty = (BigDecimal)
		 * productLine.get(18); BigDecimal sPrice = (BigDecimal) productLine.get(19);
		 * int m_attribtesetinstance_id = Integer.valueOf(productLine.get(14) +
		 * "").intValue();
		 */
		
		
		String Cat = "";
		int d = Integer.valueOf(productLine.get(6) + "").intValue();
		String flock = productLine.get(5) + "";
		// String value=productLine.get(6)+"";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		int M_Product_ID = pp.getKey();
		Available_BirdQty = (BigDecimal) productLine.get(3);
		int m_attribtesetinstance_id = 0;//Integer.valueOf(productLine.get(4) + "").intValue();
		
		int temp_ID = Integer.valueOf(productLine.get(7) + "").intValue();
		
		int loc_ID = Integer.valueOf(productLine.get(8) + "").intValue();
		MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);
		locatorList.add(loc_ID);
		temporaryProductionID.add(temp_ID);
		
		MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
		Cat = mproduct.getM_Product_Category().getName();
		
		BigDecimal eggQty = (BigDecimal) productLine.get(9);
		BigDecimal mortalityQty = (BigDecimal) productLine.get(10);
		
		int issueLine_ID = Integer.valueOf(productLine.get(11) + "").intValue();
		issuelineList.add(issueLine_ID);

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
		//productRow.appendCellChild(cb, 1); // select

		Label labelprod = new Label(loc.getValue());
		productRow.appendCellChild(labelprod, 3); // product
		

		labelprod = new Label(mproduct.getValue() + "");
		productRow.appendCellChild(labelprod, 2); // product_Bird

		labelprod = new Label(mproduct.getName() + "");
		productRow.appendCellChild(labelprod, 3); // product_Bird

		m_productList.add(M_Product_ID);
		
		//ValueList.add(productLine.get(16) + "");

		MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), m_attribtesetinstance_id, null);
		Label t = new Label("" + attr.getDescription());
	//	productRow.appendCellChild(t, 2); // product
		//productRow.appendCellChild(labelfl, 2); // flock

		Label m_qty = new Label();
		if(temp_ID >0) {
			X_T_ProductionDataFish Production = new X_T_ProductionDataFish(Env.getCtx(), temp_ID, get_TrxName());
			if(Production.getPP_Order_ID() > 0) {
				Available_BirdQty = getConsumeQty(Production.getPP_Order_ID(),M_Product_ID,tempproductionID, loc_ID);
			}
		}	
		m_qty.setValue(Available_BirdQty + "");
		productRow.appendCellChild(m_qty, 2); // available qty
		// m_qty.setReadonly(true);
		m_qtyList.add(m_qty);

		Button addButton = new Button("View");
		addButton.setImage(ThemeManager.getThemeResource("images/New16.png"));
		addButton.setStyle("color: #1b4f72 ;font-weight:bold");
		addButton.setWidth("100px");
		addButton.setTooltiptext("Add the extra products that is needed for the production for this line.");
		// addButton.setEnabled(false);
		// productRow.appendCellChild(addButton, 2);
		addButton.addActionListener(this);
		StatButtonList.add(addButton);

		Button addp = new Button("Issue");
		addp.setWidth("90px");
		addp.setImage(ThemeManager.getThemeResource("images/Save16.png"));
		addp.setStyle("color: Green ;font-weight:bold");
		addp.setWidth("100px");
		// addp.setEnabled(false);
		productRow.appendCellChild(addp, 2);
		addp.addActionListener(this);
		issueButtonList.add(addp);
		
		Textbox eggBox = new Textbox();
		eggBox.setWidth("60px");
		// eggBox.setEnabled(false);
		eggBox.setValue("0");
		productRow.appendCellChild(eggBox, 2); // egg Qty
		// eggBox.setReadonly(true);
		eggboxList.add(eggBox);
		
		if(eggQty.compareTo(Env.ZERO) ==1 )
			eggBox.setValue(""+eggQty);
		
		if (isEggProduct(mproduct.getValue())) {						
		}else {
			 eggBox.setEnabled(false);
		}
		

		Textbox mortality = new Textbox();
		mortality.setWidth("60px");
		// mortality.setEnabled(false);
		mortality.setValue("0");
		productRow.appendCellChild(mortality, 2); // mortality
		// mortality.setReadonly(true);
		mortalityList.add(mortality);
		
		if(mortalityQty.compareTo(Env.ZERO) ==1 )
			mortality.setValue(""+mortalityQty);

	}

	/**
	 * Find data of MO
	 * 
	 * @param m_Locator_ID
	 * @param ad_warehouse_id
	 * @param ad_Org_ID
	 */
	private void executeQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID) {
		data.clear();
		tempproductionID="";
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = "SELECT" + " issue.M_Product_ID,  p.Value as pcode, p.Name as pname," + // 1.2.3
		" round( coalesce(sum(issue.ConsumedQty),0)+coalesce(sum(issue.movementqty),0)"
		+ "-coalesce(sum(issue.MortalityQty),0)  "
		+ ",0) AS avlQty , " + // 4
		" s.T_ProductionDataFish_ID , issue.m_locator_ID " //5, 6
		+ ", issue.EggQty, issue.MortalityQty , issue.t_productiondatafishissue_ID   " //7,8,9
		+" FROM T_ProductionDataFish s" 
		+ " join t_productiondatafishissue issue on(issue.T_ProductionDataFish_ID = s.T_ProductionDataFish_ID )"
		+ " INNER JOIN M_Product p ON (issue.M_Product_ID=p.M_Product_ID)"
		+ " WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " " 
	//	+ " AND s.M_Locator_ID=" + M_Locator_ID + " "
		+ " AND p.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "
		+ "			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category "
		// + " WHERE name IN( 'Bird','ParentBird') "
		+ "  WHERE name IN( 'Fish Parent' ,'Fish Commercial') " + "and ad_client_id = " + AD_Client_ID + "		"
		+ "	UNION " + "			SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
		+ "			FROM included_m_product_category pcr, m_product_category pc "
		+ "			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
		+ "		SELECT m_product_category_id " 
		+ "		FROM included_m_product_category))::numeric[]) "
		+ " AND s.AD_Client_ID=" + AD_Client_ID
	//	+" and s.description like 'FishDailyProductionEntry' "
		+ "  and s.Processed ='N' and s.isclosed='N' "
		+ " and s.batch = '"+batchno+"' "
		// + " and issue.processed='Y' "
		+ "and issue.isactive='Y' and issue.Processed ='N' and issue.name ='FishEggProductionDataEntry' "
		//+ " and issue.M_product_ID = s.M_Product_ID "
		+ " and s.PP_Order_ID > 0 " // and issue.processed='Y' and issue.isActive ='Y' "
		+ " group by s.batch, issue.M_locator_ID,issue.M_product_ID,p.Value ,p.Name,s.T_ProductionDataFish_ID "
		+ ", issue.EggQty, issue.MortalityQty,issue.t_productiondatafishissue_ID  "
		//+ " having coalesce(sum(issue.ConsumedQty),0)+coalesce(sum(issue.movementqty),0)"
		//+ "-coalesce(sum(issue.MortalityQty),0)  >0 "
		+ "";
		
		/*String sql = "select t.t_productiondata_id, to_char( t.t_date,'YYYY-MM-DD'), t.m_product_id,t.qty,t.day, "
				+ "	 t.t_productiondata_id,t.light_hours,t.bodyweight,t.water_consumption,t.maxtemp ,t.mintemp,t.uniformity, "
				+ "	 t.mortalityqty, t.flock ,t.m_attributesetinstance_id, to_char( t.t_date+1,'YYYY-MM-DD') as nxtdate ,prod.value "
				+ " ,t.SaleQty, t.ConvertedMeatQty,t.Price,to_char( t.t_date-1,'YYYY-MM-DD'),t.day-1,t.m_product000_id "
				+ ", t.ProducedProduct_ID, t.ConsumedQty " 
				+ "	 from  t_productiondatafish t "
				+ " join t_productiondatafishissue issue on(issue.t_productiondatafish_ID = t.t_productiondatafish_ID) "
				+ "	 join m_product prod on(issue.m_product_id= prod.m_product_id)  "
				+ "	 where t.ad_client_id= " + AD_Client_ID + "	 and t.AD_Org_ID= " + ad_Org_ID + " and t.m_locator_id= " + m_Locator_ID
				//+ "	 and t.description = 'FishDailyProductionEntry' "
				+ "and t.isProcessed='N' and t.isclosed='N' "
				// +" group by t.flock,t.day, t.m_product_id "
				+ "	 order by prod.value,t.flock  ";
		*/
		
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				
				
				String value = rs.getString(2);
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(""); // 2-attrib from //=================line2[attrib set from]
				line.add(rs.getBigDecimal(4)); // 3-Qty available
												// //================line3[available
												// qty]
				line.add(""); // =================line4[attrib set from id]
				line.add(""); // =================line5[Flock id] // 26 July 10
				line.add(0);
				line.add(rs.getInt(5)); // 7
				line.add(rs.getInt(6)); // 8
				
				line.add(rs.getBigDecimal(7)); //9 egg
				line.add(rs.getBigDecimal(8));	// 10 mortality
				line.add(rs.getInt(9)); // 11
				data.add(line);
				
				/*
				 * Vector<Object> line = new Vector<Object>(); line.add(rs.getInt(1)); //
				 * order_id 0 line.add(rs.getTimestamp(2)); // date 1 line.add(rs.getInt(3)); //
				 * m_prouct_id 2 line.add(rs.getBigDecimal(4));// qty 3
				 * line.add(rs.getInt(5));// day 4 line.add(rs.getBigDecimal(6));//
				 * t_productiondata_id 5 line.add(rs.getBigDecimal(7)); // light_hours 6
				 * line.add(rs.getBigDecimal(8));// bodyweight 7
				 * line.add(rs.getBigDecimal(9));// water_consumption 8
				 * line.add(rs.getBigDecimal(10));// maxtemp 9 line.add(rs.getBigDecimal(11));//
				 * mintemp 10 line.add(rs.getBigDecimal(12));// uniformity 11
				 * line.add(rs.getBigDecimal(13));// mortalityqty 12
				 * line.add(rs.getString(14));// flock 13 line.add(rs.getInt(15));//
				 * m_attributesetinstance_id 14 line.add(rs.getTimestamp(16));// nxtdate 15 //
				 * int value = Integer.valueOf(rs.getString(17)).intValue(); // String pvalue =
				 * rs.getString(17).substring(0, (rs.getString(17).length()) - // 3); // String
				 * str = String.format("%03d", rs.getInt(5)); // 009 line.add(rs.getString(17));
				 * // 16 value
				 * 
				 * line.add(rs.getBigDecimal(18));// sqty 17 line.add(rs.getBigDecimal(19));//
				 * mqty 18 line.add(rs.getBigDecimal(20));// price 19
				 * line.add(rs.getTimestamp(21)); // previousdate 1 line.add(rs.getInt(22));//
				 * previousday 4 line.add(rs.getInt(23)); // previousm_prouct_id 2
				 * line.add(rs.getInt(24)); // produced 2 line.add(rs.getBigDecimal(25));//
				 * consumeqty 18 data.add(line);
				 */
				
				if(tempproductionID != null && tempproductionID.length() > 1) {
					tempproductionID=tempproductionID+","+rs.getInt(5);
				}else {
					tempproductionID= tempproductionID+rs.getInt(5);
				}
				existingTemp_ID = rs.getInt(5);
				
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
				//createMainPanel();
				//addXtraProductPanel();
				
				KeyNamePair[] batchNoKeyNamePair = getbatchNo(AD_Org_ID,M_Locator_ID,ad_warehouse_id);
				batchnofield.removeAllItems();
				for (int i = 0; i < batchNoKeyNamePair.length; i++) {
					batchnofield.appendItem(batchNoKeyNamePair[i].getName(), batchNoKeyNamePair[i]);
				}
			}
		} 
		else if (source == batchnofield) {
			//batchref_ID=0;
			batchno="";
			existingPP_Order_ID=0;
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
			createMainPanel();
			enableOK();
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
				int m_product_id = m_productList.get(loc);
				/*
				 * int attr_ID = (Integer) AttributeidList.get(loc); String flock = (String)
				 * FlockList.get(loc);
				 */

				String key = ""+existingPP_Order_ID;
						//m_product_id + "_" + attr_ID; // flock wise product key
				int loc_ID = locatorList.get(loc);
				
				ArrayList list = new ArrayList();
				if (issuelistProduct.containsKey(key))
					list = (ArrayList) issuelistProduct.get(key);

				ArrayList allissuelist = new ArrayList(issuelistProduct.values());

				WAddFishIssueProductDailyData vad = new WAddFishIssueProductDailyData(m_WindowNo, list, AD_Org_ID,
						loc_ID, ad_warehouse_id, m_product_id, allissuelist, 0,"EGG");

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

	private void Void() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		/*
		 * String sql = "select t.t_productiondata_ID " + "	 from  t_productiondata t  "
		 * + "	 where t.ad_client_id= " + AD_Client_ID + "	 and t.AD_Org_ID= " +
		 * AD_Org_ID + " and t.m_locator_id= " + M_Locator_ID +
		 * "	 and t.description = 'FishDailyProductionEntry' and t.isProcessed='N'  "
		 * ;
		 */
		String sql = "select t.t_productiondatafish_ID "
				+ " from  t_productiondatafish t  " 
				+ "	 where t.ad_client_id= " + AD_Client_ID 
				+ "	 and t.AD_Org_ID= " + AD_Org_ID 
				+"  and t.t_productiondatafish_ID = "+existingTemp_ID
				//+ " and t.m_locator_id= " + M_Locator_ID
				//+ "	 and t.description = 'FishDailyProductionEntry' "
				+ "and t.Processed='N'  and t.isclosed='N' ";

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				
					DB.executeUpdateEx("DELETE t_productiondatafishissue WHERE "
							+ "t_productiondatafish_ID=" + rs.getInt(1)
							+" and Processed ='N' and name ='FishEggProductionDataEntry' "
							, null);
				
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	private void Void_ByMO() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "select t.t_productiondata_ID " + "	 from  t_productiondata t  " + "	 where t.ad_client_id= "
				+ AD_Client_ID + "	 and t.AD_Org_ID= " + AD_Org_ID + " and t.m_locator_id= " + M_Locator_ID
				+ "	 and t.description = 'FishDailyProductionEntry' and t.isProcessed='N'  ";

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

	boolean isMO =false;
	private void check() throws Exception {
		Timestamp DateTrx = (Timestamp) dateField.getValue();// null;
		boolean isOpen = isPeriodOpen();

		if (!isOpen) {
			FDialog.error(m_WindowNo, form, "Period is not opened yet,Can not continue(MCC).");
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
		issueOrder.clear();
		/// eggProduction.clear();
		// totalEggList.clear();

		confirmation = "<br><b><font size=2><center>Confirm Egg Entry<center></font></b>"
				+ "<center><font size=1.5><center>Egg Entry Draft Data</center></font></b></b>"
				+ "<table border='2'>" + "<tr BGCOLOR='#87AFC7'>" + "<td><font size=1>Product</font></td>"
				//+ "<td><font size=1>light hrs</font></td>" + "<td><font size=1>Wtr Cnsmp </font></td>"
				//+ "<td><font size=1>Max. Temp.t</font></td>" + "<td><font size=1>Min. Temp.</font></td>"
				//+ "<td><font size=1>Body Weight</font></td>" + "<td><font size=1>Uniformity</font></td>"
				+ "<td><font size=1>Available Fish Qty</font></td>"
				+ "<td><font size=1>Egg Qty</font></td>"
				+ "<td><font size=1>Mortality (Fish) Qty</font></td>"
				//+ "<td><font size=1>Lame Bird Sale Qty (Total Pcs)</font></td>"
				//+ "<td><font size=1>Lame Bird Sales In KG (Total Kg)</font></td>"
			//	+ "<td><font size=1>Next Day Bird Qty</font></td>"

				+ "</tr>";
		// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		boolean isextra = false;

		boolean isokay = false;

		IssueTotalQty.clear();
		IssueInfo.clear();
		orderIssueList.clear();

		issueMApList.clear();

		issueData.clear();
		produced_product = 0;
		produced_qty = Env.ZERO;

		int birdcount = 0;
		String Cat = "";
		BigDecimal TotalavlQty = Env.ZERO;
		BigDecimal TotalmortalityQty = Env.ZERO;
		BigDecimal TotalsaleQty = Env.ZERO;
		BigDecimal TotalmeatQty = Env.ZERO;
		BigDecimal TotalNextDay = Env.ZERO;

		boolean S_Exist = false;
		String confirmationFeed = " ";
		produceList.clear();
		
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
		MAcctSchema as = acctschemas[0];
		
		//isMO =false;		
		isMO = true;
		int producedproduct_ID=0;
		boolean isEggFound = false;
		producedproductList.clear();
		
		boolean isconsumeFound = false;
		
		for (int i = 0; i < m_selectionList.size(); i++) {
			birdcount = birdcount + 1;
			int loc = i;
			int prod_id = m_productList.get(loc);
			MProduct mproduct = new MProduct(Env.getCtx(), prod_id, null);
			
			Label m_qty = (Label) m_qtyList.get(i);
			BigDecimal sendqty = new BigDecimal(m_qty.getValue());

			TotalavlQty = TotalavlQty.add(sendqty);
			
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

					FDialog.error(m_WindowNo, form, "Error", "M_AttributeSet_ID setup Not Found For Product: "
							+ mproduct.getValue() + "-" + mproduct.getName() + " <br> Please contact with IT dept.");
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
			

			Textbox mortality = (Textbox) mortalityList.get(loc); 
			BigDecimal mortalityQty = new BigDecimal(mortality.getValue());
			
			if(mortalityQty == null) {
				mortalityQty= Env.ZERO;
			}
			
			if(mortalityQty.compareTo(sendqty) == 1) {
				FDialog.error(m_WindowNo, "Error: Moratlity Qty cannot be greater than available qty");
				isEntered=false;
				return;
			}
			
			Textbox eggBox = (Textbox) eggboxList.get(loc); 
			BigDecimal eggBoxQty = new BigDecimal(eggBox.getValue());
			
			if(eggBoxQty == null) {
				eggBoxQty= Env.ZERO;
			}
			
			int loc_ID = (Integer) locatorList.get(loc);
			MLocator loct = new MLocator(Env.getCtx(), loc_ID, null);
									
			producedproduct_ID=0;
			if( eggBoxQty.compareTo(Env.ZERO) == 1) {
				if (producedproduct_ID <= 0)
					producedproduct_ID = getBomEggProduct(prod_id);
				if(producedproduct_ID <= 0) {
					FDialog.error(m_WindowNo, "Error: No Egg Produced Product Exists");
					isEntered=false;
					return;
				}else {
					
					String mkey = producedproduct_ID+"_"+loc_ID;
					
					if(producedproductList.containsKey(mkey)) {
						BigDecimal existingEggQty = (BigDecimal)producedproductList.get(mkey);
						existingEggQty=existingEggQty.add(eggBoxQty);
					}else {
						producedproductList.put(mkey, eggBoxQty);
					}
				}
				isEggFound= true;
				
				MProduct product = new MProduct(Env.getCtx(), producedproduct_ID, null);
				if (product.get_ID() > 1) {
					String costingMethod = product.getCostingMethod(as);
					if (costingMethod == null) {

						FDialog.error(m_WindowNo, form, "Error",
								"No Costing Method For Product: " + product.getValue() + "-" + product.getName());
						isEntered = false;// 29 July 09
						return;
					}
					if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

						FDialog.error(m_WindowNo, form, "Error", "COSTINGMETHOD_StandardCosting Mandatory For Product: "
								+ product.getValue() + "-" + product.getName());
						isEntered = false;// 29 July 09
						return;
					}
					int M_AttributeSet_ID = product.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {

						FDialog.error(m_WindowNo, form, "Error", "M_AttributeSet_ID setup Not Found For Product: "
								+ product.getValue() + "-" + product.getName() + " <br> Please contact with IT dept.");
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
			
			EGGIDList.add(producedproduct_ID);
			
			// Rifat End
			Vector statInfo = new Vector();
			//String key = prod_id + "_" + attribute_ID; // flock wise product key
			String key = ""+existingPP_Order_ID; // flock wise product key

			
			confirmation = confirmation + "<tr>" + "<td><font size=2>" + mproduct.getValue() + "</font></td>"
				//	+ "<td><font size=2>" + light + "</font></td>" + "<td><font size=2>" + water + "</font></td>"
				//	+ "<td><font size=2>" + maxt + "</font></td>" + "<td><font size=2>" + mint + "</font></td>"
				//	+ "<td><font size=2>" + body + "</font></td>" + "<td><font size=2>" + uniform + "</font></td>"
					+ "<td><font size=2>" + sendqty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
					+ "<td><font size=2>" + eggBoxQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
					+ "<td><font size=2>" + mortalityQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
					;
				//	+ "<td><font size=2>" + saleQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
				//	+ "<td><font size=2>" + meatQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
				//	+ "<td><font size=2>" + nextDayBird.setScale(0, RoundingMode.FLOOR) + "</font></td>" + "</tr>";
			
			
			// =======================
			// ==extra product

			if (issuelistProduct.containsKey(key)) {
				boolean hasFeed = false;
				ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);
				isconsumeFound= false;
				
				if (extraProductList.size() > 0) {
					for (int k = 0; k < extraProductList.size(); k++) {
						BigDecimal isAvailqnty = Env.ZERO;
						Vector productLine = (Vector) extraProductList.get(k);
						int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
						BigDecimal qty = (BigDecimal) productLine.get(2);
						MProduct issueProduct = new MProduct(Env.getCtx(), issueProduct_id, null); // issue
						if (qty.compareTo(Env.ZERO) == 0) {
							FDialog.info(m_WindowNo, form,
									" Issue Product Qty Should not Zero. Delete This Issue Product."
											+ "<br> Issue Product: " + issueProduct.getValue() + "-"
											+ issueProduct.getName() + " <br>Bird Line" + mproduct.getValue() + "-"
											+ mproduct.getName());
							isEntered = false;
							return;
						}

						int attrributesetinstance_id = Integer.valueOf(productLine.get(4) + "").intValue();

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

						// ====combine data for issue in order

						String attkey = issueProduct_id + "_" + attrributesetinstance_id;

						if (issueMApList.containsKey(attkey)) {

							BigDecimal issueQty = (BigDecimal) issueMApList.get(attkey);

							BigDecimal newQty = issueQty.add(qty);
							issueMApList.put(attkey, newQty);

						} else {

							issueMApList.put(attkey, qty);

						}
						// =====================
						isextra = true;

					}
					isconsumeFound= true;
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
			// ==========================
		}
		
		if(!isMO) {
			if (produced_product <= 0) {
	
				FDialog.info(m_WindowNo, form, "No produces product found");
				isEntered = false;
				return;
			}
	
			if (produced_qty.compareTo(Env.ZERO) <= 0) {
	
				FDialog.info(m_WindowNo, form, "No produces qty found");
				isEntered = false;
				return;
			}
			
			MProduct mproduct = new  MProduct(Env.getCtx(), produced_product, null);
			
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
	
					FDialog.error(m_WindowNo, form, "Error", "M_AttributeSet_ID setup Not Found For Product: "
							+ mproduct.getValue() + "-" + mproduct.getName() + " <br> Please contact with IT dept.");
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
	
			int S_Resource_ID = 0;
			if (S_Resource_ID == 0)
				S_Resource_ID = get_S_Resource_ID(produced_product);
	
			MProduct product = MProduct.get(Env.getCtx(), produced_product);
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
			if (produced_qty.compareTo(Env.ZERO) != 1) {
				info = " Product Planning OrderQty Should be Grater than Zero" + " For <br>Product (" + product.getValue()
						+ ") " + product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;
			}
		}else {
			if(!isconsumeFound && !isEggFound) {
				FDialog.info(m_WindowNo, form, "No consume product/Egg Qty found");
				isEntered = false;
				return;
			}
		}
		
		//=======================
		String eggMsg = "";
		Iterator hmIterator1 = producedproductList.entrySet().iterator();
		if(producedproductList.size() > 0) {
			eggMsg = eggMsg +""
					+ "<center><font size=1.5><center><b>Egg Data</b></center></font></b></b>"
					+ "<table border='2'>" + "<tr BGCOLOR='#87AFC7'>" 
					+ "<td><font size=1>Product</font></td>"
					+ "<td><font size=1>Locator</font></td>"
					+ "<td><font size=1>Egg Qty</font></td>"
					+ "</tr>";
		
			while (hmIterator1.hasNext() && isCommit ) {
				Map.Entry mapElement = (Map.Entry) hmIterator1.next();
				
				String mkey = (String) mapElement.getKey();
				
				int produced_prod_ID = Integer.valueOf(mkey.split("_")[0]).intValue();
				int loc_ID = Integer.valueOf(mkey.split("_")[1]).intValue();
				
				BigDecimal producedQty = (BigDecimal) mapElement.getValue();
				
				if(producedQty.compareTo(Env.ZERO) ==1 )
				{
					MProduct prod = new MProduct(Env.getCtx(), produced_prod_ID, null);
					MLocator loct = new MLocator(Env.getCtx(), loc_ID,null );
					
					eggMsg = eggMsg 
							+ "<tr>" + "<td><font size=2>" + prod.getValue() + "</font></td>"
							+ "<td><font size=2>" + loct.getValue() + "</font></td>"
							+ "<td><font size=2>" + producedQty.setScale(0, RoundingMode.FLOOR) + "</font></td>"
						;
				}
			}
			eggMsg = eggMsg + "</table>";
		}
		
		
		if (isextra == true) {
			confirmation = confirmation + "</table>" +eggMsg+ ExtraProduct;
			confirmation = confirmation + "</table>";
		} else {
			confirmation = confirmation + "</table>"+eggMsg;
		}
		int C_Charge_ID = getChatgeID();
		if (C_Charge_ID < 1) {
			info = " C_Charge_ID 'Production Expenses Other' Not Found";
			FDialog.error(m_WindowNo, "Error", info);
			isEntered = false;
			return;
		}

		// issueData.clear();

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

	String confirmation = "";

	private boolean isPeriodOpen() throws Exception {
		boolean isOpen = false;
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingCostCollector)) {
			isOpen = false;
		} else
			isOpen = true;

		return isOpen;
	}

	private ArrayList product_AttributeIns_ID(int m_pro_ID, int M_locator_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT s.M_AttributeSetInstance_ID, " + " coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  "
				+ " FROM  M_StorageOnHand s"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE s.AD_Org_ID= " + AD_Org_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID + " and s.M_locator_ID = " + M_locator_ID + " " + " and s.qtyonhand > 0 "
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

	/**
	 * save the extra product to the mo
	 */
	int prev_attr_ID = 0;
	int m_C_BPartner_ID = 0;
	Boolean isCommit = true;
	Timestamp MFGDateTrx=null;
	private void cmd_saveissue() {
		isCommit = true;
		// Timestamp DateTrx = new Timestamp(System.currentTimeMillis());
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

		info = "";

		Timestamp DateTrx = (Timestamp) dateField.getValue();// null;
		// int prev_attr_ID=0;
		BigDecimal outputQty = Env.ZERO;
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("FishGROWing"), true);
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
			ArrayList issueshedOther = new ArrayList();
			if (trx.isActive()) {
				String inventorymsg = inventoryCheck();

				if (inventorymsg.compareTo("@OK@") != 0) {

					FDialog.error(m_WindowNo, form, inventorymsg);
					isEntered = false;
					isCommit = false;
				}
				
				boolean processed = false;				
				CreatePPOrderIssueAndReceipt crt = new CreatePPOrderIssueAndReceipt();
				
				issueData.clear();
				issuelistProduct_LocWise.clear();
				
				int PP_Order_ID=0;
							
				boolean isInvoiceCreated = false;
				boolean islastDateUpdate = false;
				MInvoice mInvoice = null;
				int LineNo = 10;
				String description = "";
				BigDecimal lineNetAmt = Env.ZERO;
				
				X_T_ProductionDataFish Production = new X_T_ProductionDataFish(Env.getCtx(), existingTemp_ID, get_TrxName());
				PP_Order_ID= existingPP_Order_ID;
				String key=""+existingPP_Order_ID;
				
				issueshedOther.clear();
				
				
				//============egg and mortality
				for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
					int loc = i;
					int prod_id = m_productList.get(loc);
					MProduct mproduct = new MProduct(Env.getCtx(), prod_id, null);
					
					Label m_qty = (Label) m_qtyList.get(i);
					BigDecimal sendqty = new BigDecimal(m_qty.getValue());
					
					Textbox mortality = (Textbox) mortalityList.get(loc); 
					BigDecimal mortalityQty = new BigDecimal(mortality.getValue());
					
					if(mortalityQty == null) {
						mortalityQty= Env.ZERO;
					}
					
					Textbox eggBox = (Textbox) eggboxList.get(loc); 
					BigDecimal eggBoxQty = new BigDecimal(eggBox.getValue());
					
					if(eggBoxQty == null) {
						eggBoxQty= Env.ZERO;
					}
					
					int issueline_ID  =(Integer) issuelineList.get(loc);
					int egg_ID  = (Integer) EGGIDList.get(loc);

					//======================
					X_T_ProductionDataFishIssue issue=  new X_T_ProductionDataFishIssue(Env.getCtx(), issueline_ID,
								get_TrxName());
					issue.setEggQty(eggBoxQty);
					issue.setMortalityQty(mortalityQty);
					issue.setDateTrx(DateTrx);
					if(egg_ID > 0)
						issue.setEgg_M_Product_ID(egg_ID);
					
					issue.setProcessed(true);
					
					if(!issue.save()) {
						isCommit = false;
					}
					
				}
				
				//============egg as coProduct
				Iterator hmIterator1 = producedproductList.entrySet().iterator();
				while (hmIterator1.hasNext() && isCommit ) {
					Map.Entry mapElement = (Map.Entry) hmIterator1.next();
					
					String mkey = (String) mapElement.getKey();
					
					int produced_prod_ID = Integer.valueOf(mkey.split("_")[0]).intValue();
					int loc_ID = Integer.valueOf(mkey.split("_")[1]).intValue();
					
					BigDecimal producedQty = (BigDecimal) mapElement.getValue();
					
					if(producedQty.compareTo(Env.ZERO) == 1) {
						MProduct prod = new MProduct(Env.getCtx(), produced_prod_ID, get_TrxName());

						int M_AttributeSetInstance_ID = createAttributeset(prod,
								prod.getAttributeSet(), 0, DateTrx, get_TrxName(), batchno);
						
						if(M_AttributeSetInstance_ID <= 0) {
							isCommit= false;
						}else {
						
							Vector line1 = new Vector();
							line1.add(produced_prod_ID);
							line1.add(producedQty.negate());
							line1.add(M_AttributeSetInstance_ID);
							line1.add(loc_ID);
							//line1.add(issue.get_ID());
							
							if(issuelistProduct_LocWise.containsKey(loc_ID)) {
								ArrayList ilist =(ArrayList)issuelistProduct_LocWise.get(loc_ID);
								ilist.add(line1);
								issuelistProduct_LocWise.put(loc_ID,ilist);
								
							}else {
								ArrayList ilist = new ArrayList();
								ilist.add(line1);
								issuelistProduct_LocWise.put(loc_ID,ilist);
							}
						}
					}
					
				}				
				System.out.println("issueData: "+issuelistProduct_LocWise);
				//===========================
				
				//==get issue loc wise				
				if (issuelistProduct.containsKey(key) && isCommit) {

					ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);
					if (extraProductList.size() > 0) {
						for (int k = 0; k < extraProductList.size() && isCommit; k++) {
							Vector productLine = (Vector) extraProductList.get(k);
							int fishProduct_id = Integer.valueOf(productLine.get(0) + "").intValue(); // issue

							int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
							BigDecimal qty = (BigDecimal) productLine.get(2);
							// int attrributesetinstance_id = Integer.valueOf(
							// productLine.get(4)+"").intValue();
							MProduct issueProduct = new MProduct(Env.getCtx(), issueProduct_id, null); // issue
							int Product_Issue_id = Integer.valueOf(productLine.get(7) + "").intValue();
							int loc_ID = Integer.valueOf(productLine.get(8) + "").intValue();
							MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);
							X_T_ProductionDataFishIssue issue= null;
							if (Product_Issue_id > 0 && isCommit) // exists (update)
							{
								issue = new X_T_ProductionDataFishIssue(Env.getCtx(), Product_Issue_id,
										get_TrxName());

								issue.setConsumedQty(qty);
								issue.setProcessed(true);
								issue.setApproved_Date(DateTrx);
								if (!issue.save()) {
									isCommit = false;
								}
							} else // not exists (insert)
							{
								issue = new X_T_ProductionDataFishIssue(Env.getCtx(), 0, get_TrxName());
								issue.setT_ProductionDataFish_ID(existingTemp_ID);
								issue.setM_Product_ID(issueProduct_id);
								// issue.setM_AttributeSetInstance_ID(attrributesetinstance_id);
								issue.setDescription("FishEggProductionDataEntryIssue");
								issue.setName("FishEggProductionDataEntryIssue");
								issue.setConsumedQty(qty);
								issue.setAD_Org_ID(loc.getAD_Org_ID());
								issue.setM_Locator_ID(loc_ID);
								issue.setProcessed(true);
								issue.setReference_M_Product_ID(fishProduct_id);
								issue.setDateTrx(DateTrx);
								issue.setApproved_Date(DateTrx);
								
								if (!issue.save()) {
									isCommit = false;
								}
							}
							//ArrayList consumeData = new ArrayList();
							
							BigDecimal remqty = qty;
							
							BigDecimal movqty = Env.ZERO;
							Boolean isEnter = true;
							MProduct issProduct = new MProduct(Env.getCtx(), issueProduct_id, get_TrxName());
							ArrayList attributeset = product_AttributeIns_ID(issueProduct_id, loc_ID);
							if (attributeset.size() < 1) {
								isCommit = false;
								info = "AttributesetInstance Inventory Not avilable. Product: " + issProduct.getValue() + "-"
										+ issProduct.getName();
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
									line1.add(issueProduct_id);
									line1.add(movqty);
									line1.add(M_AttributeSetInstance_ID);
									line1.add(loc_ID);
									line1.add(issue.get_ID());

									MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
									MAcctSchema as = acctschemas[0];
									String costingMethod = issProduct.getCostingMethod(as);
									if (costingMethod == null) {

										FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
												+ issProduct.getValue() + "-" + issProduct.getName());
										isEntered = false;
										return;
									}
									if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)) {
										issueshedOther.add(line1);// continue; // avg issue product sholud be Internal Use
																	// as Factory OH
									} else {
										//consumeData.add(line1);
										//========filter loc wise
										if(issuelistProduct_LocWise.containsKey(loc_ID)) {
											ArrayList ilist =(ArrayList)issuelistProduct_LocWise.get(loc_ID);
											ilist.add(line1);
											issuelistProduct_LocWise.put(loc_ID,ilist);
											
										}else {
											ArrayList ilist = new ArrayList();
											ilist.add(line1);
											issuelistProduct_LocWise.put(loc_ID,ilist);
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
									
									MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
									MAcctSchema as = acctschemas[0];
									String costingMethod = issProduct.getCostingMethod(as);
									if (costingMethod == null) {

										FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
												+ issProduct.getValue() + "-" + issProduct.getName());
										isEntered = false;
										return;
									}
									if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)) {
										issueshedOther.add(line1);// continue; // avg issue product sholud be Internal Use
																	// as Factory OH
									} else {
										//consumeData.add(line1);
										//========filter loc wise
										if(issuelistProduct_LocWise.containsKey(loc_ID)) {
											ArrayList ilist =(ArrayList)issuelistProduct_LocWise.get(loc_ID);
											ilist.add(line1);
											issuelistProduct_LocWise.put(loc_ID,ilist);
											
										}else {
											ArrayList ilist = new ArrayList();
											ilist.add(line1);
											issuelistProduct_LocWise.put(loc_ID,ilist);
										}
									}

								} //
							}
							if (remqty.signum() != 0) {
								isCommit = false;
								info = "Inventory Not avilable. Shortage Qty: " + remqty + " <br>Product: "
										+ issProduct.getValue() + "-" + issProduct.getName();
							}
							
							/*
							 * //========filter loc wise if(issuelistProduct_LocWise.containsKey(loc_ID)) {
							 * ArrayList ilist =(ArrayList)issuelistProduct_LocWise.get(loc_ID);
							 * ilist.add(consumeData); issuelistProduct_LocWise.put(loc_ID,ilist);
							 * 
							 * }else { ArrayList ilist = new ArrayList(); ilist.add(consumeData);
							 * issuelistProduct_LocWise.put(loc_ID,ilist); }
							 */
						}
					}
				}
				
				//=============consume
				if (PP_Order_ID <= 0) {
					isCommit = false;
					info = " Manufacturing Order not created";
				} else {
					//=========issue loc wise
					Iterator hmIterator = issuelistProduct_LocWise.entrySet().iterator();
					while (hmIterator.hasNext() && isCommit ) {
						Map.Entry mapElement = (Map.Entry) hmIterator.next();
						int loc_ID = (Integer) mapElement.getKey();
						
						ArrayList consumeList = ( ArrayList) mapElement.getValue();
						
						System.out.println("conList: \n"+consumeList);
						
						if (isCommit) {
							MPPOrder order = new MPPOrder(Env.getCtx(), PP_Order_ID, get_TrxName());
							isCommit = crt.saveIssue2(get_TrxName(), order, 0, loc_ID, ad_warehouse_id, Env.ZERO,
									DateTrx, consumeList, 0);
							
							if (isCommit == false) {
								info = "Product not issued";
							} 
						}						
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
						
						/*
						 * for (int i = 0; i < m_selectionList.size() && isCommit; i++) { if
						 * (isSelectionSelected(m_selectionList.get(i))) { int production_id =
						 * ProductionList.get(i); X_T_ProductionData Production = new
						 * X_T_ProductionData(Env.getCtx(), production_id, get_TrxName());
						 * Production.setM_Inventory_ID(mInventory_ID); if (!Production.save()) {
						 * isCommit = false; info = "T_Production Not Updated"; } } }
						 */

					}
					int C_Charge_ID = getChatgeID();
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
							int m_AttributeSetInstance_ID = (int) (internaluse_ProductLine.get(2));
							mInventoryLine.setM_AttributeSetInstance_ID(m_AttributeSetInstance_ID);
							BigDecimal issueqty = (BigDecimal) (internaluse_ProductLine.get(1));
							mInventoryLine.setQtyInternalUse(issueqty);
							mInventoryLine.setLine(LineNo);
							int loc_ID = (int) (internaluse_ProductLine.get(3));
							mInventoryLine.setM_Locator_ID(loc_ID);							
						//	mInventoryLine.setM_Locator_ID(M_Locator_ID);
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
								X_T_ProductionDataFishIssue  issue = new X_T_ProductionDataFishIssue(Env.getCtx(),tIssue_ID,
											get_TrxName());
								
								issue.setM_InventoryLine_ID(mInventoryLine.get_ID());
								if(!issue.save()) {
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
						// isProcessed=false;
						boolean isProcessed = mInventory.processIt(mInventory.DOCACTION_Complete);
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
				
				// commit trx
				if (isCommit == true) {
					trx.commit();
					isSave = true;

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
					String retMsg = lastError + "\n" + info
							+ "<br><font color=red><br> MFG not saved . Please try again.</font>";
					FDialog.error(m_WindowNo, "Error", "" + retMsg);
				}
			} else {
				info = info + "<font color=red>Error :Transaction: " + trx.getTrxName()
						+ " is unable to Active.Please try again.</font>";
				FDialog.error(m_WindowNo, "Error", info);
				isSave = false;
			}
		} catch (Exception ex) {
			info = "<font color=red> Error : Production Not Saved.Plese Give entry Again.</font>" + ex.getMessage();
			FDialog.error(m_WindowNo, "Error", ex + "<br> " + info);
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

	private String inventoryCheck() {

		String msg = "@OK@";

		for (int i = 0; i < m_selectionList.size(); i++) {
			int loc = i;
			//Textbox mortality = (Textbox) mortalityList.get(loc);
			int prod_id = m_productList.get(loc);
			MProduct mproduct = new MProduct(Env.getCtx(), prod_id, null);

			//int attribute_ID = (Integer) AttributeidList.get(loc);
			// BigDecimal sendqty =(BigDecimal)m_qtyList.get(loc);
			Label m_qty = (Label) m_qtyList.get(i);
			BigDecimal sendqty = new BigDecimal(m_qty.getValue());
			//BigDecimal mortalityqty = new BigDecimal(mortality.getValue());
			
			if (mproduct.getWeight().compareTo(Env.ONE) < 1) {
				// String m=mproduct.getValue()+"_"+mproduct.getName()+" do not have correct
				// weight.";
				// FDialog.error(m_WindowNo, "Error", m); //dispose();
				// return;
			}

			if(!isMO) {
				BigDecimal isAvailqnty = Env.ZERO;
				//isAvailqnty = checkqnty(prod_id, attribute_ID, AD_Org_ID, M_Locator_ID, ad_warehouse_id);
				MProduct consumeproduct = new MProduct(Env.getCtx(), prod_id, null);
				if (isAvailqnty.compareTo(sendqty) < 0) {
					msg = msg + "\nInsufficient inventory for " + consumeproduct.getValue() + "_" + consumeproduct.getName()
							+ ",Can not continue.";
	
				}
			}

			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
			MAcctSchema as = acctschemas[0];
			if (mproduct.get_ID() > 1) {
				String costingMethod = mproduct.getCostingMethod(as);
				if (costingMethod == null) {

					FDialog.error(m_WindowNo, form, "Error",
							"No Costing Method For Product: " + mproduct.getValue() + "-" + mproduct.getName());
					return " ";
				}
				if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

					FDialog.error(m_WindowNo, form, "Error", "COSTINGMETHOD_StandardCosting Mandatory For Product: "
							+ mproduct.getValue() + "-" + mproduct.getName());
					return " ";
				}
				int M_AttributeSet_ID = mproduct.getM_AttributeSet_ID();
				if (M_AttributeSet_ID < 1) {

					FDialog.error(m_WindowNo, form, "Error", "M_AttributeSet_ID setup Not Found For Product: "
							+ mproduct.getValue() + "-" + mproduct.getName() + " <br> Please contact with IT dept.");
					return " ";
				}
				if (mproduct != null && mproduct.get_ID() > 1 && mproduct.isItem()) {
					BigDecimal cost = getCurrentcost(mproduct, null);
					if (cost.signum() != 1) {

						FDialog.error(m_WindowNo, form, "Error",
								"Product Standard Cost (Cost Element=Material) Not found. Product: "
										+ mproduct.getValue() + "-" + mproduct.getName());
						return " ";
					}
				}
			}
			// Rifat End
		}

		Set entries = issueProductTotal.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			int issueProduct_id = (int) entry.getKey();
			BigDecimal qty = (BigDecimal) entry.getValue();
			MProduct mproduct = new MProduct(Env.getCtx(), issueProduct_id, null); // issue
			BigDecimal isAvailqnty = checkqntyWithoutAttribute(issueProduct_id, AD_Org_ID, M_Locator_ID,
					ad_warehouse_id);

			if (isAvailqnty.compareTo(qty) < 0) {
				/*
				 * msg = msg + "\nInsufficient inventory for " + mproduct.getValue() + "_" +
				 * mproduct.getName() + ",Can not continue.";
				 */

			}

			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
			MAcctSchema as = acctschemas[0];
			if (mproduct.get_ID() > 1) {
				String costingMethod = mproduct.getCostingMethod(as);
				if (costingMethod == null) {

					FDialog.error(m_WindowNo, form, "Error",
							"No Costing Method For Product: " + mproduct.getValue() + "-" + mproduct.getName());
					return " ";
				}
				if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod)) {

					// continue; // avg issue product sholud be Internal Use as Factory OH
				} else {
					if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

						FDialog.error(m_WindowNo, form, "Error", "COSTINGMETHOD_StandardCosting Mandatory For Product: "
								+ mproduct.getValue() + "-" + mproduct.getName());
						return " ";
					}
					int M_AttributeSet_ID = mproduct.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {

						FDialog.error(m_WindowNo, form, "Error",
								"M_AttributeSet_ID setup Not Found For Product: " + mproduct.getValue() + "-"
										+ mproduct.getName() + " <br> Please contact with IT dept.");
						return " ";
					}
					if (mproduct != null && mproduct.get_ID() > 1 && mproduct.isItem()) {
						BigDecimal cost = getCurrentcost(mproduct, null);
						if (cost.signum() != 1) {

							FDialog.error(m_WindowNo, form, "Error",
									"Product Standard Cost (Cost Element=Material) Not found. Product: "
											+ mproduct.getValue() + "-" + mproduct.getName());
							return " ";
						}
					}
				}

			}
		}
		String key = ""+existingPP_Order_ID;
		
		if (issuelistProduct.containsKey(key)) {
			boolean hasFeed = false;
			ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);

			if (extraProductList.size() > 0) {
				for (int k = 0; k < extraProductList.size(); k++) {
					BigDecimal isAvailqnty = Env.ZERO;
					Vector productLine = (Vector) extraProductList.get(k);
					int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
					BigDecimal qty = (BigDecimal) productLine.get(2);
					MProduct issueProduct = new MProduct(Env.getCtx(), issueProduct_id, null); // issue
					int loc_ID = Integer.valueOf(productLine.get(8) + "").intValue();
					MLocator loc = new MLocator(Env.getCtx(), loc_ID, null);

					isAvailqnty = checkqntyWithoutAttribute(issueProduct_id, AD_Org_ID, loc_ID,
							ad_warehouse_id);

					if (isAvailqnty.compareTo(qty) < 0) {
						
						  msg = msg + "\nInsufficient inventory for " + issueProduct.getValue() + "_" +
								  issueProduct.getName() + ",Can not continue.";
						 

					}
				}
			}
		}
		
		
		return msg;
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
		
		MProduct p_product = new MProduct(Env.getCtx(), xid, get_TrxName());
		String extq = "";
		if(p_product.getM_AttributeSet_ID() > 0) {
			extq=extq+" and m_attributesetinstance_id >0 ";
		}
		
		sql.append(" select coalesce( sum(qtyonhand ),0) AS avlQty "
				+ " from m_storageonhand "
				+ " where m_product_id = " + xid 
				+ " and m_locator_id = " + M_Locator_ID 
				+ " and ad_org_id = " + AD_Org_ID +extq
				+ " and qtyonhand > 0");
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

	private boolean checkCategory(int m_Product_Category_ID) {

		boolean c = false;

		String sql = " select name from m_product_category where m_product_category_id=" + m_Product_Category_ID;

		// System.out.println("checkCategory sql.toString()$$$$$$$$$$$$::" +
		// sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if ((rs.getString(1).equals("Medicine")) || (rs.getString(1).equals("Vaccine"))) {
					c = true;
				}
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return c;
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
		String sql = " select t_product_issue_id " + " from t_product_issue " + " where  ad_client_id=" + AD_Client_ID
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
		//boolean OK = M_Locator_ID != 0;
		boolean OK = existingPP_Order_ID != 0;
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
					//&& (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)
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

				//int m_product_id = (Integer) info.get(0);
				int dbloc = (Integer) info.get(1);
				//int ploc = m_productList.indexOf(m_product_id);
				//String flock = (String) FlockList.get(ploc);

				String key =""+existingPP_Order_ID;
						//m_product_id + "-" + flock;

				ArrayList issuels = (ArrayList) issuelistProduct.get(key);
				Vector line = (Vector) issuels.get(dbloc);

				try {
					FDialog.ask(m_WindowNo, form, " Do you want to Delete ?", new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {

							if (result) {
								int Product_Issue_id = Integer.valueOf(line.get(7) + "").intValue();
								if (Product_Issue_id > 0) {
									X_T_ProductionDataFishIssue issue = new X_T_ProductionDataFishIssue(Env.getCtx(), Product_Issue_id,
											get_TrxName());
									issue.setIsActive(false);
									if (!issue.save()) {
										FDialog.error(m_WindowNo, "Error", " product not deleted");
										return;
									}

								}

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
		}

		// log.log(Level.SEVERE, "not found - " + source);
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
		// +" join pp_order p on(t.pp_order_id= p.pp_order_id) "
				+ " join m_locator l on(l.m_locator_id=t.m_locator_id) " + " where  t.isProcessed ='N' "
						+ " and t.IsApproved = 'N' "
				+ " and t.description = 'FishDailyProductionEntry' "// t.light_hours is not null "
				// + " and p.docstatus='CO' "
				+ "and t.ad_client_id=" + AD_Client_ID + " and l.M_Warehouse_ID=" + wareHouseId;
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

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}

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
			Timestamp DateTrx, String trxname) {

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
				desc = desc + "_" + DateTrx.toString().substring(0, 11);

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

	/**
	 * private int createAttributeset(MProduct bproduct, MAttributeSet
	 * mAttributeSet1, int attributeOf_000_ID, Timestamp DateTrx, String trxname) {
	 * 
	 * MAttributeSetInstance mAttributeSetInstance = new
	 * MAttributeSetInstance(Env.getCtx(), attributeOf_000_ID, null);
	 * StringTokenizer st = new
	 * StringTokenizer(mAttributeSetInstance.getDescription(), "_"); int count = 0;
	 * // flock number of 000 String flock = ""; while (st.hasMoreTokens()) { if
	 * (count == 0) { flock = st.nextToken(); count++; break; } }
	 * 
	 * MAttributeSet mAttributeSet = bproduct.getAttributeSet(); MAttributeInstance
	 * mAttributeInstance = null; int M_AttributeSetInstance_ID = 0;
	 * MAttributeSetInstance new_mAttributeSetInstance = new
	 * MAttributeSetInstance(Env.getCtx(), M_AttributeSetInstance_ID, null); boolean
	 * m_changed = false;
	 * 
	 * String desc = flock;
	 * 
	 * if (M_AttributeSetInstance_ID == 0 && mAttributeSet != null) {
	 * 
	 * if (mAttributeSet.isGuaranteeDate()) { desc = desc + "_" +
	 * DateTrx.toString().substring(0, 11);
	 * 
	 * MAttributeSetInstance mAttributeSetInstance1 = new
	 * MAttributeSetInstance(Env.getCtx(), 0, trxname);
	 * mAttributeSetInstance1.setDescription(desc);
	 * mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
	 * mAttributeSetInstance1.save(); M_AttributeSetInstance_ID =
	 * mAttributeSetInstance1.getM_AttributeSetInstance_ID();
	 * 
	 * } else { MAttribute[] attributes = mAttributeSet.getMAttributes(true); Vector
	 * v = asiList(mAttributeSet.getM_AttributeSet_ID(), attributeOf_000_ID, null);
	 * // System.out.println("v:::"+v); String desc2 = (String) v.get(0); ArrayList
	 * vList = (ArrayList) v.get(1);
	 * 
	 * MAttributeSetInstance mAttributeSetInstance1 = new
	 * MAttributeSetInstance(Env.getCtx(), 0, trxname);
	 * mAttributeSetInstance1.setDescription(desc2);
	 * mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
	 * mAttributeSetInstance1.save(); M_AttributeSetInstance_ID =
	 * mAttributeSetInstance1.getM_AttributeSetInstance_ID();
	 * 
	 * for (int z = 0; z < vList.size(); z++) { Vector v1 = (Vector) vList.get(z);
	 * String m_attribute_id_str = (String) v1.get(0); String isActive = (String)
	 * v1.get(1); String m_attributevalue_id = (String) v1.get(2); String value =
	 * (String) v1.get(3); if (value == null) { value = ""; } if (value != null &&
	 * value.equals("null")) { value = ""; } String value_number = (String)
	 * v1.get(4);
	 * 
	 * int M_Attribute_ID = Integer.parseInt(m_attribute_id_str); int
	 * mAttributeInstance_Id = 0; MAttributeInstance mAttributeInstance1 = new
	 * MAttributeInstance(Env.getCtx(), mAttributeInstance_Id, trxname);
	 * mAttributeInstance1.setM_Attribute_ID(M_Attribute_ID);
	 * mAttributeInstance1.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
	 * BigDecimal valueNumber = Env.ZERO; boolean isSetValueNumber = false; if (z ==
	 * 0) { int M_AttributeValue_ID = getM_attributevalue_id(M_Attribute_ID, value);
	 * if (M_AttributeValue_ID > 0) {
	 * mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID); } } if
	 * (MAttribute.ATTRIBUTEVALUETYPE_List.equals(attributes[z].getAttributeValueType()))
	 * { int M_AttributeValue_ID = getM_attributevalue_id(M_Attribute_ID, value); if
	 * (M_AttributeValue_ID > 0) {
	 * mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID); } } try {
	 * valueNumber = new BigDecimal(value); isSetValueNumber = true; } catch
	 * (Exception e) { isSetValueNumber = false; System.out.println("e::" +
	 * e.getMessage()); }
	 * 
	 * if (isSetValueNumber) { mAttributeInstance1.setValueNumber(valueNumber); }
	 * mAttributeInstance1.setValue(value); mAttributeInstance1.save(); //
	 * System.out.println("m_attribute_id:::"+m_attribute_id_str+"isActive:"+isActive+"m_attributevalue_id:"+m_attributevalue_id+"value:"+value+"value_number:"+value_number);
	 * }
	 * 
	 * } } return M_AttributeSetInstance_ID;
	 * 
	 * }
	 */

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
		// System.out.println("asiList::::sql::"+sql);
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

	private int createMO(int MO_Product_ID, BigDecimal Order_Qty, CreatePPOrderIssueAndReceipt crt, Timestamp DateTrx,
			int attributesetinstance_id, String trxName) {
		boolean isCommit = true;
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

	private int getBOM(int M_Product_ID) {
		int cnt = 0;

		String sql = "select count(bom.pp_product_bom_id) from " + "	pp_product_bom bom "
				+ "	join pp_product_bomline line on(bom.pp_product_bom_id = line.pp_product_bom_id)"
				// +" where line.m_product_id="+product.getM_Product_ID();
				+ "	where line.m_product_id=" + M_Product_ID + " and line.isactive='Y' ";// Ayesha --20/08/2020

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

	// ===============get bom header product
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
	String tempproductionID="";

	private BigDecimal getConsumeQty(int pp_Order_ID, int m_Product_ID, String temp_ID, int loc_ID) {
		BigDecimal qty = Env.ZERO;
		String sql = " select round(coalesce(sum(consumedqty),0)+coalesce(sum(movementqty),0)"
				+ "-coalesce(sum(MortalityQty),0)"
				+ ",0) " + 
				" from t_productiondatafishissue  " + 
				" where  isactive ='Y'"
				+" and m_product_ID ="+m_Product_ID 
				+" and m_locator_ID ="+loc_ID
				+ " and T_ProductionDataFish_ID in("+temp_ID+") "
				+ "and processed='Y' "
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
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getbatchNo(int ad_org_ID , int m_loc_ID, int wh_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "" + "SELECT distinct td.PP_Order_ID,td.batch "
					+ " FROM  T_ProductionDataFish td"
					+ " join T_ProductionDataFishIssue issue on(issue.T_ProductionDataFish_ID = td.T_ProductionDataFish_ID)"
					+ " join M_locator loc on( td.M_Locator_ID = loc.M_Locator_ID) " 
					+ "	WHERE  td.ad_org_ID=" + ad_org_ID + " and loc.m_warehouse_ID="+wh_ID
					//+ " and m_locator_ID = "+m_loc_ID
					+ " and td.isclosed='N' and td.processed='N' "
					+ " and td.T_ProductionDataFish_ID in("
					+ "select T_ProductionDataFish_ID from T_ProductionDataFishIssue"
					+ " where  processed='N' and name like 'FishEggProductionDataEntry'"
					+ " and isactive ='Y' "
					//+ " and m_locator_ID = "+m_loc_ID
					+ ")"
					+ "";

		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses
	
	/*
	 * check if it is is an egg product
	 * 
	 */
	private boolean isEggProduct(String productName) {
		boolean isEggProduct = false;
		int subStr2IntVal = 0;
		String subStr2 = "";
		try {
			subStr2 = productName.substring(5, 6);
			//System.out.println("productName " + productName);
			System.out.println("last digit " + subStr2);
			subStr2IntVal = Integer.parseInt(subStr2);
			if (subStr2IntVal == 6) {
				isEggProduct = true;
			}
		} catch (Exception e) {
			System.out.println("e" + e.getMessage());
		}
		return isEggProduct;
	}
	
	private int getBomEggProduct(int product_id) {
		int bom_product_ID = 0;
		int count = 0;

		String sql = " select ln1.m_product_id "
				+" from pp_product_bomline ln1 "
				+ " join m_product mp on(ln1.m_product_id = mp.m_product_id) "
				+" join m_product_category pc on(mp.m_product_category_ID = pc.m_product_category_ID)"
				+ " where ln1.pp_product_bom_ID in "
				+ " (select ln.pp_product_bom_ID "
				+" from pp_product_bomline ln  "
				+ " join pp_product_bom bom on (bom.pp_product_bom_ID= ln.pp_product_bom_ID) "
				+ " where ln.m_product_id = " + product_id 
				+ " and ln.componenttype='CO' " + " and bom.AD_Client_ID= " + AD_Client_ID+")"
				+ " and ln1.componenttype='CP'  and ln1.AD_Client_ID= " + AD_Client_ID
				+ " and ln1.isActive ='Y' "
				+ " ";
		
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
				// desc = desc + "_" + DateTrx.toString().substring(0, 11);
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

	// ======================

//	for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
//		int production_id = ProductionList.get(i);
//		Vector statInfo = new Vector();
//		// int order_id =orderList.get(i);
//		// MPPOrder order = new MPPOrder(Env.getCtx(), order_id, get_TrxName());
//		int attributesetinstance_id = AttributeidList.get(i);
//		int consume_product_id = m_productList.get(i);
//		MProduct prod = new MProduct(Env.getCtx(), consume_product_id, get_TrxName());
//		String value = ValueList.get(i);
//		String pvalue = value.substring(value.length() - 3, value.length());// last 3 character
//																			// ,checking '999'
//		// Timestamp nextdate = nxtdateList.get(i) ;/****************increment date
//		// ****************/
//		DateTrx = m_dateList.get(i);
//		Label m_qty = (Label) m_qtyList.get(i);
//		BigDecimal avlQty = new BigDecimal(m_qty.getValue());
//	//	Textbox mortality = (Textbox) mortalityList.get(i);
//	//	BigDecimal mortalityQty = new BigDecimal(mortality.getValue());
//	//	int day = dayList.get(i);
//		String flock = (String) FlockList.get(i);
//		/*
//		 * if (isCommit && !islastDateUpdate) { isCommit =
//		 * updateLastProductionDate(M_Locator_ID, flock, DateTrx); islastDateUpdate =
//		 * true; } if (!isCommit) { continue; }
//		 */
//		/******* statistics ************/
//		String key = finished_product_id + "_" + attributesetinstance_id;
//
//		/*
//		 * statInfo = (Vector) statlistProduct.get(key); BigDecimal l = new
//		 * BigDecimal(statInfo.get(0) + ""); BigDecimal w = new
//		 * BigDecimal(statInfo.get(1) + ""); BigDecimal maxtm = new
//		 * BigDecimal(statInfo.get(2) + ""); BigDecimal mintm = new
//		 * BigDecimal(statInfo.get(3) + ""); BigDecimal bodyw = new
//		 * BigDecimal(statInfo.get(4) + ""); BigDecimal uni = new
//		 * BigDecimal(statInfo.get(5) + ""); Textbox salebox = (Textbox)
//		 * saleQtyList.get(i); BigDecimal saleQty = new BigDecimal(salebox.getValue());
//		 * Textbox meatbox = (Textbox) meatQtyList.get(i); BigDecimal meatQty = new
//		 * BigDecimal(meatbox.getValue());
//		 */
//		// Textbox pricebox = (Textbox) salePriceList.get(i);
//		// BigDecimal saleprice= new BigDecimal(pricebox.getValue());
//
//		X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), production_id, get_TrxName());
//		
//		if(isMO) {
//			PP_Order_ID = Production.getPP_Order_ID();
//		}
//		
//		
//		// Production.setQty(avlQty.subtract(mortalityQty));
//		Production.setMortalityQty(mortalityQty);
//		Production.setPP_Order_ID(PP_Order_ID);
//		Production.setLight_Hours(l);
//		Production.setWater_consumption(w);
//		Production.setBodyWeight(bodyw);
//		Production.setmaxtemp(maxtm);
//		Production.setmintemp(mintm);
//		Production.setUniformity(uni);
//		Production.setisProcessed(true);
//		String str = String.format("%03d", day); // 001 (by day)
//		String pv = value.substring(0, value.length() - 3) + str;
//		Production.setProductValue(pv);
//
//		Production.setSaleQty(saleQty);
//		Production.setConvertedMeatQty(meatQty);
//		// Production.setPrice(saleprice);
//
//		// ===issue product
//
//		if (produced_product == finished_product_id) {
//
//			int issue_Product = Production.getM_Product000_ID();
//
//			Vector line1 = new Vector();
//			line1.add(issue_Product);
//			line1.add(avlQty);
//			line1.add(attributesetinstance_id);
//			issueData.add(line1);
//			outputQty = avlQty.subtract(mortalityQty.add(saleQty));
//			// prev_attr_ID= attributesetinstance_id;
//		} else {
//			int issue_Product = Production.getM_Product000_ID();
//			Vector line1 = new Vector();
//			line1.add(issue_Product);
//			line1.add(avlQty);
//			line1.add(attributesetinstance_id);
//			issueData.add(line1);
//			issue_Product = finished_product_id;
//			line1 = new Vector();
//			BigDecimal issueQty = avlQty.subtract(mortalityQty.add(saleQty)).setScale(0,
//					BigDecimal.ROUND_HALF_UP);// (avlQty.subtract(mortalityQty)).subtract(saleQty);
//			int attr_ID = createAttributeset(prod, prod.getAttributeSet(), attributesetinstance_id,
//					DateTrx, get_TrxName());
//			line1.add(issue_Product);
//			line1.add(issueQty.negate());
//			line1.add(attr_ID);
//			issueData.add(line1);
//
//		}
//		// ====//==============update issue table=======================
//		if (issuelistProduct.containsKey(key)) {
//
//			ArrayList extraProductList = (ArrayList) issuelistProduct.get(key);
//			if (extraProductList.size() > 0) {
//				for (int k = 0; k < extraProductList.size() && isCommit; k++) {
//					Vector productLine = (Vector) extraProductList.get(k);
//					int issueProduct_id = Integer.valueOf(productLine.get(1) + "").intValue(); // issue
//					BigDecimal qty = (BigDecimal) productLine.get(2);
//					// int attrributesetinstance_id = Integer.valueOf(
//					// productLine.get(4)+"").intValue();
//					MProduct issueProduct = new MProduct(Env.getCtx(), issueProduct_id, null); // issue
//					int Product_Issue_id = Integer.valueOf(productLine.get(7) + "").intValue();
//					if (Product_Issue_id > 0 && isCommit) // exists (update)
//					{
//						X_T_Product_Issue issue = new X_T_Product_Issue(Env.getCtx(), Product_Issue_id,
//								get_TrxName());
//
//						issue.setQty(qty);
//						issue.setProcessed(true);
//
//						if (!issue.save()) {
//							isCommit = false;
//						}
//					} else // not exists (insert)
//					{
//						X_T_Product_Issue issue = new X_T_Product_Issue(Env.getCtx(), 0, get_TrxName());
//						issue.setT_ProductionData_ID(production_id);
//						issue.setM_Product_ID(issueProduct_id);
//						// issue.setM_AttributeSetInstance_ID(attrributesetinstance_id);
//						issue.setDescription("FishEggProductionDataEntry");
//						issue.setQty(qty);
//						issue.setAD_Org_ID(AD_Org_ID);
//						issue.setProcessed(true);
//
//						if (!issue.save()) {
//							isCommit = false;
//						}
//					}
//				}
//			}
//		}
//		if (!Production.save()) {
//			isCommit = false;
//			info = "T_Production Not Updated";
//		}
//		// ===================================
//	}
}
