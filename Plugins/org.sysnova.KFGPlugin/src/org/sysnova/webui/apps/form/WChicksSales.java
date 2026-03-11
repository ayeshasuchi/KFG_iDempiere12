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
 * 	WProduction
 *  * This class represents the Production Form 
 *
 * The form is comprised of two parts.
 * The upper portion is used for design view
 * The lower portion is used for different functinalities.
 * 		1.Save intercompany sales
 * 		4.Run complete process
 * 
 * 
 * @author	Muntasim Munim
 * @date	Aug 12 , 2009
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
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.ChicksSales;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.FDialog1;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.sysnova.model.KfgDiscountCalc;
import org.sysnova.model.MOrderExt;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
//import org.compiere.model.MAttributeSet;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRole;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * 
 * This WAgentSales is for Sales5
 * @date 21 March 10 Muntasim
 * @version v 1.0         2010/03/23 09:27 AM  Muntasim
 * @version v 1.1         2010/03/24 09:27 AM  Muntasim
 * @version v 1.1.1beta   2010/04/25 09:27 AM  Muntasim
 * @version v 1.1.2beta   2010/05/12 12:15 PM  Muntasim
 * @version v 1.1.3beta   2010/05/13 11:44 AM  Muntasim
 * @version v 1.1.4beta   2010/05/23 11:36 AM  Muntasim
 *  
 */
public class WChicksSales extends ChicksSales implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	/** Product to create BOMs from */
	private MProduct m_product;
	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WChicksSales.class);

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
	private Label activityLabel = new Label(); // 09 Oct 13
	private Label shipperLabel = new Label(); // 20 Nov 13
	private Label wareHouseLabel = new Label();
	private Label bpartnerLabel = new Label();
	private Label priceListLabel = new Label();
	private Label descLabel = new Label();

	private Label vaccineLabel = new Label(); // 21-08-2025 vaccineField

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** Other parameters */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	// String trxName=Trx.createTrxName("KAgntSl5"); // 18 Nov 09
	// String trxName=Trx.createTrxName("WChicksSales");
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	private ArrayList<WPAttributeEditor1> m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute = null;

	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	private int C_Activity_ID = 0;
	private int M_Shipper_ID = 0;
	/** Line Counter */
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/** List of Sales quantities */
	private ArrayList<Textbox> m_SalesQtyList = new ArrayList<Textbox>();

	private String info = "";

	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Listbox activityField = new Listbox(); // 09 Oct 13
	private Listbox shipperField = new Listbox(); // 20 Nov 13
	private WSearchEditor bpartnerSearch = null;
	private Listbox priceListField = new Listbox(); // 06 Aug 09

	private Listbox vaccineField = new Listbox(); // 21-08-2025

	ArrayList productList = new ArrayList();

	// Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row summaryRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;
	String VaccineName = "";

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	String versionNo = "v 1.1.4beta 2010/05/23"; // 23 May 10 11.38 AM
	int AD_Client_ID = 0;// 10 Aug 09
	int orgID = 0; // 11 Aug 09
	boolean isEntered = false; // 29 July 09
	private String description;// 18 Aug 09
	private HashMap summaryMap = new HashMap(); // 12 Oct 09
	Grid summaryLayout = GridFactory.newGridLayout(); // 03 Nov 09
	Rows summaryRows = summaryLayout.newRows();// 03 Nov 09
	HashMap m_discountMap = new HashMap();
	private Listbox productCategoryField = new Listbox();// 08 Nov 09
	private int productCategory_ID = 0;

	///////////////////////////////
	private Textbox desc; // 12 Aug 09
	int old_productCategory_ID = 0;
	int m_C_BPartner_ID = 0;// 23 Mar 10
	private StatusBarPanel statusBar = new StatusBarPanel(); // 03 May 10
	Boolean isSaveAll = true; // 16 Nov 13

	// Added 19 Oct
	// To keep track of all the sales product-qty pair.
	private HashMap<String, Integer> m_productQtyMap = new HashMap<String, Integer>();

	private HashMap summaryMapWithDate = new HashMap(); // 12 Oct 09

	/////////////////////////////////////////////////////////////

	public WChicksSales() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			// Top Selection Panel
			// 17 June 09
			int StatusID = getStatusID();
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

		if (summaryMapWithDate.size() > 0) {
			summaryMapWithDate.clear();
		}
		if (m_productQtyMap.size() > 0) {
			m_productQtyMap.clear();
		}
	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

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

		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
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
		setOrgID(AD_Org_ID);// 11 Aug 09
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText("SalesDate");
		priceListLabel.setValue("PriceList");
		activityLabel.setValue("Activity"); // 09 Oct 13
		shipperLabel.setValue("Shipper"); // 20 Nov 13 by shusmita
		vaccineLabel.setValue("Vaccine"); // 2025-08-21
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");

		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		// Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 2);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		// wareHouseField.setStyle("width:250px");
		wareHouseField.setStyle("width:210px"); // 2025-08-21

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel.rightAlign(), 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		// 2025-08-20
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		// locatorField.setStyle("width:250px");
		locatorField.setStyle("width:210px"); // 2025-08-21
		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		// Date
		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);
		// product category
		Label productCategoryLabel = new Label("ProductCategory:");

		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		// productCategoryField.setStyle("width:250px");
		productCategoryField.setStyle("width:210px"); // 2025-08-21
		KeyNamePair[] productCategoryPair = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg"));
		list.add(new KeyNamePair(2, "Other"));
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		productCategoryPair = retValue;

		for (int i = 0; i < productCategoryPair.length; i++) {
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}

		if (AD_Role_Name.equals("Feed Sales")) {
			productCategoryField.setSelectedIndex(2);
			setold_productCategory_ID(2);
			productCategoryField.setEnabled(false);
		} else {
			KeyNamePair[] productCategoryKeyNamePair = getProductCategory();

			for (int i = 0; i < productCategoryKeyNamePair.length; i++) {
				if (productCategoryKeyNamePair[i].getName() == "" && i == 0) {
					continue;
				}
				productCategoryField.appendItem(productCategoryKeyNamePair[i].getName(), productCategoryKeyNamePair[i]);
			}
			productCategoryField.setSelectedIndex(1);
			productCategoryField.removeItemAt(2);
			setold_productCategory_ID(1);
		}

		row1.appendCellChild(productCategoryLabel.rightAlign(), 1);
		row1.appendCellChild(productCategoryField, 2);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		// 2025-08-20
		row1.appendCellChild(bpartnerLabel.rightAlign(), 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);

//		row1 = rows.newRow();
//		
//		KeyNamePair[] locatorKeyNamePair = getLocators("0");
//		locatorField.setRows(1);
//		locatorField.setMold("select");
//		locatorField.setName("selectionLocator");
//		locatorField.setStyle("width:250px");
//		
//		for (int i = 0; i < locatorKeyNamePair.length; i++)
//		{
//			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
//		}
//
//		row1.appendCellChild(locatorLabel.rightAlign(),1);
//		row1.appendCellChild(locatorField,2);
//		locatorField.addEventListener(Events.ON_SELECT, this);
//
//		row1.appendCellChild(bpartnerLabel.rightAlign(),1);
//		row1.appendCellChild(bpartnerSearch.getComponent(),2);

		row1 = rows.newRow();
		int pricelist_id = 0;
		try {
			pricelist_id = getPriceListID(getOrgID());
		} catch (Exception e) {
			System.out.println("getPriceListID Exception:" + e.getMessage());
			FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
			isEntered = false;// 29 July 09
			return;
		}

		Grid parameterLayout3 = new Grid();
		parameterLayout3.setHeight("100%");

		parameterPanel.appendChild(parameterLayout3);
		rows = parameterLayout3.newRows();
		row1 = rows.newRow();

		priceListField.removeAllItems();
		KeyNamePair[] priceListKeyNamePair = getPriceLists(getOrgID());
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setStyle("width:210px");

		int priceList_index = 0;
		for (int i = 0; i < priceListKeyNamePair.length; i++) {
			priceListField.appendItem(priceListKeyNamePair[i].getName(), priceListKeyNamePair[i]);
			if (priceListKeyNamePair[i].getKey() != -1) {
				int pricelistid_key = priceListKeyNamePair[i].getKey();
				if (pricelistid_key == pricelist_id) {
					priceList_index = i;
				}
			}
		}

		// blocked by Shusmita

		/*
		 * if(AD_Role_Name.equals("Feed Sales")) { priceListField.setEnabled(false); }
		 */

		row1 = rows.newRow();

		row1.appendCellChild(priceListLabel.rightAlign(), 1);
		row1.appendCellChild(priceListField, 2);

		// 09 Oct 13 by Shusmita
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("Activity");
		activityField.setStyle("width:210px");

		for (int i = 0; i < activityKeyNamePair.length; i++) {
			activityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
		}

		row1.appendCellChild(activityLabel.rightAlign(), 1);
		row1.appendCellChild(activityField, 2);
		activityField.addEventListener(Events.ON_SELECT, this);

		// Added on 20 Nov 13 by shusmita
		KeyNamePair[] shipperKeyNamePair = getShipper();
		shipperField.setRows(1);
		shipperField.setMold("select");
		shipperField.setName("Shipper");
		shipperField.setStyle("width:210px");

		for (int i = 0; i < shipperKeyNamePair.length; i++) {
			shipperField.appendItem(shipperKeyNamePair[i].getName(), shipperKeyNamePair[i]);
		}

		row1.appendCellChild(shipperLabel.rightAlign(), 1);
		row1.appendCellChild(shipperField, 2);
		shipperField.addEventListener(Events.ON_SELECT, this);

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		// desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel.rightAlign(), 1);
		// desc.setStyle("width:950px;left:0%");
		desc.setStyle("width:99%;left:0%"); // 2025-08-21
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 3);

		// Added By Khalid || 16, Oct, 25
		// For Total Sales Qty
		Label totalSalesLabel = new Label("Total Sales Qty:");
		totalSalesLabel.setStyle("font-weight: bold;color:#666699");
		Textbox totalSalesField = new Textbox();
		totalSalesField.setValue("0");
		totalSalesField.setReadonly(true);
		totalSalesField.setStyle("width:99%; font-weight: bold; background-color: #F0F0F0");

		row1.appendCellChild(totalSalesLabel.rightAlign(), 1);
		row1.appendCellChild(totalSalesField, 4);
		// End

		// 21 Aug 25 by Shanzida
		KeyNamePair[] vaccineKeyNamePair = getVaccine("" + 0);
		vaccineField.setRows(1);
		vaccineField.setMold("select");
		vaccineField.setName("Vaccine");
		vaccineField.setStyle("width:210px");

		for (int i = 0; i < vaccineKeyNamePair.length; i++) {
			vaccineField.appendItem(vaccineKeyNamePair[i].getName(), vaccineKeyNamePair[i]);
		}

		row1.appendCellChild(vaccineLabel.rightAlign(), 1);
		row1.appendCellChild(vaccineField, 2);
		vaccineField.addEventListener(Events.ON_SELECT, this);
		// end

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
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText("SalesDate");
		priceListLabel.setValue("PriceList");
		activityLabel.setValue("Activity"); // 09 Oct 13
		shipperLabel.setValue("Shipper"); // 20 Nov 13 by shusmita
		vaccineLabel.setValue("Vaccine"); // 2025-08-21
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");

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

		// org
		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 2);

		// wh
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		// wareHouseField.setStyle("width:250px");
		wareHouseField.setStyle("width:210px"); // 2025-08-20
		int wareHouseId = 0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() != -1) {
				wareHouseId = wareHouseKeyNamePair[1].getKey();
			}
		}
		//
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		row1.appendCellChild(wareHouseLabel.rightAlign(), 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		// Locator
		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		locatorField.setStyle("width:210px"); // 2025-08-20

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		// Date
		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		// product category
		Label productCategoryLabel = new Label("ProductCategory:");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		// productCategoryField.setStyle("width:250px");
		productCategoryField.setStyle("width:210px"); // 2025-08-20
		KeyNamePair[] productCategoryPair = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg"));
		list.add(new KeyNamePair(2, "Other"));
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		productCategoryPair = retValue;

		for (int i = 0; i < productCategoryPair.length; i++) {
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		if (AD_Role_Name.equals("Feed Sales")) {
			productCategoryField.setSelectedIndex(2);
			setold_productCategory_ID(2);
			productCategoryField.setEnabled(false);
		} else {
			KeyNamePair[] productCategoryKeyNamePair = getProductCategory();

			for (int i = 0; i < productCategoryKeyNamePair.length; i++) {
				if (productCategoryKeyNamePair[i].getName() == "" && i == 0) {
					continue;
				}
				productCategoryField.appendItem(productCategoryKeyNamePair[i].getName(), productCategoryKeyNamePair[i]);
			}
			productCategoryField.setSelectedIndex(1);
			productCategoryField.removeItemAt(2);
			setold_productCategory_ID(1);
		}
		productCategoryField.setEnabled(false);

		row1.appendCellChild(productCategoryLabel.rightAlign(), 1);
		row1.appendCellChild(productCategoryField, 2);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);

//		row1 = rows.newRow();
//		
//		//Locator
//		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
//		locatorField.setRows(1);
//		locatorField.setMold("select");
//		locatorField.setName("selectionLocator");
//		locatorField.setStyle("width:210px");  //2025-08-20
//
//		
//		for (int i = 0; i < locatorKeyNamePair.length; i++)
//		{
//			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
//		}
//		row1.appendCellChild(locatorLabel.rightAlign(),1);
//		row1.appendCellChild(locatorField,2);
//		locatorField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(bpartnerLabel.rightAlign(), 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		// bpartnerSearch.set.setStyle("width:210px"); //2025-08-20

		row1 = rows.newRow();
		int pricelist_id = 0;
		try {
			pricelist_id = getPriceListID(getOrgID());
		} catch (Exception e) {
			System.out.println("getPriceListID Exception:" + e.getMessage());
			FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
			isEntered = false;// 29 July 09
			return;
		}

		Grid parameterLayout3 = new Grid();
		parameterLayout3.setHeight("100%");

		parameterPanel.appendChild(parameterLayout3);
		rows = parameterLayout3.newRows();
		row1 = rows.newRow();

		priceListField.removeAllItems();
		KeyNamePair[] priceListKeyNamePair = getPriceLists(getOrgID());
		priceListField.setRows(1);
		priceListField.setMold("select");
		// priceListField.setStyle("width:300px");
		priceListField.setStyle("width:210px"); // 2025-08-20

		int priceList_index = 0;
		for (int i = 0; i < priceListKeyNamePair.length; i++) {
			priceListField.appendItem(priceListKeyNamePair[i].getName(), priceListKeyNamePair[i]);
			if (priceListKeyNamePair[i].getKey() != -1) {
				int pricelistid_key = priceListKeyNamePair[i].getKey();
				if (pricelistid_key == pricelist_id) {
					priceList_index = i;
				}
			}
		}

		if (priceListKeyNamePair != null && priceListKeyNamePair.length > 1) {
			priceListField.setSelectedIndex(priceList_index);
		}
		// blocked by Shusmita
		/*
		 * if(AD_Role_Name.equals("Feed Sales")) { priceListField.setEnabled(false); }
		 */

		row1.appendCellChild(priceListLabel.rightAlign(), 1);
		row1.appendCellChild(priceListField, 2);

		// 09 Oct 13
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("Activity");
		activityField.setStyle("width:210px");

		for (int i = 0; i < activityKeyNamePair.length; i++) {
			activityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
		}

		row1.appendCellChild(activityLabel.rightAlign(), 1);
		row1.appendCellChild(activityField, 2);
		activityField.addEventListener(Events.ON_SELECT, this);

		// Added on 20 Nov 13
		KeyNamePair[] shipperKeyNamePair = getShipper();
		shipperField.setRows(1);
		shipperField.setMold("select");
		shipperField.setName("Shipper");
		shipperField.setStyle("width:210px");

		for (int i = 0; i < shipperKeyNamePair.length; i++) {
			shipperField.appendItem(shipperKeyNamePair[i].getName(), shipperKeyNamePair[i]);
		}

		row1.appendCellChild(shipperLabel.rightAlign(), 1);
		row1.appendCellChild(shipperField, 2);
		shipperField.addEventListener(Events.ON_SELECT, this);

		// Description
		/*
		 * descLabel.setValue("Description"); desc = new Textbox(); desc.setValue("");
		 * desc.setWidth("250px"); row1.appendChild(descLabel.rightAlign());
		 * row1.appendChild(desc);
		 */

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		// desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel.rightAlign(), 1);
		// desc.setStyle("width:950px;left:0%");
		desc.setStyle("width:99%;left:0%"); // 2025-08-21
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 3);

		// Added By Khalid || 16, Oct, 25
		// For Total Sales Qty
		Label totalSalesLabel = new Label("Total Sales Qty:");
		totalSalesLabel.setStyle("font-weight: bold;color:#666699");
		Textbox totalSalesField = new Textbox();
		totalSalesField.setValue("0");
		totalSalesField.setReadonly(true);
		totalSalesField.setStyle("width:99%; font-weight: bold; background-color: #F0F0F0");

		row1.appendCellChild(totalSalesLabel.rightAlign(), 1);
		row1.appendCellChild(totalSalesField, 4);
		// End

		// 21 Aug 25 by Shanzida
		KeyNamePair[] vaccineKeyNamePair = getVaccine("" + 0);
		vaccineField.setRows(1);
		vaccineField.setMold("select");
		vaccineField.setName("Vaccine");
		vaccineField.setStyle("width:210px");

		for (int i = 0; i < vaccineKeyNamePair.length; i++) {
			vaccineField.appendItem(vaccineKeyNamePair[i].getName(), vaccineKeyNamePair[i]);
		}

		row1.appendCellChild(vaccineLabel.rightAlign(), 1);
		row1.appendCellChild(vaccineField, 2);
		vaccineField.addEventListener(Events.ON_SELECT, this);
		// end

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
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText("SalesDate");
		priceListLabel.setValue("PriceList");
		activityLabel.setValue("Activity"); // 09 Oct 13
		shipperLabel.setValue("Shipper"); // 20 Nov 13
		vaccineLabel.setValue("Vaccine"); // 2025-08-21
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");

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
		// org
		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		// wh
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		// wareHouseField.setStyle("width:250px");
		wareHouseField.setStyle("width:210px"); // 2025-08-21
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
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		// product category
		Label productCategoryLabel = new Label("ProductCategory:");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		// productCategoryField.setStyle("width:250px");
		productCategoryField.setStyle("width:210px"); // 2025-08-21

		KeyNamePair[] productCategoryPair = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg"));
		list.add(new KeyNamePair(2, "Other"));
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		productCategoryPair = retValue;

		for (int i = 0; i < productCategoryPair.length; i++) {
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		if (AD_Role_Name.equals("Feed Sales")) {
			productCategoryField.setSelectedIndex(2);
			setold_productCategory_ID(2);
			productCategory_ID = 2;
			productCategoryField.setEnabled(false);

		} else {
			KeyNamePair[] productCategoryKeyNamePair = getProductCategory();

			for (int i = 0; i < productCategoryKeyNamePair.length; i++) {
				if (productCategoryKeyNamePair[i].getName() == "" && i == 0) {
					continue;
				}
				productCategoryField.appendItem(productCategoryKeyNamePair[i].getName(), productCategoryKeyNamePair[i]);
			}
			productCategoryField.setSelectedIndex(1);
			setold_productCategory_ID(1);
			productCategoryField.removeItemAt(2);
			productCategory_ID = 1;
		}

		row1.appendCellChild(productCategoryLabel.rightAlign(), 1);
		row1.appendCellChild(productCategoryField, 2);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		// locatorField.setStyle("width:250px");
		locatorField.setStyle("width:210px"); // 2025-08-21
		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			// 22 March 10
			if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
				if (locatorKeyNamePair[i].getKey() != -1) {
					M_Locator_ID = locatorKeyNamePair[i].getKey();
				}
			}
		}
		if (locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
			locatorField.setSelectedIndex(1);
		}

		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(bpartnerLabel.rightAlign(), 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);

		row1 = rows.newRow();
		int pricelist_id = 0;
		try {
			pricelist_id = getPriceListID(getOrgID());
		} catch (Exception e) {
			System.out.println("getPriceListID Exception:" + e.getMessage());
			FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
			isEntered = false;// 29 July 09
			return;
		}

		Grid parameterLayout3 = new Grid();
		parameterLayout3.setHeight("100%");

		parameterPanel.appendChild(parameterLayout3);
		rows = parameterLayout3.newRows();
		row1 = rows.newRow();

		priceListField.removeAllItems();
		KeyNamePair[] priceListKeyNamePair = getPriceLists(getOrgID());
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setStyle("width:210px");

		int priceList_index = 0;
		for (int i = 0; i < priceListKeyNamePair.length; i++) {
			priceListField.appendItem(priceListKeyNamePair[i].getName(), priceListKeyNamePair[i]);
			if (priceListKeyNamePair[i].getKey() != -1) {
				int pricelistid_key = priceListKeyNamePair[i].getKey();
				if (pricelistid_key == pricelist_id) {
					priceList_index = i;
				}
			}
		}

		if (priceListKeyNamePair != null && priceListKeyNamePair.length > 1) {
			priceListField.setSelectedIndex(priceList_index);
		}
		// blocked by Shusmita
		/*
		 * if(AD_Role_Name.equals("Feed Sales")) { priceListField.setEnabled(false); }
		 */
		row1.appendCellChild(priceListLabel.rightAlign(), 1);
		row1.appendCellChild(priceListField, 3);

		// 09 Oct 13
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("Activity");
		activityField.setStyle("width:210px");

		for (int i = 0; i < activityKeyNamePair.length; i++) {
			activityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
		}

		row1.appendCellChild(activityLabel.rightAlign(), 1);
		row1.appendCellChild(activityField, 2);
		activityField.addEventListener(Events.ON_SELECT, this);

		// Added on 20 Nov 13
		KeyNamePair[] shipperKeyNamePair = getShipper();
		shipperField.setRows(1);
		shipperField.setMold("select");
		shipperField.setName("Shipper");
		shipperField.setStyle("width:210px");

		for (int i = 0; i < shipperKeyNamePair.length; i++) {
			shipperField.appendItem(shipperKeyNamePair[i].getName(), shipperKeyNamePair[i]);
		}

		row1.appendCellChild(shipperLabel.rightAlign(), 1);
		row1.appendCellChild(shipperField, 2);
		shipperField.addEventListener(Events.ON_SELECT, this);

		// Description
		/*
		 * descLabel.setValue("Description"); desc = new Textbox(); desc.setValue("");
		 * desc.setWidth("250px"); row1.appendChild(descLabel.rightAlign());
		 * row1.appendChild(desc);
		 */

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		// Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		// desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel.rightAlign(), 1);
		// desc.setStyle("width:950px;left:0%");
//		desc.setStyle("width:570px;left:0%"); // 2025-08-21
		desc.setStyle("width:99%;left:0%");// 2025-10-19 || Khalid
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc, 3);

		// Added By Khalid || 16, Oct, 25
		// For Total Sales Qty
		Label totalSalesLabel = new Label("Total Sales Qty:");
		totalSalesLabel.setStyle("font-weight: bold;color:#666699");
		Textbox totalSalesField = new Textbox();
		totalSalesField.setValue("0");
		totalSalesField.setReadonly(true);
		totalSalesField.setStyle("width:99%; font-weight: bold; background-color: #F0F0F0");

		row1.appendCellChild(totalSalesLabel.rightAlign(), 1);
		row1.appendCellChild(totalSalesField, 4);
		// End

		// 21 Aug 25 by Shanzida
		KeyNamePair[] vaccineKeyNamePair = getVaccine("" + 0);
		vaccineField.setRows(1);
		vaccineField.setMold("select");
		vaccineField.setName("Vaccine");
		vaccineField.setStyle("width:210px");

		for (int i = 0; i < vaccineKeyNamePair.length; i++) {
			vaccineField.appendItem(vaccineKeyNamePair[i].getName(), vaccineKeyNamePair[i]);
		}

		row1.appendCellChild(vaccineLabel.rightAlign(), 1);
		row1.appendCellChild(vaccineField, 2);
		vaccineField.addEventListener(Events.ON_SELECT, this);
		// end

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel2

	// ================= Added by Shusmita on 15-05-2016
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
				+ " AND IsActive = 'Y' " // Added by Shohorab on 28Oct2013
				+ " And isintransit = 'N' " + " ORDER BY Value"; // 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getActivity
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT C_Activity_ID,Value  FROM  C_Activity  " + "WHERE isActive='Y' AND  AD_Client_ID="
				+ AD_Client_ID + " ORDER BY Value"; // 09 Oct 13 by shusmita

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Activity", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getActivity

	private KeyNamePair[] getShipper() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT M_Shipper_ID,name  FROM  M_Shipper  " + "WHERE isActive='Y' AND  AD_Client_ID="
				+ AD_Client_ID + " ORDER BY name"; // 20 Nov 13 by shusmita

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Shipper", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getShipper

	// 2025-08-21 added by shanzida
	private KeyNamePair[] getVaccine(String M_Locator_ID) {
		// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " SELECT 1 pp_id, split_part(ma.description, '_', 3) as dds    FROM m_storageonhand s  " +
		// " JOIN m_product p ON s.m_product_id = p.m_product_id " +
				" JOIN m_attributesetinstance ma ON s.m_attributesetinstance_id = ma.m_attributesetinstance_id   "
				+ " WHERE s.m_locator_id =  " + M_Locator_ID
				+ " AND (length(ma.description) - length(replace(ma.description, '_', '')) >1) " + " GROUP BY dds  "
				+ " having coalesce(sum(s.qtyonhand) ,0)>0 ORDER BY dds";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}

	// end
	/**
	 * Get Array of getPriceLists
	 * 
	 * @return priceList
	 */
	/*
	 * private KeyNamePair[] getPriceLists(int Org_ID) { PreparedStatement pstmt =
	 * null; ResultSet rs = null; ArrayList<KeyNamePair> list = new
	 * ArrayList<KeyNamePair>(); list.add (new KeyNamePair(-1, "")); int
	 * priceListID=0; String AD_Role_Name=Env.getContext(Env.getCtx(),
	 * "#AD_Role_Name"); int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
	 * if(AD_Role_Name.equals("Feed Sales")) { priceListID=1000015; KeyNamePair pp =
	 * new KeyNamePair(priceListID, "Feed Sales Price List");//--pricelist id,name
	 * list.add(pp); } else if(AD_Role_Name.equals("Chick Sales")) { String sql =
	 * ""; try {
	 * 
	 * sql = ""+ " select " + " M_PriceList_ID,name"+ " from " + " M_PriceList   " +
	 * " WHERE " + " ad_org_id="+Org_ID+ " AND AD_Client_ID="+AD_Client_ID+
	 * " order by Name" + ""; // System.out.println("sql"+sql); pstmt =
	 * DB.prepareStatement(sql.toString(), null); rs = pstmt.executeQuery(); while
	 * (rs.next()) { KeyNamePair pp = new KeyNamePair(rs.getInt(1),
	 * rs.getString(2));//--pricelist id,name list.add(pp); } rs.close();
	 * pstmt.close(); } catch (SQLException e) { log.log(Level.SEVERE,
	 * sql.toString(), e); } } else { String sql = ""; try {
	 * 
	 * sql = ""+ " select " + " M_PriceList_ID,name"+ " from " + " M_PriceList   " +
	 * " WHERE " + " AD_Client_ID="+AD_Client_ID+ " order by Name" + ""; //
	 * System.out.println("sql"+sql); pstmt = DB.prepareStatement(sql.toString(),
	 * null); rs = pstmt.executeQuery(); while (rs.next()) { KeyNamePair pp = new
	 * KeyNamePair(rs.getInt(1), rs.getString(2));//--pricelist id,name
	 * list.add(pp); } rs.close(); pstmt.close(); } catch (SQLException e) {
	 * log.log(Level.SEVERE, sql.toString(), e); } } KeyNamePair[] retValue = new
	 * KeyNamePair[list.size()]; list.toArray(retValue); return retValue; } //
	 * getPriceLists
	 */

	// changed on 16 Nov 2013
	private KeyNamePair[] getPriceLists(int Org_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT M_PriceList_ID,name  FROM  M_PriceList  "
				+ "WHERE isActive='Y' AND issopricelist='Y' AND AD_Client_ID=" + AD_Client_ID + " ORDER BY name";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_PriceList", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // by Shusmita

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators1(String qryExtn) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE " + qryExtn + " AND IsActive = 'Y'" // Added
																														// by
																														// Shohorab
																														// on
																														// 28Oct2013
				+ " And isintransit = 'N' " + " ORDER BY Value"; // 17 June 09
		;
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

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
		m_SalesQtyList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();
		summaryMapWithDate.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.appendChild(statusBar);
		form.setBorder("normal");

		Caption title = new Caption("Products In Location");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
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

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}

		if (productCategory_ID == 1) {
			productList = this.getProductListWithAttribute(AD_Org_ID, M_Locator_ID);
		} else if (productCategory_ID == 2) {
			productList = this.getProductListWithOutAttribute(AD_Org_ID, M_Locator_ID);
		} else {
			if (productCategory_ID > 2) {
				productList = this.getProductListWithCategory(AD_Org_ID, M_Locator_ID, productCategory_ID);
			}
		}

		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();

			Label t = new Label("select");
			productColRow.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Code");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			// 2025-08-24 added by shanzida
			t = new Label("Product");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Attribute");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			// end
			t = new Label("AvailableQty");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");
			t = new Label("SalesQty");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:160px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
//			BigDecimal total_AvlQty=Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addProductLine(productLine);
//				//11 Oct 09
//				 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
//				 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
//				 if(m_AvlQty.signum()>-1)
//				 {	 
//					 total_AvlQty=total_AvlQty.add(m_AvlQty);
//				 }
			}
//			if(productCategory_ID==1)
//			{	
//				summaryRow =summaryRows.newRow();
//				Label a=new Label("GrandTotal:"+total_AvlQty);
//				a.setStyle("color:green;font-size:10pt");
//				summaryRow.appendChild(a);
//				if(summaryMap !=null && summaryMap.size()>0)
//				{	
//					summaryRow=summaryRows.newRow();
//					t=new Label("Total");
//					t.setStyle("font-weight:bold");
//					summaryRow.appendChild(t);
//					
//					Set entries = summaryMap.entrySet();
//				    Iterator it = entries.iterator();
//				    while (it.hasNext()) 
//				    {
//				      Map.Entry entry = (Map.Entry) it.next();
//				      Vector v1=new Vector();
//				      v1=(Vector)entry.getValue();
//				      String prodVal=(String)v1.get(0);
//				      BigDecimal qty1=(BigDecimal)v1.get(1);
//				      summaryRow=summaryRows.newRow();
//				      t=new Label(prodVal+"="+qty1+"");
//				      t.setStyle("color:blue;font-size:8pt");
//				      summaryRow.appendChild(t);
//				    }
//				}
//				productListPanel.appendChild(summaryLayout);
//			}

			// ============Ayesha
			if (productCategory_ID == 1) {
				productListPanel.setHeight("250px");
				summaryRow = summaryRows.newRow();
				Label a = new Label("ProductiondateWise Available Qty:");
				a.setStyle("font-weight: bold;color:green;font-size:10pt");
				summaryRow.appendCellChild(a, 3);

				summaryRow = summaryRows.newRow();
				a = new Label("Product");
				a.setStyle("color:green;font-size:10pt");
				summaryRow.appendCellChild(a, 1);

				a = new Label("ProductionDate");
				a.setStyle("color:green;font-size:10pt");
				summaryRow.appendCellChild(a, 1);

				a = new Label("Available Qty");
				a.setStyle("color:green;font-size:10pt");
				summaryRow.appendCellChild(a, 5);

				if (summaryMapWithDate != null && summaryMapWithDate.size() > 0) {
					summaryRow = summaryRows.newRow();

					Set entries = summaryMapWithDate.entrySet();
					Iterator it = entries.iterator();
					while (it.hasNext()) {
						int cnt = 0;
						Map.Entry entry = (Map.Entry) it.next();
						int M_Product_ID = Integer.valueOf(entry.getKey() + "").intValue();
						MProduct prod = new MProduct(Env.getCtx(), M_Product_ID, null);

						ArrayList list = (ArrayList) entry.getValue();

						for (int l = 0; l < list.size(); l++) {

							summaryRow = summaryRows.newRow();

							if (cnt == 0) {
								t = new Label(prod.getValue());
								t.setStyle("font-weight: bold;color:#666699");
								summaryRow.appendCellChild(t, 1);
								cnt = 1;
							} else {
								t = new Label("");
								summaryRow.appendCellChild(t, 1);
							}

							Vector line = (Vector) list.get(l);
							Timestamp date = (Timestamp) line.get(0);
							BigDecimal avalqty = (BigDecimal) line.get(1);

							t = new Label(date.toString().substring(0, 10));
							summaryRow.appendCellChild(t, 1);

							t = new Label(avalqty.toString());
							summaryRow.appendCellChild(t, 5);

						}

					}
				}
				productListPanel.appendChild(summaryLayout);
			}

			// ============Ayesha
			log.fine("#" + productList.size());
		}
	} // addBOMLines

	public ArrayList getProductListWithAttribute(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		sql = new StringBuffer("");
		if (VaccineName != null && !VaccineName.trim().isEmpty()) {
			sqlExt1 = " and split_part(ma.description, '_', 3) = '" + VaccineName + "' ";
		}

//		sql.append(
//		/*		" SELECT  "+
//				" s.M_Product_ID,p.Value,p.Name,"+ //1.2.3
//				" case when max(stdprecision)>0 then trunc(sum(coalesce(s.qtyonhand,0)),2) else trunc(sum(coalesce(s.qtyonhand,0)),0) end AS avlQty , "+ //4 changed by Shusmita to take two digit after decimal point and omit reserved qty on 2016-04-26
//				" sum ((case when stdprecision>0 then trunc((coalesce(s.qtyReserved,0)),2) else trunc((coalesce(s.qtyReserved,0)),0) end)) as qtyReseved "+ //5
//				" FROM M_Storage s   "+
//				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "+
//				" Left JOIN C_UOM u ON (u.C_UOM_ID=p.C_UOM_ID) "+
//				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id in (1000058,1000059)) "+ //Bird,Egg
//				" WHERE   "+
//				" s.M_Locator_ID = "+ M_Locator_ID +
//				" AND  s.AD_Client_ID =" + AD_Client_ID +
//				" AND  s.AD_Org_ID    = "+ AD_Org_ID    +
//				" group by s.M_Product_ID,p.Name,p.Value "+
//				" having (case when max(stdprecision)>0 then trunc(sum(coalesce(s.qtyonhand,0)),2) else trunc(sum(coalesce(s.qtyonhand,0)),0) end) <> 0 " +
//				"	 " +
//				" order by p.Name,p.Value"+	*/
//				" SELECT "+
//				" s.M_Product_ID, max(p.Value) as Value, max(p.Name) as Name, "+
//				" trunc(sum(coalesce(s.qtyonhand,0)),0) as avlQty, "+
//				" trunc(sum(coalesce(s.qtyonhand,0)),0) as qtyonhand "+
//				" FROM "+
//				" M_StorageOnhand s "+
//				" JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID) "+
//				" WHERE "+
//				" s.M_Locator_ID = "+ M_Locator_ID +
//				" AND exists(select 1 from m_product_category pc where pc.m_product_category_id = p.m_product_category_id "
//				+ "AND ( pc.m_product_category_parent_id in (1000058,1000059)"
//				+ "     or pc.m_product_category_parent_id in " + 
//				" ( select m_product_category_id from m_product_category where name ='DOC'))"
//				+ ") "+	//Bird,Egg
//				" AND  s.AD_Client_ID =" + AD_Client_ID +
//				" AND  s.AD_Org_ID    = "+ AD_Org_ID    +
//				" AND s.qtyonhand<>0 "+
//				" group by s.M_Product_ID "+
//				" having trunc(sum(coalesce(s.qtyonhand,0))) <> 0 " +
//				" order by Name,Value"+
//		 		"");
		// 2025-08-24 added by shanzida
		sql.append(" SELECT " + " s.M_Product_ID, max(p.Value) as Value, max(p.Name) as Name, "
				+ " trunc(sum(coalesce(s.qtyonhand,0)),0) as avlQty, "
				+ " trunc(sum(coalesce(s.qtyonhand,0)),0) as qtyonhand ,ma.m_attributesetinstance_id,ma.description attribute"
				+ " FROM " + " M_StorageOnhand s " + " JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID) "
				+ "  JOIN m_attributesetinstance ma ON (s.m_attributesetinstance_id = ma.m_attributesetinstance_id)"
				+ " WHERE " + " s.M_Locator_ID = " + M_Locator_ID
				+ " AND exists(select 1 from m_product_category pc where pc.m_product_category_id = p.m_product_category_id "
				+ "AND ( pc.m_product_category_parent_id in (1000058,1000059)"
				+ "     or pc.m_product_category_parent_id in "
				+ " ( select m_product_category_id from m_product_category where name ='DOC'))" + ") " + // Bird,Egg
				" AND  s.AD_Client_ID =" + AD_Client_ID + " AND  s.AD_Org_ID    = " + AD_Org_ID
				+ " AND  s.qtyonhand<>0  " + sqlExt1 + " group by s.M_Product_ID,ma.m_attributesetinstance_id "
				+ " having trunc(sum(coalesce(s.qtyonhand,0))) <> 0 "
				+ " order by Name,Value,ma.m_attributesetinstance_id" + "");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ===========line2[available qty]
				line.add("0"); // ===========line3[reserved qty]
				line.add(rs.getInt(6)); // attribute id 2025-08-24 added by shanzida
				line.add(rs.getString(7)); // attribute 2025-08-24 added by shanzida

				data.add(line);

				// ==========Ayesha 21/07/2020
				ArrayList infoList = getDateWiseAvailabeQty(rs.getInt(1), AD_Org_ID, AD_Client_ID, M_Locator_ID);
				if (infoList.size() > 0) {
					summaryMapWithDate.put(rs.getInt(1), infoList);
				}
				// ============Ayesha

				count++;
				if (count == 200)
					break;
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
	 * 11 Nov 09
	 */
	public ArrayList getProductListWithOutAttribute(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT " + " s.M_Product_ID, max(p.Value) as Value, max(p.Name) as Name, "
				+ " trunc(sum(coalesce(s.qtyonhand,0)),0) as avlQty, "
				+ " trunc(sum(coalesce(s.qtyonhand,0)),0) as qtyonhand " + " FROM " + " M_StorageOnhand s "
				+ " JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID) " + " WHERE " + " s.M_Locator_ID = "
				+ M_Locator_ID
				+ " AND exists(select 1 from m_product_category pc where pc.m_product_category_id = p.m_product_category_id"
				+ " AND ( pc.m_product_category_parent_id in (1000058,1000059)"
				+ "     or pc.m_product_category_parent_id in "
				+ " ( select m_product_category_id from m_product_category where name ='DOC'))" + ") " + // Bird,Egg
				" AND  s.AD_Client_ID =" + AD_Client_ID + " AND  s.AD_Org_ID    = " + AD_Org_ID + " AND s.qtyonhand<>0 "
				+ " group by s.M_Product_ID " + " having trunc(sum(coalesce(s.qtyonhand,0))) <> 0 "
				+ " order by Name,Value" +
				/*
				 * + "SELECT  "+ " s.M_Product_ID,p.Value,p.Name,"+ //1.2.3
				 * " case when max(stdprecision)>0 then trunc(sum(coalesce(s.qtyonhand,0)),2) else trunc(sum(coalesce(s.qtyonhand,0)),0) end AS avlQty , "
				 * + //4 changed by Shusmita to take two digit after decimal point and omit
				 * reserved qty on 2016-04-26
				 * " sum ((case when stdprecision>0 then trunc((coalesce(s.qtyreserved,0)),2) else trunc((coalesce(s.qtyreserved,0)),0) end)) as qtyReseved "
				 * + //5 " FROM M_Storage s   "+
				 * " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "+
				 * " Left JOIN C_UOM u ON (u.C_UOM_ID=p.C_UOM_ID) "+
				 * " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) "
				 * + //Feed " WHERE   "+ " s.M_Locator_ID = "+ M_Locator_ID +
				 * " AND  s.AD_Client_ID =" + AD_Client_ID + " AND  s.AD_Org_ID    = "+
				 * AD_Org_ID + " AND  p.isBom='Y'  "+
				 * " group by s.M_Product_ID ,p.Value,p.Name"+
				 * " having (case when max(stdprecision)>0 then trunc(sum(coalesce(s.qtyonhand,0)),2) else trunc(sum(coalesce(s.qtyonhand,0)),0) end) <> 0 "
				 * + " order by p.Name,p.Value"+
				 */
				"");

		// System.out.println("getProductListWithOutAttribute
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ===========line2[available qty]
				line.add("0"); // ===========line3[reserved qty]
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// }
		// }
		// System.out.println("data::"+data);
		return data;
	}

	public ArrayList getProductListWithCategory(int AD_Org_ID, int M_Locator_ID, int category_id) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT " + " s.M_Product_ID, max(p.Value) as Value, max(p.Name) as Name, "
				+ " trunc(sum(coalesce(s.qtyonhand,0)),0) AS avlQty, "
				+ " trunc(sum(coalesce(s.qtyonhand,0)),0) as qtyonhand " + " FROM " + " M_StorageOnhand s "
				+ " JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID) " + " WHERE " + " s.M_Locator_ID = "
				+ M_Locator_ID
				+ " AND exists(select 1 from m_product_category pc where pc.m_product_category_id = p.m_product_category_id AND pc.m_product_category_parent_id = 1000001) "
				+ // Feed
				" AND  s.AD_Client_ID =" + AD_Client_ID + " AND  s.AD_Org_ID    = " + AD_Org_ID + " AND  p.isBom='Y' "
				+ " AND s.qtyonhand<>0 " + " group by s.M_Product_ID "
				+ " having trunc(sum(coalesce(s.qtyonhand,0)),0) <> 0 " + " order by Name,Value " + "");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ===========line2[available qty]
				line.add("0"); // ===========line3[reserved qty]
				data.add(line);
				count++;
				if (count == 200)
					break;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;
	}

	/**
	 * Add ProductLine to this. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine) {
		int productId = 0, attributesetinstance_id = 0; // 2025-08-24 added by shanzida;
		String availableQty = "";
		String reservedQty = "", attribute = "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();
		MProduct product = new MProduct(Env.getCtx(), productId, null);
		availableQty = (String) productLine.get(2);
		// reservedQty=(String)productLine.get(3);
		attributesetinstance_id = (Integer) productLine.get(4);
		attribute = (String) productLine.get(5); // attribute added 2025-08-24
		if (product == null)
			return;
		addDisplay(product, availableQty, reservedQty, attribute); // attribute added 2025-08-24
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

	private void addDisplay(MProduct product, String availableQty, String reservedQty, String attribute) // attribute
																											// added
																											// 2025-08-24)
	{
		productRow = productRows.newRow();
		// select
		boolean selected = true;
		// String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getName();
		String productValue = product.getValue();
		m_productList.add(new Integer(M_Product_ID));
		// add product Name
		Label label = new Label(product.getValue());
		label.setTooltiptext(productValue);
		productRow.appendCellChild(label, 2);
		// 2025-08-24 added by shanzida
		Label labelname = new Label(product.getName());
		labelname.setTooltiptext(productName);
		productRow.appendCellChild(labelname, 2);

		Label labelattribute = new Label(attribute);
		labelattribute.setTooltiptext(attribute);
		productRow.appendCellChild(labelattribute, 2);
		// end 2025-08-24
		// add avl Qty
		Label labelAvailableQty = new Label(availableQty);
		labelAvailableQty.setTooltiptext("ReservedQty:  " + reservedQty); // 11 May 10
		productRow.appendCellChild(labelAvailableQty, 2);
		m_AvlQtyList.add(availableQty);

		Textbox salesQty = new Textbox();
		salesQty.setValue("0");
		salesQty.setWidth("70px");
		salesQty.setEnabled(false);

		// Added by Khalid || 16-Oct-2025
		// change listener for total sales quantity track
		salesQty.addEventListener(Events.ON_CHANGE, new EventListener<Event>() {
			@Override
			public void onEvent(Event event) throws Exception {
				// Validate the input first
				String value = salesQty.getValue();
				if (value != null && !value.trim().isEmpty()) {
					try {
						new BigDecimal(value.trim());
					} catch (NumberFormatException e) {
						salesQty.setValue("0");
					}
				} else {
					salesQty.setValue("0");
				}
				updateTotalSalesQty();
			}
		});// End || Khalid

		productRow.appendCellChild(salesQty, 2);
		m_SalesQtyList.add(salesQty);

		BigDecimal a = new BigDecimal(availableQty);
		if (a.signum() != 1) {
			cb.setEnabled(false);
			salesQty.setEnabled(false);
		} else {
			// 12 Oct 09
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
		if (orgFieldValue != null) {
			AD_Org_ID = Integer.valueOf(orgFieldValue + "").intValue();
			setOrgID(AD_Org_ID);
		}

		ListItem listitemProductCategory = productCategoryField.getSelectedItem();
		Object productCategoryFieldvalue = null;
		KeyNamePair productCategoryFieldKeyNamePair = null;
		if (listitemProductCategory != null) {
			productCategoryFieldKeyNamePair = (KeyNamePair) listitemProductCategory.getValue();
			productCategoryFieldvalue = productCategoryFieldKeyNamePair.getKey();
			productCategory_ID = Integer.valueOf(productCategoryFieldvalue + "").intValue();
			old_productCategory_ID = getold_productCategory_ID();
			// 21 March 10
			// if the category changed
			if (old_productCategory_ID != productCategory_ID) {
				locatorField.clearSelection();
				clearSelection();
				M_Locator_ID = 0;
			}
			setold_productCategory_ID(productCategory_ID);
		}

		// Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			
			// Update total sales quantity when selection changes || Added By Khalid || 19-Oct-2025
						updateTotalSalesQty();
						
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

		else if (source == locatorField) {
			dispose(); // 23 Mar 10
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
				// 2025-08-24 added by shanzida
				if (M_Locator_ID > 0) {
					vaccineField.removeAllItems();
					KeyNamePair[] keyNamePair = getVaccine("" + M_Locator_ID);
					for (int i = 0; i < keyNamePair.length; i++) {
						vaccineField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
				// end
				createMainPanel();
				enableOK();
			}
		}
		// 2025-08-24 added by shanzida
		else if (source == vaccineField) {
			dispose();
			ListItem listitemVaccine = vaccineField.getSelectedItem();
			Object VaccineFieldvalue = null;
			KeyNamePair VaccineFieldKeyNamePair = null;
			if (listitemVaccine != null) {
				VaccineFieldKeyNamePair = (KeyNamePair) listitemVaccine.getValue();
				VaccineFieldvalue = VaccineFieldKeyNamePair.getKey();
				VaccineFieldvalue = VaccineFieldKeyNamePair.getKey();
				VaccineName = listitemVaccine.getLabel();
				createMainPanel();
				enableOK();
			}
		}
		// end

		// 09 Oct 13 by shusmita
		else if (source == activityField) {
			ListItem listitemactivity = activityField.getSelectedItem();
			Object activityFieldvalue = null;
			KeyNamePair activityFieldKeyNamePair = null;
			if (listitemactivity != null) {
				activityFieldKeyNamePair = (KeyNamePair) listitemactivity.getValue();
				activityFieldvalue = activityFieldKeyNamePair.getKey();
				C_Activity_ID = Integer.valueOf(activityFieldvalue + "").intValue();
				// System.out.println("Activity ID : "+C_Activity_ID);
			}
		}

		// 20 Nov 13 by shusmita
		else if (source == shipperField) {
			ListItem listitemShipper = shipperField.getSelectedItem();
			Object shipperFieldvalue = null;
			KeyNamePair shipperFieldKeyNamePair = null;
			if (listitemShipper != null) {
				shipperFieldKeyNamePair = (KeyNamePair) listitemShipper.getValue();
				shipperFieldvalue = shipperFieldKeyNamePair.getKey();
				M_Shipper_ID = Integer.valueOf(shipperFieldvalue + "").intValue();
			}
		}

		else if (source == wareHouseField) {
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
		} else if (source == orgField) {
		}
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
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
				MBPartner mBPartner = null;
				if (m_C_BPartner_ID != 0) {
					mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
				}
				if (mBPartner == null) {
					FDialog.error(m_WindowNo, form, "FillMandatory",
							"select Bussness Parner to whom you want to sell.");
					isEntered = false;// 29 July 09
					return;
				}

				if (C_Activity_ID <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Activity  with which you want to sell.");
					isEntered = false;// 09 Oct 13 by shusmita
					return;
				}

				/*
				 * if(M_Shipper_ID <= 0)//less than or equal { FDialog.error(m_WindowNo, form,
				 * "FillMandatory", "select Shipper with which you want to sell.");
				 * isEntered=false;// 09 Oct 13 by shusmita return; } //blocked by Shusmita on
				 * 27 Nov 13
				 */

				// PriceList
				Object priceListFieldvalue = null;
				ListItem priceListFieldlistitem = priceListField.getSelectedItem();
				KeyNamePair priceListFieldKeyNamePair = null;
				int priceList_ID = 0;
				String priceListFieldName = "";
				if (priceListFieldlistitem != null) {
					priceListFieldKeyNamePair = (KeyNamePair) priceListFieldlistitem.getValue();
					priceListFieldvalue = priceListFieldKeyNamePair.getKey();
					priceListFieldName = priceListFieldKeyNamePair.getName();
				}
				if (priceListFieldvalue != null) {
					priceList_ID = Integer.valueOf(priceListFieldvalue + "").intValue();
					if (priceList_ID <= 0)// less than or equal
					{
						FDialog.error(m_WindowNo, form, "FillMandatory",
								"select correct pricelist with which you want to sell.");
						isEntered = false;// 29 July 09
						return;
					}
				}

				// 04 June 09
				String givenMovementList_msg = "<b><font size=1>Confirm Sales Qty.</font></b>";
				givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
						+ "<td><font size=1>Product</font></td>";
				if (productCategory_ID == 1) {
					givenMovementList_msg = givenMovementList_msg + "<td><font size=1>AttributeSetInstance</font></td>";
				}
				givenMovementList_msg = givenMovementList_msg + "<td><font size=1>AvailableQty</font></td>"
						+ "<td><font size=1>SalesQty</font></td>" + "<td><font size=1>Price</font></td>"
						+ "<td><font size=1>TotalPrice</font></td>" + "</tr>";

				BigDecimal TotalQty = Env.ZERO;
				BigDecimal gradTotalPrice = Env.ZERO;
				String productName = "";
				MProduct product1 = null;
				Timestamp dateOrdered = (Timestamp) dateField.getValue();

				HashMap hm = new HashMap();
				HashMap salesMap = new HashMap(); // 12 Oct 09
				// validations
				boolean isAtLeastOneSelected = false;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						TotalQty = Env.ZERO;
						isAtLeastOneSelected = true;
						int M_Product_ID = ((Integer) m_productList.get(i)).intValue();
						product1 = new MProduct(Env.getCtx(), M_Product_ID, null);
						productName = product1.getName();

						// 2025-08-24 added by shanzida
						int attributesetinstance_id = 0;
						String attributesetinstanceDESC = "";
						Vector pLine = (Vector) productList.get(i);
						if (pLine != null && pLine.size() > 0) {
							attributesetinstance_id = (Integer) pLine.get(4);
							attributesetinstanceDESC = (String) pLine.get(5);
							if (attributesetinstance_id <= 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"Product Attribute Inventory is not Available.");
								return;
							}
						}
						//

						String m_AvlQty_str = (String) m_AvlQtyList.get(i);
						BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);
						String mAttributeSetInstanceFromDesc = attributesetinstanceDESC; // "" to
																							// attributesetinstanceDESC
																							// added 2025-08-24
						BigDecimal salesQty = Env.ZERO;
						try {
							salesQty = new BigDecimal(((Textbox) m_SalesQtyList.get(i)).getValue());
						} catch (Exception e111) {
							// NumberFormatException
							System.out.println("Exception:" + e111.getMessage());
							String msg = "Give correct Entry for " + product1.getValue();
							if (!mAttributeSetInstanceFromDesc.equals(""))
								msg = msg + "[" + mAttributeSetInstanceFromDesc + "]";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered = false;// 29 July 09
							return;
						}
						TotalQty = TotalQty.add(salesQty);
						// if (sales qty) > avlQty
						if (salesQty.compareTo(m_AvlQty) == 1) {
							String msg = "<font size=2>Sales Qty  must be less than or equal to avlQty for "
									+ product1.getValue() + "</font>";
							if (!mAttributeSetInstanceFromDesc.equals(""))
								msg = "<font size=2>Sales Qty  must be less than or equal to avlQty for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]</font>";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered = false;// 29 July 09
							return;
						}
						if (salesQty.compareTo(Env.ZERO) <= 0) {
							String msg = "<font size=2>Sales Qty can not be less than/equal Zero for "
									+ product1.getValue() + "</font>";
							if (!mAttributeSetInstanceFromDesc.equals(""))
								msg = "<font size=2>Sales Qty can not be less than/equal Zero for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]</font>";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered = false;// 29 July 09
							return;
						}
						// 02 Dec 09
						BigDecimal Qty = Env.ZERO;
						if (hm.containsKey("" + M_Product_ID)) {
							String qty_str = (String) hm.get("" + M_Product_ID);
							Qty = new BigDecimal(qty_str);
							Qty = Qty.add(salesQty);
						} else {
							Qty = salesQty;
						}
						hm.put("" + M_Product_ID, "" + Qty);
						BigDecimal price = getProductPrice(priceList_ID, M_Product_ID, m_C_BPartner_ID, salesQty,
								dateOrdered); // 21 March 10
						if (price.compareTo(Env.ZERO) <= 0) {
							String msg = "<font size=2>Sales Price can not be less than/equal Zero for "
									+ product1.getValue() + "</font>";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered = false;// 29 July 09
							return;
						}
						BigDecimal totalPrice = Env.ZERO;
						totalPrice = salesQty.multiply(price);
						gradTotalPrice = gradTotalPrice.add(totalPrice);
						givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
								+ "<td BGCOLOR='#87AFC7'><font size=-2>" + productName + "</font></td>";
						if (productCategory_ID == 1) {
							givenMovementList_msg = givenMovementList_msg + "" + "<td BGCOLOR='#FFFF00'><font size=-2>"
									+ mAttributeSetInstanceFromDesc + "</font></td>";
						}
						givenMovementList_msg = givenMovementList_msg
								+ "<td align=right BGCOLOR='#4E9258'><font size=-2>" + m_AvlQty + "</font></td>"
								+ "<td align=right BGCOLOR='#66FFCC'><font size=-2>" + salesQty + "</font></td>"
								+ "<td align=right BGCOLOR='#66FFCC'><font size=-2>"
								+ price.setScale(2, BigDecimal.ROUND_HALF_UP) + "</font></td>"
								+ "<td align=right BGCOLOR='#66FFCC'><font size=-2>"
								+ totalPrice.setScale(2, BigDecimal.ROUND_HALF_UP) + "</font></td>" + "</tr>";

						// 12 Oct 09
						Vector v = new Vector();
						BigDecimal sumQty = Env.ZERO;
						BigDecimal qty2 = salesQty;
						if (salesMap.containsKey("" + M_Product_ID)) {
							v = (Vector) salesMap.get("" + M_Product_ID);
							BigDecimal qty1 = Env.ZERO;
							qty1 = (BigDecimal) v.get(1);
							sumQty = qty1.add(qty2);
							v.set(1, sumQty);
						} else {
							sumQty = qty2;
							v.add(0, product1.getValue());
							v.add(1, sumQty);
							salesMap.put("" + M_Product_ID, v);
						}
					}
				}

				// System.out.println("hm::"+hm);
				HashMap hm1 = null;
				String NotAvlQtyWithDiscountQty_msg = "";
				String discount_msg = "";
				boolean isPrinted_discount_msg = false;
				if (hm != null && hm.size() > 0) {
					hm1 = new HashMap();
					Vector v1 = null;
					Iterator iterator = hm.keySet().iterator();
					while (iterator.hasNext()) {
						String prdctid_str = (String) iterator.next();
						String qty_str = (String) hm.get(prdctid_str);
						int prdctid = Integer.parseInt(prdctid_str);
						BigDecimal qtySum = new BigDecimal(qty_str);
						// System.out.println("prdctid:::"+prdctid+"m_C_BPartner_ID::"+m_C_BPartner_ID+"priceList_ID::"+priceList_ID+"ad_warehouse_id::"+ad_warehouse_id);
						KfgDiscountCalc kfgDiscountCalc = new KfgDiscountCalc(prdctid, m_C_BPartner_ID, qtySum, true,
								priceList_ID, dateOrdered, ad_warehouse_id);

						v1 = kfgDiscountCalc.computeDiscount();
						// System.out.println("v1:::"+v1);
						int charge_id = 0;
						String prdNam = "";
						if (v1 != null) {
							v1.add(8, "" + M_Locator_ID);
							v1.add(9, "" + charge_id);
							// Chk for totalAvl Qty with Discount //03 Dec 09
							BigDecimal discountQty = new BigDecimal((String) v1.get(3)); // 3 = discountQty
							BigDecimal discountedPrice = new BigDecimal((String) v1.get(0)); // 3 = discountQty
							BigDecimal totalQty = qtySum.add(discountQty);
							if (summaryMap.containsKey(prdctid_str)) {
								Vector v = (Vector) summaryMap.get(prdctid_str);

								BigDecimal qty1 = Env.ZERO;
								prdNam = (String) v.get(0);
								qty1 = (BigDecimal) v.get(1);
								// System.out.println("qty1:"+qty1+"totalQty::"+totalQty+"qty1.compareTo(totalQty)::"+qty1.compareTo(totalQty)+"discountedPrice::"+discountedPrice);
								if (qty1.compareTo(totalQty) < 0) {
									NotAvlQtyWithDiscountQty_msg = NotAvlQtyWithDiscountQty_msg + "Product:" + prdNam
											+ "AvlQty:" + qty1 + "QtyWithDiscount:" + totalQty + "\n";
								}
							}
							if (!isPrinted_discount_msg) {
								discount_msg = "" + "<tr>"
										+ "<td align=right><font size=-2>Product</font></td><td><font size=-2>DiscountQty</font></td><td><font size=-2>DiscountPrice</font></td>"
										+ "</tr>";
								isPrinted_discount_msg = true;
							}

							if (!discount_msg.equals("")) {
								discount_msg = discount_msg + "<tr>" + "<td align=right><font size=-2>" + prdNam
										+ "</font></td><td><font size=-2>" + discountQty
										+ "</font></td><td><font size=-2>" + discountedPrice + "</font></td>" + "</tr>";
							}
						}
						// System.out.println("WSalesToAgent.java ===v1==="+v1);
						if (v1 != null) {
							hm1.put(prdctid_str, v1);
						}
					}
				}
				// System.out.println("WSalesToAgent.java ===hm1==="+hm1);
				// if no row selected
				if (!isAtLeastOneSelected) {
					FDialog.error(m_WindowNo, form, "Error",
							"No record has been selected.Please click on Cancel to exit.");
					isEntered = false;// 29 July 09
					return;
				}
				// 03 Dec 09
				if (!NotAvlQtyWithDiscountQty_msg.equals("")) {
					NotAvlQtyWithDiscountQty_msg = "QtyInsufficient for Giving SalesQty With DiscountQty. \n"
							+ NotAvlQtyWithDiscountQty_msg;
					FDialog.error(m_WindowNo, form, "Error", NotAvlQtyWithDiscountQty_msg);
					isEntered = false;
					return;
				}

				setDiscountMap(hm1);

				MPriceList mPriceList = null;
				MPriceListVersion mPriceListVersion = null;
				if (priceList_ID > 0) {
					mPriceList = new MPriceList(ctx, priceList_ID, null);
					mPriceListVersion = mPriceList.getPriceListVersion(dateOrdered);
				}

				if (mPriceListVersion == null) {
					FDialog.error(m_WindowNo, form, "Error",
							"No PriceListVersion for the product Found On the Sales Date.Plz select correct Sales Date.");
					isEntered = false;// 29 July 09
					return;
				}

				givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
						+ "<td BGCOLOR='#339999' colspan=3><font size=-2>PriceListVer.:" + mPriceListVersion.getName()
						+ "</font></td>" + "<td BGCOLOR='#00CC99'><font size=-2>GrandTotal:</font></td>"
						+ "<td align=right BGCOLOR='#33FF00'colspan=2><font size=-2>"
						+ gradTotalPrice.setScale(2, BigDecimal.ROUND_HALF_UP) + "</font></td>" + "</tr>";

				// 12 Oct 09
				BigDecimal qty3 = Env.ZERO;
				Set entries = salesMap.entrySet();
				Iterator it = entries.iterator();
				while (it.hasNext()) {
					Map.Entry entry = (Map.Entry) it.next();
					Vector v1 = new Vector();
					v1 = (Vector) entry.getValue();
					String prodVal = (String) v1.get(0);
					BigDecimal qty1 = (BigDecimal) v1.get(1);
					String str = prodVal + ":" + qty1;
					givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#87AFC7'><font size=-2>"
							+ prodVal + "</font></td>" + "<td align=right BGCOLOR='#FFFF00'><font size=-2>" + qty1
							+ "</font></td>" + "</tr>";
					qty3 = qty3.add(qty1);
				}
				givenMovementList_msg = givenMovementList_msg + "</td></tr>";
				givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
						+ "<td ><font size=-2>GrantTotal:</font></td>"
						+ "<td colspan=3><font size=-1><center>Product:<b>" + qty3 + "</center></b></font></td>"
						+ "</tr>" + "";
				givenMovementList_msg = givenMovementList_msg + discount_msg;
				givenMovementList_msg = givenMovementList_msg + "</table>";
				givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09

				try {
					FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {

									// 12 July 09
									if (!isSave) {
										// 22 Aug 09
										String shortage_msg1 = "";
										boolean isInsufficient = false;
										// checking for shortage of current product
										if (productCategory_ID == 1) {
											shortage_msg1 = isAvailableCurrentProducts(); // 11 Nov 09
										} else if (productCategory_ID == 2) {
											shortage_msg1 = isAvailableCurrentProducts1(); // 15 Nov 09
										} else if (productCategory_ID > 2) {
											shortage_msg1 = isAvailableCurrentProducts2();
										}

										if (shortage_msg1 != null && !shortage_msg1.equals("")) {
											isInsufficient = true;
										}
										if (isInsufficient) {
											try {
												SessionManager.getAppDesktop().closeActiveWindow();
											} catch (Exception e3) {
												System.out.println(
														"Active Desktop closing exception e3:::" + e3.getMessage());
											}
											isEntered = false;// 29 July 09
											isSave = false;
											info = shortage_msg1;
											FDialog.info(m_WindowNo, form, info);
										} else {
											cmd_save();

											if (isSave) {
												if (info != null && !info.equals("")) {
													try {
														SessionManager.getAppDesktop().closeActiveWindow();
													} catch (Exception e3) {
														System.out.println("Active Desktop closing exception e3:::"
																+ e3.getMessage());
													}
													if (info.contains("Error")) {
														FDialog.error(m_WindowNo, form, "Error", info);
													} else {
														info = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
																+ info + "</n>";

														try {
															FDialog.ask(m_WindowNo, form, info,
																	new Callback<Boolean>() {

																		@Override
																		public void onCallback(Boolean result) {
																			if (result) {
																				printShipment();
																			}
																		}
																	});
														} catch (Exception e2) {
															// TODO: handle exception
														}

													}
												}
											} else {
												FDialog.info(m_WindowNo, form, info);//
												try {
													SessionManager.getAppDesktop().closeActiveWindow();
												} catch (Exception e3) {
													System.out.println(
															"Active Desktop closing exception e3:::" + e3.getMessage());
												}
											}

										} // if(isInsufficient) else end
									} else {
										System.out.println("Record Already Saved. isEntered::" + isEntered);
										info = "Record Already Saved.";
										FDialog.info(m_WindowNo, form, info);
									} // if(!isSave) else end
									isEntered = false;// 29 July 09

								} catch (Exception e) {
									// TODO: handle exception
								}
							} else {
								isEntered = false;// 29 July 09
								return;
							} // if(ask) else end
						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
				}

			} catch (Exception e1) {
				e1.printStackTrace();
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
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
	    for (int i = 0; i < m_selectionList.size(); i++) {
	        if (source == m_selectionList.get(i)) {
	            boolean selected = isSelectionSelected(source);
	            Textbox salesQty = (Textbox) m_SalesQtyList.get(i);
	            salesQty.setEnabled(selected);

	            // If deselected, set sales quantity to 0 ||Changed By Khalid || 19-Oct, 2025
	            if (!selected) {
	                salesQty.setValue("0");
	            }
	            
	            // Always update the total display when selection changes
	            updateTotalSalesQty();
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
	private void cmd_save() throws Exception {
		save_Sales();
	} // cmd_save

	/*
	 * Changed on 2020-07-03 by Shusmita to fix Trx issues. Try catch is added.
	 */
	private void save_Sales() throws Exception {
		isSaveAll = true;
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

		MBPartner mBPartner = null;
		if (m_C_BPartner_ID != 0) {
			mBPartner = new MBPartner(ctx, m_C_BPartner_ID, null);
		}
		// PriceList
		Object priceListFieldvalue = null;
		ListItem priceListFieldlistitem = priceListField.getSelectedItem();
		KeyNamePair priceListFieldKeyNamePair = null;
		int priceList_ID = 0;
		String priceListFieldName = "";
		if (priceListFieldlistitem != null) {
			priceListFieldKeyNamePair = (KeyNamePair) priceListFieldlistitem.getValue();
			priceListFieldvalue = priceListFieldKeyNamePair.getKey();
			priceListFieldName = priceListFieldKeyNamePair.getName();
		}
		if (priceListFieldvalue != null) {
			priceList_ID = Integer.valueOf(priceListFieldvalue + "").intValue();
			if (priceList_ID <= 0)// less than or equal
			{
				FDialog.error(m_WindowNo, form, "FillMandatory",
						"select correct pricelist with which you want to sell.");
				isEntered = false;// 29 July 09
				return;
			}
		}

		if (C_Activity_ID <= 0)// less than or equal
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select Activity with which you want to sell.");
			isEntered = false;// 09 Oct 13 by shusmita
			return;
		}
		/*
		 * if(M_Shipper_ID <= 0)//less than or equal { FDialog.error(m_WindowNo, form,
		 * "FillMandatory", "select Shipper with which you want to sell.");
		 * isEntered=false;// 09 Oct 13 by shusmita return; } //blocked by Shusmita on
		 * 27 Nov 13
		 */

		boolean isSalesOrderCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalSalesQty = Env.ZERO;

		String productName = "";
		MProduct product1 = null;

		// validations
		boolean isAtLeastOneSelected = false;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				TotalQty = Env.ZERO;
				isAtLeastOneSelected = true;
				// 2025-08-24 added by shanzida
				int attributesetinstance_id = 0;
				Vector pLine = (Vector) productList.get(i);
				if (pLine != null && pLine.size() > 0) {
					attributesetinstance_id = (Integer) pLine.get(4);
					if (attributesetinstance_id <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Product Attribute Inventory is not Available.");
						return;
					}
				}
				//
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				productName = product1.getName();

				BigDecimal salesQty = new BigDecimal(((Textbox) m_SalesQtyList.get(i)).getValue());
				TotalSalesQty = TotalSalesQty.add(salesQty);

				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

				TotalQty = TotalQty.add(salesQty);
				// if (sales qty) > avlQty
				if (TotalQty.compareTo(m_AvlQty) == 1) {
					FDialog.error(m_WindowNo, form, "Error",
							"(sales qty ) must be less than or equal avlQty .[" + product1 + "]");
					isEntered = false;
					return;
				}

				int M_LocatorTo_ID = M_Locator_ID;
				if (M_LocatorTo_ID <= 0)// less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select location for [" + product1 + "]");
					isEntered = false;
					return;
				}
			}
		}

		// if no row selected
		if (!isAtLeastOneSelected) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			isEntered = false;
			return;
		}

		// Description
		String description = "";
		description = new String(desc.getValue());
		// start saving
		int mSalesOrderId = 0;
		MOrderExt mOrder = null;
		String salesOrderDocNo_str = ""; // 25 Nov 09
		BigDecimal grandTotal = Env.ZERO;

		try {

			trx = null;
			trx = Trx.get(Trx.createTrxName("WChicksSales"), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				isSaveAll = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				isEntered = false;
				return;
			}

			// for all product lines
			for (int i = 0; i < m_selectionList.size() && (isSaveAll == true); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					// insert product componenets
					int M_Product_ID = ((Integer) m_productList.get(i)).intValue();

					String m_attributesetInsFromId_str = "";
					int M_AttributeSetInstance_ID = 0;
					// 2025-08-24 added by shanzida
					Vector pLine = (Vector) productList.get(i);
					if (pLine != null && pLine.size() > 0) {
						M_AttributeSetInstance_ID = (Integer) pLine.get(4);
					}
					//
					if (productCategory_ID == 1) {
					}
					BigDecimal salesQty = new BigDecimal(((Textbox) m_SalesQtyList.get(i)).getValue());
					int C_DocType_ID = 0;
					int C_DocTypeTarget_ID = 0;
					// internal use code start
					boolean IsSOTrx = true;
					if (TotalSalesQty.compareTo(Env.ZERO) == 1 && !isSalesOrderCreated && (isSaveAll == true)) {
						mOrder = new MOrderExt(Env.getCtx(), 0, get_TrxName());
						if (description != null && (description.equals("null") || description.equals(""))) {
							description = description + "";
						} else {
							description = description + "\n";
						}
						mOrder.setDescription(description);
						mOrder.setIsSOTrx(IsSOTrx);
						mOrder.setBPartner(mBPartner);
						mOrder.setDocAction(mOrder.DOCACTION_Complete);
						if (productCategory_ID == 2) {
							C_DocTypeTarget_ID = 1000037; // KFG
						} else {
							C_DocTypeTarget_ID = 1000031; // Credit Order
						}
						mOrder.setC_DocTypeTarget_ID(C_DocTypeTarget_ID);
						mOrder.setIsApproved(true);
						mOrder.setAmountRefunded(Env.ZERO);
						mOrder.setAmountTendered(Env.ZERO);
						mOrder.setInvoiceRule(mOrder.INVOICERULE_AfterDelivery);
						mOrder.setCopyFrom("N");
						mOrder.setDeliveryRule(mOrder.DELIVERYRULE_Availability); // 12 May 10
						int C_ConversionType_ID = 114;
						mOrder.setC_ConversionType_ID(C_ConversionType_ID);
						if (productCategory_ID == 2) {
							C_DocType_ID = 1000037;// KFG
						} else {
							C_DocType_ID = 1000031;// Credit Order
						}
						mOrder.setC_DocType_ID(C_DocType_ID);
						mOrder.setM_Warehouse_ID(M_Warehouse_ID);
						mOrder.setAD_Org_ID(AD_Org_ID);
						mOrder.setDateOrdered(DateTrx);
						mOrder.setDateAcct(DateTrx);
						mOrder.setDatePromised(DateTrx);
						int SalesRep_ID = 1000000; // AdminKFG
						mOrder.setSalesRep_ID(SalesRep_ID);
						mOrder.setM_PriceList_ID(priceList_ID); // 21 March 10
						mOrder.setC_Activity_ID(C_Activity_ID); // 09 Oct 13
						if (M_Shipper_ID > 0) // added on 27 Nov 13
						{
							mOrder.setM_Shipper_ID(M_Shipper_ID); // 20 Nov 13
						}
						mOrder.set_ValueOfColumn("OrderType", M_Locator_ID + ""); //	mOrder.setOrderType(M_Locator_ID + "");// ==Ayesha for shipment for intercompany sales

						boolean isSaveSO = mOrder.save();
						if (!isSaveSO) {
							System.out.println("Sales Order not saved");
							isSaveAll = false; // added on 16 Nov
						} else {
							isSalesOrderCreated = true;
							mSalesOrderId = mOrder.get_ID();
							salesOrderDocNo_str = mOrder.getDocumentNo();
						}
					}

					BigDecimal lineNetAmt = Env.ZERO;
					if (salesQty.compareTo(Env.ZERO) == 1 && (isSaveAll == true)) {
						MOrderLine mOrderLine = null;
						boolean isSave_SalesOrderLine = false;
						if (productCategory_ID == 1 || productCategory_ID > 2) {
							PreparedStatement pstmt = null;
							int createdLine = 0;
							// Attempt 2: try to give the discount from the non selling attribute
							/* added to select m_attributesetinstance,Jan21,2019,priyanka */
							boolean dataFound = false;
							String sql = "";
							MPriceList PriceList = new MPriceList(Env.getCtx(), priceList_ID, get_TrxName());
							MProduct MP = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
							if (PriceList.getName().contains("_NextDay") && MP.getM_AttributeSet_ID() > 0) {
								sql = " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID,"
										+ " (coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnhand s "
										+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
										+ " WHERE " + " s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID= "
										+ M_Product_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID="
										+ AD_Org_ID
										+ " AND (coalesce(s.qtyonhand,0))> 0 and s.M_AttributeSetInstance_ID="
										+ M_AttributeSetInstance_ID // 2025-08-24 and
																	// s.M_AttributeSetInstance_ID="+M_AttributeSetInstance_ID
										+ " AND LENGTH(split_part(asi.description,'_',7))=10 " + // std cost" +
										" AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') = (select ('"
										+ DateTrx.toString() + "'::date -1)::date) "
										+ " ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";

							} else if (PriceList.getName().contains("Special") && MP.getM_AttributeSet_ID() > 0) {
								sql = " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID,"
										+ " (coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnhand s "
										+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
										+ " WHERE " + " s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID= "
										+ M_Product_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID="
										+ AD_Org_ID
										+ " AND (coalesce(s.qtyonhand,0))> 0  and s.M_AttributeSetInstance_ID="
										+ M_AttributeSetInstance_ID + // 2025-08-24 and
																		// s.M_AttributeSetInstance_ID="+M_AttributeSetInstance_ID
										" AND LENGTH(split_part(asi.description,'_',7)) =10 " + // std cost
										" AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') = (select ('"
										+ DateTrx.toString() + "'::date -2)::date) "
										+ " ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";

							}
							/*
							 * New block added by priyanka(March6,2019) to check storage for non attribute
							 * product
							 */
							else if (MP.getM_AttributeSet_ID() == 0) {
								sql = "SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID,"
										+ "(coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnhand s "
										+ " WHERE " + " s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID= "
										+ M_Product_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID="
										+ AD_Org_ID
										+ " AND (coalesce(s.qtyonhand,0))> 0 and s.M_AttributeSetInstance_ID="
										+ M_AttributeSetInstance_ID + // 2025-08-24 and
																		// s.M_AttributeSetInstance_ID=\"+M_AttributeSetInstance_ID
										" ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,QtyAvailable ASC ";
							} else {
								sql = " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID,"
										+ " (coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnhand s "
										+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
										+ " WHERE " + " s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID= "
										+ M_Product_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID="
										+ AD_Org_ID
										+ " AND (coalesce(s.qtyonhand,0))> 0 and s.M_AttributeSetInstance_ID="
										+ M_AttributeSetInstance_ID + // 2025-08-24 and
																		// s.M_AttributeSetInstance_ID=\"+M_AttributeSetInstance_ID
										" AND LENGTH(split_part(asi.description,'_',7)) =10 " + // std cost
										" AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') = to_date('"
										+ DateTrx + "','YYYY-MM-DD') " + // (select
										" ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";

							}

							/**
							 * Blocked by priyanka/ /* String sql = "SELECT
							 * s.M_Product_ID,s.M_AttributeSetInstance_ID," + "(coalesce(s.qtyonhand,0)) AS
							 * QtyAvailable " + " FROM M_Storage s " + " JOIN M_AttributeSetInstance asi ON
							 * (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " + " WHERE " + "
							 * s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+ " AND
							 * s.AD_Client_ID= " +AD_Client_ID+ " AND s.AD_Org_ID=" +AD_Org_ID+ " AND
							 * (coalesce(s.qtyonhand,0))> 0 " + " ORDER BY
							 * s.M_Product_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
							 */

							System.out.println("sql ::" + sql);
							pstmt = null;
							ResultSet rs = null;
							try {
								int LineNo = 0;
								pstmt = DB.prepareStatement(sql, get_TrxName());
								rs = pstmt.executeQuery();
								// int a=rs.getRow();
								// boolean dataFound = false;
								while (rs.next()) {
									if (salesQty.compareTo(Env.ZERO) <= 0) // less equal
										break;
									int d_M_Product_ID = rs.getInt("M_Product_ID");
									int d_M_AttributeSetInstance_ID = rs.getInt("M_AttributeSetInstance_ID");
									BigDecimal d_discountableQty = rs.getBigDecimal(3);
									BigDecimal d_Qty = Env.ZERO;
									if (d_discountableQty.compareTo(salesQty) >= 0) // greater / equal
									{
										// Full Qty from this attribute
										d_Qty = salesQty;
									} else if (d_discountableQty.compareTo(salesQty) < 0) // less
									{
										// Partial Qty from this attribute
										d_Qty = d_discountableQty;
									}
									dataFound = true;
									/** Create a new MOrderLine from Non selling (but in stock) attribute */
									mOrderLine = new MOrderLine(mOrder);
									mOrderLine.setAD_Org_ID(AD_Org_ID);
									mOrderLine.setM_Product_ID(M_Product_ID);
									mOrderLine.setM_AttributeSetInstance_ID(d_M_AttributeSetInstance_ID);
									mOrderLine.setQty(d_Qty);
									mOrderLine.setLine(LineNo);
									mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
									mOrderLine.setAD_Org_ID(AD_Org_ID);
									isSave_SalesOrderLine = mOrderLine.save();
									if (!isSave_SalesOrderLine) {
										System.out.println("SO Line not saved yyy");
										info = info + "\n<font color=red size=3>Error : SalesOrder :"
												+ salesOrderDocNo_str + "(Line Not Saved) Not Completed.\n" + ""
												+ "The reason May be:" + Msg.translate(ctx, mOrder.getProcessMsg())
												+ "\n Please Contact System Admin\n";
										isSaveAll = false; // added on 16 Nov
									} else {
										// Get LineNetAmt for Header Update
										lineNetAmt = mOrderLine.getLineNetAmt();
										grandTotal = grandTotal.add(lineNetAmt);
										LineNo += 10;
										salesQty = salesQty.subtract(mOrderLine.getQtyEntered());
										createdLine += 1;
									}
								}
								if (dataFound == false) {
									// info=info+"\n<font color=red size=3>Error : Unable To Create Sales Order.
									// Insufficient Inventory.\n"+"" +
									// "Please check sales order date & price list.\n";
									// isSaveAll=false;

								}
								rs.close();
								pstmt.close();
								pstmt = null;
							} catch (Exception e) {
								isSaveAll = false;
								rs.close();
								pstmt.close();
								pstmt = null;
								log.log(Level.SEVERE, sql, e);
								info = info + "\n<font color=red size=3>Error : " + e.getMessage();
							} finally {
								if (rs != null)
									rs = null;
								pstmt = null;
							}

							// ============std cost

							pstmt = null;
							createdLine = 0;
							// Attempt 2: try to give the discount from the non selling attribute
							/* added to select m_attributesetinstance,Jan21,2019,priyanka */

							if (PriceList.getName().contains("_NextDay") && MP.getM_AttributeSet_ID() > 0) {
								sql = " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID,"
										+ " (coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnhand s "
										+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
										+ " WHERE " + " s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID= "
										+ M_Product_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID="
										+ AD_Org_ID
										+ " AND (coalesce(s.qtyonhand,0))> 0 and s.M_AttributeSetInstance_ID="
										+ M_AttributeSetInstance_ID + // 2025-08-24 and
																		// s.M_AttributeSetInstance_ID=\"+M_AttributeSetInstance_ID
										" AND LENGTH(split_part(asi.description,'_',2)) =10 " + // std cost
										" AND to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD') = (select ('"
										+ DateTrx.toString() + "'::date -1)::date) "
										+ " ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";

							} else if (PriceList.getName().contains("Special") && MP.getM_AttributeSet_ID() > 0) {
								sql = " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID,"
										+ " (coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnhand s "
										+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
										+ " WHERE " + " s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID= "
										+ M_Product_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID="
										+ AD_Org_ID
										+ " AND (coalesce(s.qtyonhand,0))> 0 and s.M_AttributeSetInstance_ID="
										+ M_AttributeSetInstance_ID + // 2025-08-24 and
																		// s.M_AttributeSetInstance_ID=\"+M_AttributeSetInstance_ID
										" AND LENGTH(split_part(asi.description,'_',2)) =10 " + // std cost
										" AND to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD') = (select ('"
										+ DateTrx.toString() + "'::date -2)::date) "
										+ " ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";

							}
							/*
							 * New block added by priyanka(March6,2019) to check storage for non attribute
							 * product
							 */
							/*
							 * else if(MP.getM_AttributeSet_ID() == 0) { sql =
							 * "SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
							 * "(coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnhand s " +
							 * " WHERE " + " s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= "
							 * +M_Product_ID+ " AND s.AD_Client_ID= " +AD_Client_ID+ " AND s.AD_Org_ID="
							 * +AD_Org_ID+ " AND (coalesce(s.qtyonhand,0))> 0 " +
							 * " ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,QtyAvailable ASC"; }
							 */
							else {
								sql = " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID,"
										+ " (coalesce(s.qtyonhand,0)) AS QtyAvailable " + " FROM M_StorageOnhand s "
										+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
										+ " WHERE " + " s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID= "
										+ M_Product_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID="
										+ AD_Org_ID
										+ " AND (coalesce(s.qtyonhand,0))> 0 and s.M_AttributeSetInstance_ID="
										+ M_AttributeSetInstance_ID + // 2025-08-24 and
																		// s.M_AttributeSetInstance_ID=\"+M_AttributeSetInstance_ID
										" AND LENGTH(split_part(asi.description,'_',2)) =10 " + // std cost
										" AND to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD') = to_date('"
										+ DateTrx + "','YYYY-MM-DD') " + // (select
										" ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";

							}

							/**
							 * Blocked by priyanka/ /* String sql = "SELECT
							 * s.M_Product_ID,s.M_AttributeSetInstance_ID," + "(coalesce(s.qtyonhand,0)) AS
							 * QtyAvailable " + " FROM M_Storage s " + " JOIN M_AttributeSetInstance asi ON
							 * (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " + " WHERE " + "
							 * s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+ " AND
							 * s.AD_Client_ID= " +AD_Client_ID+ " AND s.AD_Org_ID=" +AD_Org_ID+ " AND
							 * (coalesce(s.qtyonhand,0))> 0 " + " ORDER BY
							 * s.M_Product_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
							 */

							System.out.println("sql ::" + sql);
							pstmt = null;
							rs = null;
							try {
								int LineNo = 0;
								pstmt = DB.prepareStatement(sql, get_TrxName());
								rs = pstmt.executeQuery();
								// int a=rs.getRow();
								// boolean dataFound = false;
								while (rs.next()) {
									if (salesQty.compareTo(Env.ZERO) <= 0) // less equal
										break;
									int d_M_Product_ID = rs.getInt("M_Product_ID");
									int d_M_AttributeSetInstance_ID = rs.getInt("M_AttributeSetInstance_ID");
									BigDecimal d_discountableQty = rs.getBigDecimal(3);
									BigDecimal d_Qty = Env.ZERO;
									if (d_discountableQty.compareTo(salesQty) >= 0) // greater / equal
									{
										// Full Qty from this attribute
										d_Qty = salesQty;
									} else if (d_discountableQty.compareTo(salesQty) < 0) // less
									{
										// Partial Qty from this attribute
										d_Qty = d_discountableQty;
									}
									dataFound = true;
									/** Create a new MOrderLine from Non selling (but in stock) attribute */
									mOrderLine = new MOrderLine(mOrder);
									mOrderLine.setAD_Org_ID(AD_Org_ID);
									mOrderLine.setM_Product_ID(M_Product_ID);
									mOrderLine.setM_AttributeSetInstance_ID(d_M_AttributeSetInstance_ID);
									mOrderLine.setQty(d_Qty);
									mOrderLine.setLine(LineNo);
									mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
									mOrderLine.setAD_Org_ID(AD_Org_ID);
									isSave_SalesOrderLine = mOrderLine.save();
									if (!isSave_SalesOrderLine) {
										System.out.println("SO Line not saved yyy");
										info = info + "\n<font color=red size=3>Error : SalesOrder :"
												+ salesOrderDocNo_str + "(Line Not Saved) Not Completed.\n" + ""
												+ "The reason May be:" + Msg.translate(ctx, mOrder.getProcessMsg())
												+ "\n Please Contact System Admin\n";
										isSaveAll = false; // added on 16 Nov
									} else {
										// Get LineNetAmt for Header Update
										lineNetAmt = mOrderLine.getLineNetAmt();
										grandTotal = grandTotal.add(lineNetAmt);
										LineNo += 10;
										salesQty = salesQty.subtract(mOrderLine.getQtyEntered());
										createdLine += 1;
									}
								}
								/*
								 * if(dataFound == false) { info=
								 * info+"\n<font color=red size=3>Error : Unable To Create Sales Order. Insufficient Inventory.\n"
								 * +"" + "Please check sales order date & price list.\n"; isSaveAll=false;
								 * 
								 * }
								 */
								rs.close();
								pstmt.close();
								pstmt = null;
							} catch (Exception e) {
								isSaveAll = false;
								rs.close();
								pstmt.close();
								pstmt = null;
								log.log(Level.SEVERE, sql, e);
								info = info + "\n<font color=red size=3>Error : " + e.getMessage();
							} finally {
								if (rs != null)
									rs = null;
								pstmt = null;
							}
							if (dataFound == false) {
								info = info
										+ "\n<font color=red size=3>Error : Unable To Create Sales Order. Insufficient Inventory.\n"
										+ "" + "Please check sales order date & price list.\n";
								isSaveAll = false;

							}

							// ===========
						} else {
							mOrderLine = new MOrderLine(mOrder);
							mOrderLine.setAD_Org_ID(AD_Org_ID);
							mOrderLine.setM_Product_ID(M_Product_ID);
							mOrderLine.setM_AttributeSetInstance_ID(0);
							mOrderLine.setQty(salesQty);
							isSave_SalesOrderLine = mOrderLine.save();
							if (!isSave_SalesOrderLine) {
								System.out.println("SO Line not saved");
								info = info + "\n<font color=red size=3>Error : SalesOrder :" + salesOrderDocNo_str
										+ "(Line Not Saved) Not Completed.\n" + "" + "The reason May be:"
										+ Msg.translate(ctx, mOrder.getProcessMsg())
										+ "\n Please Contact System Admin\n";
								isSaveAll = false; // added on 16 Nov
							} else {
								lineNetAmt = mOrderLine.getLineNetAmt();
								grandTotal = grandTotal.add(lineNetAmt);
							}
						}
					}
				} // line selected
			} // for all bom lines
				// start processes
				// 27 Aug 09
			boolean isUpdateSO = false;
			if (mSalesOrderId > 0 && (isSaveAll == true)) {

				if (grandTotal.compareTo(Env.ZERO) > 0) {
					mOrder.setGrandTotal(grandTotal);
				}
				isUpdateSO = mOrder.save();
				if (!isUpdateSO) {
					log.warning("SalesOrder :" + salesOrderDocNo_str + " Not Updated");
					isSaveAll = false; // added on 16 Nov
				}
				mOrder.setDiscountCollection(getDiscountMap()); // 21 March 10
				mOrder.setLocatorID(M_Locator_ID); // 12 May 10
				// 23 May 10
				if (!info.contains("Error")) {
					mOrder.setLocatorID(M_Locator_ID); // 19 May 10
					mOrder.setDocAction(MOrder.DOCACTION_Complete);
					if (!mOrder.save()) {
						info = info + "\n<font color=red size=3>Error : SalesOrder :" + salesOrderDocNo_str
								+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
								+ Msg.translate(ctx, mOrder.getProcessMsg()) + "\n Please Contact System Admin\n";
						isSaveAll = false; // added on 16 Nov
					}
					boolean isProcessed = mOrder.processIt(MOrder.DOCACTION_Complete);
					if (!mOrder.save()) {
						info = info + "\n<font color=red size=3>Error : SalesOrder :" + salesOrderDocNo_str
								+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
								+ Msg.translate(ctx, mOrder.getProcessMsg()) + "\n Please Contact System Admin\n";
						isSaveAll = false; // added on 16 Nov
					} else {
						String processMsg = mOrder.getProcessMsg();
						processMsg = Msg.parseTranslation(ctx, processMsg);
						description = processMsg;
						setDescription(processMsg); // For Print 17 Aug 09
						mOrder.setDescription(description);
						isUpdateSO = mOrder.save();
						if (!isUpdateSO) {
							System.out.println("Sales Order not Updated.");
							info = info + "\n<font color=red size=3>Error : SalesOrder :" + salesOrderDocNo_str
									+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, mOrder.getProcessMsg()) + "\n Please Contact System Admin\n";
							isSaveAll = false; // added on 16 Nov
						} else {
							if (isProcessed) {
								isSave = true;
								info = info
										+ "\n<font size=2 face=verdana>Sales Order Doc No : </font><font face=verdana size=3 color='#347235'><b>"
										+ salesOrderDocNo_str + "</b></font>";
								info = info + "Completed \n" + description;
								if (description.contains("Could not update")) {
									info = info
											+ "<font color=red size=3>Could not update some documents.Please Contact System Admin</font>\n";
									isSaveAll = false; // added on 16 Nov
								}
							} else {
								info = info + "\n<font color=red size=3>Error : SalesOrder :" + salesOrderDocNo_str
										+ " Not Completed.\n" + "" + "The reason May be:"
										+ Msg.translate(ctx, mOrder.getProcessMsg())
										+ "\n Please Contact System Admin\n";
								isSaveAll = false; // added on 16 Nov
							}
						}
					}
				} else {
					System.out.println("Error");
					isSave = false;
					isSaveAll = false;
				}

			}

			try {
				if (isSaveAll != false) {
					trx.commit();
				} else {
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						info = info + "trx Rollback Excep" + e1.getMessage();
					}
					System.out.println("Transaction has rollbacked");
				}
			} catch (Exception e1) {
				info = info + "\n<font color=red size=3>Error : " + e1.getMessage();
				try {
					trx.rollback();
				} catch (Exception e) {
					System.out.println("trx Rollback Excep" + e.getMessage());
				}
			}

		} catch (Exception e) {
			info = info + "\n<font color=red size=3>Error : " + e.getMessage();
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			set_TrxName(null);
		}
		// isSave=true;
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
			if (name.equals("C_BPartner_ID")) {
				// bpartnerSearch.setValue(value);
				if (value != null) {
					m_C_BPartner_ID = ((Integer) value).intValue();
					/**
					 * Ayesha @ sysnova Date 01 oct 2020 Choosing intra company partner was
					 * forbidden to users
					 */
					MBPartner bp = new MBPartner(ctx, m_C_BPartner_ID, null);
					int bp_Org_ID = bp.getAD_OrgBP_ID_Int();
					boolean intra = calculateIntercompany(AD_Org_ID, bp_Org_ID);
					if (intra) {
						m_C_BPartner_ID = 0;
						value = null;

						FDialog.error(m_WindowNo, form, "FillMandatory",
								" Bussness Parner can't be Intra Company! Please change.");
						bpartnerSearch.setValue(value);
						return;
					} else {
						bpartnerSearch.setValue(value);
					}
				}
			}
		}
//		int StatusID =getStatusID();
//		if(StatusID !=2)
//		{
//			KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
//			wareHouseField.removeAllItems();
//			locatorField.removeAllItems();
//			dispose();
//			int wareHouseId=0;
//			for (int i = 0; i < keyNamePair.length; i++)
//			{
//				wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
//				if(keyNamePair[i].getKey() !=-1)
//				{
//					wareHouseId=keyNamePair[i].getKey();
//				}
//			}
//			if(keyNamePair!=null && keyNamePair.length ==2)
//			{	
//				wareHouseField.setSelectedIndex(1);
//			}
//	
//			KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
//			for (int i = 0; i < locatorKeyNamePair.length; i++)
//			{
//				locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
//			}
//			if(locatorKeyNamePair!=null && locatorKeyNamePair.length ==2)
//			{	
//				locatorField.setSelectedIndex(1);		
//			}
//		}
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
	 * @date 11 Aug 09
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/*
	 * 11 Aug 09 priceCalculation Calculate current price of a product
	 */
	public BigDecimal priceCalculation(int M_Product_ID, int M_AttributeSetInstance_ID) {
		BigDecimal totalPrice = Env.ZERO;
		BigDecimal productCost = Env.ZERO;
		productCost = getProductCost(M_Product_ID, M_AttributeSetInstance_ID);
		C_KFG_org_parameters cKFG_org_parameters = new C_KFG_org_parameters(ctx, null, null);
		BigDecimal orgMarkup = cKFG_org_parameters.getOrg_markup(AD_Org_ID, AD_Client_ID);
		BigDecimal percentedVal = Env.ZERO;
		if (orgMarkup != null) {
			percentedVal = getPercentValue(productCost, orgMarkup);
			if (percentedVal != null) {
				totalPrice = productCost.add(percentedVal);
			} else {
				totalPrice = productCost;
			}
		} else {
			totalPrice = productCost;
		}
		return totalPrice;
	}

	/*
	 * 10 Aug 09 getProductCost get the Cost of a product by accounting schema
	 */
	public BigDecimal getProductCost(int M_Product_ID, int M_AttributeSetInstance_ID) {
		BigDecimal currentCost = Env.ZERO;
		MProduct product = new MProduct(ctx, M_Product_ID, null);
		String C_AcctSchema_ID_str = Msg.translate(Env.getCtx(), "$C_AcctSchema_ID");
		int C_AcctSchema_ID = Integer.parseInt(C_AcctSchema_ID_str);
		MAcctSchema as = new MAcctSchema(ctx, C_AcctSchema_ID, null);
		String costingMethod = null;
		boolean zeroCostsOK = true;
		MCost mCost = new MCost(ctx, 0, null);
		// currentCost=mCost.getCurrentCost (product,M_AttributeSetInstance_ID,as,
		// AD_Org_ID, costingMethod,Env.ONE, 0,zeroCostsOK, null,"",0);
		return currentCost;
	}

	/**
	 * Muntasim getPercentedValue
	 * 
	 * @param BigDecimal value
	 * @param BigDecimal discount
	 * @return BigDecimal percentedVal Example: if value 100 then percent val 2
	 *         1------- 2/100 300--------- (2/100)*300
	 *
	 *
	 */

	public BigDecimal getPercentValue(BigDecimal value, BigDecimal percent) {
		BigDecimal percentedVal = Env.ZERO;
		BigDecimal onehundred = new BigDecimal(100);

		BigDecimal multiplier = Env.ZERO;
		if (value.compareTo(Env.ZERO) > 0) {
			multiplier = percent;
			multiplier = multiplier.divide(onehundred, 6, BigDecimal.ROUND_HALF_DOWN);
		}
		percentedVal = multiplier.multiply(value);
		percentedVal = percentedVal.divide(Env.ONE, 2, BigDecimal.ROUND_HALF_UP);
		return percentedVal;
	}

	/*
	 * 17 Aug 09 Print the shipments
	 */

	public void printShipment() {
		// String b="Shipment/Receipt: 552234 ( - Counter Document:
		// Shipment/Receipt=1004180) - Invoice: 101796 (- Counter Document:
		// Invoice=1002882) - Counter Document: Order=803497";
		int firstPosition = 0;
		int secondPosition = 0;
		String documentNo = "0";
		int M_InOut_ID = 0;
		StringBuffer sql = new StringBuffer("");
		String str = getDescription();
		// System.out.println("str::"+str);
		// String str=b;
		try {
			firstPosition = str.indexOf(":");
			secondPosition = str.indexOf("-");
			documentNo = str.substring(firstPosition + 1, secondPosition);
			documentNo = documentNo.trim();
			sql.append("SELECT" +
			// -- M_InOut_ID
					" M_InOut_ID" + // 1
					" FROM M_InOut " +
					// get documentNo
					" WHERE " + " documentno = '" + documentNo + "' " + "");
			// System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
			log.fine("SQL=" + sql.toString());
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				M_InOut_ID = rs.getInt(1);
			}
			// 25 Aug 09
			String sql1 = "";
			sql1 = "UPDATE M_InOut " + "SET Description='" + str + "'" + " WHERE " + "M_InOut_ID=" + M_InOut_ID + "";
			// System.out.println("sql1::"+sql1);
			int no = DB.executeUpdate(sql1, null);
			// System.out.println("no::"+no);
			rs.close();
			pstmt.close();
			// System.out.println("M_InOut_ID::"+M_InOut_ID);
		} catch (Exception e) {
			System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("M_InOut_ID="+M_InOut_ID);

		if (M_InOut_ID != 0) {
			// System.out.println("Shipment no["+documentNo+"]printed");
			ReportCtl.startDocumentPrint(ReportEngine.SHIPMENT, M_InOut_ID, false);
		} else {
			System.out.println("#######################################################Not printed");
		}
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
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList1(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,max(p.Value),max(p.Name)," + // 1,2,3
				// -- Storage
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // 5 19 Nov 09
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id "
				+ "AND ( pc.m_product_category_parent_id in (1000058,1000059)"
				+ "     or pc.m_product_category_parent_id in "
				+ " ( select m_product_category_id from m_product_category where name ='DOC'))" + ")" + // 05 May 10
				// get data by organization and location
				" WHERE " + " s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.AD_Org_ID=" + AD_Org_ID + "" + " group by s.M_Product_ID "
				+ " having sum(coalesce(s.qtyonhand,0)) <> 0 " + "");

		// System.out.println("sales to agent getProductList1
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ============line2[available qty]
				data.add(line);
				int productId = rs.getInt(1);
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
				BigDecimal birdQty = Env.ZERO;
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = m_AvlQty = new BigDecimal(m_AvlQty_str);
				birdQty = m_AvlQty;
				String key = "" + M_Product_ID1;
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
				availableQty_str = (String) productLine.get(2);
				availableQty = new BigDecimal(availableQty_str);
				key1 = "" + productId;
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
	 * Get PriceListID
	 * 
	 * @return PriceListID
	 * @throws Exception
	 */
	private int getPriceListID(int Org_ID) throws Exception {
		int priceListID = 0;
		String sql = "";
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		// System.out.println("AD_Role_Name::"+AD_Role_Name);
		if (AD_Role_Name.equals("Feed Sales")) {
			priceListID = 1000015;
		} else {
			// Getting the priclist from the context
			priceListID = Env.getContextAsInt(ctx, "M_PriceList_ID"); // 18 Oct 09
		}
		return priceListID;
	}

	/**
	 * Muntasim 15 Oct 09 Get and calculate Product Pricing
	 * 
	 * @param M_PriceList_ID id
	 * @return product pricing
	 */
	public MProductPricing getProductPricing(int M_PriceList_ID, int M_Product_ID, int C_BPartner_ID,
			BigDecimal qtyOrdered, Timestamp dateOrdered, boolean m_IsSOTrx) {
		// Product Pricing
		MProductPricing m_productPrice = null;
		m_productPrice = new MProductPricing(M_Product_ID, C_BPartner_ID, qtyOrdered, m_IsSOTrx);
		m_productPrice.setM_PriceList_ID(M_PriceList_ID);
		m_productPrice.setPriceDate(dateOrdered);
		m_productPrice.calculatePrice();
		return m_productPrice;
	} // getProductPrice

	/**
	 * Muntasim 15 Oct 09
	 */
	public BigDecimal getProductPrice(int PriceListID, int M_Product_ID, int C_BPartner_ID, BigDecimal qtyOrdered,
			Timestamp dateOrdered) {
		BigDecimal price = Env.ZERO;
		MProductPricing m_productPrice = null;
		if (PriceListID != 0) {
			m_productPrice = getProductPricing(PriceListID, M_Product_ID, C_BPartner_ID, qtyOrdered, dateOrdered, true);
			price = m_productPrice.getPriceStd();
			System.out.println(price);
		}
		return price;
	}

	public HashMap getDiscountMap() {
		return m_discountMap;
	}

	public void setDiscountMap(HashMap hm) {
		m_discountMap = hm;
	}

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts1() throws Exception {
		HashMap hm = new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				String productName = product1.getValue();
				BigDecimal othersQty = Env.ZERO;
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = m_AvlQty = new BigDecimal(m_AvlQty_str);
				othersQty = m_AvlQty;
				String key = "" + M_Product_ID1;
				hm.put(key, othersQty);
			}
		}

		String shortage_msg = "";
		int productId = 0;
		String availableQty_str = "";
		BigDecimal availableQty = Env.ZERO;
		ArrayList productList = this.getProductList2(AD_Org_ID, M_Locator_ID);
		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			String key1 = "";
			for (int k = 0; k < productLine.size(); k++) {
				KeyNamePair pp = (KeyNamePair) productLine.get(1);
				productId = pp.getKey();
				availableQty_str = (String) productLine.get(2);
				availableQty = new BigDecimal(availableQty_str);
				key1 = "" + productId;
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

	/*
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList2(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,max(p.Value),max(p.Name)," + // 1,2,3
				// -- Storage
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // 5 19 Nov 09
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001)"
				+ // 05 May 10
					// get data by organization and location
				" WHERE " + " s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.AD_Org_ID=" + AD_Org_ID + "" + " group by s.M_Product_ID "
				+ " having sum(coalesce(s.qtyonhand,0)) <> 0 " + "");
		System.out.println("getProductList2 sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ================line3[available qty]
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// System.out.println("data::"+data);
		return data;
	}

	private String isAvailableCurrentProducts2() throws Exception {
		HashMap hm = new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				String productName = product1.getValue();
				BigDecimal othersQty = Env.ZERO;
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = m_AvlQty = new BigDecimal(m_AvlQty_str);
				othersQty = m_AvlQty;
				String key = "" + M_Product_ID1;
				hm.put(key, othersQty);
			}
		}

		String shortage_msg = "";
		int productId = 0;
		String availableQty_str = "";
		BigDecimal availableQty = Env.ZERO;
		ArrayList productList = this.getProductList3(AD_Org_ID, M_Locator_ID);
		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			String key1 = "";
			for (int k = 0; k < productLine.size(); k++) {
				KeyNamePair pp = (KeyNamePair) productLine.get(1);
				productId = pp.getKey();
				availableQty_str = (String) productLine.get(2);
				availableQty = new BigDecimal(availableQty_str);
				key1 = "" + productId;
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

	public ArrayList getProductList3(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,max(p.Value),max(p.Name)," + // 1,2,3
				// -- Storage
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // 5 19 Nov 09
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id )" + // 05
																												// May
																												// 10
				// get data by organization and location
				" WHERE " + " s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.AD_Org_ID=" + AD_Org_ID + "" + " AND pc.m_product_category_id = " + productCategory_ID
				+ " group by s.M_Product_ID " + " having sum(coalesce(s.qtyonhand,0)) <> 0 " + "");

		// System.out.println("sales to agent getProductList1
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(4)); // ============line2[available qty]
				data.add(line);
				int productId = rs.getInt(1);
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
	 * Muntasim 21 Dec 09
	 * 
	 */
	public void clearSelection() {
		// 21 March 10
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
	}

	/*
	 * @date 21 Mar 10
	 */
	public int getold_productCategory_ID() {
		return old_productCategory_ID;
	}

	/*
	 * @date 21 Mar 10
	 */
	public void setold_productCategory_ID(int old_productCategory_id) {
		old_productCategory_ID = old_productCategory_id;
	}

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

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}

	// =======Ayesha

	private ArrayList getDateWiseAvailabeQty(int M_Product_ID, int AD_Org_ID, int AD_Client_ID, int M_Locator_ID) {

		ArrayList list = new ArrayList();
		// 2025-08-24 added by shanzida
		String sqlExt1 = "";
		if (VaccineName != null && !VaccineName.trim().isEmpty()) {
			sqlExt1 = " and split_part(asi.description, '_', 3) = '" + VaccineName + "' ";
		}
		//
		String sql = " select to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY'), trunc(sum(coalesce(s.qtyonhand,0)),0) as avlQty "
				+ "  from  M_StorageOnhand s  "
				+ "  JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)  "
				+ "  WHERE  s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID = " + M_Product_ID + ""
				+ " AND LENGTH(split_part(asi.description,'_',7)) > 0 " // std cost
				+ "  AND s.AD_Client_ID = " + AD_Client_ID + " AND s.AD_Org_ID = " + AD_Org_ID + sqlExt1
				+ "  AND coalesce(s.qtyonhand,0) > 0 group by to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') "
				+ "  having sum(coalesce(s.qtyonhand,0)) > 0 "
				+ "  order by  to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') Desc ";

		// System.out.println("getDateWiseAvailabeQty: "+sql);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getTimestamp(1)); // line0-date===================0
				line.add(rs.getBigDecimal(2)); // ===========line1[aval qty]
				list.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+list);

		sql = " select to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD'), trunc(sum(coalesce(s.qtyonhand,0)),0) as avlQty "
				+ "  from  M_StorageOnhand s  "
				+ "  JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)  "
				+ "  WHERE  s.M_Locator_ID = " + M_Locator_ID + " AND s.M_Product_ID = " + M_Product_ID
				+ " and s.AD_Client_ID = " + AD_Client_ID + " AND s.AD_Org_ID = " + AD_Org_ID + sqlExt1
				+ "   AND coalesce(s.qtyonhand,0) > 0 group by to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD') "
				+ "  having sum(coalesce(s.qtyonhand,0)) > 0 "
				+ "  order by  to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD') Desc ";

		// System.out.println("getDateWiseAvailabeQty: "+sql);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getTimestamp(1)); // line0-date===================0
				line.add(rs.getBigDecimal(2)); // ===========line1[aval qty]
				list.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+list);
		return list;

	}

	// ================= SameGrandParent
	public boolean calculateIntercompany(int ad_org_id, int bp_org_id) {
		boolean intra = true;
		String sql = "select find_interintra(" + ad_org_id + "," + bp_org_id + ") ";
		int count = DB.getSQLValue(null, sql);
		if (count == 0)
			intra = false;
		else if (count > 0)
			intra = true;

		return intra;
	}
	

	// Added By Khalid || 16, Oct, 25
	/**
	 * Update total sales quantity grouped by product code
	 */
	/**
	 * Update total sales quantity grouped by product code
	 */
	private void updateTotalSalesQty() {
	    // Clear the existing map
	    m_productQtyMap.clear();
	    
	    // Build the product quantity map from all selected items
	    for (int i = 0; i < m_selectionList.size(); i++) {
	        if (isSelectionSelected(m_selectionList.get(i))) {
	            try {
	                // Get product information
	                int M_Product_ID = ((Integer) m_productList.get(i)).intValue();
	                MProduct product = new MProduct(Env.getCtx(), M_Product_ID, null);
	                String productCode = product.getValue(); // This gets the product code (like 3000A, 3000B)
	                
	                // Get sales quantity
	                Textbox salesQty = (Textbox) m_SalesQtyList.get(i);
	                String qtyValue = salesQty.getValue() != null ? salesQty.getValue().trim() : "0";
	                
	                if (!qtyValue.isEmpty()) {
	                    BigDecimal qty = new BigDecimal(qtyValue);
	                    int currentQty = qty.intValue();
	                    
	                    // Only add to map if quantity is greater than 0
	                    if (currentQty > 0) {
	                        if (m_productQtyMap.containsKey(productCode)) {
	                            int existingQty = m_productQtyMap.get(productCode);
	                            m_productQtyMap.put(productCode, existingQty + currentQty);
	                        } else {
	                            m_productQtyMap.put(productCode, currentQty);
	                        }
	                    }
	                }
	            } catch (Exception e) {
	                log.log(Level.WARNING, "Invalid quantity for product index: " + i + ", Error: " + e.getMessage());
	            }
	        }
	    }

	    updateTotalSalesDisplay();
	}

	/**
	 * Update the display of total sales quantity grouped by product
	 */
	private void updateTotalSalesDisplay() {
	    // Build the display string in format: "3000A:30, 3000B:70, ..."
	    StringBuilder displayText = new StringBuilder();
	    
	    for (Map.Entry<String, Integer> entry : m_productQtyMap.entrySet()) {
	        if (entry.getValue() > 0) { // Only show products with quantity > 0
	            if (displayText.length() > 0) {
	                displayText.append(", ");
	            }
	            displayText.append(entry.getKey()).append(":").append(entry.getValue());
	        }
	    }
	    
	    // If no products with quantity > 0, show "0"
	    if (displayText.length() == 0) {
	        displayText.append("0");
	    }

	    // Update the total sales field
	    updateTotalSalesField(displayText.toString());
	}

	/**
	 * Directly update the total sales field
	 */
	private void updateTotalSalesField(String value) {
	    // Search through the component tree to find the total sales field
	    Component totalSalesField = findTotalSalesField(parameterPanel);
	    if (totalSalesField instanceof Textbox) {
	        ((Textbox) totalSalesField).setValue(value);
	    } else {
	        // Fallback: try to find by traversing the form
	        totalSalesField = findTotalSalesField(form);
	        if (totalSalesField instanceof Textbox) {
	            ((Textbox) totalSalesField).setValue(value);
	        }
	    }
	}
	
	/**
	 * Helper method to find the total sales field in the panel hierarchy
	 */
	private Component findTotalSalesField(Component parent) {
	    if (parent instanceof Textbox) {
	        Textbox tb = (Textbox) parent;
	        // Check if this is the total sales field by its properties
	        if (tb.isReadonly() && 
	            tb.getStyle() != null && 
	            tb.getStyle().contains("background-color: #F0F0F0")) {
	            return parent;
	        }
	    }
	    
	    // Also check by parent/child relationships
	    if (parent instanceof Row) {
	        Row row = (Row) parent;
	        for (Component child : row.getChildren()) {
	            if (child instanceof Textbox) {
	                Textbox tb = (Textbox) child;
	                if (tb.isReadonly() && tb.getValue() != null) {
	                    // Check if this row contains a "Total Sales Qty" label
	                    for (Component sibling : row.getChildren()) {
	                        if (sibling instanceof Label) {
	                            Label label = (Label) sibling;
	                            if (label.getValue() != null && label.getValue().contains("Total Sales Qty")) {
	                                return child;
	                            }
	                        }
	                    }
	                }
	            }
	        }
	    }

	    // Recursively search through children
	    for (Object child : parent.getChildren()) {
	        Component result = findTotalSalesField((Component) child);
	        if (result != null)
	            return result;
	    }

	    return null;
	}
	// End Khalid
}
