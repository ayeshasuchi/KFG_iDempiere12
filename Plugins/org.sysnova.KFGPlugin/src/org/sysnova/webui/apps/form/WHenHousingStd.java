package org.sysnova.webui.apps.form;

import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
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
import org.sysnova.webui.editor.WAddProductEditor1;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
//import org.adempiere.webui.panel.ADTabpanel;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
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
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.Query;
import org.sysnova.model.X_T_ProductionData;
import org.libero.process.CreatePPOrderIssueAndReceipt;
import org.sysnova.webui.factory.HenHousingStd;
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
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Messagebox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * @Ayesha
 * This WHen_Housing is for Bird Hen Housing Std Cost

 */
public class WHenHousingStd extends HenHousingStd implements IFormController, EventListener<Event>, ValueChangeListener

{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	private String FlockNo = "";
	/** Optional Transaction */
	private String m_trxName = null;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WHenHousingStd.class);
	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_selectionList1 = new ArrayList();
	/** List of all quantities */
	private ArrayList m_qtyList = new ArrayList();
	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList<String> m_valueList = new ArrayList<String>(); // List of all products value
	private ArrayList mortalityList = new ArrayList(); // List of all products mortality
	private ArrayList<Integer> attributesetList = new ArrayList<Integer>();
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox FlockField = new Listbox();
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	private Label FlockLabel = new Label();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Panel productListPanel = new Panel();
	Grid productLayout = new Grid();
	private ArrayList<MProduct> productBCList = new ArrayList<MProduct>();
	////////////////////////////////////////////////////////////////////////
	/** MWindow */
	private GridWindow m_mWindow = null;
	/** GridController */
	// private ADTabpanel m_gridController = null;
	/** MTab pointer */
	private GridTab m_mTab = null;

	Trx trx = null;
	Properties ctx = Env.getCtx();
	WPAttributeEditor1 productAttribute = null;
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
	TreeMap<Integer, Vector> selections = new TreeMap<Integer, Vector>();
	TreeMap<Integer, Vector> productMap = new TreeMap<Integer, Vector>();
	Grid HenLayout = new Grid();
	Rows FlockRows = HenLayout.newRows();
	Row productRow = null;
	Row DOCColRow = null;
	Panel HenListPanel = new Panel();
	private String info = "";
	int M_Production_ID = 0;
	int statusID = 0;
	boolean isSave = false;
	boolean is = false;
	boolean isEntered = false;
	String flock = "";
	String versionNo = "v 1";// 1.4.1 2010/12/21";
	ArrayList data = new ArrayList();
	ArrayList issueData = new ArrayList();
	String getmsg = "";
	private ArrayList DocData = new ArrayList();

	int produced_product = 0;
	BigDecimal produced_qty = Env.ZERO;
	int loc_produced = -1;
	int prev_attr_ID = 0;

	/////////////////////////////////////////////////////////////

	public WHenHousingStd() {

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

		if (m_valueList != null)
			m_valueList.clear();

		if (issueData != null)
			issueData.clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		if (data != null)
			data.clear();

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		// Organization
		MLookup orgLookup = MLookupFactory.get(ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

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
		// row1.appendCellChild(dateLabel,1);
		// row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		// row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		wareHouseField.setWidth("150px");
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
		locatorField.setWidth("150px");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		// row1 = rows.newRow();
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
		// row1.appendCellChild(dateLabel,1);
		// row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);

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
		wareHouseField.setWidth("150px");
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
		locatorField.setWidth("150px");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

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
		// row1.appendCellChild(dateLabel,1);
		// row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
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
		wareHouseField.setWidth("150px");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		locatorField.setWidth("150px");
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel2

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private void createMainPanel() {
		log.config(": " + FlockNo);
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		data.clear();
		m_valueList.clear();
		m_selectionList1.clear();
		issueData.clear();
		DocData.clear();

		grpSelectProd.setStyle("height:38%; width:97%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		confirmPanel.setStyle("position:absolute; top:80%; left: 80%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		// this.setBorder("normal");
		// this.appendChild(confirmPanel);
		confirmPanel.setStyle("boder: normal;position:absolute; top:93%; left: 80%;overflow:auto");

		Caption title = new Caption("Select Bird");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		// grpSelectProd.setStyle("height:60%;");
		m_selectionList1.clear();

		if (M_Locator_ID > 0 && ad_warehouse_id > 0 && AD_Org_ID > 0) {
			title.setLabel("Hen Housing");
			FindMO(AD_Org_ID, ad_warehouse_id, M_Locator_ID);
			enableOK();
		}
	} // createMainPanel

	/**
	 * Add BOM Lines to this. Called recursively
	 * 
	 * @param flock no.
	 */
	private void FindMO(int AD_Org_ID, int ad_warehouse_id, int M_Locator_ID) {
		if (DOCColRow != null) {
			DOCColRow.getChildren().clear();
		}
		if (FlockRows != null) {
			FlockRows.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}
		if (data != null) {
			data.clear();
		}
		grpSelectProd.appendChild(HenListPanel);
		HenListPanel.setStyle("height:98%; width:100%; overflow:auto");
		HenListPanel.appendChild(HenLayout);

		executeQuery(AD_Org_ID, ad_warehouse_id, M_Locator_ID); // find the MO

		if (data != null && data.size() > 0) {
			productRow = FlockRows.newRow();
			productRow.setStyle(
					"background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");
			Label lbl = new Label("Select");
			lbl.setStyle("font-weight:bold;color:#000080");
			productRow.appendCellChild(lbl);
			Label lbldate = new Label("Last Production Date");
			// lbldate.setWidth("15px");
			lbldate.setStyle("font-weight:bold;color:#000080");
			productRow.appendCellChild(lbldate, 2);

			Label lblMO = new Label("Manufacturing Order");
			lblMO.setStyle("font-weight:bold;color:#000080");
			// productRow.appendCellChild(lblMO,1);

			Label lblvalue = new Label("Bird Code");
			lblvalue.setStyle("font-weight:bold;color:#000080");
			productRow.appendCellChild(lblvalue, 1);

			Label lblname = new Label("Bird Name");
			lblname.setStyle("font-weight:bold;color:#000080");
			productRow.appendCellChild(lblname, 2);

			Label lblFlock = new Label("Flock No.");
			lblFlock.setStyle("font-weight:bold;color:#000080");
			productRow.appendCellChild(lblFlock, 1);

			Label lblD =  new Label("Week-Day");
			lblD.setStyle("font-weight:bold;color:#000080");
			productRow.appendCellChild(lblD, 1);

			Label lblAvailableQty = new Label("Available Qty");
			// lblAvailableQty.setWidth("30px");
			lblAvailableQty.setStyle("font-weight:bold;color:#000080");
			productRow.appendCellChild(lblAvailableQty, 2);

			for (int i = 0; i < data.size(); i++) {
				Vector productLine = (Vector) data.get(i);
				addDisplay(productLine);
			}
		}
	} // FindMO

	private void executeQuery(int AD_Org_ID, int ad_warehouse_id, int M_Locator_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal move = Env.ZERO;
		BigDecimal sale = Env.ZERO;
		BigDecimal mortality = Env.ZERO;
		data.clear();

		String sql = /*
						 * "select  t.m_product_id, t.pp_order_id, t.flock, t.m_attributesetinstance_id, "
						 * +"	t.t_productiondata_id, (select max(day) from  t_productiondata  "
						 * +"	where flock= t.flock and m_product_id =  t.m_product_id and pp_order_id= t.pp_order_id) as day,pd.value "
						 * +"	from pp_order p join t_productiondata t on(p.pp_order_id=t.pp_order_id)  "
						 * +"	join  m_attributesetinstance m on( t.m_attributesetinstance_id= m.m_attributesetinstance_id) "
						 * + "	join  m_product pd on( pd.m_product_id=  t.m_product_id) "
						 * +"	where p.m_warehouse_id ="+ad_warehouse_id
						 * +"	and p.docstatus ='CO' and p.isActive='Y' "
						 * +"	and p.ad_client_id= "+AD_Client_ID +"	and p.AD_Org_ID= "+AD_Org_ID
						 * +"	and p.m_locator_id= "+M_Locator_ID
						 * +"	and  t.description='FlockInitialization'  and t.isprocessed='N' "
						 * +"	group by t.flock, p.pp_order_id, p.m_product_id, p.qtyordered,t.t_productiondata_id,pd.value "
						 * +"	order by t.flock, pd.value ";
						 */

				"SELECT" + " s.M_Product_ID, max(p.Value) as pcode, max(p.Name) as pname," + // 1.2.3
						" round(sum(s.qtyonhand),0) AS avlQty , " + // 4
						" sum (s.qtyonhand) as qtyonhand, " + // 5
						// -- Instance
						" s.M_AttributeSetInstance_ID, (select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id) as description"
						+ // 6,7
						",split_part((select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id),'_',1) as flock"
						+ // 8
							// " FROM M_Storage s"+
						" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" +
						// " LEFT OUTER JOIN M_AttributeSetInstance asi ON
						// (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
						// get filter by product category Bird
						// " INNER JOIN m_product_category pc ON (p.m_product_category_id
						// =pc.m_product_category_id AND pc.m_product_category_parent_id =1000058) "+
						// //Bird
						// " INNER JOIN m_product_category pc ON (p.m_product_category_id
						// =pc.m_product_category_id) "+
						" WHERE " +
						// get data by organization and location
						" s.AD_Org_ID=" + AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID + " "
						+ " AND s.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "
						+ "			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name IN ( 'BroilerGPGrowing','BroilerPGrowing','LayerPGrowing', 'LayerCGrowing') and ad_client_id = "
						+ AD_Client_ID + "			UNION "
						+ "			SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
						+ "			FROM included_m_product_category pcr, m_product_category pc "
						+ "			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
						+ "		SELECT m_product_category_id " + "		FROM included_m_product_category))::numeric[]) "
						+ " AND s.AD_Client_ID=" + AD_Client_ID
						+ " group by s.M_Product_ID ,s.M_AttributeSetInstance_ID" + " having sum(s.qtyonhand) > 0 "
						+ " order by pcode, flock";

		// System.out.println("HenHousing: sql-- "+sql);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				Integer day = Integer.valueOf(rs.getString(2).substring(3));
				line.add(0);// order_id
				line.add(rs.getString(8));// flock
				line.add(rs.getInt(1)); // product_id
				line.add(rs.getBigDecimal(4)); // availableQty
				line.add(day); // day
				line.add(rs.getInt(6)); // attribute
				line.add(0); // production_id
				data.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	
	private Timestamp getdatefromLastProductionDate(int productId, String flock, int m_Locator_ID,
			int m_attribtesetinstance_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp date = null;// new Timestamp(System.currentTimeMillis());

		// String sql = " select max(t_date)+1 from t_productiondata "
		String sql = "";
		// get all rows from transaction table
		sql = " select max(LastProductionDate) as MovDate , max(LastProductionDate)+1 from T_LastProductionDate  "
				+ " where  AD_Client_ID=" + AD_Client_ID 
				+ " AND M_Locator_ID="+ M_Locator_ID 
				+ " AND Flock='" + flock+"'" ;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				date = rs.getTimestamp(1);
				if (rs.getTimestamp(2) != null)
					nextdate = rs.getTimestamp(2);
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
			// System.out.println("-------------ex---------------"+e.getStackTrace());
		}
	
		return date;
	}
	/**
	 * Add Line to Display
	 * 
	 * @param M_Product_ID      product
	 * @param name              Product_name
	 * @param Available_BirdQty
	 * @param code              Product_value
	 * @param flock             flock no.
	 */
	Timestamp productionDate =null;
	String currentFlock = "";
	private void addDisplay(Vector productLine) {
		Vector line = new Vector();
		int product_id = Integer.valueOf(productLine.get(2) + "").intValue();
		MProduct product = new MProduct(Env.getCtx(), product_id, null);
		int day = Integer.valueOf(productLine.get(4) + "").intValue();
		String flock = productLine.get(1).toString();
		int order_id = Integer.valueOf(productLine.get(0) + "").intValue();
		int production_id = Integer.valueOf(productLine.get(6) + "").intValue();
		int m_attributesetinstance_id = Integer.valueOf(productLine.get(5) + "").intValue();
		BigDecimal availableQty = (BigDecimal) productLine.get(3);
		if (productionDate == null || flock.compareTo(currentFlock)!=0) {
			productionDate = getdatefromLastProductionDate(product_id, flock, M_Locator_ID,
					m_attributesetinstance_id);
			if (productionDate == null) {
				productionDate = getdatefromTransaction(product_id, flock, M_Locator_ID,
						m_attributesetinstance_id);
			}
			currentFlock=flock;
		}
		if (productionDate == null) {
			FDialog.error(m_WindowNo, form, "Last Production Date Not Found");
			return;
		}

		dateField.setValue(productionDate);
		// executeQuantityQuery(M_Locator_ID,ad_warehouse_id,AD_Org_ID,order_id,production_id,flock,product_id);
		// productLine.set(3, availableQty);

		productRow = FlockRows.newRow();
		boolean selected = true;
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addEventListener(Events.ON_CLICK, this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		Label labeldate = new Label(productionDate.toString().substring(0, 10));
		// labeldate.setWidth("15px");
		productRow.appendCellChild(labeldate, 2); // date

		m_productList.add(product_id);
		m_valueList.add(product.getValue());

		MPPOrder order = new MPPOrder(Env.getCtx(), order_id, get_TrxName());
		Label labelMO = new Label(order.getDocumentNo() + ""); // MO
		// productRow.appendCellChild(labelMO,1);

		// dateField.setValue(order.getDateStartSchedule());

		String pvalue = product.getValue();// .substring(0,(product.getValue().length())-3);
		// String str = String.format("%03d",day); // 001 (by day)
		Label label = new Label(pvalue);// +str); //value
		productRow.appendCellChild(label, 1);

		Label label1 = new Label(product.getName());
		productRow.appendCellChild(label1, 2); // name

		Label label2 = new Label(flock);
		productRow.appendCellChild(label2, 1); // flockno

		Label labeld = new Label(day + "");
		labeld.setValue(((day / 7)) + "W - " + ((day % 7))+ "D"); // week.day
		productRow.appendCellChild(labeld, 1); // day
		

		Label m_qty = new Label();
		m_qty.setValue(availableQty + "");
		m_qty.setWidth("50px");
		productRow.appendCellChild(m_qty, 2); // available qty
		m_qtyList.add(m_qty);
	} // addDisplay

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
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Qty = rs.getBigDecimal(1).subtract(rs.getBigDecimal(2));
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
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
			PreparedStatement pstmt = DB.prepareStatement(sql2.toString(), null);
			ResultSet rs = pstmt.executeQuery();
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
		return Qty;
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
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (isEntered) {
				FDialog.error(m_WindowNo, form, "Close This Window And Provide Entry Again ");
				return;
			} else {
				isEntered = true;
			}
			checkingStart();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	} // actionPerformed

	private String getNewName(String productName, boolean isAdult) throws Exception {
		String newProductName = "";
		int subStr2IntVal = 0;
		String subStr1 = "", subStr2 = "", subStr3 = "";
		String paddingString = "";
		try {
			subStr1 = productName.substring(0, 3);
			subStr2 = productName.substring(3, 6);
			subStr2IntVal = Integer.parseInt(subStr2);
			if (isAdult) {
				if (subStr2IntVal > 120) {
					paddingString = "999";
					newProductName = subStr1 + paddingString + subStr3;
				} else {
					newProductName = "youngBird";
				}
			} else {
				if (subStr2IntVal == 999) {
					newProductName = productName;
				} else {
					int nextVal = subStr2IntVal + 1;
					String nextValStr = "" + nextVal;
					char c = '0';
					paddingString = paddingString(nextValStr, 3, c, true);
					newProductName = subStr1 + paddingString + subStr3;
				}
			}

		} catch (Exception e) {
			System.out.println("e" + e.getMessage());
		}
		return newProductName;
	} //

	/**
	 ** pad a string S with a size of N with char C on the left (True) or on the
	 * right(flase)
	 **/
	public synchronized String paddingString(String s, int n, char c, boolean paddingLeft) {
		StringBuffer str = new StringBuffer(s);
		int strLength = str.length();
		if (n > 0 && n > strLength) {
			for (int i = 0; i <= n; i++) {
				if (paddingLeft) {
					if (i < n - strLength)
						str.insert(0, c);
				} else {
					if (i > strLength)
						str.append(c);
				}
			}
		}
		return str.toString();
	}

	int ProduceProductDay=0;
	private void checkingStart() throws Exception {
		boolean isOpen = isPeriodOpen();

		if (!isOpen) {
			FDialog.error(m_WindowNo, form, "Period is not opened yet,Can not continue(MOP/MCC).");
			isEntered = false;
			return;
		}

		Object org = orgField.getValue();
		if (org == null) {
			FDialog.error(m_WindowNo, form, "FillMandatory", "Select Organization");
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
			FDialog.error(m_WindowNo, form, "FillMandatory", "Select Warehosue.");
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
			FDialog.error(m_WindowNo, form, "FillMandatory", "Select Locator.");
			isEntered = false;
			return;
		}
		String givenProductList_msg = "<br><b><font size=2>Confirm Hen housing</font></b><br><table border='1'>"
				+ "<tr tr BGCOLOR='#87AFC7'><td><font size=1>Product</font></td><td><font size=1>Qty</font></td></tr>";

		/*
		 * int cnt=0; for(int loc=0;loc<m_selectionList.size();loc++) { //int loc=0;
		 * if(isSelectionSelected(m_selectionList.get(loc))) { cnt++; } } if(cnt<=0) {
		 * FDialog.error(m_WindowNo, form, "No data selected"); isEntered=false; return;
		 * }
		 */
		produced_product = 0;
		ProduceProductDay=0;
		produced_qty = Env.ZERO;
		boolean isokay = false;
		String Cat = "";
		String checkProductName = "";
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// for(int i=0;i<m_selectionList1.size();i++)
		int birdcount = 0;
		BigDecimal totalQty=Env.ZERO;
		for (int loc = 0; loc < m_selectionList.size(); loc++) {
			/*
			 * int loc=0; if(m_selectionList.contains(m_selectionList1.get(i))) { loc=
			 * m_selectionList.indexOf(m_selectionList1.get(i)); }
			 */
			if (isSelectionSelected(m_selectionList.get(loc))) {

				Vector productLine = (Vector) data.get(loc);
				int Product_ID = Integer.valueOf(productLine.get(2) + "").intValue();
				int day = Integer.valueOf(productLine.get(4) + "").intValue();
				MProduct prod = MProduct.get(Env.getCtx(), Product_ID);
				String productName = prod.getValue();
				String newName = "";
				newName = getNewName(productName, true);
				/*
				if (newName.equals("youngBird")) {
					FDialog.error(m_WindowNo, form, "Error", "Minimum age for adult bird is atleast 120 days.<br> Product:"
							+ prod.getValue() + "-" + prod.getName());
					isEntered = false;
					return;
				}
				*/
				Cat = prod.getM_Product_Category().getName();
				checkProductName=prod.getName();
				birdcount = birdcount + 1;
				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
				MAcctSchema as = acctschemas[0];
				
				// Rifat End
				BigDecimal reqQty = (BigDecimal) productLine.get(3);
				totalQty=totalQty.add(reqQty);
				BigDecimal isAvailqnty = Env.ZERO;
				int m_attributesetinstance_id = Integer.valueOf(productLine.get(5) + "").intValue();
				String flock = productLine.get(1) + "";
				isAvailqnty = checkqnty(prod.get_ID(),  AD_Org_ID, M_Locator_ID,
						ad_warehouse_id,m_attributesetinstance_id);

				if (isAvailqnty.compareTo(reqQty) < 0) {
					FDialog.error(m_WindowNo, "Error", "Insufficient inventory for " + prod.getValue() + "-" + prod.getName() + 
														",Can not continue."); 
					isEntered = false;
					return;

				}
				
				String value_999 = prod.getValue().substring(0, 3) + "999";
				int prod999_id = getProductID(value_999);
				
				ArrayList GetBirdList = getAllBird_ID(prod999_id, null);

				if (GetBirdList.size() > 0) {

					if (produced_product > 0 && isokay == true) {

						FDialog.error(m_WindowNo, "Error", "Multiple bom product found for next product"); // dispose();
						isEntered = false;
						return;

					}

					if (produced_product <= 0) {
						ProduceProductDay=day;
						produced_product = prod999_id;
						// sendqty=sendqty.subtract(mortalityqty);
						// BigDecimal Inputqty = getbomInputQty(Product_ID,produced_product );
						// BigDecimal ratio = new
						// BigDecimal(1.0000000000).divide(Inputqty,10,BigDecimal.ROUND_FLOOR);
						produced_qty = reqQty;
						loc_produced = loc;
						int attribute_id = Integer.valueOf(productLine.get(5) + "").intValue();
						prev_attr_ID = attribute_id;
						isokay = true;
						if(ProduceProductDay<1) {
							FDialog.error(m_WindowNo, form, "Error", "Adult Bird Growing Days Not Found. <br> Product:"
									+ prod.getValue() + "-" + prod.getName());
							isEntered = false;
							return;
						}

					}
				}
				String value = prod.getValue();
				String pvalue = value.substring(0, (value.length()) - 3) + "999";
				int CM_Product_ID = getProductID(pvalue);
				MProduct coProd = new MProduct(Env.getCtx(), CM_Product_ID, get_TrxName());
				if (coProd.get_ID() > 1) {
					String costingMethod = coProd.getCostingMethod(as);
					if (costingMethod == null) {
						throw new AdempiereException(
								"No Costing Method For Product: " + coProd.getValue() + "-" + coProd.getName());
					}
					if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
						throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "
								+ coProd.getValue() + "-" + coProd.getName());
					}
					int M_AttributeSet_ID = coProd.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {
						throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: " + prod.getValue()
								+ "-" + prod.getName() + " <br> Please contact with IT dept.");
					}
					if (coProd != null && coProd.get_ID() > 1 && coProd.isItem()) {
						BigDecimal cost = getCurrentcost(coProd, null);
						if (cost.signum() != 1) {
							throw new AdempiereException(
									"Product Standard Cost (Cost Element=Material) Not found. Product: "
											+ coProd.getValue() + "-" + coProd.getName());
						}
					}
				}
				

				givenProductList_msg = givenProductList_msg + "<tr ><td><font size=-1>" + prod.getValue() + "_"
						+ prod.getName() + "</font></td><td><font size=-1>" + reqQty + "</font></td></tr>";
			}
		}
		givenProductList_msg = givenProductList_msg + "<tr BGCOLOR='#48d229'>" + "<td><font size=2><font size=-1>" + " " 
				+ "Total Bird Qty" + "</font></td><td><font size=-1>" + totalQty + "</font></td></tr>";
//		if (Cat.compareTo("BroilerGPGrowing") == 0) { // rifat blocked 31 Aug
//			if (birdcount != 4) {// BroilerGPGrowing
//				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 4 For GPGrowing");
//				isEntered = false;
//				return;
//			}
//		} else if (Cat.compareTo("BroilerGPChick") == 0) {
//			if (birdcount != 4) {// BroilerGPChick
//				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 4 For GPGrowing");
//				isEntered = false;
//				return;
//			}
//		}
		if (Cat.compareTo("BroilerGPGrowing") == 0) {// rifat Added 31 Aug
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
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 4 For GPGrowing");
				isEntered = false;
				return;
			}
		} else if (Cat.compareTo("LayerPGrowing") == 0) {
			if (birdcount != 2) {// BroilerPGrowing
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 4 For LayerPGrowing");
				isEntered = false;
				return;
			}
		} else if (Cat.compareTo("BroilerPChick") == 0) {
			if (birdcount != 2) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 2 For PChick");
				isEntered = false;
				return;
			}
		} else if (Cat.compareTo("BroilerCGrowing") == 0) {
			if (birdcount != 1) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 1 For BroilerCGrowing");
				isEntered = false;
				return;
			}
		} else if (Cat.compareTo("BroilerCChick") == 0) {
			if (birdcount != 1) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 1 For BroilerCChick");
				isEntered = false;
				return;
			}
		} else if (Cat.compareTo("LayerCChick") == 0) {
			if (birdcount != 1) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 1 For LayerCChick");
				isEntered = false;
				return;
			}
		} else if (Cat.compareTo("LayerCGrowing") == 0) {
			if (birdcount != 1) {// BroilerPChick
				FDialog.info(m_WindowNo, form, "Total Bird Product Line Should be 1 For LayerCGrowing");
				isEntered = false;
				return;
			}
		} else {
			FDialog.info(m_WindowNo, form, "Bird catagory Unknown");
			isEntered = false;
			return;
		}
		givenProductList_msg = givenProductList_msg + "</table>";

		if (produced_product <= 0) {

			FDialog.info(m_WindowNo, form, "No produced product found");
			isEntered = false;
			return;
		} else {

			MProduct prod = MProduct.get(Env.getCtx(), produced_product);

			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
			MAcctSchema as = acctschemas[0];

			int aa = prod.getM_Product_Category_ID();
			if (prod.get_ID() > 1) {
				String costingMethod = prod.getCostingMethod(as);

				if (costingMethod == null) {
					throw new AdempiereException(
							"No Costing Method For Product: " + prod.getValue() + "-" + prod.getName());
				}
				if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
					throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "
							+ prod.getValue() + "-" + prod.getName());
				}
				int M_AttributeSet_ID = prod.getM_AttributeSet_ID();
				if (M_AttributeSet_ID < 1) {
					throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: " + prod.getValue()
							+ "-" + prod.getName() + " <br> Please contact with IT dept.");
				}
				if (prod != null && prod.get_ID() > 1 && prod.isItem()) {
					BigDecimal cost = getCurrentcost(prod, null);
					if (cost.signum() != 1) {
						throw new AdempiereException(
								"Product Standard Cost (Cost Element=Material) Not found. Product: " + prod.getValue()
										+ "-" + prod.getName());
					}
				}
			}

		}

		if (produced_qty.compareTo(Env.ZERO) <= 0) {

			FDialog.info(m_WindowNo, form, "No produced qty found");
			isEntered = false;
			return;
		}

		if (data.size() > 0) {
			try {
				FDialog.ask(m_WindowNo, form, givenProductList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							henHoused();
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
	
	

	private void henHoused() {
		isCommit = true;
		info = "";
		Timestamp now = new Timestamp(System.currentTimeMillis());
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
			trx = Trx.get(Trx.createTrxName("Hen Housing"), true);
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
				CreatePPOrderIssueAndReceipt crt = new CreatePPOrderIssueAndReceipt();
				// int PP_Order_ID=0;
				productBCList.clear();
				// for(int i=0;i<m_selectionList1.size();i++)
				DocData.clear();

				MProduct p_product = new MProduct(Env.getCtx(), produced_product, get_TrxName());
				int MO_AttributeSetInstanceID = createAttributeset(p_product, p_product.getAttributeSet(), prev_attr_ID,
						DateTrx, get_TrxName(),ProduceProductDay);

				int PP_Order_ID = createMO(produced_product, produced_qty, crt, DateTrx, MO_AttributeSetInstanceID,
						get_TrxName());

				if (PP_Order_ID <= 0&& isCommit) {
					isCommit = false;
					info = info +" Manufacturing Order not created";

				} else {

					for (int loc = 0; loc < m_selectionList.size() && isCommit; loc++) {
						// int loc=0;
						issueData.clear();
						/*
						 * if(m_selectionList.contains(m_selectionList1.get(i))) { loc=
						 * m_selectionList.indexOf(m_selectionList1.get(i));
						 */

						if (isSelectionSelected(m_selectionList.get(loc)) && isCommit) {
							// if(isCommit){
							// DocData.clear();
							Vector productLine = (Vector) data.get(loc);
							int M_Product_ID = Integer.valueOf(productLine.get(2) + "").intValue(); // issue
							MProduct issueProd = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());// issue
							BigDecimal Order_Qty = (BigDecimal) productLine.get(3);// qty
							int attribute_id = Integer.valueOf(productLine.get(5) + "").intValue();
							BigDecimal isAvailqnty = checkqnty(issueProd.get_ID(), AD_Org_ID, M_Locator_ID,
									ad_warehouse_id,attribute_id);

							if (isAvailqnty.compareTo(Order_Qty) < 0) {
								isCommit = false;
								info = info +"Insufficient inventory for " + issueProd.getValue() + "-" + issueProd.getName() + 
																	",Can not continue."; 
							}
							if(isCommit) {
								int order_id = Integer.valueOf(productLine.get(0) + "").intValue();// MO
								String value = issueProd.getValue();
								String flock = productLine.get(1) + "";
								int day = Integer.valueOf(productLine.get(4) + "").intValue();
								String pvalue = value.substring(0, (value.length()) - 3) + "999";
								int CM_Product_ID = getProductID(pvalue);
								MProduct coProd = new MProduct(Env.getCtx(), CM_Product_ID, get_TrxName());// issue

								if (CM_Product_ID != produced_product) {

									Vector<Object> line = new Vector<Object>();
									line.add(CM_Product_ID);
									line.add(Order_Qty.negate());
									int attr_ID = createAttributeset(coProd, coProd.getAttributeSet(), attribute_id,
											DateTrx, get_TrxName(),day);
									line.add(attr_ID);
									DocData.add(line);

									Vector<Object> line2 = new Vector<Object>();
									line2.add(M_Product_ID);
									line2.add(Order_Qty);
									line2.add(attribute_id);
									DocData.add(line2);

								} else {

									Vector<Object> line = new Vector<Object>();
									line.add(M_Product_ID);
									line.add(Order_Qty);
									line.add(attribute_id);
									DocData.add(line);
								}

								X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), 0, get_TrxName());
								Production.setT_Date(DateTrx);

								Production.setM_Product_ID(coProd.getM_Product_ID());
								Production.setQty(Order_Qty); // available = qty-(move+moratality+sale)
								Production.setMortalityQty(Env.ZERO);
								Production.setAD_Org_ID(AD_Org_ID);
								Production.setDescription("HenHoused");
								Production.setisProcessed(true);
								Production.setDay(day);
								Production.setPP_Order_ID(PP_Order_ID);
								Production.setFlock(flock);
								Production.setM_Locator_ID(M_Locator_ID);
								Production.setM_AttributeSetInstance_ID(attribute_id);
								Production.setM_Product000_ID(M_Product_ID);
								if (!Production.save()) {
									isCommit = false;
									info = info +" X_T_ProductionData not created";
								}
							}
						}
					}

					// ====================
					if (DocData.size() > 0 && isCommit && PP_Order_ID > 0) {
						MPPOrder order = new MPPOrder(Env.getCtx(), PP_Order_ID, get_TrxName());
						isCommit = crt.saveIssue2(get_TrxName(), order, 0, M_Locator_ID, ad_warehouse_id, Env.ZERO,
								DateTrx, DocData, 0);
						if (isCommit == false) {
							info = info + "co_product not issued";
						}
					}

					// close MO
					if (isCommit && PP_Order_ID > 0) {

						MPPOrder forder = new MPPOrder(Env.getCtx(), PP_Order_ID, get_TrxName());

						int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
						int prod_ID = forder.getM_Product_ID();
						MProduct product1 = new MProduct(Env.getCtx(), prod_ID, get_TrxName());// issue
						
						// Rifat End

						if (forder.getDocStatus().equals("CO")) {
							isCommit = crt.createReceipt(get_TrxName(), forder, M_Locator_ID, forder.getM_Product_ID(),
									forder.getM_AttributeSetInstance_ID(), forder.getQtyOrdered(), DateTrx);
							info = "MFG No: " + forder.getDocumentInfo();
						} else {
							isCommit = false;
						}
					}

				}

				if (isCommit == true) {
					trx.commit();
					isSave = true;
					FDialog.info(m_WindowNo, form, "Hen Received. " + info);
					if (trx != null) {
						trx.close();
						set_TrxName(null);
					}
				} else {
					isCommit = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					String lastError = CLogger.retrieveErrorString("");
					String retMsg = info +lastError
							+ "<br><font color=red><br>Production Not Saved. Please try again\n.</font>";
					FDialog.error(m_WindowNo, "Error", "" + retMsg);
				}
			} else {
				System.out.println("Error :Transaction " + trx.getTrxName() + " is unable to Active.Please try again.");
				info = info + "<font color=red>Error :Transaction: " + trx.getTrxName()
						+ " is unable to Active.Please try again.</font>";
				isSave = false;
			}
		} catch (Exception ex) {
			System.out.println("Production order exception " + ex.getMessage());
			info = "<font color=red> Error :Production  Not Saved.Plese Give entry Again.</font>";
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

	private int getInitailizeFLockInfo(int order_id, int aD_Org_ID, int ad_warehouse_id, int m_Locator_ID, String flock,
			int M_Product_ID, int attribute_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int id = 0;
		String sql = "  select t_productiondata_id from "
				+ " t_productiondata t join pp_order p on(p.pp_order_id=t.pp_order_id)" + " where t.pp_order_id="
				+ order_id + " and t.description ='FlockInitialization' " + " and t.flock='" + flock + "'"
				+ " and t.m_product_id= " + M_Product_ID + " and p.ad_org_id= " + aD_Org_ID + " and p.m_warehouse_id="
				+ ad_warehouse_id + " and p.m_locator_id= " + m_Locator_ID + " and t.m_attributesetinstance_id = "
				+ attribute_id;

		// System.out.println("getProductionInfo
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				id = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return id;
	}

	private BigDecimal checkqnty(int xid, int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id, int attributeset_id) {
		BigDecimal qnty = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select sum(coalesce(" + " qtyonhand ,0)) AS avlQty " + " from m_storageonhand "
				+ " where m_product_id = " + xid + " and m_locator_id = " + M_Locator_ID + " and ad_org_id = "
				+ AD_Org_ID + "  and m_attributesetinstance_id=" + attributeset_id;

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				qnty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (qnty == null) {
			return Env.ZERO;
		}
		return qnty;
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
					// && (m_selectionList1.size()>0) && (data.size()>0))
					&& (data.size() > 0)) {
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
			boolean selected = isSelectionSelected(source);
			if (selected) {
				// m_selectionList1.add(source);
			} else {
				/*
				 * if (m_selectionList1.contains(source)){ m_selectionList1.remove(source); }
				 */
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

		// System.out.println("value Change::"+value);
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
		FlockField.removeAllItems();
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
		/*
		 * String sql = "" +"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
		 * "WHERE  M_Warehouse_ID="+wareHouseId +" ORDER BY Value";
		 */
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		/*
		 * String sql = " select distinct( p.M_Locator_ID), l.value "
		 * +" from t_productiondata t join pp_order p "
		 * +"	 on(t.pp_order_id= p.pp_order_id) "
		 * +" join m_locator l on(l.m_locator_id=p.m_locator_id) "
		 * +" where  p.docstatus='CO' and p.isActive='Y'  and p.ad_client_id="
		 * +AD_Client_ID +" and  l.M_Warehouse_ID="+wareHouseId +" order by l.value";
		 */
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE  M_Warehouse_ID=" + wareHouseId + ""
				+ " and value like '%Shed%'" + "  order by value ";// +" and istransit ='N' ";
		// System.out.println("sql"+sql);;
		return DB.getKeyNamePairs(sql, true);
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

	private int getProductID(String pvalue) {
		int id = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "SELECT  m_product_id FROM m_product  WHERE AD_Client_ID=" + AD_Client_ID + " AND value='" + pvalue
				+ "'";
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				id = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		return id;
	}

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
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

	public BigDecimal getCurrentcost(MProduct mp, String trxName) {
		//
		int M_CostElement_ID = DB.getSQLValue(trxName,
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ mp.getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			throw new AdempiereException(Msg.getMsg(trxName, "Cost Element Material Not Found"));
		}
		BigDecimal cost = Env.ZERO;
		String sql = "select coalesce((currentcostprice+currentcostpricell),0) from M_cost" + " where  ad_client_id = "
				+ mp.getAD_Client_ID() + " and ad_org_id=" + AD_Org_ID + " and m_product_id= " + mp.getM_Product_ID()
				+ " and M_CostElement_ID=" + M_CostElement_ID;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, trxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		return cost;
	}

	public static ArrayList getAllBird_ID(int product_ID, String trxName) {
		ArrayList data = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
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
						+ " where bom.M_Product_ID =  " + product_ID + " and bom.AD_Client_ID=" + AD_Client_ID
						+ " AND ln.componenttype='CO' and ln.isActive ='Y' " + " order by ln.m_product_id ";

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
	Timestamp nextdate = null;
	private Timestamp getdatefromTransaction(int productId, String flock, int m_Locator_ID,
			int m_attribtesetinstance_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp date = null;// new Timestamp(System.currentTimeMillis());

		// String sql = " select max(t_date)+1 from t_productiondata "
		String sql = "";
		// get all rows from transaction table
		sql = " select " + " min(MovementDate) as MovDate ,  min(MovementDate)+1 from "
				+ " m_transaction  where  AD_Client_ID=" + AD_Client_ID + " AND M_Locator_ID="
				+ M_Locator_ID + " AND M_Product_ID=" + productId + " AND m_attributesetinstance_id ="
				+ m_attribtesetinstance_id + " AND  movementqty >0 "
				+ " group by m_product_id ,m_attributesetinstance_id";
		System.out.println("getTransactionInfoForGrowing sql" + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				date = rs.getTimestamp(1);
				if (rs.getTimestamp(2) != null)
					nextdate = rs.getTimestamp(2);
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
			// System.out.println("-------------ex---------------"+e.getStackTrace());
		}
	
		return date;
	}

	// --------Ayesha
	private int createAttributeset(MProduct bproduct, MAttributeSet mAttributeSet1, int attributeOf_000_ID,
			Timestamp DateTrx, String trxname,int Day) {

		MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(Env.getCtx(),attributeOf_000_ID,trxname);
		StringTokenizer st = new StringTokenizer(mAttributeSetInstance.getDescription(),"_");
		int count=0;
		//flock number of 000
		String flock="";
		while(st.hasMoreTokens()) 
		{
			if(count==0)
			{
				flock = st.nextToken();
				count++;
				break; 
			}
		}

		MAttributeSet mAttributeSet=bproduct.getAttributeSet();
		MAttributeInstance mAttributeInstance=null;
		int M_AttributeSetInstance_ID=0;
		MAttributeSetInstance new_mAttributeSetInstance=new MAttributeSetInstance(Env.getCtx(),M_AttributeSetInstance_ID,trxname);
		boolean m_changed=false;

		String desc=flock;

		if(M_AttributeSetInstance_ID==0 && mAttributeSet != null) {

			if(mAttributeSet.isGuaranteeDate())
			{					
				desc=desc+"_"+Day+"_"+DateTrx.toString().substring(0, 11);

				MAttributeSetInstance mAttributeSetInstance1=new MAttributeSetInstance(Env.getCtx(),0,trxname);
				mAttributeSetInstance1.setDescription(desc);				
				mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
				mAttributeSetInstance1.setGuaranteeDate(DateTrx);
				mAttributeSetInstance1.save();
				M_AttributeSetInstance_ID=mAttributeSetInstance1.getM_AttributeSetInstance_ID();


			}else {
				isCommit=false;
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
		// System.out.println("asiList::::sql::"+sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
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
			rs.close();
			pstmt.close();
			if (desc.startsWith("_")) {
				desc = desc.substring(1);
			}

			v = new Vector();
			v.add(0, desc);
			v.add(1, vList);
		} catch (Exception e) {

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
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "SELECT m_attributevalue_id " + " FROM  m_attributevalue " + " WHERE M_Attribute_ID="
				+ M_Attribute_ID + "" + " AND value ='" + val + "' " + "";
		// System.out.println("sql::"+sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				m_attributevalue_id = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return m_attributevalue_id;
	}
	boolean isCommit = true;
	private int createMO(int MO_Product_ID, BigDecimal Order_Qty, CreatePPOrderIssueAndReceipt crt, Timestamp DateTrx,
			int attributesetinstance_id, String trxName) {
		int PP_Order_ID = 0;
		if(!isCommit) {
			return PP_Order_ID;
		}
		int S_Resource_ID = 0;
		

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
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				resource_id = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		return resource_id;
	}

}
