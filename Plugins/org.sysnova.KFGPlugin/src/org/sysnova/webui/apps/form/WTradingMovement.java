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
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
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

import org.adempiere.report.jasper.ReportStarter;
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
 
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ReaderInputStream;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MMovementExt;
import org.sysnova.model.MMovementLineExt;
import org.compiere.model.MDocType;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
import org.sysnova.model.X_T_Requisition;
import org.sysnova.model.X_T_RequisitionLine;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.process.ProcessInfo;
//import org.compiere.report.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.CBFConvertToKg;
import org.sysnova.webui.factory.ContractFarmMovement;
import org.sysnova.webui.factory.MaterialMovementWithTransitWH;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

 
public class WTradingMovement extends ContractFarmMovement implements IFormController, EventListener, ValueChangeListener {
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
	private static CLogger log = CLogger.getCLogger(WTradingMovement.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList numberBox = new ArrayList();
	private ArrayList rcvList = new ArrayList();
	private ArrayList numberBox_move = new ArrayList();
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
	// private WEditor moveWarehouseField;

	private Listbox moveWarehouseField = new Listbox();
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();

	private Label locatorToLabel = new Label();
	private Label wareHouseToLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	private Label ProCategoryLabel = new Label();

	private Label isVatLabel = new Label();
	////////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;
	/** Other parameters */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName = "KOrgPrdMov"; // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	//int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	// private ArrayList<WPAttributeEditor1> m_attributesetInsList = new
	// ArrayList<WPAttributeEditor1>();
	private ArrayList<Integer> m_attributesetInsList = new ArrayList<Integer>();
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

	// Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouseFrom_id = 0;
	int ad_warehouseTo_id = 0;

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
	// private Listbox moveWarehouseField = new Listbox();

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
	int m_locatorfrom_id = 0;
	private int M_LocatorTo_ID = 0;
	private Listbox locatorField = new Listbox();
	private Listbox locatorToField = new Listbox();
	private Listbox ProCategoryField = new Listbox();
	int AD_Client_ID = 0;
	int M_Product_Category_ID = 0;

	private Label orgToLabel = new Label("CBF Org To");// Org To");//--Ayesha @08oct2020
	private Listbox orgToField = new Listbox();
	int AD_OrgTo_ID = 0;
	/// ===========Ayesha
	private Listbox ProductField = new Listbox();
	Label avlLabel = new Label("AvailabeQty:");
	Label mqtyLabel = new Label("MoveQty:");
	Textbox moveQty = new Textbox();
	Textbox avlQty = new Textbox();
	int move_id = 0;
	String moveDoc = "";
	int to_move_id = 0;

	private Listbox ProAttribField = new Listbox();
	Label ProAttribLabel = new Label("AttribFrom:");
	int Move_M_Product_ID = 0;
	int M_AttributeSetInstanceFrom_ID = 0;

	private Label CtLabel = new Label("IsCategory");
	Checkbox CtCb = new Checkbox();

	Boolean IsCtShow = false;
	private Label fromDateLabel = new Label();
	private WDateEditor fromDateField = new WDateEditor();
	private Label toDateLabel = new Label();
	private WDateEditor toDateField = new WDateEditor();
	Checkbox dateRangecb = new Checkbox();

	private ArrayList<String> m_CatList = new ArrayList<String>();

	private ArrayList<String> m_UOMList = new ArrayList<String>();

	private MAttachment m_attachment = null;
	// Button attachmentBtn=null;
	private Button bFile = new Button();
	private Listbox bpartnerField = new Listbox(); // 06 Aug 09
	Textbox movementSearch = new Textbox();
	private Button srcbtn = new Button();
	private Label moveWarehousetoLabel = new Label();
	private ArrayList<Integer> requisitionLineList = new ArrayList<Integer>();

	private Label DriverLabel = new Label("Driver Helper");
	private Label VLabel = new Label("Vehicle Capacity");
	private Label MobileLabel = new Label("Mobile No.");
	private Label VtypeLabel = new Label("Vehicle Type");
	private Label RegNoLabel = new Label("Vehicle Reg. No.");

	Textbox DriverSearch = new Textbox();
	Textbox VSearch = new Textbox();
	Textbox MobileSearch = new Textbox();
	Textbox VtypeSearch = new Textbox();
	Textbox RegNoSearch = new Textbox();
	/////////////////////////////////////////////////////////////
	//============for new loc
	private boolean isSameWH= false;
	
	private boolean isCBF= false;
	private int T_Requisition_ID =0;
	private int Req_M_Product_ID = 0;
	private int T_RequisitionLine_ID =0;
	
	private Groupbox grpSelectProdSelect = new Groupbox();
	
	WNumberEditor RequestQtyField = new WNumberEditor("RequestQty", false, false, true,  DisplayType.Quantity, "");
	WNumberEditor TransferQtyField  = new WNumberEditor("TransferQty", false, false, true, DisplayType.Quantity, "");
	WNumberEditor RemainingQtyField  = new WNumberEditor("RemainingQty", false, false, true, DisplayType.Quantity, "");
	
	private ArrayList m_batchList = new ArrayList();
	private ArrayList m_batchlineList = new ArrayList();
	private ArrayList reservedset =new ArrayList(); 
	
	private Label reqdateLabel = new Label("Requisition Date");
	private WDateEditor ReqdateField = new WDateEditor();
	/////////////////////////////////////////////////////////////


	public WTradingMovement() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			// Top Selection Panel
			// 17 June 09
			int StatusID = getStatusID();
			System.out.println("StatusID::" + StatusID);
			 System.out.println(" isCBF "+isCBF);
			 
			if (StatusID == 0) {
				String sms = "Don't Login with * Organization";
				FDialog.warn(m_WindowNo, sms, "Error");
				return;

			} else {
				createSelectionPanel();
				createMainPanel_all();
				filterProduct();
			}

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

		if (numberBox != null)
			numberBox.clear();

		rcvList.clear();

		if (numberBox_move != null)
			numberBox_move.clear();

		if (m_productList != null)
			m_productList.clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		if (productList != null)
			productList.clear();
	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {

		Properties ctx = Env.getCtx();
		AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// fromDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// toDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		fromDateField = new WDateEditor("DateFrom", false, false, true, "Date From");
		toDateField = new WDateEditor("DateTo", false, false, true, "Date To");

		/*
		 * MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 3660,
		 * DisplayType.TableDir); orgField = new WTableDirEditor ("AD_Org_ID", false,
		 * false, true, orgL); orgField.addValueChangeListener(this);
		 */

		/*
		 * int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID MLookup lookupBP =
		 * MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID,
		 * DisplayType.Search); bpartnerSearch = new WSearchEditor("C_BPartner_ID",
		 * true, false, true, lookupBP); bpartnerSearch.addValueChangeListener(this);
		 */
		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

		// MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660,
		// DisplayType.TableDir);
		// orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false,
		// true);
		// orgField.addValueChangeListener(this);

		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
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

		/*
		 * MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660,
		 * DisplayType.TableDir); orgField = new WSearchEditor("AD_Org_ID", true, false,
		 * true, orgLookup); orgField.addValueChangeListener(this);
		 */

		if (AD_Org_ID != 0) {

			status_id = 1;

		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);// 11 Aug 09
				
		String sql = "select AD_Org_ID from ad_org ao where isactive ='Y' and name like '%CBF%' and AD_Org_ID = "+AD_Org_ID+" ";
		int m_AD_Org_ID =  DB.getSQLValue(null, sql);
		if(m_AD_Org_ID > 0) {
			isCBF= true;
		}
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	Checkbox cbVat = new Checkbox();
	// private Label bpartnerLabel = new Label();
	// private WSearchEditor bpartnerSearch = null;

	private Label bpartnerLabel = new Label("Farmer");
	private Label partnerLabel = new Label("");
	private WSearchEditor bpartnerSearch = null;
	// int m_C_BPartner_ID=0;

	private Label BatchLabel = new Label("Batch");
	private Listbox BatchField = new Listbox();
	private Label BatchRequisitionField = new Label();
	int M_Batch_ID = 0;

	private void createSelectionPanel() {
		orgLabel.setValue("Organization"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Movement Date"));
		wareHouseLabel.setValue("Warehouse From");
		wareHouseToLabel.setValue("Warehouse To");
		locatorLabel.setValue("Location From");
		locatorToLabel.setValue("Location To");
		ProCategoryLabel.setValue("Category");
		isVatLabel.setValue("Is VAT Applicable");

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
		row1.appendCellChild(orgField, 2);
		orgLabel.setStyle("font-weight:bold;");
		// orgField.setStyle("font-weight:bold;");

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("200px");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 3);
		wareHouseLabel.setStyle("font-weight:bold;");
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		
		// row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
//		locatorField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel, 1);
		row1.appendCellChild(locatorField, 2);
		locatorLabel.setStyle("font-weight:bold;");
		/**************** Nov7,2016 ********************/
		locatorField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(locatorField, "100%");

		row1 = rows.newRow();
		MUser user = new MUser(Env.getCtx(), AD_User_ID, null);

		Label movementSearchLabel = new Label("Requisition Document No");
		row1.appendCellChild(movementSearchLabel, 1);
		row1.appendCellChild(movementSearch, 2);
		movementSearchLabel.setStyle("font-weight:bold;");
		ZKUpdateUtil.setWidth(movementSearch, "100%");

		movementSearch.setStyle("font-weight: bold");
		String tooltiptext = "Enter move Document number & Press Here.";
		srcbtn.setTooltiptext(tooltiptext);
		srcbtn.setStyle("height: 30px; right:10px;font-weight:bold; ");
		srcbtn.setLabel("Search");
		// srcbtn
		// srcbtn.setImage("/images/Find24.png");
		row1.appendCellChild(srcbtn, 1);
		srcbtn.setVisible(true);
		srcbtn.addEventListener(Events.ON_CLICK, this);
		
		reqdateLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(reqdateLabel,1);
		row1.appendCellChild(ReqdateField.getComponent(),1);
		ReqdateField.setReadWrite(false);
						
		moveWarehouseLabel.setValue("Warehouse To");
		KeyNamePair[] FromwareHouseKeyNamePair = getWareHousesTo("" + AD_Org_ID);
		moveWarehouseField.setRows(1);
		moveWarehouseField.setMold("select");
		moveWarehouseField.setWidth("200px");
		for (int i = 0; i < FromwareHouseKeyNamePair.length; i++) {
			moveWarehouseField.appendItem(FromwareHouseKeyNamePair[i].getName(), FromwareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(moveWarehouseLabel, 1);
		row1.appendCellChild(moveWarehousetoLabel, 1); 
		moveWarehouseLabel.setStyle("font-weight:bold;");
		moveWarehouseField.addEventListener(Events.ON_SELECT, this);
		moveWarehouseField.setEnabled(false);
		moveWarehousetoLabel.setStyle("font-weight:bold; color: blue");
		
		row1.appendCellChild(dateLabel, 1);
		dateLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(dateField.getComponent(), 1);
		ZKUpdateUtil.setWidth(dateField.getComponent(), "100%");
		
		//=============== request Info
		row1 = rows.newRow();
		
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		KeyNamePair[] keyNamePair = getProducts(0);
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);
		productField.setTooltiptext("Produced Product");
		productField.setWidth("200px");
		ZKUpdateUtil.setWidth(productField, "100%");
		lblProduct.setStyle("font-weight:bold;");
		
		Label t = new Label("Request Qty");
		t.setStyle("font-weight:bold;");
		row1.appendCellChild(t,1);
		row1.appendCellChild(RequestQtyField.getComponent(),2);
		RequestQtyField.setReadWrite(false);
		
		t = new Label("Transfer Qty");
		t.setStyle("font-weight:bold;");
		row1.appendCellChild(t,1);
		row1.appendCellChild(TransferQtyField.getComponent(),1);
		TransferQtyField.setReadWrite(false);
		
		t = new Label("Remaining Qty");
		t.setStyle("font-weight:bold;");
		row1.appendCellChild(t,1);
		row1.appendCellChild(RemainingQtyField.getComponent(),1);
		RemainingQtyField.setReadWrite(false);
		
		
		// ====================Driver Information
		row1 = rows.newRow();
		
		
		DriverLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(DriverLabel, 1);
		row1.appendCellChild(DriverSearch, 2);
		ZKUpdateUtil.setWidth(DriverSearch, "100%");

		MobileLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(MobileLabel, 1);
		row1.appendCellChild(MobileSearch, 3);
		ZKUpdateUtil.setWidth(MobileSearch, "100%");

		VtypeLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(VtypeLabel, 1);
		row1.appendCellChild(VtypeSearch, 2);
		ZKUpdateUtil.setWidth(VtypeSearch, "100%");

		row1 = rows.newRow();

		RegNoLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(RegNoLabel, 1);
		row1.appendCellChild(RegNoSearch, 2);
		ZKUpdateUtil.setWidth(RegNoSearch, "100%");

		VLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(VLabel, 1);
		row1.appendCellChild(VSearch, 2);
		ZKUpdateUtil.setWidth(VSearch, "100%");
		
		bFile.setLabel("Select File to Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold;");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 3);
		
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		// parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();

		row1 = rows.newRow();
		row1 = rows.newRow();
		Label Desc = new Label();
		Desc.setValue("Description:");
		Desc.setStyle("");
		row1.appendCellChild(Desc, 1);
		description.setMultiline(true);
		row1.appendCellChild(description, 7);
		Desc.setStyle("font-weight:bold;");
		description.setStyle("width:950px;height:100%;left:0%");
		parameterLayout2.setVisible(true);
		ZKUpdateUtil.setWidth(description, "100%");

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private KeyNamePair[] getOrgTo() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select distinct AD_org_ID,og.name " + " from AD_org og " + " Where  og.isActive='Y' "// and
																											// AD_Org_ID
																											// !=
																											// "+AD_Org_ID
																											// //and
																											// org.name
																											// like
																											// '%SPC%' "
				+ " and og.ad_client_id=" + AD_Client_ID
				+ " and (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS (\n"
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id =og.ad_org_ID\n" + " UNION\n"
				+ " SELECT org.ad_org_id, org.parent_org_id\n" + " FROM\n" + " included_ad_orginfo orgr\n"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))\n" + " SELECT ad_org_id\n"
				+ " FROM included_ad_orginfo\n" + " WHERE parent_org_id is null\n" + " )\n"
				+ " =(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS (\n"
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id =" + AD_Org_ID + "\n" + " UNION\n"
				+ " SELECT org.ad_org_id, org.parent_org_id\n" + " FROM\n" + " included_ad_orginfo orgr\n"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))\n" + " SELECT ad_org_id\n"
				+ " FROM included_ad_orginfo\n" + " WHERE parent_org_id is null\n" + " )" + " order by og.name ";

		return DB.getKeyNamePairs(sql, true);
	}
	/*
	 * private int LoggedLocatorInfo(int AD_User_ID) { String sql = ""+ "";
	 * 
	 * return 0; }
	 */

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		// Rifat end
		String sql = "" + "SELECT w.M_Warehouse_ID,w.name  FROM  M_Warehouse  w";

		sql = sql + " WHERE  w.AD_Org_ID=" + AD_Org_ID + " AND isintransit='N'  AND w.isActive='Y'" // 13 June 10 //and
																									// w.value not like
																									// '%Godown%'
				+ " ORDER BY w.Value";// 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
		// return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
		// sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	private KeyNamePair[] getWareHousesTo(String orgId) {

		/*
		 * String sql = "" +"SELECT w.M_Warehouse_ID,w.name  FROM  M_Warehouse  w" +
		 * " WHERE  w.AD_Org_ID="+AD_OrgTo_ID +" AND isintransit='N' AND w.isActive='Y'"
		 * + " And w.M_Warehouse_ID != "+ad_warehouseFrom_id // 13 June 10
		 * +" ORDER BY w.Value";//17 June 09
		 */
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  "
				+ " WHERE  AD_Org_ID in (Select distinct AD_org_ID " + " from AD_org og "
				+ " Where  og.isActive='Y' and AD_Org_ID != " + orgId // and org.name like '%SPC%' "
				+ " and og.ad_client_id=" + AD_Client_ID
				+ " and (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS (\n"
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id =og.ad_org_ID\n" + " UNION\n"
				+ " SELECT org.ad_org_id, org.parent_org_id\n" + " FROM\n" + " included_ad_orginfo orgr\n"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))\n" + " SELECT ad_org_id\n"
				+ " FROM included_ad_orginfo\n" + " WHERE parent_org_id is null\n" + " )\n"
				+ " =(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id =" + orgId + "\n" + " UNION\n"
				+ " SELECT org.ad_org_id, org.parent_org_id\n" + " FROM\n" + " included_ad_orginfo orgr\n"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id)) " + " SELECT ad_org_id "
				+ " FROM included_ad_orginfo " + " WHERE parent_org_id is null " + " ) "// )" //+" AND (value like
																						// '%Contract%' or value like
																						// '%Farmer%')"
				// ===========================
				+ "  and AD_Org_ID in(Select distinct og.AD_org_ID  from AD_org og join ad_orgInfo orgr on (orgr.ad_org_id = og.ad_org_id) "
				+ "  Where  og.isActive='Y' "
				+ " and og.ad_client_id=1000000 and (orgr.parent_org_id= 1000338 or og.AD_org_ID= 1000338)) " + ") "
				// ===========================
				+ "ORDER BY Value";
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
		// return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
		// sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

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

		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE isActive='Y' AND  M_Warehouse_ID="
				+ wareHouseId
				// +" AND value like '%-RawMaterials%'"
				+ " AND isintransit='N' "
				//+ " AND Value not like '%FarmerStore%' "
				// +ext+
				+ " ORDER BY Value"; // 17 June 09

		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	// private KeyNamePair[] getToLocators(String wareHouseId)
	private void getToLocators(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  " + "WHERE isActive='Y' AND M_Warehouse_ID="
				+ wareHouseId
				// +" AND value like '%-RawMaterials%'"
				+ " and value like '%GStore%' "
				+ " AND isintransit='N' "
				//+ " and value like '%FarmerStore%' "
				+ " ORDER BY Value"; // 17 June 09

		System.out.println("sql" + sql);
		// return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
		// sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
		// return DB.getKeyNamePairs(sql, true);
		System.out.println(sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				M_LocatorTo_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
	} // getWareHouses

	/**
	 * Get Array of getCategory
	 * 
	 * @return Category
	 */
	private KeyNamePair[] getCategory() {
		String sql = "" + "SELECT m_product_category_id,Name  FROM  m_product_category  " + "WHERE  ad_client_id="
				+ AD_Client_ID + " ORDER BY Name";

		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Product_Category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		// log.config(": " + m_product);
		form.getChildren().clear();

		m_selectionList.clear();
		numberBox.clear();
		rcvList.clear();
		numberBox_move.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_CatList.clear();
		m_UOMList.clear();
		requisitionLineList.clear();
		// attributeset.clear();
		m_attributesetInsFromList.clear();
		// m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();

		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:45%; width:100%;position:absolute; overflow:auto");
		form.appendChild(grpSelectProd);
		confirmPanel.setStyle("height:3%; width:15%;position:absolute; left:84%;top:92%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products Selection"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Product_Category_ID > 0) {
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

		// productList=this.getProductListWithOutAttribute(AD_Org_ID,m_locatorfrom_id);

		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();

			/*
			 * Label t=new Label("Sl"); t.setStyle("font-weight:bold");
			 * productColRow.appendCellChild(t,1);
			 * 
			 * t=new Label("Select"); t.setStyle("font-weight:bold");
			 * productColRow.appendCellChild(t,1);
			 */
			Label t = new Label("Delete");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Product Category");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			// t=new Label("Product Name");
			t = new Label("Product");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			// -----Ayesha

			t = new Label("Product UOM");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			// -Ayesha

			t = new Label("AttribFrom");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			/*
			 * t=new Label("Available Quantity"); t.setStyle("font-weight:bold");
			 * productColRow.appendCellChild(t,1);
			 */
			t = new Label("Movement Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);
			// productColRow.appendChild(t);

			grpSelectProd.appendChild(productListPanel);
			// productListPanel.setStyle("height:250px; width:100%; overflow:auto");
			productListPanel.setStyle("height:200px; width:100%; overflow:auto");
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

	public ArrayList getProductListWithOutAttribute(int AD_Org_ID, int m_locatorfrom_id) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp fromDateTrx = (Timestamp) fromDateField.getValue();
		Timestamp toDateTrx = (Timestamp) toDateField.getValue();
		String dateQueryExt = "";
		if (dateRangecb.isChecked()) {
			dateQueryExt = " " + " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))>="
					+ DB.TO_DATE(fromDateTrx) + " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))<="
					+ DB.TO_DATE(toDateTrx);
		}
		
		String sqlExt = "";
		//if(Req_M_Product_ID> 0) {
			MProduct product = new MProduct(Env.getCtx(), Req_M_Product_ID, null);
			sqlExt=sqlExt+" and p.reference_m_product = '"+product.getValue()+"' "
					+ "     and p.value like '%444'     " ;
			
		//}
				
		sql = new StringBuffer("");
		sql.append("SELECT Distinct s.M_Product_ID,p.Value,p.Name," + // 1,2,3
				" s.M_Locator_ID, " + // 4
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // added on 25-04-2019 by Shusmita
				" ,row_number() over(order by p.Value) as row"
				+ " ,cc.name, max(asi.description) ,coalesce(s.M_AttributeSetInstance_ID,0) "
				+ " FROM M_StorageOnHand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE " + " s.AD_Org_ID=" + AD_Org_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id
				+ " AND s.AD_Client_ID=" + AD_Client_ID + "" + " and s.m_locator_id = " + m_locatorfrom_id
				+ dateQueryExt+sqlExt);

		sql = sql.append(" group by s.M_Product_ID,s.M_AttributeSetInstance_ID,p.Value,p.Name,s.M_Locator_ID,cc.name "
				+ " HAVING sum (s.QtyOnHand) > 0" +
				" order by p.Value");

		System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				BigDecimal availableQty = rs.getBigDecimal(5);
				availableQty = availableQty.setScale(3, BigDecimal.ROUND_DOWN);

				if (availableQty.compareTo(Env.ZERO) <= 0) {
					continue;
				}

				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// -- product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(availableQty); // 2-Qty available //================line2[available qty]
				line.add(rs.getInt(6)); //3  row_number
				line.add(rs.getString(7)); //
				line.add(rs.getString(8)); //
				line.add(rs.getInt(9)); //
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

	/**
	 * Add ProductLine to this. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine) {
		int productId = 0;
		// String availableQty="";
		// KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId = Integer.valueOf(productLine.get(1) + "").intValue();

		MProduct product = new MProduct(Env.getCtx(), productId, null);

		BigDecimal availableQty = Env.ZERO;// (BigDecimal)productLine.get(2);
		BigDecimal mvQty = new BigDecimal(productLine.get(3) + "");
		String uom = productLine.get(2) + "";
		String cat = productLine.get(4) + "";
		Checkbox cb = (Checkbox) productLine.get(5);

		int attributesetinstance_ID = Integer.valueOf(productLine.get(6) + "");
		MAttributeSetInstance attributesetinstance = new MAttributeSetInstance(Env.getCtx(), attributesetinstance_ID,
				null);

		// Integer row = (Integer)productLine.get(3);

		if (product == null)
			return;

		// addDisplay (product,availableQty,row);
		addDisplay(product, availableQty, mvQty, uom, cat, cb, attributesetinstance.getDescription(),
				attributesetinstance_ID);
	} // addProductLine

	/**
	 * Add Line to Display
	 * 
	 * @param cat
	 * @param uom
	 * @param mvQty
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */

	// private void addDisplay (MProduct product,BigDecimal availableQty,Integer
	// row)
	private void addDisplay(MProduct product, BigDecimal availableQty, BigDecimal mvQty, String uom, String cat,
			Checkbox cb, String attributesetinstance, int attributesetinstance_ID) {
		productRow = productRows.newRow();
		// select
		boolean selected = true;
		String title = "";

		// String Srow=row.toString();
		// Label labelrow= new Label (Srow);
		// productRow.appendCellChild(labelrow,1);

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

		Label lcat = new Label(cat);
		productRow.appendCellChild(lcat, 1);

		Label label = new Label(product.getValue() + "-" + product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

		Label luom = new Label(uom);
		productRow.appendCellChild(luom, 1);

		/*
		 * availableQty.setScale(3,BigDecimal.ROUND_DOWN);
		 * df.setMaximumFractionDigits(3); df.setMinimumFractionDigits(2);
		 * df.setGroupingUsed(false); String available_qty=df.format(availableQty);
		 * System.out.println(available_qty); Label labelAvailableQty= new Label
		 * (available_qty); productRow.appendCellChild(labelAvailableQty,1);
		 * m_AvlQtyList.add(available_qty);
		 * 
		 */
		Label lattribute = new Label(attributesetinstance);
		productRow.appendCellChild(lattribute, 2);
		m_attributesetInsFromList.add(String.valueOf(attributesetinstance_ID));

		// WNumberEditor movQty = new WNumberEditor("productAmt", false, false, true,
		// DisplayType.Quantity, "");
		Label lqty = new Label(mvQty.toString());
		// mvQty.setReadWrite(false);
		productRow.appendCellChild(lqty, 1);
		// numberBox.add(movQty);

		if (availableQty.signum() != 1) {
			// cb.setEnabled(false);
			// movQty.setReadWrite(false);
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
					}
				}
			}
		}
		else if (source == locatorField) {
			ListItem listitemLocator = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				m_locatorfrom_id = Integer.valueOf(locatorFieldvalue + "").intValue();

			}
		}	
		else if (source == productField ) {
			
			Req_M_Product_ID = 0; 
			
			ListItem listitemLocator = productField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			Object locatorFieldvalue = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				Req_M_Product_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
			
			RequestQtyField.setValue(null);
			TransferQtyField.setValue(null);
			RemainingQtyField.setValue(null);		
			
			T_RequisitionLine_ID =0;
			
			if(Req_M_Product_ID > 0) {
				
				String sql = "Select T_RequisitionLine_ID"
						+ "  from T_RequisitionLine "
						+ "  where isactive ='Y' "
						+ " 	and T_Requisition_ID = "+T_Requisition_ID
						+ " and M_Product_ID = "+Req_M_Product_ID;
				
				int  RequisitionLine_ID = DB.getSQLValue(null, sql);
				X_T_RequisitionLine reqLine = new X_T_RequisitionLine(Env.getCtx(), RequisitionLine_ID, null);
				T_RequisitionLine_ID = RequisitionLine_ID;
				
				RequestQtyField.setValue(""+reqLine.getMovementQty());
				TransferQtyField.setValue(""+reqLine.getTransferQty());
				RemainingQtyField.setValue(""+reqLine.getMovementQty().subtract(reqLine.getTransferQty()));
						
			}
			
			createMainPanel_all();
			enableOK();
			
		}			
		else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());

		} else if (source == srcbtn) {
			
			filterProduct();			
			createMainPanel_all();			
			enableOK();
		}
		// ==========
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

	private void filterProduct() {
		
		this.getProductListFromRequistion();
		
		Req_M_Product_ID = 0; 
		
		KeyNamePair[] keyNamePair = getProducts(T_Requisition_ID);
		productField.removeAllItems();

		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
			
			if(keyNamePair != null && keyNamePair.length == 2 && keyNamePair[i].getKey() > 0) {
				productField.setSelectedIndex(i);
				Req_M_Product_ID =keyNamePair[i].getKey();
			}			
		}	
		
		RequestQtyField.setValue(null);
		TransferQtyField.setValue(null);
		RemainingQtyField.setValue(null);		
		
		T_RequisitionLine_ID =0;
		
		if(Req_M_Product_ID > 0) {
			
			String sql = "Select T_RequisitionLine_ID"
					+ "  from T_RequisitionLine "
					+ "  where isactive ='Y' "
					+ " 	and T_Requisition_ID = "+T_Requisition_ID
					+ " and M_Product_ID = "+Req_M_Product_ID;
			
			int RequisitionLine_ID = DB.getSQLValue(null, sql);
			X_T_RequisitionLine reqLine = new X_T_RequisitionLine(Env.getCtx(),RequisitionLine_ID, null);
			X_T_Requisition req = new X_T_Requisition(Env.getCtx(),reqLine.getT_Requisition_ID(), null);
			T_RequisitionLine_ID = RequisitionLine_ID;
			
			RequestQtyField.setValue(""+reqLine.getMovementQty());
			TransferQtyField.setValue(""+reqLine.getTransferQty());
			RemainingQtyField.setValue(""+reqLine.getMovementQty().subtract(reqLine.getTransferQty()));
			ReqdateField.setValue(req.getMovementDate());					
		}
	}

	private void findRequisition() {
		// TODO Auto-generated method stub

	}

	// private BigDecimal getAvailableQty(int m_Product_ID, int
	// M_AttributeSetInstanceFrom_ID) {

	private BigDecimal getAvailableQty(int m_Product_ID, int M_Locator_ID, int attr_ID) {

		BigDecimal qty = Env.ZERO;

		// ==========ayesha for std cost
		String extq = "";
		MProduct mp = new MProduct(Env.getCtx(), m_Product_ID, null);

		if (mp.getM_AttributeSet_ID() > 0) {
			extq = extq + " and s.M_AttributeSetInstance_ID > 0 ";
		}
		if(attr_ID > 0) {
			extq = extq + " and s.M_AttributeSetInstance_ID = "+attr_ID+" ";			
		}
		// end

		String sql = " SELECT  coalesce(sum(s.qtyonhand),0) AS QtyAvailable " + " FROM M_StorageOnHand s "
				+ " where  s.AD_Client_ID=" + AD_Client_ID + " and s.m_locator_id = " + M_Locator_ID
				+ " and s.m_product_id = " + m_Product_ID + " and s.QtyOnHand>0 " + extq;
		// + "and s.M_AttributeSetInstance_ID =" +M_AttributeSetInstanceFrom_ID
		// + " group by s.M_AttributeSetInstance_ID ";

		System.out.println(sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return qty;
	}
	
	private BigDecimal getAvailableQtyFromBatch(int m_Product_ID, int M_Locator_ID, int attr_ID, int batch_ID, int AD_Org_ID) {

		BigDecimal qty = Env.ZERO;

		// ==========ayesha for std cost
		String extq = "";
		MProduct mp = new MProduct(Env.getCtx(), m_Product_ID, null);


		String sql = "select  coalesce(sum(mb.QtyOnHand),0) \n"
				+ " from 	m_batchline mb \n"
				+ "		join m_batch mb2 on(mb.m_batch_id = mb2.m_batch_id)\n"
				+ "		jOIN M_Product p ON (mb.M_Product_ID=p.M_Product_ID)\n"
				+ "		join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)\n"
				+ " where  	mb2.AD_Org_ID=  "+AD_Org_ID+"  \n"
				+ "		AND mb2.AD_Client_ID=  "+AD_Client_ID+"   \n"
				+ "		and mb.MoveProductType = 'Meat' and mb2.m_batch_id = "+batch_ID+" \n"
						+ extq
						+ ""
				+ " group by mb.M_Product_ID  ,cc.name, p.Value,  mb2.m_batch_id\n"
				+ " having sum(mb.QtyOnHand) > 0  "
				+ "";
		 
		//System.out.println(sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return qty;
	}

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

			int M_WareHouseTo_ID = 0;
			if (ad_warehouseTo_id <= 0)// less than or equl
			{

				FDialog.error(m_WindowNo, form, "FillMandatory", "select Warehouse for movement");
				return;
			} else {
				M_WareHouseTo_ID = ad_warehouseTo_id;

			}
			getToLocators("" + ad_warehouseTo_id);

			//===same WH
			if(ad_warehouseFrom_id == ad_warehouseTo_id && isSameWH== false) {
				isSameWH= true;
			}
			
			if(!isSameWH) {
				getLocatorTo(ad_warehouseFrom_id, AD_Org_ID);
				if (locatorTo_ID <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "There is no transit location for this organization");
					return;
	
				}
			}

			// ====================

			if (M_LocatorTo_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory",
						"There is Gstore location for this selected warehouse");
						//"There is FarmerStore location for this selected warehouse");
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
			X_T_RequisitionLine reqLine = new X_T_RequisitionLine(Env.getCtx(), T_RequisitionLine_ID, get_TrxName());
			String givenMovementList_msg ="";
					
			if(isCBF) {
				
				BigDecimal TotalQty = Env.ZERO;
				BigDecimal TotalMovementQty = Env.ZERO;
				String productName = "";
				MProduct product1 = null;
				givenMovementList_msg =givenMovementList_msg+ "<b><font size=1>Confirm Movement Qty.</font></b>";
				givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>Product Category</font></td>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>Product UOM</font></td>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>AvailQty</font></td>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>Movement Quantity</font></td>" + "</tr>";
	
				// Locator To
	
				HashMap moveMap = new HashMap(); // 12 Oct 09
				BigDecimal totalConvertQty = Env.ZERO;
				BigDecimal totalmoveQty = Env.ZERO;
				BigDecimal totalRemainingQty = (BigDecimal) RemainingQtyField.getValue();
				boolean isAtLeastOneSelected = false;
						
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						
						isAtLeastOneSelected = true;
						
						Vector prLine = (Vector) productList.get(i);
						//int m_Product_ID = Integer.valueOf(prLine.get(3) + "").intValue();
						KeyNamePair pp=(KeyNamePair)prLine.get(1);
						int m_Product_ID  = (Integer) pp.getKey();		
						MProduct product = new MProduct(Env.getCtx(), m_Product_ID, null);
						int attr_ID = (Integer) m_attributesetInsList.get(i);
						BigDecimal availableQty = getAvailableQty(m_Product_ID, m_locatorfrom_id,attr_ID);
						WNumberEditor req_mov_Qty = (WNumberEditor) numberBox_move.get(i);
						BigDecimal movemntqty = (BigDecimal) req_mov_Qty.getValue();
						
						BigDecimal requestedqty = totalRemainingQty;
	
						
						if (movemntqty == null) {
							FDialog.error(m_WindowNo, form, "Error",
									"Please give the movement quantity for " + product.getValue());
							isEntered = false;// 29 July 09
							return;
						}
	
						if (availableQty.compareTo(movemntqty) < 0) {
							FDialog.info(m_WindowNo, form,
									"The product quantity is not available.[" + product.getValue() + "]");
							isEntered = false;
							return;
						}
						if (movemntqty.compareTo(Env.ZERO) <= 0) {
							FDialog.info(m_WindowNo, form, "The product quantity is not available.");
							isEntered = false;
							return;
						}
	
						if (movemntqty.compareTo(totalRemainingQty) == 1) {
							FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal requestedqty .["
									+ product.getName() + "-" + product.getValue() + "" + "]");
							req_mov_Qty.setValue(Env.ZERO);
							isEntered = false;// 29 July 09
							return;
						}
						
						String sql = "Select M_Product_ID from  M_Product where reference_m_product ='"+reqLine.getM_Product().getValue()+"' "
									+ "    and M_Product_ID = "+m_Product_ID+" ";
						
						int existing_M_Product_ID = DB.getSQLValue(null, sql);
						
						
						if(existing_M_Product_ID != m_Product_ID ) {
							FDialog.error(m_WindowNo, form, "Error", "Product Not correct  .["
									+ product1.getName() + "-" + product.getValue() + "" + "]");
							isEntered = false;// 29 July 09
							return;							
						}
						
						
						int batch_ID = (Integer) m_batchList.get(i);
						BigDecimal availableQtyBtch = getAvailableQtyFromBatch(m_Product_ID, m_locatorfrom_id,attr_ID,batch_ID,AD_Org_ID);
						if (movemntqty.compareTo(availableQtyBtch) == 1) {
							FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal Available Qty .["
									+ product.getName() + "-" + product.getValue() + "" + "]");
							req_mov_Qty.setValue(Env.ZERO);
							isEntered = false;// 29 July 09
							return;
						}
						
						attributeset.clear();
						attributeset = product_AttributeIns_ID(product.getM_Product_ID(), null ,m_locatorfrom_id );
						

						if(attributeset.size() <= 0) {
							String msg  =  "\n<font color=red size=3>"
									+ " Error : Inventory not found " 
									+ product.getValue()+"_"+product.getName()
									+ ".\n";
							FDialog.error(m_WindowNo, form, "Error",msg);
							isEntered = false;// 29 July 09
							return;
						}
												
						Vector v = new Vector();
						BigDecimal sumQty = Env.ZERO;
						BigDecimal qty2 = movemntqty;
						if (moveMap.containsKey("" + m_Product_ID)) {
							v = (Vector) moveMap.get("" + m_Product_ID);
							BigDecimal qty1 = Env.ZERO;
							qty1 = (BigDecimal) v.get(1);
							sumQty = qty1.add(qty2);
							v.set(1, sumQty);
						} else {
							sumQty = qty2;
							v.add(0, product.getValue());
							v.add(1, sumQty);
							moveMap.put("" + m_Product_ID, v);
						}
						
						
						String cat = m_CatList.get(i) + "";
						String uom = m_UOMList.get(i) + "";
	
						int precision = product.getC_UOM().getStdPrecision();
						movemntqty = movemntqty.setScale(precision, BigDecimal.ROUND_FLOOR);
						
						totalConvertQty = totalConvertQty.add(movemntqty);
	
						givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#87AFC7'><font size=-3>"
								+ cat + "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=-3>" + product.getName() + "["
								+ product.getValue() + "]" + "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=-3>" + uom
								+ "</font></td>";
	
						// "<td><font size=-2>"+attributesetinstancefrom.getDescription()+"</font></td>"
						// +
						givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#4E9258' ><font size=-3>" + movemntqty
								+ "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-3>" + movemntqty + "</font></td>"
								+ "</tr>";
						
					}
				}
										
				// if no row selected
				if (!isAtLeastOneSelected) {
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered = false;// 29 July 09
					return;
				}
				
				if(totalConvertQty == null) {
					FDialog.error(m_WindowNo, form, "Error", "Movement qty not found.");
					isEntered = false;// 29 July 09
					return;				
				}
				if(totalConvertQty.compareTo(totalRemainingQty)  == 1) {
					FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal remaining qty."
							+ "\ntotalConvertQty "+totalConvertQty
							+ "\ntotalRemainingQty "+totalRemainingQty
							+ "");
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
				givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td ><font size=-2>Total Move Qty :</font></td>"
						+ "<td colspan=3><font size=-1><center>Product:<b>" + totalConvertQty + "</center></b></font></td>" + "</tr>"
						+ "";
	
				givenMovementList_msg = givenMovementList_msg + "</table>";
				givenMovementList_msg = givenMovementList_msg + "<table>";
				
				
				
				String shortage_msg1="";
				boolean isInsufficient=false;
				//checking for shortage of current product
				shortage_msg1=isAvailableCurrentProducts();
				if(shortage_msg1!=null && !shortage_msg1.equals(""))
				{
					isInsufficient=true;
				}
				if(isInsufficient)
				{
					FDialog.error(m_WindowNo, form, "Error", shortage_msg1);
					isEntered = false;// 29 July 09
					return;
				}			
			}
			else {
				
				BigDecimal TotalQty = Env.ZERO;
				BigDecimal TotalMovementQty = Env.ZERO;
				String productName = "";
				MProduct product1 = null;
				givenMovementList_msg =givenMovementList_msg+ "<b><font size=1>Confirm Movement Qty.</font></b>";
				givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>Product Category</font></td>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>Product UOM</font></td>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>AvailQty</font></td>"
						+ "<td BGCOLOR='#C0C0C0'><font size=1>Movement Quantity</font></td>" + "</tr>";
	
				// Locator To
	
				HashMap moveMap = new HashMap(); // 12 Oct 09
				BigDecimal totalConvertQty = Env.ZERO;
				BigDecimal totalmoveQty = Env.ZERO;
				BigDecimal totalRemainingQty = (BigDecimal) RemainingQtyField.getValue();
				boolean isAtLeastOneSelected = false;
						
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						
						isAtLeastOneSelected = true;
						
						Vector prLine = (Vector) productList.get(i);
						//int m_Product_ID = Integer.valueOf(prLine.get(3) + "").intValue();
						KeyNamePair pp=(KeyNamePair)prLine.get(1);
						int m_Product_ID  = (Integer) pp.getKey();		
						MProduct product = new MProduct(Env.getCtx(), m_Product_ID, null);
						int attr_ID = (Integer) m_attributesetInsList.get(i);
						BigDecimal availableQty = getAvailableQty(m_Product_ID, m_locatorfrom_id,attr_ID);
						WNumberEditor req_mov_Qty = (WNumberEditor) numberBox_move.get(i);
						BigDecimal movemntqty = (BigDecimal) req_mov_Qty.getValue();
						
						BigDecimal requestedqty = totalRemainingQty;
	
						
						if (movemntqty == null) {
							FDialog.error(m_WindowNo, form, "Error",
									"Please give the movement quantity for " + product.getValue());
							isEntered = false;// 29 July 09
							return;
						}
	
						if (availableQty.compareTo(movemntqty) < 0) {
							FDialog.info(m_WindowNo, form,
									"The product quantity is not available.[" + product.getValue() + "]");
							isEntered = false;
							return;
						}
						if (movemntqty.compareTo(Env.ZERO) <= 0) {
							FDialog.info(m_WindowNo, form, "The product quantity is not available.");
							isEntered = false;
							return;
						}
	
						if (movemntqty.compareTo(totalRemainingQty) == 1) {
							FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal requestedqty .["
									+ product.getName() + "-" + product.getValue() + "" + "]");
							req_mov_Qty.setValue(Env.ZERO);
							isEntered = false;// 29 July 09
							return;
						}
						
						String sql = "Select M_Product_ID from  M_Product where reference_m_product ='"+reqLine.getM_Product().getValue()+"' "
									+ "    and M_Product_ID = "+m_Product_ID+" ";
						
						int existing_M_Product_ID = DB.getSQLValue(null, sql);
						
						
						if(existing_M_Product_ID != m_Product_ID ) {
							FDialog.error(m_WindowNo, form, "Error", "Product Not correct  .["
									+ product1.getName() + "-" + product.getValue() + "" + "]");
							isEntered = false;// 29 July 09
							return;							
						}
												
						Vector v = new Vector();
						BigDecimal sumQty = Env.ZERO;
						BigDecimal qty2 = movemntqty;
						if (moveMap.containsKey("" + m_Product_ID)) {
							v = (Vector) moveMap.get("" + m_Product_ID);
							BigDecimal qty1 = Env.ZERO;
							qty1 = (BigDecimal) v.get(1);
							sumQty = qty1.add(qty2);
							v.set(1, sumQty);
						} else {
							sumQty = qty2;
							v.add(0, product.getValue());
							v.add(1, sumQty);
							moveMap.put("" + m_Product_ID, v);
						}
						
						
						String cat = m_CatList.get(i) + "";
						String uom = m_UOMList.get(i) + "";
	
						int precision = product.getC_UOM().getStdPrecision();
						movemntqty = movemntqty.setScale(precision, BigDecimal.ROUND_FLOOR);
						
						totalConvertQty = totalConvertQty.add(movemntqty);
	
						givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#87AFC7'><font size=-3>"
								+ cat + "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=-3>" + product.getName() + "["
								+ product.getValue() + "]" + "</font></td>" + "<td BGCOLOR='#87AFC7'><font size=-3>" + uom
								+ "</font></td>";
	
						// "<td><font size=-2>"+attributesetinstancefrom.getDescription()+"</font></td>"
						// +
						givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#4E9258' ><font size=-3>" + movemntqty
								+ "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-3>" + movemntqty + "</font></td>"
								+ "</tr>";
						
					}
				}
										
				// if no row selected
				if (!isAtLeastOneSelected) {
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered = false;// 29 July 09
					return;
				}
				
				if(totalConvertQty == null) {
					FDialog.error(m_WindowNo, form, "Error", "Movement qty not found.");
					isEntered = false;// 29 July 09
					return;				
				}
				if(totalConvertQty.compareTo(totalRemainingQty)  == 1) {
					FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal remaining qty."
							+ "\ntotalConvertQty "+totalConvertQty
							+ "\ntotalRemainingQty "+totalRemainingQty
							+ "");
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
				givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td ><font size=-2>Total Move Qty :</font></td>"
						+ "<td colspan=3><font size=-1><center>Product:<b>" + totalConvertQty + "</center></b></font></td>" + "</tr>"
						+ "";
	
				givenMovementList_msg = givenMovementList_msg + "</table>";
				givenMovementList_msg = givenMovementList_msg + "<table>";
				
				
				
				String shortage_msg1="";
				boolean isInsufficient=false;
				//checking for shortage of current product
				shortage_msg1=isAvailableCurrentProducts();
				if(shortage_msg1!=null && !shortage_msg1.equals(""))
				{
					isInsufficient=true;
				}
				if(isInsufficient)
				{
					FDialog.error(m_WindowNo, form, "Error", shortage_msg1);
					isEntered = false;// 29 July 09
					return;
				}
			}
			
			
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
								// FDialog.info(m_WindowNo, form, info);
								// --------Ayesha
								// int move_id = mMovement.getM_Movement_ID();
								String in = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
										+ info + "</n>";

								try {
									FDialog.ask(m_WindowNo, form, in, new Callback<Boolean>() {

										@Override
										public void onCallback(Boolean result) {
											if (result) {
												try {
													// printMovementFrom(moveDoc);//move_id);
													printReport(to_move_id);

												} catch (Exception e) {
													// TODO: handle exception
												}
												try {
													// printMovementTo(to_move_id);
												} catch (Exception e2) {
													// TODO: handle exception
												}
											}
										}
									});
								} catch (Exception e) {
									// TODO: handle exception
								}
								// end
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

				

		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	private int getBirdLinefromBatch(int M_Batch_ID) {
		int Line_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("  select last_producedproduct_id   from M_BatchLine where M_Batch_ID = " + M_Batch_ID
				+ " and  moveproducttype='Bird' ");

		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				Line_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp" + e.getMessage());
		}

		return Line_ID;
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

		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				WNumberEditor movQty = (WNumberEditor) numberBox_move.get(i);
				movQty.setReadWrite(selected);
				return;
			}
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

	// private boolean isSave=false;
	private void cmd_save() throws Exception {
		
		if(isCBF) {
			save_Move_CBF();
		}else {
			save_Move();
		}
		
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

		if (ad_warehouseTo_id <= 0)// less than or equl
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select warehouse for movement");
			return;
		} else {
			// M_WareHouseTo_ID = ad_warehouseTo_id;

		}
		if(!isSameWH) {
			getLocatorTo(ad_warehouseFrom_id, AD_Org_ID);
			if (locatorTo_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "There is no transit location for this organization");
				return;
	
			}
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

		String shortage_msg1="";
		boolean isInsufficient=false;
		//checking for shortage of current product
		shortage_msg1=isAvailableCurrentProducts();
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
			isInsufficient=true;
		}
		if(isInsufficient)
		{
			FDialog.error(m_WindowNo, form, "Error", shortage_msg1);
			isEntered = false;// 29 July 09
			return;
		}
		

		MMovementExt mMovement = null;
		MMovementExt umMovement = null;
		boolean isMovementCreated = false;
		boolean isSecondMovementCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalMovementQty = Env.ZERO;
		String productName = "";
		MProduct product1 = null;
		M_Movement_ID = 0; // 01Sep 09
		info="";
		// validations
		// if(!isSelectionSelected(CtCb)) {
		boolean isAtLeastOneSelected = false;
		BigDecimal totalRemainingQty = (BigDecimal) RemainingQtyField.getValue();
		
		BigDecimal totalConvertQty = Env.ZERO;
		
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				
				isAtLeastOneSelected = true;
				
				Vector prLine = (Vector) productList.get(i);
				//int m_Product_ID = Integer.valueOf(prLine.get(3) + "").intValue();
				KeyNamePair pp=(KeyNamePair)prLine.get(1);
				int m_Product_ID  = (Integer) pp.getKey();	
				MProduct product = new MProduct(Env.getCtx(), m_Product_ID, null);
				int attr_ID = (Integer) m_attributesetInsList.get(i);
				BigDecimal availableQty = getAvailableQty(m_Product_ID, m_locatorfrom_id,attr_ID);
				WNumberEditor req_mov_Qty = (WNumberEditor) numberBox_move.get(i);
				BigDecimal movemntqty = (BigDecimal) req_mov_Qty.getValue();
				
				BigDecimal requestedqty = totalRemainingQty;

				
				if (movemntqty == null) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please give the movement quantity for " + product.getValue());
					isEntered = false;// 29 July 09
					return;
				}

				if (availableQty.compareTo(movemntqty) < 0) {
					FDialog.info(m_WindowNo, form,
							"The product quantity is not available.[" + product.getValue() + "]");
					isEntered = false;
					return;
				}
				if (movemntqty.compareTo(Env.ZERO) <= 0) {
					FDialog.info(m_WindowNo, form, "The product quantity is not available.");
					isEntered = false;
					return;
				}

				if (movemntqty.compareTo(totalRemainingQty) == 1) {
					FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal requestedqty .["
							+ product.getName() + "-" + product.getValue() + "" + "]");
					req_mov_Qty.setValue(Env.ZERO);
					isEntered = false;// 29 July 09
					return;
				}
								 				
				String cat = m_CatList.get(i) + "";
				String uom = m_UOMList.get(i) + "";

				int precision = product.getC_UOM().getStdPrecision();
				movemntqty = movemntqty.setScale(precision, BigDecimal.ROUND_FLOOR);
				
				totalConvertQty = totalConvertQty.add(movemntqty);
				
			}
		}
		// if no row selected
		if (!isAtLeastOneSelected) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}
		 
		// start saving
		try {
			
			/*
			trx = Trx.get(Trx.createTrxName(trxName), true);
			System.out.println("WTradingMovement.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();
			System.out.println("IsTransaction Active: " + trx.isActive());
			*/
			
			trx = null;
			trx = Trx.get(Trx.createTrxName("TradingMove"), true);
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
				
				//set_TrxName(trx.getTrxName());
				
				M_Movement_ID = 0;
				String DocumentNo = "" ;
				
				boolean is_save = true;
				
				MProduction mp = null;
				int M_Production_ID = 0;
								
				//================merge 
				int Produced_M_AttributeSetInstance_ID = 0;
				m_qty = Env.ZERO;
				m_qty = totalConvertQty;
				boolean isProductionCreated = false;
				
				if(Req_M_Product_ID > 0) {
					
					MProduct producedProduct = new MProduct(Env.getCtx(), Req_M_Product_ID, get_TrxName());
					
					// ---produced product's attribute
					if(producedProduct.getM_AttributeSet_ID() > 0) {
						
						if (Produced_M_AttributeSetInstance_ID <= 0  && Req_M_Product_ID > 0) {

							String flock = ""+producedProduct.getValue();
							
							MAttributeSet mAttributeSet = producedProduct.getAttributeSet();
							String desc = flock;

							if (Produced_M_AttributeSetInstance_ID <= 0 && mAttributeSet != null) {

								// batchNo
								if (mAttributeSet.isGuaranteeDate()) {
									desc = desc + "_" + DateTrx.toString().substring(0, 10);

									MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0, get_TrxName());
									mAttributeSetInstance1.setDescription(desc);
									mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
									mAttributeSetInstance1.setGuaranteeDate(DateTrx);
									mAttributeSetInstance1.save();
									Produced_M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();
								}
							}
							if (Produced_M_AttributeSetInstance_ID <= 0) {
								info = " Produced Product's AttributeSetInstance Not found/Created";
								is_save = false;
							}
						}						
					}
					
										
					mp = new MProduction(Env.getCtx(), M_Production_ID, get_TrxName());
					String productionName = "TradingMeatConversion-" + now;
					mp.setName(productionName);
					mp.setMovementDate(DateTrx);
					mp.set_ValueOfColumn("IsCreated", true);
					mp.setAD_Org_ID(AD_Org_ID);
					mp.setIsUseProductionPlan(true);
					// mp.setIsCreated("Y");
					mp.setProductionQty(m_qty);
					mp.setDocAction(mp.DOCACTION_Complete);
					
					boolean isSaveProduction = mp.save();
					
					M_Production_ID = mp.getM_Production_ID();
					isProductionCreated = true;
					info = info + "Production Document NO: " + mp.getDocumentNo();
					if (!isSaveProduction) {
						info = "Error :Not Saved Production";
						is_save = false;
					} else {
						mp.setDescription(M_Production_ID + "[" + productionName + "]");
						if (!mp.save()) {
							is_save = false;
						}
					}
					
					int Line = 0;
					int lineCount =0;
					// save MProductionPlan
					int M_ProductionPlan_ID=0;
					int productionPlanLine = 0 ; 
					
					if (M_ProductionPlan_ID == 0 && is_save) {
						
						MProductionPlan mprodPlan = new MProductionPlan(Env.getCtx(), M_ProductionPlan_ID, get_TrxName());
						mprodPlan.setM_Production_ID(M_Production_ID);
						mprodPlan.setM_Product_ID(Req_M_Product_ID);
						mprodPlan.setM_Locator_ID(m_locatorfrom_id);
						mprodPlan.setProductionQty(m_qty);
						mprodPlan.setAD_Org_ID(AD_Org_ID);
						productionPlanLine = productionPlanLine + 10;
						mprodPlan.setLine(productionPlanLine);
						boolean isSaveProductionPlan = mprodPlan.save();
						if (isSaveProductionPlan == false) {
							info = "Error :Not Saved ProductionPlan";
							is_save = false;
						}
						M_ProductionPlan_ID = mprodPlan.getM_ProductionPlan_ID();
					}
					
					// save MProductionLine --Produced  product line 
					MProductionLine mprodLine = null;
					if (is_save && M_ProductionPlan_ID>1) {
						mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
						mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						mprodLine.setM_Production_ID(mp.getM_Production_ID());
						mprodLine.setM_Product_ID(Req_M_Product_ID);
						mprodLine.setM_Locator_ID(m_locatorfrom_id);
						mprodLine.setMovementQty(m_qty);
						mprodLine.setProcessed(false);
						mprodLine.setAD_Org_ID(AD_Org_ID);
						mprodLine.setDescription("M_Production_ID=" + M_Production_ID);
						mprodLine.setM_AttributeSetInstance_ID(Produced_M_AttributeSetInstance_ID); // 05 Apr 10
						Line = Line + 10;
						mprodLine.setLine(Line);
						if (!mprodLine.save()) {
							info = "Error :Not Saved ProductionLine";
							is_save = false;
						} 
					}
					
					//=============== consumed product line
					
					if (is_save && M_ProductionPlan_ID>1) {
						for (int i = 0; i < m_selectionList.size() && is_save; i++) {
							if (isSelectionSelected(m_selectionList.get(i))) {
															
								Vector prLine = (Vector) productList.get(i);
								KeyNamePair pp=(KeyNamePair)prLine.get(1);
								int m_Product_ID  = (Integer) pp.getKey();	
								MProduct product = new MProduct(Env.getCtx(), m_Product_ID, null);
								int attr_ID = (Integer) m_attributesetInsList.get(i);
								WNumberEditor req_mov_Qty = (WNumberEditor) numberBox_move.get(i);
								BigDecimal movemntqty = (BigDecimal) req_mov_Qty.getValue();
								
								int precision = product.getC_UOM().getStdPrecision();
								movemntqty = movemntqty.setScale(precision, BigDecimal.ROUND_FLOOR);
								
								mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
								mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
								mprodLine.setM_Production_ID(mp.getM_Production_ID());
								mprodLine.setM_Product_ID(m_Product_ID);
								mprodLine.setM_Locator_ID(m_locatorfrom_id);
								mprodLine.setMovementQty(movemntqty.negate());
								mprodLine.setProcessed(false);
								mprodLine.setAD_Org_ID(AD_Org_ID);
								mprodLine.setDescription("M_Production_ID=" + M_Production_ID); // Muntasim 21 May 09
								mprodLine.setM_AttributeSetInstance_ID(attr_ID);
								Line = Line + 10;
								mprodLine.setLine(Line);
								if (mprodLine.save()) {
									lineCount++;
								} else {
									info = "Error :Not Saved ProductionLine";
									is_save = false;
								}
								
							}
						}
					}
					
					//=================complete production
					if(mp != null && M_Production_ID > 0 && is_save ) {
						
						mp.setDocAction(mp.DOCACTION_Complete);
						boolean status = mp.processIt(mp.DOCACTION_Complete);
						if (status == false) {
							info = "Error:" + info + Msg.translate(ctx, mp.getProcessMsg());
							info = info + "<font color=red> Error :Production id:" + M_Production_ID
									+ " Not Saved.Plese Give entry Again.</font>";
							is_save = false;
						}
						if (!mp.save()) {
							is_save = false;
							info = "Error:" + info + Msg.translate(ctx, mp.getProcessMsg());
							info = info + "Error :Not Saved Production";
						}
					}
					
					//========================//move
					String descriptn = "";
					descriptn = (String) description.getValue();
					int C_DocType_ID = 0;
					
					if(is_save) {						
						//from move 
						mMovement = new MMovementExt(Env.getCtx(), 0, get_TrxName());
						mMovement.setDescription(descriptn+"\n\nM_Production_ID:"+M_Production_ID);
						C_DocType_ID = 1000022;// Material Movement
						mMovement.setMovementDate(DateTrx);
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						if (cbVat.isChecked()) {
							mMovement.setIsInTransit(true);
						}
						if (m_C_BPartner_ID > 1) {
							mMovement.setC_BPartner_ID(m_C_BPartner_ID);
						}
						
						mMovement.setT_Requisition_ID(T_Requisition_ID);

						// ============driver info
						String driver = DriverSearch.getValue();
						String Vcapacity = VSearch.getValue();
						String Mno = MobileSearch.getValue();
						String type = VtypeSearch.getValue();
						String regNo = RegNoSearch.getValue();
						mMovement.setDriverHelper(driver);
						mMovement.setVehicleCapacity(Vcapacity);
						mMovement.setVehicle_Reg_No(regNo);
						mMovement.setVehicle_Type(type);
						mMovement.setMobileNumber(Mno);
						// =end

						boolean isSavemMovement = mMovement.save();
						if (!isSavemMovement) {
							System.out.println("Movement not saved");
							is_save = false;
						} else {
							// 01 Sep 09
							M_Movement_ID = mMovement.get_ID();
							DocumentNo = mMovement.getDocumentNo();
						}
						info = info + "[MovementRef:" + mMovement.getDocumentNo() + "] \n";
						isMovementCreated = true;
						
						getLocatorTo(ad_warehouseFrom_id, AD_Org_ID);
						System.out.println(locatorTo_ID);
						int m_locatorFrom_id = m_locatorfrom_id;
						String mMovemenDocumentNo = "";
						if (mMovement != null) {
							mMovemenDocumentNo = mMovement.getDocumentNo();
						}
						
						MMovementLineExt mMovementLine = null;
						mMovementLine = new MMovementLineExt(mMovement);
						mMovementLine.setM_Product_ID(Req_M_Product_ID);
						mMovementLine.setM_Locator_ID(m_locatorFrom_id);

						mMovementLine.setM_AttributeSetInstance_ID(Produced_M_AttributeSetInstance_ID);
						if(isSameWH) {
							mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
						}else {
							mMovementLine.setM_LocatorTo_ID(locatorTo_ID);
						}
						mMovementLine.setM_AttributeSetInstanceTo_ID(Produced_M_AttributeSetInstance_ID);

						mMovementLine.setMovementQty(m_qty);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						mMovementLine.setTargetQty(Env.ZERO);
						mMovementLine.setConfirmedQty(Env.ZERO);
						mMovementLine.setT_RequisitionLine_ID(T_RequisitionLine_ID);
						boolean isSavemMovementLine = mMovementLine.save();
						if (!isSavemMovementLine) {
							System.out.println("MovementLine not saved");
							is_save = false;
						} else {
							
						}
						
						//to  move 
						// ===================second move================//
						if (is_save == true && !isSameWH  ) {
							if (!isSecondMovementCreated) {
								umMovement = new MMovementExt(Env.getCtx(), 0, get_TrxName());
								umMovement.setDescription(descriptn);
								C_DocType_ID = 1000022;// Material Movement
								umMovement.setMovementDate(DateTrx);
								umMovement.setC_DocType_ID(C_DocType_ID);
								umMovement.setApprovalAmt(Env.ZERO);
								umMovement.setAD_Org_ID(AD_Org_ID);
								umMovement.setPOReference(DocumentNo);
								umMovement.setT_Requisition_ID(T_Requisition_ID);
								if (m_C_BPartner_ID > 1) {
									umMovement.setC_BPartner_ID(m_C_BPartner_ID);
								}
								
								// ============driver info								
								umMovement.setDriverHelper(driver);
								umMovement.setVehicleCapacity(Vcapacity);
								umMovement.setVehicle_Reg_No(regNo);
								umMovement.setVehicle_Type(type);
								umMovement.setMobileNumber(Mno);
								// =end

								isSavemMovement = umMovement.save();
								if (!isSavemMovement) {
									System.out.println("Movement not saved");
									is_save = false;

								} else {
									isSecondMovementCreated = true;
								}
							}
							if (is_save == true) {
								MMovementLineExt umMovementLine = null;
								if (m_qty.compareTo(Env.ZERO) == 1) {
									umMovementLine = new MMovementLineExt(umMovement);
									umMovementLine.setM_Product_ID(Req_M_Product_ID);
									umMovementLine.setM_Locator_ID(locatorTo_ID);
									umMovementLine.setM_AttributeSetInstance_ID(Produced_M_AttributeSetInstance_ID);
									umMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
									umMovementLine.setM_AttributeSetInstanceTo_ID(Produced_M_AttributeSetInstance_ID);
									umMovementLine.setMovementQty(m_qty);
									umMovementLine.setAD_Org_ID(AD_Org_ID);
									umMovementLine.setTargetQty(Env.ZERO);
									umMovementLine.setConfirmedQty(Env.ZERO);
									umMovementLine.setT_RequisitionLine_ID(T_RequisitionLine_ID);
									isSavemMovementLine = umMovementLine.save();
									if (!isSavemMovementLine) {
										System.out.println("MovementLine not saved");
										info = "MovementLine not saved";
										is_save = false;
									}else {
										
									}
								}
							}

						}
						
						//////////////////////////
						
						
						
						/////////////////////////
						
						
						
						
						
						if(is_save && isSecondMovementCreated && isMovementCreated) {
						
							X_T_RequisitionLine reqLine = new X_T_RequisitionLine(Env.getCtx(), T_RequisitionLine_ID, get_TrxName());
	
							BigDecimal rcvqty = reqLine.getTransferQty();
							rcvqty = rcvqty.add(m_qty);
	
							BigDecimal requestedQty = reqLine.getMovementQty();
							reqLine.setTransferQty(rcvqty);
							if (rcvqty.compareTo(requestedQty) == 0) {
								reqLine.setProcessed(true);
							}
							if (!reqLine.save()) {
								info = info + "Error :Client Not Updated t_requisitionline";
								is_save = false;// =====Added by shusmita on 2020-07-03
							}
						}
						
						////////////////////////////
						
					}
					///////////////////////////////////	
				
								
				// start processes
				if (mMovement != null && is_save == true ) {
					
					if(umMovement != null && is_save == true ) {
						mMovement.setRef_M_Movement_ID(umMovement.getM_Movement_ID());
						umMovement.setRef_M_Movement_ID(mMovement.getM_Movement_ID());
						if (!umMovement.save()) {
							is_save = false;
						}
					}

					/// ====save attachement
					if (m_attachment != null) {
						m_attachment.setRecord_ID(mMovement.getM_Movement_ID());
						if (!m_attachment.save()) {
							is_save = false;
							info = "Error :Attachment Not Saved";
						}
					} else {
						// m_attachment.delete(true);
						// m_attachment = null;
					}

					// end

					// 01 Sep 09
					if (isMovementCreated && is_save) {
						System.out.println("run process 1 start");
						String status = mMovement.completeIt();
						mMovement.setDocStatus(status);
						if (!mMovement.save()) {
							is_save = false;
						}
						System.out.println("run process 1 end\n\n\n\n\n\n======================================");

						isSave = true;
					} else {
						info = "Error :Movement Not Saved";
						isSave = false;
						is_save = false;
					}
				}
				System.out.println("WTradingMovement.java=====before commite 11");
				// before commit....checking....
				if (mMovement.isProcessed() && mMovement.getDocStatus().equals(mMovement.DOCSTATUS_Completed)
						&& is_save == true ) {
					moveDoc = mMovement.getDocumentNo();
					move_id = mMovement.getM_Movement_ID();
					//to_move_id = umMovement.getM_Movement_ID();
					if(umMovement != null && is_save == true ) {
						to_move_id= umMovement.getM_Movement_ID();
					}else {
						to_move_id= mMovement.getM_Movement_ID();
					}

					trx.commit();
					isSave = true;
					System.out.println("WTradingMovement.java=====commited 11");
					// String in="<font color=blue face=verdana>Make sure your printer is
					// ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					isSave = true;
					// boolean ask1=FDialog.ask(m_WindowNo, this, in);
					// if(ask1)
					// {
					// printReport(mMovement.getDocumentNo());
					// }
				} else {
					System.out.println("Product Movement is not saved ");
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";

				}
				
				}
			}

			// }
			else { // Transaction is not active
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
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			// No Production order created
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		} finally {
			if (trx != null)
				trx.close();
		}

	}
	
	private void save_Move_CBF() throws Exception {

		// get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		// Organization
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
		// int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();

		if (ad_warehouseTo_id <= 0)// less than or equl
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select warehouse for movement");
			return;
		} else {
			// M_WareHouseTo_ID = ad_warehouseTo_id;

		}
		if(!isSameWH) {
			getLocatorTo(ad_warehouseFrom_id, AD_Org_ID);
			if (locatorTo_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "There is no transit location for this organization");
				return;
	
			}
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

		String shortage_msg1="";
		boolean isInsufficient=false;
		//checking for shortage of current product
		shortage_msg1=isAvailableCurrentProducts();
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
			isInsufficient=true;
		}
		if(isInsufficient)
		{
			FDialog.error(m_WindowNo, form, "Error", shortage_msg1);
			isEntered = false;// 29 July 09
			return;
		}
		

		MMovementExt mMovement = null;
		MMovementExt umMovement = null;
		boolean isMovementCreated = false;
		boolean isSecondMovementCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalMovementQty = Env.ZERO;
		String productName = "";
		MProduct product1 = null;
		M_Movement_ID = 0; // 01Sep 09
		info="";
		// validations
		// if(!isSelectionSelected(CtCb)) {
		boolean isAtLeastOneSelected = false;
		BigDecimal totalRemainingQty = (BigDecimal) RemainingQtyField.getValue();
		
		BigDecimal totalConvertQty = Env.ZERO;
		X_T_RequisitionLine reqLine = new X_T_RequisitionLine(Env.getCtx(), T_RequisitionLine_ID, get_TrxName());
		
		HashMap moveMap = new HashMap(); // 12 Oct 09
		BigDecimal totalmoveQty = Env.ZERO;
				
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				
				isAtLeastOneSelected = true;
				
				Vector prLine = (Vector) productList.get(i);
				//int m_Product_ID = Integer.valueOf(prLine.get(3) + "").intValue();
				KeyNamePair pp=(KeyNamePair)prLine.get(1);
				int m_Product_ID  = (Integer) pp.getKey();		
				MProduct product = new MProduct(Env.getCtx(), m_Product_ID, null);
				int attr_ID = (Integer) m_attributesetInsList.get(i);
				BigDecimal availableQty = getAvailableQty(m_Product_ID, m_locatorfrom_id,attr_ID);
				WNumberEditor req_mov_Qty = (WNumberEditor) numberBox_move.get(i);
				BigDecimal movemntqty = (BigDecimal) req_mov_Qty.getValue();
				
				BigDecimal requestedqty = totalRemainingQty;

				
				if (movemntqty == null) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please give the movement quantity for " + product.getValue());
					isEntered = false;// 29 July 09
					return;
				}

				if (availableQty.compareTo(movemntqty) < 0) {
					FDialog.info(m_WindowNo, form,
							"The product quantity is not available.[" + product.getValue() + "]");
					isEntered = false;
					return;
				}
				if (movemntqty.compareTo(Env.ZERO) <= 0) {
					FDialog.info(m_WindowNo, form, "The product quantity is not available.");
					isEntered = false;
					return;
				}

				if (movemntqty.compareTo(totalRemainingQty) == 1) {
					FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal requestedqty .["
							+ product.getName() + "-" + product.getValue() + "" + "]");
					req_mov_Qty.setValue(Env.ZERO);
					isEntered = false;// 29 July 09
					return;
				}
				
				String sql = "Select M_Product_ID from  M_Product where reference_m_product ='"+reqLine.getM_Product().getValue()+"' "
							+ "    and M_Product_ID = "+m_Product_ID+" ";
				
				int existing_M_Product_ID = DB.getSQLValue(null, sql);
				
				
				if(existing_M_Product_ID != m_Product_ID ) {
					FDialog.error(m_WindowNo, form, "Error", "Product Not correct  .["
							+ product1.getName() + "-" + product.getValue() + "" + "]");
					isEntered = false;// 29 July 09
					return;							
				}
				
				
				int batch_ID = (Integer) m_batchList.get(i);
				BigDecimal availableQtyBtch = getAvailableQtyFromBatch(m_Product_ID, m_locatorfrom_id,attr_ID,batch_ID,AD_Org_ID);
				if (movemntqty.compareTo(availableQtyBtch) == 1) {
					FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal Available Qty .["
							+ product.getName() + "-" + product.getValue() + "" + "]");
					req_mov_Qty.setValue(Env.ZERO);
					isEntered = false;// 29 July 09
					return;
				}
										
				Vector v = new Vector();
				BigDecimal sumQty = Env.ZERO;
				BigDecimal qty2 = movemntqty;
				if (moveMap.containsKey("" + m_Product_ID)) {
					v = (Vector) moveMap.get("" + m_Product_ID);
					BigDecimal qty1 = Env.ZERO;
					qty1 = (BigDecimal) v.get(1);
					sumQty = qty1.add(qty2);
					v.set(1, sumQty);
				} else {
					sumQty = qty2;
					v.add(0, product.getValue());
					v.add(1, sumQty);
					moveMap.put("" + m_Product_ID, v);
				}
				
				
				String cat = m_CatList.get(i) + "";
				String uom = m_UOMList.get(i) + "";

				int precision = product.getC_UOM().getStdPrecision();
				movemntqty = movemntqty.setScale(precision, BigDecimal.ROUND_FLOOR);
				
				totalConvertQty = totalConvertQty.add(movemntqty);							
			}
		}
								
		// if no row selected
		if (!isAtLeastOneSelected) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			isEntered = false;// 29 July 09
			return;
		}
		
		if(totalConvertQty == null) {
			FDialog.error(m_WindowNo, form, "Error", "Movement qty not found.");
			isEntered = false;// 29 July 09
			return;				
		}
		if(totalConvertQty.compareTo(totalRemainingQty)  == 1) {
			FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal remaining qty."
					+ "\ntotalConvertQty "+totalConvertQty
					+ "\ntotalRemainingQty "+totalRemainingQty
					+ "");
			isEntered = false;// 29 July 09
			return;
		}
		 
		// if no row selected
		if (!isAtLeastOneSelected) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}
		 
		// start saving
		try {
			
			/*
			trx = Trx.get(Trx.createTrxName(trxName), true);
			System.out.println("WTradingMovement.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();
			System.out.println("IsTransaction Active: " + trx.isActive());
			*/
			
			trx = null;
			trx = Trx.get(Trx.createTrxName("TradingMove"), true);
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
				
				//set_TrxName(trx.getTrxName());
				
				M_Movement_ID = 0;
				String DocumentNo = "" ;
				
				boolean is_save = true;
				
				MProduction mp = null;
				int M_Production_ID = 0;
								
				//================merge 
				int Produced_M_AttributeSetInstance_ID = 0;
				m_qty = Env.ZERO;
				m_qty = totalConvertQty;
				boolean isProductionCreated = false;
				reservedset.clear();
				
				if(Req_M_Product_ID > 0) {
					
					MProduct producedProduct = new MProduct(Env.getCtx(), Req_M_Product_ID, get_TrxName());
					
					// ---produced product's attribute
					if(producedProduct.getM_AttributeSet_ID() > 0) {
						
						if (Produced_M_AttributeSetInstance_ID <= 0  && Req_M_Product_ID > 0) {

							String flock = ""+producedProduct.getValue();
							
							MAttributeSet mAttributeSet = producedProduct.getAttributeSet();
							String desc = flock;

							if (Produced_M_AttributeSetInstance_ID <= 0 && mAttributeSet != null) {

								// batchNo
								if (mAttributeSet.isGuaranteeDate()) {
									desc = desc + "_" + DateTrx.toString().substring(0, 10);

									MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0, get_TrxName());
									mAttributeSetInstance1.setDescription(desc);
									mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
									mAttributeSetInstance1.setGuaranteeDate(DateTrx);
									mAttributeSetInstance1.save();
									Produced_M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();
								}
							}
							if (Produced_M_AttributeSetInstance_ID <= 0) {
								info = " Produced Product's AttributeSetInstance Not found/Created";
								is_save = false;
							}
						}						
					}
					
										
					mp = new MProduction(Env.getCtx(), M_Production_ID, get_TrxName());
					String productionName = "TradingMeatConversion-" + now;
					mp.setName(productionName);
					mp.setMovementDate(DateTrx);
					mp.set_ValueOfColumn("IsCreated", true);
					mp.setAD_Org_ID(AD_Org_ID);
					mp.setIsUseProductionPlan(true);
					// mp.setIsCreated("Y");
					mp.setProductionQty(m_qty);
					mp.setDocAction(mp.DOCACTION_Complete);
					
					boolean isSaveProduction = mp.save();
					
					M_Production_ID = mp.getM_Production_ID();
					isProductionCreated = true;
					info = info + "Production Document NO: " + mp.getDocumentNo();
					if (!isSaveProduction) {
						info = "Error :Not Saved Production";
						is_save = false;
					} else {
						mp.setDescription(M_Production_ID + "[" + productionName + "]");
						if (!mp.save()) {
							is_save = false;
						}
					}
					
					int Line = 0;
					int lineCount =0;
					// save MProductionPlan
					int M_ProductionPlan_ID=0;
					int productionPlanLine = 0 ; 
					
					if (M_ProductionPlan_ID == 0 && is_save) {
						
						MProductionPlan mprodPlan = new MProductionPlan(Env.getCtx(), M_ProductionPlan_ID, get_TrxName());
						mprodPlan.setM_Production_ID(M_Production_ID);
						mprodPlan.setM_Product_ID(Req_M_Product_ID);
						mprodPlan.setM_Locator_ID(m_locatorfrom_id);
						mprodPlan.setProductionQty(m_qty);
						mprodPlan.setAD_Org_ID(AD_Org_ID);
						productionPlanLine = productionPlanLine + 10;
						mprodPlan.setLine(productionPlanLine);
						boolean isSaveProductionPlan = mprodPlan.save();
						if (isSaveProductionPlan == false) {
							info = "Error :Not Saved ProductionPlan";
							is_save = false;
						}
						M_ProductionPlan_ID = mprodPlan.getM_ProductionPlan_ID();
					}
					
					// save MProductionLine --Produced  product line 
					MProductionLine mprodLine = null;
					if (is_save && M_ProductionPlan_ID>1) {
						mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
						mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						mprodLine.setM_Production_ID(mp.getM_Production_ID());
						mprodLine.setM_Product_ID(Req_M_Product_ID);
						mprodLine.setM_Locator_ID(m_locatorfrom_id);
						mprodLine.setMovementQty(m_qty);
						mprodLine.setProcessed(false);
						mprodLine.setAD_Org_ID(AD_Org_ID);
						mprodLine.setDescription("M_Production_ID=" + M_Production_ID);
						mprodLine.setM_AttributeSetInstance_ID(Produced_M_AttributeSetInstance_ID); // 05 Apr 10
						Line = Line + 10;
						mprodLine.setLine(Line);
						if (!mprodLine.save()) {
							info = "Error :Not Saved ProductionLine";
							is_save = false;
						} 
					}
					
					//=============== consumed product line
					
					if (is_save && M_ProductionPlan_ID>1) {
						for (int i = 0; i < m_selectionList.size() && is_save; i++) {
							if (isSelectionSelected(m_selectionList.get(i))) {
															
								Vector prLine = (Vector) productList.get(i);
								KeyNamePair pp=(KeyNamePair)prLine.get(1);
								int m_Product_ID  = (Integer) pp.getKey();	
								MProduct product = new MProduct(Env.getCtx(), m_Product_ID, null);
								int attr_ID = (Integer) m_attributesetInsList.get(i);
								WNumberEditor req_mov_Qty = (WNumberEditor) numberBox_move.get(i);
								BigDecimal movemntqty = (BigDecimal) req_mov_Qty.getValue();
								
								int precision = product.getC_UOM().getStdPrecision();
								movemntqty = movemntqty.setScale(precision, BigDecimal.ROUND_FLOOR);
								
								////////////////////
								attributeset.clear();
								attributeset = product_AttributeIns_ID(product.getM_Product_ID(), get_TrxName()
										,m_locatorfrom_id );
								

								if(attributeset.size() <= 0) {
									is_save = false;
									info = info + "\n<font color=red size=3>"
											+ " Error : Inventory not found " 
											+ product.getValue()+"_"+product.getName()
											+ ".\n";
								}
								else {
									BigDecimal setqty = Env.ZERO;
									BigDecimal remqty = movemntqty ;
									Boolean isEnter = true;
									
									for (int j = 0; (j < attributeset.size()) && (isEnter == true) && is_save; j++) {
										Vector attributesetLine = (Vector) attributeset.get(j);
										String listProduct = String.valueOf(attributesetLine.get(3));
										int listProduct_ID = Integer.parseInt(listProduct);
										int M_AttributeSetInstance_ID = (Integer)attributesetLine.get(1);
	
										if(listProduct_ID != m_Product_ID )
											continue;
										
										BigDecimal lineqty = (BigDecimal) attributesetLine.get(2);
										
										//============reserved for other production in same trx
										BigDecimal reservedQty = Env.ZERO;
										for(int ll = 0 ; (ll < reservedset.size())&&(isEnter==true) && is_save ==true; ll++)
										{
											Vector reservedLine=(Vector)reservedset.get(ll);
											int productID = (Integer)reservedLine.get(3);
											int attributeID = (Integer)reservedLine.get(1);
											if(m_Product_ID == productID && M_AttributeSetInstance_ID == attributeID)
											{
												reservedQty = reservedQty.add((BigDecimal)reservedLine.get(2));
											}
											
										}
										
										if(reservedQty.compareTo(Env.ZERO) == 1)
										{
											lineqty = lineqty.subtract(reservedQty);
										}
										if(lineqty.compareTo(Env.ZERO) <= 0){
											continue;
										}
										
										
										if (remqty.compareTo(lineqty) == 1) {
											isEnter = true;
											setqty = lineqty;
											remqty = remqty.subtract(lineqty);
										} //
										else {
											isEnter = false;
											setqty = remqty;
											BigDecimal res = lineqty.subtract(remqty);
											if (res.compareTo(Env.ZERO) < 1) {
											}
											attributesetLine.set(2, res);
										} //
										
										if (setqty.compareTo(Env.ZERO) == 1) {
											
											
											//============reserved for other production in same trx
											Vector<Object> line_r = new Vector<Object>();
											
											line_r.add(M_Locator_ID);
											line_r.add(M_AttributeSetInstance_ID);
											line_r.add(setqty);
											line_r.add(m_Product_ID);
									
											System.out.println("order Product----------------------"+line_r);
											reservedset.add(line_r);
											//============reserved for other production in same trx
											
											mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
											mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
											mprodLine.setM_Production_ID(mp.getM_Production_ID());
											mprodLine.setM_Product_ID(m_Product_ID);
											mprodLine.setM_Locator_ID(m_locatorfrom_id);
											mprodLine.setMovementQty(setqty.negate());
											mprodLine.setProcessed(false);
											mprodLine.setAD_Org_ID(AD_Org_ID);
											mprodLine.setDescription("M_Production_ID=" + M_Production_ID); // Muntasim 21 May 09
											mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
											Line = Line + 10;
											mprodLine.setLine(Line);
											if (mprodLine.save()) {
												lineCount++;
											} else {
												info = "Error :Not Saved ProductionLine";
												is_save = false;
											}
										}
									}
									
									if(is_save){
										int batch_ID = (Integer) m_batchList.get(i);
										int batchln_ID = (Integer) m_batchlineList.get(i);
										
										//===entry into batch line
										X_M_BatchLine bln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
										bln.setM_Batch_ID(batch_ID);
										bln.setMovementQty(movemntqty);
										//bln.setQtyOnHand(movemntqty); //ask shohorab vaiya
										bln.setM_Product_ID(m_Product_ID);
										bln.setMovementDate(DateTrx);
										bln.setMoveProductType("MeatMove");
										bln.setM_AttributeSetInstance_ID(attr_ID);
										if(!bln.save()) {
											System.out.println("Batch Line not saved yyy");
											info = info + "\n<font color=red size=3>Error : Batch Line not saved "
													+ "\n Please Contact System Admin\n";
											is_save = false;
										}
										
										///=============update bacthline
										if(is_save) {
											X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), batchln_ID,get_TrxName());									
											batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(movemntqty));
											System.out.println("MeatMove: "+batchln.getQtyOnHand());
											if(!batchln.save()) {
												is_save = false;
												System.out.println("QtyOnhand not updated for Meat Product");
												info=info+" QtyOnhand not updated for Meat Product ";
											}
										}
										
										//end
									}
									
								}
								
								/*
								mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
								mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
								mprodLine.setM_Production_ID(mp.getM_Production_ID());
								mprodLine.setM_Product_ID(m_Product_ID);
								mprodLine.setM_Locator_ID(m_locatorfrom_id);
								mprodLine.setMovementQty(movemntqty.negate());
								mprodLine.setProcessed(false);
								mprodLine.setAD_Org_ID(AD_Org_ID);
								mprodLine.setDescription("M_Production_ID=" + M_Production_ID); // Muntasim 21 May 09
								mprodLine.setM_AttributeSetInstance_ID(attr_ID);
								Line = Line + 10;
								mprodLine.setLine(Line);
								if (mprodLine.save()) {
									lineCount++;
									
									int batch_ID = (Integer) m_batchList.get(i);
									int batchln_ID = (Integer) m_batchlineList.get(i);
									
									//===entry into batch line
									X_M_BatchLine bln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
									bln.setM_Batch_ID(batch_ID);
									bln.setMovementQty(movemntqty);
									bln.setQtyOnHand(movemntqty);
									bln.setM_Product_ID(m_Product_ID);
									bln.setMovementDate(DateTrx);
									bln.setMoveProductType("MeatMove");
									bln.setM_AttributeSetInstance_ID(attr_ID);
									if(!bln.save()) {
										System.out.println("Batch Line not saved yyy");
										info = info + "\n<font color=red size=3>Error : Batch Line not saved "
												+ "\n Please Contact System Admin\n";
										is_save = false;
									}
									
									///=============update bacthline
									if(is_save) {
										X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), batchln_ID,get_TrxName());									
										batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(movemntqty));
										System.out.println("meatQty: "+batchln.getQtyOnHand());
										if(!batchln.save()) {
											is_save = false;
											System.out.println("QtyOnhand not updated for Sale Product");
											info=info+" QtyOnhand not updated for Sale Product ";
										}
									}
									
									//end
									
									
								} else {
									info = "Error :Not Saved ProductionLine";
									is_save = false;
								}
								*/
								
							}
						}
					}
					
					//=================complete production
					if(mp != null && M_Production_ID > 0 && is_save ) {
						
						mp.setDocAction(mp.DOCACTION_Complete);
						boolean status = mp.processIt(mp.DOCACTION_Complete);
						if (status == false) {
							info = "Error:" + info + Msg.translate(ctx, mp.getProcessMsg());
							info = info + "<font color=red> Error :Production id:" + M_Production_ID
									+ " Not Saved.Plese Give entry Again.</font>";
							is_save = false;
						}
						if (!mp.save()) {
							is_save = false;
							info = "Error:" + info + Msg.translate(ctx, mp.getProcessMsg());
							info = info + "Error :Not Saved Production";
						}
					}
					
					//========================//move
					String descriptn = "";
					descriptn = (String) description.getValue();
					int C_DocType_ID = 0;
					
					if(is_save) {						
						//from move 
						mMovement = new MMovementExt(Env.getCtx(), 0, get_TrxName());
						mMovement.setDescription(descriptn+"\n\nM_Production_ID:"+M_Production_ID);
						C_DocType_ID = 1000022;// Material Movement
						mMovement.setMovementDate(DateTrx);
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						if (cbVat.isChecked()) {
							mMovement.setIsInTransit(true);
						}
						if (m_C_BPartner_ID > 1) {
							mMovement.setC_BPartner_ID(m_C_BPartner_ID);
						}
						
						mMovement.setT_Requisition_ID(T_Requisition_ID);

						// ============driver info
						String driver = DriverSearch.getValue();
						String Vcapacity = VSearch.getValue();
						String Mno = MobileSearch.getValue();
						String type = VtypeSearch.getValue();
						String regNo = RegNoSearch.getValue();
						mMovement.setDriverHelper(driver);
						mMovement.setVehicleCapacity(Vcapacity);
						mMovement.setVehicle_Reg_No(regNo);
						mMovement.setVehicle_Type(type);
						mMovement.setMobileNumber(Mno);
						// =end

						boolean isSavemMovement = mMovement.save();
						if (!isSavemMovement) {
							System.out.println("Movement not saved");
							is_save = false;
						} else {
							// 01 Sep 09
							M_Movement_ID = mMovement.get_ID();
							DocumentNo = mMovement.getDocumentNo();
						}
						info = info + "[MovementRef:" + mMovement.getDocumentNo() + "] \n";
						isMovementCreated = true;
						
						getLocatorTo(ad_warehouseFrom_id, AD_Org_ID);
						System.out.println(locatorTo_ID);
						int m_locatorFrom_id = m_locatorfrom_id;
						String mMovemenDocumentNo = "";
						if (mMovement != null) {
							mMovemenDocumentNo = mMovement.getDocumentNo();
						}
						
						MMovementLineExt mMovementLine = null;
						mMovementLine = new MMovementLineExt(mMovement);
						mMovementLine.setM_Product_ID(Req_M_Product_ID);
						mMovementLine.setM_Locator_ID(m_locatorFrom_id);

						mMovementLine.setM_AttributeSetInstance_ID(Produced_M_AttributeSetInstance_ID);
						if(isSameWH) {
							mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
						}else {
							mMovementLine.setM_LocatorTo_ID(locatorTo_ID);
						}
						mMovementLine.setM_AttributeSetInstanceTo_ID(Produced_M_AttributeSetInstance_ID);

						mMovementLine.setMovementQty(m_qty);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						mMovementLine.setTargetQty(Env.ZERO);
						mMovementLine.setConfirmedQty(Env.ZERO);
						mMovementLine.setT_RequisitionLine_ID(T_RequisitionLine_ID);
						boolean isSavemMovementLine = mMovementLine.save();
						if (!isSavemMovementLine) {
							System.out.println("MovementLine not saved");
							is_save = false;
						} else {
							
						}
						
						//to  move 
						// ===================second move================//
						if (is_save == true && !isSameWH  ) {
							if (!isSecondMovementCreated) {
								umMovement = new MMovementExt(Env.getCtx(), 0, get_TrxName());
								umMovement.setDescription(descriptn);
								C_DocType_ID = 1000022;// Material Movement
								umMovement.setMovementDate(DateTrx);
								umMovement.setC_DocType_ID(C_DocType_ID);
								umMovement.setApprovalAmt(Env.ZERO);
								umMovement.setAD_Org_ID(AD_Org_ID);
								umMovement.setPOReference(DocumentNo);
								umMovement.setT_Requisition_ID(T_Requisition_ID);
								if (m_C_BPartner_ID > 1) {
									umMovement.setC_BPartner_ID(m_C_BPartner_ID);
								}
								
								// ============driver info								
								umMovement.setDriverHelper(driver);
								umMovement.setVehicleCapacity(Vcapacity);
								umMovement.setVehicle_Reg_No(regNo);
								umMovement.setVehicle_Type(type);
								umMovement.setMobileNumber(Mno);
								// =end

								isSavemMovement = umMovement.save();
								if (!isSavemMovement) {
									System.out.println("Movement not saved");
									is_save = false;

								} else {
									isSecondMovementCreated = true;
								}
							}
							if (is_save == true) {
								MMovementLineExt umMovementLine = null;
								if (m_qty.compareTo(Env.ZERO) == 1) {
									umMovementLine = new MMovementLineExt(umMovement);
									umMovementLine.setM_Product_ID(Req_M_Product_ID);
									umMovementLine.setM_Locator_ID(locatorTo_ID);
									umMovementLine.setM_AttributeSetInstance_ID(Produced_M_AttributeSetInstance_ID);
									umMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
									umMovementLine.setM_AttributeSetInstanceTo_ID(Produced_M_AttributeSetInstance_ID);
									umMovementLine.setMovementQty(m_qty);
									umMovementLine.setAD_Org_ID(AD_Org_ID);
									umMovementLine.setTargetQty(Env.ZERO);
									umMovementLine.setConfirmedQty(Env.ZERO);
									umMovementLine.setT_RequisitionLine_ID(T_RequisitionLine_ID);
									isSavemMovementLine = umMovementLine.save();
									if (!isSavemMovementLine) {
										System.out.println("MovementLine not saved");
										info = "MovementLine not saved";
										is_save = false;
									}else {
										
									}
								}
							}

						}
						
						//////////////////////////
						/////////////////////////
						
						if(is_save && isSecondMovementCreated && isMovementCreated) {
						
							reqLine = new X_T_RequisitionLine(Env.getCtx(), T_RequisitionLine_ID, get_TrxName());
	
							BigDecimal rcvqty = reqLine.getTransferQty();
							rcvqty = rcvqty.add(m_qty);
	
							BigDecimal requestedQty = reqLine.getMovementQty();
							reqLine.setTransferQty(rcvqty);
							if (rcvqty.compareTo(requestedQty) == 0) {
								reqLine.setProcessed(true);
							}
							if (!reqLine.save()) {
								info = info + "Error :Client Not Updated t_requisitionline";
								is_save = false;// =====Added by shusmita on 2020-07-03
							}
						}
						
						////////////////////////////
						
					}
					///////////////////////////////////	
				
								
				// start processes
				if (mMovement != null && is_save == true ) {
					
					if(umMovement != null && is_save == true ) {
						mMovement.setRef_M_Movement_ID(umMovement.getM_Movement_ID());
						umMovement.setRef_M_Movement_ID(mMovement.getM_Movement_ID());
						if (!umMovement.save()) {
							is_save = false;
						}
					}

					/// ====save attachement
					if (m_attachment != null) {
						m_attachment.setRecord_ID(mMovement.getM_Movement_ID());
						if (!m_attachment.save()) {
							is_save = false;
							info = "Error :Attachment Not Saved";
						}
					} else {
						// m_attachment.delete(true);
						// m_attachment = null;
					}

					// end

					// 01 Sep 09
					if (isMovementCreated && is_save) {
						System.out.println("run process 1 start");
						String status = mMovement.completeIt();
						mMovement.setDocStatus(status);
						if (!mMovement.save()) {
							is_save = false;
						}
						System.out.println("run process 1 end\n\n\n\n\n\n======================================");

						isSave = true;
					} else {
						info = "Error :Movement Not Saved";
						isSave = false;
						is_save = false;
					}
				}
				System.out.println("WTradingMovement.java=====before commite 11");
				// before commit....checking....
				if (mMovement.isProcessed() && mMovement.getDocStatus().equals(mMovement.DOCSTATUS_Completed)
						&& is_save == true ) {
					moveDoc = mMovement.getDocumentNo();
					move_id = mMovement.getM_Movement_ID();
					//to_move_id = umMovement.getM_Movement_ID();
					if(umMovement != null && is_save == true ) {
						to_move_id= umMovement.getM_Movement_ID();
					}else {
						to_move_id= mMovement.getM_Movement_ID();
					}

					trx.commit();
					isSave = true;
					System.out.println("WTradingMovement.java=====commited 11");
					// String in="<font color=blue face=verdana>Make sure your printer is
					// ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					isSave = true;
					// boolean ask1=FDialog.ask(m_WindowNo, this, in);
					// if(ask1)
					// {
					// printReport(mMovement.getDocumentNo());
					// }
				} else {
					System.out.println("Product Movement is not saved ");
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";

				}
				
				}
			}

			// }
			else { // Transaction is not active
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
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			// No Production order created
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		} finally {
			if (trx != null)
				trx.close();
		}

	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	// public boolean printReport(String documentno) {
	public boolean printReport(int M_Movement_ID) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
		// + "WHERE Name='KFI Challan Report' ";
				+ "WHERE Name='Stock Transfer Challan Print Format' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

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
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocNO");
			// para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			// para.setP_String(documentno);
			// para.setInfo(documentno);
			// para.setP_String(documentno);
			// para.setInfo(M_Movement_ID);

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
		m_pi.setRecord_ID(M_Movement_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	int m_C_BPartner_ID = 0;

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		// System.out.println("name::"+name);
		if (value == null) {
			// AD_Org_ID=0;
		}
		/*
		 * if (name.equals("C_BPartner_ID")) { bpartnerSearch.setValue(value); if(value
		 * !=null) { m_C_BPartner_ID = ((Integer)value).intValue(); }
		 * 
		 * if(m_C_BPartner_ID>0) {
		 * 
		 * loadBatch(); return; }else { //error BatchField.removeAllItems(); } }
		 */
		else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
					/*
					 * KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
					 * wareHouseField.removeAllItems(); locatorField.removeAllItems(); dispose();
					 * for (int i = 0; i < keyNamePair.length; i++) {
					 * wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					 * //moveWarehouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]); }
					 */

				} else {
					// AD_Org_ID=0;
				}
			} else if (((String) name).equals("M_Warehouse_ID")) {

				ad_warehouseTo_id = Integer.parseInt(("" + value));

				if (ad_warehouseTo_id > 0) {
					KeyNamePair[] keyNamePair = getLocators("" + ad_warehouseTo_id);
					locatorToField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						locatorToField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}

			}
		}
		if (name.equals("productMoveAmt")) {
			Object source = e.getSource();
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					Vector prLine = (Vector) productList.get(i);

					WNumberEditor req_mov_Qty = (WNumberEditor) numberBox_move.get(i);
					WNumberEditor num = (WNumberEditor) source;

					System.out.println(num.getComponent() + " " + req_mov_Qty.getComponent());

					if (num.getComponent() == req_mov_Qty.getComponent()) {
						
						BigDecimal remainingQty = (BigDecimal) RemainingQtyField.getValue();
						
						int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
						MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
						
						BigDecimal req_movementQty = (BigDecimal) req_mov_Qty.getValue();
						int attr_ID = (Integer) m_attributesetInsList.get(i);
						BigDecimal m_AvlQty = getAvailableQty(M_Product_ID1, m_locatorfrom_id, attr_ID);
						
						int precision = product1.getC_UOM().getStdPrecision();
						// movementQty=movementQty.setScale(precision,BigDecimal.ROUND_FLOOR );
						req_movementQty = req_movementQty.setScale(precision, BigDecimal.ROUND_FLOOR);

						// mov_Qty.setValue(movementQty);
						req_mov_Qty.setValue(req_movementQty);

						if (req_movementQty == null) {
							FDialog.error(m_WindowNo, form, "Error", "Please give the movement quantity");
							req_mov_Qty.setValue(Env.ZERO);
							isEntered = false;// 29 July 09
							return;
						}
						if (req_movementQty.compareTo(remainingQty) == 1) {
							FDialog.error(m_WindowNo, form, "Error",
									"Movement qty must be less than/equal Remaining qty .[" + product1.getName() + "-"
											+ product1.getValue() + "" + "]");
							req_mov_Qty.setValue(Env.ZERO);
							isEntered = false;// 29 July 09
							return;
						}
						
						if(isCBF) {
							 int batch_ID = (Integer) m_batchList.get(i);
							 m_AvlQty = getAvailableQtyFromBatch(M_Product_ID1, m_locatorfrom_id,attr_ID,batch_ID,AD_Org_ID);
							
						}
						
						if (req_movementQty.compareTo(m_AvlQty) == 1) {
							FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal avlQty .["
									+ product1.getName() + "-" + product1.getValue() + "" + "]");
							req_mov_Qty.setValue(Env.ZERO);
							isEntered = false;// 29 July 09
							return;
						}
						if (req_movementQty.compareTo(Env.ZERO) <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Movement qty can not be less than/equal Zero .["
									+ product1.getName() + "-" + product1.getValue() + "" + "]");

							req_mov_Qty.setValue(Env.ZERO);
							isEntered = false;// 29 July 09
							return;
						}
						 
						req_mov_Qty.setValue(req_movementQty);
					}

				}
			}
		}
		if (name.equals("DateFrom") || name.equals("DateTo")) {
			if (isSelectionSelected(CtCb)) {

			} else {
				if (isSelectionSelected(dateRangecb)) {
					createMainPanel_all();
					enableOK();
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
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				isCreated = true;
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

		// ===for bird
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		MProduct prod = new MProduct(Env.getCtx(), m_pro_ID, get_TrxName());
		String category = "";
		String datecheck = "";
		if (prod.getM_Product_Category().getM_Product_Category_Parent_ID() > 0) {
			category = (prod.getM_Product_Category().getM_Product_Category_Parent()).getName();
			if (category.equals("Bird") || category.equals("DOC")) {
				datecheck = " AND LENGTH(split_part(asi.description,'_',7)) =10 "
						+ " AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') = " + "to_date('"
						+ DateTrx.toString().substring(0, 10) + "','YYYY-MM-DD') ";
			}
		}
		if (prod.getM_AttributeSet_ID() > 0) {
			datecheck = datecheck + " and s.M_AttributeSetInstance_ID > 0 ";
		}
		// end
		sql = new StringBuffer("");
		sql.append("SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, " +
		// "coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// end) ,0) AS QtyAvailable " + //blocked on 25-04-2019
				"coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  " + // ====added on 25-04-2019 by Shusmita
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ "WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id + " and s.M_locator_ID = "
				+ m_locatorfrom_id + datecheck +
				// " and s.M_AttributeSetInstance_ID > 0 "+ //--Ayesha
				// " and s.qtyonhand!=0 "+
				"  and s.qtyonhand > 0 " +

				" group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
				+ "order by asi.guaranteedate");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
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
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		if (category.equals("Bird") || category.equals("DOC")) {

			datecheck = " AND LENGTH(split_part(asi.description,'_',2)) =10 " // std cost
					+ " AND to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD') = " + "to_date('"
					+ DateTrx.toString().substring(0, 10) + "','YYYY-MM-DD') ";

			if (prod.getM_AttributeSet_ID() > 0) {
				datecheck = datecheck + " and s.M_AttributeSetInstance_ID > 0 ";
			}
			// end
			sql = new StringBuffer("");
			sql.append("SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, " +
			// "coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
			// end) ,0) AS QtyAvailable " + //blocked on 25-04-2019
					"coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  " + // ====added on 25-04-2019 by Shusmita
					"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)"
					+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
					+ "WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID
					+ " AND s.M_Product_ID =" + m_pro_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id
					+ " and s.M_locator_ID = " + m_locatorfrom_id + datecheck +
					// " and s.M_AttributeSetInstance_ID > 0 "+ //--Ayesha
					// " and s.qtyonhand!=0 "+
					"  and s.qtyonhand > 0 " +

					" group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
					+ "order by asi.guaranteedate");

			System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
			log.fine("InvSQL=" + sql.toString());
			conf = false;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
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
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return data;

	}

	private void getLocatorTo(int warehouse_id, int AD_Org_ID) {
		// String sql = "" +"select m_locator_id from m_locator where
		// m_warehouse_id="+warehouse_id;

		String sql = " " + " SELECT loc.m_locator_id,loc.value  from m_locator as loc "
				+ " join m_warehouse as warehouse on (warehouse.m_warehouse_id = loc.m_warehouse_id) " +
				// " where loc.isActive='Y' AND warehouse.isintransit = 'Y' and
				// warehouse.ad_org_id = '"+AD_Org_ID+"'"+
				" where loc.isActive='Y' AND loc.isintransit = 'Y' and warehouse.ad_org_id = '" + AD_Org_ID + "' "
				+ " and warehouse.m_warehouse_id = " + warehouse_id + " order by loc.value";
		System.out.println(sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				locatorTo_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
	}

	// --------------Ayesha
	protected void printMovementFrom(int M_Movement_ID) {
		if (M_Movement_ID != 0) {
			// System.out.println("Shipment no["+documentNo+"]printed");
			ReportCtl.startDocumentPrint(ReportEngine.MOVEMENT, M_Movement_ID, false);
		} else {
			System.out.println("#######################################################Not printed");
		}

	}

	protected void printMovementTo(int M_Movement_ID) {
		if (M_Movement_ID != 0) {
			// System.out.println("Shipment no["+documentNo+"]printed");
			ReportCtl.startDocumentPrint(ReportEngine.MOVEMENT, M_Movement_ID, false);
		} else {
			System.out.println("#######################################################Not printed");
		}

	}

	private KeyNamePair[] getAttribfrom(int M_Product_ID) {

		ArrayList data = new ArrayList();
		String sql = "";
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1 = "";

		BigDecimal zero = Env.ZERO;

		sql = "SELECT asi.M_AttributeSetInstance_ID, asi.description " +
		// "coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// end) ,0) AS QtyAvailable " + //blocked on 25-04-2019
		// "coalesce(sum(s.qtyonhand),0) AS QtyAvailable " + //====added on 25-04-2019
		// by Shusmita
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ "WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ M_Product_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id + " and s.M_locator_ID = "
				+ m_locatorfrom_id +
				// " and asi.M_AttributeSetInstance_ID!=0"+ //--Ayesha
				"  and s.qtyonhand >0  and asi.M_AttributeSetInstance_ID >0 "
				+ " group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
				+ "order by asi.guaranteedate";

		System.out.println("Attributesetinstance sql.toString()$$$$$$$$$$$$::" + sql.toString());
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getProduct() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		ArrayList data = new ArrayList();
		String sql = "SELECT Distinct " + " s.M_Product_ID,p.Value ||'-'||p.Name as prod " + // 1,2,3
		// " s.M_Locator_ID, "+// 4
		// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// - s.qtyreserved end,0)) AS QtyAvailable" + //5 19 Nov 09
		// " sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + //added on 25-04-2019 by
		// Shusmita
		// " ,row_number() over(order by p.Value) as row" +
				" FROM M_StorageOnHand s" + " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
				+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)" + " WHERE "
				+ " s.AD_Org_ID=" + AD_Org_ID + " AND l.m_warehouse_id=" + ad_warehouseFrom_id + " AND s.AD_Client_ID="
				+ AD_Client_ID + "" + " and s.m_locator_id = " + m_locatorfrom_id + " and (cc.m_product_category_id = "
				+ M_Product_Category_ID
				+ " or cc.m_product_category_id in (select m_product_category_id from m_product_category where m_product_category_id in(WITH RECURSIVE included_product_parentinfo(m_product_category_id, m_product_category_parent_id) AS ( "
				+ " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE (m_product_category_id = "
				+ M_Product_Category_ID + " or " + M_Product_Category_ID + " is null) "
				+ " UNION SELECT org.m_product_category_id, org.m_product_category_parent_id"
				+ " FROM included_product_parentinfo orgr, m_product_category org "
				+ " WHERE orgr.m_product_category_id = org.m_product_category_parent_id) "
				+ " SELECT m_product_category_id " + " FROM included_product_parentinfo) " + " ))"
				+ " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" + " HAVING sum (s.QtyOnHand) > 0" + // sum
																												// (s.QtyOnHand-s.QtyReserved)
				" order by prod";
		System.out.println("productSql sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("ProductSQL=" + sql.toString());
		return DB.getKeyNamePairs(sql, true);
	}

	private void createMainPanel_all() {
		// log.config(": " + m_product);
		form.getChildren().clear();

		m_selectionList.clear();
		numberBox.clear();
		numberBox_move.clear();
		rcvList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_CatList.clear();
		m_UOMList.clear();
		requisitionLineList.clear();
		m_attributesetInsFromList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();
		
		m_batchList.clear();
		m_batchlineList.clear();
		
		form.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("height:43%; width:100%;position:absolute; overflow:auto");
		
		form.appendChild(grpSelectProd);
		grpSelectProd.setStyle("height:45%; width:100%; top: 43.5%; position:absolute; overflow:auto");

		confirmPanel.setStyle("height:3%; width:15%;position:absolute; left:84%;top:92%; overflow:auto");

		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products Selection"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && m_locatorfrom_id > 0) {
				
				if(isCBF) {
					addProductLines_cbf();
				}else {
					addProductLines_all();
				}
				
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	private void addProductLines_cbf() {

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
		
		productList.clear();
		productList =  getMeatFromBatch(AD_Org_ID,m_locatorfrom_id);
		
		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();
		
			Label t = new Label("Select");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);
			
			t = new Label("Farmer");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);
						
			t = new Label("Batch");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);
						
			t = new Label("Product Category");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Product");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			// -----Ayesha
			t = new Label("Product UOM");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);
			// -Ayesha
			
			t = new Label("Available Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);
			
			t = new Label("Movement Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:200px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addProductLine_cbf(productLine);
			}
			
			if (ad_warehouseTo_id > 0) {
				MWarehouse warehouse = new MWarehouse(Env.getCtx(), ad_warehouseTo_id, null);
				moveWarehousetoLabel.setValue(warehouse.getName());
				System.out.println(warehouse.getName() + " " + warehouse.getValue());
			}
		}
	}

	private ArrayList getMeatFromBatch(int aD_Org_ID, int m_locatorfrom_id) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Timestamp fromDateTrx = (Timestamp) fromDateField.getValue();
		Timestamp toDateTrx = (Timestamp) toDateField.getValue();
		String dateQueryExt = "";
		if (dateRangecb.isChecked()) {
			dateQueryExt = " " + " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))>="
					+ DB.TO_DATE(fromDateTrx) + " AND TRUNC(to_date(split_part(asi.description,'_',8),'yyyy-mm-dd'))<="
					+ DB.TO_DATE(toDateTrx);
		}
		
		String sqlExt = "";
	//	if(Req_M_Product_ID> 0) {
			MProduct product = new MProduct(Env.getCtx(), Req_M_Product_ID, null);
			sqlExt=sqlExt+" and p.reference_m_product = '"+product.getValue()+"' " ;
			
	//	}
				
		sql = new StringBuffer("");
		sql.append("select max(mb.M_Product_ID) , max(p.Value), max(p.Name), 0\n"
				+ " ,coalesce(sum(mb.QtyOnHand),0), row_number() over(order by p.Value) as row\n"
				+ "				  ,cc.name, '' , 0	\n"
				+ " 		,max(mb.M_BatchLine_ID), max(mb.M_Batch_ID) \n"
				+ "	, max(mb2.value)\n"
				+ "from 	m_batchline mb \n"
				+ "		join m_batch mb2 on(mb.m_batch_id = mb2.m_batch_id)\n"
				+ "		jOIN M_Product p ON (mb.M_Product_ID=p.M_Product_ID)\n"
				+ "		join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID)\n"
				+ "where  	mb2.AD_Org_ID=  "+aD_Org_ID+"  \n"
				+ "		AND mb2.AD_Client_ID=  "+AD_Client_ID+"  \n"
				+ "		and mb.MoveProductType = 'Meat' "
				+sqlExt
				);

		sql = sql.append("group by mb.M_Product_ID  ,cc.name, p.Value ,mb.M_Batch_ID\n"
				+ " having sum(mb.QtyOnHand) > 0 "
				);

		System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {

				BigDecimal availableQty = rs.getBigDecimal(5);
				availableQty = availableQty.setScale(3, BigDecimal.ROUND_DOWN);

				if (availableQty.compareTo(Env.ZERO) <= 0) {
					continue;
				}

				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(availableQty); // 3-Qty available //================line2[available qty]
				line.add(rs.getInt(6));
				line.add(rs.getString(7));
				line.add(rs.getString(8));
				line.add(rs.getInt(9));
				
				line.add(rs.getInt(10));
				line.add(rs.getInt(11)); //batch _ID
				line.add(rs.getString(12));
				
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
	
	private void addProductLine_cbf( Vector productLine ) {
		
		
		int productId = 0;		
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId = (Integer) pp.getKey();		
		MProduct product = new MProduct(Env.getCtx(), productId, null);
				
		String cat = productLine.get(4) + "";
		String uom = product.getUOMSymbol();

		if (product == null)
			return;
		
		BigDecimal mvQty = (BigDecimal) productLine.get(2);		
		String attrfrom = ""+productLine.get(5);
		int attr_ID = (Integer)productLine.get(6);	
		BigDecimal storageQty = getAvailableQty(productId, m_locatorfrom_id,attr_ID);
				
		BigDecimal availableQty = (BigDecimal) productLine.get(2);	
		
		int batch_ID = (Integer)productLine.get(8);	
		int batchline_ID = (Integer)productLine.get(7);	
		String batchVal = ""+productLine.get(9);

		availableQty.setScale(3, BigDecimal.ROUND_DOWN);
		String available_qty = availableQty.toString();
		System.out.println(available_qty);
		availableQty = new BigDecimal(available_qty);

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
		
		String aa ="";
		
		Label t= new Label();
		
		if(batch_ID > 0) {
			X_M_Batch batch = new X_M_Batch(Env.getCtx(), batch_ID, null);
			aa = batch.getC_BPartner().getName();			
		}else {
			aa ="";
		}
		
		t.setValue(aa);
		productRow.appendCellChild(t, 1);
		
		aa =""+batchVal;
		t= new Label();
		t.setValue(aa);
		productRow.appendCellChild(t, 1);
			
		// add product Name
		Label lcat = new Label(cat);
		productRow.appendCellChild(lcat, 1);

		Label label = new Label(product.getValue() + "-" + product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

		Label luom = new Label(uom);
		productRow.appendCellChild(luom, 1);

		m_CatList.add(cat);
		m_UOMList.add(uom);
		m_attributesetInsList.add(attr_ID);
		
		m_batchlineList.add(batchline_ID);
		m_batchList.add(batch_ID)	;	
		
		t = new Label(attrfrom);
		t.setTooltiptext(""+attr_ID);
		//productRow.appendCellChild(t, 3);
				
		Label labelAvailableQty = new Label(available_qty);
		productRow.appendCellChild(labelAvailableQty, 1);
		m_AvlQtyList.add(available_qty);

		WNumberEditor movQty1 = new WNumberEditor("productMoveAmt", false, false, true, DisplayType.Quantity, "");
		movQty1.setReadWrite(false);
		productRow.appendCellChild(movQty1.getComponent(), 1);
		movQty1.setValue(Env.ZERO);
		movQty1.addValueChangeListener(this);
		numberBox_move.add(movQty1);

		if (availableQty.signum() != 1) {
			cb.setEnabled(false);
			movQty1.setReadWrite(false);
		}

	} // addDisplay

	public void addProductLines_all() {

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
		
		productList.clear();
		productList =  getProductListWithOutAttribute(AD_Org_ID,m_locatorfrom_id);
		
		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();

			Label t = new Label("Select");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Product Category");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			t = new Label("Product");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 2);

			// -----Ayesha
			t = new Label("Product UOM");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);
			// -Ayesha

			t = new Label("AttribFrom");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,3);

			t = new Label("Available Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);
			
			t = new Label("Movement Quantity");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t, 1);

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:200px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			
			BigDecimal total_AvlQty = Env.ZERO;
			
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addProductLine_all(productLine);
			}
			
			if (ad_warehouseTo_id > 0) {
				MWarehouse warehouse = new MWarehouse(Env.getCtx(), ad_warehouseTo_id, null);
				moveWarehousetoLabel.setValue(warehouse.getName());
				System.out.println(warehouse.getName() + " " + warehouse.getValue());
			}
		}
	} // addBOMLines

	String documentno = "";
	ArrayList data = new ArrayList();

	private ArrayList getProductListFromRequistion() {
		ad_warehouseTo_id=0;
		documentno = movementSearch.getValue();
		T_Requisition_ID =0;
		 Req_M_Product_ID = 0; 
		BigDecimal zero = Env.ZERO;
		data.clear();
		StringBuffer sql = new StringBuffer("");
		sql.append(
				" select m.M_Warehouse_ID, p.value, p.name, p.m_product_ID, ml.movementqty, ml.T_RequisitionLine_ID, 0,"
						+ " cc.name, ml.transferqty,ml.T_Requisition_ID \n" 
						+ " from T_RequisitionLine ml  \n"
						+ " JOIN T_Requisition m ON (m.T_Requisition_ID=ml.T_Requisition_ID)   \n"
						+ " JOIN m_product p ON (ml.m_product_ID=p.m_product_ID)  \n"
						+ " join m_product_category cc  ON (cc.m_product_category_ID=p.m_product_category_ID) "
						+ " where  m.isactive='Y' and m.AD_Client_ID= " + AD_Client_ID + " and m.docstatus='DR' "
						+ " and m.Record_Type = 'TradingRequisition' "
						+ " and  m.documentno='" + documentno + "'" + " and ml.processed='N' "
						+ " and ( m.M_Batch_ID <= 0 or m.M_Batch_ID is null ) "
						+ " ");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int l = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getInt(4));
				line.add(rs.getBigDecimal(5));
				line.add(rs.getInt(6));
				line.add(rs.getInt(7));
				line.add(rs.getString(8));
				line.add(rs.getBigDecimal(9));
				M_Batch_ID = rs.getInt(7);
				ad_warehouseTo_id = rs.getInt(1);
				T_Requisition_ID= rs.getInt(10);
				
				System.out.println("movement Product----------------------" + line);
				data.add(line);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
	}

	private void addProductLine_all(Vector productLine) {
		int productId = 0;
		
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId = (Integer) pp.getKey();		
		MProduct product = new MProduct(Env.getCtx(), productId, null);
		
		
		String cat = productLine.get(4) + "";
		String uom = product.getUOMSymbol();

		if (product == null)
			return;
		
		BigDecimal mvQty = (BigDecimal) productLine.get(2);		
		String attrfrom = ""+productLine.get(5);
		int attr_ID = (Integer)productLine.get(6);	
		BigDecimal availableQty = getAvailableQty(productId, m_locatorfrom_id,attr_ID);

		addDisplay_all(product, availableQty, mvQty, uom, cat,attrfrom , attr_ID);
	} // addProductLine

	// private void addDisplay (MProduct product,BigDecimal availableQty,Integer
	// row)
	private void addDisplay_all(MProduct product, BigDecimal availableQty, BigDecimal mvQty, String uom, String cat,
			 String attrfrom, int attr_ID) {

		availableQty.setScale(3, BigDecimal.ROUND_DOWN);
		String available_qty = availableQty.toString();
		System.out.println(available_qty);
		availableQty = new BigDecimal(available_qty);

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
		Label lcat = new Label(cat);
		productRow.appendCellChild(lcat, 1);

		Label label = new Label(product.getValue() + "-" + product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

		Label luom = new Label(uom);
		productRow.appendCellChild(luom, 1);

		m_CatList.add(cat);
		m_UOMList.add(uom);
		m_attributesetInsList.add(attr_ID);
		
		Label t = new Label(attrfrom);
		t.setTooltiptext(""+attr_ID);
		productRow.appendCellChild(t, 3);
				
		Label labelAvailableQty = new Label(available_qty);
		productRow.appendCellChild(labelAvailableQty, 1);
		m_AvlQtyList.add(available_qty);

		WNumberEditor movQty1 = new WNumberEditor("productMoveAmt", false, false, true, DisplayType.Quantity, "");
		movQty1.setReadWrite(false);
		productRow.appendCellChild(movQty1.getComponent(), 1);
		movQty1.setValue(Env.ZERO);
		movQty1.addValueChangeListener(this);
		numberBox_move.add(movQty1);

		if (availableQty.signum() != 1) {
			cb.setEnabled(false);
			movQty1.setReadWrite(false);
		}
		

		m_batchList.add(0);
		m_batchlineList.add(0);
		

	} // addDisplay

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
				+ "WHERE b.C_BPartner_ID=" + m_C_BPartner_ID + " AND b.isclosed ='N' " + " ORDER BY b.Value"; // 17 June
																												// 09
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}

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

	/**
	 * Get Array of getBPartners
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getBPartners(int m_warehouse_ID) {

		KeyNamePair[] bpFieldPair = null;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add(new KeyNamePair(-1, " "));

		String sql = " select distinct bp.c_bpartner_ID,( bp.value||'-'||bp.name ) " + " from m_batch mb "
				+ " join c_bpartner bp on(bp.c_bpartner_id = mb.c_bpartner_id) "
				+ " where mb.ad_org_ID = (select ad_org_id from m_warehouse where m_warehouse_ID =" + m_warehouse_ID
				+ ")";

		// System.out.println("sql"+sql);
		// return DB.getKeyNamePairs(sql, true);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				list11.add(new KeyNamePair(rs.getInt(1), rs.getString(2)));

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
		list11.toArray(retValue11);
		bpFieldPair = retValue11;
		// System.out.println("data::"+data);
		return bpFieldPair;

	} // getWareHouses
	// ===============new attribute

	public int getAttribSetInstanceId(int M_Product_ID, String attributesetInstanceFrom, Timestamp DateTrx,
			int M_AttributeSetInstance_ID) {

		int M_AttributeSet_ID = 0;
		int MAttributeSetInstance_ID = 0;
		ArrayList attribUse = new ArrayList();
		MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
		// System.out.println("bproduct*************productName"+bproduct.getName()+"attributesetInstanceFrom::::::::"+attributesetInstanceFrom);
		String firstVal = "";
		String anotherVal = "";
		MAttributeSet mAttributeSet1 = bproduct.getAttributeSet();

		if (mAttributeSet1 != null && M_AttributeSetInstance_ID > 0 && mAttributeSet1.isGuaranteeDate()) {

			StringTokenizer st = new StringTokenizer(attributesetInstanceFrom, "_");
			int count = 0;
			String flock = "";
			while (st.hasMoreTokens()) {
				if (count == 0) {
					flock = st.nextToken();
					count++;
					break;
				}
			}
			X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, null);

			String desc = batch.getValue();
					//flock;
			desc = desc + "_" + DateTrx.toString().substring(0, 10);

			MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(ctx, 0, get_TrxName());
			mAttributeSetInstance.setDescription(desc);
			mAttributeSetInstance.setMAttributeSet(mAttributeSet1);
			mAttributeSetInstance.setGuaranteeDate(DateTrx);
			mAttributeSetInstance.setAD_Org_ID(AD_Org_ID);
			// Rifat End
			if (mAttributeSetInstance.save()) {
				MAttributeSetInstance_ID = mAttributeSetInstance.getM_AttributeSetInstance_ID();
			} else {
				MAttributeSetInstance_ID = 0;
			}

		} else {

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
//						System.out.println("-----d----firstVal::count="+count+"--"+firstVal);
				}

//					System.out.println("-----e----firstVal::count="+count+"--"+firstVal);

				// System.out.println("-----mAttributeSet1::"+mAttributeSet1+"--mAttributeSet1.isMandatoryAlways()::"+mAttributeSet1.isMandatoryAlways()+"mAttributeSet1.isInstanceAttribute()::"+mAttributeSet1.isInstanceAttribute()+"mAttributeSet1name::"+mAttributeSet1.getName());

				if (mAttributeSet1 != null && mAttributeSet1.isMandatoryAlways()
						&& mAttributeSet1.isInstanceAttribute()) {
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

									String hatch_date = DateTrx.toString().substring(0, 10);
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
		}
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
	
	private int checkbatchline( int m_Product_ID, int m_Batch_ID, String trxName) {
		int M_BatchLine_ID=0;		
		
		String sql=
			       " SELECT M_BatchLine_ID " //M_AttributeSetInstanceTo_ID "
			      +" FROM "
			      +" M_BatchLine b "		     
			      +" WHERE "//b.isclosed = 'N' "
			    //  + " AND"
			      + "  M_Batch_ID = "+m_Batch_ID+""
			      		+ " AND moveproducttype = 'Bird'  and M_Product_ID = "+m_Product_ID;
			      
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
		
		String sql=  "select distinct(M_Product_ID) from  "+
				" m_movementline ml"+
				" join m_movement m on(ml.m_movement_ID = m.m_movement_ID) "+
				" where ml.M_Product_ID in (select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE "+
				" included_m_product_category(m_product_category_id, m_product_category_parent_id) AS (  "+
						"SELECT m_product_category_id, m_product_category_parent_id FROM "+
						"m_product_category WHERE name = 'Bird' and ad_client_id = "+AD_Client_ID+
						"  UNION  "+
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
	
	private boolean checkReqline( int m_Batch_ID,int M_Product_ID, String trxName) {
		int p_ID=0;		
		int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ArrayList m_birdList = new ArrayList();

		String sql=  "select distinct(ml.M_Product_ID) from  "+
				" T_RequisitionLine ml"+
				" join T_Requisition m on(ml.T_Requisition_ID = m.T_Requisition_ID) "+
				" where ml.M_Product_ID in (select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE "+
				" included_m_product_category(m_product_category_id, m_product_category_parent_id) AS (  "+
						"SELECT m_product_category_id, m_product_category_parent_id FROM "+
						"m_product_category WHERE name = 'Bird' and ad_client_id = "+AD_Client_ID+ " "+
						"  UNION  "+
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
				m_birdList.contains(p_ID);
				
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
		
		if(m_birdList.size() > 1)
			return true;
		
		return false;
	}

	private boolean getexistBird(int M_batch_ID) {

		String sql = "select 1 from M_batchLine where M_batch_ID = " + M_batch_ID + ""
				+ "" + " and isactive = 'Y' and  moveproducttype='Bird' "
				+ " fetch first 1 rows only ";

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				return true;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return false;
	}
	
	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	

	private KeyNamePair[] getProducts(int Requisition_ID)
	{
		String sql=
		       " SELECT Distinct p.M_Product_ID,p.Value||'-'||p.name "
		      +" FROM "
		      +" T_RequisitionLine tl "
		      +" JOIN T_Requisition t on (t.T_Requisition_ID= tl.T_Requisition_ID ) "
		      + " JOIN m_product p ON (tl.m_product_ID=p.m_product_ID)  \n"
		      +" WHERE tl.T_Requisition_ID = "+Requisition_ID
		      +"  and tl.isActive ='Y' "
		      + " and coalesce(tl.movementqty,0) - coalesce(tl.transferqty,0) > 0 "
		      +" ORDER BY 2 "
		      +"";
		System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);
	}	//	getProducts

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts() throws Exception
	{
		BigDecimal requestedqty = (BigDecimal) RemainingQtyField.getValue();
		String shortage_msg="";
				
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
								
				Vector prLine = (Vector) productList.get(i);
				//int m_Product_ID = Integer.valueOf(prLine.get(3) + "").intValue();
				KeyNamePair pp=(KeyNamePair)prLine.get(1);
				int m_Product_ID  = (Integer) pp.getKey();	
				MProduct product = new MProduct(Env.getCtx(), m_Product_ID, null);
				int attr_ID = (Integer) m_attributesetInsList.get(i);
				BigDecimal availableQty = getAvailableQty(m_Product_ID, m_locatorfrom_id,attr_ID);
				WNumberEditor req_mov_Qty = (WNumberEditor) numberBox_move.get(i);
				BigDecimal movemntqty = (BigDecimal) req_mov_Qty.getValue();
								
				if (availableQty.compareTo(movemntqty) < 0) {
					shortage_msg="<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>"
							+ " \n Product "+product.getValue()+"_"+product.getName();
					break;
				}								
			}
		}
						
		return shortage_msg;
	}
	
	private ArrayList product_AttributeIns_ID(int productID, String get_TrxName, int loc_ID) {

		ArrayList attributeset = new ArrayList ();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1 = "";
		
		String extq = "";
		MProduct product = new MProduct(Env.getCtx(), productID, null);

		if (product.getM_AttributeSet_ID() > 0) {
			extq = extq + " and s.M_AttributeSetInstance_ID >0  ";
		}

		BigDecimal zero = Env.ZERO;
		sql = new StringBuffer("");
		sql.append("SELECT s.M_Product_ID,s.M_Locator_ID,s.M_AttributeSetInstance_ID, "
				+ " coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  "
				+ " FROM  M_Storage s "
				+ " WHERE s.AD_Org_ID= " + AD_Org_ID + " AND s.AD_Client_ID= " + AD_Client_ID
				+ " AND s.M_Product_ID =  "+productID+" and s.M_Locator_ID = "+loc_ID
				+ extq
				+ " and s.qtyonhand>0 " 
				+ " group by s.M_Product_ID,s.M_Locator_ID,s.M_AttributeSetInstance_ID  "
				+ " order by  s.M_Product_ID ");

		//// System.out.println("getProductinfo
		//// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if ((rs.getBigDecimal(2)).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(2));
					line.add(rs.getInt(3));
					line.add(rs.getBigDecimal(4));
					line.add(rs.getInt(1));

					//// System.out.println("order Product----------------------"+line);
					attributeset.add(line);
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return attributeset;

	}
	
}
