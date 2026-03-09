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
 * 	WBodyWeight
 *  * This class represents the BodyWeight Form 
 *
 * 
 * @author	Muntasim Munim
 * @date	jan 07  , 2010
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Properties;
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
import org.adempiere.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
//import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MAttributeValue;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.X_T_ProductionData;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.BodyWeight;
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
import org.adempiere.util.Callback;

/*
 * 
 * This WBirdMortality is for bird production
 * 09 Jan 10
 * @version v 1.0   2010/01/09 03:34 PM  Muntasim
 * @version v 1.1   2010/01/12 11:19 AM  Muntasim
 * @version v 1.1.1 2010/01/16 04:24 PM  Muntasim
 * @version v 1.2   2010/01/20 11:36 AM  Muntasim
 * @version v 1.2.1 2010/01/21 09:53 AM  Muntasim
 * 
 */
public class WBodyWeight extends BodyWeight implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WBodyWeight.class);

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

	////////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;

	/** Other parameters */
	String trxName = Trx.createTrxName("KBrdWgt"); //
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	private ArrayList<WPAttributeEditor2> m_attributesetInsList = new ArrayList<WPAttributeEditor2>();

	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	/** Line Counter */
	private int m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	private ArrayList<Textbox> m_BodyWeightToList = new ArrayList<Textbox>();
	private ArrayList m_BodyWeightFromList = new ArrayList();
	private ArrayList<Textbox> m_UniformityToList = new ArrayList<Textbox>();
	private ArrayList m_UniformityFromList = new ArrayList();

	private ArrayList<Textbox> m_BodyWeightMaleToList = new ArrayList<Textbox>();
	private ArrayList m_BodyWeightMaleFromList = new ArrayList();
	private ArrayList<Textbox> m_UniformityMaleToList = new ArrayList<Textbox>();
	private ArrayList m_UniformityMaleFromList = new ArrayList();

	private ArrayList m_isNew_BodyWeight_List = new ArrayList();
	private ArrayList m_isNew_Uniformity_List = new ArrayList();
	private ArrayList m_attribute_id_BodyWeight_List = new ArrayList();
	private ArrayList m_attribute_id_Uniformity_List = new ArrayList();
	private ArrayList m_attribute_valueId_BodyWeight_List = new ArrayList();
	private ArrayList m_attribute_valueId_Uniformity_List = new ArrayList();

	private ArrayList m_isNew_BodyWeightMale_List = new ArrayList();
	private ArrayList m_isNew_UniformityMale_List = new ArrayList();
	private ArrayList m_attribute_id_BodyWeightMale_List = new ArrayList();
	private ArrayList m_attribute_id_UniformityMale_List = new ArrayList();
	private ArrayList m_attribute_valueId_BodyWeightMale_List = new ArrayList();
	private ArrayList m_attribute_valueId_UniformityMale_List = new ArrayList();

	private ArrayList m_attributeset_id_List = new ArrayList();

	private String info = "";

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
	////////////////////////////
	int statusID = 0;
	HashSet productIDList = new HashSet();
	HashSet attibuteSetInstanceIDList = new HashSet();

	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	String versionNo = "v 1.2.1 2010/01/21"; // 21 Jan 10 09.54 AM
	int AD_Client_ID = 0;
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	ArrayList productionOrderIDList = new ArrayList();
	boolean hasEggProduct = false;

	/////////////////////////////////////////////////////////////

	public WBodyWeight() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			// Top Selection Panel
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
	}

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo window
	 * @param frame    parent frame
	 */
	/*
	 * protected void initForm() { log.info(""); Env.setContext(Env.getCtx(),
	 * m_WindowNo, "", ""); try { confirmPanel = new ConfirmPanel(true);
	 * dynParameter(); // Top Selection Panel int StatusID =getStatusID();
	 * //System.out.println("StatusID::"+StatusID); if(StatusID==0) {
	 * createSelectionPanel(); } else if(StatusID==1) { createSelectionPanel1(); }
	 * else if(StatusID==2) { createSelectionPanel2(); } // Center
	 * createMainPanel(); confirmPanel.addActionListener(Events.ON_CLICK, this); }
	 * catch(Exception e) { log.log(Level.SEVERE, "", e); } }
	 */
	// init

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

		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		dateField.addValueChangeListener(this); // 09 Jan 09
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
		orgLabel.setValue("Org");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		dateLabel.setText("ProductionDate");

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

		row1.appendCellChild(dateLabel, 1);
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
		row1.appendCellChild(wareHouseField, 3);
		wareHouseField.setWidth("200px");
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

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		// mainLayout
		// Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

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
		row1.appendCellChild(dateField.getComponent(), 1);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 1);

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
		row1.appendCellChild(wareHouseField, 1);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 1);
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
		orgLabel.setValue("Org");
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
		row1.appendCellChild(dateField.getComponent(), 1);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 1);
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
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 1);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 1);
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
		// System.out.println("getWareHouses sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE  M_Warehouse_ID=" + wareHouseId;
		;
		// System.out.println("getLocators sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getLocators

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		log.config(": " + m_product);
		form.getChildren().clear();
		LightList.clear();
		WaterList.clear();
		Max_TempList.clear();
		Min_TempList.clear();
		Body_WeightList.clear();
		UniformityList.clear();
		Egg_WeightList.clear();
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();

		m_attributesetInsFromList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		attibuteSetInstanceIDList.clear();// 20 June 09
		productIDList.clear();// 20 June 09

		m_BodyWeightToList.clear();
		m_BodyWeightFromList.clear();

		m_UniformityToList.clear();
		m_UniformityFromList.clear();

		m_isNew_BodyWeight_List.clear();
		m_isNew_Uniformity_List.clear();

		m_attribute_id_BodyWeight_List.clear();
		m_attribute_id_Uniformity_List.clear();

		m_attribute_valueId_BodyWeight_List.clear();
		m_attribute_valueId_Uniformity_List.clear();

/////////////
		m_BodyWeightMaleToList.clear();
		m_BodyWeightMaleFromList.clear();

		m_UniformityMaleToList.clear();
		m_UniformityMaleFromList.clear();

		m_isNew_BodyWeightMale_List.clear();
		m_isNew_UniformityMale_List.clear();

		m_attribute_id_BodyWeightMale_List.clear();
		m_attribute_id_UniformityMale_List.clear();

		m_attribute_valueId_BodyWeightMale_List.clear();
		m_attribute_valueId_UniformityMale_List.clear();

		m_attributeset_id_List.clear();
		productionOrderIDList.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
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
	 * Add Product Lines to form.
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
		LightList.clear();
		WaterList.clear();
		Max_TempList.clear();
		Min_TempList.clear();
		Body_WeightList.clear();
		UniformityList.clear();
		Egg_WeightList.clear();

		productList = getProductionAttributeSets();
		// productList=form.getProductList(AD_Org_ID,M_Locator_ID);
		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();
			productColRow.setStyle(
					"background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");
			Label t = new Label("Select");
			productColRow.appendCellChild(t, 1);

			t = new Label("Product");
			productColRow.appendCellChild(t, 1);

			t = new Label("Week-Day");
			productColRow.appendCellChild(t, 1);

			t = new Label("Flock");
			productColRow.appendCellChild(t, 1);

			t = new Label("Light Hours");
			productColRow.appendCellChild(t, 1);
			t = new Label("Water Consumption");
			productColRow.appendCellChild(t, 1);
			t = new Label("Max Temp");
			productColRow.appendCellChild(t, 1);
			t = new Label("Min Temp");
			productColRow.appendCellChild(t, 1);
			t = new Label("Body Weight (KG)");
			productColRow.appendCellChild(t, 1);
			t = new Label("Uniformity");
			productColRow.appendCellChild(t, 1);
			t = new Label("Egg Weight (Avg)");
			productColRow.appendCellChild(t, 1);

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);

			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addProductLine(productLine);
			}
			log.fine("#" + productList.size());
		}
	} // addBOMLines

	/**
	 * Add ProductLine to this Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine) {
		addDisplay(productLine);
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

	private void addDisplay(Vector productLine) {
		int t_productiondata_ID = ((Integer) productLine.get(0)).intValue();
		X_T_ProductionData pd = new X_T_ProductionData(Env.getCtx(), t_productiondata_ID, null);
		productRow = productRows.newRow();

		m_productLine++;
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
		int M_Product_ID = pd.getM_Product_ID();
		MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
		// String productName=product.getName();
		String productName = bproduct.getValue();

		boolean isEggProduct = isEggProduct(productName);

		// add product Name
		Label label = new Label(productName);
		label.setTooltiptext(bproduct.getName());
		productRow.appendCellChild(label, 1);

		int d = pd.getDay();
		Label day = new Label();
		day.setValue(((d / 7)) + "W - " + ((d % 7)) + "D"); // week.day
		productRow.appendCellChild(day, 1); // day

		String f = pd.getFlock();
		Label Flock = new Label(f);
		productRow.appendCellChild(Flock, 1);

		Textbox Light = new Textbox();
		Light.setWidth("60px");
		Light.setValue("" + pd.getLight_Hours());
		productRow.appendCellChild(Light, 1); // mortality
		LightList.add(Light);

		Textbox Water = new Textbox();
		Water.setWidth("60px");
		Water.setValue("" + pd.getWater_consumption());
		productRow.appendCellChild(Water, 1); // mortality
		WaterList.add(Water);

		Textbox Max_Temp = new Textbox();
		Max_Temp.setWidth("60px");
		Max_Temp.setValue("" + pd.getmaxtemp());
		productRow.appendCellChild(Max_Temp, 1); // mortality
		Max_TempList.add(Max_Temp);

		Textbox Min_Temp = new Textbox();
		Min_Temp.setWidth("60px");
		Min_Temp.setValue("" + pd.getmintemp());
		productRow.appendCellChild(Min_Temp, 1); // mortality
		Min_TempList.add(Min_Temp);

		Textbox Body_Weight = new Textbox();
		Body_Weight.setWidth("60px");
		Body_Weight.setValue("" + pd.getBodyWeight());
		productRow.appendCellChild(Body_Weight, 1); // mortality
		Body_WeightList.add(Body_Weight);

		Textbox Uniformity = new Textbox();
		Uniformity.setWidth("60px");
		Uniformity.setValue("" + pd.getUniformity());
		productRow.appendCellChild(Uniformity, 1); // mortality
		UniformityList.add(Uniformity);

		Textbox Egg_Weight = new Textbox();
		Egg_Weight.setWidth("60px");
		Egg_Weight.setValue("" + pd.geteggwght());
		if (!isEggProduct) {
			Egg_Weight.setReadonly(true);
		}
		productRow.appendCellChild(Egg_Weight, 1); // mortality
		Egg_WeightList.add(Egg_Weight);

	} // addDisplay

	private ArrayList LightList = new ArrayList();
	private ArrayList WaterList = new ArrayList();
	private ArrayList Max_TempList = new ArrayList();
	private ArrayList Min_TempList = new ArrayList();
	private ArrayList Body_WeightList = new ArrayList();
	private ArrayList UniformityList = new ArrayList();
	private ArrayList Egg_WeightList = new ArrayList();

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
			// need to de-select the others in group
			if (source instanceof Radio) {
				// find Button Group
				Iterator it = m_buttonGroups.values().iterator();

				while (it.hasNext()) {
					Radiogroup group = (Radiogroup) it.next();
					Enumeration en = (Enumeration) group.getChildren();

					while (en.hasMoreElements()) {
						// We found the group
						if (source == en.nextElement()) {
							Enumeration info = (Enumeration) group.getChildren();

							while (info.hasMoreElements()) {
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}

			//////////////////////////////// my enable okk
			enableOK();

		} // JCheckBox or JRadioButton
		// OK
		else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();

			if (btnName != null && btnName.equals("btnOk")) {
				if (isEntered) {
					// return;
				} else {
					isEntered = true;
				}

				String givenBodyWeightList_msg = "<b><font size=3>Confirm BodyWeight.</font></b>";
				String productName = "";
				MProduct product1 = null;
				// validations
				int count_selected = 0;
				boolean isAtLeastOneSelected = false;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isAtLeastOneSelected = true;
						BigDecimal light = Env.ZERO;
						BigDecimal water = Env.ZERO;
						BigDecimal maxt = Env.ZERO;
						BigDecimal mint = Env.ZERO;
						BigDecimal body = Env.ZERO;
						BigDecimal uniform = Env.ZERO;
						BigDecimal egg_w = Env.ZERO;
						Vector productLine = (Vector) productList.get(i);
						int t_productiondata_ID = ((Integer) productLine.get(0)).intValue();
						X_T_ProductionData pd = new X_T_ProductionData(Env.getCtx(), t_productiondata_ID, null);
						int M_Product_ID = pd.getM_Product_ID();

						MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
						try {
							Textbox Light = (Textbox) LightList.get(i);
							light = new BigDecimal(Light.getValue());
						} catch (Exception e1) {
							// TODO: handle exception
							String mes = " Light Hours Value Should Be Positive Number. <br>" + mproduct.getValue()
									+ "_" + mproduct.getName() + ",Can not continue.";
							FDialog.info(m_WindowNo, form, mes);
							isEntered = false;
							return;
						}
						if (light.signum() == -1) {
							String mes = " Light Hours Value Should Be Positive Number. <br>" + mproduct.getValue()
									+ "_" + mproduct.getName() + ",Can not continue.";
							FDialog.info(m_WindowNo, form, mes);
							isEntered = false;
							return;
						}
						try {
							Textbox Light = (Textbox) WaterList.get(i);
							water = new BigDecimal(Light.getValue());
						} catch (Exception e1) {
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
							Textbox Light = (Textbox) Max_TempList.get(i);
							maxt = new BigDecimal(Light.getValue());
						} catch (Exception e1) {
							// TODO: handle exception
							String mes = "Maximum Temperature Value Should Be Positive Number. <br>"
									+ mproduct.getValue() + "_" + mproduct.getName() + ",Can not continue.";
							FDialog.info(m_WindowNo, form, mes);
							isEntered = false;
							return;
						}
						if (maxt.signum() == -1) {
							String mes = "Maximum Temperature Value Should Be Positive Number. <br>"
									+ mproduct.getValue() + "_" + mproduct.getName() + ",Can not continue.";
							FDialog.info(m_WindowNo, form, mes);
							isEntered = false;
							return;
						}
						try {
							Textbox Light = (Textbox) Min_TempList.get(i);
							mint = new BigDecimal(Light.getValue());
						} catch (Exception e1) {
							// TODO: handle exception
							String mes = "Minimum Temperature Value Should Be Positive Number. <br>"
									+ mproduct.getValue() + "_" + mproduct.getName() + ",Can not continue.";
							FDialog.info(m_WindowNo, form, mes);
							isEntered = false;
							return;
						}
						if (mint.signum() == -1) {
							String mes = "Minimum Temperature Value Should Be Positive Number. <br>"
									+ mproduct.getValue() + "_" + mproduct.getName() + ",Can not continue.";
							FDialog.info(m_WindowNo, form, mes);
							isEntered = false;
							return;
						}
						try {
							Textbox Light = (Textbox) Body_WeightList.get(i);
							body = new BigDecimal(Light.getValue());

						} catch (Exception e1) {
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
						try {
							Textbox Light = (Textbox) UniformityList.get(i);
							uniform = new BigDecimal(Light.getValue());
						} catch (Exception e1) {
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
							Textbox Light = (Textbox) Egg_WeightList.get(i);
							egg_w = new BigDecimal(Light.getValue());
						} catch (Exception e1) {
							// TODO: handle exception
							String mes = "Egg_Weight Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
									+ mproduct.getName() + ",Can not continue.";
							FDialog.info(m_WindowNo, form, mes);
							isEntered = false;
							return;
						}
						if (egg_w.signum() == -1) {
							String mes = "Egg_Weight Value Should Be Positive Number. <br>" + mproduct.getValue() + "_"
									+ mproduct.getName() + ",Can not continue.";
							FDialog.info(m_WindowNo, form, mes);
							isEntered = false;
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
				// givenBodyWeightList_msg="<table
				// border='1'>"+givenBodyWeightList_msg+"</table>";
				// givenBodyWeightList_msg=givenBodyWeightList_msg+"<table>";

				try {
					FDialog.ask(m_WindowNo, form, "", "" + givenBodyWeightList_msg, new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {
									// 12 July 09
									if (!isSave) {
										isSave = cmd_save();
									} else {
										info = "Already Saved.";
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
				} catch (Exception e1) {

				}

				/*
				 * boolean ask=FDialog.ask(m_WindowNo, form, givenBodyWeightList_msg);
				 * //System.out.println("isSave after ::"+isSave); if(ask) { // 12 July 09
				 * if(!isSave) { isSave=cmd_save(); } else { info="Already Saved.";
				 * FDialog.info(m_WindowNo, form, info); } isEntered=false;// 29 July 09 } else
				 * { isEntered=false;// 29 July 09 return ; }
				 */

			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			}
		} else if (source == locatorField) {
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
				// dispose();
			}
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				//////////////////////////////// my enable okk
				enableOK();
			}
		}
	} // actionPerformed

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

	// private boolean isSave=false;
	private boolean cmd_save() throws Exception {
		// System.out.println("cmd_save=========================");
		save_records();
		return isSave;
	} // cmd_save

	/*
	 * 
	 * Save the Mortality
	 * 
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

	private void save_records() throws Exception {
		int saveCount = 0;
		Boolean isCommit = true;
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("BOdyUPdated"), true);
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
				for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						BigDecimal light = Env.ZERO;
						BigDecimal water = Env.ZERO;
						BigDecimal maxt = Env.ZERO;
						BigDecimal mint = Env.ZERO;
						BigDecimal body = Env.ZERO;
						BigDecimal uniform = Env.ZERO;
						BigDecimal egg_w = Env.ZERO;
						Vector productLine = (Vector) productList.get(i);
						int t_productiondata_ID = ((Integer) productLine.get(0)).intValue();
						X_T_ProductionData pd = new X_T_ProductionData(Env.getCtx(), t_productiondata_ID, null);
						int M_Product_ID = pd.getM_Product_ID();

						MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
						Textbox Light = (Textbox) LightList.get(i);
						light = new BigDecimal(Light.getValue());
						Textbox water1 = (Textbox) WaterList.get(i);
						water = new BigDecimal(water1.getValue());
						Textbox maxt1 = (Textbox) Max_TempList.get(i);
						maxt = new BigDecimal(maxt1.getValue());
						Textbox mint1 = (Textbox) Min_TempList.get(i);
						mint = new BigDecimal(mint1.getValue());
						Textbox body1 = (Textbox) Body_WeightList.get(i);
						body = new BigDecimal(body1.getValue());
						Textbox uniform1 = (Textbox) UniformityList.get(i);
						uniform = new BigDecimal(uniform1.getValue());
						Textbox egg_w1 = (Textbox) Egg_WeightList.get(i);
						egg_w = new BigDecimal(egg_w1.getValue());
						
						pd.setLight_Hours(light);
						pd.setWater_consumption(water);
						pd.setmaxtemp(maxt);
						pd.setmintemp(mint);
						pd.setBodyWeight(body);
						pd.setUniformity(uniform);
						pd.seteggwght(egg_w);
						if(!pd.save()){
							info = "<font color=red> Error :ProductionData Not Updated. ProductionData_ID: "+t_productiondata_ID+"</font>";
							isCommit = false;
						}

					}
				}
				if (isCommit == true) {
					trx.commit();
					isSave = true;
					SessionManager.getAppDesktop().closeActiveWindow(); 
					FDialog.info(m_WindowNo, form, "Data Updated.");

					if (trx != null) {
						trx.close();
						set_TrxName(null);
					}
				} else {
					isCommit = false;
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep " + e1.getMessage());
					}
					String lastError = CLogger.retrieveErrorString("");
					String retMsg = lastError
							+ "<br><font color=red><br>Error: Data not saved . Please try again.</font>";
					FDialog.error(m_WindowNo, "Error", "" + retMsg);
				}
			}
			else {
				System.out.println("Error :Transaction " + trx.getTrxName() + " is unable to Active.Please try again.");
				info = info + "<font color=red>Error :Transaction: " + trx.getTrxName()
						+ " is unable to Active.Please try again.</font>";
				FDialog.error(m_WindowNo, "Error", "" + info);
				isSave = false;
			}
		} catch (Exception ex) {
			//info = "BodyWeight Not Updated.";

			System.out.println("production order exception " + ex.getMessage());
			info = "<font color=red> Error :Issue  Not Saved.Plese Give entry Again.</font>"+ex.getMessage();
			FDialog.error(m_WindowNo, "Error", "" + info);
			isSave = false;
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			FDialog.error(m_WindowNo, "Error", "" + info + ex.getMessage());
		
		}
		finally {
			if (trx != null)
				trx.close();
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
		// System.out.println("valueChange::name"+name+"value::"+value);
		// log.config(name + "=" + value);
		if (value == null) {
			AD_Org_ID = 0;
		} else {
			// System.out.println("valueChange::value"+value);
			if (((String) name).equals("AD_Org_ID")) {
				// System.out.println("valueChange===value::||"+value+"||");
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
				// System.out.println("valueChange===AD_Org_ID::"+AD_Org_ID);
			} else {
				// System.out.println("=======else1=======");
			}

			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
				// System.out.println("valueChange===M_Locator_ID::"+M_Locator_ID);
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
			// 16 Jan 10
			if (keyNamePair[i].getKey() != -1) {
				ad_warehouse_id = keyNamePair[i].getKey();
			}
		}
		// 16 Jan 10
		int StatusID = getStatusID();
		if (StatusID == 2) {
			if (keyNamePair != null && keyNamePair.length > 1) {
				wareHouseField.setSelectedIndex(1);
			}
			locatorField.removeAllItems();
			dispose();
			if (ad_warehouse_id > 0) {
				KeyNamePair[] keyNamePair1 = getLocators("" + ad_warehouse_id);
				locatorField.removeAllItems();
				for (int i = 0; i < keyNamePair1.length; i++) {
					locatorField.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
				}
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

	public int getStatusID() {
		return statusID;
	}

	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	public boolean hasEggProduct() {
		return hasEggProduct;
	}

	public void setHasEggProduct(boolean has_EggProduct) {
		hasEggProduct = has_EggProduct;
	}

	public ArrayList getProductionAttributeSets() {
		// 21 Jan 10
		boolean hasEggProdct = false;
		ArrayList data = new ArrayList();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// get dated timestamp
		Timestamp DateTrx = (Timestamp) dateField.getValue();

		StringBuffer sql = new StringBuffer("");

		sql = new StringBuffer("");
		sql.append(
				// get the flock id for that day
				" select t_productiondata_ID from t_productiondata" + " where t_date=" + DB.TO_DATE(DateTrx)
						+ " and m_locator_id=" + M_Locator_ID + " and ad_org_id=" + AD_Org_ID + " and isactive='Y'   order by t_productiondata_ID");

		// System.out.println("getProductionAttributeSets1 sql::"+sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			System.out.println("Ex" + e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data;
	}

	// 15 jan query marged
	public Vector asiList(int M_AttributeSet_ID, int MAttributeSetInstanceID) {
		Vector v = null;
		Vector v1 = null;
		String desc = "";
		ArrayList vList = new ArrayList();
		String sql = "" + "SELECT "
				+ "    mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber ,mau.SeqNo"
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
				String seq_no = rs.getString(6);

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
				v1.add(5, "" + seq_no);

				int m_attribute_id = Integer.parseInt(m_attribute_id_str);
				vList.add(index, v1);
				index++;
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
	 * check if it is is an egg
	 * 
	 */
	private boolean isEgg(String productName) {
		boolean isEggProduct = false;
		int subStr2IntVal = 0;
		String subStr2 = "";
		try {
			subStr2 = productName.substring(3, 6);
			subStr2IntVal = Integer.parseInt(subStr2);
			if (subStr2IntVal == 777) {
				isEggProduct = true;
			}
		} catch (Exception e) {
			System.out.println("e" + e.getMessage());
		}
		return isEggProduct;
	}
}
