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
 * 
 * @author	Muntasim Munim
 * @date	June 22 , 2010
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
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
import org.adempiere.webui.editor.WEditor;
//import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.editor.WViewExtraProductEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.ConvertToKg;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.compiere.model.X_T_ProductionData;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * unused packages
 * 
import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProductCategory;
import java.util.Enumeration;
import org.adempiere.webui.component.GridFactory;
 * */

/*
 * 
 *
 *  This WConvertToKg is for Broiler production(copied from WConvertCulllBirdInKg is for production firm)
 * 
 * 
 */
public class WConvertToKg extends ConvertToKg implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ZERO;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WConvertToKg.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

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
	private String m_trxName = null;

	////////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;

	/** Other parameters */
	String trxName = "KCnvrtToKg"; // 18 Nov 09
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	private ArrayList<WPAttributeEditor2> m_attributesetInsList = new ArrayList<WPAttributeEditor2>();
	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	/** Line Counter */
	private int m_productLine = 0;
	private ArrayList<Integer> m_attributesetInsFromList = new ArrayList<Integer>();
	private ArrayList<Integer> m_dayList1 = new ArrayList<Integer>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();

	/** List of Mov Qty quantities */
	private ArrayList<Textbox> m_BirdQtyList = new ArrayList<Textbox>();
	/** List of Egg quantities */
	private ArrayList<Textbox> CovertedList = new ArrayList<Textbox>();
	private ArrayList<Textbox> avgList = new ArrayList<Textbox>();
	private ArrayList<Textbox> meatList = new ArrayList<Textbox>();
	private ArrayList<String> flockList = new ArrayList<String>();

	private String info = "";

	HashMap extraproduct_hm = new HashMap();
	String productinPlanId_str = "";

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;
	Row productColRow = null;
	Panel parameterPanel = new Panel();

	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;
	ArrayList productList = new ArrayList();
	HashMap givenProductList_hm = new HashMap();
	////////////////////////////
	int statusID = 0;
	HashSet productIDList = new HashSet();
	HashSet attibuteSetInstanceIDList = new HashSet();

	HashMap isProductionOrderCreated = new HashMap();
	ArrayList productionOrderIDList = new ArrayList();
	HashSet flockIDList = new HashSet();
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	String versionNo = "v 3.0.0 beta 2010/07/04"; // 04 July 10 10.20 AM
	private WDateEditor dateField = new WDateEditor();
	private Label dateLabel = new Label("Conversion Date:");

	private ArrayList<Integer> m_dayList = new ArrayList<Integer>();

	//int Produced_M_Product_ID = 0;
	// private ArrayList<Integer> m_dayList = new ArrayList<Integer>();
	/////////////////////////////////////////////////////////////

	public WConvertToKg() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			// Top Selection Panel
			int StatusID = getStatusID();
			System.out.println("StatusID::" + StatusID);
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

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		if (flockList != null)
			flockList.clear();

		if (m_dayList != null)
			m_dayList.clear();

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Organization

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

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
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09

		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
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
		row1.setStyle("background-color:#FFF5EE");

		 //row1.appendCellChild(dateLabel,1);
		 //row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		// row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setStyle("width:200px");
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		 row1.appendCellChild(dateLabel,1);
		 row1.appendCellChild(dateField.getComponent(),2);
		locatorField.setStyle("width:200px");
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		// mainLayout
		// Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private void createSelectionPanel1() {
		orgLabel.setValue("Organization:");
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

		//row1.appendCellChild(dateLabel,1);
		//row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		// row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setStyle("width:200px");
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
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setStyle("width:200px");
		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		// mainLayout
		// Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel1

	/**************************************************************************
	 * Create Selection Panel
	 * 
	 * @param order
	 * @param invoice
	 * @param project
	 */

	private void createSelectionPanel2() {
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		// Caption caption = new Caption(Msg.translate(Env.getCtx(), "Location
		// Selection"));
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

		//row1.appendCellChild(dateLabel,1);
		//row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);

		// row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setStyle("width:200px");
		int wareHouseId = 0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() != -1) {
				wareHouseId = wareHouseKeyNamePair[i].getKey();
			}

		}
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setStyle("width:200px");
		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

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
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE  AD_Org_ID=" + orgId;
		;
		System.out.println("getWareHouses sql" + sql);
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
				+ " order by value";

		System.out.println("getLocators sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getLocators

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		log.config(": " + m_product);
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();

		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_dayList1.clear();
		m_BirdQtyList.clear();
		CovertedList.clear();
		// flockList.clear();
		m_dayList.clear();

		m_attributesetInsFromList.clear();
		extraproduct_hm.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		attibuteSetInstanceIDList.clear();// 20 June 09
		productIDList.clear();// 20 June 09
		productionOrderIDList.clear();// 21 June 09

		meatList.clear();
		avgList.clear();
		flockList.clear();

		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:60%; width:98%;  position:absolute;  overflow:auto;background:#F5F5F5");
		form.appendChild(grpSelectProd);
		// this.appendChild(confirmPanel);
		confirmPanel.setStyle("height:15%; width:20%; position:absolute; left:35%; top:90.2%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption("Products In Location");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0) {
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
		productList = this.getProductList(AD_Org_ID, M_Locator_ID);

		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();
			productColRow.setStyle("background-color:#FFEFD5");
			Label t = new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);
			t = new Label("W/D");
			t.setStyle("font-weight: bold;color:#666699");
			//productColRow.appendCellChild(t, 1);
			t = new Label("FLock");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);
			t = new Label("Bird");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);
			t = new Label("Week-Day");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);
			t = new Label("Available Bird Qty (Pcs)");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);
			t = new Label("To Convert Bird Qty (Pcs)");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);
			t = new Label("Converted Meat Qty (Kg)");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);
			t = new Label("Average Meat Qty(Kg)");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);
			

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:98%; width:98%; overflow:auto");
			productListPanel.appendChild(productLayout);
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addProductLine(productLine);
			}
			log.fine("#" + productList.size());
		}
	} // addBOMLines

	public ArrayList getProductList(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
				"SELECT" + " s.M_Product_ID, max(p.Value), max(p.Name), round(coalesce(sum( s.qtyonhand),0), 0) AS avlQty,"
						+ " round(sum(s.qtyonhand),0) as qtyonhand , s.M_AttributeSetInstance_ID, max(asi.description), split_part(asi.description,'_',1) as flock"
						+ " FROM M_StorageOnhand s" 
						+ " JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
						+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)"
						+ " WHERE" + " s.M_Locator_ID =  " + M_Locator_ID 
						+ " and s.m_product_id in(select m_product_id from m_product pp where pp.m_attributeset_id >0 )"
						+ " AND s.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "
						+ "	SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name IN( 'Bird','ParentBird') and ad_client_id = "
						+ AD_Client_ID + "			UNION "
						+ "	SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
						+ "	FROM included_m_product_category pcr, m_product_category pc "
						+ "	WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
						+ " SELECT m_product_category_id " + "		FROM included_m_product_category))::numeric[]) "
						+ " AND s.AD_Client_ID =" + AD_Client_ID + " AND s.AD_Org_ID = " + AD_Org_ID
						+ " AND s.M_AttributeSetInstance_ID >0 "
						+ " group by flock , s.M_Product_ID, s.M_AttributeSetInstance_ID, asi.description "
						+ " having sum(coalesce(s.qtyonhand ,0)) <> 0" + " order by max(p.Value)");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				System.out.println(pp);
				line.add(rs.getString(7)); // 2-attrib from //=================line2[attrib set from]
				line.add(rs.getBigDecimal(4).setScale(0)); // 3-Qty available //================line3[available qty]
				line.add(rs.getString(6)); // =================line4[attrib set from id]
				line.add("0"); // ===========line5[reserved qty]
				line.add(rs.getString(8)); // ===========line 6 flock

				data.add(line);

				int productId = rs.getInt(1);
				String attributesetInstanceFromId = rs.getString(6);
				productIDList.add("" + productId);
				attibuteSetInstanceIDList.add("" + attributesetInstanceFromId);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// System.out.println("data::"+data);
		return data;
	}

	public BigDecimal isAvailableProducts(int AD_Org_ID, int M_Locator_ID, int m_M_Product_ID,
			int M_AttributeSetInstance_ID1) {
		StringBuffer sql = new StringBuffer("");
		BigDecimal avalQty = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql.append(" SELECT" + " 	coalesce(sum( s.qtyonhand ),0) AS QtyAvailable" + // 2 19 Nov 09
				" 	FROM M_StorageOnhand s" + " WHERE " + " 	s.M_Locator_ID=" + M_Locator_ID
				+ " 	AND s.M_Product_ID=" + m_M_Product_ID + " 	AND s.M_AttributeSetInstance_ID ="
				+ M_AttributeSetInstance_ID1);

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				avalQty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// System.out.println("data::"+data);
		return avalQty;
	}

	/**
	 * Add ProductLine to this. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine) {
		int productId = 0;
		String flock = "";
		String availableQty = "";
		String attributesetInstanceFromId = "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();
		flock = (String) productLine.get(6);
		// availableQty=(String)productLine.get(3);
		availableQty = productLine.get(3).toString();
		attributesetInstanceFromId = (String) productLine.get(4);
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		MAttributeSet mAttributeSet = product.getAttributeSet();
//		 VPAttribute1 productAttribute=null;
		if (mAttributeSet != null) {
			mAttributeInstance = new MAttributeInstance(ctx, 0, null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		}

		if (product == null)
			return;

		addDisplay(product, flock, attributesetInstanceFromId, availableQty, mAttributeInstance);
	} // addProductLine

	/**
	 * Add Line to Display
	 * 
	 * @param parentM_Product_ID         parent product
	 * @param M_Product_ID               product
	 * @param attributesetInstanceFrom
	 * @param attributesetInstanceFromId
	 * @param availableQty               qty
	 * @paramm AttributeInstance
	 */
	String currentFlock = "";
	int BirdAge = 0;
	private void addDisplay(MProduct product, String flock, String attributesetInstanceFromId, String availableQty,
			MAttributeInstance mAttributeInstance) {

//		Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getValue();
		boolean isEnabled = false;
		if (productName != null && productName.endsWith("333")) {
			isEnabled = false;
			// cb.setEnabled(isEnabled);
			return;
		}
		String newName = "";
		try {
			newName = getNewName(productName, true,M_Product_ID);
		} catch (Exception e1) {
			e1.printStackTrace();
		}
		MProduct[] productList = MProduct.get(Env.getCtx(), "value='" + newName + "'", null);
		MProduct mProduct = null;
		int m_attr_id = Integer.valueOf(attributesetInstanceFromId).intValue();
		if (productList != null && productList.length > 0) {

		} else
			return;
		
		if (BirdAge == 0 || flock.compareTo(currentFlock) != 0) {
			currentFlock=flock;
			BirdAge =getage(productName, M_Product_ID, m_attr_id);
			if (BirdAge < 1) {
				info = " Bird Age Not Found For <br>Product (" + product.getValue() + ") " + product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				return;
			}
		}
		
		
		m_dayList1.add(BirdAge);
		/// std product
		productRow = productRows.newRow();

		m_productLine++;
		// select
		boolean selected = false;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);

		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		// add attrib from
		Label labelAttributesetInstanceFrom = new Label(flock);
		labelAttributesetInstanceFrom.setTooltiptext(attributesetInstanceFromId);
		productRow.appendCellChild(labelAttributesetInstanceFrom, 1);
		flockList.add(flock);
		m_attributesetInsFromList.add(Integer.valueOf(attributesetInstanceFromId).intValue());

		m_productList.add(new Integer(M_Product_ID));
		MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
		// add product Name
		Label label = new Label(productName);
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 1);
		
		Label day = new Label();
		day.setValue(((BirdAge / 7)) + "W - " + ((BirdAge % 7)) + "D"); // week.day
		day.setTooltip("Week/Day");
		productRow.appendCellChild(day, 1); // day

		// add avl Qty
		Label labelAvailableQty = new Label(availableQty);
		productRow.appendCellChild(labelAvailableQty, 1);
		m_AvlQtyList.add(availableQty);
		
		// add convertedToKg
		Textbox convertedKg = new Textbox();
		convertedKg.setValue("0");
		convertedKg.setEnabled(selected);
		convertedKg.setWidth("60px");
		/// convertedKg.setEnabled(isEnabled);
		convertedKg.addEventListener(Events.ON_OK, this);
		convertedKg.addEventListener(Events.ON_CHANGE, this);
		productRow.appendCellChild(convertedKg, 1);
		CovertedList.add(convertedKg);

		// add meatQty
		Textbox meat = new Textbox();
		meat.setValue("0");
		meat.setEnabled(selected);
		meat.setWidth("60px");
		// avg.setEnabled(isEnabled);
		meat.addEventListener(Events.ON_OK, this);
		meat.addEventListener(Events.ON_CHANGE, this);
		productRow.appendCellChild(meat, 1);
		meatList.add(meat);
				
		// add avg meatQty
		Textbox avg = new Textbox();
		avg.setValue("0");
		avg.setEnabled(selected);
		avg.setWidth("60px");
		productRow.appendCellChild(avg, 1);
		avgList.add(avg);

		BigDecimal a = new BigDecimal(availableQty);
		if (a.signum() != 1) {
			cb.setEnabled(false);
		}
	} // addDisplay

	private BigDecimal getStatQuantity(int m_Locator_ID, int ad_warehouse_id, int aD_Org_ID, int m_Product_ID,
			String flock, int attributesetInstanceFromId) {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal qty = Env.ZERO;

		String sql = "	select Qty " + "	from t_productiondata " + "	where ad_org_id=" + aD_Org_ID
				+ " and m_locator_id=" + m_Locator_ID + "	and description = 'MeatConversion' "
				+ "	and m_product_id = " + m_Product_ID + "	and flock= '" + flock.trim() + "'"
				+ "	and day=1  and m_attributesetinstance_id = " + attributesetInstanceFromId;

		System.out.println("sql" + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// converted

		sql = "	select sum(ConvertedBirdQty) " + "	from t_productiondata " + "	where ad_org_id=" + aD_Org_ID
				+ " and m_locator_id=" + m_Locator_ID + "	and description = 'MeatConversion' "
				+ "	and m_product_id = " + m_Product_ID + "	and flock= '" + flock.trim() + "'"
				+ "	 and m_attributesetinstance_id = " + attributesetInstanceFromId
				+ " group by  m_attributesetinstance_id  ";

		System.out.println("sql" + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = qty.subtract(rs.getBigDecimal(1));
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;

	}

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
			enableOK();

		} // JCheckBox or JRadioButton
		// OK
		else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();

			if (btnName != null && btnName.equals("btnOk")) {
				// isEntered=false;
				// 29 July 09
				if (isEntered) {
					//return;
				} else {
					isEntered = true;
				}
				String productName = "";
				MProduct product1 = null;
				Timestamp DateTrx = (Timestamp) dateField.getValue();
				String isPeriodOpen = isPeriodOpen(DateTrx);
				if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
					isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
					isEntered = false;// 29 July 09
					return;
				}
				// 04 June 09
				// validations
				int count_selected = 0;
				boolean isAtLeastOneSelected = false;
				int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
				m_qty = Env.ZERO;
				BigDecimal bird_qty = Env.ZERO;
				String selectedMsg = "";
				selectedMsg = "<br><b><font size=2><center>Confirm Meat Production Qty.<center></font></b>"+ "<table border='2'>"
						+ "<tr BGCOLOR='#87AFC7'>" + "<td><font size=1>Product</font></td>"
						+ "<td><font size=1>Bird Qty</font></td>" 
						+ "<td><font size=1>Meat Qty</font></td>"
						+ "</tr>";
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						count_selected++;
						isAtLeastOneSelected = true;

						// String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId = m_attributesetInsFromList.get(i);
						int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
						product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
						productName = product1.getValue();
						String newName = getNewName(productName, true,M_Product_ID1);
						MProduct[] productList2 = MProduct.get(Env.getCtx(), "value='" + newName + "'", null);
						if (productList2 != null && productList2.length > 0) {
							MProduct pro=productList2[0];
							//Produced_M_Product_ID=pro.get_ID();
							MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
							MAcctSchema as = acctschemas[0];
							if (pro.get_ID() > 1) {
								String costingMethod = pro.getCostingMethod(as);
								if (costingMethod == null) {
									throw new AdempiereException("No Costing Method For Product: " + pro.getValue()
											+ "-" + pro.getName());
								}
								if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
									throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "
											+ pro.getValue() + "-" + pro.getName());
								}
								int M_AttributeSet_ID = pro.getM_AttributeSet_ID();
								if (M_AttributeSet_ID < 1) {
									throw new AdempiereException(
											"M_AttributeSet_ID setup Not Found For Product: " + pro.getValue() + "-"
													+ pro.getName() + " <br> Please contact with IT dept.");
								}
								if (pro != null && pro.get_ID() > 1 && pro.isItem()) {
									BigDecimal cost = getCurrentcost(pro, null);
									if (cost.signum() != 1) {
										throw new AdempiereException(
												"Product Standard Cost (Cost Element=Material) Not found. Product: "
														+ pro.getValue() + "-" + pro.getName());
									}
								}
							}
							else {
								FDialog.error(m_WindowNo, form, "Error", "Meat Product not found for."+ product1.getValue() + "-" + product1.getName());
								isEntered = false;// 29 July 09
								return;
							}
						}
				
						MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
						MAcctSchema as = acctschemas[0];
						if (product1.get_ID() > 1) {
							String costingMethod = product1.getCostingMethod(as);
							if (costingMethod == null) {
								throw new AdempiereException("No Costing Method For Product: " + product1.getValue()
										+ "-" + product1.getName());
							}
							if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {
								throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "
										+ product1.getValue() + "-" + product1.getName());
							}
							int M_AttributeSet_ID = product1.getM_AttributeSet_ID();
							if (M_AttributeSet_ID < 1) {
								throw new AdempiereException(
										"M_AttributeSet_ID setup Not Found For Product: " + product1.getValue() + "-"
												+ product1.getName() + " <br> Please contact with IT dept.");
							}
							if (product1 != null && product1.get_ID() > 1 && product1.isItem()) {
								BigDecimal cost = getCurrentcost(product1, null);
								if (cost.signum() != 1) {
									throw new AdempiereException(
											"Product Standard Cost (Cost Element=Material) Not found. Product: "
													+ product1.getValue() + "-" + product1.getName());
								}
							}
						}
						BigDecimal birdQty = new BigDecimal((m_AvlQtyList.get(i)));
						BigDecimal convertedKg = new BigDecimal(((Textbox) CovertedList.get(i)).getValue());
						if (convertedKg.compareTo(Env.ZERO) <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "To Convert Bird Qty can not be less than/equal Zero .["
									+ product1.getName() + "-\n" + product1.getValue() + "" + "]");
							isEntered = false;// 29 July 09
							return;
						}
						if (convertedKg.compareTo(birdQty) > 0) {
							FDialog.error(m_WindowNo, form, "Error",
									"To Convert Bird Qty can not be greater than Available BirdQty .[" + product1.getName()
											+ "-\n" + product1.getValue() + "" + "]");
							isEntered = false;// 29 July 09
							return;
						}

						BigDecimal meatQty = new BigDecimal(((Textbox) meatList.get(i)).getValue());
						if (meatQty.compareTo(Env.ZERO) <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Converted Meat Qty can not be less than/equal Zero .["
									+ product1.getName() + "-\n" + product1.getValue() + "" + "]");
							isEntered = false;// 29 July 09
							return;
						}
						selectedMsg = selectedMsg + "<tr>" + "<td><font size=2>" + product1.getValue() + "-" + product1.getName() + "</font></td>"
								+ "<td><font size=2>" + convertedKg + "</font></td>" + "<td><font size=2>" + meatQty
								+ "</font></td>" 
								+ "</tr>";
						m_qty = m_qty.add(meatQty);
						bird_qty=bird_qty.add(convertedKg);
						BigDecimal avalQtyNow = isAvailableProducts(AD_Org_ID, M_Locator_ID, product1.get_ID(),
								m_attributesetInsFromId);
						if (avalQtyNow.compareTo(birdQty) == -1) {
							FDialog.error(m_WindowNo, form, "Error",
									"Bird Qty must be less than/equal BirdQty in shed." + "<br> Product ("
											+ product1.getValue() + ") " + product1.getName() + "<br> Available Qty : "
											+ avalQtyNow + "<br> Entered Qty  : " + birdQty + "<br> Shortage Qty :"
											+ avalQtyNow.subtract(birdQty));
							isEntered = false;
							return;
						}
						// end Rifat
					}
				}
				if (m_qty.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Total Meat qty less/equal Zero. ");
					isEntered = false;// 29 July 09
					return;
				}

				// if no row selected
				if (!isAtLeastOneSelected) {
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered = false;// 29 July 09
					return;
				}
				selectedMsg = selectedMsg + "<tr BGCOLOR='#48d229'>"+ "<td><font size=3>"
						+ "Total " + "</font></td>" 
						+ "<td><font size=2>" + bird_qty.setScale(2, RoundingMode.FLOOR) + "</font></td>"
						+ "<td><font size=2>" + m_qty.setScale(2, RoundingMode.FLOOR) + "</font></td>"
						+ "</tr>";
				selectedMsg = selectedMsg + "</table>";

				try {
					FDialog.ask(m_WindowNo, form, selectedMsg, new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {

									// 12 July 09
									if (!isSave) {
										isSave = cmd_save();

										String errMsg = "";// Muntasim 20 my 09
										try {
											System.out.println("isSave::" + isSave);
											if (isSave) {
												if (info != null && !info.equals("")) {
													if (info.contains("Error")) {
														// trx.rollback();
														// deleteAllRecords();
													}
												}
												try {
													SessionManager.getAppDesktop().closeActiveWindow();
												} catch (Exception e3) {
													System.out.println(
															"Active Desktop closing exception e3:::" + e3.getMessage());
												}
											} else {
												// FDialog.info(m_WindowNo, form, info);//
												try {
													SessionManager.getAppDesktop().closeActiveWindow();
												} catch (Exception e3) {	
													System.out.println(
															"Active Desktop closing exception e3:::" + e3.getMessage());
												}
											}
										} catch (Exception e11) {
											e11.printStackTrace();
											System.out.println("e11" + e11.getMessage());
											errMsg = "Error Production order is not complete[Exception].";
											if (trx != null)
												trx.rollback();
										} catch (Error err) {
											System.out.println("err" + err.getMessage());
											errMsg = "Error Production order is not complete [Exception].";
											if (trx != null)
												trx.rollback();
										} finally {
											// Muntasim 20 May 09
											if (trx != null)
												trx.close();
										}

										// Muntasim 20 May 09
										if (!errMsg.equals("")) {
											info = info + "\n" + errMsg;
										}

										if (info != null && !info.equals("")) {
											// FDialog.info(m_WindowNo, form, info);
										}
									} else {
										info = "Production Order Already Saved.";
										FDialog.info(m_WindowNo, form, info);
									}
									isEntered = false;// 29 July 09

								} catch (Exception e) {
									// TODO: handle exception
								}
							} else {
								isEntered = false;// 29 July 09
								return;
							}
						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
				}

			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			} else {
				String title = "ViewExtraProductEditor ";
				int WindowNo = m_WindowNo;
				HashMap extraproductHashMap = extraproduct_hm;
				String buttonName = btnName;
				int locatorId = M_Locator_ID;
				WViewExtraProductEditor WViewExtraProductEditor = new WViewExtraProductEditor(title, WindowNo,
						extraproductHashMap, buttonName, locatorId);
			}
		} else if (source == locatorField) {
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
				
				boolean processed = checkPreviousEntry(AD_Org_ID, M_Locator_ID, ad_warehouse_id);
				if (!processed) {
					FDialog.error(m_WindowNo, form, "Previous Entry for Egg Production Data Entry is not permitted yet.");
					return;
				}
				
				boolean processed1 = checkPreviousEntry1(AD_Org_ID, M_Locator_ID, ad_warehouse_id);
				if (!processed1) {
					FDialog.error(m_WindowNo, form, "Previous Entry for Growing Bird Data Entry is not permitted yet.");
					return;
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
		} else if (source instanceof Textbox) {
			if (meatList.contains(source)) {

				int loc = meatList.indexOf(source);

				BigDecimal convertedKg = new BigDecimal(((Textbox) CovertedList.get(loc)).getValue());
				BigDecimal meatQty = new BigDecimal(((Textbox) meatList.get(loc)).getValue());
				BigDecimal avgll=Env.ZERO;
				try {
					avgll = (meatQty.divide(convertedKg, 2, BigDecimal.ROUND_HALF_UP));
				} catch (Exception e2) {
					// TODO: handle exception
				}
				Textbox avgL = (Textbox) avgList.get(loc);
				avgL.setValue(""+avgll);

			}
			if (CovertedList.contains(source)) {
				int loc = CovertedList.indexOf(source);
				Textbox convertedKgbox = (Textbox) CovertedList.get(loc);
				BigDecimal convertedKg = new BigDecimal(((Textbox) CovertedList.get(loc)).getValue());
				convertedKgbox.setValue(""+convertedKg.setScale(0,RoundingMode.FLOOR));
				convertedKg=convertedKg.setScale(0,RoundingMode.FLOOR);
				BigDecimal meatQty = new BigDecimal(((Textbox) meatList.get(loc)).getValue());
				BigDecimal avg=Env.ZERO;
				try {
					avg = (meatQty.divide(convertedKg, 2, BigDecimal.ROUND_HALF_UP));
				} catch (Exception e2) {
					// TODO: handle exception
				}
				Textbox avgL = (Textbox) avgList.get(loc);
				avgL.setValue(""+avg);
				
				
			}

		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed
	private boolean checkPreviousEntry(int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean processedEntry = true;
		String sql = "select t.isProcessed ,t.day" + " from t_productiondata t  " + " where  t.ad_client_id= "
				+ AD_Client_ID + " and t.AD_Org_ID= " + AD_Org_ID + " and t.m_locator_id= " + M_Locator_ID
				+ " and t.description ='EggProductionDataEntry'";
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
	private boolean checkPreviousEntry1(int AD_Org_ID, int M_Locator_ID, int ad_warehouse_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean processedEntry = true;
		String sql = "select t.isProcessed ,t.day" + " from t_productiondata t  " + " where  t.ad_client_id= "
				+ AD_Client_ID + " and t.AD_Org_ID= " + AD_Org_ID + " and t.m_locator_id= " + M_Locator_ID
				+ " and t.description ='DailyProductionEntry'";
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

	private int getBomID(MProduct product1) {
		int m_product_id = 0;

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select bom.m_product_id , p.value from M_Product_BOM bom join m_product p "
				+ " on(p.m_product_id= bom.m_productbom_id)" + " where bom.m_productbom_id= " + product1.get_ID()
				+ " and bom.isactive ='Y' " + " and bom.ad_client_id =" + AD_Client_ID + " order by p.value";

		System.out.println("bomProductQueryList sql" + sql);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				m_product_id = rs.getInt(1);

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return m_product_id;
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
//		for (int i = 0; i < m_selectionList.size(); i++)
//		{
//			if (source == m_selectionList.get(i))
//			{
//				boolean selected = isSelectionSelected(source);
//				 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
//				 MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
//				 String productName=product1.getValue();
//				return;
//			}
//		}
		// log.log(Level.SEVERE, "not found - " + source);
		if (m_selectionList.contains(source)) {

			int loc = m_selectionList.indexOf(source);
			boolean selected = isSelectionSelected(source);
			Textbox convert = (Textbox) CovertedList.get(loc);
			Textbox avg = (Textbox) avgList.get(loc);
			Textbox meat = (Textbox) meatList.get(loc);

			convert.setEnabled(selected);
			//avg.setEnabled(selected);
			meat.setEnabled(selected);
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
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */
	private boolean cmd_save() throws Exception {
		save_Production();
		return isSave;
	} // cmd_save

	/*
	 * 
	 * Save the production
	 * 
	 */
	private void save_Production() throws Exception {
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
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			// Organization
			int AD_Org_ID = 0;
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			if (orgFieldvalue != null) {
				AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
			} else {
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
			} else {
			}
			try {
				trx = null;
				trx = Trx.get(Trx.createTrxName("MeatConvertion"), true);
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
					boolean isCommit = true;
					String productName = "";
					MProduct product1 = null;
					// start saving
					// for all product lines
					boolean isProductionCreated = false;
					MProduction mp = null;
					// int M_Production_ID=0;
					// System.out.println("m_selectionList.size():::"+m_selectionList.size());
					int productionPlanLine = 0;

					boolean produced = false;
					int M_ProductionPlan_ID = 0;
					int M_AttributeSetInstance_ID = 0;
					int Line = 0;
					for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
							product1 = new MProduct(Env.getCtx(), M_Product_ID1, get_TrxName());
							productName = product1.getValue();
							String newName = "";
							boolean isConvertToKg = true;
							newName = getNewName(productName, isConvertToKg,M_Product_ID1);
							Object m_attributesetInsValue = null;
							int m_attributesetInsFromId = m_attributesetInsFromList.get(i);
							MProduct[] productList2 = MProduct.get(Env.getCtx(), "value='" + newName + "'", get_TrxName());
							int Produced_M_Product_ID=0;
							M_AttributeSetInstance_ID = 0;
							if (productList2 != null && productList2.length > 0) 
							{
								MProduct pro=productList2[0];
								Produced_M_Product_ID=pro.get_ID();
							}
							// ---producced product's attribute
							if (M_AttributeSetInstance_ID <= 0 && m_attributesetInsFromId > 0
									&& Produced_M_Product_ID > 0) {

								MProduct produced_product = new MProduct(Env.getCtx(), Produced_M_Product_ID,get_TrxName());
								MAttributeSetInstance attributesetinstance_999 = new MAttributeSetInstance(Env.getCtx(),m_attributesetInsFromId, get_TrxName());
								String flock = "";
								int count = 0;
								if (attributesetinstance_999.getDescription() != null
										&& !attributesetinstance_999.getDescription().isEmpty()) {
									StringTokenizer st = new StringTokenizer(attributesetinstance_999.getDescription(),"_");

									while (st.hasMoreTokens()) {
										if (count == 0) {
											flock = st.nextToken();
											count++;
											break;
										}
									}
								}

								MAttributeSet mAttributeSet = produced_product.getAttributeSet();
								String desc = flock;

								if (M_AttributeSetInstance_ID <= 0 && mAttributeSet != null) {

									// batchNo
									if (mAttributeSet.isGuaranteeDate()) {
										desc = desc + "_" + DateTrx.toString().substring(0, 11);

										MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(
												Env.getCtx(), 0, null);
										mAttributeSetInstance1.setDescription(desc);
										mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
										mAttributeSetInstance1.setGuaranteeDate(DateTrx);
										mAttributeSetInstance1.save();
										M_AttributeSetInstance_ID = mAttributeSetInstance1
												.getM_AttributeSetInstance_ID();
									}
								}
								if (M_AttributeSetInstance_ID <= 0) {
									info = " Produced Product's AttributeSetInstance Not found/Created";
									isCommit = false;
								}
							}

							BigDecimal meatQty = new BigDecimal(((Textbox) meatList.get(i)).getValue());
							BigDecimal covertedToKg = new BigDecimal(((Textbox) CovertedList.get(i)).getValue());

							/// MProduct[] productList = MProduct.get
							/// (Env.getCtx(),"value='"+newName+"'",null);
							if (Produced_M_Product_ID > 0 && isCommit) {
								// MProduct mProduct= new M
								// int M_Product_ID=mProduct.getM_Product_ID();
								mp = null;
								int M_Production_ID = 0;
								if (isProductionOrderCreated.containsKey(DateTrx)) {
									mp = (MProduction) isProductionOrderCreated.get(DateTrx);
									M_Production_ID = mp.getM_Production_ID();
								} else {
									// save MProduction
									M_Production_ID = 0;
									mp = new MProduction(Env.getCtx(), M_Production_ID, get_TrxName());
									String productionName = "Production-" + now;
									mp.setName(productionName);
									mp.setMovementDate(DateTrx);
									mp.setIsCreated(true);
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
									isProductionOrderCreated.put(DateTrx, mp);
								}
								int lineCount = 0;

								M_ProductionPlan_ID=0;
								if (M_ProductionPlan_ID == 0 && isCommit) {
									// save MProductionPlan
									MProductionPlan mprodPlan = new MProductionPlan(Env.getCtx(), M_ProductionPlan_ID,
											get_TrxName());
									mprodPlan.setM_Production_ID(M_Production_ID);
									mprodPlan.setM_Product_ID(Produced_M_Product_ID);
									mprodPlan.setM_Locator_ID(M_Locator_ID);
									// m_qty =covertedToKg;
									mprodPlan.setProductionQty(meatQty);
									mprodPlan.setAD_Org_ID(AD_Org_ID);
									productionPlanLine = productionPlanLine + 10;
									mprodPlan.setLine(productionPlanLine);
									boolean isSaveProductionPlan = mprodPlan.save();
									if (isSaveProductionPlan == false) {
										info = "Error :Not Saved ProductionPlan";
										isCommit = false;
									}
									M_ProductionPlan_ID = mprodPlan.getM_ProductionPlan_ID();
									productinPlanId_str = productinPlanId_str + M_ProductionPlan_ID + ",";
								}
								// save MProductionLine
								// insert product to be produced--- 333
								MProductionLine mprodLine = null;
								if (isCommit && M_ProductionPlan_ID>1) {
									mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
									mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
									mprodLine.setM_Production_ID(mp.getM_Production_ID());
									mprodLine.setM_Product_ID(Produced_M_Product_ID);
									mprodLine.setM_Locator_ID(M_Locator_ID);
									mprodLine.setMovementQty(meatQty);
									mprodLine.setProcessed(false);
									mprodLine.setAD_Org_ID(AD_Org_ID);
									mprodLine.setDescription("M_Production_ID=" + M_Production_ID);
									mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID); // 05 Apr 10
									Line = Line + 10;
									mprodLine.setLine(Line);
									if (!mprodLine.save()) {
										info = "Error :Not Saved ProductionLine";
										isCommit = false;
									} 
								}
								if (isCommit && M_ProductionPlan_ID>1) {
									mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
									mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
									mprodLine.setM_Production_ID(mp.getM_Production_ID());
									mprodLine.setM_Product_ID(M_Product_ID1);
									mprodLine.setM_Locator_ID(M_Locator_ID);
									mprodLine.setMovementQty(covertedToKg.negate());
									mprodLine.setProcessed(false);
									mprodLine.setAD_Org_ID(AD_Org_ID);
									mprodLine.setDescription("M_Production_ID=" + M_Production_ID); // Muntasim 21 May 09
									mprodLine.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
									Line = Line + 10;
									mprodLine.setLine(Line);
									if (mprodLine.save()) {
										lineCount++;
									} else {
										info = "Error :Not Saved ProductionLine";
										isCommit = false;
									}
								}

								// ProductionLine--statistics

								String Flockinfo = flockList.get(i);
								//int day = m_dayList.get(i);
								BigDecimal avlQty = new BigDecimal(m_AvlQtyList.get(i));
								BigDecimal AvgMeatQty = new BigDecimal(((Textbox) avgList.get(i)).getValue());
								int day = m_dayList1.get(i);
								X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), 0, get_TrxName());
								Production.setT_Date(DateTrx);
								Production.setM_Product_ID(M_Product_ID1);
								Production.setQty(avlQty); // available
								Production.setAD_Org_ID(AD_Org_ID);
								Production.setDescription("MeatConversion");
								Production.setisProcessed(true);
								Production.setDay(day);
								Production.setM_Production_ID(M_Production_ID); //// ProductionID
								Production.setToatalMeatQty(meatQty); // meatqty
								Production.setConvertedBirdQty(covertedToKg); // converted
								Production.setAvgMeatQty(AvgMeatQty); // avgMeat
								Production.setFlock(Flockinfo);
								Production.setM_Locator_ID(M_Locator_ID);
								Production.setM_AttributeSetInstance_ID(m_attributesetInsFromId);

								if (!Production.save()) {
									isCommit = false;
								}

							} // if productList !=null
							else {
								info = ""+info;
								isCommit = false;
							}
						} // if isSelectionSelected
					} // m_selectionList.size() for loop

					// System.out.println("isProductionOrderCreated::"+isProductionOrderCreated);
					// 15 June 09
					Set entries = isProductionOrderCreated.entrySet();
					Iterator it = entries.iterator();
					while (it.hasNext() && isCommit) {
						Map.Entry entry = (Map.Entry) it.next();
						mp = (MProduction) entry.getValue();
						int M_Production_ID = mp.getM_Production_ID();
						productionOrderIDList.add("" + M_Production_ID);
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
						}
						

					} // while end
					isSave = true; // 12 July 09

					if (isCommit == true) {
						trx.commit();
						isSave = true;
						// FDialog.info(m_WindowNo, form, "Production Saved.<br>"+getMo);
						FDialog.info(m_WindowNo, form, "Production Saved." + info);

						if (trx != null) {
							trx.close();
							set_TrxName(null);
						}
					} else {
						isCommit = false;
						isSave = false;
						String lastError1 = "";
						try {
							trx.rollback();
						} catch (Exception e1) {
							lastError1 = e1.getMessage();
						}
						String lastError = CLogger.retrieveErrorString("");
						String retMsg = "<font color=red><br>Error: Production not saved . Please try again.</font>";
						FDialog.error(m_WindowNo, info + retMsg + "<br>" + lastError1);
					}

				} else {
					info = info + "<font color=red>Error :Transaction: " + trx.getTrxName()
							+ " is unable to Active.Please try again.</font>";
					isSave = false;
				}
			} catch (Exception ex) {
				info = info + "<font color=red> Error :production Not Saved.Plese Give entry Again.</font>";
				isSave = false;
				try {
					trx.rollback();
				} catch (Exception e1) {
					//System.out.println("trx Rollback Excep" + e1.getMessage());
				}
				FDialog.error(m_WindowNo, info + "<br>" + ex.getMessage());
			} finally {
				if (trx != null)
					trx.close();
			}
		}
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
				} else {
					AD_Org_ID = 0;
				}
			} else {
			}

			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
			} else {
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

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/*
	 * get the new product name
	 * 
	 */
	private String getNewName(String productName, boolean isConvertToKg, int M_Product_ID) throws Exception {
		String newProductName="";
		int subStr2IntVal=0;
		String subStr1="",subStr2="",subStr3="";
		String paddingString="";
		 try
		   {
				subStr1=productName.substring(0, 3);
				subStr2=productName.substring(3, 6);
				subStr2IntVal=Integer.parseInt(subStr2);
				if(isConvertToKg)
				{
					/**
					 * Rifat Added Dec 13 2014 
					 * if Bird adult 999 then produce 333 meat
					 * if Bird age <24 then error
					 * if Bird not adult, then  produce 444 meat
					 *
					 */
					if(subStr2IntVal == 999) 
					{	
						paddingString="333";
						newProductName=subStr1+paddingString+subStr3;
					}
					else if(subStr2IntVal > 22) 
					{	
						paddingString="444";
						newProductName=subStr1+paddingString+subStr3;
					}
					else
					{
						newProductName="youngBird";
					}
				/**
				 * Rifat Blocked Dec 13 2014 
				 *
					if(subStr2IntVal > 23) 
					{	
						paddingString="333";
						newProductName=subStr1+paddingString+subStr3;
					}
					else
					{
						newProductName="youngBird";
					}
					*/
				}
				else
				{	
				}
				
		   }
		   catch (Exception e)
		   {
		     System.out.println("e"+e.getMessage());
		   } 
		return newProductName;
	} // cmd_save
	
	private int getage(String productName, int M_Product_ID,int m_attributesetinstance_id) {
		int BirdAge=0;
		int subStr2IntVal=0;
		String subStr1="",subStr2="",subStr3="";
		String paddingString="";
		 try
		   {
				subStr1=productName.substring(0, 3);
				subStr2=productName.substring(3, 6);
				subStr2IntVal=Integer.parseInt(subStr2);
				if(subStr2IntVal == 999) 
				{	
					try {
						MAttributeSetInstance m_AttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
								m_attributesetinstance_id, null);
						StringTokenizer st = new StringTokenizer(m_AttributeSetInstance.getDescription(), "_");
						int count = 0;
						//String aa=m_AttributeSetInstance.getDescription();
						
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
						BigDecimal day = findAmortizationday(m_attributesetinstance_id, M_Product_ID);
						BirdAge = Integer.valueOf(day + "").intValue();
					}
				}
				else if(subStr2IntVal > 22) 
				{	
					BirdAge=Integer.valueOf(subStr2IntVal);
				}
				
		   }
		   catch (Exception e)
		   {
		     System.out.println("e"+e.getMessage());
		   } 
		return BirdAge;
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

	/*
	 * Delete alll the records as an error has been occured.
	 */

	private boolean deleteAllRecords() throws Exception {
		boolean retVal = false;
		if (productionOrderIDList != null && productionOrderIDList.size() > 0) {
			if (!productinPlanId_str.equals("") && productinPlanId_str.endsWith(",")) {
				productinPlanId_str = productinPlanId_str.substring(0, productinPlanId_str.length() - 1);
			}
			String sql = "";
			sql = " DELETE  FROM M_ProductionLine " + " WHERE M_ProductionLine_ID in " + "(" + productinPlanId_str
					+ ")";
			System.out.println("sql::" + sql);
			// DB.executeUpdate(sql, trxName);
			DB.executeUpdate(sql, null); // 07 Sep 09
			for (int i = 0; i < productionOrderIDList.size(); i++) {
				int M_Production_ID = 0;
				String productinOrderID_str = (String) productionOrderIDList.get(i);
				M_Production_ID = Integer.parseInt(productinOrderID_str);
				sql = " DELETE  FROM M_ProductionPlan " + " WHERE M_Production_ID in " + "(" + M_Production_ID + ")";
				System.out.println("sql::" + sql);
				// DB.executeUpdate(sql, trxName);
				DB.executeUpdate(sql, null);// 07 Sep 09
				sql = " DELETE  FROM M_Production " + " WHERE M_Production_ID in " + "(" + M_Production_ID + ")";
				System.out.println("sql::" + sql);
				// DB.executeUpdate(sql, trxName);
				DB.executeUpdate(sql, null); // 07 Sep 09
			}
		}
		return retVal;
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

	// 15 jan query marged
	public Vector asiList(int M_AttributeSet_ID, int MAttributeSetInstanceID) {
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
		System.out.println("asiList::::sql::" + sql);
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
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return v;
	}

	private String isPeriodOpen(Timestamp nextMoveDate) throws Exception {
		String isPeriodOpen = "";
		if (!MPeriod.isOpen(Env.getCtx(), nextMoveDate, MDocType.DOCBASETYPE_MaterialProduction)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	public int getStatusID() {
		return statusID;
	}

	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts() throws Exception {
		String shortage_msg = "";
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				String productName = product1.getValue();
				int m_attributesetInsFromId = m_attributesetInsFromList.get(i);
				// int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
				BigDecimal birdQty = new BigDecimal(((Textbox) CovertedList.get(i)).getValue());

				/**
				 * Rifat Added 17 nov 2015 for inventory checking
				 */
				BigDecimal avalQtyNow = isAvailableProducts(AD_Org_ID, M_Locator_ID, product1.get_ID(),
						m_attributesetInsFromId);
				if (avalQtyNow.compareTo(birdQty) == -1) {
					shortage_msg = "<font color='red'>Insufficient inventory,Can not continue." + "<br> Product ("
							+ product1.getValue() + ") " + product1.getName() + "<br> Available Qty : " + avalQtyNow
							+ "<br> Entered Qty  : " + birdQty + "<br> Shortage Qty :" + avalQtyNow.subtract(birdQty)
							+ "</font>";
					break;
				}
				// end Rifat

			}
		}
		return shortage_msg;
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

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}


	private Timestamp getProductionDate(int m_Locator_ID, int ad_warehouse_id, int aD_Org_ID, int finishedproduct_id,
			String flock, int day) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp date = null;

		String sql = "	select t_date+1 " + "	from t_productiondata " + "	where ad_org_id=" + aD_Org_ID
				+ " and m_locator_id=" + m_Locator_ID + "	and description = 'MeatConversion' "
				+ "	and m_product_id = " + finishedproduct_id + "	and flock= '" + flock.trim() + "'" + "	and day= "
				+ day;
		System.out.println("sql" + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				date = rs.getTimestamp(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return date;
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
}
