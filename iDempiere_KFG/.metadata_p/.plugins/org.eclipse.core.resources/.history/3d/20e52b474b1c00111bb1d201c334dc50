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

import static org.compiere.model.SystemIDs.COLUMN_FACT_ACCT_M_PRODUCT_ID;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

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
 import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.adempiere.webui.window.FDialog1;
import org.compiere.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.KfgDiscountCalc;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.X_M_BatchLine;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.CBFSalesOrderForm;
import org.sysnova.webui.factory.SundrySales;
import org.sysnova.webui.editor.WPAttributeEditor_custom;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

public class WAttributeCorrection extends CBFSalesOrderForm
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WAttributeCorrection.class);

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	////////////////////////////////////////////////////////////////////////
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WAttributeCorrection"; // 16 Nov 13
	//
	private String info = "";
	String versionNo = "v 1.1.4beta 2010/05/23"; // 23 May 10 11.38 AM

	// =============================
	private Groupbox grpLeftPanel = new Groupbox();
	Panel LeftDataListPanel = new Panel();
	Grid LeftProductLayout = new Grid();
	Rows LeftProductRows = LeftProductLayout.newRows();
	Row LeftProductColRow = null;

	Panel h_LeftDataListPanel = new Panel();
	Grid h_LeftProductLayout = new Grid();
	Rows h_LeftProductRows = h_LeftProductLayout.newRows();
	Row h_LeftProductColRow = null;

	// =============================
	private Groupbox grpRightPanel = new Groupbox();
	Panel RightDataListPanel = new Panel();
	Grid RightProductLayout = new Grid();
	Rows RightProductRows = RightProductLayout.newRows();
	Row RightProductColRow = null;

	Panel h_RightDataListPanel = new Panel();
	Grid h_RightProductLayout = new Grid();
	Rows h_RightProductRows = h_RightProductLayout.newRows();
	Row h_RightProductColRow = null;
	// =============================
	private Groupbox grpMiddlePanel = new Groupbox();
	Panel MiddleDataListPanel = new Panel();
	Grid MiddleProductLayout = new Grid();
	Rows MiddleProductRows = MiddleProductLayout.newRows();
	Row MiddleProductColRow = null;
	// =============================
	private Groupbox BtnGroupbox = new Groupbox();
	// =============================
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private int AD_Org_ID = 0;

	private Label locatorLabel = new Label();
	private Listbox locatorField = new Listbox();
	private int M_Locator_ID = 0;

	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	int ad_warehouse_id = 0;

	private Label descLabel = new Label();
	private Textbox desc;
	private String description;// 18 Aug 09

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	//
	private WSearchEditor mProductSearch = null;
	int M_Product_ID = 0;

	/** List of all selectors */
	private ArrayList m_selectionLeftList = new ArrayList();
	private ArrayList m_selectionRightList = new ArrayList();
	//
	ArrayList existStorageList = new ArrayList();
	// =============================
	boolean isEntered = false; // 29 July 09
	int AD_Client_ID = 0;// 10 Aug 09
	// =============================
	GridFieldVO vo_1 = new GridFieldVO(Env.getCtx(), m_WindowNo, 0, 0, 0, false);
	GridField gf_1 = new GridField(vo_1);
	private GridTab m_mTab_1 = null;
	// =============================
	private Button addbtn = new Button("Add Move Product");
	// =============================
	ArrayList moveEntryList = new ArrayList();

	public WAttributeCorrection() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			//
			createSelectionPanel();
			createMainPanel();
			//
			addLeftPanel();
			// addMiddlePanel();
			addRightPanel();
			//

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	//
	private void addLeftPanel() {

		if (grpLeftPanel != null)
			grpLeftPanel.getChildren().clear();
		if (LeftDataListPanel != null)
			LeftDataListPanel.getChildren().clear();
		if (LeftProductRows != null) {
			LeftProductRows.getChildren().clear();
		}
		if (LeftProductColRow != null) {
			LeftProductColRow.getChildren().clear();
		}
		//
		if (h_LeftDataListPanel != null)
			h_LeftDataListPanel.getChildren().clear();
		if (h_LeftProductRows != null) {
			h_LeftProductRows.getChildren().clear();
		}
		if (h_LeftProductColRow != null) {
			h_LeftProductColRow.getChildren().clear();
		}
		//

		Caption title1 = new Caption("Existing Product");
		grpLeftPanel.getChildren().clear();
		grpLeftPanel.appendChild(title1);

		//
		grpLeftPanel.appendChild(h_LeftDataListPanel);
		h_LeftDataListPanel.appendChild(h_LeftProductLayout);
		//
		LeftDataListPanel.setStyle("width:100%;height:90%; overflow:auto");
		LeftDataListPanel.appendChild(LeftProductLayout);
		grpLeftPanel.appendChild(LeftDataListPanel);
		//
		m_selectionLeftList.clear();
		//

		existStorageList.clear();
		if (M_Product_ID > 0 && M_Locator_ID > 0) {
			getStorageOnHandData();
		}
		//

		if (existStorageList.size() > 0) {
			//
			h_LeftProductColRow = h_LeftProductRows.newRow();
			h_LeftProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

			Label t = new Label("Select");
			h_LeftProductColRow.appendCellChild(t, 1);

			t = new Label("Product");
			h_LeftProductColRow.appendCellChild(t, 2);

			t = new Label("Attribute");
			h_LeftProductColRow.appendCellChild(t, 2);

			t = new Label("Qty On Hand");
			h_LeftProductColRow.appendCellChild(t, 1);

			t = new Label("New Attribute");
			h_LeftProductColRow.appendCellChild(t, 2);

			t = new Label("Move Qty");
			h_LeftProductColRow.appendCellChild(t, 2);

		}

		for (int i = 0; i < existStorageList.size(); i++) {
			Vector line = (Vector) existStorageList.get(i);
			displayLeftExistingData(line, i);
		}
		//
	}

	private void addMiddlePanel() {

		if (grpMiddlePanel != null)
			grpMiddlePanel.getChildren().clear();
		if (MiddleDataListPanel != null)
			MiddleDataListPanel.getChildren().clear();
		if (MiddleProductRows != null) {
			MiddleProductRows.getChildren().clear();
		}
		if (MiddleProductColRow != null) {
			MiddleProductColRow.getChildren().clear();
		}
		//

		grpMiddlePanel.getChildren().clear();

		MiddleDataListPanel.setStyle("width:100%; height:100%;  overflow:auto");
		MiddleDataListPanel.appendChild(MiddleProductLayout);
		grpMiddlePanel.appendChild(MiddleDataListPanel);

		MiddleProductColRow = MiddleProductRows.newRow();
		MiddleProductColRow.appendCellChild(addbtn, 2);
		addbtn.addActionListener(this);
		addbtn.setStyle("background: #B0E0E6; font-weight: bold; color: blue;");
	}

	private void addRightPanel() {
		if (grpRightPanel != null)
			grpRightPanel.getChildren().clear();
		if (RightDataListPanel != null)
			RightDataListPanel.getChildren().clear();
		if (RightProductRows != null) {
			RightProductRows.getChildren().clear();
		}
		if (RightProductColRow != null) {
			RightProductColRow.getChildren().clear();
		}
		//
		if (h_RightDataListPanel != null)
			h_RightDataListPanel.getChildren().clear();
		if (h_RightProductRows != null) {
			h_RightProductRows.getChildren().clear();
		}
		if (h_RightProductColRow != null) {
			h_RightProductColRow.getChildren().clear();
		}
		//

		Caption title1 = new Caption("Move Product");
		grpRightPanel.getChildren().clear();
		grpRightPanel.appendChild(title1);

		//
		grpRightPanel.appendChild(h_RightDataListPanel);
		h_RightDataListPanel.appendChild(h_RightProductLayout);
		//
		RightDataListPanel.setStyle("width:100%; height:90%;  overflow:auto");
		RightDataListPanel.appendChild(RightProductLayout);
		grpRightPanel.appendChild(RightDataListPanel);
		//
		m_selectionRightList.clear();
		//
		if (moveEntryList.size() > 0) {
			h_RightProductColRow = h_RightProductRows.newRow();
			h_RightProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

			Label t = new Label("Select");
			h_RightProductColRow.appendCellChild(t, 1);

			t = new Label("Product");
			h_RightProductColRow.appendCellChild(t, 2);

			t = new Label("New Attribute");
			h_RightProductColRow.appendCellChild(t, 2);

			t = new Label("Move Qty");
			h_RightProductColRow.appendCellChild(t, 2);

		}

		for (int i = 0; i < moveEntryList.size(); i++) {
			Vector line = (Vector) moveEntryList.get(i);
			displayRightExistingData(line, i);
		}
		//
	}

	private void displayRightExistingData(Vector line, int loc) {
		int attr_ID = (Integer) line.get(0);
		MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);

		BigDecimal qtyOnHand = (BigDecimal) line.get(1);

		MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
		WPAttributeEditor_custom productAttribute_1 = (WPAttributeEditor_custom) line.get(2);

		WNumberEditor moveQtyField = (WNumberEditor) line.get(3);

		//
		RightProductColRow = RightProductRows.newRow();
		if (loc % 2 == 0)
			RightProductColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			RightProductColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		String aa = "";

		Label t = new Label(aa);

		Checkbox cb = new Checkbox();
		cb.addActionListener(this);
		RightProductColRow.appendCellChild(cb, 1);
		m_selectionRightList.add(cb);
		cb.setSelected(true);

		aa = mp.getName();
		t = new Label(aa);
		RightProductColRow.appendCellChild(t, 2);

		aa = attr.getDescription();
		t = new Label(aa);
		// RightProductColRow.appendCellChild(t, 2);

		aa = "" + qtyOnHand;
		t = new Label(aa);
		// RightProductColRow.appendCellChild(t, 1);

		t = new Label("New Attribute");
		RightProductColRow.appendCellChild(productAttribute_1.getComponent(), 2);
		ZKUpdateUtil.setWidth(productAttribute_1.getComponent(), "100%");
		productAttribute_1.setReadWrite(false);

		t = new Label("Move Qty");
		RightProductColRow.appendCellChild(moveQtyField.getComponent(), 2);
		ZKUpdateUtil.setWidth(moveQtyField.getComponent(), "100%");
	}

	private void displayLeftExistingData(Vector line, int loc) {

		int attr_ID = (Integer) line.get(0);
		MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);

		BigDecimal qtyOnHand = (BigDecimal) line.get(1);

		MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
		WPAttributeEditor_custom productAttribute_1 = (WPAttributeEditor_custom) line.get(2);

		WNumberEditor moveQtyField = (WNumberEditor) line.get(3);

		//
		LeftProductColRow = LeftProductRows.newRow();
		if (loc % 2 == 0)
			LeftProductColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			LeftProductColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		String aa = "";

		Label t = new Label(aa);

		Checkbox cb = new Checkbox();
		cb.addActionListener(this);
		LeftProductColRow.appendCellChild(cb, 1);
		m_selectionLeftList.add(cb);

		aa = mp.getName();
		t = new Label(aa);
		LeftProductColRow.appendCellChild(t, 2);

		aa = attr.getDescription();
		t = new Label(aa);
		LeftProductColRow.appendCellChild(t, 2);

		if (mp.getC_UOM().getName().equals("Each")) {
			qtyOnHand = qtyOnHand.setScale(0, BigDecimal.ROUND_HALF_EVEN);
		} else {
			qtyOnHand = qtyOnHand.setScale(2, BigDecimal.ROUND_HALF_EVEN);
		}
		aa = "" + qtyOnHand;
		t = new Label(aa);
		LeftProductColRow.appendCellChild(t.rightAlign(), 1);

		t = new Label("New Attribute");
		LeftProductColRow.appendCellChild(productAttribute_1.getComponent(), 2);
		ZKUpdateUtil.setWidth(productAttribute_1.getComponent(), "100%");

		t = new Label("Move Qty");
		LeftProductColRow.appendCellChild(moveQtyField.getComponent(), 2);
		ZKUpdateUtil.setWidth(moveQtyField.getComponent(), "100%");
		
		
		if(attr_ID <= 0 && mp.getM_AttributeSet_ID() > 0) {
			cb.setSelected(false);
			productAttribute_1.setReadWrite(false);
			moveQtyField.setReadWrite(false);
		}
	}

	private void getStorageOnHandData() {
		existStorageList.clear();
		//
		String sql = "select ms.m_attributesetinstance_id, coalesce(ms.qtyonhand,0)  "
				+ "	from m_storageonhand ms where ms.ad_org_ID = " + AD_Org_ID 
				+ " and ms.m_locator_id = "+ M_Locator_ID 
				+ " and ms.m_product_id = " + M_Product_ID
				//+ " and ms.m_attributesetinstance_id > 0 "
				+ " and exists (select 1 from M_product mp where mp.m_attributeset_ID > 0 and mp.m_product_id = ms.m_product_id ) "
				+ " and coalesce(ms.qtyonhand,0) > 0  ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0
				line.add(rs.getBigDecimal(2)); // 1
				//
				WPAttributeEditor_custom productAttribute_1 = new WPAttributeEditor_custom(m_mTab_1, gf_1, M_Product_ID, 0, 0);
				productAttribute_1.setValue(null);
				//productAttribute_1.setM_Product_ID(M_Product_ID);
				productAttribute_1.addValueChangeListener(this);
				line.add(productAttribute_1); // 2
				//
				WNumberEditor moveQtyField = new WNumberEditor();
				line.add(moveQtyField); // 3
				//
				line.add(M_Product_ID); // 4
				//
				existStorageList.add(line);
				//
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//
	}

	/**
	 * Dispose
	 */
	public void dispose() {

		M_Product_ID = 0;
		mProductSearch.setValue(null);
		//
		addLeftPanel();
		//addMiddlePanel();
		moveEntryList.clear();
		addRightPanel();
		
	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		//
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//
		int AD_Column_ID = COLUMN_FACT_ACCT_M_PRODUCT_ID; // COLUMN_C_INVOICELINE_M_PRODUCT_ID = 3840;
		MLookup lookupProduct = MLookupFactory.get(Env.getCtx(), form.getWindowNo(), 0, AD_Column_ID,
				DisplayType.Search);
		mProductSearch = new WSearchEditor("M_Product_ID", false, false, true, lookupProduct);
		mProductSearch.addValueChangeListener(this);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		dateLabel.setText("SalesDate");

		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;

		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		row1.setStyle("background-color: #eaf0ff");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		orgField.setValue(AD_Org_ID);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			//
			if (wareHouseKeyNamePair.length == 2 && wareHouseKeyNamePair[i].getKey() > 0) {
				ad_warehouse_id = wareHouseKeyNamePair[i].getKey();
			}
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		//
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length == 2) {
			wareHouseField.setSelectedIndex(1);
		}

		KeyNamePair[] locatorKeyNamePair = getLocators("" + ad_warehouse_id);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			//
			if (locatorKeyNamePair.length == 2 && locatorKeyNamePair[i].getKey() > 0) {
				M_Locator_ID = locatorKeyNamePair[i].getKey();
			}
		}
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(locatorField, "100%");
		//
		if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
			locatorField.setSelectedIndex(1);
		}
		//
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color: #eaf0ff");

		Label t = new Label("Product");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(mProductSearch.getComponent(), 3);
		ZKUpdateUtil.setWidth(mProductSearch.getComponent(), "100%");

		row1.appendCellChild(new Label(), 8);
		// Date
		//
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1.setStyle("background-color: #eaf0ff");
		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width: 100% ;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 7);

		grpSelectionPanel.appendChild(caption);

		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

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
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  WHERE  M_Warehouse_ID=" + wareHouseId
				+ " AND IsActive = 'Y' " + " And isintransit = 'N'   ORDER BY Value"; // 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getProductCategory
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getProductCategory() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT M_Product_Category_ID,Name  FROM  M_Product_Category  " + "WHERE  AD_Client_ID="
				+ AD_Client_ID + " AND IsActive = 'Y'" + " ORDER BY Name";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Product_Category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		m_selectionLeftList.clear();

		//
		grpLeftPanel.setStyle("height:60%; width:55%;  position:absolute;overflow:auto;background:#d5e7eb");
		grpMiddlePanel.setStyle(
				"height:10%; width:15%; left:35%; top:85%; position:absolute;overflow:auto;background:#F5F5F5");
		grpRightPanel
				.setStyle("height: 60%; width:45%; left:56%;  position:absolute;overflow:auto;background: #c7d8ed");
		//
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpLeftPanel);
		form.appendChild(grpRightPanel);
		// form.appendChild(grpMiddlePanel);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		BtnGroupbox.setStyle("width:12%;position:absolute; left:37%; top:85%; overflow:auto;border: none");
		form.appendChild(BtnGroupbox);
		BtnGroupbox.appendChild(addbtn);
		addbtn.addActionListener(this);
		addbtn.setStyle("background: #B0E0E6; font-weight: bold; color: blue;");
		//
		//
		confirmPanel.setStyle("  right:1%; top: 70%;");
		//
		confirmPanel.setEnabled("Ok", true);
	} // createMainPanel

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		// Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton
		else if (source == locatorField) {

			dispose(); // 23 Mar 10
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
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
		} else if (source == addbtn) {
			addSelectedLineForMove();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {

		}
	} // actionPerformed

	private void addSelectedLineForMove() {

		
		boolean isOkay = checkingSelectedLineForMove();
		if(!isOkay)
			return;
		
		int M_AttributeSetInstance_ID = 0;
		int M_Product_ID = 0;
		//
		for (int i = 0; i < existStorageList.size(); i++) {

			if (isSelectionSelected(m_selectionLeftList.get(i))) {
				Vector line = (Vector) existStorageList.get(i);
				WPAttributeEditor_custom productAttribute_old = (WPAttributeEditor_custom) line.get(2);
				WNumberEditor moveQtyField_old = (WNumberEditor) line.get(3);
				//
				M_AttributeSetInstance_ID = 0;
			
				Object m_attributesetInsValue1 = (Object) (productAttribute_old).getValue();
				if (m_attributesetInsValue1 != null) {
					M_AttributeSetInstance_ID = Integer.valueOf(m_attributesetInsValue1 + "").intValue();
				}
							 
				if (M_AttributeSetInstance_ID <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Attribute");
 					return;
				}

 				BigDecimal moveQty = Env.ZERO;
				if (moveQtyField_old.getValue() != null) {
					moveQty = (BigDecimal) moveQtyField_old.getValue();
				}
				//
				if (moveQty.compareTo(Env.ZERO) != 1) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Move Qty");
 					return;
				}
				//
				Vector eline = new Vector();
				eline.add((Integer) line.get(0)); // 0
				eline.add((BigDecimal) line.get(1)); // 1
				//
				
				WPAttributeEditor_custom productAttribute_1 = new WPAttributeEditor_custom(m_mTab_1, gf_1, (Integer) line.get(0), 0, 0);				
				productAttribute_1.setValue(M_AttributeSetInstance_ID);
				productAttribute_1.getComponent().setText(productAttribute_old.getComponent().getText());
				productAttribute_1.addValueChangeListener(this);
				//productAttribute_1.setM_Product_ID((Integer) line.get(0));
				eline.add(productAttribute_1); // 2
				//
				WNumberEditor moveQtyField = new WNumberEditor();
				eline.add(moveQtyField); // 3
				if (moveQtyField_old != null) {
					moveQtyField.setValue(moveQtyField_old.getValue());
				}
				//
				M_Product_ID = (Integer) line.get(4);
				eline.add(M_Product_ID); // 4
				//
				moveEntryList.add(eline);
			}
		}

		addRightPanel();

		clearLeftPanel();
	}

	private boolean checkingSelectedLineForMove() {
		//
		int M_AttributeSetInstance_ID = 0;
		int M_Product_ID = 0;
		//
		for (int i = 0; i < existStorageList.size(); i++) {
			if (isSelectionSelected(m_selectionLeftList.get(i))) {
				Vector line = (Vector) existStorageList.get(i);
				WPAttributeEditor_custom productAttribute_old = (WPAttributeEditor_custom) line.get(2);
				WNumberEditor moveQtyField_old = (WNumberEditor) line.get(3);
				//
				M_AttributeSetInstance_ID = 0;
			
				Object m_attributesetInsValue1 = (Object) (productAttribute_old).getValue();
				if (m_attributesetInsValue1 != null) {
					M_AttributeSetInstance_ID = Integer.valueOf(m_attributesetInsValue1 + "").intValue();
				}
							 
				if (M_AttributeSetInstance_ID <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Attribute");
 					return false;
				}

 				BigDecimal moveQty = Env.ZERO;
				if (moveQtyField_old.getValue() != null) {
					moveQty = (BigDecimal) moveQtyField_old.getValue();
				}
				//
				if (moveQty.compareTo(Env.ZERO) != 1) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Move Qty");
					return false;
				}			 
			}
		}	
		
		return true;
	}

	private void clearLeftPanel() {

		for (int i = 0; i < existStorageList.size(); i++) {

			if (isSelectionSelected(m_selectionLeftList.get(i))) {
				Vector line = (Vector) existStorageList.get(i);
				WPAttributeEditor_custom productAttribute_old = (WPAttributeEditor_custom) line.get(2);
				WNumberEditor moveQtyField_old = (WNumberEditor) line.get(3);

				Checkbox cb = (Checkbox) m_selectionLeftList.get(i);
				cb.setSelected(false);
				//
				productAttribute_old.setValue(null);
				//
				moveQtyField_old.setValue(null);
				//
			}
		}
	}

	HashMap moveMap = new HashMap(); // 12 Oct 09
	boolean isSave = false;

	private void isCheck() {

		if (isEntered) {
			return;
		} else {
			isEntered = true;
		}

		try {
			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;// 29 July 09
				return;
			}

			int M_LocatorTo_ID = 0;
			M_LocatorTo_ID = M_Locator_ID;
			if (M_LocatorTo_ID <= 0)// less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select locator");
				isEntered = false;// 29 July 09
				return;
			}

			// 04 June 09
			String givenMovementList_msg = "<b><font size=1>Confirm Move Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
					+ "";

			givenMovementList_msg = givenMovementList_msg + "<td><font size=1>Product</font></td>"
					+ "<td><font size=1>From Attribute</font></td>" + "<td><font size=1>To Attribute</font></td>"
					+ "<td><font size=1>Move Qty</font></td>" + "</tr>";

			BigDecimal TotalQty = Env.ZERO;
			String productName = "";
			MProduct product1 = null;
			int M_Product_ID = 0;
			Timestamp dateOrdered = (Timestamp) dateField.getValue();

			HashMap hm = new HashMap();
			moveMap.clear();
			//
			boolean isAtLeastOneSelected = false;
			int new_attr_ID = 0;
			for (int i = 0; i < moveEntryList.size(); i++) {
				Vector line = (Vector) moveEntryList.get(i);
				if (isSelectionSelected(m_selectionRightList.get(i))) {
					//
					isAtLeastOneSelected = true;
					//
					int attr_ID = (Integer) line.get(0);
					MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);
					M_Product_ID = (Integer) line.get(4);
					product1 = new MProduct(Env.getCtx(), M_Product_ID, null);

					BigDecimal qtyOnHand = (BigDecimal) line.get(1);

					WPAttributeEditor_custom productAttribute_1 = (WPAttributeEditor_custom) line.get(2);

					if (productAttribute_1.getValue() != null) {
						new_attr_ID = (Integer) productAttribute_1.getValue();
					}

					if (new_attr_ID <= 0) {
						FDialog.error(m_WindowNo, form, "FillMandatory", "select Attribute");
						isEntered = false;// 29 July 09
						return;
					}

					WNumberEditor moveQtyField = (WNumberEditor) line.get(3);
					BigDecimal moveQty = Env.ZERO;
					if (moveQtyField.getValue() != null) {
						moveQty = (BigDecimal) moveQtyField.getValue();
					}
					//
					if (moveQty.compareTo(Env.ZERO) != 1) {
						FDialog.error(m_WindowNo, form, "FillMandatory", "select Move Qty");
						isEntered = false;// 29 July 09
						return;
					}
					//
					givenMovementList_msg = givenMovementList_msg + "<tr>" + "<td BGCOLOR='#4E9258'><font size=-2>"
							+ product1.getValue() + "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-2>"
							+ attr.getDescription() + "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-2>"
							+ productAttribute_1.getComponent().getText() + "</font></td>"
							+ "<td BGCOLOR='#66FFCC'><font size=-2>" + moveQty + "</font></td>" + "</tr>";

					String key = M_Product_ID + "_" + attr_ID;

					//
					Vector v = new Vector();
					BigDecimal sumQty = Env.ZERO;
					BigDecimal qty2 = moveQty;
					if (moveMap.containsKey(key)) {
						v = (Vector) moveMap.get(key);
						BigDecimal qty1 = Env.ZERO;
						qty1 = (BigDecimal) v.get(1);
						sumQty = qty1.add(qty2);
						v.set(1, sumQty);
					} else {
						sumQty = qty2;
						v.add(0, product1.getValue());
						v.add(1, sumQty);
						moveMap.put(key, v);
					}
					//
				}
			}

			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}

			BigDecimal qty3 = Env.ZERO;
			Set entries = moveMap.entrySet();
			Iterator it = entries.iterator();
			while (it.hasNext()) {
				Map.Entry entry = (Map.Entry) it.next();
				Vector v1 = new Vector();
				v1 = (Vector) entry.getValue();
				String prodVal = (String) v1.get(0);
				BigDecimal qty1 = (BigDecimal) v1.get(1);
				String str = prodVal + ":" + qty1;
				qty3 = qty3.add(qty1);
			}

			givenMovementList_msg = givenMovementList_msg + "</td></tr>";
			givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
					+ "<td BGCOLOR='#00CC99'><font size=-2>Total Product:</font></td>"
					+ "<td BGCOLOR='#33FF00'colspan=2><font size=-2>" + qty3 + "</font></td>" + "</tr>" + "";
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09

			String shortage_msg1 = "";
			boolean isInsufficient = false;
			// {
			try {
				shortage_msg1 = isAvailableCurrentProducts();
			} catch (Exception e1) {
				e1.printStackTrace();
			}

			if (shortage_msg1 != null && !shortage_msg1.equals("")) {
				isInsufficient = true;
			}
			if (isInsufficient) {
				try {
					//SessionManager.getAppDesktop().closeActiveWindow();
				} catch (Exception e3) {
					System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
				}
				isEntered = false;// 29 July 09
				info = shortage_msg1;
				FDialog.error(m_WindowNo, form, info);
				return;
			}

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							// 12 July 09
							if (!isSave) {
								// 22 Aug 09
								String shortage_msg1 = "";
								boolean isInsufficient = false;
								try {
									shortage_msg1 = isAvailableCurrentProducts();
								} catch (Exception e1) {
									e1.printStackTrace();
								}
								if (shortage_msg1 != null && !shortage_msg1.equals("")) {
									isInsufficient = true;
								}
								if (isInsufficient) {
									try {
										//SessionManager.getAppDesktop().closeActiveWindow();
									} catch (Exception e3) {
										System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
									}
									isEntered = false;// 29 July 09
									isSave = false;
									info = shortage_msg1;
									FDialog.info(m_WindowNo, form, info);
									return;
								} else {
									try {
										cmd_save();
									} catch (Exception e) {
										e.printStackTrace();
									}
								}
							} else {
								System.out.println("Record Already Saved. isEntered::" + isEntered);
								info = "Record Already Saved.";
								FDialog.info(m_WindowNo, form, info);
							}
							isEntered = false;// 29 July 09

						} else {

							isEntered = false;// 29 July 09
							return;

						}

						if (isSave) {
							if (info != null && !info.equals("")) {
								try {
									SessionManager.getAppDesktop().closeActiveWindow();
								} catch (Exception e3) {
									System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
								}
								if (info.contains("Error")) {
									FDialog.error(m_WindowNo, form, "Error", info);
								} else {
									info = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
											+ info + "</n>";

									try {
										FDialog.ask(m_WindowNo, form, info, new Callback<Boolean>() {

											@Override
											public void onCallback(Boolean result) {
												if (result) {
												} else {
												}
											}
										});
									} catch (Exception e2) {
										// TODO: handle exception
									}
								}
							}
						}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}

		} catch (Exception e1) {
			e1.printStackTrace();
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

	private void cmd_save() throws Exception {
		save_Sales();
	}

	private void save_Sales() throws Exception {
		// get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		// get dated timestamp
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// Organization
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
		int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
		// Locator
		Object locatorFieldvalue = null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		int M_Locator_ID = 0;
		String locatorName_from = "";
		if (listitem != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
			locatorName_from = locatorFieldKeyNamePair.getName();
		}
		if (locatorFieldvalue != null) {
			M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
		}

		// WareHouse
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

		boolean isSalesOrderCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalSalesQty = Env.ZERO;

		String productName = "";
		MProduct product1 = null;

		// Description
		String description = "";
		description = new String(desc.getValue());
		//
		isSave = true;
		info = "";
		//
		try {

			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			//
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
			//
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				//

				int C_DocType_ID = 1000022;// Material Movement
				MMovement mMovement = null;
				int M_Movement_ID = 0;
				boolean isMovementCreated = false;
				int new_attr_ID = 0;
				int M_Product_ID = 0;
				MMovementLine mMovementLine = null;
				//
				if (moveEntryList.size() > 0) {

					//
					mMovement = new MMovement(Env.getCtx(), 0, get_TrxName());
					description = "AttributeCorrectionMovement-" + now + "|" + description;
					mMovement.setDescription(description);
					mMovement.setMovementDate(DateTrx);
					mMovement.setC_DocType_ID(C_DocType_ID);
					mMovement.setApprovalAmt(Env.ZERO);
					mMovement.setAD_Org_ID(AD_Org_ID);
					mMovement.setDocAction(mMovement.DOCACTION_Complete);
					//
					boolean isSavemMovement = mMovement.save();
					if (!isSavemMovement) {
						isSave = false;
						info = info + "<br><font color=red>Error: Movement not saved</font>";
					} else {
						// 01 Sep 09
						M_Movement_ID = mMovement.get_ID();
						info = info + "[MovementRef:" + mMovement.getDocumentNo() + "] \n";
						isMovementCreated = true;
					}

					for (int i = 0; i < moveEntryList.size() && isSave; i++) {
						Vector line = (Vector) moveEntryList.get(i);
						if (isSelectionSelected(m_selectionRightList.get(i))) {
							//
							new_attr_ID = 0;
							//
							int attr_ID = (Integer) line.get(0);
							MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);

							BigDecimal qtyOnHand = (BigDecimal) line.get(1);

							WPAttributeEditor_custom productAttribute_1 = (WPAttributeEditor_custom) line.get(2);
							if (productAttribute_1.getValue() != null) {
								new_attr_ID = (Integer) productAttribute_1.getValue();
							}

							WNumberEditor moveQtyField = (WNumberEditor) line.get(3);
							BigDecimal moveQty = Env.ZERO;
							if (moveQtyField.getValue() != null) {
								moveQty = (BigDecimal) moveQtyField.getValue();
							}
							//
							M_Product_ID = (Integer) line.get(4);
							product1 = new MProduct(Env.getCtx(), M_Product_ID, null);

							//
							mMovementLine = new MMovementLine(mMovement);
							mMovementLine.setM_Product_ID(M_Product_ID);
							mMovementLine.setM_Locator_ID(M_Locator_ID);
							mMovementLine.setM_AttributeSetInstance_ID(attr_ID);
							mMovementLine.setM_LocatorTo_ID(M_Locator_ID);
							mMovementLine.setM_AttributeSetInstanceTo_ID(new_attr_ID);
							mMovementLine.setMovementQty(moveQty);
							mMovementLine.setAD_Org_ID(AD_Org_ID);
							mMovementLine.setTargetQty(Env.ZERO);
							mMovementLine.setConfirmedQty(Env.ZERO);
							boolean isSavemMovementLine = mMovementLine.save();
							if (!isSavemMovementLine) {
								isSave = false;
								info = info + "<br><font color=red>Error: MovementLine not saved</font>";
							}

							//
						}
					}

					// complete document
					if (isSave) {
						boolean isProcessed = mMovement.processIt(mMovement.DOCACTION_Complete);
						if (!mMovement.save()) {
							System.out.println("Sales Order not Updated.");
							info = info + "\n<font color=red size=3>Error : MovementRef :" + mMovement.getDocumentNo()
									+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, mMovement.getProcessMsg())
									+ "\n Please Contact System Admin\n";
							isSave = false;
						}
					}
					//
				}
				//
				if (isSave != false) {
					trx.commit();
				} else {
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
				}

			} else { // Transaction is not active
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}

		} // ====End of try block on 2016-03-24
		catch (Exception e) {
			try {
				trx.rollback();
				info = info + "Transaction Rolled Back.Could not save." + e;
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
				FDialog.error(m_WindowNo, form, "Message", info + e1.getMessage());
			}
		} finally {
			if (trx != null)
				trx.close();
		}
		System.out.println("WSundrySales run process 1 end\n\n\n\n\n\n======================================");
		isSave = true;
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
		//
		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			//
			wareHouseField.removeAllItems();
			locatorField.removeAllItems();
			ad_warehouse_id = 0;
			M_Locator_ID = 0;
			//
			KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
			for (int i = 0; i < keyNamePair.length; i++) {
				wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
			}
		}
		//
		if (("" + name).equals("M_Locator_ID")) {
			M_Locator_ID = 0;
			if (value != null) {
				M_Locator_ID = Integer.parseInt(("" + value));
			}

		}
		//
		if (("" + name).equals("M_Product_ID")) {
			M_Product_ID = 0;
			if (value != null) {
				M_Product_ID = Integer.parseInt(("" + value));
			}

			addLeftPanel();
			//addMiddlePanel();
		}

		//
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
	 * @date 17 Aug 09
	 */
	public String getDescription() {
		return description;
	}

	/*
	 * @date 17 Aug 09
	 */
	public void setDescription(String desc) {
		description = desc;
	}

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts() throws Exception {

		String shortage_msg = "";
		int productId = 0;
		int attributesetInstanceFrom_ID = 0;
		BigDecimal moveQty = Env.ZERO;
		///////////////////////////////////////
		BigDecimal qty3 = Env.ZERO;
		Set entries = moveMap.entrySet();
		Iterator it = entries.iterator();
		MProduct product1 = null;
		//
		while (it.hasNext()) {

			productId = 0;
			attributesetInstanceFrom_ID = 0;
			moveQty = Env.ZERO;

			Map.Entry entry = (Map.Entry) it.next();
			Vector v1 = new Vector();
			String key = "" + entry.getKey();
			v1 = (Vector) entry.getValue();
			String prodVal = (String) v1.get(0);
			moveQty = (BigDecimal) v1.get(1);

			//
			productId = Integer.valueOf(key.split("_")[0]);
			product1 = new MProduct(Env.getCtx(), productId, null);
			attributesetInstanceFrom_ID = Integer.valueOf(key.split("_")[1]);
			//

			BigDecimal avlQty = isAvailableProducts(AD_Org_ID, M_Locator_ID, productId, attributesetInstanceFrom_ID);
			if (moveQty.compareTo(avlQty) == 1) {
				shortage_msg = shortage_msg
						+ "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later."
						+ " Product - " + product1.getValue() + "</font>";

			}
			//
		}
		///////////////////////////////////////////
		return shortage_msg;
	}

	public BigDecimal isAvailableProducts(int AD_Org_ID, int M_Locator_ID, int m_M_Product_ID,
			int M_AttributeSetInstance_ID1) {
		StringBuffer sql = new StringBuffer("");
		BigDecimal avalQty = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		// by ayesha for std cost
		MProduct product = new MProduct(Env.getCtx(), m_M_Product_ID, null);
		String extq = "";
		if (M_AttributeSetInstance_ID1 > 0) {
			extq = extq + " AND s.M_AttributeSetInstance_ID =" + M_AttributeSetInstance_ID1 + " ";
		}
		if (product.getM_AttributeSet_ID() > 0) {
			extq = extq + " and s.M_AttributeSetInstance_ID >0  ";
		}

		sql.append(" SELECT coalesce(sum( s.qtyonhand ),0) AS QtyAvailable" + // 2 19 Nov 09
				" 	FROM M_StorageOnhand s" + " WHERE " + " 	s.M_Locator_ID=" + M_Locator_ID
				+ " 	AND s.M_Product_ID=" + m_M_Product_ID + extq);

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				avalQty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return avalQty;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
	private String m_trxName = null;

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

}
