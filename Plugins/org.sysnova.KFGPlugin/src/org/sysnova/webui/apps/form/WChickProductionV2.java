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
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
//import org.compiere.apps.ProcessCtl;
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
import org.sysnova.model.X_M_ChickProd_Unhatched;
import org.sysnova.model.X_T_Product_Issue;
import org.sysnova.model.X_T_ProductionData;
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
public class WChickProductionV2 extends ChickProduction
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
	private static CLogger log = CLogger.getCLogger(WChickProductionV2.class);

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
	private WTableDirEditor orgField;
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
	/** List of chick_A_Qty quantities */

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

	// int Male_Chick_ID = 0;
	// int Female_Chick_ID = 0;

	// BigDecimal m_chick_Male_Produce_Qty = Env.ZERO;
	// BigDecimal m_chick_Female_Produce_Qty = Env.ZERO;

//	ArrayList issueData_for_Female = new ArrayList();
//	ArrayList issueData_for_Male = new ArrayList();

	// ArrayList coProduct_for_Female = new ArrayList();
	// ArrayList coProduct_for_Male = new ArrayList();

//	int Male_Chick_Attr_ID = 0;
//	int Female_Chick_Attr_ID = 0;

//	HashMap issueProductData_for_Female = new HashMap();
//	HashMap issueProductData_for_Male = new HashMap();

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

	// ArrayList issueData_packagingProduct_F = new ArrayList();
	// ArrayList issueData_packagingProduct_M = new ArrayList();

	private Label typeLabel = new Label("Type");// 28 Dec 10
	private Listbox typeField = new Listbox();// 05 Nov 09

	String typeEgg = "";

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	private ArrayList m_tempIDList = new ArrayList();
	private ArrayList d_selectionList = new ArrayList();
	ArrayList listedProductList = new ArrayList();
	private ArrayList typeField_ID_List = new ArrayList();

	////////////////////////////////////////////////////////
	private HashMap producedMap = new HashMap();
	// private HashMap producedIssueMap = new HashMap();
	private HashMap issueCOProduct = new HashMap();
	private HashMap packageProductIssue = new HashMap();
	ArrayList coProductList = new ArrayList();

	int wip_product_ID = 0;
	ArrayList notfoundList = new ArrayList();

	private HashMap ProductionproducedMap = new HashMap();
	private HashMap issueMapList = new HashMap();
	private HashMap costMapList = new HashMap();

	private HashMap packagedMaterialList = new HashMap();

	private HashMap packagedMaterialInputList = new HashMap();

	private HashMap MFGproducedMap = new HashMap();

	private HashMap ProductionPackMap = new HashMap();
	private HashMap ProductionMap = new HashMap();

	boolean ismfg = false;
	private ArrayList notproducedListforAEgg = new ArrayList();

	// ====================================================
	private HashMap packagedConsumedlistinTrx = new HashMap();
	private HashMap packagedConsumedlistbyUser = new HashMap();
	// ====================================================

	/*
	 * by ayesha @15jul2023 MFG & Production both will be generated but packaged
	 * material exists only for Production Previously worked for Only MFG
	 */
	boolean allowCPackegedConsumedForProduction = false;
	boolean notconsumedPackegedConsumedForProduction = false;
	private ArrayList consumedPackagedKey = new ArrayList();
	// end

	public WChickProductionV2() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			confirmPanel.addButton("Void", "Delete16.png");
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
		orgLabel.setValue("Organization"); // 17 June 09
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

		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 3);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel.rightAlign(), 1);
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

		row1.appendCellChild(locatorLabel.rightAlign(), 1);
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

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");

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

		row1.appendCellChild(orgLabel.rightAlign(), 1);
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
		row1.appendCellChild(wareHouseLabel.rightAlign(), 1);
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
		row1.appendCellChild(locatorLabel.rightAlign(), 1);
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

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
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

		row1.appendCellChild(orgLabel.rightAlign(), 1);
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
		row1.appendCellChild(wareHouseLabel.rightAlign(), 1);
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
		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		// locatorField.setWidth("150px");
		ZKUpdateUtil.setWidth(locatorField, "100%");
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

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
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
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator" + "  " + "WHERE  M_Warehouse_ID=" + wareHouseId
				+ " and M_Locator_ID  in " + " ( select coalesce(M_Locator_ID ,0) from T_ProductionData "
				+ "	where description like 'ChickProduction' " + " and isActive='Y' and isProcessed='N' ) "
				+ " AND value like '%-Hatcher%'" + " ORDER BY Value"; // 17 June 09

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

		// issueProductData_for_Female.clear();
		// issueProductData_for_Male.clear();

		packagingMaterialList.clear();
		packagingProduct.clear();
		MFGproducedMap.clear();

		m_tempIDList.clear();
		d_selectionList.clear();
		listedProductList.clear();
		packagedMaterialInputList.clear();

		packagedConsumedlistinTrx.clear();
		packagedConsumedlistbyUser.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		// confirmPanel.setStyle("height:30px; width:12.5%;position:absolute;
		// right:10.5%;top:93%; overflow:auto");
		confirmPanel.setStyle("boder: normal;position:absolute; top:92%;left: 80%; overflow:auto");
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

		productList = this.gettempData(AD_Org_ID, M_Locator_ID);
		// this.getProductList(AD_Org_ID, M_Locator_ID);
		if (productList != null && productList.size() > 0) {
			// productColRow = productRows.newRow();
			// productColRow.setStyle(
			// "background-color: #b3e5fc ;color:#800000;
			// font-weight:bold;height:20px;border-bottom:none");
			productColRow1 = productRows1.newRow();
			productColRow1.setStyle("background-color: #555 ;color:white; font-weight:bold;border-bottom:none");

			Label t = new Label("Select");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 1);

			t = new Label("SetterDate");
			// productColRow1.appendCellChild(t, 2);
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
			t.setStyle("font-weight: bold;color:white");
			// productColRow1.appendCellChild(t, 3);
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

			t = new Label("Delete");
			t.setStyle("font-weight: bold;color:white");
			productColRow1.appendCellChild(t, 2);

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
				// addProductLine(productLine);
				Timestamp movementDate = (Timestamp) productLine.get(6);
				String movementDate_str = "" + movementDate;
				String movementDate1 = movementDate_str.substring(0, 10);

				Label datelabel1 = new Label("Hatcher Date: " + movementDate1);
				datelabel1.setStyle("font-weight: bold;color:Blue");
				if (lastDate.before(movementDate)) {
					productRow = productRows.newRow();
					productRow.appendCellChild(datelabel1, 6);
					productRow.setStyle("background-color: #f0f7f4 ;font-weight: bold; border:1%");
					lastDate = movementDate;
				}
				addDisplay(productLine);

				// 11 Oct 09
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);
				if (m_AvlQty.signum() > -1) {
					total_AvlQty = total_AvlQty.add(m_AvlQty);
				}
			}

			enableEntryField();

			// ==============issue product
			getissueproduct(temp_ID);
			addXtraProductPanel();

			// =====================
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
					t = new Label(prodVal + "=" + qty1.setScale(0) + "");
					t.setStyle("color:blue;font-size:10pt");
					summaryRow.appendChild(t);
				}
			}
			productListPanel.appendChild(summaryLayout);

			log.fine("#" + productList.size());
		}
	} // addBOMLines

	private void enableEntryField() {

		for (int i = 0; i < m_selectionList.size(); i++) {

			boolean selected = isSelectionSelected(m_selectionList.get(i));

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
					if (type.contains("6000A") || type.contains("8000A") || (product.getM_Product_Category().getName().equals("LayerCChick"))) {

						if (selected) {
							m_chick_Male_A.setEnabled(selected);
						} else {
							m_chick_Male_A.setValue("0");
							m_chick_Male_A.setEnabled(selected);
						}

					}
					// if (product.getName().contains("Male BP")) {
					if (type.contains("6000BP") || type.contains("8000BP")) {

						if (selected) {
							m_chick_Male_BP.setEnabled(selected);
						} else {
							m_chick_Male_BP.setValue("0");
							m_chick_Male_BP.setEnabled(selected);
						}

					}
					// if (product.getName().contains("A COM")) {
					if (type.contains("3000A") || type.contains("0000A")) {

						if (selected) {
							m_chick_A_COM.setEnabled(selected);
						} else {
							m_chick_A_COM.setValue("0");
							m_chick_A_COM.setEnabled(selected);
						}
					}
					// if (product.getName().contains("BP COM")) {
					if (type.contains("3000BP") || type.contains("0000BP")) {

						if (selected) {
							m_chick_BP_COM.setEnabled(selected);
						} else {
							m_chick_BP_COM.setValue("0");
							m_chick_BP_COM.setEnabled(selected);
						}
					}
					// if (product.getName().contains("B COM")) {
					if (type.endsWith("3000B") || type.endsWith("0000B")) {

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
					if (type.contains("5000A") // || (type.contains("0000A"))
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
					if ((type.contains("3000BP")) || type.contains("0000BP")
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
				// ==============================
				if (product.getM_Product_Category().getName().equals("LayerCChick") && type.endsWith("5000B")) {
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
				if (product.getM_Product_Category().getName().equals("LayerCChick") && type.endsWith("6000B")) {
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

				// ============================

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

			} else {
				chick_C_Qty.setValue("0");
				egg_Unhatched_Qty.setValue("0");
				// egg_Brust_Qty.setValue("0");

				chick_C_Qty.setEnabled(selected);
				egg_Unhatched_Qty.setEnabled(selected);
				// egg_Brust_Qty.setEnabled(selected);

			}
		}

	}

	private void getissueproduct(String temp_ID) {
		packagingMaterialList.clear();
		packagingProduct.clear();
		packagedMaterialInputList.clear();
		ArrayList data = new ArrayList();

		String sql = " select m_product_ID , qty, bom_Product_ID" + ",t_product_Issue_ID, t_productiondata_ID " + " "
				+ " from t_product_Issue" + " where isactive ='Y' " + " and t_productiondata_ID in ( " + temp_ID + ")";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector ln = new Vector();
				ln.add(rs.getInt(1));
				WNumberEditor qtyField = new WNumberEditor("qty", false, false, true, DisplayType.Quantity, "");
				;
				// qtyField.addValueChangeListener(this);
				qtyField.setValue(rs.getBigDecimal(2));
				ln.add(qtyField);
				ln.add(rs.getInt(3));
				ln.add(rs.getInt(4)); // t_product_Issue_ID
				ln.add(rs.getInt(5)); // t_productiondata_ID

				int bom_ID = rs.getInt(3);

				packagingMaterialList.add(ln);
				packagingProduct.add(rs.getInt(1));

				/*
				 * if(packagedMaterialInputList.containsKey(bom_ID)) {
				 * 
				 * data = (ArrayList) packagedMaterialInputList.get(bom_ID); data.add(ln);
				 * packagedMaterialInputList.put(bom_ID, data); } else { data.add(ln);
				 * packagedMaterialInputList.put(bom_ID, data); }
				 */

				/*
				 * if(packagedMaterialInputList.containsKey(rs.getInt(3))) {
				 * 
				 * data = (ArrayList) packagedMaterialInputList.get(rs.getInt(3)); data.add(ln);
				 * packagedMaterialInputList.put(rs.getInt(3), data); } else { data.add(ln);
				 * packagedMaterialInputList.put(rs.getInt(3), data); }
				 */
			}
			// rs.close();
			// pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

	}

	public ArrayList getProductList(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		/// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" + " s.M_Product_ID,p.Value,p.Name," + // 1,2,3
				" s.M_Locator_ID, " + // 4
				" sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable," + // 2 19 Nov 09
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" + // 6,7,8
				" ,split_part(asi.description,'_',3)" + // 9
				" FROM M_StorageOnHand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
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
				+ " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID,s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"
				+ ///////////// my adddd
				"");

		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(8)); // 2-attrib from //=================line2[attrib set from]
				// line.add(rs.getString(5)); // 3-Qty available
				// //================line3[available qty]
				line.add(rs.getBigDecimal(5).setScale(0).toString()); // 3-Qty available
																		// //================line3[available qty]
				line.add(rs.getString(6)); // =================line4[attrib set from id]
				line.add(rs.getString(9)); // =================line5[Egg Grade]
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

		System.out.println("data::" + data);
		return data;
	}

	/**
	 * Add ProductLine to this. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine) {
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
		eggGrade = (String) productLine.get(5);
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		MAttributeSet mAttributeSet = product.getAttributeSet();
		// VPAttribute1 productAttribute=null;
		if (mAttributeSet != null) {
			mAttributeInstance = new MAttributeInstance(ctx, 0, get_TrxName());
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		}

		if (product == null)
			return;

		addDisplay(product, attributesetInstanceFrom, attributesetInstanceFromId, availableQty, mAttributeInstance,
				eggGrade);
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
			String availableQty, MAttributeInstance mAttributeInstance, String eggGrade) {
		productRow = productRows.newRow();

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

		String movDate = "";
		Timestamp nextMovDate = null;

		if (!hasDateMap1) {
			dateMap1 = new HashMap();
			dateMap1 = getmovementInfoForSowingSetterDate();
			hasDateMap1 = true;
		} else {
			// System.out.println("addDisplay-------ELSE-------hasDateMap1:"+hasDateMap1);
		}

		String key = M_Product_ID + "-" + attributesetInstanceFromId;
		if (dateMap1.containsKey(key)) {
			Vector v = (Vector) dateMap1.get(key);
			if (v != null && v.size() > 0) {
				movDate = (String) v.get(0);
				nextMovDate = (Timestamp) v.get(1);
			} else {
				movDate = "---";
			}
		} else {
			// System.out.println("not contains----------------");
		}
		String tooltiptext = "";
		if (movDate == null || movDate.equals("")) {
			Timestamp now = new Timestamp(System.currentTimeMillis());
			movDate = "----";
			tooltiptext = "";
		} else {
			tooltiptext = "this product was moved from setter to hatcher on this date.";
		}
		Label datelabel = new Label(movDate);
		datelabel.setTooltiptext(tooltiptext);
		productRow.appendCellChild(datelabel, 2);

		// add product Name
		Label label = new Label(productName);
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);
		// add attrib from
		Label labelAttributesetInstanceFrom = new Label(attributesetInstanceFrom);
		labelAttributesetInstanceFrom.setTooltiptext("" + attributesetInstanceFromId);
		productRow.appendCellChild(labelAttributesetInstanceFrom, 3);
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
					if (typeEgg.equals("--Select--")) {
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
					BigDecimal TotalBurstQty = Env.ZERO;
					BigDecimal internalUseQty = Env.ZERO; // 27 Dec 10
					// 11 Oct 09
					/*
					 * BigDecimal Total_chick_A_Qty=Env.ZERO; BigDecimal Total_chick_B_Qty=Env.ZERO;
					 * BigDecimal Total_chick_BP_Qty=Env.ZERO;
					 * 
					 */

					BigDecimal TotalBQty = Env.ZERO;
					BigDecimal percentCQty = Env.ZERO;
					BigDecimal percentUnhatchedQty = Env.ZERO;

					BigDecimal Total_m_chick_Female_A_Qty = Env.ZERO;
					BigDecimal Total_m_chick_Female_BP_Qty = Env.ZERO;
					BigDecimal Total_m_chick_A_COM_Qty = Env.ZERO;
					BigDecimal Total_m_chick_BP_COM_Qty = Env.ZERO;
					BigDecimal Total_m_chick_B_COM_Qty = Env.ZERO;
					BigDecimal Total_m_chick_Male_A_Qty = Env.ZERO;
					BigDecimal Total_m_chick_Male_BP_Qty = Env.ZERO;

					BigDecimal Total_chick_C_Qty = Env.ZERO;

					BigDecimal Total_m_chick_Female_B_Qty = Env.ZERO;
					BigDecimal Total_m_chick_Male_B_Qty = Env.ZERO;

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

					producedMap.clear();
					issueCOProduct.clear();
					ProductionproducedMap.clear();
					issueMapList.clear();
					costMapList.clear();

					packagedConsumedlistinTrx.clear();
					packagedConsumedlistbyUser.clear();

					int produced_product_ID = 0;
					BigDecimal producedQty = Env.ZERO;

					// validations
					String key = "";
					notfoundList.clear();
					notproducedListforAEgg.clear();

					BigDecimal TotalAQty = Env.ZERO;

					boolean isAtLeastOneSelected = false;
					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {

							coProductList.clear();
							produced_product_ID = 0;
							producedQty = Env.ZERO;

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
									m_attributesetInsFromId, get_TrxName());
							String mAttributeSetInstanceFromDesc = mAttributeSetInstanceFrom.getDescription();

							givenProductionList_msg = givenProductionList_msg + "" + "<tr>"
									+ "<td colspan=2 BGCOLOR='#87AFC7'><font size=1>Product:" + productName
									+ "</font></td>" + "<td colspan=2 BGCOLOR='#FFFF00'><font size=1>Attrib:"
									+ mAttributeSetInstanceFromDesc + "</font></td>"
									+ "<td colspan=2 BGCOLOR='#4E9258'><font size=1>EggQty:" + m_AvlQty + "</font></td>"
									+ "</tr>";

							// =====================producedProduct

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
											"Female-A Qty must be greater than or equl Zero for " + product1.getValue()
													+ "[" + mAttributeSetInstanceFromDesc + "]");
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
											"Female-BP Qty must be greater than or equl Zero for " + product1.getValue()
													+ "[" + mAttributeSetInstanceFromDesc + "]");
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
											"Male-A Qty must be greater than or equl Zero for " + product1.getValue()
													+ "[" + mAttributeSetInstanceFromDesc + "]");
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
											"Male-BP Qty must be greater than or equl Zero for " + product1.getValue()
													+ "[" + mAttributeSetInstanceFromDesc + "]");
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
								m_chick_A_COM_Qty = new BigDecimal(((Textbox) m_chick_A_COM_QtyList.get(i)).getValue());
								if (!isIntegerValue(m_chick_A_COM_Qty)) {
									FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Female-A-Com Qty.");
									isEntered = false;
									return;
								}
								if (m_chick_A_COM_Qty.compareTo(Env.ZERO) < 0) {
									FDialog.error(m_WindowNo, form, "Error",
											"Female-A-Com Qty must be greater than or equl Zero for "
													+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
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
													+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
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

							try {
								m_chick_B_COM_Qty = new BigDecimal(((Textbox) m_chick_B_COM_QtyList.get(i)).getValue());
								if (!isIntegerValue(m_chick_B_COM_Qty)) {
									FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Female_B Qty.");
									isEntered = false;
									return;
								}
								if (m_chick_B_COM_Qty.compareTo(Env.ZERO) < 0) {
									FDialog.error(m_WindowNo, form, "Error",
											"Female_B Qty must be greater than or equl Zero for " + product1.getValue()
													+ "[" + mAttributeSetInstanceFromDesc + "]");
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

							// ===========female and male B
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
											"Female-B Qty must be greater than or equl Zero for " + product1.getValue()
													+ "[" + mAttributeSetInstanceFromDesc + "]");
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
											"Male-B Qty must be greater than or equl Zero for " + product1.getValue()
													+ "[" + mAttributeSetInstanceFromDesc + "]");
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

							TotalBQty = Env.ZERO;
							percentCQty = Env.ZERO;
							percentUnhatchedQty = Env.ZERO;

							TotalBQty = TotalBQty.add(m_chick_Female_B_Qty).add(m_chick_B_COM_Qty)
									.add(m_chick_BP_COM_Qty).add(m_chick_Male_B_Qty).add(m_chick_Female_BP_Qty)
									.add(m_chick_Male_BP_Qty);

							TotalAQty = Env.ZERO;
							TotalAQty = TotalAQty.add(m_chick_A_COM_Qty).add(m_chick_B_COM_Qty).add(m_chick_Male_A_Qty);

							// ============================pick produced
							produced_product_ID = getBomProduct(M_Product_ID1);
							MProduct mproduct = null;
							if (produced_product_ID > 1) {

								MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
								MAcctSchema as = acctschemas[0];
								mproduct = new MProduct(Env.getCtx(), produced_product_ID, get_TrxName());

								System.out.println();

								if (mproduct.get_ID() > 1) {
									String costingMethod = mproduct.getCostingMethod(as);
									if (costingMethod == null) {

										FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
												+ mproduct.getValue() + "-" + mproduct.getName());
										isEntered = false;
										return;
									}
									if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

										FDialog.error(m_WindowNo, form, "Error",
												"COSTINGMETHOD_StandardCosting Mandatory For Product: "
														+ mproduct.getValue() + "-" + mproduct.getName());
										isEntered = false;
										return;
									}
									int M_AttributeSet_ID = mproduct.getM_AttributeSet_ID();
									if (M_AttributeSet_ID < 1) {

										FDialog.error(m_WindowNo, form, "Error",
												"M_AttributeSet_ID setup Not Found For Product: " + mproduct.getValue()
														+ "-" + mproduct.getName()
														+ " <br> Please contact with IT dept.");
										isEntered = false;
										return;
									}
									if (mproduct != null && mproduct.get_ID() > 1 && mproduct.isItem()) {
										BigDecimal cost = getCurrentcost(mproduct, null);
										if (cost.signum() != 1) {

											FDialog.error(m_WindowNo, form, "Error",
													"Product Standard Cost (Cost Element=Material) Not found. Product: "
															+ mproduct.getValue() + "-" + mproduct.getName());
											isEntered = false;
											return;
										}
									}
								}
								// Rifat End
							}

							if (mproduct != null) {

								producedQty = Env.ZERO;

								// ============
								String value = mproduct.getValue();

								if (value.contains("5000A") && m_chick_Female_A_Qty.signum() > 0) {
									producedQty = producedQty.add(m_chick_Female_A_Qty);
								}
								if ((value.contains("6000A") || value.contains("8000A")) && m_chick_Male_A_Qty.signum() > 0) {
									producedQty = producedQty.add(m_chick_Male_A_Qty);
								}
								if (value.contains("0000A") && m_chick_A_COM_Qty.signum() > 0) {
									producedQty = producedQty.add(m_chick_A_COM_Qty);
								}

							}
							// end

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
							givenProductionList_msg = givenProductionList_msg + "" + "<tr>" + "<td><font size=-2>"
									+ m_chick_Female_A_Qty + "</font></td>" + "<td><font size=-2>"
									+ m_chick_Female_BP_Qty + "</font></td>" + "<td><font size=-2>"
									+ m_chick_Female_B_Qty + "</font></td>" + "<td><font size=-2>" + m_chick_Male_A_Qty
									+ "</font></td>" + "<td><font size=-2>" + m_chick_Male_BP_Qty + "</font></td>"
									+ "<td><font size=-2>" + m_chick_Male_B_Qty + "</font></td>" + "<td><font size=-2>"
									+ m_chick_A_COM_Qty + "</font></td>" + "<td><font size=-2>" + m_chick_BP_COM_Qty
									+ "</font></td>" + "<td><font size=-2>" + m_chick_B_COM_Qty + "</font></td>"
									+ "<td><font size=-2>" + chick_C_Qty + "</font></td>" + "<td><font size=-2>"
									+ egg_Unhatched_Qty + "</font></td>"
									// + "<td><font size=-2>"+ egg_Burst_Qty + "</font></td>"
									+ "</tr>" + "";

							TotalUnhatchedQty = TotalUnhatchedQty.add(egg_Unhatched_Qty);

							TotalQty = TotalQty.add(chick_C_Qty);
							LineChickQty = TotalQty;// 03 Jan 11
							TotalQty = TotalQty.add(egg_Unhatched_Qty);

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

							TotalQty = TotalQty.add(m_chick_Male_B_Qty);
							TotalQty = TotalQty.add(m_chick_Female_B_Qty);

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
										"(chick A qty +chick A com qty+ chick B qty + chick BP qty +chick C qty +Egg Unhatched qty   ) must be equal to EggQty .["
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

							// ==========================================================

							if (produced_product_ID <= 0) {
								FDialog.error(m_WindowNo, form, "Error", "Produced Product Not found for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}

							if (producedQty.compareTo(Env.ZERO) != 1) {

								/*
								 * if (!productName.contains("B")) {
								 * 
								 * if (producedMap.containsKey(key)) {
								 * 
								 * ArrayList savedata = (ArrayList) producedMap.get(key);
								 * 
								 * Vector producedline = (Vector) savedata.get(0); BigDecimal pQty =
								 * (BigDecimal) producedline.get(1);
								 * 
								 * if (pQty.compareTo(Env.ZERO) != 1) { FDialog.error(m_WindowNo, form, "Error",
								 * "Produced Qty Not found for " + product1.getValue() + "[" +
								 * mAttributeSetInstanceFromDesc + "]"); isEntered = false;// 29 July 09 return;
								 * }
								 * 
								 * } else { FDialog.error(m_WindowNo, form, "Error",
								 * "Produced Qty Not found for " + product1.getValue() + "[" +
								 * mAttributeSetInstanceFromDesc + "]"); isEntered = false;// 29 July 09 return;
								 * } }
								 */

							} else {
								MProduct product = MProduct.get(Env.getCtx(), produced_product_ID);
								int S_Resource_ID = 0;

								if (S_Resource_ID == 0) {

									int cntResource = get_S_Resource_IDcnt(produced_product_ID);
									if (cntResource > 1) {
										info = "Multiple Resource found For <br>Product (" + product.getValue() + ") "
												+ product.getName() + ". Product Planning Not Found";
										FDialog.error(m_WindowNo, "Error", info);
										isEntered = false;// 29 July 09
										return;

									} else {
										S_Resource_ID = get_S_Resource_ID(produced_product_ID);
									}
								}

								MPPProductPlanning m_product_planning = null;
								m_product_planning = MPPProductPlanning.find(Env.getCtx(), 0, 0, S_Resource_ID,
										product.getM_Product_ID(), trxName);

								if (m_product_planning == null) {
									info = "MRP Error while Checking For <br>Product (" + product.getValue() + ") "
											+ product.getName() + ". Product Planning Not Found";
									FDialog.error(m_WindowNo, "Error", info);
									isEntered = false;// 29 July 09
									return;
								}
								if (m_product_planning.getPP_Product_BOM_ID() <= 0) {
									info = " Product Planning BOM Formula Not Found For <br>Product ("
											+ product.getValue() + ") " + product.getName();
									FDialog.error(m_WindowNo, "Error", info);
									isEntered = false;// 29 July 09
									return;
								}
								if (m_product_planning.getAD_Workflow_ID() <= 0) {
									info = " Product Planning Workflow Not Found For <br>Product (" + product.getValue()
											+ ") " + product.getName();
									FDialog.error(m_WindowNo, "Error", info);
									isEntered = false;// 29 July 09
									return;

								}
								MWorkflow wf = new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(),
										get_TrxName());
								if (!wf.isValid()) {
									info = " Product Workflow Not Valid For <br>Product (" + product.getValue() + ") "
											+ product.getName();
									FDialog.error(m_WindowNo, "Error", info);
									isEntered = false;// 29 July 09
									return;
								}
								if (m_product_planning.getPlanner_ID() <= 0) {
									info = " Product Planning Planner Not Found For <br>Product (" + product.getValue()
											+ ") " + product.getName();
									FDialog.error(m_WindowNo, "Error", info);
									isEntered = false;// 29 July 09
									return;
								}

								if (m_product_planning.getS_Resource_ID() <= 0) {
									info = " Product Planning getS_Resource_ID Not Found For <br>Product ("
											+ product.getValue() + ") " + product.getName();

									FDialog.error(m_WindowNo, "Error", info);
									isEntered = false;// 29 July 09
									return;
								}
								if (m_product_planning.getOrder_Policy() == null) {
									info = " Product Planning Order_Policy Not Fond For <br>Product ("
											+ product.getValue() + ") " + product.getName();

									FDialog.error(m_WindowNo, "Error", info);
									isEntered = false;// 29 July 09
									return;
								}
								if (!m_product_planning.getOrder_Policy()
										.equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity)) {
									info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product ("
											+ product.getValue() + ") " + product.getName();
									FDialog.error(m_WindowNo, "Error", info);
									isEntered = false;// 29 July 09
									return;
								}
								if (producedQty.compareTo(Env.ZERO) != 1) {
									info = " Product Planning OrderQty Should be Grater than Zero"
											+ " For <br>Product (" + product.getValue() + ") " + product.getName();
									FDialog.error(m_WindowNo, "Error", info);
									isEntered = false;// 29 July 09
									return;
								}

							}

							// ===update
							MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
									m_attributesetInsFromId, get_TrxName());
							int count = 0;
							String flock = "";
							String age = "";
							if (mAttributeSetInstance.getDescription() != null
									&& !mAttributeSetInstance.getDescription().isEmpty()) {
								StringTokenizer st = new StringTokenizer(mAttributeSetInstance.getDescription(), "_");
								while (st.hasMoreTokens()) {
									if (count == 0) {
										flock = st.nextToken();
										count++;
										break;
									}
								}
							}
							key = M_Product_ID1 + "_" + flock;

							BigDecimal totalCAndUnHatchedQty = Env.ZERO;

							Vector issueline = new Vector();
							issueline.add(M_Product_ID1);
							issueline.add(TotalQty);
							issueline.add(m_attributesetInsFromId);

							// ===========================C and Unhatched
							// 1. female B, 2. B com, 3. BP com, 4.male b, 5. female bp, 6.male bp,
							// 8. a com, 9. 3000B com, 11. 6000A male a
							// 11.remQty

							BigDecimal enteredQty = Env.ZERO;
							if (productName.contains("B")) {

								BigDecimal remQty = Env.ZERO;
								totalCAndUnHatchedQty = chick_C_Qty.add(egg_Unhatched_Qty);
								BigDecimal usedQty = Env.ZERO;
								/*
								 * //check if last by next product boolean islast = false; if(i+1 <
								 * m_productList.size() ) {
								 * 
								 * int nextM_Product_ID1 = ((Integer) m_productList.get(i+1)).intValue();
								 * if(nextM_Product_ID1 != M_Product_ID1 &&
								 * (chick_C_Qty.add(egg_Unhatched_Qty)).remainder(new
								 * BigDecimal(2)).compareTo(Env.ZERO) ==1 ) {
								 * System.out.println((chick_C_Qty.add(egg_Unhatched_Qty)).remainder(new
								 * BigDecimal(2))); islast = true; }
								 * 
								 * }
								 */

								// =====C && egg_Unhatched_Qty
								if (m_chick_Female_B_Qty.compareTo(Env.ZERO) == 1
								// && totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1
								) {
									enteredQty = Env.ZERO;
									if (totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1) {
										enteredQty = ((totalCAndUnHatchedQty.divide(TotalBQty, 10,
												BigDecimal.ROUND_DOWN)).multiply(m_chick_Female_B_Qty))
												.setScale(0, BigDecimal.ROUND_DOWN);
										// issueline.add(enteredQty);

										usedQty = usedQty.add(enteredQty);
									}
									enteredQty = enteredQty.add(m_chick_Female_B_Qty);
									issueline.add(enteredQty);

								} else {
									enteredQty = Env.ZERO;
									// enteredQty=enteredQty.add(m_chick_Female_B_Qty);
									issueline.add(enteredQty);
								}
								if (m_chick_B_COM_Qty.compareTo(Env.ZERO) == 1) {
									// && totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1 ) {
									enteredQty = Env.ZERO;
									if (totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1) {
										enteredQty = ((totalCAndUnHatchedQty.divide(TotalBQty, 10,
												BigDecimal.ROUND_DOWN)).multiply(m_chick_B_COM_Qty))
												.setScale(0, BigDecimal.ROUND_DOWN);
										// issueline.add(enteredQty);
										usedQty = usedQty.add(enteredQty);
									}
									enteredQty = enteredQty.add(m_chick_B_COM_Qty);
									issueline.add(enteredQty);

								} else {
									enteredQty = Env.ZERO;
									// enteredQty=enteredQty.add(m_chick_B_COM_Qty);
									issueline.add(enteredQty);
								}
								if (m_chick_BP_COM_Qty.compareTo(Env.ZERO) == 1) {
									// &&
									// totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1 ) {
									enteredQty = Env.ZERO;
									if (totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1) {
										enteredQty = ((totalCAndUnHatchedQty.divide(TotalBQty, 10,
												BigDecimal.ROUND_DOWN)).multiply(m_chick_BP_COM_Qty))
												.setScale(0, BigDecimal.ROUND_DOWN);
										// issueline.add(enteredQty);
										usedQty = usedQty.add(enteredQty);

									}
									enteredQty = enteredQty.add(m_chick_BP_COM_Qty);
									issueline.add(enteredQty);
								} else {
									enteredQty = Env.ZERO;
									// enteredQty=enteredQty.add(m_chick_BP_COM_Qty);
									issueline.add(enteredQty);
								}
								if (m_chick_Male_B_Qty.compareTo(Env.ZERO) == 1) {
									// && totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1 ) {
									enteredQty = Env.ZERO;
									if (totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1) {
										enteredQty = ((totalCAndUnHatchedQty.divide(TotalBQty, 10,
												BigDecimal.ROUND_DOWN)).multiply(m_chick_Male_B_Qty))
												.setScale(0, BigDecimal.ROUND_DOWN);
										// issueline.add(enteredQty);
										usedQty = usedQty.add(enteredQty);
									}
									enteredQty = enteredQty.add(m_chick_Male_B_Qty);
									issueline.add(enteredQty);

								} else {
									enteredQty = Env.ZERO;
									// enteredQty=enteredQty.add(m_chick_Male_B_Qty);
									issueline.add(enteredQty);
								}
								if (m_chick_Female_BP_Qty.compareTo(Env.ZERO) == 1) {
									// && totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1 ) {
									enteredQty = Env.ZERO;
									if (totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1) {
										enteredQty = ((totalCAndUnHatchedQty.divide(TotalBQty, 10,
												BigDecimal.ROUND_DOWN)).multiply(m_chick_Female_BP_Qty))
												.setScale(0, BigDecimal.ROUND_DOWN);
										// issueline.add(enteredQty);
										usedQty = usedQty.add(enteredQty);
									}
									enteredQty = enteredQty.add(m_chick_Female_BP_Qty);
									issueline.add(enteredQty);

								} else {
									enteredQty = Env.ZERO;
									// enteredQty=enteredQty.add(m_chick_Female_BP_Qty);
									issueline.add(enteredQty);
								}
								if (m_chick_Male_BP_Qty.compareTo(Env.ZERO) == 1) {
									// && totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1 ) {
									enteredQty = Env.ZERO;
									if (totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1) {
										enteredQty = ((totalCAndUnHatchedQty.divide(TotalBQty, 10,
												BigDecimal.ROUND_DOWN)).multiply(m_chick_Male_BP_Qty))
												.setScale(0, BigDecimal.ROUND_DOWN);
										// issueline.add(enteredQty);
										usedQty = usedQty.add(enteredQty);
									}
									enteredQty = enteredQty.add(m_chick_Male_BP_Qty);
									issueline.add(enteredQty);
								} else {
									enteredQty = Env.ZERO;
									// enteredQty=enteredQty.add(m_chick_Male_BP_Qty);
									issueline.add(enteredQty);
								}
								issueline.add(Env.ZERO); // 7
								issueline.add(Env.ZERO); // 8
								issueline.add(Env.ZERO); // 9
								remQty = totalCAndUnHatchedQty.subtract(usedQty);
								if (remQty.compareTo(Env.ZERO) == 1) {
									issueline.add(remQty); // 10
								} else {
									issueline.add(Env.ZERO); // 10
								}
							}
							// =================================for A not produced
							if (productName.contains("A")) {
								/*
								 * 3000A //=== acom 3000B // bcom 0000B // bcom 6000A //male a
								 */

								issueline.add(Env.ZERO); // 0
								issueline.add(Env.ZERO); // 1
								issueline.add(Env.ZERO); // 2
								issueline.add(Env.ZERO); // 3
								issueline.add(Env.ZERO); // 4
								issueline.add(Env.ZERO); // 5

								BigDecimal remQty = Env.ZERO;
								totalCAndUnHatchedQty = chick_C_Qty.add(egg_Unhatched_Qty);
								BigDecimal usedQty = Env.ZERO;

								if (m_chick_A_COM_Qty.compareTo(Env.ZERO) == 1) {

									enteredQty = Env.ZERO;
									if (totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1) {
										enteredQty = ((totalCAndUnHatchedQty.divide(TotalAQty, 10,
												BigDecimal.ROUND_DOWN)).multiply(m_chick_A_COM_Qty))
												.setScale(0, BigDecimal.ROUND_DOWN);
										// issueline.add(enteredQty);
										usedQty = usedQty.add(enteredQty);
									}
									enteredQty = enteredQty.add(m_chick_A_COM_Qty);
									issueline.add(enteredQty);
								} else {
									enteredQty = Env.ZERO;
									// enteredQty=enteredQty.add(m_chick_Male_BP_Qty);
									issueline.add(enteredQty);
								}
								if (m_chick_B_COM_Qty.compareTo(Env.ZERO) == 1) {

									enteredQty = Env.ZERO;
									if (totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1) {
										enteredQty = ((totalCAndUnHatchedQty.divide(TotalAQty, 10,
												BigDecimal.ROUND_DOWN)).multiply(m_chick_B_COM_Qty))
												.setScale(0, BigDecimal.ROUND_DOWN);
										// issueline.add(enteredQty);
										usedQty = usedQty.add(enteredQty);
									}
									enteredQty = enteredQty.add(m_chick_B_COM_Qty);
									issueline.add(enteredQty);
								} else {
									enteredQty = Env.ZERO;
									// enteredQty=enteredQty.add(m_chick_Male_BP_Qty);
									issueline.add(enteredQty);
								}
								if (m_chick_Male_A_Qty.compareTo(Env.ZERO) == 1) {

									enteredQty = Env.ZERO;
									if (totalCAndUnHatchedQty.compareTo(Env.ZERO) == 1) {
										enteredQty = ((totalCAndUnHatchedQty.divide(TotalAQty, 10,
												BigDecimal.ROUND_DOWN)).multiply(m_chick_Male_A_Qty))
												.setScale(0, BigDecimal.ROUND_DOWN);
										// issueline.add(enteredQty);
										usedQty = usedQty.add(enteredQty);
									}
									enteredQty = enteredQty.add(m_chick_Male_A_Qty);
									issueline.add(enteredQty);
								} else {
									enteredQty = Env.ZERO;
									// enteredQty=enteredQty.add(m_chick_Male_BP_Qty);
									issueline.add(enteredQty);
								}
								remQty = totalCAndUnHatchedQty.subtract(usedQty);
								if (remQty.compareTo(Env.ZERO) == 1) {
									issueline.add(remQty); // 10
								} else {
									issueline.add(Env.ZERO); // 10
								}

							}

							if (producedMap.containsKey(key)) {

								ArrayList savedata = (ArrayList) producedMap.get(key);

								Vector producedline = (Vector) savedata.get(0);
								BigDecimal pQty = (BigDecimal) producedline.get(1);

								BigDecimal newPQty = pQty.add(producedQty);
								producedline.set(1, newPQty);
								savedata.set(0, producedline);

								// ======================

								savedata.add(issueline);
								producedMap.put(key, savedata);

							}
							// =======================insert
							else {
								ArrayList savedata = new ArrayList();

								Vector producedline = new Vector();
								if (productName.contains("B")) {
									producedline.add(0);

									String productAvalue = productName.substring(0, 6) + "A";
									int productA_ID = getProductIDbyVal(productAvalue);
									String nkey = productA_ID + "_" + flock + "_" + M_Product_ID1;
									if (!notfoundList.contains(nkey)) {
										notfoundList.add(nkey);
									}
								} else {
									producedline.add(produced_product_ID);
								}
								producedline.add(producedQty);
								producedline.add(m_attributesetInsFromId);

								// ===============================
								savedata.add(producedline);
								savedata.add(issueline);

								/*
								 * // ==================packaging product for (int k = 0; k <
								 * packagingMaterialList.size(); k++) { Vector line = (Vector)
								 * packagingMaterialList.get(k); int main_product_ID = (Integer) line.get(0);
								 * WNumberEditor qtyField = (WNumberEditor) line.get(1); BigDecimal issueQty =
								 * (BigDecimal) qtyField.getValue(); MProduct product = new
								 * MProduct(Env.getCtx(), main_product_ID, null); int bom_product_ID = (Integer)
								 * line.get(2);
								 * 
								 * AD_Client_ID = Env.getAD_Client_ID(Env.getCtx()); MAcctSchema[] acctschemas =
								 * MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID); MAcctSchema as =
								 * acctschemas[0]; if (product.get_ID() > 1) { String costingMethod =
								 * product.getCostingMethod(as); if (costingMethod == null) {
								 * 
								 * FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: " +
								 * product.getValue() + "-" + product.getName()); isEntered = false;// 29 July
								 * 09 return; } if
								 * (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
								 * 
								 * FDialog.error(m_WindowNo, form, "Error",
								 * "COSTINGMETHOD_StandardCosting Mandatory For Product: " + product.getValue()
								 * + "-" + product.getName()); isEntered = false;// 29 July 09 return; } int
								 * M_AttributeSet_ID = product.getM_AttributeSet_ID(); if (M_AttributeSet_ID <
								 * 1) {
								 * 
								 * FDialog.error(m_WindowNo, form, "Error",
								 * "M_AttributeSet_ID setup Not Found For Product: " + product.getValue() + "-"
								 * + product.getName() + " <br> Please contact with IT dept."); isEntered =
								 * false;// 29 July 09 return; } if (product != null && product.get_ID() > 1 &&
								 * product.isItem()) { BigDecimal cost = getCurrentcost(product, null); if
								 * (cost.signum() != 1) {
								 * 
								 * FDialog.error(m_WindowNo, form, "Error",
								 * "Product Standard Cost (Cost Element=Material) Not found. Product: " +
								 * product.getValue() + "-" + product.getName()); isEntered = false;// 29 July
								 * 09 return; } } } // Rifat End
								 * 
								 * if (produced_product_ID == bom_product_ID) {
								 * 
								 * issueline = new Vector(); issueline.add(main_product_ID);
								 * issueline.add(issueQty); // issueline.add(m_attributesetInsFromId);
								 * savedata.add(issueline); } }
								 */
								/// ==================end
								producedMap.put(key, savedata);
							}
							// }

							System.out.println("key: " + key);
							// ==============CO Product========================================
							coProductList.clear();
							coProductList = getCo_product(produced_product_ID);

							for (int j = 0; j < coProductList.size(); j++) {
								Vector line = (Vector) coProductList.get(j);
								int co_product_ID = Integer.valueOf(line.get(0) + "").intValue();
								MProduct product = new MProduct(Env.getCtx(), co_product_ID, null);

								MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
								MAcctSchema as = acctschemas[0];
								if (product.get_ID() > 1) {
									String costingMethod = product.getCostingMethod(as);
									if (costingMethod == null) {

										FDialog.error(m_WindowNo, form, "Error", " No Costing Method For Product: "
												+ product.getValue() + "-" + product.getName());
										isEntered = false;// 29 July 09
										return;
									}
									if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

										FDialog.error(m_WindowNo, form, "Error",
												"COSTINGMETHOD_StandardCosting Mandatory For Product: "
														+ product.getValue() + "-" + product.getName());
										isEntered = false;// 29 July 09
										return;
									}
									int M_AttributeSet_ID = product.getM_AttributeSet_ID();
									if (M_AttributeSet_ID < 1) {

										FDialog.error(m_WindowNo, form, "Error",
												"M_AttributeSet_ID setup Not Found For Product: " + product.getValue()
														+ "-" + product.getName()
														+ " <br> Please contact with IT dept.");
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
								// Rifat End

								BigDecimal COProducedQty = Env.ZERO;

								String value = line.get(1) + "";// line.get(1)+"";

								if (value.contains("3000A") && m_chick_A_COM_Qty.signum() > 0) {
									COProducedQty = COProducedQty.add(m_chick_A_COM_Qty);
								}
								if (value.endsWith("3000B") && m_chick_B_COM_Qty.signum() > 0) {

									COProducedQty = COProducedQty.add(m_chick_B_COM_Qty);
								}
								if (value.contains("3000BP") && m_chick_BP_COM_Qty.signum() > 0) {

									COProducedQty = COProducedQty.add(m_chick_BP_COM_Qty);
								}
								if ((value.contains("6000BP") || value.contains("8000BP")) && m_chick_Male_BP_Qty.signum() > 0) {

									COProducedQty = COProducedQty.add(m_chick_Male_BP_Qty);
								}
								if (value.contains("5000BP") && m_chick_Female_BP_Qty.signum() > 0) {
									COProducedQty = COProducedQty.add(m_chick_Female_BP_Qty);
								}
								if (value.contains("0000BP") && m_chick_BP_COM_Qty.signum() > 0) {
									COProducedQty = COProducedQty.add(m_chick_BP_COM_Qty);
								}
								if (value.endsWith("0000B") && m_chick_B_COM_Qty.signum() > 0
								// && !value.contains("0000BP")
								) {
									COProducedQty = COProducedQty.add(m_chick_B_COM_Qty);
								}
								if ((value.contains("6000A") || value.contains("8000A")) && m_chick_Male_A_Qty.signum() > 0
										&& product.getM_Product_Category().getName().equals("LayerCChick")) {
									COProducedQty = COProducedQty.add(m_chick_Male_A_Qty);
								}
								if (value.endsWith("6000B") && m_chick_Male_B_Qty.signum() > 0
										&& product.getM_Product_Category().getName().equals("LayerCChick")) {
									COProducedQty = COProducedQty.add(m_chick_Male_B_Qty);
								}
								if (value.endsWith("5000B") && m_chick_Female_B_Qty.signum() > 0
										&& product.getM_Product_Category().getName().equals("LayerCChick")) {
									COProducedQty = COProducedQty.add(m_chick_Female_B_Qty);
								}

								/*
								 * if (COProducedQty.compareTo(Env.ZERO) <= 0) continue;
								 */
								System.out.println("key: " + key + " ; CoQty : " + COProducedQty);

								// =update
								boolean isfound = false;

								System.out.println("key: " + key);

								if (issueCOProduct.containsKey(key)) {
									ArrayList saveDataList = (ArrayList) issueCOProduct.get(key);

									for (int l = 0; l < saveDataList.size(); l++) {
										Vector issueLine = (Vector) saveDataList.get(l);
										int cop_ID = (Integer) issueLine.get(0);

										if (co_product_ID == cop_ID) {
											BigDecimal prevQty = (BigDecimal) issueLine.get(1);
											BigDecimal newQty = prevQty.add(COProducedQty);
											issueLine.set(1, newQty);
											saveDataList.set(l, issueLine);
											issueCOProduct.put(key, saveDataList);
											isfound = true;

											break;
										}
									}

									if (!isfound) {

										Vector issueLine = new Vector();
										issueLine.add(co_product_ID);
										issueLine.add(COProducedQty);
										issueLine.add(m_attributesetInsFromId);
										saveDataList.add(issueLine);

										issueCOProduct.put(key, saveDataList);

									}
								}
								// -------insert
								else {

									ArrayList saveDataList = new ArrayList();

									Vector issueLine = new Vector();
									issueLine.add(co_product_ID);
									issueLine.add(COProducedQty);
									issueLine.add(m_attributesetInsFromId);
									saveDataList.add(issueLine);

									issueCOProduct.put(key, saveDataList);

								}
							}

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

							// ======================pick cost

							// end

						}

					}
					// String lkey="1018349_GP127";
					// System.out.println("getdata: "+issueCOProduct.get(lkey));

					// if no row selected
					if (!isAtLeastOneSelected) {
						FDialog.error(m_WindowNo, form, "Error",
								"No record has been selected.Please click on Cancel to exit.");
						isEntered = false;// 29 July 09
						return;
					}

					if (producedMap.size() <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Produced Entry Not found");
						isEntered = false;// 29 July 09
						return;
					}

					/*
					 * // checking for B MergeBProduct(); //==============create issue list
					 * issueMapList.clear(); createIssueList(); //===================== packagedList
					 * packagedMaterialList.clear(); calculatePackagedMaterialList();
					 */

					// ================================================
					System.out.println("================producedMap==========================================");
					System.out.println(producedMap);
					System.out.println("================ProductionproducedMap================================");
					System.out.println(ProductionproducedMap);
					System.out.println("=================issueMapList========================================");
					System.out.println(issueMapList);
					System.out.println("=================packagedList========================================");
					System.out.println(packagedMaterialList);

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
							// + "<td><font size=-2>Total Burst</font></td>"
							+ "</tr>";
					givenProductionList_msg = givenProductionList_msg + "" + "<tr>" + "<td><font size=-2>"
							+ Total_m_chick_Female_A_Qty + "</font></td>" + "<td><font size=-2>"
							+ Total_m_chick_Female_BP_Qty + "</font></td>" + "<td><font size=-2>"
							+ Total_m_chick_Female_B_Qty + "</font></td>" + "<td><font size=-2>"
							+ Total_m_chick_Male_A_Qty + "</font></td>" + "<td><font size=-2>"
							+ Total_m_chick_Male_BP_Qty + "</font></td>" + "<td><font size=-2>"
							+ Total_m_chick_Male_B_Qty + "</font></td>" + "<td><font size=-2>" + Total_m_chick_A_COM_Qty
							+ "</font></td>" + "<td><font size=-2>" + Total_m_chick_BP_COM_Qty + "</font></td>"
							+ "<td><font size=-2>" + Total_m_chick_B_COM_Qty + "</font></td>" + "<td><font size=-2>"
							+ Total_chick_C_Qty + "</font></td>" + "<td><font size=-2>" + TotalUnhatchedQty
							+ "</font></td>"
							// + "<td><font size=-2>" + TotalBurstQty + "</font></td>"
							+ "</tr>" + "";
					BigDecimal Total_chick = Env.ZERO;
					BigDecimal Total_wastage_egg = Env.ZERO;
					BigDecimal Total_egg = Env.ZERO;

					Total_chick = Total_chick.add(Total_m_chick_Female_BP_Qty).add(Total_m_chick_Male_A_Qty)
							.add(Total_m_chick_Female_A_Qty).add(Total_m_chick_Male_BP_Qty).add(Total_m_chick_A_COM_Qty)
							.add(Total_m_chick_BP_COM_Qty).add(Total_m_chick_B_COM_Qty).add(m_chick_Male_B_Qty)
							.add(m_chick_Female_B_Qty);

					// Total_chick=Total_chick.add(Total_chick_B_Qty);
					//// Total_chick=Total_chick.add(Total_chick_BP_Qty);
					// Total_chick=Total_chick.add(LineChickQty);
					Total_wastage_egg = Total_wastage_egg.add(TotalUnhatchedQty);
					Total_wastage_egg = Total_wastage_egg.add(TotalBurstQty).add(Total_chick_C_Qty);
					Total_egg = Total_egg.add(Total_chick);
					Total_egg = Total_egg.add(Total_wastage_egg);

					givenProductionList_msg = givenProductionList_msg + "" + "<tr>"
							+ "<td colspan=2><font size=-1>Hatched:<b>" + Total_chick + "</b></font></td>"
							+ "<td colspan=2><font size=-1>Scrap:<b>" + Total_wastage_egg + "</b></font></td>"
							+ "<td colspan=2><font size=-1>EggUsed:<b>" + Total_egg + "</b></font></td>" + "</tr>" + "";
					givenProductionList_msg = "<table border='1'>" + givenProductionList_msg + "</table>";
					givenProductionList_msg = givenProductionList_msg + "<table>";

					// checkingEntry();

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

					wip_product_ID = getProductID("Work in Progress"); // wip product
					if (wip_product_ID <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Work in Progress Product not found");
						isEntered = false;// 29 July 09
						return;
					}
					///// checking done
					// ======================================
					System.out.println(
							"=================packagedConsumedlistbyUser========================================");
					System.out.println(packagedConsumedlistbyUser);
					// ==================================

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
										// FDialog.info(m_WindowNo, form, info);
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
				if (m_selectionList != null && m_selectionList.size() > 0) {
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

	private void Void() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "SELECT s.T_productiondata_ID  FROM T_productiondata s" + " WHERE s.AD_Org_ID=" + AD_Org_ID + ""
				+ " AND s.M_Locator_ID=" + M_Locator_ID + "" + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " and s.description like 'ChickProduction' " + " and s.isprocessed ='N' " + " "
				+ " AND  (s.Qty) > 0 and  s.M_AttributeSetInstance_ID>0" ///////////// my
				+ " ";

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				DB.executeUpdateEx("DELETE T_Product_issue WHERE t_productiondata_ID=" + rs.getInt(1), null);
				X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), rs.getInt(1), null);
				X_T_ProductionData Productionpre = new X_T_ProductionData(Env.getCtx(),
						Integer.valueOf(Production.getReference() + "").intValue(), null);
				Productionpre.setUsageQuantity(Env.ZERO);
				Productionpre.save();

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

	private void checkingEntry() {
		// checking for B
		MergeBProduct();
		// ==============create issue list
		issueMapList.clear();
		createIssueList();
		// ===================== packagedList
		packagedMaterialList.clear();
		calculatePackagedMaterialList();

		if (!ismfg) {
			calculatePackagedMaterialListForProduction();
		}

		if (ismfg && packagedMaterialList.size() <= 0) {
			calculatePackagedMaterialListForProduction();
		}

		ArrayList finalIssueList = new ArrayList();
		ArrayList finalCOIssueList = new ArrayList();
		ArrayList finalpackagedIssueList = new ArrayList();
		Set entries = producedMap.entrySet();
		Iterator it = entries.iterator();
		int p = 0;
		int produced_product_ID = 0;
		int G_StoreLoc_ID = getGStoreLoc(ad_warehouse_id);

		while (it.hasNext() && isCommit) {
			Entry entry = (Entry) it.next();

			String key = "" + entry.getKey();
			ArrayList savedata = (ArrayList) entry.getValue();
			// totalCost = Env.ZERO;
			Vector producedline = (Vector) savedata.get(0);
			produced_product_ID = (Integer) producedline.get(0);
			BigDecimal pQty = (BigDecimal) producedline.get(1);
			int M_AttributeSetInstance_ID_Old = Integer.valueOf(producedline.get(2) + "").intValue();

			if (produced_product_ID <= 0)
				continue;

			if (pQty.compareTo(Env.ZERO) != 1)
				continue;

			// ===========create MFG
			MProduct MO_Product = new MProduct(Env.getCtx(), produced_product_ID, get_TrxName());
			System.out.print("\nKey: " + key + " ; Produced Product :" + MO_Product.getValue() + "P Qty: " + pQty);
			System.out.print("\ncount:" + p);
			p = p + 1;

			if (isCommit) {

				finalIssueList.clear();
				finalCOIssueList.clear();
				finalpackagedIssueList.clear();
				// ============= issue

				if (issueMapList.containsKey(key)) {
					finalIssueList = (ArrayList) issueMapList.get(key);
				}

				// ============ list co product for Issue
				finalCOIssueList.clear();
				if (issueCOProduct.containsKey(key)) {
					ArrayList saveDataList = (ArrayList) issueCOProduct.get(key);

					for (int l = 0; l < saveDataList.size(); l++) {
						Vector issueLine = (Vector) saveDataList.get(l);
						int cop_ID = (Integer) issueLine.get(0);
						BigDecimal coQty = (BigDecimal) issueLine.get(1);
						M_AttributeSetInstance_ID_Old = Integer.valueOf(issueLine.get(2) + "").intValue();
						MProduct iproduct1 = new MProduct(Env.getCtx(), cop_ID, null);

						if (coQty.compareTo(Env.ZERO) <= 0)
							continue;

						Vector<Object> line = new Vector();
						line.add(cop_ID);
						line.add(coQty.negate());
						// line.add(attributesetinstanceid);
						finalCOIssueList.add(line);

						System.out.print("\nKey: " + key + " ; CO_Produced Product :" + iproduct1.getValue()
								+ " ; CO_Produced Qty :" + coQty.abs());
						// System.out.print();
					}
				}
				// ===============cost
				// ===============packaged materials

				if (packagedMaterialList.containsKey(key)) {
					finalpackagedIssueList = (ArrayList) packagedMaterialList.get(key);
					System.out.println("\npackagedMaterials: " + finalpackagedIssueList);

				}
			}
		}

		if (ProductionproducedMap.size() > 0 && isCommit) {

			MProduction mp = null;

			Set entries3 = ProductionproducedMap.entrySet();
			Iterator it3 = entries3.iterator();

			int Line = 0;

			while (it3.hasNext() && isCommit) {
				Entry entry = (Entry) it3.next();
				String mainkey = "" + entry.getKey();

				// String key = "" + entry.getKey();

				String[] slnt = mainkey.split("_");
				String flocknt = "";
				int product_ID = 0;
				if (slnt.length > 2) {
					product_ID = Integer.valueOf(slnt[2]);
					flocknt = slnt[1];
				} else {
					product_ID = Integer.valueOf(slnt[0]);
					flocknt = slnt[1];
				}

				String key = product_ID + "_" + flocknt;
				MProduct Product = new MProduct(Env.getCtx(), product_ID, get_TrxName());
				System.out.println(Product.getValue() + "_" + Product.getName());

				ArrayList savedata = (ArrayList) entry.getValue();
				Vector producedline = (Vector) savedata.get(0);
				BigDecimal pQty = (BigDecimal) producedline.get(1);
				int M_AttributeSetInstance_ID_Old = Integer.valueOf(producedline.get(2) + "").intValue();
				// produced_product_ID = b_product_ID;
				// MProduct MO_Product = new MProduct(Env.getCtx(), produced_product_ID,
				// get_TrxName());
				// int MO_AttributeSetInstanceID = createAttributeset(MO_Product,
				// MO_Product.getAttributeSet(),
				// M_AttributeSetInstance_ID_Old, DateTrx);

				m_qty = pQty;
				// ==================plan and line for produced
				BigDecimal totalQty = Env.ZERO;
				// ====co product,,,, for B will be produced
				boolean iscostsaved = false;
				boolean ispackagedsaved = false;

				if (issueCOProduct.containsKey(key) && isCommit) {
					ArrayList saveDataList = (ArrayList) issueCOProduct.get(key);

					for (int l = 0; l < saveDataList.size() && isCommit; l++) {
						Vector issueLine = (Vector) saveDataList.get(l);
						int cop_ID = (Integer) issueLine.get(0);
						BigDecimal coQty = (BigDecimal) issueLine.get(1);
						M_AttributeSetInstance_ID_Old = Integer.valueOf(issueLine.get(2) + "").intValue();
						MProduct iproduct1 = new MProduct(Env.getCtx(), cop_ID, null);

						if (coQty.compareTo(Env.ZERO) == 1) {

							System.out.println("produced product: " + iproduct1.getValue() + "_" + iproduct1.getName()
									+ "" + ", Produced: " + coQty + " flock: " + flocknt);
							BigDecimal issueQty = Env.ZERO;

							// ===================================
							if (producedMap.containsKey(key)) {
								// ArrayList
								finalIssueList = (ArrayList) producedMap.get(key);
								String value = iproduct1.getValue();
								// extract issue list

								// for (int j = 1; j < finalIssueList.size() && isCommit; j++) {
								for (int j = 1; j < finalIssueList.size() && isCommit; j++) {

									producedline = (Vector) savedata.get(j);

									issueQty = Env.ZERO;
									BigDecimal enteredQty = Env.ZERO;
									int issueM_AttributeSetInstance_ID_Old = Integer.valueOf(producedline.get(2) + "")
											.intValue();
									int issue_product_ID = Integer.valueOf(producedline.get(0) + "").intValue();
									MProduct pr = new MProduct(Env.getCtx(), issue_product_ID, null);

									// if(issueM_AttributeSetInstance_ID_Old == M_AttributeSetInstance_ID_Old) {
									if (value.endsWith("3000B")) {

										enteredQty = (BigDecimal) producedline.get(4);// m_chick_B_COM_Qty
										issueQty = issueQty.add(enteredQty);
									}
									if (value.contains("3000BP")) {

										enteredQty = (BigDecimal) producedline.get(5); // m_chick_BP_COM_Qty
										issueQty = issueQty.add(enteredQty);
									}
									if (value.contains("6000BP") || value.contains("8000BP")) {

										enteredQty = (BigDecimal) producedline.get(8); // m_chick_Male_BP_Qty
										issueQty = issueQty.add(enteredQty);
									}
									if (value.contains("5000BP")) {
										enteredQty = (BigDecimal) producedline.get(7); // m_chick_Female_BP_Qty
										issueQty = issueQty.add(enteredQty);
									}
									if (value.contains("0000BP")) {
										enteredQty = (BigDecimal) producedline.get(5); // m_chick_BP_COM_Qty
										issueQty = issueQty.add(enteredQty);
									}
									if (value.endsWith("0000B")) {
										enteredQty = (BigDecimal) producedline.get(4);// m_chick_B_COM_Qty
										issueQty = issueQty.add(enteredQty);
									}
									if (value.endsWith("6000B")
											&& iproduct1.getM_Product_Category().getName().equals("LayerCChick")) {
										enteredQty = (BigDecimal) producedline.get(6);// m_chick_Male_B_Qty
										issueQty = issueQty.add(enteredQty);
									}
									if (value.endsWith("5000B")
											&& iproduct1.getM_Product_Category().getName().equals("LayerCChick")) {
										enteredQty = (BigDecimal) producedline.get(3);// m_chick_Female_B_Qty
										issueQty = issueQty.add(enteredQty);
									}

									if (Product.getValue().contains("A")) {
										if (value.contains("3000A")) {
											enteredQty = (BigDecimal) producedline.get(9);// acom
											issueQty = issueQty.add(enteredQty);
										}
										if (value.endsWith("3000B") || value.endsWith("0000B")) {
											enteredQty = (BigDecimal) producedline.get(10);// b com
											issueQty = issueQty.add(enteredQty);
										}
										if (value.endsWith("6000A") || value.endsWith("8000A")) {
											enteredQty = (BigDecimal) producedline.get(11);// male a
											issueQty = issueQty.add(enteredQty);
										}
									}
									// System.out.println(producedline.size() );
									if (producedline.size() > 12) {
										// if( producedline.size() > 12 && !isusedrem ) {
										// enteredQty = (BigDecimal)producedline.get(9);// remQty 12
										enteredQty = (BigDecimal) producedline.get(12);// remQty 12
										if (enteredQty.compareTo(Env.ZERO) == 1) {
											issueQty = issueQty.add(enteredQty);
											producedline.set(12, Env.ZERO);
											savedata.set(j, producedline);
										}
									}
									if (issueQty.compareTo(Env.ZERO) == 1 && isCommit) {
										MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(),
												issueM_AttributeSetInstance_ID_Old, get_TrxName());
										System.out.println("Product: " + pr.getValue() + "; " + " IssueAttr: "
												+ issueM_AttributeSetInstance_ID_Old + ";" + attr.getDescription());
										System.out.println("IssueQty: " + issueQty);
										System.out.println(issueQty);
										totalQty = totalQty.add(issueQty);
									}

									// }
								}
							}
							// =============issue consume line
						}
					}
				}
				// ==================================
				// System.out.println(Product.getValue()+"_"+Product.getName());
				// System.out.println(totalQty);
				// ==============================
			}

		}

	}

	private void MergeBProduct() {
		boolean isfound = false;
		String saveKeyifnotfound = "";
		for (int i = 0; i < notfoundList.size(); i++) {
			isfound = false;
			saveKeyifnotfound = "";

			String keynotfound = "" + notfoundList.get(i);

			String[] slnt = keynotfound.split("_");
			int a_product_ID = Integer.valueOf(slnt[0]);
			String flocknt = slnt[1];
			int b_product_ID = Integer.valueOf(slnt[2]);

			// System.out.println("ikey: "+keynotfound);
			// System.out.println("bkey: "+b_product_ID + "_" + flocknt);

			Set entries = producedMap.entrySet();
			Iterator it = entries.iterator();
			while (it.hasNext()) {
				Entry entry = (Entry) it.next();

				String keyp = "" + entry.getKey();
				String[] sl = keyp.split("_");
				int p_product_ID = Integer.valueOf(sl[0]);
				String flock = sl[1];

				ArrayList savedata = (ArrayList) entry.getValue();
				Vector producedline = (Vector) savedata.get(0);
				BigDecimal pQty = (BigDecimal) producedline.get(1);

				if (pQty.compareTo(Env.ZERO) != 1)
					continue;

				if (a_product_ID == p_product_ID && flock.equals(flocknt)) {

					// ==============getB entry of pQty, issue
					BigDecimal nQty = Env.ZERO;
					ArrayList bsavedata = (ArrayList) producedMap.get(b_product_ID + "_" + flocknt);
					if (bsavedata.size() > 0) {
						Vector bproducedline = (Vector) bsavedata.get(0);
						BigDecimal bpQty = (BigDecimal) bproducedline.get(1);
						nQty = bpQty.add(pQty);
						producedline.set(1, nQty);
						savedata.set(0, producedline);

						for (int j = 1; j < bsavedata.size(); j++) {
							savedata.add(bsavedata.get(j));
						}
					}
					// System.out.println("pkey: "+keyp);
					// System.out.println("bkey: "+b_product_ID + "_" + flocknt);
					// =coproduct
					if (issueCOProduct.containsKey(b_product_ID + "_" + flocknt) && issueCOProduct.containsKey(keyp)) {
						ArrayList bsaveDataList = (ArrayList) issueCOProduct.get(b_product_ID + "_" + flocknt);
						ArrayList saveDataList = (ArrayList) issueCOProduct.get(keyp);

						saveDataList.addAll(bsaveDataList);
						issueCOProduct.put(keyp, saveDataList);
					}
					// ======================

					// =======================
					producedMap.put(keyp, savedata);
					isfound = true;
					break;
				}

			}
			if (isfound == false) {
				ArrayList savedata = (ArrayList) producedMap.get(b_product_ID + "_" + flocknt);
				ProductionproducedMap.put(keynotfound, savedata);
			}
		}
	}

	private void createIssueList() {
		issueMapList.clear();
		costMapList.clear();
		ismfg = false;
		Set entries = producedMap.entrySet();
		Iterator it = entries.iterator();
		int p = 0;
		int produced_product_ID = 0;

		MFGproducedMap.clear();
		ProductionMap.clear();

		while (it.hasNext() && isCommit) {
			Entry entry = (Entry) it.next();
			ArrayList finalIssueList = new ArrayList();
			System.out.print("count:" + p);
			p = p + 1;
			String key1 = "" + entry.getKey();
			ArrayList savedata = (ArrayList) entry.getValue();
			Vector producedline = (Vector) savedata.get(0);
			produced_product_ID = (Integer) producedline.get(0);
			BigDecimal pQty = (BigDecimal) producedline.get(1);
			int M_AttributeSetInstance_ID_Old = Integer.valueOf(producedline.get(2) + "").intValue();
			BigDecimal totalCost = Env.ZERO;
			finalIssueList.clear();
			// ============= issue
			for (int j = 1; j < savedata.size(); j++) {

				producedline = (Vector) savedata.get(j);
				int issue_prod_ID = Integer.valueOf(producedline.get(0) + "").intValue();
				BigDecimal issueQty = (BigDecimal) producedline.get(1);

				Vector<Object> line = new Vector();
				line.add(issue_prod_ID);

				if (producedline.size() > 2) {
					M_AttributeSetInstance_ID_Old = Integer.valueOf(producedline.get(2) + "").intValue();

					line.add(issueQty);
					line.add(M_AttributeSetInstance_ID_Old);
				} else {
					line.add(issueQty);
				}
				BigDecimal findCostFromUnhatchTable = findCostFromUnhatchTable(M_Locator_ID, issue_prod_ID,
						M_AttributeSetInstance_ID_Old);
				totalCost = totalCost.add(findCostFromUnhatchTable);
				finalIssueList.add(line);
			}
			issueMapList.put(key1, finalIssueList);
			costMapList.put(key1, totalCost);

			// ==================create map for pacakeged materials
			if (produced_product_ID > 0) {

				if (MFGproducedMap.containsKey(produced_product_ID)) {
					ArrayList data = (ArrayList) MFGproducedMap.get(produced_product_ID);
					data.add(key1);
					MFGproducedMap.put(produced_product_ID, data);

				} else {
					ArrayList data = new ArrayList();
					data.add(key1);
					MFGproducedMap.put(produced_product_ID, data);
				}
				if (pQty.compareTo(Env.ZERO) == 1) {
					ismfg = true;
				} else {
					ProductionproducedMap.put(key1, savedata);

					// ========= 20 jan 2024 (packaged not found for only production)
					String[] sl = key1.split("_");
					int p_product_ID = Integer.valueOf(sl[0]);
					int b_produced_product_ID = getBomProductID(p_product_ID);
					if (ProductionMap.containsKey(b_produced_product_ID)) {
						ArrayList data = (ArrayList) ProductionMap.get(b_produced_product_ID);
						data.add(key1);
						ProductionMap.put(b_produced_product_ID, data);

					} else {
						ArrayList data = new ArrayList();
						data.add(key1);
						ProductionMap.put(b_produced_product_ID, data);
					}
				}

			} else {
				String[] sl = key1.split("_");
				int p_product_ID = Integer.valueOf(sl[0]);
				int b_produced_product_ID = getBomProductID(p_product_ID);
				if (ProductionMap.containsKey(b_produced_product_ID)) {
					ArrayList data = (ArrayList) ProductionMap.get(b_produced_product_ID);
					data.add(key1);
					ProductionMap.put(b_produced_product_ID, data);

				} else {
					ArrayList data = new ArrayList();
					data.add(key1);
					ProductionMap.put(b_produced_product_ID, data);
				}
			}
			// =========================
		}

	}

	private void calculatePackagedMaterialList() {

		packagedMaterialList.clear();
		System.out.println(packagedMaterialInputList);

		HashMap MFGCount = new HashMap();

		ArrayList producedListwithCnt = new ArrayList();

		Set entries = MFGproducedMap.entrySet();
		Iterator it = entries.iterator();
		int p = 0;
		int produced_product_ID = 0;

		//// 02May2024 === if mfg --> pick production consumed packaging material
		String altKey_for_production_packaging_material_fromMFG = "";
		// end

		// Vector countlist =
		while (it.hasNext() && isCommit) {
			Entry entry = (Entry) it.next();
			produced_product_ID = (Integer) entry.getKey();
			ArrayList finalIssueList = (ArrayList) MFGproducedMap.get(produced_product_ID);

			BigDecimal size = new BigDecimal(finalIssueList.size());

			if (packagedMaterialInputList.containsKey(produced_product_ID)) {

				ArrayList pacakgedlist = (ArrayList) packagedMaterialInputList.get(produced_product_ID);

				BigDecimal remQty = Env.ZERO;

				for (int k = 0; k < pacakgedlist.size(); k++) {
					Vector line = (Vector) pacakgedlist.get(k);
					int main_product_ID = (Integer) line.get(0);
					WNumberEditor qtyField = (WNumberEditor) line.get(1);
					BigDecimal issueQty = (BigDecimal) qtyField.getValue();
					MProduct product = new MProduct(Env.getCtx(), main_product_ID, null);
					int bom_product_ID = (Integer) line.get(2);

					if (issueQty.compareTo(Env.ZERO) == 1) {

						remQty = issueQty;

						for (int l = 0; l < finalIssueList.size(); l++) {
							String key = "" + finalIssueList.get(l);
							Vector ilist = new Vector();

							if (l + 1 == finalIssueList.size()) {
								ilist.add(main_product_ID);
								// WNumberEditor ifiled = new WNumberEditor();
								// ifiled.setValue(remQty);
								ilist.add(remQty);
								// ilist.add(bom_product_ID);
								// System.out.print(" issue Qty " + remQty);
							} else {

								ilist.add(main_product_ID);
								// WNumberEditor ifiled = new WNumberEditor();
								// ifiled.setValue(issueQty.divide(size, 0, BigDecimal.ROUND_HALF_UP));
								ilist.add(issueQty.divide(size, 0, BigDecimal.ROUND_HALF_UP));
								// ilist.add(bom_product_ID);
								remQty = remQty.subtract(issueQty.divide(size, 0, BigDecimal.ROUND_HALF_UP));
								// System.out.print(" issue Qty " + issueQty.divide(size, 0,
								// BigDecimal.ROUND_HALF_UP)+"\n ");
							}

							// =================================
							if (packagedMaterialList.containsKey(key)) {

								ArrayList sdata = (ArrayList) packagedMaterialList.get(key);
								sdata.add(ilist);
								packagedMaterialList.put(key, sdata);

							} else {
								ArrayList sdata = new ArrayList();
								sdata.add(ilist);
								packagedMaterialList.put(key, sdata);

								// 02May2024 === if mfg --> pick production consumed packaging material
								if (altKey_for_production_packaging_material_fromMFG.isEmpty()) {
									altKey_for_production_packaging_material_fromMFG = key;
								}
								// end
							}

							if (remQty.compareTo(Env.ZERO) <= 0) {
								break;
							}
							// =======================================
						}
					}
				}
			}
			// System.out.print("------------count:" + p);
			p = p + 1;
			// System.out.print(" produced product :" + produced_product_ID+"\n ");
			// System.out.print(" produced product consume list :" +
			// packagedMaterialList+"\n ");

		}

		// 02May2024 === if mfg --> pick production consumed packaging material
		if (ismfg) {
			// find which product is missing (production--> produced product)
			Set entries2 = packagedMaterialInputList.entrySet();
			Iterator it2 = entries2.iterator();
			int production_produced_product_ID = 0;
			while (it2.hasNext() && isCommit) {
				Entry entry2 = (Entry) it2.next();
				production_produced_product_ID = (Integer) entry2.getKey();

				if (!MFGproducedMap.containsKey(production_produced_product_ID)) {
					// all qty in packaged material
					ArrayList pacakgedlist = (ArrayList) packagedMaterialInputList.get(production_produced_product_ID);

					for (int k = 0; k < pacakgedlist.size(); k++) {
						Vector line = (Vector) pacakgedlist.get(k);
						int main_product_ID = (Integer) line.get(0);
						WNumberEditor qtyField = (WNumberEditor) line.get(1);
						BigDecimal issueQty = (BigDecimal) qtyField.getValue();

						Vector ilist = new Vector();
						ilist.add(main_product_ID);
						ilist.add(issueQty);

						if (packagedMaterialList.containsKey(altKey_for_production_packaging_material_fromMFG)) {
							ArrayList sdata = (ArrayList) packagedMaterialList
									.get(altKey_for_production_packaging_material_fromMFG);
							sdata.add(ilist);
							packagedMaterialList.put(altKey_for_production_packaging_material_fromMFG, sdata);

						}
					}
				}
			}
		}
		// end
	}

	private void calculatePackagedMaterialListForProduction() {

		packagedMaterialList.clear();
		System.out.println(packagedMaterialInputList);

		HashMap MFGCount = new HashMap();

		ArrayList producedListwithCnt = new ArrayList();

		Set entries = ProductionMap.entrySet();
		Iterator it = entries.iterator();
		int p = 0;
		int produced_product_ID = 0;

		// Vector countlist =
		while (it.hasNext() && isCommit) {
			Entry entry = (Entry) it.next();
			produced_product_ID = (Integer) entry.getKey();
			ArrayList finalIssueList = (ArrayList) ProductionMap.get(produced_product_ID);

			BigDecimal size = new BigDecimal(finalIssueList.size());

			if (packagedMaterialInputList.containsKey(produced_product_ID)) {

				ArrayList pacakgedlist = (ArrayList) packagedMaterialInputList.get(produced_product_ID);

				BigDecimal remQty = Env.ZERO;

				for (int k = 0; k < pacakgedlist.size(); k++) {
					Vector line = (Vector) pacakgedlist.get(k);
					int main_product_ID = (Integer) line.get(0);
					WNumberEditor qtyField = (WNumberEditor) line.get(1);
					BigDecimal issueQty = (BigDecimal) qtyField.getValue();
					MProduct product = new MProduct(Env.getCtx(), main_product_ID, null);
					int bom_product_ID = (Integer) line.get(2);

					if (issueQty.compareTo(Env.ZERO) == 1) {

						remQty = issueQty;

						for (int l = 0; l < finalIssueList.size(); l++) {
							String key = "" + finalIssueList.get(l);
							Vector ilist = new Vector();

							if (l + 1 == finalIssueList.size()) {
								ilist.add(main_product_ID);
								// WNumberEditor ifiled = new WNumberEditor();
								// ifiled.setValue(remQty);
								ilist.add(remQty);
								// ilist.add(bom_product_ID);

							} else {

								ilist.add(main_product_ID);
								// WNumberEditor ifiled = new WNumberEditor();
								// ifiled.setValue(issueQty.divide(size, 0, BigDecimal.ROUND_HALF_UP));
								ilist.add(issueQty.divide(size, 0, BigDecimal.ROUND_HALF_UP));
								// ilist.add(bom_product_ID);
								remQty = remQty.subtract(issueQty.divide(size, 0, BigDecimal.ROUND_HALF_UP));
							}

							// =================================
							if (packagedMaterialList.containsKey(key)) {

								ArrayList sdata = (ArrayList) packagedMaterialList.get(key);
								sdata.add(ilist);
								packagedMaterialList.put(key, sdata);

							} else {
								ArrayList sdata = new ArrayList();
								sdata.add(ilist);
								packagedMaterialList.put(key, sdata);
							}

							if (remQty.compareTo(Env.ZERO) <= 0) {
								break;
							}
							// =======================================
						}
					}
				}
			}
			// System.out.print("------------count:" + p);
			p = p + 1;
			// System.out.print(" produced product :" + produced_product_ID+"\n ");
			// System.out.print(" produced product consume list :" +
			// packagedMaterialList+"\n ");

		}

	}

	private int getProductID(String name) {
		int m_product_ID = 0;
		String sql = " select p.m_product_id" + " from  m_product p " + " where p.isActive ='Y'   and name ='" + name
				+ "' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				m_product_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return m_product_ID;
	}

	private int getProductIDbyVal(String val) {
		int m_product_ID = 0;
		String sql = " select p.m_product_id" + " from  m_product p " + " where p.isActive ='Y'   and value ='" + val
				+ "' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				m_product_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return m_product_ID;
	}

	private ArrayList getCo_product(int Chick_ID) {

		ArrayList ProductList = new ArrayList();

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select line.m_product_id,p.value,p.name from PP_Product_BOMLine line "
				+ "  join PP_Product_BOM bom on(line.PP_Product_BOM_ID= bom.PP_Product_BOM_ID) join m_product p on(line.m_product_ID= p.M_product_ID)"
				+ " where bom.m_product_id = " + Chick_ID + " and bom.ad_client_id= " + AD_Client_ID
				+ " and line.componenttype='CP' " + " and bom.isActive ='Y'   and line.isActive ='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
					if (type.contains("6000A") || type.contains("8000A") || (product.getM_Product_Category().getName().equals("LayerCChick"))) {

						if (selected) {
							m_chick_Male_A.setEnabled(selected);
						} else {
							m_chick_Male_A.setValue("0");
							m_chick_Male_A.setEnabled(selected);
						}

					}
					// if (product.getName().contains("Male BP")) {
					if (type.contains("6000BP") || type.contains("8000BP")) {

						if (selected) {
							m_chick_Male_BP.setEnabled(selected);
						} else {
							m_chick_Male_BP.setValue("0");
							m_chick_Male_BP.setEnabled(selected);
						}

					}
					// if (product.getName().contains("A COM")) {
					if (type.contains("3000A") || type.contains("0000A")) {

						if (selected) {
							m_chick_A_COM.setEnabled(selected);
						} else {
							m_chick_A_COM.setValue("0");
							m_chick_A_COM.setEnabled(selected);
						}
					}
					// if (product.getName().contains("BP COM")) {
					if (type.contains("3000BP") || type.contains("0000BP")) {

						if (selected) {
							m_chick_BP_COM.setEnabled(selected);
						} else {
							m_chick_BP_COM.setValue("0");
							m_chick_BP_COM.setEnabled(selected);
						}

					}
					// if (product.getName().contains("B COM")) {
					if (type.endsWith("3000B") || type.endsWith("0000B")) {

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
					if (type.contains("5000A") // || (type.contains("0000A"))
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
					if ((type.contains("3000BP")) || type.contains("0000BP")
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

				// ==============================
				if (product.getM_Product_Category().getName().equals("LayerCChick") && type.endsWith("5000B")) {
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
				if (product.getM_Product_Category().getName().equals("LayerCChick") && type.endsWith("6000B")) {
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

				// ============================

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
					MPPProductBOM bom = new MPPProductBOM(Env.getCtx(), bom_ID, get_TrxName());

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

		// =============delete

		if (d_selectionList.contains(source)) {
			int loc = d_selectionList.indexOf(source);

			try {
				FDialog.ask(m_WindowNo, form, "Do you want to delete?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							int t_production_ID = (Integer) m_tempIDList.get(loc);
							X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), t_production_ID, null);

							/*
							 * @04 jan 2024@ inactive, processed record checking
							 */
							if (Production.isProcessd() || Production.isProcessed()) {
								FDialog.error(m_WindowNo, form,
										"Production data already proceesed. [" + Production.get_ID() + "] ");

								try {
									SessionManager.getAppDesktop().closeActiveWindow();
								} catch (Exception e3) {
									System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
								}
							}
							// end

							Production.setIsActive(false);
							Production.save();
							X_T_ProductionData Productionpre = new X_T_ProductionData(Env.getCtx(),
									Integer.valueOf(Production.getReference() + "").intValue(), null);
							Productionpre.setUsageQuantity(Env.ZERO);
							Productionpre.save();
							createMainPanel();
						} else {
							Checkbox db = (Checkbox) source;
							db.setSelected(false);
						}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}

		// }
		/// log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selection

	private ArrayList getPackagingProductFromBill(int m_Product_ID) {

		ArrayList list = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select ln.M_Product_ID ,ln.PP_Product_BOM_ID  from PP_Product_BOMLine ln "
				+ " join M_Product p on(ln.M_Product_ID= p.M_Product_ID) "
				+ " join M_Product_Category pc on( p.M_Product_Category_ID = pc.M_Product_Category_ID) "
				+ " where  ln.PP_Product_BOM_ID = ( select  coalesce(PP_Product_BOM_ID,0) from PP_Product_BOMLine where M_Product_ID ="
				+ m_Product_ID + " and isActive='Y' FETCH FIRST 1 ROWS ONLY)  "
				+ " and pc.name ='Packaging' and ln.isActive='Y' " + " order by p.value ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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

	boolean isCommit = true;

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
			// issueData_for_Female.clear();
			// issueData_for_Male.clear();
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
					BigDecimal egg_Unhatched_Qty = new BigDecimal(
							((Textbox) m_egg_Unhatched_QtyList.get(i)).getValue());

					m_chick_Female_B_Qty = new BigDecimal(((Textbox) m_chick_Female_B_QtyList.get(i)).getValue());
					m_chick_Male_B_Qty = new BigDecimal(((Textbox) m_chick_Male_B_QtyList.get(i)).getValue());

					// BigDecimal egg_Burst_Qty = new BigDecimal(((Textbox)
					// m_egg_Burst_QtyList.get(i)).getValue());
					TotalUnhatchedQty = TotalUnhatchedQty.add(egg_Unhatched_Qty);
					// TotalBurstQty = TotalBurstQty.add(egg_Burst_Qty);
					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);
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
					TotalQty = TotalQty.add(chick_C_Qty);
					TotalQty = TotalQty.add(egg_Unhatched_Qty);

					TotalQty = TotalQty.add(m_chick_Female_B_Qty);
					TotalQty = TotalQty.add(m_chick_Male_B_Qty);

					// TotalQty = TotalQty.add(egg_Burst_Qty);
					if (TotalQty.compareTo(m_AvlQty) != 0) {
						FDialog.error(m_WindowNo, form, "Error",
								"(chick A qty +chick B qty + chick BP qty +chick C qty +Egg Unhatched qty + Egg Burst   ) must be equal avlQty .["
										+ product1.getValue() + "]");
						return;
					}

					/*
					 * 04 feb 2024
					 */
					int T_ProductionData_ID = (Integer) m_tempIDList.get(i);

					X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), T_ProductionData_ID, null);
					if (!Production.isActive()) {
						FDialog.error(m_WindowNo, form, "Error",
								"Production data already inactive .[" + product1.getValue() + "]");
						try {
							SessionManager.getAppDesktop().closeActiveWindow();
						} catch (Exception e3) {
							System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
						}
					}

					// end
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
			try {
				isCommit = true;
				// MPPOrder order_F = null;
				// MPPOrder order_M = null;
				trx = Trx.get(Trx.createTrxName(trxName), true);
				trx.start();
				boolean isMovementCreated = false;
				MMovementLine mMovementLine = null;
				BigDecimal internalUseQty2 = Env.ZERO;
				String description = "";

				packagedConsumedlistinTrx.clear();
				consumedPackagedKey.clear();

				if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
					CreatePPOrderIssueAndReceipt crt = new CreatePPOrderIssueAndReceipt();

					// checking for B
					MergeBProduct();
					// ==============create issue list
					issueMapList.clear();
					createIssueList();
					// ===================== packagedList
					packagedMaterialList.clear();
					calculatePackagedMaterialList(); // if MFG will be created then packaged will be consumed only in
														// MFG

					if (!ismfg) { // No MFG created , only production then all packaged will be consumed in
									// Production
						calculatePackagedMaterialListForProduction();
					}

					/*
					 * by ayesha @15jul2023 MFG & Production both will be generated but packaged
					 * material exists only for Production Previously worked for Only MFG
					 */
					allowCPackegedConsumedForProduction = false;
					if (ismfg && packagedMaterialList.size() <= 0) {
						calculatePackagedMaterialListForProduction();
						allowCPackegedConsumedForProduction = true;
					}
					// end

					/**
					 * Rifat Added 30 Oct 2022 When 2 user try to complete, it should be blocked
					 */
					for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
						int production_id = (Integer) m_tempIDList.get(i);
						X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), production_id,
								get_TrxName());
						boolean isprocessed = Production.isProcessed();
						if (isprocessed) {
							FDialog.error(m_WindowNo, form, "Another user already complete This Approval Entry");
							isEntered = false;
							isCommit = false;
						}
					}
					// rifat end
					// ===================================
					String mfgDoc = "";

					BigDecimal totalCost = Env.ZERO;
					BigDecimal internalUseQty1 = Env.ZERO;
					HashMap orderRefList = new HashMap();
					// ==create MFG
					int PP_Order = 0;
					MPPOrder order = null;
					ArrayList finalIssueList = new ArrayList();
					ArrayList finalCOIssueList = new ArrayList();
					ArrayList finalpackagedIssueList = new ArrayList();
					Set entries = producedMap.entrySet();
					Iterator it = entries.iterator();
					int p = 0;
					int produced_product_ID = 0;
					int G_StoreLoc_ID = getGStoreLoc(ad_warehouse_id);

					while (it.hasNext() && isCommit) {
						Entry entry = (Entry) it.next();

						// System.out.print("\ncount:" + p);
						// p = p + 1;
						String key = "" + entry.getKey();
						ArrayList savedata = (ArrayList) entry.getValue();
						totalCost = Env.ZERO;
						Vector producedline = (Vector) savedata.get(0);
						produced_product_ID = (Integer) producedline.get(0);
						BigDecimal pQty = (BigDecimal) producedline.get(1);
						int M_AttributeSetInstance_ID_Old = Integer.valueOf(producedline.get(2) + "").intValue();

						if (produced_product_ID <= 0)
							continue;

						if (pQty.compareTo(Env.ZERO) != 1)
							continue;

						// ===========create MFG

						MProduct MO_Product = new MProduct(Env.getCtx(), produced_product_ID, get_TrxName());
						// System.out.print("\nKey: "+key+" ; Produced Product :" +
						// MO_Product.getValue()+"P Qty: "+pQty);
						// System.out.print("\ncount:" + p);
						p = p + 1;
						int MO_AttributeSetInstanceID = createAttributeset(MO_Product, MO_Product.getAttributeSet(),
								M_AttributeSetInstance_ID_Old, DateTrx);

						if (MO_Product.getM_AttributeSet_ID() > 0 && MO_AttributeSetInstanceID <= 0) {
							info = info + "AttributeSetInstance not created";
							isCommit = false;
							mfgDoc = "";
						}
						if (isCommit) {
							PP_Order = createMO(MO_Product.getM_Product_ID(), pQty, crt, DateTrx,
									MO_AttributeSetInstanceID, get_TrxName());

							if (PP_Order <= 0) {
								String msg = "" + CLogger.retrieveError().getName();								    
 								info = info + "MFG not created\n<br><font color=red> @ERROR@ <br>" + msg + "</font>" + "\n";
								isCommit = false;
								mfgDoc = "";

							} else {
								order = new MPPOrder(Env.getCtx(), PP_Order, get_TrxName());

							}
							internalUseQty1 = Env.ZERO;

							finalIssueList.clear();
							finalCOIssueList.clear();
							finalpackagedIssueList.clear();
							// ============= issue

							if (issueMapList.containsKey(key)) {
								finalIssueList = (ArrayList) issueMapList.get(key);
							}
							/*
							 * for (int j = 1; j < savedata.size(); j++) {
							 * 
							 * producedline = (Vector) savedata.get(j); int issue_prod_ID =
							 * Integer.valueOf(producedline.get(0) + "").intValue(); BigDecimal issueQty =
							 * (BigDecimal) producedline.get(1);
							 * 
							 * Vector<Object> line = new Vector(); line.add(issue_prod_ID);
							 * 
							 * if (producedline.size() > 2) { M_AttributeSetInstance_ID_Old =
							 * Integer.valueOf(producedline.get(2) + "").intValue();
							 * 
							 * line.add(issueQty); line.add(M_AttributeSetInstance_ID_Old);
							 * 
							 * if (!orderRefList.containsKey(issue_prod_ID)) {
							 * orderRefList.put(issue_prod_ID, PP_Order); } BigDecimal
							 * findCostFromUnhatchTable = findCostFromUnhatchTable(M_Locator_ID,
							 * issue_prod_ID, M_AttributeSetInstance_ID_Old); totalCost =
							 * totalCost.add(findCostFromUnhatchTable);
							 * 
							 * } else { line.add(issueQty); } // =============================
							 * 
							 * // ============================= finalIssueList.add(line); }
							 */

							// ============ list co product for Issue
							finalCOIssueList.clear();
							if (issueCOProduct.containsKey(key)) {
								ArrayList saveDataList = (ArrayList) issueCOProduct.get(key);

								for (int l = 0; l < saveDataList.size(); l++) {
									Vector issueLine = (Vector) saveDataList.get(l);
									int cop_ID = (Integer) issueLine.get(0);
									BigDecimal coQty = (BigDecimal) issueLine.get(1);

									if (coQty.compareTo(Env.ZERO) <= 0)
										continue;

									M_AttributeSetInstance_ID_Old = Integer.valueOf(issueLine.get(2) + "").intValue();
									MProduct iproduct1 = new MProduct(Env.getCtx(), cop_ID, null);
									int attributesetinstanceid = createAttributeset(iproduct1,
											iproduct1.getAttributeSet(), M_AttributeSetInstance_ID_Old, DateTrx);
									Vector<Object> line = new Vector();
									line.add(cop_ID);
									line.add(coQty.negate());
									line.add(attributesetinstanceid);
									finalCOIssueList.add(line);

									// System.out.print("\nKey: "+key+" ; CO_Produced Product :" +
									// iproduct1.getValue()
									// +" ; CO_Produced Qty :" + coQty.abs());

								}
							}
							// ===============cost

							if (costMapList.containsKey(key)) {
								totalCost = (BigDecimal) costMapList.get(key);
							}
							ArrayList finalwipIssueList = new ArrayList();
							if (totalCost.compareTo(Env.ZERO) == 1) {
								Vector<Object> line = new Vector();
								line.add(wip_product_ID);
								line.add(totalCost);
								finalwipIssueList.add(line);
							}
							// ===============packaged materials

							if (packagedMaterialList.containsKey(key)) {
								finalpackagedIssueList = (ArrayList) packagedMaterialList.get(key);

							}
							// =======================

							// ===================

							if (isCommit) {
								boolean isprocessed = crt.saveIssue2(get_TrxName(), order, 0, M_Locator_ID,
										ad_warehouse_id, Env.ZERO, DateTrx, finalIssueList, 0);

								if (isprocessed == false) {
									info = "Product not issued";
									isCommit = false;
									mfgDoc = "";
								} else {

									// =========issue co product in chick delivery
									if (finalCOIssueList.size() > 0 && isCommit) {
										isprocessed = crt.saveIssue2(get_TrxName(), order, 0, M_LocatorTo_ID,
												ad_warehouse_id, Env.ZERO, DateTrx, finalCOIssueList, 0);

										if (isprocessed == false) {
											info = "CO Product not issued";
											isCommit = false;
											mfgDoc = "";
										}
									}
									// =from gstore
									if (finalpackagedIssueList.size() > 0 && isCommit) {

										isprocessed = crt.saveIssue2(get_TrxName(), order, 0, G_StoreLoc_ID,
												ad_warehouse_id, Env.ZERO, DateTrx, finalpackagedIssueList, 0);

										if (isprocessed == false) {
											info = "Packaged Product not issued";
											isCommit = false;
											mfgDoc = "";
										} else {

											consumedPackagedKey.add(key);

											// ================ filter consumed in trx
											for (int i = 0; i < finalpackagedIssueList.size() && isCommit; i++) {
												Vector productLine = (Vector) finalpackagedIssueList.get(i);
												int Product_ID = Integer.valueOf(productLine.get(0) + "").intValue();
												BigDecimal reqQty = (BigDecimal) productLine.get(1);

												if (reqQty == null)
													continue;
												if (reqQty.compareTo(Env.ZERO) <= 0)
													continue;

												if (packagedConsumedlistinTrx.containsKey(Product_ID)) {
													BigDecimal consQty = (BigDecimal) packagedConsumedlistinTrx
															.get(Product_ID);
													consQty = consQty.add(reqQty);

													packagedConsumedlistinTrx.put(Product_ID, consQty);
												} else {
													packagedConsumedlistinTrx.put(Product_ID, reqQty);
												}
											}
											// ===============
										}
									}
									if (finalwipIssueList.size() > 0 && isCommit) {
										isprocessed = crt.saveIssue2(get_TrxName(), order, 0, G_StoreLoc_ID,
												ad_warehouse_id, Env.ZERO, DateTrx, finalwipIssueList, 0);

										if (isprocessed == false) {
											info = "WIP Product not issued";
											isCommit = false;
											mfgDoc = "";
										}

									}

									// else {
									// ============close MFG ========
									if (isCommit && PP_Order > 0) {

										isprocessed = crt.createReceipt(get_TrxName(), order, M_LocatorTo_ID,
												order.getM_Product_ID(), order.getM_AttributeSetInstance_ID(),
												order.getQtyOrdered(), DateTrx);
										if (isprocessed == false) {
											String lastError = order.getProcessMsg();
											info = info + "MO not completed. " + lastError;
											isCommit = false;
											mfgDoc = "";
										} else {
											if (mfgDoc.length() > 1) {
												mfgDoc = mfgDoc + "," + order.getDocumentNo();
											} else {
												mfgDoc = order.getDocumentNo();
											}
										}
									}
								}
								// }
							}
						}
					}

					// ======================= Production ===============

					isProductionCreated = false;
					boolean isPackaged = false;
					ArrayList reservedset = new ArrayList();
					if (ProductionproducedMap.size() > 0 && isCommit) {

						MProduction mp = null;

						Set entries3 = ProductionproducedMap.entrySet();
						Iterator it3 = entries3.iterator();
						produced_product_ID = 0;
						productionPlanLine = 0;
						int Line = 0;

						while (it3.hasNext() && isCommit) {
							Entry entry = (Entry) it3.next();
							String mainkey = "" + entry.getKey();

							// String key = "" + entry.getKey();

							String[] slnt = mainkey.split("_");
							String flocknt = "";
							int product_ID = 0;
							if (slnt.length > 2) {
								product_ID = Integer.valueOf(slnt[2]);
								flocknt = slnt[1];
							} else {
								product_ID = Integer.valueOf(slnt[0]);
								flocknt = slnt[1];
							}

							String key = product_ID + "_" + flocknt;
							MProduct Product = new MProduct(Env.getCtx(), product_ID, get_TrxName());
							System.out.println(
									"Product: " + Product.getValue() + "_" + Product.getName() + " flock: " + flocknt);

							ArrayList savedata = (ArrayList) entry.getValue();
							totalCost = Env.ZERO;
							Vector producedline = (Vector) savedata.get(0);
							produced_product_ID = (Integer) producedline.get(0);
							BigDecimal pQty = (BigDecimal) producedline.get(1);
							int M_AttributeSetInstance_ID_Old = Integer.valueOf(producedline.get(2) + "").intValue();
							// produced_product_ID = b_product_ID;
							// MProduct MO_Product = new MProduct(Env.getCtx(), produced_product_ID,
							// get_TrxName());
							// int MO_AttributeSetInstanceID = createAttributeset(MO_Product,
							// MO_Product.getAttributeSet(),
							// M_AttributeSetInstance_ID_Old, DateTrx);

							m_qty = pQty;

							if (!isProductionCreated) {
								mp = new MProduction(Env.getCtx(), M_Production_ID, get_TrxName());
								String productionName = "Production-" + now;
								mp.setName(productionName);
								mp.setMovementDate(DateTrx);
								mp.set_ValueOfColumn("IsCreated", true);
								mp.setAD_Org_ID(AD_Org_ID);
								mp.setIsUseProductionPlan(true);
								// mp.setIsCreated("Y");
								mp.setProductionQty(m_qty);
								boolean isSaveProduction = mp.save();
								M_Production_ID = mp.getM_Production_ID();
								isProductionCreated = true;
								info = info + "Production Document NO: " + mp.getDocumentNo();
								if (!isSaveProduction) {
									info = "Error :Not Saved Production";
									isCommit = false;
								} else {
									mp.setDescription(M_Production_ID + "[" + productionName + "]");
									if (!mp.save()) {
										isCommit = false;
									}
								}

							}
							// ==================plan and line for produced

							finalIssueList.clear();
							// ====co product,,,, for B will be produced
							boolean iscostsaved = false;
							boolean ispackagedsaved = false;

							if (issueCOProduct.containsKey(key) && isCommit) {
								ArrayList saveDataList = (ArrayList) issueCOProduct.get(key);

								for (int l = 0; l < saveDataList.size() && isCommit; l++) {
									Vector issueLine = (Vector) saveDataList.get(l);
									int cop_ID = (Integer) issueLine.get(0);
									BigDecimal coQty = (BigDecimal) issueLine.get(1);
									M_AttributeSetInstance_ID_Old = Integer.valueOf(issueLine.get(2) + "").intValue();
									MProduct iproduct1 = new MProduct(Env.getCtx(), cop_ID, null);

									// ============

									if (coQty.compareTo(Env.ZERO) == 1) {

										// System.out.println("Produced product: "
										// +iproduct1.getValue()+"_"+iproduct1.getName()+", Produced: "+coQty);
										System.out.println(
												"produced product: " + iproduct1.getValue() + "_" + iproduct1.getName()
														+ "" + ", Produced: " + coQty + " flock: " + flocknt);

										int attributesetinstanceid = createAttributeset(iproduct1,
												iproduct1.getAttributeSet(), M_AttributeSetInstance_ID_Old, DateTrx);

										MProductionPlan mprodPlan = new MProductionPlan(Env.getCtx(), 0, get_TrxName());
										mprodPlan.setM_Production_ID(M_Production_ID);
										mprodPlan.setM_Product_ID(cop_ID);
										mprodPlan.setM_Locator_ID(M_LocatorTo_ID);
										mprodPlan.setProductionQty(coQty);
										mprodPlan.setAD_Org_ID(AD_Org_ID);
										productionPlanLine = productionPlanLine + 10;
										mprodPlan.setLine(productionPlanLine);
										boolean isSaveProductionPlan = mprodPlan.save();
										if (isSaveProductionPlan == false) {
											info = "Error :Not Saved ProductionPlan";
											isCommit = false;
										} else {
											// =produced line
											MProductionLine mprodLine = new MProductionLine(Env.getCtx(), 0,
													get_TrxName());
											mprodLine.setM_ProductionPlan_ID(mprodPlan.getM_ProductionPlan_ID());
											mprodLine.setM_Production_ID(mp.getM_Production_ID());
											mprodLine.setM_Product_ID(cop_ID);
											mprodLine.setM_Locator_ID(M_LocatorTo_ID);
											mprodLine.setMovementQty(coQty);
											mprodLine.setProcessed(false);
											mprodLine.setAD_Org_ID(AD_Org_ID);
											mprodLine.setDescription("M_Production_ID=" + M_Production_ID);
											mprodLine.setM_AttributeSetInstance_ID(attributesetinstanceid); // 05 Apr 10
											Line = Line + 10;
											mprodLine.setLine(Line);
											if (!mprodLine.save()) {
												info = "Error :Not Saved ProductionLine";
												isCommit = false;
											}
											/*
											 * //======issue egg mprodLine = new MProductionLine(Env.getCtx(), 0,
											 * get_TrxName());
											 * mprodLine.setM_ProductionPlan_ID(mprodPlan.getM_ProductionPlan_ID());
											 * mprodLine.setM_Production_ID(mp.getM_Production_ID());
											 * mprodLine.setM_Product_ID(b_product_ID);
											 * mprodLine.setM_Locator_ID(M_Locator_ID);
											 * mprodLine.setMovementQty(coQty.negate()); mprodLine.setProcessed(false);
											 * mprodLine.setAD_Org_ID(AD_Org_ID);
											 * mprodLine.setDescription("M_Production_ID=" + M_Production_ID);
											 * mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID_Old); //
											 * 05 Apr 10 Line = Line + 10; mprodLine.setLine(Line); if
											 * (!mprodLine.save()) { info = "Error :Not Saved ProductionLine"; isCommit
											 * = false; }
											 */

										}
										BigDecimal issueQty = Env.ZERO;

										if (producedMap.containsKey(key) && mprodPlan.getM_ProductionPlan_ID() > 0) {
											finalIssueList = (ArrayList) producedMap.get(key);
											String value = iproduct1.getValue();

											for (int j = 1; j < finalIssueList.size() && isCommit; j++) {
												issueQty = Env.ZERO;
												producedline = (Vector) savedata.get(j);

												BigDecimal enteredQty = Env.ZERO;
												int issueM_AttributeSetInstance_ID_Old = Integer
														.valueOf(producedline.get(2) + "").intValue();
												int issue_product_ID = Integer.valueOf(producedline.get(0) + "")
														.intValue();
												MProduct pr = new MProduct(Env.getCtx(), issue_product_ID, null);

												// if(issueM_AttributeSetInstance_ID_Old ==
												// M_AttributeSetInstance_ID_Old) {
												if (value.endsWith("3000B")) {

													enteredQty = (BigDecimal) producedline.get(4);// m_chick_B_COM_Qty
													issueQty = issueQty.add(enteredQty);
												}
												if (value.contains("3000BP")) {

													enteredQty = (BigDecimal) producedline.get(5); // m_chick_BP_COM_Qty
													issueQty = issueQty.add(enteredQty);
												}
												if (value.contains("6000BP") || value.contains("8000BP")) {

													enteredQty = (BigDecimal) producedline.get(8); // m_chick_Male_BP_Qty
													issueQty = issueQty.add(enteredQty);
												}
												if (value.contains("5000BP")) {
													enteredQty = (BigDecimal) producedline.get(7); // m_chick_Female_BP_Qty
													issueQty = issueQty.add(enteredQty);
												}
												if (value.contains("0000BP")) {
													enteredQty = (BigDecimal) producedline.get(5); // m_chick_BP_COM_Qty
													issueQty = issueQty.add(enteredQty);
												}
												if (value.endsWith("0000B")) {
													enteredQty = (BigDecimal) producedline.get(4);// m_chick_B_COM_Qty
													issueQty = issueQty.add(enteredQty);
												}
												if (value.endsWith("6000B") && iproduct1.getM_Product_Category()
														.getName().equals("LayerCChick")) {
													enteredQty = (BigDecimal) producedline.get(6);// m_chick_Male_B_Qty
													issueQty = issueQty.add(enteredQty);
												}
												if (value.endsWith("5000B") && iproduct1.getM_Product_Category()
														.getName().equals("LayerCChick")) {
													enteredQty = (BigDecimal) producedline.get(3);// m_chick_Female_B_Qty
													issueQty = issueQty.add(enteredQty);
												}

												if (Product.getValue().contains("A")) {
													if (value.contains("3000A")) {
														enteredQty = (BigDecimal) producedline.get(9);// acom
														issueQty = issueQty.add(enteredQty);
													}
													if (value.endsWith("3000B") || value.endsWith("0000B")) {
														enteredQty = (BigDecimal) producedline.get(10);// b com
														issueQty = issueQty.add(enteredQty);
													}
													if (value.endsWith("6000A") || value.endsWith("8000A")) {
														enteredQty = (BigDecimal) producedline.get(11);// male a
														issueQty = issueQty.add(enteredQty);
													}
												}

												if (producedline.size() > 12) {
													// if( producedline.size() > 12 && !isusedrem ) {
													// enteredQty = (BigDecimal)producedline.get(9);// remQty 12
													enteredQty = (BigDecimal) producedline.get(12);// remQty 12
													if (enteredQty.compareTo(Env.ZERO) == 1) {
														issueQty = issueQty.add(enteredQty);
														producedline.set(12, Env.ZERO);
														savedata.set(j, producedline);
													}
												}
												// =============issue consume line
												if (issueQty.compareTo(Env.ZERO) == 1 && isCommit) {
													MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(),
															issueM_AttributeSetInstance_ID_Old, get_TrxName());
													System.out.println("Product: " + pr.getValue() + "; "
															+ " IssueAttr: " + issueM_AttributeSetInstance_ID_Old + ";"
															+ attr.getDescription());
													System.out.println("IssueQty: " + issueQty);
													// ======issue egg
													MProductionLine mprodLine = new MProductionLine(Env.getCtx(), 0,
															get_TrxName());
													mprodLine
															.setM_ProductionPlan_ID(mprodPlan.getM_ProductionPlan_ID());
													mprodLine.setM_Production_ID(mp.getM_Production_ID());
													mprodLine.setM_Product_ID(issue_product_ID);// product_ID);
													mprodLine.setM_Locator_ID(M_Locator_ID);
													mprodLine.setMovementQty(issueQty.negate());
													mprodLine.setProcessed(false);
													mprodLine.setAD_Org_ID(AD_Org_ID);
													mprodLine.setDescription("M_Production_ID=" + M_Production_ID);
													mprodLine.setM_AttributeSetInstance_ID(
															issueM_AttributeSetInstance_ID_Old); // 05 Apr 10
													Line = Line + 10;
													mprodLine.setLine(Line);
													if (!mprodLine.save()) {
														info = "Error :Not Saved ProductionLine";
														isCommit = false;
													}
												}

												// }
											}

										}

										if (!iscostsaved && isCommit) {
											if (costMapList.containsKey(key)) {
												totalCost = (BigDecimal) costMapList.get(key);
											}
											// ======issue cost
											if (totalCost.compareTo(Env.ZERO) == 1) {
												MProductionLine mprodLine = new MProductionLine(Env.getCtx(), 0,
														get_TrxName());
												mprodLine.setM_ProductionPlan_ID(mprodPlan.getM_ProductionPlan_ID());
												mprodLine.setM_Production_ID(mp.getM_Production_ID());
												mprodLine.setM_Product_ID(wip_product_ID);
												// mprodLine.setM_Locator_ID(M_Locator_ID);
												mprodLine.setM_Locator_ID(G_StoreLoc_ID);
												mprodLine.setMovementQty(totalCost.negate());
												mprodLine.setProcessed(false);
												mprodLine.setAD_Org_ID(AD_Org_ID);
												mprodLine.setDescription("M_Production_ID=" + M_Production_ID);
												mprodLine.setM_AttributeSetInstance_ID(0); // 05 Apr 10
												Line = Line + 10;
												mprodLine.setLine(Line);
												if (!mprodLine.save()) {
													info = "Error :Not Saved ProductionLine";
													isCommit = false;
												} else {
													iscostsaved = true;
												}
											}
										}
										ArrayList attributeset = new ArrayList();

										if (!ispackagedsaved && isCommit && !ismfg) {

											if (packagedMaterialList.containsKey(key)) {
												finalpackagedIssueList = (ArrayList) packagedMaterialList.get(key);

												for (int k = 0; k < finalpackagedIssueList.size() && isCommit; k++) {
													Vector ln = (Vector) finalpackagedIssueList.get(k);
													int iproduct_ID = (Integer) ln.get(0);
													BigDecimal movementQty = (BigDecimal) ln.get(1);

													if (movementQty == null)
														continue;
													if (movementQty.compareTo(Env.ZERO) <= 0)
														continue;

													// ================ filter consumed in trx
													if (packagedConsumedlistinTrx.containsKey(iproduct_ID)) {
														BigDecimal consQty = (BigDecimal) packagedConsumedlistinTrx
																.get(iproduct_ID);
														consQty = consQty.add(movementQty);

														packagedConsumedlistinTrx.put(iproduct_ID, consQty);
													} else {
														packagedConsumedlistinTrx.put(iproduct_ID, movementQty);
													}
													// ===============

													if (movementQty.compareTo(Env.ZERO) == 1) {
														attributeset = this.product_AttributeIns_ID(iproduct_ID,
																ad_warehouse_id, G_StoreLoc_ID);
														System.out.println(attributeset);

														if (attributeset.size() <= 0) {
															isCommit = false;

														} else {
															BigDecimal movqty = Env.ZERO;
															BigDecimal remqty = movementQty;
															Boolean isEnter = true;
															int M_AttributeSetInstanceTo_ID = 0;
															MProduct product = new MProduct(Env.getCtx(), iproduct_ID,
																	null);
															if (attributeset.size() > 0) {
																for (int j = 0; (j < attributeset.size())
																		&& (isEnter == true); j++) {
																	Vector attribute_set = (Vector) attributeset.get(j);
																	BigDecimal lineqty = (BigDecimal) attribute_set
																			.get(2);
																	M_AttributeSetInstanceTo_ID = (Integer) attribute_set
																			.get(1);

																	// ============reserved for other production in same
																	// trx
																	BigDecimal reservedQty = Env.ZERO;
																	for (int ll = 0; (ll < reservedset.size())
																			&& (isEnter == true)
																			&& isCommit == true; ll++) {
																		Vector reservedLine = (Vector) reservedset
																				.get(ll);
																		int productID = (Integer) reservedLine.get(3);
																		int attributeID = (Integer) reservedLine.get(1);
																		if (iproduct_ID == productID
																				&& M_AttributeSetInstanceTo_ID == attributeID) {
																			reservedQty = reservedQty.add(
																					(BigDecimal) reservedLine.get(2));
																		}

																	}

																	if (reservedQty.compareTo(Env.ZERO) == 1) {
																		lineqty = lineqty.subtract(reservedQty);
																	}
																	if (lineqty.compareTo(Env.ZERO) <= 0) {
																		continue;
																	}
																	// ============ end reserved for other production in
																	// same trx

																	// m_locatorFrom_id=(Integer)attribute_set.get(0);
																	if (remqty.compareTo(lineqty) == 1) {
																		isEnter = true;
																		movqty = lineqty;
																		remqty = remqty.subtract(lineqty);

																	} //
																	else {
																		isEnter = false;
																		movqty = remqty;
																	} //

																	// ============reserved for other production in same
																	// trx
																	Vector<Object> line_r = new Vector<Object>();

																	line_r.add(G_StoreLoc_ID);
																	line_r.add(M_AttributeSetInstanceTo_ID);
																	line_r.add(movqty);
																	line_r.add(iproduct_ID);

																	System.out.println(
																			"order Product----------------------"
																					+ line_r);
																	reservedset.add(line_r);
																	// ============reserved for other production in same
																	// trx

																	MProductionLine mprodLine = new MProductionLine(
																			Env.getCtx(), 0, get_TrxName());
																	mprodLine.setM_ProductionPlan_ID(
																			mprodPlan.getM_ProductionPlan_ID());
																	mprodLine.setM_Production_ID(
																			mp.getM_Production_ID());
																	mprodLine.setM_Product_ID(iproduct_ID);
																	mprodLine.setM_Locator_ID(G_StoreLoc_ID);
																	mprodLine.setMovementQty(movqty.negate());
																	mprodLine.setProcessed(false);
																	mprodLine.setAD_Org_ID(AD_Org_ID);
																	mprodLine.setDescription(
																			"M_Production_ID=" + M_Production_ID);
																	mprodLine.setM_AttributeSetInstance_ID(
																			M_AttributeSetInstanceTo_ID); // 05 Apr 10
																	Line = Line + 10;
																	mprodLine.setLine(Line);
																	if (!mprodLine.save()) {
																		info = "Error :Not Saved ProductionLine";
																		isCommit = false;
																	}

																}
															}
														}

														if (isCommit) {
															ispackagedsaved = true;
															consumedPackagedKey.add(key);
														}

													}
												}
											}

										}

										/*
										 * 30nov 2023 if not consumed allow it to consumed
										 */
										notconsumedPackegedConsumedForProduction = false;
										if (!consumedPackagedKey.contains(key)
												&& packagedMaterialList.containsKey(key)) {
											notconsumedPackegedConsumedForProduction = true;
										}
										// end

										/*
										 * by ayesha @15jul2023 MFG & Production both will be generated but packaged
										 * material exists only for Production Previously worked for Only MFG
										 */
										if (!ispackagedsaved && isCommit
												&& (ismfg && (allowCPackegedConsumedForProduction
														|| notconsumedPackegedConsumedForProduction))) {

											if (packagedMaterialList.containsKey(key)) {
												finalpackagedIssueList = (ArrayList) packagedMaterialList.get(key);

												for (int k = 0; k < finalpackagedIssueList.size() && isCommit; k++) {
													Vector ln = (Vector) finalpackagedIssueList.get(k);
													int iproduct_ID = (Integer) ln.get(0);
													BigDecimal movementQty = (BigDecimal) ln.get(1);

													if (movementQty == null)
														continue;
													if (movementQty.compareTo(Env.ZERO) <= 0)
														continue;

													// ================ filter consumed in trx
													if (packagedConsumedlistinTrx.containsKey(iproduct_ID)) {
														BigDecimal consQty = (BigDecimal) packagedConsumedlistinTrx
																.get(iproduct_ID);
														consQty = consQty.add(movementQty);

														packagedConsumedlistinTrx.put(iproduct_ID, consQty);
													} else {
														packagedConsumedlistinTrx.put(iproduct_ID, movementQty);
													}
													// ===============

													if (movementQty.compareTo(Env.ZERO) == 1) {
														attributeset = this.product_AttributeIns_ID(iproduct_ID,
																ad_warehouse_id, G_StoreLoc_ID);
														System.out.println(attributeset);

														if (attributeset.size() <= 0) {
															isCommit = false;

														} else {
															BigDecimal movqty = Env.ZERO;
															BigDecimal remqty = movementQty;
															Boolean isEnter = true;
															int M_AttributeSetInstanceTo_ID = 0;
															MProduct product = new MProduct(Env.getCtx(), iproduct_ID,
																	null);
															if (attributeset.size() > 0) {
																for (int j = 0; (j < attributeset.size())
																		&& (isEnter == true); j++) {
																	Vector attribute_set = (Vector) attributeset.get(j);
																	BigDecimal lineqty = (BigDecimal) attribute_set
																			.get(2);
																	M_AttributeSetInstanceTo_ID = (Integer) attribute_set
																			.get(1);

																	// ============reserved for other production in same
																	// trx
																	BigDecimal reservedQty = Env.ZERO;
																	for (int ll = 0; (ll < reservedset.size())
																			&& (isEnter == true)
																			&& isCommit == true; ll++) {
																		Vector reservedLine = (Vector) reservedset
																				.get(ll);
																		int productID = (Integer) reservedLine.get(3);
																		int attributeID = (Integer) reservedLine.get(1);
																		if (iproduct_ID == productID
																				&& M_AttributeSetInstanceTo_ID == attributeID) {
																			reservedQty = reservedQty.add(
																					(BigDecimal) reservedLine.get(2));
																		}

																	}

																	if (reservedQty.compareTo(Env.ZERO) == 1) {
																		lineqty = lineqty.subtract(reservedQty);
																	}
																	if (lineqty.compareTo(Env.ZERO) <= 0) {
																		continue;
																	}
																	// ============ end reserved for other production in
																	// same trx

																	// m_locatorFrom_id=(Integer)attribute_set.get(0);
																	if (remqty.compareTo(lineqty) == 1) {
																		isEnter = true;
																		movqty = lineqty;
																		remqty = remqty.subtract(lineqty);

																	} //
																	else {
																		isEnter = false;
																		movqty = remqty;
																	} //

																	// ============reserved for other production in same
																	// trx
																	Vector<Object> line_r = new Vector<Object>();

																	line_r.add(G_StoreLoc_ID);
																	line_r.add(M_AttributeSetInstanceTo_ID);
																	line_r.add(movqty);
																	line_r.add(iproduct_ID);

																	System.out.println(
																			"order Product----------------------"
																					+ line_r);
																	reservedset.add(line_r);
																	// ============reserved for other production in same
																	// trx

																	MProductionLine mprodLine = new MProductionLine(
																			Env.getCtx(), 0, get_TrxName());
																	mprodLine.setM_ProductionPlan_ID(
																			mprodPlan.getM_ProductionPlan_ID());
																	mprodLine.setM_Production_ID(
																			mp.getM_Production_ID());
																	mprodLine.setM_Product_ID(iproduct_ID);
																	mprodLine.setM_Locator_ID(G_StoreLoc_ID);
																	mprodLine.setMovementQty(movqty.negate());
																	mprodLine.setProcessed(false);
																	mprodLine.setAD_Org_ID(AD_Org_ID);
																	mprodLine.setDescription(
																			"M_Production_ID=" + M_Production_ID);
																	mprodLine.setM_AttributeSetInstance_ID(
																			M_AttributeSetInstanceTo_ID); // 05 Apr 10
																	Line = Line + 10;
																	mprodLine.setLine(Line);
																	if (!mprodLine.save()) {
																		info = "Error :Not Saved ProductionLine";
																		isCommit = false;
																	}

																}
															}
														}

														if (isCommit) {
															ispackagedsaved = true;
															consumedPackagedKey.add(key);
														}

													}
												}
											}

										}

									}
								}
							}
						}

						// ===================complete production
						if (mp != null && isCommit) {
							mp.setDocAction(mp.DOCACTION_Complete);
							boolean status = mp.processIt(mp.DOCACTION_Complete);
							if (status == false) {
								info = "Error:" + info + Msg.translate(ctx, mp.getProcessMsg());
								info = info + "<font color=red> Error :Production id:" + M_Production_ID
										+ " Not Saved.Plese Give entry Again.</font>";
								isCommit = false;
							}
							if (!mp.save()) {
								isCommit = false;
								info = "Error:" + info + Msg.translate(ctx, mp.getProcessMsg());
								info = info + "Error :Not Saved Production";
							} else {
								info = info + "\n Production Doc : " + mp.getDocumentNo();
							}
						}
						// ===========================
					}

					// ================================Production========

					int m_t_production_ID = 0;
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
							m_chick_Female_B_Qty = Env.ZERO;
							m_chick_Male_B_Qty = Env.ZERO;

							m_chick_Male_A_Qty = Env.ZERO;
							m_chick_Male_BP_Qty = Env.ZERO;

							m_chick_Male_A_Qty = new BigDecimal(((Textbox) m_chick_Male_A_QtyList.get(i)).getValue());
							m_chick_Male_BP_Qty = new BigDecimal(((Textbox) m_chick_Male_BP_QtyList.get(i)).getValue());

							m_chick_A_Com_Qty = new BigDecimal(((Textbox) m_chick_A_COM_QtyList.get(i)).getValue());
							m_chick_BP_COM_Qty = new BigDecimal(((Textbox) m_chick_BP_COM_QtyList.get(i)).getValue());
							m_chick_B_COM_Qty = new BigDecimal(((Textbox) m_chick_B_COM_QtyList.get(i)).getValue());
							m_chick_Female_A_Qty = new BigDecimal(
									((Textbox) m_chick_Female_A_QtyList.get(i)).getValue());
							m_chick_Female_BP_Qty = new BigDecimal(
									((Textbox) m_chick_Female_BP_QtyList.get(i)).getValue());

							BigDecimal chick_C_Qty = new BigDecimal(((Textbox) m_chick_C_QtyList.get(i)).getValue());

							BigDecimal egg_Unhatched_Qty = new BigDecimal(
									((Textbox) m_egg_Unhatched_QtyList.get(i)).getValue());
							// BigDecimal egg_Burst_Qty = new BigDecimal(
							// ((Textbox) m_egg_Burst_QtyList.get(i)).getValue());

							String m_AvlQty_str = (String) m_AvlQtyList.get(i);
							BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

							m_chick_Female_B_Qty = new BigDecimal(
									((Textbox) m_chick_Female_B_QtyList.get(i)).getValue());
							m_chick_Male_B_Qty = new BigDecimal(((Textbox) m_chick_Male_B_QtyList.get(i)).getValue());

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

							TotalQty = TotalQty.add(chick_C_Qty);
							TotalQty = TotalQty.add(egg_Unhatched_Qty);
							// TotalQty = TotalQty.add(egg_Burst_Qty);

							String m_AvlQty_str1 = (String) m_AvlQtyList.get(i);
							BigDecimal AvlQty = new BigDecimal(m_AvlQty_str1);
							// =======================entry into t_productiondata
							// table====================//
							int T_ProductionData_ID = (Integer) m_tempIDList.get(i);

							X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), T_ProductionData_ID,
									get_TrxName());
							Production.setDescription("ChickProduction");
							Production.setT_Date(DateTrx);
							Production.setM_Product_ID(M_Product_ID1);
							Production.setQty(AvlQty);// availableqty
							Production.setAD_Org_ID(AD_Org_ID);
							/**
							 * Rifat Added 30 Oct 2022 When 2 user try to complete, it should be blocked
							 */
							boolean isprocessed = Production.isProcessed();
							if (isprocessed) {
								FDialog.error(m_WindowNo, form, "Another user already complete This Approval Entry");
								isEntered = false;
								isCommit = false;
							}
							// rifat end

							/*
							 * 04 feb 2024
							 */
							if (!Production.isActive()) {
								FDialog.error(m_WindowNo, form, "Error",
										"Production data already inactive .[" + product1.getValue() + "]");
								isEntered = false;
								isCommit = false;
							}
							// end

							Production.setisProcessed(true);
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
							Production.setChickC(chick_C_Qty);
							Production.setUnhatchedQty(egg_Unhatched_Qty);
							Production.setMaleBQty(m_chick_Male_B_Qty);
							Production.setFemaleBQty(m_chick_Female_B_Qty);
							Production.setProcessed(true);

							if (orderRefList.containsKey(M_Product_ID1)) {
								Production.setPP_Order_ID((Integer) orderRefList.get(M_Product_ID1));
							}

							MAttributeSetInstance mset = new MAttributeSetInstance(Env.getCtx(),
									M_AttributeSetInstance_ID_Old, get_TrxName()); // 02 Nov 10
							if (mset.getDescription() != null && mset.getDescription().contains("_")) {
								String alist[] = mset.getDescription().split("_");
								Production.setFlock(alist[0]);
							}
							// Production.setBurstQty(egg_Burst_Qty);
							if (!Production.save()) {
								isCommit = false;
								info = info + " T_Production Data not Saved\n";
							} else {
								if (m_t_production_ID <= 0) {
									m_t_production_ID = Production.getT_ProductionData_ID();
								}
							}
							TotalQty = TotalQty.add(internalUseQty1);
						}
					}

					// ======================update issue product
					HashMap totalTempData_issue = new HashMap();
					boolean isPackagedExists = false;
					int t_production_ID = 0;
					for (int k = 0; k < packagingMaterialList.size() && isCommit; k++) {
						Vector line = (Vector) packagingMaterialList.get(k);
						int main_product_ID = (Integer) line.get(0);
						WNumberEditor qtyField = (WNumberEditor) line.get(1);
						BigDecimal issueQty = (BigDecimal) qtyField.getValue();
						MProduct product = new MProduct(Env.getCtx(), main_product_ID, null);
						int bom_product_ID = (Integer) line.get(2);

						int t_issue_ID = (Integer) line.get(3);
						t_production_ID = (Integer) line.get(4);

						if (t_issue_ID > 0) {
							X_T_Product_Issue issueline = new X_T_Product_Issue(Env.getCtx(), t_issue_ID,
									get_TrxName());
							// issueline.setT_ProductionData_ID(m_t_production_ID);
							// issueline.setM_Product_ID(main_product_ID);
							issueline.setQty(issueQty);
							// issueline.setBOM_Product_ID(bom_product_ID);
							if (!issueline.save()) {
								isCommit = false;
								info = info + " Packaged material not updated;";
							}

						} else {

							if (issueQty.compareTo(Env.ZERO) == 1) {
								X_T_Product_Issue issueline = new X_T_Product_Issue(Env.getCtx(), 0, get_TrxName());
								issueline.setT_ProductionData_ID(m_t_production_ID);
								issueline.setM_Product_ID(main_product_ID);
								issueline.setQty(issueQty);
								issueline.setBOM_Product_ID(bom_product_ID);
								if (!issueline.save()) {
									isCommit = false;
									info = info + " Packaged material not saved;";
								}
							}
						}

						// ===== 19 mar 2024
						if (issueQty.compareTo(Env.ZERO) == 1) {
							isPackagedExists = true;
							if (totalTempData_issue.containsKey(main_product_ID)) {
								BigDecimal qty2 = (BigDecimal) totalTempData_issue.get(main_product_ID);
								qty2 = qty2.add(issueQty);

								totalTempData_issue.put(main_product_ID, qty2);
							} else {
								totalTempData_issue.put(main_product_ID, issueQty);
							}
						}
						// end
					}

					// ====update T_ProductionDatatable
					if (isCommit) {
						boolean isupdated = update_unprocedded_m_chickprod_unhatched(); // 01 Jan 11
						if (isupdated == false) {
							isCommit = false;
							info = info + "T_ProductionData not Updated";
						}
					}

					//////////////////////////////////////////////////////////////////////////////////
					// check box consumption
					if (isPackagedExists) {
						if (packagedConsumedlistbyUser.size() <= 0) {
							isCommit = false;
							info = info + "Packaged Materials Qty not found";
						}
						if (totalTempData_issue.size() <= 0) {
							isCommit = false;
							info = info + "Packaged Materials Qty not found";
						}
						if (packagedConsumedlistinTrx.size() <= 0) {
							isCommit = false;
							info = info + "Packaged Materials Qty not found";
						}
					}

					Set entries2 = packagedConsumedlistbyUser.entrySet();
					Iterator it2 = entries2.iterator();
					while (it2.hasNext() && isCommit) {
						Map.Entry entry = (Map.Entry) it2.next();

						int prod_ID = (Integer) entry.getKey();
						BigDecimal qty = (BigDecimal) entry.getValue();
						MProduct mp = new MProduct(Env.getCtx(), prod_ID, get_TrxName());

						System.out.println("packagedConsumedlistbyUser: " + prod_ID + " , " + qty);

						if (packagedConsumedlistinTrx.containsKey(prod_ID)) {
							BigDecimal qty2 = (BigDecimal) packagedConsumedlistinTrx.get(prod_ID);

							if (qty2.compareTo(qty) != 0) {
								isCommit = false;
								info = info + "Packaged Materials Qty mismatched. " + " \nProduct [" + mp.getValue()
										+ "_" + mp.getName() + "] " + " \n Qty by User: " + qty + " \n Qty in Trx: "
										+ qty2;
							}
							// System.out.println("packagedConsumedlistinTrx: "+prod_ID+" , "+qty2);

						} else {
							isCommit = false;
							info = info + "Packaged Materials not found/Consumed. " + " \nProduct [" + mp.getValue()
									+ "_" + mp.getName() + "] ";
						}
					}

					// check box consumption from temp table //===== 19 mar 2024
					Set entries3 = totalTempData_issue.entrySet();
					Iterator it3 = entries3.iterator();
					while (it3.hasNext() && isCommit) {
						Map.Entry entry = (Map.Entry) it3.next();

						int prod_ID = (Integer) entry.getKey();
						BigDecimal qty = (BigDecimal) entry.getValue();
						MProduct mp = new MProduct(Env.getCtx(), prod_ID, get_TrxName());

						System.out.println("packagedConsumedlistbyUser: " + prod_ID + " , " + qty);

						if (packagedConsumedlistinTrx.containsKey(prod_ID)) {
							BigDecimal qty2 = (BigDecimal) packagedConsumedlistinTrx.get(prod_ID);

							if (qty2.compareTo(qty) != 0) {
								isCommit = false;
								info = info + "Packaged Materials Qty mismatched. " + " \nProduct [" + mp.getValue()
										+ "_" + mp.getName() + "] " + " \n Qty by User: " + qty + " \n Qty in Trx: "
										+ qty2;
							}

						} else {
							isCommit = false;
							info = info + "Packaged Materials not found/Consumed. " + " \nProduct [" + mp.getValue()
									+ "_" + mp.getName() + "] ";
						}
					}

					// end

					// isCommit=false;
					// ============iscommit
					if (isCommit == true) {
						trx.commit();
						isSave = true;

						if (mfgDoc.length() > 1) {

							FDialog.info(m_WindowNo, form, "<br>" + info + "\nMFG: " + mfgDoc);
						} else {
							FDialog.info(m_WindowNo, form, "<br>" + info);
						}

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
		System.out.println("start:" + start + "\n==End:" + end);
	}

	private int getBomProduct(int M_Product_ID1) {

		int m_product_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " select coalesce(bom.m_product_id,0) from PP_Product_BOMLine line "
				+ "  join PP_Product_BOM bom on(line.PP_Product_BOM_ID= bom.PP_Product_BOM_ID) "
				+ " where line.m_product_id = " + M_Product_ID1 + " and bom.ad_client_id= " + AD_Client_ID
				+ " and bom.isActive ='Y'   and line.isActive ='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
				" FROM M_StorageOnHand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+
				// get data by organization and location
				" WHERE " +
				// "s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+"" +
				"s.AD_Org_ID=" + AD_Org_ID + " AND s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID="
				+ AD_Client_ID + " " + " and s.M_AttributeSetInstance_ID >0 " +

				// get filter by product category Bird
				" and p.M_Product_ID in" + "(" + " select m_product_id from m_product p,m_product_category pc"
				+ " where " + " p.m_product_category_id =pc.m_product_category_id and"
				+ " pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Egg' and ad_client_id="
				+ AD_Client_ID + " )" + " )" +
				// quantity can not be zero
				// " AND (s.QtyOnHand-s.QtyReserved)!=0 " +//19 Aug 09
				"order by p.Value");

		System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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

		packagedConsumedlistinTrx.clear();
		packagedConsumedlistbyUser.clear();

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
			if (availableqty.compareTo(issueQty) < 0) {
				shortage_msg = "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>"
						+ "\nProduct: " + product1.getValue() + "-" + product1.getName() + "" + "\nAvailable Qty: "
						+ availableqty + " \nConsume Qty: " + issueQty + "";
				break;
			}

			// if(issueQty.compareTo(Env.ZERO) == 1) {

			if (packagedConsumedlistbyUser.containsKey(main_product_ID)) {
				BigDecimal consQty = (BigDecimal) packagedConsumedlistbyUser.get(main_product_ID);
				consQty = consQty.add(issueQty);

				packagedConsumedlistbyUser.put(main_product_ID, consQty);
			} else {
				packagedConsumedlistbyUser.put(main_product_ID, issueQty);
			}
			// }

			System.out.println("packagedConsumedlistbyUser : " + packagedConsumedlistbyUser);

		}
		return shortage_msg;
	}

	private int getGStoreLoc(int ad_warehouse_id) {

		int loc_ID = 0;

		String sql = "SELECT coalesce( m_Locator_ID ,0) " + " FROM M_Locator loc" + "  WHERE loc.M_WareHouse_ID ="
				+ ad_warehouse_id + "  AND loc.value like '%-GStore%' " + " AND loc.AD_Client_ID=" + AD_Client_ID;

		System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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

	private BigDecimal getAvailableQty(int aD_Org_ID, int m_Locator_ID, int main_product_ID) {
		BigDecimal qty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("SELECT (coalesce( sum(s.qtyonhand) ,0)) AS QtyAvailable" + " FROM M_StorageOnHand s"
		// + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
		// + " JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
		// + " JOIN M_AttributeSetInstance asi ON
		// (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE " + "s.AD_Org_ID=" + aD_Org_ID + " AND s.AD_Client_ID=" + AD_Client_ID + " "
				+ " AND s.M_Locator_ID=" + m_Locator_ID + " and s.M_Product_ID =" + main_product_ID
				+ " and s.M_AttributeSetInstance_ID >0 " +
				// "order by p.Value"
				"");

		System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
			pstmt = DB.prepareStatement(sql, get_TrxName());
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
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
			pstmt = DB.prepareStatement(sql, get_TrxName());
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
					" AND T_Date <= '" + movementDate + "'" + " AND processed='N'" + " AND m_product_id=" + product_id
					+ " AND m_attributesetinstance_id=" + m_attributesetInsFromId + " ORDER BY T_Date,Flock";

			System.out.println("getInternalUseQty sql2" + sql);
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
				String sql = "" + " UPDATE  " + " T_ProductionData  " + " SET" + " Processed= 'Y' " + " " // 05 Jan 11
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
				desc = desc + "_" + DateTrx.toString().substring(0, 10);

				MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0,
						get_TrxName());
				mAttributeSetInstance1.setAD_Org_ID(AD_Org_ID);
				mAttributeSetInstance1.setDescription(desc);
				mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
				mAttributeSetInstance1.setGuaranteeDate(DateTrx);
				// mAttributeSetInstance1.save();
				if (mAttributeSetInstance1.save()) {
					M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();
				} else {
					M_AttributeSetInstance_ID = 0;
				}

			} else {
				MAttribute[] attributes = mAttributeSet.getMAttributes(true);
				Vector v = asiList(mAttributeSet.getM_AttributeSet_ID(), attributeOf_000_ID, get_TrxName());
				// System.out.println("v:::"+v);
				// String desc2=(String)v.get(0);
				ArrayList vList = (ArrayList) v.get(1);
				desc = desc + "_" + (String) v.get(0);

				MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0,
						get_TrxName());
				mAttributeSetInstance1.setAD_Org_ID(AD_Org_ID);
				mAttributeSetInstance1.setDescription(desc);
				mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
				// mAttributeSetInstance1.save();
				// M_AttributeSetInstance_ID =
				// mAttributeSetInstance1.getM_AttributeSetInstance_ID();
				if (mAttributeSetInstance1.save()) {
					M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();
				} else {
					M_AttributeSetInstance_ID = 0;
				}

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
					mAttributeInstance1.setAD_Org_ID(AD_Org_ID);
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
					// mAttributeInstance1.save();
					if (mAttributeSetInstance1.save()) {
						M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();
					} else {
						M_AttributeSetInstance_ID = 0;
					}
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
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trxName);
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

	private int get_S_Resource_IDcnt(int prodid) {// () {
		int resource_id = 0;
		// String sql = "select s_resource_id from pp_product_planning where value
		// ='Bird Production Plant'";
		int cnt = 0;
		String sql = "select s_resource_id from pp_product_planning where m_product_id =" + prodid;
		PreparedStatement pstmt = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				resource_id = rs.getInt(1);
				cnt++;
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		return cnt;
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

		String sql = " select bom.m_productbom_id,p.value from t_M_Product_BOM bom join m_product p "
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
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
		form.appendChild(addButton);
		xtaProdMainPanel.setStyle(" font-style:oblique;position:absolute; top:75%;height: 22%;overflow:auto;");

		// if (finalSelectedList.size() > 0) {
		xtaProdSubPanel.setStyle(" font-style:oblique;position:absolute;overflow:auto;");

		xtaProdSubPanel.appendChild(xtraproductLayout);
		xtaProdMainPanel.appendChild(xtaProdSubPanel);
		reloadproduct();

		// }
	}

	private void reloadproduct() {

		xtraproductRow = xtraproductRows.newRow();
		xtraproductRow.setStyle("background-color:  #b3e5fc ;font-weight:bold");
		xtraproductRow.appendCellChild(new Label("Product"), 2);
		xtraproductRow.appendCellChild(new Label("Availbale Qty(GStore) "), 1);
		xtraproductRow.appendCellChild(new Label("Consume Qty"), 1);

		for (int i = 0; i < packagingMaterialList.size(); i++) {

			Vector line = (Vector) packagingMaterialList.get(i);
			int main_product_ID = (Integer) line.get(0);
			MProduct Pproduct = new MProduct(Env.getCtx(), main_product_ID, null);
			WNumberEditor qtyField = (WNumberEditor) line.get(1);
			// qtyField.setValue("0");
			int G_StoreLoc_ID = getGStoreLoc(ad_warehouse_id);
			BigDecimal availableqty = getAvailableQty(AD_Org_ID, G_StoreLoc_ID, main_product_ID);
			// BigDecimal availableqty = getAvailableQty(AD_Org_ID, M_Locator_ID,
			// main_product_ID);

			xtraproductRow = xtraproductRows.newRow();
			xtraproductRow.setStyle("font-weight:bold");
			xtraproductRow.appendCellChild(new Label(Pproduct.getValue() + "_" + Pproduct.getName()), 2);
			xtraproductRow.appendCellChild(new Label("" + availableqty), 1);
			xtraproductRow.appendCellChild(qtyField.getComponent(), 1);

			int bom_ID = (Integer) line.get(2);
			if (packagedMaterialInputList.containsKey(bom_ID)) {

				ArrayList data = (ArrayList) packagedMaterialInputList.get(bom_ID);
				data.add(line);
				packagedMaterialInputList.put(bom_ID, data);
			} else {
				ArrayList data = new ArrayList();
				data.add(line);
				packagedMaterialInputList.put(bom_ID, data);
			}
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
				+ "and m_product_ID in " + " ( SELECT  s.M_Product_ID FROM T_productiondata s"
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

				" AND s.AD_Client_ID=" + AD_Client_ID + " and s.description like 'ChickProduction' "
				+ " and s.isprocessed ='N' " + "and s.isactive ='Y' "
				+ " AND  (s.Qty) > 0 and  s.M_AttributeSetInstance_ID>0"
				+ " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID,"
				+ " s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID," + "asi.description,s.T_productiondata_ID )"
				+ "order by type " + ") main " + "order by type";// 17 June 09

		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "--Select--"));
		int cnt = 1;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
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

	String temp_ID = "";

	public ArrayList gettempData(int AD_Org_ID, int M_Locator_ID) {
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
				temp_ID = "";
				sql = new StringBuffer("");
				sql.append("SELECT" + " s.M_Product_ID,p.Value,p.Name," + // 1,2,3
						" s.M_Locator_ID, " + // 4
						" sum(coalesce( s.qty ,0)) AS QtyAvailable," + // 2 19 Nov 09
						" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" + // 6,7,8
						// " ,split_part(asi.description,'_',3)" + // 9
						",s.T_productiondata_ID,s.t_Date " + " FROM T_productiondata s"
						+ " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
						+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
						+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
						+
						// get data by organization and location
						" WHERE   s.M_Locator_ID=" + M_Locator_ID + "" +
						// get filter by product category Bird
						" and s.M_Product_ID=ANY(array(" + " select m_product_id from m_product p" + " where "
						+ " p.m_product_category_id in (WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ("
						+ " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Egg' and ad_client_id="
						+ AD_Client_ID + "" + " UNION"
						+ " SELECT pc.m_product_category_id, pc.m_product_category_parent_id"
						+ " FROM included_m_product_category pcr, m_product_category pc"
						+ " WHERE pc.m_product_category_parent_id = pcr.m_product_category_id)"
						+ " SELECT m_product_category_id" + " FROM included_m_product_category))::numeric[])" +

						" AND s.AD_Client_ID=" + AD_Client_ID + " " + eggGradeQueryExt
						+ " and s.description like 'ChickProduction' " + " and s.isprocessed ='N' "
						+ "and s.isactive ='Y' "
						+ " AND  (s.Qty-coalesce(s.UsageQuantity,0)) > 0 and  s.M_AttributeSetInstance_ID>0"
						+ " group by p.Value,p.Name,s.M_Product_ID,s.M_Locator_ID,"
						+ " s.t_Date,s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description,s.T_productiondata_ID"
						+ ///////////// my
						///////////// adddd
						"");

				System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
				log.fine("InvSQL=" + sql.toString());
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					ResultSet rs = pstmt.executeQuery();
					while (rs.next()) {
						Vector<Object> line = new Vector<Object>();
						line.add(new Boolean(false)); // line0-Selection===================0
						KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
						line.add(pp); // ===========line1[product key pair]
						line.add(rs.getString(8)); // 2-attrib from //=================line2[attrib set from]
						// line.add(rs.getString(5)); // 3-Qty available
						// //================line3[available qty]
						line.add(rs.getBigDecimal(5).setScale(0).toString()); // 3-Qty available
																				// //================line3[available
																				// qty]
						line.add(rs.getString(6)); // =================line4[attrib set from id]
						line.add(rs.getString(9)); // =================line5[Egg Grade]
						line.add(rs.getTimestamp(10));
						data.add(line);

						// 18 June 09
						int productId = rs.getInt(1);
						String attributesetInstanceFromId = rs.getString(6);
						productIDList.add("" + productId);
						attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);
						String eggGrade = rs.getString(9);
						// eggGradeList.add(eggGrade);

						if (temp_ID.length() > 1) {
							temp_ID = temp_ID + "," + rs.getString(9);
						} else {
							temp_ID = rs.getString(9);
						}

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
			temp_ID = "";
			sql = new StringBuffer("");
			sql.append("SELECT" + " s.M_Product_ID,p.Value,p.Name," + // 1,2,3
					" s.M_Locator_ID, " + // 4
					" sum(coalesce( s.qty ,0)) AS QtyAvailable," + // 2 19 Nov 09
					" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" + // 6,7,8
					// " ,split_part(asi.description,'_',3)" + // 9
					",s.T_productiondata_ID,s.t_Date " + " FROM T_productiondata s"
					+ " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
					+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
					+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
					+
					// get data by organization and location
					" WHERE  s.M_Locator_ID=" + M_Locator_ID + "" +
					// get filter by product category Bird
					" and s.M_Product_ID=ANY(array(" + " select m_product_id from m_product p" + " where "
					+ " p.m_product_category_id in (WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ("
					+ " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Egg' and ad_client_id="
					+ AD_Client_ID + "" + " UNION" + " SELECT pc.m_product_category_id, pc.m_product_category_parent_id"
					+ " FROM included_m_product_category pcr, m_product_category pc"
					+ " WHERE pc.m_product_category_parent_id = pcr.m_product_category_id)"
					+ " SELECT m_product_category_id" + " FROM included_m_product_category))::numeric[])" +

					" AND s.AD_Client_ID=" + AD_Client_ID + " " + eggGradeQueryExt
					+ " and s.description like 'ChickProduction' " + " and s.isprocessed ='N' " + "and s.isactive ='Y' "
					+ " AND  (s.Qty-coalesce(s.usagequantity,0)) > 0 and  s.M_AttributeSetInstance_ID>0"
					+ " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID,"
					+ " s.t_Date,s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description,s.T_productiondata_ID"
					+ ///////////// my
					///////////// adddd
					"");

			System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
			log.fine("InvSQL=" + sql.toString());
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					Vector<Object> line = new Vector<Object>();
					line.add(new Boolean(false)); // line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
					line.add(pp); // ===========line1[product key pair]
					line.add(rs.getString(8)); // 2-attrib from //=================line2[attrib set from]
					// line.add(rs.getString(5)); // 3-Qty available
					// //================line3[available qty]
					line.add(rs.getBigDecimal(5).setScale(0).toString()); // 3-Qty available
																			// //================line3[available qty]
					line.add(rs.getString(6)); // =================line4[attrib set from id]
					line.add(rs.getString(9)); // =================line5[Egg Grade]
					line.add(rs.getTimestamp(10));
					data.add(line);

					// 18 June 09
					int productId = rs.getInt(1);
					String attributesetInstanceFromId = rs.getString(6);
					productIDList.add("" + productId);
					attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);
					String eggGrade = rs.getString(9);
					// eggGradeList.add(eggGrade);

					if (temp_ID.length() > 1) {
						temp_ID = temp_ID + "," + rs.getString(9);
					} else {
						temp_ID = rs.getString(9);
					}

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

	private void addDisplay(Vector productLine) {

		int productId = 0;
		String attributesetInstanceFrom = "";
		String availableQty = "";
		String attributesetInstanceFromId = "";
		String eggGrade = "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();
		attributesetInstanceFrom = (String) productLine.get(2);

		attributesetInstanceFromId = (String) productLine.get(4);
		Integer temp_ID = Integer.valueOf(productLine.get(5) + "");
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		//BigDecimal avalQty = (BigDecimal) productLine.get(4);;//getAvalQty(AD_Org_ID, M_Locator_ID, productId,
				//Integer.valueOf(attributesetInstanceFromId));
		availableQty = (String) productLine.get(3);

		// (String) productLine.get(3);

		m_tempIDList.add(temp_ID);
		X_T_ProductionData tinfo = new X_T_ProductionData(Env.getCtx(), temp_ID, get_TrxName());

		productRow = productRows.newRow();
		if (m_productLine % 3 == 0)
			productRow.setStyle("background-color: #f5f0e6 ;color:#e6e8fa; border:1%");
		else if (m_productLine % 3 == 1)
			productRow.setStyle("background-color: #f8f4ff ;color:#fafafa; border:1%");
		else
			productRow.setStyle("background-color: #f1f8e9 ;color:#fafafa; border:1%");

		m_productLine++;
		// select
		boolean selected = false;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		cb.setEnabled(false);
		productRow.appendCellChild(cb, 1);

		String batchNo = tinfo.getBatchNo();
		Label label = new Label(batchNo);
		label.setTooltiptext("T_ProductionData_ID" + temp_ID);
		productRow.appendCellChild(label, 1);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getValue();
		m_productList.add(new Integer(M_Product_ID));

		if (!listedProductList.contains(M_Product_ID)) {
			listedProductList.add(M_Product_ID);
		}

//		String movDate = "";
//		Timestamp nextMovDate = null;
//
//		if (!hasDateMap1) {
//			dateMap1 = new HashMap();
//			dateMap1 = getmovementInfoForSowingSetterDate();
//			hasDateMap1 = true;
//		} else {
//			// System.out.println("addDisplay-------ELSE-------hasDateMap1:"+hasDateMap1);
//		}
//
//		String key = M_Product_ID + "-" + attributesetInstanceFromId;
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
//		movDate = tinfo.getT_Date().toString().substring(0, 10);
//		Label datelabel = new Label(movDate);
//		datelabel.setTooltiptext(tooltiptext);
//		productRow.appendCellChild(datelabel, 2);

		// add product Name
		label = new Label(productName);
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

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

		// add attrib from
		Label labelAttributesetInstanceFrom = new Label(attributesetInstanceFrom);
		labelAttributesetInstanceFrom.setTooltiptext("" + attributesetInstanceFromId);
		// productRow.appendCellChild(labelAttributesetInstanceFrom, 3);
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
		if (tinfo.getFemaleAQty().compareTo(Env.ZERO) == 1) {
			m_chick_Female_A_Qty.setValue("" + tinfo.getFemaleAQty());
			m_chick_Female_A_Qty.setEnabled(true);
		}

		Textbox m_chick_Female_BP_Qty = new Textbox();
		m_chick_Female_BP_Qty.setValue("0");
		m_chick_Female_BP_Qty.setWidth("50px");
		m_chick_Female_BP_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Female_BP_Qty, 2);
		m_chick_Female_BP_QtyList.add(m_chick_Female_BP_Qty);
		if (tinfo.getFemaleBPQty().compareTo(Env.ZERO) == 1) {
			m_chick_Female_BP_Qty.setValue("" + tinfo.getFemaleBPQty());
			m_chick_Female_BP_Qty.setEnabled(true);
		}

		Textbox m_chick_Female_B_Qty = new Textbox();
		m_chick_Female_B_Qty.setValue("0");
		m_chick_Female_B_Qty.setWidth("50px");
		m_chick_Female_B_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Female_B_Qty, 2);
		m_chick_Female_B_QtyList.add(m_chick_Female_B_Qty);
		if (tinfo.geFemaleBQty().compareTo(Env.ZERO) == 1) {
			m_chick_Female_B_Qty.setValue("" + tinfo.geFemaleBQty());
			m_chick_Female_B_Qty.setEnabled(true);
		}

		Textbox m_chick_Male_A_Qty = new Textbox();
		m_chick_Male_A_Qty.setValue("0");
		m_chick_Male_A_Qty.setWidth("50px");
		m_chick_Male_A_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Male_A_Qty, 2);
		m_chick_Male_A_QtyList.add(m_chick_Male_A_Qty);
		if (tinfo.getMaleAQty().compareTo(Env.ZERO) == 1) {
			m_chick_Male_A_Qty.setValue("" + tinfo.getMaleAQty());
			m_chick_Male_A_Qty.setEnabled(true);
		}

		Textbox m_chick_Male_BP_Qty = new Textbox();
		m_chick_Male_BP_Qty.setValue("0");
		m_chick_Male_BP_Qty.setWidth("50px");
		m_chick_Male_BP_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Male_BP_Qty, 2);
		m_chick_Male_BP_QtyList.add(m_chick_Male_BP_Qty);
		if (tinfo.getMaleBPQty().compareTo(Env.ZERO) == 1) {
			m_chick_Male_BP_Qty.setValue("" + tinfo.getMaleBPQty());
			m_chick_Male_BP_Qty.setEnabled(true);
		}

		Textbox m_chick_Male_B_Qty = new Textbox();
		m_chick_Male_B_Qty.setValue("0");
		m_chick_Male_B_Qty.setWidth("50px");
		m_chick_Male_B_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_Male_B_Qty, 2);
		m_chick_Male_B_QtyList.add(m_chick_Male_B_Qty);
		if (tinfo.getMaleBQty().compareTo(Env.ZERO) == 1) {
			m_chick_Male_B_Qty.setValue("" + tinfo.getMaleBQty());
			m_chick_Male_B_Qty.setEnabled(true);
		}

		Textbox m_chick_A_COM_Qty = new Textbox();
		m_chick_A_COM_Qty.setValue("0");
		m_chick_A_COM_Qty.setWidth("50px");
		m_chick_A_COM_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_A_COM_Qty, 2);
		m_chick_A_COM_QtyList.add(m_chick_A_COM_Qty);
		if (tinfo.getAComQty().compareTo(Env.ZERO) == 1) {
			m_chick_A_COM_Qty.setValue("" + tinfo.getAComQty());
			m_chick_A_COM_Qty.setEnabled(true);
		}

		Textbox m_chick_BP_COM_Qty = new Textbox();
		m_chick_BP_COM_Qty.setValue("0");
		m_chick_BP_COM_Qty.setWidth("50px");
		m_chick_BP_COM_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_BP_COM_Qty, 2);
		m_chick_BP_COM_QtyList.add(m_chick_BP_COM_Qty);
		if (tinfo.getBPComQty().compareTo(Env.ZERO) == 1) {
			m_chick_BP_COM_Qty.setValue("" + tinfo.getBPComQty());
			m_chick_BP_COM_Qty.setEnabled(true);
		}

		Textbox m_chick_B_COM_Qty = new Textbox();
		m_chick_B_COM_Qty.setValue("0");
		m_chick_B_COM_Qty.setWidth("50px");
		m_chick_B_COM_Qty.setEnabled(selected);
		productRow.appendCellChild(m_chick_B_COM_Qty, 2);
		m_chick_B_COM_QtyList.add(m_chick_B_COM_Qty);
		if (tinfo.getBComQty().compareTo(Env.ZERO) == 1) {
			m_chick_B_COM_Qty.setValue("" + tinfo.getBComQty());
			m_chick_B_COM_Qty.setEnabled(true);
		}

		///////////////////////////////////////////////
		// add chick_C_Qty
		Textbox chick_C_Qty = new Textbox();
		chick_C_Qty.setValue("0");
		chick_C_Qty.setWidth("50px");
		// chick_C_Qty.setEnabled(selected);
		productRow.appendCellChild(chick_C_Qty, 2);
		m_chick_C_QtyList.add(chick_C_Qty);
		if (tinfo.getChickC().compareTo(Env.ZERO) == 1) {
			chick_C_Qty.setValue("" + tinfo.getChickC());
			chick_C_Qty.setEnabled(true);
		}
		// add egg_unhatched_Qty
		Textbox egg_Unhatched_Qty = new Textbox();
		egg_Unhatched_Qty.setValue("0");
		egg_Unhatched_Qty.setWidth("50px");
		// egg_Unhatched_Qty.setEnabled(selected);
		productRow.appendCellChild(egg_Unhatched_Qty, 2);
		m_egg_Unhatched_QtyList.add(egg_Unhatched_Qty);
		if (tinfo.getUnhatchedQty().compareTo(Env.ZERO) == 1) {
			egg_Unhatched_Qty.setValue("" + tinfo.getUnhatchedQty());
			egg_Unhatched_Qty.setEnabled(true);
		}

		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
		d_selectionList.add(db);
		productRow.appendCellChild(db, 2);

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

	private BigDecimal getAvalQty(int AD_Org_ID, int M_Locator_ID, int productId, int attributesetInstanceFromId) {
		BigDecimal qty = Env.ZERO;
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		/// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable " + " FROM M_StorageOnHand s"
				+ " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+
				// get data by organization and location
				" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + "" + " AND s.M_Locator_ID=" + M_Locator_ID + "" +
				// get filter by product category Bird
				" and s.M_Product_ID = " + productId + " and s.M_AttributeSetInstance_ID = "
				+ attributesetInstanceFromId + " AND s.AD_Client_ID=" + AD_Client_ID + " "
				+ " AND  (s.QtyOnHand) > 0 and  s.M_AttributeSetInstance_ID>0"
				+ " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID,s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"
				+ ///////////// my adddd
				"");

		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1).setScale(0, BigDecimal.ROUND_FLOOR);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		System.out.println("data::" + data);
		return qty;

	}

	private int getBomProductID(int selected_product_ID) {

		int p_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "  select  coalesce(bom.M_Product_ID,0) " + "     from PP_Product_BOMLine ln "
				+ " join PP_Product_BOM bom on (bom.PP_Product_BOM_ID = ln.PP_Product_BOM_ID)   "
				+ " join M_Product prod on(bom.M_Product_ID = prod.M_Product_ID )"
				+ "  join m_product_category pc on(prod.m_product_category_id = pc.m_product_category_id)\n"
				+ "  where ln.M_Product_ID =" + selected_product_ID + "  and   lower(pc.name) not like '%egg%' " + " "
				+ "and ln.isActive='Y' and prod.isActive='Y' " + " and bom.isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				p_ID = rs.getInt(1);

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return p_ID;

	}

	private BigDecimal findCostFromUnhatchTable(int M_LocatorID, int M_Product_ID, int M_AttributeSetInstance_id) {
		BigDecimal totalCost = Env.ZERO;
		String sql = " select M_ChickProd_Unhatched_ID,coalesce(amount,0) from M_ChickProd_Unhatched " + "where"
				+ " hatcher_Id='" + M_LocatorID + "' and Processed='N' " + " and M_Product_ID=" + M_Product_ID
				+ " and  M_AttributeSetInstance_id=" + M_AttributeSetInstance_id;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched = new X_M_ChickProd_Unhatched(Env.getCtx(),
						rs.getInt(1), get_TrxName());
				x_M_ChickProd_Unhatched.setProcessed(true);
				if (!x_M_ChickProd_Unhatched.save()) {
					MProduct product = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
					info = info + "[<font color=red>" + " M_ChickProd_Unhatched not Updated. Product: "
							+ product.getValue() + "</font>]\n";
					isCommit = false;
				}
				totalCost = totalCost.add(rs.getBigDecimal(2));
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return totalCost;
	}

	private ArrayList product_AttributeIns_ID(int m_pro_ID, int ad_warehouseFrom_id, int m_locatorfrom_id) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1 = "";

		BigDecimal zero = Env.ZERO;

		// ===for bird
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		MProduct prod = new MProduct(Env.getCtx(), m_pro_ID, get_TrxName());
		String category = "";
		String datecheck = "";

		if (prod.getM_AttributeSet_ID() > 0) {
			datecheck = " and s.M_AttributeSetInstance_ID > 0 ";
		}
		// end
		sql = new StringBuffer("");
		sql.append("SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, " +
		// "coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// end) ,0) AS QtyAvailable " + //blocked on 25-04-2019
				"coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  " + // ====added on 25-04-2019 by Shusmita
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ "WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID + " and s.M_locator_ID = "
				+ m_locatorfrom_id + " AND s.M_Product_ID =" + m_pro_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id

				+ datecheck +
				// " and s.M_AttributeSetInstance_ID > 0 "+ //--Ayesha
				// " and s.qtyonhand!=0 "+
				"  and s.qtyonhand > 0 " +

				" group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
				+ "order by asi.guaranteedate");

		// System.out.println("getProductinfo
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(3).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));

					// System.out.println("order Product----------------------"+line);
					data.add(line);
				}

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	}
}
