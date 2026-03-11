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
 * Susmita
 */

package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
//import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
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
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
import org.sysnova.model.X_T_Requisition;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.TimeUtil;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.sysnova.model.CBFSendSMS;
import org.sysnova.webui.factory.ContractFarmReceive;
import org.sysnova.webui.factory.MaterialReceiveWithTransitWH;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WContractFarmReceive extends ContractFarmReceive
		implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Optional Transaction */
	private String m_trxName = null;

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WContractFarmReceive.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList numberBox = new ArrayList();
	private ArrayList LeftQtyBox = new ArrayList();
	private ArrayList DocNoBox = new ArrayList();
	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	ArrayList attributeset = new ArrayList();
	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private Label orgField = new Label();
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;
	/** Other parameters */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName = "CBFProductReceive"; // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	private ArrayList<WPAttributeEditor1> m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute = null;
	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	private int productCategory_ID = 0;
	private int locatorTo_ID = 0;

	/** Line Counter */
	private int m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList m_locatorList = new ArrayList();

	/** List of Mov Qty quantities */
	private ArrayList<Textbox> m_MovQtyList = new ArrayList<Textbox>();
	private String info = "";

	private Listbox wareHouseField = new Listbox();

	ArrayList productList = new ArrayList();
	ArrayList m_attributesetInstanceFromList = new ArrayList();

	// Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	// String versionNo="v 2.0 2010/06/16"; //16 Jun 10 05.30 PM
	String versionNo = "v 2.1 2010/12/23"; // 23 Dec 10 05.25 PM
	int M_Movement_ID = 0; // 01 Sep 09
	// private Listbox locatorField1 = new Listbox();//08 Nov 09
	private Label moveWarehouseLabel = new Label();
	private Listbox moveWarehouseField = new Listbox();

	Grid summaryLayout = GridFactory.newGridLayout();
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow = null;
	private HashMap summaryMap = new HashMap();
	int orgID = 0; // 11 Aug 09

	private Listbox productField = new Listbox();//
	private ArrayList productField_ID_List = new ArrayList();
	Label productLabel = new Label("Product:");
	int old_productCategory_ID = 0;
	private Textbox description = new Textbox();
	DecimalFormat df = new DecimalFormat();
	int AD_User_ID = 0;
	int m_locatorTo_ID = 0;
	private Listbox locatorField = new Listbox();
	int ad_warehouseFrom_id = 0;
	// --Ayesha
	Timestamp MoveDate = null;

	private MAttachment m_attachment = null;
	// Button attachmentBtn=null;

	private Button bFile = new Button();
	private Label BatchLabel = new Label("Batch");
	private Listbox BatchField = new Listbox();
	int M_Batch_ID = 0;
	private Label bpartnerLabel = new Label("Farmer");
	private WSearchEditor bpartnerSearch = null;
	int m_C_BPartner_ID = 0;

	Timestamp selecteddate = null;
	/////////////////////////////////////////////////////////////
	//for sms @06jul2024
	BigDecimal IRDOCqty = Env.ZERO;
	BigDecimal Starterqty = Env.ZERO;
	BigDecimal Growerqty = Env.ZERO;
	BigDecimal Finisherqty = Env.ZERO;
	BigDecimal DisinfectantQty = Env.ZERO;
	String Disinfectant_pcode = "50006" ;
	//
	HashMap productCodeList = new HashMap();
	//
	/////////////////////////////////////////////////////////////


	public WContractFarmReceive() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			// Top Selection Panel
			// 17 June 09
			int StatusID = getStatusID();
			System.out.println("StatusID::" + StatusID);
			/*
			 * if(StatusID==0) { String sms="Don't Login with * Organization";
			 * FDialog.warn(m_WindowNo,sms, "Error"); return ;
			 * 
			 * }
			 */
			// else{
			createSelectionPanel();
			createMainPanel();
			// }

			// Center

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

		if (m_attributesetInstanceFromList != null) {
			m_attributesetInstanceFromList.clear();
		}
	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		// dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		/*
		 * MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 3660,
		 * DisplayType.TableDir); orgField = new WTableDirEditor ("AD_Org_ID", false,
		 * false, true, orgL); orgField.addValueChangeListener(this);
		 */

		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		// MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660,
		// DisplayType.TableDir);
		// orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false,
		// true);
		// orgField.addValueChangeListener(this);

		// AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int status_id = 0;

		/*
		 * for (int i = 0; i < orgLookup.getSize(); i++) { Object obj =
		 * orgLookup.getElementAt(i); if (obj instanceof KeyNamePair) {
		 * 
		 * KeyNamePair lookupKNPair = (KeyNamePair) obj; int y=lookupKNPair.getKey();
		 * if(orgLookup.getSize()==2 && y!=-1) { AD_Org_ID=lookupKNPair.getKey(); } } }
		 */

		// if(AD_Org_ID!=0)
		if (AD_Org_ID != 0) {

			status_id = 1;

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
		orgLabel.setValue("Organization"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		// locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		// dateLabel.setText(Msg.getMsg(Env.getCtx(), "Movement Date"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Receive Date"));
		wareHouseLabel.setValue("Warehouse");
		locatorLabel.setValue("Location");
		Caption caption = new Caption("Location Selection"); // 01 Aug 09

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
		MOrg Org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		// orgField.set
		orgField.setValue(Org.getName());
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField, 1);
		orgLabel.setStyle("font-weight:bold;");

		// row1 = rows.newRow();

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");

		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 1);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		// row1.appendChild(wareHouseLabel);
		// row1.appendChild(wareHouseField);
		wareHouseLabel.setStyle("font-weight:bold;");
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		// locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
			
			if(m_locatorTo_ID <= 0  && locatorKeyNamePair != null && locatorKeyNamePair.length == 2) {
				m_locatorTo_ID = locatorKeyNamePair[i].getKey();
				locatorField.setSelectedIndex(i);
			}
		}

		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 1);
		locatorLabel.setStyle("font-weight:bold;");
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		bpartnerLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 1);

		BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel, 1);
		row1.appendCellChild(BatchField, 2);
		BatchField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		// Date
		row1.appendCellChild(dateLabel, 1);
		dateLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(dateField.getComponent(), 1);
		dateField.addValueChangeListener(this); // --Ayesha

		/*
		 * attachmentBtn = new Button("Attachment");
		 * attachmentBtn.setTooltiptext("Press For Attachment.");
		 * attachmentBtn.addEventListener(Events.ON_CLICK, this);
		 * attachmentBtn.setImage(ThemeManager.getThemeResource(
		 * "images/Attachment24.png")); attachmentBtn.
		 * setStyle("height: 10px; width:150px;font-size:12px;font-weight:bold;color:#380000"
		 * ); row1.appendCellChild(attachmentBtn,2);
		 */

		// bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setLabel("Select File to Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold;");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 2);

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		// parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();

		row1 = rows.newRow();
		Label Desc = new Label();
		Desc.setValue("Description*");
		Desc.setStyle("");
		row1.appendCellChild(Desc, 1);
		description.setMultiline(true);
		row1.appendCellChild(description, 7);
		Desc.setStyle("font-weight:bold;color:blue;");
		description.setStyle("width:950px;height:100%;left:0%");
		parameterLayout2.setVisible(true);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		/*---Ayesha
		String ext="";
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_User_Name");
		if(AD_Role_Name !=null && AD_Role_Name.equals("AdminKFG"))
		{
		
		}
		else
		{
			ext=" AND Value not like '%Transit%' ";
		}
		 */
		// end
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " 
					+ "WHERE  isActive='Y' AND M_Warehouse_ID="
					+ wareHouseId
					+" AND value like '%FarmerStore%'"
					+ " AND isintransit='N' "
				// +ext+
					+ " ORDER BY Value"; // 17 June 09

		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);

	} // getWareHouses

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		/*
		 * String sql = "" +"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
		 * "WHERE  AD_Org_ID="+AD_Org_ID
		 * +" AND value not like '%Godown%' AND isActive='Y' " // 13 June 10
		 * +" ORDER BY Value";//17 June 09
		 * 
		 * //System.out.println("sql"+sql); return
		 * DB.getKeyNamePairs(MRole.getDefault().addAccessSQL( sql, "M_Warehouse",
		 * MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
		 */

		String sql = "" + "SELECT w.M_Warehouse_ID,w.name  FROM  M_Warehouse  w";

		sql = sql + " WHERE  w.AD_Org_ID=" + AD_Org_ID + " AND isintransit='N'  AND w.isActive='Y'" // 13 June 10 //AND
																									// w.value not like
																									// '%Godown%'
				+ " ORDER BY w.Value";// 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);

	}

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	// getWareHouses

	private KeyNamePair[] getWareHouseTo(String orgId) {
		int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + " SELECT " + " m_warehouse_id,c.value" + " FROM " + " m_warehouse c "
				+ " WHERE c.m_warehouse_id != " + M_Warehouse_ID + " and c.name like '%Depot%' and c.isActive='Y'"
				+ " AND AD_Client_ID=" + AD_Client_ID + " order by c.value";
		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		// log.config(": " + m_product);
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_attributesetInstanceFromList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		// attributeset.clear();
		// m_attributesetInsFromList.clear();
		// m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();
		LeftQtyBox.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Waiting Products"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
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

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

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
		if (LeftQtyBox != null) {
			LeftQtyBox.clear();
		}

		// ----Ayesha get GStore Locator
		productList.clear();
		//int GStoreLoc_id = getGStoreLoc(ad_warehouseFrom_id);
		//productList = this.getProductListWithOutAttribute(GStoreLoc_id);
		productList=this.getProductListWithOutAttribute(m_locatorTo_ID);
		// productList=this.getProductListWithOutAttribute(m_locatorfrom_id);
		// ===end
		
		DocNoBox.clear();

		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();

			Label t = new Label("Sl");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Select");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Product Category");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			// t=new Label("Product Name");
			t = new Label("Product");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 3);

			t = new Label("Product UOM");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("AttributeSetInstance");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			t = new Label("AttributeSetInstanceTo");
			t.setStyle("font-weight:bold");
			// productColRow.appendCellChild(t,2);

			t = new Label("Available Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			/*
			 * t=new Label("Movement Quantity"); t.setStyle("font-weight:bold");
			 * productColRow.appendChild(t);
			 * 
			 * //productColRow.appendChild(t);
			 * 
			 * 
			 * t=new Label("Left Quantity"); t.setStyle("font-weight:bold");
			 * productColRow.appendChild(t);
			 */

			/*
			 * t=new Label("Received DocNo" ); t.setStyle("font-weight:bold");
			 * productColRow.appendChild(t);
			 */

			t = new Label("From Location");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 3);

			t = new Label("Sent Document No");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			t = new Label("Requisition No");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			t = new Label("Movement Date");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:250px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addProductLine(productLine);

			}

			/*
			 * summaryRow =summaryRows.newRow(); Label a=new
			 * Label("GrandTotal:"+total_AvlQty); a.setStyle("color:green;font-size:10pt");
			 * summaryRow.appendChild(a); if(summaryMap !=null && summaryMap.size()>0) {
			 * summaryRow=summaryRows.newRow(); t=new Label("Total");
			 * t.setStyle("font-weight:bold"); summaryRow.appendChild(t);
			 * 
			 * Set entries = summaryMap.entrySet(); Iterator it = entries.iterator(); while
			 * (it.hasNext()) { Map.Entry entry = (Map.Entry) it.next(); Vector v1=new
			 * Vector(); v1=(Vector)entry.getValue(); String prodVal=(String)v1.get(0);
			 * BigDecimal qty1=(BigDecimal)v1.get(1); summaryRow=summaryRows.newRow(); t=new
			 * Label(prodVal+"="+qty1+""); t.setStyle("color:blue;font-size:10pt");
			 * summaryRow.appendChild(t); } } productListPanel.appendChild(summaryLayout);
			 */

		}
	} // addBOMLines

	private int getGStoreLoc(int ad_warehouseFrom_id) {
		int loc_id = 0;
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE isActive='Y' AND M_Warehouse_ID="
				+ ad_warehouseFrom_id
				// +" AND value like '%-RawMaterials%'"
				+ " and value like '%GStore%' " + " ORDER BY Value"; // 17 June 09

		System.out.println("sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			 pstmt = DB.prepareStatement(sql.toString(), null);
			 rs = pstmt.executeQuery();
			while (rs.next()) {
				loc_id = rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return loc_id;
	} // getWareHouses

	public ArrayList getProductListWithOutAttribute(int StoreLoc_id) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		// MoveDate=null;
		sql = new StringBuffer("");
		/*
		 * sql.append( "SELECT"+ " s.M_Product_ID,p.Value,p.Name,"+ //1,2,3
		 * " s.M_Locator_ID, "+// 4
		 * " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable"
		 * + //5 19 Nov 09 " FROM M_Storage s"+
		 * " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
		 * " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		 * "join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)"
		 * + " WHERE " + "s.AD_Org_ID="+AD_Org_ID+" AND l.m_warehouse_id="+
		 * M_Warehouse_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
		 * " and cc.m_product_category_id in (  select m_product_category_id "+
		 * "from m_product_category where m_product_category_parent_id in " +
		 * "( select m_product_category_id from m_product_category  where  name like 'Ice cream FG BOX'  ) )"
		 * + " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
		 * " HAVING sum (s.QtyOnHand-s.QtyReserved) > 0" + " order by p.Value" + "");
		 */
		sql.append("" + " select Distinct p.m_product_id,p.Value,p.Name,mvl.movementqty,wh.name as from_loc"
				+ " ,loc1.value as to_loc,mv.documentno as doc_no,mv1.documentno as linked_doc"
				+ " ,mv.m_movement_id,cast(mv.movementdate as date) as movementdate" + " ,mvl.m_movementline_id, "
				+ " DENSE_RANK() OVER (ORDER BY mv.m_movement_id, mvl.m_movementline_id) AS RowNum, mvl.m_attributesetinstance_id , mv.T_requisition_ID "
				+ " from m_movementline as mvl" + " join m_movement as mv on (mv.m_movement_id = mvl.m_movement_id)"
				+ " join m_product as p on (p.m_product_id = mvl.m_product_id)"
				+ " join m_movement as mv1 on (mv1.documentno = mv.poreference)"
				+ " join m_movementline as mvl1 on (mvl1.m_movement_id = mv1.m_movement_id)"
				+ " join m_locator as loc on (loc.m_locator_id = mvl1.m_locator_id)"
				+ " join m_locator as loc1 on (loc1.m_locator_id = mvl.m_locatorto_id)"
				+ " join m_warehouse as wh on (wh.m_warehouse_id = loc.m_warehouse_id)" + " where mvl.m_locatorto_id = "
				+ StoreLoc_id + " and mv.docstatus = 'DR'" +
				// " order by mvl.m_movementline_id "+
				" and  mv.M_Batch_ID = " + M_Batch_ID + " order by mv.m_movement_id,mvl.m_movementline_id " + "");
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getBigDecimal(4)); // 3-Qty available //================line2[available qty]
				line.add(rs.getString(5)); // from location
				line.add(rs.getString(7)); // doc_no
				line.add(rs.getString(8)); // linked_doc
				line.add(rs.getInt(9)); // m_movement_id
				line.add(rs.getDate(10));
				line.add(rs.getInt(12));
				line.add(rs.getInt(13));
				// if(MoveDate==null) {
				// MoveDate= rs.getTimestamp(10);
				// }
				line.add(rs.getInt(11));
				line.add(rs.getInt(14));// ===requisition_ID 11
				line.add(rs.getTimestamp(10));// date 12
				data.add(line);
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
		// String availableQty="";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		BigDecimal availableQty = (BigDecimal) productLine.get(2);

		String DocNo = (String) productLine.get(4);
		String FromLoc = (String) productLine.get(3);
		String RcvedDocNo = (String) productLine.get(5);
		Date MvDate = (Date) productLine.get(7);
		Integer row = (Integer) productLine.get(8);
		int m_attributesetinstance_id = Integer.valueOf(productLine.get(9) + "").intValue();
		MAttributeSetInstance attributesetinstance = new MAttributeSetInstance(Env.getCtx(), m_attributesetinstance_id,
				null);

		String reqDoc = "";
		int M_requisition_ID = Integer.valueOf(productLine.get(11) + "").intValue();
		if (M_requisition_ID > 0) {
			X_T_Requisition req = new X_T_Requisition(Env.getCtx(), M_requisition_ID, null);
			reqDoc = req.getDocumentNo();
		}
		if (product == null)
			return;

		addDisplay(product, availableQty, DocNo, FromLoc, RcvedDocNo, MvDate, row,
				attributesetinstance.getDescription(), m_attributesetinstance_id, reqDoc);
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

	WNumberEditor leftQty = null;

	private void addDisplay(MProduct product, BigDecimal availableQty, String DocNo, String FromLoc, String RcvedDocNo,
			Date MvDate, Integer row, String attributesetinstance, int m_attributesetinstance_id, String reqDoc) {
		productRow = productRows.newRow();
		// select

		Label labelrow = new Label(row.toString());
		productRow.appendCellChild(labelrow, 1);

		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		Label lcat = new Label(product.getM_Product_Category().getName());
		productRow.appendCellChild(lcat, 2);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getName();
		m_productList.add(new Integer(M_Product_ID));

		// add product Name

		Label label = new Label(product.getValue() + "-" + product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 3);

		Label luom = new Label(product.getUOMSymbol());
		productRow.appendCellChild(luom, 1);

		Label lattribute = new Label(attributesetinstance);
		productRow.appendCellChild(lattribute, 2);
		m_attributesetInstanceFromList.add(m_attributesetinstance_id);

		/*
		 * // add attrib to MAttributeSet mAttributeSet=product.getAttributeSet();
		 * //VPAttribute1 productAttribute=null; if(mAttributeSet !=null) {
		 * mAttributeInstance=new MAttributeInstance(ctx,0,null);
		 * mAttributeInstance.setM_AttributeSetInstance_ID(product.
		 * getM_AttributeSetInstance_ID()); }
		 * 
		 * // MAttributeSet mAttributeSet=product.getAttributeSet(); WPAttributeEditor1
		 * productAttribute=null; int M_AttributeSet_ID=0; //Get product for the
		 * attribute set MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		 * MAttributeSet mAttributeSet1=bproduct.getAttributeSet(); int
		 * M_ProductBOM_ID=0;
		 * 
		 * if(bproduct.getM_Product_Category().getM_Product_Category_Parent_ID() >0) {
		 * if(bproduct.getM_Product_Category().getM_Product_Category_Parent().getName().
		 * equals("Bird")) { if(mAttributeSet1 !=null &&
		 * mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute()) {
		 * M_AttributeSet_ID=mAttributeSet1.getM_AttributeSet_ID(); if(M_AttributeSet_ID
		 * !=0) { if(mAttributeInstance !=null) {
		 * M_AttributeSetInstance_ID=mAttributeInstance.getM_AttributeSetInstance_ID();
		 * boolean mandatory=mAttributeSet1.isMandatory();
		 * mAttributeSet1.getMAttributes(true); boolean isReadOnly=false; boolean
		 * isUpdateable=true; MPAttributeLookup lookup=null; lookup=new
		 * MPAttributeLookup(ctx,m_WindowNo);
		 * 
		 * m_WindowNo=2; int tabNo=0; int ad_Window_ID=8418; int ad_Tab_ID=0;
		 * GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo,
		 * tabNo,ad_Window_ID,ad_Tab_ID, true); GridField gf=new GridField(vo); //
		 * productAttribute=new
		 * WPAttributeEditor1(m_mTab,gf,M_Product_ID,M_ProductBOM_ID,
		 * M_AttributeSetInstance_ID); productAttribute=new
		 * WPAttributeEditor1(m_mTab,gf,M_Product_ID,M_ProductBOM_ID,0);
		 * 
		 * //my codee 7 aug int x=0; //28 aug opennnn productAttribute.setValue(x);
		 * 
		 * } } } else { MPAttributeLookup lookup=null; lookup=new
		 * MPAttributeLookup(ctx,m_WindowNo); int x=0; GridFieldVO vo = new GridFieldVO
		 * (ctx, m_WindowNo, 0, 0, 0, false); GridField gf=new GridField(vo);;
		 * productAttribute=new WPAttributeEditor1(m_mTab,gf,0,0,0);
		 * 
		 * productAttribute.setValue(x);
		 * 
		 * } } } m_attributesetInsList.add(productAttribute); if(mAttributeSet1 !=null
		 * && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute()
		 * && M_AttributeSet_ID !=0) {
		 * productRow.appendCellChild(productAttribute.getComponent(),2); } else {
		 * productRow.appendCellChild(new Label(""),2); } //--end
		 * 
		 * 
		 */
		availableQty.setScale(3, BigDecimal.ROUND_DOWN);
		df.setMaximumFractionDigits(3);
		df.setMinimumFractionDigits(2);
		df.setGroupingUsed(false);
		String available_qty = df.format(availableQty);
		System.out.println(available_qty);
		Label labelAvailableQty = new Label(available_qty);
		productRow.appendCellChild(labelAvailableQty, 1);
		m_AvlQtyList.add(available_qty);

		/*
		 * WNumberEditor movQty = new WNumberEditor("productAmt", false, false, true,
		 * DisplayType.Quantity, ""); movQty.setReadWrite(false);
		 * productRow.appendChild(movQty.getComponent());
		 * movQty.addValueChangeListener(this); numberBox.add(movQty);
		 * 
		 * //left qty leftQty = new WNumberEditor("leftproductAmt", false, false, true,
		 * DisplayType.Quantity, ""); leftQty.setReadWrite(false);
		 * productRow.appendChild(leftQty.getComponent()); LeftQtyBox.add(leftQty);
		 */

		// numberBox.add(leftQty);

		// add doc_no
		// Label Doclabel = new Label(DocNo);
		// productRow.appendChild(Doclabel);
		DocNoBox.add(DocNo);

		// add fromlocation
		Label FromLoclabel = new Label(FromLoc);
		productRow.appendCellChild(FromLoclabel, 3);

		// rcved Doc NO
		Label RcvedDoclabel = new Label(RcvedDocNo);
		productRow.appendCellChild(RcvedDoclabel, 2);

		// requisition Doc NO
		Label requisitionDoclabel = new Label(reqDoc);
		productRow.appendCellChild(requisitionDoclabel, 2);
		// =========

		Label MvDatelabel = new Label(MvDate.toString());
		productRow.appendCellChild(MvDatelabel, 2);

		/*
		 * if(availableQty.signum()!=1) { cb.setEnabled(false);
		 * movQty.setReadWrite(false); }
		 */

		/*
		 * else {
		 * 
		 * //14 Oct 09 Vector v=new Vector(); BigDecimal sumQty=Env.ZERO; BigDecimal
		 * qty2=availableQty; if(summaryMap.containsKey(""+M_Product_ID)) {
		 * v=(Vector)summaryMap.get(""+M_Product_ID); BigDecimal qty1=Env.ZERO;
		 * qty1=(BigDecimal)v.get(1); sumQty=qty1.add(qty2); v.set(1,sumQty); } else {
		 * sumQty=qty2; v.add(0, product.getValue()); v.add(1,sumQty);
		 * summaryMap.put(""+M_Product_ID, v); }
		 * 
		 * }
		 */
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
		else if (source == wareHouseField) {

			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			locatorField.removeAllItems();
			m_locatorTo_ID  = 0;
			dispose();
			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				ad_warehouseFrom_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();

				if (ad_warehouseFrom_id > 0) {
					KeyNamePair[] keyNamePair = getLocators("" + ad_warehouseFrom_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
						
						if( keyNamePair != null && keyNamePair.length == 2) {
							m_locatorTo_ID = keyNamePair[i].getKey();
							locatorField.setSelectedIndex(i);
						}
					}

					// ------------Ayesha
					if ((orgFieldValue != null && orgFieldValue.toString().length() > 0))// && m_locatorfrom_id>0)
					{
						// createMainPanel();
						// enableOK();
					}
					// end
				}
			}
		} else if (source == BatchField) {
			ListItem listitemBatch = BatchField.getSelectedItem();
			KeyNamePair BatchFieldKeyNamePair = null;
			Object BatchFieldvalue = null;

			if (listitemBatch != null) {
				BatchFieldKeyNamePair = (KeyNamePair) listitemBatch.getValue();
				BatchFieldvalue = BatchFieldKeyNamePair.getKey();
				M_Batch_ID = Integer.valueOf(BatchFieldvalue + "").intValue();

			}
			// if(M_Batch_ID>0) {
			createMainPanel();
			enableOK();
			// }

		} else if (source == locatorField) {
			ListItem listitemLocator = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue = null;
			// locatorField.removeAllItems();
			// dispose();
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				m_locatorTo_ID = Integer.valueOf(locatorFieldvalue + "").intValue();

			}
			
			createMainPanel();
			enableOK();
			
			// createMainPanel();
			// enableOK();

			/*
			 * if((orgFieldValue != null && orgFieldValue.toString().length() > 0) &&
			 * m_locatorfrom_id>0) { createMainPanel(); enableOK(); }
			 */
		}
		/*
		 * else if (source == attachmentBtn) {
		 * 
		 * int AD_Table_ID=323; int AD_Attachment_ID=0; WAttachment attch = new
		 * WAttachment(m_WindowNo,AD_Attachment_ID ,AD_Table_ID , 0,null);
		 * 
		 * attch.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new
		 * EventListener<Event>() {
		 * 
		 * @Override public void onEvent(Event event) throws Exception {
		 * System.out.println("testM_MOveAttachement:  "+attch.getAttachment() );
		 * m_attachment = attch.getAttachment();
		 * 
		 * 
		 * } });
		 * 
		 * 
		 * }
		 */
		else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());

		}

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (productList.size() != 0)
				move_isCheck();
			else {
				FDialog.error(m_WindowNo, form, "Error", "No record has been found.");
			}
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			System.out.println(
					"AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");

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
	private void move_isCheck() {
		try {
			// Muntasim 23 May 09
			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;// 29 July 09
				return;
			}
			// --Ayesha
			ListItem listitemLocator = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue = null;

			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				m_locatorTo_ID = Integer.valueOf(locatorFieldvalue + "").intValue();

			}
			if (m_locatorTo_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Locator for movement");
				return;
			}
			// end
			// ====date required
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			if (DateTrx == null) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Recieve date");
				return;
			}

			String des = description.getValue();
			if (des == null) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Fill description");
				isEntered = false;// 29 July 09
				return;
			}
			if (des.isEmpty()) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Fill description");
				isEntered = false;// 29 July 09
				return;
			}
			// ==================
			
			
			/*
			 * batch close checking @08Jan2024@
			 */
			if (M_Batch_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", " Batch not found");
				isEntered = false;// 29 July 09
				return;
			}else {
				X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, null);
				
				if(batch.isClosed()) {
					FDialog.error(m_WindowNo, form, "FillMandatory", " Batch already closed.");
					isEntered = false;// 29 July 09
					return;
				}					
			}				
			//end

			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalMovementQty = Env.ZERO;
			String productName = "";
			MProduct product1 = null;
			String givenMovementList_msg = "<b><font size=1>Confirm Movement Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Product Category</font></td>"
					+ "<td BGCOLOR='#C0C0C0' ><font size=1>Product Name</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Product UOM</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>AttribFrom</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>AttribTo</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Available Quantity</font></td>" +
					// "<td BGCOLOR='#33FFCC'><font size=1>Movement Quantity</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>DocNo</font></td>" + "</tr>";

			// Locator To
			int M_WareHouseTo_ID = 0;
			Object moveWarehouseFieldvalue = null;
			ListItem moveOrgFieldvalueListitem = moveWarehouseField.getSelectedItem();
			KeyNamePair moveOrgKeyNamePair = null;
			if (moveOrgFieldvalueListitem != null) {
				moveOrgKeyNamePair = (KeyNamePair) moveOrgFieldvalueListitem.getValue();
				moveWarehouseFieldvalue = moveOrgKeyNamePair.getKey();
			}
			if (moveWarehouseFieldvalue != null) {
				M_WareHouseTo_ID = Integer.valueOf(moveWarehouseFieldvalue + "").intValue();
			}

			
			HashMap cbfBirdMap =new HashMap(); //12 Oct 09	
			
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					Vector prLine = (Vector) productList.get(i);
					BigDecimal movemntqty = (BigDecimal) prLine.get(2);
					
					int m_movementline_id = (Integer) prLine.get(10);
					MMovementLine MvLine2 = new MMovementLine(Env.getCtx(), m_movementline_id, get_TrxName());
					MMovement mvDoc = new MMovement(Env.getCtx(), MvLine2.getM_Movement_ID(), get_TrxName());
					
					BigDecimal availableQty = getProductList2(MvLine2.getAD_Org_ID(), MvLine2.getM_Locator_ID(),
							MvLine2.getM_Product_ID(), MvLine2.getM_AttributeSetInstance_ID());

					if (availableQty.compareTo(movemntqty) < 0) {
						FDialog.error(m_WindowNo, form,
								"The product quantity is not available." + " Move Doc: "
										+ MvLine2.getM_Movement().getDocumentNo() + " and " + " Product: "
										+ MvLine2.getM_Product().getValue() + "-" + MvLine2.getM_Product().getName());
						isEntered = false;
						return;
					}
					
					MProduct prod = new MProduct(Env.getCtx(), MvLine2.getM_Product_ID(), get_TrxName());
					String pcode =prod.getValue();
					String category ="";
					
					if(prod.getM_Product_Category().getName().equals("Vaccine") || prod.getM_Product_Category().getName().equals("Medicine") 
							|| prod.getM_Product_Category().getName().equals("Chemical") 
							|| prod.getM_Product_Category().getName().equals("Antibiotic") 
							 || prod.getM_Product_Category().getName().equals("Disinfectant"))
					{
						category=prod.getM_Product_Category().getName();
					}
					else{
						if(prod.getM_Product_Category().getM_Product_Category_Parent_ID()>0) {
							category=(prod.getM_Product_Category().getM_Product_Category_Parent()).getName();
						}else {
							category=prod.getM_Product_Category().getName();
						}
					}
					
					if(category.equals("Bird") || category.equals("DOC")) {
						int batchline_ID=0;						
						//batchline_ID= checkbatchline2(  MvLine2.getM_Movement().getM_Batch_ID(),get_TrxName());
						batchline_ID= checkbatchline2(mvDoc.get_ValueAsInt("M_Batch_ID"),get_TrxName()); 
						if(batchline_ID>0) {
							X_M_BatchLine batchLine = new X_M_BatchLine(Env.getCtx(),batchline_ID, get_TrxName());							
							//=============checking diff bird code							
							if(MvLine2.getM_Product_ID() != batchLine.getM_Product_ID()) {															
								FDialog.error(m_WindowNo, form, "Error", "Diff Bird Code exist in BatchLine. "
										+ "Movement Doc: "+MvLine2.getM_Movement().getDocumentNo()+" and "
										+ " Product: "+prod.getValue()+"-"+prod.getName());
								isEntered=false;// 29 July 09
								return;								
							}else {
								if(cbfBirdMap.containsKey(M_Batch_ID)) {
									int p_ID =(Integer)	cbfBirdMap.get(M_Batch_ID);
									if(MvLine2.getM_Product_ID() != p_ID ) {															
										FDialog.error(m_WindowNo, form, "Error", "Diff Bird Code exist in BatchLine. "
												+ "Movement Doc: "+MvLine2.getM_Movement().getDocumentNo()+" and "
												+ " Product: "+prod.getValue()+"-"+prod.getName());
										isEntered=false;// 29 July 09
										return;								
									}
								}else {
									cbfBirdMap.put(M_Batch_ID,MvLine2.getM_Product_ID());
								}
							}							
							//==================================
						}
						//==================================						
						boolean isexist = checkMoveline(M_Batch_ID,MvLine2.getM_Product_ID(),null);
						if(isexist ) {															
							FDialog.error(m_WindowNo, form, "Error", "Diff Bird Code exist for Batch in Movement Doc. "
									+ " Product: "+prod.getValue()+"-"+prod.getName());
							isEntered=false;// 29 July 09
							return;								
						}
						
						
					}
					
					//========== 12 Nov 2023 date checking allow two days from move date
					MMovement mMovement = new MMovement(Env.getCtx(), mvDoc.get_ValueAsInt("Ref_M_Movement_ID"), null);
					Timestamp movedate = mMovement.getMovementDate();
					 movedate = Util.removeTime(movedate);
					 
					 DateTrx = Util.removeTime(DateTrx);
					 
					 Calendar calendar = Calendar.getInstance();
					 Date date=new Date((movedate).getTime());  
					 System.out.println(date); 
					 calendar.setTime(date);
					 calendar.add(Calendar.DAY_OF_YEAR, 1);  // move date + move next day 
					 Date date_after2 = (Date) calendar.getTime();
					 
		             Timestamp ts_date_after2 =new Timestamp(date_after2.getTime()); 
		             ts_date_after2 = Util.removeTime(ts_date_after2);
		             System.out.println("ts_date_after2 "+ts_date_after2); 
		             
		             if(DateTrx.before(movedate) 
		            		 || DateTrx.after(ts_date_after2) ) {
		            	 FDialog.error(m_WindowNo, form, "Error", "Receive Date	isn't correct for Sent Document No: "
									+  mMovement.getDocumentNo());
							isEntered=false; 
							return;	
		             }			             
		             				
					//end
				}
			}

			HashMap moveMap = new HashMap(); // 12 Oct 09
			// validations
			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isAtLeastOneSelected = true;
					int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
					productName = product1.getName();

					
					String m_AvlQty_str = (String) m_AvlQtyList.get(i);
					BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

					TotalQty = Env.ZERO;
					TotalQty = m_AvlQty;

					String DocNo = (String) DocNoBox.get(i);
					Vector prLine = (Vector) productList.get(i);

				
					int m_attributesetInstanceFrom_ID = Integer.valueOf(m_attributesetInstanceFromList.get(i) + "")
							.intValue();
					MAttributeSetInstance attributesetinstancefrom = null;
					if (m_attributesetInstanceFrom_ID > 0) {
						attributesetinstancefrom = new MAttributeSetInstance(Env.getCtx(),
								m_attributesetInstanceFrom_ID, null);
					}

					MAttributeSetInstance attributesetinstanceTo = null;

					Object m_attributesetInsValue = null;
					
					attributesetinstanceTo = attributesetinstancefrom;
					

					Timestamp Date = (Timestamp) prLine.get(12);
					Date = Util.removeTime(Date);// =========Ayesha 20/06/2020

					if (MoveDate != null) {
						if (Date.compareTo(MoveDate) != 0) {
							// dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
							dateField.setValue(null);
							FDialog.error(m_WindowNo, form, "Please Select Document of Same MovementDate");
							isEntered = false;
							return;
						}
					}

					givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
							+ "<td BGCOLOR='#87AFC7' ><font size=-3>" + product1.getM_Product_Category().getName()
							+ "</font></td>" + "<td BGCOLOR='#87AFC7' ><font size=-3>" + productName + "["
							+ product1.getValue() + "]" + "</font></td>" + "<td BGCOLOR='#87AFC7' ><font size=-3>"
							+ product1.getUOMSymbol() + "</font></td>";

					if (attributesetinstancefrom != null) {
						givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#FFFF00' ><font size=-3>"
								+ attributesetinstancefrom.getDescription() + "</font></td>";

					} else {
						givenMovementList_msg = givenMovementList_msg
								+ "<td BGCOLOR='#FFFF00' ><font size=-3></font></td>";
					}

					if (attributesetinstanceTo != null) {
						givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#87AFC7'><font size=-3>"
								+ attributesetinstanceTo.getDescription() + "</font></td>";
					} else {
						givenMovementList_msg = givenMovementList_msg
								+ "<td BGCOLOR='#87AFC7'><font size=-3></font></td>";
					}

					givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#4E9258' ><font size=-3>" + m_AvlQty
							+ "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-3>" + DocNo + "</font></td>"
							+ "</tr>";

					// 12 Oct 09
					Vector v = new Vector();
					BigDecimal sumQty = Env.ZERO;
					BigDecimal qty2 = m_AvlQty;
					if (moveMap.containsKey("" + M_Product_ID1)) {
						v = (Vector) moveMap.get("" + M_Product_ID1);
						BigDecimal qty1 = Env.ZERO;
						qty1 = (BigDecimal) v.get(1);
						sumQty = qty1.add(qty2);
						v.set(1, sumQty);
					} else {
						sumQty = qty2;
						v.add(0, product1.getValue());
						v.add(1, sumQty);
						moveMap.put("" + M_Product_ID1, v);
					}
				}
			}
			// if no row selected
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}

			// 12 Oct 09
			BigDecimal qty3 = Env.ZERO;
			givenMovementList_msg = givenMovementList_msg + "<tr><td colspan=4>";
			Set entries = moveMap.entrySet();
			Iterator it = entries.iterator();
			while (it.hasNext()) {
				Map.Entry entry = (Map.Entry) it.next();
				Vector v1 = new Vector();
				v1 = (Vector) entry.getValue();
				String prodVal = (String) v1.get(0);
				BigDecimal qty1 = (BigDecimal) v1.get(1);
				String str = prodVal + ":" + qty1;

				qty1.setScale(2, BigDecimal.ROUND_DOWN);
				df.setMaximumFractionDigits(3);
				df.setMinimumFractionDigits(1);
				df.setGroupingUsed(false);

				givenMovementList_msg = givenMovementList_msg + "" + "<tr >" + "<td BGCOLOR='#87AFC7'><font size=-2>"
						+ prodVal + "</font></td>" + "<td BGCOLOR='#FFFF00'><font size=-2>" + qty1 + "</font></td>"
						+ "</tr>";
				qty3 = qty3.add(qty1);

			}

			givenMovementList_msg = givenMovementList_msg + "</td></tr>";
			givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td ><font size=-2>GrandTotal:</font></td>"
					+ "<td colspan=3><font size=-1><center>Product:<b>" + qty3 + "</center></b></font></td>" + "</tr>"
					+ "";

			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>";

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							// 12 July 09
							if (!isSave) {
								try {
									cmd_save();
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							} else {
								info = "Record Already Saved.";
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
								// 01 Sep 09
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
			} catch (Exception e) {
				// TODO: handle exception
			}

			/*
			 * boolean ask=FDialog.ask(m_WindowNo, form, givenMovementList_msg); if(ask) {
			 * // 12 July 09 if(!isSave) { cmd_save(); } else {
			 * info="Record Already Saved."; FDialog.info(m_WindowNo, form, info); }
			 * isEntered=false;// 29 July 09 } else { isEntered=false;// 29 July 09 return;
			 * } // try { SessionManager.getAppDesktop().closeActiveWindow(); } catch
			 * (Exception e3) {
			 * System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
			 * } if(isSave) { if(info !=null && !info.equals("")) { //01 Sep 09
			 * FDialog.info(m_WindowNo, form, info); } } else{ if(info !=null &&
			 * !info.equals("")) { FDialog.error(m_WindowNo, form,
			 * "Rollbacked:",info);info=""; } }
			 */
		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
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

		MoveDate = null;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);

				if (selected) {

					String DocNo = (String) DocNoBox.get(i);

					for (int j = 0; j < productList.size(); j++) {

						Vector productLine = (Vector) productList.get(j);
						String RcvDocNo = (String) productLine.get(4);

						if (DocNo.equals(RcvDocNo)) {
							Checkbox cb = (Checkbox) m_selectionList.get(j);
							cb.setSelected(selected);

							if (MoveDate == null) {
								MoveDate = (Timestamp) productLine.get(12);
								MoveDate = Util.removeTime(MoveDate);
							}
							// createMainPanel();
							// enableOK();
						}

					}
				} else {
					String DocNo = (String) DocNoBox.get(i);

					for (int j = 0; j < productList.size(); j++) {

						Vector productLine = (Vector) productList.get(j);
						String RcvDocNo = (String) productLine.get(4);

						if (DocNo.equals(RcvDocNo)) {
							Checkbox cb = (Checkbox) m_selectionList.get(j);
							cb.setSelected(selected);
							// createMainPanel();
							// enableOK();
						}

					}
				}

				// WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
				// movQty.setReadWrite(selected);
				return;
			}
		}

		// ============date
		boolean isAtLeastOneSelected = false;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				isAtLeastOneSelected = true;
			}
		}

		if (isAtLeastOneSelected == false) {
			MoveDate = null;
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
		save_Move();
		// return isSave;
	} // cmd_save

	private void save_Move() throws Exception {

		// get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		// Organization
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
		// int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();

		// Locator To
		int M_WareHouseTo_ID = 0;
		Object moveWarehouseFieldvalue = null;
		ListItem moveWarehouseFieldvalueListitem = moveWarehouseField.getSelectedItem();
		KeyNamePair moveOrgKeyNamePair = null;
		if (moveWarehouseFieldvalueListitem != null) {
			moveOrgKeyNamePair = (KeyNamePair) moveWarehouseFieldvalueListitem.getValue();
			moveWarehouseFieldvalue = moveOrgKeyNamePair.getKey();
		}
		if (moveWarehouseFieldvalue != null) {
			M_WareHouseTo_ID = Integer.valueOf(moveWarehouseFieldvalue + "").intValue();
		}

		// --Ayesha
		ListItem listitemLocator = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		Object locatorFieldvalue = null;

		if (listitemLocator != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
			m_locatorTo_ID = Integer.valueOf(locatorFieldvalue + "").intValue();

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
 

		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				Vector prLine = (Vector) productList.get(i);
				BigDecimal availableQty = (BigDecimal) prLine.get(2);
				 
			}

		}

		MMovement mMovement = null;
		boolean isMovementCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalMovementQty = Env.ZERO;
		String productName = "";
		MProduct product1 = null;
		// validations
		boolean is_save = true;
		boolean isAtLeastOneSelected = false;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				isAtLeastOneSelected = true;
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				productName = product1.getName();

				String m_AvlQty_str = (String) m_AvlQtyList.get(i);
				BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

				TotalQty = Env.ZERO;

				if (TotalQty.compareTo(m_AvlQty) == 1) {
					FDialog.error(m_WindowNo, form, "Error", "(movement qty) must be less than avlQty .["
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
		
		//for sms
		IRDOCqty = Env.ZERO;
		Starterqty = Env.ZERO;
		Growerqty = Env.ZERO;
		Finisherqty = Env.ZERO;
		DisinfectantQty = Env.ZERO;
		//end
		
		// start saving
		try {
			trx = Trx.get(Trx.createTrxName(trxName), true);
			System.out.println("WIcecreamMovement.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();
			System.out.println("IsTransaction Active: " + trx.isActive());

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				// for all product lines
				boolean isnext = true;
				X_M_BatchLine batchLine = null;
				
				 productCodeList.clear();
				
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i)) && is_save) {
						
						int M_Product_ID = ((Integer) m_productList.get(i)).intValue();
						String DocNo = (String) DocNoBox.get(i);

						String m_AvlQty_str = (String) m_AvlQtyList.get(i);
						BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

						String descriptn = "";
						descriptn = (String) description.getValue();

						Vector prLine = (Vector) productList.get(i);
						int m_movement_id = (Integer) prLine.get(6);
						int m_movementline_id = (Integer) prLine.get(10);

						if (i + 1 < m_selectionList.size()) {
							Vector prLine2 = (Vector) productList.get(i + 1);
							int next_m_movement_id = (Integer) prLine2.get(6);

							if (m_movement_id != next_m_movement_id) {
								isnext = false;
							}
						} else {
							isnext = false;
						}					

						mMovement = new MMovement(Env.getCtx(), m_movement_id, get_TrxName());

						// ======Added on 2020-05-10 by shusmita
						mMovement.setMovementDate(DateTrx);
						if (!mMovement.save()) {
							is_save = false;
						} else {
							isMovementCreated = true;
						}
						// ===End by shusmita

						// ====batchEntry
						MMovementLine MvLine2 = new MMovementLine(Env.getCtx(), m_movementline_id, get_TrxName());
 						
						
						MProduct prod = new MProduct(Env.getCtx(), MvLine2.getM_Product_ID(), get_TrxName());
						String pcode = prod.getValue();
						String category = "";

						if (prod.getM_Product_Category().getName().equals("Vaccine")
								|| prod.getM_Product_Category().getName().equals("Medicine")
								|| prod.getM_Product_Category().getName().equals("Chemical")
								|| prod.getM_Product_Category().getName().equals("Antibiotic") 
								|| prod.getM_Product_Category().getName().equals("Disinfectant")) {
							category = prod.getM_Product_Category().getName();
						} else {
							if (prod.getM_Product_Category().getM_Product_Category_Parent_ID() > 0) {
								category = (prod.getM_Product_Category().getM_Product_Category_Parent()).getName();
							} else {
								category = prod.getM_Product_Category().getName();
							}
						}

						// ==============Batch line entry
						// ========================new
						if (category.equals("Bird") || category.equals("DOC")) {
							int batchline_ID = 0;

							if (category.equals("DOC")) {
								category = "Bird";
							}

							// batchline_ID= checkbatchline(M_Product_ID, mMovement.getM_Batch_ID());
							batchline_ID = checkbatchline(MvLine2.getM_Product_ID(),
									mMovement.get_ValueAsInt("M_Batch_ID"), get_TrxName());
							// System.out.println("BatchLine: "+ batchline_ID) ;
							if (batchline_ID > 0) {
								batchLine = new X_M_BatchLine(Env.getCtx(), batchline_ID, get_TrxName());
								//=============checking diff bird code							
								if(MvLine2.getM_Product_ID() != batchLine.getM_Product_ID()) {							
									is_save=false;
									info=info+"Diff Bird Code exist in BatchLine. "
											+ "Movement Doc: "+mMovement.getDocumentNo()+" and "
													+ " Product: "+prod.getValue()+"-"+prod.getName();
								}
								//==================================
								
								BigDecimal qty = batchLine.getMovementQty();
								qty = qty.add(MvLine2.getMovementQty());
								batchLine.setMovementQty(qty);

								BigDecimal qty2 = batchLine.getQtyOnHand();
								qty2 = qty2.add(MvLine2.getMovementQty());
								batchLine.setQtyOnHand(qty2);

								/*
								 * if(M_AttributeSetInstanceTo_ID>0) {
								 * batchLine.setM_AttributeSetInstance_ID(M_AttributeSetInstanceTo_ID); }else {
								 */
								batchLine.setM_AttributeSetInstance_ID(MvLine2.getM_AttributeSetInstanceTo_ID());
								// }
								System.out.println("attribute: " + MvLine2.getM_AttributeSetInstanceTo_ID() + "and "
										+ " " + batchLine.getM_AttributeSetInstance_ID());

								if (!batchLine.save()) {
									is_save = false;
									info = info + "batchLine not updated for bird. ";
								}

							} else {
								batchLine = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
								batchLine.setAD_Org_ID(MvLine2.getM_LocatorTo().getAD_Org_ID());
								batchLine.setM_Batch_ID(mMovement.get_ValueAsInt("M_Batch_ID"));
								batchLine.setMoveProductType(category);// "Bird");
								batchLine.setM_Product_ID(MvLine2.getM_Product_ID());
								batchLine.setMovementQty(MvLine2.getMovementQty());
								/*
								 * if(M_AttributeSetInstanceTo_ID>0) {
								 * batchLine.setM_AttributeSetInstance_ID(M_AttributeSetInstanceTo_ID); }else {
								 */
								batchLine.setM_AttributeSetInstance_ID(MvLine2.getM_AttributeSetInstanceTo_ID());
								// }
								batchLine.setMovementDate(DateTrx);
								batchLine.setpcode(pcode);
								batchLine.setM_Locator_ID(m_locatorTo_ID);
								batchLine.setQtyOnHand(MvLine2.getMovementQty());
								batchLine.setM_MovementLine_ID(m_movementline_id);
								
								//==========Market Price
								batchLine.setMarketPrice(Env.ZERO);
								//int activity_ID = prod.getM_Product_Category().getC_Activity_ID();
								int activity_ID = 0;//prod.getM_Product_Category().getC_Activity_ID();
								if(prod.getM_Product_Category_ID() > 0) {
									MProductCategory productCat = new MProductCategory(Env.getCtx(),prod.getM_Product_Category_ID(), get_TrxName() );
									activity_ID	= productCat.get_ValueAsInt("C_Activity_ID");
								}
								
								BigDecimal price = Env.ZERO;
								
								price = getPriceDOC("Regular",mMovement.getAD_Org_ID(),activity_ID,MvLine2.getM_Product_ID() );
								
								if(price.signum()==1) {
					            	batchLine.setMarketPrice(price);						            					           
					            }															
								
								if (!batchLine.save()) {
									is_save = false;
									info = info + "batchLine not saved. ";
								}
							}
							
							//============= update start & end date from receive date  
							X_M_Batch batch = new  X_M_Batch(Env.getCtx(), mMovement.get_ValueAsInt("M_Batch_ID"), get_TrxName());
							batch.setStartDate(DateTrx);
							Timestamp next30date= TimeUtil.addDays(TimeUtil.getDayBorder(DateTrx, null, false), 30);
							batch.setEndDate(next30date);
							
							if (!batch.save()) {
								is_save = false;
								info = info + "batch start date not saved. ";
							}	
							
							//for sms
							IRDOCqty = IRDOCqty.add(MvLine2.getMovementQty());							
							//end

						} else {
							// ==end======================new
							batchLine = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
							batchLine.setAD_Org_ID(MvLine2.getM_LocatorTo().getAD_Org_ID());
							batchLine.setM_Batch_ID(mMovement.get_ValueAsInt("M_Batch_ID"));
							batchLine.setMoveProductType(category);// "Bird");
							batchLine.setM_Product_ID(MvLine2.getM_Product_ID());
							batchLine.setMovementQty(MvLine2.getMovementQty());
							// batchLine.setM_AttributeSetInstance_ID(M_AttributeSetInstanceTo_ID);
							/*
							 * if(M_AttributeSetInstanceTo_ID>0) {
							 * batchLine.setM_AttributeSetInstance_ID(M_AttributeSetInstanceTo_ID); }else {
							 */
							batchLine.setM_AttributeSetInstance_ID(MvLine2.getM_AttributeSetInstanceTo_ID());
							// }
							batchLine.setMovementDate(DateTrx);
							batchLine.setpcode(pcode);
							batchLine.setM_Locator_ID(m_locatorTo_ID);
							batchLine.setQtyOnHand(MvLine2.getMovementQty());
							batchLine.setM_MovementLine_ID(m_movementline_id);
							
							//=============market price =============
							batchLine.setMarketPrice(Env.ZERO);
							if(category.toLowerCase().contains("feed")) {
								
								String pricelist="Feed Sales Price List";
								int M_PriceList_ID  =getPriceList(pricelist,mMovement.getAD_Org_ID());
								
								BigDecimal price = Env.ZERO;
						        MProductPricing m_productPrice = null;
						        if (M_PriceList_ID != 0) {
						            m_productPrice = getProductPricing(M_PriceList_ID, MvLine2.getM_Product_ID(), 0, Env.ONE, DateTrx, true);
						            price = m_productPrice.getPriceStd();
						            if(price.signum()==1) {
						            	batchLine.setMarketPrice(price);
							            					           
						            }
						            
						        }
						        
						        //for sms
						        if(prod.getName().toLowerCase().contains("starter")) {
						        	Starterqty = Starterqty.add(MvLine2.getMovementQty());	
						        }
						        if(prod.getName().toLowerCase().contains("grower")) {
						        	Growerqty = Growerqty.add(MvLine2.getMovementQty());	
						        }
						        if(prod.getName().toLowerCase().contains("finisher")) {
						        	Finisherqty = Finisherqty.add(MvLine2.getMovementQty());	
						        }
						        //end
							}							
							//for sms
							else {
								//if(prod.getValue().equals(Disinfectant_pcode)) {
								//	DisinfectantQty = DisinfectantQty.add(MvLine2.getMovementQty());	
								//}
								//else {
									if(productCodeList.containsKey(pcode)) {
										Vector sData = (Vector) productCodeList.get(pcode);
										BigDecimal sQty = (BigDecimal) sData.get(0);
										sQty = sQty.add(MvLine2.getMovementQty());
										sData.set(0, sQty);
										productCodeList.put(pcode, sData);
										
									}else {
										Vector sData =  new Vector();
										sData.add(MvLine2.getMovementQty());
										sData.add(prod.getC_UOM().getX12DE355());
										productCodeList.put(pcode, sData);
									}
								//}
							}
							//end
							
							/////////////////////////////////////////////
							
							
							if (!batchLine.save()) {
								is_save = false;
								info = info + "batchLine not saved. ";
							}
							if (batchLine.getM_Product_ID() <= 0) {
								is_save = false;
								info = info + "batchLine not saved. M_Product not found ";
							}
						}
						// end

						MMovementLine MvLines[] = mMovement.getLines(true);

						for (MMovementLine MvLine : MvLines) {
							
							MvLine.setDescription(descriptn);
							MvLine.setM_LocatorTo_ID(m_locatorTo_ID);// ----Ayesha selected loc
							
							if (!MvLine.save()) {
								is_save = false;
							} else {
								isMovementCreated = true;
								// info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
							}
							// System.out.println("testChange: "+MvLine.getM_MovementLine_ID());
							// }
						}

						// start processes
						if (mMovement != null && is_save == true && isnext == false) {
							// 01 Sep 09
							if (isMovementCreated && !mMovement.getDocStatus().equals("CO")) {

								/// ====save attachement
								if (m_attachment != null) {
									m_attachment.setRecord_ID(mMovement.getM_Movement_ID());
									if (!m_attachment.save()) {
										is_save = false;
										info = "Error :Attachment Not Saved";
									} else {
										m_attachment = null;
									}
								} else {
									// m_attachment.delete(true);
									// m_attachment = null;
								}
								// end

								System.out.println("run process 1 start");
								String status = mMovement.completeIt();

								if (status == "CO") {
									mMovement.setDocStatus(status);
									if (!mMovement.save()) {
										is_save = false;
										isSave = false;
										info = " Movement Not completed. Reason: " + mMovement.getProcessMsg() + "\n";
									} else {
										System.out.println(
												"run process 1 end\n\n\n\n\n\n======================================");
										isSave = true;
										info = info + "[MovementRef:" + mMovement.getDocumentNo() + "] \n";
									}
								} else {
									isSave = false;
									is_save = false;
									info = " Movement Not completed. Reason: " + mMovement.getProcessMsg() + "\n";
								}

							}
							if (mMovement.getDocStatus().equals("CO")) {
								// info="Error :Movement Not Saved";
								isSave = true;
							} else {
								is_save = false;
								info = " Movement Not completed. Reason: " + mMovement.getProcessMsg() + "\n";
							}
							isnext = true;
							System.out.println("done====: " + mMovement.getDocumentNo());
						}
						System.out.println("WMarketingMaterialReceive.java=====before commite 11");
						// before commit....checking....						
					} // line selected
				} // for all bom lines
				
				//for sms
				if(is_save) {
					//send sms
					CBFSendSMS cbfsms = new CBFSendSMS();
					boolean iscommit = cbfsms.CBFSMS(get_TrxName(),DateTrx,M_Batch_ID, mMovement.getDocumentNo()
							,IRDOCqty,Starterqty,Growerqty,Finisherqty,DisinfectantQty,Env.ZERO							
							,productCodeList);	
					
					if (!iscommit) {
						is_save = false;
						info = " SMS not send.\n";
					}
				}
				//end
				
				// before commit....checking....
				if (is_save == true) {
					trx.commit();
					isSave = true;
					System.out.println("WIcecreamMovement.java=====commited 11");
					
				} else {
					System.out.println("Icecream Product Movement is not saved ");
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						info=info+e1.getMessage();
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";

				}
			} else { // Transaction is not active
				System.out.println("Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {
			System.out.println("Organization Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "
					+ e.getMessage());
			isSave = false;
			System.out.println("Excep" + e.getMessage());
			try {
				trx.rollback();
			} catch (Exception e1) {
				info=info+e1.getMessage();
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			// No Production order created
			info = e.getMessage()+info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		} finally {
			if (trx != null)
				trx.close();
		}

	}

	

	private int checkbatchline(int m_Product_ID, int m_Batch_ID, String trxName) {
		int M_BatchLine_ID = 0;

		String sql = " SELECT M_BatchLine_ID " // M_AttributeSetInstanceTo_ID "
				+ " FROM " + " M_BatchLine b " + " WHERE "// b.isclosed = 'N' "
				// + " AND"
				+ "  M_Batch_ID = " + m_Batch_ID + " AND moveproducttype = 'Bird' and M_Product_ID = " + m_Product_ID;

		System.out.println("getBatch::sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			 pstmt = DB.prepareStatement(sql.toString(), trxName);// get_TrxName());
			// System.out.println("2ndTrx: "+ get_TrxName()+" prod: "+m_Product_ID) ;
			 rs = pstmt.executeQuery();
			while (rs.next()) {
				M_BatchLine_ID = rs.getInt(1);

			}
			
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return M_BatchLine_ID;
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::" + name);
		if (value == null) {
			// AD_Org_ID=0;
		}
		if (name.equals("C_BPartner_ID")) {
			bpartnerSearch.setValue(value);
			if (value != null) {
				m_C_BPartner_ID = ((Integer) value).intValue();
			}

			if (m_C_BPartner_ID > 0) {

				loadBatch();
				return;
			} else {
				// error
			}
		} else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
					KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
					wareHouseField.removeAllItems();
					locatorField.removeAllItems();
					dispose();
					for (int i = 0; i < keyNamePair.length; i++) {
						wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
						// moveWarehouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				} else {
					/// AD_Org_ID=0;
				}
			}
		}
		if (((String) name).equals("productAmt")) {
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					Vector prLine = (Vector) productList.get(i);
					BigDecimal availableQty = (BigDecimal) prLine.get(2);
					WNumberEditor mov_Qty = (WNumberEditor) numberBox.get(i);
					BigDecimal movemntqty = (BigDecimal) mov_Qty.getValue();
					if (movemntqty == null) {
						continue;
					}
					if (movemntqty.compareTo(availableQty) == 1 || movemntqty.compareTo(Env.ZERO) == -1) {
						FDialog.info(m_WindowNo, form, "The product quantity is not available.");
						mov_Qty.setValue(null);
						isEntered = false;
						return;

					}
					BigDecimal LeftQty = availableQty.subtract(movemntqty);
					// leftQty =
					WNumberEditor pp = (WNumberEditor) LeftQtyBox.get(i);
					pp.setValue(LeftQty);
					// LeftQtyBox.set(i, LeftQty);

				}

			}

		}
		if (name.equals("Date")) {
			Timestamp Date = (Timestamp) dateField.getValue();
			Date = Util.removeTime(Date);// =========Ayesha 20/06/2020

			if (MoveDate != null) {
				if (Date.compareTo(MoveDate) < 0) {
					// dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
					dateField.setValue(null);
					FDialog.info(m_WindowNo, form, "Select correct receive Date");
					isEntered = false;
					return;
				}
			}

		}

		/*
		 * KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
		 * wareHouseField.removeAllItems(); //locatorField.removeAllItems(); dispose();
		 * for (int i = 0; i < keyNamePair.length; i++) {
		 * wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]); }
		 */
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
		// log.fine("isLineCreated SQL=" + sql.toString());

		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			 pstmt = DB.prepareStatement(sql.toString(), null);
			 rs = pstmt.executeQuery();
			if (rs.next()) {
				isCreated = true;
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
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
	 * Muntasim 21 Dec 09
	 * 
	 */
	public void clearSelection() {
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

	private ArrayList product_AttributeIns_ID(int m_pro_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1 = "";

		BigDecimal zero = Env.ZERO;
		sql = new StringBuffer("");
		sql.append("SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, "
				+ "coalesce(sum( s.qtyonhand ) ,0)  AS QtyAvailable  "
				+ "FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ "WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID + " AND l.m_warehouse_id=" + loginWarHouse + " and asi.M_AttributeSetInstance_ID!=0"
				+ "  and s.qtyonhand!=0 " + " group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
				+ "order by asi.guaranteedate");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			 pstmt = DB.prepareStatement(sql.toString(), null);
			 rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(3).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));

					System.out.println("order Product----------------------" + line);
					data.add(line);
				}

			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return data;

	}

	private void getLocatorTo(int warehouse_id) {
		String sql = "" + "select m_locator_id from m_locator where isActive='Y' AND m_warehouse_id=" + warehouse_id;
		System.out.println(sql);

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			 pstmt = DB.prepareStatement(sql.toString(), null);
			 rs = pstmt.executeQuery();
			while (rs.next()) {
				locatorTo_ID = rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	/**
	 * Add ProductLine to this. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 * 
	 *               private void addProductLine1 (Vector productLine) { int
	 *               productId=0; //String availableQty=""; KeyNamePair
	 *               pp=(KeyNamePair)productLine.get(1); productId=pp.getKey();
	 *               MProduct product = new MProduct(Env.getCtx(),productId,null);
	 * 
	 *               BigDecimal availableQty=(BigDecimal)productLine.get(2);
	 * 
	 *               String DocNo = (String)productLine.get(4); String FromLoc =
	 *               (String)productLine.get(3); String RcvedDocNo =
	 *               (String)productLine.get(5); Date MvDate =
	 *               (Date)productLine.get(7); Integer row =
	 *               (Integer)productLine.get(8); int m_attributesetinstance_id
	 *               =Integer.valueOf(productLine.get(9)+"").intValue();
	 *               MAttributeSetInstance attributesetinstance= new
	 *               MAttributeSetInstance(Env.getCtx(), m_attributesetinstance_id,
	 *               null);
	 * 
	 * 
	 *               if (product == null) return;
	 * 
	 *               addDisplay
	 *               (product,availableQty,DocNo,FromLoc,RcvedDocNo,MvDate,row,
	 *               attributesetinstance.getDescription()); } // addProductLine
	 */
	/**
	 * Add Line to Display
	 * 
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */

	// WNumberEditor leftQty=null;
	private void addDisplay1(MProduct product, BigDecimal availableQty, String DocNo, String FromLoc, String RcvedDocNo,
			Date MvDate, Integer row, String attributesetinstance, Checkbox cb) {
		productRow = productRows.newRow();
		// select

		Label labelrow = new Label(row.toString());
		productRow.appendCellChild(labelrow, 1);

		// boolean selected = true;
		String title = "";
		// Checkbox cb = new Checkbox();
		// cb.setSelected(false);
		// cb.setEnabled(true);
		// cb.addActionListener(this);
		// m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		Label lcat = new Label(product.getM_Product_Category().getName());
		productRow.appendCellChild(lcat, 2);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getName();
		m_productList.add(new Integer(M_Product_ID));

		// add product Name

		Label label = new Label(product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

		Label luom = new Label(product.getUOMSymbol());
		productRow.appendCellChild(luom, 1);

		Label lattribute = new Label(attributesetinstance);
		productRow.appendCellChild(lattribute, 3);

		// add attrib to
		MAttributeSet mAttributeSet = product.getAttributeSet();
		// VPAttribute1 productAttribute=null;
		if (mAttributeSet != null) {
			mAttributeInstance = new MAttributeInstance(ctx, 0, null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		}

		// MAttributeSet mAttributeSet=product.getAttributeSet();
		WPAttributeEditor1 productAttribute = null;
		int M_AttributeSet_ID = 0;
		// Get product for the attribute set
		MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
		MAttributeSet mAttributeSet1 = bproduct.getAttributeSet();
		int M_ProductBOM_ID = 0;
		if (mAttributeSet1 != null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute()) {
			M_AttributeSet_ID = mAttributeSet1.getM_AttributeSet_ID();
			if (M_AttributeSet_ID != 0) {
				if (mAttributeInstance != null) {
					M_AttributeSetInstance_ID = mAttributeInstance.getM_AttributeSetInstance_ID();
					boolean mandatory = mAttributeSet1.isMandatory();
					mAttributeSet1.getMAttributes(true);
					boolean isReadOnly = false;
					boolean isUpdateable = true;
					MPAttributeLookup lookup = null;
					lookup = new MPAttributeLookup(ctx, m_WindowNo);

					m_WindowNo = 2;
					int tabNo = 0;
					int ad_Window_ID = 8418;
					int ad_Tab_ID = 0;
					GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo, tabNo, ad_Window_ID, ad_Tab_ID, true);
					GridField gf = new GridField(vo);
					productAttribute = new WPAttributeEditor1(m_mTab, gf, M_Product_ID, M_ProductBOM_ID,
							M_AttributeSetInstance_ID);
					// my codee 7 aug
					int x = 0; // 28 aug opennnn
					productAttribute.setValue(x);

				}
			}
		} else {
			MPAttributeLookup lookup = null;
			lookup = new MPAttributeLookup(ctx, m_WindowNo);
			int x = 0;
			GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo, 0, 0, 0, false);
			GridField gf = new GridField(vo);
			;
			productAttribute = new WPAttributeEditor1(m_mTab, gf, 0, 0, 0);

			productAttribute.setValue(x);

		}
		m_attributesetInsList.add(productAttribute);
		if (mAttributeSet1 != null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute()
				&& M_AttributeSet_ID != 0) {
			productRow.appendCellChild(productAttribute.getComponent(), 3);
		} else {
			productRow.appendCellChild(new Label(""), 3);
		}
		// --end
		availableQty.setScale(3, BigDecimal.ROUND_DOWN);
		df.setMaximumFractionDigits(3);
		df.setMinimumFractionDigits(2);
		df.setGroupingUsed(false);
		String available_qty = df.format(availableQty);
		System.out.println(available_qty);
		Label labelAvailableQty = new Label(available_qty);
		productRow.appendCellChild(labelAvailableQty, 1);
		m_AvlQtyList.add(available_qty);

		/*
		 * WNumberEditor movQty = new WNumberEditor("productAmt", false, false, true,
		 * DisplayType.Quantity, ""); movQty.setReadWrite(false);
		 * productRow.appendChild(movQty.getComponent());
		 * movQty.addValueChangeListener(this); numberBox.add(movQty);
		 * 
		 * //left qty leftQty = new WNumberEditor("leftproductAmt", false, false, true,
		 * DisplayType.Quantity, ""); leftQty.setReadWrite(false);
		 * productRow.appendChild(leftQty.getComponent()); LeftQtyBox.add(leftQty);
		 */

		// numberBox.add(leftQty);

		// add doc_no
		// Label Doclabel = new Label(DocNo);
		// productRow.appendChild(Doclabel);
		DocNoBox.add(DocNo);

		// add fromlocation
		Label FromLoclabel = new Label(FromLoc);
		productRow.appendCellChild(FromLoclabel, 1);

		// rcved Doc NO
		Label RcvedDoclabel = new Label(RcvedDocNo);
		productRow.appendCellChild(RcvedDoclabel, 1);

		Label MvDatelabel = new Label(MvDate.toString());
		productRow.appendCellChild(MvDatelabel, 2);

		/*
		 * if(availableQty.signum()!=1) { cb.setEnabled(false);
		 * movQty.setReadWrite(false); }
		 */

		/*
		 * else {
		 * 
		 * //14 Oct 09 Vector v=new Vector(); BigDecimal sumQty=Env.ZERO; BigDecimal
		 * qty2=availableQty; if(summaryMap.containsKey(""+M_Product_ID)) {
		 * v=(Vector)summaryMap.get(""+M_Product_ID); BigDecimal qty1=Env.ZERO;
		 * qty1=(BigDecimal)v.get(1); sumQty=qty1.add(qty2); v.set(1,sumQty); } else {
		 * sumQty=qty2; v.add(0, product.getValue()); v.add(1,sumQty);
		 * summaryMap.put(""+M_Product_ID, v); }
		 * 
		 * }
		 */
	} // addDisplay
	// ==for attachement

	private void processUploadMedia(Media media) {
		String fileName = media.getName();
		log.config(fileName);
		m_attachment = new MAttachment(Env.getCtx(), 323, 0, null);
		m_attachment.addEntry(fileName, getMediaData(media));
		bFile.setLabel(media.getName());
	}

	private byte[] getMediaData(Media media) {
		byte[] bytes = null;

		try {

			if (media.inMemory())
				bytes = media.isBinary() ? media.getByteData()
						: media.getStringData().getBytes(getCharset(media.getContentType()));
			else {
				InputStream is = media.getStreamData();
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				byte[] buf = new byte[1000];
				int byteread = 0;

				while ((byteread = is.read(buf)) != -1)
					baos.write(buf, 0, byteread);

				bytes = baos.toByteArray();
			}
		} catch (IOException e) {
			log.log(Level.SEVERE, e.getLocalizedMessage(), e);
			throw new IllegalStateException(e.getLocalizedMessage());
		}

		return bytes;
	}

	static private String getCharset(String contentType) {
		if (contentType != null) {
			int j = contentType.indexOf("charset=");
			if (j >= 0) {
				String cs = contentType.substring(j + 8).trim();
				if (cs.length() > 0)
					return cs;
			}
		}
		return "UTF-8";
	}

	private void loadBatch() {
		BatchField.removeAllItems();
		KeyNamePair[] BatchKeyNamePair = getBatch(m_C_BPartner_ID);
		BatchField.setRows(1);
		BatchField.setMold("select");
		BatchField.setStyle("width:220px");

		for (int i = 0; i < BatchKeyNamePair.length; i++) {
			BatchField.appendItem(BatchKeyNamePair[i].getName(), BatchKeyNamePair[i]);
		}

	}

	private KeyNamePair[] getBatch(int m_C_BPartner_ID) {

		String sql = "" + "SELECT b.M_Batch_ID,b.value"// ||'-' ||bp.name||'-'|| b.district ||'-'||b.line|| '[' ||
														// split_part(b.startdate::text,' ',1)||']' ) as value "
				+ "   FROM  M_Batch  b" + " join C_BPartner bp on(bp.C_BPartner_ID =b.C_BPartner_ID) "
				+ "WHERE b.C_BPartner_ID=" + m_C_BPartner_ID + " AND b.isclosed ='N' and bp.isActive ='Y' "
				+ " ORDER BY b.Value"; // 17 June 09
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}

	/*
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public BigDecimal getProductList2(int AD_Org_ID, int M_Locator_ID, int M_Product_ID,
			int M_AttributeSetInstance_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		BigDecimal qtyavailable = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" coalesce(sum(s.qtyonhand),0) AS QtyAvailable" + // 5 19 Nov 09
				// " FROM M_Storage s"+
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" + " WHERE "
				+ " s.AD_Org_ID=" + AD_Org_ID + " AND s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID="
				+ AD_Client_ID + "" + " and s.M_Product_ID = " + M_Product_ID + " and s.M_AttributeSetInstance_ID = "
				+ M_AttributeSetInstance_ID + " group by s.M_Product_ID " + " having sum(coalesce(s.qtyonhand ,0)) > 0 "
				+ "");
		System.out.println("getProductList2 sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());

		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			 pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			 rs = pstmt.executeQuery();
			while (rs.next()) {
				qtyavailable = rs.getBigDecimal(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// System.out.println("data::"+data);
		return qtyavailable;
	}
	
	private int checkbatchline2( int m_Batch_ID, String trxName) {
		int M_BatchLine_ID=0;		
		
		String sql=
			       " SELECT M_BatchLine_ID " //M_AttributeSetInstanceTo_ID "
			      +" FROM "
			      +" M_BatchLine b "		     
			      +" WHERE "//b.isclosed = 'N' "
			    //  + " AND"
			      + "  M_Batch_ID = "+m_Batch_ID+""
			      		+ " AND moveproducttype = 'Bird' ";
			      
		System.out.println("getBatch::sql"+sql);
			
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(),trxName);// get_TrxName());
			//System.out.println("2ndTrx: "+ get_TrxName()+" prod: "+m_Product_ID)		;				
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				M_BatchLine_ID =rs.getInt(1);
				
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return M_BatchLine_ID;
	}
	private boolean checkMoveline( int m_Batch_ID,int M_Product_ID, String trxName) {
		int p_ID=0;		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql=  "select distinct(M_Product_ID) from  "+
				" m_movementline ml"+
				" join m_movement m on(ml.m_movement_ID = m.m_movement_ID) "+
				" where ml.M_Product_ID in (select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE "+
				" included_m_product_category(m_product_category_id, m_product_category_parent_id) AS (  "+
						"SELECT m_product_category_id, m_product_category_parent_id FROM "+
						"m_product_category WHERE name = 'Bird' and ad_client_id = "+AD_Client_ID+
						" UNION  "+
						"SELECT pc.m_product_category_id, pc.m_product_category_parent_id "+
						"FROM included_m_product_category pcr, m_product_category pc "+
						"WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "+
						"SELECT m_product_category_id "+
						"FROM included_m_product_category)) "+
			"	and m.M_batch_ID = "+m_Batch_ID +" and m.docstatus= 'CO' "; 
			      
		System.out.println("getBatch::sql"+sql);
			
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(),trxName);// get_TrxName());
			//System.out.println("2ndTrx: "+ get_TrxName()+" prod: "+m_Product_ID)		;				
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				p_ID =rs.getInt(1);
				
				if(p_ID != M_Product_ID) {
					return true;
				}
				
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return false;
	}

	
	//=============Market price change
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
	

	private int getDOCPriceList(String type, int org_ID, int activity_ID) {
		int rec_ID =0; 
		String sql = ""
				+"Select M_PriceList_ID,name from M_PriceList "
				+ " where isActive='Y' and isSOPriceList='Y' "
				+ " and lower(PriceListType) like '"+type.toLowerCase()+"'"
				+ " and C_Activity_ID = "+activity_ID+""
				+ " and C_SalesRegion_ID in (Select distinct C_SalesRegion_ID from T_SalesOfficeAssign "
				+ " where salesOffice_ID="+org_ID+")";
		
		PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	rec_ID = rs.getInt(1);
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		
        return rec_ID;
	}

	private int getPriceList(String name, int org_ID) {
		
		int rec_ID =0; 
		String sql = ""
				+"Select M_PriceList_ID,name from M_PriceList where isActive='Y' and isSOPriceList='Y' "
				+ " and name like '%"+name+"%'"
				+ " and (AD_Org_ID =0 or AD_Org_ID="+org_ID+")";
		
		 PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	rec_ID = rs.getInt(1);
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		
        return rec_ID;
	}

	private BigDecimal getPriceDOC(String type, int org_ID, int activity_ID, int m_Product_ID) {
		
		BigDecimal rate = Env.ZERO;
		
		String sql = "select \n"
				+ "coalesce(	mp2.pricestd,0) \n"
				+ "from \n"
				+ "	m_pricelist mp \n"
				+ "	join m_pricelist_version mpv on(mpv.m_pricelist_id = mp.m_pricelist_id)\n"
				+ "	join m_productprice mp2 on(mp2.m_pricelist_version_id = mpv.m_pricelist_version_id)\n"
				+ "where 	\n"
				+ "	mp.isactive ='Y' and mpv.isactive ='Y' and mp2.isactive ='Y'\n"
				+ "	and mp2.m_product_id = "+m_Product_ID+" \n"
				+ "	and mp.m_pricelist_id in \n"
				+" (Select M_PriceList_ID from M_PriceList "
				+ " where isActive='Y' and isSOPriceList='Y' "
				+ " and lower(PriceListType) like '"+type.toLowerCase()+"'"
				+ " and C_Activity_ID = "+activity_ID+""
				+ " and C_SalesRegion_ID in (Select distinct C_SalesRegion_ID from T_SalesOfficeAssign "
				+ " where salesOffice_ID="+org_ID+") "
						+ " ) "
				+ "	\n"
				+ "order by \n"
				+ "	mpv.validfrom desc, mp2.pricestd desc "
				+ " fetch first row only  "
				+ " ";

		System.out.println("getBatch::sql" + sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			 pstmt = DB.prepareStatement(sql.toString(), get_TrxName());// get_TrxName());
			 rs = pstmt.executeQuery();
			 while (rs.next()) {
				 rate = rs.getBigDecimal(1);
			 }
			
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return rate;
	}
	//end 
}
