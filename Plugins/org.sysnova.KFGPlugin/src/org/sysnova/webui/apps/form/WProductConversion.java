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
 * WProductConversion 
 * @author	Ayesha Siddika Suchi
 * @date	May 30 , 2024
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
 
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.InternalProductMovement;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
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

public class WProductConversion extends InternalProductMovement
		implements IFormController, EventListener<Event>, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WProductConversion.class);

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	String versionNo = "v 1.3.3 2011/02/06"; // 06 Feb 11 12:30 PM

	/** Optional Transaction */
	private String m_trxName = null;
	Properties ctx = Env.getCtx();
	Trx trx = null;
	private String info = "";
	String trxName = "WProductConversion"; // 18 Nov 09
	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	String errorMsg = "";

	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	private Groupbox grpSelectProd = new Groupbox();

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	Panel productListPanel = new Panel();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	Grid summaryLayout = new Grid();
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow = null;
	private HashMap summaryMap = new HashMap();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private int AD_Org_ID = 0;

	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private int ad_warehouse_id = 0;

	private Label locatorLabel = new Label();
	private Listbox locatorField = new Listbox();
	private int M_Locator_ID = 0;
	KeyNamePair[] locatorKeyNamePair;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	private Label lblProduct = new Label("Produce Product");
	private WSearchEditor productSearch = null;
	private int produce_M_Product_ID = 0;

	private Label lblqty = new Label("Produce Qty");
	private WNumberEditor qtyField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal ProduceQty = Env.ZERO;

	private int tabNo = 0;
	private int ad_Window_ID = 8418;
	private int ad_Tab_ID = 0;
	private GridTab m_mTab = null;
	GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo, tabNo, ad_Window_ID, ad_Tab_ID, true);
	GridField gf = new GridField(vo);
	private Label lblAttribute = new Label(Msg.translate(Env.getCtx(), "M_AttributesetInstance_ID"));
	private WPAttributeEditor1 productAttribute1 = null;
	MAttributeInstance mAttributeInstance = null;
	private int produce_M_AttributeSetInstance_ID = 0;

	private Label descLabel = new Label();
	private Textbox desc;

	private ArrayList productList = new ArrayList();
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	private ArrayList<WPAttributeEditor1> m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList<Textbox> m_MovQtyList = new ArrayList<Textbox>();
	///////////////////////////////////////////////////////////

	public WProductConversion() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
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

		if (m_selectionList != null)
			m_selectionList.clear();

		if (m_productList != null)
			m_productList.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_MovQtyList.clear();
		summaryMap.clear();
		productList.clear();

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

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

		int AD_Column_ID = 1402;
		MLookup lookupProduct = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		productSearch.addValueChangeListener(this);

		productAttribute1 = new WPAttributeEditor1(m_mTab, gf, 0, 0, 0);
		productAttribute1.setValue(0);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection"); // 01 Aug 09

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.appendChild(parameterLayout);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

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

		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#F5F5F5");

		row1.appendCellChild(lblProduct, 1);
		row1.appendCellChild(productSearch.getComponent(), 3);

		row1.appendCellChild(lblqty, 1);
		row1.appendCellChild(qtyField.getComponent(), 2);

		row1.appendCellChild(lblAttribute, 2);
		row1.appendCellChild(productAttribute1.getComponent(), 4);

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");

		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:100%;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 12);

		grpSelectionPanel.appendChild(caption);
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		ZKUpdateUtil.setWidth(productSearch.getComponent(), "100%");
		ZKUpdateUtil.setWidth(qtyField.getComponent(), "80%");
		ZKUpdateUtil.setWidth(productAttribute1.getComponent(), "80%");

		orgLabel.setStyle("font-weight:bold");
		wareHouseLabel.setStyle("font-weight:bold");
		locatorLabel.setStyle("font-weight:bold");
		dateLabel.setStyle("font-weight:bold");
		lblProduct.setStyle("font-weight:bold");
		lblqty.setStyle("font-weight:bold");
		lblAttribute.setStyle("font-weight:bold");
		descLabel.setStyle("font-weight:bold");

	} // createSelectionPanel

	/*
	 * @date 17 June 09
	 */

	private void createSelectionPanel1() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");// 01 Aug 09

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.appendChild(parameterLayout);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		int wareHouseId = 0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() != -1) {
				if (i == 1)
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

		locatorKeyNamePair = getLocators("" + wareHouseId);// 17 June 09
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		// Date
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#F5F5F5");

		row1.appendCellChild(lblProduct, 1);
		row1.appendCellChild(productSearch.getComponent(), 3);

		row1.appendCellChild(lblqty, 1);
		row1.appendCellChild(qtyField.getComponent(), 2);

		row1.appendCellChild(lblAttribute, 2);
		row1.appendCellChild(productAttribute1.getComponent(), 4);

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");

		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:100%;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 12);

		grpSelectionPanel.appendChild(caption);
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		ZKUpdateUtil.setWidth(productSearch.getComponent(), "100%");
		ZKUpdateUtil.setWidth(qtyField.getComponent(), "80%");
		ZKUpdateUtil.setWidth(productAttribute1.getComponent(), "80%");

		orgLabel.setStyle("font-weight:bold");
		wareHouseLabel.setStyle("font-weight:bold");
		locatorLabel.setStyle("font-weight:bold");
		dateLabel.setStyle("font-weight:bold");
		lblProduct.setStyle("font-weight:bold");
		lblqty.setStyle("font-weight:bold");
		lblAttribute.setStyle("font-weight:bold");
		descLabel.setStyle("font-weight:bold");

	} // createSelectionPanel1

	/*
	 * @date 17 June 09
	 */
	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel2() {
		orgLabel.setValue("Organization");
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
		parameterPanel.appendChild(parameterLayout);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		int wareHouseId = 0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() != -1) {

				if (i == 1) {
					wareHouseId = wareHouseKeyNamePair[i].getKey();
					ad_warehouse_id = wareHouseId;// 17 June 09
				}

			}
		}
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		locatorKeyNamePair = getLocators("" + wareHouseId); // 17 June 09
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		// Date
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#F5F5F5");

		row1.appendCellChild(lblProduct, 1);
		row1.appendCellChild(productSearch.getComponent(), 3);

		row1.appendCellChild(lblqty, 1);
		row1.appendCellChild(qtyField.getComponent(), 2);

		row1.appendCellChild(lblAttribute, 2);
		row1.appendCellChild(productAttribute1.getComponent(), 4);

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1.setStyle("background-color:#F0F8FF");

		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:100%;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 12);

		grpSelectionPanel.appendChild(caption);
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		ZKUpdateUtil.setWidth(productSearch.getComponent(), "100%");
		ZKUpdateUtil.setWidth(qtyField.getComponent(), "80%");
		ZKUpdateUtil.setWidth(productAttribute1.getComponent(), "80%");

		orgLabel.setStyle("font-weight:bold");
		wareHouseLabel.setStyle("font-weight:bold");
		locatorLabel.setStyle("font-weight:bold");
		dateLabel.setStyle("font-weight:bold");
		lblProduct.setStyle("font-weight:bold");
		lblqty.setStyle("font-weight:bold");
		lblAttribute.setStyle("font-weight:bold");
		descLabel.setStyle("font-weight:bold");
	} // createSelectionPanel2

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value FROM  M_Warehouse WHERE  AD_Org_ID=" + orgId
				+ " and isActive ='Y' ORDER BY Value";
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {

		String sql = "SELECT  M_Locator_ID,Value "
				+ "  ,regexp_replace(Value, '\\d', '', 'g') AS string_without_numbers "
				+ "  ,COALESCE(matched_number::int, 0) AS extracted_number " + "FROM  " + "  M_Locator t   "
				+ " LEFT JOIN LATERAL (  SELECT (regexp_matches(t.value, '\\d+'))[1] AS matched_number "
				+ " ) subquery ON true WHERE  t.M_Warehouse_ID =  " + wareHouseId
				+ "    AND t.isintransit = 'N' order by string_without_numbers,matched_number::int";

		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		// log.config(": " + m_product);
		// System.out.println("createmainpanel()");
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_MovQtyList.clear();
		summaryMap.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		grpSelectionPanel.setStyle("background-color: #f0eeff");
		grpSelectProd.setStyle("background-color: #f0eeff");
		confirmPanel.setStyle("background-color: #f0eeff");

		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0) {
				addProductLines();
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	public void addProductLines() {

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}

		productList = this.getProductListWithAttribute(AD_Org_ID, M_Locator_ID);

		if (productList != null && productList.size() > 0) {
			productColRow1 = productRows1.newRow();
			productColRow1.setStyle(
					"background-color: #c6efeb;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label t = new Label("Select");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Code");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Name");
			productColRow1.appendCellChild(t, 4);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("UOM");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Attribute Set Instance");
			productColRow1.appendCellChild(t, 3);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("AvlQty");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Issue Qty");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			// ========for extra panel
			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:32px;width:99.5%;");
			grpSelectProd.appendChild(HeaderPanel);
			// end

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:280px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);

			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addProductLine(productLine, i);

				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);
				total_AvlQty = total_AvlQty.add(m_AvlQty);
			}

			summaryRow = summaryRows.newRow();
			summaryRow.setStyle("border-width:0.1px;background: #f3f1ff");
			Label a = new Label("GrandTotal: " + total_AvlQty);
			a.setStyle("color:green;font-size:10pt;font-weight:bold");
			summaryRow.appendChild(a);

			if (summaryMap != null && summaryMap.size() > 0) {
				summaryRow = summaryRows.newRow();
				summaryRow.setStyle("border-width:0.1px;background:#f6f4ff");
				t = new Label("Total");
				t.setStyle("font-weight:bold");
				summaryRow.appendChild(t);

				int cnt = 0;
				Set entries = summaryMap.entrySet();
				Iterator it = entries.iterator();
				while (it.hasNext()) {
					Map.Entry entry = (Map.Entry) it.next();
					Vector v1 = new Vector();
					v1 = (Vector) entry.getValue();
					int M_product_ID = Integer.parseInt((String) entry.getKey());
					MProduct mp = new MProduct(Env.getCtx(), M_product_ID, null);
					String prodVal = (String) v1.get(0);
					BigDecimal qty1 = (BigDecimal) v1.get(1);
					summaryRow = summaryRows.newRow();
					if (cnt % 2 == 0)
						summaryRow.setStyle("border-width:0.1px;background:#F0F8FF");
					else
						summaryRow.setStyle("border-width:0.1px;background: #F5F5F5");
					t = new Label(prodVal + "=  " + qty1 + "");
					t.setTooltiptext(mp.getName());
					t.setStyle("color:blue;font-size:10pt");
					summaryRow.appendChild(t);
					cnt++;
				}
			}
			productListPanel.appendChild(summaryLayout);
		}
	} // addBOMLines

	public ArrayList getProductListWithAttribute(int AD_Org_ID, int M_Locator_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");

		sql.append(""
				// -- Product
				+ " SELECT s.M_Product_ID,p.Value,p.Name," // 1,2,3
				// -- Locator
				+ " s.M_Locator_ID, " // 4
				// -- Storage
				+ " (coalesce(s.qtyonhand,0)) AS QtyAvailable," // 5
				// -- Instance
				+ " s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" // 6,7,8
				+ " FROM M_StorageOnhand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " Left JOIN C_UOM u ON (u.C_UOM_ID=p.C_UOM_ID) "
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				// get data by organization and location
				" WHERE s.AD_Org_ID=" + AD_Org_ID + " AND s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID="
				+ AD_Client_ID + " AND coalesce(p.m_attributeset_ID,0)>1 and s.M_AttributeSetInstance_ID > 0 "
				+ " AND  (s.QtyOnHand) <> 0 " + " order by p.Value, s.M_AttributeSetInstance_ID desc" + "");

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {

				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(8)); // 2-attrib from //=================line2[attrib set from]
				line.add(rs.getString(5)); // 3-Qty available //================line3[available qty]
				line.add(rs.getString(6)); // =================line4[attrib set from id]
				data.add(line);

				count++;
				// if(count==300)
				// break;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	}

	/**
	 * Add ProductLine to this. Calls addProductLines if added product
	 * 
	 * @param i
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine, int i) {

		int productId = 0;
		String attributesetInstanceFrom = "";
		String availableQty = "";
		String attributesetInstanceFromId = "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		attributesetInstanceFrom = (String) productLine.get(2);
		availableQty = (String) productLine.get(3);
		attributesetInstanceFromId = (String) productLine.get(4);

		MAttributeSet mAttributeSet = product.getAttributeSet();
		if (mAttributeSet != null) {
			mAttributeInstance = new MAttributeInstance(ctx, 0, null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		}

		if (product == null)
			return;

		addDisplay(product, attributesetInstanceFrom, attributesetInstanceFromId, availableQty, mAttributeInstance, i);
	} // addProductLine

	/**
	 * Add Line to Display
	 * 
	 * @param i
	 * 
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */

	private void addDisplay(MProduct product, String attributesetInstanceFrom, String attributesetInstanceFromId,
			String availableQty, MAttributeInstance mAttributeInstance, int i) {

		productRow = productRows.newRow();
		if (i % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		// select
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getName();
		m_productList.add(new Integer(M_Product_ID));

		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

		// add product Name
		label = new Label(product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 4);

		Label label1 = new Label(product.getUOMSymbol());
		productRow.appendCellChild(label1, 2);

		Label labelAttributesetInstanceFrom = new Label(attributesetInstanceFrom);
		productRow.appendCellChild(labelAttributesetInstanceFrom, 3);
		labelAttributesetInstanceFrom.setTooltiptext("" + attributesetInstanceFromId); // 20 Apr 10
		m_attributesetInsFromList.add(attributesetInstanceFromId);

		Label labelAvailableQty = new Label(availableQty);
		productRow.appendCellChild(labelAvailableQty, 2);
		m_AvlQtyList.add(availableQty);

		// add mov qty
		Textbox movQty = new Textbox();
		movQty.setValue("0");
		movQty.setWidth("70px");
		movQty.setEnabled(selected);
		productRow.appendCellChild(movQty, 2);
		m_MovQtyList.add(movQty);

		BigDecimal a = new BigDecimal(availableQty);
		if (a.signum() != 1) {
			cb.setEnabled(false);
			movQty.setEnabled(false);
		}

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

		if (source instanceof Checkbox) {
			cmd_selection(source);
			enableOK();
		} else if (source == locatorField) {
			M_Locator_ID = 0;
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
				createMainPanel();
				enableOK();
			}
		} else if (source == wareHouseField) {
			ad_warehouse_id = 0;
			M_Locator_ID = 0;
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
					// Muntasim 23 May 09
					locatorKeyNamePair = getLocators("" + ad_warehouse_id);
					KeyNamePair[] keyNamePair = locatorKeyNamePair;
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
		}
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (isEntered) {
				return;
			} else {
				isEntered = true;
			}
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed

	private void isCheck() {

		try {

			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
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

			if (M_Locator_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Locator");
				isEntered = false;
				return;
			}

			if (produce_M_Product_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Produced Product");
				isEntered = false;
				return;
			}

			ProduceQty = (BigDecimal) qtyField.getValue();
			if (ProduceQty == null || ProduceQty.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Produce Qty");
				isEntered = false;
				return;
			}

			produce_M_AttributeSetInstance_ID = 0;
			Object m_attributesetInsValue1 = (Object) (productAttribute1).getValue();
			if (m_attributesetInsValue1 != null) {
				produce_M_AttributeSetInstance_ID = Integer.valueOf(m_attributesetInsValue1 + "").intValue();
			}

			MProduct produceProduct = new MProduct(Env.getCtx(), produce_M_Product_ID, null);
			if (produceProduct.getM_AttributeSet_ID() > 0) {
				if (produce_M_AttributeSetInstance_ID <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Select Attribute Set Instance");
					isEntered = false;
					return;
				}
			}

			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalMovementQty = Env.ZERO;
			String productName = "";
			MProduct product1 = null;
			String givenMovementList_msg = "<b><font size=1>Confirm Movement Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>"
					+ "<td BGCOLOR='#87AFC7'><font size=1>Attribute Set Instance</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=1>AvlQty</font></td>"
					+ "<td BGCOLOR='#33FFCC'><font size=1>IssueQty</font></td>" + "</tr>";

			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isAtLeastOneSelected = true;

					int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
					productName = product1.getName();

					BigDecimal movementQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
					TotalMovementQty = TotalMovementQty.add(movementQty);

					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

					TotalQty = Env.ZERO;
					TotalQty = TotalQty.add(movementQty);
					String mAttributeSetInstanceFromDesc = "";

					String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
					int m_attributesetInsFromId = Integer.parseInt(m_attributesetInsFromId_str);

					MAttributeSetInstance mAttributeSetInstanceFrom = new MAttributeSetInstance(ctx,
							m_attributesetInsFromId, null);

					if (mAttributeSetInstanceFrom != null) {
						mAttributeSetInstanceFromDesc = mAttributeSetInstanceFrom.getDescription();
					}

					if (movementQty.compareTo(m_AvlQty) == 1) {
						FDialog.error(m_WindowNo, form, "Error", "Issue qty must be less than/equal avlQty .["
								+ product1.getName() + "-" + product1.getValue() + "" + "]");
						isEntered = false;
						return;
					}
					if (movementQty.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Issue qty can not be less than/equal Zero .["
								+ product1.getName() + "-" + product1.getValue() + "" + "]");
						isEntered = false;
						return;
					}

					givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td><font size=-2>" + productName
							+ "[" + product1.getValue() + "]" + "</font></td>" + "<td><font size=-2>"
							+ mAttributeSetInstanceFromDesc + "</font></td>" + "<td><font size=-2>" + m_AvlQty
							+ "</font></td>" + "<td><font size=-2>" + movementQty + "</font></td>" + "</tr>";
				}
			}
			// if no row selected
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}

			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>";

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								if (!isSave) {
									cmd_save();

									if (isSave) {
										if (info != null && !info.equals("")) {
											FDialog.info(m_WindowNo, form, info);
										}
									} else {
										if (info != null && !info.equals("")) {
											FDialog.error(m_WindowNo, form, "Rollbacked:", errorMsg + info);
											info = "";
										}
									}
									///
									try {
										SessionManager.getAppDesktop().closeActiveWindow();
									} catch (Exception e3) {
										errorMsg = e3.getMessage();
										System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
									}
								} else {
									info = "Record Already Saved.";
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
		} catch (Exception e1) {
			// e1.printStackTrace();
		}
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
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);

				Textbox movQty = (Textbox) m_MovQtyList.get(i);
				movQty.setEnabled(selected);
				return;
			}
		}
		log.log(Level.SEVERE, "not found - " + source);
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
	private void cmd_save() throws Exception {
		save_Move();
		// return isSave;
	} // cmd_save

	private void save_Move() throws Exception {
		// 20 Aug 09
		String shortage_msg1 = "";
		boolean isInsufficient = false;
		// checking for shortage of current product
		shortage_msg1 = isAvailableCurrentProducts();
		if (shortage_msg1 != null && !shortage_msg1.equals("")) {
			isInsufficient = true;
		}
		if (isInsufficient) {
			isEntered = false;
			isSave = false;
			info = shortage_msg1;
		} else {
			// get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			// Organization
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
			// Warehouse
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

			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalMovementQty = Env.ZERO;
			String productName = "";
			MProduct product1 = null;
			// validations
			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isAtLeastOneSelected = true;
					int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
					productName = product1.getName();
					BigDecimal movementQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
					TotalMovementQty = TotalMovementQty.add(movementQty);
					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

					TotalQty = Env.ZERO;
					if (TotalQty.compareTo(m_AvlQty) == 1) {
						FDialog.error(m_WindowNo, form, "Error",
								"(movement qty +candling qty + cracked qty +damaged qty ) must be less than avlQty .["
										+ product1.getName() + "-" + product1.getValue() + "" + "]");
						return;
					}
				}
			}
			// if no row selected
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}

			// Description
			String description = "";
			description = new String(desc.getValue());
			boolean isCommit = true;

			// start saving
			try {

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
					FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
					return;
				}

				if (trx.isActive()) {

					MProduct produceProduct = new MProduct(Env.getCtx(), produce_M_Product_ID, get_TrxName());
					// ==========create production
					boolean isProductionCreated = false;
					int M_Production_ID = 0;
					MProduction mp = null;
					int productionPlanLine = 0;

					// production header
					mp = new MProduction(Env.getCtx(), 0, get_TrxName());
					String productionName = "ProductConversion-" + now;
					mp.setName(productionName);
					mp.setMovementDate(DateTrx);
					mp.set_ValueOfColumn("IsCreated", true);
					mp.setIsUseProductionPlan(true);
					mp.setAD_Org_ID(AD_Org_ID);
					mp.setDescription(description);

					boolean isSaveProduction = mp.save();
					M_Production_ID = mp.getM_Production_ID();
					isProductionCreated = true;

					if (!isSaveProduction) {
						info = "Error :Not Saved Production";
						isCommit = false;
					} else {
						mp.setDescription(M_Production_ID + "[" + productionName + "]");
						if (!mp.save()) {
							info = "Error :Not Saved Production";
							isCommit = false;
						}
					}

					// production plan & produced line
					int M_ProductionPlan_ID = 0;
					MProductionPlan mprodPlan = null;

					int M_ProductionLine_ID = 0;
					MProductionLine mprodLine = null;
					int Line = 0;

					if (isCommit) {
						mprodPlan = new MProductionPlan(Env.getCtx(), M_ProductionPlan_ID, get_TrxName());
						mprodPlan.setM_Production_ID(M_Production_ID);
						mprodPlan.setM_Product_ID(produce_M_Product_ID);
						mprodPlan.setM_Locator_ID(M_Locator_ID);
						mprodPlan.setProductionQty(ProduceQty);
						mprodPlan.setAD_Org_ID(AD_Org_ID);
						productionPlanLine = productionPlanLine + 10;
						mprodPlan.setLine(productionPlanLine);

						boolean isSaveProductionPlan = mprodPlan.save();
						if (!isSaveProductionPlan) {
							info = "Error :Not Saved ProductionPlan";
							isCommit = false;
						}
						M_ProductionPlan_ID = mprodPlan.getM_ProductionPlan_ID();

						// produced line
						if (isCommit) {
							mprodLine = new MProductionLine(Env.getCtx(), M_ProductionLine_ID, get_TrxName());
							mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
							mprodLine.setM_Product_ID(produce_M_Product_ID);
							mprodLine.setM_Locator_ID(M_Locator_ID);
							mprodLine.setMovementQty(ProduceQty);
							mprodLine.setProcessed(false);
							mprodLine.setAD_Org_ID(AD_Org_ID);
							mprodLine.setDescription("M_Production_ID=" + M_Production_ID);
							mprodLine.setM_AttributeSetInstance_ID(produce_M_AttributeSetInstance_ID);
							Line = Line + 100;
							mprodLine.setLine(Line);

							if (!mprodLine.save()) {
								info = "Error :Not Saved mprodLine";
								isCommit = false;
							}
						}
					}

					// consumeline
					int issue_M_Product_ID = 0;
					BigDecimal issueQty = Env.ZERO;
					int consumeM_AttributeSetInstance_ID = 0;
					for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {

							issue_M_Product_ID = 0;
							consumeM_AttributeSetInstance_ID = 0;
							issueQty = Env.ZERO;

							issue_M_Product_ID = ((Integer) m_productList.get(i)).intValue();
							issueQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
							String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
							consumeM_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);

							if (issueQty.compareTo(Env.ZERO) == 1 && isCommit) {
								mprodLine = new MProductionLine(Env.getCtx(), M_ProductionLine_ID, get_TrxName());
								mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
								mprodLine.setM_Product_ID(issue_M_Product_ID);
								mprodLine.setM_Locator_ID(M_Locator_ID);
								mprodLine.setMovementQty(issueQty.negate());
								mprodLine.setProcessed(false);
								mprodLine.setAD_Org_ID(AD_Org_ID);
								mprodLine.setDescription("M_Production_ID=" + M_Production_ID);
								mprodLine.setM_AttributeSetInstance_ID(consumeM_AttributeSetInstance_ID);
								Line = Line + 100;
								mprodLine.setLine(Line);

								if (!mprodLine.save()) {
									info = "Error :Not Saved mprodLine";
									isCommit = false;
								}
							}
						} // line selected
					} // for all bom lines

					// complete production
					if (isCommit) {
						M_Production_ID = mp.getM_Production_ID();
						String retMsg = "";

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

						if (isCommit) {
							info = info + "Production DocumentNo: " + mp.getDocumentNo() + " ProductionID: "
									+ M_Production_ID + "[" + productionName + "]\n";
						}
					}

					// commit.........
					if (isCommit) {
						trx.commit();
						isSave = true;
					} else {
						isSave = false;
						try {
							trx.rollback();
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep" + e1.getMessage());
						}
						info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					}

				} else { // Transaction is not active
					isSave = false;
					info = info + "<font color=red>Error :Transaction: " + get_TrxName()
							+ " is unable to Active.Please try again.</font>";
				}
			} catch (Exception e) {
				isSave = false;
				try {
					trx.rollback();
				} catch (Exception e1) {
					errorMsg = e1.getMessage();
					info = info + "<br><font color=red>Error: " + e1.getMessage() + "</font>";
				}
				System.out.println("Transaction has rollbacked");
				info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			} finally {
				if (trx != null)
					trx.close();
				trx = null;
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
		Object source = e.getSource();

		if (name.equals("M_Product_ID")) {
			produce_M_Product_ID = 0;
			if (value != null) {
				produce_M_Product_ID = ((Integer) value).intValue();
			}
			productAttribute1.setM_Product_ID(produce_M_Product_ID);
		}

		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			ad_warehouse_id = 0;
			KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
			wareHouseField.removeAllItems();
			locatorField.removeAllItems();
			dispose();
			for (int i = 0; i < keyNamePair.length; i++) {
				wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
			}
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

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		// Muntasim 20 May
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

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

	/*
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList1(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");

		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,p.Value,p.Name," + // 1,2,3
				// -- Locator
				" s.M_Locator_ID, " + // 4
				// -- Storage
				" (coalesce(s.qtyonhand ,0)) AS QtyAvailable," + // 5 19 Nov 09
				// -- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" + // 6,7,8
				" FROM M_StorageOnhand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE " + "s.AD_Org_ID=" + AD_Org_ID + " AND s.M_Locator_ID=" + M_Locator_ID
				+ " AND s.AD_Client_ID=" + AD_Client_ID + " and s.M_AttributeSetInstance_ID > 0 " + " order by p.Value"
				+ "");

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
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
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
					shortage_msg = "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>";
					break;
				}
			}
		}
		return shortage_msg;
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
}
