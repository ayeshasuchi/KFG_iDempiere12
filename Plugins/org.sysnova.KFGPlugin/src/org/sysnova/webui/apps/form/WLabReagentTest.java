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
 * 	WLabReagentTest
 *  * This class represents the Lab Test Form 
 *
 * The form is comprised of two parts.
 * The upper portion is used for design view
 * The lower portion is used for different functionalities.
 * 		1.
 * 		2.
 * 
 * 
 * @author	Khalid Hasan
 * @date	June 23 , 2025
*/

package org.sysnova.webui.apps.form;

import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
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
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MCurrency;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.X_M_Inventory;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.X_T_Lab_Reagent_Sales;
import org.sysnova.model.X_T_Lab_Reagent_Sales_Line;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;

public class WLabReagentTest implements IFormController, EventListener<Event>, ValueChangeListener {
	private CustomForm form = new CustomForm();
	private static CLogger log = CLogger.getCLogger(WSalesToAgent.class);
	int m_WindowNo = form.getWindowNo();

	/** Other parameters */
	Trx trx = null;
	Properties ctx = Env.getCtx();

	String trxName = "LabReagentTest";

	private WEditor orgField;
	private WSearchEditor bpartnerSearch = null;
	private WDatetimeEditor dateTimeField = new WDatetimeEditor();
	private Checkbox inHouseCheckbox;
	private Textbox testQtyField = new Textbox();
//    private Textbox discountField ;

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	// Labels
	Label orgLabel = new Label();
	Label warehouseLabel = new Label();
	Label locatorLabel = new Label();

	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Listbox testNameField = new Listbox();
//    private Listbox productList = new Listbox();

	private Label dateLabel = new Label();
	private Label testNameLabel = new Label();
	private Label qtyLabel = new Label();
	private Label customerNameLabel = new Label();
	private Label customerAddressLabel = new Label();
	private Label descLabel = new Label();
	private Label breedDescLabel = new Label();

	private Textbox desc;
	private Textbox customerNameField = new Textbox();
	private Textbox customerAddressField = new Textbox();
	private Textbox discountField;
	private Textbox breedDescField = new Textbox();

	Panel parameterPanel = new Panel();

	/** List of all selected components */
	private ArrayList m_selectionList = new ArrayList();

	/** List of test name product list */
	private ArrayList<KeyNamePair> testNameList = new ArrayList();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	/** List of Sales quantities */
	private ArrayList<Textbox> m_SalesQtyList = new ArrayList<Textbox>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();

	/** List of attribute set of Product */
	private ArrayList attributeset = new ArrayList();

	// Store the component id and total qty map
	private HashMap<Integer, BigDecimal> CompConsumedQtyIdMap = new HashMap<>();
	// Store the component identical textbox and individual qty map
	private final Map<Textbox, BigDecimal> previousQtyMap = new HashMap<>();

	private ArrayList<Vector<Object>> testComponentList = new ArrayList<>();

	int statusID = 0;
	private int AD_Org_ID = 0;
	private int M_Warehouse_ID = 0;
	private int M_Locator_ID = 0;
	int m_C_BPartner_ID = 0;
	boolean isSave = false;
	boolean isEntered = false;
	private String info = "";

	private StatusBarPanel statusBar = new StatusBarPanel();
	Panel productListPanel = new Panel();
	Panel pricePanel = new Panel();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;
	Row productColRow = null;

	Grid priceLayout = new Grid();
	Rows priceRows = priceLayout.newRows();
	Row priceRow = null;
	Row priceColRow = null;

	int m_c_invoice_id = 0; // Added by Khalid || 31, Aug, 2025

	int m_T_Lab_Reagent_Sales_ID = 0;

	// To store the group of test, component and quantity obj
	public class TestInfo {
		private int id;
		private String name;
		private BigDecimal price;

		public TestInfo(int id, String name, BigDecimal price) {
			this.id = id;
			this.name = name;
			this.price = price;
		}

		// Getters
		public int getId() {
			return id;
		}

		public String getName() {
			return name;
		}

		public BigDecimal getPrice() {
			return price;
		}

		// Setters
		public void setId(int id) {
			this.id = id;
		}

		public void setName(String name) {
			this.name = name;
		}

		public void setPrice(BigDecimal price) {
			this.price = price;
		}
	}

	class TestComponentGroup {
		TestInfo test;
		BigDecimal quantity;
		ArrayList<Vector<Object>> components;
		BigDecimal discountPercent = BigDecimal.ZERO;
		private BigDecimal netPrice;

		public TestComponentGroup(TestInfo test, BigDecimal quantity, ArrayList<Vector<Object>> components,
				BigDecimal netPrice) {
			this.test = test;
			this.quantity = quantity;
			this.components = components;
			this.netPrice = netPrice;
		}

		public TestComponentGroup() {
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null || getClass() != obj.getClass())
				return false;
			TestComponentGroup that = (TestComponentGroup) obj;
			return test.getId() == that.test.getId();
		}

		@Override
		public int hashCode() {
			return test.getId();
		}
	}

	private ArrayList<TestInfo> testList = new ArrayList<>(); // Store the list of available tests.
	private ArrayList<TestComponentGroup> testComponentGroups = new ArrayList<>(); // Stores all added test related info

	// Constructor
	public WLabReagentTest() {
		log.info("");

		form.setTitle("Lab Reagent Test");
		form.setWidth("100%");
		form.setHeight("100%");

		// Create a main window or panel
		Window window = new Window();

		// Add components to the window
		window.appendChild(grpSelectionPanel);
		window.appendChild(confirmPanel);

		// Add window to form
		form.appendChild(window);

		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			int StatusID = getStatusID();
			if (StatusID == 0) {
				createSelectionPanel();
			} else if (StatusID == 1) {
				createSelectionPanel1();
			} else if (StatusID == 2) {
				createSelectionPanel2();
			}

			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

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

		if (m_SalesQtyList != null)
			m_SalesQtyList.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
	}

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");

		MLookup orgL = MLookupFactory.get(ctx, m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(ctx, m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

		dateTimeField.setValue(new Timestamp(System.currentTimeMillis()));

		int status_id = 0;

		if (AD_Org_ID > 0) {
			KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
		}

		if (AD_Org_ID != 0) {
			status_id = 0;
		} else {
			String sms = "Login with * org?";
			FDialog.warn(m_WindowNo, sms, "Error");
			SessionManager.getAppDesktop().closeActiveWindow(); // Not working(attempted to close the form.)
			return;
		}

		setStatusID(status_id);
	}

	private void createSelectionPanel() {
		Label bpartnerLabel = new Label("Business Partner");
		Label orgLabel = new Label("Org");

		Caption caption = new Caption("Lab Reagent Test");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

//		grpSelectionPanel.setWidth("100%");
//		grpSelectionPanel.setHeight("32%");
//		grpSelectionPanel.setStyle("width: 100%; height: 100%;");
//		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		parameterLayout.setStyle("background:   #d7ecff");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		// For Organization Field and Label
		orgLabel.setValue("Org");
		row1.appendCellChild(orgLabel, 1);
//		orgField.addValueChangeListener(this);
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgField.getComponent(), 2);

		// For Warehouse Field and Label
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);

		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}

		warehouseLabel.setValue("Warehouse");
		row1.appendCellChild(warehouseLabel, 1);
//		wareHouseField.setStyle("width:180px");
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(wareHouseField, 2);

		// For Label, Field and List of Locators
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		KeyNamePair[] locatorKeyNamePair = getLocators("0");

		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
//		locatorField.setStyle("width:220px");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1.setStyle("background:   #d7ecff");

		row1 = rows.newRow();

		// For Date label and field.
		dateLabel.setValue("Test Date");
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateTimeField.getComponent(), 2);

		// For test list label and field.
		testNameLabel.setValue("Test Name");
		row1.appendCellChild(testNameLabel, 1);
		testNameField.setRows(1); // Changed from 3 to 1 for drop-down
		testNameField.setMold("select");
//		testNameField.setStyle("width:220px");
		testNameField.setTooltiptext("Select test name");
		testNameField.setMultiple(false); // for single selection
		testNameField.setVisible(true);
		row1.appendCellChild(testNameField, 2);
		testNameField.addEventListener(Events.ON_SELECT, this);

		qtyLabel.setValue("Quantity: ");
//		testQtyField.setStyle("width:100px");
		testQtyField.setTooltiptext("Enter quantity");
		testQtyField.addEventListener(Events.ON_CHANGE, this);
		row1.appendCellChild(qtyLabel, 1);
		row1.appendCellChild(testQtyField, 2);

		row1.setStyle("background:   #f0f8ff");

		row1 = rows.newRow();
		row1.appendCellChild(bpartnerLabel, 1);
		bpartnerSearch.setReadWrite(false);
		row1.appendCellChild(bpartnerSearch.getComponent(), 1);

//		row1.appendCellChild(inHouseLabel, 1);
		inHouseCheckbox = new Checkbox();
		inHouseCheckbox.setChecked(false);
		inHouseCheckbox.setLabel("In-House?");
		inHouseCheckbox.setStyle("Width: 10px");
		inHouseCheckbox.addEventListener(Events.ON_CHECK, this);
		row1.appendCellChild(inHouseCheckbox, 1);

		customerNameLabel.setValue("Customer Name:");
		row1.appendCellChild(customerNameLabel, 1);
		row1.appendCellChild(customerNameField, 2);
//		customerNameField.setStyle("width:200px");
		customerNameField.setDisabled(false);

		customerAddressLabel.setValue("Customer Address:");
		row1.appendCellChild(customerAddressLabel, 1);
		customerAddressField = new Textbox();
		customerAddressField.setStyle("width:50%");
		customerAddressField.setDisabled(false);
		row1.appendCellChild(customerAddressField, 2);

		row1.setStyle("background:   #d7ecff");

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();

		row1 = rows.newRow();
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("left:0%; width:99%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 4);

		breedDescLabel.setValue("Breed Details");
		row1.appendCellChild(breedDescLabel, 1);
		breedDescField.setStyle("width:99%");
		breedDescField.setMultiline(true);
		row1.appendCellChild(breedDescField, 3);

		row1.setStyle("background:   #f0f8ff");

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);

	}

	private void createSelectionPanel1() {
		// Implementation for your selection layout for status 1
	}

	private void createSelectionPanel2() {
		// Implementation for your selection layout for status 2
	}

	private void createMainPanel() {
		log.config("Creating main panel");
		form.getChildren().clear();

		// Clear temporary lists
		m_selectionList.clear();
		m_productList.clear();
		m_AvlQtyList.clear();
		m_SalesQtyList.clear();
//	    CompConsumedQtyIdMap.clear();//Clear previous list

		grpSelectProd.getChildren().clear();

		// Initialize UI components
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.appendChild(statusBar);
		form.setBorder("normal");

		// Add title
		Caption title = new Caption("Test Details");
		grpSelectProd.appendChild(title);
		grpSelectProd.setStyle("height:58%; overflow:auto; position:absolute; width:99%");

		confirmPanel.setStyle("position: absolute; bottom: 2%; right: 1%; border: normal; overflow: auto;");

		// Add Both Panels
		grpSelectProd.appendChild(productListPanel);
		grpSelectProd.appendChild(pricePanel);

		// ==================== Component List Panel=========================
		productListPanel.getChildren().clear();
		productListPanel.setWidth("56%");
		productListPanel.setStyle(
				"padding: 5px; height:85%; width:58%;position:absolute; overflow:auto; border: 1px solid #ddd");

		Label componentListLabel = new Label("Component List");
		componentListLabel.setStyle("font-size: 13px; font-weight: bold;");
		productListPanel.appendChild(componentListLabel);

		// Initialize product grid
		productLayout = new Grid();
		productLayout.setWidth("100%");
		productLayout.setStyle("border: normal");
		productListPanel.appendChild(productLayout);

		// ==================== Pricing Details Panel=========================
		pricePanel.getChildren().clear();
		pricePanel.setWidth("43%");
		pricePanel.setStyle("padding: 5px; height:100%;float: right; width:58%; overflow:auto; border: 1px solid #ddd");

		// Pricing title
		Label pricePanelLabel = new Label("Pricing Details");
		pricePanelLabel.setStyle("font-size: 13px; font-weight: bold;");
		pricePanel.appendChild(pricePanelLabel);

		// Initialize pricing grid
		priceLayout = new Grid();
		priceLayout.setWidth("100%");
		priceLayout.setStyle("border: normal");
		pricePanel.appendChild(priceLayout);

		// Get current field values
		Object orgFieldValue = orgField.getValue();
		ListItem warehouse = wareHouseField.getSelectedItem();
		ListItem locatorItem = locatorField.getSelectedItem();

		// Validate org, warehouse and locator
		boolean isValid = (orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorItem != null)
				&& (warehouse != null);

		if (isValid) {
			// Update IDs from fields
			AD_Org_ID = Integer.parseInt(orgFieldValue.toString());
			M_Warehouse_ID = ((KeyNamePair) warehouse.getValue()).getKey();
			M_Locator_ID = ((KeyNamePair) locatorItem.getValue()).getKey();

			if (AD_Org_ID > 0 && M_Locator_ID > 0) {
				// Initialize product rows
				productRows = productLayout.newRows();
				// Add all test component groups
				for (TestComponentGroup group : testComponentGroups) {
					addTestGroupHeader(group);
					addTestComponentLines(group.components, group.quantity, group.test.id);
				}
				// Update pricing panel
				updatePricingPanel();

				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", false);
			}
		} else {
			confirmPanel.setEnabled("Ok", false);
		}
	}

	private void addTestGroupHeader(TestComponentGroup group) {
		Row row = productRows.newRow();
		String headerText = group.test.getName() + " (Qty: " + group.quantity + ", Price Per Unit: "
				+ group.test.getPrice() + " Tk)";
		Label testHeader = new Label(headerText);
		testHeader.setStyle("font-weight:bold; color:blue");
		row.appendCellChild(testHeader, 9);
		row.setStyle("background:   #b4f9fa");
	}

	private void addTestComponentLines(ArrayList<Vector<Object>> components, BigDecimal quantity, int testId) {
		// as there could be multiple test with similar product we are passing test id
		// here
		if (testComponentGroups != null && testComponentGroups.size() > 0) {
			productColRow = productRows.newRow();
			productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

			Label t = new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);

			t = new Label("Component Name");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 4);

			t = new Label("Std Qty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);

			t = new Label("UOM");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);

			t = new Label("Consumed Qty");

			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 2);

			grpSelectProd.appendChild(productListPanel);
			productListPanel.appendChild(productLayout);
		}

		for (Vector<Object> component : components) {
			addTestComponentLine(component, quantity, testId);
		}
	}

	private void addTestComponentLine(Vector componentLine, BigDecimal quantity, int testId) {
		String uomSymbol = "";
		String standardQty = "";

		// Get the component info array
		Object[] componentInfo = (Object[]) componentLine.get(1);
		int productId = (Integer) componentInfo[0]; // =========productId position 1
		String displayName = (String) componentInfo[1]; // =========displayName position1

		// Get other component data
		standardQty = componentLine.get(2).toString(); // =========standardQty position 2
		uomSymbol = (String) componentLine.get(3); // =========uomSymbol position 3

		// Calculate consume quantity
		BigDecimal standard = new BigDecimal(standardQty);
		BigDecimal consumeQty = standard.multiply(quantity);

		// Pass both ID and display name
		addTestComponentDisplay(productId, displayName, standard, uomSymbol, consumeQty, testId);
	}

	private void addTestComponentDisplay(int productId, String displayName, BigDecimal standardQty, String uomSymbol,
			BigDecimal consumeQty, int testId) {
		productRow = productRows.newRow();

		// Checkbox
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		// Component Name
		Label label = new Label(displayName);
		label.setTooltiptext(displayName);
		productRow.appendCellChild(label, 4);
		m_productList.add(productId);

		// Standard Qty
		Label labelStandardQty = new Label(standardQty.toString());
		productRow.appendCellChild(labelStandardQty, 1);

		// UOM
		Label labelUOM = new Label(uomSymbol);
		productRow.appendCellChild(labelUOM, 1);

		// Quantity Field
		Textbox consumeQtyField = new Textbox();
		consumeQtyField.setValue(consumeQty.toString());
		consumeQtyField.setWidth("70px");
		consumeQtyField.setEnabled(true);
		productRow.appendCellChild(consumeQtyField, 2);

		// Handle consumed qty changes
		consumeQtyField.addEventListener(Events.ON_CHANGE, e -> {
			try {
				// Initialize prevQty outside the loops so it's accessible in catch block
				BigDecimal prevQty = BigDecimal.ZERO;

				String rawInput = consumeQtyField.getValue();

				// Null or empty input check
				if (rawInput == null || rawInput.trim().isEmpty()) {
					FDialog.warn(m_WindowNo, form, "Warning", "Quantity of " + displayName + "cannot be empty");
					consumeQtyField.setValue(getPreviousQuantity(testId, productId).toString());
					return;
				}

				// Trim the input and validate it's a number
				BigDecimal newConsumedQty;
				try {
					newConsumedQty = new BigDecimal(rawInput.trim()).setScale(1, RoundingMode.HALF_UP);
				} catch (NumberFormatException ne) {
					FDialog.error(m_WindowNo, form, "Error", "Invalid quantity - must be a number");
					// Get the previous value before showing error
					prevQty = getPreviousQuantity(testId, productId); // Implement this method
					consumeQtyField.setValue(prevQty.toString());
					return;
				}

				// Validate positive/non-negative
				if (newConsumedQty.compareTo(BigDecimal.ZERO) < 0) {
					prevQty = getPreviousQuantity(testId, productId); // Implement this method
					FDialog.warn(m_WindowNo, form, "Warning",
							"Quantity of " + displayName + "cannot be " + newConsumedQty + " !");
					consumeQtyField.setValue(prevQty.toString());
					return;
				}

				boolean found = false;
				for (TestComponentGroup group : testComponentGroups) {
					if (group.test.id == testId) {
						for (Vector<Object> row : group.components) {
							Object[] componentInfo = (Object[]) row.get(1);
							int pId = (Integer) componentInfo[0];

							if (pId == productId) {
								prevQty = (BigDecimal) row.get(4);
								BigDecimal diff = newConsumedQty.subtract(prevQty);
								updateCompQtyMap(pId, diff);
								row.set(4, newConsumedQty);
								found = true;
								consumeQtyField.setValue(newConsumedQty.toPlainString());
//								System.out.println("Row updated." + "Product name:" + componentInfo[1] + "Prev Qty: "
//										+ prevQty + " Row: " + row);
								break;
							}
						}
					}
					if (found)
						break;
				}

				if (!found) {
					FDialog.error(m_WindowNo, form, "Error", "Product ID not found in components");
				}

			} catch (Exception ex) {
				// Get previous value before showing error
				BigDecimal prevQty = getPreviousQuantity(testId, productId);
				FDialog.error(m_WindowNo, form, "Error",
						"Unexpected error processing quantity for product ID: " + productId + "\n\n" + "Exception: "
								+ ex.getClass().getName() + "\n" + "Message: " + ex.getMessage());
				ex.printStackTrace();
				consumeQtyField.setValue(prevQty != null ? prevQty.toString() : "0");
			}
		});

		cb.addEventListener(Events.ON_CHECK, e -> {
			boolean selected = cb.isSelected();
			consumeQtyField.setEnabled(selected);

			try {
				if (!selected) {
					// de-selection logic - reset to zero
					BigDecimal prevQty = new BigDecimal(consumeQtyField.getValue()).setScale(1, RoundingMode.HALF_UP);
					updateComponentQuantity(testId, productId, BigDecimal.ZERO, prevQty);
					consumeQtyField.setValue(BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP).toPlainString());
				}
				if (selected) {
					// Selection logic ---- calculate standard qty × test quantity
					BigDecimal testQty = findTestQuantityForProduct(testId);
					BigDecimal newQty = standardQty.multiply(testQty).setScale(1, RoundingMode.HALF_UP);

					updateComponentQuantity(testId, productId, newQty, BigDecimal.ZERO);
					consumeQtyField.setValue(newQty.toPlainString());
				}
			} catch (Exception ex) {
				FDialog.error(m_WindowNo, form, "Error", "Failed to update quantity: " + ex.getMessage());
				ex.printStackTrace();
			}
		});
	}

	// Get Previous product qty with product ID
	private BigDecimal getPreviousQuantity(int testId, int productId) {
		for (TestComponentGroup group : testComponentGroups) {
			if (group.test.id == testId) {
				for (Vector<Object> row : group.components) {
					Object[] componentInfo = (Object[]) row.get(1);
					int pId = (Integer) componentInfo[0];
					if (pId == productId) {
						return ((BigDecimal) row.get(4)).setScale(1, RoundingMode.HALF_UP);
					}
				}
			}
		}
		return BigDecimal.ZERO;
	}

	private void updateComponentQuantity(int testId, int productId, BigDecimal newQty, BigDecimal prevQty) {
		for (TestComponentGroup group : testComponentGroups) {
			if (group.test.id == testId) {
				for (Vector<Object> row : group.components) {
					Object[] componentInfo = (Object[]) row.get(1);
					int pId = (Integer) componentInfo[0];

					if (pId == productId) {
						// Update the difference in quantity map
						BigDecimal diff = newQty.subtract(prevQty);
						updateCompQtyMap(pId, diff);

						// Update the row with new quantity
						row.set(4, newQty);
//						System.out.println("Row updated." + "Product name:" + componentInfo[1] + "Prev Qty: " + prevQty
//								+ " Row: " + row);
						return; // Exit after first match
					}
				}
			}
		}
	}

	private BigDecimal findTestQuantityForProduct(int testId) {
		for (TestComponentGroup group : testComponentGroups) {
			if (group.test.id == testId) {
				return group.quantity;
			}
		}
		return BigDecimal.ONE;
	}

	private void updateCompQtyMap(int productId, BigDecimal deltaQty) {
		BigDecimal currentQty = CompConsumedQtyIdMap.getOrDefault(productId, BigDecimal.ZERO);
		BigDecimal newQty = currentQty.add(deltaQty);

		// if current qty and new qty both are zero then remove the product
		if (currentQty.compareTo(BigDecimal.ZERO) < 0 && newQty.compareTo(BigDecimal.ZERO) < 0) {
			CompConsumedQtyIdMap.remove(productId);
			return;
		}

		// Prevent negative quantity
		if (newQty.compareTo(BigDecimal.ZERO) < 0) {
			newQty = BigDecimal.ZERO;
		}

		CompConsumedQtyIdMap.put(productId, newQty);
//		System.out.println("map:" + productId + "\t Qty: " + CompConsumedQtyIdMap.get(productId));
	}

	@Override
	public void onEvent(Event event) throws Exception {
		log.config(event.getName());
		Object source = event.getTarget();

		// Handle Org Field Change
		if (source == orgField || source == wareHouseField || source == locatorField) {
			handleOrgWarehouseLocatorChange();
			createMainPanel();
		}

		// Handle quantity change (NEW - replaces test name selection)
		if (source == testQtyField && Events.ON_CHANGE.equals(event.getName())) {
			handleTestQuantityChange();
		}

		// Handle In-House Checkbox
		if (source == inHouseCheckbox) {
			boolean isInHouse = inHouseCheckbox.isChecked();
			if (isInHouse) {
				// When checked (In-House is true)
				bpartnerSearch.setReadWrite(true); // Enable BPartner
				customerNameField.setDisabled(true); // Disable Customer Name
				customerNameField.setValue(null); // Clear customer name
				customerAddressField.setDisabled(true); // Disable Address
				customerAddressField.setValue(null); // Clear address
			} else {
				// When unchecked (In-House is false)
				bpartnerSearch.setValue(null); // Clear BPartner value
				bpartnerSearch.setReadWrite(false); // Disable BPartner
				m_C_BPartner_ID = 0; // Reset partner ID
				customerNameField.setDisabled(false); // Enable Customer Name
				customerAddressField.setDisabled(false); // Enable Address
			}
		}

		// Handle Warehouse Selection (Update Locators)
		else if (source == wareHouseField) {
			ListItem selectedWarehouse = wareHouseField.getSelectedItem();
			if (selectedWarehouse != null) {
				KeyNamePair warehouseKNP = (KeyNamePair) selectedWarehouse.getValue();
				int warehouseID = warehouseKNP.getKey();

				locatorField.removeAllItems();
				KeyNamePair[] locators = getLocators(String.valueOf(warehouseID));

				for (KeyNamePair locator : locators) {
					locatorField.appendItem(locator.getName(), locator);
				}
			}
		}

		// Handle OK Button Click (Validation & Submission)
		else if (confirmPanel.getButton("Ok").equals(event.getTarget())) {
			if (testComponentGroups.size() != 0)
				saveIntenalUse__isCheck();
		}

		// Handle Cancel Button
		else if (confirmPanel.getButton("Cancel").equals(event.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	}

	private void handleOrgWarehouseLocatorChange() {
		// Get current values
		Object orgValue = orgField.getValue();
		ListItem warehouseItem = wareHouseField.getSelectedItem();
		ListItem locatorItem = locatorField.getSelectedItem();

		// Check if all required fields are non null
		if (orgValue != null && warehouseItem != null && locatorItem != null) {
			AD_Org_ID = Integer.parseInt(orgValue.toString());
			M_Warehouse_ID = ((KeyNamePair) warehouseItem.getValue()).getKey();
			M_Locator_ID = ((KeyNamePair) locatorItem.getValue()).getKey();

			// Only proceed if all IDs are valid
			if (AD_Org_ID > 0 && M_Warehouse_ID > 0 && M_Locator_ID > 0) {
				populateTestNameList();
			}
		}
	}

	// handler for test quantity changes
	// Test Components quantity are also changed using this function
	private void handleTestQuantityChange() {
		ListItem selectedTest = testNameField.getSelectedItem();
		if (selectedTest != null) {
			KeyNamePair testKNP = (KeyNamePair) selectedTest.getValue();
			int testProductId = testKNP.getKey();

			if (testProductId > 0) {
				try {
					BigDecimal quantity = new BigDecimal(testQtyField.getValue());
					if (quantity.compareTo(BigDecimal.ZERO) > 0) {
						// Find the test in our testList to get all details
						TestInfo selectedTestInfo = null;
						for (TestInfo test : testList) {
							if (test.getId() == testProductId) {
								selectedTestInfo = test;
								break;
							}
						}
						if (selectedTestInfo != null) {

							// Check if test already exists
							boolean found = false;
							for (TestComponentGroup group : testComponentGroups) {
								if (group.test.getId() == selectedTestInfo.getId()) {
									// Test already exists in the list, update qty and consumed component qty
									group.quantity = quantity;
									found = true;
									BigDecimal prevQty;
									BigDecimal stdQty;
									BigDecimal diff;
									for (Vector<Object> row : group.components) {
										Object[] componentInfo = (Object[]) row.get(1);
										int pId = (Integer) componentInfo[0];
										stdQty = (BigDecimal) row.get(2);
										prevQty = (BigDecimal) row.get(4);
										diff = (stdQty.multiply(quantity)).subtract(prevQty);
										updateCompQtyMap(pId, diff);
										row.set(4, stdQty.multiply(quantity));
									}
									break;
								}
							}

							// add new group if not exists in the test list.
							if (!found) {
								ArrayList<Vector<Object>> components = getTestComponents(testProductId);
								TestComponentGroup group = new TestComponentGroup(selectedTestInfo, quantity,
										components, selectedTestInfo.getPrice());
								testComponentGroups.add(group);
							}

							// Recalculate total component consumption for newly added/ existing test group
//                            recalculateTotalComponentQuantities();

							// Rebuild main panel with all tests
							createMainPanel();

							// Update Price panel also
							updatePricingPanel();

							// Clear selection
							testNameField.setSelectedIndex(0);
							testQtyField.setValue("");
						}
					}
				} catch (NumberFormatException e) {
					// Handle invalid number input
				}
			}
		}
	}

	private void populateTestNameList() {
		// Clear existing items
		testNameField.removeAllItems();

		// Add default option
		testNameField.appendItem("-Select-", new KeyNamePair(-1, "-Select-"));

		// Fetch all test data
		testList = fetchTestList();

		// Populate combobox
		for (TestInfo test : testList) {
//	        String displayText = test.getName() + " - $" + test.getPrice().setScale(2, RoundingMode.HALF_UP);
			testNameField.appendItem(test.getName(), new KeyNamePair(test.getId(), test.getName()));
		}
		testNameField.setVisible(true);
	}

	private ArrayList<TestInfo> fetchTestList() {
		ArrayList<TestInfo> testList = new ArrayList<>();
		String sql = "SELECT m_product_id, name, price FROM m_product " + "WHERE name LIKE '%Test' "
				+ "AND m_product_category_id = 1000000 " + "AND producttype = 'S' " + "ORDER BY name";

		try (PreparedStatement pstmt = DB.prepareStatement(sql, null); ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {
				int productId = rs.getInt("m_product_id");
				String productName = rs.getString("name");
				BigDecimal price = rs.getBigDecimal("price");

				TestInfo testInfo = new TestInfo(productId, productName, price);
				testList.add(testInfo);

//	            System.out.println("Product details: productId: "+ productId + 
//	                             "\tproductName: " + productName + 
//	                             "\tprice: " + price);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, "Error fetching test list", e);
		}

		return testList;
	}

	private ArrayList<Vector<Object>> getTestComponents(int testProductId) {
		ArrayList<Vector<Object>> components = new ArrayList<>();
		String sql = "SELECT cc.consume_prod_id AS product_id, p.name AS component_name, "
				+ "cc.standard, u.uomsymbol, p.value AS component_code ,\n" + "cc.c_uom_id "
				+ "FROM t_consumed_components cc " + "JOIN m_product p ON (cc.consume_prod_id = p.m_product_id) "
				+ "JOIN c_uom u ON (cc.c_uom_id = u.c_uom_id) " + "WHERE cc.m_product_id = ? AND cc.isactive = 'Y' "
				+ "ORDER BY p.name";

		try (PreparedStatement pstmt = DB.prepareStatement(sql, null)) {
			pstmt.setInt(1, testProductId);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				Vector<Object> line = new Vector<>();
				// Selection checkbox
				line.add(Boolean.TRUE);

				// Create display string with both name and code
				String productName = rs.getString("component_name");
				String prodValue = rs.getString("component_code");
				String displayName = "(" + prodValue + ") " + productName;
				int productId = rs.getInt("product_id"); // Using the correct column alias

				// Store both ID and display name
				line.add(new Object[] { productId, displayName });

				// Standard quantity
				line.add(rs.getBigDecimal("standard"));

				// UOM symbol
				line.add(rs.getString("uomsymbol"));

				// Consumed quantity
				BigDecimal quantity = new BigDecimal(testQtyField.getValue());
				line.add(rs.getBigDecimal("standard").multiply(quantity));

				// UOM ID
				line.add(rs.getString("c_uom_id"));

				components.add(line);

				updateCompQtyMap(productId, rs.getBigDecimal("standard").multiply(quantity));// add to the map

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, "Error fetching test components", e);
		}
		return components;
	}

	@Override
	public ADForm getForm() {
		return form;
	}

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE  AD_Org_ID=" + orgId
				+ " ORDER BY Value";// 17 June 09
//		 System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}

	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	public int getStatusID() {
		return statusID;
	}

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE  M_Warehouse_ID=" + wareHouseId
				+ " AND IsActive = 'Y'" + " And isintransit = 'N' " + " ORDER BY Value";

//		System.out.println("getLocators()--> sql::"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}

	@Override
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null) {
			AD_Org_ID = 0;
		} else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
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
			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
			}

		}
		if (name.equals("C_BPartner_ID")) {
			bpartnerSearch.setValue(value);
			if (value != null) {
				m_C_BPartner_ID = ((Integer) value).intValue();
			}
		}
	}

//	private void enableOK() {
//	    boolean OK = false;
//	    Object orgFieldValue = orgField.getValue();
//	    Object locatorFieldvalue = null;
//	    
//	    ListItem listitem = locatorField.getSelectedItem();
//	    if (listitem != null) {
//	        locatorFieldvalue = ((KeyNamePair)listitem.getValue()).getKey();
//	    }
//	    
//	    ListItem testItem = testNameField.getSelectedItem();
//	    boolean testSelected = (testItem != null && ((KeyNamePair)testItem.getValue()).getKey() > 0);
//	    
//	    if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) 
//	        && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)
//	        && testSelected) {
//	        OK = true;
//	    }
//	    
//	    confirmPanel.setEnabled("Ok", OK);
//	}

	private void updatePricingPanel() {
		// Clear existing pricing grid completely
		priceLayout.getChildren().clear();

		// Create and add columns if we have test components
		if (!testComponentGroups.isEmpty()) {
			// Create and add header row
			Rows priceRows = priceLayout.newRows();
			Row headerRow = priceRows.newRow();
			headerRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

			// Add headers
			headerRow.appendChild(createHeaderLabel("Test Name"));
			headerRow.appendChild(createHeaderLabel("Unit Price", "right"));
			headerRow.appendChild(createHeaderLabel("Qty", "center"));
			headerRow.appendChild(createHeaderLabel("Discount", "right"));
			headerRow.appendChild(createHeaderLabel("Total", "right"));

			// Add price data rows
			BigDecimal grandTotal = BigDecimal.ZERO;

			for (int i = 0; i < testComponentGroups.size(); i++) {
				final TestComponentGroup group = testComponentGroups.get(i); // Make final for use in listener

				BigDecimal discountAmount = group.test.getPrice().multiply(group.discountPercent)
						.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);

				BigDecimal discountedPrice = group.test.getPrice().subtract(discountAmount);
				if (discountAmount.compareTo(BigDecimal.ZERO) > 0) {
					group.netPrice = discountedPrice;
				}

				Row priceRow = priceRows.newRow();
				priceRow.setStyle(i % 2 == 0 ? "border-width:0.1px;background-color:#ace5ee"
						: "border-width:0.1px;background-color:#e6e8fa");

				// Test Name
				BigDecimal price1 = group.test.getPrice();
//				System.out.print("Test Price"+ price1);
				priceRow.appendChild(new Label(group.test.getName()));

				// Unit Price
				BigDecimal price = group.test.getPrice();
				priceRow.appendChild(createRightAlignedLabel(group.test.getPrice().setScale(2).toString()));

				// Quantity
				priceRow.appendChild(new Label(group.quantity.toString()));

				// Discount - Create new Textbox for each row
				Textbox rowDiscountField = new Textbox(group.discountPercent.setScale(2).toString() + "%");
				rowDiscountField.setStyle("width: 60px; text-align: right;");

				// Add event listener with proper group reference
				rowDiscountField.addEventListener(Events.ON_CHANGE, e -> {
					try {
						String val = rowDiscountField.getValue().replace("%", "");
						BigDecimal newDiscount = new BigDecimal(val);

						// Validate range (0-100%)
						if (newDiscount.compareTo(BigDecimal.ZERO) < 0) { // lesser then zero
							String info = "The discount amount can not be set to" + newDiscount
									+ "! Plase enter valid input.";
							FDialog.warn(m_WindowNo, info, "Warning");
							newDiscount = BigDecimal.ZERO;
						} else if (newDiscount.compareTo(new BigDecimal(100)) > 0) {// Grater then 100
							String info = "The discount amount can not be set to" + newDiscount
									+ "! Plase enter valid input.";
							FDialog.warn(m_WindowNo, info, "Warning");
							newDiscount = BigDecimal.ZERO;
						}
						BigDecimal price2 = group.test.getPrice();
//						System.out.print("Test Price"+ price2);

						// Update only the current group's discount
						group.discountPercent = newDiscount;
						rowDiscountField.setValue(newDiscount + "%");

						// Refresh the pricing panel
						updatePricingPanel();
					} catch (Exception ex) {
						// Revert to original value if invalid input
						rowDiscountField.setValue(group.discountPercent + "%");
					}
				});
				priceRow.appendChild(rowDiscountField);

				// Total
				priceRow.appendChild(createRightAlignedLabel(
						discountedPrice.multiply(group.quantity).toString() + " Tk", "font-weight: bold;"));

				grandTotal = grandTotal.add(discountedPrice.multiply(group.quantity));
			}

			// Add grand total row
			if (!testComponentGroups.isEmpty()) {
				Row totalRow = priceRows.newRow();
				totalRow.appendCellChild(new Label(""), 3); // Span first 3 columns

				totalRow.appendChild(createRightAlignedLabel("Grand Total:", "font-weight: bold;"));
				totalRow.appendChild(createRightAlignedLabel(grandTotal.toString() + " Tk", "font-weight: bold;"));
			}
		}
	}

// Helper methods
	private Label createHeaderLabel(String text) {
		return createHeaderLabel(text, null);
	}

	private Label createHeaderLabel(String text, String alignment) {
		Label label = new Label(text);
		String style = "font-weight: bold;color:#666699";
		if (alignment != null) {
			style += "; text-align: " + alignment;
		}
		label.setStyle(style);
		return label;
	}

	private Label createRightAlignedLabel(String text) {
		return createRightAlignedLabel(text, "");
	}

	private Label createRightAlignedLabel(String text, String additionalStyle) {
		Label label = new Label(text);
		label.setStyle("text-align: right;" + additionalStyle);
		return label;
	}

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

//	private void cmd_save() throws Exception
//	{
//		saveIntenalUse__isCheck();
//	}

	private void saveIntenalUse__isCheck() {
		try {
			// Perform all validation checks first
			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
				return;
			}

			// If locator is not selected
			if (M_Locator_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select locator");
				isEntered = false;
				return;
			}

			// If no test item is selected
			if (testComponentGroups.size() == 0) {
				FDialog.error(m_WindowNo, form, "Mandatory", "No Internal use line Found.");
				isEntered = false;
				return;
			}

			// If no business partner id is entered
			boolean isInHouse = inHouseCheckbox.isChecked();
			if (isInHouse && bpartnerSearch.getValue() == null) {
				// When checked (In-House is true). Business partner is required.
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please enter business partner.");
				isEntered = false;
				return;
			}

			// If Customer name and address not is present.
			if (!isInHouse
					&& (customerNameField.getValue() == null
							|| customerNameField.getValue().toString().trim().isEmpty())
					&& (customerAddressField.getValue() == null
							|| customerAddressField.getValue().toString().trim().isEmpty())) {

				FDialog.error(m_WindowNo, form, "FillMandatory", "Please enter customer name and address.");
				isEntered = false;
				return;
			}

			// Compare selected date & time with current date & time.
			Timestamp selectedDateTime = (Timestamp) dateTimeField.getValue();
			Timestamp currentDateTime = new Timestamp(System.currentTimeMillis());
			if (currentDateTime.compareTo(selectedDateTime) < 0) {
				FDialog.error(m_WindowNo, form, "Error",
						"Test date & time can not be greater then current date & time. Please enter valid date and time");
				isEntered = false;
				return;
			}

			// Warning if breed details is null
			if (breedDescField.getValue().isEmpty()) {
				FDialog.error(m_WindowNo, form, "Error", "Breed details field is empty!");
				isEntered = false;
				return;
			}

			// Check component availability
			for (Entry<Integer, BigDecimal> entry : CompConsumedQtyIdMap.entrySet()) {
				Integer productId = entry.getKey();
				BigDecimal qty = entry.getValue();

				// Check qty by productId and locator
				if ((qty.compareTo(BigDecimal.ZERO) > 0) && !check_ProductValidity(productId, qty)) {
					MProduct pp = new MProduct(Env.getCtx(), productId, null);
					FDialog.error(m_WindowNo, form, "Error", "Component is not available in sufficient quantity <br>"
							+ pp.getName() + "-" + pp.getValue());
					isEntered = false;
					return;
				}
			}

			// Directly use FDialog.ask with callback
			FDialog.ask(m_WindowNo, form, "", "Do You Want To Save?", new Callback<Boolean>() {
				@Override
				public void onCallback(Boolean result) {
					if (result) {
						try {
							internalUse_Save();
							isEntered = true; // Changed to true on success
						} catch (Exception e) {
							e.printStackTrace();
							FDialog.error(m_WindowNo, form, "Error", "Error while saving: " + e.getMessage());
							isEntered = false;
						}
					} else {
						isEntered = false; // User cancelled
					}
				}
			});
		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "Unexpected error: " + e1.getMessage());
			isEntered = false;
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
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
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

	private String isPeriodOpen() throws Exception {
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateTimeField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialPhysicalInventory)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	private Boolean check_ProductValidity(int pid, BigDecimal isQty) {

		BigDecimal isAvlQty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT coalesce(sum(s.qtyonhand ) ,0)  AS QtyAvailable" + "  FROM  M_StorageOnHand s "
				+ "JOIN M_Locator l ON (l.M_Locator_ID=s.M_Locator_ID) "
				+ "WHERE s.AD_Org_ID= ?  AND s.M_Locator_ID=? AND s.M_Product_ID =? "
				+ "and s.qtyonhand>0 AND l.isintransit = 'N'");

//		System.out.println("get Qty on hand sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try (PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null)) {
			pstmt.setInt(1, AD_Org_ID);
			pstmt.setInt(2, M_Locator_ID);
			pstmt.setInt(3, pid);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				isAvlQty = rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (isAvlQty.compareTo(isQty) == -1) {
			return false;
		}
		return true;

	}

	String mInventory_DocNO = "";

	private void internalUse_Save() {
		mInventory_DocNO = "";
		Timestamp dateTrx = (Timestamp) dateTimeField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int mInventory_ID = 0;
		boolean isProcessed = false;
		info = ""; // Initialize error collection
		boolean isCommit = true; // Transaction state flag
		int LineNo = 10;

		int createdLine = 0;
		try {
			boolean isSaveSO = false;
			ArrayList reservedset = new ArrayList();

			MInventory mInventory = null;
			String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
			int M_Product_ID = 0;

			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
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
				FDialog.info(m_WindowNo, form, info + "<br>" + "Inventory Not Save");
			}

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				if (isCommit && CompConsumedQtyIdMap.size() > 0) {
					int C_DocType_ID = getInternalUseDocType();

					mInventory = new MInventory(Env.getCtx(), 0, get_TrxName());
					mInventory.setAD_Org_ID(AD_Org_ID);
					mInventory.setM_Warehouse_ID(M_Warehouse_ID);
					mInventory.setMovementDate(dateTrx);
					mInventory.setC_DocType_ID(C_DocType_ID);
					mInventory.setDocAction(mInventory.DOCACTION_Complete);
					mInventory.setIsApproved(true);

					StringBuffer descriptn = new StringBuffer(desc.getValue());

					// Append additional information ||31 Aug, 2025
					String breedDescStr = breedDescField.getValue();
					if (breedDescStr != null) {
						descriptn.append("--" + breedDescStr);// Separate breed description with "--"
					}

					String customerName = customerNameField.getValue();
					String customerAddress = customerAddressField.getValue();

					if (customerName != null && customerAddress != null)
						descriptn.append("||" + customerName + "|||" + customerAddress); // Separate customer name and
																							// address with "||" and
																							// "|||"
					mInventory.setDescription(descriptn.toString());
					mInventory.setProcessed(false);
					isSaveSO = mInventory.save();

					if (!isSaveSO) {
						isCommit = false;
						info += "\nError: Internal Use not saved";
						System.out.println("Internal Use not saved");
					} else {
						mInventory_DocNO = mInventory.getDocumentNo();
//						info = info + mInventory_DocNO;
//						System.out.println("mInventory_DocNO:" + mInventory_DocNO);
						mInventory_ID = mInventory.get_ID();
					}

					// Look for product attribute only when mInventory object is saved successfully
					if (isCommit) {
						for (Map.Entry<Integer, BigDecimal> entry : CompConsumedQtyIdMap.entrySet()) {
							Integer pID = entry.getKey();
							BigDecimal requiredQty = entry.getValue();

							// isCommit true and requiredQty>0 then process
							if (requiredQty.compareTo(BigDecimal.ZERO) == 1) {
								getProductAttributeSetInstanceId(pID, M_Locator_ID, get_TrxName());

								BigDecimal setqty = Env.ZERO;
								BigDecimal remqty = requiredQty;
								Boolean isEnter = true;

								for (int j = 0; (j < attributeset.size()) && (isEnter == true) && isCommit; j++) {
									Vector attributesetLine = (Vector) attributeset.get(j);
									String listProduct = String.valueOf(attributesetLine.get(3));
									int listProduct_ID = Integer.parseInt(listProduct);
									BigDecimal lineqty = (BigDecimal) attributesetLine.get(2);
									int attributeID = (Integer) attributesetLine.get(1);

									BigDecimal reservedQty = Env.ZERO;

									for (int l = 0; (l < reservedset.size()) && (isEnter == true) && isCommit; l++) {
										Vector reservedLine = (Vector) reservedset.get(l);
										int productID = (Integer) reservedLine.get(3);
										int resvAttributeID = (Integer) reservedLine.get(1);
										if (pID == productID && attributeID == resvAttributeID) {
											BigDecimal resvQty = (BigDecimal) reservedLine.get(2);
											reservedQty = reservedQty.add(resvQty);
										}
									}

									// If there is a reserved quantity for this product/attribute set, deduct it
									// from available line quantity.
									if (reservedQty.compareTo(Env.ZERO) == 1) {
										lineqty = lineqty.subtract(reservedQty);
									}

									// Skip processing if available quantity after deducting reserved stock is zero
									// or negative as no stock left to consume for this attribute set.
									if (lineqty.compareTo(Env.ZERO) <= 0) {
										continue;
									}

									// If available quantity is more than the remaining required quantity, take only
									// the required quantity and mark remaining requirement as zero
									if (lineqty.compareTo(remqty) > 0) {
										setqty = remqty;
										remqty = Env.ZERO;
									} else {
										// If available quantity is less than or equal to required quantity,
										// consume all available stock from this attribute set and update the remaining
										// requirement.
										setqty = lineqty;
										remqty = remqty.subtract(lineqty);
									}

									// Skip if set quantity is zero or negative — nothing valid to consume from this
									// attribute set.
									if (setqty.compareTo(Env.ZERO) != 1) {
										continue;
									}

									MInventoryLineExt mInventoryLine = new MInventoryLineExt(mInventory);
									mInventoryLine.setM_Inventory_ID(mInventory_ID);
									mInventoryLine.setInventoryType("C");
									mInventoryLine.setAD_Org_ID(AD_Org_ID);
									mInventoryLine.setM_Product_ID(pID);
									mInventoryLine.setC_Charge_ID(1000175); // Lab Expenses
									mInventoryLine.setM_AttributeSetInstance_ID(attributeID);
									mInventoryLine.setQtyInternalUse(setqty);
									mInventoryLine.setLine(LineNo);
									mInventoryLine.setM_Locator_ID(M_Locator_ID);
									mInventoryLine.setAD_Org_ID(AD_Org_ID);
									mInventoryLine.setDescription("System generated");
									mInventoryLine.setProcessed(false);

									if (!mInventoryLine.save()) {
										isCommit = false;
										MProduct pp = new MProduct(Env.getCtx(), pID, null);
										info += "\nError: Inventory line not saved for product ID " + pp.getName();
										System.out.println(" - ERROR: Inventory line not saved for " + pp.getName());
									} else {
										LineNo += 10;
										createdLine += 1;
									}

									if (remqty.compareTo(Env.ZERO) <= 0) {
//										System.out.println(" - Requirement fulfilled. Moving to next product.");
										break;
									}
								}
							}
						}
					}

					// Fix the document processing code
					if (mInventory_ID > 0 && isCommit) {
						mInventory.setDocAction(mInventory.DOCACTION_Complete); // Use correct constant
						boolean processed = mInventory.processIt(MOrder.DOCACTION_Complete);

						if (!processed) {
							isCommit = false;
							info += "\nError processing document: " + mInventory.getProcessMsg();
							System.out.println("Process error: " + mInventory.getProcessMsg());
						} else if (!mInventory.save()) {
							isCommit = false;
							info += "\nError saving processed document";
//						        System.out.println("Save error after processing: " + CLogger.retrieveError());
						}

						// Save Lab Reagent Test Data
						int t_lab_reagent_sales_id;
						List<Integer> savedLabReagentIds = new ArrayList<>();
						for (TestComponentGroup group : testComponentGroups) {
							X_T_Lab_Reagent_Sales testData = new X_T_Lab_Reagent_Sales(Env.getCtx(), 0, get_TrxName());
							testData.setAD_Org_ID(AD_Org_ID);
							testData.setM_Locator_ID(M_Locator_ID);
							testData.setM_Warehouse_ID(M_Warehouse_ID);

							testData.setM_Product_ID(group.test.id);

							// to save business partner
							boolean isInHouse = inHouseCheckbox.isChecked();
							if (isInHouse && bpartnerSearch.getValue() != null) {
								// When checked (In-House is true). Business partner is present
								testData.setC_BPartner_ID(m_C_BPartner_ID);
							}
							if (!isInHouse && customerName != null && !customerName.trim().isEmpty()
									&& customerAddress != null && !customerAddress.trim().isEmpty()) {
								// When unchecked (In-House is false). Business partner will be SundrySales
								testData.setC_BPartner_ID(1001178);
							}

							testData.setDescription(descriptn.toString());
							testData.setQtyOrdered(group.quantity);
							testData.setDatePurchased(dateTrx);
							if (testData.save()) {
								int testID = testData.getT_Lab_Reagent_Sales_ID();
								m_T_Lab_Reagent_Sales_ID = testData.getT_Lab_Reagent_Sales_ID();
								savedLabReagentIds.add(testID); // Store the ID for later ||Added by Khalid || 31 Aug,
																// 2025
								for (Vector<Object> row : group.components) {
									BigDecimal consumedQty = (BigDecimal) row.get(4);

									// Save components which qty is greater than zero.
									if (consumedQty.compareTo(BigDecimal.ZERO) > 0) {
										Object[] componentInfo = (Object[]) row.get(1);
										int pId = (Integer) componentInfo[0];
										int c_uom_id = Integer.parseInt((String) row.get(5));

										X_T_Lab_Reagent_Sales_Line component = new X_T_Lab_Reagent_Sales_Line(
												Env.getCtx(), 0, get_TrxName());
										component.setT_Lab_Reagent_Sales_ID(testID);
										component.setM_Product_ID(pId);
										component.setC_UOM_ID(c_uom_id);
										component.setquantity(consumedQty);

										if (!component.save()) {
											isCommit = false;
											System.out
													.println("Can not save test component data of " + componentInfo[1]);
											String msg = "Can not save test data of " + componentInfo[1];
											FDialog.info(m_WindowNo, form, "info", msg);
											return;
										}
									}
								}
							} else {
								isCommit = false;
								System.out.println("Can not save test data of " + group.test.name);
								String msg = "Can not save test data of " + group.test.name;
								FDialog.info(m_WindowNo, form, "info", msg);
							}
						}
					}
					if (isCommit) {
						boolean res = createTestInvoice();
						if (!res) {
							info += "\nError generating Invoice!";
							isCommit = false;
						}
						// Save invoice ID in Lab_Reagent_Sales table
						if (m_T_Lab_Reagent_Sales_ID != 0 && m_c_invoice_id != 0) {
							X_T_Lab_Reagent_Sales testData = new X_T_Lab_Reagent_Sales(Env.getCtx(),
									m_T_Lab_Reagent_Sales_ID, get_TrxName());
							testData.setC_Invoice_ID(m_c_invoice_id);
							if (!testData.save()) {
								isCommit = false;
								System.out.println("Can not save c_invoice_id data!");
								String msg = "Can not save c_invoice_id data!";
								FDialog.info(m_WindowNo, form, "info", msg);
							}
						}
					}
				}
			}

			if (isCommit) {
				try {
					trx.commit();
					String msg = "Invoice No: " + documentNo + "\nInventory ID: " + mInventory.getM_Inventory_ID()
							+ " saved successfully.";
					System.out.println(msg);
//					FDialog.info(m_WindowNo, form, info, msg);
					// For printing invoice
					try {
						FDialog.ask(m_WindowNo, form, info,
								msg + "</br> Do You Want To Print Invoice Financing Format?", new Callback<Boolean>() {

									@Override
									public void onCallback(Boolean result) {
										if (result) {
											boolean isPrint = false;
											if (documentNo != null)// print invoice only when document number is present
//												System.out.println("Document No is " + documentNo);
												isPrint = printInvFormat(documentNo);
											if (!isPrint)
												FDialog.info(m_WindowNo, form, "info",
														"Invoice Financing Format could not be printed.");

										}
									}
								});
					} catch (Exception e) {
						// TODO: handle exception
					}

					SessionManager.getAppDesktop().closeActiveWindow();
				} catch (Exception e) {
					System.out.println("Commit failed: " + e.getMessage());
					e.printStackTrace();
				}

			} else {
				try {
					trx.rollback();
				} catch (Exception e) {
					System.out.println("Rollback failed: " + e.getMessage());
				}
				info = info + "<br>" + " Error : Cannot Saved Inventory, rolling back. ";
			}
		} catch (Exception e1) {
			try {// Added on 2 Sep, 5.05 || Khalid
				trx.rollback();
			} catch (Exception e) {
				System.out.println("Rollback failed: " + e.getMessage());
			} // End
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Unexpected error: " + e1.getMessage());
		} finally {
			if (trx != null)
				trx.close();
			set_TrxName(null);
		}
	}

	private String getProductAttributeSetInstanceId(int testProductId, int m_locator_id, String get_TrxName) {
		attributeset.clear();
		String attributeSetInstanceId = null;
//		String sql = "SELECT ms.m_attributesetinstance_id AS m_attributesetinstance_id" + "FROM m_storageonhand ms "
//				+ "WHERE ms.m_product_id = ? AND ms.m_locator_id = ?";
		String sql = "SELECT s.M_Product_ID,s.M_Locator_ID,asi.M_AttributeSetInstance_ID, coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  \n"
				+ "FROM  M_StorageOnHand s \n" + "JOIN M_Locator l ON (l.M_Locator_ID=s.M_Locator_ID)\n"
				+ "Left JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) \n"
				+ "WHERE s.AD_Org_ID= ?  AND s.M_Locator_ID=? AND s.M_Product_ID =?\n"
				+ "and s.qtyonhand>0  AND l.isintransit = 'N' \n"
				+ "group by s.M_Product_ID,s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate \n"
				+ "order by s.M_Product_ID,asi.guaranteedate";
//		System.out.println("getProductAttributeSetInstanceId::::" + sql);
		try (PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName)) {
			pstmt.setInt(1, AD_Org_ID);
			pstmt.setInt(2, m_locator_id);
			pstmt.setInt(3, testProductId);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				if ((rs.getBigDecimal(2)).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(2));// locatorID
					line.add(rs.getInt(3)); // M_AttributeSetInstance_ID
					line.add(rs.getBigDecimal(4)); // qty
					line.add(rs.getInt(1)); // ProductID

					attributeset.add(line);
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, "Error fetching test components", e);
		}
		return attributeSetInstanceId;
	}

	/** Optional Transaction */
	private String m_trxName = null;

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

	private void clearAll() {
		createMainPanel();
		testComponentGroups.clear();
		confirmPanel.setEnabled("Ok", true);
	}

	String documentNo = null;

	private boolean createTestInvoice() {

		Timestamp DateTrx = (Timestamp) dateTimeField.getValue();
		boolean isInvCommit = true;
		int invoiceId = -1; // Initialize with invalid ID || Added Khalid || 31 Aug, 2025

		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, get_TrxName());

		// Create invoice header
		MInvoice inv = new MInvoice(Env.getCtx(), 0, get_TrxName());
		inv.setAD_Org_ID(AD_Org_ID);
		inv.setIsSOTrx(true);

		// Set BPartner_ID and Description
		boolean isInHouse = inHouseCheckbox.isChecked();

		StringBuffer descriptn = new StringBuffer(desc.getValue());
		String customerName = customerNameField.getValue();
		String customerAddress = customerAddressField.getValue();

		if (isInHouse && bpartnerSearch.getValue() != null) {
			// When checked (In-House is true). Business partner is present
			inv.setC_BPartner_ID(m_C_BPartner_ID);
		}

		// Append breed description if present
		String breedDescStr = breedDescField.getValue();
		if (breedDescStr != null) {
			descriptn.append("--" + breedDescStr);// Separate breed description with "--"
		}

		if (!isInHouse && customerName != null && !customerName.trim().isEmpty() && customerAddress != null
				&& !customerAddress.trim().isEmpty()) {
			// When unchecked (In-House is false). Business partner will be SundrySales
			// 1001178
			inv.setC_BPartner_ID(1001178);
			descriptn.append("||" + customerName + " |||" + customerAddress); // '||' FOR NAME AND '|||' FOR ADDRESS for
																				// parsing String
		}

		inv.setDateAcct(DateTrx);
		inv.setDateInvoiced(DateTrx);

		inv.setDescription(descriptn.toString());

		inv.setDocStatus(MInvoice.DOCSTATUS_Drafted);
		inv.setDocAction(MInvoice.DOCACTION_Complete);
		inv.setC_Currency_ID(322); // BDT
		inv.setC_DocType_ID(1000002); // AR Invoice

		// BigDecimal grandTotal = group.test.getPrice(); // Using test price
		// inv.setGrandTotal(null);

		if (!inv.save()) {
			isInvCommit = false;
			info += "\nTest Invoice Not Saved. Org: " + org.getName();
			return isInvCommit;
		}

		// Create invoice lines for each component in the test

		int lineNo = 10;

		String uomSymbol = "";
		String standardQty = "";
		BigDecimal consumedQty;

		for (TestComponentGroup group : testComponentGroups) {

			int productId = group.test.id;
			String testName = group.test.name;

			consumedQty = group.quantity; // qty of test

			MInvoiceLine invLine = new MInvoiceLine(inv);
			invLine.setAD_Org_ID(AD_Org_ID);
			invLine.setM_Product_ID(productId);
			invLine.setName(testName);
			invLine.setQtyEntered(consumedQty);
			invLine.setQtyInvoiced(consumedQty);

			// Get price - from test price
			BigDecimal price = group.test.getPrice(); // Using test price
			invLine.setPriceEntered(price);
			invLine.setPriceActual(price);
			invLine.setPrice(group.netPrice);
			String testDetails = "TestName: " + group.test.getName() + "Discount: " + group.discountPercent.toString();
			invLine.setDescription(testDetails);

//			System.out.println("\n\n\nTest Name: " + testName + "\t Discounted Price:" + netAmount);
			invLine.setLine(lineNo);
			invLine.setDescription(group.test.getName() + " component");

			if (!invLine.save()) {
				isInvCommit = false;
				MProduct product = MProduct.get(Env.getCtx(), productId);
				info += "\nInvoice line not saved for product: " + product.getName();
				break;
			}
			lineNo += 10;
		}

		// Complete the invoice if all lines saved successfully
		if (isInvCommit) {
			boolean isProcessed = inv.processIt(MInvoice.DOCACTION_Complete);
			if (isProcessed) {
				inv.setDocStatus(MInvoice.DOCACTION_Complete);
				// Added by Khalid ||31 Aug, 2025
				if (inv.save()) {
					invoiceId = inv.getC_Invoice_ID(); // Get the invoice ID
					documentNo = inv.getDocumentNo();
					m_c_invoice_id = invoiceId;
				} else {
					isInvCommit = false;
					info += "\nInvoice completion failed to save";
				}
			} else {
				isInvCommit = false;
				info += "\nInvoice processing failed: " + inv.getProcessMsg();
			}
		}
		documentNo = inv.getDocumentNo();
		m_c_invoice_id = inv.getC_Invoice_ID();
		return isInvCommit;
	}

	// These parameter and function are required for printing invoice
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printInvFormat(String mInoutDocNo_str) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='Lab Reagent Test Report' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
//				System.out.println("m_AD_Process_ID:" + m_AD_Process_ID);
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
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 1);
			para.setParameterName("DocumentNo");
			para.setP_String(mInoutDocNo_str);
			para.setInfo(mInoutDocNo_str);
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
		ReportStarter pp = new ReportStarter();
		Trx trx3 = null;
		try {
			trx3 = Trx.get(Trx.createTrxName("LabPrint"), true);
			pp.startProcess(ctx, m_pi, trx3);
			trx3.commit();
			trx3.close();
		} catch (Exception e) {
			// TODO: handle exception
		} finally {
			if (trx3 != null)
				trx3.close();
		}

		return true;
	}
}
