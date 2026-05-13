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

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.TreeMap;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
//import org.compiere.apps.ProcessCtl;
import org.compiere.apps.form.KFGProductionProcess;
//import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridField;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.compiere.model.X_M_ChickProd_Unhatched;
import org.compiere.model.X_T_Product_Issue;
import org.compiere.model.X_T_ProductionData;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWorkflow;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.eevolution.model.MPPProductPlanning;
import org.eevolution.model.X_PP_Product_Planning;
import org.libero.model.MPPOrder;
import org.libero.process.CreatePPOrderIssueAndReceipt;
import org.sysnova.webui.editor.WAddProductEditorForChickProduction;
import org.sysnova.webui.editor.WAddProductEditorForConversion;
import org.sysnova.webui.factory.ChickProduction;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * @Ayesha
 * This WChickProduction is for chick production Std Cost

 */
public class WChickProductionDraftV2 extends ChickProduction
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

	MMovement m_internalusemovement = null;

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Line Counter */
	private int m_bomLine = 0;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WChickProductionDraftV2.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

	// private ArrayList m_selectionList1 = new ArrayList();

	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////

	/** Other parameters */
	// String trxName="ChickProductionTrx";
	String trxName = "ProdPosting"; // 18 Nov 09
	Trx trx = null;

	String trxName2 = "TabSaving"; // 18 Nov 09
	Trx trx2 = null;

	String trxName3 = "Mov&Iuse"; // 18 Nov 09
	Trx trx3 = null;

	String trxName9 = "InternaluseMove"; // 18 Nov 09
	Trx trx9 = null;

	Trx reverseMove = null;

	Boolean InternaluseMoveError = false;
	Boolean ProdError = false;
	Boolean InternalUseError = false;
	Boolean MovementError = false;
	int unhatchid = 0;
	int burstid = 0;
	private ArrayList<Integer> m_productionidList = new ArrayList<Integer>();
	private ArrayList<KeyNamePair> mAttributeInstanceidList = new ArrayList<KeyNamePair>();

	// String trxName1="Unhatched",trxName2="Burst";
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	WPAttributeEditor1 productAttribute = null;

	GridField m_gridField = null;
	//////////////////////////////////////////////

	private int AD_Client_ID = 0; // added by shyamal
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	/** Line Counter */
	private int m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/** List of chick_A_Qty quantities */
	// private ArrayList<Textbox> m_chick_A_QtyList = new ArrayList<Textbox>();
	/** List of chick_A_Qty quantities */
	// private ArrayList<Textbox> m_chick_B_QtyList = new ArrayList<Textbox>();
	/** List of chick_A_Qty quantities */
	// private ArrayList<Textbox> m_chick_BP_QtyList = new ArrayList<Textbox>();
	/** List of chick_A_Qty quantities */
	private ArrayList<Textbox> m_chick_C_QtyList = new ArrayList<Textbox>();
	/** List of chick_A_Qty quantities */
	private ArrayList<Textbox> m_egg_Unhatched_QtyList = new ArrayList<Textbox>();

	private ArrayList<String> eggGradeList = new ArrayList<String>();

	private String info = "";

	String productinPlanId_str = "";

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;
	Row productColRow = null;
	Row summaryRow = null; // 14 Oct 09

	Panel parameterPanel = new Panel();

	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;
	ArrayList productList = new ArrayList();
	ArrayList productionOrderIDList = new ArrayList();
	ArrayList movementIDList = new ArrayList();

	int mInventoryForUnhatchedIntrnlUseId = 0;
	int mInventoryForBurstIntrnlUseId = 0;

	int mInventoryForIntrnlUseId = 0;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	int statusID = 0; // 17 june 09
	HashSet productIDList = new HashSet(); // 18 June 09
	HashSet attibuteSetInstanceIDList = new HashSet();// 18 June 09
	boolean hasDateMap1 = false;
	HashMap dateMap1 = new HashMap();
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	// String versionNo="v 2.1.12 2011/02/06"; //06 Feb 11 12:02 PM

	String versionNo = "v 1";

	private HashMap summaryMap = new HashMap(); // 14 Oct 09
	Grid summaryLayout = new Grid(); // 09 Nov 09
	Rows summaryRows = summaryLayout.newRows();// 09 Nov 09

	private HashMap totalinternalcounter = new HashMap(); // 04 Jan 11

	int m_internalUse_locator_id = 0;
	String m_internalUse_locator_name = "";

	ArrayList m_chickprod_unhatchedIDList = new ArrayList();
	/////////////////////////////////////////////////////////////
	private ArrayList<Textbox> m_chick_Female_A_QtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_chick_Female_BP_QtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_chick_A_COM_QtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_chick_BP_COM_QtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_chick_B_COM_QtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_chick_Male_A_QtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_chick_Male_BP_QtyList = new ArrayList<Textbox>();
	
	private ArrayList<Textbox> m_chick_Female_B_QtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_chick_Male_B_QtyList = new ArrayList<Textbox>();

	int Male_Chick_ID = 0;
	int Female_Chick_ID = 0;

	BigDecimal m_chick_Male_Produce_Qty = Env.ZERO;
	BigDecimal m_chick_Female_Produce_Qty = Env.ZERO;

	ArrayList issueData_for_Female = new ArrayList();
	ArrayList issueData_for_Male = new ArrayList();

	ArrayList coProduct_for_Female = new ArrayList();
	ArrayList coProduct_for_Male = new ArrayList();

	int Male_Chick_Attr_ID = 0;
	int Female_Chick_Attr_ID = 0;

	HashMap issueProductData_for_Female = new HashMap();
	HashMap issueProductData_for_Male = new HashMap();

	/////////////////////////////////////////////////////////
	private Button addButton = new Button("Add");
	Row xtraproductRow = null;
	Groupbox xtraproductListPanel = new Groupbox();
	Grid xtraproductLayout = new Grid();
	Rows xtraproductRows = xtraproductLayout.newRows();
	private Groupbox xtaProdMainPanel = new Groupbox();
	private Groupbox xtaProdSubPanel = new Groupbox();

	ArrayList packagingMaterialList = new ArrayList();
	ArrayList packagingProduct = new ArrayList();

	ArrayList issueData_packagingProduct = new ArrayList();

	private Label typeLabel = new Label("Type");// 28 Dec 10
	private Listbox typeField = new Listbox();// 05 Nov 09

	String typeEgg = "";

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	ArrayList listedProductList = new ArrayList();
	private ArrayList typeField_ID_List = new ArrayList();

	////////////////////////////////////////////////////////

	public WChickProductionDraftV2() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			// Top Selection Panel
			// 17 June 09
			int StatusID = getStatusID();
			// System.out.println("StatusID::"+StatusID);
			if (StatusID == 0) {
				createSelectionPanel();
			} else if (StatusID == 1) {
				createSelectionPanel1();
			} else if (StatusID == 2) {
				createSelectionPanel2();
			}
			// Center
			createMainPanel();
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

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Organization

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// 17 June 09
		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {

				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				} else {
					// System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
				}
			}
		}

		if (AD_Org_ID != 0) {
			AD_Client_ID = getClientId(AD_Org_ID);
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

	/**
	 * Method added by shyamal on 12-10-15: It will return client_Id according to
	 * the selected Organization
	 */

	int getClientId(int orgID) {
		String sql = "Select AD_Client_ID from AD_Org where ad_org_id=" + orgID + "";
		return DB.getSQLValue(null, sql);
	}

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		dateLabel.setText("HatchDate");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		wareHouseField.setWidth("170px");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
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

		row1.appendCellChild(typeLabel.rightAlign(), 1);
		KeyNamePair[] typeKeyNamePair = getTypeOfEgg("0");
		typeField.setRows(3);
		typeField.setMold("select");
		typeField.setName("type");
		for (int i = 0; i < typeKeyNamePair.length; i++) {
			typeField.appendItem(typeKeyNamePair[i].getName(), typeKeyNamePair[i]);
		}
		String tooltiptext = "For Multiple product selection,press Ctrl and select";
		typeField.setTooltiptext(tooltiptext);
		row1.appendCellChild(typeField, 3);
		typeField.addActionListener(this);
		typeField.addEventListener(Events.ON_SELECT, this);
		typeField.setMultiple(true);
		typeField.setWidth("300px");

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	/*
	 * @date 17 June 09
	 */

	private void createSelectionPanel1() {
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);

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
			}
		}
		//
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		wareHouseField.setWidth("170px");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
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

		row1.appendCellChild(typeLabel.rightAlign(), 1);
		KeyNamePair[] typeKeyNamePair = getTypeOfEgg("0");
		typeField.setRows(3);
		typeField.setMold("select");
		typeField.setName("type");
		for (int i = 0; i < typeKeyNamePair.length; i++) {
			typeField.appendItem(typeKeyNamePair[i].getName(), typeKeyNamePair[i]);
		}
		String tooltiptext = "For Multiple product selection,press Ctrl and select";
		typeField.setTooltiptext(tooltiptext);
		row1.appendCellChild(typeField, 3);
		typeField.addActionListener(this);
		typeField.addEventListener(Events.ON_SELECT, this);
		typeField.setMultiple(true);
		typeField.setWidth("300px");

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		// mainLayout
		// Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel1

	/*
	 * @date 17 June 09
	 */
	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel2() {
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);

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
				ad_warehouse_id = wareHouseId;// 17 June 09
			}
		}
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel, 1);
		wareHouseField.setWidth("170px");
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		// KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		KeyNamePair[] locatorKeyNamePair = getLocators("" + ad_warehouse_id);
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

		row1.appendCellChild(typeLabel.rightAlign(), 1);
		KeyNamePair[] typeKeyNamePair = getTypeOfEgg("0");
		typeField.setRows(3);
		typeField.setMold("select");
		typeField.setName("type");
		for (int i = 0; i < typeKeyNamePair.length; i++) {
			typeField.appendItem(typeKeyNamePair[i].getName(), typeKeyNamePair[i]);
		}
		String tooltiptext = "For Multiple product selection,press Ctrl and select";
		typeField.setTooltiptext(tooltiptext);
		row1.appendCellChild(typeField, 3);
		typeField.addActionListener(this);
		typeField.addEventListener(Events.ON_SELECT, this);
		typeField.setMultiple(true);
		typeField.setWidth("300px");

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel2

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE  AD_Org_ID=" + orgId
				+ " ORDER BY Value";// 17 June 09
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE  M_Warehouse_ID=" + wareHouseId
				+ " AND value like '%-Hatcher%' " + ""
				// +" and M_Locator_ID not in "
				// + " ( select coalesce(M_Locator_ID ,0) from T_ProductionData " +
				// " where description like 'ChickProduction%' "
				// + " and isActive='Y' and isProcessed='N' ) "
				+ " ORDER BY Value"; // 17 June 09

		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		log.config(": " + m_product);
		System.out.println("createmainpanel()");
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();

		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		// m_chick_A_QtyList.clear();
		// m_chick_B_QtyList.clear();
		// m_chick_BP_QtyList.clear();
		m_chick_C_QtyList.clear();
		m_egg_Unhatched_QtyList.clear();

		m_attributesetInsFromList.clear();
		attibuteSetInstanceIDList.clear();// 21 June 09
		productIDList.clear();// 21 June 09
		eggGradeList.clear();
		summaryMap.clear();
		m_chickprod_unhatchedIDList.clear();// 01 Jan 11

		listedProductList.clear();

		//
		m_chick_Female_A_QtyList.clear();
		m_chick_Female_BP_QtyList.clear();
		m_chick_A_COM_QtyList.clear();
		m_chick_BP_COM_QtyList.clear();
		m_chick_B_COM_QtyList.clear();
		m_chick_Male_A_QtyList.clear();
		m_chick_Male_BP_QtyList.clear();
		
		m_chick_Female_B_QtyList.clear();
		m_chick_Male_B_QtyList.clear();
		
		issueProductData_for_Female.clear();
		issueProductData_for_Male.clear();

		packagingMaterialList.clear();
		packagingProduct.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:10.5%;top:93%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		// grpSelectProd.setStyle("height:58%;width:99%;position:absolute;
		// overflow:auto");
		// confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute;
		// right:2%;overflow:auto");

		Caption title = new Caption("Products In Location");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0) {
				hasDateMap1 = false;
				addProductLines(m_product, m_qty);
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	/**
	 * Add Product Lines to this.
	 * 
	 * @param product product
	 * @param qty     quantity
	 */

	public void addProductLines(MProduct product, BigDecimal qty) {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}
		// 09 Nov 09
		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		productList = this.getProductList(AD_Org_ID, M_Locator_ID);
		if (productList != null && productList.size() > 0) {
			/*
			 * productColRow = productRows.newRow(); productColRow.setStyle(
			 * "background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none"
			 * );
			 */
			productColRow1 = productRows1.newRow();
			productColRow1.setStyle("background-color: #555 ;color:white; font-weight:bold;border-bottom:none");

			Label t = new Label("Select");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 1);

			t = new Label("SetterDate");
			//productColRow1.appendCellChild(t, 2);
			t = new Label("Batch No");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:white");
			t = new Label("Product");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			
			t = new Label("Flock No");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:white");
			t = new Label("Bird Age");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:white");
			t = new Label("Laying Date");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:white");
			
			t = new Label("ExistingAttrib");
			//productColRow1.appendCellChild(t, 2);
			t = new Label("EggQty");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);

			/*
			 * t=new Label("Chick:A"); productColRow.appendCellChild(t,1); t=new
			 * Label("Chick:B"); productColRow.appendCellChild(t,1);
			 */
			// female
			t = new Label("Female A");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("Female BP");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("Female B");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("Male A");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("Male BP");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("Male B");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("A COM");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("BP COM");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("B COM");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);

			t = new Label("Chick:C");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("Unhatched");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);
			t = new Label("Burst");
			t.setStyle("font-weight: bold;color:white");
			// productColRow1.appendCellChild(t, 2);

			// ========for extra panel
			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:32px;width:99.5%;");
			grpSelectProd.appendChild(HeaderPanel);
			// end

			grpSelectProd.appendChild(productListPanel);
			// productListPanel.setStyle("height:180px; weight:400px; overflow:auto");
			productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			Timestamp lastDate = Timestamp.valueOf("2020-01-01 10:00:00");
			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				productRow = productRows.newRow();
				
				Timestamp movementDate=(Timestamp)productLine.get(5);
				String movementDate_str = "" + movementDate;
				String movementDate1 = movementDate_str.substring(0, 10);
				
				Label datelabel1 = new Label("Hatcher Date: "+movementDate1);
				datelabel1.setStyle("font-weight: bold;color:Blue");
				if(lastDate.before(movementDate)) {
					productRow.appendCellChild(datelabel1,6);
					productRow.setStyle("background-color: #f0f7f4 ;font-weight: bold; border:1%" );
					lastDate=movementDate;
				}
				addProductLine(productLine,i);

				// 11 Oct 09
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);
				if (m_AvlQty.signum() > -1) {
					total_AvlQty = total_AvlQty.add(m_AvlQty);
				}
			}
			// 09 Nov 09
			summaryRow = summaryRows.newRow();
			Label a = new Label("GrandTotal:" + total_AvlQty);
			a.setStyle("color:green;font-size:10pt");
			summaryRow.appendChild(a);
			if (summaryMap != null && summaryMap.size() > 0) {
				summaryRow = summaryRows.newRow();
				t = new Label("Total");
				t.setStyle("font-weight:bold");
				summaryRow.appendChild(t);

				Set entries = summaryMap.entrySet();
				Iterator it = entries.iterator();
				while (it.hasNext()) {
					Map.Entry entry = (Map.Entry) it.next();
					Vector v1 = new Vector();
					v1 = (Vector) entry.getValue();
					String prodVal = (String) v1.get(0);
					BigDecimal qty1 = (BigDecimal) v1.get(1);
					summaryRow = summaryRows.newRow();
					t = new Label(prodVal + "=" + qty1.setScale(0)+ "");
					t.setStyle("color:blue;font-size:10pt");
					summaryRow.appendChild(t);
				}
			}
			productListPanel.appendChild(summaryLayout);

			log.fine("#" + productList.size());
		}
	} // addBOMLines

	public ArrayList getProductList(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();

		if (typeField_ID_List.size() > 0) {
			Collections.sort(typeField_ID_List);
			for (int i = 0; i < typeField_ID_List.size(); i++) {

				String eggGradeQueryExt = "";

				String productFld_ID = (String) typeField_ID_List.get(i);

				if (productFld_ID != null && !productFld_ID.isEmpty()) {
					eggGradeQueryExt = "" + "AND p.name like '" + productFld_ID + "%' ";
				}
				StringBuffer sql = new StringBuffer("");

				/// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

				sql = new StringBuffer("");
//				sql.append("SELECT" + " s.M_Product_ID,p.Value,p.Name," + // 1,2,3
//						" s.M_Locator_ID, " + // 4
//						" sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable," + // 2 19 Nov 09
//						" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" + // 6,7,8
//						" ,split_part(asi.description,'_',3)" // 9
//						+ "  , coalesce( (select sum(coalesce( "
//						+ "coalesce(MaleAQty  ,0)+coalesce( MaleBPQty ,0)+coalesce( FemaleAQty ,0)+coalesce(FemaleBPQty  ,0)+coalesce(AComQty  ,0) "
//						+ "+coalesce( BPComQty ,0)+coalesce(BComQty  ,0)+coalesce(ChickC  ,0)+coalesce( UnhatchedQty ,0)+coalesce(BurstQty  ,0) "
//						+ ",0)) " + "from t_productiondata  " + "where description like 'ChickProduction%'  "
//						+ "and M_product_ID = s.M_Product_ID and s.M_Locator_ID=M_Locator_ID "
//						+ "and M_AttributeSetInstance_ID = s.M_AttributeSetInstance_ID "
//						+ "and isActive='Y' and isProcessed='N'" + ""
//								+ " group by M_product_ID,M_AttributeSetInstance_ID "
//								+ ""
//								+ " " + "  ) ,0" + ")   as usedQty     " + // 10
//						" FROM M_StorageOnHand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
//						+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
//						+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
//						+
//						// get data by organization and location
//						" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + "" + " AND s.M_Locator_ID=" + M_Locator_ID + "" +
//						// get filter by product category Bird
//						" and s.M_Product_ID=ANY(array(" + " select m_product_id from m_product p" + " where "
//						+ " p.m_product_category_id in (WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ("
//						+ " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Egg' and ad_client_id="
//						+ AD_Client_ID + "" + " UNION"
//						+ " SELECT pc.m_product_category_id, pc.m_product_category_parent_id"
//						+ " FROM included_m_product_category pcr, m_product_category pc"
//						+ " WHERE pc.m_product_category_parent_id = pcr.m_product_category_id)"
//						+ " SELECT m_product_category_id" + " FROM included_m_product_category))::numeric[])" +
//
//						" AND s.AD_Client_ID=" + AD_Client_ID + " " + eggGradeQueryExt
//						+ " AND  (s.QtyOnHand) > 0 and  s.M_AttributeSetInstance_ID>0"
//						+ " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID,s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"
//						+ ///////////// my adddd
//						"");
				
				sql.append( "  select t.M_Product_ID,p.value, p.name,coalesce(MovementQty,0)-coalesce(usagequantity,0),  coalesce(MovementQty,0)-coalesce(usagequantity,0),   "
						+ " t.m_attributesetinstance_ID,asi.description "
						+ " , coalesce (usagequantity,0) as usedQty, "
						+ " t.t_date , "
						+ " t_productiondata_ID, batchno,t.m_product_id  "
						+ " from t_productiondata t   "
						+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (t.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
						+ " INNER JOIN M_Product p ON (t.M_Product_ID=p.M_Product_ID) "
						+ " where t.description = 'HatcherMovement'   and t.AD_Org_ID=" + AD_Org_ID 
						+ " and t.isprocessed ='Y'  and t.isactive ='Y'  "+ "" + eggGradeQueryExt
						+ " and t.hatcher_id ='"+M_Locator_ID
						+ "' and (coalesce(MovementQty,0)-coalesce(usagequantity,0))>0 "
						+ " order by t_date,(p.Value),split_part(asi.description,'_',1),split_part(asi.description,'_',3) "
						+ "");

				System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
				log.fine("InvSQL=" + sql.toString());
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					while (rs.next()) {
						BigDecimal remainQty = rs.getBigDecimal(5);//.subtract(rs.getBigDecimal(10));
						if (remainQty.signum() < 1)
							continue;
						Vector<Object> line = new Vector<Object>();
						line.add(new Boolean(false)); // line0-Selection===================0
						KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
						line.add(pp); // ===========line1[product key pair]
						line.add(rs.getString(7)); // 2-attrib from //=================line2[attrib set from]
						// line.add(rs.getString(5)); // 3-Qty available
						// //================line3[available qty]
						// line.add(rs.getBigDecimal(5).setScale(0).toString()); // 3-Qty available
						// //================line3[available qty]
						line.add(remainQty.setScale(0).toString());
						line.add(rs.getString(6)); // =================line4[attrib set from id]
						line.add(rs.getTimestamp(9)); // =================line5[Egg Grade]
						line.add(rs.getInt(10));
						line.add(rs.getString(11));
						line.add(rs.getInt(12));
						data.add(line);

						// 18 June 09
						int productId = rs.getInt(1);
						String attributesetInstanceFromId = rs.getString(6);
						productIDList.add("" + productId);
						attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);
						String eggGrade = rs.getString(9);
						eggGradeList.add(eggGrade);
					}
					rs.close();
					pstmt.close();
				} catch (SQLException e) {
					log.log(Level.SEVERE, sql.toString(), e);
				}
			}
		} else {

			String eggGradeQueryExt = "";

			StringBuffer sql = new StringBuffer("");

			/// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

			sql = new StringBuffer("");
//			sql.append("SELECT" + " s.M_Product_ID,p.Value,p.Name," + // 1,2,3
//					" s.M_Locator_ID, " + // 4
//					" sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable," + // 2 19 Nov 09
//					" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" + // 6,7,8
//					" ,split_part(asi.description,'_',3)" // 9
//					+ "  , coalesce( (select sum(coalesce( "
//					+ "coalesce(MaleAQty  ,0)+coalesce( MaleBPQty ,0)+coalesce( FemaleAQty ,0)+coalesce(FemaleBPQty  ,0)+coalesce(AComQty  ,0) "
//					+ "+coalesce( BPComQty ,0)+coalesce(BComQty  ,0)+coalesce(ChickC  ,0)+coalesce( UnhatchedQty ,0)+coalesce(BurstQty  ,0) "
//					+ ",0) )" + "from t_productiondata  "
//					+ "where description like 'ChickProduction%'  and s.M_Locator_ID=M_Locator_ID "
//					+ "and M_product_ID = s.M_Product_ID "
//					+ "and M_AttributeSetInstance_ID = s.M_AttributeSetInstance_ID "
//					+ "and isActive='Y' and isProcessed='N'" + " " + " "
//							+ " group by M_product_ID,M_AttributeSetInstance_ID "
//							+ ""
//							+ " ) ,0" + ")   as usedQty     " + // 10
//					" FROM M_StorageOnHand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
//					+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
//					+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
//					+
//					// get data by organization and location
//					" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + "" + " AND s.M_Locator_ID=" + M_Locator_ID + "" +
//					// get filter by product category Bird
//					" and s.M_Product_ID=ANY(array(" + " select m_product_id from m_product p" + " where "
//					+ " p.m_product_category_id in (WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ("
//					+ " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Egg' and ad_client_id="
//					+ AD_Client_ID + "" + " UNION" + " SELECT pc.m_product_category_id, pc.m_product_category_parent_id"
//					+ " FROM included_m_product_category pcr, m_product_category pc"
//					+ " WHERE pc.m_product_category_parent_id = pcr.m_product_category_id)"
//					+ " SELECT m_product_category_id" + " FROM included_m_product_category))::numeric[])" +
//
//					" AND s.AD_Client_ID=" + AD_Client_ID + " " + eggGradeQueryExt
//					+ " AND  (s.QtyOnHand) > 0 and  s.M_AttributeSetInstance_ID>0"
//					+ " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID,s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"
//					+ ///////////// my adddd
//					"");
			
			sql.append( "  select t.M_Product_ID,p.value, p.name,coalesce(MovementQty,0)-coalesce(usagequantity,0),  coalesce(MovementQty,0)-coalesce(usagequantity,0),   "
					+ " t.m_attributesetinstance_ID,asi.description "
					+ " , coalesce (usagequantity,0) as usedQty, "
					+ " t.t_date , "
					+ " t_productiondata_ID, batchno,t.m_product_id  ,split_part(asi.description,'_',3)"
					+ " from t_productiondata t   "
					+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (t.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
					+ " INNER JOIN M_Product p ON (t.M_Product_ID=p.M_Product_ID) "
					+ " where t.description = 'HatcherMovement'    and t.AD_Org_ID=" + AD_Org_ID 
					+ " and t.isprocessed ='Y'  and t.isactive ='Y'  "
					+ " and t.hatcher_id ='"+M_Locator_ID
					+ "' and (coalesce(MovementQty,0)-coalesce(usagequantity,0))>0 "
					+ " order by t_date,(p.Value),split_part(asi.description,'_',1),split_part(asi.description,'_',3) "
					+ "");

			System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
			log.fine("InvSQL=" + sql.toString());
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					BigDecimal remainQty = rs.getBigDecimal(5);//.subtract(rs.getBigDecimal(10));
					if (remainQty.signum() < 1)
						continue;
					Vector<Object> line = new Vector<Object>();
					line.add(new Boolean(false)); // line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
					line.add(pp); // ===========line1[product key pair]
					line.add(rs.getString(7)); // 2-attrib from //=================line2[attrib set from]
					// line.add(rs.getString(5)); // 3-Qty available
					// //================line3[available qty]
					// line.add(rs.getBigDecimal(5).setScale(0).toString()); // 3-Qty available
					// //================line3[available qty]
					line.add(remainQty.setScale(0).toString());
					line.add(rs.getString(6)); // =================line4[attrib set from id]
					line.add(rs.getTimestamp(9)); // =================line5[Egg Grade]
					line.add(rs.getInt(10));
					line.add(rs.getString(11));
					line.add(rs.getInt(12));
					data.add(line);

					// 18 June 09
					int productId = rs.getInt(1);
					String attributesetInstanceFromId = rs.getString(6);
					productIDList.add("" + productId);
					attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);
					String eggGrade = rs.getString(9);
					eggGradeList.add(eggGrade);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}

		}

		System.out.println("data::" + data);
		return data;
	}

	/**
	 * Add ProductLine to this. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine,int i) {
		int productId = 0;
		String attributesetInstanceFrom = "";
		String availableQty = "";
		String attributesetInstanceFromId = "";
		String eggGrade = "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();
		attributesetInstanceFrom = (String) productLine.get(2);
		availableQty = (String) productLine.get(3);

		attributesetInstanceFromId = (String) productLine.get(4);
		eggGrade = "";//(String) productLine.get(5);
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		MAttributeSet mAttributeSet = product.getAttributeSet();
		// VPAttribute1 productAttribute=null;
		if (mAttributeSet != null) {
			mAttributeInstance = new MAttributeInstance(ctx, 0, null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		}

		if (product == null)
			return;

		addDisplay(product, attributesetInstanceFrom, attributesetInstanceFromId, availableQty, mAttributeInstance,
				eggGrade,productLine,i);
	} // addProductLine

	/**
	 * Add Line to Display
	 * 
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */

	private void addDisplay(MProduct product, String attributesetInstanceFrom, String attributesetInstanceFromId,
			String availableQty, MAttributeInstance mAttributeInstance, String eggGrade, Vector productLine,int cc) {
		productRow = productRows.newRow();
		if(cc%3==0)
			productRow.setStyle( "background-color: #f5f0e6 ;color:#e6e8fa; border:1%");
		else if(cc%3==1)
			productRow.setStyle("background-color: #f8f4ff ;color:#fafafa; border:1%" );
		else 
			productRow.setStyle("background-color: #f1f8e9 ;color:#fafafa; border:1%" );

		m_productLine++;
		// select
		boolean selected = false;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getValue();
		m_productList.add(new Integer(M_Product_ID));

		if (!listedProductList.contains(M_Product_ID)) {
			listedProductList.add(M_Product_ID);
		}

//		Timestamp movementDate=(Timestamp)productLine.get(6);
//		String movementDate_str = "" + movementDate;
//		String movDate = movementDate_str.substring(0, 10);

//		if (!hasDateMap1) {
//			dateMap1 = new HashMap();
//			dateMap1 = getmovementInfoForSowingSetterDate();
//			hasDateMap1 = true;
//		} else {
//			// System.out.println("addDisplay-------ELSE-------hasDateMap1:"+hasDateMap1);
//		}

		String key = M_Product_ID + "-" + attributesetInstanceFromId;
//		if (dateMap1.containsKey(key)) {
//			Vector v = (Vector) dateMap1.get(key);
//			if (v != null && v.size() > 0) {
//				movDate = (String) v.get(0);
//				nextMovDate = (Timestamp) v.get(1);
//			} else {
//				movDate = "---";
//			}
//		} else {
//			// System.out.println("not contains----------------");
//		}
//		String tooltiptext = "";
//		if (movDate == null || movDate.equals("")) {
//			Timestamp now = new Timestamp(System.currentTimeMillis());
//			movDate = "----";
//			tooltiptext = "";
//		} else {
//			tooltiptext = "this product was moved from setter to hatcher on this date.";
//		}
		
		
//		String tooltiptext = "this product was moved from setter to hatcher on this date.";
//		Label datelabel = new Label(movDate);
//		datelabel.setTooltiptext(tooltiptext);
//		productRow.appendCellChild(datelabel, 2);
		int t_prodtion_ID= (int) productLine.get(6);
		String batchNo= (String) productLine.get(7);
		Label label = new Label(batchNo);
		label.setTooltiptext("T_ProductionData_ID"+t_prodtion_ID);
		productRow.appendCellChild(label, 1);
		
		// add product Name
		label = new Label(productName);
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);
		// add attrib from
		
		StringTokenizer st = new StringTokenizer(attributesetInstanceFrom, "_");
		int count = 0;
		while (st.hasMoreTokens()) {
			if (count == 0) {
				String f = st.nextToken();
				count++;
				Label flock = new Label(f);
				flock.setTooltiptext(attributesetInstanceFromId);
				productRow.appendCellChild(flock, 1);
				// break;
			}
			if (count == 1) {
				String age = st.nextToken();
				count++;
				Label flock = new Label(age);
				flock.setTooltiptext(attributesetInstanceFromId);
				productRow.appendCellChild(flock, 1);
			}
			if (count == 2) {
				String age = st.nextToken();
				count++;
				Label flock = new Label(age);
				flock.setTooltiptext(attributesetInstanceFrom);
				productRow.appendCellChild(flock, 2);
			}
		}
		
		
		
//		Label labelAttributesetInstanceFrom = new Label(attributesetInstanceFrom);
//		labelAttributesetInstanceFrom.setTooltiptext("" + attributesetInstanceFromId);
//		productRow.appendCellChild(labelAttributesetInstanceFrom, 2);
		
		
		m_attributesetInsFromList.add(attributesetInstanceFromId);

		// add avl Qty
		Label labelAvailableQty = new Label(availableQty);
		productRow.appendCellChild(labelAvailableQty, 2);
		m_AvlQtyList.add(availableQty);

		///////////////////////////////////////////////////
		/*
		 * //add chick_A_Qty Textbox chick_A_Qty = new Textbox();
		 * chick_A_Qty.setValue("0"); chick_A_Qty.setWidth("50px");
		 * chick_A_Qty.setEnabled(selected); productRow.appendCellChild(chick_A_Qty,1);
		 * m_chick_A_QtyList.add(chick_A_Qty); if(eggGrade.equals("B")) {
		 * chick_A_Qty.setDisabled(true); }
		 * 
		 * //add chick_B_Qty Textbox chick_B_Qty = new Textbox();
		 * chick_B_Qty.setValue("0"); chick_B_Qty.setWidth("50px");
		 * chick_B_Qty.setEnabled(selected); productRow.appendCellChild(chick_B_Qty,1);
		 * m_chick_B_QtyList.add(chick_B_Qty);
		 * 
		 */

		Textbox m_chick_Female_A_Qty = new Textbox();
		m_chick_Female_A_Qty.setValue("0");
		m_chick_Female_A_Qty.setWidth("50px");
		m_chick_Female_A_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Female_A_Qty, 2);
		m_chick_Female_A_QtyList.add(m_chick_Female_A_Qty);

		Textbox m_chick_Female_BP_Qty = new Textbox();
		m_chick_Female_BP_Qty.setValue("0");
		m_chick_Female_BP_Qty.setWidth("50px");
		m_chick_Female_BP_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Female_BP_Qty, 2);
		m_chick_Female_BP_QtyList.add(m_chick_Female_BP_Qty);
		
		Textbox m_chick_Female_B_Qty = new Textbox();
		m_chick_Female_B_Qty.setValue("0");
		m_chick_Female_B_Qty.setWidth("50px");
		m_chick_Female_B_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Female_B_Qty, 2);
		m_chick_Female_B_QtyList.add(m_chick_Female_B_Qty);

		Textbox m_chick_Male_A_Qty = new Textbox();
		m_chick_Male_A_Qty.setValue("0");
		m_chick_Male_A_Qty.setWidth("50px");
		m_chick_Male_A_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Male_A_Qty, 2);
		m_chick_Male_A_QtyList.add(m_chick_Male_A_Qty);

		Textbox m_chick_Male_BP_Qty = new Textbox();
		m_chick_Male_BP_Qty.setValue("0");
		m_chick_Male_BP_Qty.setWidth("50px");
		m_chick_Male_BP_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Male_BP_Qty, 2);
		m_chick_Male_BP_QtyList.add(m_chick_Male_BP_Qty);
		
		Textbox m_chick_Male_B_Qty = new Textbox();
		m_chick_Male_B_Qty.setValue("0");
		m_chick_Male_B_Qty.setWidth("50px");
		m_chick_Male_B_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Male_B_Qty, 2);
		m_chick_Male_B_QtyList.add(m_chick_Male_B_Qty);

		Textbox m_chick_A_COM_Qty = new Textbox();
		m_chick_A_COM_Qty.setValue("0");
		m_chick_A_COM_Qty.setWidth("50px");
		m_chick_A_COM_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_A_COM_Qty, 2);
		m_chick_A_COM_QtyList.add(m_chick_A_COM_Qty);

		Textbox m_chick_BP_COM_Qty = new Textbox();
		m_chick_BP_COM_Qty.setValue("0");
		m_chick_BP_COM_Qty.setWidth("50px");
		m_chick_BP_COM_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_BP_COM_Qty, 2);
		m_chick_BP_COM_QtyList.add(m_chick_BP_COM_Qty);

		Textbox m_chick_B_COM_Qty = new Textbox();
		m_chick_B_COM_Qty.setValue("0");
		m_chick_B_COM_Qty.setWidth("50px");
		m_chick_B_COM_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_B_COM_Qty, 2);
		m_chick_B_COM_QtyList.add(m_chick_B_COM_Qty);

		///////////////////////////////////////////////
		// add chick_C_Qty
		Textbox chick_C_Qty = new Textbox();
		chick_C_Qty.setValue("0");
		chick_C_Qty.setWidth("50px");
		chick_C_Qty.setEnabled(selected);
		productRow.appendCellChild(chick_C_Qty, 2);
		m_chick_C_QtyList.add(chick_C_Qty);

		// add egg_unhatched_Qty
		Textbox egg_Unhatched_Qty = new Textbox();
		egg_Unhatched_Qty.setValue("0");
		egg_Unhatched_Qty.setWidth("50px");
		egg_Unhatched_Qty.setEnabled(selected);
		productRow.appendCellChild(egg_Unhatched_Qty, 2);
		m_egg_Unhatched_QtyList.add(egg_Unhatched_Qty);

		// 01 Aug 09
		BigDecimal a = new BigDecimal(availableQty);
		if (a.signum() != 1) {
			cb.setEnabled(false);
		} else {
			// 14 Oct 09
			Vector v = new Vector();
			BigDecimal sumQty = Env.ZERO;
			BigDecimal qty2 = new BigDecimal(availableQty);
			if (summaryMap.containsKey("" + M_Product_ID)) {
				v = (Vector) summaryMap.get("" + M_Product_ID);
				BigDecimal qty1 = Env.ZERO;
				qty1 = (BigDecimal) v.get(1);
				sumQty = qty1.add(qty2);
				v.set(1, sumQty);
			} else {
				sumQty = qty2;
				v.add(0, product.getValue());
				v.add(1, sumQty);
				summaryMap.put("" + M_Product_ID, v);
			}
		}
		// System.out.println("add display end");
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

			//////////////////////////////// my enable okk
			enableOK();

		} // JCheckBox or JRadioButton
			// OK
		else if (source == typeField) {
			typeEgg = "";
			typeField_ID_List.clear();
			Set set = typeField.getSelectedItems();
			Iterator iter = set.iterator();
			int x = 0;
			while (iter.hasNext()) {
				ListItem listitemProduct = (ListItem) iter.next();
				Object productFieldvalue = null;
				KeyNamePair productFieldKeyNamePair = null;
				if (listitemProduct != null) {
					productFieldKeyNamePair = (KeyNamePair) listitemProduct.getValue();
					productFieldvalue = productFieldKeyNamePair.getKey();
					typeEgg = productFieldKeyNamePair.getName();
					
					if(typeEgg.equals("--Select--")) {						
						continue;
					}
					
					typeField_ID_List.add("" + typeEgg);
				}
			}
			createMainPanel();
			enableOK();

		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();
			String errMsg = "";
			String exceptionMsg = "";
			if (btnName != null && btnName.equals("btnOk")) {
				// 29 July 09
				if (isEntered) {
					FDialog.error(m_WindowNo, form, "Close This Window And Provide Entry Again ");
					return;
				} else {
					isEntered = true;
				}
				try {
					// Muntasim 20 May 09
					String isPeriodOpen = isPeriodOpen();
					if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
						isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
						isEntered = false;// 29 July 09
						return;
					}
					// 04 June 09
					String givenProductionList_msg = "<br><b><font size=1>Confirm Production Qty.</font></b>";
					givenProductionList_msg = givenProductionList_msg + "<br>";

					String productName = "";
					MProduct product1 = null;

					BigDecimal TotalQty = Env.ZERO;
					BigDecimal TotalProductionQty = Env.ZERO;
					BigDecimal TotalUnhatchedQty = Env.ZERO;
					BigDecimal internalUseQty = Env.ZERO; // 27 Dec 10
					// 11 Oct 09
					/*
					 * BigDecimal Total_chick_A_Qty=Env.ZERO; BigDecimal Total_chick_B_Qty=Env.ZERO;
					 * BigDecimal Total_chick_BP_Qty=Env.ZERO;
					 * 
					 */

					BigDecimal Total_m_chick_Female_A_Qty = Env.ZERO;
					BigDecimal Total_m_chick_Female_BP_Qty = Env.ZERO;
					BigDecimal Total_m_chick_A_COM_Qty = Env.ZERO;
					BigDecimal Total_m_chick_BP_COM_Qty = Env.ZERO;
					BigDecimal Total_m_chick_B_COM_Qty = Env.ZERO;
					BigDecimal Total_m_chick_Male_A_Qty = Env.ZERO;
					BigDecimal Total_m_chick_Male_BP_Qty = Env.ZERO;
					
					BigDecimal Total_m_chick_Female_B_Qty = Env.ZERO;
					BigDecimal Total_m_chick_Male_B_Qty = Env.ZERO;

					BigDecimal Total_chick_C_Qty = Env.ZERO;

					BigDecimal m_chick_Female_A_Qty = Env.ZERO;
					BigDecimal m_chick_Female_BP_Qty = Env.ZERO;
					BigDecimal m_chick_A_COM_Qty = Env.ZERO;
					BigDecimal m_chick_BP_COM_Qty = Env.ZERO;
					BigDecimal m_chick_B_COM_Qty = Env.ZERO;
					BigDecimal m_chick_Male_A_Qty = Env.ZERO;
					BigDecimal m_chick_Male_BP_Qty = Env.ZERO;
					
					BigDecimal m_chick_Female_B_Qty = Env.ZERO;
					BigDecimal m_chick_Male_B_Qty = Env.ZERO;


					// 28 Oct 09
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

					int M_LocatorTo_ID = 0;
					M_LocatorTo_ID = getChicksDeliveryAreaLocators("" + M_Warehouse_ID);
					System.out.print("M_LocatorTo_ID::" + M_LocatorTo_ID);
					if (M_LocatorTo_ID == 0) {

						FDialog.error(m_WindowNo, form, "Error", "No chickDeliveryArea Locator");
						isEntered = false;// 29 July 09
						return;
					}

					// Locator
					Object locatorFieldvalue = null;
					ListItem listitem = locatorField.getSelectedItem();
					KeyNamePair locatorFieldKeyNamePair = null;
					int M_Locator_ID = 0;
					if (listitem != null) {
						locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
						locatorFieldvalue = locatorFieldKeyNamePair.getKey();
					}

					if (locatorFieldvalue != null) {
						M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
					}
					Timestamp DateTrx = (Timestamp) dateField.getValue();

					String qryExtn = "" + ad_warehouse_id;
					KeyNamePair[] keyNamePair = getInternalUseLocator("" + qryExtn);
					System.out.println("keyNamePair ::" + keyNamePair + "keyNamePair.length::" + keyNamePair.length);
					if (keyNamePair != null && keyNamePair.length == 2) {
						String m_internalUse_locator_id_str = keyNamePair[1].getID();
						System.out.println("keyNamePair[i].getID() ::" + keyNamePair[1].getID());
						m_internalUse_locator_id = Integer.parseInt(m_internalUse_locator_id_str);
						m_internalUse_locator_name = keyNamePair[1].getName();
					} else {
						// FDialog.error(m_WindowNo, form, "FillMandatory", "No Internal Use locator");
						// isEntered=false;// 29 July 09
						// return;
					}

					Male_Chick_ID = 0;
					Female_Chick_ID = 0;

					m_chick_Male_Produce_Qty = Env.ZERO;
					m_chick_Female_Produce_Qty = Env.ZERO;

					issueData_for_Female.clear();
					issueData_for_Male.clear();

					coProduct_for_Female.clear();
					coProduct_for_Male.clear();

					// validations
					boolean isAtLeastOneSelected = false;
					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							// 03 Jan 10
							BigDecimal LineChickQty = Env.ZERO;
							BigDecimal LineinternalUseQty = Env.ZERO;

							m_chick_Female_A_Qty = Env.ZERO;
							m_chick_Female_BP_Qty = Env.ZERO;
							m_chick_A_COM_Qty = Env.ZERO;
							m_chick_BP_COM_Qty = Env.ZERO;
							m_chick_B_COM_Qty = Env.ZERO;
							m_chick_Male_A_Qty = Env.ZERO;
							m_chick_Male_BP_Qty = Env.ZERO;
							
							m_chick_Female_B_Qty = Env.ZERO;
							m_chick_Male_B_Qty = Env.ZERO;

							// 28 Oct 09
							TotalQty = Env.ZERO;
							isAtLeastOneSelected = true;
							int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
							product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
							productName = product1.getValue();

							String m_AvlQty_str = (String) m_AvlQtyList.get(i);
							BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

							String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId = Integer.parseInt(m_attributesetInsFromId_str);

							MAttributeSetInstance mAttributeSetInstanceFrom = new MAttributeSetInstance(ctx,
									m_attributesetInsFromId, null);
							String mAttributeSetInstanceFromDesc = mAttributeSetInstanceFrom.getDescription();

							givenProductionList_msg = givenProductionList_msg + "" + "<tr>"
									+ "<td colspan=2 BGCOLOR='#87AFC7'><font size=1>Product:" + productName
									+ "</font></td>" + "<td colspan=2 BGCOLOR='#FFFF00'><font size=1>Attrib:"
									+ mAttributeSetInstanceFromDesc + "</font></td>"
									+ "<td colspan=2 BGCOLOR='#4E9258'><font size=1>EggQty:" + m_AvlQty + "</font></td>"
									+ "</tr>";

							if (isMale(productName)) {

								try {
									m_chick_Male_A_Qty = new BigDecimal(
											((Textbox) m_chick_Male_A_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_Male_A_Qty)) {
										FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Male-A Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_Male_A_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Male-A Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Male-A Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}

								Total_m_chick_Male_A_Qty = Total_m_chick_Male_A_Qty.add(m_chick_Male_A_Qty);

								if ((product1.getM_Product_Category().getName().equals("LayerPEgg"))) {

									try {
										m_chick_Female_A_Qty = new BigDecimal(
												((Textbox) m_chick_Female_A_QtyList.get(i)).getValue());
										if (!isIntegerValue(m_chick_Female_A_Qty)) {
											FDialog.error(m_WindowNo, form, "Error",
													"Please enter Correct Female-A Qty.");
											isEntered = false;
											return;
										}
										if (m_chick_Female_A_Qty.compareTo(Env.ZERO) < 0) {
											FDialog.error(m_WindowNo, form, "Error",
													"Female-A Qty must be greater than or equl Zero for "
															+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
															+ "]");
											isEntered = false;// 29 July 09
											return;
										}
									} catch (Exception e2) {
										// NumberFormatException
										System.out.println("Exception:" + e2.getMessage());
										FDialog.error(m_WindowNo, form, "Error", "Give correct Female-A Entry for "
												+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
										isEntered = false;// 29 July 09
										return;
									}
									Total_m_chick_Female_A_Qty = Total_m_chick_Female_A_Qty.add(m_chick_Female_A_Qty);
								}

								//
								try {
									m_chick_Male_BP_Qty = new BigDecimal(
											((Textbox) m_chick_Male_BP_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_Male_BP_Qty)) {
										FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Male-BP Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_Male_BP_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Male-BP Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Male-BP Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
								Total_m_chick_Male_BP_Qty = Total_m_chick_Male_BP_Qty.add(m_chick_Male_BP_Qty);
								//
								try {
									m_chick_A_COM_Qty = new BigDecimal(
											((Textbox) m_chick_A_COM_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_A_COM_Qty)) {
										FDialog.error(m_WindowNo, form, "Error",
												"Please enter Correct Female-A-Com Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_A_COM_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Female-A-Com Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Female-A-Com Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
								Total_m_chick_A_COM_Qty = Total_m_chick_A_COM_Qty.add(m_chick_A_COM_Qty);
								//
								try {
									m_chick_BP_COM_Qty = new BigDecimal(
											((Textbox) m_chick_BP_COM_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_BP_COM_Qty)) {
										FDialog.error(m_WindowNo, form, "Error",
												"Please enter Correct Female_BP_plus Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_BP_COM_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Female_BP_plus Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Female_BP_plus Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
								Total_m_chick_BP_COM_Qty = Total_m_chick_BP_COM_Qty.add(m_chick_BP_COM_Qty);
								//
								try {
									m_chick_B_COM_Qty = new BigDecimal(
											((Textbox) m_chick_B_COM_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_B_COM_Qty)) {
										FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Female_B Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_B_COM_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Female_B Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Female_B Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
								Total_m_chick_B_COM_Qty = Total_m_chick_B_COM_Qty.add(m_chick_B_COM_Qty);

								// --MO product & qty
								if (Male_Chick_ID <= 0) {
									Male_Chick_ID = getBomProduct(M_Product_ID1);
								}
								m_chick_Male_Produce_Qty = m_chick_Male_Produce_Qty.add(m_chick_Male_A_Qty);// .add(m_chick_Male_BP_Qty);

							}
							// -------female egg
							else {

								try {
									m_chick_Female_A_Qty = new BigDecimal(
											((Textbox) m_chick_Female_A_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_Female_A_Qty)) {
										FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Female-A Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_Female_A_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Female-A Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Female-A Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
								Total_m_chick_Female_A_Qty = Total_m_chick_Female_A_Qty.add(m_chick_Female_A_Qty);

								if ((product1.getM_Product_Category().getName().equals("LayerPEgg"))) {
									try {
										m_chick_Male_A_Qty = new BigDecimal(
												((Textbox) m_chick_Male_A_QtyList.get(i)).getValue());
										if (!isIntegerValue(m_chick_Male_A_Qty)) {
											FDialog.error(m_WindowNo, form, "Error",
													"Please enter Correct Male-A Qty.");
											isEntered = false;
											return;
										}
										if (m_chick_Male_A_Qty.compareTo(Env.ZERO) < 0) {
											FDialog.error(m_WindowNo, form, "Error",
													"Male-A Qty must be greater than or equl Zero for "
															+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
															+ "]");
											isEntered = false;// 29 July 09
											return;
										}
									} catch (Exception e2) {
										// NumberFormatException
										System.out.println("Exception:" + e2.getMessage());
										FDialog.error(m_WindowNo, form, "Error", "Give correct Male-A Entry for "
												+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
										isEntered = false;// 29 July 09
										return;
									}
									Total_m_chick_Male_A_Qty = Total_m_chick_Male_A_Qty.add(m_chick_Male_A_Qty);
								}
								//
								try {
									m_chick_Female_BP_Qty = new BigDecimal(
											((Textbox) m_chick_Female_BP_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_Female_BP_Qty)) {
										FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Female-BP Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_Female_BP_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Female-BP Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Female-BP Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
								Total_m_chick_Female_BP_Qty = Total_m_chick_Female_BP_Qty.add(m_chick_Female_BP_Qty);
								//
								try {
									m_chick_A_COM_Qty = new BigDecimal(
											((Textbox) m_chick_A_COM_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_A_COM_Qty)) {
										FDialog.error(m_WindowNo, form, "Error",
												"Please enter Correct Female-A-Com Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_A_COM_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Female-A-Com Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Female-A-Com Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
								Total_m_chick_A_COM_Qty = Total_m_chick_A_COM_Qty.add(m_chick_A_COM_Qty);
								//
								try {
									m_chick_BP_COM_Qty = new BigDecimal(
											((Textbox) m_chick_BP_COM_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_BP_COM_Qty)) {
										FDialog.error(m_WindowNo, form, "Error",
												"Please enter Correct Female_BP_plus Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_BP_COM_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Female_BP_plus Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Female_BP_plus Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
								Total_m_chick_BP_COM_Qty = Total_m_chick_BP_COM_Qty.add(m_chick_BP_COM_Qty);
								//
								try {
									m_chick_B_COM_Qty = new BigDecimal(
											((Textbox) m_chick_B_COM_QtyList.get(i)).getValue());
									if (!isIntegerValue(m_chick_B_COM_Qty)) {
										FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Female_B Qty.");
										isEntered = false;
										return;
									}
									if (m_chick_B_COM_Qty.compareTo(Env.ZERO) < 0) {
										FDialog.error(m_WindowNo, form, "Error",
												"Female_B Qty must be greater than or equl Zero for "
														+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
														+ "]");
										isEntered = false;// 29 July 09
										return;
									}
								} catch (Exception e2) {
									// NumberFormatException
									System.out.println("Exception:" + e2.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Female_B Entry for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
								Total_m_chick_B_COM_Qty = Total_m_chick_B_COM_Qty.add(m_chick_B_COM_Qty);

								// --MO product & qty
								if (Female_Chick_ID <= 0) {
									Female_Chick_ID = getBomProduct(M_Product_ID1);
								}
								m_chick_Female_Produce_Qty = m_chick_Female_Produce_Qty.add(m_chick_Female_A_Qty);// .add(m_chick_Female_BP_Qty);
								if (Female_Chick_ID > 1) {
									MProduct doc = new MProduct(Env.getCtx(), Female_Chick_ID, null);
									if (doc.getM_Product_Category().getName().equals("BroilerCChick")) {
										if (m_chick_A_COM_Qty.signum() == 1) {
											m_chick_Female_Produce_Qty = m_chick_Female_Produce_Qty
													.add(m_chick_A_COM_Qty);
										}
									}
								}

								// m_chick_A_COM_Qty
							}

							BigDecimal chick_C_Qty = Env.ZERO;
							try {
								chick_C_Qty = new BigDecimal(((Textbox) m_chick_C_QtyList.get(i)).getValue());
								if (!isIntegerValue(chick_C_Qty)) {
									FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;
									return;
								}
								if (chick_C_Qty.compareTo(Env.ZERO) < 0) {
									FDialog.error(m_WindowNo, form, "Error",
											"C Qty must be greater than or equl Zero for " + product1.getValue() + "["
													+ mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
							} catch (Exception e2) {
								// NumberFormatException
								System.out.println("Exception:" + e2.getMessage());
								FDialog.error(m_WindowNo, form, "Error", "Give correct C Entry for for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
							Total_chick_C_Qty = Total_chick_C_Qty.add(chick_C_Qty);

							BigDecimal egg_Unhatched_Qty = Env.ZERO;
							try {
								egg_Unhatched_Qty = new BigDecimal(
										((Textbox) m_egg_Unhatched_QtyList.get(i)).getValue());
								if (!isIntegerValue(egg_Unhatched_Qty)) {
									FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Unhatched Qty for "
											+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;
									return;
								}
								if (egg_Unhatched_Qty.compareTo(Env.ZERO) < 0) {
									FDialog.error(m_WindowNo, form, "Error",
											"Egg Unhatched  Qty must be greater than or equl Zero for "
													+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
									isEntered = false;// 29 July 09
									return;
								}
							} catch (Exception e2) {
								// NumberFormatException
								System.out.println("Exception:" + e2.getMessage());
								FDialog.error(m_WindowNo, form, "Error", "Give correct Unhatched Entry for for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
							
							//===========female and male B
							try {
								m_chick_Female_B_Qty = new BigDecimal(
										((Textbox) m_chick_Female_B_QtyList.get(i)).getValue());
								if (!isIntegerValue(m_chick_Female_B_Qty)) {
									FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Female-B Qty.");
									isEntered = false;
									return;
								}
								if (m_chick_Female_B_Qty.compareTo(Env.ZERO) < 0) {
									FDialog.error(m_WindowNo, form, "Error",
											"Female-B Qty must be greater than or equl Zero for "
													+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
													+ "]");
									isEntered = false;// 29 July 09
									return;
								}
							} catch (Exception e2) {
								// NumberFormatException
								System.out.println("Exception:" + e2.getMessage());
								FDialog.error(m_WindowNo, form, "Error", "Give correct Female-B Entry for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
							Total_m_chick_Female_B_Qty = Total_m_chick_Female_B_Qty.add(m_chick_Female_B_Qty);

							try {
								m_chick_Male_B_Qty = new BigDecimal(
										((Textbox) m_chick_Male_B_QtyList.get(i)).getValue());
								if (!isIntegerValue(m_chick_Male_B_Qty)) {
									FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Male-B Qty.");
									isEntered = false;
									return;
								}
								if (m_chick_Male_B_Qty.compareTo(Env.ZERO) < 0) {
									FDialog.error(m_WindowNo, form, "Error",
											"Male-B Qty must be greater than or equl Zero for "
													+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc
													+ "]");
									isEntered = false;// 29 July 09
									return;
								}
							} catch (Exception e2) {
								// NumberFormatException
								System.out.println("Exception:" + e2.getMessage());
								FDialog.error(m_WindowNo, form, "Error", "Give correct Male-B Entry for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
							Total_m_chick_Male_B_Qty = Total_m_chick_Male_B_Qty.add(m_chick_Male_B_Qty);


							givenProductionList_msg = givenProductionList_msg + "" + "<tr tBGCOLOR='#C0C0C0'>"
									+ "<td><font size=-2>Chick:Female A</font></td>"
									+ "<td><font size=-2>Chick:Female BP</font></td>"
									+ "<td><font size=-2>Chick:Female B</font></td>"
									+ "<td><font size=-2>Chick:Male A</font></td>"
									+ "<td><font size=-2>Chick:Male BP</font></td>"
									+ "<td><font size=-2>Chick:Male B</font></td>"
									+ "<td><font size=-2>Chick:A COM</font></td>"
									+ "<td><font size=-2>Chick:BP COM</font></td>"
									+ "<td><font size=-2>Chick:B COM</font></td>"
									+ "<td><font size=-2>Chick:C</font></td>"
									+ "<td><font size=-2>Unhatched</font></td>"
									// + "<td><font size=-2>Burst</font></td>"
									+ "</tr>";
							givenProductionList_msg = givenProductionList_msg + "" + "<tr>" +
							// "<td><font size=-2>"+chick_A_Qty+"</font></td>" +
							// "<td><font size=-2>"+chick_B_Qty+"</font></td>" +
							// "<td><font size=-2>"+chick_BP_Qty+"</font></td>" +
									"<td><font size=-2>" + m_chick_Female_A_Qty + "</font></td>" 
							+ "<td><font size=-2>"
									+ m_chick_Female_BP_Qty + "</font></td>" 
									+ "<td><font size=-2>" + m_chick_Female_B_Qty
									+ "</font></td>"
							+ "<td><font size=-2>" + m_chick_Male_A_Qty
									+ "</font></td>" + "<td><font size=-2>" + m_chick_Male_BP_Qty 
									+ "<td><font size=-2>" + m_chick_Male_B_Qty
									+ "</font></td>"
									+ "</font></td>"
									+ "<td><font size=-2>" + m_chick_A_COM_Qty + "</font></td>" + "<td><font size=-2>"
									+ m_chick_BP_COM_Qty + "</font></td>" + "<td><font size=-2>" + m_chick_B_COM_Qty
									+ "</font></td>" + "<td><font size=-2>" + chick_C_Qty + "</font></td>"
									+ "<td><font size=-2>" + egg_Unhatched_Qty + "</font></td>"
									// + "<td><font size=-2>"+ egg_Burst_Qty + "</font></td>"
									+ "</tr>" + "";

							TotalUnhatchedQty = TotalUnhatchedQty.add(egg_Unhatched_Qty);
							// TotalBurstQty = TotalBurstQty.add(egg_Burst_Qty);

							/*
							 * TotalQty=TotalQty.add(chick_A_Qty); TotalQty=TotalQty.add(chick_B_Qty);
							 * TotalQty=TotalQty.add(chick_BP_Qty);
							 */

							TotalQty = TotalQty.add(chick_C_Qty);
							
							TotalQty=TotalQty.add(m_chick_Male_B_Qty);
							TotalQty=TotalQty.add(m_chick_Female_B_Qty);
							
							LineChickQty = TotalQty;// 03 Jan 11
							TotalQty = TotalQty.add(egg_Unhatched_Qty);
							// TotalQty = TotalQty.add(egg_Burst_Qty);

							if (isMale(productName)) {

								LineChickQty = LineChickQty.add(m_chick_Male_A_Qty);
								LineChickQty = LineChickQty.add(m_chick_Male_BP_Qty);
								LineChickQty = LineChickQty.add(m_chick_A_COM_Qty);
								LineChickQty = LineChickQty.add(m_chick_BP_COM_Qty);
								LineChickQty = LineChickQty.add(m_chick_B_COM_Qty);

								TotalQty = TotalQty.add(m_chick_Male_A_Qty);
								TotalQty = TotalQty.add(m_chick_Male_BP_Qty);
								TotalQty = TotalQty.add(m_chick_A_COM_Qty);
								TotalQty = TotalQty.add(m_chick_BP_COM_Qty);
								TotalQty = TotalQty.add(m_chick_B_COM_Qty);

								if ((product1.getM_Product_Category().getName().equals("LayerPEgg"))) {
									LineChickQty = LineChickQty.add(m_chick_Female_A_Qty);
									TotalQty = TotalQty.add(m_chick_Female_A_Qty);
								}
							} else {

								LineChickQty = LineChickQty.add(m_chick_Female_A_Qty);
								LineChickQty = LineChickQty.add(m_chick_Female_BP_Qty);
								LineChickQty = LineChickQty.add(m_chick_A_COM_Qty);
								LineChickQty = LineChickQty.add(m_chick_BP_COM_Qty);
								LineChickQty = LineChickQty.add(m_chick_B_COM_Qty);

								TotalQty = TotalQty.add(m_chick_Female_A_Qty);
								TotalQty = TotalQty.add(m_chick_Female_BP_Qty);
								TotalQty = TotalQty.add(m_chick_A_COM_Qty);
								TotalQty = TotalQty.add(m_chick_BP_COM_Qty);
								TotalQty = TotalQty.add(m_chick_B_COM_Qty);

								if ((product1.getM_Product_Category().getName().equals("LayerPEgg"))) {
									LineChickQty = LineChickQty.add(m_chick_Male_A_Qty);
									TotalQty = TotalQty.add(m_chick_Male_A_Qty);
								}
							}

							// 03 Jan 11
							LineinternalUseQty = egg_Unhatched_Qty;
							if (LineChickQty.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"Total LineChickQty must be greater than Zero for " + product1.getValue() + "["
												+ mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
							// Muntasim 31 May 09 code blocked erased.
							if (TotalQty.compareTo(m_AvlQty) != 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"(chick A qty +chick A com qty+ chick B qty + chick BP qty +chick C qty +Egg Unhatched qty    ) must be equal to EggQty .["
												+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
							// 14 Oct 09
							// TotalQty> 0
							if (TotalQty.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error", "Total Qty must be greater than Zero for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
						}
					}

					// if no row selected
					if (!isAtLeastOneSelected) {
						FDialog.error(m_WindowNo, form, "Error",
								"No record has been selected.Please click on Cancel to exit.");
						isEntered = false;// 29 July 09
						return;
					}

					// ===============unprocessed data
					/*
					 * boolean isunprocessed= checkUnprocessedata(AD_Org_ID, M_Locator_ID);
					 * if(isunprocessed) { FDialog.error(m_WindowNo, form, "Error",
					 * "Previous record not approved yet."); isEntered=false;// 29 July 09 return; }
					 */
					// 11 Oct 09
					givenProductionList_msg = givenProductionList_msg + "" + "<tr BGCOLOR='#29d5ef'>"
							+ "<td><font size=-2>TotalChick:Female A</font></td>"
							+ "<td><font size=-2>TotalChick:Female BP</font></td>"
							+ "<td><font size=-2>TotalChick:Female B</font></td>"
							+ "<td><font size=-2>TotalChick:Male A</font></td>"
							+ "<td><font size=-2>TotalChick:Male BP</font></td>"
							+ "<td><font size=-2>TotalChick:Male B</font></td>"
							+ "<td><font size=-2>TotalChick:A COM</font></td>"
							+ "<td><font size=-2>TotalChick:BP COM</font></td>"
							+ "<td><font size=-2>TotalChick:B COM</font></td>"
							+ "<td><font size=-2>TotalChick:C</font></td>"
							+ "<td><font size=-2>Total Unhatched</font></td>"
							//+ "<td><font size=-2>Total Burst</font></td>" 
							+ "</tr>";
					givenProductionList_msg = givenProductionList_msg + "" + "<tr>" 
							+ "<td><font size=-2>"+ Total_m_chick_Female_A_Qty + "</font></td>" 
							+ "<td><font size=-2>"
							+ Total_m_chick_Female_BP_Qty + "</font></td>" +
							"<td><font size=-2>"+ Total_m_chick_Female_B_Qty + "</font></td>"+ 
							"<td><font size=-2>"
							+ Total_m_chick_Male_A_Qty + "</font></td>" + "<td><font size=-2>"
							+ Total_m_chick_Male_BP_Qty + "</font></td>" +
							"<td><font size=-2>"+ Total_m_chick_Male_B_Qty + "</font></td>"+ 
							"<td><font size=-2>"
							+ Total_m_chick_A_COM_Qty + "</font></td>" + "<td><font size=-2>" + Total_m_chick_BP_COM_Qty
							+ "</font></td>" + "<td><font size=-2>" + Total_m_chick_B_COM_Qty + "</font></td>"
							+ "<td><font size=-2>" + Total_chick_C_Qty + "</font></td>" + "<td><font size=-2>"
							+ TotalUnhatchedQty + "</font></td>"
							// + "<td><font size=-2>" + TotalBurstQty + "</font></td>"
							+ "</tr>" + "";
					BigDecimal Total_chick = Env.ZERO;
					BigDecimal Total_wastage_egg = Env.ZERO;
					BigDecimal Total_egg = Env.ZERO;

					Total_chick = Total_chick.add(Total_m_chick_Female_BP_Qty).add(Total_m_chick_Male_A_Qty)
							.add(Total_m_chick_Female_A_Qty).add(Total_m_chick_Male_BP_Qty).add(Total_m_chick_A_COM_Qty)
							.add(Total_m_chick_BP_COM_Qty).add(Total_m_chick_B_COM_Qty)
							.add(m_chick_Male_B_Qty).add(m_chick_Female_B_Qty);

					// Total_chick=Total_chick.add(Total_chick_B_Qty);
					//// Total_chick=Total_chick.add(Total_chick_BP_Qty);
					// Total_chick=Total_chick.add(LineChickQty);
					Total_wastage_egg = Total_wastage_egg.add(TotalUnhatchedQty);
					Total_wastage_egg = Total_wastage_egg.add(Total_chick_C_Qty);
					Total_egg = Total_egg.add(Total_chick);
					Total_egg = Total_egg.add(Total_wastage_egg);

					givenProductionList_msg = givenProductionList_msg + "" + "<tr>"
							+ "<td colspan=2><font size=-1>Hatched:<b>" + Total_chick + "</b></font></td>"
							+ "<td colspan=2><font size=-1>Scrap:<b>" + Total_wastage_egg + "</b></font></td>"
							+ "<td colspan=2><font size=-1>EggUsed:<b>" + Total_egg + "</b></font></td>" + "</tr>" + "";
					givenProductionList_msg = "<table border='1'>" + givenProductionList_msg + "</table>";
					givenProductionList_msg = givenProductionList_msg + "<table>";
					

					////// --co_producttt
					if (Female_Chick_ID > 0) {
						coProduct_for_Female = getCo_product(Female_Chick_ID);
					}
					if (Male_Chick_ID > 0) {
						coProduct_for_Male = getCo_product(Male_Chick_ID);
					}

					if (Female_Chick_ID <= 0 && Male_Chick_ID <= 0) {
						//FDialog.error(m_WindowNo, form, "Error", "no product found for MFG");
						//isEntered = false;// 29 July 09
						//return;
					} else {

					}
					if (m_chick_Female_Produce_Qty.compareTo(Env.ZERO) <= 0
							&& m_chick_Male_Produce_Qty.compareTo(Env.ZERO) <= 0) {
						//FDialog.error(m_WindowNo, form, "Error", "no produced qty found for MFG");
						//isEntered = false;// 29 July 09
						//return;

					} else {

					}

					if (Female_Chick_ID > 0) {
						if (m_chick_Female_Produce_Qty.compareTo(Env.ZERO) <= 0) {
						//	FDialog.error(m_WindowNo, form, "Error", "no produced qty found for MFG");
							//isEntered = false;// 29 July 09
							//return;
						}

					}

					if (Male_Chick_ID > 0) {
						if (m_chick_Male_Produce_Qty.compareTo(Env.ZERO) <= 0) {
						//	FDialog.error(m_WindowNo, form, "Error", "no produced qty found for MFG");
						//	isEntered = false;// 29 July 09
						//	return;
						}

					}

					/////
					issueData_for_Female.clear();
					issueData_for_Male.clear();

					issueProductData_for_Female.clear();
					issueProductData_for_Male.clear();

					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							TotalQty = Env.ZERO;
							isAtLeastOneSelected = true;
							int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
							product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
							productName = product1.getValue();
							String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
							int M_AttributeSetInstance_ID_Old = Integer.parseInt(m_attributesetInsFromId_str);

							m_chick_Female_A_Qty = Env.ZERO;
							m_chick_Female_BP_Qty = Env.ZERO;
							m_chick_Male_A_Qty = Env.ZERO;
							m_chick_Male_BP_Qty = Env.ZERO;
							m_chick_A_COM_Qty = Env.ZERO;
							m_chick_BP_COM_Qty = Env.ZERO;
							m_chick_B_COM_Qty = Env.ZERO;

							m_chick_A_COM_Qty = new BigDecimal(((Textbox) m_chick_A_COM_QtyList.get(i)).getValue());
							m_chick_BP_COM_Qty = new BigDecimal(((Textbox) m_chick_BP_COM_QtyList.get(i)).getValue());
							m_chick_B_COM_Qty = new BigDecimal(((Textbox) m_chick_B_COM_QtyList.get(i)).getValue());

							if (isMale(productName)) {

								m_chick_Male_A_Qty = new BigDecimal(
										((Textbox) m_chick_Male_A_QtyList.get(i)).getValue());
								m_chick_Male_BP_Qty = new BigDecimal(
										((Textbox) m_chick_Male_BP_QtyList.get(i)).getValue());

								if (Male_Chick_Attr_ID <= 0)
									Male_Chick_Attr_ID = M_AttributeSetInstance_ID_Old;

								// male data issue coproduct
								for (int j = 0; j < coProduct_for_Male.size(); j++) {
									Vector line = (Vector) coProduct_for_Male.get(j);
									int co_product_ID = Integer.valueOf(line.get(0) + "").intValue();
									MProduct product = new MProduct(Env.getCtx(), co_product_ID, null);

									MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),
											AD_Client_ID);
									MAcctSchema as = acctschemas[0];
									if (product.get_ID() > 1) {
										String costingMethod = product.getCostingMethod(as);
										if (costingMethod == null) {

											FDialog.error(m_WindowNo, form, "Error", " No Costing Method For Product: "
													+ product.getValue() + "-" + product.getName());
											isEntered = false;// 29 July 09
											return;

											/*
											 * throw new AdempiereException("No Costing Method For Product: " +
											 * product.getValue() + "-" + product.getName());
											 */
										}
										if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

											FDialog.error(m_WindowNo, form, "Error",
													"COSTINGMETHOD_StandardCosting Mandatory For Product: "
															+ product.getValue() + "-" + product.getName());
											isEntered = false;// 29 July 09
											return;
											/*
											 * throw new AdempiereException(
											 * "COSTINGMETHOD_StandardCosting Mandatory For Product: " +
											 * product.getValue() + "-" + product.getName());
											 */
										}
										int M_AttributeSet_ID = product.getM_AttributeSet_ID();
										if (M_AttributeSet_ID < 1) {

											FDialog.error(m_WindowNo, form, "Error",
													"M_AttributeSet_ID setup Not Found For Product: "
															+ product.getValue() + "-" + product.getName()
															+ " <br> Please contact with IT dept.");
											isEntered = false;// 29 July 09
											return;

											/*
											 * throw new AdempiereException(
											 * "M_AttributeSet_ID setup Not Found For Product: " + product.getValue() +
											 * "-" + product.getName() + " <br> Please contact with IT dept.");
											 */
										}
										if (product != null && product.get_ID() > 1 && product.isItem()) {
											BigDecimal cost = getCurrentcost(product, null);
											if (cost.signum() != 1) {

												FDialog.error(m_WindowNo, form, "Error",
														"Product Standard Cost (Cost Element=Material) Not found. Product: "
																+ product.getValue() + "-" + product.getName());
												isEntered = false;// 29 July 09
												return;

												/*
												 * throw new AdempiereException(
												 * "Product Standard Cost (Cost Element=Material) Not found. Product: "
												 * + product.getValue() + "-" + product.getName());
												 */
											}
										}
									}
									// Rifat End

									String value = line.get(2) + "";// line.get(1)+"";
									if (value.contains("A COM") && m_chick_A_COM_Qty.signum() > 0) {

										if (issueProductData_for_Male.containsKey(co_product_ID)) {

											Vector prevData = (Vector) issueProductData_for_Male.get(co_product_ID);
											BigDecimal prevQty = (BigDecimal) prevData.get(0);
											BigDecimal newQty = prevQty.add(m_chick_A_COM_Qty);
											prevData.set(0, newQty);
											issueProductData_for_Male.put(co_product_ID, prevData);

										} else {

											Vector<Object> line1 = new Vector();
											line1.add(m_chick_A_COM_Qty);
											line1.add(M_AttributeSetInstance_ID_Old);
											issueProductData_for_Male.put(co_product_ID, line1);
										}
									}
									if (value.contains("B COM") && m_chick_B_COM_Qty.signum() > 0) {

										if (issueProductData_for_Male.containsKey(co_product_ID)) {

											Vector prevData = (Vector) issueProductData_for_Male.get(co_product_ID);
											BigDecimal prevQty = (BigDecimal) prevData.get(0);
											BigDecimal newQty = prevQty.add(m_chick_B_COM_Qty);
											prevData.set(0, newQty);
											issueProductData_for_Male.put(co_product_ID, prevData);

										} else {

											Vector<Object> line1 = new Vector();
											line1.add(m_chick_B_COM_Qty);
											line1.add(M_AttributeSetInstance_ID_Old);
											issueProductData_for_Male.put(co_product_ID, line1);
										}

									}
									if (value.contains("BP COM") && m_chick_BP_COM_Qty.signum() > 0) {

										if (issueProductData_for_Male.containsKey(co_product_ID)) {

											Vector prevData = (Vector) issueProductData_for_Male.get(co_product_ID);
											BigDecimal prevQty = (BigDecimal) prevData.get(0);
											BigDecimal newQty = prevQty.add(m_chick_BP_COM_Qty);
											prevData.set(0, newQty);
											issueProductData_for_Male.put(co_product_ID, prevData);

										} else {

											Vector<Object> line1 = new Vector();
											line1.add(m_chick_BP_COM_Qty);
											line1.add(M_AttributeSetInstance_ID_Old);
											issueProductData_for_Male.put(co_product_ID, line1);
										}

									}
									if (value.contains("Male BP") && m_chick_Male_BP_Qty.signum() > 0) {

										if (issueProductData_for_Male.containsKey(co_product_ID)) {

											Vector prevData = (Vector) issueProductData_for_Male.get(co_product_ID);
											BigDecimal prevQty = (BigDecimal) prevData.get(0);
											BigDecimal newQty = prevQty.add(m_chick_Male_BP_Qty);
											prevData.set(0, newQty);
											issueProductData_for_Male.put(co_product_ID, prevData);

										} else {

											Vector<Object> line1 = new Vector();
											line1.add(m_chick_Male_BP_Qty);
											line1.add(M_AttributeSetInstance_ID_Old);
											issueProductData_for_Male.put(co_product_ID, line1);
										}
									}

								}

								// }

							} else {

								if (Female_Chick_Attr_ID <= 0)
									Female_Chick_Attr_ID = M_AttributeSetInstance_ID_Old;

								m_chick_Female_A_Qty = new BigDecimal(
										((Textbox) m_chick_Female_A_QtyList.get(i)).getValue());
								m_chick_Female_BP_Qty = new BigDecimal(
										((Textbox) m_chick_Female_BP_QtyList.get(i)).getValue());

								// female data issue coproduct
								for (int j = 0; j < coProduct_for_Female.size(); j++) {
									Vector line = (Vector) coProduct_for_Female.get(j);
									int co_product_ID = Integer.valueOf(line.get(0) + "").intValue();
									MProduct product = new MProduct(Env.getCtx(), co_product_ID, null);

									MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),
											AD_Client_ID);
									MAcctSchema as = acctschemas[0];
									if (product.get_ID() > 1) {
										String costingMethod = product.getCostingMethod(as);
										if (costingMethod == null) {

											FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
													+ product.getValue() + "-" + product.getName());
											isEntered = false;// 29 July 09
											return;

											/*
											 * throw new AdempiereException("No Costing Method For Product: " +
											 * product.getValue() + "-" + product.getName());
											 */
										}
										if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

											FDialog.error(m_WindowNo, form, "Error",
													"COSTINGMETHOD_StandardCosting Mandatory For Product: "
															+ product.getValue() + "-" + product.getName());
											isEntered = false;// 29 July 09
											return;

											/*
											 * throw new AdempiereException(
											 * "COSTINGMETHOD_StandardCosting Mandatory For Product: " +
											 * product.getValue() + "-" + product.getName());
											 */
										}
										int M_AttributeSet_ID = product.getM_AttributeSet_ID();
										if (M_AttributeSet_ID < 1) {
											FDialog.error(m_WindowNo, form, "Error",
													"M_AttributeSet_ID setup Not Found For Product: "
															+ product.getValue() + "-" + product.getName()
															+ " <br> Please contact with IT dept.");
											isEntered = false;// 29 July 09
											return;

											/*
											 * throw new AdempiereException(
											 * "M_AttributeSet_ID setup Not Found For Product: " + product.getValue() +
											 * "-" + product.getName() + " <br> Please contact with IT dept.");
											 */
										}
										if (product != null && product.get_ID() > 1 && product.isItem()) {
											BigDecimal cost = getCurrentcost(product, null);
											if (cost.signum() != 1) {

												FDialog.error(m_WindowNo, form, "Error",
														"Product Standard Cost (Cost Element=Material) Not found. Product: "
																+ product.getValue() + "-" + product.getName());
												isEntered = false;// 29 July 09
												return;

												/*
												 * throw new AdempiereException(
												 * "Product Standard Cost (Cost Element=Material) Not found. Product: "
												 * + product.getValue() + "-" + product.getName());
												 */
											}
										}
									}
									// Rifat End
									String value = line.get(2) + "";// line.get(1)+"";
									if ((value.contains("A COM") || product.getName().endsWith("000 Grade A"))
											&& m_chick_A_COM_Qty.signum() > 0) {

										if (issueProductData_for_Female.containsKey(co_product_ID)) {

											Vector prevData = (Vector) issueProductData_for_Female.get(co_product_ID);
											BigDecimal prevQty = (BigDecimal) prevData.get(0);
											BigDecimal newQty = prevQty.add(m_chick_A_COM_Qty);
											prevData.set(0, newQty);
											issueProductData_for_Female.put(co_product_ID, prevData);

										} else {

											Vector<Object> line1 = new Vector();
											line1.add(m_chick_A_COM_Qty);
											line1.add(M_AttributeSetInstance_ID_Old);
											issueProductData_for_Female.put(co_product_ID, line1);
										}
									}
									if ((value.contains("B COM") || product.getName().endsWith("000 Grade B"))
											&& m_chick_B_COM_Qty.signum() > 0) {

										if (issueProductData_for_Female.containsKey(co_product_ID)) {

											Vector prevData = (Vector) issueProductData_for_Female.get(co_product_ID);
											BigDecimal prevQty = (BigDecimal) prevData.get(0);
											BigDecimal newQty = prevQty.add(m_chick_B_COM_Qty);
											prevData.set(0, newQty);
											issueProductData_for_Female.put(co_product_ID, prevData);

										} else {

											Vector<Object> line1 = new Vector();
											line1.add(m_chick_B_COM_Qty);
											line1.add(M_AttributeSetInstance_ID_Old);
											issueProductData_for_Female.put(co_product_ID, line1);
										}
									}
									if ((value.contains("BP COM") || product.getName().endsWith("000 Grade B Plus"))
											&& m_chick_BP_COM_Qty.signum() > 0) {

										if (issueProductData_for_Female.containsKey(co_product_ID)) {

											Vector prevData = (Vector) issueProductData_for_Female.get(co_product_ID);
											BigDecimal prevQty = (BigDecimal) prevData.get(0);
											BigDecimal newQty = prevQty.add(m_chick_BP_COM_Qty);
											prevData.set(0, newQty);
											issueProductData_for_Female.put(co_product_ID, prevData);

										} else {

											Vector<Object> line1 = new Vector();
											line1.add(m_chick_BP_COM_Qty);
											line1.add(M_AttributeSetInstance_ID_Old);
											issueProductData_for_Female.put(co_product_ID, line1);
										}
									}

									if (value.contains("Female BP") && m_chick_Female_BP_Qty.signum() > 0) {

										if (issueProductData_for_Female.containsKey(co_product_ID)) {

											Vector prevData = (Vector) issueProductData_for_Female.get(co_product_ID);
											BigDecimal prevQty = (BigDecimal) prevData.get(0);
											BigDecimal newQty = prevQty.add(m_chick_Female_BP_Qty);
											prevData.set(0, newQty);
											issueProductData_for_Female.put(co_product_ID, prevData);

										} else {

											Vector<Object> line1 = new Vector();
											line1.add(m_chick_Female_BP_Qty);
											line1.add(M_AttributeSetInstance_ID_Old);
											issueProductData_for_Female.put(co_product_ID, line1);
										}
									}

									// ==============layer egg sum

									if ((product.getM_Product_Category().getName().equals("LayerCChick"))) {

										m_chick_Male_A_Qty = new BigDecimal(
												((Textbox) m_chick_Male_A_QtyList.get(i)).getValue());

										if (m_chick_Male_A_Qty.signum() > 0) {
											if (issueProductData_for_Female.containsKey(co_product_ID)) {

												Vector prevData = (Vector) issueProductData_for_Female
														.get(co_product_ID);
												BigDecimal prevQty = (BigDecimal) prevData.get(0);
												BigDecimal newQty = prevQty.add(m_chick_A_COM_Qty);
												prevData.set(0, newQty);
												issueProductData_for_Female.put(co_product_ID, prevData);

											} else {

												Vector<Object> line1 = new Vector();
												line1.add(m_chick_Male_A_Qty);
												line1.add(M_AttributeSetInstance_ID_Old);
												issueProductData_for_Female.put(co_product_ID, line1);
											}
										}
									}

								}

							}

							BigDecimal chick_C_Qty = new BigDecimal(((Textbox) m_chick_C_QtyList.get(i)).getValue());

							BigDecimal egg_Unhatched_Qty = new BigDecimal(
									((Textbox) m_egg_Unhatched_QtyList.get(i)).getValue());
							// BigDecimal egg_Burst_Qty = new BigDecimal(((Textbox)
							// m_egg_Burst_QtyList.get(i)).getValue());

							TotalUnhatchedQty = TotalUnhatchedQty.add(egg_Unhatched_Qty);
							// TotalBurstQty = TotalBurstQty.add(egg_Burst_Qty);

							String m_AvlQty_str = (String) m_AvlQtyList.get(i);
							BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

							MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
							MAcctSchema as = acctschemas[0];
							if (product1.get_ID() > 1) {
								String costingMethod = product1.getCostingMethod(as);
								if (costingMethod == null) {

									FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
											+ product1.getValue() + "-" + product1.getName());
									isEntered = false;// 29 July 09
									return;

									/*
									 * throw new AdempiereException("No Costing Method For Product: " +
									 * product1.getValue() + "-" + product1.getName());
									 */
								}
								if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
									FDialog.error(m_WindowNo, form, "Error",
											"COSTINGMETHOD_StandardCosting Mandatory For Product: "
													+ product1.getValue() + "-" + product1.getName());
									isEntered = false;// 29 July 09
									return;

									/*
									 * throw new
									 * AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: " +
									 * product1.getValue() + "-" + product1.getName());
									 */
								}
								int M_AttributeSet_ID = product1.getM_AttributeSet_ID();
								if (M_AttributeSet_ID < 1) {

									FDialog.error(m_WindowNo, form, "Error",
											"M_AttributeSet_ID setup Not Found For Product: " + product1.getValue()
													+ "-" + product1.getName() + " <br> Please contact with IT dept.");
									isEntered = false;// 29 July 09
									return;

									/*
									 * throw new AdempiereException(
									 * "M_AttributeSet_ID setup Not Found For Product: " + product1.getValue() + "-"
									 * + product1.getName() + " <br> Please contact with IT dept.");
									 */
								}
								if (product1 != null && product1.get_ID() > 1 && product1.isItem()) {
									BigDecimal cost = getCurrentcost(product1, null);
									if (cost.signum() != 1) {

										FDialog.error(m_WindowNo, form, "Error",
												"Product Standard Cost (Cost Element=Material) Not found. Product: "
														+ product1.getValue() + "-" + product1.getName());
										isEntered = false;// 29 July 09
										return;

										/*
										 * throw new AdempiereException(
										 * "Product Standard Cost (Cost Element=Material) Not found. Product: " +
										 * product1.getValue() + "-" + product1.getName());
										 */
									}
								}
							}
							// Rifat End
							/*
							 * internalUseQty = getInternalUseQty("" + M_Locator_ID, DateTrx, M_Product_ID1,
							 * M_AttributeSetInstance_ID_Old); System.out.println("internalUseQty::" +
							 * internalUseQty + "M_Product_ID1::" + M_Product_ID1 +
							 * "m_attributesetInsFromId::" + M_AttributeSetInstance_ID_Old); if
							 * (internalUseQty.compareTo(Env.ZERO) == 1) { // chk for
							 * isAvailableInternalUseQty String isAvailableInternalUseQtyMsg =
							 * isAvailableInternalUseQty( m_internalUse_locator_id, M_Product_ID1,
							 * M_AttributeSetInstance_ID_Old, internalUseQty); if
							 * (isAvailableInternalUseQtyMsg != null &&
							 * !isAvailableInternalUseQtyMsg.equals("")) { FDialog.error(m_WindowNo, form,
							 * "Error", isAvailableInternalUseQtyMsg); isEntered = false;// 29 July 09
							 * return; } }
							 */

						}
					}

					// ===============checking packaging storage and cost
					givenProductionList_msg = givenProductionList_msg + "<br>" + "<tr>"
							+ "<td colspan=2 BGCOLOR='#87AFC7'><font size=1>Product Code-Name:" + "</font></td>" 
							+ "<td colspan=2 BGCOLOR='#FFFF00'><font size=1>Available Quantity</font></td>"
							+ "<td colspan=2 BGCOLOR='#4E9258'><font size=1>Issue Qty</font></td>"
							+ "</tr>";
					issueData_packagingProduct.clear();
					int G_StoreLoc_ID = getGStoreLoc(ad_warehouse_id);
					for (int i = 0; i < packagingMaterialList.size(); i++) {
						Vector line = (Vector) packagingMaterialList.get(i);
						int main_product_ID = (Integer) line.get(0);
						WNumberEditor qtyField = (WNumberEditor) line.get(1);
						BigDecimal issueQty = (BigDecimal) qtyField.getValue();
						MProduct product = new MProduct(Env.getCtx(), main_product_ID, null);
						if(issueQty.signum()!=1) {
							continue;
						}

						MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
						MAcctSchema as = acctschemas[0];
						if (product.get_ID() > 1) {
							String costingMethod = product.getCostingMethod(as);
							if (costingMethod == null) {

								FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
										+ product.getValue() + "-" + product.getName());
								isEntered = false;// 29 July 09
								return;

								/*
								 * throw new AdempiereException("No Costing Method For Product: " +
								 * product.getValue() + "-" + product.getName());
								 */
							}
							if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

								FDialog.error(m_WindowNo, form, "Error",
										"COSTINGMETHOD_StandardCosting Mandatory For Product: " + product.getValue()
												+ "-" + product.getName());
								isEntered = false;// 29 July 09
								return;

								/*
								 * throw new AdempiereException(
								 * "COSTINGMETHOD_StandardCosting Mandatory For Product: " + product.getValue()
								 * + "-" + product.getName());
								 */
							}
							int M_AttributeSet_ID = product.getM_AttributeSet_ID();
							if (M_AttributeSet_ID < 1) {

								FDialog.error(m_WindowNo, form, "Error",
										"M_AttributeSet_ID setup Not Found For Product: " + product.getValue() + "-"
												+ product.getName() + " <br> Please contact with IT dept.");
								isEntered = false;// 29 July 09
								return;

								/*
								 * throw new AdempiereException(
								 * "M_AttributeSet_ID setup Not Found For Product: " + product.getValue() + "-"
								 * + product.getName() + " <br> Please contact with IT dept.");
								 */
							}
							if (product != null && product.get_ID() > 1 && product.isItem()) {
								BigDecimal cost = getCurrentcost(product, null);
								if (cost.signum() != 1) {

									FDialog.error(m_WindowNo, form, "Error",
											"Product Standard Cost (Cost Element=Material) Not found. Product: "
													+ product.getValue() + "-" + product.getName());
									isEntered = false;// 29 July 09
									return;

									/*
									 * throw new AdempiereException(
									 * "Product Standard Cost (Cost Element=Material) Not found. Product: " +
									 * product.getValue() + "-" + product.getName());
									 */
								}
							}
							
							BigDecimal availableqty = getAvailableQty(AD_Org_ID, G_StoreLoc_ID, main_product_ID);
							givenProductionList_msg = givenProductionList_msg  + "<tr> "
									+ "<td colspan=2 ><font size=2>" +product.getValue()+"-"+product.getName()+ "</font></td>" 
									+ "<td colspan=2 ><font size=2>"+availableqty.setScale(2)+"</font></td>"
									+ "<td colspan=2 ><font size=2>"+issueQty.setScale(2)+"</font></td>"
									+ "</tr>";
							
						}
						// Rifat End
					}
					String shortage_msg1 = "";
					boolean isInsufficient = false;
					// checking for shortage of current product
					shortage_msg1 = isAvailableCurrentProducts();
					if (shortage_msg1 != null && !shortage_msg1.equals("")) {
						isInsufficient = true;
					}
					if (isInsufficient) {
						FDialog.error(m_WindowNo, form, "Error", shortage_msg1);
						isEntered = false;// 29 July 09
						return;
					}

					///// checking done

					try {
						FDialog.ask(m_WindowNo, form, givenProductionList_msg, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {

									// 12 July 09
									if (!isSave) {
										try {
											isSave = cmd_save();
										} catch (Exception e) {
											// TODO Auto-generated catch block
											e.printStackTrace();
										}
									} else {
										info = "Production Order Already Saved.";
										FDialog.info(m_WindowNo, form, info);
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
										FDialog.info(m_WindowNo, form, info);
									}
								} else {
									if (info != null && !info.equals("")) {
										FDialog.error(m_WindowNo, form, "Rollbacked:", info);
										info = "";
									}
								}
							}
						});
					} catch (Exception e2) {
						// TODO: handle exception
					}

					/*
					 * boolean ask=FDialog.ask(m_WindowNo, form, givenProductionList_msg); if(ask) {
					 * // 12 July 09 if(!isSave) { isSave=cmd_save(); } else {
					 * info="Production Order Already Saved."; FDialog.info(m_WindowNo, form, info);
					 * } isEntered=false;// 29 July 09 } else { isEntered=false;// 29 July 09 return
					 * ; } // try { SessionManager.getAppDesktop().closeActiveWindow(); } catch
					 * (Exception e3) {
					 * System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
					 * } if(isSave) { if(info !=null && !info.equals("")) { FDialog.info(m_WindowNo,
					 * form, info); } } else { if(info !=null && !info.equals("")) {
					 * FDialog.error(m_WindowNo, form, "Rollbacked:",info);info=""; } }
					 */
				} catch (Exception e1) {
					e1.printStackTrace();
					System.out.println("e1" + e1.getMessage());
				} catch (Error err) {
					System.out.println("err" + err.getMessage());
				}

			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			} else if (source == addButton) {

				boolean isSelect = false;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isSelect = true;
					}

				}
				if (!isSelect) {
					FDialog.error(m_WindowNo, form, "Error", "No Selected Record Found. Please Select");
					isEntered = false;
					return;
				}

				// ====================
				String mainProduct_ID = "";
				for (int i = 0; i < listedProductList.size(); i++) {
					int selected_product_ID = (Integer) listedProductList.get(i);
					int b_ID = getBomProductID(selected_product_ID);
					if (b_ID > 0)
						mainProduct_ID = mainProduct_ID + b_ID + ",";
				}
				// ===================
				if (mainProduct_ID != null && mainProduct_ID.length() > 1)
					mainProduct_ID = mainProduct_ID.substring(0, mainProduct_ID.length() - 1);

				WAddProductEditorForChickProduction ss = new WAddProductEditorForChickProduction(m_WindowNo,
						"AddProduct", M_Locator_ID, AD_Org_ID, packagingProduct, packagingMaterialList, mainProduct_ID);// 05
																														// Dec
																														// 10
				ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {
						addXtraProductPanel();
					}
				});

			}

		} else if (source == locatorField) {
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();

				KeyNamePair[] typeKeyNamePair = getTypeOfEgg("0");
				typeField.removeAllItems();

				for (int i = 0; i < typeKeyNamePair.length; i++) {
					typeField.appendItem(typeKeyNamePair[i].getName(), typeKeyNamePair[i]);
				}

				createMainPanel();
				enableOK();
			}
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
		}

	} // actionPerformed

	private int getBomProductID(int selected_product_ID) {

		int p_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "  select  coalesce(bom.M_Product_ID,0) " + "     from PP_Product_BOMLine ln "
				+ " join PP_Product_BOM bom on (bom.PP_Product_BOM_ID = ln.PP_Product_BOM_ID)   "
				+ " join M_Product prod on(bom.M_Product_ID = prod.M_Product_ID )" 
				+ "  join m_product_category pc on(prod.m_product_category_id = pc.m_product_category_id)\n" +
				 "  where ln.M_Product_ID ="+ selected_product_ID + 
				"  and   lower(pc.name) not like '%egg%' " + 
				" "
				+ "and ln.isActive='Y' and prod.isActive='Y' " + " and bom.isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				p_ID = rs.getInt(1);

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return p_ID;

	}

	private ArrayList getCo_product(int Chick_ID) {

		ArrayList ProductList = new ArrayList();

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select line.m_product_id,p.value,p.name from PP_Product_BOMLine line "
				+ "  join PP_Product_BOM bom on(line.PP_Product_BOM_ID= bom.PP_Product_BOM_ID) join m_product p on(line.m_product_ID= p.M_product_ID)"
				+ " where bom.m_product_id = " + Chick_ID + " and bom.ad_client_id= " + AD_Client_ID
				+ " and line.componenttype='CP' " + " and bom.isActive ='Y'   and line.isActive ='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				Vector<Object> line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				ProductList.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return ProductList;

	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();
		Object locatorFieldvalue = null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
		}

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)
				&& (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)) {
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

		if (m_selectionList.contains(source)) {
			int i = m_selectionList.indexOf(source);

			boolean selected = isSelectionSelected(source);

			int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
			MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
			String productName = product1.getValue();

			Textbox m_chick_Female_A = (Textbox) m_chick_Female_A_QtyList.get(i);
			Textbox m_chick_Female_BP = (Textbox) m_chick_Female_BP_QtyList.get(i);

			Textbox m_chick_Male_A = (Textbox) m_chick_Male_A_QtyList.get(i);
			Textbox m_chick_Male_BP = (Textbox) m_chick_Male_BP_QtyList.get(i);

			Textbox m_chick_A_COM = (Textbox) m_chick_A_COM_QtyList.get(i);
			Textbox m_chick_BP_COM = (Textbox) m_chick_BP_COM_QtyList.get(i);
			Textbox m_chick_B_COM = (Textbox) m_chick_B_COM_QtyList.get(i);
			
			Textbox m_chick_Male_B = (Textbox) m_chick_Male_B_QtyList.get(i);
			Textbox m_chick_Female_B = (Textbox) m_chick_Female_B_QtyList.get(i);

			ArrayList bomProductsList = getBomProductFromProductVWindow(M_Product_ID1);

			for (int j = 0; j < bomProductsList.size(); j++) {

				int bom_M_Product_ID = Integer.valueOf(bomProductsList.get(j) + "").intValue();
				MProduct product = new MProduct(Env.getCtx(), bom_M_Product_ID, null);
				String chickGrade = product.getValue().substring(6);
				String type = product.getValue().substring(2);

				if (isMale(productName)) {

					// if (product.getName().contains("Male A") || (
					// product.getM_Product_Category().getName().equals("LayerCChick")) ) {
					if (type.contains("6000A") || (product.getM_Product_Category().getName().equals("LayerCChick"))) {

						if (selected) {
							m_chick_Male_A.setEnabled(selected);
						} else {
							m_chick_Male_A.setValue("0");
							m_chick_Male_A.setEnabled(selected);
						}

					}
					// if (product.getName().contains("Male BP")) {
					if (type.contains("6000BP")) {

						if (selected) {
							m_chick_Male_BP.setEnabled(selected);
						} else {
							m_chick_Male_BP.setValue("0");
							m_chick_Male_BP.setEnabled(selected);
						}

					}
					// if (product.getName().contains("A COM")) {
					if (type.contains("3000A")  || type.contains("0000A") ) {

						if (selected) {
							m_chick_A_COM.setEnabled(selected);
						} else {
							m_chick_A_COM.setValue("0");
							m_chick_A_COM.setEnabled(selected);
						}
					}
					// if (product.getName().contains("BP COM")) {
					if (type.contains("3000BP") || type.contains("0000BP") ) {

						if (selected) {
							m_chick_BP_COM.setEnabled(selected);
						} else {
							m_chick_BP_COM.setValue("0");
							m_chick_BP_COM.setEnabled(selected);
						}

					}
					// if (product.getName().contains("B COM")) {
					if (type.endsWith("3000B") || type.endsWith("0000B") ) {

						if (selected) {
							m_chick_B_COM.setEnabled(selected);
						} else {
							m_chick_B_COM.setValue("0");
							m_chick_B_COM.setEnabled(selected);
						}

					}

					if (product.getM_Product_Category().getName().equals("LayerCChick")) {
						if (selected) {
							m_chick_Female_A.setEnabled(selected);

						} else {
							m_chick_Female_A.setValue("0");
							m_chick_Female_A.setEnabled(selected);
						}

					}

				} else {
					// if (product.getName().contains("Female A") || (
					// product.getM_Product_Category().getName().equals("LayerCChick")) ) {
					if (type.contains("5000A") //|| (type.contains("0000A"))
							|| (product.getM_Product_Category().getName().equals("LayerCChick"))) {
						if (selected) {
							m_chick_Female_A.setEnabled(selected);

						} else {
							m_chick_Female_A.setValue("0");
							m_chick_Female_A.setEnabled(selected);
						}

					}
					if (product.getM_Product_Category().getName().equals("LayerCChick")) {

						if (selected) {
							m_chick_Male_A.setEnabled(selected);
						} else {
							m_chick_Male_A.setValue("0");
							m_chick_Male_A.setEnabled(selected);
						}

					}
					// if (product.getName().contains("Female BP")) {
					if (type.contains("5000BP")) {

						if (selected) {
							m_chick_Female_BP.setEnabled(selected);

						} else {
							m_chick_Female_BP.setValue("0");
							m_chick_Female_BP.setEnabled(selected);
						}

					}
					// if ( (product.getName().contains("A COM") || product.getName().endsWith("000
					// Grade A") ) &&
					// !product.getM_Product_Category().getName().equals("LayerCChick")) {
					if ((type.contains("3000A")) || type.contains("0000A")
							&& !product.getM_Product_Category().getName().equals("LayerCChick")) {

						if (selected) {
							m_chick_A_COM.setEnabled(selected);
						} else {
							m_chick_A_COM.setValue("0");
							m_chick_A_COM.setEnabled(selected);
						}
					}
					// if ( (product.getName().contains("BP COM")
					if ((type.contains("3000BP"))  || type.contains("0000BP")
							&& !product.getM_Product_Category().getName().equals("LayerCChick")) {

						if (selected) {
							m_chick_BP_COM.setEnabled(selected);
						} else {
							m_chick_BP_COM.setValue("0");
							m_chick_BP_COM.setEnabled(selected);
						}

					}
					// if ( (product.getName().contains("B COM")|| product.getName().endsWith("000
					// Grade B") ) &&
					// !product.getM_Product_Category().getName().equals("LayerCChick") ) {
					if ((type.endsWith("3000B")) || type.endsWith("0000B")
							&& !product.getM_Product_Category().getName().equals("LayerCChick")) {

						if (selected) {
							m_chick_B_COM.setEnabled(selected);
						} else {
							m_chick_B_COM.setValue("0");
							m_chick_B_COM.setEnabled(selected);
						}

					}

				}
				//==============================
				if(product.getM_Product_Category().getName().equals("LayerCChick") 
						&&  type.endsWith("5000B"))
				{
					m_chick_Female_A.setValue("0");
					m_chick_Female_A.setEnabled(false);
					
					m_chick_Male_A.setValue("0");
					m_chick_Male_A.setEnabled(false);
					
					if (selected) {
						m_chick_Female_B.setEnabled(selected);
					} else {
						m_chick_Female_B.setValue("0");
						m_chick_Female_B.setEnabled(selected);
					}
					if (selected) {
						m_chick_Male_B.setEnabled(selected);
					} else {
						m_chick_Male_B.setValue("0");
						m_chick_Male_B.setEnabled(selected);
					}					
				}
				if(product.getM_Product_Category().getName().equals("LayerCChick") 
						&&  type.endsWith("6000B"))
				{
					m_chick_Female_A.setValue("0");
					m_chick_Female_A.setEnabled(false);
					
					m_chick_Male_A.setValue("0");
					m_chick_Male_A.setEnabled(false);
										
					if (selected) {
						m_chick_Male_B.setEnabled(selected);
					} else {
						m_chick_Male_B.setValue("0");
						m_chick_Male_B.setEnabled(selected);
					}					
				}
								
				//============================
				

			}

			/////////////////////////////////////////

			Textbox chick_C_Qty = (Textbox) m_chick_C_QtyList.get(i);

			Textbox egg_Unhatched_Qty = (Textbox) m_egg_Unhatched_QtyList.get(i);

			// Textbox egg_Brust_Qty = (Textbox) m_egg_Burst_QtyList.get(i);

			if (selected) {
				// if(!product1.getM_Product_Category().getName().equals("LayerPEgg")) {
				chick_C_Qty.setEnabled(selected);
				// }
				egg_Unhatched_Qty.setEnabled(selected);
				// egg_Brust_Qty.setEnabled(selected);
				// m_selectionList1.add(source);

				// ====================get Packaging materials
				ArrayList packagingProductsList = getPackagingProductFromBill(M_Product_ID1);

				for (int j = 0; j < packagingProductsList.size(); j++) {

					Vector datal = (Vector) packagingProductsList.get(j);

					int p_M_Product_ID = Integer.valueOf(datal.get(0) + "").intValue();
					MProduct product = new MProduct(Env.getCtx(), p_M_Product_ID, null);

					int bom_ID = Integer.valueOf(datal.get(1) + "").intValue();
					MPPProductBOM bom = new MPPProductBOM(Env.getCtx(), bom_ID, null);

					if (!packagingProduct.contains(p_M_Product_ID)) {
						Vector ln = new Vector();
						ln.add(p_M_Product_ID);
						WNumberEditor qtyField = new WNumberEditor("qty", false, false, true, DisplayType.Quantity, "");
						;
						// qtyField.addValueChangeListener(this);
						ln.add(qtyField);
						ln.add(bom.getM_Product_ID());
						packagingMaterialList.add(ln);
						packagingProduct.add(p_M_Product_ID);
					}
				}
				// end

			} else {
				chick_C_Qty.setValue("0");
				egg_Unhatched_Qty.setValue("0");
				// egg_Brust_Qty.setValue("0");

				chick_C_Qty.setEnabled(selected);
				egg_Unhatched_Qty.setEnabled(selected);
				// egg_Brust_Qty.setEnabled(selected);

			}
			addXtraProductPanel();
		}
		// }
		/// log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selection

	private ArrayList getPackagingProductFromBill(int m_Product_ID) {

		ArrayList list = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select ln.M_Product_ID ,ln.PP_Product_BOM_ID" + " from PP_Product_BOMLine ln "
				+ " join M_Product p on(ln.M_Product_ID= p.M_Product_ID) "
				+ " join M_Product_Category pc on( p.M_Product_Category_ID = pc.M_Product_Category_ID) "
				+ " where  ln.PP_Product_BOM_ID in  ("
				+ " select  coalesce(PP_Product_BOM_ID,0) from PP_Product_BOMLine where M_Product_ID ="
				+ m_Product_ID + " and isActive='Y' )  "
				+ " and pc.name ='Packaging' and ln.isActive='Y' " + " order by p.value ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector ln = new Vector();
				ln.add(rs.getInt(1));
				ln.add(rs.getInt(2));
				list.add(ln);

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return list;
	}

	private boolean isMale(String productName) {
		boolean isMale = false;
		int subStr2IntVal = 0;
		String subStr2 = "";
		int subStr1IntVal = 0;
		String subStr1 = "";
		try {
			subStr1 = productName.substring(0, 1);
			subStr1IntVal = Integer.parseInt(subStr1);
			if (subStr1IntVal == 1) {// GP
				subStr2 = productName.substring(2, 3);
				subStr2IntVal = Integer.parseInt(subStr2);
				if (subStr2IntVal % 2 == 0) {
					isMale = true;
				}
			} else {
				// others P
			}
		} catch (Exception e) {
			System.out.println("e" + e.getMessage());
		}
		return isMale;
	}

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
	private boolean cmd_save() throws Exception {
		save_Production1(); // 20 Dec10
		return isSave;
	} // cmd_save

	private void save_Production1() throws Exception {
		Timestamp start = new Timestamp(System.currentTimeMillis());
		// 20 Aug 09
		String shortage_msg1 = "";
		boolean isInsufficient = false;
		// checking for shortage of current product
		shortage_msg1 = isAvailableCurrentProducts();
		if (shortage_msg1 != null && !shortage_msg1.equals("")) {
			isInsufficient = true;
		}
		if (isInsufficient) {
			try {
				SessionManager.getAppDesktop().closeActiveWindow();
			} catch (Exception e3) {
				System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
			}
			isEntered = false;// 29 July 09
			isSave = false;
			info = shortage_msg1;
		} else {
			// get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			// get dated timestamp
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			// Organization
			int AD_Org_ID = 0;
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			if (orgFieldvalue != null) {
				AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
			}
			// Locator
			Object locatorFieldvalue = null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID = 0;
			if (listitem != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
			}
			if (locatorFieldvalue != null) {
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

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

			int M_LocatorTo_ID = 0;
			M_LocatorTo_ID = getChicksDeliveryAreaLocators("" + M_Warehouse_ID);
			if (M_LocatorTo_ID == 0) {
				info = "Error:No chickDeliveryArea Locator.\n[" + info + "]";
			}

			String productName = "";
			MProduct product1 = null;

			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalProductionQty = Env.ZERO;
			BigDecimal TotalUnhatchedQty = Env.ZERO;
			BigDecimal TotalBurstQty = Env.ZERO;
			BigDecimal internalUseQty = Env.ZERO;
			BigDecimal Total_C_Grade_Qty = Env.ZERO;
			//
			BigDecimal m_chick_Female_A_Qty = Env.ZERO;
			BigDecimal m_chick_Female_BP_Qty = Env.ZERO;
			BigDecimal m_chick_A_Com_Qty = Env.ZERO;
			BigDecimal m_chick_BP_COM_Qty = Env.ZERO;
			BigDecimal m_chick_B_COM_Qty = Env.ZERO;
			BigDecimal m_chick_Male_A_Qty = Env.ZERO;
			BigDecimal m_chick_Male_BP_Qty = Env.ZERO;
			
			BigDecimal m_chick_Female_B_Qty = Env.ZERO;
			BigDecimal m_chick_Male_B_Qty = Env.ZERO;
			//
			issueData_for_Female.clear();
			issueData_for_Male.clear();
			// validations
			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					TotalQty = Env.ZERO;
					isAtLeastOneSelected = true;
					int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
					productName = product1.getValue();
					String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
					int M_AttributeSetInstance_ID_Old = Integer.parseInt(m_attributesetInsFromId_str);
					m_chick_Female_A_Qty = Env.ZERO;
					m_chick_Female_BP_Qty = Env.ZERO;
					m_chick_A_Com_Qty = Env.ZERO;
					m_chick_BP_COM_Qty = Env.ZERO;
					m_chick_B_COM_Qty = Env.ZERO;
					m_chick_Male_A_Qty = Env.ZERO;
					m_chick_Male_BP_Qty = Env.ZERO;
					if (isMale(productName)) {
						m_chick_Male_A_Qty = new BigDecimal(((Textbox) m_chick_Male_A_QtyList.get(i)).getValue());
						m_chick_Male_BP_Qty = new BigDecimal(((Textbox) m_chick_Male_BP_QtyList.get(i)).getValue());

						if (product1.getM_Product_Category().getName().equals("LayerPEgg")) {
							m_chick_Female_A_Qty = new BigDecimal(
									((Textbox) m_chick_Female_A_QtyList.get(i)).getValue());
						}
					} else {
						m_chick_Female_A_Qty = new BigDecimal(((Textbox) m_chick_Female_A_QtyList.get(i)).getValue());
						m_chick_Female_BP_Qty = new BigDecimal(((Textbox) m_chick_Female_BP_QtyList.get(i)).getValue());
						if (product1.getM_Product_Category().getName().equals("LayerPEgg")) {
							m_chick_Male_A_Qty = new BigDecimal(((Textbox) m_chick_Male_A_QtyList.get(i)).getValue());
						}
					}
					m_chick_A_Com_Qty = new BigDecimal(((Textbox) m_chick_A_COM_QtyList.get(i)).getValue());
					m_chick_BP_COM_Qty = new BigDecimal(((Textbox) m_chick_BP_COM_QtyList.get(i)).getValue());
					m_chick_B_COM_Qty = new BigDecimal(((Textbox) m_chick_B_COM_QtyList.get(i)).getValue());
					BigDecimal chick_C_Qty = new BigDecimal(((Textbox) m_chick_C_QtyList.get(i)).getValue());
					Total_C_Grade_Qty = Total_C_Grade_Qty.add(chick_C_Qty);
					
					
					m_chick_Female_B_Qty =  new BigDecimal(
							((Textbox) m_chick_Female_B_QtyList.get(i)).getValue());
					m_chick_Male_B_Qty =  new BigDecimal(
							((Textbox) m_chick_Male_B_QtyList.get(i)).getValue());
					
					
					BigDecimal egg_Unhatched_Qty = new BigDecimal(
							((Textbox) m_egg_Unhatched_QtyList.get(i)).getValue());
					// BigDecimal egg_Burst_Qty = new BigDecimal(((Textbox)
					// m_egg_Burst_QtyList.get(i)).getValue());
					TotalUnhatchedQty = TotalUnhatchedQty.add(egg_Unhatched_Qty);
					// TotalBurstQty = TotalBurstQty.add(egg_Burst_Qty);
					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

					// TotalQty=TotalQty.add(chick_A_Qty);
					// TotalQty=TotalQty.add(chick_B_Qty);
					// TotalQty=TotalQty.add(chick_BP_Qty);

					//
					if (isMale(productName)) {

						TotalQty = TotalQty.add(m_chick_Male_A_Qty);
						TotalQty = TotalQty.add(m_chick_Male_BP_Qty);

						if (product1.getM_Product_Category().getName().equals("LayerPEgg")) {
							TotalQty = TotalQty.add(m_chick_Female_A_Qty);
						}

					} else {
						TotalQty = TotalQty.add(m_chick_Female_A_Qty);
						TotalQty = TotalQty.add(m_chick_Female_BP_Qty);
						if (product1.getM_Product_Category().getName().equals("LayerPEgg")) {
							TotalQty = TotalQty.add(m_chick_Male_A_Qty);
						}
					}
					//
					TotalQty = TotalQty.add(m_chick_A_Com_Qty);
					TotalQty = TotalQty.add(m_chick_BP_COM_Qty);
					TotalQty = TotalQty.add(m_chick_B_COM_Qty);
					
					TotalQty=TotalQty.add(m_chick_Female_B_Qty);
					TotalQty=TotalQty.add(m_chick_Male_B_Qty);
					
					TotalQty = TotalQty.add(chick_C_Qty);
					TotalQty = TotalQty.add(egg_Unhatched_Qty);
					// TotalQty = TotalQty.add(egg_Burst_Qty);

					// Muntasim 31 May 09 code blocked erased.
					if (TotalQty.compareTo(m_AvlQty) != 0) {
						FDialog.error(m_WindowNo, form, "Error",
								"(chick A qty +chick B qty + chick BP qty +chick C qty +Egg Unhatched qty    ) must be equal avlQty .["
										+ product1.getValue() + "]");
						return;
					}

//					M_LocatorTo_ID=getChicksDeliveryAreaLocators(""+M_Warehouse_ID);
//					if(M_LocatorTo_ID==0)
//					{
//						info="Error:No chickDeliveryArea Locator.\n["+info+"]";
//						isEntered=false;// 29 July 09
//						isSave=false;
//						return;
//					}
				}
			}
			// if no row selected
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}

			M_AttributeSetInstance_ID = 0;
			// start saving
			// for all product lines
			MInventory mInventoryIntrnlUse = null;
			boolean isInventoryCreatedForIntrnlUse = false;

			int productionPlanLine = 0;
			Savepoint sp1 = null;
			Savepoint sp2 = null;
			int savepoint1_count = 0;
			int savepoint2_count = 0;
			String savePointName1 = "";
			String savePointName2 = "";

			boolean isProductionCreated = false; // 20 Dec 10 added for single production order
			int M_Production_ID = 0;// 21 Dec 10 added for single production order

			//
			int PP_Order_Male_Chick_ID = 0;
			int PP_Order_Female_Chick_ID = 0;
			int MO_AttributeSetInstanceID_F = 0;
			int MO_AttributeSetInstanceID_M = 0;

			/**
			 * InternalUse Moving Start (Transaction 9) // 29 Dec 10 Masud@Sysnova If this
			 * transaction commited , then only can production start If this transaction
			 * rollbacked, then nothing happen in this form
			 * 
			 * updated by shyamal on 13-09-15: Now Interuse move and production are under
			 * same transaction
			 */

			try {
				boolean isCommit = true;
				MPPOrder order_F = null;
				MPPOrder order_M = null;
				trx = Trx.get(Trx.createTrxName(trxName), true);
				trx.start();
				boolean isMovementCreated = false;
				MMovementLine mMovementLine = null;
				BigDecimal internalUseQty2 = Env.ZERO;
				String description = "";

				if (trx.isActive()) {
					set_TrxName(trx.getTrxName());

					boolean ispackageSave = false;
					issueData_for_Female.clear();
					issueData_for_Male.clear();
					BigDecimal internalUseQty1 = Env.ZERO;
					if (isCommit && (Male_Chick_ID > 0 || Female_Chick_ID > 0)) {
						for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
							if (isSelectionSelected(m_selectionList.get(i))) {
								TotalQty = Env.ZERO;
								internalUseQty1 = Env.ZERO;
								// isAtLeastOneSelected=true;
								int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
								product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
								productName = product1.getValue();
								String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
								int M_AttributeSetInstance_ID_Old = Integer.parseInt(m_attributesetInsFromId_str);

								//// Getting internal use qty 05 Jan 11
								Set entries2 = totalinternalcounter.entrySet();
								Iterator it2 = entries2.iterator();
								while (it2.hasNext()) {
									Entry entry = (Entry) it2.next();
									int attributesetinstanceid = (Integer) entry.getKey();
									BigDecimal totalinteruse = (BigDecimal) entry.getValue();
									if (attributesetinstanceid == M_AttributeSetInstance_ID_Old) {
										internalUseQty1 = totalinteruse;
										break;
									}
								}

								m_chick_Female_A_Qty = Env.ZERO;
								m_chick_Female_BP_Qty = Env.ZERO;
								m_chick_A_Com_Qty = Env.ZERO;
								m_chick_BP_COM_Qty = Env.ZERO;
								m_chick_B_COM_Qty = Env.ZERO;

								m_chick_Male_A_Qty = Env.ZERO;
								m_chick_Male_BP_Qty = Env.ZERO;
								
								m_chick_Female_B_Qty = Env.ZERO;
								m_chick_Male_B_Qty = Env.ZERO;

								m_chick_Male_A_Qty = new BigDecimal(
										((Textbox) m_chick_Male_A_QtyList.get(i)).getValue());
								m_chick_Male_BP_Qty = new BigDecimal(
										((Textbox) m_chick_Male_BP_QtyList.get(i)).getValue());

								m_chick_A_Com_Qty = new BigDecimal(((Textbox) m_chick_A_COM_QtyList.get(i)).getValue());
								m_chick_BP_COM_Qty = new BigDecimal(
										((Textbox) m_chick_BP_COM_QtyList.get(i)).getValue());
								m_chick_B_COM_Qty = new BigDecimal(((Textbox) m_chick_B_COM_QtyList.get(i)).getValue());
								m_chick_Female_A_Qty = new BigDecimal(
										((Textbox) m_chick_Female_A_QtyList.get(i)).getValue());
								m_chick_Female_BP_Qty = new BigDecimal(
										((Textbox) m_chick_Female_BP_QtyList.get(i)).getValue());

								BigDecimal chick_C_Qty = new BigDecimal(
										((Textbox) m_chick_C_QtyList.get(i)).getValue());
																
								m_chick_Female_B_Qty =  new BigDecimal(
										((Textbox) m_chick_Female_B_QtyList.get(i)).getValue());
								m_chick_Male_B_Qty =  new BigDecimal(
										((Textbox) m_chick_Male_B_QtyList.get(i)).getValue());
								

								BigDecimal egg_Unhatched_Qty = new BigDecimal(
										((Textbox) m_egg_Unhatched_QtyList.get(i)).getValue());
								// BigDecimal egg_Burst_Qty = new BigDecimal(((Textbox)
								// m_egg_Burst_QtyList.get(i)).getValue());

								String m_AvlQty_str = (String) m_AvlQtyList.get(i);
								BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

								//
								if (isMale(productName)) {

									TotalQty = TotalQty.add(m_chick_Male_A_Qty);
									TotalQty = TotalQty.add(m_chick_Male_BP_Qty);
									TotalQty = TotalQty.add(m_chick_A_Com_Qty);
									TotalQty = TotalQty.add(m_chick_BP_COM_Qty);
									TotalQty = TotalQty.add(m_chick_B_COM_Qty);
									if (product1.getM_Product_Category().getName().equals("LayerPEgg")) {
										TotalQty = TotalQty.add(m_chick_Female_A_Qty);
									}
									// m_chick_Male_Produce_Qty=m_chick_Male_Produce_Qty.add(m_chick_Male_A_Qty).add(m_chick_Male_BP_Qty);

								} else {
									TotalQty = TotalQty.add(m_chick_Female_A_Qty);
									TotalQty = TotalQty.add(m_chick_Female_BP_Qty);
									TotalQty = TotalQty.add(m_chick_A_Com_Qty);
									TotalQty = TotalQty.add(m_chick_BP_COM_Qty);
									TotalQty = TotalQty.add(m_chick_B_COM_Qty);

									if (product1.getM_Product_Category().getName().equals("LayerPEgg")) {

										TotalQty = TotalQty.add(m_chick_Male_A_Qty);

									}

									// m_chick_Female_Produce_Qty=m_chick_Female_Produce_Qty.add(m_chick_Female_A_Qty).add(m_chick_Female_BP_Qty);
								}
								//
								MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
										M_AttributeSetInstance_ID_Old, trxName);
								int count = 0;
								// flock number of 000
								// String flock="";
								String age = "";
								if (mAttributeSetInstance.getDescription() != null
										&& !mAttributeSetInstance.getDescription().isEmpty()) {
									StringTokenizer st = new StringTokenizer(mAttributeSetInstance.getDescription(),
											"_");
									while (st.hasMoreTokens()) {
										if (count == 0) {
											String f = st.nextToken();
											count++;
											// break;
										}
										if (count == 1) {
											age = st.nextToken();
											count++;
											break;
										}
									}
								}
								TotalQty = TotalQty.add(chick_C_Qty);
								TotalQty = TotalQty.add(egg_Unhatched_Qty);
								// TotalQty = TotalQty.add(egg_Burst_Qty);
								String m_AvlQty_str1 = (String) m_AvlQtyList.get(i);
								BigDecimal AvlQty = new BigDecimal(m_AvlQty_str1);
								// =======================entry into t_productiondata
								// table====================//
								//String batchNo = getBatchNo(M_Locator_ID, DateTrx, M_Product_ID1,
								//		M_AttributeSetInstance_ID_Old, trx.getTrxName());
								Vector productLine = (Vector) productList.get(i);
								int t_prodtion_ID= (int) productLine.get(6);
								String batchNo= (String) productLine.get(7);
								X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), 0, get_TrxName());
								Production.setDescription("ChickProduction");
								Production.setT_Date(DateTrx);
								Production.setM_Product_ID(M_Product_ID1);
								Production.setQty(AvlQty);// availableqty
								Production.setAD_Org_ID(AD_Org_ID);
								// Production.setisProcessed(true);
								Production.setisProcessed(false);
								Production.setProductValue(productName);
								Production.setM_Locator_ID(M_Locator_ID);
								Production.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID_Old);
								Production.setMaleAQty(m_chick_Male_A_Qty);
								Production.setMaleBPQty(m_chick_Male_BP_Qty);
								Production.setFemaleAQty(m_chick_Female_A_Qty);
								Production.setFemaleBPQty(m_chick_Female_BP_Qty);
								Production.setAComQty(m_chick_A_Com_Qty);
								Production.setBPComQty(m_chick_BP_COM_Qty);
								Production.setBComQty(m_chick_B_COM_Qty);
								
								Production.setMaleBQty(m_chick_Male_B_Qty);
								Production.setFemaleBQty(m_chick_Female_B_Qty);
								
								Production.setChickC(chick_C_Qty);
								Production.setUnhatchedQty(egg_Unhatched_Qty);
								// Production.setBurstQty(egg_Burst_Qty);
								Production.setDay(Integer.valueOf(age));
								Production.setBatchNo(batchNo);
//								BigDecimal moveQty=m_chick_Male_A_Qty.add(m_chick_Male_BP_Qty.add(m_chick_Female_A_Qty.add(m_chick_Female_BP_Qty.
//										add(m_chick_A_Com_Qty.add(m_chick_BP_COM_Qty).add(m_chick_B_COM_Qty))))
//										.add(m_chick_Male_B_Qty.add(m_chick_Female_B_Qty).add(chick_C_Qty.add(egg_Unhatched_Qty))));
								MAttributeSetInstance mset = new MAttributeSetInstance(Env.getCtx(),
										M_AttributeSetInstance_ID_Old, get_TrxName()); // 02 Nov 10
								if (mset.getDescription() != null && mset.getDescription().contains("_")) {
									String alist[] = mset.getDescription().split("_");
									Production.setFlock(alist[0]);
								}
								Production.setReference(t_prodtion_ID);
								if (!Production.save()) {
									isCommit = false;
									info = info + " T_Production Data not Saved\n";
								} else {
									X_T_ProductionData ProductionPre = new X_T_ProductionData(Env.getCtx(), t_prodtion_ID, get_TrxName());
									ProductionPre.setUsageQuantity(AvlQty);
									if (!ProductionPre.save()) {
										isCommit = false;
										info = info+"<font color=red>Error :T_ProductionData has not been updated with the usage quantity. Batch: "+mset.getDescription()
										+ " Avl Qty: "+AvlQty+"<br>Documents Not Saved.Please Give entry Again. </font>";
									}
									if (!ispackageSave) {
										for (int j = 0; j < packagingMaterialList.size() && isCommit; j++) {
											Vector line = (Vector) packagingMaterialList.get(j);
											int main_product_ID = (Integer) line.get(0);
											WNumberEditor qtyField = (WNumberEditor) line.get(1);
											BigDecimal issueQty = (BigDecimal) qtyField.getValue();
											int bom_product_ID = (Integer) line.get(2);
											if (issueQty.compareTo(Env.ZERO) > 0 && isCommit) {
												// ===save in issue product
												X_T_Product_Issue issueline = new X_T_Product_Issue(Env.getCtx(), 0,
														get_TrxName());
												issueline.setT_ProductionData_ID(Production.getT_ProductionData_ID());
												issueline.setM_Product_ID(main_product_ID);
												issueline.setQty(issueQty);
												issueline.setBOM_Product_ID(bom_product_ID);
												if (!issueline.save()) {
													isCommit = false;
													info = info + " Packaged material not saved;";
												}
											}
										}
										if (isCommit) {
											ispackageSave = true;
										}

									}

								}

							}
						}
					}

					// commit
					if (isCommit == true && (Female_Chick_ID > 0 || Male_Chick_ID > 0)) {
						trx.commit();
						isSave = true;
						info = info + "Data Saved Successfully \n";
						// FDialog.info(m_WindowNo, form, "<br>" + info);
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
						info = info + "\n" + lastError
								+ "\n <font color=red> MFG not completed. Plese Give entry Again.</font>";
						FDialog.error(m_WindowNo, "Error", "" + info);
					}

				} else // Tranasaction is not active
				{
					System.out
							.println("Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again.");
					InternaluseMoveError = true;
					ProdError = true;
					info = info + "<font color=red>Error :Transaction: " + get_TrxName()
							+ " is unable to Active.Please try again.</font>";
				}

			} catch (Exception e) {
				isSave = false;
				ProdError = true;
				System.out.println("Excep" + e.getMessage());
				e.printStackTrace();
				try {
					trx.rollback(); // trx.getConnection().rollback();
				} catch (Exception e1) {
					info = info + e1.getMessage();
					System.out.println("trx1 Rollback Excep" + e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				// No Production order created
				info = e.getMessage() + info + "<br><font color=red>Error: MFG Order Not Saved.</font>";
			} finally {
				if (trx != null)
					trx.close();
				trx = null;
			}

		}
		Timestamp end = new Timestamp(System.currentTimeMillis());
		System.out.println("start:" + start + "==End:" + end);
	}

	public String getBatchNo(int M_Locator_id, Timestamp movementFrom, int product_id, int m_attributesetInsFromId,
			String trxname) {
		String batchNo = "NoBatch";

		String desc = "";
		String sql = "" + "  SELECT " + " min(t_date),batchno  " + " FROM  " + " T_ProductionData   " + " WHERE "
				+ " hatcher_id='" + M_Locator_id + "'" + " and t_date<='" + movementFrom + "'" // it should be < not
																								// equal
				+ " AND processed='N' " + " AND m_product_id=" + product_id + " AND m_attributesetinstanceto_id="
				+ m_attributesetInsFromId + " group by batchno " + " ORDER BY batchno ";

		System.out.println("getBatchNo::::sql::" + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trxname);
			ResultSet rs = pstmt.executeQuery();
			int index = 0;
			if (rs.next()) {
				String movementdate = rs.getString(1);
				batchNo = rs.getString(2);
				// String m_movement_id=rs.getString(3);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return batchNo;
	}

	private int getBomProduct(int M_Product_ID1) {

		int m_product_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select bom.m_product_id from PP_Product_BOMLine line "
				+ "  join PP_Product_BOM bom on(line.PP_Product_BOM_ID= bom.PP_Product_BOM_ID) "
				+ " where line.m_product_id = " + M_Product_ID1 + " and bom.ad_client_id= " + AD_Client_ID
				+ " and bom.isActive ='Y'   and line.isActive ='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				// --bird , egg
				MProduct product = new MProduct(Env.getCtx(), rs.getInt(1), null);
				String cat = product.getM_Product_Category().getM_Product_Category_Parent().getName();
				if (cat.equals("DOC")) {
					m_product_ID = rs.getInt(1);
				}

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return m_product_ID;
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null) {
			AD_Org_ID = 0;
		} else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
					AD_Client_ID = getClientId(AD_Org_ID);
				} else {
					AD_Org_ID = 0;
				}
			} else {
				// System.out.println("=======else1=======");
			}

			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
			} else {
				// System.out.println("===========else2==========");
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

	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	private boolean deleteAllRecords() throws Exception {
		boolean retVal = false;
		int M_Production_ID = 0;
		String sql = "";
		if (productionOrderIDList != null && productionOrderIDList.size() > 0) {
			if (!productinPlanId_str.equals("")) {
				productinPlanId_str = productinPlanId_str.substring(0, productinPlanId_str.length() - 1);
			}

			sql = " DELETE  FROM M_ProductionLine " + " WHERE M_ProductionLine_ID in " + "(" + productinPlanId_str
					+ ")";
			// System.out.println("sql::"+sql);
			DB.executeUpdate(sql, get_TrxName());

			for (int i = 0; i < productionOrderIDList.size(); i++) {
				String productinOrderID_str = (String) productionOrderIDList.get(i);
				M_Production_ID = Integer.parseInt(productinOrderID_str);
				sql = " DELETE  FROM M_ProductionPlan " + " WHERE M_Production_ID in " + "(" + M_Production_ID + ")";
				// System.out.println("sql::"+sql);
				DB.executeUpdate(sql, get_TrxName());
				sql = " DELETE  FROM M_Production " + " WHERE M_Production_ID in " + "(" + M_Production_ID + ")";
				// System.out.println("sql::"+sql);
				DB.executeUpdate(sql, get_TrxName());
			}
		}
		sql = " DELETE  FROM m_InventoryLine " + " WHERE m_inventory_id in " + "(" + mInventoryForUnhatchedIntrnlUseId
				+ ")";
		// System.out.println("sql::"+sql);
		DB.executeUpdate(sql, get_TrxName());
		sql = " DELETE  FROM m_Inventory " + " WHERE m_inventory_id in " + "(" + mInventoryForUnhatchedIntrnlUseId
				+ ")";
		// System.out.println("sql::"+sql);
		DB.executeUpdate(sql, get_TrxName());

		sql = " DELETE  FROM m_InventoryLine " + " WHERE m_inventory_id in " + "(" + mInventoryForBurstIntrnlUseId
				+ ")";
		// System.out.println("sql::"+sql);
		DB.executeUpdate(sql, get_TrxName());
		sql = " DELETE  FROM m_Inventory " + " WHERE m_inventory_id in " + "(" + mInventoryForBurstIntrnlUseId + ")";
		// System.out.println("sql::"+sql);
		DB.executeUpdate(sql, get_TrxName());

		return retVal;
	}

	/*
	 * private HashMap getProductIDList(int prodId) throws Exception { HashMap
	 * productIDList=new HashMap(); StringBuffer sql = new StringBuffer("");
	 * sql.append( "SELECT"+ //-- Product " pbom.m_product_id,value"+ //1,2
	 * " FROM M_Product_BOM pbom,M_Product mp "+ " WHERE " +
	 * " M_ProductBOM_ID="+prodId+" and pbom.m_product_id=mp.m_product_id " +
	 * //" order by pbom.m_product_id" " order by value"
	 * 
	 * + ""); System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
	 * log.fine("InvSQL=" + sql.toString()); try { PreparedStatement pstmt =
	 * DB.prepareStatement(sql.toString(), null); ResultSet rs =
	 * pstmt.executeQuery(); String subStr="X"; while (rs.next()) { String
	 * prodIdStr=rs.getString(1); String prodValue=rs.getString(2); boolean
	 * isEggProduct=isEggProduct(prodValue); if(isEggProduct) { continue; }
	 * if(prodValue !=null && prodValue.length()>6) { subStr=prodValue.substring(6,
	 * prodValue.length()); } productIDList.put(prodIdStr,subStr); } rs.close();
	 * pstmt.close(); } catch (SQLException e) { log.log(Level.SEVERE,
	 * sql.toString(), e); }
	 * 
	 * return productIDList; }
	 */
	// Shyamal on 06-01-15: query for 360 BOM from 3 layer table
	private HashMap getProductIDList(int prodId) throws Exception {
		HashMap productIDList = new HashMap();
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT pbom.m_product_id,pbom.value "
				+ "FROM pp_Product_BOMline pboml,pp_Product_BOM pbom,M_Product mp " + "WHERE  pboml.m_Product_id="
				+ prodId + " " + "and pbom.m_product_id=mp.m_product_id "
				+ "and pboml.pp_Product_BOM_id=pbom.pp_Product_BOM_id " + "order by value");
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			String subStr = "X";
			while (rs.next()) {
				String prodIdStr = rs.getString(1);
				String prodValue = rs.getString(2);
				boolean isEggProduct = isEggProduct(prodValue);
				if (isEggProduct) {
					continue;
				}
				if (prodValue != null && prodValue.length() > 6) {
					subStr = prodValue.substring(6, prodValue.length());
				}
				productIDList.put(prodIdStr, subStr);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return productIDList;
	}

	/*
	 * private TreeMap getProductIDList1(int prodId,String trxname) throws Exception
	 * { //HashMap productIDList=new HashMap(); TreeMap productIDList=new TreeMap();
	 * StringBuffer sql = new StringBuffer(""); sql.append( "SELECT"+ //-- Product
	 * " pbom.m_product_id,value"+ //1,2 " FROM M_Product_BOM pbom,M_Product mp "+
	 * " WHERE " +
	 * " M_ProductBOM_ID="+prodId+" and pbom.m_product_id=mp.m_product_id " +
	 * //" order by pbom.m_product_id" " order by value"
	 * 
	 * + ""); System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
	 * log.fine("InvSQL=" + sql.toString()); try { PreparedStatement pstmt =
	 * DB.prepareStatement(sql.toString(), trxname); ResultSet rs =
	 * pstmt.executeQuery(); String subStr="X"; while (rs.next()) { String
	 * prodIdStr=rs.getString(1); String prodValue=rs.getString(2); boolean
	 * isEggProduct=isEggProduct(prodValue); if(isEggProduct) { continue; }
	 * if(prodValue !=null && prodValue.length()>6) { subStr=prodValue.substring(6,
	 * prodValue.length()); } productIDList.put(prodIdStr,subStr); } rs.close();
	 * pstmt.close(); } catch (SQLException e) { log.log(Level.SEVERE,
	 * sql.toString(), e); }
	 * 
	 * return productIDList; }
	 */
	// Shyamal on 06-01-15: query for 360 BOM from 3 layer table
	private TreeMap getProductIDList1(int prodId, String trxname) throws Exception {
		// HashMap productIDList=new HashMap();
		TreeMap productIDList = new TreeMap();
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT pbom.m_product_id,pbom.value "
				+ "FROM pp_Product_BOMline pboml,pp_Product_BOM pbom,M_Product mp " + "WHERE  pboml.m_Product_id="
				+ prodId + " " + "and pbom.m_product_id=mp.m_product_id "
				+ "and pboml.pp_Product_BOM_id=pbom.pp_Product_BOM_id " + "order by value");
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trxname);
			ResultSet rs = pstmt.executeQuery();
			String subStr = "X";
			while (rs.next()) {
				String prodIdStr = rs.getString(1);
				String prodValue = rs.getString(2);
				boolean isEggProduct = isEggProduct(prodValue);
				if (isEggProduct) {
					continue;
				}
				if (prodValue != null && prodValue.length() > 6) {
					subStr = prodValue.substring(6, prodValue.length());
				}
				productIDList.put(prodIdStr, subStr);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return productIDList;
	}

	public int getAttribSetInstanceId(int M_Product_ID, int position) {
		int i = position;
		// System.out.println("position::"+position+"i::"+i);
		Vector productLine = (Vector) productList.get(i);
		String attributesetInstanceFrom = (String) productLine.get(2);

		int M_AttributeSet_ID = 0;
		int MAttributeSetInstance_ID = 0;
		ArrayList attribUse = new ArrayList();
		MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
		// System.out.println("bproduct*************productName"+bproduct.getName()+"attributesetInstanceFrom::::::::"+attributesetInstanceFrom);
		String firstVal = "";
		String anotherVal = "";
		MAttributeSet mAttributeSet1 = bproduct.getAttributeSet();
		if (attributesetInstanceFrom != null && !attributesetInstanceFrom.equals("---")) {
			StringTokenizer st = new StringTokenizer(attributesetInstanceFrom, "_");

			int count = 0;
			while (st.hasMoreTokens()) {
				// System.out.println("bproduct*************productName"+bproduct.getName()+"attributesetInstanceFrom::::::::"+attributesetInstanceFrom);
				System.out.println("st.countTokens()::" + st.countTokens());
				System.out.println("-----a----firstVal::count=" + count + "--" + firstVal);
				if (count == 0) {
					firstVal = st.nextToken();
					count++;
					System.out.println("-----b----firstVal::count=" + count + "--" + firstVal);
					continue;
				} else {
					anotherVal = st.nextToken();
					count++;
					System.out.println("-----c----anotherVal::count=" + count + "--" + anotherVal);
				}
//					System.out.println("-----d----firstVal::count="+count+"--"+firstVal);
			}

//				System.out.println("-----e----firstVal::count="+count+"--"+firstVal);

			// System.out.println("-----mAttributeSet1::"+mAttributeSet1+"--mAttributeSet1.isMandatoryAlways()::"+mAttributeSet1.isMandatoryAlways()+"mAttributeSet1.isInstanceAttribute()::"+mAttributeSet1.isInstanceAttribute()+"mAttributeSet1name::"+mAttributeSet1.getName());

			if (mAttributeSet1 != null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute()) {
				M_AttributeSet_ID = mAttributeSet1.getM_AttributeSet_ID();
				if (M_AttributeSet_ID != 0) {
					String sql = "SELECT mau.M_Attribute_ID,mau.SeqNo " + " FROM M_AttributeUse mau"
							+ " WHERE mau.M_AttributeSet_ID=" + M_AttributeSet_ID + "" + " ORDER BY mau.SeqNo";
					System.out.println("sql::" + sql);
					try {
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						ResultSet rs = pstmt.executeQuery();
						while (rs.next()) {
							int M_Attribute_ID = rs.getInt(1);
							String seqNo = rs.getString(2);
							Vector v = new Vector();
							v.add(0, "" + M_Attribute_ID);
							v.add(1, seqNo);
							attribUse.add(v);
							System.out.println(rs.getInt(1) + "-" + rs.getString(2));
						}
						rs.close();
						pstmt.close();
					} catch (SQLException e) {
						log.log(Level.SEVERE, sql.toString(), e);
					}

					String desc = firstVal;
					// System.out.println("attribUse.size()::"+attribUse.size());
					// System.out.println("attribUse::"+attribUse);
					String defaultVal = "0";
					for (int y = 0; y < attribUse.size() - 1; y++) {
						/**
						 * Rifat Added 23 Dec 2018 Update attribute hatch date by production movement
						 * date
						 */
						// desc=desc+"_"+defaultVal;// blocked rifat
						if (mAttributeSet1.get_ID() == 1000001) {
							if (y == 5) {
								Timestamp ts = (Timestamp) dateField.getValue();
								Date date = new Date(ts.getTime());
								SimpleDateFormat jdf = new SimpleDateFormat("dd-MM-yyyy");
								String hatch_date = jdf.format(date);
								desc = desc + "_" + hatch_date;
							} else {
								desc = desc + "_" + defaultVal;
							}
						} else {
							desc = desc + "_" + defaultVal;
						}
						// rifat end

					}
					// System.out.println("desc::"+desc);

					// MAttributeSetInstance mAttributeSetInstance=new
					// MAttributeSetInstance(ctx,MAttributeSetInstance_ID,null);
					MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(ctx,
							MAttributeSetInstance_ID, get_TrxName());
					mAttributeSetInstance.setDescription(desc);
					mAttributeSetInstance.setMAttributeSet(mAttributeSet1);
					/**
					 * Rifat Added 23 Dec 2018 update Ad_org_id for MAttributeInstance record
					 */

					mAttributeSetInstance.setAD_Org_ID(AD_Org_ID);
					// Rifat End
					mAttributeSetInstance.save();
					MAttributeSetInstance_ID = mAttributeSetInstance.getM_AttributeSetInstance_ID();
					// System.out.println("--------3----------MAttributeSetInstance_ID::"+MAttributeSetInstance_ID);

					for (int y = 0; y < attribUse.size(); y++) {
						Vector v = (Vector) attribUse.get(y);
						String M_Attribute_ID_str = (String) v.get(0);
						int M_Attribute_ID = Integer.parseInt(M_Attribute_ID_str);
						String seqNo = (String) v.get(1);
						int mAttributeInstanc_Id = 0;
						// MAttributeInstance mAttributeInstance1=new
						// MAttributeInstance(ctx,mAttributeInstanc_Id,null);
						MAttributeInstance mAttributeInstance1 = new MAttributeInstance(ctx, mAttributeInstanc_Id,
								get_TrxName());
						mAttributeInstance1.setM_Attribute_ID(M_Attribute_ID);
						mAttributeInstance1.setM_AttributeSetInstance_ID(MAttributeSetInstance_ID);
						String value = "0";
						BigDecimal valueNumber = Env.ZERO;
						boolean isSetValueNumber = false;
						if (seqNo != null && seqNo.equals("10")) {
							value = firstVal;
							int M_AttributeValue_ID = getM_attributevalue_id(M_Attribute_ID, value);
							if (M_AttributeValue_ID > 0) {
								mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
							}
						}
						try {
							valueNumber = new BigDecimal(value);
							isSetValueNumber = true;
						} catch (Exception e) {
							isSetValueNumber = false;
							System.out.println("e::" + e.getMessage());
						}

						if (isSetValueNumber) {
							mAttributeInstance1.setValueNumber(valueNumber);
						}
						mAttributeInstance1.setValue(value);
						mAttributeInstance1.save();
					} // for attribUse.size() end
				} // M_AttributeSet_ID!=0 if end
			} // mAttributeSet1 if end
		} // attributesetInstanceFrom if end
		return MAttributeSetInstance_ID;
	}// getAttributeSetInstaceToId end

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
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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

	/*
	 * check if it is is an egg product(is 999 product)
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

	private String isPeriodOpen() throws Exception {
		// Muntasim 20 May 09
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		/*
		 * if (!MPeriod.isOpen(Env.getCtx(), DateTrx,
		 * MDocType.DOCBASETYPE_MaterialProduction)) { isPeriodOpen =
		 * "Error : PeriodClosed "; System.out.println("Error : PeriodClosed"); }
		 */
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingOrder)) {
			isPeriodOpen = "Error : PeriodClosed MO ";
			System.out.println("Error : PeriodClosed");
		} else if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingCostCollector)) {
			isPeriodOpen = isPeriodOpen + " Error : PeriodClosed : MCC";
			System.out.println("Error : PeriodClosed");
		} else {
			// System.out.println("Period Not Closed");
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
	 * getProductionInfoForGrowing
	 * 
	 * @return Get date & next date of production
	 */
	private HashMap getmovementInfoForSowingSetterDate() {
		HashMap dateMap = new HashMap();
		int productId = 0;
		String attributesetInstanceFromId = "";
		/// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String product_id_str = "";
		Iterator itr = productIDList.iterator();
		while (itr.hasNext()) {
			product_id_str = product_id_str + itr.next() + ",";
		}

		if (!product_id_str.equals("") && product_id_str.endsWith(",")) {
			product_id_str = product_id_str.substring(0, product_id_str.length() - 1);
		}

		String attibuteSetInstance_id_str = "";
		itr = attibuteSetInstanceIDList.iterator();
		while (itr.hasNext()) {
			attibuteSetInstance_id_str = attibuteSetInstance_id_str + itr.next() + ",";
		}

		if (!attibuteSetInstance_id_str.equals("") && attibuteSetInstance_id_str.endsWith(",")) {
			attibuteSetInstance_id_str = attibuteSetInstance_id_str.substring(0,
					attibuteSetInstance_id_str.length() - 1);
		}

		if (!product_id_str.equals("") && !attibuteSetInstance_id_str.equals("")) {
			String sql = "";
			// get rows from m_productionline table
			sql = "" + " select "
					+ " m_product_id,m_attributesetinstanceto_id,to_char(min(MovementDate),'YYYY-MM-DD') as movDate,  "
					+ " min(MovementDate)+1 as nextMovDate       " + " from  " + " m_movement a,m_movementline b"
					+ " where  " + " M_Locatorto_ID=" + M_Locator_ID + " and " + " m_product_id in (" + product_id_str
					+ ") AND  " + " m_attributesetinstanceto_id in (" + attibuteSetInstance_id_str + ") AND "
					+ " a.AD_Client_ID=" + AD_Client_ID + "  " + " AND a.m_movement_id=b.m_movement_id  " + " group by "
					+ " m_product_id ,m_attributesetinstanceto_id";
			System.out.println("getmovementInfoForSowingSetterDate for ::\n" + sql + "\n\n");
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					String m_product_id = "", attibset_ins_id = "", movDate = "";
					Timestamp nextMovDate = null;
					m_product_id = rs.getString(1);
					attibset_ins_id = rs.getString(2);
					movDate = rs.getString(3);
					nextMovDate = rs.getTimestamp(4);

					Vector v = new Vector();
					v.add(0, movDate);
					v.add(1, nextMovDate);
					String key = m_product_id + "-" + attibset_ins_id;
					dateMap.put(key, v);
				}
				rs.close();
				pstmt.close();
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
				System.out.println("-------getProductionInfoForProduction------ex---------------" + e.getStackTrace());
			}
		}
		return dateMap;
	} // getmovementInfoForSowingSetterDate
	/*
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList1(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		/// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,p.Value,p.Name," + // 1,2,3
				// -- Locator
				" s.M_Locator_ID, " + // 4
				// -- Storage
				// " s.QtyOnHand-s.QtyReserved AS QtyAvailable,"+ //5
				" (coalesce( s.qtyonhand ,0)) AS QtyAvailable," + // 2 19 Nov 09
				// -- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" + // 6,7,8
				" ,split_part(asi.description,'_',1)" + // 9
				" FROM M_StorageOnHand s" 
				+ " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE " 
				+ " s.AD_Org_ID=" + AD_Org_ID 
				+ " AND s.AD_Client_ID="+ AD_Client_ID + " " 
				+ " AND s.M_Locator_ID=" + M_Locator_ID 
				+ " and p.M_Product_ID in" + "(" + " select m_product_id from m_product p,m_product_category pc"
				+ " where " + " p.m_product_category_id =pc.m_product_category_id and"
				+ " pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Egg' and ad_client_id="+ AD_Client_ID + " )" + " )" 
				+ " and s.M_AttributeSetInstance_ID >0 " 
				+ " order by p.Value");

		System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(8)); // 2-attrib from //=================line2[attrib set from]
				line.add(rs.getString(5)); // 3-Qty available //================line3[available qty]
				line.add(rs.getString(6)); // =================line4[attrib set from id]
				line.add(rs.getString(9)); // =================line5[Flock id]
				data.add(line);

				int productId = rs.getInt(1);
				String attributesetInstanceFromId = rs.getString(6);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// System.out.println("data::"+data);
		return data;
	}

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts() throws Exception {
		HashMap hm = new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				String productName = product1.getValue();
				String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
				int m_attributesetInsFromId = Integer.parseInt(m_attributesetInsFromId_str);
				BigDecimal birdQty = Env.ZERO;
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = m_AvlQty = new BigDecimal(m_AvlQty_str);
				birdQty = m_AvlQty;
				String key = M_Product_ID1 + "-" + m_attributesetInsFromId;
				hm.put(key, birdQty);
			}
		}

		String shortage_msg = "";
		int productId = 0;
		String attributesetInstanceFrom = "";
		String availableQty_str = "";
		String attributesetInstanceFromId = "";
		BigDecimal availableQty = Env.ZERO;
		ArrayList productList = this.getProductList1(AD_Org_ID, M_Locator_ID);
		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			String key1 = "";
			for (int k = 0; k < productLine.size(); k++) {
				KeyNamePair pp = (KeyNamePair) productLine.get(1);
				productId = pp.getKey();
				attributesetInstanceFromId = (String) productLine.get(4);
				availableQty_str = (String) productLine.get(3);
				availableQty = new BigDecimal(availableQty_str);
				key1 = productId + "-" + attributesetInstanceFromId;
			}
			if (hm.containsKey(key1)) {
				BigDecimal availableQty1 = (BigDecimal) hm.get(key1);
				if (availableQty.compareTo(availableQty1) < 0) {
					shortage_msg = "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>"
							+ "";
					break;
				}
			}
		}

		for (int i = 0; i < packagingMaterialList.size(); i++) {
			Vector line = (Vector) packagingMaterialList.get(i);
			int main_product_ID = (Integer) line.get(0);
			WNumberEditor qtyField = (WNumberEditor) line.get(1);
			BigDecimal issueQty = (BigDecimal) qtyField.getValue();
			if (issueQty == null) {
				MProduct product1 = new MProduct(Env.getCtx(), main_product_ID, null);
				shortage_msg = "<font color='red'>Packaging Materials Consume Qty Should be Zero/ More than Zero</font>"
						+ "\nProduct: " + product1.getValue() + "-" + product1.getName();
				break;

			}
			MProduct product1 = new MProduct(Env.getCtx(), main_product_ID, null);
			int G_StoreLoc_ID = getGStoreLoc(ad_warehouse_id);
			
			BigDecimal availableqty = getAvailableQty(AD_Org_ID, G_StoreLoc_ID, main_product_ID);
			//BigDecimal availableqty = getAvailableQty(AD_Org_ID, M_Locator_ID, main_product_ID);
			if (availableqty.compareTo(issueQty) < 0) {
				shortage_msg = "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>"
						+ "\nProduct: " + product1.getValue() + "-" + product1.getName() + "" + "\nAvailable Qty: "
						+ availableqty + " \nConsume Qty: " + issueQty + "";
				break;
			}

		}
		return shortage_msg;
	}

	private BigDecimal getAvailableQty(int aD_Org_ID, int m_Locator_ID, int main_product_ID) {
		BigDecimal qty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("SELECT Round((coalesce( sum(s.qtyonhand) ,0)),3) AS QtyAvailable" + " FROM M_StorageOnHand s"
				+ " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE " + "s.AD_Org_ID=" + aD_Org_ID 
				+ " AND s.M_Locator_ID=" + m_Locator_ID
				+ " and p.M_Product_ID =" + main_product_ID 
				+ " and s.M_AttributeSetInstance_ID >0 ");

		System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;
	}

	/**
	 * Get ChicksDeliveryArea Locator ID
	 * 
	 * @return locators
	 * @date :03 Oct 09
	 */
	private int getChicksDeliveryAreaLocators(String wareHouseId) {
		int chicksDeliveryAreaLocator_id = 0;
		try {
			String sql = "" + " SELECT M_Locator_ID,Value " + " FROM  " + " M_Locator  " + " WHERE  M_Warehouse_ID="
					+ wareHouseId + " AND value like '%-ChicksDeliveryArea%'" + " ORDER BY Value";
			System.out.println("sql" + sql);
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				chicksDeliveryAreaLocator_id = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			System.out.println("Excp:" + e.getMessage());
		}
		return chicksDeliveryAreaLocator_id;
	}

	/**
	 * Check if MovementLine is created
	 * 
	 * @author Muntasim
	 * @date 04 Oct 09
	 */
	private boolean isMovementLineCreated(int headerId) throws Exception {
		boolean isCreated = false;

		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT" + " M_MovementLine_ID " + " FROM M_MovementLine" + " WHERE " + " M_Movement_ID=" + headerId
				+ "" + "");
		System.out.println("isMovementLineCreated sql::" + sql.toString());
		log.fine("isLineCreated SQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				isCreated = true;
			} else {
				System.out.println("No Line has been created for M_Movement_ID:" + headerId);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return isCreated;
	}

	/*
	 * @date 05 Sep 09
	 * 
	 */
	private boolean isIntegerValue(BigDecimal bd) {

		boolean ret;

		try {
			bd.toBigIntegerExact();
			ret = true;
		} catch (ArithmeticException ex) {
			ret = false;
		}
		return ret;
	}

	/*
	 * isPriceTolerenced
	 * 
	 * @author Muntasim
	 * 
	 * @date 09 Aug 10
	 */
	private String isPriceTolerenced_old(HashMap hm, MProduct m_product, BigDecimal m_qty) throws Exception {
		String retMsg = "";
		String productIdStr = "";
		BigDecimal totalprice = Env.ZERO;
		BigDecimal unitprice = Env.ZERO;
		Iterator iterator = hm.keySet().iterator();
		while (iterator.hasNext()) {
			productIdStr = productIdStr + iterator.next() + ",";
		}
		if (!productIdStr.equals("") && productIdStr.endsWith(",")) {
			productIdStr = productIdStr.substring(0, productIdStr.length() - 1);
		}

		System.out.println("m_product::" + m_product.getM_Product_ID() + "m_product:::::::::" + m_product.getValue());

		if (!productIdStr.equals("")) {
			int count = 0;
			StringBuffer sql = new StringBuffer("");
			/// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append("SELECT" +
			// -- Product
					" currentcostprice,m_product_id" + // 1,2
					" FROM M_Cost" + " WHERE " + "     AD_Org_ID=" + AD_Org_ID + " "
					+ " AND M_AttributeSetInstance_ID=0 " + " AND C_AcctSchema_ID=1000000 "
					+ " AND M_CostType_ID=1000000 " + " AND M_CostElement_ID=1000001 " + " AND M_Product_ID in ("
					+ productIdStr + ")" + "");
			System.out.println("isReasonablePrice sql.toString()$$$$$$$$$$$$::" + sql.toString());
			log.fine("SQL=" + sql.toString());
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal currentcostprice = Env.ZERO;
				BigDecimal lineprice = Env.ZERO;

				while (rs.next()) {
					count++;
					int product_id = rs.getInt(2);
					currentcostprice = rs.getBigDecimal(1);
					BigDecimal reqQty = Env.ZERO;
					if (hm.containsKey("" + product_id)) {
						reqQty = (BigDecimal) hm.get("" + product_id);
					}
					if (reqQty.compareTo(Env.ZERO) == 1) {
						lineprice = currentcostprice.multiply(reqQty);
						totalprice = totalprice.add(lineprice);
						System.out.println("product_id:" + product_id + "currentcostprice: " + currentcostprice
								+ "reqQty:" + reqQty + "   lineprice:" + lineprice);
					}
				}
				rs.close();
				pstmt.close();
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		if (m_qty.compareTo(Env.ZERO) != 0) {
			unitprice = totalprice.divide(m_qty, 10, BigDecimal.ROUND_HALF_UP);
		}
		System.out.println("totalprice::" + totalprice + "m_qty::" + m_qty + "unitprice" + unitprice);
		BigDecimal costTolerance = Env.ZERO;
//				String cost_tolerance_str=m_product.getGroup1();
//				System.out.println("cost_tolerance_str::"+cost_tolerance_str+"m_product::"+m_product.getValue());
//				if(cost_tolerance_str !=null && !cost_tolerance_str.equals(""))
//				{
//					costTolerance=new BigDecimal(cost_tolerance_str);
//				}

		// 26 Oct 10
		// Getting the production list price for the produced product
		BigDecimal list_price = Env.ZERO;
		BigDecimal limit_price = Env.ZERO;
		int m_pricelist_version_id = 1001401;
		String sql = "SELECT " + " pricelist,pricelimit" + " FROM m_productprice " + " WHERE " + " m_product_id='"
				+ m_product.getM_Product_ID() + "' " + " AND AD_Client_ID=" + 1000000 + " AND m_pricelist_version_id="
				+ m_pricelist_version_id;
		System.out.println(" sql" + sql);
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				list_price = rs.getBigDecimal(1);
				limit_price = rs.getBigDecimal(2);
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		costTolerance = list_price;
		System.out.println("unitprice::" + unitprice + "costTolerance::" + costTolerance);
		if (costTolerance.compareTo(Env.ZERO) == 0) {
			retMsg = "Cost Tolerance Value is missing for " + m_product.getValue() + ".";
			// System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if (costTolerance.compareTo(Env.ZERO) < 0) {
			retMsg = "Cost Tolerance Value can tot be negative for " + m_product.getValue() + "";
			// System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if (unitprice.compareTo(costTolerance) > 0) {
			retMsg = "Production cost exceeds  cost tolerance value for " + m_product.getValue()
					+ ".\nPlz check your raw material prices & contact with System Admin.";
			// System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice+"=======unitprice.compareTo(costTolerance)"+unitprice.compareTo(costTolerance));
			return retMsg;
		}
		// System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
		return retMsg;
	}

	/*
	 * isPriceTolerenced
	 * 
	 * @author Muntasim
	 * 
	 * @date 27 Dec 10
	 */
	private String isPriceTolerenced(HashMap hm, MProduct m_product, BigDecimal m_qty) throws Exception {
		String retMsg = "";
		String productIdStr = "";
		BigDecimal totalprice = Env.ZERO;
		BigDecimal unitprice = Env.ZERO;
		Iterator iterator = hm.keySet().iterator();
		while (iterator.hasNext()) {
			productIdStr = productIdStr + iterator.next() + ",";
		}
		if (!productIdStr.equals("") && productIdStr.endsWith(",")) {
			productIdStr = productIdStr.substring(0, productIdStr.length() - 1);
		}
		int chick_M_Product_ID = Integer.parseInt(productIdStr);
		MProduct chickproduct = new MProduct(Env.getCtx(), chick_M_Product_ID, null);

		System.out.println(
				"egg m_product id::" + m_product.getM_Product_ID() + "m_product:::::::::" + m_product.getValue()
						+ "chickproduct id::" + chickproduct.get_ID() + "chickproduct " + chickproduct.getValue());

		if (!productIdStr.equals("") && m_product != null) {
			int count = 0;
			StringBuffer sql = new StringBuffer("");
			/// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append("SELECT" +
			// -- Product
					" currentcostprice,m_product_id" + // 1,2
					" FROM M_Cost" + " WHERE " + "     AD_Org_ID=" + AD_Org_ID + " "
					+ " AND M_AttributeSetInstance_ID=0 " + " AND C_AcctSchema_ID=1000000 "
					+ " AND M_CostType_ID=1000000 " + " AND M_CostElement_ID=1000001 " + " AND M_Product_ID in ("
					+ m_product.getM_Product_ID() + ")" + "");
			System.out.println("EggPrice sql.toString()$$$$$$$$$$$$::" + sql.toString());
			log.fine("SQL=" + sql.toString());
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal currentcostprice = Env.ZERO;
				BigDecimal lineprice = Env.ZERO;

				while (rs.next()) {
					count++;
					int product_id = rs.getInt(2);
					currentcostprice = rs.getBigDecimal(1);
					BigDecimal reqQty = Env.ZERO;
					if (hm.containsKey("" + productIdStr)) {
						reqQty = (BigDecimal) hm.get("" + productIdStr);
					}
					if (reqQty.compareTo(Env.ZERO) == 1) {
						lineprice = currentcostprice.multiply(m_qty);
						if (reqQty.compareTo(Env.ZERO) != 0) {
							unitprice = lineprice.divide(reqQty, 10, BigDecimal.ROUND_HALF_UP);
						}
						System.out.println("product_id:" + product_id + "currentcostprice: " + currentcostprice
								+ "reqQty:" + reqQty + "   lineprice:" + lineprice);
						System.out.println("EggPrice:" + currentcostprice + "Lineqty::" + m_qty + "lineprice::"
								+ lineprice + "ChickQty::" + reqQty + "unitprice" + unitprice);
					}
				}
				rs.close();
				pstmt.close();
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}

		BigDecimal costTolerance = Env.ZERO;
		// 26 Oct 10
		// Getting the tolerance list price for the produced product
		BigDecimal list_price = Env.ZERO;
		BigDecimal limit_price = Env.ZERO;
		// int m_pricelist_version_id=1001400; //muntasim pc
		int m_pricelist_version_id = 1004244; // Tolerance Pricelist Version
		// int m_pricelist_version_id=1004245 ;// Transfer Pricelist Version
		String sql = "SELECT " + " pricelist,pricelimit" + " FROM m_productprice " + " WHERE " + " m_product_id='"
				+ productIdStr + "' " + " AND AD_Client_ID=" + 1000000 + " AND m_pricelist_version_id="
				+ m_pricelist_version_id;
		System.out.println(" sql" + sql);
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				list_price = rs.getBigDecimal(1);
				limit_price = rs.getBigDecimal(2);
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		costTolerance = list_price;
		System.out.println("unitprice::" + unitprice + "costTolerance::" + costTolerance);
		if (costTolerance.compareTo(Env.ZERO) == 0) {
			retMsg = "Cost Tolerance Value is missing for " + chickproduct.getValue() + ".";
			// System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if (costTolerance.compareTo(Env.ZERO) < 0) {
			retMsg = "Cost Tolerance Value can tot be negative for " + chickproduct.getValue() + "";
			// System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if (unitprice.compareTo(costTolerance) > 0) {
			retMsg = "Production cost exceeds  cost tolerance value for " + chickproduct.getValue()
					+ ".\nPlz check your raw material prices & contact with System Admin.";
			// System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice+"=======unitprice.compareTo(costTolerance)"+unitprice.compareTo(costTolerance));
			return retMsg;
		}
		// System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
		return retMsg;
	}

	/**
	 * Get internal use quantity
	 * 
	 * @return qty
	 * @date :20 Dec 10
	 */
	private BigDecimal getInternalUseQty(String hatcher_id, Timestamp movementDate, int product_id,
			int m_attributesetInsFromId) {
		BigDecimal total_internalUse_qty = Env.ZERO;
		int setter_id = 0;
		String batchno = "";
		String m_chickprod_unhatched_id = "";
		HashMap hm = new HashMap();
		BigDecimal crackedqty = Env.ZERO, damagedqty = Env.ZERO, candlingqty = Env.ZERO;
//				try
//				{
//					String sql = ""+
//						" SELECT " +
//						//"  setter_id,batchno " +
//						//"  distinct(setter_id),batchno,movementDate  " +
//						" distinct(setter_id),batchno" +
//						" FROM  " +
//						" M_ChickProd_Unhatched  " +
//						" WHERE  " +
//						" hatcher_ID='"+hatcher_id +"'"+
//						" AND movementDate < '" +movementDate+"'" +
//						" AND processed='N'" +
//						" AND m_product_id="+product_id+
//						" AND m_attributesetinstance_id="+m_attributesetInsFromId+
////						" group by setter_id,batchno,movementDate" +
////						" ORDER BY movementDate,batchno";
//						" group by setter_id,batchno" +
//						" ORDER BY batchno";	
//					System.out.println("getInternalUseQty sql1"+sql);
//					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
//					ResultSet rs = pstmt.executeQuery();
//					while (rs.next())
//					{
//						setter_id=rs.getInt(1);  
//						batchno=rs.getString(2);
//						hm.put(""+setter_id,batchno);
//					}
//				rs.close();
//				pstmt.close();
//				}
//				catch (Exception e)
//				{
//					System.out.println("Excp:"+e.getMessage());
//				}

//				System.out.println("hm"+hm);
//				
//				Iterator iterator = hm.keySet().iterator();
//				while( iterator. hasNext() )
//				{
//					String key=(String)iterator.next();
//					String value=(String)hm.get(key);
//					
		try // 04 Jan 11 Masud
		{
			String sql = "" +
			/*
			 * " SELECT crackedqty,damagedqty,candlingqty,M_ChickProd_Unhatched_ID " +
			 * " FROM  " + " M_ChickProd_Unhatched  " + " WHERE  " + " setter_ID in "+
			 * " (select distinct setter_ID from M_ChickProd_Unhatched " +
			 * " WHERE hatcher_ID='"+hatcher_id +"'"+ " and setter_ID is not null) "+
			 * //" AND batchno = '" +value+"'" + " AND movementDate < '" +movementDate+"'" +
			 * " AND processed='N'" + " AND m_product_id="+product_id+
			 * " AND m_attributesetinstance_id="+m_attributesetInsFromId+
			 * " ORDER BY movementDate,batchno";
			 */

					" SELECT coalesce(crackedqty,0),coalesce(damagedqty,0),coalesce(candlingqty,0),T_ProductionData_ID "
					+ " FROM  " + " T_ProductionData  " + " WHERE  " + " setter_ID in "
					+ " (select distinct setter_ID from T_ProductionData " + " WHERE hatcher_ID='" + hatcher_id + "'"
					+ " and setter_ID is not null) " +
					// " AND batchno = '" +value+"'" +
					" AND T_Date <= '" + movementDate + "'" + " AND isprocessed='N'" + " AND m_product_id=" + product_id
					+ " AND m_attributesetinstance_id=" + m_attributesetInsFromId + " ORDER BY T_Date,Flock";

			System.out.println("getInternalUseQty sql2" + sql);
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				crackedqty = rs.getBigDecimal(1);
				damagedqty = rs.getBigDecimal(2);
				candlingqty = rs.getBigDecimal(3);
				m_chickprod_unhatched_id = rs.getString(4);// temp_ID
				if (!m_chickprod_unhatchedIDList.contains(m_chickprod_unhatched_id)) {
					m_chickprod_unhatchedIDList.add(m_chickprod_unhatched_id);
				}
				System.out.println(
						"crackedqty:" + crackedqty + "damagedqty:" + damagedqty + "candlingqty:" + candlingqty);

				total_internalUse_qty = total_internalUse_qty.add(crackedqty);
				total_internalUse_qty = total_internalUse_qty.add(damagedqty);
				total_internalUse_qty = total_internalUse_qty.add(candlingqty);
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			System.out.println("Excp:" + e.getMessage());
		}
		// }

		System.out.println("total_internalUse_qty" + total_internalUse_qty);
		totalinternalcounter.put(m_attributesetInsFromId, total_internalUse_qty);
		return total_internalUse_qty;
	}

	/**
	 * moveInternalUseProducts
	 * 
	 * @date 20 Dec 10
	 */

	public void moveInternalUseProducts(Timestamp DateTrx, int M_Product_ID, int M_Locator_ID,
			int M_AttributeSetInstance_ID, BigDecimal QtyInternalUse) {
		MMovement mMovement = new MMovement(Env.getCtx(), 0, null);// 14 Oct 10
		Timestamp now = new Timestamp(System.currentTimeMillis());
		String description = "Movement-" + now;
		mMovement.setDescription(description);
		int C_DocType_ID = 1000022;// Material Movement KFG 26 JUly 09
		mMovement.setC_DocType_ID(C_DocType_ID);
		mMovement.setApprovalAmt(Env.ZERO);
		mMovement.setAD_Org_ID(AD_Org_ID);
		mMovement.setMovementDate(DateTrx);// added 12 jan 2009
		boolean isSavemMovement = mMovement.save();
		if (!isSavemMovement) {
			System.out.println("Movement not saved");
			info = info + "Error:Movement Not saved.\n";
		}

		MMovementLine mMovementLine = new MMovementLine(mMovement);
		mMovementLine.setDescription(description);
		mMovementLine.setM_Product_ID(M_Product_ID);
		mMovementLine.setM_Locator_ID(m_internalUse_locator_id);
		mMovementLine.setM_LocatorTo_ID(M_Locator_ID);
		// System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
		mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
		mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstance_ID);
		mMovementLine.setMovementQty(QtyInternalUse);
		mMovementLine.setAD_Org_ID(AD_Org_ID);
		boolean isSavemMovementLine = mMovementLine.save();
		if (!isSavemMovementLine) {
			System.out.println("MovementLine not saved");
		}
		if (mMovement != null) {
			System.out.println("run process 1 start");
			mMovement.setDocAction(MMovement.DOCACTION_Complete);
			boolean isProcessed = mMovement.processIt(MMovement.DOCACTION_Complete);
			boolean isMovementSave = false;
			isMovementSave = mMovement.save();
			if (isMovementSave) {

			} else {
				String status = mMovement.getDocStatus();
				info = info + "[<font color=red>" + status + "</font>]\n";
			}
			System.out.println("run process 1 end\n\n\n\n\n\n======================================");
		}

	}

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getInternalUseLocator(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE  M_Warehouse_ID=" + wareHouseId
				+ " AND (value like '%-InternalUse%')" // 08 Feb 10
				+ " ORDER BY Value"; // 17 June 09
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	/*
	 * 27 Dec 10 isAvailableInternalUseQty in InternalUse Location
	 */

	public String isAvailableInternalUseQty(int M_Locator_ID, int M_Product_ID, int M_AttributeSetInstance_ID,
			BigDecimal intanalUseQty) {
		String retMsg = "";
		BigDecimal storage_qty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		/// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT" + " (coalesce( s.qtyonhand ,0)) AS QtyAvailable " + //
				" FROM M_StorageOnHand s" + " WHERE " 
				+ " s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.M_Locator_ID=" + M_Locator_ID 
				+ " and s.M_Product_ID = ANY (ARRAY (" + M_Product_ID + " ))"
				+ " and s.M_AttributeSetInstance_ID = ANY (ARRAY (" + M_AttributeSetInstance_ID + " ))");
		System.out.println("isAvailableInternalUseQty sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				storage_qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		System.out.println("M_Product_ID:" + M_Product_ID + "M_AttributeSetInstance_ID:" + M_AttributeSetInstance_ID
				+ "intanalUseQty:" + intanalUseQty + "storage_qty:" + storage_qty);
		if (storage_qty.compareTo(Env.ZERO) < 0) {
			retMsg = "InternalUseQty in  InternalUse Location is Negative.Plz contact with System Admin.";
			return retMsg;
		}
		// intanalUseQty=Env.ONEHUNDRED; test
		if (intanalUseQty.compareTo(storage_qty) > 0) {
			retMsg = "Not enough InternalUseQty in  InternalUse Location as expected.\nPlz contact with System Admin.";
			return retMsg;
		}
		return retMsg;
	}
	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
//	public void set_TrxName (String trxName)
//	{
//		m_trxName = trxName;
//	}	//	setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
//	public String get_TrxName()
//	{
//		return m_trxName;
//	}	//	getTrx

	/**
	 * update_unprocedded_m_chickprod_unhatched
	 * 
	 * @date : 01 Jan 11
	 */
	public void update_unprocedded_m_chickprod_unhatched(int M_Production_ID) {
		String m_chickprod_unhatched_id_str = "";
		Iterator itr = m_chickprod_unhatchedIDList.iterator();
		while (itr.hasNext()) {
			m_chickprod_unhatched_id_str = m_chickprod_unhatched_id_str + itr.next() + ",";
		}
		if (!m_chickprod_unhatched_id_str.equals("") && m_chickprod_unhatched_id_str.endsWith(",")) {
			m_chickprod_unhatched_id_str = m_chickprod_unhatched_id_str.substring(0,
					m_chickprod_unhatched_id_str.length() - 1);
		}
		try {
			if (!m_chickprod_unhatched_id_str.equals("")) {
				String sql = "" + " UPDATE  " + " M_ChickProd_Unhatched  " + " SET" + " processed= 'Y'"
						+ " ,M_Production_ID=" + M_Production_ID // 05 Jan 11 update for report
						+ " WHERE " + "  m_chickprod_unhatched_id in (" + m_chickprod_unhatched_id_str + ")";
				System.out.println("update sql::::sql::" + sql);
				int updatecount = DB.executeUpdate(sql, get_TrxName()); //
			}
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	/**
	 * update_unprocedded_m_chickprod_unhatched
	 * 
	 * @date : 01 Jan 11
	 */
	public boolean update_unprocedded_m_chickprod_unhatched() {
		boolean isupdated = true;
		String m_chickprod_unhatched_id_str = "";
		Iterator itr = m_chickprod_unhatchedIDList.iterator();
		while (itr.hasNext()) {
			m_chickprod_unhatched_id_str = m_chickprod_unhatched_id_str + itr.next() + ",";
		}
		if (!m_chickprod_unhatched_id_str.equals("") && m_chickprod_unhatched_id_str.endsWith(",")) {
			m_chickprod_unhatched_id_str = m_chickprod_unhatched_id_str.substring(0,
					m_chickprod_unhatched_id_str.length() - 1);
		}
		try {
			if (!m_chickprod_unhatched_id_str.equals("")) {
				String sql = "" + " UPDATE  " + " T_ProductionData  " + " SET" + " isProcessed= 'Y' " + " " // 05 Jan 11
																											// update
																											// for
																											// report
						+ " WHERE " + "  T_ProductionData_ID in (" + m_chickprod_unhatched_id_str + ")";
				System.out.println("update sql::::sql::" + sql);
				int updatecount = DB.executeUpdate(sql, get_TrxName()); //

				if (updatecount <= 0) {
					isupdated = false;
				}
			}
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return isupdated;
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
	 * Method added by Shyamal on 13-101-5:it will call when org clientID and
	 * production saved client will mismatch
	 */
	private void updateClientID(String tablename, String tableID, int recordID, String trxName) {
		String sql = "update " + tablename + " set ad_client_id=" + AD_Client_ID + " where " + tableID + "=" + recordID
				+ "";
		DB.executeUpdate(sql, trxName);
	}

	// --------Ayesha
	private int createAttributeset(MProduct bproduct, MAttributeSet mAttributeSet1, int attributeOf_000_ID,
			Timestamp DateTrx) {

		MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(), attributeOf_000_ID,
				get_TrxName());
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
				M_AttributeSetInstance_ID, get_TrxName());
		boolean m_changed = false;

		String desc = flock;

		if (M_AttributeSetInstance_ID == 0 && mAttributeSet != null) {

			if (mAttributeSet.isGuaranteeDate()) {
				desc = desc + "_" + DateTrx.toString().substring(0, 11);

				MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0,
						get_TrxName());
				mAttributeSetInstance1.setDescription(desc);
				mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
				mAttributeSetInstance1.save();
				M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();

			} else {
				MAttribute[] attributes = mAttributeSet.getMAttributes(true);
				Vector v = asiList(mAttributeSet.getM_AttributeSet_ID(), attributeOf_000_ID, get_TrxName());
				// System.out.println("v:::"+v);
				// String desc2=(String)v.get(0);
				ArrayList vList = (ArrayList) v.get(1);
				desc = desc + "_" + (String) v.get(0);

				MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0,
						get_TrxName());
				mAttributeSetInstance1.setDescription(desc);
				mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
				mAttributeSetInstance1.save();
				M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();

				for (int z = 0; z < vList.size(); z++) {
					Vector v1 = (Vector) vList.get(z);
					String m_attribute_id_str = (String) v1.get(0);
					String isActive = (String) v1.get(1);
					String m_attributevalue_id = (String) v1.get(2);
					String value = (String) v1.get(3);
					if (value == null) {
						value = "";
					}
					if (value != null && value.equals("null")) {
						value = "";
					}
					String value_number = (String) v1.get(4);

					int M_Attribute_ID = Integer.parseInt(m_attribute_id_str);
					int mAttributeInstance_Id = 0;
					MAttributeInstance mAttributeInstance1 = new MAttributeInstance(Env.getCtx(), mAttributeInstance_Id,
							get_TrxName());
					mAttributeInstance1.setM_Attribute_ID(M_Attribute_ID);
					mAttributeInstance1.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
					BigDecimal valueNumber = Env.ZERO;
					boolean isSetValueNumber = false;
					if (z == 0) {
						int M_AttributeValue_ID = getM_attributevalue_id(M_Attribute_ID, value);
						if (M_AttributeValue_ID > 0) {
							mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
						}
					}
					if (MAttribute.ATTRIBUTEVALUETYPE_List.equals(attributes[z].getAttributeValueType())) {
						int M_AttributeValue_ID = getM_attributevalue_id(M_Attribute_ID, value);
						if (M_AttributeValue_ID > 0) {
							mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
						}
					}
					try {
						valueNumber = new BigDecimal(value);
						isSetValueNumber = true;
					} catch (Exception e) {
						isSetValueNumber = false;
						System.out.println("e::" + e.getMessage());
					}

					if (isSetValueNumber) {
						mAttributeInstance1.setValueNumber(valueNumber);
					}
					mAttributeInstance1.setValue(value);
					mAttributeInstance1.save();
					// System.out.println("m_attribute_id:::"+m_attribute_id_str+"isActive:"+isActive+"m_attributevalue_id:"+m_attributevalue_id+"value:"+value+"value_number:"+value_number);
				}
			}
		}
		/*
		 * if(mAttributeSet!=null) { Vector
		 * v=asiList(mAttributeSet.getM_AttributeSet_ID(),attributeOf_000_ID,null);
		 * //System.out.println("v:::"+v); String desc2=(String)v.get(0); ArrayList
		 * vList=(ArrayList)v.get(1);
		 * 
		 * MAttributeSetInstance mAttributeSetInstance1=new
		 * MAttributeSetInstance(Env.getCtx(),0,null);
		 * mAttributeSetInstance1.setDescription(desc2);
		 * mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
		 * mAttributeSetInstance1.save();
		 * M_AttributeSetInstance_ID=mAttributeSetInstance1.getM_AttributeSetInstance_ID
		 * (); }
		 */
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
				if (index != 0) {
					desc = desc + "_" + value;
				}
				index++;// desc=desc+"_"+value;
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
			// FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (m_product_planning.getPP_Product_BOM_ID() <= 0) {
			isCommit = false;
			info = " Product Planning BOM Formula Not Found For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			/// FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (m_product_planning.getAD_Workflow_ID() <= 0) {
			isCommit = false;
			info = " Product Planning Workflow Not Found For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			// FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		MWorkflow wf = new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(), get_TrxName());
		if (!wf.isValid()) {
			info = " Product Workflow Not Valid For <br>Product (" + product.getValue() + ") " + product.getName();
			// FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (m_product_planning.getPlanner_ID() <= 0) {
			isCommit = false;
			info = " Product Planning Planner Not Found For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			// FDialog.error(m_WindowNo, "Error", info);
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
			// FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (m_product_planning.getOrder_Policy() == null) {
			info = " Product Planning Order_Policy Not Fond For <br>Product (" + product.getValue() + ") "
					+ product.getName();
			isCommit = false;
			// FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (!m_product_planning.getOrder_Policy().equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity)) {
			info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product (" + product.getValue()
					+ ") " + product.getName();
			isCommit = false;
			// FDialog.error(m_WindowNo, "Error", info);
			return 0;
		}
		if (Order_Qty.compareTo(Env.ZERO) != 1) {
			info = " Product Planning OrderQty Should be Grater than Zero" + " For <br>Product (" + product.getValue()
					+ ") " + product.getName();
			isCommit = false;
			// FDialog.error(m_WindowNo, "Error", info);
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

	private ArrayList getBomProductFromProductVWindow(int prod_id) {

		ArrayList list = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select bom.m_productbom_id,p.value from M_Product_BOM bom join m_product p "
				+ " on(p.m_product_id= bom.m_productbom_id)" + " where bom.m_product_id= " + prod_id
				+ " and bom.isactive ='Y' " + " and bom.ad_client_id =" + AD_Client_ID
				/*
				 * +" and EXISTS (select * from PP_Product_BOMLine ln" +
				 * " join PP_Product_BOM b on(ln.PP_Product_BOM_ID= b.PP_Product_BOM_ID) " +
				 * " where ln.m_product_ID=bom.m_productbom_id  and b.m_product_ID = "
				 * +prod_id+") "
				 */
				+ " order by p.value";

		// System.out.println("eggProductQueryList sql" + sql);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				list.add(rs.getInt(1));

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return list;
	}

	// =====================add extra panel for packaging material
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
		xtaProdMainPanel.getChildren().clear();
		String title1 = "Packaging Materials";
		Caption title = new Caption(title1);
		xtaProdMainPanel.appendChild(title);
		xtaProdMainPanel.setWidth("70%");
		form.appendChild(xtaProdMainPanel);
		addButton.setLabel("Add Packaging Product");
		addButton.setStyle("color: green; font-weight:bold");
		addButton.addActionListener(this);
		//form.appendChild(addButton);
		// addButton.setStyle(" top:59%; ")
		xtaProdMainPanel.setStyle(" font-style:oblique;position:absolute; top:68%; height: 27%;overflow:auto;");

		// if (finalSelectedList.size() > 0) {
		xtaProdSubPanel.setStyle(" font-style:oblique;position:absolute;overflow:auto;");
		xtaProdSubPanel.appendChild(xtraproductLayout);
		xtaProdMainPanel.appendChild(xtaProdSubPanel);
		reloadproduct();

		// }
	}

	private void reloadproduct() {
		xtraproductRow = xtraproductRows.newRow();
		xtraproductRow.appendCellChild(addButton);
		
		xtraproductRow = xtraproductRows.newRow();
		xtraproductRow.setStyle("background-color:  #b3e5fc ;font-weight:bold");
		// xtraproductRow.appendCellChild( new Label("Bom Product"),2);
		xtraproductRow.appendCellChild(new Label("Product"), 2);
		xtraproductRow.appendCellChild(new Label("Availbale Qty(GStore)"), 1);
		xtraproductRow.appendCellChild(new Label("Consume Qty"), 1);

		for (int i = 0; i < packagingMaterialList.size(); i++) {

			Vector line = (Vector) packagingMaterialList.get(i);
			int main_product_ID = (Integer) line.get(0);
			MProduct Pproduct = new MProduct(Env.getCtx(), main_product_ID, null);
			WNumberEditor qtyField = (WNumberEditor) line.get(1);
			BigDecimal iqty = (BigDecimal) qtyField.getValue();
			int bom_ID = (Integer) line.get(2);
			
			if(bom_ID <=0) {
				continue;
			}
			MProduct product = new MProduct(Env.getCtx(), bom_ID, null);
			if( iqty == null ) {
				qtyField.setValue("0");
			}else if(iqty.compareTo(Env.ZERO) != 1) {
				qtyField.setValue("0");
			}			
			int G_StoreLoc_ID = getGStoreLoc(ad_warehouse_id);
			BigDecimal availableqty = getAvailableQty(AD_Org_ID, G_StoreLoc_ID, main_product_ID);

			xtraproductRow = xtraproductRows.newRow();
			xtraproductRow.setStyle("font-weight:bold");
			// xtraproductRow.appendCellChild(new
			// Label(product.getValue()+"_"+product.getName()),2);
			xtraproductRow.appendCellChild(new Label(Pproduct.getValue() + "_" + Pproduct.getName()), 2);
			xtraproductRow.appendCellChild(new Label("" + availableqty), 1);
			xtraproductRow.appendCellChild(qtyField.getComponent(), 1);
		}
	}
	// ===========================================

	private KeyNamePair[] getTypeOfEgg(String orgId) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = "select distinct type " + "from " + "(select    "
				+ "split_part(name,' ',1) || ' ' || split_part(name,' ',2) || ' ' || split_part(name,' ',3) as type "
				+ "from m_product  " + "where m_product_category_ID in  " + "	( select m_product_category_ID  "
				+ "	from m_product_category " + "	where m_product_category_parent_id =1000059 " + "	) "
				+ "and m_product_ID in " + " (SELECT  s.M_Product_ID" + " FROM M_StorageOnHand s"
				+ " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+
				// get data by organization and location
				" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + "" + " AND s.M_Locator_ID=" + M_Locator_ID + "" +
				// get filter by product category Bird
				" and s.M_Product_ID=ANY(array(" + " select m_product_id from m_product p" + " where "
				+ " p.m_product_category_id in (WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ("
				+ " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Egg' and ad_client_id="
				+ AD_Client_ID + "" + " UNION" + " SELECT pc.m_product_category_id, pc.m_product_category_parent_id"
				+ " FROM included_m_product_category pcr, m_product_category pc"
				+ " WHERE pc.m_product_category_parent_id = pcr.m_product_category_id)"
				+ " SELECT m_product_category_id" + " FROM included_m_product_category))::numeric[])" +

				" AND s.AD_Client_ID=" + AD_Client_ID + " "
				+ " AND  (s.QtyOnHand) > 0 and  s.M_AttributeSetInstance_ID>0"
				+ " group by s.M_Product_ID,p.Value,p.Name," + "s.M_Locator_ID,s.M_AttributeSetInstance_ID, "
				+ "asi.M_AttributeSet_ID,asi.description )" + "order by type " + ") main " + "order by type";// 17 June
																												// 09

		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "--Select--"));
		int cnt = 1;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				list.add(new KeyNamePair(cnt, rs.getString(1)));
				cnt++;
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {

			rs = null;
			pstmt = null;
		}
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);

		return retValue;
	} // getWareHouses

	private boolean checkUnprocessedata(int aD_Org_ID, int m_Locator_ID) {

		String sql = "select *  " + "	from T_ProductionData " + "	where description like 'ChickProduction%' "
				+ " and isActive='Y' and isProcessed='N'" + " and M_Locator_ID = " + m_Locator_ID;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				return true;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp" + e.getMessage());
		}
		return false;
	}
	
	private int getGStoreLoc(int ad_warehouse_id) {
		
		int loc_ID=0;
		
		String sql = "SELECT coalesce( m_Locator_ID ,0) "
				+ " FROM M_Locator loc"
				+ "  WHERE loc.M_WareHouse_ID =" + ad_warehouse_id
				 + "  AND loc.value like '%-GStore%' "
				+ " AND loc.AD_Client_ID=" + AD_Client_ID;
		
		
		System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				loc_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return loc_ID;		
	}

}
