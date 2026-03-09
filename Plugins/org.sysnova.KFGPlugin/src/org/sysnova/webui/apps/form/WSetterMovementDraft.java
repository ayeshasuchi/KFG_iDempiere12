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
 * 		1.Save m_production
 * 		2.Save m_productionplan
 * 		3.Save m_productionline
 * 		4.Run M_Production_Run process
 * 
 * 
 * @author	Muntasim Munim
 * @date	May 25 , 2008
*/

package org.sysnova.webui.apps.form;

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
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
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
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.EggMovement1;
import org.adempiere.webui.panel.ADForm;
//import org.adempiere.webui.panel.ADTabpanel;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
//import org.compiere.apps.ProcessCtl;
////import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.X_M_ChickProd_Unhatched;
import org.compiere.model.X_T_ProductionData;
import org.compiere.process.ProcessInfo;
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
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * 
 * This WEggMovement1 is for Hatchary (Setter Movement) 
 * @date 12 jan2009 Muntasim@Sysnova
 * @version v 1.0   2009/08/05 11:45 AM  Muntasim@Sysnova
 * @version v 1.1   2009/09/02 03.39 PM 
 * @version v 1.2   2009/09/06 12.28 PM
 * @version v 1.3   2009/10/12 10.06 AM
 * @version v 1.4   2009/10/14 05.00 PM
 * @version v 1.5   2009/11/04 04.39 PM
 * @version v 1.6   2009/11/07 02.30 PM
 * @version v 1.6.1 2009/11/19 03.19 PM
 * @version v 1.7   2010/02/08 04.09 PM
 * @version v 1.7.1 2010/07/07 11.12 AM
 * @version v 1.8.1 2010/08/31 11.26 AM
 * @version v 1.9.1 2010/12/22 04.53 PM Muntasim@Sysnova
 * @version v 1.9.2 2010/12/26 02.30 PM Masud@Sysnova
 * @version v 1.9.3 2010/12/29 10.27 AM Muntasim@Sysnova
 * @version v 1.9.4 2011/01/05 03.05 PM Muntasim
 * @version v 1.9.5 2012/11/14 11:45 AM Rifat@Sysnova
 * by shyamal on 06-02-14 Expected qty based on % calculation and display on confirmation window
 */
public class WSetterMovementDraft extends EggMovement1
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	/** Optional Transaction */
	private String m_trxName = null;

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Line Counter */
	private int m_bomLine = 0;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WSetterMovementDraft.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private static final int WINDOW_WIDTH = 600; // width of the window

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** Other parameters */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName = "KStrMov"; // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	private ArrayList<WPAttributeEditor1> m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute = null;

	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	/** Line Counter */
	private int m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList m_locatorList = new ArrayList();

	/** List of Mov Qty quantities */
	private ArrayList<Textbox> m_MovQtyList = new ArrayList<Textbox>();
	/** List of candling quantities */
	private ArrayList<Textbox> m_CandlingQtyList = new ArrayList<Textbox>();
	/** List of cracked quantities */
	private ArrayList<Textbox> m_CrackedQtyList = new ArrayList<Textbox>();
	/** List of Damaged quantities */
	private ArrayList<Textbox> m_DamagedQtyList = new ArrayList<Textbox>();
	/** List of AppExpectaion */
	private ArrayList<Textbox> m_AppExpectaionList = new ArrayList<Textbox>();
	/** List of Setter Batch Number */
	private ArrayList<Textbox> m_BatchNoList = new ArrayList<Textbox>();

	private String info = "";

	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();

	ArrayList productList = new ArrayList();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row summaryRow = null; // 14 Oct 09

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;
	int m_internalUse_locator_id = 0;
	String m_internalUse_locator_name = "";

	private Label dateLabel = new Label();
	private WDatetimeEditor dateField = new WDatetimeEditor(); // 31 Aug 10
	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	String versionNo = "v 1.9.4 2011/01/05"; // 05 Jan 11 03:05 PM
	String locatorFromName = "";// 05 Aug 09
	int M_Movement_ID = 0; // 01 Sep 09
	private HashMap summaryMap = new HashMap(); // 14 Oct 09

	// 04 Nov 09
	private Label fromDateLabel = new Label();
	private WDateEditor fromDateField = new WDateEditor();
	private Label toDateLabel = new Label();
	private WDateEditor toDateField = new WDateEditor();
	Checkbox dateRangecb = new Checkbox();

	// 21 Dec 10
	private Label mr_fromDateLabel = new Label();
	private WDateEditor mr_fromDateField = new WDateEditor();
	private Label mr_toDateLabel = new Label();
	private WDateEditor mr_toDateField = new WDateEditor();
	Checkbox mr_dateRangecb = new Checkbox();
	private Listbox eggGradeField = new Listbox();
	private Label eggGradeLabel = new Label("EggGrade");

	// KeyNamePair[] storeKeyNamePair ;

	Grid summaryLayout = GridFactory.newGridLayout(); // 03 Nov 09
	Rows summaryRows = summaryLayout.newRows();// 03 Nov 09
	private Listbox locatorField1 = new Listbox();// 05 Nov 09
	int eggGrade_ID = 0;

	private Textbox batchNoField = new Textbox(); // 28 Dec 10
	private Label batchNoLabel = new Label("BatchNo");// 28 Dec 10
	/////////////////////////////////////////////////////////////

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	private Label typeLabel = new Label("Type");// 28 Dec 10
	private Listbox typeField = new Listbox();// 05 Nov 09

	String typeEgg = "";
	private ArrayList typeField_ID_List = new ArrayList();

	//////////////////////////////////////////////////////////////////

	public WSetterMovementDraft() {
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

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		dateField.setReadWrite(true);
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

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		dateLabel.setText("SetterDate");

		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setWidth("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 2);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel.rightAlign(), 1);
		row1.appendCellChild(wareHouseField, 4);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		Hbox hbox1 = new Hbox();
		Label dateRange = new Label("DateRange:");
		fromDateLabel.setText("From");
		toDateLabel.setText("To");
		row1.appendCellChild(dateRange.rightAlign(), 1);

		hbox1.appendChild(dateRangecb);
		hbox1.appendChild(fromDateLabel.rightAlign());
		hbox1.appendChild(fromDateField.getComponent());
		hbox1.appendChild(toDateLabel.rightAlign());
		hbox1.appendChild(toDateField.getComponent());
		row1.appendCellChild(hbox1, 4);

		row1 = rows.newRow();
		KeyNamePair[] eggGradeKeyNamePair = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, ""));
		list.add(new KeyNamePair(1, "A"));
		list.add(new KeyNamePair(2, "B"));
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		eggGradeKeyNamePair = retValue;
		eggGradeField.setRows(1);
		eggGradeField.setMold("select");
		eggGradeField.setName("selectionGrade");
		for (int i = 0; i < eggGradeKeyNamePair.length; i++) {
			eggGradeField.appendItem(eggGradeKeyNamePair[i].getName(), eggGradeKeyNamePair[i]);
		}
		row1.appendCellChild(eggGradeLabel.rightAlign(), 1);
		row1.appendCellChild(eggGradeField, 2);
		eggGradeField.addEventListener(Events.ON_SELECT, this);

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
		row1.appendCellChild(typeField, 2);
		typeField.addActionListener(this);
		typeField.addEventListener(Events.ON_SELECT, this);
		typeField.setMultiple(true);
		typeField.setWidth("300px");

		/*
		 * typeField.setRows(1); typeField.setMold("select");
		 * 
		 * for (int i = 0; i < typeKeyNamePair.length; i++) {
		 * typeField.appendItem(typeKeyNamePair[i].getName(), typeKeyNamePair[i]); }
		 * typeField.addEventListener(Events.ON_SELECT, this);
		 * row1.appendCellChild(typeField,2);
		 */

		batchNoField.setValue("0");
		batchNoField.setWidth("50px");
		row1.appendCellChild(batchNoLabel.rightAlign(), 1);
		row1.appendCellChild(batchNoField, 1);
		// batchNoField.setReadonly(true);

		/*
		 * Hbox hbox2=new Hbox(); Label mr_dateRange=new Label("DateRange:");
		 * mr_fromDateLabel.setText("From"); mr_toDateLabel.setText("To");
		 * row1.appendCellChild(mr_dateRange.rightAlign(),1);
		 * 
		 * hbox2.setVisible(false); mr_dateRange.setVisible(false);
		 * hbox2.appendChild(mr_dateRangecb);
		 * hbox2.appendChild(mr_fromDateLabel.rightAlign());
		 * hbox2.appendChild(mr_fromDateField.getComponent());
		 * hbox2.appendChild(mr_toDateLabel.rightAlign());
		 * hbox2.appendChild(mr_toDateField.getComponent());
		 * row1.appendCellChild(hbox2,2);
		 */

		row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		// 05 Nov 09
		Label locatorToLabel = new Label("ToLocator:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorToLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField1, 4);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private void createSelectionPanel1() {
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText("SetterDate");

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
		parameterLayout.setWidth("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 2);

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
		row1.appendCellChild(wareHouseField, 4);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		Hbox hbox1 = new Hbox();
		Label dateRange = new Label("DateRange:");
		fromDateLabel.setText("From");
		toDateLabel.setText("To");
		row1.appendCellChild(dateRange.rightAlign(), 1);
		hbox1.appendChild(dateRangecb);
		hbox1.appendChild(fromDateLabel.rightAlign());
		hbox1.appendChild(fromDateField.getComponent());
		hbox1.appendChild(toDateLabel.rightAlign());
		hbox1.appendChild(toDateField.getComponent());
		row1.appendCellChild(hbox1, 4);

		row1 = rows.newRow();
		KeyNamePair[] eggGradeKeyNamePair = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, ""));
		list.add(new KeyNamePair(1, "A"));
		list.add(new KeyNamePair(2, "B"));
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		eggGradeKeyNamePair = retValue;
		eggGradeField.setRows(1);
		eggGradeField.setMold("select");
		eggGradeField.setName("selectionGrade");
		for (int i = 0; i < eggGradeKeyNamePair.length; i++) {
			eggGradeField.appendItem(eggGradeKeyNamePair[i].getName(), eggGradeKeyNamePair[i]);
		}
		row1.appendCellChild(eggGradeLabel.rightAlign(), 1);
		row1.appendCellChild(eggGradeField, 2);
		eggGradeField.addEventListener(Events.ON_SELECT, this);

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
		row1.appendCellChild(typeField, 2);
		typeField.addActionListener(this);
		typeField.addEventListener(Events.ON_SELECT, this);
		typeField.setMultiple(true);
		typeField.setWidth("300px");

		/*
		 * 
		 * typeField.setRows(1); typeField.setMold("select");
		 * 
		 * for (int i = 0; i < typeKeyNamePair.length; i++) {
		 * typeField.appendItem(typeKeyNamePair[i].getName(), typeKeyNamePair[i]); }
		 * typeField.addEventListener(Events.ON_SELECT, this);
		 * row1.appendCellChild(typeField,2);
		 */

		// 28 Dec 10
		batchNoField.setValue("0");
		batchNoField.setWidth("50px");
		row1.appendCellChild(batchNoLabel.rightAlign(), 1);
		row1.appendCellChild(batchNoField, 1);
		// batchNoField.setReadonly(true);

		/*
		 * Hbox hbox2=new Hbox(); Label mr_dateRange=new Label("MR DateRange:");
		 * mr_fromDateLabel.setText("From"); mr_toDateLabel.setText("To");
		 * row1.appendCellChild(mr_dateRange.rightAlign(),1);
		 * 
		 * hbox2.setVisible(false); mr_dateRange.setVisible(false);
		 * 
		 * hbox2.appendChild(mr_dateRangecb);
		 * hbox2.appendChild(mr_fromDateLabel.rightAlign());
		 * hbox2.appendChild(mr_fromDateField.getComponent());
		 * hbox2.appendChild(mr_toDateLabel.rightAlign());
		 * hbox2.appendChild(mr_toDateField.getComponent());
		 * row1.appendCellChild(hbox2,2);
		 */

		row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		// 05 Nov 09
		Label locatorToLabel = new Label("ToLocator:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorToLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField1, 4);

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
	 * 
	 * @param order
	 * @param invoice
	 * @param project
	 */

	private void createSelectionPanel2() {
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText("SetterDate");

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
		parameterLayout.setWidth("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 2);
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
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		Hbox hbox1 = new Hbox();
		Label dateRange = new Label("DateRange:");
		fromDateLabel.setText("From");
		toDateLabel.setText("To");
		row1.appendCellChild(dateRange.rightAlign(), 1);
		hbox1.appendChild(dateRangecb);
		hbox1.appendChild(fromDateLabel.rightAlign());
		hbox1.appendChild(fromDateField.getComponent());
		hbox1.appendChild(toDateLabel.rightAlign());
		hbox1.appendChild(toDateField.getComponent());
		row1.appendCellChild(hbox1, 2);

		row1 = rows.newRow();
		KeyNamePair[] eggGradeKeyNamePair = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "--"));
		list.add(new KeyNamePair(1, "A"));
		list.add(new KeyNamePair(2, "B"));
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		eggGradeKeyNamePair = retValue;
		eggGradeField.setRows(1);
		eggGradeField.setMold("select");
		eggGradeField.setName("selectionGrade");
		for (int i = 0; i < eggGradeKeyNamePair.length; i++) {
			eggGradeField.appendItem(eggGradeKeyNamePair[i].getName(), eggGradeKeyNamePair[i]);
		}
		row1.appendCellChild(eggGradeLabel.rightAlign(), 1);
		row1.appendCellChild(eggGradeField, 2);
		eggGradeField.addEventListener(Events.ON_SELECT, this);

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
		row1.appendCellChild(typeField, 2);
		typeField.addActionListener(this);
		typeField.addEventListener(Events.ON_SELECT, this);
		typeField.setMultiple(true);
		typeField.setWidth("300px");

		// 28 Dec 10
		batchNoField.setValue("0");
		batchNoField.setWidth("50px");
		row1.appendCellChild(batchNoLabel.rightAlign(), 1);
		row1.appendCellChild(batchNoField, 2);
		// batchNoField.setReadonly(true);

		/*
		 * Hbox hbox2=new Hbox(); Label mr_dateRange=new Label("DateRange:");
		 * mr_fromDateLabel.setText("From"); mr_toDateLabel.setText("To");
		 * row1.appendCellChild(mr_dateRange.rightAlign(),1);
		 * 
		 * hbox2.setVisible(false); mr_dateRange.setVisible(false);
		 * 
		 * hbox2.appendChild(mr_dateRangecb);
		 * hbox2.appendChild(mr_fromDateLabel.rightAlign());
		 * hbox2.appendChild(mr_fromDateField.getComponent());
		 * hbox2.appendChild(mr_toDateLabel.rightAlign());
		 * hbox2.appendChild(mr_toDateField.getComponent());
		 * row1.appendCellChild(hbox2,2);
		 */

		row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("" + wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField, 2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		// 05 Nov 09
		Label locatorToLabel = new Label("ToLocator:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorToLabel.rightAlign(), 1);
		row1.appendCellChild(locatorField1, 4);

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
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE isActive='Y'  AND  AD_Org_ID=" + orgId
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
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE  M_Warehouse_ID=" + wareHouseId + " "
//					+" AND (value like '%-EggStore%' " +
//					   " or value like '%-Setter%')"
				+ " AND isActive='Y' AND (value like '%-EggStore%')" // 08 Feb 10
				+ " ORDER BY Value"; // 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators1(String qryExtn) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE " + qryExtn
		// + " and M_Locator_ID not in " + " ( select coalesce(Setter_ID::int ,0) from
		// T_ProductionData "
		// + " where description like 'SetterMovement%' " + " and isActive='Y' and
		// isProcessed='N' ) "
				+ " ORDER BY Value"; // 17 June 09
		;
		// System.out.println("getLocators1 sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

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
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		System.out.println("createMainPanel()");
		log.config(": " + m_product);
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_locatorList.clear();
		m_MovQtyList.clear();
		m_CandlingQtyList.clear();
		m_CrackedQtyList.clear();
		m_DamagedQtyList.clear();
		m_AppExpectaionList.clear();
		m_BatchNoList.clear();// 31 Aug 10
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		grpSelectProd.setStyle("height:56%;width:99%;position:absolute; overflow:auto");
		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine = 0;
		// System.out.println("---AD_Org_ID::"+AD_Org_ID+"---M_Locator_ID::"+M_Locator_ID+"---");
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

		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		productList = this.getProductList(AD_Org_ID, M_Locator_ID);
		if (productList != null && productList.size() > 0) {
			// productColRow =productRows.newRow();
			productColRow1 = productRows1.newRow();
			productColRow1.setStyle(
					"background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");

			Label t = new Label("select");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Product");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");
			t = new Label("AttribFrom");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("AvlQty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow1.appendCellChild(t, 1);
			// t=new Label("BatchNo");
			// productColRow.appendCellChild(t);
			t = new Label("AppExp (%)");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");
			t = new Label("MoveQty");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");
			// t=new Label("Candling");
			// productColRow.appendCellChild(t,1);
			// t.setStyle("font-weight: bold;color:#666699");
			t = new Label("Cracked");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Damaged");
			productColRow1.appendCellChild(t, 1);
			t.setStyle("font-weight: bold;color:#666699");

			// ========for extra panel
			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:32px;width:99.5%;");
			grpSelectProd.appendChild(HeaderPanel);
			// end

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:90%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);

			BigDecimal total_AvlQty = Env.ZERO;

			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addProductLine(productLine);
				// 11 Oct 09
				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);
				if (m_AvlQty.signum() > -1) {
					total_AvlQty = total_AvlQty.add(m_AvlQty);
				}
			}

			// 04 Nov 09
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
					t = new Label(prodVal + "=" + qty1 + "");
					t.setStyle("color:blue;font-size:10pt");
					summaryRow.appendChild(t);
				}
			}
			productListPanel.appendChild(summaryLayout);
		}
	} // addBOMLines

	public ArrayList getProductList(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();

		if (typeField_ID_List.size() > 0) {
			Collections.sort(typeField_ID_List);
			for (int i = 0; i < typeField_ID_List.size(); i++) {
				// 04 Nov 09
				Timestamp fromDateTrx = (Timestamp) fromDateField.getValue();
				Timestamp toDateTrx = (Timestamp) toDateField.getValue();
				String dateQueryExt = "";
				if (dateRangecb.isChecked()) {
					dateQueryExt = " " + " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))>="
							+ DB.TO_DATE(fromDateTrx)
							+ " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))<="
							+ DB.TO_DATE(toDateTrx);
				}

				// 21 Dec 10
				Timestamp mr_fromDateTrx = (Timestamp) mr_fromDateField.getValue();
				Timestamp mr_toDateTrx = (Timestamp) mr_toDateField.getValue();
				String mr_dateQueryExt = "";
				// if(mr_dateRangecb.isChecked())
				// {
				// mr_dateQueryExt=" " +
				// " AND
				// TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))>="+DB.TO_DATE(mr_fromDateTrx)+
				// " AND
				// TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))<="+DB.TO_DATE(mr_toDateTrx);
				// }

				String eggGradeQueryExt = "";
				if (eggGrade_ID == 1) {
					eggGradeQueryExt = "" +
					// " AND split_part(asi.description,'_',3) ='A'";
							" AND p.value= CONCAT(SUBSTRING(p.value,1,3),'777A')";
				}
				if (eggGrade_ID == 2) {
					eggGradeQueryExt = "" +
					// " AND split_part(asi.description,'_',3) ='B'";
							" AND p.value= CONCAT(SUBSTRING(p.value,1,3),'777B') ";
				}

				/*
				 * if(typeEgg != null && typeEgg.length() > 1) { eggGradeQueryExt=""+
				 * "AND p.name like '"+typeEgg+"%' "; }
				 */

				String productFld_ID = (String) typeField_ID_List.get(i);

				if (productFld_ID != null && !productFld_ID.isEmpty()) {
					if (productFld_ID.compareTo("--Select--") != 0) {
						eggGradeQueryExt = eggGradeQueryExt+" " + "AND p.name like '" + productFld_ID + "%' ";
					}
				}

				StringBuffer sql = new StringBuffer("");
				int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
				sql = new StringBuffer("");
				sql.append(
						// 07 July 10
						"SELECT" + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
								" sum(coalesce( s.qtyonhand ,0)) AS avlQty , " + // 4
								" sum (s.qtyonhand) as qtyonhand, " + // 5
								// -- Instance
								" s.M_AttributeSetInstance_ID,asi.description"
								+ " , coalesce ((select coalesce((sum(MovementQty)+sum(CrackedQty)+sum(DamagedQty)),0)  "
								+ "	from T_ProductionData " + "	where description = 'SetterMovement' "
								+ " and M_product_ID = s.M_Product_ID   and M_Locator_ID = "+ M_Locator_ID
								+ " and M_AttributeSetInstance_ID = s.M_AttributeSetInstance_ID "
								+ "	and isActive='Y' and isProcessed='N' "
								+ " group by M_product_ID,  M_AttributeSetInstance_ID " + "),0) as usedQty" + "" + // 6,7
								" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
								+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
								+
								// get filter by product category Egg
								" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000059) "
								+ // Egg
									// get data by organization and location
								" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID
								+ " " + " AND s.AD_Client_ID=" + AD_Client_ID + "  and s.M_AttributeSetInstance_ID>0 "
								+ "" + dateQueryExt + // 16 Sep 09
								"" + eggGradeQueryExt + // 21 Dec 10
								" group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description" +
								// quantity can not be zero
								" having sum(coalesce( s.qtyonhand ,0)) > 0 " + " order by " +
								// " to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'),"+
								" max (p.Value), " + // split_part(asi.description,'_',1), "+
								// " split_part(asi.description,'_',3),"+
								" sum(coalesce( s.qtyonhand ,0)) desc " + // grading date
								"");
				System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
				log.fine("InvSQL=" + sql.toString());
				try {
					int count = 0;
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					while (rs.next()) {
						BigDecimal remainQty = rs.getBigDecimal(4).subtract(rs.getBigDecimal(8));
						if(remainQty.signum()!=1)
							continue;
						Vector<Object> line = new Vector<Object>();
						line.add(new Boolean(false)); // line0-Selection===================0
						KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
						line.add(pp); // ===========line1[product key pair]
						line.add(rs.getString(7)); // 2-attrib from //=================line2[attrib set from]
						// line.add(rs.getString(4)); // 3-Qty available
						// //================line3[available qty]
						line.add("" + remainQty); // 3-Qty available //================line3[available qty]

						line.add(rs.getString(6)); // =================line4[attrib set from id]

						data.add(line);
						count++;
						// System.out.println("count:"+count);
						// if (count == 100)
						// break;
					}
					rs.close();
					pstmt.close();
				} catch (SQLException e) {
					log.log(Level.SEVERE, sql.toString(), e);
				}

			}
		} else {

			// 04 Nov 09
			Timestamp fromDateTrx = (Timestamp) fromDateField.getValue();
			Timestamp toDateTrx = (Timestamp) toDateField.getValue();
			String dateQueryExt = "";
			if (dateRangecb.isChecked()) {
				dateQueryExt = " " + " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))>="
						+ DB.TO_DATE(fromDateTrx)
						+ " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))<="
						+ DB.TO_DATE(toDateTrx);
			}

			// 21 Dec 10
			Timestamp mr_fromDateTrx = (Timestamp) mr_fromDateField.getValue();
			Timestamp mr_toDateTrx = (Timestamp) mr_toDateField.getValue();
			String mr_dateQueryExt = "";
			// if(mr_dateRangecb.isChecked())
			// {
			// mr_dateQueryExt=" " +
			// " AND
			// TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))>="+DB.TO_DATE(mr_fromDateTrx)+
			// " AND
			// TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))<="+DB.TO_DATE(mr_toDateTrx);
			// }

			String eggGradeQueryExt = "";
			if (eggGrade_ID == 1) {
				eggGradeQueryExt = "" +
				// " AND split_part(asi.description,'_',3) ='A'";
						" AND p.value= CONCAT(SUBSTRING(p.value,1,3),'777A')";
			}
			if (eggGrade_ID == 2) {
				eggGradeQueryExt = "" +
				// " AND split_part(asi.description,'_',3) ='B'";
						" AND p.value= CONCAT(SUBSTRING(p.value,1,3),'777B') ";
			}

			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append(
					// 07 July 10
					"SELECT" + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
							" sum(coalesce( s.qtyonhand ,0)) AS avlQty , " + // 4
							" sum (s.qtyonhand) as qtyonhand, " + // 5
							// -- Instance
							" s.M_AttributeSetInstance_ID,asi.description"
							+ " , coalesce ( (select coalesce((sum(MovementQty)+sum(CrackedQty)+sum(DamagedQty)),0)  "
							+ "	from T_ProductionData " + "	where description ='SetterMovement' "
							+ " and M_product_ID = s.M_Product_ID  and M_Locator_ID = "+ M_Locator_ID
							+ "  and M_AttributeSetInstance_ID = s.M_AttributeSetInstance_ID "
							+ "	and isActive='Y' and isProcessed='N' "
							+ " group by M_product_ID, M_AttributeSetInstance_ID " + "),0) as usedQty" + "" + // 6,7
							" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
							+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
							+
							// get filter by product category Egg
							" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000059) "
							+ // Egg
								// get data by organization and location
							" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID + " "
							+ " AND s.AD_Client_ID=" + AD_Client_ID + "  and s.M_AttributeSetInstance_ID>0 " + ""
							+ dateQueryExt + // 16 Sep 09
							"" + eggGradeQueryExt + // 21 Dec 10
							" group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description" +
							// quantity can not be zero
							" having sum(coalesce( s.qtyonhand ,0)) > 0 " + " order by " +
							// " to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'),"+
							" max (p.Value), " + // split_part(asi.description,'_',1), "+
							// " split_part(asi.description,'_',3),"+
							" sum(coalesce( s.qtyonhand ,0)) desc " + // grading date
							"");
			System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
			log.fine("InvSQL=" + sql.toString());
			try {
				int count = 0;
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					BigDecimal remainQty = rs.getBigDecimal(4).subtract(rs.getBigDecimal(8));
					if(remainQty.signum()!=1)
						continue;
					Vector<Object> line = new Vector<Object>();
					line.add(new Boolean(false)); // line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
					line.add(pp); // ===========line1[product key pair]
					line.add(rs.getString(7)); // 2-attrib from //=================line2[attrib set from]
					// line.add(rs.getString(4)); // 3-Qty available
					// //================line3[available qty]
					
					line.add("" + remainQty); // 3-Qty available //================line3[available qty]

					line.add(rs.getString(6)); // =================line4[attrib set from id]

					data.add(line);
					count++;
					// System.out.println("count:"+count);
					/*
					if (count == 100)
						break;
						*/
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}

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
		int productId = 0;
		String attributesetInstanceFrom = "";
		String availableQty = "";
		String attributesetInstanceFromId = "";
		// 07 July 10
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();

		attributesetInstanceFrom = (String) productLine.get(2);
		availableQty = (String) productLine.get(3);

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
		addDisplay(product, attributesetInstanceFrom, attributesetInstanceFromId, availableQty, mAttributeInstance);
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
			String availableQty, MAttributeInstance mAttributeInstance) {
		productRow = productRows.newRow();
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
		// add product Name
		Label label = new Label(product.getValue());
		label.setTooltiptext(productName);
		productRow.appendCellChild(label, 1);
		// add attrib from
		Label labelAttributesetInstanceFrom = new Label(attributesetInstanceFrom);
		// labelAttributesetInstanceFrom.setWidth("20px");
		labelAttributesetInstanceFrom.setTooltiptext("" + attributesetInstanceFromId);

		productRow.appendCellChild(labelAttributesetInstanceFrom, 2);
		m_attributesetInsFromList.add(attributesetInstanceFromId);
		// add avl Qty
		// 07 July 10
		BigDecimal value = Env.ZERO;
		value = new BigDecimal(availableQty);
		value = value.setScale(0, RoundingMode.UNNECESSARY);
		Label labelAvailableQty = new Label("" + value); // 09 May 10
		productRow.appendCellChild(labelAvailableQty.rightAlign(), 1);

		// productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);

		// add AppExpectaion
//		Textbox batchNo = new Textbox();
//		batchNo.setValue("0");
//		batchNo.setWidth("20px");
//		batchNo.setEnabled(selected);
//		productRow.appendChild(batchNo);
//		m_BatchNoList.add(batchNo);

		// add SetterBatchNumber //31 Aug 10
		Textbox appExpectaion = new Textbox();
		appExpectaion.setValue("0");
		appExpectaion.setWidth("60px");
		appExpectaion.setEnabled(!selected);
		productRow.appendCellChild(appExpectaion, 1);
		m_AppExpectaionList.add(appExpectaion);

		// add mov qty
		Textbox movQty = new Textbox();
		movQty.setValue("0");
		movQty.setWidth("60px");
		movQty.setEnabled(!selected);
		productRow.appendCellChild(movQty, 1);
		m_MovQtyList.add(movQty);
		/*
		 * //add candling qty Textbox candlingQty = new Textbox();
		 * candlingQty.setValue("0"); candlingQty.setWidth("40px");
		 * 
		 * if(locatorFromName.contains("-EggStore")) { candlingQty.setEnabled(false);
		 * candlingQty.setVisible(false); } else { candlingQty.setEnabled(selected); }
		 * productRow.appendCellChild(candlingQty,1);
		 * m_CandlingQtyList.add(candlingQty);
		 */

		// add cracked qty
		Textbox crackedQty = new Textbox();
		crackedQty.setValue("0");
		crackedQty.setWidth("60px");
		crackedQty.setEnabled(!selected);
		productRow.appendCellChild(crackedQty, 1);
		m_CrackedQtyList.add(crackedQty);
		// add damaged qty
		Textbox damagedQty = new Textbox();
		damagedQty.setValue("0");
		damagedQty.setWidth("60px");
		damagedQty.setEnabled(!selected);
		productRow.appendCellChild(damagedQty, 1);
		m_DamagedQtyList.add(damagedQty);

		// 14 Oct 09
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
//			//	need to de-select the others in group	
//			if (source instanceof Radio)
//			{
//				//	find Button Group
//				Iterator it = m_buttonGroups.values().iterator();
//				
//				while (it.hasNext())
//				{
//					Radiogroup group = (Radiogroup)it.next();
//					Enumeration en = (Enumeration) group.getChildren();
//				
//					while (en.hasMoreElements())
//					{
//						//	We found the group
//						if (source == en.nextElement())
//						{
//							Enumeration info = (Enumeration) group.getChildren();
//							
//							while (info.hasMoreElements())
//							{
//								Object infoObj = info.nextElement();
//								if (source != infoObj)
//									cmd_selection(infoObj);
//							}
//						}
//					}
//				}
//			}
//			
//			////////////////////////////////my enable okk
//			enableOK();
		} // JCheckBox or JRadioButton
		else if (source == locatorField) {
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			Object locatorFieldName = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			locatorField1.removeAllItems();
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				locatorFieldName = locatorFieldKeyNamePair.getName();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();

				String locatorToName = "";
				if (locatorFieldName != null) {
					locatorFromName = (String) locatorFieldName;
					// if(locatorFromName.contains("-EggStore")) // 05 Aug 09
					if (locatorFromName != null && !locatorFromName.equals("")
							&& locatorFromName.contains("-EggStore")) {
						locatorToName = "-Setter";
					}
					// if(locatorFromName.contains("-Setter")) // 05 Aug 09
					if (locatorFromName != null && !locatorFromName.equals("") && locatorFromName.contains("-Setter")) {
						locatorToName = "-Hatcher";
					}
				}

				if (locatorFieldKeyNamePair.getKey() != -1) {
					String qryExtn = " M_Warehouse_ID=" + ad_warehouse_id + " AND value like '%" + locatorToName + "%'";
					KeyNamePair[] keyNamePair = getLocators1("" + qryExtn);

					for (int i = 0; i < keyNamePair.length; i++) {
						locatorField1.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
						// System.out.print("keyNamePair["+i+"].getName()::"+keyNamePair[i].getName()+"keyNamePair["+i+"]::"+keyNamePair[i]);
					}
					locatorField1.renderAll();
				}

				typeEgg = "";
				typeField.removeAllItems();
				KeyNamePair[] typeKeyNamePair = getTypeOfEgg("0");
				for (int i = 0; i < typeKeyNamePair.length; i++) {
					typeField.appendItem(typeKeyNamePair[i].getName(), typeKeyNamePair[i]);
				}

				createMainPanel();
				enableOK();
			}
		} else if (source == typeField) {
			/*
			 * typeEgg =""; ListItem listitemWareHouse = typeField.getSelectedItem();
			 * KeyNamePair wareHouseFieldKeyNamePair = null; Object
			 * wareHouseFieldvalue=null;
			 * 
			 * if (listitemWareHouse != null) { wareHouseFieldKeyNamePair =
			 * (KeyNamePair)listitemWareHouse.getValue(); wareHouseFieldvalue=
			 * wareHouseFieldKeyNamePair.getKey(); typeEgg =
			 * wareHouseFieldKeyNamePair.getName(); }
			 */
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
					typeField_ID_List.add("" + typeEgg);
				}
			}

			createMainPanel();
			enableOK();

		} else if (source == wareHouseField) {
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			locatorField.removeAllItems();
			locatorField1.removeAllItems();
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
		if (source == eggGradeField) {
			System.out.println("eggGradeField===========");
			ListItem listitemEggGrade = eggGradeField.getSelectedItem();
			Object eggGradeFieldvalue = null;
			KeyNamePair eggGradeFieldKeyNamePair = null;
			System.out.println("listitemEggGrade===========" + listitemEggGrade);
			if (listitemEggGrade != null) {
				System.out.println("====eggGradeField==listitemEggGrade != null=========2====================");
				eggGradeFieldKeyNamePair = (KeyNamePair) listitemEggGrade.getValue();
				eggGradeFieldvalue = eggGradeFieldKeyNamePair.getKey();
				eggGrade_ID = Integer.valueOf(eggGradeFieldvalue + "").intValue();
				createMainPanel();
				enableOK();
			}
		}
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			// 29 July 09
			if (isEntered) {
				FDialog.error(m_WindowNo, form, "Close This Window And Provide Entry Again ");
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

				ListItem listitemLocator1 = locatorField1.getSelectedItem();
				Object locatorFieldvalue1 = null;
				Object locatorFieldName1 = null;
				KeyNamePair locatorFieldKeyNamePair1 = null;
				if (listitemLocator1 != null) {
					locatorFieldKeyNamePair1 = (KeyNamePair) listitemLocator1.getValue();
					locatorFieldvalue1 = locatorFieldKeyNamePair1.getKey();
					locatorFieldName1 = locatorFieldKeyNamePair1.getName();
				}
				int M_LocatorTo_ID = 0;
				if (locatorFieldvalue1 != null) {
					M_LocatorTo_ID = Integer.valueOf(locatorFieldvalue1 + "").intValue();
				}

				if (M_LocatorTo_ID <= 0)// less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select To locator in which u want to move eggs");
					isEntered = false;// 29 July 09
					return;
				}

				String qryExtn = "" + ad_warehouse_id;
				KeyNamePair[] keyNamePair = getInternalUseLocator("" + qryExtn);
				System.out.println("keyNamePair ::" + keyNamePair + "keyNamePair.length::" + keyNamePair.length);
				if (keyNamePair != null && keyNamePair.length == 2) {
					String m_internalUse_locator_id_str = keyNamePair[1].getID();
					System.out.println("keyNamePair[i].getID() ::" + keyNamePair[1].getID());
					m_internalUse_locator_id = Integer.parseInt(m_internalUse_locator_id_str);
					m_internalUse_locator_name = keyNamePair[1].getName();
				} else {
					FDialog.error(m_WindowNo, form, "FillMandatory", "No Internal Use locator");
					isEntered = false;// 29 July 09
					return;
				}
				try {
					String batchNo = new String(batchNoField.getValue());// 28 Dec 10
					if (batchNo == null || batchNo.equals("0") || batchNo.equals("")) {
						FDialog.error(m_WindowNo, form, "Error", "Please Give batchNo For Setter");
						isEntered = false;// 29 July 09
						return;

					}
				} catch (Exception e1) {
					// NumberFormatException
					System.out.println("Exception:" + e1.getMessage());
					FDialog.error(m_WindowNo, form, "Error", "Please Give batchNo For Setter");
					isEntered = false;// 29 July 09
					return;
				}

				// ===============unprocessed data
				/**
				 * Rifat block based on shohorab vai and moin sir discussion boolean
				 * isunprocessed = checkUnprocessedata(AD_Org_ID, M_LocatorTo_ID); if
				 * (isunprocessed) { FDialog.error(m_WindowNo, form, "Error", "Previous record
				 * not approved yet."); isEntered = false;// 29 July 09 return; }
				 * 
				 */
				// =====================

				// 04 June 09
				String givenMovementList_msg = "<b><font size=1>Confirm Setter Movement Qty.</font></b>";
				givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
						+ "<td><font size=1>MovementQty</font></td>" +
						// "<td><font size=1>CandlingQty</font></td>" +
						"<td><font size=1>CrackedQty</font></td>" + "<td><font size=1>DamagedQty</font></td>"
						+ "<td><font size=1>ExpectedQty</font></td>" + // shyamal
						"</tr>";

				BigDecimal TotalQty = Env.ZERO;

				BigDecimal TotalCandlingQty = Env.ZERO;
				BigDecimal TotalCrackedQty = Env.ZERO;
				BigDecimal TotalDamagedQty = Env.ZERO;
				BigDecimal TotalMovementQty = Env.ZERO;
				BigDecimal TotalExpectedQty = Env.ZERO; // shyamal

				String productName = "";
				MProduct product1 = null;

				// validations
				boolean isAtLeastOneSelected = false;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						TotalQty = Env.ZERO;
						isAtLeastOneSelected = true;
						int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
						product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
						productName = product1.getName();

						String m_AvlQty_str = (String) m_AvlQtyList.get(i);
						BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

						String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId = Integer.parseInt(m_attributesetInsFromId_str);

						MAttributeSetInstance mAttributeSetInstanceFrom = new MAttributeSetInstance(ctx,
								m_attributesetInsFromId, null);
						String mAttributeSetInstanceFromDesc = mAttributeSetInstanceFrom.getDescription();

						givenMovementList_msg = givenMovementList_msg + "" + "<tr><td colspan=4>" + "<table>" + "<tr>"
								+ "<td BGCOLOR='#87AFC7'><font size=-2>ProdName:<br>" + productName + "</font></td>"
								+ "<td BGCOLOR='#FFFF00' colspan=2><font size=-2>Attrib:<br>"
								+ mAttributeSetInstanceFromDesc + "</font></td>"
								+ "<td BGCOLOR='#4E9258'><font size=-2>Qty:<br>" + m_AvlQty + "</font></td>"
								+ "<td BGCOLOR='#33ccff'><font size=-2>Loc:<br>" + locatorFieldName1 + "</font></td>"
								+ "</tr>" + "</table>" + "</td></tr>";

						/*
						 * BigDecimal candlingQty = Env.ZERO; // 05 Aug 09 try { candlingQty = new
						 * BigDecimal(((Textbox)m_CandlingQtyList.get(i)).getValue()); //06 Sep 09
						 * if(!isIntegerValue(candlingQty)) { FDialog.error(m_WindowNo, form, "Error",
						 * "Please enter Correct candling Qty."); return; }
						 * if(candlingQty.compareTo(Env.ZERO)<0) { FDialog.error(m_WindowNo, form,
						 * "Error",
						 * "Candling Qty must be greater than or equl Zero for "+product1.getValue()+"["
						 * +mAttributeSetInstanceFromDesc+"]"); isEntered=false;// 29 July 09 return; }
						 * 
						 * } catch(Exception e1) { //NumberFormatException
						 * System.out.println("Exception:"+e1.getMessage()); FDialog.error(m_WindowNo,
						 * form, "Error",
						 * "Give correct candlingQty Entry for for "+product1.getValue()+"["+
						 * mAttributeSetInstanceFromDesc+"]"); isEntered=false;// 29 July 09 return; }
						 * TotalCandlingQty=TotalCandlingQty.add(candlingQty);
						 */
						BigDecimal crackedQty = Env.ZERO; // 05 Aug 09
						try {
							crackedQty = new BigDecimal(((Textbox) m_CrackedQtyList.get(i)).getValue());
							// 06 Sep 09
							if (!isIntegerValue(crackedQty)) {
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Cracked Qty.");
								isEntered = false;
								return;
							}
							if (crackedQty.compareTo(Env.ZERO) < 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"Cracked Qty must be greater than or equl Zero for " + product1.getValue() + "["
												+ mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
						} catch (Exception e2) {
							// NumberFormatException
							System.out.println("Exception:" + e2.getMessage());
							FDialog.error(m_WindowNo, form, "Error", "Give correct crackedQty Entry for for "
									+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
							isEntered = false;// 29 July 09
							return;
						}
						TotalCrackedQty = TotalCrackedQty.add(crackedQty);
						// BigDecimal damagedQty = new
						// BigDecimal(((Textbox)m_DamagedQtyList.get(i)).getValue());
						BigDecimal damagedQty = Env.ZERO; // 05 Aug 09
						try {
							damagedQty = new BigDecimal(((Textbox) m_DamagedQtyList.get(i)).getValue());
							// 06 Sep 09
							if (!isIntegerValue(damagedQty)) {
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Damaged Qty.");
								isEntered = false;
								return;
							}
							if (damagedQty.compareTo(Env.ZERO) < 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"Damaged Qty must be greater than or equl Zero for " + product1.getValue() + "["
												+ mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
						} catch (Exception e3) {
							// NumberFormatException
							System.out.println("Exception:" + e3.getMessage());
							FDialog.error(m_WindowNo, form, "Error", "Give correct damagedQty Entry for for "
									+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
							isEntered = false;// 29 July 09
							return;
						}

						TotalDamagedQty = TotalDamagedQty.add(damagedQty);

						BigDecimal movementQty = Env.ZERO; //// 05 Aug 09
						try {
							movementQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
							// 06 Sep 09
							if (!isIntegerValue(movementQty)) {
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct movement Qty.");
								isEntered = false;
								return;
							}
							// 14 Nov 2012 Rifat
							if (movementQty.compareTo(Env.ZERO) < 1) {
								FDialog.error(m_WindowNo, form, "Error",
										"Movement Qty must be greater than or equl Zero for " + product1.getValue()
												+ "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
						} catch (Exception e4) {
							// NumberFormatException
							System.out.println("Exception:" + e4.getMessage());
							FDialog.error(m_WindowNo, form, "Error", "Give correct movementQty Entry for for "
									+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
							isEntered = false;// 29 July 09
							return;
						}

						TotalMovementQty = TotalMovementQty.add(movementQty);

						/**
						 * by shyamal on 06-02-14 Expected chicks qty calculation on given % and display
						 * in confirmation window and check neither < 0 or > 100
						 */

						BigDecimal ExpectedQty = Env.ZERO; // 05 Aug 09
						try {
							BigDecimal percent = new BigDecimal(((Textbox) m_AppExpectaionList.get(i)).getValue());
							if (percent.compareTo(Env.ZERO) < 0 || percent.compareTo(Env.ONEHUNDRED) > 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"Expected Percent cannot be greater than 100 or less than Zero for "
												+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
							ExpectedQty = ((new BigDecimal(((Textbox) m_AppExpectaionList.get(i)).getValue()))
									.multiply(movementQty)).divide(Env.ONEHUNDRED);
							if (ExpectedQty.compareTo(Env.ZERO) < 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"ExpectedQty Qty must be greater than or equl Zero for " + product1.getValue()
												+ "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}
						} catch (Exception e5) {
							// NumberFormatException
							System.out.println("Exception:" + e5.getMessage());
							FDialog.error(m_WindowNo, form, "Error", "Give correct ExpectedQty Entry for "
									+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
							isEntered = false;// 29 July 09
							return;
						}
						TotalExpectedQty = TotalExpectedQty.add(ExpectedQty);
						// end shyamal

						givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td><font size=-2>" + movementQty
								+ "</font></td>" +
								// "<td><font size=-2>"+candlingQty+"</font></td>" +
								"<td><font size=-2>" + crackedQty + "</font></td>" + "<td><font size=-2>" + damagedQty
								+ "</font></td>" + "<td><font size=-2>"
								+ ExpectedQty.setScale(0, BigDecimal.ROUND_FLOOR) + "</font></td>" + // shyamal
								"</tr>";

						// TotalQty=TotalQty.add(candlingQty);
						TotalQty = TotalQty.add(crackedQty);
						TotalQty = TotalQty.add(damagedQty);
						TotalQty = TotalQty.add(movementQty);
						// if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
						// System.out.println("TotalQty::"+TotalQty+"m_AvlQty:"+m_AvlQty);
						if (TotalQty.compareTo(m_AvlQty) == 1) {
							FDialog.error(m_WindowNo, form, "Error",
									"(movement qty +candling qty + cracked qty +damaged qty ) must be less than or equal to avlQty "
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

				givenMovementList_msg = givenMovementList_msg + "" + "<tr BGCOLOR='#009933'>"
						+ "<td><font size=-2>TotalMovementQty</font></td>"
						+ "<td><font size=-2>TotalCandlingQty</font></td>"
						+ "<td><font size=-2>TotalCrackedQty</font></td>"
						+ "<td><font size=-2>TotalDamagedQty</font></td>"
						+ "<td><font size=-2>TotalExpectedQty</font></td>" + // shyamal
						"</tr>";

				givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td><font size=-2>" + TotalMovementQty
						+ "</font></td>" + "<td><font size=-2>" + TotalCandlingQty + "</font></td>"
						+ "<td><font size=-2>" + TotalCrackedQty + "</font></td>" + "<td><font size=-2>"
						+ TotalDamagedQty + "</font></td>" + "<td><font size=-2>"
						+ TotalExpectedQty.setScale(0, BigDecimal.ROUND_FLOOR) + "</font></td>" + // shyamal
						"</tr>";

				BigDecimal Total_egg = Env.ZERO;
				Total_egg = Total_egg.add(TotalMovementQty);
				Total_egg = Total_egg.add(TotalCandlingQty);
				Total_egg = Total_egg.add(TotalCrackedQty);
				Total_egg = Total_egg.add(TotalDamagedQty);
				givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
						+ "<td ><font size=-2>GrantTotal:</font></td>" + "<td colspan=2><font size=-1><center>Egg:<b>"
						+ Total_egg + "</center></b></font></td>"
						+ "<td colspan=2 BGCOLOR='#eb7b82'><font size=-1><center>ExpChicksQty:<b>"
						+ TotalExpectedQty.setScale(0, BigDecimal.ROUND_FLOOR) + "</center></b></font></td>" + // shyamal
						"</tr>" + "";
				givenMovementList_msg = givenMovementList_msg + "</table>";

				try {
					FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {

									// 12 July 09
									if (!isSave) {
										cmd_save();

										// cmd_save();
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

										//
										try {
											SessionManager.getAppDesktop().closeActiveWindow();
										} catch (Exception e3) {
											System.out.println(
													"Active Desktop closing exception e3:::" + e3.getMessage());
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
				e1.printStackTrace();
			}
			// 30 Aug 09
//			if(info !=null && !info.equals(""))
//			{
//				try
//				{
//					SessionManager.getAppDesktop().closeActiveWindow();
//				}
//				catch (Exception e3) 
//				{
//					System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
//				}
//				
//				FDialog.info(m_WindowNo, this, info);	
//			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			System.out.println("=============ELSE======================");
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				// createMainPanel(); //29 Dec 10 blocked
				enableOK();
			}
		}
	} // actionPerformed

	private boolean checkUnprocessedata(int aD_Org_ID, int m_Locator_ID) {

		String sql = "select *  " + "	from T_ProductionData " + "	where description = 'SetterMovement' "
				+ " and isActive='Y' and isProcessed='N'" + " and Setter_ID = '" + m_Locator_ID + "' ";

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
				Textbox AppExpe = (Textbox) m_AppExpectaionList.get(i);
				AppExpe.setEnabled(selected);
				Textbox crackedQty = (Textbox) m_CrackedQtyList.get(i);
				crackedQty.setEnabled(selected);
				Textbox damagedQty = (Textbox) m_DamagedQtyList.get(i);
				damagedQty.setEnabled(selected);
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

	// private boolean isSave=false; // 12 July
	private void cmd_save() throws Exception {
		// save_Move();
		// save_Move1();
		save_Move2();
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

			ListItem listitemLocator1 = locatorField1.getSelectedItem();
			Object locatorFieldvalue1 = null;
			Object locatorFieldName1 = null;
			KeyNamePair locatorFieldKeyNamePair1 = null;
			if (listitemLocator1 != null) {
				locatorFieldKeyNamePair1 = (KeyNamePair) listitemLocator1.getValue();
				locatorFieldvalue1 = locatorFieldKeyNamePair1.getKey();
				locatorFieldName1 = locatorFieldKeyNamePair1.getName();
			}
			int M_LocatorTo_ID = 0;
			if (locatorFieldvalue1 != null) {
				M_LocatorTo_ID = Integer.valueOf(locatorFieldvalue1 + "").intValue();
			}
			// System.out.println("M_Locator_ID:"+M_Locator_ID+"locatorName_from:"+locatorName_from);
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

			MMovement mMovement = null;
			boolean isMovementCreated = false;
			boolean isInventoryCreatedForCandling = false;
			boolean isInventoryCreatedForCracked = false;
			boolean isInventoryCreatedForDamaged = false;

			BigDecimal TotalQty = Env.ZERO;

			BigDecimal TotalCandlingQty = Env.ZERO;
			BigDecimal TotalCrackedQty = Env.ZERO;
			BigDecimal TotalDamagedQty = Env.ZERO;
			BigDecimal TotalMovementQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;

			// validations
			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					TotalQty = Env.ZERO;
					isAtLeastOneSelected = true;
					int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
					productName = product1.getName();

					// BigDecimal candlingQty = new
					// BigDecimal(((Textbox)m_CandlingQtyList.get(i)).getValue());
					// TotalCandlingQty=TotalCandlingQty.add(candlingQty);

					BigDecimal crackedQty = new BigDecimal(((Textbox) m_CrackedQtyList.get(i)).getValue());
					TotalCrackedQty = TotalCrackedQty.add(crackedQty);

					BigDecimal damagedQty = new BigDecimal(((Textbox) m_DamagedQtyList.get(i)).getValue());
					TotalDamagedQty = TotalDamagedQty.add(damagedQty);

					BigDecimal movementQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
					TotalMovementQty = TotalMovementQty.add(movementQty);

					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

					// TotalQty=TotalQty.add(candlingQty);
					TotalQty = TotalQty.add(crackedQty);
					TotalQty = TotalQty.add(damagedQty);
					TotalQty = TotalQty.add(movementQty);

					// if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
					if (TotalQty.compareTo(m_AvlQty) == 1) {
						FDialog.error(m_WindowNo, form, "Error",
								"(movement qty +candling qty + cracked qty +damaged qty ) must be less than or equal avlQty .["
										+ product1 + "]");
						return;
					}
				}
			}
			// if no row selected
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}
			// start saving
			int mInventoryForCandlingId = 0;
			int mInventoryForCrackedId = 0;
			int mInventoryForDamagedId = 0;
			MInventory mInventoryForCandling = null;
			MInventory mInventoryForCracked = null;
			MInventory mInventoryForDamaged = null;

			// for all product lines
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					// insert product componenets
					BigDecimal MovementQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
					int M_Product_ID = ((Integer) m_productList.get(i)).intValue();

					String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
					int M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);

					int M_AttributeSetInstanceTo_ID = M_AttributeSetInstance_ID;
					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

					BigDecimal QtyInternalUse = Env.ZERO;

					// BigDecimal candlingQty = new
					// BigDecimal(((Textbox)m_CandlingQtyList.get(i)).getValue());
					BigDecimal crackedQty = new BigDecimal(((Textbox) m_CrackedQtyList.get(i)).getValue());
					BigDecimal damagedQty = new BigDecimal(((Textbox) m_DamagedQtyList.get(i)).getValue());
					BigDecimal appExpectaion = new BigDecimal(((Textbox) m_AppExpectaionList.get(i)).getValue());
					BigDecimal batchNo = new BigDecimal(((Textbox) m_BatchNoList.get(i)).getValue());

					String description = "";
					int C_DocType_ID = 0;

					if (isSetter(M_LocatorTo_ID)) {
						M_AttributeSetInstanceTo_ID = getAttributeSetInstanceID(M_AttributeSetInstance_ID, M_Product_ID,
								M_Locator_ID, "" + appExpectaion, "" + batchNo);
					}

					if (TotalMovementQty.compareTo(Env.ZERO) == 1 && !isMovementCreated) {
						mMovement = new MMovement(Env.getCtx(), 0, null);
						description = "EggMovement:" + now + "[From:" + locatorName_from + " To:" + locatorFieldName1
								+ "]";
						mMovement.setDescription(description);
						C_DocType_ID = 1000022;// Material Movement 26 July 09
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						mMovement.setMovementDate(DateTrx);
						boolean isSavemMovement = mMovement.save();
						if (!isSavemMovement) {
							System.out.println("Movement not saved");
						} else {
							// 01 Sep 09
							M_Movement_ID = mMovement.get_ID();
						}
						isMovementCreated = true;
						info = info + "MovementRef:   " + mMovement.getDocumentNo() + "=" + description + "\n"; // 04
																												// Nov
																												// 09
					}

					String mMovemenDocumentNo = "";
					if (mMovement != null) {
						mMovemenDocumentNo = mMovement.getDocumentNo();
						// info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n"; // 04 Nov 09
					}
					MMovementLine mMovementLine = null;
					if (MovementQty.compareTo(Env.ZERO) == 1) {
						mMovementLine = new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
						// System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setMovementQty(MovementQty);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovementLine = mMovementLine.save();
						if (!isSavemMovementLine) {
							System.out.println("MovementLine not saved");
						}
					}
					int mMovementLine_LineNo = 0;
					if (mMovementLine != null) {
						mMovementLine_LineNo = mMovementLine.getLine();
					}

					// internal use code start
					if (TotalCandlingQty.compareTo(Env.ZERO) == 1 && !isInventoryCreatedForCandling) {
						mInventoryForCandling = new MInventory(Env.getCtx(), 0, null);
						if (mMovement != null) {
							description = "Candling Internal use[MovementRef:" + mMovement.getDocumentNo() + "]-" + now;
						} else {
							description = "Candling Internal use-" + now;
						}

						mInventoryForCandling.setDescription(description);
						// C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG- 09 July 09
						C_DocType_ID = getInternalUseDocType();// Added by shusmita on 2020-06-18
						mInventoryForCandling.setC_DocType_ID(C_DocType_ID);
						mInventoryForCandling.setM_Warehouse_ID(M_Warehouse_ID);
						mInventoryForCandling.setApprovalAmt(Env.ZERO);
						mInventoryForCandling.setAD_Org_ID(AD_Org_ID);
						mInventoryForCandling.setMovementDate(DateTrx);// added 12 jan

						boolean isSaveInternalUse_Inventory = mInventoryForCandling.save();
						if (!isSaveInternalUse_Inventory) {
							System.out.println("InternalUse (Candling)Inventory not saved");
						}
						isInventoryCreatedForCandling = true;
						mInventoryForCandlingId = mInventoryForCandling.get_ID();
						info = info + "Candling InternalUse Doc No : " + mInventoryForCandling.getDocumentNo() + "\n";
					}

					MInventoryLine mInventoryLine = null;
					int C_Charge_ID = 0;
					boolean isSaveInternalUse_InventoryLine = false;
					String InventoryType = "C";
					if (TotalCrackedQty.compareTo(Env.ZERO) == 1 && !isInventoryCreatedForCracked) {
						mInventoryForCracked = new MInventory(Env.getCtx(), 0, null);
						if (mMovement != null) {
							description = "Cracked Internal use[MovementRef:" + mMovement.getDocumentNo() + "]-" + now;
						} else {
							description = "Cracked Internal use-" + now;
						}
						mInventoryForCracked.setDescription(description);
						// C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG - 09 July 09
						C_DocType_ID = getInternalUseDocType();// Added by shusmita on 2020-06-18
						mInventoryForCracked.setC_DocType_ID(C_DocType_ID);
						mInventoryForCracked.setM_Warehouse_ID(M_Warehouse_ID);
						mInventoryForCracked.setApprovalAmt(Env.ZERO);
						mInventoryForCracked.setAD_Org_ID(AD_Org_ID);
						mInventoryForCracked.setMovementDate(DateTrx);// added 12 jan
						boolean isSaveInternalUse_Inventory = mInventoryForCracked.save();
						if (!isSaveInternalUse_Inventory) {
							System.out.println("InternalUse(Cracked) Inventory not saved");
						}
						isInventoryCreatedForCracked = true;
						mInventoryForCrackedId = mInventoryForCracked.get_ID();
						info = info + "Cracked InternalUse Doc No: " + mInventoryForCracked.getDocumentNo() + "\n";
					}

					// cracked qty
					QtyInternalUse = crackedQty;
					if (QtyInternalUse.compareTo(Env.ZERO) == 1) {
						description = "Cracked";
						if (mMovementLine_LineNo != 0) {
							description = description + " [movementLineRef:" + mMovementLine.getLine() + "]";
						}

						// Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLine = new MInventoryLine(mInventoryForCracked, M_Locator_ID, M_Product_ID,
								M_AttributeSetInstance_ID, Env.ZERO, Env.ZERO);

						C_Charge_ID = 1000096; // C_Charge_ID for Cracked
						mInventoryLine.setC_Charge_ID(C_Charge_ID);
						mInventoryLine.setQtyInternalUse(QtyInternalUse);
						InventoryType = "C"; // INVENTORYTYPE_ChargeAccount
						mInventoryLine.setInventoryType(InventoryType);
						mInventoryLine.setDescription(description);
						mInventoryLine.setAD_Org_ID(AD_Org_ID);
						isSaveInternalUse_InventoryLine = mInventoryLine.save();
						if (!isSaveInternalUse_InventoryLine) {
							System.out.println("InternalUse(cracked) InventoryLine not saved");
						}
					}

					if (TotalDamagedQty.compareTo(Env.ZERO) == 1 && !isInventoryCreatedForDamaged) {
						mInventoryForDamaged = new MInventory(Env.getCtx(), 0, null);
						if (mMovement != null) {
							description = "Damaged Internal use[MovementRef:" + mMovement.getDocumentNo() + "]-" + now;
						} else {
							description = "Damaged Internal use-" + now;
						}
						mInventoryForDamaged.setDescription(description);
						// C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG - 09 July 09
						C_DocType_ID = getInternalUseDocType();// Added by shusmita on 2020-06-18
						mInventoryForDamaged.setC_DocType_ID(C_DocType_ID);
						mInventoryForDamaged.setM_Warehouse_ID(M_Warehouse_ID);
						mInventoryForDamaged.setApprovalAmt(Env.ZERO);
						mInventoryForDamaged.setAD_Org_ID(AD_Org_ID);
						mInventoryForDamaged.setMovementDate(DateTrx);// added 12 jan
						boolean isSaveInternalUse_Inventory = mInventoryForDamaged.save();
						if (!isSaveInternalUse_Inventory) {
							System.out.println("InternalUse Inventory not saved");
						}
						isInventoryCreatedForDamaged = true;
						mInventoryForDamagedId = mInventoryForDamaged.get_ID();
						info = info + "Damaged InternalUse Doc No: " + mInventoryForDamaged.getDocumentNo() + "\n";
					}

					// damaged qty
					QtyInternalUse = damagedQty;
					// System.out.println("QtyInternalUse
					// damagedQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO));
					if (QtyInternalUse.compareTo(Env.ZERO) == 1) {
						description = "Damaged";
						if (mMovementLine_LineNo != 0) {
							description = description + " [movementLineRef:" + mMovementLine.getLine() + "]";
						}
						// Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLine = new MInventoryLine(mInventoryForDamaged, M_Locator_ID, M_Product_ID,
								M_AttributeSetInstance_ID, Env.ZERO, Env.ZERO);
						C_Charge_ID = 1000097;// C_Charge_ID for damaged
						mInventoryLine.setC_Charge_ID(C_Charge_ID);
						mInventoryLine.setQtyInternalUse(QtyInternalUse);
						InventoryType = "C"; // INVENTORYTYPE_ChargeAccount
						mInventoryLine.setInventoryType(InventoryType);
						mInventoryLine.setDescription(description);
						mInventoryLine.setAD_Org_ID(AD_Org_ID);
						isSaveInternalUse_InventoryLine = mInventoryLine.save();
						if (!isSaveInternalUse_InventoryLine) {
							System.out.println("InternalUse (damaged) InventoryLine not saved");
						}
					}
				} // line selected
			} // for all bom lines

			// start processes
			if (mMovement != null) {
				// 01 Sep 09
				if (isLineCreated(M_Movement_ID)) {
					System.out.println("run process 1 start");
					String status = mMovement.completeIt();
					mMovement.setDocStatus(status);
					mMovement.save();
					System.out.println("run process 1 end\n\n\n\n\n\n======================================");
					isSave = true;
				} else {
					info = info + "\nError :Movement Not Saved";
					// isSave=false;
				}
			}

			// System.out.println("run process 2 start");
			if (mInventoryForCandlingId > 0) {
				// 15 march 2009
				String status = mInventoryForCandling.completeIt();
				mInventoryForCandling.setDocStatus(status);
				mInventoryForCandling.save();
			}
			if (mInventoryForCrackedId > 0) {
				// 15 march 2009
				String status = mInventoryForCracked.completeIt();
				mInventoryForCracked.setDocStatus(status);
				mInventoryForCracked.save();
			}
			if (mInventoryForDamagedId > 0) {
				// 15 march 2009
				String status = mInventoryForDamaged.completeIt();
				mInventoryForDamaged.setDocStatus(status);
				mInventoryForDamaged.save();
			}
			// System.out.println("run process 2 end");
			isSave = true;
		}
	}

	// Added by shusmita on 2020-06-18
	private int getInternalUseDocType() {
		int doctype_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT C_DocType_ID from C_DocType where docbasetype='MMI' and docsubtypeinv='IU' "
				+ " and ad_client_id =" + AD_Client_ID);
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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

	private void save_Move1() throws Exception {
		// 20 Aug 09
		String shortage_msg1 = "";
		boolean isInsufficient = false;
		// checking for shortage of current product
		shortage_msg1 = isAvailableCurrentProducts();
		if (shortage_msg1 != null && !shortage_msg1.equals("")) {
			isInsufficient = true;
		}
		if (isInsufficient) {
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

			ListItem listitemLocator1 = locatorField1.getSelectedItem();
			Object locatorFieldvalue1 = null;
			Object locatorFieldName1 = null;
			KeyNamePair locatorFieldKeyNamePair1 = null;
			if (listitemLocator1 != null) {
				locatorFieldKeyNamePair1 = (KeyNamePair) listitemLocator1.getValue();
				locatorFieldvalue1 = locatorFieldKeyNamePair1.getKey();
				locatorFieldName1 = locatorFieldKeyNamePair1.getName();
			}
			int M_LocatorTo_ID = 0;
			if (locatorFieldvalue1 != null) {
				M_LocatorTo_ID = Integer.valueOf(locatorFieldvalue1 + "").intValue();
			}
			// System.out.println("M_Locator_ID:"+M_Locator_ID+"locatorName_from:"+locatorName_from);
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

			MMovement mMovement = null;
			boolean isMovementCreated = false;
			boolean isInventoryCreatedForCandling = false;
			boolean isInventoryCreatedForCracked = false;
			boolean isInventoryCreatedForDamaged = false;

			BigDecimal TotalQty = Env.ZERO;

			BigDecimal TotalCandlingQty = Env.ZERO;
			BigDecimal TotalCrackedQty = Env.ZERO;
			BigDecimal TotalDamagedQty = Env.ZERO;
			BigDecimal TotalMovementQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;

			// validations
			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					TotalQty = Env.ZERO;
					isAtLeastOneSelected = true;
					int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
					productName = product1.getName();

					// BigDecimal candlingQty = new
					// BigDecimal(((Textbox)m_CandlingQtyList.get(i)).getValue());
					// TotalCandlingQty=TotalCandlingQty.add(candlingQty);

					BigDecimal crackedQty = new BigDecimal(((Textbox) m_CrackedQtyList.get(i)).getValue());
					TotalCrackedQty = TotalCrackedQty.add(crackedQty);

					BigDecimal damagedQty = new BigDecimal(((Textbox) m_DamagedQtyList.get(i)).getValue());
					TotalDamagedQty = TotalDamagedQty.add(damagedQty);

					BigDecimal movementQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
					TotalMovementQty = TotalMovementQty.add(movementQty);

					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

					// TotalQty=TotalQty.add(candlingQty);
					TotalQty = TotalQty.add(crackedQty);
					TotalQty = TotalQty.add(damagedQty);
					TotalQty = TotalQty.add(movementQty);

					// if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
					if (TotalQty.compareTo(m_AvlQty) == 1) {
						FDialog.error(m_WindowNo, form, "Error",
								"(movement qty +candling qty + cracked qty +damaged qty ) must be less than or equal avlQty .["
										+ product1 + "]");
						return;
					}
				}
			}
			// if no row selected
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}
			// start saving
			int mInventoryForCandlingId = 0;
			int mInventoryForCrackedId = 0;
			int mInventoryForDamagedId = 0;
			MInventory mInventoryForCandling = null;
			MInventory mInventoryForCracked = null;
			MInventory mInventoryForDamaged = null;
			MMovement mMovement_internalUse_Candling = null;
			MMovement mMovement_internalUse_Cracked = null;
			MMovement mMovement_internalUse_Damaged = null;
			// for all product lines

			// Savepoint sp1=null;
			// int savepoint_count=0;
			try {
				/*
				 * trx = Trx.get(trxName, true); //07 Oct 10
				 * trx.getConnection().setTransactionIsolation(trx.getConnection().
				 * TRANSACTION_SERIALIZABLE); trx.getConnection().setAutoCommit(false);
				 * sp1=trx.setSavepoint("sp1");
				 */
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WEggMovement1.java=====trx.getTrxName()::" + trx.getTrxName());
				System.out.println("IsTransaction Active: " + trx.isActive());
				trx.start();
				System.out.println("IsTransaction Active: " + trx.isActive());
				if (trx.isActive()) {
					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							// insert product componenets
							BigDecimal MovementQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
							int M_Product_ID = ((Integer) m_productList.get(i)).intValue();

							String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
							int M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);

							int M_AttributeSetInstanceTo_ID = M_AttributeSetInstance_ID;
							String m_AvlQty_str = (String) m_AvlQtyList.get(i);
							BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

							BigDecimal QtyInternalUse = Env.ZERO;

							// BigDecimal candlingQty = new
							// BigDecimal(((Textbox)m_CandlingQtyList.get(i)).getValue());
							BigDecimal crackedQty = new BigDecimal(((Textbox) m_CrackedQtyList.get(i)).getValue());
							BigDecimal damagedQty = new BigDecimal(((Textbox) m_DamagedQtyList.get(i)).getValue());
							BigDecimal appExpectaion = new BigDecimal(
									((Textbox) m_AppExpectaionList.get(i)).getValue());
							BigDecimal batchNo = new BigDecimal(((Textbox) m_BatchNoList.get(i)).getValue());

							String description = "";
							int C_DocType_ID = 0;

							if (isSetter(M_LocatorTo_ID)) {
								M_AttributeSetInstanceTo_ID = getAttributeSetInstanceID(M_AttributeSetInstance_ID,
										M_Product_ID, M_Locator_ID, "" + appExpectaion, "" + batchNo);
							}

							if (TotalMovementQty.compareTo(Env.ZERO) == 1 && !isMovementCreated) {
								mMovement = new MMovement(Env.getCtx(), 0, trx.getTrxName()); // 02 Nov 10
								description = "EggMovement:" + now + "[From:" + locatorName_from + " To:"
										+ locatorFieldName1 + "]" + "BatchNo:" + batchNo;
								mMovement.setDescription(description);
								C_DocType_ID = 1000022;// Material Movement 26 July 09
								mMovement.setC_DocType_ID(C_DocType_ID);
								mMovement.setApprovalAmt(Env.ZERO);
								mMovement.setAD_Org_ID(AD_Org_ID);
								mMovement.setMovementDate(DateTrx);
								boolean isSavemMovement = mMovement.save();
								if (!isSavemMovement) {
									System.out.println("Movement not saved");
								} else {
									// 01 Sep 09
									M_Movement_ID = mMovement.get_ID();
								}
								isMovementCreated = true;
								info = info + "MovementRef:   " + mMovement.getDocumentNo() + "=" + description + "\n"; // 04
																														// Nov
																														// 09
							}

							String mMovemenDocumentNo = "";
							if (mMovement != null) {
								mMovemenDocumentNo = mMovement.getDocumentNo();
								// info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n"; // 04 Nov 09
							}
							MMovementLine mMovementLine = null;
							if (MovementQty.compareTo(Env.ZERO) == 1) {
								mMovementLine = new MMovementLine(mMovement);
								mMovementLine.setM_Product_ID(M_Product_ID);
								mMovementLine.setM_Locator_ID(M_Locator_ID);
								mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
								// System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
								mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
								mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
								mMovementLine.setMovementQty(MovementQty);
								mMovementLine.setAD_Org_ID(AD_Org_ID);
								boolean isSavemMovementLine = mMovementLine.save();
								if (!isSavemMovementLine) {
									System.out.println("MovementLine not saved");
								}
							}
							int mMovementLine_LineNo = 0;
							if (mMovementLine != null) {
								mMovementLine_LineNo = mMovementLine.getLine();
							}

							// internal use code start
							if (TotalCandlingQty.compareTo(Env.ZERO) == 1 && !isInventoryCreatedForCandling) {
								mMovement_internalUse_Candling = new MMovement(Env.getCtx(), 0, trx.getTrxName()); // 02
																													// Nov
																													// 10
								description = "EggMovement CandlingInternalUse:" + now + "[From:" + locatorName_from
										+ " To:" + m_internalUse_locator_name + "]";
								if (mMovement.get_ID() > 0)
									description = description + "\nMoveRef:[" + mMovement.getDocumentNo() + "]";
								mMovement_internalUse_Candling.setDescription(description);
								C_DocType_ID = 1000022;// Material Movement 26 July 09
								mMovement_internalUse_Candling.setC_DocType_ID(C_DocType_ID);
								mMovement_internalUse_Candling.setApprovalAmt(Env.ZERO);
								mMovement_internalUse_Candling.setAD_Org_ID(AD_Org_ID);
								mMovement_internalUse_Candling.setMovementDate(DateTrx);
								boolean isSavemMovement = mMovement_internalUse_Candling.save();
								if (!isSavemMovement) {
									System.out.println("Movement not saved");
								} else {
									// 01 Sep 09
									M_Movement_ID = mMovement_internalUse_Candling.get_ID();
								}
								isMovementCreated = true;
								info = info + "Candling InternalUse MovementRef:   "
										+ mMovement_internalUse_Candling.getDocumentNo() + "=" + description + "\n"; // 04
																														// Nov
																														// 09
							}

							MInventoryLine mInventoryLine = null;
							int C_Charge_ID = 0;
							boolean isSaveInternalUse_InventoryLine = false;
							String InventoryType = "C";

							// candling qty
							/*
							 * QtyInternalUse=candlingQty; //System.out.println("TotalCandlingQty::"+
							 * TotalCandlingQty+"===QtyInternalUse candlingQty::"+QtyInternalUse+">>>>>>>"+
							 * QtyInternalUse.compareTo(Env.ZERO));
							 * if(QtyInternalUse.compareTo(Env.ZERO)==1) { MMovementLine
							 * mMovementLine_internaluse=null; if(QtyInternalUse.compareTo(Env.ZERO)==1) {
							 * mMovementLine_internaluse=new MMovementLine(mMovement_internalUse_Candling);
							 * mMovementLine_internaluse.setM_Product_ID(M_Product_ID);
							 * mMovementLine_internaluse.setM_Locator_ID(M_Locator_ID);
							 * mMovementLine_internaluse.setM_LocatorTo_ID(m_internalUse_locator_id);
							 * //System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+
							 * "M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
							 * mMovementLine_internaluse.setM_AttributeSetInstance_ID(
							 * M_AttributeSetInstance_ID);
							 * mMovementLine_internaluse.setM_AttributeSetInstanceTo_ID(
							 * M_AttributeSetInstanceTo_ID);
							 * mMovementLine_internaluse.setMovementQty(QtyInternalUse);
							 * mMovementLine_internaluse.setAD_Org_ID(AD_Org_ID); boolean
							 * isSavemMovementLine=mMovementLine_internaluse.save();
							 * if(!isSavemMovementLine) { System.out.println("MovementLine not saved"); }
							 * 
							 * //when giving internal use then there will also be an entry
							 * X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched=new
							 * X_M_ChickProd_Unhatched(Env.getCtx(),0,trx.getTrxName());
							 * x_M_ChickProd_Unhatched.setAD_Org_ID(AD_Org_ID);
							 * x_M_ChickProd_Unhatched.setM_Movement_ID(M_Movement_ID);
							 * x_M_ChickProd_Unhatched.setMovementDate(DateTrx);
							 * x_M_ChickProd_Unhatched.setM_Product_ID(M_Product_ID);
							 * x_M_ChickProd_Unhatched.setM_AttributeSetInstance_ID(
							 * M_AttributeSetInstanceTo_ID);
							 * x_M_ChickProd_Unhatched.setM_Locator_ID(M_Locator_ID);
							 * x_M_ChickProd_Unhatched.setT_Qty(m_AvlQty);
							 * x_M_ChickProd_Unhatched.setCandlingQty(QtyInternalUse);
							 * 
							 * x_M_ChickProd_Unhatched.setSetter_ID(M_LocatorTo_ID); // 19 Dec 10
							 * x_M_ChickProd_Unhatched.setProcessed(false); // 19 Dec 10
							 * x_M_ChickProd_Unhatched.setBatchNo(""+batchNo); // 19 Dec 10
							 * if(!x_M_ChickProd_Unhatched.save()) {
							 * log.severe("Could not save in the custom table."); } }
							 * 
							 * }
							 */
							if (TotalCrackedQty.compareTo(Env.ZERO) == 1 && !isInventoryCreatedForCracked) {
								mMovement_internalUse_Cracked = new MMovement(Env.getCtx(), 0, trx.getTrxName()); // 02
																													// Nov
																													// 10
								description = "EggMovement CrackedInternalUse:" + now + "[From:" + locatorName_from
										+ " To:" + m_internalUse_locator_name + "]";
								if (mMovement.get_ID() > 0)
									description = description + "\nMoveRef:[" + mMovement.getDocumentNo() + "]";
								mMovement_internalUse_Cracked.setDescription(description);
								C_DocType_ID = 1000022;// Material Movement 26 July 09
								mMovement_internalUse_Cracked.setC_DocType_ID(C_DocType_ID);
								mMovement_internalUse_Cracked.setApprovalAmt(Env.ZERO);
								mMovement_internalUse_Cracked.setAD_Org_ID(AD_Org_ID);
								mMovement_internalUse_Cracked.setMovementDate(DateTrx);
								boolean isSavemMovement = mMovement_internalUse_Cracked.save();
								if (!isSavemMovement) {
									System.out.println("Movement not saved");
								} else {
									// 01 Sep 09
									M_Movement_ID = mMovement_internalUse_Cracked.get_ID();
								}
								isMovementCreated = true;
								info = info + "Cracked Internal use MovementRef:   "
										+ mMovement_internalUse_Cracked.getDocumentNo() + "=" + description + "\n"; // 04
																													// Nov
																													// 09

							}

							// cracked qty
							QtyInternalUse = crackedQty;
							if (QtyInternalUse.compareTo(Env.ZERO) == 1) {
								MMovementLine mMovementLine_internaluse = null;
								if (QtyInternalUse.compareTo(Env.ZERO) == 1) {
									mMovementLine_internaluse = new MMovementLine(mMovement_internalUse_Cracked);
									mMovementLine_internaluse.setM_Product_ID(M_Product_ID);
									mMovementLine_internaluse.setM_Locator_ID(M_Locator_ID);
									mMovementLine_internaluse.setM_LocatorTo_ID(m_internalUse_locator_id);
									// System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
									mMovementLine_internaluse.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
									mMovementLine_internaluse
											.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
									mMovementLine_internaluse.setMovementQty(QtyInternalUse);
									mMovementLine_internaluse.setAD_Org_ID(AD_Org_ID);
									boolean isSavemMovementLine = mMovementLine_internaluse.save();
									if (!isSavemMovementLine) {
										System.out.println("MovementLine not saved");
									}

									// when giving internal use then there will also be an entry
									X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched = new X_M_ChickProd_Unhatched(
											Env.getCtx(), 0, trx.getTrxName());
									x_M_ChickProd_Unhatched.setAD_Org_ID(AD_Org_ID);
									x_M_ChickProd_Unhatched.setM_Movement_ID(M_Movement_ID);
									x_M_ChickProd_Unhatched.setMovementDate(DateTrx);
									x_M_ChickProd_Unhatched.setM_Product_ID(M_Product_ID);
									x_M_ChickProd_Unhatched.setM_AttributeSetInstance_ID(M_AttributeSetInstanceTo_ID);
									x_M_ChickProd_Unhatched.setM_Locator_ID(M_Locator_ID);
									x_M_ChickProd_Unhatched.setT_Qty(m_AvlQty);
									x_M_ChickProd_Unhatched.setCandlingQty(QtyInternalUse);

									x_M_ChickProd_Unhatched.setSetter_ID(M_LocatorTo_ID); // 19 Dec 10
									x_M_ChickProd_Unhatched.setProcessed(false); // 19 Dec 10
									x_M_ChickProd_Unhatched.setBatchNo("" + batchNo); // 19 Dec 10

									if (!x_M_ChickProd_Unhatched.save()) {
										log.severe("Could not save in the custom table.");
									}

								}

							}

							if (TotalDamagedQty.compareTo(Env.ZERO) == 1 && !isInventoryCreatedForDamaged) {
								mMovement_internalUse_Damaged = new MMovement(Env.getCtx(), 0, trx.getTrxName()); // 02
																													// Nov
																													// 10
								description = "EggMovement DamagedInternalUse:" + now + "[From:" + locatorName_from
										+ " To:" + m_internalUse_locator_name + "]";
								if (mMovement.get_ID() > 0)
									description = description + "\nMoveRef:[" + mMovement.getDocumentNo() + "]";
								mMovement_internalUse_Damaged.setDescription(description);
								C_DocType_ID = 1000022;// Material Movement 26 July 09
								mMovement_internalUse_Damaged.setC_DocType_ID(C_DocType_ID);
								mMovement_internalUse_Damaged.setApprovalAmt(Env.ZERO);
								mMovement_internalUse_Damaged.setAD_Org_ID(AD_Org_ID);
								mMovement_internalUse_Damaged.setMovementDate(DateTrx);
								boolean isSavemMovement = mMovement_internalUse_Damaged.save();
								if (!isSavemMovement) {
									System.out.println("Movement not saved");
								} else {
									// 01 Sep 09
									M_Movement_ID = mMovement_internalUse_Damaged.get_ID();
								}
								isMovementCreated = true;
								info = info + "Damaged Internal use MovementRef:"
										+ mMovement_internalUse_Damaged.getDocumentNo() + "=" + description + "\n"; // 04
																													// Nov
																													// 09

							}

							// damaged qty
							QtyInternalUse = damagedQty;
							// System.out.println("QtyInternalUse
							// damagedQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO));
							if (QtyInternalUse.compareTo(Env.ZERO) == 1) {
								MMovementLine mMovementLine_internaluse = null;
								if (QtyInternalUse.compareTo(Env.ZERO) == 1) {
									mMovementLine_internaluse = new MMovementLine(mMovement_internalUse_Damaged);
									mMovementLine_internaluse.setM_Product_ID(M_Product_ID);
									mMovementLine_internaluse.setM_Locator_ID(M_Locator_ID);
									mMovementLine_internaluse.setM_LocatorTo_ID(m_internalUse_locator_id);
									// System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
									mMovementLine_internaluse.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
									mMovementLine_internaluse
											.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
									mMovementLine_internaluse.setMovementQty(QtyInternalUse);
									mMovementLine_internaluse.setAD_Org_ID(AD_Org_ID);
									boolean isSavemMovementLine = mMovementLine_internaluse.save();
									if (!isSavemMovementLine) {
										System.out.println("MovementLine not saved");
									}

									// when giving internal use then there will also be an entry
									X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched = new X_M_ChickProd_Unhatched(
											Env.getCtx(), 0, trx.getTrxName());
									x_M_ChickProd_Unhatched.setAD_Org_ID(AD_Org_ID);
									x_M_ChickProd_Unhatched.setM_Movement_ID(M_Movement_ID);
									x_M_ChickProd_Unhatched.setMovementDate(DateTrx);
									x_M_ChickProd_Unhatched.setM_Product_ID(M_Product_ID);
									x_M_ChickProd_Unhatched.setM_AttributeSetInstance_ID(M_AttributeSetInstanceTo_ID);
									x_M_ChickProd_Unhatched.setM_Locator_ID(M_Locator_ID);
									x_M_ChickProd_Unhatched.setT_Qty(m_AvlQty);
									x_M_ChickProd_Unhatched.setCandlingQty(QtyInternalUse);

									x_M_ChickProd_Unhatched.setSetter_ID(M_LocatorTo_ID); // 19 Dec 10
									x_M_ChickProd_Unhatched.setProcessed(false); // 19 Dec 10
									x_M_ChickProd_Unhatched.setBatchNo("" + batchNo); // 19 Dec 10

									if (!x_M_ChickProd_Unhatched.save()) {
										log.severe("Could not save in the custom table.");
									}

								}

							}
						} // line selected
					} // for all bom lines

					// start processes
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

					System.out.println("run process 2 start");
					if (mMovement_internalUse_Candling != null) {
						mMovement_internalUse_Candling.setDocAction(mMovement_internalUse_Candling.DOCACTION_Complete);
						boolean isProcessed = mMovement_internalUse_Candling.processIt(MMovement.DOCACTION_Complete);
						boolean isMovementSave = false;
						isMovementSave = mMovement_internalUse_Candling.save();
						if (isMovementSave) {

						} else {
							String status = mMovement_internalUse_Candling.getDocStatus();
							info = info + "[<font color=red>" + status + "</font>]\n";
						}
					}
					if (mMovement_internalUse_Cracked != null) {
						mMovement_internalUse_Cracked.setDocAction(mMovement_internalUse_Cracked.DOCACTION_Complete);
						boolean isProcessed = mMovement_internalUse_Cracked.processIt(MMovement.DOCACTION_Complete);
						boolean isMovementSave = false;
						isMovementSave = mMovement_internalUse_Cracked.save();
						if (isMovementSave) {

						} else {
							String status = mMovement.getDocStatus();
							info = info + "[<font color=red>" + status + "</font>]\n";
						}
					}
					if (mMovement_internalUse_Damaged != null) {
						mMovement_internalUse_Damaged.setDocAction(mMovement_internalUse_Damaged.DOCACTION_Complete);
						boolean isProcessed = mMovement_internalUse_Damaged.processIt(MMovement.DOCACTION_Complete);
						boolean isMovementSave = false;
						isMovementSave = mMovement_internalUse_Damaged.save();
						if (isMovementSave) {

						} else {
							String status = mMovement_internalUse_Cracked.getDocStatus();
							info = info + "[<font color=red>" + status + "</font>]\n";
						}
					}
					System.out.println("run process 2 end");
					// System.out.println("SETTING AN
					// ERROR############################################################\n\n\n\n\n\n======================================");
					// int result = 100/0; // Create an err
					trx.getConnection().commit();
					isSave = true;
				} else {
					isSave = false;
					info = "<font color=red size=4>Error :Documents Not Saved.Plese Give entry Again.</font>";
				}
			} catch (Exception e) {
				System.out.println("Setter Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "
						+ e.getMessage() + "\nStackTrace:" + e.getStackTrace());
				info = info + "<font color=red size=4>Error :Documents Not Saved.Plese Give entry Again.</font>";
				isSave = false;
				System.out.println("Excep" + e.getMessage());
			} finally {
				if (trx != null) {
					trx.close();
				}
			}
		}
	}

	private void save_Move2() throws Exception {
		// 20 Aug 09
		String shortage_msg1 = "";
		boolean isInsufficient = false;
		// checking for shortage of current product
		shortage_msg1 = isAvailableCurrentProducts();
		if (shortage_msg1 != null && !shortage_msg1.equals("")) {
			isInsufficient = true;
		}
		if (isInsufficient) {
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

			ListItem listitemLocator1 = locatorField1.getSelectedItem();
			Object locatorFieldvalue1 = null;
			Object locatorFieldName1 = null;
			KeyNamePair locatorFieldKeyNamePair1 = null;
			if (listitemLocator1 != null) {
				locatorFieldKeyNamePair1 = (KeyNamePair) listitemLocator1.getValue();
				locatorFieldvalue1 = locatorFieldKeyNamePair1.getKey();
				locatorFieldName1 = locatorFieldKeyNamePair1.getName();
			}
			int M_LocatorTo_ID = 0;
			if (locatorFieldvalue1 != null) {
				M_LocatorTo_ID = Integer.valueOf(locatorFieldvalue1 + "").intValue();
			}
			// System.out.println("M_Locator_ID:"+M_Locator_ID+"locatorName_from:"+locatorName_from);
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

			String batchNo = new String(batchNoField.getValue());// 28 Dec 10

			MMovement mMovement = null;
			boolean isMovementCreated = false;
			boolean isInventoryCreatedForCandling = false;
			boolean isInventoryCreatedForCracked = false;
			boolean isInventoryCreatedForDamaged = false;

			BigDecimal TotalQty = Env.ZERO;

			BigDecimal TotalCandlingQty = Env.ZERO;
			BigDecimal TotalCrackedQty = Env.ZERO;
			BigDecimal TotalDamagedQty = Env.ZERO;
			BigDecimal TotalMovementQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;

			// validations
			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					TotalQty = Env.ZERO;
					isAtLeastOneSelected = true;
					int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
					productName = product1.getName();

					// BigDecimal candlingQty = new
					// BigDecimal(((Textbox)m_CandlingQtyList.get(i)).getValue());
					// TotalCandlingQty=TotalCandlingQty.add(candlingQty);

					BigDecimal crackedQty = new BigDecimal(((Textbox) m_CrackedQtyList.get(i)).getValue());
					TotalCrackedQty = TotalCrackedQty.add(crackedQty);

					BigDecimal damagedQty = new BigDecimal(((Textbox) m_DamagedQtyList.get(i)).getValue());
					TotalDamagedQty = TotalDamagedQty.add(damagedQty);

					BigDecimal movementQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
					TotalMovementQty = TotalMovementQty.add(movementQty);

					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

					// TotalQty=TotalQty.add(candlingQty);
					TotalQty = TotalQty.add(crackedQty);
					TotalQty = TotalQty.add(damagedQty);
					TotalQty = TotalQty.add(movementQty);

					// if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
					if (TotalQty.compareTo(m_AvlQty) == 1) {
						FDialog.error(m_WindowNo, form, "Error",
								"(movement qty +candling qty + cracked qty +damaged qty ) must be less than or equal avlQty .["
										+ product1 + "]");
						return;
					}
				}
			}
			// if no row selected
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}

			// start saving
			// for all product lines
			// Savepoint sp1=null;
			// int savepoint_count=0;
			try {
				boolean isCommit = true;
				/*
				 * trx = Trx.get(trxName, true); //07 Oct 10
				 * trx.getConnection().setTransactionIsolation(trx.getConnection().
				 * TRANSACTION_SERIALIZABLE); trx.getConnection().setAutoCommit(false);
				 * sp1=trx.setSavepoint("sp1");
				 */
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WEggMovement1.java=====trx.getTrxName()::" + trx.getTrxName());
				System.out.println("IsTransaction Active: " + trx.isActive());
				trx.start();
				System.out.println("IsTransaction Active: " + trx.isActive());
				if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							// insert product componenets
							BigDecimal MovementQty = new BigDecimal(((Textbox) m_MovQtyList.get(i)).getValue());
							int M_Product_ID = ((Integer) m_productList.get(i)).intValue();

							String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
							int M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);

							int M_AttributeSetInstanceTo_ID = M_AttributeSetInstance_ID;
							String m_AvlQty_str = (String) m_AvlQtyList.get(i);
							BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

							BigDecimal QtyInternalUse = Env.ZERO;

							// BigDecimal candlingQty = new
							// BigDecimal(((Textbox)m_CandlingQtyList.get(i)).getValue());
							BigDecimal crackedQty = new BigDecimal(((Textbox) m_CrackedQtyList.get(i)).getValue());
							BigDecimal damagedQty = new BigDecimal(((Textbox) m_DamagedQtyList.get(i)).getValue());
							BigDecimal appExpectaion = new BigDecimal(
									((Textbox) m_AppExpectaionList.get(i)).getValue());
							// BigDecimal batchNo = new
							// BigDecimal(((Textbox)m_BatchNoList.get(i)).getValue());

							String description = "";
							int C_DocType_ID = 0;
							M_AttributeSetInstanceTo_ID = M_AttributeSetInstance_ID;

							MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
									M_AttributeSetInstanceTo_ID, null);
							int count = 0;
							// flock number of 000
							// String flock="";
							String age = "";

							if (mAttributeSetInstance.getDescription() != null
									&& !mAttributeSetInstance.getDescription().isEmpty()) {
								StringTokenizer st = new StringTokenizer(mAttributeSetInstance.getDescription(), "_");

								while (st.hasMoreTokens()) {
									if (count == 0) {
										String f = st.nextToken();
										count++;
										// break;
										// continue;
									}
									if (count == 1) {
										age = st.nextToken();
										count++;
										break;
									}
								}
							}
							if (isCommit) {
								X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), 0, get_TrxName());
								Production.setDescription("SetterMovement");
								Production.setAD_Org_ID(AD_Org_ID);
								Production.setM_Locator_ID(M_Locator_ID);
								Production.setT_Date(DateTrx);
								Production.setM_Product_ID(M_Product_ID);
								Production.setMovementQty(MovementQty);
								Production.setCrackedQty(crackedQty);
								Production.setAppExp(appExpectaion);
								Production.setDamagedQty(damagedQty);
								Production.setQty(m_AvlQty);
								Production.setDay(Integer.valueOf(age));
								// Production.setM_Movement_ID(M_Movement_ID);//movementID
								Production.setSetter_ID(M_LocatorTo_ID);
								MAttributeSetInstance mset = new MAttributeSetInstance(Env.getCtx(),
										M_AttributeSetInstanceTo_ID, get_TrxName()); // 02 Nov 10
								if (mset.getDescription() != null && mset.getDescription().contains("_")) {
									String alist[] = mset.getDescription().split("_");
									Production.setFlock(alist[0]);
								}

								Production.setM_AttributeSetInstance_ID(M_AttributeSetInstanceTo_ID);
								Production.setisProcessed(false);
								Production.setBatchNo(batchNo);
								Production.setProcessed(false);
								// isCommit=Production.save();

								if (!Production.save()) {
									isCommit = false;
								}

							}

						} // line selected
					} // for all bom lines

					if (isCommit) {
						trx.commit();
						isSave = true;
						info = info + "Setter Movement Draft Data Entry Saved.";
					} else {
						System.out.println("Setter Movement Data Entry is not saved");
						info = "<font color=red>Error :Documents Not Saved.Plese Give entry Again.</font>";
						isSave = false;
						try {
							trx.rollback();
						} catch (Exception e1) {

						}
					}
				} else { // Transaction is not active

					isSave = false;
					info = info + "<font color=red>Error :Transaction: " + get_TrxName()
							+ " is unable to Active.Please try again.</font>";
				}
			} catch (Exception e) {

				info = "<font color=red>Error :Documents Not Saved.Plese Give entry Again.</font>";
				isSave = false;
				try {
					trx.rollback();
				} catch (Exception e1) {

				}

			} finally {
				if (trx != null) {
					trx.close();
				}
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
			}

			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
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

	public Vector asiList(int M_AttributeSet_ID, int MAttributeSetInstanceID) {
		Vector v = null;
		Vector v1 = null;
		String desc = "";
		ArrayList vList = new ArrayList();
		String sql = "" + "SELECT "
				+ " mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber,mau.SeqNo "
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
				String seqNo = rs.getString(6);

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
				v1.add(5, "" + seqNo);

				int m_attribute_id = Integer.parseInt(m_attribute_id_str);
				vList.add(index, v1);
				// desc=desc+"_"+value;
				if (index != 0) {
					desc = desc + "_" + value;
				}
				index++;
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
	 * getAttributeSetInstanceID new id with m_AppExpectaion
	 * 
	 * @date: 1 Feb
	 */

	public int getAttributeSetInstanceID(int attributesetInstanceFromId, int M_Product_ID, int M_Locator_ID,
			String m_AppExpectaion, String m_BatchNo) {
		int M_AttributeSetInstance_ID = 0;
		// Get product for the attribute set
		int M_AttributeSet_ID = 0;
		MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
		System.out
				.println("bproduct*************productName" + bproduct.getName() + "attributesetInstanceFromId::::::::"
						+ attributesetInstanceFromId + "\nm_AppExpectaion::" + m_AppExpectaion);
		bproduct.setM_Locator_ID(M_Locator_ID);
		MAttributeSet mAttributeSet1 = bproduct.getAttributeSet();
		MAttribute[] attributes = null;
		if (mAttributeSet1 != null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute()) {
			M_AttributeSet_ID = mAttributeSet1.getM_AttributeSet_ID();
			if (M_AttributeSet_ID != 0) {
				if (mAttributeInstance != null) {
					// MAttribute[] attributes=mAttributeSet1.getMAttributes(true);
					attributes = mAttributeSet1.getMAttributes(true);
				}
			}
		}

		System.out.println("-----mAttributeSet1::" + mAttributeSet1 + "--mAttributeSet1.isMandatoryAlways()::"
				+ mAttributeSet1.isMandatoryAlways() + "mAttributeSet1.isInstanceAttribute()::"
				+ mAttributeSet1.isInstanceAttribute() + "M_AttributeSet_ID::" + M_AttributeSet_ID + "attributes::"
				+ attributes);

		Vector v = null;
		// here the new M_AttributeSetInstance_ID is seted as M_AttributeSetInstance
		// copied from its product M_AttributeSetInstance
		v = asiList(M_AttributeSet_ID, attributesetInstanceFromId);
		System.out.println("v:::" + v);
		String desc = (String) v.get(0);
		System.out.println("desc:::" + desc);
		ArrayList vList = (ArrayList) v.get(1);

		M_AttributeSetInstance_ID = Integer.parseInt("" + attributesetInstanceFromId);
		MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(ctx, M_AttributeSetInstance_ID,
				get_TrxName()); // 02 Nov 10

		String value = "0";
		String description = "";
		boolean isNew_m_AppExpectaion = true;
		boolean isNew_m_BatchNo = true;
		for (int z = 0; z < vList.size(); z++) {
			Vector v1 = (Vector) vList.get(z);
			String m_attribute_id_str = (String) v1.get(0);
			String isActive = (String) v1.get(1);
			String m_attributevalue_id = (String) v1.get(2);
//			String value=(String)v1.get(3);
			value = (String) v1.get(3);
			String value_number = (String) v1.get(4);
			String seqNo = (String) v1.get(5);

			System.out.println("seqNo::" + seqNo);

			if (value == null) {
				value = "";
			}
			if (value != null && value.equals("null")) {
				value = "";
			}
			if (seqNo != null && seqNo.equals("90")) {
				value = "" + m_AppExpectaion;

				int M_Attribute_ID = Integer.parseInt(m_attribute_id_str);
//				MAttributeInstance mAttributeInstance1=new MAttributeInstance(ctx, M_Attribute_ID,
//						M_AttributeSetInstance_ID, value, trxName);
//				mAttributeInstance1.save();

				String sql = ""
//			 		+ "SELECT * FROM " 
						+ " UPDATE  " + " m_attributeinstance  " + " SET" + " VALUE= '" + value + "'" + " WHERE "
						+ " m_attributesetinstance_id=" + M_AttributeSetInstance_ID + "" + " AND M_Attribute_ID="
						+ M_Attribute_ID + "";
				System.out.println("update sql::::sql::" + sql);
				try {
					// DB.executeUpdate(sql, null);
					DB.executeUpdate(sql, get_TrxName()); // 02 Nov 10
					isNew_m_AppExpectaion = false;
				} catch (Exception e) {
					log.log(Level.SEVERE, sql.toString(), e);
				}

			}
			if (seqNo != null && seqNo.equals("140")) {
				value = "" + m_BatchNo;
				int M_Attribute_ID = Integer.parseInt(m_attribute_id_str);
				String sql = "" + " UPDATE  " + " m_attributeinstance  " + " SET" + " VALUE= '" + value + "'"
						+ " WHERE " + " m_attributesetinstance_id=" + M_AttributeSetInstance_ID + ""
						+ " AND M_Attribute_ID=" + M_Attribute_ID + "";
				System.out.println("update sql::::sql::" + sql);
				try {
					// DB.executeUpdate(sql, null);
					DB.executeUpdate(sql, get_TrxName()); // 02 Nov 10
					isNew_m_BatchNo = false;
				} catch (Exception e) {
					log.log(Level.SEVERE, sql.toString(), e);
				}
			}
			// description=description+"_"+value;
		}

		HashMap attribUse_hm = new HashMap();
		int m_AppExpectaion_M_Attribute_ID = 0;
		int m_BatchNo_M_Attribute_ID = 0;
		if (isNew_m_AppExpectaion || isNew_m_BatchNo) {
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			String sql = "SELECT mau.M_Attribute_ID,mau.SeqNo " + " FROM M_AttributeUse mau"
					+ " WHERE mau.M_AttributeSet_ID=" + M_AttributeSet_ID + "" + " ORDER BY mau.SeqNo";
			System.out.println("sql::" + sql);

			try {
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					int M_Attribute_ID = rs.getInt(1);
					String seqNo = rs.getString(2);
					if (isNew_m_AppExpectaion && seqNo != null && seqNo.equals("90")) {
						m_AppExpectaion_M_Attribute_ID = M_Attribute_ID;
					}

					if (isNew_m_BatchNo && seqNo != null && seqNo.equals("140")) {
						m_BatchNo_M_Attribute_ID = M_Attribute_ID;
					}
					System.out.println(rs.getInt(1) + "-" + rs.getString(2));
				}
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			} finally {
				try {
					rs.close();
					pstmt.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}

			}
		}

		if (isNew_m_AppExpectaion) {

			MAttributeInstance mAttributeInstance = new MAttributeInstance(ctx, 0, get_TrxName());
			mAttributeInstance.setM_Attribute_ID(m_AppExpectaion_M_Attribute_ID);
			mAttributeInstance.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
			mAttributeInstance.setValue(value);
			mAttributeInstance.save();
		}

		if (isNew_m_BatchNo) {

			MAttributeInstance mAttributeInstance = new MAttributeInstance(ctx, 0, get_TrxName());
			mAttributeInstance.setM_Attribute_ID(m_BatchNo_M_Attribute_ID);
			mAttributeInstance.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
			mAttributeInstance.setValue(value);
			mAttributeInstance.save();
		}

		// 13 Dec 10
		set_asiDescriptionBySeqNo(M_AttributeSet_ID, M_AttributeSetInstance_ID, "90", m_AppExpectaion, "140",
				m_BatchNo);
		return M_AttributeSetInstance_ID;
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

	public boolean isSetter(int M_LocatorTo_ID) {
		boolean isSetter = false;

		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT " + " M_Locator_ID ,Value  FROM  M_Locator" + " WHERE " + " M_Locator_ID=" + M_LocatorTo_ID
				+ " AND " + " value like '%-Setter%'" + "");
		System.out.println("sql.toString()::" + sql.toString());
//		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				isSetter = true;
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("---" + e.getMessage());
		}
		return isSetter;
	}

	public void set_asiDescriptionBySeqNo(int M_AttributeSet_ID, int MAttributeSetInstanceID, String seqNumber,
			String valueStr) {
		String desc = "";
		String sql = "" + "SELECT "
				+ " mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber,mau.SeqNo "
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
				String seqNo = rs.getString(6);

				if (value == null) {
					value = "0";
				}
				if (value != null && value.equals("null")) {
					value = "0";
				}

				// if(seqNo !=null && seqNo.equals(seqNumber))
				// {
				// value=valueStr;
				// }
				desc = desc + "_" + value;
			}

			if (desc.startsWith("_")) {
				desc = desc.substring(1);
			}

			sql = "" + " UPDATE  " + " m_attributesetinstance  " + " SET" + " description= '" + desc + "'" + " WHERE "
					+ " m_attributesetinstance_id=" + MAttributeSetInstanceID;
			System.out.println("update sql::::sql::" + sql);
			// DB.executeUpdate(sql, null);
			DB.executeUpdate(sql, trx.getTrxName()); // 04 Nov 10

		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	public void set_asiDescriptionBySeqNo(int M_AttributeSet_ID, int MAttributeSetInstanceID, String seqNumber1,
			String valueStr1, String seqNumber2, String valueStr2) {
		String desc = "";
		String sql = "" + "SELECT "
				+ " mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber,mau.SeqNo "
				// ,mau.M_Attribute_ID,mau.SeqNo
				+ " 	FROM  " + " 	m_attributeinstance  mai " + " 	,M_AttributeUse mau " + " 	WHERE "
				+ "     m_attributesetinstance_id=" + MAttributeSetInstanceID + "" + " 	and "
				+ "    mau.M_AttributeSet_ID=" + M_AttributeSet_ID + " "
				+ " 	and mai.m_attribute_id=mau.m_attribute_id " + " 	ORDER BY mau.SeqNo";
		System.out.println("asiList::::sql::" + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			int index = 0;
			while (rs.next()) {
				String m_attribute_id_str = rs.getString(1);
				String isActive = rs.getString(2);
				String m_attributevalue_id = rs.getString(3);
				String value = rs.getString(4);
				String value_number = rs.getString(5);
				String seqNo = rs.getString(6);

				if (value == null) {
					value = "0";
				}
				if (value != null && value.equals("null")) {
					value = "0";
				}

				if (seqNo != null && seqNo.equals(seqNumber1)) {
					value = valueStr1;
				}

				if (seqNo != null && seqNo.equals(seqNumber2)) {
					value = valueStr2;
				}

				desc = desc + "_" + value;
			}

			if (desc.startsWith("_")) {
				desc = desc.substring(1);
			}

			sql = "" + " UPDATE  " + " m_attributesetinstance  " + " SET" + " description= '" + desc + "'" + " WHERE "
					+ " m_attributesetinstance_id=" + MAttributeSetInstanceID;
			System.out.println("update sql::::sql::" + sql);
			// DB.executeUpdate(sql, null);
			DB.executeUpdate(sql, get_TrxName()); // 04 Nov 10

		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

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
		// 07 July 10
		sql = new StringBuffer("");
		sql.append("SELECT" + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
				" sum(coalesce(s.qtyonhand ,0)) AS avlQty , " + // 4
				" sum (s.qtyonhand) as qtyonhand, " + // 5
				// -- Instance
				" s.M_AttributeSetInstance_ID,asi.description" + // 6,7
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+
				// get filter by product category Egg
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000059) "
				+ // Egg
					// get data by organization and location
				" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID + " "
				+ " AND s.AD_Client_ID=" + AD_Client_ID + ""
				+ " group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description" +
				// quantity can not be zero
				" having sum(coalesce( s.qtyonhand ,0)) > 0 ");

		// System.out.println("getProductList1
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
				line.add(rs.getString(7)); // 2-attrib from //=================line2[attrib set from]
				line.add(rs.getString(4)); // 3-Qty available //================line3[available qty]
				line.add(rs.getString(6)); // =================line4[attrib set from id]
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

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts() throws Exception {
		// System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n====================================================================================================");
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
			// System.out.println("availableQty:"+availableQty+"key1::"+key1);
			if (hm.containsKey(key1)) {
				BigDecimal availableQty1 = (BigDecimal) hm.get(key1);
				// System.out.println("availableQty:"+availableQty+"availableQty1:"+availableQty1+"availableQty.compareTo(availableQty1)::"+availableQty.compareTo(availableQty1));
				if (availableQty.compareTo(availableQty1) < 0) {
					shortage_msg = "<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>";
					break;
				}
			}
		}
		return shortage_msg;
	}

	/**
	 * Check if Line is created
	 * 
	 * @author Muntasim
	 * @date 01 Sep 09
	 */
	private boolean isLineCreated(int headerId) throws Exception {
		boolean isCreated = false;

		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT" + " M_MovementLine_ID " + " FROM M_MovementLine" + " WHERE " + " M_Movement_ID=" + headerId
				+ "" + "");
		// System.out.println("isLineCreated sql::"+sql.toString());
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
	 * @date 01 Sep 09 Delete alll the records as an error has been occured.
	 * 
	 */
	private boolean deleteAllRecords() throws Exception {
		boolean retVal = false;
		try {
			String sql = "";
			sql = " DELETE  FROM M_MovementLine " + " WHERE M_Movement_ID in " + "(" + M_Movement_ID + ")";
			System.out.println("sql::" + sql);
			DB.executeUpdate(sql, null);
			sql = " DELETE  FROM M_Movement" + " WHERE M_Movement_ID in " + "(" + M_Movement_ID + ")";
			System.out.println("sql::" + sql);
			DB.executeUpdate(sql, null);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return retVal;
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

	private int getAttributeSetInstanceID_PP(int produced_product_id, int M_Locator_ID, int M_AttributeSetInstance_ID_P,
			Timestamp DateTrx) {

		int M_AttributeSetInstance_ID = 0;
		// Get product for the attribute set
		int M_AttributeSet_ID = 0;
		MProduct bproduct = new MProduct(Env.getCtx(), produced_product_id, get_TrxName());

		// ==================================================
		MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
				M_AttributeSetInstance_ID_P, trxName);
		int count = 0;
		// flock number of 000
		String flock = "";
		String age = "";

		if (mAttributeSetInstance.getDescription() != null && !mAttributeSetInstance.getDescription().isEmpty()) {
			StringTokenizer st = new StringTokenizer(mAttributeSetInstance.getDescription(), "_");

			while (st.hasMoreTokens()) {
				if (count == 0) {
					flock = st.nextToken();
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
		String desc = flock + "_" + age;
		// ------------------

		MAttributeSet mAttributeSet = bproduct.getAttributeSet();

		if (mAttributeSet.isGuaranteeDate()) {

			if (bproduct.getM_Product_Category().getM_Product_Category_Parent().getName().equals("Egg")) {

				// desc=desc+"_"+bproduct.getValue().charAt(6);
			}
			desc = desc + "_" + DateTrx.toString().substring(0, 11);

			MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0, null);
			mAttributeSetInstance1.setDescription(desc);
			mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
			mAttributeSetInstance1.save();
			M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();

		} /*
			 * else { MAttribute[] attributes=null; if(mAttributeSet !=null &&
			 * mAttributeSet.isMandatoryAlways() && mAttributeSet.isInstanceAttribute()) {
			 * M_AttributeSet_ID=mAttributeSet.getM_AttributeSet_ID(); if(M_AttributeSet_ID
			 * !=0) { if(mAttributeInstance !=null) { //MAttribute[]
			 * attributes=mAttributeSet1.getMAttributes(true);
			 * attributes=mAttributeSet.getMAttributes(true); } } }
			 * 
			 * System.out.println("-----mAttributeSet1::"+mAttributeSet+
			 * "--mAttributeSet1.isMandatoryAlways()::"+mAttributeSet.isMandatoryAlways()+
			 * "mAttributeSet1.isInstanceAttribute()::"+mAttributeSet.isInstanceAttribute()+
			 * "M_AttributeSet_ID::"+M_AttributeSet_ID+"attributes::"+attributes);
			 * 
			 * Vector v=null; //here the new M_AttributeSetInstance_ID is seted as
			 * M_AttributeSetInstance copied from its product M_AttributeSetInstance
			 * v=asiList(M_AttributeSet_ID,0); System.out.println("v:::"+v); //String
			 * desc2=(String)v.get(0); //System.out.println("desc:::"+desc2); //ArrayList
			 * vList=(ArrayList)v.get(1); desc=desc+"_"+(String)v.get(0); //
			 * M_AttributeSetInstance_ID=Integer.parseInt(""+attributesetInstanceFromId);
			 * MAttributeSetInstance mAttributeSetInstance1=new
			 * MAttributeSetInstance(Env.getCtx(),0,null);
			 * mAttributeSetInstance1.setDescription(desc);
			 * mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
			 * mAttributeSetInstance1.save();
			 * M_AttributeSetInstance_ID=mAttributeSetInstance1.getM_AttributeSetInstance_ID
			 * ();
			 * 
			 * }
			 */
		return M_AttributeSetInstance_ID;

	}

	private KeyNamePair[] getTypeOfEgg(String orgId) {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		KeyNamePair[] retValue = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add(new KeyNamePair(-1, "--Select--"));
		if (M_Locator_ID > 1) {

			String sql = "select distinct type " + "from " + "(select    "
					+ "split_part(name,' ',1) || ' ' || split_part(name,' ',2) || ' ' || split_part(name,' ',3) as type "
					+ "from m_product  " + "where m_product_category_ID in  " + "	( select m_product_category_ID  "
					+ "	from m_product_category " + "	where m_product_category_parent_id =1000059 " + "	) "
					+ " and m_product_ID in " + " ( SELECT" + " distinct s.M_Product_ID FROM M_StorageOnhand s"
					+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
					+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
					+
					// get filter by product category Egg
					" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000059) "
					+ // Egg
						// get data by organization and location
					" WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID + " "
					+ " AND s.AD_Client_ID=" + AD_Client_ID + "  and s.M_AttributeSetInstance_ID>0 "
					+ " group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description" +
					// quantity can not be zero
					" having sum(coalesce( s.qtyonhand ,0)) > 0 )" +

					"order by type " + ") main " + "order by type";// 17 June 09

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
		}
		retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);

		return retValue;
	} // getWareHouses

}
