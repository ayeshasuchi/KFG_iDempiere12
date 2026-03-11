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
import org.adempiere.exceptions.DBException;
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
import org.adempiere.webui.editor.WNumberEditor;
//;
import org.adempiere.webui.editor.WDateEditor;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.sysnova.webui.editor.WViewExtraProductEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.CBFConvertToKg;
import org.sysnova.webui.factory.ConvertToKg;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
 import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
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
 * @version v 1.0   beta  2010/02/08 03:30 PM  Muntasim
 * @version v 1.1   beta  2010/02/10 05:37 PM  Muntasim
 * @version v 1.2   beta  2010/04/04 11:41 AM  Muntasim
 * @version v 1.2.1 beta  2010/04/05 11:30 AM  Muntasim
 * @version v 1.2.2 beta  2010/04/07 04:43 PM  Muntasim
 * @version v 1.2.3 beta  2010/04/27 03:53 PM  Muntasim
 * @version v 2.0   beta  2010/06/22 11:13 AM  Muntasim
 * @version v 2.0.1 beta  2010/07/04 10:19 AM  Muntasim
 * 
 * 
 * 	+ consumed
 * 	- produced 
 *  @Feed Shortage@ 09May2023  
 * 
 */
public class WCBFConvertToKg extends CBFConvertToKg
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCBFConvertToKg.class);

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
	private WTableDirEditor orgField;
	private Label locatorLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;

	/** Other parameters */
	String trxName = "WCBFConvertToKg"; // 18 Nov 09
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
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();

	/** List of Mov Qty quantities */
	private ArrayList<Textbox> m_BirdQtyList = new ArrayList<Textbox>();
	/** List of Egg quantities */
	private ArrayList<Textbox> CovertedList = new ArrayList<Textbox>();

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
	/////////////////////////////////////////////////////////////
	private Label BatchLabel = new Label("Batch");
	private Listbox BatchField = new Listbox();

	private Label bpartnerLabel = new Label("Farmer");
	private WSearchEditor bpartnerSearch = null;

	int m_C_BPartner_ID = 0;
	int M_Batch_ID = 0;
	int M_BatchLine_ID = 0;
	private Groupbox grpIssuePanel = new Groupbox();
	Panel issueDataListPanel = new Panel();
	Grid issueProductLayout = new Grid();
	Rows issueProductRows = issueProductLayout.newRows();
	Row issueProductColRow = null;
	private Button addbtn = new Button();
	private WNumberEditor productAmt = new WNumberEditor();
	Label productSearchlbl1 = new Label();
	Label EnterQty = new Label();
	private WSearchEditor addproductSearch = null;
	private ArrayList adjustmentEntry = new ArrayList();

	// ===
	private Groupbox grpAdjustmentPanel = new Groupbox();
	Panel AdjustDataListPanel = new Panel();
	Grid AdjustProductLayout = new Grid();
	Rows AdjustProductRows = AdjustProductLayout.newRows();
	Row AdjustProductColRow = null;
	private ArrayList AdjustselectionList = new ArrayList();
	private ArrayList AdjustdeleteList = new ArrayList();

	private ArrayList AdjustmentOrderList = new ArrayList();
	private WNumberEditor productReqAmt = new WNumberEditor();
	private String m_trxName = null;
	static String errorMsg = null;

	// ===========================
	private ArrayList BatchFeedList = new ArrayList();
	int consumeBirdID = 0;
	int meat_product_ID = 0;
	int attr_ID = 0;
	private Checkbox isBatchClose = new Checkbox();

	/** List of Egg quantities */
	private ArrayList<Textbox> excessQtyList = new ArrayList<Textbox>();
	/** List of Egg quantities */
	private ArrayList<Textbox> shortageQtyList = new ArrayList<Textbox>();
	int attributesetinstance_ID = 0;
	// =====================
	private WNumberEditor productqtyavalfield = new WNumberEditor();
	private WNumberEditor feedshortagefield = new WNumberEditor();
	private WNumberEditor feedSAmt = new WNumberEditor();
	
	boolean isIUCreated = false;
	boolean isfeedShortage = false;
	
	int shorageBirdSP_ID = 0;
	int shorageFeedSP_ID = 0;
	////////////////////////////////////////////////////////////////
	//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//
	private Groupbox grpDCPanel = new Groupbox();
	Panel DCDataListPanel = new Panel();
	Grid DCProductLayout = new Grid();
	Rows DCProductRows = DCProductLayout.newRows();
	Row DCProductColRow = null;
	
	ArrayList DCList = new ArrayList();
	private int meatM_BatchLine_ID =0;
	//end
	
	/*
	 * without DC Meat convert @11jul2023
	 */
	private Checkbox isWithoutDC = new Checkbox();	
	//end
	
	//========== technical off @13aug2023
	private Label technicalofficerLabel = new Label("Technical Officer*");
	private Listbox technicalofficerField = new Listbox();
	int tech_officer_ID =0;
	private WSearchEditor technicalofficerField2 = null;
	//end
	
	boolean IsSaleAble = false; //========== saleable checking   @18Dec2023
	////////////////////////////////////////////////////////////////

	public WCBFConvertToKg() {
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

			// ==============
			addAdjustmentPanel();
			//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//
			addAdjustmentDisplay();
			addDCPanel();
			//end
			// ============
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//
	private void addDCPanel() {
	
		if (DCProductColRow != null) {
			DCProductColRow.getChildren().clear();
		}

		if (DCProductRows != null) {
			DCProductRows.getChildren().clear();
		}
				
		grpDCPanel.getChildren().clear();
	//	grpDCPanel.appendChild(title1);
	//	grpDCPanel.setStyle("height:11%; width:90%; top: 90% position:absolute;  overflow:auto;background:#F5F5F5");
		grpDCPanel.setStyle("height: 20%; width:80%; top: 77%; position:absolute;  overflow:auto;background:#F5F5F5");

		grpDCPanel.appendChild(DCDataListPanel);
		DCDataListPanel.appendChild(DCProductLayout);
		DCDataListPanel.setStyle("width:100%; height:90%;  overflow:auto");
		
		DCProductColRow = DCProductRows.newRow();
		
		Label t = new Label("Select");
		DCProductColRow.appendCellChild(t, 1);
		t.setStyle("font-weight: bold; color: blue");
		 
		t = new Label("Sales Order");
		DCProductColRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold; color: blue");
		
		t = new Label("Business Partner");
		DCProductColRow.appendCellChild(t, 3);
		t.setStyle("font-weight: bold; color: blue");
		
		t = new Label("Product");
		DCProductColRow.appendCellChild(t, 3);
		t.setStyle("font-weight: bold; color: blue");
		
		t = new Label("Bird Qty");
		DCProductColRow.appendCellChild(t,2);
		t.setStyle("font-weight: bold; color: blue");
		
		t = new Label("Meat Qty");
		DCProductColRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold; color: blue");
		
		t = new Label("Sales Price (Per Unit)");
		DCProductColRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold; color: blue");
		
		t = new Label("Grand Total");
		DCProductColRow.appendCellChild(t,2);
		t.setStyle("font-weight: bold; color: blue");
		
		m_selectionListDC.clear();
		
		for (int i = 0; i < DCList.size(); i++) {
			Vector productLine = (Vector) DCList.get(i);
			addProductLine(productLine, i);				
		}
	}
	
	/**
	 * Add ProductLine to form. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private ArrayList m_selectionListDC = new ArrayList();
	private void addProductLine(Vector productLine, int i) {
			
		//-----------------------------------
		DCProductColRow = DCProductRows.newRow();
		
		boolean selected = true;
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionListDC.add(cb);
		DCProductColRow.appendCellChild(cb, 1);

		
		String aa="";
		aa = ""+ productLine.get(1);
		Label t = new Label(aa);
		DCProductColRow.appendCellChild(t,2);
		
		aa = ""+ productLine.get(2);
		t = new Label(aa);
		DCProductColRow.appendCellChild(t,3);
		
		aa = ""+ productLine.get(3);
		t = new Label(aa);
		DCProductColRow.appendCellChild(t,3);
		
		WNumberEditor convQtyField = (WNumberEditor) productLine.get(12);
		DCProductColRow.appendCellChild(convQtyField.getComponent(),2);
		
		WNumberEditor salesQtyField = (WNumberEditor) productLine.get(4);
		DCProductColRow.appendCellChild(salesQtyField.getComponent(),2);
		
		WNumberEditor salespriceField = (WNumberEditor) productLine.get(7);
		DCProductColRow.appendCellChild(salespriceField.getComponent(),2);
		
		WNumberEditor grandTotalField = (WNumberEditor) productLine.get(8);
		DCProductColRow.appendCellChild(grandTotalField.getComponent(),2);
		
		salesQtyField.setReadWrite(false);
		salespriceField.setReadWrite(false);
		grandTotalField.setReadWrite(false);
		convQtyField.setReadWrite(false);
						
	} // addProductLine

	//end

	private void addAdjustmentPanel() {

		AdjustmentOrderList.clear();

		if (issueProductRows != null) {
			issueProductRows.getChildren().clear();
		}

		if (issueProductColRow != null) {
			issueProductColRow.getChildren().clear();
		}

		Caption title1 = new Caption("Adjustment Entry");
		grpIssuePanel.getChildren().clear();
		grpIssuePanel.appendChild(title1);
		//grpIssuePanel.setStyle("height:15%; width:99%; top: 49% position:absolute;  overflow:auto;background:#F5F5F5");
		grpIssuePanel.setStyle("height:15%; width:99%;  top: 42%;  position:absolute;  overflow:auto;background:#F5F5F5");

		grpIssuePanel.appendChild(issueDataListPanel);
		///issueDataListPanel.setStyle("height:88%; width:100%; overflow:auto");
		issueDataListPanel.appendChild(issueProductLayout);
		//grpIssuePanel.setStyle("height:16%; width:98%;  position:absolute; top:44%; overflow:auto;");
		issueProductColRow = issueProductRows.newRow();

		productSearchlbl1.setValue("Product");
		issueProductColRow.appendCellChild(productSearchlbl1, 1);
		issueProductColRow.appendCellChild(addproductSearch.getComponent(), 2);
		
		Label t = new Label("Avail Qty");
		issueProductColRow.appendCellChild(t, 1);
		productqtyavalfield = new WNumberEditor("productqtyavalfield", false, false, true, DisplayType.Quantity, "");
		issueProductColRow.appendCellChild(productqtyavalfield.getComponent(), 2);
		productqtyavalfield.setReadWrite(false);
		ZKUpdateUtil.setWidth(productqtyavalfield.getComponent(), "100%");
		
		// availLblValue.setValue("0.00");
		EnterQty.setValue("Adjustment Qty");
		issueProductColRow.appendCellChild(EnterQty, 1);
		productAmt = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		productAmt.addValueChangeListener(this);
		issueProductColRow.appendCellChild(productAmt.getComponent(), 2);
		ZKUpdateUtil.setWidth(productAmt.getComponent(), "100%");	
		
		
		t = new Label("Shortage Qty");
		issueProductColRow.appendCellChild(t, 1);
		feedshortagefield = new WNumberEditor("feedshortagefield", false, false, true, DisplayType.Quantity, "");
		issueProductColRow.appendCellChild(feedshortagefield.getComponent(), 2);
		ZKUpdateUtil.setWidth(feedshortagefield.getComponent(), "100%");
		feedshortagefield.setReadWrite(false);
		
		// String tooltiptext="Enter move Document number & Press Here.";
		// srcbtn.setTooltiptext(tooltiptext);
		addbtn.setStyle("height: 33px");
		addbtn.setWidth("150px");
		addbtn.setLabel("New Record");
		// srcbtn.setImage("/images/Find24.png");
		addbtn.setImage(ThemeManager.getThemeResource("images/Save24.png"));
		issueProductColRow.appendCellChild(addbtn, 2);
		addbtn.setVisible(true);
		addbtn.setEnabled(false);
		addbtn.addEventListener(Events.ON_CLICK, this);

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

		if (adjustmentEntry.size() > 0) {
			adjustmentEntry.clear();
		}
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

		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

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

		AD_Column_ID = 1402;
		MLookup lookupProduct = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		addproductSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		addproductSearch.addValueChangeListener(this);
		
		String sqlcol="select ad_column_id from ad_column where columnname='HR_Employee_ID' "
				+ " and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID=DB.getSQLValue(null, sqlcol);
		AD_Column_ID = columnID;  
		lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		technicalofficerField2 = new WSearchEditor("HR_Employee_ID", true, false, true, lookupBP);
		technicalofficerField2.addValueChangeListener(this);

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

		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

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
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		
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
		ZKUpdateUtil.setWidth(locatorField, "100%");
		
		Label t = new Label("Without DC");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(isWithoutDC, 1);
		isWithoutDC.addActionListener(this);
		t.setStyle("font-weight: bold; color: blue;");
		
		
		row1 = rows.newRow();

		/////////////////////////////////////////////////////
		// row1 = rows.newRow();
		//bpartnerLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
		
		//BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel, 1);
		row1.appendCellChild(BatchField, 2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(BatchField, "100%");
		
	    KeyNamePair[] technicalofficerKeyNamePair = gettechnicalofficers(M_Batch_ID);
		technicalofficerField.setRows(1);
		technicalofficerField.setStyle("width:200px");
		technicalofficerField.setMold("select");

		for (int i = 0; i < technicalofficerKeyNamePair.length; i++) {
			technicalofficerField.appendItem(technicalofficerKeyNamePair[i].getName(), technicalofficerKeyNamePair[i]);
		}
		row1.appendCellChild(technicalofficerLabel, 1);
		row1.appendCellChild(technicalofficerField, 2);
		technicalofficerField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(technicalofficerField, "100%");
		row1.appendCellChild(technicalofficerField2.getComponent(), 3);
		ZKUpdateUtil.setWidth(technicalofficerField2.getComponent(), "100%");
		technicalofficerLabel.setStyle("font-weight: bold; color: blue;");	
			
		//row1 = rows.newRow();
		t = new Label("Batch closing");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(isBatchClose, 1);
		isBatchClose.addActionListener(this);
		t.setStyle("font-weight: bold; color: blue;");	
		
		
	////////////////////////////////////////////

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

		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		
		row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setStyle("width:200px");
		int wareHouseId = 0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() != -1) {
				if (wareHouseId <= 0) // ====Ayesha for selected warehouse to find correct locator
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
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		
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
		ZKUpdateUtil.setWidth(locatorField, "100%");
		
		
		Label t = new Label("Without DC");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(isWithoutDC, 1);
		isWithoutDC.addActionListener(this);
		t.setStyle("font-weight: bold; color: blue;");
		
		
		row1 = rows.newRow();

		/////////////////////////////////////////////////////
		// row1 = rows.newRow();
		//bpartnerLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
		
		//BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel, 1);
		row1.appendCellChild(BatchField, 2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(BatchField, "100%");
		
	    KeyNamePair[] technicalofficerKeyNamePair = gettechnicalofficers(M_Batch_ID);
		technicalofficerField.setRows(1);
		technicalofficerField.setStyle("width:200px");
		technicalofficerField.setMold("select");

		for (int i = 0; i < technicalofficerKeyNamePair.length; i++) {
			technicalofficerField.appendItem(technicalofficerKeyNamePair[i].getName(), technicalofficerKeyNamePair[i]);
		}
		row1.appendCellChild(technicalofficerLabel, 1);
		row1.appendCellChild(technicalofficerField, 2);
		technicalofficerField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(technicalofficerField, "100%");
		row1.appendCellChild(technicalofficerField2.getComponent(), 3);
		ZKUpdateUtil.setWidth(technicalofficerField2.getComponent(), "100%");
		
			
		//row1 = rows.newRow();
		t = new Label("Batch closing");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(isBatchClose, 1);
		isBatchClose.addActionListener(this);
		t.setStyle("font-weight: bold; color: blue;");	
		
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

		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 2);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		
		row1 = rows.newRow();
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
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		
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
		ZKUpdateUtil.setWidth(locatorField, "100%");
		
		Label t = new Label("Without DC");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(isWithoutDC, 1);
		isWithoutDC.addActionListener(this);
		t.setStyle("font-weight: bold; color: blue;");
		
		
		row1 = rows.newRow();

		/////////////////////////////////////////////////////
		// row1 = rows.newRow();
		//bpartnerLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
		
		//BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel, 1);
		row1.appendCellChild(BatchField, 2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(BatchField, "100%");
		
	    KeyNamePair[] technicalofficerKeyNamePair = gettechnicalofficers(M_Batch_ID);
		technicalofficerField.setRows(1);
		technicalofficerField.setStyle("width:200px");
		technicalofficerField.setMold("select");

		for (int i = 0; i < technicalofficerKeyNamePair.length; i++) {
			technicalofficerField.appendItem(technicalofficerKeyNamePair[i].getName(), technicalofficerKeyNamePair[i]);
		}
		row1.appendCellChild(technicalofficerLabel, 1);
		row1.appendCellChild(technicalofficerField, 2);
		technicalofficerField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(technicalofficerField, "100%");
		row1.appendCellChild(technicalofficerField2.getComponent(), 3);
		ZKUpdateUtil.setWidth(technicalofficerField2.getComponent(), "100%");
		
			
		//row1 = rows.newRow();
		t = new Label("Batch closing");
		row1.appendCellChild(t, 1);
		row1.appendCellChild(isBatchClose, 1);
		isBatchClose.addActionListener(this);
		t.setStyle("font-weight: bold; color: blue;");	
		////////////////////////////////////////////

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		/*
		 * Caption title1 = new Caption("Adjustment Entry");
		 * grpIssuePanel.getChildren().clear(); grpIssuePanel.appendChild(title1);
		 * 
		 * grpIssuePanel.appendChild(issueDataListPanel);
		 * grpIssuePanel.setStyle("height:88%; width:100%; overflow:auto");
		 * grpIssuePanel.appendChild(issueProductLayout);
		 * 
		 * issueProductColRow = issueProductRows.newRow();
		 * 
		 * productSearchlbl1.setValue("Add Product");
		 * issueProductColRow.appendCellChild(productSearchlbl1,1);
		 * issueProductColRow.appendCellChild(addproductSearch.getComponent(),2);
		 * 
		 * //availLblValue.setValue("0.00"); EnterQty.setValue("Adjustment Qty");
		 * issueProductColRow.appendCellChild(EnterQty,1); productAmt = new
		 * WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		 * productAmt.addValueChangeListener(this);
		 * issueProductColRow.appendCellChild(productAmt.getComponent(),3);
		 * 
		 * //String tooltiptext="Enter move Document number & Press Here.";
		 * //srcbtn.setTooltiptext(tooltiptext); addbtn.setStyle("height: 33px");
		 * addbtn.setWidth("150px"); addbtn.setLabel("New Record");
		 * //srcbtn.setImage("/images/Find24.png");
		 * addbtn.setImage(ThemeManager.getThemeResource("images/Save24.png"));
		 * issueProductColRow.appendCellChild(addbtn,2); addbtn.setVisible(true);
		 * addbtn.setEnabled(false); addbtn.addEventListener(Events.ON_CLICK, this);
		 * //mainLayout // Enabled in ActionPerformed
		 * 
		 */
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
		String sql = "" + "SELECT M_Locator_ID,Value  "
				+ " FROM  M_Locator  " 
				+ "WHERE  M_Warehouse_ID=" + wareHouseId
				+ " and value like '%FarmerStore%' "
				+ " AND isintransit='N' ";
		;
		System.out.println("getLocators sql" + sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getLocators

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		log.config(": " + m_product);
		form.getChildren().clear();
		AdjustmentOrderList.clear();

		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		adjustmentEntry.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_BirdQtyList.clear();
		CovertedList.clear();
		shortageQtyList.clear();
		excessQtyList.clear();
		m_attributesetInsFromList.clear();
		extraproduct_hm.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		attibuteSetInstanceIDList.clear();// 20 June 09
		productIDList.clear();// 20 June 09
		productionOrderIDList.clear();// 21 June 09
		DCList.clear();

		form.appendChild(grpSelectionPanel);
		
		grpSelectProd.setStyle("height:18%; width:99%; top: 24%; position:absolute;  overflow:auto;background:#F5F5F5");
		form.appendChild(grpSelectProd);
		
		grpIssuePanel.setStyle("height:15%; width:50%;  top: 42%;  position:absolute;  overflow:auto;background:#F5F5F5");
		form.appendChild(grpIssuePanel);

		grpAdjustmentPanel.setStyle("height:20%; width:99%; top: 57% position:absolute;  overflow:auto;background:#F5F5F5");
		form.appendChild(grpAdjustmentPanel);

		grpDCPanel.setStyle("height: 20%; width:80%; top: 77% position:absolute;  overflow:auto;background:#F5F5F5");
		form.appendChild(grpDCPanel);
				
		// this.appendChild(confirmPanel);
		confirmPanel.setStyle("height:5%; width:20%; position:absolute; left:75%; top:95%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption("Products In Location");

		grpSelectProd.getChildren().clear();
		//grpSelectProd.appendChild(title);

		
		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0 && M_Batch_ID > 0) {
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
		productList.clear();
		productList = this.getProductList(AD_Org_ID, M_Locator_ID);

		if (productList != null && productList.size() > 0) {
			productColRow = productRows.newRow();
			Label t = new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 1);
			t = new Label("Product");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 2);
			t = new Label("ExistingAttrib");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 4);
			t = new Label("NewAttrib");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 4);
			t = new Label("AvlQty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 2);

			t = new Label("BatchQty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 2);
			t = new Label("BirdQty");
			// t=new Label("Qty Sold");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 2);
			t = new Label("Total Converted In KG");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 2);
			t = new Label("Excess Qty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 2);
			t = new Label("Shortage Qty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t, 2);

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:98%; width:99%; overflow:auto");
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
				// 20 june 10
				/*
				 * Rifat block for requesting Shohorab bai. 13 Dec 2014
				 * 
				 * " SELECT  "+ " max(s.M_Product_ID),max(p.Value),max(p.Name),"+ //1.2.3
				 * " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS avlQty , "
				 * + //4 " sum (s.qtyreserved) as qtyReseved , " + //5
				 * " max(s.M_AttributeSetInstance_ID),max(asi.description)" +//6,7
				 * " FROM M_Storage s   "+
				 * " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "+
				 * " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id in (1000058)) "
				 * + //Bird
				 * " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				 * + " WHERE   "+ "      s.AD_Org_ID    = "+ AD_Org_ID +
				 * " AND  s.M_Locator_ID = "+ M_Locator_ID + " AND  s.AD_Client_ID =" +
				 * AD_Client_ID +
				 * " group by s.M_AttributeSetInstance_ID,asi.description , s.M_Product_ID "+
				 * " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0 "
				 * + " order by max (p.Value)"
				 * 
				 * 
				 * "SELECT"+
				 * " s.M_Product_ID, max(p.Value), max(p.Name), coalesce(sum( s.qtyonhand), 0) AS avlQty,"
				 * +
				 * " sum(s.qtyonhand) as qtyonhand , s.M_AttributeSetInstance_ID, max(asi.description)"
				 * + " FROM "+ " M_StorageOnhand s"+
				 * " JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				 * " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)"
				 * + " WHERE"+ " s.M_Locator_ID =  "+M_Locator_ID+
				 * " and s.m_product_id in(select m_product_id from m_product pp where pp.m_attributeset_id in(1000001, 1000002))"
				 * + " AND s.AD_Client_ID ="+AD_Client_ID+ " AND s.AD_Org_ID = "+AD_Org_ID+
				 * " group by s.M_Locator_ID, s.M_Product_ID, s.M_AttributeSetInstance_ID"+
				 * " having sum(coalesce(s.qtyonhand ,0)) <> 0"+ " order by max(p.Value)" );
				 */
				"	SELECT coalesce(s.Last_producedproduct_ID,0), p.Value, p.Name, coalesce(s.movementqty,0) as movementqty,"
						+ "  coalesce(s.mortalityqty,0) AS mortalityqty "
						// +" max(s.M_AttributeSetInstance_ID), max(asi.description) "
						+ " , coalesce(s.ConvertQty,0) ,coalesce(M_BatchLine_ID,0) ,coalesce(s.M_AttributeSetInstance_ID,0)"
						+ "	FROM  M_Batch batch  " + "	join M_BatchLine s on(s.M_Batch_ID = batch.M_Batch_ID) "
						+ "	JOIN M_Product p ON (s.Last_producedproduct_ID=p.M_Product_ID) "
						// +" JOIN M_AttributeSetInstance asi ON
						// (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) WHERE "
						// + " s.m_product_id "
						// +" in(select m_product_id from m_product pp where pp.m_attributeset_id
						// in(1000001, 1000002))"
						+ "  where s.moveproducttype='Bird' " + " AND s.AD_Client_ID = " + AD_Client_ID
						+ "	AND s.M_Batch_ID = " + M_Batch_ID
		// +" group by s.Last_producedproduct_ID "//, s.M_AttributeSetInstance_ID "
		// +" order by max(p.Value) "
		);

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(""); // 2-attrib from //=================line2[attrib set from]
				line.add(rs.getString(4)); // 3-Qty available //================line3[available qty]
				line.add(""); // =================line4[attrib set from id]
				line.add("0"); // ===========line5[reserved qty]
				line.add(rs.getString(6));// ===convertedQty 6
				line.add(rs.getString(5));// ===mortality 7
				line.add(rs.getInt(7));// ===batchLine 8
				line.add(rs.getInt(8));// ===attr 9

				data.add(line);
				M_BatchLine_ID = rs.getInt(7);

				int productId = rs.getInt(1);
				// String attributesetInstanceFromId=rs.getString(6);
				productIDList.add("" + productId);
				// attibuteSetInstanceIDList.add(""+attributesetInstanceFromId);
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

		// by ayesha for std cost
		MProduct product = new MProduct(Env.getCtx(), m_M_Product_ID, null);
		String extq = "";
		if (M_AttributeSetInstance_ID1 > 0) {
			extq = extq + " AND s.M_AttributeSetInstance_ID =" + M_AttributeSetInstance_ID1 + " ";
		}
		if (product.getM_AttributeSet_ID() > 0) {
			extq = extq + " and s.M_AttributeSetInstance_ID >0  ";
		}
		// end
		sql.append(" SELECT" + " 	coalesce(sum( s.qtyonhand ),0) AS QtyAvailable" + // 2 19 Nov 09
				" 	FROM M_StorageOnhand s" + " WHERE " + " 	s.M_Locator_ID=" + M_Locator_ID
				+ " 	AND s.M_Product_ID=" + m_M_Product_ID + extq 
				//+ " and s.M_AttributeSetInstance_ID >0 "
				+ "" // by																													// cost
		// " AND s.M_AttributeSetInstance_ID =" +M_AttributeSetInstance_ID1
		);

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
		int M_AttributeSetInstance_ID = 0;
		String attributesetInstanceFrom = "";
		String availableQty = "";
		String attributesetInstanceFromId = "";
		KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = pp.getKey();

		availableQty = (String) productLine.get(3);
		M_AttributeSetInstance_ID = Integer.valueOf(productLine.get(9) + "").intValue();// getProductionAttribute(M_Batch_ID,productId);
		attributesetInstanceFromId = M_AttributeSetInstance_ID + ""; // (String)productLine.get(4);
		MProduct product = new MProduct(Env.getCtx(), productId, null);

		MAttributeSet mAttributeSet = product.getAttributeSet();
//		 VPAttribute1 productAttribute=null;
		if (mAttributeSet != null) {
			mAttributeInstance = new MAttributeInstance(ctx, 0, null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		}
		if (M_AttributeSetInstance_ID > 0) {
			MAttributeSetInstance attr = new MAttributeSetInstance(ctx, M_AttributeSetInstance_ID, null);
			attributesetInstanceFrom = attr.getDescription();
		}
		// attributesetInstanceFrom=(String)productLine.get(2);

		if (product == null)
			return;

		BigDecimal avlQty = new BigDecimal(productLine.get(3) + "");
		BigDecimal convertedQty = new BigDecimal(productLine.get(6) + "");
		BigDecimal mortalityQty = new BigDecimal(productLine.get(7) + "");

		BigDecimal subtractQty = convertedQty.add(mortalityQty);
		avlQty = avlQty.subtract(subtractQty);
		avlQty = avlQty.setScale(0);
		availableQty = avlQty + "";

		addDisplay(product, attributesetInstanceFrom, attributesetInstanceFromId, availableQty, mAttributeInstance);
	} // addProductLine

	private int getProductionAttribute(int M_Batch_ID, int productId) {

		int M_AttributeSetInstance_ID = 0;

		String sql = "select prod.value,ln.m_attributesetinstance_ID,prod.M_product_ID  " + "from m_production mp "
				+ "join m_productionplan pl on(mp.m_production_ID = pl.m_production_ID) "
				+ "join M_ProductionLine ln on(ln.m_productionplan_ID = pl.m_productionplan_ID) "
				+ "join m_product prod on(prod.m_product_ID = pl.m_product_ID) " + "where mp.m_batch_id =" + M_Batch_ID
				+ " and ln.movementqty >0 and mp.description like '%ContractBroilerFarmProduction%' "
				+ "order by prod.value desc ";

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				if (productId == rs.getInt(3)) {
					M_AttributeSetInstance_ID = rs.getInt(2);
				}

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return M_AttributeSetInstance_ID;
	}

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

	private void addDisplay(MProduct product, String attributesetInstanceFrom, String attributesetInstanceFromId,
			String availableQty, MAttributeInstance mAttributeInstance) {
		productRow = productRows.newRow();

		m_productLine++;
		// select
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);

		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);
		
		if(productList.size() == 1) {
			cb.setSelected(true);
		}

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getValue();
		boolean isEnabled = true;
		if (productName != null && productName.endsWith("333")) {
			isEnabled = false;
			cb.setEnabled(isEnabled);
		}
		m_productList.add(new Integer(M_Product_ID));
		MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
		// add product Name
		Label label = new Label(productName);
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label, 2);

		// add attrib from
		Label labelAttributesetInstanceFrom = new Label(attributesetInstanceFrom);
		labelAttributesetInstanceFrom.setTooltiptext(attributesetInstanceFromId);
		productRow.appendCellChild(labelAttributesetInstanceFrom, 4);
		m_attributesetInsFromList.add(attributesetInstanceFromId);

		MAttributeSet mAttributeSet = product.getAttributeSet();
		WPAttributeEditor2 productAttribute = null;// 02 July 09
		int M_AttributeSet_ID = 0;
		// Get product for the attribute set
		String newName = "";
		try {
			newName = getNewName(productName, true);
		} catch (Exception e1) {
			e1.printStackTrace();
		}
		System.out.println("productName::" + productName + "newName::" + newName);
		MProduct[] productList = MProduct.get(Env.getCtx(), "value='" + newName + "'", null);
		MProduct mProduct = null;
		try {
			if (productList != null && productList.length > 0) {
				mProduct = productList[0];
				mProduct.setM_Locator_ID(M_Locator_ID);
				System.out.println(mProduct.toString());
				cb.setEnabled(true);
			} else {
				System.out.println("productList is null No Meat Product Found for :" + productName);
				cb.setEnabled(false);
//				FDialog.error(m_WindowNo, this, "Error", "No Meat Product Found for :"+productName);
//				isEntered=false;// 29 July 09
//				return ;
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
		ArrayList attribUse = new ArrayList();
		// mProduct.setM_Locator_ID(M_Locator_ID); // 05 Apr
		// MAttributeSet mAttributeSet1=bproduct.getAttributeSet();

		MAttributeSet mAttributeSet1 = null;
		// Get meat product attributeset
		if (mProduct != null) {
			mAttributeSet1 = mProduct.getAttributeSet();
		}
		int M_ProductBOM_ID = 0;
		if (mAttributeSet1 != null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute()) {
			M_AttributeSet_ID = mAttributeSet1.getM_AttributeSet_ID();
			if (M_AttributeSet_ID != 0) {
				if (mAttributeInstance != null) {
					M_AttributeSetInstance_ID = mAttributeInstance.getM_AttributeSetInstance_ID();
					// System.out.println("M_AttributeSet_ID:::"+M_AttributeSet_ID+"M_Product_ID:::"+M_Product_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"attributesetInstanceFromId::"+attributesetInstanceFromId);
					boolean mandatory = mAttributeSet1.isMandatory();
					MAttribute[] attributes = mAttributeSet1.getMAttributes(true);
					boolean isReadOnly = false;
					boolean isUpdateable = true;
					MPAttributeLookup lookup = null;
					lookup = new MPAttributeLookup(ctx, m_WindowNo);
					int x = Integer.parseInt(attributesetInstanceFromId);

					// here the new M_AttributeSetInstance_ID is seted as M_AttributeSetInstance
					// copied from its product M_AttributeSetInstance
					Vector v = asiList(M_AttributeSet_ID, x);
					System.out.println("v:::" + v);
					String desc = (String) v.get(0);
					ArrayList vList = (ArrayList) v.get(1);

					MAttributeSetInstance mAttributeSetInstance = new MAttributeSetInstance(ctx, 0, null);
					mAttributeSetInstance.setDescription(desc);
					mAttributeSetInstance.setMAttributeSet(mAttributeSet1);
					mAttributeSetInstance.save();
					M_AttributeSetInstance_ID = mAttributeSetInstance.getM_AttributeSetInstance_ID();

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
						MAttributeInstance mAttributeInstance1 = new MAttributeInstance(ctx, mAttributeInstance_Id,
								null);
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
					m_WindowNo = 2;
					int tabNo = 0;
					int ad_Window_ID = 8418;
					int ad_Tab_ID = 0;
					GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo, tabNo, ad_Window_ID, ad_Tab_ID, true);
					GridField gf = new GridField(vo);
					// productAttribute=new
					// WPAttributeEditor1(m_mTab,gf,M_Product_ID,0,M_AttributeSetInstance_ID); // 02
					// July 09
					productAttribute = new WPAttributeEditor2(m_mTab, gf, M_Product_ID, 0, M_AttributeSetInstance_ID);
				}
			}
		} else {
			MPAttributeLookup lookup = null;
			lookup = new MPAttributeLookup(ctx, m_WindowNo);
			int x = 0;
			GridFieldVO vo = new GridFieldVO(ctx, m_WindowNo, 0, 0, 0, false);
			GridField gf = new GridField(vo);
			;
			// productAttribute=new WPAttributeEditor1(m_mTab,gf,0,0,0); //02 July 09
			productAttribute = new WPAttributeEditor2(m_mTab, gf, 0, 0, 0);
			productAttribute.setValue(Env.ZERO);
		}

		m_attributesetInsList.add(productAttribute);
		if (mAttributeSet1 != null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute()
				&& M_AttributeSet_ID != 0) {
			// productRow.appendCellChild(productAttribute.getComponent(),4);
			productRow.appendCellChild(new Label(""), 4);
		} else {
			productRow.appendCellChild(new Label(""), 4);
		}
		productAttribute.setReadWrite(isEnabled);
		// add avl Qty

		Label labelAvailableQty = new Label(availableQty);
		productRow.appendCellChild(labelAvailableQty, 2);
		m_AvlQtyList.add(availableQty);
		
		BigDecimal avalQtyNow = isAvailableProducts(AD_Org_ID, M_Locator_ID, M_Product_ID,
				Integer.valueOf(attributesetInstanceFromId));
		Label labelQty = new Label(""+avalQtyNow);
		productRow.appendCellChild(labelQty, 2);
		
		// add mov qty
		Textbox birdQty = new Textbox();
		birdQty.setValue("0");
		birdQty.setEnabled(isEnabled);///// -------------------------tik koroo
		birdQty.setWidth("40px");
		productRow.appendCellChild(birdQty, 2);
		m_BirdQtyList.add(birdQty);

		// add convertedToKg
		Textbox convertedKg = new Textbox();
		convertedKg.setValue("0"); // 27 Apr 10
		convertedKg.setEnabled(selected);
		convertedKg.setWidth("100%");
		convertedKg.setEnabled(isEnabled);
		productRow.appendCellChild(convertedKg, 2);
		CovertedList.add(convertedKg);

		// add excessQty
		Textbox excessQty = new Textbox();
		excessQty.setValue("0"); // 27 Apr 10
		excessQty.setEnabled(false);
		excessQty.setWidth("60px");
		// excessQty.setEnabled(isEnabled);
		productRow.appendCellChild(excessQty, 2);
		excessQty.addEventListener(Events.ON_OK, this);
		excessQty.addEventListener(Events.ON_CHANGE, this);
		excessQtyList.add(excessQty);

		// add shortageQty
		Textbox shortageQty = new Textbox();
		shortageQty.setValue("0"); // 27 Apr 10
		shortageQty.setEnabled(false);
		shortageQty.setWidth("60px");
		// shortageQty.setEnabled(isEnabled);
		shortageQty.addEventListener(Events.ON_OK, this);
		shortageQty.addEventListener(Events.ON_CHANGE, this);
		productRow.appendCellChild(shortageQty, 2);
		shortageQtyList.add(shortageQty);

		// Muntasim 19 July 09
		BigDecimal a = new BigDecimal(availableQty);
		if (a.signum() != 1) {
			cb.setEnabled(false);
			birdQty.setEnabled(false);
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
					return;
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

				// =============unprocessed production entry
				boolean isexist = getUnprocessedEntry("" + M_Batch_ID);
				if (isexist) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please check and complete all daily production consumption data");
					isEntered = false;// 29 July 09
					return;
				}
				
				// =============transit document exists
				if(isSelectionSelected(isBatchClose)) {
					boolean isTransitMoveExist = getTransitMoveExist(M_Batch_ID);
				
					if (isTransitMoveExist) {
						FDialog.error(m_WindowNo, form, "Error",
								"Move document in transit Exists.");
						isEntered = false;// 29 July 09
						return;
					}	
										
					if(tech_officer_ID <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Select Technical Officer");
						isEntered = false;// 29 July 09
						return;
					}
				}
				//==========================
				
				// end

				// for std cost
				int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
				MAcctSchema as = acctschemas[0];
				// end

				
				int Meat_Product_ID =0;
				BigDecimal meat_AvlQty = Env.ZERO;
				
				
				int count_selected = 0;
				boolean isAtLeastOneSelected = false;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						count_selected++;
						isAtLeastOneSelected = true;

						String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId = Integer.parseInt(m_attributesetInsFromId_str);

						// 09 Sep 09
						MAttributeSetInstance mAttributeSetInstanceFrom = new MAttributeSetInstance(ctx,
								m_attributesetInsFromId, null);
						String mAttributeSetInstanceFromDesc = mAttributeSetInstanceFrom.getDescription();

						int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
						product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
						productName = product1.getValue();
						String newName = "";
						boolean isConvertToKg = true;
						newName = getNewName(productName, isConvertToKg);
						MProduct mProduct = null; // 05 Apr 10
						if (newName.equals("youngBird")) {
							FDialog.error(m_WindowNo, form, "Error",
									"Minimum age for ConvertToKg is atleast 23 days.Product:" + productName + "["
											+ mAttributeSetInstanceFromDesc + "].");
							isEntered = false;// 29 July 09
							return;
						} else {
							System.out.println("productName::" + productName + "newName::" + newName);
							MProduct[] productList = MProduct.get(Env.getCtx(), "value='" + newName + "'", null);
							// MProduct mProduct=null;
							if (productList != null && productList.length > 0) {
								mProduct = productList[0];
								System.out.println(mProduct.toString());
//for std cost
								if (mProduct.get_ID() > 1) {
									
									Meat_Product_ID = mProduct.get_ID();
									
									String costingMethod = mProduct.getCostingMethod(as);
									if (costingMethod == null) {

										FDialog.error(m_WindowNo, form, "No Costing Method For Product: "
												+ mProduct.getValue() + "-" + mProduct.getName());
										isEntered = false;// 29 July 09
										return;
									}
									if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

										FDialog.error(m_WindowNo, form,
												"COSTINGMETHOD_StandardCosting Mandatory For Product: "
														+ mProduct.getValue() + "-" + mProduct.getName());
										isEntered = false;// 29 July 09
										return;
									}
									int M_AttributeSet_ID = mProduct.getM_AttributeSet_ID();
									if (M_AttributeSet_ID < 1) {

										FDialog.error(m_WindowNo, form,
												"M_AttributeSet_ID setup Not Found For Product: " + mProduct.getValue()
														+ "-" + mProduct.getName()
														+ " <br> Please contact with IT dept.");
										isEntered = false;// 29 July 09
										return;
									}
									if (mProduct != null && mProduct.get_ID() > 1 && mProduct.isItem()) {
										BigDecimal cost = getCurrentcost(mProduct, null);
										if (cost.signum() != 1) {

											FDialog.error(m_WindowNo, form,
													"Product Standard Cost (Cost Element=Material) Not found. Product: "
															+ mProduct.getValue() + "-" + mProduct.getName());
											isEntered = false;// 29 July 09
											return;
										}
									}
								}
//end
							} else {
								System.out.println("productList is null No Meat Product Found for :" + productName);
								FDialog.error(m_WindowNo, form, "Error", "No Meat Product Found for :" + productName);
								isEntered = false;// 29 July 09
								return;
							}
						}

//for std cost
						if (product1.get_ID() > 1) {
							String costingMethod = product1.getCostingMethod(as);
							if (costingMethod == null) {

								FDialog.error(m_WindowNo, form, "No Costing Method For Product: " + product1.getValue()
										+ "-" + product1.getName());
								isEntered = false;// 29 July 09
								return;
							}
							if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

								FDialog.error(m_WindowNo, form, "COSTINGMETHOD_StandardCosting Mandatory For Product: "
										+ product1.getValue() + "-" + product1.getName());
								isEntered = false;// 29 July 09
								return;
							}
							int M_AttributeSet_ID = product1.getM_AttributeSet_ID();
							if (M_AttributeSet_ID < 1) {

								FDialog.error(m_WindowNo, form,
										"M_AttributeSet_ID setup Not Found For Product: " + product1.getValue() + "-"
												+ product1.getName() + " <br> Please contact with IT dept.");
								isEntered = false;// 29 July 09
								return;
							}
							if (product1 != null && product1.get_ID() > 1 && product1.isItem()) {
								BigDecimal cost = getCurrentcost(product1, null);
								if (cost.signum() != 1) {

									FDialog.error(m_WindowNo, form,
											"Product Standard Cost (Cost Element=Material) Not found. Product: "
													+ product1.getValue() + "-" + product1.getName());
									isEntered = false;// 29 July 09
									return;
								}
							}
						}
//end 

						// 11 jan added
						// if attributeset instance is manditory
						int M_AttributeSetInstance_ID1 = 0;
						if (mProduct != null)
						// if(product1 !=null) // 05 Apr 10
						{
							// MAttributeSet mAttributeSet=product1.getAttributeSet();
							MAttributeSet mAttributeSet = mProduct.getAttributeSet(); // 05 Apr 10
							if (mAttributeSet != null && mAttributeSet.isMandatoryAlways()
									&& mAttributeSet.isInstanceAttribute()) {
								Object m_attributesetInsValue1 = null;
								m_attributesetInsValue1 = (Object) ((WPAttributeEditor2) m_attributesetInsList.get(i))
										.getValue();
								M_AttributeSetInstance_ID1 = 0;
								if (m_attributesetInsValue1 != null) {
									M_AttributeSetInstance_ID1 = Integer.valueOf(m_attributesetInsValue1 + "")
											.intValue();
								}
								if (M_AttributeSetInstance_ID1 == 0) {
									// FDialog.error(m_WindowNo, form, "FillMandatory", "Attributeset Instance for
									// "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
									// isEntered=false;// 29 July 09
									// return;
								}
							}
						}

						if (!isSelectionSelected(isBatchClose)) {

							BigDecimal birdQty = new BigDecimal(((Textbox) m_BirdQtyList.get(i)).getValue());
							String m_AvlQty_str = (String) m_AvlQtyList.get(i);
							BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

							try {
								if (!isIntegerValue(birdQty)) {
									FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Convert Qty.");
									isEntered = false;// 29 July 09
									return;
								}
							} catch (Exception e1) {
								// NumberFormatException
								System.out.println("Exception:" + e1.getMessage());
								FDialog.error(m_WindowNo, form, "Error", "Give correct Bird Qty Entry for for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}

							if (birdQty.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"Bird qty can not be less than/equal Zero .[" + product1.getName() + "-\n"
												+ product1.getValue() + "" + "]-" + mAttributeSetInstanceFromDesc);
								isEntered = false;// 29 July 09
								return;
							}
							if (birdQty.compareTo(m_AvlQty) == 1) {
								FDialog.error(m_WindowNo, form, "Error",
										"Bird Qty must be less than/equal BirdQty in shed for " + productName + "["
												+ mAttributeSetInstanceFromDesc + "].");
								isEntered = false;// 29 July 09
								return;
							}

							if (birdQty.compareTo(m_AvlQty) == 0) {
								if (!isSelectionSelected(isBatchClose)) {
									FDialog.error(m_WindowNo, form, "Error",
											"Please select Batch closing for whole qty conversion");
									isEntered = false;// 29 July 09
									return;

								}
							}

							BigDecimal convertedKg = new BigDecimal(((Textbox) CovertedList.get(i)).getValue());
							if (convertedKg.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"conversionRate can not be less than/equal Zero .[" + product1.getName() + "-\n"
												+ product1.getValue() + "" + "]-" + mAttributeSetInstanceFromDesc);
								isEntered = false;// 29 July 09
								return;
							}else {
								meat_AvlQty =meat_AvlQty.add(convertedKg);
								
							}
							
							
							//======decimal place checking 08feb2024
							BigDecimal withoutTrailingZero =convertedKg.stripTrailingZeros();
							int totalDecplace = findDecimalPlace(withoutTrailingZero.toString());
							if(totalDecplace > 8) {
								FDialog.error(m_WindowNo, form, "Error", "Please enter correct 'Converted In KG' . Check decimal places.");
								isEntered = false;// 29 July 09
								return;
							}
							//end
							
							
							BigDecimal maxRate = new BigDecimal("10");
							BigDecimal convertionRate = Env.ZERO;
							// 03 July 10
							try {
								convertionRate = convertedKg.divide(birdQty, 10, BigDecimal.ROUND_HALF_UP);
							} catch (Exception conversionRateEx) {
								System.out.println("conversionRateEx::" + conversionRateEx);
								FDialog.error(m_WindowNo, form, "Error",
										"[" + product1.getName() + "-\n" + product1.getValue() + "" + "]-"
												+ mAttributeSetInstanceFromDesc + "Error:" + conversionRateEx);
								isEntered = false;// 29 July 09
								return;
							}
							System.out.println("conversionRate:::" + convertionRate);
							if (convertionRate.compareTo(maxRate) >= 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"conversionRate can not be greater than ten .[" + product1.getName() + "-\n"
												+ product1.getValue() + "" + "]-" + mAttributeSetInstanceFromDesc);
								isEntered = false;// 29 July 09
								return;
							}

							/**
							 * Rifat Added 17 nov 2015 for inventory checking
							 */
							String m_attributesetInsFromId_str1 = (String) m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId1 = Integer.parseInt(m_attributesetInsFromId_str);
							BigDecimal avalQtyNow = isAvailableProducts(AD_Org_ID, M_Locator_ID, product1.get_ID(),
									m_attributesetInsFromId1);
							if (avalQtyNow.compareTo(birdQty) == -1) {
								FDialog.error(m_WindowNo, form, "Error",
										"Bird Qty must be less than/equal BirdQty in shed." + "<br> Product ("
												+ product1.getValue() + ") " + product1.getName()
												+ "<br> Available Qty : " + avalQtyNow + "<br> Entered Qty  : "
												+ birdQty + "<br> Shortage Qty :" + avalQtyNow.subtract(birdQty));
								isEntered = false;
								return;
							}
							// end Rifat
						} else {

							// selected batch closing
							BigDecimal enteredQty = Env.ZERO;

							BigDecimal excessQty = new BigDecimal(((Textbox) excessQtyList.get(i)).getValue());

							BigDecimal shortageQty = new BigDecimal(((Textbox) shortageQtyList.get(i)).getValue());

							if (excessQty.compareTo(Env.ZERO) == 1) {
								// enteredQty= enteredQty.add(excessQty);

								if (shortageQty.compareTo(Env.ZERO) == 1) {
									FDialog.error(m_WindowNo, form, "Error",
											"Cannot enter Excess and Shortage Qty at the same time, Please provide one qty");
									isEntered = false;// 29 July 09
									return;

								}
							}

							if (shortageQty.compareTo(Env.ZERO) == 1) {
								enteredQty = enteredQty.add(shortageQty);

								if (excessQty.compareTo(Env.ZERO) == 1) {
									FDialog.error(m_WindowNo, form, "Error",
											"Cannot enter Excess and Shortage Qty at the same time, Please provide one qty");
									isEntered = false;// 29 July 09
									return;

								}
							}

							BigDecimal birdQty = new BigDecimal(((Textbox) m_BirdQtyList.get(i)).getValue());
							enteredQty = enteredQty.add(birdQty);

							if (enteredQty.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"Please Provide ConvertQty/Excess Qty/ Shortage Qty");
								isEntered = false;// 29 July 09
								return;

							}
							
							BigDecimal convertedKg = new BigDecimal(((Textbox) CovertedList.get(i)).getValue());
							if (convertedKg.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error",
										"conversionRate can not be less than/equal Zero .[" + product1.getName() + "-\n"
												+ product1.getValue() + "" + "]-" + mAttributeSetInstanceFromDesc);
								isEntered = false;// 29 July 09
								return;
							}else {
								meat_AvlQty =meat_AvlQty.add(convertedKg);
								
							}
							
							//======decimal place checking 08feb2024
							BigDecimal withoutTrailingZero =convertedKg.stripTrailingZeros();
							int totalDecplace = findDecimalPlace(withoutTrailingZero.toString());
							if(totalDecplace > 8) {
								FDialog.error(m_WindowNo, form, "Error", "Please enter correct 'Converted In KG' . Check decimal places.");
								isEntered = false;// 29 July 09
								return;
							}
							//end

							String m_AvlQty_str = (String) m_AvlQtyList.get(i);
							BigDecimal m_AvlQty = new BigDecimal(m_AvlQty_str);

							if (enteredQty.compareTo(m_AvlQty) != 0) {
								FDialog.error(m_WindowNo, form, "Error",
										" ConvertQty+ Shortage Qty must be  equal BirdQty in shed for " + productName
												+ "[" + mAttributeSetInstanceFromDesc + "].");
								isEntered = false;// 29 July 09
								return;
							}

							try {
								if (!isIntegerValue(birdQty)) {
									FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Convert Qty.");
									isEntered = false;// 29 July 09
									return;
								}
							} catch (Exception e1) {
								// NumberFormatException
								System.out.println("Exception:" + e1.getMessage());
								FDialog.error(m_WindowNo, form, "Error", "Give correct Bird Qty Entry for for "
										+ product1.getValue() + "[" + mAttributeSetInstanceFromDesc + "]");
								isEntered = false;// 29 July 09
								return;
							}

							/*
							 * if(birdQty.compareTo(Env.ZERO)<=0) { FDialog.error(m_WindowNo, form, "Error",
							 * "Sold qty can not be less than/equal Zero .["+product1.getName()+"-\n"+
							 * product1.getValue()+""+"]-"+mAttributeSetInstanceFromDesc);
							 * isEntered=false;// 29 July 09 return; } if(birdQty.compareTo(m_AvlQty)==1) {
							 * FDialog.error(m_WindowNo, form, "Error",
							 * "Sold Qty must be less than/equal BirdQty in shed for "+productName+"["+
							 * mAttributeSetInstanceFromDesc+"]."); isEntered=false;// 29 July 09 return; }
							 * BigDecimal convertedKg= new
							 * BigDecimal(((Textbox)CovertedList.get(i)).getValue());
							 * if(convertedKg.compareTo(Env.ZERO)<=0) { FDialog.error(m_WindowNo, form,
							 * "Error",
							 * "conversionRate can not be less than/equal Zero .["+product1.getName()+"-\n"+
							 * product1.getValue()+""+"]-"+mAttributeSetInstanceFromDesc);
							 * isEntered=false;// 29 July 09 return; } BigDecimal maxRate=new
							 * BigDecimal("10"); BigDecimal convertionRate = Env.ZERO; //03 July 10 try {
							 * convertionRate=convertedKg.divide(birdQty, 10, BigDecimal.ROUND_HALF_UP); }
							 * catch(Exception conversionRateEx) {
							 * System.out.println("conversionRateEx::"+conversionRateEx);
							 * FDialog.error(m_WindowNo, form, "Error",
							 * "["+product1.getName()+"-\n"+product1.getValue()+""+"]-"+
							 * mAttributeSetInstanceFromDesc+"Error:"+conversionRateEx); isEntered=false;//
							 * 29 July 09 return; } System.out.println("conversionRate:::"+convertionRate);
							 * if(convertionRate.compareTo(maxRate)>=0) { FDialog.error(m_WindowNo, form,
							 * "Error",
							 * "conversionRate can not be greater than ten .["+product1.getName()+"-\n"+
							 * product1.getValue()+""+"]-"+mAttributeSetInstanceFromDesc);
							 * isEntered=false;// 29 July 09 return; }
							 * 
							 * /** Rifat Added 17 nov 2015 for inventory checking
							 */
							String m_attributesetInsFromId_str1 = (String) m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId1 = Integer.parseInt(m_attributesetInsFromId_str);
							BigDecimal avalQtyNow = isAvailableProducts(AD_Org_ID, M_Locator_ID, product1.get_ID(),
									m_attributesetInsFromId1);
							if (avalQtyNow.compareTo(birdQty) == -1) {
								FDialog.error(m_WindowNo, form, "Error",
										"Bird Qty must be less than/equal BirdQty in shed." + "<br> Product ("
												+ product1.getValue() + ") " + product1.getName()
												+ "<br> Available Qty : " + avalQtyNow + "<br> Entered Qty  : "
												+ birdQty + "<br> Shortage Qty :" + avalQtyNow.subtract(birdQty));
								isEntered = false;
								return;
							}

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

				// 07 June 09
				/*
				 * Stopped by Shohorab on 08Apr2021 String isPosted=isPosted();
				 * if(isPosted!=null && !isPosted.equals("")) { FDialog.error(m_WindowNo, form,
				 * "Error", isPosted); isEntered=false;// 29 July 09 return ; }
				 */

				// System.out.println("isAtLeastOneSelected:::"+isAtLeastOneSelected);
				HashMap selectedMap = new HashMap();
				for (int i = 0; i < m_selectionList.size(); i++) {
					String mAttributeSetInstanceToDesc = "";
					if (isSelectionSelected(m_selectionList.get(i))) {
						int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
						product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
						productName = product1.getValue();
						Object m_attributesetInsValue = null;
						int M_AttributeSetInstance_ID = 0;

						if (m_attributesetInsList.get(i) != null) {
							m_attributesetInsValue = (Object) ((WPAttributeEditor2) m_attributesetInsList.get(i))
									.getValue();
							if (m_attributesetInsValue != null) {
								// M_AttributeSetInstance_ID = Integer.valueOf(
								// m_attributesetInsValue+"").intValue();

								// =======try catch block Added by shusmita on 2020-06-12
								try {
									M_AttributeSetInstance_ID = Integer.valueOf(m_attributesetInsValue + "").intValue();
								} catch (Exception e1) {
									M_AttributeSetInstance_ID = 0;
								}
								// ====End by shusmita
							}
							MAttributeSetInstance mAttributeSetInstanceTo = new MAttributeSetInstance(ctx,
									M_AttributeSetInstance_ID, null);
							mAttributeSetInstanceToDesc = mAttributeSetInstanceTo.getDescription();
						}

						String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId = Integer.parseInt(m_attributesetInsFromId_str);

						MAttributeSetInstance mAttributeSetInstanceFrom = new MAttributeSetInstance(ctx,
								m_attributesetInsFromId, null);
						String mAttributeSetInstanceFromDesc = mAttributeSetInstanceFrom.getDescription();

						String firstVal_from = "", firstVal_to = "";
						String anotherVal = "";
						if (mAttributeSetInstanceFromDesc != null && !mAttributeSetInstanceFromDesc.equals("---")) {
							StringTokenizer st = new StringTokenizer(mAttributeSetInstanceFromDesc, "_");
							int count = 0;
							while (st.hasMoreTokens()) {
								if (count == 0) {
									firstVal_from = st.nextToken();
									count++;
									continue;
								} else {
									anotherVal = st.nextToken();
									count++;
								}
							}
						}

						System.out.println("mAttributeSetInstanceToDesc::" + mAttributeSetInstanceToDesc);

						if (mAttributeSetInstanceToDesc != null && !mAttributeSetInstanceToDesc.equals("---")) {
							StringTokenizer st = new StringTokenizer(mAttributeSetInstanceToDesc, "_");
							int count = 0;
							while (st.hasMoreTokens()) {
								if (count == 0) {
									firstVal_to = st.nextToken();
									count++;
									continue;
								} else {
									anotherVal = st.nextToken();
									count++;
								}
							}
							// 05 Aprl 10
							if (!firstVal_from.equals(firstVal_to)) {
								FDialog.error(m_WindowNo, form, "Error", "FlockID is not same for product :"
										+ productName + "\nPlease select correct FlockID. ");
								isEntered = false;// 29 July 09
								return;
							}
						}
						// 4 July 09
						String key = productName + "#" + mAttributeSetInstanceFromDesc + "#"
								+ mAttributeSetInstanceToDesc;
						BigDecimal birdQty = new BigDecimal(((Textbox) m_BirdQtyList.get(i)).getValue());
						BigDecimal convertedKg = new BigDecimal(((Textbox) CovertedList.get(i)).getValue());
						Vector v = new Vector();
						v.add(0, "" + birdQty);
						v.add(1, "" + convertedKg);
						selectedMap.put(key, v);
					}
				}

				// 25 June 09
				String msg1 = "<br><b><font size=1>Confirm Production Qty.</font></b>";
				String selectedMsg = "";
				BigDecimal total_convertedToKg_b = Env.ZERO;
				System.out.println("selectedMap::" + selectedMap);
				if (selectedMap != null && selectedMap.size() > 0) {
					Iterator iterator = selectedMap.keySet().iterator();

					String givenProductList_msg = "";
					while (iterator.hasNext()) {
						String key = (String) iterator.next();
						StringTokenizer st = new StringTokenizer(key, "#");
						int count = 0;
						String prodName1 = "";
						String fromAttrib = "";
						String toAttrib = "";
						while (st.hasMoreTokens()) {
							if (count == 0) {
								prodName1 = st.nextToken();
							}
							if (count == 1) {
								fromAttrib = st.nextToken();
							}
							if (count == 2) {
								toAttrib = st.nextToken();
							}
							count++;
						} // st.hasMoreTokens() loop end
						Vector v = (Vector) selectedMap.get(key);
						String birdQty = (String) v.get(0);
						String convertedKg = (String) v.get(1);
						BigDecimal birdQty_b = new BigDecimal(birdQty);
						BigDecimal convertedToKg_b = new BigDecimal(convertedKg);
						// BigDecimal convertionRate=convertedToKg_b.divide(birdQty_b);
						// 04 July 10
						BigDecimal convertionRate = Env.ZERO;
						try {
							// convertionRate=convertedToKg_b.divide(birdQty_b, 10,
							// BigDecimal.ROUND_HALF_UP);
							convertionRate = convertedToKg_b.divide(birdQty_b, 2, BigDecimal.ROUND_HALF_UP);
							// convertionRate= convertionRate.setScale(2);
						} catch (Exception conversionRateEx) {
							System.out.println("conversionRateEx::" + conversionRateEx);
							FDialog.error(m_WindowNo, form, "Error", "[" + product1.getName() + "-\n"
									+ product1.getValue() + "" + "]-Error:" + conversionRateEx);
							isEntered = false;// 29 July 09
							return;
						}

						total_convertedToKg_b = total_convertedToKg_b.add(convertedToKg_b);
						if (toAttrib == null || toAttrib.equals("null")) {
							toAttrib = "";
						}

						selectedMsg = selectedMsg + "" + "<tr BGCOLOR='#87AFC7'>" + "<td><font size=1>" + prodName1
								+ "</font></td>" + "<td BGCOLOR='#FFFF00'>" + "<table>"
								+ "<tr><td align='right'><font size=1>From:</font></td><td><font size=1>" + fromAttrib
								+ "</font></td></tr>"
								+ "<tr><td align='right'><font size=1>To:</font></td><td><font size=1>" + toAttrib
								+ "</font></td></tr>" + "</table>" + "</td>" + "<td BGCOLOR='#4E9258'>" + "<table>"
								+ "<tr><td align='right'><font size=1>Bird:</font></td><td><font size=1>" + birdQty
								+ "</font></td></tr>"
								+ "<tr><td align='right'><font size=1>ConvertionRate:</font></td><td><font size=1>"
								+ convertionRate + "</font></td></tr>"
								+ "<tr><td align='right'><font size=1>Meat[Kg]:</font></td><td><font size=1>"
								+ convertedToKg_b + "</font></td></tr>" + "</table>" + "</td>" + "</tr>";
						System.out.println("givenProductList_hm::" + givenProductList_hm);
						if (givenProductList_hm != null && givenProductList_hm.size() > 0
								&& givenProductList_hm.containsKey(key)) {
							givenProductList_msg = "";
							HashMap hm = (HashMap) givenProductList_hm.get(key);
							Iterator iterator1 = hm.keySet().iterator();
							boolean isAdded = false;
							while (iterator1.hasNext()) {
								if (!isAdded) {
									givenProductList_msg = givenProductList_msg + "" + "<tr><td colspan=4>"
											+ "<table border='1'>" + "<tr>" + "<td><font size=-2>ProductVal</font></td>"
											+ "<td><font size=-2>ProductName</font></td>"
											+ "<td><font size=-2>Qty</font></td>" + "</tr>";
									isAdded = true;
								}
								String key1 = (String) iterator1.next();
								Vector v1 = (Vector) hm.get(key1);
								String prodValue = (String) v1.get(0);
								String prodName = (String) v1.get(1);
								BigDecimal givenQty = (BigDecimal) v1.get(2);
								givenProductList_msg = givenProductList_msg + "" + "<tr>" + "<td><font size=-2>"
										+ prodValue + "</font></td>" + "<td><font size=-2>" + prodName + "</font></td>"
										+ "<td><font size=-2>" + givenQty + "</font></td>" + "</tr>";
							} // iterator1. hasNext() loop end
							if (isAdded) {
								givenProductList_msg = givenProductList_msg + "" + "</table>" + "</td></tr>";
							}
						} // givenProductList_hm !=null if end
						selectedMsg = selectedMsg + givenProductList_msg;
					} // iterator. hasNext() while loop end

					selectedMsg = selectedMsg + "" + "<tr>" + "<td colspan=3><font size=-2>Total ConvertedToKg:"
							+ total_convertedToKg_b + "</font></td>" + "</tr>";

					selectedMsg = msg1 + "" + "<table border='1'>" + selectedMsg + "</table>";
				} // selectedMap !=null if end

				// ===========================Adjustment entry
				String selectedMsg2 = "";
				isfeedShortage = false;
				
				if (AdjustmentOrderList.size() > 0) {
					HashMap salesMap = new HashMap(); // 12 Oct 09
					String msg2 = "<br><b><font size=1>Adjustment entry.</font></b>";
					selectedMsg2 = selectedMsg2 + "" + "<tr><td colspan=4>" + "<table border='1'>" + "<tr >"
							+ "<td BGCOLOR='#FFFF00' colspan=2 ><font size=-2>ProductVal</font></td>"
							+ "<td BGCOLOR='#4E9258' colspan=4 ><font size=-2>ProductName</font></td>"
							+ "<td BGCOLOR='#87AFC7' colspan=2><font size=-2>Adjust Qty</font></td>" 
							+ "<td BGCOLOR='#87AFC7' colspan=2><font size=-2>Shortage Qty</font></td>" 
							+ "</tr>";

					// ===================Adjustment entry
					for (int j = 0; j < AdjustmentOrderList.size(); j++) {
						Vector productLine = (Vector) AdjustmentOrderList.get(j);

						int Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
						MProduct bproduct = new MProduct(Env.getCtx(), Product_ID, null);

						WNumberEditor qty_box = (WNumberEditor) productLine.get(2);
						BigDecimal qty = (BigDecimal) qty_box.getValue();
						
						WNumberEditor qty_box2 = (WNumberEditor) productLine.get(4);
						BigDecimal shortageQty = (BigDecimal) qty_box2.getValue();
						
						if(shortageQty == null)
							shortageQty = Env.ZERO;
						

						selectedMsg2 = selectedMsg2 + "" + "<tr>" + "<td BGCOLOR='#FFFF00'colspan=2 ><font size=-2>"
								+ bproduct.getValue() + "</font></td>"
								+ "<td BGCOLOR='#4E9258' colspan=4><font size=-2>" + bproduct.getName() + "</font></td>"
								+ "<td BGCOLOR='#87AFC7' colspan=2><font size=-2>" + qty + "</font></td>" 
								+ "<td BGCOLOR='#87AFC7' colspan=2><font size=-2>" + shortageQty + "</font></td>" 
								+ "</tr>";

						// 12 Oct 09
						Vector v = new Vector();
						BigDecimal sumQty = Env.ZERO;
						//BigDecimal qty2 = qty;
						if(shortageQty == null)
							shortageQty = Env.ZERO;
						
						BigDecimal qty2 = qty.add(shortageQty);
						if (salesMap.containsKey("" + Product_ID)) {
							v = (Vector) salesMap.get("" + Product_ID);
							BigDecimal qty1 = Env.ZERO;
							qty1 = (BigDecimal) v.get(1);
							sumQty = qty1.add(qty2);
							v.set(1, sumQty);
						} else {
							sumQty = qty2;
							v.add(0, bproduct.getValue());
							v.add(1, sumQty);
							salesMap.put("" + Product_ID, v);
						}
						//////////////////////////////////////////////////////////////////
						// prodMap.put(""+Product_ID, salesQty); //09 Aug 10
// for std cost
						if (bproduct.get_ID() > 1) {
							String costingMethod = bproduct.getCostingMethod(as);
							if (costingMethod == null) {

								FDialog.error(m_WindowNo, form, "No Costing Method For Product: " + bproduct.getValue()
										+ "-" + bproduct.getName());
								isEntered = false;// 29 July 09
								return;
							}
							if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

								//FDialog.error(m_WindowNo, form, "COSTINGMETHOD_StandardCosting Mandatory For Product: "
									//	+ bproduct.getValue() + "-" + bproduct.getName());
								//isEntered = false;// 29 July 09
								//return;
							}else {
								int M_AttributeSet_ID = bproduct.getM_AttributeSet_ID();
								if (M_AttributeSet_ID < 1) {
	
									FDialog.error(m_WindowNo, form,
											"M_AttributeSet_ID setup Not Found For Product: " + bproduct.getValue() + "-"
													+ bproduct.getName() + " <br> Please contact with IT dept.");
									isEntered = false;// 29 July 09
									return;
								}
								if (bproduct != null && bproduct.get_ID() > 1 && bproduct.isItem()) {
									BigDecimal cost = getCurrentcost(bproduct, null);
									if (cost.signum() != 1) {
	
										FDialog.error(m_WindowNo, form,
												"Product Standard Cost (Cost Element=Material) Not found. Product: "
														+ bproduct.getValue() + "-" + bproduct.getName());
										isEntered = false;// 29 July 09
										return;
									}
								}
							}
						}
//end

					}

					// 12 Oct 09
					BigDecimal qty3 = Env.ZERO;
					selectedMsg2 = selectedMsg2 + "<tr><td colspan=4>";
					Set entries = salesMap.entrySet();
					Iterator it = entries.iterator();
					while (it.hasNext()) {
						Map.Entry entry = (Map.Entry) it.next();
						Vector v1 = new Vector();
						v1 = (Vector) entry.getValue();
						String prodVal = (String) v1.get(0);
						BigDecimal qty1 = (BigDecimal) v1.get(1);
						String str = prodVal + ":" + qty1;
						selectedMsg2 = selectedMsg2 + "" + "<tr >" + "<td BGCOLOR='#87AFC7'><font size=-2>" + prodVal
								+ "</font></td>" + "<td BGCOLOR='#FFFF00'><font size=-2>" + qty1 + "</font></td>"
								+ "</tr>";
						qty3 = qty3.add(qty1);
					}
					selectedMsg2 = selectedMsg2 + "</td></tr>";
					selectedMsg2 = selectedMsg2 + "" + "<tr>" + "<td ><font size=-2>GrantTotal:</font></td>"
							+ "<td colspan=3><font size=-1><center>Total:<b>" + qty3 + "</center></b></font></td>"
							+ "</tr>" + "";

					selectedMsg2 = msg2 + "" + selectedMsg2 + "</table>";
				}

				// end Adjustment entry

				// selectedMsg=selectedMsg+selectedMsg2;
				// ===========================

				// inventory checking
				// =================isBatch close
				/*
				 * if(isSelectionSelected(isBatchClose)) {
				 * 
				 * boolean isavailablestorage = checkAvailabeQtyfromBatch(M_Batch_ID);
				 * 
				 * if(isavailablestorage) {
				 * //System.out.println("conversionRateEx::"+conversionRateEx);
				 * FDialog.error(m_WindowNo, form,
				 * "Error","Feed, Medicine, Vaccine, Chemical is available in selected batch, Cannot close."
				 * ); isEntered=false;// 29 July 09 return; }
				 * 
				 * }
				 */
				
				ArrayList inventoryData = checkAvailabeQtyfromBatchAll(M_Batch_ID);
				if (isSelectionSelected(isBatchClose)) {

					for (int j = 0; j < AdjustmentOrderList.size(); j++) {
						Vector productLine = (Vector) AdjustmentOrderList.get(j);

						int Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
						MProduct bproduct = new MProduct(Env.getCtx(), Product_ID, null);

						WNumberEditor qty_box = (WNumberEditor) productLine.get(2);
						BigDecimal qty = (BigDecimal) qty_box.getValue();

						// if(qty.compareTo(Env.ZERO)==1) {
						BigDecimal existingQty = checkAvailabeQtyfromBatch(M_Batch_ID, Product_ID);

						if (qty.compareTo(existingQty) == 1) {

							FDialog.error(m_WindowNo, form, "Error",
									"Entered qty is greater than Available Qty for product " + bproduct.getValue());
							isEntered = false;// 29 July 09
							return;
						}

						WNumberEditor qty_box2 = (WNumberEditor) productLine.get(4);
						BigDecimal shortageQty = (BigDecimal) qty_box2.getValue();
						
						if(shortageQty == null)
							shortageQty = Env.ZERO;
						
						if(shortageQty != null && shortageQty.compareTo(Env.ZERO)  == 1) {
							isfeedShortage = true;
						}

						//BigDecimal newQty = existingQty.subtract(qty);
						BigDecimal newQty = existingQty.subtract(qty.add(shortageQty));

						// if(newQty.compareTo(Env.ZERO) ==1 ) {
						if (newQty.compareTo(Env.ZERO) != 0) {

							FDialog.error(m_WindowNo, form, "Error",
									"Feed/Medicine/Vaccine/Chemical is available in selected batch, Cannot close.\n Product: "
											+ bproduct.getValue());
							isEntered = false;// 29 July 09
							return;
						}

						for (int m = 0; m < inventoryData.size(); m++) {

							Vector productLine1 = (Vector) inventoryData.get(m);

							int Product_ID1 = Integer.valueOf(productLine1.get(0) + "").intValue();
							// MProduct bproduct=new MProduct(Env.getCtx(),Product_ID,null);
							if (Product_ID1 == Product_ID) {
								productLine1.set(1, newQty);
								inventoryData.set(m, productLine1);
								break;
							}

							// }

						}

					}
					// ==Again check inventory

					for (int m = 0; m < inventoryData.size(); m++) {

						Vector productLine1 = (Vector) inventoryData.get(m);
						int Product_ID1 = Integer.valueOf(productLine1.get(0) + "").intValue();
						MProduct bproduct = new MProduct(Env.getCtx(), Product_ID1, null);
						BigDecimal Qty = (BigDecimal) productLine1.get(1);
						// if(Qty.compareTo(Env.ZERO) ==1 ) {
						if (Qty.compareTo(Env.ZERO) != 0) {

							FDialog.error(m_WindowNo, form, "Error",
									"Feed/Medicine/Vaccine/Chemical is available in selected batch, Cannot close. \n Product : "
											+ bproduct.getValue());
							isEntered = false;// 29 July 09
							return;
						}

					}

				} else {

					for (int j = 0; j < AdjustmentOrderList.size(); j++) {
						Vector productLine = (Vector) AdjustmentOrderList.get(j);

						int Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
						MProduct bproduct = new MProduct(Env.getCtx(), Product_ID, null);

						WNumberEditor qty_box = (WNumberEditor) productLine.get(2);
						BigDecimal qty = (BigDecimal) qty_box.getValue();

						if (qty.compareTo(Env.ZERO) == 1) {
							BigDecimal existingQty = checkAvailabeQtyfromBatch(M_Batch_ID, Product_ID);

							// BigDecimal newQty = existingQty.subtract(qty);

							if (qty.compareTo(existingQty) == 1) {

								FDialog.error(m_WindowNo, form, "Error",
										"Entered qty is greater than Available Qty for product " + bproduct.getValue());
								isEntered = false;// 29 July 09
								return;
							}

						}

					}
				}

				/*
				 * without DC Meat convert @11jul2023
				 */
				
				boolean withoutDC = isSelectionSelected(isWithoutDC);
				
				if(m_selectionListDC.size() > 0) {
					if(withoutDC) {
						FDialog.error(m_WindowNo, form, "Error", "DC exists but 'Without DC' selected");
						isEntered = false; 
						return;
					}
				}
							 
				
				if(!withoutDC) {
				// =========================== DC 
				BigDecimal TotalQty = Env.ZERO;
				BigDecimal gradTotalPrice = Env.ZERO;
				isAtLeastOneSelected = false;
				
				for (int i = 0; i < m_selectionListDC.size(); i++) {
					if (isSelectionSelected(m_selectionListDC.get(i))) {
						
						isAtLeastOneSelected = true;
						
						Vector productLine = (Vector) DCList.get(i);
																	
						int M_Product_ID = ((Integer) productLine.get(9)).intValue();
						
						if(M_Product_ID != Meat_Product_ID) {
							
							FDialog.error(m_WindowNo, form, "Error", "Product not valid");
							isEntered = false;// 29 July 09
							return;
						}
						
						WNumberEditor salesQtyField = (WNumberEditor) productLine.get(4);
						WNumberEditor salespriceField = (WNumberEditor) productLine.get(7);
						WNumberEditor grandTotalField = (WNumberEditor) productLine.get(8);
						
						product1 = new MProduct(Env.getCtx(), M_Product_ID, null);
						productName = product1.getName();

						BigDecimal salesQty= (BigDecimal)salesQtyField.getValue();
						
						TotalQty = TotalQty.add(salesQty);

						if (salesQty.compareTo(meat_AvlQty) == 1) {
							
							String msg = "<font size=-2>Sales Qty  must be less than or equal to avlQty for "
									+ product1.getValue() + "-" + product1.getName() + "</font>";
							
							
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered = false;// 29 July 09
							return;
						}
						if (salesQty.compareTo(Env.ZERO) <= 0) {
							
							String msg = "<font size=-2>Sales Qty can not be less than/equal Zero for "
									+ product1.getValue() + "-" + product1.getName() + "</font>";
							
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered = false;// 29 July 09
							return;
						}
											
						 
						BigDecimal salesPrice = (BigDecimal) salespriceField.getValue();
												
						if(salesPrice.compareTo(Env.ZERO)<=0)
						{
							String msg="<font size=-2>Sales Price can not be less than/equal Zero for "+product1.getValue()+"-"+product1.getName()+"</font>";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered=false;// 29 July 09
							return;
						}
												
						BigDecimal totalPrice = Env.ZERO;
						totalPrice = salesQty.multiply(salesPrice);

						
						gradTotalPrice = gradTotalPrice.add(totalPrice);
						
						/*
						givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
								+ "<td BGCOLOR='#87AFC7'><font size=-2>" + productLine.get(1)+ "</font></td>"
								+ "<td BGCOLOR='#4E9258'><font size=-2>"+ productLine.get(2) + "</font></td>"
								+ "<td BGCOLOR='#66FFCC'><font size=-2>" + salesQty+ "</font></td>" 
								+ "<td BGCOLOR='#66FFCC'><font size=-2>" + salesPrice + "</font></td>"
								+ "<td BGCOLOR='#66FFCC'><font size=-2>" + totalPrice + "</font></td>" + "</tr>";

						*/
					}
				}
				
				if (!isAtLeastOneSelected) {
					FDialog.error(m_WindowNo, form, "Error",
							"No record has been selected from Sales Order .Please click on Cancel to exit.");
					isEntered = false;// 29 July 09
					return;
				}
				
				if(TotalQty.compareTo(meat_AvlQty) != 0) {
					String msg = "<font size=-2>Sales Qty mismatched with  for "
							+ product1.getValue() + "-" + product1.getName() + "</font>";
					
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered = false;// 29 July 09
					return;
				}
				}
				
				// ===========================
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
				
				int AD_Org_ID = 0;
				Object orgFieldvalue = null;
				orgFieldvalue = orgField.getValue();
				if (orgFieldvalue != null) {
					AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
				} else {
				}
				int bp_Org_ID = getbranch(m_C_BPartner_ID);
				
				if(AD_Org_ID != bp_Org_ID) {
					FDialog.error(m_WindowNo, form, "Error", "Org not matched for selected bp");
					isEntered = false;// 29 July 09
					return;
				}
				
				shorageBirdSP_ID  =  getProduct("s1052");
				shorageFeedSP_ID =  getProduct("s1053");

				if (shorageBirdSP_ID <= 0) {

					FDialog.error(m_WindowNo, form, "Error", "Service Product for Bird Shortage  not found ");
					isEntered = false;// 29 July 09
					return;

				}
				
				if (shorageFeedSP_ID <= 0) {

					FDialog.error(m_WindowNo, form, "Error", "Service Product for Feed Shortage  not found ");
					isEntered = false;// 29 July 09
					return;

				}
				
				

				try {
					FDialog.ask(m_WindowNo, form, selectedMsg + selectedMsg2, new Callback<Boolean>() {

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
														trx.rollback();
														deleteAllRecords();
													}
												}
												System.out.println("WConvertToKG Production.java-----Committing ...");
												System.out.println("trxName:" + trxName + "Trx:" + trx);
												/*
												 * try { trx.commit(true); trx.close(); } catch (IllegalStateException
												 * e1) { e1.printStackTrace();
												 * System.out.println("e1:::"+e1.getMessage());
												 * errMsg="\n Error .Production order is not complete. [IllegalStateException]."
												 * ; trx.rollback(); } catch (SQLException e2) { e2.printStackTrace();
												 * System.out.println("e2:::"+e2.getMessage());
												 * errMsg="\n Error .Production order is not complete [SQLException].";
												 * trx.rollback(); }
												 */
												try {
													SessionManager.getAppDesktop().closeActiveWindow();
												} catch (Exception e3) {
													System.out.println(
															"Active Desktop closing exception e3:::" + e3.getMessage());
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
											FDialog.info(m_WindowNo, form, info);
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
			}
			// ===========================
			else if (source == addbtn) {
				boolean isSelected = false;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isSelected = true;
						break;
					}
				}
				if (isSelected == false) {
					FDialog.error(m_WindowNo, "Error",
							" No record has been selected for batch.Please click on Cancel to exit. ");
					return;
				}

				if (add_M_Product_ID < 1) {
					FDialog.error(m_WindowNo, "Error", " Adjustment Product Not Found");
					return;
				}

				// ===warehouse=====

				BigDecimal enter_qty = (BigDecimal) productAmt.getValue();
				
				BigDecimal shortage_qty = (BigDecimal) feedshortagefield.getValue();
				
				//=============== both
				if ( enter_qty.compareTo(Env.ZERO) != 0 && (shortage_qty != null &&  shortage_qty.compareTo(Env.ZERO) != 0 ) )  {
					
					
					BigDecimal avalQty = (BigDecimal) productqtyavalfield.getValue();					
					BigDecimal totalQty = enter_qty.add(shortage_qty);
					
					if(totalQty.compareTo(avalQty) == 1) {
						
						FDialog.error(m_WindowNo, "Error", "Enter correct Adjustment Qty/Shortage Qty");
						return;
					}

					
					boolean isExist = false;
					MProduct bproduct = new MProduct(Env.getCtx(), add_M_Product_ID, null);
					for (int i = 0; i < adjustmentEntry.size(); i++) {
						Vector productLine = (Vector) adjustmentEntry.get(i);
						int m_Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
						if (m_Product_ID == add_M_Product_ID) {
							productReqAmt = (WNumberEditor) productLine.get(2);
							productReqAmt.setValue(enter_qty);
														
							feedSAmt = (WNumberEditor) productLine.get(4);
							feedSAmt.setValue(shortage_qty);
							
							isExist = true;

							break;
						}
					}
					if (isExist == false) {

						productReqAmt = new WNumberEditor("productReqAmt", false, false, true, DisplayType.Quantity,
								"");
						productReqAmt.setValue(enter_qty);
						productReqAmt.addValueChangeListener(this);
						Textbox description = new Textbox();
						
						feedSAmt =  new WNumberEditor("feedSAmt", false, false, true, DisplayType.Quantity,
								"");
						feedSAmt.setValue(shortage_qty);

						Vector line = new Vector();
						line.add(M_Batch_ID);
						line.add(add_M_Product_ID);
						line.add(productReqAmt);
						line.add(description);
						line.add(feedSAmt);
						AdjustmentOrderList.add(line);

					}				
				}
				else if( shortage_qty != null && shortage_qty.compareTo(Env.ZERO) != 0) {
					
					BigDecimal avalQty = (BigDecimal) productqtyavalfield.getValue();					
					BigDecimal totalQty = shortage_qty;
					
					if(totalQty.compareTo(avalQty) == 1) {
						
						FDialog.error(m_WindowNo, "Error", "Enter correct Shortage Qty");
						return;
					}

					
					boolean isExist = false;
					MProduct bproduct = new MProduct(Env.getCtx(), add_M_Product_ID, null);
					for (int i = 0; i < adjustmentEntry.size(); i++) {
						Vector productLine = (Vector) adjustmentEntry.get(i);
						int m_Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
						if (m_Product_ID == add_M_Product_ID) {
							productReqAmt = (WNumberEditor) productLine.get(2);
							productReqAmt.setValue(enter_qty);
														
							feedSAmt = (WNumberEditor) productLine.get(4);
							feedSAmt.setValue(shortage_qty);
							
							isExist = true;

							break;
						}
					}
					if (isExist == false) {

						productReqAmt = new WNumberEditor("productReqAmt", false, false, true, DisplayType.Quantity,
								"");
						productReqAmt.setValue(enter_qty);
						productReqAmt.addValueChangeListener(this);
						Textbox description = new Textbox();
						
						feedSAmt =  new WNumberEditor("feedSAmt", false, false, true, DisplayType.Quantity,
								"");
						feedSAmt.setValue(shortage_qty);

						Vector line = new Vector();
						line.add(M_Batch_ID);
						line.add(add_M_Product_ID);
						line.add(productReqAmt);
						line.add(description);
						line.add(feedSAmt);
						AdjustmentOrderList.add(line);

					}								
				}

				else if (enter_qty.compareTo(Env.ZERO) != 0) {

					boolean isExist = false;
					MProduct bproduct = new MProduct(Env.getCtx(), add_M_Product_ID, null);
					for (int i = 0; i < adjustmentEntry.size(); i++) {
						Vector productLine = (Vector) adjustmentEntry.get(i);
						int m_Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
						if (m_Product_ID == add_M_Product_ID) {
							productReqAmt = (WNumberEditor) productLine.get(2);
							productReqAmt.setValue(enter_qty);
							isExist = true;

							break;
						}
					}
					if (isExist == false) {

						productReqAmt = new WNumberEditor("productReqAmt", false, false, true, DisplayType.Quantity,
								"");
						productReqAmt.setValue(enter_qty);
						productReqAmt.addValueChangeListener(this);
						Textbox description = new Textbox();
						
						feedSAmt =  new WNumberEditor("feedSAmt", false, false, true, DisplayType.Quantity,
								"");
						feedSAmt.setValue(shortage_qty);

						Vector line = new Vector();
						line.add(M_Batch_ID);
						line.add(add_M_Product_ID);
						line.add(productReqAmt);
						line.add(description);
						line.add(feedSAmt);
						AdjustmentOrderList.add(line);

					}

				} else {
					FDialog.error(m_WindowNo, "Error", " Enter Correct Adjustment/Shortage Qty");
					return;
				}
				addAdjustmentDisplay();
				productAmt.setValue(null);
				addproductSearch.setValue(null);
				productqtyavalfield.setValue(null);
				feedshortagefield.setValue(null);
			}
			// =========================================
			else {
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
				createMainPanel();
				enableOK();
				
			}
				//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//
			addAdjustmentPanel();
			addAdjustmentDisplay();
			addDCPanel();
				//=====================end ==@Delivery chalan @ ayesha @  25jun2023 @========================//
		} 
		
		//============= technical off@ 13 aug 2023@==============
		else if (source == technicalofficerField) {
			
			tech_officer_ID=0;
			technicalofficerField2.setValue(null);
			ListItem listitemLocator = technicalofficerField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				tech_officer_ID = Integer.valueOf(locatorFieldvalue + "").intValue();				
			}
		}
		//end
		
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
		}
		// =========================
		else if (source == BatchField) {
			ListItem listitemBatch = BatchField.getSelectedItem();
			KeyNamePair BatchFieldKeyNamePair = null;
			Object BatchFieldvalue = null;

			if (listitemBatch != null) {
				BatchFieldKeyNamePair = (KeyNamePair) listitemBatch.getValue();
				BatchFieldvalue = BatchFieldKeyNamePair.getKey();
				M_Batch_ID = Integer.valueOf(BatchFieldvalue + "").intValue();

			}
			// ==moveData
			// if(M_Batch_ID>0) {

			BatchFeedList.clear();
			BatchFeedList = getBatchdata(M_Batch_ID);
			DCList.clear();
			
			createMainPanel();
			addAdjustmentPanel();
			addAdjustmentDisplay();
	//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//
			DCList = getMeatfromBatch(M_Batch_ID);
			addDCPanel();
	//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//	
			
			//=============techinical off@13aug2023@=================
			tech_officer_ID =0;
			technicalofficerField2.setValue(null);
			technicalofficerField.removeAllItems();
			KeyNamePair[] technicalofficerKeyNamePair = gettechnicalofficers(M_Batch_ID);
			for (int i = 0; i < technicalofficerKeyNamePair.length; i++) {
				technicalofficerField.appendItem(technicalofficerKeyNamePair[i].getName(), technicalofficerKeyNamePair[i]);
			}
			//end
			
			enableOK();
			// }
		} else if (source instanceof Textbox) {

			for (int i = 0; i < excessQtyList.size(); i++) {

				Textbox tb = (Textbox) excessQtyList.get(i);
				if (source == tb) {
					for (int j = 0; j < shortageQtyList.size(); j++) {
						Textbox tb1 = (Textbox) shortageQtyList.get(j);
						tb1.setValue("0");
					}

				}

			}

			for (int i = 0; i < shortageQtyList.size(); i++) {
				Textbox tb = (Textbox) shortageQtyList.get(i);
				if (source == tb) {
					for (int j = 0; j < excessQtyList.size(); j++) {
						Textbox tb1 = (Textbox) excessQtyList.get(j);
						tb1.setValue("0");
					}

				}
			}

		}
		// =======================
		else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed

	private boolean getTransitMoveExist(int m_Batch_ID) {
		String sql = "select 1 from M_Movement where m_Batch_ID = " +m_Batch_ID + " and processed = 'N' "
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

	private ArrayList checkAvailabeQtyfromBatchAll(int m_Batch_ID) {

		ArrayList data = new ArrayList();

		BigDecimal qtyonhand = Env.ZERO;
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(

				"	select sum(bl.qtyonhand), max(bl.M_Product_ID )  from " + "		m_batch b "
						+ "		join m_batchline bl on(b.m_batch_ID = bl.m_batch_ID) " + "		where b.m_batch_ID = "
						+ m_Batch_ID +
						// " and bl.moveproducttype in('Feed','Medicine','Vaccine','Chemical')" +
						"		and bl.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale' , 'Challan','MeatMove' ) " + // ,'Bird')\n"
																												// +
						// " group by bl.moveproducttype, bl.M_Product_ID "
						"		group by  bl.M_Product_ID ");

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				/*
				 * qtyonhand= rs.getBigDecimal(1); if(qtyonhand.compareTo(Env.ZERO)==1) { return
				 * true; }
				 */
				Vector line = new Vector();
				line.add(rs.getInt(2));
				line.add(rs.getBigDecimal(1));
				data.add(line);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;// false;
	}

	private BigDecimal checkAvailabeQtyfromBatch(int m_Batch_ID, int M_Product_ID) {

		// ArrayList data = new ArrayList();

		BigDecimal qtyonhand = Env.ZERO;
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(

				"	select sum(bl.qtyonhand), max(bl.M_Product_ID )  from " + "		m_batch b "
						+ "		join m_batchline bl on(b.m_batch_ID = bl.m_batch_ID) " + "		where b.m_batch_ID = "
						+ m_Batch_ID +
						// " and bl.moveproducttype in('Feed','Medicine','Vaccine','Chemical')" +
						"		and bl.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale', 'Challan','MeatMove'  )  and bl.M_Product_ID = "
						+ M_Product_ID + // ,'Bird')\n" +
						// " group by bl.moveproducttype, bl.M_Product_ID "
						"		group by  bl.M_Product_ID ");

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qtyonhand = rs.getBigDecimal(1);
				/*
				 * if(qtyonhand.compareTo(Env.ZERO)==1) { return true; } Vector line = new
				 * Vector(); line.add(rs.getInt(2)); line.add(rs.getBigDecimal(1));
				 * data.add(line);
				 */

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		if (qtyonhand == null) {
			qtyonhand = Env.ZERO;
		}
		return qtyonhand;// false;
	}

	private ArrayList getBatchdata(int M_Batch_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(

				"	SELECT coalesce(s.M_Product_ID,0), coalesce(M_BatchLine_ID,0) " + "	FROM  M_Batch batch  "
						+ "	join M_BatchLine s on(s.M_Batch_ID = batch.M_Batch_ID) "
						// +" JOIN M_Product p ON (s.Last_producedproduct_ID=p.M_Product_ID) "
						+ " where s.moveproducttype not in "
						+ " ('DOC','Meat','GC','Bird','Sale','Challan','MeatMove') "
						/*
						 * +
						 * " where s.moveproducttype in('Feed', 'Medicine','Vaccine','Chemical','Disinfectant','Others','IFT','MFG Products'"
						 * + " , 'Antibiotic' " + ") "// !=
						 */																																// 'Bird'
						+ " and s.moveproducttype  is not null "																						// "
						+ " AND s.AD_Client_ID = " + AD_Client_ID + "	AND s.M_Batch_ID = " + M_Batch_ID);

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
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

	private void addAdjustmentDisplay() {
		confirmPanel.setEnabled("Ok", false);
		if (AdjustProductColRow != null) {
			AdjustProductColRow.getChildren().clear();
		}

		if (AdjustProductRows != null) {
			AdjustProductRows.getChildren().clear();
		}

		AdjustselectionList.clear();
		AdjustdeleteList.clear();
		
		Caption title1 = new Caption("Adjustment Info");
		grpAdjustmentPanel.getChildren().clear();
		//grpAdjustmentPanel.appendChild(title1);
		grpAdjustmentPanel.setStyle("height:20%; width:99%; top: 57%; position:absolute;  overflow:auto;background:#F5F5F5");


		if (AdjustmentOrderList.size() > 0) {

			
			AdjustDataListPanel.setStyle("width:100%; height:90%;  overflow:auto");
			AdjustDataListPanel.appendChild(AdjustProductLayout);
			grpAdjustmentPanel.appendChild(AdjustDataListPanel);

			// grpSelectProd.appendChild(productListPanel);
			// productListPanel.setStyle("width:100%; height:60%;top:27%; right:1%;"
			// + " position:absolute; overflow:auto");
			// productListPanel.appendChild(productLayout);

			AdjustProductColRow = AdjustProductRows.newRow();

			Label hdr = new Label("Select");
			hdr.setStyle("font-weight: bold;color:#666699");
			// AdjustProductColRow.appendCellChild(hdr,1);

			hdr = new Label("Delete");
			hdr.setStyle("font-weight: bold;color:#666699");
			AdjustProductColRow.appendCellChild(hdr, 1);

			hdr = new Label("Product");
			hdr.setStyle("font-weight: bold;color:#666699");
			AdjustProductColRow.appendCellChild(hdr, 2);

			hdr = new Label("Category");
			hdr.setStyle("font-weight: bold;color:#666699");
			AdjustProductColRow.appendCellChild(hdr, 2);

			hdr = new Label("UOM");
			hdr.setStyle("font-weight: bold;color:#666699");
			AdjustProductColRow.appendCellChild(hdr, 2);

			hdr = new Label("Description");
			hdr.setStyle("font-weight: bold;color:#666699");
			AdjustProductColRow.appendCellChild(hdr, 2);

			hdr = new Label("Adjustment Qty");
			hdr.setStyle("font-weight: bold;color:#666699");
			AdjustProductColRow.appendCellChild(hdr, 2);
			
			hdr = new Label("Shortage Qty");
			hdr.setStyle("font-weight: bold;color:#666699");
			AdjustProductColRow.appendCellChild(hdr, 2);

			AdjustselectionList.clear();
			AdjustdeleteList.clear();

			for (int i = 0; i < AdjustmentOrderList.size(); i++) {
				Vector productLine = (Vector) AdjustmentOrderList.get(i);

				AdjustProductColRow = AdjustProductRows.newRow();

				boolean selected = true;
				String title = "";
				Checkbox cb = new Checkbox();
				cb.setSelected(true);
				cb.setEnabled(true);
				cb.addActionListener(this);
				AdjustselectionList.add(cb);
				// AdjustProductColRow.appendCellChild(cb,1);
				// cb.addEventListener(Events.ON_CHECK, this);

				selected = true;
				title = "";
				Checkbox cb2 = new Checkbox();
				cb2.setSelected(false);
				cb2.setEnabled(true);
				cb2.addActionListener(this);
				AdjustdeleteList.add(cb2);
				AdjustProductColRow.appendCellChild(cb2, 1);
				// cbd.addEventListener(Events.ON_CHECK, this);

				int M_Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
				m_productList.add(M_Product_ID);
				MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
				AdjustProductColRow.appendCellChild(new Label(bproduct.getValue() + "-" + bproduct.getName()), 2);

				String cat = bproduct.getM_Product_Category().getName();
				AdjustProductColRow.appendCellChild(new Label(cat), 2);

				String uom = bproduct.getUOMSymbol();
				AdjustProductColRow.appendCellChild(new Label(uom), 2);

				Textbox description = (Textbox) productLine.get(3);
				description.setEnabled(true);
				description.setWidth("100px");
				// description.setValue("");
				AdjustProductColRow.appendCellChild(description, 2);

				WNumberEditor qty = (WNumberEditor) productLine.get(2);
				AdjustProductColRow.appendCellChild(qty.getComponent(), 2);
				
				WNumberEditor shortageqtyf = (WNumberEditor) productLine.get(4);
				AdjustProductColRow.appendCellChild(shortageqtyf.getComponent(), 2);
			}
		}
		confirmPanel.setEnabled("Ok", true);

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
		for (int i = 0; i < AdjustdeleteList.size(); i++) {
			if (source == AdjustdeleteList.get(i)) {
				int countDeelete = i;
				try {
					FDialog.ask(m_WindowNo, form, "", "Do You Want To Delete?", new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {
									AdjustselectionList.remove(countDeelete);
									AdjustdeleteList.remove(countDeelete);
									AdjustmentOrderList.remove(countDeelete);
									addAdjustmentDisplay();

								} catch (Exception e) {
									System.out.println(e.getMessage());
								}
							} else {
								Checkbox cb = (Checkbox) AdjustdeleteList.get(countDeelete);
								cb.setSelected(false);
							}
						}
					});
				} catch (Exception e) {
					System.out.println(e.getMessage());
				}
			}
		}

		if (source == isBatchClose) {
			if (isSelectionSelected(source)) {
				for (int i = 0; i < excessQtyList.size(); i++) {
					Textbox excessQty = (Textbox) excessQtyList.get(i);
					excessQty.setEnabled(true);
				}
				for (int j = 0; j < shortageQtyList.size(); j++) {
					Textbox sQty = (Textbox) shortageQtyList.get(j);
					sQty.setEnabled(true);
				}

			} else {
				for (int i = 0; i < excessQtyList.size(); i++) {
					Textbox excessQty = (Textbox) excessQtyList.get(i);
					excessQty.setValue("0");
					excessQty.setEnabled(false);
					excessQtyList.set(i, excessQty);
				}
				for (int j = 0; j < shortageQtyList.size(); j++) {
					Textbox sQty = (Textbox) shortageQtyList.get(j);
					sQty.setValue("0");
					sQty.setEnabled(false);
					shortageQtyList.set(j, sQty);
				}
			}
						
			feedshortagefield.setReadWrite(isSelectionSelected(source));
			
		}
		

			//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//
		if(m_selectionListDC.contains(source)) {
			
			int loc = m_selectionListDC.indexOf(source);
			Vector productLine = (Vector) DCList.get(loc);
			
			WNumberEditor convQtyField = (WNumberEditor) productLine.get(12);
			BigDecimal conbirdQty = (BigDecimal)  convQtyField.getValue();
			
			WNumberEditor salesQtyField = (WNumberEditor) productLine.get(4);
			BigDecimal conMeatQty = (BigDecimal)  salesQtyField.getValue();
					
			BigDecimal birdQty = new BigDecimal(((Textbox) m_BirdQtyList.get(0)).getValue());
			BigDecimal covertedToKg = new BigDecimal(((Textbox) CovertedList.get(0)).getValue());
			
			if(isSelectionSelected(source)) {
				
				birdQty =birdQty.add(conbirdQty);
				covertedToKg = covertedToKg.add(conMeatQty);
				
				((Textbox) m_BirdQtyList.get(0)).setValue(""+birdQty);
				((Textbox) CovertedList.get(0)).setValue(""+covertedToKg);
				
			}else {
				
				birdQty =birdQty.subtract(conbirdQty);
				covertedToKg = covertedToKg.subtract(conMeatQty);
				
				((Textbox) m_BirdQtyList.get(0)).setValue(""+birdQty);
				((Textbox) CovertedList.get(0)).setValue(""+covertedToKg);
				
			}
		}
		//end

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
			Boolean isCommit = true;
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

			meatM_BatchLine_ID =0;
			
			try {
				/*
				 * trx = Trx.get(trxName, true); //07 Oct 10
				 * trx.getConnection().setTransactionIsolation(trx.getConnection().
				 * TRANSACTION_SERIALIZABLE); trx.getConnection().setAutoCommit(false);
				 * sp1=trx.setSavepoint("sp1");
				 */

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
					isCommit = false;
					return;
				}
				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),
						Env.getAD_Client_ID(Env.getCtx()));
				MAcctSchema as = acctschemas[0];
				
				ArrayList reservedset =new ArrayList(); 
				
				if (trx.isActive()) {
					set_TrxName(trx.getTrxName());

					String productName = "";
					MProduct product1 = null;
					ArrayList issueshedOther = new ArrayList();

					// start saving
					// for all product lines
					boolean isProductionCreated = false;
					MProduction mp = null;
					// int M_Production_ID=0;
					// System.out.println("m_selectionList.size():::"+m_selectionList.size());
					int productionPlanLine = 0;
					BigDecimal TotalConvertQty = Env.ZERO;
					BigDecimal TotalAvgWeight = Env.ZERO;

					for (int i = 0; i < m_selectionList.size() && isCommit ; i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
							product1 = new MProduct(Env.getCtx(), M_Product_ID1, get_TrxName());
							productName = product1.getValue();
							String newName = "";
							boolean isConvertToKg = true;
							newName = getNewName(productName, isConvertToKg);
							Object m_attributesetInsValue = null;
							int M_AttributeSetInstance_ID = 0;

							if (m_attributesetInsList.get(i) != null) {
								m_attributesetInsValue = (Object) ((WPAttributeEditor2) m_attributesetInsList.get(i))
										.getValue();
								if (m_attributesetInsValue != null) {
									// =======try catch block Added by shusmita on 2020-06-12
									// M_AttributeSetInstance_ID = Integer.valueOf(
									// m_attributesetInsValue+"").intValue();

									try {
										M_AttributeSetInstance_ID = Integer.valueOf(m_attributesetInsValue + "")
												.intValue();

									} catch (Exception e1) {
										M_AttributeSetInstance_ID = 0;
									}
									// ====End by Shusmita
								}
							}

							BigDecimal birdQty = new BigDecimal(((Textbox) m_BirdQtyList.get(i)).getValue());
							BigDecimal covertedToKg = new BigDecimal(((Textbox) CovertedList.get(i)).getValue());
							TotalConvertQty = TotalConvertQty.add(birdQty);
							TotalAvgWeight = TotalAvgWeight.add(covertedToKg);

							MProduct[] productList = MProduct.get(Env.getCtx(), "value='" + newName + "'", null);
							if (productList != null && productList.length > 0) {
								MProduct mProduct = productList[0];
								int M_Product_ID = mProduct.getM_Product_ID();
								mp = null;
								int M_Production_ID = 0;
								if (isProductionOrderCreated.containsKey(DateTrx)) {
									mp = (MProduction) isProductionOrderCreated.get(DateTrx);
									M_Production_ID = mp.getM_Production_ID();
								} else {
									// save MProduction
									M_Production_ID = 0;
									mp = new MProduction(Env.getCtx(), M_Production_ID, get_TrxName());
									String productionName = "CBFMeatproduction-" + now;
									mp.setName(productionName);
									mp.setMovementDate(DateTrx);
									mp.set_ValueOfColumn("IsCreated", true);
									mp.setAD_Org_ID(AD_Org_ID);
									mp.set_ValueOfColumn("M_Batch_ID", M_Batch_ID);
									//mp.setM_Batch_ID(M_Batch_ID);
									boolean isSaveProduction = mp.save();
									M_Production_ID = mp.getM_Production_ID();
									isProductionCreated = true;
									info = info + M_Production_ID + "[" + productionName + "]\n";
									// Muntasim 21 may 09
									if (!isSaveProduction) {
										info = "Error :Not Saved Production" + "\n" + mp.getProcessMsg() + "\n";
									} else {
										mp.setDescription(M_Production_ID + "[" + productionName + "]");
										if (!mp.save()) {
											isCommit = false;
											info = "Error :Not Saved Production" + "\n" + mp.getProcessMsg() + "\n";
										}
									}
									isProductionOrderCreated.put(DateTrx, mp);
								}

								int lineCount = 0;
								int Line = 0;
								int M_ProductionPlan_ID = 0;
								// save MProductionPlan
								MProductionPlan mprodPlan = new MProductionPlan(Env.getCtx(), M_ProductionPlan_ID,
										get_TrxName());
								mprodPlan.setM_Production_ID(M_Production_ID);
								mprodPlan.setM_Product_ID(M_Product_ID);
								mprodPlan.setM_Locator_ID(M_Locator_ID);
								m_qty = covertedToKg;
								mprodPlan.setProductionQty(m_qty);
								mprodPlan.setAD_Org_ID(AD_Org_ID);
								productionPlanLine = productionPlanLine + 10;
								mprodPlan.setLine(productionPlanLine);
								boolean isSaveProductionPlan = mprodPlan.save();
								M_ProductionPlan_ID = mprodPlan.getM_ProductionPlan_ID();
								productinPlanId_str = productinPlanId_str + M_ProductionPlan_ID + ",";

								if (isSaveProductionPlan == false) {
									isCommit = false;
									info = "Error :Not Saved ProductionPlan-" + "\n" + mProduct.getValue() + "-"
											+ mProduct.getName() + "\n";
								}

								// save MProductionLine
								// insert product to be produced
								int M_ProductionLine_ID = 0;
								MProductionLine mprodLine = new MProductionLine(Env.getCtx(), M_ProductionLine_ID,
										get_TrxName());
								mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
								mprodLine.setM_Product_ID(M_Product_ID);
								mprodLine.setM_Locator_ID(M_Locator_ID);
								mprodLine.setMovementQty(m_qty);
								mprodLine.setProcessed(false);
								mprodLine.setAD_Org_ID(AD_Org_ID);
								mprodLine.setDescription("M_Production_ID=" + M_Production_ID);// Muntasim 21 May 09
								// mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID); //05 Apr
								// 10
								meat_product_ID = M_Product_ID;

								// =====for std cost
								// int attr_ID=0;
								if (mProduct != null)
								// if(product1 !=null) // 05 Apr 10
								{
									// MAttributeSet mAttributeSet=product1.getAttributeSet();
									MAttributeSet mAttributeSet = mProduct.getAttributeSet(); // 05 Apr 10
									if (mAttributeSet != null && mAttributeSet.isMandatoryAlways()
											&& mAttributeSet.isInstanceAttribute()) {
										Object m_attributesetInsValue1 = null;
										m_attributesetInsValue1 = (Object) ((WPAttributeEditor2) m_attributesetInsList
												.get(i)).getValue();
										attr_ID = 0;
										if (m_attributesetInsValue1 != null) {
											attr_ID = Integer.valueOf(m_attributesetInsValue1 + "").intValue();
										}
										if (attr_ID == 0) {
											// FDialog.error(m_WindowNo, form, "FillMandatory", "Attributeset Instance
											// for "+product1.getValue()+"[]");
											// isEntered=false;// 29 July 09
											// isCommit = false;
											// return;
										}
									}
								}
								MAttributeSet mAttributeSet = mProduct.getAttributeSet(); // 05 Apr 10
								String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
								int m_attributesetInsFromId = Integer.parseInt(m_attributesetInsFromId_str);
								if (M_AttributeSetInstance_ID <= 0)
									M_AttributeSetInstance_ID = m_attributesetInsFromId;
								if (attr_ID <= 0 && M_AttributeSetInstance_ID > 0 && meat_product_ID > 0 && isCommit
										&& mAttributeSet != null) {
									MProduct produced_product = new MProduct(Env.getCtx(), meat_product_ID,
											get_TrxName());
									MAttributeSetInstance attributesetinstance_999 = new MAttributeSetInstance(
											Env.getCtx(), M_AttributeSetInstance_ID, get_TrxName());
									String flock = "";
									int count = 0;
									if (attributesetinstance_999.getDescription() != null
											&& !attributesetinstance_999.getDescription().isEmpty()) {
										StringTokenizer st = new StringTokenizer(
												attributesetinstance_999.getDescription(), "_");
										while (st.hasMoreTokens()) {
											if (count == 0) {
												flock = st.nextToken();
												count++;
												break;
											}
										}
									}
									mAttributeSet = produced_product.getAttributeSet();
									/*
									 * if(mAttributeSet ==null ) { info=
									 * " Produced Product's AttributeSet Not found"; isCommit=false; }
									 */
									// Timestamp date = new Timestamp(System.currentTimeMillis());
									String desc = flock;
									if (attr_ID <= 0 && mAttributeSet != null) {
										// batchNo
										if (mAttributeSet.isGuaranteeDate()) {
											desc = desc + "_" + DateTrx.toString().substring(0, 11);

											MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(
													Env.getCtx(), 0, get_TrxName());
											mAttributeSetInstance1.setDescription(desc);
											mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
											mAttributeSetInstance1.setGuaranteeDate(DateTrx);
											mAttributeSetInstance1.setAD_Org_ID(AD_Org_ID); 
											mAttributeSetInstance1.save();
											attr_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();
										}
									}
									if (attr_ID <= 0) {
										info = " Produced Product's AttributeSetInstance Not found/Created";
										isCommit = false;
									}
								}
								if (attr_ID <= 0) {
									info = " Produced Product's AttributeSetInstance Not found/Created";
									isCommit = false;
								}
								mprodLine.setM_AttributeSetInstance_ID(attr_ID);
//end 
								Line = Line + 100;
								mprodLine.setLine(Line);
								if (!mprodLine.save()) {
									isCommit = false;
									info = "Error :Not Saved ProductionLine-" + "\n" + mProduct.getValue() + "-"
											+ mProduct.getName() + "\n";
								}

								// if it is broiler then 333 as plus qty and the other as minus qty
								// String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
								// int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
								M_ProductionLine_ID = 0;
								mprodLine = new MProductionLine(Env.getCtx(), M_ProductionLine_ID, get_TrxName());
								mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
								mprodLine.setM_Product_ID(M_Product_ID1);
								mprodLine.setM_Locator_ID(M_Locator_ID);
								mprodLine.setMovementQty(birdQty.negate());
								mprodLine.setProcessed(false);
								mprodLine.setAD_Org_ID(AD_Org_ID);
								mprodLine.setDescription("M_Production_ID=" + M_Production_ID); // Muntasim 21 May 09
								mprodLine.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
								Line = Line + 100;
								mprodLine.setLine(Line);
								if (mprodLine.save()) {
									lineCount++;
									consumeBirdID = M_Product_ID1;
									attributesetinstance_ID = m_attributesetInsFromId;
								} else {
									isCommit = false;
									System.out.println("Line not saved");
									info = "Error :Not Saved ProductionLine-" + "\n" + product1.getValue() + "-"
											+ product1.getName() + "\n";
								}

								// ========internal use -- shortageQty

								// ===================Adjustment entry
								for (int j = 0; j < AdjustmentOrderList.size() && isCommit; j++) {
									Vector productLine = (Vector) AdjustmentOrderList.get(j);

									int Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
									MProduct bproduct = new MProduct(Env.getCtx(), Product_ID, null);

									WNumberEditor qty_box = (WNumberEditor) productLine.get(2);
									BigDecimal qty = (BigDecimal) qty_box.getValue();
									Textbox decription = (Textbox) productLine.get(3);

									String costingMethod_issue = bproduct.getCostingMethod(as);
									if (costingMethod_issue == null) {

										isCommit = false;
										System.out.println("costing method not found for product: "
												+ bproduct.getValue() + "-" + bproduct.getName());
										info = info + "costing method not found for product: " + bproduct.getValue()
												+ "-" + bproduct.getName();
									}
									
									if (qty.compareTo(Env.ZERO) == 1) {
										
										if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod_issue)) {
	
											BigDecimal remqty = qty;
											BigDecimal movqty = Env.ZERO;
											Boolean isEnter = true;
											ArrayList attributeset = product_AttributeIns_ID_AVG(Product_ID, M_Locator_ID);
	
											if (attributeset.size() < 1) {
												isCommit = false;
												info = "AttributesetInstance Inventory Not avilable. Product: "
														+ bproduct.getValue() + "-" + bproduct.getName();
	
											}
											for (int l = 0; (l < attributeset.size()) && (isEnter == true); l++) {
												Vector attribute_set = (Vector) attributeset.get(l);
												BigDecimal lineqty = (BigDecimal) attribute_set.get(1);
												int isueM_AttributeSetInstance_ID = (Integer) attribute_set.get(0);
												
												
												//============reserved for other production in same trx
												BigDecimal reservedQty = Env.ZERO;
												for(int ll = 0 ; (ll < reservedset.size())&&(isEnter==true) && isCommit==true; ll++)
												{
													Vector reservedLine=(Vector)reservedset.get(ll);
													int productID = (Integer)reservedLine.get(3);
													int attributeID = (Integer)reservedLine.get(1);
													if(Product_ID == productID && isueM_AttributeSetInstance_ID == attributeID)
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
												//============ end reserved for other production in same trx
												
												
												if (remqty.compareTo(lineqty) == 1) {
													isEnter = true;
													movqty = lineqty;
													remqty = remqty.subtract(lineqty);
													Vector line1 = new Vector();
													line1.add(Product_ID);
													line1.add(movqty);
													line1.add(isueM_AttributeSetInstance_ID);
	
													issueshedOther.add(line1);
	
												} else {
													isEnter = false;
													movqty = remqty;
													remqty = Env.ZERO;
													Vector line1 = new Vector();
													line1.add(Product_ID);
													line1.add(movqty);
													line1.add(isueM_AttributeSetInstance_ID);
	
													issueshedOther.add(line1);// continue; // avg issue product sholud
																				// be Internal
																				// Use as Factory OH
												} //
												
												//============reserved for other production in same trx
												Vector<Object> line_r = new Vector<Object>();
												
												line_r.add(M_Locator_ID);
												line_r.add(isueM_AttributeSetInstance_ID);
												line_r.add(movqty);
												line_r.add(Product_ID);
										
												System.out.println("order Product----------------------"+line_r);
												reservedset.add(line_r);
												//============reserved for other production in same trx
												
	
											}
	
											// continue; // avg issue product sholud be Internal Use as Factory OH
										} else {
										
										// for std cost
	
										ArrayList attributeset = this.product_AttributeIns_ID(Product_ID, M_Locator_ID);
										System.out.println(attributeset);
	
										BigDecimal movqty = Env.ZERO;
	
										BigDecimal remqty = qty;
										Boolean isEnter = true;
										int M_AttributeSetInstanceTo_ID = 0;
										MProduct product = new MProduct(Env.getCtx(), Product_ID, null);
										if (attributeset.size() > 0) {
											for (int l = 0; (l < attributeset.size()) && (isEnter == true); l++) {
												Vector attribute_set = (Vector) attributeset.get(l);
												BigDecimal lineqty = (BigDecimal) attribute_set.get(2);
												M_AttributeSetInstance_ID = (Integer) attribute_set.get(1);
												// m_locatorFrom_id=(Integer)attribute_set.get(0);
												
												//============reserved for other production in same trx
												BigDecimal reservedQty = Env.ZERO;
												for(int ll = 0 ; (ll < reservedset.size())&&(isEnter==true) && isCommit==true; ll++)
												{
													Vector reservedLine=(Vector)reservedset.get(ll);
													int productID = (Integer)reservedLine.get(3);
													int attributeID = (Integer)reservedLine.get(1);
													if(Product_ID == productID && M_AttributeSetInstance_ID == attributeID)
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
												//============ end reserved for other production in same trx
												
												
												if (remqty.compareTo(lineqty) == 1) {
													isEnter = true;
													movqty = lineqty;
													remqty = remqty.subtract(lineqty);
												} //
												else {
													isEnter = false;
													movqty = remqty;
												} //
												
												//============reserved for other production in same trx
												Vector<Object> line_r = new Vector<Object>();
												
												line_r.add(M_Locator_ID);
												line_r.add(M_AttributeSetInstance_ID);
												line_r.add(movqty);
												line_r.add(Product_ID);
										
												System.out.println("order Product----------------------"+line_r);
												reservedset.add(line_r);
												//============reserved for other production in same trx
												
	
												mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
												mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
												mprodLine.setM_Product_ID(Product_ID);
												mprodLine.setM_Locator_ID(M_Locator_ID);
												mprodLine.setMovementQty(movqty.negate());
												mprodLine.setProcessed(false);
												mprodLine.setAD_Org_ID(AD_Org_ID);
												mprodLine.setDescription("Adjustment Entry for M_Production_ID="
														+ M_Production_ID + "M_Batch_ID=" + M_Batch_ID + " || "
														+ decription.getValue()); // Muntasim 21 May 09
												mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
												Line = Line + 100;
												mprodLine.setLine(Line);
												if (mprodLine.save()) {
													lineCount++;
												} else {
													isCommit = false;
													System.out.println("Line not saved");
													info = "Error :Not Saved ProductionLine-" + "\n" + bproduct.getValue()
															+ "-" + bproduct.getName() + "\n";
												}
											}
										}
										else {
											isCommit= false;
										}
									}
								}
									// ===============produced
									else {
										
										mAttributeSet=null;
										if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod_issue)) {
																								
											if (product1.getM_AttributeSet_ID() > 0) {

												int new_attributesetinstance_ID = 0;
												mAttributeSet = product1.getAttributeSet();
												if (mAttributeSet.isGuaranteeDate()) {
													String desc = product1.getValue() + "_"
															+ DateTrx.toString().substring(0, 11);

													MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(
															Env.getCtx(), 0, get_TrxName());
													mAttributeSetInstance1.setDescription(desc);
													mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
													mAttributeSetInstance1.setGuaranteeDate(DateTrx);
													mAttributeSetInstance1.setAD_Org_ID(AD_Org_ID); 

													mAttributeSetInstance1.save();
													new_attributesetinstance_ID = mAttributeSetInstance1
															.getM_AttributeSetInstance_ID();
												}
												if (new_attributesetinstance_ID > 0 && isCommit) {
													Vector line1 = new Vector();
													line1.add(Product_ID);
													line1.add(qty);
													line1.add(new_attributesetinstance_ID);
													issueshedOther.add(line1);// continue; // avg issue product sholud
																																																		
												} else {
													isCommit = false;
													System.out.println("Line not saved");
													info = "Error :Not Saved ProductionLine-" + "\n" + product1.getValue()
															+ "-" + product1.getName() + "" + "\n Attribute not created"
															+ "\n";
												}

											} else {
												
												Vector line1 = new Vector();
												line1.add(Product_ID);
												line1.add(qty);
												line1.add(0);
												issueshedOther.add(line1);// continue; // avg issue product sholud
											}
											

											// continue; // avg issue product sholud be Internal Use as Factory OH
										} else {
											mAttributeSet= null;
											if (product1.getM_AttributeSet_ID() > 0) {

												int new_attributesetinstance_ID = 0;
												mAttributeSet = product1.getAttributeSet();
												if (mAttributeSet.isGuaranteeDate()) {
													String desc = product1.getValue() + "_"
															+ DateTrx.toString().substring(0, 11);

													MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(
															Env.getCtx(), 0, get_TrxName());
													mAttributeSetInstance1.setDescription(desc);
													mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
													mAttributeSetInstance1.setGuaranteeDate(DateTrx);
													mAttributeSetInstance1.setAD_Org_ID(AD_Org_ID); 

													mAttributeSetInstance1.save();
													new_attributesetinstance_ID = mAttributeSetInstance1
															.getM_AttributeSetInstance_ID();
												}
												if (new_attributesetinstance_ID > 0 && isCommit) {
													mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
													mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
													mprodLine.setM_Product_ID(Product_ID);
													mprodLine.setM_Locator_ID(M_Locator_ID);
													mprodLine.setMovementQty(qty.negate());
													mprodLine.setProcessed(false);
													mprodLine.setAD_Org_ID(AD_Org_ID);
													mprodLine.setDescription("Adjustment Entry for M_Production_ID="
															+ M_Production_ID + "M_Batch_ID=" + M_Batch_ID + " || "
															+ decription.getValue()); // Muntasim 21 May 09
													mprodLine.setM_AttributeSetInstance_ID(new_attributesetinstance_ID);
													Line = Line + 100;
													mprodLine.setLine(Line);
													if (mprodLine.save()) {
														lineCount++;
													} else {
														isCommit = false;
														System.out.println("Line not saved");
														info = "Error :Not Saved ProductionLine-" + "\n"
																+ bproduct.getValue() + "-" + bproduct.getName() + "\n";
													}

												} else {
													isCommit = false;
													System.out.println("Line not saved");
													info = "Error :Not Saved ProductionLine-" + "\n" + product1.getValue()
															+ "-" + product1.getName() + "" + "\n Attribute not created"
															+ "\n";
												}

											} else {
												mprodLine = new MProductionLine(Env.getCtx(), 0, get_TrxName());
												mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
												mprodLine.setM_Product_ID(Product_ID);
												mprodLine.setM_Locator_ID(M_Locator_ID);
												mprodLine.setMovementQty(qty.negate());
												mprodLine.setProcessed(false);
												mprodLine.setAD_Org_ID(AD_Org_ID);
												mprodLine.setDescription("Adjustment Entry for M_Production_ID="
														+ M_Production_ID + "M_Batch_ID=" + M_Batch_ID + " || "
														+ decription.getValue()); // Muntasim 21 May 09
												mprodLine.setM_AttributeSetInstance_ID(0);
												Line = Line + 100;
												mprodLine.setLine(Line);
												if (mprodLine.save()) {
													lineCount++;
												} else {
													isCommit = false;
													System.out.println("Line not saved");
													info = "Error :Not Saved ProductionLine-" + "\n" + bproduct.getValue()
															+ "-" + bproduct.getName() + "\n";
												}
											}
											
										}										
									}
									/*
									 * mprodLine = new MProductionLine (Env.getCtx(),0,get_TrxName());
									 * mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
									 * mprodLine.setM_Product_ID(Product_ID);
									 * mprodLine.setM_Locator_ID(M_Locator_ID);
									 * mprodLine.setMovementQty(qty.negate()); mprodLine.setProcessed(false);
									 * mprodLine.setAD_Org_ID(AD_Org_ID);
									 * mprodLine.setDescription("Adjustment Entry for M_Production_ID="
									 * +M_Production_ID+"M_Batch_ID="+M_Batch_ID +" || "+decription.getValue());
									 * //Muntasim 21 May 09
									 * 
									 * //for std cost //mprodLine.setM_AttributeSetInstance_ID(0); Line=Line+100;
									 * mprodLine.setLine(Line); if (mprodLine.save()) { lineCount++; } else {
									 * isCommit=false; System.out.println("Line not saved");
									 * info="Error :Not Saved ProductionLine-"+"\n"+bproduct.getValue()+"-"+bproduct
									 * .getName()+"\n"; }
									 */
									// =====================entry into M_batchlinetable
									if (isCommit) {
										X_M_BatchLine bline = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
										bline.setM_Batch_ID(M_Batch_ID);
										bline.setAD_Org_ID(AD_Org_ID);
										bline.setMoveProductType("ADJ");
										bline.setMovementQty(Env.ZERO);
										bline.setQtyOnHand(qty.negate());
										bline.setM_Product_ID(Product_ID);
										bline.setMovementDate(DateTrx);
										// bline.setM_MovementLine_ID(rLine.getM_MovementLine_ID());
										bline.setM_AttributeSetInstance_ID(0);
										bline.setpcode(bproduct.getValue());
										// bline.setM_Locator_ID(rLine.getM_LocatorTo_ID());
										bline.setM_ProductionLine_ID(mprodLine.getM_ProductionLine_ID());
										bline.setDescription(decription.getValue());
										
										BigDecimal marketprice = getMarketprice(M_Batch_ID, Product_ID );
										if(marketprice != null && marketprice.compareTo(Env.ZERO) == 1 ) {
											 
											 bline.setMarketPrice(marketprice);
										}
										
										if (!bline.save()) {
											isCommit = false;
											System.out.println("Line not saved");
											info = "Error :Not Saved BatchLine-" + "\n" + bproduct.getValue() + "-"
													+ bproduct.getName() + "\n";
										}
									}

									/*
									 * 
									 * //============UpdateBAtchLine if(isCommit) {
									 * 
									 * int batchLine_ID = getBatchlineID(M_Batch_ID, Product_ID);
									 * 
									 * if(batchLine_ID <= 0 ) { isCommit=false;
									 * System.out.println("line not found ");
									 * info=info+" batchline not found for Adjust "+"\n"+bproduct.getValue()+"-"+
									 * bproduct.getName()+"\n";
									 * 
									 * 
									 * }else { X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(),
									 * batchLine_ID,get_TrxName());
									 * batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(qty));
									 * System.out.println("FeedQty: "+batchln.getQtyOnHand()); if(!batchln.save()) {
									 * isCommit=false;
									 * System.out.println("QtyOnhand not updated for Adjustment Product");
									 * info=info+" QtyOnhand not updated for Adjustment Product "+bproduct.getValue(
									 * ); } } }
									 * 
									 * //block start
									 * 
									 * for(int k=0;k<BatchFeedList.size();k++) { Vector
									 * productLine1=(Vector)BatchFeedList.get(k); int prod_ID =
									 * Integer.valueOf(productLine1.get(0)+"").intValue(); if(prod_ID==Product_ID) {
									 * int bLine_ID = Integer.valueOf(productLine1.get(1)+"").intValue();
									 * X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(),
									 * bLine_ID,get_TrxName());
									 * batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(qty));
									 * System.out.println("FeedQty: "+batchln.getQtyOnHand()); if(!batchln.save()) {
									 * isCommit=false;
									 * System.out.println("QtyOnhand not updated for Adjustment Product");
									 * info=info+" QtyOnhand not updated for Adjustment Product "+bproduct.getValue(
									 * ); } break; } }
									 * 
									 * //==================new entry
									 * 
									 * 
									 * 
									 * X_M_BatchLine batchln2 = new X_M_BatchLine(Env.getCtx(), 0,get_TrxName());
									 * batchln2.setDescription("Adjustment"); batchln2.setM_Product_ID(Product_ID);
									 * batchln2.setMovementQty(qty); batchln2.setM_Batch_ID(M_Batch_ID);
									 * //batchln2.setQtyOnHand(qty);//.negate()); batchln2.setMovementDate(DateTrx);
									 * if(!batchln2.save()) { isCommit=false;
									 * System.out.println("Adjustment info not saved");
									 * info=info+" Adjustment info not saved "; }
									 */

								}
								// end Adjustment entry

							} // if productList !=null
							else {
								isCommit = false;
								info = "Error :Production Product Not found";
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
						System.out.println("M_Production_ID:::::::::::::::" + M_Production_ID);
						// trx=null;
						// trx = Trx.get(Trx.createTrxName(trxName), true);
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
						/*
						 * String retMsg=""; System.out.
						 * println("run process 1 start================================================"
						 * ); KFGProductionProcess productionProcess=new KFGProductionProcess();
						 * retMsg=productionProcess.productionProcess(M_Production_ID, trx);
						 * //System.out.println("retMsg::"+retMsg); if(retMsg !=null &&
						 * !retMsg.equals("OK")) { isCommit=false; info="Error:"+retMsg
						 * +"\n Please check inventory. \nProduction order is not complete.Try after solving the error."
						 * +"\n"+mp.getProcessMsg()+"\n"; }
						 */
						else {
							/*
							 * mp.setDocStatus("CO"); System.out.println("run "+mp.getDocStatus()+" ");
							 * if(!mp.save()) { info="Error:"+retMsg
							 * +"\n Production is not updated with complete status."+"\n"+mp.getProcessMsg()
							 * +"\n"; isCommit = false; }
							 */
							// ==================new entry MeatInfo
							X_M_BatchLine batchln2 = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
							// batchln2.setDescription("Sale");
							batchln2.setDescription("MeatConversion");
							batchln2.setM_Product_ID(meat_product_ID);// consumeBirdID);
							batchln2.setConvertQty(TotalConvertQty);
							batchln2.setMovementQty(TotalAvgWeight);
							batchln2.setaverageweight(TotalAvgWeight);
							batchln2.setQtyOnHand(TotalAvgWeight);// .negate());
							batchln2.setM_Batch_ID(M_Batch_ID);
							batchln2.setMoveProductType("Meat");
							batchln2.setMovementDate(DateTrx);
							batchln2.setM_AttributeSetInstance_ID(attr_ID); // meat for cbf std cost
							if (!batchln2.save()) {
								isCommit = false;
								System.out.println("MeatInfo info not saved");
								info = info + " MeatInfo info not saved ";
							}else {
								meatM_BatchLine_ID = batchln2.get_ID();
							}

							// update convert bird from batchLine
							/*
							 * X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(),
							 * M_BatchLine_ID,get_TrxName());
							 * batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(TotalConvertQty));
							 * System.out.println("BirdQty: "+batchln.getQtyOnHand()); BigDecimal
							 * newTotalConvertQty =TotalConvertQty.add(batchln.getConvertQty());
							 * batchln.setConvertQty(newTotalConvertQty);
							 * 
							 * if(!batchln.save()) { isCommit=false;
							 * System.out.println("batchline not updated for bird");
							 * info=info+" batchline not updated for bird "; }
							 */

							/*
							 * //=============set batchline //block X_M_BatchLine batchln = new
							 * X_M_BatchLine(Env.getCtx(), M_BatchLine_ID,get_TrxName());
							 * 
							 * //======
							 * //batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(TotalConvertQty));
							 * System.out.println("BirdQty: "+batchln.getQtyOnHand()); //=========
							 * 
							 * TotalConvertQty =TotalConvertQty.add(batchln.getConvertQty());
							 * batchln.setConvertQty(TotalConvertQty);
							 * 
							 * 
							 * 
							 * if(batchln.getaverageweight().compareTo(Env.ZERO) ==1) {
							 * TotalAvgWeight=TotalAvgWeight.add(batchln.getaverageweight()); BigDecimal
							 * newTotalAvgWeight =TotalAvgWeight.divide(TotalConvertQty,2,
							 * BigDecimal.ROUND_HALF_UP); batchln.setaverageweight(newTotalAvgWeight); }else
							 * { TotalAvgWeight=TotalAvgWeight.add(batchln.getaverageweight());
							 * batchln.setaverageweight(TotalAvgWeight); }
							 * 
							 * 
							 * if(!batchln.save()) { isCommit=false;
							 * System.out.println("batchline not updated for bird");
							 * info=info+" batchline not updated for bird "; } //===block
							 * //==================internal use====
							 * 
							 * X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(),
							 * M_BatchLine_ID,get_TrxName());
							 * batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(TotalConvertQty));
							 * System.out.println("BirdQty: "+batchln.getQtyOnHand()); BigDecimal
							 * newTotalConvertQty =TotalConvertQty.add(batchln.getConvertQty());
							 * batchln.setConvertQty(newTotalConvertQty);
							 * 
							 * for (int i = 0; i < m_selectionList.size(); i++) { if
							 * (isSelectionSelected(m_selectionList.get(i))) { BigDecimal excessQty = new
							 * BigDecimal(((Textbox)excessQtyList.get(i)).getValue()); BigDecimal
							 * shortageQty = new BigDecimal(((Textbox)shortageQtyList.get(i)).getValue());
							 * 
							 * 
							 * if(excessQty.compareTo(Env.ZERO) ==1 ) { batchln.setexcessqty(excessQty); }
							 * 
							 * if(shortageQty.compareTo(Env.ZERO) ==1 ) {
							 * batchln.setshortageqty(shortageQty); int line =0; MInventory
							 * mInventoryForMortality = new MInventory(Env.getCtx(), 0, get_TrxName());
							 * String description="CBF Bird Movement -"+DateTrx ;
							 * mInventoryForMortality.setDescription(description); int
							 * C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
							 * mInventoryForMortality.setC_DocType_ID(C_DocType_ID);
							 * mInventoryForMortality.setM_Warehouse_ID(ad_warehouse_id);
							 * mInventoryForMortality.setApprovalAmt(Env.ZERO);
							 * mInventoryForMortality.setAD_Org_ID(AD_Org_ID);
							 * mInventoryForMortality.setMovementDate(DateTrx);//added 12 jan
							 * mInventoryForMortality.setM_Batch_ID(M_Batch_ID); boolean
							 * isSaveInternalUse_Inventory=mInventoryForMortality.save();
							 * if(!isSaveInternalUse_Inventory) { isCommit = false;
							 * info=info+"InternalUse  Inventory not saved.";
							 * System.out.println("InternalUse Inventory not saved"); }else {
							 * 
							 * MInventoryLine mInventoryLine=null; int C_Charge_ID=0; boolean
							 * isSaveInternalUse_InventoryLine=false; String InventoryType="C"; //Mortality
							 * qty BigDecimal QtyInternalUse=shortageQty;
							 * //System.out.println("TotalMortalityQty::"+
							 * TotalMortalityQty+"===QtyInternalUse mortalityQty::"+QtyInternalUse+">>>>>>>"
							 * +QtyInternalUse.compareTo(Env.ZERO)); if(mInventoryForMortality !=null &&
							 * QtyInternalUse.compareTo(Env.ZERO)==1 && isCommit) {
							 * description="Mortality "; int m_attributesetInsFromId =
							 * attributesetinstance_ID; //getm_attributesetInsFromIdfromBatch(M_Batch_ID);
							 * 
							 * MAttributeSetInstance attr =new MAttributeSetInstance(Env.getCtx(),
							 * attributesetinstance_ID, get_TrxName()); m_attributesetInsFromId
							 * =getAttribSetInstanceId(consumeBirdID,attr.getDescription(),DateTrx);
							 * 
							 * mInventoryLine=new
							 * MInventoryLine(mInventoryForMortality,M_Locator_ID,consumeBirdID,
							 * m_attributesetInsFromId,Env.ZERO,Env.ZERO);
							 * C_Charge_ID=getCharge("Other Inventory Adjustment"); // C_Charge_ID for
							 * mortality mInventoryLine.setC_Charge_ID(C_Charge_ID);
							 * mInventoryLine.setQtyInternalUse(QtyInternalUse);
							 * mInventoryLine.setQtyInternalUse(QtyInternalUse.negate()); InventoryType="C";
							 * //INVENTORYTYPE_ChargeAccount mInventoryLine.setInventoryType(InventoryType);
							 * mInventoryLine.setDescription(description);
							 * mInventoryLine.setAD_Org_ID(AD_Org_ID);
							 * isSaveInternalUse_InventoryLine=mInventoryLine.save();
							 * if(!isSaveInternalUse_InventoryLine) { isCommit = false;
							 * info=info+"InternalUse (Mortality)InventoryLine not saved.";
							 * System.out.println("InternalUse(Mortality) InventoryLine not saved"); }else {
							 * line++; } } }
							 * 
							 * if( mInventoryForMortality !=null && line >0) {
							 * mInventoryForMortality.setDocAction(MInventory.DOCACTION_Complete); // 01
							 * July 10 boolean
							 * isProcessed=mInventoryForMortality.processIt(MInventory.DOCACTION_Complete);/
							 * / 01 July 10 if(!isProcessed) { info=info+"Err: internal use not Completed";
							 * isCommit = false; //flag off.... } if(!mInventoryForMortality.save()) {
							 * info=info+"Err: internal use  not Completed"; isCommit = false; //flag
							 * off.... } } //// }
							 * 
							 * }
							 * 
							 * } if(!batchln.save()) { isCommit=false;
							 * System.out.println("batchline not updated for bird");
							 * info=info+" batchline not updated for bird "; }
							 * 
							 * //end internal use
							 * 
							 * //if(batchln.getQtyOnHand().compareTo(Env.ZERO)==0) {
							 * if(isSelectionSelected(isBatchClose)) {
							 * 
							 * X_M_Batch batch = new X_M_Batch(Env.getCtx(), batchln.getM_Batch_ID(),
							 * get_TrxName()); batch.setIsClosed(true); batch.setEndDate(DateTrx);
							 * if(!batch.save()) { isCommit=false;
							 * System.out.println("batch not closed"+batch.getValue());
							 * info=info+" batch not closed "+batch.getValue() ; } }
							 */

							/*
							 * if(isCommit) {
							 * 
							 * try { trx.commit(true); trx.close(); ///--------------closed at 23 dec bikal
							 * 5 ta } catch (IllegalStateException e1) {
							 * System.out.println("illegalexcep::"+e1.getMessage()); e1.printStackTrace();
							 * trx.rollback(); } catch (SQLException e1) {
							 * System.out.println("sqlexcep::"+e1.getMessage()); e1.printStackTrace();
							 * trx.rollback(); }catch (Exception e1) {
							 * System.out.println("excep::"+e1.getMessage()); trx.rollback(); }catch(Error
							 * err) { System.out.println("err"+err.getMessage()); trx.rollback(); } }
							 */
						}

						System.out.println(
								"run process 1 end\n\n\n\n\n\n======================================\n\n\n\n\n\n");
					} // while end

					// ===========if batchclosing end update exessqty/shortage Qty================

					

					//========================internal use inventory
					if (isCommit && issueshedOther.size() > 0) {
						MInventory mInventory = null;
						MLocator locator = new MLocator(Env.getCtx(), M_Locator_ID, null);

						int C_DocType_ID = getInternalUseDocType();
						mInventory = new MInventory(Env.getCtx(), 0, get_TrxName());
						mInventory.setAD_Org_ID(AD_Org_ID);
						mInventory.setM_Warehouse_ID(locator.getM_Warehouse_ID());
						mInventory.setMovementDate(DateTrx);
						mInventory.setC_DocType_ID(C_DocType_ID);
						// mInventory.setDocAction(mInventory.DOCACTION_Complete);
						mInventory.setIsApproved(true);
						mInventory.set_ValueOfColumn("M_Batch_ID", M_Batch_ID);
						//mInventory.setM_Batch_ID(M_Batch_ID);
						mInventory.setDescription(
								"System Generate CBF AVG Consumption for BatchID" +M_Batch_ID);
						mInventory.setProcessed(false);
						boolean isSaveSO = mInventory.save();
						int mInventory_ID = mInventory.get_ID();

						if (!isSaveSO) {
							System.out.println("Internal Use not saved");
							isCommit = false;
							info = info + "Internal Use not saved";
							
						} else {
							// isInternalUseCreated=true;
							mInventory_ID = mInventory.get_ID();
							info = info + "<br>Internal Use DocumentNo: " + mInventory.getDocumentNo();

						}

						int C_Charge_ID = getChargeID();
						int LineNo = 10;
						int createdLine = 0;
						if (isCommit) {

							for (int i = 0; i < issueshedOther.size() && isCommit; i++) {
								Vector internaluse_ProductLine = (Vector) issueshedOther.get(i);
								MInventoryLineExt mInventoryLine = null;
								mInventoryLine = new MInventoryLineExt(mInventory);
								mInventoryLine.setM_Inventory_ID(mInventory_ID);
								mInventoryLine.setInventoryType("C");
								mInventoryLine.setAD_Org_ID(AD_Org_ID);
								int Prduct_ID = (int) (internaluse_ProductLine.get(0));
								mInventoryLine.setM_Product_ID(Prduct_ID);
								int m_AttributeSetInstance_ID = (int) (internaluse_ProductLine.get(2));
								mInventoryLine.setM_AttributeSetInstance_ID(m_AttributeSetInstance_ID);
								BigDecimal issueqty = (BigDecimal) (internaluse_ProductLine.get(1));
								mInventoryLine.setQtyInternalUse(issueqty);
								mInventoryLine.setLine(LineNo);
								mInventoryLine.setM_Locator_ID(M_Locator_ID);
								mInventoryLine.setAD_Org_ID(AD_Org_ID);

								mInventoryLine.setC_Charge_ID(C_Charge_ID);
								//
								String descrip = "";
								mInventoryLine.setDescription(descrip);

								mInventoryLine.setProcessed(false);
								boolean isSave_mInventoryLine = mInventoryLine.save();
								if (!isSave_mInventoryLine) {
									isCommit = false;
									info = info + "\n<font color=red size=3>Error : Internaluse :"
											+ mInventory.getDocumentNo() + "(Line Not Saved) Not Completed.\n" + ""
											+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
											+ "\n Please Contact System Admin\n";

									
								} else {
									LineNo += 10;
									createdLine += 1;
								}

								if (!isSave_mInventoryLine) {
									isCommit = false;
									info = info + "\n<font color=red size=3>Error : Internaluse :"
											+ mInventory.getDocumentNo() + "(Line Not Saved) Not Completed.\n" + ""
											+ "The reason May be:" + Msg.translate(ctx, mInventory.getProcessMsg())
											+ "\n Please Contact System Admin\n";

									
								}
							}
						}
						if (mInventory_ID > 0 && isCommit) {
							mInventory.setDocAction(mInventory.DOCACTION_Complete);
							// isProcessed=false;
							boolean isProcessed = mInventory.processIt(mInventory.DOCACTION_Complete);
							boolean isSaved = mInventory.save();
							if (!isSaved) {
								isCommit = false;
								info = info + "Not saved Internal Use Document No:" + mInventory.getDocumentNo();
								
							}
						} else {
							isCommit = false;
							info = info + "Error";
							
						}
					}

					//end
					
					
					
					// ==================internal use====

					X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), M_BatchLine_ID, get_TrxName());
					batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(TotalConvertQty));
					System.out.println("BirdQty: " + batchln.getQtyOnHand());
					BigDecimal newTotalConvertQty = TotalConvertQty.add(batchln.getConvertQty());
					batchln.setConvertQty(newTotalConvertQty);
					int line = 0;
					MInventory mInventoryForMortality = null;
					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							BigDecimal excessQty = new BigDecimal(((Textbox) excessQtyList.get(i)).getValue());
							BigDecimal shortageQty = new BigDecimal(((Textbox) shortageQtyList.get(i)).getValue());

							if (excessQty.compareTo(Env.ZERO) == 1) {
								batchln.setexcessqty(excessQty);
							}

							if (shortageQty.compareTo(Env.ZERO) == 1) {
								batchln.setshortageqty(shortageQty);
								batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(shortageQty));

								mInventoryForMortality = new MInventory(Env.getCtx(), 0, get_TrxName());
								String description = "CBF Bird Movement -" + DateTrx+" (Shortage) ";
								mInventoryForMortality.setDescription(description);
								int C_DocType_ID = getInternalUseDocType();// Added by shusmita on 2020-06-18
								mInventoryForMortality.setC_DocType_ID(C_DocType_ID);
								mInventoryForMortality.setM_Warehouse_ID(ad_warehouse_id);
								mInventoryForMortality.setApprovalAmt(Env.ZERO);
								mInventoryForMortality.setAD_Org_ID(AD_Org_ID);
								mInventoryForMortality.setMovementDate(DateTrx);// added 12 jan
								//mInventoryForMortality.setM_Batch_ID(M_Batch_ID);
								mInventoryForMortality.set_ValueOfColumn("M_Batch_ID", M_Batch_ID);
								boolean isSaveInternalUse_Inventory = mInventoryForMortality.save();
								if (!isSaveInternalUse_Inventory) {
									isCommit = false;
									info = info + "InternalUse  Inventory not saved."
											+ mInventoryForMortality.getProcessMsg() + "\n";
									System.out.println("InternalUse Inventory not saved");
								} else {
									isIUCreated = true;
									
									MInventoryLine mInventoryLine = null;
									int C_Charge_ID = 0;
									boolean isSaveInternalUse_InventoryLine = false;
									String InventoryType = "C";
									// Mortality qty
									BigDecimal QtyInternalUse = shortageQty;
									// System.out.println("TotalMortalityQty::"+TotalMortalityQty+"===QtyInternalUse
									// mortalityQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO));
									if (mInventoryForMortality != null && QtyInternalUse.compareTo(Env.ZERO) == 1
											&& isCommit) {
										description = "Mortality ";
										int m_attributesetInsFromId = attributesetinstance_ID; // getm_attributesetInsFromIdfromBatch(M_Batch_ID);

										// MAttributeSetInstance attr =new MAttributeSetInstance(Env.getCtx(),
										// attributesetinstance_ID, get_TrxName());
										// m_attributesetInsFromId
										// =getAttribSetInstanceId(consumeBirdID,attr.getDescription(),DateTrx);

										mInventoryLine = new MInventoryLine(mInventoryForMortality, M_Locator_ID,
												consumeBirdID, m_attributesetInsFromId, Env.ZERO, Env.ZERO);
										C_Charge_ID = getCharge("Other Inventory Adjustment"); // C_Charge_ID for
																								// mortality
										mInventoryLine.setC_Charge_ID(C_Charge_ID);
										mInventoryLine.setQtyInternalUse(QtyInternalUse);
										// mInventoryLine.setQtyInternalUse(QtyInternalUse.negate());
										InventoryType = "C"; // INVENTORYTYPE_ChargeAccount
										mInventoryLine.setInventoryType(InventoryType);
										mInventoryLine.setDescription(description);
										mInventoryLine.setAD_Org_ID(AD_Org_ID);
										isSaveInternalUse_InventoryLine = mInventoryLine.save();
										if (!isSaveInternalUse_InventoryLine) {
											isCommit = false;
											info = info + "InternalUse (Mortality)InventoryLine not saved.";
											System.out.println("InternalUse(Mortality) InventoryLine not saved");
										} else {
											line++;
										}
									}
								}

								////
							}

						}

					}
					
					//==================
					if(isSelectionSelected(isBatchClose) && isCommit && isfeedShortage ) {
						String description="";
						
						if (mInventoryForMortality != null && line > 0) {
							
							
							for (int j = 0; j < AdjustmentOrderList.size(); j++) {
								Vector productLine = (Vector) AdjustmentOrderList.get(j);

								int Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
								MProduct bproduct = new MProduct(Env.getCtx(), Product_ID, null);

								WNumberEditor qty_box2 = (WNumberEditor) productLine.get(4);
								BigDecimal shortageQty = (BigDecimal) qty_box2.getValue();
								
								if(shortageQty != null && shortageQty.compareTo(Env.ZERO)  == 1) {
									
								}else
									continue;
								
								
								String costingMethod_issue = bproduct.getCostingMethod(as);
								if (costingMethod_issue == null) {

									isCommit = false;
									System.out.println("costing method not found for product: "
											+ bproduct.getValue() + "-" + bproduct.getName());
									info = info + "costing method not found for product: " + bproduct.getValue()
											+ "-" + bproduct.getName();
								}
								
								if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod_issue)) {

									BigDecimal remqty = shortageQty;
									BigDecimal movqty = Env.ZERO;
									Boolean isEnter = true;
									ArrayList attributeset = product_AttributeIns_ID_AVG(Product_ID, M_Locator_ID);

									if (attributeset.size() < 1) {
										isCommit = false;
										info = "AttributesetInstance Inventory Not avilable. Product: "
												+ bproduct.getValue() + "-" + bproduct.getName();

									}
									for (int l = 0; (l < attributeset.size()) && (isEnter == true); l++) {
										Vector attribute_set = (Vector) attributeset.get(l);
										BigDecimal lineqty = (BigDecimal) attribute_set.get(1);
										int isueM_AttributeSetInstance_ID = (Integer) attribute_set.get(0);
										
										
										//============reserved for other production in same trx
										BigDecimal reservedQty = Env.ZERO;
										for(int ll = 0 ; (ll < reservedset.size())&&(isEnter==true) && isCommit==true; ll++)
										{
											Vector reservedLine=(Vector)reservedset.get(ll);
											int productID = (Integer)reservedLine.get(3);
											int attributeID = (Integer)reservedLine.get(1);
											if(Product_ID == productID && isueM_AttributeSetInstance_ID == attributeID)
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
										//============ end reserved for other production in same trx
										
										
										if (remqty.compareTo(lineqty) == 1) {
											isEnter = true;
											movqty = lineqty;
											remqty = remqty.subtract(lineqty);
										} else {
											isEnter = false;
											movqty = remqty;
											remqty = Env.ZERO;
										} //
										
										MInventoryLine mInventoryLine = null;
										int C_Charge_ID = 0;
										boolean isSaveInternalUse_InventoryLine = false;
										String InventoryType = "C";
										BigDecimal QtyInternalUse = movqty;
										
										if (mInventoryForMortality != null && QtyInternalUse.compareTo(Env.ZERO) == 1
												&& isCommit) {
											description = "Feed Shortage ";
											
											mInventoryLine = new MInventoryLine(mInventoryForMortality, M_Locator_ID,
													Product_ID, isueM_AttributeSetInstance_ID, Env.ZERO, Env.ZERO);
											C_Charge_ID = getCharge("Adjustment Inventory-Raw Materials"); // C_Charge_ID for
																									// mortality
											mInventoryLine.setC_Charge_ID(C_Charge_ID);
											mInventoryLine.setQtyInternalUse(QtyInternalUse);
											InventoryType = "C"; // INVENTORYTYPE_ChargeAccount
											mInventoryLine.setInventoryType(InventoryType);
											mInventoryLine.setDescription(description);
											mInventoryLine.setAD_Org_ID(AD_Org_ID);
											isSaveInternalUse_InventoryLine = mInventoryLine.save();
											if (!isSaveInternalUse_InventoryLine) {
												isCommit = false;
												info = info + "InternalUse (feed shortage)InventoryLine not saved.";
												System.out.println("InternalUse(feed shortage) InventoryLine not saved");
											} else {
												line++;
											}
										}
										
										//============reserved for other production in same trx
										Vector<Object> line_r = new Vector<Object>();
										
										line_r.add(M_Locator_ID);
										line_r.add(isueM_AttributeSetInstance_ID);
										line_r.add(movqty);
										line_r.add(Product_ID);
								
										System.out.println("order Product----------------------"+line_r);
										reservedset.add(line_r);
										//============reserved for other production in same trx
										

									}

									// continue; // avg issue product sholud be Internal Use as Factory OH
								} else {
								
								// for std cost

								ArrayList attributeset = this.product_AttributeIns_ID(Product_ID, M_Locator_ID);
								System.out.println(attributeset);

								BigDecimal movqty = Env.ZERO;

								BigDecimal remqty = shortageQty;
								Boolean isEnter = true;
								int M_AttributeSetInstanceTo_ID = 0;
								MProduct product = new MProduct(Env.getCtx(), Product_ID, null);
								if (attributeset.size() > 0) {
									for (int l = 0; (l < attributeset.size()) && (isEnter == true); l++) {
										Vector attribute_set = (Vector) attributeset.get(l);
										BigDecimal lineqty = (BigDecimal) attribute_set.get(2);
										int isueM_AttributeSetInstance_ID = (Integer) attribute_set.get(1);
										// m_locatorFrom_id=(Integer)attribute_set.get(0);
										
										//============reserved for other production in same trx
										BigDecimal reservedQty = Env.ZERO;
										for(int ll = 0 ; (ll < reservedset.size())&&(isEnter==true) && isCommit==true; ll++)
										{
											Vector reservedLine=(Vector)reservedset.get(ll);
											int productID = (Integer)reservedLine.get(3);
											int attributeID = (Integer)reservedLine.get(1);
											if(Product_ID == productID && isueM_AttributeSetInstance_ID == attributeID)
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
										//============ end reserved for other production in same trx
										
										
										if (remqty.compareTo(lineqty) == 1) {
											isEnter = true;
											movqty = lineqty;
											remqty = remqty.subtract(lineqty);
										} //
										else {
											isEnter = false;
											movqty = remqty;
										} //
										
										
										MInventoryLine mInventoryLine = null;
										int C_Charge_ID = 0;
										boolean isSaveInternalUse_InventoryLine = false;
										String InventoryType = "C";
										BigDecimal QtyInternalUse = movqty;
										
										if (mInventoryForMortality != null && QtyInternalUse.compareTo(Env.ZERO) == 1
												&& isCommit) {
											description = "Feed Shortage ";
											
											mInventoryLine = new MInventoryLine(mInventoryForMortality, M_Locator_ID,
													Product_ID, isueM_AttributeSetInstance_ID, Env.ZERO, Env.ZERO);
											C_Charge_ID = getCharge("Adjustment Inventory-Raw Materials"); // C_Charge_ID for
																									// mortality
											mInventoryLine.setC_Charge_ID(C_Charge_ID);
											//mInventoryLine.setM_Product_ID(shorageFeedSP_ID); //wrongly saved product @08May2024@
											
											mInventoryLine.setQtyInternalUse(QtyInternalUse);
											InventoryType = "C"; // INVENTORYTYPE_ChargeAccount
											mInventoryLine.setInventoryType(InventoryType);
											mInventoryLine.setDescription(description);
											mInventoryLine.setAD_Org_ID(AD_Org_ID);
											isSaveInternalUse_InventoryLine = mInventoryLine.save();
											if (!isSaveInternalUse_InventoryLine) {
												isCommit = false;
												info = info + "InternalUse (feed shortage)InventoryLine not saved.";
												System.out.println("InternalUse(feed shortage) InventoryLine not saved");
											} else {
												line++;
											}
										}
										
										//============reserved for other production in same trx
										Vector<Object> line_r = new Vector<Object>();
										
										line_r.add(M_Locator_ID);
										line_r.add(isueM_AttributeSetInstance_ID);
										line_r.add(movqty);
										line_r.add(Product_ID);
								
										System.out.println("order Product----------------------"+line_r);
										reservedset.add(line_r);
										//============reserved for other production in same trx
										
										
									}
								}
								else {
									isCommit= false;
								}
							}	
								
								// =====================entry into M_batchlinetable
								if (isCommit) {
									
									String sql =" Select m_batchLine_ID from m_batchLine "
											+ " where"
											+ " moveproducttype ='Feed' "
											+ " and isactive ='Y' "
											+ " and m_batch_ID =  "+M_Batch_ID
											+" and M_Product_ID = "+Product_ID
											+" order by m_batchLine_ID "
											+ "  fetch first row only "
											+ "  ";
									
									int rec_ID = DB.getSQLValue(get_TrxName(), sql);
									
									if(rec_ID > 0) {	
									
										X_M_BatchLine bline = new X_M_BatchLine(Env.getCtx(), rec_ID, get_TrxName());
										bline.setshortageqty(shortageQty);
										bline.setDescription("Feed Shortage");
										if (!bline.save()) {
											isCommit = false;
											System.out.println("Line not saved");
											info = "Error :Not Saved BatchLine-" + "\n" + bproduct.getValue() + "-"
													+ bproduct.getName() + "\n";
										}
									}else {
										isCommit = false;
										System.out.println("Line not found");
										info = "Error :Not found BatchLine-" + "\n" + bproduct.getValue() + "-"
												+ bproduct.getName() + "\n";
									}
								}								
								//end
							}
							
						}else {
							mInventoryForMortality = new MInventory(Env.getCtx(), 0, get_TrxName());
							description = "CBF Bird Movement -" + DateTrx+" (Shortage) ";
							mInventoryForMortality.setDescription(description);
							int C_DocType_ID = getInternalUseDocType();// Added by shusmita on 2020-06-18
							mInventoryForMortality.setC_DocType_ID(C_DocType_ID);
							mInventoryForMortality.setM_Warehouse_ID(ad_warehouse_id);
							mInventoryForMortality.setApprovalAmt(Env.ZERO);
							mInventoryForMortality.setAD_Org_ID(AD_Org_ID);
							mInventoryForMortality.setMovementDate(DateTrx);// added 12 jan
							//mInventoryForMortality.setM_Batch_ID(M_Batch_ID);
							mInventoryForMortality.set_ValueOfColumn("M_Batch_ID", M_Batch_ID);
							boolean isSaveInternalUse_Inventory = mInventoryForMortality.save();
							if (!isSaveInternalUse_Inventory) {
								isCommit = false;
								info = info + "InternalUse  Inventory not saved."
										+ mInventoryForMortality.getProcessMsg() + "\n";
								System.out.println("InternalUse Inventory not saved");
							} else {
								isIUCreated = true;
								
								
								for (int j = 0; j < AdjustmentOrderList.size(); j++) {
									Vector productLine = (Vector) AdjustmentOrderList.get(j);

									int Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
									MProduct bproduct = new MProduct(Env.getCtx(), Product_ID, null);

									WNumberEditor qty_box2 = (WNumberEditor) productLine.get(4);
									BigDecimal shortageQty = (BigDecimal) qty_box2.getValue();
									
									if(shortageQty != null && shortageQty.compareTo(Env.ZERO)  == 1) {
										
									}else
										continue;
									
									
									String costingMethod_issue = bproduct.getCostingMethod(as);
									if (costingMethod_issue == null) {

										isCommit = false;
										System.out.println("costing method not found for product: "
												+ bproduct.getValue() + "-" + bproduct.getName());
										info = info + "costing method not found for product: " + bproduct.getValue()
												+ "-" + bproduct.getName();
									}
									
									if (MAcctSchema.COSTINGMETHOD_AverageInvoice.equals(costingMethod_issue)) {

										BigDecimal remqty = shortageQty;
										BigDecimal movqty = Env.ZERO;
										Boolean isEnter = true;
										ArrayList attributeset = product_AttributeIns_ID_AVG(Product_ID, M_Locator_ID);

										if (attributeset.size() < 1) {
											isCommit = false;
											info = "AttributesetInstance Inventory Not avilable. Product: "
													+ bproduct.getValue() + "-" + bproduct.getName();

										}
										for (int l = 0; (l < attributeset.size()) && (isEnter == true); l++) {
											Vector attribute_set = (Vector) attributeset.get(l);
											BigDecimal lineqty = (BigDecimal) attribute_set.get(1);
											int isueM_AttributeSetInstance_ID = (Integer) attribute_set.get(0);
											
											
											//============reserved for other production in same trx
											BigDecimal reservedQty = Env.ZERO;
											for(int ll = 0 ; (ll < reservedset.size())&&(isEnter==true) && isCommit==true; ll++)
											{
												Vector reservedLine=(Vector)reservedset.get(ll);
												int productID = (Integer)reservedLine.get(3);
												int attributeID = (Integer)reservedLine.get(1);
												if(Product_ID == productID && isueM_AttributeSetInstance_ID == attributeID)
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
											//============ end reserved for other production in same trx
											
											
											if (remqty.compareTo(lineqty) == 1) {
												isEnter = true;
												movqty = lineqty;
												remqty = remqty.subtract(lineqty);
											} else {
												isEnter = false;
												movqty = remqty;
												remqty = Env.ZERO;
											} //
											
											MInventoryLine mInventoryLine = null;
											int C_Charge_ID = 0;
											boolean isSaveInternalUse_InventoryLine = false;
											String InventoryType = "C";
											BigDecimal QtyInternalUse = movqty;
											
											if (mInventoryForMortality != null && QtyInternalUse.compareTo(Env.ZERO) == 1
													&& isCommit) {
												description = "Feed Shortage ";
												
												mInventoryLine = new MInventoryLine(mInventoryForMortality, M_Locator_ID,
														Product_ID, isueM_AttributeSetInstance_ID, Env.ZERO, Env.ZERO);
												C_Charge_ID = getCharge("Adjustment Inventory-Raw Materials"); // C_Charge_ID for
																										// mortality
												mInventoryLine.setC_Charge_ID(C_Charge_ID);
												mInventoryLine.setQtyInternalUse(QtyInternalUse);
												InventoryType = "C"; // INVENTORYTYPE_ChargeAccount
												mInventoryLine.setInventoryType(InventoryType);
												mInventoryLine.setDescription(description);
												mInventoryLine.setAD_Org_ID(AD_Org_ID);
												isSaveInternalUse_InventoryLine = mInventoryLine.save();
												if (!isSaveInternalUse_InventoryLine) {
													isCommit = false;
													info = info + "InternalUse (feed shortage)InventoryLine not saved.";
													System.out.println("InternalUse(feed shortage) InventoryLine not saved");
												} else {
													line++;
												}
											}
											
											//============reserved for other production in same trx
											Vector<Object> line_r = new Vector<Object>();
											
											line_r.add(M_Locator_ID);
											line_r.add(isueM_AttributeSetInstance_ID);
											line_r.add(movqty);
											line_r.add(Product_ID);
									
											System.out.println("order Product----------------------"+line_r);
											reservedset.add(line_r);
											//============reserved for other production in same trx
											

										}

										// continue; // avg issue product sholud be Internal Use as Factory OH
									} else {
									
									// for std cost

									ArrayList attributeset = this.product_AttributeIns_ID(Product_ID, M_Locator_ID);
									System.out.println(attributeset);

									BigDecimal movqty = Env.ZERO;

									BigDecimal remqty = shortageQty;
									Boolean isEnter = true;
									int M_AttributeSetInstanceTo_ID = 0;
									MProduct product = new MProduct(Env.getCtx(), Product_ID, null);
									if (attributeset.size() > 0) {
										for (int l = 0; (l < attributeset.size()) && (isEnter == true); l++) {
											Vector attribute_set = (Vector) attributeset.get(l);
											BigDecimal lineqty = (BigDecimal) attribute_set.get(2);
											int isueM_AttributeSetInstance_ID = (Integer) attribute_set.get(1);
											// m_locatorFrom_id=(Integer)attribute_set.get(0);
											
											//============reserved for other production in same trx
											BigDecimal reservedQty = Env.ZERO;
											for(int ll = 0 ; (ll < reservedset.size())&&(isEnter==true) && isCommit==true; ll++)
											{
												Vector reservedLine=(Vector)reservedset.get(ll);
												int productID = (Integer)reservedLine.get(3);
												int attributeID = (Integer)reservedLine.get(1);
												if(Product_ID == productID && isueM_AttributeSetInstance_ID == attributeID)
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
											//============ end reserved for other production in same trx
											
											
											if (remqty.compareTo(lineqty) == 1) {
												isEnter = true;
												movqty = lineqty;
												remqty = remqty.subtract(lineqty);
											} //
											else {
												isEnter = false;
												movqty = remqty;
											} //
											
											
											MInventoryLine mInventoryLine = null;
											int C_Charge_ID = 0;
											boolean isSaveInternalUse_InventoryLine = false;
											String InventoryType = "C";
											BigDecimal QtyInternalUse = movqty;
											
											if (mInventoryForMortality != null && QtyInternalUse.compareTo(Env.ZERO) == 1
													&& isCommit) {
												description = "Feed Shortage ";
												
												mInventoryLine = new MInventoryLine(mInventoryForMortality, M_Locator_ID,
														Product_ID, isueM_AttributeSetInstance_ID, Env.ZERO, Env.ZERO);
												C_Charge_ID = getCharge("Adjustment Inventory-Raw Materials"); // C_Charge_ID for
																										// mortality
												mInventoryLine.setC_Charge_ID(C_Charge_ID);												
												mInventoryLine.setQtyInternalUse(QtyInternalUse);
												InventoryType = "C"; // INVENTORYTYPE_ChargeAccount
												mInventoryLine.setInventoryType(InventoryType);
												mInventoryLine.setDescription(description);
												mInventoryLine.setAD_Org_ID(AD_Org_ID);
												isSaveInternalUse_InventoryLine = mInventoryLine.save();
												if (!isSaveInternalUse_InventoryLine) {
													isCommit = false;
													info = info + "InternalUse (feed shortage)InventoryLine not saved.";
													System.out.println("InternalUse(feed shortage) InventoryLine not saved");
												} else {
													line++;
												}
											}
											
											//============reserved for other production in same trx
											Vector<Object> line_r = new Vector<Object>();
											
											line_r.add(M_Locator_ID);
											line_r.add(isueM_AttributeSetInstance_ID);
											line_r.add(movqty);
											line_r.add(Product_ID);
									
											System.out.println("order Product----------------------"+line_r);
											reservedset.add(line_r);
											//============reserved for other production in same trx
											
											
										}
									}
									else {
										isCommit= false;
									}
								}		
									
									//================================
									// =====================entry into M_batchlinetable
									if (isCommit) {
										
										String sql =" Select m_batchLine_ID from m_batchLine "
												+ " where"
												+ " moveproducttype ='Feed' "
												+ " and isactive ='Y' "
												+ " and m_batch_ID =  "+M_Batch_ID
												+" and M_Product_ID = "+Product_ID
												+" order by m_batchLine_ID "
												+ "  fetch first row only "
												+ "  ";
										
										int rec_ID = DB.getSQLValue(get_TrxName(), sql);
										
										if(rec_ID > 0) {	
										
											X_M_BatchLine bline = new X_M_BatchLine(Env.getCtx(), rec_ID, get_TrxName());
											bline.setshortageqty(shortageQty);
											bline.setDescription("Feed Shortage");
											if (!bline.save()) {
												isCommit = false;
												System.out.println("Line not saved");
												info = "Error :Not Saved BatchLine-" + "\n" + bproduct.getValue() + "-"
														+ bproduct.getName() + "\n";
											}
										}else {
											isCommit = false;
											System.out.println("Line not found");
											info = "Error :Not found BatchLine-" + "\n" + bproduct.getValue() + "-"
													+ bproduct.getName() + "\n";
										}
									}								
									//end
								}								
							}						
						}						
					}
					
					
					if (mInventoryForMortality != null && line > 0) {
						mInventoryForMortality.setDocAction(MInventory.DOCACTION_Complete); // 01 July 10
						boolean isProcessed = mInventoryForMortality.processIt(MInventory.DOCACTION_Complete);// 01 July
																												// 10
						if (!isProcessed) {
							info = info + "Err: internal use not Completed" + mInventoryForMortality.getProcessMsg()
									+ "\n";
							isCommit = false; // flag off....
						}
						if (!mInventoryForMortality.save()) {
							info = info + "Err: internal use  not Completed" + mInventoryForMortality.getProcessMsg()
									+ "\n";
							isCommit = false; // flag off....
						} else {
							info = info + " internal use doc: " + mInventoryForMortality.getDocumentNo();
						}
					}
					if (!batchln.save()) {
						isCommit = false;
						System.out.println("batchline not updated for bird");
						info = info + " batchline not updated for bird ";
					}

					// end internal use

					// if(batchln.getQtyOnHand().compareTo(Env.ZERO)==0) {
					if (isSelectionSelected(isBatchClose)) {

						X_M_Batch batch = new X_M_Batch(Env.getCtx(), batchln.getM_Batch_ID(), get_TrxName());
						batch.setIsClosed(true);
						batch.setEndDate(DateTrx);
						
						if(tech_officer_ID > 0) {
							batch.setHR_Employee_ID(tech_officer_ID);
						}
						
						if (!batch.save()) {
							isCommit = false;
							System.out.println("batch not closed" + batch.getValue());
							info = info + " batch not closed " + batch.getValue();
						}
					}else {						
						
						if(tech_officer_ID > 0) {
							X_M_Batch batch = new X_M_Batch(Env.getCtx(), batchln.getM_Batch_ID(), get_TrxName());
							batch.setHR_Employee_ID(tech_officer_ID);
							if (!batch.save()) {
								isCommit = false;
								System.out.println("batch not closed" + batch.getValue());
								info = info + " batch not closed " + batch.getValue();
							}
						}												
					}

					/*
					 * without DC Meat convert @11jul2023
					 */
					
					boolean withoutDC = isSelectionSelected(isWithoutDC);
					if(!withoutDC) {
					//=================DC 
					//========================================
					ArrayList attributeset = new ArrayList();
					String shipmentDoc="";
					String invDoc="";
					for (int i = 0; i < m_selectionListDC.size(); i++) {
						if (isSelectionSelected(m_selectionListDC.get(i))) {
							
							Vector productLine = (Vector) DCList.get(i);																	
							int mSalesOrderId  = ((Integer) productLine.get(0)).intValue();
							
							MOrder mOrder = new MOrder(Env.getCtx(), mSalesOrderId, get_TrxName());
							MBPartner mBPartner = new MBPartner(Env.getCtx(), mOrder.getC_BPartner_ID(), null);
							 
							if (mSalesOrderId > 0 && (isCommit != false)) {
								
								MInOut mInout = null;
								int minoutId = 0;
								int minvoiceId = 0;

								mInout = new MInOut(Env.getCtx(), 0, get_TrxName());
								mInout.setIsSOTrx(true);
								mInout.setDescription(mOrder.getDescription());
								mInout.setBPartner(mBPartner);
								// mInout.setDocAction(mInout.DOCACTION_Complete);
								mInout.setIsApproved(true);
								// mInout.setDeliveryRule(order.DELIVERYRULE_Availability);
								mInout.setC_Order_ID(mSalesOrderId);
								mInout.setSendEMail(false);

								mInout.setAD_Org_ID(AD_Org_ID);
								mInout.setM_Warehouse_ID(ad_warehouse_id);
								mInout.setDateAcct(DateTrx);
								mInout.setMovementDate(DateTrx);
								mInout.setMovementType("C-");
								mInout.setC_DocType_ID(1000011);// 3.5+3.6 same MMShipment
								mInout.setDeliveryRule("A");
								mInout.setDeliveryViaRule("P");
								// mInout.setDocStatus("CO");
								mInout.setFreightCostRule("I");
								mInout.setIsInDispute(false);
								mInout.setIsInTransit(false);
								mInout.setIsPrinted(false);
								mInout.setPriorityRule("5");
								mInout.setProcessed(false);
								mInout.setC_Activity_ID(mOrder.getC_Activity_ID()); // ====== Added by Shusmita to save Activity on 20-01-2015

								boolean isSaveSO = mInout.save();
								if (isSaveSO) {
									minoutId = mInout.get_ID();
									

								} else {
									isCommit = false;
									System.out.println("Shipment Not Saved .");
									info = info + "\n<font color=red size=3>Error : Shipment :" + mInout.getDocumentNo()
											+ " Not Saved.\n";

								}

								// System.out.println("mSalesOrderId::"+minoutId);
								BigDecimal lineNetAmt = Env.ZERO;
								MOrderLine[] orderLines = mOrder.getLines();
								int createdLine =0;
								
								if (minoutId > 0 && (isCommit != false)) {
									int LineNo = 10;
									createdLine = 0;

									for (int a = 0; a < orderLines.length && isCommit; a++) {
										MOrderLine orderLine = orderLines[a];
										
										
										//===entry into batch line
										X_M_BatchLine bln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
										bln.setM_Batch_ID(M_Batch_ID);
										bln.setMovementQty(orderLine.getQtyEntered());
										bln.setQtyOnHand(orderLine.getQtyEntered());
										bln.setsold_qty(orderLine.getQtyEntered());
										bln.setM_Product_ID(orderLine.getM_Product_ID());
										bln.setMovementDate(DateTrx);
										bln.setMoveProductType("Sale");
										bln.setPrice(orderLine.getPriceEntered());
										bln.setM_AttributeSetInstance_ID(0);
										bln.setAD_Org_ID(AD_Org_ID);
										
										if(!bln.save()) {
											System.out.println("Batch Line not saved yyy");
											info = info + "\n<font color=red size=3>Error : Batch Line not saved "
													+ "\n Please Contact System Admin\n";
											isCommit = false;
										}
										
										///=============update bacthline
										batchln = new X_M_BatchLine(Env.getCtx(), meatM_BatchLine_ID,get_TrxName());									
										batchln.setQtyOnHand(batchln.getQtyOnHand().subtract(orderLine.getQtyEntered()));
										System.out.println("meatQty: "+batchln.getQtyOnHand());
										if(!batchln.save()) {
											isCommit=false;
											System.out.println("QtyOnhand not updated for Sale Product");
											info=info+" QtyOnhand not updated for Sale Product ";
										}
										
										attributeset.clear();
										attributeset = product_AttributeIns_ID(orderLine.getM_Product_ID(), get_TrxName()
												,M_Locator_ID );
										
										MProduct product = new MProduct(Env.getCtx(), orderLine.getM_Product_ID(), null);

										if(attributeset.size() <= 0) {
											isCommit = false;
											info = info + "\n<font color=red size=3>"
													+ " Error : Inventory not found " 
													+ product.getValue()+"_"+product.getName()
													+ ".\n";
										}
										else {
										BigDecimal setqty = Env.ZERO;
										BigDecimal remqty = orderLine.getQtyEntered() ;
										Boolean isEnter = true;
										
										for (int j = 0; (j < attributeset.size()) && (isEnter == true) && isCommit; j++) {
											Vector attributesetLine = (Vector) attributeset.get(j);
											String listProduct = String.valueOf(attributesetLine.get(3));
											int listProduct_ID = Integer.parseInt(listProduct);

											if(listProduct_ID != orderLine.getM_Product_ID())
												continue;
											
											BigDecimal lineqty = (BigDecimal) attributesetLine.get(2);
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
												MInOutLine mInoutLine = null;
												boolean isSave_mInoutLineLine = false;
												mInoutLine = new MInOutLine(mInout);
												mInoutLine.setC_OrderLine_ID(orderLine.get_ID());
												mInoutLine.setAD_Org_ID(AD_Org_ID);
												mInoutLine.setM_Product_ID(orderLine.getM_Product_ID());
												mInoutLine.setM_AttributeSetInstance_ID((Integer) attributesetLine.get(1));
												mInoutLine.setQtyEntered(setqty);
												mInoutLine.setMovementQty(setqty);
												mInoutLine.setLine(LineNo);
												// mInoutLine.setC_UOM_ID(1000000);
												mInoutLine.setIsInvoiced(false);
												mInoutLine.setIsDescription(false);
												mInoutLine.setM_Locator_ID(M_Locator_ID);
												mInoutLine.setProcessed(false);
												mInoutLine.setC_UOM_ID(orderLine.getC_UOM_ID()); // added on 10-03-14
												isSave_mInoutLineLine = mInoutLine.save();
												if (!isSave_mInoutLineLine) {
													isCommit = false;
													info = info + "\n<font color=red size=3>Error : Shipment Line of :" + mInout.getDocumentNo()
															+ " Not Saved.\n";

												} else {
													LineNo += 10;
													createdLine += 1;
												}
											}
										}
										
										
									}
										
									}

								}

								if (minoutId > 0 && (isCommit != false)) {
									mInout.setDocAction(mInout.DOCACTION_Complete);
									boolean isProcessed = mInout.processIt(mInout.DOCACTION_Complete);
									;
									if (isProcessed != false) {
										
										if(shipmentDoc != null && shipmentDoc.length() > 2 ) {
											shipmentDoc =shipmentDoc+" , "+ mInout.getDocumentNo();
										}else {
											shipmentDoc = ""+ "Shipment/Receipt:" + mInout.getDocumentNo();
										}
										if (!mInout.save()) {
											isCommit = false;
											info = info + "\n<font color=red size=3>Error : Shipment :" + mInout.getDocumentNo()
													+ " Not Saved.\n"+mInout.getProcessMsg()+"\n";
										}
									} else {
										isCommit = false;
										/// info=info+"\n<font color=red size=3>Error : Shipment
										/// :"+mInout.getDocumentNo()+" Not Completed.\n";
										// info massage added by shyamal on : 21-11-16
										info = "";
										info = info
												+ "\n<font color=red size=3>Error: This could be costing issue"
												+ ", please check product's current cost and qty.\n"+mInout.getProcessMsg();

									}
								}

								if (minoutId > 0 && isCommit != false) {

									MInOut ship = new MInOut(Env.getCtx(), minoutId, get_TrxName());
									if (ship.get_ID() == 0) {
										isCommit = false;
										info = info + "Shipment not found";
									}
									if (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus())) {
										isCommit = false;
										info = info + "\n<font color=red size=3>Error : Shipment :" + mInout.getDocumentNo()
												+ " Not Saved And Completed.\n";
									}

									MInvoice invoice = new MInvoice(ship, null);
									invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
									invoice.setDocAction(invoice.DOCACTION_Complete);
									invoice.setM_PriceList_ID(mOrder.getM_PriceList_ID());
									invoice.setDateAcct(DateTrx);
									invoice.setDateInvoiced(DateTrx);
									invoice.setC_Activity_ID(mOrder.getC_Activity_ID()); // ====== Added by Shusmita to save Activity on 20-01-2015

									if (!invoice.save()) {
										isCommit = false;
										info = info + "\n<font color=red size=3>Error : Invoice :" + invoice.getDocumentNo()
												+ " Not Saved.\n";
									}
									MInOutLine[] shipLines = ship.getLines(false);
									for (int j = 0; j< shipLines.length && (isCommit != false); j++) {
										MInOutLine sLine = shipLines[j];
										MInvoiceLine line1 = new MInvoiceLine(invoice);
										line1.setShipLine(sLine);
										line1.setDescription(sLine.getDescription());
										if (sLine.sameOrderLineUOM())
											line1.setQtyEntered(sLine.getQtyEntered());
										else
											line1.setQtyEntered(sLine.getMovementQty());
										line1.setQtyInvoiced(sLine.getMovementQty());
										if (!line1.save()) {
											isCommit = false;
											info = info + "\n<font color=red size=3>Error : Invoice Line  Not Saved.\n";
										}

									}
									String inv = "";
									boolean isProcessed = false;
									// invoice.save();
									if (isCommit != false) {
										invoice.setDocAction(invoice.DOCACTION_Complete);
										isProcessed = invoice.processIt(invoice.DOCACTION_Complete);
										
										if(!isProcessed) {
											isCommit = false;
											info = info + "\n<font color=red size=3>Error : Invoice not completed.\n"+invoice.getProcessMsg();
										}
									}
									if (isProcessed && (isCommit != false)) {
										
										if(invDoc != null && invDoc.length() > 2) {
											
											invDoc=invDoc+" , "+ invoice.getDocumentNo();
										}else {
											invDoc= ""+ "\n Invoice:" + invoice.getDocumentNo();
										}
										
										invoice.setDocStatus("CO");
										boolean isInvSave = invoice.save();
										if (isInvSave != false)
											minvoiceId = invoice.get_ID();
										else {
											isCommit = false;
											info = info + "\n<font color=red size=3>Error : Invoice Line  Not Saved.\n"+invoice.getProcessMsg();
										}
									} else {
										isCommit = false;
										info = info + "\n<font color=red size=3>Error : Invoice :" + invoice.getDocumentNo()
												+ " Not Completed.\n"+invoice.getProcessMsg();
									}
								}							
							}	
							
							
							//===============for trading change  @09jul2023
							if(isCommit) {
								int batchln_ID = (Integer) productLine.get(11);
								X_M_BatchLine bline  = new X_M_BatchLine(Env.getCtx(), batchln_ID, get_TrxName() );
								bline.setProcessed(true);
								if(!bline.save()) {
									isCommit = false;
									info = info + "\n<font color=red size=3>Error : Batch Line Not Saved.\n";
								}																
							}
							//end
						}						
					}	
					if(isCommit) {
						info= info+"\n"+shipmentDoc+"\n"+invDoc;
					}
					//==================
					}
					//end 
					
					
					
					// =============commit
					if (isCommit) {
						trx.commit();
						isSave = true;
					} else {
						info = "<font color=red>Error :Production id:" + productionOrderIDList.toString()
								+ " Not Saved.Plese Give entry Again.</font>" + "<br>" + info;
						isSave = false;
						try {
							trx.rollback();
						} catch (Exception e1) {
							errorMsg = e1.getMessage();
						}
					}
					// =====================
				} else {
					try {
						trx.rollback();
					} catch (Exception e1) {
						errorMsg = e1.getMessage();
					}
					isSave = false;
					info = info + errorMsg + "<font color=red>Error :Transaction: " + get_TrxName()
							+ " is unable to Active.Please try again.</font>";
				}
			} catch (Exception e) {
				errorMsg = e.getMessage();
				info = "<font color=red>Error :Production id:" + productionOrderIDList.toString()
						+ " Not Saved.Plese Give entry Again.</font>" + errorMsg + "\n";
				productionOrderIDList.clear();
				isSave = false;
				try {
					trx.rollback();
				} catch (Exception e1) {
					errorMsg = e1.getMessage();
				}
				System.out.println("Transaction has rollbacked");
			} finally {
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
			}
			isSave = true; // 12 July 09
		} // sufficient
	}// save

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	int add_M_Product_ID = 0;
	BigDecimal avlQty = Env.ZERO;

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		// ======================
		if (name.equals("C_BPartner_ID")) {
			bpartnerSearch.setValue(value);
			if (value != null) {
				m_C_BPartner_ID = ((Integer) value).intValue();
			}

			if (m_C_BPartner_ID > 0) {

				loadBatch();
				createMainPanel();
				// ==============
				addAdjustmentPanel();
				addAdjustmentDisplay();
				addDCPanel();
				// enableOK();
				//return;
			} else {
				loadBatch();
				createMainPanel();
				// ==============
				addAdjustmentPanel();
				addAdjustmentDisplay();
				addDCPanel();
				// error
			}
			
			//=============techinical off@13aug2023@=================
			tech_officer_ID =0;
			technicalofficerField2.setValue(null);
			technicalofficerField.removeAllItems();
			KeyNamePair[] technicalofficerKeyNamePair = gettechnicalofficers(M_Batch_ID);
			for (int i = 0; i < technicalofficerKeyNamePair.length; i++) {
				technicalofficerField.appendItem(technicalofficerKeyNamePair[i].getName(), technicalofficerKeyNamePair[i]);
			}
			//end
		}
		
		if(name.equals("HR_Employee_ID")) {
			tech_officer_ID =0;			
			if (value != null) {
				tech_officer_ID = ((Integer) value).intValue();
			}
			technicalofficerField.setValue(null);	
		}

		// ==================
		if (value == null) {
			//AD_Org_ID = 0;
		} else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
				KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
				wareHouseField.removeAllItems();
				locatorField.removeAllItems();
				dispose();
				for (int i = 0; i < keyNamePair.length; i++) {
					wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
			} else {
			}
			if (("" + name).equals("productAmt")) {
				BigDecimal enter_qty = (BigDecimal) value;
				productAmt.setValue(enter_qty);
				boolean isExist = false;
				if (add_M_Product_ID > 0) {

				} else {
					FDialog.error(m_WindowNo, "Error", "Select product");
				}

			}

			if (name.equals("M_Product_ID")) {

				addbtn.setEnabled(false);
				add_M_Product_ID = 0;
				avlQty = Env.ZERO;
				if (value != null) {
					addproductSearch.setValue(value);
					add_M_Product_ID = ((Integer) value).intValue();

					boolean isExistinBatch = false;

					for (int k = 0; k < BatchFeedList.size(); k++) {
						Vector productLine1 = (Vector) BatchFeedList.get(k);
						int prod_ID = Integer.valueOf(productLine1.get(0) + "").intValue();
						if (prod_ID == add_M_Product_ID) {
							isExistinBatch = true;
							break;
						}
					}

					if (isExistinBatch) {
						addbtn.setEnabled(true);
						
						//================aval qty
						BigDecimal qtyAval = checkAvailabeQtyfromBatch(M_Batch_ID, add_M_Product_ID);
						productqtyavalfield.setValue(qtyAval);
						
						MProduct selected_product = new MProduct(Env.getCtx(), add_M_Product_ID, null);
						
						String sql =" Select M_Product_ID from m_batchLine "
								+ " where"
								+ " moveproducttype ='Feed' "
								+ " and isactive ='Y' "
								+ " and m_batch_ID =  "+M_Batch_ID
								+" and M_Product_ID = "+add_M_Product_ID
								+" order by m_batchLine_ID "
								+ "  fetch first row only "
								+ "  ";
						
						int rec_ID = DB.getSQLValue(null, sql);
						
						if(rec_ID > 0) {			
							if(isSelectionSelected(isBatchClose)) {
								feedshortagefield.setReadWrite(true);
							}
							else {
								feedshortagefield.setReadWrite(false);
							}
						}else {
							feedshortagefield.setReadWrite(false);
						}
						//end
						
					} else {
						addbtn.setEnabled(false);
						addproductSearch.setValue(null);
						add_M_Product_ID = 0;
						FDialog.error(m_WindowNo, "Error", "Enter correct product from selected Batch");
					}

				}
			}

			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
			} else {
			}
		}

	} // vetoableChange

	private BigDecimal getQtyFromBatch(int m_Batch_ID2, int add_M_Product_ID2) {
		// TODO Auto-generated method stub
		return null;
	}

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
	private String getNewName(String productName, boolean isConvertToKg) throws Exception {
		String newProductName = "";
		int subStr2IntVal = 0;
		String subStr1 = "", subStr2 = "", subStr3 = "";
		String paddingString = "";
		try {
			subStr1 = productName.substring(0, 3);
			subStr2 = productName.substring(3, 6);
			subStr2IntVal = Integer.parseInt(subStr2);
			if (isConvertToKg) {
				/**
				 * Rifat Added Dec 13 2014 if Bird adult 999 then produce 333 meat if Bird age
				 * <24 then error if Bird not adult, then produce 444 meat
				 *
				 */
				if (subStr2IntVal == 999) {
					paddingString = "333";
					newProductName = subStr1 + paddingString + subStr3;
				} else if (subStr2IntVal > 22) {
					paddingString = "444";
					newProductName = subStr1 + paddingString + subStr3;
				} else {
					newProductName = "youngBird";
				}
				/**
				 * Rifat Blocked Dec 13 2014
				 *
				 * if(subStr2IntVal > 23) { paddingString="333";
				 * newProductName=subStr1+paddingString+subStr3; } else {
				 * newProductName="youngBird"; }
				 */
				
				/*
				 * check saleAble from Batch@18Dec2023
				 */
				X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, get_TrxName());
				if (newProductName.equals("youngBird") && batch.IsSaleAble())  {
					paddingString = "444";
					newProductName = subStr1 + paddingString + subStr3;
				}
				//end
				
				
			} else {
			}

		} catch (Exception e) {
			System.out.println("e" + e.getMessage());
		}
		return newProductName;
	} // cmd_save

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
			sql = " DELETE  FROM M_ProductionLine " + " WHERE M_ProductionPlan_ID in " // M_ProductionLine_ID in " //by
																						// ayesha
					+ "(" + productinPlanId_str + ")";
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

	/*
	 * 08 June 09 check if the product is posted of not
	 * 
	 */
	private String isPosted() throws Exception {
		String isPostedMsg = "";
		String productIdStr = "";

		String shortage_msg = "";
		String productValue = "";

		for (int line = 0; line < m_selectionList.size(); line++) {
			if (isSelectionSelected(m_selectionList.get(line))) {
				int M_Product_ID1 = ((Integer) m_productList.get(line)).intValue();
				MProduct selected_product = new MProduct(Env.getCtx(), M_Product_ID1, null);
				productValue = selected_product.getValue();
				// System.out.println("M_Product_ID1"+M_Product_ID1+"productIdStr::"+productIdStr);
				productIdStr = productIdStr + M_Product_ID1 + ",";
			}
		}

		if (!productIdStr.equals("") && productIdStr.endsWith(",")) {
			productIdStr = productIdStr.substring(0, productIdStr.length() - 1);
		}

		int count = 0;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" a.description,posted,(select value from m_product where m_product_id=b.m_product_id) as prodVal" + // 1
				" FROM " + " m_production a, m_productionplan b" + " WHERE " +
				// Ayesha
				// " M_Product_ID in ("+productIdStr+")" +
				// " AND m_locator_id in " +
				" b.M_Product_ID in (" + productIdStr + ")" + " AND b.m_locator_id in " +
				// Ayesha
				"(select m_locator_id from m_locator where m_warehouse_id =	"
				+ "(select m_warehouse_id from m_locator where m_locator_id=" + M_Locator_ID + "))"
				+ " AND a.m_production_id=b.m_production_id " + " AND posted !='Y'");
		// System.out.println("isPosted sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty = Env.ZERO;
			while (rs.next()) {
				String desc = rs.getString(1);
				String posted = rs.getString(2);
				String prodVal = rs.getString(3);
				isPostedMsg = isPostedMsg + "<tr><td>" + desc + "</td><td>" + posted + "</td><td>" + prodVal
						+ "</td></tr>";
				count++;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp" + e.getMessage());
		}

		if (count > 0) {
			isPostedMsg = "<br>Following ProductionOrder.ProductionOrders has not been posted yet.<br>Try later<br>"
					+ "<table border='1'>" + "	<tr><td>Prodctn  Order</td><td>Posted</td><td>ProductCode</td></tr>"
					+ isPostedMsg + "</table><br>";
		}
		return isPostedMsg;
	}

	public int getStatusID() {
		return statusID;
	}

	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	public ArrayList getProductList1(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
				" sum(coalesce(s.qtyonhand ,0)) AS avlQty , " + // 4
				" sum (s.qtyonhand) as qtyonhand, " + // 5
				// -- Instance
				" s.M_AttributeSetInstance_ID,asi.description" + // 6,7
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+
				// get filter by product category Bird
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000058) "
				+ // Bird
				" WHERE " +
				// get data by organization and location
				" s.AD_Org_ID=" + AD_Org_ID + " " + " AND s.M_Locator_ID=" + M_Locator_ID + " " + " AND s.AD_Client_ID="
				+ AD_Client_ID + "" + " AND substr(p.Value,7) !='C' " + // without C products
				" group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description"
				+ " having sum(coalesce( s.qtyonhand ,0)) > 0 " +
				// " order by max (p.Value),split_part(asi.description,'_',1),sum(coalesce(case
				// when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved
				// end,0))"+
				"");

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(pp); // ===========line1[product key pair]
				line.add(rs.getString(7)); // 2-attrib from //===========line2[attrib set from]
				line.add(rs.getString(4)); // 3-Qty available //============line3[available qty]
				line.add(rs.getString(6)); // ============line4[attrib set from id]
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
		String shortage_msg = "";
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				int M_Product_ID1 = ((Integer) m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(), M_Product_ID1, null);
				String productName = product1.getValue();
				String m_attributesetInsFromId_str = (String) m_attributesetInsFromList.get(i);
				int m_attributesetInsFromId = Integer.parseInt(m_attributesetInsFromId_str);
				BigDecimal birdQty = new BigDecimal(((Textbox) m_BirdQtyList.get(i)).getValue());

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
		for (int j = 0; j < AdjustmentOrderList.size(); j++) {
			Vector productLine = (Vector) AdjustmentOrderList.get(j);

			int Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
			MProduct bproduct = new MProduct(Env.getCtx(), Product_ID, null);

			WNumberEditor qty_box = (WNumberEditor) productLine.get(2);
			BigDecimal qty = (BigDecimal) qty_box.getValue();

			WNumberEditor qty_box2 = (WNumberEditor) productLine.get(4);
			BigDecimal shortageQty = (BigDecimal) qty_box2.getValue();
			if(shortageQty == null)
				shortageQty= Env.ZERO;
			
			qty=qty.add(shortageQty);
			
			if (qty.compareTo(Env.ZERO) == 1) {

				/**
				 * Rifat Added 17 nov 2015 for inventory checking
				 */
				BigDecimal avalQtyNow = isAvailableProducts(AD_Org_ID, M_Locator_ID, bproduct.get_ID(), 0);
				if (avalQtyNow.compareTo(qty) < 0) {
					shortage_msg = "<font color='red'>Insufficient inventory,Can not continue." + "<br> Product ("
							+ bproduct.getValue() + ") " + bproduct.getName() + "<br> Available Qty : " + avalQtyNow
							+ "<br> Entered Qty  : " + qty + "<br> Shortage Qty :" + avalQtyNow.subtract(qty)
							+ "</font>";
					break;
				}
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

	// =================
	private void loadBatch() {
		BatchField.removeAllItems();
		M_Batch_ID = 0;
		KeyNamePair[] BatchKeyNamePair = getBatch(m_C_BPartner_ID);
		BatchField.setRows(1);
		BatchField.setMold("select");
		BatchField.setStyle("width:220px");

		for (int i = 0; i < BatchKeyNamePair.length; i++) {
			BatchField.appendItem(BatchKeyNamePair[i].getName(), BatchKeyNamePair[i]);
		}
		// ===============
		if (BatchKeyNamePair.length < 2) {
			FDialog.error(m_WindowNo, form, "No Active Batch Found");
			//isEntered = false;
			return;

		}

	}

	private KeyNamePair[] getBatch(int m_C_BPartner_ID) {

		String sql = "" + "SELECT b.M_Batch_ID,b.Value "// ||'-' ||bp.name||'-'|| b.district ||'-'||b.line|| '[' ||
														// split_part(b.startdate::text,' ',1)||']' ) as value "
				+ "   FROM  M_Batch  b" + " join C_BPartner bp on(bp.C_BPartner_ID =b.C_BPartner_ID) "
				+ "WHERE b.C_BPartner_ID=" + m_C_BPartner_ID + " AND b.isclosed ='N' " + " ORDER BY b.Value"; // 17 June
																												// 09
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}

	// ====================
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

	private int getCharge(String name) {
		int C_Charge_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
				" SELECT C_Charge_ID from C_Charge where name = '" + name + "'" + " and ad_client_id =" + AD_Client_ID);
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				C_Charge_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp" + e.getMessage());
		}

		return C_Charge_ID;
	}

	// ===============new attribute
	public int getAttribSetInstanceId(int M_Product_ID, String attributesetInstanceFrom, Timestamp DateTrx) {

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
//				System.out.println("-----d----firstVal::count="+count+"--"+firstVal);
			}

//			System.out.println("-----e----firstVal::count="+count+"--"+firstVal);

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
		return MAttributeSetInstance_ID;
	}// getAttributeSetInstaceToId end

	private int getBatchlineID(int m_Batch_ID, int m_product_id) {
		int line_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("select m_batchline_id from m_batchline where m_batch_id = " + m_Batch_ID + " and m_product_id = "
				+ m_product_id + " " + " and qtyonhand is not null  " + " order by qtyonhand desc ");
		log.fine("SQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trx.getTrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				line_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return line_ID;

	}
	// end

	private boolean getUnprocessedEntry(String batchID) {

		String sql = "select 1 from t_cbfdailydata where batch = '" + batchID + "' " + " and processed = 'N' "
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

// for std cost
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

	private ArrayList product_AttributeIns_ID(int m_pro_ID, int Locator_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1 = "";

		BigDecimal zero = Env.ZERO;

		sql = new StringBuffer("");
		sql.append("SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, " +
		// "coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// end) ,0) AS QtyAvailable " + //blocked on 25-04-2019
				"coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  " + // ====added on 25-04-2019 by Shusmita
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ "WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID +
				// " AND l.m_warehouse_id=" +ad_warehouseFrom_id +
				" and s.M_locator_ID = " + Locator_ID + " and asi.M_AttributeSetInstance_ID > 0 " + // --Ayesha
				// " and s.qtyonhand!=0 "+
				"  and s.qtyonhand > 0 " + " group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
				+ "order by asi.guaranteedate");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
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

					System.out.println("order Product----------------------" + line);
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
	// end
	
	private int  getbranch(int bp_ID) {
			
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			int Org_ID=0;
	
			sql.append( "select l.AD_Org_ID, l.branch from  " + 
					" t_cbfline l " + 
					" join t_cbflinebp lbp on(lbp.t_cbfline_ID= l.t_cbfline_ID)  " + 
					" where lbp.C_Bpartner_ID =   "+bp_ID
					);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Org_ID=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}	
			return Org_ID;
		}

	private ArrayList product_AttributeIns_ID_AVG(int m_pro_ID, int M_locator_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String extq = "";
		MProduct product = new MProduct(Env.getCtx(), m_pro_ID, null);
		if (product.getM_AttributeSet_ID() > 0) {
			extq = " and s.M_AttributeSetInstance_ID > 0 ";
		}

		sql = new StringBuffer("");
		sql.append("SELECT s.M_AttributeSetInstance_ID, " + " coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  "
				+ " FROM  M_StorageOnHand s"
				+ " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
				+ " WHERE s.AD_Org_ID= " + AD_Org_ID + " AND s.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID ="
				+ m_pro_ID + " and s.M_locator_ID = " + M_locator_ID + " " + " and s.qtyonhand > 0 " + extq + ""
				+ " group by s.M_AttributeSetInstance_ID,asi.guaranteedate " + " order by asi.guaranteedate");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Boolean conf = false;
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(2).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();

					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2));
					data.add(line);
				}

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;

	}
	
	private int getChargeID() {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		int C_Charge_ID = 0;

		sql = new StringBuffer("");
		sql.append("select C_Charge_id from C_charge where Ad_client_id=" + AD_Client_ID
				+ " AND Isactive='Y'  ANd  Name='Production Expenses Other'" + "");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Boolean conf = false;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Charge_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return C_Charge_ID;

	}
	
	private int getProduct(String code) {
		int rec_ID = 0;
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("	SELECT M_Product_ID from M_Product where value ='" + code + "' and AD_Client_ID = " + AD_Client_ID);

	//	System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				rec_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return rec_ID;
	}
	
	private BigDecimal getMarketprice(int m_Batch_ID, int m_Product_ID) {
		
		BigDecimal rate = Env.ZERO;
		
		String sql = "select \n"
				+ "	coalesce (mb.marketprice ,0)\n"
				+ "from \n"
				+ "	m_batchline mb \n"
				+ "where\n"
				+ "	mb.m_batch_id  = "+m_Batch_ID+"  and mb.moveproducttype ='Feed'\n"
				+ "	and mb.m_product_id = "+m_Product_ID+"\n"
				+ "order by \n"
				+ "	mb.m_batchline_ID desc\n"
				+ "	fetch first row only  "
				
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

	//=======================@Delivery chalan @ ayesha @  25jun2023 @========================//
	private ArrayList getMeatfromBatch(int m_Batch_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(""
				+ "select \n"
				+ "	co.c_order_id , co.documentno, cb.value ||'_'||cb.name bp \n"
				+ "	, mp.value ||'_'|| mp.name product , coalesce (sum(co2.qtyordered),0) qtyordered , coalesce (sum(co2.qtydelivered),0) qtydelivered\n"
				+ "	, ( coalesce (sum(co2.qtyordered) ,0) - coalesce (sum(co2.qtydelivered) ,0) ) remainingQty\n"
				+ "	, coalesce (sum(co2.priceentered ),0) priceentered\n"
				+ "	, coalesce (sum(co.grandtotal ),0)  grandtotal , mp.m_product_id , cb.c_bpartner_id   , bline.m_batchline_ID  \n"
				+ "from\n"
				+ "	c_order co \n"
				+ "	join c_orderline co2 on (co2.c_order_id = co.c_order_id)\n"
				+ "	join c_bpartner cb on(cb.c_bpartner_id = co.c_bpartner_id)\n"
				+ "	join m_product mp on(mp.m_product_id = co2.m_product_id)"
				+ " join m_batchline bline  on(bline.m_batch_id= "+m_Batch_ID+" and moveproducttype ='Challan' and bline.C_order_ID = co.C_order_ID) \n"
				+ "where\n"
				+ "	co.m_batch_id > 0 and co.m_batch_id = "+m_Batch_ID+" and co.isactive ='Y'\n"
				+ "	and ( coalesce (co2.qtyordered ,0) - coalesce (co2.qtydelivered ,0) ) > 0\n"
				+ "group by \n"
				+ "	co.c_order_id, bp, product , mp.m_product_id , cb.c_bpartner_id , bline.m_batchline_ID \n"
				+ "order by \n"
				+ "	co.documentno"
				+ " ");
	
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				
				WNumberEditor qtyfield1 = new WNumberEditor(); 
				qtyfield1.setValue(rs.getBigDecimal(5));
				line.add(qtyfield1);
				
				qtyfield1 = new WNumberEditor(); 
				qtyfield1.setValue(rs.getBigDecimal(6));
				line.add(qtyfield1);
				
				qtyfield1 = new WNumberEditor(); 
				qtyfield1.setValue(rs.getBigDecimal(7));
				line.add(qtyfield1);
				
				qtyfield1 = new WNumberEditor(); 
				qtyfield1.setValue(rs.getBigDecimal(8));
				line.add(qtyfield1);
				
				qtyfield1 = new WNumberEditor(); 
				qtyfield1.setValue(rs.getBigDecimal(9));
				line.add(qtyfield1);
								
				line.add(rs.getInt(10));
				line.add(rs.getInt(11));
				
				line.add(rs.getInt(12)); //11
				
				X_M_BatchLine bline  = new X_M_BatchLine(Env.getCtx(), rs.getInt(12), null);
				qtyfield1 = new WNumberEditor(); 
				qtyfield1.setValue(bline.getMovementQty());
				line.add(qtyfield1); //12 
				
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
//		sql.append("SELECT s.M_Product_ID,s.M_Locator_ID,s.M_AttributeSetInstance_ID, "
//				+ " coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  "
//				+ " FROM  M_StorageOnhand s "
//				+ " WHERE s.AD_Org_ID= " + AD_Org_ID + " AND s.AD_Client_ID= " + AD_Client_ID
//				+ " AND s.M_Product_ID =  "+productID+" and s.M_Locator_ID = "+loc_ID
//				+ extq
//				+ " and s.qtyonhand>0 " 
//				+ " group by s.M_Product_ID,s.M_Locator_ID,s.M_AttributeSetInstance_ID  "
//				+ " order by  s.M_Product_ID ");
		
		sql.append(" SELECT "
				+ "    s.M_Product_ID,s.M_Locator_ID,s.M_AttributeSetInstance_ID,  coalesce(round(sum(s.qtyonhand),9) ,0)  AS QtyAvailable "
				+ " FROM "
				+ "    M_StorageOnhand s "
				+ " WHERE "
				+ "    s.M_Locator_ID = ? and s.M_Product_ID =  ? and s.M_AttributeSetInstance_ID >0"
				+ "    and s.AD_Org_ID= ? AND s.AD_Client_ID= ? "
				+ "    and s.qtyonhand>0 "
				+ " group by s.M_Locator_ID, s.M_Product_ID, s.M_AttributeSetInstance_ID "
				+ " having round(sum(s.qtyonhand),9) > 0 "
				+ " order by  s.M_Product_ID ");

		//// System.out.println("getProductinfo
		//// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName);
			pstmt.setInt(1, loc_ID);
			pstmt.setInt(2, productID);
			pstmt.setInt(3, AD_Org_ID);
			pstmt.setInt(4, AD_Client_ID);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if ((rs.getBigDecimal(4)).compareTo(Env.ZERO) == 1) {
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
	
	private KeyNamePair[] gettechnicalofficers(int M_Batch_ID) {
		
		String sql = "select \n"
				+ "	he.hr_employee_ID , he.value ||'_'||he.name || ' ('|| count(tc.t_cbfdailydata_id)||') '  techOff\n"
				+ "from \n"
				+ "	t_cbfdailydata tc \n"
				+ "	join hr_employee he on (he.value = tc.userid)\n"
				+ "where \n"
				+ "	batch ::int = "+M_Batch_ID+"\n"
				+ "group by \n"
				+ "	he.hr_employee_ID";
		;
		return DB.getKeyNamePairs( sql, true);
	}
	
	//======decimal place checking 08feb2024
	public static Integer findDecimalPlace(String n) {
	   	if(n.contains("."))
			return n.replaceAll(".*\\.(?=\\d?)", "").length();
		return 0;
	}
	//end
}
